# Memória de execução — pendências de catálogo (Sessão 05)

Memória viva do plano em `docs/plano/catalogo-pendencias` (orquestração:
[00-orquestracao.md](./00-orquestracao.md)). O orquestrador lê este arquivo
antes de delegar e consolida após cada subtarefa; o executor devolve um bloco
de atualização no formato da seção "Registro de execução".

Regras:

- Atualizar ao final de toda subtarefa; uma subtarefa por vez.
- Não apagar histórico: corrigir com nova entrada e referência.
- Manter a seção "Handoff para a próxima subtarefa" curta e atualizada.
- Sem segredos ou dados sensíveis.
- Estados possíveis: `pendente`, `em andamento`, `bloqueada`, `concluída`.
- Decisões deste plano continuam a numeração do plano de pedências: **D-69+**
  (D-01..D-68 pertencem a [../pedencias/00-memoria.md](../pedencias/00-memoria.md)).

## Estado atual

- **Etapa atual:** plano **aberto em 2026-12-29**. **82 cartas** têm
  pendências individuais nas famílias EVENTO (16), NPC (18), RUMOR (24),
  MODIFICACAO (12) e ARMA_ESPECIAL (12). Os tokens globais C01 foram decididos
  em D-69, D-70 e D-71; resta conferir C01 e continuar pelas tarefas específicas.
- **Contexto do plano de pedências:** T01–T47 concluídas ✅ (47/51); faltam
  T48–T51 (CARGA_PRECIOSA, TRANSPORTE_DE_PRISIONEIRO, CONTRATADOR_DE_NAVIO,
  O_PERITO), com G0 já resolvidas (D-65..D-68) e pendentes de implementação
  (o usuário pediu pausa na implementação após a T47).
- **Fora deste plano:** 14 cartas ainda têm `confirmacao-pendente` e ficam
  registradas aqui como observação — MISSAO 08, 09, 13, 16, 23, 24 e GLORIA
  01, 03, 07, 08, 23, 48, 50, 51 (todas com efeito implementado).
- **Última atualização:** 2026-12-29 (abertura do plano; commit `catalogo:
  abre plano de pendências de catálogo (Sessão 05)`).

## Status das tarefas

| Ordem | Tarefa | Cartas | Pendência(s) | Estado | Evidência / Pendência |
|---:|---|---|---|---|---|
| C01 | Tokens globais de EVENTO/NPC | EVENTO 01–16, NPC 01–18 | `direitos`, `grafia-nomes`, `significado-temporal-final-do-turno` | ◐ em andamento | G0 resolvido em D-69..D-71; conferência pendente |
| C02 | MODIFICACAO | MOD 01–12 (6 tipos) | `classificacao-individual,excecoes-locais,direitos`, `momento-reativacao` (05, 06) | ◐ em andamento | G0 resolvido em D-72; conferência pendente |
| C03 | ARMA_ESPECIAL | ARM 01–12 (3 tipos) | `distribuicao-por-tipo,detalhes-individuais,direitos` | ☐ pendente | aguarda C01 |
| C04 | NPC | NPC 01–18 | `pilha-oficial`, `momento-retorno-apos-derrota`, `rodada-de-entrada-na-carta`, `aplicacao-rastrear-por-recompensa`, `identidade-laurens-de-graaf` | ☐ pendente | aguarda C01 |
| C05 | EVENTO | EVT 01–16 (7 grupos) | tokens por grupo (ver ficha) | ☐ pendente | aguarda C01 |
| C06 | RUMOR (parte 1) | RUM 01–07, 09–12 | tokens por carta | ☐ pendente | aguarda C01 |
| C07 | RUMOR (parte 2) | RUM 13–25 | tokens por carta | ☐ pendente | aguarda C01 |

## Pendências (`confirmacao-pendente`) do plano

| Pendência | Cartas | Tarefa | Estado |
|---|---|---|---|
| `direitos` | MOD 01–12, ARM 01–12, EVT 01–16, NPC 01–18 (58) | C01 | resolvida em D-69 |
| `grafia-nomes` | EVT 01–16, NPC 01–18 (34) | C01 | resolvida em D-70 |
| `significado-temporal-final-do-turno` | EVT 01–16, NPC 01–18 (34) | C01 | resolvida em D-71 |
| `classificacao-individual,excecoes-locais` | MOD 01–12 | C02 | resolvida em D-72 |
| `momento-reativacao` | MOD 05, 06 (Casco reforçado) | C02 | resolvida em D-72 |
| `distribuicao-por-tipo,detalhes-individuais` | ARM 01–12 | C03 | ☐ aberta |
| `pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` | NPC 01–18 | C04 | ☐ aberta |
| `aplicacao-rastrear-por-recompensa` | NPC 01–03, 10–18 (12) | C04 | ☐ aberta |
| `identidade-laurens-de-graaf` | NPC 05, 09 | C04 | ☐ aberta |
| `navios-ausentes-capturados,mudanca-controle-porto,efeitos-concorrentes` | EVT 01, 02, 04, 08 (Guerra e paz) | C05 | ☐ aberta |
| `momento-pagamento,condicao-zero-recompensa,interacao-perdoes-cartas` | EVT 03, 16 (Clemência) | C05 | ☐ aberta |
| `duracao-controle,recompensas,capitaes-no-mar-npcs` | EVT 05 (Ataque em San Juan) | C05 | ☐ aberta |
| `comparacao-tempestades-iguais,eventos-aninhados,baralho-esgotado-entre-compras` | EVT 06 (Muito quieto) | C05 | ☐ aberta |
| `duracao,tratamento-fichas-sorteadas,porto-bloqueado-tripulacao-destruida` | EVT 09 (Praga) | C05 | ☐ aberta |
| `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos` | EVT 11–15 (Tempestade) | C05 | ☐ aberta |
| tokens individuais do RUMOR (46 tokens; ver `ficha-rumor.md`) | RUM 01–07, 09–25 (24) | C06, C07 | ☐ aberta |

## Decisões tomadas

| ID | Data | Decisão | Motivo | Impacto |
|---|---|---|---|---|
| D-69 | 2026-12-29 | Substituir os textos provisórios de catálogo por resumos próprios. | Decisão do usuário para os textos comuns das cartas que têm o token `direitos`. | Remove `direitos` das pendências globais (58 cartas confirmadas no XML); preserva pendências específicas e exige revisão de redação sem mudar efeitos. |
| D-70 | 2026-12-29 | Manter exatamente os nomes já usados no catálogo e em `docs/eventos.md`/`docs/rumores.md`. | Decisão do usuário para a grafia comum de EVENTO e NPC. | Remove `grafia-nomes` das 34 cartas comuns; não corrige nomes automaticamente. |
| D-71 | 2026-12-29 | “Fim da rodada” e “fim do turno” significam o fim do turno completo de todos os jogadores. Decisão corrigida pelo usuário; não usar o fim das ações de um único jogador ativo como equivalência. | Decisão do usuário sobre a janela temporal comum. | Remove `significado-temporal-final-do-turno` das 34 cartas; a conferência deve verificar se o motor usa o fim do turno completo de todos os jogadores. |
| D-72 | 2026-12-29 | Confirmar as seis regras de MODIFICACAO como descritas nas fichas e manter seus efeitos atuais. | Decisão do usuário para C02 após esclarecer que o código já implementa os efeitos. | As 12 cartas 01–12 ficam com `confirmacao-resolvida` para classificação, exceções locais e reativação do Casco reforçado; sem mudança de código nesta decisão. |

## Decisões em aberto

| ID | Pergunta | Quando decidir | Estado |
|---|---|---|---|
| E-01 | As 14 cartas fora deste plano (MISSAO 08, 09, 13, 16, 23, 24; GLORIA 01, 03, 07, 08, 23, 48, 50, 51) seguem com `confirmacao-pendente` até uma decisão posterior | quando o usuário quiser | aberta (não bloqueia C01–C07) |

## Descobertas

- **[2026-12-29]** O relatório de 2026-12-27 classifica as famílias deste plano
  como **sem lacuna de efeito** (Apêndice A: pendências de catálogo não são
  lacuna de efeito). Por isso as tarefas aqui são de **G0 + conferência**, não
  de implementação.
- **[2026-12-29]** O catálogo mantém `confirmacao-pendente` por família mesmo
  quando o texto-fonte é uma hipótese de transcrição — ex.: ARMA_ESPECIAL
  `distribuicao-por-tipo` (4/4/4), MODIFICACAO `classificacao-individual`
  (2 cópias por tipo), NPC `pilha-oficial`.
- **[2026-12-29]** `CARTA-GLORIA-70` aparece com `confirmacao-resolvida`
  (D-17), sem pendência; `CARTA-RUMOR-08` não tem pendência.

## Bloqueios e perguntas abertas

Formato ao registrar:

- **[BLOQUEIO CNNN — AAAA-MM-DD]** descrição, evidência, pergunta objetiva,
  opções consideradas, impacto de cada opção.

## Handoff para a próxima subtarefa

- **Próxima tarefa: C02 — concluir a conferência das MODIFICACAO** (ver
  `00-orquestracao.md` §1 e as fichas `ficha-evento.md` e `ficha-npc.md`).
  - **Decisões resolvidas:** D-69 (textos → resumos), D-70 (manter grafia atual),
   D-71 (“fim do turno” → fim do turno completo de todos os jogadores),
   D-72 (MODIFICACAO confirmadas como descritas nas fichas).
  - **Conferir:** código/testes das seis estratégias de MODIFICACAO e confirmar
    que não há divergência entre o efeito atual e D-72.
  - **Depois:** C03 (ARMA_ESPECIAL), C04 (NPC), C05 (EVENTO), C06/C07 (RUMOR).
- **Ler primeiro:** [README.md](./README.md),
  [00-orquestracao.md](./00-orquestracao.md) (§4 e §5), as fichas,
  `docs/relatorio-cartas-efeitos-nao-implementados.md` (seções 4–8 e Apêndice A),
  `docs/eventos.md`/`docs/rumores.md` (somente leitura).
- **Validação:** `mvn -B -pl mermar-core test`,
  `mvn -B -pl plugin-mermar -am test`; `mvn -B test` na raiz no fechamento de
  onda.

## Registro de execução

Entradas append-only, uma por subtarefa, no formato abaixo.

### [2026-12-29] Correção de D-71 — janela temporal

- Correção do usuário: “fim da rodada” e “fim do turno” significam o fim do
  turno completo de todos os jogadores.
- Não usar o fim das ações de um único jogador ativo como equivalência.
- Nenhum metadado XML foi alterado nesta correção; `D-71` já havia removido o
  token `significado-temporal-final-do-turno` das 34 cartas de EVENTO/NPC.

### [2026-12-29] C02 — decisão global G0 de MODIFICACAO

- Objetivo: registrar as decisões individuais dos seis tipos de MODIFICACAO
  confirmados pelo usuário.
- Alterações (arquivos): D-72 em `00-memoria.md`; registro preenchido nas seis
  fichas de MODIFICACAO; metadados `confirmacao-resolvida` para classificação e
  exceções locais nas cartas MOD 01–12.
- Decisões tomadas:
  - D-72: manter como oficiais as regras descritas nas fichas:
    Dormitórios extras, Velas e amarrações avançadas, Casco reforçado,
    Porão estendido, Puas e Abertura para canhão extra.
- Cobertura: MOD 01–12 sem `confirmacao-pendente` para classificação,
  exceções locais ou reativação do Casco reforçado. Nenhum código alterado nesta
  etapa.
- Próximo passo: conferir as seis estratégias com código/testes e depois aplicar
  C03 — ARMA_ESPECIAL.

### [2026-12-29] C01 — decisão global G0

- Objetivo: registrar os três tokens globais antes da implementação das famílias
  EVENTO e NPC.
- Alterações (arquivos): D-69, D-70 e D-71 em `00-memoria.md`;
  “Registro da decisão” preenchido nas fichas de EVENTO e NPC;
  metas `confirmacao-resolvida` adicionadas no catálogo XML para `direitos`,
  `grafia-nomes` e `significado-temporal-final-do-turno`.
- Decisões tomadas:
  - D-69: substituir textos provisórios por resumos próprios.
  - D-70: manter a grafia já usada no catálogo e nas fontes.
  - D-71: "fim do turno"/"fim da rodada" significa o fim do turno completo de
    todos os jogadores.
- Cobertura: `direitos` removido dos itens pendentes confirmados (58 cartas);
  `grafia-nomes` e `significado-temporal-final-do-turno` removidos das 34 cartas
  de EVENTO/NPC. Pendências específicas não foram alteradas.
- Próximo passo: conferir código/testes de C01 antes de avançar para C02/C03/C04.

### [2026-12-29] Abertura do plano — Sessão 05

- Objetivo: criar o plano de pendências de catálogo para as 82 cartas de
  EVENTO/NPC/RUMOR/MODIFICACAO/ARMA_ESPECIAL que não entraram no backlog de 72
  cartas do plano de pedências (decisão do usuário: "bloco C — novo plano").
- Alterações (arquivos): novo diretório `docs/plano/catalogo-pendencias/` com
  `README.md`, `00-orquestracao.md`, `00-memoria.md` e 12 fichas por
  tipo/família. Nenhum código de produção ou teste alterado; nenhuma pendência
  do catálogo fechada ainda.
- Inventário usado: `cartas.xml` (96 cartas com `confirmacao-pendente`, das
  quais 82 neste plano e 14 fora) e o relatório de 2026-12-27.
- Decisões tomadas: nenhuma (D-69+ reservadas — a primeira é de C01).
- Pendências/riscos: as decisões globais (`direitos`, `grafia-nomes`,
  `significado-temporal-final-do-turno`) precisam vir antes das famílias para
  não repetir pergunta; C01 bloqueia C02–C07.
- Próximo passo: C01 — perguntar os 3 tokens globais e aplicar
  `confirmacao-resolvida` nas cartas de EVENTO/NPC.
