package com.dsg.nexusmod.mermar.apresentacao;

/**
 * Valor ausente do modelo de apresentação, equivalente a {@code null} no
 * documento neutro. Substitui nulos em objetos e listas, preservando a posição
 * de itens ausentes sem expor referências nulas aos consumidores.
 */
public record AusenteApresentacao() implements ValorApresentacao {

	/** Instância única usada como sentinela de ausência. */
	public static final AusenteApresentacao INSTANCE = new AusenteApresentacao();

	/**
	 * @return sempre {@code null}, mantendo a semântica de ausência ao converter
	 *         para Java puro
	 */
	@Override
	public Object toJavaObject() {
		return null;
	}
}
