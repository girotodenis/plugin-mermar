package com.dsg.nexusmod.mermar.apresentacao.isometrica;

/**
 * Câmera 2D do tabuleiro isométrico: mantém zoom, centro em coordenadas de
 * mundo e dimensões do viewport, com transformação afim entre mundo e tela.
 *
 * <p>Fórmulas:
 * <ul>
 * <li>{@code tela = centroViewport + (mundo - centroMundo) * zoom};</li>
 * <li>{@code mundo = centroMundo + (tela - centroViewport) / zoom}.</li>
 * </ul>
 *
 * <p>Política de limites (cover padrão do tabuleiro): o fit usa
 * {@code fitZoom = max(vw/mw, vh/mh)}, de modo que o mundo cobre todo o
 * viewport em qualquer proporção, sem faixas vazias, e o zoom mínimo é o
 * próprio {@code fitZoom} (o máximo é {@code 4 x fitZoom}). No modo
 * {@linkplain #CameraIsometrica(double, double, boolean) contain/editor}
 * ({@code conterMapaNoFit = true}), o fit usa
 * {@code fitZoom = min(vw/mw, vh/mh)}, mostrando o mundo inteiro dentro do
 * viewport com margens nas sobras; o zoom mínimo/máximo e o reset/redimensionar
 * seguem a mesma regra. No fit o mapa fica centralizado; no eixo em que o
 * conteúdo excede o viewport o pan é livre para alcançar as duas bordas do
 * mapa, enquanto o eixo em que o conteúdo cabe no viewport fica
 * centralizado/travado. O pan é limitado por eixo para o mundo nunca deixar
 * buracos no viewport ({@code centro em [visivel/2, mundo - visivel/2]} quando
 * {@code visivel < mundo}; centro do mundo quando {@code visivel >= mundo}).
 * Viewport zero ou negativo não lança exceção: o zoom fica zerado, o centro
 * permanece no centro do mundo e as transformações devolvem o centro do
 * viewport/centro do mundo.
 *
 * <p>A classe é de lógica pura (sem Swing), mutável e não sincronizada; o
 * painel Swing deve usá-la na EDT.
 */
public final class CameraIsometrica {

	private static final double EPS = 1e-9;

	private final double mundoLargura;
	private final double mundoAltura;
	private int viewportLargura;
	private int viewportAltura;
	private double zoom;
	private double centroX;
	private double centroY;
	private double fitZoom;
	private double zoomMin;
	private double zoomMax;
	private boolean emFit = true;
	private final boolean conterMapaNoFit;

	/**
	 * Cria a câmera para um mundo retangular com viewport inicial vazio.
	 *
	 * @param mundoLargura largura do mundo em unidades de mundo (positiva)
	 * @param mundoAltura altura do mundo em unidades de mundo (positiva)
	 * @throws IllegalArgumentException se as dimensões não forem positivas/finitas
	 */
	public CameraIsometrica(double mundoLargura, double mundoAltura) {
		this(mundoLargura, mundoAltura, 0, 0, false);
	}

	/**
	 * Cria a câmera já ajustada ao viewport informado.
	 *
	 * @param mundoLargura largura do mundo em unidades de mundo (positiva)
	 * @param mundoAltura altura do mundo em unidades de mundo (positiva)
	 * @param viewportLargura largura do viewport em pixels (valores negativos viram 0)
	 * @param viewportAltura altura do viewport em pixels (valores negativos viram 0)
	 * @throws IllegalArgumentException se as dimensões do mundo não forem positivas/finitas
	 */
	public CameraIsometrica(double mundoLargura, double mundoAltura, int viewportLargura, int viewportAltura) {
		this(mundoLargura, mundoAltura, viewportLargura, viewportAltura, false);
	}

	/**
	 * Cria a câmera no modo de enquadramento informado, com viewport inicial
	 * vazio (chame {@link #redimensionar(int, int)}/{@link #definirViewport(int, int)}
	 * para definir o tamanho).
	 *
	 * @param mundoLargura largura do mundo em unidades de mundo (positiva)
	 * @param mundoAltura altura do mundo em unidades de mundo (positiva)
	 * @param conterMapaNoFit {@code false} = fit COVER do tabuleiro
	 *        ({@code max(vw/mw, vh/mh)}); {@code true} = fit CONTAIN do editor
	 *        ({@code min(vw/mw, vh/mh)}, mundo inteiro visível)
	 * @throws IllegalArgumentException se as dimensões do mundo não forem positivas/finitas
	 */
	public CameraIsometrica(double mundoLargura, double mundoAltura, boolean conterMapaNoFit) {
		this(mundoLargura, mundoAltura, 0, 0, conterMapaNoFit);
	}

	private CameraIsometrica(double mundoLargura, double mundoAltura, int viewportLargura,
			int viewportAltura, boolean conterMapaNoFit) {
		if (!Double.isFinite(mundoLargura) || !Double.isFinite(mundoAltura)
				|| mundoLargura <= 0 || mundoAltura <= 0) {
			throw new IllegalArgumentException(
					"Dimensões do mundo devem ser positivas e finitas: " + mundoLargura + "x" + mundoAltura);
		}
		this.mundoLargura = mundoLargura;
		this.mundoAltura = mundoAltura;
		this.viewportLargura = Math.max(0, viewportLargura);
		this.viewportAltura = Math.max(0, viewportAltura);
		this.conterMapaNoFit = conterMapaNoFit;
		recalcularFit();
		this.zoom = fitZoom;
		this.centroX = mundoLargura / 2.0;
		this.centroY = mundoAltura / 2.0;
		this.emFit = true;
		limitar();
	}

	private void recalcularFit() {
		if (viewportLargura <= 0 || viewportAltura <= 0) {
			fitZoom = 0.0;
		} else {
			double fitLargura = viewportLargura / mundoLargura;
			double fitAltura = viewportAltura / mundoAltura;
			// Cover do tabuleiro (max) ou contain do editor (min: mundo inteiro visível).
			fitZoom = conterMapaNoFit ? Math.min(fitLargura, fitAltura)
					: Math.max(fitLargura, fitAltura);
		}
		zoomMin = fitZoom;
		zoomMax = 4.0 * fitZoom;
	}

	/** Ajusta o mapa ao viewport no modo configurado (cover ou contain), centralizado; equivale a {@link #reset()}. */
	public void fit() {
		zoom = fitZoom;
		centroX = mundoLargura / 2.0;
		centroY = mundoAltura / 2.0;
		emFit = true;
		limitar();
	}

	/** Volta ao fit centralizado ({@code reset = fit}). */
	public void reset() {
		fit();
	}

	/** Alias de {@link #redimensionar(int, int)} para uso direto pelo painel. */
	public void definirViewport(int largura, int altura) {
		redimensionar(largura, altura);
	}

	/**
	 * Atualiza o viewport e recalcula fit/zoom/centro. Se a câmera estava em fit,
	 * permanece em fit; caso contrário o zoom é limitado à nova faixa
	 * {@code [fitZoom, 4*fitZoom]}, virando fit se cair no limite inferior, e o
	 * centro é re-limitado. Viewport zero ou negativo zera o zoom sem exceção.
	 *
	 * @param largura nova largura do viewport em pixels (negativa vira 0)
	 * @param altura nova altura do viewport em pixels (negativa vira 0)
	 */
	public void redimensionar(int largura, int altura) {
		boolean estavaEmFit = emFit;
		viewportLargura = Math.max(0, largura);
		viewportAltura = Math.max(0, altura);
		recalcularFit();
		if (estavaEmFit) {
			fit();
			return;
		}
		if (fitZoom <= 0) {
			zoom = 0.0;
			emFit = true;
			limitar();
			return;
		}
		zoom = Math.max(zoomMin, Math.min(zoomMax, zoom));
		if (Math.abs(zoom - fitZoom) <= EPS) {
			emFit = true;
			centroX = mundoLargura / 2.0;
			centroY = mundoAltura / 2.0;
			limitar();
		} else {
			emFit = false;
			limitar();
		}
	}

	/**
	 * Aplica zoom multiplicativo ancorado no ponto de tela informado: o ponto de
	 * mundo sob o cursor tenta permanecer no mesmo pixel. O zoom resultante é
	 * limitado a {@code [zoomMin, zoomMax]} e o centro é re-limitado; nos limites
	 * de pan o ponto âncora pode ser deslocado para manter o mapa cobrindo o
	 * viewport. Ao retornar exatamente a {@code fitZoom}, o mapa fica
	 * centralizado (fit).
	 *
	 * @param xTela coordenada de tela do cursor/âncora em pixels
	 * @param yTela coordenada de tela do cursor/âncora em pixels
	 * @param fator fator multiplicativo do zoom (&gt; 0; ex.: 1.1 aproxima, 0.9 afasta)
	 */
	public void zoomEm(double xTela, double yTela, double fator) {
		if (!Double.isFinite(fator) || fator <= 0 || !Double.isFinite(xTela) || !Double.isFinite(yTela)) {
			return;
		}
		if (fitZoom <= 0 || zoom <= 0) {
			return;
		}
		double novoZoom = Math.max(zoomMin, Math.min(zoomMax, zoom * fator));
		if (Math.abs(novoZoom - zoom) <= EPS) {
			return;
		}
		if (Math.abs(novoZoom - fitZoom) <= EPS) {
			fit();
			return;
		}
		Ponto2D antes = telaParaMundo(xTela, yTela);
		double centroViewportX = viewportLargura / 2.0;
		double centroViewportY = viewportAltura / 2.0;
		zoom = novoZoom;
		centroX = antes.x() - (xTela - centroViewportX) / novoZoom;
		centroY = antes.y() - (yTela - centroViewportY) / novoZoom;
		limitar();
		emFit = false;
	}

	/** Alias de {@link #zoomEm(double, double, double)} ancorado no cursor/ponto de tela. */
	public void zoomNoCursor(double xTela, double yTela, double fator) {
		zoomEm(xTela, yTela, fator);
	}

	/** Aplica zoom multiplicativo ancorado no centro do viewport (botões/atalhos). */
	public void zoomNoCentro(double fator) {
		zoomEm(viewportLargura / 2.0, viewportAltura / 2.0, fator);
	}

	/**
	 * Arrasta o mapa pelo deslocamento de tela informado (pan). O conteúdo
	 * acompanha o cursor: {@code centroMundo -= deltaTela / zoom}, respeitando os
	 * limites por eixo. No fit o pan é travado.
	 *
	 * @param dxTela deslocamento horizontal do ponteiro em pixels (positivo para a direita)
	 * @param dyTela deslocamento vertical do ponteiro em pixels (positivo para baixo)
	 */
	public void pan(double dxTela, double dyTela) {
		if (!Double.isFinite(dxTela) || !Double.isFinite(dyTela) || zoom <= 0) {
			return;
		}
		centroX -= dxTela / zoom;
		centroY -= dyTela / zoom;
		limitar();
		emFit = Math.abs(zoom - fitZoom) <= EPS
				&& Math.abs(centroX - mundoLargura / 2.0) <= EPS
				&& Math.abs(centroY - mundoAltura / 2.0) <= EPS;
	}

	/**
	 * Limita o centro do mundo aos limites de pan por eixo. Eixos cujo conteúdo
	 * escalado cabe no viewport ficam centralizados/travados; no fit ambos ficam
	 * travados no centro do mundo. Com zoom zerado ou viewport não positivo,
	 * mantém o centro no centro do mundo.
	 */
	public void limitar() {
		if (zoom <= 0 || viewportLargura <= 0 || viewportAltura <= 0) {
			centroX = mundoLargura / 2.0;
			centroY = mundoAltura / 2.0;
			return;
		}
		centroX = limitarEixo(centroX, mundoLargura, viewportLargura, zoom);
		centroY = limitarEixo(centroY, mundoAltura, viewportAltura, zoom);
	}

	private static double limitarEixo(double centro, double mundo, int viewport, double zoom) {
		double visivel = viewport / zoom;
		if (visivel >= mundo - EPS) {
			return mundo / 2.0;
		}
		double metade = visivel / 2.0;
		return Math.max(metade, Math.min(mundo - metade, centro));
	}

	/**
	 * Converte um ponto de mundo para pixel de tela.
	 *
	 * @param mundoX coordenada X em unidades de mundo
	 * @param mundoY coordenada Y em unidades de mundo
	 * @return ponto em pixels de tela (viewport com origem no topo-esquerdo)
	 */
	public Ponto2D mundoParaTela(double mundoX, double mundoY) {
		double centroViewportX = viewportLargura / 2.0;
		double centroViewportY = viewportAltura / 2.0;
		return new Ponto2D(centroViewportX + (mundoX - centroX) * zoom,
				centroViewportY + (mundoY - centroY) * zoom);
	}

	/** Sobrecarga de {@link #mundoParaTela(double, double)} para {@link Ponto2D}. */
	public Ponto2D mundoParaTela(Ponto2D mundo) {
		if (mundo == null) {
			throw new IllegalArgumentException("ponto de mundo é obrigatório");
		}
		return mundoParaTela(mundo.x(), mundo.y());
	}

	/**
	 * Converte um pixel de tela para coordenada de mundo (transformação inversa).
	 * Com zoom zerado (viewport vazio) devolve o centro do mundo, sem exceção.
	 *
	 * @param telaX coordenada X em pixels
	 * @param telaY coordenada Y em pixels
	 * @return ponto em unidades de mundo
	 */
	public Ponto2D telaParaMundo(double telaX, double telaY) {
		if (!Double.isFinite(telaX) || !Double.isFinite(telaY)) {
			throw new IllegalArgumentException("Coordenadas de tela devem ser finitas");
		}
		if (zoom <= 0) {
			return new Ponto2D(centroX, centroY);
		}
		double centroViewportX = viewportLargura / 2.0;
		double centroViewportY = viewportAltura / 2.0;
		return new Ponto2D(centroX + (telaX - centroViewportX) / zoom,
				centroY + (telaY - centroViewportY) / zoom);
	}

	/** Sobrecarga de {@link #telaParaMundo(double, double)} para {@link Ponto2D}. */
	public Ponto2D telaParaMundo(Ponto2D tela) {
		if (tela == null) {
			throw new IllegalArgumentException("ponto de tela é obrigatório");
		}
		return telaParaMundo(tela.x(), tela.y());
	}

	/** Largura do mundo em unidades de mundo. */
	public double mundoLargura() {
		return mundoLargura;
	}

	/** Altura do mundo em unidades de mundo. */
	public double mundoAltura() {
		return mundoAltura;
	}

	/** Indica se o fit usa contain (mundo inteiro visível) em vez de cover. */
	public boolean conterMapaNoFit() {
		return conterMapaNoFit;
	}

	/** Largura atual do viewport em pixels (0 quando não definido). */
	public int viewportLargura() {
		return viewportLargura;
	}

	/** Altura atual do viewport em pixels (0 quando não definido). */
	public int viewportAltura() {
		return viewportAltura;
	}

	/** Zoom atual (pixels de tela por unidade de mundo). */
	public double zoom() {
		return zoom;
	}

	/** Zoom mínimo permitido (igual a {@link #fitZoom()}). */
	public double zoomMin() {
		return zoomMin;
	}

	/** Zoom máximo permitido ({@code 4 x fitZoom}). */
	public double zoomMax() {
		return zoomMax;
	}

	/** Zoom de ajuste do mundo inteiro ao viewport atual. */
	public double fitZoom() {
		return fitZoom;
	}

	/** Coordenada X do centro atual em unidades de mundo. */
	public double centroMundoX() {
		return centroX;
	}

	/** Coordenada Y do centro atual em unidades de mundo. */
	public double centroMundoY() {
		return centroY;
	}

	/** Centro atual em coordenadas de mundo. */
	public Ponto2D centroMundo() {
		return new Ponto2D(centroX, centroY);
	}

	/** Centro do mundo (metade das dimensões), usado pelo fit/reset. */
	public Ponto2D centroMapa() {
		return new Ponto2D(mundoLargura / 2.0, mundoAltura / 2.0);
	}

	/** Indica se a câmera está no fit centralizado. */
	public boolean emFit() {
		return emFit;
	}

	/** Indica se o pan pode mover o mapa em pelo menos um eixo no zoom atual. */
	public boolean podeArrastar() {
		if (zoom <= 0 || viewportLargura <= 0 || viewportAltura <= 0) {
			return false;
		}
		return viewportLargura / zoom < mundoLargura - EPS
				|| viewportAltura / zoom < mundoAltura - EPS;
	}
}
