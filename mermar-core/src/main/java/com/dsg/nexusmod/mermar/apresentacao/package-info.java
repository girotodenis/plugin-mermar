/**
 * Camada de apresentação do Mermar em modelos neutros.
 *
 * <p>Este pacote reúne DTOs e snapshots tipados consumidos por telas e
 * controladores, sem dependência de Swing, JSON do host, rede ou PF4J. A
 * direção de dependência é unidirecional: a apresentação conhece o domínio e a
 * aplicação (somente leitura/conversão), e o domínio não conhece a apresentação
 * nem o XML de recursos. Regras de negócio permanecem no domínio; aqui ficam
 * apenas normalização, cópia defensiva e leitura dos documentos autorizados.</p>
 *
 * <p>Valores são modelados pela hierarquia selada
 * {@link com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao}:
 * {@link com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao},
 * {@link com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao},
 * {@link com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao},
 * {@link com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao},
 * {@link com.dsg.nexusmod.mermar.apresentacao.IndicadorApresentacao} e
 * {@link com.dsg.nexusmod.mermar.apresentacao.AusenteApresentacao}. A conversão
 * de/para o documento neutro do domínio ({@code dominio.json}) preserva a
 * ordem de inserção das chaves e trata valores nulos como ausentes.</p>
 *
 * <p>Snapshots principais:
 * {@link com.dsg.nexusmod.mermar.apresentacao.ModeloPartida} (visão pública,
 * privada e decisão/preparação autorizadas ao próprio jogador),
 * {@link com.dsg.nexusmod.mermar.apresentacao.ModeloSala} (sala e conexão),
 * {@link com.dsg.nexusmod.mermar.apresentacao.ModeloResultado} (resultado
 * tipado de comando/evento),
 * {@link com.dsg.nexusmod.mermar.apresentacao.PreparacaoApresentacao},
 * {@link com.dsg.nexusmod.mermar.apresentacao.DecisaoApresentacao} e
 * {@link com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona} (itens públicos
 * de uma zona). Eventos e controladores ficam nos subpacotes
 * {@code controlador} e {@code evento}.</p>
 */
package com.dsg.nexusmod.mermar.apresentacao;
