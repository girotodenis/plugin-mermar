package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.util.Objects;

/**
 * Estado de renderização de uma entidade (navio de jogador ou NPC) para o
 * hit-test: posição já interpolada em coordenadas de mundo (a mesma usada para
 * desenhar o sprite no quadro), raio visual em unidades de mundo e,
 * opcionalmente, a elipse do anel colorido pintado em volta da embarcação.
 *
 * <p>O módulo não anima nem mantém estado de entidades; o painel Swing do
 * {@code plugin-mermar} calcula a posição do quadro (por exemplo com
 * {@link #interpolada}) e passa a lista de {@code EntidadeRenderizada} ao
 * {@link HitTestIsometrico}, que aplica a transformação inversa da câmera e
 * devolve o alvo clicado/hover. O alvo aceita o círculo de {@code raioMundo} e
 * toda a área da elipse do anel ({@link #noAnel(Ponto2D)}), de modo que clicar
 * em qualquer ponto do anel também acerta a entidade.
 *
 * @param id identificador estável da entidade (jogadorId ou npcId)
 * @param tipo tipo do alvo ({@code NAVIO} ou {@code NPC})
 * @param zonaId zona lógica da entidade (pode ser vazia; o hit-test deriva a
 *        zona do layout quando vazia)
 * @param posicaoMundo posição interpolada renderizada em coordenadas de mundo
 * @param raioMundo raio visual de acerto em unidades de mundo (>= 0)
 * @param anelRaioXMundo raio X em mundo da elipse do anel (0 = sem anel)
 * @param anelRaioYMundo raio Y em mundo da elipse do anel (0 = sem anel)
 * @param anelDeslocamentoYMundo deslocamento em mundo do centro do anel em
 *        relação a {@code posicaoMundo} (negativo deixa o anel acima da âncora,
 *        como pintado)
 */
public record EntidadeRenderizada(String id, TipoAlvo tipo, String zonaId, Ponto2D posicaoMundo,
		double raioMundo, double anelRaioXMundo, double anelRaioYMundo, double anelDeslocamentoYMundo) {

	/** Raio visual sugerido para navios de jogador (unidades de mundo). */
	public static final double RAIO_PADRAO_NAVIO = 36.0;
	/** Raio visual sugerido para NPCs (unidades de mundo). */
	public static final double RAIO_PADRAO_NPC = 32.0;

	/** Entidade sem anel elíptico de acerto: apenas o círculo de {@code raioMundo}. */
	public EntidadeRenderizada(String id, TipoAlvo tipo, String zonaId, Ponto2D posicaoMundo,
			double raioMundo) {
		this(id, tipo, zonaId, posicaoMundo, raioMundo, 0.0, 0.0, 0.0);
	}

	public EntidadeRenderizada {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da entidade é obrigatório");
		}
		Objects.requireNonNull(tipo, "tipo da entidade é obrigatório");
		if (!tipo.ehEntidade()) {
			throw new IllegalArgumentException("EntidadeRenderizada aceita apenas NAVIO ou NPC: " + tipo);
		}
		zonaId = zonaId == null ? "" : zonaId.trim();
		Objects.requireNonNull(posicaoMundo, "posição de mundo da entidade é obrigatória");
		if (!Double.isFinite(raioMundo) || raioMundo < 0) {
			throw new IllegalArgumentException("Raio de mundo deve ser finito e não negativo: " + raioMundo);
		}
		if (!Double.isFinite(anelRaioXMundo) || anelRaioXMundo < 0 || !Double.isFinite(anelRaioYMundo)
				|| anelRaioYMundo < 0) {
			throw new IllegalArgumentException("Raios do anel devem ser finitos e não negativos: "
					+ anelRaioXMundo + "x" + anelRaioYMundo);
		}
		if ((anelRaioXMundo == 0) != (anelRaioYMundo == 0)) {
			throw new IllegalArgumentException("Elipse do anel exige os dois raios positivos: "
					+ anelRaioXMundo + "x" + anelRaioYMundo);
		}
		if (!Double.isFinite(anelDeslocamentoYMundo)) {
			throw new IllegalArgumentException(
					"Deslocamento Y do anel deve ser finito: " + anelDeslocamentoYMundo);
		}
	}

	/** Indica se a entidade define a elipse de acerto do anel colorido. */
	public boolean temAnel() {
		return anelRaioXMundo > 0 && anelRaioYMundo > 0;
	}

	/**
	 * Cópia da entidade acrescentando a elipse do anel colorido pintado em volta
	 * da embarcação, com centro deslocado em Y em relação à âncora.
	 *
	 * @param raioXMundo raio X da elipse em mundo (&gt; 0)
	 * @param raioYMundo raio Y da elipse em mundo (&gt; 0)
	 * @param deslocamentoYMundo deslocamento do centro do anel em relação à
	 *        âncora (negativo = acima)
	 * @return entidade com a elipse do anel configurada
	 */
	public EntidadeRenderizada comAnel(double raioXMundo, double raioYMundo, double deslocamentoYMundo) {
		return new EntidadeRenderizada(id, tipo, zonaId, posicaoMundo, raioMundo, raioXMundo, raioYMundo,
				deslocamentoYMundo);
	}

	/**
	 * Indica se o ponto de mundo cai dentro da elipse do anel colorido (centro
	 * deslocado em Y em relação à âncora).
	 *
	 * @param pontoMundo ponto em coordenadas de mundo
	 * @return {@code true} se há anel e o ponto está na elipse ou em sua borda
	 */
	public boolean noAnel(Ponto2D pontoMundo) {
		if (pontoMundo == null || !temAnel()) {
			return false;
		}
		double dx = (pontoMundo.x() - posicaoMundo.x()) / anelRaioXMundo;
		double dy = (pontoMundo.y() - (posicaoMundo.y() + anelDeslocamentoYMundo)) / anelRaioYMundo;
		return dx * dx + dy * dy <= 1.0;
	}

	/**
	 * Conveniência para animação: cria a entidade na posição interpolada entre
	 * {@code origem} e {@code destino} no progresso informado (0..1). O id
	 * estável deve ser mantido pelo chamador entre quadros.
	 *
	 * @param id identificador estável
	 * @param tipo {@code NAVIO} ou {@code NPC}
	 * @param zonaId zona lógica/destino
	 * @param origem posição de mundo inicial
	 * @param destino posição de mundo final
	 * @param progresso progresso da animação (limitado a 0..1)
	 * @param raioMundo raio visual em unidades de mundo
	 * @return entidade renderizada na posição interpolada
	 */
	public static EntidadeRenderizada interpolada(String id, TipoAlvo tipo, String zonaId, Ponto2D origem,
			Ponto2D destino, double progresso, double raioMundo) {
		Objects.requireNonNull(origem, "origem da animação é obrigatória");
		Objects.requireNonNull(destino, "destino da animação é obrigatório");
		return new EntidadeRenderizada(id, tipo, zonaId, origem.interpolar(destino, progresso), raioMundo);
	}

	/**
	 * Cria uma entidade de jogador com o raio padrão de navio.
	 *
	 * @param jogadorId id do jogador
	 * @param zonaId zona lógica
	 * @param posicaoMundo posição renderizada em mundo
	 * @return entidade {@code NAVIO}
	 */
	public static EntidadeRenderizada navio(String jogadorId, String zonaId, Ponto2D posicaoMundo) {
		return new EntidadeRenderizada(jogadorId, TipoAlvo.NAVIO, zonaId, posicaoMundo, RAIO_PADRAO_NAVIO);
	}

	/**
	 * Cria uma entidade NPC com o raio padrão de NPC.
	 *
	 * @param npcId id do NPC
	 * @param zonaId zona lógica
	 * @param posicaoMundo posição renderizada em mundo
	 * @return entidade {@code NPC}
	 */
	public static EntidadeRenderizada npc(String npcId, String zonaId, Ponto2D posicaoMundo) {
		return new EntidadeRenderizada(npcId, TipoAlvo.NPC, zonaId, posicaoMundo, RAIO_PADRAO_NPC);
	}
}
