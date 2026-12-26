# Inventário de efeitos de cartas (`mermar-core`)

> **Base:** 2026-12-26, branch `melhorarcodigo`, commit de código `09134b8`
> (`docs/plano` versionado em `fda10fe`).
> **Origem:** Fase 1 do plano (`01-fase-1-inventario-e-linha-de-base.md`), subtarefas 1.2–1.6.
> **Escopo:** mapa executável `código de efeito → método atual → dispatcher →
> pontos inline fora do dispatcher → janelas de decisão → campos de estado`,
> produzido sem alterar código de produção ou teste.

## Como usar este inventário

- Cada família tem uma seção própria (`## Família RUMOR`, `## Família GLORIA`,
  `## Família EVENTO`, `## Família MISSAO`); as fases seguintes leem apenas a
  seção da família em migração, sem reler `Partida.java` inteiro.
- Os números de linha se referem ao commit base `09134b8`
  (`Partida.java` com 13.946 linhas; `cartas.xml` em
  `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`). Linhas podem
  deslocar; use o nome do método/código como âncora.
- "Código de efeito" é a constante de `EfeitoCarta` usada em
  `detalhes.efeito` no XML; nomes de carta não são códigos de efeito.
- Os campos/estado citados estão em `Partida` (estratégias futuras não guardam
  estado).
- Regra de ouro (D-007): o inventário registra o comportamento **atual**
  (inclusive divergências e comentários defasados) para servir de
  caracterização; não é uma lista de correções a fazer nas fases 2–7.

## Índice por família

| Família | Seção | Códigos | Cartas no XML | Observações principais |
|---|---|---:|---:|---|
| RUMOR | [Família RUMOR](#família-rumor) | 26 (24 do catálogo + `RUMOR_PADRAO` + `RUMOR_TESTE`) | 25 (`CORES_FALSAS` tem 2 cartas) | dispatcher `aplicarEfeitoRumor`; allow-list `efeitoRumorImplementado` |
| GLORIA | [Família GLORIA](#família-gloria) | 45 (37 implementados + 8 de especialista) | 70 | dispatcher `aplicarEfeitoGloria`; allow-list `efeitoGloriaImplementado`; passivos inline em ataque mercante/combate/porto |
| EVENTO | [Família EVENTO](#família-evento) | 8 (7 efeitos + `NPC_ENTRADA`) | 34 (16 eventos + 18 NPCs) | dispatcher `aplicarEfeitoEvento`; regras inline em início/fim de turno e comando de perdão |
| MISSAO | [Família MISSAO](#família-missao) | 25 | 25 | sem dispatcher único; regras inline no fluxo de porto, prazos, `nacaoCorsaria` e recompensas |

## Resumo de conferência (subtarefa 1.6)

- Contagens independentes feitas pelo orquestrador via parse direto de
  `cartas.xml`: EVENTO 34 cartas / 8 códigos; GLORIA 70 / 45; MISSAO 25 / 25;
  RUMOR 25 / 24 códigos de catálogo. Todas bateram com as tabelas e checklists
  das seções.
- Allow-lists de `Partida.java`: `efeitoGloriaImplementado` (linha 7093) = 37
  códigos — igual ao dispatch de `aplicarEfeitoGloria`; `efeitoGloriaImplementado`
  + os 8 especialistas = 45 códigos do catálogo GLORIA (sem sobras).
  `efeitoRumorImplementado` (linha 6155) = 26 códigos = 24 do catálogo +
  `RUMOR_PADRAO` + `RUMOR_TESTE`; dispatch de `aplicarEfeitoRumor` cobre os 26.
- Cobertura: todos os códigos esperados de cada família aparecem nas suas
  seções; não há código implementado fora do inventário.

## Fora da generalização (explícito)

- `CARGA` (64 cartas, sem código de efeito), `MODIFICACAO` (16 cartas / 8
  códigos em `TipoModificacao`) e `ARMA_ESPECIAL` (12 cartas / 3 códigos em
  `ArmasEspeciais`) permanecem orientados a dados (D-005).
- `CASCO_REFORCADO`, citado no contexto como exemplo inline de porto/estaleiro,
  **não é código GLORIA**: pertence a `TipoModificacao.CASCO_REFORCADO`
  (`Partida.java:4192-4218`, `4920-4950`), portanto fora do escopo das fases
  3–6.
- 8 códigos de GLORIA tratados por `Especialista`/`TipoEspecialista`, fora do
  fluxo de uso de carta: `COMISSARIO_DE_BORDO`, `MEDICO_DO_NAVIO`,
  `MESTRE_EM_VELEJAR`, `MESTRE_DAS_ARMAS`, `MESTRE_CARPINTEIRO`,
  `MESTRE_ATIRADOR`, `OBSERVADOR`, `CAPITAO_ATIRADOR` (detalhados na seção
  GLORIA).
- `RUMOR_PADRAO`, `RUMOR_TESTE`, `MISSAO_PADRAO` e `MISSAO_TESTE` são códigos
  de teste/fixtures, não cartas do catálogo; ficam mapeados nas seções RUMOR e
  MISSAO conforme os switches atuais.
- `NPC_ENTRADA` (18 cartas de EVENTO) é dirigido por `EntradaNpc` (dados), com
  pré-passo próprio em `aplicarEfeitoEvento` (detalhado na seção EVENTO).

## Achados que exigem atenção nas fases seguintes

- **RUMOR:** `efeitoRumorImplementado` não tem consumidor de produção fora de
  `Partida` (apenas `RumorTest`/`RumorEfeitosTest`); `Preparacao:1095` e
  `CartasCatalogo:250` usam `efeitoGloriaImplementado`. `UM_EMPREGADOR_DESESPERADO`
  e `NAVIO_FANTASMA` não são investigáveis pelo fluxo comum (sem `acao`/`local`
  no XML).
- **GLORIA:** existem janelas inline fora do dispatcher (ataque mercante
  `Partida.java:2484-2498`, combate `2239-2241`, `10811`, `10853`) e flags
  escritas sem leitura (`exploracaoHabilAtiva`, `neblinaCombateAtiva`,
  `navioComHistoriaAtivo`); 6 dos 8 tipos de especialista só têm
  enum/recrutamento/JSON/saque.
- **EVENTO:** o bloqueio atual usa `Evento.efeitoProvisorioAplicavel()`, não
  `placeholder`/`confirmado`; carta não confirmada com código estruturado é
  aplicada provisoriamente. `CLEMENCIA`, `PRAGA`, `ATAQUE_SAN_JUAN` e
  `TEMPESTADE` têm regras fora do dispatcher; `MUITO_QUIETO` é recursivo.
  Decisão necessária na Fase 5 antes de preservar o critério de bloqueio.
- **MISSAO:** não há dispatcher único; `efeito-resolvido=false` e comentários
  desatualizados no XML/javadoc; divergências funcionais por carta registradas
  para a Fase 6.
- **Linha de base (1.1):** working tree limpo (só `docs/plano/` não
  versionado); `mvn -B -pl mermar-core test` = 618 testes verdes;
  `mvn -B -pl plugin-mermar -am test` = reator SUCCESS (plugin com 390 testes
  verdes). Sem falhas pré-existentes.

---

## Família RUMOR

> Inventário da subtarefa **1.2 — Inventário RUMOR** (Fase 1 — Inventário e linha de base).  
> Data da conferência: **2026-12-26**. Trabalho somente leitura; nenhum código de produção ou teste foi alterado.

### Fontes de verdade e pontos de entrada

- **Códigos de efeito:** `EfeitoCarta` (`mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/EfeitoCarta.java`). Constantes de RUMOR: `RUMOR_PADRAO` em `EfeitoCarta.java:13` e as demais em `EfeitoCarta.java:94-118`; `RUMOR_TESTE` em `EfeitoCarta.java:94`.
- **Catálogo:** `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`, família `RUMOR` em `cartas.xml:1215-1451`:
  - **25 cartas** (`CARTA-RUMOR-01` … `CARTA-RUMOR-25`), todas com `placeholder="false"` e `efeito-confirmado="true"`.
  - **24 códigos de efeito distintos** no XML: `CORES_FALSAS` aparece duas vezes (`CARTA-RUMOR-10` e `CARTA-RUMOR-14`); os demais códigos aparecem uma vez.
  - `RUMOR_PADRAO` e `RUMOR_TESTE` **não** aparecem em `cartas.xml`: `RUMOR_TESTE` existe apenas na fixture `mermar-core/src/test/resources/mermar/catalogos/fixture-teste-cartas.xml:35-42` (`CARTA-RUMOR-TESTE-01`); `RUMOR_PADRAO` aparece em fixtures de teste e em JSON de testes do plugin (ex.: `FixtureFase08.java:176`, `FixtureFase12.java:156`, `plugin-mermar/src/test/.../TelaResolucaoRumorTest.java:43`).
- **Metadados da carta:** `DetalhesCarta` (`.../dominio/DetalhesCarta.java`) — campos relevantes para RUMOR: `local`, `acaoRumor`, `pericia`, `recompensaOuro`, `efeito`, `placeholder`, `revelarAoInvestigar`, `manterVisivelAposInvestigar`, `permiteOutroRumor`, `janelas`, `metadados` (record em `DetalhesCarta.java:22-27`; leitura de metadados em `DetalhesCarta.java:166-172`; JSON em `:174-243`).
- **Wrapper de instância:** `Rumor` (`.../dominio/Rumor.java`), que expõe os dados de `Carta`/`DetalhesCarta` (`Rumor.java:24-106`) e a validação de dados mínimos por código em `Rumor.java:113-157` (detalhada em “Exceções e placeholders”).
- **Allow-list atual:** `Partida.efeitoRumorImplementado(String)` em `Partida.java:6155-6172` (26 códigos: 24 de catálogo + `RUMOR_PADRAO` + `RUMOR_TESTE`).
- **Dispatcher atual:** `Partida.aplicarEfeitoRumor(String, Rumor)` em `Partida.java:6229-6282`; retorno `ResultadoEfeitoRumor` (`Partida.java:423-428`). A resolução do rumor acontece em `resolverInvestigacaoRumor` (`Partida.java:6179-6227`), após validação em `validarRumorInvestigavel` (`Partida.java:6130-6153`).
- **Fluxos de resolução:**
  - Investigar em porto: `executarInvestigarRumorPorto` (`Partida.java:6031-6064`).
  - Investigar no mar (ação Rastrear / comando `investigarRumor`): `executarRastreio` (`Partida.java:1845-1850`) → `executarInvestigacaoRumorNoMar` (`Partida.java:6066-6108`).
  - Obter rumor em porto e limite de rumores: `executarRumorPorto` (`Partida.java:5854-6029`).
  - Junção dos campos de resolução no JSON: `preencherResolucaoRumor` (`Partida.java:6110-6128`).
- **Resultados/visão:** `ResultadoInvestigacao` (`Partida.java:5122-5126`); `ResolucaoRumor` (`Partida.java:436-459`, JSON em `:441-458`); `EfeitoRumorAtivo` (`Partida.java:420-421`).
- **Regras auxiliares:** `RegrasRumor.custoObterRumor` (`.../dominio/RegrasRumor.java:11-13`); `RegrasEstaleiro.custoCompraArma` (`.../dominio/RegrasEstaleiro.java:55-57`); `RegrasEstaleiro.CUSTO_REPARO_POR_PONTO`, `CUSTO_MODIFICACAO_PADRAO`, `CUSTO_RECRUTAMENTO_POR_TRIPULANTE` (`RegrasEstaleiro.java:9-13`).

### Tabela por código

Ordem da allow-list `Partida.java:6157-6169`. “Nº cartas no XML” conta itens de `cartas.xml` na família `RUMOR`; “Linhas em Partida.java” cita o `case` do dispatcher e o método auxiliar principal (os pontos inline estão detalhados na seção seguinte).

| Código | Nº cartas no XML | Método atual | Linhas em Partida.java | Comportamento resumido | Janelas de decisão | Campos/estado tocados |
|---|---:|---|---|---|---|---|
| `RUMOR_PADRAO` | 0 | `aplicarEfeitoRumor` (case no-op) | `6157`, `6235` | Código padrão/teste: retorna `ResultadoEfeitoRumor(false, "")` sem aplicar efeito. | — | — |
| `RUMOR_TESTE` | 0 (somente fixture) | `aplicarEfeitoRumor` (case no-op) | `6157`, `6235` | Código de teste: retorna resultado vazio; fixture `CARTA-RUMOR-TESTE-01` declara `RUMOR_TESTE` (`fixture-teste-cartas.xml:35-42`). | — | — |
| `O_COVARDE` | 1 (`CARTA-RUMOR-01`) | `aplicarOoCovarde` via `abrirEscolhaRumor` | `6236-6243`; método `6294-6305`; helper `6284-6292` | Escolha entre `opcao-1` (5 ouros + até 4 cargas sacadas do baralho) e `opcao-2` (10 ouros + recompensa `INGLATERRA` +2 níveis, via `definirRecompensaRumor`). | `RUMOR_EFEITO_*` via `abrirEscolhaRumor` (`opcao-1`/`opcao-2`) | `ouro` (`concederOuroRumor`), `carga` (`concederCargasDoBaralho`), baralho de CARGA, recompensa `INGLATERRA` (`tabuleiro`), `resolucaoRumorPorJogador` (via `atualizarResolucaoRumor`); carta descartada antes da janela (ver regras). |
| `ILHA_DO_TESOURO` | 1 (`CARTA-RUMOR-02`) | `aplicarCombateTesouro(jogadorId, rumor, "Ilha do tesouro")` | `6244`; método `6389-6405` | `iniciarCombateTripulacao` contra `adversario-tripulacao=2` / `adversario-lideranca=2`. Vitória: +20 ouros e `ouroRecebido=20`; capitão morto: derrota; sem vitória: 0. Recompensa automática da resolução é **desativada** para este código (`recompensaAutomaticaRumor`, `6174-6176`). | Nenhuma janela própria; o combate de tripulação é resolvido em `iniciarCombateTripulacao` (`10529-10568`). | Tripulação/combate (`iniciarCombateTripulacao`), `capitaesMortos` (checagem `capitaoMorto`), `registrosGloria` (glória de combate em `processarConsequenciasTripulacaoAvulsa`, `11887-11910`), `missoes` (pode concluir missão de combate de tripulação, `11912-11921`), `repararCanhaoAlanMacCall`, `ouro` (`concederOuroRumor` + `ResultadoEfeitoRumor.ouroRecebido`). |
| `MUITAS_BRUXAS` | 1 (`CARTA-RUMOR-03`) | `aplicarMuitasBruxas` via `abrirEscolhaRumor` | `6245`; método `6407-6434`; inline `4352`, `4441`, `5869`, `6910` (`executarRumorPorto`/recrutamento/especialista) | Escolha: `opcao-1` = 10 ouros e descarta a carta; `opcao-2` = mantém a carta visível (se ainda não visível) e obtém outro rumor do baralho (`obterRumorDoBaralho`). Carta visível concede recrutamento, contratação de especialista e obtenção de rumor sem teste e/ou sem custo. O resolvedor trata este código como caso especial (`decisaoDeCarta`, `6195-6204`), adiando manter/descartar para a continuação (`atualizarDestinoCartaRumor`, `6880-6889`). | `RUMOR_EFEITO_*` via `abrirEscolhaRumor` (`opcao-1`/`opcao-2`). `obterRumorDoBaralho` **não** abre janela: apenas verifica o limite e retorna `null` se atingido (`6639-6659`). | `rumoresVisiveisPorJogador`, `rumoresSecretosPorJogador` (via `obterRumorDoBaralho`), baralho de RUMOR (`preparacao.comprarCarta`/`descartarCartaRumor`), `resolucaoRumorPorJogador`, `ouro`, `especialistasPorJogador`; desativa testes/custos em `executarRecrutamento`/`testarRecrutamento`/`executarEspecialistaPorto`/`executarRumorPorto`. |
| `O_NAVIO_DE_ESCRAVOS` | 1 (`CARTA-RUMOR-04`) | `aplicarONavioDeEscravos` (usa `receberQuinzeOurosRumor` e `reivindicarNavio`) | `6246`; método `6436-6458`; helpers `6460-6463` e `6465-6492` | Combate de tripulação contra `3` / `1`. Se sobreviver e houver recompensa `ESPANHA` > 0: escolha entre reivindicar um Galeão (`OPCAO_REIVINDICAR_NAVIO`) ou 15 ouros (`opcao-2`/fallback `"15-ouros"`). Sem recompensa `ESPANHA`: 15 ouros automáticos (`ouroRecebido=15`). | `RUMOR_EFEITO_*` somente se `recompensaDe(ESPANHA) > 0` (`6444-6453`). | Combate/tripulação, navio (`preparacao.substituirNavio` em `reivindicarNavio`), modificações (`redistribuirModificacoes...`/`definirModificacoes`), danos (`limparDanos`/`definirDano`), `tripulacaoAtual`, `ouro`, `capitaesMortos`, `registrosGloria`/`missoes` (consequências do combate), `resolucaoRumorPorJogador`. |
| `POSTO_COMERCIAL_HOLANDES` | 1 (`CARTA-RUMOR-05`) | `aplicarPostoComercialHolandes` | `6247`; método `6343-6362` | 10 ouros automáticos (via `recompensaOuro` da carta + `recompensaAutomaticaRumor`, `6196-6199`); repara todas as avarias exceto `TRIPULACAO`; saca `recompensa-carga=5` cartas de carga; concede `+1` de recompensa `HOLANDA`. | — | `dano` (`definirDano` para todos os locais exceto tripulação), `carga` (`concederCargasDoBaralho`), baralho de CARGA, recompensa `HOLANDA` (`tabuleiro`), `ouro` (automático), `versao`. |
| `LAS_TRES_TORRES` | 1 (`CARTA-RUMOR-06`) | `aplicarLasTresTorres` (+ `aplicarLasTresTorresOpcao1/2`) | `6248`; método `6307-6319`; opções `6321-6326`, `6328-6341` | Se já existe recompensa `ESPANHA` > 0: aplica automaticamente a opção 1 (15 ouros + recompensa `ESPANHA` +1). Caso contrário abre escolha: opção 1 = 15 ouros + recompensa `ESPANHA` +1; opção 2 = 5 ouros + tenta obter um rumor **em segredo** (somente se a lista de rumores secretos estiver vazia). | `RUMOR_EFEITO_*` via `abrirEscolhaRumor` quando `recompensaDe(ESPANHA) == 0` (`6314-6319`). | `ouro`, recompensa `ESPANHA`, `rumoresSecretosPorJogador` (`adicionarRumorSecreto`), baralho de RUMOR (`preparacao.comprarCarta`), `resolucaoRumorPorJogador`. Observação: opção 2 adiciona diretamente em segredo, sem passar por `permiteOutroRumor` nem `limiteRumores`. |
| `CAVERNAS_COSTEIRAS` | 1 (`CARTA-RUMOR-07`) | Case inline (sem método dedicado); ação `executarCavernasCosteiras` | `6249-6251` (mensagem); ação inline `2965-2974`; método `2976-3033`; dispatch `ACAO_ENTERRAR_OURO` em `908` | Com a carta mantida visível, na zona marítima `ZONA_CARTAGENA` (a partir do comando `ACAO_ENTERRAR_OURO`) permite depositar ou recuperar ouro guardado nas cavernas; operações `DEPOSITAR`/`RECUPERAR`; consome ação (`turnoAtual.consumirAcao()`); nenhuma janela. | — (comando de operação; não usa `JanelaSuspensao`) | `ouroCavernasPorJogador`, `ouroEnterrado`, `ouro`, `turnoAtual` (consumo de ação); eventos públicos `CAVERNAS_COSTEIRAS` e JSON com `atividade=CAVERNAS_COSTEIRAS`. |
| `PERDIDO_NO_MAR` | 1 (`CARTA-RUMOR-08`) | `aplicarPerdidoNoMar` | `6252`; método `6364-6371` | 10 ouros automáticos (`recompensaOuro` + `recompensaAutomaticaRumor`); remove toda recompensa `HOLANDA` (define nível 0 quando havia > 0). | — | Recompensa `HOLANDA` (`tabuleiro`), `ouro` (automático), `versao`. |
| `NOBRES_ESPANHOIS` | 1 (`CARTA-RUMOR-09`) | `aplicarNobresEspanhois` | `6253`; método `6494-6500`; inline `10407-10413` (`verificarRastreioNpcs`) | 15 ouros automáticos (`recompensaOuro` + `recompensaAutomaticaRumor`); recompensa `ESPANHA` +1; carta visível evita o primeiro encontro com navio naval espanhol (carta consumida). | — | `ouro` (automático), recompensa `ESPANHA`, `rumoresVisiveisPorJogador` (`consumirRumorVisivel`), `preparacao.descartarCartaRumor`, fluxo de rastreio/encontro de NPCs (`encontrosNpc`, `encontrosNpcPendentes`). |
| `CORES_FALSAS` | 2 (`CARTA-RUMOR-10`, `CARTA-RUMOR-14`, idênticas) | `aplicarCoresFalsas` | `6254`; validação `6146-6152`; método `6502-6510`; inline `10388-10420` (`verificarRastreioNpcs`) | Exige pagar `custo-ouro=2` (validado antes do teste em `validarRumorInvestigavel` e debitado no efeito). Carta visível; para qualquer navio `NAVAL`, o rastreio exige 2 sucessos em Rastrear; quando o jogador é encontrado, a carta é consumida e gera `+1` de recompensa da nação naval do NPC. | — | `ouro` (débito em `aplicarCoresFalsas`), recompensa da nação do NPC (`definirRecompensaRumor`), `rumoresVisiveisPorJogador`/`preparacao.descartarCartaRumor` (`consumirRumorVisivel`), `testesPericia`/tracking de NPCs, `versao`. |
| `CASAMENTO` | 1 (`CARTA-RUMOR-11`) | `aplicarCasamento` | `6255`; método `6373-6380`; inline `3180-3184`, `3210-3211`, `3258-3261` (`executarVendaPorto`) | Registra efeito de turno no porto de `local` (`P01`/Nassau). Na venda do turno, bônus `bonus-ouro=2` por carga vendida, exceto mercadoria `excecao=madeira`; a carta permite que a venda ocorra mesmo após outra atividade de porto (`aplicaCasamento`). | — | `efeitosRumorTurnoPorJogador` (`EfeitoRumorAtivo` via `registrarEfeitoRumorTurno`, `6701-6705`), `ouro` (via venda), `resolucaoRumorPorJogador`; carta descartada após investigação bem-sucedida (não é `manter-visivel`). |
| `NAVIOS_BARATOS_E_REPAROS` | 1 (`CARTA-RUMOR-12`) | `aplicarNaviosBaratosEReparos` | `6256`; método `6512-6519`; inline `3868-3872`, `3943-3981`, `4039`, `4049-4094`, `4124-4143`, `4182` | Registra efeito de turno no porto de `local` (`P02`): reparo completo por `custo-reparo=2` ouros; fragata/galeão por `custo-navio=25`; modificação por `custo-modificacao=1`. | — | `efeitosRumorTurnoPorJogador`, `ouro`, `dano`, navio/modificações (`preparacao.substituirNavio`, `definirModificacoes`), `acaoPortoAtual`; JSON `efeitoRumor`. |
| `ALAN_MACCALL` | 1 (`CARTA-RUMOR-13`) | Case inline (sem método dedicado); helper `repararCanhaoAlanMacCall` | `6257-6259`; inline `4254-4256`; helper `6528-6541`; chamadas `2768`, `11787`, `11909`, `11936` | Carta mantida visível funciona como especialista: armas especiais custam 1 ouro (`RegrasEstaleiro.custoCompraArma(true)`); após batalha/ataque mercante/combate de tripulação repara 1 ponto de dano em `CANHOES` (se capitão não estiver morto). | — | `rumoresVisiveisPorJogador`, `ouro`/compra de arma, `dano` (`CANHOES`), `capitaesMortos`, `especialistasPorJogador` não é alterado por este código; `versao`. |
| `ABANDONADO` | 1 (`CARTA-RUMOR-15`) | Case inline; verificações inline | `6260-6262`; inline `1263-1266`, `4351-4356`, `4412-4415`, `4440-4445`, `4475-4478`, `4567-4570`, `5866-5884`, `5948-5949` | Carta mantida visível em `local=Z02` (Havana): entrada no porto sempre permitida (`validarMovimento`); recrutamento gratuito e sem teste de Liderança; obtenção de rumor gratuita (`RegrasRumor.custoObterRumor` = 0) e sem teste de Influência. | — | `rumoresVisiveisPorJogador`, `ouro` (sem débito), `tripulacaoAtual`/recrutamento (`recrutamentoPendente`), `acaoPortoAtual`, `RegrasRumor`; fluxo de limite de rumor ainda pode abrir `RUMOR_ESCOLHA_*`. |
| `VISITA_AO_MARQUES` | 1 (`CARTA-RUMOR-16`) | Case inline; verificações inline | `6263-6265`; inline `5429-5433`, `5471-5472`, `5867-5868`, `5884`, `5950-5951` | Carta mantida visível em porto francês: obtenção de rumor dispensa teste de Influência (mas o custo continua o de `RegrasRumor`, salvo outras gratuidades), e reivindicação de missão com requisito `INFLUENCIA` dispensa o teste. | — | `rumoresVisiveisPorJogador`, `testesPericia` (testes não executados), `ouro` (custo quando aplicável), estado de missão (`executarMissaoPorto`), JSON `efeitoRumor`. |
| `GRANDE_SUPRIMENTO` | 1 (`CARTA-RUMOR-17`) | `aplicarGrandeSuprimento` | `6266`; método `6382-6387`; inline `3519-3523`, `3541-3542` | Registra efeito de turno no porto de `local` (`P13`): compras normais de carga neste turno custam `custo-por-carta=1` ouro por carta. | — | `efeitosRumorTurnoPorJogador`, `ouro` (compra), `preparacao`/oferta de carga. |
| `MILHARES_DE_PRODUTOS` | 1 (`CARTA-RUMOR-18`) | `aplicarMilharesDeProdutos` | `6267`; método `6521-6526`; inline `3454-3459`, `3467`; `montarOfertaCompra` `3751-3769` | Registra efeito de turno: na próxima consulta de compra no porto de `local` (`P05`), a oferta tem `quantidade=5` cartas de carga e ignora a demanda do porto (`ignorarDemanda=true`). | — | `efeitosRumorTurnoPorJogador`, baralho/descarte de CARGA, `acaoPortoAtual` (oferta aberta); JSON `efeitoRumor`. |
| `UM_EMPREGADOR_DESESPERADO` | 1 (`CARTA-RUMOR-19`) | Case inline; gatilho `acionarUmEmpregadorDesesperado` | `6268-6269`; inline `5767`, `5771-5799`; validação em `Rumor.java:118-135` | Efeito no-op no dispatcher. A carta `CARTA-RUMOR-19` não tem `acao` nem `local` (somente `pericia=INFLUENCIA`, `revelar=true`, `recompensa-ouro=5`), então investigação direta é bloqueada como placeholder (`Rumor.motivoPlaceholder` retorna “ação de investigação ausente”). É disparada ao concluir uma missão: se houver rumor secreto com este código (e a missão não for `MATE_A_ESCORIA_PIRATA`), remove-o, descarta a carta, testa a perícia e, em sucesso, concede `recompensaOuro=5`. | — (gatilho após conclusão de missão, não usa `JanelaSuspensao`) | `rumoresSecretosPorJogador`, `preparacao.descartarCartaRumor`, `ouro`, `testesPericia`, eventos públicos/privados `RUMOR`; chamado dentro de `aplicarConclusaoMissao` (`5752-5768`). |
| `TESOURO_INDIANO` | 1 (`CARTA-RUMOR-20`) | `aplicarCombateTesouro(jogadorId, rumor, "Tesouro indiano")` | `6270`; método `6389-6405` (mesmo de `ILHA_DO_TESOURO`) | Mesmo fluxo de combate de tripulação de `ILHA_DO_TESOURO`, com nome “Tesouro indiano”, adversário `adversario-tripulacao=2` / `adversario-lideranca=1` e `recompensa-ouro=15`; recompensa automática também desativada (`6174-6176`). | Nenhuma janela própria; combate em `iniciarCombateTripulacao`. | Mesmos campos de `ILHA_DO_TESOURO`, com `ouro` de 15 na vitória. |
| `A_DAMA_DE_BRANCO` | 1 (`CARTA-RUMOR-21`) | `aplicarADamaDeBranco` (usa `reivindicarNavio`) | `6271`; método `6543-6556`; helper `6465-6492` | Reivindica uma `FRAGATA` (`NaviosIniciais.criarDoTipo`) com `CASCO` com 2 de dano e `MASTROS`, `CANHOES` e `CARGA` totalmente destruídos; transfere a tripulação atual limitada à capacidade do novo navio; redistribui modificações. | — | Navio (`preparacao.substituirNavio`), `dano`, `tripulacaoAtual`/`sincronizarDanoTripulacao`, modificações (`modificacoesDe`, `redistribuirModificacoesJogador`, `redistribuirModificacoesPendentes`, `definirModificacoes`), `ouro` não é alterado. |
| `O_ESTOQUE_PIRATA` | 1 (`CARTA-RUMOR-22`) | `aplicarOEstoquePirata` | `6272`; método `6558-6574`; inline `alvoElegivel` `10242-10244`; constante `NPC_ALERTA_PIRATA` em `108` | 15 ouros automáticos (`recompensaOuro` + `recompensaAutomaticaRumor`); cria (ou move, se já existir) o NPC `ALERTA-PIRATA` (`Alerta Pirata`, `CategoriaNpc.PIRATA`, `Nacao.DESCONHECIDA`, `TipoNavio.ESCUNA`, perícias 2/2/2/2) para a zona do porto de `local=P07`; ao movê-lo registra evento público `NPC_MOVIMENTO` e incrementa `versao`. | — | `npcsAtivos` (`inserirNpc`/`Npc.moverPara`), `npcPorId`, `versao`, `ouro` (automático); `alvoElegivel` retorna `true` incondicionalmente para `ALERTA-PIRATA` (qualquer jogador pode ser rastreado por ele, inclusive pirata). |
| `FILHA_TAGARELA` | 1 (`CARTA-RUMOR-23`) | `aplicarFilhaTagarela` (usa `entregarRumorDeEfeito`) | `6273`; método `6576-6619`; helpers `6621-6637` e `6639-6659` | Saca até `quantidade=3` cartas de rumor do baralho; se alguma for `NAVIO_FANTASMA`, oferece apenas essa carta; senão oferece todas as sacadas. Continuação descarta as não escolhidas e entrega a escolhida via `entregarRumorDeEfeito` (se `permiteOutroRumor`, fica visível; senão vai para segredo ou é descartada se o limite foi atingido). Baralho vazio retorna detalhe próprio. | `RUMOR_EFEITO_*` via `abrirEscolhaRumor` com IDs de cartas sacadas (ou somente `NAVIO_FANTASMA`) | Baralho/descarte de RUMOR (`preparacao.comprarCarta`/`descartarCartaRumor`), `rumoresSecretosPorJogador`, `rumoresVisiveisPorJogador`, `resolucaoRumorPorJogador`. |
| `DONALDO_DOZE_BOLSOS` | 1 (`CARTA-RUMOR-24`) | Case inline; fluxo inline em `executarVendaPorto` | `6274-6276`; inline `3221`, `3304-3310`, `3317-3337`, `3386-3396`; helper `3430-3443` | Carta mantida visível: em cada venda, executa teste de Influência (`RUMOR:<id>`); em sucesso concede `sucessos` ouros de bônus; em falha perde uma carga (se só restar uma, perde-a automaticamente; se houver mais de uma, escolhe qual perder). Não é consumida pelo efeito de venda. | `DONALDO_CARGA_*` em `3332-3335` quando há mais de uma carga restante | `rumoresVisiveisPorJogador`, `testesPericia`, `carga`/descarte de CARGA (`preparacao.descartarCartaCarga`), `ouro`, `escolhaPendente`/`donaldoOpcoes` no JSON da venda; carta permanece visível. |
| `NAVIO_FANTASMA` | 1 (`CARTA-RUMOR-25`) | Case inline; fluxo inline em `executarMovimento` | `6277-6279`; inline `1039-1064`, `1138-1149`; helpers `6714-6745` | Carta especial mantida visível (`manter-visivel=true`, `permite-outro-rumor=true`). Na primeira tentativa de mover para o mar da zona do porto de origem do capitão (`!destino.emPorto()` e `destino.zonaId().equals(zonaOrigem)`), consome a carta e testa `LIDERANCA`: sucesso continua o movimento; falha consome a ação e bloqueia o movimento. O JSON do movimento inclui `efeitoRumor`/`teste`/`sucesso`. | — (não há janela de decisão; o teste é automático no movimento) | `rumoresVisiveisPorJogador` (`consumirRumorVisivel`), `preparacao.descartarCartaRumor`, `testesPericia`, `turnoAtual` (consumo de ação na falha), `posicoesNavios` (movimento), `versao`; `Rumor` mostrado em `rumoresVisiveis`. |

### Pontos inline fora do dispatcher

As verificações abaixo não passam por `aplicarEfeitoRumor` e consultam o código/estado do rumor diretamente; são os pontos que a generalização das fases 2–3 deve manter como capacidades/hooks.

- **`CASAMENTO`** — `Partida.java:3180-3184`: `efeitoRumorAtivo(jogadorId, CASAMENTO)` + comparação do porto; permite vender mesmo se já houver atividade de porto (`if (acaoPortoAtual.possuiAtividade() && !aplicaCasamento)`); `Partida.java:3210-3211` lê `bonus-ouro` e `excecao`; `Partida.java:3258-3261` aplica o bônus por carga e acumula `bonusRumorTotal`; JSON em `Partida.java:3369` e detalhe em `:3400-3401`.
- **`MILHARES_DE_PRODUTOS`** — `Partida.java:3454-3459` consulta `efeitoRumorTurnoNoPorto` para definir tamanho da oferta (`quantidade`, padrão 5) e chamar `montarOfertaCompra(..., ignorarDemanda=true)`; `:3467` devolve `efeitoRumor` na consulta; `:3751-3769` é o `montarOfertaCompra` com `ignorarDemanda` (descarta cartas que coincidem com a demanda até completar o tamanho).
- **`GRANDE_SUPRIMENTO`** — `Partida.java:3519-3523`: `efeitoRumorAtivo` e comparação de porto; `:3541-3542` usa `custo-por-carta` (padrão 1) como preço unitário.
- **`NAVIOS_BARATOS_E_REPAROS`** — `Partida.java:3868-3872` (compra de navio; `custo-navio`, padrão `valorCompra`, só para `FRAGATA`/`GALEAO`); `:3922` JSON; `:3943-3981` (reparo parcial; `custo-reparo`, padrão `RegrasEstaleiro.CUSTO_REPARO_POR_PONTO`); `:4039` JSON; `:4049-4094` `executarReparoCompletoNaviosBaratos` (reparo completo por `custo-reparo`); `:4124-4143` (modificação; `custo-modificacao`); `:4182` JSON. O `portoEhDoEfeitoVisivel` não é usado aqui; usa `efeitoRumorTurnoNoPorto` (`6747-6753`).
- **`ALAN_MACCALL`** — `Partida.java:4254-4256`: `possuiEfeitoRumorVisivel(...)` ativa `RegrasEstaleiro.custoCompraArma(true)` (1 ouro); `:6528-6541` `repararCanhaoAlanMacCall` (checa carta visível e `capitaesMortos`, reduz 1 em `CANHOES`, mensagem privada); chamadas após ataque mercante em `:2768`, ao final de combate naval em `:11787`, em combate de tripulação avulso em `:11909` e entre jogadores em `:11936`.
- **`ABANDONADO`** — `Partida.java:1263-1266` `validarMovimento` (entrada sempre permitida; ignora bloqueio por recompensa/guerra); `:4351-4356` e `:4412-4415` em `executarRecrutamento` (sem teste, JSON `efeitoRumor`); `:4440-4445` e `:4475-4478` em `testarRecrutamento` (grava `abandonado` em `RecrutamentoPendente`); `:4567-4570` em `confirmarRecrutamento`; `:5866-5884` em `executarRumorPorto` (custo e teste); `:5948-5949` JSON.
- **`VISITA_AO_MARQUES`** — `Partida.java:5429-5433`: em `executarMissaoPorto`, se `requisito == INFLUENCIA`, porto francês e carta visível, dispensa `executarTestePericia`; `:5471-5472` JSON `efeitoRumor`. Em `executarRumorPorto`: `:5867-5868` calcula `visitaMarques` (porto francês + carta visível); `:5884` dispensa teste; `:5950-5951` JSON `efeitoRumor`.
- **`MUITAS_BRUXAS`** — `Partida.java:4352-4356`, `:4414-4415`, `:4441-4445`, `:4477-4478`, `:4569-4570` (recrutamento sem teste/free); `:5869-5884` (obter rumor com custo 0 via `RegrasRumor` e sem teste); `:5952-5953` JSON; `:6910-6946` (`executarEspecialistaPorto`: dispensa porto/local e contrata especialista gratuitamente; JSON `efeitoRumor`).
- **`CAVERNAS_COSTEIRAS`** — `Partida.java:908` (dispatch `ACAO_ENTERRAR_OURO`), `:2965-2974` (`executarEnterroOuroOuCavernas` desvia para cavernas se no mar, `ZONA_CARTAGENA` e carta visível), `:2976-3033` (`executarCavernasCosteiras`: valida `operacao` `DEPOSITAR`/`RECUPERAR`, quantidade, estoque; movimenta `ouroCavernasPorJogador` e `ouroEnterrado`; consome ação; emite evento `CAVERNAS_COSTEIRAS` e JSON `atividade=CAVERNAS_COSTEIRAS`).
- **`CORES_FALSAS`** — `Partida.java:6146-6152` valida `custo-ouro` antes da investigação; `:10388-10395` no `verificarRastreioNpcs` (NPC `NAVAL` + carta visível implica exigir `>= 2` sucessos em Rastrear); `:10414-10420` quando encontrado: `consumirRumorVisivel(...)`, incrementa recompensa da nação do NPC (`definirRecompensaRumor`) e registra evento público `RUMOR`.
- **`NOBRES_ESPANHOIS`** — `Partida.java:10407-10413` no `verificarRastreioNpcs`: NPC `NAVAL` + `ESPANHA` + carta visível => `consumirRumorVisivel` e `continue`, evitando o encontro; evento público `RUMOR`.
- **`DONALDO_DOZE_BOLSOS`** — `Partida.java:3221` obtém rumor visível; `:3304-3310` teste de Influência e bônus de `sucessos` ouros; `:3317-3337` falha e perda de carga (automática se restar 1; janela `DONALDO_CARGA_*` se houver mais); `:3386-3396` JSON (`testeDonaldo`, `bonusDonaldo`, `cargaPerdida`, `escolhaPendente`, `opcoes`); `:3430-3443` `perderCargaDonaldo`.
- **`NAVIO_FANTASMA`** — `Partida.java:1039-1064`: obtém rumor visível, compara zona de origem do capitão, consome a carta e testa Liderança; falha consome ação e retorna movimento bloqueado com `efeitoRumor`; `:1138-1149` sucesso acrescenta `efeitoRumor`/`teste`/`sucesso` ao JSON.
- **`O_ESTOQUE_PIRATA`** — `Partida.java:10242-10244` `alvoElegivel`: `NPC_ALERTA_PIRATA` é sempre elegível ao rastreio, independentemente de pirataria; além da criação/movimentação no próprio método `aplicarOEstoquePirata`.
- **`UM_EMPREGADOR_DESESPERADO`** — `Partida.java:5767` (`aplicarConclusaoMissao` chama `acionarUmEmpregadorDesesperado`); `:5771-5799`: ignora a missão `MATE_A_ESCORIA_PIRATA`; procura rumor secreto com este código, remove-o, descarta a carta, executa teste da perícia (padrão `INFLUENCIA`) e concede `recompensaOuro` em sucesso; registra evento/mensagem.
- **`MUITAS_BRUXAS` e limite de rumores em obtenção** — fluxo geral de `executarRumorPorto`/`finalizarObterRumorPorto` (`Partida.java:5854-6029`) trata `permiteOutroRumor` (vai para `rumoresVisiveisPorJogador`) e limite (`limiteRumores` em `1469-1473`, padrão 1, 2 com habilidade `DOIS_RUMORES_E_REPETIR_INFLUENCIA`), independentemente do código de efeito; não é exclusivo de RUMOR.
- **`MUITAS_BRUXAS` / `ABANDONADO` / `VISITA_AO_MARQUES` em custo de rumor** — `Partida.java:5870-5871` chama `RegrasRumor.custoObterRumor(abandonado, muitasBruxas, jogadorNaZona(ZONA_CURACAO))`; regra compartilhada em `RegrasRumor.java:11-13` e prevista em `aplicacao/previsao/PrevisaoRumor.java:11-13`.

### Janelas de decisão (`abrirJanelaSuspensao` / `JanelaSuspensao`) usadas por RUMOR

`abrirJanelaSuspensao(JanelaSuspensao, Runnable)` está em `Partida.java:8776-8798`; a janela guarda id, jogador, descrição, opções, dados selecionáveis, continuação e validador (`JanelaSuspensao.java:16-103`), gerando `DecisaoPendente` (`JanelaSuspensao.java:101-103`). As continuações de RUMOR são:

1. **`abrirEscolhaRumor` (genérica dos efeitos de RUMOR)** — `Partida.java:6284-6292`.
   - Id: `"RUMOR_EFEITO_" + proximoIdDecisao`.
   - Opções: fornecidas por cada efeito (`opcao-1`/`opcao-2` ou IDs de cartas).
   - Continuação: chama a função específica do efeito, depois `atualizarResolucaoRumor(jogadorId, rumor, detalhe)` (`6861-6878`) e, por `aposResolver`, `avancarTurnoSeSemAcoes` (`8085-8090`).
   - Retorno imediato: `ResultadoEfeitoRumor(true, "Escolha pendente: " + descricao)`.
   - Usos:
     - `O_COVARDE` — `6239-6242`; opções `metadado("opcao-1")`, `metadado("opcao-2")`; continuação `aplicarOoCovarde`.
     - `LAS_TRES_TORRES` — `6314-6319`; somente se recompensa `ESPANHA == 0`; opções `opcao-1`/`opcao-2`; continuação escolhe opção 1 ou 2.
     - `MUITAS_BRUXAS` — `6410-6433`; opções `opcao-1`/`opcao-2`; continuação aplica ouro/descarte ou mantém visível + `obterRumorDoBaralho`.
     - `O_NAVIO_DE_ESCRAVOS` — `6447-6453`; somente com recompensa `ESPANHA > 0`; opções `OPCAO_REIVINDICAR_NAVIO` e `opcao-2` (fallback `"15-ouros"`); continuação reivindica navio ou dá 15 ouros.
     - `FILHA_TAGARELA` — `6601-6619`; opções são IDs das cartas sacadas (ou apenas a carta `NAVIO_FANTASMA`, se presente); continuação descarta não escolhidas e entrega a escolhida.
2. **`DONALDO_CARGA_*`** — `Partida.java:3332-3335` (em `executarVendaPorto`): aberta quando o teste de Influência de `DONALDO_DOZE_BOLSOS` falha e há mais de uma carga restante. Opções = IDs das cargas restantes (`donaldoOpcoes`); continuação `perderCargaDonaldo(jogadorId, donaldo.id(), opcao)` (`3430-3443`); `aposResolver` = `avancarTurnoSeSemAcoes`. O JSON da venda marca `escolhaPendente=true` e `opcoes` (`3394-3396`).
3. **`RUMOR_ESCOLHA_*`** — limite de rumores secretos ao obter rumor:
   - Limite 1: `Partida.java:5980-5996`; opções `[atual.id(), novo.id()]`; continuação devolve ao baralho o rejeitado (`devolverCartaEmbaralhada`) e mantém o escolhido em segredo (`removerRumorSecreto`/`adicionarRumorSecreto`); `aposResolver` = `avancarTurnoSeSemAcoes`.
   - Limite > 1: `Partida.java:6006-6023`; opções = todos os rumores atuais + `novo`; continuação devolve o removido/novo conforme escolha.
   - Não é uma janela por código de efeito, mas faz parte do fluxo RUMOR e pode ser acionada depois de efeitos que compram rumor.
   - Observação: `obterRumorDoBaralho` (`6639-6659`) usado por `MUITAS_BRUXAS` **não** abre essa janela: apenas retorna `null` se o limite foi atingido. `LAS_TRES_TORRES` opção 2 (`6328-6341`) idem, e só compra se a lista secreta estiver vazia.
4. **`RUMOR_HABILIDADE_*`** — `Partida.java:5903-5923` em `executarRumorPorto`: da habilidade `DOIS_RUMORES_E_REPETIR_INFLUENCIA`, seleção de dados de Influência para repetir; opções `OPCAO_USAR_HABILIDADE`/`OPCAO_NAO_USAR` + `dadosSelecionaveis`; continuação pode repetir o teste e chama `finalizarObterRumorPorto`. Não é um efeito de carta, mas integra o fluxo de obtenção de rumor.
5. **`RUMOR_EFEITO_*` / efeito assíncrono e resolução** — `abrirEscolhaRumor` chama `atualizarResolucaoRumor` depois da continuação; `atualizarDestinoCartaRumor` (`6880-6889`) é chamado antes (ex.: `MUITAS_BRUXAS`) para atualizar `cartaMantida`/`cartaDescartada`, e `atualizarResolucaoRumor` lê o registro atual para preservar esses campos. Essa ordem é relevante para manter o JSON de `ResolucaoRumor` (`436-459`) igual.

### Regras inline e exceções observadas

- **Validação de custo de `CORES_FALSAS`:** em `validarRumorInvestigavel` (`Partida.java:6146-6152`), se `custo-ouro > 0` e o jogador não possui ouro suficiente, lança `RegraJogoException.OURO_INSUFICIENTE` com a mensagem `"Rumor <id> exige pagar <custo> ouros"`. O débito só acontece em `aplicarCoresFalsas` (`6502-6510`), chamado após o teste de investigação ter sucesso; em falha, `resolverInvestigacaoRumor` (`6182-6193`) descarta a carta e retorna sem aplicar o efeito (logo, sem débito). O custo de cada carta é 2 (`custo-ouro` no XML).
- **Exceções de recompensa automática (`recompensaAutomaticaRumor`):** `Partida.java:6174-6177` retorna `false` para `ILHA_DO_TESOURO` e `TESOURO_INDIANO`; nesses casos a recompensa (`recompensaOuro`) não é paga em `6196-6199`, e sim apenas dentro de `aplicarCombateTesouro` na vitória (`6397-6401`, `ouroRecebido`). Para todos os demais códigos, `recompensaAutomaticaRumor` é `true` e o valor de `DetalhesCarta.recompensaOuro` é creditado antes de `aplicarEfeitoRumor`.
- **`MUITAS_BRUXAS` mantendo a carta:** no resolvedor (`Partida.java:6195-6204`), `decisaoDeCarta` é `true` para `MUITAS_BRUXAS`, portanto a carta **não** é mantida visível nem descartada antes da janela; a decisão é registrada pela continuação em `aplicarMuitasBruxas` (`6414-6433`): opção 1 = 10 ouros + descarta (`atualizarDestinoCartaRumor(false, true)`), opção 2 = mantém a carta em `rumoresVisiveisPorJogador` (se ainda não houver uma visível do mesmo código) e chama `obterRumorDoBaralho` (`atualizarDestinoCartaRumor(true, false)`). A carta de `MUITAS_BRUXAS` (`CARTA-RUMOR-03`) tem `manter-visivel` ausente no XML; a visibilidade vem da opção 2.
- **Carta descartada antes da janela nos outros efeitos com escolha:** para `O_COVARDE`, `LAS_TRES_TORRES`, `O_NAVIO_DE_ESCRAVOS`, `FILHA_TAGARELA` (e demais códigos sem `manter-visivel`) o resolvedor descarta a carta antes de `aplicarEfeitoRumor` (`6206-6211`) e ainda assim abre a janela de escolha; as continuações podem conceder ouro/efeitos sem carta.
- **`UM_EMPREGADOR_DESESPERADO` bloqueado para investigação direta:** a carta `CARTA-RUMOR-19` não possui `local`/`acao`; `Rumor.motivoPlaceholder` (`Rumor.java:118-135`) retorna `"ação de investigação ausente"` e `validarRumorInvestigavel` (`6132-6135`) lança `EFEITO_PLACEHOLDER`. O efeito só é usado pelo gatilho posterior à missão em `acionarUmEmpregadorDesesperado` (`5771-5799`); a exceção de missão `MATE_A_ESCORIA_PIRATA` está em `5772`.
- **`NAVIO_FANTASMA` não tem `acao`/`local`:** também não é investigável pelo fluxo comum; é obtido como rumor visível (`permite-outro-rumor=true` / `manter-visivel=true`) e seu efeito é disparado no movimento (`1039-1064`). `consumirRumorVisivel` (que consome e descarta via `preparacao.descartarCartaRumor`) ocorre na primeira tentativa, antes do teste.
- **`LAS_TRES_TORRES` opção 2 e limites:** `aplicarLasTresTorresOpcao2` (`6328-6341`) só tenta obter rumor quando `rumoresSecretos(jogadorId).isEmpty()`, usando `preparacao.comprarCarta(TipoCarta.RUMOR)` e `adicionarRumorSecreto` diretamente; não verifica `permiteOutroRumor` nem `limiteRumores`. O fallback de texto/metadado da opção 2 de `O_NAVIO_DE_ESCRAVOS` é `"15-ouros"` (`6446`) e o valor de ouro de 15 está replicado em `receberQuinzeOurosRumor` (`6460-6463`) e no retorno de `aplicarONavioDeEscravos` (`6455-6457`).
- **`O_COVARDE` opção 2:** adiciona `+2` níveis de recompensa `INGLATERRA` (`6301-6303`, via `definirRecompensaRumor` com limite `LIMITE_RECOMPENSA_POR_NACAO`), embora o texto/metadado fale em “2 recompensas inglesas”; opção 1 saca até 4 cargas do baralho (`6297-6298`, `concederCargasDoBaralho`).
- **Ouro em continuações vs. `ouroRecebido`:** `abrirEscolhaRumor` retorna `ResultadoEfeitoRumor(true, ...)` sem `ouroRecebido`; continuações como `aplicarOoCovarde`, `aplicarMuitasBruxas`, `aplicarLasTresTorres*` e as escolhas de `O_NAVIO_DE_ESCRAVOS` concedem ouro com `concederOuroRumor`/`definirOuro`, mas não atualizam `ResolucaoRumor.ouroRecebido` (exceto `aplicarCombateTesouro`, que retorna `ouroRecebido`). Comportamento atual a preservar/discutir na Fase 3.
- **`POSTO_COMERCIAL_HOLANDES`, `PERDIDO_NO_MAR`, `NOBRES_ESPANHOIS`, `O_ESTOQUE_PIRATA`:** o ouro desses rumores vem de `recompensaOuro` + `recompensaAutomaticaRumor` (`6196-6199`), não do método específico (que apenas descreve o valor no detalhe ou manipula recompensa/reparos/carga). `POSTO_COMERCIAL_HOLANDES` usa `recompensa-carga` (`6355-6356`), repara todos os locais exceto `TRIPULACAO` (`6344-6354`) e aumenta `HOLANDA` (`6357-6358`).
- **`NOBRES_ESPANHOIS` e `CORES_FALSAS` nas buscas de NPC:** o rastreio de NPCs (`verificarRastreioNpcs`, `10356-10435`) usa `possuiEfeitoRumorVisivel`; `NOBRES_ESPANHOIS` só evita NPC `NAVAL` da nação `ESPANHA` (`10407-10409`) e é consumido; `CORES_FALSAS` exige 2 sucessos para qualquer `NAVAL` (`10388-10394`) e, ao ser encontrado, consome a carta e soma +1 na recompensa da nação do NPC (`10414-10420`).
- **`DONALDO_DOZE_BOLSOS` não é consumido:** o rumor visível é apenas consultado (`3221`, `3305`); falhas não descartam a carta, apenas carga(s); sucesso também não consome a carta. A perda automática quando há exatamente uma carga restante está em `3317-3327`; a janela só é aberta quando restam mais de uma (`3328-3336`).
- **`O_ESTOQUE_PIRATA`:** `zonaDoPorto(rumor.local())` (`6559`) e o NPC `ALERTA-PIRATA` são globais (`npcsAtivos`, `651`; `inserirNpc`); `alvoElegivel` retorna `true` incondicionalmente para ele (`10242-10244`), inclusive para jogadores piratas. A movimentação de NPC existente registra `NPC_MOVIMENTO` e incrementa `versao` (`6566-6570`).
- **`CAVERNAS_COSTEIRAS` afeta pontuação:** além de `ouroCavernasPorJogador` (`621`), altera `ouroEnterrado` (`620`) no depósito/recuperação (`3000`, `3014-3019`), estado compartilhado com a regra geral de ouro enterrado; a ação consome ação (`3021`) e não usa `JanelaSuspensao`.
- **`A_DAMA_DE_BRANCO` e `O_NAVIO_DE_ESCRAVOS` usam `reivindicarNavio`:** `Partida.java:6465-6492` redistribui/redistribui pendências de modificações, substitui o navio em `preparacao`, limpa danos, aplica danos informados (exceto `TRIPULACAO`) e transfere tripulação limitada ao novo navio. `A_DAMA_DE_BRANCO` passa `CASCO=2`, `MASTROS/CANHOES/CARGA=valorInicial` (`6543-6556`); `O_NAVIO_DE_ESCRAVOS` passa mapa vazio e `TipoNavio.GALEAO`.
- **`RUMOR_TESTE` e `RUMOR_PADRAO`:** ambos constam na allow-list (`6157`) e no switch como no-op (`6235`); nenhum dos dois tem carta confirmada no XML oficial. `RUMOR_TESTE` tem carta apenas na fixture de teste; `RUMOR_PADRAO` é usado em fixtures/JSONs de teste.

### Exceções, placeholders e códigos de teste

- **Placeholder para investigação:** `validarRumorInvestigavel` (`Partida.java:6130-6153`) verifica, nesta ordem:
  1. `Rumor.efeitoProvisorioAplicavel()` (falso ⇒ `EFEITO_PLACEHOLDER` com `motivoPlaceholder`);
  2. `Partida.efeitoRumorImplementado(rumor.efeitoCodigo())` (falso ⇒ `EFEITO_NAO_IMPLEMENTADO`);
  3. ação esperada (`Rumor.acao() != acaoEsperada` ⇒ `RUMOR_ACAO_INVALIDA`);
  4. custo de `CORES_FALSAS` (item anterior).
- **Dados mínimos por efeito:** `Rumor.dadosMinimosDoEfeitoPresentes` (`Rumor.java:137-157`) exige:
  - `O_COVARDE`, `LAS_TRES_TORRES`, `MUITAS_BRUXAS`: `opcao-1` e `opcao-2` não vazios;
  - `POSTO_COMERCIAL_HOLANDES`: `recompensaOuro > 0` e `recompensa-carga > 0`;
  - `PERDIDO_NO_MAR`, `O_ESTOQUE_PIRATA`: `recompensaOuro > 0`;
  - `CASAMENTO`: `bonus-ouro > 0`;
  - `GRANDE_SUPRIMENTO`: `custo-por-carta > 0`;
  - `ILHA_DO_TESOURO`, `O_NAVIO_DE_ESCRAVOS`, `TESOURO_INDIANO`: `adversario-tripulacao > 0` e `adversario-lideranca > 0`;
  - `CORES_FALSAS`: `custo-ouro > 0`;
  - `NAVIOS_BARATOS_E_REPAROS`: `custo-reparo`, `custo-navio` e `custo-modificacao` > 0;
  - `MILHARES_DE_PRODUTOS`, `FILHA_TAGARELA`: `quantidade > 0`;
  - demais: `true`.
- **Códigos com bloqueio natural por falta de `acao`/`local`:** `CARTA-RUMOR-19` (`UM_EMPREGADOR_DESESPERADO`) e `CARTA-RUMOR-25` (`NAVIO_FANTASMA`) não têm `acao`/`local` no XML; `CARTA-RUMOR-19` tem `pericia=INFLUENCIA`, `revelar=true`, `recompensa-ouro=5`; `CARTA-RUMOR-25` tem `manter-visivel=true`, `permite-outro-rumor=true`. Consequências: não podem ser investigados pelo fluxo comum; `RUMOR-19` é disparado no contexto de missão (`5771-5799`), `RUMOR-25` é obtido como rumor visível via `permiteOutroRumor` e disparado no movimento. `RumorTest` cobre explicitamente o bloqueio de `CARTA-RUMOR-19` por placeholder (`RumorTest.java:318-325`).
- **`RUMOR_PADRAO` / `RUMOR_TESTE`:** não há `case` de efeito real; ambos retornam `ResultadoEfeitoRumor(false, "")` (`6235`). A allow-list os inclui para permitir fixtures/testes e manter `efeitoRumorImplementado` compatível com 26 códigos. Não confundir com os 24 códigos de cartas oficiais.
- **`Rumor` como dados de instância:** `Rumor.detalhes()` retorna o `DetalhesCarta` da carta; `Rumor.paraJson()` (`Rumor.java:159-204`) publica `placeholder`, `efeitoResolvido`, `efeitoConfirmado`, `dadosProvisorios`, `recompensaOuro`, `revelarAoInvestigar`, `manterVisivel`, `permiteOutroRumor`, `local`, `acao`, `pericia`, `efeitoCodigo`, `motivoPlaceholder` e `opcoes` (`opcao1`/`opcao2`). Os nomes dessas chaves não devem mudar nas fases 2–3.

### Consumidores externos de `efeitoRumorImplementado` e observações para as fases 2–3

**Consumidores de `Partida.efeitoRumorImplementado` (varredura em todo o repositório em 2026-12-26):**

- Internos: `Partida.java:6137` (validação de investigação).
- Testes de `mermar-core`:
  - `mermar-core/src/test/java/com/dsg/nexusmod/mermar/dominio/RumorEfeitosTest.java:280` (todas as 25 cartas oficiais precisam retornar `true`), `:283` (`"EFEITO_INEXISTENTE"` precisa retornar `false`); teste `catalogoTemTodosOsEfeitosDeRumorImplementados` em `:274-284`.
  - `mermar-core/src/test/java/com/dsg/nexusmod/mermar/dominio/RumorTest.java:329` (todo rumor oficial precisa retornar `true`), `:331` (`"EFEITO_INEXISTENTE"` → `false`); teste `rumorOficialComMetadadoAusenteFicaBloqueadoEInventarioDeEfeitosCobreOCatalogo` em `:317-332`.
- **Divergência com o contexto:** `00-contexto-arquitetura.md` cita `Preparacao.java` linha 1095 e `CartasCatalogo.java` linha 250 como consumidores de `efeitoRumorImplementado`; no código atual esses pontos chamam **`Partida.efeitoGloriaImplementado`**:
  - `Preparacao.java:1094-1095` está dentro do ramo `carta.tipo() == TipoCarta.GLORIA` (`1084-1101`);
  - `plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/CartasCatalogo.java:250` está em `atributosGloria` (`235-271`), não em `atributosRumor` (`290-313`).
  - Não há consumidor de `efeitoRumorImplementado` em `plugin-mermar/src/main/java`; apenas testes do plugin que usam `"efeitoCodigo"="RUMOR_PADRAO"` em JSONs simulados (`TelaObterRumorTest.java:45`, `MermarTelaControllerTest.java:401`, `TelaResolucaoRumorTest.java:43`). Ainda assim, preservar `efeitoRumorImplementado` como fachada estática evita quebrar testes e eventual código externo que venha a usá-lo (risco registrado em `00-contexto-arquitetura.md`).

**Consumidores indiretos de campos/JSON de RUMOR:**

- `plugin-mermar`: `TelaObterRumor.java:214` consome `efeitoRumor`; `TelaObterRumor.java:225` consome `escolhaPendente`; `TelaResolucaoRumor.java:304` consome `efeitoCodigo`; `:509-519` consome `cartaMantida`, `cartaDescartada`, `gloriaGanha`, `cartaGloriaConcedida`, `ouroRecebido`, `efeitoDetalhe`, `escolhaPendente`; `TelaResolucaoRumor.java:280-316` usa metadados `recompensa-carga` e `opcao-1`/`opcao-2` da carta e a chave `efeitoCodigo`.
- `Partida.estadoPrivado`/visão: `rumoresVisiveis` (`Partida.java:9339-9343`), `resolucaoRumor` (`9344-9347`), `rumoresVisiveisJson` (`9390-9401`); `Partida.rumoresVisiveisDe` (`13889-13892`), `rumoresSecretosDe` (`13879-13882`), `rumorDe` (`13874-13877`).

**Observações úteis para as fases 2–3 (capacidades/contexto provável, estado a expor):**

- **Capacidades/hooks necessários para `EfeitoRumor`:**
  - leitura de `Rumor`/`DetalhesCarta` e parâmetros (`metadado`/`parametroInteiro`), incluindo `recompensaOuro`, `local`, `acao`, `pericia`, flags de visibilidade;
  - ouro (`ouroDe`, `definirOuro`, `concederOuroRumor`), recompensas por nação (`recompensaDe`/`definirRecompensaRumor`, com `LIMITE_RECOMPENSA_POR_NACAO` e `versao++`);
  - cartas de rumor/carga (`preparacao.comprarCarta`, `descartarCartaRumor`, `devolverCartaEmbaralhada`, `comprarCartaCarga`, contagem de cartas restantes);
  - listas/consultas de rumor (`rumoresSecretosPorJogador`, `rumoresVisiveisPorJogador`, `adicionarRumorSecreto`, `removerRumorSecreto`, `possuiEfeitoRumorVisivel`, `rumorVisivelPorEfeito`, `consumirRumorVisivel`, `portoEhDoEfeitoVisivel`);
  - efeitos de turno (`registrarEfeitoRumorTurno`, `efeitoRumorAtivo`, `efeitoRumorTurnoNoPorto`; limpeza em `encerrarTurnoAtual`, `Partida.java:8102`);
  - decisões/janelas: abstração de `abrirEscolhaRumor`/`JanelaSuspensao` (`Partida.java:6284-6292`), com continuação que atualiza `resolucaoRumorPorJogador` (`atualizarResolucaoRumor`, `atualizarDestinoCartaRumor`) e chama `avancarTurnoSeSemAcoes`;
  - para `ILHA_DO_TESOURO`, `TESOURO_INDIANO` e `O_NAVIO_DE_ESCRAVOS`: serviço de combate de tripulação (`iniciarCombateTripulacao`, `10529-10568`) e leitura de `capitaoMorto`; atenção às consequências do combate (`concederGloriaCombate`, `processarMorteJogador`, `concluirMissaoPorCombateTripulacao`, `repararCanhaoAlanMacCall`).
- **Capacidades passivas usadas fora do dispatcher (possível `EfeitoTurno`/consultas de capacidade):**
  - venda: `CASAMENTO` (bônus por carga, exceção e permissão da venda como primeira atividade) e `DONALDO_DOZE_BOLSOS` (teste de Influência, bônus, perda de carga, janela `DONALDO_CARGA_*`);
  - compra: `GRANDE_SUPRIMENTO` (preço unitário 1) e `MILHARES_DE_PRODUTOS` (tamanho 5 e `ignorarDemanda`);
  - estaleiro: `NAVIOS_BARATOS_E_REPAROS` (reparo completo, navio, modificação) e `ALAN_MACCALL` (arma por 1 ouro, reparo de canhão após combate/batalha);
  - porto/recrutamento/rumor/missão: `ABANDONADO` (entrada, recrutamento gratuito, rumor gratuito), `VISITA_AO_MARQUES` (testes de Influência em porto francês para rumor/missão), `MUITAS_BRUXAS` (recrutamento e especialista sem teste/custo, rumor grátis e sem teste);
  - mar/movimento: `NAVIO_FANTASMA` (teste de Liderança ao mover para zona de origem), `CAVERNAS_COSTEIRAS` (depósito/retirada no mar de Cartagena), `CORES_FALSAS`/`NOBRES_ESPANHOIS` no rastreio de NPCs, `O_ESTOQUE_PIRATA` (`alvoElegivel`);
  - missão: `UM_EMPREGADOR_DESESPERADO` após conclusão (`acionarUmEmpregadorDesesperado`, `5771-5799`).
- **Estado que precisa continuar em `Partida` e ser exposto pelo contexto:**
  - campos de RUMOR: `rumoresSecretosPorJogador` (`Partida.java:635`), `rumoresVisiveisPorJogador` (`637`), `efeitosRumorTurnoPorJogador` (`638`), `resolucaoRumorPorJogador` (`639`), `ouroCavernasPorJogador` (`621`), `ouroEnterrado` (`620`);
  - demais estado mutado: `ouro`, `carga`, `testesPericia`, `turnoAtual`, `acaoPortoAtual`, `especialistasPorJogador` (`648`), `npcsAtivos` (`651`), `capitaesMortos` (`697`), `registrosGloria` (`649`), `missoes`, recompensas do `tabuleiro` (`664`), `versao` (`688`);
  - visão/JSON: `ResolucaoRumor` (`436-459`), `Rumor.paraJson()` (`Rumor.java:159-204`), chaves `efeitoRumor`, `teste`, `sucesso`, `bonusRumor`, `bonusDonaldo`, `cargaPerdida`, `escolhaPendente`, `opcoes`, `efeitoCodigo`, `efeitoDetalhe`, `cartaMantida`, `cartaDescartada`, `ouroRecebido`.
- **Cuidados de migração identificados:**
  - manter `resolverInvestigacaoRumor` decidindo antes do dispatcher: remoção do rumor secreto, descarte/visibilidade, `recompensaAutomaticaRumor`, glória por `RUMOR_VERDADEIRO`, cálculo de `ResultadoInvestigacao`/`ResolucaoRumor`; o efeito não deve duplicar essas regras;
  - preservar a ordem `atualizarDestinoCartaRumor` → `atualizarResolucaoRumor` nas continuações e o `aposResolver` `avancarTurnoSeSemAcoes`;
  - `iniciarCombateTripulacao` não é trivialmente “puro”: altera tripulação, glória, missões e morte; validar com os testes de caracterização de `ILHA_DO_TESOURO`, `TESOURO_INDIANO`, `O_NAVIO_DE_ESCRAVOS`;
  - testes de caracterização a manter verdes: `RumorEfeitosTest` cobre os códigos por carta (`carta01`…`carta25`, incluindo `carta23FilhaTagarelaObrigaManterNavioFantasma`, `carta24...` e `carta25...`); `RumorTest` cobre obtenção/limite/investigação/placeholder e catálogo (`RumorTest.java:46-444`); `InvestigacaoRumorTest` cobre campos de resolução/sucesso/falha/local/ação; testes do plugin `TelaObterRumorTest`, `TelaResolucaoRumorTest` e `MermarTelaControllerTest` dependem dos JSONs de rumor.

### Lista final de conferência (allow-list `Partida.efeitoRumorImplementado`)

Todos os códigos de `Partida.java:6157-6169` conferidos (26 códigos = 24 de catálogo + 2 extras) e cobertos na tabela:

- [x] `RUMOR_PADRAO` — 0 cartas no XML; no-op (`6235`)
- [x] `RUMOR_TESTE` — 0 cartas no XML oficial (fixture apenas); no-op (`6235`)
- [x] `O_COVARDE` — 1 carta (`CARTA-RUMOR-01`)
- [x] `ILHA_DO_TESOURO` — 1 carta (`CARTA-RUMOR-02`)
- [x] `MUITAS_BRUXAS` — 1 carta (`CARTA-RUMOR-03`)
- [x] `O_NAVIO_DE_ESCRAVOS` — 1 carta (`CARTA-RUMOR-04`)
- [x] `POSTO_COMERCIAL_HOLANDES` — 1 carta (`CARTA-RUMOR-05`)
- [x] `LAS_TRES_TORRES` — 1 carta (`CARTA-RUMOR-06`)
- [x] `CAVERNAS_COSTEIRAS` — 1 carta (`CARTA-RUMOR-07`)
- [x] `PERDIDO_NO_MAR` — 1 carta (`CARTA-RUMOR-08`)
- [x] `NOBRES_ESPANHOIS` — 1 carta (`CARTA-RUMOR-09`)
- [x] `CORES_FALSAS` — 2 cartas (`CARTA-RUMOR-10`, `CARTA-RUMOR-14`)
- [x] `CASAMENTO` — 1 carta (`CARTA-RUMOR-11`)
- [x] `NAVIOS_BARATOS_E_REPAROS` — 1 carta (`CARTA-RUMOR-12`)
- [x] `ALAN_MACCALL` — 1 carta (`CARTA-RUMOR-13`)
- [x] `ABANDONADO` — 1 carta (`CARTA-RUMOR-15`)
- [x] `VISITA_AO_MARQUES` — 1 carta (`CARTA-RUMOR-16`)
- [x] `GRANDE_SUPRIMENTO` — 1 carta (`CARTA-RUMOR-17`)
- [x] `MILHARES_DE_PRODUTOS` — 1 carta (`CARTA-RUMOR-18`)
- [x] `UM_EMPREGADOR_DESESPERADO` — 1 carta (`CARTA-RUMOR-19`)
- [x] `TESOURO_INDIANO` — 1 carta (`CARTA-RUMOR-20`)
- [x] `A_DAMA_DE_BRANCO` — 1 carta (`CARTA-RUMOR-21`)
- [x] `O_ESTOQUE_PIRATA` — 1 carta (`CARTA-RUMOR-22`)
- [x] `FILHA_TAGARELA` — 1 carta (`CARTA-RUMOR-23`)
- [x] `DONALDO_DOZE_BOLSOS` — 1 carta (`CARTA-RUMOR-24`)
- [x] `NAVIO_FANTASMA` — 1 carta (`CARTA-RUMOR-25`)

**Conferência de contagem:** 25 cartas na família RUMOR (24 códigos distintos; `CORES_FALSAS` duplicado em 10 e 14) + `RUMOR_PADRAO` + `RUMOR_TESTE` = **26 códigos na allow-list**; todos os 25 códigos de cartas do XML estão na allow-list e todos os 26 da allow-list estão enumerados acima.

---

## Família GLORIA

> Inventário da subtarefa 1.3 (data: 2026-12-26). Pesquisa somente leitura em
> `plugin-mermar`; nenhum arquivo de produção ou teste foi alterado.
> Base numérica: **70 cartas / 45 códigos no XML**, sendo **37 códigos
> implementados em `Partida` (54 cartas)** e **8 códigos de especialista
> (16 cartas)** fora do fluxo de uso de carta de glória.

### 1. Fonte de verdade e fluxo de entrada

- **Catálogo XML:** `mermar-core/src/main/resources/mermar/catalogos/cartas.xml:421`
  declara `<familia tipo="GLORIA" quantidade-oficial="70" data-placeholder="false">`;
  os 70 `<item>` estão em `:423`–`:960`. Cada item possui `detalhes` com
  `efeito="..."`, `efeito-confirmado="true"`, `janelas="..."` (e, para
  especialistas, também `especialista="..." local="..."`). O XML tem 54 itens
  de efeito (`CARTA-GLORIA-01`..`54`) e 16 itens de especialista
  (`CARTA-GLORIA-55`..`70`).
- **Constantes de código:** `EfeitoCarta.java:14`–`:50` contém exatamente os 37
  códigos implementados (de `NAVEGAR_PERFEITAMENTE` a `ELE_FOI_POR_ALI`);
  `:51`–`:58` contém exatamente os 8 códigos de especialista
  (`COMISSARIO_DE_BORDO` a `CAPITAO_ATIRADOR`). Todos os 45 estão no XML.
- **Wrapper de carta:** `Gloria.java:10`–`:142` (`efeitoCodigo()` em `:44`,
  `podeSerUsadaEm(ContextoUso)` em `:80`–`:86`, `efeitoProvisorioAplicavel()`
  em `:93`–`:95`, `motivoPlaceholder()` em `:98`–`:109`). O
  `motivoPlaceholder()` rejeita cartas com `detalhes.especialista() != null`
  (`:99`–`:101`: "carta de especialista deve ser contratada em ação de
  porto") e cartas sem janela (`:105`–`:107`).
- **Janelas de uso (`ContextoUso`):** `ContextoUso.java:4`–`:6` define
  `FORA_COMBATE`, `COMBATE_NAVAL`, `COMBATE_TRIPULACAO`, `ATAQUE_MERCANTE`.
  O campo `Partida.contextoUso` nasce em `FORA_COMBATE` (`Partida.java:686`),
  é alterado internamente em `:10549`, `:10589` e `:11651`
  (`COMBATE_TRIPULACAO`), `:10641` (`COMBATE_NAVAL`) e `:11790`
  (`FORA_COMBATE`), e pode ser definido pelo setter público
  `definirContextoUso` (`:13908`–`:13911`; usado por testes e UI).
- **Allow-list:** `Partida.efeitoGloriaImplementado(String)` em
  `Partida.java:7093`–`:7111` lista os 37 códigos. Não contém os 8 códigos de
  especialista.
- **Dispatcher:** `Partida.aplicarEfeitoGloria(...)` em
  `Partida.java:7113`–`:7155`; o `switch` de 37 casos está em `:7115`–`:7151`
  e o `default` lança `EFEITO_NAO_IMPLEMENTADO` em `:7152`–`:7154`.
  Allow-list e dispatcher cobrem o mesmo conjunto (verificado também por
  comparação mecânica; ver §9).
- **Entrada principal de uso:** `executarUsoCartaGloria` em
  `Partida.java:7017`–`:7091`. Valida:
  - mão acima de `limiteMaoGloria` (`LIMITE_MAO_GLORIA = 4`, `:64`; método
    `:1452`–`:1468`): `:7030`–`:7034`;
  - posse da carta: `:7036`–`:7045`;
  - `gloria.efeitoProvisorioAplicavel()`: `:7047`–`:7052`;
  - `gloria.podeSerUsadaEm(contextoUso)`: `:7053`–`:7057`;
  - `efeitoGloriaImplementado(codigo)`: `:7058`–`:7061`;
  - executa `aplicarEfeitoGloria` em `:7062`;
  - trata `manterCarta` e `devolverCartaAoBaralho` (`:7063`–`:7073`):
    remove da mão e descarta, mantém, ou devolve embaralhada ao baralho;
  - registra `resolucaoGloriaPorJogador` (`:7074`, método `:8060`–`:8065`),
    acumula `usosGloria` (`:7075`), monta `ResultadoAcao` com `carta`,
    `efeito`, `detalhe`, extras e `ouro` (`:7076`–`:7084`).
- **Gate de turno:** `Partida.java:897`–`:899`: em turnos, a ação
  `ACAO_USAR_CARTA_GLORIA` só é isentada de `exigirTurnoDe` quando
  `contextoUso != FORA_COMBATE`; ainda assim a ação é marcada como executada
  em `:920`–`:922` quando `!acaoLivre`.
- **Destino das cartas:** `Preparacao` mantém mão/baralho/descarte de glória
  (`Preparacao.java:113`, `:1297`–`:1308`, `:1435`–`:1545`); os efeitos usam
  `preparacao.cartasGloria`, `removerCartaGloria`, `descartarCartaGloria`,
  `comprarCarta(TipoCarta.GLORIA)`, `embaralharDescarteGloria` e
  `devolverCartaEmbaralhada`.

### 2. Tabela dos 37 códigos implementados em `Partida`

A coluna **Linhas em Partida.java** traz `linha do caso no dispatcher; faixa do
método`. A coluna **Janelas de decisão** separa a janela de uso declarada no
XML (`Uso`) das janelas de decisão abertas em runtime (`Decisão`).

| Código | Nº cartas no XML | Método atual | Linhas em Partida.java | Comportamento resumido | Janelas de decisão | Campos/estado tocados |
|---|---:|---|---|---|---|---|
| `APRENDIZ_ADEPTO` | 1 | `aplicarAprendizAdepto` | 7115; 7369–7395 | Busca o último `UsoGloria` de outro jogador (`:7371`–`:7376`); rejeita se não houver, se for `APRENDIZ_ADEPTO` ou carta de especialista (`:7378`–`:7385`); repete via `aplicarEfeitoGloria` recursivo (`:7387`) e propaga `escolhaPendente` (`:7393`–`:7394`); extra `cartaRepetida`, `efeitoRepetido`, `detalheRepetido`. | Uso: 4 janelas; Decisão: herda a janela do efeito repetido (`GLORIA_EFEITO_n` etc.) | `usosGloria` (leitura); estado tocado pelo efeito repetido; `resolucaoGloriaPorJogador` e `usosGloria` no fluxo externo (`:7074`–`:7075`); descarte da carta externa em `:7064`–`:7073`. Observação: o wrapper não copia `manterCarta`/`devolverCartaAoBaralho` do resultado repetido. |
| `SOBREVIVENTE` | 1 | `aplicarSobrevivente` | 7116; 7397–7402 | Adiciona o jogador a `sobreviventesProtegidos`. Consumido em `processarMorteJogador` (`:12047`–`:12056`): remove a proteção, conserva o capitão com tripulação mínima 1 e registra evento `GLORIA`. | Uso: `FORA_COMBATE`; Decisão: — | `sobreviventesProtegidos` (`:642`), `tripulacaoAtual`, `danos` (sincronização), eventos/mensagens, `versao`. |
| `ACUMULAR_EM_QUALQUER_PORTO` | 1 | `aplicarAcumularQualquerPorto` | 7117; 7404–7414 | Exige estar em porto (`:7405`–`:7408`, lança `ACAO_PORTO_INVALIDA`); adiciona a `acumularOuroQualquerPorto`. Pode enterrar ouro em qualquer porto enquanto a flag existir (`podeEnterrarOuroNoPorto`, `:1588`); a flag é removida ao enterrar (`executarEnterroOuro`, `:3061`). | Uso: `FORA_COMBATE`; Decisão: — | `acumularOuroQualquerPorto` (`:643`), `posicoesNavios`. |
| `CONTRABANDO` | 1 | `aplicarContrabando` | 7118; 7416–7432 | Teste de `INFLUENCIA` (`CARTA_GLORIA`). Sucesso guarda `teste.sucessos()` em `bonusContrabandoPorJogador` (na venda rende `2 * sucessos * vendidas` em `executarVendaPorto`, `:3299`–`:3303`). Falha descarta carga aleatória (`descartarCargaAleatoria`, `:7999`). | Uso: `FORA_COMBATE`; Decisão: — | `bonusContrabandoPorJogador` (`:644`), `testesPericia`, `carga` e `preparacao` (descarte de carga em falha). |
| `MOTIM` | 2 | `aplicarMotim` | 7119; 7434–7450 | Teste de `LIDERANCA`. Sucesso sem pagamento. Falha com >= 10 ouros paga 10; falha sem 10 chama `processarMorteJogador(jogadorId, null, false, false)` (`:7448`; pode consumir `SOBREVIVENTE`). | Uso: `FORA_COMBATE`; Decisão: — | `ouro`, `testesPericia`, fluxo de morte (`capitaesMortos`, `sucessoesPendentes`, etc.), `sobreviventesProtegidos` indiretamente. |
| `EXPLORACAO_HABIL` | 2 | `aplicarExploracaoHabil` | 7120; 7452–7464 | Adiciona a `exploracaoHabilAtiva` (sem leitura em nenhum ponto — flag morta); teste de `RASTREAR` (`CARTA_GLORIA`); converte falha em sucesso substituindo o último `TestePericia` por `forcarSucessoUltimoTeste` (`:8032`). | Uso: `FORA_COMBATE`; Decisão: — | `exploracaoHabilAtiva` (`:645`), `testesPericia`. |
| `FALSAS_ACUSACOES` | 1 | `aplicarFalsasAcusacoes` | 7121; 7466–7503 | Exige porto e tabuleiro (`:7468`–`:7471`); teste de `INFLUENCIA`. Falha não faz nada. Sucesso escolhe o primeiro outro jogador pirata no mar (`:7480`–`:7487`) e adiciona 1 recompensa da nação do porto (fallback `INGLATERRA`) ao alvo, motivo `GLORIA_FALSAS_ACUSACOES` (`:7497`). | Uso: `FORA_COMBATE`; Decisão: — | `recompensas` (`tabuleiro`), `testesPericia`, `posicoesNavios`. |
| `TRAMAR` | 1 | `aplicarTramar` | 7122; 7505–7544 | Exige outro jogador no mar (`outroJogadorNoMar`, `:7967`); escolhe a primeira nação em que o jogador tem recompensa. Teste de `INFLUENCIA`; falha não transfere. Sucesso: se alvo não é pirata, alvo resiste com `INFLUENCIA` (`CARTA_GLORIA_RESISTENCIA`, `:7528`–`:7536`); se resistir, nada; senão remove 1 recompensa do jogador e adiciona 1 ao alvo (`GLORIA_TRAMAR`, `:7538`–`:7539`). | Uso: `FORA_COMBATE`; Decisão: — | `recompensas`, `testesPericia`, `posicoesNavios`. |
| `O_AZARADO` | 1 | `aplicarOAZarado` | 7123; 7546–7576 | Escolhe o primeiro outro jogador com especialista (`:7548`–`:7554`); sorteia um especialista (`:7559`–`:7561`); alvo testa `LIDERANCA` (`:7562`). Sucesso resiste; falha remove o especialista sorteado de `especialistasPorJogador` (`:7571`–`:7572`). | Uso: `FORA_COMBATE`; Decisão: — | `especialistasPorJogador` (`:648`), `testesPericia`, `aleatoriedade`. |
| `TRAIDO` | 1 | `aplicarTraido` | 7124; 7578–7601 | Exige `ehPirata(jogadorId)` (`:7579`–`:7582`); teste de `LIDERANCA`. Sucesso nada; falha com >= 5 ouros paga 5; sem 5 encerra o turno atual, se for do jogador (`:7595`–`:7597`). | Uso: `FORA_COMBATE`; Decisão: — | `ouro`, `turnoAtual` (ações/estado), `testesPericia`. |
| `NEBLINA` | 2 | `aplicarNeblina` | 7125; 7603–7608 | Adiciona o jogador a `neblinaCombateAtiva` (sem leitura em nenhum ponto — flag morta) e devolve `contexto`/`neblinaAtiva` no extra. | Uso XML: `COMBATE_NAVAL,ATAQUE_MERCANTE`; Decisão: — | `neblinaCombateAtiva` (`:646`), `contextoUso` (leitura). |
| `ESCOLTA` | 2 | `aplicarEscolta` | 7126; 7610–7635 | Exige não ser pirata (`ehPirata`, `:7611`–`:7614`), 5 ouros (`:7615`–`:7618`) e um NPC `CategoriaNpc.NAVAL` (`:7619`–`:7625`). Paga 5, move o primeiro navio naval para a zona do jogador (ou a própria zona do NPC se não houver posição; `:7626`–`:7629`). | Uso: `FORA_COMBATE,COMBATE_NAVAL`; Decisão: — | `ouro`, `npcsAtivos` (movimento do NPC), `posicoesNavios`. |
| `REPAROS_EMERGENCIAIS` | 1 | `aplicarReparosEmergenciais` | 7127; 7637–7653 | Cancela o primeiro `ImpactoPendente` de `impactosPendentesCombate` cujo alvo é o jogador e cujo local não é `TRIPULACAO` (`:7639`–`:7643`); se nenhum cancelado, repara 1 dano via `repararDanosJogador` (`:7647`–`:7649`, ordem `CASCO`, `CARGA`, `MASTROS`, `CANHOES`, `TRIPULACAO`). Também participa da janela inline de ícones no ataque mercante (§3.1), onde pode cancelar ícone de qualquer `LocalImpacto`. | Uso: `COMBATE_NAVAL,ATAQUE_MERCANTE`; Decisão: `MERCANTE_GLORIA_ICONES_n` (inline, ataque mercante) | `impactosPendentesCombate`, `danos`/`tripulacaoAtual` (reparo), `ataqueMercante.impactosCancelados` (modo inline). |
| `BRINDEM_RAPAZES` | 1 | `aplicarBrindemRapazes` | 7128; 7655–7682 | Escolhe o primeiro outro jogador (`outroJogador`, `:7980`); alvo testa `LIDERANCA`. Sucesso nada. Falha zera tripulação do alvo (`definirTripulacaoAtual(alvo, 0)` + sincronização de dano) e descarta uma carta de glória aleatória da mão do alvo (`preparacao.removerCartaGloria` + `descartarCartaGloria`, `:7674`–`:7678`). | Uso: `FORA_COMBATE`; Decisão: — | `tripulacaoAtual`, `danos`, `preparacao` (mão/descarte de glória), `cartasGloriaParaRecolherPorJogador` (via descarte), `testesPericia`. |
| `PRESA_FACIL` | 2 | `aplicarPresaFacil` | 7129; 7684–7694 | Conta `totalRecompensas` (`:7989`) e rola `min(5, recompensas)` dados; devolve `dadosRolados`, `sucessos` e `impactosIgnorados` no extra. Não altera estado nem cancela impactos nesta implementação. | Uso: `ATAQUE_MERCANTE`; Decisão: — | Nenhum (lê `recompensas` e `dado`). Observação: efeito apenas informativo no estado atual. |
| `RERROLAR_COMBATE_DE_TRIPULACAO` | 3 | `aplicarRerrolarCombateTripulacao` | 7130; 7696–7701 | Executa novo teste de `LIDERANCA` (`CARTA_GLORIA`) e devolve `teste`/`rerrolado`; o teste fica registrado em `testesPericia`. | Uso: `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`; Decisão: — (somente via comando `usar_carta_gloria`; não há janela inline deste código) | `testesPericia`. |
| `PERDOAR` | 3 | `aplicarPerdoar` + `aplicarPerdoarNacao` | 7131; 7172–7203; 7205–7229 | Exige tabuleiro (`:7173`–`:7176`), pelo menos uma nação com recompensa (`:7177`–`:7184`) e saldo em porto >= 3 (`CUSTO_PERDAO_POR_NIVEL = 3`, `:67`; `:7185`–`:7190`). Uma nação aplica direto; várias abrem `GLORIA_EFEITO_n` (`:7195`–`:7202`). Paga 3 por nível até `min(nivel, disponivel/3)`, remove níveis via `removerRecompensa` e incrementa `versao`. | Uso: `FORA_COMBATE`; Decisão: `GLORIA_EFEITO_n` (escolha de nação) | `recompensas`, ouro disponível no porto (`debitarOuroNoPorto`), `versao`. |
| `MALANDRAGEM` | 1 | `aplicarMalandragem` + `aplicarMalandragemAlvo` | 7132; 7231–7256; 7258–7276 | Exige estar em porto (`:7233`–`:7236`); alvos são outros jogadores com >= 5 ouros e sem `TipoEspecialista.COMISSARIO_DE_BORDO` (`:7242`–`:7244`). Um alvo aplica direto; vários abrem `GLORIA_EFEITO_n` (`:7254`–`:7255`). Rouba 5 ouros (`OURO_MALANDRAGEM = 5`, `:69`), registra evento público `MALANDRAGEM`, mensagem privada ao alvo e `versao++`. | Uso: `FORA_COMBATE`; Decisão: `GLORIA_EFEITO_n` (escolha de alvo) | `ouro` dos dois jogadores, `especialistasPorJogador` (consulta COMISSARIO), eventos/mensagens privadas, `versao`. |
| `NAVEGAR_PERFEITAMENTE` | 2 | `aplicarNavegarPerfeitamente` | 7133; 7157–7170 | Teste de `NAVEGACAO` (`CARTA_GLORIA`); `acoesAdicionais = sucesso ? max(1, sucessos) : 1` (`:7159`); se `turnoAtual` for do jogador, `adicionarAcoes(acoesAdicionais)` (`:7160`–`:7162`). | Uso: `FORA_COMBATE`; Decisão: — | `testesPericia`, `turnoAtual` (ações restantes). |
| `RERROLAR_CANHAO` | 3 | `aplicarRerrolarCanhao` | 7134; 7703–7708 | Executa teste de `NAVEGACAO` (`CARTA_GLORIA`) e devolve `teste`/`rerrolado`. Em `Partida` também é usado inline no combate naval (`:10811`, `:10853`–`:10858`: apenas quando ação `ATIRAR`, repete todo o teste) e na janela de ícones do ataque mercante (`:2485`, cancela ícone de impacto). | Uso: `COMBATE_NAVAL,ATAQUE_MERCANTE`; Decisão: `COMBATE_GLORIA_NAVEGACAO_n`, `COMBATE_GLORIA_DADOS_<alvo>_n`, `MERCANTE_GLORIA_ICONES_n` | `testesPericia`; no combate inline: `combateAtual` (testes via `registrarTestes`), `gloriaNavegacaoOportunidades`; no ataque mercante inline: `ataqueMercante.impactosCancelados`. |
| `RECARGA_RAPIDA` | 2 | `aplicarRecargaRapida` | 7135; 7710–7730 | `dados = max(1, min(5, impactosCombateAtual.size()))` (`:7711`–`:7712`); rola dados; se houver `combateAtual` e oponente, aplica `sucessos` pontos de dano em `CASCO` do oponente via `aplicarUmPontoDanoParticipante` (`:7715`–`:7722`). Sem `combateAtual` (ex.: `ATAQUE_MERCANTE`), só devolve a rolagem. | Uso: `COMBATE_NAVAL,ATAQUE_MERCANTE`; Decisão: — | `combateAtual`, `impactosCombateAtual` (leitura), dano em `CASCO` do oponente, `dado`. |
| `RERROLAR_NAVEGACAO` | 2 | `aplicarRerrolarNavegacao` | 7136; 7732–7737 | Executa teste de `NAVEGACAO` (`CARTA_GLORIA`) e devolve `teste`/`rerrolado`. É o principal código das janelas inline de rerrolagem no ataque mercante (`:2182`–`:2227`) e no combate naval (`:10803`–`:10888`); o helper `cartasGloriaRerrolarNavegacao` (`:2229`–`:2246`) usa `RERROLAR_NAVEGACAO` em ambos os contextos. | Uso: `COMBATE_NAVAL,ATAQUE_MERCANTE`; Decisão: `MERCANTE_GLORIA_NAVEGACAO_n`, `COMBATE_GLORIA_NAVEGACAO_n`, `COMBATE_GLORIA_DADOS_<alvo>_n` | `testesPericia`; inline: `ataqueMercante.teste`/sucessos/falhas (`:2206`–`:2209`), `combateAtual.registrarTestes` (`:10867`–`:10871`), `gloriaNavegacaoOportunidades`, `usosGloria`, `resolucaoGloriaPorJogador`. |
| `TIRO_FROUXO` | 1 | `aplicarTiroFrouxo` | 7137; 7739–7752 | Cancela o primeiro `ImpactoPendente` de `impactosPendentesCombate` cujo alvo é o jogador (`:7741`–`:7745`). Na janela inline de ícones do ataque mercante (`:2485`), cancela o ícone selecionado. | Uso: `COMBATE_NAVAL,ATAQUE_MERCANTE`; Decisão: `MERCANTE_GLORIA_ICONES_n` | `impactosPendentesCombate`; inline `ataqueMercante.impactosCancelados`. |
| `EVITAR_ABORDAGEM` | 1 | `aplicarEvitarAbordagem` | 7138; 7754–7757 | Retorna apenas `abordagemEvitada = true` no extra, sem mutar estado no dispatcher. Na janela inline de ícones do ataque mercante (`:2493`–`:2495`), e somente se houver fuga pendente (`fugas > 0`), cancela uma fuga (`ataque.fugasCanceladas++`). | Uso: `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`; Decisão: `MERCANTE_GLORIA_ICONES_n` | Nenhum no dispatcher; inline `ataqueMercante.fugasCanceladas`. |
| `RAJADA_DE_VENTO` | 1 | `aplicarRajadaDeVento` | 7139; 7759–7763 | Retorna apenas `sucessoAdicionado = 1` e `sucessoRemovidoOponente = false` no extra, sem mutar estado no dispatcher. Na janela inline de ícones do ataque mercante (`:2493`–`:2495`), cancela uma fuga se `fugas > 0`. | Uso: `COMBATE_NAVAL,ATAQUE_MERCANTE`; Decisão: `MERCANTE_GLORIA_ICONES_n` | Nenhum no dispatcher; inline `ataqueMercante.fugasCanceladas`. |
| `NAVIO_COM_UMA_HISTORIA` | 2 | `aplicarNavioComHistoria` | 7140; 7765–7770 | Adiciona o jogador a `navioComHistoriaAtivo` (sem leitura em nenhum ponto — flag morta) e devolve o tipo do navio atual (`preparacao.navio`) em `navioPreservado`. | Uso: `FORA_COMBATE,COMBATE_TRIPULACAO`; Decisão: — | `navioComHistoriaAtivo` (`:647`), `preparacao.navio` (leitura). |
| `AMIZADE_CONVENIENTE` | 1 | `aplicarAmizadeConveniente` | 7141; 7772–7780 | Teste de `INFLUENCIA` (`CARTA_GLORIA`); força sucesso de falha via `forcarSucessoUltimoTeste` (`:7775`–`:7776`) e devolve `teste`/`convertido`. | Uso: `FORA_COMBATE`; Decisão: — | `testesPericia`. |
| `VITIMA_DE_INFLUENCIA` | 1 | `aplicarVitimaDeInfluencia` | 7142; 7782–7808 | Escolhe outro jogador no mar (`outroJogadorNoMar`, `:7783`); escolhe a primeira nação em que o alvo já tem recompensa, senão a nação do porto atual do jogador, senão `INGLATERRA` (`:7788`–`:7802`); adiciona 1 recompensa ao alvo (`GLORIA_VITIMA_DE_INFLUENCIA`, `:7803`). | Uso: `FORA_COMBATE`; Decisão: — | `recompensas`, `posicoesNavios`, `tabuleiro`. |
| `DIARIO_DO_CAPITAO` | 2 | `aplicarDiarioDoCapitao` | 7143; 7810–7828 | Procura o primeiro NPC `CategoriaNpc.NAVAL` em zona com zona adjacente (`:7811`–`:7817`); move-o para a primeira zona adjacente (`:7821`–`:7823`). | Uso: `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`; Decisão: — | `npcsAtivos` (movimento do NPC). |
| `SUBORNO_NO_MAR` | 1 | `aplicarSubornoNoMar` | 7144; 7830–7839 | Exige 5 ouros (`:7832`–`:7835`); paga 5 (`definirOuro`, `:7836`); devolve `custo`/`batalhaEvitada`. | Uso: `FORA_COMBATE,COMBATE_NAVAL`; Decisão: — | `ouro`. |
| `GRANDE_ESCAPADA` | 1 | `aplicarGrandeEscapada` | 7145; 7841–7856 | Se `ataqueMercante != null`, descarta todas as cartas de carga do ataque via `preparacao.descartarCartaCarga`, limpa `cartas` e define `ataqueMercante = null` (`:7842`–`:7848`); não chama `resolverAtaqueMercante`. Se não houver ataque, devolve `fuga=true`. | Uso: `ATAQUE_MERCANTE`; Decisão: — (sem janela inline própria; ver §3.1) | `ataqueMercante` (`:671`), `preparacao` (descarte de cartas de carga). |
| `ACABAR_COM_O_RUM` | 1 | `aplicarAcabarComORum` | 7146; 7858–7882 | Teste de `INFLUENCIA` com falha convertida em sucesso (`forcarSucessoUltimoTeste`); procura carga `RUM` (`:7865`–`:7868`). Se existir, remove a carga (`definirCarga`), descarta a carta de carga e devolve `manterCarta=true` (`:7873`–`:7876`) para o fluxo externo conservar a carta de glória. Sem carga `RUM`, só devolve o teste. | Uso: `FORA_COMBATE`; Decisão: — | `testesPericia`, `carga`, `preparacao` (descarte de carga), extra `manterCarta` consumido em `:7064`. |
| `SALVE_O_QUE_PUDER` | 1 | `aplicarSalveOQuePuder` | 7147; 7884–7888 | Repara até 3 pontos de dano via `repararDanosJogador(jogadorId, 3)` (`:7885`, ordem `CASCO`→`CARGA`→`MASTROS`→`CANHOES`→`TRIPULACAO`). | Uso: `COMBATE_NAVAL,ATAQUE_MERCANTE`; Decisão: — | `danos`, `tripulacaoAtual` (sincronização). |
| `NOVOS_TRUQUES` | 1 | `aplicarNovosTruques` | 7148; 7890–7910 | Exige `preparacao` (`:7891`–`:7894`); embaralha descarte de glória (`embaralharDescarteGloria`) e compra até 2 cartas de glória, adicionando-as à mão (`:7895`–`:7904`); devolve `devolverCartaAoBaralho=true` (`:7908`), consumido em `:7064`–`:7071`. | Uso: `FORA_COMBATE`; Decisão: — (descarte obrigatório por limite de mão pode abrir `DESCARTE_GLORIA_n`) | `preparacao` (descarte/baralho/mão de glória); `devolverCartaAoBaralho`. |
| `INTERROGAR` | 1 | `aplicarInterrogar` | 7149; 7912–7941 | Exige `preparacao`; compra uma carta de rumor (`comprarCarta(TipoCarta.RUMOR)`); sem cartas lança `CONTEUDO_INSUFICIENTE` (`:7916`–`:7920`); se não houver rumor secreto atual, adiciona o novo (`:7923`–`:7925`); se houver, abre `GLORIA_EFEITO_n` para escolher entre o atual e o novo (`:7929`–`:7940`), descartando o não escolhido. | Uso: `COMBATE_TRIPULACAO,ATAQUE_MERCANTE`; Decisão: `GLORIA_EFEITO_n` (escolha de rumor) | `rumoresSecretosPorJogador`, `preparacao` (baralho/descarte de rumor), `resolucaoGloriaPorJogador` (continuação). |
| `ATIVIDADE_NAVAL` | 2 | `aplicarAtividadeNaval` + `aplicarMovimentoNpcGloria` | 7150; 7278–7303; 7322–7367; helper `movimentosNavalDisponiveis` 7305–7320 | Exige turno do jogador (`:7279`–`:7282`), ação disponível (`:7283`–`:7286`), saldo em porto >= 5 (`CUSTO_ATIVIDADE_NAVAL = 5`, `:68`; `:7287`–`:7290`) e ao menos uma opção NPC→zona adjacente (`:7291`–`:7294`; o helper percorre todos os `npcsAtivos`, sem filtrar `CategoriaNpc.NAVAL`). Uma opção aplica direto; várias abrem `GLORIA_EFEITO_n` (`:7299`–`:7302`). Aplica: débito de 5, consome 1 ação, move o NPC (`:7351`–`:7353`), evento público `ATIVIDADE_NAVAL`, mensagem privada, `versao++`. | Uso: `FORA_COMBATE`; Decisão: `GLORIA_EFEITO_n` (escolha NPC→zona) | `ouro`, `turnoAtual` (ação), `npcsAtivos` (movimento), eventos/mensagens, `versao`. |
| `ELE_FOI_POR_ALI` | 1 | `aplicarEleFoiPorAli` | 7151; 7943–7965 | Procura o primeiro NPC (qualquer categoria) em zona com adjacente (`:7946`–`:7955`); move-o para a primeira zona adjacente (`:7961`). Sem NPC/zona lança `ALVO_INVALIDO`. | Uso: `FORA_COMBATE`; Decisão: — | `npcsAtivos` (movimento do NPC). |

Helpers compartilhados usados pela tabela:
`outroJogadorNoMar` (`:7967`–`:7978`), `outroJogador` (`:7980`–`:7987`),
`totalRecompensas` (`:7989`–`:7997`), `descartarCargaAleatoria` (`:7999`–`:8011`),
`repararDanosJogador` (`:8013`–`:8030`), `forcarSucessoUltimoTeste`
(`:8032`–`:8048`), `abrirEscolhaGloria` (`:8050`–`:8058`),
`registrarResolucaoGloria` (`:8060`–`:8065`), `atualizarResolucaoGloria`
(`:8067`–`:8073`) e `possuiEspecialista` (`:8075`–`:8078`).

### 3. Pontos inline e passivos fora do dispatcher

#### 3.1 Ataque mercante

- **Janela de rerrolagem de navegação:** `abrirJanelaGloriaNavegacaoMercante`
  (`Partida.java:2182`–`:2227`, chamada em `:2179` dentro do fluxo de ataque
  mercante) usa `cartasGloriaRerrolarNavegacao` (`:2229`–`:2246`). Em
  `ContextoUso.ATAQUE_MERCANTE` o helper inclui apenas `RERROLAR_NAVEGACAO`
  (o `RERROLAR_CANHAO` só entra quando `contexto == COMBATE_NAVAL`, `:2240`).
  Opções no formato `cartas + OPCAO_NAO_USAR` (`:2189`–`:2192`); janela
  `MERCANTE_GLORIA_NAVEGACAO_<n>` (`:2195`). Ao usar, remove a carta
  (`:2200`), repete os dados com `ArmasEspeciais.repetirDados` (`:2203`–`:2206`),
  atualiza `ataque.teste`, `sucessosRestantes` e `falhasRestantes`
  (`:2207`–`:2209`), chama `registrarRerrolagemGloria` (`:2248`–`:2258`, que
  grava `resolucaoGloriaPorJogador`, adiciona a `usosGloria` e descarta a
  carta) e reabre a janela (`:2211`).
- **Janela de ícones:** `abrirJanelaGloriaIconesMercante`
  (`Partida.java:2463`–`:2548`, chamada em `resolverAtaqueMercante`, `:2556`).
  Se a mão exceder `limiteMaoGloria` (`:2464`–`:2465`), não abre. Filtra por
  `gloria.efeitoProvisorioAplicavel()` e
  `gloria.podeSerUsadaEm(ContextoUso.ATAQUE_MERCANTE)` (`:2481`). O `switch`
  inline (`:2484`–`:2498`) só trata:
  - `REPAROS_EMERGENCIAIS`, `RERROLAR_CANHAO`, `TIRO_FROUXO`: opções
    `carta@LocalImpacto` para cada local com ícone disponível (`:2485`–`:2491`);
  - `EVITAR_ABORDAGEM`, `RAJADA_DE_VENTO`: opção `carta@FUGA` se `fugas > 0`
    (`:2493`–`:2496`).
  A janela é `MERCANTE_GLORIA_ICONES_<n>` (`:2506`); ao usar, remove a carta
  (`:2517`), incrementa `ataque.fugasCanceladas` ou
  `ataque.impactosCancelados.merge` (`:2519`–`:2523`), registra resolução e
  `usosGloria`, descarta a carta (`:2525`–`:2530`) e chama
  `resolverAtaqueMercante` (`:2532`). O campo
  `AtaqueMercante.janelaGloriaIconesConcluida` (`:1702`) evita reabertura.
- **Códigos de `ATAQUE_MERCANTE` sem caminho inline próprio:**
  `PRESA_FACIL`, `RECARGA_RAPIDA`, `NEBLINA`, `SALVE_O_QUE_PUDER`,
  `DIARIO_DO_CAPITAO`, `INTERROGAR`, `RERROLAR_COMBATE_DE_TRIPULACAO` e
  `GRANDE_ESCAPADA` não aparecem nem na janela de navegação nem na de ícones;
  só são alcançáveis via `ACAO_USAR_CARTA_GLORIA` com `contextoUso` ajustado
  para `ATAQUE_MERCANTE` (setter público `definirContextoUso`, `:13908`; nos
  testes, `GloriaCartasTest` usa `definirContextoUso(ContextoUso.ATAQUE_MERCANTE)`).
  `GRANDE_ESCAPADA` é o único que manipula diretamente `ataqueMercante`
  (`:7842`–`:7848`).
- O emissor do ataque cria `ataqueMercante` em `Partida.java:2171` e o limpa
  em `:2621`; `AtaqueMercante` é o record interno `:1691`–`:1704`.

#### 3.2 Combate naval

- **Máquina de estados:** `EtapaCombate.GLORIA_NAVEGACAO` é alimentada em
  `continuarCombate`:
  - em `NAVEGACAO`, limpa `gloriaNavegacaoOportunidades` (`:10749`) e
    adiciona cada participante jogador com
    `cartasGloriaRerrolarNavegacao(participante, COMBATE_NAVAL)` não vazio
    (`:10750`–`:10754`); passa a `GLORIA_NAVEGACAO` (`:10756`);
  - em `GLORIA_NAVEGACAO`, chama `processarGloriaNavegacaoNaval()` (`:10759`)
    e, se retornar `false`, segue para `GANCHOS` (`:10762`).
- **`processarGloriaNavegacaoNaval`** (`:10803`–`:10843`): consome
  `gloriaNavegacaoOportunidades` (`:10804`–`:10805`); obtém cartas com
  `cartasGloriaRerrolarNavegacao(jogadorId, COMBATE_NAVAL)` (`:10808`); para
  cada carta verifica se é `RERROLAR_CANHAO` (`:10811`) e, nesse caso, só
  oferece alvos cuja ação do participante seja `Combate.Acao.ATIRAR`
  (`:10810`–`:10817`). Abre `COMBATE_GLORIA_NAVEGACAO_<n>` (`:10824`–`:10839`);
  opção escolhida chama `abrirEscolhaDadosGloriaNaval` (`:10831`); validação
  em `:10834`–`:10839`.
- **`abrirEscolhaDadosGloriaNaval`** (`:10845`–`:10888`): identifica
  `RERROLAR_CANHAO` em `:10853`; com canhão, a lista de dados selecionáveis é
  vazia (repete todo o teste, `:10853`–`:10858`); janela
  `COMBATE_GLORIA_DADOS_<alvo>_<n>` (`:10854`). Ao usar
  (`ACAO_USAR_CARTA_GLORIA`, `:10859`), remove a carta (`:10860`–`:10862`),
  repete os dados (`:10864`–`:10865`), registra o novo teste em
  `combateAtual.registrarTestes` (`:10867`–`:10871`), chama
  `registrarRerrolagemGloria` (`:10872`) e reenfileira o jogador em
  `gloriaNavegacaoOportunidades` (`:10873`). Validação de opção em
  `:10876`–`:10886`.
- **Helper compartilhado:** `cartasGloriaRerrolarNavegacao` (`:2229`–`:2246`)
  filtra por limite de mão (`:2233`), `efeitoProvisorioAplicavel` (`:2242`),
  `podeSerUsadaEm(contexto)` (`:2243`) e pelos códigos `RERROLAR_NAVEGACAO`
  (ambos os contextos) e `RERROLAR_CANHAO` (apenas `COMBATE_NAVAL`) em
  `:2239`–`:2241`. `registrarRerrolagemGloria` (`:2248`–`:2258`) é usado por
  ataque mercante e combate naval.
- **Combate de tripulação:** não há janela inline específica para
  `RERROLAR_COMBATE_DE_TRIPULACAO`; o uso passa por
  `ACAO_USAR_CARTA_GLORIA` com `contextoUso = COMBATE_TRIPULACAO` (definido em
  `:10549`, `:10589`, `:11651`).

#### 3.3 Porto/estaleiro e `CASCO_REFORCADO` — divergência de referência

O briefing da subtarefa cita “porto/estaleiro para `CASCO_REFORCADO`
~4192–4968”. **`CASCO_REFORCADO` não é código de GLORIA:** não existe
constante `EfeitoCarta.CASCO_REFORCADO` e não há item GLORIA com esse efeito.
Ele é uma **modificação** (`TipoModificacao.CASCO_REFORCADO`,
`TipoModificacao.java:14`, `:63`), tratada como família `MODIFICACAO` (fora do
escopo da generalização de GLORIA, decisão D-005). Pontos reais:

- `Partida.java:4189`–`:4225` `executarReativarCasco` (serviço de
  estaleiro, `AcaoPorto.SERVICO_REATIVAR_CASCO`);
- `:4919`–`:4928` `definirModificacoes`, `:4945`–`:4955`
  `cascoReforcadoAtivo`, `:4957`–`:4965` `definirCascoReforcadoUsado`,
  `:4967`–`:4971` `custoReativacaoCasco`;
- `:11396`–`:11420` decisão de combate `COMBATE_CASCO_<n>` com
  `OPCAO_USAR_CASCO_REFORCADO` (`:85`) e evento `COMBATE_CASCO_REFORCADO`
  (`:11414`);
- `cartas.xml:1895` e `:1907` aparecem na família MODIFICACAO.

Registrar como `não-GLORIA` no inventário consolidado; não conta nos 37/45.

#### 3.4 Outros consumidores/pontes de estado dos efeitos de GLORIA

- **`sobreviventesProtegidos`** (`:642`): escrito em `:7398`
  (`SOBREVIVENTE`); lido e removido em `processarMorteJogador` (`:12047`–
  `:12056`), que conserva o capitão com tripulação mínima. É consumido também
  implicitamente por `MOTIM` quando chama `processarMorteJogador`.
- **`acumularOuroQualquerPorto`** (`:643`): escrito em `:7410`; lido em
  `podeEnterrarOuroNoPorto` (`:1580`–`:1592`, checagem `:1588`) e removido em
  `executarEnterroOuro` (`:3035`–`:3086`, `:3061`).
- **`bonusContrabandoPorJogador`** (`:644`): escrito em `:7420`; lido e
  removido em `executarVendaPorto` (`:3172`–`:3428`, `:3299`–`:3303`, bônus
  `2 * sucessos * vendidas.size()`).
- **Flags sem leitura (estado morto no código atual):**
  - `exploracaoHabilAtiva` (`:645`): único uso é `add` em `:7453`;
  - `neblinaCombateAtiva` (`:646`): único uso é `add` em `:7604`;
  - `navioComHistoriaAtivo` (`:647`): único uso é `add` em `:7766`.
  Não há `contains`, remoção, JSON ou consulta em nenhum arquivo de produção.
- **`usosGloria`** (`:641`): escrito em `registrarRerrolagemGloria` (`:2256`),
  na janela de ícones do ataque mercante (`:2529`) e no fluxo de uso
  (`:7075`); lido por `APRENDIZ_ADEPTO` (`:7371`–`:7372`). Não há accessor
  público nem serialização em visão encontrados.
- **`resolucaoGloriaPorJogador`** (`:640`): escrito em
  `registrarResolucaoGloria` (`:8061`) e `atualizarResolucaoGloria` (`:8068`);
  exposto em `montarRecursos`/visão privada como `resolucaoGloria`
  (`:9348`–`:9351`). Tipo `ResolucaoGloria` em `:461`–`:470`.
- **`registrosGloria`** (`:649`): escrito em `concederGloriaPublica` (`:4601`–
  `:4622`, `add` em `:4619`); consultado para detectar carta concedida em
  conclusão de missão (`:5759`–`:5762`) e rumor (`:6215`–`:6218`); exposto em
  `visaoPublicaPara` como `gloriaCausas` (`:8915`), `registrosGloriaJson`
  (`:9419`–`:9422`), e acessores públicos `registrosGloria`/`registrosGloriaDe`
  (`:13899`–`:13906`). `RegistroGloria` em `:209`.
- **`especialistasPorJogador`** (`:648`): ver §4.
- **`ataqueMercante`** (`:671`) e `AtaqueMercante` (`:1691`–`:1704`, campo
  `janelaGloriaIconesConcluida` `:1702`): ver §3.1.
- **`gloriaNavegacaoOportunidades`** (`:713`): limpa em `:10636` e `:10749`;
  preenche em `:10752`–`:10753`; consumida em `:10804`–`:10805`; reinserida
  em `:10873`.
- **`limiteMaoGloria`** (`:1452`–`:1468`, `LIMITE_MAO_GLORIA = 4` em `:64`):
  aplicado em `executarUsoCartaGloria` (`:7030`–`:7034`), em
  `cartasGloriaRerrolarNavegacao` (`:2233`), na janela de ícones
  (`:2464`–`:2465`), em `concederGloriaPublica` (`:4611`) e
  `abrirDescarteObrigatorioGloria` (`:4708`).
- **`contextoUso`** (`:686`): gate em `:897`–`:899`, leitura em
  `aplicarNeblina` (`:7605`–`:7607`), transições internas em `:10549`,
  `:10589`, `:10641`, `:11651`, `:11790`; setter/getter públicos em
  `:13908`–`:13915`.
- **Cartas de glória / resultados:** `ResolucaoGloria` (`:461`),
  `ResultadoEfeitoGloria` (`:430`), `UsoGloria` (`:433`), `ResolucaoGloria`
  em `resolucaoGloriaPorJogador`; `cartasGloriaParaRecolherPorJogador` (`:636`)
  é alimentado por `descartarCartaGloria` (`:4627`–`:4649`) quando existe
  habilidade de recolhimento, não por um código GLORIA nominal.
- **Observação de fluxo:** `registrarResolucaoGloria` (`:8060`–`:8065`) recebe
  `ResultadoEfeitoGloria`; uma escolha pendente é sinalizada por
  `escolhaPendente` e completada depois em `abrirEscolhaGloria`
  (`:8050`–`:8058`), que atualiza a descrição via `atualizarResolucaoGloria`
  (`:8067`–`:8073`) e incrementa `versao`.

### 4. Os 8 códigos de especialista (fora do fluxo de uso de carta)

**Por que ficam fora do fluxo de uso de carta:**

- `Gloria.motivoPlaceholder()` retorna explicitamente "carta de especialista
  deve ser contratada em ação de porto" quando `detalhes.especialista() != null`
  (`Gloria.java:99`–`:101`); assim, `Gloria.efeitoProvisorioAplicavel()` é
  `false` e `executarUsoCartaGloria` rejeita com `EFEITO_PLACEHOLDER`
  (`Partida.java:7047`–`:7052`).
- `Partida.efeitoGloriaImplementado` (`:7093`–`:7111`) não lista os 8
  códigos, e `aplicarEfeitoGloria` não tem casos para eles (`default` em
  `:7152`–`:7154`).
- O caminho de recrutamento é a ação de porto
  `AcaoPorto.ATIVIDADE_ESPECIALISTA`, despachada em `Partida.java:2944` para
  `executarEspecialistaPorto` (`:6891`–`:7009`). Tipos em
  `TipoEspecialista.java:4`–`:13`; registro em `Especialista.java:10`–`:15`,
  com `tipo()` em `:27`, `efeitoProvisorioAplicavel` em `:59`–`:61` e
  `motivoPlaceholder` em `:68`–`:82`.
- Recrutamento (`executarEspecialistaPorto`): valida `motivoPlaceholder`
  (`:6903`–`:6907`), porto de contratação (`:6908`–`:6913`, ignorado se
  `MUITAS_BRUXAS` visível em `:6908`–`:6909`), duplicidade por tipo
  (`:6915`–`:6919`) e por carta (`:6920`–`:6924`); registra atividade
  (`:6926`–`:6927`); com `MUITAS_BRUXAS` contrata grátis (`:6929`–`:6948`);
  caso contrário testa `LIDERANCA` (`:6949`–`:6950`); em falha pode pagar
  `CUSTO_ESPECIALISTA_FALHA = 2` (`:66`) via janela
  `ESPECIALISTA_PAGAMENTO_<n>` (`:6980`–`:6996`), ou desistir. A inserção é
  feita por `contratarEspecialista` (`:7011`–`:7015`; chamado em `:6930`, `:6950`
  e `:6987`), que adiciona a `especialistasPorJogador` (`:648`).
- Exposição/JSON: `especialistasParaJson` (`:9404`–`:9407`),
  `especialistasPublicosJson` (`:9410`–`:9417`), visível em
  `visaoPublicaPara` como `especialistas` (`:9414`), e `especialistasDe`
  (`:13894`–`:13897`). `CartasCatalogo.java:559`–`:568` mapeia os 8 tipos para
  rótulos; `CartasCatalogo.java:241`–`:248` exibe especialistas no catálogo.

| Código | Cartas no XML | Onde é tratado (arquivo:linha) | Observações |
|---|---:|---|---|
| `COMISSARIO_DE_BORDO` | 2 (`CARTA-GLORIA-55` P11 «Comissário: Luis Moreno»; `CARTA-GLORIA-56` P13 «Comissário: Adrien van Obdam») | `TipoEspecialista.java:5`; recrutamento genérico `Partida.java:6891`–`:7009`; uso passivo em `Partida.java:7243`; label `CartasCatalogo.java:561` | Único especialista consultado por um efeito nominal: em `aplicarMalandragem` (`:7243`), alvo com `TipoEspecialista.COMISSARIO_DE_BORDO` é excluído dos alvos. A checagem usa só o tipo (não verifica `possuiPendencia("imunidade-malandragem")`). |
| `MEDICO_DO_NAVIO` | 2 (`CARTA-GLORIA-57` P12 «Médico: Adrien van Obdam»; `CARTA-GLORIA-60` P15 «Médico: David Byfield») | `TipoEspecialista.java:6`; recrutamento genérico `Partida.java:6891`–`:7009`; label `CartasCatalogo.java:562` | Sem lógica passiva específica encontrada em `Partida` ou `plugin-mermar` (além de recrutamento, posse, saque e JSON). Card 57 tem pendência `identidade-adrien-van-obdam`. |
| `MESTRE_EM_VELEJAR` | 2 (`CARTA-GLORIA-58` P12 «Mestre em velejar: Floris Maet»; `CARTA-GLORIA-59` P05 «Mestre em velejar: François de la Charette») | `TipoEspecialista.java:7`; recrutamento genérico `Partida.java:6891`–`:7009`; label `CartasCatalogo.java:563` | Sem lógica passiva específica encontrada. |
| `MESTRE_DAS_ARMAS` | 2 (`CARTA-GLORIA-61` P09 «Mestre das armas: Joseph Hays»; `CARTA-GLORIA-64` P04 «Mestre das armas: Jacques Bonnaire») | `TipoEspecialista.java:8`; recrutamento genérico `Partida.java:6891`–`:7009`; label `CartasCatalogo.java:564` | Sem lógica passiva específica encontrada. |
| `MESTRE_CARPINTEIRO` | 2 (`CARTA-GLORIA-62` P07 «Carpinteiro: Diego Pérez»; `CARTA-GLORIA-63` P01 «Carpinteiro: Andrew Cobb») | `TipoEspecialista.java:9`; recrutamento genérico `Partida.java:6891`–`:7009`; passivo em `Partida.java:10005`–`:10026` (`aplicarReparoCarpinteiroFimDeTurno`), chamado por `aplicarFimDeTurno` (`:9969`–`:9970`) via `encerrarTurnoAtual` (`:8098`); label `CartasCatalogo.java:565` | Passivo: ao fim do turno, repara 1 ponto de dano em `CASCO`, `CARGA` ou `MASTROS` (na ordem) do primeiro especialista elegível (`:10011`–`:10025`). Elegibilidade em `:10007`–`:10009`: tipo `MESTRE_CARPINTEIRO`, `efeitoProvisorioAplicavel` e **não** possuir a pendência `efeito-impresso-repeticao-navegacao`. Card 62 não tem essa pendência (aplica); card 63 tem `confirmacao-pendente=efeito-impresso-repeticao-navegacao` e `janelas` ausente (passivo bloqueado). |
| `MESTRE_ATIRADOR` | 2 (`CARTA-GLORIA-65` P08 «Mestre atirador: Ramón de Rojas»; `CARTA-GLORIA-66` P13 «Mestre atirador: Jacob Rapenburgh») | `TipoEspecialista.java:10`; recrutamento genérico `Partida.java:6891`–`:7009`; label `CartasCatalogo.java:566` | Sem lógica passiva específica encontrada. |
| `OBSERVADOR` | 2 (`CARTA-GLORIA-67` P12 «Observador: Kofi Brunsveldt»; `CARTA-GLORIA-68` P06 «Observador: Julien Dubois») | `TipoEspecialista.java:11`; recrutamento genérico `Partida.java:6891`–`:7009`; label `CartasCatalogo.java:567` | Sem lógica passiva específica encontrada; ambos os cards têm pendência `frequencia-repeticao,alcance-imunidade`. |
| `CAPITAO_ATIRADOR` | 2 (`CARTA-GLORIA-69` P10 «Capitão atirador: Raúl de Torres»; `CARTA-GLORIA-70` P14 «Capitão atirador: John Mitchell») | `TipoEspecialista.java:12`; recrutamento genérico `Partida.java:6891`–`:7009`; label `CartasCatalogo.java:568` | Sem lógica passiva específica encontrada; ambos os cards têm pendência `cada-vez-multiplos-impactos`. |

Outras interações com especialistas em `Partida` (não são efeitos de carta, mas
mudam `especialistasPorJogador`): `O_AZARADO` remove um (`:7559`–`:7572`);
`criarOportunidadeSaqueJogador` lista especialistas do derrotado (`:12024`);
`processarMorteJogador`/sucessão limpa o mapa do jogador (`:12151`); saque
copia/limita especialistas (`:12665`–`:12677`, `:12783`–`:12803`,
`:12871`–`:12873`), discrimina não reivindicados (`:12901`–`:12903`).

### 5. Janelas de decisão usadas por GLORIA

| Prefixo da janela | Onde abre | Códigos / gatilho | Observações |
|---|---|---|---|
| `GLORIA_EFEITO_<n>` | `abrirEscolhaGloria`, `Partida.java:8050`–`:8058`, ID em `:8052` | `PERDOAR` (múltiplas nações, `:7195`–`:7202`); `MALANDRAGEM` (múltiplos alvos, `:7254`–`:7255`); `ATIVIDADE_NAVAL` (múltiplas opções NPC→zona, `:7299`–`:7302`); `INTERROGAR` (rumor atual vs. novo, `:7929`–`:7940`); `APRENDIZ_ADEPTO` quando repete um desses (`:7387`) | A continuação executa a ação escolhida e chama `atualizarResolucaoGloria` (`:8067`–`:8073`); devolve `ResultadoEfeitoGloria` com `escolhaPendente=true` (`:8057`). |
| `MERCANTE_GLORIA_NAVEGACAO_<n>` | `abrirJanelaGloriaNavegacaoMercante`, `Partida.java:2182`–`:2227`, ID em `:2195` | `RERROLAR_NAVEGACAO` em `ATAQUE_MERCANTE` (helper `:2229`–`:2246`; `RERROLAR_CANHAO` não entra em ataque mercante pelo `:2240`) | Escolha de dados a repetir; `OPCAO_NAO_USAR` (`:2192`); validação de opção em `:2218`–`:2226`; recomeça se houver nova carta (`:2211`). |
| `MERCANTE_GLORIA_ICONES_<n>` | `abrirJanelaGloriaIconesMercante`, `Partida.java:2463`–`:2548`, ID em `:2506` | `REPAROS_EMERGENCIAIS`, `RERROLAR_CANHAO`, `TIRO_FROUXO` (cancelam ícone de impacto, `:2485`–`:2491`); `EVITAR_ABORDAGEM`, `RAJADA_DE_VENTO` (cancelam fuga, `:2493`–`:2496`) | Opções `carta@LOCAL` ou `carta@FUGA`; `OPCAO_NAO_USAR` em `:2478`; usa `ataque.impactosCancelados`/`fugasCanceladas` (`:2519`–`:2523`). |
| `COMBATE_GLORIA_NAVEGACAO_<n>` | `processarGloriaNavegacaoNaval`, `Partida.java:10803`–`:10843`, ID em `:10824` | `RERROLAR_NAVEGACAO` e `RERROLAR_CANHAO` em `COMBATE_NAVAL` (este último só se a ação for `ATIRAR`, `:10810`–`:10817`) | Escolha de carta e alvo (`@AGRESSOR` / `@DEFENSOR`, `:10812`–`:10816`); `OPCAO_NAO_USAR` (`:10807`); validação em `:10834`–`:10839`. |
| `COMBATE_GLORIA_DADOS_<alvo>_<n>` | `abrirEscolhaDadosGloriaNaval`, `Partida.java:10845`–`:10888`, ID em `:10854` | `RERROLAR_NAVEGACAO` (seleção de dados) ou `RERROLAR_CANHAO` (teste inteiro, lista vazia, `:10853`–`:10858`) | Opções `OPCAO_NAO_USAR` / `ACAO_USAR_CARTA_GLORIA` (`:10858`); validação em `:10876`–`:10886`. |
| `DESCARTE_GLORIA_<n>` | `abrirDescarteObrigatorioGloria`, `Partida.java:4706`–`:4720`, ID em `:4712` | Limite de mão (`LIMITE_MAO_GLORIA = 4`, `:64`; `limiteMaoGloria` `:1452`) ao receber/recuperar carta de glória (`concederGloriaPublica` `:4611`, `coletarCartaGloriaDescartada` `:4700`); pré-requisito para usar qualquer carta (`executarUsoCartaGloria` `:7030`–`:7034`) | Não é um efeito nominal; afeta qualquer código que aumente a mão (ex.: `NOVOS_TRUQUES`). |
| `ESPECIALISTA_PAGAMENTO_<n>` | `executarEspecialistaPorto`, `Partida.java:6980`–`:6996` | Falha no teste de `LIDERANCA` para contratar um dos 8 especialistas | Opções `PAGAR_2` (`OPCAO_PAGAR_DOIS`, `:62`) e `DESISTIR` (`:63`); custo `CUSTO_ESPECIALISTA_FALHA = 2` (`:66`). |

### 6. Campos/estado tocados — resumo consolidado

- **Campos específicos de GLORIA em `Partida`:**
  `resolucaoGloriaPorJogador` (`:640`), `usosGloria` (`:641`),
  `sobreviventesProtegidos` (`:642`), `acumularOuroQualquerPorto` (`:643`),
  `bonusContrabandoPorJogador` (`:644`), `exploracaoHabilAtiva` (`:645`),
  `neblinaCombateAtiva` (`:646`), `navioComHistoriaAtivo` (`:647`),
  `especialistasPorJogador` (`:648`), `registrosGloria` (`:649`),
  `cartasGloriaParaRecolherPorJogador` (`:636`), `comprasComGloria` (`:627`),
  `contextoUso` (`:686`), `gloriaNavegacaoOportunidades` (`:713`).
- **Estado de jogo mutado por efeitos:** `turnoAtual` (ações e encerramento),
  `ouro` (`definirOuro`/`debitarOuroNoPorto`/`saldoDisponivelNoPorto`),
  `recompensas` (`adicionarRecompensa`/`removerRecompensa`), `carga`
  (`definirCarga`/`descartarCargaAleatoria`), `danos` e `tripulacaoAtual`
  (`definirDano`, `definirTripulacaoAtual`, `sincronizarDanoTripulacao`),
  `impactosPendentesCombate`, `impactosCombateAtual`, `combateAtual`,
  `npcsAtivos` (`Npc.moverPara`), `rumoresSecretosPorJogador`
  (`adicionarRumorSecreto`/`removerRumorSecreto`), `testesPericia`,
  `eventos`/`mensagensPrivadas`, `versao`, `aleatoriedade`.
- **Estado em `Preparacao`:** baralho/mão/descarte de glória e rumor; métodos
  `cartasGloria` (`Preparacao.java:1531`), `adicionarCartaGloria` (`:1435`),
  `removerCartaGloria` (`:1536`), `descartarCartaGloria` (`:1297`),
  `comprarCarta` (usado em `:1452` e `Partida:7916`),
  `embaralharDescarteGloria` e `devolverCartaEmbaralhada`.
- **Leituras/escritas de `especialistasPorJogador`:** ver §4.
- **JSON/visor:** `resolucaoGloria` em `montarRecursos` (`:9348`–`:9351`);
  `gloriaCausas` e `limiteMaoGloria` em `visaoPublicaPara` (`:8915`–`:8916`);
  `registrosGloriaJson` (`:9419`–`:9422`).

### 7. Consumidores externos de `efeitoGloriaImplementado` e observações para a Fase 4

- **Chamada direta em produção:**
  - `mermar-core/.../dominio/Preparacao.java:1075` (`preencherCarta`), linha
    `:1095`: grava `"efeitoImplementado"` no JSON de carta GLORIA (somente
    quando `carta.detalhes().especialista() == null`; ver `:1084`–`:1099`).
  - `plugin-mermar/.../CartasCatalogo.java:235` (`atributosGloria`), linha
    `:250`: usa o retorno para rotular "Efeito provisório aplicável" vs.
    "Bloqueado: efeito não implementado" (somente não especialista).
- **Leitura indireta do JSON `efeitoImplementado`:**
  - `plugin-mermar/.../CartasJogadorPanel.java:2545` (`situacaoCartaGloria`),
    linha `:2558`;
  - `plugin-mermar/.../AcoesPanel.java:1057` (`atualizarRecursos`), linha
    `:1069`.
- **Uso interno:** `Partida.java:7058` (`executarUsoCartaGloria`).
- **Testes:** não há chamada direta a `efeitoGloriaImplementado` nos testes
  encontrados; a caracterização está em `GloriaEspecialistaTest` (ex.:
  `:141`–`:160`, `:163`–`:183`, `:210`–`:224`), `GloriaCartasTest`
  (ex.: `:41`–`:60`, `:169`–`:212`, `:426`–`:436`, `:719`–`:760`),
  `CatalogoSessao04Test`, `AtaqueMercanteTrocaCargaCompletoTest`
  (`MERCANTE_GLORIA_NAVEGACAO_`/`_ICONES_`), `CombateNavalTest`
  (`COMBATE_GLORIA_NAVEGACAO_`/`_DADOS_`), `TelaResolucaoGloriaTest`,
  `TelaAtaqueMercanteTest`, `TelaCombateTest`.
- **Observações relevantes para a Fase 4 (capacidades passivas e inline):**
  1. **Alto acoplamento inline:** `RERROLAR_NAVEGACAO`,
     `RERROLAR_CANHAO`, `REPAROS_EMERGENCIAIS`, `TIRO_FROUXO`,
     `EVITAR_ABORDAGEM` e `RAJADA_DE_VENTO` têm implementação paralela nas
     janelas de ataque mercante/combate (§3.1/§3.2) que **não passa pelo
     dispatcher**. `RERROLAR_NAVEGACAO`/`RERROLAR_CANHAO` no combate repetem
     dados diretamente e registram `resolucaoGloriaPorJogador`/`usosGloria`
     via `registrarRerrolagemGloria`; no ataque mercante,
     `RERROLAR_CANHAO` é tratado como cancelamento de ícone, não como
     rerrolagem de navegação.
  2. **Efeitos que no dispatcher só devolvem extra, sem mutar estado:**
     `PRESA_FACIL`, `EVITAR_ABORDAGEM`, `RAJADA_DE_VENTO` e partes de
     `RECARGA_RAPIDA` (quando não há `combateAtual`). `EVITAR_ABORDAGEM` e
     `RAJADA_DE_VENTO` têm efeito efetivo apenas na janela inline de ícones.
     `PRESA_FACIL` não consome/cancela impactos no código atual.
  3. **Flags escritas e não lidas:** `exploracaoHabilAtiva`,
     `neblinaCombateAtiva`, `navioComHistoriaAtivo` — candidatos a capacidade
     passiva ou confirmação de comportamento intencional na Fase 4; hoje são
     estado morto (sem efeito observável além do JSON de retorno imediato).
  4. **Efeitos persistentes com consumo fora do dispatcher:**
     `SOBREVIVENTE` (`:12047`), `ACUMULAR_EM_QUALQUER_PORTO` (`:1588`,
     `:3061`) e `CONTRABANDO` (`:3299`–`:3303`) exigem interface de capacidade
     (morte/enterro/venda) e não apenas `executar(Partida)`.
  5. **Recursão/delegação:** `APRENDIZ_ADEPTO` chama o dispatcher
     recursivamente (`Partida.java:7387`) e depende de `usosGloria`, que
     inclui usos das janelas inline (`:2256`, `:2529`). O wrapper não propaga
     `manterCarta`/`devolverCartaAoBaralho` do efeito repetido; preservar esse
     comportamento (ou registrar decisão explícita) evita alteração observável.
     Se o último uso for de especialista (`detalhes.especialista() != null`),
     é rejeitado em `:7382`–`:7385`.
  6. **`GRANDE_ESCAPADA`:** define `ataqueMercante = null` e descarta as cartas do
     ataque sem chamar `resolverAtaqueMercante` (`:7842`–`:7848`); validar com
     os testes de ataque mercante antes de encapsular.
  7. **`ATIVIDADE_NAVAL`:** `movimentosNavalDisponiveis` (`:7305`–`:7320`)
     percorre todos os `npcsAtivos` (sem filtro `CategoriaNpc.NAVAL`),
     diferindo do texto da rejeição e do metadado `navio-npc-naval-ou-pirata`;
     `ELE_FOI_POR_ALI` e `DIARIO_DO_CAPITAO` também movem NPCs por regra
     específica. Capturar em capacidade de manipulação de NPCs.
  8. **Especialistas:** apenas `COMISSARIO_DE_BORDO` (exclusão de alvo em
     `Malandragem`, `:7243`) e `MESTRE_CARPINTEIRO` (reparo de fim de turno,
     `:10005`–`:10026`) têm comportamento além do recrutamento; card 63 do
     carpinteiro está bloqueado pela pendência
     `efeito-impresso-repeticao-navegacao`. Os demais 6 tipos possuem apenas
     enum, recrutamento, exposição e transferência por saque/sucessão nesta
     base — confirmar antes de criar estratégias.
  9. **Catálogo:** todos os 70 itens GLORIA têm `efeito-confirmado="true"` e
     `placeholder="false"`; os 45 códigos aparecem no XML, sem código extra
     na allow-list nem no dispatcher. As pendências de confirmação estão em
     `meta confirmacao-pendente` por carta (ex.: `APRENDIZ_ADEPTO`
     `elegibilidade-efeitos-permanentes,custos-escolhas`; `MESTRE_CARPINTEIRO`
     card 63 `efeito-impresso-repeticao-navegacao`).

### 8. Lista final de conferência (45 códigos)

**37 implementados (allow-list = dispatcher = `EfeitoCarta.java:14-50`):**

- [x] `ACABAR_COM_O_RUM` (1)
- [x] `ACUMULAR_EM_QUALQUER_PORTO` (1)
- [x] `AMIZADE_CONVENIENTE` (1)
- [x] `APRENDIZ_ADEPTO` (1)
- [x] `ATIVIDADE_NAVAL` (2)
- [x] `BRINDEM_RAPAZES` (1)
- [x] `CONTRABANDO` (1)
- [x] `DIARIO_DO_CAPITAO` (2)
- [x] `ELE_FOI_POR_ALI` (1)
- [x] `ESCOLTA` (2)
- [x] `EVITAR_ABORDAGEM` (1)
- [x] `EXPLORACAO_HABIL` (2)
- [x] `FALSAS_ACUSACOES` (1)
- [x] `GRANDE_ESCAPADA` (1)
- [x] `INTERROGAR` (1)
- [x] `MALANDRAGEM` (1)
- [x] `MOTIM` (2)
- [x] `NAVEGAR_PERFEITAMENTE` (2)
- [x] `NAVIO_COM_UMA_HISTORIA` (2)
- [x] `NEBLINA` (2)
- [x] `NOVOS_TRUQUES` (1)
- [x] `O_AZARADO` (1)
- [x] `PERDOAR` (3)
- [x] `PRESA_FACIL` (2)
- [x] `RAJADA_DE_VENTO` (1)
- [x] `RECARGA_RAPIDA` (2)
- [x] `REPAROS_EMERGENCIAIS` (1)
- [x] `RERROLAR_CANHAO` (3)
- [x] `RERROLAR_COMBATE_DE_TRIPULACAO` (3)
- [x] `RERROLAR_NAVEGACAO` (2)
- [x] `SALVE_O_QUE_PUDER` (1)
- [x] `SOBREVIVENTE` (1)
- [x] `SUBORNO_NO_MAR` (1)
- [x] `TIRO_FROUXO` (1)
- [x] `TRAIDO` (1)
- [x] `TRAMAR` (1)
- [x] `VITIMA_DE_INFLUENCIA` (1)

**8 códigos de especialista (fora do fluxo de uso de carta; `EfeitoCarta.java:51-58`):**

- [x] `COMISSARIO_DE_BORDO` (2)
- [x] `MEDICO_DO_NAVIO` (2)
- [x] `MESTRE_EM_VELEJAR` (2)
- [x] `MESTRE_DAS_ARMAS` (2)
- [x] `MESTRE_CARPINTEIRO` (2)
- [x] `MESTRE_ATIRADOR` (2)
- [x] `OBSERVADOR` (2)
- [x] `CAPITAO_ATIRADOR` (2)

**Conferência numérica e divergências:**

- XML GLORIA: 70 cartas / 45 códigos distintos; 54 cartas de efeito + 16
  cartas de especialista.
- `EfeitoCarta`: 37 constantes de efeito (`:14`–`:50`) + 8 de especialista
  (`:51`–`:58`); nenhuma constante GLORIA ausente do XML e nenhum código XML
  ausente de `EfeitoCarta`.
- Allow-list (`:7093`–`:7111`) e dispatcher (`:7115`–`:7151`): 37 códigos cada,
  exatamente iguais; `XML − allow-list` = exatamente os 8 especialistas.
- Nenhum código de efeito GLORIA aparece em `EfeitoCarta` fora do XML; todos os
  códigos do XML foram encontrados no código (exceto os 8 especialistas, cujo
  fluxo de uso é ausente por desenho).
- **Divergência registrada:** a referência a `CASCO_REFORCADO` no briefing
  (porto/estaleiro, linhas ~4192–4968) não pertence a GLORIA; é
  `TipoModificacao.CASCO_REFORCADO` (`MODIFICACAO`, fora do escopo — §3.3).
  Não entra nos 37/45 códigos desta família.

### 9. Apêndice — cartas por código no XML

Mapeamento usado para contagem (código → cartas reais; **não** confundir nome
de carta com código de efeito):

- `ACABAR_COM_O_RUM` (1): CARTA-GLORIA-44 «Acabar com o rum»
- `ACUMULAR_EM_QUALQUER_PORTO` (1): CARTA-GLORIA-03 «Acumular em qualquer porto»
- `AMIZADE_CONVENIENTE` (1): CARTA-GLORIA-38 «Amizade conveniente»
- `APRENDIZ_ADEPTO` (1): CARTA-GLORIA-01 «Aprendiz adepto»
- `ATIVIDADE_NAVAL` (2): CARTA-GLORIA-50, CARTA-GLORIA-51 «Atividade naval»
- `BRINDEM_RAPAZES` (1): CARTA-GLORIA-15 «Brindem rapazes»
- `CAPITAO_ATIRADOR` (2): CARTA-GLORIA-69 «Capitão atirador: Raúl de Torres» [P10], CARTA-GLORIA-70 «Capitão atirador: John Mitchell» [P14]
- `COMISSARIO_DE_BORDO` (2): CARTA-GLORIA-55 «Comissário: Luis Moreno» [P11], CARTA-GLORIA-56 «Comissário: Adrien van Obdam» [P13]
- `CONTRABANDO` (1): CARTA-GLORIA-04 «Contrabando»
- `DIARIO_DO_CAPITAO` (2): CARTA-GLORIA-41, CARTA-GLORIA-45 «Diário do capitão»
- `ELE_FOI_POR_ALI` (1): CARTA-GLORIA-52 «Ele foi por ali»
- `ESCOLTA` (2): CARTA-GLORIA-13, CARTA-GLORIA-19 «Escolta»
- `EVITAR_ABORDAGEM` (1): CARTA-GLORIA-32 «Evitar abordagem»
- `EXPLORACAO_HABIL` (2): CARTA-GLORIA-06, CARTA-GLORIA-47 «Exploração hábil»
- `FALSAS_ACUSACOES` (1): CARTA-GLORIA-07 «Falsas acusações»
- `GRANDE_ESCAPADA` (1): CARTA-GLORIA-43 «Grande escapada»
- `INTERROGAR` (1): CARTA-GLORIA-49 «Interrogar»
- `MALANDRAGEM` (1): CARTA-GLORIA-23 «Malandragem»
- `MEDICO_DO_NAVIO` (2): CARTA-GLORIA-57 «Médico: Adrien van Obdam» [P12], CARTA-GLORIA-60 «Médico: David Byfield» [P15]
- `MESTRE_ATIRADOR` (2): CARTA-GLORIA-65 «Mestre atirador: Ramón de Rojas» [P08], CARTA-GLORIA-66 «Mestre atirador: Jacob Rapenburgh» [P13]
- `MESTRE_CARPINTEIRO` (2): CARTA-GLORIA-62 «Carpinteiro: Diego Pérez» [P07], CARTA-GLORIA-63 «Carpinteiro: Andrew Cobb» [P01]
- `MESTRE_DAS_ARMAS` (2): CARTA-GLORIA-61 «Mestre das armas: Joseph Hays» [P09], CARTA-GLORIA-64 «Mestre das armas: Jacques Bonnaire» [P04]
- `MESTRE_EM_VELEJAR` (2): CARTA-GLORIA-58 «Mestre em velejar: Floris Maet» [P12], CARTA-GLORIA-59 «Mestre em velejar: François de la Charette» [P05]
- `MOTIM` (2): CARTA-GLORIA-05, CARTA-GLORIA-09 «Motim»
- `NAVEGAR_PERFEITAMENTE` (2): CARTA-GLORIA-24, CARTA-GLORIA-25 «Navegar perfeitamente»
- `NAVIO_COM_UMA_HISTORIA` (2): CARTA-GLORIA-37, CARTA-GLORIA-40 «Navio com uma história»
- `NEBLINA` (2): CARTA-GLORIA-12, CARTA-GLORIA-36 «Neblina»
- `NOVOS_TRUQUES` (1): CARTA-GLORIA-48 «Novos truques»
- `OBSERVADOR` (2): CARTA-GLORIA-67 «Observador: Kofi Brunsveldt» [P12], CARTA-GLORIA-68 «Observador: Julien Dubois» [P06]
- `O_AZARADO` (1): CARTA-GLORIA-10 «O azarado»
- `PERDOAR` (3): CARTA-GLORIA-22, CARTA-GLORIA-26, CARTA-GLORIA-53 «Perdoar»
- `PRESA_FACIL` (2): CARTA-GLORIA-16, CARTA-GLORIA-20 «Presa fácil»
- `RAJADA_DE_VENTO` (1): CARTA-GLORIA-34 «Rajada de vento»
- `RECARGA_RAPIDA` (2): CARTA-GLORIA-28, CARTA-GLORIA-30 «Recarga rápida»
- `REPAROS_EMERGENCIAIS` (1): CARTA-GLORIA-14 «Reparos emergenciais»
- `RERROLAR_CANHAO` (3): CARTA-GLORIA-27, CARTA-GLORIA-33, CARTA-GLORIA-35 «Rerrolar canhão»
- `RERROLAR_COMBATE_DE_TRIPULACAO` (3): CARTA-GLORIA-17, CARTA-GLORIA-18, CARTA-GLORIA-21 «Rerrolar combate de tripulação»
- `RERROLAR_NAVEGACAO` (2): CARTA-GLORIA-29, CARTA-GLORIA-54 «Rerrolar navegação»
- `SALVE_O_QUE_PUDER` (1): CARTA-GLORIA-46 «Salve o que puder»
- `SOBREVIVENTE` (1): CARTA-GLORIA-02 «Sobrevivente»
- `SUBORNO_NO_MAR` (1): CARTA-GLORIA-42 «Suborno no mar»
- `TIRO_FROUXO` (1): CARTA-GLORIA-31 «Tiro frouxo»
- `TRAIDO` (1): CARTA-GLORIA-11 «Traído»
- `TRAMAR` (1): CARTA-GLORIA-08 «Tramar»
- `VITIMA_DE_INFLUENCIA` (1): CARTA-GLORIA-39 «Vítima de influência»

---

## Família EVENTO

> Seção produzida pela sub-tarefa **1.4** em 2026-12-26 (somente leitura do repositório; nenhum
> código alterado). Base: `git` atual do repositório `girotodenis/plugin-mermar`.
> Referências de linha conferidas por leitura direta (`nl -ba` / `grep -n`).

### 1. Fontes de verdade

| Papel | Arquivo / linhas | Observação |
|---|---|---|
| Códigos de efeito | `mermar-core/.../dominio/EfeitoCarta.java:59-66` | 8 constantes de EVENTO (`GUERRA_E_PAZ`…`TEMPESTADE` + `NPC_ENTRADA`); record `EfeitoCarta(codigo, confirmado)` nas linhas 13-15 (código só é "confirmado" quando o catálogo marca `efeito-confirmado="true"`). |
| Catálogo por carta | `mermar-core/src/main/resources/mermar/catalogos/cartas.xml:28-420` | `<familia tipo="EVENTO" quantidade-oficial="34" data-placeholder="false">`; 34 `<item>`: 16 `CARTA-EVENTO-01..16` (linhas 30–227) e 18 `CARTA-NPC-01..18` (linhas 228–419). Todos `data-placeholder="false"`, `efeito-confirmado="true"`. |
| Entrada de efeito de evento | `DetalhesCarta.evento` (`DetalhesCarta.java:26`, canonical constructor 29-81) | `EventoDetalhes(momento, manter, ativacoes, entradaNpc, parametros)` em `EventoDetalhes.java:17-84`. |
| Carga do XML | `CatalogoXml.carregarEventoDetalhes` (`recursos/CatalogoXml.java:478-557`; chamada em `:470`) | Lê atributos `momento`/`manter`, `<ativacao>`, `<npc>` (no máximo 1) e `<parametro nome/valor>`; devolve `EventoDetalhes.vazio()` se vazio. |
| Wrapper de instância | `dominio/Evento.java:10-92` | `efeitoCodigo()` (36-38), `placeholder()` (40-43), `momento()` (49-54, default `FIM_DA_RODADA` quando há `entradaNpc`, senão `IMEDIATO`), `manter()` (56), `ativacoes()` (60), `entradaNpc()` (64-66), `efeitoProvisorioAplicavel()` (73-75). |
| Dispatcher | `Partida.aplicarEfeitoEvento` (`Partida.java:9722-9743`) | Chamado por `resolverEventoDaRodada` (9701-9720). Switch nas linhas 9731-9742. |
| Fluxo de resolução | `iniciarNovaRodada` (13086-13116) → `iniciarEventoDaRodada` (13118-13136) → `processarAtivacoesDoEvento` (9622-9681) → `ganchos.ativarNpcs` (13126) → `resolverEventoDaRodada` (9701) → `ganchos.resolverEvento` (13129) → `concluirRodadaEIniciarTurnos` (13138-13146) | A resolução do efeito acontece no início da rodada; efeitos "durante turnos" são aplicados por `aplicarInicioDeTurno` (9912-9957) e `aplicarFimDeTurno` (9969-10003), e a limpeza por `finalizarRodadaAtual` (10028-10064). |
| Estado | `Partida.java:650-676` | `guerras` (650), `npcsAtivos` (651), `pilhasNpc` (652), `eventosDaRodada` (653), `eventosAtivos` (654), `resolucoesEvento` (655), `entradasNpcAgendadas` (656), `encontrosNpc` (657), `encontrosNpcPendentes` (658), `controlesNpc` (659), `demandasPragaPorEvento` (660), `nacaoPortoAnteriorEvento` (661), `perdoesUsados` (662), `selecaoEventoPendente` (676). |
| Eventos de log | `registrarEventoPublico` (`Partida.java:13201`) | Ações gravadas pelo fluxo: `EVENTO`, `TEMPESTADE`, `GUERRA`, `NPC_ENTRADA`, `NPC_MOVIMENTO`, `NPC_RASTREIO`, `NPC_RETORNO`, `NPC_CONTROLE`, `PERDAO`, `HABILIDADE_CAPITAO`, `RECOMPENSA`. |

Distinção de nomes: existem três coisas diferentes:
- `dominio.Evento` — wrapper de uma `Carta` de evento (citado em `Partida` sempre como `com.dsg.nexusmod.mermar.dominio.Evento`).
- `Partida.Evento` (`Partida.java:113-134`) — registro do log público `(sequencia, jogadorId, acao, detalhePublico)`.
- `Partida.ResolucaoEvento` (`Partida.java:365-387`) — registro do resultado da resolução da carta de evento.

### 2. Tabela por código (8 códigos, 34 cartas)

| Código | Nº cartas no XML | Método atual | Linhas em Partida.java | Comportamento resumido (ativações/NPCs/encontros) | Janelas de decisão | Campos/estado tocados |
|---|---|---|---|---|---|---|
| `GUERRA_E_PAZ` | 4 (`CARTA-EVENTO-01, 02, 04, 08`) | `aplicarGuerraEPaz` | 9745-9772 (dispatch 9732) | Se existe alguma guerra ativa, encerra **todos** os pares (`encerrarGuerra`, 13756-13770): navais voltam a `FRAGATA`. Senão sorteia 2 entre `ESPANHA, INGLATERRA, FRANCA, HOLANDA` (`aleatoriedade().proximoInt`) e chama `definirGuerra` (13743-13754): grava par em `guerras`, chama `atualizarEmbarcacoesNavaisPorGuerra` (13787-13796, também converte NPCs na `pilhasNpc`), loga `GUERRA`. Detalhe: "Guerra encerrada…" / "Guerra declarada entre X e Y…". | Nenhuma. | `guerras` (650), `npcsAtivos`/`pilhasNpc` (embarcação naval), log `GUERRA`; ativações de NPC ocorrem antes do efeito (`processarAtivacoesDoEvento`, 9622). |
| `CLEMENCIA` | 2 (`CARTA-EVENTO-03, 16`) | Inline no switch (9733-9734) + `eventoClemenciaAtivo` (13007-13011) + `executarPerdaoClemencia` (13013-13043) + `pagarPerdao` (13046-13084) | 9733-9734, 13007-13084; comandos em 810-813, 893-894, 897-903, 914 | O switch só retorna `ResultadoEfeito(true, false, "Perdão disponível no próximo turno de cada capitão (custo 5 ouros, no máximo 1 recompensa)")`. O efeito real é um **comando livre** (`ACAO_PAGAR_PERDAO`, não consome ação, não verifica prazo de missão): durante o próprio turno o capitão paga 5 ouros e remove 1 recompensa (via `removerRecompensa`). `executarPerdaoClemencia` exige `recompensa == 1`; `pagarPerdao` aceita 0 ou 1 (`nivel > 1` é rejeitado). `perdoesUsados` guarda `eventoId:jogadorId` (um perdão por jogador por carta). | Sem `JanelaSuspensao`: a "janela" é a disponibilidade do comando no turno, exposta em `visaoPrivada.clemencia` (9166-9179: `evento`, `custo`, `usado`, `disponivel`, `saldoSuficiente`), ausente na visão pública. Tratado como `acaoLivre` (893-894): não passa por `exigirTurnoDe` (897-899) nem `verificarPrazoMissoes` (901-903). | `perdoesUsados` (662; limpado em 12157 quando o capitão é limpo), `eventosVigentes` (13008), tabuleiro recompensas, saldo/ouro no porto, log `PERDAO`; retorno do comando: `evento`, `nacao`, `custo`, `recompensaRestante`. |
| `ATAQUE_SAN_JUAN` | 1 (`CARTA-EVENTO-05`, local `P08`) | `aplicarAtaqueSanJuan` (9774-9787) + inline em `aplicarInicioDeTurno` (9918-9929) | 9774-9787, 9918-9929, 10054-10060; `portoDoEvento` 9904-9910 | Sorteia nação entre `INGLATERRA, FRANCA, HOLANDA`, guarda a nação anterior em `nacaoPortoAnteriorEvento.putIfAbsent(evento.id(), …)` (9783) e troca a nação do porto (`tabuleiro.definirNacaoPorto`, 9784). No início de **cada turno** de cada capitão, se ele está no porto do evento, é deslocado para o mar da zona (`PosicaoNavio.noMar(porto.zonaId())`, 9922-9927), log `EVENTO`. Ao fim da rodada, se não mantido, restaura a nação anterior (10054-10060). | Nenhuma. | `nacaoPortoAnteriorEvento` (661), `tabuleiro` (nação do porto), `posicoesNavios`, log `EVENTO`. |
| `MUITO_QUIETO` | 1 (`CARTA-EVENTO-06`) | `aplicarMuitoQuieto` | 9789-9834 (dispatch 9736) | Compra 1 ou 2 cartas do baralho `EVENTO` (`preparacao.comprarCarta`, 1173-1186), ativa NPCs de cada uma com `ativarNpcsDoEvento` (9683-9699 — **sem** janela CAP-08) e resolve cada uma via `resolverEventoDaRodada` (9701-9720). Casos: (a) baralho já vazio → não aplicado ("Baralho de eventos esgotado…"); (b) só 1 carta disponível → resolve só a primeira; (c) duas `TEMPESTADE` de intensidades distintas → aplica só a maior e registra a menor como `aplicado=false` ("Tempestade de menor intensidade ignorada (Muito quieto)", 9820-9822), adicionando-a a `eventosDaRodada` (9819); (d) tempestades iguais ou outros efeitos → resolve as duas. Aninhamento recursivo é suportado (testado em `EventoNpcTest.muitoQuietoAninhado…`). | Nenhuma. | Baralho EVENTO e `eventosUtilizados` em `Preparacao`; `eventosDaRodada`; `resolucoesEvento`; `eventosAtivos` (via aninhados); `guerras`/recompensas/portos conforme os eventos comprados. |
| `FORTE_NO_CRIME` | 2 (`CARTA-EVENTO-07, 10`) | `aplicarForteNoCrime` | 9836-9853 (dispatch 9737) | Para cada jogador: se recompensa de `INGLATERRA` > 0, soma +1 via `adicionarRecompensa(..., "EVENTO_FORTE_NO_CRIME")` (9842-9845); idem `HOLANDA` (9846-9849). `adicionarRecompensa` (13584-13609) respeita `LIMITE_RECOMPENSA_POR_NACAO`, loga `RECOMPENSA` e pode falhar missão corsária da mesma nação. Não tem trava própria para `tabuleiro == null` (retorna `aplicado=true` com contagem 0). | Nenhuma. | Tabuleiro (trilha de recompensas), log `RECOMPENSA`, possivelmente `missoes` (carta de corso), `versao`. |
| `PRAGA` | 1 (`CARTA-EVENTO-09`, parâmetro `fichas=4`) | `aplicarPraga` (9855-9868) + `portaBloqueadaPorPraga` (1309-1337) + inline em `aplicarInicioDeTurno` (9930-9941) | 9855-9868, 1309-1337, 9930-9941, 10050-10053; bloqueio de entrada em 1259-1262 | Retira `fichas` (default 4) fichas de demanda da reserva (`preparacao.retirarFichasDemandaReserva`, 1344-1357), guarda em `demandasPragaPorEvento` (9864). `portaBloqueadaPorPraga` verifica se o porto tem demanda cujo id **ou** mercadoria coincide com uma ficha sorteada; a entrada no porto lança `RegraJogoException.PORTO_BLOQUEADO` ("Entrada bloqueada no porto X: efeito de Praga ativo", 1259-1262). No início do turno, capitão em porto bloqueado recebe 1 dano de tripulação (`aplicarUmPontoDanoTripulacaoJogador`), ou loga "tripulação já destruída" se `tripulacaoAtual <= 0` (9932-9940). Ao fim da rodada as fichas voltam à reserva (`devolverFichasDemandaReserva`, 10050-10053). | Nenhuma. | `demandasPragaPorEvento` (660), reserva de fichas de demanda (`Preparacao`), danos/tripulação, log `EVENTO`. |
| `TEMPESTADE` | 5 (`CARTA-EVENTO-11..15`, card "Alto mar" 1, "Vendaval forte" 2, "Depressão tropical" 3, "Tempestade violenta" 4, "Furacão" 5) | `aplicarTempestade` (9870-9878) + `intensidadeTempestadeAtual` (9959-9967) + inline em `aplicarInicioDeTurno` (9943-9955) e `aplicarFimDeTurno` (9969-10003) | 9870-9878, 9943-9955, 9959-9967, 9969-10003 | O switch só valida o parâmetro `intensidade` (> 0) e retorna detalhe ("Tempestade intensidade N ativa até o fim da rodada"). A intensidade vigente é o **máximo** entre todos os eventos `TEMPESTADE` em `eventosVigentes()` (9959-9967). Início de turno: capitão no mar perde 1 ação (`turnoAtual.reduzirAcoes(1)`, log `TEMPESTADE`), exceto com habilidade `IGNORAR_TEMPESTADES` ou zona `Z04`/Tortuga (`ignoraTempestadesPorZona`, 6797-6799) → log `HABILIDADE_CAPITAO`. Fim de turno no mar: teste de Navegação contexto `TEMPESTADE` (`executarTestePericia`, 9984); `impactos = max(0, intensidade - sucessos)`; cada impacto sorteia um `LocalImpacto` (se diferente de `CASCO` e já destruído, vira `CASCO`), aplica dano de tripulação ou `definirDano`; log `TEMPESTADE` + mensagem privada com sucessos. | Nenhuma `JanelaSuspensao`. É o **maior efeito da família** em superfície: 3 pontos de código fora do dispatcher (início de turno, fim de turno, cálculo de intensidade), 1 teste de perícia registrado, 2 formas de imunidade (habilidade do capitão e zona Z04) e interação com `MUITO_QUIETO` (maior intensidade vence). | `eventosVigentes`, `turnoAtual.acoesRestantes`, danos (`danos`/tripulação), `testesPericia` (contexto `TEMPESTADE`), log `TEMPESTADE`/`HABILIDADE_CAPITAO`, `aleatoriedade`, `HabilidadeCapitao.IGNORAR_TEMPESTADES` (`possuiHabilidadeProvisoria`, ~1395), zona `Z04` (`ignoraTempestadesPorZona`, 6797). |
| `NPC_ENTRADA` | 18 (`CARTA-NPC-01..18`) | `aplicarEntradaNpcEvento` (9880-9902) + `processarEntradaNpc` (10102-10106) + `inserirNpc` (10086-10100) + `finalizarRodadaAtual` (10028-10064) | 9724-9725, 9880-9902, 10028-10039, 10086-10106 | Ver seção 3 abaixo. | Nenhuma (entrada automática). Encontros/combate com o NPC são disparados depois por `verificarRastreioNpcs` (10356-10437) / `processarProximosEncontrosNpc` (10439-10457), fora do fluxo de resolução do evento. | `entradasNpcAgendadas` (656), `npcsAtivos` (651), `pilhasNpc` (652), `guerras` (via `nacaoEmGuerra` na criação do NPC), log `NPC_ENTRADA`. |

Contagem por código no XML (conferida por parse do XML):

| Código | Cartas | Total |
|---|---|---:|
| `GUERRA_E_PAZ` | 01, 02, 04, 08 | 4 |
| `CLEMENCIA` | 03, 16 | 2 |
| `ATAQUE_SAN_JUAN` | 05 | 1 |
| `MUITO_QUIETO` | 06 | 1 |
| `FORTE_NO_CRIME` | 07, 10 | 2 |
| `PRAGA` | 09 | 1 |
| `TEMPESTADE` | 11, 12, 13, 14, 15 | 5 |
| `NPC_ENTRADA` | NPC-01…NPC-18 | 18 |
| **Soma** | | **34** |

### 3. `NPC_ENTRADA`: derivação e diferenças em relação aos 7 efeitos

- **Derivação:** o dispatcher testa primeiro `evento.entradaNpc().isPresent() || EfeitoCarta.NPC_ENTRADA.equals(codigo)` (9724-9725). Ou seja, qualquer carta com `<npc>` no `EventoDetalhes` é tratada como NPC mesmo sem o código; nas 18 cartas oficiais há **ambos**: `efeito="NPC_ENTRADA"` e um elemento `<npc …>` (ex.: `CARTA-NPC-01`, `cartas.xml:228-238`, `<npc id="N01" capitao="Philip van Almonde" tipo="NAVAL" nacao="HOLANDA" embarcacao="FRAGATA" zona="Z12" navegacao="3" rastrear="3" lideranca="2" rodada="0" placeholder="false" />`).
- **Estrutura de dados:** toda a informação vem de `EntradaNpc` (`EntradaNpc.java:12-65`): `id`, `capitao`, `categoria` (`CategoriaNpc`), `nacao`, `embarcacao`, `zonaId`, `pericias`, `rodada`, `placeholder`. `EntradaNpc.criarNpc(boolean nacaoEmGuerra)` (43-48) decide `MAN_O_WAR`/`FRAGATA` para navais em guerra; `AtivacaoNpc` (`AtivacaoNpc.java:11-61`) é outro record, para os ícones de ativação dos 16 eventos.
- **Diferenças para os 7 demais:**
  1. **Não tem `case` no switch** `aplicarEfeitoEvento`; é tratado antes do switch (9724-9725).
  2. **Não tem `momento` no XML** (as 18 cartas não declaram `momento`); `Evento.momento()` (49-54) devolve `FIM_DA_RODADA` por causa de `entradaNpc` presente.
  3. **Não tem `ativacoes`** (ícones de ativação) nem `manter`; são cartas de dados puros.
  4. **Efeito assíncrono por agendamento:** `aplicarEntradaNpcEvento` valida zona (vazia → "Carta de NPC X sem zona de entrada"; inexistente no tabuleiro → "Zona de entrada do NPC não confirmada no tabuleiro: Z"), calcula `rodadaEntrada = entrada.rodada() <= 0 ? rodadaAtual.numero() : entrada.rodada()` (9895-9897) e adiciona `EntradaNpcAgendada(rodadaEntrada, entrada)` (9898). **Todas as 18 cartas oficiais têm `rodada="0"`** (a rodada indicada na carta física ainda não foi confirmada; ver `CatalogoSessao05Test:177-194`), portanto o NPC entra ao final da rodada em que a carta é resolvida.
  5. A entrada real ocorre em `finalizarRodadaAtual` (10028-10039) quando `agendada.rodada() <= numero`: `processarEntradaNpc` (10102-10106) calcula `emGuerra` para navais e chama `inserirNpc(entrada.criarNpc(emGuerra))`. `inserirNpc` (10086-10100) usa `npc.chave()` (`NAVAL:<nacao>` / `PIRATA:<embarcacao>`; `AtivacaoNpc.chaveNpc`, 38-47), substitui o NPC ativo, empilha o anterior em `pilhasNpc` (10094-10096) e loga `NPC_ENTRADA` ("NPC X (Capitão) entrou na zona Z").
  6. `EntradaNpc` tem seu próprio `placeholder` (`EntradaNpc.java:13`, usado em `criarNpc`), separado do `placeholder` da carta; nas 18 cartas é `false`.

### 4. Janelas de decisão

Todas as janelas/pendências abertas pelo fluxo de evento (ou diretamente ligadas a ele):

1. **Seleção manual de evento (modo teste)** — não é `JanelaSuspensao`/`decisaoPendente`, é escolha pendente em `selecaoEventoPendente` (campo 676).
   - Abertura: `iniciarNovaRodada` (13099-13107) quando `modoTeste`: `selecaoEventoPendente = preparacao.cartasEventoDisponiveis()` (1184-1193). Sem cartas → `finalizarPorEncerramentoImediato(MOTIVO_SEM_EVENTO)`.
   - Exposição: `visaoPublica` inclui `selecaoEvento` (`selecaoEventoJson`, 9557-9584, emitido em 8889-8891) com `pendente=true`, `rodada`, `responsavel=jogadores.get(0)`, `utilizados` e `opcoes` (`id`, `texto`, `efeitoResolvido`, `placeholder`, `efeitoCodigo`, `efeitoConfirmado`, `manterEvento`, `nome`, `momento`).
   - Resolução: comando `ACAO_ESCOLHER_EVENTO` (`aplicarEscolhaEvento`, 8344-8397; dispatch em 815). Só anfitrião (`NAO_ANFITRIAO`), só com partida em andamento (`DECISAO_INVALIDA` se não pendente), escolha em `evento`/`carta` (`EVENTO_INVALIDO` se indisponível), retira via `preparacao.retirarCarta(TipoCarta.EVENTO, id)` (1204-1223), limpa `selecaoEventoPendente`, chama `iniciarEventoDaRodada` e devolve `evento`, `detalhe`, `rodada`, `jogadorAtivo`, `acoesRestantes`.
   - Continuação: `iniciarEventoDaRodada(nova, cartaEvento)`.
2. **`JanelaSuspensao` `NPC_ESPANHOL_<n>`** — única janela de suspensão aberta dentro do processamento de ativações de evento:
   - Abertura: `processarAtivacoesDoEvento` (9622-9681) quando há `AtivacaoNpc` apontando para um NPC espanhol ativo e o jogador tem `HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL` (CAP-08) sem recompensa espanhola (`jogadorControladorNavioEspanhol`, 9597-9620). `idDecisao = "NPC_ESPANHOL_" + (proximoIdDecisao++)` (9645).
   - Opções: zonas adjacentes à zona do NPC (exceto a própria) + `OPCAO_CANCELAR_MOVIMENTO` (`Partida.java:89`, valor `CANCELAR_MOVIMENTO`).
   - Continuação: se cancelar, adiciona `npcId:origem` em `resultado` e loga `HABILIDADE_CAPITAO`; senão `npc.moverPara(opcao)` e adiciona `npcId:destino`; depois recursa para a próxima ativação (`processarAtivacoesDoEvento(evento, indice + 1, …)`) e, ao fim de todas, executa `aoConcluir` (em `iniciarEventoDaRodada`: `ganchos.ativarNpcs` → `resolverEventoDaRodada` → `ganchos.resolverEvento` → `concluirRodadaEIniciarTurnos`).
   - Restrições: `abrirJanelaSuspensao` (8781-8798) lança `DECISAO_INVALIDA` se já existe decisão pendente; a janela vira `decisaoPendente` e a resolução é `resolverDecisao` (8800-8818). Teste: `EfeitosHabilidadesCapitaesTest.cap08GasparAlteraDirecaoOuCancelaMovimentoDeNavioEspanhol` (linhas 546-590).
   - **Assimetria:** `ativarNpcsDoEvento` (9683-9699), usado por `MUITO_QUIETO`, **não** passa por `processarAtivacoesDoEvento` e portanto não abre a janela CAP-08.
3. **Gancho `GanchosPartida.resolverEvento`** — ponto de suspensão opcional após `resolverEventoDaRodada` (13129-13132): se o gancho retornar `Optional<JanelaSuspensao>`, `abrirJanelaSuspensao(suspensao.get(), () -> concluirRodadaEIniciarTurnos(nova, cartaEvento))`. Default `GanchosPartida.NENHUM` (linha 14-15 de `GanchosPartida.java`) retorna `Optional.empty()`; `GanchosPartida.resolverEvento` está em `GanchosPartida.java:27-29`. Não há implementação de produção.
4. **Clemência — comando livre no turno** (não é `JanelaSuspensao`): `ACAO_PAGAR_PERDAO` (`executarPerdaoClemencia` 13013-13043; `pagarPerdao` 13046-13084) disponível no próprio turno, sem custo de ação e sem `verificarPrazoMissoes` (tratado como `acaoLivre` em 893-894; sem `exigirTurnoDe` 897-899 nem `verificarPrazoMissoes` 901-903; `case` em 914). Exposição em `visaoPrivada.clemencia` (9166-9179); nunca na visão pública (`InformacoesPanelTest`/`EventoNpcTest` confirmam). Rejeições: `EVENTO_INVALIDO` (não ativa / já usada / evento informado errado), `FORA_DO_TURNO`, `RECOMPENSA_INVALIDA`, `OURO_INSUFICIENTE`, `COMANDO_INVALIDO`/`FORA_DO_TURNO` na partida não revelada (810-813).
5. **Encontros/combate com NPCs vindos de eventos** (fora da resolução, no fluxo de turno): `iniciarTurno` chama `verificarRastreioNpcs(jogadorId, "INICIO_TURNO")` (8143) para quem está no mar; `executarMovimento` chama `verificarRastreioNpcs(jogadorId, "ENTRADA_MAR")` (1163). Quando há sucesso no rastreio: `ganchos.aoEncontrarNpc` (10442-10447) pode abrir janela; sem janela, `abrirCombateInterno` (10448-10453) inicia combate. Registros em `encontrosNpc` (657) e `EncontrosNpcPendente` (362).
6. **Ativação de NPCs** (não é janela; `ganchos.ativarNpcs`, 13126) — chamada no `aoConcluir` das ativações, antes de `resolverEventoDaRodada`.
7. **`TEMPESTADE`** — **não abre nenhuma `JanelaSuspensao`**; o "maior" é a superfície de comportamento (ver tabela): efeitos injetados em `aplicarInicioDeTurno`/`aplicarFimDeTurno`, teste de perícia `Navegacao`/`TEMPESTADE` (`executarTestePericia`, 9984) e duas exceções (habilidade `IGNORAR_TEMPESTADES` e zona Z04). A "decisão" que resta ao jogador é apenas a escolha normal de ações do turno (com 1 ação a menos). O `MUITO_QUIETO` é o único efeito que resolve outros eventos recursivamente e potencialmente gera várias entradas em `resolucoesEvento`.

### 5. `ResolucaoEvento`

- **Definição:** record público aninhado em `Partida` — `Partida.java:365-387`:
  `ResolucaoEvento(String eventoId, String efeito, MomentoEvento momento, boolean confirmado, boolean placeholderBloqueado, boolean aplicado, boolean mantido, String detalhe, List<String> ativacoes)`.
  Compact constructor (369-372): `ativacoes` nula → `List.of()` e cópia imutável; `detalhe` nulo → `""`.
- **Criação (3 pontos):**
  - `resolverEventoDaRodada:9710-9713` — sem dados estruturados (`!evento.efeitoProvisorioAplicavel()`): `placeholderBloqueado=true`, `aplicado=false`, detalhe `"Carta de evento <id> sem dados estruturados para efeito provisório; bloqueado"`.
  - `resolverEventoDaRodada:9717-9719` — após `aplicarEfeitoEvento`: `placeholderBloqueado` e `aplicado` vêm de `ResultadoEfeito`; `confirmado` de `evento.confirmado()`; `mantido` de `evento.manter()`; `detalhe` do efeito.
  - `aplicarMuitoQuieto:9820-9822` — tempestade de menor intensidade ignorada: `placeholderBloqueado=false`, `aplicado=false`, detalhe `"Tempestade de menor intensidade ignorada (Muito quieto)"`, `ativacoes=List.of()`.
- **Consumo:**
  - `visaoPublicaPara`: campo `eventosResolvidos`, `resolucoesEvento.stream().map(ResolucaoEvento::paraJson)` (`Partida.java:8908-8910`).
  - `montarResumoInicioTurno` (`8148-8180`): procura a última resolução cujo `eventoId` casa com `rodadaAtual.evento().id()` e usa `detalhe` como `detalheResolvido` para `ResumoEventosPublicos.montarMesa` (8165-8171).
  - API pública: `resolucoesEvento()` (9548-9550) e `ultimaResolucaoEvento()` (9552-9556).
  - Testes: `EventoCartaResolucaoTest` (122-151 e todos os 16 eventos), `EventoNpcTest` (92-93, 111, 500, 673, 699, 730, 749), `CatalogoSessao05Test` (268, 305), `EfeitosHabilidadesCapitaesTest` (569, 578).
  - Plugin: `InformacoesPanel.detalheResolucaoEvento` (`InformacoesPanel.java:866-881`) lê `eventosResolvidos` pelo campo `evento` e usa `detalhe`; `InformacoesPanelTest:292-309` exige nome do evento sem expor id.
- **Forma atual e JSON:** `paraJson()` (374-386) emite, nesta ordem: `evento` (id da carta), `efeito` (código; `null` → `""`), `momento` (`name()` ou `""`), `confirmado`, `placeholderBloqueado`, `aplicado`, `mantido`, `detalhe`, `ativacoes` (`putStrings`). O formato é usado no JSON público (`eventosResolvidos`). Não há snapshot/serialização de restore de `resolucoesEvento` (é lista em memória; o estado serializado não a inclui). A carta do evento da rodada também aparece em `Rodada.eventoJson` (`Rodada.java:119-139`, campos `id`, `tipo`, `texto`, `efeitoResolvido`, `placeholder`, `efeitoCodigo`, `efeitoConfirmado`, `manterEvento`, `momento`, `detalhes`), o que é **outro** JSON (não confundir as chaves: em `ResolucaoEvento` a chave do id é `evento`; em `Rodada.eventoJson` é `id`).
- **Observação para fase 5:** o campo `ResolucaoEvento.efeito` é o **código** do efeito (ex.: `GUERRA_E_PAZ`), não o nome da carta; `evento` é o id (`CARTA-EVENTO-01`/`N01` não — `NPC_ENTRADA` usa o id da carta, e o NPC criado usa `entrada.id()` = `N01`). `mantido` reflete `evento.manter()` sempre, mesmo quando não aplicado.

### 6. Placeholder / sem código: onde é bloqueado e mensagens atuais

- **Classificação:** `Evento.placeholder()` (`Evento.java:40-43`) = `carta.placeholder() || detalhes.placeholder() || !detalhes.possuiEfeitoConfirmado()`. `Evento.confirmado()` (45-47) é o complemento. `Evento.efeitoProvisorioAplicavel()` (73-75) = `!efeitoCodigo().isBlank() || entradaNpc().isPresent()` — é esse último que decide "bloqueado" em `resolverEventoDaRodada` (9709).
- **Comportamento atual (importante para a fase 5):** o fluxo de resolução **não** consulta `Evento.placeholder()` nem `confirmado` para bloquear. Uma carta em placeholder com código ou `entradaNpc` estruturados é aplicada provisoriamente com `confirmado=false` (teste `EventoNpcTest.eventoNaoConfirmadoAplicaEfeitoProvisorioEstruturado`, linhas 105-115). O bloqueio efetivo ocorre apenas por ausência de `efeitoCodigo` **e** ausência de `entradaNpc` (`efeitoProvisorioAplicavel()==false`), ou por `entradaNpc` ausente quando o código é `NPC_ENTRADA`.
- **Mensagens/detalhes do bloqueio (sem exceção — retorna `ResolucaoEvento` com `placeholderBloqueado=true` e `aplicado=false`):**
  - `resolverEventoDaRodada:9712`: `"Carta de evento <id> sem dados estruturados para efeito provisório; bloqueado"` (`placeholderBloqueado=true`).
  - `aplicarEfeitoEvento:9727-9729`: código nulo/vazio → `"Evento <id> sem código de efeito estruturado"` (`placeholderBloqueado=true`).
  - `aplicarEfeitoEvento:9740-9741` (default do switch): `"Efeito de evento não implementado nesta fase: <codigo>"` (`placeholderBloqueado=false`, `aplicado=false`) — cobre código desconhecido/não implementado.
  - `aplicarEntradaNpcEvento:9882-9884`: código `NPC_ENTRADA` sem `<npc>` → `"Carta de NPC <id> sem dados de entrada confirmados"` (`placeholderBloqueado=true`).
  - `aplicarEntradaNpcEvento:9887-9889`: `zona` em branco → `"Carta de NPC <id> sem zona de entrada"` (`placeholderBloqueado=false`).
  - `aplicarEntradaNpcEvento:9891-9893`: zona inexistente no tabuleiro → `"Zona de entrada do NPC não confirmada no tabuleiro: <zona>"` (`placeholderBloqueado=false`).
  - `aplicarTempestade:9872-9875`: `intensidade <= 0` → `"Tempestade sem intensidade confirmada (parâmetro 'intensidade')"`.
  - `aplicarPraga:9857-9859 / 9861-9863`: sem preparação, quantidade ≤ 0 ou fichas insuficientes → `"Fichas de demanda insuficientes para Praga"`.
  - `aplicarAtaqueSanJuan:9776-9778`: porto ausente/no tabuleiro → `"Porto do evento de San Juan não confirmado no mapa: <portoId>"`.
  - `aplicarMuitoQuieto:9790-9796`: `"Muito quieto sem preparação para comprar eventos"` / `"Baralho de eventos esgotado para comprar os eventos de Muito quieto"`.
- **Exceções/códigos:** `RegraJogoException.EFEITO_PLACEHOLDER` (`RegraJogoException.java:53`) e `EFEITO_NAO_IMPLEMENTADO` (`:54`) **não** são lançados pelo fluxo de evento; o código usado nas rejeições ligadas a evento é `EVENTO_INVALIDO` (`:78`), em validações de comando/NPC/porto (ex.: 8362-8374, 10089, 13015, 13025, 13054, 13063).
- **Interface (catálogo):** `CartasCatalogo` marca `placeholder = carta.placeholder() || detalhes.placeholder()` (`CartasCatalogo.java:111`), mostra "Efeito" humanizado (`adicionarEfeito`, 369-373) e exibe tipo "NPC" quando `entradaNpc != null` (`rotuloTipoCarta`, 166-176); `atributosEvento` (197-236) exibe Momento, Local, Ativações, dados do NPC, parâmetros e metadados. `TelaSelecaoEvento` exibe `efeitoCodigo`, `efeitoConfirmado` e `placeholder` das opções (196-200, 400-401).

### 7. Pontos inline fora do dispatcher que verificam códigos de EVENTO

Grep completo por cada um dos 8 códigos e por `EfeitoCarta` no fluxo de eventos em `mermar-core/src/main` e `plugin-mermar/src/main` (fora de `aplicarEfeitoEvento`):

| Local (Partida.java) | Código verificado | Contexto |
|---|---|---|
| 1314-1315 (`portaBloqueadaPorPraga`, 1309-1337) | `PRAGA` | Bloqueia entrada em porto com demanda equivalente. |
| 9809-9810 (`aplicarMuitoQuieto`) | `TEMPESTADE` (ambas compradas) | Só a mais intensa é aplicada. |
| 9918-9929 (`aplicarInicioDeTurno`) | `ATAQUE_SAN_JUAN` | Desloca capitão que está no porto do evento para o mar da zona. |
| 9930-9941 (`aplicarInicioDeTurno`) | `PRAGA` | Aplica 1 dano de tripulação a capitão em porto bloqueado. |
| 9960-9966 (`intensidadeTempestadeAtual`) | `TEMPESTADE` | Maior `intensidade` entre eventos vigentes. |
| 13007-13011 (`eventoClemenciaAtivo`) | `CLEMENCIA` | Localiza o evento vigente para o perdão. |
| 9724-9725 (`aplicarEfeitoEvento`) | `NPC_ENTRADA` (+ `entradaNpc().isPresent()`) | Pré-dispatch antes do switch. |
| 9843 / 9847 (`aplicarForteNoCrime`) | — (string `"EVENTO_FORTE_NO_CRIME"`) | Motivo do `adicionarRecompensa`. |

Outros pontos que **não** comparam código, mas dependem do estado do evento:
- `finalizarRodadaAtual` (10040-10062): usa `evento.manter()`, descarta carta, devolve fichas de Praga, restaura nação do porto.
- `aplicarInicioDeTurno` (9943-9955) e `aplicarFimDeTurno` (9969-10003): usam `intensidadeTempestadeAtual()` (sem comparar código diretamente).
- `visaoPrivadaPara` (9166-9179) e `visaoPublicaPara` (8908-8910): expõem `clemencia` e `eventosResolvidos`.
- `eventosVigentes` (9586-9595): `eventosDaRodada` + `eventosAtivos` (deduplicados por id). Consumido em 1314, 9917, 9961, 13008.
- `iniciarEventoDaRodada` (13118-13136), `concluirRodadaEIniciarTurnos` (13138-13146), `iniciarNovaRodada` (13086-13116): orquestração do evento da rodada.
- `aplicarEscolhaEvento` (8344-8397): seleção no modo teste.
- `verificarRastreioNpcs` (10356-10437) e `processarProximosEncontrosNpc` (10439-10457): encontros/combate com NPCs criados por eventos.
- `perdoesUsados.removeIf` (12157): limpeza ao limpar jogador.

### 8. Consumidores externos e observações úteis para a fase 5

**Dependências em `Partida` fora do dispatcher (podem quebrar se o estado/métodos mudarem):**
- `Preparacao` (baralho e descarte de eventos): `comprarCarta` (1167-1178, adiciona `eventosUtilizados` para `TipoCarta.EVENTO`), `cartasEventoDisponiveis` (1184-1193), `eventosUtilizados` (1196-1198), `retirarCarta` (1204-1223), `descartarCartaEvento` (1320-1324), `cartasEventoNoDescarte` (1326-1328), `retirarFichasDemandaReserva` (1344-1357), `devolverFichasDemandaReserva` (1360-1367). Campo `descarteEvento` (`Preparacao.java:100`) e `eventosUtilizados` (`:101`).
- `Rodada` (`Rodada.java`): `Etapa` `COMPRAR_EVENTO`, `ATIVAR_NPCS`, `RESOLVER_EVENTO` (linhas 21-23); `eventoJson` (119-139); `evento`/`definirEvento`/`iniciarTurnos` (exigem evento). `Partida` registra etapas em 13121, 13127, 13141-13142.
- `GanchosPartida` (`GanchosPartida.java:22-29`): `ativarNpcs(Partida, int, Carta)` e `resolverEvento(Partida, int, Carta)` (retorna `Optional<JanelaSuspensao>`).
- `Pode entrar no porto`: `portaBloqueadaPorPraga` (1309-1337) chamado em 1259-1262 (movimento) e 9931 (início de turno).
- `Clemência`: dispatch do comando em 810-813 / 893-894 / 897-903 / 914; `visaoPrivadaPara` 9166-9179; `perdoesUsados` 662/12157.
- `Npcs`: `inserirNpc` (10086-10100), `processarEntradaNpc` (10102-10106), `removerNpcDerrotado` (10108-10125), `ativarNpc` (10127-10130), `ativarNpcPorChave` (10132-10134), `ativarNpcPorChaveInterno` (10136-…), `pilhasNpc` (652), `controlesNpc` (659), `jogadorControladorNavioEspanhol` (9597-9620), `processarAtivacoesDoEvento` (9622-9681).
- `ajuste de guerra`: `definirGuerra` (13743-13754), `encerrarGuerra` (13756-13770), `emGuerra` (13772-13780), `nacaoEmGuerra` (13782-13787), `atualizarEmbarcacoesNavaisPorGuerra` (13787-13796), `atualizarEmbarcacaoNpcNaval` (13798-13803). `guerraProibePorto` (1299-1307) lê `guerras`.

**Consumidores fora de `mermar-core` (`plugin-mermar`, apresentação/aplicação):**
- `TelaSelecaoEvento` (`plugin-mermar/.../TelaSelecaoEvento.java:173-200`, 400-401): lê `visaoPublica.selecaoEvento.opcoes` (`id`, `nome`, `texto`, `efeitoCodigo`, `efeitoConfirmado`, `placeholder`, `momento`). Coordenação: `CoordenadorFluxoJogo.java:32-39, 189-191, 311-313`; `VisaoFluxo` (99, 114-115, 169); `AdaptadorVisaoFluxo.java:71`; `ContextoTelasFluxo` (4, 20); `MermarTelaController` (283, 1451-1454).
- `InformacoesPanel` (`InformacoesPanel.java:462` lê `eventoAtual`; `866-881` lê `eventosResolvidos[].evento/detalhe`); `MermarCabecalhoPanel` (192-197, 312-317) e `ItensZona` (275-276) leem `eventoAtual`/mesa.
- `ResumoEventosPublicos` (`mermar-core/.../dominio/ResumoEventosPublicos.java`): `tipoMesa` (173-187) classifica `EVENTO`, `TEMPESTADE`, `GUERRA`, `PERDAO`, `RECOMPENSA`, `HABILIDADE_CAPITAO`, `NPC_*` na mesa de resumo; `rotuloAcao` (280-305). Consumido por `montarResumoInicioTurno` (8165-8171).
- `CatalogoXml` (478-557) e `CatalogoSessao05Test` (64-245) garantem a leitura dos 34 eventos e 18 NPCs; `CatalogoTest` (39, 51, 65) fixa 34 cartas de EVENTO e último id `CARTA-NPC-18`; `RodadaTurnoTest` (69, 124) depende do baralho de 34.

**Observações de risco/desenho para a fase 5:**
- `Partida` usa o nome totalmente qualificado `com.dsg.nexusmod.mermar.dominio.Evento` em ~30 locais; a classe `Evento` é um wrapper, não um record. Ao introduzir `EfeitoEvento`/`ContextoEfeitoEvento`, cuidado com o nome colidindo com `Partida.Evento` e `ResolucaoEvento`.
- `CLEMENCIA`, `PRAGA`, `ATAQUE_SAN_JUAN` e `TEMPESTADE` têm comportamento fora do dispatcher (comando, bloqueio de porto, hooks de turno). Uma estratégia apenas em `aplicarEfeitoEvento` não cobre o fluxo real; a extração precisa de capacidades/operações no contexto (turno, porto, comandos, testes).
- `MUITO_QUIETO` reentra em `resolverEventoDaRodada`/`aplicarEfeitoEvento` recursivamente e ordena `resolucoesEvento` (maior antes de menor no empate de intensidades diferentes); preservar essa ordem e a adição da tempestade ignorada a `eventosDaRodada` (para descarte no fim da rodada).
- `NPC_ENTRADA` é 100% dirigido por `EntradaNpc`/`EventoDetalhes`; pode ser uma estratégia que só agenda a entrada, mas `processarEntradaNpc`/`inserirNpc`/`pilhasNpc`/`nacaoEmGuerra` continuam em `Partida`.
- `ResultadoEfeito` atual (`Partida.java:417-418`) tem apenas `(aplicado, placeholderBloqueado, detalhe)`; não há `escolhaPendente` nem `extra` para eventos (diferente de RUMOR/GLÓRIA). Se o contrato da fase 2 for `ResultadoEfeito` compartilhado, alinhar a forma.
- `manter` é `false` em todas as 34 cartas oficiais; o ramo `evento.manter()` só é exercitado por fixtures (`EventoNpcTest.eventoMantidoPermaneceAtivoEEncerradoVaiParaODescarte`, linhas 755-775).
- `TEMPESTADE` tem 5 cartas com intensidades distintas e `MUITO_QUIETO` faz redução de intensidade; `intensidadeTempestadeAtual()` pega o máximo entre os vigentes, não soma. As imunidades são verificadas duas vezes (`possuiHabilidadeProvisoria(...IGNORAR_TEMPESTADES)` e `ignoraTempestadesPorZona`, Z04).
- `eventosVigentes()` inclui `eventosAtivos` (eventos mantidos de rodadas anteriores), então eventos com `manter=true` continuam influenciando início/fim de turno e Clemência/Porto/Praga nas rodadas seguintes.

### 9. Lista final de conferência

| Código | No `EfeitoCarta` | No `cartas.xml` (nº cartas) | No switch/dispatcher | Pontos inline |
|---|---|---:|---|---|
| `GUERRA_E_PAZ` | 59 | 4 | 9732 | `guerras`/`definirGuerra`/`encerrarGuerra` (13743-13803) |
| `CLEMENCIA` | 60 | 2 | 9733-9734 (inline) | 893-894, 897-903, 914, 9166-9179, 13007-13084 |
| `ATAQUE_SAN_JUAN` | 61 | 1 | 9735 | 9918-9929 |
| `MUITO_QUIETO` | 62 | 1 | 9736 | 9789-9834 (recursão) |
| `FORTE_NO_CRIME` | 63 | 2 | 9737 | 13584-13609 (`adicionarRecompensa`) |
| `PRAGA` | 64 | 1 | 9738 | 1309-1337, 9930-9941, 10050-10053 |
| `TEMPESTADE` | 65 | 5 | 9739 | 9943-9955, 9959-9967, 9969-10003, 6797-6799 |
| `NPC_ENTRADA` | 66 | 18 | pré-passo 9724-9725 (sem `case`) | 9880-9902, 10028-10039, 10086-10106 |
| **Total** | **8** | **34** | | |

- Conferência: 4+2+1+1+2+1+5+18 = **34** — bate com `quantidade-oficial="34"` (`cartas.xml:28`) e com o parse direto do XML. Nenhuma divergência de contagem registrada.
- Os 8 códigos são todos distintos de nomes de cartas: nomes de carta são `Guerra e paz`, `Clemência`, `Ataque em San Juan`, `Muito quieto`, `Forte no crime`, `Praga`, `Alto mar`/`Vendaval forte`/`Depressão tropical`/`Tempestade violenta`/`Furacão` e os 18 nomes de capitães NPC.
- Cobertura de testes relacionada (caracterização para a fase 5): `EventoCartaResolucaoTest` (todos os 16 eventos), `EventoNpcTest` (FORTE_NO_CRIME, GUERRA_E_PAZ, TEMPESTADE, NPC_ENTRADA, PRAGA, CLEMENCIA, ATAQUE_SAN_JUAN, MUITO_QUIETO, manter/descartar, encontros e NPCs), `CatalogoSessao05Test` (catálogo EVENTO/NPC e resolução oficial), `EfeitosHabilidadesCapitaesTest` (CAP-08 + evento), `HabilidadeCapitaoTest` (CAP-14 + tempestade), `EfeitosZonasMapaTest` (Z04 + tempestade), `InformacoesPanelTest` (evento resolvido na UI).

---

## Família MISSAO

> Inventário da Fase 1.5 — 25 cartas / 25 códigos (`cartas.xml`, família
> `MISSAO`, linhas 962–1214; `quantidade-oficial="25"`). Salvo indicação
> contrária, os números de linha abaixo são de
> [`Partida.java`](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/Partida.java),
> [`Missao.java`](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/Missao.java)
> ou [`TipoConclusaoMissao.java`](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/TipoConclusaoMissao.java).

### 1. Fonte de verdade e ausência de dispatcher único

- **Códigos de efeito:** `EfeitoCarta` (`mermar-core/.../dominio/EfeitoCarta.java`),
  linhas 67–92: `DATA_PROIBIDA` (67), `CACADO` (69), `FLORA_DE_FAUNA` (70),
  `CARTA_HOLANDESA_DE_CORSO` (71), `O_PAI_DA_DESCULPA` (72),
  `CONTRABANDO_DE_ARMAS` (73), `MAGIA_NEGRA` (74),
  `CARTA_FRANCESA_DE_CORSO` (75), `MERCADORES_FRANCESES_DEVEM_MORRER` (76),
  `REUNIR_PODER` (77), `CARTA_ESPANHOLA_DE_CORSO` (78),
  `MATE_A_ESCORIA_PIRATA` (79), `REUNIR_INFORMACAO` (80),
  `SIGA_O_CAMINHO` (81), `CARTA_INGLESA_DE_CORSO` (82),
  `POSTOS_COMERCIAIS_HOLANDESES` (83), `FRAUDE_SUJA` (84),
  `COLONOS_EM_PERIGO` (85), `CARGA_PRECIOSA` (86), `LILLY_LIVRE` (87),
  `CONTRATADOR_DE_NAVIO` (88), `TRANSPORTE_DE_PRISIONEIRO` (89),
  `ESCOLTA_REAL` (90), `INTIMIDAR_ESTALEIRO` (91), `O_PERITO` (92).
  `MISSAO_PADRAO` (linha 12) existe no enum, mas não é usado pelo catálogo
  oficial (aparece apenas em fixtures/testes); `MISSAO_TESTE` aparece apenas no
  fixture de teste.
- **Cartas e metadados:** `cartas.xml`, família `MISSAO`, linhas 962–1214.
  Cada carta declara `detalhes` com `local`, `local-conclusao`, `pericia`,
  `conclusao`, `recompensa-ouro`, `efeito` e metadados (`conclusao-zona`,
  `recompensa-por-sucesso`, `recompensa-por-espaco-carga`, `bonus-ouro`,
  `seguro-ouro`, `prazo-acoes`, `postos`, `valor-por-posto`, `bonus-por-carta`,
  `valor-por-carta`, `origem-carga`, `recompensa-carga`, `recompensa-rumor`,
  `recompensa-opcao-a/b`, `recompensa-opcao-b-nacao`, `eventos-necessarios`,
  `bonus-por-evento`, `teste-conclusao`, `mantem-em-falha` e
  `confirmacao-pendente`). Os campos estruturados são lidos por
  `Missao.metadado/parametroInteiro` (linhas 99–114).
- **Modelo de instância:** `Missao` (status `DISPONIVEL`, `REIVINDICADA`,
  `CONCLUIDA`, `DESCARTADA`; linha 16–18; `falhaNoTurno` linha 26;
  `motivoPlaceholder` linhas 77–97; `podeTentar` 139–142;
  `registrarFalha` 144–149; `concluir/descartar` 164–172; `paraJson`
  182–212). `DetalhesCarta` concentra `conclusaoMissao`, `recompensaOuro` e
  `metadados` (record no topo do arquivo).
- **Não existe um dispatcher único de MISSÃO** equivalente a
  `aplicarEfeitoRumor`/`aplicarEfeitoGloria`/`aplicarEfeitoEvento`, nem uma
  allow-list `efeitoMissaoImplementado`. O que mais se aproxima de um
  dispatcher é o roteamento por operação de porto em
  `executarMissaoPorto` (5318–5337 → `reivindicarMissaoPorto`,
  `concluirMissaoPorto`, `executarProgressoMissao`) combinado com a
  **máquina genérica de conclusão por tipo** (`TipoConclusaoMissao`) e com
  chamadas explícitas de fluxo espalhadas por rastreio, ataque mercante,
  venda, combate de tripulação, derrota de pirata/embarcação, prazo e
  recompensa. O único `switch` por código de efeito MISSÃO é
  `nacaoCorsaria` (5258–5269); as demais regras por código são `if`s
  pontuais (`EfeitoCarta.X.equals(...)`), listados na seção 3.
- **Tipo de conclusão:** `TipoConclusaoMissao` contém 11 valores
  (linhas 8–20). Documentação do enum ainda é provisória (linhas 3–7 dizem
  que apenas `ACAO_PORTO` está automatizado), mas há implementação para vários
  tipos.

### 2. Catálogo MISSÃO — códigos x cartas

Relação completa das 25 cartas (`cartas.xml` linhas 962–1214). Nenhum código
se repete; cada código tem exatamente 1 carta. `item` é a linha do `<item>`;
`detalhes` é a linha do `<detalhes>`.

| Carta | Nome | Código de efeito | Conclusão (`conclusao`) | Local → conclusão | XML (item / detalhes) |
|---|---|---|---|---|---|
| CARTA-MISSAO-01 | Caçado | `CACADO` | `TRANSPORTE_ENTRE_PORTOS` | P04 → P16 | 964 / 968 |
| CARTA-MISSAO-02 | Flora de fauna | `FLORA_DE_FAUNA` | `RASTREAR_NO_MAR` | P06 → zona Z14 | 973 / 977 |
| CARTA-MISSAO-03 | Carta holandesa de corso | `CARTA_HOLANDESA_DE_CORSO` | `DERROTAR_EMBARCACAO` | P13 → — | 983 / 987 |
| CARTA-MISSAO-04 | O pai da desculpa | `O_PAI_DA_DESCULPA` | `SEQUENCIA_DE_TESTES` | P12 → P12 | 993 / 997 |
| CARTA-MISSAO-05 | Contrabando de armas | `CONTRABANDO_DE_ARMAS` | `ACAO_PORTO` | P14 → P16 | 1002 / 1006 |
| CARTA-MISSAO-06 | Magia negra | `MAGIA_NEGRA` | `TRANSPORTE_ENTRE_PORTOS` | P02 → P05 | 1012 / 1016 |
| CARTA-MISSAO-07 | Carta francesa de corso | `CARTA_FRANCESA_DE_CORSO` | `DERROTAR_EMBARCACAO` | P06 → — | 1023 / 1027 |
| CARTA-MISSAO-08 | Data proibida | `DATA_PROIBIDA` | `ATAQUE_MERCANTE` | P05 → — | 1033 / 1037 |
| CARTA-MISSAO-09 | Mercadores franceses devem morrer | `MERCADORES_FRANCESES_DEVEM_MORRER` | `CONTAGEM_DE_BONUS` | P02 → — | 1042 / 1046 |
| CARTA-MISSAO-10 | Reunir poder | `REUNIR_PODER` | `DERROTAR_EMBARCACAO` | P04 → — | 1053 / 1057 |
| CARTA-MISSAO-11 | Carta espanhola de corso | `CARTA_ESPANHOLA_DE_CORSO` | `DERROTAR_EMBARCACAO` | P10 → — | 1062 / 1066 |
| CARTA-MISSAO-12 | Mate a escória pirata | `MATE_A_ESCORIA_PIRATA` | `DERROTAR_PIRATA` | P10 → — | 1072 / 1076 |
| CARTA-MISSAO-13 | Reunir informação | `REUNIR_INFORMACAO` | `ACAO_PORTO` | P01 → P02 | 1080 / 1084 |
| CARTA-MISSAO-14 | Siga o caminho | `SIGA_O_CAMINHO` | `RASTREAR_NO_MAR` | P08 → pirata | 1090 / 1094 |
| CARTA-MISSAO-15 | Carta inglesa de corso | `CARTA_INGLESA_DE_CORSO` | `DERROTAR_EMBARCACAO` | P14 → — | 1099 / 1103 |
| CARTA-MISSAO-16 | Postos comerciais holandeses | `POSTOS_COMERCIAIS_HOLANDESES` | `PROGRESSO_EM_PORTOS` | P12 → P12 | 1109 / 1113 |
| CARTA-MISSAO-17 | Fraude suja | `FRAUDE_SUJA` | `COMBATE_TRIPULACAO` | P09 → — | 1120 / 1124 |
| CARTA-MISSAO-18 | Colonos em perigo | `COLONOS_EM_PERIGO` | `COMBATE_TRIPULACAO` | P07 → — | 1131 / 1135 |
| CARTA-MISSAO-19 | Carga preciosa | `CARGA_PRECIOSA` | `TRANSPORTE_ENTRE_PORTOS` | P01 → P14 ou porto francês | 1142 / 1146 |
| CARTA-MISSAO-20 | Lilly livre | `LILLY_LIVRE` | `COMBATE_TRIPULACAO` | P15 → — | 1155 / 1159 |
| CARTA-MISSAO-21 | Contratador de navio | `CONTRATADOR_DE_NAVIO` | `VENDA` | P03 → P03 | 1164 / 1168 |
| CARTA-MISSAO-22 | Transporte de prisioneiro | `TRANSPORTE_DE_PRISIONEIRO` | `TRANSPORTE_ENTRE_PORTOS` | P09 → P01 | 1174 / 1178 |
| CARTA-MISSAO-23 | Escolta real | `ESCOLTA_REAL` | `TRANSPORTE_ENTRE_PORTOS` | P11 → P02 | 1183 / 1187 |
| CARTA-MISSAO-24 | Intimidar estaleiro | `INTIMIDAR_ESTALEIRO` | `ACAO_PORTO` | P16 → P16 | 1193 / 1197 |
| CARTA-MISSAO-25 | O perito | `O_PERITO` | `VENDA` | P06 → P06 | 1203 / 1207 |

Distribuição por `TipoConclusaoMissao` (25 cartas):

| Tipo | Qtd. | Códigos |
|---|---:|---|
| `ACAO_PORTO` | 3 | `CONTRABANDO_DE_ARMAS`, `REUNIR_INFORMACAO`, `INTIMIDAR_ESTALEIRO` |
| `RASTREAR_NO_MAR` | 2 | `FLORA_DE_FAUNA`, `SIGA_O_CAMINHO` |
| `DERROTAR_EMBARCACAO` | 5 | `CARTA_HOLANDESA_DE_CORSO`, `CARTA_FRANCESA_DE_CORSO`, `REUNIR_PODER`, `CARTA_ESPANHOLA_DE_CORSO`, `CARTA_INGLESA_DE_CORSO` |
| `DERROTAR_PIRATA` | 1 | `MATE_A_ESCORIA_PIRATA` |
| `ATAQUE_MERCANTE` | 1 | `DATA_PROIBIDA` |
| `COMBATE_TRIPULACAO` | 3 | `FRAUDE_SUJA`, `COLONOS_EM_PERIGO`, `LILLY_LIVRE` |
| `VENDA` | 2 | `CONTRATADOR_DE_NAVIO`, `O_PERITO` |
| `TRANSPORTE_ENTRE_PORTOS` | 5 | `CACADO`, `MAGIA_NEGRA`, `CARGA_PRECIOSA`, `TRANSPORTE_DE_PRISIONEIRO`, `ESCOLTA_REAL` |
| `SEQUENCIA_DE_TESTES` | 1 | `O_PAI_DA_DESCULPA` |
| `CONTAGEM_DE_BONUS` | 1 | `MERCADORES_FRANCESES_DEVEM_MORRER` |
| `PROGRESSO_EM_PORTOS` | 1 | `POSTOS_COMERCIAIS_HOLANDESES` |

### 3. Pontos inline fora do dispatcher de porto (`EfeitoCarta.X.equals(...)` / `switch`)

Todos os pontos de regra por código encontrados no repositório (grep nos 25
códigos; sem ocorrências em literais fora de `EfeitoCarta`):

- **Reivindicação (`reivindicarMissaoPorto`, 5392–5500):**
  - `FRAUDE_SUJA` → exige 12 ouros na reivindicação (5418–5421).
  - `CARGA_PRECIOSA` → exige e desconta `seguro-ouro` (5423–5427; débito
    5451–5456).
  - `VISITA_AO_MARQUES` (rumor, fora da família) isenta o teste de
    Influência em porto francês (5429–5431).
  - `MISSAO_ESCOLHA_*` quando já existe missão ativa (5480–5496).
- **Conclusão por ação de porto (`concluirMissaoPorto`, 5512–5622):**
  - `INTIMIDAR_ESTALEIRO` desvia para `concluirIntimidarEstaleiro`
    (5533–5535).
  - `CARGA_PRECIOSA` permite opção A (porto de conclusão) ou porto francês
    (5536–5545) e troca recompensa/nacão (5564–5570, 5598–5599).
  - `POSTOS_COMERCIAIS_HOLANDESES` exige 4 postos antes de concluir
    (5550–5556) e reporta `postos` (5616–5618).
  - `OURO_DE_CONCLUSAO` genérica para `recompensa-por-espaco-carga`
    (`ouroConclusaoMissao`, 5722–5731) atende `CONTRABANDO_DE_ARMAS`.
- **Progresso de missão (`executarProgressoMissao`, 5339–5390):**
  - Somente `POSTOS_COMERCIAIS_HOLANDESES` (5346–5349); porto não holandês
    (5350–5353), limite de postos (5355–5361), porto distinto (5362–5364),
    teste de Influência e pagamento por posto (5366–5375).
- **Prazo (`verificarPrazoMissoes`, 5236–5256; chamada em 902):**
  - `ESCOLTA_REAL` recebe +1 recompensa espanhola quando o prazo expira
    (5253–5255); demais códigos apenas falham.
- **Rastreio (`concluirRastreio`, 1914–1958):**
  - `SIGA_O_CAMINHO` conclui via ramo alternativo ao rastrear um jogador
    pirata com sucesso (1950–1957), vinculado à isenção de `conclusao-zona`
    em `Missao.motivoPlaceholder` (`Missao.java:87–90`).
  - `FLORA_DE_FAUNA` usa o ramo genérico de `RASTREAR_NO_MAR` com
    `conclusao-zona` e `recompensa-por-sucesso` (1927–1948), sem `if` por
    código.
- **Ataque mercante (`iniciarAtaqueMercante` 2120–2179;
  `resolverAtaqueMercante` 2550–2751):**
  - `DATA_PROIBIDA` suspende a recompensa da ação no início do ataque
    (2161–2166) e suspende a glória de saque ≥12 (2703–2704); conclui no
    sucesso com `recompensaOuro` (2745–2748).
  - `MERCADORES_FRANCESES_DEVEM_MORRER` dá +5 por mercador francês
    (2680–2682), incrementa contador e conclui em 3 eventos (2694–2701).
  - `nacaoCorsaria` dá +3 (`bonus-ouro`) contra outra nação no ataque
    mercante (2684–2687).
  - `FRAUDE_SUJA` etc. não aparecem aqui; as cartas corsárias também não
    implementam "navios ignoram o jogador" (ver pendências).
- **Venda (`executarVendaPorto`, 3172–3405):**
  - `O_PERITO`: venda de ESPECIARIAS com `origem-carga` igual ao metadado
    (3214–3215, 3237–3246, 3339–3341).
  - `CONTRATADOR_DE_NAVIO`: venda de MADEIRA no porto local, +3 por carta
    (3216–3217, 3240–3241, 3262–3267, 3339–3341).
  - Ambos reportam `missao`/`missaoConcluida` (3383–3384).
- **Compra de modificação (`executarCompraModificacao`, 4097–4145):**
  - `INTIMIDAR_ESTALEIRO` reduz modificação para 1 ouro via
    `possuiBeneficioMissao` (4137–4139).
- **Combate de tripulação (`concluirMissaoPorCombateTripulacao`,
  11912–11921; chamado em 11896 e 11931):**
  - `FRAUDE_SUJA` remove 1 recompensa inglesa (11917–11918); demais
    `COMBATE_TRIPULACAO` pagam `recompensaOuro` (11920).
- **Derrota de pirata/embarcação:**
  - `concluirMissaoPorDerrotaPirata` (13697–13703), acionado em
    `concederPremioDerrotaJogadorPirata` (13644) e
    `concederPremioDerrotaNpcPirata` (13675), paga `recompensaOuro`.
  - `concluirMissoesPorDerrotaEmbarcacao` (13705–13711), acionado em
    `processarMorteJogador` (12059), nos dois prêmios de pirata (13645,
    13676), paga `recompensaOuro` (normalmente 0 nas cartas corsárias).
  - `MERCADORES_FRANCESES_DEVEM_MORRER` também recebe evento em
    `concederBonusMercadoresFranceses` (13713–13730), chamado por
    `processarMorteJogador` ao derrotar jogador francês não pirata
    (12058–12064).
- **Pós-conclusão (`aplicarConclusaoMissao`, 5752–5769):**
  - `acionarUmEmpregadorDesesperado` não dispara para
    `MATE_A_ESCORIA_PIRATA` (5772–5774).
- **Recompensa de nação (`adicionarRecompensa`, 13602–13606):**
  - Qualquer recompensa da nação da carta de corso faz `falharMissao`
    (13603–13605); `nacaoCorsaria` é o `switch` das 4 cartas corsárias
    (5258–5269).
- **Prazo/configuração:**
  - `atribuirMissaoEExporNova` lê `prazo-acoes` ao reivindicar
    (5304–5306); `adicionarCartaMissaoTeste` faz o mesmo em modo teste
    (8561–8563).
- **Descarte de posses:** ao morrer, a missão ativa do capitão é descartada
  em `descartarPossesDoCapitao` (12120–12123).
- **Visão JSON privada (`missaoPrivadaJson`, 9265–9292):**
  - `POSTOS_COMERCIAIS_HOLANDESES` (9268) expõe `postosEstabelecidos`,
    `postosNecessarios`, `portosComPostos` (9281–9285).
  - `MERCADORES_FRANCESES_DEVEM_MORRER` (9269–9270) expõe
    `eventosConcluidos`, `eventosNecessarios` (9287–9289).
- **Modo teste:** card type `MISSAO` permitido em 8474 e adicionado via
  `adicionarCartaMissaoTeste` (8538–8567).

### 4. (a) Máquina genérica de missão

- **Estado e sincronização:** `missoes` (629), `contadorMissaoPorChave`
  (630), `prazoMissaoPorChave` (631), `portosMissaoPorChave` (632),
  `origemCargaPorChave` (633), `beneficiosMissao` (634) e
  `missoesInicializadas` (687). `sincronizarMissoes` (5128–5145) inicializa
  as missões a partir de `preparacao.missoesReveladas()` e expõe ao tabuleiro
  somente `DISPONIVEL`/`REIVINDICADA` (5139–5143, via
  `Tabuleiro.definirMissoesReveladas`, `Tabuleiro.java:569–570`).
  Os helpers de chave/contadores/prazo/postos/origem/benefício estão em
  5147–5234; `limparEstadoMissao` (5198–5203) remove contador, prazo e postos.
- **Mesa/baralho:** `Preparacao.MISSOES_REVELADAS = 2`
  (`Preparacao.java:37`); `distribuirMesa` retira 2 missões do baralho
  (260–282); `revelarMissaoDoBaralho` (1144–1148) compra uma missão e a
  expõe; `missoesReveladas` (1136–1138). `Preparacao` serializa as missões
  reveladas em 862–887.
- **Ciclo de status:** `Missao.Status` (`Missao.java:16–18`), com
  `reivindicar`/`liberar`/`concluir`/`descartar` (151–172) e
  `podeTentar`/`registrarFalha` (139–149). Só há uma missão ativa por
  jogador (`missaoAtivaDoJogador`, 5160–5168; a segunda exige escolha).
- **Reivindicação genérica:** `executarMissaoPorto` (5318–5337) roteia
  `REIVINDICAR`/`CONCLUIR`/`PROGRESSO`; entrada pela ação de porto
  `AcaoPorto.ATIVIDADE_MISSAO` em `executarAcaoPorto` (2940). Valida missão
  exposta/disponível, dados provisórios (`motivoPlaceholder`), porto de
  reivindicação, atividade não usada, tentativa no mesmo turno, e executa
  teste de `pericia` do catálogo (5433–5448) — falha mantém a missão
  disponível e registra falha no turno. `visitaMarques` isenta Influência em
  porto francês (5429–5431). Na atribuição, define prazo se houver
  `prazo-acoes`, revela a próxima missão e publica evento
  `MISSAO_REVELADA` (`atribuirMissaoEExporNova`, 5302–5316).
- **Conclusão genérica em porto:** `concluirMissaoPorto` (5512–5622) aceita
  apenas `ACAO_PORTO`, `TRANSPORTE_ENTRE_PORTOS`, `SEQUENCIA_DE_TESTES` e
  `PROGRESSO_EM_PORTOS` (5525–5531); valida dados provisórios, porto/local de
  conclusão (5546–5549), postos e atividade; paga
  `ouroConclusaoMissao` (5722–5731; soma `recompensaOuro` mais
  `recompensa-por-espaco-carga × capacidade`), aplica opções de
  `CARGA_PRECIOSA`, valida e entrega `recompensa-rumor` (5573–5595),
  entrega `recompensa-carga` (5596–5597), adiciona recompensa de nação se
  prevista (5598–5599) e chama `aplicarConclusaoMissao` (5601).
- **Conclusão comum:** `aplicarConclusaoMissao` (5752–5769) soma o ouro,
  marca `CONCLUIDA`, limpa contadores/prazo/postos, sincroniza, concede
  glória pública (`MotivoGloria.MISSAO_CONCLUIDA`), publica evento/mensagem
  `MISSAO` e dispara `acionarUmEmpregadorDesesperado` (5771–5799).
  `preencherConclusaoMissao` (5801–5812) preenche o JSON de resultado.
- **Falha genérica:** `falharMissao` (5815–5829) descarta a missão e limpa
  estado, salvo metadado `mantem-em-falha=true` (5816), que apenas registra
  falha no turno e mantém a missão reivindicada. `missaoAtivaDoTipo`
  (5831–5838) só devolve missão se o tipo de conclusão coincidir e os dados
  forem aplicáveis.
- **Prazos:** somente definidos a partir de `prazo-acoes`; a única carta com
  esse metadado é `ESCOLTA_REAL` (`prazo-acoes=6`, `cartas.xml:1187–1191`).
  `verificarPrazoMissoes` (5236–5256) é chamada em `aplicarComando` antes da
  ação de turno (902) para toda ação não livre; decrementa o restante e, ao
  ficar negativo, chama `falharMissao`; para `ESCOLTA_REAL` adiciona
  recompensa espanhola (5253–5255).
- **Ganchos de conclusão fora do porto:** rastreio (1914–1958), ataque
  mercante (2120–2179 / 2550–2751), venda (3172–3405), combate de tripulação
  (11896, 11931 → 11912), derrota de pirata/embarcação (13644/13675 →
  13697/13705; 12059) e progresso de postos (5339–5390).
- **Serialização/consumo:** `Missao.paraJson` (182–212);
  `missaoPrivadaJson` (9265–9292); `missoesPublicasJson` (9386–9388);
  `montarRecursos` (9310–9315); `Partida.missoes()` (13863–13866) e
  `missaoDoJogador` (13868–13872). `Tabuleiro` mantém `missoesReveladas`
  (`Tabuleiro.java:58`, 165, 187, 408–450, 569–570).

### 5. (b) Regras específicas por efeito

Legenda de estado: `missoes` = lista/status das missões; `ouro` = saldo;
`contadores` = `contadorMissaoPorChave`; `prazos` = `prazoMissaoPorChave`;
`postos` = `portosMissaoPorChave`; `origemCarga` =
`origemCargaPorChave`; `beneficios` = `beneficiosMissao`; `recompensas` =
`Tabuleiro.recompensa`; `cargas`/`rumores` = carga/rumores secretos.
"Janela genérica" = `MISSAO_ESCOLHA_*` (5480–5496) quando o jogador já tem
missão ativa; nenhuma carta MISSÃO abre janela própria além dessa.

| Código | Nº cartas no XML | Pontos de regra (método + linha) | Comportamento resumido | Janelas de decisão | Campos/estado tocados |
|---|---:|---|---|---|---|
| `CACADO` | 1 (CARTA-MISSAO-01) | `reivindicarMissaoPorto` 5433–5448; `concluirMissaoPorto` 5525–5562; `ouroConclusaoMissao` 5722–5731 | Transporte P04→P16; teste de Influência na reivindicação; conclusão em P16 paga 15 ouros; `TRANSPORTE_ENTRE_PORTOS` genérico. Caça pirata/NPC descritos no texto não implementados (pendências `npc-criado,se-ja-em-jogo,momento-colocacao`). | Janela genérica; sem específica | `missoes`, `ouro`, glória/eventos; sem `recompensas` |
| `FLORA_DE_FAUNA` | 1 (CARTA-MISSAO-02) | `concluirRastreio` 1927–1948; `Missao.motivoPlaceholder` `Missao.java:87–90` | `RASTREAR_NO_MAR` em Z14: sucesso paga `5 × sucessos` (`recompensa-por-sucesso`); falha chama `falharMissao` e descarta (salvo `mantem-em-falha`); Influência na reivindicação. | Janela genérica; sem específica | `missoes`, `ouro`, contadores limpos na conclusão |
| `CARTA_HOLANDESA_DE_CORSO` | 1 (CARTA-MISSAO-03) | `nacaoCorsaria` 5263; `resolverAtaqueMercante` 2684–2687; `adicionarRecompensa` 13603–13605; `concluirMissoesPorDerrotaEmbarcacao` 13705–13711 | Nação corsária = HOLANDA. Conclui ao derrotar embarcação pela máquina genérica `DERROTAR_EMBARCACAO` (0 ouro de missão); +3 ouros em ataque mercante a outra nação; ganhar recompensa HOLANDA faz falhar a missão. "Navios holandeses ignoram o jogador" não implementado; Influência na reivindicação. | Janela genérica; sem específica | `missoes`, `ouro` (bônus de ataque), `recompensas` (gatilho de falha), glória |
| `O_PAI_DA_DESCULPA` | 1 (CARTA-MISSAO-04) | `concluirMissaoPorto` 5559–5560; `concluirSequenciaTestes` 5647–5673; falha 5665 | Em P12, executa Rastrear e Influência (2 testes sempre); ambos com sucesso concluem e pagam 10 ouros; qualquer falha descarta a missão (`mantem-em-falha` não definido). Sem perícia na reivindicação. | Janela genérica; sem específica | `missoes`, `ouro`, dois testes de perícia, atividade de porto |
| `CONTRABANDO_DE_ARMAS` | 1 (CARTA-MISSAO-05) | `concluirMissaoPorto` 5525–5562; `ouroConclusaoMissao` 5722–5731 | `ACAO_PORTO` P14→P16; Influência na reivindicação; conclusão em P16 paga `5 × capacidade de carga` (`recompensa-por-espaco-carga`); sem teste adicional na conclusão. Restrição de carga/armas não modelada (pendências). | Janela genérica; sem específica | `missoes`, `ouro`, capacidade/carga do navio |
| `MAGIA_NEGRA` | 1 (CARTA-MISSAO-06) | `concluirMissaoPorto` 5525–5562, 5573–5597 | Transporte P02→P05; Influência na reivindicação; conclusão em P05 paga 5 ouros, 2 cartas de carga (`recompensa-carga`) e 1 rumor secreto (`recompensa-rumor`), sujeito a limite/baralho de rumores. Testes de Liderança por zona e custos descritos não implementados. | Janela genérica; sem específica | `missoes`, `ouro`, `cargas`, rumores secretos, baralhos de carga/rumor |
| `CARTA_FRANCESA_DE_CORSO` | 1 (CARTA-MISSAO-07) | `nacaoCorsaria` 5264; `resolverAtaqueMercante` 2684–2687; `adicionarRecompensa` 13603–13605; `concluirMissoesPorDerrotaEmbarcacao` 13705–13711 | Nação corsária = FRANÇA; mesma regra genérica de corsária (`DERROTAR_EMBARCACAO`, +3 em ataque mercante contra outra nação, falha ao ganhar recompensa francesa). Influência na reivindicação; navios ignorando jogador não implementado. | Janela genérica; sem específica | `missoes`, `ouro`, `recompensas`, glória |
| `DATA_PROIBIDA` | 1 (CARTA-MISSAO-08) | `iniciarAtaqueMercante` 2161–2166; `resolverAtaqueMercante` 2622–2624, 2703–2704, 2745–2748 | `ATAQUE_MERCANTE`: enquanto ativa, ataque mercante não gera recompensa da ação (2165) e não concede glória de saque ≥12 (2703–2704); sucesso conclui a missão pagando 5 ouros (2745–2748); fracasso não conclui. Influência na reivindicação. | Janela genérica; sem específica | `missoes`, `ouro`, `recompensas` (glória de saque suspensa), estado de ataque mercante |
| `MERCADORES_FRANCESES_DEVEM_MORRER` | 1 (CARTA-MISSAO-09) | `resolverAtaqueMercante` 2680–2682, 2694–2701; `concederBonusMercadoresFranceses` 13713–13730; chamada 12058–12064; `missaoPrivadaJson` 9269–9289 | `CONTAGEM_DE_BONUS`: +5 ouros por mercador francês saqueado ou jogador francês não pirata derrotado; incrementa `contadorMissaoPorChave` e conclui ao atingir 3 eventos, com `aplicarConclusaoMissao(..., 0)`. O `recompensa-ouro=15` do XML aparece na visão/UI, mas o pagamento é feito por evento (5×3). Influência na reivindicação. | Janela genérica; sem específica | `missoes`, `contadores`, `ouro`, glória; `missaoPrivadaJson` |
| `REUNIR_PODER` | 1 (CARTA-MISSAO-10) | `concluirMissoesPorDerrotaEmbarcacao` 13705–13711; acionamentos 12059, 13644–13645, 13675–13676 | `DERROTAR_EMBARCACAO`: conclui ao derrotar pirata/embarcação pela máquina genérica; sem `pericia` e sem `recompensa-ouro` (0 ouro, +1 glória/carta de glória via conclusão). Uso do navio Alerta Pirata/retomar navio não implementado (pendências). | Janela genérica; sem específica | `missoes`, glória; `ouro` apenas eventos genéricos |
| `CARTA_ESPANHOLA_DE_CORSO` | 1 (CARTA-MISSAO-11) | `nacaoCorsaria` 5265; `resolverAtaqueMercante` 2684–2687; `adicionarRecompensa` 13603–13605; `concluirMissoesPorDerrotaEmbarcacao` 13705–13711 | Nação corsária = ESPANHA; `DERROTAR_EMBARCACAO` genérico; +3 em ataque mercante contra outra nação; ganhar recompensa ESPANHA falha a missão; Influência na reivindicação. Regras de "navios ignoram" pendentes. | Janela genérica; sem específica | `missoes`, `ouro`, `recompensas`, glória |
| `MATE_A_ESCORIA_PIRATA` | 1 (CARTA-MISSAO-12) | `concluirMissaoPorDerrotaPirata` 13697–13703; acionamentos 13644, 13675; guarda pós-conclusão 5772–5774 | `DERROTAR_PIRATA`: conclui ao derrotar jogador pirata ou NPC pirata (`concederPremioDerrotaJogadorPirata`/`NpcPirata`), pagando 10 ouros adicionais ao prêmio do pirata. Não dispara `Um empregador desesperado` depois (5772–5774). Sem perícia na reivindicação. | Janela genérica; sem específica | `missoes`, `ouro`, glória; rumores secretos (sem consumo do rumor `UM_EMPREGADOR_DESESPERADO`) |
| `REUNIR_INFORMACAO` | 1 (CARTA-MISSAO-13) | `concluirMissaoPorto` 5525–5562, 5573–5597 | `ACAO_PORTO` P01→P02; Influência na reivindicação; conclusão em P02 paga 10 ouros e 1 rumor secreto (`recompensa-rumor`), com validação de limite/baralho de rumores. Limite de rumores é o pendente `limite-rumores`. | Janela genérica; sem específica | `missoes`, `ouro`, rumores secretos, baralho de rumor |
| `SIGA_O_CAMINHO` | 1 (CARTA-MISSAO-14) | `concluirRastreio` 1927–1958; isenção de zona `Missao.java:87–90` | `RASTREAR_NO_MAR` sem `conclusao-zona`: conclui no ramo alternativo quando o Rastrear tem sucesso contra jogador pirata (1950–1957), pagando 10 ouros. Não exige porto nem teste na reivindicação (sem `pericia`). Encontro/luta com navio espanhol descrito não implementado. | Janela genérica; sem específica | `missoes`, `ouro`, glória; estado de Rastreio/alvo |
| `CARTA_INGLESA_DE_CORSO` | 1 (CARTA-MISSAO-15) | `nacaoCorsaria` 5266; `resolverAtaqueMercante` 2684–2687; `adicionarRecompensa` 13603–13605; `concluirMissoesPorDerrotaEmbarcacao` 13705–13711 | Nação corsária = INGLATERRA; `DERROTAR_EMBARCACAO` genérico; +3 em ataque mercante contra outra nação; ganhar recompensa INGLATERRA falha a missão; Influência na reivindicação. | Janela genérica; sem específica | `missoes`, `ouro`, `recompensas`, glória |
| `POSTOS_COMERCIAIS_HOLANDESES` | 1 (CARTA-MISSAO-16) | `executarProgressoMissao` 5339–5390; `concluirMissaoPorto` 5550–5556, 5616–5618; `missaoPrivadaJson` 9268–9285 | `PROGRESSO_EM_PORTOS` P12→P12: somente esta missão aceita operação `PROGRESSO`; estabelece posto em porto não holandês distinto (até 4) via Influência, pagando 5 por posto; conclusão em P12 exige 4 postos e paga 20 ouros. O `pericia=INFLUENCIA` do XML é testado na reivindicação (5434); o progresso testa Influência novamente. | Janela genérica; sem específica | `missoes`, `postos` (`portosMissaoPorChave`), `ouro`, atividade portuária, `missaoPrivadaJson` |
| `FRAUDE_SUJA` | 1 (CARTA-MISSAO-17) | `reivindicarMissaoPorto` 5418–5421; `concluirMissaoPorCombateTripulacao` 11912–11921; `concluirMissaoPorCombateTripulacao` chamado 11896/11931 | `COMBATE_TRIPULACAO` P09: exige ≥12 ouros na reivindicação (não desconta; pendência `pagamento-12-ouros`), testa Influência; venceu combate de tripulação, remove 1 recompensa INGLATERRA e paga 10 ouros. Stats do adversário (`adversario-tripulacao`/`lideranca`) não são lidas pelo domínio da missão. | Janela genérica; sem específica | `missoes`, `ouro`, `recompensas` (INGLATERRA −1), glória; estado de combate de tripulação |
| `COLONOS_EM_PERIGO` | 1 (CARTA-MISSAO-18) | `concluirMissaoPorCombateTripulacao` 11912–11921 (11920) | `COMBATE_TRIPULACAO` P07: Influência na reivindicação; vencer combate de tripulação conclui e paga 10 ouros. Texto cita sobreviver e atividades em Santo Domingo; regras específicas pendentes. | Janela genérica; sem específica | `missoes`, `ouro`, glória; estado de combate |
| `CARGA_PRECIOSA` | 1 (CARTA-MISSAO-19) | `reivindicarMissaoPorto` 5423–5427, 5451–5456; `concluirMissaoPorto` 5536–5545, 5564–5570, 5598–5599; UI `TabuleiroPanel.java:2005` | `TRANSPORTE_ENTRE_PORTOS` P01→P14 ou porto francês: paga seguro de 15 ouros na reivindicação (após passar Influência); em P14 (opção A) paga 35; em porto francês (opção B) paga 25 e +1 recompensa INGLATERRA. Sem carga de joias nem perda de capacidade modelada (pendências). | Janela genérica; sem específica | `missoes`, `ouro`, `recompensas` (INGLATERRA), glória; nem `cargas` |
| `LILLY_LIVRE` | 1 (CARTA-MISSAO-20) | `concluirMissaoPorCombateTripulacao` 11912–11921 (11920) | `COMBATE_TRIPULACAO` P15: Influência na reivindicação; vencer combate de tripulação conclui e paga 15 ouros. Rodadas de combate/fuga específicas não implementadas (pendência `rodadas-combate,detalhes-fuga`). | Janela genérica; sem específica | `missoes`, `ouro`, glória; estado de combate |
| `CONTRATADOR_DE_NAVIO` | 1 (CARTA-MISSAO-21) | `executarVendaPorto` 3212–3217, 3237–3241, 3262–3267, 3339–3341, 3383–3384 | `VENDA` P03: sem perícia; vender carta MADEIRA no porto local dá +3 ouros por carta (`bonus-por-carta`) e conclui a missão na primeira venda elegível (`aplicarConclusaoMissao(...,0)`). Venda de madeira recomprada/troca de demanda pendentes. | Janela genérica; sem específica | `missoes`, `ouro` (bônus por carta), `cargas`, `origemCarga`; sem `recompensas` |
| `TRANSPORTE_DE_PRISIONEIRO` | 1 (CARTA-MISSAO-22) | `concluirMissaoPorto` 5525–5562; `ouroConclusaoMissao` 5722–5731 | `TRANSPORTE_ENTRE_PORTOS` P09→P01: Influência na reivindicação; conclusão em P01 paga 10 ouros. Frequência/duração/proteção e custos descritos pendentes. | Janela genérica; sem específica | `missoes`, `ouro`, glória |
| `ESCOLTA_REAL` | 1 (CARTA-MISSAO-23) | `verificarPrazoMissoes` 5236–5256; chamada 902; `atribuirMissaoEExporNova` 5304–5306; `concluirMissaoPorto` 5525–5562; `ouroConclusaoMissao` 5722–5731 | `TRANSPORTE_ENTRE_PORTOS` P11→P02: Influência na reivindicação; prazo `prazo-acoes=6` (única carta com prazo); conclusão em P02 paga 20 ouros; expiração do prazo falha a missão e adiciona +1 recompensa ESPANHA (5253–5255). | Janela genérica; sem específica | `missoes`, `prazos`, `ouro`, `recompensas` (ESPANHA ao expirar), glória |
| `INTIMIDAR_ESTALEIRO` | 1 (CARTA-MISSAO-24) | `concluirMissaoPorto` 5533–5535; `concluirIntimidarEstaleiro` 5676–5720; `executarCompraModificacao` 4137–4139; UI `TelaResolucaoMissao.java:693` | `ACAO_PORTO` P16→P16: desvia antes da validação genérica de porto; testa Influência (`teste-conclusao`), sempre adiciona +1 recompensa ESPANHA (também na falha), move o navio para o mar (`foraDoPorto`) e, em sucesso, ativa benefício permanente `INTIMIDAR_ESTALEIRO` (modificações por 1 ouro) e conclui; falha descarta. | Janela genérica; sem específica | `missoes`, `ouro` (0), `recompensas` (ESPANHA), `beneficios` (`beneficiosMissao`), posição do navio, atividade portuária |
| `O_PERITO` | 1 (CARTA-MISSAO-25) | `executarVendaPorto` 3212–3215, 3237–3246, 3339–3341, 3383–3384 | `VENDA` P06: sem perícia; vender ESPECIARIAS cuja `origem-carga` seja P12 (Curaçao) no porto local substitui o preço por 9 ouros (`valor-por-carta`) e conclui a missão na primeira venda elegível (`aplicarConclusaoMissao(...,0)`). Venda de outras cargas/pontuação de demanda pendentes. | Janela genérica; sem específica | `missoes`, `ouro` (preço 9), `cargas`, `origemCarga`, baralho de carga |

### 6. `nacaoCorsaria` — nação determinada pelo código

- **Definição:** `Partida.nacaoCorsaria(Missao)` (5258–5269) devolve `null`
  se `missao == null`; `switch` sobre `missao.detalhes().efeito().codigo()`:
  - `CARTA_HOLANDESA_DE_CORSO` → `Nacao.HOLANDA` (5263)
  - `CARTA_FRANCESA_DE_CORSO` → `Nacao.FRANCA` (5264)
  - `CARTA_ESPANHOLA_DE_CORSO` → `Nacao.ESPANHA` (5265)
  - `CARTA_INGLESA_DE_CORSO` → `Nacao.INGLATERRA` (5266)
  - `default` → `null` (5267).
- **Chamada 1 — ataque mercante:** em `resolverAtaqueMercante`
  (2684–2687), no bloco de bônus de missão após saque bem-sucedido
  (`missaoBonus = sucesso ? missaoAtivaDoJogador(jogadorId) : null`, 2677).
  Se a nação corsária existir e `ataque.nacionalidade != corsaria`, soma
  `parametroInteiro("bonus-ouro", 0)` (3 ouros nas 4 cartas) a
  `bonusMissao`; o valor é adicionado ao ouro em 2691–2692. Não há bônus em
  combate naval fora do ataque mercante no código atual.
- **Chamada 2 — recompensa:** em `adicionarRecompensa`
  (13602–13606), depois de aplicar a recompensa e registrar eventos/mensagens,
  se houver missão ativa do jogador com nação corsária igual à nação
  recompensada, `falharMissao(missaoCorsaria, jogadorId, "recompensa ...")`.
  Ou seja, ganhar recompensa da própria nação da carta de corso encerra a
  missão (com descarte/limpeza de estado).
- **Cartas envolvidas:** somente as quatro cartas de corso (CARTA-MISSAO-03,
  -07, -11, -15). `nacaoCorsaria` não é chamado para as demais 21 cartas
  MISSÃO (retorna `null` no `default`).
- **Gaps:** o texto do catálogo promete "navios da nação ignoram o jogador";
  não há verificação equivalente em `Partida` para combate/ataque a navio
  fora de `resolverAtaqueMercante`, e as pendências `alcance-navios-da-*` e
  `bonus-com-saque` permanecem abertas. A conclusão das cartas corsárias é
  feita por `concluirMissoesPorDerrotaEmbarcacao` (13705–13711), sem
  validação adicional de nação do alvo.

### 7. Prazos, recompensas e efeitos colaterais por código

- **Prazos:** somente `ESCOLTA_REAL` (`prazo-acoes=6`,
  `cartas.xml:1187–1191`) define `prazoMissaoPorChave` via
  `atribuirMissaoEExporNova` (5304–5306) e `adicionarCartaMissaoTeste`
  (8561–8563). `verificarPrazoMissoes` (5236–5256) chamado em 902 a cada
  ação não livre de turno (antes da ação): decrementa; ao ficar negativo,
  `falharMissao` descarta (sem `mantem-em-falha` na carta) e, por ser
  `ESCOLTA_REAL`, chama `adicionarRecompensa(..., ESPANHA, 1, "MISSAO:...")`
  (5253–5255). A recompensa espanhola também é aplicada na falha de teste em
  `concluirIntimidarEstaleiro` (5690), independentemente do sucesso.
- **Recompensas de ouro na conclusão:** `ouroConclusaoMissao` (5722–5731)
  paga `detalhes.recompensaOuro()` mais
  `recompensa-por-espaco-carga × capacidade` (usado por
  `CONTRABANDO_DE_ARMAS`; capacidade lida de `capacidadeDeCarga`, 5726–5728).
  Cartas com `recompensa-ouro` XML: 01=15, 04=10, 06=5, 08=5, 09=15,
  12=10, 13=10, 14=10, 16=20, 17=10, 18=10, 20=15, 22=10, 23=20 (02 e 05
  usam metadados por sucesso/espaço; 03/07/10/11/15/19/21/24/25 sem
  `recompensa-ouro`; 09 paga por evento e conclui com 0 em 2700/13729).
- **Recompensas não monetárias:**
  - `MAGIA_NEGRA`: 2 cartas de carga (`recompensa-carga`) e 1 rumor
    (`recompensa-rumor`) em 5596–5597, 5573–5595 (com checagem de limite e
    baralho de rumores em 5573–5583).
  - `REUNIR_INFORMACAO`: 1 rumor secreto (`recompensa-rumor`) em 5573–5595.
  - `CARGA_PRECIOSA`: opção A 35 ou opção B 25 ouros + recompensa INGLATERRA
    (5564–5570, 5598–5599); na reivindicação desconta seguro 15 (5423–5427,
    5451–5456).
  - `FRAUDE_SUJA`: remove 1 recompensa INGLATERRA (11917–11918).
  - `INTIMIDAR_ESTALEIRO`: +1 recompensa ESPANHA e benefício de modificação
    por 1 ouro (5688–5705; aplicação do benefício 4137–4139).
  - `MATE_A_ESCORIA_PIRATA`: 10 ouros adicionais ao prêmio de pirata (13702).
  - `PREMIOS de pirata` e `premioElegivel` são externos à missão; a
    conclusão `DERROTAR_PIRATA` ocorre em `concederPremioDerrotaJogadorPirata`
    (13644) e `concederPremioDerrotaNpcPirata` (13675), antes do cálculo do
    prêmio.
  - `DERROTAR_EMBARCACAO`: conclusão via `concluirMissoesPorDerrotaEmbarcacao`
    (13705–13711) paga `recompensaOuro` (0 nas 5 cartas atuais); também
    chamada em `processarMorteJogador` (12059) quando há vencedor.
- **Efeitos colaterais comuns:** toda conclusão chama
  `aplicarConclusaoMissao`, que dá +1 glória pública e carta de glória
  (`MotivoGloria.MISSAO_CONCLUIDA`, 5760–5762), removes a missão da mesa
  (status `CONCLUIDA`; filtro em `sincronizarMissoes` 5139–5143) e pode
  acionar `Um empregador desesperado` (5771–5799), exceto
  `MATE_A_ESCORIA_PIRATA` (5772). Falha genérica descarta a missão; apenas
  `mantem-em-falha=true` mantém, e nenhuma carta MISSÃO atual define esse
  metadado no XML.

### 8. Janelas de decisão usadas por MISSÃO

- **Única janela de decisão do domínio para MISSÃO:** `MISSAO_ESCOLHA_<n>`
  em `reivindicarMissaoPorto` (5480–5496), aberta via
  `abrirJanelaSuspensao` quando o jogador já possui missão reivindicada e
  tenta reivindicar outra (limite de uma missão por jogador). Opções:
  `[missaoAtual.id(), novaMissao.id()]`; escolher a nova descarta a atual e
  reivindica a nova (5486–5490); manter a atual deixa a nova disponível
  (5491–5494). Retorno imediato marca `escolhaPendente=true` e
  `missaoAtual` (5496–5499).
- **Sem janelas de decisão específicas por código MISSÃO** no domínio: os
  fluxos de rastreio, ataque mercante, venda, combate e conclusão de porto
  reutilizam janelas de outros fluxos (ex.: `MERCANTE_*`, `GLORIA_EFEITO_*`)
  ou não abrem decisão; a UI de missão (`TelaResolucaoMissao`, `TelaRelatorioMissao`)
  apenas exibe o resultado. `TelaRelatorioMissao` reconhece
  `MISSAO_ESCOLHA_*` (testes em `TelaRelatorioMissaoTest`, linhas 259–312) e
  a resposta de reivindicação (`456–462`).
- **Sem `ContextoUso`/`janelas` no XML MISSÃO:** as 25 cartas não declaram
  `janelas`; `DetalhesCarta.janelas` não participa da decisão de missão.

### 9. Consumidores externos e observações para a Fase 6

- **Domínio / catálogo:**
  - `Missao` é usado por `Partida` e `Preparacao` (transporte de baralho e
    JSON); `TipoConclusaoMissao` é usado em `Partida` e em
    `DetalhesCarta.paraJson`/`Missao.paraJson`.
  - `Preparacao`: `MISSOES_REVELADAS=2` (`Preparacao.java:37`), distribuição
    (260–282), serialização (862–887), `missoesReveladas`/`revelarMissaoDoBaralho`
    (1136–1148).
  - `Tabuleiro`: `missoesReveladas` (58, 165, 187), JSON público
    (408–450), `definirMissoesReveladas` (569–570).
  - `Partida`: `missoes()`/`missaoDoJogador` (13863–13872), `missaoPrivadaJson`
    (9265–9292), `missoesPublicasJson` (9386–9388), modo teste
    (8474, 8538–8567), descarte na morte (12120–12123), `EVENTO_MISSAO_REVELADA`
    (44 e 5311–5312).
- **Plugin (`plugin-mermar`):**
  - `TabuleiroPanel.java:2005` replica a exceção de `CARGA_PRECIOSA` para
    porto francês; menu/estado da missão ativa em 1911–1998, 2021–2030,
    2115–2147; consome `missao`/`conclusao`/`conclusaoZona`/`portosComPostos`
    da visão privada.
  - `TelaResolucaoMissao.java`: aplica/interpreta `missao` (247–300),
    monta recompensas de metadados (383–411), trata resultado de conclusão
    (519–534, 554–557), exibe `INTIMIDAR_ESTALEIRO` (693).
  - `TelaRelatorioMissao.java`: exibe recompensas e metadados (395–411),
    trata reivindicação e janela de escolha (456–470), limpa placeholders
    (254–267).
  - `CartasJogadorPanel.java:1280` adiciona missão em modo teste; linha
    1434 usa `PROGRESSO_EM_PORTOS`.
  - `MenuAcoesFlutuante.java`: 362 (menu de progresso), 467/604/1113
    (atividade `ATIVIDADE_MISSAO`); `PainelAcaoPortoModal.java:320–328`
    (aba de missão); `MermarTelaController.java:1021`; `AjudaContextual.java:460`.
- **Testes como caracterização (não alterar nesta subtarefa):**
  - `MissaoTest` (`mermar-core/.../MissaoTest.java:18`): fluxo
    reivindicar, falha/repetição, limite de missão, placeholder, requisição,
    rastreio, sequência, pirata, ação de porto, ataque mercante
    (métodos 130–400+).
  - `MissaoEfeitosTest` (`MissaoEfeitosTest.java:25`): 25 testes
    `carta01...carta25...` (231–600), um por carta oficial; helpers em
    177–229 (incluindo `partidaOficial` com catálogo real).
  - `ResolucaoMissaoTest` (`ResolucaoMissaoTest.java:19`): postos,
    conclusão, sequência, rastreio, falha/mantida, rejeições (142–320+).
  - `CatalogoSessao04Test` (`CatalogoSessao04Test.java:125–197`): afirma
    25 missões, 23 com `confirmacao-pendente`, 25 aplicáveis
    provisoriamente, e metadados de cartas específicas.
  - `ModoTestePartidaTest` (109–153): adicionar missão em modo teste via
    comando.
  - `plugin-mermar`: `TelaResolucaoMissaoTest` (180–405+),
    `TelaRelatorioMissaoTest` (158–312+), `CartasCatalogoPanelTest` /
    `CartasJogadorPanelTest` (consumo de catálogo).
- **Observações/riscos confirmados:**
  - O comentário de `cartas.xml:963` ainda diz "ainda placeholder ... nenhuma
    é automatizada", mas as 25 cartas têm `detalhes placeholder="false"` e
    `efeito-confirmado="true"` (linhas 968–1207); todas mantêm
    `<efeito-resolvido>false</efeito-resolvido>` (25 ocorrências), de modo que
    `Missao.paraJson` emite `efeitoResolvido=false` apesar de
    `efeitoConfirmado=true` (`Missao.java:189–190`).
  - `TipoConclusaoMissao` (linhas 3–7) e `mensagemConclusaoForaDoPorto`
    (5733–5742) contêm mensagens/texto desatualizados ("ainda não
    implementado") para tipos que já têm implementação (`VENDA`,
    `SEQUENCIA_DE_TESTES`, `PROGRESSO_EM_PORTOS`, rastreio etc.).
  - Metadado `requisito` (todos os 25) não é validado pelo jogo; o domínio
    usa apenas `detalhes.pericia()` para o teste de reivindicação. Condições
    textuais como `sem-recompensa-*`, `12-ouros`, `sem-recompensa` não viram
    regra executável, salvo verificações pontuais explícitas
    (`FRAUDE_SUJA`, `CARGA_PRECIOSA`).
  - `FRAUDE_SUJA` verifica 12 ouros na reivindicação, mas não debita o valor
    (`pagamento-12-ouros` pendente); adversário de combate de tripulação não é
    criado/validado pela missão (`adversario-tripulacao`/`adversario-lideranca`
    estão apenas em `Rumor.java`/UI).
  - `INTIMIDAR_ESTALEIRO` é desviado antes da validação de porto/local
    (5533–5535); o comando genérico pode concluir fora de P16, embora a UI
    restrinja pelo `localConclusao`. O benefício é armazenado permanentemente
    em `beneficiosMissao` (634, 5228–5234) sem remoção observada.
  - `O_PAI_DA_DESCULPA`, `REUNIR_PODER` e `COLONOS_EM_PERIGO` têm descrições
    que prometem comportamentos/posição/estrutura não implementados; valem
    como pontos de conferência antes de mudar o fluxo.
  - `MERCADORES_FRANCESES_DEVEM_MORRER` é a única missão `CONTAGEM_DE_BONUS`
    e seu `recompensa-ouro=15` do XML não é pago na conclusão (passa 0 em
    2700 e 13729); o pagamento é 5 por evento.
  - `DATA_PROIBIDA` só é consultada no ataque mercante via
    `missaoAtivaDoTipo(..., ATAQUE_MERCANTE)`; se outra carta futura usar
    `ATAQUE_MERCANTE`, o `if` de conclusão em 2745 não revalida o código.
  - `nacaoCorsaria` só trata as quatro cartas corsárias; o bônus é aplicado
    apenas no ataque mercante, não em combate naval/outros ataques.

### 10. Lista final de conferência (checklist)

- [ ] `CACADO` — 1 carta (CARTA-MISSAO-01) — pontos: 5512–5622 / 5722–5731
- [ ] `FLORA_DE_FAUNA` — 1 carta (CARTA-MISSAO-02) — pontos: 1927–1948
- [ ] `CARTA_HOLANDESA_DE_CORSO` — 1 carta (CARTA-MISSAO-03) — pontos: 5263, 2684–2687, 13603–13605, 13705–13711
- [ ] `O_PAI_DA_DESCULPA` — 1 carta (CARTA-MISSAO-04) — pontos: 5559–5560, 5647–5673
- [ ] `CONTRABANDO_DE_ARMAS` — 1 carta (CARTA-MISSAO-05) — pontos: 5525–5562, 5722–5731
- [ ] `MAGIA_NEGRA` — 1 carta (CARTA-MISSAO-06) — pontos: 5525–5562, 5573–5597
- [ ] `CARTA_FRANCESA_DE_CORSO` — 1 carta (CARTA-MISSAO-07) — pontos: 5264, 2684–2687, 13603–13605, 13705–13711
- [ ] `DATA_PROIBIDA` — 1 carta (CARTA-MISSAO-08) — pontos: 2161–2166, 2622–2624, 2703–2704, 2745–2748
- [ ] `MERCADORES_FRANCESES_DEVEM_MORRER` — 1 carta (CARTA-MISSAO-09) — pontos: 2680–2701, 12058–12064, 13713–13730
- [ ] `REUNIR_PODER` — 1 carta (CARTA-MISSAO-10) — pontos: 13705–13711
- [ ] `CARTA_ESPANHOLA_DE_CORSO` — 1 carta (CARTA-MISSAO-11) — pontos: 5265, 2684–2687, 13603–13605, 13705–13711
- [ ] `MATE_A_ESCORIA_PIRATA` — 1 carta (CARTA-MISSAO-12) — pontos: 13697–13703, 5772–5774
- [ ] `REUNIR_INFORMACAO` — 1 carta (CARTA-MISSAO-13) — pontos: 5525–5562, 5573–5597
- [ ] `SIGA_O_CAMINHO` — 1 carta (CARTA-MISSAO-14) — pontos: 1950–1957, Missao.java:87–90
- [ ] `CARTA_INGLESA_DE_CORSO` — 1 carta (CARTA-MISSAO-15) — pontos: 5266, 2684–2687, 13603–13605, 13705–13711
- [ ] `POSTOS_COMERCIAIS_HOLANDESES` — 1 carta (CARTA-MISSAO-16) — pontos: 5339–5390, 5550–5556, 9268–9285
- [ ] `FRAUDE_SUJA` — 1 carta (CARTA-MISSAO-17) — pontos: 5418–5421, 11912–11921
- [ ] `COLONOS_EM_PERIGO` — 1 carta (CARTA-MISSAO-18) — pontos: 11912–11921
- [ ] `CARGA_PRECIOSA` — 1 carta (CARTA-MISSAO-19) — pontos: 5423–5456, 5536–5545, 5564–5570, 5598–5599
- [ ] `LILLY_LIVRE` — 1 carta (CARTA-MISSAO-20) — pontos: 11912–11921
- [ ] `CONTRATADOR_DE_NAVIO` — 1 carta (CARTA-MISSAO-21) — pontos: 3212–3217, 3237–3267, 3339–3341
- [ ] `TRANSPORTE_DE_PRISIONEIRO` — 1 carta (CARTA-MISSAO-22) — pontos: 5512–5622
- [ ] `ESCOLTA_REAL` — 1 carta (CARTA-MISSAO-23) — pontos: 902, 5236–5256, 5304–5306, 5512–5622
- [ ] `INTIMIDAR_ESTALEIRO` — 1 carta (CARTA-MISSAO-24) — pontos: 5533–5535, 5676–5720, 4137–4139
- [ ] `O_PERITO` — 1 carta (CARTA-MISSAO-25) — pontos: 3212–3216, 3237–3246, 3339–3341

**Contagem e validação da soma:**

- 25 códigos distintos × 1 carta no XML = **25 cartas**; confirma
  `quantidade-oficial="25"` (`cartas.xml:962`) e a contagem 25 da família
  `MISSAO` (`CatalogoTest.java:41`; `CatalogoSessao04Test.java:131`).
- Códigos de teste/fora do catálogo oficial, não incluídos na soma:
  - `MISSAO_PADRAO` (`EfeitoCarta.java:12`): usado apenas em
    fixtures/testes (`FixtureMapaOficial.java:143`, `FixtureFase08.java:126`,
    `FixtureFase12.java:141`, `GloriaEspecialistaTest.java:463`).
  - `MISSAO_TESTE`: apenas no fixture
    `mermar-core/src/test/resources/mermar/catalogos/fixture-teste-cartas.xml:28`.
  - `CARTA-MISSAO-TESTE-01` (`fixture-teste-cartas.xml:25`) não é carta
    oficial.
- **Divergências registradas:** (1) comentário de `cartas.xml:963` está
  desatualizado frente a `placeholder="false"`/`efeito-confirmado="true"` e à
  implementação; (2) todos os 25 `<efeito-resolvido>` estão `false`, embora
  cadastros e testes tratem os efeitos como confirmados/provisórios;
  (3) 23 cartas têm `confirmacao-pendente` (`CARTA-MISSAO-02` e
  `CARTA-MISSAO-12` não), conforme `CatalogoSessao04Test:140–148`;
  (4) as divergências funcionais por carta acima (corsárias, `FRAUDE_SUJA`,
  `INTIMIDAR_ESTALEIRO`, `CACADO`, `MAGIA_NEGRA`, `REUNIR_PODER`,
  `COLONOS_EM_PERIGO`, `O_PAI_DA_DESCULPA`, `DATA_PROIBIDA`) devem ser
  tratadas como observações de migração, sem alterar comportamento nesta
  fase.

---
