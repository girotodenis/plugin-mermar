/**
 * Projeções da aplicação: convertem visões autorizadas do domínio em documentos
 * JSON neutros consumidos pela apresentação/transporte, preservando chaves
 * históricos, ordem e ocultação.
 *
 * <p>Divisão de responsabilidades: {@code ProjecaoVisaoPublica} expõe somente
 * estado público (posições/navios ocultos até a revelação da preparação);
 * {@code ProjecaoVisaoPrivada} expõe apenas dados do próprio jogador;
 * {@code ProjecaoVisaoPreparacao} separa pública/privada da preparação; e
 * {@code ProjecaoVisaoJogador} compõe público → privado → preparação no
 * documento final. Projeções auxiliares ({@code ProjecaoTabuleiro},
 * {@code ProjecaoCombatePublico}, {@code ProjecaoAtaqueMercante}) mantêm os
 * aliases de chaves esperados (ex.: {@code mercadoresPorZona} ↔
 * {@code trilhaMercadores}, {@code aguardandoJogador} ↔
 * {@code aguardandoDecisaoDe}).</p>
 *
 * <p>{@link com.dsg.nexusmod.mermar.aplicacao.projecao.ProjetorVisoesAplicacao}
 * é a implementação do SPI {@code dominio.projecao.ProjetorVisoes} registrada
 * via {@code ServiceLoader}; as projeções são sem estado mutável e não
 * decidem regra de negócio, apenas serializam o que a visão autorizada já
 * contém.</p>
 */
package com.dsg.nexusmod.mermar.aplicacao.projecao;
