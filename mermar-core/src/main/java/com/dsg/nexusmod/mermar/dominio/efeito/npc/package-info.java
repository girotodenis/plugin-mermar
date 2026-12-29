/**
 * Estratégias de comportamento dos NPCs por categoria ({@code NAVAL} e
 * {@code PIRATA}).
 *
 * <p>{@link com.dsg.nexusmod.mermar.dominio.efeito.npc.RegistroNpcs} mapeia
 * cada {@code CategoriaNpc} para um enum sem estado que pode expor várias
 * capacidades: {@code ComportamentoAlvoNpc} (elegibilidade, vetor de
 * prioridade de alvo e valor de rastreio), {@code EncontroRastreioNpc}
 * (condições de rastreio, dois sucessos, rerrolagem em Basse-Terre, consumo de
 * Cores Falsas/Nobres Espanhóis), {@code EmbarcacaoNpc} (conversão para
 * Man-o-War em guerra), {@code DerrotaNpc} (recompensa, prêmio e oportunidade
 * de saque) e {@code PresencaNpc} (bloqueio de origem de capitão por pirata).</p>
 *
 * <p>Regras destacadas: o vetor de prioridade é comparado
 * lexicograficamente em ordem decrescente e empates são resolvidos por
 * aleatoriedade no agregado; NPCs navais podem ficar invisíveis à Marinha em
 * Trinidad ou Tortuga (condições em {@code NavalNpc}); rastreamento por NPC
 * é bloqueado quando há dois ou mais Man-o-War na mesma zona
 * ({@code RegrasNpc.manOWarBloqueiaRastreio}); em Basse-Terre, NPC francês
 * permite rerrolagem de Rastrear; Nobres Espanhóis evitam o encontro com NPC
 * espanhol; Cores Falsas exigem dois sucessos; saque de NPC naval gera até
 * três cartas de carga e descarta cartas conforme os impactos em carga; NPC
 * pirata concede prêmio de 5 ouros (escuna) ou 15 (fragata) para vencedor não
 * pirata.</p>
 *
 * <p>Todo o estado da partida (recompensas, guerra, zonas, ouro, carga,
 * baralho de carga, rumor visível) é acessado por
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.npc.ContextoNpc}. O auxiliar
 * de pacote {@code RegrasNpc} agrupa constantes de zona/NPC e a montagem
 * comum de {@code Saque.Oportunidade}. Fronteira arquitetural: este pacote não
 * importa {@code Partida} nem a camada de apresentação.</p>
 *
 * @see com.dsg.nexusmod.mermar.dominio.efeito.npc.EstrategiaNpc
 * @see com.dsg.nexusmod.mermar.dominio.efeito.npc.ContextoNpc
 * @see com.dsg.nexusmod.mermar.dominio.efeito.npc.RegistroNpcs
 */
package com.dsg.nexusmod.mermar.dominio.efeito.npc;
