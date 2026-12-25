package com.dsg.nexusmod.mermar.apresentacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class ControladorApresentacaoTest {

	private static ControladorPartida controlador(List<IntencaoJogo> enviadas) {
		return new ControladorPartida(intencao -> {
			enviadas.add(intencao);
			return enviadas.size();
		});
	}

	private static void assertCampo(IntencaoJogo intencao, String chave, String esperado) {
		assertEquals(esperado, intencao.documento().getString(chave).orElse(""),
				"campo '" + chave + "' da intenção " + intencao.acao());
	}

	@Test
	void traduzEventosDePreparacaoDraftEEncerramento() {
		ControladorPartida controlador = controlador(new ArrayList<>());

		IntencaoJogo navio = controlador.traduzir(new EventoJogo.EscolherNavio(null, "escuna"));
		assertCampo(navio, "acao", Preparacao.ACAO_ESCOLHER_NAVIO);
		assertCampo(navio, "navio", TipoNavio.ESCUNA.name());
		assertTrue(navio.documento().getString("capitao").isEmpty());

		IntencaoJogo navioComCapitao = controlador.traduzir(new EventoJogo.EscolherNavio("CAP-01", "CARAVELA"));
		assertCampo(navioComCapitao, "capitao", "CAP-01");
		assertCampo(navioComCapitao, "navio", TipoNavio.CARAVELA.name());

		IntencaoJogo draft = controlador.traduzir(new EventoJogo.EscolherCapitaoDraft("CAP-02"));
		assertCampo(draft, "acao", Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT);
		assertCampo(draft, "capitao", "CAP-02");

		IntencaoJogo sucessor = controlador.traduzir(new EventoJogo.EscolherSucessor("CAP-03", "GALEao"));
		assertCampo(sucessor, "acao", Partida.ACAO_ESCOLHER_SUCESSOR);
		assertCampo(sucessor, "capitao", "CAP-03");
		assertCampo(sucessor, "navio", TipoNavio.GALEAO.name());

		IntencaoJogo evento = controlador.traduzir(new EventoJogo.EscolherEvento("EV-01"));
		assertCampo(evento, "acao", Partida.ACAO_ESCOLHER_EVENTO);
		assertCampo(evento, "evento", "EV-01");

		IntencaoJogo carta = controlador.traduzir(new EventoJogo.AdicionarCartaTeste("missao", "CARTA-01"));
		assertCampo(carta, "acao", Partida.ACAO_ADICIONAR_CARTA_TESTE);
		assertCampo(carta, "tipo", "MISSAO");
		assertCampo(carta, "carta", "CARTA-01");

		IntencaoJogo recurso = controlador.traduzir(new EventoJogo.AdicionarRecursoTeste("OURO", "", 15));
		assertCampo(recurso, "acao", Partida.ACAO_ADICIONAR_RECURSO_TESTE);
		assertCampo(recurso, "tipo", "OURO");
		assertEquals(BigDecimal.valueOf(15), recurso.documento().getNumber("quantidade").orElseThrow());

		assertCampo(controlador.traduzir(new EventoJogo.Passar()), "acao", Partida.ACAO_PASSAR);
		assertCampo(controlador.traduzir(new EventoJogo.DeclararVitoria()), "acao", Partida.ACAO_DECLARAR_VITORIA);
		assertCampo(controlador.traduzir(new EventoJogo.Aposentar()), "acao", Partida.ACAO_APOSENTAR);
	}

	@Test
	void traduzEventosDeTurnoAcoesDecisoesEGloria() {
		ControladorPartida controlador = controlador(new ArrayList<>());

		IntencaoJogo abrirPorto = controlador.traduzir(new EventoJogo.AbrirAcaoPorto());
		assertCampo(abrirPorto, "acao", Partida.ACAO_PORTO);
		assertTrue(abrirPorto.documento().getString("atividade").isEmpty());

		IntencaoJogo consultar = controlador.traduzir(new EventoJogo.ConsultarCompra());
		assertCampo(consultar, "acao", Partida.ACAO_PORTO);
		assertCampo(consultar, "atividade", AcaoPorto.ATIVIDADE_COMPRAR);

		IntencaoJogo mover = controlador.traduzir(new EventoJogo.Mover("Z01", "P01"));
		assertCampo(mover, "acao", Partida.ACAO_MOVER);
		assertCampo(mover, "zona", "Z01");
		assertCampo(mover, "porto", "P01");

		IntencaoJogo moverSemPorto = controlador.traduzir(new EventoJogo.Mover("Z02", ""));
		assertCampo(moverSemPorto, "porto", "");

		IntencaoJogo rastrear = controlador.traduzir(new EventoJogo.Rastrear("J2"));
		assertCampo(rastrear, "acao", Partida.ACAO_RASTREAR);
		assertCampo(rastrear, "alvo", "J2");

		IntencaoJogo investigar = controlador.traduzir(new EventoJogo.InvestigarRumor("RUMOR-01"));
		assertCampo(investigar, "acao", Partida.ACAO_RASTREAR);
		assertTrue(investigar.documento().getBoolean("investigarRumor").orElse(false));
		assertCampo(investigar, "rumor", "RUMOR-01");

		IntencaoJogo resumo = controlador.traduzir(new EventoJogo.ConfirmarResumo("R4-J1-T2"));
		assertCampo(resumo, "acao", Partida.ACAO_CONFIRMAR_RESUMO);
		assertCampo(resumo, "resumoId", "R4-J1-T2");

		IntencaoJogo gloria = controlador.traduzir(new EventoJogo.UsarCartaGloria("CARTA-GLORIA-01"));
		assertCampo(gloria, "acao", Partida.ACAO_USAR_CARTA_GLORIA);
		assertCampo(gloria, "carta", "CARTA-GLORIA-01");

		IntencaoJogo decisao = controlador.traduzir(new EventoJogo.ResolverDecisao("DEC-01", "B", List.of(1, 2)));
		assertCampo(decisao, "acao", Partida.ACAO_RESOLVER_DECISAO);
		assertCampo(decisao, "decisaoId", "DEC-01");
		assertCampo(decisao, "opcao", "B");
		assertEquals(2, decisao.documento().getArray("dados").orElseThrow().size());

		IntencaoJogo perdao = controlador.traduzir(new EventoJogo.PagarPerdao("EVENTO-03", "inglaterra"));
		assertCampo(perdao, "acao", Partida.ACAO_PAGAR_PERDAO);
		assertCampo(perdao, "evento", "EVENTO-03");
		assertCampo(perdao, "nacao", "INGLATERRA");

		IntencaoJogo saque = controlador.traduzir(new EventoJogo.AplicarSaque("tudo"));
		assertCampo(saque, "acao", Partida.ACAO_APLICAR_SAQUE);
		assertCampo(saque, "modo", "TUDO");

		IntencaoJogo selecao = controlador.traduzir(new EventoJogo.AplicarSaqueSelecao(3,
				List.of("CARGA-01"), List.of("CARTA-01"), true, List.of("ARMA-01"),
				List.of("ESPECIALISTA-01"), true));
		assertCampo(selecao, "acao", Partida.ACAO_APLICAR_SAQUE);
		assertCampo(selecao, "modo", "SELECAO");
		assertEquals(3, selecao.documento().getNumber("ouro").orElseThrow().intValue());
		assertEquals(1, selecao.documento().getArray("cargas").orElseThrow().size());
		assertTrue(selecao.documento().getBoolean("rumor").orElse(false));
		assertTrue(selecao.documento().getBoolean("capturarNavio").orElse(false));
	}

	@Test
	void traduzEventosDeComercioEstaleiroRecrutamentoMissaoERumor() {
		ControladorPartida controlador = controlador(new ArrayList<>());

		IntencaoJogo vender = controlador.traduzir(new EventoJogo.Vender(List.of("CARGA-01")));
		assertCampo(vender, "acao", Partida.ACAO_PORTO);
		assertCampo(vender, "atividade", AcaoPorto.ATIVIDADE_VENDER);
		assertEquals("CARGA-01", vender.documento().getArray("cargas").orElseThrow().get(0).toJavaObject());

		IntencaoJogo comprar = controlador.traduzir(new EventoJogo.Comprar(List.of("OFERTA-1", "OFERTA-2")));
		assertCampo(comprar, "atividade", AcaoPorto.ATIVIDADE_COMPRAR);
		assertEquals(2, comprar.documento().getArray("cargas").orElseThrow().size());

		IntencaoJogo navio = controlador.traduzir(new EventoJogo.Estaleiro(
				AcaoPorto.SERVICO_COMPRAR_NAVIO, "caravela", null, null, null, null));
		assertCampo(navio, "atividade", AcaoPorto.ATIVIDADE_ESTALEIRO);
		assertCampo(navio, "servico", AcaoPorto.SERVICO_COMPRAR_NAVIO);
		assertCampo(navio, "navio", TipoNavio.CARAVELA.name());

		IntencaoJogo reparo = controlador.traduzir(new EventoJogo.Estaleiro(
				AcaoPorto.SERVICO_REPARAR, null, "CASCO", 2, null, null));
		assertCampo(reparo, "servico", AcaoPorto.SERVICO_REPARAR);
		assertCampo(reparo, "local", "CASCO");
		assertEquals(2, reparo.documento().getNumber("pontos").orElseThrow().intValue());

		IntencaoJogo arma = controlador.traduzir(new EventoJogo.Estaleiro(
				AcaoPorto.SERVICO_ARMA_ESPECIAL, null, null, null, "ARMA-01", "comprar"));
		assertCampo(arma, "servico", AcaoPorto.SERVICO_ARMA_ESPECIAL);
		assertCampo(arma, "arma", "ARMA-01");
		assertCampo(arma, "operacao", "COMPRAR");

		IntencaoJogo testar = controlador.traduzir(new EventoJogo.Recrutar("testar", null));
		assertCampo(testar, "atividade", AcaoPorto.ATIVIDADE_RECRUTAR);
		assertCampo(testar, "operacao", AcaoPorto.RECRUTAMENTO_TESTAR);

		IntencaoJogo confirmar = controlador.traduzir(new EventoJogo.Recrutar("confirmar", 2));
		assertCampo(confirmar, "operacao", AcaoPorto.RECRUTAMENTO_CONFIRMAR);
		assertEquals(2, confirmar.documento().getNumber("tripulantes").orElseThrow().intValue());

		IntencaoJogo cancelar = controlador.traduzir(new EventoJogo.Recrutar("cancelar", null));
		assertCampo(cancelar, "operacao", AcaoPorto.RECRUTAMENTO_CANCELAR);

		IntencaoJogo missao = controlador.traduzir(new EventoJogo.Missao("reivindicar", "CARTA-MISSAO-01"));
		assertCampo(missao, "atividade", AcaoPorto.ATIVIDADE_MISSAO);
		assertCampo(missao, "operacao", "REIVINDICAR");
		assertCampo(missao, "missao", "CARTA-MISSAO-01");

		IntencaoJogo progresso = controlador.traduzir(new EventoJogo.Missao("progresso", "CARTA-MISSAO-16"));
		assertCampo(progresso, "operacao", "PROGRESSO");
		assertCampo(progresso, "missao", "CARTA-MISSAO-16");

		IntencaoJogo rumor = controlador.traduzir(new EventoJogo.Rumor("obter"));
		assertCampo(rumor, "atividade", AcaoPorto.ATIVIDADE_RUMOR);
		assertCampo(rumor, "operacao", "OBTER");

		IntencaoJogo investigar = controlador.traduzir(new EventoJogo.Rumor("investigar"));
		assertCampo(investigar, "operacao", "INVESTIGAR");

		IntencaoJogo especialista = controlador.traduzir(new EventoJogo.ContratarEspecialista("CARTA-GLORIA-63"));
		assertCampo(especialista, "atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA);
		assertCampo(especialista, "carta", "CARTA-GLORIA-63");

		IntencaoJogo enterrar = controlador.traduzir(new EventoJogo.EnterrarOuro(12));
		assertCampo(enterrar, "atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO);
		assertEquals(12, enterrar.documento().getNumber("quantidade").orElseThrow().intValue());
	}

	@Test
	void rejeitaEventosInvalidosSemDecidirRegras() {
		ControladorPartida controlador = controlador(new ArrayList<>());

		assertThrows(IllegalArgumentException.class, () -> controlador.traduzir(new EventoJogo.Mover("", null)));
		assertThrows(IllegalArgumentException.class,
				() -> controlador.traduzir(new EventoJogo.ResolverDecisao("DEC-01", " ", List.of())));
		assertThrows(IllegalArgumentException.class,
				() -> controlador.traduzir(new EventoJogo.EnterrarOuro(0)));
		assertThrows(IllegalArgumentException.class,
				() -> controlador.traduzir(new EventoJogo.Estaleiro(" ", null, null, null, null, null)));
		assertThrows(IllegalArgumentException.class,
				() -> controlador.traduzir(new EventoJogo.Recrutar("CONFIRMAR", null)));
		assertThrows(IllegalArgumentException.class,
				() -> controlador.traduzir(new EventoJogo.PagarPerdao("EV-01", "NAO_EXISTE")));

		EventoJogo desconhecido = new EventoJogo() {
			@Override
			public ObjetoApresentacao dados() {
				return ObjetoApresentacao.builder().put("acao", "DESCONHECIDA").build();
			}
		};
		assertThrows(IllegalArgumentException.class, () -> controlador.despachar(desconhecido));
	}

	@Test
	void despachaPeloCanalEPropagaFalhaDeEnvio() throws IOException {
		List<IntencaoJogo> enviadas = new ArrayList<>();
		ControladorPartida controlador = new ControladorPartida(intencao -> {
			enviadas.add(intencao);
			if (enviadas.size() == 2) {
				throw new IOException("sala indisponível");
			}
			return enviadas.size();
		});
		ControladorPartida controladorFalha = new ControladorPartida(intencao -> {
			throw new IOException("sem conexão");
		});

		assertEquals(1, controlador.despachar(new EventoJogo.Passar()));
		assertEquals(Partida.ACAO_PASSAR, enviadas.get(0).acao());
		IOException erro = assertThrows(IOException.class,
				() -> controlador.despachar(new EventoJogo.DeclararVitoria()));
		assertEquals("sala indisponível", erro.getMessage());
		assertThrows(IOException.class, () -> controladorFalha.enviarIntencao(IntencaoJogo.aposentar()));
		assertThrows(NullPointerException.class, () -> controlador.enviarIntencao(null));
	}

	@Test
	void notificaOuvintesModelosEResultadosECancelaAssinatura() {
		ControladorPartida controlador = controlador(new ArrayList<>());
		List<String> eventos = new ArrayList<>();
		OuvinteTelaPartida primeiro = new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				eventos.add("partida:" + modelo.jogadorId());
			}

			@Override
			public void aoAtualizarSala(ModeloSala sala) {
				eventos.add("sala:" + (sala.snapshot() == null ? "" : sala.snapshot().id()));
			}

			@Override
			public void aoReceberResultado(ModeloResultado resultado) {
				eventos.add("resultado:" + resultado.sequencia() + ":" + resultado.detalhe());
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				eventos.add("erro:" + erro.codigo());
			}

			@Override
			public void aoMudarConexao(EstadoConexao estado, String detalhe) {
				eventos.add("conexao:" + estado + ":" + detalhe);
			}
		};
		AtomicInteger chamadasSegundo = new AtomicInteger();
		OuvinteTelaPartida segundo = new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				chamadasSegundo.incrementAndGet();
			}

			@Override
			public void aoAtualizarSala(ModeloSala sala) {
				chamadasSegundo.incrementAndGet();
			}
		};

		Assinatura assinaturaPrimeiro = controlador.assinar(primeiro);
		Assinatura assinaturaSegundo = controlador.assinar(segundo);
		assertEquals(2, controlador.quantidadeOuvintes());
		assertTrue(assinaturaPrimeiro.ativa());

		ControladorPartidaTestSupport.atualizarVisao(controlador, "J1");
		assertEquals("J1", controlador.modeloAtual().jogadorId());
		assertEquals("partida:J1", eventos.get(0));
		assertEquals(2, chamadasSegundo.get(), "atualizarVisão notifica partida e sala");

		assinaturaSegundo.cancelar();
		assinaturaSegundo.cancelar();
		assertFalse(assinaturaSegundo.ativa());
		assertEquals(1, controlador.quantidadeOuvintes());

		controlador.atualizarSala(ControladorPartidaTestSupport.sala("SALA-1"));
		controlador.receberResultado(new ResultadoJogo(true, false, 4,
				ObjetoJson.builder().put("detalhe", "Ação aplicada").build()));
		controlador.receberErro(new ErroJogo("OURO_INSUFICIENTE", "Ouro insuficiente"));
		controlador.atualizarConexao(EstadoConexao.CONECTADO, "Conectado");

		assertEquals(2, chamadasSegundo.get(), "assinatura cancelada não deve receber novas notificações");
		assertTrue(eventos.contains("sala:SALA-1"));
		assertTrue(eventos.contains("resultado:4:Ação aplicada"));
		assertTrue(eventos.contains("erro:OURO_INSUFICIENTE"));
		assertTrue(eventos.contains("conexao:CONECTADO:Conectado"));
		assertEquals(EstadoConexao.CONECTADO, controlador.salaAtual().conexao());

		controlador.limparCache();
		assertNull(controlador.modeloAtual());
		assertNull(controlador.salaAtual().snapshot());
		assertFalse(controlador.salaAtual().temSala());
		assertEquals(EstadoConexao.DESCONECTADO, controlador.salaAtual().conexao());

		assinaturaPrimeiro.cancelar();
		assertEquals(0, controlador.quantidadeOuvintes());
	}

	@Test
	void visaoPrivadaDeOutroJogadorERejeitadaAntesDaApresentacao() {
		ObjetoJson documento = ObjetoJson.builder()
				.put("visaoPublica", ObjetoJson.builder().put("estado", "EM_ANDAMENTO").build())
				.put("visaoPrivada", ObjetoJson.builder().put("jogador", "J2")
						.put("recursos", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(99)).build())
						.build())
				.build();
		IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
				() -> VisaoJogador.deDocumento("J1", documento));
		assertTrue(erro.getMessage().contains("outro jogador"));
	}

	private static final class ControladorPartidaTestSupport {

		private ControladorPartidaTestSupport() {
		}

		static void atualizarVisao(ControladorPartida controlador, String jogador) {
			ObjetoJson documento = ObjetoJson.builder()
					.put("visaoPublica", ObjetoJson.builder()
							.put("estado", "EM_ANDAMENTO")
							.put("jogadorAtivo", jogador)
							.put("acoesRestantes", BigDecimal.valueOf(3))
							.build())
					.put("visaoPrivada", ObjetoJson.builder()
							.put("jogador", jogador)
							.put("recursos", ObjetoJson.builder().put("ouro", BigDecimal.valueOf(10)).build())
							.build())
					.build();
			controlador.atualizarVisao(VisaoJogador.deDocumento(jogador, documento), null);
		}

		static SalaSnapshot sala(String id) {
			return new SalaSnapshot(id, "Sala Teste", Sala.Estado.INICIADA, 2, 5, false, "J1",
					List.of(new SalaSnapshot.Participante("J1", "Ana", true, true, true),
							new SalaSnapshot.Participante("J2", "Bruno", false, true, true)));
		}
	}
}
