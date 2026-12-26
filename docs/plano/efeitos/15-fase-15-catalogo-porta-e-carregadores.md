# Fase 15 — Catálogo como porta e carregadores por arquivo

> Melhoria 8 de [`00-contexto-melhorias.md`](00-contexto-melhorias.md).
> `CatalogoXml` (924 linhas) carrega tudo estaticamente em `recursos`.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `00-contexto-melhorias.md`,
  `memoria.md`, este arquivo, `CatalogoXml.java`, `Catalogo.java`,
  `MapaCatalogo`, `CartasCatalogo` (plugin) e testes de catálogo/fixtures.
- Não ler: arquivos de outras fases.

## Pré-requisitos

- Fase 14 concluída (ou liberação explícita).
- Inventariar arquivos XML, métodos de carga e consumidores de `Catalogo`.

## Objetivo

- Introduzir porta/fronteira de catálogo no domínio/aplicação e mover o
  carregamento XML para adapter(es) de infraestrutura separados por arquivo.
- Permitir catálogo em memória para testes e validação de dados na carga,
  mantendo `CatalogoXml.carregar*` como fachada compatível.

## Subtarefas sugeridas

### 15.1 — Definir a porta e o adapter

- Definir interface/porta de catálogo (ex.: `FonteCatalogo`/`RepositorioCatalogo`)
  com as consultas usadas pelo domínio; adaptar `Catalogo` se necessário.
- Manter `CatalogoXml` público delegando à implementação nova.

### 15.2 — Separar carregadores por arquivo/agregado

- Extrair carregadores coesos (`CarregadorMapaXml`, `CarregadorCapitaesXml`,
  `CarregadorNaviosXml`, `CarregadorCartasXml`, `CarregadorFichasXml`) com
  helpers XML compartilhados.
- Preservar ordem, mensagens de aviso, placeholders e quantidades oficiais.

### 15.3 — Validação e catálogo de teste

- Centralizar validação/erros de carga com mensagens claras (sem alterar o
  conteúdo do catálogo).
- Disponibilizar implementação em memória/consulta para testes, se ajudar a
  reduzir dependência de XML em testes unitários (sem reescrever todos).
- Rodar `mvn -pl mermar-core test` (foco: `CatalogoTest`, `Catalogo*Test`,
  `CatalogoIndependenteTest`, `CatalogoMetadadosTest`, `CatalogoSessao*Test`)
  e `mvn -pl plugin-mermar -am test`.
- Atualizar memória e handoff Fase 16.

## Fora de escopo

- Alterar arquivos XML, quantidades, textos ou metadados.
- Mudar API pública de `Catalogo`/`CatalogoXml` de forma incompatível.

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- Catálogo carregado idêntico (testes de catálogo verdes sem mudança de dados).

## Critério de aceite

- Carregamento XML decomposto por arquivo e atrás de porta/adapter.
- `CatalogoXml` vira fachada finita; domínio não depende de detalhes de XML.
- Testes de catálogo verdes.

## Registro na memória

- Status da Fase 15 = `concluída`.
- Porta/adapter e carregadores criados; compatibilidade.
- Comandos/testes e resultado; handoff Fase 16.
