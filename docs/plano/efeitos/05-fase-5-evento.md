# Fase 5 — EVENTO (7 códigos + `NPC_ENTRADA`)

> Corresponde à "Etapa 4" do desenho original. Introduz o contexto de
> evento/NPC/encontros; `TEMPESTADE` é o maior fluxo e deve ser migrado por
> último dentro da família.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `memoria.md` (estado, decisões, handoff),
  este arquivo, a **seção EVENTO** de `inventario-efeitos.md`,
  `EfeitoEvento`/contexto/registro criados na Fase 2, `Evento.java`/
  `EventoDetalhes` e os métodos de evento em `Partida.java`.
- Não ler: arquivos das fases 1–4, 6–7 nem inventário de outras famílias.
- Preservar `ResolucaoEvento` (aplicado, placeholder bloqueado, detalhe,
  ativações) e o comportamento de evento sem código/placeholder.

## Pré-requisitos

- Fase 4 concluída na memória.
- Contexto de evento definido/estendido com o necessário (ativações, NPCs,
  encontros, guerras, portos, janelas). Se faltar operação, registrar em
  `memoria.md` antes de expandir o contexto.

## Objetivo

- Migrar `GUERRA_E_PAZ`, `CLEMENCIA`, `ATAQUE_SAN_JUAN`, `MUITO_QUIETO`,
  `FORTE_NO_CRIME`, `PRAGA`, `TEMPESTADE` e `NPC_ENTRADA`
  (`aplicarEntradaNpcEvento`) para `dominio.efeito.evento`.
- Substituir o `switch` de `aplicarEfeitoEvento` por consulta ao registro.
- Preservar o fluxo de entrada de NPC, ativações, encontros pendentes e
  janelas.

## Subtarefas sugeridas (delegação)

### 5.1 — `NPC_ENTRADA`

- Extrair `aplicarEntradaNpcEvento` para `NpcEntrada` (ou nome decidido),
  registrada para `NPC_ENTRADA`.
- Preservar ativação de NPCs, filas/pilhas (`npcsAtivos`, `pilhasNpc`),
  entradas agendadas e relatório de ativações.

### 5.2 — Efeitos simples de evento

- `CLEMENCIA`, `ATAQUE_SAN_JUAN`, `MUITO_QUIETO`, `FORTE_NO_CRIME`, `PRAGA`.
- Preservar mensagens de `ResultadoEfeito`, flags de placeholder/bloqueio e
  estado de portos/guerras/fichas/eventos.

### 5.3 — `GUERRA_E_PAZ`

- Extrair criação/encerramento de guerra, conversão de embarcações navais e
  aleatoriedade, preservando mensagens e estado de `guerras`.

### 5.4 — `TEMPESTADE`

- Migrar por último; preservar janelas de decisão, impactos, encontros NPC e
  a continuação de rodada/turnos (linhas identificadas no inventário).
- Tratar como subtarefa própria e validar com
  `CombateNavalTempestadeDeAcoStressTest` e `EfeitosZonasMapaTest`.

### 5.5 — Trocar dispatch, limpar e validar

- `aplicarEfeitoEvento` consulta o registro; código desconhecido mantém o
  resultado atual de "não implementado".
- Remover métodos privados órfãos de evento em `Partida`.
- Rodar: `EventoCartaResolucaoTest`, `EventoNpcTest`, `CatalogoSessao05Test`,
  `EfeitosZonasMapaTest`, `HabilidadeCapitaoTest` (evento TEMPESTADE),
  `CombateNavalTempestadeDeAcoStressTest`, `mvn -pl mermar-core test`.
- Atualizar memória e handoff para a Fase 6.

## Fora de escopo

- Alterar catálogo XML ou regras de NPC/além do necessário para extrair.
- Alterar `ResolucaoEvento` ou chaves JSON de evento.
- Migrar MISSÃO.

## Validação

- `mvn -pl mermar-core test`
- Testes citados acima verdes sem alterar expectativas.
- Registro de evento contém os 8 códigos (7 + `NPC_ENTRADA`).
- Nenhum `switch` de código de evento restante em `Partida`.

## Critério de aceite

- 8 códigos registrados; `aplicarEfeitoEvento` sem `switch` de códigos.
- Fluxo de NPC, encontros e `TEMPESTADE` preservados.
- Placeholder/sem código continuam com o mesmo resultado.

## Registro na memória

- Status da Fase 5 = `concluída`.
- Classes criadas, extensões do contexto de evento, métodos removidos.
- Comandos/testes e resultado.
- Handoff para a Fase 6 (inventário MISSÃO + arquivo da Fase 6).
