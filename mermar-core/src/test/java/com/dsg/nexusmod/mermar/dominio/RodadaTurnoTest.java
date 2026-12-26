package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

class RodadaTurnoTest {

	private static ObjetoJson comando(String acao) {
		return ObjetoJson.builder().put("acao", acao).build();
	}

	private static ObjetoJson mover(String zona, String porto) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona);
		if (porto != null && !porto.isBlank()) {
			builder.put("porto", porto);
		}
		return builder.build();
	}

	@Test
	void inicioDeRodadaRespeitaOrdemDasEtapasECompraEvento() {
		List<String> chamadas = new ArrayList<>();
		Partida partida = FixtureFase06.partida();
		partida.definirGanchos(new GanchosPartida() {
			@Override
			public boolean verificarTrilhaMercadores(Partida p, int rodada) {
				chamadas.add("trilha:" + rodada);
				return false;
			}

			@Override
			public void ativarNpcs(Partida p, int rodada, Carta evento) {
				chamadas.add("npcs:" + evento.id());
			}

			@Override
			public Optional<JanelaSuspensao> resolverEvento(Partida p, int rodada, Carta evento) {
				chamadas.add("evento:" + evento.id());
				return Optional.empty();
			}
		});

		assertEquals(1, partida.rodada());
		assertEquals(List.of("trilha:1", "npcs:" + partida.rodadaAtual().evento().id(),
				"evento:" + partida.rodadaAtual().evento().id()), chamadas);
		Rodada rodada = partida.rodadaAtual();
		assertNotNull(rodada.evento());
		assertEquals("J1", rodada.jogadorAtual());
		assertEquals(List.of("J1", "J2"), rodada.ordem());
		assertEquals(List.of(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES, Rodada.Etapa.COMPRAR_EVENTO,
				Rodada.Etapa.ATIVAR_NPCS, Rodada.Etapa.RESOLVER_EVENTO, Rodada.Etapa.TURNOS),
				rodada.etapas().stream().map(Rodada.RegistroEtapa::etapa).toList());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertEquals(33, partida.preparacao().cartasRestantes(TipoCarta.EVENTO));
	}

	@Test
	void semCartaDeEventoEncerraPartidaAntesDosTurnos() {
		Preparacao preparacao = FixtureFase06.preparacaoRevelada();
		while (preparacao.comprarCarta(TipoCarta.EVENTO).isPresent()) {
			// esgota o baralho de eventos
		}
		Partida partida = new Partida("M-06", List.of("J1", "J2"), preparacao, Dado.aleatorio());

		assertEquals(1, partida.rodada(), "a partida inicia a rodada ao sincronizar");
		partida.visaoPublicaPara("J1");
		assertTrue(partida.encerrada());
		assertEquals(Partida.MOTIVO_SEM_EVENTO, partida.motivoEncerramento());
		assertNull(partida.turnoAtual());
		assertEquals("", partida.jogadorAtivo());
		assertEquals(0, partida.acoesRestantes());
		Rodada rodada = partida.rodadaAtual();
		assertEquals(List.of(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES, Rodada.Etapa.COMPRAR_EVENTO),
				rodada.etapas().stream().map(Rodada.RegistroEtapa::etapa).toList());
		assertEquals("sem_carta", rodada.etapas().get(1).detalhe());
		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		assertEquals("ENCERRADA", publica.getString("estado").orElse(""));
		assertEquals(Partida.MOTIVO_SEM_EVENTO, publica.getString("motivoEncerramento").orElse(""));
		RegraJogoException encerrada = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1, comando(Partida.ACAO_PASSAR)));
		assertEquals(RegraJogoException.PARTIDA_ENCERRADA, encerrada.codigo());
	}

	@Test
	void turnoTemAteTresAcoesPassarEncerraEAvancaJogadorERodada() {
		Partida partida = FixtureFase06.partida();

		assertTrue(partida.aplicarComando("J1", 1, mover("Z01", "")).aplicado());
		assertEquals(2, partida.acoesRestantes());
		assertEquals("J1", partida.jogadorAtivo());
		assertTrue(partida.aplicarComando("J1", 2, mover("Z02", "")).aplicado());
		assertEquals(1, partida.acoesRestantes());

		Partida.ResultadoComando passou = partida.aplicarComando("J1", 3, comando(Partida.ACAO_PASSAR));
		assertTrue(passou.aplicado());
		assertEquals("J2", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertEquals(1, partida.rodada());

		RegraJogoException foraDoTurno = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 4, comando(Partida.ACAO_PASSAR)));
		assertEquals(RegraJogoException.FORA_DO_TURNO, foraDoTurno.codigo());

		Partida.ResultadoComando passouJ2 = partida.aplicarComando("J2", 1, comando(Partida.ACAO_PASSAR));
		assertTrue(passouJ2.aplicado());
		assertEquals(2, partida.rodada());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertEquals(32, partida.preparacao().cartasRestantes(TipoCarta.EVENTO));

		Partida.ResultadoComando resultadoJ1 = partida.aplicarComando("J1", 5, comando(Partida.ACAO_PASSAR));
		assertTrue(resultadoJ1.aplicado());
		assertEquals("J2", resultadoJ1.resultado().getString("jogadorAtivo").orElse(""));
		assertEquals(3, resultadoJ1.resultado().getNumber("acoesRestantes").orElseThrow().intValue());
	}

	@Test
	void acaoDePortoLimitedAUmaPorTurnoEExigePorto() {
		Partida partida = FixtureFase06.partida();

		assertTrue(partida.aplicarComando("J1", 1, comando(Partida.ACAO_PORTO)).aplicado());
		assertEquals(2, partida.acoesRestantes());
		assertTrue(partida.turnoAtual().acaoPortoUtilizada());

		RegraJogoException limite = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 2, comando(Partida.ACAO_PORTO)));
		assertEquals(RegraJogoException.ACAO_PORTO_LIMITE, limite.codigo());
		assertEquals(2, partida.acoesRestantes());

		assertTrue(partida.aplicarComando("J1", 3, mover("Z01", "")).aplicado());
		assertTrue(partida.aplicarComando("J1", 4, comando(Partida.ACAO_PASSAR)).aplicado());
		assertEquals("J2", partida.jogadorAtivo());

		assertTrue(partida.aplicarComando("J2", 1, mover("Z02", "")).aplicado());
		RegraJogoException foraDePorto = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J2", 2, comando(Partida.ACAO_PORTO)));
		assertEquals(RegraJogoException.ACAO_PORTO_INVALIDA, foraDePorto.codigo());
		assertEquals(2, partida.acoesRestantes());
	}

	@Test
	void outroJogadorNaoAgeForaDoTurnoMasPodeResolverDecisaoReativa() {
		Partida partida = FixtureFase06.partida();
		assertEquals("J1", partida.jogadorAtivo());

		int eventosAntes = partida.totalEventos();
		RegraJogoException j2Antes = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J2", 1, mover("Z02", "")));
		assertEquals(RegraJogoException.FORA_DO_TURNO, j2Antes.codigo());
		assertEquals(eventosAntes, partida.totalEventos());

		partida.definirDecisaoPendente("REACAO", "J2", "Responder janela reativa", List.of("ACEITAR"));
		ObjetoJson publica = partida.visaoPublicaPara("J1").paraJson();
		assertEquals("J2", publica.getString("aguardandoDecisaoDe").orElse(""));
		assertFalse(publica.toString().contains("Responder janela reativa"));
		ObjetoJson privadaJ1 = partida.visaoPrivadaPara("J1").paraJson();
		assertFalse(privadaJ1.contains("decisaoPendente"));
		ObjetoJson privadaJ2 = partida.visaoPrivadaPara("J2").paraJson();
		assertTrue(privadaJ2.getObject("decisaoPendente").isPresent());

		RegraJogoException j1Bloqueado = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1, comando(Partida.ACAO_PASSAR)));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, j1Bloqueado.codigo());

		Partida.ResultadoComando resolvido = partida.aplicarComando("J2", 2, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", "REACAO")
				.put("opcao", "ACEITAR")
				.build());
		assertTrue(resolvido.aplicado());
		assertNull(partida.decisaoPendente());
		assertEquals("J1", partida.jogadorAtivo());
		assertTrue(partida.aplicarComando("J1", 2, comando(Partida.ACAO_PASSAR)).aplicado());
		assertEquals("J2", partida.jogadorAtivo());
	}

	@Test
	void eventoQueExigeEscolhaSuspendeAntesDosTurnosERetomaSemRepetir() {
		List<String> continuacao = new ArrayList<>();
		List<String> chamadas = new ArrayList<>();
		Partida partida = FixtureFase06.partida();
		partida.definirGanchos(new GanchosPartida() {
			@Override
			public void ativarNpcs(Partida p, int rodada, Carta evento) {
				chamadas.add("npcs");
			}

			@Override
			public Optional<JanelaSuspensao> resolverEvento(Partida p, int rodada, Carta evento) {
				chamadas.add("resolver");
				return Optional.of(new JanelaSuspensao("EV1", "J1", "Escolher efeito do evento",
						List.of("A", "B"), opcao -> continuacao.add(opcao)));
			}
		});

		partida.rodada();
		assertEquals(List.of("npcs", "resolver"), chamadas);
		assertNotNull(partida.decisaoPendente());
		assertEquals("EV1", partida.decisaoPendente().id());
		assertNull(partida.turnoAtual());
		assertEquals("", partida.jogadorAtivo());
		assertEquals(List.of(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES, Rodada.Etapa.COMPRAR_EVENTO,
				Rodada.Etapa.ATIVAR_NPCS),
				partida.rodadaAtual().etapas().stream().map(Rodada.RegistroEtapa::etapa).toList());

		RegraJogoException bloqueado = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 1, mover("Z01", "")));
		assertEquals(RegraJogoException.AGUARDANDO_DECISAO, bloqueado.codigo());
		assertTrue(continuacao.isEmpty(), "suspensão não pode resolver sem escolha");

		RegraJogoException ilegal = assertThrows(RegraJogoException.class,
				() -> partida.aplicarComando("J1", 2, ObjetoJson.builder()
						.put("acao", Partida.ACAO_RESOLVER_DECISAO)
						.put("decisaoId", "EV1")
						.put("opcao", "X")
						.build()));
		assertEquals(RegraJogoException.DECISAO_INVALIDA, ilegal.codigo());
		assertNotNull(partida.decisaoPendente());

		Partida.ResultadoComando resolvido = partida.aplicarComando("J1", 3, ObjetoJson.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", "EV1")
				.put("opcao", "B")
				.build());
		assertTrue(resolvido.aplicado());
		assertNull(partida.decisaoPendente());
		assertEquals(List.of("B"), continuacao);
		assertEquals(List.of("npcs", "resolver"), chamadas, "resolução não repete efeitos já calculados");
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(3, partida.acoesRestantes());
		assertEquals(List.of(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES, Rodada.Etapa.COMPRAR_EVENTO,
				Rodada.Etapa.ATIVAR_NPCS, Rodada.Etapa.RESOLVER_EVENTO, Rodada.Etapa.TURNOS),
				partida.rodadaAtual().etapas().stream().map(Rodada.RegistroEtapa::etapa).toList());
	}
}
