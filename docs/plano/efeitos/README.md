# Plano de execução — Efeitos de cartas e melhorias arquiteturais (`mermar-core`)

> **Status do plano:** **concluído (Fases 1–17)** em 2026-12-27; estado final,
> decisões e pendências residuais em [`memoria.md`](memoria.md). Validação
> final: `mvn -B test` na raiz verde (mermar-core 747, mermar-rede-adapter 55,
> plugin-mermar 390, contrato de rede 13).
>
> **Parte I — Efeitos de cartas (fases 1–7):** retirar de `Partida` o
> comportamento individual dos efeitos de cartas, transformando cada efeito em
> uma estratégia sem estado indexada pelo código de `EfeitoCarta`, sem alterar
> o catálogo XML, as visões/snapshots JSON nem as garantias de placeholder e
> sigilo.
>
> **Parte II — Melhorias arquiteturais (fases 8–17):** aplicar OO, DDD e SOLID
> em outros pontos de `mermar-core` (decisões pendentes, combate, comandos
> tipados, projeções, Value Objects, estado/entidades, preparação, catálogo,
> extensibilidade e portas/erros/modo teste), também sem mudança de
> comportamento observável. Ver [`00-contexto-melhorias.md`](00-contexto-melhorias.md).

## Como o plano está organizado

| Arquivo | Papel |
|---|---|
| [`00-contexto-arquitetura.md`](00-contexto-arquitetura.md) | Decisões de desenho, situação atual, arquitetura-alvo, contratos, riscos e decisões em aberto da Parte I. Referência comum a todas as fases. |
| [`00-contexto-melhorias.md`](00-contexto-melhorias.md) | Melhorias de OO/DDD/SOLID correlatas, mapa melhoria → fase, diretrizes e não objetivos da Parte II (fases 8–17). |
| [`00-orquestracao.md`](00-orquestracao.md) | Como o agente orquestrador delega subtarefas com contexto próprio, valida resultados e mantém a memória. |
| [`memoria.md`](memoria.md) | Memória viva da execução: estado das fases, decisões, descobertas, bloqueios e handoff. |
| [`01-fase-1-inventario-e-linha-de-base.md`](01-fase-1-inventario-e-linha-de-base.md) | Fase 1: inventário código → efeito e linha de base dos testes. |
| [`02-fase-2-contratos-e-contexto.md`](02-fase-2-contratos-e-contexto.md) | Fase 2: contratos de efeito, contextos, registro e adapter, sem mudar comportamento. |
| [`03-fase-3-piloto-rumor.md`](03-fase-3-piloto-rumor.md) | Fase 3: piloto da família RUMOR (26 códigos). |
| [`04-fase-4-gloria-e-capacidades-passivas.md`](04-fase-4-gloria-e-capacidades-passivas.md) | Fase 4: família GLORIA (37 códigos) e capacidades passivas. |
| [`05-fase-5-evento.md`](05-fase-5-evento.md) | Fase 5: família EVENTO (7 códigos + `NPC_ENTRADA`). |
| [`06-fase-6-missao.md`](06-fase-6-missao.md) | Fase 6: família MISSÃO (25 códigos). |
| [`07-fase-7-consolidacao-e-limpeza.md`](07-fase-7-consolidacao-e-limpeza.md) | Fase 7: consolidação, remoção de switches/listas e validação final. |
| [`08-fase-8-decisoes-pendentes-tipadas.md`](08-fase-8-decisoes-pendentes-tipadas.md) | Fase 8: decisões pendentes e continuações tipadas (sem callbacks no agregado). |
| [`09-fase-9-combate-encapsulado.md`](09-fase-9-combate-encapsulado.md) | Fase 9: combate como máquina de estados encapsulada. |
| [`10-fase-10-comandos-tipados-e-handlers.md`](10-fase-10-comandos-tipados-e-handlers.md) | Fase 10: comandos/intenções tipados e handlers de caso de uso. |
| [`11-fase-11-projecoes-de-visao-e-snapshot.md`](11-fase-11-projecoes-de-visao-e-snapshot.md) | Fase 11: projeções de visão/snapshot fora do domínio. |
| [`12-fase-12-value-objects-e-ids-tipados.md`](12-fase-12-value-objects-e-ids-tipados.md) | Fase 12: Value Objects e IDs tipados (incremental). |
| [`13-fase-13-estado-agrupado-e-entidades.md`](13-fase-13-estado-agrupado-e-entidades.md) | Fase 13: estado agrupado e entidades mais ricas. |
| [`14-fase-14-preparacao-decomposta.md`](14-fase-14-preparacao-decomposta.md) | Fase 14: preparação decomposta (baralhos, draft, mesa, navios). |
| [`15-fase-15-catalogo-porta-e-carregadores.md`](15-fase-15-catalogo-porta-e-carregadores.md) | Fase 15: catálogo como porta e carregadores XML por arquivo. |
| [`16-fase-16-extensibilidade-dos-demais-conceitos.md`](16-fase-16-extensibilidade-dos-demais-conceitos.md) | Fase 16: extensibilidade de habilidades, especialistas, zonas, NPCs e modificações. |
| [`17-fase-17-portas-casos-de-uso-erros-e-modo-teste.md`](17-fase-17-portas-casos-de-uso-erros-e-modo-teste.md) | Fase 17: portas/casos de uso, erros tipados e isolamento do modo teste. |

Artefatos criados durante a execução (não existem ainda):

| Arquivo | Criado em | Papel |
|---|---|---|
| `inventario-efeitos.md` | Fase 1 | Mapa código → método → dispatcher → checks inline → estado, usado pelas fases seguintes para não reler `Partida` inteira. |

## Ordem de execução

As fases são sequenciais e cada uma só começa quando a anterior estiver
concluída na [`memoria.md`](memoria.md) (ou liberada explicitamente pelo
orquestrador):

1. **Fase 1** — Inventário executável e linha de base (`Etapa 0` do desenho
   original).
2. **Fase 2** — Contratos e contexto sem mudança de comportamento (`Etapa 1`).
3. **Fase 3** — Piloto RUMOR (`Etapa 2`).
4. **Fase 4** — GLORIA e capacidades passivas (`Etapa 3`).
5. **Fase 5** — EVENTO (`Etapa 4`).
6. **Fase 6** — MISSÃO (`Etapa 5`).
7. **Fase 7** — Consolidação e limpeza (`Etapa 6`).

Parte II — melhoria arquitetural (inicia após a Fase 7; pode ser antecipada só
com liberação explícita do orquestrador):

8. **Fase 8** — Decisões pendentes e continuações tipadas.
9. **Fase 9** — Combate como máquina de estados encapsulada.
10. **Fase 10** — Comandos/intenções tipados e handlers de caso de uso.
11. **Fase 11** — Projeções de visão/snapshot fora do domínio.
12. **Fase 12** — Value Objects e IDs tipados.
13. **Fase 13** — Estado agrupado e entidades mais ricas.
14. **Fase 14** — Preparação decomposta.
15. **Fase 15** — Catálogo como porta e carregadores por arquivo.
16. **Fase 16** — Extensibilidade dos demais conceitos.
17. **Fase 17** — Portas/casos de uso, erros tipados e modo teste.

## Como executar

1. No VS Code, abra um chat em **Agent mode** e cole o prompt inicial de
   [`00-orquestracao.md`](00-orquestracao.md).
2. O orquestrador lê esta pasta, consulta a [`memoria.md`](memoria.md) e delega
   cada fase/subtarefa a um chat ou subagente com contexto limpo.
3. Cada executor recebe apenas a sua subtarefa, o contexto de arquitetura, o
   trecho relevante da memória e os arquivos de código listados. Ao final,
   devolve o relatório e a atualização de memória.
4. O orquestrador valida (diff, testes, aceite da fase), consolida a memória e
   só então libera a fase seguinte.

O orquestrador **não implementa código** na conversa principal; ele prepara,
delega, revisa e integra.

## Regras não negociáveis

- Sem mudança de comportamento observável: textos, chaves de JSON, opções de
  decisão, erros, ordem de validação, consumo e descarte de cartas permanecem
  iguais.
- Dados x comportamento: cartas e catálogo XML continuam sendo dados; o
  comportamento vira estratégia por código de efeito.
- Estratégias sem estado; estado continua em `Partida`.
- Efeitos não importam `Partida` diretamente (exceto o adapter de contexto).
- `CARGA`, `MODIFICACAO` e `ARMA_ESPECIAL` permanecem orientados a dados.
- As 8 cartas de especialista de GLORIA e os códigos `RUMOR_PADRAO`/
  `RUMOR_TESTE` têm tratamento explícito; nada é inferido por nome ou texto.
- Nenhuma alteração fora do escopo da subtarefa. Precisa mudar algo fora?
  Registrar em [`memoria.md`](memoria.md) e devolver ao orquestrador.
- Parte II: `Partida` continua sendo a raiz do agregado/fronteira transacional;
  extrações são de comportamento/objetos internos e colaboradores, sem criar
  novos agregados. Cada área é migrada incrementalmente, um grupo/conceito por
  subtarefa, com os testes atuais como caracterização.

## Comandos de validação

| Escopo | Comando |
|---|---|
| Domínio (`mermar-core`) | `mvn -pl mermar-core test` |
| Plugin consumidor (`plugin-mermar`, compila também `mermar-core`/`mermar-rede`) | `mvn -pl plugin-mermar -am test` |
| Suíte completa (fechamento) | `mvn test` |

Se houver falha pré-existente na linha de base, registrá-la na memória na Fase
1 e não tratá-la como regressão das fases seguintes.

## Critérios globais de conclusão

- `Partida` não contém mais dispatch por código de carta; orquestra estado,
  visões e delegação aos registros.
- "Estar no registro" é a única definição de efeito implementado; allow-lists
  manuais removidas e consultas públicas compatíveis delegando ao registro.
- Nenhuma classe de `dominio.efeito.*` importa `Partida` fora do adapter de
  contexto.
- Suíte de `mermar-core`, testes do plugin consumidor e suíte completa verdes,
  incluindo `FronteiraDominioTest` e os testes de fluxo com `JanelaSuspensao`.
- Documentação de arquitetura atualizada com a estrutura `dominio.efeito`.

## Critérios globais de conclusão da Parte II (fases 8–17)

- Decisões pendentes modeladas sem callbacks no agregado; combate com estado e
  transições encapsulados.
- Comandos/intenções tipados e handlers de caso de uso atrás de fachada
  compatível.
- Visão/snapshot montados fora das regras de domínio, com JSON idêntico.
- Value Objects/IDs tipados aplicados nas APIs acordadas, estado agrupado e
  entidades com transições próprias.
- `Preparacao` decomposta; catálogo atrás de porta com carregadores por arquivo;
  demais conceitos (habilidades, especialistas, zonas, NPCs, modificações) em
  estratégias/capacidades registradas.
- Portas segregadas, casos de uso por trás da fachada, erros tipados
  preservando códigos/mensagens e modo teste isolado.
- Suíte completa (`mvn test`) verde sem alteração de comportamento observável.
