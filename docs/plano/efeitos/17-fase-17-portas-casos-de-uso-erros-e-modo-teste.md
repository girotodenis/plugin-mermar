# Fase 17 — Portas, casos de uso, erros tipados e modo teste

> Melhoria 10 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md). Fase de
> borda e higiene final do plano de melhorias.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md`, este arquivo, `PortaPartida.java`, `ServicoPartida.java`,
  `RegraJogoException.java`, `IntencaoJogo.java`,
  `Controlador*`/`CoordenadorFluxoJogo`, `Partida` (modo teste) e consumidores
  em `mermar-rede`/`plugin-mermar`.
- Não ler: arquivos de outras fases.

## Pré-requisitos

- Fase 16 concluída (ou liberação explícita).
- Revisar decisões em aberto da memória (A-010+).

## Objetivo

- Segregar portas por capacidade (ISP) preservando compatibilidade.
- Reduzir `ServicoPartida` a fachada fina sobre casos de uso/handlers (Fase 10).
- Tipar erros de domínio mantendo códigos/mensagens atuais.
- Isolar `modoTeste`/comandos de teste do agregado de produção.

## Subtarefas sugeridas

### 17.1 — Segregar portas

- Separar `PortaPartida` em interfaces menores por capacidade (ex.: comandos,
  visão, sala, observação/atualizações, ciclo de vida), mantendo
  `PortaPartida` estendendo-as para não quebrar consumidores.
- Ajustar adaptadores (`AdaptadorPartidaLocal`, rede) e testes de porta.

### 17.2 — Fachada e casos de uso

- Agrupar/compor casos de uso por área (preparação, turno, porto, combate,
  decisão, carta) reutilizando handlers da Fase 10; `ServicoPartida` delega a
  eles mantendo assinaturas públicas.
- Remover delegações duplicadas sem mudar `ResultadoJogo`.

### 17.3 — Erros tipados

- Introduzir erro de domínio tipado (código + contexto) mapeado para
  `RegraJogoException`/JSON atual; preservar constantes, códigos e mensagens.
- Migrar aos poucos os pontos de lançamento mais repetidos; evitar trocar todos
  de uma vez.

### 17.4 — Modo teste isolado

- Isolar `ACAO_ADICIONAR_CARTA_TESTE`, `ADICIONAR_RECURSO_TESTE` e `modoTeste`
  em harness/política explícita, mantendo o comportamento de testes e do modo
  automático.
- Se eventos de domínio internos forem avaliados, registrar decisão
  (implementar só se reduzir acoplamento concreto; caso contrário, justificar).

### 17.5 — Validação final

- Rodar `mvn -pl mermar-core test`, `mvn -pl plugin-mermar -am test`,
  `mvn -pl mermar-rede test` e `mvn test` na raiz.
- Focar em `PortaPartidaLocalTest`, `CasosUsoPartidaTest`,
  `PartidaVisaoTest`, `SalaTest`, `PoliticaJogadorAutomaticoTest`,
  `CoordenadorFluxoJogoTest`, `FronteiraDominioTest`.
- Atualizar memória, fechar decisões em aberto e entregar resumo ao usuário.

## Fora de escopo

- Alterar protocolo de rede, UI ou JSON de erro/resultado.
- Remover classes públicas mantidas para compatibilidade sem plano de
  depreciação aprovado.

## Validação

- `mvn test` (raiz)
- Comandos/testes específicos de porta, sala, rede e plugin verdes.

## Critério de aceite

- Portas segregadas com `PortaPartida` compatível; casos de uso por trás da
  fachada; erros tipados preservando códigos/mensagens; modo teste isolado.
- Suíte completa verde e memória fechada.

## Registro na memória

- Status da Fase 17 = `concluída`; estado final do plano de melhorias.
- Decisões fechadas e pendências residuais.
- Comandos/testes e resultado; resumo para o usuário.
