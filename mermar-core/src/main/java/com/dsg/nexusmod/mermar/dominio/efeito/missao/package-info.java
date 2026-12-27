/**
 * Estratégias dos efeitos de missão do domínio ({@code TipoCarta.MISSAO}).
 *
 * <p>{@code RegistroEfeitos.PADRAO.missao()} associa os 25 códigos de efeito
 * de carta de missão a estratégias sem estado (enums {@code INSTANCIA} ou as
 * variantes de {@link com.dsg.nexusmod.mermar.dominio.efeito.missao.CartaCorsaria}).
 * As estratégias implementam hooks opcionais de
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao} — validação de
 * reivindicação/porto, progresso, conclusão, sequência de testes, bônus de
 * ataque mercante, ajuste de venda, rastreio, prazo e detalhes privados — e
 * não mantêm estado próprio.</p>
 *
 * <p>Todo o estado (ouro, recompensas, postos comerciais, contadores de
 * eventos, origem de carga, benefícios permanentes e prazos) é lido e alterado
 * pelo agregado por meio de
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao}. As
 * rejeições de regra são criadas por {@code ContextoEfeitoMissao.rejeitar(...)}
 * e lançadas como {@code RegraJogoException}; a ordem das validações e o
 * consumo da atividade de porto/missão pertencem ao agregado.</p>
 *
 * <p>Regras de negócio destacadas:
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.missao.EscoltaReal} aplica
 * recompensa espanhola quando o prazo expira;
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.missao.PostosComerciaisHolandeses}
 * controla portos e postos;
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.missao.OPerito} e
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.missao.ContratadorDeNavio}
 * ajustam vendas por origem/mercadoria;
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.missao.IntimidarEstaleiro}
 * conclui fora do porto e ativa benefício de modificação;
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.missao.DataProibida} suspende
 * recompensa e glória de saque em ataque mercante; e
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.missao.MercadoresFrancesesDevemMorrer}
 * paga bônus por evento até concluir.</p>
 *
 * <p>Fronteira arquitetural: este pacote depende apenas de tipos de domínio
 * puros (missão, nação, perícia, carga etc.) e de
 * {@code ContextoEfeitoMissao}; não importa {@code Partida} nem a camada de
 * apresentação. Cartas marcadas como placeholder no catálogo só produzem
 * efeito quando possuem dados provisórios aplicáveis.</p>
 *
 * @see com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao
 * @see com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao
 * @see com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos
 */
package com.dsg.nexusmod.mermar.dominio.efeito.missao;
