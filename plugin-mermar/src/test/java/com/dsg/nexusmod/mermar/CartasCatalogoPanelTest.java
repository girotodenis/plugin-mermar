package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CartasCatalogoPanelTest {

	private static CartasCatalogo.Atributo atributo(List<CartasCatalogo.Atributo> lista, String rotulo) {
		return lista.stream().filter(a -> a.rotulo().equalsIgnoreCase(rotulo)).findFirst().orElse(null);
	}

	private static String valor(List<CartasCatalogo.Atributo> lista, String rotulo) {
		CartasCatalogo.Atributo atributo = atributo(lista, rotulo);
		return atributo == null ? "" : atributo.valor();
	}

	@Test
	void telasDeCartasExibemTodosOsItensDoCatalogoComResumoProvisorio() {
		Catalogo catalogo = CatalogoXml.carregar();
		CartasCatalogoPanel eventos = new CartasCatalogoPanel(catalogo, TipoCarta.EVENTO);
		assertEquals(34, eventos.totalCartoes());
		assertEquals(catalogo.cartas(TipoCarta.EVENTO).stream().map(c -> c.id()).toList(), eventos.idsCartoes());
		assertTrue(eventos.textoResumo().contains("34 cartas"));
		assertTrue(eventos.textoResumo().contains("16 eventos e 18 NPCs"));
		assertFalse(eventos.textoResumo().contains("placeholder"));

		assertEquals(70, new CartasCatalogoPanel(catalogo, TipoCarta.GLORIA).totalCartoes());
		assertEquals(64, new CartasCatalogoPanel(catalogo, TipoCarta.CARGA).totalCartoes());
		assertEquals(25, new CartasCatalogoPanel(catalogo, TipoCarta.MISSAO).totalCartoes());
		assertEquals(25, new CartasCatalogoPanel(catalogo, TipoCarta.RUMOR).totalCartoes());

		CartasCatalogoPanel barcos = new CartasCatalogoPanel(catalogo);
		assertEquals(20, barcos.totalCartoes());
		assertEquals(catalogo.navios().stream().map(n -> n.id()).toList(), barcos.idsCartoes());
		assertTrue(barcos.textoResumo().contains("20 embarcações"));
		assertFalse(barcos.textoResumo().contains("placeholder"));
	}

	@Test
	void cartaoDeModificacaoTrazTipoEfeitoECopiaProvisoria() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.MODIFICACAO);
		assertEquals(16, painel.totalCartoes());
		CartasCatalogo.Dados modificacao = painel.dado("CARTA-MODIFICACAO-05");

		assertNotNull(modificacao);
		assertEquals("Casco reforçado", modificacao.titulo());
		assertEquals("CARTA-MODIFICACAO-05 · Modificação", modificacao.subtitulo());
		assertFalse(modificacao.placeholder());
		assertFalse(modificacao.texto().contains("[placeholder]"));
		assertEquals("Casco reforçado", valor(modificacao.atributos(), "Tipo"));
		assertTrue(valor(modificacao.atributos(), "Efeito").contains("absorver um impacto"));
		assertEquals("1", valor(modificacao.atributos(), "Absorve impacto"));
		assertEquals("3", valor(modificacao.atributos(), "Custo de reativação"));
		assertEquals("1/2", valor(modificacao.atributos(), "Cópia"));
		assertTrue(modificacao.pendencias().contains("direitos"));
	}

	@Test
	void cartaoDeArmaEspecialTrazTipoEfeitoESeloProvisorio() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.ARMA_ESPECIAL);
		assertEquals(12, painel.totalCartoes());
		CartasCatalogo.Dados arma = painel.dado("CARTA-ARMA_ESPECIAL-01");

		assertNotNull(arma);
		assertEquals("Ganchos", arma.titulo());
		assertEquals("CARTA-ARMA_ESPECIAL-01 · Arma especial", arma.subtitulo());
		assertFalse(arma.placeholder());
		assertFalse(arma.texto().contains("[placeholder]"));
		assertEquals("Ganchos", valor(arma.atributos(), "Tipo"));
		assertTrue(valor(arma.atributos(), "Efeito").contains("repetir"));
		assertEquals("Tipo confirmado", valor(arma.atributos(), "Situação"));
		assertEquals("1/4", valor(arma.atributos(), "Cópia"));
		assertTrue(valor(arma.atributos(), "Gatilho").contains("abordagem"));
		assertTrue(arma.pendencias().contains("direitos"));

		CartasCatalogo.Dados corrente = painel.dado("CARTA-ARMA_ESPECIAL-05");
		assertEquals("Tiros de corrente", valor(corrente.atributos(), "Tipo"));
		assertEquals("MASTROS", valor(corrente.atributos(), "Local do impacto"));
	}

	@Test
	void cartaoDeEventoTrazTextoLimpoDestaquesEMetadados() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.EVENTO);
		CartasCatalogo.Dados furacao = painel.dado("CARTA-EVENTO-13");

		assertNotNull(furacao);
		assertEquals("Furacão", furacao.titulo());
		assertEquals("CARTA-EVENTO-13 · Evento", furacao.subtitulo());
		assertFalse(furacao.placeholder());
		assertFalse(furacao.texto().contains("[placeholder]"));
		assertTrue(furacao.texto().startsWith("Furacão"));
		assertEquals("5", valor(furacao.destaques(), "Intensidade"));
		assertEquals("Tempestade", valor(furacao.atributos(), "Efeito"));
		assertEquals("Durante turnos", valor(furacao.atributos(), "Momento"));
		assertTrue(valor(furacao.atributos(), "Ativações").contains("Naval França Norte"));
		assertTrue(valor(furacao.atributos(), "Ativações").contains("Pirata Escuna Leste"));
		assertTrue(valor(furacao.atributos(), "Posição").contains("página"));
		assertTrue(furacao.pendencias().contains("momento condicao no mar"));
	}

	@Test
	void cartaoNpcTrazCategoriaNacaoEmbarcacaoEPericias() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.EVENTO);
		CartasCatalogo.Dados npc = painel.dado("CARTA-NPC-01");

		assertNotNull(npc);
		assertEquals("Philip van Almonde", npc.titulo());
		assertEquals("CARTA-NPC-01 · NPC", npc.subtitulo());
		assertEquals("Philip van Almonde (N01)", valor(npc.atributos(), "NPC"));
		assertEquals("Naval", valor(npc.atributos(), "Categoria"));
		assertEquals("Holanda", valor(npc.atributos(), "Nação"));
		assertEquals("Fragata", valor(npc.atributos(), "Embarcação"));
		assertTrue(valor(npc.atributos(), "Zona").contains("Z12"));
		assertEquals("Navegação 3 · Rastrear 3 · Liderança 2", valor(npc.atributos(), "Perícias"));
		assertEquals("Final da rodada da carta", valor(npc.atributos(), "Entrada"));
		assertTrue(npc.texto().startsWith("Philip van Almonde"));
	}

	@Test
	void cartaoDeGloriaDeEspecialistaTrazEspecialistaLocalEJanelas() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.GLORIA);
		CartasCatalogo.Dados especialista = painel.dado("CARTA-GLORIA-55");
		CartasCatalogo.Dados efeito = painel.dado("CARTA-GLORIA-01");

		assertEquals("Comissário: Luis Moreno", especialista.titulo());
		assertEquals("CARTA-GLORIA-55 · Especialista", especialista.subtitulo());
		assertEquals("Comissário de bordo", valor(especialista.atributos(), "Especialista"));
		assertTrue(valor(especialista.atributos(), "Local").contains("(P11)"));
		assertEquals("Fora de combate", valor(especialista.atributos(), "Janelas"));
		assertEquals("Luis Moreno", valor(especialista.atributos(), "Personagem"));
		String passivo = valor(especialista.atributos(), "Passivo");
		assertTrue(passivo.contains("+2 ouros extras por venda"), passivo);
		assertTrue(passivo.contains("Malandragem"), passivo);
		assertTrue(passivo.contains("carga ou ouro"), passivo);
		CartasCatalogo.Dados adrienComissario = painel.dado("CARTA-GLORIA-56");
		assertTrue(valor(adrienComissario.atributos(), "Passivo").contains("+2 ouros extras por venda"));

		assertEquals("CARTA-GLORIA-01 · Glória", efeito.subtitulo());
		assertEquals("Aprendiz adepto", valor(efeito.atributos(), "Efeito"));
		assertEquals("Efeito provisório aplicável", valor(efeito.atributos(), "Situação"));
		assertEquals("Especialista provisório (contratável)", valor(especialista.atributos(), "Situação"));

		CartasCatalogo.Dados navegar = painel.dado("CARTA-GLORIA-24");
		assertEquals("Efeito provisório aplicável", valor(navegar.atributos(), "Situação"));
		CartasCatalogo.Dados neblina = painel.dado("CARTA-GLORIA-12");
		assertEquals("Efeito provisório aplicável", valor(neblina.atributos(), "Situação"));
	}

	@Test
	void cartoesDeObservadorTrazemEspecialistaETextoDoEfeito() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.GLORIA);
		for (String cartaId : List.of("CARTA-GLORIA-67", "CARTA-GLORIA-68")) {
			CartasCatalogo.Dados observador = painel.dado(cartaId);
			assertEquals("Observador", valor(observador.atributos(), "Especialista"), cartaId);
			assertTrue(observador.texto().contains("Observador"), cartaId);
		}
		CartasCatalogo.Dados copia = painel.dado("CARTA-GLORIA-67");
		assertTrue(copia.texto().contains("Rastrear"), copia.texto());
		assertTrue(copia.texto().contains("Neblina"), copia.texto());
		assertTrue(copia.texto().contains("Escolta"), copia.texto());
	}

	@Test
	void cartaoDeMissaoTrazLocalConclusaoPericiaRecompensa() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.MISSAO);
		CartasCatalogo.Dados missao = painel.dado("CARTA-MISSAO-01");

		assertEquals("Caçado", missao.titulo());
		assertEquals("CARTA-MISSAO-01 · Missão", missao.subtitulo());
		assertTrue(valor(missao.atributos(), "Local").contains("(P04)"));
		assertTrue(valor(missao.atributos(), "Conclusão em").contains("(P16)"));
		assertEquals("Influência", valor(missao.atributos(), "Perícia"));
		assertEquals("Transporte entre portos", valor(missao.atributos(), "Conclusão"));
		assertEquals("15", valor(missao.destaques(), "Recompensa"));
		assertEquals("Influência + ao menos uma recompensa", valor(missao.atributos(), "Requisito"));
	}

	@Test
	void cartaoDeRumorTrazLocalAcaoPericiaRecompensa() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.RUMOR);
		CartasCatalogo.Dados rumor = painel.dado("CARTA-RUMOR-02");

		assertEquals("Ilha do tesouro", rumor.titulo());
		assertEquals("CARTA-RUMOR-02 · Rumor", rumor.subtitulo());
		assertTrue(valor(rumor.atributos(), "Local").contains("(Z09)"));
		assertEquals("Rastrear", valor(rumor.atributos(), "Ação"));
		assertEquals("Rastrear", valor(rumor.atributos(), "Perícia"));
		assertEquals("20", valor(rumor.destaques(), "Recompensa"));
		assertEquals("2", valor(rumor.atributos(), "Tripulação adversária"));
	}

	@Test
	void cartaoDeCargaTrazMercadoriaSaqueFugaEImpacto() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.CARGA);
		CartasCatalogo.Dados comida = painel.dado("CARTA-CARGA-01");
		CartasCatalogo.Dados mastros = painel.dado("CARTA-CARGA-03");

		assertEquals("Comida", comida.titulo());
		assertEquals("CARTA-CARGA-01 · Carga", comida.subtitulo());
		assertEquals("COMIDA", comida.mercadoria());
		assertEquals("1", valor(comida.destaques(), "Saque"));
		assertEquals("+1", valor(comida.destaques(), "Fuga"));

		assertEquals("Comida", mastros.titulo());
		assertEquals("3", valor(mastros.destaques(), "Saque"));
		assertEquals("1", valor(mastros.destaques(), "Mastros"));
		assertFalse(mastros.texto().contains("[placeholder]"));
	}

	@Test
	void cartaoDeBarcoTrazOsCincoAtributosETipo() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar());
		CartasCatalogo.Dados escuna = painel.dado("NAV-ESCUNA-01");
		CartasCatalogo.Dados galeao = painel.dado("NAV-GALEAO-01");

		assertEquals("Escuna", escuna.titulo());
		assertEquals("NAV-ESCUNA-01 · Embarcação", escuna.subtitulo());
		assertEquals("Escuna", valor(escuna.atributos(), "Tipo"));
		assertEquals("2", valor(escuna.destaques(), "Rigidez"));
		assertEquals("2", valor(escuna.destaques(), "Carga"));
		assertEquals("2", valor(escuna.destaques(), "Tripulação"));
		assertEquals("1", valor(escuna.destaques(), "Canhões"));
		assertEquals("4", valor(escuna.destaques(), "Manobra"));
		assertEquals("10 ouros", valor(escuna.atributos(), "Compra"));
		assertEquals("5 ouros", valor(escuna.atributos(), "Venda"));
		assertEquals("não informadas", valor(escuna.atributos(), "Miniaturas"));
		assertFalse(escuna.placeholder(), "cartão de Barcos consolidado");
		assertFalse(galeao.placeholder(), "cartão de Barcos consolidado");

		assertEquals("Galeão", galeao.titulo());
		assertNotNull(galeao.destaques());
		assertEquals(5, galeao.destaques().size());
	}

	@Test
	void cartoesTemDimensoesFixasEDistribuicaoEmMaisDeDuasColunas() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.EVENTO);
		painel.setSize(1300, 10);
		layoutRecursivo(painel);

		java.awt.Container grade = (java.awt.Container) painel.getComponent(1);
		List<java.awt.Component> cartoes = new java.util.ArrayList<>();
		for (java.awt.Component componente : grade.getComponents()) {
			cartoes.add(componente);
		}
		assertEquals(34, cartoes.size());
		for (java.awt.Component cartao : cartoes) {
			assertEquals(CartasCatalogoPanel.LARGURA_CARTA, cartao.getWidth());
			assertEquals(CartasCatalogoPanel.ALTURA_CARTA, cartao.getHeight());
			assertEquals(CartasCatalogoPanel.LARGURA_CARTA, cartao.getPreferredSize().width);
			assertEquals(CartasCatalogoPanel.ALTURA_CARTA, cartao.getPreferredSize().height);
		}
		int primeiraLinhaY = cartoes.get(0).getY();
		int colunas = 0;
		for (java.awt.Component cartao : cartoes) {
			if (cartao.getY() == primeiraLinhaY) {
				colunas++;
			}
		}
		assertEquals(4, colunas, "em 1300px de largura devem caber 4 cartões por linha");
		assertTrue(cartoes.get(1).getX() > cartoes.get(0).getX());
		assertTrue(cartoes.get(4).getY() > cartoes.get(0).getY());

		painel.setSize(1100, 10);
		layoutRecursivo(painel);
		primeiraLinhaY = cartoes.get(0).getY();
		colunas = 0;
		for (java.awt.Component cartao : cartoes) {
			if (cartao.getY() == primeiraLinhaY) {
				colunas++;
			}
		}
		assertEquals(3, colunas, "em 1100px de largura devem caber 3 cartões por linha");
	}

	@Test
	void pintaOsCartoesComIlustracoesEMoldurasSemErro() {
		CartasCatalogoPanel painel = new CartasCatalogoPanel(CatalogoXml.carregar(), TipoCarta.EVENTO);
		painel.setSize(1200, 1600);
		layoutRecursivo(painel);

		BufferedImage imagem = new BufferedImage(1200, 1600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = imagem.createGraphics();
		try {
			painel.paint(g2);
		} finally {
			g2.dispose();
		}
		assertTrue(contarPixelsNaoTransparentes(imagem) > 1000);
	}

	private static void layoutRecursivo(java.awt.Component componente) {
		componente.doLayout();
		if (componente instanceof java.awt.Container container) {
			for (java.awt.Component filho : container.getComponents()) {
				layoutRecursivo(filho);
			}
		}
	}

	private static int contarPixelsNaoTransparentes(BufferedImage imagem) {
		int total = 0;
		for (int y = 0; y < imagem.getHeight(); y += 4) {
			for (int x = 0; x < imagem.getWidth(); x += 4) {
				if ((imagem.getRGB(x, y) >>> 24) != 0) {
					total++;
				}
			}
		}
		return total;
	}
}
