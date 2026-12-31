package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JToolTip;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.mermar.rede.AdaptadorProtocoloJson;

class InformacoesPanelTest {

	private static final class AleatoriedadeFixa implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			Collections.reverse(lista);
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Partida partidaRevelada() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-INFO", List.of("J1", "J2"), preparacao);
	}

	@Test
	void exibeIndicadoresRecursosPrivadosEHistoricoSemMisturarJogadores() {
		Partida partida = partidaRevelada();
		partida.definirEstadoPrivado("J1", AdaptadorProtocoloJson.paraNucleo(JsonObject.builder()
				.put("ouro", java.math.BigDecimal.valueOf(47))
				.put("carga", JsonArray.ofStrings(List.of("CARGA_A")))
				.put("cartas", JsonArray.ofStrings(List.of("GLORIA_A")))
				.put("missao", "MISSAO_A")
				.put("rumor", "RUMOR_A")
				.put("segredo", "SEGREDO_J1")
				.build()));
		partida.definirEstadoPrivado("J2", AdaptadorProtocoloJson.paraNucleo(JsonObject.builder().put("segredo", "SEGREDO_J2").build()));
		partida.registrarMensagemPrivada("J1", "MENSAGEM_PRIVADA_J1");
		partida.registrarMensagemPrivada("J2", "MENSAGEM_PRIVADA_J2");
		partida.anunciarEnterroOuro("J1", 20);
		partida.registrarEventoPublico("J1", "VENDA", "vendeu cargas na demanda");
		partida.definirDecisaoPendente("D1", "J1", "Escolher rota", List.of("Norte", "Sul"));

		InformacoesPanel painelJ1 = new InformacoesPanel();
		painelJ1.atualizar(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))),
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPrivadaPara("J1"))), ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));
		String indicadores = painelJ1.textoIndicadores();
		assertTrue(indicadores.contains("Rodada: 1"));
		String primeiroId = partida.preparacao().primeiroJogador();
		assertTrue(indicadores.contains("Jogador ativo: " + partida.preparacao().capitao(primeiroId).nome()));
		assertFalse(indicadores.contains("Jogador ativo: " + primeiroId), "id do jogador não deve aparecer");
		assertTrue(indicadores.contains("Ações restantes: 3"));
		assertTrue(indicadores.contains("Decisão pendente: SUA"));
		assertTrue(indicadores.contains("Norte, Sul"));

		String mesa = painelJ1.textoMesa();
		assertFalse(mesa.contains("MAPA PLACEHOLDER"));
		assertTrue(mesa.contains("Zonas: 17"));
		assertTrue(mesa.contains("Portos: 16"));
		assertTrue(mesa.contains("Missões expostas:"));
		assertTrue(mesa.contains("Glória pública:"));
		assertTrue(mesa.contains("Recompensas:"));
		assertTrue(mesa.contains("trilha: 20 fichas estruturadas"));
		assertFalse(mesa.contains("trilha pendente"));
		assertTrue(mesa.contains("Mercadores: 17"));
		assertTrue(mesa.contains("Navios públicos:"));

		String historico = painelJ1.textoHistorico();
		assertTrue(historico.contains("Venda"));
		assertFalse(historico.contains("VENDA"), "código interno da ação não deve aparecer");
		assertFalse(historico.contains("J1"), "id do jogador não deve aparecer no histórico");
		assertFalse(historico.contains("MENSAGEM_PRIVADA_J1"));
		String mensagens = painelJ1.textoMensagensPrivadas();
		assertTrue(mensagens.contains("MENSAGEM_PRIVADA_J1"));
		assertFalse(mensagens.contains("MENSAGEM_PRIVADA_J2"));
		assertFalse(historico.contains("SEGREDO_J1"));

		InformacoesPanel painelJ2 = new InformacoesPanel();
		painelJ2.atualizar(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J2"))),
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPrivadaPara("J2"))), ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J2"))));
		assertTrue(painelJ2.textoIndicadores().contains(
				"Decisão pendente: aguardando " + partida.preparacao().capitao("J1").nome()));
		assertFalse(painelJ2.textoIndicadores().contains("aguardando J1"));
		assertFalse(painelJ2.textoMensagensPrivadas().contains("MENSAGEM_PRIVADA_J1"));
		assertTrue(painelJ2.textoMensagensPrivadas().contains("MENSAGEM_PRIVADA_J2"));

		painelJ1.limpar();
		assertTrue(painelJ1.textoIndicadores().contains("Sem partida iniciada"));
	}

	@Test
	void trilhaDeRecompensasPendenteExibeMotivoNaMesa() {
		JsonObject publicaPendente = JsonObject.builder()
				.put("tabuleiro", JsonObject.builder()
						.put("trilhaRecompensas", JsonObject.builder()
								.put("placeholder", true)
								.put("aviso", "Mecânica de recompensa implementada; fichas oficiais pendentes (seção 19)")
								.put("motivoPlaceholder",
										"fichas sem dados mínimos: FICHA-RECOMPENSA-01 (nacionalidade, posicao, valor)")
								.build())
						.build())
				.build();
		InformacoesPanel painel = new InformacoesPanel();
		painel.atualizar(ModelosTeste.objeto(publicaPendente), ModelosTeste.objeto(JsonObject.empty()), null);
		String mesa = painel.textoMesa();
		assertTrue(mesa.contains("trilha pendente:"));
		assertTrue(mesa.contains("FICHA-RECOMPENSA-01"));
		assertFalse(mesa.contains("trilha: 20 fichas estruturadas"));
	}

	@Test
	void indicadoresExibemHabilidadeProvisoriaOuPendenteDoCapitao() {
		Partida partida = partidaRevelada();
		JsonObject publica = AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"));

		JsonObject aplicavel = JsonObject.builder()
				.put("recursos", JsonObject.builder()
						.put("capitao", JsonObject.builder()
								.put("habilidade", JsonObject.builder()
										.put("codigo", "MODIFICACOES_POR_UM_OURO")
										.put("provisoriaAplicavel", true)
										.put("status", "PROVISORIA_APLICADA")
										.build())
								.build())
						.build())
				.build();
		InformacoesPanel painelAplicavel = new InformacoesPanel();
		painelAplicavel.atualizar(ModelosTeste.objeto(publica), ModelosTeste.objeto(aplicavel), null);
		assertTrue(painelAplicavel.textoIndicadores()
				.contains("Habilidade do capitão: MODIFICACOES_POR_UM_OURO (provisória aplicada)"));

		JsonObject pendente = JsonObject.builder()
				.put("recursos", JsonObject.builder()
						.put("capitao", JsonObject.builder()
								.put("habilidade", JsonObject.builder()
										.put("codigo", "CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL")
										.put("provisoriaAplicavel", false)
										.put("status", "PENDENTE")
										.put("motivoPlaceholder", "confirmação pendente: condicao-ausencia-recompensas")
										.build())
								.build())
						.build())
				.build();
		InformacoesPanel painelPendente = new InformacoesPanel();
		painelPendente.atualizar(ModelosTeste.objeto(publica), ModelosTeste.objeto(pendente), null);
		String indicadores = painelPendente.textoIndicadores();
		assertTrue(indicadores.contains("Habilidade do capitão: CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL (pendente)"));
		assertTrue(indicadores.contains("confirmação pendente"));
	}

	@Test
	void missoesExpostasExibemNomeDaCartaComZonaEDicaNoTamanhoCorreto() {
		Partida partida = partidaRevelada();
		Catalogo catalogo = CatalogoXml.carregar();
		List<String> rotulos = partida.preparacao().missoesReveladas().stream()
				.map(carta -> {
					String nome = carta.detalhes().nome();
					var zona = catalogo.mapa().portosPorId().get(carta.detalhes().local());
					return zona == null ? nome : nome + " (" + zona.nome() + ")";
				})
				.filter(rotulo -> rotulo != null && !rotulo.isBlank())
				.toList();
		assertFalse(rotulos.isEmpty(), "a preparação deve expor cartas de missão com nome");
		for (String rotulo : rotulos) {
			assertTrue(rotulo.contains(" ("), "o nome da missão deve vir com a zona entre parênteses: " + rotulo);
		}

		InformacoesPanel painel = new InformacoesPanel(catalogo);
		painel.atualizar(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))),
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPrivadaPara("J1"))), ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));

		assertEquals(rotulos, painel.nomesMissoesExpostas());
		String mesa = painel.textoMesa();
		assertTrue(mesa.contains("Missões expostas:"));
		for (String rotulo : rotulos) {
			assertTrue(mesa.contains(rotulo), "o nome da missão com a zona deve aparecer na mesa: " + rotulo);
		}
		assertFalse(mesa.contains("CARTA-MISSAO-"), "os identificadores crus das cartas não devem aparecer");

		for (String rotuloMissao : rotulos) {
			JLabel rotulo = encontrarRotuloMissao(painel, rotuloMissao);
			assertNotNull(rotulo, "deve existir um rótulo com tooltip para a missão " + rotuloMissao);
			JToolTip dica = rotulo.createToolTip();
			assertEquals(new Dimension(CartasCatalogoPanel.LARGURA_CARTA, CartasCatalogoPanel.ALTURA_CARTA),
					dica.getPreferredSize(), "a dica deve mostrar a carta no tamanho do catálogo");
			dica.setSize(dica.getPreferredSize());
			dica.doLayout();
			BufferedImage imagem = new BufferedImage(dica.getWidth(), dica.getHeight(),
					BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = imagem.createGraphics();
			try {
				dica.paint(g);
			} finally {
				g.dispose();
			}
			assertTrue((imagem.getRGB(dica.getWidth() / 2, dica.getHeight() / 2) >>> 24) > 0,
					"a pré-visualização da carta deve ser desenhada na dica");
		}
	}

	private static JLabel encontrarRotuloMissao(Component componente, String rotuloMissao) {
		if (componente instanceof JLabel label && label.getToolTipText() != null
				&& label.getToolTipText().startsWith(rotuloMissao) && label.getText() != null
				&& label.getText().contains(rotuloMissao)) {
			return label;
		}
		if (componente instanceof Container container) {
			for (Component filho : container.getComponents()) {
				JLabel encontrado = encontrarRotuloMissao(filho, rotuloMissao);
				if (encontrado != null) {
					return encontrado;
				}
			}
		}
		return null;
	}

	@Test
	void naoExibeAvisoDeMapaPlaceholderComMapaConfirmado() {
		Partida partida = new Partida("M-INFO-OFICIAL", List.of("J1", "J2"),
				FixtureMapaOficial.preparacaoRevelada());
		InformacoesPanel painel = new InformacoesPanel();
		painel.atualizar(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))),
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPrivadaPara("J1"))), ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));
		assertFalse(painel.textoMesa().contains("MAPA PLACEHOLDER"));
		assertTrue(painel.textoMesa().contains("Zonas: 17"));
	}

	@Test
	void exibeDeclaracaoECondicaoDeEncerramentoComDesempate() {
		Partida partida = partidaRevelada();
		partida.tabuleiro().adicionarGloria("J1", 8);
		partida.anunciarEnterroOuro("J1", 20);
		partida.tabuleiro().adicionarGloria("J2", 8);
		partida.anunciarEnterroOuro("J2", 29);
		// Sincroniza o início da rodada/turno com a preparação revelada antes de
		// declarar (o domínio só aceita declaração na vez do jogador).
		partida.jogadorAtivo();
		partida.declararVitoria("J1");

		InformacoesPanel painel = new InformacoesPanel();
		painel.atualizar(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J2"))),
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPrivadaPara("J2"))), ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J2"))));
		assertTrue(painel.textoIndicadores().contains(
				"Declaração de vitória: " + partida.preparacao().capitao("J1").nome()));
		assertFalse(painel.textoIndicadores().contains("Declaração de vitória: J1"));
		assertTrue(painel.textoIndicadores().contains("ouro enterrado revelado 20"));

		while (!partida.encerrada()) {
			String ativo = partida.jogadorAtivo();
			partida.aplicarComando(ativo, partida.ultimaSequencia(ativo) + 1,
					AdaptadorProtocoloJson.paraComando(JsonObject.builder().put("acao", Partida.ACAO_PASSAR).build()));
		}

		painel.atualizar(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J2"))),
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPrivadaPara("J2"))), ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J2"))));
		String indicadores = painel.textoIndicadores();
		assertTrue(indicadores.contains("Condição de encerramento: DECLARACAO_VITORIA"));
		assertTrue(indicadores.contains("Desempate utilizado: OURO_ENTERRADO"));
		assertTrue(indicadores.contains("Vencedores: " + partida.preparacao().capitao("J2").nome()));
		assertFalse(indicadores.contains("Vencedores: J2"));
	}

	@Test
	void indicadoresExibemEventoConsolidadoEResolucaoAplicada() {
		Partida partida = partidaRevelada();
		JsonObject publica = AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"));
		InformacoesPanel painel = new InformacoesPanel();
		painel.atualizar(ModelosTeste.objeto(publica), ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPrivadaPara("J1"))), ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));

		String indicadores = painel.textoIndicadores();
		Partida.ResolucaoEvento resolucao = partida.ultimaResolucaoEvento().orElseThrow();
		String nomeEvento = partida.preparacao().catalogo().cartas().stream()
				.filter(carta -> carta.id().equals(resolucao.eventoId()))
				.map(carta -> carta.detalhes().nome())
				.filter(nome -> nome != null && !nome.isBlank())
				.findFirst().orElseThrow();
		assertTrue(indicadores.contains("Evento: " + nomeEvento));
		assertFalse(indicadores.contains(resolucao.eventoId()), "id da carta de evento não deve aparecer");
		assertFalse(indicadores.contains("efeito provisório aplicado"));
		assertFalse(resolucao.detalhe().isBlank());
		assertTrue(indicadores.contains("  → "));
	}
}
