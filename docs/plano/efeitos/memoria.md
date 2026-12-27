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

- **Fase atual:** **plano concluído (Fases 1–17)**; Fase 17 concluída.
- **Política de commits (instrução do usuário, 2026-12-26):** a partir da
  conclusão da Fase 4, o orquestrador faz **commit local** ao concluir cada
  fase (mensagem descritiva + trailer `Co-authored-by`). Fases 1–3 estavam
  sem commit e serão incluídas no primeiro commit (Fase 4).
- **Última atualização:** 2026-12-27 (Fase 17 concluída; plano encerrado).
- **Resumo executivo:** plano fragmentado em `docs/plano/efeitos` (Parte I:
  efeitos de cartas, fases 1–7; Parte II: melhorias arquiteturais, fases 8–17).
  **Parte I concluída (Fases 1–7):** inventário consolidado; camada
  `dominio.efeito` com records/contextos/adapter único/`RegistroEfeitos`
  (RUMOR 26, GLORIA 37, EVENTO 8, MISSÃO 25); `Partida` sem dispatch por
  código de carta, delegando a estratégias sem estado e capacidades
  (`EfeitoAtaqueMercante`, `EfeitoCombate`, `EfeitoMissao`); consulta genérica
  `Partida.efeitoImplementado(TipoCarta, codigo)`; `FronteiraEfeitoTest`;
  README atualizado. Suíte completa da raiz verde (core 635, plugin 390,
  rede 55; 0 falhas). 8 especialistas GLORIA fora do registro. Parte II:
  Fases 8–11 concluídas (decisões tipadas, combate encapsulado, comandos
  tipados/handlers e projeções de visão/snapshot em `aplicacao.projecao` com
  fachadas compatíveis; VOs em `dominio.valor` aplicados nas APIs novas;
  estado agrupado em `dominio.estado` com `Partida` raiz; `Preparacao`
  decomposta em `dominio.preparacao`; catálogo atrás de porta com carregadores
  por arquivo; extensibilidade em `dominio.efeito.{capitao,especialista,npc,modificacao}`;
  portas segregadas, casos de uso, erro tipado e modo teste isolado).
  **Plano concluído (Fases 1–17)**.
- **Linha de base de testes (2026-12-26, commit de código `09134b8`):**
  `mvn -B -pl mermar-core test` → BUILD SUCCESS, 618 testes, 0 falhas;
  `mvn -B -pl plugin-mermar -am test` → reator SUCCESS (plugin 390 testes,
  0 falhas). Working tree limpo antes do plano (apenas `docs/plano/`); nenhuma
  falha pré-existente.

## Status das fases

| Fase | Arquivo | Estado | Início | Fim | Validação | Observações |
|---|---|---|---|---|---|---|
| 1 — Inventário e linha de base | `01-fase-1-inventario-e-linha-de-base.md` | concluída | 2026-12-26 | 2026-12-26 | core 618 testes + plugin 390 testes verdes; inventário confere com XML e allow-lists | criou `inventario-efeitos.md` (26 RUMOR, 45 GLORIA, 8 EVENTO, 25 MISSAO) |
| 2 — Contratos e contexto | `02-fase-2-contratos-e-contexto.md` | concluída | 2026-12-26 | 2026-12-26 | core 629 testes + plugin 390 verdes; `FronteiraEfeitoTest` válido | sem mudança de comportamento; A-001 fechada (D-009); registros/contextos/adapter/registro criados |
| 3 — Piloto RUMOR | `03-fase-3-piloto-rumor.md` | concluída | 2026-12-26 | 2026-12-26 | core 629 + plugin 390 verdes; 26 estratégias ativas | D-011 (jogadorId); dispatch sem switch; 21 órfãos removidos |
| 4 — GLORIA e capacidades passivas | `04-fase-4-gloria-e-capacidades-passivas.md` | concluída | 2026-12-26 | 2026-12-26 | core 629 + plugin 390 verdes; capacidades de ataque/combate ativas | 37 estratégias; 8 especialistas fora; D-012 (sem capacidades de turno/teste sem consumidor); 44 órfãos removidos; commit local da fase |
| 5 — EVENTO | `05-fase-5-evento.md` | concluída | 2026-12-26 | 2026-12-26 | core 629 + plugin 390 verdes | 8 estratégias (7 + `NPC_ENTRADA`); dispatch via registro; 7 órfãos removidos; regras inline de turno/CLEMENCIA para Fase 7 |
| 6 — MISSÃO | `06-fase-6-missao.md` | concluída | 2026-12-26 | 2026-12-26 | core 631 + plugin 390 verdes | 25 códigos registrados; `CartaCorsaria` atende os 4 de corso; hooks/capacidades `EfeitoMissao`; nenhum literal de missão em `Partida`; commit local |
| 7 — Consolidação e limpeza | `07-fase-7-consolidacao-e-limpeza.md` | concluída | 2026-12-26 | 2026-12-26 | `mvn -B test` raiz SUCCESS (core 635, plugin 390, rede 55) | Parte I fechada; D-014/D-015/D-016; README atualizado; commit local |
| 8 — Decisões pendentes tipadas | `08-fase-8-decisoes-pendentes-tipadas.md` | concluída | 2026-12-26 | 2026-12-26 | core 638 + plugin 390 verdes | `dominio.decisao` tipado; 42 fluxos migrados; ganchos `GanchosPartida` exceção documentada (D-018); commit local |
| 9 — Combate encapsulado | `09-fase-9-combate-encapsulado.md` | concluída | 2026-12-26 | 2026-12-26 | suíte raiz `mvn -B test` verde (core 641, rede 55, plugin 390) | `dominio.combate` (Estado/Maquina naval e tripulação, passos e portas); A-006/D-019; commit local |
| 10 — Comandos tipados e handlers | `10-fase-10-comandos-tipados-e-handlers.md` | concluída | 2026-12-26 | 2026-12-26 | suíte raiz `mvn -B test` verde; core 649, plugin 390 | D-020; codec e handlers tipados; fachadas JSON preservadas; commit local D-013 |
| 11 — Projeções de visão/snapshot | `11-fase-11-projecoes-de-visao-e-snapshot.md` | concluída | 2026-12-26 | 2026-12-26 | suíte raiz reexecutada verde (core 660, rede 55, plugin 390) | A-008/D-021: `aplicacao.projecao` + SPI/fachadas; JSON idêntico; commit local |
| 12 — Value Objects e IDs tipados | `12-fase-12-value-objects-e-ids-tipados.md` | concluída | 2026-12-26 | 2026-12-26 | core 683 + rede 55 + plugin 390 verdes (repetição após flaky `MenuAcoesFlutuanteTest`) | A-009/D-022: `dominio.valor` (11 VOs) + overloads/adaptadores nas APIs novas; JSON idêntico; D-023 (sem expansão); commit local |
| 13 — Estado agrupado e entidades | `13-fase-13-estado-agrupado-e-entidades.md` | concluída | 2026-12-26 | 2026-12-26 | core 691 + rede 55 + plugin 390 verdes (repetição após flakies pré-existentes) | `dominio.estado` (Guerras, Rumores, EfeitosPersistentes, MissoesAtivas, Eventos, Npcs, Frota, EstadoEmbarcacao); `Partida` delega sob lock; commit local |
| 14 — Preparação decomposta | `14-fase-14-preparacao-decomposta.md` | concluída | 2026-12-26 | 2026-12-26 | core 699 + rede 55 + plugin 390 verdes; `git diff --check` OK | `dominio.preparacao` (`Baralhos`, `MesaInicial`, `DraftCapitaes`); `Preparacao` fachada; JSON/visão idênticos; commit local |
| 15 — Catálogo porta e carregadores | `15-fase-15-catalogo-porta-e-carregadores.md` | concluída | 2026-12-26 | 2026-12-26 | core 710 + rede 55 + plugin 390 verdes; `git diff --check` OK | `FonteCatalogo`/`FonteCatalogoXml`/`FonteCatalogoMemoria`; carregadores por arquivo; `CatalogoXml` fachada; commit local |
| 16 — Extensibilidade dos demais conceitos | `16-fase-16-extensibilidade-dos-demais-conceitos.md` | concluída | 2026-12-26 | 2026-12-27 | core 723 + rede 55 + plugin 390 verdes; `git diff --check` OK | `dominio.efeito.{capitao,especialista,npc,modificacao}`; zonas sem dispatch; A-010 adiado; commit local |
| 17 — Portas, casos de uso, erros e modo teste | `17-fase-17-portas-casos-de-uso-erros-e-modo-teste.md` | concluída | 2026-12-27 | 2026-12-27 | `mvn -B test` raiz SUCCESS (core 747, rede 55, plugin 390, contrato 13) | portas segregadas; casos de uso; `ErroDominio`; `ModoTeste`/`HarnessModoTeste`; D-024/D-025; commit local |

## Decisões tomadas

Decisões já fechadas no plano (referência: `00-contexto-arquitetura.md`).

| ID | Data | Decisão | Motivo | Impacto |
|---|---|---|---|---|
| D-025 | 2026-12-27 | Fechada A-011: manter as fachadas públicas antigas compatíveis sem remoção/depreciação nesta execução; eventual depreciação futura exige plano aprovado | Fora de escopo remover classes públicas sem plano de depreciação aprovado; consumidores (plugin/rede/testes) permanecem estáveis | Fase 17; pós-plano |
| D-024 | 2026-12-27 | Fechada A-010: não adotar eventos internos de domínio nesta execução; usar portas explícitas/registros existentes e reavaliar apenas com necessidade concreta de desacoplamento | Inventário 16.0 e Fase 17.4 não demonstraram acoplamento que justifique barramento de eventos; evitar indireção sem ganho | Fases 16–17 |
| D-023 | 2026-12-26 | Fase 12.4: manter o escopo inicial (D-022) sem migrar `dominio.decisao`, `ParticipantesCombate`, assinaturas públicas antigas ou mapas internos de `Partida`; reavaliar VOs nesses pontos somente na Fase 13 se os objetos internos extraídos tiverem contrato estável que justifique | Custo/churn alto e identidade heterogênea (participante jogador/NPC) sem ganho proporcional agora; D-022 já fixa o escopo incremental | Fase 12.4; Fase 13 |
| D-022 | 2026-12-26 | Fechada A-009: escopo inicial incremental — VOs de IDs e valores (`JogadorId`, `CartaId`, `PortoId`, `ZonaId`, `DecisaoId`, entre outros mapeados) aplicados nas APIs novas (camadas de efeito/contexto, comando, projeção, aplicação), com `value()`/`de(String)` e adaptadores String nas bordas; não migrar assinaturas públicas antigas nem mapas internos de `Partida` nesta fase; JSON/serialização inalterados | Escolha do usuário na decisão A-009; reduz troca de argumentos e centraliza validação sem churn de API pública | Fase 12 |
| D-021 | 2026-12-26 | Fechada A-008: projeções/assemblers de visão/snapshot na aplicação (`aplicacao.projecao`), com métodos antigos do domínio mantidos como fachadas compatíveis; escopo restrito a visão pública/privada e snapshot de preparação/tabuleiro (JSONs de entidades ficam fora desta fase) | Escolha do usuário; aplicação compartilha as projeções entre plugin local e rede, mantendo o domínio livre de serialização | Fase 11 |
| D-020 | 2026-12-26 | Fechada A-007: intenções seladas granulares por comando/subação, codec JSON na borda de aplicação; manter fábricas atuais de `IntencaoJogo` e `ServicoPartida.executar(..., String acao)` como fachadas/adaptadores compatíveis | Direção recomendada confirmada pelo usuário após o inventário 10.1; permite exaustividade interna sem alterar JSON nem APIs existentes | Fase 10.2–10.4 |
| D-001 | — | Uma classe/estratégia por código de efeito, não por carta | Evita duplicação entre cópias e mantém dados no XML | Estrutura das fases 3–6 |
| D-002 | — | "Estar no registro" define efeito implementado | Elimina allow-lists duplicadas | Fases 2–7; compatibilidade com `Preparacao`/`CartasCatalogo` |
| D-003 | — | Estratégias sem estado; estado fica em `Partida` | Preserva snapshots/visões e `FronteiraDominioTest` | Todas as fases |
| D-004 | — | Efeitos passivos expostos por capacidades | Nem todo efeito é "usar carta" | Fase 4 e Fase 6 |
| D-005 | — | CARGA, MODIFICACAO e ARMA_ESPECIAL continuam data-driven | Já funcionam por dados | Fora de escopo |
| D-006 | — | Ordem: RUMOR → GLORIA → EVENTO → MISSÃO | Menor acoplamento primeiro; missão por último | Fases 3–6 |
| D-007 | — | Sem mudança de comportamento observável | Testes atuais são caracterização | Todas as fases |
| D-008 | — | `Partida` permanece raiz do agregado/fronteira transacional; melhorias extraem comportamento/objetos internos e colaboradores | Evita quebrar invariantes/snapshots e reduz risco | Fases 8–17 |
| D-009 | 2026-12-26 | Fechada A-001: camada em `com.dsg.nexusmod.mermar.dominio.efeito`, com subpacotes por família (`rumor`, `gloria`, `evento`, `missao`) e adapter em `dominio.efeito.contexto` | Segue a arquitetura-alvo do contexto; mantém classes de dados onde estão | Fases 2–7 |
| D-019 | 2026-12-26 | Fechada A-006: Opção A — `EstadoCombateNaval` + `MaquinaCombateNaval` em `dominio.combate`, `Partida` orquestra via portas de ambiente e mantém efeitos globais/`aoTerminarCombate`/decisões tipadas; migração incremental 9.2a (holder) → 9.2b (impactos) → 9.2c (etapas) → 9.3 (tripulação) → 9.4 (limpeza) | Inventário de combate (9.1) recomenda Opção A; preserva `Combate`/`Tripulacao` puros e minimiza risco de ordem/JSON | Fases 9.2–9.4 |
| D-018 | 2026-12-26 | `GanchosPartida` permanece com contrato externo `Optional<JanelaSuspensao>` (adaptador isolado `abrirSuspensaoDeGancho`); `ContinuacaoDecisao.Legada`/`ValidadorDecisao.Legado` restritos aos ganchos; tipar ganchos fica para fase futura/Fase 11 | Testes/API dos ganchos usam `JanelaSuspensao` com closures; migrar exigiria redesenhar extensões das Fases 9–11 | Fase 8.4; Fase 11 |
| D-017 | 2026-12-26 | Fechada A-005: modelo híbrido `SolicitacaoDecisao` + `ContinuacaoDecisao` selado (por handler/família) + `ValidadorDecisao` selado + `AposResolver`; `JanelaSuspensao` permanece DTO de apresentação com adaptador legado durante a migração; estratégias RUMOR/GLORIA passam a `PedidoEscolha`/`aplicarEscolha` via registro | Inventário de decisões (42 fluxos) recomenda Opção 1; preserva comportamento e reduz closures no agregado | Fases 8.1–8.4 |
| D-014 | 2026-12-26 | Fechada A-002: manter os records de resultado específicos por família (`ResultadoEfeito`, `ResultadoEfeitoRumor`, `ResultadoEfeitoGloria`) sem unificação | Preserva contratos/JSON atuais e evita churn; cada família já usa o seu | Fase 7 |
| D-015 | 2026-12-26 | Fechada A-003: expor consulta genérica `RegistroEfeitos.PADRAO.contem(TipoCarta, String codigo)` e `Partida.efeitoImplementado(TipoCarta, String codigo)`; consultas por família continuam delegando ao registro e sem depreciação agora (A-011 fica para a Fase 17); famílias data-driven (CARGA/MODIFICACAO/ARMA_ESPECIAL) retornam false | Ponto único de “implementado x não implementado” sem quebrar consumidores | Fase 7 |
| D-016 | 2026-12-26 | Fechada A-004: “efeito implementado” continua sendo calculado no domínio via registro; `Preparacao`/`CartasCatalogo` seguem consumindo o campo JSON `efeitoImplementado` | Mantém a decisão no domínio e a apresentação sem regra duplicada | Fase 7 |
| D-012 | 2026-12-26 | Fase 4.4: não serão criadas interfaces `EfeitoTurno`/`EfeitoPorto`/`EfeitoTestePericia` sem consumidor real; após varredura de `Partida`, os efeitos persistentes GLORIA operam por estado (`sobreviventesProtegidos`, `acumularOuroQualquerPorto`, `bonusContrabandoPorJogador`, flags sem leitura) e não há switch/consulta por código fora dos pontos já migrados na 4.3; reavaliar na Fase 16 | Evita abstração especulativa; preserva estado/fluxos atuais | Fase 4.4; Fase 16 |
| D-013 | 2026-12-26 | A partir da Fase 4, toda fase concluída gera commit local (`git commit`) após validação | Instrução explícita do usuário | Fases 4–17 |
| D-010 | 2026-12-26 | Acesso do adapter `dominio.efeito.contexto` ao estado privado de `Partida` se dá por método/ponte público mínimo em `Partida` (preferência: classe aninhada `AcessoEfeitos` + accessor único), sem alterar lógica nem assinaturas existentes | Java não permite acesso privado entre pacotes; mantém `Partida` dona do estado e a fronteira auditável | Fase 2.2 e seguintes |
| D-011 | 2026-12-26 | Contrato de `EfeitoRumor` (e família análoga) inclui `String jogadorId` na assinatura da aplicação: `aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor)` | `Rumor`/`Gloria` não carregam o jogador e o adapter é compartilhado entre jogadores; evitar estado mutável ou adapter amarrado a um jogador | Fases 3–6 |

Registrar novas decisões (ex.: decisões em aberto do contexto) com IDs
sequenciais.

## Decisões em aberto

| ID | Pergunta | Quando decidir | Estado |
|---|---|---|---|
| A-001 | Nome/localização finais da camada (`dominio.efeito` vs. subpacote por família) | Fase 2 | fechada (D-009) |
| A-002 | Manter records de resultado por família ou unificar depois | após Fase 3/4 | fechada (D-014) |
| A-003 | Expor consulta genérica `implementado(TipoCarta, codigo)` | Fase 7 | fechada (D-015) |
| A-004 | Onde calcular "efeito implementado" nas visões após consolidação | Fase 7 | fechada (D-016) |
| A-005 | Modelo de decisão pendente/continuação tipada e impacto em `JanelaSuspensao` | Fase 8 | fechada (D-017) |
| A-006 | Forma do estado/máquina de combate (objeto interno vs. serviço) e fronteira com `Partida` | Fase 9 | fechada (D-019) |
| A-007 | Formato das intenções tipadas e compatibilidade do JSON de comando | Fase 10 | fechada (D-020) |
| A-008 | Local das projeções/assemblers (aplicação vs. apresentação) | Fase 11 | fechada (D-021) |
| A-009 | Escopo inicial e expansão de Value Objects/IDs tipados | Fase 12 | fechada (D-022) |
| A-010 | Se eventos de domínio internos entram no escopo (avaliar em 16/17) | Fase 16/17 | fechada (D-024) |
| A-011 | Política de depreciação das fachadas públicas antigas após as migrações | Fase 17 | fechada (D-025) |

## Descobertas

Fatos de código relevantes confirmados durante a execução (com arquivo/linha).

- `EfeitoCarta` concentra os códigos; `cartas.xml` tem 246 cartas, 182 com
  efeito confirmado, 113 códigos distintos.
- `Partida.java` tem 13.946 linhas, ~750 declarações de método e 89 `aplicar*`.
- Allow-lists públicas usadas por `Preparacao` e `CartasCatalogo`: linhas
  1095 e 250, respectivamente — **ambas chamam `efeitoGloriaImplementado`**;
  `efeitoRumorImplementado` só é usado em `Partida` e nos testes `RumorTest`/
  `RumorEfeitosTest` (corrigido em relação ao contexto, que atribuía as duas
  linhas a rumor).
- Contagens do catálogo (Fase 1): RUMOR 25 cartas / 24 códigos (`CORES_FALSAS`
  em 2 cartas; allow-list com 26 = + `RUMOR_PADRAO` + `RUMOR_TESTE`); GLORIA
  70 / 45 (37 implementados + 8 especialistas); EVENTO 34 / 8 (16 eventos +
  18 NPCs: `NPC_ENTRADA`=18, `TEMPESTADE`=5, `GUERRA_E_PAZ`=4, `CLEMENCIA`=2,
  `FORTE_NO_CRIME`=2, demais 1); MISSAO 25 / 25 (1 carta cada); CARGA 64 sem
  código, MODIFICACAO 16/8, ARMA_ESPECIAL 12/3.
- `CASCO_REFORCADO` não é GLORIA: é `TipoModificacao.CASCO_REFORCADO`
  (`TipoModificacao.java:14`, `Partida.java:4192-4218`, `4920-4950`), família
  MODIFICACAO, fora da generalização (D-005).
- EVENTO: o bloqueio em `resolverEventoDaRodada` (`Partida.java:9709`) usa
  `Evento.efeitoProvisorioAplicavel()`, não `placeholder`/`confirmado`; carta
  não confirmada com código estruturado é aplicada provisoriamente
  (`EventoNpcTest.eventoNaoConfirmadoAplicaEfeitoProvisorioEstruturado`).
  Decisão necessária na Fase 5.
- EVENTO: `CLEMENCIA`, `PRAGA`, `ATAQUE_SAN_JUAN` e `TEMPESTADE` têm regras
  inline fora do dispatcher; `MUITO_QUIETO` reentra em
  `resolverEventoDaRodada` e não usa a janela CAP-08.
- GLORIA: janelas inline fora do dispatcher em ataque mercante
  (`Partida.java:2484-2498`) e combate (`2239-2241`, `10811`, `10853`);
  flags escritas sem leitura (`exploracaoHabilAtiva`, `neblinaCombateAtiva`,
  `navioComHistoriaAtivo`); 6 dos 8 tipos de especialista sem passivo além do
  recrutamento.
- RUMOR: `UM_EMPREGADOR_DESESPERADO` e `NAVIO_FANTASMA` não são investigáveis
  pelo fluxo comum (sem `acao`/`local` no XML); atuam por gatilho pós-missão e
  movimento.
- MISSAO: não há dispatcher único (mais próximo:
  `executarMissaoPorto` + `TipoConclusaoMissao` + `if`s inline); cartas têm
  `efeito-resolvido=false` no XML e comentários/javadoc desatualizados;
  divergências funcionais por carta documentadas para a Fase 6.
- Inventário completo em `inventario-efeitos.md` (base commit `09134b8`).
- Fase 3: a assinatura das estratégias precisou incluir `jogadorId` (D-011);
  `RegistroEfeitos` passou a `Registro<EfeitoRumor>` para RUMOR.
- Fase 4: não há consumidores por código de GLORIA em turno/porto/teste de
  perícia; os efeitos persistentes operam por estado (D-012). Únicos pontos
  inline por código eram ataque mercante/combate, migrados para capacidades.
- Fase 11: projeções de tabuleiro/visão/snapshot migradas para
  `aplicacao.projecao` com SPI `dominio.projecao.ProjetorVisoes` (resolvido por
  `Projecoes`/`ServiceLoader` e implementado por `ProjetorVisoesAplicacao`) e
  pontes somente-leitura `AcessoVisao` em `Partida`/`Preparacao`/`Tabuleiro`;
  fachadas antigas delegam; JSONs de entidades permanecem no domínio (D-021).
  Suítes após 11.3b: core 660, rede 55, plugin 390; `MenuAcoesFlutuanteTest`
  falhou de forma intermitente na suíte raiz e passou na repetição.
- Flakiness conhecida (intermitente, pré-existente): `MenuAcoesFlutuanteTest`
  e `AdaptadorPartidaRemotaTest` em execuções completas; passam ao reexecutar.

## Bloqueios e perguntas abertas

Nenhum.

Formato ao registrar:

- **[BLOQUEIO FASE X.Y — AAAA-MM-DD]** descrição, evidência, pergunta objetiva,
  opções consideradas, impacto de cada opção.

## Handoff para a próxima subtarefa

- **Plano concluído (Fases 1–17)** — não há próxima subtarefa do plano. Estado
  final validado com `mvn -B test` na raiz: mermar-core 747,
  mermar-rede-adapter 55, plugin-mermar 390, contrato de rede 13; 0 falhas;
  `git diff --check` OK.
- Entregas principais: camada `dominio.efeito` (cartas + registro/capacidades),
  decisões tipadas, combate encapsulado, comandos/intenções tipados e handlers,
  projeções em `aplicacao.projecao` (SPI/fachadas), Value Objects em
  `dominio.valor`, estado agrupado em `dominio.estado`, `Preparacao`
  decomposta (`dominio.preparacao`), catálogo como porta com carregadores XML
  por arquivo e `FonteCatalogoMemoria`, estratégias por conceito em
  `dominio.efeito.{capitao,especialista,npc,modificacao}`, portas segregadas
  em `aplicacao.porta`, casos de uso em `aplicacao.caso`, erro tipado
  `dominio.erro.ErroDominio`/`CodigoErro` e modo teste isolado em
  `dominio.testes` (`ModoTeste`/`HarnessModoTeste`).
- Decisões finais: A-010 fechada como D-024 (sem eventos internos de domínio
  sem necessidade concreta); A-011 fechada como D-025 (fachadas públicas
  preservadas, sem depreciação nesta execução).
- Pendências residuais: migração incremental do restante dos lançamentos para
  `ErroDominio`; eventual plano de depreciação futura das fachadas (D-025).
  Próximo trabalho solicitado pelo usuário (fora do plano): documentar as
  classes de `mermar-core` com Javadoc/comentários técnicos e regras de
  negócio, sem alterar comportamento.

## Registro de execução

Entradas append-only, uma por subtarefa, no formato abaixo.

### [2026-12-26] Fase 1.1 — Linha de base dos testes

- Objetivo: registrar estado inicial dos testes e do working tree antes de
  qualquer mudança do plano.
- Alterações (arquivos): nenhuma no repositório (notas em
  `session-state/files/validacao-fase1.md`, fora do repo).
- Comandos/testes e resultado: `git status --short` → só `?? docs/plano/`;
  Java 25.0.4 / Maven 3.9.16; `mvn -B -pl mermar-core test` → BUILD SUCCESS,
  618 testes, 0 falhas; `mvn -B -pl plugin-mermar -am test` → reator SUCCESS,
  plugin com 390 testes, 0 falhas.
- Decisões tomadas: nenhuma.
- Pendências/riscos: nenhuma falha pré-existente.
- Próximo passo: Fase 1.2–1.5 (inventários por família).
- Bloco `Atualização de memória` do executor (resumido): linha de base verde
  (core 618 + plugin 390); working tree sem alterações prévias.

### [2026-12-26] Fase 1.2 — Inventário RUMOR

- Objetivo: mapear os 26 códigos RUMOR, 25 cartas do XML, dispatchers, pontos
  inline, janelas e consumidores, sem alterar código.
- Alterações (arquivos): criado somente
  `session-state/files/inventario-rumor.md` (fora do repo); nenhum arquivo do
  repositório modificado.
- Comandos/testes e resultado: `grep`, parse Python de `cartas.xml`/`EfeitoCarta`;
  contagens confirmadas: 25 cartas, 24 códigos de catálogo, 26 na allow-list.
- Decisões tomadas: nenhuma decisão de arquitetura; divergência documental
  sobre consumidores de `efeitoRumorImplementado` registrada em Descobertas.
- Pendências/riscos: preservar semântica de `resolverInvestigacaoRumor`,
  continuações assíncronas, `MUITAS_BRUXAS`,
  `UM_EMPREGADOR_DESESPERADO`/`NAVIO_FANTASMA` não investigáveis e efeitos
  colaterais de `iniciarCombateTripulacao`.
- Próximo passo: consolidação 1.6.
- Bloco `Atualização de memória` do executor (resumido): Família RUMOR
  inventariada; saída em `inventario-rumor.md`.

### [2026-12-26] Fase 1.3 — Inventário GLORIA

- Objetivo: mapear 70 cartas / 45 códigos GLORIA, distinguindo 37
  implementados (54 cartas) e 8 especialistas (16 cartas).
- Alterações (arquivos): nenhuma alteração de produção/teste; criado
  `session-state/files/inventario-gloria.md` (fora do repo).
- Comandos/testes e resultado: pesquisa somente leitura (`grep`, `sed`,
  Python sobre `cartas.xml`/`Partida.java`); XML × `EfeitoCarta` × allow-list ×
  dispatcher confirmou 45 códigos / 70 cartas / 37+8.
- Decisões tomadas: nenhuma nova decisão de produto; registrado que
  `CASCO_REFORCADO` é `TipoModificacao` (fora de GLORIA).
- Pendências/riscos: flags de GLORIA sem leitura; janelas inline fora do
  dispatcher; `APRENDIZ_ADEPTO` perde `manterCarta`/`devolverCartaAoBaralho`;
  6 tipos de especialista sem passivo; `contextoUso=ATAQUE_MERCANTE` só via
  setter público/testes.
- Próximo passo: consolidação 1.6.
- Bloco `Atualização de memória` do executor (resumido): 37 implementados + 8
  especialistas conferidos; inventário GLORIA criado; sem alteração de código.

### [2026-12-26] Fase 1.4 — Inventário EVENTO

- Objetivo: mapear os 8 códigos / 34 cartas de EVENTO, dispatcher
  `aplicarEfeitoEvento`, janelas, `ResolucaoEvento`, placeholder e inline.
- Alterações (arquivos): criada a seção EVENTO em
  `session-state/files/inventario-evento.md` (fora do repo); nenhum arquivo do
  repositório alterado.
- Comandos/testes e resultado: leitura/grep/parse XML; contagem confirmada
  4+2+1+1+2+1+5+18=34 = `quantidade-oficial`.
- Decisões tomadas: nenhuma decisão nova fechada (dúvidas levantadas para a
  Fase 5).
- Pendências/riscos: (1) fluxo atual não bloqueia carta não confirmada com
  código estruturado; (2) `CLEMENCIA`/`PRAGA`/`ATAQUE_SAN_JUAN`/`TEMPESTADE`
  têm regras fora do dispatcher; (3) `MUITO_QUIETO` recursivo e sem janela
  CAP-08; (4) `manter` nunca `true` no catálogo oficial; (5) colisão de nomes
  `Evento`/`Partida.Evento`/`ResolucaoEvento`.
- Próximo passo: consolidação 1.6.
- Bloco `Atualização de memória` do executor (resumido): EVENTO inventariado
  (8 códigos/34 cartas); contagem conferida; achados críticos registrados.

### [2026-12-26] Fase 1.5 — Inventário MISSÃO

- Objetivo: mapear as 25 cartas/códigos da família MISSÃO, regras inline,
  máquina genérica, `nacaoCorsaria`, prazos, recompensas e consumidores.
- Alterações (arquivos): criado `session-state/files/inventario-missao.md`
  (fora do repo); nenhuma alteração no repositório.
- Comandos/testes e resultado: leitura/grep somente leitura em `EfeitoCarta`,
  `DetalhesCarta`, `Missao`, `TipoConclusaoMissao`, `Partida`, `Preparacao`,
  `Tabuleiro`, `cartas.xml`, plugin e testes de missão.
- Decisões tomadas: nenhuma decisão de desenho; fontes e linha de base
  registradas.
- Pendências/riscos: registrar na Fase 6 as divergências documentadas
  (`efeito-resolvido=false`, comentário stale, gaps de corsárias/`FRAUDE_SUJA`/
  `INTIMIDAR_ESTALEIRO`/`MERCADORES...`); `MISSAO_PADRAO`/`MISSAO_TESTE` fora
  da contagem oficial.
- Próximo passo: consolidação 1.6.
- Bloco `Atualização de memória` do executor (resumido): Família MISSÃO
  inventariada com 25 códigos/25 cartas; divergências registradas.

### [2026-12-26] Fase 1.6 — Consolidar, revisar e validar

- Objetivo: consolidar os quatro inventários em `inventario-efeitos.md`,
  conferir cobertura e encerrar a Fase 1.
- Alterações (arquivos): criado
  `docs/plano/efeitos/inventario-efeitos.md` (cabeçalho de uso, índice,
  conferência, excluídos explícitos, achados e seções RUMOR/GLORIA/EVENTO/
  MISSAO). Nenhum código de produção/teste alterado.
- Comandos/testes e resultado: parse independente de `cartas.xml` e confronto
  com allow-lists/switches: RUMOR 26 (24+2), GLORIA 45 (37+8), EVENTO 8,
  MISSAO 25 — todos presentes nos fragmentos e no arquivo final; contagens de
  cartas por código conferem (25/70/34/25). Verificação por `grep` confirmou
  achados-chave (`efeitoGloriaImplementado` em `Preparacao:1095` e
  `CartasCatalogo:250`; `CASCO_REFORCADO` em `TipoModificacao`;
  `efeitoProvisorioAplicavel` em `Partida:9709`). Linha de base já validada
  em 1.1.
- Decisões tomadas: nenhuma nova; A-001 permanece aberta para a Fase 2.
- Pendências/riscos: achados por família registrados em Descobertas e no
  cabeçalho do inventário (EVENTO bloqueio por `efeitoProvisorioAplicavel`,
  regras inline fora dos dispatchers, `efeito-resolvido=false` em MISSAO).
- Próximo passo: Fase 2 — Contratos e contexto (decidir A-001).
- Bloco `Atualização de memória` do executor (resumido): Fase 1 concluída;
  inventário consolidado e validado; handoff para Fase 2.

### [2026-12-26] Fase 2.1 — Tipos de resultado e contextos

- Objetivo: promover os records de resultado para
  `com.dsg.nexusmod.mermar.dominio.efeito` e criar as interfaces de contexto
  mínimas por família, sem migrar lógica nem alterar comportamento.
- Alterações (arquivos): criados `ResultadoEfeito`, `ResultadoEfeitoRumor`,
  `ResultadoEfeitoGloria`, `ContextoEfeitoRumor`, `ContextoEfeitoGloria`,
  `ContextoEfeitoEvento`, `ContextoEfeitoMissao` e `EfeitoMissao` em
  `mermar-core/.../dominio/efeito/`; em `Partida.java`, removidos os três
  records privados e adicionados os imports dos promovidos.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → BUILD SUCCESS,
  618 testes, 0 falhas; verificação de imports confirmou ausência de
  `Partida`/`apresentacao` em `dominio/efeito`.
- Decisões tomadas: `ResultadoInvestigacao` mantido aninhado em `Partida`
  (uso interno da resolução de rumor; não integra o contrato de
  `EfeitoRumor`/contextos); construtor secundário de `ResultadoEfeitoRumor`
  tornado público para acesso a partir de `dominio`; capacidades de missão
  concentradas em `EfeitoMissao` com métodos `default`.
- Pendências/riscos: operações de janelas inline de GLORIA (ataque
  mercante/combate) e passivos de evento/missão podem ser estendidas nas
  fases 4–6; acesso ao estado privado de `Partida` para o adapter tratado em
  D-010.
- Próximo passo: Fase 2.2 — adapter `ContextoEfeitoPartida`.
- Bloco `Atualização de memória` do executor (resumido): records promovidos e
  contextos mínimos criados; core 618 verdes; sem mudança de comportamento.

### [2026-12-26] Fase 2.2 — Adapter `ContextoEfeitoPartida`

- Objetivo: criar o adapter `dominio.efeito.contexto.ContextoEfeitoPartida` sobre
  `Partida`, implementando os quatro contextos sem migrar lógica nem mudar
  comportamento.
- Alterações (arquivos): criado `ContextoEfeitoPartida.java`; em `Partida.java`,
  adicionado import `OptionalInt`, accessor `acessoEfeitos()` e classe aninhada
  `AcessoEfeitos` (124 métodos de delegação fina); 139 operações da união dos
  contextos implementadas (124 ponte + 15 métodos públicos existentes).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → BUILD SUCCESS,
  618 testes, 0 falhas; conferência de assinaturas 139/139 sem faltas/extras;
  único import de `Partida` em `dominio/efeito` é `ContextoEfeitoPartida`.
- Decisões tomadas: D-010 aplicado via `AcessoEfeitos` (só delega; reproduções
  inline mínimas para mapas/turno/impactos/guerras); mapeamentos específicos:
  `definirRecompensa`→`definirRecompensaRumor`,
  `derrotarCapitao`→`processarMorteJogador`,
  `valorInicialNavio` via `NaviosIniciais`, `registrarResolucaoIgnorada`
  registra evento na rodada + `ResolucaoEvento`, `moverNpc`→`Npc.moverPara`.
- Pendências/riscos: operações que dependem de `Preparacao`/`Tabuleiro` têm
  guardas nulas; eventuais capacidades extras (ex.: `versao++` em movimentos)
  podem ser necessárias nas fases 3–6; nenhuma interface ajustada.
- Próximo passo: Fase 2.3 — `RegistroEfeitos` e delegação das allow-lists.
- Bloco `Atualização de memória` do executor (resumido): adapter criado (139
  operações), único import de `Partida`, core 618 verdes, sem mudança de
  comportamento.

### [2026-12-26] Fase 2.3 — `RegistroEfeitos` e delegação das allow-lists

- Objetivo: criar o registro imutável por família e delegar
  `efeitoRumorImplementado`/`efeitoGloriaImplementado` para ele, sem alterar
  comportamento.
- Alterações (arquivos): criado `mermar-core/.../dominio/efeito/RegistroEfeitos.java`;
  em `Partida.java`, import de `RegistroEfeitos` e substituição dos switches das
  duas allow-lists por `RegistroEfeitos.PADRAO.rumor().contem(codigo)` e
  `.gloria().contem(codigo)`; criado teste
  `mermar-core/src/test/java/.../dominio/efeito/RegistroEfeitosTest.java`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → BUILD SUCCESS,
  623 testes (618 + 5), 0 falhas; `mvn -B -pl plugin-mermar -am test` → BUILD
  SUCCESS, plugin 390 testes, 0 falhas.
- Decisões tomadas: `RegistroEfeitos.PADRAO` único ponto de construção; mapas
  imutáveis via `Map.copyOf`; consultas `contem`/`obter`/`codigos` por registro
  de família; valores placeholder `EstrategiaPendente.INSTANCIA` até a extração
  de estratégias; `Registro<T>` genérico para a Fase 3 trocar apenas as
  entradas RUMOR.
- Pendências/riscos: marcador `EstrategiaPendente` é temporário; nenhuma
  duplicação de allow-list permanece em `Partida`.
- Próximo passo: Fase 2.4 — teste de arquitetura da fronteira `dominio.efeito`.
- Bloco `Atualização de memória` do executor (resumido): `RegistroEfeitos`
  criado com 26 RUMOR + 37 GLORIA; allow-lists delegadas; teste de paridade
  registro × allow-lists × catálogo (5 testes); core 623 e plugin 390 verdes.

### [2026-12-26] Fase 2.4 — Teste de arquitetura da fronteira `dominio.efeito`

- Objetivo: garantir por teste que a camada `dominio.efeito` não importa
  `Partida` fora do adapter nem `apresentacao`/UI.
- Alterações (arquivos): criado apenas
  `mermar-core/src/test/java/com/dsg/nexusmod/mermar/dominio/efeito/FronteiraEfeitoTest.java`
  (helper `violacoesDeFonte`/`violacoes` + 6 testes JUnit 5; sem dependência
  nova).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → BUILD SUCCESS,
  629 testes, 0 falhas (623 + 6 novos); teste também verde rodando dentro de
  `mermar-core`. Falha comprovada com arquivo temporário importando `Partida`
  e, depois, `apresentacao.DecisaoApresentacao` fora do adapter; arquivo
  temporário removido e suíte verde novamente.
- Decisões tomadas: prefixos UI proibidos = `apresentacao`, `ui`, `tela`,
  `javax.swing`, `java.awt`, `com.formdev`; scanner cobre import direto,
  static, `Partida.<membro>` e curinga (`dominio.*`); exige presença do adapter
  conhecido e falha se nenhuma fonte for encontrada; resolução de raiz com
  fallback `src/main/java/...` ↔ `mermar-core/src/main/java/...`.
- Pendências/riscos: uso de `Partida` por nome qualificado sem import não é
  detectado; nenhuma mudança de produção/comportamento.
- Próximo passo: Fase 2.5 — validação e consolidação.
- Bloco `Atualização de memória` do executor (resumido): teste de fronteira
  `FronteiraEfeitoTest` criado e validado (falha em violação temporária);
  `mermar-core` com 629 testes verdes.

### [2026-12-26] Fase 2.5 — Validação e consolidação

- Objetivo: validar a Fase 2 nos dois escopos e liberar a Fase 3.
- Alterações (arquivos): nenhuma de código; atualizada `memoria.md`.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 629 testes,
  0 falhas (relatado na 2.4); orquestrador rodou
  `mvn -B -pl plugin-mermar -am test` → reator SUCCESS, plugin 390 testes,
  0 falhas; `git diff --stat` confirma escopo (Partida + novos arquivos em
  `dominio/efeito` e testes).
- Decisões tomadas: nenhuma nova; D-009/D-010 consolidadas.
- Pendências/riscos: nenhum bloqueio; adapter ainda não consumido pelo
  dispatch (uso a partir da Fase 3).
- Próximo passo: Fase 3 — Piloto RUMOR.
- Bloco `Atualização de memória` do executor (resumido): Fase 2 concluída e
  validada.

### [2026-12-26] Fase 3.1 — Estratégias RUMOR (26 códigos, sem trocar o dispatch)

- Objetivo: criar `EfeitoRumor` e estratégias sem estado dos 26 códigos RUMOR,
  registrá-las em `RegistroEfeitos`, preservando comportamento e sem alterar o
  dispatch atual.
- Alterações (arquivos): criados `dominio/efeito/rumor/EfeitoRumor.java`,
  `RumorApoio.java` e 24 estratégias (enums singletons: `RumorSemEfeito`,
  `CombateTesouro`, `OoCovarde`, `MuitasBruxas`, `ONavioDeEscravos`,
  `PostoComercialHolandes`, `LasTresTorres`, `CavernasCosteiras`,
  `PerdidoNoMar`, `NobresEspanhois`, `CoresFalsas`, `Casamento`,
  `NaviosBaratosEReparos`, `AlanMacCall`, `Abandonado`, `VisitaAoMarques`,
  `GrandeSuprimento`, `MilharesDeProdutos`, `UmEmpregadorDesesperado`,
  `ADamaDeBranco`, `OEstoquePirata`, `FilhaTagarela`, `DonaldoDozeBolsos`,
  `NavioFantasma`); alterados `RegistroEfeitos` (26 entradas RUMOR como
  `EfeitoRumor`; GLORIA inalterada), `ContextoEfeitoRumor`
  (+`possuiPreparacao`, +`incrementarVersao`), `ContextoEfeitoPartida`
  (+`incrementarVersao`), `Partida` (+`AcessoEfeitos.incrementarVersao`).
  Dispatch `aplicarEfeitoRumor`, allow-list e métodos privados de RUMOR não
  foram tocados.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → BUILD SUCCESS,
  629 testes, 0 falhas; greps confirmam 26 entradas RUMOR, 24 classes
  `EfeitoRumor`, nenhum import de `Partida`/`apresentacao` em
  `dominio/efeito/rumor`, 37 entradas GLORIA ainda `EstrategiaPendente`.
- Decisões tomadas: D-011 aplicada (`aplicar(contexto, jogadorId, rumor)`);
  consolidação permitida para códigos idênticos (`RumorSemEfeito` para
  `RUMOR_PADRAO`/`RUMOR_TESTE`; `CombateTesouro` parametrizado para
  `ILHA_DO_TESOURO`/`TESOURO_INDIANO`); demais códigos com classe própria;
  constantes `ALERTA-PIRATA` e `reivindicar-navio` replicadas nas estratégias
  para não importar `Partida`; `possuiPreparacao` reaproveitada do adapter;
  `incrementarVersao` adicionada para fidelidade do ramo de movimentação de
  NPC.
- Pendências/riscos: dispatch ainda chamava métodos privados antigos
  (resolvido na 3.2); `RegistroEfeitos.rumor()` passou a expor
  `Registro<EfeitoRumor>`; estratégias de escolha retornam
  `ResultadoEfeitoRumor(true, "Escolha pendente: ...")` pois o contexto abre
  a janela sem retorno; código em branco/desconhecido permanece no chamador.
- Próximo passo: 3.2 — trocar `aplicarEfeitoRumor` por consulta ao registro e
  limpar órfãos.
- Bloco `Atualização de memória` do executor (resumido): 26 estratégias RUMOR
  criadas e registradas; contexto RUMOR ganhou `possuiPreparacao` e
  `incrementarVersao`; core 629 verdes; dispatch e allow-list ainda
  inalterados.

### [2026-12-26] Fase 3.2 — Trocar dispatch RUMOR pelo registro e limpar órfãos

- Objetivo: substituir o `switch` de `aplicarEfeitoRumor` por consulta ao
  `RegistroEfeitos` e remover métodos privados de RUMOR sem chamadores.
- Alterações (arquivos): em `Partida.java`, `aplicarEfeitoRumor` passou a
  consultar `RegistroEfeitos.PADRAO.rumor().obter(codigo)` e aplicar a
  estratégia com `new ContextoEfeitoPartida(this)` (nulo/branco e desconhecido
  → `ResultadoEfeitoRumor(false, "")`); removidos 21 métodos privados órfãos de
  RUMOR (`aplicarOoCovarde`, `aplicarLasTresTorres`,
  `aplicarLasTresTorresOpcao1/2`, `aplicarPostoComercialHolandes`,
  `aplicarPerdidoNoMar`, `aplicarCasamento`, `aplicarGrandeSuprimento`,
  `aplicarCombateTesouro`, `aplicarMuitasBruxas`, `aplicarONavioDeEscravos`,
  `receberQuinzeOurosRumor`, `aplicarNobresEspanhois`, `aplicarCoresFalsas`,
  `aplicarNaviosBaratosEReparos`, `aplicarMilharesDeProdutos`,
  `aplicarADamaDeBranco`, `aplicarOEstoquePirata`, `aplicarFilhaTagarela`,
  `entregarRumorDeEfeito`, `obterRumorDoBaralho`); mantidos helpers ainda
  referenciados por `AcessoEfeitos`/outros fluxos (`abrirEscolhaRumor`,
  `reivindicarNavio`, `concederOuroRumor`, `concederCargasDoBaralho`,
  `repararCanhaoAlanMacCall`, etc.). `efeitoRumorImplementado` já delegava ao
  registro e foi confirmado sem alteração.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test
  -Dtest=RumorEfeitosTest,RumorTest,InvestigacaoRumorTest,PrevisoesTest` →
  49 testes, 0 falhas; `mvn -B -pl mermar-core test` → 629 testes, 0 falhas;
  `mvn -B -pl plugin-mermar -am test` → plugin 390 testes, 0 falhas, reator
  SUCCESS. Orquestrador conferiu `aplicarEfeitoRumor` (porta fina, sem switch)
  e o escopo do diff.
- Decisões tomadas: nenhuma nova decisão de arquitetura; nenhuma
  estratégia/contexto precisou de correção; dispatch não usa `switch` e 26
  estratégias permanecem ativas no registro.
- Pendências/riscos: nenhum bloqueio; helpers de RUMOR restantes em `Partida`
  continuam necessários para `AcessoEfeitos` e fluxos externos; operações de
  contexto podem precisar de ajuste fino nas fases 4–6.
- Próximo passo: Fase 4 — GLORIA e capacidades passivas.
- Bloco `Atualização de memória` do executor (resumido): dispatch RUMOR via
  registro sem `switch`, 21 órfãos removidos, core 629 e plugin 390 verdes.

### [2026-12-26] Fase 4.1 — Estratégias GLORIA sem decisão assíncrona (32 códigos)

- Objetivo: criar `EfeitoGloria` e estratégias sem estado para os 32 códigos
  GLORIA sem decisão assíncrona, registrar em `RegistroEfeitos` e preservar
  comportamento sem alterar o dispatch.
- Alterações (arquivos): criados `dominio/efeito/gloria/EfeitoGloria.java`,
  `GloriaApoio.java` e 32 estratégias (enums singletons: `Sobrevivente`,
  `AcumularEmQualquerPorto`, `Contrabando`, `Motim`, `ExploracaoHabil`,
  `FalsasAcusacoes`, `Tramar`, `OAzarado`, `Traido`, `Neblina`, `Escolta`,
  `ReparosEmergenciais`, `BrindemRapazes`, `PresaFacil`,
  `RerrolarCombateDeTripulacao`, `NavegarPerfeitamente`, `RerrolarCanhao`,
  `RecargaRapida`, `RerrolarNavegacao`, `TiroFrouxo`, `EvitarAbordagem`,
  `RajadaDeVento`, `NavioComUmaHistoria`, `AmizadeConveniente`,
  `VitimaDeInfluencia`, `DiarioDoCapitao`, `SubornoNoMar`, `GrandeEscapada`,
  `AcabarComORum`, `SalveOQuePuder`, `NovosTruques`, `EleFoiPorAli`);
  alterados `RegistroEfeitos` (32 entradas `EfeitoGloria`; 5 pendentes),
  `ContextoEfeitoGloria` (+`rejeitar`), `ContextoEfeitoPartida`
  (+`rejeitar`), `Partida` (+`AcessoEfeitos.rejeitar`). Dispatch
  `aplicarEfeitoGloria`, allow-list, fluxos inline e métodos privados antigos
  intactos.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 629 testes, 0
  falhas; `FronteiraEfeitoTest` 6/6 e `RegistroEfeitosTest` 5/5 verdes;
  `mvn -B -pl plugin-mermar -am test` → plugin 390 testes, 0 falhas.
  Validação extra temporária roteando os 32 pelo registro (revertida): 629
  verdes.
- Decisões tomadas: D-011 aplicada (`aplicar(contexto, jogadorId, sequencia,
  gloria)`); `EfeitoGloria extends RegistroEfeitos.EstrategiaEfeito`;
  rejeições via `contexto.rejeitar`→`registrarRejeicao`, exceto
  `ACUMULAR_EM_QUALQUER_PORTO` que mantém `new RegraJogoException` direto;
  auxiliares compartilhados em `GloriaApoio`.
- Pendências/riscos: 5 códigos ainda em `EstrategiaPendente` (`APRENDIZ_ADEPTO`,
  `PERDOAR`, `MALANDRAGEM`, `ATIVIDADE_NAVAL`, `INTERROGAR`) para a 4.2;
  `gloria()` ainda `Registro<EstrategiaEfeito>`; em
  `FALSAS_ACUSACOES`/`VITIMA_DE_INFLUENCIA` porto ausente cai em fallback.
- Próximo passo: 4.2 — estratégias com decisão/janela e os 5 códigos restantes.
- Bloco `Atualização de memória` do executor (resumido): 32 estratégias GLORIA
  criadas e registradas; `rejeitar` adicionado ao contexto/adapter; 5 códigos
  ainda pendentes; core 629 e plugin 390 verdes; dispatch e fluxos inline
  inalterados.

### [2026-12-26] Fase 4.2 — Estratégias GLORIA com decisão/janela (5 códigos)

- Objetivo: criar estratégias `EfeitoGloria` para os 5 códigos restantes
  (`APRENDIZ_ADEPTO`, `PERDOAR`, `MALANDRAGEM`, `INTERROGAR`,
  `ATIVIDADE_NAVAL`), registrar os 37 códigos e preservar comportamento, sem
  trocar o dispatch.
- Alterações (arquivos): criados
  `dominio/efeito/gloria/{AprendizAdepto,Perdoar,Malandragem,Interrogar,AtividadeNaval}.java`;
  alterados `RegistroEfeitos` (`gloria()` como `Registro<EfeitoGloria>`, 37
  entradas, removidos `EstrategiaPendente`/`entrada(String)`),
  `ContextoEfeitoGloria` (+`incrementarVersao`,
  +`UsoGloriaAnterior`/`ultimoUsoGloriaDeOutroJogador`), `ContextoEfeitoPartida`
  e `Partida` (+import e método em `AcessoEfeitos`). `switch` de
  `aplicarEfeitoGloria` mantido.
- Comandos/testes e resultado: roteamento temporário pelo registro validou
  `GloriaCartasTest,GloriaEspecialistaTest,GloriaGanhoTest` (95 testes) e
  suíte core completa (629 testes), depois restaurado o dispatch antigo;
  pós-restauração `mvn -B -pl mermar-core test` → 629 testes, 0 falhas;
  `mvn -B -pl plugin-mermar -am test` → plugin 390 testes, 0 falhas.
- Decisões tomadas: `UsoGloriaAnterior(carta, efeito)` no contexto GLORIA para
  manter `APRENDIZ_ADEPTO`; `incrementarVersao()` no contrato GLORIA;
  constantes `3`/`5` replicadas nas estratégias.
- Pendências/riscos: `AdaptadorPartidaRemotaTest` apresentou flakiness isolada
  (passou em reexecução); dispatch GLORIA ainda antigo até a 4.5.
- Próximo passo: 4.3 — capacidades de ataque mercante/combate.
- Bloco `Atualização de memória` do executor (resumido): 5 estratégias
  restantes criadas e registradas; `gloria()` tipado como
  `Registro<EfeitoGloria>`; contexto GLORIA ganhou último uso anterior e
  versão; roteamento temporário e suíte restaurada verdes.

### [2026-12-26] Fase 4.3 — Capacidades `EfeitoAtaqueMercante` e `EfeitoCombate`

- Objetivo: expor capacidades de ataque mercante e rerrolagem em combate e
  substituir os 4 pontos inline de `Partida` que comparavam códigos de glória,
  sem mudar comportamento.
- Alterações (arquivos): criados
  `dominio/efeito/EfeitoAtaqueMercante.java` (enum
  `TipoCancelamento { IMPACTO, FUGA }`; `tipoCancelamento()`) e
  `dominio/efeito/EfeitoCombate.java` (`podeRerrolarEm(ContextoUso)`,
  `exigeAcaoAtirar()`, `repeteTodoOTeste()`, defaults `false`);
  `RegistroEfeitos.Registro<E>` ganhou `Optional<T> obter(String, Class<T>)`;
  estratégias `ReparosEmergenciais`/`RerrolarCanhao`/`TiroFrouxo` implementam
  `EfeitoAtaqueMercante` (`IMPACTO`), `EvitarAbordagem`/`RajadaDeVento`
  (`FUGA`); `RerrolarNavegacao` implementa `EfeitoCombate` (`COMBATE_NAVAL` e
  `ATAQUE_MERCANTE`) e `RerrolarCanhao` (`COMBATE_NAVAL`,
  `exigeAcaoAtirar=true`, `repeteTodoOTeste=true`); em `Partida.java`,
  `abrirJanelaGloriaIconesMercante`, `cartasGloriaRerrolarNavegacao`,
  `processarGloriaNavegacaoNaval` e `abrirEscolhaDadosGloriaNaval` passaram a
  consultar registro + capacidade.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 629 testes, 0
  falhas; `mvn -B -pl plugin-mermar -am test` → plugin 390 testes, 0 falhas;
  `FronteiraEfeitoTest` verde. Flakiness intermitente pré-existente observada
  em `MenuAcoesFlutuanteTest` e `AdaptadorPartidaRemotaTest` em execuções
  intermediárias (passam isolados; reproduziu-se mesmo revertendo os 4 pontos
  4.3; execução final verde).
- Decisões tomadas: ataque mercante modelado como enum de tipo de
  cancelamento (`IMPACTO`/`FUGA`), sem lógica de decisão; `EfeitoCombate`
  cobre apenas `RERROLAR_NAVEGACAO` e `RERROLAR_CANHAO`;
  `RERROLAR_COMBATE_DE_TRIPULACAO` e `RECARGA_RAPIDA` não implementam
  `EfeitoCombate` (sem switch inline hoje).
- Pendências/riscos: dispatch GLORIA/allow-list/métodos antigos ainda intactos
  (4.5); nenhum bloqueio.
- Próximo passo: 4.4 — capacidades de turno/porto e teste de perícia.
- Bloco `Atualização de memória` do executor (resumido): capacidades
  `EfeitoAtaqueMercante`/`EfeitoCombate` criadas e implementadas pelos 7
  códigos; 4 pontos inline migrados; core 629, plugin 390 e
  `FronteiraEfeitoTest` verdes.

### [2026-12-26] Fase 4.4 — Capacidades de turno/porto/teste de perícia (decisão)

- Objetivo: avaliar a extração de `EfeitoTurno`/`EfeitoPorto`/`EfeitoTestePericia`
  para os efeitos persistentes de GLORIA.
- Alterações (arquivos): nenhuma em código (varredura somente leitura de
  `Partida.java`).
- Comandos/testes e resultado: varredura de todos os literais `EfeitoCarta.*`
  de GLORIA em `Partida.java` (fora do dispatcher) e dos campos de estado
  (`sobreviventesProtegidos`, `acumularOuroQualquerPorto`,
  `bonusContrabandoPorJogador`, `exploracaoHabilAtiva`, `neblinaCombateAtiva`,
  `navioComHistoriaAtivo`, `usosGloria`, `resolucaoGloriaPorJogador`,
  `gloriaNavegacaoOportunidades`): os únicos switches/checagens por código
  restantes eram os 4 pontos já migrados na 4.3.
- Decisões tomadas: **D-012** — não criar interfaces de capacidade sem
  consumidor real; os efeitos persistentes GLORIA já operam por estado e os
  consumidores leem flags/mapas. Reavaliar na Fase 16 (extensibilidade).
- Pendências/riscos: flags sem leitura (`exploracaoHabilAtiva`,
  `neblinaCombateAtiva`, `navioComHistoriaAtivo`) permanecem como estão para
  preservar comportamento atual.
- Próximo passo: 4.5 — trocar dispatch GLORIA pelo registro e limpar órfãos.
- Bloco `Atualização de memória` do executor (resumido): 4.4 encerrada por
  decisão registrada em D-012; nenhum código alterado.

### [2026-12-26] Fase 4.5 — Trocar dispatch GLORIA pelo registro e limpar órfãos

- Objetivo: substituir o `switch` de `aplicarEfeitoGloria` por consulta ao
  registro GLORIA e remover métodos privados órfãos de GLORIA em `Partida`.
- Alterações (arquivos): em `Partida.java`, `aplicarEfeitoGloria` passou a
  consultar `RegistroEfeitos.PADRAO.gloria().obter(gloria.efeitoCodigo())` e
  aplicar a estratégia via `new ContextoEfeitoPartida(this)`; ausência mantém
  `registrarRejeicao(... EFEITO_NAO_IMPLEMENTADO, "Efeito de glória não
  implementado nesta fase: " + gloria.efeitoCodigo())`. Sem `switch`.
  `efeitoGloriaImplementado` já delegava ao registro e permaneceu inalterado.
  Removidos 44 métodos privados sem chamadores (`aplicarNavegarPerfeitamente`,
  `aplicarPerdoar`, `aplicarPerdoarNacao`, `aplicarMalandragem`,
  `aplicarMalandragemAlvo`, `aplicarAtividadeNaval`,
  `movimentosNavalDisponiveis`, `aplicarMovimentoNpcGloria`,
  `aplicarAprendizAdepto`, `aplicarSobrevivente`,
  `aplicarAcumularQualquerPorto`, `aplicarContrabando`, `aplicarMotim`,
  `aplicarExploracaoHabil`, `aplicarFalsasAcusacoes`, `aplicarTramar`,
  `aplicarOAZarado`, `aplicarTraido`, `aplicarNeblina`, `aplicarEscolta`,
  `aplicarReparosEmergenciais`, `aplicarBrindemRapazes`, `aplicarPresaFacil`,
  `aplicarRerrolarCombateTripulacao`, `aplicarRerrolarCanhao`,
  `aplicarRecargaRapida`, `aplicarRerrolarNavegacao`, `aplicarTiroFrouxo`,
  `aplicarEvitarAbordagem`, `aplicarRajadaDeVento`,
  `aplicarNavioComHistoria`, `aplicarAmizadeConveniente`,
  `aplicarVitimaDeInfluencia`, `aplicarDiarioDoCapitao`,
  `aplicarSubornoNoMar`, `aplicarGrandeEscapada`, `aplicarAcabarComORum`,
  `aplicarSalveOQuePuder`, `aplicarNovosTruques`, `aplicarInterrogar`,
  `aplicarEleFoiPorAli`, `outroJogadorNoMar`, `outroJogador`,
  `totalRecompensas`). Mantidos `aplicarEfeitoGloria`,
  `efeitoGloriaImplementado`, `descartarCargaAleatoria`,
  `repararDanosJogador`, `forcarSucessoUltimoTeste`, `abrirEscolhaGloria`,
  `registrarResolucaoGloria`, `atualizarResolucaoGloria` e
  `possuiEspecialista` (usados por `AcessoEfeitos`, `executarUsoCartaGloria` e
  continuações de escolha). Nenhuma estratégia/contexto precisou de correção.
- Comandos/testes e resultado:
  `mvn -B -pl mermar-core test -Dtest=GloriaCartasTest,GloriaEspecialistaTest,GloriaGanhoTest,AtaqueMercanteTrocaCargaCompletoTest,AtaqueMercanteLimiarGloriaDraftTest,CombateNavalTest,CombateRegrasTest,FronteiraEfeitoTest,RegistroEfeitosTest`
  → 151 testes, 0 falhas; `mvn -B -pl mermar-core test` → 629 testes, 0
  falhas; `mvn -B -pl plugin-mermar -am test` → plugin 390 testes, 0 falhas.
- Decisões tomadas: nenhuma nova; dispatch GLORIA via registro sem `switch`,
  37 estratégias ativas e 8 especialistas fora do registro.
- Pendências/riscos: nenhum bloqueio; sem alteração em `Preparacao`,
  `CartasCatalogo`, XML ou expectativas de teste.
- Próximo passo: 4.6 — validação ampliada e consolidação da Fase 4.
- Bloco `Atualização de memória` do executor (resumido): dispatch GLORIA via
  registro sem `switch`, 44 órfãos removidos, allow-list inalterada, core 629
  e plugin 390 verdes.

### [2026-12-26] Fase 4.6 — Validação ampliada e consolidação

- Objetivo: validar a Fase 4 nos dois escopos, consolidar a memória e cumprir
  a política de commit local por fase (D-013).
- Alterações (arquivos): nenhuma de código; atualizada `memoria.md`; commit
  local da Fase 4 (inclui o trabalho das Fases 1–3 ainda não commitado).
- Comandos/testes e resultado: orquestrador executou
  `mvn -B -pl mermar-core test` → BUILD SUCCESS, 629 testes, 0 falhas;
  `mvn -B -pl plugin-mermar -am test` → BUILD SUCCESS, plugin 390 testes, 0
  falhas. Conferido `aplicarEfeitoGloria` como porta fina sem switch, 37
  entradas GLORIA no registro, `FronteiraEfeitoTest` verde e escopo do diff
  (somente `Partida.java`, `dominio/efeito/**`, teste de fronteira e docs).
- Decisões tomadas: D-012 consolidada (4.4 sem interfaces sem consumidor);
  D-013 aplicada (commit local ao fim de cada fase).
- Pendências/riscos: flakiness pré-existente conhecida em
  `MenuAcoesFlutuanteTest`/`AdaptadorPartidaRemotaTest` (passa em reexecução;
  registrar se voltar a falhar).
- Próximo passo: Fase 5 — EVENTO.
- Bloco `Atualização de memória` do executor (resumido): Fase 4 concluída,
  validada e commitada localmente.

### [2026-12-26] Fase 5.1 — Migrar EVENTO (8 códigos), trocar dispatch e limpar órfãos

- Objetivo: extrair os 8 efeitos de EVENTO para `dominio.efeito.evento`,
  registrar no `RegistroEfeitos.evento()`, trocar o dispatch de
  `aplicarEfeitoEvento` e remover órfãos.
- Alterações (arquivos): criados `EfeitoEvento` e estratégias `GuerraEPaz`,
  `Clemencia`, `AtaqueSanJuan`, `MuitoQuieto`, `ForteNoCrime`, `Praga`,
  `Tempestade`, `NpcEntrada` em `mermar-core/.../dominio/efeito/evento/`;
  `RegistroEfeitos` ganhou `evento()` (`Registro<EfeitoEvento>`) com 8
  entradas; em `Partida.java`, `aplicarEfeitoEvento` virou porta fina sem
  `switch` (preservando ordem: entradaNpc → `NPC_ENTRADA`, código vazio →
  placeholder bloqueado, presente → estratégia via `ContextoEfeitoPartida`,
  ausente → "não implementado nesta fase"); removidos 7 métodos privados
  órfãos (`aplicarGuerraEPaz`, `aplicarAtaqueSanJuan`, `aplicarMuitoQuieto`,
  `aplicarForteNoCrime`, `aplicarPraga`, `aplicarTempestade`,
  `aplicarEntradaNpcEvento`). Mantidos `portoDoEvento`,
  `intensidadeTempestadeAtual`, `portaBloqueadaPorPraga`, `eventosVigentes`,
  `ativarNpcsDoEvento`, `resolverEventoDaRodada` e os `if` inline. Nenhuma
  alteração em `ContextoEfeitoEvento`/`ContextoEfeitoPartida` (operações já
  existentes verificadas, inclusive `registrarResolucaoIgnorada`).
- Comandos/testes e resultado: targeted
  `EventoCartaResolucaoTest,EventoNpcTest,CatalogoSessao05Test,EfeitosZonasMapaTest,HabilidadeCapitaoTest,CombateNavalTempestadeDeAcoStressTest,FronteiraEfeitoTest,RegistroEfeitosTest`
  → 94 testes, 0 falhas; `mvn -B -pl mermar-core test` → 629 testes, 0 falhas;
  `mvn -B -pl plugin-mermar -am test` → plugin 390 testes, 0 falhas.
- Decisões tomadas: `RegistroEfeitos.evento()` como registro da família;
  estratégias como enums `INSTANCIA`; `AtaqueSanJuan` mantém cópia local da
  extração de porto do evento (helper de `Partida` mantido para fluxos inline).
- Pendências/riscos: nenhum bloqueio; regras inline de CLEMENCIA/PRAGA/
  ATAQUE_SAN_JUAN/TEMPESTADE permanecem para a Fase 7.
- Próximo passo: Fase 6 — MISSÃO.
- Bloco `Atualização de memória` do executor (resumido): 8 estratégias EVENTO
  criadas e registradas; dispatch via registro sem switch; 7 órfãos removidos;
  core 629 e plugin 390 verdes.

### [2026-12-26] Fase 5.2 — Validação e consolidação

- Objetivo: validar a Fase 5 nos dois escopos e cumprir D-013.
- Alterações (arquivos): nenhuma de código; atualizada `memoria.md`; commit
  local da fase.
- Comandos/testes e resultado: orquestrador executou
  `mvn -B -pl mermar-core test` → 629 testes, 0 falhas; e
  `mvn -B -pl plugin-mermar -am test` → plugin 390 testes, 0 falhas. Revisado
  `aplicarEfeitoEvento` (porta fina sem switch) e escopo do diff (`Partida`,
  `RegistroEfeitos`, `dominio/efeito/evento/`).
- Decisões tomadas: nenhuma nova; itens de regra inline anotados para a Fase 7.
- Pendências/riscos: nenhum bloqueio.
- Próximo passo: Fase 6 — MISSÃO.
- Bloco `Atualização de memória` do executor (resumido): Fase 5 concluída,
  validada e commitada localmente.

### [2026-12-26] Fase 6.1 — Interface `EfeitoMissao`, registro de missão e `CartaCorsaria`

- Objetivo: ajustar `EfeitoMissao` para participar do registro, criar
  `CartaCorsaria` parametrizada pelos 4 códigos de corso e delegar
  `Partida.nacaoCorsaria` ao registro.
- Alterações (arquivos): `EfeitoMissao` passou a estender
  `RegistroEfeitos.EstrategiaEfeito` (defaults mantidos); criado
  `dominio/efeito/missao/CartaCorsaria.java` (enum `HOLANDA`, `FRANCA`,
  `ESPANHA`, `INGLATERRA`); `RegistroEfeitos` ganhou `missao()`
  (`Registro<EfeitoMissao>`) com os 4 códigos de corso; `Partida.nacaoCorsaria`
  consulta `missao()` (`missao == null → null`, presente → `nacaoCorsaria()`,
  ausente → `null`).
- Comandos/testes e resultado: targeted
  `MissaoTest,MissaoEfeitosTest,ResolucaoMissaoTest,FronteiraEfeitoTest,RegistroEfeitosTest`
  → 60 testes, 0 falhas; `mvn -B -pl mermar-core test` → 629 testes, 0 falhas.
- Decisões tomadas: registro de missão parcial e explícito (sem placeholders);
  `CartaCorsaria` enum sem estado; nenhum hook adicional além dos defaults.
- Pendências/riscos: demais 21 códigos para 6.2/6.3.
- Próximo passo: 6.2 — validações e conclusões específicas de porto.
- Bloco `Atualização de memória` do executor (resumido): `CartaCorsaria` criada
  e registrada; `nacaoCorsaria` via registro; core 629 verdes.

### [2026-12-26] Fase 6.2 — Regras de MISSÃO no fluxo de porto, prazo, pós-conclusão e JSON

- Objetivo: migrar regras por código de `FRAUDE_SUJA`, `CARGA_PRECIOSA`,
  `POSTOS_COMERCIAIS_HOLANDESES`, `INTIMIDAR_ESTALEIRO`, `O_PAI_DA_DESCULPA`,
  `ESCOLTA_REAL`, `MATE_A_ESCORIA_PIRATA` e `MERCADORES_FRANCESES_DEVEM_MORRER`
  (porto, progresso, prazo, pós-conclusão e JSON privado).
- Alterações (arquivos): `EfeitoMissao` (hooks default +
  records `ResultadoProgresso`, `RecompensaConclusao`,
  `TesteSequenciaConclusao`), `ContextoEfeitoMissao`/`ContextoEfeitoPartida`/
  `AcessoEfeitos` (`rejeitar`, `exigirAtividadeMissaoNaoUsada`,
  `registrarAtividadeMissao`, `adicionarPostoMissao`, `nacaoDe`),
  `RegistroEfeitos` (+8 estratégias em `missao()`), `Partida` (pontos de
  missão da 6.2 via registro+capacidades); criadas 8 estratégias em
  `dominio.efeito.missao` (`FraudeSuja`, `CargaPreciosa`,
  `PostosComerciaisHolandeses`, `IntimidarEstaleiro`, `OPaiDaDesculpa`,
  `EscoltaReal`, `MateAEscoriaPirata`, `MercadoresFrancesesDevemMorrer`).
- Comandos/testes e resultado: targeted 81 testes verdes; `mermar-core` 629
  verdes; `plugin-mermar -am` 390 verdes (reator SUCCESS).
- Decisões tomadas: progresso de POSTOS executado pela estratégia via contexto;
  conclusão de INTIMIDAR_ESTALEIRO por `concluirForaDoPorto` + hooks; CARGA_PRECIOSA
  valida porto próprio e devolve `RecompensaConclusao`; O_PAI_DA_DESCULPA
  fornece dois testes via `testesSequenciaConclusao` com fallback genérico.
- Pendências/riscos: fluxos externos e demais códigos para 6.3/6.4.
- Próximo passo: 6.3 — fluxos externos e registro completo.
- Bloco `Atualização de memória` do executor (resumido): 8 estratégias criadas
  e registradas; hooks/contexto mínimos; core 629 e plugin 390 verdes.

### [2026-12-26] Fase 6.3 — Regras de MISSÃO em fluxos externos e registro completo (25 códigos)

- Objetivo: migrar verificações inline de missão em rastreio, ataque mercante,
  venda, combate de tripulação e bônus pós-combate para o registro +
  capacidades, completar o registro com os 25 códigos e adicionar teste do
  inventário do registro.
- Alterações (arquivos): criados `Cacado`, `FloraDeFauna`,
  `ContrabandoDeArmas`, `MagiaNegra`, `ReunirPoder`, `ReunirInformacao`,
  `ColonosEmPerigo`, `LillyLivre`, `TransporteDePrisioneiro`, `DataProibida`,
  `SigaOCaminho`, `OPerito` e `ContratadorDeNavio` em
  `dominio/efeito/missao/`; ajustados `CartaCorsaria`, `FraudeSuja`,
  `MercadoresFrancesesDevemMorrer`; `RegistroEfeitos.missao()` passou de 12
  para exatamente 25 códigos; `EfeitoMissao` ganhou hooks (`concluiRastreioPirata`,
  `permiteRastreioSemZonaConclusao`, `suspendeRecompensaAcaoAtaqueMercante`,
  `suspendeGloriaSaqueAtaqueMercante`, `bonusAtaqueMercante`,
  `contaEventoAtaqueMercante`, `ajusteVenda`, `aoVencerCombateTripulacao`,
  `bonusPorDerrotaMercadorFrances`) e records `AjusteVenda`/`ResultadoBonusEvento`;
  `ContextoEfeitoMissao`/adapter ganharam `alvoEhPirata`; `Partida` migrou
  `concluirRastreio`, `iniciarAtaqueMercante`, `resolverAtaqueMercante`,
  `executarVendaPorto`, `concluirMissaoPorCombateTripulacao` e
  `concederBonusMercadoresFranceses`; `Missao.motivoPlaceholder` consulta o
  registro; `RegistroEfeitosTest` ganhou testes dos 25 códigos e das famílias.
- Comandos/testes e resultado: foco 115 testes verdes; `mermar-core` 631
  verdes; `plugin-mermar -am` 390 verdes.
- Decisões tomadas: conclusão de `ATAQUE_MERCANTE`, `DERROTAR_PIRATA` e
  `DERROTAR_EMBARCACAO` permanece genérica por
  `TipoConclusaoMissao`/`recompensaOuro`; `INTIMIDAR_ESTALEIRO` em
  `executarCompraModificacao` ainda por `possuiBeneficioMissao` (tratado na 6.4).
- Pendências/riscos: flakiness pré-existente de `MenuAcoesFlutuanteTest`;
  checagens de apresentação em `plugin-mermar` fora do escopo de domínio.
- Próximo passo: 6.4 — limpeza final e validação.
- Bloco `Atualização de memória` do executor (resumido): 25 códigos registrados;
  verificações externas migradas; core 631 e plugin 390 verdes.

### [2026-12-26] Fase 6.4 — Limpeza final de MISSÃO e validação

- Objetivo: migrar a última regra inline por código de missão
  (`INTIMIDAR_ESTALEIRO` em `executarCompraModificacao`), confirmar ausência
  de regras por código de missão fora de `dominio.efeito` e de métodos
  órfãos, e validar a Fase 6.
- Alterações (arquivos): `EfeitoMissao` ganhou
  `record BeneficioCompraModificacao(int custo, String rotulo)` e hook default
  `beneficioCompraModificacao(...)`; `IntimidarEstaleiro` consulta
  `possuiBeneficioMissao` e retorna `(1, INTIMIDAR_ESTALEIRO)`; em
  `Partida.executarCompraModificacao`, o `else if` por código foi trocado por
  consulta às estratégias de `RegistroEfeitos.PADRAO.missao()` com
  `codigos().stream().sorted()` (determinismo), preservando precedência
  (`ZONA_ST_JOHN` → habilidade → missão → `naviosBaratos`), cálculo via
  `RegrasEstaleiro.custoModificacao` e JSON.
- Verificação: grep dos 25 códigos de MISSÃO em `mermar-core/src/main/java`
  fora de `dominio/efeito` e `EfeitoCarta.java` sem ocorrências; `Partida`
  sem regras por código de missão; referências restantes são
  RUMOR/GLORIA/EVENTO. Nenhum método privado órfão encontrado (439 privados
  varridos).
- Comandos/testes e resultado: targeted 136 testes, 0 falhas; `mermar-core`
  631 testes, 0 falhas; `plugin-mermar -am` BUILD SUCCESS (core 631, plugin
  390, adaptador de rede 55).
- Decisões tomadas: hook sem `Missao` (benefício é estado ativado); varredura
  ordenada por código.
- Pendências/riscos: nenhum bloqueio.
- Próximo passo: consolidação da Fase 6 e Fase 7.
- Bloco `Atualização de memória` do executor (resumido): Fase 6.4 concluída;
  última regra inline de missão migrada; sem literais de missão em `Partida`;
  core 631 e plugin 390 verdes.

### [2026-12-26] Fase 6.5 — Validação e consolidação da Fase 6

- Objetivo: validar a Fase 6 nos dois escopos e cumprir D-013.
- Alterações (arquivos): nenhuma de código; atualizada `memoria.md`; commit
  local da Fase 6.
- Comandos/testes e resultado: orquestrador executou
  `mvn -B -pl mermar-core test` → BUILD SUCCESS, 631 testes, 0 falhas; e
  `mvn -B -pl plugin-mermar -am test` → BUILD SUCCESS, plugin 390 testes, 0
  falhas. Revisado escopo (`Missao.java`, `Partida.java`, `EfeitoMissao`,
  `ContextoEfeitoMissao`, `RegistroEfeitos`, adapter, `RegistroEfeitosTest`,
  `dominio/efeito/missao/`).
- Decisões tomadas: nenhuma nova.
- Pendências/riscos: nenhum bloqueio; `RegistroEfeitosTest` agora cobre as 25
  missões e a integridade das demais famílias.
- Próximo passo: Fase 7 — Consolidação e limpeza.
- Bloco `Atualização de memória` do executor (resumido): Fase 6 concluída,
  validada e commitada localmente.

### [2026-12-26] Fase 7.1 — Consolidação, API genérica, documentação e validação final

- Objetivo: fechar a Parte I — confirmar ausência de dispatch por código em
  `Partida`, expor a consulta genérica `efeitoImplementado` (D-015), revisar
  testes de registro/fronteira, atualizar o `README.md` e validar a suíte
  completa.
- Alterações (arquivos): `RegistroEfeitos.contem(TipoCarta, String)` (RUMOR/
  GLORIA/EVENTO/MISSAO consultam o respectivo registro; CARGA/MODIFICACAO/
  ARMA_ESPECIAL e nulos retornam `false`); `Partida.efeitoImplementado(TipoCarta,
  String)` público; `efeitoRumorImplementado`/`efeitoGloriaImplementado`
  delegam a ele sem depreciação; `RegistroEfeitosTest` (+3 testes: consulta
  genérica por família, isolamento/nulos/data-driven, delegação das consultas
  por família); `FronteiraEfeitoTest` endurecido para aceitar import de
  `Partida` somente em `contexto/ContextoEfeitoPartida.java` (+1 teste);
  `README.md` (subcamada `dominio.efeito` em "Núcleo — domínio", verificação
  de fronteira e testes). Confirmados: sem imports não usados em
  `Partida.java`, sem métodos privados órfãos (440 privados, 0 órfãos), sem
  `switch`/`case` de código de efeito em `Partida` (os 12 `switch` são de
  ações/enums/fluxos); `Preparacao`/`CartasCatalogo` inalterados (D-016).
- Comandos/testes e resultado: targeted
  `mvn -B -pl mermar-core test -Dtest=RegistroEfeitosTest,FronteiraEfeitoTest,FronteiraDominioTest`
  → 19 testes, 0 falhas; `mvn -B test` na raiz → BUILD SUCCESS (contrato de
  rede 13, provedor genérico 65 com 1 skipped, `mermar-core` 635,
  `mermar-rede-adapter` 55, `plugin-mermar` 390; 0 falhas;
  `MenuAcoesFlutuanteTest`/`AdaptadorPartidaRemotaTest` verdes; fluxos com
  `JanelaSuspensao` verdes). Orquestrador reexecutou
  `mvn -B -pl mermar-core test` → 635 testes, 0 falhas.
- Decisões tomadas: D-014 (A-002) records por família mantidos; D-015 (A-003)
  consulta genérica `RegistroEfeitos.PADRAO.contem(TipoCarta, codigo)` +
  `Partida.efeitoImplementado(TipoCarta, codigo)` (fachadas por família
  mantidas, sem depreciação; A-011 na Fase 17); D-016 (A-004) "efeito
  implementado" continua no domínio via registro, `Preparacao`/`CartasCatalogo`
  seguem com o campo JSON.
- Pendências/riscos: nenhum bloqueio; `if`s inline de estado/passivo RUMOR/
  EVENTO permanecem como orquestração (sem dispatch); switch de validação de
  metadados em `Rumor.dadosMinimosDoEfeitoPresentes` fora do escopo; fachadas
  antigas sem depreciação (A-011/Fase 17); Parte II (fases 8–17) não iniciada.
- Próximo passo: reportar a conclusão da Parte I ao usuário e aguardar
  liberação para iniciar a Parte II (Fase 8).
- Bloco `Atualização de memória` do executor (resumido): Fase 7.1 concluída,
  validada; D-014/D-015/D-016 registradas; suíte completa verde (core 635,
  rede 55, plugin 390).

### [2026-12-26] Fase 7.2 — Encerramento da Parte I

- Objetivo: consolidar a Fase 7, encerrar a Parte I e preparar o handoff da
  Parte II.
- Alterações (arquivos): nenhuma de código; atualizada `memoria.md`; commit
  local da Fase 7.
- Comandos/testes e resultado: orquestrador reexecutou
  `mvn -B -pl mermar-core test` → 635 testes, 0 falhas; conferido escopo do
  diff (`README.md`, `Partida.java`, `RegistroEfeitos.java`, `FronteiraEfeitoTest`,
  `RegistroEfeitosTest`, `memoria.md`).
- Decisões tomadas: nenhuma nova; critérios globais da Parte I do
  `docs/plano/efeitos/README.md` atendidos (ver relatório da 7.1).
- Pendências/riscos: fachadas antigas sem depreciação (A-011/Fase 17);
  `if`s inline de estado/passivo RUMOR/EVENTO permanecem como orquestração;
  Parte II pendente de liberação do usuário.
- Próximo passo: Parte II — Fase 8 (decisões pendentes tipadas).
- Bloco `Atualização de memória` do executor (resumido): Parte I (fases 1–7)
  concluída, validada e commitada localmente.

### [2026-12-26] Fase 8.1 — Inventário de decisões e janelas

- Objetivo: mapear todos os fluxos de decisão/janela, classificá-los e
  recomendar a modelagem A-005.
- Alterações (arquivos): nenhuma no repo; criado
  `files/inventario-decisoes.md`.
- Comandos/testes e resultado: varredura somente leitura de
  `Partida.java`/`JanelaSuspensao`/`GanchosPartida`/contextos/testes; 42 fluxos
  lógicos mapeados (33 call sites de `abrirJanelaSuspensao` + 9 estratégias via
  2 despachantes + sucessão + `definirDecisaoPendente`).
- Decisões tomadas: recomendação Opção 1 híbrida (D-017/A-005):
  `SolicitacaoDecisao` + `ContinuacaoDecisao` selado + `ValidadorDecisao`
  selado + `AposResolver`, `JanelaSuspensao` como DTO de apresentação.
- Pendências/riscos: prefixos de id são contrato externo; estado mutável
  capturado; ordem de `aposResolver`; sucessão especial; ganchos.
- Próximo passo: 8.2 — modelo base e remoção dos campos callback.
- Bloco `Atualização de memória` do executor (resumido): inventário de 42
  fluxos concluído; recomendação Opção 1.

### [2026-12-26] Fase 8.2 — Modelo base de decisão tipada

- Objetivo: criar o modelo tipado de decisão e remover os campos `BiConsumer`/
  `Consumer` do estado de `Partida`, preservando comportamento.
- Alterações (arquivos): criados `dominio/decisao/{AposResolver,
  ContinuacaoDecisao,ValidadorDecisao,SolicitacaoDecisao}.java`; alterado
  `Partida.java` (campo único `decisaoEmAberto`, adaptador legado, 33 call
  sites com `AposResolver` tipado: 20 `AVANCAR_TURNO_SE_SEM_ACOES`, 2
  `PROCESSAR_PROXIMOS_ENCONTROS_NPC`, 1 `ConcluirRodadaEIniciarTurnos`, 11
  `NENHUM`).
- Comandos/testes e resultado: targeted 123 testes verdes; `mermar-core` 635
  testes, 0 falhas; `plugin-mermar -am` reator SUCCESS (plugin 390).
- Decisões tomadas: pacote `dominio.decisao`; `ConcluirRodadaEIniciarTurnos`
  guarda `Rodada`/`Carta`; `ValidadorDecisao.ExigirOpcao` criado; variantes
  legadas temporárias mantidas para 8.3.
- Pendências/riscos: `Runnable aoTerminarCombate` (Fase 9); `JanelaSuspensao`
  e callbacks legados ainda usados pelos fluxos não migrados.
- Próximo passo: 8.3a — RUMOR/GLÓRIA tipados.
- Bloco `Atualização de memória` do executor (resumido): modelo criado;
  `Partida` sem campos de callback de decisão; core 635 e plugin 390 verdes.

### [2026-12-26] Fase 8.3a — RUMOR e GLÓRIA tipados

- Objetivo: migrar os fluxos de escolha de RUMOR (5 estratégias) e GLÓRIA (4)
  para continuações tipadas, removendo `Function<String,String>`.
- Alterações (arquivos): criados `DadosEscolhaRumor`, `DadosEscolhaGloria`,
  `EscolhasEfeitoTipadasTest`; `ContinuacaoDecisao.ContinuacaoEfeitoRumor`/
  `ContinuacaoEfeitoGloria`; `aplicarEscolha` em `EfeitoRumor`/`EfeitoGloria`;
  `solicitarEscolhaRumor/Gloria` nos contextos; estratégias migradas; `Partida`
  e `AcessoEfeitos` despacham pelo `RegistroEfeitos`.
- Comandos/testes e resultado: targeted 169 testes verdes; `mermar-core` 638
  testes, 0 falhas; `plugin-mermar -am` SUCCESS (plugin 390) após reexecutar
  flaky conhecido.
- Decisões tomadas: `DadosEscolhaRumor(cartasDesenhadas)` para
  `FilhaTagarela`; `DadosEscolhaGloria(rumorAtual,rumorNovo)` para
  `Interrogar`; `ValidadorDecisao.NENHUM`; `aplicarEscolha` retorna `String`.
- Pendências/riscos: legado restante em porto/evento/mercante/combate (8.3b–e).
- Próximo passo: 8.3b — porto/rumor/missão/habilidades e sucessão.
- Bloco `Atualização de memória` do executor (resumido): RUMOR/GLÓRIA sem
  callbacks; core 638 e plugin 390 verdes.

### [2026-12-26] Fase 8.3b — Porto/rumor/missão/habilidades simples tipados

- Objetivo: migrar os fluxos `RUMOR_ESCOLHA_`, `RUMOR_HABILIDADE_`,
  `DONALDO_CARGA_`, `GLORIA_RECOLHA_`, `DESCARTE_GLORIA_`,
  `ESPECIALISTA_PAGAMENTO_`, `MISSAO_ESCOLHA_`, `RASTREAR_HABILIDADE_` e
  validar sucessão/API genérica.
- Alterações (arquivos): `ContinuacaoDecisao` (+9 records: `ContinuacaoRastrearHabilidade`,
  `ContinuacaoDonaldoCarga`, `ContinuacaoGloriaRecolha`,
  `ContinuacaoDescarteGloria`, `ContinuacaoMissaoEscolha`,
  `ContinuacaoRumorHabilidade`, `ContinuacaoRumorEscolhaUnico`,
  `ContinuacaoRumorEscolhaMultiplo`, `ContinuacaoEspecialistaPagamento`);
  `Partida.java` (overload de `abrirDecisaoTipada` com dados/validador, call
  sites e handlers).
- Comandos/testes e resultado: targeted 240 testes verdes; `mermar-core` 638
  testes, 0 falhas; `plugin-mermar -am` SUCCESS (plugin 390) após reexecutar
  flaky conhecido.
- Decisões tomadas: todos os fluxos migrados tinham validador nulo;
  `MISSAO_ESCOLHA_` guarda ids e resolve `Missao` via `localizarMissao`;
  `TestePericia` imutável carregado nos records de habilidade; sucessão já
  usava `SolicitacaoDecisao.semContinuacao`.
- Pendências/riscos: evento/NPC/ganchos, ataque mercante e combate continuam
  legados.
- Próximo passo: 8.3c — evento/NPC/ganchos.
- Bloco `Atualização de memória` do executor (resumido): fluxos de porto/
  rumor/missão/habilidades tipados; core 638 e plugin 390 verdes.

### [2026-12-26] Fase 8.3c — Evento/NPC e ganchos

- Objetivo: migrar `NPC_ESPANHOL_` e o pipeline de evento/NPC; avaliar ganchos.
- Alterações (arquivos): `ContinuacaoDecisao.ContinuacaoNpcEspanhol`;
  `Partida.java` (`executarNpcEspanhol`, `processarAtivacoesDoEvento`/
  `concluirAtivacoesDoEvento` sem `Runnable`, abertura tipada do
  `NPC_ESPANHOL_`).
- Comandos/testes e resultado: targeted 85 testes verdes; `mermar-core` 638
  testes, 0 falhas; `plugin-mermar -am` SUCCESS (plugin 390) após reexecutar
  flakiness conhecida.
- Decisões tomadas: ganchos `GanchosPartida` mantidos no adaptador legado com
  `AposResolver` tipado (testes/API usam `JanelaSuspensao` com lambdas);
  contrato tipado dos ganchos adiado para 8.4.
- Pendências/riscos: ataque mercante e combate ainda legados.
- Próximo passo: 8.3d — ataque mercante.
- Bloco `Atualização de memória` do executor (resumido): evento/NPC tipados;
  ganchos como exceção documentada; core 638 e plugin 390 verdes.

### [2026-12-26] Fase 8.3d — Ataque mercante tipado

- Objetivo: migrar os 7 fluxos `MERCANTE_*` para continuações/validadores
  tipados.
- Alterações (arquivos): `ContinuacaoDecisao` (+7 records
  `ContinuacaoMercante*`), `ValidadorDecisao` (+4 validadores mercantes),
  `Partida.java` (identidade privada do `AtaqueMercante` +
  `proximoIdAtaqueMercante`, call sites via `abrirDecisaoTipada`, despacho,
  `validarOperacaoCarga` por snapshot de ids).
- Comandos/testes e resultado: targeted 151 testes verdes; `mermar-core` 638
  testes, 0 falhas; `plugin-mermar -am` SUCCESS (rede 55, plugin 390) após
  reexecutar flaky conhecido de `AdaptadorPartidaRemotaTest`.
- Decisões tomadas: identidade interna do ataque evita capturar objeto mutável;
  validadores efetivos preservam mensagens/rejeições.
- Pendências/riscos: combate (8.3e) e ganchos (8.4).
- Próximo passo: 8.3e — combate.
- Bloco `Atualização de memória` do executor (resumido): fluxos `MERCANTE_*`
  tipados; core 638 e plugin 390 verdes.

### [2026-12-26] Fase 8.3e — Combate tipado

- Objetivo: migrar as 10 janelas `COMBATE_*` para continuações/validadores
  tipados, preservando comportamento.
- Alterações (arquivos): `ContinuacaoDecisao` (+10 records
  `ContinuacaoCombate*`), `ValidadorDecisao` (+3 validadores de combate),
  `Partida.java` (despacho em `executarContinuacao`/`executarValidador`,
  handlers `executarCombate*`, call sites via `abrirDecisaoTipada`; estado
  mutável recuperado por índice em `impactosPendentesCombate`).
- Comandos/testes e resultado: targeted 54 testes verdes; `mermar-core` 638
  testes, 0 falhas; `plugin-mermar -am` SUCCESS (core 638, rede 55, plugin
  390) após reexecutar flakiness conhecida.
- Decisões tomadas: um record por fluxo de combate; índice para impactos;
  `validarComRejeicao` preserva `exigirOpcaoEscolhida` + `registrarRejeicao`;
  `AposResolver.NENHUM` mantido no combate.
- Pendências/riscos: ganchos `GanchosPartida` seguem legados (8.4).
- Próximo passo: 8.4 — limpeza final e validação.
- Bloco `Atualização de memória` do executor (resumido): fluxos `COMBATE_*`
  tipados; core 638 e plugin 390 verdes.

### [2026-12-26] Fase 8.4 — Fechamento, limpeza e validação

- Objetivo: inventariar usos remanescentes do legado, decidir tratamento dos
  ganchos, limpar código morto e validar a Fase 8.
- Alterações (arquivos): `Partida` isolou o adaptador de ganchos em
  `abrirSuspensaoDeGancho` (única exceção baseada em `JanelaSuspensao`),
  removeu `abrirJanelaSuspensaoLegado` e `AcessoEfeitos.abrirJanelaSuspensao`;
  removidos `abrirJanelaSuspensao` mortos de `ContextoEfeitoRumor`,
  `ContextoEfeitoGloria` e `ContextoEfeitoPartida`; javadocs de
  `GanchosPartida`, `JanelaSuspensao`, `ContinuacaoDecisao` e `ValidadorDecisao`
  documentam a exceção (D-018). Usos de `ContinuacaoDecisao.Legada`/
  `ValidadorDecisao.Legado` só no adaptador de ganchos; `Partida` sem campos
  `BiConsumer`/`Consumer` de decisão (resta `Runnable aoTerminarCombate`,
  Fase 9).
- Comandos/testes e resultado: targeted Fase 8 → 177 testes, 0 falhas;
  `mermar-core` 638 testes, 0 falhas; `plugin-mermar -am` SUCCESS (plugin
  390). Orquestrador reexecutou `mvn -B -pl mermar-core test` → 638 testes,
  0 falhas.
- Decisões tomadas: **D-018** — `GanchosPartida` mantém contrato externo
  `JanelaSuspensao` como exceção isolada; tipar ganchos fica para fase
  futura/Fase 11.
- Pendências/riscos: nenhum bloqueio; pendência residual D-018; 42 fluxos
  migrados; nenhuma mudança de comportamento.
- Próximo passo: Fase 9 — Combate encapsulado.
- Bloco `Atualização de memória` do executor (resumido): Fase 8 concluída,
  validada; ganchos isolados como exceção (D-018); core 638 e plugin 390
  verdes.

### [2026-12-26] Fase 9.1 — Inventário do fluxo de combate

- Objetivo: mapear estado, máquina de estados, cálculo puro, JSON,
  decisões tipadas de combate e propor A-006.
- Alterações (arquivos): nenhuma no repo; criado `files/inventario-combate.md`.
- Comandos/testes e resultado: varredura somente leitura; sem execução de
  testes.
- Decisões tomadas: recomendação Opção A — `EstadoCombateNaval` +
  `MaquinaCombateNaval` em `dominio.combate`, `Partida` orquestra por portas;
  migração incremental 9.2a → 9.2b → 9.2c → 9.3 → 9.4 (D-019/A-006).
- Pendências/riscos: ordem de impactos/eventos, JSON/visão, callback de
  encerramento, tripulação.
- Próximo passo: 9.2a — holder `EstadoCombateNaval`.
- Bloco `Atualização de memória` do executor (resumido): inventário de
  combate pronto; Opção A recomendada.

### [2026-12-26] Fase 9.2a — Extrair estado do combate naval para holder (mecânico)

- Objetivo: mover o estado de combate naval de `Partida` para
  `dominio.combate.EstadoCombateNaval` preservando comportamento.
- Alterações (arquivos): criados `dominio/combate/{EstadoCombateNaval,
  EtapaCombate,ImpactoPendente,PuaOportunidade,ArmaOportunidadeCombate}.java`;
  `Partida.java` usa `estadoCombateNaval` (getters/setters, delegate
  `combateNaval()`); `AcessoEfeitos` ajustado; `ImpactoCombate` mantido em
  `Partida`.
- Comandos/testes e resultado: targeted 70 verdes; `mermar-core` 638 testes,
  0 falhas; `plugin-mermar -am` SUCCESS (core 638, rede 55, plugin 390).
- Decisões tomadas: holder com campos privados/getters-setters; coleções
  internas mutáveis expostas; `etapaCombate` mantido como nome.
- Pendências/riscos: dependência temporária `dominio.combate ->
  Partida.ImpactoCombate`; máquina/portas (9.2b/c), tripulação (9.3) e
  limpeza (9.4) pendentes.
- Próximo passo: 9.2b — impactos.
- Bloco `Atualização de memória` do executor (resumido): holder criado, campos
  extraídos mecanicamente; core 638 e plugin 390 verdes.

### [2026-12-26] Fase 9.2b — Impactos do combate naval na máquina

- Objetivo: extrair fila/resolução de impactos (`IMPACTOS`) para máquina/estado
  em `dominio.combate`, com portas implementadas por `Partida`.
- Alterações (arquivos): criados `MaquinaCombateNaval`, `PassoCombate`,
  `AmbienteCombateNaval`, `ParticipantesCombate` e `AcoesCombateGlobal` em
  `dominio.combate`; `Partida.java` delega `processarFilaImpactos`, abre
  decisões a partir de `PassoCombate` (`abrirDecisaoImpacto`), handlers
  `executarCombateLocalImpacto`/`CascoReforcado`/`HabilidadeMudarLocal` usam a
  máquina e `PortaCombateNaval` adapta dano, local destruído, habilidades,
  casco, eventos e registro de `ImpactoCombate`.
- Comandos/testes e resultado: targeted 70 verdes; `mermar-core` 638 testes,
  0 falhas; `plugin-mermar -am` SUCCESS (core 638, rede 55, plugin 390) após
  reexecutar flaky conhecido `MenuAcoesFlutuanteTest`.
- Decisões tomadas: máquina retorna `PassoCombate` para abertura de decisões em
  `Partida`; `ImpactoCombate` mantido aninhado e registrado via porta;
  `OPCAO_NAO_USAR` local na máquina.
- Pendências/riscos: listas mutáveis expostas; `ImpactoCombate` em `Partida`;
  etapas/rodada (9.2c), tripulação (9.3) e limpeza (9.4).
- Próximo passo: 9.2c — etapas/rodada.
- Bloco `Atualização de memória` do executor (resumido): impactos na máquina;
  core 638 e plugin 390 verdes.

### [2026-12-26] Fase 9.2c — Máquina de combate: continuarCombate, etapas e rodada

- Objetivo: extrair `continuarCombate`, etapas de rodada e peças correlatas
  para a máquina, sem mudar comportamento.
- Alterações (arquivos): `MaquinaCombateNaval.java` (fluxo completo via
  `avancar`, transições de rodada, pos-impactos, encerramento, operações de
  handlers), `PassoCombate.java` (+8 passos), `ParticipantesCombate.java`,
  `AcoesCombateGlobal.java`, `EstadoCombateNaval.java` (javadoc),
  `Partida.java` (handlers finos, abertura de decisões por passo,
  `PortaCombateNaval` ampliada, remoção dos métodos movidos).
- Comandos/testes e resultado: targeted 70 verdes; `mermar-core` 638 testes,
  0 falhas; `plugin-mermar -am` SUCCESS (plugin 390).
- Decisões tomadas: máquina concentra estado/transições; `Partida` mantém
  decisões tipadas, portas, eventos, consequências globais e
  `aoTerminarCombate`; fila/etapa/índice/após-fila só mutados pela máquina.
- Pendências/riscos: caso inalcançável de id de ganhos antes de teste nulo;
  tripulação (9.3); leituras residuais em visão/fachadas (9.4).
- Próximo passo: 9.3 — tripulação/abordagem.
- Bloco `Atualização de memória` do executor (resumido): etapas/rodada na
  máquina; core 638 e plugin 390 verdes.

### [2026-12-26] Fase 9.3 — Tripulação/abordagem encapsulada

- Objetivo: encapsular estado e transições de tripulação/abordagem em
  `dominio.combate`, preservando APIs públicas e consequências em `Partida`.
- Alterações (arquivos): criados `EstadoCombateTripulacao`,
  `AmbienteCombateTripulacao` e `MaquinaCombateTripulacao` em
  `dominio.combate`; `Partida` usa `estadoCombateTripulacao`/
  `maquinaCombateTripulacao`, removeu campos/métodos antigos, adicionou
  `PortaCombateTripulacao` e manteve fachadas públicas; criado
  `MaquinaCombateTripulacaoTest` (3 testes).
- Comandos/testes e resultado: targeted 95 verdes; `mermar-core` 641 testes,
  0 falhas (638 + 3); `plugin-mermar -am` SUCCESS (rede 55, core 641, plugin
  390) após reexecutar flaky de `AdaptadorPartidaRemotaTest`.
- Decisões tomadas: `MaquinaCombateTripulacao` encapsula criação, rodadas
  síncronas, encerramento sem rodada e aplicação via porta; `Partida` mantém
  validações, contexto, consequências (glória/missão/morte/saque/NPC), evento
  `COMBATE_TRIPULACAO_FIM`, versão e encerramento naval da abordagem.
- Pendências/riscos: nenhum bloqueio; `aoTerminarCombate` permanece (D-019).
- Próximo passo: 9.4 — limpeza/validação.
- Bloco `Atualização de memória` do executor (resumido): tripulação
  encapsulada; core 641 e plugin 390 verdes.

### [2026-12-26] Fase 9.4 — Limpeza, validação final e fechamento da Fase 9

- Objetivo: verificar critérios da Fase 9, remover órfãos de combate em
  `Partida` e validar core/plugin/reator completos.
- Alterações (arquivos): `Partida.java` (removidos
  `habilidadeCombateDisponivel`/`registrarUsoHabilidadeCombate`/
  `chaveHabilidadeCombate`, uso de `maquinaCombateNaval.iniciarPosCombate()`);
  `MaquinaCombateNaval.java` (`iniciarPosCombate`, `registrarUsoHabilidade`,
  `habilidadeDisponivel`; `processarFilaImpactos` privado);
  `AcoesCombateGlobal.java` (removido `habilidadeCombateDisponivel`). Sem
  mudanças em `dominio.decisao`, `Combate`, `Tripulacao` ou testes.
- Comandos/testes e resultado: targeted Fase 9 → 102 testes, 0 falhas;
  `mermar-core` 641 testes, 0 falhas; `plugin-mermar -am` SUCCESS (core 641,
  rede 55, plugin 390); `mvn -B test` na raiz → 1ª execução falhou por flaky
  conhecido `AdaptadorPartidaRemotaTest`, reexecução BUILD SUCCESS (13 + 65/1
  skip + 641 + 55 + 390; 0 falhas).
- Decisões tomadas: estado/transições de combate encapsulados em
  `dominio.combate`; `Partida` sem campos de etapa/fila/índice/oportunidades
  e sem `switch (etapaCombate)`; `ImpactoCombate` mantido aninhado como
  pendência residual; `aoTerminarCombate` mantido (D-019).
- Pendências/riscos: `Partida.ImpactoCombate` aninhado (Fase 12/13);
  `aoTerminarCombate`; `GanchosPartida` D-018; `combates` histórico e ponte
  `AcessoEfeitos`; ausência de teste dedicado de `MaquinaCombateNaval`/
  fronteira `dominio.combate` (avaliar Fase 11/17).
- Próximo passo: Fase 10 — Comandos tipados e handlers.
- Bloco `Atualização de memória` do executor (resumido): Fase 9 concluída e
  validada; core 641, rede 55, plugin 390 verdes; `mvn -B test` verde.

### [2026-12-26] Fase 9.5 — Consolidação e commit da Fase 9

- Objetivo: consolidar a memória e cumprir D-013.
- Alterações (arquivos): nenhuma de código; atualizada `memoria.md`; commit
  local da Fase 9.
- Comandos/testes e resultado: conferido relatório da 9.4 (suíte completa
  verde); escopo do diff revisado (dominio/combate, Partida, testes novos).
- Decisões tomadas: nenhuma nova (A-006/D-019 consolidada).
- Pendências/riscos: listadas na 9.4 para fases futuras.
- Próximo passo: Fase 10 — Comandos tipados e handlers (A-007).
- Bloco `Atualização de memória` do executor (resumido): Fase 9 concluída,
  validada e commitada localmente.

### [2026-12-26] Fase 10.1 — Inventário de comandos e guardas

- Objetivo: listar ações/aliases, campos por comando, resultados, guardas
  comuns e responsabilidades de `Partida.aplicarComando`.
- Alterações (arquivos): somente `memoria.md`; código não alterado.
- Inventário: preparação/draft/sucessão/evento (`ESCOLHER_NAVIO`,
  `ESCOLHER_CAPITAO_DRAFT`, `ESCOLHER_SUCESSOR`, `ESCOLHER_EVENTO`); modo teste
  (`ADICIONAR_CARTA_TESTE`, `ADICIONAR_RECURSO_TESTE`); turno/decisão
  (`CONFIRMAR_RESUMO`, `RESOLVER_DECISAO`, `MOVER`, `RASTREAR`, `PASSAR`,
  `USAR_CARTA_GLORIA`, `APOSENTAR`, `DECLARAR_VITORIA`, `APLICAR_SAQUE`,
  `PAGAR_PERDAO`); porto (`ACAO_PORTO`, atividades e payloads variados);
  enterro (`ENTERRAR_OURO`). Aliases `DECLARAR`/`DECLARAR_META` →
  `DECLARAR_VITORIA` e `ENTERRAR` → `ENTERRAR_OURO`, com normalização sem
  distinção de caixa; `ENTERRAR` também é atividade de porto.
- Resultados/compatibilidade: `ResultadoComando` preserva
  `aplicado`/`duplicado`/`sequencia`/`resultado`; `ResultadoJogo` é adaptador.
  `ServicoPartida.executar` mantém overloads por `IntencaoJogo` e ação-string;
  adaptador local e política automática consomem intenções.
- Guardas e ordem (evidência: `Partida.java:701–895`): jogador, encerramento,
  sequência positiva, duplicidade, próxima sequência exata, comando/ação
  presentes, aliases, fluxos antecipados de preparação/perdão/evento/teste/
  resumo, decisão pendente, ações livres/turno/prazo de missão e despacho.
  Rejeições devem manter `registrarRejeicao` e a ordem.
- Decisões: A-007 fechada como D-020 após confirmação do usuário: variantes
  granulares por comando/subação, codec na borda de aplicação e preservação
  das fábricas/API de compatibilidade existentes.
- Comandos/testes e resultado: nenhuma execução necessária para inventário
  somente-leitura; nenhum teste executado.
- Pendências/bloqueios: A-007 foi fechada como D-020; código da 10.2 ainda não
  estava executado no momento desta entrada.
- Próximo passo: Fase 10.2 — modelar intenções tipadas e codec.

### [2026-12-26] Fase 10.2 — Modelar intenções tipadas e codec

- Objetivo: criar intenções seladas granulares por comando/subação e codec
  JSON↔intenção na borda, preservando as fábricas e APIs existentes.
- Alterações (arquivos): `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/comando/ComandoJogo.java`
  (novo), `mermar-core/src/main/java/com/dsg/nexusmod/mermar/aplicacao/CodecComandoJogo.java`
  (novo), `IntencaoJogo.java`,
  `ServicoPartida.java` e `mermar-core/src/test/java/com/dsg/nexusmod/mermar/aplicacao/CodecComandoJogoTest.java`
  (novo).
- Decisões: executada D-020; cada variante preserva o documento original,
  mantendo aliases, campos opcionais/desconhecidos e conteúdo dos payloads.
  `IntencaoJogo` mantém `comando()` como `dominio.ComandoJogo` e expõe `tipada()`;
  `ServicoPartida.executar(..., String)` continua adaptando pela fachada.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` — BUILD SUCCESS,
  645 testes, 0 falhas; `git diff --check` — sem problemas.
- Pendências/riscos: variantes fornecem acesso tipado aos campos centrais,
  mantendo o documento para fidelidade total e extensões futuras; nenhuma
  alteração ao despacho em `Partida` nesta subtarefa.
- Próximo passo: Fase 10.3 — extrair guardas comuns e migrar o despacho para
  handlers, sem alterar ordem de validação ou comportamento.

### [2026-12-26] Fase 10.3 — Handlers de ação e guardas comuns

- Objetivo: extrair validações base e conduzir o fluxo de comandos tipados a
  handlers, preservando a raiz do agregado e o caminho de compatibilidade.
- Alterações (arquivos): `Partida.java`, `ServicoPartida.java`,
  `dominio/comando/ComandoJogo.java`, `aplicacao/IntencaoJogo.java`,
  `CasosUsoPartidaTest.java`; o codec permanece na borda de aplicação.
- Decisões: a hierarquia selada fica em `dominio.comando`, sem dependência do
  domínio para `aplicacao`. `ServicoPartida` chama
  `Partida.aplicarComandoTipado`; a assinatura pública legada continua
  disponível e não fica ambígua para `null`. `Partida` roteia os fluxos
  antecipados por variantes; `HandlerComandos` usa switches selados para
  ações de turno e subações conhecidas de porto. Caminhos legados permanecem
  para chamadas com documento, variantes desconhecidas e atividades não
  reconhecidas, preservando rejeições existentes.
- Comandos/testes e resultado: testes focados com comparação tipada/legada,
  guardas de sequência/idempotência e venda/seleção de navio; `mvn -B -pl
  mermar-core test` — 649 testes, 0 falhas; `git diff --check` verde.
- Pendências/riscos: `HandlerComandos` é colaborador interno de `Partida` para
  manter acesso aos métodos privados do agregado; não foram movidas regras de
  ação nem alterado o JSON.
- Próximo passo: 10.4 — validar compatibilidade de consumidores, limpar a
  documentação e rodar as suítes ampliadas.

### [2026-12-26] Fase 10.4 — Validação e limpeza

- Objetivo: validar o aceite da Fase 10 e registrar o estado final da
  compatibilidade/hand-off.
- Alterações (arquivos): documentação da Fase 10, `memoria.md`; código/tests
  da Fase 10.2–10.3 revisados, sem novas alterações nesta etapa.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` — 649 testes,
  0 falhas; primeira `mvn -B -pl plugin-mermar -am test` falhou somente em
  `MenuAcoesFlutuanteTest.rotaEmRedeParaNaZonaDeInterrupcaoSemConsumirTrechosRestantes`
  (flaky já conhecido); segunda execução passou (core 649, rede 55, plugin
  390); `mvn -B test` raiz — BUILD SUCCESS; `git diff --check` passou.
- Decisões: nenhum contrato JSON, mensagem, ordem de validação ou assinatura
  preexistente foi alterado; D-020 aplicada.
- Pendências/riscos: A-008 permanece aberta para a Fase 11; nenhum bloqueio
  residual da Fase 10.
- Próximo passo: commit local da Fase 10 conforme D-013; depois iniciar a
  Fase 11 somente após fechar A-008.

### [2026-12-26] Fase 11.1 — Inventário de projeções e JSON

- Objetivo: mapear métodos de projeção/JSON no escopo (visão pública/privada,
  visão autorizada, preparação/tabuleiro), consumidores, contratos e desenho
  para `aplicacao.projecao`.
- Alterações (arquivos): somente `memoria.md` (D-021, handoff); código não
  alterado.
- Inventário (resumo): projeções no escopo em `Partida.visaoPara` (8241),
  `visaoPublicaPara` (8279), `visaoPrivadaPara` (8570), helpers públicos/privados
  (8363–8889), `Tabuleiro.visaoPublicaJson` (334) e
  `Preparacao.visaoPara`/`visaoPublicaJson`/`visaoPrivadaJson`/`decisaoPendenteJson`
  (800–984). Consumidores: `ServicoPartida`, `PortaPartida`, `AdaptadorPartidaLocal`,
  `ModeloPartida`, `mermar-rede-adapter` (`ServidorPartida`,
  `AdaptadorProtocoloJson`, `AdaptadorPartidaRemota`), `plugin-mermar`
  (`TabuleiroPanel`, `AdaptadorEventosRede`) e testes de visão/preparação/
  tabuleiro/fronteira. Contratos de chaves JSON mapeados (documento autorizado,
  `visaoPublica`, `visaoPrivada`, `tabuleiro`, `VisaoPreparacao`).
- Decisão: A-008 fechada como D-021 a partir da escolha do usuário: projeções
  em `aplicacao.projecao`, fachadas antigas preservadas; escopo restrito a
  visão pública/privada e snapshot de preparação/tabuleiro (JSONs de entidades
  ficam fora). Para evitar dependência reversa, o domínio exporá SPI
  `dominio.projecao.ProjetorVisoes` + `Projecoes` (ServiceLoader) implementado
  por `aplicacao.projecao.ProjetorVisoesAplicacao`, e pontes de leitura
  `AcessoVisao` em `Partida`/`Preparacao`/`Tabuleiro` (padrão `AcessoEfeitos`).
- Riscos: ordem de chaves/`equals` de `ObjetoJson`; validação do documento em
  `VisaoJogador`; `sincronizarAndamentoComPreparacao` mutante sob lock;
  `FronteiraDominioTest`/`PreparacaoTest`/`TabuleiroTest` como caracterização;
  resolução do ServiceLoader em todos os módulos.
- Comandos/testes e resultado: nenhum (inventário somente-leitura).
- Próximo passo: Fase 11.2 — Projeção pública (`ProjecaoVisaoPublica`/
  `ProjecaoTabuleiro` + SPI + ponte de leitura).

### [2026-12-26] Fase 11.2a — Infraestrutura de projeções + snapshot público do tabuleiro

- Objetivo: criar a infraestrutura de projeções na aplicação
  (`aplicacao.projecao`) com SPI no domínio e migrar o snapshot público do
  tabuleiro, mantendo `Tabuleiro.visaoPublicaJson()` como fachada compatível.
- Alterações (arquivos): criados `dominio/projecao/ProjetorVisoes.java`,
  `dominio/projecao/Projecoes.java`,
  `aplicacao/projecao/ProjetorVisoesAplicacao.java`,
  `aplicacao/projecao/ProjecaoTabuleiro.java`,
  `META-INF/services/com.dsg.nexusmod.mermar.dominio.projecao.ProjetorVisoes` e
  `aplicacao/projecao/ProjecaoTabuleiroTest.java`; alterado
  `dominio/Tabuleiro.java` (fachada delegando, `AcessoVisao` somente-leitura,
  remoção dos helpers exclusivos e visibilidade pública de `MercadorTrilha`).
- Decisões: SPI descoberto com `ServiceLoader.load(ProjetorVisoes.class,
  ProjetorVisoes.class.getClassLoader())` e cache estático; `AcessoVisao`
  somente leitura (cópias/consultas); `mercadoriaDaDemanda` exposta pela ponte
  por ser consulta de catálogo do domínio; nenhum contrato JSON, ordem de
  chaves ou regra de ocultação alterado.
- Comandos/testes e resultado: foco core 19 testes verdes; `mvn -B -pl
  mermar-core test` 652 verdes; `mvn -B -pl plugin-mermar -am test` reator
  SUCCESS (core 652, rede 55, plugin 390); `git diff --check` OK.
- Pendências/riscos: nenhum bloqueio; `ProjetorVisoes` e `AcessoVisao` serão
  ampliados nas subtarefas seguintes; arquivo de serviço precisa continuar
  empacotado em todos os módulos consumidores.
- Próximo passo: Fase 11.2b — migrar visão pública de `Partida`
  (`visaoPublicaPara` e helpers públicos) para `aplicacao.projecao`.

### [2026-12-26] Fase 11.2b — Visão pública de `Partida`

- Objetivo: migrar `Partida.visaoPublicaPara` e os helpers exclusivos da visão
  pública para `aplicacao.projecao`, ampliando o SPI/pontes somente-leitura e
  mantendo a fachada compatível.
- Alterações (arquivos): criados
  `aplicacao/projecao/ProjecaoVisaoPublica.java`,
  `aplicacao/projecao/ProjecaoCombatePublico.java` e
  `aplicacao/projecao/ProjecaoVisaoPublicaTest.java`; alterados
  `dominio/projecao/ProjetorVisoes.java`,
  `aplicacao/projecao/ProjetorVisoesAplicacao.java` e `dominio/Partida.java`
  (fachada `visaoPublicaPara`, `AcessoVisao` somente-leitura, remoção dos
  helpers migrados: combate público, NPCs, guerras, testes de perícia,
  posições, missões, rumores visíveis, especialistas públicos, registros de
  glória, navios/capitães públicos e seleção de evento).
- Decisões: `AcessoVisao` expõe cópias/visões imutáveis e consultas; regras de
  domínio permanecem no domínio e são consultadas pela ponte (`combateNaval`,
  `emCombate`, `fasePublica`, dano/tripulação/canhões/liderança/local
  destruído, zona, `npcPorId` etc.); `ProjecaoCombatePublico` é package-private
  para não inflar o SPI; helpers compartilhados (`eventosJsonArray`,
  `ataqueMercanteJson`, `cartaCargaAtaqueJson`, `especialistasParaJson`,
  `montarRecursos`) permanecem no domínio até a 11.3.
- Comandos/testes e resultado: focos core 47/49 verdes; `mvn -B -pl mermar-core
  test` 654 verdes; `mvn -B -pl plugin-mermar -am test` reator SUCCESS (core
  654, plugin 390); `git diff --check` OK; validação independente do
  orquestrador repetiu o core (654/0/0).
- Pendências/riscos: nenhum bloqueio; `ProjetorVisoes` e `AcessoVisao` seguem
  ampliáveis para a 11.3; sem alteração de contrato JSON/mensagens/testes.
- Próximo passo: Fase 11.3a — visão privada e visão autorizada de jogador em
  `aplicacao.projecao` (incluindo helpers compartilhados).

### [2026-12-26] Fase 11.3a — Visão privada e visão autorizada de jogador

- Objetivo: migrar `Partida.visaoPrivadaPara`, `Partida.visaoPara` e helpers
  de montagem/serialização para `aplicacao.projecao`, ampliando SPI e ponte
  somente-leitura e mantendo fachadas compatíveis.
- Alterações (arquivos): criados `aplicacao/projecao/ProjecaoVisaoPrivada.java`,
  `ProjecaoVisaoJogador.java`, `ProjecaoVisoesComuns.java`,
  `ProjecaoAtaqueMercante.java` e `ProjecaoVisaoPrivadaTest.java`; alterados
  `dominio/projecao/ProjetorVisoes.java` (métodos `visaoPrivada` e
  `visaoJogador`), `aplicacao/projecao/ProjetorVisoesAplicacao.java`,
  `aplicacao/projecao/ProjecaoVisaoPublica.java` (helpers compartilhados) e
  `dominio/Partida.java` (fachadas, `AcessoVisao` ampliada e remoção dos
  helpers migrados).
- Decisões: `visaoPara` sincroniza uma vez na fachada (segunda chamada anterior
  idempotente), preservando a ordem pública → privada → preparação;
  `ofertaJson` permanece no domínio por ser usado também em respostas de
  comandos e é consultado pela ponte; detalhes privados de missão continuam na
  estratégia do domínio via consulta; clêmencia/pontuação permanecem regras do
  domínio consultadas pela ponte; helpers compartilhados centralizados em
  `ProjecaoVisoesComuns`/`ProjecaoAtaqueMercante`.
- Comandos/testes e resultado: foco core 52/52 verde; `ProjecaoVisaoPrivadaTest`
  2/2 verde; `mvn -B -pl mermar-core test` 656 verdes/0 falhas; `mvn -B -pl
  plugin-mermar -am test` reator SUCCESS (plugin 390); `git diff --check` OK;
  validação independente do orquestrador repetiu o core (656/0/0).
- Pendências/riscos: nenhum bloqueio; snapshot de preparação/draft fica para
  11.3b.
- Próximo passo: Fase 11.3b — visão/snapshot de preparação (`Preparacao.visaoPara`,
  `visaoPublicaJson`, `visaoPrivadaJson`, `decisaoPendenteJson` e listas de
  draft/sucessão) em `aplicacao.projecao`.

### [2026-12-26] Fase 11.3b — Visão/snapshot de preparação

- Objetivo: migrar a montagem da visão/snapshot de preparação de `Preparacao`
  para `aplicacao.projecao`, ampliando o SPI e mantendo fachadas compatíveis.
- Alterações (arquivos): criados
  `aplicacao/projecao/ProjecaoVisaoPreparacao.java` e
  `aplicacao/projecao/ProjecaoVisaoPreparacaoTest.java`; alterados
  `dominio/projecao/ProjetorVisoes.java` (métodos `visaoPreparacao`,
  `decisaoPendentePreparacao`, `maoDraft`, `reservaDraft`, `loteCapitaes`,
  `capitaesDisponiveisSucessao`), `aplicacao/projecao/ProjetorVisoesAplicacao.java`
  e `dominio/Preparacao.java` (fachadas `synchronized` mantendo
  `validarJogador`, `acessoVisao()`/`AcessoVisao` somente-leitura e remoção dos
  helpers migrados).
- Decisões: `AcessoVisao` expõe cópias/visões imutáveis e delega consultas de
  domínio (`zonaDoPorto`, `fichasRestantes`, `cartasRestantes`,
  `jogadoresAguardando`, `capitaesRestantesNoLote`, `aguardandoEscolha`,
  `catalogo`/mapa); `ProjecaoVisaoPreparacao` reutiliza
  `PosicaoInicial.paraJson`, `Sorteio.paraJson`, `Carta.detalhes().paraJson()`,
  `Partida.efeitoGloriaImplementado`, `NaviosIniciais` e `Missao`;
  JSON/ordem/validações preservados sem alterar testes existentes.
- Comandos/testes e resultado: foco core 31/31 verde; `mvn -B -pl mermar-core
  test` 660 verdes/0 falhas; `mvn -B -pl plugin-mermar -am test` reator
  SUCCESS (core 660, plugin 390); `git diff --check` OK.
- Pendências/riscos: nenhum bloqueio; `Preparacao` mantém apenas fachadas e
  JSONs de entidades/records (`PosicaoInicial`, `Sorteio`).
- Próximo passo: Fase 11.4 — validação final, limpeza e fechamento da Fase 11.

### [2026-12-26] Fase 11.4 — Validação, limpeza e fechamento da Fase 11

- Objetivo: validar o aceite da Fase 11, conferir fronteira/duplicações,
  atualizar documentação/memória e preparar o commit local.
- Alterações (arquivos): `README.md` (seção de projeções em
  `aplicacao.projecao`), `docs/plano/efeitos/11-fase-11-projecoes-de-visao-e-snapshot.md`
  (decisões de execução D-021) e `memoria.md`; nenhum código alterado nesta
  subtarefa.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` — 660 testes,
  0 falhas; `mvn -B test` raiz — falhou somente em
  `MenuAcoesFlutuanteTest.rotaEmRedeParaNaZonaDeInterrupcaoSemConsumirTrechosRestantes`
  (flaky já conhecido); repetição `mvn -B -pl plugin-mermar -am test` —
  SUCCESS (core 660, rede 55, plugin 390); `git diff --check` OK; varredura
  confirmou ausência de helpers de visão remanescentes em
  `Partida`/`Preparacao`/`Tabuleiro` e ausência de imports de
  `aplicacao.*`/`apresentacao.*` no domínio.
- Decisões: nenhum contrato JSON, mensagem, ordem de validação, assinatura
  pública ou expectativa de teste existente foi alterado; D-021 aplicada.
- Pendências/riscos: A-009 permanece aberta para a Fase 12; JSONs de entidades
  continuam no domínio por decisão de escopo do usuário; SPI depende de
  `META-INF/services` empacotado (já validado em core/plugin/rede).
- Próximo passo: commit local da Fase 11 (D-013); depois aguardar decisão
  A-009 antes da Fase 12.

### [2026-12-26] Fase 12.0 — Decisão A-009 (escopo de Value Objects/IDs)

- Objetivo: fechar A-009 antes de iniciar código da Fase 12.
- Alterações (arquivos): somente `memoria.md` (D-022, status, handoff).
- Decisão: D-022 — escopo inicial incremental: criar VOs de IDs/valores
  (`JogadorId`, `CartaId`, `PortoId`, `ZonaId`, `DecisaoId` e correlatos) e
  aplicá-los nas APIs novas (efeito/contexto, comando, projeção, aplicação),
  com `value()`/`de(String)` e adaptadores String nas bordas; não migrar
  assinaturas públicas antigas nem mapas internos de `Partida`; JSON público
  inalterado.
- Comandos/testes e resultado: nenhum (decisão de escopo).
- Próximo passo: Fase 12.1 — inventário e escopo inicial (somente leitura).

### [2026-12-26] Fase 12.1 — Inventário de Value Objects e IDs tipados

- Objetivo: mapear ids/valores escalares e pontos de troca acidental para
  definir VOs e alvos da Fase 12 (somente leitura).
- Alterações (arquivos): somente `memoria.md` (consolidação do inventário).
- Inventário (resumo): APIs novas com IDs em `String` e valores em `int`:
  `dominio.efeito.rumor.EfeitoRumor` (`jogadorId`),
  `dominio.efeito.contexto.ContextoEfeitoEvento`/`ContextoEfeitoPartida`
  (jogador, decisão, porto, zona, recompensa, ouro, dano, ações),
  `dominio.decisao.ContinuacaoDecisao`, `dominio.combate.ParticipantesCombate`,
  `dominio.comando.ComandoJogo`/`aplicacao.CodecComandoJogo`,
  `aplicacao.IntencaoJogo`/`ServicoPartida` e `aplicacao.projecao.*`
  (`ProjecaoVisaoPublica`, `ProjecaoVisaoPrivada`, `ProjecaoVisaoJogador`,
  `ProjecaoVisaoPreparacao`, `ProjecaoCombatePublico`). Entidades pequenas:
  `Carta`/`Navio` já validam id; `DetalhesCarta` fora de prioridade.
- VOs candidatos (pacote `dominio.valor`): `JogadorId`, `PartidaId`,
  `CartaId`, `PortoId`, `ZonaId`, `CapitaoId`, `NpcId`, `DecisaoId`,
  `EventoId`; valores `Ouro` e `PontosRecompensa` (avaliar
  `QuantidadeTripulacao`). IDs rejeitam nulo/vazio sem normalizar espaços;
  valores refletem as regras atuais do domínio (sem endurecer além do
  existente).
- Fora de escopo (D-022): mapas internos de `Partida`, assinaturas públicas
  antigas, migração em massa de `Preparacao`/entidades e qualquer mudança de
  JSON/snapshot/rede.
- Riscos: igualdade/hashCode por valor; round-trip do codec; validação nova
  não pode alterar aceitação de entradas atuais; SPI de projeções e
  `FronteiraEfeitoTest`/`FronteiraDominioTest` como caracterização.
- Comandos/testes e resultado: nenhum (inventário somente-leitura).
- Próximo passo: Fase 12.2 — criar os VOs em `dominio.valor` com invariantes e
  testes de unidade.

### [2026-12-26] Fase 12.2 — Criar Value Objects

- Objetivo: criar VOs de IDs e valores em `dominio.valor` com invariantes,
  fábricas `de(...)`, `value()`/`toString()` e testes de unidade.
- Alterações (arquivos): criados 11 VOs em
  `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/valor/`
  (`JogadorId`, `PartidaId`, `CartaId`, `PortoId`, `ZonaId`, `CapitaoId`,
  `NpcId`, `DecisaoId`, `EventoId`, `Ouro`, `PontosRecompensa`) e 3 testes em
  `mermar-core/src/test/java/com/dsg/nexusmod/mermar/dominio/valor/`
  (`IdentificadoresTest`, `OuroTest`, `PontosRecompensaTest`); nenhum arquivo
  existente alterado.
- Invariantes: IDs rejeitam nulo/branco (`IllegalArgumentException`) e
  preservam o texto sem trim; `Ouro`/`PontosRecompensa` são `int` não negativos
  (sem teto artificial; `somar` com `Math.addExact`, `subtrair` rejeita
  negativo); `toString()` devolve o valor; igualdade/hashCode por record.
  `QuantidadeTripulacao` não foi criado por uso heterogêneo nas APIs novas.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → BUILD SUCCESS,
  676 testes, 0 falhas; `git diff --check` OK.
- Pendências/riscos: `Ouro` não aceita negativo — confirmar na 12.3 se algum
  fluxo de API nova pode receber valor negativo antes de converter; caso sim,
  manter String/adaptador ou ajustar invariante.
- Próximo passo: Fase 12.3 — aplicar os VOs nas bordas/APIs novas mantendo
  adaptadores String e JSON inalterado.

### [2026-12-26] Fase 13.1 — Mapa de estado por subdomínio

- Objetivo: inventariar o estado de `Partida` e propor grupos/ordem de
  extração para 13.2/13.3 (somente leitura).
- Alterações (arquivos): somente `memoria.md`.
- Inventário (resumo): campos de estado concentram-se em `Partida.java:575–668`
  (~60 campos/mapas): identidade/jogadores/preparação/diário; eventos e
  mensagens privadas; ouro/glória/pontuação (ouro enterrado/cavernas,
  declarações, compras, registros, perdões, porto do ouro); rumores e efeitos
  persistentes (secretos/visíveis, efeitos de turno, resoluções, usos,
  proteções/bônus, especialistas); missões (lista + contadores/prazos/portos/
  origem/benefícios); eventos/NPCs (listas de rodada/ativos/resoluções,
  agendamentos, encontros, controles, demandas, nações, guerras); tabuleiro/
  frota (`posicoesNavios`, `Tabuleiro`); combate já encapsulado
  (`EstadoCombateNaval`/`MaquinaCombateNaval`/`EstadoCombateTripulacao`/
  `MaquinaCombateTripulacao`/`ataqueMercante`); decisões/ações pendentes
  (`SolicitacaoDecisao`, `AcaoPorto`, `RecrutamentoPendente`, saques/sucessões);
  turno/configuração (`Rodada`, `Turno`, seleção de evento, política, meta,
  `modoTeste`, aleatoriedade, dado, ganchos); testes/sequenciamento.
- Proposta de extração: começar por `EstadoGuerras`, depois `EstadoRumores`
  (rumores/efeitos persistentes), `MissoesAtivas`, `EstadoEventos`/NPCs;
  `Frota`/transições de navio-tripulação-carga na 13.3; manter fora
  `modoTeste`, preparação, combate já encapsulado, decisões com contratos
  existentes e campos de turno/sequenciamento.
- Riscos: snapshot/visões idênticos (D-021), atomicidade `synchronized`,
  não expor coleções mutáveis, ordem de validação/mensagens, transições
  compostas (saque, dano/reparo, captura, troca de navio, sucessão),
  `FronteiraDominioTest`.
- Testes de referência: `PartidaTest`, `PartidaVisaoTest`, `TabuleiroTest`,
  `MovimentoTest`, `SaqueSucessaoTest`, `SucessaoLoteTest`, `Combate*Test`,
  `ComercioPortoTest`, `FronteiraDominioTest`.
- Comandos/testes e resultado: nenhum (inventário somente-leitura).
- Próximo passo: Fase 13.2a — extrair `EstadoGuerras` e `EstadoRumores`
  (`dominio.estado`), com `Partida` delegando leitura/escrita.

### [2026-12-26] Fase 14.1 — Inventário de responsabilidades de `Preparacao`

- Objetivo: mapear responsabilidades/métodos de `Preparacao` e consumidores
  para decompor na Fase 14 (somente leitura).
- Alterações (arquivos): somente `memoria.md`.
- Inventário (resumo): `Preparacao` (~1.574 linhas) reúne validação/configuração
  (130–244), baralhos/descartes/embaralhamento (246–284, 854–1074),
  mesa inicial (259–284, 816–843, 1091–1119), draft/sucessão (286–639),
  escolha de capitão/navio/posições (607–753, 1249–1252), revelação/
  navios/ouro/glória/sorteios (734–753, 1124–1265), `synchronized`,
  `Fase`/`validarJogador` (809–814) e `AcessoVisao` (1272–1450) usado por
  `ProjecaoVisaoPreparacao` (D-021).
- Consumidores: `Partida` (baralhos, mesa, navios, capitães, glória,
  sucessão), `Tabuleiro` (`aleatoriedade`/mesa), `PoliticaJogadorAutomatico`
  (draft/lote), `ServicoPartida` (visão); rede/plugin usam visões/snapshots,
  sem chamadas diretas à API de domínio de `Preparacao` localizadas.
- Componentes propostos (`dominio.preparacao`): `Baralhos`, `MesaInicial`,
  `DraftCapitaes`, `SelecaoNavios`/`PosicoesIniciais`; `Preparacao` permanece
  raiz/fachada compatível (construtores, assinaturas públicas, `Fase`,
  validações de fronteira, coordenação atômica, `AcessoVisao`/JSON).
- Riscos: API pública e JSON/sigilo; ordem de consumo de `Aleatoriedade` e
  sorteios registrados; `synchronized` composto; `aleatoriedade()` e
  `catalogo()` usados no pacote; caracterização por `PreparacaoTest`,
  `PreparacaoDraftTest`, `NaviosIniciaisTest`, `Catalogo*Test`, `PartidaTest`,
  `ProjecaoVisaoPreparacaoTest`.
- Comandos/testes e resultado: nenhum (inventário somente-leitura).
- Próximo passo: Fase 14.2 — extrair `Baralhos`/descarte.

### [2026-12-26] Fase 15.1 — Porta e adapter do catálogo

- Objetivo: definir porta/fronteira do catálogo no domínio e adapter de
  infraestrutura, mantendo `CatalogoXml.carregar*` como fachada compatível.
- Alterações (arquivos): criados `dominio/catalogo/FonteCatalogo.java` e
  `recursos/FonteCatalogoXml.java`; `recursos/CatalogoXml.java` convertido em
  fachada; criados `FonteCatalogoTest` e `FonteCatalogoXmlTest`; `Catalogo` e
  consumidores internos sem alteração.
- Inventário (resumo): `CatalogoXml` expunha `carregar()`/
  `carregar(ClassLoader)`/`carregar(ClassLoader, Consumer<String>)` e
  `carregarProvisorio(...)`; carregadores privados de mapa/capitães/navios/
  cartas/fichas; domínio consome `Catalogo` via `Preparacao`/`Baralhos`,
  `Partida`, `Tabuleiro`, `NaviosIniciais`, `ServicoPartida`, projeções; plugin/
  rede usam a fachada estática.
- Decisões: `FonteCatalogo` expõe apenas `Catalogo` e `Consumer<String>` (sem
  `Catalogo.Dados`, XML ou `ClassLoader`), com `carregar(Consumer<String>)`
  abstrato e defaults `carregar()`/`carregarProvisorio*`; `FonteCatalogoXml`
  encapsula ClassLoader/XML.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 705 testes
  (699 + 6 novos), 0 falhas; `git diff --check` OK; `mvn -B -pl plugin-mermar
  -am test` compilou e passou exceto flaky conhecido `MenuAcoesFlutuanteTest`
  (verde isolado).
- Próximo passo: Fase 15.2 — separar carregadores por arquivo/agregado.

### [2026-12-26] Fase 16.0 — Inventário dos conceitos e dispatch inline

- Objetivo: inventariar por conceito os códigos/valores, dados de catálogo e
  pontos de decisão inline em `Partida` para as subtarefas 16.1–16.5 (somente
  leitura).
- Alterações (arquivos): somente `memoria.md`.
- Inventário (resumo):
  - `HabilidadeCapitao`: 16 códigos provisórios com parâmetros obrigatórios;
    consultas em `Partida` (1483–1564, 1619–1686, 1861–1932, 3938–4073,
    4589–4630, 8113–8319, 8348, 11578–11600, 12106); placeholders/confirmação
    pendente e mensagens a preservar.
  - `TipoEspecialista`/`Especialista`: 8 tipos de recrutamento de GLÓRIA;
    consultas em `Partida` 6538, 8348, 10251, 10373, 11891.
  - `ZonaMapa`: registro de dados com `efeitoLocal`/`efeitoConfirmado`;
    nenhum dispatch explícito confirmado em `Partida` (6209); adiar estratégia
    por zona sem comportamento concreto.
  - `CategoriaNpc`/`Npc`/encontros: categorias NAVAL/PIRATA e decisões em
    `Partida` 1604, 8427, 8552–8725, 9541–9573, 9784, 11352.
  - `TipoModificacao`: 8 tipos; `aplicar` no enum (53–69) e CASCO/PUAS em
    `Partida` (4146–4172, 4843–4892, 7792–7797, 9133, 11533).
- Proposta: extrair estratégia/capacidade/registro por conceito (pacotes
  `dominio.efeito.capitao`, `.especialista`, `.zona`, `.npc`, `.modificacao`)
  sem "gerenciador único", sem estratégia para dado sem comportamento e sem
  alterar regras/mensagens/JSON; estado permanece em `Partida` (D-008);
  avaliar conceito a conceito e registrar o que ficar adiado.
- A-010 (recomendação do inventário): não introduzir eventos internos de
  domínio na Fase 16; reavaliar na Fase 17 apenas com necessidade concreta.
- Comandos/testes e resultado: nenhum (inventário somente-leitura).
- Próximo passo: Fase 16.1 — habilidades de capitão.

### [2026-12-26] Fase 16.1 — Habilidades de capitão

- Objetivo: extrair o comportamento dos 16 códigos de `HabilidadeCapitao`
  para estratégias/capacidades registradas em `dominio.efeito.capitao`, sem
  mudar comportamento observável.
- Alterações (arquivos): criados `dominio/efeito/capitao/**`
  (`RegistroHabilidadesCapitao`, `ContextoHabilidadeCapitao`,
  `ParametrosHabilidadeCapitao`, 20 interfaces de capacidade e 16 estratégias
  por código) e `RegistroHabilidadesCapitaoTest`; alterado `dominio/Partida.java`
  (remoção do dispatch/parse por código e delegação via registro/contexto),
  `dominio/Preparacao.java` (`quantidadeCartasGloriaIniciais`) e portas de
  combate (`AcoesCombateGlobal`/`MaquinaCombateNaval`) para consumo semântico
  das capacidades.
- Pontos migrados: todos os 16 códigos de `EfeitoProvisorio`; em `Partida`
  restam apenas ocorrências em mensagens/JSON; fachadas públicas
  (`AcessoEfeitos.habilidadeProvisoria`, `AcoesCombateGlobal`) preservadas.
- Decisões: D-007/D-008/D-010/D-012 aplicadas; registro específico sem acoplar
  `RegistroEfeitos`; `EfeitoProvisorio` mantido como validação de dados com
  teste de paridade; combate via portas semânticas.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 712 testes
  (710 + 2 novos), 0 falhas; `git diff --check` OK; `FronteiraEfeitoTest` e
  focos (`HabilidadeCapitaoTest`, `EfeitosHabilidadesCapitaesTest`,
  `PrevisoesTest`, `PartidaTest`) verdes.
- Pendências/riscos: nenhum bloqueio; `HabilidadeCapitao`/`Capitao` sem
  alteração.
- Próximo passo: Fase 16.2 — Especialistas.

### [2026-12-27] Fase 16.2 — Especialistas

- Objetivo: migrar regras dos 8 tipos de `TipoEspecialista`/`Especialista` para
  estratégias/capacidades registradas em `dominio.efeito.especialista`, sem
  tratar cartas de recrutamento como efeito comum de GLÓRIA.
- Alterações (arquivos): criados `dominio/efeito/especialista/**`
  (`EstrategiaEspecialista`, `ContextoEspecialista`,
  `ReparoFimDeTurnoEspecialista`, `ImunidadeMalandragemEspecialista`,
  `MestreCarpinteiro`, `ComissarioDeBordo`, `RegistroEspecialistas`) e
  `RegistroEspecialistasTest`; alterados `dominio/Partida.java` (fim de turno
  via registro/contexto, adapter `ContextoEspecialistaPartida`) e
  `dominio/efeito/gloria/Malandragem.java` (imunidade via capacidade).
- Pontos migrados: passivo de `MESTRE_CARPINTEIRO` (reparo de 1 impacto,
  ordem CASCO→CARGA→MASTROS, mensagens e `versao` idênticos) e imunidade de
  `COMISSARIO_DE_BORDO` contra Malandragem; nenhum literal
  `TipoEspecialista.*`/dispatch por tipo restante em `Partida`.
- Fora do registro (evidência): `MEDICO_DO_NAVIO`, `MESTRE_EM_VELEJAR`,
  `MESTRE_DAS_ARMAS`, `MESTRE_ATIRADOR`, `OBSERVADOR` e `CAPITAO_ATIRADOR` não
  têm regra própria no código (só dados de catálogo); recrutamento/pagamento/
  saque são fluxos comuns data-driven em `Partida`/`EstadoRumores`.
- Decisões: D-007/D-008/D-010/D-012; registro específico por
  `TipoEspecialista`; `ImunidadeMalandragemEspecialista` como capacidade-marca.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 716 testes
  (712 + 4 novos), 0 falhas; `git diff --check` OK; focos verdes
  (`GloriaEspecialistaTest`, `RecrutamentoTest`, `ComercioPortoTest`,
  `PartidaTest`, `FronteiraEfeitoTest`).
- Próximo passo: Fase 16.3 — Zonas do mapa.

### [2026-12-27] Fase 16.3 — Zonas do mapa (avaliação: sem dispatch)

- Objetivo: verificar necessidade de estratégia/registro para `ZonaMapa`.
- Alterações (arquivos): somente `memoria.md`; nenhum código alterado.
- Constatação: `ZonaMapa` é registro de dados do mapa (`efeitoLocal`,
  `efeitoConfirmado`, adjacências/layout); usos em `Partida`/`Tabuleiro`/
  `Preparacao`/projeções (`ProjecaoTabuleiro`) são consulta de dados/topologia,
  sem `switch` ou decisão por código de zona no agregado. Criar estratégia por
  zona seria abstração sem consumidor real (D-012).
- Decisão: não criar estratégias de zona nesta fase; comportamento local é
  data-driven (`efeitoLocal`/`efeitoConfirmado` expostos em tabela/projeção).
  `EfeitosZonasMapaTest`/`MovimentoTest`/`TabuleiroTest` seguem como
  caracterização.
- Comandos/testes e resultado: nenhum (avaliação somente leitura;
  `grep` de `ZonaMapa`/`efeitoConfirmado`/`efeitoLocal` em main).
- Próximo passo: Fase 16.4 — NPCs e encontros.

### [2026-12-27] Fase 16.4 — NPCs e encontros

- Objetivo: migrar comportamento por `CategoriaNpc`/tipo de NPC/encontro para
  estratégias/capacidades registradas em `dominio.efeito.npc`, sem mudar
  comportamento observável.
- Alterações (arquivos): criados `dominio/efeito/npc/**` (`EstrategiaNpc`,
  `RegistroNpcs`, `ContextoNpc`, `ComportamentoAlvoNpc`, `EncontroRastreioNpc`,
  `EmbarcacaoNpc`, `DerrotaNpc`, `PresencaNpc`, `RegrasNpc`, `NavalNpc`,
  `PirataNpc`) e `RegistroNpcsTest`; alterado `dominio/Partida.java` (adapter
  `ContextoNpcPartida`, delegação por registro e remoção dos dispatches).
- Pontos migrados: elegibilidade/invisibilidade/prioridade de alvo e rastreio;
  regras de rastreio/encontro (cores falsas, dois sucessos em Nassau,
  rerrolagem em Basse-Terre, nobres espanhóis, bloqueios pirata/naval/
  Man-o-War); embarcação na entrada e conversão por guerra (naval); derrota,
  saque e prêmio por embarcação; bloqueio de origem de capitão por pirata;
  guarda duplicada de navio espanhol removida.
- Fora (evidência): `alvoEhPirata` é consulta simples; validações/fábrica em
  `Npc`/`AtivacaoNpc`/`EntradaNpc` são dados/invariantes; `ControleNpc` sem
  categoria; filas/ativações/controles/encontros pendentes em `Partida`/
  `EstadoNpcs` (D-008); distinção jogador x NPC em combate é tipo de
  participante.
- Decisões: D-007/D-008/D-010/D-012/D-023; registro por `CategoriaNpc`;
  constantes de zonas/alerta/prêmio espelhadas com teste de paridade.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 719 testes
  (716 + 3 novos), 0 falhas; `git diff --check` OK; focos verdes
  (`EventoNpcTest`, `CatalogoSessao05Test`, `EfeitosZonasMapaTest`,
  `PartidaTest`, `FronteiraEfeitoTest`, `RegistroNpcsTest`).
- Próximo passo: Fase 16.5 — Modificações.

### [2026-12-27] Fase 17.1 — Segregar portas

- Objetivo: segregar `PortaPartida` por capacidade (ISP), mantendo
  `PortaPartida` compatível e sem mudança de comportamento.
- Alterações (arquivos): criados `aplicacao/porta/PortaComandosPartida`
  (`jogadorId`/`executar`), `PortaVisaoPartida` (`visao`), `PortaSalaPartida`
  (`sala`), `PortaObservacaoPartida` (`assinar`) e `PortaCicloVidaPartida`
  (`fechada`/`close`/`fechar`, estende `AutoCloseable`); alterado
  `aplicacao/porta/PortaPartida.java` para estender as cinco capacidades;
  criado `PortaPartidaSegregacaoTest` (4 testes). Nenhum adaptador/consumidor/
  protocolo/JSON alterado.
- Decisões: D-007/D-008 preservadas; adaptadores (`AdaptadorPartidaLocal`,
  `AdaptadorPartidaRemota`) compilam sem ajuste por herança; consumidores de
  capacidade única mantidos em `PortaPartida` (sem quebrar API pública);
  A-011 permanece aberta.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 727 testes
  (723 + 4 novos), 0 falhas; `mvn -B -pl mermar-rede-adapter test` → 55
  testes, 0 falhas; `git diff --check` OK.
- Próximo passo: Fase 17.2 — fachada e casos de uso.

### [2026-12-27] Fase 17.2 — Fachada e casos de uso

- Objetivo: reduzir `ServicoPartida` a fachada fina sobre casos de uso por
  área, reutilizando intenções tipadas/handlers da Fase 10 sem alterar API,
  JSON, validação, ordem, mensagens ou resultados.
- Alterações (arquivos): criados em `aplicacao/caso/`
  `CasoUsoComandosPartida`, `CasoUsoCriacaoPartida`, `CasoUsoEstadoPartida`,
  `CasoUsoPreparacaoPartida`, `CasoUsoDecisaoPartida`, `CasoUsoTurnoPartida`,
  `CasoUsoCartaPartida`, `CasoUsoPortoPartida`, `CasoUsoCombatePartida` e
  `CasoUsoVisaoPartida`; alterado `aplicacao/ServicoPartida.java` (fachada
  delega as 86 assinaturas públicas); criado `CasosDeUsoPartidaTest` (3 testes).
- Decisões: D-007/D-008/D-020 preservadas; `CasoUsoComandosPartida` concentra o
  caminho `IntencaoJogo`/`ComandoJogo` → `Partida.aplicarComandoTipado`
  (`HandlerComandos`); `declararCombate` delega a `CasoUsoDecisaoPartida`;
  overloads `String`/`JogadorId` mantidos como adaptadores D-022;
  `enterrarOuro` em `CasoUsoTurnoPartida` (agrupamento do Javadoc original).
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 730 testes
  (727 + 3 novos), 0 falhas; `mvn -B -pl mermar-rede-adapter -am -DskipTests
  test-compile` → BUILD SUCCESS; `git diff --check` OK.
- Pendências: A-010/A-011 abertas; 17.3/17.4/17.5 pendentes.
- Próximo passo: Fase 17.3 — erros tipados.

### [2026-12-27] Fase 17.3 — Erros tipados

- Objetivo: introduzir erro de domínio tipado (código + contexto) mapeado para
  `RegraJogoException`/JSON atual, preservando constantes, códigos, mensagens,
  ordem de validação e comportamento.
- Alterações (arquivos): criados `dominio/erro/CodigoErro.java` (13 códigos
  migrados reutilizando constantes de `RegraJogoException`),
  `dominio/erro/ErroDominio.java` (record código/mensagem/contexto imutável,
  `de`/`comContexto`/`contexto`/`paraRegraJogoException`) e `ErroDominioTest`
  (6 testes); alterados `dominio/RegraJogoException.java` (construtor
  `RegraJogoException(ErroDominio)` e acesso interno `contexto()`/`contexto(String)`;
  contrato público preservado), `dominio/Sala.java` (12 lançamentos) e
  `dominio/Partida.java` (30 lançamentos: validação base de comando/identidade/
  sequência, `CARTA_NAO_POSSIDA` 8, `OURO_INSUFICIENTE` 16; overload tipado de
  `registrarRejeicao` com JSON idêntico).
- Decisões: D-007/D-008; `ErroDominio` como record traduzido para
  `RegraJogoException` no lançamento; `CodigoErro` referencia constantes
  existentes; contexto apenas interno/testes; migração incremental.
- Comandos/testes e resultado: `mvn -B -pl mermar-core test` → 736 testes
  (730 + 6 novos), 0 falhas; `git diff --check` OK.
- Pendências: demais códigos/lançamentos para migração incremental futura;
  A-010/A-011 abertas; 17.4/17.5 pendentes.
- Próximo passo: Fase 17.4 — modo teste isolado.
