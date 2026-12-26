package com.dsg.nexusmod.network.provedor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;

import org.junit.jupiter.api.Test;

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

class ProvedorRedeTcpContratoTest {

	private static final VersaoProtocolo V1 = new VersaoProtocolo(1, 0);

	private static ConfiguracaoProvedorRede configuracao() {
		return new ConfiguracaoProvedorRede(3000, 200, 1000,
				new ConfiguracaoPublicacao(false, "", 2000, ""));
	}

	private static ProvedorRedeTcp provedor() {
		return new ProvedorRedeTcp(configuracao(), Runnable::run);
	}

	private static SessaoRede hospedar(ProvedorRedeTcp provedor, String senha, int maximo) throws Exception {
		OpcoesSala opcoes = new OpcoesSala("jogo-teste", V1, "Sala TCP", "Anfitrião", 0, senha, 2, maximo,
				null);
		return provedor.criarSala(opcoes);
	}

	private static SessaoRede entrar(ProvedorRedeTcp provedor, SessaoRede anfitriao, String nome, String senha)
			throws Exception {
		return provedor.entrar(new OpcoesEntrada("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), nome,
				senha));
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
	void fluxoCompletoDeSalaMensagensEInicio() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			assertEquals(Set.of(CapacidadeRede.SALA_LOCAL), provedor.capacidades());
			SessaoRede anfitriao = hospedar(provedor, "", 4);
			Coletor eventosAnfitriao = new Coletor();
			anfitriao.assinar(eventosAnfitriao);
			assertEquals("J1", anfitriao.idJogador());
			assertTrue(anfitriao.portaLocal() > 0);
			assertFalse(anfitriao.enderecosLocais().isEmpty());

			SessaoRede convidado = entrar(provedor, anfitriao, "Maria", "");
			Coletor eventosConvidado = new Coletor();
			convidado.assinar(eventosConvidado);
			assertEquals("J2", convidado.idJogador());
			assertFalse(convidado.anfitriao());
			assertTrue(convidado.conectada());
			assertEquals(2, convidado.sala().orElseThrow().jogadores().size());
			aguardar(() -> eventosAnfitriao.eventos.stream().anyMatch(e -> e.equals("entrou:J2")), 3000);

			convidado.marcarPronto(true);
			aguardar(() -> anfitriao.sala().orElseThrow().jogador("J2").orElseThrow().pronto(), 3000);

			anfitriao.iniciar();
			assertTrue(anfitriao.sala().orElseThrow().iniciada());
			aguardar(() -> convidado.sala().map(EstadoSalaRede::iniciada).orElse(false), 3000);

			convidado.enviar(MensagemRede.comSequencia("jogo-teste", V1, "COMANDO",
					"{\"acao\":\"mover\"}", 1));
			aguardar(() -> !eventosAnfitriao.mensagens.isEmpty(), 3000);
			MensagemRecebida recebida = eventosAnfitriao.mensagens.get(0);
			assertEquals("J2", recebida.remetenteId());
			assertEquals("{\"acao\":\"mover\"}", recebida.mensagem().payload());
			assertEquals(1, recebida.mensagem().sequencia());

			anfitriao.enviarPara("J2", MensagemRede.de("jogo-teste", V1, "ESTADO_PARTIDA", "estado"));
			aguardar(() -> eventosConvidado.mensagens.size() == 1, 3000);
			assertEquals("J1", eventosConvidado.mensagens.get(0).remetenteId());

			anfitriao.enviar(MensagemRede.de("jogo-teste", V1, "ESTADO_PARTIDA", "difusao"));
			aguardar(() -> eventosConvidado.mensagens.size() == 2, 3000);

			assertTrue(convidado.estadoConexao() == EstadoConexaoRede.CONECTADO);
			assertNotNull(eventosConvidado.ultimaSala());
		}
	}

	@Test
	void payloadOpacoAceitaFormatosDistintos() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 2);
			Coletor eventos = new Coletor();
			anfitriao.assinar(eventos);
			SessaoRede convidado = entrar(provedor, anfitriao, "Ana", "");
			convidado.enviar(MensagemRede.de("jogo-teste", V1, "JSON", "{\"x\":1}"));
			convidado.enviar(MensagemRede.de("jogo-teste", V1, "CSV", "a;b;c"));
			convidado.enviar(MensagemRede.comSequencia("jogo-teste", V1, "BIN", "AAECAwQ=", 3));
			aguardar(() -> eventos.mensagens.size() == 3, 3000);
			assertEquals("{\"x\":1}", eventos.mensagens.get(0).mensagem().payload());
			assertEquals("a;b;c", eventos.mensagens.get(1).mensagem().payload());
			assertEquals("AAECAwQ=", eventos.mensagens.get(2).mensagem().payload());
			assertEquals(List.of(0L, 0L, 3L), eventos.mensagens.stream().map(m -> m.mensagem().sequencia()).toList());
		}
	}

	@Test
	void rejeitaSenhaJogoJogoDiferenteEVersaoIncompativel() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "segredo", 2);
			FalhaRedeException senha = assertThrows(FalhaRedeException.class,
					() -> entrar(provedor, anfitriao, "X", "errada"));
			assertEquals(FalhaRedeException.SENHA_INVALIDA, senha.codigo());
			FalhaRedeException jogo = assertThrows(FalhaRedeException.class,
					() -> provedor.entrar(new OpcoesEntrada("outro-jogo", V1, "127.0.0.1", anfitriao.portaLocal(),
							"X", "segredo")));
			assertEquals(FalhaRedeException.JOGO_INCOMPATIVEL, jogo.codigo());
			FalhaRedeException versao = assertThrows(FalhaRedeException.class,
					() -> provedor.entrar(new OpcoesEntrada("jogo-teste", new VersaoProtocolo(2, 0), "127.0.0.1",
							anfitriao.portaLocal(), "X", "segredo")));
			assertEquals(FalhaRedeException.VERSAO_INCOMPATIVEL, versao.codigo());
		}
	}

	@Test
	void rejeitaSalaCheiaInicioPorConvidadoEEnvioInvalido() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 2);
			SessaoRede convidado = entrar(provedor, anfitriao, "Bia", "");
			FalhaRedeException cheia = assertThrows(FalhaRedeException.class,
					() -> entrar(provedor, anfitriao, "Caio", ""));
			assertEquals(FalhaRedeException.SALA_CHEIA, cheia.codigo());
			FalhaRedeException inicio = assertThrows(FalhaRedeException.class, convidado::iniciar);
			assertEquals(FalhaRedeException.NAO_ANFITRIAO, inicio.codigo());
			FalhaRedeException direto = assertThrows(FalhaRedeException.class,
					() -> convidado.enviarPara("J1", MensagemRede.de("jogo-teste", V1, "X", "y")));
			assertEquals(FalhaRedeException.NAO_ANFITRIAO, direto.codigo());
			FalhaRedeException destino = assertThrows(FalhaRedeException.class,
					() -> anfitriao.enviarPara("J9", MensagemRede.de("jogo-teste", V1, "X", "y")));
			assertEquals(FalhaRedeException.IDENTIDADE_INVALIDA, destino.codigo());
			FalhaRedeException jogo = assertThrows(FalhaRedeException.class,
					() -> convidado.enviar(MensagemRede.de("outro-jogo", V1, "X", "y")));
			assertEquals(FalhaRedeException.JOGO_INCOMPATIVEL, jogo.codigo());
			FalhaRedeException versao = assertThrows(FalhaRedeException.class,
					() -> convidado.enviar(MensagemRede.de("jogo-teste", new VersaoProtocolo(2, 0), "X", "y")));
			assertEquals(FalhaRedeException.VERSAO_INCOMPATIVEL, versao.codigo());
		}
	}

	@Test
	void rejeitaEntradaAposInicioEAlteracaoDeProntidao() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 3);
			anfitriao.iniciar();
			FalhaRedeException entrada = assertThrows(FalhaRedeException.class,
					() -> entrar(provedor, anfitriao, "Hugo", ""));
			assertEquals(FalhaRedeException.PARTIDA_JA_INICIADA, entrada.codigo());
			FalhaRedeException pronto = assertThrows(FalhaRedeException.class, () -> anfitriao.marcarPronto(false));
			assertEquals(FalhaRedeException.PARTIDA_JA_INICIADA, pronto.codigo());
		}
	}

	@Test
	void envioParaJogadorDesconectadoFalhaExplicitamente() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 3);
			SessaoRede convidado = entrar(provedor, anfitriao, "Duda", "");
			convidado.sair();
			aguardar(() -> anfitriao.sala().orElseThrow().jogadores().size() == 1, 3000);
			FalhaRedeException falha = assertThrows(FalhaRedeException.class,
					() -> anfitriao.enviarPara("J2", MensagemRede.de("jogo-teste", V1, "X", "y")));
			assertEquals(FalhaRedeException.IDENTIDADE_INVALIDA, falha.codigo());
		}
	}

	@Test
	void sairRemoveConvidadoEEmitEventos() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 3);
			Coletor eventosAnfitriao = new Coletor();
			anfitriao.assinar(eventosAnfitriao);
			SessaoRede convidado = entrar(provedor, anfitriao, "Eva", "");
			convidado.sair();
			aguardar(() -> eventosAnfitriao.eventos.stream().anyMatch(e -> e.equals("saiu:J2")), 3000);
			aguardar(() -> anfitriao.sala().orElseThrow().jogadores().size() == 1, 3000);
			assertEquals(EstadoConexaoRede.DESCONECTADO, convidado.estadoConexao());
			assertThrows(FalhaRedeException.class, () -> convidado.enviar(MensagemRede.de("jogo-teste", V1, "X", "y")));
		}
	}

	@Test
	void cancelarAssinaturaInterrompeEntregas() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 3);
			Coletor eventos = new Coletor();
			AssinaturaRede assinatura = anfitriao.assinar(eventos);
			assinatura.cancelar();
			assinatura.cancelar();
			assertFalse(assinatura.ativa());
			entrar(provedor, anfitriao, "Fabi", "");
			Thread.sleep(200);
			assertFalse(eventos.eventos.stream().anyMatch(e -> e.equals("entrou:J2")));
		}
	}

	@Test
	void reconexaoDoConvidadoPreservaIdentidadeEVoltaAEntregarMensagens() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 3);
			Coletor eventosAnfitriao = new Coletor();
			anfitriao.assinar(eventosAnfitriao);
			SessaoRede convidado = entrar(provedor, anfitriao, "Gil", "");
			Coletor eventosConvidado = new Coletor();
			convidado.assinar(eventosConvidado);

			convidado.reconectar();
			assertEquals("J2", convidado.idJogador());
			assertTrue(convidado.conectada());
			aguardar(() -> eventosConvidado.conexoes.stream()
					.anyMatch(e -> e == EstadoConexaoRede.RECONECTANDO), 3000);
			aguardar(() -> anfitriao.sala().orElseThrow().jogador("J2").orElseThrow().conectado(), 3000);

			convidado.enviar(MensagemRede.de("jogo-teste", V1, "COMANDO", "depois"));
			aguardar(() -> eventosAnfitriao.mensagens.stream()
					.anyMatch(m -> m.mensagem().payload().equals("depois")), 3000);
		}
	}

	@Test
	void publicacaoInternetEspecificaDoAnfitriaoEEstadoDoProvedor() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 3);
			CompletionException falha = assertThrows(CompletionException.class,
					() -> anfitriao.publicar("").join());
			assertEquals(FalhaRedeException.OPERACAO_NAO_SUPORTADA,
					((FalhaRedeException) falha.getCause()).codigo());
			SessaoRede convidado = entrar(provedor, anfitriao, "Ivo", "");
			CompletionException guest = assertThrows(CompletionException.class,
					() -> convidado.publicar("").join());
			assertEquals(FalhaRedeException.NAO_ANFITRIAO, ((FalhaRedeException) guest.getCause()).codigo());
		}
	}

	@Test
	void convidadoEntraPeloGatewayWebSocket() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			SessaoRede anfitriao = hospedar(provedor, "", 4);
			try (GatewayWebSocket gateway = new GatewayWebSocket(anfitriao.portaLocal())) {
				SessaoRede convidado = provedor.entrar(new OpcoesEntrada("jogo-teste", V1,
						"ws://127.0.0.1:" + gateway.porta(), 443, "Joana", ""));
				assertEquals("J2", convidado.idJogador());
				convidado.marcarPronto(true);
				aguardar(() -> anfitriao.sala().orElseThrow().jogador("J2").orElseThrow().pronto(), 5000);
				convidado.enviar(MensagemRede.de("jogo-teste", V1, "OI", "ws"));
				Coletor eventos = new Coletor();
				anfitriao.assinar(eventos);
				aguardar(() -> eventos.mensagens.stream().anyMatch(m -> m.mensagem().payload().equals("ws")),
						5000);
			}
		}
	}

	@Test
	void entradaEmPortaSemSalaFalhaExplicitamente() throws Exception {
		try (ProvedorRedeTcp provedor = provedor()) {
			FalhaRedeException falha = assertThrows(FalhaRedeException.class,
					() -> provedor.entrar(OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", 9, "X")));
			assertEquals(FalhaRedeException.CONEXAO_RECUSADA, falha.codigo());
		}
	}

	private static final class Coletor implements OuvinteRede {

		final List<String> eventos = new CopyOnWriteArrayList<>();
		final List<EstadoSalaRede> salas = new CopyOnWriteArrayList<>();
		final List<MensagemRecebida> mensagens = new CopyOnWriteArrayList<>();
		final List<EstadoConexaoRede> conexoes = new CopyOnWriteArrayList<>();
		final List<JogadorRede> entrou = new CopyOnWriteArrayList<>();

		@Override
		public void aoCriarSala(EstadoSalaRede sala) {
			eventos.add("criar");
			salas.add(sala);
		}

		@Override
		public void aoAtualizarSala(EstadoSalaRede sala) {
			eventos.add("atualizar");
			salas.add(sala);
		}

		@Override
		public void aoJogadorEntrou(JogadorRede jogador) {
			eventos.add("entrou:" + jogador.id());
			entrou.add(jogador);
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
			conexoes.add(estado);
		}

		EstadoSalaRede ultimaSala() {
			return salas.isEmpty() ? null : salas.get(salas.size() - 1);
		}
	}
}
