package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

/**
 * Habilidade do capitão Alexandre Villon
 * ({@code ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA}): permite aportar em
 * porto proibido mediante teste de perícia ({@code pericia}, padrão
 * {@code INFLUENCIA}).
 *
 * <p>A habilidade só fica ativa quando o parâmetro {@code pericia} está
 * ausente/em branco ou é {@code INFLUENCIA}; para o teste de aporte, o
 * parâmetro é convertido em {@code Pericia} pelo nome. Estratégia sem
 * estado.</p>
 */
public enum EntrarEmQualquerPortoComTesteInfluencia implements EntrarQualquerPortoHabilidade {
	INSTANCIA;

	/**
	 * Indica se a habilidade está ativa com o parâmetro {@code pericia}
	 * ausente/em branco ou igual a {@code INFLUENCIA}.
	 *
	 * @param habilidade habilidade do capitão
	 * @return {@code true} quando permite o aporte
	 */
	@Override
	public boolean ativa(HabilidadeCapitao habilidade) {
		String pericia = habilidade.parametro("pericia");
		return pericia == null || pericia.isBlank()
				|| Pericia.INFLUENCIA.name().equalsIgnoreCase(pericia.trim());
	}

	/**
	 * Perícia do teste de aporte: {@code pericia} (sem diferenciar
	 * maiúsculas) quando presente; caso contrário {@code INFLUENCIA}.
	 *
	 * @param habilidade habilidade com o parâmetro opcional {@code pericia}
	 * @return perícia do teste
	 * @throws IllegalArgumentException quando o parâmetro não é um valor de
	 *         {@code Pericia}
	 */
	@Override
	public Pericia periciaAporte(HabilidadeCapitao habilidade) {
		String periciaParam = habilidade.parametro("pericia");
		Pericia pericia = Pericia.INFLUENCIA;
		if (periciaParam != null && !periciaParam.isBlank()) {
			pericia = Pericia.valueOf(periciaParam.trim().toUpperCase(Locale.ROOT));
		}
		return pericia;
	}
}
