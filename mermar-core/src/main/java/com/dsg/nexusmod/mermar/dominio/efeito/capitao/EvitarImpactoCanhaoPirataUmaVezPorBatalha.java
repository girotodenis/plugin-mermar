package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Habilidade do capitão Machiel van Riebeeck
 * ({@code EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA}): evita um impacto
 * de canhão causado por pirata antes de definir os locais atingidos
 * ({@code usos} padrão 1, mínimo 1).
 *
 * <p>O parâmetro {@code origem}, quando presente, precisa ser
 * {@code pirata}; a elegibilidade final também exige que o oponente seja
 * pirata. O agregado controla os usos por batalha. Estratégia sem estado.</p>
 */
public enum EvitarImpactoCanhaoPirataUmaVezPorBatalha implements EvitarImpactoCanhaoPirataHabilidade {
	INSTANCIA;

	/**
	 * Número de usos por batalha: {@code usos} (padrão 1), no mínimo 1.
	 *
	 * @param habilidade habilidade com o parâmetro {@code usos}
	 * @return usos permitidos por batalha
	 */
	@Override
	public int usosPorBatalha(HabilidadeCapitao habilidade) {
		return Math.max(1, habilidade.parametroInteiro("usos", 1));
	}

	/**
	 * Indica se o impacto do oponente pode ser evitado: {@code origem} ausente
	 * ou igual a {@code pirata} (sem diferenciar maiúsculas) e oponente pirata.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code origem}
	 * @param oponenteId id do oponente do combate
	 * @return {@code true} quando a habilidade se aplica ao oponente
	 */
	@Override
	public boolean podeEvitar(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade,
			String oponenteId) {
		String origem = habilidade.parametro("origem");
		if (origem != null && !"pirata".equalsIgnoreCase(origem)) {
			return false;
		}
		return contexto.alvoEhPirata(oponenteId);
	}
}
