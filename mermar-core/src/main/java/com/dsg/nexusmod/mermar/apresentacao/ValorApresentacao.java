package com.dsg.nexusmod.mermar.apresentacao;

/**
 * Valor neutro de um modelo de apresentação. Não depende de JSON do host,
 * Swing, rede ou PF4J; pode ser consumido por qualquer tecnologia de UI.
 */
public sealed interface ValorApresentacao
		permits ObjetoApresentacao, ListaApresentacao, TextoApresentacao, NumeroApresentacao,
		IndicadorApresentacao, AusenteApresentacao {

	/**
	 * Converte o valor para Java puro sem tipos do host: {@code String},
	 * {@link java.math.BigDecimal}, {@link Boolean}, listas/mapas não
	 * modificáveis ou {@code null} para valor ausente. A ordem de inserção de
	 * mapas e listas é preservada.
	 *
	 * @return representação Java neutra do valor
	 */
	Object toJavaObject();
}
