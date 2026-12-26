# Fase 8 — Decisões pendentes e continuações tipadas

> Melhoria 1 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md). Depende
> da Fase 7 concluída; o `PedidoDecisao`/contexto da Fase 2 é o ponto de
> partida.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md` (estado, decisões, handoff), este arquivo e os arquivos de
  código citados.
- Não ler: arquivos de outras fases.
- Preservar ids de decisão, opções, textos, validação e continuação dos fluxos
  com `JanelaSuspensao` e `Resolucao*`.

## Pré-requisitos

- Fase 7 concluída na memória.
- Mapear todos os fluxos atuais de decisão/janela e seus campos.

## Objetivo

- Substituir `continuacaoDecisao`/`validadorDecisao` (callbacks no agregado) por
  objetos de domínio explícitos e tipados para decisão pendente e continuação.
- Manter o comportamento atual de resolução, idempotência e serialização.

## Subtarefas sugeridas

### 8.1 — Inventário de decisões e janelas

- Listar todos os `JanelaSuspensao`/`definirDecisaoPendente`/`abrirEscolha*`,
  formato das opções, validações, continuações e campos capturados.
- Classificar os fluxos por origem (cartas, combate, ataque mercante, porto,
  sucessão, eventos/NPCs).

### 8.2 — Modelar decisão pendente e continuação tipadas

- Criar objeto de domínio para a decisão pendente (id, dono, descrição,
  opções, tipo/estado) e uma continuação tipada/handler em vez de `BiConsumer`.
- Definir como o validador de opção entra (objeto/estratégia), sem closures
  armazenando estado do agregado.
- Manter `JanelaSuspensao` (ou adaptação) como contrato de apresentação.

### 8.3 — Migrar fluxos por origem

- Começar pelas famílias já extraídas (RUMOR/GLORIA), depois combate, ataque
  mercante, porto, sucessão e eventos/NPCs.
- Preservar ordem de validação, mensagens de `RegraJogoException`, dados de
  `RESOLVER_DECISAO` (opção/dados) e resultado JSON.

### 8.4 — Validação e limpeza

- Remover os campos de callback de `Partida`; manter apenas o estado tipado.
- Rodar `mvn -pl mermar-core test`; focar em `PartidaTest`,
  `CasosUsoPartidaTest`, `RumorEfeitosTest`, `GloriaEspecialistaTest`,
  `CombateNaval*Test`, `AtaqueMercante*Test`, `EventoNpcTest`,
  `CoordenadorFluxoJogoTest`.
- Rodar `mvn -pl plugin-mermar -am test` (telas de decisão).

## Fora de escopo

- Mudar o fluxo de apresentação das janelas ou textos.
- Extrair o combate inteiro (Fase 9) ou comandos tipados (Fase 10).

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- Sem campos `BiConsumer`/`Consumer` de continuação/validação no estado de
  `Partida`.

## Critério de aceite

- Decisões pendentes modeladas explicitamente; nenhuma lambda de continuação
  guardada no agregado.
- Fluxos com janela mantêm id, opções, validação, textos e resultado.
- Testes de fluxo e de telas verdes.

## Registro na memória

- Status da Fase 8 = `concluída`.
- Modelo criado, fluxos migrados, fluxos ainda pendentes (se houver).
- Comandos/testes e resultado; decisões em aberto fechadas; handoff Fase 9.
