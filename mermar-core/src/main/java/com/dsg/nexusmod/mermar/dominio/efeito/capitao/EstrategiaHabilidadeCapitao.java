package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

/**
 * Marca comum das estratégias sem estado registradas por código de
 * {@code HabilidadeCapitao} em {@link RegistroHabilidadesCapitao}.
 *
 * <p>As implementações são enums singleton e expõem capacidades específicas
 * por subinterfaces deste marcador. O agregado consulta a capacidade desejada
 * com {@code RegistroHabilidadesCapitao.PADRAO.capacidade(codigo, Tipo.class)}
 * e passa {@code ContextoHabilidadeCapitao} para ler ou alterar o estado da
 * partida. Nenhuma estratégia mantém estado próprio nem importa
 * {@code Partida}.</p>
 */
public interface EstrategiaHabilidadeCapitao {
}
