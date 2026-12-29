/**
 * Modelo JSON neutro e imutável do núcleo do jogo.
 *
 * <p>Arquitetura: {@link com.dsg.nexusmod.mermar.dominio.json.ValorJson} é uma
 * interface selada com seis variantes: objeto
 * ({@link com.dsg.nexusmod.mermar.dominio.json.ObjetoJson}), lista
 * ({@link com.dsg.nexusmod.mermar.dominio.json.ListaJson}), texto, número,
 * booleano e nulo. O domínio não depende do JSON do host; este modelo é usado
 * apenas nas bordas de comandos, resultados, eventos, snapshots e projeções.
 * {@code ObjetoJson} e {@code ListaJson} copiam entradas e valores em estruturas
 * imutáveis (ordem de inserção preservada), garantindo cópias seguras; o nulo
 * explícito é representado por {@link com.dsg.nexusmod.mermar.dominio.json.NuloJson}
 * (singleton {@code INSTANCE}).</p>
 *
 * <p>Regras principais: chaves nulas são rejeitadas; valores nulos viram
 * {@code NuloJson} tanto no builder quanto nos métodos estáticos; acessores
 * tipados ({@code getString}, {@code getNumber}, etc.) devolvem
 * {@code Optional.empty()} quando o tipo não confere, sem lançar;
 * {@code toJavaObject()} devolve estruturas Java imutáveis (mapas/listas não
 * modificáveis) e {@code null} para {@code NuloJson}.</p>
 */
package com.dsg.nexusmod.mermar.dominio.json;
