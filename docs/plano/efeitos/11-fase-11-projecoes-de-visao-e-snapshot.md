# Fase 11 — Projeções de visão/snapshot fora do domínio

> Melhoria 4 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md). Reduz
> `Partida` e separa regras de serialização/apresentação, preservando JSON.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md`, este arquivo, `VisaoJogador`, `VisaoPublica`, `VisaoPrivada`,
  `Partida` (visão/snapshot/paraJson), `Tabuleiro.visaoPublicaJson`,
  `Preparacao` (métodos *Json), `FronteiraDominioTest`.
- Não ler: arquivos de outras fases.

## Pré-requisitos

- Fase 10 concluída (ou liberação explícita).
- Inventariar todos os métodos de projeção/JSON do domínio e seus
  consumidores/testes.

## Objetivo

- Extrair a montagem de visão pública/privada, snapshot de preparação/tabuleiro
  e serialização para projeções/assemblers na borda de aplicação/apresentação.
- Preservar chaves, estrutura e conteúdo do JSON atual e o isolamento de sigilo.

## Subtarefas sugeridas

### 11.1 — Inventário de projeções e JSON

- Mapear métodos `paraJson`/`visao*`/`snapshot*` no domínio, consumidores
  (aplicação, rede, plugin, testes) e contratos de chaves.
- Definir pacote/local das projeções e o adapter de compatibilidade.

### 11.2 — Projeção pública

- Extrair a visão pública de `Partida`/`Tabuleiro` para uma projeção
  (`ProjecaoVisaoPublica` ou nome decidido), com o mesmo JSON.
- Preservar ocultação de dados secretos (fichas/mercadorias, cartas).

### 11.3 — Visão privada, preparação e entidades

- Extrair visão privada por jogador, snapshot de preparação/draft e JSONs de
  entidades (carta/rumor/missão/glória/tabuleiro/tripulação) para assemblers.
- Manter `Partida`/entidades sem lógica de apresentação; se necessário, deixar
  métodos antigos delegando para compatibilidade.

### 11.4 — Validação e limpeza

- Rodar `mvn -pl mermar-core test`, com foco em `FronteiraDominioTest`,
  `PartidaVisaoTest`, `ModeloDominioTest`, `PreparacaoDraftTest`,
  `TabuleiroTest`.
- Rodar `mvn -pl plugin-mermar -am test` (modelos/telas) e, se houver mudança
  de documento, `mvn -pl mermar-rede test`.
- Remover projeções duplicadas; atualizar memória e handoff Fase 12.

## Decisões de execução (D-021)

- A-008 fechada: projeções/assemblers em `aplicacao.projecao`; o domínio
  mantém fachadas compatíveis e expõe pontes somente-leitura `AcessoVisao`
  (`Partida`, `Preparacao`, `Tabuleiro`), delegando via SPI
  `dominio.projecao.ProjetorVisoes` resolvido por `Projecoes` (`ServiceLoader`).
- Escopo executado: visão pública/privada, visão autorizada de jogador e
  snapshot de preparação/tabuleiro; JSONs de entidades (carta, rumor, missão,
  glória, tripulação etc.) permanecem no domínio.

## Fora de escopo

- Mudar chaves/estrutura de JSON, modelos de tela ou protocolo.
- Introduzir DTOs cerimoniais para tudo; extrair só as projeções de saída.

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- `FronteiraDominioTest` verde sem alteração de expectativa.

## Critério de aceite

- Visão/snapshot montados fora das regras de domínio.
- JSON idêntico ao atual (comparado pelos testes existentes) e sigilo mantido.
- `Partida` com menos responsabilidade de serialização.

## Registro na memória

- Status da Fase 11 = `concluída`.
- Projeções criadas, métodos removidos/delegados, contratos preservados.
- Comandos/testes e resultado; handoff Fase 12.
