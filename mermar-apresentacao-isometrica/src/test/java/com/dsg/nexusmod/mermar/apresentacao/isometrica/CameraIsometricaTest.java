package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CameraIsometricaTest {

	private static final double EPS = 1e-9;
	private static final double MUNDO_LARGURA = 2560.0;
	private static final double MUNDO_ALTURA = 1440.0;

	@Test
	void fitCentralizaEMantemZoomMinimoIgualAoFitEMaximoQuatroVezes() {
		CameraIsometrica camera = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		assertEquals(0.5, camera.fitZoom(), EPS);
		assertEquals(0.5, camera.zoom(), EPS);
		assertEquals(0.5, camera.zoomMin(), EPS);
		assertEquals(2.0, camera.zoomMax(), EPS);
		assertTrue(camera.emFit());
		assertEquals(1280.0, camera.centroMundoX(), EPS);
		assertEquals(720.0, camera.centroMundoY(), EPS);

		Ponto2D cantoSuperiorEsquerdo = camera.mundoParaTela(0.0, 0.0);
		assertEquals(0.0, cantoSuperiorEsquerdo.x(), EPS);
		assertEquals(0.0, cantoSuperiorEsquerdo.y(), EPS);
		Ponto2D cantoInferiorDireito = camera.mundoParaTela(MUNDO_LARGURA, MUNDO_ALTURA);
		assertEquals(1280.0, cantoInferiorDireito.x(), EPS);
		assertEquals(720.0, cantoInferiorDireito.y(), EPS);

		// No fit o pan é travado: ambos os eixos ficam centralizados.
		camera.pan(300.0, -250.0);
		assertEquals(1280.0, camera.centroMundoX(), EPS);
		assertEquals(720.0, camera.centroMundoY(), EPS);
		assertTrue(camera.emFit());
		assertFalse(camera.podeArrastar());
	}

	@Test
	void fitCoverCobreTodoOViewportEmQualquerProporcaoEPermitePanNoEixoExcedente() {
		CameraIsometrica camera = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1000, 1000);
		double fitEsperado = Math.max(1000.0 / MUNDO_LARGURA, 1000.0 / MUNDO_ALTURA);
		assertEquals(1000.0 / MUNDO_ALTURA, camera.fitZoom(), EPS);
		assertEquals(fitEsperado, camera.zoom(), EPS);
		assertEquals(fitEsperado, camera.zoomMin(), EPS);
		assertEquals(4.0 * fitEsperado, camera.zoomMax(), EPS);
		assertTrue(camera.emFit());

		Ponto2D superiorEsquerdo = camera.mundoParaTela(0.0, 0.0);
		Ponto2D inferiorDireito = camera.mundoParaTela(MUNDO_LARGURA, MUNDO_ALTURA);
		assertTrue(superiorEsquerdo.x() <= 0.0 && superiorEsquerdo.y() <= 0.0,
				"fit cover cobre topo/esquerda sem faixas vazias");
		assertTrue(inferiorDireito.x() >= 1000.0 && inferiorDireito.y() >= 1000.0,
				"fit cover cobre base/direita");
		assertEquals(0.0, superiorEsquerdo.y(), EPS, "altura justa no fit");
		assertEquals(1000.0, inferiorDireito.y(), EPS);
		assertEquals((1000.0 - MUNDO_LARGURA * fitEsperado) / 2.0, superiorEsquerdo.x(), EPS);

		// No fit o eixo X excedente é arrastável; Y (altura justa) fica travado.
		double visivelX = 1000.0 / fitEsperado;
		camera.pan(123.0, -456.0);
		assertEquals(1280.0 - 123.0 / fitEsperado, camera.centroMundoX(), 1e-6);
		assertEquals(720.0, camera.centroMundoY(), EPS);
		assertFalse(camera.emFit());
		camera.pan(1_000_000.0, 0.0);
		assertEquals(visivelX / 2.0, camera.centroMundoX(), 1e-6);
		assertEquals(0.0, camera.mundoParaTela(0.0, 720.0).x(), 1e-6, "alcança a borda esquerda");
		camera.pan(-1_000_000.0, 0.0);
		assertEquals(MUNDO_LARGURA - visivelX / 2.0, camera.centroMundoX(), 1e-6);
		assertEquals(1000.0, camera.mundoParaTela(MUNDO_LARGURA, 720.0).x(), 1e-6,
				"alcança a borda direita");
	}

	@Test
	void fitCoverNosViewports1084x949E1400x700CobreAreaUtilEAlcancaCantos() {
		CameraIsometrica a = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1084, 949);
		double fitA = Math.max(1084.0 / MUNDO_LARGURA, 949.0 / MUNDO_ALTURA);
		assertEquals(fitA, a.fitZoom(), EPS);
		assertEquals(fitA, a.zoomMin(), EPS);
		assertEquals(4.0 * fitA, a.zoomMax(), EPS);
		assertEquals(fitA, a.zoom(), EPS);
		assertTrue(cobreViewport(a, 1084, 949));
		a.pan(1_000_000.0, 0.0);
		assertEquals(0.0, a.mundoParaTela(0.0, 720.0).x(), 1e-6);
		a.pan(-1_000_000.0, 0.0);
		assertEquals(1084.0, a.mundoParaTela(MUNDO_LARGURA, 720.0).x(), 1e-6);
		a.pan(0.0, 1_000_000.0);
		assertEquals(0.0, a.mundoParaTela(1280.0, 0.0).y(), 1e-6, "Y justo permanece coberto");

		CameraIsometrica b = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1400, 700);
		double fitB = Math.max(1400.0 / MUNDO_LARGURA, 700.0 / MUNDO_ALTURA);
		assertEquals(fitB, b.fitZoom(), EPS);
		assertEquals(fitB, b.zoomMin(), EPS);
		assertEquals(4.0 * fitB, b.zoomMax(), EPS);
		assertEquals(fitB, b.zoom(), EPS);
		assertTrue(cobreViewport(b, 1400, 700));
		b.pan(0.0, 1_000_000.0);
		assertEquals(0.0, b.mundoParaTela(1280.0, 0.0).y(), 1e-6, "alcança o topo");
		b.pan(0.0, -1_000_000.0);
		assertEquals(700.0, b.mundoParaTela(1280.0, MUNDO_ALTURA).y(), 1e-6, "alcança a base");
		b.pan(1_000_000.0, 0.0);
		assertEquals(0.0, b.mundoParaTela(0.0, 720.0).x(), 1e-6);
		b.pan(-1_000_000.0, 0.0);
		assertEquals(1400.0, b.mundoParaTela(MUNDO_LARGURA, 720.0).x(), 1e-6);
		b.reset();
		assertTrue(b.emFit());
		assertEquals(fitB, b.zoom(), EPS);
		assertEquals(1280.0, b.centroMundoX(), EPS);
		assertEquals(720.0, b.centroMundoY(), EPS);
	}

	private static boolean cobreViewport(CameraIsometrica camera, int largura, int altura) {
		Ponto2D superiorEsquerdo = camera.mundoParaTela(0.0, 0.0);
		Ponto2D inferiorDireito = camera.mundoParaTela(MUNDO_LARGURA, MUNDO_ALTURA);
		return superiorEsquerdo.x() <= 1e-9 && superiorEsquerdo.y() <= 1e-9
				&& inferiorDireito.x() >= largura - 1e-9 && inferiorDireito.y() >= altura - 1e-9;
	}

	@Test
	void zoomRespeitaMinimoMaximoEVoltaAoFitCentralizadoQuandoAfastaAteOFit() {
		CameraIsometrica camera = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		camera.zoomNoCentro(1000.0);
		assertEquals(2.0, camera.zoom(), EPS);
		assertFalse(camera.emFit());
		assertEquals(1280.0, camera.centroMundoX(), EPS);
		assertEquals(720.0, camera.centroMundoY(), EPS);

		camera.zoomNoCentro(0.000001);
		assertEquals(0.5, camera.zoom(), EPS);
		assertTrue(camera.emFit());
		assertEquals(1280.0, camera.centroMundoX(), EPS);
		assertEquals(720.0, camera.centroMundoY(), EPS);

		// Fatores inválidos não alteram o estado.
		camera.zoomNoCentro(0.0);
		camera.zoomNoCentro(-2.0);
		camera.zoomEm(100.0, 100.0, Double.NaN);
		assertEquals(0.5, camera.zoom(), EPS);
		assertTrue(camera.emFit());
	}

	@Test
	void zoomAncoradoNoCursorMantemOPontoDeMundoSobOCursor() {
		CameraIsometrica camera = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		camera.zoomNoCentro(2.0);
		assertEquals(1.0, camera.zoom(), EPS);
		assertFalse(camera.emFit());

		double cursorX = 900.0;
		double cursorY = 500.0;
		Ponto2D antes = camera.telaParaMundo(cursorX, cursorY);
		camera.zoomNoCursor(cursorX, cursorY, 1.5);
		assertEquals(1.5, camera.zoom(), EPS);
		Ponto2D depois = camera.telaParaMundo(cursorX, cursorY);
		assertEquals(antes.x(), depois.x(), 1e-6);
		assertEquals(antes.y(), depois.y(), 1e-6);
		assertEquals(cursorX, camera.mundoParaTela(antes).x(), 1e-6);
		assertEquals(cursorY, camera.mundoParaTela(antes).y(), 1e-6);

		double cursor2X = 400.0;
		double cursor2Y = 250.0;
		Ponto2D antes2 = camera.telaParaMundo(cursor2X, cursor2Y);
		camera.zoomEm(cursor2X, cursor2Y, 0.8);
		assertEquals(1.2, camera.zoom(), EPS);
		Ponto2D depois2 = camera.telaParaMundo(cursor2X, cursor2Y);
		assertEquals(antes2.x(), depois2.x(), 1e-6);
		assertEquals(antes2.y(), depois2.y(), 1e-6);
	}

	@Test
	void panDeslocaOConteudoERespeitaOsLimitesPorEixo() {
		CameraIsometrica camera = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		camera.zoomNoCentro(2.0);
		assertEquals(1.0, camera.zoom(), EPS);

		camera.pan(100.0, 50.0);
		assertEquals(1180.0, camera.centroMundoX(), EPS);
		assertEquals(670.0, camera.centroMundoY(), EPS);
		assertFalse(camera.emFit());

		// Arrasta muito para a esquerda/cima: centro vai ao máximo permitido.
		camera.pan(-1_000_000.0, -1_000_000.0);
		assertEquals(MUNDO_LARGURA - 1280.0 / 2.0, camera.centroMundoX(), EPS);
		assertEquals(MUNDO_ALTURA - 720.0 / 2.0, camera.centroMundoY(), EPS);

		// Arrasta muito para a direita/baixo: centro vai ao mínimo permitido.
		camera.pan(1_000_000.0, 1_000_000.0);
		assertEquals(1280.0 / 2.0, camera.centroMundoX(), EPS);
		assertEquals(720.0 / 2.0, camera.centroMundoY(), EPS);
		assertTrue(camera.podeArrastar());
	}

	@Test
	void fitCoverMantemEixoJustoTravadoEPermitePanNoEixoExcedente() {
		// Viewport 2000x400: fit cover = max(2000/2560, 400/1440) = 2000/2560 = 0.78125.
		// Largura justa (eixo X travado no centro); altura excedente (eixo Y arrastável).
		CameraIsometrica larga = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 2000, 400);
		double fit = 2000.0 / MUNDO_LARGURA;
		assertEquals(fit, larga.fitZoom(), EPS);
		assertEquals(fit, larga.zoom(), EPS);
		assertEquals(fit, larga.zoomMin(), EPS);
		assertEquals(4.0 * fit, larga.zoomMax(), EPS);
		assertTrue(larga.emFit());
		assertTrue(larga.podeArrastar(), "o eixo Y excedente é arrastável");
		assertEquals(0.0, larga.mundoParaTela(0.0, 0.0).x(), 1e-9);
		assertEquals(2000.0, larga.mundoParaTela(MUNDO_LARGURA, 0.0).x(), 1e-9);
		assertTrue(larga.mundoParaTela(0.0, 0.0).y() <= 0.0);
		assertTrue(larga.mundoParaTela(MUNDO_LARGURA, MUNDO_ALTURA).y() >= 400.0);

		larga.pan(100.0, 100.0);
		assertEquals(1280.0, larga.centroMundoX(), EPS, "eixo X justo permanece centralizado");
		double visivelY = 400.0 / fit;
		assertEquals(512.0, visivelY, 1e-9);
		assertEquals(720.0 - 100.0 / fit, larga.centroMundoY(), 1e-6);
		larga.pan(0.0, -1_000_000.0);
		assertEquals(MUNDO_ALTURA - visivelY / 2.0, larga.centroMundoY(), 1e-6);
		assertEquals(400.0, larga.mundoParaTela(1280.0, MUNDO_ALTURA).y(), 1e-6);
		larga.pan(0.0, 1_000_000.0);
		assertEquals(visivelY / 2.0, larga.centroMundoY(), 1e-6);
		assertEquals(0.0, larga.mundoParaTela(1280.0, 0.0).y(), 1e-6);

		// Ampliando, o eixo X deixa de ser justo e também pode ser arrastado.
		CameraIsometrica zoomada = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 2000, 400);
		zoomada.zoomNoCentro(2.0);
		assertEquals(fit * 2.0, zoomada.zoom(), EPS);
		zoomada.pan(100.0, 0.0);
		assertEquals(1280.0 - 100.0 / (fit * 2.0), zoomada.centroMundoX(), 1e-6);
	}

	@Test
	void modoContainDoEditorMostraMundoInteiroEm1280x720E1084x949() {
		for (int[] vp : new int[][] { { 1280, 720 }, { 1084, 949 } }) {
			int largura = vp[0];
			int altura = vp[1];
			CameraIsometrica cover = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, largura, altura);
			CameraIsometrica contain = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, true);
			assertTrue(contain.conterMapaNoFit());
			assertFalse(cover.conterMapaNoFit());
			contain.redimensionar(largura, altura);
			double coverFit = Math.max(largura / MUNDO_LARGURA, altura / MUNDO_ALTURA);
			double containFit = Math.min(largura / MUNDO_LARGURA, altura / MUNDO_ALTURA);
			assertEquals(coverFit, cover.fitZoom(), EPS);
			assertEquals(containFit, contain.fitZoom(), EPS);
			assertEquals(containFit, contain.zoom(), EPS);
			assertEquals(containFit, contain.zoomMin(), EPS);
			assertEquals(4.0 * containFit, contain.zoomMax(), EPS);
			assertTrue(contain.emFit());
			assertFalse(contain.podeArrastar(), "no fit contain os dois eixos ficam travados");
			Ponto2D tl = contain.mundoParaTela(0.0, 0.0);
			Ponto2D br = contain.mundoParaTela(MUNDO_LARGURA, MUNDO_ALTURA);
			assertTrue(tl.x() >= -1e-9 && tl.y() >= -1e-9, "mundo inteiro cabe no viewport: " + tl);
			assertTrue(br.x() <= largura + 1e-9 && br.y() <= altura + 1e-9,
					"mundo inteiro cabe no viewport: " + br);
			assertEquals(tl.x(), largura - br.x(), 1e-9, "sobra horizontal centralizada");
			assertEquals(tl.y(), altura - br.y(), 1e-9, "sobra vertical centralizada");
			contain.pan(300.0, -250.0);
			assertEquals(MUNDO_LARGURA / 2.0, contain.centroMundoX(), EPS);
			assertEquals(MUNDO_ALTURA / 2.0, contain.centroMundoY(), EPS);
			assertTrue(contain.emFit());
			if (largura == 1084) {
				assertTrue(cover.mundoParaTela(0.0, 720.0).x() < 0.0,
						"cover corta as laterais em viewport 4:3");
				assertTrue(contain.mundoParaTela(0.0, 0.0).y() > 0.0,
						"contain mantém o mundo inteiro visível com sobra vertical");
			}
			contain.zoomNoCentro(2.0);
			assertEquals(2.0 * containFit, contain.zoom(), EPS);
			assertFalse(contain.emFit());
			assertTrue(contain.podeArrastar(), "com zoom, pan normal é liberado");
			double centroX = contain.centroMundoX();
			contain.pan(50.0, 20.0);
			assertTrue(Math.abs(contain.centroMundoX() - centroX) > 1e-9);
			contain.reset();
			assertTrue(contain.emFit());
			assertEquals(contain.fitZoom(), contain.zoom(), EPS);
			assertEquals(MUNDO_LARGURA / 2.0, contain.centroMundoX(), EPS);
			assertEquals(MUNDO_ALTURA / 2.0, contain.centroMundoY(), EPS);
			contain.redimensionar(largura * 2, altura * 2);
			assertTrue(contain.emFit(), "resize mantém fit contain");
			double novoFit = Math.min(2.0 * largura / MUNDO_LARGURA,
					2.0 * altura / MUNDO_ALTURA);
			assertEquals(novoFit, contain.fitZoom(), EPS);
			assertEquals(novoFit, contain.zoom(), EPS);
		}
	}

	@Test
	void containMeExcedenteTravaEixosQueCabemELiberaPanAoDarZoom() {
		CameraIsometrica contain = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, true);
		contain.redimensionar(2000, 400);
		double fit = Math.min(2000.0 / MUNDO_LARGURA, 400.0 / MUNDO_ALTURA);
		assertEquals(fit, contain.fitZoom(), EPS);
		assertTrue(contain.emFit());
		assertFalse(contain.podeArrastar());
		Ponto2D tl = contain.mundoParaTela(0.0, 0.0);
		Ponto2D br = contain.mundoParaTela(MUNDO_LARGURA, MUNDO_ALTURA);
		assertEquals((2000.0 - MUNDO_LARGURA * fit) / 2.0, tl.x(), 1e-6, "sobra X centralizada");
		assertEquals(2000.0 - tl.x(), br.x(), 1e-6, "sobra X simétrica");
		assertEquals(0.0, tl.y(), 1e-6, "altura justa no fit contain");
		assertEquals(400.0, br.y(), 1e-6);
		contain.pan(100.0, 100.0);
		assertEquals(1280.0, contain.centroMundoX(), EPS);
		assertEquals(720.0, contain.centroMundoY(), EPS);
		// Zoom 2x: largura ainda excede o mundo (X travado), altura fica menor (Y pan).
		contain.zoomNoCentro(2.0);
		assertEquals(2.0 * fit, contain.zoom(), EPS);
		contain.pan(80.0, 100.0);
		assertEquals(1280.0, contain.centroMundoX(), EPS, "X ainda cabe inteiro no viewport");
		assertTrue(contain.centroMundoY() < 720.0, "Y excedente pode ser arrastado");
		// Zoom 4x: ambos os eixos ficam menores que o mundo; pan normal nos dois.
		contain.zoomNoCentro(2.0);
		assertEquals(4.0 * fit, contain.zoom(), EPS);
		contain.pan(0.0, -1_000_000.0);
		assertEquals(400.0, contain.mundoParaTela(1280.0, MUNDO_ALTURA).y(), 1e-6);
		contain.pan(0.0, 1_000_000.0);
		assertEquals(0.0, contain.mundoParaTela(1280.0, 0.0).y(), 1e-6);
		contain.pan(1_000_000.0, 0.0);
		assertEquals(0.0, contain.mundoParaTela(0.0, 720.0).x(), 1e-6);
		contain.pan(-1_000_000.0, 0.0);
		assertEquals(2000.0, contain.mundoParaTela(MUNDO_LARGURA, 720.0).x(), 1e-6);
	}

	@Test
	void resetVoltaAoFitCentralizado() {
		CameraIsometrica camera = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		camera.zoomNoCentro(2.5);
		camera.pan(-80.0, 40.0);
		assertFalse(camera.emFit());
		camera.reset();
		assertTrue(camera.emFit());
		assertEquals(camera.fitZoom(), camera.zoom(), EPS);
		assertEquals(0.5, camera.zoom(), EPS);
		assertEquals(1280.0, camera.centroMundoX(), EPS);
		assertEquals(720.0, camera.centroMundoY(), EPS);
	}

	@Test
	void redimensionarRecalculaFitMantemFitOuLimitaZoomECentro() {
		CameraIsometrica camera = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		assertTrue(camera.emFit());
		camera.redimensionar(2560, 1440);
		assertTrue(camera.emFit(), "quem estava em fit permanece em fit");
		assertEquals(1.0, camera.fitZoom(), EPS);
		assertEquals(1.0, camera.zoom(), EPS);
		assertEquals(4.0, camera.zoomMax(), EPS);
		assertEquals(1280.0, camera.centroMundoX(), EPS);
		assertEquals(720.0, camera.centroMundoY(), EPS);

		// Fora do fit: o zoom é limitado à nova faixa e o centro é re-limitado.
		CameraIsometrica foraDoFit = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		foraDoFit.zoomNoCentro(2.0);
		assertEquals(0.5, foraDoFit.fitZoom(), EPS);
		assertEquals(1.0, foraDoFit.zoom(), EPS);
		foraDoFit.zoomNoCentro(2.0);
		assertEquals(2.0, foraDoFit.zoom(), EPS);
		foraDoFit.redimensionar(640, 360);
		assertEquals(0.25, foraDoFit.fitZoom(), EPS);
		assertEquals(1.0, foraDoFit.zoomMax(), EPS);
		assertEquals(1.0, foraDoFit.zoom(), EPS, "zoom limitado ao novo máximo");
		assertFalse(foraDoFit.emFit());
		// A 1.0 no viewport 640x360: mundo visível 640x360; centro dentro dos limites.
		assertTrue(foraDoFit.centroMundoX() >= 320.0 - EPS && foraDoFit.centroMundoX() <= 2240.0 + EPS);
		assertTrue(foraDoFit.centroMundoY() >= 180.0 - EPS && foraDoFit.centroMundoY() <= 1260.0 + EPS);

		// Fora do fit com zoom menor que o novo fit: limitado ao fit e vira fit centralizado.
		CameraIsometrica pequeno = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		pequeno.zoomNoCentro(1.2);
		assertEquals(0.6, pequeno.zoom(), EPS);
		assertFalse(pequeno.emFit());
		pequeno.redimensionar(2560, 1440);
		assertEquals(1.0, pequeno.fitZoom(), EPS);
		assertEquals(1.0, pequeno.zoom(), EPS);
		assertTrue(pequeno.emFit());
		assertEquals(1280.0, pequeno.centroMundoX(), EPS);
		assertEquals(720.0, pequeno.centroMundoY(), EPS);
	}

	@Test
	void mundoParaTelaETelaParaMundoSaoInversosEmVariosEstados() {
		CameraIsometrica camera = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1280, 720);
		Ponto2D[] pontos = { new Ponto2D(0, 0), new Ponto2D(100, 200), new Ponto2D(1280, 720),
				new Ponto2D(2500, 1400), new Ponto2D(576, 864) };
		for (Ponto2D ponto : pontos) {
			Ponto2D tela = camera.mundoParaTela(ponto);
			Ponto2D volta = camera.telaParaMundo(tela);
			assertEquals(ponto.x(), volta.x(), 1e-6);
			assertEquals(ponto.y(), volta.y(), 1e-6);
		}
		camera.zoomNoCentro(2.5);
		camera.pan(-120.0, 80.0);
		for (Ponto2D ponto : pontos) {
			Ponto2D tela = camera.mundoParaTela(ponto);
			Ponto2D volta = camera.telaParaMundo(tela);
			assertEquals(ponto.x(), volta.x(), 1e-6);
			assertEquals(ponto.y(), volta.y(), 1e-6);
		}
		// Também funciona com viewport não proporcional e zoom máximo.
		CameraIsometrica outra = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 1000, 1000);
		outra.zoomNoCentro(100.0);
		outra.pan(37.0, -21.0);
		for (Ponto2D ponto : pontos) {
			Ponto2D volta = outra.telaParaMundo(outra.mundoParaTela(ponto));
			assertEquals(ponto.x(), volta.x(), 1e-5);
			assertEquals(ponto.y(), volta.y(), 1e-5);
		}
	}

	@Test
	void viewportZeroNegativoOuPequenoNaoLancaExcecao() {
		CameraIsometrica zero = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 0, 0);
		assertEquals(0.0, zero.fitZoom(), EPS);
		assertEquals(0.0, zero.zoom(), EPS);
		assertEquals(0.0, zero.zoomMin(), EPS);
		assertEquals(0.0, zero.zoomMax(), EPS);
		assertEquals(1280.0, zero.centroMundoX(), EPS);
		assertEquals(720.0, zero.centroMundoY(), EPS);
		assertTrue(zero.emFit());
		assertFalse(zero.podeArrastar());

		zero.pan(50.0, 20.0);
		zero.zoomEm(0.0, 0.0, 2.0);
		zero.zoomNoCentro(3.0);
		zero.reset();
		Ponto2D tela = zero.mundoParaTela(123.0, 456.0);
		assertTrue(Double.isFinite(tela.x()) && Double.isFinite(tela.y()));
		Ponto2D mundo = zero.telaParaMundo(10.0, 20.0);
		assertEquals(1280.0, mundo.x(), EPS);
		assertEquals(720.0, mundo.y(), EPS);

		zero.redimensionar(-50, -30);
		assertEquals(0, zero.viewportLargura());
		assertEquals(0, zero.viewportAltura());
		assertEquals(0.0, zero.zoom(), EPS);

		zero.definirViewport(1, 1);
		assertEquals(1, zero.viewportLargura());
		assertEquals(1, zero.viewportAltura());
		assertTrue(zero.fitZoom() > 0);
		assertEquals(zero.fitZoom(), zero.zoom(), EPS);
		assertTrue(zero.emFit());
		assertEquals(0.5, zero.mundoParaTela(1280.0, 720.0).x(), EPS);

		CameraIsometrica pequena = new CameraIsometrica(MUNDO_LARGURA, MUNDO_ALTURA, 10, 10);
		assertTrue(pequena.zoom() > 0);
		pequena.zoomNoCentro(2.0);
		pequena.pan(3.0, 4.0);
		Ponto2D volta = pequena.telaParaMundo(pequena.mundoParaTela(1000.0, 800.0));
		assertEquals(1000.0, volta.x(), 1e-4);
		assertEquals(800.0, volta.y(), 1e-4);
	}

	@Test
	void construtorRejeitaDimensoesDeMundoInvalidas() {
		assertThrows(IllegalArgumentException.class, () -> new CameraIsometrica(0, 1440));
		assertThrows(IllegalArgumentException.class, () -> new CameraIsometrica(2560, -1));
		assertThrows(IllegalArgumentException.class, () -> new CameraIsometrica(Double.NaN, 1440));
	}
}
