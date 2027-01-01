package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Hit-test lógico do tabuleiro isométrico: converte o ponto de tela em
 * coordenada de mundo pela transformação inversa da câmera e procura alvos na
 * seguinte prioridade:
 * <ol>
 * <li>{@code NAVIO}/{@code NPC}: dentro do raio em mundo
 * {@code max(raioMundo, 14/zoom)} da posição interpolada renderizada ou dentro
 * da elipse do anel colorido da entidade ({@link EntidadeRenderizada#noAnel});</li>
 * <li>{@code PORTO}: dentro da caixa desenhada de 180x135 mundo (pivô base
 * {@code (w/2, h-16)}), do círculo de raio {@code max(90, 14/zoom)} em mundo em
 * torno da âncora ou do polígono do porto;</li>
 * <li>{@code ZONA}: polígono da zona que contém o ponto.</li>
 * </ol>
 *
 * <p>Empates na mesma prioridade são decididos pelo mais próximo da âncora
 * renderizada dentro do raio e, persistindo (diferença até {@value #EPS_TIE} px
 * em mundo), pelo menor id estável (ordem lexicográfica). O alvo retornado
 * inclui a âncora em pixels de tela (já transformada pela câmera) para ancorar
 * menus/tooltips.
 *
 * <p>O limiar de arraste é de 5 px euclidianos ({@link #LIMIAR_ARRASTE_PX}):
 * deslocamentos acima disso a partir do pressionar caracterizam pan e não
 * clique ({@link #excedeLimiarArraste}). Menus abertos devem consumir o evento
 * antes de chamar o hit-test (responsabilidade do painel Swing).
 *
 * <p>Lógica pura, sem Swing; imutável e segura para uso na EDT.
 */
public final class HitTestIsometrico {

	/** Raio mínimo de acerto em pixels de tela, independente do zoom. */
	public static final double RAIO_MINIMO_TELA = 14.0;

	/** Limiar euclidiano em pixels entre pressionar e soltar para diferenciar clique de pan. */
	public static final double LIMIAR_ARRASTE_PX = 5.0;

	/** Tolerância numérica para empates e bordas. */
	public static final double EPS_TIE = 1e-9;

	private final LayoutIsometrico layout;

	/**
	 * Cria o hit-test para o layout informado.
	 *
	 * @param layout layout isométrico validado (não nulo)
	 */
	public HitTestIsometrico(LayoutIsometrico layout) {
		this.layout = Objects.requireNonNull(layout, "layout isométrico é obrigatório");
	}

	/** Layout associado a este hit-test. */
	public LayoutIsometrico layout() {
		return layout;
	}

	/**
	 * Testa o ponto de tela contra entidades, portos e zonas.
	 *
	 * @param camera câmera que define a transformação mundo↔tela (não nula)
	 * @param entidades entidades na posição interpolada renderizada do quadro
	 *        (pode ser nula/vazia)
	 * @param telaX coordenada X do ponteiro em pixels de tela
	 * @param telaY coordenada Y do ponteiro em pixels de tela
	 * @return alvo encontrado, ou vazio se fora de qualquer zona/entidade ou com
	 *         viewport/zoom zerado
	 */
	public Optional<AlvoTabuleiro> testar(CameraIsometrica camera, Collection<EntidadeRenderizada> entidades,
			double telaX, double telaY) {
		Objects.requireNonNull(camera, "câmera é obrigatória");
		if (!Double.isFinite(telaX) || !Double.isFinite(telaY)) {
			throw new IllegalArgumentException("Coordenadas de tela devem ser finitas");
		}
		if (camera.zoom() <= 0 || camera.viewportLargura() <= 0 || camera.viewportAltura() <= 0) {
			return Optional.empty();
		}
		Ponto2D pontoMundo = camera.telaParaMundo(telaX, telaY);
		AlvoTabuleiro entidade = melhorEntidade(camera, entidades == null ? List.of() : entidades, pontoMundo);
		if (entidade != null) {
			return Optional.of(entidade);
		}
		AlvoTabuleiro porto = melhorPorto(camera, pontoMundo);
		if (porto != null) {
			return Optional.of(porto);
		}
		return layout.zonaEm(pontoMundo)
				.map(zona -> new AlvoTabuleiro(TipoAlvo.ZONA, zona.id(), zona.id(),
						camera.mundoParaTela(zona.ancora())));
	}

	/**
	 * Sobrecarga de {@link #testar(CameraIsometrica, Collection, double, double)}
	 * sem entidades (apenas portos e zonas).
	 */
	public Optional<AlvoTabuleiro> testar(CameraIsometrica camera, double telaX, double telaY) {
		return testar(camera, List.of(), telaX, telaY);
	}

	/** Sobrecarga de {@link #testar(CameraIsometrica, Collection, double, double)} com ponto de tela. */
	public Optional<AlvoTabuleiro> testar(CameraIsometrica camera, Collection<EntidadeRenderizada> entidades,
			Ponto2D pontoTela) {
		Objects.requireNonNull(pontoTela, "ponto de tela é obrigatório");
		return testar(camera, entidades, pontoTela.x(), pontoTela.y());
	}

	/** Sobrecarga de {@link #testar(CameraIsometrica, double, double)} com ponto de tela. */
	public Optional<AlvoTabuleiro> testar(CameraIsometrica camera, Ponto2D pontoTela) {
		return testar(camera, List.of(), pontoTela);
	}

	private AlvoTabuleiro melhorEntidade(CameraIsometrica camera, Collection<EntidadeRenderizada> entidades,
			Ponto2D pontoMundo) {
		double raioMinimoMundo = RAIO_MINIMO_TELA / camera.zoom();
		EntidadeRenderizada melhor = null;
		double melhorDistancia = Double.POSITIVE_INFINITY;
		for (EntidadeRenderizada entidade : entidades) {
			if (entidade == null) {
				continue;
			}
			double distancia = pontoMundo.distancia(entidade.posicaoMundo());
			double raio = Math.max(entidade.raioMundo(), raioMinimoMundo);
			if (distancia > raio + EPS_TIE && !entidade.noAnel(pontoMundo)) {
				continue;
			}
			if (melhor == null || distancia < melhorDistancia - EPS_TIE
					|| (Math.abs(distancia - melhorDistancia) <= EPS_TIE
							&& entidade.id().compareTo(melhor.id()) < 0)) {
				melhor = entidade;
				melhorDistancia = distancia;
			}
		}
		if (melhor == null) {
			return null;
		}
		String zonaId = melhor.zonaId().isBlank()
				? layout.zonaEm(melhor.posicaoMundo()).map(ZonaIsometrica::id).orElse("")
				: melhor.zonaId();
		return new AlvoTabuleiro(melhor.tipo(), melhor.id(), zonaId,
				camera.mundoParaTela(melhor.posicaoMundo()));
	}

	private AlvoTabuleiro melhorPorto(CameraIsometrica camera, Ponto2D pontoMundo) {
		double raioPortoMundo = Math.max(LayoutIsometrico.PORTO_LARGURA_MUNDO / 2.0,
				RAIO_MINIMO_TELA / camera.zoom());
		PortoIsometrico melhor = null;
		double melhorDistancia = Double.POSITIVE_INFINITY;
		for (PortoIsometrico porto : layout.portos()) {
			double distancia = pontoMundo.distancia(porto.ancora());
			if (!acertaPorto(porto, pontoMundo, raioPortoMundo)) {
				continue;
			}
			if (melhor == null || distancia < melhorDistancia - EPS_TIE
					|| (Math.abs(distancia - melhorDistancia) <= EPS_TIE
							&& porto.id().compareTo(melhor.id()) < 0)) {
				melhor = porto;
				melhorDistancia = distancia;
			}
		}
		if (melhor == null) {
			return null;
		}
		return new AlvoTabuleiro(TipoAlvo.PORTO, melhor.id(), melhor.zonaId(),
				camera.mundoParaTela(melhor.ancora()));
	}


	/**
	 * Indica se o ponto de mundo coberto pelo alvo do porto: caixa desenhada
	 * 180x135 com pivô base {@code (w/2, h-16)}, círculo de raio
	 * {@code max(90, 14/zoom)} em mundo ou o polígono geométrico do JSON.
	 */
	private static boolean acertaPorto(PortoIsometrico porto, Ponto2D pontoMundo, double raioMundo) {
		double dx = pontoMundo.x() - porto.ancora().x();
		double dy = pontoMundo.y() - porto.ancora().y();
		double meiaLargura = LayoutIsometrico.PORTO_LARGURA_MUNDO / 2.0;
		double pivoY = Math.max(0.0,
				LayoutIsometrico.PORTO_ALTURA_MUNDO - LayoutIsometrico.PORTO_MARGEM_BASE_MUNDO);
		double baseY = LayoutIsometrico.PORTO_ALTURA_MUNDO - pivoY;
		boolean naCaixa = Math.abs(dx) <= meiaLargura + EPS_TIE && dy >= -pivoY - EPS_TIE
				&& dy <= baseY + EPS_TIE;
		boolean noCirculo = Math.hypot(dx, dy) <= raioMundo + EPS_TIE;
		return naCaixa || noCirculo || porto.poligono().contem(pontoMundo);
	}

	/**
	 * Indica se o deslocamento entre o ponto pressionado e o atual/released
	 * excede o limiar de arraste de 5 px euclidianos. Acima do limiar o gesto
	 * vira pan e não dispara clique.
	 *
	 * @param xInicial X do pressionar em pixels
	 * @param yInicial Y do pressionar em pixels
	 * @param xAtual X atual/solta em pixels
	 * @param yAtual Y atual/solta em pixels
	 * @return {@code true} se a distância euclidiana for estritamente maior que 5 px
	 */
	public static boolean excedeLimiarArraste(double xInicial, double yInicial, double xAtual, double yAtual) {
		if (!Double.isFinite(xInicial) || !Double.isFinite(yInicial) || !Double.isFinite(xAtual)
				|| !Double.isFinite(yAtual)) {
			throw new IllegalArgumentException("Coordenadas do gesto devem ser finitas");
		}
		return Math.hypot(xAtual - xInicial, yAtual - yInicial) > LIMIAR_ARRASTE_PX;
	}
}
