/**
 * Estratégias de resolução das cartas GLÓRIA e das capacidades passivas
 * associadas.
 *
 * <h2>Arquitetura</h2>
 * <ul>
 *   <li>{@link com.dsg.nexusmod.mermar.dominio.efeito.gloria.EfeitoGloria} é o
 *       contrato comum: estratégias são enums sem estado com instância única
 *       ({@code INSTANCIA}) registradas por código de efeito em
 *       {@code RegistroEfeitos.PADRAO.gloria()}.</li>
 *   <li>A resolução recebe
 *       {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria},
 *       que concentra leitura e mutação do agregado partida (ouro, recompensas,
 *       cargas, rumores, especialistas, NPCs, etc.), e devolve
 *       {@link com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria} com
 *       {@code escolhaPendente}, detalhe e {@code extra} JSON de auditoria.</li>
 *   <li>Estratégias que exigem decisão do jogador abrem a escolha com
 *       {@code solicitarEscolhaGloria} (decisão {@code GLORIA_EFEITO_n}) e
 *       concluem em {@code aplicarEscolha}.</li>
 *   <li>Capacidades passivas e gatilhos são declarados por interfaces
 *       adicionais: {@code EfeitoCombate} (rerrolagem/condição de combate) e
 *       {@code EfeitoAtaqueMercante} (cancelamento de impacto ou fuga na janela
 *       de ícones do ataque mercante). Flags de longo prazo (sobrevivente,
 *       neblina, exploração hábil, navio com história, acumular em qualquer
 *       porto, bônus de contrabando) são gravadas pelo contexto para consumo
 *       pelo fluxo da partida.</li>
 * </ul>
 *
 * <h2>Regras de negócio principais</h2>
 * <ul>
 *   <li>Testes de perícia usados por cartas de glória registram contexto
 *       {@code CARTA_GLORIA}; testes de resistência do alvo registram
 *       {@code CARTA_GLORIA_RESISTENCIA}.</li>
 *   <li>Cartas que convertem falha em sucesso em uso direto (
 *       {@code ACABAR_COM_O_RUM}, {@code AMIZADE_CONVENIENTE}) reescrevem o
 *       último teste via {@code forcarSucessoUltimoTeste}; {@code EXPLORACAO_HABIL}
 *       reage a uma falha de Rastrear pela capacidade
 *       {@code EfeitoReacaoTeste}, sem nova rolagem.</li>
 *   <li>Cartas de especialista não são efeitos de glória executáveis: são
 *       contratadas em ação de porto, e {@code APRENDIZ_ADEPTO} rejeita repetir
 *       carta de especialista ou a própria {@code APRENDIZ_ADEPTO}.</li>
 *   <li>Recompensas adicionadas por glória usam motivos
 *       {@code GLORIA_FALSAS_ACUSACOES}, {@code GLORIA_TRAMAR} e
 *       {@code GLORIA_VITIMA_DE_INFLUENCIA}; recompensas respeitam os limites
 *       do agregado.</li>
 *   <li>Pedido de escolha, débitos de ouro no porto e movimentação de NPCs
 *       incrementam/alteram o estado via contexto; estratégias não guardam
 *       estado próprio.</li>
 * </ul>
 *
 * @see com.dsg.nexusmod.mermar.dominio.efeito.gloria.EfeitoGloria
 * @see com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria
 * @see com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria
 */
package com.dsg.nexusmod.mermar.dominio.efeito.gloria;
