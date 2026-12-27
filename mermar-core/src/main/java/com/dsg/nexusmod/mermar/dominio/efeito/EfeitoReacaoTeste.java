package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Pericia;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que reagem a um teste de
 * perícia fora de combate (ex.: Exploração hábil, Acabar com o rum, Observador).
 *
 * <p>O fluxo de testes (Rastrear, ações de porto, etc.) consulta o registro
 * correspondente por esta interface para oferecer a reação depois do teste. A
 * capacidade é sem estado; a reação concreta e a eventual conversão do teste
 * permanecem no orquestrador.</p>
 */
public interface EfeitoReacaoTeste {

	/**
	 * Perícias cujos testes podem receber a reação.
	 *
	 * @return conjunto imutável de perícias reagidas
	 */
	Set<Pericia> periciasReagidas();

	/**
	 * Indica se a reação só se aplica quando o teste falha.
	 *
	 * @return {@code true} quando apenas falhas podem ser reagidas
	 */
	default boolean somenteEmFalha() {
		return true;
	}
}
