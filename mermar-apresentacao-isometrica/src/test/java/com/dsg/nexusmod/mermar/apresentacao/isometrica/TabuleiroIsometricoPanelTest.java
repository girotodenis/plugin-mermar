package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Testes headless do painel isométrico na EDT, com relógio injetado para
 * animações determinísticas (sem sleep).
 */
class TabuleiroIsometricoPanelTest {

	private static final LayoutIsometrico LAYOUT = LayoutIsometrico.carregar();
	private static final MapaCatalogo MAPA = CatalogoXml.carregar().mapa();
	private static final FornecedorArtes ARTES = new FornecedorArtesPlaceholder();

	private static <T> T noEdt(Callable<T> acao) {
		Object[] resultado = new Object[1];
		Throwable[] erro = new Throwable[1];
		try {
			SwingUtilities.invokeAndWait(() -> {
				try {
					resultado[0] = acao.call();
				} catch (Throwable t) {
					erro[0] = t;
				}
			});
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		if (erro[0] != null) {
			if (erro[0] instanceof RuntimeException re) {
				throw re;
			}
			if (erro[0] instanceof Error err) {
				throw err;
			}
			throw new RuntimeException(erro[0]);
		}
		@SuppressWarnings("unchecked")
		T valor = (T) resultado[0];
		return valor;
	}

	private static void edt(Runnable acao) {
		noEdt(() -> {
			acao.run();
			return null;
		});
	}

	private static TabuleiroIsometricoPanel novoPainel(long[] relogio, FornecedorArtes artes) {
		return noEdt(() -> {
			TabuleiroIsometricoPanel painel = new TabuleiroIsometricoPanel(LAYOUT, MAPA, artes,
					() -> relogio[0]);
			painel.setSize(800, 600);
			return painel;
		});
	}

	private static TabuleiroIsometricoPanel novoPainel(long[] relogio) {
		return novoPainel(relogio, ARTES);
	}

	private static TabuleiroIsometricoPanel novoPainel() {
		return novoPainel(new long[] { 0L });
	}

	private static BufferedImage render(TabuleiroIsometricoPanel painel, int largura, int altura) {
		return noEdt(() -> {
			painel.setSize(largura, altura);
			BufferedImage imagem = new BufferedImage(Math.max(1, largura), Math.max(1, altura),
					BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = imagem.createGraphics();
			try {
				painel.paint(g);
			} finally {
				g.dispose();
			}
			return imagem;
		});
	}

	private static ObjetoApresentacao navioJson(String id, String zona, String porto, String tipo) {
		return ObjetoApresentacao.builder()
				.put("jogador", id)
				.put("posicao", ObjetoApresentacao.builder()
						.put("zona", zona == null ? "" : zona)
						.put("porto", porto == null ? "" : porto)
						.build())
				.put("navio", ObjetoApresentacao.builder()
						.put("tipo", tipo == null ? "ESCUNA" : tipo)
						.build())
				.build();
	}

	private static ObjetoApresentacao npcJson(String id, String zona, String nome, String tipo, String nacao,
			String categoria) {
		return ObjetoApresentacao.builder()
				.put("id", id)
				.put("zona", zona)
				.put("capitao", nome)
				.put("nacao", nacao)
				.put("categoria", categoria)
				.put("navio", ObjetoApresentacao.builder().put("tipo", tipo).build())
				.build();
	}

	private static ObjetoApresentacao publica(List<ObjetoApresentacao> navios, List<ObjetoApresentacao> npcs) {
		return ObjetoApresentacao.builder()
				.put("jogadores", ListaApresentacao.ofStrings(List.of("J1", "J2")))
				.put("navios", ListaApresentacao.of(navios.toArray(ValorApresentacao[]::new)))
				.put("npcs", ListaApresentacao.of(npcs.toArray(ValorApresentacao[]::new)))
				.build();
	}

	private static ObjetoApresentacao mercadorJson(String zona, boolean presente, boolean revelada,
			boolean viradaParaBaixo, String nacionalidade, String id) {
		return ObjetoApresentacao.builder()
				.put("zona", zona == null ? "" : zona)
				.put("presente", presente)
				.put("revelada", revelada)
				.put("viradaParaBaixo", viradaParaBaixo)
				.put("nacionalidade", nacionalidade == null ? "" : nacionalidade)
				.put("id", id == null ? "" : id)
				.build();
	}

	private static ObjetoApresentacao desfechoJson(String zona, String tipo, String fichaId,
			String nacionalidade) {
		return ObjetoApresentacao.builder()
				.put("zona", zona == null ? "" : zona)
				.put("tipo", tipo == null ? "" : tipo)
				.put("fichaId", fichaId == null ? "" : fichaId)
				.put("nacionalidade", nacionalidade == null ? "" : nacionalidade)
				.put("rodadaCriacao", java.math.BigDecimal.valueOf(1))
				.put("rodadaExpiracao", java.math.BigDecimal.valueOf(3))
				.build();
	}

	private static ObjetoApresentacao publicaComMarcadores(List<ObjetoApresentacao> navios,
			List<ObjetoApresentacao> npcs, List<ObjetoApresentacao> mercadores,
			List<ObjetoApresentacao> desfechos) {
		return ObjetoApresentacao.builder()
				.put("jogadores", ListaApresentacao.ofStrings(List.of("J1", "J2")))
				.put("navios", ListaApresentacao.of(navios.toArray(ValorApresentacao[]::new)))
				.put("npcs", ListaApresentacao.of(npcs.toArray(ValorApresentacao[]::new)))
				.put("mercadoresPorZona", ListaApresentacao.of(mercadores.toArray(ValorApresentacao[]::new)))
				.put("desfechosMercador", ListaApresentacao.of(desfechos.toArray(ValorApresentacao[]::new)))
				.build();
	}

	private static FornecedorArtes fornecedorSolidos(Map<Nacao, Color> coresMercador,
			Color corNaufragio, Color corCaixas, List<Nacao> chamadasMercador) {
		return new FornecedorArtes() {
			@Override
			public Optional<Image> imagem(String chave) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> porto(String portoId, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> mercador(Nacao nacionalidade) {
				if (chamadasMercador != null) {
					chamadasMercador.add(nacionalidade);
				}
				Color cor = coresMercador == null || nacionalidade == null ? null
						: coresMercador.get(nacionalidade);
				return cor == null ? Optional.empty() : Optional.of(imagemSolida(128, 128, cor));
			}

			@Override
			public Optional<Image> naufragio() {
				return corNaufragio == null ? Optional.empty()
						: Optional.of(imagemSolida(128, 128, corNaufragio));
			}

			@Override
			public Optional<Image> caixasCarga() {
				return corCaixas == null ? Optional.empty()
						: Optional.of(imagemSolida(128, 128, corCaixas));
			}
		};
	}

	private static int[] regiaoTela(Ponto2D tela, int margem) {
		return new int[] { (int) Math.floor(tela.x() - margem), (int) Math.floor(tela.y() - margem),
				(int) Math.ceil(tela.x() + margem), (int) Math.ceil(tela.y() + margem) };
	}

	private static int contarDiferencas(BufferedImage a, BufferedImage b) {
		int total = 0;
		for (int y = 0; y < Math.min(a.getHeight(), b.getHeight()); y++) {
			for (int x = 0; x < Math.min(a.getWidth(), b.getWidth()); x++) {
				if ((a.getRGB(x, y) & 0xFFFFFF) != (b.getRGB(x, y) & 0xFFFFFF)) {
					total++;
				}
			}
		}
		return total;
	}

	private static void clicar(TabuleiroIsometricoPanel painel, int x, int y) {
		edt(() -> {
			long quando = System.currentTimeMillis();
			painel.dispatchEvent(new MouseEvent(painel, MouseEvent.MOUSE_PRESSED, quando, 0, x, y, 1,
					false, MouseEvent.BUTTON1));
			painel.dispatchEvent(new MouseEvent(painel, MouseEvent.MOUSE_RELEASED, quando + 5, 0, x, y,
					1, false, MouseEvent.BUTTON1));
		});
	}

	private static void arrastar(TabuleiroIsometricoPanel painel, int deX, int deY, int ateX, int ateY) {
		edt(() -> {
			long quando = System.currentTimeMillis();
			painel.dispatchEvent(new MouseEvent(painel, MouseEvent.MOUSE_PRESSED, quando, 0, deX, deY, 1,
					false, MouseEvent.BUTTON1));
			painel.dispatchEvent(new MouseEvent(painel, MouseEvent.MOUSE_DRAGGED, quando + 10,
					MouseEvent.BUTTON1_DOWN_MASK, ateX, ateY, 0, false, MouseEvent.BUTTON1));
			painel.dispatchEvent(new MouseEvent(painel, MouseEvent.MOUSE_RELEASED, quando + 20, 0, ateX,
					ateY, 1, false, MouseEvent.BUTTON1));
		});
	}

	private static void rodar(TabuleiroIsometricoPanel painel, int x, int y, int rotacao) {
		edt(() -> painel.dispatchEvent(new MouseWheelEvent(painel, MouseEvent.MOUSE_WHEEL,
				System.currentTimeMillis(), 0, x, y, 0, false, MouseWheelEvent.WHEEL_UNIT_SCROLL, 1,
				rotacao)));
	}

	private static int contarNaoTransparentes(BufferedImage imagem) {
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

	private static double distanciaPontoRetangulo(Ponto2D ponto,
			TabuleiroIsometricoPanel.RetanguloRenderizado r) {
		double dx = Math.max(0.0, Math.max(r.minX() - ponto.x(), ponto.x() - r.maxX()));
		double dy = Math.max(0.0, Math.max(r.minY() - ponto.y(), ponto.y() - r.maxY()));
		return Math.hypot(dx, dy);
	}

	/** Ponto interior à zona, longe de portos e slots (âncoras editáveis podem mudar). */
	private static Ponto2D pontoLivreDaZona(String zonaId) {
		ZonaIsometrica zona = LAYOUT.zona(zonaId).orElseThrow();
		double minX = Double.POSITIVE_INFINITY;
		double maxX = Double.NEGATIVE_INFINITY;
		double minY = Double.POSITIVE_INFINITY;
		double maxY = Double.NEGATIVE_INFINITY;
		for (Ponto2D v : zona.poligono().vertices()) {
			minX = Math.min(minX, v.x());
			maxX = Math.max(maxX, v.x());
			minY = Math.min(minY, v.y());
			maxY = Math.max(maxY, v.y());
		}
		Ponto2D melhor = null;
		double melhorScore = Double.NEGATIVE_INFINITY;
		for (double y = minY; y <= maxY; y += 10.0) {
			for (double x = minX; x <= maxX; x += 10.0) {
				Ponto2D ponto = new Ponto2D(x, y);
				if (!zona.poligono().contem(ponto)) {
					continue;
				}
				double score = Double.POSITIVE_INFINITY;
				for (PortoIsometrico porto : LAYOUT.portos()) {
					double d = Math.min(
							distanciaPontoRetangulo(ponto,
									TabuleiroIsometricoPanel.retanguloPorto(porto.ancora())),
							ponto.distancia(porto.ancora()) - 95.0);
					score = Math.min(score, d);
				}
				for (Ponto2D slot : LAYOUT.ancorasNavio(zonaId)) {
					score = Math.min(score, ponto.distancia(slot) - 20.0);
				}
				for (Ponto2D slot : LAYOUT.ancorasNpc(zonaId)) {
					score = Math.min(score, ponto.distancia(slot) - 20.0);
				}
				if (score > melhorScore) {
					melhorScore = score;
					melhor = ponto;
				}
			}
		}
		return melhor == null ? zona.ancora() : melhor;
	}

	private static int[] pontoTela(Ponto2D ponto) {
		return new int[] { (int) Math.round(ponto.x()), (int) Math.round(ponto.y()) };
	}

	private static ObjetoApresentacao publicaCompleta() {
		return publica(
				List.of(navioJson("J1", "Z02", "P02", "ESCUNA"),
						navioJson("J2", "Z09", null, "CARAVELA")),
				List.of(npcJson("NPC-1", "Z05", "Capitão NPC", "FRAGATA", "ESPANHA", "PIRATA")));
	}

	@Test
	void renderSmokeEm800x600EmFitZoomPanEComDadosAusentes() {
		TabuleiroIsometricoPanel painel = novoPainel();
		edt(() -> painel.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana", "J2", "Beto"),
				Set.of("P02"), ObjetoApresentacao.empty()));
		BufferedImage fit = render(painel, 800, 600);
		assertTrue(contarNaoTransparentes(fit) > 0, "fundo/zonas devem aparecer no fit");

		edt(painel::zoomIn);
		BufferedImage ampliado = render(painel, 800, 600);
		assertTrue(contarNaoTransparentes(ampliado) > 0);
		arrastar(painel, 400, 300, 460, 340);
		BufferedImage aposPan = render(painel, 800, 600);
		assertTrue(contarNaoTransparentes(aposPan) > 0);

		// Dados ausentes/nulos não podem lançar em paint.
		edt(() -> painel.atualizarVisao(null, null, null, null, null));
		assertNotNull(render(painel, 800, 600));
		assertNotNull(render(painel, 0, 0));
		assertNotNull(render(painel, 1, 1));

		// Provedor sem nenhuma arte usa fallback Java2D.
		FornecedorArtes vazio = new FornecedorArtes() {
			@Override
			public Optional<java.awt.Image> imagem(String chave) {
				return Optional.empty();
			}

			@Override
			public Optional<java.awt.Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<java.awt.Image> porto(String portoId, Nacao nacao) {
				return Optional.empty();
			}
		};
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel semArtes = novoPainel(relogio, vazio);
		edt(() -> semArtes.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana"), Set.of(),
				ObjetoApresentacao.empty()));
		BufferedImage fallback = render(semArtes, 800, 600);
		assertTrue(contarNaoTransparentes(fallback) > 0);
	}

	@Test
	void rodaAlteraZoomAncoradoNoCursor() {
		TabuleiroIsometricoPanel painel = novoPainel();
		render(painel, 800, 600);
		edt(painel::zoomIn);
		double zoomAntes = noEdt(() -> painel.camera().zoom());
		Ponto2D mundoAntes = noEdt(() -> painel.camera().telaParaMundo(500.0, 300.0));
		rodar(painel, 500, 300, -1);
		double zoomDepois = noEdt(() -> painel.camera().zoom());
		assertTrue(zoomDepois > zoomAntes, "roda para cima aproxima");
		Ponto2D mundoDepois = noEdt(() -> painel.camera().telaParaMundo(500.0, 300.0));
		assertEquals(mundoAntes.x(), mundoDepois.x(), 1e-6);
		assertEquals(mundoAntes.y(), mundoDepois.y(), 1e-6);

		rodar(painel, 500, 300, 1);
		double zoomAposAfastar = noEdt(() -> painel.camera().zoom());
		assertTrue(zoomAposAfastar < zoomDepois, "roda para baixo afasta");
		assertTrue(zoomAposAfastar >= noEdt(() -> painel.camera().zoomMin()) - 1e-9);
	}

	@Test
	void cliquesDisparamCallbacksSemanticosEArrastoNaoDisparaClique() {
		List<String> eventos = new CopyOnWriteArrayList<>();
		TabuleiroIsometricoPanel painel = novoPainel();
		edt(() -> {
			painel.definirOuvinte(new OuvinteTabuleiroIsometrico() {
				@Override
				public void aoClicarNavio(String jogadorId, int telaX, int telaY) {
					eventos.add("NAVIO:" + jogadorId + "@" + telaX + "," + telaY);
				}

				@Override
				public void aoClicarNpc(String npcId, int telaX, int telaY) {
					eventos.add("NPC:" + npcId + "@" + telaX + "," + telaY);
				}

				@Override
				public void aoClicarPorto(String portoId, int telaX, int telaY) {
					eventos.add("PORTO:" + portoId + "@" + telaX + "," + telaY);
				}

				@Override
				public void aoClicarZona(String zonaId, int telaX, int telaY) {
					eventos.add("ZONA:" + zonaId + "@" + telaX + "," + telaY);
				}

				@Override
				public void aoClicarFora(int telaX, int telaY) {
					eventos.add("FORA@" + telaX + "," + telaY);
				}
			});
			painel.atualizarVisao(publicaCompleta(), "J1",
					Map.of("J1", "Ana", "J2", "Beto"), Set.of(), ObjetoApresentacao.empty());
		});
		render(painel, 800, 600);

		// Navio J1 atracado em P02: entidade tem prioridade sobre o porto.
		int[] telaNavio = pontoTela(noEdt(() -> painel.ancoraNavio("J1")));
		clicar(painel, telaNavio[0], telaNavio[1]);
		assertEquals(List.of("NAVIO:J1@" + telaNavio[0] + "," + telaNavio[1]), eventos);
		eventos.clear();

		// NPC em Z05: entidade tem prioridade sobre o porto P05 próximo.
		int[] telaNpc = pontoTela(noEdt(() -> painel.ancoraNpc("NPC-1")));
		clicar(painel, telaNpc[0], telaNpc[1]);
		assertEquals(List.of("NPC:NPC-1@" + telaNpc[0] + "," + telaNpc[1]), eventos);
		eventos.clear();

		// Porto P06 sem entidade no local.
		int[] telaPorto = pontoTela(noEdt(() -> painel.ancoraPorto("P06")));
		clicar(painel, telaPorto[0], telaPorto[1]);
		assertEquals(List.of("PORTO:P06@" + telaPorto[0] + "," + telaPorto[1]), eventos);
		eventos.clear();

		// Zona Z05 em ponto longe dos portos/entidades.
		Ponto2D telaZona = noEdt(() -> painel.camera().mundoParaTela(pontoLivreDaZona("Z05")));
		int[] telaZonaInt = pontoTela(telaZona);
		clicar(painel, telaZonaInt[0], telaZonaInt[1]);
		assertEquals(List.of("ZONA:Z05@" + telaZonaInt[0] + "," + telaZonaInt[1]), eventos);
		eventos.clear();

		// Pequeno deslocamento (<= 5 px) ainda é clique.
		edt(() -> {
			long quando = System.currentTimeMillis();
			painel.dispatchEvent(new MouseEvent(painel, MouseEvent.MOUSE_PRESSED, quando, 0,
					telaNavio[0], telaNavio[1], 1, false, MouseEvent.BUTTON1));
			painel.dispatchEvent(new MouseEvent(painel, MouseEvent.MOUSE_RELEASED, quando + 5, 0,
					telaNavio[0] + 3, telaNavio[1], 1, false, MouseEvent.BUTTON1));
		});
		assertTrue(eventos.size() == 1 && eventos.get(0).startsWith("NAVIO:J1@"));
		eventos.clear();

		// Arrastar acima de 5 px faz pan e não dispara clique.
		edt(painel::zoomIn);
		double centroAntes = noEdt(() -> painel.camera().centroMundoX());
		arrastar(painel, 300, 250, 380, 250);
		assertTrue(eventos.isEmpty(), "arraste não pode disparar clique: " + eventos);
		double centroDepois = noEdt(() -> painel.camera().centroMundoX());
		assertTrue(Math.abs(centroDepois - centroAntes) > 1.0, "arraste deve deslocar a câmera");

		// Ouvinte nulo não quebra clique.
		edt(() -> painel.definirOuvinte(null));
		clicar(painel, telaPorto[0], telaPorto[1]);
		assertTrue(eventos.isEmpty());

		// Tooltip público com nome da zona (do MapaCatalogo, sem dados privados).
		String dica = noEdt(() -> painel.getToolTipText(new MouseEvent(painel, MouseEvent.MOUSE_MOVED,
				System.currentTimeMillis(), 0, telaZonaInt[0], telaZonaInt[1], 0, false, 0)));
		assertNotNull(dica);
		assertTrue(dica.contains("Petite Goave"), dica);
	}

	@Test
	void menuAbertoBloqueiaZoomPanEClique() {
		List<String> eventos = new CopyOnWriteArrayList<>();
		TabuleiroIsometricoPanel painel = novoPainel();
		edt(() -> {
			painel.definirOuvinte(new OuvinteTabuleiroIsometrico() {
				@Override
				public void aoClicarNavio(String jogadorId, int telaX, int telaY) {
					eventos.add("NAVIO:" + jogadorId);
				}

				@Override
				public void aoClicarFora(int telaX, int telaY) {
					eventos.add("FORA");
				}
			});
			painel.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana"), Set.of(),
					ObjetoApresentacao.empty());
		});
		render(painel, 800, 600);
		double zoomInicial = noEdt(() -> painel.camera().zoom());
		int[] telaNavio = pontoTela(noEdt(() -> painel.ancoraNavio("J1")));

		edt(() -> painel.definirMenuAberto(true));
		rodar(painel, 500, 300, -1);
		assertEquals(zoomInicial, noEdt(() -> painel.camera().zoom()), 1e-12);
		edt(() -> {
			painel.zoomIn();
			painel.zoomOut();
		});
		assertEquals(zoomInicial, noEdt(() -> painel.camera().zoom()), 1e-12);
		double centroAntes = noEdt(() -> painel.camera().centroMundoX());
		arrastar(painel, 300, 250, 380, 250);
		assertEquals(centroAntes, noEdt(() -> painel.camera().centroMundoX()), 1e-12);
		clicar(painel, telaNavio[0], telaNavio[1]);
		assertTrue(eventos.isEmpty(), "menu aberto consome o clique");

		edt(() -> painel.definirMenuAberto(false));
		rodar(painel, 500, 300, -1);
		assertTrue(noEdt(() -> painel.camera().zoom()) > zoomInicial);
		clickAposZoom(painel, "J1", eventos);
	}

	private static void clickAposZoom(TabuleiroIsometricoPanel painel, String idEsperado, List<String> eventos) {
		int[] tela = pontoTela(noEdt(() -> painel.ancoraNavio(idEsperado)));
		clicar(painel, tela[0], tela[1]);
		assertEquals(List.of("NAVIO:" + idEsperado), eventos);
	}

	@Test
	void ancorasAcompanhamCameraEPosicoesInterpoladasComRelogioInjetado() {
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel painel = novoPainel(relogio);
		edt(() -> painel.atualizarVisao(
				publica(List.of(navioJson("J1", "Z01", "P01", "ESCUNA")), List.of()),
				"J1", Map.of("J1", "Ana"), Set.of("P01"), ObjetoApresentacao.empty()));
		render(painel, 800, 600);
		// Com a separação, navio em porto fica na doca (fora do retângulo do porto).
		Ponto2D inicioTela = noEdt(() -> painel.ancoraNavio("J1"));
		assertNotNull(inicioTela);
		assertEquals(inicioTela.x(), noEdt(() -> painel.ancoraNavio("J1")).x(), 1e-6);
		assertEquals(inicioTela.y(), noEdt(() -> painel.ancoraNavio("J1")).y(), 1e-6);
		assertEquals(inicioTela.x(), noEdt(() -> painel.ancoraNavioProprio()).x(), 1e-6);
		assertEquals(800, noEdt(() -> painel.camera().viewportLargura()));
		assertEquals(600, noEdt(() -> painel.camera().viewportAltura()));
		assertNull(noEdt(() -> painel.ancoraNavio("J2")));
		assertNull(noEdt(() -> painel.ancoraNavio(null)));
		assertNull(noEdt(() -> painel.ancoraNpc("NPC-AUSENTE")));
		assertNull(noEdt(() -> painel.ancoraNpc(null)));
		assertNotNull(noEdt(() -> painel.ancoraZona("Z17")));
		assertNull(noEdt(() -> painel.ancoraZona("Z99")));
		assertNull(noEdt(() -> painel.ancoraZona(null)));
		assertNotNull(noEdt(() -> painel.ancoraPorto("P16")));
		assertNull(noEdt(() -> painel.ancoraPorto("P99")));
		assertNull(noEdt(() -> painel.ancoraPorto(null)));
		assertEquals(LAYOUT, noEdt(() -> painel.layoutIsometrico()));
		assertEquals(Map.of("J1", "Ana"), noEdt(painel::nomesJogadores));
		assertEquals(Set.of("P01"), noEdt(painel::atividadesPortoUtilizadas));

		// Novo destino em alto-mar em Z02: animação começa na posição anterior.
		ObjetoApresentacao emMar = publica(List.of(navioJson("J1", "Z02", null, "ESCUNA")), List.of());
		edt(() -> painel.atualizarVisao(emMar, "J1", Map.of("J1", "Ana"), Set.of(),
				ObjetoApresentacao.empty()));
		assertEquals(inicioTela.x(), noEdt(() -> painel.ancoraNavio("J1")).x(), 1e-6);
		assertEquals(inicioTela.y(), noEdt(() -> painel.ancoraNavio("J1")).y(), 1e-6);

		// Metade da duração (675 ms para 1350 ms): easing simétrico → 0.5.
		long duracao = TabuleiroIsometricoPanel.DURACAO_ANIMACAO_NANOS;
		relogio[0] = duracao / 2;
		assertTrue(noEdt(() -> painel.atualizarAnimacoes()));
		Ponto2D meioTela = noEdt(() -> painel.ancoraNavio("J1"));

		// Payload repetido no meio da animação não reinicia nem salta.
		edt(() -> painel.atualizarVisao(emMar, "J1", Map.of("J1", "Ana"), Set.of(),
				ObjetoApresentacao.empty()));
		assertEquals(meioTela.x(), noEdt(() -> painel.ancoraNavio("J1")).x(), 1e-6);
		assertEquals(meioTela.y(), noEdt(() -> painel.ancoraNavio("J1")).y(), 1e-6);
		assertTrue(noEdt(() -> painel.animacaoAtiva()));

		// Fim da duração: termina no destino (posição de repouso separada) e o
		// meio é o ponto médio entre origem e destino em tela (sem obstáculos).
		relogio[0] = duracao;
		assertFalse(noEdt(() -> painel.atualizarAnimacoes()));
		assertFalse(noEdt(painel::animacaoAtiva));
		Ponto2D alvoTela = noEdt(() -> painel.ancoraNavio("J1"));
		assertEquals((inicioTela.x() + alvoTela.x()) / 2.0, meioTela.x(), 0.05);
		assertEquals((inicioTela.y() + alvoTela.y()) / 2.0, meioTela.y(), 0.05);
		assertTrue(Math.hypot(alvoTela.x() - inicioTela.x(), alvoTela.y() - inicioTela.y()) > 1.0);
		Ponto2D alvoMundo = noEdt(() -> painel.camera().telaParaMundo(alvoTela));
		assertTrue(noEdt(() -> painel.alvoEm((int) Math.round(alvoTela.x()),
				(int) Math.round(alvoTela.y()))).map(a -> a.tipo() == TipoAlvo.NAVIO && "J1".equals(a.id()))
				.orElse(false));

		// Câmera muda (zoom) e a âncora continua sendo a transformação da posição renderizada.
		double anchorAntesZoom = noEdt(() -> painel.ancoraNavio("J1")).x();
		edt(painel::zoomIn);
		Ponto2D aposZoom = noEdt(() -> painel.ancoraNavio("J1"));
		Ponto2D esperadoAposZoom = noEdt(() -> painel.camera().mundoParaTela(alvoMundo));
		assertEquals(esperadoAposZoom.x(), aposZoom.x(), 1e-6);
		assertEquals(esperadoAposZoom.y(), aposZoom.y(), 1e-6);
		assertTrue(Math.abs(aposZoom.x() - anchorAntesZoom) > 1e-6);

		// Novo deslocamento para Z05: nova animação parte da posição atual (Z02).
		long inicioSegundaAnimacao = duracao + 100_000_000L;
		relogio[0] = inicioSegundaAnimacao;
		Ponto2D telaZ02Atual = noEdt(() -> painel.ancoraNavio("J1"));
		ObjetoApresentacao emZ05 = publica(List.of(navioJson("J1", "Z05", null, "ESCUNA")), List.of());
		edt(() -> painel.atualizarVisao(emZ05, "J1", Map.of("J1", "Ana"), Set.of(),
				ObjetoApresentacao.empty()));
		assertEquals(telaZ02Atual.x(), noEdt(() -> painel.ancoraNavio("J1")).x(), 1e-6);
		assertEquals(telaZ02Atual.y(), noEdt(() -> painel.ancoraNavio("J1")).y(), 1e-6);
		relogio[0] = inicioSegundaAnimacao + duracao;
		assertFalse(noEdt(() -> painel.atualizarAnimacoes()));
		Ponto2D telaZ05 = noEdt(() -> painel.ancoraNavio("J1"));
		assertTrue(Math.hypot(telaZ05.x() - telaZ02Atual.x(), telaZ05.y() - telaZ02Atual.y()) > 1.0);
		assertEquals(telaZ05.x(), noEdt(() -> painel.ancoraNavioProprio()).x(), 1e-6);
		assertEquals(telaZ05.y(), noEdt(() -> painel.ancoraNavioProprio()).y(), 1e-6);
		assertTrue(noEdt(() -> painel.alvoEm((int) Math.round(telaZ05.x()),
				(int) Math.round(telaZ05.y()))).map(a -> a.tipo() == TipoAlvo.NAVIO && "J1".equals(a.id()))
				.orElse(false));

		// Reset volta ao fit centralizado.
		edt(painel::resetCamera);
		assertTrue(noEdt(() -> painel.camera().emFit()));
	}

	@Test
	void redimensionarLimparVisaoEViewportZeroNaoExplodem() {
		TabuleiroIsometricoPanel painel = novoPainel();
		edt(() -> painel.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana"), Set.of(),
				ObjetoApresentacao.empty()));
		render(painel, 800, 600);
		assertTrue(noEdt(() -> painel.camera().emFit()));
		render(painel, 320, 240);
		assertTrue(noEdt(() -> painel.camera().emFit()), "estava em fit e permanece em fit");
		assertEquals(320, noEdt(() -> painel.camera().viewportLargura()));
		assertEquals(240, noEdt(() -> painel.camera().viewportAltura()));
		assertEquals(Math.max(320.0 / 2560.0, 240.0 / 1440.0),
				noEdt(() -> painel.camera().fitZoom()), 1e-9);

		// Fora do fit: redimensionar re-limita sem exceção.
		edt(painel::zoomIn);
		render(painel, 640, 360);
		assertTrue(noEdt(() -> painel.camera().zoom()) >= noEdt(() -> painel.camera().zoomMin()) - 1e-9);
		assertTrue(noEdt(() -> painel.camera().zoom()) <= noEdt(() -> painel.camera().zoomMax()) + 1e-9);

		assertNotNull(render(painel, 0, 0));
		assertNotNull(render(painel, 1, 1));
		// Entidade permanece nos dados; render com viewport 800x600 volta a permitir âncoras.
		render(painel, 800, 600);
		assertNotNull(noEdt(() -> painel.ancoraNavio("J1")));
		assertNotNull(noEdt(() -> painel.ancoraNavioProprio()));

		// limparVisao remove entidades/animações e volta ao fit.
		edt(painel::limparVisao);
		assertNull(noEdt(() -> painel.ancoraNavio("J1")));
		assertNull(noEdt(() -> painel.ancoraNavioProprio()));
		assertNull(noEdt(() -> painel.ancoraNpc("NPC-1")));
		assertNotNull(noEdt(() -> painel.ancoraZona("Z05")));
		assertNotNull(noEdt(() -> painel.ancoraPorto("P05")));
		assertFalse(noEdt(painel::animacaoAtiva));
		assertTrue(noEdt(() -> painel.camera().emFit()));
		assertTrue(noEdt(painel::nomesJogadores).isEmpty());
		assertTrue(noEdt(painel::atividadesPortoUtilizadas).isEmpty());
		assertNotNull(render(painel, 800, 600));
	}

	@Test
	void teclasMaisMenosZeroUsamInputMapEActionMap() {
		TabuleiroIsometricoPanel painel = novoPainel();
		render(painel, 800, 600);
		double fit = noEdt(() -> painel.camera().zoom());
		edt(() -> {
			Object chave = painel.getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
					.get(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_EQUALS, 0));
			assertNotNull(chave);
			painel.getActionMap().get(chave).actionPerformed(null);
		});
		double aposMais = noEdt(() -> painel.camera().zoom());
		assertTrue(aposMais > fit);
		edt(() -> {
			Object chave = painel.getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
					.get(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_MINUS, 0));
			painel.getActionMap().get(chave).actionPerformed(null);
		});
		assertEquals(fit, noEdt(() -> painel.camera().zoom()), 1e-9);
		edt(painel::zoomIn);
		edt(() -> {
			Object chave = painel.getInputMap(javax.swing.JComponent.WHEN_FOCUSED)
					.get(javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_HOME, 0));
			assertNotNull(chave);
			painel.getActionMap().get(chave).actionPerformed(null);
		});
		assertEquals(fit, noEdt(() -> painel.camera().zoom()), 1e-9);
		assertTrue(noEdt(() -> painel.camera().emFit()));
	}

	@Test
	void modoSemTimerAutomaticoNaoCriaTimerENaoDependeDeDisplayable() {
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel painel = novoPainel(relogio);
		edt(() -> painel.atualizarVisao(
				publica(List.of(navioJson("J1", "Z01", "P01", "ESCUNA")), List.of()), "J1",
				Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		render(painel, 800, 600);
		edt(() -> painel.atualizarVisao(
				publica(List.of(navioJson("J1", "Z12", null, "ESCUNA")), List.of()), "J1",
				Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		assertEquals(1_350L, TabuleiroIsometricoPanel.DURACAO_ANIMACAO_MS,
				"deslocamento 50% mais lento que os 900 ms anteriores");
		assertEquals(1_350_000_000L, TabuleiroIsometricoPanel.DURACAO_ANIMACAO_NANOS);
		assertTrue(noEdt(painel::animacaoAtiva));
		long duracao = TabuleiroIsometricoPanel.DURACAO_ANIMACAO_NANOS;
		relogio[0] = duracao / 4;
		assertTrue(noEdt(() -> painel.atualizarAnimacoes()));
		relogio[0] = duracao;
		assertFalse(noEdt(() -> painel.atualizarAnimacoes()));
		assertFalse(noEdt(painel::animacaoAtiva));
	}

	@Test
	void visaoPrivadaERecebidaSemVazarNoTooltipOuRenderPublico() {
		TabuleiroIsometricoPanel painel = novoPainel();
		ObjetoApresentacao privada = ObjetoApresentacao.builder()
				.put("jogador", "J1")
				.put("recursos", ObjetoApresentacao.builder()
						.put("ouroEnterrado", java.math.BigDecimal.valueOf(12345))
						.put("segredo", "SEGREDO_PRIVADO")
						.build())
				.build();
		edt(() -> painel.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana"), Set.of(), privada));
		assertEquals(privada, noEdt(painel::visaoPrivada));
		render(painel, 800, 600);
		int[] telaPorto = pontoTela(noEdt(() -> painel.ancoraPorto("P06")));
		String dica = noEdt(() -> painel.getToolTipText(new MouseEvent(painel, MouseEvent.MOUSE_MOVED,
				System.currentTimeMillis(), 0, telaPorto[0], telaPorto[1], 0, false, 0)));
		assertNotNull(dica);
		assertFalse(dica.contains("SEGREDO_PRIVADO"));
		assertFalse(dica.contains("12345"));
		// Nomes públicos vindos de nomesJogadores aparecem em tooltip de navio.
		int[] telaNavio = pontoTela(noEdt(() -> painel.ancoraNavio("J1")));
		String dicaNavio = noEdt(() -> painel.getToolTipText(new MouseEvent(painel, MouseEvent.MOUSE_MOVED,
				System.currentTimeMillis(), 0, telaNavio[0], telaNavio[1], 0, false, 0)));
		assertNotNull(dicaNavio);
		assertTrue(dicaNavio.contains("Ana"), dicaNavio);
	}

	@Test
	void rotuloDoPortoSohApareceQuandoONomeDiferDaZona() {
		// Todos os portos do mapa.xml repetem o nome da zona (às vezes com quebra de linha).
		for (String portoId : MAPA.portosPorId().keySet()) {
			String zonaId = LAYOUT.porto(portoId).orElseThrow().zonaId();
			String nomeZona = MAPA.zona(zonaId).orElseThrow().nome();
			String nomePorto = MAPA.portosPorId().get(portoId).porto();
			assertFalse(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado(nomePorto, nomeZona),
					"porto e zona com mesmo nome não devem duplicar rótulo: " + portoId + " / " + nomeZona);
		}
		assertFalse(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado("Tortuga", "Tortuga"));
		assertFalse(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado(" Santo  \n Domingo ", "Santo Domingo"));
		assertFalse(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado("Basse-Terre", "basse-terre"));
		assertFalse(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado("Curaçao", "Curacao"));
		assertFalse(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado("   ", "Zona"));
		assertFalse(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado(null, "Zona"));
		assertTrue(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado("Porto Próprio", "Zona X"));
		assertTrue(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado("P01", ""));
		assertTrue(TabuleiroIsometricoPanel.rotuloPortoDeveSerDesenhado("P01", null));
	}

	@Test
	void ouvinteDefaultNaoExigeImplementarTodosOsMetodos() {
		List<String> chamadas = new ArrayList<>();
		TabuleiroIsometricoPanel painel = novoPainel();
		edt(() -> painel.definirOuvinte(new OuvinteTabuleiroIsometrico() {
			@Override
			public void aoClicarZona(String zonaId, int telaX, int telaY) {
				chamadas.add(zonaId);
			}
		}));
		Map<String, String> nomes = new LinkedHashMap<>();
		nomes.put("J1", "Ana");
		edt(() -> painel.atualizarVisao(publicaCompleta(), "J1", nomes, Set.of(),
				ObjetoApresentacao.empty()));
		render(painel, 800, 600);
		Ponto2D telaZona = noEdt(() -> painel.camera().mundoParaTela(pontoLivreDaZona("Z05")));
		int[] xy = pontoTela(telaZona);
		clicar(painel, xy[0], xy[1]);
		assertEquals(List.of("Z05"), chamadas);
		// Clique em porto usa callback default vazio sem exceção.
		int[] telaPorto = pontoTela(noEdt(() -> painel.ancoraPorto("P06")));
		clicar(painel, telaPorto[0], telaPorto[1]);
		assertEquals(List.of("Z05"), chamadas);
		assertEquals("Ana", noEdt(() -> painel.nomesJogadores().get("J1")));
	}

	private static BufferedImage imagemSolida(int largura, int altura, Color cor) {
		BufferedImage img = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		try {
			g.setColor(cor);
			g.fillRect(0, 0, largura, altura);
		} finally {
			g.dispose();
		}
		return img;
	}

	/** Limites [minX,minY,maxX,maxY] dos pixels com a cor RGB exata na imagem. */
	private static int[] limitesCor(BufferedImage img, Color cor) {
		int alvo = cor.getRGB() & 0xFFFFFF;
		int minX = Integer.MAX_VALUE;
		int minY = Integer.MAX_VALUE;
		int maxX = -1;
		int maxY = -1;
		for (int y = 0; y < img.getHeight(); y++) {
			for (int x = 0; x < img.getWidth(); x++) {
				if ((img.getRGB(x, y) & 0xFFFFFF) == alvo) {
					minX = Math.min(minX, x);
					minY = Math.min(minY, y);
					maxX = Math.max(maxX, x);
					maxY = Math.max(maxY, y);
				}
			}
		}
		assertTrue(maxX >= 0, "cor não encontrada na renderização: " + cor);
		return new int[] { minX, minY, maxX, maxY };
	}

	@Test
	void barcosAtracadosSaoDesenhadosViradosParaEsquerda() {
		// Barco atracado e parado é sempre desenhado virado para a esquerda
		// (Oeste = 6), qualquer que seja o par de portos percorrido até atracar.
		record Caso(String inicioZona, String inicioPorto, String fimZona, String fimPorto) {
		}
		List<Caso> casos = List.of(
				new Caso("Z02", "P02", "Z01", "P01"),
				new Caso("Z02", "P02", "Z04", "P04"),
				new Caso("Z01", "P01", "Z04", "P04"),
				new Caso("Z01", "P01", "Z05", "P05"),
				new Caso("Z01", "P01", "Z02", "P02"),
				new Caso("Z04", "P04", "Z02", "P02"),
				new Caso("Z04", "P04", "Z01", "P01"),
				new Caso("Z05", "P05", "Z01", "P01"));
		long duracao = TabuleiroIsometricoPanel.DURACAO_ANIMACAO_NANOS;
		for (Caso caso : casos) {
			List<Integer> direcoes = new ArrayList<>();
			FornecedorArtes fake = new FornecedorArtes() {
				@Override
				public Optional<Image> imagem(String chave) {
					return Optional.empty();
				}

				@Override
				public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
					return Optional.empty();
				}

				@Override
				public Optional<Image> porto(String portoId, Nacao nacao) {
					return Optional.empty();
				}

				@Override
				public Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
					direcoes.add(direcao);
					return Optional.empty();
				}
			};
			long[] relogio = { 0L };
			TabuleiroIsometricoPanel painel = novoPainel(relogio, fake);
			edt(() -> painel.atualizarVisao(
					publica(List.of(navioJson("J1", caso.inicioZona(), caso.inicioPorto(), "ESCUNA")),
							List.of()), "J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
			edt(() -> painel.atualizarVisao(
					publica(List.of(navioJson("J1", caso.fimZona(), caso.fimPorto(), "ESCUNA")),
							List.of()), "J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
			relogio[0] = duracao;
			assertFalse(noEdt(() -> painel.atualizarAnimacoes()));
			render(painel, 800, 600);
			assertFalse(direcoes.isEmpty(), "fornecedor fake deve receber a direção no paint");
			for (int direcao : direcoes) {
				assertEquals(TabuleiroIsometricoPanel.DIRECAO_BARCO_ESQUERDA, direcao,
						"barco atracado virado para a esquerda em " + caso.inicioZona() + "->" + caso.fimZona());
			}
		}
	}

	@Test
	void barcoEmMovimentoEncaraODirecaoDoDeslocamento() {
		// Em alto-mar o sprite encara o lado para onde o barco está indo
		// (0 = Norte, 2 = Leste, 4 = Sul, 6 = Oeste) e mantém o rumo ao parar.
		record Caso(String inicioZona, String fimZona, int direcaoEsperada) {
		}
		List<Caso> casos = List.of(
				new Caso("Z01", "Z04", 2),
				new Caso("Z04", "Z01", 6),
				new Caso("Z01", "Z03", 4),
				new Caso("Z03", "Z01", 0));
		long duracao = TabuleiroIsometricoPanel.DURACAO_ANIMACAO_NANOS;
		assertEquals(3, TabuleiroIsometricoPanel.direcaoDoDeslocamento(new Ponto2D(0, 0),
				new Ponto2D(10, 10), 6), "sudeste: x e y crescem");
		assertEquals(7, TabuleiroIsometricoPanel.direcaoDoDeslocamento(new Ponto2D(0, 0),
				new Ponto2D(-10, -10), 2), "noroeste: x e y diminuem");
		assertEquals(6, TabuleiroIsometricoPanel.direcaoDoDeslocamento(new Ponto2D(0, 0),
				new Ponto2D(0.2, 0), 6), "deslocamento desprezível preserva o rumo");
		assertEquals(6, TabuleiroIsometricoPanel.direcaoDoDeslocamento(null, new Ponto2D(10, 0), 6));
		for (Caso caso : casos) {
			List<Integer> direcoes = new ArrayList<>();
			FornecedorArtes fake = new FornecedorArtes() {
				@Override
				public Optional<Image> imagem(String chave) {
					return Optional.empty();
				}

				@Override
				public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
					return Optional.empty();
				}

				@Override
				public Optional<Image> porto(String portoId, Nacao nacao) {
					return Optional.empty();
				}

				@Override
				public Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
					direcoes.add(direcao);
					return Optional.of(new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB));
				}
			};
			long[] relogio = { 0L };
			TabuleiroIsometricoPanel painel = novoPainel(relogio, fake);
			edt(() -> painel.atualizarVisao(
					publica(List.of(navioJson("J1", caso.inicioZona(), null, "ESCUNA")), List.of()), "J1",
					Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
			Ponto2D origem = noEdt(() -> painel.posicoesRenderizadas(0L)).get("NAVIO:J1");
			edt(() -> painel.atualizarVisao(
					publica(List.of(navioJson("J1", caso.fimZona(), null, "ESCUNA")), List.of()), "J1",
					Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
			Ponto2D destino = noEdt(() -> painel.posicoesRenderizadas(duracao)).get("NAVIO:J1");
			render(painel, 800, 600);
			assertFalse(direcoes.isEmpty(), "fornecedor fake deve receber a direção no paint");
			assertEquals(List.of(caso.direcaoEsperada()), direcoes.stream().distinct().toList(),
					"rumo de " + caso.inicioZona() + "->" + caso.fimZona() + " (" + origem + "->"
							+ destino + ")");

			// Parado em alto-mar o barco mantém o rumo do último deslocamento.
			assertEquals(caso.direcaoEsperada(), noEdt(() -> painel.direcaoRenderizada("NAVIO:J1", duracao)));
			relogio[0] = duracao;
			assertFalse(noEdt(() -> painel.atualizarAnimacoes()));
			assertEquals(caso.direcaoEsperada(),
					noEdt(() -> painel.direcaoRenderizada("NAVIO:J1", duracao)));
		}
	}

	@Test
	void portoEBaseDosSpritesSeguemZoomEPivo() {
		Color verde = new Color(0, 255, 0);
		Color vermelho = new Color(255, 0, 0);
		Color azul = new Color(0, 0, 255);
		BufferedImage imgPorto = imagemSolida(160, 120, verde);
		BufferedImage imgNavio = imagemSolida(80, 60, vermelho);
		BufferedImage imgNpc = imagemSolida(80, 60, azul);
		FornecedorArtes artes = new FornecedorArtes() {
			@Override
			public Optional<Image> imagem(String chave) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> porto(String portoId, Nacao nacao) {
				return "P06".equals(portoId) ? Optional.of(imgPorto) : Optional.empty();
			}

			@Override
			public Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
				return Optional.of(imgNavio);
			}

			@Override
			public Optional<Image> embarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata) {
				return Optional.of(imgNpc);
			}

			@Override
			public Ponto2D pivoEmbarcacaoJogador(TipoNavio tipo, int direcao, int largura, int altura) {
				return new Ponto2D(largura / 2.0, altura);
			}

			@Override
			public Ponto2D pivoEmbarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata,
					int largura, int altura) {
				return new Ponto2D(largura / 2.0, altura);
			}
		};
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel painel = novoPainel(relogio, artes);
		edt(() -> painel.atualizarVisao(publica(
				List.of(navioJson("J1", "Z05", "P05", "ESCUNA")),
				List.of(npcJson("NPC-1", "Z05", "Capitão NPC", "FRAGATA", "ESPANHA", "PIRATA"))),
				"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		BufferedImage fit = render(painel, 800, 600);
		double zoomFit = noEdt(() -> painel.camera().zoom());
		int[] portoFit = limitesCor(fit, verde);
		int larguraFit = portoFit[2] - portoFit[0] + 1;
		int alturaFit = portoFit[3] - portoFit[1] + 1;
		assertEquals(LayoutIsometrico.PORTO_LARGURA_MUNDO * zoomFit, larguraFit, 2.0,
				"porto desenhado com 180 mundo * zoom no fit: " + larguraFit + " (zoom=" + zoomFit + ")");
		assertEquals(LayoutIsometrico.PORTO_ALTURA_MUNDO * zoomFit, alturaFit, 2.0,
				"porto desenhado com 135 mundo * zoom no fit: " + alturaFit + " (zoom=" + zoomFit + ")");
		var retPorto = noEdt(() -> painel.retangulosRenderizados(0L).get("PORTO:P06"));
		assertNotNull(retPorto);
		assertEquals(LayoutIsometrico.PORTO_LARGURA_MUNDO, retPorto.maxX() - retPorto.minX(), 1e-9,
				"retângulo/obstáculo do porto em 180 mundo");
		assertEquals(LayoutIsometrico.PORTO_ALTURA_MUNDO, retPorto.maxY() - retPorto.minY(), 1e-9,
				"retângulo/obstáculo do porto em 135 mundo");
		PortoIsometrico p06 = LAYOUT.porto("P06").orElseThrow();
		assertTrue(p06.poligono().largura() < LayoutIsometrico.PORTO_LARGURA_MUNDO,
				"polígono de validação do JSON (90) não define o tamanho desenhado do porto");
		int[] ancoraNavioFit = pontoTela(noEdt(() -> painel.ancoraNavio("J1")));
		int[] navioFit = limitesCor(fit, vermelho);
		assertEquals(ancoraNavioFit[0], (navioFit[0] + navioFit[2] + 1) / 2.0, 2.0,
				"base central do sprite do navio alinhada à âncora (x) no fit");
		assertEquals(ancoraNavioFit[1], navioFit[3] + 1, 2.0,
				"base do sprite do navio alinhada à âncora (y) no fit");
		int[] ancoraNpcFit = pontoTela(noEdt(() -> painel.ancoraNpc("NPC-1")));
		int[] npcFit = limitesCor(fit, azul);
		assertEquals(ancoraNpcFit[0], (npcFit[0] + npcFit[2] + 1) / 2.0, 2.0);
		assertEquals(ancoraNpcFit[1], npcFit[3] + 1, 2.0);
		int[] ancoraPortoFit = pontoTela(noEdt(() -> painel.ancoraPorto("P06")));
		assertEquals(verde.getRGB() & 0xFFFFFF, fit.getRGB(ancoraPortoFit[0], ancoraPortoFit[1]) & 0xFFFFFF,
				"pivô padrão do porto (centro/base) mantém a âncora dentro da imagem");

		edt(painel::zoomIn);
		BufferedImage ampliado = render(painel, 800, 600);
		double zoomAmpliado = noEdt(() -> painel.camera().zoom());
		assertTrue(zoomAmpliado > zoomFit);
		int[] portoZoom = limitesCor(ampliado, verde);
		int larguraZoom = portoZoom[2] - portoZoom[0] + 1;
		int alturaZoom = portoZoom[3] - portoZoom[1] + 1;
		assertEquals(LayoutIsometrico.PORTO_LARGURA_MUNDO * zoomAmpliado, larguraZoom, 2.0,
				"porto desenhado com 180 mundo * zoom ampliado: " + larguraZoom);
		assertEquals(LayoutIsometrico.PORTO_ALTURA_MUNDO * zoomAmpliado, alturaZoom, 2.0,
				"porto desenhado com 135 mundo * zoom ampliado: " + alturaZoom);
		assertTrue(larguraZoom > larguraFit, "retângulo do porto cresce com o zoom (largura)");
		assertTrue(alturaZoom > alturaFit, "retângulo do porto cresce com o zoom (altura)");
		int[] ancoraNavioZoom = pontoTela(noEdt(() -> painel.ancoraNavio("J1")));
		int[] navioZoom = limitesCor(ampliado, vermelho);
		assertEquals(ancoraNavioZoom[0], (navioZoom[0] + navioZoom[2] + 1) / 2.0, 2.0);
		assertEquals(ancoraNavioZoom[1], navioZoom[3] + 1, 2.0);
		int[] ancoraNpcZoom = pontoTela(noEdt(() -> painel.ancoraNpc("NPC-1")));
		int[] npcZoom = limitesCor(ampliado, azul);
		assertEquals(ancoraNpcZoom[0], (npcZoom[0] + npcZoom[2] + 1) / 2.0, 2.0);
		assertEquals(ancoraNpcZoom[1], npcZoom[3] + 1, 2.0);
	}

	@Test
	void precarregarImagensCarregaForaDaEdtEPainelPreCarregadoNaoChamaFornecedor() {
		int[] chamadas = { 0 };
		BufferedImage tiny = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		FornecedorArtes contador = new FornecedorArtes() {
			private Optional<Image> contar() {
				chamadas[0]++;
				return Optional.of(tiny);
			}

			@Override
			public Optional<Image> imagem(String chave) {
				return contar();
			}

			@Override
			public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
				return contar();
			}

			@Override
			public Optional<Image> porto(String portoId, Nacao nacao) {
				return contar();
			}

			@Override
			public Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
				return contar();
			}

			@Override
			public Optional<Image> embarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata) {
				return contar();
			}

			@Override
			public Optional<Image> mercador(Nacao nacionalidade) {
				return contar();
			}

			@Override
			public Optional<Image> naufragio() {
				return contar();
			}

			@Override
			public Optional<Image> caixasCarga() {
				return contar();
			}

			@Override
			public Ponto2D pivoEmbarcacao(TipoNavio tipo, int direcao, Nacao nacao, int largura, int altura) {
				chamadas[0]++;
				return new Ponto2D(largura / 2.0, Math.max(0.0, altura - 16.0));
			}

			@Override
			public Ponto2D pivoEmbarcacaoJogador(TipoNavio tipo, int direcao, int largura, int altura) {
				chamadas[0]++;
				return new Ponto2D(largura / 2.0, Math.max(0.0, altura - 16.0));
			}

			@Override
			public Ponto2D pivoEmbarcacaoNpc(TipoNavio tipo, int direcao, Nacao nacao, boolean pirata,
					int largura, int altura) {
				chamadas[0]++;
				return new Ponto2D(largura / 2.0, Math.max(0.0, altura - 16.0));
			}

			@Override
			public Ponto2D pivoPorto(String portoId, Nacao nacao, int largura, int altura) {
				chamadas[0]++;
				return new Ponto2D(largura / 2.0, Math.max(0.0, altura - 16.0));
			}
		};
		// Chamada fora da EDT (thread de teste), sem tocar Swing.
		Map<String, Image> preCarregadas = TabuleiroIsometricoPanel.precarregarImagens(LAYOUT, MAPA, contador);
		int totalEsperado = 1 + 16 + TipoNavio.values().length * 8 * (1 + Nacao.values().length * 2)
				+ 4 + 1 + 1;
		assertEquals(totalEsperado, preCarregadas.size(),
				"mapa-base + 16 portos + sprites jogador/NPC + 4 mercadores + naufrágio + caixas");
		assertEquals(totalEsperado, chamadas[0]);
		assertTrue(preCarregadas.containsKey("chave:mapa-base"));
		assertTrue(preCarregadas.containsKey("porto:P01:" + MAPA.portosPorId().get("P01").nacao().name()));
		assertTrue(preCarregadas.containsKey("embJogador:ESCUNA:2"));
		assertTrue(preCarregadas.containsKey("embNpc:GALEAO:7:FRANCA:true"));
		assertTrue(preCarregadas.containsKey("mercador:ESPANHA"));
		assertTrue(preCarregadas.containsKey("mercador:INGLATERRA"));
		assertTrue(preCarregadas.containsKey("mercador:FRANCA"));
		assertTrue(preCarregadas.containsKey("mercador:HOLANDA"));
		assertTrue(preCarregadas.containsKey("naufragio"));
		assertTrue(preCarregadas.containsKey("caixasCarga"));
		int chamadasAposPrecarregar = chamadas[0];

		TabuleiroIsometricoPanel painel = noEdt(() -> {
			TabuleiroIsometricoPanel criado = new TabuleiroIsometricoPanel(LAYOUT, MAPA, contador, preCarregadas);
			criado.setSize(800, 600);
			return criado;
		});
		edt(() -> painel.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana"), Set.of(),
				ObjetoApresentacao.empty()));
		render(painel, 800, 600);
		edt(painel::zoomIn);
		render(painel, 800, 600);
		arrastar(painel, 400, 300, 470, 340);
		render(painel, 800, 600);
		int[] telaNavio = pontoTela(noEdt(() -> painel.ancoraNavioProprio()));
		noEdt(() -> {
			painel.ancoraNavio("J1");
			painel.ancoraNavio("J2");
			painel.ancoraNpc("NPC-1");
			painel.ancoraZona("Z05");
			painel.ancoraPorto("P06");
			return painel.alvoEm(telaNavio[0], telaNavio[1]);
		});
		assertEquals(chamadasAposPrecarregar, chamadas[0],
				"painel pré-carregado não pode consultar o fornecedor em construção/paint/âncoras/hit-test");
		edt(() -> painel.atualizarVisao(publicaComMarcadores(List.of(), List.of(),
				List.of(mercadorJson("Z05", true, true, false, "ESPANHA", "M-1")),
				List.of(desfechoJson("Z05", "NAUFRAGIO", "F-1", "ESPANHA"),
						desfechoJson("Z06", "CARGAS", "F-2", "FRANCA"))),
				"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		render(painel, 800, 600);
		assertEquals(chamadasAposPrecarregar, chamadas[0],
				"painel pré-carregado não pode consultar o fornecedor para marcadores em paint");
		var posMarcadores = noEdt(() -> painel.posicoesRenderizadas(0L));
		assertTrue(posMarcadores.containsKey("MERCADOR:Z05"));
		assertTrue(posMarcadores.containsKey("CENA:Z05"));
		assertTrue(posMarcadores.containsKey("CENA:Z06"));

		// Mapa pré-carregado vazio: nenhuma chave disponível, fallback Java2D sem chamar o fornecedor.
		Map<String, Image> vazio = Map.of();
		TabuleiroIsometricoPanel semImagens = noEdt(() -> {
			TabuleiroIsometricoPanel criado = new TabuleiroIsometricoPanel(LAYOUT, MAPA, contador, vazio);
			criado.setSize(800, 600);
			return criado;
		});
		edt(() -> semImagens.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana"), Set.of(),
				ObjetoApresentacao.empty()));
		assertNotNull(render(semImagens, 800, 600));
		assertNotNull(noEdt(() -> semImagens.ancoraNavio("J1")));
		assertEquals(chamadasAposPrecarregar, chamadas[0],
				"fallback do painel pré-carregado não pode chamar o fornecedor");
	}

	private static TabuleiroIsometricoPanel painelSemArtes(long[] relogio) {
		FornecedorArtes vazio = new FornecedorArtes() {
			@Override
			public Optional<Image> imagem(String chave) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> porto(String portoId, Nacao nacao) {
				return Optional.empty();
			}
		};
		return novoPainel(relogio, vazio);
	}

	@Test
	void botoesCameraExecutamZoomFitESaoBloqueadosComMenuAberto() {
		List<String> eventos = new CopyOnWriteArrayList<>();
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel painel = novoPainel(relogio);
		edt(() -> {
			painel.definirOuvinte(new OuvinteTabuleiroIsometrico() {
				@Override
				public void aoClicarNavio(String jogadorId, int telaX, int telaY) {
					eventos.add("NAVIO:" + jogadorId);
				}

				@Override
				public void aoClicarPorto(String portoId, int telaX, int telaY) {
					eventos.add("PORTO:" + portoId);
				}

				@Override
				public void aoClicarZona(String zonaId, int telaX, int telaY) {
					eventos.add("ZONA:" + zonaId);
				}

				@Override
				public void aoClicarFora(int telaX, int telaY) {
					eventos.add("FORA");
				}
			});
			painel.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana"), Set.of(),
					ObjetoApresentacao.empty());
		});
		render(painel, 800, 600);
		double fitZoom = noEdt(() -> painel.camera().zoom());
		TabuleiroIsometricoPanel.BotaoCamera zoomIn = TabuleiroIsometricoPanel.BotaoCamera.ZOOM_IN;
		TabuleiroIsometricoPanel.BotaoCamera zoomOut = TabuleiroIsometricoPanel.BotaoCamera.ZOOM_OUT;
		TabuleiroIsometricoPanel.BotaoCamera reset = TabuleiroIsometricoPanel.BotaoCamera.RESET;
		Rectangle areaIn = noEdt(() -> painel.areaBotaoCamera(zoomIn));
		Rectangle areaOut = noEdt(() -> painel.areaBotaoCamera(zoomOut));
		Rectangle areaReset = noEdt(() -> painel.areaBotaoCamera(reset));
		assertTrue(areaIn.x > 700 && areaIn.y > 400, "botões no canto inferior direito");
		assertEquals(zoomIn, noEdt(() -> painel.botaoEm((int) areaIn.getCenterX(), (int) areaIn.getCenterY())).orElseThrow());

		clicar(painel, (int) areaIn.getCenterX(), (int) areaIn.getCenterY());
		double aposMais = noEdt(() -> painel.camera().zoom());
		assertTrue(aposMais > fitZoom, "botão + aumenta o zoom");
		assertTrue(eventos.isEmpty(), "clique no botão não aciona callback de mundo: " + eventos);

		clicar(painel, (int) areaOut.getCenterX(), (int) areaOut.getCenterY());
		double aposMenos = noEdt(() -> painel.camera().zoom());
		assertTrue(aposMenos < aposMais, "botão - diminui o zoom");
		assertTrue(eventos.isEmpty());

		edt(painel::zoomIn);
		edt(painel::zoomIn);
		assertTrue(noEdt(() -> painel.camera().zoom()) > fitZoom);
		clicar(painel, (int) areaReset.getCenterX(), (int) areaReset.getCenterY());
		assertTrue(noEdt(() -> painel.camera().emFit()), "botão fit/reset restaura o fit centralizado");
		assertEquals(fitZoom, noEdt(() -> painel.camera().zoom()), 1e-9);
		assertTrue(eventos.isEmpty());

		// Com menu aberto os botões também são bloqueados.
		edt(() -> painel.definirMenuAberto(true));
		double zoomAntesMenu = noEdt(() -> painel.camera().zoom());
		clicar(painel, (int) areaIn.getCenterX(), (int) areaIn.getCenterY());
		assertEquals(zoomAntesMenu, noEdt(() -> painel.camera().zoom()), 1e-12);
		assertTrue(eventos.isEmpty());
		edt(() -> painel.definirMenuAberto(false));

		// Botões são desenhados em Java2D mesmo sem nenhuma arte.
		TabuleiroIsometricoPanel semArtes = painelSemArtes(relogio);
		BufferedImage imagem = render(semArtes, 800, 600);
		Rectangle areaSemArtes = noEdt(() -> semArtes.areaBotaoCamera(zoomIn));
		Color centro = new Color(imagem.getRGB((int) areaSemArtes.getCenterX(),
				(int) areaSemArtes.getCenterY()), true);
		assertTrue(centro.getRed() > 180 && centro.getGreen() > 180 && centro.getBlue() > 180,
				"símbolo + visível no botão mesmo sem artes: " + centro);
		clicar(semArtes, (int) areaSemArtes.getCenterX(), (int) areaSemArtes.getCenterY());
		assertTrue(noEdt(() -> semArtes.camera().zoom()) > noEdt(() -> semArtes.camera().fitZoom()),
				"botão funciona mesmo sem artes");
	}

	private static double distanciaEntreRetangulos(TabuleiroIsometricoPanel.RetanguloRenderizado a,
			TabuleiroIsometricoPanel.RetanguloRenderizado b) {
		double dx = Math.max(0.0, Math.max(a.minX() - b.maxX(), b.minX() - a.maxX()));
		double dy = Math.max(0.0, Math.max(a.minY() - b.maxY(), b.minY() - a.maxY()));
		return Math.hypot(dx, dy);
	}

	private static void assertRetanguloDentroDoPoligono(
			TabuleiroIsometricoPanel.RetanguloRenderizado r, PoligonoIsometrico poligono, String contexto) {
		for (Ponto2D canto : List.of(new Ponto2D(r.minX(), r.minY()), new Ponto2D(r.maxX(), r.minY()),
				new Ponto2D(r.minX(), r.maxY()), new Ponto2D(r.maxX(), r.maxY()))) {
			assertTrue(poligono.contem(canto),
					contexto + ": canto " + canto + " fora da zona (retângulo " + r + ")");
		}
	}

	/**
	 * Garante que entidades não se sobrepõem entre si nem a portos alheios; a
	 * única sobreposição admitida é a do navio atracado com o próprio porto.
	 */
	private static void assertSemSobreposicao(Map<String, String> portosEncostados,
			Map<String, TabuleiroIsometricoPanel.RetanguloRenderizado> retangulos, String contexto) {
		List<String> chaves = new ArrayList<>(retangulos.keySet());
		for (int i = 0; i < chaves.size(); i++) {
			String chaveI = chaves.get(i);
			for (int j = i + 1; j < chaves.size(); j++) {
				String chaveJ = chaves.get(j);
				if ((chaveI.startsWith("PORTO:") && chaveJ.startsWith("PORTO:"))
						|| encostaNoPorto(chaveI, chaveJ, portosEncostados)
						|| encostaNoPorto(chaveJ, chaveI, portosEncostados)) {
					continue;
				}
				assertFalse(retangulos.get(chaveI).intersecta(retangulos.get(chaveJ)),
						contexto + ": " + chaveI + " " + retangulos.get(chaveI) + " sobrepõe " + chaveJ + " "
								+ retangulos.get(chaveJ));
			}
		}
	}

	private static boolean encostaNoPorto(String chaveEntidade, String chavePorto,
			Map<String, String> portosEncostados) {
		if (!chavePorto.startsWith("PORTO:") || chaveEntidade.startsWith("PORTO:")) {
			return false;
		}
		return chavePorto.substring("PORTO:".length()).equals(portosEncostados.get(chaveEntidade));
	}

	@Test
	void mapaCobreAreaUtilNoFitCoverSemFaixasVazias() {
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel painel = novoPainel(relogio);
		render(painel, 800, 600);
		double fitEsperado = Math.max(800.0 / 2560.0, 600.0 / 1440.0);
		assertEquals(fitEsperado, noEdt(() -> painel.camera().fitZoom()), 1e-9);
		assertEquals(fitEsperado, noEdt(() -> painel.camera().zoom()), 1e-9);
		assertEquals(fitEsperado, noEdt(() -> painel.camera().zoomMin()), 1e-9);
		assertEquals(4.0 * fitEsperado, noEdt(() -> painel.camera().zoomMax()), 1e-9);
		assertTrue(noEdt(() -> painel.camera().emFit()));
		for (int[] ponto : new int[][] { { 0, 0 }, { 799, 0 }, { 0, 599 }, { 799, 599 }, { 400, 5 },
				{ 400, 595 } }) {
			Ponto2D mundo = noEdt(() -> painel.camera().telaParaMundo(ponto[0], ponto[1]));
			assertTrue(mundo.x() >= 0.0 && mundo.x() <= 2560.0 && mundo.y() >= 0.0 && mundo.y() <= 1440.0,
					"fit cover mantém a tela dentro do mundo: " + mundo);
			assertTrue(noEdt(() -> painel.alvoEm(ponto[0], ponto[1])).isPresent(),
					"área útil coberta em " + ponto[0] + "," + ponto[1]);
		}
		// Viewports do requisito: sempre cobrindo, com o mesmo contrato de zoom.
		for (int[] vp : new int[][] { { 1084, 949 }, { 1400, 700 } }) {
			render(painel, vp[0], vp[1]);
			double fit = Math.max(vp[0] / 2560.0, vp[1] / 1440.0);
			assertEquals(fit, noEdt(() -> painel.camera().fitZoom()), 1e-9);
			assertEquals(fit, noEdt(() -> painel.camera().zoomMin()), 1e-9);
			assertEquals(4.0 * fit, noEdt(() -> painel.camera().zoomMax()), 1e-9);
			assertTrue(noEdt(() -> painel.camera().emFit()));
			for (int[] canto : new int[][] { { 1, 1 }, { vp[0] - 2, 1 }, { 1, vp[1] - 2 },
					{ vp[0] - 2, vp[1] - 2 } }) {
				Ponto2D mundo = noEdt(() -> painel.camera().telaParaMundo(canto[0], canto[1]));
				assertTrue(mundo.x() >= 0.0 && mundo.x() <= 2560.0 && mundo.y() >= 0.0
						&& mundo.y() <= 1440.0, "canto cai fora do mundo: " + mundo);
			}
		}
	}

	@Test
	void naviosAtracadosEncostamNoPortoEDocasMultiplasSaoSeparadas() {
		long[] relogio = { 0L };
		List<ObjetoApresentacao> navios = List.of(
				navioJson("J1", "Z02", "P02", "ESCUNA"),
				navioJson("J2", "Z02", "P02", "CARAVELA"),
				navioJson("J3", "Z02", "P02", "FRAGATA"),
				navioJson("J4", "Z02", "P02", "GALEAO"));
		Map<String, String> nomes = Map.of("J1", "Ana", "J2", "Beto", "J3", "Caio", "J4", "Duda");
		TabuleiroIsometricoPanel painel = novoPainel(relogio);
		edt(() -> painel.atualizarVisao(publica(navios, List.of()), "J1", nomes, Set.of(),
				ObjetoApresentacao.empty()));
		var retangulos = noEdt(() -> painel.retangulosRenderizados(0L));
		assertSemSobreposicao(noEdt(() -> painel.portosEncostados(0L)), retangulos,
				"docas múltiplas em P02");
		var porto = retangulos.get("PORTO:P02");
		assertNotNull(porto);
		ZonaIsometrica zonaP02 = LAYOUT.zona("Z02").orElseThrow();
		var caixaPorto = noEdt(() -> painel.caixaEncostoPorto(LAYOUT.porto("P02").orElseThrow()));
		var posicoes = noEdt(() -> painel.posicoesRenderizadas(0L));
		int encostados = 0;
		for (String id : List.of("J1", "J2", "J3", "J4")) {
			var navio = retangulos.get("NAVIO:" + id);
			assertNotNull(navio, "retângulo do navio ausente: " + id);
			assertRetanguloDentroDoPoligono(navio, zonaP02.poligono(), "navio " + id);
			assertEquals("P02", noEdt(() -> painel.portosEncostados(0L)).get("NAVIO:" + id),
					"navio atracado deve encostar no porto P02: " + id);
			assertEquals(120.0 * TabuleiroIsometricoPanel.ESCALA_NAVIO_ATRACADO,
					navio.maxX() - navio.minX(), 1e-6, "navio atracado 40% menor: " + id);
			var anel = TabuleiroIsometricoPanel.retanguloAnelNavio(posicoes.get("NAVIO:" + id),
					TabuleiroIsometricoPanel.ESCALA_NAVIO_ATRACADO);
			if (distanciaEntreRetangulos(anel, caixaPorto) <= 1e-6) {
				encostados++;
				assertFalse(anel.intersecta(caixaPorto),
						"anel do navio atracado apenas encosta no porto: " + id);
			} else {
				assertFalse(navio.intersecta(porto),
						"doca excedente (cais cheio) não sobrepõe o porto: " + id);
			}
		}
		assertTrue(encostados >= 3, "docas com o anel encostado no porto: " + encostados);
		// Determinismo: duas instâncias com o mesmo payload geram as mesmas posições.
		TabuleiroIsometricoPanel outro = novoPainel(new long[] { 0L });
		edt(() -> outro.atualizarVisao(publica(navios, List.of()), "J1", nomes, Set.of(),
				ObjetoApresentacao.empty()));
		var posicoesA = noEdt(() -> painel.posicoesRenderizadas(0L));
		var posicoesB = noEdt(() -> outro.posicoesRenderizadas(0L));
		assertEquals(posicoesA.keySet(), posicoesB.keySet());
		for (String chave : posicoesA.keySet()) {
			assertEquals(posicoesA.get(chave).x(), posicoesB.get(chave).x(), 1e-9);
			assertEquals(posicoesA.get(chave).y(), posicoesB.get(chave).y(), 1e-9);
		}
	}

	@Test
	void retangulosDePortoENavioUsamPivoBaseRealDosSprites() {
		PortoIsometrico p01 = LAYOUT.porto("P01").orElseThrow();
		TabuleiroIsometricoPanel.RetanguloRenderizado porto = TabuleiroIsometricoPanel.retanguloPorto(p01.ancora());
		assertEquals(p01.ancora().x() - 90.0, porto.minX(), 1e-9);
		assertEquals(p01.ancora().x() + 90.0, porto.maxX(), 1e-9);
		assertEquals(p01.ancora().y() - 129.375, porto.minY(), 1e-9,
				"topo do porto = âncora - (368/384)*135");
		assertEquals(p01.ancora().y() + 5.625, porto.maxY(), 1e-9,
				"base do porto = âncora + (16/384)*135");
		Ponto2D ancora = new Ponto2D(700.0, 700.0);
		TabuleiroIsometricoPanel.RetanguloRenderizado navio = TabuleiroIsometricoPanel.retanguloEntidade(
				TipoAlvo.NAVIO, ancora);
		assertEquals(ancora.x() - 60.0, navio.minX(), 1e-9);
		assertEquals(ancora.x() + 60.0, navio.maxX(), 1e-9);
		assertEquals(ancora.y() - 110.0, navio.minY(), 1e-9, "topo navio = âncora - 120*(1 - 16/192)");
		assertEquals(ancora.y() + 10.0, navio.maxY(), 1e-9, "base navio = âncora + 120*16/192");
		TabuleiroIsometricoPanel.RetanguloRenderizado npc = TabuleiroIsometricoPanel.retanguloEntidade(
				TipoAlvo.NPC, ancora);
		assertEquals(ancora.x() - 50.0, npc.minX(), 1e-9);
		assertEquals(ancora.x() + 50.0, npc.maxX(), 1e-9);
		assertEquals(ancora.y() - (100.0 - 100.0 * 16.0 / 192.0), npc.minY(), 1e-9);
		assertEquals(ancora.y() + 100.0 * 16.0 / 192.0, npc.maxY(), 1e-9);
	}

	@Test
	void todosOsPortosTemDocaEncostadaDentroDaZonaEMundo() {
		for (PortoIsometrico porto : LAYOUT.portos()) {
			TabuleiroIsometricoPanel painel = novoPainel(new long[] { 0L });
			edt(() -> painel.atualizarVisao(
					publica(List.of(navioJson("J1", porto.zonaId(), porto.id(), "ESCUNA")), List.of()),
					"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
			var retangulos = noEdt(() -> painel.retangulosRenderizados(0L));
			var rNavio = retangulos.get("NAVIO:J1");
			assertNotNull(rNavio, "retângulo do navio ausente em " + porto.id());
			var ancora = noEdt(() -> painel.posicoesRenderizadas(0L)).get("NAVIO:J1");
			var anel = TabuleiroIsometricoPanel.retanguloAnelNavio(ancora,
					TabuleiroIsometricoPanel.ESCALA_NAVIO_ATRACADO);
			var caixaPorto = noEdt(() -> painel.caixaEncostoPorto(porto));
			assertEquals(0.0, distanciaEntreRetangulos(anel, caixaPorto), 1e-6,
					"anel do navio atracado deve encostar no porto " + porto.id());
			assertFalse(anel.intersecta(caixaPorto),
					"anel atracado em " + porto.id() + " encosta sem invadir o porto");
			assertTrue(rNavio.minX() >= 0.0 && rNavio.minY() >= 0.0
					&& rNavio.maxX() <= LAYOUT.mundoLargura()
					&& rNavio.maxY() <= LAYOUT.mundoAltura(),
					"retângulo do navio de " + porto.id() + " deve caber no mundo: " + rNavio);
			ZonaIsometrica zona = LAYOUT.zona(porto.zonaId()).orElseThrow();
			assertRetanguloDentroDoPoligono(rNavio, zona.poligono(), "doca " + porto.id());
		}
	}

	@Test
	void quatroJogadoresESeisNpcsUsamSlotsDaZonaEGrupoExcedenteSemSobreposicao() {
		List<ObjetoApresentacao> navios = new ArrayList<>();
		for (int i = 1; i <= 4; i++) {
			navios.add(navioJson("J" + i, "Z09", null, "ESCUNA"));
		}
		List<ObjetoApresentacao> npcs = new ArrayList<>();
		for (int i = 1; i <= 6; i++) {
			npcs.add(npcJson("NPC-" + i, "Z09", "NPC " + i, "CARAVELA", "ESPANHA", "NAVAL"));
		}
		TabuleiroIsometricoPanel painel = novoPainel(new long[] { 0L });
		edt(() -> painel.atualizarVisao(publica(navios, npcs), "J1",
				Map.of("J1", "Ana", "J2", "Beto", "J3", "Caio", "J4", "Duda"), Set.of(),
				ObjetoApresentacao.empty()));
		var retangulos = noEdt(() -> painel.retangulosRenderizados(0L));
		assertEquals(16 + 4 + 6, retangulos.size());
		assertSemSobreposicao(noEdt(() -> painel.portosEncostados(0L)), retangulos,
				"Z09 com 4 jogadores e 6 NPCs nos slots");
		assertEquals(4, LAYOUT.ancorasNavio("Z09").size());
		assertEquals(6, LAYOUT.ancorasNpc("Z09").size());
		for (int i = 1; i <= 4; i++) {
			assertNotNull(retangulos.get("NAVIO:J" + i), "navio J" + i + " presente");
		}
		for (int i = 1; i <= 6; i++) {
			assertNotNull(retangulos.get("NPC:NPC-" + i), "NPC-" + i + " presente");
		}

		// Grupo acima dos slots (5 navios + 7 NPCs): fallback sem sobreposição.
		List<ObjetoApresentacao> naviosExcedentes = new ArrayList<>(navios);
		naviosExcedentes.add(navioJson("J5", "Z09", null, "ESCUNA"));
		List<ObjetoApresentacao> npcsExcedentes = new ArrayList<>(npcs);
		npcsExcedentes.add(npcJson("NPC-7", "Z09", "NPC 7", "FRAGATA", "FRANCA", "PIRATA"));
		TabuleiroIsometricoPanel excedente = novoPainel(new long[] { 0L });
		edt(() -> excedente.atualizarVisao(publica(naviosExcedentes, npcsExcedentes), "J1",
				Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		var retangulosExcedente = noEdt(() -> excedente.retangulosRenderizados(0L));
		assertEquals(16 + 5 + 7, retangulosExcedente.size());
		assertSemSobreposicao(noEdt(() -> excedente.portosEncostados(0L)), retangulosExcedente,
				"Z09 com 5 navios e 7 NPCs (fallback)");
	}

	@Test
	void entidadesNaoSeSobrepoemQuandoHaMaisEntidadesQueOsSlots() {
		TabuleiroIsometricoPanel painel = novoPainel(new long[] { 0L });
		List<ObjetoApresentacao> navios = List.of(
				navioJson("J1", "Z05", null, "ESCUNA"),
				navioJson("J2", "Z05", null, "CARAVELA"),
				navioJson("J3", "Z05", null, "FRAGATA"),
				navioJson("J4", "Z05", null, "GALEAO"));
		List<ObjetoApresentacao> npcs = List.of(
				npcJson("NPC-1", "Z05", "Pirata 1", "ESCUNA", "DESCONHECIDA", "PIRATA"),
				npcJson("NPC-2", "Z05", "Naval 2", "CARAVELA", "ESPANHA", "NAVAL"),
				npcJson("NPC-3", "Z05", "Mercante 3", "FRAGATA", "INGLATERRA", "MERCANTE"));
		edt(() -> painel.atualizarVisao(publica(navios, npcs), "J1", Map.of("J1", "Ana"), Set.of(),
				ObjetoApresentacao.empty()));
		var retangulos = noEdt(() -> painel.retangulosRenderizados(0L));
		assertEquals(16 + 4 + 3, retangulos.size());
		assertSemSobreposicao(noEdt(() -> painel.portosEncostados(0L)), retangulos,
				"Z05 com mais entidades que slots");
		assertEquals(noEdt(() -> painel.posicoesRenderizadas(0L)),
				noEdt(() -> painel.posicoesRenderizadas(0L)), "resolvedor idempotente no repouso");
	}

	@Test
	void separacaoPorQuadroDuranteAnimacaoSemSobreposicaoEConvergeAoRepouso() {
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel painel = novoPainel(relogio);
		Map<String, String> nomes = Map.of("J1", "Ana", "J2", "Beto");
		ObjetoApresentacao inicial = publica(List.of(
				navioJson("J1", "Z02", null, "ESCUNA"),
				navioJson("J2", "Z02", "P02", "CARAVELA")), List.of());
		edt(() -> painel.atualizarVisao(inicial, "J1", nomes, Set.of(), ObjetoApresentacao.empty()));
		assertSemSobreposicao(noEdt(() -> painel.portosEncostados(0L)),
				noEdt(() -> painel.retangulosRenderizados(0L)), "repouso inicial");

		long duracao = TabuleiroIsometricoPanel.DURACAO_ANIMACAO_NANOS;
		// J1 entra no porto P02 enquanto J2 continua atracado no mesmo porto.
		ObjetoApresentacao entrada = publica(List.of(
				navioJson("J1", "Z02", "P02", "ESCUNA"),
				navioJson("J2", "Z02", "P02", "CARAVELA")), List.of());
		edt(() -> painel.atualizarVisao(entrada, "J1", nomes, Set.of(), ObjetoApresentacao.empty()));
		for (long t : new long[] { 0L, duracao / 6, duracao / 2, duracao * 3 / 4,
				duracao - 1_000_000L }) {
			relogio[0] = t;
			noEdt(() -> {
				painel.atualizarAnimacoes();
				return null;
			});
			assertSemSobreposicao(noEdt(() -> painel.portosEncostados(t)),
					noEdt(() -> painel.retangulosRenderizados(t)), "entrada do porto em t=" + t);
		}
		relogio[0] = duracao;
		assertFalse(noEdt(() -> painel.atualizarAnimacoes()));
		var repousoEntrada = noEdt(() -> painel.posicoesRenderizadas(duracao));
		assertSemSobreposicao(noEdt(() -> painel.portosEncostados(duracao)),
				noEdt(() -> painel.retangulosRenderizados(duracao)), "repouso após entrada");
		long inicioSaida = duracao + 1_500_000_000L;
		assertEquals(repousoEntrada, noEdt(() -> painel.posicoesRenderizadas(inicioSaida)),
				"sem jitter: posição de repouso estável após o término");

		// J2 sai do porto para alto-mar em Z02 (transição porto -> mar).
		relogio[0] = inicioSaida;
		ObjetoApresentacao saida = publica(List.of(
				navioJson("J1", "Z02", "P02", "ESCUNA"),
				navioJson("J2", "Z02", null, "CARAVELA")), List.of());
		edt(() -> painel.atualizarVisao(saida, "J1", nomes, Set.of(), ObjetoApresentacao.empty()));
		for (long t : new long[] { inicioSaida, inicioSaida + duracao / 6, inicioSaida + duracao / 2,
				inicioSaida + duracao * 3 / 4, inicioSaida + duracao - 1_000_000L }) {
			relogio[0] = t;
			noEdt(() -> {
				painel.atualizarAnimacoes();
				return null;
			});
			assertSemSobreposicao(noEdt(() -> painel.portosEncostados(t)),
					noEdt(() -> painel.retangulosRenderizados(t)), "saída do porto em t=" + t);
		}
		relogio[0] = inicioSaida + duracao;
		assertFalse(noEdt(() -> painel.atualizarAnimacoes()));
		var repousoSaida = noEdt(() -> painel.posicoesRenderizadas(inicioSaida + duracao));
		assertSemSobreposicao(noEdt(() -> painel.portosEncostados(inicioSaida + duracao)),
				noEdt(() -> painel.retangulosRenderizados(inicioSaida + duracao)), "repouso após saída");
		assertEquals(repousoSaida,
				noEdt(() -> painel.posicoesRenderizadas(inicioSaida + duracao + 2_000_000_000L)));
	}

	@Test
	void coresDosAneisSeguemPaletaDoRequisitoEContraste() {
		assertEquals(0xE27D7D, TabuleiroIsometricoPanel.corAnelNavio("J1", List.of()).getRGB() & 0xFFFFFF);
		assertEquals(0x7DD99A, TabuleiroIsometricoPanel.corAnelNavio("J2", List.of()).getRGB() & 0xFFFFFF);
		assertEquals(0xE0B45C, TabuleiroIsometricoPanel.corAnelNavio("J3", List.of()).getRGB() & 0xFFFFFF);
		assertEquals(0x6FC3DF, TabuleiroIsometricoPanel.corAnelNavio("J4", List.of()).getRGB() & 0xFFFFFF);
		List<String> ordem = List.of("J9", "J8", "J7", "J6");
		assertEquals(0xE27D7D, TabuleiroIsometricoPanel.corAnelNavio("J9", ordem).getRGB() & 0xFFFFFF);
		assertEquals(0x7DD99A, TabuleiroIsometricoPanel.corAnelNavio("J8", ordem).getRGB() & 0xFFFFFF);
		assertEquals(0xE0B45C, TabuleiroIsometricoPanel.corAnelNavio("J7", ordem).getRGB() & 0xFFFFFF);
		assertEquals(0x6FC3DF, TabuleiroIsometricoPanel.corAnelNavio("J6", ordem).getRGB() & 0xFFFFFF);
		assertEquals(0xE27D7D, TabuleiroIsometricoPanel.corAnelNavio("J5", List.of()).getRGB() & 0xFFFFFF);
		assertEquals(0x7DD99A, TabuleiroIsometricoPanel.corAnelNavio("J6", List.of()).getRGB() & 0xFFFFFF);
		assertEquals(0xE0B45C, TabuleiroIsometricoPanel.corAnelNavio("J7", List.of()).getRGB() & 0xFFFFFF);
		assertEquals(0x6FC3DF, TabuleiroIsometricoPanel.corAnelNavio("J8", List.of()).getRGB() & 0xFFFFFF);
		assertEquals(0xE27D7D, TabuleiroIsometricoPanel.corAnelNavio(null, null).getRGB() & 0xFFFFFF);
		assertEquals(0x111111, TabuleiroIsometricoPanel.corAnelNpc(true).getRGB() & 0xFFFFFF);
		assertEquals(0xFFFFFF, TabuleiroIsometricoPanel.corAnelNpc(false).getRGB() & 0xFFFFFF);
		Color contrastePirata = TabuleiroIsometricoPanel.corContrasteAnel(TabuleiroIsometricoPanel.corAnelNpc(true));
		Color contrasteBranco = TabuleiroIsometricoPanel.corContrasteAnel(TabuleiroIsometricoPanel.corAnelNpc(false));
		assertTrue(contrastePirata.getRed() > 200 && contrastePirata.getGreen() > 200
				&& contrastePirata.getBlue() > 200, "halo claro para pirata preto");
		assertTrue(contrasteBranco.getRed() < 60 && contrasteBranco.getGreen() < 60
				&& contrasteBranco.getBlue() < 60, "halo escuro para NPC branco");
		Color contrasteJ1 = TabuleiroIsometricoPanel.corContrasteAnel(
				TabuleiroIsometricoPanel.corAnelNavio("J1", List.of()));
		assertTrue(contrasteJ1.getRed() < 60 && contrasteJ1.getGreen() < 60 && contrasteJ1.getBlue() < 60);
	}

	private static int contarPixelsAproximados(BufferedImage img, Color alvo, int tolerancia, int x0, int y0,
			int x1, int y1) {
		int total = 0;
		int minX = Math.max(0, x0);
		int minY = Math.max(0, y0);
		int maxX = Math.min(img.getWidth() - 1, x1);
		int maxY = Math.min(img.getHeight() - 1, y1);
		for (int y = minY; y <= maxY; y++) {
			for (int x = minX; x <= maxX; x++) {
				if (corAproximada(img.getRGB(x, y), alvo, tolerancia)) {
					total++;
				}
			}
		}
		return total;
	}

	private static int[] limitesAproximados(BufferedImage img, Color alvo, int tolerancia, int x0, int y0,
			int x1, int y1) {
		int minX = Integer.MAX_VALUE;
		int minY = Integer.MAX_VALUE;
		int maxX = -1;
		int maxY = -1;
		int regMinX = Math.max(0, x0);
		int regMinY = Math.max(0, y0);
		int regMaxX = Math.min(img.getWidth() - 1, x1);
		int regMaxY = Math.min(img.getHeight() - 1, y1);
		for (int y = regMinY; y <= regMaxY; y++) {
			for (int x = regMinX; x <= regMaxX; x++) {
				if (corAproximada(img.getRGB(x, y), alvo, tolerancia)) {
					minX = Math.min(minX, x);
					minY = Math.min(minY, y);
					maxX = Math.max(maxX, x);
					maxY = Math.max(maxY, y);
				}
			}
		}
		assertTrue(maxX >= 0, "cor aproximada não encontrada: " + alvo);
		return new int[] { minX, minY, maxX, maxY };
	}

	private static boolean corAproximada(int rgb, Color alvo, int tolerancia) {
		int r = (rgb >> 16) & 0xFF;
		int g = (rgb >> 8) & 0xFF;
		int b = rgb & 0xFF;
		return Math.abs(r - alvo.getRed()) <= tolerancia && Math.abs(g - alvo.getGreen()) <= tolerancia
				&& Math.abs(b - alvo.getBlue()) <= tolerancia;
	}

	@Test
	void renderHeadlessAnelColoridoEscalaComZoomENaoCobreSprite() {
		long[] relogio = { 0L };
		Color ciano = new Color(0, 200, 255);
		BufferedImage sprite = imagemSolida(60, 60, ciano);
		FornecedorArtes artes = new FornecedorArtes() {
			@Override
			public Optional<Image> imagem(String chave) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> porto(String portoId, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> embarcacaoJogador(TipoNavio tipo, int direcao) {
				return Optional.of(sprite);
			}
		};
		TabuleiroIsometricoPanel painel = novoPainel(relogio, artes);
		edt(() -> painel.atualizarVisao(
				publica(List.of(navioJson("J1", "Z17", null, "ESCUNA")), List.of()), "J1",
				Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		BufferedImage fit = render(painel, 800, 600);
		Color anelJ1 = new Color(0xE27D7D);
		int[] telaNavio = pontoTela(noEdt(() -> painel.ancoraNavio("J1")));
		Color centroSprite = new Color(fit.getRGB(telaNavio[0], telaNavio[1] - 12), true);
		assertEquals(ciano.getRGB() & 0xFFFFFF, centroSprite.getRGB() & 0xFFFFFF,
				"anel/sombra não pode cobrir o sprite");
		var elipseFit = noEdt(() -> painel.elipseAnelRenderizada("NAVIO:J1", 0L));
		assertNotNull(elipseFit);
		assertTrue(elipseFit.raioX() > 0 && elipseFit.raioY() > 0);
		assertTrue(elipseFit.raioX() > elipseFit.raioY(), "anel elíptico proporcional ao barco");
		int[] regiaoFit = regiaoElipse(elipseFit, 10);
		int pixelsAnelFit = contarPixelsAproximados(fit, anelJ1, 35, regiaoFit[0], regiaoFit[1],
				regiaoFit[2], regiaoFit[3]);
		assertTrue(pixelsAnelFit > 20, "anel colorido de J1 deve estar visível no render: " + pixelsAnelFit);
		int[] limitesFit = limitesAproximados(fit, anelJ1, 35, regiaoFit[0], regiaoFit[1], regiaoFit[2],
				regiaoFit[3]);
		int larguraAnelFit = limitesFit[2] - limitesFit[0] + 1;

		edt(painel::zoomIn);
		BufferedImage ampliado = render(painel, 800, 600);
		var elipseZoom = noEdt(() -> painel.elipseAnelRenderizada("NAVIO:J1", 0L));
		double fitZoom = noEdt(() -> painel.camera().fitZoom());
		double razaoZoom = noEdt(() -> painel.camera().zoom()) / fitZoom;
		assertEquals(razaoZoom, elipseZoom.raioX() / elipseFit.raioX(), 1e-9, "anel proporcional ao zoom (x)");
		assertEquals(razaoZoom, elipseZoom.raioY() / elipseFit.raioY(), 1e-9, "anel proporcional ao zoom (y)");
		assertTrue(elipseZoom.raioX() > elipseFit.raioX());
		int[] regiaoZoom = regiaoElipse(elipseZoom, 10);
		int pixelsAnelZoom = contarPixelsAproximados(ampliado, anelJ1, 35, regiaoZoom[0], regiaoZoom[1],
				regiaoZoom[2], regiaoZoom[3]);
		assertTrue(pixelsAnelZoom > 0, "anel continua visível com zoom");
		int[] limitesZoom = limitesAproximados(ampliado, anelJ1, 35, regiaoZoom[0], regiaoZoom[1],
				regiaoZoom[2], regiaoZoom[3]);
		assertTrue(limitesZoom[2] - limitesZoom[0] + 1 > larguraAnelFit, "anel cresce com o zoom");
	}

	@Test
	void cliqueEmQualquerPontoDoAnelDoNavioDoJogadorAcertaONavio() {
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel painel = novoPainel(relogio);
		edt(() -> painel.atualizarVisao(publicaCompleta(), "J1", Map.of("J1", "Ana", "J2", "Bia"),
				Set.of(), ObjetoApresentacao.empty()));
		render(painel, 800, 600);

		// J1 atracado no porto (anel 40% menor) e J2 em alto-mar: qualquer ponto do
		// anel pintado — inclusive as pontas esquerda/direita, fora do casco — acerta
		// o navio para abrir o menu flutuante do jogador.
		for (String id : List.of("J1", "J2")) {
			TabuleiroIsometricoPanel.ElipseRenderizada elipse = noEdt(
					() -> painel.elipseAnelRenderizada("NAVIO:" + id, relogio[0]));
			assertNotNull(elipse);
			List<Ponto2D> noAnel = List.of(
					new Ponto2D(elipse.centroX() - elipse.raioX() + 1.0, elipse.centroY()),
					new Ponto2D(elipse.centroX() + elipse.raioX() - 1.0, elipse.centroY()),
					new Ponto2D(elipse.centroX(), elipse.centroY() - elipse.raioY() + 1.0),
					new Ponto2D(elipse.centroX(), elipse.centroY() + elipse.raioY() - 1.0),
					new Ponto2D(elipse.centroX(), elipse.centroY()));
			for (Ponto2D ponto : noAnel) {
				Optional<AlvoTabuleiro> alvo = noEdt(() -> painel.alvoEm((int) Math.round(ponto.x()),
						(int) Math.round(ponto.y())));
				assertTrue(alvo.isPresent() && alvo.get().tipo() == TipoAlvo.NAVIO
						&& id.equals(alvo.get().id()),
						"ponto do anel de " + id + " deve acertar o navio: " + ponto + " -> " + alvo);
			}
			// Fora do anel (bem à direita) não acerta mais aquele navio.
			int foraX = (int) Math.round(elipse.centroX() + elipse.raioX() + 30.0);
			int foraY = (int) Math.round(elipse.centroY());
			Optional<AlvoTabuleiro> fora = noEdt(() -> painel.alvoEm(foraX, foraY));
			assertFalse(fora.filter(a -> a.tipo() == TipoAlvo.NAVIO && id.equals(a.id())).isPresent(),
					"fora do anel não pode acertar " + id + ": " + fora);
		}
	}

	private static int[] regiaoElipse(TabuleiroIsometricoPanel.ElipseRenderizada elipse, int margem) {
		return new int[] {
				(int) Math.floor(elipse.centroX() - elipse.raioX() - margem),
				(int) Math.floor(elipse.centroY() - elipse.raioY() - margem),
				(int) Math.ceil(elipse.centroX() + elipse.raioX() + margem),
				(int) Math.ceil(elipse.centroY() + elipse.raioY() + margem) };
	}

	@Test
	void mercadorReveladoUsaNacionalidadeEDesenhaSomenteUmAnelVermelho() {
		Map<Nacao, Color> cores = new java.util.EnumMap<>(Nacao.class);
		cores.put(Nacao.ESPANHA, new Color(0, 200, 0));
		cores.put(Nacao.INGLATERRA, new Color(0, 160, 220));
		cores.put(Nacao.FRANCA, new Color(220, 160, 0));
		cores.put(Nacao.HOLANDA, new Color(180, 0, 200));
		Color anelVermelho = new Color(0xC62828);
		for (Nacao nacao : List.of(Nacao.ESPANHA, Nacao.INGLATERRA, Nacao.FRANCA, Nacao.HOLANDA)) {
			List<Nacao> chamadas = new ArrayList<>();
			FornecedorArtes artes = fornecedorSolidos(cores, null, null, chamadas);
			TabuleiroIsometricoPanel painel = novoPainel(new long[] { 0L }, artes);
			edt(() -> painel.atualizarVisao(publicaComMarcadores(List.of(), List.of(),
					List.of(mercadorJson("Z05", true, true, false, nacao.name(), "M-1")), List.of()),
					"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
			Map<String, Ponto2D> pos = noEdt(() -> painel.posicoesRenderizadas(0L));
			assertTrue(pos.containsKey("MERCADOR:Z05"), "mercador revelado deve existir em " + nacao);
			var rets = noEdt(() -> painel.retangulosRenderizados(0L));
			assertTrue(rets.containsKey("MERCADOR:Z05"));
			assertFalse(rets.containsKey("CENA:Z05"));
			BufferedImage fit = render(painel, 800, 600);
			Ponto2D mundo = pos.get("MERCADOR:Z05");
			Ponto2D tela = noEdt(() -> painel.camera().mundoParaTela(mundo));
			int px = (int) Math.round(tela.x());
			int py = (int) Math.round(tela.y() - 12);
			Color pixel = new Color(fit.getRGB(px, py));
			Color esperada = cores.get(nacao);
			assertEquals(esperada.getRGB() & 0xFFFFFF, pixel.getRGB() & 0xFFFFFF,
					"mercador deve usar o sprite da nacionalidade " + nacao + ": " + pixel);
			assertTrue(chamadas.contains(nacao), "fornecedor deve ser consultado para " + nacao);
			var elipse = noEdt(() -> painel.elipseAnelRenderizada("MERCADOR:Z05", 0L));
			assertNotNull(elipse, "mercador tem anel elíptico");
			assertTrue(elipse.raioX() > elipse.raioY() && elipse.raioY() > 0);
			int[] regiao = regiaoElipse(elipse, 12);
			int pixelsVermelhos = contarPixelsAproximados(fit, anelVermelho, 12, regiao[0], regiao[1],
					regiao[2], regiao[3]);
			assertTrue(pixelsVermelhos > 20, "anel vermelho #C62828 deve estar visível: " + pixelsVermelhos);
			int interiorX = (int) Math.round(elipse.centroX() + elipse.raioX() * 0.82);
			Color interior = new Color(fit.getRGB(interiorX, (int) Math.round(elipse.centroY())));
			assertFalse(corAproximada(interior.getRGB(), anelVermelho, 12),
					"anel do mercador deve ser apenas contorno (sem preenchimento): " + interior);
			Color centroSprite = new Color(fit.getRGB(px, py));
			assertFalse(corAproximada(centroSprite.getRGB(), anelVermelho, 12));
		}
	}

	@Test
	void mercadorOcultoOuViradaParaBaixoNaoDesenha() {
		FornecedorArtes artes = fornecedorSolidos(Map.of(Nacao.ESPANHA, new Color(0, 200, 0)), null, null,
				new ArrayList<>());
		for (ObjetoApresentacao mercador : List.of(
				mercadorJson("Z05", true, false, false, "ESPANHA", "M-1"),
				mercadorJson("Z05", true, true, true, "ESPANHA", "M-1"),
				mercadorJson("Z05", false, true, false, "ESPANHA", "M-1"))) {
			TabuleiroIsometricoPanel painel = novoPainel(new long[] { 0L }, artes);
			edt(() -> painel.atualizarVisao(publicaComMarcadores(List.of(), List.of(),
					List.of(mercador), List.of()), "J1", Map.of("J1", "Ana"), Set.of(),
					ObjetoApresentacao.empty()));
			assertFalse(noEdt(() -> painel.posicoesRenderizadas(0L)).containsKey("MERCADOR:Z05"),
					"mercador oculto/virado/presente=false não pode ser desenhado");
			assertFalse(noEdt(() -> painel.retangulosRenderizados(0L)).containsKey("MERCADOR:Z05"));
			assertNull(noEdt(() -> painel.elipseAnelRenderizada("MERCADOR:Z05", 0L)));
			assertNotNull(render(painel, 800, 600));
		}
	}

	@Test
	void naufragioECaixasUsamSpritesSemAnelNemRotuloEFallback() {
		Color laranja = new Color(220, 90, 20);
		Color roxo = new Color(140, 60, 200);
		FornecedorArtes artes = fornecedorSolidos(Map.of(), laranja, roxo, null);
		TabuleiroIsometricoPanel painel = novoPainel(new long[] { 0L }, artes);
		edt(() -> painel.atualizarVisao(publicaComMarcadores(List.of(), List.of(), List.of(),
				List.of(desfechoJson("Z05", "NAUFRAGIO", "F-1", "ESPANHA"),
						desfechoJson("Z06", "CARGAS", "F-2", "FRANCA"))),
				"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		var pos = noEdt(() -> painel.posicoesRenderizadas(0L));
		assertTrue(pos.containsKey("CENA:Z05"));
		assertTrue(pos.containsKey("CENA:Z06"));
		BufferedImage fit = render(painel, 800, 600);
		for (String[] item : new String[][] { { "CENA:Z05", "0" }, { "CENA:Z06", "1" } }) {
			Ponto2D tela = noEdt(() -> painel.camera().mundoParaTela(pos.get(item[0])));
			Color esperada = "0".equals(item[1]) ? laranja : roxo;
			Color pixel = new Color(fit.getRGB((int) Math.round(tela.x()),
					(int) Math.round(tela.y() - 12)));
			assertEquals(esperada.getRGB() & 0xFFFFFF, pixel.getRGB() & 0xFFFFFF,
					"cena deve usar o sprite próprio " + item[0]);
			assertNull(noEdt(() -> painel.elipseAnelRenderizada(item[0], 0L)),
					"cena não tem anel");
		}
		int vermelhos = contarPixelsAproximados(fit, new Color(0xC62828), 8, 0, 0, 799, 599);
		assertEquals(0, vermelhos, "cenas sem mercador não podem pintar anel vermelho");

		// Falhas de arte caem no fallback Java2D sem anel.
		FornecedorArtes vazio = fornecedorSolidos(Map.of(), null, null, null);
		TabuleiroIsometricoPanel semArte = novoPainel(new long[] { 0L }, vazio);
		edt(() -> semArte.atualizarVisao(publicaComMarcadores(List.of(), List.of(),
				List.of(mercadorJson("Z05", true, true, false, "ESPANHA", "M-1")),
				List.of(desfechoJson("Z05", "NAUFRAGIO", "F-1", "ESPANHA"),
						desfechoJson("Z06", "CARGAS", "F-2", "FRANCA"))),
				"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		BufferedImage comMarcadores = render(semArte, 800, 600);
		TabuleiroIsometricoPanel base = novoPainel(new long[] { 0L }, vazio);
		edt(() -> base.atualizarVisao(publicaComMarcadores(List.of(), List.of(), List.of(), List.of()),
				"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		BufferedImage semMarcadores = render(base, 800, 600);
		assertTrue(contarDiferencas(comMarcadores, semMarcadores) > 100,
				"fallback Java2D dos marcadores deve desenhar pixels visíveis");
		assertTrue(noEdt(() -> semArte.retangulosRenderizados(0L)).keySet().containsAll(
				List.of("MERCADOR:Z05", "CENA:Z05", "CENA:Z06")));
	}

	@Test
	void marcadoresNaoSobrepoemEmNenhumaZonaNemDuranteAnimacao() {
		int indice = 0;
		for (ZonaIsometrica zona : LAYOUT.zonas()) {
			String zonaId = zona.id();
			String tipoCena = indice++ % 2 == 0 ? "NAUFRAGIO" : "CARGAS";
			TabuleiroIsometricoPanel painel = novoPainel(new long[] { 0L });
			List<ObjetoApresentacao> navios = List.of(
					navioJson("J1", zonaId, null, "ESCUNA"),
					navioJson("J2", zonaId, null, "CARAVELA"));
			List<ObjetoApresentacao> npcs = List.of(
					npcJson("NPC-1", zonaId, "NPC 1", "FRAGATA", "ESPANHA", "NAVAL"),
					npcJson("NPC-2", zonaId, "NPC 2", "ESCUNA", "FRANCA", "PIRATA"));
			edt(() -> painel.atualizarVisao(publicaComMarcadores(navios, npcs,
					List.of(mercadorJson(zonaId, true, true, false, "INGLATERRA", "M-" + zonaId)),
					List.of(desfechoJson(zonaId, tipoCena, "F-" + zonaId, "INGLATERRA"))),
					"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
			var pos = noEdt(() -> painel.posicoesRenderizadas(0L));
			assertTrue(pos.containsKey("MERCADOR:" + zonaId), "mercador em " + zonaId);
			assertTrue(pos.containsKey("CENA:" + zonaId), "cena em " + zonaId);
			assertEquals(LAYOUT.ancoraMercador(zonaId).orElseThrow(), pos.get("MERCADOR:" + zonaId),
					"mercador tem prioridade na âncora preferencial em " + zonaId);
			assertFalse(pos.get("MERCADOR:" + zonaId).equals(pos.get("CENA:" + zonaId)),
					"cena coexistente deve ser deslocada deterministicamente em " + zonaId);
			var rets = noEdt(() -> painel.retangulosRenderizados(0L));
			assertTrue(rets.containsKey("MERCADOR:" + zonaId));
			assertTrue(rets.containsKey("CENA:" + zonaId));
			assertSemSobreposicao(noEdt(() -> painel.portosEncostados(0L)), rets,
					"marcadores/entidades/portos em " + zonaId);
			for (String chave : List.of("MERCADOR:" + zonaId, "CENA:" + zonaId)) {
				var r = rets.get(chave);
				assertTrue(r.minX() >= -1e-6 && r.minY() >= -1e-6 && r.maxX() <= LAYOUT.mundoLargura() + 1e-6
						&& r.maxY() <= LAYOUT.mundoAltura() + 1e-6, chave + " dentro do mundo: " + r);
			}
		}

		// Animação de navios/NPCs até a zona com mercador+cena: sem sobreposição em nenhum quadro.
		long[] relogio = { 0L };
		TabuleiroIsometricoPanel animado = novoPainel(relogio);
		List<ObjetoApresentacao> mercadores = List.of(
				mercadorJson("Z05", true, true, false, "ESPANHA", "M-1"));
		List<ObjetoApresentacao> cenas = List.of(desfechoJson("Z05", "CARGAS", "F-1", "ESPANHA"));
		edt(() -> animado.atualizarVisao(publicaComMarcadores(
				List.of(navioJson("J1", "Z02", null, "ESCUNA"), navioJson("J2", "Z02", null, "CARAVELA")),
				List.of(), mercadores, cenas), "J1", Map.of("J1", "Ana", "J2", "Beto"),
				Set.of(), ObjetoApresentacao.empty()));
		var marcadoresAntes = noEdt(() -> animado.posicoesMarcadores());
		assertEquals(2, marcadoresAntes.size());
		edt(() -> animado.atualizarVisao(publicaComMarcadores(
				List.of(navioJson("J1", "Z05", null, "ESCUNA"), navioJson("J2", "Z05", null, "CARAVELA")),
				List.of(npcJson("NPC-1", "Z05", "NPC 1", "FRAGATA", "ESPANHA", "NAVAL")),
				mercadores, cenas), "J1", Map.of("J1", "Ana", "J2", "Beto"), Set.of(),
				ObjetoApresentacao.empty()));
		long duracao = TabuleiroIsometricoPanel.DURACAO_ANIMACAO_NANOS;
		for (long t : new long[] { 0L, duracao / 3, duracao / 2, duracao * 2 / 3,
				duracao - 1_000_000L, duracao }) {
			relogio[0] = t;
			noEdt(() -> {
				animado.atualizarAnimacoes();
				return null;
			});
			assertSemSobreposicao(noEdt(() -> animado.portosEncostados(t)),
					noEdt(() -> animado.retangulosRenderizados(t)), "animação com marcadores em t=" + t);
			assertEquals(marcadoresAntes, noEdt(() -> animado.posicoesMarcadores()),
					"marcadores estáticos durante animação");
		}
	}

	@Test
	void mercadorDesenhado40PorCentoMenorComAnelEColisaoProporcionaisCenasIntactas() {
		Color verdeMercador = new Color(0, 180, 0);
		Color laranjaNaufragio = new Color(220, 90, 20);
		Color roxoCaixas = new Color(140, 60, 200);
		Map<Nacao, Color> cores = new java.util.EnumMap<>(Nacao.class);
		cores.put(Nacao.ESPANHA, verdeMercador);
		FornecedorArtes artes = fornecedorSolidos(cores, laranjaNaufragio, roxoCaixas, null);
		TabuleiroIsometricoPanel painel = novoPainel(new long[] { 0L }, artes);
		edt(() -> painel.atualizarVisao(publicaComMarcadores(List.of(), List.of(),
				List.of(mercadorJson("Z05", true, true, false, "ESPANHA", "M-1")),
				List.of(desfechoJson("Z06", "NAUFRAGIO", "F-1", "ESPANHA"),
						desfechoJson("Z17", "CARGAS", "F-2", "FRANCA"))),
				"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		BufferedImage fit = render(painel, 800, 600);
		double zoom = noEdt(() -> painel.camera().zoom());
		int[] merc = limitesCor(fit, verdeMercador);
		int larguraMerc = merc[2] - merc[0] + 1;
		int alturaMerc = merc[3] - merc[1] + 1;
		assertEquals(72.0 * zoom, larguraMerc, 2.0, "barco mercante com 72 mundo (0.6 de 120)");
		assertEquals(72.0 * zoom, alturaMerc, 2.0, "barco mercante com 72 mundo de altura");
		int[] nauf = limitesCor(fit, laranjaNaufragio);
		assertEquals(120.0 * zoom, nauf[2] - nauf[0] + 1, 2.0, "naufrágio mantém 120 mundo");
		assertEquals(120.0 * zoom, nauf[3] - nauf[1] + 1, 2.0);
		int[] caixas = limitesCor(fit, roxoCaixas);
		assertEquals(120.0 * zoom, caixas[2] - caixas[0] + 1, 2.0, "caixas mantêm 120 mundo");
		assertEquals(120.0 * zoom, caixas[3] - caixas[1] + 1, 2.0);

		var elipse = noEdt(() -> painel.elipseAnelRenderizada("MERCADOR:Z05", 0L));
		assertNotNull(elipse);
		assertEquals(45.6 * zoom, elipse.raioX(), 1e-6, "anel do mercador 0.6*76");
		assertEquals(19.2 * zoom, elipse.raioY(), 1e-6, "anel do mercador 0.6*32");
		Ponto2D telaMerc = noEdt(() -> painel.camera().mundoParaTela(
				painel.posicoesMarcadores().get("MERCADOR:Z05")));
		assertEquals(6.0 * zoom, telaMerc.y() - elipse.centroY(), 1e-6,
				"deslocamento Y do anel escalado por 0.6");
		int[] regiao = regiaoElipse(elipse, 8);
		int pixelsVermelhos = contarPixelsAproximados(fit, new Color(0xC62828), 15, regiao[0],
				regiao[1], regiao[2], regiao[3]);
		assertTrue(pixelsVermelhos > 20, "anel vermelho do mercador menor visível: " + pixelsVermelhos);

		var retangulos = noEdt(() -> painel.retangulosRenderizados(0L));
		var rMerc = retangulos.get("MERCADOR:Z05");
		assertNotNull(rMerc);
		assertEquals(2.0 * 45.6, rMerc.maxX() - rMerc.minX(), 1e-9,
				"colisão do mercador acompanha o anel escalado (x)");
		assertEquals(66.0 + 13.2, rMerc.maxY() - rMerc.minY(), 1e-9,
				"colisão do mercador acompanha sprite/anel escalados (y)");
		for (String chave : List.of("CENA:Z06", "CENA:Z17")) {
			var r = retangulos.get(chave);
			assertNotNull(r, chave);
			assertEquals(120.0, r.maxX() - r.minX(), 1e-9, chave + " mantém largura 120");
			assertEquals(120.0, r.maxY() - r.minY(), 1e-9, chave + " mantém altura 120");
		}
	}

	@Test
	void interiorDoAnelDoMercadorEhTransparenteSemSombra() {
		BufferedImage transparente = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
		FornecedorArtes artes = new FornecedorArtes() {
			@Override
			public Optional<Image> imagem(String chave) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> embarcacao(TipoNavio tipo, int direcao, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> porto(String portoId, Nacao nacao) {
				return Optional.empty();
			}

			@Override
			public Optional<Image> mercador(Nacao nacionalidade) {
				return Optional.of(transparente);
			}
		};
		TabuleiroIsometricoPanel base = novoPainel(new long[] { 0L }, artes);
		edt(() -> base.atualizarVisao(publicaComMarcadores(List.of(), List.of(), List.of(), List.of()),
				"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		BufferedImage semMercador = render(base, 800, 600);

		TabuleiroIsometricoPanel comMercador = novoPainel(new long[] { 0L }, artes);
		edt(() -> comMercador.atualizarVisao(publicaComMarcadores(List.of(), List.of(),
				List.of(mercadorJson("Z05", true, true, false, "ESPANHA", "M-1")), List.of()),
				"J1", Map.of("J1", "Ana"), Set.of(), ObjetoApresentacao.empty()));
		BufferedImage render = render(comMercador, 800, 600);

		var elipse = noEdt(() -> comMercador.elipseAnelRenderizada("MERCADOR:Z05", 0L));
		assertNotNull(elipse);
		int[] regiao = regiaoElipse(elipse, 10);
		int pixelsVermelhos = contarPixelsAproximados(render, new Color(0xC62828), 15, regiao[0],
				regiao[1], regiao[2], regiao[3]);
		assertTrue(pixelsVermelhos > 20, "anel vermelho deve existir: " + pixelsVermelhos);

		int verificados = 0;
		for (int y = regiao[1]; y <= regiao[3]; y++) {
			for (int x = regiao[0]; x <= regiao[2]; x++) {
				if (x < 0 || y < 0 || x >= render.getWidth() || y >= render.getHeight()) {
					continue;
				}
				double dx = (x - elipse.centroX()) / elipse.raioX();
				double dy = (y - elipse.centroY()) / elipse.raioY();
				if (dx * dx + dy * dy < 0.55 * 0.55) {
					assertEquals(semMercador.getRGB(x, y), render.getRGB(x, y),
							"interior do anel do mercador deve ser transparente/mar sem sombra em " + x
									+ "," + y);
					verificados++;
				}
			}
		}
		assertTrue(verificados > 20, "deve haver pixels interiores ao anel verificados: "
				+ verificados);
	}
}
