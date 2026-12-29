/**
 * Casos de uso da aplicação separados por área de jogo (criação, estado,
 * preparação/draft/sucessão, decisões, turno/movimento, cartas de glória,
 * porto/comércio/estaleiro/rumores/missões, combate e consultas de visão).
 *
 * <p>Os casos de uso são fachadas finas e sem estado mutável: montam a
 * {@link com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo} e delegam ao executor
 * único {@link com.dsg.nexusmod.mermar.aplicacao.caso.CasoUsoComandosPartida},
 * que entrega o comando tipado à fronteira de
 * {@link com.dsg.nexusmod.mermar.dominio.Partida}. Toda validação de
 * identidade, sequência/ordem, idempotência, permissão de turno e regra de
 * negócio permanece no agregado — nunca duplicada aqui.</p>
 *
 * <p>As sobrecargas tipadas (D-022) aceitam Value Objects
 * ({@code JogadorId}, {@code ZonaId}, {@code CartaId} etc.) e delegam à
 * variante String sem alterar comportamento. Nenhuma classe deste pacote é
 * thread-safe por conta própria: a serialização vem do monitor intrínseco da
 * partida.</p>
 */
package com.dsg.nexusmod.mermar.aplicacao.caso;
