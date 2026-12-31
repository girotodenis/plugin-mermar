package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.List;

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

class TabuleiroPanelVisaoTest {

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
		return new Partida("M-PANEL", List.of("J1", "J2"), preparacao);
	}

	@Test
	void mapaOficialNaoExibeMarcaPlaceholderNoPainel() {
		Partida partida = new Partida("M-PANEL-OFICIAL", List.of("J1", "J2"),
				FixtureMapaOficial.preparacaoRevelada());
		JsonObject publica = AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"));

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(publica), "J1");

		assertFalse(panel.isMapaPlaceholder());
		assertEquals("", panel.avisoMapa());
		assertEquals(17, panel.zonasRenderizadas().size());
		assertEquals(16, panel.portosRenderizados().size());
		assertEquals("Zona Teste 01", panel.zonasRenderizadas().get(0).nome());
		assertEquals("Porto Teste 01", panel.portosRenderizados().get(0).nome());
		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		assertNotEquals(0, imagem.getRGB(450, 300));
		panel.liberarRecursos();
	}

	@Test
	void renderizaZonasPortosENaviosPublicosComMapaConferido() {
		Partida partida = partidaRevelada();
		partida.registrarMovimento("J2", "Z02", "");
		JsonObject publica = AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"));

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(publica), "J1");

		assertFalse(panel.isMapaPlaceholder());
		assertEquals("", panel.avisoMapa());
		assertEquals(17, panel.zonasRenderizadas().size());
		assertEquals(16, panel.portosRenderizados().size());
		assertEquals(2, panel.naviosRenderizados().size());
		assertEquals("Nassau", panel.zonasRenderizadas().get(0).nome());
		assertEquals("Havana", panel.portosRenderizados().get(1).nome());

		TabuleiroPanel.NavioRender j1 = panel.naviosRenderizados().stream()
				.filter(navio -> navio.jogador().equals("J1")).findFirst().orElseThrow();
		TabuleiroPanel.NavioRender j2 = panel.naviosRenderizados().stream()
				.filter(navio -> navio.jogador().equals("J2")).findFirst().orElseThrow();
		assertEquals("PORTO", j1.local());
		assertTrue(j1.proprio());
		assertEquals("MAR", j2.local());
		assertEquals("Z02", j2.zona());
		assertFalse(j2.proprio());

		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		assertNotEquals(0, imagem.getRGB(0, 0));
		assertNotEquals(0, imagem.getRGB(450, 300));

		panel.limparVisao();
		assertTrue(panel.naviosRenderizados().isEmpty());
		assertEquals(17, panel.zonasRenderizadas().size());
		assertFalse(panel.isMapaPlaceholder());
		assertEquals("Nassau", panel.zonasRenderizadas().get(0).nome());
		panel.liberarRecursos();
	}

	@Test
	void modificacaoReveladaNoMapaExibeNomeDaCartaEmVezDoCodigo() {
		JsonObject modificacao = JsonObject.builder()
				.put("id", "CARTA-MODIFICACAO-08")
				.put("revelada", true)
				.put("viradaParaBaixo", false)
				.build();
		JsonObject porto = JsonObject.builder()
				.put("id", "P01")
				.put("nome", "Basse-Terre")
				.put("zona", "Z01")
				.put("nacionalidade", "FRANCA")
				.put("placeholder", false)
				.put("modificacao", modificacao)
				.build();
		JsonObject portoComNome = JsonObject.builder()
				.put("id", "P02")
				.put("nome", "Havana")
				.put("zona", "Z02")
				.put("nacionalidade", "ESPANHA")
				.put("placeholder", false)
				.put("modificacao", JsonObject.builder()
						.put("id", "CARTA-MODIFICACAO-05")
						.put("nome", "Casco reforçado")
						.put("revelada", true)
						.put("viradaParaBaixo", false)
						.build())
				.build();
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("zonas", JsonArray.of())
				.put("portos", JsonArray.of(porto, portoComNome))
				.put("navios", JsonArray.of())
				.build();

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		assertEquals("Porão estendido", panel.portosRenderizados().get(0).modificacaoTexto());
		assertEquals("Casco reforçado", panel.portosRenderizados().get(1).modificacaoTexto());
		panel.liberarRecursos();
	}

	@Test
	void rotulosDoMapaTrocamCodigosPorNomeDaZonaEPorto() {
		JsonObject zona = JsonObject.builder()
				.put("id", "Z01")
				.put("nome", "Z01")
				.put("possuiPorto", true)
				.put("placeholder", false)
				.putStrings("adjacentes", List.of())
				.build();
		JsonObject porto = JsonObject.builder()
				.put("id", "P01")
				.put("nome", "P01")
				.put("zona", "Z01")
				.put("nacionalidade", "INGLATERRA")
				.put("placeholder", false)
				.build();
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("zonas", com.dsg.nexusmod.json.JsonArray.of(zona))
				.put("portos", com.dsg.nexusmod.json.JsonArray.of(porto))
				.put("navios", com.dsg.nexusmod.json.JsonArray.of())
				.build();

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		assertEquals("Nassau", panel.rotuloZona(panel.zonasRenderizadas().get(0), 0));
		assertEquals("Nassau", panel.rotuloPorto(panel.portosRenderizados().get(0)));

		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		panel.liberarRecursos();
	}

	@Test
	void leLayoutETransparenciaDaVisaoParaAsZonas() {
		JsonObject zona = JsonObject.builder()
				.put("id", "Z01")
				.put("nome", "Nassau")
				.put("x", java.math.BigDecimal.valueOf(100))
				.put("y", java.math.BigDecimal.valueOf(200))
				.put("portoX", java.math.BigDecimal.valueOf(90))
				.put("portoY", java.math.BigDecimal.valueOf(210))
				.put("transparencia", java.math.BigDecimal.valueOf(0.10))
				.put("possuiPorto", true)
				.put("placeholder", false)
				.putStrings("adjacentes", List.of())
				.build();
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("zonas", com.dsg.nexusmod.json.JsonArray.of(zona))
				.put("portos", com.dsg.nexusmod.json.JsonArray.of())
				.put("navios", com.dsg.nexusmod.json.JsonArray.of())
				.build();

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		TabuleiroPanel.ZonaRender render = panel.zonasRenderizadas().get(0);
		assertEquals(100.0, render.x(), 1e-9);
		assertEquals(200.0, render.y(), 1e-9);
		assertEquals(90.0, render.portoX(), 1e-9);
		assertEquals(210.0, render.portoY(), 1e-9);
		assertEquals(0.10, render.transparencia(), 1e-9);

		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		panel.liberarRecursos();
	}

	private static JsonObject npcPublico(String id, String capitao, String categoria, String nacao, String embarcacao,
			String rotulo, String zona) {
		return JsonObject.builder()
				.put("id", id)
				.put("capitao", capitao)
				.put("categoria", categoria)
				.put("nacao", nacao)
				.put("embarcacao", embarcacao)
				.put("embarcacaoRotulo", rotulo)
				.put("zona", zona)
				.put("navegacao", java.math.BigDecimal.valueOf(2))
				.put("rastrear", java.math.BigDecimal.valueOf(2))
				.put("lideranca", java.math.BigDecimal.valueOf(1))
				.put("placeholder", true)
				.put("danos", JsonObject.builder().build())
				.build();
	}

	@Test
	void renderizaNpcsPublicosPorZonaEDistribuiNaMesmaZona() {
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of())
				.put("npcs", JsonArray.of(
						npcPublico("N01", "Philip van Almonde", "NAVAL", "HOLANDA", "FRAGATA", "Fragata", "Z01"),
						npcPublico("N02", "Capitão Pirata", "PIRATA", "DESCONHECIDA", "ESCUNA", "Chalupa", "Z01"),
						npcPublico("N03", "Felipe de los Reyes", "NAVAL", "ESPANHA", "FRAGATA", "Fragata", "Z07")))
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		assertEquals(3, panel.npcsRenderizados().size());
		TabuleiroPanel.NpcRender primeiro = panel.npcsRenderizados().get(0);
		assertEquals("N01", primeiro.id());
		assertEquals("Philip van Almonde", primeiro.capitao());
		assertEquals("NAVAL", primeiro.categoria());
		assertEquals("HOLANDA", primeiro.nacao());
		assertEquals("FRAGATA", primeiro.embarcacao());
		assertEquals("Fragata", primeiro.embarcacaoRotulo());
		assertEquals("Z01", primeiro.zona());
		assertTrue(primeiro.placeholder());
		assertTrue(primeiro.danos().isEmpty());

		List<TabuleiroPanel.NpcTela> tela = panel.calcularNpcsTela(900, 600);
		assertEquals(3, tela.size());
		for (TabuleiroPanel.NpcTela item : tela) {
			assertTrue(item.posicionado(), "NPC deve ser posicionado na zona");
			assertTrue(item.px() > 0 && item.px() < 900, "x do NPC dentro do tabuleiro");
			assertTrue(item.py() > 0 && item.py() < 600, "y do NPC dentro do tabuleiro");
		}
		TabuleiroPanel.NpcTela a = tela.get(0);
		TabuleiroPanel.NpcTela b = tela.get(1);
		assertTrue(Math.hypot(a.px() - b.px(), a.py() - b.py()) > 1, "NPCs da mesma zona não podem coincidir");

		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		assertNotEquals(0, imagem.getRGB(450, 300));

		panel.limparVisao();
		assertTrue(panel.npcsRenderizados().isEmpty());
		panel.liberarRecursos();
	}

	@Test
	void npcComMapeamentoDesconhecidoUsaFallbackSemLancarExcecao() {
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of())
				.put("npcs", JsonArray.of(
						npcPublico("N01", "Sem Nação", "NAVAL", "DESCONHECIDA", "FRAGATA", "Fragata", "Z05"),
						npcPublico("N02", "Sem Arte", "NAVAL", "DESCONHECIDA", "BALSA", "Balsa", "Z05")))
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");
		assertEquals(2, panel.npcsRenderizados().size());

		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		panel.liberarRecursos();
	}

	@Test
	void pinturaComPortosDeTodasAsNacoesEGenericaNaoLancaExcecao() {
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("zonas", JsonArray.of())
				.put("portos", JsonArray.of(
						portoPublico("P01", "Z01", "ESPANHA"),
						portoPublico("P02", "Z02", "INGLATERRA"),
						portoPublico("P03", "Z03", "FRANCA"),
						portoPublico("P04", "Z04", "HOLANDA"),
						portoPublico("P05", "Z05", "DESCONHECIDA")))
				.put("navios", JsonArray.of())
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");
		assertEquals(5, panel.portosRenderizados().size());

		BufferedImage imagem = new BufferedImage(900, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		assertNotEquals(0, imagem.getRGB(450, 300));
		panel.liberarRecursos();
	}

	private static JsonObject portoPublico(String id, String zona, String nacionalidade) {
		return JsonObject.builder()
				.put("id", id)
				.put("nome", "Porto " + id)
				.put("zona", zona)
				.put("nacionalidade", nacionalidade)
				.put("placeholder", false)
				.build();
	}

	@Test
	void passarMouseNaZonaExibeTooltipDaHabilidade() {
		JsonObject zona = JsonObject.builder()
				.put("id", "Z01")
				.put("nome", "Nassau")
				.put("x", java.math.BigDecimal.valueOf(512))
				.put("y", java.math.BigDecimal.valueOf(512))
				.put("transparencia", java.math.BigDecimal.valueOf(0.5))
				.put("possuiPorto", false)
				.put("placeholder", false)
				.put("efeitoLocal", "Fragatas levam dano no casco ao entrar no porto.")
				.put("efeitoConfirmado", true)
				.putStrings("adjacentes", List.of())
				.build();
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("zonas", JsonArray.of(zona))
				.put("portos", JsonArray.empty())
				.put("navios", JsonArray.empty())
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_MOVED, System.currentTimeMillis(), 0,
				450, 300, 0, false));
		assertTrue(panel.getToolTipText() != null
				&& panel.getToolTipText().contains("Fragatas levam dano no casco"),
				"tooltip deve exibir a habilidade da zona: " + panel.getToolTipText());
		panel.liberarRecursos();
	}

	@Test
	void cliqueNoPortoAbreMenuDaZonaDoPorto() {
		JsonObject zona = JsonObject.builder()
				.put("id", "Z01")
				.put("nome", "Nassau")
				.put("x", java.math.BigDecimal.valueOf(180))
				.put("y", java.math.BigDecimal.valueOf(180))
				.put("portoX", java.math.BigDecimal.valueOf(900))
				.put("portoY", java.math.BigDecimal.valueOf(800))
				.put("transparencia", java.math.BigDecimal.valueOf(0.75))
				.put("possuiPorto", true)
				.put("placeholder", false)
				.putStrings("adjacentes", List.of())
				.build();
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("zonas", JsonArray.of(zona))
				.put("portos", JsonArray.of(portoPublico("P01", "Z01", "INGLATERRA")))
				.put("navios", JsonArray.of())
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		int px = (int) Math.round(900 * 900.0 / 1024.0);
		int py = (int) Math.round(-150 + 800 * 900.0 / 1024.0);
		panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0,
				px, py, 1, false, MouseEvent.BUTTON1));

		assertTrue(panel.menuZona().isAberto(), "clique no porto deve abrir o menu flutuante da zona");
		assertEquals("Z01", panel.menuZona().zonaId());
		panel.liberarRecursos();
	}

	@Test
	void cliqueNoNpcAbreMenuDaZona() {
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of())
				.put("npcs", JsonArray.of(
						npcPublico("N01", "Philip van Almonde", "NAVAL", "HOLANDA", "FRAGATA", "Fragata", "Z07")))
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");
		TabuleiroPanel.NpcTela npc = panel.calcularNpcsTela(900, 600).get(0);
		panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0,
				(int) Math.round(npc.px()), (int) Math.round(npc.py()), 1, false, MouseEvent.BUTTON1));
		assertTrue(panel.menuZona().isAberto(), "clique no NPC deve abrir o menu da zona");
		assertEquals("Z07", panel.menuZona().zonaId());
		panel.liberarRecursos();
	}

	private static JsonObject navioPublico(String jogador, String zona, String porto, String local) {
		return JsonObject.builder()
				.put("jogador", jogador)
				.put("posicao", JsonObject.builder()
						.put("zona", zona)
						.put("porto", porto)
						.put("local", local)
						.build())
				.put("navio", JsonObject.builder().put("tipo", "Escuna").build())
				.build();
	}

	private static double fracaoSobreposicao(TabuleiroPanel.NavioTela a, TabuleiroPanel.NavioTela b) {
		double largura = 3.0 * a.s();
		double altura = 2.5 * a.s();
		double sobreposicao = Math.max(0, largura - Math.abs(a.px() - b.px()))
				* Math.max(0, altura - Math.abs(a.py() - b.py()));
		double uniao = 2 * largura * altura - sobreposicao;
		return uniao <= 0 ? 0 : sobreposicao / uniao;
	}

	@Test
	void naviosNaMesmaZonaNaoSobrepoemMaisQueVintePorCento() {
		JsonArray navios = JsonArray.of(
				navioPublico("J1", "Z01", "P01", "PORTO"),
				navioPublico("J2", "Z01", "P01", "PORTO"),
				navioPublico("J3", "Z01", "P01", "PORTO"),
				navioPublico("J4", "Z01", "P01", "PORTO"),
				navioPublico("J5", "Z01", "P01", "PORTO"),
				navioPublico("J6", "Z07", "", "MAR"),
				navioPublico("J7", "Z07", "", "MAR"),
				navioPublico("J8", "Z07", "", "MAR"),
				navioPublico("J9", "Z02", "P02", "PORTO"),
				navioPublico("J10", "Z02", "", "MAR"));
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", navios)
				.build();

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		List<TabuleiroPanel.NavioTela> tela = panel.calcularNaviosTela(900, 600);
		assertEquals(10, tela.size());
		for (int i = 0; i < tela.size(); i++) {
			TabuleiroPanel.NavioTela a = tela.get(i);
			assertTrue(a.posicionado(), "navio posicionado no tabuleiro");
			for (int j = i + 1; j < tela.size(); j++) {
				TabuleiroPanel.NavioTela b = tela.get(j);
				if (!a.navio().zona().equals(b.navio().zona())) {
					continue;
				}
				assertTrue(Math.hypot(a.px() - b.px(), a.py() - b.py()) > 0,
						"barcos da mesma zona não podem coincidir");
				assertTrue(fracaoSobreposicao(a, b) <= 0.20,
						"sobreposição total entre barcos da mesma zona deve ser no máximo 20%");
			}
		}
		panel.liberarRecursos();
	}

	private static boolean caixasSobrepoem(double[] a, double[] b) {
		return Math.abs(a[0] - b[0]) < (a[2] + b[2]) / 2.0
				&& Math.abs(a[1] - b[1]) < (a[3] + b[3]) / 2.0;
	}

	@Test
	void nenhumBarcoSobrepoeOutroIncluindoNpcs() {
		JsonArray navios = JsonArray.of(
				navioPublico("J1", "Z07", "", "MAR"),
				navioPublico("J2", "Z07", "", "MAR"),
				navioPublico("J3", "Z12", "P12", "PORTO"),
				navioPublico("J4", "Z12", "P12", "PORTO"));
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", navios)
				.put("npcs", JsonArray.of(
						npcPublico("N01", "Felipe", "NAVAL", "ESPANHA", "FRAGATA", "Fragata", "Z07"),
						npcPublico("N02", "Philip", "NAVAL", "HOLANDA", "FRAGATA", "Fragata", "Z07"),
						npcPublico("N03", "Pirata", "PIRATA", "DESCONHECIDA", "ESCUNA", "Chalupa", "Z12")))
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		List<double[]> caixas = new java.util.ArrayList<>();
		for (TabuleiroPanel.NpcTela npc : panel.calcularNpcsTela(900, 600)) {
			caixas.add(new double[] { npc.px(), npc.py(), 3.0 * npc.s(), 2.5 * npc.s() });
		}
		for (TabuleiroPanel.NavioTela navio : panel.calcularNaviosTela(900, 600)) {
			caixas.add(new double[] { navio.px(), navio.py(), 3.4 * navio.s(), 3.4 * navio.s() });
		}
		assertEquals(7, caixas.size());
		for (int i = 0; i < caixas.size(); i++) {
			for (int j = i + 1; j < caixas.size(); j++) {
				assertFalse(caixasSobrepoem(caixas.get(i), caixas.get(j)),
						"barcos (jogadores e NPCs) não podem se sobrepor: " + i + " x " + j);
			}
		}
		panel.liberarRecursos();
	}

	@Test
	void navioAtracadoFicaNoCorpoDaIlhaDoPorto() {
		JsonObject zona = JsonObject.builder()
				.put("id", "Z01")
				.put("nome", "Nassau")
				.put("x", java.math.BigDecimal.valueOf(180))
				.put("y", java.math.BigDecimal.valueOf(180))
				.put("portoX", java.math.BigDecimal.valueOf(900))
				.put("portoY", java.math.BigDecimal.valueOf(800))
				.put("transparencia", java.math.BigDecimal.valueOf(0.75))
				.put("possuiPorto", true)
				.put("placeholder", false)
				.putStrings("adjacentes", List.of())
				.build();
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("zonas", JsonArray.of(zona))
				.put("portos", JsonArray.of(portoPublico("P01", "Z01", "FRANCA")))
				.put("navios", JsonArray.of(navioPublico("J1", "Z01", "P01", "PORTO")))
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		TabuleiroPanel.NavioTela navio = panel.calcularNaviosTela(900, 600).get(0);
		double centroPortoY = -150 + 800 * 900.0 / 1024.0;
		double meiaAlturaPorto = ArtesMermar.porto("FRANCA").getHeight() / 2.0;
		assertTrue(navio.py() > centroPortoY,
				"navio atracado deve ficar abaixo do centro da imagem (bandeira ocupa o topo)");
		assertTrue(navio.py() < centroPortoY + meiaAlturaPorto,
				"navio atracado deve permanecer dentro da imagem do porto");
		panel.liberarRecursos();
	}

	@Test
	void leAvisoDeMapaPlaceholderDaVisaoPublica() {
		JsonObject visao = JsonObject.builder()
				.put("mapaPlaceholder", true)
				.put("avisoMapa", "MAPA PLACEHOLDER — teste")
				.put("zonas", com.dsg.nexusmod.json.JsonArray.of())
				.put("portos", com.dsg.nexusmod.json.JsonArray.of())
				.put("navios", com.dsg.nexusmod.json.JsonArray.of())
				.build();

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visao), "J1");

		assertTrue(panel.isMapaPlaceholder());
		assertTrue(panel.avisoMapa().contains("MAPA PLACEHOLDER"));
		panel.liberarRecursos();
	}

	@Test
	void tabuleiroExibeNpcNaPosicaoAtualizadaAposMudancaDeZona() {
		JsonObject antes = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of())
				.put("npcs", JsonArray.of(
						npcPublico("NPC-PI", "Capitão Pirata", "PIRATA", "DESCONHECIDA", "ESCUNA", "Chalupa",
								"Z01")))
				.build();
		JsonObject depois = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of())
				.put("npcs", JsonArray.of(
						npcPublico("NPC-PI", "Capitão Pirata", "PIRATA", "DESCONHECIDA", "ESCUNA", "Chalupa",
								"Z02")))
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);

		panel.atualizarVisaoPublica(ModelosTeste.objeto(antes), "J1");
		assertEquals(1, panel.npcsRenderizados().size());
		assertEquals("Z01", panel.npcsRenderizados().get(0).zona());

		panel.atualizarVisaoPublica(ModelosTeste.objeto(depois), "J1");
		assertEquals(1, panel.npcsRenderizados().size());
		assertEquals("Z02", panel.npcsRenderizados().get(0).zona(),
				"o tabuleiro deve refletir a nova zona do NPC após a decisão de Ele foi por ali");
		panel.liberarRecursos();
	}

	private static TabuleiroPanel.NavioTela localizarNavioNaTela(TabuleiroPanel panel, String jogador) {
		return panel.calcularNaviosTela(900, 600).stream()
				.filter(item -> item.navio().jogador().equals(jogador))
				.findFirst().orElseThrow();
	}

	@Test
	void navioDeOutroJogadorAnimaDeslocamentoEntreZonas() throws InterruptedException {
		JsonObject antes = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of(
						navioPublico("J1", "Z01", "", "MAR"),
						navioPublico("J2", "Z01", "", "MAR")))
				.build();
		JsonObject depois = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of(
						navioPublico("J1", "Z01", "", "MAR"),
						navioPublico("J2", "Z02", "", "MAR")))
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(antes), "J1");
		TabuleiroPanel.NavioTela origem = localizarNavioNaTela(panel, "J2");

		panel.atualizarVisaoPublica(ModelosTeste.objeto(depois), "J1");
		TabuleiroPanel.NavioTela durante = localizarNavioNaTela(panel, "J2");
		assertTrue(Math.hypot(durante.px() - origem.px(), durante.py() - origem.py()) < 5.0,
				"barco do oponente deve iniciar o deslocamento na posição anterior");

		Thread.sleep(800);
		TabuleiroPanel.NavioTela fim = localizarNavioNaTela(panel, "J2");
		double[] ancoraZ02 = panel.posicaoAncoraZona("Z02", 900, 600);
		assertTrue(Math.hypot(fim.px() - ancoraZ02[0], fim.py() - ancoraZ02[1]) < 40.0,
				"barco do oponente deve terminar o deslocamento na nova zona");
		assertTrue(Math.hypot(fim.px() - origem.px(), fim.py() - origem.py()) > 50.0,
				"o deslocamento deve mudar a posição do barco");
		panel.liberarRecursos();
	}

	@Test
	void npcAnimaDeslocamentoEntreZonas() throws InterruptedException {
		JsonObject antes = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of())
				.put("npcs", JsonArray.of(
						npcPublico("NPC-ANIMA", "Capitão Pirata", "PIRATA", "DESCONHECIDA", "ESCUNA", "Chalupa",
								"Z01")))
				.build();
		JsonObject depois = JsonObject.builder()
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("navios", JsonArray.of())
				.put("npcs", JsonArray.of(
						npcPublico("NPC-ANIMA", "Capitão Pirata", "PIRATA", "DESCONHECIDA", "ESCUNA", "Chalupa",
								"Z02")))
				.build();
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(900, 600);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(antes), "J1");
		TabuleiroPanel.NpcTela origem = panel.calcularNpcsTela(900, 600).get(0);

		panel.atualizarVisaoPublica(ModelosTeste.objeto(depois), "J1");
		TabuleiroPanel.NpcTela durante = panel.calcularNpcsTela(900, 600).get(0);
		assertTrue(Math.hypot(durante.px() - origem.px(), durante.py() - origem.py()) < 5.0,
				"NPC deve iniciar o deslocamento na posição anterior");

		Thread.sleep(800);
		TabuleiroPanel.NpcTela fim = panel.calcularNpcsTela(900, 600).get(0);
		double[] ancoraZ02 = panel.posicaoAncoraZona("Z02", 900, 600);
		assertTrue(Math.hypot(fim.px() - ancoraZ02[0], fim.py() - ancoraZ02[1]) < 60.0,
				"NPC deve terminar o deslocamento na nova zona");
		assertTrue(Math.hypot(fim.px() - origem.px(), fim.py() - origem.py()) > 50.0,
				"o deslocamento deve mudar a posição do NPC");
		panel.liberarRecursos();
	}
}
