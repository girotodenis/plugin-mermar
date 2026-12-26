# Fase 16 — Extensibilidade dos demais conceitos

> Melhoria 9 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md). Aplica
> o padrão de estratégia/registro/capacidade das cartas a outros conceitos com
> `switch` por código em `Partida`.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md`, este arquivo, `HabilidadeCapitao.java`, `TipoEspecialista.java`,
  `CategoriaNpc.java`/`Npc.java`, `ZonaMapa.java`, `TipoModificacao.java` e
  os pontos de `switch`/`equals` correspondentes em `Partida`.
- Não ler: arquivos de outras fases.

## Pré-requisitos

- Fase 15 concluída (ou liberação explícita).
- Inventariar, por conceito, os códigos/valores e os pontos de decisão no
  agregado.

## Objetivo

- Extrair comportamento por código dos demais conceitos para estratégias e/ou
  capacidades registradas, mantendo dados no XML.
- Remover `switch`/verificações inline por código no agregado, um conceito por
  subtarefa.

## Conceitos e subtarefas sugeridas

Escolher a ordem conforme inventário; cada conceito = uma subtarefa com
validação própria.

### 16.1 — Habilidades de capitão

- Mapear efeitos provisórios de `HabilidadeCapitao` no agregado (iniciais,
  modificadores de teste, porto/proibido, rastreio, ataque mercante etc.).
- Criar estratégia/capacidade por código/efeito e registro; preservar
  parâmetros obrigatórios e `confirmada=false` (placeholders bloqueados).
- Validar: `HabilidadeCapitaoTest`, `EfeitosHabilidadesCapitaesTest`,
  `PrevisoesTest`, `PartidaTest`.

### 16.2 — Especialistas

- Migrar regras de `TipoEspecialista`/`Especialista` (incluindo cartas de
  recrutamento de GLORIA) para estratégia/capacidade própria.
- Validar: `GloriaEspecialistaTest`, `RecrutamentoTest`, `ComercioPortoTest`.

### 16.3 — Zonas do mapa

- Migrar efeitos de zona (`ZonaMapa`, `EfeitosZonasMapaTest`) para estratégia
  por zona/tipo, preservando direções e exceções.
- Validar: `EfeitosZonasMapaTest`, `MovimentoTest`, `TabuleiroTest`.

### 16.4 — NPCs e encontros

- Migrar comportamento por `CategoriaNpc`/tipo de NPC/encontro para estratégia
  registrada; preservar ativações, filas e desfechos.
- Validar: `EventoNpcTest`, `CatalogoSessao05Test`, `EfeitosZonasMapaTest`.

### 16.5 — Modificações

- Migrar comportamento por `TipoModificacao` (ex.: `CASCO_REFORCADO`) para
  capacidade por tipo, mantendo parâmetros do catálogo.
- Validar: `EstaleiroTest`, `Combate*Test`, `ComercioPortoTest`.

### 16.6 — Fechamento da fase

- Remover `switch`/verificações de código migradas em `Partida`; manter
  fachadas públicas compatíveis.
- Rodar `mvn -pl mermar-core test` e `mvn -pl plugin-mermar -am test`.
- Atualizar memória e handoff Fase 17.

## Fora de escopo

- Um "gerenciador de efeitos" genérico único para todos os conceitos.
- Alterar catálogo, regras, mensagens ou JSON.
- Eventos de domínio internos (avaliar na Fase 17 se necessário).

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- Nenhum `switch` por código dos conceitos migrados restante em `Partida`.

## Critério de aceite

- Cada conceito com estratégia/capacidade registrada e dados no XML/catálogo.
- Placeholders/invariantes preservados; testes verdes.
- `Partida` sem dispatch inline dos conceitos migrados.

## Registro na memória

- Status da Fase 16 = `concluída`.
- Conceitos migrados, conceitos adiados e motivo.
- Comandos/testes e resultado; handoff Fase 17.
