/**
 * SPI de projeção das visões e snapshots consumidos pela borda da aplicação.
 *
 * <p>Arquitetura: o domínio expõe apenas leituras controladas por
 * {@code Tabuleiro.AcessoVisao}, {@code Partida.AcessoVisao} e
 * {@code Preparacao.AcessoVisao}; a montagem de visões públicas, privadas, do
 * jogador, de preparação e de listas JSON (mão/reserva/lotes de draft e capitães
 * de sucessão) é delegada a uma implementação de
 * {@link com.dsg.nexusmod.mermar.dominio.projecao.ProjetorVisoes}.
 * {@link com.dsg.nexusmod.mermar.dominio.projecao.Projecoes} descobre a
 * implementação via {@code ServiceLoader} usando o class loader da própria
 * interface, com inicialização única e thread-safe (double-checked locking com
 * campo {@code volatile}).</p>
 *
 * <p>Regras principais: a visão privada é por jogador e o acesso é validado pelo
 * agregado antes da projeção; sobrecargas tipadas com {@code JogadorId} delegam
 * às assinaturas {@code String} (D-022), preservando compatibilidade do SPI. A
 * ausência de implementação registrada em {@code META-INF/services} causa
 * {@code IllegalStateException} na primeira resolução.</p>
 */
package com.dsg.nexusmod.mermar.dominio.projecao;
