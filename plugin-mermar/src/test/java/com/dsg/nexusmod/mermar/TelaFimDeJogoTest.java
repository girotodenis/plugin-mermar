package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;

class TelaFimDeJogoTest {

	private static ModeloPartida modelo(JsonObject publica) {
		JsonObject documento = JsonObject.builder()
				.put("visaoPublica", publica)
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build();
		return ModelosTeste.visao(documento).comNomesJogadores(Map.of("J1", "Ana", "J2", "Beto"));
	}

	private static JsonObject pontuacao(String jogador, int gloriaPublica, int ouroEnterrado,
			int pontosSecretos, int pontosTotais) {
		return JsonObject.builder()
				.put("jogador", jogador)
				.put("gloriaPublica", BigDecimal.valueOf(gloriaPublica))
				.put("ouroEnterrado", BigDecimal.valueOf(ouroEnterrado))
				.put("pontosSecretos", BigDecimal.valueOf(pontosSecretos))
				.put("pontosTotais", BigDecimal.valueOf(pontosTotais))
				.build();
	}

	private static JsonObject pontuacaoDetalhe(int gloriaPublica, int ouroEnterrado, int pontosSecretos,
			int pontosTotais, boolean atingiuMeta) {
		return JsonObject.builder()
				.put("gloriaPublica", BigDecimal.valueOf(gloriaPublica))
				.put("ouroEnterrado", BigDecimal.valueOf(ouroEnterrado))
				.put("pontosSecretos", BigDecimal.valueOf(pontosSecretos))
				.put("pontosTotais", BigDecimal.valueOf(pontosTotais))
				.put("atingiuMeta", atingiuMeta)
				.build();
	}

	private static JsonObject gloria(int ordem, String motivo, String descricao, int gloriaPublica,
			boolean cartaConcedida, int rodada) {
		return JsonObject.builder()
				.put("ordem", BigDecimal.valueOf(ordem))
				.put("motivo", motivo)
				.put("descricao", descricao)
				.put("gloriaPublica", BigDecimal.valueOf(gloriaPublica))
				.put("cartaConcedida", cartaConcedida)
				.put("rodada", BigDecimal.valueOf(rodada))
				.build();
	}

	/** Movimento no contrato final: delta assinado (depósito positivo; retirada/gasto negativo). */
	private static JsonObject movimento(int rodada, int delta, int totalAcumulado) {
		return JsonObject.builder()
				.put("rodada", BigDecimal.valueOf(rodada))
				.put("delta", BigDecimal.valueOf(delta))
				.put("totalAcumulado", BigDecimal.valueOf(totalAcumulado))
				.build();
	}

	/** Formato legado/tolerado: quantidade no lugar de delta. */
	private static JsonObject movimentoComQuantidade(int rodada, int quantidade, int totalAcumulado) {
		return JsonObject.builder()
				.put("rodada", BigDecimal.valueOf(rodada))
				.put("quantidade", BigDecimal.valueOf(quantidade))
				.put("totalAcumulado", BigDecimal.valueOf(totalAcumulado))
				.build();
	}

	private static JsonObject detalhe(String campoJogador, String jogador, int rodadaDeclaracao,
			JsonArray glorias, String campoOuro, JsonArray movimentos, JsonObject pontuacao) {
		JsonObject.Builder builder = JsonObject.builder()
				.put(campoJogador, jogador)
				.put("rodadaDeclaracao", BigDecimal.valueOf(rodadaDeclaracao))
				.put("glorias", glorias)
				.put(campoOuro, movimentos);
		if (pontuacao != null) {
			builder.put("pontuacao", pontuacao);
		}
		return builder.build();
	}

	private static JsonObject detalhePlano(String campoJogador, String jogador, int rodadaDeclaracao,
			int gloriaPublica, int ouroEnterrado, int pontosSecretos, int pontosTotais,
			JsonArray glorias, String campoOuro, JsonArray movimentos) {
		return JsonObject.builder()
				.put(campoJogador, jogador)
				.put("rodadaDeclaracao", BigDecimal.valueOf(rodadaDeclaracao))
				.put("gloriaPublica", BigDecimal.valueOf(gloriaPublica))
				.put("ouroEnterrado", BigDecimal.valueOf(ouroEnterrado))
				.put("pontosSecretos", BigDecimal.valueOf(pontosSecretos))
				.put("pontosTotais", BigDecimal.valueOf(pontosTotais))
				.put("atingiuMeta", true)
				.put("glorias", glorias)
				.put(campoOuro, movimentos)
				.build();
	}

	private static JsonObject causaGloria(String jogador, String descricao, int rodada) {
		return JsonObject.builder()
				.put("jogador", jogador)
				.put("descricao", descricao)
				.put("rodada", BigDecimal.valueOf(rodada))
				.build();
	}

	private static List<String> render(ModeloPartida modelo) throws Exception {
		List<String> textos = new ArrayList<>();
		SwingUtilities.invokeAndWait(() -> {
			TelaFimDeJogo tela = new TelaFimDeJogo(() -> { });
			tela.atualizar(modelo);
			coletarTextos(tela, textos);
		});
		return textos;
	}

	private static List<String> renderPainelJogador(ModeloPartida modelo, String nome) throws Exception {
		List<String> textos = new ArrayList<>();
		SwingUtilities.invokeAndWait(() -> {
			TelaFimDeJogo tela = new TelaFimDeJogo(() -> { });
			tela.atualizar(modelo);
			textos.addAll(painelDoJogador(tela, nome));
		});
		return textos;
	}

	private static void coletarTextos(Container raiz, List<String> textos) {
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JLabel label && label.getText() != null) {
				textos.add(label.getText());
			}
			if (componente instanceof Container container) {
				coletarTextos(container, textos);
			}
		}
	}

	/** Retorna os rótulos diretos do painel de um jogador (cabeçalho + pontuação + detalhes). */
	private static List<String> painelDoJogador(Container raiz, String nome) {
		List<String> encontrados = new ArrayList<>();
		for (Component componente : raiz.getComponents()) {
			if (componente instanceof JPanel painel && painel.getComponentCount() >= 2) {
				List<String> diretos = new ArrayList<>();
				for (Component filho : painel.getComponents()) {
					if (filho instanceof JLabel label && label.getText() != null) {
						diretos.add(label.getText());
					}
				}
				if (!diretos.isEmpty() && nome.equals(diretos.get(0))) {
					encontrados.addAll(diretos);
				}
			}
			if (componente instanceof Container container) {
				List<String> aninhados = painelDoJogador(container, nome);
				if (!aninhados.isEmpty() && encontrados.isEmpty()) {
					encontrados.addAll(aninhados);
				}
			}
		}
		return encontrados;
	}

	private static long contar(List<String> textos, String prefixo) {
		return textos.stream().filter(texto -> texto.startsWith(prefixo)).count();
	}

	@Test
	void vitoriaPorDeclaracaoDetalhaSomenteVencedorComRodadas() throws Exception {
		JsonObject publica = JsonObject.builder()
				.put("estado", "ENCERRADA")
				.put("resultado", JsonObject.builder()
						.put("condicaoEncerramento", "DECLARACAO_VITORIA")
						.put("motivoEncerramento", "Declaração de vitória registrada na rodada")
						.put("desempate", "Maior glória pública")
						.put("rodada", BigDecimal.valueOf(4))
						.put("meta", BigDecimal.valueOf(10))
						.putStrings("vencedores", List.of("J1"))
						.put("pontuacoes", JsonArray.of(
								pontuacao("J1", 6, 40, 4, 10),
								pontuacao("J2", 7, 20, 2, 9)))
						.put("detalhesVencedores", JsonArray.of(
								detalhe("jogador", "J1", 4,
										JsonArray.of(
												gloria(1, "COMBATE", "Combate vencido", 1, true, 1),
												gloria(2, "MISSAO", "Missão concluída", 2, false, 3)),
										"ouroEnterradoPorRodada",
										JsonArray.of(
												movimento(1, 20, 20),
												movimento(3, 20, 40)),
										pontuacaoDetalhe(6, 40, 4, 10, true))))
						.build())
				.put("gloriaCausas", JsonArray.of(
						causaGloria("J1", "Combate vencido", 1),
						causaGloria("J2", "CAUSA_PROIBIDA_J2", 2)))
				.build();
		ModeloPartida modelo = modelo(publica);

		List<String> todos = render(modelo);
		assertTrue(todos.contains("Vencedor: Ana"));
		assertTrue(todos.contains("Condição: DECLARACAO_VITORIA"));
		assertTrue(todos.contains("Motivo: Declaração de vitória registrada na rodada"));
		assertTrue(todos.contains("Desempate: Maior glória pública"));
		assertTrue(todos.contains("Rodada: 4"));
		assertTrue(todos.contains("Meta: 10 glórias"));
		assertFalse(todos.stream().anyMatch(texto -> texto.contains("CAUSA_PROIBIDA_J2")),
				"gloriaCausas não deve montar detalhamento para os demais jogadores");
		assertEquals(1, contar(todos, "Rodada da declaração:"),
				"apenas o vencedor tem a rodada da declaração");
		assertEquals(1, contar(todos, "Glórias públicas obtidas:"),
				"apenas o vencedor tem a lista de glórias");
		assertEquals(1, contar(todos, "Ouro enterrado (origem dos pontos ocultos):"),
				"apenas o vencedor tem a origem dos pontos ocultos");

		List<String> vencedor = renderPainelJogador(modelo, "Ana");
		assertEquals("Ana", vencedor.get(0));
		assertEquals("Glória pública: 6 | Ouro enterrado: 40 | Pontos secretos: 4 | Total: 10",
				vencedor.get(1));
		assertTrue(vencedor.contains("Rodada da declaração: 4"));
		assertTrue(vencedor.contains("Glórias públicas obtidas: 2"));
		assertTrue(vencedor.contains(
				"• Combate vencido — rodada 1 | acumulada 1 | carta de glória recebida"));
		assertTrue(vencedor.contains("• Missão concluída — rodada 3 | acumulada 2"));
		assertTrue(vencedor.contains("Ouro enterrado (origem dos pontos ocultos):"));
		assertTrue(vencedor.contains("• Rodada 1: +20 de ouro enterrado (total acumulado: 20)"));
		assertTrue(vencedor.contains("• Rodada 3: +20 de ouro enterrado (total acumulado: 40)"));

		List<String> demais = renderPainelJogador(modelo, "Beto");
		assertEquals(List.of("Beto",
				"Glória pública: 7 | Ouro enterrado: 20 | Pontos secretos: 2 | Total: 9"), demais,
				"jogador não vencedor aparece somente com nome e uma linha de pontuação");
	}

	@Test
	void vencedoresConjuntosRecebemDetalhamentoIndividualComDeltaAssinado() throws Exception {
		JsonObject publica = JsonObject.builder()
				.put("estado", "ENCERRADA")
				.put("resultado", JsonObject.builder()
						.put("condicaoEncerramento", "DECLARACAO_VITORIA")
						.put("motivoEncerramento", "Empate mantido após os desempates")
						.put("desempate", "Glória pública e ouro enterrado iguais")
						.put("rodada", BigDecimal.valueOf(5))
						.put("meta", BigDecimal.valueOf(10))
						.putStrings("vencedores", List.of("J1", "J2"))
						.put("pontuacoes", JsonArray.of(
								pontuacao("J1", 6, 40, 4, 10),
								pontuacao("J2", 6, 40, 4, 10)))
						.put("detalhesVencedores", JsonArray.of(
								detalhe("jogador", "J1", 4,
										JsonArray.of(gloria(1, "COMBATE", "Vitória naval de Ana", 1, false, 2)),
										"ouroEnterradoPorRodada",
										JsonArray.of(movimento(1, 20, 20), movimento(2, 20, 40)),
										pontuacaoDetalhe(6, 40, 4, 10, true)),
								detalhe("jogador", "J2", 5,
										JsonArray.of(gloria(1, "RUMOR", "Rumor de Beto", 1, false, 3)),
										"ouroEnterradoPorRodada",
										JsonArray.of(movimento(1, -10, 10), movimento(3, 30, 40)),
										pontuacaoDetalhe(6, 40, 4, 10, true))))
						.build())
				.build();
		ModeloPartida modelo = modelo(publica);

		List<String> todos = render(modelo);
		assertTrue(todos.contains("Vencedores conjuntos: Ana, Beto"));
		assertEquals(2, contar(todos, "Rodada da declaração:"));
		assertEquals(2, contar(todos, "Glórias públicas obtidas:"));

		List<String> ana = renderPainelJogador(modelo, "Ana");
		assertTrue(ana.contains("Rodada da declaração: 4"));
		assertTrue(ana.contains("• Vitória naval de Ana — rodada 2 | acumulada 1"));
		assertTrue(ana.contains("• Rodada 1: +20 de ouro enterrado (total acumulado: 20)"));
		assertTrue(ana.contains("• Rodada 2: +20 de ouro enterrado (total acumulado: 40)"));
		assertFalse(ana.stream().anyMatch(texto -> texto.contains("Rumor de Beto")));

		List<String> beto = renderPainelJogador(modelo, "Beto");
		assertTrue(beto.contains("Rodada da declaração: 5"));
		assertTrue(beto.contains("• Rumor de Beto — rodada 3 | acumulada 1"));
		assertTrue(beto.contains("• Rodada 1: -10 de ouro enterrado (total acumulado: 10)"),
				"retirada/gasto/sucessão aparece com sinal negativo");
		assertTrue(beto.contains("• Rodada 3: +30 de ouro enterrado (total acumulado: 40)"));
		assertFalse(beto.stream().anyMatch(texto -> texto.contains("Vitória naval de Ana")));
	}

	@Test
	void semVencedorMostraPontuacoesSemDetalhes() throws Exception {
		JsonObject publica = JsonObject.builder()
				.put("estado", "ENCERRADA")
				.put("resultado", JsonObject.builder()
						.put("condicaoEncerramento", "SEM_CARTA_EVENTO")
						.put("motivoEncerramento", "Baralho de eventos esgotado")
						.put("rodada", BigDecimal.valueOf(6))
						.put("meta", BigDecimal.valueOf(10))
						.putStrings("vencedores", List.of())
						.put("pontuacoes", JsonArray.of(
								pontuacao("J1", 5, 20, 2, 7),
								pontuacao("J2", 4, 10, 1, 5)))
						.build())
				.put("gloriaCausas", JsonArray.of(
						causaGloria("J1", "CAUSA_NAO_EXIBIDA", 1)))
				.build();
		ModeloPartida modelo = modelo(publica);

		List<String> todos = render(modelo);
		assertTrue(todos.contains("Sem vencedor"));
		assertTrue(todos.contains("Condição: SEM_CARTA_EVENTO"));
		assertTrue(todos.contains("Motivo: Baralho de eventos esgotado"));
		assertFalse(todos.stream().anyMatch(texto -> texto.contains("CAUSA_NAO_EXIBIDA")));
		assertEquals(0, contar(todos, "Rodada da declaração:"));
		assertEquals(0, contar(todos, "Glórias públicas obtidas:"));
		assertEquals(0, contar(todos, "Ouro enterrado (origem dos pontos ocultos):"));

		assertEquals(List.of("Ana",
				"Glória pública: 5 | Ouro enterrado: 20 | Pontos secretos: 2 | Total: 7"),
				renderPainelJogador(modelo, "Ana"));
		assertEquals(List.of("Beto",
				"Glória pública: 4 | Ouro enterrado: 10 | Pontos secretos: 1 | Total: 5"),
				renderPainelJogador(modelo, "Beto"));
	}

	@Test
	void encerramentoImediatoUsaPontuacaoAninhadaDoDetalheQuandoNaoHaPontuacoes() throws Exception {
		JsonObject publica = JsonObject.builder()
				.put("estado", "ENCERRADA")
				.put("resultado", JsonObject.builder()
						.put("condicaoEncerramento", "ENCERRAMENTO_IMEDIATO")
						.put("motivoEncerramento", "Sem capitão substituto")
						.put("rodada", BigDecimal.valueOf(3))
						.put("meta", BigDecimal.valueOf(10))
						.putStrings("vencedores", List.of("J1"))
						.put("detalhesVencedores", JsonArray.of(
								detalhe("jogador", "J1", 0,
										JsonArray.of(
												JsonObject.builder()
														.put("ordem", BigDecimal.valueOf(1))
														.put("motivo", "Missão concluída")
														.put("gloriaPublica", BigDecimal.valueOf(10))
														.put("rodada", BigDecimal.valueOf(2))
														.build()),
										"ouroEnterradoPorRodada", JsonArray.empty(),
										pontuacaoDetalhe(10, 0, 0, 10, true))))
						.build())
				.build();
		ModeloPartida modelo = modelo(publica);

		List<String> todos = render(modelo);
		assertTrue(todos.contains("Vencedor: Ana"));
		assertTrue(todos.contains("Condição: ENCERRAMENTO_IMEDIATO"));
		assertTrue(todos.contains("Motivo: Sem capitão substituto"));
		assertEquals(0, contar(todos, "Rodada da declaração:"),
				"quando rodadaDeclaracao é 0 (não declarou) a linha não é exibida");
		assertTrue(todos.contains("• Missão concluída — rodada 2 | acumulada 10"),
				"usa motivo como descrição de fallback quando descricao não está presente");
		assertTrue(todos.contains("Nenhum movimento de ouro enterrado registrado."));
		List<String> vencedor = renderPainelJogador(modelo, "Ana");
		assertEquals("Glória pública: 10 | Ouro enterrado: 0 | Pontos secretos: 0 | Total: 10",
				vencedor.get(1), "pontuação vem de detalhe.pontuacao quando resultado.pontuacoes está ausente");
	}

	@Test
	void toleraFormatoLegadoComQuantidadeEPontuacaoNoNivelDoDetalhe() throws Exception {
		JsonObject publica = JsonObject.builder()
				.put("estado", "ENCERRADA")
				.put("resultado", JsonObject.builder()
						.put("condicaoEncerramento", "ENCERRAMENTO_IMEDIATO")
						.put("motivoEncerramento", "Baralho de eventos esgotado")
						.put("rodada", BigDecimal.valueOf(2))
						.put("meta", BigDecimal.valueOf(10))
						.putStrings("vencedores", List.of("J2"))
						.put("detalhesVencedores", JsonArray.of(
								detalhePlano("jogadorId", "J2", 0, 8, 20, 2, 10,
										JsonArray.of(gloria(1, "MISSAO", "Missão de Beto", 8, false, 1)),
										"ouroEnterradoPorRodada",
										JsonArray.of(movimentoComQuantidade(2, 10, 0)))))
						.build())
				.build();
		ModeloPartida modelo = modelo(publica);

		List<String> todos = render(modelo);
		assertTrue(todos.contains("Vencedor: Beto"));
		assertTrue(todos.contains("• Rodada 2: +10 de ouro enterrado (total acumulado: 0)"),
				"fallback para quantidade e exibição do acumulado mesmo em zero");
		List<String> vencedor = renderPainelJogador(modelo, "Beto");
		assertEquals("Glória pública: 8 | Ouro enterrado: 20 | Pontos secretos: 2 | Total: 10",
				vencedor.get(1), "fallback para pontuação no nível do detalhe");
		assertEquals(0, contar(todos, "Rodada da declaração:"));
	}
}
