# Contexto — melhorias arquiteturais correlatas (fases 8–17)

Referência comum das fases 8–17. Complementa
[`00-contexto-arquitetura.md`](00-contexto-arquitetura.md) (fases 1–7, efeitos
de cartas) com melhorias de OO, DDD e SOLID em outros pontos de `mermar-core`.
Começam após a Fase 7, salvo antecipação explícita do orquestrador.

## Diretrizes gerais

- **Sem mudança de comportamento observável:** textos, chaves de JSON, opções de
  decisão, erros, ordem de validação e mensagens continuam iguais.
- **Incremental e por área:** um conceito/área por subtarefa, com os testes
  atuais como caracterização; nada de reescrita "big bang".
- **Agregado preservado:** `Partida` continua sendo a raiz autoritativa e a
  fronteira transacional; as extrações são de comportamento/objetos internos e
  colaboradores, não de novos agregados transacionais.
- **Sem generalização antecipada:** extrair onde há evidência de custo
  (classe grande, `switch` por código, regra duplicada, callback no estado).
- **Compatibilidade:** APIs públicas existentes podem virar fachadas finas
  delegando às novas estruturas; consumidores (`plugin-mermar`, `mermar-rede`,
  testes) não devem quebrar.
- **Testes de fronteira:** `FronteiraDominioTest` (sigilo de visões/snapshots)
  e o teste de arquitetura de `dominio.efeito` continuam obrigatórios.

## Mapa das melhorias → fases

| # | Melhoria | Evidência atual | Fase |
|---|---|---|---|
| 1 | Decisões pendentes e continuações tipadas | `decisaoPendente`, `continuacaoDecisao`/`validadorDecisao` (`BiConsumer`/`Consumer`), 34 `abrirJanelaSuspensao` | 8 |
| 2 | Combate como máquina de estados encapsulada | estado de combate dividido entre `Partida` (`etapaCombate`, `impactosPendentesCombate`, `indiceImpactoAtual`, `aposFilaImpactos`, `*NoCombate`) e `Combate`/`Tripulacao` | 9 |
| 3 | Comandos/intenções tipados e handlers de caso de uso | `IntencaoJogo` fabrica `ObjetoJson`; `Partida.aplicarComando` com cadeia de `if` por `"acao"` | 10 |
| 4 | Projeções de visão/snapshot fora do domínio | `paraJson` espalhado no domínio; `Partida` com 167 métodos públicos; `Tabuleiro.visaoPublicaJson`; `Preparacao.*Json` | 11 |
| 5 | Value Objects e IDs tipados | IDs como `String` em todo o código; `int` para ouro/recompensa/tripulação; mapas `Map<String, ...>` | 12 |
| 6 | Estado agrupado e entidades mais ricas | `Partida` com 60+ campos/mapas; `Navio`/tripulação evoluídos por troca de records em mapas na `Partida` | 13 |
| 7 | Preparação decomposta | `Preparacao` com 1.574 linhas misturando baralhos, draft, capitães, navios, posições, JSON e `synchronized` | 14 |
| 8 | Catálogo como porta e carregadores por arquivo | `CatalogoXml` com 924 linhas carregando os cinco catálogos estaticamente em `recursos` | 15 |
| 9 | Extensibilidade dos demais conceitos | `switch` por código em habilidades de capitão, especialistas, NPCs, zonas e modificações (`CASCO_REFORCADO` inline) | 16 |
| 10 | Portas/casos de uso, erros tipados e modo teste | `PortaPartida` mistura comandos/visão/sala/ciclo de vida; `ServicoPartida` com dezenas de delegações; `RegraJogoException` com códigos string; `modoTeste` e comandos de teste no agregado | 17 |

## Detalhamento

### 1. Decisões pendentes e continuações tipadas — Fase 8

- `Partida` guarda `decisaoPendente`, `continuacaoDecisao` e `validadorDecisao`
  como callbacks; fluxos abrem `JanelaSuspensao` com closures que capturam
  estado. Difícil testar isoladamente, raciocinar sobre ordem e serializar.
- Direção: objeto de domínio explícito para a decisão pendente (id, dono,
  opções, tipo/continuação tipada) e handler/estado de continuação em vez de
  lambdas no agregado. Alinhado ao `PedidoDecisao` previsto na Fase 2.

### 2. Combate como máquina de estados — Fase 9

- `Combate` calcula declarações/rolagens/impactos, mas fases, filas de impacto,
  rerrolagens, canhões/puas/ganchos usados e oportunidades vivem em `Partida`.
- Direção: encapsular estado e transições do combate em objetos de domínio
  (`Combate`/`EstadoCombate`), com `Partida` apenas orquestrando início, turnos,
  impactos resultantes e encerramento.

### 3. Comandos/intenções tipados — Fase 10

- `IntencaoJogo` cria documentos JSON soltos; `Partida.aplicarComando` valida
  sequência/idempotência, turno e decisão pendente e despacha por `if`.
- Direção: `sealed interface` de intenções com records por caso de uso; guardas
  comuns reaproveitadas e handlers de ação isolados; JSON tratado na borda.

### 4. Projeções de visão/snapshot — Fase 11

- Métodos `paraJson`/`visaoPublicaJson` no domínio misturam regra e
  serialização; `Partida` acumula construção de visão.
- Direção: projeções/assemblers (`ProjecaoVisaoPublica`, `ProjecaoVisaoPrivada`,
  snapshot de preparação/tabuleiro) na aplicação/apresentação, com as mesmas
  chaves JSON e testes de sigilo.

### 5. Value Objects e IDs tipados — Fase 12

- Troca acidental de argumentos e validação espalhada por usar `String`/`int`
  para ids e valores.
- Direção: records com invariantes (`JogadorId`, `CartaId`, `PortoId`,
  `ZonaId`, `DecisaoId`, VO de ouro/pontos), introduzidos pelas bordas e APIs
  novas primeiro; sem alterar o JSON público.

### 6. Estado agrupado e entidades mais ricas — Fase 13

- Dezenas de mapas/listas em `Partida`; transições de navio/tripulação/carga
  feitas no agregado.
- Direção: agrupar estado por subdomínio em objetos internos coesos e mover
  transições para entidades/objetos próprios (`Navio`, `Frota`, `Tripulacao`),
  mantendo `Partida` como raiz e preservando o snapshot.

### 7. Preparação decomposta — Fase 14

- `Preparacao` concentra baralhos/descarte, draft, capitães, escolha de navio,
  posições, glória, ouro, JSON e sincronização.
- Direção: compor `Preparacao` com `Baralhos`, `DraftCapitaes`,
  `SelecaoNavios`, `MesaInicial`; novos baralhos/modos deixam de alterar uma
  classe só.

### 8. Catálogo: porta e carregadores — Fase 15

- `CatalogoXml` carrega tudo em um arquivo estático; domínio não depende de um
  port; testes usam fixtures XML.
- Direção: porta de catálogo (`FonteCatalogo`/`RepositorioCatalogo`), adapter XML
  por arquivo/agregado, validação na carga; catálogo em memória para testes.

### 9. Extensibilidade dos demais conceitos — Fase 16

- Mesmo padrão de dispatch por código em habilidades de capitão
  (`HabilidadeCapitao`), especialistas (`TipoEspecialista`), NPCs
  (`CategoriaNpc`), zonas (`ZonaMapa`) e modificações (`TipoModificacao`,
  ex.: `CASCO_REFORCADO`).
- Direção: dados no XML, comportamento em estratégia/capacidade registrada por
  conceito; evitar um "gerenciador de efeitos" genérico único.

### 10. Portas, casos de uso, erros e modo teste — Fase 17

- `PortaPartida` agrupa comandos, visão, sala, observação e ciclo de vida;
  `ServicoPartida` é uma fachada com dezenas de métodos; erros usam strings;
  comandos de teste ficam no agregado de produção.
- Direção: segregar portas (ISP), fachada fina sobre casos de uso/handlers,
  erro de domínio tipado preservando códigos/mensagens e harness de modo teste
  isolado.

## Não objetivos

- Criar novos agregados transacionais ou separar a persistência/snapshot agora.
- Reescrever a UI, o protocolo de rede ou o catálogo XML.
- Generalizar áreas estáveis só por simetria.
- Introduzir eventos de domínio internos sem necessidade concreta (avaliar na
  Fase 16/17 e registrar decisão em `memoria.md`).

## Decisões em aberto das fases 8–17

Registrar em [`memoria.md`](memoria.md); IDs A-005 em diante.
