package com.dsg.nexusmod.mermar.apresentacao.isometrica;

/**
 * Ouvinte semântico dos cliques no tabuleiro isométrico. Os callbacks são
 * disparados na EDT após o hit-test (prioridade NAVIO/NPC &gt; PORTO &gt; ZONA)
 * e recebem as coordenadas de tela do clique; o {@code plugin-mermar} traduz
 * cada evento nos comandos/menus existentes. Implementações podem sobrescrever
 * apenas os callbacks de interesse (todos têm implementação vazia padrão).
 */
public interface OuvinteTabuleiroIsometrico {

	/** Clique em navio de jogador; {@code jogadorId} é o id estável do dono. */
	default void aoClicarNavio(String jogadorId, int telaX, int telaY) {
	}

	/** Clique em embarcação NPC; {@code npcId} é o id estável do NPC. */
	default void aoClicarNpc(String npcId, int telaX, int telaY) {
	}

	/** Clique em porto canônico {@code P01..P16}. */
	default void aoClicarPorto(String portoId, int telaX, int telaY) {
	}

	/** Clique em zona do mapa {@code Z01..Z17}. */
	default void aoClicarZona(String zonaId, int telaX, int telaY) {
	}

	/** Clique em ponto sem alvo (fora do mundo/letterbox ou área neutra). */
	default void aoClicarFora(int telaX, int telaY) {
	}
}
