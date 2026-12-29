/**
 * Erro de domínio tipado e códigos migrados.
 *
 * <p>Arquitetura: {@link com.dsg.nexusmod.mermar.dominio.erro.ErroDominio} combina
 * {@link com.dsg.nexusmod.mermar.dominio.erro.CodigoErro}, mensagem pública e um
 * mapa opcional de contexto de diagnóstico. A tradução para o contrato público
 * existente acontece em {@code paraRegraJogoException()} e no construtor de
 * {@code RegraJogoException}. Cada constante de {@code CodigoErro} reutiliza o
 * valor textual da constante homônima de {@code RegraJogoException}, mantendo
 * estável o código entregue aos consumidores.</p>
 *
 * <p>Regras principais: o contexto é imutável e defensivo (cópia ordenada e não
 * modificável), nunca altera a mensagem pública nem o JSON de erro e serve apenas
 * a diagnóstico/testes; adicionar contexto exige chave não nula e não em branco,
 * e valor nulo remove a chave; códigos ainda não migrados continuam usando as
 * constantes de {@code RegraJogoException}.</p>
 */
package com.dsg.nexusmod.mermar.dominio.erro;
