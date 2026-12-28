package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class TelaResumoInicioTurnoTest {

	private static JsonObject itemMesa(String tipo, String texto) {
		return JsonObject.builder().put("tipo", tipo).put("texto", texto).build();
	}

	private static JsonObject acao(String acao, String texto) {
		return JsonObject.builder().put("acao", acao).put("texto", texto).build();
	}

	private static JsonObject grupo(String jogador, String capitao, String nacao, JsonArray acoes) {
		return JsonObject.builder()
				.put("jogador", jogador)
				.put("capitao", capitao)
				.put("nacao", nacao)
				.put("acoes", acoes)
				.build();
	}

	private static JsonObject payload(JsonArray mesa, JsonArray outros) {
		return payload(mesa, outros, "Sea Rover");
	}

	private static JsonObject payload(JsonArray mesa, JsonArray outros, String navioNome) {
		JsonObject.Builder navio = JsonObject.builder()
				.put("id", "NAVIO-J1")
				.put("tipoRotulo", "Galeão")
				.put("tripulacao", BigDecimal.valueOf(4));
		if (navioNome != null && !navioNome.isBlank()) {
			navio.put("nome", navioNome);
		}
		JsonObject publica = JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadorAtivo", "J1")
				.put("acoesRestantes", BigDecimal.valueOf(3))
				.put("rodada", BigDecimal.valueOf(4))
				.put("posicoes", JsonObject.builder()
						.put("J1", JsonObject.builder()
								.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
						.build())
				.put("tabuleiro", JsonObject.builder()
						.put("portos", JsonArray.of(JsonObject.builder()
								.put("id", "P02").put("nome", "Havana").build()))
						.put("gloriaPublica", JsonObject.builder().put("J1", BigDecimal.valueOf(2)).build())
						.put("trilhaGloria", JsonObject.builder().put("meta", BigDecimal.valueOf(10)).build())
						.build())
				.build();
		JsonObject recursos = JsonObject.builder()
				.put("capitao", JsonObject.builder().put("nome", "Edward Taylor").build())
				.put("navio", navio.build())
				.put("posicao", JsonObject.builder()
						.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
				.put("danos", JsonObject.builder()
						.put("carga", BigDecimal.ZERO).put("casco", BigDecimal.ZERO).build())
				.put("tripulacaoAtual", BigDecimal.valueOf(4))
				.put("carga", JsonArray.of(
						JsonObject.builder().put("id", "C1").put("mercadoria", "TABACO").build(),
						JsonObject.builder().put("id", "C2").put("mercadoria", "MADEIRA").build(),
						JsonObject.builder().put("id", "C3").put("mercadoria", "MADEIRA").build()))
				.put("ouro", BigDecimal.valueOf(1450))
				.put("missao", JsonObject.builder().put("nome", "Caçado").put("porto", "P02").build())
				.build();
		JsonObject resumo = JsonObject.builder()
				.put("id", "R4-J1-T2")
				.put("rodada", BigDecimal.valueOf(4))
				.put("turnoDoJogador", BigDecimal.valueOf(2))
				.put("lido", false)
				.put("mesa", mesa)
				.put("outrosJogadores", outros)
				.build();
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("resumoTurno", resumo)
				.put("recursos", recursos)
				.build();
		return JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", privada)
				.build();
	}

	private static JsonArray mesaPadrao() {
		return JsonArray.of(
				itemMesa("EVENTO_ATIVO", "A Tempestade: ventos fortes no Caribe"),
				itemMesa("DEMANDA", "Demanda trocada no porto Havana: agora Tecidos"));
	}

	private static JsonObject comRetornoPortoOrigem(JsonObject payload, String portoOrigem,
			String portoOrigemNome, String navio, String navioRotulo, boolean escolhaPendente,
			boolean noResumo) {
		JsonObject privada = payload.getObject("visaoPrivada").orElseThrow();
		JsonObject retorno = JsonObject.builder()
				.put("portoOrigem", portoOrigem)
				.put("portoOrigemNome", portoOrigemNome)
				.put("navio", navio)
				.put("navioRotulo", navioRotulo)
				.put("escolhaPendente", escolhaPendente)
				.build();
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			if (noResumo && "resumoTurno".equals(chave)) {
				JsonObject resumo = privada.getObject(chave).orElseThrow();
				JsonObject.Builder novoResumo = JsonObject.builder();
				for (String chaveResumo : resumo.keys()) {
					novoResumo.put(chaveResumo, resumo.get(chaveResumo));
				}
				novoResumo.put("retornoPortoOrigem", retorno);
				novaPrivada.put(chave, novoResumo.build());
			} else {
				novaPrivada.put(chave, privada.get(chave));
			}
		}
		if (!noResumo) {
			novaPrivada.put("retornoPortoOrigem", retorno);
		}
		return JsonObject.builder().put("visaoPublica", payload.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
	}

	private static JsonObject comNavioPreservado(JsonObject payload, String navio, String navioRotulo,
			String zona, String zonaNome, int danoTotal, boolean escolhaPendente, boolean noResumo) {
		JsonObject privada = payload.getObject("visaoPrivada").orElseThrow();
		JsonObject navioPreservado = JsonObject.builder()
				.put("navio", navio)
				.put("navioRotulo", navioRotulo)
				.put("zona", zona)
				.put("zonaNome", zonaNome)
				.put("danos", JsonObject.builder().put("casco", BigDecimal.ONE)
						.put("mastros", BigDecimal.valueOf(danoTotal - 1)).build())
				.put("danoTotal", BigDecimal.valueOf(danoTotal))
				.put("tripulacaoRecuperada", true)
				.put("escolhaPendente", escolhaPendente)
				.build();
		JsonObject.Builder novaPrivada = JsonObject.builder();
		for (String chave : privada.keys()) {
			if (noResumo && "resumoTurno".equals(chave)) {
				JsonObject resumo = privada.getObject(chave).orElseThrow();
				JsonObject.Builder novoResumo = JsonObject.builder();
				for (String chaveResumo : resumo.keys()) {
					novoResumo.put(chaveResumo, resumo.get(chaveResumo));
				}
				novoResumo.put("navioPreservado", navioPreservado);
				novaPrivada.put(chave, novoResumo.build());
			} else {
				novaPrivada.put(chave, privada.get(chave));
			}
		}
		if (!noResumo) {
			novaPrivada.put("navioPreservado", navioPreservado);
		}
		return JsonObject.builder().put("visaoPublica", payload.get("visaoPublica"))
				.put("visaoPrivada", novaPrivada.build()).build();
	}

	private static JsonArray outrosPadrao() {
		return JsonArray.of(grupo("J2", "Van der Meer", "HOLANDA", JsonArray.of(
				acao("MOVER", "Aportou em Curaçao"),
				acao("ACAO_PORTO", "Vendeu 3 carga(s) em Curaçao"))));
	}

	private static TelaResumoInicioTurno tela(List<Boolean> confirmacoes) {
		return new TelaResumoInicioTurno(CatalogoXml.carregar(), () -> confirmacoes.add(true),
				ModelosTeste.fonte(new BarramentoRede(Runnable::run)));
	}

	private static void pintar(TelaResumoInicioTurno tela) {
		tela.setSize(1180, 760);
		BufferedImage imagem = new BufferedImage(1180, 760, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			tela.paint(g);
		} finally {
			g.dispose();
		}
	}

	@Test
	void telaExibeMesaAcoesDosOutrosJogadoresEStatusDoNavio() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaResumoInicioTurno tela = tela(confirmacoes);
		tela.iniciar(ModelosTeste.visao(payload(mesaPadrao(), outrosPadrao())));

		assertEquals("R4-J1-T2", tela.resumoId());
		assertEquals("RESUMO DO TURNO - INÍCIO DA SUA VEZ", tela.tituloTela());
		assertTrue(tela.textoCapitao().contains("EDWARD TAYLOR"));
		assertTrue(tela.textoSubcabecalho().contains("Galeão \"Sea Rover\""));
		assertTrue(tela.textoSubcabecalho().contains("Havana"));
		assertEquals("OURO: 1.450", tela.textoOuro());
		assertEquals("AÇÕES RESTANTES: 3/3", tela.textoAcoesRestantes());
		assertEquals("RODADA: 4", tela.textoRodada());

		String mesa = tela.textoEventosMesa();
		assertTrue(mesa.contains("EVENTO ATIVO: A Tempestade"));
		assertTrue(mesa.contains("TROCA DE DEMANDA: Demanda trocada no porto Havana"));
		assertTrue(tela.mesaAtualizada());

		String outros = tela.textoOutrosJogadores();
		assertTrue(outros.contains("Van der Meer (HOLANDA)"));
		assertTrue(outros.contains("Aportou em Curaçao"));
		assertTrue(outros.contains("Vendeu 3 carga(s) em Curaçao"));

		String status = tela.textoStatus();
		assertTrue(status.contains("Embarcação: Galeão \"Sea Rover\" (Intacto • Havana)"));
		assertTrue(status.contains("Tripulação: 4 / 4 (Completa)"));
		assertTrue(status.contains("Carga: 3 Mercadorias (1 Tabaco, 2 Madeiras)"));
		assertTrue(status.contains("Ouro no Baú: 1.450"));
		assertTrue(status.contains("Pontos de Glória: 2 / 10"));
		assertTrue(status.contains("Missão Ativa"));
		pintar(tela);
	}

	@Test
	void mesaVaziaEOutrosVaziosUsamTextosDeFallback() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaResumoInicioTurno tela = tela(confirmacoes);
		tela.iniciar(ModelosTeste.visao(payload(JsonArray.empty(), JsonArray.empty())));

		assertEquals("Sem alterações na mesa desde o seu último turno", tela.textoEventosMesa());
		assertEquals("Nenhuma ação registrada ainda", tela.textoOutrosJogadores());
		assertFalse(tela.mesaAtualizada());
		pintar(tela);
	}

	@Test
	void naoExibeIdTecnicoDoNavioNemMarcadorPlaceholder() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaResumoInicioTurno tela = tela(confirmacoes);
		tela.iniciar(ModelosTeste.visao(payload(
				JsonArray.of(itemMesa("EVENTO_ATIVO",
						"[placeholder] Pierre LeMoyne — capitão naval entra em Basse-Terre.")),
				JsonArray.empty(), null)));

		assertFalse(tela.textoSubcabecalho().contains("NAVIO-J1"));
		assertFalse(tela.textoStatus().contains("NAVIO-J1"));
		assertTrue(tela.textoStatus().contains("Embarcação: Galeão (Intacto • Havana)"));
		assertFalse(tela.textoEventosMesa().contains("[placeholder]"));
		assertTrue(tela.textoEventosMesa().contains("Pierre LeMoyne"));
		pintar(tela);
	}

	@Test
	void botaoEEscConfirmamUmaUnicaVez() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaResumoInicioTurno tela = tela(confirmacoes);
		tela.iniciar(ModelosTeste.visao(payload(mesaPadrao(), outrosPadrao())));
		assertFalse(tela.confirmado());

		tela.botaoConfirmar().doClick();
		tela.botaoConfirmar().doClick();
		assertEquals(1, confirmacoes.size(), "confirmar mais de uma vez não deve repetir o callback");
		assertTrue(tela.confirmado());
		assertTrue(tela.textoFeedback().contains("Resumo lido"));

		List<Boolean> confirmacoesEsc = new ArrayList<>();
		TelaResumoInicioTurno outra = tela(confirmacoesEsc);
		outra.iniciar(ModelosTeste.visao(payload(mesaPadrao(), outrosPadrao())));
		outra.getActionMap().get("mermar-voltar-mapa")
				.actionPerformed(new ActionEvent(outra, 0, "esc"));
		assertEquals(1, confirmacoesEsc.size());
		assertTrue(outra.confirmado());
	}

	@Test
	void statusExibeRetornoPendenteDoSobreviventeComPortoEEscolha() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaResumoInicioTurno tela = tela(confirmacoes);
		JsonObject base = payload(mesaPadrao(), outrosPadrao());
		tela.iniciar(ModelosTeste.visao(comRetornoPortoOrigem(base, "P02", "", "", "", true, false)));

		String status = tela.textoStatus();
		assertTrue(status.contains("Sobrevivente: retorno pendente no porto de origem (Havana)"),
				status);
		assertTrue(status.contains("escolha escuna ou caravela"), status);
		pintar(tela);
	}

	@Test
	void statusExibeRetornoDoSobreviventeComNavioEscolhido() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaResumoInicioTurno tela = tela(confirmacoes);
		JsonObject base = payload(mesaPadrao(), outrosPadrao());
		tela.iniciar(ModelosTeste.visao(comRetornoPortoOrigem(base, "P02", "", "CARAVELA", "",
				false, true)));

		String status = tela.textoStatus();
		assertTrue(status.contains("Sobrevivente: retorno no porto de origem (Havana) com Caravela"),
				status);
		pintar(tela);
	}

	@Test
	void statusExibeNavioPreservadoPorNavioComUmaHistoria() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaResumoInicioTurno tela = tela(confirmacoes);
		JsonObject base = payload(mesaPadrao(), outrosPadrao());
		tela.iniciar(ModelosTeste.visao(comNavioPreservado(base, "CARAVELA", "Caravela", "Z01",
				"Nassau", 2, false, true)));

		String status = tela.textoStatus();
		assertTrue(status.contains("Navio com uma história: Caravela preservada (danos: 2) em Nassau"),
				status);
		assertTrue(status.contains("o novo capitão inicia com ele e a tripulação recuperada"), status);
		pintar(tela);
	}

	@Test
	void statusExibeNavioPreservadoPendenteDeDecisao() {
		List<Boolean> confirmacoes = new ArrayList<>();
		TelaResumoInicioTurno tela = tela(confirmacoes);
		JsonObject base = payload(mesaPadrao(), outrosPadrao());
		tela.iniciar(ModelosTeste.visao(comNavioPreservado(base, "ESCUNA", "Escuna", "Z02",
				"Havana", 1, true, false)));

		String status = tela.textoStatus();
		assertTrue(status.contains("Navio com uma história: Escuna preservada (danos: 1) em Havana"),
				status);
		assertTrue(status.contains("responda à decisão"), status);
		pintar(tela);
	}

}
