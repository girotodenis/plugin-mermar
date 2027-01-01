# Relatório de Casos de Teste — Cartas do Jogo (Mermar)

> **Projeto:** `plugin-mermar` — Merchants & Marauders (jogo de mesa)
> **Base de dados das cartas:** [`cartas.xml`](../mermar-core/src/main/resources/mermar/catalogos/cartas.xml)
> **Regras:** [`manual_de_regras_merchants_marauders.md`](manual_de_regras_merchants_marauders.md)
> **Data do relatório:** 27/12/2026
> **Escopo:** 246 cartas de 7 famílias — um caso de teste por carta, separado por família.

## 1. Objetivo

Este relatório descreve, carta por carta e agrupado por **família**, um caso de teste manual
executável com o **modo teste** do Mermar (mais os fluxos normais de porto, mar, combate e ataque
mercante), com:

- a **preparação** necessária (incluindo comandos/atalhos do modo teste);
- os **passos** para levar a carta ao seu gatilho real;
- o **resultado esperado** (com os ramos de sucesso/falha quando há teste de perícia);
- as **observações**, incluindo pendências do catálogo e comportamentos atuais divergentes;
- um campo de **registro** (Aprovado / Reprovado / Bloqueado) para preenchimento manual.

As **evidências automatizadas** citadas (classes `*Test`) cobrem os mesmos cenários com dados fixos
e servem de referência para confirmar o comportamento consolidado.

## 2. Como usar este relatório

1. Ative o **modo teste** (protocolo **PT-01**).
2. Execute os **protocolos comuns** (seção 3) referenciados em cada caso (`PT-xx`).
3. Para cada carta, siga **Preparação → Passos → Resultado esperado**.
4. Marque o **Registro** no próprio caso (ou compile em planilha usando a coluna **CT** dos índices).
5. Quando um caso indicar **“cópia”**, o roteiro é o mesmo do caso base: valide especificamente que
   o **ID da cópia** é consumido/entregue/descartado corretamente.

### Legenda de rótulos

- **PT-xx** — protocolo comum (seção 3).
- **CT-<FAM>-NN** — identificador do caso de teste (`EVT`, `GLO`, `MIS`, `RUM`, `CAR`, `MOD`, `ARM`).
- **Janelas** — momentos em que a carta de glória pode ser usada: `FORA_COMBATE`, `COMBATE_NAVAL`,
  `COMBATE_TRIPULACAO`, `ATAQUE_MERCANTE`.
- **Pendência** — item `confirmacao-pendente` do catálogo (regra/transcrição ainda não confirmada).

> **Sobre os dados:** o modo teste **não** controla dados (rolagens continuam aleatórias na interface).
> Por isso, casos com teste de perícia descrevem os dois ramos (sucesso e falha). Para reproduzir
> resultados determinísticos, use as evidências automatizadas com `Dado.comResultadosFixos`
> (`mermar-core/src/test/java/...`).

## 3. Ambiente, modo teste e protocolos comuns

### 3.1 Ativar o modo teste (PT-01)

1. Nas **configurações globais do Mermar**, defina **Quantidade de jogadores automáticos para teste**
   entre **1 e 4** (o padrão `0` desativa o modo teste). Recomenda-se **1** jogador automático.
   Para escolher o evento da rodada manualmente, mantenha a opção **Seleção manual de capitães**
   ativa; com ela desligada, o evento é sorteado normalmente como no fluxo de produção.
2. Crie a sala local (**Sala em rede → Criar sala e aguardar**), aguarde o(s) jogador(es) automático(s)
   entrar(em) conectado(s) e pronto(s) e clique em **Iniciar partida**.
3. No draft, cada jogador escolhe os capitães; na preparação, o anfitrião escolhe **Escuna** ou
   **Caravela** (o automático escolhe **Escuna**).
4. A partida inicia com **10 ouros** por jogador e **3 ações** por turno. Confirme que o indicador de
   **modo teste** está ativo na visão pública.

Com o modo teste ativo passam a existir:

- **seleção manual do evento da rodada** pelo anfitrião (sem sorteio), quando a **Seleção manual de
  capitães** está ativa;
- **adição de cartas** de `GLORIA`, `MISSAO` e `RUMOR` ao inventário nas abas do card **A bordo**;
- **adição de ouro e cartas de carga** na aba **Carga** do card **A bordo**;
- **deslocamento sem confirmação** e **Passar a vez** sempre habilitado.

> **Limitações do modo teste:** não há comando de teletransporte, de posicionamento de NPC, de
> recompensa, de dano ou de controle de dados. Para montar estados (recompensa, dano, NPC no mar,
> especialista contratado, etc.), use as ações normais do jogo (ataque mercante, rastreio, evento,
> contratação no porto) — os casos indicam o caminho mais curto.

### 3.2 Protocolos comuns

| Código | Nome | Como executar |
|---|---|---|
| **PT-01** | Ativar modo teste | Seção 3.1 (1–4 jogadores automáticos; criar sala; todos prontos; iniciar). |
| **PT-02** | Escolher evento da rodada | No início da rodada o anfitrião recebe a tela de **seleção de evento** (requer a opção **Seleção manual de capitães** ativa; desligada, o evento é sorteado); escolher o ID indicado (`CARTA-EVENTO-xx` / `CARTA-NPC-xx`). Equivale a `ESCOLHER_EVENTO {"evento":"<ID>"}`. |
| **PT-03** | Adicionar carta ao inventário | **A bordo → aba Cartas de glória / Missão / Rumor** → escolher a carta. Equivale a `ADICIONAR_CARTA_TESTE {"tipo":"GLORIA|MISSAO|RUMOR","carta":"<ID>"}`. O anfitrião pode adicionar a outro jogador com o campo `"jogador":"<id>"`. **Missão** adicionada assim já fica **reivindicada** (e com prazo, se houver); **Rumor** entra como rumor **secreto**. |
| **PT-04** | Adicionar ouro | **A bordo → aba Carga** → adicionar ouro. Equivale a `ADICIONAR_RECURSO_TESTE {"tipo":"OURO","quantidade":N}`. |
| **PT-05** | Adicionar carta de carga | **A bordo → aba Carga** → escolher carta disponível no baralho/descarte (respeita capacidade do porão). Equivale a `ADICIONAR_RECURSO_TESTE {"tipo":"CARGA","carta":"CARTA-CARGA-xx"}`. |
| **PT-06** | Navegar / atracar | Menu do jogador → **Mover** (zona/porto) até o porto (`Pxx`) ou zona (`Zxx`). Em mar, **Atracar** entra no porto da zona; atracado, **Desatracar** volta ao mar. Cada trecho consome 1 ação; o **Passar a vez** avança o turno. |
| **PT-07** | Ação de porto | Atracado no porto, menu → **Porto** → escolher a atividade (**Vender**, **Comprar**, **Estaleiro**, **Recrutar**, **Missão**, **Rumor**, **Especialista**, **Enterrar ouro**). Envia `ACAO_PORTO {"atividade":"..."}`; cada atividade é usada no máximo uma vez por ação de porto. |
| **PT-08** | Rastrear | No mar, menu → **Rastrear** → escolher alvo (jogador no mar, NPC da zona ou **ficha de mercador** da zona). Envia `RASTREAR {"alvo":"<id>"}` e executa teste de **Rastrear**. |
| **PT-09** | Ataque mercante | PT-08 sobre a **ficha de mercador** da zona → escolher nacionalidade (ficha ou zona, quando diferentes) → decisão **Atacar mercante** → resolver as janelas (cartas de glória, armas especiais, sucessos de Navegação, manutenção de cargas) até o relatório. Só é permitido sem nenhum local de impacto destruído. |
| **PT-10** | Combate naval / tripulação | **Naval:** PT-08 bem-sucedido contra jogador/NPC hostil, ou encontro de NPC, ou abordagem → tela de combate (declaração → ações → impactos). **Tripulação:** iniciado por abordagem, missão ou rumor. |
| **PT-11** | Estaleiro | Atracado → **Porto → Estaleiro**: comprar navio, reparar, **Comprar modificação** (`servico:"COMPRAR_MODIFICACAO"`), **Reativar casco** (`servico:"REATIVAR_CASCO"`), **Arma especial** (`servico:"ARMA_ESPECIAL"`, `operacao:"COMPRAR|VENDER"`, `arma:"<ID>"`). |
| **PT-12** | Investigar rumor / concluir missão | **Rumor no porto:** atracado no porto do rumor → **Porto → Resolver rumor** (ou `ACAO_PORTO {"atividade":"RUMOR","operacao":"INVESTIGAR"}`). **Rumor no mar:** no mar da zona do rumor → **Rastrear → Resolver rumor** (`RASTREAR {"investigarRumor":true,"rumor":"<ID>"}`). **Missão no porto:** atracado no local de conclusão → **Porto → Missão → Concluir** (`atividade:"MISSAO","operacao":"CONCLUIR","missao":"<ID>"`). **Missão no mar:** **Rastrear → Resolver missão**. |
| **PT-13** | Encerrar turno | **Passar a vez** (`PASSAR`) — sempre habilitado no modo teste; encerra a vez do jogador ativo e passa ao próximo. |
| **PT-14** | Preparar outro jogador | Use o jogador automático como alvo (ele tem 10 ouros iniciais e navega aleatoriamente) e/ou adicione cartas ao alvo pelo campo `"jogador"` em PT-03. Para estados específicos (pirata, no mar, com especialista), prefira uma sala com **dois jogadores humanos**. Para tornar um jogador **pirata**, basta ter **qualquer recompensa** (>0): ataque um mercador/navio não pirata ou receba recompensa por evento/carta. |

### 3.3 Comandos JSON de referência (modo teste e ações)

| Comando (campo `acao`) | Campos principais | Uso |
|---|---|---|
| `ESCOLHER_EVENTO` | `evento` (alias `carta`) | Escolha manual do evento da rodada (somente anfitrião, modo teste). |
| `ADICIONAR_CARTA_TESTE` | `tipo` (`GLORIA`/`MISSAO`/`RUMOR`), `carta` (alias `cartaId`), `jogador` (opcional) | Adiciona carta ao inventário. Somente anfitrião pode mirar outro jogador. |
| `ADICIONAR_RECURSO_TESTE` | `tipo` (`OURO`/`CARGA`), `quantidade` ou `carta` | Adiciona ouro ou carga ao porão. |
| `USAR_CARTA_GLORIA` | `carta` | Usa uma carta de glória da mão. |
| `ACAO_PORTO` | `atividade`, `servico`, `operacao`, `carta`, `arma`, `missao`, `cargas`, `quantidade`, `local`, `pontos`, `tripulantes` | Ações de porto (PT-07/11/12). |
| `RASTREAR` | `alvo`, `investigarRumor`, `rumor` | Rastreio, investigação de rumor no mar e conclusão de missão de rastreio. |
| `MOVER` | `zona`, `porto` | Movimento; `porto` vazio = permanecer no mar. |
| `RESOLVER_DECISAO` | `decisaoId`, `opcao`, `dados` | Resolve qualquer janela/decisão pendente (inclui seleção de dados). |
| `APLICAR_SAQUE` | `modo` (`TUDO`/`SELECAO`), `ouro`, `cargas`, `cartas`, `rumor`, `armas`, `especialistas`, `capturarNavio` | Saque após combate/abordagem. |
| `PAGAR_PERDAO` | `evento`, `nacao` | Perdão de recompensa durante evento Clemência. |
| `PASSAR` | — | Encerra o turno. |

### 3.4 Mapa de portos e zonas (referência dos campos `local` / `local-conclusao`)

| Porto | Zona | Cidade | Nação |
|---|---|---|---|
| P01 | Z01 | Nassau | INGLATERRA |
| P02 | Z02 | Havana | ESPANHA |
| P03 | Z03 | Old Providence | INGLATERRA |
| P04 | Z04 | Tortuga | FRANÇA |
| P05 | Z05 | Petite Goave | FRANÇA |
| P06 | Z06 | Basse-Terre | FRANÇA |
| P07 | Z07 | Santo Domingo | ESPANHA |
| P08 | Z08 | San Juan | ESPANHA |
| P09 | Z09 | Port Royal | INGLATERRA |
| P10 | Z10 | Cartagena | ESPANHA |
| P11 | Z11 | Caracas | ESPANHA |
| P12 | Z12 | Curaçao | HOLANDA |
| P13 | Z13 | St. Maarten | HOLANDA |
| P14 | Z14 | Bridgetown | INGLATERRA |
| P15 | Z15 | St. John | INGLATERRA |
| P16 | Z16 | Trinidad | ESPANHA |
| — | Z17 | Mar do Caribe | — |

## 4. Resumo geral

| Família | Quantidade oficial | Cartas no XML | Casos de teste | Como a carta entra no jogo |
|---|---:|---:|---:|---|
| EVENTO | 34 | 34 | 34 | Escolha manual no início da rodada (PT-02) |
| GLORIA | 70 | 70 | 70 | 54 cartas na mão (PT-03 / uso) + 16 especialistas contratados no porto |
| MISSAO | 25 | 25 | 25 | Adição no modo teste (já reivindicada) ou leitura/reivindicação normal no porto |
| RUMOR | 25 | 25 | 25 | Adição no modo teste (secreto) ou **Obter rumor** na taverna |
| CARGA | 64 | 64 | 64 | Comércio (compra/venda) e saque em ataques mercantes |
| MODIFICACAO | 16 | 16 | 16 | Compra no estaleiro do porto que revela a modificação |
| ARMA_ESPECIAL | 12 | 12 | 12 | Compra no estaleiro de qualquer porto |
| **Total** | **246** | **246** | **246** | — |

> **Duplicatas:** `MOTIM` (05, 09), `EXPLORACAO_HABIL` (06, 47), `NEBLINA` (12, 36),
> `ESCOLTA` (13, 19), `PRESA_FACIL` (16, 20), `RERROLAR_COMBATE_DE_TRIPULACAO` (17, 18, 21),
> `PERDOAR` (22, 26, 53), `NAVEGAR_PERFEITAMENTE` (24, 25), `RERROLAR_CANHAO` (27, 33, 35),
> `RECARGA_RAPIDA` (28, 30), `RERROLAR_NAVEGACAO` (29, 54), `NAVIO_COM_UMA_HISTORIA` (37, 40),
> `DIARIO_DO_CAPITAO` (41, 45), `ATIVIDADE_NAVAL` (50, 51), `CORES_FALSAS` (RUMOR 10, 14),
> modificações (2 cópias por tipo) e armas especiais (4 cópias por tipo). Todas têm caso próprio
> com o ID da carta e remetem ao roteiro do caso base quando o efeito é idêntico.

---


## 5. Casos de teste por família

Os casos estão numerados por família (`CT-<FAM>-NN`) e remetem aos protocolos comuns da seção 3.

## 5.1 Família EVENTO — 34 cartas (16 eventos + 18 NPCs)

As cartas de evento entram no início de cada rodada: no fluxo normal são sorteadas; no **modo teste**, o anfitrião escolhe manualmente na tela de seleção (**PT-02**). As **ativações de NPC** indicadas no topo da carta são resolvidas antes do texto do evento, na ordem dos ícones (de cima para baixo), movendo o NPC ativo da chave correspondente. O efeito do evento é resolvido conforme o **momento** (`IMEDIATO`, `DURANTE_TURNOS`) e a carta vai ao descarte ao fim da rodada, salvo quando mantida.

Os 18 NPCs entram **ao final da rodada atual** (`rodada=0` no catálogo) na zona indicada. Navais usam a chave `NAVAL:<NAÇÃO>`; piratas usam `PIRATA:<EMBARCAÇÃO>`: se já houver NPC da mesma chave, o anterior vai para a pilha e retorna quando o novo for derrotado. Naval de nação em guerra entra como **Man-o-War**.

**Evidências automatizadas: `EventoCartaResolucaoTest` (cartas 01–16) e `EventoNpcTest` (entrada/pilha/prioridade/combate de NPC).**

### Índice de casos

| CT | Carta | Nome | Efeito / tipo | Status |
|---|---|---|---|---|
| CT-EVT-01 | `CARTA-EVENTO-01` | Guerra e paz | `GUERRA_E_PAZ` | ☐ |
| CT-EVT-02 | `CARTA-EVENTO-02` | Guerra e paz | `GUERRA_E_PAZ` | ☐ |
| CT-EVT-03 | `CARTA-EVENTO-03` | Clemência | `CLEMENCIA` | ☐ |
| CT-EVT-04 | `CARTA-EVENTO-04` | Guerra e paz | `GUERRA_E_PAZ` | ☐ |
| CT-EVT-05 | `CARTA-EVENTO-05` | Ataque em San Juan | `ATAQUE_SAN_JUAN` | ☐ |
| CT-EVT-06 | `CARTA-EVENTO-06` | Muito quieto | `MUITO_QUIETO` | ☐ |
| CT-EVT-07 | `CARTA-EVENTO-07` | Forte no crime | `FORTE_NO_CRIME` | ☐ |
| CT-EVT-08 | `CARTA-EVENTO-08` | Guerra e paz | `GUERRA_E_PAZ` | ☐ |
| CT-EVT-09 | `CARTA-EVENTO-09` | Praga | `PRAGA` | ☐ |
| CT-EVT-10 | `CARTA-EVENTO-10` | Forte no crime | `FORTE_NO_CRIME` | ☐ |
| CT-EVT-11 | `CARTA-EVENTO-11` | Alto mar | `TEMPESTADE` | ☐ |
| CT-EVT-12 | `CARTA-EVENTO-12` | Depressão tropical | `TEMPESTADE` | ☐ |
| CT-EVT-13 | `CARTA-EVENTO-13` | Furacão | `TEMPESTADE` | ☐ |
| CT-EVT-14 | `CARTA-EVENTO-14` | Tempestade violenta | `TEMPESTADE` | ☐ |
| CT-EVT-15 | `CARTA-EVENTO-15` | Vendaval forte | `TEMPESTADE` | ☐ |
| CT-EVT-16 | `CARTA-EVENTO-16` | Clemência | `CLEMENCIA` | ☐ |
| CT-EVT-17 | `CARTA-NPC-01` | Philip van Almonde | `NPC_ENTRADA` | ☐ |
| CT-EVT-18 | `CARTA-NPC-02` | Hendrick Gravê | `NPC_ENTRADA` | ☐ |
| CT-EVT-19 | `CARTA-NPC-03` | Pieter Gilles Schey | `NPC_ENTRADA` | ☐ |
| CT-EVT-20 | `CARTA-NPC-04` | Barba Negra | `NPC_ENTRADA` | ☐ |
| CT-EVT-21 | `CARTA-NPC-05` | Laurens de Graaf | `NPC_ENTRADA` | ☐ |
| CT-EVT-22 | `CARTA-NPC-06` | “Grande Bem” Avery | `NPC_ENTRADA` | ☐ |
| CT-EVT-23 | `CARTA-NPC-07` | Juan Guartem | `NPC_ENTRADA` | ☐ |
| CT-EVT-24 | `CARTA-NPC-08` | Benjamim Hornigold | `NPC_ENTRADA` | ☐ |
| CT-EVT-25 | `CARTA-NPC-09` | Laurens de Graaf | `NPC_ENTRADA` | ☐ |
| CT-EVT-26 | `CARTA-NPC-10` | Manuel de Velasco | `NPC_ENTRADA` | ☐ |
| CT-EVT-27 | `CARTA-NPC-11` | José Chacon | `NPC_ENTRADA` | ☐ |
| CT-EVT-28 | `CARTA-NPC-12` | Blas de Lezo y Olavarrieta | `NPC_ENTRADA` | ☐ |
| CT-EVT-29 | `CARTA-NPC-13` | Abraham Guitton | `NPC_ENTRADA` | ☐ |
| CT-EVT-30 | `CARTA-NPC-14` | Pierre LeMoyne | `NPC_ENTRADA` | ☐ |
| CT-EVT-31 | `CARTA-NPC-15` | Jean Bart | `NPC_ENTRADA` | ☐ |
| CT-EVT-32 | `CARTA-NPC-16` | Chaloner Ogle | `NPC_ENTRADA` | ☐ |
| CT-EVT-33 | `CARTA-NPC-17` | Willian Rhett | `NPC_ENTRADA` | ☐ |
| CT-EVT-34 | `CARTA-NPC-18` | Robert Maynard | `NPC_ENTRADA` | ☐ |

### Casos de teste


#### CT-EVT-01 — `CARTA-EVENTO-01` · Guerra e paz

- **Carta / efeito:** `GUERRA_E_PAZ` — momento `IMEDIATO`
- **Ativações (ordem do topo para baixo):** NAVAL/FRANCA → LESTE; NAVAL/INGLATERRA → OESTE; PIRATA/ESCUNA → NORTE
- **Objetivo:** Validar Guerra e paz (declaração/encerramento) e as ativações de NPC.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-01`. Para o ramo “com guerra”, escolher outra Guerra e paz em rodada anterior. Para porto inimigo, atracar em porto de nação em guerra.
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações de NPC na ordem do topo para baixo da carta. 3) Ler a resolução (sem guerra → declara; com guerra → encerra). 4) Avançar turnos para o ramo de encerramento. 5) Tentar atracar em porto de nação inimiga.
- **Resultado esperado:** Ativações na ordem: NAVAL/FRANCA → LESTE; NAVAL/INGLATERRA → OESTE; PIRATA/ESCUNA → NORTE. Sem guerra → sorteia 2 nações entre ESPANHA, INGLATERRA, FRANÇA e HOLANDA, declara guerra e converte os navais (frigatas) dessas nações em Man-o-War (inclusive NPCs na pilha); com guerra ativa → encerra todos os pares e reverte os navais para fragata. Portos de nação inimiga bloqueados.
- **Observações:** As nações sorteadas são aleatórias; registre o par sorteado. Ver EventoNpcTest.guerraEPazDeclaraEncerraGuerraConverteNavaisEProibePortoInimigo.
- **Pendências do catálogo:** `navios-ausentes-capturados, mudanca-controle-porto, efeitos-concorrentes, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento01GuerraEPazDeclaraGuerraEAtivaNpcsNaOrdem`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-02 — `CARTA-EVENTO-02` · Guerra e paz

- **Carta / efeito:** `GUERRA_E_PAZ` — momento `IMEDIATO`
- **Ativações (ordem do topo para baixo):** PIRATA/ESCUNA → NORTE; NAVAL/ESPANHA → SUL; NAVAL/FRANCA → LESTE
- **Objetivo:** Validar Guerra e paz (declaração/encerramento) e as ativações de NPC.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-02`. Para o ramo “com guerra”, escolher outra Guerra e paz em rodada anterior.
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem. 3) Ler a resolução. 4) Avançar turnos para o ramo de encerramento.
- **Resultado esperado:** Ativações na ordem: PIRATA/ESCUNA → NORTE; NAVAL/ESPANHA → SUL; NAVAL/FRANCA → LESTE. Sem guerra → declara guerra entre 2 nações sorteadas e converte navais em Man-o-War; com guerra → encerra todos os pares e reverte navais para fragata.
- **Observações:** Nações sorteadas são aleatórias.
- **Pendências do catálogo:** `navios-ausentes-capturados, mudanca-controle-porto, efeitos-concorrentes, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento02GuerraEPazEncerraGuerraExistente`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-03 — `CARTA-EVENTO-03` · Clemência

- **Carta / efeito:** `CLEMENCIA` — momento `DURANTE_TURNOS`
- **Ativações (ordem do topo para baixo):** PIRATA/FRAGATA → NORTE; NAVAL/HOLANDA → SUL; NAVAL/INGLATERRA → LESTE
- **Objetivo:** Validar Clemência: perdão de 5 ouros por uma nação com até uma recompensa no próximo turno.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-03`; ter exatamente 1 recompensa de uma nação (ex.: atacando um mercador) e ≥5 ouros (PT-04).
- **Passos:** 1) Escolher o evento. 2) No seu turno, executar o perdão (`PAGAR_PERDAO {"evento":"CARTA-EVENTO-03","nacao":"<NAÇÃO>"}`). 3) Conferir débito de 5 ouros e remoção de 1 nível; confirmar que não consome ação. 4) Tentar repetir (segundo perdão) e testar recompensa de nível 2 e saldo insuficiente.
- **Resultado esperado:** Durante o próximo turno, cada capitão pode pagar 5 ouros para perdoar 1 recompensa de uma única nação com até 1 recompensa; o comando não consome ação; rejeita nível >1, saldo <5 e segundo perdão do mesmo jogador/evento.
- **Observações:** Pendências: `momento-pagamento,condicao-zero-recompensa,interacao-perdoes-cartas`. Ver EventoNpcTest.clemencia*.
- **Pendências do catálogo:** `momento-pagamento, condicao-zero-recompensa, interacao-perdoes-cartas, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento03ClemenciaPermitePerdaoDuranteOTurno`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-04 — `CARTA-EVENTO-04` · Guerra e paz

- **Carta / efeito:** `GUERRA_E_PAZ` — momento `IMEDIATO`
- **Ativações (ordem do topo para baixo):** NAVAL/INGLATERRA → LESTE; NAVAL/ESPANHA → OESTE; PIRATA/FRAGATA → NORTE
- **Objetivo:** Validar Guerra e paz (declaração/encerramento) e as ativações de NPC.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-04`. Para o ramo “com guerra”, escolher outra Guerra e paz em rodada anterior.
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem. 3) Ler a resolução.
- **Resultado esperado:** Ativações na ordem: NAVAL/INGLATERRA → LESTE; NAVAL/ESPANHA → OESTE; PIRATA/FRAGATA → NORTE. Sem guerra → declara guerra entre 2 nações sorteadas e converte navais em Man-o-War; com guerra → encerra e reverte.
- **Observações:** Nações sorteadas são aleatórias.
- **Pendências do catálogo:** `navios-ausentes-capturados, mudanca-controle-porto, efeitos-concorrentes, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento04GuerraEPazDeclaraGuerraComSuasAtivacoes`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-05 — `CARTA-EVENTO-05` · Ataque em San Juan

- **Carta / efeito:** `ATAQUE_SAN_JUAN` — momento `IMEDIATO`
- **Ativações (ordem do topo para baixo):** PIRATA/ESCUNA → LESTE; NAVAL/ESPANHA → OESTE; NAVAL/INGLATERRA → NORTE
- **Objetivo:** Validar Ataque em San Juan: troca de controle do porto P08 e deslocamento de capitães presentes.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-05`; ter um capitão atracado em P08 (San Juan) no início do turno (PT-06 em turno anterior).
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem. 3) Conferir a nova nação de P08 (diferente de ESPANHA: INGLATERRA, FRANCA ou HOLANDA). 4) No início do turno de quem está atracado em P08, conferir o deslocamento para o mar de Z08. 5) Ao fim da rodada, conferir a restauração da nação anterior.
- **Resultado esperado:** Ativações na ordem: PIRATA/ESCUNA → LESTE; NAVAL/ESPANHA → OESTE; NAVAL/INGLATERRA → NORTE. Sorteia nação ≠ ESPANHA, troca o controle de P08 e, no início de cada turno, desloca capitães atracados em P08 para o mar de Z08 (log EVENTO); ao fim da rodada, restaura a nação anterior.
- **Observações:** Pendências: `duracao-controle,recompensas,capitaes-no-mar-npcs`.
- **Pendências do catálogo:** `duracao-controle, recompensas, capitaes-no-mar-npcs, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento05AtaqueEmSanJuanTrocaControleEDeslocaCapitao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-06 — `CARTA-EVENTO-06` · Muito quieto

- **Carta / efeito:** `MUITO_QUIETO` — momento `IMEDIATO`
- **Ativações (ordem do topo para baixo):** PIRATA/FRAGATA → LESTE; NAVAL/HOLANDA → OESTE; NAVAL/ESPANHA → NORTE
- **Objetivo:** Validar Muito quieto: comprar e resolver dois eventos; se ambos forem tempestades, aplicar só a de maior intensidade.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-06`. Garantir pelo menos 2 cartas restantes no baralho de eventos (se o baralho estiver esgotado, o caso não se aplica).
- **Passos:** 1) Escolher o evento. 2) Observar as ativações da carta e das duas cartas compradas (ordem). 3) Ler a resolução de cada evento. 4) Em ocorrência de duas TEMPESTADE, conferir que só a de maior intensidade é aplicada e a menor fica registrada como não aplicada. 5) Testar baralho esgotado (se alcançável).
- **Resultado esperado:** Compra 2 cartas do baralho EVENTO e resolve ambas (ativando NPCs e efeitos); duas TEMPESTADE de intensidades distintas → aplica só a maior (`aplicado=false` na menor); baralho vazio → não aplicado (“Baralho de eventos esgotado…”); baralho com 1 carta → resolve só a primeira; eventos aninhados são resolvidos.
- **Observações:** Pendências: `comparacao-tempestades-iguais,eventos-aninhados,baralho-esgotado-entre-compras`. Depende do sorteio das cartas compradas.
- **Pendências do catálogo:** `comparacao-tempestades-iguais, eventos-aninhados, baralho-esgotado-entre-compras, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento06MuitoQuietoCompraEResolveDoisEventos`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-07 — `CARTA-EVENTO-07` · Forte no crime

- **Carta / efeito:** `FORTE_NO_CRIME` — momento `IMEDIATO`
- **Ativações (ordem do topo para baixo):** NAVAL/FRANCA → OESTE; NAVAL/HOLANDA → NORTE; PIRATA/ESCUNA → SUL
- **Objetivo:** Validar Forte no crime: +1 recompensa de Inglaterra/Holanda para quem já tem recompensa dessas nações.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-07`; criar cenário com jogador com recompensa INGLATERRA 1, outro com HOLANDA 1, um sem recompensa e um no limite HOLANDA 5.
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem. 3) Conferir as trilhas de recompensa de todos os jogadores. 4) Confirmar o limite da trilha (5) e o jogador sem recompensa.
- **Resultado esperado:** Ativações na ordem: NAVAL/FRANCA → OESTE; NAVAL/HOLANDA → NORTE; PIRATA/ESCUNA → SUL. Cada jogador com recompensa INGLATERRA > 0 recebe +1 INGLATERRA; com HOLANDA > 0 recebe +1 HOLANDA; quem não tem permanece 0; no limite 5 não aumenta; a recompensa registra evento e pode falhar missão corsária da nação.
- **Observações:** Pendência: `significado-temporal-final-do-turno`.
- **Pendências do catálogo:** `significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento07ForteNoCrimeAumentaRecompensasExistentes`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-08 — `CARTA-EVENTO-08` · Guerra e paz

- **Carta / efeito:** `GUERRA_E_PAZ` — momento `IMEDIATO`
- **Ativações (ordem do topo para baixo):** PIRATA/FRAGATA → SUL; NAVAL/HOLANDA → LESTE; NAVAL/FRANCA → OESTE
- **Objetivo:** Validar Guerra e paz (declaração/encerramento) e as ativações de NPC.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-08`. Para o ramo “com guerra”, escolher outra Guerra e paz em rodada anterior.
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem. 3) Ler a resolução.
- **Resultado esperado:** Ativações na ordem: PIRATA/FRAGATA → SUL; NAVAL/HOLANDA → LESTE; NAVAL/FRANCA → OESTE. Sem guerra → declara guerra entre 2 nações sorteadas e converte navais em Man-o-War; com guerra → encerra e reverte.
- **Observações:** Nações sorteadas são aleatórias.
- **Pendências do catálogo:** `navios-ausentes-capturados, mudanca-controle-porto, efeitos-concorrentes, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento08GuerraEPazEncerraGuerraComAtivacoesProprias`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-09 — `CARTA-EVENTO-09` · Praga

- **Carta / efeito:** `PRAGA` — momento `DURANTE_TURNOS` — fichas `4`
- **Ativações (ordem do topo para baixo):** PIRATA/ESCUNA → SUL; NAVAL/ESPANHA → LESTE; NAVAL/HOLANDA → OESTE
- **Objetivo:** Validar Praga: 4 fichas de demanda bloqueiam portos e causam impacto em tripulação no início do turno.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-09`; anotar a reserva de fichas de demanda antes; ter um capitão atracado em porto que pode ou não estar entre os bloqueados (para o teste do bloqueio, tentar portos bloqueados após sortear).
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem e as 4 fichas de demanda sorteadas. 3) Identificar os portos bloqueados. 4) Iniciar o turno de um capitão atracado em porto bloqueado → conferir 1 dano de TRIPULACAO. 5) Tentar atracar em porto bloqueado → rejeição. 6) Ao fim da rodada, conferir a devolução das fichas.
- **Resultado esperado:** Ativações na ordem: PIRATA/ESCUNA → SUL; NAVAL/ESPANHA → LESTE; NAVAL/HOLANDA → OESTE. Retira 4 fichas de demanda da reserva; portos cuja demanda coincide (id ou mercadoria) ficam bloqueados (“Entrada bloqueada no porto X: efeito de Praga ativo”); capitão em porto bloqueado recebe 1 dano de tripulação no início do turno (não abaixo de 0); ao fim da rodada as fichas voltam à reserva.
- **Observações:** Pendências: `duracao,tratamento-fichas-sorteadas,porto-bloqueado-tripulacao-destruida`. Bloqueio depende do sorteio das fichas.
- **Pendências do catálogo:** `duracao, tratamento-fichas-sorteadas, porto-bloqueado-tripulacao-destruida, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento09PragaSorteiaDemandasEBloqueiaPorto`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-10 — `CARTA-EVENTO-10` · Forte no crime

- **Carta / efeito:** `FORTE_NO_CRIME` — momento `IMEDIATO`
- **Ativações (ordem do topo para baixo):** NAVAL/INGLATERRA → OESTE; NAVAL/FRANCA → NORTE; PIRATA/FRAGATA → SUL
- **Objetivo:** Validar Forte no crime: +1 recompensa de Inglaterra/Holanda para quem já tem recompensa dessas nações.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-10`; cenário com INGLATERRA 1 e HOLANDA 5 (limite) para validar o teto.
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem. 3) Conferir as trilhas de recompensa e o limite 5.
- **Resultado esperado:** Ativações na ordem: NAVAL/INGLATERRA → OESTE; NAVAL/FRANCA → NORTE; PIRATA/FRAGATA → SUL. Quem tem INGLATERRA > 0 ganha +1 INGLATERRA; quem tem HOLANDA > 0 ganha +1 HOLANDA; limite da trilha respeitado (5); quem não tem não muda.
- **Observações:** Pendência: `significado-temporal-final-do-turno`.
- **Pendências do catálogo:** `significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento10ForteNoCrimeAumentaRecompensasComOutroCenario`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-11 — `CARTA-EVENTO-11` · Alto mar

- **Carta / efeito:** `TEMPESTADE` — momento `DURANTE_TURNOS` — intensidade `1`
- **Ativações (ordem do topo para baixo):** PIRATA/ESCUNA → OESTE; NAVAL/ESPANHA → NORTE; NAVAL/INGLATERRA → SUL
- **Objetivo:** Validar Alto mar — tempestade de intensidade 1.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-11`; ter um capitão no mar (zona diferente de Z04/Tortuga) e outro atracado (PT-06); anotar ações.
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem. 3) No início do turno do capitão no mar, conferir a perda de 1 ação. 4) Ao terminar o turno no mar, conferir o teste de Navegação e 1 impacto reduzido por sucessos. 5) Confirmar que o capitão atracado não sofre o efeito.
- **Resultado esperado:** Ativações na ordem: PIRATA/ESCUNA → OESTE; NAVAL/ESPANHA → NORTE; NAVAL/INGLATERRA → SUL. Intensidade 1: capitão no mar perde 1 ação no início do turno (exceto zona Z04/Tortuga ou habilidade IGNORAR_TEMPESTADES) e, ao terminar o turno fora de porto, sofre 1 impacto reduzido por sucessos de Navegação.
- **Observações:** Pendências: `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos`.
- **Pendências do catálogo:** `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento11AltoMarAplicaTempestadeDeIntensidade1`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-12 — `CARTA-EVENTO-12` · Depressão tropical

- **Carta / efeito:** `TEMPESTADE` — momento `DURANTE_TURNOS` — intensidade `3`
- **Ativações (ordem do topo para baixo):** PIRATA/FRAGATA → OESTE; NAVAL/HOLANDA → NORTE; NAVAL/ESPANHA → SUL
- **Objetivo:** Validar Depressão tropical — tempestade de intensidade 3.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-12`; capitão no mar e outro atracado; anotar ações.
- **Passos:** 1) Escolher o evento. 2) Observar ativações na ordem. 3) Conferir perda de 1 ação no mar e, no fim do turno no mar, 3 impactos reduzidos por sucessos de Navegação.
- **Resultado esperado:** Ativações na ordem: PIRATA/FRAGATA → OESTE; NAVAL/HOLANDA → NORTE; NAVAL/ESPANHA → SUL. Intensidade 3: perde 1 ação no início do turno no mar e sofre 3 impactos ao terminar o turno fora de porto, reduzidos por sucessos de Navegação.
- **Observações:** Pendências: `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos`.
- **Pendências do catálogo:** `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento12DepressaoTropicalAplicaTempestadeDeIntensidade3`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-13 — `CARTA-EVENTO-13` · Furacão

- **Carta / efeito:** `TEMPESTADE` — momento `DURANTE_TURNOS` — intensidade `5`
- **Ativações (ordem do topo para baixo):** NAVAL/FRANCA → NORTE; NAVAL/HOLANDA → SUL; PIRATA/ESCUNA → LESTE
- **Objetivo:** Validar Furacão — tempestade de intensidade 5.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-13`; capitão no mar e outro atracado; anotar ações.
- **Passos:** 1) Escolher o evento. 2) Observar ativações na ordem. 3) Conferir perda de 1 ação no mar e, no fim do turno no mar, 5 impactos reduzidos por sucessos de Navegação.
- **Resultado esperado:** Ativações na ordem: NAVAL/FRANCA → NORTE; NAVAL/HOLANDA → SUL; PIRATA/ESCUNA → LESTE. Intensidade 5: perde 1 ação no início do turno no mar e sofre 5 impactos ao terminar o turno fora de porto, reduzidos por sucessos de Navegação.
- **Observações:** Pendências: `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos`.
- **Pendências do catálogo:** `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento13FuracaoAplicaTempestadeDeIntensidade5`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-14 — `CARTA-EVENTO-14` · Tempestade violenta

- **Carta / efeito:** `TEMPESTADE` — momento `DURANTE_TURNOS` — intensidade `4`
- **Ativações (ordem do topo para baixo):** NAVAL/INGLATERRA → NORTE; NAVAL/FRANCA → SUL; PIRATA/FRAGATA → LESTE
- **Objetivo:** Validar Tempestade violenta — tempestade de intensidade 4.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-14`; capitão no mar e outro atracado; anotar ações.
- **Passos:** 1) Escolher o evento. 2) Observar ativações na ordem. 3) Conferir perda de 1 ação no mar e, no fim do turno no mar, 4 impactos reduzidos por sucessos de Navegação.
- **Resultado esperado:** Ativações na ordem: NAVAL/INGLATERRA → NORTE; NAVAL/FRANCA → SUL; PIRATA/FRAGATA → LESTE. Intensidade 4: perde 1 ação no início do turno no mar e sofre 4 impactos ao terminar o turno fora de porto, reduzidos por sucessos de Navegação.
- **Observações:** Pendências: `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos`.
- **Pendências do catálogo:** `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento14TempestadeViolentaAplicaTempestadeDeIntensidade4`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-15 — `CARTA-EVENTO-15` · Vendaval forte

- **Carta / efeito:** `TEMPESTADE` — momento `DURANTE_TURNOS` — intensidade `2`
- **Ativações (ordem do topo para baixo):** NAVAL/INGLATERRA → SUL; NAVAL/HOLANDA → LESTE; PIRATA/FRAGATA → OESTE
- **Objetivo:** Validar Vendaval forte — tempestade de intensidade 2.
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-15`; capitão no mar e outro atracado; anotar ações.
- **Passos:** 1) Escolher o evento. 2) Observar ativações na ordem. 3) Conferir perda de 1 ação no mar e, no fim do turno no mar, 2 impactos reduzidos por sucessos de Navegação.
- **Resultado esperado:** Ativações na ordem: NAVAL/INGLATERRA → SUL; NAVAL/HOLANDA → LESTE; PIRATA/FRAGATA → OESTE. Intensidade 2: perde 1 ação no início do turno no mar e sofre 2 impactos ao terminar o turno fora de porto, reduzidos por sucessos de Navegação.
- **Observações:** Pendências: `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos`.
- **Pendências do catálogo:** `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento15VendavalForteAplicaTempestadeDeIntensidade2`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-16 — `CARTA-EVENTO-16` · Clemência

- **Carta / efeito:** `CLEMENCIA` — momento `DURANTE_TURNOS`
- **Ativações (ordem do topo para baixo):** NAVAL/FRANCA → SUL; NAVAL/ESPANHA → LESTE; PIRATA/ESCUNA → OESTE
- **Objetivo:** Validar Clemência: perdão de 5 ouros por uma nação com até uma recompensa no próximo turno (cenário com zero recompensas).
- **Preparação:** PT-01; PT-02 escolher `CARTA-EVENTO-16`; cenário sem recompensas e outro com exatamente 1 recompensa e ≥5 ouros.
- **Passos:** 1) Escolher o evento. 2) Observar as 3 ativações na ordem. 3) Testar `PAGAR_PERDAO` sem recompensa (não deve conceder perdão) e com 1 recompensa (remove 1 nível por 5 ouros, sem consumir ação).
- **Resultado esperado:** Ativações na ordem: NAVAL/FRANCA → SUL; NAVAL/ESPANHA → LESTE; PIRATA/ESCUNA → OESTE. Com zero recompensas não há perdão efetivo; com 1 recompensa, paga 5 ouros e remove 1 nível da nação escolhida, sem consumir ação e uma vez por jogador.
- **Observações:** Pendências: `momento-pagamento,condicao-zero-recompensa,interacao-perdoes-cartas`.
- **Pendências do catálogo:** `momento-pagamento, condicao-zero-recompensa, interacao-perdoes-cartas, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoCartaResolucaoTest.cartaEvento16ClemenciaPermitePerdaoComZeroRecompensas`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-17 — `CARTA-NPC-01` · Philip van Almonde

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N01`
- **NPC:** Philip van Almonde — NAVAL — nação `HOLANDA` — embarcação `FRAGATA` — zona `Z12` (Curaçao) — Navegação 3 / Rastrear 3 / Liderança 2 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N01 (Philip van Almonde) no fim da rodada atual na zona Z12 (Curaçao).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-01`. Opcional: já ter um NPC da mesma chave (`NAVAL:HOLANDA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z12` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N01`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N01` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z12` (Curaçao) com capitão **Philip van Almonde**, categoria `NAVAL`, nação `HOLANDA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 3 / Liderança 2. Se já há NPC da mesma chave `NAVAL:HOLANDA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-18 — `CARTA-NPC-02` · Hendrick Gravê

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N02`
- **NPC:** Hendrick Gravê — NAVAL — nação `HOLANDA` — embarcação `FRAGATA` — zona `Z13` (St. Maarten) — Navegação 3 / Rastrear 2 / Liderança 3 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N02 (Hendrick Gravê) no fim da rodada atual na zona Z13 (St. Maarten).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-02`. Opcional: já ter um NPC da mesma chave (`NAVAL:HOLANDA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z13` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N02`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N02` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z13` (St. Maarten) com capitão **Hendrick Gravê**, categoria `NAVAL`, nação `HOLANDA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 2 / Liderança 3. Se já há NPC da mesma chave `NAVAL:HOLANDA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-19 — `CARTA-NPC-03` · Pieter Gilles Schey

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N03`
- **NPC:** Pieter Gilles Schey — NAVAL — nação `HOLANDA` — embarcação `FRAGATA` — zona `Z12` (Curaçao) — Navegação 2 / Rastrear 2 / Liderança 3 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N03 (Pieter Gilles Schey) no fim da rodada atual na zona Z12 (Curaçao).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-03`. Opcional: já ter um NPC da mesma chave (`NAVAL:HOLANDA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z12` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N03`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N03` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z12` (Curaçao) com capitão **Pieter Gilles Schey**, categoria `NAVAL`, nação `HOLANDA`, embarcação `FRAGATA` e perícias Navegação 2 / Rastrear 2 / Liderança 3. Se já há NPC da mesma chave `NAVAL:HOLANDA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-20 — `CARTA-NPC-04` · Barba Negra

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N04`
- **NPC:** Barba Negra — PIRATA — nação `DESCONHECIDA` — embarcação `FRAGATA` — zona `Z09` (Port Royal) — Navegação 3 / Rastrear 3 / Liderança 3 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N04 (Barba Negra) no fim da rodada atual na zona Z09 (Port Royal).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-04`. Opcional: já ter um NPC da mesma chave (`PIRATA:FRAGATA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z09` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N04`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N04` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z09` (Port Royal) com capitão **Barba Negra**, categoria `PIRATA`, nação `DESCONHECIDA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 3 / Liderança 3. Se já há NPC da mesma chave `PIRATA:FRAGATA`, o anterior vai para a pilha.
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-21 — `CARTA-NPC-05` · Laurens de Graaf

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N05`
- **NPC:** Laurens de Graaf — PIRATA — nação `DESCONHECIDA` — embarcação `ESCUNA` — zona `Z12` (Curaçao) — Navegação 3 / Rastrear 1 / Liderança 3 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N05 (Laurens de Graaf) no fim da rodada atual na zona Z12 (Curaçao).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-05`. Opcional: já ter um NPC da mesma chave (`PIRATA:ESCUNA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z12` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N05`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N05` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z12` (Curaçao) com capitão **Laurens de Graaf**, categoria `PIRATA`, nação `DESCONHECIDA`, embarcação `ESCUNA` e perícias Navegação 3 / Rastrear 1 / Liderança 3. Se já há NPC da mesma chave `PIRATA:ESCUNA`, o anterior vai para a pilha.
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `identidade-laurens-de-graaf, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-22 — `CARTA-NPC-06` · “Grande Bem” Avery

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N06`
- **NPC:** “Grande Bem” Avery — PIRATA — nação `DESCONHECIDA` — embarcação `ESCUNA` — zona `Z15` (St. John) — Navegação 2 / Rastrear 3 / Liderança 3 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N06 (“Grande Bem” Avery) no fim da rodada atual na zona Z15 (St. John).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-06`. Opcional: já ter um NPC da mesma chave (`PIRATA:ESCUNA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z15` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N06`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N06` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z15` (St. John) com capitão **“Grande Bem” Avery**, categoria `PIRATA`, nação `DESCONHECIDA`, embarcação `ESCUNA` e perícias Navegação 2 / Rastrear 3 / Liderança 3. Se já há NPC da mesma chave `PIRATA:ESCUNA`, o anterior vai para a pilha.
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-23 — `CARTA-NPC-07` · Juan Guartem

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N07`
- **NPC:** Juan Guartem — PIRATA — nação `DESCONHECIDA` — embarcação `FRAGATA` — zona `Z07` (Santo Domingo) — Navegação 3 / Rastrear 2 / Liderança 3 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N07 (Juan Guartem) no fim da rodada atual na zona Z07 (Santo Domingo).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-07`. Opcional: já ter um NPC da mesma chave (`PIRATA:FRAGATA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z07` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N07`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N07` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z07` (Santo Domingo) com capitão **Juan Guartem**, categoria `PIRATA`, nação `DESCONHECIDA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 2 / Liderança 3. Se já há NPC da mesma chave `PIRATA:FRAGATA`, o anterior vai para a pilha.
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-24 — `CARTA-NPC-08` · Benjamim Hornigold

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N08`
- **NPC:** Benjamim Hornigold — PIRATA — nação `DESCONHECIDA` — embarcação `FRAGATA` — zona `Z06` (Basse-Terre) — Navegação 2 / Rastrear 3 / Liderança 2 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N08 (Benjamim Hornigold) no fim da rodada atual na zona Z06 (Basse-Terre).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-08`. Opcional: já ter um NPC da mesma chave (`PIRATA:FRAGATA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z06` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N08`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N08` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z06` (Basse-Terre) com capitão **Benjamim Hornigold**, categoria `PIRATA`, nação `DESCONHECIDA`, embarcação `FRAGATA` e perícias Navegação 2 / Rastrear 3 / Liderança 2. Se já há NPC da mesma chave `PIRATA:FRAGATA`, o anterior vai para a pilha.
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-25 — `CARTA-NPC-09` · Laurens de Graaf

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N09`
- **NPC:** Laurens de Graaf — PIRATA — nação `DESCONHECIDA` — embarcação `ESCUNA` — zona `Z01` (Nassau) — Navegação 3 / Rastrear 2 / Liderança 2 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N09 (Laurens de Graaf) no fim da rodada atual na zona Z01 (Nassau).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-09`. Opcional: já ter um NPC da mesma chave (`PIRATA:ESCUNA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z01` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N09`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N09` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z01` (Nassau) com capitão **Laurens de Graaf**, categoria `PIRATA`, nação `DESCONHECIDA`, embarcação `ESCUNA` e perícias Navegação 3 / Rastrear 2 / Liderança 2. Se já há NPC da mesma chave `PIRATA:ESCUNA`, o anterior vai para a pilha.
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `identidade-laurens-de-graaf, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-26 — `CARTA-NPC-10` · Manuel de Velasco

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N10`
- **NPC:** Manuel de Velasco — NAVAL — nação `ESPANHA` — embarcação `FRAGATA` — zona `Z10` (Cartagena) — Navegação 3 / Rastrear 3 / Liderança 3 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N10 (Manuel de Velasco) no fim da rodada atual na zona Z10 (Cartagena).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-10`. Opcional: já ter um NPC da mesma chave (`NAVAL:ESPANHA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z10` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N10`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N10` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z10` (Cartagena) com capitão **Manuel de Velasco**, categoria `NAVAL`, nação `ESPANHA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 3 / Liderança 3. Se já há NPC da mesma chave `NAVAL:ESPANHA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-27 — `CARTA-NPC-11` · José Chacon

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N11`
- **NPC:** José Chacon — NAVAL — nação `ESPANHA` — embarcação `FRAGATA` — zona `Z02` (Havana) — Navegação 3 / Rastrear 2 / Liderança 1 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N11 (José Chacon) no fim da rodada atual na zona Z02 (Havana).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-11`. Opcional: já ter um NPC da mesma chave (`NAVAL:ESPANHA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z02` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N11`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N11` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z02` (Havana) com capitão **José Chacon**, categoria `NAVAL`, nação `ESPANHA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 2 / Liderança 1. Se já há NPC da mesma chave `NAVAL:ESPANHA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-28 — `CARTA-NPC-12` · Blas de Lezo y Olavarrieta

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N12`
- **NPC:** Blas de Lezo y Olavarrieta — NAVAL — nação `ESPANHA` — embarcação `FRAGATA` — zona `Z11` (Caracas) — Navegação 2 / Rastrear 3 / Liderança 4 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N12 (Blas de Lezo y Olavarrieta) no fim da rodada atual na zona Z11 (Caracas).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-12`. Opcional: já ter um NPC da mesma chave (`NAVAL:ESPANHA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z11` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N12`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N12` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z11` (Caracas) com capitão **Blas de Lezo y Olavarrieta**, categoria `NAVAL`, nação `ESPANHA`, embarcação `FRAGATA` e perícias Navegação 2 / Rastrear 3 / Liderança 4. Se já há NPC da mesma chave `NAVAL:ESPANHA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-29 — `CARTA-NPC-13` · Abraham Guitton

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N13`
- **NPC:** Abraham Guitton — NAVAL — nação `FRANCA` — embarcação `FRAGATA` — zona `Z05` (Petite Goave) — Navegação 3 / Rastrear 2 / Liderança 2 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N13 (Abraham Guitton) no fim da rodada atual na zona Z05 (Petite Goave).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-13`. Opcional: já ter um NPC da mesma chave (`NAVAL:FRANCA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z05` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N13`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N13` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z05` (Petite Goave) com capitão **Abraham Guitton**, categoria `NAVAL`, nação `FRANCA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 2 / Liderança 2. Se já há NPC da mesma chave `NAVAL:FRANCA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-30 — `CARTA-NPC-14` · Pierre LeMoyne

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N14`
- **NPC:** Pierre LeMoyne — NAVAL — nação `FRANCA` — embarcação `FRAGATA` — zona `Z06` (Basse-Terre) — Navegação 3 / Rastrear 3 / Liderança 2 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N14 (Pierre LeMoyne) no fim da rodada atual na zona Z06 (Basse-Terre).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-14`. Opcional: já ter um NPC da mesma chave (`NAVAL:FRANCA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z06` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N14`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N14` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z06` (Basse-Terre) com capitão **Pierre LeMoyne**, categoria `NAVAL`, nação `FRANCA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 3 / Liderança 2. Se já há NPC da mesma chave `NAVAL:FRANCA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-31 — `CARTA-NPC-15` · Jean Bart

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N15`
- **NPC:** Jean Bart — NAVAL — nação `FRANCA` — embarcação `FRAGATA` — zona `Z04` (Tortuga) — Navegação 2 / Rastrear 2 / Liderança 4 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N15 (Jean Bart) no fim da rodada atual na zona Z04 (Tortuga).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-15`. Opcional: já ter um NPC da mesma chave (`NAVAL:FRANCA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z04` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N15`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N15` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z04` (Tortuga) com capitão **Jean Bart**, categoria `NAVAL`, nação `FRANCA`, embarcação `FRAGATA` e perícias Navegação 2 / Rastrear 2 / Liderança 4. Se já há NPC da mesma chave `NAVAL:FRANCA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-32 — `CARTA-NPC-16` · Chaloner Ogle

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N16`
- **NPC:** Chaloner Ogle — NAVAL — nação `INGLATERRA` — embarcação `FRAGATA` — zona `Z03` (Old Providence) — Navegação 4 / Rastrear 1 / Liderança 2 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N16 (Chaloner Ogle) no fim da rodada atual na zona Z03 (Old Providence).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-16`. Opcional: já ter um NPC da mesma chave (`NAVAL:INGLATERRA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z03` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N16`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N16` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z03` (Old Providence) com capitão **Chaloner Ogle**, categoria `NAVAL`, nação `INGLATERRA`, embarcação `FRAGATA` e perícias Navegação 4 / Rastrear 1 / Liderança 2. Se já há NPC da mesma chave `NAVAL:INGLATERRA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-33 — `CARTA-NPC-17` · Willian Rhett

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N17`
- **NPC:** Willian Rhett — NAVAL — nação `INGLATERRA` — embarcação `FRAGATA` — zona `Z14` (Bridgetown) — Navegação 2 / Rastrear 2 / Liderança 4 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N17 (Willian Rhett) no fim da rodada atual na zona Z14 (Bridgetown).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-17`. Opcional: já ter um NPC da mesma chave (`NAVAL:INGLATERRA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z14` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N17`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N17` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z14` (Bridgetown) com capitão **Willian Rhett**, categoria `NAVAL`, nação `INGLATERRA`, embarcação `FRAGATA` e perícias Navegação 2 / Rastrear 2 / Liderança 4. Se já há NPC da mesma chave `NAVAL:INGLATERRA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-EVT-34 — `CARTA-NPC-18` · Robert Maynard

- **Carta / efeito:** `NPC_ENTRADA` — entrada de NPC `N18`
- **NPC:** Robert Maynard — NAVAL — nação `INGLATERRA` — embarcação `FRAGATA` — zona `Z01` (Nassau) — Navegação 3 / Rastrear 3 / Liderança 3 — rodada `0`
- **Objetivo:** Validar o agendamento e a entrada do NPC N18 (Robert Maynard) no fim da rodada atual na zona Z01 (Nassau).
- **Preparação:** PT-01; PT-02 escolher `CARTA-NPC-18`. Opcional: já ter um NPC da mesma chave (`NAVAL:INGLATERRA`) ativo, ou a nação em guerra, para validar empilhamento/Man-o-War; posicionar um capitão jogador na zona `Z01` para testar o encontro/rastreio.
- **Passos:** 1) Escolher o evento da rodada. 2) Jogar até o final da rodada atual (todos os jogadores passam — PT-13). 3) Conferir a entrada do NPC (`N18`) na zona indicada. 4) Conferir capitão, categoria, nação, embarcação e perícias. 5) Se já houver NPC da mesma chave, conferir que o anterior foi para a pilha e o novo assumiu. 6) Mover um capitão para a zona e testar rastreio/encontro/combate.
- **Resultado esperado:** O NPC `N18` é agendado para o fim da rodada atual (`rodada<=0`) e entra na zona `Z01` (Nassau) com capitão **Robert Maynard**, categoria `NAVAL`, nação `INGLATERRA`, embarcação `FRAGATA` e perícias Navegação 3 / Rastrear 3 / Liderança 3. Se já há NPC da mesma chave `NAVAL:INGLATERRA`, o anterior vai para a pilha; se a nação estiver em guerra, o naval entra como Man-o-War.
- **Regra especial (catálogo):** `rastrear-elevado-por-recompensa-da-nacao`
- **Observações:** O valor `rodada=0` no catálogo agenda a entrada para o fim da rodada atual.
- **Pendências do catálogo:** `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos`
- **Evidência automatizada:** `EventoNpcTest.eventoDeNpcAgendaEntradaNoFimDaRodadaEPrespeitaGuerra` / `EventoNpcTest.entradaSubstituicaoLimiteEPilhaDeNpcs`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________

## 5.2 Família GLORIA — 70 cartas (54 de uso + 16 especialistas)

As cartas **01–54** são cartas de uso: adicionadas à mão pelo modo teste (**PT-03**) ou sacadas ao ganhar glória; o limite da mão é **4** (a 5ª exige descarte antes de qualquer uso); são usadas com **Turno → Usar carta de glória** (`USAR_CARTA_GLORIA {"carta":"<ID>"}`) somente nas **janelas** indicadas no catálogo (`FORA_COMBATE`, `COMBATE_NAVAL`, `COMBATE_TRIPULACAO`, `ATAQUE_MERCANTE`). Usar fora da janela ou efeito não implementado/sem dados provoca rejeição (`EFEITO_NAO_IMPLEMENTADO`/`EFEITO_PLACEHOLDER`).

As cartas **55–70** são **especialistas**: não são usadas da mão; são **contratadas** no porto indicado (`local`) via **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"<ID>"}`), com teste de **Liderança**: sucesso contrata grátis; falha permite pagar **2 ouros** ou desistir. Não se pode contratar dois especialistas do mesmo tipo nem a mesma carta duas vezes; o especialista fica público no tabuleiro.

Muitos efeitos dependem de estado de outro jogador (no mar, pirata, com especialista, com cartas de glória etc.) — monte o cenário com **PT-14**.

**Evidências automatizadas: `GloriaCartasTest` (cada uma das 70 cartas), `GloriaEspecialistaTest` (contratação, janelas, passivos) e `CombateNavalTest`/`AtaqueMercante*Test` (janelas de combate/ataque).**

### Índice de casos

| CT | Carta | Nome | Efeito / tipo | Status |
|---|---|---|---|---|
| CT-GLO-01 | `CARTA-GLORIA-01` | Aprendiz adepto | `APRENDIZ_ADEPTO` | ☐ |
| CT-GLO-02 | `CARTA-GLORIA-02` | Sobrevivente | `SOBREVIVENTE` | ☐ |
| CT-GLO-03 | `CARTA-GLORIA-03` | Acumular em qualquer porto | `ACUMULAR_EM_QUALQUER_PORTO` | ☐ |
| CT-GLO-04 | `CARTA-GLORIA-04` | Contrabando | `CONTRABANDO` | ☐ |
| CT-GLO-05 | `CARTA-GLORIA-05` | Motim | `MOTIM` | ☐ |
| CT-GLO-06 | `CARTA-GLORIA-06` | Exploração hábil | `EXPLORACAO_HABIL` | ☐ |
| CT-GLO-07 | `CARTA-GLORIA-07` | Falsas acusações | `FALSAS_ACUSACOES` | ☐ |
| CT-GLO-08 | `CARTA-GLORIA-08` | Tramar | `TRAMAR` | ☐ |
| CT-GLO-09 | `CARTA-GLORIA-09` | Motim | `MOTIM` | ☐ |
| CT-GLO-10 | `CARTA-GLORIA-10` | O azarado | `O_AZARADO` | ☐ |
| CT-GLO-11 | `CARTA-GLORIA-11` | Traído | `TRAIDO` | ☐ |
| CT-GLO-12 | `CARTA-GLORIA-12` | Neblina | `NEBLINA` | ☐ |
| CT-GLO-13 | `CARTA-GLORIA-13` | Escolta | `ESCOLTA` | ☐ |
| CT-GLO-14 | `CARTA-GLORIA-14` | Reparos emergenciais | `REPAROS_EMERGENCIAIS` | ☐ |
| CT-GLO-15 | `CARTA-GLORIA-15` | Brindem rapazes | `BRINDEM_RAPAZES` | ☐ |
| CT-GLO-16 | `CARTA-GLORIA-16` | Presa fácil | `PRESA_FACIL` | ☐ |
| CT-GLO-17 | `CARTA-GLORIA-17` | Rerrolar combate de tripulação | `RERROLAR_COMBATE_DE_TRIPULACAO` | ☐ |
| CT-GLO-18 | `CARTA-GLORIA-18` | Rerrolar combate de tripulação | `RERROLAR_COMBATE_DE_TRIPULACAO` | ☐ |
| CT-GLO-19 | `CARTA-GLORIA-19` | Escolta | `ESCOLTA` | ☐ |
| CT-GLO-20 | `CARTA-GLORIA-20` | Presa fácil | `PRESA_FACIL` | ☐ |
| CT-GLO-21 | `CARTA-GLORIA-21` | Rerrolar combate de tripulação | `RERROLAR_COMBATE_DE_TRIPULACAO` | ☐ |
| CT-GLO-22 | `CARTA-GLORIA-22` | Perdoar | `PERDOAR` | ☐ |
| CT-GLO-23 | `CARTA-GLORIA-23` | Malandragem | `MALANDRAGEM` | ☐ |
| CT-GLO-24 | `CARTA-GLORIA-24` | Navegar perfeitamente | `NAVEGAR_PERFEITAMENTE` | ☐ |
| CT-GLO-25 | `CARTA-GLORIA-25` | Navegar perfeitamente | `NAVEGAR_PERFEITAMENTE` | ☐ |
| CT-GLO-26 | `CARTA-GLORIA-26` | Perdoar | `PERDOAR` | ☐ |
| CT-GLO-27 | `CARTA-GLORIA-27` | Rerrolar canhão | `RERROLAR_CANHAO` | ☐ |
| CT-GLO-28 | `CARTA-GLORIA-28` | Recarga rápida | `RECARGA_RAPIDA` | ☐ |
| CT-GLO-29 | `CARTA-GLORIA-29` | Rerrolar navegação | `RERROLAR_NAVEGACAO` | ☐ |
| CT-GLO-30 | `CARTA-GLORIA-30` | Recarga rápida | `RECARGA_RAPIDA` | ☐ |
| CT-GLO-31 | `CARTA-GLORIA-31` | Tiro frouxo | `TIRO_FROUXO` | ☐ |
| CT-GLO-32 | `CARTA-GLORIA-32` | Evitar abordagem | `EVITAR_ABORDAGEM` | ☐ |
| CT-GLO-33 | `CARTA-GLORIA-33` | Rerrolar canhão | `RERROLAR_CANHAO` | ☐ |
| CT-GLO-34 | `CARTA-GLORIA-34` | Rajada de vento | `RAJADA_DE_VENTO` | ☐ |
| CT-GLO-35 | `CARTA-GLORIA-35` | Rerrolar canhão | `RERROLAR_CANHAO` | ☐ |
| CT-GLO-36 | `CARTA-GLORIA-36` | Neblina | `NEBLINA` | ☐ |
| CT-GLO-37 | `CARTA-GLORIA-37` | Navio com uma história | `NAVIO_COM_UMA_HISTORIA` | ☐ |
| CT-GLO-38 | `CARTA-GLORIA-38` | Amizade conveniente | `AMIZADE_CONVENIENTE` | ☐ |
| CT-GLO-39 | `CARTA-GLORIA-39` | Vítima de influência | `VITIMA_DE_INFLUENCIA` | ☐ |
| CT-GLO-40 | `CARTA-GLORIA-40` | Navio com uma história | `NAVIO_COM_UMA_HISTORIA` | ☐ |
| CT-GLO-41 | `CARTA-GLORIA-41` | Diário do capitão | `DIARIO_DO_CAPITAO` | ☐ |
| CT-GLO-42 | `CARTA-GLORIA-42` | Suborno no mar | `SUBORNO_NO_MAR` | ☐ |
| CT-GLO-43 | `CARTA-GLORIA-43` | Grande escapada | `GRANDE_ESCAPADA` | ☐ |
| CT-GLO-44 | `CARTA-GLORIA-44` | Acabar com o rum | `ACABAR_COM_O_RUM` | ☐ |
| CT-GLO-45 | `CARTA-GLORIA-45` | Diário do capitão | `DIARIO_DO_CAPITAO` | ☐ |
| CT-GLO-46 | `CARTA-GLORIA-46` | Salve o que puder | `SALVE_O_QUE_PUDER` | ☐ |
| CT-GLO-47 | `CARTA-GLORIA-47` | Exploração hábil | `EXPLORACAO_HABIL` | ☐ |
| CT-GLO-48 | `CARTA-GLORIA-48` | Novos truques | `NOVOS_TRUQUES` | ☐ |
| CT-GLO-49 | `CARTA-GLORIA-49` | Interrogar | `INTERROGAR` | ☐ |
| CT-GLO-50 | `CARTA-GLORIA-50` | Atividade naval | `ATIVIDADE_NAVAL` | ☐ |
| CT-GLO-51 | `CARTA-GLORIA-51` | Atividade naval | `ATIVIDADE_NAVAL` | ☐ |
| CT-GLO-52 | `CARTA-GLORIA-52` | Ele foi por ali | `ELE_FOI_POR_ALI` | ☐ |
| CT-GLO-53 | `CARTA-GLORIA-53` | Perdoar | `PERDOAR` | ☐ |
| CT-GLO-54 | `CARTA-GLORIA-54` | Rerrolar navegação | `RERROLAR_NAVEGACAO` | ☐ |
| CT-GLO-55 | `CARTA-GLORIA-55` | Comissário: Luis Moreno | `COMISSARIO_DE_BORDO` | ☐ |
| CT-GLO-56 | `CARTA-GLORIA-56` | Comissário: Adrien van Obdam | `COMISSARIO_DE_BORDO` | ☐ |
| CT-GLO-57 | `CARTA-GLORIA-57` | Médico: Adrien van Obdam | `MEDICO_DO_NAVIO` | ☐ |
| CT-GLO-58 | `CARTA-GLORIA-58` | Mestre em velejar: Floris Maet | `MESTRE_EM_VELEJAR` | ☐ |
| CT-GLO-59 | `CARTA-GLORIA-59` | Mestre em velejar: François de la Charette | `MESTRE_EM_VELEJAR` | ☐ |
| CT-GLO-60 | `CARTA-GLORIA-60` | Médico: David Byfield | `MEDICO_DO_NAVIO` | ☐ |
| CT-GLO-61 | `CARTA-GLORIA-61` | Mestre das armas: Joseph Hays | `MESTRE_DAS_ARMAS` | ☐ |
| CT-GLO-62 | `CARTA-GLORIA-62` | Carpinteiro: Diego Pérez | `MESTRE_CARPINTEIRO` | ☐ |
| CT-GLO-63 | `CARTA-GLORIA-63` | Carpinteiro: Andrew Cobb | `MESTRE_CARPINTEIRO` | ☐ |
| CT-GLO-64 | `CARTA-GLORIA-64` | Mestre das armas: Jacques Bonnaire | `MESTRE_DAS_ARMAS` | ☐ |
| CT-GLO-65 | `CARTA-GLORIA-65` | Mestre atirador: Ramón de Rojas | `MESTRE_ATIRADOR` | ☐ |
| CT-GLO-66 | `CARTA-GLORIA-66` | Mestre atirador: Jacob Rapenburgh | `MESTRE_ATIRADOR` | ☐ |
| CT-GLO-67 | `CARTA-GLORIA-67` | Observador: Kofi Brunsveldt | `OBSERVADOR` | ☐ |
| CT-GLO-68 | `CARTA-GLORIA-68` | Observador: Julien Dubois | `OBSERVADOR` | ☐ |
| CT-GLO-69 | `CARTA-GLORIA-69` | Capitão atirador: Raúl de Torres | `CAPITAO_ATIRADOR` | ☐ |
| CT-GLO-70 | `CARTA-GLORIA-70` | Capitão atirador: John Mitchell | `CAPITAO_ATIRADOR` | ☐ |

### Casos de teste


#### CT-GLO-01 — `CARTA-GLORIA-01` · Aprendiz adepto

- **Efeito:** `APRENDIZ_ADEPTO` — janelas `FORA_COMBATE,COMBATE_NAVAL,COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Objetivo:** Repetir o efeito textual da última carta de glória usada por outro jogador.
- **Preparação:** PT-01; PT-03 adicionar a carta ao jogador humano; fazer o outro jogador usar antes uma carta elegível (ex.: `CARTA-GLORIA-24` — Navegar perfeitamente — em janela FORA_COMBATE).
- **Passos:** 1) No seu turno (fora de combate), usar a carta (`USAR_CARTA_GLORIA {"carta":"CARTA-GLORIA-01"}`). 2) Observar o resultado (`cartaRepetida`, `efeitoRepetido`). 3) Confirmar que o efeito copiado foi reaplicado. 4) Repetir tentando copiar `APRENDIZ_ADEPTO` ou uma carta de especialista.
- **Resultado esperado:** Repete o efeito da última carta usada por outro jogador (não pode ser `APRENDIZ_ADEPTO` nem especialista); rejeita se não houve uso anterior; se o efeito repetido abrir escolha pendente, ela é propagada; a carta é consumida.
- **Observações:** Pendência: `elegibilidade-efeitos-permanentes,custos-escolhas`.
- **Pendências do catálogo:** `elegibilidade-efeitos-permanentes, custos-escolhas`
- **Evidência automatizada:** `GloriaCartasTest.carta01AprendizAdeptoRepeteEfeitoDeOutroJogador`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-02 — `CARTA-GLORIA-02` · Sobrevivente

- **Efeito:** `SOBREVIVENTE` — janelas `FORA_COMBATE`
- **Objetivo:** Conservar o capitão após a morte e retomar no próximo turno com escuna/caravela no porto de origem.
- **Preparação:** PT-01; PT-03 adicionar a carta. Preparar uma derrota que mataria o capitão: ex.: zerar a tripulação (perder combate de tripulação) ou naufragar/perder combate.
- **Passos:** 1) Usar a carta (deve retornar `protegido=true`). 2) Provocar a morte do capitão (combate de tripulação perdido com tripulação 0, naufrágio ou falha de teste de morte). 3) Verificar que a morte não ocorre e a tripulação mínima fica 1. 4) Verificar evento `GLORIA`. 5) Avançar turnos e verificar a retomada no porto de origem.
- **Resultado esperado:** A proteção é consumida na primeira morte; o capitão é conservado com tripulação mínima 1; registra evento `GLORIA`. O detalhe de reinício com escuna/caravela no porto de origem está pendente no domínio.
- **Observações:** Pendência: `bens-navio-perdido`. Evidência automatizada valida apenas a não-morte do capitão.
- **Pendências do catálogo:** `bens-navio-perdido`
- **Evidência automatizada:** `GloriaCartasTest.carta02SobreviventeConservaCapitaoAposDerrota`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-03 — `CARTA-GLORIA-03` · Acumular em qualquer porto

- **Efeito:** `ACUMULAR_EM_QUALQUER_PORTO` — janelas `FORA_COMBATE`
- **Objetivo:** Permitir enterrar ouro em ação de porto fora do porto de origem.
- **Preparação:** PT-01; PT-06 atracar em porto diferente do porto de origem do capitão (ex.: P02 — Havana); PT-04 adicionar 10 ouros; PT-03 adicionar a carta.
- **Passos:** 1) Antes de usar, tentar **Enterrar ouro** (deve ser rejeitado fora do porto de origem). 2) Usar a carta. 3) Confirmar o porto retornado no resultado. 4) **Porto → Enterrar ouro** de 5 ouros (`ACAO_PORTO {"atividade":"ENTERRAR_OURO","quantidade":5}`). 5) Tentar enterrar novamente.
- **Resultado esperado:** Após o uso, permite enterrar ouro no porto atual (1 ação), somando 5 ao ouro enterrado; a permissão é consumida no enterro (novo enterro exige novo uso). Rejeitado se não estiver em porto.
- **Observações:** Pendências: `recuperacao-posterior,interacao-locais`.
- **Pendências do catálogo:** `recuperacao-posterior, interacao-locais`
- **Evidência automatizada:** `GloriaCartasTest.carta03AcumularEmQualquerPortoPermiteEnterrarOuro`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-04 — `CARTA-GLORIA-04` · Contrabando

- **Efeito:** `CONTRABANDO` — janelas `FORA_COMBATE`
- **Objetivo:** Testar Influência na venda e aplicar bônus por sucesso / perda de carga na falha.
- **Preparação:** PT-01; atracar em porto; PT-05 adicionar 2 cargas da mercadoria em demanda no porto; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta (executa teste de **Influência**). 2) Em sucesso, **Porto → Vender** as 2 cargas. 3) Conferir o total recebido (base + bônus `2 × sucessos × cargas vendidas`). 4) Em falha, conferir o descarte de 1 carga aleatória.
- **Resultado esperado:** Sucesso → guarda os sucessos e, na próxima venda do turno, paga bônus de 2 ouros por sucesso por carga vendida; falha → descarta 1 carga aleatória do porão. A carta é consumida.
- **Observações:** Pendências: `momento-perda,venda-na-falha`.
- **Pendências do catálogo:** `momento-perda, venda-na-falha`
- **Evidência automatizada:** `GloriaCartasTest.carta04ContrabandoAplicaBonusNaVenda`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-05 — `CARTA-GLORIA-05` · Motim

- **Efeito:** `MOTIM` — janelas `FORA_COMBATE`
- **Objetivo:** Testar Liderança e a consequência da falha (pagamento ou morte do capitão).
- **Preparação:** PT-01; PT-03 adicionar a carta; anotar o ouro disponível. Para testar o ramo de falha, repetir até obter falha (ou usar o cenário automatizado com dado fixo).
- **Passos:** 1) Usar a carta (executa teste de **Liderança**). 2) Em sucesso, confirmar que não há pagamento (`ouroPago=0`). 3) Em falha com ≥10 ouros, confirmar o débito de 10 ouros. 4) Em falha com <10 ouros, confirmar o processamento de morte do capitão (pode consumir `SOBREVIVENTE`).
- **Resultado esperado:** Sucesso → sem custo. Falha com ≥10 ouros → paga 10 ouros. Falha com <10 ouros → capitão morre (sucessão).
- **Observações:** **Divergência:** o texto da carta diz “pagar 5 ouros ou testar Liderança”, mas a implementação atual cobra **10** ouros na falha. Pendência: `limiar,impossibilidade-pagamento`.
- **Pendências do catálogo:** `limiar, impossibilidade-pagamento`
- **Evidência automatizada:** `GloriaCartasTest.carta05MotimVencidoNaoPaga`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-06 — `CARTA-GLORIA-06` · Exploração hábil

- **Efeito:** `EXPLORACAO_HABIL` — janelas `FORA_COMBATE`
- **Objetivo:** Após falhar em teste de Rastrear, considerar que a rolagem teve um sucesso.
- **Preparação:** PT-01; PT-03 adicionar a carta; estar no mar (pode ser usado com alvo de Rastrear ou teste direto). Para ver a conversão, obter uma falha (dado baixo).
- **Passos:** 1) Usar a carta (executa teste de **Rastrear**). 2) Observar `convertido` e o teste retornado. 3) Confirmar que o último teste ficou com sucesso.
- **Resultado esperado:** Executa teste de Rastrear e, em falha, converte-a em sucesso (forçando sucesso do último teste); em sucesso, mantém o resultado. A flag `exploracaoHabilAtiva` é registrada (sem leitura em outros pontos).
- **Observações:** A implementação executa o teste da própria carta e converte; não há leitura posterior da flag.
- **Evidência automatizada:** `GloriaCartasTest.carta06ExploracaoHabilConverteFalhaEmSucesso`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-07 — `CARTA-GLORIA-07` · Falsas acusações

- **Efeito:** `FALSAS_ACUSACOES` — janelas `FORA_COMBATE`
- **Objetivo:** Testar Influência em ação de porto para atribuir novo crime (recompensa) a jogador pirata no mar.
- **Preparação:** PT-01; atracar em um porto; garantir **outro jogador no mar e pirata** (recompensa >0) — use a sala com dois humanos ou torne o automático pirata (ataque um mercador).
- **Passos:** 1) Usar a carta (teste de **Influência**). 2) Em sucesso, verificar o `alvo` (primeiro outro jogador pirata no mar) e a recompensa +1 da nação do porto (fallback `INGLATERRA`). 3) Em falha, confirmar que nada muda.
- **Resultado esperado:** Exige estar em porto e tabuleiro; sucesso → alvo recebe +1 recompensa da nação do porto atual (ou INGLATERRA); falha → nenhum efeito.
- **Observações:** Pendência: `destinatario-recompensa`.
- **Pendências do catálogo:** `destinatario-recompensa`
- **Evidência automatizada:** `GloriaCartasTest.carta07FalsasAcusacoesAtribuiRecompensaAPirataNoMar`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-08 — `CARTA-GLORIA-08` · Tramar

- **Efeito:** `TRAMAR` — janelas `FORA_COMBATE`
- **Objetivo:** Transferir recompensa para outro capitão jogador no mar.
- **Preparação:** PT-01; ter recompensa em pelo menos uma nação (ex.: atacar um mercador); garantir outro jogador no mar; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta (teste de **Influência**). 2) Em sucesso, se o alvo não for pirata, ele resiste com **Influência**. 3) Verificar a transferência de 1 nível da primeira nação com recompensa do autor para o alvo. 4) Em falha, confirmar que nada transfere.
- **Resultado esperado:** Exige outro jogador no mar; sucesso → remove 1 recompensa do autor e adiciona 1 ao alvo (alvo não pirata pode resistir com Influência; se resistir, nada); falha → nada.
- **Observações:** Pendências: `ordem-concessao,falha-teste-inicial`.
- **Pendências do catálogo:** `ordem-concessao, falha-teste-inicial`
- **Evidência automatizada:** `GloriaCartasTest.carta08TramarTransfereRecompensaParaJogadorNoMar`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-09 — `CARTA-GLORIA-09` · Motim

- **Efeito:** `MOTIM` — janelas `FORA_COMBATE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-05` (CT-GLO-05)
- **Objetivo:** Testar Liderança e a consequência da falha (pagamento ou morte do capitão).
- **Preparação:** PT-01; PT-03 adicionar a carta; anotar o ouro disponível. Para testar o ramo de falha, repetir até obter falha (ou usar o cenário automatizado com dado fixo).
- **Passos:** 1) Usar a carta (executa teste de **Liderança**). 2) Em sucesso, confirmar que não há pagamento (`ouroPago=0`). 3) Em falha com ≥10 ouros, confirmar o débito de 10 ouros. 4) Em falha com <10 ouros, confirmar o processamento de morte do capitão (pode consumir `SOBREVIVENTE`).
- **Resultado esperado:** Sucesso → sem custo. Falha com ≥10 ouros → paga 10 ouros. Falha com <10 ouros → capitão morre (sucessão).
- **Observações:** **Divergência:** o texto da carta diz “pagar 5 ouros ou testar Liderança”, mas a implementação atual cobra **10** ouros na falha. Pendência: `limiar,impossibilidade-pagamento`.
- **Verificação da cópia:** Esta carta compartilha o efeito `MOTIM` com `CARTA-GLORIA-05`; execute o mesmo roteiro usando `CARTA-GLORIA-09` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Pendências do catálogo:** `limiar, impossibilidade-pagamento`
- **Evidência automatizada:** `GloriaCartasTest.carta09MotimComFalhaPagaDezOuros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-10 — `CARTA-GLORIA-10` · O azarado

- **Efeito:** `O_AZARADO` — janelas `FORA_COMBATE`
- **Objetivo:** Escolher jogador com especialista; sortear um deles e descartá-lo se o alvo falhar em Liderança.
- **Preparação:** PT-01; garantir **outro jogador com pelo menos 1 especialista contratado** (contratar no porto local do especialista, ex.: P11 para `CARTA-GLORIA-55`); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `alvo` e o especialista sorteado. 3) O alvo testa **Liderança**. 4) Em falha, confirmar `descartado=true` e a remoção do especialista; em sucesso, confirmar que permanece.
- **Resultado esperado:** Escolhe o primeiro outro jogador com especialista; sorteia um dos especialistas; teste de Liderança do alvo: sucesso → resiste; falha → especialista sorteado é removido do alvo.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta10OAZaradoDescartaEspecialistaDoAlvoQueFalha`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-11 — `CARTA-GLORIA-11` · Traído

- **Efeito:** `TRAIDO` — janelas `FORA_COMBATE`
- **Objetivo:** Após jogador pirata escolher ação de porto, testar Liderança; em falha pagar 5 ou tentar escapar pelo restante do turno.
- **Preparação:** PT-01; o jogador deve ser **pirata** (recompensa >0); ter ≥5 ouros (e um cenário com <5 ouros); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta (teste de **Liderança**). 2) Em sucesso, confirmar que nada ocorre. 3) Em falha com ≥5 ouros, confirmar o débito de 5 ouros. 4) Em falha sem 5 ouros, confirmar o encerramento do turno (se for o turno do jogador).
- **Resultado esperado:** Exige ser pirata; sucesso → nada; falha com ≥5 ouros → paga 5; falha sem 5 ouros → encerra o turno atual.
- **Observações:** Pendências: `sem-ouro,atividades-pendentes`; o gatilho “após escolher ação de porto” não é verificado pela implementação atual.
- **Pendências do catálogo:** `sem-ouro, atividades-pendentes`
- **Evidência automatizada:** `GloriaCartasTest.carta11TraidoComFalhaPagaCincoOuEncerraTurno`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-12 — `CARTA-GLORIA-12` · Neblina

- **Efeito:** `NEBLINA` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Objetivo:** Preparar efeito de combate: escolher uma ação na primeira rodada e impedir armas de longo alcance; no ataque mercante, ignorar um ícone escolhido.
- **Preparação:** PT-01; entrar em **combate naval** ou **ataque mercante** (PT-09/PT-10); PT-03 adicionar a carta.
- **Passos:** 1) Na janela de combate naval (ou ataque mercante), usar a carta. 2) Verificar `neblinaAtiva=true` no resultado. 3) Conferir o efeito descrito na resolução do combate/ataque. 4) Testar o uso fora das janelas (deve ser rejeitado).
- **Resultado esperado:** Ativa a flag de neblina no combate/ataque (retornada no extra); só pode ser usada nas janelas `COMBATE_NAVAL`/`ATAQUE_MERCANTE`; a carta é consumida.
- **Observações:** No código atual a flag `neblinaCombateAtiva` é gravada sem leitura em outros pontos (efeito de combate ainda pendente).
- **Evidência automatizada:** `GloriaCartasTest.carta12NeblinaPreparaEfeitoDeCombate`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-13 — `CARTA-GLORIA-13` · Escolta

- **Efeito:** `ESCOLTA` — janelas `FORA_COMBATE,COMBATE_NAVAL`
- **Objetivo:** Pagar 5 ouros e usar um navio naval presente para lutar por você contra jogador ou evitar batalha contra NPC pirata.
- **Preparação:** PT-01; **não ser pirata** (sem recompensa); ≥5 ouros; existir um **NPC NAVAL ativo** (pode entrar por evento/NPC); atracar em porto; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `npc` e a movimentação do primeiro navio naval para a zona do jogador. 3) Conferir o débito de 5 ouros. 4) Testar com recompensa (pirata), sem 5 ouros e sem NPC naval → rejeições.
- **Resultado esperado:** Exige não ser pirata, 5 ouros e NPC naval ativo; paga 5 ouros e move o primeiro navio naval para a zona do jogador. Sem NPC/sem ouro/pirata → rejeitado.
- **Observações:** Pendências: `controle-naval,resultados,saque,significado-ocupado`; o combate com o navio naval não é resolvido pelo efeito.
- **Pendências do catálogo:** `controle-naval, resultados, saque, significado-ocupado`
- **Evidência automatizada:** `GloriaCartasTest.carta13EscoltaMoveNavioNavalEPagaCincoOuros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-14 — `CARTA-GLORIA-14` · Reparos emergenciais

- **Efeito:** `REPAROS_EMERGENCIAIS` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Objetivo:** No combate, cancelar um impacto conhecido em local diferente de tripulação; no ataque mercante, cancelar um ícone de impacto.
- **Preparação:** PT-01; ter pelo menos 1 dano em local ≠ tripulação (ex.: CASCO 2) e estar em `COMBATE_NAVAL`; ou estar em ataque mercante com janela de ícones; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Em combate naval, verificar `impactosCancelados` e a redução do dano. 3) No ataque mercante, escolher o ícone de impacto a cancelar na janela. 4) Testar sem impacto pendente/dano (repara 1 dano na ordem).
- **Resultado esperado:** Cancela o primeiro impacto pendente do jogador no combate (alvo = jogador, local ≠ TRIPULACAO); se não houver impacto pendente, repara 1 dano na ordem CASCO→CARGA→MASTROS→CANHOES→TRIPULACAO; no ataque mercante, cancela 1 ícone de impacto de qualquer local.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta14ReparosEmergenciaisCancelaUmImpacto`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-15 — `CARTA-GLORIA-15` · Brindem rapazes

- **Efeito:** `BRINDEM_RAPAZES` — janelas `FORA_COMBATE`
- **Objetivo:** Escolher jogador que acabou de selecionar ação de porto; em falha de Liderança, a tripulação vai a zero e ele perde uma carta de glória aleatória.
- **Preparação:** PT-01; outro jogador (alvo) com pelo menos 1 carta de glória na mão (PT-03 com `jogador` do alvo); PT-03 adicionar a carta ao autor.
- **Passos:** 1) Usar a carta. 2) Verificar `alvo` (primeiro outro jogador). 3) O alvo testa **Liderança**. 4) Em falha, confirmar `tripulacaoZerada=true`, tripulação 0 e 1 carta de glória a menos; em sucesso, nada.
- **Resultado esperado:** O alvo testa Liderança; sucesso → nada; falha → tripulação do alvo vai a 0 e ele descarta 1 carta de glória aleatória.
- **Observações:** O texto fala “jogador que acabou de selecionar ação de porto”; a implementação atual escolhe o primeiro outro jogador sem verificar ação de porto (divergência a registrar).
- **Evidência automatizada:** `GloriaCartasTest.carta15BrindenRapazesZeraTripulacaoEDescartaCartaDoAlvo`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-16 — `CARTA-GLORIA-16` · Presa fácil

- **Efeito:** `PRESA_FACIL` — janelas `ATAQUE_MERCANTE`
- **Objetivo:** Ao encontrar um mercante, rolar um dado por recompensa existente (até cinco), ignorando um ícone de impacto por sucesso.
- **Preparação:** PT-01; iniciar um **ataque mercante** (PT-09) e chegar à janela de ícones; ter recompensas (1 a 5 níveis no total); PT-03 adicionar a carta.
- **Passos:** 1) Na janela do ataque mercante, usar a carta. 2) Verificar `dadosRolados = min(5, total de recompensas)` e `sucessos`. 3) Conferir o cancelamento de ícones de impacto (conforme a janela).
- **Resultado esperado:** Rola `min(5, recompensas)` dados e devolve `dadosRolados`, `sucessos` e `impactosIgnorados`; a carta é consumida.
- **Observações:** No código atual o efeito apenas rola e devolve os valores (não cancela impactos por conta própria; o cancelamento é feito pela janela de ícones). Confirmar a interação manual.
- **Evidência automatizada:** `GloriaCartasTest.carta16PresaFacilRolaDadoPorRecompensa`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-17 — `CARTA-GLORIA-17` · Rerrolar combate de tripulação

- **Efeito:** `RERROLAR_COMBATE_DE_TRIPULACAO` — janelas `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Objetivo:** Repetir qualquer quantidade de dados de Liderança em combate de tripulação; no ataque mercante, cancelar impacto na própria tripulação.
- **Preparação:** PT-01; estar em `COMBATE_TRIPULACAO` (ou ataque mercante com ícone de tripulação); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `rerrolado=true` e o novo teste de Liderança registrado. 3) No ataque mercante, verificar o cancelamento de 1 ícone de impacto na tripulação.
- **Resultado esperado:** Em combate de tripulação executa novo teste de Liderança (registrado em `testesPericia`); no ataque mercante permite cancelar 1 ícone de impacto na tripulação; fora das janelas → rejeitada.
- **Observações:** Pendência: `um-ou-todos-impactos-tripulacao`; a implementação atual executa um novo teste de Liderança completo.
- **Pendências do catálogo:** `um-ou-todos-impactos-tripulacao`
- **Evidência automatizada:** `GloriaCartasTest.carta17RerrolarCombateDeTripulacaoExecutaNovoTeste`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-18 — `CARTA-GLORIA-18` · Rerrolar combate de tripulação

- **Efeito:** `RERROLAR_COMBATE_DE_TRIPULACAO` — janelas `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-17` (CT-GLO-17)
- **Objetivo:** Repetir qualquer quantidade de dados de Liderança em combate de tripulação; no ataque mercante, cancelar impacto na própria tripulação.
- **Preparação:** PT-01; estar em `COMBATE_TRIPULACAO` (ou ataque mercante com ícone de tripulação); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `rerrolado=true` e o novo teste de Liderança registrado. 3) No ataque mercante, verificar o cancelamento de 1 ícone de impacto na tripulação.
- **Resultado esperado:** Em combate de tripulação executa novo teste de Liderança (registrado em `testesPericia`); no ataque mercante permite cancelar 1 ícone de impacto na tripulação; fora das janelas → rejeitada.
- **Observações:** Pendência: `um-ou-todos-impactos-tripulacao`; a implementação atual executa um novo teste de Liderança completo.
- **Verificação da cópia:** Esta carta compartilha o efeito `RERROLAR_COMBATE_DE_TRIPULACAO` com `CARTA-GLORIA-17`; execute o mesmo roteiro usando `CARTA-GLORIA-18` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Pendências do catálogo:** `um-ou-todos-impactos-tripulacao`
- **Evidência automatizada:** `GloriaCartasTest.carta18RerrolarCombateDeTripulacaoExecutaNovoTeste`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-19 — `CARTA-GLORIA-19` · Escolta

- **Efeito:** `ESCOLTA` — janelas `FORA_COMBATE,COMBATE_NAVAL`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-13` (CT-GLO-13)
- **Objetivo:** Pagar 5 ouros e usar um navio naval presente para lutar por você contra jogador ou evitar batalha contra NPC pirata.
- **Preparação:** PT-01; **não ser pirata** (sem recompensa); ≥5 ouros; existir um **NPC NAVAL ativo** (pode entrar por evento/NPC); atracar em porto; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `npc` e a movimentação do primeiro navio naval para a zona do jogador. 3) Conferir o débito de 5 ouros. 4) Testar com recompensa (pirata), sem 5 ouros e sem NPC naval → rejeições.
- **Resultado esperado:** Exige não ser pirata, 5 ouros e NPC naval ativo; paga 5 ouros e move o primeiro navio naval para a zona do jogador. Sem NPC/sem ouro/pirata → rejeitado.
- **Observações:** Pendências: `controle-naval,resultados,saque,significado-ocupado`; o combate com o navio naval não é resolvido pelo efeito.
- **Verificação da cópia:** Esta carta compartilha o efeito `ESCOLTA` com `CARTA-GLORIA-13`; execute o mesmo roteiro usando `CARTA-GLORIA-19` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Pendências do catálogo:** `controle-naval, resultados, saque, significado-ocupado`
- **Evidência automatizada:** `GloriaCartasTest.carta19EscoltaMoveNavioNavalEPagaCincoOuros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-20 — `CARTA-GLORIA-20` · Presa fácil

- **Efeito:** `PRESA_FACIL` — janelas `ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-16` (CT-GLO-16)
- **Objetivo:** Ao encontrar um mercante, rolar um dado por recompensa existente (até cinco), ignorando um ícone de impacto por sucesso.
- **Preparação:** PT-01; iniciar um **ataque mercante** (PT-09) e chegar à janela de ícones; ter recompensas (1 a 5 níveis no total); PT-03 adicionar a carta.
- **Passos:** 1) Na janela do ataque mercante, usar a carta. 2) Verificar `dadosRolados = min(5, total de recompensas)` e `sucessos`. 3) Conferir o cancelamento de ícones de impacto (conforme a janela).
- **Resultado esperado:** Rola `min(5, recompensas)` dados e devolve `dadosRolados`, `sucessos` e `impactosIgnorados`; a carta é consumida.
- **Observações:** No código atual o efeito apenas rola e devolve os valores (não cancela impactos por conta própria; o cancelamento é feito pela janela de ícones). Confirmar a interação manual.
- **Verificação da cópia:** Esta carta compartilha o efeito `PRESA_FACIL` com `CARTA-GLORIA-16`; execute o mesmo roteiro usando `CARTA-GLORIA-20` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta20PresaFacilRolaDadoPorRecompensa`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-21 — `CARTA-GLORIA-21` · Rerrolar combate de tripulação

- **Efeito:** `RERROLAR_COMBATE_DE_TRIPULACAO` — janelas `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-17` (CT-GLO-17)
- **Objetivo:** Repetir qualquer quantidade de dados de Liderança em combate de tripulação; no ataque mercante, cancelar impacto na própria tripulação.
- **Preparação:** PT-01; estar em `COMBATE_TRIPULACAO` (ou ataque mercante com ícone de tripulação); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `rerrolado=true` e o novo teste de Liderança registrado. 3) No ataque mercante, verificar o cancelamento de 1 ícone de impacto na tripulação.
- **Resultado esperado:** Em combate de tripulação executa novo teste de Liderança (registrado em `testesPericia`); no ataque mercante permite cancelar 1 ícone de impacto na tripulação; fora das janelas → rejeitada.
- **Observações:** Pendência: `um-ou-todos-impactos-tripulacao`; a implementação atual executa um novo teste de Liderança completo.
- **Verificação da cópia:** Esta carta compartilha o efeito `RERROLAR_COMBATE_DE_TRIPULACAO` com `CARTA-GLORIA-17`; execute o mesmo roteiro usando `CARTA-GLORIA-21` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Pendências do catálogo:** `um-ou-todos-impactos-tripulacao`
- **Evidência automatizada:** `GloriaCartasTest.carta21RerrolarCombateDeTripulacaoExecutaNovoTeste`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-22 — `CARTA-GLORIA-22` · Perdoar

- **Efeito:** `PERDOAR` — janelas `FORA_COMBATE`
- **Objetivo:** Pagar 3 ouros por nível de recompensa removido, quanto puder; trilha em zero é removida.
- **Preparação:** PT-01; atracar em porto; ter ao menos uma nação com recompensa (ex.: INGLATERRA 2) e ouro suficiente (3 por nível; ex.: 6); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Se houver uma nação com recompensa, confirmar a remoção pelo ouro disponível. 3) Se houver duas ou mais nações, resolver a decisão escolhendo a nação. 4) Conferir ouro e trilha. 5) Testar sem ouro e sem recompensa.
- **Resultado esperado:** Exige estar em porto, pelo menos uma nação com recompensa e saldo em porto ≥3; paga 3 ouros por nível removido (até o disponível); uma nação aplica direto; várias abrem decisão de escolha; trilha em zero é removida; sem ouro/sem recompensa → rejeitado.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta22PerdoarRemoveRecompensa`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-23 — `CARTA-GLORIA-23` · Malandragem

- **Efeito:** `MALANDRAGEM` — janelas `FORA_COMBATE`
- **Objetivo:** Em porto, roubar 5 ouros de outro jogador escolhido; jogadores com comissário de bordo são imunes.
- **Preparação:** PT-01; atracar em porto; outro jogador com ≥5 ouros (o automático começa com 10) e sem comissário; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar o alvo (outro jogador no porto com ≥5 ouros e sem comissário) e a transferência (autor +5, alvo −5). 3) Repetir com o alvo possuindo **comissário de bordo** contratado → deve negar alvo/rejeitar com menção a “comissário”.
- **Resultado esperado:** Exige porto; alvos são outros jogadores com ≥5 ouros e sem `COMISSARIO_DE_BORDO`; rouba 5 ouros do alvo; com vários alvos abre decisão; comissário é imune; sem alvo → `ALVO_INVALIDO`.
- **Observações:** Pendências: `alvo-menos-5-ouros,reservas-afetadas`.
- **Pendências do catálogo:** `alvo-menos-5-ouros, reservas-afetadas`
- **Evidência automatizada:** `GloriaCartasTest.carta23MalandragemRoubaCincoOuros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-24 — `CARTA-GLORIA-24` · Navegar perfeitamente

- **Efeito:** `NAVEGAR_PERFEITAMENTE` — janelas `FORA_COMBATE`
- **Objetivo:** No próprio turno, testar Navegação e ganhar uma ação adicional por sucesso; em falha, ainda ganhar uma ação adicional.
- **Preparação:** PT-01; próprio turno, fora de combate; PT-03 adicionar a carta; anotar as ações restantes.
- **Passos:** 1) Usar a carta (teste de **Navegação**). 2) Observar `sucessos` e o total de ações após o uso. 3) Em falha, confirmar que ainda ganha 1 ação.
- **Resultado esperado:** Sucesso → ganha `max(1, sucessos)` ações adicionais; falha → ganha 1 ação adicional; a carta é consumida.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta24NavegarPerfeitamenteConcedeAcaoAdicional`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-25 — `CARTA-GLORIA-25` · Navegar perfeitamente

- **Efeito:** `NAVEGAR_PERFEITAMENTE` — janelas `FORA_COMBATE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-24` (CT-GLO-24)
- **Objetivo:** No próprio turno, testar Navegação e ganhar uma ação adicional por sucesso; em falha, ainda ganhar uma ação adicional.
- **Preparação:** PT-01; próprio turno, fora de combate; PT-03 adicionar a carta; anotar as ações restantes.
- **Passos:** 1) Usar a carta (teste de **Navegação**). 2) Observar `sucessos` e o total de ações após o uso. 3) Em falha, confirmar que ainda ganha 1 ação.
- **Resultado esperado:** Sucesso → ganha `max(1, sucessos)` ações adicionais; falha → ganha 1 ação adicional; a carta é consumida.
- **Observações:** Sem pendência individual no catálogo.
- **Verificação da cópia:** Esta carta compartilha o efeito `NAVEGAR_PERFEITAMENTE` com `CARTA-GLORIA-24`; execute o mesmo roteiro usando `CARTA-GLORIA-25` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta25NavegarPerfeitamenteConcedeAcaoAdicional`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-26 — `CARTA-GLORIA-26` · Perdoar

- **Efeito:** `PERDOAR` — janelas `FORA_COMBATE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-22` (CT-GLO-22)
- **Objetivo:** Pagar 3 ouros por nível de recompensa removido, quanto puder; trilha em zero é removida.
- **Preparação:** PT-01; atracar em porto; ter ao menos uma nação com recompensa (ex.: INGLATERRA 2) e ouro suficiente (3 por nível; ex.: 6); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Se houver uma nação com recompensa, confirmar a remoção pelo ouro disponível. 3) Se houver duas ou mais nações, resolver a decisão escolhendo a nação. 4) Conferir ouro e trilha. 5) Testar sem ouro e sem recompensa.
- **Resultado esperado:** Exige estar em porto, pelo menos uma nação com recompensa e saldo em porto ≥3; paga 3 ouros por nível removido (até o disponível); uma nação aplica direto; várias abrem decisão de escolha; trilha em zero é removida; sem ouro/sem recompensa → rejeitado.
- **Observações:** Sem pendência individual no catálogo.
- **Verificação da cópia:** Esta carta compartilha o efeito `PERDOAR` com `CARTA-GLORIA-22`; execute o mesmo roteiro usando `CARTA-GLORIA-26` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta26PerdoarRemoveRecompensa`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-27 — `CARTA-GLORIA-27` · Rerrolar canhão

- **Efeito:** `RERROLAR_CANHAO` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Objetivo:** Em combate naval, repetir o próprio teste de Navegação ou obrigar o oponente a repeti-lo ao atirar; no ataque mercante, cancelar um ícone de impacto.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` (ou `ATAQUE_MERCANTE`); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `rerrolado=true` e o novo teste de Navegação. 3) Em combate naval, confirmar o uso na janela quando a ação é **Atirar**. 4) No ataque mercante, cancelar 1 ícone de impacto.
- **Resultado esperado:** Em combate naval executa novo teste de Navegação (usado inline quando ação ATIRAR); no ataque mercante cancela 1 ícone de impacto; fora das janelas → rejeitada.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta27RerrolarCanhaoExecutaNovoTesteDeNavegacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-28 — `CARTA-GLORIA-28` · Recarga rápida

- **Efeito:** `RECARGA_RAPIDA` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Objetivo:** Após causar impactos de canhão, rolar um dado por impacto recém-causado para novo impacto com nova localização.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` com combate em andamento (idealmente com impactos causados); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `dadosRolados`/`sucessos`. 3) Com combate ativo, verificar o dano adicional no CASCO do oponente.
- **Resultado esperado:** Rola `max(1, min(5, impactos do combate atual))` dados; com combate naval e oponente, aplica `sucessos` pontos de dano no CASCO do oponente; sem combate ativo (ex.: ataque mercante) só devolve a rolagem.
- **Observações:** Pendências: `limites,encadeamento`.
- **Pendências do catálogo:** `limites, encadeamento`
- **Evidência automatizada:** `GloriaCartasTest.carta28RecargaRapidaRolaDadoDeImpacto`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-29 — `CARTA-GLORIA-29` · Rerrolar navegação

- **Efeito:** `RERROLAR_NAVEGACAO` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Objetivo:** Depois de teste de Navegação em combate, repetir qualquer quantidade de dados próprios ou do oponente; no ataque mercante, repetir dados do teste de Navegação.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` ou `ATAQUE_MERCANTE`; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `rerrolado=true` e o novo teste de Navegação. 3) Conferir a janela inline de rerrolagem (seleção de dados) no combate e no ataque mercante.
- **Resultado esperado:** Executa novo teste de Navegação (registrado em `testesPericia`); nas janelas inline de rerrolagem do ataque mercante e do combate naval, habilita a repetição dos dados.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta29RerrolarNavegacaoExecutaNovoTeste`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-30 — `CARTA-GLORIA-30` · Recarga rápida

- **Efeito:** `RECARGA_RAPIDA` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-28` (CT-GLO-28)
- **Objetivo:** Após causar impactos de canhão, rolar um dado por impacto recém-causado para novo impacto com nova localização.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` com combate em andamento (idealmente com impactos causados); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `dadosRolados`/`sucessos`. 3) Com combate ativo, verificar o dano adicional no CASCO do oponente.
- **Resultado esperado:** Rola `max(1, min(5, impactos do combate atual))` dados; com combate naval e oponente, aplica `sucessos` pontos de dano no CASCO do oponente; sem combate ativo (ex.: ataque mercante) só devolve a rolagem.
- **Observações:** Pendências: `limites,encadeamento`.
- **Verificação da cópia:** Esta carta compartilha o efeito `RECARGA_RAPIDA` com `CARTA-GLORIA-28`; execute o mesmo roteiro usando `CARTA-GLORIA-30` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Pendências do catálogo:** `limites, encadeamento`
- **Evidência automatizada:** `GloriaCartasTest.carta30RecargaRapidaRolaDadoDeImpacto`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-31 — `CARTA-GLORIA-31` · Tiro frouxo

- **Efeito:** `TIRO_FROUXO` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Objetivo:** Ao receber dano de canhão (exceto de canhões giratórios), cancelar um impacto e aplicá-lo ao atacante; no ataque mercante, cancelar um ícone de impacto.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` com impacto pendente no jogador; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta em combate naval. 2) Verificar `impactosCancelados` e o cancelamento do impacto. 3) No ataque mercante, selecionar o ícone de impacto a cancelar.
- **Resultado esperado:** Cancela o primeiro impacto pendente do jogador em combate naval; na janela de ícones do ataque mercante, cancela o ícone selecionado.
- **Observações:** O dispatcher atual só cancela o impacto (a transferência ao atacante não é feita no efeito); confirmar na mesa de combate. O texto exclui canhões giratórios (verificar na janela).
- **Evidência automatizada:** `GloriaCartasTest.carta31TiroFrouxoCancelaImpacto`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-32 — `CARTA-GLORIA-32` · Evitar abordagem

- **Efeito:** `EVITAR_ABORDAGEM` — janelas `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Objetivo:** Cancelar abordagem bem-sucedida do oponente (salvo com ganchos); no ataque mercante, cancelar um ícone de fuga.
- **Preparação:** PT-01; estar em `COMBATE_TRIPULACAO` ou `ATAQUE_MERCANTE`; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `abordagemEvitada=true`. 3) No ataque mercante com fuga pendente, cancelar 1 fuga na janela de ícones.
- **Resultado esperado:** Retorna `abordagemEvitada=true`; na janela de ícones do ataque mercante, se houver fuga pendente, cancela uma fuga.
- **Observações:** A implementação não muta o estado de abordagem no dispatcher (efeito retornado apenas); confirmar o uso na janela de combate/ataque.
- **Evidência automatizada:** `GloriaCartasTest.carta32EvitarAbordagemCancelaAbordagem`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-33 — `CARTA-GLORIA-33` · Rerrolar canhão

- **Efeito:** `RERROLAR_CANHAO` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-27` (CT-GLO-27)
- **Objetivo:** Em combate naval, repetir o próprio teste de Navegação ou obrigar o oponente a repeti-lo ao atirar; no ataque mercante, cancelar um ícone de impacto.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` (ou `ATAQUE_MERCANTE`); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `rerrolado=true` e o novo teste de Navegação. 3) Em combate naval, confirmar o uso na janela quando a ação é **Atirar**. 4) No ataque mercante, cancelar 1 ícone de impacto.
- **Resultado esperado:** Em combate naval executa novo teste de Navegação (usado inline quando ação ATIRAR); no ataque mercante cancela 1 ícone de impacto; fora das janelas → rejeitada.
- **Observações:** Sem pendência individual no catálogo.
- **Verificação da cópia:** Esta carta compartilha o efeito `RERROLAR_CANHAO` com `CARTA-GLORIA-27`; execute o mesmo roteiro usando `CARTA-GLORIA-33` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta33RerrolarCanhaoExecutaNovoTesteDeNavegacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-34 — `CARTA-GLORIA-34` · Rajada de vento

- **Efeito:** `RAJADA_DE_VENTO` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Objetivo:** Depois de disputa de Navegação em que alguém fugiu, adicionar um sucesso próprio ou remover um do oponente; no ataque mercante, cancelar um ícone de fuga.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` ou `ATAQUE_MERCANTE`; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `sucessoAdicionado=1`. 3) No ataque mercante com fuga pendente, cancelar 1 fuga.
- **Resultado esperado:** Retorna `sucessoAdicionado=1`; na janela de ícones do ataque mercante, cancela uma fuga se houver.
- **Observações:** A remoção de sucesso do oponente não é aplicada no dispatcher (`sucessoRemovidoOponente=false`); confirmar na janela de combate.
- **Evidência automatizada:** `GloriaCartasTest.carta34RajadaDeVentoAdicionaSucesso`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-35 — `CARTA-GLORIA-35` · Rerrolar canhão

- **Efeito:** `RERROLAR_CANHAO` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-27` (CT-GLO-27)
- **Objetivo:** Em combate naval, repetir o próprio teste de Navegação ou obrigar o oponente a repeti-lo ao atirar; no ataque mercante, cancelar um ícone de impacto.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` (ou `ATAQUE_MERCANTE`); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `rerrolado=true` e o novo teste de Navegação. 3) Em combate naval, confirmar o uso na janela quando a ação é **Atirar**. 4) No ataque mercante, cancelar 1 ícone de impacto.
- **Resultado esperado:** Em combate naval executa novo teste de Navegação (usado inline quando ação ATIRAR); no ataque mercante cancela 1 ícone de impacto; fora das janelas → rejeitada.
- **Observações:** Sem pendência individual no catálogo.
- **Verificação da cópia:** Esta carta compartilha o efeito `RERROLAR_CANHAO` com `CARTA-GLORIA-27`; execute o mesmo roteiro usando `CARTA-GLORIA-35` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta35RerrolarCanhaoExecutaNovoTesteDeNavegacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-36 — `CARTA-GLORIA-36` · Neblina

- **Efeito:** `NEBLINA` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-12` (CT-GLO-12)
- **Objetivo:** Preparar efeito de combate: escolher uma ação na primeira rodada e impedir armas de longo alcance; no ataque mercante, ignorar um ícone escolhido.
- **Preparação:** PT-01; entrar em **combate naval** ou **ataque mercante** (PT-09/PT-10); PT-03 adicionar a carta.
- **Passos:** 1) Na janela de combate naval (ou ataque mercante), usar a carta. 2) Verificar `neblinaAtiva=true` no resultado. 3) Conferir o efeito descrito na resolução do combate/ataque. 4) Testar o uso fora das janelas (deve ser rejeitado).
- **Resultado esperado:** Ativa a flag de neblina no combate/ataque (retornada no extra); só pode ser usada nas janelas `COMBATE_NAVAL`/`ATAQUE_MERCANTE`; a carta é consumida.
- **Observações:** No código atual a flag `neblinaCombateAtiva` é gravada sem leitura em outros pontos (efeito de combate ainda pendente).
- **Verificação da cópia:** Esta carta compartilha o efeito `NEBLINA` com `CARTA-GLORIA-12`; execute o mesmo roteiro usando `CARTA-GLORIA-36` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta36NeblinaPreparaEfeitoDeAtaqueMercante`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-37 — `CARTA-GLORIA-37` · Navio com uma história

- **Efeito:** `NAVIO_COM_UMA_HISTORIA` — janelas `FORA_COMBATE,COMBATE_TRIPULACAO`
- **Objetivo:** Ao perder combate de tripulação sem que o adversário reivindique o navio, permitir que o novo capitão inicie com essa embarcação, mantendo dano e recuperando tripulação.
- **Preparação:** PT-01; perder um combate de tripulação sem reivindicação do navio (ou usar fora de combate, janela `FORA_COMBATE`); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `navioPreservado` (tipo do navio atual). 3) Provocar derrota de combate de tripulação sem captura e verificar a preservação.
- **Resultado esperado:** Registra proteção e devolve o tipo do navio atual em `navioPreservado`; a flag `navioComHistoriaAtivo` é gravada (sem leitura posterior — pendente).
- **Observações:** Pendências: `momento-uso,porto-inicial,descarte-carta`.
- **Pendências do catálogo:** `momento-uso, porto-inicial, descarte-carta`
- **Evidência automatizada:** `GloriaCartasTest.carta37NavioComUmaHistoriaPreservaNavio`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-38 — `CARTA-GLORIA-38` · Amizade conveniente

- **Efeito:** `AMIZADE_CONVENIENTE` — janelas `FORA_COMBATE`
- **Objetivo:** Transformar em sucesso um teste de Influência que falhou.
- **Preparação:** PT-01; PT-03 adicionar a carta; usar (executa teste de Influência).
- **Passos:** 1) Usar a carta. 2) Observar o teste de Influência e o campo `convertido`. 3) Confirmar que o teste registrado ficou com sucesso.
- **Resultado esperado:** Executa teste de Influência e converte a falha em sucesso (`convertido=true`).
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta38AmizadeConvenienteConverteFalhaDeInfluencia`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-39 — `CARTA-GLORIA-39` · Vítima de influência

- **Efeito:** `VITIMA_DE_INFLUENCIA` — janelas `FORA_COMBATE`
- **Objetivo:** Após outro jogador derrotar navio naval ou concluir ataque mercante, atribuir ao alvo recompensa adicional associada à embarcação derrotada.
- **Preparação:** PT-01; outro jogador no mar; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `alvo` (primeiro outro jogador no mar) e a nação escolhida (recompensa existente do alvo → nação do porto atual → INGLATERRA). 3) Verificar `recompensaNivel` ≥ 1.
- **Resultado esperado:** Adiciona +1 recompensa ao alvo no mar na nação definida (recompensa existente do alvo; senão nação do porto atual do autor; senão INGLATERRA).
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta39VitimaDeInfluenciaAtribuiRecompensaAoAlvo`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-40 — `CARTA-GLORIA-40` · Navio com uma história

- **Efeito:** `NAVIO_COM_UMA_HISTORIA` — janelas `FORA_COMBATE,COMBATE_TRIPULACAO`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-37` (CT-GLO-37)
- **Objetivo:** Ao perder combate de tripulação sem que o adversário reivindique o navio, permitir que o novo capitão inicie com essa embarcação, mantendo dano e recuperando tripulação.
- **Preparação:** PT-01; perder um combate de tripulação sem reivindicação do navio (ou usar fora de combate, janela `FORA_COMBATE`); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `navioPreservado` (tipo do navio atual). 3) Provocar derrota de combate de tripulação sem captura e verificar a preservação.
- **Resultado esperado:** Registra proteção e devolve o tipo do navio atual em `navioPreservado`; a flag `navioComHistoriaAtivo` é gravada (sem leitura posterior — pendente).
- **Observações:** Pendências: `momento-uso,porto-inicial,descarte-carta`.
- **Verificação da cópia:** Esta carta compartilha o efeito `NAVIO_COM_UMA_HISTORIA` com `CARTA-GLORIA-37`; execute o mesmo roteiro usando `CARTA-GLORIA-40` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Pendências do catálogo:** `momento-uso, porto-inicial, descarte-carta`
- **Evidência automatizada:** `GloriaCartasTest.carta40NavioComUmaHistoriaPreservaNavio`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-41 — `CARTA-GLORIA-41` · Diário do capitão

- **Efeito:** `DIARIO_DO_CAPITAO` — janelas `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Objetivo:** Depois de ataque mercante ou batalha de abordagem, mover o navio naval mais próximo uma zona na direção escolhida.
- **Preparação:** PT-01; existir um **NPC NAVAL ativo** em zona com zona adjacente; estar em `COMBATE_TRIPULACAO` ou `ATAQUE_MERCANTE`; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `npc` e `destino`. 3) Confirmar que o NPC foi movido para uma zona adjacente à atual.
- **Resultado esperado:** Procura o primeiro NPC naval ativo em zona com adjacente e o move para a primeira zona adjacente; devolve `npc` e `destino`.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta41DiarioDoCapitaoMoveNavioNaval`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-42 — `CARTA-GLORIA-42` · Suborno no mar

- **Efeito:** `SUBORNO_NO_MAR` — janelas `FORA_COMBATE,COMBATE_NAVAL`
- **Objetivo:** Antes de combater um NPC, pagar 5 ouros para evitar a batalha.
- **Preparação:** PT-01; ter ≥5 ouros; estar em janela `FORA_COMBATE`/`COMBATE_NAVAL` (idealmente ao encontrar um NPC hostil); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `batalhaEvitada=true` e o débito de 5 ouros. 3) Testar sem 5 ouros → rejeição.
- **Resultado esperado:** Exige 5 ouros; paga 5 e retorna `batalhaEvitada=true`; sem ouro → rejeitado.
- **Observações:** Pendências: `participante-pagador,consequencias`; a implementação só debita e sinaliza.
- **Pendências do catálogo:** `participante-pagador, consequencias`
- **Evidência automatizada:** `GloriaCartasTest.carta42SubornoNoMarPagaCincoOuros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-43 — `CARTA-GLORIA-43` · Grande escapada

- **Efeito:** `GRANDE_ESCAPADA` — janelas `ATAQUE_MERCANTE`
- **Objetivo:** Ao ser encontrado por Rastrear, fugir antes do combate; no ataque mercante, descartar todas as cartas compradas e encerrar o ataque.
- **Preparação:** PT-01; iniciar **ataque mercante** (PT-09) e chegar à janela de ícones; PT-03 adicionar a carta. Também testar fora do ataque.
- **Passos:** 1) No ataque mercante, usar a carta. 2) Confirmar o descarte de todas as cartas do ataque e o encerramento sem resolver. 3) Fora do ataque, usar e confirmar `fuga=true`.
- **Resultado esperado:** No ataque mercante descarta todas as cartas compradas, limpa a lista e encerra o ataque (`ataque=null`); sem ataque, retorna `fuga=true`.
- **Observações:** Pendências: `recompensa,efeitos-ja-disparados`.
- **Pendências do catálogo:** `recompensa, efeitos-ja-disparados`
- **Evidência automatizada:** `GloriaCartasTest.carta43GrandeEscapadaPreparaFuga`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-44 — `CARTA-GLORIA-44` · Acabar com o rum

- **Efeito:** `ACABAR_COM_O_RUM` — janelas `FORA_COMBATE`
- **Objetivo:** Depois de falhar em teste de Liderança ou Influência fora de combate, transformá-lo em sucesso; descartar uma carga de rum mantém a carta na mão.
- **Preparação:** PT-01; fora de combate; ter 1 carga de **RUM** no porão (PT-05: qualquer `CARTA-CARGA` da mercadoria RUM — 25 a 32) e a carta na mão.
- **Passos:** 1) Usar a carta (teste de **Influência**). 2) Verificar `convertido=true` e `cargaDescartada`. 3) Confirmar que a carga de RUM saiu do porão e que a carta permaneceu na mão (`manterCarta`). 4) Repetir sem carga de RUM.
- **Resultado esperado:** Teste de Influência com falha convertida em sucesso; havendo carga RUM, remove-a do porão, descarta a carta de carga e mantém a carta de glória na mão; sem carga RUM, apenas executa o teste (carta consumida).
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta44AcabarComORumDescartaRumEMantemCarta`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-45 — `CARTA-GLORIA-45` · Diário do capitão

- **Efeito:** `DIARIO_DO_CAPITAO` — janelas `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-41` (CT-GLO-41)
- **Objetivo:** Depois de ataque mercante ou batalha de abordagem, mover o navio naval mais próximo uma zona na direção escolhida.
- **Preparação:** PT-01; existir um **NPC NAVAL ativo** em zona com zona adjacente; estar em `COMBATE_TRIPULACAO` ou `ATAQUE_MERCANTE`; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `npc` e `destino`. 3) Confirmar que o NPC foi movido para uma zona adjacente à atual.
- **Resultado esperado:** Procura o primeiro NPC naval ativo em zona com adjacente e o move para a primeira zona adjacente; devolve `npc` e `destino`.
- **Observações:** Sem pendência individual no catálogo.
- **Verificação da cópia:** Esta carta compartilha o efeito `DIARIO_DO_CAPITAO` com `CARTA-GLORIA-41`; execute o mesmo roteiro usando `CARTA-GLORIA-45` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta45DiarioDoCapitaoMoveNavioNaval`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-46 — `CARTA-GLORIA-46` · Salve o que puder

- **Efeito:** `SALVE_O_QUE_PUDER` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Objetivo:** Imediatamente após vencer batalha naval ou ataque mercante, reparar até três pontos de dano, incluindo canhões ou tripulação.
- **Preparação:** PT-01; ter danos (ex.: CASCO 2 + CARGA 2); estar em `COMBATE_NAVAL`/`ATAQUE_MERCANTE`; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `danosReparados` (até 3) e a redução dos danos nos locais.
- **Resultado esperado:** Repara até 3 pontos de dano na ordem CASCO→CARGA→MASTROS→CANHOES→TRIPULACAO; devolve `danosReparados`.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta46SalveOQuePuderReparaAteTresDanos`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-47 — `CARTA-GLORIA-47` · Exploração hábil

- **Efeito:** `EXPLORACAO_HABIL` — janelas `FORA_COMBATE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-06` (CT-GLO-06)
- **Objetivo:** Após falhar em teste de Rastrear, considerar que a rolagem teve um sucesso.
- **Preparação:** PT-01; PT-03 adicionar a carta; estar no mar (pode ser usado com alvo de Rastrear ou teste direto). Para ver a conversão, obter uma falha (dado baixo).
- **Passos:** 1) Usar a carta (executa teste de **Rastrear**). 2) Observar `convertido` e o teste retornado. 3) Confirmar que o último teste ficou com sucesso.
- **Resultado esperado:** Executa teste de Rastrear e, em falha, converte-a em sucesso (forçando sucesso do último teste); em sucesso, mantém o resultado. A flag `exploracaoHabilAtiva` é registrada (sem leitura em outros pontos).
- **Observações:** A implementação executa o teste da própria carta e converte; não há leitura posterior da flag.
- **Verificação da cópia:** Esta carta compartilha o efeito `EXPLORACAO_HABIL` com `CARTA-GLORIA-06`; execute o mesmo roteiro usando `CARTA-GLORIA-47` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta47ExploracaoHabilMantemSucesso`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-48 — `CARTA-GLORIA-48` · Novos truques

- **Efeito:** `NOVOS_TRUQUES` — janelas `FORA_COMBATE`
- **Objetivo:** Embaralhar novamente o baralho de glória incluindo esta carta e comprar duas cartas de glória.
- **Preparação:** PT-01; PT-03 adicionar a carta; (opcional) ter cartas no descarte de glória.
- **Passos:** 1) Usar a carta. 2) Verificar `cartasCompradas=2`. 3) Confirmar que a própria carta foi devolvida ao baralho (não fica na mão).
- **Resultado esperado:** Embaralha o descarte de glória e compra até 2 cartas de glória para a mão; devolve a própria carta ao baralho (`devolverCartaAoBaralho=true`).
- **Observações:** Pendências: `descarte-no-embaralhamento,limite-mao`.
- **Pendências do catálogo:** `descarte-no-embaralhamento, limite-mao`
- **Evidência automatizada:** `GloriaCartasTest.carta48NovosTruquesCompraDuasCartasEDevolveEstaAoBaralho`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-49 — `CARTA-GLORIA-49` · Interrogar

- **Efeito:** `INTERROGAR` — janelas `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Objetivo:** Após vencer combate de tripulação ou ataque mercante, comprar um rumor e escolher qual conservar se já tiver.
- **Preparação:** PT-01; estar em `COMBATE_TRIPULACAO`/`ATAQUE_MERCANTE`; baralho de rumores com cartas; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar o `rumor` obtido. 3) Se já houver rumor secreto, resolver a decisão escolhendo entre o atual e o novo. 4) Testar com baralho vazio (opcional).
- **Resultado esperado:** Compra 1 carta de rumor; sem rumor secreto atual, adiciona-a; se já houver, abre decisão para escolher e descarta o não escolhido; baralho vazio → `CONTEUDO_INSUFICIENTE`.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `GloriaCartasTest.carta49InterrogarCompraRumor`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-50 — `CARTA-GLORIA-50` · Atividade naval

- **Efeito:** `ATIVIDADE_NAVAL` — janelas `FORA_COMBATE`
- **Objetivo:** Pagar 5 ouros e gastar uma ação para mover um navio NPC a uma zona marítima adjacente.
- **Preparação:** PT-01; próprio turno com ≥1 ação; ≥5 ouros; existir ao menos um NPC ativo em zona com adjacente; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Se houver várias opções, resolver a decisão `NPC→zona`. 3) Verificar o débito de 5 ouros, o consumo de 1 ação, o movimento do NPC e o evento público `ATIVIDADE_NAVAL`.
- **Resultado esperado:** Exige próprio turno, ação disponível, 5 ouros e NPC com adjacente; desconta 5, consome 1 ação e move o NPC; várias opções abrem escolha; sem NPC/sem ouro/sem ação → rejeitado.
- **Observações:** Pendência: `navio-npc-naval-ou-pirata`; o helper percorre todos os NPCs ativos (não filtra apenas navais).
- **Pendências do catálogo:** `navio-npc-naval-ou-pirata`
- **Evidência automatizada:** `GloriaCartasTest.carta50AtividadeNavalMoveNpc`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-51 — `CARTA-GLORIA-51` · Atividade naval

- **Efeito:** `ATIVIDADE_NAVAL` — janelas `FORA_COMBATE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-50` (CT-GLO-50)
- **Objetivo:** Pagar 5 ouros e gastar uma ação para mover um navio NPC a uma zona marítima adjacente.
- **Preparação:** PT-01; próprio turno com ≥1 ação; ≥5 ouros; existir ao menos um NPC ativo em zona com adjacente; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Se houver várias opções, resolver a decisão `NPC→zona`. 3) Verificar o débito de 5 ouros, o consumo de 1 ação, o movimento do NPC e o evento público `ATIVIDADE_NAVAL`.
- **Resultado esperado:** Exige próprio turno, ação disponível, 5 ouros e NPC com adjacente; desconta 5, consome 1 ação e move o NPC; várias opções abrem escolha; sem NPC/sem ouro/sem ação → rejeitado.
- **Observações:** Pendência: `navio-npc-naval-ou-pirata`; o helper percorre todos os NPCs ativos (não filtra apenas navais).
- **Verificação da cópia:** Esta carta compartilha o efeito `ATIVIDADE_NAVAL` com `CARTA-GLORIA-50`; execute o mesmo roteiro usando `CARTA-GLORIA-51` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Pendências do catálogo:** `navio-npc-naval-ou-pirata`
- **Evidência automatizada:** `GloriaCartasTest.carta51AtividadeNavalMoveNpc`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-52 — `CARTA-GLORIA-52` · Ele foi por ali

- **Efeito:** `ELE_FOI_POR_ALI` — janelas `FORA_COMBATE`
- **Objetivo:** Depois de encontrar um NPC, evitar a batalha e, opcionalmente, mover esse NPC a uma zona marítima adjacente.
- **Preparação:** PT-01; existir NPC ativo em zona com adjacente; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `npc` e `destino`. 3) Confirmar que o destino é uma zona adjacente à do NPC.
- **Resultado esperado:** Procura o primeiro NPC (qualquer categoria) em zona com adjacente e move-o para a primeira zona adjacente; sem NPC/zona → `ALVO_INVALIDO`.
- **Observações:** O texto fala em evitar batalha ao encontrar NPC; a implementação atual apenas move o NPC (sem vínculo com o encontro).
- **Evidência automatizada:** `GloriaCartasTest.carta52EleFoiPorAliMoveNpc`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-53 — `CARTA-GLORIA-53` · Perdoar

- **Efeito:** `PERDOAR` — janelas `FORA_COMBATE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-22` (CT-GLO-22)
- **Objetivo:** Pagar 3 ouros por nível de recompensa removido, quanto puder; trilha em zero é removida.
- **Preparação:** PT-01; atracar em porto; ter ao menos uma nação com recompensa (ex.: INGLATERRA 2) e ouro suficiente (3 por nível; ex.: 6); PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Se houver uma nação com recompensa, confirmar a remoção pelo ouro disponível. 3) Se houver duas ou mais nações, resolver a decisão escolhendo a nação. 4) Conferir ouro e trilha. 5) Testar sem ouro e sem recompensa.
- **Resultado esperado:** Exige estar em porto, pelo menos uma nação com recompensa e saldo em porto ≥3; paga 3 ouros por nível removido (até o disponível); uma nação aplica direto; várias abrem decisão de escolha; trilha em zero é removida; sem ouro/sem recompensa → rejeitado.
- **Observações:** Sem pendência individual no catálogo.
- **Verificação da cópia:** Esta carta compartilha o efeito `PERDOAR` com `CARTA-GLORIA-22`; execute o mesmo roteiro usando `CARTA-GLORIA-53` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta53PerdoarRemoveRecompensa`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-54 — `CARTA-GLORIA-54` · Rerrolar navegação

- **Efeito:** `RERROLAR_NAVEGACAO` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Caso base (mesmo efeito):** `CARTA-GLORIA-29` (CT-GLO-29)
- **Objetivo:** Depois de teste de Navegação em combate, repetir qualquer quantidade de dados próprios ou do oponente; no ataque mercante, repetir dados do teste de Navegação.
- **Preparação:** PT-01; estar em `COMBATE_NAVAL` ou `ATAQUE_MERCANTE`; PT-03 adicionar a carta.
- **Passos:** 1) Usar a carta. 2) Verificar `rerrolado=true` e o novo teste de Navegação. 3) Conferir a janela inline de rerrolagem (seleção de dados) no combate e no ataque mercante.
- **Resultado esperado:** Executa novo teste de Navegação (registrado em `testesPericia`); nas janelas inline de rerrolagem do ataque mercante e do combate naval, habilita a repetição dos dados.
- **Observações:** Sem pendência individual no catálogo.
- **Verificação da cópia:** Esta carta compartilha o efeito `RERROLAR_NAVEGACAO` com `CARTA-GLORIA-29`; execute o mesmo roteiro usando `CARTA-GLORIA-54` e confirme que é **esta cópia** que sai da mão/descarte e produz o efeito.
- **Evidência automatizada:** `GloriaCartasTest.carta54RerrolarNavegacaoExecutaNovoTeste`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-55 — `CARTA-GLORIA-55` · Comissário: Luis Moreno

- **Efeito:** `COMISSARIO_DE_BORDO` — janelas `FORA_COMBATE`
- **Local (especialista):** P11 — Caracas (ESPANHA)
- **Tipo de especialista:** `COMISSARIO_DE_BORDO`
- **Objetivo:** Contratar o comissário de bordo no porto indicado e validar a contratação e o passivo.
- **Preparação:** PT-01; PT-06 atracar em P11 — Caracas (ESPANHA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-55"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-55` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `COMISSARIO_DE_BORDO`, porto de contratação `P11` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Imunidade passiva a ser alvo da carta de glória `Malandragem` (registrado em `RegistroEspecialistas`).
- **Observações:** O texto também promete “+2 ouros extras ao vender mercadorias”, mas esse bônus de venda não está implementado no domínio atual (pendências: `negacao-duvidosa,bonus-por-venda-ou-carga,imunidade-malandragem`).
- **Pendências do catálogo:** `negacao-duvidosa, bonus-por-venda-ou-carga, imunidade-malandragem`
- **Evidência automatizada:** `GloriaCartasTest.carta55EspecialistaComissarioLuisMoreno`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-56 — `CARTA-GLORIA-56` · Comissário: Adrien van Obdam

- **Efeito:** `COMISSARIO_DE_BORDO` — janelas `FORA_COMBATE`
- **Local (especialista):** P13 — St. Maarten (HOLANDA)
- **Tipo de especialista:** `COMISSARIO_DE_BORDO`
- **Objetivo:** Contratar o comissário de bordo no porto indicado e validar a contratação e o passivo.
- **Preparação:** PT-01; PT-06 atracar em P13 — St. Maarten (HOLANDA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-56"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-56` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `COMISSARIO_DE_BORDO`, porto de contratação `P13` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Imunidade passiva a ser alvo da carta de glória `Malandragem` (registrado em `RegistroEspecialistas`).
- **Observações:** O texto também promete “+2 ouros extras ao vender mercadorias”, mas esse bônus de venda não está implementado no domínio atual (pendências: `negacao-duvidosa,bonus-por-venda-ou-carga,imunidade-malandragem`).
- **Pendências do catálogo:** `identidade-adrien-van-obdam, negacao-duvidosa, bonus-por-venda-ou-carga, imunidade-malandragem`
- **Evidência automatizada:** `GloriaCartasTest.carta56EspecialistaComissarioAdrienVanObdam`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-57 — `CARTA-GLORIA-57` · Médico: Adrien van Obdam

- **Efeito:** `MEDICO_DO_NAVIO` — janelas `COMBATE_NAVAL,COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Local (especialista):** P12 — Curaçao (HOLANDA)
- **Tipo de especialista:** `MEDICO_DO_NAVIO`
- **Objetivo:** Contratar o médico do navio no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P12 — Curaçao (HOLANDA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-57"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-57` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MEDICO_DO_NAVIO`, porto de contratação `P12` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: após batalha (inclusive ataque mercante), testar Liderança e recuperar 1 tripulação por sucesso; imunidade a Praga. **Passivo ainda não implementado no domínio atual** (só enum/contratação/JSON/saque).
- **Observações:** Apenas contratação; passivo pendente.
- **Pendências do catálogo:** `identidade-adrien-van-obdam`
- **Evidência automatizada:** `GloriaCartasTest.carta57EspecialistaMedicoAdrienVanObdam`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-58 — `CARTA-GLORIA-58` · Mestre em velejar: Floris Maet

- **Efeito:** `MESTRE_EM_VELEJAR` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Local (especialista):** P12 — Curaçao (HOLANDA)
- **Tipo de especialista:** `MESTRE_EM_VELEJAR`
- **Objetivo:** Contratar o mestre em velejar no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P12 — Curaçao (HOLANDA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-58"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-58` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MESTRE_EM_VELEJAR`, porto de contratação `P12` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: uma vez por batalha (inclusive ataque mercante), repetir qualquer quantidade de dados de um teste de Navegação. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Apenas contratação; passivo pendente.
- **Evidência automatizada:** `GloriaCartasTest.carta58EspecialistaMestreEmVelejarFlorisMaet`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-59 — `CARTA-GLORIA-59` · Mestre em velejar: François de la Charette

- **Efeito:** `MESTRE_EM_VELEJAR` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Local (especialista):** P05 — Petite Goave (FRANCA)
- **Tipo de especialista:** `MESTRE_EM_VELEJAR`
- **Objetivo:** Contratar o mestre em velejar no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P05 — Petite Goave (FRANCA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-59"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-59` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MESTRE_EM_VELEJAR`, porto de contratação `P05` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: uma vez por batalha (inclusive ataque mercante), repetir qualquer quantidade de dados de um teste de Navegação. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Apenas contratação; passivo pendente.
- **Evidência automatizada:** `GloriaCartasTest.carta59EspecialistaMestreEmVelejarFrancoisDeLaCharette`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-60 — `CARTA-GLORIA-60` · Médico: David Byfield

- **Efeito:** `MEDICO_DO_NAVIO` — janelas `COMBATE_NAVAL,COMBATE_TRIPULACAO,ATAQUE_MERCANTE`
- **Local (especialista):** P15 — St. John (INGLATERRA)
- **Tipo de especialista:** `MEDICO_DO_NAVIO`
- **Objetivo:** Contratar o médico do navio no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P15 — St. John (INGLATERRA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-60"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-60` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MEDICO_DO_NAVIO`, porto de contratação `P15` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: após batalha (inclusive ataque mercante), testar Liderança e recuperar 1 tripulação por sucesso; imunidade a Praga. **Passivo ainda não implementado no domínio atual** (só enum/contratação/JSON/saque).
- **Observações:** Apenas contratação; passivo pendente.
- **Evidência automatizada:** `GloriaCartasTest.carta60EspecialistaMedicoDavidByfield`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-61 — `CARTA-GLORIA-61` · Mestre das armas: Joseph Hays

- **Efeito:** `MESTRE_DAS_ARMAS` — janelas `COMBATE_TRIPULACAO`
- **Local (especialista):** P09 — Port Royal (INGLATERRA)
- **Tipo de especialista:** `MESTRE_DAS_ARMAS`
- **Objetivo:** Contratar o mestre das armas no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P09 — Port Royal (INGLATERRA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-61"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-61` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MESTRE_DAS_ARMAS`, porto de contratação `P09` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: em combate de tripulação, não pode ser forçado a repetir Liderança e pode repetir um dado próprio em cada rodada. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Apenas contratação; passivo pendente.
- **Evidência automatizada:** `GloriaCartasTest.carta61EspecialistaMestreDasArmasJosephHays`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-62 — `CARTA-GLORIA-62` · Carpinteiro: Diego Pérez

- **Efeito:** `MESTRE_CARPINTEIRO` — janelas `FORA_COMBATE`
- **Local (especialista):** P07 — Santo Domingo (ESPANHA)
- **Tipo de especialista:** `MESTRE_CARPINTEIRO`
- **Objetivo:** Contratar o carpinteiro no porto indicado e validar o passivo de fim de turno.
- **Preparação:** PT-01; PT-06 atracar em P07 — Santo Domingo (ESPANHA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-62"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-62` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MESTRE_CARPINTEIRO`, porto de contratação `P07` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Ao fim do turno, repara 1 impacto no primeiro local danificado na ordem CASCO→CARGA→MASTROS (ignora CANHOES e TRIPULACAO); registra evento público `ESPECIALISTA` e mensagem privada.
- **Observações:** A cópia `CARTA-GLORIA-63` (Andrew Cobb) tem pendência `efeito-impresso-repeticao-navegacao` e **não repara** ao fim do turno no domínio atual; a `CARTA-GLORIA-62` (Diego Pérez) repara.
- **Evidência automatizada:** `GloriaCartasTest.carta62EspecialistaCarpinteiroDiegoPerez`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-63 — `CARTA-GLORIA-63` · Carpinteiro: Andrew Cobb

- **Efeito:** `MESTRE_CARPINTEIRO`
- **Local (especialista):** P01 — Nassau (INGLATERRA)
- **Tipo de especialista:** `MESTRE_CARPINTEIRO`
- **Objetivo:** Contratar o carpinteiro no porto indicado e validar o passivo de fim de turno.
- **Preparação:** PT-01; PT-06 atracar em P01 — Nassau (INGLATERRA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-63"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-63` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MESTRE_CARPINTEIRO`, porto de contratação `P01` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Ao fim do turno, repara 1 impacto no primeiro local danificado na ordem CASCO→CARGA→MASTROS (ignora CANHOES e TRIPULACAO); registra evento público `ESPECIALISTA` e mensagem privada.
- **Observações:** A cópia `CARTA-GLORIA-63` (Andrew Cobb) tem pendência `efeito-impresso-repeticao-navegacao` e **não repara** ao fim do turno no domínio atual; a `CARTA-GLORIA-62` (Diego Pérez) repara.
- **Pendências do catálogo:** `efeito-impresso-repeticao-navegacao`
- **Evidência automatizada:** `GloriaCartasTest.carta63EspecialistaCarpinteiroAndrewCobb`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-64 — `CARTA-GLORIA-64` · Mestre das armas: Jacques Bonnaire

- **Efeito:** `MESTRE_DAS_ARMAS` — janelas `COMBATE_TRIPULACAO`
- **Local (especialista):** P04 — Tortuga (FRANCA)
- **Tipo de especialista:** `MESTRE_DAS_ARMAS`
- **Objetivo:** Contratar o mestre das armas no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P04 — Tortuga (FRANCA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-64"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-64` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MESTRE_DAS_ARMAS`, porto de contratação `P04` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: em combate de tripulação, não pode ser forçado a repetir Liderança e pode repetir um dado próprio em cada rodada. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Apenas contratação; passivo pendente.
- **Evidência automatizada:** `GloriaCartasTest.carta64EspecialistaMestreDasArmasJacquesBonnaire`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-65 — `CARTA-GLORIA-65` · Mestre atirador: Ramón de Rojas

- **Efeito:** `MESTRE_ATIRADOR` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Local (especialista):** P08 — San Juan (ESPANHA)
- **Tipo de especialista:** `MESTRE_ATIRADOR`
- **Objetivo:** Contratar o mestre atirador no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P08 — San Juan (ESPANHA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-65"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-65` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MESTRE_ATIRADOR`, porto de contratação `P08` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: uma vez por batalha (inclusive ataque mercante), cancelar 1 impacto nos próprios canhões; imunidade a Rerrolar canhão e Tiro frouxo. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Apenas contratação; passivo pendente.
- **Evidência automatizada:** `GloriaCartasTest.carta65EspecialistaMestreAtiradorRamonDeRojas`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-66 — `CARTA-GLORIA-66` · Mestre atirador: Jacob Rapenburgh

- **Efeito:** `MESTRE_ATIRADOR` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Local (especialista):** P13 — St. Maarten (HOLANDA)
- **Tipo de especialista:** `MESTRE_ATIRADOR`
- **Objetivo:** Contratar o mestre atirador no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P13 — St. Maarten (HOLANDA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-66"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-66` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `MESTRE_ATIRADOR`, porto de contratação `P13` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: uma vez por batalha (inclusive ataque mercante), cancelar 1 impacto nos próprios canhões; imunidade a Rerrolar canhão e Tiro frouxo. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Apenas contratação; passivo pendente.
- **Evidência automatizada:** `GloriaCartasTest.carta66EspecialistaMestreAtiradorJacobRapenburgh`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-67 — `CARTA-GLORIA-67` · Observador: Kofi Brunsveldt

- **Efeito:** `OBSERVADOR` — janelas `FORA_COMBATE`
- **Local (especialista):** P12 — Curaçao (HOLANDA)
- **Tipo de especialista:** `OBSERVADOR`
- **Objetivo:** Contratar o observador no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P12 — Curaçao (HOLANDA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-67"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-67` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `OBSERVADOR`, porto de contratação `P12` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: repetir um dado ao Rastrear; imunidade a Neblina e Escolta. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Pendências: `frequencia-repeticao,alcance-imunidade`; apenas contratação.
- **Pendências do catálogo:** `frequencia-repeticao, alcance-imunidade`
- **Evidência automatizada:** `GloriaCartasTest.carta67EspecialistaObservadorKofiBrunsveldt`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-68 — `CARTA-GLORIA-68` · Observador: Julien Dubois

- **Efeito:** `OBSERVADOR` — janelas `FORA_COMBATE`
- **Local (especialista):** P06 — Basse-Terre (FRANCA)
- **Tipo de especialista:** `OBSERVADOR`
- **Objetivo:** Contratar o observador no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P06 — Basse-Terre (FRANCA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-68"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-68` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `OBSERVADOR`, porto de contratação `P06` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: repetir um dado ao Rastrear; imunidade a Neblina e Escolta. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Pendências: `frequencia-repeticao,alcance-imunidade`; apenas contratação.
- **Pendências do catálogo:** `frequencia-repeticao, alcance-imunidade`
- **Evidência automatizada:** `GloriaCartasTest.carta68EspecialistaObservadorJulienDubois`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-69 — `CARTA-GLORIA-69` · Capitão atirador: Raúl de Torres

- **Efeito:** `CAPITAO_ATIRADOR` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Local (especialista):** P10 — Cartagena (ESPANHA)
- **Tipo de especialista:** `CAPITAO_ATIRADOR`
- **Objetivo:** Contratar o capitão atirador no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P10 — Cartagena (ESPANHA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-69"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-69` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `CAPITAO_ATIRADOR`, porto de contratação `P10` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: ao acertar com canhões, pode repetir 1 dado de localização de impacto; inclui disparos das Puas. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Pendência: `cada-vez-multiplos-impactos`; apenas contratação.
- **Pendências do catálogo:** `cada-vez-multiplos-impactos`
- **Evidência automatizada:** `GloriaCartasTest.carta69EspecialistaCapitaoAtiradorRaulDeTorres`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-GLO-70 — `CARTA-GLORIA-70` · Capitão atirador: John Mitchell

- **Efeito:** `CAPITAO_ATIRADOR` — janelas `COMBATE_NAVAL,ATAQUE_MERCANTE`
- **Local (especialista):** P14 — Bridgetown (INGLATERRA)
- **Tipo de especialista:** `CAPITAO_ATIRADOR`
- **Objetivo:** Contratar o capitão atirador no porto indicado e validar a contratação.
- **Preparação:** PT-01; PT-06 atracar em P14 — Bridgetown (INGLATERRA); ter evento/contratação disponível; executar **Porto → Especialista** (`ACAO_PORTO {"atividade":"ESPECIALISTA","carta":"CARTA-GLORIA-70"}`) escolhendo esta carta no catálogo — será feito um teste de **Liderança**: sucesso contrata grátis; falha permite pagar 2 ouros ou desistir. Não é possível contratar dois especialistas do mesmo tipo nem contratar a mesma carta duas vezes.
- **Passos:** 1) Atracar no porto local e abrir **Porto → Especialista**. 2) Escolher `CARTA-GLORIA-70` e confirmar. 3) Em sucesso na Liderança, conferir a contratação (`contratado=true`, custo 0). 4) Em falha, resolver a decisão `PAGAR_2`/`DESISTIR`. 5) Conferir o especialista no tabuleiro (público e privado). 6) Testar o passivo descrito e tentar repetir o tipo (`ESPECIALISTA_DUPLICADO`).
- **Resultado esperado:** Especialista contratado com tipo `CAPITAO_ATIRADOR`, porto de contratação `P14` e visível publicamente; tentar contratar outro do mesmo tipo ou a mesma carta → `ESPECIALISTA_DUPLICADO`; porto errado → `ESPECIALISTA_PORTO_INVALIDO`. Passivo: Texto: ao acertar com canhões, pode repetir 1 dado de localização de impacto; inclui disparos das Puas. **Passivo ainda não implementado no domínio atual**.
- **Observações:** Pendência: `cada-vez-multiplos-impactos`; apenas contratação.
- **Pendências do catálogo:** `cada-vez-multiplos-impactos`
- **Evidência automatizada:** `GloriaCartasTest.carta70EspecialistaCapitaoAtiradorJohnMitchell`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________

## 5.3 Família MISSAO — 25 cartas

Cada uma das 25 cartas tem código de efeito próprio. No fluxo normal, a missão fica **disponível na mesa** no porto `local` (sempre há 2 missões na mesa) e é reivindicada com **Porto → Missão → Reivindicar**, o que testa a perícia indicada (`pericia`) e valida os `requisitos`. O jogador só pode ter **uma missão ativa**; ao reivindicar outra, resolve a decisão escolhendo a nova (a anterior é descartada).

A **conclusão** ocorre no `local-conclusao` (ou zona `conclusao-zona`) conforme o tipo: **Porto → Missão → Concluir** para `TRANSPORTE_ENTRE_PORTOS`, `ACAO_PORTO`, `SEQUENCIA_DE_TESTES`, `PROGRESSO_EM_PORTOS`, `COMBATE_TRIPULACAO`, `VENDA`, `CONTAGEM_DE_BONUS`; **Rastrear → Resolver missão** para `RASTREAR_NO_MAR`; e automaticamente em combate/ataque para `DERROTAR_EMBARCACAO`, `DERROTAR_PIRATA` e `ATAQUE_MERCANTE`. Toda conclusão concede **+1 glória** e **carta de glória** (motivo `MISSAO_CONCLUIDA`); falha genérica descarta a missão (não há `mantem-em-falha` nas cartas atuais).

> **Modo teste:** `ADICIONAR_CARTA_TESTE` com `tipo=MISSAO` **já reivindica** a missão (sem testar perícia/requisito) e define o prazo (`ESCOLTA_REAL`, 6 ações), substituindo a missão ativa anterior. Para validar a reivindicação/requisito, use o fluxo normal no porto `local`.

**Evidências automatizadas: `MissaoEfeitosTest` (uma por carta 01–25), `ResolucaoMissaoTest` (fluxo de resolução/UI) e `MissaoTest` (máquina genérica).**

### Índice de casos

| CT | Carta | Nome | Efeito / tipo | Status |
|---|---|---|---|---|
| CT-MIS-01 | `CARTA-MISSAO-01` | Caçado | `CACADO` | ☐ |
| CT-MIS-02 | `CARTA-MISSAO-02` | Flora de fauna | `FLORA_DE_FAUNA` | ☐ |
| CT-MIS-03 | `CARTA-MISSAO-03` | Carta holandesa de corso | `CARTA_HOLANDESA_DE_CORSO` | ☐ |
| CT-MIS-04 | `CARTA-MISSAO-04` | O pai da desculpa | `O_PAI_DA_DESCULPA` | ☐ |
| CT-MIS-05 | `CARTA-MISSAO-05` | Contrabando de armas | `CONTRABANDO_DE_ARMAS` | ☐ |
| CT-MIS-06 | `CARTA-MISSAO-06` | Magia negra | `MAGIA_NEGRA` | ☐ |
| CT-MIS-07 | `CARTA-MISSAO-07` | Carta francesa de corso | `CARTA_FRANCESA_DE_CORSO` | ☐ |
| CT-MIS-08 | `CARTA-MISSAO-08` | Data proibida | `DATA_PROIBIDA` | ☐ |
| CT-MIS-09 | `CARTA-MISSAO-09` | Mercadores franceses devem morrer | `MERCADORES_FRANCESES_DEVEM_MORRER` | ☐ |
| CT-MIS-10 | `CARTA-MISSAO-10` | Reunir poder | `REUNIR_PODER` | ☐ |
| CT-MIS-11 | `CARTA-MISSAO-11` | Carta espanhola de corso | `CARTA_ESPANHOLA_DE_CORSO` | ☐ |
| CT-MIS-12 | `CARTA-MISSAO-12` | Mate a escória pirata | `MATE_A_ESCORIA_PIRATA` | ☐ |
| CT-MIS-13 | `CARTA-MISSAO-13` | Reunir informação | `REUNIR_INFORMACAO` | ☐ |
| CT-MIS-14 | `CARTA-MISSAO-14` | Siga o caminho | `SIGA_O_CAMINHO` | ☐ |
| CT-MIS-15 | `CARTA-MISSAO-15` | Carta inglesa de corso | `CARTA_INGLESA_DE_CORSO` | ☐ |
| CT-MIS-16 | `CARTA-MISSAO-16` | Postos comerciais holandeses | `POSTOS_COMERCIAIS_HOLANDESES` | ☐ |
| CT-MIS-17 | `CARTA-MISSAO-17` | Fraude suja | `FRAUDE_SUJA` | ☐ |
| CT-MIS-18 | `CARTA-MISSAO-18` | Colonos em perigo | `COLONOS_EM_PERIGO` | ☐ |
| CT-MIS-19 | `CARTA-MISSAO-19` | Carga preciosa | `CARGA_PRECIOSA` | ☐ |
| CT-MIS-20 | `CARTA-MISSAO-20` | Lilly livre | `LILLY_LIVRE` | ☐ |
| CT-MIS-21 | `CARTA-MISSAO-21` | Contratador de navio | `CONTRATADOR_DE_NAVIO` | ☐ |
| CT-MIS-22 | `CARTA-MISSAO-22` | Transporte de prisioneiro | `TRANSPORTE_DE_PRISIONEIRO` | ☐ |
| CT-MIS-23 | `CARTA-MISSAO-23` | Escolta real | `ESCOLTA_REAL` | ☐ |
| CT-MIS-24 | `CARTA-MISSAO-24` | Intimidar estaleiro | `INTIMIDAR_ESTALEIRO` | ☐ |
| CT-MIS-25 | `CARTA-MISSAO-25` | O perito | `O_PERITO` | ☐ |

### Casos de teste


#### CT-MIS-01 — `CARTA-MISSAO-01` · Caçado

- **Efeito / conclusão:** `CACADO` — conclusão `TRANSPORTE_ENTRE_PORTOS` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P04 — Tortuga (FRANCA)
- **Local de conclusão:** P16 — Trinidad (ESPANHA)
- **Recompensa em ouro:** 15
- **Requisito:** `influencia+ao-menos-uma-recompensa`
- **Objetivo:** Validar o transporte Tortuga → Trinidad com pagamento de 15 ouros.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-01` (vira missão ativa reivindicada). Para validar o requisito, usar o fluxo normal: estar em P04 (Tortuga) e reivindicar na mesa (exige Influência e ao menos 1 recompensa).
- **Passos:** 1) Confirmar a missão ativa no tabuleiro do jogador. 2) Navegar até P16 (Trinidad) e atracar (PT-06). 3) **Porto → Missão → Concluir** (`ACAO_PORTO {"atividade":"MISSAO","operacao":"CONCLUIR","missao":"CARTA-MISSAO-01"}`). 4) Conferir recompensa e glória.
- **Resultado esperado:** Conclusão em P16 paga 15 ouros, concede +1 glória e carta de glória; a missão fica `CONCLUIDA` e sai da mesa.
- **Observações:** Pendências: `npc-criado,se-ja-em-jogo,momento-colocacao` (prioridade de caça pirata / novo NPC pirata não implementados).
- **Pendências do catálogo:** `npc-criado, se-ja-em-jogo, momento-colocacao`
- **Evidência automatizada:** `MissaoEfeitosTest.carta01CacadoConcluiTransporteCom15Ouros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-02 — `CARTA-MISSAO-02` · Flora de fauna

- **Efeito / conclusão:** `FLORA_DE_FAUNA` — conclusão `RASTREAR_NO_MAR` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P06 — Basse-Terre (FRANCA)
- **Zona de conclusão:** Z14 — Bridgetown
- **Requisito:** `influencia+sem-recompensa-francesa`
- **Objetivo:** Validar a conclusão por Rastrear na zona Z14 com 5 ouros por sucesso.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-02`. Para o requisito: em P06 (Basse-Terre), Influência e sem recompensa francesa.
- **Passos:** 1) Navegar até a zona Z14 (Bridgetown) e ficar no mar (PT-06). 2) Usar **Rastrear** (PT-08; `RASTREAR {}`). 3) Verificar `missaoConcluida`, `sucessos` e `ouroRecebido`. 4) Repetir em outro cenário obtendo falha no Rastrear.
- **Resultado esperado:** Sucesso no Rastrear na zona Z14 conclui a missão pagando `5 × sucessos` ouros (metadado `recompensa-por-sucesso=5`), com +1 glória e carta de glória; falha descarta a missão.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `MissaoEfeitosTest.carta02FloraDeFaunaConcluiRastreandoZ14Com5PorSucesso`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-03 — `CARTA-MISSAO-03` · Carta holandesa de corso

- **Efeito / conclusão:** `CARTA_HOLANDESA_DE_CORSO` — conclusão `DERROTAR_EMBARCACAO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P13 — St. Maarten (HOLANDA)
- **Requisito:** `influencia+recompensa-nao-holanda`
- **Objetivo:** Validar a carta corsária holandesa: bônus de +3 ouros em ataques mercantes a outras nações e falha ao ganhar recompensa holandesa.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-03`. Para o requisito: em P13 (St. Maarten), Influência e recompensa não holandesa. Preparar um ataque mercante a mercador de nação ≠ HOLANDA (PT-09).
- **Passos:** 1) Confirmar a missão ativa. 2) Realizar ataque mercante bem-sucedido contra nacionalidade ≠ HOLANDA → conferir +3 ouros de bônus. 3) Derrotar uma embarcação (combate naval/tripulação) → conferir conclusão. 4) Em outro cenário, ganhar recompensa HOLANDA → conferir falha da missão.
- **Resultado esperado:** Ataque mercante bem-sucedido contra nação ≠ HOLANDA soma +3 ouros; derrotar embarcação conclui a missão (+1 glória/carta); ganhar recompensa HOLANDA falha e descarta a missão.
- **Observações:** Pendências: `alcance-navios-da-holanda,bonus-com-saque` (“navios holandeses ignoram o jogador” não implementado).
- **Pendências do catálogo:** `alcance-navios-da-holanda, bonus-com-saque`
- **Evidência automatizada:** `MissaoEfeitosTest.carta03CartaHolandesaDeCorsoConcluiAoDerrotarEmbarcacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-04 — `CARTA-MISSAO-04` · O pai da desculpa

- **Efeito / conclusão:** `O_PAI_DA_DESCULPA` — conclusão `SEQUENCIA_DE_TESTES` — perícia de reivindicação `—`
- **Local de reivindicação:** P12 — Curaçao (HOLANDA)
- **Local de conclusão:** P12 — Curaçao (HOLANDA)
- **Recompensa em ouro:** 10
- **Requisito:** `sem-recompensa-holandesa`
- **Objetivo:** Validar a sequência de testes (Rastrear e Influência) em Curaçao com 10 ouros.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-04`. Para o requisito: em P12 (Curaçao), sem recompensa holandesa. Estar em P12 no turno da conclusão.
- **Passos:** 1) Em P12 (Curaçao), após concluir a ação de porto, usar **Porto → Missão → Concluir**. 2) Observar os dois testes (Rastrear e Influência). 3) Conferir o resultado em caso de ambos sucessos e em caso de falha em qualquer um.
- **Resultado esperado:** Executa 2 testes (Rastrear e depois Influência): ambos com sucesso → conclui com 10 ouros + glória/carta; qualquer falha → descarta a missão (sem `mantem-em-falha`).
- **Observações:** Pendências: `posicao-resultante,segundo-teste-na-falha`. A carta não exige perícia na reivindicação.
- **Pendências do catálogo:** `posicao-resultante, segundo-teste-na-falha`
- **Evidência automatizada:** `MissaoEfeitosTest.carta04OPaiDaDesculpaExecutaSequenciaDeTestes`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-05 — `CARTA-MISSAO-05` · Contrabando de armas

- **Efeito / conclusão:** `CONTRABANDO_DE_ARMAS` — conclusão `ACAO_PORTO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P14 — Bridgetown (INGLATERRA)
- **Local de conclusão:** P16 — Trinidad (ESPANHA)
- **Requisito:** `influencia`
- **Objetivo:** Validar o transporte de armas a Trinidad pagando 5 ouros por espaço de carga.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-05`. Para o requisito: em P14 (Bridgetown), Influência. Estar em P16 (Trinidad) no turno da conclusão; anotar a capacidade de carga do navio.
- **Passos:** 1) Navegar até P16 (Trinidad) e atracar. 2) **Porto → Missão → Concluir** (sem teste adicional na conclusão). 3) Conferir `ouroRecebido = 5 × capacidade de carga`.
- **Resultado esperado:** Conclusão em P16 paga `5 × capacidade de carga` ouros (ex.: Escuna 2 → 10; Caravela 4 → 20), +1 glória e carta de glória.
- **Observações:** Pendências: `destino-missao-armas-na-falha,pagamento-capacidade` (restrição de carga/armas não modelada).
- **Pendências do catálogo:** `destino-missao-armas-na-falha, pagamento-capacidade`
- **Evidência automatizada:** `MissaoEfeitosTest.carta05ContrabandoDeArmasPagaPorEspacoDeCarga`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-06 — `CARTA-MISSAO-06` · Magia negra

- **Efeito / conclusão:** `MAGIA_NEGRA` — conclusão `TRANSPORTE_ENTRE_PORTOS` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P02 — Havana (ESPANHA)
- **Local de conclusão:** P05 — Petite Goave (FRANCA)
- **Recompensa em ouro:** 5
- **Requisito:** `influencia`
- **Objetivo:** Validar o transporte Havana → Petite Goave com 5 ouros, 2 cargas e 1 rumor.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-06`. Para o requisito: em P02 (Havana), Influência. Estar em P05 (Petite Goave) e com espaço no porão e baralho de rumores.
- **Passos:** 1) Navegar até P05 (Petite Goave) e atracar. 2) **Porto → Missão → Concluir**. 3) Conferir ouro, cargas no porão e rumor secreto.
- **Resultado esperado:** Conclusão em P05 paga 5 ouros, entrega 2 cartas de carga (respeitando porão/baralho) e 1 rumor secreto (respeitando limite/baralho), +1 glória e carta de glória.
- **Observações:** Pendências: `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor` (testes de Liderança por zona e custos não implementados).
- **Pendências do catálogo:** `momento-primeiro-teste, armazenamento-cartas, limites-carga-rumor`
- **Evidência automatizada:** `MissaoEfeitosTest.carta06MagiaNegraConcluiComDuasCargasEUmRumor`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-07 — `CARTA-MISSAO-07` · Carta francesa de corso

- **Efeito / conclusão:** `CARTA_FRANCESA_DE_CORSO` — conclusão `DERROTAR_EMBARCACAO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P06 — Basse-Terre (FRANCA)
- **Requisito:** `influencia+recompensa-nao-franca`
- **Objetivo:** Validar a carta corsária francesa: +3 ouros em ataques a outras nações e falha ao ganhar recompensa francesa.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-07`. Para o requisito: em P06 (Basse-Terre), Influência e recompensa não francesa. Preparar ataque mercante a nação ≠ FRANÇA.
- **Passos:** 1) Confirmar a missão ativa. 2) Ataque mercante bem-sucedido contra nação ≠ FRANÇA → +3 ouros. 3) Derrotar embarcação → conclusão. 4) Em outro cenário, ganhar recompensa FRANÇA → falha.
- **Resultado esperado:** Bônus de +3 ouros em ataque mercante contra nação ≠ FRANÇA; derrotar embarcação conclui; ganhar recompensa FRANÇA falha/descarta.
- **Observações:** Pendências: `alcance-navios-da-franca,bonus-com-saque`.
- **Pendências do catálogo:** `alcance-navios-da-franca, bonus-com-saque`
- **Evidência automatizada:** `MissaoEfeitosTest.carta07CartaFrancesaDeCorsoConcluiAoDerrotarEmbarcacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-08 — `CARTA-MISSAO-08` · Data proibida

- **Efeito / conclusão:** `DATA_PROIBIDA` — conclusão `ATAQUE_MERCANTE` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P05 — Petite Goave (FRANCA)
- **Recompensa em ouro:** 5
- **Requisito:** `influencia`
- **Objetivo:** Validar a conclusão em ataque mercante bem-sucedido com 5 ouros e suspensão de recompensa/glória de limiar.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-08`. Para o requisito: em P05 (Petite Goave), Influência. Estar no mar com ficha de mercador disponível (PT-09).
- **Passos:** 1) Iniciar ataque mercante (PT-09) e concluí-lo com sucesso. 2) Conferir a conclusão da missão, +5 ouros e ausência de recompensa de ação e de glória de saque ≥12 nesse ataque. 3) Em outro cenário, falhar no ataque → não conclui.
- **Resultado esperado:** Sucesso no ataque mercante conclui a missão pagando 5 ouros; esse ataque não gera recompensa da ação nem glória por saque ≥12; falha no ataque não conclui.
- **Observações:** Pendência: `nao-atacar-ou-falha`.
- **Pendências do catálogo:** `nao-atacar-ou-falha`
- **Evidência automatizada:** `MissaoEfeitosTest.carta08DataProibidaConcluiAtaqueMercanteESuspendeRecompensas`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-09 — `CARTA-MISSAO-09` · Mercadores franceses devem morrer

- **Efeito / conclusão:** `MERCADORES_FRANCESES_DEVEM_MORRER` — conclusão `CONTAGEM_DE_BONUS` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P02 — Havana (ESPANHA)
- **Recompensa em ouro:** 15
- **Requisito:** `influencia`
- **Objetivo:** Validar o bônus de 5 ouros por mercador/jogador francês derrotado e conclusão após 3 eventos.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-09`. Para o requisito: em P02 (Havana), Influência. Preparar 3 ataques mercantes contra nacionalidade FRANÇA (PT-09) em turnos diferentes.
- **Passos:** 1) Confirmar contador 0/3 na visão privada. 2) Realizar ataque mercante bem-sucedido contra mercador francês (ou derrotar jogador francês não pirata). 3) Repetir até 3 eventos, conferindo o contador e o ouro (+5 por evento). 4) No terceiro, conferir a conclusão.
- **Resultado esperado:** Cada evento concede +5 ouros e incrementa o contador; ao atingir 3 eventos a missão conclui (paga 0 na conclusão, após 5×3 = 15 ouros), com +1 glória/carta.
- **Observações:** Pendência: `sobrevivencia-contagem`. O `recompensa-ouro=15` do XML aparece na UI; o pagamento real é 5 por evento.
- **Pendências do catálogo:** `sobrevivencia-contagem`
- **Evidência automatizada:** `MissaoEfeitosTest.carta09MercadoresFrancesesDevemMorrerDaCincoOurosPorEventoEConcluiEmTres`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-10 — `CARTA-MISSAO-10` · Reunir poder

- **Efeito / conclusão:** `REUNIR_PODER` — conclusão `DERROTAR_EMBARCACAO` — perícia de reivindicação `—`
- **Local de reivindicação:** P04 — Tortuga (FRANCA)
- **Requisito:** `ao-menos-uma-recompensa`
- **Objetivo:** Validar a conclusão ao derrotar embarcação pela máquina genérica.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-10`. Para o requisito: em P04 (Tortuga), ao menos 1 recompensa. Preparar um combate/ataque que derrote uma embarcação.
- **Passos:** 1) Confirmar a missão ativa. 2) Derrotar uma embarcação (naval/pirata/jogador) via combate naval ou de tripulação. 3) Conferir a conclusão da missão.
- **Resultado esperado:** Ao derrotar embarcação a missão conclui (0 ouro de missão; +1 glória e carta de glória).
- **Observações:** Pendências: `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao` (uso do navio Alerta Pirata e manutenção do próprio navio não implementados).
- **Pendências do catálogo:** `identificar-alerta-pirata, movimento-controle, expressao-reivindicacao`
- **Evidência automatizada:** `MissaoEfeitosTest.carta10ReunirPoderConcluiAoDerrotarEmbarcacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-11 — `CARTA-MISSAO-11` · Carta espanhola de corso

- **Efeito / conclusão:** `CARTA_ESPANHOLA_DE_CORSO` — conclusão `DERROTAR_EMBARCACAO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P10 — Cartagena (ESPANHA)
- **Requisito:** `influencia+recompensa-nao-espanhola`
- **Objetivo:** Validar a carta corsária espanhola: +3 ouros em ataques a outras nações e falha ao ganhar recompensa espanhola.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-11`. Para o requisito: em P10 (Cartagena), Influência e recompensa não espanhola. Preparar ataque mercante a nação ≠ ESPANHA.
- **Passos:** 1) Confirmar a missão ativa. 2) Ataque mercante bem-sucedido contra nação ≠ ESPANHA → +3 ouros. 3) Derrotar embarcação → conclusão. 4) Em outro cenário, ganhar recompensa ESPANHA → falha.
- **Resultado esperado:** Bônus de +3 ouros em ataque mercante contra nação ≠ ESPANHA; derrotar embarcação conclui; ganhar recompensa ESPANHA falha/descarta.
- **Observações:** Pendências: `alcance-navios-da-espanha,bonus-com-saque`.
- **Pendências do catálogo:** `alcance-navios-da-espanha, bonus-com-saque`
- **Evidência automatizada:** `MissaoEfeitosTest.carta11CartaEspanholaDeCorsoConcluiAoDerrotarEmbarcacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-12 — `CARTA-MISSAO-12` · Mate a escória pirata

- **Efeito / conclusão:** `MATE_A_ESCORIA_PIRATA` — conclusão `DERROTAR_PIRATA` — perícia de reivindicação `—`
- **Local de reivindicação:** P10 — Cartagena (ESPANHA)
- **Recompensa em ouro:** 10
- **Requisito:** `sem-recompensa-espanhola`
- **Objetivo:** Validar a derrota de um pirata (jogador ou NPC) com 10 ouros adicionais.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-12`. Para o requisito: em P10 (Cartagena), sem recompensa espanhola. Preparar a derrota de um pirata jogador ou NPC (ou aguardar NPC pirata de evento).
- **Passos:** 1) Confirmar a missão ativa (não exige Influência). 2) Derrotar um pirata (jogador pirata ou NPC pirata). 3) Conferir o prêmio de pirata + 10 ouros adicionais e a conclusão. 4) Concluir uma missão com rumor `UM_EMPREGADOR_DESESPERADO` ativo → ele não deve disparar depois desta missão.
- **Resultado esperado:** Derrotar pirata conclui a missão pagando 10 ouros adicionais ao prêmio do pirata, +1 glória/carta; o rumor `UM_EMPREGADOR_DESESPERADO` não é acionado após esta missão.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `MissaoEfeitosTest.carta12MateAEscoriaPirataPagaDezOurosAlemDoPremio`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-13 — `CARTA-MISSAO-13` · Reunir informação

- **Efeito / conclusão:** `REUNIR_INFORMACAO` — conclusão `ACAO_PORTO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P01 — Nassau (INGLATERRA)
- **Local de conclusão:** P02 — Havana (ESPANHA)
- **Recompensa em ouro:** 10
- **Requisito:** `influencia`
- **Objetivo:** Validar a ação de porto em Havana com 10 ouros e 1 carta de rumor.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-13`. Para o requisito: em P01 (Nassau), Influência. Estar em P02 (Havana) no turno da conclusão; baralho de rumores com cartas.
- **Passos:** 1) Navegar até P02 (Havana) e atracar. 2) **Porto → Missão → Concluir**. 3) Conferir 10 ouros e rumor secreto concedido.
- **Resultado esperado:** Conclusão em P02 paga 10 ouros e concede 1 rumor secreto (respeitando limite/baralho), +1 glória e carta de glória.
- **Observações:** Pendência: `limite-rumores`.
- **Pendências do catálogo:** `limite-rumores`
- **Evidência automatizada:** `MissaoEfeitosTest.carta13ReunirInformacaoConcedeDezOurosERumor`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-14 — `CARTA-MISSAO-14` · Siga o caminho

- **Efeito / conclusão:** `SIGA_O_CAMINHO` — conclusão `RASTREAR_NO_MAR` — perícia de reivindicação `—`
- **Local de reivindicação:** P08 — San Juan (ESPANHA)
- **Recompensa em ouro:** 10
- **Requisito:** `sem-recompensa-espanhola`
- **Objetivo:** Validar a conclusão ao Rastrear com sucesso um jogador pirata escolhido, com 10 ouros.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-14`. Para o requisito: em P08 (San Juan), sem recompensa espanhola. Outro jogador pirata (recompensa >0) no mar na mesma zona do autor; autor no mar.
- **Passos:** 1) No mar, usar **Rastrear** no jogador pirata escolhido (`RASTREAR {"alvo":"<jogador>"}`). 2) Em sucesso, verificar `missaoConcluida` e `ouroRecebido=10`.
- **Resultado esperado:** Rastrear bem-sucedido contra jogador pirata conclui a missão pagando 10 ouros, +1 glória e carta de glória (não exige porto nem teste na reivindicação).
- **Observações:** Pendências: `quem-luta-sem-navio-espanhol,criacao-controle-batalha` (encontro/luta com navio espanhol não implementado).
- **Pendências do catálogo:** `quem-luta-sem-navio-espanhol, criacao-controle-batalha`
- **Evidência automatizada:** `MissaoEfeitosTest.carta14SigaOCaminhoConcluiAoRastrearJogadorPirata`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-15 — `CARTA-MISSAO-15` · Carta inglesa de corso

- **Efeito / conclusão:** `CARTA_INGLESA_DE_CORSO` — conclusão `DERROTAR_EMBARCACAO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P14 — Bridgetown (INGLATERRA)
- **Requisito:** `influencia+recompensa-nao-inglesa`
- **Objetivo:** Validar a carta corsária inglesa: +3 ouros em ataques a outras nações e falha ao ganhar recompensa inglesa.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-15`. Para o requisito: em P14 (Bridgetown), Influência e recompensa não inglesa. Preparar ataque mercante a nação ≠ INGLATERRA.
- **Passos:** 1) Confirmar a missão ativa. 2) Ataque mercante bem-sucedido contra nação ≠ INGLATERRA → +3 ouros. 3) Derrotar embarcação → conclusão. 4) Em outro cenário, ganhar recompensa INGLATERRA → falha.
- **Resultado esperado:** Bônus de +3 ouros em ataque mercante contra nação ≠ INGLATERRA; derrotar embarcação conclui; ganhar recompensa INGLATERRA falha/descarta.
- **Observações:** Pendências: `alcance-navios-da-inglaterra,bonus-com-saque`.
- **Pendências do catálogo:** `alcance-navios-da-inglaterra, bonus-com-saque`
- **Evidência automatizada:** `MissaoEfeitosTest.carta15CartaInglesaDeCorsoConcluiAoDerrotarEmbarcacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-16 — `CARTA-MISSAO-16` · Postos comerciais holandeses

- **Efeito / conclusão:** `POSTOS_COMERCIAIS_HOLANDESES` — conclusão `PROGRESSO_EM_PORTOS` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P12 — Curaçao (HOLANDA)
- **Local de conclusão:** P12 — Curaçao (HOLANDA)
- **Recompensa em ouro:** 20
- **Requisito:** `influencia+sem-recompensa`
- **Objetivo:** Validar os 4 postos comerciais em portos não holandeses (5 ouros cada) e a conclusão em Curaçao (20 ouros).
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-16`. Para o requisito: em P12 (Curaçao), Influência e sem recompensa. Preparar deslocamento a 4 portos não holandeses distintos (ex.: P01, P02, P06, P09).
- **Passos:** 1) Em cada um de 4 portos não holandeses distintos, atracar e usar **Porto → Missão → Progresso** (`operacao:"PROGRESSO"`). 2) Conferir o teste de Influência, +5 ouros por posto e o contador. 3) Testar posto em porto holandês e novo progresso após 4 postos (rejeitados). 4) Em P12, **Concluir** e conferir +20 ouros.
- **Resultado esperado:** Cada posto bem-sucedido em porto não holandês distinto concede 5 ouros; porto holandês/duplicado é rejeitado; conclusão em P12 exige 4 postos e paga 20 ouros, +1 glória/carta.
- **Observações:** Pendências: `portos-distintos,origem-marcadores,abandono-falha`. A reivindicação testa Influência; o progresso testa Influência novamente.
- **Pendências do catálogo:** `portos-distintos, origem-marcadores, abandono-falha`
- **Evidência automatizada:** `MissaoEfeitosTest.carta16PostosComerciaisHolandesesConcluiAposQuatroPostos`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-17 — `CARTA-MISSAO-17` · Fraude suja

- **Efeito / conclusão:** `FRAUDE_SUJA` — conclusão `COMBATE_TRIPULACAO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P09 — Port Royal (INGLATERRA)
- **Recompensa em ouro:** 10
- **Requisito:** `influencia+12-ouros`
- **Objetivo:** Validar a reivindicação com ≥12 ouros e a conclusão em combate de tripulação, removendo recompensa inglesa.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-17`. Para o requisito: em P09 (Port Royal), Influência e ≥12 ouros. Ter ao menos 1 recompensa INGLATERRA. Preparar um combate de tripulação vencido (adversário tripulação 1 / Liderança 2).
- **Passos:** 1) Confirmar a missão ativa (os 12 ouros não são descontados). 2) Vencer um combate de tripulação enquanto a missão está ativa. 3) Conferir +10 ouros, remoção de 1 recompensa INGLATERRA e conclusão.
- **Resultado esperado:** Exige ≥12 ouros na reivindicação (não desconta); vencer combate de tripulação conclui a missão, paga 10 ouros e remove 1 recompensa INGLATERRA (+1 glória/carta).
- **Observações:** Pendências: `pagamento-12-ouros,empate-sem-vencedor`; os atributos do adversário não são lidos pelo domínio da missão.
- **Pendências do catálogo:** `pagamento-12-ouros, empate-sem-vencedor`
- **Evidência automatizada:** `MissaoEfeitosTest.carta17FraudeSujaConcluiNoCombateDeTripulacaoERemoveRecompensaInglesa`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-18 — `CARTA-MISSAO-18` · Colonos em perigo

- **Efeito / conclusão:** `COLONOS_EM_PERIGO` — conclusão `COMBATE_TRIPULACAO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P07 — Santo Domingo (ESPANHA)
- **Recompensa em ouro:** 10
- **Requisito:** `influencia+sem-recompensa-espanhola`
- **Objetivo:** Validar a conclusão ao vencer combate de tripulação com 10 ouros.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-18`. Para o requisito: em P07 (Santo Domingo), Influência e sem recompensa espanhola. Preparar combate de tripulação vencido (adversário tripulação 2 / Liderança 1).
- **Passos:** 1) Confirmar a missão ativa. 2) Vencer um combate de tripulação. 3) Conferir +10 ouros e a conclusão.
- **Resultado esperado:** Vencer combate de tripulação conclui a missão pagando 10 ouros, +1 glória e carta de glória.
- **Observações:** Pendência: `combate-sem-vencedor,ordem-atividades-porto` (sobreviver/atividades em Santo Domingo pendentes).
- **Pendências do catálogo:** `combate-sem-vencedor, ordem-atividades-porto`
- **Evidência automatizada:** `MissaoEfeitosTest.carta18ColonosEmPerigoConcluiSobrevivendoAoCombateDeTripulacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-19 — `CARTA-MISSAO-19` · Carga preciosa

- **Efeito / conclusão:** `CARGA_PRECIOSA` — conclusão `TRANSPORTE_ENTRE_PORTOS` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P01 — Nassau (INGLATERRA)
- **Local de conclusão:** P14 — Bridgetown (INGLATERRA)
- **Requisito:** `influencia+sem-recompensa+seguro-15-ouros`
- **Objetivo:** Validar o seguro de 15 ouros e as duas opções de conclusão (35 ou 25 + recompensa inglesa).
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-19`; ter ≥15 ouros (o seguro é pago na reivindicação). Para o requisito: em P01 (Nassau), Influência e sem recompensa. Para a opção B, preparar porto francês (ex.: P06).
- **Passos:** 1) Confirmar o débito de 15 ouros na reivindicação. 2) Opção A: ir a P14 (Bridgetown) e **Concluir** → conferir 35 ouros. 3) Em outro cenário, opção B: ir a um porto francês (ex.: P06) e **Concluir** → conferir 25 ouros e +1 recompensa INGLATERRA.
- **Resultado esperado:** Paga 15 ouros de seguro antes de reivindicar; conclusão em P14 paga 35 ouros; conclusão em porto francês paga 25 ouros e concede +1 recompensa INGLATERRA; ambas dão +1 glória/carta.
- **Observações:** Pendências: `momento-cobranca-seguro,joias-capacidade-perda` (carga de joias e perda de capacidade não modeladas).
- **Pendências do catálogo:** `momento-cobranca-seguro, joias-capacidade-perda`
- **Evidência automatizada:** `MissaoEfeitosTest.carta19CargaPreciosaPagaSeguroEOpcoesDeConclusao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-20 — `CARTA-MISSAO-20` · Lilly livre

- **Efeito / conclusão:** `LILLY_LIVRE` — conclusão `COMBATE_TRIPULACAO` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P15 — St. John (INGLATERRA)
- **Recompensa em ouro:** 15
- **Requisito:** `influencia`
- **Objetivo:** Validar a conclusão ao vencer combate de tripulação contra o almirante, com 15 ouros.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-20`. Para o requisito: em P15 (St. John), Influência. Preparar combate de tripulação vencido contra embarcação naval/almirante.
- **Passos:** 1) Confirmar a missão ativa. 2) Vencer o combate de tripulação. 3) Conferir +15 ouros e a conclusão.
- **Resultado esperado:** Vencer combate de tripulação conclui a missão pagando 15 ouros, +1 glória e carta de glória.
- **Observações:** Pendência: `rodadas-combate,detalhes-fuga`.
- **Pendências do catálogo:** `rodadas-combate, detalhes-fuga`
- **Evidência automatizada:** `MissaoEfeitosTest.carta20LillyLivreConcluiAoVencerCombateDeTripulacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-21 — `CARTA-MISSAO-21` · Contratador de navio

- **Efeito / conclusão:** `CONTRATADOR_DE_NAVIO` — conclusão `VENDA` — perícia de reivindicação `—`
- **Local de reivindicação:** P03 — Old Providence (INGLATERRA)
- **Requisito:** `sem-recompensa-inglesa`
- **Objetivo:** Validar o bônus de 3 ouros por carta de madeira vendida em Old Providence e a conclusão na primeira venda elegível.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-21`. Para o requisito: em P03 (Old Providence), sem recompensa inglesa. Ter 1 ou 2 cartas de **MADEIRA** no porão (compradas em P03 ou via PT-05: `CARTA-CARGA-49` a `56`).
- **Passos:** 1) Em P03, atracar e vender a carga de MADEIRA (**Porto → Vender**). 2) Conferir `totalOuros = 3 + 3 = 6` e `bonusMissao=3`. 3) Confirmar a conclusão na primeira venda elegível.
- **Resultado esperado:** Cada carta de MADEIRA vendida em P03 recebe +3 ouros (preço base 3 → 6); a primeira venda elegível conclui a missão (+1 glória/carta, 0 ouro de missão).
- **Observações:** Pendências: `madeira-recomprada,troca-demanda`; a carta não exige teste na reivindicação.
- **Pendências do catálogo:** `madeira-recomprada, troca-demanda`
- **Evidência automatizada:** `MissaoEfeitosTest.carta21ContratadorDeNavioPagaBonusPorMadeiraEConcluiNaVenda`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-22 — `CARTA-MISSAO-22` · Transporte de prisioneiro

- **Efeito / conclusão:** `TRANSPORTE_DE_PRISIONEIRO` — conclusão `TRANSPORTE_ENTRE_PORTOS` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P09 — Port Royal (INGLATERRA)
- **Local de conclusão:** P01 — Nassau (INGLATERRA)
- **Recompensa em ouro:** 10
- **Requisito:** `influencia+sem-recompensa-inglesa`
- **Objetivo:** Validar o transporte Port Royal → Nassau com 10 ouros.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-22`. Para o requisito: em P09 (Port Royal), Influência e sem recompensa inglesa. Estar em P01 (Nassau) no turno da conclusão.
- **Passos:** 1) Navegar até P01 (Nassau) e atracar. 2) **Porto → Missão → Concluir**. 3) Conferir +10 ouros e a conclusão.
- **Resultado esperado:** Conclusão em P01 paga 10 ouros, +1 glória e carta de glória.
- **Observações:** Pendência: `frequencia-duracao-protecao,custos-limites` (alternativa de libertar/contratar como especialista não implementada).
- **Pendências do catálogo:** `frequencia-duracao-protecao, custos-limites`
- **Evidência automatizada:** `MissaoEfeitosTest.carta22TransporteDePrisioneiroConcluiTransporteCom10Ouros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-23 — `CARTA-MISSAO-23` · Escolta real

- **Efeito / conclusão:** `ESCOLTA_REAL` — conclusão `TRANSPORTE_ENTRE_PORTOS` — perícia de reivindicação `INFLUENCIA`
- **Local de reivindicação:** P11 — Caracas (ESPANHA)
- **Local de conclusão:** P02 — Havana (ESPANHA)
- **Recompensa em ouro:** 20
- **Requisito:** `influencia+sem-recompensa`
- **Objetivo:** Validar o prazo de 6 ações e o pagamento de 20 ouros em Havana.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-23` (o modo teste já define o prazo de 6 ações). Para o requisito: em P11 (Caracas), Influência e sem recompensa.
- **Passos:** 1) Confirmar o prazo ativo (6 ações). 2) Navegar até P02 (Havana) e concluir dentro do prazo → conferir 20 ouros. 3) Em outro cenário, deixar o prazo expirar → conferir falha + 1 recompensa ESPANHA.
- **Resultado esperado:** Concluir em P02 dentro de 6 ações paga 20 ouros (+1 glória/carta); expirar o prazo falha/descarta a missão e adiciona +1 recompensa ESPANHA.
- **Observações:** Pendências: `acao-reivindicacao-na-contagem,posicao-havana`. Única carta com `prazo-acoes`.
- **Pendências do catálogo:** `acao-reivindicacao-na-contagem, posicao-havana`
- **Evidência automatizada:** `MissaoEfeitosTest.carta23EscoltaRealConcluiDentroDoPrazoERecebe20Ouros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-24 — `CARTA-MISSAO-24` · Intimidar estaleiro

- **Efeito / conclusão:** `INTIMIDAR_ESTALEIRO` — conclusão `ACAO_PORTO` — perícia de reivindicação `—`
- **Local de reivindicação:** P16 — Trinidad (ESPANHA)
- **Local de conclusão:** P16 — Trinidad (ESPANHA)
- **Requisito:** `sem-recompensa-espanhola`
- **Objetivo:** Validar o teste de Influência em Trinidad, a recompensa espanhola, a saída do porto e o benefício de modificação por 1 ouro.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-24`. Para o requisito: em P16 (Trinidad), sem recompensa espanhola. Estar em P16 e ter um porto com modificação disponível para testar o benefício.
- **Passos:** 1) Em P16, **Porto → Missão → Concluir** (teste de Influência). 2) Conferir `foraDoPorto=true` (navio movido ao mar), +1 recompensa ESPANHA e o desfecho. 3) Em sucesso, voltar ao porto e comprar modificação no estaleiro → conferir custo 1 ouro.
- **Resultado esperado:** Testa Influência; sempre adiciona +1 recompensa ESPANHA e move o navio para o mar; em sucesso, mantém o benefício permanente (modificações por 1 ouro) e conclui a missão; em falha, descarta a missão.
- **Observações:** Pendências: `ordem-teste-recompensa-deslocamento,destino-falha`.
- **Pendências do catálogo:** `ordem-teste-recompensa-deslocamento, destino-falha`
- **Evidência automatizada:** `MissaoEfeitosTest.carta24IntimidarEstaleiroTestaInfluenciaSaiDoPortoEBeneficiaModificacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MIS-25 — `CARTA-MISSAO-25` · O perito

- **Efeito / conclusão:** `O_PERITO` — conclusão `VENDA` — perícia de reivindicação `—`
- **Local de reivindicação:** P06 — Basse-Terre (FRANCA)
- **Local de conclusão:** P06 — Basse-Terre (FRANCA)
- **Requisito:** `sem-recompensa-francesa`
- **Objetivo:** Validar a venda de especiarias compradas em Curaçao por 9 ouros em Basse-Terre.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-MISSAO-25`. Para o requisito: em P06 (Basse-Terre), sem recompensa francesa. Comprar 1–2 cartas de **ESPECIARIAS** em P12 (Curaçao) para que tenham `origem=P12` (ou usar PT-05 antes de visitar P12 — verificar origem registrada).
- **Passos:** 1) Em P06 (Basse-Terre), vender as especiarias originadas de P12 (**Porto → Vender**). 2) Conferir `totalOuros = 9 × cartas elegíveis`. 3) Confirmar a conclusão na primeira venda elegível.
- **Resultado esperado:** Cada especiaria de origem P12 vendida em P06 vale 9 ouros (substitui o preço normal); a primeira venda elegível conclui a missão (+1 glória/carta).
- **Observações:** Pendências: `venda-outras-cargas,pontuacao-demanda`.
- **Pendências do catálogo:** `venda-outras-cargas, pontuacao-demanda`
- **Evidência automatizada:** `MissaoEfeitosTest.carta25OPeritoVendeEspeciariaDeCuracaoPor9OurosEConclui`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________

## 5.4 Família RUMOR — 25 cartas (24 códigos; Cores falsas em 10 e 14)

Rumores são **secretos**: adquiridos na taverna (**Porto → Obter rumor**: 2 ouros + teste de Influência) ou por cartas/eventos; no **modo teste**, `ADICIONAR_CARTA_TESTE` com `tipo=RUMOR` adiciona o rumor como secreto. A investigação acontece no **local** da carta: em porto (`acao=PORTO`, perícia `INFLUENCIA`) via **Porto → Resolver rumor**; no mar (`acao=RASTREAR`, perícia `RASTREAR`) via **Rastrear → Resolver rumor** (`RASTREAR {"investigarRumor":true,"rumor":"<ID>"}`).

Em sucesso, o rumor é **verdadeiro**: aplica o efeito, concede **+1 glória** e **carta de glória** (salvo exceções indicadas) e a carta é descartada ou mantida visível (`manter-visivel=true`, passivos). Em falha, o rumor é **falso**: descartado, sem glória nem ouro. Local/ação errados são rejeitados.

> **Exceções de entrada:** `CARTA-RUMOR-19` não tem `acao`/`local` (não é investigável; dispara após concluir missão) e `CARTA-RUMOR-25` é mantido visível já na obtenção normal (o modo teste o adiciona como secreto, portanto use o fluxo normal ou `FILHA_TAGARELA`).

**Evidências automatizadas: `RumorEfeitosTest` (uma por carta 01–25), `InvestigacaoRumorTest` (fluxo/visibilidade) e `RumorTest`.**

### Índice de casos

| CT | Carta | Nome | Efeito / tipo | Status |
|---|---|---|---|---|
| CT-RUM-01 | `CARTA-RUMOR-01` | O covarde | `O_COVARDE` | ☐ |
| CT-RUM-02 | `CARTA-RUMOR-02` | Ilha do tesouro | `ILHA_DO_TESOURO` | ☐ |
| CT-RUM-03 | `CARTA-RUMOR-03` | Muitas bruxas | `MUITAS_BRUXAS` | ☐ |
| CT-RUM-04 | `CARTA-RUMOR-04` | O navio de escravos | `O_NAVIO_DE_ESCRAVOS` | ☐ |
| CT-RUM-05 | `CARTA-RUMOR-05` | Posto comercial holandês | `POSTO_COMERCIAL_HOLANDES` | ☐ |
| CT-RUM-06 | `CARTA-RUMOR-06` | Las Tres Torres | `LAS_TRES_TORRES` | ☐ |
| CT-RUM-07 | `CARTA-RUMOR-07` | Cavernas costeiras | `CAVERNAS_COSTEIRAS` | ☐ |
| CT-RUM-08 | `CARTA-RUMOR-08` | Perdido no mar | `PERDIDO_NO_MAR` | ☐ |
| CT-RUM-09 | `CARTA-RUMOR-09` | Nobres espanhóis | `NOBRES_ESPANHOIS` | ☐ |
| CT-RUM-10 | `CARTA-RUMOR-10` | Cores falsas | `CORES_FALSAS` | ☐ |
| CT-RUM-11 | `CARTA-RUMOR-11` | Casamento | `CASAMENTO` | ☐ |
| CT-RUM-12 | `CARTA-RUMOR-12` | Navios baratos e reparos | `NAVIOS_BARATOS_E_REPAROS` | ☐ |
| CT-RUM-13 | `CARTA-RUMOR-13` | Alan Armeiro MacCall | `ALAN_MACCALL` | ☐ |
| CT-RUM-14 | `CARTA-RUMOR-14` | Cores falsas | `CORES_FALSAS` | ☐ |
| CT-RUM-15 | `CARTA-RUMOR-15` | Abandonado | `ABANDONADO` | ☐ |
| CT-RUM-16 | `CARTA-RUMOR-16` | Visita ao marquês | `VISITA_AO_MARQUES` | ☐ |
| CT-RUM-17 | `CARTA-RUMOR-17` | Grande suprimento | `GRANDE_SUPRIMENTO` | ☐ |
| CT-RUM-18 | `CARTA-RUMOR-18` | Milhares de produtos | `MILHARES_DE_PRODUTOS` | ☐ |
| CT-RUM-19 | `CARTA-RUMOR-19` | Um empregador desesperado | `UM_EMPREGADOR_DESESPERADO` | ☐ |
| CT-RUM-20 | `CARTA-RUMOR-20` | Tesouro indiano | `TESOURO_INDIANO` | ☐ |
| CT-RUM-21 | `CARTA-RUMOR-21` | A dama de branco | `A_DAMA_DE_BRANCO` | ☐ |
| CT-RUM-22 | `CARTA-RUMOR-22` | O estoque pirata | `O_ESTOQUE_PIRATA` | ☐ |
| CT-RUM-23 | `CARTA-RUMOR-23` | Filha tagarela | `FILHA_TAGARELA` | ☐ |
| CT-RUM-24 | `CARTA-RUMOR-24` | Donaldo Doze Bolsos | `DONALDO_DOZE_BOLSOS` | ☐ |
| CT-RUM-25 | `CARTA-RUMOR-25` | Navio fantasma | `NAVIO_FANTASMA` | ☐ |

### Casos de teste


#### CT-RUM-01 — `CARTA-RUMOR-01` · O covarde

- **Efeito:** `O_COVARDE` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z03 — Old Providence
- **Objetivo:** Validar a escolha entre 5 ouros + 4 cargas ou 10 ouros adicionais + 2 recompensas inglesas.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-01` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z03 — Old Providence e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z03 com Rastrear bem-sucedido. 2) Resolver a decisão `5-ouros+4-cargas` e conferir +5 ouros e até 4 cargas. 3) Repetir e escolher `10-ouros-adicionais+2-recompensas-inglesas`, conferindo +10 ouros e INGLATERRA +2.
- **Resultado esperado:** Sucesso abre escolha entre as duas opções; falha descarta o rumor como falso; em sucesso o rumor verdadeiro concede +1 glória e carta de glória (além do efeito). Opção 1: 5 ouros e até 4 cargas sacadas do baralho; opção 2: 10 ouros e +2 recompensa INGLATERRA.
- **Observações:** Pendências: `recompensas-opcao-matar,obtencao-limite-cargas`.
- **Pendências do catálogo:** `recompensas-opcao-matar, obtencao-limite-cargas`
- **Evidência automatizada:** `RumorEfeitosTest.carta01OCovardeAbreEscolhaEAplicaOpcao1E2`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-02 — `CARTA-RUMOR-02` · Ilha do tesouro

- **Efeito:** `ILHA_DO_TESOURO` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z09 — Port Royal
- **Recompensa em ouro (base):** 20
- **Objetivo:** Validar o combate de tripulação (tripulação 2 / Liderança 2), 20 ouros e morte do capitão na derrota.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-02` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z09 — Port Royal e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z09 com Rastrear bem-sucedido. 2) Resolver o combate de tripulação contra adversário 2/2. 3) Em vitória, conferir +20 ouros; em derrota, confirmar a morte do capitão. 4) Em cenário sem vitória, confirmar 0.
- **Resultado esperado:** Vitória → +20 ouros; derrota → capitão morre; sem vitória → 0. A recompensa automática do rumor é desativada para este código.
- **Observações:** Pendências: `empate-sem-vencedor,momento-ouro`.
- **Pendências do catálogo:** `empate-sem-vencedor, momento-ouro`
- **Evidência automatizada:** `RumorEfeitosTest.carta02IlhaDoTesouroAplicaCombateDeTripulacaoEPerdeMataCovarde`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-03 — `CARTA-RUMOR-03` · Muitas bruxas

- **Efeito:** `MUITAS_BRUXAS` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z07 — Santo Domingo
- **Objetivo:** Validar a escolha entre 10 ouros ou manter a carta visível com serviços gratuitos.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-03` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z07 — Santo Domingo e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z07 com Rastrear bem-sucedido. 2) Escolher `10-ouros` → conferir +10 ouros e carta descartada. 3) Em outro cenário, escolher `carta-visivel+rumor+recrutamento-condicional` → conferir carta visível, rumor obtido e serviços gratuitos em qualquer porto.
- **Resultado esperado:** Opção 1: 10 ouros e descarta a carta. Opção 2: mantém a carta visível e obtém outro rumor do baralho; com a carta visível, recrutamento, contratação de especialista e obtenção de rumor ficam gratuitos e sem teste.
- **Observações:** Pendências: `testes-condicoes-contratacao,limite-rumores`.
- **Pendências do catálogo:** `testes-condicoes-contratacao, limite-rumores`
- **Evidência automatizada:** `RumorEfeitosTest.carta03MuitasBruxasEscolheOuroOuCartaVisivelComServicosGratuitos`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-04 — `CARTA-RUMOR-04` · O navio de escravos

- **Efeito:** `O_NAVIO_DE_ESCRAVOS` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z16 — Trinidad
- **Objetivo:** Validar o combate de tripulação (tripulação 3 / Liderança 1) e a escolha entre reivindicar Galeão ou 15 ouros.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-04` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z16 — Trinidad e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z16 com Rastrear bem-sucedido. 2) Vencer o combate de tripulação contra 3/1. 3) Sem recompensa ESPANHA → conferir 15 ouros automáticos. 4) Com recompensa ESPANHA >0 → resolver a decisão entre `reivindicar-navio` (Galeão) e `15-ouros`.
- **Resultado esperado:** Sobreviver à luta: com recompensa ESPANHA >0, escolha entre Galeão ou 15 ouros; sem recompensa ESPANHA, 15 ouros automáticos. Derrota/empate segue pendência.
- **Observações:** Pendências: `tipo-estado-navio,condicao-15-ouros,empate`.
- **Pendências do catálogo:** `tipo-estado-navio, condicao-15-ouros, empate`
- **Evidência automatizada:** `RumorEfeitosTest.carta04ONavioDeEscravosLutaSobreviveEReivindicaNavioOuRecebe15Ouros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-05 — `CARTA-RUMOR-05` · Posto comercial holandês

- **Efeito:** `POSTO_COMERCIAL_HOLANDES` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z13 — St. Maarten
- **Recompensa em ouro (base):** 10
- **Objetivo:** Validar reparos gratuitos (exceto tripulação), 10 ouros, 5 cargas e 1 recompensa holandesa.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-05` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z13 — St. Maarten e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z13 com Rastrear bem-sucedido. 2) Conferir +10 ouros, reparos de todos os locais exceto TRIPULACAO, 5 cartas de carga sacadas e HOLANDA +1.
- **Resultado esperado:** Concede 10 ouros automáticos, repara todas as avarias exceto TRIPULACAO, saca 5 cartas de carga e dá +1 recompensa HOLANDA; em sucesso verdadeiro, +1 glória e carta de glória.
- **Observações:** Pendências: `alcance-reparos,escolha-cargas,limites`.
- **Pendências do catálogo:** `alcance-reparos, escolha-cargas, limites`
- **Evidência automatizada:** `RumorEfeitosTest.carta05PostoComercialHolandesAplicaOuroCargasERecompensa`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-06 — `CARTA-RUMOR-06` · Las Tres Torres

- **Efeito:** `LAS_TRES_TORRES` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z16 — Trinidad
- **Objetivo:** Validar a escolha entre 15 ouros + recompensa espanhola ou rumor + 5 ouros no mar de Trinidad.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-06` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z16 — Trinidad e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z16 com Rastrear bem-sucedido. 2) Com recompensa ESPANHA = 0, resolver a decisão: opção 1 `15-ouros+recompensa-espanhola` → +15 ouros e ESPANHA +1; em outro cenário, opção 2 → +5 ouros e tentativa de obtenção de rumor secreto. 3) Com recompensa ESPANHA >0, confirmar a aplicação automática da opção 1.
- **Resultado esperado:** Se já houver recompensa ESPANHA >0, aplica automaticamente 15 ouros + ESPANHA +1; senão, escolha: opção 1 = 15 ouros + ESPANHA +1; opção 2 = 5 ouros + tenta obter rumor em segredo (somente se a lista de rumores secretos estiver vazia).
- **Observações:** Pendências: `verificacao-antes-escolha,limite-rumores`.
- **Pendências do catálogo:** `verificacao-antes-escolha, limite-rumores`
- **Evidência automatizada:** `RumorEfeitosTest.carta06LasTresTorresAbreEscolhaEAplicaOpcao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-07 — `CARTA-RUMOR-07` · Cavernas costeiras

- **Efeito:** `CAVERNAS_COSTEIRAS` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z10 — Cartagena
- **Flags:** `manter-visivel=true`
- **Objetivo:** Validar a manutenção da carta visível para depositar/recuperar ouro nas cavernas de Cartagena.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-07` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z10 — Cartagena e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z10 com Rastrear bem-sucedido. 2) Confirmar a carta visível. 3) Usar `ACAO_ENTERRAR_OURO {"operacao":"DEPOSITAR","quantidade":5}` → conferir depósito e consumo de ação. 4) Usar `{"operacao":"RECUPERAR","quantidade":5}` → conferir retirada.
- **Resultado esperado:** Sucesso → card mantida visível em Z10; depositar/recuperar ouro guardado nas cavernas da zona, consumindo ação por operação (sem janela).
- **Observações:** Pendências: `vinculo-ouro-enterrado,visibilidade-limites`. O texto usa `acao-rumor=RASTREAR` (mar).
- **Pendências do catálogo:** `vinculo-ouro-enterrado, visibilidade-limites`
- **Evidência automatizada:** `RumorEfeitosTest.carta07CavernasCosteirasDepositaERecuperaOuroNaZonaMaritima`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-08 — `CARTA-RUMOR-08` · Perdido no mar

- **Efeito:** `PERDIDO_NO_MAR` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z12 — Curaçao
- **Recompensa em ouro (base):** 10
- **Objetivo:** Validar 10 ouros e a remoção completa das recompensas holandesas no mar de Curaçao.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-08` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z12 — Curaçao e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z12 com Rastrear bem-sucedido. 2) Conferir +10 ouros e HOLANDA = 0 (quando havia >0).
- **Resultado esperado:** Concede 10 ouros automáticos e remove toda recompensa HOLANDA; em sucesso verdadeiro, +1 glória e carta de glória.
- **Observações:** Sem pendência individual no catálogo.
- **Evidência automatizada:** `RumorEfeitosTest.carta08PerdidoNoMarAplicaOuroERemoveRecompensasHolandesas`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-09 — `CARTA-RUMOR-09` · Nobres espanhóis

- **Efeito:** `NOBRES_ESPANHOIS` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z02 — Havana
- **Recompensa em ouro (base):** 15
- **Flags:** `manter-visivel=true`
- **Objetivo:** Validar 15 ouros, recompensa espanhola e a carta visível que evita combate naval espanhol.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-09` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z02 — Havana e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z02 com Rastrear bem-sucedido. 2) Conferir +15 ouros e ESPANHA +1. 3) Com a carta visível, ser encontrado por um navio naval espanhol → conferir que o primeiro encontro é evitado e a carta é consumida.
- **Resultado esperado:** Concede 15 ouros automáticos e +1 recompensa ESPANHA; a carta visível evita o primeiro encontro com navio naval espanhol (carta consumida).
- **Observações:** Pendências: `janela-descarte,efeitos-anteriores`.
- **Pendências do catálogo:** `janela-descarte, efeitos-anteriores`
- **Evidência automatizada:** `RumorEfeitosTest.carta09NobresEspanhoisDaRecompensaEAcartaVisivelEvitaCombateEspanhol`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-10 — `CARTA-RUMOR-10` · Cores falsas

- **Efeito:** `CORES_FALSAS` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P09 — Port Royal (INGLATERRA)
- **Flags:** `manter-visivel=true`
- **Objetivo:** Validar o custo de 2 ouros, a carta visível, a exigência de 2 sucessos contra navio naval e o descarte com recompensa.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-10` (tipo RUMOR — entra como rumor secreto); atracar em P09 — Port Royal (INGLATERRA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Com ≥2 ouros, investigar no porto P09 (Port Royal) com Influência bem-sucedida. 2) Conferir débito de 2 ouros e carta visível. 3) Ser encontrado por navio naval (2 sucessos de Rastrear) → confirmar consumo da carta e +1 recompensa da nação naval. 4) Testar com apenas 1 sucesso (não encontra) e sem 2 ouros (rejeitado).
- **Resultado esperado:** Exige pagar 2 ouros (descontados no efeito); sucesso → carta visível; navios navais exigem 2 sucessos em Rastrear para encontrar o jogador; ao ser encontrado, a carta é consumida e gera +1 recompensa da nação naval do NPC.
- **Observações:** Pendências: `pagamento-2-ouros,abrangencia-dois-sucessos`. Esta carta é idêntica à `CARTA-RUMOR-14`.
- **Pendências do catálogo:** `pagamento-2-ouros, abrangencia-dois-sucessos`
- **Evidência automatizada:** `RumorEfeitosTest.cartas10E14CoresFalsasPagamCustoExigemDoisSucessosEDescartamComRecompensa / carta10CoresFalsasExigeDoisSucessosDeRastrearDoNavioNaval`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-11 — `CARTA-RUMOR-11` · Casamento

- **Efeito:** `CASAMENTO` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P01 — Nassau (INGLATERRA)
- **Objetivo:** Validar o bônus de 2 ouros por carga vendida no turno em Nassau, exceto madeira.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-11` (tipo RUMOR — entra como rumor secreto); atracar em P01 — Nassau (INGLATERRA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P01 (Nassau) com Influência bem-sucedida. 2) No mesmo turno, vender cargas (incluindo uma de MADEIRA) → conferir +2 ouros por carta, exceto MADEIRA. 3) Confirmar que a venda é permitida mesmo após outra atividade de porto.
- **Resultado esperado:** Na venda do turno em P01, bônus de 2 ouros por carga vendida, exceto mercadoria MADEIRA; a carta permite que a venda ocorra mesmo após outra atividade de porto.
- **Observações:** Pendências: `bonus-por-carta,jogadores-beneficiados`.
- **Pendências do catálogo:** `bonus-por-carta, jogadores-beneficiados`
- **Evidência automatizada:** `RumorEfeitosTest.carta11CasamentoAplicaBonusNaVendaDoTurnoEmNassau`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-12 — `CARTA-RUMOR-12` · Navios baratos e reparos

- **Efeito:** `NAVIOS_BARATOS_E_REPAROS` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P02 — Havana (ESPANHA)
- **Objetivo:** Validar os preços especiais em Havana: reparo completo 2 ouros, fragata/galeão 25 ouros, modificação 1 ouro.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-12` (tipo RUMOR — entra como rumor secreto); atracar em P02 — Havana (ESPANHA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P02 (Havana) com Influência bem-sucedida. 2) Testar **Estaleiro → Reparar** completo (custo 2), **Comprar navio** fragata/galeão (25) e **Comprar modificação** (1) no mesmo turno.
- **Resultado esperado:** No turno da carta em P02: reparo completo por 2 ouros; fragata/galeão por 25 ouros; modificação por 1 ouro; após o turno, preços normais.
- **Observações:** Pendências: `reparo-tripulacao,desconto-venda-disponibilidade`.
- **Pendências do catálogo:** `reparo-tripulacao, desconto-venda-disponibilidade`
- **Evidência automatizada:** `RumorEfeitosTest.carta12NaviosBaratosEReparosAplicaPrecosEmHavana`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-13 — `CARTA-RUMOR-13` · Alan Armeiro MacCall

- **Efeito:** `ALAN_MACCALL` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P01 — Nassau (INGLATERRA)
- **Flags:** `manter-visivel=true`
- **Objetivo:** Validar a carta como especialista: armas especiais por 1 ouro e reparo gratuito de 1 canhão após batalha.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-13` (tipo RUMOR — entra como rumor secreto); atracar em P01 — Nassau (INGLATERRA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P01 (Nassau) com Influência bem-sucedida. 2) Confirmar a carta visível. 3) Comprar uma arma especial no estaleiro → conferir custo 1 ouro. 4) Vencer batalha/ataque com dano em CANHOES → conferir reparo de 1 ponto.
- **Resultado esperado:** Com a carta visível: armas especiais custam 1 ouro (`RegrasEstaleiro.custoCompraArma(true)`); após batalha/ataque mercante/combate de tripulação, repara 1 dano em CANHOES (se o capitão não morreu).
- **Observações:** Pendências: `custos-restricoes-contratacao,conflito-tipo`.
- **Pendências do catálogo:** `custos-restricoes-contratacao, conflito-tipo`
- **Evidência automatizada:** `RumorEfeitosTest.carta13AlanMacCallVendeArmaPorUmOuroEReparaCanhaoAposBatalha`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-14 — `CARTA-RUMOR-14` · Cores falsas

- **Efeito:** `CORES_FALSAS` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P09 — Port Royal (INGLATERRA)
- **Flags:** `manter-visivel=true`
- **Objetivo:** Validar a cópia de Cores falsas (mesmo efeito da carta 10).
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-14` (tipo RUMOR — entra como rumor secreto); atracar em P09 — Port Royal (INGLATERRA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** Repetir o roteiro do caso base da carta 10 usando `CARTA-RUMOR-14`: investigar em P09 com Influência, conferir custo 2 ouros, carta visível, exigência de 2 sucessos e descarte com recompensa.
- **Resultado esperado:** Mesmo comportamento de `CARTA-RUMOR-10`; confirmar que a carta 14 é a consumida nos efeitos.
- **Observações:** Pendências: `pagamento-2-ouros,abrangencia-dois-sucessos`.
- **Pendências do catálogo:** `pagamento-2-ouros, abrangencia-dois-sucessos`
- **Evidência automatizada:** `RumorEfeitosTest.cartas10E14CoresFalsasPagamCustoExigemDoisSucessosEDescartamComRecompensa`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-15 — `CARTA-RUMOR-15` · Abandonado

- **Efeito:** `ABANDONADO` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z02 — Havana
- **Flags:** `manter-visivel=true`
- **Objetivo:** Validar os benefícios em Havana com a carta visível: entrada sempre permitida, recrutamento e rumor gratuitos/sem teste.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-15` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z02 — Havana e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z02 com Rastrear bem-sucedido. 2) Confirmar a carta visível. 3) Entrar em Havana mesmo com recompensa espanhola; recrutar (sem teste e grátis); obter rumor (sem teste e grátis).
- **Resultado esperado:** Carta visível em Z02: entrada no porto de Havana sempre permitida; recrutamento gratuito e sem teste de Liderança; obtenção de rumor gratuita e sem teste de Influência.
- **Observações:** Pendências: `dispensa-teste-recrutamento,alcance-gratuidade`.
- **Pendências do catálogo:** `dispensa-teste-recrutamento, alcance-gratuidade`
- **Evidência automatizada:** `RumorEfeitosTest.carta15AbandonadoMantidoVisivelDeixaObterRumorGratuitoEmHavana`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-16 — `CARTA-RUMOR-16` · Visita ao marquês

- **Efeito:** `VISITA_AO_MARQUES` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P06 — Basse-Terre (FRANCA)
- **Flags:** `manter-visivel=true`
- **Objetivo:** Validar que a carta visível em Basse-Terre dispensa Influência em portos franceses para rumor e missão.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-16` (tipo RUMOR — entra como rumor secreto); atracar em P06 — Basse-Terre (FRANCA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P06 (Basse-Terre) com Influência bem-sucedida. 2) Confirmar a carta visível. 3) Em porto francês, obter rumor sem teste de Influência (custo normal, salvo gratuidade); reivindicar missão que exige Influência sem teste.
- **Resultado esperado:** Carta visível: obtenção de rumor dispensa teste de Influência (custo continua o de `RegrasRumor`); reivindicação de missão com requisito Influência dispensa o teste.
- **Observações:** Pendência: `custos-rumores`.
- **Pendências do catálogo:** `custos-rumores`
- **Evidência automatizada:** `RumorEfeitosTest.carta16VisitaAoMarquesDispensaTesteParaObterRumorEmPortoFrances`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-17 — `CARTA-RUMOR-17` · Grande suprimento

- **Efeito:** `GRANDE_SUPRIMENTO` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P13 — St. Maarten (HOLANDA)
- **Objetivo:** Validar a compra de mercadorias a 1 ouro por carta no turno em St. Maarten.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-17` (tipo RUMOR — entra como rumor secreto); atracar em P13 — St. Maarten (HOLANDA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P13 (St. Maarten) com Influência bem-sucedida. 2) Consultar/comprar a oferta de compra no mesmo turno → conferir custo 1 ouro por carta.
- **Resultado esperado:** Na consulta de compra do turno em P13, as compras normais de carga custam 1 ouro por carta.
- **Observações:** Pendência: `alcance-compras-excepcionais`.
- **Pendências do catálogo:** `alcance-compras-excepcionais`
- **Evidência automatizada:** `RumorEfeitosTest.carta17GrandeSuprimentoCobraUmOuroPorCartaNoTurno`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-18 — `CARTA-RUMOR-18` · Milhares de produtos

- **Efeito:** `MILHARES_DE_PRODUTOS` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P05 — Petite Goave (FRANCA)
- **Objetivo:** Validar a oferta de 5 cartas de carga fora de demanda em Petite Goave.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-18` (tipo RUMOR — entra como rumor secreto); atracar em P05 — Petite Goave (FRANCA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P05 (Petite Goave) com Influência bem-sucedida. 2) Na próxima consulta de compra no porto, conferir a oferta com 5 cartas de carga e sem descarte por demanda.
- **Resultado esperado:** Na próxima consulta de compra em P05, a oferta tem 5 cartas de carga e ignora a demanda do porto (`ignorarDemanda=true`).
- **Observações:** Pendências: `escolha-ou-sorteio,custo,reorganizacao-baralho`.
- **Pendências do catálogo:** `escolha-ou-sorteio, custo, reorganizacao-baralho`
- **Evidência automatizada:** `RumorEfeitosTest.carta18MilharesDeProdutosOfereceCincoCargasForaDeDemanda`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-19 — `CARTA-RUMOR-19` · Um empregador desesperado

- **Efeito:** `UM_EMPREGADOR_DESESPERADO` — ação `—` — perícia `INFLUENCIA`
- **Recompensa em ouro (base):** 5
- **Flags:** `revelar=true`
- **Objetivo:** Validar o disparo do rumor ao concluir uma missão: Influência e +5 ouros em sucesso.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-19` (entra como rumor secreto; não é investigável diretamente por não ter ação/local). PT-03 adicionar uma missão (ex.: `CARTA-MISSAO-01`) e preparar a conclusão (ex.: P16).
- **Passos:** 1) Concluir a missão ativa distinta de `MATE_A_ESCORIA_PIRATA`. 2) Observar a remoção do rumor secreto, o descarte da carta e o teste de Influência. 3) Em sucesso, conferir +5 ouros adicionais; em falha, nenhum bônus.
- **Resultado esperado:** Ao concluir uma missão (exceto `MATE_A_ESCORIA_PIRATA`), se houver rumor secreto com este código: remove-o, descarta a carta, testa Influência e, em sucesso, concede 5 ouros adicionais.
- **Observações:** Pendências: `momento-gloria,destino-carta-falha`. Não é investigável pelo fluxo comum (sem `acao`/`local`).
- **Pendências do catálogo:** `momento-gloria, destino-carta-falha`
- **Evidência automatizada:** `RumorEfeitosTest.carta19UmEmpregadorDesesperadoTestaInfluenciaAposConcluirMissao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-20 — `CARTA-RUMOR-20` · Tesouro indiano

- **Efeito:** `TESOURO_INDIANO` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z10 — Cartagena
- **Recompensa em ouro (base):** 15
- **Objetivo:** Validar o combate de tripulação (tripulação 2 / Liderança 1), 15 ouros e a divergência de ação (símbolo de porto x texto de Rastrear).
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-20` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z10 — Cartagena e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z10 com Rastrear bem-sucedido. 2) Resolver o combate de tripulação contra 2/1. 3) Em vitória, conferir +15 ouros; em derrota, confirmar a morte do capitão.
- **Resultado esperado:** Vitória → +15 ouros; derrota → capitão morre; recompensa automática desativada para este código.
- **Observações:** Pendências: `simbolo-porto-vs-texto-rastrear,empate`. O catálogo registra `local-texto=Z10` e ação RASTREAR.
- **Pendências do catálogo:** `simbolo-porto-vs-texto-rastrear, empate`
- **Evidência automatizada:** `RumorEfeitosTest.carta20TesouroIndianoAplicaCombateERecompensaDe15Ouros`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-21 — `CARTA-RUMOR-21` · A dama de branco

- **Efeito:** `A_DAMA_DE_BRANCO` — ação `RASTREAR` — perícia `RASTREAR`
- **Local de investigação:** Z14 — Bridgetown
- **Objetivo:** Validar a reivindicação de uma fragata avariada (casco 2 danos; mastros, canhões e carga destruídos) e a transferência de tripulação.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-21` (tipo RUMOR — entra como rumor secreto); navegar até o mar de Z14 — Bridgetown e usar **Rastrear → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no mar de Z14 com Rastrear bem-sucedido. 2) Conferir o novo navio: FRAGATA com CASCO 2 de dano e MASTROS/CANHOES/CARGA destruídos (3 cada). 3) Conferir a tripulação transferida (`min(tripulação atual, 3)`). 4) Confirmar a redistribuição de modificações.
- **Resultado esperado:** Sucesso reivindica uma FRAGATA com CASCO com 2 de dano e MASTROS, CANHOES e CARGA totalmente destruídos; transfere a tripulação limitada à capacidade do novo navio; redistribui modificações.
- **Observações:** Pendências: `simbolo-porto-vs-texto-rastrear,estado-recursos-troca`. Ação registrada no catálogo: RASTREAR em Z14.
- **Pendências do catálogo:** `simbolo-porto-vs-texto-rastrear, estado-recursos-troca`
- **Evidência automatizada:** `RumorEfeitosTest.carta21ADamaDeBrancoReivindicaFragataAvariadaETransfereTripulacao`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-22 — `CARTA-RUMOR-22` · O estoque pirata

- **Efeito:** `O_ESTOQUE_PIRATA` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P07 — Santo Domingo (ESPANHA)
- **Recompensa em ouro (base):** 15
- **Objetivo:** Validar 15 ouros e a colocação/movimentação do NPC Alerta Pirata na zona de Santo Domingo.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-22` (tipo RUMOR — entra como rumor secreto); atracar em P07 — Santo Domingo (ESPANHA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P07 (Santo Domingo) com Influência bem-sucedida. 2) Conferir +15 ouros e o NPC `Alerta Pirata` em Z07 (categoria PIRATA, escuna, DESCONHECIDA). 3) Sair do porto (ou mover) com o jogador pirata → confirmar que o Alerta Pirata rastreia o jogador mesmo sendo pirata.
- **Resultado esperado:** Concede 15 ouros automáticos e cria (ou move) o NPC Alerta Pirata para a zona do porto P07; ao sair do porto, ele rastreia o jogador mesmo sendo pirata.
- **Observações:** Pendências: `identificar-alerta-pirata,momento-rastreio,comportamento-inativo`.
- **Pendências do catálogo:** `identificar-alerta-pirata, momento-rastreio, comportamento-inativo`
- **Evidência automatizada:** `RumorEfeitosTest.carta22OEstoquePirataDa15OurosEColocaAlertaPirataNaZona`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-23 — `CARTA-RUMOR-23` · Filha tagarela

- **Efeito:** `FILHA_TAGARELA` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P06 — Basse-Terre (FRANCA)
- **Objetivo:** Validar a compra de 3 rumores com escolha de 1 e a obrigatoriedade de manter o Navio fantasma se ele aparecer.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-23` (tipo RUMOR — entra como rumor secreto); atracar em P06 — Basse-Terre (FRANCA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P06 (Basse-Terre) com Influência bem-sucedida. 2) Observar a decisão com as cartas sacadas (até 3). 3) Escolher uma e conferir o rumor mantido e os não escolhidos no descarte. 4) Em cenário em que `NAVIO_FANTASMA` aparece, confirmar que ele é a única opção.
- **Resultado esperado:** Saca até 3 cartas de rumor; se alguma for NAVIO_FANTASMA, oferece apenas essa; senão oferece todas; a escolhida é entregue (visível se permite outro rumor) e as demais descartadas.
- **Observações:** Pendências: `escolha-descarte-navio-fantasma,interacao-rumor-atual`.
- **Pendências do catálogo:** `escolha-descarte-navio-fantasma, interacao-rumor-atual`
- **Evidência automatizada:** `RumorEfeitosTest.carta23FilhaTagarelaCompraTresRumoresEEscolheUm / carta23FilhaTagarelaObrigaManterNavioFantasma`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-24 — `CARTA-RUMOR-24` · Donaldo Doze Bolsos

- **Efeito:** `DONALDO_DOZE_BOLSOS` — ação `PORTO` — perícia `INFLUENCIA`
- **Local de investigação:** P11 — Caracas (ESPANHA)
- **Flags:** `manter-visivel=true`
- **Objetivo:** Validar a carta como especialista de venda: 1 ouro por sucesso de Influência e perda de carga na falha.
- **Preparação:** PT-01; PT-03 adicionar `CARTA-RUMOR-24` (tipo RUMOR — entra como rumor secreto); atracar em P11 — Caracas (ESPANHA) e usar **Porto → Resolver rumor** (PT-12).
- **Passos:** 1) Investigar no porto P11 (Caracas) com Influência bem-sucedida. 2) Confirmar a carta visível. 3) No turno seguinte, vender cargas → em sucesso de Influência, conferir +1 ouro por sucesso; em falha, confirmar a perda de uma carga escolhida (automática se só restar 1). 4) Confirmar que a carta não é consumida pela venda.
- **Resultado esperado:** Carta visível: em cada venda executa teste de Influência (`RUMOR:<id>`); sucesso → +1 ouro por sucesso; falha → perde 1 carga (escolhida se houver mais de uma; automática se só uma); não é consumida.
- **Observações:** Pendências: `momento-teste,frequencia,tipo-especialista`.
- **Pendências do catálogo:** `momento-teste, frequencia, tipo-especialista`
- **Evidência automatizada:** `RumorEfeitosTest.carta24DonaldoDozeBolsosDaUmOuroPorSucessoNaVenda / carta24DonaldoDozeBolsosFalhaNaInfluenciaPerdeCargaEscolhida`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-RUM-25 — `CARTA-RUMOR-25` · Navio fantasma

- **Efeito:** `NAVIO_FANTASMA` — ação `—` — perícia `—`
- **Flags:** `manter-visivel=true`, `permite-outro-rumor=true`
- **Objetivo:** Validar o rumor especial mantido visível que não impede outro rumor e testa Liderança na primeira tentativa de mover à zona do porto de origem.
- **Preparação:** PT-01; **recomendado obter pelo fluxo normal** (Porto → Obter rumor) até sortear `CARTA-RUMOR-25`, pois ele é mantido visível automaticamente; o modo teste adiciona como rumor secreto e não é investigável (sem ação/local). Alternativa: usar `FILHA_TAGARELA` com o Navio fantasma no baralho para forçá-lo.
- **Passos:** 1) Confirmar a carta visível e que outro rumor pode coexistir. 2) Estando atracado no porto de origem do capitão, tentar mover para o mar da zona do porto de origem. 3) Observar o teste de Liderança: sucesso → movimento ocorre; falha → ação consumida e movimento bloqueado. 4) Confirmar que a carta é consumida na primeira tentativa.
- **Resultado esperado:** Carta visível não impede possuir outro rumor; na primeira tentativa de mover para o mar da zona do porto de origem: sucesso na Liderança continua o movimento; falha consome a ação e bloqueia o movimento; a carta é consumida na primeira tentativa (sucesso ou falha).
- **Observações:** Pendências: `custo-movimento,compra-carta-gloria`. O modo teste não o coloca como visível automaticamente; use o fluxo normal.
- **Pendências do catálogo:** `custo-movimento, compra-carta-gloria`
- **Evidência automatizada:** `RumorEfeitosTest.carta25NavioFantasmaTestaLiderancaNaPrimeiraTentativaEmZonaDeOrigem`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________

## 5.5 Família CARGA — 64 cartas (8 mercadorias × 8 cartas)

As cartas de carga têm **dois usos**: (1) **comércio** — comprar em porto (oferta secreta) e vender (preço base **3 ouros**; **6** em demanda; modificadores da zona, ex.: Nassau 2, Havana 7 para não piratas em demanda); (2) **ataques mercantes** — as 3 cartas sacadas determinam o **saque** (soma de `saque-ouro`), a **fuga** (soma de `fuga`, comparada à manobrabilidade do atacante) e os **impactos** (`impacto-*` = 1 dano no local).

Os atributos de saque/fuga/impacto **não** afetam o preço de comércio. No modo teste só é possível adicionar carga ao porão (PT-05, respeitando a capacidade); não há como forçar uma carta específica a ser sorteada no ataque mercante. Para validar o atributo de ataque de uma carta específica: (a) confira os dados estruturados no catálogo **Carga**; (b) repita ataques mercantes até a carta aparecer; (c) use as evidências automatizadas de ataque mercante.

Fluxo do ataque mercante (PT-09): sacar 3 cartas → teste de **Navegação** → gastar sucessos (sacar/descartar/trocar carta) → janela de cartas de glória/armas → resolver ícones: se a **fuga** ≥ manobrabilidade do atacante, o mercador escapa (impactos ainda aplicam); se nenhum local foi destruído e não escapou, o ataque é bem-sucedido e concede o **ouro de saque** (e permite guardar cargas no porão).

**Evidências automatizadas: `RastreioMercanteTest`, `AtaqueMercanteLimiarGloriaDraftTest`, `AtaqueMercanteTrocaCargaCompletoTest`.**

### Índice de casos

| CT | Carta | Nome | Efeito / tipo | Status |
|---|---|---|---|---|
| CT-CAR-01 | `CARTA-CARGA-01` | COMIDA — saque 1 — FUGA | `saque 1; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-02 | `CARTA-CARGA-02` | COMIDA — saque 2 — FUGA | `saque 2; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-03 | `CARTA-CARGA-03` | COMIDA — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em MASTROS` | ☐ |
| CT-CAR-04 | `CARTA-CARGA-04` | COMIDA — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-05 | `CARTA-CARGA-05` | COMIDA — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em MASTROS` | ☐ |
| CT-CAR-06 | `CARTA-CARGA-06` | COMIDA — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em TRIPULACAO` | ☐ |
| CT-CAR-07 | `CARTA-CARGA-07` | COMIDA — saque 4 — FUGA | `saque 4; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-08 | `CARTA-CARGA-08` | COMIDA — saque 5 — FUGA | `saque 5; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-09 | `CARTA-CARGA-09` | ESPECIARIAS — saque 1 — IMPACTO | `saque 1; ícone de impacto 1 em TRIPULACAO` | ☐ |
| CT-CAR-10 | `CARTA-CARGA-10` | ESPECIARIAS — saque 2 — IMPACTO | `saque 2; ícone de impacto 1 em MASTROS` | ☐ |
| CT-CAR-11 | `CARTA-CARGA-11` | ESPECIARIAS — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em TRIPULACAO` | ☐ |
| CT-CAR-12 | `CARTA-CARGA-12` | ESPECIARIAS — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em TRIPULACAO` | ☐ |
| CT-CAR-13 | `CARTA-CARGA-13` | ESPECIARIAS — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-14 | `CARTA-CARGA-14` | ESPECIARIAS — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-15 | `CARTA-CARGA-15` | ESPECIARIAS — saque 4 — IMPACTO | `saque 4; ícone de impacto 1 em CASCO` | ☐ |
| CT-CAR-16 | `CARTA-CARGA-16` | ESPECIARIAS — saque 5 — FUGA | `saque 5; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-17 | `CARTA-CARGA-17` | TECIDOS — saque 1 — IMPACTO | `saque 1; ícone de impacto 1 em MASTROS` | ☐ |
| CT-CAR-18 | `CARTA-CARGA-18` | TECIDOS — saque 2 — FUGA | `saque 2; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-19 | `CARTA-CARGA-19` | TECIDOS — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CASCO` | ☐ |
| CT-CAR-20 | `CARTA-CARGA-20` | TECIDOS — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CASCO` | ☐ |
| CT-CAR-21 | `CARTA-CARGA-21` | TECIDOS — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-22 | `CARTA-CARGA-22` | TECIDOS — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-23 | `CARTA-CARGA-23` | TECIDOS — saque 4 — FUGA | `saque 4; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-24 | `CARTA-CARGA-24` | TECIDOS — saque 5 — IMPACTO | `saque 5; ícone de impacto 1 em CANHOES` | ☐ |
| CT-CAR-25 | `CARTA-CARGA-25` | RUM — saque 1 — IMPACTO | `saque 1; ícone de impacto 1 em CASCO` | ☐ |
| CT-CAR-26 | `CARTA-CARGA-26` | RUM — saque 2 — IMPACTO | `saque 2; ícone de impacto 1 em CARGA` | ☐ |
| CT-CAR-27 | `CARTA-CARGA-27` | RUM — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-28 | `CARTA-CARGA-28` | RUM — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-29 | `CARTA-CARGA-29` | RUM — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CANHOES` | ☐ |
| CT-CAR-30 | `CARTA-CARGA-30` | RUM — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CARGA` | ☐ |
| CT-CAR-31 | `CARTA-CARGA-31` | RUM — saque 4 — IMPACTO | `saque 4; ícone de impacto 1 em CANHOES` | ☐ |
| CT-CAR-32 | `CARTA-CARGA-32` | RUM — saque 5 — FUGA | `saque 5; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-33 | `CARTA-CARGA-33` | TABACO — saque 1 — FUGA | `saque 1; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-34 | `CARTA-CARGA-34` | TABACO — saque 2 — IMPACTO | `saque 2; ícone de impacto 1 em CANHOES` | ☐ |
| CT-CAR-35 | `CARTA-CARGA-35` | TABACO — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CARGA` | ☐ |
| CT-CAR-36 | `CARTA-CARGA-36` | TABACO — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-37 | `CARTA-CARGA-37` | TABACO — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-38 | `CARTA-CARGA-38` | TABACO — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-39 | `CARTA-CARGA-39` | TABACO — saque 4 — FUGA | `saque 4; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-40 | `CARTA-CARGA-40` | TABACO — saque 5 — IMPACTO | `saque 5; ícone de impacto 1 em MASTROS` | ☐ |
| CT-CAR-41 | `CARTA-CARGA-41` | CACAU — saque 1 — FUGA | `saque 1; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-42 | `CARTA-CARGA-42` | CACAU — saque 2 — FUGA | `saque 2; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-43 | `CARTA-CARGA-43` | CACAU — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em MASTROS` | ☐ |
| CT-CAR-44 | `CARTA-CARGA-44` | CACAU — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CASCO` | ☐ |
| CT-CAR-45 | `CARTA-CARGA-45` | CACAU — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em TRIPULACAO` | ☐ |
| CT-CAR-46 | `CARTA-CARGA-46` | CACAU — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-47 | `CARTA-CARGA-47` | CACAU — saque 4 — FUGA | `saque 4; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-48 | `CARTA-CARGA-48` | CACAU — saque 5 — IMPACTO | `saque 5; ícone de impacto 1 em CARGA` | ☐ |
| CT-CAR-49 | `CARTA-CARGA-49` | MADEIRA — saque 1 — FUGA | `saque 1; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-50 | `CARTA-CARGA-50` | MADEIRA — saque 2 — FUGA | `saque 2; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-51 | `CARTA-CARGA-51` | MADEIRA — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-52 | `CARTA-CARGA-52` | MADEIRA — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-53 | `CARTA-CARGA-53` | MADEIRA — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CANHOES` | ☐ |
| CT-CAR-54 | `CARTA-CARGA-54` | MADEIRA — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CARGA` | ☐ |
| CT-CAR-55 | `CARTA-CARGA-55` | MADEIRA — saque 4 — IMPACTO | `saque 4; ícone de impacto 1 em CARGA` | ☐ |
| CT-CAR-56 | `CARTA-CARGA-56` | MADEIRA — saque 5 — IMPACTO | `saque 5; ícone de impacto 1 em CASCO` | ☐ |
| CT-CAR-57 | `CARTA-CARGA-57` | ACUCAR — saque 1 — IMPACTO | `saque 1; ícone de impacto 1 em CANHOES` | ☐ |
| CT-CAR-58 | `CARTA-CARGA-58` | ACUCAR — saque 2 — IMPACTO | `saque 2; ícone de impacto 1 em TRIPULACAO` | ☐ |
| CT-CAR-59 | `CARTA-CARGA-59` | ACUCAR — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-60 | `CARTA-CARGA-60` | ACUCAR — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-61 | `CARTA-CARGA-61` | ACUCAR — saque 3 — IMPACTO | `saque 3; ícone de impacto 1 em CASCO` | ☐ |
| CT-CAR-62 | `CARTA-CARGA-62` | ACUCAR — saque 3 — FUGA | `saque 3; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |
| CT-CAR-63 | `CARTA-CARGA-63` | ACUCAR — saque 4 — IMPACTO | `saque 4; ícone de impacto 1 em MASTROS` | ☐ |
| CT-CAR-64 | `CARTA-CARGA-64` | ACUCAR — saque 5 — FUGA | `saque 5; ícone de fuga 1 (soma +1 à fuga do mercador)` | ☐ |

### Casos de teste


#### CT-CAR-01 — `CARTA-CARGA-01` · COMIDA — saque 1 — FUGA

- **Carta / atributos:** mercadoria `COMIDA`; `saque-ouro=1`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-01`: mercadoria `COMIDA`, valor de saque 1 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-01` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-01` e conferir mercadoria `COMIDA`, saque 1 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `COMIDA`; no ataque mercante a carta soma **1** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-02 — `CARTA-CARGA-02` · COMIDA — saque 2 — FUGA

- **Carta / atributos:** mercadoria `COMIDA`; `saque-ouro=2`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-02`: mercadoria `COMIDA`, valor de saque 2 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-02` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-02` e conferir mercadoria `COMIDA`, saque 2 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `COMIDA`; no ataque mercante a carta soma **2** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-03 — `CARTA-CARGA-03` · COMIDA — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `COMIDA`; `saque-ouro=3`; ícone de impacto 1 em MASTROS
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-03`: mercadoria `COMIDA`, valor de saque 3 e ícone de impacto 1 em MASTROS.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-03` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-03` e conferir mercadoria `COMIDA`, saque 3 e ícone de impacto 1 em MASTROS. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `COMIDA`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em MASTROS** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-04 — `CARTA-CARGA-04` · COMIDA — saque 3 — FUGA

- **Carta / atributos:** mercadoria `COMIDA`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-04`: mercadoria `COMIDA`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-04` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-04` e conferir mercadoria `COMIDA`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `COMIDA`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-05 — `CARTA-CARGA-05` · COMIDA — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `COMIDA`; `saque-ouro=3`; ícone de impacto 1 em MASTROS
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-05`: mercadoria `COMIDA`, valor de saque 3 e ícone de impacto 1 em MASTROS.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-05` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-05` e conferir mercadoria `COMIDA`, saque 3 e ícone de impacto 1 em MASTROS. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `COMIDA`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em MASTROS** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-06 — `CARTA-CARGA-06` · COMIDA — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `COMIDA`; `saque-ouro=3`; ícone de impacto 1 em TRIPULACAO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-06`: mercadoria `COMIDA`, valor de saque 3 e ícone de impacto 1 em TRIPULACAO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-06` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-06` e conferir mercadoria `COMIDA`, saque 3 e ícone de impacto 1 em TRIPULACAO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `COMIDA`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em TRIPULACAO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-07 — `CARTA-CARGA-07` · COMIDA — saque 4 — FUGA

- **Carta / atributos:** mercadoria `COMIDA`; `saque-ouro=4`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-07`: mercadoria `COMIDA`, valor de saque 4 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-07` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-07` e conferir mercadoria `COMIDA`, saque 4 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `COMIDA`; no ataque mercante a carta soma **4** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-08 — `CARTA-CARGA-08` · COMIDA — saque 5 — FUGA

- **Carta / atributos:** mercadoria `COMIDA`; `saque-ouro=5`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-08`: mercadoria `COMIDA`, valor de saque 5 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-08` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-08` e conferir mercadoria `COMIDA`, saque 5 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `COMIDA`; no ataque mercante a carta soma **5** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-09 — `CARTA-CARGA-09` · ESPECIARIAS — saque 1 — IMPACTO

- **Carta / atributos:** mercadoria `ESPECIARIAS`; `saque-ouro=1`; ícone de impacto 1 em TRIPULACAO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-09`: mercadoria `ESPECIARIAS`, valor de saque 1 e ícone de impacto 1 em TRIPULACAO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-09` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-09` e conferir mercadoria `ESPECIARIAS`, saque 1 e ícone de impacto 1 em TRIPULACAO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ESPECIARIAS`; no ataque mercante a carta soma **1** ao ouro de saque e o ícone de impacto aplica **1 dano em TRIPULACAO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-10 — `CARTA-CARGA-10` · ESPECIARIAS — saque 2 — IMPACTO

- **Carta / atributos:** mercadoria `ESPECIARIAS`; `saque-ouro=2`; ícone de impacto 1 em MASTROS
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-10`: mercadoria `ESPECIARIAS`, valor de saque 2 e ícone de impacto 1 em MASTROS.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-10` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-10` e conferir mercadoria `ESPECIARIAS`, saque 2 e ícone de impacto 1 em MASTROS. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ESPECIARIAS`; no ataque mercante a carta soma **2** ao ouro de saque e o ícone de impacto aplica **1 dano em MASTROS** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-11 — `CARTA-CARGA-11` · ESPECIARIAS — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `ESPECIARIAS`; `saque-ouro=3`; ícone de impacto 1 em TRIPULACAO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-11`: mercadoria `ESPECIARIAS`, valor de saque 3 e ícone de impacto 1 em TRIPULACAO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-11` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-11` e conferir mercadoria `ESPECIARIAS`, saque 3 e ícone de impacto 1 em TRIPULACAO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ESPECIARIAS`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em TRIPULACAO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-12 — `CARTA-CARGA-12` · ESPECIARIAS — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `ESPECIARIAS`; `saque-ouro=3`; ícone de impacto 1 em TRIPULACAO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-12`: mercadoria `ESPECIARIAS`, valor de saque 3 e ícone de impacto 1 em TRIPULACAO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-12` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-12` e conferir mercadoria `ESPECIARIAS`, saque 3 e ícone de impacto 1 em TRIPULACAO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ESPECIARIAS`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em TRIPULACAO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-13 — `CARTA-CARGA-13` · ESPECIARIAS — saque 3 — FUGA

- **Carta / atributos:** mercadoria `ESPECIARIAS`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-13`: mercadoria `ESPECIARIAS`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-13` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-13` e conferir mercadoria `ESPECIARIAS`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ESPECIARIAS`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-14 — `CARTA-CARGA-14` · ESPECIARIAS — saque 3 — FUGA

- **Carta / atributos:** mercadoria `ESPECIARIAS`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-14`: mercadoria `ESPECIARIAS`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-14` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-14` e conferir mercadoria `ESPECIARIAS`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ESPECIARIAS`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-15 — `CARTA-CARGA-15` · ESPECIARIAS — saque 4 — IMPACTO

- **Carta / atributos:** mercadoria `ESPECIARIAS`; `saque-ouro=4`; ícone de impacto 1 em CASCO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-15`: mercadoria `ESPECIARIAS`, valor de saque 4 e ícone de impacto 1 em CASCO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-15` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-15` e conferir mercadoria `ESPECIARIAS`, saque 4 e ícone de impacto 1 em CASCO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ESPECIARIAS`; no ataque mercante a carta soma **4** ao ouro de saque e o ícone de impacto aplica **1 dano em CASCO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-16 — `CARTA-CARGA-16` · ESPECIARIAS — saque 5 — FUGA

- **Carta / atributos:** mercadoria `ESPECIARIAS`; `saque-ouro=5`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-16`: mercadoria `ESPECIARIAS`, valor de saque 5 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-16` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-16` e conferir mercadoria `ESPECIARIAS`, saque 5 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ESPECIARIAS`; no ataque mercante a carta soma **5** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-17 — `CARTA-CARGA-17` · TECIDOS — saque 1 — IMPACTO

- **Carta / atributos:** mercadoria `TECIDOS`; `saque-ouro=1`; ícone de impacto 1 em MASTROS
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-17`: mercadoria `TECIDOS`, valor de saque 1 e ícone de impacto 1 em MASTROS.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-17` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-17` e conferir mercadoria `TECIDOS`, saque 1 e ícone de impacto 1 em MASTROS. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TECIDOS`; no ataque mercante a carta soma **1** ao ouro de saque e o ícone de impacto aplica **1 dano em MASTROS** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-18 — `CARTA-CARGA-18` · TECIDOS — saque 2 — FUGA

- **Carta / atributos:** mercadoria `TECIDOS`; `saque-ouro=2`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-18`: mercadoria `TECIDOS`, valor de saque 2 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-18` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-18` e conferir mercadoria `TECIDOS`, saque 2 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TECIDOS`; no ataque mercante a carta soma **2** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-19 — `CARTA-CARGA-19` · TECIDOS — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `TECIDOS`; `saque-ouro=3`; ícone de impacto 1 em CASCO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-19`: mercadoria `TECIDOS`, valor de saque 3 e ícone de impacto 1 em CASCO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-19` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-19` e conferir mercadoria `TECIDOS`, saque 3 e ícone de impacto 1 em CASCO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TECIDOS`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CASCO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-20 — `CARTA-CARGA-20` · TECIDOS — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `TECIDOS`; `saque-ouro=3`; ícone de impacto 1 em CASCO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-20`: mercadoria `TECIDOS`, valor de saque 3 e ícone de impacto 1 em CASCO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-20` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-20` e conferir mercadoria `TECIDOS`, saque 3 e ícone de impacto 1 em CASCO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TECIDOS`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CASCO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-21 — `CARTA-CARGA-21` · TECIDOS — saque 3 — FUGA

- **Carta / atributos:** mercadoria `TECIDOS`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-21`: mercadoria `TECIDOS`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-21` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-21` e conferir mercadoria `TECIDOS`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TECIDOS`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-22 — `CARTA-CARGA-22` · TECIDOS — saque 3 — FUGA

- **Carta / atributos:** mercadoria `TECIDOS`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-22`: mercadoria `TECIDOS`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-22` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-22` e conferir mercadoria `TECIDOS`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TECIDOS`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-23 — `CARTA-CARGA-23` · TECIDOS — saque 4 — FUGA

- **Carta / atributos:** mercadoria `TECIDOS`; `saque-ouro=4`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-23`: mercadoria `TECIDOS`, valor de saque 4 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-23` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-23` e conferir mercadoria `TECIDOS`, saque 4 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TECIDOS`; no ataque mercante a carta soma **4** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-24 — `CARTA-CARGA-24` · TECIDOS — saque 5 — IMPACTO

- **Carta / atributos:** mercadoria `TECIDOS`; `saque-ouro=5`; ícone de impacto 1 em CANHOES
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-24`: mercadoria `TECIDOS`, valor de saque 5 e ícone de impacto 1 em CANHOES.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-24` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-24` e conferir mercadoria `TECIDOS`, saque 5 e ícone de impacto 1 em CANHOES. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TECIDOS`; no ataque mercante a carta soma **5** ao ouro de saque e o ícone de impacto aplica **1 dano em CANHOES** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-25 — `CARTA-CARGA-25` · RUM — saque 1 — IMPACTO

- **Carta / atributos:** mercadoria `RUM`; `saque-ouro=1`; ícone de impacto 1 em CASCO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-25`: mercadoria `RUM`, valor de saque 1 e ícone de impacto 1 em CASCO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-25` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-25` e conferir mercadoria `RUM`, saque 1 e ícone de impacto 1 em CASCO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `RUM`; no ataque mercante a carta soma **1** ao ouro de saque e o ícone de impacto aplica **1 dano em CASCO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-26 — `CARTA-CARGA-26` · RUM — saque 2 — IMPACTO

- **Carta / atributos:** mercadoria `RUM`; `saque-ouro=2`; ícone de impacto 1 em CARGA
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-26`: mercadoria `RUM`, valor de saque 2 e ícone de impacto 1 em CARGA.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-26` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-26` e conferir mercadoria `RUM`, saque 2 e ícone de impacto 1 em CARGA. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `RUM`; no ataque mercante a carta soma **2** ao ouro de saque e o ícone de impacto aplica **1 dano em CARGA** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-27 — `CARTA-CARGA-27` · RUM — saque 3 — FUGA

- **Carta / atributos:** mercadoria `RUM`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-27`: mercadoria `RUM`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-27` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-27` e conferir mercadoria `RUM`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `RUM`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-28 — `CARTA-CARGA-28` · RUM — saque 3 — FUGA

- **Carta / atributos:** mercadoria `RUM`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-28`: mercadoria `RUM`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-28` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-28` e conferir mercadoria `RUM`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `RUM`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-29 — `CARTA-CARGA-29` · RUM — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `RUM`; `saque-ouro=3`; ícone de impacto 1 em CANHOES
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-29`: mercadoria `RUM`, valor de saque 3 e ícone de impacto 1 em CANHOES.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-29` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-29` e conferir mercadoria `RUM`, saque 3 e ícone de impacto 1 em CANHOES. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `RUM`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CANHOES** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-30 — `CARTA-CARGA-30` · RUM — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `RUM`; `saque-ouro=3`; ícone de impacto 1 em CARGA
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-30`: mercadoria `RUM`, valor de saque 3 e ícone de impacto 1 em CARGA.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-30` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-30` e conferir mercadoria `RUM`, saque 3 e ícone de impacto 1 em CARGA. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `RUM`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CARGA** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-31 — `CARTA-CARGA-31` · RUM — saque 4 — IMPACTO

- **Carta / atributos:** mercadoria `RUM`; `saque-ouro=4`; ícone de impacto 1 em CANHOES
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-31`: mercadoria `RUM`, valor de saque 4 e ícone de impacto 1 em CANHOES.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-31` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-31` e conferir mercadoria `RUM`, saque 4 e ícone de impacto 1 em CANHOES. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `RUM`; no ataque mercante a carta soma **4** ao ouro de saque e o ícone de impacto aplica **1 dano em CANHOES** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-32 — `CARTA-CARGA-32` · RUM — saque 5 — FUGA

- **Carta / atributos:** mercadoria `RUM`; `saque-ouro=5`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-32`: mercadoria `RUM`, valor de saque 5 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-32` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-32` e conferir mercadoria `RUM`, saque 5 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `RUM`; no ataque mercante a carta soma **5** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-33 — `CARTA-CARGA-33` · TABACO — saque 1 — FUGA

- **Carta / atributos:** mercadoria `TABACO`; `saque-ouro=1`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-33`: mercadoria `TABACO`, valor de saque 1 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-33` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-33` e conferir mercadoria `TABACO`, saque 1 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TABACO`; no ataque mercante a carta soma **1** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-34 — `CARTA-CARGA-34` · TABACO — saque 2 — IMPACTO

- **Carta / atributos:** mercadoria `TABACO`; `saque-ouro=2`; ícone de impacto 1 em CANHOES
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-34`: mercadoria `TABACO`, valor de saque 2 e ícone de impacto 1 em CANHOES.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-34` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-34` e conferir mercadoria `TABACO`, saque 2 e ícone de impacto 1 em CANHOES. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TABACO`; no ataque mercante a carta soma **2** ao ouro de saque e o ícone de impacto aplica **1 dano em CANHOES** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-35 — `CARTA-CARGA-35` · TABACO — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `TABACO`; `saque-ouro=3`; ícone de impacto 1 em CARGA
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-35`: mercadoria `TABACO`, valor de saque 3 e ícone de impacto 1 em CARGA.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-35` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-35` e conferir mercadoria `TABACO`, saque 3 e ícone de impacto 1 em CARGA. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TABACO`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CARGA** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-36 — `CARTA-CARGA-36` · TABACO — saque 3 — FUGA

- **Carta / atributos:** mercadoria `TABACO`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-36`: mercadoria `TABACO`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-36` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-36` e conferir mercadoria `TABACO`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TABACO`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-37 — `CARTA-CARGA-37` · TABACO — saque 3 — FUGA

- **Carta / atributos:** mercadoria `TABACO`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-37`: mercadoria `TABACO`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-37` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-37` e conferir mercadoria `TABACO`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TABACO`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-38 — `CARTA-CARGA-38` · TABACO — saque 3 — FUGA

- **Carta / atributos:** mercadoria `TABACO`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-38`: mercadoria `TABACO`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-38` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-38` e conferir mercadoria `TABACO`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TABACO`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-39 — `CARTA-CARGA-39` · TABACO — saque 4 — FUGA

- **Carta / atributos:** mercadoria `TABACO`; `saque-ouro=4`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-39`: mercadoria `TABACO`, valor de saque 4 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-39` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-39` e conferir mercadoria `TABACO`, saque 4 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TABACO`; no ataque mercante a carta soma **4** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-40 — `CARTA-CARGA-40` · TABACO — saque 5 — IMPACTO

- **Carta / atributos:** mercadoria `TABACO`; `saque-ouro=5`; ícone de impacto 1 em MASTROS
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-40`: mercadoria `TABACO`, valor de saque 5 e ícone de impacto 1 em MASTROS.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-40` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-40` e conferir mercadoria `TABACO`, saque 5 e ícone de impacto 1 em MASTROS. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `TABACO`; no ataque mercante a carta soma **5** ao ouro de saque e o ícone de impacto aplica **1 dano em MASTROS** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-41 — `CARTA-CARGA-41` · CACAU — saque 1 — FUGA

- **Carta / atributos:** mercadoria `CACAU`; `saque-ouro=1`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-41`: mercadoria `CACAU`, valor de saque 1 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-41` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-41` e conferir mercadoria `CACAU`, saque 1 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `CACAU`; no ataque mercante a carta soma **1** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-42 — `CARTA-CARGA-42` · CACAU — saque 2 — FUGA

- **Carta / atributos:** mercadoria `CACAU`; `saque-ouro=2`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-42`: mercadoria `CACAU`, valor de saque 2 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-42` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-42` e conferir mercadoria `CACAU`, saque 2 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `CACAU`; no ataque mercante a carta soma **2** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-43 — `CARTA-CARGA-43` · CACAU — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `CACAU`; `saque-ouro=3`; ícone de impacto 1 em MASTROS
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-43`: mercadoria `CACAU`, valor de saque 3 e ícone de impacto 1 em MASTROS.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-43` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-43` e conferir mercadoria `CACAU`, saque 3 e ícone de impacto 1 em MASTROS. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `CACAU`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em MASTROS** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-44 — `CARTA-CARGA-44` · CACAU — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `CACAU`; `saque-ouro=3`; ícone de impacto 1 em CASCO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-44`: mercadoria `CACAU`, valor de saque 3 e ícone de impacto 1 em CASCO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-44` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-44` e conferir mercadoria `CACAU`, saque 3 e ícone de impacto 1 em CASCO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `CACAU`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CASCO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-45 — `CARTA-CARGA-45` · CACAU — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `CACAU`; `saque-ouro=3`; ícone de impacto 1 em TRIPULACAO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-45`: mercadoria `CACAU`, valor de saque 3 e ícone de impacto 1 em TRIPULACAO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-45` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-45` e conferir mercadoria `CACAU`, saque 3 e ícone de impacto 1 em TRIPULACAO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `CACAU`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em TRIPULACAO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-46 — `CARTA-CARGA-46` · CACAU — saque 3 — FUGA

- **Carta / atributos:** mercadoria `CACAU`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-46`: mercadoria `CACAU`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-46` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-46` e conferir mercadoria `CACAU`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `CACAU`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-47 — `CARTA-CARGA-47` · CACAU — saque 4 — FUGA

- **Carta / atributos:** mercadoria `CACAU`; `saque-ouro=4`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-47`: mercadoria `CACAU`, valor de saque 4 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-47` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-47` e conferir mercadoria `CACAU`, saque 4 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `CACAU`; no ataque mercante a carta soma **4** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-48 — `CARTA-CARGA-48` · CACAU — saque 5 — IMPACTO

- **Carta / atributos:** mercadoria `CACAU`; `saque-ouro=5`; ícone de impacto 1 em CARGA
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-48`: mercadoria `CACAU`, valor de saque 5 e ícone de impacto 1 em CARGA.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-48` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-48` e conferir mercadoria `CACAU`, saque 5 e ícone de impacto 1 em CARGA. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `CACAU`; no ataque mercante a carta soma **5** ao ouro de saque e o ícone de impacto aplica **1 dano em CARGA** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-49 — `CARTA-CARGA-49` · MADEIRA — saque 1 — FUGA

- **Carta / atributos:** mercadoria `MADEIRA`; `saque-ouro=1`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-49`: mercadoria `MADEIRA`, valor de saque 1 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-49` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-49` e conferir mercadoria `MADEIRA`, saque 1 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `MADEIRA`; no ataque mercante a carta soma **1** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-50 — `CARTA-CARGA-50` · MADEIRA — saque 2 — FUGA

- **Carta / atributos:** mercadoria `MADEIRA`; `saque-ouro=2`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-50`: mercadoria `MADEIRA`, valor de saque 2 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-50` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-50` e conferir mercadoria `MADEIRA`, saque 2 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `MADEIRA`; no ataque mercante a carta soma **2** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-51 — `CARTA-CARGA-51` · MADEIRA — saque 3 — FUGA

- **Carta / atributos:** mercadoria `MADEIRA`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-51`: mercadoria `MADEIRA`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-51` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-51` e conferir mercadoria `MADEIRA`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `MADEIRA`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-52 — `CARTA-CARGA-52` · MADEIRA — saque 3 — FUGA

- **Carta / atributos:** mercadoria `MADEIRA`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-52`: mercadoria `MADEIRA`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-52` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-52` e conferir mercadoria `MADEIRA`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `MADEIRA`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-53 — `CARTA-CARGA-53` · MADEIRA — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `MADEIRA`; `saque-ouro=3`; ícone de impacto 1 em CANHOES
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-53`: mercadoria `MADEIRA`, valor de saque 3 e ícone de impacto 1 em CANHOES.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-53` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-53` e conferir mercadoria `MADEIRA`, saque 3 e ícone de impacto 1 em CANHOES. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `MADEIRA`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CANHOES** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-54 — `CARTA-CARGA-54` · MADEIRA — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `MADEIRA`; `saque-ouro=3`; ícone de impacto 1 em CARGA
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-54`: mercadoria `MADEIRA`, valor de saque 3 e ícone de impacto 1 em CARGA.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-54` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-54` e conferir mercadoria `MADEIRA`, saque 3 e ícone de impacto 1 em CARGA. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `MADEIRA`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CARGA** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-55 — `CARTA-CARGA-55` · MADEIRA — saque 4 — IMPACTO

- **Carta / atributos:** mercadoria `MADEIRA`; `saque-ouro=4`; ícone de impacto 1 em CARGA
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-55`: mercadoria `MADEIRA`, valor de saque 4 e ícone de impacto 1 em CARGA.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-55` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-55` e conferir mercadoria `MADEIRA`, saque 4 e ícone de impacto 1 em CARGA. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `MADEIRA`; no ataque mercante a carta soma **4** ao ouro de saque e o ícone de impacto aplica **1 dano em CARGA** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-56 — `CARTA-CARGA-56` · MADEIRA — saque 5 — IMPACTO

- **Carta / atributos:** mercadoria `MADEIRA`; `saque-ouro=5`; ícone de impacto 1 em CASCO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-56`: mercadoria `MADEIRA`, valor de saque 5 e ícone de impacto 1 em CASCO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-56` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-56` e conferir mercadoria `MADEIRA`, saque 5 e ícone de impacto 1 em CASCO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `MADEIRA`; no ataque mercante a carta soma **5** ao ouro de saque e o ícone de impacto aplica **1 dano em CASCO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-57 — `CARTA-CARGA-57` · ACUCAR — saque 1 — IMPACTO

- **Carta / atributos:** mercadoria `ACUCAR`; `saque-ouro=1`; ícone de impacto 1 em CANHOES
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-57`: mercadoria `ACUCAR`, valor de saque 1 e ícone de impacto 1 em CANHOES.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-57` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-57` e conferir mercadoria `ACUCAR`, saque 1 e ícone de impacto 1 em CANHOES. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ACUCAR`; no ataque mercante a carta soma **1** ao ouro de saque e o ícone de impacto aplica **1 dano em CANHOES** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-58 — `CARTA-CARGA-58` · ACUCAR — saque 2 — IMPACTO

- **Carta / atributos:** mercadoria `ACUCAR`; `saque-ouro=2`; ícone de impacto 1 em TRIPULACAO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-58`: mercadoria `ACUCAR`, valor de saque 2 e ícone de impacto 1 em TRIPULACAO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-58` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-58` e conferir mercadoria `ACUCAR`, saque 2 e ícone de impacto 1 em TRIPULACAO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ACUCAR`; no ataque mercante a carta soma **2** ao ouro de saque e o ícone de impacto aplica **1 dano em TRIPULACAO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-59 — `CARTA-CARGA-59` · ACUCAR — saque 3 — FUGA

- **Carta / atributos:** mercadoria `ACUCAR`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-59`: mercadoria `ACUCAR`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-59` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-59` e conferir mercadoria `ACUCAR`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ACUCAR`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-60 — `CARTA-CARGA-60` · ACUCAR — saque 3 — FUGA

- **Carta / atributos:** mercadoria `ACUCAR`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-60`: mercadoria `ACUCAR`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-60` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-60` e conferir mercadoria `ACUCAR`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ACUCAR`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-61 — `CARTA-CARGA-61` · ACUCAR — saque 3 — IMPACTO

- **Carta / atributos:** mercadoria `ACUCAR`; `saque-ouro=3`; ícone de impacto 1 em CASCO
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-61`: mercadoria `ACUCAR`, valor de saque 3 e ícone de impacto 1 em CASCO.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-61` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-61` e conferir mercadoria `ACUCAR`, saque 3 e ícone de impacto 1 em CASCO. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ACUCAR`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de impacto aplica **1 dano em CASCO** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-62 — `CARTA-CARGA-62` · ACUCAR — saque 3 — FUGA

- **Carta / atributos:** mercadoria `ACUCAR`; `saque-ouro=3`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-62`: mercadoria `ACUCAR`, valor de saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-62` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-62` e conferir mercadoria `ACUCAR`, saque 3 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ACUCAR`; no ataque mercante a carta soma **3** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-63 — `CARTA-CARGA-63` · ACUCAR — saque 4 — IMPACTO

- **Carta / atributos:** mercadoria `ACUCAR`; `saque-ouro=4`; ícone de impacto 1 em MASTROS
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-63`: mercadoria `ACUCAR`, valor de saque 4 e ícone de impacto 1 em MASTROS.
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-63` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-63` e conferir mercadoria `ACUCAR`, saque 4 e ícone de impacto 1 em MASTROS. 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ACUCAR`; no ataque mercante a carta soma **4** ao ouro de saque e o ícone de impacto aplica **1 dano em MASTROS** (com redirecionamento ao CASCO se o local já estiver destruído).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-CAR-64 — `CARTA-CARGA-64` · ACUCAR — saque 5 — FUGA

- **Carta / atributos:** mercadoria `ACUCAR`; `saque-ouro=5`; ícone de fuga 1 (soma +1 à fuga do mercador)
- **Objetivo:** Validar a carta de carga `CARTA-CARGA-64`: mercadoria `ACUCAR`, valor de saque 5 e ícone de fuga 1 (soma +1 à fuga do mercador).
- **Preparação:** PT-01; abrir o catálogo **Carga** para conferir mercadoria, saque e ícone; realizar PT-05 adicionar `CARTA-CARGA-64` ao porão (capacidade disponível no navio); para o efeito de ataque, preparar um **ataque mercante** (PT-09) — a carta entra por sorteio do baralho de carga.
- **Passos:** 1) No catálogo **Carga**, localizar `CARTA-CARGA-64` e conferir mercadoria `ACUCAR`, saque 5 e ícone de fuga 1 (soma +1 à fuga do mercador). 2) PT-05 adicionar a carta ao porão e conferir o nome/token da mercadoria. 3) Em porto, vender a carga e confirmar que o preço **não** depende de saque/fuga/impacto (base 3 ouros, 6 em demanda; regras específicas da zona como Nassau 2 ou Havana 7 para não piratas em demanda). 4) Em ataque mercante em que a carta for sorteada, conferir a soma no saque total e o ícone.
- **Resultado esperado:** Catálogo e porão exibem mercadoria `ACUCAR`; no ataque mercante a carta soma **5** ao ouro de saque e o ícone de fuga soma **+1** (o mercador escapa se a soma final de fuga ≥ manobrabilidade do atacante).
- **Observações:** Os números/ícones de saque, fuga e impacto são usados apenas em **Ataques Mercantes**; não alteram o preço de compra/venda da mercadoria.
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________

## 5.6 Família MODIFICACAO — 16 cartas (8 tipos × 2 cópias)

No início da partida, as 16 fichas de modificação são distribuídas **viradas para baixo** nos portos (2 cópias de cada tipo, em portos sorteados); a ficha é **revelada ao atracar**. A compra é feita no estaleiro do porto atual (**Estaleiro → Comprar modificação**), custo padrão **3 ouros** (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana). Limites: **1 por tipo por jogador**, **5 por embarcação**; ao afundar/vender o navio as modificações são redistribuídas; em St. John podem ser transferidas.

**Estado atual do domínio:** 6 tipos têm comportamento registrado em `RegistroModificacoes` (`DORMITORIOS_EXTRAS`, `VELAS_E_AMARRACOES_AVANCADAS`, `CASCO_REFORCADO`, `PORAO_ESTENDIDO`, `PUAS`, `ABERTURA_PARA_CANHAO_EXTRA`). `CANHOES_GIRATORIOS` e `ARMAS_DE_LONGO_ALCANCE` podem ser compradas, mas **não há estratégia de combate registrada** — os casos desses tipos servem para registrar a pendência.

> O modo teste **não** adiciona modificações: é necessário comprar no estaleiro.

**Evidências automatizadas: `EstaleiroTest`, `RegistroModificacoesTest`, `CombateNavalTest` (casco reforçado, puas).**

### Índice de casos

| CT | Carta | Nome | Efeito / tipo | Status |
|---|---|---|---|---|
| CT-MOD-01 | `CARTA-MODIFICACAO-01` | Dormitórios extras | `DORMITORIOS_EXTRAS` | ☐ |
| CT-MOD-02 | `CARTA-MODIFICACAO-02` | Dormitórios extras | `DORMITORIOS_EXTRAS` | ☐ |
| CT-MOD-03 | `CARTA-MODIFICACAO-03` | Velas e amarrações avançadas | `VELAS_E_AMARRACOES_AVANCADAS` | ☐ |
| CT-MOD-04 | `CARTA-MODIFICACAO-04` | Velas e amarrações avançadas | `VELAS_E_AMARRACOES_AVANCADAS` | ☐ |
| CT-MOD-05 | `CARTA-MODIFICACAO-05` | Casco reforçado | `CASCO_REFORCADO` | ☐ |
| CT-MOD-06 | `CARTA-MODIFICACAO-06` | Casco reforçado | `CASCO_REFORCADO` | ☐ |
| CT-MOD-07 | `CARTA-MODIFICACAO-07` | Porão estendido | `PORAO_ESTENDIDO` | ☐ |
| CT-MOD-08 | `CARTA-MODIFICACAO-08` | Porão estendido | `PORAO_ESTENDIDO` | ☐ |
| CT-MOD-09 | `CARTA-MODIFICACAO-09` | Puas | `PUAS` | ☐ |
| CT-MOD-10 | `CARTA-MODIFICACAO-10` | Puas | `PUAS` | ☐ |
| CT-MOD-11 | `CARTA-MODIFICACAO-11` | Abertura para canhão extra | `ABERTURA_PARA_CANHAO_EXTRA` | ☐ |
| CT-MOD-12 | `CARTA-MODIFICACAO-12` | Abertura para canhão extra | `ABERTURA_PARA_CANHAO_EXTRA` | ☐ |
| CT-MOD-13 | `CARTA-MODIFICACAO-13` | Canhões giratórios | `CANHOES_GIRATORIOS` | ☐ |
| CT-MOD-14 | `CARTA-MODIFICACAO-14` | Canhões giratórios | `CANHOES_GIRATORIOS` | ☐ |
| CT-MOD-15 | `CARTA-MODIFICACAO-15` | Armas de longo alcance | `ARMAS_DE_LONGO_ALCANCE` | ☐ |
| CT-MOD-16 | `CARTA-MODIFICACAO-16` | Armas de longo alcance | `ARMAS_DE_LONGO_ALCANCE` | ☐ |

### Casos de teste


#### CT-MOD-01 — `CARTA-MODIFICACAO-01` · Dormitórios extras

- **Modificação:** `DORMITORIOS_EXTRAS` — cópia `1/2`
- **Objetivo:** Validar +1 de capacidade de tripulação (máx. 5) e que a tripulação extra precisa ser recrutada.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Dormitórios extras** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Antes da compra, anotar a capacidade de tripulação do navio. 2) Comprar a modificação no estaleiro do porto que a revela. 3) Conferir `tripulacao` +1 (respeitando o teto 5) e que a tripulação atual não mudou. 4) Recrutar (PT-07 → Recrutar) até a nova capacidade. 5) Tentar comprar outra modificação do mesmo tipo (deve ser rejeitada).
- **Resultado esperado:** A capacidade de tripulação sobe 1 (teto 5), sem recrutar automaticamente; o recrutamento consegue preencher até a nova capacidade; segunda modificação do mesmo tipo é rejeitada (`MODIFICACAO_DUPLICADA`). Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`. Aplicação: `TipoModificacao.aplicar` (capacidade).
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-02 — `CARTA-MODIFICACAO-02` · Dormitórios extras

- **Modificação:** `DORMITORIOS_EXTRAS` — cópia `2/2`
- **Caso base (mesmo tipo):** `CARTA-MODIFICACAO-01` (CT-MOD-01)
- **Objetivo:** Validar +1 de capacidade de tripulação (máx. 5) e que a tripulação extra precisa ser recrutada.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Dormitórios extras** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Antes da compra, anotar a capacidade de tripulação do navio. 2) Comprar a modificação no estaleiro do porto que a revela. 3) Conferir `tripulacao` +1 (respeitando o teto 5) e que a tripulação atual não mudou. 4) Recrutar (PT-07 → Recrutar) até a nova capacidade. 5) Tentar comprar outra modificação do mesmo tipo (deve ser rejeitada).
- **Resultado esperado:** A capacidade de tripulação sobe 1 (teto 5), sem recrutar automaticamente; o recrutamento consegue preencher até a nova capacidade; segunda modificação do mesmo tipo é rejeitada (`MODIFICACAO_DUPLICADA`). Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`. Aplicação: `TipoModificacao.aplicar` (capacidade).
- **Verificação da cópia:** Esta carta é a outra cópia de `DORMITORIOS_EXTRAS`; valide a compra desta ficha no porto correspondente e que o jogador não pode possuir as duas cópias do mesmo tipo (`MODIFICACAO_DUPLICADA`).
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-03 — `CARTA-MODIFICACAO-03` · Velas e amarrações avançadas

- **Modificação:** `VELAS_E_AMARRACOES_AVANCADAS` — cópia `1/2`
- **Objetivo:** Validar +1 de manobrabilidade.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Velas e amarrações avançadas** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Antes da compra, anotar a manobrabilidade do navio. 2) Comprar a modificação no estaleiro. 3) Conferir `manobrabilidade` +1 (teto 5). 4) Confirmar o efeito em combate/ataque (bônus de manobra). 5) Tentar comprar o mesmo tipo novamente (rejeitado).
- **Resultado esperado:** A manobrabilidade sobe 1 (teto 5) e o valor é usado nas disputas de Navegação/fuga; duplicidade do tipo é rejeitada. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`.
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-04 — `CARTA-MODIFICACAO-04` · Velas e amarrações avançadas

- **Modificação:** `VELAS_E_AMARRACOES_AVANCADAS` — cópia `2/2`
- **Caso base (mesmo tipo):** `CARTA-MODIFICACAO-03` (CT-MOD-03)
- **Objetivo:** Validar +1 de manobrabilidade.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Velas e amarrações avançadas** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Antes da compra, anotar a manobrabilidade do navio. 2) Comprar a modificação no estaleiro. 3) Conferir `manobrabilidade` +1 (teto 5). 4) Confirmar o efeito em combate/ataque (bônus de manobra). 5) Tentar comprar o mesmo tipo novamente (rejeitado).
- **Resultado esperado:** A manobrabilidade sobe 1 (teto 5) e o valor é usado nas disputas de Navegação/fuga; duplicidade do tipo é rejeitada. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`.
- **Verificação da cópia:** Esta carta é a outra cópia de `VELAS_E_AMARRACOES_AVANCADAS`; valide a compra desta ficha no porto correspondente e que o jogador não pode possuir as duas cópias do mesmo tipo (`MODIFICACAO_DUPLICADA`).
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-05 — `CARTA-MODIFICACAO-05` · Casco reforçado

- **Modificação:** `CASCO_REFORCADO` — cópia `1/2`
- **Objetivo:** Validar a absorção de 1 impacto após a localização e a reativação por 3 ouros no porto.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Casco reforçado** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Comprar a modificação no estaleiro. 2) Em combate naval (ou ataque mercante, se aplicável), ao receber dano com localização determinada, escolher `USAR_CASCO_REFORCADO` na decisão `COMBATE_CASCO` → confirmar que 1 impacto é absorvido e a ficha fica virada (usada). 3) Repetir o recebimento de impacto sem reativar → não absorve. 4) Atracar e usar **Estaleiro → Reativar casco** por 3 ouros → confirmar que a ficha volta a absorver. 5) Tentar reativar com a ficha já ativa → rejeitado.
- **Resultado esperado:** A ficha absorve 1 impacto por vez após a localização ser determinada; fica usada até reativar no porto por 3 ouros (`SERVICO_REATIVAR_CASCO`); reativar já ativa → `MODIFICACAO_INDISPONIVEL`; o custo/parâmetro vem do catálogo (`absorve-impacto=1`, `custo-reativacao=3`). Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,momento-reativacao,direitos`. Ver CombateNavalTest.cascoReforcadoAbsorveImpactoAposLocalizacaoEUmaVezAteReativar.
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, momento-reativacao, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-06 — `CARTA-MODIFICACAO-06` · Casco reforçado

- **Modificação:** `CASCO_REFORCADO` — cópia `2/2`
- **Caso base (mesmo tipo):** `CARTA-MODIFICACAO-05` (CT-MOD-05)
- **Objetivo:** Validar a absorção de 1 impacto após a localização e a reativação por 3 ouros no porto.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Casco reforçado** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Comprar a modificação no estaleiro. 2) Em combate naval (ou ataque mercante, se aplicável), ao receber dano com localização determinada, escolher `USAR_CASCO_REFORCADO` na decisão `COMBATE_CASCO` → confirmar que 1 impacto é absorvido e a ficha fica virada (usada). 3) Repetir o recebimento de impacto sem reativar → não absorve. 4) Atracar e usar **Estaleiro → Reativar casco** por 3 ouros → confirmar que a ficha volta a absorver. 5) Tentar reativar com a ficha já ativa → rejeitado.
- **Resultado esperado:** A ficha absorve 1 impacto por vez após a localização ser determinada; fica usada até reativar no porto por 3 ouros (`SERVICO_REATIVAR_CASCO`); reativar já ativa → `MODIFICACAO_INDISPONIVEL`; o custo/parâmetro vem do catálogo (`absorve-impacto=1`, `custo-reativacao=3`). Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,momento-reativacao,direitos`. Ver CombateNavalTest.cascoReforcadoAbsorveImpactoAposLocalizacaoEUmaVezAteReativar.
- **Verificação da cópia:** Esta carta é a outra cópia de `CASCO_REFORCADO`; valide a compra desta ficha no porto correspondente e que o jogador não pode possuir as duas cópias do mesmo tipo (`MODIFICACAO_DUPLICADA`).
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, momento-reativacao, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-07 — `CARTA-MODIFICACAO-07` · Porão estendido

- **Modificação:** `PORAO_ESTENDIDO` — cópia `1/2`
- **Objetivo:** Validar +1 de capacidade de carga e +1 no local de carga.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Porão estendido** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Anotar `carga` (capacidade) e o local CARGA do navio. 2) Comprar no estaleiro. 3) Conferir `capacidade de carga` +1 (teto 5) e o local CARGA +1 (cubo avançado). 4) Tentar duplicar o tipo (rejeitado).
- **Resultado esperado:** Capacidade de carga +1 (teto 5) e valor do local CARGA +1; a capacidade passa a permitir mais cartas no porão. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`.
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-08 — `CARTA-MODIFICACAO-08` · Porão estendido

- **Modificação:** `PORAO_ESTENDIDO` — cópia `2/2`
- **Caso base (mesmo tipo):** `CARTA-MODIFICACAO-07` (CT-MOD-07)
- **Objetivo:** Validar +1 de capacidade de carga e +1 no local de carga.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Porão estendido** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Anotar `carga` (capacidade) e o local CARGA do navio. 2) Comprar no estaleiro. 3) Conferir `capacidade de carga` +1 (teto 5) e o local CARGA +1 (cubo avançado). 4) Tentar duplicar o tipo (rejeitado).
- **Resultado esperado:** Capacidade de carga +1 (teto 5) e valor do local CARGA +1; a capacidade passa a permitir mais cartas no porão. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`.
- **Verificação da cópia:** Esta carta é a outra cópia de `PORAO_ESTENDIDO`; valide a compra desta ficha no porto correspondente e que o jogador não pode possuir as duas cópias do mesmo tipo (`MODIFICACAO_DUPLICADA`).
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-09 — `CARTA-MODIFICACAO-09` · Puas

- **Modificação:** `PUAS` — cópia `1/2`
- **Objetivo:** Validar o impacto após declaração de fuga e a reativação depois do combate.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Puas** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Comprar a modificação no estaleiro. 2) Em combate naval, quando o jogador ou o oponente declarar **Fugir**, resolver a decisão `COMBATE_PUAS` escolhendo `USAR_PUAS` → confirmar 1 impacto aplicado. 3) Confirmar que a ficha fica usada durante o combate e é reativada ao final dele. 4) Repetir sem usar (NAO_USAR).
- **Resultado esperado:** Após declaração de fuga (própria ou do oponente), pode causar 1 impacto; a ficha é reativada depois que o combate termina; sem uso, não há impacto. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`. Ver CombateNavalTest.duplaFugaEncerraSemDisputaEPuasProduzImpacto.
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-10 — `CARTA-MODIFICACAO-10` · Puas

- **Modificação:** `PUAS` — cópia `2/2`
- **Caso base (mesmo tipo):** `CARTA-MODIFICACAO-09` (CT-MOD-09)
- **Objetivo:** Validar o impacto após declaração de fuga e a reativação depois do combate.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Puas** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Comprar a modificação no estaleiro. 2) Em combate naval, quando o jogador ou o oponente declarar **Fugir**, resolver a decisão `COMBATE_PUAS` escolhendo `USAR_PUAS` → confirmar 1 impacto aplicado. 3) Confirmar que a ficha fica usada durante o combate e é reativada ao final dele. 4) Repetir sem usar (NAO_USAR).
- **Resultado esperado:** Após declaração de fuga (própria ou do oponente), pode causar 1 impacto; a ficha é reativada depois que o combate termina; sem uso, não há impacto. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`. Ver CombateNavalTest.duplaFugaEncerraSemDisputaEPuasProduzImpacto.
- **Verificação da cópia:** Esta carta é a outra cópia de `PUAS`; valide a compra desta ficha no porto correspondente e que o jogador não pode possuir as duas cópias do mesmo tipo (`MODIFICACAO_DUPLICADA`).
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-11 — `CARTA-MODIFICACAO-11` · Abertura para canhão extra

- **Modificação:** `ABERTURA_PARA_CANHAO_EXTRA` — cópia `1/2`
- **Objetivo:** Validar +1 de capacidade de canhões e +1 no local de canhões.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Abertura para canhão extra** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Anotar `canhoes` (capacidade) e o local CANHOES. 2) Comprar no estaleiro. 3) Conferir capacidade de canhões +1 (teto 5) e valor do local CANHOES +1. 4) Tentar duplicar o tipo (rejeitado).
- **Resultado esperado:** Capacidade de canhões +1 (teto 5) e valor do local CANHOES +1; os testes de canhão usam o novo valor. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`.
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-12 — `CARTA-MODIFICACAO-12` · Abertura para canhão extra

- **Modificação:** `ABERTURA_PARA_CANHAO_EXTRA` — cópia `2/2`
- **Caso base (mesmo tipo):** `CARTA-MODIFICACAO-11` (CT-MOD-11)
- **Objetivo:** Validar +1 de capacidade de canhões e +1 no local de canhões.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Abertura para canhão extra** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Anotar `canhoes` (capacidade) e o local CANHOES. 2) Comprar no estaleiro. 3) Conferir capacidade de canhões +1 (teto 5) e valor do local CANHOES +1. 4) Tentar duplicar o tipo (rejeitado).
- **Resultado esperado:** Capacidade de canhões +1 (teto 5) e valor do local CANHOES +1; os testes de canhão usam o novo valor. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `classificacao-individual,excecoes-locais,direitos`.
- **Verificação da cópia:** Esta carta é a outra cópia de `ABERTURA_PARA_CANHAO_EXTRA`; valide a compra desta ficha no porto correspondente e que o jogador não pode possuir as duas cópias do mesmo tipo (`MODIFICACAO_DUPLICADA`).
- **Pendências do catálogo:** `classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-13 — `CARTA-MODIFICACAO-13` · Canhões giratórios

- **Modificação:** `CANHOES_GIRATORIOS` — cópia `1/2`
- **Objetivo:** Compra/posse da modificação; validar o efeito descrito no combate de abordagem.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Canhões giratórios** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Comprar a modificação no estaleiro (se o porto a revelar). 2) Confirmar que ela consta no navio do jogador. 3) Em combate de abordagem, rolar 2 dados antes do combate de tripulação e conferir se o impacto em TIPULACAO é aplicado independentemente dos sucessos. 4) Tentar duplicar o tipo (rejeitado).
- **Resultado esperado:** Compra e posse funcionam (custo 3 ouros padrão); **o comportamento de combate não está registrado em `RegistroModificacoes` no domínio atual** — o efeito de 2 dados/impacto em tripulação deve ser verificado e, se ausente, registrar como pendência. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`. Registro: `TipoModificacao` presente, sem estratégia registrada.
- **Pendências do catálogo:** `teste-gatilho, restricoes, classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-14 — `CARTA-MODIFICACAO-14` · Canhões giratórios

- **Modificação:** `CANHOES_GIRATORIOS` — cópia `2/2`
- **Caso base (mesmo tipo):** `CARTA-MODIFICACAO-13` (CT-MOD-13)
- **Objetivo:** Compra/posse da modificação; validar o efeito descrito no combate de abordagem.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Canhões giratórios** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Comprar a modificação no estaleiro (se o porto a revelar). 2) Confirmar que ela consta no navio do jogador. 3) Em combate de abordagem, rolar 2 dados antes do combate de tripulação e conferir se o impacto em TIPULACAO é aplicado independentemente dos sucessos. 4) Tentar duplicar o tipo (rejeitado).
- **Resultado esperado:** Compra e posse funcionam (custo 3 ouros padrão); **o comportamento de combate não está registrado em `RegistroModificacoes` no domínio atual** — o efeito de 2 dados/impacto em tripulação deve ser verificado e, se ausente, registrar como pendência. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`. Registro: `TipoModificacao` presente, sem estratégia registrada.
- **Verificação da cópia:** Esta carta é a outra cópia de `CANHOES_GIRATORIOS`; valide a compra desta ficha no porto correspondente e que o jogador não pode possuir as duas cópias do mesmo tipo (`MODIFICACAO_DUPLICADA`).
- **Pendências do catálogo:** `teste-gatilho, restricoes, classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-15 — `CARTA-MODIFICACAO-15` · Armas de longo alcance

- **Modificação:** `ARMAS_DE_LONGO_ALCANCE` — cópia `1/2`
- **Objetivo:** Compra/posse da modificação; validar o disparo antes da primeira rodada naval.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Armas de longo alcance** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Comprar a modificação no estaleiro. 2) Confirmar que consta no navio. 3) Em combate naval, antes da primeira rodada, rolar 1 dado por canhão e conferir impactos por sucesso; confirmar que Tiro de Corrente/Estilhaços não podem ser usados nesse disparo. 4) Tentar duplicar o tipo (rejeitado).
- **Resultado esperado:** Compra e posse funcionam; **o comportamento de combate não está registrado em `RegistroModificacoes` no domínio atual** — o disparo antecipado deve ser verificado e, se ausente, registrar como pendência. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`.
- **Pendências do catálogo:** `teste-gatilho, restricoes, classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-MOD-16 — `CARTA-MODIFICACAO-16` · Armas de longo alcance

- **Modificação:** `ARMAS_DE_LONGO_ALCANCE` — cópia `2/2`
- **Caso base (mesmo tipo):** `CARTA-MODIFICACAO-15` (CT-MOD-15)
- **Objetivo:** Compra/posse da modificação; validar o disparo antes da primeira rodada naval.
- **Preparação:** PT-01; ter ≥3 ouros (PT-04); atracar em um porto cuja modificação revelada seja **Armas de longo alcance** (a modificação de cada porto é sorteada no início da partida: há 2 cópias de cada tipo entre os portos; revele portos até encontrar o tipo). Abrir **Estaleiro → Comprar modificação** (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"COMPRAR_MODIFICACAO"}`).
- **Passos:** 1) Comprar a modificação no estaleiro. 2) Confirmar que consta no navio. 3) Em combate naval, antes da primeira rodada, rolar 1 dado por canhão e conferir impactos por sucesso; confirmar que Tiro de Corrente/Estilhaços não podem ser usados nesse disparo. 4) Tentar duplicar o tipo (rejeitado).
- **Resultado esperado:** Compra e posse funcionam; **o comportamento de combate não está registrado em `RegistroModificacoes` no domínio atual** — o disparo antecipado deve ser verificado e, se ausente, registrar como pendência. Custo padrão 3 ouros (1 ouro em St. John, com habilidade do capitão, com o benefício de `INTIMIDAR_ESTALEIRO` ou com `NAVIOS_BARATOS_E_REPAROS` em Havana); respeita limite de 5 modificações por embarcação e 1 por tipo.
- **Observações:** Pendências: `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`.
- **Verificação da cópia:** Esta carta é a outra cópia de `ARMAS_DE_LONGO_ALCANCE`; valide a compra desta ficha no porto correspondente e que o jogador não pode possuir as duas cópias do mesmo tipo (`MODIFICACAO_DUPLICADA`).
- **Pendências do catálogo:** `teste-gatilho, restricoes, classificacao-individual, excecoes-locais, direitos`
- **Evidência automatizada:** `EstaleiroTest.modificacaoDoPortoAplicaEfeitoLimiteEDuplicidade` / `RegistroModificacoesTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________

## 5.7 Família ARMA_ESPECIAL — 12 cartas (3 tipos × 4 cópias)

Armas especiais são compradas no estaleiro de **qualquer porto** por **3 ouros** (`ALAN_MACCALL` visível ou Old Providence com recompensa espanhola: **1 ouro**), escolhendo o ID da carta no catálogo; máximo **1 por tipo**; venda por **1 ouro**. O uso consome (descarta) a ficha:

- **Ganchos** — em combate naval, após declarar **Abordar** e resolver a disputa de Navegação (`COMBATE_GANCHOS`): repetir qualquer quantidade dos próprios dados.
- **Tiros de corrente / Tiros de estilhaços** — em combate naval, após rolar as localizações (`COMBATE_ARMA`): direcionar os sucessos aos **Mastros** / à **Tripulação**, com a exceção de não transferir ao Casco impactos no local destruído naquela rodada.
- **Em ataque mercante** (`MERCANTE_ARMA`), qualquer tipo converte **1 dado de falha em sucesso** no teste de Navegação.

> O modo teste **não** adiciona armas: é necessário comprar no estaleiro.

**Evidências automatizadas: `EstaleiroTest` (compra/venda/limite por tipo) e `CombateNavalTest` (ganchos, tiros de corrente/estilhaços, defesa, abordagem).**

### Índice de casos

| CT | Carta | Nome | Efeito / tipo | Status |
|---|---|---|---|---|
| CT-ARM-01 | `CARTA-ARMA_ESPECIAL-01` | Ganchos | `GANCHOS` | ☐ |
| CT-ARM-02 | `CARTA-ARMA_ESPECIAL-02` | Ganchos | `GANCHOS` | ☐ |
| CT-ARM-03 | `CARTA-ARMA_ESPECIAL-03` | Ganchos | `GANCHOS` | ☐ |
| CT-ARM-04 | `CARTA-ARMA_ESPECIAL-04` | Ganchos | `GANCHOS` | ☐ |
| CT-ARM-05 | `CARTA-ARMA_ESPECIAL-05` | Tiros de corrente | `TIROS_DE_CORRENTE` | ☐ |
| CT-ARM-06 | `CARTA-ARMA_ESPECIAL-06` | Tiros de corrente | `TIROS_DE_CORRENTE` | ☐ |
| CT-ARM-07 | `CARTA-ARMA_ESPECIAL-07` | Tiros de corrente | `TIROS_DE_CORRENTE` | ☐ |
| CT-ARM-08 | `CARTA-ARMA_ESPECIAL-08` | Tiros de corrente | `TIROS_DE_CORRENTE` | ☐ |
| CT-ARM-09 | `CARTA-ARMA_ESPECIAL-09` | Tiros de estilhaços | `TIROS_DE_ESTILHACOS` | ☐ |
| CT-ARM-10 | `CARTA-ARMA_ESPECIAL-10` | Tiros de estilhaços | `TIROS_DE_ESTILHACOS` | ☐ |
| CT-ARM-11 | `CARTA-ARMA_ESPECIAL-11` | Tiros de estilhaços | `TIROS_DE_ESTILHACOS` | ☐ |
| CT-ARM-12 | `CARTA-ARMA_ESPECIAL-12` | Tiros de estilhaços | `TIROS_DE_ESTILHACOS` | ☐ |

### Casos de teste


#### CT-ARM-01 — `CARTA-ARMA_ESPECIAL-01` · Ganchos

- **Arma especial:** `GANCHOS` — cópia `1/4`
- **Objetivo:** Validar a compra, o descarte e a repetição de dados após a disputa de Navegação em que o jogador escolheu Abordar.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-01` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-01"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro de qualquer porto por 3 ouros (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-01"}`). 2) Conferir a posse e o custo; tentar comprar outra cópia do mesmo tipo (deve ser rejeitada: `ARMA_DUPLICADA`). 3) Em combate naval, declarar **Abordar**; após a disputa de Navegação, resolver a decisão `COMBATE_GANCHOS` escolhendo `USAR_GANCHOS` e os dados a repetir. 4) Confirmar que a arma é descartada e os dados são repetidos. 5) Repetir sem a escolha Abordar (não deve oferecer).
- **Resultado esperado:** Em combate naval, após escolher Abordar e resolver a disputa de Navegação, pode descartar a ficha para repetir qualquer quantidade dos próprios dados (selecionados; nenhum selecionado = todos); evento `COMBATE_GANCHOS`; a arma é descartada/consumida. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.ganchos*.
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-02 — `CARTA-ARMA_ESPECIAL-02` · Ganchos

- **Arma especial:** `GANCHOS` — cópia `2/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-01` (CT-ARM-01)
- **Objetivo:** Validar a compra, o descarte e a repetição de dados após a disputa de Navegação em que o jogador escolheu Abordar.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-02` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-02"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro de qualquer porto por 3 ouros (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-02"}`). 2) Conferir a posse e o custo; tentar comprar outra cópia do mesmo tipo (deve ser rejeitada: `ARMA_DUPLICADA`). 3) Em combate naval, declarar **Abordar**; após a disputa de Navegação, resolver a decisão `COMBATE_GANCHOS` escolhendo `USAR_GANCHOS` e os dados a repetir. 4) Confirmar que a arma é descartada e os dados são repetidos. 5) Repetir sem a escolha Abordar (não deve oferecer).
- **Resultado esperado:** Em combate naval, após escolher Abordar e resolver a disputa de Navegação, pode descartar a ficha para repetir qualquer quantidade dos próprios dados (selecionados; nenhum selecionado = todos); evento `COMBATE_GANCHOS`; a arma é descartada/consumida. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.ganchos*.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-02` e que outra cópia do mesmo tipo (`GANCHOS`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-03 — `CARTA-ARMA_ESPECIAL-03` · Ganchos

- **Arma especial:** `GANCHOS` — cópia `3/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-01` (CT-ARM-01)
- **Objetivo:** Validar a compra, o descarte e a repetição de dados após a disputa de Navegação em que o jogador escolheu Abordar.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-03` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-03"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro de qualquer porto por 3 ouros (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-03"}`). 2) Conferir a posse e o custo; tentar comprar outra cópia do mesmo tipo (deve ser rejeitada: `ARMA_DUPLICADA`). 3) Em combate naval, declarar **Abordar**; após a disputa de Navegação, resolver a decisão `COMBATE_GANCHOS` escolhendo `USAR_GANCHOS` e os dados a repetir. 4) Confirmar que a arma é descartada e os dados são repetidos. 5) Repetir sem a escolha Abordar (não deve oferecer).
- **Resultado esperado:** Em combate naval, após escolher Abordar e resolver a disputa de Navegação, pode descartar a ficha para repetir qualquer quantidade dos próprios dados (selecionados; nenhum selecionado = todos); evento `COMBATE_GANCHOS`; a arma é descartada/consumida. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.ganchos*.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-03` e que outra cópia do mesmo tipo (`GANCHOS`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-04 — `CARTA-ARMA_ESPECIAL-04` · Ganchos

- **Arma especial:** `GANCHOS` — cópia `4/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-01` (CT-ARM-01)
- **Objetivo:** Validar a compra, o descarte e a repetição de dados após a disputa de Navegação em que o jogador escolheu Abordar.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-04` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-04"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro de qualquer porto por 3 ouros (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-04"}`). 2) Conferir a posse e o custo; tentar comprar outra cópia do mesmo tipo (deve ser rejeitada: `ARMA_DUPLICADA`). 3) Em combate naval, declarar **Abordar**; após a disputa de Navegação, resolver a decisão `COMBATE_GANCHOS` escolhendo `USAR_GANCHOS` e os dados a repetir. 4) Confirmar que a arma é descartada e os dados são repetidos. 5) Repetir sem a escolha Abordar (não deve oferecer).
- **Resultado esperado:** Em combate naval, após escolher Abordar e resolver a disputa de Navegação, pode descartar a ficha para repetir qualquer quantidade dos próprios dados (selecionados; nenhum selecionado = todos); evento `COMBATE_GANCHOS`; a arma é descartada/consumida. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.ganchos*.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-04` e que outra cópia do mesmo tipo (`GANCHOS`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-05 — `CARTA-ARMA_ESPECIAL-05` · Tiros de corrente

- **Arma especial:** `TIROS_DE_CORRENTE` — cópia `1/4`
- **Objetivo:** Validar a compra/descarte e o redirecionamento dos sucessos aos Mastros após rolar as localizações.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-05` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-05"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro (3 ouros) e conferir a posse; tentar outra cópia do mesmo tipo (rejeitada). 2) Em combate naval, após rolar as localizações de impacto, resolver a decisão `COMBATE_ARMA` escolhendo o ID da arma. 3) Confirmar que cada sucesso (caveira) vira 1 impacto em MASTROS, que impactos em MASTROS destruídos nessa mesma rodada não são transferidos ao CASCO e que a arma é descartada. 4) Em ataque mercante, gastar 1 arma para converter um dado de falha em sucesso do teste de Navegação.
- **Resultado esperado:** Após rolar localizações, gasta a ficha para direcionar os sucessos a MASTROS; exceção: impactos em MASTROS destruídos nessa rodada não transferem ao CASCO; no ataque mercante, qualquer arma especial converte 1 dado de falha em sucesso após o teste de Navegação. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.tirosDeCorrente*.
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-06 — `CARTA-ARMA_ESPECIAL-06` · Tiros de corrente

- **Arma especial:** `TIROS_DE_CORRENTE` — cópia `2/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-05` (CT-ARM-05)
- **Objetivo:** Validar a compra/descarte e o redirecionamento dos sucessos aos Mastros após rolar as localizações.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-06` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-06"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro (3 ouros) e conferir a posse; tentar outra cópia do mesmo tipo (rejeitada). 2) Em combate naval, após rolar as localizações de impacto, resolver a decisão `COMBATE_ARMA` escolhendo o ID da arma. 3) Confirmar que cada sucesso (caveira) vira 1 impacto em MASTROS, que impactos em MASTROS destruídos nessa mesma rodada não são transferidos ao CASCO e que a arma é descartada. 4) Em ataque mercante, gastar 1 arma para converter um dado de falha em sucesso do teste de Navegação.
- **Resultado esperado:** Após rolar localizações, gasta a ficha para direcionar os sucessos a MASTROS; exceção: impactos em MASTROS destruídos nessa rodada não transferem ao CASCO; no ataque mercante, qualquer arma especial converte 1 dado de falha em sucesso após o teste de Navegação. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.tirosDeCorrente*.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-06` e que outra cópia do mesmo tipo (`TIROS_DE_CORRENTE`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-07 — `CARTA-ARMA_ESPECIAL-07` · Tiros de corrente

- **Arma especial:** `TIROS_DE_CORRENTE` — cópia `3/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-05` (CT-ARM-05)
- **Objetivo:** Validar a compra/descarte e o redirecionamento dos sucessos aos Mastros após rolar as localizações.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-07` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-07"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro (3 ouros) e conferir a posse; tentar outra cópia do mesmo tipo (rejeitada). 2) Em combate naval, após rolar as localizações de impacto, resolver a decisão `COMBATE_ARMA` escolhendo o ID da arma. 3) Confirmar que cada sucesso (caveira) vira 1 impacto em MASTROS, que impactos em MASTROS destruídos nessa mesma rodada não são transferidos ao CASCO e que a arma é descartada. 4) Em ataque mercante, gastar 1 arma para converter um dado de falha em sucesso do teste de Navegação.
- **Resultado esperado:** Após rolar localizações, gasta a ficha para direcionar os sucessos a MASTROS; exceção: impactos em MASTROS destruídos nessa rodada não transferem ao CASCO; no ataque mercante, qualquer arma especial converte 1 dado de falha em sucesso após o teste de Navegação. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.tirosDeCorrente*.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-07` e que outra cópia do mesmo tipo (`TIROS_DE_CORRENTE`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-08 — `CARTA-ARMA_ESPECIAL-08` · Tiros de corrente

- **Arma especial:** `TIROS_DE_CORRENTE` — cópia `4/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-05` (CT-ARM-05)
- **Objetivo:** Validar a compra/descarte e o redirecionamento dos sucessos aos Mastros após rolar as localizações.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-08` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-08"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro (3 ouros) e conferir a posse; tentar outra cópia do mesmo tipo (rejeitada). 2) Em combate naval, após rolar as localizações de impacto, resolver a decisão `COMBATE_ARMA` escolhendo o ID da arma. 3) Confirmar que cada sucesso (caveira) vira 1 impacto em MASTROS, que impactos em MASTROS destruídos nessa mesma rodada não são transferidos ao CASCO e que a arma é descartada. 4) Em ataque mercante, gastar 1 arma para converter um dado de falha em sucesso do teste de Navegação.
- **Resultado esperado:** Após rolar localizações, gasta a ficha para direcionar os sucessos a MASTROS; exceção: impactos em MASTROS destruídos nessa rodada não transferem ao CASCO; no ataque mercante, qualquer arma especial converte 1 dado de falha em sucesso após o teste de Navegação. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.tirosDeCorrente*.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-08` e que outra cópia do mesmo tipo (`TIROS_DE_CORRENTE`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-09 — `CARTA-ARMA_ESPECIAL-09` · Tiros de estilhaços

- **Arma especial:** `TIROS_DE_ESTILHACOS` — cópia `1/4`
- **Objetivo:** Validar a compra/descarte e o redirecionamento dos sucessos à Tripulação após rolar as localizações.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-09` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-09"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro (3 ouros) e conferir a posse; tentar outra cópia do mesmo tipo (rejeitada). 2) Em combate naval, após rolar as localizações, resolver `COMBATE_ARMA` escolhendo o ID da arma. 3) Confirmar que cada sucesso vira 1 impacto em TRIPULACAO, que impactos em TRIPULACAO destruída nessa mesma rodada não são transferidos ao CASCO e que a arma é descartada. 4) Em ataque mercante, gastar 1 arma para converter um dado de falha em sucesso de Navegação.
- **Resultado esperado:** Após rolar localizações, gasta a ficha para direcionar os sucessos a TRIPULACAO; exceção: impactos em TRIPULACAO destruída nessa rodada não transferem ao CASCO; no ataque mercante, converte 1 falha em sucesso. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.tirosDeEstilhacosDirecionamSucessosATripulacao.
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-10 — `CARTA-ARMA_ESPECIAL-10` · Tiros de estilhaços

- **Arma especial:** `TIROS_DE_ESTILHACOS` — cópia `2/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-09` (CT-ARM-09)
- **Objetivo:** Validar a compra/descarte e o redirecionamento dos sucessos à Tripulação após rolar as localizações.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-10` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-10"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro (3 ouros) e conferir a posse; tentar outra cópia do mesmo tipo (rejeitada). 2) Em combate naval, após rolar as localizações, resolver `COMBATE_ARMA` escolhendo o ID da arma. 3) Confirmar que cada sucesso vira 1 impacto em TRIPULACAO, que impactos em TRIPULACAO destruída nessa mesma rodada não são transferidos ao CASCO e que a arma é descartada. 4) Em ataque mercante, gastar 1 arma para converter um dado de falha em sucesso de Navegação.
- **Resultado esperado:** Após rolar localizações, gasta a ficha para direcionar os sucessos a TRIPULACAO; exceção: impactos em TRIPULACAO destruída nessa rodada não transferem ao CASCO; no ataque mercante, converte 1 falha em sucesso. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.tirosDeEstilhacosDirecionamSucessosATripulacao.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-10` e que outra cópia do mesmo tipo (`TIROS_DE_ESTILHACOS`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-11 — `CARTA-ARMA_ESPECIAL-11` · Tiros de estilhaços

- **Arma especial:** `TIROS_DE_ESTILHACOS` — cópia `3/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-09` (CT-ARM-09)
- **Objetivo:** Validar a compra/descarte e o redirecionamento dos sucessos à Tripulação após rolar as localizações.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-11` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-11"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro (3 ouros) e conferir a posse; tentar outra cópia do mesmo tipo (rejeitada). 2) Em combate naval, após rolar as localizações, resolver `COMBATE_ARMA` escolhendo o ID da arma. 3) Confirmar que cada sucesso vira 1 impacto em TRIPULACAO, que impactos em TRIPULACAO destruída nessa mesma rodada não são transferidos ao CASCO e que a arma é descartada. 4) Em ataque mercante, gastar 1 arma para converter um dado de falha em sucesso de Navegação.
- **Resultado esperado:** Após rolar localizações, gasta a ficha para direcionar os sucessos a TRIPULACAO; exceção: impactos em TRIPULACAO destruída nessa rodada não transferem ao CASCO; no ataque mercante, converte 1 falha em sucesso. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.tirosDeEstilhacosDirecionamSucessosATripulacao.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-11` e que outra cópia do mesmo tipo (`TIROS_DE_ESTILHACOS`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


#### CT-ARM-12 — `CARTA-ARMA_ESPECIAL-12` · Tiros de estilhaços

- **Arma especial:** `TIROS_DE_ESTILHACOS` — cópia `4/4`
- **Caso base (mesmo tipo):** `CARTA-ARMA_ESPECIAL-09` (CT-ARM-09)
- **Objetivo:** Validar a compra/descarte e o redirecionamento dos sucessos à Tripulação após rolar as localizações.
- **Preparação:** PT-01; atracar em qualquer porto; ter ≥3 ouros (PT-04); **Estaleiro → Arma especial** → escolher `CARTA-ARMA_ESPECIAL-12` (`ACAO_PORTO {"atividade":"ESTALEIRO","servico":"ARMA_ESPECIAL","operacao":"COMPRAR","arma":"CARTA-ARMA_ESPECIAL-12"}`). A compra busca a carta no catálogo (baralho) e exige que ela ainda esteja disponível.
- **Passos:** 1) Comprar a arma no estaleiro (3 ouros) e conferir a posse; tentar outra cópia do mesmo tipo (rejeitada). 2) Em combate naval, após rolar as localizações, resolver `COMBATE_ARMA` escolhendo o ID da arma. 3) Confirmar que cada sucesso vira 1 impacto em TRIPULACAO, que impactos em TRIPULACAO destruída nessa mesma rodada não são transferidos ao CASCO e que a arma é descartada. 4) Em ataque mercante, gastar 1 arma para converter um dado de falha em sucesso de Navegação.
- **Resultado esperado:** Após rolar localizações, gasta a ficha para direcionar os sucessos a TRIPULACAO; exceção: impactos em TRIPULACAO destruída nessa rodada não transferem ao CASCO; no ataque mercante, converte 1 falha em sucesso. Custo 3 ouros (1 ouro com `ALAN_MACCALL` visível ou em Old Providence com recompensa espanhola); venda por 1 ouro; limite de 1 por tipo (as 4 cópias do tipo compartilham o limite).
- **Observações:** Pendências: `distribuicao-por-tipo,detalhes-individuais,direitos`. Ver CombateNavalTest.tirosDeEstilhacosDirecionamSucessosATripulacao.
- **Verificação da cópia:** Valide a compra/uso de `CARTA-ARMA_ESPECIAL-12` e que outra cópia do mesmo tipo (`TIROS_DE_ESTILHACOS`) não pode ser comprada pelo mesmo jogador (`ARMA_DUPLICADA`).
- **Pendências do catálogo:** `distribuicao-por-tipo, detalhes-individuais, direitos`
- **Evidência automatizada:** `EstaleiroTest.armasEspeciaisCustamTresEVoltamPorUmComLimiteDeUmTipo` / `EstaleiroTest.armaEspecialUsaTipoOficialDoCatalogoParaLimitarUmaPorTipo` / `CombateNavalTest`
- **Registro:** ☐ Aprovado  ☐ Reprovado  ☐ Bloqueado — Observações: ______________________


---

## Apêndice A — Pendências de catálogo por carta

Itens `confirmacao-pendente` registrados no `cartas.xml` (transcrição/regra ainda não confirmada). Use esta lista para priorizar a confirmação das regras e marcar os casos como **Bloqueado** quando a pendência impedir a validação.

| Família | Carta | Nome | Pendências |
|---|---|---|---|
| EVENTO | `CARTA-EVENTO-01` | Guerra e paz | `navios-ausentes-capturados, mudanca-controle-porto, efeitos-concorrentes, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-02` | Guerra e paz | `navios-ausentes-capturados, mudanca-controle-porto, efeitos-concorrentes, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-03` | Clemência | `momento-pagamento, condicao-zero-recompensa, interacao-perdoes-cartas, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-04` | Guerra e paz | `navios-ausentes-capturados, mudanca-controle-porto, efeitos-concorrentes, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-05` | Ataque em San Juan | `duracao-controle, recompensas, capitaes-no-mar-npcs, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-06` | Muito quieto | `comparacao-tempestades-iguais, eventos-aninhados, baralho-esgotado-entre-compras, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-07` | Forte no crime | `significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-08` | Guerra e paz | `navios-ausentes-capturados, mudanca-controle-porto, efeitos-concorrentes, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-09` | Praga | `duracao, tratamento-fichas-sorteadas, porto-bloqueado-tripulacao-destruida, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-10` | Forte no crime | `significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-11` | Alto mar | `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-12` | Depressão tropical | `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-13` | Furacão | `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-14` | Tempestade violenta | `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-15` | Vendaval forte | `momento-condicao-no-mar, locais-aleatorios-oficiais, imunidades-vs-reducao-por-sucessos, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-EVENTO-16` | Clemência | `momento-pagamento, condicao-zero-recompensa, interacao-perdoes-cartas, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-01` | Philip van Almonde | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-02` | Hendrick Gravê | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-03` | Pieter Gilles Schey | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-04` | Barba Negra | `pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-05` | Laurens de Graaf | `identidade-laurens-de-graaf, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-06` | “Grande Bem” Avery | `pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-07` | Juan Guartem | `pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-08` | Benjamim Hornigold | `pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-09` | Laurens de Graaf | `identidade-laurens-de-graaf, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-10` | Manuel de Velasco | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-11` | José Chacon | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-12` | Blas de Lezo y Olavarrieta | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-13` | Abraham Guitton | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-14` | Pierre LeMoyne | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-15` | Jean Bart | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-16` | Chaloner Ogle | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-17` | Willian Rhett | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| EVENTO | `CARTA-NPC-18` | Robert Maynard | `aplicacao-rastrear-por-recompensa, pilha-oficial, momento-retorno-apos-derrota, rodada-de-entrada-na-carta, significado-temporal-final-do-turno, grafia-nomes, direitos` |
| GLORIA | `CARTA-GLORIA-01` | Aprendiz adepto | `elegibilidade-efeitos-permanentes, custos-escolhas` |
| GLORIA | `CARTA-GLORIA-02` | Sobrevivente | `bens-navio-perdido` |
| GLORIA | `CARTA-GLORIA-03` | Acumular em qualquer porto | `recuperacao-posterior, interacao-locais` |
| GLORIA | `CARTA-GLORIA-04` | Contrabando | `momento-perda, venda-na-falha` |
| GLORIA | `CARTA-GLORIA-05` | Motim | `limiar, impossibilidade-pagamento` |
| GLORIA | `CARTA-GLORIA-07` | Falsas acusações | `destinatario-recompensa` |
| GLORIA | `CARTA-GLORIA-08` | Tramar | `ordem-concessao, falha-teste-inicial` |
| GLORIA | `CARTA-GLORIA-09` | Motim | `limiar, impossibilidade-pagamento` |
| GLORIA | `CARTA-GLORIA-11` | Traído | `sem-ouro, atividades-pendentes` |
| GLORIA | `CARTA-GLORIA-13` | Escolta | `controle-naval, resultados, saque, significado-ocupado` |
| GLORIA | `CARTA-GLORIA-17` | Rerrolar combate de tripulação | `um-ou-todos-impactos-tripulacao` |
| GLORIA | `CARTA-GLORIA-18` | Rerrolar combate de tripulação | `um-ou-todos-impactos-tripulacao` |
| GLORIA | `CARTA-GLORIA-19` | Escolta | `controle-naval, resultados, saque, significado-ocupado` |
| GLORIA | `CARTA-GLORIA-21` | Rerrolar combate de tripulação | `um-ou-todos-impactos-tripulacao` |
| GLORIA | `CARTA-GLORIA-23` | Malandragem | `alvo-menos-5-ouros, reservas-afetadas` |
| GLORIA | `CARTA-GLORIA-28` | Recarga rápida | `limites, encadeamento` |
| GLORIA | `CARTA-GLORIA-30` | Recarga rápida | `limites, encadeamento` |
| GLORIA | `CARTA-GLORIA-37` | Navio com uma história | `momento-uso, porto-inicial, descarte-carta` |
| GLORIA | `CARTA-GLORIA-40` | Navio com uma história | `momento-uso, porto-inicial, descarte-carta` |
| GLORIA | `CARTA-GLORIA-42` | Suborno no mar | `participante-pagador, consequencias` |
| GLORIA | `CARTA-GLORIA-43` | Grande escapada | `recompensa, efeitos-ja-disparados` |
| GLORIA | `CARTA-GLORIA-48` | Novos truques | `descarte-no-embaralhamento, limite-mao` |
| GLORIA | `CARTA-GLORIA-50` | Atividade naval | `navio-npc-naval-ou-pirata` |
| GLORIA | `CARTA-GLORIA-51` | Atividade naval | `navio-npc-naval-ou-pirata` |
| GLORIA | `CARTA-GLORIA-55` | Comissário: Luis Moreno | `negacao-duvidosa, bonus-por-venda-ou-carga, imunidade-malandragem` |
| GLORIA | `CARTA-GLORIA-56` | Comissário: Adrien van Obdam | `identidade-adrien-van-obdam, negacao-duvidosa, bonus-por-venda-ou-carga, imunidade-malandragem` |
| GLORIA | `CARTA-GLORIA-57` | Médico: Adrien van Obdam | `identidade-adrien-van-obdam` |
| GLORIA | `CARTA-GLORIA-63` | Carpinteiro: Andrew Cobb | `efeito-impresso-repeticao-navegacao` |
| GLORIA | `CARTA-GLORIA-67` | Observador: Kofi Brunsveldt | `frequencia-repeticao, alcance-imunidade` |
| GLORIA | `CARTA-GLORIA-68` | Observador: Julien Dubois | `frequencia-repeticao, alcance-imunidade` |
| GLORIA | `CARTA-GLORIA-69` | Capitão atirador: Raúl de Torres | `cada-vez-multiplos-impactos` |
| GLORIA | `CARTA-GLORIA-70` | Capitão atirador: John Mitchell | `cada-vez-multiplos-impactos` |
| MISSAO | `CARTA-MISSAO-01` | Caçado | `npc-criado, se-ja-em-jogo, momento-colocacao` |
| MISSAO | `CARTA-MISSAO-03` | Carta holandesa de corso | `alcance-navios-da-holanda, bonus-com-saque` |
| MISSAO | `CARTA-MISSAO-04` | O pai da desculpa | `posicao-resultante, segundo-teste-na-falha` |
| MISSAO | `CARTA-MISSAO-05` | Contrabando de armas | `destino-missao-armas-na-falha, pagamento-capacidade` |
| MISSAO | `CARTA-MISSAO-06` | Magia negra | `momento-primeiro-teste, armazenamento-cartas, limites-carga-rumor` |
| MISSAO | `CARTA-MISSAO-07` | Carta francesa de corso | `alcance-navios-da-franca, bonus-com-saque` |
| MISSAO | `CARTA-MISSAO-08` | Data proibida | `nao-atacar-ou-falha` |
| MISSAO | `CARTA-MISSAO-09` | Mercadores franceses devem morrer | `sobrevivencia-contagem` |
| MISSAO | `CARTA-MISSAO-10` | Reunir poder | `identificar-alerta-pirata, movimento-controle, expressao-reivindicacao` |
| MISSAO | `CARTA-MISSAO-11` | Carta espanhola de corso | `alcance-navios-da-espanha, bonus-com-saque` |
| MISSAO | `CARTA-MISSAO-13` | Reunir informação | `limite-rumores` |
| MISSAO | `CARTA-MISSAO-14` | Siga o caminho | `quem-luta-sem-navio-espanhol, criacao-controle-batalha` |
| MISSAO | `CARTA-MISSAO-15` | Carta inglesa de corso | `alcance-navios-da-inglaterra, bonus-com-saque` |
| MISSAO | `CARTA-MISSAO-16` | Postos comerciais holandeses | `portos-distintos, origem-marcadores, abandono-falha` |
| MISSAO | `CARTA-MISSAO-17` | Fraude suja | `pagamento-12-ouros, empate-sem-vencedor` |
| MISSAO | `CARTA-MISSAO-18` | Colonos em perigo | `combate-sem-vencedor, ordem-atividades-porto` |
| MISSAO | `CARTA-MISSAO-19` | Carga preciosa | `momento-cobranca-seguro, joias-capacidade-perda` |
| MISSAO | `CARTA-MISSAO-20` | Lilly livre | `rodadas-combate, detalhes-fuga` |
| MISSAO | `CARTA-MISSAO-21` | Contratador de navio | `madeira-recomprada, troca-demanda` |
| MISSAO | `CARTA-MISSAO-22` | Transporte de prisioneiro | `frequencia-duracao-protecao, custos-limites` |
| MISSAO | `CARTA-MISSAO-23` | Escolta real | `acao-reivindicacao-na-contagem, posicao-havana` |
| MISSAO | `CARTA-MISSAO-24` | Intimidar estaleiro | `ordem-teste-recompensa-deslocamento, destino-falha` |
| MISSAO | `CARTA-MISSAO-25` | O perito | `venda-outras-cargas, pontuacao-demanda` |
| RUMOR | `CARTA-RUMOR-01` | O covarde | `recompensas-opcao-matar, obtencao-limite-cargas` |
| RUMOR | `CARTA-RUMOR-02` | Ilha do tesouro | `empate-sem-vencedor, momento-ouro` |
| RUMOR | `CARTA-RUMOR-03` | Muitas bruxas | `testes-condicoes-contratacao, limite-rumores` |
| RUMOR | `CARTA-RUMOR-04` | O navio de escravos | `tipo-estado-navio, condicao-15-ouros, empate` |
| RUMOR | `CARTA-RUMOR-05` | Posto comercial holandês | `alcance-reparos, escolha-cargas, limites` |
| RUMOR | `CARTA-RUMOR-06` | Las Tres Torres | `verificacao-antes-escolha, limite-rumores` |
| RUMOR | `CARTA-RUMOR-07` | Cavernas costeiras | `vinculo-ouro-enterrado, visibilidade-limites` |
| RUMOR | `CARTA-RUMOR-09` | Nobres espanhóis | `janela-descarte, efeitos-anteriores` |
| RUMOR | `CARTA-RUMOR-10` | Cores falsas | `pagamento-2-ouros, abrangencia-dois-sucessos` |
| RUMOR | `CARTA-RUMOR-11` | Casamento | `bonus-por-carta, jogadores-beneficiados` |
| RUMOR | `CARTA-RUMOR-12` | Navios baratos e reparos | `reparo-tripulacao, desconto-venda-disponibilidade` |
| RUMOR | `CARTA-RUMOR-13` | Alan Armeiro MacCall | `custos-restricoes-contratacao, conflito-tipo` |
| RUMOR | `CARTA-RUMOR-14` | Cores falsas | `pagamento-2-ouros, abrangencia-dois-sucessos` |
| RUMOR | `CARTA-RUMOR-15` | Abandonado | `dispensa-teste-recrutamento, alcance-gratuidade` |
| RUMOR | `CARTA-RUMOR-16` | Visita ao marquês | `custos-rumores` |
| RUMOR | `CARTA-RUMOR-17` | Grande suprimento | `alcance-compras-excepcionais` |
| RUMOR | `CARTA-RUMOR-18` | Milhares de produtos | `escolha-ou-sorteio, custo, reorganizacao-baralho` |
| RUMOR | `CARTA-RUMOR-19` | Um empregador desesperado | `momento-gloria, destino-carta-falha` |
| RUMOR | `CARTA-RUMOR-20` | Tesouro indiano | `simbolo-porto-vs-texto-rastrear, empate` |
| RUMOR | `CARTA-RUMOR-21` | A dama de branco | `simbolo-porto-vs-texto-rastrear, estado-recursos-troca` |
| RUMOR | `CARTA-RUMOR-22` | O estoque pirata | `identificar-alerta-pirata, momento-rastreio, comportamento-inativo` |
| RUMOR | `CARTA-RUMOR-23` | Filha tagarela | `escolha-descarte-navio-fantasma, interacao-rumor-atual` |
| RUMOR | `CARTA-RUMOR-24` | Donaldo Doze Bolsos | `momento-teste, frequencia, tipo-especialista` |
| RUMOR | `CARTA-RUMOR-25` | Navio fantasma | `custo-movimento, compra-carta-gloria` |
| MODIFICACAO | `CARTA-MODIFICACAO-01` | Dormitórios extras | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-02` | Dormitórios extras | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-03` | Velas e amarrações avançadas | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-04` | Velas e amarrações avançadas | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-05` | Casco reforçado | `classificacao-individual, excecoes-locais, momento-reativacao, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-06` | Casco reforçado | `classificacao-individual, excecoes-locais, momento-reativacao, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-07` | Porão estendido | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-08` | Porão estendido | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-09` | Puas | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-10` | Puas | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-11` | Abertura para canhão extra | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-12` | Abertura para canhão extra | `classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-13` | Canhões giratórios | `teste-gatilho, restricoes, classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-14` | Canhões giratórios | `teste-gatilho, restricoes, classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-15` | Armas de longo alcance | `teste-gatilho, restricoes, classificacao-individual, excecoes-locais, direitos` |
| MODIFICACAO | `CARTA-MODIFICACAO-16` | Armas de longo alcance | `teste-gatilho, restricoes, classificacao-individual, excecoes-locais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-01` | Ganchos | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-02` | Ganchos | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-03` | Ganchos | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-04` | Ganchos | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-05` | Tiros de corrente | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-06` | Tiros de corrente | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-07` | Tiros de corrente | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-08` | Tiros de corrente | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-09` | Tiros de estilhaços | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-10` | Tiros de estilhaços | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-11` | Tiros de estilhaços | `distribuicao-por-tipo, detalhes-individuais, direitos` |
| ARMA_ESPECIAL | `CARTA-ARMA_ESPECIAL-12` | Tiros de estilhaços | `distribuicao-por-tipo, detalhes-individuais, direitos` |

## Apêndice B — Resumo de cobertura automatizada

| Família | Classe(s) de teste principais |
|---|---|
| EVENTO | `EventoCartaResolucaoTest` (16 eventos), `EventoNpcTest` (18 NPCs/entrada/pilha/prioridade/combate), `ModoTestePartidaTest` (seleção manual) |
| GLORIA | `GloriaCartasTest` (70 cartas), `GloriaEspecialistaTest`, `CombateNavalTest`, `AtaqueMercante*Test` |
| MISSAO | `MissaoEfeitosTest` (25 cartas), `ResolucaoMissaoTest`, `MissaoTest` |
| RUMOR | `RumorEfeitosTest` (25 cartas), `InvestigacaoRumorTest`, `RumorTest` |
| CARGA | `RastreioMercanteTest`, `AtaqueMercanteLimiarGloriaDraftTest`, `AtaqueMercanteTrocaCargaCompletoTest`, `CatalogoSessao03Test` |
| MODIFICACAO | `EstaleiroTest`, `RegistroModificacoesTest`, `CombateNavalTest` |
| ARMA_ESPECIAL | `EstaleiroTest`, `CombateNavalTest` |

> Comandos de execução (raiz): `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

