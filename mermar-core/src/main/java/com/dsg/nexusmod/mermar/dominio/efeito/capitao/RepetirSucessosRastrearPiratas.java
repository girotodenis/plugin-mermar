package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;

/**
 * Habilidade do capitão Sikuma ({@code REPETIR_SUCESSOS_RASTREAR_PIRATAS}):
 * obriga um alvo pirata a repetir os dados bem-sucedidos em um teste de
 * Rastrear.
 *
 * <p>Aplica-se somente quando há ao menos um sucesso, o alvo é pirata e o
 * parâmetro {@code pericia} (se presente) é {@code RASTREAR}. O agregado abre
 * a decisão de usar a habilidade na ação de rastreio. Estratégia sem
 * estado.</p>
 */
public enum RepetirSucessosRastrearPiratas implements RastrearPirataHabilidade {
	INSTANCIA;

	/**
	 * Verifica se a habilidade se aplica ao rastreio: alvo informado e pirata,
	 * {@code sucessos > 0} e {@code pericia} ausente/em branco ou
	 * {@code RASTREAR}.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code pericia}
	 * @param alvoId id do alvo rastreado
	 * @param sucessos sucessos obtidos no teste de Rastrear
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
