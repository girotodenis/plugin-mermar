package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JProgressBar;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecebimentoOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.gloria.AcabarComORum;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.EfeitoReacaoTesteEspecialista;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class PainelDecisaoGloriaTest {

	private static JButton botao(Container painel, String nome) {
		for (Component componente : painel.getComponents()) {
			if (componente instanceof JButton botao && nome.equals(botao.getName())) {
				return botao;
			}
			if (componente instanceof Container filho) {
				JButton encontrado = botao(filho, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static JCheckBox caixa(Container painel, String nome) {
		for (Component componente : painel.getComponents()) {
			if (componente instanceof JCheckBox caixa && nome.equals(caixa.getName())) {
				return caixa;
			}
			if (componente instanceof Container filho) {
				JCheckBox encontrado = caixa(filho, nome);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static JComboBox<?> combo(Container painel) {
		for (Component componente : painel.getComponents()) {
			if (componente instanceof JComboBox<?> encontrado) {
				return encontrado;
			}
			if (componente instanceof Container filho) {
				JComboBox<?> encontrado = combo(filho);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	private static ModeloPartida decisao(String id, List<String> opcoes, List<Integer> dados) {
		JsonObject decisao = JsonObject.builder()
				.put("id", id)
				.put("jogador", "J1")
				.put("descricao", "Escolha uma opção")
				.putStrings("opcoes", opcoes)
				.put("dadosSelecionaveis", JsonArray.of(dados.stream()
						.map(indice -> (JsonValue) new JsonNumber(BigDecimal.valueOf(indice)))
						.toArray(JsonValue[]::new)))
				.build();
		return ModelosTeste.visao(JsonObject.builder()
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("decisaoPendente", decisao)
						.build())
				.build());
	}

	@Test
	void enviaOpcaoEDadosSelecionadosAoConfirmar() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		painel.atualizar(decisao("GLORIA_REATIVA_1", List.of("USAR", "NAO_USAR"), List.of(0, 1)));

		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		opcoes.setSelectedIndex(1);
		assertEquals("NÃO USAR", opcoes.getSelectedItem());
		caixa(painel, "dadoSelecionavel_1").setSelected(true);
		assertTrue(botao(painel, "confirmarDecisaoGloria").isEnabled());
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals("GLORIA_REATIVA_1", enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("NAO_USAR", enviados.get(0).getString("opcao").orElse(""));
		assertEquals(1, enviados.get(0).getArray("dados").orElseThrow().size());
		assertEquals(List.of(1), painel.dadosSelecionados());
	}

	@Test
	void preservaSelecaoQuandoMesmaDecisaoECancelaQuandoSome() {
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), evento -> { },
				() -> { });
		ModeloPartida estado = decisao("GLORIA_EFEITO_1", List.of("A", "B"), List.of(2));
		painel.atualizar(estado);
		caixa(painel, "dadoSelecionavel_2").setSelected(true);
		painel.atualizar(estado);
		assertEquals(List.of(2), painel.dadosSelecionados());

		painel.atualizar(ModelosTeste.visao(JsonObject.builder()
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build()));
		assertEquals("", painel.decisaoId());
		assertFalse(botao(painel, "confirmarDecisaoGloria").isEnabled());
	}


	private static ModeloPartida decisaoReparo(String id, List<String> opcoes, JsonObject danos,
			int tripulacaoAtual, int canhoesAtuais) {
		JsonObject decisao = JsonObject.builder()
				.put("id", id)
				.put("jogador", "J1")
				.put("descricao", "Salve o que puder: distribua até 3 pontos de reparo")
				.putStrings("opcoes", opcoes)
				.build();
		JsonObject navio = JsonObject.builder()
				.put("rigidez", BigDecimal.valueOf(4))
				.put("carga", BigDecimal.valueOf(4))
				.put("tripulacao", BigDecimal.valueOf(3))
				.put("canhoes", BigDecimal.valueOf(canhoesAtuais))
				.build();
		JsonObject recursos = JsonObject.builder()
				.put("navio", navio)
				.put("tripulacaoAtual", BigDecimal.valueOf(tripulacaoAtual))
				.put("danos", danos)
				.build();
		return ModelosTeste.visao(JsonObject.builder()
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", recursos)
						.put("decisaoPendente", decisao)
						.build())
				.build());
	}

	private static ModeloPartida decisaoInterrogar(String id, String descricao, List<String> opcoes,
			JsonObject rumores) {
		JsonObject decisao = JsonObject.builder()
				.put("id", id)
				.put("jogador", "J1")
				.put("descricao", descricao)
				.putStrings("opcoes", opcoes)
				.build();
		JsonObject recursos = JsonObject.builder()
				.put("rumores", JsonArray.of(rumores))
				.build();
		return ModelosTeste.visao(JsonObject.builder()
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("recursos", recursos)
						.put("decisaoPendente", decisao)
						.build())
				.build());
	}

	@Test
	void selecaoDeInterrogarExibeRumorAtualNovoEDescarte() {
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), evento -> { },
				() -> { });
		JsonObject rumoresAtuais = JsonObject.builder()
				.put("id", "CARTA-RUMOR-01")
				.put("nome", "O covarde")
				.build();
		painel.atualizar(decisaoInterrogar(Partida.DECISAO_GLORIA_INTERROGAR + "1",
				"Interrogar: comprar um rumor por 2 ouro(s)? Limite de rumores: 1. Rumor atual: 'O covarde'.",
				List.of(Partida.OPCAO_NAO_USAR, "COMPRAR"), rumoresAtuais));

		assertTrue(painel.rumorInterrogarVisivel());
		assertTrue(painel.textoRumorInterrogar().contains("O covarde"),
				painel.textoRumorInterrogar());
		assertTrue(painel.textoRumorInterrogar().contains("descartado"),
				painel.textoRumorInterrogar());
		@SuppressWarnings("unchecked")
		JComboBox<String> combo = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", combo.getItemAt(0));
		assertEquals("COMPRAR", combo.getItemAt(1));

		painel.atualizar(decisaoInterrogar(Partida.DECISAO_GLORIA_INTERROGAR + "ESCOLHA_2",
				"Interrogar: escolher qual rumor conservar (o não escolhido é descartado).",
				List.of("CARTA-RUMOR-01", "CARTA-RUMOR-02"), rumoresAtuais));

		assertTrue(painel.rumorInterrogarVisivel());
		String texto = painel.textoRumorInterrogar();
		assertTrue(texto.contains("O covarde"), texto);
		assertTrue(texto.contains("O COVARDE"), texto);
		assertTrue(texto.contains("ILHA DO TESOURO"), texto);
		assertTrue(texto.contains("descartado"), texto);
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoesRumor = (JComboBox<String>) combo(painel);
		assertEquals("O COVARDE", opcoesRumor.getItemAt(0));
		assertEquals("ILHA DO TESOURO", opcoesRumor.getItemAt(1));

		painel.atualizar(ModelosTeste.visao(JsonObject.builder()
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1").build())
				.build()));
		assertFalse(painel.rumorInterrogarVisivel());
	}

	@Test
	void selecaoDeReparosExibeLocaisPontosEBarrasAtualizadas() {
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), evento -> { },
				() -> { });
		JsonObject danos = JsonObject.builder()
				.put("casco", BigDecimal.ONE)
				.put("canhoes", BigDecimal.ONE)
				.put("tripulacao", BigDecimal.ONE)
				.build();
		List<String> opcoes = List.of(Partida.OPCAO_NAO_USAR, "CASCO", "CANHOES", "TRIPULACAO");
		painel.atualizar(decisaoReparo(Partida.DECISAO_GLORIA_REPARO + "1", opcoes, danos, 2, 2));

		assertTrue(painel.reparoVisivel());
		JProgressBar casco = painel.barraReparo(LocalImpacto.CASCO);
		assertEquals(4, casco.getMaximum());
		assertEquals(3, casco.getValue());
		assertTrue(casco.getString().contains("3/4"), casco.getString());
		assertTrue(casco.getString().contains("dano 1"), casco.getString());
		JProgressBar canhoes = painel.barraReparo(LocalImpacto.CANHOES);
		assertEquals(2, canhoes.getMaximum());
		assertEquals(1, canhoes.getValue());
		JProgressBar tripulacao = painel.barraReparo(LocalImpacto.TRIPULACAO);
		assertEquals(3, tripulacao.getMaximum());
		assertEquals(2, tripulacao.getValue());
		assertTrue(tripulacao.getString().contains("2/3"), tripulacao.getString());

		@SuppressWarnings("unchecked")
		JComboBox<String> combo = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", combo.getItemAt(0));
		assertEquals("CASCO", combo.getItemAt(1));
		assertEquals("CANHÕES", combo.getItemAt(2));
		assertEquals("TRIPULAÇÃO", combo.getItemAt(3));

		JsonObject reparado = JsonObject.builder()
				.put("casco", BigDecimal.ZERO)
				.put("canhoes", BigDecimal.ONE)
				.put("tripulacao", BigDecimal.ONE)
				.build();
		painel.atualizar(decisaoReparo(Partida.DECISAO_GLORIA_REPARO + "2", opcoes, reparado, 3, 2));
		assertEquals(4, painel.barraReparo(LocalImpacto.CASCO).getValue());
		assertTrue(painel.barraReparo(LocalImpacto.CASCO).getString().contains("4/4"),
				painel.barraReparo(LocalImpacto.CASCO).getString());
		assertEquals(3, painel.barraReparo(LocalImpacto.TRIPULACAO).getValue());
		assertTrue(painel.reparoVisivel());

		painel.atualizar(ModelosTeste.visao(JsonObject.builder()
				.put("visaoPrivada", JsonObject.builder().put("jogador", "J1")
						.put("decisaoPendente", JsonObject.builder()
								.put("id", "GLORIA_REATIVA_1").put("jogador", "J1")
								.put("descricao", "Escolha uma opção")
								.putStrings("opcoes", List.of("NAO_USAR")).build())
						.build())
				.build()));
		assertFalse(painel.reparoVisivel());
	}

	@Test
	void escolhaDeNpcExibeAlvosComNomeERotuloDeDirecao() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelEscolhaNpc painel = new PainelEscolhaNpc(CatalogoXml.carregar(), enviados::add, () -> { });
		painel.atualizar(decisao("GLORIA_ESCOLHA_NPC_1", List.of("Z02", "Z03"), List.of(0, 1)));

		assertEquals(List.of("Z02", "Z03"), painel.alvosDisponiveis());
		JComboBox<?> alvos = combo(painel);
		alvos.setSelectedIndex(1);
		for (Component componente : painel.getComponents()) {
			if (componente instanceof Container filho) {
				for (Component neto : filho.getComponents()) {
					if (neto instanceof javax.swing.JPanel combos) {
						for (Component item : combos.getComponents()) {
							if (item instanceof JComboBox<?> direcao && "direcaoNpc".equals(direcao.getName())) {
								direcao.setSelectedIndex(1);
							}
						}
					}
				}
			}
		}
		assertEquals("Z03", painel.opcaoSelecionada());
		assertEquals(Integer.valueOf(1), painel.direcaoSelecionada());
		assertTrue(painel.confirmar());
		assertEquals(1, enviados.size());
		assertEquals("GLORIA_ESCOLHA_NPC_1", enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("Z03", enviados.get(0).getString("opcao").orElse(""));
		assertEquals(1, enviados.get(0).getArray("dados").orElseThrow().size());
	}

	private static ModeloPartida decisaoComDescricao(String id, String descricao, List<String> opcoes,
			List<Integer> dados) {
		JsonObject decisao = JsonObject.builder()
				.put("id", id)
				.put("jogador", "J1")
				.put("descricao", descricao)
				.putStrings("opcoes", opcoes)
				.put("dadosSelecionaveis", JsonArray.of(dados.stream()
						.map(indice -> (JsonValue) new JsonNumber(BigDecimal.valueOf(indice)))
						.toArray(JsonValue[]::new)))
				.build();
		return ModelosTeste.visao(JsonObject.builder()
				.put("visaoPrivada", JsonObject.builder()
						.put("jogador", "J1")
						.put("decisaoPendente", decisao)
						.build())
				.build());
	}

	@Test
	void escolhaDoDiarioDoCapitaoExibeNavioZonasAdjacentesEEnviaDestino() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelEscolhaNpc painel = new PainelEscolhaNpc(CatalogoXml.carregar(), enviados::add, () -> { });
		String descricao = "Diário do capitão: o navio naval mais próximo é Capitão Naval (na zona Tortuga). "
				+ "Escolha a zona adjacente para mover 1 zona: Nassau, Havana. "
				+ "A carta será consumida ao confirmar; recuse para manter a carta.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_DIARIO + "1", descricao,
				List.of(Partida.OPCAO_NAO_USAR, "Z01", "Z02"), List.of()));

		assertEquals(Partida.DECISAO_GLORIA_DIARIO + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Diário do capitão"), painel.descricao());
		assertTrue(painel.descricao().contains("Capitão Naval"), painel.descricao());
		assertTrue(painel.descricao().contains("Tortuga"), painel.descricao());
		assertEquals(List.of(Partida.OPCAO_NAO_USAR, "Z01", "Z02"), painel.alvosDisponiveis());
		JComboBox<?> alvos = combo(painel);
		assertEquals("NÃO USAR", alvos.getItemAt(0));
		assertEquals("Nassau", alvos.getItemAt(1));
		assertEquals("Havana", alvos.getItemAt(2));
		alvos.setSelectedIndex(2);

		assertTrue(painel.confirmar());

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_DIARIO + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("Z02", enviados.get(0).getString("opcao").orElse(""));
		assertTrue(enviados.get(0).getArray("dados").isEmpty());
	}

	@Test
	void decisaoDeExploracaoHabilExibeRolagemOpcaoUsarEResultadoAtualizado() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Exploração hábil: o teste de Rastrear falhou (rolagem: 1, 1; 0 sucesso(s), "
				+ "resultado FALHA). Usar a carta considera a rolagem com 1 sucesso (resultado SUCESSO) e segue "
				+ "o encontro. Confirme para transformar a falha em sucesso e consumir a carta; recuse para "
				+ "manter a carta e a falha.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_REACAO_RASTREIO + "1", descricao,
				List.of(Partida.OPCAO_NAO_USAR, "USAR"), List.of()));

		assertEquals(Partida.DECISAO_GLORIA_REACAO_RASTREIO + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Exploração hábil"), painel.descricao());
		assertTrue(painel.descricao().contains("rolagem: 1, 1"), painel.descricao());
		assertTrue(painel.descricao().contains("resultado FALHA"), painel.descricao());
		assertTrue(painel.descricao().contains("resultado SUCESSO"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoes.getItemAt(0));
		assertEquals("USAR CARTA", opcoes.getItemAt(1));
		opcoes.setSelectedIndex(1);
		assertTrue(botao(painel, "confirmarDecisaoGloria").isEnabled());
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_REACAO_RASTREIO + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("USAR", enviados.get(0).getString("opcao").orElse(""));
		assertTrue(enviados.get(0).getArray("dados").isEmpty());
	}

	@Test
	void decisaoDeAcabarComORumExibePreviaDoSucessoEDescarteDeRum() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Acabar com o rum: o teste de Influência falhou (rolagem: 1; 0 sucesso(s), "
				+ "resultado FALHA). Usar a carta transforma o teste existente em SUCESSO (1 sucesso) sem nova "
				+ "rolagem. Você possui carga de RUM: escolher \"Descartar carga de RUM e manter a carta\" "
				+ "descarta 1 carga de RUM e mantém a carta na mão; escolher \"Usar carta\" descarta a carta. "
				+ "Recusar mantém a carta e a falha original.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_REACAO_TESTE + "1", descricao,
				List.of(Partida.OPCAO_NAO_USAR, "USAR", AcabarComORum.OPCAO_USAR_MANTER_CARTA),
				List.of()));

		assertEquals(Partida.DECISAO_GLORIA_REACAO_TESTE + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Acabar com o rum"), painel.descricao());
		assertTrue(painel.descricao().contains("resultado FALHA"), painel.descricao());
		assertTrue(painel.descricao().contains("SUCESSO (1 sucesso)"), painel.descricao());
		assertTrue(painel.descricao().contains("carga de RUM"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoes.getItemAt(0));
		assertEquals("USAR CARTA", opcoes.getItemAt(1));
		assertEquals("USAR CARTA — DESCARTAR RUM E MANTER CARTA", opcoes.getItemAt(2));
		opcoes.setSelectedIndex(2);
		assertTrue(botao(painel, "confirmarDecisaoGloria").isEnabled());
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_REACAO_TESTE + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals(AcabarComORum.OPCAO_USAR_MANTER_CARTA,
				enviados.get(0).getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeObservadorExibeRepetirUmDadoPorEspecialistaEEnviaEscolha() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add, () -> { });
		String descricao = "Observador: repetir 1 dado do teste de Rastrear (rolagem: 1, 1; 0 sucesso(s), "
				+ "resultado FALHA). Escolha \"Repetir 1 dado (Observador)\" e o dado a repetir "
				+ "(2 dado(s) no teste; 1 dado por teste); o teste existente é recalculado.";
		String opcao0 = EfeitoReacaoTesteEspecialista.opcaoRepetirDado("Observador", 0);
		String opcao1 = EfeitoReacaoTesteEspecialista.opcaoRepetirDado("Observador", 1);
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO + "1", descricao,
				List.of(opcao0, opcao1, Partida.OPCAO_NAO_USAR), List.of()));

		assertEquals(Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Observador"), painel.descricao());
		assertTrue(painel.descricao().contains("1 dado por teste"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("REPETIR 1 DADO (OBSERVADOR) — DADO 1", opcoes.getItemAt(0));
		assertEquals("REPETIR 1 DADO (OBSERVADOR) — DADO 2", opcoes.getItemAt(1));
		assertEquals("NÃO USAR", opcoes.getItemAt(2));
		opcoes.setSelectedIndex(1);
		assertTrue(botao(painel, "confirmarDecisaoGloria").isEnabled());
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_ESPECIALISTA_REACAO_RASTREIO + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals(opcao1, enviados.get(0).getString("opcao").orElse(""));
		assertTrue(enviados.get(0).getArray("dados").isEmpty());
	}

	@Test
	void decisaoDeVitimaDeInfluenciaExibeVencedorNacaoResultadoEEnviaAtribuicao() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Vítima de influência: J1 venceu um navio naval NPC; atribuir +1 nível de recompensa "
				+ "da nação ESPANHA a J1 (nível 1 → 2)? Confirme a atribuição para consumir a carta; recuse para "
				+ "manter a carta.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_VITIMA + "1", descricao,
				List.of(Partida.OPCAO_NAO_USAR, "ATRIBUIR"), List.of()));

		assertEquals(Partida.DECISAO_GLORIA_VITIMA + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Vítima de influência"), painel.descricao());
		assertTrue(painel.descricao().contains("J1"), painel.descricao());
		assertTrue(painel.descricao().contains("ESPANHA"), painel.descricao());
		assertTrue(painel.descricao().contains("nível 1 → 2"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoes.getItemAt(0));
		assertEquals("ATRIBUIR +1 RECOMPENSA", opcoes.getItemAt(1));
		opcoes.setSelectedIndex(1);
		assertTrue(botao(painel, "confirmarDecisaoGloria").isEnabled());
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_VITIMA + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("ATRIBUIR", enviados.get(0).getString("opcao").orElse(""));
		assertTrue(enviados.get(0).getArray("dados").isEmpty());
	}

	@Test
	void decisaoDeFugaDeEncontroComGrandeEscapadaExibeOpcaoENomeDaCarta() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Grande escapada: você foi encontrado por Rastrear por o jogador J1. "
				+ "Fugir antes do combate? Confirme para consumir a carta, evitar o combate e permanecer na zona; "
				+ "recuse para manter a carta e o combate ocorrer.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_FUGA_ENCONTRO + "1", descricao,
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-43"), List.of()));

		assertEquals(Partida.DECISAO_GLORIA_FUGA_ENCONTRO + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Grande escapada"), painel.descricao());
		assertTrue(painel.descricao().contains("Fugir antes do combate"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoes.getItemAt(0));
		assertEquals("GRANDE ESCAPADA", opcoes.getItemAt(1));
		assertFalse(opcoes.getItemAt(1).contains("CARTA-GLORIA"), opcoes.getItemAt(1));
		opcoes.setSelectedIndex(1);
		assertTrue(botao(painel, "confirmarDecisaoGloria").isEnabled());
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_FUGA_ENCONTRO + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("CARTA-GLORIA-43", enviados.get(0).getString("opcao").orElse(""));
		assertTrue(enviados.get(0).getArray("dados").isEmpty());
	}

	@Test
	void decisaoDeSubornoNoMarExibeCustoMotivoEOpcaoIndisponivel() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Suborno no mar: pagar 5 ouros para evitar a batalha contra o NPC hostil NPC-PI? "
				+ "Confirmar debita 5 ouros, descarta a carta e cancela o combate sem recompensa nem glória extra; "
				+ "o NPC permanece na zona. Recusar mantém a carta e o combate ocorre normalmente.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_SUBORNO + "1", descricao,
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-42"), List.of()));

		assertEquals(Partida.DECISAO_GLORIA_SUBORNO + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("pagar 5 ouros"), painel.descricao());
		assertTrue(painel.descricao().contains("NPC hostil NPC-PI"), painel.descricao());
		assertTrue(painel.descricao().contains("glória extra"), painel.descricao());
		assertTrue(painel.descricao().contains("permanece na zona"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoes.getItemAt(0));
		assertEquals("SUBORNO NO MAR", opcoes.getItemAt(1));
		assertFalse(opcoes.getItemAt(1).contains("CARTA-GLORIA"), opcoes.getItemAt(1));
		opcoes.setSelectedIndex(1);
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_SUBORNO + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("CARTA-GLORIA-42", enviados.get(0).getString("opcao").orElse(""));

		String indisponivel = "Suborno no mar indisponível: Suborno no mar exige 5 ouros para evitar a batalha. "
				+ "Recusar mantém a carta na mão e o combate contra o NPC NPC-PI ocorre normalmente.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_SUBORNO + "2", indisponivel,
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-42@INDISPONIVEL"), List.of()));

		assertTrue(painel.descricao().contains("indisponível"), painel.descricao());
		assertTrue(painel.descricao().contains("exige 5 ouros"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoesIndisponiveis = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoesIndisponiveis.getItemAt(0));
		assertEquals("SUBORNO NO MAR — INDISPONÍVEL", opcoesIndisponiveis.getItemAt(1));
	}

	@Test
	void decisaoDeEleFoiPorAliExibeOpcoesZonasAdjacentesEEnviaDestino() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Ele foi por ali: ao encontrar o NPC Capitão Pirata (NPC-PI) na zona Nassau; "
				+ "a batalha será evitada se você confirmar. Escolha \"EVITAR\" para evitar a batalha mantendo "
				+ "o NPC na zona, ou escolha uma zona marítima adjacente para movê-lo: Havana, Tortuga. "
				+ "Confirmar descarta a carta; recusar mantém a carta e o combate contra o NPC ocorre normalmente.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI + "1", descricao,
				List.of(Partida.OPCAO_NAO_USAR, "CARTA-GLORIA-52@EVITAR",
						"CARTA-GLORIA-52@MOVER@Z02", "CARTA-GLORIA-52@MOVER@Z04"),
				List.of()));

		assertEquals(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Ele foi por ali"), painel.descricao());
		assertTrue(painel.descricao().contains("Capitão Pirata (NPC-PI)"), painel.descricao());
		assertTrue(painel.descricao().contains("Nassau"), painel.descricao());
		assertTrue(painel.descricao().contains("Havana, Tortuga"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoes.getItemAt(0));
		assertEquals("ELE FOI POR ALI — EVITAR BATALHA (NPC PERMANECE)", opcoes.getItemAt(1));
		assertEquals("ELE FOI POR ALI — MOVER NPC PARA HAVANA", opcoes.getItemAt(2));
		assertEquals("ELE FOI POR ALI — MOVER NPC PARA TORTUGA", opcoes.getItemAt(3));
		assertFalse(opcoes.getItemAt(2).contains("CARTA-GLORIA"), opcoes.getItemAt(2));
		opcoes.setSelectedIndex(2);
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_ELE_FOI_POR_ALI + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("CARTA-GLORIA-52@MOVER@Z02", enviados.get(0).getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeTraidoExibePagarOuEscaparEEnviaOpcao() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Traído: o teste de Liderança de J1 falhou. Escolha \"Pagar 5 ouros e continuar a "
				+ "ação de porto\" ou \"Escapar pelo restante do turno\": pagar 5 ouros debita 5 ouros e "
				+ "mantém a ação de porto; escapar consome as ações restantes e encerra o turno.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO_ESCOLHA + "1",
				descricao, List.of("PAGAR_5_OUROS", "ESCAPAR"), List.of()));

		assertEquals(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO_ESCOLHA + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Traído"), painel.descricao());
		assertTrue(painel.descricao().contains("Liderança"), painel.descricao());
		assertTrue(painel.descricao().contains("pagar 5 ouros"), painel.descricao());
		assertTrue(painel.descricao().contains("ações restantes"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("PAGAR 5 OUROS E CONTINUAR", opcoes.getItemAt(0));
		assertEquals("ESCAPAR (ENCERRA O TURNO)", opcoes.getItemAt(1));
		opcoes.setSelectedIndex(1);
		assertTrue(botao(painel, "confirmarDecisaoGloria").isEnabled());
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO_ESCOLHA + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("ESCAPAR", enviados.get(0).getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeTraidoSemOuroExibePagarIndisponivelComMotivo() {
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), evento -> { },
				() -> { });
		String descricao = "Traído: o teste de Liderança de J1 falhou, mas pagar 5 ouros está indisponível "
				+ "(Pagar 5 ouros exige 5 ouros; você possui 4 ouro(s). Sem saldo suficiente, você é obrigado "
				+ "a escapar e encerrar o turno.) A única opção é escapar pelo restante do turno, consumindo "
				+ "as ações restantes e encerrando o turno.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO_ESCOLHA + "2",
				descricao, List.of("PAGAR_5_OUROS@INDISPONIVEL", "ESCAPAR"), List.of()));

		assertTrue(painel.descricao().contains("indisponível"), painel.descricao());
		assertTrue(painel.descricao().contains("5 ouros"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("PAGAR 5 OUROS — INDISPONÍVEL", opcoes.getItemAt(0));
		assertEquals("ESCAPAR (ENCERRA O TURNO)", opcoes.getItemAt(1));
	}

	@Test
	void decisaoDeContrabandoExibeTesteBonusEPerdaEEnviaUso() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Contrabando: você vendeu 2 carga(s) em Havana. Usar a carta descarta-a e testa "
				+ "Influência; cada sucesso soma 2 ouros por carga vendida. Em falha, a venda prossegue sem "
				+ "bônus e você perde o ouro ganho na venda de uma das cartas vendidas (sorteada entre elas). "
				+ "Recusar mantém a carta na mão.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_CONTRABANDO_VENDA + "1",
				descricao, List.of("NAO_USAR", "USAR"), List.of()));

		assertEquals(Partida.DECISAO_GLORIA_CONTRABANDO_VENDA + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Contrabando"), painel.descricao());
		assertTrue(painel.descricao().contains("Influência"), painel.descricao());
		assertTrue(painel.descricao().contains("2 ouros por carga vendida"), painel.descricao());
		assertTrue(painel.descricao().contains("perde o ouro"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoes.getItemAt(0));
		assertEquals("USAR CONTRABANDO (TESTAR INFLUÊNCIA)", opcoes.getItemAt(1));
		opcoes.setSelectedIndex(1);
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_CONTRABANDO_VENDA + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("USAR", enviados.get(0).getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeBrindemRapazesExibeAlvoEEnviaUso() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Brindem rapazes: J1 acabou de escolher uma ação de porto em Havana. Usar a "
				+ "carta escolhe J1 como alvo e descarta a carta; J1 testa Liderança e, em falha, sua "
				+ "tripulação vai a zero e ele perde uma carta de glória aleatória. Recusar mantém a carta "
				+ "na mão.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO + "3",
				descricao, List.of("NAO_USAR", "USAR"), List.of()));

		assertEquals(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO + "3", painel.decisaoId());
		assertTrue(painel.descricao().contains("Brindem rapazes"), painel.descricao());
		assertTrue(painel.descricao().contains("J1"), painel.descricao());
		assertTrue(painel.descricao().contains("Liderança"), painel.descricao());
		assertTrue(painel.descricao().contains("tripulação vai a zero"), painel.descricao());
		assertTrue(painel.descricao().contains("carta de glória"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("NÃO USAR", opcoes.getItemAt(0));
		assertEquals("USAR CARTA", opcoes.getItemAt(1));
		opcoes.setSelectedIndex(1);
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_REACAO_ACAO_PORTO + "3",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals("USAR", enviados.get(0).getString("opcao").orElse(""));
	}

	@Test
	void decisaoDeMotimExibeCustoTesteEPagamentoEMorteEEnviaEscolha() {
		List<EventoJogo> enviados = new ArrayList<>();
		PainelDecisaoGloria painel = new PainelDecisaoGloria(CatalogoXml.carregar(), enviados::add,
				() -> { });
		String descricao = "Motim: você recebeu 12 ouros de ouro base por venda. Escolha pagar 5 ouros "
				+ "para encerrar ou testar Liderança: em sucesso não paga; em falha paga 10 ouros ou morre. "
				+ "A carta será descartada.";
		painel.atualizar(decisaoComDescricao(Partida.DECISAO_GLORIA_MOTIM + "1", descricao,
				List.of(EfeitoRecebimentoOuro.OPCAO_PAGAR,
						EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA),
				List.of()));

		assertEquals(Partida.DECISAO_GLORIA_MOTIM + "1", painel.decisaoId());
		assertTrue(painel.descricao().contains("Motim"), painel.descricao());
		assertTrue(painel.descricao().contains("12 ouros de ouro base"), painel.descricao());
		assertTrue(painel.descricao().contains("pagar 5 ouros"), painel.descricao());
		assertTrue(painel.descricao().contains("Liderança"), painel.descricao());
		assertTrue(painel.descricao().contains("paga 10 ouros ou morre"), painel.descricao());
		@SuppressWarnings("unchecked")
		JComboBox<String> opcoes = (JComboBox<String>) combo(painel);
		assertEquals("PAGAR 5 OUROS", opcoes.getItemAt(0));
		assertEquals("TESTAR LIDERANÇA", opcoes.getItemAt(1));
		opcoes.setSelectedIndex(1);
		botao(painel, "confirmarDecisaoGloria").doClick();

		assertEquals(1, enviados.size());
		assertEquals(Partida.ACAO_RESOLVER_DECISAO, enviados.get(0).getString("acao").orElse(""));
		assertEquals(Partida.DECISAO_GLORIA_MOTIM + "1",
				enviados.get(0).getString("decisaoId").orElse(""));
		assertEquals(EfeitoRecebimentoOuro.OPCAO_TESTAR_LIDERANCA,
				enviados.get(0).getString("opcao").orElse(""));
	}
}
