# Plano: fim de jogo, meta configuravel e reembaralhamento de eventos

## Objetivo

Planejar a alteracao completa de:

1. uma tela de fim de partida exibida para todos os jogadores;
2. uma configuracao global da quantidade de glorias necessarias para declarar vitoria;
3. uma configuracao global que permite reembaralhar o baralho de eventos quando ele acabar, em vez de encerrar a partida.

Este documento e apenas um plano. Nenhuma implementacao deve ser feita nesta etapa.

## Requisitos confirmados

- O jogo termina quando um jogador atinge a meta configurada de pontos de gloria.
- A meta padrao passa a ser **10 glorias/pontos de gloria**, preservando o ouro enterrado como pontos secretos no desempate.
- A tela final deve aparecer para todos os jogadores conectados.
- A tela final deve informar:
  - vencedor ou vencedores conjuntos;
  - condicao e detalhe do encerramento;
  - pontuacao de todos os jogadores;
  - gloria publica;
  - ouro enterrado;
  - pontos secretos;
  - pontos totais;
  - meta utilizada;
- O resumo de glorias deve mostrar, para cada jogador, as glorias que obteve e a causa de cada uma:
  - motivo humano, como combate vencido, missao concluida, rumor verdadeiro ou saque mercante;
  - quantidade acumulada no momento da gloria;
  - se a gloria concedeu carta de gloria.
- Configuracao global: **Quantidade de glorias para finalizar o jogo**, chave sugerida `partida.metaGloria`, padrao `10`, valida entre valores positivos.
- Configuracao global: **Rebaralhar eventos**, chave sugerida `partida.rebaralharEventos`, booleano, padrao `false`.
- Com rebaralhamento desativado, o comportamento atual permanece: falta de evento no inicio da rodada encerra a partida por `SEM_CARTA_EVENTO`.
- Com rebaralhamento ativado, falta de evento no inicio da rodada:
  - recompoe o monte de eventos a partir do descarte;
  - embaralha a nova pilha;
  - compra uma carta;
  - continua a partida normalmente;
  - nao registra encerramento por falta de evento.

## Estado atual relevante

### Dominio

- [DeclaracaoVitoria.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/DeclaracaoVitoria.java) ja calcula elegibilidade e desempates.
- [OuroEnterrado.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/OuroEnterrado.java) ja define o padrao existente de 10 pontos.
- [Partida.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/Partida.java) ja possui:
  - `metaVitoria`, padrao 10;
  - `definirMetaVitoria(int)`;
  - `ResultadoPartida`;
  - pontuacao final de todos os jogadores;
  - registros de glorias por jogador;
  - encerramento imediato por ausencia de evento.
- [EncerramentoImediato.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/EncerramentoImediato.java) ja resolve encerramento e desempates.
- [Preparacao.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/Preparacao.java) conhece o descarte de eventos.
- [Baralhos.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/preparacao/Baralhos.java) possui descarte e compra, mas a compra de evento nao recompõe o descarte.

### Projecao

- [ProjecaoVisaoPublica.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/aplicacao/projecao/ProjecaoVisaoPublica.java) ja projeta:
  - `estado`;
  - `resultado`;
  - `vencedores`;
  - `pontuacoes`;
  - `gloriaCausas`;
  - motivos de encerramento.
- A tela ainda nao centraliza esse resultado em uma etapa dedicada.

### Fluxo da interface

- [EtapaFluxo.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/aplicacao/fluxo/EtapaFluxo.java) ja possui `ENCERRADA`.
- [CoordenadorFluxoJogo.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/aplicacao/fluxo/CoordenadorFluxoJogo.java) ja detecta encerramento e solicita efeito de encerramento.
- [MermarTelaController.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarTelaController.java) nao possui tela dedicada de fim de partida.
- [MermarSettingsContributor.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarSettingsContributor.java) ja concentra as configuracoes globais.

## Fase 1: configuracoes globais

### Configuracao da meta

Adicionar em [MermarSettingsContributor.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarSettingsContributor.java):

- chave `partida.metaGloria`;
- rotulo sugerido `Quantidade de glorias para finalizar o jogo`;
- tipo texto ou numerico suportado pelo host;
- padrao `10`.

Adicionar em [MermarEstadoJogo.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarEstadoJogo.java):

- leitura sem cache da configuracao no momento da criacao da partida;
- fallback seguro para `10`;
- rejeicao de valor menor que 1;
- log ou erro claro para valor nao numerico.

### Configuracao de reembaralhamento

Adicionar em [MermarSettingsContributor.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarSettingsContributor.java):

- chave `partida.rebaralharEventos`;
- rotulo sugerido `Rebaralhar eventos`;
- tipo booleano;
- padrao `false`.

Adicionar leitura equivalente em [MermarEstadoJogo.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarEstadoJogo.java):

- fallback seguro para `false`;
- invalidacao como `false`;
- leitura no momento da criacao da partida.

## Fase 2: propagacao da configuracao ao servidor

As opcoes sao configuracoes globais do anfitriao. A partida criada no servidor deve receber:

- meta de vitoria;
- permissao de reembaralhamento.

Pontos a alterar no fluxo de criacao da sala/partida:

- [MermarSalaController.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarSalaController.java);
- [SalaPanel.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/SalaPanel.java);
- [ControladorSala.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/ControladorSala.java);
- [ServidorPartida.java](../../../mermar-rede-adapter/src/main/java/com/dsg/nexusmod/mermar/rede/ServidorPartida.java);
- [SessaoRede.java](../../../mermar-rede-adapter/src/main/java/com/dsg/nexusmod/mermar/rede/SessaoRede.java);
- fabricacao do `ServicoPartida`.

Nao adicionar a configuracao ao estado persistido privado de cada jogador. Ela deve ser politica da partida criada pelo anfitriao e projetada publicamente.

Adicionar a meta e o modo de eventos na criacao da partida. Nao repassar novamente a cada comando.

## Fase 3: meta de vitoria configuravel

### Dominio

- Garantir que a meta configurada seja aplicada por `Partida.definirMetaVitoria(...)` logo apos a criacao da partida.
- Preservar `10` como padrao quando nao houver configuracao valida.
- Usar a mesma meta em:
  - elegibilidade da declaracao de vitoria;
  - mensagem de rejeicao;
  - pontuacoes finais;
  - resultado projetado;
  - tela final.
- Validar limites e mensagens no agregado, nao apenas na interface.
- Nao permitir que o codigo UI altere diretamente o objeto `Partida`.

### Projecao

Confirmar que a projecao publica contem:

- `meta`;
- `resultado.meta`;
- `resultado.pontuacoes`;
- `resultado.vencedores`;
- `resultado.desempate`;
- `gloriaCausas`.

Se necessario, incluir no JSON uma lista simplificada por jogador contendo:

- nome/id;
- glorias publicas;
- motivos das glorias;
- ouro enterrado;
- pontos secretos;
- pontos totais;
- indicador de vencedor.

Esse modelo deve ser derivado do agregado; a UI nao deve reconstruir os vencedores por regra propria.

## Fase 4: reembaralhamento de eventos

### Dominio

Adicionar uma politica booleana a `Partida`, por exemplo `rebaralharEventosAoEsgotar`.

Na transicao `iniciarNovaRodada`:

1. executar `preparacao.comprarCarta(TipoCarta.EVENTO)`;
2. se houver carta, iniciar normalmente;
3. se nao houver carta e a opcao estiver desativada, finalizar por `SEM_CARTA_EVENTO`;
4. se estiver ativada:
   - mover o descarte de eventos de volta ao monte;
   - embaralhar;
   - tentar nova compra;
   - continuar a rodada;
   - registrar uma etapa/aviso publicavel, como `evento_reembaralhado`.

O modo teste manual tambem deve respeitar a opcao:

- [HarnessModoTeste.java](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/testes/HarnessModoTeste.java) nao pode apenas encerrar quando o baralho acabar;
- quando reembaralhamento estiver ativo, deve reconstruir as opcoes a partir do descarte e liberar uma nova selecao.

Evitar alterar `MuitoQuieto`, que compra dois eventos diretamente. Esse efeito deve receber as mesmas regras de reposicao ao tentar comprar eventos.

### Baralhos

Adicionar operacao dedicada de compra de evento com recomposicao do descarte:

- preferencialmente reutilizar a logica de `comprarRecompondoDescarte`;
- nao reutilizar eventos marcados como ativos se isso conflitasse com a regra atual;
- limpar corretamente o conjunto `eventosUtilizados` apenas se ele estiver ligado a disponibilidade do modo teste;
- preservar o identificador da carta, a aleatoriedade e a ordem embaralhada.

## Fase 5: tela de fim de jogo

Criar uma tela Swing dedicada, por exemplo:

- [TelaFimDeJogo.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/TelaFimDeJogo.java)

Responsabilidades:

- receber a `VisaoPublica` completa;
- exibir titulo `Fim de jogo`;
- exibir vencedor(es);
- exibir condicao de encerramento;
- exibir rodada;
- exibir meta;
- exibir tabela/lista de pontuacao por jogador;
- exibir detalhe do ouro enterrado e pontos secretos;
- exibir resumo das glorias por jogador;
- bloquear todos os controles de partida enquanto estiver aberta;
- permitir fechamento seguro apenas para retornar ao tabuleiro congelado;
- nao calcular vencedor, desempate ou pontuacao no componente Swing.

Layout sugerido:

1. cabecalho de encerramento;
2. bloco central destacado com nome do vencedor ou vencedores;
3. painel lateral ou tabela com pontuacoes;
4. painel por jogador com quantidade de glorias e lista de causas;
5. identificacao visual do que foi empate ou desempate;
6. botao `Fechar` ou `Voltar ao tabuleiro`.

A referencia visual deve manter a identidade de pergaminho/papel dos componentes existentes. Nao e necessario copiar as imagens como arte final; elas definem a hierarquia e os textos.

## Fase 6: integracao no fluxo

Adicionar no fluxo uma etapa dedicada:

- `FIM_DE_JOGO` ou `ENCERRADA`/`FIM_DE_JOGO`;
- `TelaFimDeJogoAberta` no `ContextoTelasFluxo`;
- tratamento de prioridade: encerramento deve aparecer antes de combates, resumo de turno e selecoes pendentes;
- ao receber `estado = ENCERRADA`, fechar telas operacionais quando necessario;
- abrir a tela final uma vez por versao/resultado;
- manter aberta durante atualizacoes idempotentes;
- fechar/reabrir corretamente no reconectar.

Garantias:

- todos os clientes recebem o mesmo `ResultadoPartida`;
- um jogador nao recebe tela com pontuacao privada indevida;
- ouro enterrado ja e parte do resultado final publico conforme o contrato atual;
- reconexao nao perde o resultado.
- a tela nao desaparece apos atualizacoes posteriores.

## Fase 7: testes de dominio

Criar ou ampliar testes em [VitoriaEncerramentoTest.java](../../../mermar-core/src/test/java/com/dsg/nexusmod/mermar/dominio/VitoriaEncerramentoTest.java):

- meta 10 permanece o padrao;
- meta customizada positiva aplica declaracao;
- meta menor ou invalida nao altera a partida;
- empate usa a ordem existente;
- resultado final contem todas as pontuacoes;
- registros de gloria permanecem disponiveis no fim.

Criar testes direcionados para eventos:

- sem reembaralhamento, esgotamento termina a partida;
- com reembaralhamento, descarte vazio nao continua por inexistencia real;
- com reembaralhamento, descarte recomposto compra evento;
- nova pilha foi embaralhada antes da compra;
- modo teste respeita a mesma politica;
- eventos ativos nao sao duplicados indevidamente;
- recomposicao nao elimina a carta atualmente ativa.

## Fase 8: testes de rede e projecao

- configuracao chega ao servidor antes da criacao da partida;
- clientes enxergam a mesma meta;
- resultado final chega a todos os clientes;
- reconexao projeta vencedor e pontuacoes;
- `gloriaCausas` e completa no final;
- duas atualizacoes nao duplicam a tela.

Testar em serializacao/protocolos, nao apenas em objetos Java:

- [AdaptadorProtocoloJsonTest.java](../../../mermar-rede-adapter/src/test/java/com/dsg/nexusmod/mermar/rede/AdaptadorProtocoloJsonTest.java);
- [AdaptadorPartidaRemotaTest.java](../../../mermar-rede-adapter/src/test/java/com/dsg/nexusmod/mermar/rede/AdaptadorPartidaRemotaTest.java).

## Fase 9: testes de UI

Criar um teste para [TelaFimDeJogo.java](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/TelaFimDeJogo.java):

- vencedor unico;
- vencedores conjuntos;
- todos os jogadores aparecem;
- cada jogador mostra suas glorias por motivo;
- ouro enterrado e pontos secretos aparecem;
- meta aparece;
- abertura ocorre no `ENCERRADA`;
- reconexao nao abre tela vazia;
- controles permanecem bloqueados.

Atualizar testes existentes:

- [MermarSettingsContributorTest.java](../../../plugin-mermar/src/test/java/com/dsg/nexusmod/mermar/MermarSettingsContributorTest.java);
- [MermarTelaControllerTest.java](../../../plugin-mermar/src/test/java/com/dsg/nexusmod/mermar/MermarTelaControllerTest.java);
- testes do coordenador de fluxo.

## Criterios de aceite

- A configuracao global mostra a meta com o padrao `10`.
- A configuracao global mostra reembaralhamento com o padrao `false`.
- Ao atingir a meta configurada, a partida usa a meta correta.
- A tela final aparece para todos os jogadores.
- A tela final nunca revela ou calcula resultado errado no cliente.
- O vencedor unico e os vencedores conjuntos sao exibidos corretamente.
- O resumo final lista todas as glorias obtidas por cada jogador com motivo.
- Ouro enterrado e pontos secretos sao exibidos no resultado final.
- Com reembaralhamento desativado, esgotamento encerra normalmente.
- Com reembaralhamento ativado, o descarte de eventos volta ao monte, embaralha e continua.
- A recomposicao nao cria loop sem cartas reais.
- Reconexao e atualizacoes repetidas nao duplicam ou perdem a tela final.

## Ordem de implementacao sugerida

1. Configuracoes e leitura no anfitriao.
2. Propagacao da meta e reembaralhamento ao criar a partida.
3. Testes do agregado para meta configuravel.
4. Reembaralhamento no baralho e inicio da rodada.
5. Projecao completa do resultado final e das glorias.
6. Etapa `FIM_DE_JOGO` no coordenador.
7. Tela Swing dedicada.
8. Testes de rede, reconexao e UI.
9. Suíte completa do Maven.
