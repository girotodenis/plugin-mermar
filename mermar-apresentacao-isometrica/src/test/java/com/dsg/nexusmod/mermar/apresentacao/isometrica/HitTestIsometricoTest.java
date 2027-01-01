package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class HitTestIsometricoTest {

	private static final LayoutIsometrico LAYOUT = LayoutIsometrico.carregar();

	private static CameraIsometrica cameraFit() {
		return new CameraIsometrica(LAYOUT.mundoLargura(), LAYOUT.mundoAltura(), 1280, 720);
	}

	private static boolean acertouEntidade(HitTestIsometrico hit, CameraIsometrica camera,
			List<EntidadeRenderizada> entidades, double telaX, double telaY, String idEsperado) {
		return hit.testar(camera, entidades, telaX, telaY)
				.filter(alvo -> alvo.tipo().ehEntidade() && idEsperado.equals(alvo.id()))
				.isPresent();
	}

	private static double distanciaPontoRetangulo(Ponto2D ponto,
			TabuleiroIsometricoPanel.RetanguloRenderizado r) {
		double dx = Math.max(0.0, Math.max(r.minX() - ponto.x(), ponto.x() - r.maxX()));
		double dy = Math.max(0.0, Math.max(r.minY() - ponto.y(), ponto.y() - r.maxY()));
		return Math.hypot(dx, dy);
	}

	/** Ponto interior à zona, longe dos portos/slots (as âncoras editáveis podem ficar sobre o porto). */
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
		List<TabuleiroIsometricoPanel.RetanguloRenderizado> portos = new ArrayList<>();
		for (PortoIsometrico porto : LAYOUT.portos()) {
			portos.add(TabuleiroIsometricoPanel.retanguloPorto(porto.ancora()));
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
				for (Ponto2D slot : zona.ancorasNavio()) {
					score = Math.min(score, ponto.distancia(slot) - 20.0);
				}
				for (Ponto2D slot : zona.ancorasNpc()) {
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

	@Test
	void prioridadeNavioOuNpcSobrePortoEZona() {
		HitTestIsometrico hit = new HitTestIsometrico(LAYOUT);
		CameraIsometrica camera = cameraFit();
		PortoIsometrico porto = LAYOUT.porto("P02").orElseThrow();

		// Ponto dentro da zona Z05 (longe do porto P05 e dos portos vizinhos).
		Ponto2D pontoZona = pontoLivreDaZona("Z05");
		assertEquals("Z05", LAYOUT.zonaEm(pontoZona).orElseThrow().id());
		Ponto2D telaZona = camera.mundoParaTela(pontoZona);
		AlvoTabuleiro alvoZona = hit.testar(camera, telaZona).orElseThrow();
		assertEquals(TipoAlvo.ZONA, alvoZona.tipo());
		assertEquals("Z05", alvoZona.id());
		assertEquals("Z05", alvoZona.zonaId());
		Ponto2D telaAncoraZ05 = camera.mundoParaTela(LAYOUT.zona("Z05").orElseThrow().ancora());
		assertEquals(telaAncoraZ05.x(), alvoZona.ancoraTela().x(), 1e-9);
		assertEquals(telaAncoraZ05.y(), alvoZona.ancoraTela().y(), 1e-9);

		// Porto P02: sem entidade retorna PORTO.
		Ponto2D telaPorto = camera.mundoParaTela(porto.ancora());
		AlvoTabuleiro alvoPorto = hit.testar(camera, telaPorto).orElseThrow();
		assertEquals(TipoAlvo.PORTO, alvoPorto.tipo());
		assertEquals("P02", alvoPorto.id());
		assertEquals("Z02", alvoPorto.zonaId());
		assertEquals(telaPorto.x(), alvoPorto.ancoraTela().x(), 1e-9);
		assertEquals(telaPorto.y(), alvoPorto.ancoraTela().y(), 1e-9);

		// NAVIO no mesmo ponto do porto tem prioridade sobre PORTO.
		EntidadeRenderizada navio = new EntidadeRenderizada("J1", TipoAlvo.NAVIO, "", porto.ancora(), 36.0);
		AlvoTabuleiro alvoNavio = hit.testar(camera, List.of(navio), telaPorto.x(), telaPorto.y())
				.orElseThrow();
		assertEquals(TipoAlvo.NAVIO, alvoNavio.tipo());
		assertEquals("J1", alvoNavio.id());
		assertEquals("Z02", alvoNavio.zonaId(), "zona derivada do layout quando a entidade não informa");
		assertEquals(telaPorto.x(), alvoNavio.ancoraTela().x(), 1e-9);

		// NPC no mesmo ponto também vence PORTO.
		EntidadeRenderizada npc = new EntidadeRenderizada("NPC-1", TipoAlvo.NPC, "Z02", porto.ancora(), 32.0);
		AlvoTabuleiro alvoNpc = hit.testar(camera, List.of(npc), telaPorto).orElseThrow();
		assertEquals(TipoAlvo.NPC, alvoNpc.tipo());
		assertEquals("NPC-1", alvoNpc.id());

		// Entidade dentro do raio do porto vence mesmo clicando fora do sprite
		// (o raio do porto é maior, mas a prioridade da entidade prevalece).
		EntidadeRenderizada navioProximo = new EntidadeRenderizada("J2", TipoAlvo.NAVIO, "Z02",
				porto.ancora().somar(20.0, 0.0), 30.0);
		AlvoTabuleiro alvoProximo = hit.testar(camera, List.of(navioProximo), telaPorto).orElseThrow();
		assertEquals("J2", alvoProximo.id());
		assertEquals(TipoAlvo.NAVIO, alvoProximo.tipo());
	}

	@Test
	void empateNaMesmaPrioridadeUsaMaisProximoDepoisIdEstavel() {
		HitTestIsometrico hit = new HitTestIsometrico(LAYOUT);
		CameraIsometrica camera = cameraFit();
		camera.zoomNoCentro(2.0); // zoom 1.0
		Ponto2D clique = new Ponto2D(1200.0, 700.0);
		Ponto2D telaClique = camera.mundoParaTela(clique);

		// Mais próximo da âncora renderizada vence.
		EntidadeRenderizada longe = new EntidadeRenderizada("A-LONGE", TipoAlvo.NAVIO, "", clique.somar(10, 0), 30.0);
		EntidadeRenderizada perto = new EntidadeRenderizada("B-PERTO", TipoAlvo.NAVIO, "", clique.somar(4, 0), 30.0);
		AlvoTabuleiro alvo = hit.testar(camera, List.of(longe, perto), telaClique).orElseThrow();
		assertEquals("B-PERTO", alvo.id());
		assertEquals(TipoAlvo.NAVIO, alvo.tipo());

		// Mesma distância: menor id estável (ordem lexicográfica) vence,
		// independentemente da ordem na coleção.
		EntidadeRenderizada esquerda = new EntidadeRenderizada("J2", TipoAlvo.NAVIO, "", clique.somar(-6, 0), 30.0);
		EntidadeRenderizada direita = new EntidadeRenderizada("J1", TipoAlvo.NAVIO, "", clique.somar(6, 0), 30.0);
		assertEquals("J1", hit.testar(camera, List.of(esquerda, direita), telaClique).orElseThrow().id());
		assertEquals("J1", hit.testar(camera, List.of(direita, esquerda), telaClique).orElseThrow().id());

		// NAVIO e NPC compartilham a mesma prioridade: empate exato resolve por id.
		EntidadeRenderizada navio = new EntidadeRenderizada("Z-JOGADOR", TipoAlvo.NAVIO, "", clique.somar(5, 0), 30.0);
		EntidadeRenderizada npc = new EntidadeRenderizada("A-NPC", TipoAlvo.NPC, "", clique.somar(5, 0), 30.0);
		AlvoTabuleiro empatado = hit.testar(camera, List.of(navio, npc), telaClique).orElseThrow();
		assertEquals("A-NPC", empatado.id());
		assertEquals(TipoAlvo.NPC, empatado.tipo());

		// Mais próximo vence mesmo sendo NPC diante de navio mais distante.
		AlvoTabuleiro porProximidade = hit.testar(camera, List.of(navio, new EntidadeRenderizada("NPC-PERTO",
				TipoAlvo.NPC, "", clique.somar(-2, 0), 30.0)), telaClique).orElseThrow();
		assertEquals("NPC-PERTO", porProximidade.id());
	}

	@Test
	void raioMinimoEmTelaDe14PixelsPrevaleceSobreRaioMundoPequeno() {
		HitTestIsometrico hit = new HitTestIsometrico(LAYOUT);
		assertEquals(14.0, HitTestIsometrico.RAIO_MINIMO_TELA, 1e-9);
		Ponto2D centro = new Ponto2D(1200.0, 700.0);
		EntidadeRenderizada semRaio = new EntidadeRenderizada("J1", TipoAlvo.NAVIO, "", centro, 0.0);

		// Fit: zoom 0.5 -> raio mínimo em mundo = 14/0.5 = 28 (14 px de tela).
		CameraIsometrica fit = cameraFit();
		assertEquals(0.5, fit.zoom(), 1e-9);
		Ponto2D telaFit = fit.mundoParaTela(centro);
		assertTrue(acertouEntidade(hit, fit, List.of(semRaio), telaFit.x() + 13.5, telaFit.y(), "J1"));
		assertFalse(acertouEntidade(hit, fit, List.of(semRaio), telaFit.x() + 14.5, telaFit.y(), "J1"));
		assertTrue(acertouEntidade(hit, fit, List.of(semRaio), telaFit.x(), telaFit.y() - 13.0, "J1"));

		// Zoom 1.0 -> raio mínimo em mundo = 14 (14 px de tela).
		CameraIsometrica ampliada = cameraFit();
		ampliada.zoomNoCentro(2.0);
		assertEquals(1.0, ampliada.zoom(), 1e-9);
		Ponto2D telaAmpliada = ampliada.mundoParaTela(centro);
		assertTrue(acertouEntidade(hit, ampliada, List.of(semRaio), telaAmpliada.x() + 13.5,
				telaAmpliada.y(), "J1"));
		assertFalse(acertouEntidade(hit, ampliada, List.of(semRaio), telaAmpliada.x() + 14.5,
				telaAmpliada.y(), "J1"));

		// Raio de mundo maior que o mínimo prevalece: 40 mundo a zoom 0.5 = 20 px.
		EntidadeRenderizada grande = new EntidadeRenderizada("J2", TipoAlvo.NAVIO, "", centro, 40.0);
		Ponto2D telaGrande = fit.mundoParaTela(centro);
		assertTrue(acertouEntidade(hit, fit, List.of(grande), telaGrande.x() + 19.0, telaGrande.y(), "J2"));
		assertFalse(acertouEntidade(hit, fit, List.of(grande), telaGrande.x() + 21.0, telaGrande.y(), "J2"));
	}

	@Test
	void anelElipticoDaEntidadeTambemRecebeClique() {
		HitTestIsometrico hit = new HitTestIsometrico(LAYOUT);
		CameraIsometrica camera = cameraFit();
		camera.zoomNoCentro(2.0); // zoom 1.0
		Ponto2D ancora = new Ponto2D(1200.0, 700.0);
		// Elipse 45.6 x 19.2 com centro 6 acima da âncora (anel de navio atracado).
		EntidadeRenderizada comAnel = new EntidadeRenderizada("J1", TipoAlvo.NAVIO, "Z09", ancora, 21.6)
				.comAnel(45.6, 19.2, -6.0);
		EntidadeRenderizada semAnel = new EntidadeRenderizada("J1", TipoAlvo.NAVIO, "Z09", ancora, 21.6);
		assertTrue(comAnel.temAnel());
		assertFalse(semAnel.temAnel());
		assertTrue(comAnel.noAnel(ancora.somar(45.0, -6.0)), "ponta direita da elipse");
		assertTrue(comAnel.noAnel(ancora.somar(0.0, -25.0)), "topo da elipse (centro -6, raio Y 19.2)");
		assertFalse(comAnel.noAnel(ancora.somar(0.0, -40.0)), "acima da elipse");
		assertFalse(comAnel.noAnel(null));

		// Pontos fora do círculo do casco (raio 21.6) mas dentro da elipse acertam o navio.
		for (Ponto2D mundo : List.of(ancora.somar(44.0, -6.0), ancora.somar(-44.0, -6.0),
				ancora.somar(0.0, -24.0), ancora.somar(30.0, 0.0))) {
			Ponto2D tela = camera.mundoParaTela(mundo);
			assertTrue(acertouEntidade(hit, camera, List.of(comAnel), tela.x(), tela.y(), "J1"),
					"anel deve acertar o navio em: " + mundo);
		}

		// Sem a elipse (mesmo raio de casco) os mesmos pontos não acertam a entidade,
		// e um ponto fora da elipse também não.
		for (Ponto2D mundo : List.of(ancora.somar(44.0, -6.0), ancora.somar(0.0, -24.0),
				ancora.somar(0.0, -40.0))) {
			Ponto2D tela = camera.mundoParaTela(mundo);
			assertFalse(acertouEntidade(hit, camera, List.of(semAnel), tela.x(), tela.y(), "J1"),
					"fora do casco e sem anel não acerta: " + mundo);
		}
		Ponto2D telaAcima = camera.mundoParaTela(ancora.somar(0.0, -40.0));
		assertFalse(acertouEntidade(hit, camera, List.of(comAnel), telaAcima.x(), telaAcima.y(), "J1"),
				"fora da elipse não acerta");
	}

	@Test
	void hitTestUsaPosicaoInterpoladaRenderizadaSobZoomEPan() {
		HitTestIsometrico hit = new HitTestIsometrico(LAYOUT);
		CameraIsometrica camera = cameraFit();
		camera.zoomNoCentro(2.5); // zoom 1.25
		camera.pan(-150.0, -80.0);

		Ponto2D origem = new Ponto2D(600.0, 500.0);
		Ponto2D destino = new Ponto2D(1800.0, 900.0);
		EntidadeRenderizada emMovimento = EntidadeRenderizada.interpolada("J1", TipoAlvo.NAVIO, "Z09",
				origem, destino, 0.5, 36.0);
		Ponto2D meio = new Ponto2D(1200.0, 700.0);
		assertEquals(meio.x(), emMovimento.posicaoMundo().x(), 1e-9);
		assertEquals(meio.y(), emMovimento.posicaoMundo().y(), 1e-9);

		// A origem antiga não acerta mais a entidade; a posição renderizada sim.
		Ponto2D telaOrigem = camera.mundoParaTela(origem);
		assertFalse(hit.testar(camera, List.of(emMovimento), telaOrigem)
				.filter(alvo -> "J1".equals(alvo.id())).isPresent());
		Ponto2D telaMeio = camera.mundoParaTela(emMovimento.posicaoMundo());
		AlvoTabuleiro alvo = hit.testar(camera, List.of(emMovimento), telaMeio).orElseThrow();
		assertEquals("J1", alvo.id());
		assertEquals(TipoAlvo.NAVIO, alvo.tipo());
		assertEquals(telaMeio.x(), alvo.ancoraTela().x(), 1e-6);
		assertEquals(telaMeio.y(), alvo.ancoraTela().y(), 1e-6);

		// Novo pan/zoom: a âncora dentro do raio continua acertando pela inversa.
		camera.zoomNoCursor(700.0, 400.0, 0.8);
		camera.pan(40.0, -30.0);
		Ponto2D telaDepois = camera.mundoParaTela(emMovimento.posicaoMundo());
		AlvoTabuleiro alvoDepois = hit.testar(camera, List.of(emMovimento), telaDepois).orElseThrow();
		assertEquals("J1", alvoDepois.id());
		assertEquals(telaDepois.x(), alvoDepois.ancoraTela().x(), 1e-6);
		assertEquals(telaDepois.y(), alvoDepois.ancoraTela().y(), 1e-6);

		// Interpolação limita o progresso a [0, 1].
		assertEquals(destino.x(), EntidadeRenderizada.interpolada("J1", TipoAlvo.NAVIO, "Z09",
				origem, destino, 2.0, 36.0).posicaoMundo().x(), 1e-9);
		assertEquals(origem.x(), EntidadeRenderizada.interpolada("J1", TipoAlvo.NAVIO, "Z09",
				origem, destino, -1.0, 36.0).posicaoMundo().x(), 1e-9);
	}

	@Test
	void portoCobreRetanguloDesenhado180x135AlemDoPoligono90x45() {
		HitTestIsometrico hit = new HitTestIsometrico(LAYOUT);
		CameraIsometrica fit = cameraFit(); // zoom 0.5
		PortoIsometrico porto = LAYOUT.porto("P06").orElseThrow();
		// O polígono geométrico do porto no JSON 2D é o losango 90x45; a área de
		// clique deve cobrir o retângulo desenhado 180x135 (pivô base 119/16).
		assertEquals(90.0, porto.poligono().largura(), 1e-6);
		assertEquals(45.0, porto.poligono().altura(), 1e-6);
		Ponto2D ancora = porto.ancora();

		List<Ponto2D> pontosDaCaixa = List.of(
				ancora.somar(0.0, -128.0), // borda superior real (topo em -129.375)
				ancora.somar(0.0, -115.0), // borda superior, fora do círculo (raio 90)
				ancora.somar(-85.0, -85.0), // canto superior esquerdo da caixa
				ancora.somar(85.0, -85.0), // canto superior direito da caixa
				ancora.somar(-80.0, -30.0), // borda esquerda, fora do losango
				ancora.somar(80.0, -30.0), // borda direita, fora do losango
				ancora.somar(0.0, -50.0), // acima do losango, coberto pelo raio/caixa
				ancora.somar(88.0, 0.0)); // borda direita visível
		for (Ponto2D mundo : pontosDaCaixa) {
			assertFalse(porto.poligono().contem(mundo),
					"ponto deve estar fora do losango 90x45 para provar a caixa 180x135: " + mundo);
			Ponto2D tela = fit.mundoParaTela(mundo);
			AlvoTabuleiro alvo = hit.testar(fit, tela.x(), tela.y()).orElseThrow();
			assertEquals(TipoAlvo.PORTO, alvo.tipo(), "deve acertar o porto na caixa: " + mundo);
			assertEquals("P06", alvo.id());
			assertEquals("Z06", alvo.zonaId());
		}

		// Também funciona com zoom diferente (área em mundo independe do zoom).
		CameraIsometrica ampliada = cameraFit();
		ampliada.zoomNoCentro(2.0); // zoom 1.0
		for (Ponto2D mundo : List.of(ancora.somar(0.0, -115.0), ancora.somar(85.0, -85.0))) {
			Ponto2D tela = ampliada.mundoParaTela(mundo);
			AlvoTabuleiro alvo = hit.testar(ampliada, tela.x(), tela.y()).orElseThrow();
			assertEquals(TipoAlvo.PORTO, alvo.tipo());
			assertEquals("P06", alvo.id());
		}

		// Fora da caixa 180x135 e do raio max(90, 14/zoom) não acerta P06.
		for (Ponto2D fora : List.of(ancora.somar(100.0, -125.0), ancora.somar(120.0, 0.0),
				ancora.somar(0.0, 100.0))) {
			assertFalse(porto.poligono().contem(fora));
			Ponto2D tela = fit.mundoParaTela(fora);
			assertTrue(hit.testar(fit, tela.x(), tela.y())
					.filter(alvo -> alvo.tipo() == TipoAlvo.PORTO && "P06".equals(alvo.id())).isEmpty(),
					"ponto fora da caixa/raio não pode acertar P06: " + fora);
		}
	}

	@Test
	void portosEZonasSobZoomPanEViewportComLetterbox() {
		HitTestIsometrico hit = new HitTestIsometrico(LAYOUT);
		CameraIsometrica camera = cameraFit();
		camera.zoomNoCentro(2.0); // zoom 1.0
		camera.pan(-100.0, -60.0);

		PortoIsometrico p09 = LAYOUT.porto("P09").orElseThrow();
		Ponto2D telaP09 = camera.mundoParaTela(p09.ancora());
		AlvoTabuleiro alvoPorto = hit.testar(camera, telaP09.x(), telaP09.y()).orElseThrow();
		assertEquals(TipoAlvo.PORTO, alvoPorto.tipo());
		assertEquals("P09", alvoPorto.id());
		assertEquals("Z09", alvoPorto.zonaId());
		assertEquals(telaP09.x(), alvoPorto.ancoraTela().x(), 1e-6);
		assertEquals(telaP09.y(), alvoPorto.ancoraTela().y(), 1e-6);

		Ponto2D pontoZona = pontoLivreDaZona("Z05");
		AlvoTabuleiro alvoZona = hit.testar(camera, camera.mundoParaTela(pontoZona)).orElseThrow();
		assertEquals(TipoAlvo.ZONA, alvoZona.tipo());
		assertEquals("Z05", alvoZona.id());

		// Viewport quadrado no fit cover: o mundo cobre toda a tela (sem letterbox),
		// então o canto superior já cai dentro do mundo e encontra alvo.
		CameraIsometrica quadrada = new CameraIsometrica(LAYOUT.mundoLargura(), LAYOUT.mundoAltura(), 1000, 1000);
		assertEquals(Math.max(1000.0 / LAYOUT.mundoLargura(), 1000.0 / LAYOUT.mundoAltura()),
				quadrada.fitZoom(), 1e-9);
		Ponto2D mundoCanto = quadrada.telaParaMundo(500.0, 5.0);
		assertTrue(mundoCanto.y() >= 0.0 && mundoCanto.y() <= LAYOUT.mundoAltura(),
				"fit cover não deixa faixa fora do mundo: " + mundoCanto);
		assertTrue(hit.testar(quadrada, 500.0, 5.0).isPresent());
		assertTrue(hit.testar(quadrada, 500.0, 500.0).isPresent());
	}

	@Test
	void viewportZeroOuMinusculoNaoLancaExcecaoECoordenadasInvalidasSaoRejeitadas() {
		HitTestIsometrico hit = new HitTestIsometrico(LAYOUT);
		EntidadeRenderizada navio = new EntidadeRenderizada("J1", TipoAlvo.NAVIO, "", new Ponto2D(1200, 700), 36.0);

		CameraIsometrica zero = new CameraIsometrica(LAYOUT.mundoLargura(), LAYOUT.mundoAltura(), 0, 0);
		assertTrue(hit.testar(zero, List.of(navio), 0.0, 0.0).isEmpty());
		assertTrue(hit.testar(zero, 10.0, 10.0).isEmpty());

		CameraIsometrica minusculo = new CameraIsometrica(LAYOUT.mundoLargura(), LAYOUT.mundoAltura(), 1, 1);
		hit.testar(minusculo, List.of(navio), 0.5, 0.5); // não lança exceção
		hit.testar(minusculo, List.of(), 0.0, 0.0);

		CameraIsometrica camera = cameraFit();
		assertThrows(IllegalArgumentException.class, () -> hit.testar(camera, Double.NaN, 0.0));
		assertThrows(NullPointerException.class, () -> hit.testar(null, 0.0, 0.0));
		assertThrows(NullPointerException.class, () -> hit.testar(camera, (Ponto2D) null));
		assertThrows(NullPointerException.class, () -> new HitTestIsometrico(null));
	}

	@Test
	void limiarDeArrasteEuclidianoDe5Pixels() {
		assertEquals(5.0, HitTestIsometrico.LIMIAR_ARRASTE_PX, 1e-9);
		assertFalse(HitTestIsometrico.excedeLimiarArraste(0, 0, 3, 4), "5 px exatos ainda é clique");
		assertFalse(HitTestIsometrico.excedeLimiarArraste(0, 0, 0, 5));
		assertFalse(HitTestIsometrico.excedeLimiarArraste(0, 0, 5, 0));
		assertFalse(HitTestIsometrico.excedeLimiarArraste(100, 100, 97, 96));
		assertFalse(HitTestIsometrico.excedeLimiarArraste(10, 10, 7, 6));
		assertTrue(HitTestIsometrico.excedeLimiarArraste(0, 0, 0, 5.01));
		assertTrue(HitTestIsometrico.excedeLimiarArraste(0, 0, 5.01, 0));
		assertTrue(HitTestIsometrico.excedeLimiarArraste(0, 0, 3, 4.01));
		assertTrue(HitTestIsometrico.excedeLimiarArraste(10, 10, 16, 18));
		assertTrue(HitTestIsometrico.excedeLimiarArraste(100, 100, 94, 92));
		assertThrows(IllegalArgumentException.class,
				() -> HitTestIsometrico.excedeLimiarArraste(Double.NaN, 0, 0, 0));
		assertThrows(IllegalArgumentException.class,
				() -> HitTestIsometrico.excedeLimiarArraste(0, 0, Double.POSITIVE_INFINITY, 0));
	}

	@Test
	void alvoEhEntidadeETipoAlvoPrioridade() {
		assertTrue(TipoAlvo.NAVIO.ehEntidade());
		assertTrue(TipoAlvo.NPC.ehEntidade());
		assertFalse(TipoAlvo.PORTO.ehEntidade());
		assertFalse(TipoAlvo.ZONA.ehEntidade());
		assertEquals(0, TipoAlvo.NAVIO.prioridade());
		assertEquals(0, TipoAlvo.NPC.prioridade());
		assertEquals(1, TipoAlvo.PORTO.prioridade());
		assertEquals(2, TipoAlvo.ZONA.prioridade());
		AlvoTabuleiro alvo = new AlvoTabuleiro(TipoAlvo.PORTO, "P01", null, new Ponto2D(1, 2));
		assertEquals("", alvo.zonaId());
		assertFalse(alvo.ehEntidade());
		assertTrue(new AlvoTabuleiro(TipoAlvo.NAVIO, "J1", "Z01", new Ponto2D(3, 4)).ehEntidade());
		assertThrows(IllegalArgumentException.class,
				() -> new AlvoTabuleiro(TipoAlvo.ZONA, " ", "Z01", new Ponto2D(0, 0)));
		assertThrows(IllegalArgumentException.class,
				() -> new EntidadeRenderizada("J1", TipoAlvo.PORTO, "Z01", new Ponto2D(0, 0), 10));
		assertThrows(IllegalArgumentException.class,
				() -> new EntidadeRenderizada("J1", TipoAlvo.NAVIO, "Z01", new Ponto2D(0, 0), -1));
		assertThrows(IllegalArgumentException.class, () -> new EntidadeRenderizada("J1", TipoAlvo.NAVIO,
				"Z01", new Ponto2D(0, 0), 10, 20, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> new EntidadeRenderizada("J1", TipoAlvo.NAVIO,
				"Z01", new Ponto2D(0, 0), 10, -1, 5, 0));
		assertThrows(IllegalArgumentException.class, () -> new EntidadeRenderizada("J1", TipoAlvo.NAVIO,
				"Z01", new Ponto2D(0, 0), 10, 5, 5, Double.NaN));
	}
}
