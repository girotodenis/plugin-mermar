# Fase 12 — Value Objects e IDs tipados

> Melhoria 5 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md).
> Incremental: introduzir tipagem forte nas bordas/APIs novas, sem reescrever
> tudo.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md`, este arquivo e classes de domínio/borda citadas.
- Não ler: arquivos de outras fases.
- Referência de estilo: records com invariantes em `Carta`, `DetalhesCarta`,
  `Navio`, `Combate.CombatenteNaval`.

## Pré-requisitos

- Fase 11 concluída (ou liberação explícita).
- Inventariar identificadores e valores escalares mais usados e pontos de
  troca acidental.

## Objetivo

- Introduzir Value Objects/IDs tipados (records com invariantes) para reduzir
  troca de argumentos e centralizar validação.
- Preservar formato JSON (ids continuam strings/valores com mesmas chaves).

## Subtarefas sugeridas

### 12.1 — Inventário e escopo inicial

- Listar ids (`jogadorId`, `partidaId`, `cartaId`, `portoId`, `zonaId`,
  `capitaoId`, `npcId`, `decisaoId`, `eventoId`) e valores (`ouro`,
  `recompensa`, `tripulacao`, pontos de impacto) com seus pontos de uso.
- Priorizar: APIs novas (camadas de efeito/contexto, comando, projeção) e
  entidades pequenas (Carta/Detalhes/...). Evitar conversão em massa de mapas
  internos de `Partida` nesta fase.

### 12.2 — Criar Value Objects

- Criar records curtos com validação (ex.: `JogadorId`, `CartaId`, `PortoId`,
  `ZonaId`, `DecisaoId`; avaliar `Ouro`/quantidades) e serialização compatível.
- Definir convenções: `value()`, `de(String)`, `equals/hashCode`, erro de
  validação consistente com o domínio.

### 12.3 — Aplicar nas bordas e APIs novas

- Usar os VOs nas interfaces criadas nas fases anteriores (contextos de efeito,
  intenções tipadas, projeções, serviços de aplicação) mantendo adaptadores para
  strings na entrada/saída.
- Atualizar testes de validação para os invariantes novos.

### 12.4 — Avaliar expansão

- Medir custo/benefício de migrar assinaturas públicas antigas e mapas internos;
  registrar decisão em `memoria.md` (expandir ou parar no escopo inicial).
- Rodar `mvn -pl mermar-core test` e `mvn -pl plugin-mermar -am test`.
- Atualizar memória e handoff Fase 13.

## Fora de escopo

- Reescrever todos os mapas/assinaturas de `Partida`.
- Alterar JSON/serialização de catálogo, snapshots ou rede.

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test` se assinaturas consumidas mudarem (com
  adaptadores preferencialmente).

## Critério de aceite

- VOs criados com invariantes e usados nas APIs acordadas.
- JSON/strings de entrada e saída inalterados.
- Decisão registrada sobre expandir ou limitar o escopo.

## Registro na memória

- Status da Fase 12 = `concluída`.
- VOs criados, onde aplicados, o que ficou fora e por quê.
- Comandos/testes e resultado; handoff Fase 13.
