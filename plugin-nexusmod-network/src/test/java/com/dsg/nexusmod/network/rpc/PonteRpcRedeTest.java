package com.dsg.nexusmod.network.rpc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.events.Subscription;
import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.JogadorRede;
import com.dsg.nexusmod.network.MensagemRecebida;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.SessaoRede;
import com.dsg.nexusmod.network.VersaoProtocolo;
import com.dsg.nexusmod.network.provedor.ConfiguracaoProvedorRede;
import com.dsg.nexusmod.network.provedor.ConfiguracaoPublicacao;
import com.dsg.nexusmod.network.provedor.ProvedorRedeTcp;
import com.dsg.nexusmod.rpc.PluginRpcRequest;

class PonteRpcRedeTest {

	private static final VersaoProtocolo V1 = new VersaoProtocolo(1, 0);

	private static ConfiguracaoProvedorRede configuracao() {
		return new ConfiguracaoProvedorRede(3000, 200, 1000,
				new ConfiguracaoPublicacao(false, "", 2000, ""));
	}

	private static void aguardar(BooleanSupplier condicao, long timeoutMs) throws InterruptedException {
		long prazo = System.currentTimeMillis() + timeoutMs;
		while (System.currentTimeMillis() < prazo) {
			if (condicao.getAsBoolean()) {
				return;
			}
			Thread.sleep(10);
		}
		assertTrue(condicao.getAsBoolean(), "Condição não satisfeita no tempo limite");
	}

	@Test
	void fluxoCompletoPelaPonteRpc() throws Exception {
		BarramentoSimples bus = new BarramentoSimples();
		try (ProvedorRedeTcp provedor = new ProvedorRedeTcp(configuracao(), Runnable::run);
				ServidorRpcRede servidorRpc = new ServidorRpcRede(bus, provedor);
				ProvedorRedeRpc anfitriaoRpc = new ProvedorRedeRpc(bus, Duration.ofSeconds(2), Runnable::run);
				ProvedorRedeRpc convidadoRpc = new ProvedorRedeRpc(bus, Duration.ofSeconds(2), Runnable::run)) {
			bus.subscribe(PluginRpcRequest.class, servidorRpc::handle);

			assertEquals(java.util.Set.of(CapacidadeRede.SALA_LOCAL), anfitriaoRpc.capacidades());
			OpcoesSala opcoes = new OpcoesSala("jogo-teste", V1, "Sala RPC", "Anfitrião", 0, "", 2, 4, null);
			SessaoRede anfitriao = anfitriaoRpc.criarSala(opcoes);
			Coletor eventosAnfitriao = new Coletor();
			anfitriao.assinar(eventosAnfitriao);
			assertEquals("J1", anfitriao.idJogador());
			assertTrue(anfitriao.portaLocal() > 0);
			assertTrue(eventosAnfitriao.eventos.contains("criar"));

			SessaoRede convidado = convidadoRpc.entrar(
					new OpcoesEntrada("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Maria", ""));
			Coletor eventosConvidado = new Coletor();
			convidado.assinar(eventosConvidado);
			assertEquals("J2", convidado.idJogador());
			aguardar(() -> eventosAnfitriao.eventos.stream().anyMatch(e -> e.equals("entrou:J2")), 3000);

			convidado.marcarPronto(true);
			aguardar(() -> anfitriao.sala().orElseThrow().jogador("J2").orElseThrow().pronto(), 3000);

			anfitriao.iniciar();
			aguardar(() -> convidado.sala().map(EstadoSalaRede::iniciada).orElse(false), 3000);

			convidado.enviar(MensagemRede.comSequencia("jogo-teste", V1, "COMANDO", "cmd", 1));
			aguardar(() -> !eventosAnfitriao.mensagens.isEmpty(), 3000);
			assertEquals("J2", eventosAnfitriao.mensagens.get(0).remetenteId());
			assertEquals("cmd", eventosAnfitriao.mensagens.get(0).mensagem().payload());

			anfitriao.enviarPara("J2", MensagemRede.de("jogo-teste", V1, "ESTADO", "estado"));
			aguardar(() -> eventosConvidado.mensagens.size() == 1, 3000);

			assertFalse(eventosConvidado.eventos.stream()
					.filter(e -> e.equals("conexao:DESCONECTADO")).findAny().isPresent());
		}
	}

	@Test
	void errosSaoAtribuidosAOperacaoCorrespondente() throws Exception {
		BarramentoSimples bus = new BarramentoSimples();
		try (ProvedorRedeTcp provedor = new ProvedorRedeTcp(configuracao(), Runnable::run);
				ServidorRpcRede servidorRpc = new ServidorRpcRede(bus, provedor);
				ProvedorRedeRpc cliente = new ProvedorRedeRpc(bus, Duration.ofSeconds(2), Runnable::run)) {
			bus.subscribe(PluginRpcRequest.class, servidorRpc::handle);
			SessaoRede anfitriao = cliente.criarSala(
					new OpcoesSala("jogo-teste", V1, "Sala RPC", "Anfitrião", 0, "segredo", 2, 2, null));

			FalhaRedeException senha = assertThrows(FalhaRedeException.class,
					() -> cliente.entrar(new OpcoesEntrada("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(),
							"X", "errada")));
			assertEquals(FalhaRedeException.SENHA_INVALIDA, senha.codigo());

			FalhaRedeException jogo = assertThrows(FalhaRedeException.class,
					() -> cliente.entrar(new OpcoesEntrada("outro-jogo", V1, "127.0.0.1", anfitriao.portaLocal(),
							"X", "segredo")));
			assertEquals(FalhaRedeException.JOGO_INCOMPATIVEL, jogo.codigo());

			FalhaRedeException inicio = assertThrows(FalhaRedeException.class, () -> {
				SessaoRede convidado = cliente.entrar(new OpcoesEntrada("jogo-teste", V1, "127.0.0.1",
						anfitriao.portaLocal(), "Y", "segredo"));
				try {
					convidado.iniciar();
				} finally {
					convidado.sair();
				}
			});
			assertEquals(FalhaRedeException.NAO_ANFITRIAO, inicio.codigo());
		}
	}

	@Test
	void provedorAusenteProduzDiagnosticoExplicito() {
		BarramentoSimples bus = new BarramentoSimples();
		try (ProvedorRedeRpc cliente = new ProvedorRedeRpc(bus, Duration.ofMillis(200), Runnable::run)) {
			FalhaRedeException capacidades = assertThrows(FalhaRedeException.class, cliente::capacidades);
			assertEquals(FalhaRedeException.PROVEDOR_INDISPONIVEL, capacidades.codigo());
			FalhaRedeException criar = assertThrows(FalhaRedeException.class,
					() -> cliente.criarSala(new OpcoesSala("jogo-teste", V1, "Sala", "Anfitrião", 0, "", 2, 2,
							null)));
			assertEquals(FalhaRedeException.PROVEDOR_INDISPONIVEL, criar.codigo());
		}
	}

	@Test
	void cancelarAssinaturaInterrompeNotificacoesEConversaoDeEventos() throws Exception {
		BarramentoSimples bus = new BarramentoSimples();
		try (ProvedorRedeTcp provedor = new ProvedorRedeTcp(configuracao(), Runnable::run);
				ServidorRpcRede servidorRpc = new ServidorRpcRede(bus, provedor);
				ProvedorRedeRpc cliente = new ProvedorRedeRpc(bus, Duration.ofSeconds(2), Runnable::run)) {
			bus.subscribe(PluginRpcRequest.class, servidorRpc::handle);
			SessaoRede anfitriao = cliente.criarSala(
					new OpcoesSala("jogo-teste", V1, "Sala RPC", "Anfitrião", 0, "", 2, 3, null));
			Coletor eventos = new Coletor();
			AssinaturaRede assinatura = anfitriao.assinar(eventos);
			assinatura.cancelar();
			assertFalse(assinatura.ativa());
			SessaoRede convidado = cliente.entrar(new OpcoesEntrada("jogo-teste", V1, "127.0.0.1",
					anfitriao.portaLocal(), "Bia", ""));
			convidado.sair();
			Thread.sleep(200);
			assertFalse(eventos.eventos.stream().anyMatch(e -> e.equals("entrou:J2")));
		}
	}

	@Test
	void fecharSessaoDoConsumidorEncerraSessaoNoServidor() throws Exception {
		BarramentoSimples bus = new BarramentoSimples();
		try (ProvedorRedeTcp provedor = new ProvedorRedeTcp(configuracao(), Runnable::run);
				ServidorRpcRede servidorRpc = new ServidorRpcRede(bus, provedor);
				ProvedorRedeRpc cliente = new ProvedorRedeRpc(bus, Duration.ofSeconds(2), Runnable::run)) {
			bus.subscribe(PluginRpcRequest.class, servidorRpc::handle);
			SessaoRede anfitriao = cliente.criarSala(
					new OpcoesSala("jogo-teste", V1, "Sala RPC", "Anfitrião", 0, "", 2, 3, null));
			Coletor eventos = new Coletor();
			anfitriao.assinar(eventos);
			SessaoRede convidado = cliente.entrar(new OpcoesEntrada("jogo-teste", V1, "127.0.0.1",
					anfitriao.portaLocal(), "Caio", ""));
			aguardar(() -> anfitriao.sala().orElseThrow().jogadores().size() == 2, 3000);
			convidado.fechar();
			aguardar(() -> eventos.eventos.stream().anyMatch(e -> e.equals("saiu:J2")), 3000);
		}
	}

	private static final class BarramentoSimples implements EventBus {

		private final Map<Class<?>, List<Consumer<Object>>> assinantes = new java.util.HashMap<>();

		@Override
		public synchronized <T> Subscription subscribe(Class<T> tipo, Consumer<T> consumidor) {
			List<Consumer<Object>> lista = assinantes.computeIfAbsent(tipo, chave -> new CopyOnWriteArrayList<>());
			@SuppressWarnings("unchecked")
			Consumer<Object> adaptado = evento -> consumidor.accept((T) evento);
			lista.add(adaptado);
			AtomicBoolean ativa = new AtomicBoolean(true);
			return new Subscription() {
				@Override
				public void unsubscribe() {
					if (ativa.compareAndSet(true, false)) {
						synchronized (BarramentoSimples.this) {
							lista.remove(adaptado);
						}
					}
				}
			};
		}

		@Override
		public void publish(Object evento) {
			List<Consumer<Object>> copia;
			synchronized (this) {
				List<Consumer<Object>> lista = assinantes.get(evento.getClass());
				if (lista == null) {
					return;
				}
				copia = List.copyOf(lista);
			}
			for (Consumer<Object> consumidor : copia) {
				consumidor.accept(evento);
			}
		}
	}

	private static final class Coletor implements OuvinteRede {

		final List<String> eventos = new CopyOnWriteArrayList<>();
		final List<MensagemRecebida> mensagens = new CopyOnWriteArrayList<>();

		@Override
		public void aoCriarSala(EstadoSalaRede sala) {
			eventos.add("criar");
		}

		@Override
		public void aoAtualizarSala(EstadoSalaRede sala) {
			eventos.add("atualizar");
		}

		@Override
		public void aoJogadorEntrou(JogadorRede jogador) {
			eventos.add("entrou:" + jogador.id());
		}

		@Override
		public void aoJogadorSaiu(JogadorRede jogador) {
			eventos.add("saiu:" + jogador.id());
		}

		@Override
		public void aoReceberMensagem(MensagemRecebida mensagem) {
			eventos.add("mensagem");
			mensagens.add(mensagem);
		}

		@Override
		public void aoMudarConexao(EstadoConexaoRede estado, String detalhe) {
			eventos.add("conexao:" + estado);
		}
	}
}
