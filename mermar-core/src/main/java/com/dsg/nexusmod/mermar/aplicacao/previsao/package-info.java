/**
 * Previsões de disponibilidade, custo e pré-condições de operações de jogo
 * (porto, comércio, estaleiro, combate, rumor e missão). Objetivo: habilitar
 * controles de interface e explicar bloqueios com códigos estáveis, sem mutar
 * o estado da partida.
 *
 * <p>Regra arquitetural: as previsões reutilizam as mesmas regras
 * autoritativas do domínio (ex.: {@code RegrasComercioPorto},
 * {@code RegrasEstaleiro}, {@code RegrasRumor}, {@code Combate}) e nunca
 * substituem a validação final feita pelo agregado. Resultados adotam
 * {@link com.dsg.nexusmod.mermar.aplicacao.previsao.Disponibilidade} (código +
 * motivo) e entradas neutras como
 * {@link com.dsg.nexusmod.mermar.aplicacao.previsao.ContextoOperacaoPorto},
 * derivadas apenas de visões já autorizadas.</p>
 */
package com.dsg.nexusmod.mermar.aplicacao.previsao;
