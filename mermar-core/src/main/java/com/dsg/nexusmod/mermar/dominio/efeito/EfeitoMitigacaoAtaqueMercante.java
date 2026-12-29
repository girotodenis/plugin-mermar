package com.dsg.nexusmod.mermar.dominio.efeito;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que mitigam impactos no
 * ataque mercante com base nas recompensas do jogador (ex.: Presa fácil).
 *
 * <p>O fluxo de ataque mercante consulta o registro de GLORIA por esta
 * interface antes de aplicar dano e usa os sucessos rolados como impactos
 * ignorados. A capacidade é sem estado e apenas informa a regra de rolagem.</p>
 */
public interface EfeitoMitigacaoAtaqueMercante {

	/**
	 * Quantidade máxima de dados de mitigação permitida pela carta.
	 *
	 * @return limite de dados de mitigação
	 */
	int limiteDados();

	/**
	 * Calcula a quantidade de dados de mitigação para o total de recompensas
	 * informado.
	 *
	 * @param recompensas total de recompensas do jogador
	 * @return quantidade de dados a rolar (limitada por {@link #limiteDados()})
	 */
	default int dadosMitigacao(int recompensas) {
		return Math.max(0, Math.min(limiteDados(), recompensas));
	}
}
