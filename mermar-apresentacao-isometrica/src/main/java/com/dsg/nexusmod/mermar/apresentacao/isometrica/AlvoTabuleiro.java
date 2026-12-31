package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.util.Objects;

/**
 * Resultado do hit-test isométrico: tipo e id do alvo, zona associada e
 * coordenada da âncora do alvo já transformada para tela (útil para ancorar
 * menus flutuantes/tooltips).
 *
 * @param tipo tipo do alvo encontrado
 * @param id identificador estável do alvo (jogadorId, npcId, portoId ou zonaId)
 * @param zonaId zona do alvo (para {@code ZONA}, o próprio id; vazia se desconhecida)
 * @param ancoraTela âncora do alvo em pixels de tela no momento do hit-test
 */
public record AlvoTabuleiro(TipoAlvo tipo, String id, String zonaId, Ponto2D ancoraTela) {

	public AlvoTabuleiro {
		Objects.requireNonNull(tipo, "tipo do alvo é obrigatório");
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id do alvo é obrigatório");
		}
		zonaId = zonaId == null ? "" : zonaId.trim();
		Objects.requireNonNull(ancoraTela, "âncora de tela do alvo é obrigatória");
	}

	/** Indica se o alvo é uma entidade animável (navio ou NPC). */
	public boolean ehEntidade() {
		return tipo.ehEntidade();
	}
}
