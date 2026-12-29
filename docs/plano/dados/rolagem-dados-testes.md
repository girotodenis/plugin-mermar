# Plano: animação de rolagem antes dos testes com dados

## Objetivo

Criar uma tela dedicada de rolagem de dados que apareca antes de cada teste que utilize dados, quando a configuração global **Rolar Dados Animação** estiver ativada.

Após o usuário clicar para rolar, o sistema deve animar os dados e só então encaminhar ou mostrar o feedback já existente para o resultado daquele teste (sucesso, falha, dano, contratação, missão, rumor, combate etc.).

Este plano cobre apenas:

- configuração global;
- componente reutilizável de animação;
- integração no fluxo de testes;
- sincronização entre clique, resultado do servidor e feedback existente;
- testes automatizados e critérios de aceite.

Não altera regras de jogo, efeitos de cartas ou probabilidades dos dados.

## Comportamento desejado

1. Quando o jogador iniciar uma ação que execute um teste com dados, o sistema interrompe a transição direta para o resultado.
2. Se a opção global estiver desativada, o teste mantém o comportamento atual.
3. Se estiver ativada:
   - abre a tela de rolagem com título/contexto do teste;
   - mostra a quantidade de dados necessária;
   - apresenta um botão de rolagem;
   - o usuário inicia a animação;
   - cada dado gira, muda de face e permanece dentro da área da bandeja;
   - ao final, mostra o resultado recebido do servidor;
   - em seguida abre a tela de feedback já existente para aquela circunstância.
4. O resultado continua sendo calculado pelo domínio/servidor. A animação apenas apresenta o resultado; não gera valores nem altera o teste.
5. Nenhuma tela de feedback deve abrir com o resultado antes o término da animação.
6. Enquanto animação ou resposta estiver pendente, o botão de rolar e os controles que repetiriam o teste devem estar bloqueados.
7. Erro de comunicação, resposta duplicada ou cancelamento não podem deixar uma tela modal/animada presa.

## Código de referência recebido

O arquivo recebido contém um exemplo Swing com:

- bandeja hexagonal;
- até 12 dados;
- movimento, desaceleração e colisão;
- mudança periódica das faces;
- botão **Rolar Dados**;
- apresentação da soma final;
- gravação do resultado em arquivo.

Esse exemplo serve como referência visual e de interação. Não deve ser copiado integralmente, pois partes como gravação em arquivo e cálculo da soma não são adequadas ao fluxo distribuido do jogo.

## Modelo recomendado

### 1. Configuração global

Adicionar em `MermarSettingsContributor`:

- chave estável: `dados.rolagemAnimacao`;
- rótulo sugerido: `Rolar Dados Animação`;
- tipo: boolean;
- valor padrão recomendado: `true`.

A leitura deve ser feita sem cache no momento da ação, seguindo o padrão já usado pelas configurações existentes em `MermarEstadoJogo`.

Adicionar em `MermarEstadoJogo` um método curto de leitura da opção, por exemplo `rolagemDadosAnimada()`, com fallback seguro:

- erro ao acessar configurações: desativar a animação;
- configuração ausente: usar o valor padrão;
- valor inválido: tratar como `false` ou o mesmo fallback do restante do host.

Não criar a opção dentro do estado persistido da partida. Ela deve continuar sendo configuração local/global da sessão/cliente.

### 2. Componente reutilizável

Criar um componente Swing dedicado, preferencialmente em `plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/TelaRolagemDados.java`.

Responsabilidades do componente:

- receber título, contexto/perícia e quantidade inicial de dados;
- executar e interromper o Timer em EDT;
- animar dados sem calcular sucesso;
- receber o resultado final já produzido pelo servidor;
- substituir as faces animadas pelas faces reais do resultado;
- informar quando a animação terminou;
- permitir fechamento seguro;
- bloquear repetição durante a animação.

Não deve conhecer cartas específicas, efeitos ou telas de resultado.

Implementar a animação como estado independente da apresentação da face:

```text
Tela animada
  -> solicita teste ao domínio/servidor
  -> recebe ResultadoJogo com `teste.dados`
  -> anima as faces locais
  -> recebe confirmação de término da animação
  -> abre o feedback específico
```

O componente pode iniciar a animação com dados aleatórios apenas como efeito visual, mas as faces exibidas após o resultado devem vir exclusivamente de `TestePericia`/payload do servidor.

### 3. Orquestrador de teste

Evitar duplicar a lógica em todas as telas. Criar uma abstração pequena para iniciar testes animados e aguardar o resultado, por exemplo em `MermarTelaController` ou em uma nova classe auxiliar do pacote UI.

Contrato mínimo:

- recebe o contexto do teste;
- recebe a ação que envia o comando;
- recebe o `resultado` esperado;
- solicita a tela de animação;
- aguarda o envelope/resultados existente;
- entrega o resultado à tela de feedback atual.

A classe deve distinguir:

- animação ativa;
- aguardando resposta do servidor;
- resultado recebido;
- animação concluída;
- erro/cancelamento.

Em testes sem dados ou em testes do domínio que não passam por tela Swing, a opção não deve criar nova UI.

### 4. Modelos de dados do resultado

Reutilizar a representação já usada por `TelaRelatorioMissao.DadoUi` ou extrair uma classe compartilhada mais apropriada.

Não criar uma nova codificação dos dados. O componente deve ler de `ObjetoApresentacao`:

- `pericia`;
- `quantidadeDados`;
- `sucessos`;
- `sucesso`;
- `dados[].face`;
- `dados[].sucesso`;
- `dados[].valorNumerico`.

O número de dados exibidos deve ser consistente com `quantidadeDados`. Se o payload tiver divergência, usar `dados.size()` apenas como fallback logado/testado e nunca calcular valores visuais pelo próprio Java.

## Pontos de integração

A integração deve cobrir todos os testes com dados da UI, não apenas uma tela.

### Auditoria completa dos fluxos encontrados

| Fluxo | Onde o teste nasce | Feedback atual | Cobertura |
|---|---|---|---|
| Recrutamento | `testarRecrutamento` | `TelaRecrutamentoTripulacao` mostra perícia, dados e resultado | já possui feedback |
| Missão: reivindicar/concluir | `reivindicarMissaoPorto` / `concluirMissaoPorto` | `TelaResolucaoMissao` e `TelaRelatorioMissao` | já possuem feedback |
| Missão: sequência | `continuarSequenciaTestes` | `TelaResolucaoMissao` mostra Rastrear/Influência e o acumulado | já possui feedback |
| Rumor: obter | `executarRumorPorto` | `TelaObterRumor` | já possui feedback |
| Rumor: obter com reação | continuação de reação ao teste | `TelaResolucaoGloria`/decisão reativa e `TelaObterRumor` | feedback parcial; precisa mostrar dados antes da decisão |
| Rumor: investigar no porto ou mar | `executarInvestigarRumorPorto` / `executarInvestigarRumorNoMar` | `TelaResolucaoRumor` | já possui feedback |
| Combate naval | `MaquinaCombateNaval.rolarTestesNavegacao` | `TelaCombate` | já possui feedback |
| Combate de tripulação | `MaquinaCombateTripulacao` | `TelaCombate` | já possui feedback |
| Ataque mercante | `iniciarAtaqueMercante` | `TelaAtaqueMercante` | já possui feedback |
| Rastreio de mercante | `executarRastreio` | `TelaAtaqueMercante`/feedback de rastreio já implementado | já possui feedback |
| Tempestade/evento | `processarEventosFimTurno` | `TelaFeedbackEvento` | já possui feedback |
| Navio fantasma no movimento | `iniciarMovimento` | evento público e estado, sem tela dedicada | **não possui feedback dedicado** |
| Aporte com habilidade | `finalizarMovimento` | decisão reativa/evento público, sem bloco de dados dedicado | **não possui feedback dedicado** |
| Bridgetown/zonas especiais | `executarMovimento` | somente dano/resultado público, sem tela dedicada | **não possui feedback dedicado** |
| Venda com Donaldo | `executarVendaPorto` | decisão/resultado de venda, sem dados completos dedicados | **não possui feedback dedicado** |
| Contratação de especialista | `executarEspecialistaPorto` | resultado de contratação/rejeição em tela de porto | **feedback parcial, precisa unificação** |
| Uso de carta de glória com teste | `executarUsoCartaGloria` e efeitos de glória | `TelaResolucaoGloria`/diálogo reativo pode não mostrar o teste | **feedback parcial ou inexistente por carta** |
| Habilidades/especialistas pós-teste | rerrolar, repetição, reação e pós-batalha | `TelaCombate`, decisão reativa ou contexto existente | cobertura parcial; padronizar com a tela genérica quando não houver bloco de resultado |

Conclusão da auditoria:

- a lista anterior do plano não estava completa;
- `TelaRecrutamentoTripulacao`, missão, rumor, combate, ataque mercante e eventos já são telas de feedback existentes;
- movimento, Bridgetown, venda com Donaldo e contratação de especialista têm teste no domínio, mas não uma tela de feedback visual completa;
- cartas de glória e especialidades que só recebem um `TestePericia` dentro de decisões reativas podem não mostrar o teste no mesmo fluxo;
- o plano deve incluir uma tela genérica de feedback que normaliza todos os casos não cobertos.

### Testes diretos já existentes

Prioridade de integração:

1. `TelaRecrutamentoTripulacao`
   - Liderança para recrutar tripulação.
   - O resultado já deve aparecer primeiro na tela de rolagem e depois permanecer na tela atual de recrutamento.

2. `TelaResolucaoMissao`
   - testes únicos e sequência de testes de missão.
   - cada teste individual deve abrir uma rolagem antes do respectivo feedback.

3. `TelaRelatorioMissao`
   - resultado/report do teste da missão.

4. `TelaResolucaoRumor`
   - testes únicos e sequência de rumor.

5. `TelaObterRumor`
   - teste realizado ao obter/investigar rumor.

6. `TelaCombate`
   - testes de Navegação, combate naval, tripulação e rerrolagens.
   - a animação deve acompanhar o teste, não o resultado final de toda a batalha.

7. `TelaAtaqueMercante`
   - teste de Navegação/ataque mercante.

8. `TelaFeedbackEvento`
   - tempestade e outros eventos que já apresentam dados no feedback.
   - no fluxo atual, abrir a tela de rolagem antes de `feedbackEvento`.

9. Outras telas que possam consumir `teste.dados`
   - pesquisar e integrar cada uso de `quantidadeDados` ou `dados[].valorNumerico`.

### Fluxos sem feedback dedicado

Criar `TelaFeedbackTesteDados` como tela normalizada reutilizável para fluxos que não possuem feedback próprio:

- deve receber o `TestePericia` já convertido em apresentação;
- deve mostrar título/contexto;
- deve mostrar perícia;
- deve mostrar quantidade, sucessos e faces;
- deve mostrar uma descrição breve do efeito aplicado;
- deve ter um botão de confirmação;
- deve integrar ao mesmo callback de retorno ao tabuleiro/tela original;
- não deve calcular sucesso ou dano;
- não deve substituir decisões reativas: ela só apresenta o teste que acabou de ocorrer e então permite o fluxo existente continuar.

Fluxos mínimos a integrar na tela genérica:

1. Movimento:
   - navio fantasma;
   - aporte com teste;
   - Bridgetown/zonas especiais;
   - falha/sucesso e efeito aplicado.

2. Venda:
   - teste de Influência com Donaldo;
   - bônus por sucesso;
   - efeito/falha da venda.

3. Especialista:
   - contratação com Liderança;
   - sucesso, falha e ouro/custo;
   - resultado final na tela de especialista.

4. Cartas de glória e especialistas:
   - cada uso que gere `teste.dados`;
   - quando o resultado já existir dentro da tela de resolução, reutilizar esse feedback;
   - quando não existir, criar o bloco ou abrir `TelaFeedbackTesteDados` antes da decisão reativa seguinte.

## Fluxo na UI

### Cenário com animação ativada

1. Tela atual valida que o teste pode ser executado.
2. A tela envia o comando existente.
3. Enquanto aguarda o resultado:
   - controla o estado `ROLANDO`;
   - desabilita o botão de teste;
   - abre `TelaRolagemDados` no local correspondente ao conteúdo atual.
4. A tela recebe o resultado de rede.
5. `TelaRolagemDados` mostra as faces reais.
6. Ao término da animação:
   - fecha a tela de rolagem;
   - devolve o resultado à tela de origem;
   - apresenta o feedback já existente.

### Cenário com animação desativada

- envia o comando diretamente;
- não abre `TelaRolagemDados`;
- preserva o fluxo atual.

### Resposta recebida antes da animação terminar

- guardar o resultado recebido;
- não mostrar o feedback;
- aguardar o término mínimo da animação;
- trocar pelas faces reais e concluir.

### Animação concluída antes da resposta

- manter estado `Aguardando resultado`;
- continuar exibindo dados em movimento ou estado neutro;
- não permitir novo clique;
- aplicar o resultado assim que chegar.

## Integração no controlador

No `MermarTelaController`, preservar a lógica de abrir/fechar telas dedicadas:

- feedback de evento continua aberto pela confirmação existente;
- resolução de missão, recrutamento, rumor e combate continuam usando seus callbacks atuais;
- a tela de rolagem deve ser temporária e não participar de uma etapa final de fluxo.

Adicionar o novo estado em `MermarTelaController` sem substituir os estados existentes:

- não confundir rolagem com tela ativa de resultado;
- impedir a tela de feedback anterior de reaparecer durante a rolagem;
- limpar a rolagem ao voltar ao tabuleiro;
- limpar a rolagem em encerramento de sessão;
- evitar que resposta antiga seja aplicada após troca de tela/jogador.

## Eventos e rastreabilidade

Opcionalmente, registrar no modelo de logs existente:

- teste iniciado;
- animação iniciada;
- resultado recebido;
- animação concluída;
- feedback aberto;
- erro/cancelamento.

Não incluir valores secretos ou dados não necessários.

Não alterar os contratos de rede já existentes. A tela deve consumir as respostas já publicadas pelo `BarramentoRede`.

## Fases de implementação

### Fase 1 — Configuração e componente

- [ ] adicionar a chave e o campo boolean em `MermarSettingsContributor`;
- [ ] adicionar método de leitura em `MermarEstadoJogo`;
- [ ] criar `TelaRolagemDados`;
- [ ] adicionar componente visual de bandeja, dados, botão e estado aguardando;
- [ ] garantir encerramento seguro do Timer;
- [ ] impedir dois testes simultâneos;
- [ ] garantir que resultados recebidos não sejam recalculados pela UI.

### Fase 2 — Orquestração

- [ ] criar serviço auxiliar ou método central de integração;
- [ ] definir estado/timeout para resposta pendente;
- [ ] fazer a tela consumir o payload real de `teste.dados`;
- [ ] impedir feedback antes da animação terminar;
- [ ] suportar opção desativada sem alteração funcional;
- [ ] integrar limpeza ao encerramento das telas.

### Fase 3 — Integração nas telas existentes

- [ ] recrutamento;
- [ ] missão;
- [ ] rumor;
- [ ] combate;
- [ ] ataque mercante;
- [ ] feedback de evento;
- [ ] movimento: navio fantasma, aporte e Bridgetown;
- [ ] venda com Donaldo;
- [ ] contratação de especialista;
- [ ] cartas de glória e testes dentro de decisões reativas;
- [ ] procurar e cobrir usos adicionais de testes com dados.

### Fase 4 — Ajustes visuais e acessibilidade

- [ ] nomear botão e componentes com nomes estáveis para testes Swing;
- [ ] preservar tema atual `OURO/CREME/FUNDO ESCURO`;
- [ ] manter tamanho mínimo utilizável;
- [ ] garantir legibilidade do contexto/perícia;
- [ ] impedir texto, dados ou botão serem cortados em resolução menor;
- [ ] manter tecla de confirmação existente apenas no feedback, não durante a rolagem.

### Fase 5 — Testes e validação

- [ ] atualizar teste da configuração;
- [ ] testar configuração ativada/desativada;
- [ ] testar animação com 1, 3, 6 e 12 dados;
- [ ] testar resultado recebido antes da animação;
- [ ] testar animação concluída antes do resultado;
- [ ] testar falha, cancelamento e duplicidade;
- [ ] testar integração em todas as telas com dados;
- [ ] testar fluxos sem feedback dedicado com `TelaFeedbackTesteDados`;
- [ ] testar movimento, venda com Donaldo e contratação de especialista;
- [ ] testar carta de glória que gera teste e decidir entre bloco próprio ou feedback genérico;
- [ ] executar a suíte direcionada e depois a suíte completa.

## Testes recomendados

### Configuração

Atualizar `MermarSettingsContributorTest` e `MermarEstadoJogoTest`:

- campo boolean existe;
- chave correta;
- padrão recomendado;
- leitura sem cache;
- valor desativado desativa a rolagem;
- valor ausente usa o fallback planejado;
- valor inválido usa fallback seguro.

### Componente

Criar testes focados em `TelaRolagemDadosTest`:

- quantidade válida limitada a 1–12;
- quantidade 0 não abre rolagem;
- botão desabilitado durante animação;
- segundo clique não inicia timer duplicado;
- resultado do servidor substitui faces visuais aleatórias;
- resultado abre callback somente após conclusão;
- timer termina e libera recursos;
- fechamento/cancelamento não mantém callback ativo;
- resposta duplicada não abre feedback duas vezes.

### Integração por tela

Nos testes Swing existentes:

- `TelaRecrutamentoTripulacaoTest`: recrutamento envia teste, abre rolagem e só abre resultado depois do término.
- `TelaResolucaoMissaoTest`: sucesso e falha passam pela rolagem quando ativada.
- `TelaResolucaoRumorTest`: resultado de rumor passa pela rolagem.
- `TelaObterRumorTest`: investigação passa pela rolagem.
- `TelaCombateTest`: cada teste relevante passa pela rolagem sem alterar a máquina de combate.
- `TelaAtaqueMercanteTest`: Navegação passa pela rolagem.
- `TelaFeedbackEventoTest`: feedback não abre antes da rolagem.
- `TelaFeedbackTesteDadosTest`: sucesso, falha, efeito aplicado e confirmação.
- `MermarTelaControllerTest`: movimento, venda, especialista e glória abrem o feedback adequado.
- `MermarTelaControllerTest`: fechamento e troca de tela limpam a rolagem.

### Domínio

Não adicionar testes de domínio apenas para a animação. O domínio já é responsável pelo cálculo.

Adicionar apenas testes de integração para garantir que:

- nenhum valor apresentado pela animação é usado como dado do domínio;
- o feedback recebido corresponde ao envelope enviado;
- respostas sem dados não disparam animação.

## Cenários de aceite

| Cenário | Resultado esperado |
|---|---|
| Configuração ativada, teste com 3 dados | Abre a tela antes do feedback e anima exatamente 3 dados |
| Configuração desativada | Fluxo atual continua sem tela intermediária |
| Resultado chega antes da animação | Feedback aguarda término da animação |
| Animação termina antes do resultado | Tela aguarda sem permitir novo teste |
| Resultado contém sucesso/falha | Faces visuais mostram o resultado recebido e não resultado local |
| Feedback é confirmado | Roloagem já fechada e confirmação prossegue normalmente |
| Resposta duplicada | Feedback abre uma única vez |
| Troca de jogador/tela | Roloagem antiga é encerrada e não sobrescreve nova tela |
| Erro de rede | Tela volta a estado seguro e mostra erro já usado pelo projeto |
| Teste sem dados | Não abre rolagem |
| Navio fantasma no movimento | Abre rolagem e depois feedback genérico com Liderança e efeito |
| Aporte com teste | Abre rolagem e depois mostra sucesso/falha antes da decisão reativa |
| Bridgetown | Abre rolagem e depois mostra dano/efeito aplicado |
| Venda com Donaldo | Abre rolagem e depois mostra Influência, bônus e resultado da venda |
| Contratação de especialista | Abre rolagem e depois mostra sucesso/falha e custo |
| Carta de glória com teste | Usa feedback próprio ou `TelaFeedbackTesteDados`, conforme fluxo, sem mostrar resultado cedo |

## Riscos e decisões

1. Sincronização com rede
   - risco: resultado chega antes do término da animação;
   - mitigação: buffer do resultado e callback único.

2. Tela presa
   - risco: timeout, encerramento de sessão ou troca de tela;
   - mitigação: estado central, cleanup e timeout único.

3. Divergência visual
   - risco: mostrar dado local diferente do servidor;
   - mitigação: faces locais aleatórias nunca são consideradas resultado final.

4. Quantidade ainda desconhecida
   - risco: UI não saber quantos dados serão rolados antes da resposta;
   - mitigação: usar quantidade conhecida da ação/contexto quando disponível e permitir atualização quando o resultado chegar. Não bloquear o teste se essa quantidade não estiver disponível.

5. Fluxos múltiplos
   - risco: missão, combate e rumor terem protocolos de resultado diferentes;
   - mitigação: componente visual não conhece protocolo; apenas recebe um teste já normalizado.

6. Edição duplicada
   - risco: cada tela implementar Timer próprio;
   - mitigação: único componente reutilizável e único orquestrador.

7. Configuração global
   - risco: cache produzir diferença entre jogadores/anfitrião;
   - mitigação: leitura dinâmica, conforme padrão atual de modo de capitães e jogadores de teste.

## Arquivos diretamente relacionados

| Arquivo | Mudança prevista |
|---|---|
| `plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarSettingsContributor.java` | novo campo bool |
| `plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarEstadoJogo.java` | leitura da opção |
| `plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/MermarTelaController.java` | abertura/fechamento/sincronização da tela temporária |
| `plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/TelaRolagemDados.java` | novo componente reutilizável |
| `TelaRecrutamentoTripulacao.java` | integração no início do teste |
| `TelaResolucaoMissao.java` | integração em testes sequenciais |
| `TelaResolucaoRumor.java` | integração em testes sequenciais |
| `TelaRelatorioMissao.java` | integração no relatório |
| `TelaObterRumor.java` | integração no teste de rumor |
| `TelaCombate.java` | integração nos testes de combate |
| `TelaAtaqueMercante.java` | integração no teste do mercante |
| `TelaFeedbackEvento.java` | receber rolamento antes do feedback |
| `TelaFeedbackTesteDados.java` | novo feedback genérico para movimentos e fluxos sem tela própria |
| `DialogoDecisaoGloria.java` | não duplicar o teste; mostrar após a rolagem ou ligar o feedback genérico |

## Critérios de conclusão

- a opção aparece nas configurações globais;
- ativada, ela abre a tela antes de todos os testes com dados identificados;
- desativada, ela não altera o fluxo existente;
- o resultado exibido vem do servidor;
- toda animação termina em um único callback;
- o feedback atual continua sendo a tela final do ciclo;
- não há timers ou telas presas;
- não há cálculo de probabilidades na UI;
- testes unitários e Swing direcionados passam;
- `mvn -B -pl plugin-mermar -am test` passa;
- suíte completa `mvn -B test` passa.
