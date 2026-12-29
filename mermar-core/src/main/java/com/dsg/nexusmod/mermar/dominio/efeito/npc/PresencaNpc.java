package com.dsg.nexusmod.mermar.dominio.efeito.npc;

/**
 * Capacidade de NPC bloquear a origem de um novo capitão.
 *
 * <p>Consultada quando um capitão é criado/posicionado no porto de origem: a
 * presença de NPC pirata ativo na zona do porto impede aquela origem.</p>
 */
public interface PresencaNpc extends EstrategiaNpc {

	/**
	 * Indica se a zona informada está bloqueada como origem de capitão.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param zonaId zona do porto de origem do capitão
	 * @return {@code true} quando existe NPC bloqueador ativo na zona
	 */
	boolean bloqueiaOrigemCapitao(ContextoNpc contexto, String zonaId);
}
