# Memória de execução — plano de efeitos de cartas

Memória viva da execução do plano em `docs/plano/efeitos`. O orquestrador lê
antes de delegar e consolida após cada subtarefa; o executor devolve um bloco
de atualização no formato da seção "Registro de execução".

Regras:

- Atualizar ao final de toda subtarefa; uma subtarefa por vez.
- Não apagar histórico: corrigir com nova entrada e referência.
- Manter a seção "Handoff para a próxima subtarefa" curta e atualizada.
- Sem segredos ou dados sensíveis.
- Estados possíveis: `pendente`, `em andamento`, `bloqueada`, `concluída`.

## Estado atual

- **Fase atual:** Fase 1 — pendente.
- **Última atualização:** inicial (plano criado; nenhuma alteração de código).
- **Resumo executivo:** plano fragmentado em `docs/plano/efeitos` (Parte I:
  efeitos de cartas, fases 1–7; Parte II: melhorias arquiteturais, fases 8–17);
  aguardando início da Fase 1 pelo orquestrador.
- **Linha de base de testes:** a registrar na Fase 1.

## Status das fases

| Fase | Arquivo | Estado | Início | Fim | Validação | Observações |
|---|---|---|---|---|---|---|
| 1 — Inventário e linha de base | `01-fase-1-inventario-e-linha-de-base.md` | pendente | — | — | — | cria `inventario-efeitos.md` |
| 2 — Contratos e contexto | `02-fase-2-contratos-e-contexto.md` | pendente | — | — | — | sem mudança de comportamento |
| 3 — Piloto RUMOR | `03-fase-3-piloto-rumor.md` | pendente | — | — | — | 26 códigos |
| 4 — GLORIA e capacidades passivas | `04-fase-4-gloria-e-capacidades-passivas.md` | pendente | — | — | — | 37 códigos; 8 especialistas fora |
| 5 — EVENTO | `05-fase-5-evento.md` | pendente | — | — | — | 7 códigos + `NPC_ENTRADA` |
| 6 — MISSÃO | `06-fase-6-missao.md` | pendente | — | — | — | 25 códigos |
| 7 — Consolidação e limpeza | `07-fase-7-consolidacao-e-limpeza.md` | pendente | — | — | — | fechamento da Parte I |
| 8 — Decisões pendentes tipadas | `08-fase-8-decisoes-pendentes-tipadas.md` | pendente | — | — | — | sem callbacks no agregado |
| 9 — Combate encapsulado | `09-fase-9-combate-encapsulado.md` | pendente | — | — | — | máquina de estados; alto risco |
| 10 — Comandos tipados e handlers | `10-fase-10-comandos-tipados-e-handlers.md` | pendente | — | — | — | intenções sealed + codec |
| 11 — Projeções de visão/snapshot | `11-fase-11-projecoes-de-visao-e-snapshot.md` | pendente | — | — | — | JSON idêntico |
| 12 — Value Objects e IDs tipados | `12-fase-12-value-objects-e-ids-tipados.md` | pendente | — | — | — | incremental/bordas |
| 13 — Estado agrupado e entidades | `13-fase-13-estado-agrupado-e-entidades.md` | pendente | — | — | — | manter raiz/agregado |
| 14 — Preparação decomposta | `14-fase-14-preparacao-decomposta.md` | pendente | — | — | — | baralhos/draft/mesa |
| 15 — Catálogo porta e carregadores | `15-fase-15-catalogo-porta-e-carregadores.md` | pendente | — | — | — | adapter XML por arquivo |
| 16 — Extensibilidade dos demais conceitos | `16-fase-16-extensibilidade-dos-demais-conceitos.md` | pendente | — | — | — | habilidades/especialistas/zonas/NPC/modificações |
| 17 — Portas, casos de uso, erros e modo teste | `17-fase-17-portas-casos-de-uso-erros-e-modo-teste.md` | pendente | — | — | — | fechamento da Parte II |

## Decisões tomadas

Decisões já fechadas no plano (referência: `00-contexto-arquitetura.md`).

| ID | Data | Decisão | Motivo | Impacto |
|---|---|---|---|---|
| D-001 | — | Uma classe/estratégia por código de efeito, não por carta | Evita duplicação entre cópias e mantém dados no XML | Estrutura das fases 3–6 |
| D-002 | — | "Estar no registro" define efeito implementado | Elimina allow-lists duplicadas | Fases 2–7; compatibilidade com `Preparacao`/`CartasCatalogo` |
| D-003 | — | Estratégias sem estado; estado fica em `Partida` | Preserva snapshots/visões e `FronteiraDominioTest` | Todas as fases |
| D-004 | — | Efeitos passivos expostos por capacidades | Nem todo efeito é "usar carta" | Fase 4 e Fase 6 |
| D-005 | — | CARGA, MODIFICACAO e ARMA_ESPECIAL continuam data-driven | Já funcionam por dados | Fora de escopo |
| D-006 | — | Ordem: RUMOR → GLORIA → EVENTO → MISSÃO | Menor acoplamento primeiro; missão por último | Fases 3–6 |
| D-007 | — | Sem mudança de comportamento observável | Testes atuais são caracterização | Todas as fases |
| D-008 | — | `Partida` permanece raiz do agregado/fronteira transacional; melhorias extraem comportamento/objetos internos e colaboradores | Evita quebrar invariantes/snapshots e reduz risco | Fases 8–17 |

Registrar novas decisões (ex.: decisões em aberto do contexto) com IDs
sequenciais.

## Decisões em aberto

| ID | Pergunta | Quando decidir | Estado |
|---|---|---|---|
| A-001 | Nome/localização finais da camada (`dominio.efeito` vs. subpacote por família) | Fase 2 | aberta |
| A-002 | Manter records de resultado por família ou unificar depois | após Fase 3/4 | aberta |
| A-003 | Expor consulta genérica `implementado(TipoCarta, codigo)` | Fase 7 | aberta |
| A-004 | Onde calcular "efeito implementado" nas visões após consolidação | Fase 7 | aberta |
| A-005 | Modelo de decisão pendente/continuação tipada e impacto em `JanelaSuspensao` | Fase 8 | aberta |
| A-006 | Forma do estado/máquina de combate (objeto interno vs. serviço) e fronteira com `Partida` | Fase 9 | aberta |
| A-007 | Formato das intenções tipadas e compatibilidade do JSON de comando | Fase 10 | aberta |
| A-008 | Local das projeções/assemblers (aplicação vs. apresentação) | Fase 11 | aberta |
| A-009 | Escopo inicial e expansão de Value Objects/IDs tipados | Fase 12 | aberta |
| A-010 | Se eventos de domínio internos entram no escopo (avaliar em 16/17) | Fase 16/17 | aberta |
| A-011 | Política de depreciação das fachadas públicas antigas após as migrações | Fase 17 | aberta |

## Descobertas

Fatos de código relevantes confirmados durante a execução (com arquivo/linha).

- `EfeitoCarta` concentra os códigos; `cartas.xml` tem 246 cartas, 182 com
  efeito confirmado, 113 códigos distintos.
- `Partida.java` tem 13.946 linhas, ~750 declarações de método e 89 `aplicar*`.
- Allow-lists públicas usadas por `Preparacao` e `CartasCatalogo`: linhas
  1095 e 250, respectivamente.
- (adicionar novas descobertas nas fases seguintes)

## Bloqueios e perguntas abertas

Nenhum.

Formato ao registrar:

- **[BLOQUEIO FASE X.Y — AAAA-MM-DD]** descrição, evidência, pergunta objetiva,
  opções consideradas, impacto de cada opção.

## Handoff para a próxima subtarefa

- Próxima subtarefa: **Fase 1.1 — Linha de base dos testes**, depois
  inventário por família (`Fase 1.2`…). Após a Fase 7, seguir para a Fase 8
  (Parte II — melhorias arquiteturais).
- Ler: `README.md`, `00-contexto-arquitetura.md`, o arquivo da Fase 1 e a seção
  acima desta memória. Na Parte II, ler também `00-contexto-melhorias.md`.
- Entregável esperado: estado da linha de base e `inventario-efeitos.md`.

## Registro de execução

Entradas append-only, uma por subtarefa, no formato abaixo.

### [AAAA-MM-DD] Fase X.Y — título

- Objetivo:
- Alterações (arquivos):
- Comandos/testes e resultado:
- Decisões tomadas:
- Pendências/riscos:
- Próximo passo:
- Bloco `Atualização de memória` do executor (resumido):
