/**
 * Adaptadores de composição para o catálogo de jogo usados pela camada de
 * aplicação. {@link com.dsg.nexusmod.mermar.aplicacao.catalogo.FonteCatalogoMemoria}
 * implementa a porta {@code dominio.catalogo.FonteCatalogo} inteiramente em
 * memória (sem XML nem {@code ClassLoader}), permitindo testes e montagem
 * determinística sobre dados já validados.
 *
 * <p>Regra: o catálogo devolvido é sempre o mesmo modelo imutável fornecido na
 * construção; avisos de carga configurados são reemitidos a cada leitura por
 * {@code carregar(Consumer)}. Nenhuma validação de regra de jogo acontece aqui.</p>
 */
package com.dsg.nexusmod.mermar.aplicacao.catalogo;
