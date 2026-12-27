/**
 * Estratégias das habilidades especiais de capitão.
 *
 * <p>{@link com.dsg.nexusmod.mermar.dominio.efeito.capitao.RegistroHabilidadesCapitao}
 * indexa por código de {@code HabilidadeCapitao} as 16 estratégias sem estado
 * com efeito provisório implementado ({@code MODIFICACOES_POR_UM_OURO} a
 * {@code PEGAR_CARTAS_GLORIA_DESCARTADAS}). Cada estratégia implementa uma ou
 * mais interfaces de capacidade consumidas pelo agregado via
 * {@code RegistroHabilidadesCapitao.PADRAO.capacidade(codigo, Tipo.class)}:
 * custo de modificação, carga extra/munições iniciais, reparo gratuito em
 * porto, ouro enterrado em portos adicionais, dado adicional de Navegação,
 * usos de combate por batalha, limite de cartas de glória/rumores, rastreio
 * de piratas, controle de navio espanhol, entrada em porto com teste,
 * compra/carga extra em porto e recolha de cartas de glória descartadas.</p>
 *
 * <p>Os parâmetros vêm de {@code HabilidadeCapitao.parametros} (mapa de
 * strings do catálogo) e são lidos com defaults seguros; valores numéricos
 * usados como quantidades são limitados a zero quando negativos, e usos de
 * combate são no mínimo 1. Uma habilidade só é aplicada provisoriamente quando
 * {@code HabilidadeCapitao.efeitoProvisorioAplicavel()} é verdadeiro (código
 * implementado e parâmetros obrigatórios presentes); habilidades com
 * {@code confirmacao-pendente} permanecem bloqueadas. O estado mutável da
 * partida (armas, usos por batalha, ouro, portos, recompensas) é sempre
 * acessado por
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.capitao.ContextoHabilidadeCapitao}.</p>
 *
 * <p>Fronteira arquitetural: as estratégias são singletons stateless e não
 * importam {@code Partida} nem a camada de apresentação; o adaptador do
 * agregado implementa {@code ContextoHabilidadeCapitao}. O auxiliar
 * {@code ParametrosHabilidadeCapitao} concentra a leitura de nação e a
 * checagem de porto por nação.</p>
 *
 * @see com.dsg.nexusmod.mermar.dominio.efeito.capitao.EstrategiaHabilidadeCapitao
 * @see com.dsg.nexusmod.mermar.dominio.efeito.capitao.ContextoHabilidadeCapitao
 * @see com.dsg.nexusmod.mermar.dominio.efeito.capitao.RegistroHabilidadesCapitao
 */
package com.dsg.nexusmod.mermar.dominio.efeito.capitao;
