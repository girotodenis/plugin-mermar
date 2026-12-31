package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.util.Objects;

/**
 * Estado de renderização de uma entidade (navio de jogador ou NPC) para o
 * hit-test: posição já interpolada em coordenadas de mundo (a mesma usada para
 * desenhar o sprite no quadro) e raio visual em unidades de mundo.
 *
 * <p>O módulo não anima nem mantém estado de entidades; o painel Swing do
 * {@code plugin-mermar} calcula a posição do quadro (por exemplo com
 * {@link #interpolada}) e passa a lista de {@code EntidadeRenderizada} ao
 * {@link HitTestIsometrico}, que aplica a transformação inversa da câmera e
 * devolve o alvo clicado/hover.
 *
 * @param id identificador estável da entidade (jogadorId ou npcId)
 * @param tipo tipo do alvo ({@code NAVIO} ou {@code NPC})
 * @param zonaId zona lógica da entidade (pode ser vazia; o hit-test deriva a
 *        zona do layout quando vazia)
 * @param posicaoMundo posição interpolada renderizada em coordenadas de mundo
 * @param raioMundo raio visual de acerto em unidades de mundo (>= 0)
 */
public record EntidadeRenderizada(String id, TipoAlvo tipo, String zonaId, Ponto2D posicaoMundo,
		double raioMundo) {

	/** Raio visual sugerido para navios de jogador (unidades de mundo). */
	public static final double RAIO_PADRAO_NAVIO = 36.0;
	/** Raio visual sugerido para NPCs (unidades de mundo). */
	public static final double RAIO_PADRAO_NPC = 32.0;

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
