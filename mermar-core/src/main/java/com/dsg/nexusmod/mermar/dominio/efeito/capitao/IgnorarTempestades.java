package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

/**
 * Habilidade do capitão Christian Marquis ({@code IGNORAR_TEMPESTADES}):
 * ignora os efeitos de {@code EfeitoCarta.TEMPESTADE}.
 *
 * <p>Estratégia sem estado e sem parâmetros; o agregado consulta a presença
 * de {@link IgnorarTempestadesHabilidade} para dispensar redução de ação e
 * impactos causados por tempestade.</p>
 */
public enum IgnorarTempestades implements IgnorarTempestadesHabilidade {
	INSTANCIA;
}
