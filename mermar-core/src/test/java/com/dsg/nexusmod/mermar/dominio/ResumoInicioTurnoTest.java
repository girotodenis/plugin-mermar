package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/** Cobre o contrato de dados do resumo de início de turno (UC-10). */
class ResumoInicioTurnoTest {

	private static Partida.ResultadoComando enviar(Partida partida, String jogador, ObjetoJson comando) {
		return partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, comando);
	}

	private static ObjetoJson passar() {
		return ObjetoJson.builder().put("acao", Partida.ACAO_PASSAR).build();
	}

	private static ObjetoJson confirmar(String resumoId) {
		return ObjetoJson.builder()
				.put("acao", Partida.ACAO_CONFIRMAR_RESUMO)
				.put("resumoId", resumoId)
				.build();
	}

	private static ObjetoJson resumo(Partida partida, String jogador) {
		return partida.visaoPrivadaPara(jogador).paraJson().getObject("resumoTurno").orElseThrow();
	}

	private static boolean mesaContem(ObjetoJson resumo, String tipo, String trecho) {
		for (ValorJson valor : resumo.getArray("mesa").orElseThrow().values()) {
			if (valor instanceof ObjetoJson item
					&& tipo.equals(item.getString("tipo").orElse(""))
					&& item.getString("texto").orElse("").contains(trecho)) {
				return true;
			}
		}
		return false;
	}

	@Test
	void primeiroTurnoGeraResumoNaoLidoComEventoAtivoESemAcoesDeOutros() {
		Partida partida = FixtureFase06.partida();
		ObjetoJson resumo = resumo(partida, "J1");

		assertEquals("R1-J1-T1", resumo.getString("id").orElse(""));
		assertFalse(resumo.getBoolean("lido").orElse(true));
		assertEquals(1, resumo.getNumber("rodada").orElseThrow().intValue());
		assertEquals(1, resumo.getNumber("turnoDoJogador").orElseThrow().intValue());
		assertTrue(resumo.getArray("outrosJogadores").orElseThrow().values().isEmpty());
		assertTrue(mesaContem(resumo, "EVENTO_ATIVO", ""), "evento ativo da rodada deve abrir a mesa");
		assertNotNull(partida.resumoInicioTurno("J1").orElse(null));
	}

	@Test
	void turnoSeguinteTrazAcoesDoOutroJogadorEMesaDoPeriodo() {
		Partida partida = FixtureFase06.partida();
		partida.visaoPrivadaPara("J1");

		assertTrue(enviar(partida, "J1", passar()).aplicado());
		assertEquals("J2", partida.jogadorAtivo());
		String detalhe = "Demanda trocada no porto P01 (Porto Teste): agora RUM";
		partida.registrarEventoPublico("J2", Partida.EVENTO_DEMANDA_TROCADA, detalhe);
		assertTrue(enviar(partida, "J2", passar()).aplicado());
		assertEquals("J1", partida.jogadorAtivo());

		ObjetoJson resumo = resumo(partida, "J1");
		assertTrue(mesaContem(resumo, "DEMANDA", "Demanda trocada"));
		ListaJson grupos = resumo.getArray("outrosJogadores").orElseThrow();
		assertEquals(1, grupos.size());
		ObjetoJson grupo = (ObjetoJson) grupos.get(0);
		assertEquals("J2", grupo.getString("jogador").orElse(""));
		ListaJson acoes = grupo.getArray("acoes").orElseThrow();
		assertEquals(1, acoes.size());
		ObjetoJson acao = (ObjetoJson) acoes.get(0);
		assertEquals(Partida.ACAO_PASSAR, acao.getString("acao").orElse(""));
		assertEquals("Passou a vez", acao.getString("texto").orElse(""));
		assertEquals(partida.totalEventos(), partida.marcoEventos("J1"),
				"marco do jogador avança para o fim dos eventos já consumidos");
	}

	@Test
	void confirmarResumoNaoConsomeAcaoNemEntraNoHistoricoEReenvioEDuplicado() {
		Partida partida = FixtureFase06.partida();
		String resumoId = resumo(partida, "J1").getString("id").orElseThrow();
		int eventosAntes = partida.totalEventos();
		int acoesAntes = partida.acoesRestantes();
		long sequencia = partida.ultimaSequencia("J1") + 1;

		Partida.ResultadoComando confirmacao = partida.aplicarComando("J1", sequencia,
				confirmar(resumoId));
		assertTrue(confirmacao.aplicado());
		assertFalse(confirmacao.duplicado());
		assertEquals(acoesAntes, partida.acoesRestantes());
		assertEquals(3, partida.acoesRestantes());
		assertEquals("J1", partida.jogadorAtivo());
		assertEquals(eventosAntes, partida.totalEventos(), "confirmação não entra no histórico público");
		assertFalse(partida.visaoPrivadaPara("J1").paraJson().getObject("resumoTurno").isPresent());

		Partida.ResultadoComando reenvio = partida.aplicarComando("J1", sequencia, confirmar(resumoId));
		assertTrue(reenvio.duplicado());
		assertFalse(reenvio.aplicado());
		assertEquals(eventosAntes, partida.totalEventos());
	}

	@Test
	void resumoNaoVazaIdsDeRumorMissaoNemMensagensPrivadas() {
		Partida partida = FixtureFase06.partida();
		partida.visaoPrivadaPara("J1");
		assertTrue(enviar(partida, "J1", passar()).aplicado());

		partida.registrarEventoPublico("J2", Partida.ACAO_PORTO,
				"Rumor verdadeiro resolvido: RUMOR-01");
		partida.registrarEventoPublico("J2", Partida.ACAO_PORTO,
				"Rumor CARTA-RUMOR-01 resolvido");
		partida.registrarEventoPublico("J2", Partida.ACAO_PORTO,
				"Missão MISSAO-01 concluída por J2");
		partida.registrarMensagemPrivada("J2", "SEGREDO_PRIVADO_DE_J2");
		assertTrue(enviar(partida, "J2", passar()).aplicado());

		String texto = resumo(partida, "J1").toString();
		assertFalse(texto.contains("RUMOR-01"), "resumo não pode expor carta de rumor");
		assertFalse(texto.contains("CARTA-RUMOR-01"), "resumo não pode expor id da carta de rumor");
		assertFalse(texto.contains("O covarde"), "resumo não pode expor o nome secreto do rumor");
		assertFalse(texto.contains("MISSAO-01"), "resumo não pode expor carta de missão");
		assertFalse(texto.contains("SEGREDO_PRIVADO_DE_J2"), "resumo não pode expor mensagem privada");
		assertTrue(texto.contains("Resolveu um rumor"));
		assertTrue(texto.contains("Cuidou de uma missão"));
	}

	@Test
	void vendaEmDemandaEmiteEventoPublicoDeTrocaDeDemanda() {
		Partida partida = FixtureFase07.partida();
		partida.definirEstadoPrivado("J1", ObjetoJson.builder()
				.put("carga", ListaJson.ofStrings(List.of("CARGA-01", "CARGA-02", "CARGA-03")))
				.build());
		Partida.ResultadoComando venda = enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargas", ListaJson.ofStrings(List.of("CARGA-01", "CARGA-02", "CARGA-03")))
				.build());
		assertTrue(venda.aplicado());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.EVENTO_DEMANDA_TROCADA.equals(evento.acao())));
	}

	@Test
	void resumoHumanizaIdsDeNpcZonaEPortoEmNomesCorretos() {
		Partida partida = FixtureFase06.partida();
		partida.visaoPrivadaPara("J1");
		assertTrue(enviar(partida, "J1", passar()).aplicado());

		partida.registrarEventoPublico("J2", "NPC_ENTRADA",
				"NPC N14 (Pierre LeMoyne) entrou na zona Z06");
		partida.registrarEventoPublico("J2", "EVENTO",
				"Aportou em P02 e avistou NPC N14 em Z06");
		assertTrue(enviar(partida, "J2", passar()).aplicado());

		String texto = resumo(partida, "J1").toString();
		assertFalse(texto.contains("N14"), "id de NPC não pode aparecer no resumo");
		assertFalse(texto.contains("Z06"), "id de zona não pode aparecer no resumo");
		assertFalse(texto.contains("P02"), "id de porto não pode aparecer no resumo");
		assertFalse(texto.contains("[placeholder]"));
		assertTrue(texto.contains("Pierre LeMoyne"));
		assertTrue(texto.contains("Basse-Terre"));
		assertTrue(texto.contains("Havana"));
	}

	@Test
	void escolherNavioDaPreparacaoNaoEntraComoAcaoPublicaDoTurno() {
		List<Partida.Evento> eventos = List.of(
				new Partida.Evento(1, "J2", Preparacao.ACAO_ESCOLHER_NAVIO, ""));
		ListaJson grupos = ResumoEventosPublicos.agruparOutrosJogadores(eventos, "J1",
				id -> id, id -> "", ResumoEventosPublicos.Nomes.IDENTIDADE);
		assertTrue(grupos.values().isEmpty());
	}

	@Test
	void reivindicarMissaoRevelaNovaMissaoComEventoPublico() {
		Partida partida = FixtureFase08.partida();
		partida.registrarMovimento("J1", partida.preparacao().zonaDoPorto("P01"), "P01");
		Partida.ResultadoComando reivindicou = enviar(partida, "J1", ObjetoJson.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("missao", "MISSAO-01")
				.build());
		assertTrue(reivindicou.aplicado());
		assertTrue(partida.eventos().stream()
				.anyMatch(evento -> Partida.EVENTO_MISSAO_REVELADA.equals(evento.acao())));
	}
}
