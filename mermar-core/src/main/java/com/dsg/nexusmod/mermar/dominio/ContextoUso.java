package com.dsg.nexusmod.mermar.dominio;

/** Janela em que uma carta de glória ou efeito pode ser declarado. */
public enum ContextoUso {
	/** Fora de qualquer combate. */
	FORA_COMBATE,
	/** Durante o combate naval (manobras/tiros). */
	COMBATE_NAVAL,
	/** Durante o combate de tripulação (abordagem). */
	COMBATE_TRIPULACAO,
	/** Durante um ataque a mercante. */
	ATAQUE_MERCANTE
}
