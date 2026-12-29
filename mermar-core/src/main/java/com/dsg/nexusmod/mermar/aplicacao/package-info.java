/**
 * Camada de aplicação do jogo Mermar: orquestra casos de uso sobre o agregado
 * {@link com.dsg.nexusmod.mermar.dominio.Partida} sem conter regras de domínio.
 *
 * <p>Papéis principais:
 * <ul>
 *   <li>{@link com.dsg.nexusmod.mermar.aplicacao.ServicoPartida}: fachada
 *   autoritativa usada por servidor, adaptador local e política automática.</li>
 *   <li>{@link com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo}: linguagem de
 *   intenções tipadas criada a partir de documentos JSON compatíveis.</li>
 *   <li>{@link com.dsg.nexusmod.mermar.aplicacao.CodecComandoJogo}: conversão
 *   na borda entre protocolo legado e intenções tipadas, preservando aliases.</li>
 *   <li>{@link com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo}: envelope
 *   tipado de resultado (aplicado/duplicado/sequência/payload).</li>
 *   <li>{@link com.dsg.nexusmod.mermar.aplicacao.PoliticaJogadorAutomatico}:
 *   jogadores passivos do modo teste que só produzem intenções.</li>
 * </ul>
 *
 * <p>Subpacotes: {@code caso} (casos de uso por área delegando ao agregado),
 * {@code porta} (capacidades segregadas da porta de partida e distribuição de
 * ouvintes), {@code projecao} (serialização pública/privada/preparação via
 * SPI), {@code fluxo} (máquina neutra de etapas de apresentação),
 * {@code previsao} (disponibilidade/pré-condições sem mutar o jogo),
 * {@code rota} (coordenação assíncrona de movimento por trechos) e
 * {@code catalogo} (fonte em memória do catálogo).</p>
 *
 * <p>Regras transversais: nenhuma regra é decidida fora do agregado; identidade
 * do jogador e ordem/unicidade de sequência são sempre validadas em
 * {@code Partida}; visões respeitam o sigilo (pública + privada apenas do
 * próprio jogador); e as sobrecargas tipadas (D-022) apenas convertem Value
 * Objects sem alterar comportamento.</p>
 */
package com.dsg.nexusmod.mermar.aplicacao;
