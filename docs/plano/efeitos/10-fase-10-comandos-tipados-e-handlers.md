# Fase 10 — Comandos/intenções tipados e handlers de caso de uso

> Melhoria 3 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md). Prepara
> o terreno para reduzir `Partida.aplicarComando` e facilitar novos casos de
> uso.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md`, este arquivo, `IntencaoJogo.java`, `ComandoJogo.java`,
  `ServicoPartida.java`, `Partida.aplicarComando` e consumidores de intenção
  (`CoordenadorFluxoJogo`, `Controlador*`, `plugin-mermar`).
- Não ler: arquivos de outras fases.

## Pré-requisitos

- Fase 9 concluída (ou liberação explícita).
- Inventariar todas as ações/`acao` aceitas, campos por comando e validações
  comuns.

## Objetivo

- Representar intenções como tipos (records/sealed) em vez de JSON solto.
- Separar guardas comuns (jogador, encerramento, sequência/idempotência,
  decisão pendente, turno) do despacho por ação, com handlers/objetos de caso de
  uso.
- Manter 100% de compatibilidade do documento JSON de comando.

## Subtarefas sugeridas

### 10.1 — Inventário de comandos e guardas

- Listar ações, campos, aliases (`DECLARAR`/`DECLARAR_META`, `ENTERRAR`),
  respostas (`ResultadoComando`/`ResultadoAcao`) e validações comuns.
- Identificar o que hoje está no if-chain de `aplicarComando`.

### 10.2 — Modelar intenções tipadas e codec

- Criar `sealed interface` de intenções + records por caso de uso, com codec
  JSON↔intenção na borda, tolerante ao documento atual.
- Manter `IntencaoJogo` como fachada compatível (fábricas atuais delegando aos
  tipos novos).

### 10.3 — Handlers de ação e guardas comuns

- Definir interface de handler (por ação/família) e reprimir o despacho em
  `Partida`/serviço, preservando `registrarRejeicao`, idempotência e ordem de
  checagem.
- Extrair guardas comuns para um fluxo único antes do handler.
- Ações de preparação/draft/decisão podem ser migradas primeiro por já terem
  fronteiras claras.
- `ServicoPartida` entrega variantes de `dominio.comando` ao agregado pela
  entrada tipada. `Partida` roteia variantes para preparação/draft/sucessão/
  evento/teste/resumo mantendo a ordem dos fluxos antecipados; `HandlerComandos`
  usa switches selados para ações de turno e subações conhecidas de porto. A
  entrada legada de `Partida` permanece disponível como compatibilidade;
  ações/atividades desconhecidas preservam a rejeição legada.

### 10.4 — Validação e limpeza

- Rodar `mvn -pl mermar-core test`; focar em `CasosUsoPartidaTest`,
  `RegraAcoesTurnoTest`, `CoordenadorFluxoJogoTest`, `PartidaTest`,
  `ModoTestePartidaTest`.
- Rodar `mvn -pl plugin-mermar -am test` e, se tocar comandos de rede,
  `mvn -pl mermar-rede test`.
- Remover ramos migrados do if-chain de `aplicarComando`.

## Fora de escopo

- Alterar o JSON de comando/resultado ou protocolo de rede.
- Quebrar `ServicoPartida`/`IntencaoJogo` como API pública.
- Migrar projeções (Fase 11).

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- Intenções tipadas com codec testado para todos os aliases e campos atuais.

## Critério de aceite

- Comandos modelados como tipos com exaustividade em compilação (sealed).
- Guardas comuns fora dos handlers; `aplicarComando` vira coordenação fina.
- Documento JSON atual continua aceito e resultados idênticos.

## Registro na memória

- Status da Fase 10 = `concluída`.
- Tipos/handlers criados, ramos migrados, compatibilidade mantida.
- Comandos/testes e resultado; handoff Fase 11.
