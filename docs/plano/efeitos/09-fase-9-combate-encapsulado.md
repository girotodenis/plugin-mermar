# Fase 9 — Combate como máquina de estados encapsulada

> Melhoria 2 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md). Alta
> prioridade e alto risco: preservar ordem de fases, impactos e JSON.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md` (handoff), este arquivo, `Combate.java`, `Tripulacao.java`,
  `LocalImpacto`, `TestePericia` e os métodos de combate em `Partida`.
- Não ler: arquivos de outras fases.

## Pré-requisitos

- Fase 8 concluída (decisões tipadas), ou liberação explícita.
- Inventariar estado de combate em `Partida`: `combateAtual`, `combates`,
  `etapaCombate`, `aposFilaImpactos`, `indiceImpactoAtual`,
  `impactosPendentesCombate`, `impactosCombateAtual`,
  `locaisDestruidosNaRodada`, `ganchosUsadosNoCombate`, `puasUsadasNoCombate`,
  `usosHabilidadesNoCombate`, oportunidades e `tripulacaoCombateAtual`.

## Objetivo

- Encapsular fases, filas de impacto, rerrolagens, oportunidades e efeitos de
  estado do combate em objeto(s) de domínio próprios.
- `Partida` apenas inicia, avança turnos/etapas, aplica resultados no estado
  global e encerra o combate.

## Subtarefas sugeridas

### 9.1 — Inventário do fluxo de combate

- Mapear máquina de estados atual, ordem das etapas, pontos de decisão
  (Fase 8), impactos pendentes, dano a navio/tripulação e relatórios JSON.
- Listar o que é cálculo puro (`Combate`/`Tripulacao`) e o que é estado/efeito
  global (`Partida`).

### 9.2 — Extrair estado do combate naval

- Criar objeto de estado/máquina de estados para o combate naval, contendo
  fase atual, fila de impactos, índice, oportunidades e usos por combate.
- Mover para ele as transições hoje no agregado; `Partida` chama operações
  como iniciar/declarar/rolar/aplicar próximo impacto/finalizar.

### 9.3 — Encapsular tripulação/abordagem

- Alinhar `Tripulacao` e combate de tripulação ao mesmo desenho, sem duplicar
  estado entre `Partida` e `Tripulacao`.
- Preservar desfechos (`VITORIA_NAVAL`, `ABORDAGEM`, `VITORIA_TRIPULACAO`,
  `FUGA`, `EMPATE`, `AFUNDADO` etc.) e ordem de impactos.

### 9.4 — Validar e remover estado duplicado

- Rodar `mvn -pl mermar-core test`, com foco em `CombateNavalTest`,
  `CombateRegrasTest`, `CombateTripulacaoCompletoTest`,
  `CombateNavalOrdemImpactosTest`, `CombateNavalTempestadeDeAcoStressTest`,
  `AtaqueMercante*Test`, `EfeitosHabilidadesCapitaesTest`.
- Remover campos/métodos órfãos de combate em `Partida`.
- Atualizar memória e handoff Fase 10.

## Fora de escopo

- Alterar regras de combate, desfechos ou fórmulas.
- Mudar relatórios JSON ou telas de combate.
- Reestruturar ataque mercante (além do necessário para o combate).

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test` (tela de combate e fluxo).
- Nenhum campo de etapa/fila de impacto de combate restante em `Partida`.

## Critério de aceite

- Estado e transições do combate encapsulados no domínio do combate.
- `Partida` orquestra sem controlar índice/fila/fase diretamente.
- Ordem de impactos, desfechos e saídas JSON preservados.

## Registro na memória

- Status da Fase 9 = `concluída`.
- Estrutura criada, o que foi movido de `Partida`, testes e resultado.
- Riscos/pendências; handoff Fase 10.
