package com.dsg.nexusmod.mermar.apresentacao.isometrica;

/**
 * Falha ao ler ou validar o layout isométrico (JSON malformado, geometria
 * inválida, IDs duplicados/desconhecidos ou divergência em relação ao
 * {@code mapa.xml}). Estende {@link IllegalArgumentException} para que
 * consumidores possam tratar falhas de entrada como erro de argumento.
 */
public final class LayoutIsometricoException extends IllegalArgumentException {

	private static final long serialVersionUID = 1L;

	/**
	 * Cria a exceção com a mensagem informada.
	 *
	 * @param mensagem descrição da falha de layout
	 */
	public LayoutIsometricoException(String mensagem) {
		super(mensagem);
	}

	/**
	 * Cria a exceção preservando a causa.
	 *
	 * @param mensagem descrição da falha de layout
	 * @param causa causa original
	 */
	public LayoutIsometricoException(String mensagem, Throwable causa) {
		super(mensagem, causa);
	}
}
