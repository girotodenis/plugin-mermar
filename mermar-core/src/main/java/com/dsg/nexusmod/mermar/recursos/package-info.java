/**
 * Infraestrutura de recursos do Mermar: implementação da porta de catálogo e
 * fachada compatível de carga dos XMLs do jogo.
 *
 * <p>{@link com.dsg.nexusmod.mermar.recursos.FonteCatalogoXml} implementa a
 * porta {@code FonteCatalogo} do domínio lendo os arquivos
 * {@code mermar/catalogos/*.xml} do {@code ClassLoader} informado; o domínio
 * conhece apenas o modelo imutável {@code Catalogo} e não depende de XML,
 * parser ou sistema de logging. {@link com.dsg.nexusmod.mermar.recursos.CatalogoXml}
 * é a fachada estática compatível (mantém assinaturas de carga, avisos, ordem
 * de carga, placeholders e erros) e delega todas as chamadas à implementação.</p>
 *
 * <p>Ordem fixa de carga: {@code mapa.xml}, {@code capitaes.xml},
 * {@code navios.xml}, {@code cartas.xml} e {@code fichas.xml} (fichas recebem
 * as mercadorias conhecidas extraídas das cartas). Avisos são entregues ao
 * {@code Consumer<String>} informado; falhas de recurso, estrutura ou
 * validação dos carregadores XML são levantadas como
 * {@link java.lang.IllegalStateException}. Itens ausentes até a quantidade
 * oficial são completados com placeholders identificados
 * ({@code <PREFIXO>-PLACEHOLDER-NN}) e registrados em avisos. O perfil
 * provisório só é aplicado quando explicitamente solicitado por
 * {@code carregarProvisorio}.</p>
 */
package com.dsg.nexusmod.mermar.recursos;
