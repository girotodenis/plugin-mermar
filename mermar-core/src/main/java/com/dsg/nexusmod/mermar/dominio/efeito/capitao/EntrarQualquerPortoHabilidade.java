package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

/**
 * Capacidade de habilidade de capitão permitir aportar em porto proibido
 * mediante teste de perícia.
 */
public interface EntrarQualquerPortoHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Indica se a habilidade está ativa para o parâmetro {@code pericia}
	 * configurado (ausente/em branco ou {@code INFLUENCIA}).
	 *
	 * @param habilidade habilidade do capitão
	 * @return {@code true} quando a habilidade permite o aporte
	 */
	boolean ativa(HabilidadeCapitao habilidade);

	/**
	 * Perícia usada como teste de aporte.
	 *
	 * @param habilidade habilidade com o parâmetro opcional {@code pericia}
	 * @return perícia configurada; padrão {@code INFLUENCIA}
	 * @throws IllegalArgumentException quando o parâmetro {@code pericia} não
	 *         corresponde a um valor de {@code Pericia}
	 */
	Pericia periciaAporte(HabilidadeCapitao habilidade);
}
