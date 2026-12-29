package com.dsg.nexusmod.mermar.apresentacao;

/**
 * Indicador booleano neutro de um modelo de apresentação, usado para flags e
 * confirmações do documento.
 *
 * @param value valor booleano exibido/consumido pela tela
 */
public record IndicadorApresentacao(boolean value) implements ValorApresentacao {

	/**
	 * @return o valor booleano como {@link Boolean}
	 */
	@Override
	public Object toJavaObject() {
		return value;
	}
}
