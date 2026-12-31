# Memória de execução — habilidades especiais de capitão

Memória viva do plano em `docs/plano/habilidades-capitaes` (orquestrador:
[00-orquestracao.md](./00-orquestracao.md)). O orquestrador lê este arquivo
antes de abrir o próximo plano e consolida aqui **após cada subtarefa**; cada
executor devolve o bloco de atualização no formato da seção "Registro de
execução".

Regras:

- Atualizar ao final de toda subtarefa; **uma subtarefa (um arquivo de plano)
  por vez**.
- Não apagar histórico: corrigir com nova entrada e referência.
- Manter a seção "Handoff para a próxima subtarefa" curta e atualizada.
- Sem segredos ou dados sensíveis.
- Estados possíveis: `pendente`, `em andamento`, `bloqueada`, `concluída`.
- Decisões deste plano continuam a numeração global: **D-73+** (as últimas
  registradas são D-69..D-72 em
  [../catalogo-pendencias/00-memoria.md](../catalogo-pendencias/00-memoria.md)).

## Estado atual

- **Etapa atual:** plano **aberto em 2026-12-30**. **7 habilidades** com
  pendência de confirmação/implementação (H01..H07); **9 habilidades** já
  consideradas 100% implementadas e **sem plano** (ver tabela abaixo).
  **H01 a H07 concluídas** — plano fechado (todas as 7 habilidades decididas e
  implementadas).
- **Ordem de execução:** H01 → H02 → H03 → H04 → H05 → H06 → H07, um arquivo
  de plano por subtarefa.
- **Última atualização:** 2026-12-30 (H07 concluída — plano fechado).
- **Decisões tomadas neste plano:** **D-73** a **D-79** (uma por tarefa);
  próxima numeração livre: **D-80**.

## Status das tarefas

| Ordem | Tarefa | Capitão / Código | Arquivo do plano | Estado | Evidência / Pendência |
|---:|---|---|---|---|---|
| H01 | `CAP-07` | Sikuma — `REPETIR_SUCESSOS_RASTREAR_PIRATAS` | [cap-07-sikuma.md](./cap-07-sikuma.md) | ✅ concluída | D-73; `verificarRastreioNpcs`/`ContinuacaoRastrearPirataHabilidade`; 4 testes em `EfeitosHabilidadesCapitaesTest` |
| H02 | `CAP-08` | Gaspar de Rivera — `CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL` | [cap-08-gaspar-de-rivera.md](./cap-08-gaspar-de-rivera.md) | ✅ concluída | D-74; controle em `ativarNpcPorChaveInterno` + `ContinuacaoNpcEspanholMovimento`; 5 testes em `EfeitosHabilidadesCapitaesTest` |
| H03 | `CAP-09` | Frederico de Silva — `DOIS_RUMORES_E_REPETIR_INFLUENCIA` | [cap-09-frederico-de-silva.md](./cap-09-frederico-de-silva.md) | ✅ concluída | D-75; comportamento atual mantido (só porto); catálogo + 2 testes em `EfeitosHabilidadesCapitaesTest` |
| H04 | `CAP-12` | Alexandre Villon — `ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA` | [cap-12-alexandre-villon.md](./cap-12-alexandre-villon.md) | ✅ concluída | D-76; comportamento atual confirmado; catálogo + teste de Praga |
| H05 | `CAP-13` | Nicolas Jaurés — `CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR` | [cap-13-nicolas-jaures.md](./cap-13-nicolas-jaures.md) | ✅ concluída | D-77; carta adicional passa a ser +1 na oferta do porto francês; catálogo + teste |
| H06 | `CAP-15` | Percival Whitewood — `COMPRAR_CARGA_EXTRA_PORTO_INGLES` | [cap-15-percival-whitewood.md](./cap-15-percival-whitewood.md) | ✅ concluída | D-78; carta extra vira +1 na oferta do porto inglês (preço normal); custo fixo removido; catálogo + teste |
| H07 | `CAP-16` | Thomas Nelson — `PEGAR_CARTAS_GLORIA_DESCARTADAS` | [cap-16-thomas-nelson.md](./cap-16-thomas-nelson.md) | ✅ concluída | D-79; recolha no início do turno, só com espaço, todas encadeadas e com recusa; catálogo + 3 testes |

## Habilidades 100% implementadas (sem plano)

| Capitão | Código | Evidência principal |
|---|---|---|
| `CAP-01` Yu Quan | `MODIFICACOES_POR_UM_OURO` | `ModificacoesPorUmOuro`; `EfeitosHabilidadesCapitaesTest.cap01YuQuanCompraModificacaoPorUmOuro` |
| `CAP-02` Pepijn van Avezaath | `CARGA_ADICIONAL_E_MUNICOES_INICIAIS` | `CargaAdicionalEMunicoesIniciais`; `EfeitosHabilidadesCapitaesTest.cap02PepijnAplicaCargaAdicionalEMunicoesIniciaisUmaUnicaVez` |
| `CAP-03` Frances Wright | `REPARO_GRATUITO_PORTO_INGLES` | `ReparoGratuitoPortoIngles`; `EfeitosHabilidadesCapitaesTest.cap03FrancesReparaGratuitamenteSoEmPortoIngles` |
| `CAP-04` Cinco de Irapuato | `OURO_ENTERRADO_PORTO_ADICIONAL` | `OuroEnterradoPortoAdicional`; `EfeitosHabilidadesCapitaesTest.cap04CincoDeIrapuatoEnterraERecuperaOuroEmPortosAdicionais` |
| `CAP-05` Meike Beerens | `DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS` | `DadoAdicionalNavegacaoNaoPiratas`; `EfeitosHabilidadesCapitaesTest.cap05MeikeRecebeDadoAdicionalDeNavegacaoEmAtaqueMercante` |
| `CAP-06` Felipe de los Reyes | `MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA` | `MudarLocalImpactoUmaVezPorBatalha`; `EfeitosHabilidadesCapitaesTest.cap06FelipeMudaLocalDeUmImpactoRecebidoUmaVezPorBatalha` |
| `CAP-10` Machiel van Riebeeck | `EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA` | `EvitarImpactoCanhaoPirataUmaVezPorBatalha`; `EfeitosHabilidadesCapitaesTest.cap10MachielEvitaImpactoDePirataUmaVezPorBatalhaAntesDosLocais` |
| `CAP-11` Dominique de Richery | `DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO` | `DuasCartasGloriaSemLimiteMao`; `EfeitosHabilidadesCapitaesTest.cap11DominiqueComecaSemCartasEContinuaSemLimiteDeMao` |
| `CAP-14` Christian Marquis | `IGNORAR_TEMPESTADES` | `IgnorarTempestades`; `EfeitosHabilidadesCapitaesTest.cap14ChristianIgnoraReducaoDeAcaoEImpactosDeTempestade` |

> Esse conjunto é a base de "100% implementada" do plano. Não criar plano para
> esses capitães; alteração neles exige tarefa própria fora deste escopo.

## Perguntas abertas (G0)

| Tarefa | Pergunta (resumo) | Estado |
|---|---|---|
| H01 | O que conta como "pirata"; quem repete os dados; qual o momento da decisão? | ✅ decidida (D-73) |
| H02 | O que é "ausência de recompensas"; quem satisfaz; quais movimentos de navio espanhol e de qual navio? | ✅ decidida (D-74) |
| H03 | A repetição cobre todos os dados ou uma seleção; como o limite de dois rumores se comporta? | ✅ decidida (D-75) |
| H04 | O que acontece na falha do teste de aporte; quais portos/restrições a habilidade abrange? | ✅ decidida (D-76) |
| H05 | Em qual janela a carta extra de carga é obtida em porto francês; depende de espaço/porto? | ✅ decidida (D-77) |
| H06 | A carta extra entra na oferta como item separado ou muda a oferta/preço; quando? | ✅ decidida (D-78) |
| H07 | Quando escolher/recolher cartas descartadas; como interage com o limite de mão; quais descartes? | ✅ decidida (D-79) |

## Decisões tomadas

| ID | Data | Decisão | Motivo | Impacto |
|---|---|---|---|---|
| D-73 | 2026-12-30 | `CAP-07` Sikuma: vale quando um **NPC da categoria `PIRATA`** realiza qualquer teste de Rastrear (qualquer alvo/zona); o **próprio pirata** repete os dados bem-sucedidos do teste dele, **uma vez por teste**, com uso **opcional** decidido pelo dono da habilidade (`USAR_HABILIDADE`/`NAO_USAR`). | Resposta G0 do usuário ao texto-fonte ("obrigar piratas a repetir os dados bem-sucedidos em um teste de Rastrear"). | Gancho movido do rastreio do jogador ativo (`RASTREAR_HABILIDADE_n`/`ContinuacaoRastrearHabilidade` removidos) para o rastreio de NPCs (`verificarRastreioNpcs`, decisão `RASTREAR_PIRATA_HABILIDADE_n`, `ContinuacaoRastrearPirataHabilidade`); catálogo `CAP-07` atualizado. |
| D-79 | 2026-12-30 | `CAP-16` Thomas Nelson: recolha no **início do turno** (mantido); todos os descartes de outros jogadores, inclusive mortes; **só com espaço** no limite de mão (sem descarte obrigatório gerado pela recolha); **pode recolher todas** (decisão encadeada, uma por vez); opção de **recusar** (`NAO_USAR`) que retira as cartas da fila; descarte do próprio Thomas não reentra. | Resposta G0 do usuário; reação imediata foi descartada por exigir refatorar ~25 pontos de descarte. | `processarRecolhaGloriaDescartada`/`executarGloriaRecolha` reescritos; catálogo `CAP-16` e 3 testes atualizados. |
| D-78 | 2026-12-30 | `CAP-15` Percival Whitewood: ao abrir a compra em porto inglês, a oferta mostra **+1 carta** do baralho, comprada pelo **preço normal** (custo fixo de 1 ouro removido); janela = abrir a compra; porão cheio segue regra normal (`COMPRA_INVALIDA`); descontos normais. | G0 do usuário (desambiguado: "oferta normal + 1 carta, todas pelo preço normal"). | `habilidadeOfertaCompraAdicional` considera também `CAP-15`; removido suporte a item de oferta com custo fixo e o parâmetro `custo`; catálogo e teste atualizados. |
| D-77 | 2026-12-30 | `CAP-13` Nicolas Jaurés: ao abrir a compra em porto francês, a oferta mostra **+1 carta** do baralho (6→7; 8→9; 5→6 com Milhares de Produtos; 3→4 na oferta consecutiva; 6→7 na rerrolagem em Santo Domingo), comprável pelas regras/preços normais; não há mais carta gratuita no porão; bônus de 1 ouro por açúcar vendido mantido. | G0 do usuário: a carta adicional é carta extra na oferta, não carga gratuita. | `Partida` passa a ampliar a oferta em 1 e deixa de conceder carga gratuita; catálogo e teste de `CAP-13` atualizados. |
| D-76 | 2026-12-30 | `CAP-12` Alexandre Villon: falha consome a ação, mantém o navio no mar e bloqueia nova tentativa de Aportar no turno; abrange portos bloqueados por recompensa e guerra; Praga (`PORTO_BLOQUEADO`) não é contornada; perícia Influência; teste no movimento de Aportar; reação de glória à falha mantida. | Resposta G0 do usuário confirmando o comportamento atual. | Sem mudança de código; catálogo `CAP-12` atualizado; 1 teste novo (Praga). |
| D-75 | 2026-12-30 | `CAP-09` Frederico de Silva: repetição = **seleção** de dados pelo jogador, uma vez após a rolagem, opcional (seleção vazia = nenhum dado); **somente** na obtenção de rumor em porto (`ATIVIDADE_RUMOR`/`OBTER`); `limiteRumores=2` com troca no terceiro (`RUMOR_ESCOLHA_n`); `pericia` ausente/branco ou `INFLUENCIA`. | Resposta G0 do usuário: confirmou seleção, limite e parâmetro; marcou outros testes de Influência, mas após o mapeamento de custo escolheu manter somente o fluxo de porto. | Sem mudança de código; catálogo `CAP-09` atualizado; 2 testes novos. Outros testes de Influência permanecem fora da habilidade (pendência registrada). |
| D-74 | 2026-12-30 | `CAP-08` Gaspar de Rivera: condição = **jogador dono da habilidade** sem recompensa contra a Espanha (`recompensaDe <= 0`); alvo = **NPC naval espanhol** (`NAVAL` + `ESPANHA`); controle em **qualquer ativação/movimento** de NPC espanhol (evento da rodada, `ativarNpc`/`ativarNpcPorChave`, ganchos); opções = adjacentes + `CANCELAR_MOVIMENTO`; prioridade = primeiro na ordem de turnos. **Não** cobre movimentos de efeitos de carta (`moverNpc`). | Resposta G0 do usuário às perguntas de condição, alvo, alcance e prioridade. | Consulta ao controlador centralizada em `ativarNpcPorChaveInterno`; nova continuação `ContinuacaoNpcEspanholMovimento`; catálogo `CAP-08` atualizado. |

## Descobertas

- **[2026-12-30]** Estado inicial: as 16 habilidades têm estratégia em
  `RegistroHabilidadesCapitao` e `EfeitosHabilidadesCapitaesTest` verde; as 7
  pendências são de **regra/interpretação** (texto-fonte em `docs/capitaes.md`).
- **[2026-12-30]** H01 (Sikuma) — o código atual, em
  `Partida.continuarFluxoAposTesteRastreio`/`executarRastrearHabilidade`,
  **repete os dados bem-sucedidos do próprio teste de Rastrear de Sikuma**
  quando o alvo é pirata. O texto-fonte ("obrigar piratas a repetir os dados
  bem-sucedidos em um teste de Rastrear") pode significar fazer o **pirata**
  repetir os sucessos do teste dele. Confirmar em G0 antes de decidir o ajuste.
- **[2026-12-30]** H02 (Gaspar) — o gancho `jogadorControladorNavioEspanhol`
  só é chamado em `processarAtivacoesDoEvento` (ativação de NPC por evento). A
  API pública `Partida.ativarNpc`/`ativarNpcPorChave` e o caminho de ganchos
  movem NPCs sem esse controle. Confirmar se "quando um navio espanhol se
  move" cobre todos os caminhos.
- **[2026-12-30]** H03 (Frederico) — a decisão `RUMOR_HABILIDADE_n` oferece
  todos os índices de dados como selecionáveis (qualquer subconjunto, inclusive
  todos) e repete uma vez; no terceiro rumor bem-sucedido abre
  `RUMOR_ESCOLHA_n` para escolher qual descartar (mantendo dois).
- **[2026-12-30]** H04 (Alexandre) — falha do aporte consome a ação, bloqueia
  nova tentativa de Aportar no mesmo turno (`falhaAportar`) e mantém o navio no
  mar; o bloqueio por Praga (`PORTO_BLOQUEADO`) não é contornado pela
  habilidade.
- **[2026-12-30]** H05 (Nicolas) — a carta extra é concedida ao **abrir a
  compra** em porto francês, uma vez por ação, somente se houver espaço livre
  no porão; o bônus de açúcar é aplicado na venda.
- **[2026-12-30]** H06 (Percival) — a carta extra é inserida como primeiro item
  da oferta de compra, custo fixo de 1 ouro, sem alterar os preços normais; sem
  espaço no porão a compra do item extra é rejeitada.
- **[2026-12-30]** H07 (Thomas) — D-79: a recolha deixa de ser automática
  (1 carta) ou de exceder o limite: sempre decide, só com espaço no limite,
  encadeando até encher; recusa remove da fila. Reação imediata ao descarte
  foi descartada pelo usuário (exigiria suspender ~25 fluxos de descarte).
- **[2026-12-30]** H06 (Percival) — D-78 alinhou o `CAP-15` ao modelo do
  `CAP-13`: +1 carta na oferta de compra do porto inglês a preço normal; o
  item de oferta com custo fixo (`AcaoPorto.ItemOferta.custoFixo/habilidade`)
  e o parâmetro `custo` foram removidos por não terem mais produtor.
- **[2026-12-30]** H05 (Nicolas) — D-77 mudou a semântica da habilidade: a
  carta extra é um item a mais na oferta de compra do porto francês
  (`tamanhoOfertaCompra`/Milhares de Produtos/rerrolagem + 1), não carga
  gratuita no porão; o bônus de açúcar permanece.
- **[2026-12-30]** H04 (Alexandre) — decisão D-76 confirmou todo o
  comportamento atual; único ajuste foi o texto do catálogo e um cenário de
  Praga em `EfeitosHabilidadesCapitaesTest`.
- **[2026-12-30]** H03 (Frederico) — decisão D-75 confirmou o comportamento
  atual (seleção de dados, limite 2 rumores, parâmetro `pericia`) e restringiu
  a habilidade à obtenção de rumor em porto. Pontos de Influência fora do
  escopo: venda com Donaldo Doze Bolsos (`executarVendaPorto`), revelação de
  "Um empregador desesperado" (`aplicarConclusaoMissao`), missão com requisito
  de Influência e investigar rumor no mar; cobri-los exige refatorar os dois
  primeiros pipelines para retomar após a decisão.
- **[2026-12-30]** H02 (Gaspar) — decisão D-74 aplicada: a consulta ao
  controlador foi centralizada em `ativarNpcPorChaveInterno`, cobrindo
  `ativarNpc`/`ativarNpcPorChave` e ganchos; o caminho do evento da rodada
  mantém `ContinuacaoNpcEspanhol`. **Limitação:** ativações disparadas dentro
  do efeito do evento (`ativarNpcsDoEvento`, "Muito quieto") rodam com
  `permitirControle=false` porque o pipeline de `EfeitoEvento` é síncrono e
  não pode ser suspenso; evoluir exige refatorar esse pipeline.
- **[2026-12-30]** H01 (Sikuma) — decisão D-73 aplicada: o teste de Rastrear
  de um NPC pirata é interceptado em `Partida.processarRastreioNpcs`; a
  decisão `RASTREAR_PIRATA_HABILIDADE_n` é aberta ao dono da habilidade e a
  continuação retoma o loop no próximo candidato. O rastreio do próprio
  jogador não oferece mais a habilidade.
- **[2026-12-30]** H07 (Thomas) — a recolha é processada no **início do turno**
  de Thomas: coleta automática se houver 1 carta, escolha `GLORIA_RECOLHA_n`
  se houver várias (uma por turno); excedente acima do limite abre descarte
  obrigatório e a carta descartada não volta para a fila de recolha.

## Bloqueios e perguntas abertas

Formato ao registrar:

- **[BLOQUEIO HNNN — AAAA-MM-DD]** descrição, evidência, pergunta objetiva,
  opções consideradas, impacto de cada opção.

## Handoff para a próxima subtarefa

- **Plano fechado:** H01..H07 concluídas (D-73..D-79). Nenhuma subtarefa
  pendente.
- **Fechamento de onda:** `mvn -B -o test -Dmaven.test.failure.ignore=true` na
  raiz — versão `0.0.22` e tag `v0.0.22`. Falhas pré-existentes em `f1fc1411`
  (verificadas em worktree do commit base): 7 no `mermar-core`, 3 no
  `mermar-rede-adapter` e 2 no `plugin-mermar` (`CartasCatalogoPanelTest`);
  `MenuAcoesFlutuanteTest` falha de forma intermitente (animação).
- **Pendências registradas fora do escopo:**
  - `CAP-08`: ativações dentro do efeito "Muito quieto" não suspendem
    (`permitirControle=false`).
  - `CAP-09`: Influência fora da obtenção de rumor (Donaldo na venda,
    "Um empregador desesperado", missão com requisito de Influência,
    investigar rumor no mar) não usa a habilidade.
  - `CAP-13`/`CAP-15`: cenários de Milhares de Produtos/compra consecutiva
    não têm teste dedicado (a fórmula de ampliação é única).
- **Validação:** `mvn -B -pl mermar-core test`,
  `mvn -B -o -pl plugin-mermar -am test`; `mvn -B test` na raiz no fechamento
  de onda. Falhas herdadas no código base (não relacionadas a este plano):
  `CatalogoSessao05Test`, `CatalogoTest`, `EventoNpcTest`, `MovimentoTest` (2),
  `PartidaVisaoTest`, `RumorEfeitosTest` (core); `CartasCatalogoPanelTest` (2)
  e `MenuAcoesFlutuanteTest` (plugin).

## Registro de execução

Entradas append-only, uma por subtarefa, no formato abaixo.

### [2026-12-30] Abertura do plano

- Objetivo: criar o plano de implementação das habilidades especiais de capitão
  com pendência de confirmação, um arquivo de plano por habilidade, orquestrador
  sequencial e memória viva.
- Alterações (arquivos): novo diretório
  `docs/plano/habilidades-capitaes/` com `README.md`,
  `00-orquestracao.md`, `00-memoria.md` e 7 arquivos de plano (`H01..H07`).
  Nenhum código de produção/teste ou catálogo alterado.
- Inventário usado: `docs/capitaes.md` (16 capitães; 7 com pendência explícita;
  9 sem pendência), `capitaes.xml`, estratégias em
  `dominio/efeito/capitao`, `Partida`/`Preparacao` e
  `EfeitosHabilidadesCapitaesTest`.
- Decisões tomadas: nenhuma (D-73+ reservadas; a primeira é de H01).
- Pendências/riscos: as 7 decisões são de regra e precisam de `ask_user`; H01
  tem indício de divergência semântica que pode exigir reescrita do fluxo de
  rastreio.
- Próximo passo: H01 — perguntar G0 de Sikuma e comparar com o comportamento
  atual.

### [2026-12-30] H01 — `CAP-07` Sikuma (`REPETIR_SUCESSOS_RASTREAR_PIRATAS`)

- Objetivo: decidir (G0) e implementar a regra da habilidade de Sikuma.
- Decisão: **D-73** — NPC `PIRATA` realizando qualquer teste de Rastrear;
  o pirata repete os dados bem-sucedidos do próprio teste, uma vez por teste,
  com uso opcional do dono da habilidade.
- Alterações (arquivos):
  - `Partida`: `verificarRastreioNpcs` desdobrado em `processarRastreioNpcs`,
    `abrirDecisaoRepetirSucessosRastrearPirata`, `processarSucessoRastreioNpc`
    e `concluirRastreioNpcs`; novo handler
    `executarRastrearPirataHabilidade`; removidos
    `habilidadeRepetirSucessosRastrear`, `executarRastrearHabilidade` e o
    gancho em `continuarFluxoAposTesteRastreio`.
  - `ContinuacaoDecisao`: `ContinuacaoRastrearHabilidade` substituída por
    `ContinuacaoRastrearPirataHabilidade` (candidatos, próximo índice,
    encontros já confirmados, teste original e índices de sucessos).
  - Estratégia `RepetirSucessosRastrearPiratas`/`RastrearPirataHabilidade`:
    assinatura mantida; documentação atualizada (alvo = NPC pirata).
  - `capitaes.xml` item `CAP-07`: texto sem a frase de pendência.
  - `EfeitosHabilidadesCapitaesTest`: 4 cenários de `CAP-07` (usar, recusar,
    sem sucesso, rastreio do próprio jogador não dispara).
- Validação: `mvn -B -pl mermar-core test` (7 falhas herdadas no código base,
  não relacionadas); `mvn -B -o -pl plugin-mermar -am test` (3 falhas herdadas).
- Evidência: cenários acima verdes em `EfeitosHabilidadesCapitaesTest`.
- Riscos/pendências: nenhum bloqueio.
- Próximo passo: H02 — `CAP-08` Gaspar de Rivera (G0 sobre condição
  "ausência de recompensas").

### [2026-12-30] H02 — `CAP-08` Gaspar de Rivera (`CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL`)

- Objetivo: decidir (G0) e centralizar o controle do movimento de NPC
  espanhol.
- Decisão: **D-74** (ver tabela de decisões). Exclusão: movimentos de efeitos
  de carta (`moverNpc`).
- Alterações (arquivos):
  - `Partida`: `ativarNpcPorChaveInterno(chave, direcao, permiteControle)`
    consulta o controlador e abre `NPC_ESPANHOL_n`;
    `opcoesControleNpcEspanhol`/`abrirDecisaoControleNpcEspanhol` e
    `aplicarMovimentoNpcEspanhol` compartilhados; handler
    `executarNpcEspanholMovimento`; `ativarNpcsDoEvento` com
    `permiteControle=false` (limitação do efeito de evento).
  - `ContinuacaoDecisao`: nova `ContinuacaoNpcEspanholMovimento`.
  - `capitaes.xml` item `CAP-08`: texto sem a frase de pendência.
  - `EfeitosHabilidadesCapitaesTest`: 4 cenários novos de `CAP-08` (ativação
    avulsa com direção, cancelamento avulso, NPC não espanhol, prioridade).
- Validação: `mvn -B -o -pl mermar-core test` (7 falhas herdadas no código
  base, não relacionadas); mesmo conjunto de falhas do baseline.
- Riscos/pendências: Muito quieto (`ativarNpcsDoEvento`) não suspende para a
  decisão; registrado como limitação.
- Próximo passo: H03 — `CAP-09` Frederico de Silva.

### [2026-12-30] H03 — `CAP-09` Frederico de Silva (`DOIS_RUMORES_E_REPETIR_INFLUENCIA`)

- Objetivo: decidir (G0) o alcance da repetição e o limite de rumores.
- Decisão: **D-75** (ver tabela de decisões). Comportamento atual confirmado;
  habilidade restrita à obtenção de rumor em porto.
- Alterações (arquivos):
  - `capitaes.xml` item `CAP-09`: texto sem a frase de pendência.
  - `EfeitosHabilidadesCapitaesTest`: cenários de `NAO_USAR` e de
    `USAR_HABILIDADE` sem seleção (teste original mantido).
- Validação: `mvn -B -o -pl mermar-core test` (7 falhas herdadas no código
  base, não relacionadas).
- Riscos/pendências: outros testes de Influência fora do escopo (Donaldo na
  venda, empregador desesperado, missão com requisito de Influência,
  investigar rumor no mar).
- Próximo passo: H04 — `CAP-12` Alexandre Villon.

### [2026-12-30] H04 — `CAP-12` Alexandre Villon (`ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA`)

- Objetivo: decidir (G0) falha e restrições de portos.
- Decisão: **D-76** — comportamento atual confirmado integralmente.
- Alterações (arquivos):
  - `capitaes.xml` item `CAP-12`: texto sem a frase de pendência.
  - `EfeitosHabilidadesCapitaesTest`: cenário de Praga (porto bloqueado não é
    contornado).
- Validação: `mvn -B -o -pl mermar-core test` (7 falhas herdadas no código
  base, não relacionadas).
- Riscos/pendências: nenhum bloqueio.
- Próximo passo: H05 — `CAP-13` Nicolas Jaurés.

### [2026-12-30] H05 — `CAP-13` Nicolas Jaurés (`CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR`)

- Objetivo: decidir (G0) a janela/semântica da carta extra de carga em porto
  francês.
- Decisão: **D-77** — a carta extra é **+1 na oferta de compra** do porto
  francês (compra normal), não carga gratuita no porão; bônus de açúcar
  mantido.
- Alterações (arquivos):
  - `Partida`: `executarCompraPorto` soma 1 ao tamanho da oferta quando
    `habilidadeOfertaCompraAdicional` aplica; removida
    `concederCargaExtraFrancesa`; `executarRerolarOfertaCompra` soma +1;
    `consultaAbertaResultado` informa `habilidade` (sem `cargaExtra`).
  - `capitaes.xml` item `CAP-13`: texto da decisão.
  - Javadocs das estratégias `CargaAdicionalPortoFrancesEOuroExtraAcucar` e
    `CargaExtraGratuitaPortoHabilidade`.
  - `EfeitosHabilidadesCapitaesTest`: cenário completo de `CAP-13` reescrito.
- Validação: `mvn -B -o -pl mermar-core test` (7 falhas herdadas no código
  base, não relacionadas).
- Riscos/pendências: cenários de Milhares de Produtos/compra consecutiva não
  têm teste dedicado (a fórmula é única).
- Próximo passo: H06 — `CAP-15` Percival Whitewood.

### [2026-12-30] H06 — `CAP-15` Percival Whitewood (`COMPRAR_CARGA_EXTRA_PORTO_INGLES`)

- Objetivo: decidir (G0) a interação da carta extra com a oferta e preços.
- Decisão: **D-78** — oferta normal +1 carta no porto inglês a preço normal;
  custo fixo de 1 ouro removido.
- Alterações (arquivos):
  - `Partida`: `habilidadeOfertaCompraAdicional` cobre `CAP-13` e `CAP-15`;
    removidos `criarOfertaCargaExtraIngles`, `custoExtra`/`habilidadeExtra` do
    JSON de compra e o branch de item extra em `ofertaJson`.
  - `AcaoPorto.ItemOferta`: sem `custoFixo`/`habilidade`/`ofertaExtra`.
  - `CompraCargaExtraPortoHabilidade`/`ComprarCargaExtraPortoIngles`: sem
    `custo`.
  - `HabilidadeCapitao.EfeitoProvisorio` e `capitaes.xml` (`CAP-15`): sem o
    parâmetro `custo`; texto da decisão.
  - `EfeitosHabilidadesCapitaesTest`: cenário de `CAP-15` reescrito.
- Validação: `mvn -B -o -pl mermar-core test` (7 falhas herdadas no código
  base, não relacionadas).
- Riscos/pendências: nenhum bloqueio.
- Próximo passo: H07 — `CAP-16` Thomas Nelson.

### [2026-12-30] H07 — `CAP-16` Thomas Nelson (`PEGAR_CARTAS_GLORIA_DESCARTADAS`)

- Objetivo: decidir (G0) momento, limite de mão e alcance da recolha.
- Decisão: **D-79** — início do turno; só com espaço no limite; pode recolher
  todas (encadeado); opção de recusar (sai da fila).
- Alterações (arquivos):
  - `Partida`: `processarRecolhaGloriaDescartada` (sempre decisão com
    `NAO_USAR`, checagem de espaço no limite) e `executarGloriaRecolha`
    (recusa remove da fila; encadeia próxima oferta).
  - `capitaes.xml` item `CAP-16` e javadoc de `PegarCartasGloriaDescartadas`.
  - `EfeitosHabilidadesCapitaesTest`: 3 cenários de `CAP-16` reescritos.
- Validação: `mvn -B -o -pl mermar-core test` (7 falhas herdadas no código
  base, não relacionadas).
- Riscos/pendências: nenhum bloqueio.
- Próximo passo: fechamento de onda (versão v0.0.22 e tag).

### [2026-12-30] Fechamento de onda — versão v0.0.22 e tag

- Objetivo: validar o plano completo e publicar a versão localmente.
- Alterações (arquivos): poms dos 9 módulos/reator (`0.0.21` → `0.0.22`).
- Validação (`mvn -B -o test -Dmaven.test.failure.ignore=true`):
  - `nexusmod-network-api` 13/13, `nexusmod-network-rpc` 32/32,
    `plugin-nexusmod-network` ok;
  - `mermar-core` 1144 testes, 7 falhas pré-existentes (`CatalogoSessao05Test`,
    `CatalogoTest`, `EventoNpcTest`, `MovimentoTest` (2), `PartidaVisaoTest`,
    `RumorEfeitosTest`);
  - `mermar-rede-adapter` 57 testes, 3 falhas pré-existentes
    (`AdaptadorPartidaRemotaTest`, `ConsistenciaRedeFase14Test`,
    `TabuleiroRedeTest`);
  - `plugin-mermar` 586 testes, 2 falhas pré-existentes
    (`CartasCatalogoPanelTest`); `MenuAcoesFlutuanteTest` intermitente.
  - Todas as falhas acima foram confirmadas no worktree de `f1fc1411`.
- Decisões: D-73..D-79 registradas; nenhuma nova.
- Riscos/pendências: itens listados no Handoff (CAP-08 Muito quieto, CAP-09
  Influência fora de porto, CAP-13/15 sem testes de borda dedicados).
- Próximo passo: nenhum (plano fechado).
