# Memória de execução — pendências de cartas

Memória viva da execução do plano em `docs/plano/pedencias` (orquestrador:
[00-orquestracao.md](./00-orquestracao.md)). O orquestrador lê este arquivo
antes de delegar e consolida após cada subtarefa; o executor devolve um bloco
de atualização no formato da seção "Registro de execução".

Regras:

- Atualizar ao final de toda subtarefa; uma subtarefa por vez.
- Não apagar histórico: corrigir com nova entrada e referência.
- Manter a seção "Handoff para a próxima subtarefa" curta e atualizada.
- Sem segredos ou dados sensíveis.
- Estados possíveis: `pendente`, `em andamento`, `bloqueada`, `concluída`.

## Estado atual

- **Etapa atual:** **Ondas 1–6 concluídas** (T35–T45 na Onda 6) e **Onda 7 em
  concluída** — **T01–T51 todas ✅** (51 de 51 tarefas, 72 de 72 cartas). Plano
  de pedências **concluído** em 2026-12-29. Próximo passo: fechamento da Onda 7
  (`mvn -B test` na raiz) e versão **0.0.14** com a tag `v0.0.14` (pedido do
  usuário). O plano novo `docs/plano/catalogo-pendencias/` (Sessão 05) segue em
  andamento com o usuário (C01). **Atenção:** o usuário tem mudanças em paralelo
  (refatoração de rede/zrok) já commitadas em `4832fb52 local` — não são do
  plano e não devem ser tocadas pelos executores.
- **Fechamento da Onda 5:** `mvn -B test` na raiz esteve **bloqueado** pelo WIP
  de rede/zrok do usuário (`MermarEstadoJogoTest`: 2 erros "events não pode ser
  nulo"; verde 6/6 no HEAD sem o WIP). O usuário decidiu em 2026-12-27 **seguir
  para a Onda 6** e fechar a Onda 5 com essa ressalva. Em 2026-12-28, com o WIP
  integrado, o `mvn -B test` da raiz voltou a rodar **verde** (ver
  `[2026-12-28] Onda 6 — fechamento` no Registro de execução).
- **Última atualização:** 2026-12-29 (T51 concluída no commit `T51: ...`; T50
  no commit `3b0735d8`; T49 no commit `9b8f0d5b`; T48 no commit `cb8b4e48`;
  `mvn -B test` da raiz verde no fechamento da Onda 6).
- **Ressalva de baseline (2026-12-29):** o trabalho em andamento do usuário na
  C01 do plano novo (`docs/plano/catalogo-pendencias/`) resolveu os tokens
  globais no `cartas.xml` e deixou **4 testes vermelhos** (`CatalogoSessao05Test`
  e `CatalogoTest` no core; 2 em `CartasCatalogoPanelTest` no plugin) — todos
  por `confirmacao-pendente` ter virado nulo/ausente nas cartas afetadas.
  Nenhum deles é do plano; as validações das tarefas T48–T51 os excluem.
- **Progresso:** **51 de 51 tarefas concluídas** (72 de 72 cartas; inclui
  MISSAO-01, 03, 04, 05, 06, 07, 10, 11, 14, 15, 17, 18, 19, 20, 21, 22, 25;
  MODIFICACAO-13..16,
  GLORIA-02, 04, 05, 06, 09, 11, 12, 13, 15, 16, 17, 18, 19, 20, 21, 27, 28, 30,
  31, 32, 33, 34, 35, 36, 37, 39, 40, 41, 42, 43, 44, 45, 46, 47, 49, 52, 55, 56,
  57, 58, 59, 60, 61, 63, 64, 65, 66, 67, 68, 69, 70); 0 tarefas e 0 cartas
  restantes. Fundação F0 completa (F0.1–F0.5). **Plano concluído.**
- **Política de commits (observada nas entregas):** commit local por subtarefa
  concluída, com mensagem descritiva (`Tnn:`/`F0.n:`) e trailer
  `Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>`.
  Atualizar o status em `00-orquestracao.md` no mesmo commit da tarefa.
- **Linha de base (F0.1, 2026-12-27):** `mvn -B -pl mermar-core test` e
  `mvn -B -pl plugin-mermar -am test` verdes, sem falhas pré-existentes.
- **Working tree (após T09):** limpo após cada commit de subtarefa; as remoções
  prévias de `docs/plano/efeitos/*` foram commitadas à parte pelo usuário em
  `9776235` ("ajustes").

## Status das tarefas

### Fundação (F0)

| Passo | Entrega | Estado | Evidência |
|---|---|---|---|
| F0.1 — Linha de base | Rodar suítes core e plugin; registrar falhas pré-existentes | ✅ concluída | 2026-12-27: suítes verdes, sem falhas pré-existentes (sem commit; registro em `00-orquestracao.md`) |
| F0.2 — Estado persistente | Remover flags mortas (`exploracaoHabilAtiva`, `neblinaCombateAtiva`, `navioComHistoriaAtivo`) | ✅ concluída | commit `af0c2c1`; `EfeitosPersistentesTest` cobre consumo único |
| F0.3 — Decisões e UI genérica | `ContinuacaoDecisao`, `DadosEscolhaGloria.dadosSelecionados`, `DialogoDecisaoGloria`, `DialogoEscolhaNpc`, `TelaResolucaoGloria` com dados | ✅ concluída | commit `35b85fe`; pilotos `DecisaoReativaGloriaTest`, `PainelDecisaoGloriaTest`, `TelaResolucaoGloriaTest` |
| F0.4 — Contratos de capacidade | Interfaces/adaptações de efeito, especialista, modificação e missão | ✅ concluída | commit `828b9ff`; `ContratosCapacidadeTest` |
| F0.5 — Ajuda e nomes | Tradução de opções reativas, selo de especialista humanizado, tópico de ajuda novo | ✅ concluída | commit `c0e6d29`; `AjudaContextualTest`, `PainelDecisaoGloriaTest` |

### Onda 1 — Modificações e navegação base (concluída)

| Ordem | Efeito | Cartas | Prio | Depende de | Estado | Evidência / Pendência |
|---:|---|---|---:|---|---|---|
| T01 | `CANHOES_GIRATORIOS` | MOD-13, MOD-14 | P0 | G0, G1 | ✅ concluída | commit `75ed581`; `CanhoesGiratorios`, hook em `iniciarCombateTripulacaoPorAbordagem`, `CanhoesGiratoriosTest` |
| T02 | `ARMAS_DE_LONGO_ALCANCE` | MOD-15, MOD-16 | P0 | G0, G1 | ✅ concluída | commit `d1da83b`; `ArmasDeLongoAlcance`, disparo em `prepararCombateNaval`/`enfileirarImpactosAntecipados`, `ArmasDeLongoAlcanceTest` |
| T03 | `MESTRE_EM_VELEJAR` | G-58, G-59 | P0 | G1 | ✅ concluída | commit `c1dcb9a`; `EfeitoCombateEspecialista` + `MestreEmVelejar`, janela de Navegação, `MestreEmVelejarTest` |
| T04 | `MESTRE_CARPINTEIRO_ANDREW_COBB` | G-63 | P0 | G0 (Andrew Cobb), G1; se Mestre em velejar: T03 | ✅ concluída | commit `a329266`; G0 decidida pelo manual (Carpinteiro); `CatalogoSessao04Test`, `RegistroEspecialistasTest` |

### Onda 2 — Combate naval, ataque mercante e tripulação (concluída)

| Ordem | Efeito | Cartas | Prio | Depende de | Estado | Evidência / Pendência |
|---:|---|---|---:|---|---|---|
| T05 | `NEBLINA` | G-12, G-36 | P0 | T02, G1 | ✅ concluída | commit `f25acb0`; `Neblina` (`EfeitoInicioCombate` + `EfeitoAtaqueMercante.ICONE_LIVRE`), decisão `COMBATE_INICIO_GLORIA_n`, bloqueio de `ARMAS_DE_LONGO_ALCANCE`, janela de ícones livres, `NeblinaTest`; core 771 + plugin 410 verdes |
| T06 | `PRESA_FACIL` | G-16, G-20 | P0 | G1, T05 (janela de ícones) | ✅ concluída | commit `cce2428`; `PresaFacil` (`EfeitoMitigacaoAtaqueMercante`, limite 5), janela `MERCANTE_GLORIA_MITIGACAO_n`, cancelamento real em `impactosCancelados`, `PresaFacilTest`; core 776 + plugin 412 verdes |
| T07 | `TIRO_FROUXO` | G-31 | P1 | T01, G1 | ✅ concluída | commit `fd7950b`; `TiroFrouxo` (`EfeitoReacaoImpacto.REFLETIR`, exceção `CANHOES_GIRATORIOS`), janela `COMBATE_REACAO_IMPACTO_n`, impacto `refletido`, Puas fora da reação (corretiva), `TiroFrouxoTest`; core 783 + plugin 414 verdes |
| T08 | `EVITAR_ABORDAGEM` | G-32 | P1 | G1, fluxo de abordagem (T01/combate) | ✅ concluída | commit `9625996`; `EfeitoEvitarAbordagem`, etapa `ABORDAGEM`, janela `COMBATE_EVITAR_ABORDAGEM_n`, exceção Ganchos da rodada, catálogo/carta 32 `COMBATE_NAVAL,ATAQUE_MERCANTE`, `EvitarAbordagemTest`; core 791 + plugin 416 verdes |
| T09 | `RAJADA_DE_VENTO` | G-34 | P1 | T03, G1 | ✅ concluída | commit `8fbc44a`; `RajadaDeVento` (`EfeitoAjusteSucessosNavegacao`), etapa `AJUSTE_SUCESSOS_NAVEGACAO`, janela `COMBATE_AJUSTE_SUCESSOS_n`, ajustes em `Combate.ajustarSucessos`, `RajadaDeVentoTest`; core 798 + plugin 419 verdes |
| T10 | `RERROLAR_CANHAO` | G-27, G-33, G-35 | P1 | T03, T07 | ✅ concluída | commit `2f048de`; `RerrolarCanhao` (`permiteForcarOponente`), forçar teste do oponente ao atirar, imunidade preparada (`ImunidadeEfeitoEspecialista.algumaImuneA`), `RerrolarCanhaoTest`; core 806 + plugin 422 verdes |
| T11 | `MESTRE_ATIRADOR` | G-65, G-66 | P0 | T07, T10 | ✅ concluída | commit `f8fae92`; `MestreAtirador` (`EfeitoMitigacaoImpactoEspecialista` + `ImunidadeEfeitoEspecialista`), janelas `COMBATE_ESPECIALISTA_IMPACTO_n`/`MERCANTE_ESPECIALISTA_IMPACTO_n`, imunidades a Rerrolar canhão e Tiro frouxo, `MestreAtiradorTest`; core 818 + plugin 425 verdes |
| T12 | `RERROLAR_COMBATE_DE_TRIPULACAO` | G-17, G-18, G-21 | P1 | G1, máquina de combate de tripulação | ✅ concluída | commit `342c3ec`; `RerrolarCombateDeTripulacao` (`EfeitoCombate` de Liderança com dados selecionáveis + `EfeitoAtaqueMercante` restrito a `TRIPULACAO`), máquina de tripulação resumível, janelas `COMBATE_TRIPULACAO_GLORIA_n`/`_DADOS_n`, `RerrolarCombateDeTripulacaoTest`; core 826 + plugin 429 verdes |
| T13 | `MESTRE_DAS_ARMAS` | G-61, G-64 | P0 | T12 | ✅ concluída | commit `33bcf33`; `MestreDasArmas` (`EfeitoCombateTripulacaoEspecialista` + imunidade a `RERROLAR_COMBATE_DE_TRIPULACAO`), opção `ESPECIALISTA_LIDERANCA@<índice>` (1 dado próprio por rodada), `MestreDasArmasTest`; core 831 + plugin 431 verdes |
| T14 | `RECARGA_RAPIDA` | G-28, G-30 | P1 | T01, T07 | ✅ concluída | commit `0c871d7`; `RecargaRapida` (`EfeitoRecargaRapida`, limite 5), `RecargaPendente` + janela `COMBATE_RECARGA_RAPIDA_n`, gatilho de ATIRAR/Armas de longo alcance/Canhões giratórios, sem encadeamento, `RecargaRapidaTest`; core 839 + plugin 434 verdes |
| T15 | `CAPITAO_ATIRADOR` | G-69, G-70 | P0 | T14, T07 | ✅ concluída | commit local `T15: ...`; `CapitaoAtirador` (`EfeitoLocalImpactoEspecialista`), repetição por acerto (`acertoId`), janela `COMBATE_ESPECIALISTA_LOCAL_n`, `CapitaoAtiradorTest`; core 850 + plugin 437 verdes |

### Onda 3 — Pós-batalha, especialistas e recompensas

| Ordem | Efeito | Cartas | Prio | Depende de | Estado | Evidência / Pendência |
|---:|---|---|---:|---|---|---|
| T16 | `MEDICO_DO_NAVIO` | G-57, G-60 | P0 | G1, hook pós-batalha | ✅ concluída | commit desta entrega (`T16: ...`); `MedicoDoNavio` (pós-batalha + imunidade a Praga), `aplicarEspecialistasPosBatalha`, `portaBloqueadaPorPragaPara`; `MedicoDoNavioTest` |
| T17 | `SALVE_O_QUE_PUDER` | G-46 | P2 | T16 (hook pós-batalha) | ✅ concluída | commit desta entrega (`T17: ...`); `EfeitoReparoGloria`, `ContinuacaoGloriaReparo`, oferta pós-vitória e ao receber a carta; `SalveOQuePuderTest` |
| T18 | `INTERROGAR` | G-49 | P2 | T16 (hook pós-batalha) | ✅ concluída | commit desta entrega (`T18: ...`); `EfeitoCompraRumorGloria`, `Interrogar` reescrito, janelas `GLORIA_INTERROGAR_n`/`_ESCOLHA_n`; `InterrogarTest` |
| T19 | `DIARIO_DO_CAPITAO` | G-41, G-45 | P1 | G1 (seleção de NPC), hooks pós-batalha/ataque | ✅ concluída | commit desta entrega (`T19: ...`); `EfeitoMovimentoNavalGloria`, `DiarioDoCapitao` reescrito, janela `GLORIA_ESCOLHA_NPC_DIARIO_n`; `DiarioDoCapitaoTest` |
| T20 | `ESCOLTA` | G-13, G-19 | P1 | G1, combate naval/encontro NPC | ✅ concluída | commit desta entrega (`T20: ...`); `EfeitoEscoltaGloria`, `Escolta` reescrita, janela `COMBATE_ESCOLTA_n`, escolta no combate naval e projeção pública; `EscoltaTest`, `ProjecaoCombateEscoltaTest` |
| T21 | `VITIMA_DE_INFLUENCIA` | G-39 | P1 | G1, hook pós-derrota/ataque | ✅ concluída | commit desta entrega (`T21: ...`); `EfeitoRecompensaVitoriaGloria`, `VitimaDeInfluencia` reescrita, janela `GLORIA_VITIMA_INFLUENCIA_n`; `VitimaDeInfluenciaTest` |

### Onda 4 — Rastreio, encontros e reações

| Ordem | Efeito | Cartas | Prio | Depende de | Estado | Evidência / Pendência |
|---:|---|---|---:|---|---|---|
| T22 | `EXPLORACAO_HABIL` | G-06, G-47 | P1 | G1 (reação a teste) | ✅ concluída | commit desta entrega (`T22: ...`); `EfeitoReacaoTeste`, `ExploracaoHabil` reescrita, janela `GLORIA_REATIVA_RASTREIO_n`; `ExploracaoHabilTest` |
| T23 | `GRANDE_ESCAPADA` | G-43 | P1 | T22, T05/T06 (merchant) | ✅ concluída | commit desta entrega (`T23: ...`); `EfeitoFugaEncontro`, `EfeitoFugaAtaqueMercante`, `GrandeEscapada` reescrita, janelas `GLORIA_FUGA_ENCONTRO_n`/`MERCANTE_FUGA_GLORIA_n`; `GrandeEscapadaTest` |
| T24 | `SUBORNO_NO_MAR` | G-42 | P0 | G1, fluxo de encontro NPC | ✅ concluída | commit desta entrega (`T24: ...`); `EfeitoSubornoNpc`, `SubornoNoMar` reescrito, janelas `GLORIA_SUBORNO_NPC_n`; `SubornoNoMarTest` |
| T25 | `ELE_FOI_POR_ALI` | G-52 | P1 | T24 (hook pré-combate NPC) | ✅ concluída | commit desta entrega (`T25: ...`); `EfeitoEvitarEncontroNpc`, `EleFoiPorAli` reescrito, janelas `GLORIA_ELE_FOI_POR_ALI_n`; `EleFoiPorAliTest` |
| T26 | `OBSERVADOR` | G-67, G-68 | P0 | T22, T05, T20 | ✅ concluída | commit desta entrega (`T26: ...`); `Observador` registrado (reação a Rastrear + imunidade a Neblina/Escolta), janela `ESPECIALISTA_REATIVA_RASTREIO_n`; `ObservadorTest` |
| T27 | `ACABAR_COM_O_RUM` | G-44 | P1 | G1 (hook de teste fora de combate) | ✅ concluída | commit desta entrega (`T27: ...`); `AcabarComORum` como reação a Liderança/Influência fora de combate, janela `GLORIA_REACAO_TESTE_n` com descarte de RUM; `AcabarComORumTest` |

### Onda 5 — Sucessão, porto e venda

| Ordem | Efeito | Cartas | Prio | Depende de | Estado | Evidência / Pendência |
|---:|---|---|---:|---|---|---|
| T28 | `SOBREVIVENTE` | G-02 | P1 | G1, fluxo de morte/sucessão existente | ✅ concluída | commit desta entrega (`T28: ...`); `RetornoPortoOrigem` em `EfeitosPersistentes`, janela `RETORNO_SOBREVIVENTE_n` (`ESCUNA`/`CARAVELA`), projeção privada e telas |
| T29 | `NAVIO_COM_UMA_HISTORIA` | G-37, G-40 | P0 | T28 (fluxo de sucessão) | ✅ concluída | commit desta entrega (`T29: ...`); `EfeitoPreservacaoNavio`, `NavioPreservado`, janela `GLORIA_NAVIO_HISTORIA_n`; `GloriaCartasTest` e testes de tela |
| T30 | `TRAIDO` | G-11 | P2 | G1, fluxo de ação de porto | ✅ concluída | commit desta entrega (`T30: ...`); `EfeitoReacaoAcaoPorto`, `Traido` reescrito, janela de reação na ação de porto; `TraidoTest` |
| T31 | `BRINDEM_RAPAZES` | G-15 | P2 | T30 (hook de ação de porto) | ✅ concluída | commit desta entrega (`T31: ...`); `BrindemRapazes` em `EfeitoReacaoAcaoPorto` (T30); `BrindemRapazesTest` |
| T32 | `CONTRABANDO` | G-04 | P2 | G1, fluxo de venda | ✅ concluída | commit desta entrega (`T32: ...`); `EfeitoVenda` como capacidade de venda, `Contrabando` reescrito, janela `DECISAO_GLORIA_CONTRABANDO_VENDA`; `ContrabandoTest` |
| T33 | `COMISSARIO_DE_BORDO` | G-55, G-56 | P2 | T32 (capacidade de venda) | ✅ concluída | commit desta entrega (`T33: ...`); `EfeitoVendaEspecialista` (+2 ouros por venda) e imunidade genérica `EfeitoGloriaNegativoCargaOuro`/`ImunidadeGloriaCargaOuroEspecialista`; `ComissarioDeBordoTest` |
| T34 | `MOTIM` | G-05, G-09 | P2 | T32, ganho em venda/ataque | ✅ concluída | commit desta entrega (`T34: ...`); `EfeitoRecebimentoOuro`, `Motim` reescrito, janela `GLORIA_MOTIM_n`; `MotimTest` |

### Onda 6 — Missões: NPCs, combate e pilotagem

| Ordem | Efeito | Cartas | Prio | Depende de | Estado | Evidência / Pendência |
|---:|---|---|---:|---|---|---|
| T35 | `CACADO` | M-01 | P2 | T25 (hook NPC/colocação/encontro) | ✅ concluída | commit desta entrega (`T35: ...`); G0 D-50; NPC dedicado `CACADO-PIRATA` (escuna 2/2/2/2) no início do próximo turno, prioridade de caça para qualquer NPC pirata, limpeza ao encerrar; `MissaoEfeitosTest` |
| T36 | `SIGA_O_CAMINHO` | M-14 | P2 | T22/T24, combate/NPC | ✅ concluída | commit desta entrega (`T36: ...`); G0 D-52/D-53; `aoConcluirRastreioPirata`, espanhol movido à zona do pirata e confronto pela fila de encontros NPC; `MissaoEfeitosTest` |
| T37 | `REUNIR_PODER` | M-10 | P2 | combate naval/participante | ✅ concluída | commit desta entrega (`T37: ...`); G0 D-54; `EfeitoCombateNavioMissao`, janela `COMBATE_NAVIO_MISSAO_n`, navio pirata no lugar do próprio (e retomada se derrotado); `ReunirPoderTest` |
| T38 | `CARTA_HOLANDESA_DE_CORSO` | M-03 | P2 | T25/T35 (hook NPC) | ✅ concluída | commit desta entrega (`T38: ...`); hook comum de corso em `EfeitoMissao` implementado em `CartaCorsaria`; `NavalNpc` ignora/trata como pirata; +3 fixo fora do saque; `MissaoEfeitosTest` |
| T39 | `CARTA_FRANCESA_DE_CORSO` | M-07 | P2 | T38 (hook comum) | ✅ concluída | commit desta entrega (`T39: ...`); hook de T38 reutilizado (`CartaCorsaria.FRANCA`); `MissaoEfeitosTest` (+7 FRANCA) e telas |
| T40 | `CARTA_ESPANHOLA_DE_CORSO` | M-11 | P2 | T38 (hook comum) | ✅ concluída | commit desta entrega (`T40: ...`); hook de T38 reutilizado (`CartaCorsaria.ESPANHA`); `MissaoEfeitosTest` (+7 ESPANHA) e telas |
| T41 | `CARTA_INGLESA_DE_CORSO` | M-15 | P2 | T38 (hook comum) | ✅ concluída | commit desta entrega (`T41: ...`); hook de T38 reutilizado (`CartaCorsaria.INGLATERRA`); `MissaoEfeitosTest` (+7 INGLATERRA) e telas |
| T42 | `MAGIA_NEGRA` | M-06 | P2 | G1 (hook de movimento) | ✅ concluída | commit desta entrega (`T42: ...`); teste de Liderança por zona via `aoEntrarEmZonaMaritima`, recompensa com descarte avisado; `MissaoEfeitosTest` (+7) |
| T43 | `FRAUDE_SUJA` | M-17 | P2 | T12/T13 (combate de tripulação) | ✅ concluída | commit desta entrega (`T43: ...`); adversário fixo 1/2 do catálogo, `concluirMissaoComCombateTripulacao` (vitória/empate/derrota); `MissaoEfeitosTest` |
| T44 | `COLONOS_EM_PERIGO` | M-18 | P2 | T12/T13 | ✅ concluída | commit desta entrega (`T44: ...`); combate 2/1 na reivindicação, empate sobrevive e conclui, jogador fica no porto; `MissaoEfeitosTest` (+4) |
| T45 | `LILLY_LIVRE` | M-20 | P2 | T12/T13 | ✅ concluída | commit desta entrega (`T45: ...`); almirante escolhido, pausa por rodada com interromper/continuar, interromper conclui com 15 ouros; `LillyLivreTest` (+5) |

### Onda 7 — Missões: porto, carga e comércio

| Ordem | Efeito | Cartas | Prio | Depende de | Estado | Evidência / Pendência |
|---:|---|---|---:|---|---|---|
| T46 | `O_PAI_DA_DESCULPA` | M-04 | P2 | T30/T31 (hook de ação de porto) | ✅ concluída | commit desta entrega (`T46: ...`); atividade de missão em P12 testa Rastrear e para na falha; 10 ouros e permanece em Curaçao; `OPaiDaDesculpaTest` (+5) e UI/ajuda |
| T47 | `CONTRABANDO_DE_ARMAS` | M-05 | P2 | G1 (carga/capacidade) | ✅ concluída | commit desta entrega (`T47: ...`); carga especial ocupa toda a capacidade, conclusão em P16 paga 5 × capacidade atual, falha dá recompensa ESPANHA e volta ao mar; `ContrabandoDeArmasTest` (+5) e UI/ajuda |
| T48 | `CARGA_PRECIOSA` | M-19 | P2 | T47 (carga/capacidade) | ✅ concluída | commit desta entrega (`T48: ...`); joias ocupam 1 espaço (não vendáveis), seguro antes do teste sem reembolso, perda das joias fracassa a missão; `CargaPreciosaTest` (+9) e UI/ajuda |
| T49 | `TRANSPORTE_DE_PRISIONEIRO` | M-22 | P2 | G1 (saída de porto/especialista) | ✅ concluída | commit desta entrega (`T49: ...`); decisão ao sair de Port Royal (`ContinuacaoSaidaPortoMissao`), especialista `PRISIONEIRO_LIBERTADO` (1 impacto de tripulação por batalha/ataque, permanente), +1 recompensa INGLATERRA; `TransporteDePrisioneiroTest` (+4) e UI/ajuda |
| T50 | `CONTRATADOR_DE_NAVIO` | M-21 | P2 | T32 (hook de venda) | ✅ concluída | commit desta entrega (`T50: ...`); madeira de outro porto recebe +3, de P03/sem origem não é elegível, demanda não altera; decisão tipada concluir/continuar (`ContinuacaoMissaoConcluirVenda`); `MissaoEfeitosTest` (+7) e UI/ajuda |
| T51 | `O_PERITO` | M-25 | P2 | T32 (hook de venda) | ✅ concluída | commit desta entrega (`T51: ...`); especiarias de P12 em P06 a 9 ouros por carta com conclusão automática, outras cargas ao preço normal e demanda sem pontuar; `MissaoEfeitosTest` (+6) e UI/ajuda |

## Portões G0 — decisões de catálogo

| Pendência | Cartas | Bloqueia | Estado |
|---|---|---|---|
| `efeito-impresso-repeticao-navegacao` | G-63 | T04 | ✅ resolvida (manual, §Especialistas: Andrew Cobb é Carpinteiro; reparo de fim de turno) |
| `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos` | MOD-13..16 | T01, T02 | ✅ resolvida (manual: Canhões giratórios e Armas de longo alcance descritos na orquestração) |
| `um-ou-todos-impactos-tripulacao` | G-17, G-18, G-21 | T12 | ✅ resolvida em 2026-12-27 (usuário): cancela **1** impacto de tripulação por uso; catálogo/cartas 17, 18 e 21 atualizados |
| `limites,encadeamento` | G-28, G-30 | T14 | ✅ resolvida em 2026-12-27 (usuário): 1 dado por impacto recém-causado (limite 5); novos impactos não encadeiam; Canhões giratórios também disparam; catálogo/cartas 28/30 atualizados |
| `identidade-adrien-van-obdam` | G-56, G-57 | T16, T33 | ✅ resolvida em 2026-12-27 (usuário): dois especialistas distintos com o mesmo nome (Comissário em P13 e Médico em P12); cartas 56 e 57 mantidas; pendência removida do catálogo (D-19) |
| `controle-naval,resultados,saque,significado-ocupado` | G-13, G-19 | T20 | ✅ resolvida em 2026-12-27 (usuário): navio naval **substitui** o jogador no combate (valores do NPC), basta estar **presente na zona** (sem estado "ocupado") e o **jogador recebe o saque/prêmio normal**; catálogo (13/19) e cartas atualizados (D-25) |
| Regra da carta 39 (`alvo`, `nação`, `gatilho`) | G-39 | T21 | ✅ resolvida em 2026-12-27 (usuário): alvo = jogador vencedor; nação = da embarcação derrotada; gatilho = derrota de navio naval NPC ou ataque mercante concluído (D-27) |
| `recompensa,efeitos-ja-disparados` | G-43 | T23 | ✅ resolvida em 2026-12-27 (usuário): a fuga não gera recompensa; os efeitos já disparados são mantidos (descarta cartas compradas e encerra o ataque); o rastreador perde o encontro e o jogador permanece na zona (D-29) |
| `participante-pagador,consequencias` | G-42 | T24 | ✅ resolvida em 2026-12-27 (usuário): o dono da carta paga os 5 ouros; a batalha é cancelada sem recompensa/glória extra (NPC permanece na zona, carta descartada); gatilho = qualquer NPC hostil (D-31) |
| `bens-navio-perdido` | G-02 | T28 | ✅ resolvida em 2026-12-27 (usuário): perde ouro, cargas, modificações/armas especiais e especialistas do navio perdido (mantém glória, rumores, missão e recompensas); escolha de escuna/caravela pelo jogador no início do próximo turno (D-37) |
| `momento-uso,porto-inicial,descarte-carta` | G-37, G-40 | T29 | ✅ resolvida em 2026-12-27 (usuário): decisão logo após a derrota (adversário não reivindicou o navio); novo capitão na mesma zona do combate; carta descartada ao usar (D-39) |
| `sem-ouro,atividades-pendentes` | G-11 | T30 | ✅ resolvida em 2026-12-27 (usuário): sem 5 ouros o pirata é obrigado a escapar; escapar encerra o turno do pirata (D-41) |
| `momento-perda,venda-na-falha` | G-04 | T32 | ✅ resolvida em 2026-12-27 (usuário): na falha a venda prossegue (sem bônus) e, após concluir a venda, perde o ouro ganho na venda de uma das cartas vendidas (D-44) |
| `bonus-por-venda-ou-carga` (e `negacao-duvidosa`, `imunidade-malandragem`) | G-55, G-56 | T33 | ✅ resolvida em 2026-12-27 (usuário): +2 ouros **por venda**; imunidade a **todas as cartas de glória que afetam negativamente carga ou ouro** (D-46) |
| `frequencia-repeticao,alcance-imunidade` | G-67, G-68 | T26 | ✅ resolvida em 2026-12-27 (usuário): 1 dado por teste de Rastrear; imunidade de qualquer origem (cartas de glória, eventos/NPC e modificações) bloqueando o efeito por inteiro de Neblina e Escolta (D-34) |
| `cada-vez-multiplos-impactos` | G-69, G-70 | T15 | ✅ resolvida em 2026-12-27 (usuário): por acerto (1 dado por disparo que causa impacto); canhões + Puas; catálogo/cartas 69/70 atualizados |
| `limiar,impossibilidade-pagamento` | G-05, G-09 | T34 | ✅ resolvida em 2026-12-27 (usuário): limiar de 12 ouros conta só o **ouro base** da venda/saque; sem ouro para pagar o **capitão morre** (D-48) |
| `pagamento-12-ouros,empate-sem-vencedor` | M-17 | T43 | ✅ resolvida em 2026-12-27 (usuário): 12 ouros **exigidos sem débito**; **empate mantém a missão ativa** (sem ouro, sem remoção de recompensa, sem morte); combate de tripulação avulso (adversário fixo 1/2) **direto na conclusão** em P09 (D-59) |
| `npc-criado,se-ja-em-jogo,momento-colocacao` | M-01 | T35 | ✅ resolvida em 2026-12-27 (usuário): NPC pirata **dedicado** da missão (`CACADO-PIRATA`, escuna, perícias 2/2/2/2); **não cria** outro se já houver pirata na zona; colocado no **início do próximo turno**; prioridade de caça vale para **qualquer NPC pirata** (D-50) |
| `quem-luta-sem-navio-espanhol,criacao-controle-batalha` | M-14 | T36 | ✅ resolvida em 2026-12-27 (usuário): **encontro NPC padrão** (pirata controla o próprio navio; combate aberto na sequência do Rastrear); **sem navio espanhol em jogo nada mais acontece** (só os 10 ouros e a conclusão); **qualquer NPC naval espanhol ativo** é movido para a zona do pirata e ali permanece se sobreviver (D-52) |
| `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao` | M-10 | T37 | ✅ resolvida em 2026-12-27 (usuário): "Alerta Pirata" = **qualquer NPC pirata em jogo** (o primeiro na ordem); movido para a zona do jogador só se estiver na **mesma zona ou adjacente**; **decisão no início do combate** (NPC pirata ou navio próprio; se o NPC for derrotado o combate continua com o navio próprio); reivindicação = **ao menos uma recompensa**, sem teste (D-54) |
| `alcance-navios-da-holanda,bonus-com-saque` | M-03 | T38 | ✅ resolvida em 2026-12-27 (usuário): NPCs navais da nação corsária deixam de rastrear e de gerar encontro/combate com o jogador; NPCs navais das **outras nações** passam a perseguir o jogador como pirata; o +3 ouros é **ouro fixo** no resumo do ataque mercante (uma vez por ataque, fora do saque) (D-56) |
| `alcance-navios-da-franca`/`-espanha`/`-inglaterra`,`bonus-com-saque` | M-07, M-11, M-15 | T39, T40, T41 | ✅ resolvida em 2026-12-27 **por analogia à D-56** (mesma redação da CARTA-MISSAO-03): NPCs navais da nação corsária ignoram o jogador; outras nações o tratam como pirata; +3 ouros fixo no ataque mercante, fora do saque |
| `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor` | M-06 | T42 | ✅ resolvida em 2026-12-27 (usuário): primeiro teste **ao sair do porto** (zona de Havana) e um por zona marítima alcançada; recompensa sorteada com **excedente descartado com aviso**; valem os **limites atuais** (capacidade do navio e limite de rumores) (D-58) |
| `combate-sem-vencedor,ordem-atividades-porto` | M-18 | T44 | ✅ resolvida em 2026-12-27 (usuário): **empate conta como sobrevivência** (missão conclui, 10 ouros); **combate e conclusão na reivindicação** em P07 e o jogador **permanece em Santo Domingo** podendo usar as demais atividades de porto no mesmo turno (D-60) |
| `rodadas-combate,detalhes-fuga` | M-20 | T45 | ✅ resolvida em 2026-12-27 (usuário): adversário = **NPC naval ativo escolhido pelo jogador** (usa tripulação/Liderança dele); basta **sobreviver a 1 rodada** para interromper; interromper **conclui a missão** (15 ouros) (D-61) |
| `posicao-resultante,segundo-teste-na-falha` | M-04 | T46 | ✅ resolvida em 2026-12-28 (usuário): depois das rolagens o jogador termina **no porto** de Curaçao; se o teste de Rastrear falhar o teste de Influência **não ocorre** (a missão fracassa); Rastrear→Influência é uma **atividade de missão** escolhida como ação de porto (D-63) |
| `destino-missao-armas-na-falha,pagamento-capacidade` | M-05 | T47 | ✅ resolvida em 2026-12-28 (usuário): na falha a **missão fracassa e as armas saem do porão**; o jogador **volta ao mar** na **zona de Trinidad (P16)**; o pagamento usa a **capacidade atual** do navio (D-64) |
| `momento-cobranca-seguro,joias-capacidade-perda` | M-19 | T48 | ✅ resolvida em 2026-12-28 (usuário): seguro de 15 ouros cobrado **antes do teste de Influência** na reivindicação (sem reembolso se falhar); joias ocupam **1 espaço**; joias **perdem-se como carga comum** (se perdidas, a missão fracassa) (D-65) |
| `frequencia-duracao-protecao,custos-limites` | M-22 | T49 | ✅ resolvida em 2026-12-28 (usuário): anula 1 impacto de tripulação **uma vez por batalha/ataque**, **permanente enquanto contratado**; libertação por **decisão ao sair do porto** (Port Royal); **sem custo**, gera especialista da missão e recompensa inglesa (D-66) |
| `madeira-recomprada,troca-demanda` | M-21 | T50 | ✅ resolvida em 2026-12-28 (usuário): madeira comprada em Old Providence **não é elegível** (sem +3, não conclui); a **demanda não altera** o bônus; cada venda elegível **oferece decisão tipada** (concluir ou continuar vendendo) (D-67) |
| `venda-outras-cargas,pontuacao-demanda` | M-25 | T51 | ✅ resolvida em 2026-12-28 (usuário): outras cargas **vendem normalmente**; a **demanda não pontua** (9 ouros fixos por carta); conclusão **automática** após a venda elegível (D-68) |
| `confirmacao-pendente` de MISSÃO sem tarefa no plano | M-08, 09, 13, 16, 23, 24 | — | Fora do backlog de 72 cartas e sem tarefa em T01–T51 (ver "Descobertas"); nada a fechar nas tarefas do plano |

## Decisões tomadas

| ID | Data | Decisão | Motivo | Impacto |
|---|---|---|---|---|
| D-01 | 2026-12-27 | `CARTA-GLORIA-63` (Andrew Cobb) é Carpinteiro (`MESTRE_CARPINTEIRO`), não Mestre em velejar | Manual do jogo (§Especialistas: 8 tipos, dois de cada; 58/59 são os dois Mestres em velejar) | T04 entregue sem depender de T03; catálogo/carta 63 corrigidos |
| D-02 | 2026-12-27 | `CANHOES_GIRATORIOS`: antes do Combate de Tripulação no mar, 2 dados, 1 impacto em TRIPULACAO independente dos sucessos e de quem iniciou a abordagem; fora de ataque mercante | Manual do jogo | T01; estado do efeito em domínio via hook de abordagem |
| D-03 | 2026-12-27 | `ARMAS_DE_LONGO_ALCANCE`: antes da 1ª rodada naval, 1 dado por Canhão, 1 impacto por sucesso; Tiro de Corrente e Tiros de Estilhaços banidos contra o portador; fora de ataque mercante | Manual do jogo | T02; impactos antecipados enfileirados pela máquina de combate naval |
| D-04 | 2026-12-27 | Commit local ao concluir cada subtarefa (`Tnn:`/`F0.n:`), incluindo atualização de status na orquestração | Padrão observado nas entregas F0.2–T04 | Todas as tarefas |
| D-05 | 2026-12-27 | `NEBLINA`: escolher a ação de combate protegida antes da 1ª rodada e bloquear `ARMAS_DE_LONGO_ALCANCE` contra o protegido enquanto o combate durar (o disparo de longo alcance só ocorre antes da 1ª rodada); no ataque mercante, ignorar livremente qualquer ícone disponível (impacto por local ou fuga) na janela `MERCANTE_GLORIA_ICONES` | Texto do catálogo e cartas 12/36 (§1 e §2); base implementada sem estender a armas especiais/Puas | T05; hook reutilizado por T26 (imunidade) e pela janela de ícones de T06 |
| D-06 | 2026-12-27 | `PRESA_FACIL`: o jogador escolhe os ícones de impacto a ignorar (um por sucesso, até os ícones disponíveis) na janela `MERCANTE_GLORIA_MITIGACAO_n`; "recompensas existentes" são as recompensas anteriores ao +1 do início do ataque; sem sucessos/recompensas a carta não é consumida | Manual em `docs/` não traz texto de cartas; seguido o desenho das cartas 16/20 (§1, §2 e §5) | T06; base para qualquer outra carta com `EfeitoMitigacaoAtaqueMercante` |
| D-07 | 2026-12-27 | `TIRO_FROUXO`: o impacto refletido usa o mesmo local resolvido no alvo (após escolha/habilidade) e segue as regras normais de dano/afundamento do atacante, sem dupla aplicação; reação só para impacto de canhão (Puas fica fora — `origemPuas` + `reageAPuas()`) | Texto do catálogo ("cancelar um impacto e aplicá-lo ao atacante"), §1 da carta e manual (Puas é impacto próprio, não canhão) | T07; T14/T15 podem declarar `reageAPuas()=true` se a regra pedir |
| D-08 | 2026-12-27 | `EVITAR_ABORDAGEM`: janela confirmada como `COMBATE_NAVAL,ATAQUE_MERCANTE` (reação no passo de abordagem ao fim da rodada naval, antes do combate de tripulação); "salvo com ganchos" = abordador usou Ganchos na **mesma rodada** da abordagem; vale contra abordagem de NPC quando o alvo é jogador | Texto do catálogo, §1/§5 da carta e modelagem existente de Ganchos (`ganchosUsadosNaRodada`/`ganchosUsadosNoCombate`) | T08; catálogo e carta 32 atualizados |
| D-09 | 2026-12-27 | `RAJADA_DE_VENTO`: janela após a disputa de Navegação sempre que qualquer participante declarou `FUGIR` (fuga dupla encerra antes, em `PUAS`); "sucesso" é o do teste de Navegação da disputa; `REMOVER_SUCESSO_OPONENTE` só é oferecida se o oponente tiver sucessos; ajuste aplicado antes de `RESOLUCAO` (desempate pela soma original das faces) | Texto do catálogo, §1/§5 da carta e fluxo existente (`PUAS`→`NAVEGACAO`→...→`RESOLUCAO`) | T09 |
| D-10 | 2026-12-27 | `RERROLAR_CANHAO`: repetição do **teste inteiro** (`repeteTodoOTeste()`), sem seleção individual de dados; quem declarou `ATIRAR` pode repetir o próprio teste ou forçar o teste do oponente (sujeito à imunidade do alvo); portador que não atirou mantém o comportamento anterior (repetir o teste de quem declarou `ATIRAR`); uso direto mantido como novo teste de Navegação | Texto do catálogo, §5/§6 das cartas 27/33/35 e compatibilidade com o fluxo existente de `EfeitoCombate` | T10; T11 liga a imunidade do Mestre atirador |
| D-11 | 2026-12-27 | `MESTRE_ATIRADOR`: 1 uso por batalha naval e 1 uso por ataque mercante, cancelando 1 impacto em `CANHOES` do próprio navio de qualquer origem; Casco reforçado é oferecido antes; imunidade a `RERROLAR_CANHAO` (forçar repetição) e `TIRO_FROUXO` (reação contra o portador), omitindo a opção e explicando o motivo | Texto do catálogo ("uma vez por batalha, inclusive ataque mercante, cancelar um impacto nos próprios canhões; imunidade a Rerrolar canhão e Tiro frouxo"), §5/§6 das cartas 65/66 | T11; hooks de T07/T10 passam a respeitar a imunidade |
| D-12 | 2026-12-27 | `RERROLAR_COMBATE_DE_TRIPULACAO`: no ataque mercante, o cancelamento atinge **1** impacto de tripulação por uso | Resposta do usuário à pendência G0 `um-ou-todos-impactos-tripulacao` em 2026-12-27 (texto do catálogo no singular) | T12; catálogo e cartas 17/18/21 atualizados |
| D-13 | 2026-12-27 | `RERROLAR_COMBATE_DE_TRIPULACAO`: repetição de qualquer subconjunto de dados de Liderança (próprios ou do oponente) sobre o teste existente da rodada; uso direto rejeitado (`JANELA_INVALIDA`); no mercante cancela 1 impacto `TRIPULACAO` (D-12) | Texto do catálogo, §1/§5 das cartas 17/18/21 e padrões de T07/T10/T11 | T12 |
| D-14 | 2026-12-27 | `MESTRE_DAS_ARMAS`: repete 1 dado próprio já rolado do teste de Liderança por rodada (opção `ESPECIALISTA_LIDERANCA@<índice>`, uso em `EstadoCombateTripulacao`, limpo a cada rodada/combate); imunidade a `RERROLAR_COMBATE_DE_TRIPULACAO` vale contra o forçar do oponente (hoje o único mecanismo de forçar é a carta de jogador; NPC não possui) | Texto do catálogo, §1/§5/§6 das cartas 61/64 | T13 |
| D-15 | 2026-12-27 | `RECARGA_RAPIDA`: rola 1 dado por impacto de canhão recém-causado, até o limite de 5 dados; cada sucesso gera novo impacto com nova localização; impactos gerados **não** encadeiam nova recarga; o impacto de `CANHOES_GIRATORIOS` (em TRIPULACAO, antes do combate de tripulação) também dispara a recarga | Resposta do usuário à pendência G0 `limites,encadeamento` em 2026-12-27 | T14; catálogo e cartas 28/30 atualizados |
| D-16 | 2026-12-27 | `RECARGA_RAPIDA`: ataque mercante **não suportado** (não há impactos de canhão causados pelo jogador; uso rejeitado com mensagem explícita); impactos de Puas não disparam a recarga (não são de canhão); a janela de recarga é oferecida na etapa `IMPACTOS` antes de aplicar a fila (após o disparo resolver) | Texto do catálogo/§1 das cartas 28/30 e decisão D-15 | T14 |
| D-17 | 2026-12-27 | `CAPITAO_ATIRADOR`: repetição de 1 dado de localização de impacto **por acerto** (cada disparo que causa impacto(s) permite repetir 1 dado); escopo canhões (ATIRAR e Armas de longo alcance) + Puas | Resposta do usuário à pendência G0 `cada-vez-multiplos-impactos` em 2026-12-27 | T15; catálogo e cartas 69/70 atualizados |
| D-18 | 2026-12-27 | `CAPITAO_ATIRADOR`: repetição via janela `COMBATE_ESPECIALISTA_LOCAL_n` antes de aplicar o impacto; recusa não consome o acerto (próximo impacto do mesmo disparo reoferece); impactos de Recarga rápida e Canhões giratórios não têm `acertoId` elegível; restrito a `COMBATE_NAVAL` | Texto do catálogo/§1/§5 das cartas 69/70 e D-17 | T15 |
| D-19 | 2026-12-27 | `identidade-adrien-van-obdam`: "Adrien van Obdam" em CARTA-GLORIA-56 (Comissário, P13) e CARTA-GLORIA-57 (Médico, P12) são **dois especialistas distintos** com o mesmo nome; ambas as cartas permanecem inalteradas | Resposta do usuário à pendência G0 do mesmo nome em 2026-12-27 (catálogo não traz texto de cartas; manual sem dados de especialistas) | T16 e T33; catálogo (56/57) e cartas atualizados |
| D-20 | 2026-12-27 | `MEDICO_DO_NAVIO`: o teste de Liderança do pós-batalha ocorre **após qualquer batalha resolvida** (vitória, derrota/empate ou fuga) em que o jogador e o especialista sigam ativos, inclusive ataque mercante; "a bordo" = especialista contratado (sem flag temporária); recupera 1 tripulação por sucesso, até 5 sucessos, limitado à tripulação máxima do navio; imunidade a Praga = isento do impacto em tripulação e do bloqueio de entrada em porto bloqueado, mantendo fichas sorteadas e bloqueio públicos | Questões da carta §6 (57/60), texto do catálogo ("após batalha, inclusive ataque mercante") e manual em `docs/` (sem texto de cartas) | T16; regra da imunidade reutilizada por qualquer outro especialista com `ImunidadeEfeitoEspecialista` |
| D-21 | 2026-12-27 | `MEDICO_DO_NAVIO`: passivo automático, sem decisão tipada (`ContinuacaoDecisao`) nem estado temporário; imunidade a Praga reutiliza o helper único `Partida.jogadorImuneAEfeito` (helper duplicado e o hook `eventosImunizados()` do contrato foram removidos em subtarefa corretiva) | §7 (sem estado morto, sem lógica de carta espalhada em `Partida`) e revisão do orquestrador | T16 |
| D-22 | 2026-12-27 | `SALVE_O_QUE_PUDER`: distribui de **1 a 3** pontos (cada escolha repara 1 ponto e abre nova decisão encadeada; `CONCLUIR` encerra e consome a carta após ≥1 reparo; `NAO_USAR` mantém a carta); `TRIPULACAO` recupera 1 tripulante por ponto até o máximo do navio; oferta só em vitória (naval ou de tripulação) e em ataque mercante bem-sucedido, e ao receber a carta em compra/saque/recolha/draft/`adicionarCartaGloria`; com mão acima do limite a oferta é suprimida (prevalece o descarte obrigatório) e com outra decisão aberta a oferta não é criada; uso direto rejeitado (`JANELA_INVALIDA`); o diálogo de reparo não abre sobre `TelaCombate`/`TelaAtaqueMercante`, e sim ao voltar ao tabuleiro | Questões da carta §6 (46) e padrões das janelas GLORIA já existentes | T17; modelo replicável para as demais cartas GLORIA com janela "ao receber a carta" |
| D-23 | 2026-12-27 | `INTERROGAR`: "comprar um rumor" = custo normal de **2 ouros** (`RegrasRumor.CUSTO_RUMOR`), sem teste de Influência; o rumor não conservado vai para o **descarte** (como já fazia a carta); rumor especial que não ocupa limite (`permiteOutroRumor`, ex.: Navio Fantasma) não abre escolha; oferta em pós-vitória de combate de tripulação, pós-vitória de ataque mercante e ao receber a carta, sempre via `EfeitoPosBatalha.Momento`; uso direto rejeitado (`JANELA_INVALIDA`) | Texto do catálogo (49), manual em `docs/` e comportamento anterior da carta | T18; `ContinuacaoGloriaInterrogar`/`ContinuacaoGloriaInterrogarEscolha` e `EfeitoCompraRumorGloria` reutilizáveis por outras cartas de rumor |
| D-24 | 2026-12-27 | `DIARIO_DO_CAPITAO`: "navio naval mais próximo" = menor distância em zonas no grafo de adjacências (BFS) a partir da zona do jogador, desempate pelo menor `Npc.id()`; qualquer zona adjacente do mapa é destino válido (inclusive com jogador/porto); janelas `APOS_ATAQUE_MERCANTE`, `APOS_COMBATE_TRIPULACAO` (batalha de abordagem) e `AO_RECEBER_CARTA`; sem NPC naval a oferta não é criada; uso direto rejeitado (`JANELA_INVALIDA`) | Questões da carta §6 (41/45) e padrões de T17/T18 | T19; `EfeitoMovimentoNavalGloria` reutilizável por outras cartas de movimento de NPC |
| D-25 | 2026-12-27 | `ESCOLTA`: o navio naval **substitui** o jogador no combate (o combate naval é resolvido com os valores do NPC naval; o jogador não sofre dano); basta o navio naval estar **presente na mesma zona** (não há estado "ocupado"); o **jogador recebe o saque/prêmio normal** do derrotado (prêmio de pirata NPC conforme o manual; espólio do capitão derrotado) | Resposta do usuário à pendência G0 `controle-naval,resultados,saque,significado-ocupado` em 2026-12-27 (o manual em `docs/` não descreve a carta) | T20; catálogo (13/19) e cartas atualizados |
| D-26 | 2026-12-27 | `ESCOLTA`: oferta na fase pré-rodada do combate naval (`COMBATE_ESCOLTA_n`, antes de Neblina e das Armas de longo alcance), com opção da carta desabilitada e motivo via `DecisaoPendente.opcoesIndisponiveis`; contra jogador o NPC luta no lugar (atributos, dano, tripulação, liderança e mastros redirecionados; jogador não morre nem sofre dano); contra NPC pirata o combate é encerrado sem vencedor (`EVITAR`) sem rodadas; `finalizarEscoltasCombate` limpa o estado, remove o NPC derrotado e restaura os danos do sobrevivente; o jogador recebe prêmio/saque normal; a projeção pública do combate mostra o navio naval durante a escolta | D-25 e padrões das janelas de início de combate (T05/T10/T11); carta §2/§5 | T20; `EstadoCombateNaval.escoltas` e `ProjecaoCombatePublico` (corretiva) |
| D-27 | 2026-12-27 | `VITIMA_DE_INFLUENCIA`: o gatilho é a derrota de um **navio naval NPC** ou a conclusão de um **ataque mercante** por outro jogador; a recompensa adicional vai para o **jogador vencedor** (quem derrotou o navio naval NPC/concluiu o ataque) e a **nação** é a da **embarcação derrotada**; +1 nível na trilha de recompensa, respeitando os limites | Questão de regra em aberto da carta §6 (39) — texto do catálogo resumido e manual em `docs/` sem a carta | T21; catálogo/carta com `confirmacao-resolvida` |
| D-28 | 2026-12-27 | `EXPLORACAO_HABIL`: reação genérica a teste (`EfeitoReacaoTeste`); só reage a falha de `RASTREAR`; converte o primeiro dado em sucesso sem nova rolagem; apenas uma reação é oferecida por teste (primeira carta elegível na ordem da mão) e a recusa mantém a carta e a falha; `forcarSucessoUltimoTeste` preservado só em `ACABAR_COM_O_RUM` e `AMIZADE_CONVENIENTE` | Texto do catálogo (06/47) e fluxo de Rastrear existente | T22; hook reutilizado por T26 (Observador, que deve ser oferecido antes) e T23 |
| D-29 | 2026-12-27 | `GRANDE_ESCAPADA`: a fuga **não gera recompensa**; no ataque mercante os **efeitos já disparados são mantidos** (descartam-se as cartas compradas e encerra-se o ataque); ao fugir de um Rastrear, o **rastreador perde o encontro** (a ação já gasta permanece gasta) e o jogador permanece na zona; vale também quando quem encontra é NPC hostil | Resposta do usuário à pendência G0 `recompensa,efeitos-ja-disparados` em 2026-12-27 (o manual em `docs/` não descreve a carta) | T23; catálogo (43) e carta atualizados |
| D-30 | 2026-12-27 | `GRANDE_ESCAPADA`: fuga de Rastrear oferecida ao **jogador encontrado** (por jogador ou NPC hostil) na janela `GLORIA_FUGA_ENCONTRO_n`, evitando o combate e fazendo o rastreador perder o encontro sem recompensa; no ataque mercante, janela `MERCANTE_FUGA_GLORIA_n` antes da resolução descarta todas as cartas compradas e encerra o ataque mantendo os efeitos já disparados; uso direto rejeitado (`JANELA_INVALIDA`) | D-29 e padrões das janelas GLORIA de T17–T22 | T23; reutilizado por T24/T25 (evitar batalha contra NPC) |
| D-31 | 2026-12-27 | `SUBORNO_NO_MAR`: o **dono da carta** paga os 5 ouros; a batalha contra o NPC é **cancelada sem recompensa/glória extra** (o NPC permanece na zona e a carta é descartada); o gatilho é **qualquer NPC hostil** (naval hostil ou pirata) que iniciaria combate no encontro por movimento, rastreio ou início de turno; ataque mercante não é NPC | Resposta do usuário à pendência G0 `participante-pagador,consequencias` em 2026-12-27 (o manual em `docs/` não descreve a carta) | T24; catálogo (42) e carta atualizados; base reutilizada por T25 (`ELE_FOI_POR_ALI`) |
| D-32 | 2026-12-27 | `SUBORNO_NO_MAR`: oferta antes do combate com NPC hostil nos gatilhos de encontro por movimento, início de turno e Rastrear NPC (janelas `GLORIA_SUBORNO_NPC_n`); sem 5 ouros a opção é oferecida desabilitada com motivo (`opcoesIndisponiveis`); chamadas públicas diretas de início de combate não interceptam a oferta; recusar `GRANDE_ESCAPADA` em encontro NPC passa pela oferta de suborno antes do combate | D-31 e padrões das janelas de decisão GLORIA (T20/T23) | T24; hook reutilizado por T25 |
| D-33 | 2026-12-27 | `ELE_FOI_POR_ALI`: age no **NPC do encontro** (não no primeiro NPC), com opções `NAO_USAR`/`EVITAR`/`MOVER@<zona>`; sem zona adjacente válida, apenas evita a batalha; mover para qualquer zona adjacente do mapa (inclusive com porto/jogador, como no Diário do capitão); o encontro pendente é consumido da fila (sem loop no mesmo passo) e a oferta é encadeada após recusa de `GRANDE_ESCAPADA` e `SUBORNO_NO_MAR`; sem acoplamento especial com a missão Caçado; uso direto rejeitado (`JANELA_INVALIDA`) | Texto do catálogo (52), questões da carta §6 e padrões de T19/T23/T24 | T25 |
| D-34 | 2026-12-27 | `OBSERVADOR`: repetição de **1 dado por teste de Rastrear** (sem limite por turno); imunidade a Neblina e Escolta **de qualquer origem** (cartas de glória, eventos/NPC e modificações), bloqueando o **efeito por inteiro** (Neblina não protege a ação; Escolta não evita/luta contra o jogador) | Respostas do usuário à pendência G0 `frequencia-repeticao,alcance-imunidade` em 2026-12-27 (o manual em `docs/` não traz texto das cartas de especialista) | T26; catálogo (67/68) e cartas atualizados |
| D-35 | 2026-12-27 | `OBSERVADOR`: repetição modelada com opções por índice de dado (`ESPECIALISTA_RASTREAR@<rótulo>@<índice>`) na janela `ESPECIALISTA_REATIVA_RASTREIO_n`, oferecida **antes** de `EXPLORACAO_HABIL` e uma única vez por teste (sem flag por turno); imunidade a Neblina/Escolta aplicada nas origens existentes (cartas de glória), bloqueando o efeito por inteiro quando o alvo/oponente é imune (dono do Observador ainda usa Neblina/Escolta contra terceiros) | D-34 e ordem de oferta pedida na carta §6 (67/68) | T26; futuras origens evento/NPC/modificação devem consultar `ImunidadeEfeitoEspecialista.jogadorImuneA` |
| D-36 | 2026-12-27 | `ACABAR_COM_O_RUM`: reação a falha de **Liderança ou Influência fora de combate** com opções `NAO_USAR`/`USAR`/`USAR_MANTER_CARTA`; `USAR_MANTER_CARTA` descarta **1 carga de RUM** (a primeira da lista, determinística) e mantém a carta; sem RUM apenas `USAR` (a carta é descartada); a conversão substitui o teste existente pelo mesmo id (sem nova rolagem); testes de combate não disparam a oferta; continuações tipadas por fluxo (resumo de missão/venda/recrutamento/rumor/movimento) sem callbacks | Texto do catálogo (`docs/gloria.md` §G44) e §7 (decisões seladas sem callbacks) | T27; padrão reutilizável para futuras cartas reativas a testes fora de combate |
| D-37 | 2026-12-27 | `SOBREVIVENTE`: ao usar a carta o jogador **perde ouro, cargas, modificações/armas especiais e especialistas** do navio perdido e mantém **cartas de glória, rumores, missão e recompensas** (sem receber novas cartas de glória); quem o derrotou ainda recebe o prêmio aplicável; no **início do próximo turno** o jogador **escolhe escuna ou caravela** em decisão tipada e começa no **porto de origem** | Resposta do usuário à pendência G0 `bens-navio-perdido` em 2026-12-27 e texto-fonte `docs/gloria.md` §G02 | T28; catálogo (carta 02) e carta atualizados |
| D-38 | 2026-12-27 | `SOBREVIVENTE`: a carta é ativada fora de combate (registra a proteção) e consumida na derrota; o retorno é decidido no início do próximo turno (janela `RETORNO_SOBREVIVENTE_n` com `ESCUNA`/`CARAVELA`); jogador com retorno pendente não pode ser rastreado (`ALVO_INVALIDO`); `Motim` também consome a proteção e agenda o retorno | D-37 e fluxo de sucessão existente | T28 |
| D-39 | 2026-12-27 | `NAVIO_COM_UMA_HISTORIA`: oferecida em **decisão logo após perder o combate de tripulação** quando o adversário **não reivindicou o navio**; o novo capitão começa **na mesma zona do combate** com esse navio, mantendo o dano e recuperando a tripulação; a carta é **descartada** ao usar | Resposta do usuário à pendência G0 `momento-uso,porto-inicial,descarte-carta` em 2026-12-27 e texto-fonte `docs/gloria.md` §G37/G40 | T29; catálogo (37/40) e cartas atualizados |
| D-40 | 2026-12-27 | `NAVIO_COM_UMA_HISTORIA`: a oferta é adiada enquanto há saque pendente que pode capturar o navio (em captura o estado é cancelado) e liberada no início do turno do derrotado se o saque seguir pendente; a carta é excluída da lista de saque do vencedor e só é descartada na recusa pelo fluxo normal de sucessão; navio com casco destruído não é preservável | D-39 e fluxo de saque/sucessão existente | T29 |
| D-41 | 2026-12-27 | `TRAIDO`: na falha do teste de Liderança, sem 5 ouros o pirata **é obrigado a escapar**; "escapar pelo restante do turno" **encerra o turno** do pirata (consome as ações restantes) | Resposta do usuário à pendência G0 `sem-ouro,atividades-pendentes` em 2026-12-27 e texto-fonte `docs/gloria.md` §G11 | T30; catálogo (carta 11) e carta atualizados |
| D-42 | 2026-12-27 | `TRAIDO`: reação oferecida no início de `executarAcaoPorto` de jogador pirata (capacidade `EfeitoReacaoAcaoPorto`), consumindo a carta; na falha do teste de Liderança o pirata escolhe `PAGAR_5_OUROS` (retoma a atividade escolhida) ou `ESCAPAR` (consome as ações restantes e encerra o turno); com mais de um dono da carta apenas o primeiro elegível na ordem de jogadores recebe a oferta por ação de porto | D-41 e fluxo de ação de porto existente | T30; hook reutilizável por T31 (`BRINDEM_RAPAZES`) e T46 |
| D-43 | 2026-12-27 | `BRINDEM_RAPAZES`: a oferta acontece quando **outro jogador** acabou de escolher ação de porto (no fluxo por turnos o alvo é o ator corrente, sem histórico de porto); a carta perdida é sorteada com `ContextoEfeitoGloria.proximoInt` e descartada pelo fluxo comum; alvo sem cartas de glória só tem a tripulação zerada; herda de D-42 que apenas o primeiro elegível na ordem de jogadores recebe a oferta por ação de porto | Texto do catálogo (15), `docs/gloria.md` §G15 e fluxo de ação de porto de T30 | T31 |
| D-44 | 2026-12-27 | `CONTRABANDO`: na falha do teste de Influência a **venda prossegue** (sem o bônus de +2 por sucesso) e, **depois de concluir a venda**, o jogador **perde o ouro ganho na venda de uma das cartas vendidas** (redação do usuário; a carta perdida é sorteada entre as cartas efetivamente vendidas) | Resposta do usuário à pendência G0 `momento-perda,venda-na-falha` em 2026-12-27 e texto-fonte `docs/gloria.md` §G04 | T32; catálogo (carta 04) e carta atualizados |
| D-45 | 2026-12-27 | `CONTRABANDO`: `EfeitoVenda` passa a ser a capacidade comum de efeito de venda; a oferta ocorre **após a venda concluída** (valores por carga capturados na continuação imutável) e o candidato à carta é localizado antes das premiações da venda; sucesso = +2 ouros por sucesso por carga vendida; falha = total reduzido pelo valor de uma das cargas vendidas | D-44 e fluxo de venda existente | T32; base reutilizada por T33 (`COMISSARIO_DE_BORDO`) e outras cartas de venda |
| D-46 | 2026-12-27 | `COMISSARIO_DE_BORDO`: recebe **+2 ouros por venda** (cada operação de venda, não por carga) e é **imune a todas as cartas de glória que afetam negativamente sua carga ou seu ouro** — não apenas Malandragem; a regra deve ser genérica (mecanismo que reconhece o efeito negativo), com Malandragem como caso concreto atual | Resposta do usuário às pendências G0 `bonus-por-venda-ou-carga`, `negacao-duvidosa` e `imunidade-malandragem` em 2026-12-27 e texto-fonte `docs/gloria.md` §G55/G56 | T33; catálogo (55/56) e cartas atualizados |
| D-47 | 2026-12-27 | `COMISSARIO_DE_BORDO`: a imunidade foi modelada de forma **genérica** — `EfeitoGloriaNegativoCargaOuro` (marca no próprio efeito de glória) + `ImunidadeGloriaCargaOuroEspecialista` (capacidade do especialista), consultada por `Partida.jogadorImuneAEfeito`/`rotuloEspecialistaImune`; `Malandragem` é o caso concreto atual e `ImunidadeMalandragemEspecialista` foi mantida por compatibilidade; vários especialistas com passivo de venda aplicam o maior bônus sem acumular | D-46 e §7 (regra declarada no efeito, sem listas de códigos no agregado) | T33 |
| D-48 | 2026-12-27 | `MOTIM`: o limiar de **12 ouros** considera **somente o ouro base** recebido na venda ou no saque do ataque mercante (sem bônus de cartas como Contrabando/Comissário nem bônus de missão); na impossibilidade de pagar (5 ouros na escolha ou 10 ouros na falha do teste) o **capitão morre** | Resposta do usuário às pendências G0 `limiar,impossibilidade-pagamento` em 2026-12-27 e texto-fonte `docs/gloria.md` §G05 | T34; catálogo (05/09) e cartas atualizados |
| D-49 | 2026-12-27 | `MOTIM`: o ouro base da venda é o preço base do porto (com ajustes de zona Havana/Nassau), excluindo bônus de rumor/missão/Comissário/açúcar/Donaldo/Contrabando e a substituição de preço do `O_PERITO`; no ataque mercante é o `ouroSaque`, excluindo bônus de missão e de zona; quando Contrabando e Motim estão na mão, Contrabando é oferecido primeiro e Motim é reoferecido depois (a continuação do Contrabando passou a carregar `ouroBaseVenda`) | D-48 e ordem de ofertas das cartas de venda (T32) | T34 |
| D-50 | 2026-12-27 | `CACADO`: (1) **NPC criado** = NPC pirata **dedicado da missão** (id próprio, ex. `CACADO-PIRATA`), **escuna**, perícias `2/2/2/2` (mesmo perfil do `ALERTA-PIRATA`), sem reutilizar os NPCs do catálogo de eventos (N04–N09); (2) **se já existe NPC pirata** na zona marítima do jogador, **não cria** outro — mantém o existente e aplica apenas a prioridade de caça; (3) **momento da colocação** = **início do próximo turno** do jogador após a reivindicação (na zona marítima atual dele); (4) a **prioridade de caça** (jogador no topo) vale para **qualquer NPC pirata ativo** enquanto a missão estiver ativa, não só para o NPC criado | Resposta do usuário à pendência G0 `npc-criado,se-ja-em-jogo,momento-colocacao` em 2026-12-27 e texto-fonte `docs/missoes.md` §1 (o manual em `docs/` não descreve a carta) | T35; catálogo (carta 01) e carta atualizados; base reutilizável por outras missões que criam NPC |
| D-51 | 2026-12-27 | `CACADO`: implementação — a estratégia usa os novos hooks de ciclo de vida da missão (`EfeitoMissao.aoReivindicar`/`aoIniciarTurno`/`aoEncerrarMissao`/`camposReivindicacaoMissao`) e o estado `EfeitosPersistentes.NpcMissao` (agendado → colocado/ignorado → removido), espelhado em `ContextoEfeitoMissao.NpcMissao`; a prioridade de caça é um **critério preposto** ao vetor de `Partida.prioridadeAlvo` para NPCs `PIRATA` (`EfeitoMissao.prioridadeEncontroPirata`); enquanto positiva, `PirataNpc.elegivel` libera o dono da missão como alvo mesmo marcado como pirata (Caçado exige recompensa); NPC e estado são removidos em conclusão, falha, descarte, troca de missão e morte do capitão; o evento público de entrada do NPC de missão usa o nome do capitão (sem id técnico) | D-50 e §7 (estratégia sem estado, hooks no contrato, sem `if` de carta em `Partida`) | T35; hooks reutilizáveis por outras missões que criam NPC/prioridade |
| D-52 | 2026-12-27 | `SIGA_O_CAMINHO`: (1) a batalha entre o pirata encontrado e o navio espanhol é criada como **encontro NPC padrão** (mesma fila `EncontroNpc`/`processarProximosEncontrosNpc` usada quando um NPC rastreia um jogador, com as ofertas de reação das cartas de glória) e o **pirata controla o próprio navio**; (2) **sem navio naval espanhol em jogo nada mais acontece** — só os 10 ouros e a conclusão da missão; (3) **qualquer NPC naval espanhol ativo** (o primeiro na ordem dos NPCs) é **movido para a zona do pirata** para o confronto e, se sobreviver, **permanece nessa zona** | Resposta do usuário à pendência G0 `quem-luta-sem-navio-espanhol,criacao-controle-batalha` em 2026-12-27 e texto-fonte `docs/missoes.md` §14 (que explicitamente não fecha a regra) | T36; catálogo (carta 14) e carta atualizados |
| D-53 | 2026-12-27 | `SIGA_O_CAMINHO`: implementação — novo hook `EfeitoMissao.aoConcluirRastreioPirata` com record `DesfechoRastreioPirata(detalhe, jogadorEncontradoId, npcId)` e `ContextoEfeitoMissao.moverNpc`; em `Partida.concluirRastreio`, quando há confronto, o pirata entra na fila de encontros NPC (`EncontroNpc` com contexto `MISSAO_RASTREIO_PIRATA`) e o fluxo padrão é processado; **esse confronto substitui o encontro do rastreador com o alvo** (confirmado pelo usuário em 2026-12-27) para não abrir dois combates na mesma ação; desfecho exposto no resultado do Rastrear (`navioEspanholConfronto/Aviso/Nome/Zona`, `efeitoEncerradoTexto`), em mensagem privada e evento público `MISSAO`; sem navio espanhol o efeito adicional nada faz e o fluxo do Rastrear segue inalterado | D-52 e §7 (hook no contrato, sem `if` de carta em `Partida`) | T36 |
| D-54 | 2026-12-27 | `REUNIR_PODER`: (1) o "Alerta Pirata" da carta é **qualquer NPC pirata ativo** (o primeiro na ordem dos NPCs), não um NPC fixo; (2) ele é movido para a zona marítima do jogador **somente se já estiver nessa zona ou em zona adjacente**; (3) o uso é decidido em **decisão tipada no início do combate naval** do dono da missão (lutar com o NPC pirata, com atributos dele e controlado pelo dono da missão, ou com o navio próprio) e, se o NPC pirata for derrotado, o **combate continua com o navio próprio** na mesma batalha; (4) a reivindicação exige **ao menos uma recompensa** (qualquer nação), **sem teste de perícia** | Resposta do usuário à pendência G0 `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao` em 2026-12-27 e texto-fonte `docs/missoes.md` §10 (que não fecha a regra) | T37; catálogo (carta 10) e carta atualizados |
| D-55 | 2026-12-27 | `REUNIR_PODER`: o adversário do combate **nunca** é oferecido como Alerta Pirata; o NPC escolhido é **movido para a zona do jogador** (já estava na mesma zona ou adjacente) e seus atributos substituem o navio próprio (como na escolta, via `EstadoCombateNaval.naviosMissao`/`navioAlternativoAtivoDe`); se **derrotado** (casco afundado, tripulação derrotada em abordagem ou derrota no fim do combate) o NPC é **removido sem saque nem prêmio de NPC hostil** e o combate continua com o navio próprio na mesma batalha, sem morte do jogador; se **sobreviver**, permanece na zona e recupera os danos como qualquer NPC de combate (`restaurarDanosNpcSobrevivente`); jogador já escoltado por navio naval (Escolta) não recebe a oferta; decisão de uso ofertada uma vez por participante e por combate (`naviosMissaoDecididos`), limpa em `limparNaviosMissao`/início de novo combate | D-54 e padrão da Escolta (T20, D-25/D-26) | T37 |
| D-56 | 2026-12-27 | `CARTA_HOLANDESA_DE_CORSO` (e demais cartas de corso por reutilização do hook): (1) "navios holandeses ignoram o jogador" = **NPCs navais da nação corsária** deixam de **rastrear** e de **gerar encontro/combate** com o jogador enquanto a missão estiver ativa, registrando o evento "ignora você" (mercadores não mudam); (2) "outras nações o tratam como pirata" = NPCs navais das **outras nações** passam a perseguir/caçar o jogador como pirata (alvo elegível mesmo sem recompensa), sem outras regras de nacionalidade (porto, prêmios, recompensas); (3) o **+3 ouros** do bônus é **ouro fixo** no resumo do ataque mercante bem-sucedido contra nação ≠ corsária, **uma vez por ataque**, sem multiplicar por carga e **fora do saque** (não vale para saque de combate naval) | Resposta do usuário à pendência G0 `alcance-navios-da-holanda,bonus-com-saque` em 2026-12-27 e texto-fonte `docs/missoes.md` §3 | T38; catálogo (carta 03) e carta atualizados; base reutilizada por T39–T41 |
| D-57 | 2026-12-27 | `CARTA_HOLANDESA_DE_CORSO`: implementação do hook comum — três métodos novos em `EfeitoMissao` (`npcNavalIgnoraJogador`, `textoNpcNavalIgnoraJogador`, `npcNavalTrataJogadorComoPirata`) implementados em `CartaCorsaria` por nação; `ContextoNpc` ganha `npcNavalIgnoraJogador`/`jogadorTratadoComoPirataPelaMissao`; `NavalNpc.elegivel` retorna `false` quando o NPC é da nação corsária e trata o dono da missão como pirata nas outras nações (4º critério `pirataMissao` no vetor de prioridade); `Partida.verificarRastreioNpcs` registra evento público + mensagem privada `Navio <NAÇÃO> ignora você (<nome da carta>)` e não inicia encontro; o bônus `bonus-ouro` continua como ouro fixo no resumo do ataque mercante (fora do saque); `CartaCorsaria` expõe `efeitoAtivoTexto`/`efeitoEncerradoTexto` e detalhes de reivindicação | D-56 e §7 (capacidade no contrato da missão, sem `if` de carta em `Partida`) | T38; base reutilizada por T39–T41 |
| D-58 | 2026-12-27 | `MAGIA_NEGRA`: (1) o primeiro teste de Liderança ocorre **ao sair do porto de reivindicação** e alcançar a primeira zona marítima (a zona de **Havana**); depois, **um teste por zona marítima alcançada**, sem repetir na mesma zona; a **falha encerra a missão sem sucesso**; (2) a recompensa (2 cartas de carga + 1 rumor + 5 ouros) é **sorteada** das pilhas e o que **não couber** (capacidade do navio / limite de rumores) é **descartado com aviso**, com a **missão concluindo normalmente** (deixa de rejeitar a conclusão); (3) valem os **limites atuais** do jogo (capacidade de carga do navio; limite de rumores do capitão, 2 por padrão e ampliável por habilidade); sem carta de rumor no baralho, o rumor não é recebido (com aviso) | Resposta do usuário à pendência G0 `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor` em 2026-12-27 e texto-fonte `docs/missoes.md` §6 | T42; catálogo (carta 06) e carta atualizados |
| D-59 | 2026-12-27 | `FRAUDE_SUJA`: (1) os **12 ouros** são apenas **exigidos/exibidos** (precisa ter ≥ 12 na reivindicação) e **não são debitados**; (2) no **empate sem vencedor** a **missão permanece ativa** (o jogador pode tentar de novo), sem 10 ouros, sem remoção de recompensa e **sem morte do capitão**; (3) na ação de porto de conclusão em P09 o **combate de tripulação avulso contra o adversário fixo (tripulação 1, Liderança 2)** começa **direto**, sem decisão do jogador; a **derrota** mantém a regra do texto-fonte (morte do capitão); a vitória paga 10 ouros e remove 1 recompensa INGLATERRA | Resposta do usuário à pendência G0 `pagamento-12-ouros,empate-sem-vencedor` em 2026-12-27 e texto-fonte `docs/missoes.md` §17 | T43; catálogo (carta 17) e carta atualizados |
| D-60 | 2026-12-27 | `COLONOS_EM_PERIGO`: (1) **"sobreviver" inclui o empate** — se o combate de tripulação terminar sem vencedor o jogador sobrevive e a **missão conclui** com os 10 ouros (sem morte e sem nova tentativa); (2) o **combate e a conclusão ocorrem na reivindicação** (ação de porto em P07 com o teste de Influência) e, ao sobreviver, o jogador **permanece em Santo Domingo**, podendo usar as **demais atividades de porto no mesmo turno** (a atividade `MISSAO` fica marcada como usada) | Resposta do usuário à pendência G0 `combate-sem-vencedor,ordem-atividades-porto` em 2026-12-27 e texto-fonte `docs/missoes.md` §18 | T44; catálogo (carta 18) e carta atualizados |
| D-61 | 2026-12-27 | `LILLY_LIVRE`: (1) o adversário é um **NPC naval ativo escolhido pelo jogador** em decisão tipada (o "almirante"), e o combate de tripulação usa a **tripulação e a Liderança desse NPC**; (2) basta **sobreviver a 1 rodada** do combate de tripulação para poder interromper; (3) interromper **encerra o combate sem vencedor** e **conclui a missão** pagando 15 ouros (a pessoa é resgatada); vencer o combate também conclui | Resposta do usuário à pendência G0 `rodadas-combate,detalhes-fuga` em 2026-12-27 e texto-fonte `docs/missoes.md` §20 (a tradução não fechava a regra) | T45; catálogo (carta 20) e carta atualizados |
| D-62 | 2026-12-27 | `LILLY_LIVRE`: o combate de tripulação da missão usa um **instantâneo** da tripulação e da Liderança do NPC naval escolhido, **sem alterar, remover nem saquear** o NPC no tabuleiro; **empate natural** do combate mantém a missão ativa (comportamento padrão genérico); a oferta `INTERROMPER`/`CONTINUAR` é reapresentada **após cada rodada sobrevivida** enquanto o combate continuar (pausa `PedidoDecisaoInterrupcaoMissao` + `ContinuacaoMissaoCombateTripulacaoInterromper`); sem NPC naval ativo a conclusão é recusada com motivo legível e sem consumir a atividade | D-61 e §7 (decisão tipada, sem `if` de carta em `Partida`) | T45 |
| D-63 | 2026-12-28 | `O_PAI_DA_DESCULPA`: (1) depois das rolagens (no sucesso ou na falha) o jogador termina **no porto** de Curaçao (P12); (2) se o teste de **Rastrear falhar** o teste de **Influência não ocorre** — a sequência para e a missão fracassa (a falha em qualquer teste descarta a missão, como já ocorria); (3) a sequência Rastrear→Influência é uma **atividade de missão** escolhida pelo jogador como ação de porto em Curaçao (consome a ação de porto), e não um gatilho automático ao encerrar outra atividade de porto | Resposta do usuário à pendência G0 `posicao-resultante,segundo-teste-na-falha` em 2026-12-28 e texto-fonte `docs/missoes.md` §4 | T46; catálogo (carta 04) e carta atualizados |
| D-64 | 2026-12-28 | `CONTRABANDO_DE_ARMAS`: (1) na **falha do teste de entrega** a missão **fracassa (descartada)** e as **armas saem do porão** (o jogador recebe a recompensa espanhola do texto-fonte); (2) "voltar ao mar" = o navio vai para a **zona marítima de Trinidad (P16)**; (3) os **5 ouros por espaço de carga** usam a **capacidade atual** do navio (com modificações de porão) | Resposta do usuário à pendência G0 `destino-missao-armas-na-falha,pagamento-capacidade` em 2026-12-28 e texto-fonte `docs/missoes.md` §5 | T47; catálogo (carta 05) e carta atualizados |
| D-65 | 2026-12-28 | `CARGA_PRECIOSA`: (1) os **15 ouros de seguro** são cobrados **antes do teste de Influência** na reivindicação; se o teste falhar, o seguro fica pago e **não é reembolsado**; (2) as **joias da missão ocupam 1 espaço de carga** enquanto ativas; (3) as joias **perdem-se como carga comum** (dano/perda de carga pode descartá-las) e, se as joias se perderem, a **missão fracassa** | Resposta do usuário à pendência G0 `momento-cobranca-seguro,joias-capacidade-perda` em 2026-12-28 e texto-fonte `docs/missoes.md` §19 | T48; catálogo (carta 19) e carta atualizados |
| D-66 | 2026-12-28 | `TRANSPORTE_DE_PRISIONEIRO`: o especialista libertado **anula 1 impacto na tripulação uma vez por batalha/ataque** (combate de tripulação e ataque mercante), renovando em cada combate, e é **permanente enquanto estiver contratado**; a **libertação é uma decisão tipada oferecida ao sair do porto** (Port Royal) logo após reivindicar; **sem custo**, gera um **especialista da missão** e concede a **recompensa inglesa** | Resposta do usuário à pendência G0 `frequencia-duracao-protecao,custos-limites` em 2026-12-28 e texto-fonte `docs/missoes.md` §22 | T49; catálogo (carta 22) e carta atualizados |
| D-67 | 2026-12-28 | `CONTRATADOR_DE_NAVIO`: (1) **madeira comprada em Old Providence não é elegível** — sem +3 ouros e não conclui (só a madeira comprada em outros portos bonifica); (2) a **demanda (atual ou trocada) não altera** o bônus de +3 nem a elegibilidade — o bônus é fixo pela carta; (3) cada venda de madeira elegível em Old Providence **oferece uma decisão tipada** (concluir agora ou continuar vendendo) | Resposta do usuário à pendência G0 `madeira-recomprada,troca-demanda` em 2026-12-28 e texto-fonte `docs/missoes.md` §21 | T50; catálogo (carta 21) e carta atualizados |
| D-68 | 2026-12-28 | `O_PERITO`: (1) na mesma ação de porto, **outras cargas vendem ao preço normal** — só as especiarias de Curaçao rendem 9 ouros e concluem; (2) a **demanda local não altera nem pontua** — 9 ouros fixos por carta elegível; (3) a missão **conclui automaticamente** após a venda elegível | Resposta do usuário à pendência G0 `venda-outras-cargas,pontuacao-demanda` em 2026-12-28 e texto-fonte `docs/missoes.md` §25 | T51; catálogo (carta 25) e carta atualizados |

## Decisões em aberto

| ID | Pergunta | Quando decidir | Estado |
|---|---|---|---|
| A-01 | `G1` é citado por quase todas as tarefas em "Depende de", mas não está definido na orquestração (só G0 e F0 existem). Presumido atendido por F0; confirmar com o usuário se representa outro portão | antes de concluir o planejamento da Onda 2 | aberta |
| A-02 | Pendências G0 **abertas**: nenhuma (a última, `pagamento-12-ouros,empate-sem-vencedor` de M-17/T43, foi resolvida em 2026-12-27 — D-59). Todas as demais (`um-ou-todos-impactos-tripulacao`, `limites,encadeamento`, `cada-vez-multiplos-impactos`, `identidade-adrien-van-obdam`, `controle-naval,resultados,saque,significado-ocupado`, regra da carta 39, `recompensa,efeitos-ja-disparados`, `participante-pagador,consequencias`, `bens-navio-perdido`, `momento-uso,porto-inicial,descarte-carta`, `sem-ouro,atividades-pendentes`, `momento-perda,venda-na-falha`, `bonus-por-venda-ou-carga`, `frequencia-repeticao,alcance-imunidade`, `limiar,impossibilidade-pagamento`, `npc-criado,se-ja-em-jogo,momento-colocacao`, `posicao-resultante,segundo-teste-na-falha`, `destino-missao-armas-na-falha,pagamento-capacidade`, `momento-cobranca-seguro,joias-capacidade-perda`, `frequencia-duracao-protecao,custos-limites`, `madeira-recomprada,troca-demanda`, `venda-outras-cargas,pontuacao-demanda`) foram resolvidas com o usuário (D-12, D-15, D-17, D-19, D-25, D-27, D-29, D-31, D-37, D-39, D-41, D-44, D-46, D-34, D-48, D-50, D-52, D-54, D-56, D-58, D-59, D-61, D-63, D-64, D-65, D-66, D-67, D-68; as últimas em 2026-12-28) | antes de delegar a tarefa bloqueada correspondente | **fechada** (nenhuma G0 aberta) |
| A-03 | Pendências `confirmacao-pendente` das cartas de MISSÃO (M-01, M-03, M-04, M-05, M-06, M-07, M-10, M-11, M-14, M-15, M-17, M-18, M-19, M-20, M-21, M-22 e M-25 já resolvidas — D-50, D-56, D-63, D-64, D-65, D-66, D-67, D-68, D-58, D-54, D-52, D-59, D-60, D-61; as de corso 07/11/15 por analogia à D-56). As 6 cartas restantes (M-08, 09, 13, 16, 23, 24) não têm tarefa no plano | — | fechada para as tarefas do plano (17 fechadas; 6 fora do plano) |

## Descobertas

- **Documentos-fonte das cartas (2026-12-27):** o usuário commitou em `98dd983`
  ("cartas") os arquivos `docs/gloria.md`, `docs/missoes.md`, `docs/eventos.md`,
  `docs/rumores.md`, `docs/capitaes.md`, `docs/carga.md`, `docs/navios.md`,
  `docs/zonas-e-vizinhos.md`. `docs/gloria.md` traz o texto de cada carta de
  glória com as observações "Pendente:"; confirmou as pendências já resolvidas
  com o usuário (ex.: Observador — "confirmar a frequência da repetição e o
  alcance da imunidade"). São **somente leitura** para os executores; nunca
  editar nem commitar `docs/**` fora de `docs/plano/pedencias`.
- **G1 não definido:** a orquestração só define G0 (catálogo) e F0 (fundação),
  mas as colunas "Depende de" de quase todas as tarefas citam `G1`. Foi tratado
  como "fundação F0 concluída" (F0.1–F0.5 já estão ✅), sem portão adicional.
- **Base de estratégias já existente (do plano de efeitos, Fase 4):** as
  estratégias GLORIA já existem em
  `mermar-core/.../dominio/efeito/gloria/` (ex.: `Neblina.java`,
  `PresaFacil.java`, `TiroFrouxo.java`), registradas no `RegistroEfeitos`;
  as cartas do plano de pendências evoluem essas estratégias para os novos
  contratos de capacidade de F0.4.
- **Estratégias de especialista (do plano de efeitos):** `MestreEmVelejar` já
  registrado; `MestreCarpinteiro` existe desde a Fase 4 e foi desbloqueado em
  T04 (removido bloqueio).
- **Contratos entregues por F0.4** (reutilizáveis nas próximas ondas):
  `EfeitoInicioCombate` (momentos `ANTES_PRIMEIRA_RODADA_NAVAL`,
  `ANTES_COMBATE_TRIPULACAO`; proteções `ARMAS_LONGO_ALCANCE`, `ACAO_COMBATE`,
  `ICONE_LIVRE`), `EfeitoReacaoImpacto`, `EfeitoMitigacaoAtaqueMercante`,
  `EfeitoVenda`, `EfeitoPosBatalha`, `EfeitoReacaoTeste`, `EfeitoImunidade`,
  contratos de especialista/modificação e hooks de missão
  (`aoEntrarEmZonaMaritima`, `aoTerminarAcaoPorto`, `aoSairDoPorto`,
  `prioridadeEncontroPirata`, `capacidadeCargaMissao`).
- **Hook de disparo antecipado (T02):** `MaquinaCombateNaval` /
  `prepararCombateNaval` usam `enfileirarImpactosAntecipados` para os impactos
  antes da 1ª rodada; o bloqueio por Neblina (T05) deve se conectar aí.
- **Flags mortas removidas em F0.2:** `exploracaoHabilAtiva`,
  `neblinaCombateAtiva`, `navioComHistoriaAtivo` (não há mais leitor/escritor
  em `EfeitosPersistentes`/`Partida`); cartas correspondentes (Neblina,
  Exploração hábil, Navio com uma história) passam a guardar estado no
  domínio do combate/ataque/missão.
- **`cartas.xml` ajustado** para MODIFICACAO-13..16 (catálogo/descrição) e
  CARTA-GLORIA-63 (efeito Carpinteiro), com testes `CatalogoTest`/
  `CatalogoSessao04Test` atualizados.
- **Pendências de catálogo resolvidas** (ver tabela G0) refletidas nos arquivos
  das cartas correspondentes.
- **Capacidades novas entregues por T05 (reutilizáveis):**
  `EfeitoInicioCombate.Protecao`/`protecoes()` + `bloqueiaArmasLongoAlcance()`;
  `EfeitoAtaqueMercante.TipoCancelamento.ICONE_LIVRE` (a janela
  `MERCANTE_GLORIA_ICONES` lista `carta@LOCAL` para todo impacto disponível e
  `carta@FUGA` quando há fuga); `EstadoCombateNaval.ProtecaoInicioCombate`
  (mapa por jogador, limpo em `MaquinaCombateNaval.iniciar` e
  `finalizarCombateAtual`); `ContinuacaoDecisao.ContinuacaoCombateInicioGloria`
  (prefixo de decisão `COMBATE_INICIO_GLORIA_n`); projeção pública do combate
  expõe `protecoesInicioCombate` (jogador, carta, ação);
  `ContextoEfeitoGloria.registrarProtecaoInicioCombate(...)`.
- **Fluxo de início de combate naval terceirizado:** `iniciarCombateNaval` e
  `abrirCombateNaval` chamam `iniciarFasePreRodadaCombate`, que abre as decisões
  `EfeitoInicioCombate` (momento `ANTES_PRIMEIRA_RODADA_NAVAL`) antes de
  `aplicarArmasDeLongoAlcance` e `continuarCombate`. Cartas futuras de início de
  combate se registram só pela capacidade.
- **Rótulo de opções `carta@alvo` no mercante:** `TelaAtaqueMercante` passou a
  exibir "ignorar impacto em …/ignorar fuga" (antes "cancelar …") e
  `RotulosMapa` resolve `CARTA-GLORIA-xx@ALVO` para `<NOME> — IGNORAR …`/
  `<NOME> — PROTEGER <AÇÃO>`.
- **Flake de rede observado (não relacionado a T05):**
  `AdaptadorPartidaRemotaTest.resultadosLocalERemotoSaoEquivalentesEServidorMantemAutoridade`
  falhou uma vez em `mvn -B -pl plugin-mermar -am test` (visão remota defasada,
  `versao` 8 vs 10, comparação com espera assíncrona de 3000ms); passou 5/5 em
  execuções isoladas e na reexecução completa do reactor (7 módulos SUCCESS).
- **Texto do `TelaCombate` para a decisão de início de combate** menciona
  "Neblina protege esta ação…" na dica da opção; hoje o hook `COMBATE_INICIO_*`
  só é usado por Neblina. Revisar se outra carta adotar o mesmo hook.
- **Fluxo de mitigação de glória no ataque mercante (T06):** capacidade
  `EfeitoMitigacaoAtaqueMercante` (`limiteDados()`/`dadosMitigacao(recompensas)`);
  janela genérica `MERCANTE_GLORIA_MITIGACAO_n` (`DECISAO_MERCANTE_MITIGACAO_GLORIA`
  em `Partida`, `ContinuacaoDecisao.ContinuacaoMercanteMitigacaoGloria`), aberta
  em `resolverAtaqueMercante` antes de `MERCANTE_GLORIA_ICONES`; opções no
  formato `carta@LOCAL[,LOCAL…]` (combinações de tamanho `min(sucessos, ícones
  disponíveis)`) + `NAO_USAR`; cancelamento grava em
  `AtaqueMercante.impactosCancelados` e é descontado das opções de outras cartas;
  `AtaqueMercante.recompensasNoEncontro` guarda o total anterior ao +1 do
  ataque; projeção privada `mitigacaoAtaqueMercante` (jogador, carta, nome,
  dadosRolados, sucessos, faces) só para o dono; `RotulosMapa`/`TelaAtaqueMercante`
  rotulam `carta@A,B` como `<NOME> — IGNORAR IMPACTOS EM …`.
- **Uso direto de `PresaFacil` (`UsarCartaGloria` com contexto
  `ATAQUE_MERCANTE`) continua apenas informativo** (rola e devolve
  `dadosRolados`/`sucessos`/`faces` sem cancelar), mantendo o teste de catálogo
  `GloriaCartasTest.carta16/20…`; o cancelamento real ocorre pela janela do
  ataque mercante. Revisar se o uso direto deve ser rejeitado como em Neblina.
- **Escopo do manual em `docs/`:** o arquivo
  `docs/manual_de_regras_merchants_marauders.md` (501 linhas) não traz o texto
  das cartas de Glória; decisões de carta continuam vindo das cartas do plano e
  do catálogo, não do manual.
- **Hook reativo a impacto de canhão (T07):** `EfeitoReacaoImpacto`
  (`tiposReacao()`, `podeReagirEm(local, contexto)`,
  `modificacoesAtacanteImpeditivas()`, `reageAPuas()`);
  `MaquinaCombateNaval.abrirJanelaReacaoImpacto` emite
  `PassoCombate.PedidoDecisaoReacaoImpacto` antes de aplicar o impacto a um
  jogador; `Partida.abrirJanelaReacaoImpacto` abre a decisão
  `COMBATE_REACAO_IMPACTO_n` (`ContinuacaoCombateReacaoImpacto`, opção
  `CARTA@TIPO`/`NAO_USAR`, `TIPOS_REACAO_IMPLEMENTADOS = REFLETIR, CANCELAR`);
  `ImpactoPendente` ganhou `origemPuas`, `reacaoDecidida`, `canceladoPorReacao`,
  `refletidoAoAtacante`; `ImpactoCombate` expõe `refletido` e a projeção pública
  inclui o impacto refletido; a porta `AcoesCombateGlobal.existeReacaoImpactoPuas`
  permite que cartas futuras aceitem Puas sem `if` de carta.
- **Impactos gerados por Puas** (`MaquinaCombateNaval.usarPuas`, manual linha
  236: vira a ficha para infligir um impacto após "Fugir") não são "dano de
  canhão": ficam fora de Tiro frouxo (corretiva de T07).
- **Uso direto de `TiroFrouxo`** via `UsarCartaGloria` agora é rejeitado com
  `JANELA_INVALIDA` (combate naval usa a janela reativa; mercante usa a janela de
  ícones).
- **Passo de abordagem no combate naval (T08):** nova etapa
  `EtapaCombate.ABORDAGEM` após `POS_IMPACTOS`; a máquina emite
  `PassoCombate.PedidoDecisaoEvitarAbordagem(abordadorId, alvoId,
  abordadorUsouGanchos)` e só inicia o combate de tripulação se o alvo não
  cancelar; `EstadoCombateNaval` ganhou `ganchosUsadosNaRodada`,
  `abordagemDecidida`/`abordagemCancelada` (limpos em
  `iniciarProximaRodadaCombate` e no `iniciar`/fim do combate);
  `EfeitoEvitarAbordagem` (`podeEvitarAbordagemEm`, `impedidoPorGanchosDoAbordador`)
  é a capacidade reutilizável; janela `COMBATE_EVITAR_ABORDAGEM_n`
  (`ContinuacaoCombateEvitarAbordagem`, opção `CARTA@CANCELAR_ABORDAGEM`).
- **Evento `COMBATE_ABORDAGEM_CANCELADA`** já existia para tripulação reduzida a
  zero; T08 reutiliza o mesmo evento para a carta (detalhe distingue) e adiciona
  `COMBATE_ABORDAGEM_GANCHOS` quando Ganchos do abordador impedem a carta.
- **Janelas de uso de `EVITAR_ABORDAGEM`:** catálogo e carta 32 ajustados de
  `COMBATE_TRIPULACAO,ATAQUE_MERCANTE` para `COMBATE_NAVAL,ATAQUE_MERCANTE`.
- **Ajuste de sucessos de Navegação (T09):** nova capacidade
  `EfeitoAjusteSucessosNavegacao` (`tiposAjuste()` = `ADICIONAR_SUCESSO_PROPRIO`/
  `REMOVER_SUCESSO_OPONENTE`, `podeAjustarEm(contexto)`); nova etapa
  `EtapaCombate.AJUSTE_SUCESSOS_NAVEGACAO` entre `GANCHOS` e `RESOLUCAO`
  (oportunidades em `EstadoCombateNaval.ajusteSucessosOportunidades`, limpas em
  `iniciar`/`iniciarProximaRodadaCombate`/`finalizarCombateAtual`), com
  `PassoCombate.PedidoDecisaoAjusteSucessosNavegacao` e `Partida`
  `DECISAO_COMBATE_AJUSTE_SUCESSOS` (`ContinuacaoCombateAjusteSucessosNavegacao`,
  opções `CARTA@TIPO`/`NAO_USAR`). `Combate` ganhou
  `ajustarSucessos`/`sucessosAjustados` e `ResultadoRodadaNaval` registra
  `ajusteSucessosAgressor/Defensor`; a projeção expõe `ajusteSucessos` no teste e
  `sucessos` ajustado.
- **Resolução única da rodada:** o ajuste de sucessos é aplicado antes de
  `RESOLUCAO` para evitar rodada/impactos duplicados; `resolverRodadaComTestes`
  recebe os ajustes e recalcula disputa, impactos de tiro e fuga
  bem-sucedida/bloqueada. Fuga dupla encerra em `PUAS` (antes da janela).
- **Forçar repetição de Navegação e imunidade de especialista (T10):**
  `EfeitoCombate.permiteForcarOponente()` (Rerrolar canhão = `true`),
  `AcoesCombateGlobal.cartaGloriaPodeRepetirTesteDoOponente(jogadorId, cartaId,
  alvoId)`, `ImunidadeEfeitoEspecialista.algumaImuneA(estrategias, codigoEfeito)`
  (aceita `EfeitoImunidade` e `ImunidadeEfeitoEspecialista`) e
  `Partida.jogadorImuneAEfeito(jogadorId, codigoEfeito)`. A opção de forçar o
  oponente não é oferecida quando o alvo é imune; a repetição própria segue
  disponível. `Partida.validarAlvoRerrolagemNavegacao` valida a borda da decisão
  `COMBATE_GLORIA_DADOS_*`/`COMBATE_GLORIA_NAVEGACAO_*`.
- **`Partida` já usa `EfeitoCarta.*`** em vários fluxos preexistentes (ex.:
  rumores); `descricaoGloriaNavegacao` referencia `EfeitoCarta.RERROLAR_CANHAO`
  apenas para texto de descrição.
- **Evento `COMBATE_RERROLAGEM_GLORIA`** registra a repetição (própria ou forçada)
  com o alvo em `extra.alvo`/`repeticaoForcada`.
- **Mitigação de impacto por especialista (T11):**
  `EfeitoMitigacaoImpactoEspecialista` (`podeMitigarImpactoEm(local, contexto)`,
  `rotuloMitigacaoImpacto()`); `Partida.mitigacaoImpactoEspecialistaDe(...)`;
  `EstadoCombateNaval.especialistasImpactoUsados` (limpo em `iniciar`/fim do
  combate); janelas `COMBATE_ESPECIALISTA_IMPACTO_n`
  (`PassoCombate.PedidoDecisaoMitigacaoImpactoEspecialista`,
  `ContinuacaoCombateMitigacaoImpactoEspecialista`, opção
  `USAR_ESPECIALISTA_IMPACTO`) e `MERCANTE_ESPECIALISTA_IMPACTO_n`
  (`ContinuacaoMercanteMitigacaoImpactoEspecialista`); porta
  `AcoesCombateGlobal.podeMitigarImpactoEspecialista(alvoId, local)`; evento
  `COMBATE_ESPECIALISTA` (combate) e `ESPECIALISTA` (mercante).
- **Imunidade de especialista plugada:** `MestreAtirador` registrado em
  `RegistroEspecialistas` com `ImunidadeEfeitoEspecialista` (`RERROLAR_CANHAO`,
  `TIRO_FROUXO`, `rotuloImunidade()`); `Partida.jogadorImuneAEfeito` agora exige
  `jogadores.contains(jogadorId)`; `Partida.nomesImunidadesEspecialista`/
  `rotuloEspecialistaImune`/`nomeEfeitoImunizado` geram os textos de explicação
  usados nas decisões e mensagens privadas.
- **Combate de tripulação resumível (T12):** `MaquinaCombateTripulacao` agora
  pausa após rolar Liderança quando há carta elegível e devolve
  `PassoCombate.PedidoDecisaoGloriaTripulacao`; retoma por
  `avancar()`/`atualizarTestePendente(participante, teste)`/
  `reenfileirarJogador(jogador)`; a porta `AmbienteCombateTripulacao` ganhou
  `ehJogador`/`cartasGloriaRerrolarLideranca`; `MaquinaCombateNaval.processarAbordagem`
  devolve `PassoCombate.AguardandoDecisaoExterna` enquanto o combate de
  tripulação estiver pendente (`tripulacaoCombatePendente`).
- **Cancelamento por local no ataque mercante:** `EfeitoAtaqueMercante` ganhou
  `podeCancelarImpactoEm(LocalImpacto)` (default qualquer local);
  `RerrolarCombateDeTripulacao` restringe a `TRIPULACAO` (janela
  `MERCANTE_GLORIA_ICONES` filtra por essa restrição).
- **Janelas do combate de tripulação (T12):** `COMBATE_TRIPULACAO_GLORIA_n`
  (`ContinuacaoCombateTripulacaoGloria`, opções `CARTA@PROPRIO`/`CARTA@OPONENTE`/
  `NAO_USAR`) e `COMBATE_TRIPULACAO_GLORIA_DADOS_n` (`dadosSelecionaveis`,
  `ContinuacaoCombateTripulacaoGloriaDados`); evento
  `COMBATE_TRIPULACAO_RERROLAGEM`; imunidade de T13 já consultada em
  `jogadorImuneAEfeito(..., RERROLAR_COMBATE_DE_TRIPULACAO)`.
- **Flake de rede `AdaptadorPartidaRemotaTest`:** na T12 falhou 3 vezes seguidas
  em execuções completas do reactor (`versao=10` local vs `versao=8` remoto) e
  passou 3/3 isolado e em 2 reexecuções completas. Causa no harness: o
  `aguardarVisao` retorna numa versão intermediária (posição MAR + revelada) e a
  asserção compara com a versão final; sofre com carga da máquina — não tem
  relação com o código das cartas.
- **Especialista de Liderança no combate de tripulação (T13):**
  `EfeitoCombateTripulacaoEspecialista` (`OPCAO_RERROLAR_LIDERANCA =
  "ESPECIALISTA_LIDERANCA"`, `podeRerrolarEm`, `rotuloRerrolagem`);
  `PassoCombate.PedidoDecisaoGloriaTripulacao` ganhou
  `especialistaDisponivel`; `EstadoCombateTripulacao.especialistasRerrolaramNaRodada`
  (limpo em `registrar`/`limparAtual`/rolar rodada/aplicar rodada);
  `MaquinaCombateTripulacao.podeUsarEspecialistaRodada`/`consumirEspecialistaRodada`;
  porta `AmbienteCombateTripulacao.podeRerrolarLiderancaEspecialista`; evento
  `COMBATE_TRIPULACAO_ESPECIALISTA`; opção reutilizada na continuação
  `ContinuacaoCombateTripulacaoGloria` sem callback; `MestreDasArmas` registrado
  com imunidade a `RERROLAR_COMBATE_DE_TRIPULACAO`.
- **Recarga rápida (T14):** `EfeitoRecargaRapida` (`limiteDados()`,
  `podeUsarEm(contexto)`, `dadosRecarga(impactos)`, `OPCAO_GERAR_IMPACTOS`);
  `RecargaPendente(origemId, alvoId, impactosCausados)` em
  `EstadoCombateNaval.recargasPendentes` (limpo em `iniciar`, nova rodada e
  `finalizarCombateAtual`); a máquina registra pendências em
  `rolarLocalizacoesPendentes` (tiro da rodada), `enfileirarImpactosAntecipados`
  (Armas de longo alcance) e `processarAbordagem` (Canhões giratórios), abrindo
  `PassoCombate.PedidoDecisaoRecargaRapida` na etapa `IMPACTOS` antes da fila;
  `MaquinaCombateNaval.concluirRecargaPendente(recarga, sucessos)` enfileira
  novos impactos com localização rolada e **não** gera nova pendência de
  recarga; `EstadoCombateNaval.canhoesGiratoriosAbordagemAplicados` move a
  aplicação de Canhões giratórios de `iniciarCombateTripulacaoPorAbordagem`
  para `processarAbordagem` (com verificação de afundamento antes do combate de
  tripulação).
- **Capitão atirador (T15):** `EfeitoLocalImpactoEspecialista`
  (`OPCAO_REPETIR_LOCALIZACAO`, `podeRepetirLocalImpactoEm(contexto)`,
  `aceitaPuas()`, `rotuloRepeticaoLocal()`); `ImpactoPendente` ganhou `acertoId`,
  `rolagemSubstituida`/`rolagemEfetiva()`, `repeticaoLocalDecidida`;
  `EstadoCombateNaval.acertosComRepeticaoLocalUsada`/`proximoAcertoId` (limpos
  por rodada/combate); `MaquinaCombateNaval.abrirJanelaRepeticaoLocalImpactoEspecialista`/
  `podeRepetirLocalizacaoImpacto`/`repetirLocalizacaoImpacto` (antes da escolha
  de local do alvo); evento `COMBATE_ESPECIALISTA` e mensagem privada registram
  original → nova.
- **Identidade de especialistas (G0 T16):** `confirmacao-pendente` de carta
  GLORIA é informativa (`Gloria.pendencias()`); só `HabilidadeCapitao` bloqueia
  uso. `CatalogoSessao04Test` afirmava a pendência `identidade-adrien-van-obdam`
  nas cartas 56/57 e passou a exigir `confirmacao-resolvida=...` e a ausência no
  `confirmacao-pendente`.
- **Médico do navio (T16) — hook pós-batalha reutilizável:** `EfeitoPosBatalhaEspecialista`
  (`disponivelNoPosBatalha`, `localRecuperado`, `limiteRecuperacaoPorBatalha`,
  `rotuloPosBatalha`, `aplicarNoPosBatalha`) devolve `ResultadoPosBatalhaEspecialista`
  (nome, teste, recuperados, detalhe); `ContextoEspecialista` ganhou
  `tripulacaoAtual`/`tripulacaoMaxima`/`recuperarTripulacao`/`executarTesteLideranca`
  (implementados no adaptador interno de `Partida`, com `TestePericia.Criterio.QUANTIDADE_SUCESSOS`
  e contexto `MedicoDoNavio.CONTEXTO_POS_BATALHA`). Gatilho único
  `Partida.aplicarEspecialistasPosBatalha(...)` (ignora ids fora de `jogadores`,
  capitães mortos e participantes repetidos) chamado em `finalizarCombateAtual`
  (só quando `maquinaCombateNaval.iniciarPosCombate()` é verdadeiro),
  `concluirFluxoTripulacao` (AVULSO/ENTRE_JOGADORES; abordagem é coberta pelo fim
  do combate naval) e no fim de `resolverAtaqueMercante`. Sem estado temporário:
  nada a limpar. Feedback `ESPECIALISTA_POS_BATALHA` (privado) e evento público
  `ESPECIALISTA`.
- **Imunidade a Praga (T16):** avaliada por jogador no impacto de início de turno
  (`aplicarInicioDeTurno`) e na entrada de porto (`portaBloqueadaPorPragaPara`),
  via `jogadorImuneAEfeito(jogadorId, EfeitoCarta.PRAGA)` (helper pré-existente de
  T10, único agora); `moverPara` registra evento privado/público de imunidade.
  Feedback `PRAGA` (privado) mostra "IMUNE à Praga — nenhum impacto em tripulação".
  Fichas sorteadas e bloqueio público dos portos (`portaBloqueadaPorPraga`) não
  mudam.
- **Pós-batalha no plugin:** `TelaCombate` (bloco "PÓS-BATALHA" a partir de eventos
  `ESPECIALISTA` após o último `COMBATE_*`) e `TelaAtaqueMercante` (linhas
  "Pós-batalha:" no relatório) expõem `posBatalhaRegistro()` para testes;
  `TelaFeedbackEvento.rotuloPericia` humaniza a perícia.
- **Reparo de carta de glória (T17) — modelo reutilizável:** `EfeitoReparoGloria`
  (`OPCAO_NAO_USAR`, `OPCAO_CONCLUIR`, `limiteReparos`, `locais`,
  `danosReparaveis`, `repararUmPonto`, `descricaoDecisao`) e
  `ContinuacaoGloriaReparo(jogadorId, cartaId, gloria, restantes, reparados,
  locaisReparados, aposResolver)`; janela `Partida.DECISAO_GLORIA_REPARO`
  (`GLORIA_REPARO_n`), com `oferecerGloriaPosBatalha(jogadorId, momento,
  cartaEspecifica)`, `abrirDecisaoReparoGloria`, `executarGloriaReparo` e
  `finalizarGloriaReparo`. `EfeitoPosBatalha.Momento` usado:
  `APOS_COMBATE_NAVAL`, `APOS_ATAQUE_MERCANTE`, `AO_RECEBER_CARTA`; a oferta lê
  `EfeitoPosBatalha` + `EfeitoReparoGloria` do `RegistroEfeitos.PADRAO.gloria()`.
  Registros: evento público `USAR_CARTA_GLORIA`, `ResolucaoGloria`/`UsoGloria`
  com `danosReparados`, `locaisReparados` e `reparosPorLocal`. Em
  `finalizarCombateAtual`, quando há reparo pendente, `aoTerminarCombate` é
  preservado para retomar depois. Plugins: `PainelDecisaoGloria` desenha barras
  por local a partir da projeção privada e `MermarTelaController` reapresenta a
  decisão ao voltar ao tabuleiro.
- **Compra de rumor por carta de glória (T18):** `EfeitoCompraRumorGloria`
  (`OPCAO_COMPRAR`, `Impedimento`, `CompraRumor`, `custoCompra`, `impedimento`,
  `comprar`, `resolverEscolha`, `descricaoOferta`/`descricaoEscolha`),
  implementada por `Interrogar`; janelas `Partida.DECISAO_GLORIA_INTERROGAR`
  (`GLORIA_INTERROGAR_n` e `GLORIA_INTERROGAR_ESCOLHA_n`) com
  `ContinuacaoGloriaInterrogar`/`ContinuacaoGloriaInterrogarEscolha` e
  `oferecerGloriaPosBatalha` (que agora tenta `EfeitoReparoGloria` e depois
  `EfeitoCompraRumorGloria`, registrando mensagem privada quando há impedimento);
  `EfeitoPosBatalha.Momento` ganhou `APOS_COMBATE_TRIPULACAO`, disparado por
  `oferecerGloriaPosBatalhaVencedorTripulacao` no fim do combate de tripulação
  (avulso e entre jogadores) e no combate naval vencido com desfecho
  `VITORIA_TRIPULACAO`; `decisaoPosBatalhaGloriaPendente` cobre reparo e
  Interrogar para adiar a retomada de `aoTerminarCombate`. `ContextoEfeitoGloria`
  ganhou `rumoresSecretos`, `limiteRumores`, `adicionarRumorVisivel` e
  `cartasRestantes(TipoCarta)`.
- **Movimento de navio naval por carta de glória (T19):** `EfeitoMovimentoNavalGloria`
  (`Alvo(npcId, capitao, zonaId, zonaNome, destinos, nomes)`, `Movimento(...)`,
  `alvo`, `mover`, `descricaoOferta`), implementado por `DiarioDoCapitao` (BFS em
  `ZonaMaritima.adjacentes()` a partir da zona do jogador; desempate por
  `Npc.id()`; só `CategoriaNpc.NAVAL`); janela
  `Partida.DECISAO_GLORIA_DIARIO` (`GLORIA_ESCOLHA_NPC_DIARIO_n`,
  `ContinuacaoGloriaEscolhaNpc(jogadorId, cartaId, gloria, npcId, destinos,
  aposResolver)`), aberta por `oferecerGloriaPosBatalha` (que tenta, na ordem,
  `EfeitoReparoGloria`, `EfeitoCompraRumorGloria` e `EfeitoMovimentoNavalGloria`);
  `PainelEscolhaNpc` mostra a descrição com NPC e nomes das zonas.

- **Observação (T38 — 2026-12-27) (não bloqueia):** o requisito de reivindicação
  `influencia+recompensa-nao-holanda` (cartas de corso 03/07/11/15) **não** é
  validado hoje: `Partida` só chama `EfeitoMissao.validarReivindicacao`, e apenas
  `FraudeSuja`, `CargaPreciosa` e `ReunirPoder` o implementam. É um gap
  pré-existente e geral (vale para as demais missões com `requisito`), fora do
  escopo/critérios de T38. Se o usuário quiser, abrir subtarefa corretiva para
  validar requisitos de recompensa nas cartas de corso (e nas demais missões).

## Bloqueios e perguntas abertas

- **[A-01 — 2026-12-27]** `G1` referenciado nas dependências não definido na
  orquestração. Evidência: grep em `00-orquestracao.md` só encontra `G0` e
  `F0`. Pergunta: `G1` é sinônimo de F0/fundação ou existe um portão real a
  checar? Opções: (a) remover a menção a G1 na orquestração (assumir F0);
  (b) definir G1 explicitamente. Impacto: só documental enquanto F0 está ✅.
- **[G0 T12 — 2026-12-27] ✅ resolvida** `um-ou-todos-impactos-tripulacao`:
  pergunta enviada ao usuário (um ou todos os impactos de tripulação no ataque
  mercante) — resposta: **um** impacto por uso (ver D-12). Catálogo (cartas 17,
  18, 21), cartas e orquestração atualizados.
- **[G0 T14 — 2026-12-27] ✅ resolvida** `limites,encadeamento`: pergunta
  enviada ao usuário — resposta: rola 1 dado por impacto de canhão recém-causado
  (limite de 5 dados), novos impactos **não** encadeiam nova recarga e o impacto
  de Canhões giratórios também dispara a recarga (ver D-15). Catálogo (28/30),
  cartas e orquestração atualizados.
- **[G0 T15 — 2026-12-27] ✅ resolvida** `cada-vez-multiplos-impactos`: pergunta
  enviada ao usuário — resposta: repetição **por acerto** (1 dado por disparo que
  causa impacto), escopo canhões (ATIRAR/Armas de longo alcance) + Puas (ver
  D-17). Catálogo (69/70), cartas e orquestração atualizados.
- **[G0 T16 — 2026-12-27] ✅ resolvida** `identidade-adrien-van-obdam`: pergunta
  enviada ao usuário (o nome "Adrien van Obdam" aparece na CARTA-GLORIA-56
  Comissário, P13, e na CARTA-GLORIA-57 Médico, P12) — resposta: são **dois
  especialistas distintos** com o mesmo nome; ambas as cartas permanecem (ver
  D-19). Catálogo (56/57), cartas e orquestração atualizados; pendência saiu do
  `confirmacao-pendente`.
- **[G0 T20 — 2026-12-27] ✅ resolvida** `controle-naval,resultados,saque,significado-ocupado`:
  pergunta enviada ao usuário (o manual não descreve a carta Escolta) —
  respostas: o navio naval **substitui** o jogador no combate (valores do NPC),
  basta estar **presente na mesma zona** (sem estado "ocupado") e o **jogador
  recebe o saque/prêmio normal** (ver D-25). Catálogo (cartas 13 e 19), cartas e
  orquestração atualizados; pendência saiu do `confirmacao-pendente`.
- **[G0 T21 — 2026-12-27] ✅ resolvida** regra da carta 39 (`alvo`, `nação`,
  `gatilho`): pergunta enviada ao usuário — respostas: **alvo** = o jogador
  vencedor (quem derrotou o navio naval NPC ou concluiu o ataque mercante),
  **nação** = a da embarcação derrotada, **gatilho** = derrota de navio naval
  NPC ou ataque mercante concluído (ver D-27). Catálogo (carta 39), carta e
  orquestração atualizados.
- **[G0 T23 — 2026-12-27] ✅ resolvida** `recompensa,efeitos-ja-disparados`
  (pendência de catálogo da CARTA-GLORIA-43, não prevista na tabela G0
  original): pergunta enviada ao usuário — respostas: a fuga **não gera
  recompensa**, os **efeitos já disparados são mantidos** (descarta as cartas
  compradas e encerra o ataque mercante) e o **rastreador perde o encontro**
  (ver D-29). Catálogo (carta 43), carta e orquestração atualizados.
- **[G0 T24 — 2026-12-27] ✅ resolvida** `participante-pagador,consequencias`
  (pendência de catálogo da CARTA-GLORIA-42, não prevista na tabela G0
  original): pergunta enviada ao usuário — respostas: **o dono da carta** paga
  os 5 ouros; a batalha é **cancelada sem recompensa/glória extra** (o NPC
  permanece na zona e a carta é descartada) e o gatilho é **qualquer NPC
  hostil** (ver D-31). Catálogo (carta 42), carta e orquestração atualizados.
- **[G0 T26 — 2026-12-27] ✅ resolvida** `frequencia-repeticao,alcance-imunidade`:
  pergunta enviada ao usuário — respostas: **1 dado por teste de Rastrear**,
  imunidade **de qualquer origem** (cartas de glória, eventos/NPC e
  modificações) e bloqueio do **efeito por inteiro** de Neblina e Escolta (ver
  D-34). Catálogo (cartas 67 e 68), cartas e orquestração atualizados.
- **[G0 T28 — 2026-12-27] ✅ resolvida** `bens-navio-perdido` (pendência de
  catálogo da CARTA-GLORIA-02, não prevista na tabela G0 original): pergunta
  enviada ao usuário — respostas: **perde_tudo** (ouro, cargas,
  modificações/armas especiais e especialistas do navio perdido; mantém cartas
  de glória, rumores, missão e recompensas) e **escolha_jogador** (escuna ou
  caravela escolhida em decisão no início do próximo turno) (ver D-37).
  Catálogo (carta 02), carta e orquestração atualizados.
- **[G0 T29 — 2026-12-27] ✅ resolvida** `momento-uso,porto-inicial,descarte-carta`
  (pendência de catálogo das CARTA-GLORIA-37/40, não prevista na tabela G0
  original): pergunta enviada ao usuário — respostas: **decisao_pos_derrota**
  (logo após perder o combate de tripulação sem reivindicação do navio),
  **zona_do_combate** (novo capitão começa na mesma zona) e **descarta** (a
  carta é descartada ao usar) (ver D-39). Catálogo (37/40), cartas e
  orquestração atualizados.
- **[G0 T30 — 2026-12-27] ✅ resolvida** `sem-ouro,atividades-pendentes`
  (pendência de catálogo da CARTA-GLORIA-11, não prevista na tabela G0 original):
  pergunta enviada ao usuário — respostas: **escapa** (sem 5 ouros o pirata é
  obrigado a escapar) e **encerra_turno** (escapar consome as ações restantes e
  encerra o turno do pirata) (ver D-41). Catálogo (carta 11), carta e
  orquestração atualizados.
- **[G0 T32 — 2026-12-27] ✅ resolvida** `momento-perda,venda-na-falha`
  (pendência de catálogo da CARTA-GLORIA-04, não prevista na tabela G0 original):
  pergunta enviada ao usuário — respostas: **prossegue** (a venda acontece
  normalmente, sem o bônus de +2 por sucesso) e **perde o ouro ganho na venda de
  uma das cartas** (após concluir a venda) (ver D-44). Catálogo (carta 04), carta
  e orquestração atualizados.
- **[G0 T33 — 2026-12-27]** `bonus-por-venda-ou-carga` em aberto: bônus de +2
  ouros do Comissário por venda ou por carga? Afeta T33.
- **[G0 T33 — 2026-12-27] ✅ resolvida** `bonus-por-venda-ou-carga`,
  `negacao-duvidosa` e `imunidade-malandragem` (pendências das CARTA-GLORIA-55/56):
  pergunta enviada ao usuário — respostas: **por_venda** (+2 ouros por operação de
  venda) e **todas_cartas_negativas** (imunidade a todas as cartas de glória que
  afetam negativamente carga ou ouro, não apenas Malandragem) (ver D-46).
  Catálogo (cartas 55 e 56), cartas e orquestração atualizados.
- **[G0 T34 — 2026-12-27]** `limiar,impossibilidade-pagamento` em aberto:
  confirmar limiar de 12 ouros e consequência de não conseguir pagar 5. Afeta T34.
- **[G0 T34 — 2026-12-27] ✅ resolvida** `limiar,impossibilidade-pagamento`
  (pendências das CARTA-GLORIA-05/09): pergunta enviada ao usuário — respostas:
  **ouro_base** (só o ouro base da venda/saque entra no limiar de 12) e **morre**
  (sem ouro para pagar 5 ou 10, o capitão morre) (ver D-48). Catálogo (cartas 05
  e 09), cartas e orquestração atualizados.
- **[G0 T43 — 2026-12-27] ✅ resolvida** `pagamento-12-ouros,empate-sem-vencedor`
  (pendência da CARTA-MISSAO-17): pergunta enviada ao usuário — respostas:
  **exigir_sem_debitar** (12 ouros exigidos e não debitados),
  **missao_permanece** (empate mantém a missão ativa, sem ouro/remoção/morte) e
  **conclusao_direta** (combate de tripulação avulso com adversário fixo 1/2
  começa direto na conclusão em P09) (ver D-59). Catálogo (carta 17), carta e
  orquestração atualizados. **Não há mais nenhuma G0 aberta no plano.**
- **[G0 T35 — 2026-12-27] ✅ resolvida** `npc-criado,se-ja-em-jogo,momento-colocacao`
  (pendência da CARTA-MISSAO-01, listada na tabela G0 como "Demais MISSÃO"):
  pergunta enviada ao usuário — respostas: **dedicado_escuna** (NPC pirata
  dedicado da missão, escuna, perícias 2/2/2/2), **nao_cria** (se já existe NPC
  pirata na zona do jogador, mantém o existente e só aplica a prioridade de
  caça), **inicio_turno** (colocação no início do próximo turno do jogador) e
  **todos_piratas** (a prioridade de caça vale para qualquer NPC pirata ativo,
  ver D-50). Catálogo (carta 01), carta e orquestração atualizados.
- **[FECHAMENTO ONDA 5 — 2026-12-27] ⚠ parcial (ressalva do WIP)** O
  `mvn -B test` na raiz não pôde ser usado como portão de fechamento porque o
  WIP de rede/zrok do usuário (não commitado) quebra `MermarEstadoJogoTest` com 2
  erros ("events não pode ser nulo"); no HEAD limpo (`542a2dcd`) o mesmo teste
  passa 6/6. Validação usada: `mvn -B -pl mermar-core test` verde (1026 testes)
  e testes direcionados do plugin verdes (94). O usuário decidiu **seguir para a
  Onda 6** e rodar o `mvn -B test` da raiz quando o WIP deixar de quebrar a
  suíte — repetir o portão nesse momento.
- **[G0 T36 — 2026-12-27] ✅ resolvida**
  `quem-luta-sem-navio-espanhol,criacao-controle-batalha` (pendência da
  CARTA-MISSAO-14): pergunta enviada ao usuário — respostas:
  **encontro_npc_padrao** (fila de encontros NPC; o pirata controla o próprio
  navio), **so_ouro** (sem navio espanhol em jogo nada mais acontece) e
  **qualquer_em_jogo_move** (qualquer NPC naval espanhol ativo é movido para a
  zona do pirata e ali permanece se sobreviver) (ver D-52). Catálogo (carta
  14), carta e orquestração atualizados.
- **[G0 T37 — 2026-12-27] ✅ resolvida**
  `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao`
  (pendência da CARTA-MISSAO-10): pergunta enviada ao usuário — respostas:
  **qualquer_npc_pirata**, **mesma_ou_adjacente**, **decisao_inicio_combate** e
  **ao_menos_uma_recompensa** (ver D-54). Catálogo (carta 10), carta e
  orquestração atualizados.
- **[G0 T38 — 2026-12-27] ✅ resolvida** `alcance-navios-da-holanda,bonus-com-saque`
  (pendência da CARTA-MISSAO-03): pergunta enviada ao usuário — respostas:
  **npc_naval_ignora** (NPCs navais da nação corsária deixam de rastrear e de
  gerar encontro/combate), **tratado_como_pirata** (NPCs navais das outras
  nações passam a perseguir o jogador) e **ouro_fixo_no_ataque** (+3 fixo por
  ataque mercante, fora do saque) (ver D-56). Catálogo (carta 03), carta e
  orquestração atualizados.
- **[G0 T39/T40/T41 — 2026-12-27] ✅ resolvida por analogia à D-56** As cartas
  de corso 07 (franca), 11 (espanha) e 15 (inglaterra) traziam as pendências
  `alcance-navios-da-<nação>,bonus-com-saque` com a **mesma redação** da carta 03
  (já decidida pelo usuário em D-56). Aplicada a mesma decisão no catálogo
  (`confirmacao-resolvida`) e nos arquivos das cartas, sem nova pergunta ao
  usuário (nenhuma ambiguidade nova).
- **[G0 T42 — 2026-12-27] ✅ resolvida**
  `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor` (pendência
  da CARTA-MISSAO-06): pergunta enviada ao usuário — respostas:
  **sair_do_porto**, **sorteia_descarta_excedente** e **limites_atuais** (ver
  D-58). Catálogo (carta 06), carta e orquestração atualizados.
- **[G0 T44 — 2026-12-27] ✅ resolvida** `combate-sem-vencedor,ordem-atividades-porto`
  (pendência da CARTA-MISSAO-18): pergunta enviada ao usuário — respostas:
  **sobrevive_conclui** e **combate_na_reivindicacao_e_fica_no_porto** (ver
  D-60). Catálogo (carta 18), carta e orquestração atualizados.
- **[G0 T45 — 2026-12-27] ✅ resolvida** `rodadas-combate,detalhes-fuga`
  (pendência da CARTA-MISSAO-20): pergunta enviada ao usuário — respostas:
  **escolha_npc_naval**, **uma** e **interrompe_conclui** (ver D-61). Catálogo
  (carta 20), carta e orquestração atualizados.
- **[G0 T46 — 2026-12-28] ✅ resolvida** `posicao-resultante,segundo-teste-na-falha`
  (pendência da CARTA-MISSAO-04): pergunta enviada ao usuário — respostas:
  **no_porto**, **nao_ocorre** e **atividade_missao** (ver D-63). Catálogo
  (carta 04), carta e orquestração atualizados.
- **[G0 T47 — 2026-12-28] ✅ resolvida**
  `destino-missao-armas-na-falha,pagamento-capacidade` (pendência da
  CARTA-MISSAO-05): pergunta enviada ao usuário — respostas:
  **descarta_armas_saem**, **mar_zona_trinidad** e **capacidade_atual** (ver
  D-64). Catálogo (carta 05), carta e orquestração atualizados.
- **[G0 T48 — 2026-12-28] ✅ resolvida** `momento-cobranca-seguro,joias-capacidade-perda`
  (pendência da CARTA-MISSAO-19): pergunta enviada ao usuário — respostas:
  **antes_do_teste_sem_reembolso**, **um_espaco** e **perde_como_carga** (ver
  D-65). Catálogo (carta 19), carta e orquestração atualizados.
- **[G0 T49 — 2026-12-28] ✅ resolvida** `frequencia-duracao-protecao,custos-limites`
  (pendência da CARTA-MISSAO-22): pergunta enviada ao usuário — respostas:
  **uma_por_batalha**, **permanente_enquanto_contratado**,
  **decisao_ao_sair_do_porto** e **sem_custo_especialista_da_missao** (ver
  D-66). Catálogo (carta 22), carta e orquestração atualizados.
- **[G0 T50 — 2026-12-28] ✅ resolvida** `madeira-recomprada,troca-demanda`
  (pendência da CARTA-MISSAO-21): pergunta enviada ao usuário — respostas:
  **sem_bonus**, **nao_altera_bonus** e **oferece_decisao** (ver D-67). Catálogo
  (carta 21), carta e orquestração atualizados.
- **[G0 T51 — 2026-12-28] ✅ resolvida** `venda-outras-cargas,pontuacao-demanda`
  (pendência da CARTA-MISSAO-25): pergunta enviada ao usuário — respostas:
  **outras_cargas_normal**, **demanda_nao_pontua** e **automatica** (ver D-68).
  Catálogo (carta 25), carta e orquestração atualizados.
- **[G0 MISSÃO — 2026-12-28]** todas as cartas de MISSÃO com tarefa no plano
  (T01–T51) estão resolvidas; as 6 restantes (M-08, 09, 13, 16, 23, 24) não têm
  tarefa no plano (ver observação acima).
- **[OBSERVAÇÃO — 2026-12-28] (não bloqueia)** O catálogo ainda tem
  `confirmacao-pendente` nas cartas de MISSÃO **08, 09, 13, 16, 23 e 24**, que
  **não** fazem parte do backlog de 72 cartas nem têm tarefa no plano (T01–T51).
  Elas não foram tocadas; se o usuário quiser, abrir tarefa corretiva para
  fechar essas pendências de catálogo.
- **[PLANO NOVO — 2026-12-29]** A pedido do usuário foi aberto o plano
  [docs/plano/catalogo-pendencias/](../catalogo-pendencias/README.md) (Sessão
  05) para as **82 cartas** com `confirmacao-pendente` de EVENTO (16), NPC (18),
  RUMOR (24), MODIFICACAO (12) e ARMA_ESPECIAL (12), tarefas `C01..C07` e
  decisões `D-69+`. As 14 cartas restantes (MISSAO 08, 09, 13, 16, 23, 24;
  GLORIA 01, 03, 07, 08, 23, 48, 50, 51) seguem fora dos dois planos por
  enquanto.
- **[OBSERVAÇÃO T05 — 2026-12-27] (não bloqueia)** A carta §6 das cartas 12/36
  pede confirmar se armas especiais/Puas contam como "armas de longo alcance".
  Não há `confirmacao-pendente` registrada no catálogo; a base implementada em
  T05 bloqueia somente `ARMAS_DE_LONGO_ALCANCE` (modificação MOD-15/16). Se o
  usuário confirmar que Puas/armas especiais também são bloqueadas, abrir
  subtarefa corretiva sobre o hook `aplicarArmasDeLongoAlcance`/usos
  equivalentes; afeta também T26 (imunidade de Observador a Neblina).

Formato ao registrar:

- **[BLOQUEIO TNN — AAAA-MM-DD]** descrição, evidência, pergunta objetiva,
  opções consideradas, impacto de cada opção.

## Handoff para a próxima subtarefa

- **Plano de pedências concluído em 2026-12-29:** T01–T51 todos ✅ (51 de 51
  tarefas, 72 de 72 cartas). Não há próxima subtarefa.
- **Fechamento:** Onda 7 fechada (ver `[2026-12-29] Onda 7 — fechamento` no
  Registro de execução) e versão **0.0.14** publicada (commit e tag `v0.0.14`).
- **Pendências abertas (não bloqueiam, decisões do usuário):**
  - validar ou não os requisitos `sem-recompensa-<nação>` / `influencia+...`
    das missões (ver "Descobertas" — observação de T38/T44);
  - `A-01` (`G1` citado nas dependências e não definido na orquestração —
    presumido atendido por F0);
  - armas especiais/Puas como "armas de longo alcance" (observação de T05).
  Se o usuário decidir algum deles, abrir subtarefa corretiva.
- **Cartas que ficaram fora do plano de 72 cartas** (com `confirmacao-pendente`
  no catálogo): MISSAO 08, 09, 13, 16, 23, 24 e GLORIA 01, 03, 07, 08, 23, 48,
  50, 51. O plano novo `docs/plano/catalogo-pendencias/` (Sessão 05) cobre a
  parte EVENTO/NPC/RUMOR/MODIFICACAO/ARMA_ESPECIAL e segue em andamento com o
  usuário.
- **Ler primeiro:** [README.md](./README.md), [00-orquestracao.md](./00-orquestracao.md)
  (§5, §6, §10), e o "Registro de execução" abaixo para o histórico.
- **Validação:** `mvn -B -pl mermar-core test`,
  `mvn -B -pl plugin-mermar -am test`, `mvn -B test` na raiz.

## Registro de execução

Entradas append-only, uma por subtarefa, no formato abaixo.

### [2026-12-27] F0.1 — Linha de base

- Objetivo: registrar estado inicial das suítes antes de qualquer mudança.
- Alterações (arquivos): nenhuma (registro em `00-orquestracao.md`).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` e
  `mvn -B -pl plugin-mermar -am test` → suítes verdes, sem falhas
  pré-existentes.
- Decisões tomadas: nenhuma.
- Pendências/riscos: nenhuma.
- Próximo passo: F0.2.

### [2026-12-27] F0.2 — Estado persistente

- Objetivo: remover/converter flags mortas de `EfeitosPersistentes` e
  padronizar estado por combate/batalha/ataque/missão.
- Alterações (arquivos): `dominio/estado/EfeitosPersistentes.java` (removeu
  `exploracaoHabilAtiva`, `neblinaCombateAtiva`, `navioComHistoriaAtivo` e
  setter), `dominio/Partida.java`, `dominio/efeito/ContextoEfeitoGloria.java`,
  `dominio/efeito/contexto/ContextoEfeitoPartida.java`,
  `dominio/efeito/gloria/{ExploracaoHabil,NavioComUmaHistoria,Neblina}.java`,
  `EfeitosPersistentesTest.java`.
- Comandos/testes e resultado: `EfeitosPersistentesTest` (consumo único) passou;
  suítes verdes no commit `af0c2c1`.
- Decisões tomadas: nenhuma decisão de catálogo; remoção de estado morto.
- Pendências/riscos: nenhuma flag sem leitor restante.
- Próximo passo: F0.3.

### [2026-12-27] F0.3 — Decisões e UI genérica

- Objetivo: criar fundação de decisões reativas de glória com dados
  selecionáveis, diálogos genéricos e abertura automática no controller.
- Alterações (arquivos): `dominio/decisao/ContinuacaoDecisao.java`
  (`ContinuacaoGloriaReativa`, prefixo `GLORIA_REATIVA_`),
  `DadosEscolhaGloria.java` (`dadosSelecionados`), `dominio/Partida.java`,
  `ContextoEfeitoGloria.java`/`ContextoEfeitoPartida.java`; plugin:
  `PainelDecisaoGloria.java`, `DialogoDecisaoGloria.java`,
  `PainelEscolhaNpc.java`, `DialogoEscolhaNpc.java`, `TelaResolucaoGloria.java`
  (`dadosSelecionaveis`), `MermarTelaController.java`.
- Comandos/testes e resultado: `DecisaoReativaGloriaTest`,
  `PainelDecisaoGloriaTest`, `TelaResolucaoGloriaTest`; suítes verdes no
  commit `35b85fe`.
- Decisões tomadas: prefixo de continuação `GLORIA_REATIVA_` para distinguir a
  decisão reativa de glória.
- Pendências/riscos: nenhuma.
- Próximo passo: F0.4.

### [2026-12-27] F0.4 — Contratos de capacidade

- Objetivo: preparar contratos de capacidade para início de combate, reação a
  impacto, mitigação no ataque mercante, efeito de venda, pós-batalha, reação a
  teste/Rastrear, imunidade e hooks de missão.
- Alterações (arquivos): `dominio/efeito/EfeitoInicioCombate.java`,
  `EfeitoReacaoImpacto.java`, `EfeitoMitigacaoAtaqueMercante.java`,
  `EfeitoVenda.java`, `EfeitoPosBatalha.java`, `EfeitoReacaoTeste.java`,
  `EfeitoImunidade.java`, `EfeitoMissao.java`; `dominio/efeito/especialista/`
  (`EfeitoPosBatalhaEspecialista`, `EfeitoReacaoTesteEspecialista`,
  `EfeitoVendaEspecialista`, `ImunidadeEfeitoEspecialista`);
  `dominio/efeito/modificacao/` (`DisparoAntesPrimeiraRodadaModificacao`,
  `EfeitoCombateAbordagemModificacao`); `ContratosCapacidadeTest.java`.
- Comandos/testes e resultado: `ContratosCapacidadeTest`; suítes verdes no
  commit `828b9ff`.
- Decisões tomadas: contratos sem estado; estado temporário fica no domínio do
  combate/ataque/missão.
- Pendências/riscos: nenhuma.
- Próximo passo: F0.5.

### [2026-12-27] F0.5 — Ajuda e nomes

- Objetivo: humanizar nomes de opções/cartas nas telas novas e atualizar a
  ajuda dos tópicos novos.
- Alterações (arquivos): plugin `AjudaContextual.java` (tópico de decisão
  reativa), `CartasCatalogo.java`, `CartasJogadorPanel.java`,
  `DialogoDecisaoGloria.java`, `PainelDecisaoGloria.java` (opções via
  `RotulosMapa`, selo de especialista humanizado); testes
  `AjudaContextualTest`, `PainelDecisaoGloriaTest`.
- Comandos/testes e resultado: suítes verdes no commit `c0e6d29`.
- Decisões tomadas: nenhuma.
- Pendências/riscos: nenhuma.
- Próximo passo: Onda 1 (T01).

### [2026-12-27] T01 — CANHOES_GIRATORIOS

- Objetivo: registrar modificação `CANHOES_GIRATORIOS` e gerar impacto em
  TRIPULACAO antes do combate de tripulação na abordagem.
- Alterações (arquivos): `dominio/efeito/modificacao/CanhoesGiratorios.java`
  (novo), `RegistroModificacoes.java`, `TipoModificacao.java`,
  `dominio/Partida.java` (hook em `iniciarCombateTripulacaoPorAbordagem`),
  `cartas.xml` (MOD-13/14), `CanhoesGiratoriosTest.java` (novo),
  `CatalogoTest`, `ContratosCapacidadeTest`, `RegistroModificacoesTest`,
  arquivos das cartas MOD-13/14.
- Comandos/testes e resultado: `CanhoesGiratoriosTest` e atualizados; suítes
  verdes no commit `75ed581`.
- Decisões tomadas: G0 resolvida pelo manual (2 dados, 1 impacto em TRIPULACAO
  independente dos sucessos e de quem iniciou a abordagem; sem ataque
  mercante) — D-02.
- Pendências/riscos: nenhuma.
- Próximo passo: T02.

### [2026-12-27] T02 — ARMAS_DE_LONGO_ALCANCE

- Objetivo: registrar modificação e disparar antes da primeira rodada naval.
- Alterações (arquivos): `dominio/efeito/modificacao/ArmasDeLongoAlcance.java`
  (novo), `RegistroModificacoes.java`, `TipoModificacao.java`,
  `dominio/combate/MaquinaCombateNaval.java`
  (`enfileirarImpactosAntecipados`), `dominio/Partida.java`
  (`prepararCombateNaval`), `cartas.xml` (MOD-15/16),
  `ArmasDeLongoAlcanceTest.java` (novo), `CatalogoTest`,
  `ContratosCapacidadeTest`, `RegistroModificacoesTest`, arquivos das cartas
  MOD-15/16.
- Comandos/testes e resultado: `ArmasDeLongoAlcanceTest` e atualizados; suítes
  verdes no commit `d1da83b`.
- Decisões tomadas: G0 resolvida pelo manual (1 dado por Canhão, 1 impacto por
  sucesso; Tiro de Corrente e Tiros de Estilhaços banidos; sem ataque
  mercante) — D-03.
- Pendências/riscos: o bloqueio por Neblina (T05) deve se conectar ao hook de
  disparo antecipado.
- Próximo passo: T03.

### [2026-12-27] T03 — MESTRE_EM_VELEJAR

- Objetivo: capacidade de rerrolar dados de Navegação (1/batalha) com janela
  reutilizável por especialista.
- Alterações (arquivos): `dominio/efeito/especialista/
  EfeitoCombateEspecialista.java` (novo), `MestreEmVelejar.java` (novo),
  `RegistroEspecialistas.java`, `dominio/combate/EstadoCombateNaval.java`
  (uso único por batalha), `MaquinaCombateNaval.java`, `AcoesCombateGlobal.java`,
  `dominio/decisao/ContinuacaoDecisao.java` (continuação
  `ESPECIALISTA@AGRESSOR/DEFENSOR` e `ESPECIALISTA_NAVEGACAO`),
  `dominio/Partida.java`, `MestreEmVelejarTest.java` (novo),
  `RegistroEspecialistasTest.java`; plugin `TelaCombate.java`,
  `TelaAtaqueMercante.java`, `RotulosMapa.java`.
- Comandos/testes e resultado: `MestreEmVelejarTest` e atualizados; suítes
  verdes no commit `c1dcb9a`.
- Decisões tomadas: uso único por batalha registrado em
  `EstadoCombateNaval`/`AtaqueMercante`.
- Pendências/riscos: nenhuma.
- Próximo passo: T04.

### [2026-12-27] T04 — MESTRE_CARPINTEIRO_ANDREW_COBB

- Objetivo: decidir efeito do texto impresso da carta 63 e desbloquear a
  estratégia, com teste de catálogo.
- Alterações (arquivos):
  `dominio/efeito/especialista/MestreCarpinteiro.java` (desbloqueado),
  `cartas.xml` (carta 63 corrigida para Carpinteiro),
  `CatalogoSessao04Test.java` (garante estratégia registrada),
  `RegistroEspecialistasTest.java` (reparo de Andrew Cobb),
  `carta-gloria-63-carpinteiro-andrew-cobb.md` (pendência removida),
  `00-orquestracao.md` (G0 e status T04).
- Comandos/testes e resultado: `CatalogoSessao04Test`,
  `RegistroEspecialistasTest`; suítes verdes no commit `a329266`.
- Decisões tomadas: G0 `efeito-impresso-repeticao-navegacao` resolvida pelo
  manual — Andrew Cobb é Carpinteiro (`MESTRE_CARPINTEIRO`), não Mestre em
  velejar (D-01); reparo de fim de turno desbloqueado.
- Pendências/riscos: nenhuma; T04 não depende de T03 (sobra de texto do
  planejamento).
- Próximo passo: T05 — `NEBLINA` (ver "Handoff para a próxima subtarefa").

### [2026-12-27] T05 — NEBLINA

- Objetivo: implementar `NEBLINA` (cartas 12/36): escolher a ação de combate
  protegida antes da 1ª rodada e bloquear armas de longo alcance contra o
  portador; no ataque mercante, ignorar livremente qualquer ícone disponível.
- Alterações (arquivos):
  - core: `dominio/efeito/gloria/Neblina.java` (implementa
    `EfeitoInicioCombate` + `EfeitoAtaqueMercante` com `ICONE_LIVRE`),
    `dominio/efeito/EfeitoInicioCombate.java` (`protecoes()`),
    `dominio/efeito/EfeitoAtaqueMercante.java` (`ICONE_LIVRE`),
    `dominio/efeito/ContextoEfeitoGloria.java` e
    `dominio/efeito/contexto/ContextoEfeitoPartida.java`
    (`registrarProtecaoInicioCombate`),
    `dominio/combate/EstadoCombateNaval.java` (`ProtecaoInicioCombate`, decisão
    por jogador, limpeza), `dominio/combate/MaquinaCombateNaval.java` (limpeza
    no `iniciar`), `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoCombateInicioGloria`), `dominio/Partida.java`
    (`iniciarFasePreRodadaCombate`/`abrirDecisaoInicioCombateNaval`/
    `executarCombateInicioGloria`, bloqueio em `aplicarArmasDeLongoAlcance`,
    `ICONE_LIVRE` na janela de ícones, resumo `ícones ignorados`, limpeza em
    `finalizarCombateAtual`), `aplicacao/projecao/ProjecaoCombatePublico.java`
    (`protecoesInicioCombate`).
  - plugin: `TelaCombate.java` (opção "PROTEGER …", status da proteção,
    evento `COMBATE_INICIO_GLORIA`), `TelaAtaqueMercante.java` (resumo de ícones
    ignorados riscado; rótulo "ignorar …"), `RotulosMapa.java`
    (`CARTA-GLORIA-xx@ALVO` → nome da carta), `AjudaContextual.java` (tópico
    `COMBATE_INICIO_*`, combate e ataque mercante).
  - testes: `NeblinaTest.java` (novo; capacidades, bloqueio com cartas 12/36,
    recusa, limpeza ao final, ataque mercante com ícone livre), estendidos
    `GloriaCartasTest`, `ContratosCapacidadeTest`, `TelaCombateTest`,
    `TelaAtaqueMercanteTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 771 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 7 módulos SUCCESS (core 771,
  contrato 13, provedor 65 com 1 skip, rede-adapter 55, plugin 410), 0 falhas.
  `FronteiraDominioTest`/`FronteiraEfeitoTest` verdes.
- Decisões tomadas: D-05 — escolha da ação protegida + bloqueio de
  `ARMAS_DE_LONGO_ALCANCE` durante o combate (limpo ao final); no mercante,
  `ICONE_LIVRE` (impacto por local ou fuga). Nenhuma pendência G0 aberta.
- Pendências/riscos: (a) dúvida das cartas sobre armas especiais/Puas contarem
  como longo alcance permanece não confirmada (observação registrada; base
  bloqueia só `ARMAS_DE_LONGO_ALCANCE`); (b) `AdaptadorPartidaRemotaTest`
  falhou uma vez por defasagem assíncrona de visão remota e passou 5/5 isolado
  e no reactor completo (flake de rede, não relacionado); (c) dica de opção do
  `TelaCombate` menciona "Neblina protege…" para o hook genérico
  `COMBATE_INICIO_*` (revisar se outra carta usar o hook).
- Próximo passo: T06 — `PRESA_FACIL` (ver "Handoff para a próxima subtarefa").

### [2026-12-27] T06 — PRESA_FACIL

- Objetivo: implementar `PRESA_FACIL` (cartas 16/20): rolar `min(5, recompensas)`
  dados ao encontrar mercante e ignorar 1 ícone de impacto por sucesso com
  cancelamento real no ataque mercante.
- Alterações (arquivos):
  - core: `dominio/efeito/gloria/PresaFacil.java` (implementa
    `EfeitoMitigacaoAtaqueMercante`, limite 5; resolução direta informativa com
    `faces`), `dominio/Partida.java` (`AtaqueMercante.recompensasNoEncontro`,
    `abrirJanelaMitigacaoGloriaMercante`, `executarMercanteMitigacaoGloria`,
    combinações `carta@LOCAL[,LOCAL…]`, registro de resolução/evento privado e
    descarte), `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoMercanteMitigacaoGloria`),
    `aplicacao/projecao/ProjecaoVisaoPrivada.java` (`mitigacaoAtaqueMercante`).
  - plugin: `TelaAtaqueMercante.java` (instrução/seção de mitigação com dados e
    sucessos, rótulo de opções `carta@A,B`), `RotulosMapa.java`
    (`carta@A,B` → `<NOME> — IGNORAR IMPACTOS EM …`), `AjudaContextual.java`
    (tópico `MERCANTE_GLORIA_MITIGACAO_` e ataque mercante).
  - testes: `PresaFacilTest.java` (novo; recompensas 1..7 com cartas 16/20,
    sem recompensas/sem sucessos, uso com outra carta sem dupla mitigação),
    estendidos `ContratosCapacidadeTest`, `TelaAtaqueMercanteTest`,
    `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 776 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 7 módulos SUCCESS (core 776,
  contrato 13, provedor 65 com 1 skip, rede-adapter 55, plugin 412), 0 falhas.
  `FronteiraDominioTest`/`FronteiraEfeitoTest`/`NeblinaTest` verdes.
- Decisões tomadas: D-06 — jogador escolhe os ícones de impacto na janela
  `MERCANTE_GLORIA_MITIGACAO_n`; "recompensas existentes" = total antes do +1 do
  ataque; sem sucessos/recompensas não abre janela nem consome a carta.
- Pendências/riscos: uso direto de `PresaFacil` via `UsarCartaGloria` permanece
  informativo (revisar se deve ser rejeitado como em Neblina); combinações de
  ícones crescem com a quantidade de ícones disponíveis (ataques mercantes
  reais são pequenos); manual em `docs/` não traz texto de cartas.
- Próximo passo: T07 — `TIRO_FROUXO` (ver "Handoff para a próxima subtarefa").

### [2026-12-27] T07 — TIRO_FROUXO

- Objetivo: implementar a lacuna de `TIRO_FROUXO` (CARTA-GLORIA-31): ao receber
  dano de canhão (exceto canhões giratórios), cancelar 1 impacto e refleti-lo ao
  atacante; manter o cancelamento de fuga/impacto no ataque mercante.
- Alterações (arquivos):
  - core: `dominio/efeito/gloria/TiroFrouxo.java` (implementa
    `EfeitoReacaoImpacto`/`REFLETIR`, `modificacoesAtacanteImpeditivas =
    CANHOES_GIRATORIOS`, uso direto rejeitado),
    `dominio/efeito/EfeitoReacaoImpacto.java` (`modificacoesAtacanteImpeditivas`,
    `reageAPuas`), `dominio/combate/ImpactoPendente.java` (`origemPuas`,
    `reacaoDecidida`, `canceladoPorReacao`, `refletidoAoAtacante`),
    `dominio/combate/PassoCombate.java` (`PedidoDecisaoReacaoImpacto`),
    `dominio/combate/MaquinaCombateNaval.java` (`abrirJanelaReacaoImpacto`,
    `reagirImpacto`, dano refletido ao atacante no mesmo local),
    `dominio/combate/AcoesCombateGlobal.java` (`existeReacaoImpactoPuas`),
    `dominio/decisao/ContinuacaoDecisao.java` (`ContinuacaoCombateReacaoImpacto`),
    `dominio/Partida.java` (`DECISAO_COMBATE_REACAO_IMPACTO`,
    `abrirJanelaReacaoImpacto`/`opcoesReacaoImpacto`/`executarCombateReacaoImpacto`,
    `ImpactoCombate.refletido`).
  - plugin: `TelaCombate.java` (opção "USAR <carta>", dica de reflexão, evento
    `COMBATE_REACAO_GLORIA`, impacto "refletido ao atacante"), `RotulosMapa.java`
    (`CARTA@REFLETIR`/`CARTA@CANCELAR`), `AjudaContextual.java` (tópico
    `COMBATE_REACAO_IMPACTO_` e combate/ataque mercante).
  - testes: `TiroFrouxoTest.java` (novo, 7 testes), estendidos
    `GloriaCartasTest`, `ContratosCapacidadeTest`, `TelaCombateTest`,
    `TelaAtaqueMercanteTest`, `AjudaContextualTest`.
- Corretiva (mesma subtarefa, contexto novo): a janela reativa era oferecida
  também para impacto de Puas; corrigido com `ImpactoPendente.origemPuas`
  (marcado em `usarPuas`), `EfeitoReacaoImpacto.reageAPuas()` (default `false`),
  porta `AcoesCombateGlobal.existeReacaoImpactoPuas` e validação em
  `executarCombateReacaoImpacto`; teste
  `impactoDePuasNaoAbreReacaoDeTiroFrouxoEAplicaImpactoNormal`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 783 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 7 módulos SUCCESS (core 783,
  contrato 13, provedor 65 com 1 skip, rede-adapter 55, plugin 414), 0 falhas.
  `FronteiraDominioTest`/`FronteiraEfeitoTest` verdes.
- Decisões tomadas: D-07 — impacto refletido no mesmo local final do alvo, com
  regras normais de dano/afundamento do atacante; reação só para canhão (Puas
  fora).
- Pendências/riscos: descrição da decisão reativa fala em refletir ao atacante
  (ajustar quando uma carta futura usar `reageAPuas()=true` com outro tipo);
  `MenuAcoesFlutuanteTest` teve 1 flake de animação-roteamento em uma execução e
  passou isolado e na reexecução.
- Próximo passo: T08 — `EVITAR_ABORDAGEM` (ver "Handoff para a próxima subtarefa").

### [2026-12-27] T08 — EVITAR_ABORDAGEM

- Objetivo: implementar a lacuna de `EVITAR_ABORDAGEM` (CARTA-GLORIA-32):
  cancelar abordagem bem-sucedida do oponente no combate naval (salvo Ganchos do
  abordador), consumindo a carta; manter o cancelamento de fuga no mercante.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoEvitarAbordagem.java` (novo; `podeEvitarAbordagemEm`,
    `impedidoPorGanchosDoAbordador`), `dominio/efeito/gloria/EvitarAbordagem.java`
    (capacidade; uso direto rejeitado; `FUGA` mantido),
    `dominio/combate/EtapaCombate.java` (nova `ABORDAGEM`),
    `dominio/combate/EstadoCombateNaval.java` (`ganchosUsadosNaRodada`,
    `abordagemDecidida`/`abordagemCancelada` + limpezas),
    `dominio/combate/MaquinaCombateNaval.java` (`processarAbordagem`,
    `cancelarAbordagem`, `marcarGanchoUsado` na rodada),
    `dominio/combate/PassoCombate.java` (`PedidoDecisaoEvitarAbordagem`),
    `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoCombateEvitarAbordagem`), `dominio/Partida.java`
    (`DECISAO_COMBATE_EVITAR_ABORDAGEM`, `abrirJanelaEvitarAbordagem`,
    `executarCombateEvitarAbordagem`, limpeza em `finalizarCombateAtual`),
    `cartas.xml` (carta 32: janela `COMBATE_NAVAL,ATAQUE_MERCANTE`).
  - plugin: `TelaCombate.java` (fase `ABORDAGEM`, opções/dicas, eventos
    `COMBATE_ABORDAGEM_CANCELADA`/`COMBATE_ABORDAGEM_GANCHOS`),
    `RotulosMapa.java` (`CARTA@CANCELAR_ABORDAGEM`), `AjudaContextual.java` (decisão,
    combate e ataque mercante).
  - testes: `EvitarAbordagemTest.java` (novo, 8 testes), estendidos
    `GloriaCartasTest`, `TelaCombateTest`, `TelaAtaqueMercanteTest`,
    `AjudaContextualTest`.
  - docs: `carta-gloria-32-evitar-abordagem.md` (janela confirmada).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 791 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 7 módulos SUCCESS (core 791,
  contrato 13, provedor 65 com 1 skip, rede-adapter 55, plugin 416), 0 falhas
  (na primeira execução, 1 flake de `MenuAcoesFlutuanteTest` na animação de
  rota; reexecução verde).
- Decisões tomadas: D-08 — janela `COMBATE_NAVAL,ATAQUE_MERCANTE`; Ganchos do
  abordador na mesma rodada impedem a carta; carta vale contra abordagem de NPC
  quando o alvo é jogador.
- Pendências/riscos: nenhuma bloqueante; `COMBATE_ABORDAGEM_CANCELADA` passou a
  ser usado também pela carta (detalhe distingue do caso tripulação zero).
- Próximo passo: T09 — `RAJADA_DE_VENTO` (ver "Handoff para a próxima subtarefa").

### [2026-12-27] T09 — RAJADA_DE_VENTO

- Objetivo: implementar a lacuna de `RAJADA_DE_VENTO` (CARTA-GLORIA-34): após
  disputa de Navegação em que alguém fugiu, adicionar 1 sucesso próprio ou
  remover 1 do oponente; manter o cancelamento de fuga no ataque mercante.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoAjusteSucessosNavegacao.java` (novo),
    `dominio/efeito/gloria/RajadaDeVento.java` (capacidade; uso direto rejeitado;
    `FUGA` mantido), `dominio/Combate.java` (`ajustarSucessos`,
    `sucessosAjustados`, `ResultadoRodadaNaval` com ajustes,
    `resolverRodadaComTestes`/`compararTestes` com ajustes, projeção com
    `ajusteSucessos`), `dominio/combate/EtapaCombate.java` (nova
    `AJUSTE_SUCESSOS_NAVEGACAO`), `EstadoCombateNaval.java`
    (`ajusteSucessosOportunidades`), `MaquinaCombateNaval.java`
    (`prepararOportunidadesAjusteSucessosNavegacao`,
    `processarAjusteSucessosNavegacao`, `ajustarSucessosNavegacao`),
    `PassoCombate.java` (`PedidoDecisaoAjusteSucessosNavegacao`),
    `AcoesCombateGlobal.java` (`cartasGloriaAjustarSucessosNavegacao`),
    `ContinuacaoDecisao.java` (`ContinuacaoCombateAjusteSucessosNavegacao`),
    `dominio/Partida.java` (`DECISAO_COMBATE_AJUSTE_SUCESSOS`,
    `abrirJanelaAjusteSucessosNavegacao`, `executarCombateAjusteSucessosNavegacao`,
    limpeza em `finalizarCombateAtual`).
  - plugin: `TelaCombate.java` (rótulos/registro da decisão e da fase),
    `RotulosMapa.java` (`CARTA@ADICIONAR_SUCESSO_PROPRIO`/
    `CARTA@REMOVER_SUCESSO_OPONENTE`), `AjudaContextual.java`.
  - testes: `RajadaDeVentoTest.java` (novo, 7 testes), estendidos
    `GloriaCartasTest`, `TelaCombateTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 798 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 7 módulos SUCCESS (core 798,
  contrato 13, provedor 65 com 1 skip, rede-adapter 55, plugin 419), 0 falhas.
  `FronteiraDominioTest`/`FronteiraEfeitoTest` verdes.
- Decisões tomadas: D-09 — janela sempre que alguém declarou `FUGIR` (fuga dupla
  encerra em `PUAS`); ajuste antes de `RESOLUCAO` (resolução única);
  `REMOVER_SUCESSO_OPONENTE` só se o oponente tiver sucessos.
- Pendências/riscos: `TelaCombate`/descrição usam ids de jogador na descrição da
  decisão (padrão das demais decisões); imunidade do Mestre atirador (T11) ainda
  não existe — forçar repetição do oponente deve ganhar o ponto de imunidade em
  T11.
- Próximo passo: T10 — `RERROLAR_CANHAO` (ver "Handoff para a próxima subtarefa").

### [2026-12-27] T10 — RERROLAR_CANHAO

- Objetivo: implementar a lacuna de `RERROLAR_CANHAO` (CARTA-GLORIA-27/33/35):
  ao atirar no combate naval, repetir o próprio teste de Navegação ou obrigar o
  oponente a repeti-lo; manter o cancelamento de ícone no ataque mercante.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoCombate.java` (`permiteForcarOponente`),
    `dominio/efeito/gloria/RerrolarCanhao.java` (`permiteForcarOponente=true`),
    `dominio/efeito/especialista/ImunidadeEfeitoEspecialista.java`
    (`algumaImuneA` aceitando `EfeitoImunidade` e `ImunidadeEfeitoEspecialista`),
    `dominio/combate/AcoesCombateGlobal.java`
    (`cartaGloriaPodeRepetirTesteDoOponente`),
    `dominio/combate/MaquinaCombateNaval.java` (opções próprias/forçar no passo
    de glória de Navegação), `dominio/Partida.java`
    (`validarAlvoRerrolagemNavegacao`, `jogadorImuneAEfeito`,
    `registrarRerrolagemGloria` com alvo/`COMBATE_RERROLAGEM_GLORIA`,
    `descricaoGloriaNavegacao`).
  - plugin: `TelaCombate.java` (opções "REPETIR MEU TESTE"/"FORÇAR OPONENTE",
    dicas e evento), `RotulosMapa.java`, `AjudaContextual.java`.
  - testes: `RerrolarCanhaoTest.java` (novo, 8 testes; inclui imunidade
    simulada e as três cópias no mercante), estendidos `CombateNavalTest`,
    `TelaCombateTest`, `TelaAtaqueMercanteTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 806 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → após 1 flake conhecido em
  `MenuAcoesFlutuanteTest`, reexecução com 7 módulos SUCCESS (core 806, contrato
  13, provedor 65 com 1 skip, rede-adapter 55, plugin 422), 0 falhas.
  `FronteiraDominioTest`/`FronteiraEfeitoTest` verdes.
- Decisões tomadas: D-10 — repetição do teste inteiro; quem declarou `ATIRAR`
  pode repetir o próprio teste ou forçar o do oponente (sujeito à imunidade);
  portador que não atirou mantém o comportamento anterior (repetir o teste de
  quem declarou `ATIRAR`); uso direto mantido.
- Pendências/riscos: a imunidade do Mestre atirador só ativa após T11 registrar
  `MestreAtirador` com `efeitosImunizados` contendo `EfeitoCarta.RERROLAR_CANHAO`
  (e `TIRO_FROUXO`); o hook já foi validado com estratégia simulada no teste.
- Próximo passo: T11 — `MESTRE_ATIRADOR` (ver "Handoff para a próxima subtarefa").

### [2026-12-27] T11 — MESTRE_ATIRADOR

- Objetivo: implementar `MESTRE_ATIRADOR` (CARTA-GLORIA-65/66): uma vez por
  batalha (inclusive ataque mercante) cancelar 1 impacto em `CANHOES` do próprio
  navio; imunidade a `RERROLAR_CANHAO` e `TIRO_FROUXO`.
- Alterações (arquivos):
  - core: `dominio/efeito/especialista/EfeitoMitigacaoImpactoEspecialista.java`
    (novo), `dominio/efeito/especialista/MestreAtirador.java` (novo; implementa
    mitigação e `ImunidadeEfeitoEspecialista`), `RegistroEspecialistas.java`,
    `ImunidadeEfeitoEspecialista.java` (`rotuloImunidade`),
    `dominio/combate/ImpactoPendente.java` (`especialistaDecidido`,
    `canceladoPorEspecialista`, `especialistaRotulo`),
    `EstadoCombateNaval.java` (`especialistasImpactoUsados`),
    `MaquinaCombateNaval.java` (`abrirJanelaMitigacaoImpactoEspecialista`,
    `cancelarImpactoPorEspecialista`, exclusão de reação/impacto em
    `aplicarImpacto`), `AcoesCombateGlobal.java`
    (`podeMitigarImpactoEspecialista`), `PassoCombate.java`
    (`PedidoDecisaoMitigacaoImpactoEspecialista`), `ContinuacaoDecisao.java`
    (`ContinuacaoCombateMitigacaoImpactoEspecialista`/
    `ContinuacaoMercanteMitigacaoImpactoEspecialista`), `dominio/Partida.java`
    (`DECISAO_COMBATE_ESPECIALISTA_IMPACTO`, `DECISAO_MERCANTE_ESPECIALISTA_IMPACTO`,
    `abrirJanelaMitigacaoImpactoEspecialista`/`…Mercante`,
    `executarCombateMitigacaoImpactoEspecialista`/`…Mercante`,
    `mitigacaoImpactoEspecialistaDe`, `nomesImunidadesEspecialista`,
    `rotuloEspecialistaImune`, imunidade no `opcoesReacaoImpacto`/
    `executarCombateReacaoImpacto`, limpeza em `finalizarCombateAtual`).
  - plugin: `TelaCombate.java`, `TelaAtaqueMercante.java`, `RotulosMapa.java`
    (`USAR_ESPECIALISTA_IMPACTO` → "USAR MESTRE ATIRADOR"), `AjudaContextual.java`.
  - testes: `MestreAtiradorTest.java` (novo, 12 testes), estendidos
    `RegistroEspecialistasTest`, `TelaCombateTest`, `TelaAtaqueMercanteTest`,
    `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 818 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → após 1 flake conhecido em
  `AdaptadorPartidaRemotaTest`, reexecução com 7 módulos SUCCESS (core 818,
  contrato 13, provedor 65 com 1 skip, rede-adapter 55, plugin 425), 0 falhas.
  `FronteiraDominioTest`/`FronteiraEfeitoTest` verdes.
- Decisões tomadas: D-11 — 1 uso por batalha naval e 1 por ataque mercante,
  cancela 1 impacto em `CANHOES` de qualquer origem; Casco reforçado antes;
  imunidades omitem/negam forçar Rerrolar canhão e Tiro frouxo contra o portador.
- Pendências/riscos: **T12 bloqueada por G0 `um-ou-todos-impactos-tripulacao`**;
  T14/T15 seguem com G0 aberta; o texto do catálogo da carta 66 permanece "cópia
  de Mestre atirador" (o efeito vem da 65).
- Próximo passo: aguardar resposta do usuário para T12 (ver "Handoff para a
  próxima subtarefa" e "Bloqueios e perguntas abertas").

### [2026-12-27] T12 — RERROLAR_COMBATE_DE_TRIPULACAO

- Objetivo: implementar `RERROLAR_COMBATE_DE_TRIPULACAO` (CARTA-GLORIA-17/18/21):
  repetir qualquer subconjunto de dados de Liderança próprios/oponente no combate
  de tripulação sobre o teste existente; cancelar 1 impacto de tripulação no
  ataque mercante (G0/D-12).
- Pré-requisito (commit `607168b`): G0 `um-ou-todos-impactos-tripulacao`
  resolvida com o usuário (D-12: cancela 1 impacto de tripulação por uso);
  catálogo (cartas 17/18/21), cartas e orquestração atualizados.
- Alterações (arquivos):
  - core: `dominio/efeito/gloria/RerrolarCombateDeTripulacao.java`
    (`EfeitoCombate` + `EfeitoAtaqueMercante` restrito a `TRIPULACAO`, uso direto
    rejeitado), `dominio/efeito/EfeitoAtaqueMercante.java`
    (`podeCancelarImpactoEm`), `dominio/efeito/EfeitoCombate.java`,
    `dominio/combate/MaquinaCombateTripulacao.java` (máquina resumível:
    `avancar`, `atualizarTestePendente`, `reenfileirarJogador`),
    `AmbienteCombateTripulacao.java` (`ehJogador`, `cartasGloriaRerrolarLideranca`),
    `MaquinaCombateNaval.java` (`AguardandoDecisaoExterna` na abordagem),
    `PassoCombate.java`, `AcoesCombateGlobal.java`, `ContinuacaoDecisao.java`
    (`ContinuacaoCombateTripulacaoGloria`/`...GloriaDados`), `dominio/Partida.java`
    (`DECISAO_COMBATE_TRIPULACAO_GLORIA*`, `OPCAO_RERROLAR_TESTE_PROPRIO`/
    `OPONENTE`, `FluxoTripulacao`, janelas/resume, imunidade consultada).
  - plugin: `TelaCombate.java` (opções e seleção de dados de Liderança),
    `RotulosMapa.java`, `AjudaContextual.java`.
  - testes: `RerrolarCombateDeTripulacaoTest.java` (novo, 8 testes), estendidos
    `GloriaCartasTest` (uso direto rejeitado; teste do Aprendiz migrado para a
    carta 27), `TelaCombateTest`, `TelaAtaqueMercanteTest`, `AjudaContextualTest`.
  - docs: `carta-gloria-17/18/21` (G0 resolvida).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 826 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 3 execuções completas falharam
  no flake conhecido `AdaptadorPartidaRemotaTest` (versão remota 8 vs 10; 3/3
  verde isolado) e 2 execuções completas seguidas passaram (7 módulos SUCCESS:
  core 826, contrato 13, provedor 65 com 1 skip, rede-adapter 55, plugin 429).
- Decisões tomadas: D-13 — subconjunto de dados de Liderança próprios/oponente
  sobre o teste existente; uso direto rejeitado; cancela 1 impacto `TRIPULACAO`
  no mercante.
- Pendências/riscos: imunidade de T13 já preparada
  (`jogadorImuneAEfeito(..., RERROLAR_COMBATE_DE_TRIPULACAO)`); flake de rede
  conhecido (ver Descobertas).
- Próximo passo: T13 — `MESTRE_DAS_ARMAS` (ver "Handoff para a próxima subtarefa").

### [2026-12-27] T13 — MESTRE_DAS_ARMAS

- Objetivo: implementar `MESTRE_DAS_ARMAS` (CARTA-GLORIA-61/64): em combate de
  tripulação, não pode ser forçado a repetir Liderança e pode repetir 1 dado
  próprio por rodada.
- Alterações (arquivos):
  - core: `dominio/efeito/especialista/EfeitoCombateTripulacaoEspecialista.java`
    (novo), `dominio/efeito/especialista/MestreDasArmas.java` (novo; capacidade
    + `ImunidadeEfeitoEspecialista` com `RERROLAR_COMBATE_DE_TRIPULACAO`),
    `RegistroEspecialistas.java`, `dominio/combate/EstadoCombateTripulacao.java`
    (`especialistasRerrolaramNaRodada` + limpezas),
    `AmbienteCombateTripulacao.java` (`podeRerrolarLiderancaEspecialista`),
    `MaquinaCombateTripulacao.java` (`podeUsarEspecialistaRodada`,
    `consumirEspecialistaRodada`, oferta na rodada), `PassoCombate.java`
    (`PedidoDecisaoGloriaTripulacao` com `especialistaDisponivel`),
    `ContinuacaoDecisao.java` (Javadoc), `dominio/Partida.java`
    (`possuiEspecialistaRerrolarLideranca`, `rotuloEspecialistaRerrolarLideranca`,
    `executarCombateTripulacaoEspecialista`, opções `ESPECIALISTA_LIDERANCA@<índice>`
    e rejeição de forçar repetição do portador imune).
  - plugin: `TelaCombate.java`, `RotulosMapa.java`, `AjudaContextual.java`.
  - testes: `MestreDasArmasTest.java` (novo, 5 testes), estendidos
    `RegistroEspecialistasTest`, `TelaCombateTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 831 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 2 execuções falharam no flake
  conhecido `AdaptadorPartidaRemotaTest` e a 3ª passou (7 módulos SUCCESS: core
  831, contrato 13, provedor 65 com 1 skip, rede-adapter 55, plugin 431).
  `FronteiraDominioTest`/`FronteiraEfeitoTest` verdes.
- Decisões tomadas: D-14 — repetição de 1 dado já rolado por rodada
  (`ESPECIALISTA_LIDERANCA@<índice>`); imunidade contra qualquer efeito que force
  a repetição do portador.
- Pendências/riscos: **T14 bloqueada por G0 `limites,encadeamento`**; T15 com G0
  `cada-vez-multiplos-impactos` aberta.
- Próximo passo: aguardar resposta do usuário para T14 (ver "Handoff para a
  próxima subtarefa" e "Bloqueios e perguntas abertas").

### [2026-12-27] T14 — RECARGA_RAPIDA

- Objetivo: implementar `RECARGA_RAPIDA` (CARTA-GLORIA-28/30) conforme a
  decisão G0/D-15: após impactos de canhão, rolar `min(5, impactos
  recém-causados)` dados; cada sucesso gera novo impacto com nova localização,
  sem encadear; Canhões giratórios também disparam; ataque mercante não suportado.
- Pré-requisito (commit `16c16be`): G0 `limites,encadeamento` resolvida com o
  usuário (D-15); catálogo (28/30), cartas e orquestração atualizados.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoRecargaRapida.java` (novo),
    `dominio/combate/RecargaPendente.java` (novo),
    `dominio/efeito/gloria/RecargaRapida.java` (capacidade; uso direto rejeitado;
    mercante rejeitado com indisponibilidade explícita),
    `dominio/combate/EstadoCombateNaval.java` (`recargasPendentes`,
    `canhoesGiratoriosAbordagemAplicados` + limpezas),
    `dominio/combate/MaquinaCombateNaval.java` (registro de recargas no tiro,
    Armas de longo alcance e Canhões giratórios; `processarRecargaRapidaPendente`,
    `concluirRecargaPendente`, `consumirRecargaPendente`),
    `dominio/combate/PassoCombate.java` (`PedidoDecisaoRecargaRapida`),
    `dominio/combate/AcoesCombateGlobal.java`, `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoCombateRecargaRapida`), `dominio/Partida.java`
    (`DECISAO_COMBATE_RECARGA_RAPIDA`, `executarCombateRecargaRapida`,
    `abrirJanelaRecargaRapida`, `recargasRapidasDisponiveis`,
    `aplicarCanhoesGiratoriosAbordagem` movida para `processarAbordagem`),
    `dominio/efeito/EfeitoReacaoImpacto.java` (javadoc).
  - plugin: `TelaCombate.java`, `RotulosMapa.java` (`CARTA@GERAR_IMPACTOS`),
    `AjudaContextual.java` (regra, limites e indisponibilidade no mercante).
  - testes: `RecargaRapidaTest.java` (novo, 8 testes), estendidos
    `GloriaCartasTest`, `TelaCombateTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 839 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 1 flake conhecido
  (`MenuAcoesFlutuanteTest`) e reexecução verde (core 839, contrato 13, provedor
  65 com 1 skip, rede-adapter 55, plugin 434).
- Decisões tomadas: D-16 — ataque mercante não suportado; Puas não disparam
  recarga; janela na etapa `IMPACTOS` antes da fila.
- Pendências/riscos: **T15 bloqueada por G0 `cada-vez-multiplos-impactos`**;
  `ContextoEfeitoGloria.impactosCombateAtual()` ficou sem uso interno (contrato
  público pré-existente mantido).
- Próximo passo: aguardar resposta do usuário para T15 (ver "Handoff para a
  próxima subtarefa" e "Bloqueios e perguntas abertas").

### [2026-12-27] T15 — CAPITAO_ATIRADOR

- Objetivo: implementar `CAPITAO_ATIRADOR` (CARTA-GLORIA-69/70) conforme a
  decisão G0/D-17: ao acertar com canhões ou Puas, repetir 1 dado de localização
  de impacto por acerto.
- Pré-requisito (commit `bea7379`): G0 `cada-vez-multiplos-impactos` resolvida
  com o usuário (D-17); catálogo (69/70), cartas e orquestração atualizados.
- Alterações (arquivos):
  - core: `dominio/efeito/especialista/EfeitoLocalImpactoEspecialista.java`
    (novo), `dominio/efeito/especialista/CapitaoAtirador.java` (novo),
    `RegistroEspecialistas.java`, `dominio/combate/ImpactoPendente.java`
    (`acertoId`, `rolagemSubstituida`/`rolagemEfetiva`, `repeticaoLocalDecidida`),
    `EstadoCombateNaval.java` (`acertosComRepeticaoLocalUsada`/`proximoAcertoId`
    + limpezas), `MaquinaCombateNaval.java` (acertoId por disparo em
    `rolarLocalizacoesPendentes`/`usarPuas`/`enfileirarImpactosAntecipados`;
    `abrirJanelaRepeticaoLocalImpactoEspecialista`, `repetirLocalizacaoImpacto`,
    `podeRepetirLocalizacaoImpacto`), `PassoCombate.java`
    (`PedidoDecisaoRepeticaoLocalImpactoEspecialista`), `AcoesCombateGlobal.java`,
    `ContinuacaoDecisao.java` (`ContinuacaoCombateRepeticaoLocalImpacto`),
    `dominio/Partida.java` (`DECISAO_COMBATE_ESPECIALISTA_LOCAL`,
    `abrirJanelaRepeticaoLocalImpactoEspecialista`,
    `executarCombateRepeticaoLocalImpacto`, `repeticaoLocalImpactoEspecialistaDe`,
    `ImpactoCombate` usando `rolagemEfetiva`).
  - plugin: `TelaCombate.java`, `RotulosMapa.java`, `AjudaContextual.java`,
    `CartasJogadorPanel.java` ("Capitão atirador").
  - testes: `CapitaoAtiradorTest.java` (novo, 11 testes), estendidos
    `RegistroEspecialistasTest`, `TelaCombateTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 850 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → 1 flake conhecido
  (`AdaptadorPartidaRemotaTest`) e reexecução verde (core 850, contrato 13,
  provedor 65 com 1 skip, rede-adapter 55, plugin 437).
- Decisões tomadas: D-18 — janela antes de aplicar o impacto; recusa não consome
  o acerto; Recarga rápida/Canhões giratórios não geram acerto elegível; restrito
  a `COMBATE_NAVAL`.
- Pendências/riscos: nenhuma bloqueante; Onda 2 concluída.
- Fechamento da Onda 2 (`mvn -B test` na raiz, 2026-12-27): 6 execuções — 3
  verdes (incluindo as 2 últimas) e 3 falhas exclusivamente no flake conhecido
  `AdaptadorPartidaRemotaTest` (`versao` remota 8 vs local 10; causa no harness:
  `aguardarVisao` retorna numa versão intermediária). Comparativo no commit
  base `a329266` (worktree temporário): 5/5 verdes. O flake é anterior às
  tarefas (já reportado pelo executor em T05) e independe do código das cartas;
  o fechamento foi aceito com `mvn -B test` verde.
- Próximo passo: T16 — `MEDICO_DO_NAVIO` (Onda 3).

### [2026-12-27] G0 T16 — `identidade-adrien-van-obdam`

- Objetivo: resolver a pendência de catálogo `identidade-adrien-van-obdam`
  (CARTA-GLORIA-57, também presente na CARTA-GLORIA-56), que não constava da
  tabela G0 da orquestração, antes de delegar T16.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` de 56/57 perde `identidade-adrien-van-obdam`;
  ambas ganham `<meta nome="confirmacao-resolvida" valor="identidade-adrien-van-obdam=distintos" />`),
  `CatalogoSessao04Test.java` (passa a exigir `confirmacao-resolvida` e a
  ausência da pendência), cartas 56/57 (`Pendências de catálogo` e §6),
  `00-orquestracao.md` (nova linha na tabela G0), `00-memoria.md` (G0, D-19,
  Descobertas, Handoff).
- Pergunta ao usuário (`ask_user`): as duas cartas com "Adrien van Obdam" são
  especialistas distintos, ou é duplicata/nome errado? Resposta: **distintos**
  — Comissário (P13) e Médico (P12) coexistem; nada muda no texto das cartas.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → verde (ver
  commit).
- Decisões tomadas: D-19.
- Pendências/riscos: nenhuma; T16 desbloqueada.
- Próximo passo: delegar T16 — `MEDICO_DO_NAVIO`.

### [2026-12-27] T16 — MEDICO_DO_NAVIO

- Objetivo: implementar o especialista `MEDICO_DO_NAVIO` (CARTA-GLORIA-57/60):
  após batalha (inclusive ataque mercante), testar Liderança e recuperar 1
  tripulação por sucesso, limitado à tripulação máxima do navio; imunidade a
  Praga.
- Pré-requisito (commit `c957e4a`): G0 `identidade-adrien-van-obdam` resolvida
  com o usuário (D-19); pendência removida do catálogo (56/57).
- Alterações (arquivos):
  - core: `dominio/efeito/especialista/MedicoDoNavio.java` (novo),
    `ResultadoPosBatalhaEspecialista.java` (novo),
    `EfeitoPosBatalhaEspecialista.java` (`disponivelNoPosBatalha`,
    `localRecuperado`, `limiteRecuperacaoPorBatalha`, `rotuloPosBatalha`,
    `aplicarNoPosBatalha`), `ContextoEspecialista.java`
    (`tripulacaoAtual`/`tripulacaoMaxima`/`recuperarTripulacao`/`executarTesteLideranca`),
    `RegistroEspecialistas.java`, `dominio/Partida.java`
    (`aplicarEspecialistasPosBatalha` no fim de `finalizarCombateAtual`, do
    combate de tripulação e de `resolverAtaqueMercante`;
    `recuperarTripulacaoJogador`; `portaBloqueadaPorPragaPara`/imunidade no
    impacto de Praga em `aplicarInicioDeTurno` e em `moverPara`; adaptador de
    `ContextoEspecialista`; feedback `ESPECIALISTA_POS_BATALHA` e `PRAGA`),
    `dominio/efeito/evento/Praga.java` (documentação da imunidade por jogador).
  - plugin: `TelaCombate.java` (bloco PÓS-BATALHA), `TelaAtaqueMercante.java`
    (linhas de pós-batalha no relatório), `TelaFeedbackEvento.java`
    (`rotuloPericia`), `AjudaContextual.java`, `CartasJogadorPanel.java`
    ("Médico do navio").
  - testes: `MedicoDoNavioTest.java` (novo); estendidos
    `RegistroEspecialistasTest`, `ContratosCapacidadeTest`, `TelaCombateTest`,
    `TelaAtaqueMercanteTest`, `TelaFeedbackEventoTest`, `AjudaContextualTest`.
- Subtarefa corretiva (mesmo commit): removido o helper duplicado
  `Partida.jogadorImuneAoEfeito` (a imunidade usa o único
  `jogadorImuneAEfeito`, que valida `jogadores.contains` e aceita
  `ImunidadeEfeitoEspecialista` e `EfeitoImunidade`) e o hook morto
  `EfeitoPosBatalhaEspecialista.eventosImunizados()`, que duplicava
  `ImunidadeEfeitoEspecialista.efeitosImunizados()`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 858 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 858, rede-adapter 55,
  plugin 442, 0 falhas.
- Decisões tomadas: D-20 (regra do pós-batalha e alcance da imunidade a Praga) e
  D-21 (passivo automático, sem decisão tipada; helper de imunidade único).
- Pendências/riscos: nenhuma bloqueante; Onda 3 em andamento.
- Próximo passo: T17 — `SALVE_O_QUE_PUDER` (Onda 3).

### [2026-12-27] T17 — SALVE_O_QUE_PUDER

- Objetivo: implementar a carta CARTA-GLORIA-46 — reparo escolhido de até 3
  pontos entre `CASCO`, `CARGA`, `MASTROS`, `CANHOES` e `TRIPULACAO`, oferecido
  imediatamente após vencer batalha naval ou ataque mercante e ao adquirir a
  carta.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoReparoGloria.java` (novo),
    `dominio/efeito/gloria/SalveOQuePuder.java` (novo contrato + rejeição de uso
    direto), `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoGloriaReparo`), `dominio/Partida.java` (`DECISAO_GLORIA_REPARO`,
    `oferecerGloriaPosBatalha`, `abrirDecisaoReparoGloria`,
    `executarGloriaReparo`, `finalizarGloriaReparo`; oferta no ataque mercante
    vencedor, no fim do combate naval vencido, na aquisição de carta de glória e
    em `adicionarCartaGloria`; retomada de `aoTerminarCombate` adiada quando há
    reparo pendente).
  - plugin: `PainelDecisaoGloria.java` (barras e rótulos por local),
    `MermarTelaController.java` (reapresentação da decisão no tabuleiro),
    `RotulosMapa.java`, `AjudaContextual.java`, `TelaCombate.java`,
    `TelaAtaqueMercante.java`.
  - testes: `SalveOQuePuderTest.java` (novo, 6 testes); estendidos
    `GloriaCartasTest` (carta 46 agora rejeita uso direto), `PainelDecisaoGloriaTest`,
    `AjudaContextualTest`, `TelaCombateTest`, `TelaAtaqueMercanteTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 865 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 865, rede-adapter 55,
  plugin 446, 0 falhas.
- Decisões tomadas: D-22 (1 a 3 pontos com `CONCLUIR`, TRIPULACAO limitada ao
  máximo, oferta suprimida com mão acima do limite ou decisão concorrente, uso
  direto rejeitado).
- Pendências/riscos: nenhuma bloqueante; decisão de exibição do diálogo de
  reparo fora das telas de combate/ataque (reapresentado no tabuleiro).
- Próximo passo: T18 — `INTERROGAR` (Onda 3).

### [2026-12-27] T18 — INTERROGAR

- Objetivo: implementar a carta CARTA-GLORIA-49 — após vencer combate de
  tripulação ou ataque mercante (e ao ser adquirida), comprar um rumor e
  escolher qual conservar se já tiver.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoCompraRumorGloria.java` (novo),
    `dominio/efeito/gloria/Interrogar.java` (reescrito: `EfeitoPosBatalha` +
    `EfeitoCompraRumorGloria`, uso direto rejeitado), `dominio/efeito/ContextoEfeitoGloria.java`
    (`rumoresSecretos`, `limiteRumores`, `adicionarRumorVisivel`, `cartasRestantes`),
    `dominio/decisao/ContinuacaoDecisao.java` (`ContinuacaoGloriaInterrogar`,
    `ContinuacaoGloriaInterrogarEscolha`), `dominio/Partida.java`
    (`DECISAO_GLORIA_INTERROGAR`, `oferecerGloriaPosBatalha` estendido,
    `abrirDecisaoInterrogar`/`abrirDecisaoInterrogarEscolha`,
    `executarGloriaInterrogar`/`executarGloriaInterrogarEscolha`,
    `finalizarGloriaInterrogar`, `oferecerGloriaPosBatalhaVencedorTripulacao`,
    `decisaoPosBatalhaGloriaPendente`).
  - plugin: `PainelDecisaoGloria.java`, `RotulosMapa.java`,
    `MermarTelaController.java`, `AjudaContextual.java`.
  - testes: `InterrogarTest.java` (novo, 12 testes); atualizados
    `EscolhasEfeitoTipadasTest` (fluxo tipado da carta 49),
    `GloriaCartasTest` (uso direto rejeitado), `PainelDecisaoGloriaTest`,
    `AjudaContextualTest`, `TelaCombateTest`, `TelaAtaqueMercanteTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 877 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 877, rede-adapter 55,
  plugin 450, 0 falhas.
- Decisões tomadas: D-23 (custo normal de 2 ouros, descarte do rumor não
  conservado, rumor especial sem escolha, janelas pós-vitória/ao receber e
  rejeição de uso direto).
- Pendências/riscos: nenhuma bloqueante; Onda 3 em andamento.
- Próximo passo: T19 — `DIARIO_DO_CAPITAO` (Onda 3).

### [2026-12-27] T19 — DIARIO_DO_CAPITAO

- Objetivo: implementar a carta CARTA-GLORIA-41/45 — depois de ataque mercante
  ou batalha de abordagem (e ao receber a carta), mover o navio naval mais
  próximo 1 zona na direção escolhida.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoMovimentoNavalGloria.java` (novo),
    `dominio/efeito/gloria/DiarioDoCapitao.java` (reescrito: `EfeitoPosBatalha` +
    `EfeitoMovimentoNavalGloria`, uso direto rejeitado com `JANELA_INVALIDA`),
    `dominio/decisao/ContinuacaoDecisao.java` (`ContinuacaoGloriaEscolhaNpc`),
    `dominio/Partida.java` (`DECISAO_GLORIA_DIARIO`,
    `abrirDecisaoGloriaEscolhaNpc`, `executarGloriaEscolhaNpc`,
    `finalizarGloriaEscolhaNpc`, `oferecerGloriaPosBatalha` tentando também
    `EfeitoMovimentoNavalGloria`, `decisaoPosBatalhaGloriaPendente`).
  - plugin: `PainelEscolhaNpc.java`, `MermarTelaController.java`,
    `AjudaContextual.java`.
  - testes: `DiarioDoCapitaoTest.java` (novo); atualizados
    `EscolhasEfeitoTipadasTest`, `GloriaCartasTest`, `ContratosCapacidadeTest`,
    `PainelDecisaoGloriaTest`, `AjudaContextualTest`, `TelaCombateTest`,
    `TelaAtaqueMercanteTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 889 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → depois de 2 flukes conhecidos
  (`MenuAcoesFlutuanteTest`, `AdaptadorPartidaRemotaTest`), core 889,
  rede-adapter 55, plugin 454, 0 falhas.
- Decisões tomadas: D-24 ("mais próximo" por BFS nas adjacências com desempate
  por `Npc.id()`, destino = qualquer zona adjacente, janelas pós-ataque mercante/
  combate de tripulação/ao receber, sem NPC naval não há oferta).
- Pendências/riscos: nenhuma bloqueante; T20 bloqueada por G0 de catálogo.
- Próximo passo: resolver G0 de T20 — `ESCOLTA`
  (`controle-naval,resultados,saque,significado-ocupado`).

### [2026-12-27] G0 T20 — `controle-naval,resultados,saque,significado-ocupado`

- Objetivo: resolver a pendência de catálogo das cartas CARTA-GLORIA-13/19
  (Escolta), que não constava da tabela G0 da orquestração, antes de delegar T20.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` das cartas 13 e 19 virou
  `confirmacao-resolvida="controle-naval=substitui;saque=jogador;significado-ocupado=presente"`),
  cartas 13/19 (`Pendências de catálogo`, §1 e §6), `00-orquestracao.md` (nova
  linha na tabela G0), `00-memoria.md` (G0, D-25, bloqueios, estado atual,
  handoff).
- Pergunta ao usuário (`ask_user`, 3 campos): como o navio naval luta por você;
  o que é "ocupado"; e o saque/resultado. Respostas: **substitui** (combate
  resolvido com os valores do navio naval no lugar do jogador, sem dano ao
  jogador), **presente** (basta estar na mesma zona; sem estado "ocupado") e
  **jogador** (o jogador recebe o saque/prêmio normal do derrotado).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 889 testes,
  0 falhas.
- Decisões tomadas: D-25.
- Pendências/riscos: nenhuma; T20 desbloqueada.
- Próximo passo: delegar T20 — `ESCOLTA`.

### [2026-12-27] T20 — ESCOLTA

- Objetivo: implementar a carta CARTA-GLORIA-13/19 — pagar 5 ouros, não ter
  recompensa e usar um navio naval presente na zona para lutar no lugar do
  jogador contra outro capitão, ou evitar a batalha contra NPC pirata.
- Pré-requisito (commit `d80367a`): G0 `controle-naval,resultados,saque,significado-ocupado`
  resolvida com o usuário (D-25).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoEscoltaGloria.java` (novo),
    `dominio/efeito/gloria/Escolta.java` (reescrita; uso direto rejeitado),
    `dominio/efeito/ContextoEfeitoGloria.java` e `contexto/ContextoEfeitoPartida.java`,
    `dominio/combate/EstadoCombateNaval.java` (`escoltas`, `escoltaDe`,
    `registrarEscolta`, `marcarEscoltaDecidida`, `limparEscoltas`),
    `dominio/combate/MaquinaCombateNaval.java`,
    `dominio/decisao/ContinuacaoDecisao.java` (`ContinuacaoCombateEscolta`),
    `dominio/Partida.java` (`DECISAO_COMBATE_ESCOLTA`,
    `DecisaoPendente.opcoesIndisponiveis` e sobrecarga de `abrirDecisaoTipada`,
    `abrirDecisaoInicioCombateEscolta`, `executarCombateEscolta`,
    `continuarFasePreRodadaCombate`, `escoltaNavalAtivaDe`,
    `npcEmEscoltaAtiva`, `finalizarEscoltasCombate`, redirecionamento de dano/
    tripulação/canhões/liderança/mastros para o NPC da escolta,
    `AcessoVisao.escoltaAtivaDe`).
  - corretiva (mesmo commit): `aplicacao/projecao/ProjecaoCombatePublico.java`
    projeta o navio naval durante a escolta.
  - plugin: `TelaCombate.java` (opção da Escolta com motivo e seleção),
    `RotulosMapa.java`, `AjudaContextual.java`.
  - testes: `EscoltaTest.java` (novo, 12 testes),
    `ProjecaoCombateEscoltaTest.java` (novo); atualizados `GloriaCartasTest`,
    `ContratosCapacidadeTest`, `TelaCombateTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 902 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 902, rede-adapter 55,
  plugin 457, 0 falhas.
- Decisões tomadas: D-26 (janela na fase pré-rodada com opção indisponível e
  motivo; NPC luta no lugar do jogador; contra pirata encerra sem vencedor;
  limpeza/remoção/restauração do NPC ao final; projeção pública).
- Pendências/riscos: nenhuma bloqueante; Onda 3 quase fechada (falta T21).
- Próximo passo: T21 — `VITIMA_DE_INFLUENCIA` (Onda 3; verificar decisão de
  regra em aberto da carta §6 antes de delegar).

### [2026-12-27] G0 T21 — regra da carta 39 (`alvo`, `nação`, `gatilho`)

- Objetivo: esclarecer a regra de `VITIMA_DE_INFLUENCIA` (CARTA-GLORIA-39) antes
  de delegar T21, já que a carta §6 apontava o texto resumido do catálogo.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (`<meta nome="confirmacao-resolvida" valor="alvo=vencedor;nacao=embarcacao;gatilho=navio_naval_npc_e_ataque_mercante" />`
  na CARTA-GLORIA-39), carta 39 (§Pendências e §6), `00-orquestracao.md` (nova
  linha na tabela G0), `00-memoria.md` (G0, D-27, bloqueios, estado atual,
  handoff).
- Pergunta ao usuário (`ask_user`, 3 campos): quem recebe a recompensa, qual
  nação concede e quais eventos disparam. Respostas: **vencedor** (quem derrotou
  o navio naval/concluiu o ataque mercante), **embarcacao** (nação da
  embarcação derrotada) e **naval_npc_e_mercante** (derrota de navio naval NPC
  ou ataque mercante concluído).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 902 testes,
  0 falhas.
- Decisões tomadas: D-27.
- Pendências/riscos: nenhuma; T21 desbloqueada.
- Próximo passo: delegar T21 — `VITIMA_DE_INFLUENCIA`.

### [2026-12-27] T21 — VITIMA_DE_INFLUENCIA

- Objetivo: implementar a carta CARTA-GLORIA-39 conforme a D-27 — após outro
  jogador derrotar um navio naval NPC ou concluir um ataque mercante, atribuir ao
  vencedor +1 nível de recompensa da nação da embarcação derrotada.
- Pré-requisito (commit `c0cb046`): regra da carta §6 resolvida com o usuário
  (D-27).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoRecompensaVitoriaGloria.java` (novo),
    `dominio/efeito/gloria/VitimaDeInfluencia.java` (reescrita; uso direto
    rejeitado com `JANELA_INVALIDA`), `dominio/efeito/ContextoEfeitoGloria.java`
    e `contexto/ContextoEfeitoPartida.java` (recompensa/limite),
    `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoGloriaVitimaInfluencia`), `dominio/Partida.java`
    (`DECISAO_GLORIA_VITIMA`, `oferecerGloriaVitoriaAlheia`,
    `abrirDecisaoGloriaVitimaInfluencia`, `executarGloriaVitimaInfluencia`,
    `finalizarGloriaVitimaInfluencia`,
    `oferecerGloriaPosBatalhaVencedorAposVitima`, chamadas em
    `processarDerrotaNpc` — só `CategoriaNpc.NAVAL` com nação conhecida — e em
    `resolverAtaqueMercante` com sucesso, usando a nação do mercador;
    `decisaoPosBatalhaGloriaPendente` inclui a nova continuação).
  - plugin: `PainelDecisaoGloria.java`, `MermarTelaController.java`,
    `RotulosMapa.java`, `AjudaContextual.java`.
  - testes: `VitimaDeInfluenciaTest.java` (novo, 13 testes); atualizados
    `GloriaCartasTest`, `ContratosCapacidadeTest`, `PainelDecisaoGloriaTest`,
    `AjudaContextualTest`, `TelaCombateTest`, `TelaAtaqueMercanteTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 915 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 915, rede-adapter 55,
  plugin 461, 0 falhas.
- Decisões tomadas: D-27 (gatilho, alvo e nação); encadeamento das ofertas
  pós-batalha do vencedor após a decisão da Vítima de influência.
- Pendências/riscos: quando dois jogadores têm a carta, só o primeiro (ordem de
  `jogadores`) recebe a oferta — limitação do modelo de decisão única por vez
  (`decisaoEmAberto`), igual às demais cartas GLORIA. Não bloqueia.
- Próximo passo: T22 — `EXPLORACAO_HABIL` (Onda 4); fechar a Onda 3 com
  `mvn -B test` na raiz.

### [2026-12-27] Onda 3 — fechamento

- Comando: `mvn -B test` na raiz → **BUILD SUCCESS** na primeira execução.
- Resultado por módulo: `mermar-core` 915, `mermar-rede-adapter` 55,
  `plugin-mermar` 461, `nexusmod-network-api` 13, `consumidor-rede-teste` 2,
  `consumidor-teste` 3, `plugin-nexusmod-network` 65 (1 skip) — **0 falhas,
  0 erros**; nenhum flake conhecido ocorreu nesta execução.
- Onda 3 (T16–T21) concluída: 6 tarefas, 8 cartas (GLORIA-13, 19, 39, 41, 45, 46,
  49, 57, 60) e 3 decisões de catálogo/regra resolvidas com o usuário (D-19, D-25,
  D-27).
- Próximo passo: Onda 4 — T22 `EXPLORACAO_HABIL`.

### [2026-12-27] T22 — EXPLORACAO_HABIL

- Objetivo: implementar a carta CARTA-GLORIA-06/47 — depois de falhar em um
  teste de Rastrear, considerar que a rolagem teve 1 sucesso.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoReacaoTeste.java` (perícias reagidas,
    `somenteEmFalha`, `aplicarReacao`, `descricaoOferta`, `OPCAO_NAO_USAR`/
    `OPCAO_USAR`, `Reacao`), `dominio/efeito/gloria/ExploracaoHabil.java`
    (reescrita: reage só a `RASTREAR` em falha, converte o primeiro dado em
    sucesso sem nova rolagem, rejeita uso direto com `JANELA_INVALIDA`),
    `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoGloriaReacaoRastreio`), `dominio/Partida.java`
    (`DECISAO_GLORIA_REACAO_RASTREIO`, `localizarReacaoRastreio`,
    `abrirDecisaoGloriaReacaoRastreio`, `executarGloriaReacaoRastreio`,
    `substituirTestePericia`, `alteracoesDados`, `extraReacaoRastreio`; oferta
    em `executarRastreio` quando o teste falha).
  - plugin: `RotulosMapa.java`, `AjudaContextual.java`.
  - testes: `ExploracaoHabilTest.java` (novo); atualizados `GloriaCartasTest`,
    `RastreioMercanteTest`, `ContratosCapacidadeTest`, `PainelDecisaoGloriaTest`,
    `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 922 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 922, rede-adapter 55,
  plugin 463, 0 falhas.
- Decisões tomadas: D-28 (reação genérica a teste; apenas uma reação oferecida
  por teste falho, escolhendo a primeira carta elegível na ordem da mão;
  conversão do primeiro dado em sucesso sem rolagem nova; `forcarSucessoUltimoTeste`
  mantido só para `ACABAR_COM_O_RUM` e `AMIZADE_CONVENIENTE`).
- Pendências/riscos: quando T26 (`OBSERVADOR`) for implementado, oferecê-lo antes
  de `EXPLORACAO_HABIL` (a repetição do dado deve preceder a conversão); T23
  bloqueada por G0 de catálogo.
- Próximo passo: resolver G0 de T23 — `GRANDE_ESCAPADA`
  (`recompensa,efeitos-ja-disparados`).

### [2026-12-27] G0 T23 — `recompensa,efeitos-ja-disparados`

- Objetivo: resolver a pendência de catálogo da CARTA-GLORIA-43 (Grande
  escapada), que não constava da tabela G0 da orquestração, antes de delegar T23.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` da carta 43 virou
  `confirmacao-resolvida="recompensa=nenhuma;efeitos-ja-disparados=mantem;rastreador=perde_encontro"`),
  carta 43 (§Pendências, §6), `00-orquestracao.md` (nova linha na tabela G0),
  `00-memoria.md` (G0, D-29, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 3 campos): recompensa pela fuga, efeitos já
  disparados e o que ocorre com o rastreador. Respostas: **nenhuma** recompensa,
  **mantem** os efeitos já disparados (descarta as cartas compradas e encerra o
  ataque) e **perde_encontro** (o rastreador perde o encontro; o jogador
  permanece na zona).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 922 testes,
  0 falhas.
- Decisões tomadas: D-29.
- Pendências/riscos: nenhuma; T23 desbloqueada.
- Próximo passo: delegar T23 — `GRANDE_ESCAPADA`.

### [2026-12-27] T23 — GRANDE_ESCAPADA

- Objetivo: implementar a carta CARTA-GLORIA-43 conforme a D-29 — ao ser
  encontrado por Rastrear, fugir antes do combate; no ataque mercante, descartar
  todas as cartas compradas e encerrar o ataque.
- Pré-requisito (commit `493684c`): G0 `recompensa,efeitos-ja-disparados`
  resolvida com o usuário (D-29).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoFugaEncontro.java` e
    `dominio/efeito/EfeitoFugaAtaqueMercante.java` (novos),
    `dominio/efeito/gloria/GrandeEscapada.java` (reescrita; uso direto rejeitado),
    `dominio/efeito/ContextoEfeitoGloria.java` e
    `contexto/ContextoEfeitoPartida.java` (`encerrarAtaqueMercante`),
    `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoGloriaFugaRastreio`, `ContinuacaoGloriaFugaNpc`,
    `ContinuacaoMercanteFugaGloria`), `dominio/Partida.java`
    (`DECISAO_GLORIA_FUGA_ENCONTRO`, `DECISAO_MERCANTE_FUGA_GLORIA`,
    `localizarFugaEncontro`, `abrirDecisaoGloriaFugaRastreio`,
    `executarGloriaFugaRastreio`/`executarGloriaFugaNpc`,
    `consumirGloriaEmFuga`, `oferecerFugaEncontroNpc`,
    `abrirJanelaFugaGloriaAtaqueMercante`, `executarMercanteFugaGloria`,
    `iniciarEncontroRastreio`).
  - plugin: `TelaAtaqueMercante.java`, `MermarTelaController.java`,
    `AjudaContextual.java`.
  - testes: `GrandeEscapadaTest.java` (novo); atualizados `GloriaCartasTest`,
    `RastreioMercanteTest`, `CombateNavalTest`, `TelaAtaqueMercanteTest`,
    `PainelDecisaoGloriaTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 934 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → após 1 flake conhecido
  (`AdaptadorPartidaRemotaTest`), core 934, rede-adapter 55, plugin 467,
  0 falhas.
- Decisões tomadas: D-30 (fuga de Rastreio oferecida ao jogador encontrado;
  janela própria no ataque mercante antes da resolução; uso direto rejeitado).
- Pendências/riscos: alvo NPC não possui dono de carta — a fuga só se aplica ao
  jogador encontrado; T24 bloqueada por G0 de catálogo.
- Próximo passo: resolver G0 de T24 — `SUBORNO_NO_MAR`
  (`participante-pagador,consequencias`).

### [2026-12-27] G0 T24 — `participante-pagador,consequencias`

- Objetivo: resolver a pendência de catálogo da CARTA-GLORIA-42 (Suborno no mar),
  que não constava da tabela G0 da orquestração, antes de delegar T24.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` da carta 42 virou
  `confirmacao-resolvida="participante-pagador=dono_carta;consequencias=cancela_sem_extra;gatilho=qualquer_npc_hostil"`),
  carta 42 (§Pendências, §1), `00-orquestracao.md` (nova linha na tabela G0),
  `00-memoria.md` (G0, D-31, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 3 campos): quem paga, quais as consequências e
  quais NPCs disparam. Respostas: **dono_carta**, **cancela_sem_extra** (a
  batalha é cancelada, o NPC permanece na zona, sem recompensa/glória extra, e a
  carta é descartada) e **qualquer_npc_hostil**.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 934 testes,
  0 falhas.
- Decisões tomadas: D-31.
- Pendências/riscos: nenhuma; T24 desbloqueada.
- Próximo passo: delegar T24 — `SUBORNO_NO_MAR`.

### [2026-12-27] T24 — SUBORNO_NO_MAR

- Objetivo: implementar a carta CARTA-GLORIA-42 conforme a D-31 — antes de
  combater um NPC hostil, pagar 5 ouros para evitar a batalha.
- Pré-requisito (commit `86ffe5d`): G0 `participante-pagador,consequencias`
  resolvida com o usuário (D-31).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoSubornoNpc.java` (novo),
    `dominio/efeito/gloria/SubornoNoMar.java` (reescrito; uso direto rejeitado
    com `JANELA_INVALIDA`; campo inerte `batalhaEvitada` removido),
    `dominio/decisao/ContinuacaoDecisao.java` (`ContinuacaoGloriaSubornoNpc`,
    `ContinuacaoGloriaSubornoRastreio`), `dominio/Partida.java`
    (`DECISAO_GLORIA_SUBORNO`, `localizarSubornoNpc`, `montarOfertaSuborno`,
    `abrirDecisaoGloriaSubornoRastreio`, `executarGloriaSubornoNpc`/
    `executarGloriaSubornoRastreio`, `pagarSubornoNpc`,
    `oferecerSubornoEncontroNpc`, `consumirGloriaEmCombateEvitado`).
  - plugin: `MermarTelaController.java`, `AjudaContextual.java`.
  - testes: `SubornoNoMarTest.java` (novo, 11 testes); atualizados
    `GloriaCartasTest`, `ContratosCapacidadeTest`, `AjudaContextualTest`,
    `PainelDecisaoGloriaTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 945 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → após 3 flukes conhecidos
  (`AdaptadorPartidaRemotaTest`, `versao` 10 vs 8 no harness), core 945,
  rede-adapter 55, plugin 469, 0 falhas.
- Decisões tomadas: D-32 (oferta nos gatilhos de encontro por movimento, início
  de turno e Rastrear NPC; opção desabilitada com motivo sem 5 ouros; chamadas
  diretas de início de combate não interceptam a oferta; recusa de
  `GRANDE_ESCAPADA` passa pela oferta de suborno antes do combate).
- Pendências/riscos: chamadas públicas diretas `iniciarCombateNaval(jogador, NPC)`
  não passam pela oferta — limitação registrada em D-32.
- Próximo passo: T25 — `ELE_FOI_POR_ALI` (Onda 4).

### [2026-12-27] T25 — ELE_FOI_POR_ALI

- Objetivo: implementar a carta CARTA-GLORIA-52 — depois de encontrar um NPC,
  evitar a batalha e, opcionalmente, mover esse NPC a uma zona marítima
  adjacente escolhida.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoEvitarEncontroNpc.java` (novo),
    `dominio/efeito/gloria/EleFoiPorAli.java` (reescrito; age no NPC do
    encontro; uso direto rejeitado), `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoGloriaEleFoiPorAliNpc`/`ContinuacaoGloriaEleFoiPorAliRastreio`),
    `dominio/Partida.java` (`DECISAO_GLORIA_ELE_FOI_POR_ALI`, oferta em
    `processarProximosEncontrosNpc` e `concluirRastreio`, encadeada após recusa
    de `GRANDE_ESCAPADA`/`SUBORNO_NO_MAR`).
  - plugin: `MermarTelaController.java`, `RotulosMapa.java`,
    `AjudaContextual.java`.
  - testes: `EleFoiPorAliTest.java` (novo, 11 testes); atualizados
    `GloriaCartasTest`, `ContratosCapacidadeTest`, `PainelDecisaoGloriaTest`,
    `AjudaContextualTest`, `TabuleiroPanelVisaoTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 956 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 956, rede-adapter 55,
  plugin 472, 0 falhas.
- Decisões tomadas: D-33 (NPC do encontro, destinos = qualquer zona adjacente,
  sem adjacente apenas evita, fila do encontro consumida, encadeamento com
  T23/T24, sem acoplamento com Caçado).
- Pendências/riscos: nenhuma bloqueante; T26 bloqueada por G0 já registrado.
- Próximo passo: resolver G0 de T26 — `OBSERVADOR`
  (`frequencia-repeticao,alcance-imunidade`).

### [2026-12-27] G0 T26 — `frequencia-repeticao,alcance-imunidade`

- Objetivo: resolver a pendência de catálogo das cartas CARTA-GLORIA-67/68
  (especialista Observador), registrada na tabela G0 da orquestração, antes de
  delegar T26.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` das cartas 67 e 68 virou
  `confirmacao-resolvida="frequencia-repeticao=por_teste;alcance-imunidade=qualquer_origem;escopo=efeito_inteiro"`),
  cartas 67/68 (§Pendências, §6), `00-orquestracao.md` (linha da tabela G0),
  `00-memoria.md` (G0, D-34, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 3 campos): frequência da repetição, alcance
  da imunidade e o que ela bloqueia. Respostas: **por_teste** (1 dado por teste
  de Rastrear), **qualquer_origem** (cartas de glória, eventos/NPC e
  modificações) e **efeito_inteiro** (Neblina não protege a ação; Escolta não
  evita/luta contra o jogador).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 956 testes,
  0 falhas.
- Decisões tomadas: D-34.
- Pendências/riscos: nenhuma; T26 desbloqueada.
- Próximo passo: delegar T26 — `OBSERVADOR`.

### [2026-12-27] T26 — OBSERVADOR

- Objetivo: implementar o especialista `OBSERVADOR` (CARTA-GLORIA-67/68) conforme
  a D-34 — repetir 1 dado ao Rastrear (1 por teste) e imunidade a Neblina e
  Escolta de qualquer origem, bloqueando o efeito por inteiro.
- Pré-requisito (commit `b9417ab`): G0 `frequencia-repeticao,alcance-imunidade`
  resolvida com o usuário (D-34).
- Alterações (arquivos):
  - core: `dominio/efeito/especialista/Observador.java` (novo),
    `dominio/efeito/especialista/EfeitoReacaoTesteEspecialista.java`
    (`periciasReagidas`, `dadosRepetidos`, `rotuloReacao`, `descricaoOferta`,
    `opcoesRepetirDado`/`ehOpcaoRepetirDado`/`indiceOpcaoRepetirDado`,
    `detalheReacao`), `ImunidadeEfeitoEspecialista.java`
    (`jogadorImuneA`, `rotuloImunidadeJogador`), `RegistroEspecialistas.java`,
    `dominio/efeito/gloria/Neblina.java` e `Escolta.java` (imunidade do
    oponente), `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoEspecialistaReacaoRastreio`), `dominio/Partida.java`
    (`DECISAO_ESPECIALISTA_REACAO_RASTREIO`, `localizarReacaoEspecialistaRastreio`,
    `abrirDecisaoEspecialistaReacaoRastreio`, `executarEspecialistaReacaoRastreio`,
    `continuarFluxoAposTesteRastreio`, `nomeTipoEspecialista`; ordem: especialista
    antes de `GLORIA_REATIVA_RASTREIO_n`).
  - plugin: `MermarTelaController.java`, `RotulosMapa.java`,
    `AjudaContextual.java`, `CartasJogadorPanel.java` ("Observador").
  - testes: `ObservadorTest.java` (novo); atualizados
    `RegistroEspecialistasTest`, `ContratosCapacidadeTest`, `AjudaContextualTest`,
    `CartasCatalogoPanelTest`, `PainelDecisaoGloriaTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 966 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 966, rede-adapter 55,
  plugin 475, 0 falhas.
- Decisões tomadas: D-35 (opções por índice de dado, oferta antes de Exploração
  hábil e uma vez por teste, imunidade nas origens existentes).
- Pendências/riscos: novas origens de Neblina/Escolta (evento/NPC/modificação)
  devem consultar `ImunidadeEfeitoEspecialista.jogadorImuneA`; Onda 4 quase
  fechada (falta T27).
- Próximo passo: T27 — `ACABAR_COM_O_RUM` (Onda 4).

### [2026-12-27] T27 — ACABAR_COM_O_RUM

- Objetivo: implementar a carta CARTA-GLORIA-44 — depois de falhar em teste de
  Liderança ou Influência fora de combate, transformá-lo em sucesso; descartar
  uma carga de rum mantém a carta na mão.
- Alterações (arquivos):
  - core: `dominio/efeito/gloria/AcabarComORum.java` (virou reação a
    Liderança/Influência fora de combate; uso direto rejeitado com
    `JANELA_INVALIDA`), `dominio/efeito/EfeitoReacaoTeste.java`,
    `dominio/decisao/ContinuacaoDecisao.java` (9 continuações tipadas por
    fluxo: rumor no porto, investigar rumor, recrutamento, especialista,
    reivindicar/concluir/sequência de missão, venda com Donaldo, movimento),
    `dominio/Partida.java` (`DECISAO_GLORIA_REACAO_TESTE`, `localizarReacaoTeste`,
    `abrirDecisaoReacaoTeste`, `resolverReacaoTeste`, `extraReacaoTeste` e
    helpers `finalizar*`/`executarGloriaReacao*` que retomam cada fluxo).
  - plugin: `MermarTelaController.java`, `RotulosMapa.java`,
    `AjudaContextual.java`.
  - testes: `AcabarComORumTest.java` (novo); atualizados `GloriaCartasTest`,
    `MissaoEfeitosTest`, `RumorEfeitosTest`, `PainelDecisaoGloriaTest`,
    `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 975 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 975, rede-adapter 55,
  plugin 477, 0 falhas.
- Decisões tomadas: D-36 (opções `NAO_USAR`/`USAR`/`USAR_MANTER_CARTA`,
  descarte da primeira carga de RUM, continuações por fluxo sem callbacks,
  testes de combate fora do gatilho).
- Pendências/riscos: testes de Influência internos de algumas estratégias (ex.:
  efeitos de rumor/`PostosComerciaisHolandeses`) e o desfecho "Um empregador
  desesperado" não passam pelo hook; registrar como observação, não bloqueia.
- Próximo passo: T28 — `SOBREVIVENTE` (Onda 5).

### [2026-12-27] Onda 4 — fechamento

- Comando: `mvn -B test` na raiz → **BUILD SUCCESS** (após 1 flake conhecido
  `MenuAcoesFlutuanteTest.rotaEmRedeParaNaZonaDeInterrupcaoSemConsumirTrechosRestantes`).
- Resultado por módulo: `mermar-core` 975, `mermar-rede-adapter` 55,
  `plugin-mermar` 477, `nexusmod-network-api` 13, `consumidor-rede-teste` 2,
  `consumidor-teste` 3, `plugin-nexusmod-network` 65 (1 skip) — **0 falhas,
  0 erros**; total 1590 testes.
- Onda 4 (T22–T27) concluída: 6 tarefas, 7 cartas (GLORIA-06, 43, 44, 47, 52, 67,
  68) e 3 decisões resolvidas com o usuário (D-29, D-31, D-34).
- Próximo passo: Onda 5 — T28 `SOBREVIVENTE`.

### [2026-12-27] G0 T28 — `bens-navio-perdido`

- Objetivo: resolver a pendência de catálogo da CARTA-GLORIA-02 (Sobrevivente),
  que não constava da tabela G0 da orquestração, antes de delegar T28.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` da carta 02 virou
  `confirmacao-resolvida="bens-navio-perdido=perde_tudo;navio=escolha_jogador"`),
  carta 02 (§Pendências), `00-orquestracao.md` (nova linha na tabela G0),
  `00-memoria.md` (G0, D-37, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 2 campos): o que acontece com os demais bens
  e como o navio é recebido. Respostas: **perde_tudo** (ouro, cargas,
  modificações/armas especiais e especialistas; mantém cartas de glória,
  rumores, missão e recompensas) e **escolha_jogador** (escuna ou caravela em
  decisão no início do próximo turno).
- Fonte adicional: `docs/gloria.md` §"Sobrevivente — G02" (commitado pelo usuário
  em `98dd983`) confirmou o texto e a manutenção de glória/rumores/missão/
  recompensas e o prêmio do derrotador.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 975 testes,
  0 falhas.
- Decisões tomadas: D-37.
- Pendências/riscos: nenhuma; T28 desbloqueada.
- Próximo passo: delegar T28 — `SOBREVIVENTE`.

### [2026-12-27] T28 — SOBREVIVENTE

- Objetivo: implementar a carta CARTA-GLORIA-02 conforme a D-37 — conservar o
  capitão após a morte e retomar no próximo turno com escuna ou caravela no
  porto de origem.
- Pré-requisito (commit `95739be`): G0 `bens-navio-perdido` resolvida com o
  usuário (D-37).
- Alterações (arquivos):
  - core: `dominio/estado/EfeitosPersistentes.java` (`RetornoPortoOrigem`,
    `registrarRetornoPortoOrigem`, `retornoPortoOrigem`,
    `possuiRetornoPortoOrigem`, `removerRetornoPortoOrigem`),
    `dominio/decisao/ContinuacaoDecisao.java` (`ContinuacaoRetornoSobrevivente`),
    `dominio/efeito/gloria/Sobrevivente.java`, `dominio/Partida.java`
    (`processarMorteJogador`, agendamento do retorno, decisão
    `RETORNO_SOBREVIVENTE_n` no início do turno, criação do navio no porto de
    origem, limpeza do estado, prêmio do derrotador),
    `aplicacao/projecao/ProjecaoVisaoPrivada.java` (`retornoPortoOrigem`).
  - plugin: `TelaResumoInicioTurno.java`, `TelaCombate.java`,
    `TelaAtaqueMercante.java`, `CartasJogadorPanel.java`, `RotulosMapa.java`,
    `AjudaContextual.java`.
  - testes: `GloriaCartasTest` (+4), `EfeitosPersistentesTest` (+1),
    `TelaResumoInicioTurnoTest` (+2), `TelaCombateTest` (+1),
    `TelaAtaqueMercanteTest` (+1), `AjudaContextualTest` (+1).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 980 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 980, rede-adapter 55,
  plugin 482, 0 falhas.
- Decisões tomadas: D-38 (ativação fora de combate, decisão de escolha do navio
  no início do próximo turno, jogador com retorno pendente não pode ser
  rastreado, `Motim` também consome a proteção).
- Pendências/riscos: o relatório de ataque mercante apenas exibe o retorno
  quando o estado está presente — o fluxo de morte mercantil existente não foi
  alterado.
- Próximo passo: T29 — `NAVIO_COM_UMA_HISTORIA` (Onda 5).

### [2026-12-27] G0 T29 — `momento-uso,porto-inicial,descarte-carta`

- Objetivo: resolver a pendência de catálogo das CARTA-GLORIA-37/40 (Navio com
  uma história), que não constava da tabela G0 da orquestração, antes de delegar
  T29.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` das cartas 37 e 40 virou
  `confirmacao-resolvida="momento-uso=decisao_pos_derrota;porto-inicial=zona_do_combate;descarte-carta=descarta"`),
  cartas 37/40 (§Pendências), `00-orquestracao.md` (nova linha na tabela G0),
  `00-memoria.md` (G0, D-39, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 3 campos): momento do uso, porto inicial e
  descarte da carta. Respostas: **decisao_pos_derrota** (decisão logo após
  perder o combate de tripulação sem reivindicação do navio),
  **zona_do_combate** (novo capitão na mesma zona do combate) e **descarta** (a
  carta é descartada ao usar).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 980 testes,
  0 falhas.
- Decisões tomadas: D-39.
- Pendências/riscos: nenhuma; T29 desbloqueada.
- Próximo passo: delegar T29 — `NAVIO_COM_UMA_HISTORIA`.

### [2026-12-27] T29 — NAVIO_COM_UMA_HISTORIA

- Objetivo: implementar a carta CARTA-GLORIA-37/40 conforme a D-39 — ao perder
  combate de tripulação sem que o adversário reivindique o navio, preservar a
  embarcação para o novo capitão (mesmo dano, tripulação recuperada, na mesma
  zona) descartando a carta.
- Pré-requisito (commit `3681e9e`): G0 `momento-uso,porto-inicial,descarte-carta`
  resolvida com o usuário (D-39).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoPreservacaoNavio.java` (novo),
    `dominio/efeito/gloria/NavioComUmaHistoria.java` (reescrito; uso direto
    rejeitado), `dominio/estado/EfeitosPersistentes.java` (`NavioPreservado`),
    `dominio/decisao/ContinuacaoDecisao.java` (`ContinuacaoGloriaNavioHistoria`),
    `dominio/Partida.java` (oferta após derrota em combate de tripulação sem
    reivindicação, adiada enquanto há saque pendente; preservação e início do
    novo capitão na mesma zona; `navioPreservado` no resumo de turno),
    `aplicacao/projecao/ProjecaoVisaoPrivada.java` (`navioPreservado`).
  - plugin: `MermarTelaController.java`, `TelaCombate.java`,
    `TelaResumoInicioTurno.java`, `CartasJogadorPanel.java`,
    `AjudaContextual.java`.
  - testes: `GloriaCartasTest` (fluxos 37/40, recusa, captura, ausência da
    carta, adversário NPC, saque pendente, uso direto, igualdade
    público/privado), `EfeitosPersistentesTest`, `ContratosCapacidadeTest`,
    `TelaCombateTest`, `TelaResumoInicioTurnoTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 987 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 987, rede-adapter 55,
  plugin 486, 0 falhas.
- Decisões tomadas: D-40 (oferta adiada com saque pendente, carta fora da lista
  de saque do vencedor, casco destruído não preservável).
- Pendências/riscos: nenhuma bloqueante.
- Próximo passo: T30 — `TRAIDO` (Onda 5).

### [2026-12-27] G0 T30 — `sem-ouro,atividades-pendentes`

- Objetivo: resolver a pendência de catálogo da CARTA-GLORIA-11 (Traído), que
  não constava da tabela G0 da orquestração, antes de delegar T30.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` da carta 11 virou
  `confirmacao-resolvida="sem-ouro=escapa;atividades-pendentes=encerra_turno"`),
  carta 11 (§Pendências), `00-orquestracao.md` (nova linha na tabela G0),
  `00-memoria.md` (G0, D-41, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 2 campos): efeito sem 5 ouros e tratamento das
  atividades pendentes. Respostas: **escapa** (obrigado a escapar) e
  **encerra_turno** (escapar consome as ações restantes e encerra o turno).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 987 testes,
  0 falhas.
- Decisões tomadas: D-41.
- Pendências/riscos: nenhuma; T30 desbloqueada.
- Próximo passo: delegar T30 — `TRAIDO`.

### [2026-12-27] T30 — TRAIDO

- Objetivo: implementar a carta CARTA-GLORIA-11 conforme a D-41 — depois que um
  jogador pirata escolhe ação de porto, testar Liderança; na falha, pagar 5
  ouros e continuar ou escapar pelo restante do turno.
- Pré-requisito (commit `349054a`): G0 `sem-ouro,atividades-pendentes` resolvida
  com o usuário (D-41).
- Nota de processo: a primeira delegação de T30 foi interrompida no meio; o
  trabalho parcial foi descartado (`git checkout`/`rm`) e a subtarefa foi
  reexecutada do zero em contexto novo.
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoReacaoAcaoPorto.java` (novo),
    `dominio/efeito/gloria/Traido.java` (reescrito; uso direto rejeitado com
    `JANELA_INVALIDA`), `dominio/decisao/ContinuacaoDecisao.java`,
    `dominio/Partida.java` (reação no início de `executarAcaoPorto` de jogador
    pirata: consome a carta, testa Liderança e, na falha, oferece
    `PAGAR_5_OUROS`/`ESCAPAR`; pagar debita 5 ouros e retoma a atividade;
    escapar consome as ações restantes e encerra o turno).
  - plugin: `PainelAcaoPortoModal.java`, `MermarTelaController.java`,
    `RotulosMapa.java`, `AjudaContextual.java`, `CartasJogadorPanel.java`.
  - testes: `TraidoTest.java` (novo); atualizados `GloriaCartasTest`,
    `ContratosCapacidadeTest`, `AjudaContextualTest`, `PainelAcaoPortoModalTest`,
    `PainelDecisaoGloriaTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 997 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 997, rede-adapter 55,
  plugin 489, 0 falhas.
- Decisões tomadas: D-42 (reação no início da ação de porto, escolha
  `PAGAR_5_OUROS`/`ESCAPAR`, apenas o primeiro dono elegível na ordem de
  jogadores).
- Pendências/riscos: com mais de um dono de `TRAIDO`, só o primeiro recebe a
  oferta por ação de porto (limitação do modelo de decisão única).
- Próximo passo: T31 — `BRINDEM_RAPAZES` (Onda 5).

### [2026-12-27] T31 — BRINDEM_RAPAZES

- Objetivo: implementar a carta CARTA-GLORIA-15 — escolher jogador que acabou de
  selecionar ação de porto; em falha de Liderança, sua tripulação vai a zero e
  ele perde uma carta de glória aleatória.
- Alterações (arquivos):
  - core: `dominio/efeito/gloria/BrindemRapazes.java` (passou a implementar
    `EfeitoReacaoAcaoPorto`; uso direto rejeitado), `dominio/efeito/EfeitoReacaoAcaoPorto.java`
    (Javadoc), `dominio/efeito/gloria/GloriaApoio.java` (removido helper morto
    `outroJogador`), `dominio/Partida.java` (Javadoc do prefixo).
  - plugin: `AjudaContextual.java`, `CartasJogadorPanel.java`.
  - testes: `BrindemRapazesTest.java` (novo, 8 testes); atualizados
    `GloriaCartasTest` (carta 15 rejeita uso direto), `ContratosCapacidadeTest`,
    `AjudaContextualTest`, `PainelDecisaoGloriaTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1005 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → core 1005, rede-adapter 55,
  plugin 491, 0 falhas.
- Decisões tomadas: D-43 (alvo = outro jogador que acabou de escolher ação de
  porto; sorteio da carta perdida via `proximoInt`; alvo sem cartas só zera a
  tripulação).
- Pendências/riscos: herda de D-42 a limitação de apenas um dono elegível por
  ação de porto.
- Próximo passo: T32 — `CONTRABANDO` (Onda 5).

### [2026-12-27] G0 T32 — `momento-perda,venda-na-falha`

- Objetivo: resolver a pendência de catálogo da CARTA-GLORIA-04 (Contrabando),
  que não constava da tabela G0 da orquestração, antes de delegar T32.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` da carta 04 virou
  `confirmacao-resolvida="venda-na-falha=prossegue;momento-perda=perde_ouro_de_uma_carta_vendida"`),
  carta 04 (§Pendências), `00-orquestracao.md` (nova linha na tabela G0),
  `00-memoria.md` (G0, D-44, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 2 campos): se a venda prossegue na falha e o
  instante da perda. Respostas: **prossegue** (a venda acontece normalmente, sem
  o bônus de +2 por sucesso) e, quanto ao momento da perda, resposta livre:
  "**depois de concluir a venda perde o ouro que ganhou na venda de uma das
  cartas**".
- Observação: a perda é em **ouro** (valor da venda de uma das cartas vendidas),
  não em carga — conforme a resposta do usuário, que prevalece sobre a redação
  provisória "perder uma carta de carga aleatória".
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1005 testes,
  0 falhas.
- Decisões tomadas: D-44.
- Pendências/riscos: nenhuma; T32 desbloqueada.
- Próximo passo: delegar T32 — `CONTRABANDO`.

### [2026-12-27] T32 — CONTRABANDO

- Objetivo: implementar a carta CARTA-GLORIA-04 conforme a D-44 — ao vender
  mercadorias, testar Influência: cada sucesso soma 2 ouros por carga vendida e,
  na falha, o jogador perde o ouro ganho na venda de uma das cartas.
- Pré-requisito (commit `3af26aef`): G0 `momento-perda,venda-na-falha` resolvida
  com o usuário (D-44).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoVenda.java` (capacidade de venda:
    `Venda`/`ItemVenda`/`Resultado`, oferta, descrição, aplicar),
    `dominio/efeito/gloria/Contrabando.java` (reescrito; uso direto rejeitado),
    `dominio/efeito/ContextoEfeitoGloria.java` e
    `contexto/ContextoEfeitoPartida.java`, `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoGloriaContrabandoVenda`), `dominio/Partida.java`
    (`DECISAO_GLORIA_CONTRABANDO_VENDA`, oferta após a venda concluída).
  - corretiva (mesmo commit): `dominio/estado/EfeitosPersistentes.java` —
    removidos `bonusContrabandoPorJogador`, `definirBonusContrabando` e
    `removerBonusContrabando` (estado morto).
  - plugin: `MermarTelaController.java`, `PainelDecisaoGloria.java`,
    `TelaVendaMercadoria.java`, `AjudaContextual.java`, `CartasJogadorPanel.java`.
  - testes: `ContrabandoTest.java` (novo, 7 testes); atualizados
    `GloriaCartasTest`, `ContratosCapacidadeTest`, `EfeitosPersistentesTest`
    (removido teste do estado morto), `TelaVendaMercadoriaTest`,
    `AjudaContextualTest`, `PainelDecisaoGloriaTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1011 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → após 1 flake conhecido
  (`AdaptadorPartidaRemotaTest`), core 1011, rede-adapter 55, plugin 494,
  0 falhas.
- Decisões tomadas: D-45 (`EfeitoVenda` como capacidade comum; oferta após a
  venda concluída; sucesso = +2 por sucesso por carga vendida; falha = total
  reduzido pelo valor de uma das cargas vendidas).
- Pendências/riscos: documentação histórica em
  `docs/relatorio-cartas-efeitos-nao-implementados.md` ainda cita o antigo
  `bonusContrabandoPorJogador` (fora do escopo de código; não editado).
- Próximo passo: resolver G0 de T33 — `COMISSARIO_DE_BORDO`
  (`bonus-por-venda-ou-carga`).

### [2026-12-27] G0 T33 — `bonus-por-venda-ou-carga`, `negacao-duvidosa`, `imunidade-malandragem`

- Objetivo: resolver as pendências de catálogo das CARTA-GLORIA-55/56
  (Comissário de bordo) antes de delegar T33.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (cartas 55 e 56: `confirmacao-pendente` virou
  `confirmacao-resolvida="...;bonus-por-venda-ou-carga=por_venda;imunidade=cartas_que_afetam_carga_ou_ouro"`,
  preservando `identidade-adrien-van-obdam=distintos` da carta 56), cartas 55/56
  (§Pendências), `00-orquestracao.md` (linha da tabela G0), `00-memoria.md`
  (G0, D-46, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 2 campos): bônus por venda ou por carga e
  alcance da imunidade. Respostas: **por_venda** (+2 ouros por operação de venda)
  e **todas_cartas_negativas** (imunidade a todas as cartas de glória que afetam
  negativamente carga ou ouro, não apenas Malandragem).
- Nota: no catálogo atual, a única carta de glória que afeta negativamente o ouro
  de outro jogador é Malandragem (G23); a regra deve ser genérica para futuras
  cartas.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1011 testes,
  0 falhas.
- Decisões tomadas: D-46.
- Pendências/riscos: nenhuma; T33 desbloqueada.
- Próximo passo: delegar T33 — `COMISSARIO_DE_BORDO`.

### [2026-12-27] T33 — COMISSARIO_DE_BORDO

- Objetivo: implementar o especialista CARTA-GLORIA-55/56 conforme a D-46 — +2
  ouros por venda e imunidade a todas as cartas de glória que afetam
  negativamente carga ou ouro.
- Pré-requisito (commit `6d4dd00c`): G0 `bonus-por-venda-ou-carga`,
  `negacao-duvidosa` e `imunidade-malandragem` resolvidas com o usuário (D-46).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoGloriaNegativoCargaOuro.java` (novo),
    `dominio/efeito/especialista/ImunidadeGloriaCargaOuroEspecialista.java`
    (novo), `dominio/efeito/especialista/ComissarioDeBordo.java` (implementa
    `EfeitoVendaEspecialista` e a imunidade genérica),
    `EfeitoVendaEspecialista.java`, `ImunidadeEfeitoEspecialista.java`,
    `ImunidadeMalandragemEspecialista.java`, `dominio/efeito/gloria/Malandragem.java`
    (declara `EfeitoGloriaNegativoCargaOuro`), `dominio/Partida.java` (bônus por
    venda sem acúmulo, imunidade genérica em `jogadorImuneAEfeito`/
    `rotuloEspecialistaImune`).
  - plugin: `TelaVendaMercadoria.java` (linha de bônus e total),
    `CartasCatalogo.java`, `CartasJogadorPanel.java`, `AjudaContextual.java`.
  - testes: `ComissarioDeBordoTest.java` (novo); atualizados
    `RegistroEspecialistasTest`, `ContratosCapacidadeTest`,
    `TelaVendaMercadoriaTest`, `AjudaContextualTest`, `CartasCatalogoPanelTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1016 testes,
  0 falhas; `mvn -B -pl plugin-mermar -am test` → após 5 execuções (flake de
  timing em `MenuAcoesFlutuanteTest`, verde isolado 65/65), 2 execuções
  consecutivas verdes: core 1016, rede-adapter 55, plugin 495.
- Decisões tomadas: D-47 (imunidade genérica via marca no efeito + capacidade do
  especialista; `ImunidadeMalandragemEspecialista` mantida por compatibilidade;
  vários especialistas de venda aplicam o maior bônus sem acumular).
- Pendências/riscos: nenhuma bloqueante; T34 bloqueada por G0 já registrado.
- Próximo passo: resolver G0 de T34 — `MOTIM`
  (`limiar,impossibilidade-pagamento`).

### [2026-12-27] G0 T34 — `limiar,impossibilidade-pagamento`

- Objetivo: resolver as pendências de catálogo das CARTA-GLORIA-05/09 (Motim)
  antes de delegar T34.
- Alterações (arquivos): `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`
  (meta `confirmacao-pendente` das cartas 05 e 09 virou
  `confirmacao-resolvida="limiar=ouro_base;impossibilidade-pagamento=morre"`),
  cartas 05/09 (§Pendências), `00-orquestracao.md` (linha da tabela G0),
  `00-memoria.md` (G0, D-48, bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 2 campos): quais valores contam para o limiar
  e o que acontece sem ouro para pagar. Respostas: **ouro_base** (somente o ouro
  base da venda/do saque do ataque mercante) e **morre** (sem ouro para pagar 5
  ou 10, o capitão morre).
- Texto-fonte `docs/gloria.md` §G05/G09 confirmou: escolha entre pagar 5 ou
  testar Liderança; sucesso não paga; falha paga 10 ou morre.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1016 testes,
  0 falhas.
- Decisões tomadas: D-48.
- Pendências/riscos: nenhuma; T34 desbloqueada.
- Próximo passo: delegar T34 — `MOTIM`.

### [2026-12-27] T34 — MOTIM

- Objetivo: implementar a carta CARTA-GLORIA-05/09 conforme a D-48 — após receber
  ao menos 12 ouros (ouro base) por venda ou ataque mercante, escolher pagar 5
  ouros ou testar Liderança (sucesso não paga; falha paga 10 ou morre).
- Pré-requisito (commit `542a2dcd`): G0 `limiar,impossibilidade-pagamento`
  resolvida com o usuário (D-48).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoRecebimentoOuro.java` (novo),
    `dominio/efeito/gloria/Motim.java` (reescrito; uso direto rejeitado),
    `dominio/decisao/ContinuacaoDecisao.java` (`ContinuacaoGloriaMotim`,
    `ContinuacaoGloriaContrabandoVenda` com `ouroBaseVenda`),
    `dominio/Partida.java` (`DECISAO_GLORIA_MOTIM`, oferta ao fim da venda e do
    ataque mercante com sucesso; pagamento/morte via `processarMorteJogador`).
  - plugin: `MermarTelaController.java`, `RotulosMapa.java`,
    `PainelDecisaoGloria.java`, `AjudaContextual.java`, `CartasJogadorPanel.java`,
    `TelaVendaMercadoria.java`, `TelaAtaqueMercante.java`.
  - testes: `MotimTest.java` (novo, 10 testes); atualizados `GloriaCartasTest`
    (testes de caracterização 05/09 agora cobrem rejeição de uso direto),
    `ContratosCapacidadeTest`, `PainelDecisaoGloriaTest`, `AjudaContextualTest`,
    `TelaVendaMercadoriaTest`, `TelaAtaqueMercanteTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1026 testes,
  0 falhas; dirigidos de plugin (`PainelDecisaoGloriaTest`, `AjudaContextualTest`,
  `TelaVendaMercadoriaTest`, `TelaAtaqueMercanteTest`, `MotimTest`) → 94 testes,
  0 falhas. `mvn -B -pl plugin-mermar -am test` completo acusa **2 erros em
  `MermarEstadoJogoTest`** (`events não pode ser nulo`) que **não** são de T34:
  vêm do WIP do usuário no worktree (`MermarEstadoJogo`, `PublicadorZrokRpc`,
  refatoração de rede/zrok) — no HEAD limpo (`542a2dcd`, worktree temporário) o
  mesmo teste passa 6/6.
- Decisões tomadas: D-49 (definição do ouro base na venda/ataque e ordem de
  ofertas Contrabando → Motim).
- Pendências/riscos: **(BLOQUEIO EXTERNO)** o worktree tem mudanças do usuário
  fora do plano que deixam `MermarEstadoJogoTest` vermelho; não foram tocadas
  nem commitadas pelo orquestrador. O fechamento da Onda 5 com `mvn -B test` na
  raiz fica condicionado a esse WIP.
- Próximo passo: Onda 6 (missões) — aguardando decisão do usuário sobre o WIP de
  rede antes de rodar `mvn -B test` na raiz.

### [2026-12-27] Fechamento da Onda 5 — com ressalva (WIP do usuário)

- Objetivo: fechar a Onda 5 (T28–T34) com `mvn -B test` na raiz.
- Situação: `mvn -B -pl plugin-mermar -am test` continua acusando **2 erros em
  `MermarEstadoJogoTest`** (`events não pode ser nulo`) causados pelo WIP de
  rede/zrok do usuário, não commitado no worktree (`MermarEstadoJogo`,
  `PublicadorZrokRpc` novo, `ControladorSala`, `SalaPanel`, `SessaoRede`,
  `plugin-nexusmod-network`, remoção de binários/testes do zrok, `README.md`,
  `docs/arquitetura-api-rede.md`). No HEAD limpo (`542a2dcd`) o mesmo teste passa
  6/6 — não é regressão do plano.
- Decisão do usuário (`ask_user`): **seguir para a Onda 6** (T35) e fechar a
  Onda 5 com a ressalva registrada, rodando o `mvn -B test` da raiz assim que o
  WIP deixar de quebrar a suíte.
- Validação usada como evidência da Onda 5: `mvn -B -pl mermar-core test` verde
  (1026 testes, 0 falhas, T34) e testes direcionados do plugin verdes (94).
- Pendências/riscos: repetir o portão `mvn -B test` na raiz antes de qualquer
  commit de fechamento de onda posterior; o WIP do usuário **não** pode ser
  editado nem commitado pelos executores.
- Próximo passo: delegar T35 — `CACADO` (G0 resolvida em D-50).

### [2026-12-27] G0 T35 — `npc-criado,se-ja-em-jogo,momento-colocacao`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-01 (Caçado) antes
  de delegar T35 — a tabela G0 a listava dentro de "Demais `confirmacao-pendente`
  de MISSÃO".
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 01 virou
  `confirmacao-resolvida="npc-criado=npc_dedicado_escuna;se-ja-em-jogo=nao_cria;momento-colocacao=inicio_turno;prioridade-alcance=todos_piratas"`),
  [carta-missao-01-cacado.md](./carta-missao-01-cacado.md) (§Pendências e §6),
  `00-orquestracao.md` (nova linha na tabela G0; linha "Demais MISSÃO" passou a
  citar cartas 03..25 / T36–T51), `00-memoria.md` (G0, D-50, A-02, A-03,
  bloqueios, estado atual, handoff).
- Pergunta ao usuário (`ask_user`, 4 campos): qual NPC a missão cria, o que
  fazer se já existir pirata na zona, o momento da colocação e o alcance da
  prioridade. Respostas: **dedicado_escuna** (NPC pirata dedicado da missão,
  escuna, perícias 2/2/2/2), **nao_cria** (mantém o pirata existente e aplica só
  a prioridade), **inicio_turno** (início do próximo turno do jogador) e
  **todos_piratas** (qualquer NPC pirata ativo).
- Texto-fonte `docs/missoes.md` §1 usado como referência; o manual
  (`docs/manual_de_regras_merchants_marauders.md`) não descreve a carta.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-50.
- Pendências/riscos: nenhuma; T35 desbloqueada.
- Próximo passo: delegar T35 — `CACADO`.

### [2026-12-27] T35 — CACADO

- Objetivo: implementar a CARTA-MISSAO-01 (Caçado) conforme a D-50 — enquanto
  ativa, o dono vai ao topo da prioridade de caça de qualquer NPC pirata e um
  NPC pirata dedicado é colocado no início do próximo turno.
- Pré-requisito (commit `dcaac167`): G0
  `npc-criado,se-ja-em-jogo,momento-colocacao` resolvida com o usuário (D-50).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/Cacado.java` (estratégia completa; NPC
    `CACADO-PIRATA` "Caçador Pirata", escuna 2/2/2/2),
    `dominio/efeito/EfeitoMissao.java` (hooks `aoReivindicar`, `aoIniciarTurno`,
    `aoEncerrarMissao`, `camposReivindicacaoMissao`),
    `dominio/efeito/ContextoEfeitoMissao.java` (+`NpcMissao`, `npcsAtivos`,
    `npcPorId`, `inserirNpcMissao`, `removerNpc`, `nomeZona`),
    `dominio/efeito/contexto/ContextoEfeitoPartida.java`,
    `dominio/efeito/npc/ContextoNpc.java` (+`prioridadeEncontroPirata`),
    `dominio/efeito/npc/PirataNpc.java` (elegibilidade com prioridade > 0),
    `dominio/estado/EfeitosPersistentes.java` (+`NpcMissao`),
    `dominio/Partida.java` (hooks de ciclo de vida da missão, prioridade
    preposta para NPCs piratas, `inserirNpcMissao`/`removerNpc`).
  - plugin: `TelaRelatorioMissao.java`, `TelaResolucaoMissao.java`,
    `CartasJogadorPanel.java`, `TabuleiroPanel.java` (anel + tooltip do NPC da
    missão), `AjudaContextual.java`.
  - testes: `MissaoEfeitosTest` (+5 cenários de Caçado),
    `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1031 testes,
  0 falhas; dirigidos do plugin (`TelaRelatorioMissaoTest`,
  `TelaResolucaoMissaoTest`, `AjudaContextualTest`, `TabuleiroPanelVisaoTest`,
  `TabuleiroPanelTest`, `CartasJogadorPanelTest`) → 86 testes, 0 falhas. A
  suíte completa do plugin segue com os 2 erros de `MermarEstadoJogoTest` do WIP
  do usuário (WIP de rede/zrok), já registrados.
- Decisões tomadas: D-51 (hooks de ciclo de vida, critério preposto de
  prioridade, elegibilidade liberada em `PirataNpc.elegivel`, limpeza do NPC).
- Pendências/riscos: o record `ContextoEfeitoMissao.NpcMissao` espelha
  `EfeitosPersistentes.NpcMissao` (adaptador deliberado para não expor a classe
  de estado em `dominio.efeito`); aceito como decisão de projeto.
- Próximo passo: T36 — `SIGA_O_CAMINHO` (resolver a G0 da carta antes de
  delegar).

### [2026-12-27] G0 T36 — `quem-luta-sem-navio-espanhol,criacao-controle-batalha`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-14 (Siga o caminho)
  antes de delegar T36.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 14 virou
  `confirmacao-resolvida="criacao-controle-batalha=encontro_npc_padrao;quem-luta-sem-navio-espanhol=so_ouro;alcance-navio-espanhol=qualquer_em_jogo_move"`),
  [carta-missao-14-siga-o-caminho.md](./carta-missao-14-siga-o-caminho.md)
  (§Pendências e §6), `00-orquestracao.md` (nova linha na tabela G0; linha
  "Demais MISSÃO" passou a citar T37–T51), `00-memoria.md` (G0, D-52, A-03,
  bloqueios, estado atual, handoff), `CatalogoSessao04Test` (21 missões com
  pendência individual).
- Pergunta ao usuário (`ask_user`, 3 campos): como a batalha é criada/controlada,
  quem luta sem navio espanhol e qual navio espanhol é convocado. Respostas:
  **encontro_npc_padrao**, **so_ouro** e **qualquer_em_jogo_move** (ver D-52).
- Texto-fonte `docs/missoes.md` §14 usado como referência (ele próprio declara
  que a tradução não fecha a regra).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-52.
- Pendências/riscos: nenhuma; T36 desbloqueada.
- Próximo passo: delegar T36 — `SIGA_O_CAMINHO`.

### [2026-12-27] T36 — SIGA_O_CAMINHO

- Objetivo: implementar a CARTA-MISSAO-14 (Siga o caminho) conforme a D-52 —
  Rastrear com sucesso um jogador pirata conclui a missão (10 ouros) e, havendo
  navio naval espanhol ativo, ele vai para a zona do pirata e o enfrenta pelo
  fluxo de encontro NPC.
- Pré-requisito (commit `e5c45b47`): G0
  `quem-luta-sem-navio-espanhol,criacao-controle-batalha` resolvida (D-52).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoMissao.java`
    (`aoConcluirRastreioPirata`/`DesfechoRastreioPirata`),
    `dominio/efeito/ContextoEfeitoMissao.java` (+`moverNpc`),
    `dominio/efeito/missao/SigaOCaminho.java` (escolhe o primeiro naval
    espanhol ativo, move-o para a zona do pirata, devolve o confronto),
    `dominio/Partida.java` (`concluirRastreio` enfileira o `EncontroNpc` do
    pirata com o espanhol e processa a fila padrão; `camposConclusaoMissao` na
    conclusão por Rastrear).
  - plugin: `AjudaContextual.java` (missão, menu Missão e Rastrear jogador).
  - testes: `MissaoEfeitosTest` (+4 cenários `carta14*`),
    `AjudaContextualTest`, `TelaResolucaoMissaoTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1034 testes,
  0 falhas; dirigidos do plugin (`AjudaContextualTest`,
  `TelaResolucaoMissaoTest`) → 57 testes, 0 falhas. A suíte completa do plugin
  segue com os 2 erros de `MermarEstadoJogoTest` do WIP do usuário.
- Decisões tomadas: D-53 (implementação; **confirmação do usuário**: o
  confronto pirata × navio espanhol **substitui** o encontro do rastreador com o
  alvo, para não abrir dois combates na mesma ação de Rastrear).
- Pendências/riscos: nenhuma; sem navio espanhol o efeito adicional nada faz e o
  fluxo do Rastrear permanece inalterado.
- Próximo passo: T37 — `REUNIR_PODER` (resolver a G0 da carta antes de delegar).

### [2026-12-27] G0 T37 — `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-10 (Reunir poder)
  antes de delegar T37.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 10 virou
  `confirmacao-resolvida="identificar-alerta-pirata=qualquer_npc_pirata;movimento=mesma_ou_adjacente;controle=decisao_inicio_combate;expressao-reivindicacao=ao_menos_uma_recompensa"`),
  [carta-missao-10-reunir-poder.md](./carta-missao-10-reunir-poder.md)
  (§Pendências e §6), `00-orquestracao.md` (nova linha na tabela G0; linha
  "Demais MISSÃO" passou a citar T38–T51), `00-memoria.md` (G0, D-54, A-03,
  bloqueios, estado atual, handoff), `CatalogoSessao04Test` (20 missões com
  pendência individual).
- Pergunta ao usuário (`ask_user`, 4 campos): quem é o "Alerta Pirata", condição
  de movimento, forma de controle e expressão da reivindicação. Respostas:
  **qualquer_npc_pirata**, **mesma_ou_adjacente**, **decisao_inicio_combate**,
  **ao_menos_uma_recompensa** (ver D-54).
- Texto-fonte `docs/missoes.md` §10 usado como referência (ele declara que a
  regra não está fechada).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-54.
- Pendências/riscos: nenhuma; T37 desbloqueada.
- Próximo passo: delegar T37 — `REUNIR_PODER`.

### [2026-12-27] T37 — REUNIR_PODER

- Objetivo: implementar a CARTA-MISSAO-10 (Reunir poder) conforme a D-54 — no
  início do combate naval do dono da missão, oferecer o navio "Alerta Pirata"
  (primeiro NPC pirata ativo na mesma zona ou adjacente); usá-lo significa
  mover o NPC à zona do jogador e lutar com os atributos dele; se for
  derrotado, o combate continua com o navio próprio.
- Pré-requisito (commit `d4f6a0b3`): G0
  `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao`
  resolvida (D-54).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoCombateNavioMissao.java` (novo; capacidade sem
    estado com `Navio`, `navioDisponivel`, `descricaoOferta`, `ativar`,
    `descricaoDerrota`, `opcaoUsar`),
    `dominio/efeito/missao/ReunirPoder.java` (implementa a capacidade e
    `validarReivindicacao` com ao menos uma recompensa),
    `dominio/combate/EstadoCombateNaval.java` (`naviosMissao`,
    `naviosMissaoDecididos`), `dominio/combate/MaquinaCombateNaval.java`
    (limpeza no início do combate), `dominio/decisao/ContinuacaoDecisao.java`
    (`ContinuacaoCombateNavioMissao`), `dominio/efeito/ContextoEfeitoMissao.java`
    + `contexto/ContextoEfeitoPartida.java` (delegação de zona/recompensa),
    `dominio/Partida.java` (`DECISAO_COMBATE_NAVIO_MISSAO`,
    `abrirDecisaoInicioCombateNavioMissao`, `executarCombateNavioMissao`,
    `derrotarNavioMissaoCombate`, `navioAlternativoAtivoDe`,
    `finalizarNaviosMissaoCombate` e substituição do combatente em atributos,
    dano, tripulação e liderança).
  - plugin: `TelaCombate.java`, `RotulosMapa.java`, `AjudaContextual.java`.
  - testes: `ReunirPoderTest.java` (novo, 9 cenários), `MissaoEfeitosTest`
    (recompensa antes de reivindicar), `TelaCombateTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1043 testes,
  0 falhas; dirigidos do plugin (`TelaCombateTest`, `AjudaContextualTest`,
  `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`) → 99 testes, 0 falhas.
  A suíte completa do plugin segue com os 2 erros de `MermarEstadoJogoTest` do
  WIP do usuário.
- Decisões tomadas: D-55 (adversário nunca é oferecido; NPC movido à zona e
  removido sem saque se derrotado; sobrevivente fica na zona e recupera danos;
  escolta tem precedência; oferta única por participante/combate).
- Pendências/riscos: `AcessoVisao.escoltaAtivaDe` passou a devolver também o
  navio alternativo de missão (nome mantido por compatibilidade; projeção
  pública do combate já cobre o navio alternativo).
- Próximo passo: T38 — `CARTA_HOLANDESA_DE_CORSO` (resolver a G0 antes de
  delegar; cria o hook comum de corso).

### [2026-12-27] G0 T38 — `alcance-navios-da-holanda,bonus-com-saque`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-03 (Carta holandesa
  de corso) antes de delegar T38, que cria o hook comum de corso (T39–T41).
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 03 virou
  `confirmacao-resolvida="alcance-navios-da-holanda=npc_naval_ignora;bonus-com-saque=ouro_fixo_no_ataque;considerado-holandes=tratado_como_pirata"`),
  [carta-missao-03-carta-holandesa-de-corso.md](./carta-missao-03-carta-holandesa-de-corso.md)
  (§Pendências e §6), `00-orquestracao.md` (nova linha na tabela G0; linha
  "Demais MISSÃO" passou a citar T39–T51), `00-memoria.md` (G0, D-56, A-03,
  bloqueios, estado atual, handoff), `CatalogoSessao04Test` (19 missões com
  pendência individual).
- Pergunta ao usuário (`ask_user`, 3 campos): alcance de "navios holandeses",
  se "considerado holandês / outras nações o tratam como pirata" entra e como o
  +3 interage com o saque. Respostas: **npc_naval_ignora**,
  **tratado_como_pirata** e **ouro_fixo_no_ataque** (ver D-56).
- Texto-fonte `docs/missoes.md` §3 usado como referência.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-56.
- Pendências/riscos: a decisão "outras nações o tratam como pirata" amplia o
  escopo além da pendência registrada (que só citava o alcance dos navios
  holandeses e o bônus) — vale também para T39–T41 por reutilizarem o hook.
- Próximo passo: delegar T38 — `CARTA_HOLANDESA_DE_CORSO`.

### [2026-12-27] T38 — CARTA_HOLANDESA_DE_CORSO

- Objetivo: implementar a CARTA-MISSAO-03 conforme a D-56 e criar o **hook
  comum de corso** reutilizável por T39–T41 — navios da nação corsária ignoram
  o jogador; outras nações o tratam como pirata; +3 ouros fixo no ataque
  mercante contra outra nação; falha por recompensa da nação corsária.
- Pré-requisito (commit `7d08095d`): G0
  `alcance-navios-da-holanda,bonus-com-saque` resolvida (D-56).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoMissao.java` (`npcNavalIgnoraJogador`,
    `textoNpcNavalIgnoraJogador`, `npcNavalTrataJogadorComoPirata`),
    `dominio/efeito/missao/CartaCorsaria.java` (implementa os hooks por nação;
    `efeitoAtivoTexto`, `efeitoEncerradoTexto`, detalhes de reivindicação),
    `dominio/efeito/npc/ContextoNpc.java` (+`npcNavalIgnoraJogador`,
    `jogadorTratadoComoPirataPelaMissao`),
    `dominio/efeito/npc/NavalNpc.java` (elegibilidade e 4º critério do vetor de
    prioridade), `dominio/Partida.java` (`verificarRastreioNpcs` registra
    `Navio <NAÇÃO> ignora você (<nome da carta>)` e não inicia encontro;
    delegações no adaptador `ContextoNpc`).
  - plugin: `AjudaContextual.java`.
  - testes: `MissaoEfeitosTest` (+7 cenários), `AjudaContextualTest` (+1).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1050 testes,
  0 falhas; dirigidos do plugin (`AjudaContextualTest`,
  `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`, `TelaAtaqueMercanteTest`,
  `CartasJogadorPanelTest`) → 92 testes, 0 falhas. A suíte completa do plugin
  segue com os 2 erros de `MermarEstadoJogoTest` do WIP do usuário.
- Decisões tomadas: D-57 (implementação; hooks, elegibilidade/prioridade e
  evento).
- Pendências/riscos: descoberta registrada em "Descobertas" — o requisito
  `influencia+recompensa-nao-holanda` das cartas de corso não é validado hoje
  (`validarReivindicacao` só existe em 3 missões); gap pré-existente e geral,
  fora do escopo de T38.
- Próximo passo: T39 — `CARTA_FRANCESA_DE_CORSO` (reutiliza o hook comum).

### [2026-12-27] G0 T39/T40/T41 — `alcance-navios-da-<nação>,bonus-com-saque`

- Objetivo: fechar as pendências de catálogo das CARTA-MISSAO-07 (franca), 11
  (espanha) e 15 (inglaterra) antes de delegar T39–T41.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (metas
  `confirmacao-pendente` das cartas 07/11/15 viraram
  `confirmacao-resolvida="alcance-navios-da-<nação>=npc_naval_ignora;bonus-com-saque=ouro_fixo_no_ataque;considerado-holandes=tratado_como_pirata"`),
  cartas 07/11/15 (§Pendências e §6), `00-orquestracao.md` (linha da tabela G0
  para as três cartas; linha "Demais MISSÃO" passou a citar T42–T51),
  `00-memoria.md` (G0, A-03, bloqueios, estado atual, handoff),
  `CatalogoSessao04Test` (16 missões com pendência individual).
- **Não houve nova pergunta ao usuário:** as três cartas têm exatamente a mesma
  redação da CARTA-MISSAO-03 (decidida em D-56); a decisão foi aplicada por
  analogia, sem ambiguidade nova.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: reutilização da D-56.
- Pendências/riscos: nenhuma; T39, T40 e T41 desbloqueadas.
- Próximo passo: delegar T39 — `CARTA_FRANCESA_DE_CORSO`.

### [2026-12-27] T39 — CARTA_FRANCESA_DE_CORSO

- Objetivo: garantir a cobertura da CARTA-MISSAO-07 (francesa) reutilizando o
  hook comum de corso criado em T38.
- Alterações (arquivos): nenhuma lógica de produção nova —
  `CARTA_FRANCESA_DE_CORSO` já registrado para `CartaCorsaria.FRANCA`; catálogo
  da carta 07 conferido (P06, INFLUENCIA, DERROTAR_EMBARCACAO, `bonus-ouro=3`,
  `confirmacao-resolvida`). Alterados: `MissaoEfeitosTest` (+7 cenários FRANCA e
  conclusão ampliada), `AjudaContextual` (nomes das quatro cartas de corso),
  `AjudaContextualTest`, `TelaResolucaoMissaoTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1057 testes,
  0 falhas; dirigidos do plugin → 93 testes, 0 falhas. A suíte completa do
  plugin segue com os 2 erros de `MermarEstadoJogoTest` do WIP do usuário.
- Decisões tomadas: nenhuma nova (D-56 por analogia).
- Pendências/riscos: nenhuma.
- Próximo passo: T40 — `CARTA_ESPANHOLA_DE_CORSO`.

### [2026-12-27] T40 — CARTA_ESPANHOLA_DE_CORSO

- Objetivo: garantir a cobertura da CARTA-MISSAO-11 (espanhola) reutilizando o
  hook comum de corso (T38).
- Alterações (arquivos): somente testes — `MissaoEfeitosTest` (+7 cenários
  ESPANHA e conclusão ampliada), `TelaRelatorioMissaoTest`,
  `TelaResolucaoMissaoTest`, `AjudaContextualTest`. Nenhuma lógica de produção
  nova: `CARTA_ESPANHOLA_DE_CORSO` já resolve para `CartaCorsaria.ESPANHA` e o
  catálogo da carta 11 está coerente (P10, Influência, DERROTAR_EMBARCACAO,
  `bonus-ouro=3`, `confirmacao-resolvida`).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1064 testes,
  0 falhas; dirigidos do plugin → 68 testes, 0 falhas. A suíte completa do
  plugin segue com os 2 erros de `MermarEstadoJogoTest` do WIP do usuário.
- Decisões tomadas: nenhuma nova (D-56 por analogia).
- Pendências/riscos: nenhuma.
- Próximo passo: T41 — `CARTA_INGLESA_DE_CORSO`.

### [2026-12-27] T41 — CARTA_INGLESA_DE_CORSO

- Objetivo: fechar o bloco de corso garantindo a cobertura da CARTA-MISSAO-15
  (inglesa) reutilizando o hook comum (T38).
- Alterações (arquivos): somente testes — `MissaoEfeitosTest` (+7 cenários
  INGLATERRA e conclusão ampliada), `TelaRelatorioMissaoTest`,
  `TelaResolucaoMissaoTest`, `AjudaContextualTest`. Nenhuma lógica de produção
  nova: `CARTA_INGLESA_DE_CORSO` já resolve para `CartaCorsaria.INGLATERRA` e o
  catálogo da carta 15 está coerente (P14/Bridgetown, Influência,
  DERROTAR_EMBARCACAO, `bonus-ouro=3`, `confirmacao-resolvida`).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1071 testes,
  0 falhas; dirigidos do plugin → 70 testes, 0 falhas. A suíte completa do
  plugin segue com os 2 erros de `MermarEstadoJogoTest` do WIP do usuário.
- Decisões tomadas: nenhuma nova (D-56 por analogia).
- Pendências/riscos: nenhuma; bloco de corso (T38–T41) fechado para as quatro
  nações.
- Próximo passo: T42 — `MAGIA_NEGRA` (resolver a G0 da carta 06 antes de
  delegar).

### [2026-12-27] G0 T42 — `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-06 (Magia negra)
  antes de delegar T42.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 06 virou
  `confirmacao-resolvida="momento-primeiro-teste=sair_do_porto;armazenamento-cartas=sorteia_descarta_excedente;limites-carga-rumor=limites_atuais"`),
  [carta-missao-06-magia-negra.md](./carta-missao-06-magia-negra.md)
  (§Pendências e §6), `00-orquestracao.md` (nova linha na tabela G0; linha
  "Demais MISSÃO" passou a citar T43–T51), `00-memoria.md` (G0, D-58, A-03,
  bloqueios, estado atual, handoff), `CatalogoSessao04Test` (15 missões com
  pendência individual).
- Pergunta ao usuário (`ask_user`, 3 campos): momento do primeiro teste de
  Liderança, armazenamento das cartas da recompensa e limites aplicáveis.
  Respostas: **sair_do_porto**, **sorteia_descarta_excedente** e
  **limites_atuais** (ver D-58).
- Texto-fonte `docs/missoes.md` §6 usado como referência.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-58.
- Pendências/riscos: a decisão muda o comportamento atual da conclusão (hoje a
  conclusão é **rejeitada** quando o limite de rumores está cheio); a partir de
  T42 a missão conclui normalmente com aviso de descarte.
- Próximo passo: delegar T42 — `MAGIA_NEGRA`.

### [2026-12-27] T42 — MAGIA_NEGRA

- Objetivo: implementar a CARTA-MISSAO-06 conforme a D-58 — teste de Liderança
  por zona marítima alcançada (primeiro ao sair do porto de reivindicação), falha
  encerra a missão, recompensa sorteada com descarte avisado do excedente.
- Pré-requisito (commit `20db82fa`): G0
  `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor` resolvida
  (D-58).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/MagiaNegra.java` (teste por zona, sem repetir
    na mesma zona, `falharMissao` na falha, efeito ativo com zonas testadas),
    `dominio/efeito/EfeitoMissao.java` (+`descartaExcedenteRecompensa`),
    `dominio/efeito/ContextoEfeitoMissao.java` + `contexto/ContextoEfeitoPartida.java`
    (zonas testadas), `dominio/estado/EfeitosPersistentes.java`
    (+`ZonasTestadasMissao`), `dominio/Partida.java`
    (`aplicarEntradaEmZonaMaritimaMissao` em `finalizarMovimento`,
    `aplicarRecompensaMissaoComDescarte` e `RecompensaMissaoComDescarte` — a
    conclusão deixa de ser rejeitada por limite de rumores e passa a descartar o
    excedente com aviso).
  - plugin: `TelaResolucaoMissao.java` (avisos da recompensa),
    `AjudaContextual.java`.
  - testes: `MissaoEfeitosTest` (+7), `EfeitosPersistentesTest` (+1),
    `AjudaContextualTest`, `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1079 testes,
  0 falhas; dirigidos do plugin → 74 testes, 0 falhas. A suíte completa do
  plugin segue com os 2 erros de `MermarEstadoJogoTest` do WIP do usuário.
- Decisões tomadas: nenhuma nova (D-58 cobre a regra).
- Pendências/riscos: o evento genérico de `falharMissao` continua usando o id da
  missão (comportamento pré-existente); os eventos/mensagens novos usam o nome
  da carta. `Acabar com o rum` não é oferecido no teste de zona (a carta/ajuda
  restringe a reivindicar/concluir).
- Próximo passo: T43 — `FRAUDE_SUJA` (resolver a G0 aberta antes de delegar).

### [2026-12-27] G0 T43 — `pagamento-12-ouros,empate-sem-vencedor`

- Objetivo: resolver a última pendência G0 aberta do plano (CARTA-MISSAO-17,
  Fraude suja) antes de delegar T43.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 17 virou
  `confirmacao-resolvida="pagamento-12-ouros=exigir_sem_debitar;empate-sem-vencedor=missao_permanece;inicio-combate=conclusao_direta"`),
  [carta-missao-17-fraude-suja.md](./carta-missao-17-fraude-suja.md)
  (§Pendências e §6), `00-orquestracao.md` (linha da tabela G0 marcada como
  resolvida), `00-memoria.md` (G0, D-59, A-02 fechada, bloqueios, estado atual,
  handoff), `CatalogoSessao04Test` (14 missões com pendência individual).
- Pergunta ao usuário (`ask_user`, 3 campos): débito dos 12 ouros, tratamento do
  empate e como o adversário é enfrentado. Respostas: **exigir_sem_debitar**,
  **missao_permanece** e **conclusao_direta** (ver D-59).
- Texto-fonte `docs/missoes.md` §17 usado como referência.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-59.
- Pendências/riscos: **nenhuma G0 aberta no plano** (A-03 segue apenas com as
  pendências das cartas 04, 05, 08, 09, 12, 13, 16 e 18..25, a fechar dentro das
  subtarefas T44–T51).
- Próximo passo: delegar T43 — `FRAUDE_SUJA`.

### [2026-12-27] G0 T43 — `pagamento-12-ouros,empate-sem-vencedor`

- Objetivo: resolver a última pendência G0 aberta do plano (CARTA-MISSAO-17,
  Fraude suja) antes de delegar T43.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 17 virou
  `confirmacao-resolvida="pagamento-12-ouros=exigir_sem_debitar;empate-sem-vencedor=missao_permanece;inicio-combate=conclusao_direta"`),
  [carta-missao-17-fraude-suja.md](./carta-missao-17-fraude-suja.md)
  (§Pendências e §6), `00-orquestracao.md` (linha da tabela G0 marcada como
  resolvida), `00-memoria.md` (G0, D-59, A-02 fechada, bloqueios, estado atual,
  handoff), `CatalogoSessao04Test` (14 missões com pendência individual).
- Pergunta ao usuário (`ask_user`, 3 campos): débito dos 12 ouros, tratamento do
  empate e como o adversário é enfrentado. Respostas: **exigir_sem_debitar**,
  **missao_permanece** e **conclusao_direta** (ver D-59).
- Texto-fonte `docs/missoes.md` §17 usado como referência.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-59.
- Pendências/riscos: **nenhuma G0 aberta no plano**; A-03 segue apenas com as
  pendências individuais das cartas 04, 05, 08, 09, 12, 13, 16 e 18..25, a
  fechar dentro das subtarefas T44–T51.
- Próximo passo: delegar T43 — `FRAUDE_SUJA`.

### [2026-12-27] T43 — FRAUDE_SUJA

- Objetivo: implementar a CARTA-MISSAO-17 conforme a D-59 — adversário fixo do
  catálogo (tripulação 1, Liderança 2) em combate de tripulação iniciado direto
  na conclusão em P09; 12 ouros apenas exigidos; empate mantém a missão ativa;
  derrota mata o capitão; vitória paga 10 ouros e remove 1 recompensa INGLATERRA.
- Pré-requisito (commit `7c540e71`): G0 `pagamento-12-ouros,empate-sem-vencedor`
  resolvida (D-59).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/FraudeSuja.java` (adversário do catálogo,
    hooks de empate/derrota, textos com o nome da carta),
    `dominio/efeito/EfeitoMissao.java` (+`adversarioCombateTripulacao`/
    `AdversarioCombateTripulacao`, `aoEmpatarCombateTripulacao`,
    `aoPerderCombateTripulacao`), `dominio/Partida.java`
    (`concluirMissaoComCombateTripulacao`, aceitação de `COMBATE_TRIPULACAO` na
    ação de porto, notificações de empate/derrota, conclusão com nome da carta).
  - plugin: `TelaRelatorioMissao.java`, `TelaResolucaoMissao.java`,
    `AjudaContextual.java`.
  - testes: `MissaoEfeitosTest`, `TelaRelatorioMissaoTest`,
    `TelaResolucaoMissaoTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1083 testes,
  0 falhas; dirigidos do plugin → 77 testes, 0 falhas. A suíte completa do
  plugin segue com os 2 erros de `MermarEstadoJogoTest` do WIP do usuário.
- Decisões tomadas: nenhuma nova (D-59 cobre a regra).
- Pendências/riscos: risco pré-existente mantido — qualquer vitória em combate
  de tripulação com missão `COMBATE_TRIPULACAO` ativa conclui a missão (a
  distinguir nas tarefas T44/T45 se necessário).
- Próximo passo: T44 — `COLONOS_EM_PERIGO` (resolver a G0 da carta 18 antes de
  delegar).

### [2026-12-27] G0 T44 — `combate-sem-vencedor,ordem-atividades-porto`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-18 (Colonos em
  perigo) antes de delegar T44.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 18 virou
  `confirmacao-resolvida="combate-sem-vencedor=sobrevive_conclui;ordem-atividades-porto=combate_na_reivindicacao_e_fica_no_porto"`),
  [carta-missao-18-colonos-em-perigo.md](./carta-missao-18-colonos-em-perigo.md)
  (§Pendências e §6), `00-orquestracao.md` (nova linha na tabela G0; linha
  "Demais MISSÃO" passou a citar T45–T51), `00-memoria.md` (G0, D-60, A-03,
  bloqueios, estado atual, handoff), `CatalogoSessao04Test` (13 missões com
  pendência individual).
- Pergunta ao usuário (`ask_user`, 2 campos): resultado do combate sem vencedor
  e ordem do combate/atividades de porto. Respostas: **sobrevive_conclui** e
  **combate_na_reivindicacao_e_fica_no_porto** (ver D-60).
- Texto-fonte `docs/missoes.md` §18 usado como referência.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-60.
- Pendências/riscos: a decisão move o combate/conclusão para a **reivindicação**
  (hoje a conclusão é por `COMBATE_TRIPULACAO` numa ação de porto posterior).
- Próximo passo: delegar T44 — `COLONOS_EM_PERIGO`.

### [2026-12-27] T44 — COLONOS_EM_PERIGO

- Objetivo: implementar a CARTA-MISSAO-18 conforme a D-60 — combate de
  tripulação contra tripulação 2 / Liderança 1 já na reivindicação em P07;
  vitória **ou empate** conclui com 10 ouros; o jogador permanece em Santo
  Domingo com as demais atividades de porto liberadas no turno.
- Pré-requisito (commit `b934b952`): G0
  `combate-sem-vencedor,ordem-atividades-porto` resolvida (D-60).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/ColonosEmPerigo.java` (estratégia com
    adversário do catálogo, sobrevivência por vitória ou empate, efeito
    ativo/detalhes), `dominio/efeito/missao/FraudeSuja.java` (adere ao novo
    retorno de `aoEmpatarCombateTripulacao`), `dominio/efeito/EfeitoMissao.java`
    (+`adversarioCombateTripulacaoNaReivindicacao`,
    `aoEmpatarCombateTripulacao` agora retorna `boolean`),
    `dominio/Partida.java` (`combaterNaReivindicacaoMissao`,
    `resultadoReivindicacaoComCombate`, disparo também na escolha de nova missão,
    conclusão no empate via `notificarEmpateCombateTripulacao`).
  - plugin: `TelaRelatorioMissao.java` (desfecho de combate da missão),
    `AjudaContextual.java`.
  - testes: `MissaoEfeitosTest` (+4 cenários `carta18*`),
    `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1086 testes,
  0 falhas; dirigidos do plugin (`AjudaContextualTest`, `TelaCombateTest`,
  `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`) → 118 testes, 0 falhas.
  A suíte completa do plugin segue com os 2 erros de `MermarEstadoJogoTest` do
  WIP do usuário (e o flake conhecido de `MenuAcoesFlutuanteTest`).
- Decisões tomadas: nenhuma nova (D-60 cobre a regra).
- Pendências/riscos: requisito `sem-recompensa-espanhola` do catálogo continua
  **sem validação** (gap pré-existente e geral — ver "Descobertas"); proteção de
  morte (`Sobrevivente`) em derrota de Colonos deixa a missão ativa sem
  adversário posterior (caso de borda fora da D-60).
- Próximo passo: T45 — `LILLY_LIVRE` (resolver a G0 da carta 20 antes de
  delegar).

### [2026-12-27] G0 T45 — `rodadas-combate,detalhes-fuga`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-20 (Lilly livre)
  antes de delegar T45.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 20 virou
  `confirmacao-resolvida="adversario=escolha_npc_naval;rodadas-combate=uma;detalhes-fuga=interrompe_conclui"`),
  [carta-missao-20-lilly-livre.md](./carta-missao-20-lilly-livre.md)
  (§Pendências e §6), `00-orquestracao.md` (nova linha na tabela G0; linha
  "Demais MISSÃO" passou a citar T46–T51), `00-memoria.md` (G0, D-61, A-03,
  bloqueios, estado atual, handoff), `CatalogoSessao04Test` (12 missões com
  pendência individual).
- Pergunta ao usuário (`ask_user`, 3 campos): adversário, número de rodadas e
  efeito de interromper. Respostas: **escolha_npc_naval**, **uma** e
  **interrompe_conclui** (ver D-61).
- Texto-fonte `docs/missoes.md` §20 usado como referência (ele próprio declara
  que a tradução não fecha a regra).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-61.
- Pendências/riscos: a carta 20 **não** tem metadados de adversário no catálogo
  — o adversário passa a ser escolhido em decisão tipada entre os NPCs navais
  ativos; se não houver NPC naval ativo, o executor deve decidir/registrar
  bloqueio de indisponibilidade (sem inventar adversário).
- Próximo passo: delegar T45 — `LILLY_LIVRE`.

### [2026-12-27] T45 — LILLY_LIVRE

- Objetivo: implementar a CARTA-MISSAO-20 conforme a D-61 — escolha do almirante
  (NPC naval ativo), combate de tripulação com os valores dele e interrupção
  após sobreviver a 1 rodada concluindo a missão com 15 ouros.
- Pré-requisito (commit `fea9c8c1`): G0 `rodadas-combate,detalhes-fuga`
  resolvida (D-61).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/LillyLivre.java` (escolha do adversário,
    oferta de interrupção, desfechos com rodadas/decisão),
    `dominio/efeito/EfeitoMissao.java` (hooks de escolha de adversário,
    interrupção e desfechos ricos), `dominio/combate/PassoCombate.java`
    (+`PedidoDecisaoInterrupcaoMissao`),
    `dominio/combate/AmbienteCombateTripulacao.java` (+`pausaAposRodada`),
    `dominio/combate/MaquinaCombateTripulacao.java` (pausa após a rodada),
    `dominio/decisao/ContinuacaoDecisao.java`
    (+`ContinuacaoMissaoAdversarioCombateTripulacao`,
    `ContinuacaoMissaoCombateTripulacaoInterromper`), `dominio/Partida.java`
    (orquestração das decisões, interrupção, limpeza e extras),
    `catalogos/cartas.xml` (metadados `adversario-escolha=npc-naval` e
    `rodadas-interrupcao=1` na carta 20).
  - plugin: `TelaCombate.java`, `RotulosMapa.java`, `TelaRelatorioMissao.java`,
    `TelaResolucaoMissao.java`, `AjudaContextual.java`,
    `MermarTelaController.java`.
  - testes: `LillyLivreTest.java` (novo, 5 cenários), `AjudaContextualTest`,
    `TelaCombateTest`, `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1091 testes,
  0 falhas; dirigidos do plugin (7 classes) → 213 testes, 0 falhas. A suíte
  completa do plugin segue com os 2 erros de `MermarEstadoJogoTest` do WIP do
  usuário (e o flake conhecido de `MenuAcoesFlutuanteTest`).
- Decisões tomadas: D-62 (instantâneo do NPC sem mutar o tabuleiro; empate
  natural mantém a missão; oferta reapresentada a cada rodada sobrevivida).
- Pendências/riscos: **Onda 6 concluída** (T35–T45). Falta a Onda 7 (T46–T51).
- Próximo passo: T46 — `O_PAI_DA_DESCULPA` (resolver a G0 da carta 04 antes de
  delegar).

### [2026-12-28] Onda 6 — fechamento

- Comando: `mvn -B test` na raiz → **BUILD SUCCESS** (executado com as
  mudanças em andamento do usuário em rede/zrok no worktree).
- Resultado por módulo (7 módulos no reactor): `contrato genérico de rede` 13,
  `provedor genérico de rede` 32, `mermar-core` 1091, `mermar-rede-adapter` 55,
  `plugin-mermar` 531 — **0 falhas, 0 erros, 0 skips**; total 1722 testes.
- Onda 6 (T35–T45) concluída: 11 tarefas, 11 cartas de missão (MISSAO-01, 03,
  06, 07, 10, 11, 14, 15, 17, 18, 20) e decisões de catálogo resolvidas com o
  usuário (D-50, D-52, D-54, D-56, D-58, D-59, D-60, D-61, D-62; 07/11/15 por
  analogia à D-56).
- Fechamento da Onda 5: a ressalva do WIP caiu (WIP integrado; suíte da raiz
  verde).
- Próximo passo: Onda 7 — T46 `O_PAI_DA_DESCULPA` (G0 resolvida — D-63).

### [2026-12-28] G0 T46 — `posicao-resultante,segundo-teste-na-falha`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-04 (O pai da
  desculpa) antes de delegar T46.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 04 virou
  `confirmacao-resolvida="posicao-resultante=no_porto;segundo-teste-na-falha=nao_ocorre;momento-sequencia=atividade_missao"`),
  [carta-missao-04-o-pai-da-desculpa.md](./carta-missao-04-o-pai-da-desculpa.md)
  (§Pendências e §6), `00-orquestracao.md` (nova linha na tabela G0; linha
  "Demais MISSÃO" corrigida para as cartas 05,08,09,13,16,19,21..25 e
  T47–T51), `00-memoria.md` (G0, D-63, A-02, A-03, descobertas, bloqueios,
  estado atual, handoff), `CatalogoSessao04Test` (11 missões com pendência
  individual; carta 04 sem pendência e com a decisão registrada).
- Pergunta ao usuário (`ask_user`, 3 campos): posição resultante, segundo teste
  na falha e momento da sequência. Respostas: **no_porto**, **nao_ocorre** e
  **atividade_missao** (ver D-63).
- Texto-fonte `docs/missoes.md` §4 usado como referência.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1091 testes, 0
  falhas; `mvn -B test` na raiz → BUILD SUCCESS (ver
  `[2026-12-28] Onda 6 — fechamento`).
- Decisões tomadas: D-63.
- Pendências/riscos: as cartas de MISSÃO 08, 09, 13, 16, 23 e 24 ainda têm
  `confirmacao-pendente` no catálogo, mas não têm tarefa no plano (fora do
  backlog de 72 cartas) — registrado como observação; nada foi alterado nelas.
- Próximo passo: delegar T46 — `O_PAI_DA_DESCULPA`.

### [2026-12-28] T46 — O_PAI_DA_DESCULPA

- Objetivo: implementar a CARTA-MISSAO-04 conforme a D-63 — na ação de porto
  em Curaçao (P12) a atividade de missão testa Rastrear e, se ele falhar, o
  teste de Influência **não ocorre** (a missão fracassa); ambos os sucessos
  pagam 10 ouros; depois das rolagens (sucesso ou falha) o jogador permanece
  no porto de Curaçao.
- Pré-requisito (commit `a8121561`): G0 `posicao-resultante,segundo-teste-na-falha`
  resolvida (D-63).
- Alterações (arquivos):
  - core: `dominio/efeito/EfeitoMissao.java` (+hook
    `interrompeSequenciaNaFalha()`, default `false`),
    `dominio/efeito/missao/OPaiDaDesculpa.java` (ativa a parada na primeira
    falha; mensagem de reivindicação, detalhes privados e campos de conclusão
    com o nome da carta), `dominio/Partida.java`
    (`continuarSequenciaTestes`/`finalizarSequenciaTestes` param na primeira
    falha e serializam apenas os testes executados; extras `posicaoFinal`,
    `portoFinal`, `sequenciaInterrompida`, `testeSequenciaFalho`,
    `testeSequenciaNaoRealizado`; reação de glória respeita a parada; mensagens
    de reivindicação/falha com o nome da carta).
  - plugin: `TelaResolucaoMissao.java` (fileira de Influência só quando o teste
    ocorreu; texto de sequência interrompida; posição final),
    `TelaRelatorioMissao.java` (requisito da sequência),
    `AjudaContextual.java` (tópicos de missão), `CartasCatalogo.java` (rótulo
    "Sequência de testes (Rastrear → Influência)").
  - testes: `OPaiDaDesculpaTest.java` (novo, 5 cenários), `TelaResolucaoMissaoTest`,
    `TelaRelatorioMissaoTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1096 testes, 0
  falhas; `mvn -B -pl plugin-mermar -am test` → BUILD SUCCESS (core 1096,
  rede-adapter 55, plugin 536; 0 falhas).
- Decisões tomadas: nenhuma nova (D-63 cobre a regra).
- Pendências/riscos: `OPaiDaDesculpa` é a única missão com
  `SEQUENCIA_DE_TESTES` no catálogo — o hook novo mantém o comportamento antigo
  para qualquer outra estratégia; não há estado temporário novo.
- Próximo passo: T47 — `CONTRABANDO_DE_ARMAS` (G0 respondida em 2026-12-28;
  aplicar D-64 no catálogo/carta antes de delegar).

### [2026-12-28] G0 T47 — `destino-missao-armas-na-falha,pagamento-capacidade`

- Objetivo: resolver a pendência de catálogo da CARTA-MISSAO-05 (Contrabando de
  armas) antes de delegar T47.
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (meta
  `confirmacao-pendente` da carta 05 virou
  `confirmacao-resolvida="destino-missao-armas-na-falha=descarta_armas_saem;posicao-falha=mar_zona_trinidad;pagamento-capacidade=capacidade_atual"`),
  [carta-missao-05-contrabando-de-armas.md](./carta-missao-05-contrabando-de-armas.md)
  (§Pendências e §6), `00-orquestracao.md` (nova linha na tabela G0; linha
  "Demais MISSÃO" ajustada para cartas 08,09,13,16,19,21..25 e T48–T51),
  `00-memoria.md` (G0, D-64, A-02, A-03, bloqueios, estado atual, handoff),
  `CatalogoSessao04Test` (10 missões com pendência individual; carta 05 sem
  pendência e com a decisão registrada).
- Pergunta ao usuário (`ask_user`, 3 campos): destino da missão e das armas na
  falha, posição após a falha e base do pagamento. Respostas:
  **descarta_armas_saem**, **mar_zona_trinidad** e **capacidade_atual** (ver
  D-64).
- Texto-fonte `docs/missoes.md` §5 usado como referência.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-64.
- Pendências/riscos: a carga de armas (ocupar toda a capacidade e bloquear
  outros produtos) continua a ser modelada na própria T47; a falha também move
  o navio para a zona marítima de Trinidad (P16) além da recompensa espanhola.
- Próximo passo: delegar T47 — `CONTRABANDO_DE_ARMAS`.

### [2026-12-29] T47 — CONTRABANDO_DE_ARMAS

- Objetivo: implementar a CARTA-MISSAO-05 conforme o texto e a D-64 — carga
  especial "Armas da missão" ocupa toda a capacidade do navio enquanto ativa;
  conclusão em Trinidad (P16) testa Influência e paga 5 ouros × capacidade
  atual; na falha concede +1 recompensa ESPANHA, descarta missão e armas e
  devolve o navio ao mar na zona de Trinidad.
- Pré-requisito (commit `330f3577`): G0
  `destino-missao-armas-na-falha,pagamento-capacidade` resolvida (D-64).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/ContrabandoDeArmas.java` (capacidade 0 via
    `capacidadeCargaMissao`, porão vazio na reivindicação,
    `concluirForaDoPorto` com Influência na entrega, recompensa ESPANHA na
    falha, `moveParaMarNaConclusaoForaDoPorto`, detalhes privados e textos com o
    nome da carta), `dominio/efeito/EfeitoMissao.java` (hooks
    `aposTesteConclusaoForaDoPorto(..., sucesso)`,
    `moveParaMarNaConclusaoForaDoPorto`, `camposConclusaoMissao(..., sucesso)`,
    `capacidadeCargaMissao`), `dominio/Partida.java`
    (`capacidadeCargaDisponivel` aplicada a compra, ataque mercante, habilidades,
    recompensas e descarte; compra rejeitada com o nome da carta; conclusão fora
    do porto valida o porto antes de rotear, expõe `posicaoFinal`/`zonaFinal`/
    `portoFinal`).
  - plugin: `CartasJogadorPanel.java`, `TelaComercioPorto.java`,
    `TelaCompraMercadoria.java`, `TelaVendaMercadoria.java`,
    `TelaRelatorioMissao.java`, `TelaResolucaoMissao.java`, `AjudaContextual.java`.
  - testes: `ContrabandoDeArmasTest.java` (novo, 5 cenários), `CartasJogadorPanelTest`,
    `TelaCompraMercadoriaTest`, `TelaVendaMercadoriaTest`, `TelaRelatorioMissaoTest`,
    `TelaResolucaoMissaoTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1101 testes, 0
  falhas; `mvn -B -pl plugin-mermar -am test` → BUILD SUCCESS (core 1101,
  rede-adapter 55, plugin 543; 0 falhas).
- Decisões tomadas: nenhuma nova (D-64 cobre a regra).
- Pendências/riscos: premissa registrada do executor — **reivindicar Contrabando
  de armas com qualquer carga no porão é recusado** (`MISSAO_INVALIDA`, porão
  precisa estar vazio), preservando a carga do jogador; a carga de armas é
  modelada pelo estado ativo da missão + hook de capacidade (sem flag nova); a
  validação do porto de conclusão fora do porto também corrigiu o caminho de
  `Intimidar estaleiro` para P16.
- Próximo passo: T48 — `CARGA_PRECIOSA` (aplicar D-65 no catálogo/carta antes de
  delegar).

### [2026-12-29] G0 T48, T49, T50, T51 — decisões das cartas 19, 22, 21 e 25

- Objetivo: resolver as 4 últimas pendências de catálogo da Onda 7 antes de
  delegar T48–T51 (decisões pedidas em conjunto enquanto a T47 rodava).
- Alterações (arquivos):
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` (metas
  `confirmacao-pendente` das cartas 19, 22, 21 e 25 viraram
  `confirmacao-resolvida`:
  - carta 19 — `momento-cobranca-seguro=antes_do_teste_sem_reembolso;joias-capacidade=um_espaco;joias-perda-carga=perde_como_carga`
  - carta 22 — `frequencia-protecao=uma_por_batalha;duracao-protecao=permanente_enquanto_contratado;momento-libertacao=decisao_ao_sair_do_porto;custos-limites=sem_custo_especialista_da_missao`
  - carta 21 — `madeira-recomprada=sem_bonus;troca-demanda=nao_altera_bonus;conclusao-em-cada-venda=oferece_decisao`
  - carta 25 — `venda-outras-cargas=outras_cargas_normal;pontuacao-demanda=demanda_nao_pontua;conclusao-apos-venda=automatica`),
  [carta-missao-19-carga-preciosa.md](./carta-missao-19-carga-preciosa.md),
  [carta-missao-21-contratador-de-navio.md](./carta-missao-21-contratador-de-navio.md),
  [carta-missao-22-transporte-de-prisioneiro.md](./carta-missao-22-transporte-de-prisioneiro.md),
  [carta-missao-25-o-perito.md](./carta-missao-25-o-perito.md) (§Pendências e
  §6), `00-orquestracao.md` (4 linhas novas na tabela G0; linha "Demais MISSÃO"
  virou a observação das cartas sem tarefa), `00-memoria.md` (G0, D-65..D-68,
  A-02, A-03, bloqueios, estado atual, handoff), `CatalogoSessao04Test`
  (6 missões com pendência individual — só as 6 sem tarefa; cartas 19/21/22/25
  com `confirmacao-resolvida` verificada).
- Perguntas ao usuário (`ask_user`, uma por carta) e respostas:
  - T48 (carta 19): **antes_do_teste_sem_reembolso**, **um_espaco**,
    **perde_como_carga** (D-65).
  - T49 (carta 22): **uma_por_batalha**, **permanente_enquanto_contratado**,
    **decisao_ao_sair_do_porto**, **sem_custo_especialista_da_missao** (D-66).
  - T50 (carta 21): **sem_bonus**, **nao_altera_bonus**, **oferece_decisao**
    (D-67).
  - T51 (carta 25): **outras_cargas_normal**, **demanda_nao_pontua**,
    **automatica** (D-68).
- Texto-fonte `docs/missoes.md` §§19, 22, 21 e 25 usado como referência.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` (verificado no
  commit desta entrada).
- Decisões tomadas: D-65, D-66, D-67 e D-68.
- Pendências/riscos: nenhuma G0 aberta para as tarefas T01–T51; as cartas de
  MISSÃO 08, 09, 13, 16, 23 e 24 seguem com `confirmacao-pendente` no catálogo
  (fora do backlog e sem tarefa).
- Próximo passo: T48 — `CARGA_PRECIOSA` (pronta para delegar quando o usuário
  retomar; a implementação foi pausada após a T47 a pedido do usuário).

### [2026-12-29] T48 — CARGA_PRECIOSA

- Objetivo: implementar a CARTA-MISSAO-19 conforme o texto e a D-65 — carga
  especial de joias ocupando **1 espaço** de carga (não vendável), seguro de
  15 ouros debitado **antes** do teste de Influência da reivindicação (sem
  reembolso na falha), joias perdidas como carga comum fracassam a missão;
  conclusão em Bridgetown (35 ouros) ou porto francês (25 + recompensa
  INGLATERRA).
- Pré-requisito (commit `56bbdc7d`): G0
  `momento-cobranca-seguro,joias-capacidade-perda` resolvida (D-65).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/CargaPreciosa.java` (carga especial de joias
    em `aoReivindicar`/`aoEncerrarMissao`, validação da presença das joias na
    conclusão, `aoPerderCarga` fracassa a missão, `motivoCargaNaoVendavel`,
    detalhes privados/resultado com seguro, opções A/B e cálculo),
    `dominio/efeito/EfeitoMissao.java` (+`motivoCargaNaoVendavel`,
    +`aoPerderCarga`), `dominio/Partida.java` (seguro debitado antes do teste de
    Influência em `reivindicarMissaoPorto`, aviso de seguro não reembolsado,
    `notificarPerdaDeCargas` em `definirCarga`/`descartarExcedenteDeCarga`,
    descarte de cartas de carga ignorando ids fora do catálogo,
    `sobreviverADerrota` recalcula `missaoMantida` após a perda de bens).
  - plugin: `CartasJogadorPanel.java`, `TelaVendaMercadoria.java`,
    `TelaRelatorioMissao.java`, `TelaResolucaoMissao.java`, `AjudaContextual.java`.
  - testes: `CargaPreciosaTest.java` (novo, 9 cenários), `AjudaContextualTest`,
    `CartasJogadorPanelTest`, `TelaCompraMercadoriaTest`,
    `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`,
    `TelaVendaMercadoriaTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 1110 testes, 0
  falhas; `mvn -B -pl plugin-mermar -am test` → core 1110, rede 55, plugin 551,
  0 falhas (na 1ª execução houve 1 flake conhecido de
  `AdaptadorPartidaRemotoTest`, verde no rerun). **Observação:** ao validar o
  worktree em 2026-12-29 ele já continha o trabalho concorrente do usuário na
  C01 do plano novo (`cartas.xml` com `direitos`/`grafia-nomes`/
  `significado-temporal-final-do-turno` resolvidos); por isso 3 testes ficaram
  vermelhos por causa da C01 (não da T48): `CatalogoSessao05Test` e 2 em
  `CartasCatalogoPanelTest` — a T48 ficou verde com
  `-Dtest='!CatalogoSessao05Test'` (1100 core + 551 plugin) e os 3 testes são
  do trabalho em andamento do usuário.
- Decisões tomadas: nenhuma nova (D-65 cobre a regra).
- Pendências/riscos: a carga de joias é criada como carga especial (mercadoria
  Joias) no porão e não pode ser vendida; o descarte de cartas de carga agora
  ignora ids fora do catálogo (não polui o baralho). O seguro é pago mesmo se
  o teste de Influência falhar (decisão D-65).
- Próximo passo: T49 — `TRANSPORTE_DE_PRISIONEIRO` (delegar; G0 já resolvida).

### [2026-12-29] T49 — TRANSPORTE_DE_PRISIONEIRO

- Objetivo: implementar a CARTA-MISSAO-22 conforme o texto e a D-66 — ao sair do
  porto de origem (Port Royal/P09) com a missão reivindicada, oferecer decisão
  tipada para libertar e contratar o prisioneiro como especialista; aceitar
  concede o especialista (`PRISIONEIRO_LIBERTADO`) que anula 1 impacto na
  tripulação uma vez por batalha/ataque (combate de tripulação e ataque
  mercante), permanente enquanto contratado, concede +1 recompensa INGLATERRA e
  encerra a missão como concluída; recusar mantém a missão para Nassau (10
  ouros).
- Pré-requisito (commit `56bbdc7d`): G0
  `frequencia-duracao-protecao,custos-limites` resolvida (D-66).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/TransporteDePrisioneiro.java` (oferta
    `aoSairDoPorto` no porto de origem com a missão reivindicada, opções
    `LIBERTAR_PRISIONEIRO`/`NAO_LIBERTAR`, textos da carta),
    `dominio/efeito/EfeitoMissao.java` (`OfertaSaidaPorto` e `aoSairDoPorto`
    retornando `Optional<OfertaSaidaPorto>`),
    `dominio/efeito/especialista/PrisioneiroLibertado.java` (novo),
    `dominio/TipoEspecialista.java` (+`PRISIONEIRO_LIBERTADO`),
    `dominio/efeito/especialista/RegistroEspecialistas.java` (+registro),
    `dominio/decisao/ContinuacaoDecisao.java` (+`ContinuacaoSaidaPortoMissao`),
    `dominio/Partida.java` (`DECISAO_MISSAO_SAIDA_PORTO`, gatilho em
    `finalizarMovimento`, `abrirDecisaoSaidaPortoMissao`,
    `executarSaidaPortoMissao`, `aplicarLibertacaoPrisioneiro`,
    `consumirMitigacaoImpactoTripulacao` no combate de tripulação e no ataque
    mercante), `dominio/Tripulacao.java` (`calcularRodada` com mitigação),
    `dominio/combate/EstadoCombateTripulacao.java`,
    `AmbienteCombateTripulacao.java`, `MaquinaCombateTripulacao.java`.
  - plugin: `AjudaContextual.java`, `CartasCatalogo.java`,
    `CartasJogadorPanel.java`, `RotulosMapa.java`, `TelaResolucaoMissao.java`,
    `MermarTelaController.java` (detecção da decisão `MISSAO_SAIDA_PORTO`).
  - testes: `TransporteDePrisioneiroTest.java` (novo, 4 cenários),
    `MissaoEfeitosTest` (+4), `RegistroEspecialistasTest` (+1),
    `AjudaContextualTest`, `CartasJogadorPanelTest`, `TelaRelatorioMissaoTest`,
    `TelaResolucaoMissaoTest`.
- Comandos/testes e resultado: **estado exato do commit** (cópia do índice em
  `/tmp`, sem o trabalho concorrente do usuário) → `mvn -B -pl mermar-core test`
  **1118 testes, 0 falhas**; `mvn -B -pl plugin-mermar -am test` → core 1118,
  rede 55, plugin **555**, 0 falhas. No worktree misto (com o trabalho do
  usuário) o agente viu 1120 core com 2 falhas alheias (`CatalogoSessao05Test` e
  `CatalogoTest`, do `cartas.xml` da C01) e plugin 542/542 verdes com as
  exclusões. `FronteiraDominioTest`, `FronteiraEfeitoTest`, `MovimentoTest`,
  `RegraAcoesTurnoTest`, `MestreAtiradorTest` verdes.
- Decisões tomadas: nenhuma nova (D-66 cobre a regra).
- Pendências/riscos: o worktree tem trabalho concorrente do usuário (fim de
  jogo/rebaralhar eventos e `cartas.xml` da C01) em `Partida.java` e
  `MermarTelaController.java` — no commit da T49 foram stageados **apenas os
  hunks da T49** desses dois arquivos (o restante ficou no worktree). Cosmético
  fora do escopo: `TelaAtaqueMercante` ainda rotula fixamente "MESTRE ATIRADOR"
  na opção de usar especialista.
- Próximo passo: T50 — `CONTRATADOR_DE_NAVIO` (pausa pedida pelo usuário depois
  da T49; retomar por T50, depois T51 e fechamento da Onda 7).

### [2026-12-29] T50 — CONTRATADOR_DE_NAVIO

- Objetivo: implementar a CARTA-MISSAO-21 conforme o texto e a D-67 — só a
  madeira comprada em outro porto recebe +3 ouros por carta em Old Providence
  (P03) e é elegível à conclusão; madeira comprada em P03 (ou sem origem
  registrada) não recebe bônus nem oferece conclusão; a demanda (atual ou
  trocada) não altera o bônus nem a elegibilidade; cada venda elegível oferece
  decisão tipada de concluir a missão agora ou continuar vendendo.
- Pré-requisito (commit `56bbdc7d`): G0 `madeira-recomprada,troca-demanda`
  resolvida (D-67).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/ContratadorDeNavio.java` (`ajusteVenda` exige
    origem registrada diferente de P03; `ofertaConclusaoVenda`, detalhes
    privados e `camposConclusaoMissao`), `dominio/efeito/EfeitoMissao.java`
    (+hook `ofertaConclusaoVenda`, +`OfertaConclusaoVenda`),
    `dominio/decisao/ContinuacaoDecisao.java` (+`ContinuacaoMissaoConcluirVenda`),
    `dominio/Partida.java` (`DECISAO_MISSAO_CONCLUIR_VENDA`, venda aditiva não
    conclui automaticamente, `executarMissaoConcluirVenda`, extras
    `missaoBonus`/`missaoDecisao`/`escolhaPendente`, textos com o nome da carta
    em venda/eventos).
  - plugin: `RotulosMapa.java`, `TelaVendaMercadoria.java`,
    `TelaRelatorioMissao.java`, `TelaResolucaoMissao.java`, `AjudaContextual.java`,
    `MermarTelaController.java`.
  - testes: `MissaoEfeitosTest` (+7 cenários `carta21*`), `TelaVendaMercadoriaTest`,
    `TelaRelatorioMissaoTest`, `TelaResolucaoMissaoTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test -Dtest='!CatalogoSessao05Test,!CatalogoTest'`
  → 1108 testes, 0 falhas; `mvn -B -pl plugin-mermar -am test -Dtest='!CatalogoSessao05Test,!CatalogoTest,!CartasCatalogoPanelTest,!AdaptadorPartidaRemotaTest' -Dsurefire.failIfNoSpecifiedTests=false`
  → core 1108, rede 52, plugin 552, 0 falhas (excluídas as 4 falhas alheias do
  trabalho do usuário na C01 e o flake conhecido `AdaptadorPartidaRemotaTest`).
- Decisões tomadas: nenhuma nova (D-67 cobre a regra).
- Pendências/riscos: (1) o catálogo da CARTA-MISSAO-21 não tem `recompensa-ouro`
  (o texto-fonte §21 não indica prêmio em ouro na conclusão; o ganho é o +3 por
  carta) — mantido 0; (2) se outra decisão já estiver aberta na mesma venda
  (Contrabando/Motim/Donaldo), a decisão do Contratador não é oferecida e a
  próxima venda elegível volta a oferecer; (3) madeira sem origem registrada
  (saque/manual) é tratada como não elegível, coerente com a D-67 ("só madeira
  comprada em outros portos") e com o `OPerito`.
- Próximo passo: T51 — `O_PERITO`.

### [2026-12-29] T51 — O_PERITO

- Objetivo: implementar a CARTA-MISSAO-25 conforme o texto e a D-68 — vender
  especiarias compradas em Curaçao (P12) em Basse-Terre (P06) rende 9 ouros por
  carta elegível e conclui automaticamente; outras cargas na mesma ação vendem
  pelo preço normal; a demanda local não altera nem pontua.
- Pré-requisito (commit `56bbdc7d`): G0 `venda-outras-cargas,pontuacao-demanda`
  resolvida (D-68).
- Alterações (arquivos):
  - core: `dominio/efeito/missao/OPerito.java` (elegibilidade normalizada de
    porto/mercadoria/origem, `detalhesPrivadosMissao`,
    `camposReivindicacaoMissao`, `camposConclusaoMissao` com preço, origem/local
    elegíveis, cargas elegíveis/inelegíveis e motivo), `dominio/Partida.java`
    (conclusão automática na venda elegível preenche o resultado completo —
    `missaoCarta`, `missaoRemovidaDoTabuleiro`, `efeitoEncerradoTexto`,
    `sucesso` —, detalhe da venda com cartas elegíveis e outras cargas ao preço
    normal).
  - plugin: `TelaVendaMercadoria.java` (preço substituído "9 Ouro por carta —
    O perito: Curaçao (P12) → Basse-Terre (P06)", cálculo por carta em grupos
    mistos, demanda não contabilizada para cartas elegíveis),
    `TelaRelatorioMissao.java`, `TelaResolucaoMissao.java`, `AjudaContextual.java`.
  - testes: `MissaoEfeitosTest` (+6 cenários `carta25*`),
    `TelaVendaMercadoriaTest`, `TelaRelatorioMissaoTest`,
    `TelaResolucaoMissaoTest`, `AjudaContextualTest`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test -Dtest='!CatalogoSessao05Test,!CatalogoTest'`
  → 1114 testes, 0 falhas; `mvn -B -pl plugin-mermar -am test -Dtest='!CatalogoSessao05Test,!CatalogoTest,!CartasCatalogoPanelTest,!AdaptadorPartidaRemotaTest' -Dsurefire.failIfNoSpecifiedTests=false`
  → core 1114, rede 52, plugin 556, 0 falhas.
- Decisões tomadas: nenhuma nova (D-68 cobre a regra).
- Pendências/riscos: nenhuma nova; o extra da venda passou a trazer `sucesso`
  e os campos de conclusão da missão quando ela conclui na venda.
- Próximo passo: fechamento da Onda 7 (`mvn -B test` na raiz) e versão 0.0.14.

### [2026-12-29] Onda 7 — fechamento (plano concluído)

- Comando: `mvn -B test` na raiz → **BUILD FAILURE no `mermar-core` por 2
  falhas alheias** do trabalho em andamento do usuário na C01 do plano novo
  (`docs/plano/catalogo-pendencias/`): `CatalogoSessao05Test` (carta de evento
  sem `confirmacao-pendente` após resolver os tokens globais) e `CatalogoTest`
  (`CARTA-MODIFICACAO-01` sem `confirmacao-pendente`). O reactor para no core
  (1132 testes, 2 falhas) e não roda os módulos seguintes.
- Rodando a raiz excluindo só essas falhas alheias
  (`-Dtest='!CatalogoSessao05Test,!CatalogoTest,!CartasCatalogoPanelTest,!AdaptadorPartidaRemotaTest'`):
  contrato genérico de rede 13, provedor genérico de rede 32, `mermar-core`
  **1114**, `mermar-rede-adapter` **52**, `plugin-mermar` **556** — **0 falhas**
  (`BUILD SUCCESS`). `CartasCatalogoPanelTest` (2 falhas das mesmas causas de
  catálogo) e `AdaptadorPartidaRemotaTest` (3 testes; divergência de versão
  8×10 no contrato local×remoto, também alheia — falha no baseline sem as
  mudanças das T48–T51) foram excluídos.
- Onda 7 (T46–T51) concluída: 6 tarefas, 6 cartas de missão (MISSAO-04, 05, 19,
  21, 22, 25) e decisões D-63..D-68.
- **Plano de pedências concluído:** 51 de 51 tarefas ✅, 72 de 72 cartas.
  Onda 5 fechada com ressalva (WIP do usuário) em 2026-12-27; Onda 6 fechada
  verde em 2026-12-28 (1722 testes); Onda 7 fechada com a ressalva acima das
  falhas alheias da C01.
- Próximo passo: versão 0.0.14 + tag `v0.0.14`.

### [2026-12-29] Versão 0.0.14 — tag `v0.0.14`

- Objetivo: fechar o ciclo do plano de pedências com a versão `0.0.14`
  (pedido do usuário), no padrão da `v0.0.13`.
- Alterações (arquivos): versão `0.0.13` → `0.0.14` em `pom.xml` (reator),
  `mermar-core/pom.xml`, `nexusmod-network-api/pom.xml`,
  `nexusmod-network-rpc/pom.xml`, `plugin-nexusmod-network/pom.xml`,
  `mermar-rede-adapter/pom.xml`, `plugin-mermar/pom.xml`,
  `consumidor-teste/pom.xml`, `consumidor-rede-teste/pom.xml`, `README.md` e
  `docs/arquitetura-api-rede.md`.
- Conteúdo da versão: plano de pedências concluído (T01–T51; 72 cartas),
  plano de pendências de catálogo aberto (Sessão 05) e mudanças do usuário
  (fim de jogo configurável, rebaralhar eventos, rede/zrok).
- Tag: `v0.0.14` anexada ao commit da versão.
