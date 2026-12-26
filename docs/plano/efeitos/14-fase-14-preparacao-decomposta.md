# Fase 14 — Preparação decomposta

> Melhoria 7 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md).
> `Preparacao` tem 1.574 linhas misturando baralhos, draft, capitães, navios,
> posições, JSON e sincronização.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md`, este arquivo, `Preparacao.java`, `Catalogo`, `Ficha`, `Carta`,
  `Capitao`, `TipoNavio`, `Navio` e consumidores (`Partida`, `Sala`,
  `ServicoPartida`, `CartasCatalogo`).
- Não ler: arquivos de outras fases.

## Pré-requisitos

- Fase 13 concluída (ou liberação explícita).
- Inventariar responsabilidades de `Preparacao` e seus métodos públicos usados
  por outros módulos/testes.

## Objetivo

- Decompor `Preparacao` em componentes coesos compostos por ela: baralhos e
  descartes, draft de capitães, seleção de navio/capitães, mesa inicial.
- Preservar API pública, JSON e comportamento (sorteios, fases, sincronização).

## Subtarefas sugeridas

### 14.1 — Inventário de responsabilidades

- Listar operações: baralhos/descarte/embaralhamento, mesa inicial
  (demandas/modificações/mercadores), draft (rodadas, mãos, reservas, lotes,
  sucessão), escolha de navio/capitão, posições iniciais, glória/ouro,
  serialização e sincronização.
- Mapear quem valida o quê e onde estão os invariantes.

### 14.2 — Baralhos e descarte

- Extrair `Baralhos`/`Baralho` por família (monte, descarte, comprar,
  descartar, reembaralhar) eliminando lógica repetida.
- Preservar ordem/aleatoriedade e métodos de consulta usados por
  `Partida`/previsões.

### 14.3 — Draft e mesa inicial

- Extrair `DraftCapitaes` (estado/transições de rodadas, mãos, reservas, lote,
  conclusão) e `MesaInicial` (demandas/modificações/mercadores) como objetos
  internos.
- Preservar `Fase`, sorteios registrados, `modo`, `draftAtivo` e resultados.

### 14.4 — Fachada e projeções

- `Preparacao` vira composição/fachada fina; JSON de preparação via projeção
  (Fase 11) ou delegação sem mudar chaves.
- Remover código duplicado; preservar `synchronized` onde necessário.
- Rodar `mvn -pl mermar-core test` (foco: `PreparacaoTest`,
  `PreparacaoDraftTest`, `NaviosIniciaisTest`, `Catalogo*Test`, `PartidaTest`)
  e `mvn -pl plugin-mermar -am test`.
- Atualizar memória e handoff Fase 15.

## Fora de escopo

- Alterar regras de draft, sorteio, distribuição ou catálogo.
- Mudar API pública de `Preparacao` usada por `Partida`/rede/plugin.

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- JSON de preparação inalterado.

## Critério de aceite

- `Preparacao` composta por objetos coesos, sem misturar baralho, draft e
  serialização.
- API pública compatível e testes verdes.

## Registro na memória

- Status da Fase 14 = `concluída`.
- Componentes criados, API preservada, código removido.
- Comandos/testes e resultado; handoff Fase 15.
