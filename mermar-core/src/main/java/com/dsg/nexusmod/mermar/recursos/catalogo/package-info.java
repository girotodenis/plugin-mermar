/**
 * Carregadores XML de cada agregado do catálogo e utilidades compartilhadas de
 * leitura segura.
 *
 * <p>Cada carregador público é uma fachada de arquivo:
 * {@link com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorMapaXml}
 * ({@code mapa.xml}),
 * {@link com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorCapitaesXml}
 * ({@code capitaes.xml}),
 * {@link com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorNaviosXml}
 * ({@code navios.xml}),
 * {@link com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorCartasXml}
 * ({@code cartas.xml}) e
 * {@link com.dsg.nexusmod.mermar.recursos.catalogo.CarregadorFichasXml}
 * ({@code fichas.xml}). {@code XmlCatalogo}, com visibilidade de pacote,
 * concentra a abertura segura pelo ClassLoader, o parser DOM sem
 * DOCTYPE/entidades externas/XInclude/expansão de entidades e as validações
 * comuns.</p>
 *
 * <p>Regras comuns: a raiz dos arquivos é {@code <catalogo>}; ids de itens são
 * únicos por arquivo; itens não marcados com {@code data-placeholder="true"}
 * exigem atributo {@code fonte}; cada família declara
 * {@code quantidade-oficial} e itens faltantes são completados com
 * placeholders gerados e avisados ao {@code Consumer<String>}. Ids duplicados,
 * quantidades excedentes, enums ou números inválidos falham com
 * {@link java.lang.IllegalStateException}. Os carregadores devolvem
 * {@code Resultado} com a quantidade oficial e os índices derivados quando
 * aplicável; o domínio permanece independente desta infraestrutura XML.</p>
 */
package com.dsg.nexusmod.mermar.recursos.catalogo;
