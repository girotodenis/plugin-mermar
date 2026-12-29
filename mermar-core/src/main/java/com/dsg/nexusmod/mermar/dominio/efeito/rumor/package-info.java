/**
 * Estratégias da família RUMOR, uma enumeração singleton por código de efeito.
 *
 * <h2>Contrato</h2>
 * <p>Cada estratégia implementa
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.EfeitoRumor}:
 * {@code aplicar} executa o efeito imediato de um rumor verdadeiro e
 * {@code aplicarEscolha} conclui efeitos com decisão pendente. As estratégias
 * são sem estado e só interagem com o jogo por
 * {@link com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor}. O
 * registro {@link com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos#rumor()}
 * associa cada código {@link com.dsg.nexusmod.mermar.dominio.EfeitoCarta} à sua
 * estratégia.</p>
 *
 * <h2>Regras de negócio principais</h2>
 * <ul>
 *   <li><b>Rumor secreto x visível:</b> rumores secretos ficam na mão do
 *   jogador até serem investigados; rumores visíveis (efeitos permanentes de
 *   carta mantida) ficam registrados por código e podem ser consultados ou
 *   consumidos pelo fluxo de jogo. Rumor com {@code permiteOutroRumor} é
 *   mantido visível; os demais são adicionados ao segredo, respeitando
 *   {@code limiteRumores}.</li>
 *   <li><b>Destino da carta:</b> quando a estratégia decide manter ou descartar
 *   a carta do rumor (ex.: opções de escolha), informa o destino via
 *   {@code atualizarDestinoCartaRumor(cartaMantida, cartaDescartada)}.</li>
 *   <li><b>Escolhas:</b> estratégias com decisão solicitam a janela por
 *   {@code solicitarEscolhaRumor} e retornam {@code escolhaPendente = true};
 *   a continuação chega em {@code aplicarEscolha} com a opção escolhida e os
 *   dados salvos na decisão.</li>
 *   <li><b>Recompensa automática:</b> em regra, o ouro de
 *   {@code Rumor.recompensaOuro()} é creditado pelo fluxo de resolução de
 *   investigação, exceto para ILHA_DO_TESOURO e TESOURO_INDIANO, que só
 *   concedem ouro na vitória do combate de tripulação. O campo
 *   {@code ouroRecebido} do resultado reporta o ouro concedido pela própria
 *   estratégia.</li>
 *   <li><b>Placeholders e não-op:</b> estratégias como
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.RumorSemEfeito},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.Abandonado},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.AlanMacCall},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.CavernasCosteiras},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.DonaldoDozeBolsos},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.NavioFantasma},
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.UmEmpregadorDesesperado}
 *   e {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.VisitaAoMarques} não
 *   alteram estado na aplicação: apenas descrevem um efeito passivo verificado
 *   por outros fluxos do jogo com base na carta visível.</li>
 *   <li><b>Apoio compartilhado:</b>
 *   {@link com.dsg.nexusmod.mermar.dominio.efeito.rumor.RumorApoio} concentra
 *   concessão de ouro, saque de rumor do baralho e entrega de rumor com
 *   decisão entre secreto e visível.</li>
 * </ul>
 */
package com.dsg.nexusmod.mermar.dominio.efeito.rumor;
