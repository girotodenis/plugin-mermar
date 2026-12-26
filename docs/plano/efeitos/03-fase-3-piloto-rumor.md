# Fase 3 — Piloto RUMOR (26 códigos)

> Corresponde à "Etapa 2" do desenho original. É o piloto de migração real de
> uma família e valida que o contexto/registro desenhados na Fase 2 bastam.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `memoria.md` (estado, decisões, handoff),
  este arquivo, a **seção RUMOR** de `inventario-efeitos.md`,
  `EfeitoRumor`, `RegistroEfeitos`/adapter criados na Fase 2, `Rumor.java` e
  os métodos de RUMOR em `Partida.java`.
- Não ler: arquivos das fases 1, 4–7 nem inventário de outras famílias.
- Manter `ResultadoInvestigacao`, `registrarResolucaoRumor` e o fluxo de
  `resolverInvestigacaoRumor` com o mesmo comportamento.

## Pré-requisitos

- Fase 2 concluída na memória (contratos, contexto, registro e teste de
  arquitetura).
- Linha de base verde ou falhas pré-existentes registradas.

## Objetivo

- Migrar os 26 códigos de `aplicarEfeitoRumor` para classes em
  `dominio.efeito.rumor`, uma por efeito.
- Substituir o `switch` de `aplicarEfeitoRumor` por consulta ao registro.
- Remover a allow-list manual `efeitoRumorImplementado`; o método público
  passa a delegar ao registro.
- Limpar métodos privados órfãos de RUMOR em `Partida` somente após validação.

## Códigos incluídos (26)

`RUMOR_PADRAO`, `RUMOR_TESTE`, `O_COVARDE`, `ILHA_DO_TESOURO`,
`MUITAS_BRUXAS`, `O_NAVIO_DE_ESCRAVOS`, `POSTO_COMERCIAL_HOLANDES`,
`LAS_TRES_TORRES`, `CAVERNAS_COSTEIRAS`, `PERDIDO_NO_MAR`,
`NOBRES_ESPANHOIS`, `CORES_FALSAS`, `CASAMENTO`,
`NAVIOS_BARATOS_E_REPAROS`, `ALAN_MACCALL`, `ABANDONADO`,
`VISITA_AO_MARQUES`, `GRANDE_SUPRIMENTO`, `MILHARES_DE_PRODUTOS`,
`UM_EMPREGADOR_DESESPERADO`, `TESOURO_INDIANO`, `A_DAMA_DE_BRANCO`,
`O_ESTOQUE_PIRATA`, `FILHA_TAGARELA`, `DONALDO_DOZE_BOLSOS`, `NAVIO_FANTASMA`.

## Subtarefas sugeridas (delegação)

### 3.1 — Estratégias simples e no-op

- `RUMOR_PADRAO` e `RUMOR_TESTE` como estratégias no-op.
- Efeitos sem escolha/janela (ex.: `CAVERNAS_COSTEIRAS`, `ALAN_MACCALL` e
  demais classificados no inventário como sem decisão).
- Usar apenas operações já expostas no `ContextoEfeitoRumor`; se faltar algo,
  registrar bloqueio em vez de importar `Partida`.

### 3.2 — Estratégias com escolha e efeitos complexos

- Migrar os fluxos com `abrirEscolhaRumor`/`JanelaSuspensao`
  (`O_COVARDE`, `MUITAS_BRUXAS`, `O_NAVIO_DE_ESCRAVOS`, `LAS_TRES_TORRES`,
  `FILHA_TAGARELA`, etc.) preservando opções, textos das opções, continuação e
  `escolhaPendente`.
- Preservar regras inline mapeadas no inventário:
  - validação de custo de `CORES_FALSAS` antes de investigar;
  - `MUITAS_BRUXAS` mantendo a carta em vez de descartar;
  - `ILHA_DO_TESOURO`/`TESOURO_INDIANO` sem recompensa automática no fluxo de
    investigação;
  - `cartaMantida` e detalhes públicos/privados de `ResultadoInvestigacao`.
- Preservar ouro recebido, testes de perícia e mensagens privadas.

### 3.3 — Trocar dispatch e allow-list pelo registro

- `aplicarEfeitoRumor` vira porta fina: consulta o registro; código ausente
  mantém o comportamento de bloqueado/não implementado.
- `efeitoRumorImplementado(codigo)` delega a
  `RegistroEfeitos.rumor().contem(codigo)`; manter assinatura pública.
- Registrar todos os 26 códigos no registro; nenhum código fora dele.

### 3.4 — Limpeza e validação

- Remover métodos privados de RUMOR órfãos em `Partida` (somente os que não têm
  outros chamadores).
- Rodar os testes de RUMOR e a suíte de domínio:
  - `RumorEfeitosTest`, `RumorTest`, `InvestigacaoRumorTest`, `PrevisoesTest`;
  - `mvn -pl mermar-core test`;
  - `mvn -pl plugin-mermar -am test` se o prazo da fase permitir (consumidor de
    `Partida`).
- Validar desconhecido/não confirmado bloqueado com o mesmo erro.
- Atualizar memória e handoff para a Fase 4.

## Fora de escopo

- Alterar efeitos de GLORIA, EVENTO ou MISSÃO.
- Alterar `Rumor`/`DetalhesCarta`/catálogo XML.
- Mudar record `ResultadoInvestigacao` ou suas chaves JSON.

## Validação

- `mvn -pl mermar-core test`
- `RumorEfeitosTest`, `RumorTest`, `InvestigacaoRumorTest`, `PrevisoesTest`
  verdes sem alteração de expectativas.
- Regra de arquitetura: nenhuma estratégia de RUMOR importa `Partida`.

## Critério de aceite

- 26 códigos de RUMOR registrados com estratégias próprias/no-op.
- `aplicarEfeitoRumor` sem `switch` de códigos.
- Allow-list manual removida; `efeitoRumorImplementado` delega ao registro e
  mantém o resultado atual (incluindo `EFEITO_INEXISTENTE` → `false`).
- Nenhuma regressão em investigação, escolha assíncrona, ouro ou cartas.

## Registro na memória

- Status da Fase 3 = `concluída`.
- Códigos migrados, classes criadas, métodos removidos de `Partida`.
- Comandos/testes e resultado.
- Pendências/riscos (ex.: operações que o contexto de RUMOR ainda expõe além
  do mínimo).
- Handoff para a Fase 4 (capacidades passivas de GLORIA + inventário GLORIA).
