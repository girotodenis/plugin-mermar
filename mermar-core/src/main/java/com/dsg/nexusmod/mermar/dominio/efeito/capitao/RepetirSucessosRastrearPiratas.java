package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

/**
 * Habilidade do capitão Sikuma ({@code REPETIR_SUCESSOS_RASTREAR_PIRATAS}):
 * obriga um NPC pirata a repetir os dados bem-sucedidos do próprio teste de
 * Rastrear.
 *
 * <p>Aplica-se somente quando o NPC que realiza o teste é da categoria
 * {@code PIRATA}, há ao menos um sucesso e o parâmetro {@code pericia} (se
 * presente) é {@code RASTREAR}. O dono da habilidade decide se o pirata repete
 * os dados bem-sucedidos uma vez por teste. Estratégia sem estado.</p>
 */
public enum RepetirSucessosRastrearPiratas implements RastrearPirataHabilidade {
	INSTANCIA;

	/**
	 * Verifica se a habilidade se aplica ao teste de Rastrear do NPC pirata:
	 * alvo pirata, {@code sucessos > 0} e {@code pericia} ausente/em branco ou
	 * {@code RASTREAR}.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code pericia}
	 * @param alvoId id do NPC pirata que realizou o teste de Rastrear
	 * @param sucessos sucessos obtidos no teste de Rastrear do pirata
	 * @return {@code true} quando a habilidade pode ser oferecida
	 */
	@Override
	public boolean aplica(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String alvoId,
			int sucessos) {
		if (alvoId == null || sucessos <= 0 || !contexto.alvoEhPirata(alvoId)) {
			return false;
		}
		String pericia = habilidade.parametro("pericia");
		if (pericia != null && !pericia.isBlank()
				&& !Pericia.RASTREAR.name().equalsIgnoreCase(pericia.trim())) {
			return false;
		}
		return true;
	}
}
