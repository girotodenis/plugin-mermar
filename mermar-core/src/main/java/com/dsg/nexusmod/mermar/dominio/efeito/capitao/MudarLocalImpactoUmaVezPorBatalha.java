package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Habilidade do capitão Felipe de los Reyes
 * ({@code MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA}): permite mudar o local de
 * um impacto recebido em combate naval ({@code usos} padrão 1, mínimo 1).
 *
 * <p>O agregado controla os usos por batalha e a decisão durante o combate; o
 * parâmetro {@code ataqueMercante=false} do catálogo mantém a habilidade fora
 * de ataques mercantes. Estratégia sem estado.</p>
 */
public enum MudarLocalImpactoUmaVezPorBatalha implements MudarLocalImpactoHabilidade {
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
}
