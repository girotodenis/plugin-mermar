package com.dsg.nexusmod.mermar.dominio.efeito.npc;

/**
 * Marca comum das estratégias registradas por {@code CategoriaNpc} em
 * {@link RegistroNpcs}.
 *
 * <p>As implementações são enums singleton sem estado e expõem capacidades
 * específicas por subinterfaces; o agregado obtém a capacidade desejada via
 * {@code RegistroNpcs.PADRAO.capacidade(categoria, Capacidade.class)} e passa
 * {@code ContextoNpc}. Nenhuma estratégia mantém estado nem importa
 * {@code Partida}.</p>
 */
public interface EstrategiaNpc {
}
