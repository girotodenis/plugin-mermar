# Fase 13 — Estado agrupado e entidades mais ricas

> Melhoria 6 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md). Alto
> risco: mover estado/comportamento em `Partida` sem quebrar snapshot nem
> invariantes. Fazer um grupo por subtarefa.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md`, este arquivo, `Partida` (campos e métodos), `Navio`,
  `Tripulacao`, `Carga`, `PosicaoNavio` e `FronteiraDominioTest`.
- Não ler: arquivos de outras fases.

## Pré-requisitos

- Fase 12 concluída (ou liberação explícita).
- Inventariar campos de `Partida` por subdomínio e dependências entre eles.

## Objetivo

- Agrupar estado por subdomínio em objetos internos coesos (ex.: tesouro/fama,
  rumores, missões ativas, guerras, frota) e mover transições de entidades
  (navio/tripulação/carga) para os próprios objetos.
- Manter `Partida` como raiz do agregado, dona do snapshot e da transação.

## Subtarefas sugeridas

### 13.1 — Mapa de estado por subdomínio

- Agrupar campos/mapas atuais por área (ouro/glória, rumores, missões,
  eventos/NPCs, guerras, tabuleiro/frota, combate, decisões).
- Identificar invariantes e operações que hoje são feitas diretamente pelo
  agregado.

### 13.2 — Extrair objetos internos de estado

- Extrair grupos coesos (um por subtarefa) para objetos internos com operações
  de domínio; `Partida` delega leitura/escrita.
- Preservar mutabilidade controlada e `synchronized` do agregado; nada de
  expor coleções mutáveis.
- Manter o snapshot idêntico (getters/visão continuam produzindo o mesmo JSON).

### 13.3 — Transições de navio/tripulação/carga

- Encapsular dano/reparo/captura/mudança de navio e efeitos de tripulação em
  objetos próprios (`Navio`/`Frota`/`Carga` ou equivalentes), em vez de troca
  de records espalhada.
- Preservar limites (0..5), impactos, saque e sucessão.

### 13.4 — Validação por grupo

- Após cada grupo: `mvn -pl mermar-core test`; focar em `PartidaTest`,
  `PartidaVisaoTest`, `TabuleiroTest`, `MovimentoTest`, `SaqueSucessaoTest`,
  `SucessaoLoteTest`, `Combate*Test`, `ComercioPortoTest`.
- Ao final: `mvn -pl plugin-mermar -am test`.
- Atualizar memória e handoff Fase 14.

## Fora de escopo

- Separar a partida em múltiplos agregados transacionais.
- Alterar JSON, regras ou visibilidade de dados.

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- `FronteiraDominioTest` verde.

## Critério de aceite

- Grupos extraídos com invariantes locais e sem Coleções mutáveis expostas.
- `Partida` com menos campos/mapas soltos e sem transições de navio/carga inline.
- Snapshot/visões idênticos e testes verdes.

## Registro na memória

- Status da Fase 13 = `concluída`.
- Grupos extraídos, grupos adiados e motivo.
- Comandos/testes e resultado; handoff Fase 14.
