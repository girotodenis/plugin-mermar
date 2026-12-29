/**
 * Estratégias dos efeitos de modificação de embarcação ({@code TipoModificacao}).
 *
 * <p>{@link com.dsg.nexusmod.mermar.dominio.efeito.modificacao.RegistroModificacoes}
 * registra os seis tipos com regra própria no domínio:
 * {@code DORMITORIOS_EXTRAS}, {@code VELAS_E_AMARRACOES_AVANCADAS},
 * {@code CASCO_REFORCADO}, {@code PORAO_ESTENDIDO}, {@code PUAS} e
 * {@code ABERTURA_PARA_CANHAO_EXTRA}. Tipos cuja ficha ainda não tem
 * comportamento confirmado no agregado ({@code CANHOES_GIRATORIOS},
 * {@code ARMAS_DE_LONGO_ALCANCE}) não são registrados.</p>
 *
 * <p>Capacidades: {@code AplicacaoNavioModificacao} altera atributos gerais do
 * navio somando 1 ao respectivo valor, saturado no limite de 5
 * ({@code Navio.VALOR_MAXIMO}); {@code CascoReforcado} expõe
 * {@code AbsorcaoImpactoModificacao} (absorve um impacto após a localização)
 * e {@code ReativacaoModificacao} (reativação no porto); {@code Puas} expõe
 * {@code PuasCombateModificacao} (impacto após declaração de fuga, reativada
 * depois do combate). As estratégias são enums sem estado; parâmetros
 * individuais vêm do mapa {@code parametrosModificacao} do catálogo e são
 * lidos por {@code RegrasModificacao.parametroInteiro} com default seguro.
 * O estado de uso do Casco Reforçado é guardado no agregado sob a chave
 * informada por {@code chaveEstadoUsado()}.</p>
 *
 * <p>Fronteira arquitetural: este pacote não importa {@code Partida} nem a
 * camada de apresentação; o agregado consulta o registro e aplica os efeitos
 * sobre {@code Navio}/estado privado.</p>
 *
 * @see com.dsg.nexusmod.mermar.dominio.efeito.modificacao.EstrategiaModificacao
 * @see com.dsg.nexusmod.mermar.dominio.efeito.modificacao.RegistroModificacoes
 * @see com.dsg.nexusmod.mermar.dominio.efeito.modificacao.RegrasModificacao
 */
package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;
