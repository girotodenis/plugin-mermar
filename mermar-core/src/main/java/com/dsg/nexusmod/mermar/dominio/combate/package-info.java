/**
 * Máquinas de estado do combate do jogo: batalha naval e combate de
 * tripulação/abordagem.
 *
 * <p>Arquitetura: {@link com.dsg.nexusmod.mermar.dominio.combate.MaquinaCombateNaval}
 * conduz as etapas da batalha naval sobre o holder mutável
 * {@link com.dsg.nexusmod.mermar.dominio.combate.EstadoCombateNaval}, consultando e
 * aplicando efeitos externos por
 * {@link com.dsg.nexusmod.mermar.dominio.combate.AmbienteCombateNaval} e devolvendo
 * pedidos de decisão tipados por
 * {@link com.dsg.nexusmod.mermar.dominio.combate.PassoCombate}. O combate de
 * tripulação executa rodadas síncronas de Liderança em
 * {@link com.dsg.nexusmod.mermar.dominio.combate.MaquinaCombateTripulacao} sobre
 * {@link com.dsg.nexusmod.mermar.dominio.combate.EstadoCombateTripulacao}. As
 * consequências globais (eventos, dano, abertura de decisões e encerramento)
 * permanecem no agregado {@code Partida}.</p>
 *
 * <p>Regras principais: as etapas seguem
 * {@link com.dsg.nexusmod.mermar.dominio.combate.EtapaCombate} (declaração, puas,
 * navegação, glória de navegação, ganchos, resolução, evitar impacto, arma
 * especial, impactos e pós-impactos); impactos entram numa fila de
 * {@link com.dsg.nexusmod.mermar.dominio.combate.ImpactoPendente} com precedência
 * de local alterado por habilidade, redirecionamento por arma especial e escolha
 * do alvo; casco reforçado absorve um impacto por vez e a abordagem vence a
 * batalha naval e pode iniciar o combate de tripulação. O estado mutável é
 * manipulado sempre sob o lock de {@code Partida}.</p>
 */
package com.dsg.nexusmod.mermar.dominio.combate;
