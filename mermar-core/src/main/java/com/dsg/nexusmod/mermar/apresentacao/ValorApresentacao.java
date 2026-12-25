package com.dsg.nexusmod.mermar.apresentacao;

/**
 * Valor neutro de um modelo de apresentação. Não depende de JSON do host,
 * Swing, rede ou PF4J; pode ser consumido por qualquer tecnologia de UI.
 */
public sealed interface ValorApresentacao
		permits ObjetoApresentacao, ListaApresentacao, TextoApresentacao, NumeroApresentacao,
		IndicadorApresentacao, AusenteApresentacao {

	Object toJavaObject();
}
