package com.dsg.nexusmod.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

/** Testes de contrato da API genérica executados contra um provedor em memória. */
class ContratoProvedorRedeTest {

	private static final VersaoProtocolo V1 = new VersaoProtocolo(1, 0);

	private static final class Coletor implements OuvinteRede {

		final List<String> eventos = new CopyOnWriteArrayList<>();
		final List<EstadoSalaRede> salas = new CopyOnWriteArrayList<>();
		final List<MensagemRecebida> mensagens = new CopyOnWriteArrayList<>();
		final List<EstadoConexaoRede> conexoes = new CopyOnWriteArrayList<>();
		final List<ErroRede> erros = new CopyOnWriteArrayList<>();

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

		@Override
		public void aoFalhar(ErroRede erro) {
			eventos.add("falha:" + erro.codigo());
			erros.add(erro);
		}

		private EstadoSalaRede ultimaSala() {
			return salas.isEmpty() ? null : salas.get(salas.size() - 1);
		}
	}

	private ProvedorRedeEmMemoria provedor() {
		return new ProvedorRedeEmMemoria(Runnable::run);
	}

	private SessaoRede hospedar(ProvedorRedeEmMemoria provedor, String senha, int maximo) throws Exception {
		OpcoesSala opcoes = new OpcoesSala("jogo-teste", V1, "Sala de teste", "Anfitrião", 0, senha, 2, maximo, null);
		return provedor.criarSala(opcoes);
	}

	private MensagemRede mensagem(String tipo, String payload, long sequencia) {
		return MensagemRede.comSequencia("jogo-teste", V1, tipo, payload, sequencia);
	}

	@Test
	void fluxoCompletoDeSalaMensagensEInicio() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 4);
		Coletor eventosAnfitriao = new Coletor();
		anfitriao.assinar(eventosAnfitriao);

		OpcoesEntrada entrada = OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Maria");
		SessaoRede convidado = provedor.entrar(entrada);
		Coletor eventosConvidado = new Coletor();
		convidado.assinar(eventosConvidado);

		assertEquals("J1", anfitriao.idJogador());
		assertEquals("J2", convidado.idJogador());
		assertTrue(anfitriao.anfitriao());
		assertFalse(convidado.anfitriao());
		assertEquals(2, convidado.sala().orElseThrow().jogadores().size());
		assertTrue(eventosAnfitriao.eventos.contains("entrou:J2"));
		assertTrue(eventosAnfitriao.eventos.contains("criar"));

		convidado.marcarPronto(true);
		assertTrue(convidado.sala().orElseThrow().jogador("J2").orElseThrow().pronto());

		anfitriao.iniciar();
		assertTrue(anfitriao.sala().orElseThrow().iniciada());
		assertTrue(eventosConvidado.ultimaSala().iniciada());

		convidado.enviar(mensagem("COMANDO", "{\"acao\":\"mover\"}", 1));
		assertEquals(1, eventosAnfitriao.mensagens.size());
		MensagemRecebida recebida = eventosAnfitriao.mensagens.get(0);
		assertEquals("J2", recebida.remetenteId());
		assertEquals("{\"acao\":\"mover\"}", recebida.mensagem().payload());
		assertEquals(1, recebida.mensagem().sequencia());

		anfitriao.enviarPara("J2", mensagem("ESTADO_PARTIDA", "estado", 0));
		assertEquals(1, eventosConvidado.mensagens.size());
		assertEquals("J1", eventosConvidado.mensagens.get(0).remetenteId());

		anfitriao.enviar(mensagem("ESTADO_PARTIDA", "difusao", 0));
		assertEquals(2, eventosConvidado.mensagens.size());
	}

	@Test
	void payloadOpacoAceitaFormatosDistintos() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 2);
		Coletor eventos = new Coletor();
		anfitriao.assinar(eventos);
		SessaoRede convidado = provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Ana"));

		String json = "{\"linhas\":[1,2,3],\"texto\":\"olá\"}";
		String csv = "linha1;linha2;linha3";
		String binarioBase64 = "AAECAwQ=";
		convidado.enviar(mensagem("JSON", json, 1));
		convidado.enviar(mensagem("CSV", csv, 2));
		convidado.enviar(mensagem("BINARIO", binarioBase64, 3));

		assertEquals(3, eventos.mensagens.size());
		assertEquals(json, eventos.mensagens.get(0).mensagem().payload());
		assertEquals(csv, eventos.mensagens.get(1).mensagem().payload());
		assertEquals(binarioBase64, eventos.mensagens.get(2).mensagem().payload());
		assertEquals(List.of(1L, 2L, 3L),
				eventos.mensagens.stream().map(m -> m.mensagem().sequencia()).toList());
	}

	@Test
	void sairRemoveConvidadoEEmitEventos() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 3);
		Coletor eventosAnfitriao = new Coletor();
		anfitriao.assinar(eventosAnfitriao);
		SessaoRede convidado = provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Bia"));

		convidado.sair();

		assertTrue(eventosAnfitriao.eventos.contains("saiu:J2"));
		assertEquals(1, anfitriao.sala().orElseThrow().jogadores().size());
		assertEquals(EstadoConexaoRede.DESCONECTADO, convidado.estadoConexao());
		assertThrows(FalhaRedeException.class, () -> convidado.enviar(mensagem("COMANDO", "x", 1)));
	}

	@Test
	void cancelarAssinaturaInterrompeEntregasEIdempotente() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 3);
		Coletor eventos = new Coletor();
		AssinaturaRede assinatura = anfitriao.assinar(eventos);
		assertTrue(assinatura.ativa());
		int antes = eventos.eventos.size();

		assinatura.cancelar();
		assinatura.cancelar();
		assertFalse(assinatura.ativa());

		provedor.entrar(OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Caio"));
		assertEquals(antes, eventos.eventos.size());
	}

	@Test
	void eventosSaoEntreguesAposCancelamentoSemDuplicarMensagens() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 3);
		AtomicInteger contagem = new AtomicInteger();
		AssinaturaRede assinatura = anfitriao.assinar(new OuvinteRede() {
			@Override
			public void aoReceberMensagem(MensagemRecebida mensagem) {
				contagem.incrementAndGet();
			}
		});
		SessaoRede convidado = provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Duda"));
		convidado.enviar(mensagem("COMANDO", "a", 1));
		assertEquals(1, contagem.get());
		assinatura.cancelar();
		convidado.enviar(mensagem("COMANDO", "b", 2));
		assertEquals(1, contagem.get());
	}

	@Test
	void ouvinteComFalhaNaoImpedeOsDemais() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 3);
		Coletor saudavel = new Coletor();
		anfitriao.assinar(new OuvinteRede() {
			@Override
			public void aoReceberMensagem(MensagemRecebida mensagem) {
				throw new IllegalStateException("falha proposital");
			}
		});
		anfitriao.assinar(saudavel);
		SessaoRede convidado = provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Eva"));
		convidado.enviar(mensagem("COMANDO", "x", 1));
		assertEquals(1, saudavel.mensagens.size());
		assertTrue(saudavel.erros.stream().anyMatch(e -> e.codigo().equals(FalhaRedeException.ERRO_INTERNO)));
	}

	@Test
	void rejeitaJogoEVersaoIncompativeisESenhaInvalida() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "segredo", 2);

		FalhaRedeException senha = assertThrows(FalhaRedeException.class, () -> provedor.entrar(
				new OpcoesEntrada("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "X", "errada")));
		assertEquals(FalhaRedeException.SENHA_INVALIDA, senha.codigo());

		FalhaRedeException jogo = assertThrows(FalhaRedeException.class, () -> provedor.entrar(
				new OpcoesEntrada("outro-jogo", V1, "127.0.0.1", anfitriao.portaLocal(), "X", "segredo")));
		assertEquals(FalhaRedeException.JOGO_INCOMPATIVEL, jogo.codigo());

		FalhaRedeException versao = assertThrows(FalhaRedeException.class, () -> provedor.entrar(
				new OpcoesEntrada("jogo-teste", new VersaoProtocolo(2, 0), "127.0.0.1", anfitriao.portaLocal(),
						"X", "segredo")));
		assertEquals(FalhaRedeException.VERSAO_INCOMPATIVEL, versao.codigo());

		FalhaRedeException sala = assertThrows(FalhaRedeException.class, () -> provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", 9, "X")));
		assertEquals(FalhaRedeException.SALA_NAO_ENCONTRADA, sala.codigo());
	}

	@Test
	void rejeitaSalaCheiaInicioPorConvidadoEEnvioParaDesconhecido() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 2);
		SessaoRede convidado = provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Fabi"));

		FalhaRedeException cheia = assertThrows(FalhaRedeException.class, () -> provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Gil")));
		assertEquals(FalhaRedeException.SALA_CHEIA, cheia.codigo());

		FalhaRedeException inicio = assertThrows(FalhaRedeException.class, convidado::iniciar);
		assertEquals(FalhaRedeException.NAO_ANFITRIAO, inicio.codigo());

		FalhaRedeException destino = assertThrows(FalhaRedeException.class,
				() -> anfitriao.enviarPara("J9", mensagem("X", "y", 0)));
		assertEquals(FalhaRedeException.IDENTIDADE_INVALIDA, destino.codigo());

		FalhaRedeException jogoMensagem = assertThrows(FalhaRedeException.class,
				() -> convidado.enviar(MensagemRede.de("outro-jogo", V1, "X", "y")));
		assertEquals(FalhaRedeException.JOGO_INCOMPATIVEL, jogoMensagem.codigo());

		FalhaRedeException versaoMensagem = assertThrows(FalhaRedeException.class,
				() -> convidado.enviar(MensagemRede.de("jogo-teste", new VersaoProtocolo(2, 0), "X", "y")));
		assertEquals(FalhaRedeException.VERSAO_INCOMPATIVEL, versaoMensagem.codigo());
	}

	@Test
	void rejeitaEntradaAposInicioEAlteracaoDeProntidao() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 3);
		anfitriao.iniciar();
		FalhaRedeException entrada = assertThrows(FalhaRedeException.class, () -> provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Hugo")));
		assertEquals(FalhaRedeException.PARTIDA_JA_INICIADA, entrada.codigo());
		FalhaRedeException pronto = assertThrows(FalhaRedeException.class, () -> anfitriao.marcarPronto(false));
		assertEquals(FalhaRedeException.PARTIDA_JA_INICIADA, pronto.codigo());
	}

	@Test
	void reconexaoPreservaIdentidadeEEstado() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 3);
		Coletor eventosAnfitriao = new Coletor();
		anfitriao.assinar(eventosAnfitriao);
		SessaoRede convidado = provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Ivo"));
		Coletor eventosConvidado = new Coletor();
		convidado.assinar(eventosConvidado);

		((ProvedorRedeEmMemoria.SessaoTeste) convidado).desconectarParaTeste();
		assertFalse(convidado.conectada());
		assertThrows(FalhaRedeException.class, () -> convidado.enviar(mensagem("COMANDO", "x", 1)));

		((ProvedorRedeEmMemoria.SessaoTeste) convidado).reconectandoParaTeste();
		convidado.reconectar();
		assertTrue(convidado.conectada());
		assertEquals("J2", convidado.idJogador());
		assertTrue(eventosConvidado.conexoes.contains(EstadoConexaoRede.RECONECTANDO));
		assertEquals(EstadoConexaoRede.CONECTADO, convidado.estadoConexao());
		assertNotNull(eventosAnfitriao.ultimaSala());
	}

	@Test
	void publicacaoInternetEEspecificaDoAnfitriao() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 3);
		EnderecoPublico endereco = anfitriao.publicar("").get();
		assertTrue(endereco.internet());
		assertTrue(endereco.texto().startsWith("https://"));

		SessaoRede convidado = provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Joana"));
		java.util.concurrent.CompletionException falha = assertThrows(
				java.util.concurrent.CompletionException.class, () -> convidado.publicar("").join());
		assertEquals(FalhaRedeException.NAO_ANFITRIAO, ((FalhaRedeException) falha.getCause()).codigo());
	}

	@Test
	void validacaoDosTiposDaApi() {
		assertEquals("1.2", VersaoProtocolo.de("1.2").formato());
		assertTrue(V1.compativelCom(new VersaoProtocolo(1, 7)));
		assertFalse(V1.compativelCom(new VersaoProtocolo(2, 0)));
		assertThrows(IllegalArgumentException.class, () -> VersaoProtocolo.de("1"));
		assertThrows(IllegalArgumentException.class, () -> new EnderecoPublico("", 80));
		assertThrows(IllegalArgumentException.class, () -> new MensagemRede("jogo", V1, "T", "x", -1));
		assertThrows(IllegalArgumentException.class, () -> new EstadoSalaRede("S1", "jogo", V1, "sala", "J1",
				false, 3, 2, List.of()));
	}

	@Test
	void eventosSaoEntreguesEmOrdemPorSessao() throws Exception {
		ProvedorRedeEmMemoria provedor = provedor();
		SessaoRede anfitriao = hospedar(provedor, "", 4);
		List<Long> sequencias = new ArrayList<>();
		anfitriao.assinar(new OuvinteRede() {
			@Override
			public void aoReceberMensagem(MensagemRecebida mensagem) {
				sequencias.add(mensagem.mensagem().sequencia());
			}
		});
		SessaoRede convidado = provedor.entrar(
				OpcoesEntrada.de("jogo-teste", V1, "127.0.0.1", anfitriao.portaLocal(), "Kauã"));
		for (long i = 1; i <= 20; i++) {
			convidado.enviar(mensagem("COMANDO", "cmd-" + i, i));
		}
		assertEquals(20, sequencias.size());
		for (int i = 0; i < 20; i++) {
			assertEquals(i + 1L, sequencias.get(i));
		}
	}
}
