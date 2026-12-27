/**
 * Portas (interfaces) da camada de aplicação para acesso a uma partida, com
 * capacidades segregadas (ISP): comandos, visão, sala, observação e ciclo de
 * vida. {@link com.dsg.nexusmod.mermar.aplicacao.porta.PortaPartida} compõe
 * todas elas; consumidores que precisam de apenas uma capacidade podem depender
 * da interface menor correspondente.
 *
 * <p>Regra de fronteira: a autoridade permanece no servidor/agregado. O cliente
 * envia intenções tipadas e recebe somente resultados e visões autorizadas para
 * a própria identidade; cada assinatura recebe apenas a visão do seu
 * destinatário. Rejeições de regra trafegam como
 * {@code RegraJogoException}/{@link com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo};
 * falhas de transporte/ciclo de vida usam
 * {@link com.dsg.nexusmod.mermar.aplicacao.porta.FalhaPortaException}.</p>
 *
 * <p>Inclui o adaptador local de teste
 * {@link com.dsg.nexusmod.mermar.aplicacao.porta.AdaptadorPartidaLocal} e o
 * distribuidor de ouvintes
 * {@link com.dsg.nexusmod.mermar.aplicacao.porta.DistribuidorOuvintesPartida},
 * que entregam eventos em ordem por assinatura na thread injetada, isolam
 * falhas e descartam entregas após cancelamento.</p>
 */
package com.dsg.nexusmod.mermar.aplicacao.porta;
