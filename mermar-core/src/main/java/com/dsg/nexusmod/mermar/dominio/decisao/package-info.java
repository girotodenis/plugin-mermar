/**
 * Decisões tipadas do agregado: o que abrir, como validar a escolha e o que
 * fazer depois de resolvê-la.
 *
 * <p>Arquitetura: cada decisão pendente é descrita por
 * {@link com.dsg.nexusmod.mermar.dominio.decisao.SolicitacaoDecisao}, que combina
 * a decisão serializável ({@code Partida.DecisaoPendente}), a
 * {@link com.dsg.nexusmod.mermar.dominio.decisao.ContinuacaoDecisao} (dados
 * imutáveis para continuar o fluxo após a escolha), o
 * {@link com.dsg.nexusmod.mermar.dominio.decisao.ValidadorDecisao} (regras sobre
 * a opção escolhida, aplicadas antes de limpar a decisão pendente) e o
 * {@link com.dsg.nexusmod.mermar.dominio.decisao.AposResolver} (comportamento pós
 * resolução quando nada novo foi aberto e a partida não encerrou).</p>
 *
 * <p>Regras principais: as três são interfaces seladas e todas as variantes
 * copiam coleções (listas imutáveis), rejeitam campos obrigatórios nulos e
 * índices negativos quando aplicáveis. As variantes {@code Legada} existem apenas
 * para compatibilidade com o contrato externo {@code GanchosPartida} baseado em
 * {@code JanelaSuspensao}; nenhum fluxo interno novo deve usá-las.</p>
 */
package com.dsg.nexusmod.mermar.dominio.decisao;
