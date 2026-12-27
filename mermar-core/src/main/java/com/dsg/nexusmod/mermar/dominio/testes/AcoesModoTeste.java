package com.dsg.nexusmod.mermar.dominio.testes;

/**
 * Nomes canônicos das ações exclusivas do modo teste. {@code Partida} mantém
 * as constantes públicas históricas apontando para estes valores.
 */
public final class AcoesModoTeste {

	/** Escolha manual do evento da rodada (exclusiva do anfitrião). */
	public static final String ESCOLHER_EVENTO = "ESCOLHER_EVENTO";
	/** Adição manual de uma carta de missão, glória ou rumor ao inventário. */
	public static final String ADICIONAR_CARTA_TESTE = "ADICIONAR_CARTA_TESTE";
	/** Adição manual de ouro ou carta de carga ao inventário. */
	public static final String ADICIONAR_RECURSO_TESTE = "ADICIONAR_RECURSO_TESTE";

	private AcoesModoTeste() {
	}
}
