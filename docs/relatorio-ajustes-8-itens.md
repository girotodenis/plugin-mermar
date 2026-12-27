# Relatório dos ajustes de jogabilidade e interface (itens 1 a 10)

Este relatório registra o que precisava ser feito em cada item solicitado, como foi implementado e quais testes/arquivos foram impactados.

## 1. Menu de enterrar o tesouro habilitado apenas quando o jogador pode enterrar

**O que deveria ser feito**
- O item "Enterrar ouro" não podia aparecer sempre habilitado. O jogador só pode enterrar quando está atracado em um porto válido (porto de origem, porto de acúmulo/extra ou Cavernas Costeiras em Cartagena, conforme regras), ainda não usou a atividade de enterro e ainda tem ação de porto disponível. A interface deveria explicar por que o item está desabilitado.

**O que foi feito**
- `Partida.motivoEnterroOuroIndisponivel(jogadorId)` centraliza a validação e retorna o motivo textual quando o enterro não é permitido. A condição inclui local/porto, atividade já usada e ação de porto já usada, além de manter o comportamento existente quando o jogador está no mar.
- `AcessoVisao.motivoEnterrarOuroIndisponivel` expõe a validação para a camada de apresentação.
- `ProjecaoVisaoPrivada` envia `podeEnterrarOuro` e `motivoEnterrarOuro` apenas na visão privada do jogador.
- `TabuleiroPanel` lê esses campos para o contexto do menu flutuante.
- `MenuAcoesFlutuante` desabilita `ENTERRAR OURO` no submenu `PORTO` e mostra o motivo no tooltip/ajuda.
- `AcoesPanel` desabilita os botões `Enterrar ouro` / `Enterrar no porto` e aplica tooltip com o motivo quando indisponível.
- Ajuda contextual atualizada para indicar que o item só fica habilitado quando o enterro é válido.

**Testes**
- `TabuleiroPanelVisaoTest`, `AcoesPanelTest`, `MenuAcoesFlutuanteTest` e testes de projeção/partida cobrindo os novos campos e estados.

## 2. Remover "consertar tripulação" do estaleiro

**O que deveria ser feito**
- O estaleiro não deve oferecer a contratação/conserto de tripulantes, pois essa ação pertence ao item "Recrutar" (atividade própria de recrutamento).

**O que foi feito**
- Removidos de `TelaEstaleiro` o cartão de tripulação, a chave/ordem de tripulação, o cálculo de tripulantes faltantes, o item de tripulação, a alternância de seleção e o tratamento no carrinho.
- Javadoc da tela atualizado.
- `TelaEstaleiroTest` ajustado: o teste de tripulação foi substituído por `estaleiroNaoOfereceContratacaoDeTripulacao` e as asserções de tripulação foram removidas do teste de jogador fora da vez.

**Testes**
- `TelaEstaleiroTest`.

## 3. Tela de feedback dos eventos com rolagem de dados e dano, aguardando todos os jogadores

**O que deveria ser feito**
- Em eventos como tempestade que causam dano, o jogo deve rolar os dados, informar ao(s) jogador(es) apto(s) a sofrer o dano se escapou ou sofreu dano e em qual(is) local(is), e só continuar depois que todos os jogadores que receberam a tela confirmarem "OK".

**O que foi feito**
- `Partida.FeedbackEvento` representa o resultado do evento (teste de perícia, intensidade, se escapou, locais de dano).
- Ao final do turno em tempestade, é criado um feedback pendente com o resultado do teste e os danos aplicados; o avanço de turno/rodada fica bloqueado até as confirmações.
- Novo comando `ACAO_CONFIRMAR_FEEDBACK` (`ConfirmarFeedback`) aplicado por `Partida.aplicarConfirmarFeedback`; enquanto houver feedback pendente, os demais comandos são bloqueados.
- `AcessoVisao.feedbackEventoPara` e `ProjecaoVisaoPrivada` distribuem o feedback pendente apenas para cada jogador ainda não confirmado, mantendo a visão pública idêntica entre jogadores.
- Plumbing completo em `EventoJogo`, `IntencaoJogo`, `CodecComandoJogo`, `ControladorTurnoAcoes`, `ResumoEventosPublicos`, `PoliticaJogadorAutomatico` (bots confirmam automaticamente) e camada de fluxo (`VisaoFluxo.FeedbackFluxo`, `AdaptadorVisaoFluxo`, `EtapaFluxo.FEEDBACK_EVENTO`, `ContextoTelasFluxo.feedbackAberto`, `EfeitoFluxo.FECHAR_FEEDBACK_EVENTO`, `CoordenadorFluxoJogo`).
- Nova tela Swing `TelaFeedbackEvento` exibe dados, resultado (escapou/dano) e locais atingidos, com botão OK.
- Integração em `MermarTelaController` (abertura, atualização, confirmação, fechamento, contexto e limpeza).
- Ajuda contextual ganhou a tela/tópico `FEEDBACK_EVENTO`.

**Testes**
- `EventoNpcTest` (fluxo de tempestade com feedback bloqueante), `TelaFeedbackEventoTest`, `MermarTelaControllerTest`.

## 4. Tooltip da habilidade da zona ao passar o mouse

**O que deveria ser feito**
- Ao posicionar o mouse sobre uma zona do tabuleiro, mostrar o tooltip com a habilidade/efeito daquela zona.

**O que foi feito**
- `TabuleiroPanel.ZonaRender` passou a guardar `efeitoLocal` e `efeitoConfirmado`, extraídos do JSON público da zona.
- Ao mover o mouse sobre uma zona, `TabuleiroPanel` define `setToolTipText` com o texto do efeito/habilidade da zona; quando não há efeito, usa fallback do catálogo; fora de zonas o tooltip é limpo.

**Testes**
- `TabuleiroPanelVisaoTest`.

## 5. Rastrear mercador no Mar do Caribe não exibia nada

**O que deveria ser feito**
- O rastreamento de um mercador na zona do Mar do Caribe (Z17) deveria gerar o encontro/decisão de ataque em vez de não produzir nada.

**O que foi feito**
- `FichaMercador.nacionalidadeProvisoria(ficha)` fornece nacionalidade determinística (ciclo Espanha/Inglaterra/França/Holanda pelo ID numérico da ficha).
- `Partida.iniciarEncontroMercador` passou a usar a nacionalidade da zona ou a nacionalidade provisória da ficha, em vez de depender de um fluxo pendente que deixava o rastreamento vazio em Z17.
- `Tabuleiro.definirNacionalidadeMercadorNaTrilha` atualiza a nacionalidade do mercador na trilha, chamada também quando o jogador escolhe a nacionalidade ou inicia o ataque.
- Testes antigos de rastreamento que esperavam o fluxo pendente foram ajustados para esperar a decisão de encontro/ataque.

**Testes**
- `RastreioMercanteTest`.

## 6. Nome das cartas de glória em vez do código

**O que deveria ser feito**
- Telas que mencionam cartas de glória (combos, saque, resolução, ataque a mercante etc.) deveriam exibir o nome da carta, não o código `CARTA-GLORIA-...`.

**O que foi feito**
- `ProjecaoVisaoPreparacao.preencherCarta` passou a incluir `nome`.
- `Partida.ResolucaoGloria` ganhou o campo `nome` (com construtor compatível), serialização JSON e uso no rótulo de resolução.
- `CartasCatalogo.nomeCartaGloria` resolve nomes de cartas de glória.
- `AcoesPanel` (combo de glória e lista de saque), `TelaAtaqueMercante.subtituloOpcao` (para `CARTA-GLORIA-`) e `CartasJogadorPanel.descreverResolucaoGloria` passaram a preferir o nome.
- `CartasJogadorPanel` também lista especialistas obtidos e usa `CartasCatalogo.rotuloEspecialista`.

**Testes**
- `AcoesPanelTest`, `TabuleiroPanelVisaoTest`, `MermarTelaControllerTest` e testes de projeção.

## 7. Habilidade do especialista Donaldo Doze Bolsos

**O que deveria ser feito**
- O jogador que recebe Donaldo Doze Bolsos pela carta de rumor (que se torna carta de especialista, sem carta de glória correspondente) deve conseguir usar a habilidade normalmente.

**O que foi feito**
- Novo `TipoEspecialista.DONALDO_DOZE_BOLSOS`.
- Nova estratégia `DonaldoDozeBolsosEspecialista`, registrada em `RegistroEspecialistas`.
- `Especialista` passou a derivar tipo/motivo do placeholder a partir de `EfeitoCarta.DONALDO_DOZE_BOLSOS`, mesmo sem metadados de especialista de glória.
- Ao resolver com sucesso o rumor do Donaldo, `Partida.resolverInvestigacaoRumor` adiciona um `Especialista` em `estadoRumores.especialistas`.
- `Partida.executarVendaPorto` aceita Donaldo tanto pelo rumor visível quanto pelo especialista possuído.
- `CartasCatalogo.rotuloEspecialista` e `CartasJogadorPanel` exibem o especialista na aba de cartas de glória.
- O rumor visível é mantido para preservar o comportamento existente de venda/rumor; a venda aceita qualquer uma das fontes.

**Testes**
- `RumorEfeitosTest`, `RegistroEspecialistasTest` e testes de venda/efeito do especialista.

## 8. Menu flutuante: submenu Missão de primeiro nível, desabilitação e motivos na ajuda/tooltip

**O que deveria ser feito**
- No menu flutuante do jogador, todas as ações de missão devem ser itens de um menu de primeiro nível chamado **Missão**.
- Esse menu só aparece quando o jogador pode obter missão (precondição de estar atracado válida) ou resolver missão (precondição válida).
- Itens cuja precondição não está satisfeita ficam desabilitados.
- Ao passar o mouse em um item desabilitado, o motivo deve aparecer na aba de ajuda e no tooltip.
- O relatório deve detalhar o que deve ser feito para cada item.

**O que foi feito**
- Novo item principal `AcaoPrincipal.MISSAO` e menu de primeiro nível "MISSÃO", com tooltip/descrição e ícone.
- `Contexto` ganhou os métodos `mostrarMissao()`, `temMissaoAtiva()`, `podeResolverMissaoAtiva()`, `podeAcaoDeMissao()` e `motivoMissaoPrincipal()`; a contagem dinâmica de itens principais passou a considerar o menu Missão.
- Criado `adicionarSubmenuMissao` em `MenuAcoesFlutuante`, com os itens de reivindicar/obter missão e resolver a missão ativa, incluindo motivos de desabilitação.
- `ATIVIDADE_MISSAO` foi removida de `ACOES_PORTO`; o item de missão também saiu do submenu `RASTREAR`. As ações de missão agora vivem no menu Missão.
- `TabuleiroPanel.montarMissaoMenu` preenche o motivo "Atracar em X" para missões de porto quando o jogador está no mar.
- `MenuAcoesFlutuante` permite abrir o submenu Missão mesmo com o item principal desabilitado, para que o jogador veja os itens internos e os motivos.
- Novo tópico de ajuda `AjudaContextual.TopicoMenu.MISSAO` com texto `missaoMenu()` e motivos de itens desabilitados.
- Textos de ajuda do tabuleiro/porto atualizados para refletir que missões ficam no menu Missão.

### Detalhamento por item de menu

| Item | Quando aparece | Quando habilita | Motivo exibido quando desabilitado |
|---|---|---|---|
| **MISSÃO** (principal) | Quando há missão disponível no porto atracado ou missão ativa resolvível/visível | Sempre que `mostrarMissao()` é verdadeiro | `motivoMissaoPrincipal()` (ex.: sem missão disponível no porto, sem missão ativa, precondição de resolução não satisfeita) |
| **Obter/Reivindicar missão** (submenu) | Atracado em porto; ou quando há missões disponíveis | Atracado em porto, sem missão ativa (ou podendo trocar), com a atividade `ATIVIDADE_MISSAO` disponível | "Nenhuma missão disponível neste porto", "Você já tem uma missão ativa", "A atividade de missão já foi usada" etc. |
| **Reivindicar missão** (seleção por carta) | Atracado com missão(ões) disponível(is) no porto | Ação de porto e atividade disponíveis e pré-requisitos da missão válidos | Motivo específico da missão (requisito não atendido, local incorreto, atividade usada etc.) |
| **Resolver missão ativa** (submenu) | Quando o jogador tem missão ativa | Precondição de resolução válida (local/porto correto, ação/atividade disponível, teste aplicável) | "Atracar em X" (missão de porto estando no mar), "Resolução exige estar no mar da zona da missão" ou motivo específico |
| **Resolver missão** (item com nome da missão) | Quando a missão ativa pode ser listada | Mesmas condições do item de resolução | O mesmo motivo do item de resolução, exibido no tooltip e na aba de ajuda |

**Testes**
- `MenuAcoesFlutuanteTest` (hover em MISSÃO, itens do menu de porto com 6 ações, motivos de missão, menu oculto no mar), `AjudaContextualTest`.

## 9. Feedback de falha ao rastrear mercador

**O que deveria ser feito**
- Ao rastrear um mercador, se o teste de Rastrear falhar, o jogador deve ver uma tela de feedback com o teste realizado, os dados rolados e a falha, além de um botão para prosseguir, reutilizando a tela padrão de feedback.

**O que foi feito**
- `Partida.concluirRastreio` cria um `FeedbackEvento` do tipo `RASTREIO_MERCADOR` quando o alvo é um mercador e o teste falha, informando perícia `RASTREAR`, rolagem completa, descrição e resultado de falha.
- `FeedbackEvento` ganhou `resultado` e `jogadoresAlvo`: o feedback de rastreio é privado do jogador que fez o teste e só exige a confirmação dele; tempestades continuam visíveis e dependem da confirmação de todos.
- Foi adicionada uma fila de feedbacks (`feedbackEventoFila`) para não perder um feedback de fim de turno (ex.: tempestade) caso uma falha de rastreio ainda esteja pendente; o avanço do turno só ocorre após o último feedback ser confirmado.
- `TelaFeedbackEvento` (tela padrão) passou a exibir o resultado personalizado (`Resultado: FALHA no teste de RASTREAR — mercador não encontrado`), mantendo os dados rolados, e usa o botão `PROSSEGUIR` nesse tipo.
- Ajuda contextual da tela de feedback e do rastreio de mercador atualizada.

**Testes**
- `RastreioMercanteTest` (feedback privado, conteúdo/locais, bloqueio até confirmar e confirmação alheia recusada), `RegraAcoesTurnoTest` (confirmação antes de repetir alvo/passar) e `TelaFeedbackEventoTest` (resultado de falha e botão `PROSSEGUIR`).

---

## 10. Menu flutuante: submenu Rumor de primeiro nível, desabilitação e motivos na ajuda/tooltip

**O que deveria ser feito**
- No menu flutuante do jogador, a ação de resolver o rumor ativo deve ficar em um menu de primeiro nível chamado **Rumor**, e não mais dentro dos submenus Porto/Rastrear.
- O menu Rumor só deve aparecer quando houver um rumor ativo passível de resolução; quando a precondição (local/ação/turno/placeholder) não for satisfeita, o item deve continuar visível, porém desabilitado, mostrando o motivo no tooltip e na aba de ajuda.

**O que foi feito**
- Novo item principal `AcaoPrincipal.RUMOR` ("RUMOR"), com ícone, descrição, tooltip e contagem dinâmica de itens principais; o submenu é montado por `adicionarSubmenuRumor` com o item "RESOLVER RUMOR".
- `Contexto` ganhou `temRumorAtivo()`, `mostrarRumor()`, `podeResolverRumor()` e `motivoRumorPrincipal()`; `motivoResolverRumor()` explica local errado, falta de ação ou bloqueio específico.
- `TabuleiroPanel.montarRumorMenu` passou a expor o rumor ativo mesmo fora do local, preenchendo o motivo ("Investigar exige atracar em ...", "Investigar exige estar no mar da zona ...", placeholder ou atividade já usada).
- O item "RESOLVER RUMOR" foi removido dos submenus `PORTO` e `RASTREAR`; "OBTER UM RUMOR" permanece como atividade do porto.
- `MenuAcoesFlutuante` abre o submenu Rumor mesmo com o item principal desabilitado e exibe o motivo no tooltip e na ajuda; novo tópico `AjudaContextual.TopicoMenu.RUMOR` com texto `rumorMenu()`.
- Textos de ajuda do tabuleiro, porto e investigação de rumor atualizados para indicar o menu de primeiro nível Rumor.

**Testes**
- `MenuAcoesFlutuanteTest` (menu Rumor de primeiro nível, remoção dos submenus antigos, habilitação no local correto, desabilitação com motivo no porto/mar/placeholder/atividade usada e clique), `AjudaContextualTest` (tópico Rumor e motivo de desabilitação).

---

## Resumo de validação

- `mermar-core`: suíte completa (`mvn -q -pl mermar-core test`) executada com sucesso após as alterações.
- `plugin-mermar`: suíte completa (`mvn -q -pl plugin-mermar -am -Dsurefire.failIfNoSpecifiedTests=false test`) executada com sucesso após as alterações.
