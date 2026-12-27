package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

/**
 * Habilidade do capitão Frederico de Silva
 * ({@code DOIS_RUMORES_E_REPETIR_INFLUENCIA}): mantém dois rumores secretos
 * ({@code limiteRumores}, padrão 2, mínimo 1) e repete dados de Influência na
 * obtenção de rumores.
 *
 * <p>A repetição se aplica quando o parâmetro {@code pericia} está ausente,
 * em branco ou é {@code INFLUENCIA}. Estratégia sem estado.</p>
 */
public enum DoisRumoresERepetirInfluencia
		implements LimiteRumoresHabilidade, RepetirInfluenciaRumorHabilidade {
	INSTANCIA;

	/**
	 * Novo limite de rumores secretos: {@code limiteRumores} (padrão 2), no
	 * mínimo 1.
	 *
	 * @param habilidade habilidade com o parâmetro {@code limiteRumores}
	 * @return limite de rumores
	 */
	@Override
	public int limiteRumores(HabilidadeCapitao habilidade) {
		return Math.max(1, habilidade.parametroInteiro("limiteRumores", 2));
	}

	/**
	 * Indica se a repetição vale para a perícia configurada: ausente/em branco
	 * ou {@code INFLUENCIA}.
	 *
	 * @param habilidade habilidade com o parâmetro opcional {@code pericia}
	 * @return {@code true} quando a habilidade se aplica à obtenção de rumor
	 */
	@Override
	public boolean aplica(HabilidadeCapitao habilidade) {
		String pericia = habilidade.parametro("pericia");
		return pericia == null || pericia.isBlank()
				|| Pericia.INFLUENCIA.name().equalsIgnoreCase(pericia.trim());
	}
}
