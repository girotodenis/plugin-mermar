/**
 * Preparação da partida: baralhos e reservas, mesa inicial e distribuição de
 * capitães (sorteio, lotes, draft e sucessão).
 *
 * <p>Arquitetura: {@link com.dsg.nexusmod.mermar.dominio.preparacao.Baralhos}
 * mantém os montes e descartes de cartas e fichas, consumindo
 * {@code Aleatoriedade} na ordem exata das operações;
 * {@link com.dsg.nexusmod.mermar.dominio.preparacao.MesaInicial} distribui
 * demandas e modificações por porto, mercadores por zona e missões reveladas; e
 * {@link com.dsg.nexusmod.mermar.dominio.preparacao.DraftCapitaes} concentra
 * sorteio direto, lotes de escolha, draft e capitães de reserva/sucessão. O
 * estado mutável é usado internamente por {@code Preparacao} sob o lock da
 * preparação, com consultas retornando cópias imutáveis.</p>
 *
 * <p>Regras principais: cargas recompõem o baralho a partir do descarte quando o
 * monte acaba; eventos usados são marcados para a escolha manual; retiradas de
 * fichas de demanda da reserva são tudo-ou-nada; o draft usa mãos de 3 cartas
 * ({@code TAMANHO_MAO_DRAFT}), alterna o sentido de passagem entre esquerda e
 * direita a cada rodada e envia a última carta restante da mão automaticamente
 * para a reserva do jogador; a escolha de sucessor só existe no modo de lotes.</p>
 */
package com.dsg.nexusmod.mermar.dominio.preparacao;
