# Fase 2 — Contratos, contextos e registro (sem mudança de comportamento)

> Corresponde à "Etapa 1" do desenho original. Cria a fundação da camada de
> efeitos sem migrar comportamento ainda.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `memoria.md` (estado, decisões, handoff),
  este arquivo, `inventario-efeitos.md` (visão geral e cabeçalho) e os arquivos
  de código citados na subtarefa.
- Não ler: arquivos das fases 3–7.
- Regra: nenhuma mudança de comportamento observável nesta fase.

## Pré-requisitos

- Fase 1 concluída na memória (linha de base + inventário).
- Decisão A-001 (nome/localização da camada) fechada ou confirmada pelo
  orquestrador; registrar em `memoria.md`.

## Objetivo

- Promover/reorganizar os records de resultado para a camada de efeitos,
  preservando campos e JSON.
- Criar `ContextoEfeito*` por família como interfaces e um adapter único
  `ContextoEfeitoPartida` sobre `Partida`.
- Criar `RegistroEfeitos` por família, ainda delegando aos métodos atuais de
  `Partida` (ou vazio), sem trocar o dispatch.
- Fazer as allow-lists públicas `efeitoGloriaImplementado` e
  `efeitoRumorImplementado` consultarem o registro, mantendo assinatura e
  resultado.
- Adicionar teste de arquitetura simples para a fronteira `dominio.efeito`.

## Subtarefas sugeridas (delegação)

### 2.1 — Tipos de resultado e contextos

- Mover/promover `ResultadoEfeito`, `ResultadoEfeitoRumor`,
  `ResultadoEfeitoGloria` (e `ResultadoInvestigacao` se necessário) para tipos
  acessíveis à camada de efeitos, preservando nomes de campos e serialização
  JSON atual.
- Definir `ContextoEfeitoRumor`, `ContextoEfeitoGloria`, `ContextoEfeitoEvento`
  (e esboço de `ContextoEfeitoMissao`/capacidades) com o mínimo de operações
  usadas por cada família, conforme inventário.
- Não mover ainda a lógica dos efeitos.

### 2.2 — Adapter `ContextoEfeitoPartida`

- Implementar o adapter que encapsula `Partida` e expõe os contextos; é a
  única classe da camada de efeitos que pode importar `Partida`.
- Preservar acesso a: ouro, testes de perícia, mensagens privadas, tabuleiro/
  portos, cartas (baralho/descarte), decisões/janelas (`JanelaSuspensao`),
  registros de resolução, aleatoriedade.
- Manter `Partida` como dona do estado e do JSON.

### 2.3 — `RegistroEfeitos` e delegação das allow-lists

- Criar `RegistroEfeitos` com mapas imutáveis por família e consultas
  `contem(codigo)` / `obter(codigo)`.
- Popular inicialmente com estratégias temporárias que delegam aos métodos
  atuais de `Partida` (sem trocar dispatch) ou deixar explícito o conjunto de
  códigos a partir das allow-lists atuais.
- Alterar `Partida.efeitoGloriaImplementado` e
  `Partida.efeitoRumorImplementado` para consultar o registro; manter as
  assinaturas públicas e o mesmo resultado para todos os códigos atuais.
- Não quebrar `Preparacao` (campo JSON `efeitoImplementado`) nem
  `CartasCatalogo`.

### 2.4 — Teste de arquitetura da fronteira

- Adicionar teste que varre fontes de `dominio.efeito` (sem dependência nova)
  e falha se houver import de `Partida` fora do adapter ou de
  `apresentacao.*`/UI.
- Incluir o teste na suíte de `mermar-core`.

### 2.5 — Validação e consolidação

- Rodar `mvn -pl mermar-core test`.
- Rodar `mvn -pl plugin-mermar -am test` para garantir compatibilidade dos
  consumidores.
- Atualizar memória (estado da Fase 2, decisões fechadas, handoff para a
  Fase 3).

## Fora de escopo

- Migrar qualquer efeito de qualquer família.
- Remover switches ou métodos privados de `Partida`.
- Alterar textos, chaves JSON, ordem de validação ou mensagens de erro.
- Alterar `Preparacao`/`CartasCatalogo` além de manter compatibilidade.

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test`
- Teste de arquitetura novo passando e capaz de falhar em violação conhecida
  (validar com caso temporário ou revisão).

## Critério de aceite

- Nenhum comportamento muda; suítes existentes verdes.
- Registro responde exatamente pelos mesmos códigos das allow-lists atuais;
  código desconhecido continua retornando `false`.
- Adapter é o único ponto com `Partida` na camada de efeitos.
- Contextos mínimos documentados (não são fachadas completas de `Partida`).

## Registro na memória

- Status da Fase 2 = `concluída`.
- Decisão A-001 fechada (pacote/localização).
- Estrutura criada (nomes de interfaces, registro, adapter, teste).
- Comandos e resultado.
- Handoff para a Fase 3 (inventário RUMOR + arquivo da Fase 3).
