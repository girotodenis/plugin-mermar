# Orquestração da implementação — pendências de cartas

Este arquivo é o **orquestrador** dos planos em [`docs/plano/pedencias`](./README.md). Ele define a **melhor ordem de execução** das 72 cartas com lacuna do [relatório de cartas](../../relatorio-cartas-efeitos-nao-implementados.md), agrupando cópias do mesmo efeito numa única tarefa e explicitando dependências, portões de qualidade e protocolo de delegação.

- **Escopo:** 72 cartas (`24 N + 48 P`), 51 tarefas de implementação (`T01..T51`).
- **Regra de ouro:** primeiro criar a capacidade/gatilho compartilhado, depois as cartas que o usam, depois as que dependem deles (imunidades, exceções, missões).
- **Cópias:** quando uma tarefa cita duas ou três cartas (ex.: `CARTA-GLORIA-12` e `36`), implemente o efeito uma vez e valide as duas cartas juntas; cada carta mantém seu próprio arquivo para consulta.
- **Fonte de detalhe:** cada tarefa remete ao arquivo da carta, que contém texto, lacuna, solução, percepção do usuário, telas/menus, fases, testes e riscos.

## 1. Como a ordem foi definida

1. **Portão de catálogo:** decisões editoriais que mudam a regra (ex.: efeito de Andrew Cobb, teste das modificações) são resolvidas antes de codificar a carta.
2. **Fundação primeiro:** estado persistente, decisões tipadas (`ContinuacaoDecisao`), componentes de UI de decisão e capacidades-base de efeito são preparados uma vez para evitar retrabalho.
3. **Dependência antes de prioridade nominal:** uma carta P0 cuja regra depende de um hook criado por uma carta P1 é executada depois desse hook (ex.: `MESTRE_ATIRADOR` depois de `TIRO_FROUXO` e `RERROLAR_CANHAO`).
4. **Modificações primeiro:** `CANHOES_GIRATORIOS` e `ARMAS_DE_LONGO_ALCANCE` são exceções/regras usadas por cartas de combate e precisam existir antes delas.
5. **Hooks reutilizáveis primeiro:** a primeira carta de cada mecanismo cria o ponto de extensão; as seguintes reutilizam-no (ex.: `EXPLORACAO_HABIL` -> `GRANDE_ESCAPADA` -> `OBSERVADOR`; `CONTRABANDO` -> `COMISSARIO_DE_BORDO`/`MOTIM`/missões de venda).
6. **Reações antes de novos testes:** `ACABAR_COM_O_RUM` é implementado antes de novas cartas/missões que introduzem testes fora de combate.
7. **Missões por último:** as 17 cartas de MISSÃO reutilizam hooks de NPC, combate, porto, venda e carga já consolidados nas ondas anteriores; por isso ficam nas ondas 6 e 7, mesmo sendo P2 no relatório.

## 2. Portões e fundação (executar antes das tarefas de cartas)

### G0 — Decisões de catálogo

Resolver e registrar no arquivo da carta/catálogo **antes** de iniciar a tarefa correspondente. As demais pendências de catálogo podem ser fechadas dentro da própria subtarefa, desde que registradas no relatório de entrega.

| Decisão / pendência | Cartas afetadas | Bloqueia | Encaminhamento |
|---|---|---|---|
| `efeito-impresso-repeticao-navegacao` | `CARTA-GLORIA-63` | T04 | ✅ Resolvida pelo manual (§Especialistas: 8 tipos, dois de cada; 58/59 são os dois Mestres em velejar): Andrew Cobb é Carpinteiro — reparo de fim de turno desbloqueado e pendência removida do catálogo. |
| `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos` | `CARTA-MODIFICACAO-13..16` | T01, T02 | Definir teste/gatilho e restrições de Canhões giratórios e Armas de longo alcance. ✅ Canhões giratórios (manual): antes do Combate de Tripulação no mar, 2 dados, 1 impacto em TRIPULACAO independente dos sucessos e de quem iniciou a abordagem; sem ataque mercante. Armas de longo alcance: antes da 1ª rodada naval, 1 dado por Canhão, 1 impacto por sucesso; Tiro de Corrente e Tiros de Estilhaços banidos; sem ataque mercante. |
| `um-ou-todos-impactos-tripulacao` | `CARTA-GLORIA-17,18,21` | T12 | Definir se o cancelamento no mercante atinge um ou todos os impactos de tripulação. ✅ Resolvida em 2026-12-27 (usuário): cancela **1** impacto de tripulação por uso; catálogo/cartas 17, 18 e 21 atualizados. |
| `limites,encadeamento` | `CARTA-GLORIA-28,30` | T14 | Definir limite de novos impactos e se impactos gerados podem encadear. ✅ Resolvida em 2026-12-27 (usuário): 1 dado por impacto recém-causado (limite 5 dados); impactos gerados não encadeiam; Canhões giratórios também disparam a recarga. |
| `identidade-adrien-van-obdam` | `CARTA-GLORIA-56,57` | T16, T33 | "Adrien van Obdam" aparece no Comissário (G-56, P13) e no Médico (G-57, P12). ✅ Resolvida em 2026-12-27 (usuário): são **dois especialistas distintos** com o mesmo nome; ambas as cartas mantidas e `identidade-adrien-van-obdam` removida do `confirmacao-pendente` (virou `confirmacao-resolvida`) no catálogo. |
| `controle-naval,resultados,saque,significado-ocupado` | `CARTA-GLORIA-13,19` | T20 | Definir quem controla o navio naval, o que acontece com ele, o saque e o que é "ocupado". ✅ Resolvida em 2026-12-27 (usuário): o navio naval **substitui** o jogador no combate (combate resolvido com os valores do NPC; o jogador não sofre dano), basta estar **presente na mesma zona** (sem estado "ocupado") e o **jogador recebe o saque/prêmio normal** do derrotado; `confirmacao-pendente` virou `confirmacao-resolvida` nas cartas 13 e 19. |
| Regra da carta 39 (`alvo`, `nação`, `gatilho`) | `CARTA-GLORIA-39` | T21 | A carta §6 pedia esclarecer "navio naval" e a nação associada à embarcação derrotada. ✅ Resolvida em 2026-12-27 (usuário): "navio naval" = navio naval **NPC**; a recompensa vai para o **jogador vencedor** e a **nação** é a da **embarcação derrotada**; gatilho = derrota de navio naval NPC ou ataque mercante concluído (catálogo/carta com `confirmacao-resolvida`). |
| `recompensa,efeitos-ja-disparados` | `CARTA-GLORIA-43` | T23 | Confirmar se a fuga gera recompensa e o que acontece com efeitos já disparados. ✅ Resolvida em 2026-12-27 (usuário): a fuga **não gera recompensa**; os **efeitos já disparados são mantidos** (descarta as cartas compradas e encerra o ataque mercante); o **rastreador perde o encontro** e o jogador permanece na zona; `confirmacao-pendente` virou `confirmacao-resolvida` na carta 43. |
| `participante-pagador,consequencias` | `CARTA-GLORIA-42` | T24 | Definir quem paga o suborno e as consequências de evitar a batalha. ✅ Resolvida em 2026-12-27 (usuário): **o dono da carta** paga os 5 ouros; a batalha é **cancelada sem recompensa/glória extra** (o NPC permanece na zona e a carta é descartada); o gatilho é **qualquer NPC hostil** que iniciaria combate; `confirmacao-pendente` virou `confirmacao-resolvida` na carta 42. |
| `bens-navio-perdido` | `CARTA-GLORIA-02` | T28 | Confirmar o tratamento dos bens e do navio perdido. ✅ Resolvida em 2026-12-27 (usuário): perde **ouro, cargas, modificações/armas especiais e especialistas** do navio perdido (mantém cartas de glória, rumores, missão e recompensas); o jogador **escolhe escuna ou caravela** em decisão no início do próximo turno; `confirmacao-pendente` virou `confirmacao-resolvida` na carta 02. |
| `momento-uso,porto-inicial,descarte-carta` | `CARTA-GLORIA-37,40` | T29 | Definir quando a carta é usada, onde o novo capitão começa e se a carta é descartada. ✅ Resolvida em 2026-12-27 (usuário): **decisão logo após a derrota** em combate de tripulação sem reivindicação do navio; o novo capitão começa **na mesma zona do combate**; a carta é **descartada** ao usar; `confirmacao-pendente` virou `confirmacao-resolvida` nas cartas 37 e 40. |
| `sem-ouro,atividades-pendentes` | `CARTA-GLORIA-11` | T30 | Definir o efeito sem ouro e o tratamento das atividades pendentes. ✅ Resolvida em 2026-12-27 (usuário): sem 5 ouros o pirata **é obrigado a escapar**; escapar pelo restante do turno **encerra o turno** do pirata (consome as ações restantes); `confirmacao-pendente` virou `confirmacao-resolvida` na carta 11. |
| `momento-perda,venda-na-falha` | `CARTA-GLORIA-04` | T32 | Definir o instante da perda e se a venda prossegue na falha. ✅ Resolvida em 2026-12-27 (usuário): na falha a **venda prossegue** (sem o bônus de +2 por sucesso) e, **depois de concluir a venda**, o jogador **perde o ouro ganho na venda de uma das cartas vendidas** (redação do usuário); `confirmacao-pendente` virou `confirmacao-resolvida` na carta 04. |
| `bonus-por-venda-ou-carga` (e `negacao-duvidosa`, `imunidade-malandragem`) | `CARTA-GLORIA-55,56` | T33 | Definir se o bônus de +2 ouros do Comissário é por venda ou por carga. ✅ Resolvida em 2026-12-27 (usuário): os **+2 ouros são por venda** e o Comissário é **imune a todas as cartas de glória que afetam negativamente carga ou ouro** (não apenas Malandragem); `confirmacao-pendente` virou `confirmacao-resolvida` nas cartas 55 e 56. |
| `frequencia-repeticao,alcance-imunidade` | `CARTA-GLORIA-67,68` | T26 | Definir frequência do dado repetido em Rastrear e alcance da imunidade a Neblina/Escolta. ✅ Resolvida em 2026-12-27 (usuário): **1 dado por teste de Rastrear**; imunidade **de qualquer origem** (cartas de glória, eventos/NPC e modificações), bloqueando o **efeito por inteiro** de Neblina e Escolta; `confirmacao-pendente` virou `confirmacao-resolvida` nas cartas 67 e 68. |
| `cada-vez-multiplos-impactos` | `CARTA-GLORIA-69,70` | T15 | Definir se a repetição de localização é por acerto, por impacto ou por batalha e se inclui Puas. ✅ Resolvida em 2026-12-27 (usuário): por acerto (1 dado por disparo que causa impacto); escopo canhões + Puas. |
| `limiar,impossibilidade-pagamento` | `CARTA-GLORIA-05,09` | T34 | Confirmar limiar de 12 ouros e consequência de não conseguir pagar 5. ✅ Resolvida em 2026-12-27 (usuário): o limiar conta **somente o ouro base** da venda/do saque do ataque mercante; **sem ouro para pagar, o capitão morre**; `confirmacao-pendente` virou `confirmacao-resolvida` nas cartas 05 e 09. |
| `pagamento-12-ouros,empate-sem-vencedor` | `CARTA-MISSAO-17` | T43 | Confirmar se os 12 ouros são exibidos ou debitados e o que ocorre no empate. |
| `npc-criado,se-ja-em-jogo,momento-colocacao` | `CARTA-MISSAO-01` | T35 | Confirmar qual NPC pirata a missão cria, o que fazer se já houver um na zona e o momento da colocação. ✅ Resolvida em 2026-12-27 (usuário): NPC pirata **dedicado da missão** (`CACADO-PIRATA`, escuna, perícias 2/2/2/2); **não cria** outro se já houver pirata na zona do jogador; colocado no **início do próximo turno** do jogador; a prioridade de caça vale para **qualquer NPC pirata** enquanto a missão estiver ativa; `confirmacao-pendente` virou `confirmacao-resolvida` na carta 01 (D-50). |
| Demais `confirmacao-pendente` de MISSÃO | cartas 03..25 | T36–T51 | Fechar a pendência da carta dentro da própria subtarefa (ou registrar bloqueio, se indispensável). |

### F0 — Fundação transversal (sem cartas isoladas)

| Passo | Entrega | Onde | Critério de pronto | Status |
|---|---|---|---|---|
| **F0.1 — Linha de base** | Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`; registrar falhas pré-existentes. | `mermar-core`, `plugin-mermar` | Suíte atual verde (ou falhas pré-existentes registradas). | ✅ 2026-12-27: suítes verdes, sem falhas pré-existentes. |
| **F0.2 — Estado persistente** | Limpar/converter flags mortas (`exploracaoHabilAtiva`, `neblinaCombateAtiva`, `navioComHistoriaAtivo`) e padronizar estado por combate/batalha/ataque/missão. | `dominio/estado/EfeitosPersistentes.java`, `dominio/combate/*`, `dominio/Partida.java` | Nenhuma flag sem leitor; testes de limpeza de estado. | ✅ 2026-12-27: removeu as três flags mortas (e setter/contexto/Partida); `EfeitosPersistentesTest` cobre consumo único. |
| **F0.3 — Decisões e UI genérica** | Novas variantes de `ContinuacaoDecisao`, `DialogoDecisaoGloria`, `DialogoEscolhaNpc`, extensão de `TelaResolucaoGloria` para `dadosSelecionaveis`, ligação em `MermarTelaController`/fluxo. | `dominio/decisao/*`, `plugin-mermar/*Tela*.java`, `aplicacao/fluxo/*` | Um caso-piloto de decisão reativa funciona em domínio + UI + projeção privada. | ✅ 2026-12-27: `DadosEscolhaGloria.dadosSelecionados`, `solicitarEscolhaGloria` com `dadosSelecionaveis`, `ContinuacaoGloriaReativa` (prefixo `GLORIA_REATIVA_`), `Painel/DialogoDecisaoGloria`, `Painel/DialogoEscolhaNpc`, `TelaResolucaoGloria` com dados, abertura automática no controller; pilotos `DecisaoReativaGloriaTest`, `PainelDecisaoGloriaTest`, `TelaResolucaoGloriaTest`. |
| **F0.4 — Contratos de capacidade** | Interfaces/adaptações para início de combate, reação a impacto, mitigação no ataque mercante, efeito de venda, pós-batalha, reação a Rastrear/teste e hooks de missão. | `dominio/efeito/**`, `dominio/efeito/contexto/*`, registros por família | Contratos documentados, sem `if` de carta novo em `Partida`; testes de registro/contrato. | ✅ 2026-12-27: `EfeitoInicioCombate`, `EfeitoReacaoImpacto`, `EfeitoMitigacaoAtaqueMercante`, `EfeitoVenda`, `EfeitoPosBatalha`, `EfeitoReacaoTeste`, `EfeitoImunidade`, contratos de especialista/modificação e hooks de missão (`aoEntrarEmZonaMaritima`, `aoTerminarAcaoPorto`, `aoSairDoPorto`, `prioridadeEncontroPirata`, `capacidadeCargaMissao`); `ContratosCapacidadeTest`. |
| **F0.5 — Ajuda e nomes** | `AjudaContextual` e exibição de nome de carta nas telas novas; revisar `CartasCatalogo`/`CartasJogadorPanel`. | `plugin-mermar/*` | Nenhuma tela nova exibe código cru quando há nome; ajuda dos tópicos afetados revisada. | ✅ 2026-12-27: opções dos diálogos reativos traduzidas por `RotulosMapa`; selo de especialista humanizado; tópico de decisão reativa (`GLORIA_REATIVA_`/`GLORIA_ESCOLHA_NPC_`) na ajuda; testes `PainelDecisaoGloriaTest`/`AjudaContextualTest`. |

## 3. Ordem de implementação (T01–T51)

Cada linha é uma subtarefa executável em contexto isolado. O status `☐` deve ser atualizado pelo orquestrador a cada entrega.

### Onda 1 — Modificações e navegação base

| Ordem | Tarefa (efeito) | Cartas | Prio | Depende de | Entrega principal | Status |
|---:|---|---|---:|---|---|---|
| T01 | `CANHOES_GIRATORIOS` | [CARTA-MODIFICACAO-13](./carta-modificacao-13-canhoes-giratorios.md), [CARTA-MODIFICACAO-14](./carta-modificacao-14-canhoes-giratorios.md) | P0 | G0, G1 | Registrar/modificar `RegistroModificacoes`; capacidade de combate de abordagem; impacto em TRIPULACAO; exceções e testes. | ✅ 2026-12-27: `CanhoesGiratorios` registrado; hook em `iniciarCombateTripulacaoPorAbordagem` (2 dados, impacto em TRIPULACAO antes do combate de tripulação, para qualquer participante, fora de ataque mercante); G0 resolvido pelo manual no catálogo; `CanhoesGiratoriosTest`. |
| T02 | `ARMAS_DE_LONGO_ALCANCE` | [CARTA-MODIFICACAO-15](./carta-modificacao-15-armas-de-longo-alcance.md), [CARTA-MODIFICACAO-16](./carta-modificacao-16-armas-de-longo-alcance.md) | P0 | G0, G1 | Registrar estratégia; disparo antes da primeira rodada naval; preparar bloqueio por Neblina. | ✅ 2026-12-27: `ArmasDeLongoAlcance` registrado; disparo em `prepararCombateNaval` (1 dado por Canhão, 1 impacto por sucesso enfileirado antes da declaração da 1ª rodada via `enfileirarImpactosAntecipados`); G0 resolvido no catálogo; `ArmasDeLongoAlcanceTest`. |
| T03 | `MESTRE_EM_VELEJAR` | [CARTA-GLORIA-58](./carta-gloria-58-mestre-em-velejar-floris-maet.md), [CARTA-GLORIA-59](./carta-gloria-59-mestre-em-velejar-francois-de-la-charette.md) | P0 | G1 | Capacidade de rerrolar dados de Navegação (1/batalha); janela de Navegação reutilizável por especialista. | ✅ 2026-12-27: `EfeitoCombateEspecialista` + `MestreEmVelejar` registrado; janela de Navegação naval (`ESPECIALISTA@AGRESSOR/DEFENSOR`) e de ataque mercante (`ESPECIALISTA_NAVEGACAO`) com uso único por batalha (estado em `EstadoCombateNaval`/`AtaqueMercante`); labels em `TelaCombate`/`TelaAtaqueMercante`/`RotulosMapa`; `MestreEmVelejarTest`. |
| T04 | `MESTRE_CARPINTEIRO_ANDREW_COBB` | [CARTA-GLORIA-63](./carta-gloria-63-carpinteiro-andrew-cobb.md) | P0 | G0 (decisão Andrew Cobb), G1; se Mestre em velejar: T03 | Decidir efeito do texto impresso e desbloquear; teste de catálogo garantindo estratégia registrada. | ✅ 2026-12-27: G0 decidida pelo manual (Carpinteiro); `MestreCarpinteiro` sem bloqueio; catálogo da carta 63 corrigido; `CatalogoSessao04Test` garante estratégia registrada e `RegistroEspecialistasTest` cobre o reparo de Andrew Cobb. |

### Onda 2 — Combate naval, ataque mercante e tripulação

| Ordem | Tarefa (efeito) | Cartas | Prio | Depende de | Entrega principal | Status |
|---:|---|---|---:|---|---|---|
| T05 | `NEBLINA` | [CARTA-GLORIA-12](./carta-gloria-12-neblina.md), [CARTA-GLORIA-36](./carta-gloria-36-neblina.md) | P0 | T02, G1 | Hook de início da primeira rodada; bloqueio de armas de longo alcance; ícone livre no ataque mercante. | ✅ 2026-12-27: `Neblina` implementa `EfeitoInicioCombate` (proteção `ARMAS_LONGO_ALCANCE`) e `EfeitoAtaqueMercante` (`ICONE_LIVRE`); decisão `COMBATE_INICIO_GLORIA_n` (`ContinuacaoCombateInicioGloria`) antes da 1ª rodada grava proteção em `EstadoCombateNaval` e bloqueia `ARMAS_DE_LONGO_ALCANCE` contra o protegido (limpa em `finalizarCombateAtual`/`MaquinaCombateNaval.iniciar`); janela `MERCANTE_GLORIA_ICONES` lista `carta@LOCAL`/`carta@FUGA` e registra ícones ignorados no resumo/evento privado; projeção pública `protecoesInicioCombate`; `TelaCombate`, `TelaAtaqueMercante`, `RotulosMapa`, `AjudaContextual`; `NeblinaTest`. |
| T06 | `PRESA_FACIL` | [CARTA-GLORIA-16](./carta-gloria-16-presa-facil.md), [CARTA-GLORIA-20](./carta-gloria-20-presa-facil.md) | P0 | G1, T05 (janela de ícones) | Mitigação no ataque mercante por recompensas (até 5 dados); consumir cancelamento real. | ✅ 2026-12-27: `PresaFacil` implementa `EfeitoMitigacaoAtaqueMercante` (`limiteDados=5`); janela tipada `MERCANTE_GLORIA_MITIGACAO_n` (`ContinuacaoMercanteMitigacaoGloria`) rola `min(5, recompensas do encontro)` dados antes da janela de ícones, lista combinações válidas de impacto por sucesso e grava cancelamento real em `AtaqueMercante.impactosCancelados` (descontando ícones já cancelados por outras cartas); sem sucessos/recompensas não abre janela nem consome a carta; projeção privada `mitigacaoAtaqueMercante`; `TelaAtaqueMercante`, `RotulosMapa` (`carta@A,B`), `AjudaContextual`; `PresaFacilTest`. |
| T07 | `TIRO_FROUXO` | [CARTA-GLORIA-31](./carta-gloria-31-tiro-frouxo.md) | P1 | T01, G1 | Reação a impacto de canhão: cancelar e refletir ao atacante; exceção Canhões giratórios. | ✅ 2026-12-27: `TiroFrouxo` implementa `EfeitoReacaoImpacto` (`REFLETIR`, exceção `modificacoesAtacanteImpeditivas= CANHOES_GIRATORIOS`, `reageAPuas=false`); janela reativa `COMBATE_REACAO_IMPACTO_n` (`ContinuacaoCombateReacaoImpacto`, `PassoCombate.PedidoDecisaoReacaoImpacto`) antes de aplicar o impacto ao jogador — cancela no alvo e reflete ao atacante no mesmo local (dano/afundamento normais, sem dupla aplicação), consome a carta, registra `COMBATE_REACAO_GLORIA`/impacto `refletido`; `ImpactoPendente.origemPuas` mantém Puas fora da reação (corretiva); uso direto rejeitado (`JANELA_INVALIDA`); janela de fuga do mercante mantida; `TiroFrouxoTest`. |
| T08 | `EVITAR_ABORDAGEM` | [CARTA-GLORIA-32](./carta-gloria-32-evitar-abordagem.md) | P1 | G1, fluxo de abordagem (T01/combate) | Cancelar abordagem bem-sucedida; exceção Ganchos; cancelamento de fuga no mercante. | ✅ 2026-12-27: `EvitarAbordagem` implementa `EfeitoEvitarAbordagem` (`impedidoPorGanchosDoAbordador`), uso direto rejeitado, `FUGA` do mercante mantido; nova etapa `EtapaCombate.ABORDAGEM` após `POS_IMPACTOS` (`PassoCombate.PedidoDecisaoEvitarAbordagem`, `ganchosUsadosNaRodada`), janela `COMBATE_EVITAR_ABORDAGEM_n` (`ContinuacaoCombateEvitarAbordagem`) cancela a abordagem e mantém o combate naval, consome a carta e registra `COMBATE_ABORDAGEM_CANCELADA`/`COMBATE_ABORDAGEM_GANCHOS`; catálogo/carta 32 com janela `COMBATE_NAVAL,ATAQUE_MERCANTE`; `TelaCombate`/`RotulosMapa`/`AjudaContextual`; `EvitarAbordagemTest`. |
| T09 | `RAJADA_DE_VENTO` | [CARTA-GLORIA-34](./carta-gloria-34-rajada-de-vento.md) | P1 | T03, G1 | Ajuste de sucessos após disputa de Navegação/fuga; cancelamento de fuga no mercante. | ✅ 2026-12-27: `RajadaDeVento` implementa `EfeitoAjusteSucessosNavegacao` (`ADICIONAR_SUCESSO_PROPRIO`/`REMOVER_SUCESSO_OPONENTE`), uso direto rejeitado, `FUGA` do mercante mantido; nova etapa `EtapaCombate.AJUSTE_SUCESSOS_NAVEGACAO` entre `GANCHOS` e `RESOLUCAO` (só quando alguém declarou `FUGIR`), janela `COMBATE_AJUSTE_SUCESSOS_n` (`ContinuacaoCombateAjusteSucessosNavegacao`) aplica o ajuste em `Combate.ajustarSucessos` antes da resolução única (desempate, impactos, fuga); evento `COMBATE_AJUSTE_SUCESSOS_GLORIA`; `TelaCombate`/`RotulosMapa`/`AjudaContextual`; `RajadaDeVentoTest`. |
| T10 | `RERROLAR_CANHAO` | [CARTA-GLORIA-27](./carta-gloria-27-rerrolar-canhao.md), [CARTA-GLORIA-33](./carta-gloria-33-rerrolar-canhao.md), [CARTA-GLORIA-35](./carta-gloria-35-rerrolar-canhao.md) | P1 | T03, T07 | Repetir teste próprio ou forçar o oponente a repetir após ATIRAR; cancelar impacto no mercante. | ✅ 2026-12-27: `RerrolarCanhao` declara `EfeitoCombate.permiteForcarOponente()` (27/33/35); em `processarGloriaNavegacaoNaval`, quem declarou `ATIRAR` recebe `CARTA@próprio` e `CARTA@oponente` (repetição forçada substitui o teste do oponente antes da resolução única, consumindo a carta e registrando `COMBATE_RERROLAGEM_GLORIA`); imunidade preparada por `ImunidadeEfeitoEspecialista.algumaImuneA`/`Partida.jogadorImuneAEfeito` (pronta para T11 `MESTRE_ATIRADOR`); cancelamento de ícone no mercante mantido; `TelaCombate`/`RotulosMapa`/`AjudaContextual`; `RerrolarCanhaoTest`. |
| T11 | `MESTRE_ATIRADOR` | [CARTA-GLORIA-65](./carta-gloria-65-mestre-atirador-ramon-de-rojas.md), [CARTA-GLORIA-66](./carta-gloria-66-mestre-atirador-jacob-rapenburgh.md) | P0 | T07, T10 | Cancelar 1 impacto em canhões por batalha; imunidade a Rerrolar canhão e Tiro frouxo. | ✅ 2026-12-27: `MestreAtirador` registrado (`EfeitoMitigacaoImpactoEspecialista` + `ImunidadeEfeitoEspecialista` com `RERROLAR_CANHAO`/`TIRO_FROUXO`); janela `COMBATE_ESPECIALISTA_IMPACTO_n` antes de aplicar impacto em `CANHOES` (após Casco reforçado, uso único em `EstadoCombateNaval.especialistasImpactoUsados`, limpo em `iniciar`/`finalizarCombateAtual`) e `MERCANTE_ESPECIALISTA_IMPACTO_n` no ataque mercante (1 uso por ataque, cancela 1 impacto em `CANHOES`); imunidades omitem/negam forçar Rerrolar canhão e Tiro frouxo contra o portador com motivo; `TelaCombate`/`TelaAtaqueMercante`/`RotulosMapa`/`AjudaContextual`; `MestreAtiradorTest`. |
| T12 | `RERROLAR_COMBATE_DE_TRIPULACAO` | [CARTA-GLORIA-17](./carta-gloria-17-rerrolar-combate-de-tripulacao.md), [CARTA-GLORIA-18](./carta-gloria-18-rerrolar-combate-de-tripulacao.md), [CARTA-GLORIA-21](./carta-gloria-21-rerrolar-combate-de-tripulacao.md) | P1 | G1, máquina de combate de tripulação | Rerrolar dados de Liderança próprios/oponente sobre o teste existente; cancelar impacto de tripulação no mercante. | ✅ 2026-12-27: G0 `um-ou-todos-impactos-tripulacao` resolvida (D-12: 1 impacto); `RerrolarCombateDeTripulacao` implementa `EfeitoCombate` (dados selecionáveis de Liderança próprios/oponente em `COMBATE_TRIPULACAO`) e `EfeitoAtaqueMercante` (`IMPACTO` restrito a `TRIPULACAO` via `podeCancelarImpactoEm`), uso direto rejeitado; `MaquinaCombateTripulacao` ficou resumível (`PedidoDecisaoGloriaTripulacao`, `avancar`/`atualizarTestePendente`/`reenfileirarJogador`), janelas `COMBATE_TRIPULACAO_GLORIA_n`/`COMBATE_TRIPULACAO_GLORIA_DADOS_n` (`PROPRIO`/`OPONENTE`), `MaquinaCombateNaval` pausa a abordagem (`AguardandoDecisaoExterna`); imunidade de T13 preparada; `TelaCombate`/`RotulosMapa`/`AjudaContextual`; `RerrolarCombateDeTripulacaoTest`. |
| T13 | `MESTRE_DAS_ARMAS` | [CARTA-GLORIA-61](./carta-gloria-61-mestre-das-armas-joseph-hays.md), [CARTA-GLORIA-64](./carta-gloria-64-mestre-das-armas-jacques-bonnaire.md) | P0 | T12 | Repetir 1 dado próprio por rodada de combate de tripulação; imunidade a repetição forçada. | ✅ 2026-12-27: `MestreDasArmas` registrado (`EfeitoCombateTripulacaoEspecialista` + `ImunidadeEfeitoEspecialista` com `RERROLAR_COMBATE_DE_TRIPULACAO`); opção `ESPECIALISTA_LIDERANCA@<índice>` na janela `COMBATE_TRIPULACAO_GLORIA_n` repete 1 dado próprio por rodada (uso em `EstadoCombateTripulacao.especialistasRerrolaramNaRodada`, limpo a cada rodada/combate), evento `COMBATE_TRIPULACAO_ESPECIALISTA`; forçar repetição do portador omitido/rejeitado com motivo; `TelaCombate`/`RotulosMapa`/`AjudaContextual`; `MestreDasArmasTest`. |
| T14 | `RECARGA_RAPIDA` | [CARTA-GLORIA-28](./carta-gloria-28-recarga-rapida.md), [CARTA-GLORIA-30](./carta-gloria-30-recarga-rapida.md) | P1 | T01, T07 | Após impactos de canhão, rolar e gerar novos impactos com nova localização; regras de encadeamento e Canhões giratórios. | ✅ 2026-12-27: G0 `limites,encadeamento` resolvida (D-15); `RecargaRapida` implementa `EfeitoRecargaRapida` (`limiteDados=5`, `dadosRecarga` = 1 por impacto recém-causado até 5), uso direto rejeitado; `RecargaPendente`/`PassoCombate.PedidoDecisaoRecargaRapida` em `IMPACTOS` antes da fila, registrados por tiro da rodada, `ARMAS_DE_LONGO_ALCANCE` e `CANHOES_GIRATORIOS` antes do combate de tripulação; janela `COMBATE_RECARGA_RAPIDA_n` (`ContinuacaoCombateRecargaRapida`, opção `CARTA@GERAR_IMPACTOS`) enfileira 1 novo impacto com localização sorteada por sucesso sem encadear nova recarga; ataque mercante rejeitado com indisponibilidade explícita; `TelaCombate`/`RotulosMapa`/`AjudaContextual`; `RecargaRapidaTest`. |
| T15 | `CAPITAO_ATIRADOR` | [CARTA-GLORIA-69](./carta-gloria-69-capitao-atirador-raul-de-torres.md), [CARTA-GLORIA-70](./carta-gloria-70-capitao-atirador-john-mitchell.md) | P0 | T14, T07 | Ao acertar com canhões/Puas, repetir 1 dado de localização de impacto; limite confirmado. | ✅ 2026-12-27: G0 `cada-vez-multiplos-impactos` resolvida (D-17: 1 repetição por acerto, canhões + Puas); `CapitaoAtirador` registrado (`EfeitoLocalImpactoEspecialista`, `aceitaPuas`), uso por acerto via `ImpactoPendente.acertoId`/`EstadoCombateNaval.acertosComRepeticaoLocalUsada`, janela `COMBATE_ESPECIALISTA_LOCAL_n` (`ContinuacaoCombateRepeticaoLocalImpacto`, `REPETIR_LOCALIZACAO`/`NAO_USAR`), nova localização substitui a sorteada (respeita `escolhaDoAlvo`) e registra original→nova; recarga rápida e Canhões giratórios não geram acerto elegível; `TelaCombate`/`RotulosMapa`/`AjudaContextual`/`CartasJogadorPanel`; `CapitaoAtiradorTest`. |

### Onda 3 — Pós-batalha, especialistas e recompensas

| Ordem | Tarefa (efeito) | Cartas | Prio | Depende de | Entrega principal | Status |
|---:|---|---|---:|---|---|---|
| T16 | `MEDICO_DO_NAVIO` | [CARTA-GLORIA-57](./carta-gloria-57-medico-adrien-van-obdam.md), [CARTA-GLORIA-60](./carta-gloria-60-medico-david-byfield.md) | P0 | G1, hook pós-batalha | Teste de Liderança após batalha/ataque mercante para recuperar tripulação; imunidade a Praga. | ✅ 2026-12-27: G0 `identidade-adrien-van-obdam` resolvida (D-19: Comissário e Médico são especialistas distintos); `MedicoDoNavio` registrado implementando `EfeitoPosBatalhaEspecialista` (Liderança, até 5 sucessos, limitado à tripulação máxima) e `ImunidadeEfeitoEspecialista` (`PRAGA`); gatilhos ao fim de `finalizarCombateAtual`, do combate de tripulação e de `resolverAtaqueMercante` via `aplicarEspecialistasPosBatalha` (sem estado temporário, sem nova decisão); imunidade a Praga isenta do impacto de tripulação e do bloqueio de porto (`portaBloqueadaPorPragaPara`), mantendo fichas/bloqueio públicos; `TelaCombate`/`TelaAtaqueMercante` (bloco PÓS-BATALHA), `TelaFeedbackEvento`, `AjudaContextual`, `CartasJogadorPanel`; `MedicoDoNavioTest`. |
| T17 | `SALVE_O_QUE_PUDER` | [CARTA-GLORIA-46](./carta-gloria-46-salve-o-que-puder.md) | P2 | T16 (hook pós-batalha) | Reparo escolhido de até 3 pontos em vitória; janela ao receber a carta. | ✅ 2026-12-27: `EfeitoReparoGloria` (`limiteReparos`, `locais`, `danosReparaveis`, `repararUmPonto`, opções `NAO_USAR`/`CONCLUIR`) e `ContinuacaoGloriaReparo` (janela `GLORIA_REPARO_n`, 1 ponto por escolha, encadeada até 3); `SalveOQuePuder` implementa `EfeitoPosBatalha` (`APOS_COMBATE_NAVAL`, `APOS_ATAQUE_MERCANTE`, `AO_RECEBER_CARTA`) e `EfeitoReparoGloria`, rejeitando uso direto (`JANELA_INVALIDA`); oferta só em vitória/ataque vencido e ao receber a carta (compra, saque, recolha, draft, `adicionarCartaGloria`); carta consumida ao concluir com ≥1 reparo, recusa mantém; `PainelDecisaoGloria` (barras/locais), `MermarTelaController` (reapresenta no tabuleiro), `RotulosMapa`, `AjudaContextual`, `TelaCombate`/`TelaAtaqueMercante`; `SalveOQuePuderTest`. |
| T18 | `INTERROGAR` | [CARTA-GLORIA-49](./carta-gloria-49-interrogar.md) | P2 | T16 (hook pós-batalha) | Comprar rumor e escolher entre atual/novo após vitória; janela ao receber a carta. | ✅ 2026-12-27: `EfeitoCompraRumorGloria` (custo, impedimentos, `comprar`, `resolverEscolha`, descrições) e `Interrogar` reescrito (`EfeitoPosBatalha` com `APOS_COMBATE_TRIPULACAO`, `APOS_ATAQUE_MERCANTE`, `AO_RECEBER_CARTA`; uso direto rejeitado com `JANELA_INVALIDA`); janelas `GLORIA_INTERROGAR_n` e `GLORIA_INTERROGAR_ESCOLHA_n` (`ContinuacaoGloriaInterrogar`/`ContinuacaoGloriaInterrogarEscolha`), compra ao aceitar (2 ouros, sem teste de Influência), escolha entre rumor atual e novo descartando o não conservado; rumor especial (`permiteOutroRumor`) não abre escolha; oferta em `oferecerGloriaPosBatalha` (pós-vitória de tripulação/ataque mercante e ao receber a carta); `ContextoEfeitoGloria` ganhou rumores/limite/baralho; `PainelDecisaoGloria`/`MermarTelaController`/`RotulosMapa`/`AjudaContextual`; `InterrogarTest`. |
| T19 | `DIARIO_DO_CAPITAO` | [CARTA-GLORIA-41](./carta-gloria-41-diario-do-capitao.md), [CARTA-GLORIA-45](./carta-gloria-45-diario-do-capitao.md) | P1 | G1 (seleção de NPC), hooks pós-batalha/ataque | Mover o NPC naval mais próximo uma zona na direção escolhida; janela ao receber a carta. | ✅ 2026-12-27: `EfeitoMovimentoNavalGloria` (`alvo`, `mover`, `descricaoOferta`; `Alvo`/`Movimento`) e `DiarioDoCapitao` reescrito (`EfeitoPosBatalha` com `APOS_ATAQUE_MERCANTE`, `APOS_COMBATE_TRIPULACAO`, `AO_RECEBER_CARTA`; uso direto rejeitado com `JANELA_INVALIDA`), movendo exatamente 1 zona via `moverNpc`; navio naval mais próximo = menor distância em zonas (BFS) da zona do jogador, desempate pelo menor `Npc.id()`; janela `GLORIA_ESCOLHA_NPC_DIARIO_n` (`ContinuacaoGloriaEscolhaNpc`, opções `NAO_USAR` + zonas adjacentes), recusa mantém a carta; sem NPC naval não há oferta; `PainelEscolhaNpc`/`MermarTelaController`/`AjudaContextual`/`TelaCombate`/`TelaAtaqueMercante`; `DiarioDoCapitaoTest`. |
| T20 | `ESCOLTA` | [CARTA-GLORIA-13](./carta-gloria-13-escolta.md), [CARTA-GLORIA-19](./carta-gloria-19-escolta.md) | P1 | G1, combate naval/encontro NPC | Usar navio naval como aliado contra jogador ou evitar batalha contra NPC pirata; custo 5 e sem recompensa. | ✅ 2026-12-27: G0 `controle-naval,resultados,saque,significado-ocupado` resolvida (D-25); `EfeitoEscoltaGloria` (`LUTAR`/`EVITAR`, `impedimento`, `naviosPresentes`, `ativar`, `opcoes`) e `Escolta` reescrita (5 ouros, sem recompensa, navio naval na zona, sem mover/duplicar NPC, uso direto rejeitado); janela `COMBATE_ESCOLTA_n` (`ContinuacaoCombateEscolta`) aberta na fase pré-rodada antes de Neblina/Armas de longo alcance, com `DecisaoPendente.opcoesIndisponiveis` para motivo; contra jogador o NPC luta no lugar do jogador (`EstadoCombateNaval.escoltas` redireciona atributos, dano, tripulação, liderança e mastros), contra NPC pirata encerra o combate sem vencedor; `finalizarEscoltasCombate` limpa o estado, remove o NPC derrotado e restaura danos do sobrevivente; jogador escoltado não morre nem sofre dano e recebe prêmio/saque normal; corretiva: `AcessoVisao.escoltaAtivaDe` + `ProjecaoCombatePublico` projetam o navio naval durante a escolta; `TelaCombate`/`RotulosMapa`/`AjudaContextual`; `EscoltaTest`, `ProjecaoCombateEscoltaTest`. |
| T21 | `VITIMA_DE_INFLUENCIA` | [CARTA-GLORIA-39](./carta-gloria-39-vitima-de-influencia.md) | P1 | G1, hook pós-derrota/ataque | Escolher alvo após derrota de navio naval/ataque mercante e adicionar recompensa associada à embarcação. | ✅ 2026-12-27: regra da carta §6 resolvida (D-27: gatilho = derrota de navio naval NPC ou ataque mercante concluído; alvo = jogador vencedor; nação = a da embarcação derrotada); `EfeitoRecompensaVitoriaGloria` (`Alvo`/`Aplicacao`/`Origem`, `alvo`, `atribuir`, `descricaoOferta`) e `VitimaDeInfluencia` reescrita (uso direto rejeitado com `JANELA_INVALIDA`); janela `GLORIA_VITIMA_INFLUENCIA_n` (`ContinuacaoGloriaVitimaInfluencia`, opções `NAO_USAR`/`ATRIBUIR`) oferecida por `oferecerGloriaVitoriaAlheia` em `processarDerrotaNpc` (só `CategoriaNpc.NAVAL` com nação conhecida) e em `resolverAtaqueMercante` bem-sucedido (nação do mercador), sem disparar quando o dono é o vencedor, a nação é desconhecida ou a trilha está no máximo; ofertas pós-batalha do vencedor são encadeadas após a decisão; `RotulosMapa`/`AjudaContextual`/`PainelDecisaoGloria`; `VitimaDeInfluenciaTest`. |

### Onda 4 — Rastreio, encontros e reações

| Ordem | Tarefa (efeito) | Cartas | Prio | Depende de | Entrega principal | Status |
|---:|---|---|---:|---|---|---|
| T22 | `EXPLORACAO_HABIL` | [CARTA-GLORIA-06](./carta-gloria-06-exploracao-habil.md), [CARTA-GLORIA-47](./carta-gloria-47-exploracao-habil.md) | P1 | G1 (reação a teste) | Reação a falha de Rastrear: considerar a rolagem com 1 sucesso e seguir o encontro. | ✅ 2026-12-27: `EfeitoReacaoTeste` (perícias reagidas, `somenteEmFalha`, `aplicarReacao`, `descricaoOferta`, `NAO_USAR`/`USAR`) e `ExploracaoHabil` reescrita (reage só a `RASTREAR` em falha; converte o primeiro dado em sucesso sem nova rolagem; uso direto rejeitado com `JANELA_INVALIDA`); `executarRastreio` abre `GLORIA_REATIVA_RASTREIO_n` (`ContinuacaoGloriaReacaoRastreio`) quando o teste falha, oferecendo a primeira carta elegível da mão; aceitar consome a carta, substitui o teste em `testesPericia` e segue `concluirRastreio`; recusar mantém a carta e a falha; removidos o novo teste e a flag morta do comportamento antigo; `RotulosMapa`/`AjudaContextual`; `ExploracaoHabilTest`. |
| T23 | `GRANDE_ESCAPADA` | [CARTA-GLORIA-43](./carta-gloria-43-grande-escapada.md) | P1 | T22 (hook de rastreio); T05/T06 (merchant) | Fugir antes do combate ao ser encontrado por Rastrear; descartar cartas compradas e encerrar ataque mercante. | ✅ 2026-12-27: G0 `recompensa,efeitos-ja-disparados` resolvida (D-29); `EfeitoFugaEncontro` e `EfeitoFugaAtaqueMercante` (capacidades sem estado) e `GrandeEscapada` reescrita (uso direto rejeitado com `JANELA_INVALIDA`); no Rastrear, janela `GLORIA_FUGA_ENCONTRO_n` (`ContinuacaoGloriaFugaRastreio`/`ContinuacaoGloriaFugaNpc`) ao jogador encontrado (por jogador ou NPC hostil): aceitar consome a carta, evita o combate e o rastreador perde o encontro (jogador permanece na zona, sem recompensa); no ataque mercante, janela `MERCANTE_FUGA_GLORIA_n` (`ContinuacaoMercanteFugaGloria`) antes da resolução: aceitar descarta todas as cartas compradas e encerra o ataque via `ContextoEfeitoGloria.encerrarAtaqueMercante`, mantendo os efeitos já disparados; `TelaAtaqueMercante`/`MermarTelaController`/`AjudaContextual`; `GrandeEscapadaTest`. |
| T24 | `SUBORNO_NO_MAR` | [CARTA-GLORIA-42](./carta-gloria-42-suborno-no-mar.md) | P0 | G1, fluxo de encontro NPC | Antes de combater NPC, pagar 5 ouros para evitar a batalha e consumir o efeito. | ✅ 2026-12-27: G0 `participante-pagador,consequencias` resolvida (D-31); `EfeitoSubornoNpc` (`CUSTO=5`, `impedimento`, `motivoIndisponivel`, `ativar`, `descricaoOferta`, opções `CARTA@PAGAR`/`CARTA@INDISPONIVEL`) e `SubornoNoMar` reescrito (uso direto rejeitado com `JANELA_INVALIDA`; campo inerte `batalhaEvitada` removido); janelas `GLORIA_SUBORNO_NPC_n` (`ContinuacaoGloriaSubornoNpc`/`ContinuacaoGloriaSubornoRastreio`) oferecidas antes do combate com NPC hostil em encontro por movimento, início de turno e Rastrear NPC; sem 5 ouros a opção aparece em `opcoesIndisponiveis` com o motivo; pagar debita 5 ouros, descarta a carta e evita o combate (NPC permanece na zona, sem recompensa/glória extra); recusa mantém a carta e o combate segue; ataque mercante não dispara a oferta; `MermarTelaController`/`AjudaContextual`; `SubornoNoMarTest`. |
| T25 | `ELE_FOI_POR_ALI` | [CARTA-GLORIA-52](./carta-gloria-52-ele-foi-por-ali.md) | P1 | T24 (hook pré-combate NPC) | Evitar batalha contra o NPC encontrado e, opcionalmente, movê-lo a uma zona adjacente. | ✅ 2026-12-27: `EfeitoEvitarEncontroNpc` (`Alvo`/npc do encontro + zonas adjacentes elegíveis, opções `NAO_USAR`/`EVITAR`/`MOVER@<zona>`, aplicação via `moverNpc`) e `EleFoiPorAli` reescrito (age no NPC do encontro, não no primeiro NPC; uso direto rejeitado com `JANELA_INVALIDA`); janelas `GLORIA_ELE_FOI_POR_ALI_n` (`ContinuacaoGloriaEleFoiPorAliNpc`/`ContinuacaoGloriaEleFoiPorAliRastreio`) oferecidas em `processarProximosEncontrosNpc` (movimento/início de turno) e em `concluirRastreio` (Rastrear NPC), encadeadas após recusa de `GRANDE_ESCAPADA` e `SUBORNO_NO_MAR`; sem zona adjacente válida apenas evita a batalha; confirmar consome a carta, evita o combate e move o NPC se escolhido; encontro pendente consumido da fila (sem loop no mesmo passo); `MermarTelaController`/`RotulosMapa`/`AjudaContextual`; `EleFoiPorAliTest`. |
| T26 | `OBSERVADOR` | [CARTA-GLORIA-67](./carta-gloria-67-observador-kofi-brunsveldt.md), [CARTA-GLORIA-68](./carta-gloria-68-observador-julien-dubois.md) | P0 | T22 (rastreio), T05 (Neblina), T20 (Escolta) | Repetir 1 dado em Rastrear; imunidade a Neblina e Escolta (frequência/alcance confirmados). | ✅ 2026-12-27: G0 `frequencia-repeticao,alcance-imunidade` resolvida (D-34: 1 dado por teste de Rastrear; imunidade de qualquer origem bloqueando o efeito por inteiro); `Observador` registrado implementando `EfeitoReacaoTesteEspecialista` (reage a `RASTREAR`, 1 dado por teste) e `ImunidadeEfeitoEspecialista` (`NEBLINA`, `ESCOLTA`); janela `ESPECIALISTA_REATIVA_RASTREIO_n` (`ContinuacaoEspecialistaReacaoRastreio`, opções `ESPECIALISTA_RASTREAR@<rótulo>@<índice>`/`NAO_USAR`) aberta em `executarRastreio` **antes** de `GLORIA_REATIVA_RASTREIO_n` (Exploração hábil), aplicando a repetição sobre o teste existente via `substituirTestePericia`; imunidade bloqueia Neblina (não oferecida/aplicada) e Escolta (indisponível com motivo, sem debitar ouro nem consumir carta) quando o alvo/oponente é imune, via `ImunidadeEfeitoEspecialista.jogadorImuneA`/`rotuloImunidadeJogador`; `MermarTelaController`/`RotulosMapa`/`AjudaContextual`/`CartasJogadorPanel`; `ObservadorTest`. |
| T27 | `ACABAR_COM_O_RUM` | [CARTA-GLORIA-44](./carta-gloria-44-acabar-com-o-rum.md) | P1 | G1 (hook de teste fora de combate) | Converter falha de Liderança/Influência fora de combate em sucesso; descartar RUM mantém a carta. | ✅ 2026-12-27: `AcabarComORum` virou reação (`EfeitoReacaoTeste`) a falha de **Liderança ou Influência fora de combate**, sem teste novo e sem uso direto (`JANELA_INVALIDA`); janela `GLORIA_REACAO_TESTE_n` com opções `NAO_USAR`/`USAR`/`USAR_MANTER_CARTA` (descarta 1 carga de RUM e mantém a carta); continuações tipadas por fluxo (`ContinuacaoGloriaReacaoRumorPorto`, `...InvestigarRumor`, `...Recrutamento`, `...Especialista`, `...MissaoReivindicar`, `...MissaoConcluir`, `...MissaoSequencia`, `...VendaDonaldo`, `...Movimento`) e helpers `finalizar*` extraídos em `Partida`; conversão substitui o teste em `testesPericia` pelo mesmo id; testes de combate não disparam a oferta; `MermarTelaController`/`RotulosMapa`/`AjudaContextual`; `AcabarComORumTest`. |

### Onda 5 — Sucessão, porto e venda

| Ordem | Tarefa (efeito) | Cartas | Prio | Depende de | Entrega principal | Status |
|---:|---|---|---:|---|---|---|
| T28 | `SOBREVIVENTE` | [CARTA-GLORIA-02](./carta-gloria-02-sobrevivente.md) | P1 | G1, fluxo de morte/sucessão existente | Retorno no próximo turno com escuna/caravela no porto de origem; definir bens do navio perdido. | ✅ 2026-12-27: G0 `bens-navio-perdido` resolvida (D-37); `EfeitosPersistentes.RetornoPortoOrigem` (`registrarRetornoPortoOrigem`, `retornoPortoOrigem`, `possuiRetornoPortoOrigem`, `removerRetornoPortoOrigem`) e `ContinuacaoRetornoSobrevivente` (janela `RETORNO_SOBREVIVENTE_n`, opções `ESCUNA`/`CARAVELA`); em `processarMorteJogador` a proteção é consumida, o capitão é conservado perdendo ouro, cargas, modificações/armas especiais e especialistas e mantendo glória, rumores, missão e recompensas (sem novas cartas de glória), o derrotador recebe o prêmio aplicável e o retorno é agendado; no início do próximo turno a decisão de escolha do navio cria a embarcação no porto de origem e limpa o estado; `ProjecaoVisaoPrivada.retornoPortoOrigem`; `TelaResumoInicioTurno`/`TelaCombate`/`TelaAtaqueMercante`/`CartasJogadorPanel`/`RotulosMapa`/`AjudaContextual`; testes em `GloriaCartasTest`, `EfeitosPersistentesTest` e nas telas. |
| T29 | `NAVIO_COM_UMA_HISTORIA` | [CARTA-GLORIA-37](./carta-gloria-37-navio-com-uma-historia.md), [CARTA-GLORIA-40](./carta-gloria-40-navio-com-uma-historia.md) | P0 | T28 (fluxo de sucessão) | Preservar navio perdido em combate de tripulação sem captura; novo capitão inicia com ele mantendo dano e recuperando tripulação. | ✅ 2026-12-27: G0 `momento-uso,porto-inicial,descarte-carta` resolvida (D-39); `EfeitoPreservacaoNavio` (`Alvo` = tipo + danos fora da tripulação + posição do combate; `NAO_USAR`/`USAR`) e `NavioComUmaHistoria` reescrito (uso direto rejeitado com `JANELA_INVALIDA`); `EfeitosPersistentes.NavioPreservado` e `ContinuacaoGloriaNavioHistoria` (janela `GLORIA_NAVIO_HISTORIA_n`) oferecida após derrota em combate de tripulação sem reivindicação do navio (adiada enquanto há saque pendente que pode capturar o navio; casco destruído não é preservável); confirmar preserva o navio com o mesmo dano, recupera a tripulação, inicia o novo capitão na mesma zona e descarta a carta; recusa mantém a carta e o fluxo normal; `navioPreservado` no resumo de início de turno e na projeção privada; `MermarTelaController`/`TelaCombate`/`TelaResumoInicioTurno`/`CartasJogadorPanel`/`AjudaContextual`; testes em `GloriaCartasTest`, `EfeitosPersistentesTest`, `ContratosCapacidadeTest` e nas telas. |
| T30 | `TRAIDO` | [CARTA-GLORIA-11](./carta-gloria-11-traido.md) | P2 | G1, fluxo de ação de porto | Reação a pirata que escolhe ação de porto; pagar 5 e continuar ou escapar pelo restante do turno. | ✅ 2026-12-27: G0 `sem-ouro,atividades-pendentes` resolvida (D-41); `EfeitoReacaoAcaoPorto` (capacidade sem estado) e `Traido` reescrito (uso direto rejeitado com `JANELA_INVALIDA`); reação oferecida ao dono da carta no início de `executarAcaoPorto` de jogador pirata: consome a carta, testa Liderança do pirata e, na falha, oferece `PAGAR_5_OUROS`/`ESCAPAR` (sem 5 ouros o pagar aparece indisponível com motivo e o pirata é obrigado a escapar); pagar debita 5 ouros e retoma a atividade; escapar consome as ações restantes e encerra o turno; sucesso segue o fluxo normal; `PainelAcaoPortoModal`/`MermarTelaController`/`RotulosMapa`/`AjudaContextual`/`CartasJogadorPanel`; `TraidoTest`. |
| T31 | `BRINDEM_RAPAZES` | [CARTA-GLORIA-15](./carta-gloria-15-brindem-rapazes.md) | P2 | T30 (hook de ação de porto) | Escolher quem acabou de escolher ação de porto; Liderança; falha zera tripulação e descarta glória. | ✅ 2026-12-27: `BrindemRapazes` passou a implementar `EfeitoReacaoAcaoPorto` (T30) e rejeita uso direto com `JANELA_INVALIDA`; a oferta ocorre quando **outro jogador** acabou de escolher ação de porto (`USAR` consome a carta e testa Liderança do alvo; `NAO_USAR` mantém a carta e retoma a ação); em falha a tripulação do alvo vai a zero e uma carta de glória aleatória é descartada (sorteio via `ContextoEfeitoGloria.proximoInt`; sem cartas na mão só zera a tripulação); textos/evento/mensagens/projeção com alvo, porto, resultado e nome da carta perdida; removido o helper morto `GloriaApoio.outroJogador`; `AjudaContextual`/`CartasJogadorPanel`; `BrindemRapazesTest`. |
| T32 | `CONTRABANDO` | [CARTA-GLORIA-04](./carta-gloria-04-contrabando.md) | P2 | G1, fluxo de venda | Criar capacidade de efeito de venda; testar Influência ao vender; bônus de +2/sucesso/carga e perda de carga. | ✅ 2026-12-27: G0 `momento-perda,venda-na-falha` resolvida (D-44); `EfeitoVenda` evoluído como capacidade de venda (`Venda`/`ItemVenda`/`Resultado`, oferta, descrição, aplicar) e `Contrabando` reescrito (uso direto rejeitado com `JANELA_INVALIDA`); oferta em `executarVendaPorto` após a venda concluída via `ContinuacaoGloriaContrabandoVenda` (`DECISAO_GLORIA_CONTRABANDO_VENDA`): cada sucesso soma **+2 ouros por carga vendida**; na falha a venda prossegue sem bônus e o total recebido é reduzido pelo valor da venda de uma das cargas vendidas (sorteio com `proximoInt`); carta consumida ao usar, recusa mantém; corretiva: removidos o estado morto `bonusContrabandoPorJogador`/`definirBonusContrabando`/`removerBonusContrabando` de `EfeitosPersistentes`; `TelaVendaMercadoria`/`PainelDecisaoGloria`/`MermarTelaController`/`AjudaContextual`/`CartasJogadorPanel`; `ContrabandoTest`. |
| T33 | `COMISSARIO_DE_BORDO` | [CARTA-GLORIA-55](./carta-gloria-55-comissario-luis-moreno.md), [CARTA-GLORIA-56](./carta-gloria-56-comissario-adrien-van-obdam.md) | P2 | T32 (capacidade de venda) | Bônus de +2 ouros ao vender; manter imunidade a Malandragem. | ✅ 2026-12-27: G0 `bonus-por-venda-ou-carga`/`negacao-duvidosa`/`imunidade-malandragem` resolvida (D-46: +2 ouros **por venda**; imunidade a **todas as cartas de glória que afetam negativamente carga ou ouro**); `ComissarioDeBordo` implementa `EfeitoVendaEspecialista` (+2 ouros por operação de venda, sem acúmulo entre cópias) e a nova imunidade genérica (`EfeitoGloriaNegativoCargaOuro` classificado em `Malandragem` e `ImunidadeGloriaCargaOuroEspecialista`, consultada por `Partida.jogadorImuneAEfeito`/`rotuloEspecialistaImune`, mantendo `ImunidadeMalandragemEspecialista` por compatibilidade); `TelaVendaMercadoria` (linha "Bônus do Comissário de bordo: +2 Ouros por venda"), `CartasCatalogo`, `CartasJogadorPanel`, `AjudaContextual`; `ComissarioDeBordoTest`. |
| T34 | `MOTIM` | [CARTA-GLORIA-05](./carta-gloria-05-motim.md), [CARTA-GLORIA-09](./carta-gloria-09-motim.md) | P2 | T32, ganho em venda/ataque | Gatilho após receber >=12 ouros; escolher pagar 5 ou testar Liderança. | ✅ 2026-12-27: G0 `limiar,impossibilidade-pagamento` resolvida (D-48: limiar só com o **ouro base**; sem ouro para pagar o capitão morre); `EfeitoRecebimentoOuro` (`VENDA`/`ATAQUE_MERCANTE`, `Recebimento`, opções, `aplicarEscolha`) e `Motim` reescrito (uso direto rejeitado com `JANELA_INVALIDA`); oferta `GLORIA_MOTIM_n` (`ContinuacaoGloriaMotim`) ao fim de `executarVendaPorto` e de `resolverAtaqueMercante` com sucesso quando o ouro base é >= 12 (exclui bônus de cartas, rumores, habilidades e missão); escolha `PAGAR_5_OUROS` (encerra) ou `TESTAR_LIDERANCA` (sucesso não paga; falha paga 10 ou o capitão morre via `processarMorteJogador`); sem 5 ouros na escolha o capitão morre; Motim é reoferecido após a resolução do Contrabando na mesma venda; `MermarTelaController`/`RotulosMapa`/`PainelDecisaoGloria`/`AjudaContextual`/`CartasJogadorPanel`/`TelaVendaMercadoria`/`TelaAtaqueMercante`; `MotimTest`. |

### Onda 6 — Missões: NPCs, combate e pilotagem

| Ordem | Tarefa (efeito) | Cartas | Prio | Depende de | Entrega principal | Status |
|---:|---|---|---:|---|---|---|
| T35 | `CACADO` | [CARTA-MISSAO-01](./carta-missao-01-cacado.md) | P2 | T25 (hook NPC/colocação/encontro) | Prioridade de caça pirata e novo NPC pirata na zona enquanto a missão estiver ativa. | ☐ |
| T36 | `SIGA_O_CAMINHO` | [CARTA-MISSAO-14](./carta-missao-14-siga-o-caminho.md) | P2 | T22/T24, combate/NPC | Rastrear pirata -> 10 ouros; pirata enfrenta navio naval espanhol se presente. | ☐ |
| T37 | `REUNIR_PODER` | [CARTA-MISSAO-10](./carta-missao-10-reunir-poder.md) | P2 | combate naval/participante | Usar o navio Alerta Pirata no combate e retomar o navio próprio se ele for derrotado. | ☐ |
| T38 | `CARTA_HOLANDESA_DE_CORSO` | [CARTA-MISSAO-03](./carta-missao-03-carta-holandesa-de-corso.md) | P2 | T25/T35 (hook NPC) | Hook comum de corso: navios HOLANDA ignoram o jogador; +3 em ataques a outros; falha por recompensa HOLANDA. | ☐ |
| T39 | `CARTA_FRANCESA_DE_CORSO` | [CARTA-MISSAO-07](./carta-missao-07-carta-francesa-de-corso.md) | P2 | T38 (hook comum) | Reutilizar hook de corso; cobertura FRANCA e testes. | ☐ |
| T40 | `CARTA_ESPANHOLA_DE_CORSO` | [CARTA-MISSAO-11](./carta-missao-11-carta-espanhola-de-corso.md) | P2 | T38 (hook comum) | Reutilizar hook de corso; cobertura ESPANHA e testes. | ☐ |
| T41 | `CARTA_INGLESA_DE_CORSO` | [CARTA-MISSAO-15](./carta-missao-15-carta-inglesa-de-corso.md) | P2 | T38 (hook comum) | Reutilizar hook de corso; cobertura INGLATERRA e testes. | ☐ |
| T42 | `MAGIA_NEGRA` | [CARTA-MISSAO-06](./carta-missao-06-magia-negra.md) | P2 | G1 (hook de movimento) | Teste de Liderança ao entrar em cada zona marítima; recompensas 5 ouros + 2 cargas + 1 rumor. | ☐ |
| T43 | `FRAUDE_SUJA` | [CARTA-MISSAO-17](./carta-missao-17-fraude-suja.md) | P2 | T12/T13 (combate de tripulação) | Adversário fixo tripulação 1/Liderança 2; exigência dos 12 ouros; empate sem vencedor. | ☐ |
| T44 | `COLONOS_EM_PERIGO` | [CARTA-MISSAO-18](./carta-missao-18-colonos-em-perigo.md) | P2 | T12/T13 | Adversário 2/1; sobreviver para concluir com 10 ouros; liberar atividades em Santo Domingo. | ☐ |
| T45 | `LILLY_LIVRE` | [CARTA-MISSAO-20](./carta-missao-20-lilly-livre.md) | P2 | T12/T13 | Adversário/rodadas de combate; interrupção/fuga após sobreviver; conclusão de 15 ouros. | ☐ |

### Onda 7 — Missões: porto, carga e comércio

| Ordem | Tarefa (efeito) | Cartas | Prio | Depende de | Entrega principal | Status |
|---:|---|---|---:|---|---|---|
| T46 | `O_PAI_DA_DESCULPA` | [CARTA-MISSAO-04](./carta-missao-04-o-pai-da-desculpa.md) | P2 | T30/T31 (hook de ação de porto) | Concluir após terminar ação de porto em P12: Rastrear -> Influência; 10 ouros e posição resultante. | ☐ |
| T47 | `CONTRABANDO_DE_ARMAS` | [CARTA-MISSAO-05](./carta-missao-05-contrabando-de-armas.md) | P2 | G1 (carga/capacidade) | Carga de armas ocupando toda a capacidade; 5 ouros por espaço de carga em Trinidad. | ☐ |
| T48 | `CARGA_PRECIOSA` | [CARTA-MISSAO-19](./carta-missao-19-carga-preciosa.md) | P2 | T47 (carga/capacidade) | Joias e perda de capacidade; seguro 15; 35 ouros em P14 ou 25 + recompensa INGLATERRA em porto francês. | ☐ |
| T49 | `TRANSPORTE_DE_PRISIONEIRO` | [CARTA-MISSAO-22](./carta-missao-22-transporte-de-prisioneiro.md) | P2 | G1 (saída de porto/especialista) | Libertar prisioneiro ao sair do porto e contratá-lo como especialista (recompensa INGLATERRA); 10 ouros em Nassau. | ☐ |
| T50 | `CONTRATADOR_DE_NAVIO` | [CARTA-MISSAO-21](./carta-missao-21-contratador-de-navio.md) | P2 | T32 (hook de venda) | Madeira em P03: +3 por carta e conclusão na primeira venda; tratar madeira recomprada/demanda. | ☐ |
| T51 | `O_PERITO` | [CARTA-MISSAO-25](./carta-missao-25-o-perito.md) | P2 | T32 (hook de venda) | Especiarias de Curaçao em P06: 9 ouros; demanda/outras cargas conforme regra. | ☐ |

## 4. Dependências críticas (não inverter sem reavaliar)

- **Modificações -> exceções de combate:** T01 (`CANHOES_GIRATORIOS`) antes de T07 (`TIRO_FROUXO`), T14 (`RECARGA_RAPIDA`) e T15 (`CAPITAO_ATIRADOR`); T02 (`ARMAS_DE_LONGO_ALCANCE`) antes de T05 (`NEBLINA`).
- **Navegação -> cartas de Navegação:** T03 (`MESTRE_EM_VELEJAR`) antes de T09 (`RAJADA_DE_VENTO`) e T10 (`RERROLAR_CANHAO`).
- **Combate -> imunidades:** T07 + T10 antes de T11 (`MESTRE_ATIRADOR`); T12 (`RERROLAR_COMBATE_DE_TRIPULACAO`) antes de T13 (`MESTRE_DAS_ARMAS`).
- **Pós-batalha:** T16 (`MEDICO_DO_NAVIO`) cria o hook pós-batalha reutilizado por T17 (`SALVE_O_QUE_PUDER`), T18 (`INTERROGAR`) e T19 (`DIARIO_DO_CAPITAO`); T21 (`VITIMA_DE_INFLUENCIA`) depende dos mesmos hooks de derrota/ataque.
- **Rastreio:** T22 (`EXPLORACAO_HABIL`) cria a reação de falha de Rastrear; T23 (`GRANDE_ESCAPADA`) reutiliza esse hook; T26 (`OBSERVADOR`) depende de T22, T05 (`NEBLINA`) e T20 (`ESCOLTA`) para validar as imunidades.
- **Encontros com NPC:** T24 (`SUBORNO_NO_MAR`) cria a decisão pré-combate contra NPC; T25 (`ELE_FOI_POR_ALI`) reutiliza; T35 (`CACADO`) e T38–T41 (corso) reutilizam o hook de NPC/caça.
- **Venda:** T32 (`CONTRABANDO`) cria a capacidade de efeito de venda; T33 (`COMISSARIO_DE_BORDO`), T34 (`MOTIM`), T50 (`CONTRATADOR_DE_NAVIO`) e T51 (`O_PERITO`) dependem dela.
- **Testes fora de combate:** T27 (`ACABAR_COM_O_RUM`) deve entrar antes de T32, T34 e das missões que introduzem testes de Influência/Liderança.
- **Porto:** T30 (`TRAIDO`) cria o hook de reação à ação de porto; T31 (`BRINDEM_RAPAZES`) e T46 (`O_PAI_DA_DESCULPA`) reutilizam.
- **Sucessão:** T28 (`SOBREVIVENTE`) antes de T29 (`NAVIO_COM_UMA_HISTORIA`) para compartilhar o fluxo de retorno/sucessão.
- **Carga de missão:** T47 (`CONTRABANDO_DE_ARMAS`) antes de T48 (`CARGA_PRECIOSA`) para compartilhar capacidade/carga especial.
- **Missões de combate de tripulação:** T12/T13 antes de T43 (`FRAUDE_SUJA`), T44 (`COLONOS_EM_PERIGO`) e T45 (`LILLY_LIVRE`).

## 5. Prioridade nominal x ordem real (por que algumas trocas)

| Situação | Tarefas | Motivo |
|---|---|---|
| P0 depois de P1 para não retrabalhar | T11 (`MESTRE_ATIRADOR`), T13 (`MESTRE_DAS_ARMAS`), T15 (`CAPITAO_ATIRADOR`), T26 (`OBSERVADOR`) | Suas imunidades/repetições dependem de T07/T10, T12, T14/T07 e T22/T05/T20. |
| P0 condicionada a decisão editorial | T04 (`CARTA-GLORIA-63`) | O efeito correto está em `confirmacao-pendente`; se for Mestre em velejar, depende de T03. |
| P2 antecipada para criar hook | T27 (`ACABAR_COM_O_RUM`), T30/T31 (porto), T32 (`CONTRABANDO`) | Evita implementar duas vezes o mesmo hook em cartas/missões posteriores. |
| Missões P2 no fim | T35–T51 | Reutilizam hooks de NPC, combate, porto, venda e carga já consolidados; reduzem risco de retrabalho e conflito em `Partida`. |
| Corso agrupado | T38 (hook) -> T39–T41 | As quatro cartas compartilham `CartaCorsaria`; a primeira implementa o hook e as demais só adicionam nação/cobertura. |

## 6. Protocolo de orquestração

### Papéis

- **Orquestrador:** mantém esta ordem, escolhe a próxima tarefa, verifica dependências e portões, delega em contexto novo, revisa o diff, roda/conferem validação e atualiza o status.
- **Executor de subtarefa:** contexto novo, executa **somente** uma tarefa `Tnn`, altera apenas arquivos do escopo, valida e devolve relatório curto.

### Loop

1. **Ler estado:** verificar no orquestrador o próximo `Tnn` com `☐` e confirmar que todas as dependências estão entregues.
2. **Checar portão:** decisões G0 da tarefa registradas? Fundação F0 concluída? Sem isso, não delegar.
3. **Montar subtarefa:** objetivo único, arquivo da carta + `README.md` + trecho relevante do relatório + arquivos de código permitidos.
4. **Delegar em contexto novo:** usar o template da seção 8; não reaproveitar conversa de outra tarefa.
5. **Revisar:** conferir se a regra ficou em estratégia/capacidade (sem `if` de carta em `Partida`), se o estado temporário é limpo e se a visão pública não mudou.
6. **Validar:** rodar comandos da seção 9 e os testes citados no arquivo da carta.
7. **Registrar:** marcar `☐` como concluído em `00-orquestracao.md`, anexar a entrada em `00-memoria.md` (data/arquivos/validação/decisões/pendências, sem apagar histórico) e fazer commit local; se falhar, abrir subtarefa corretiva só com o erro.
8. **Parar e perguntar** nos casos da seção 10.

### Paralelismo

- **Padrão sequencial** para tarefas de cartas: `Partida`, `ContinuacaoDecisao`, registros e telas são pontos de conflito.
- **Paralelo permitido apenas em tarefas de leitura/decisão** (G0, análise de regra) e em subtarefas sem arquivos compartilhados, com o orquestrador consolidando.
- **Não paralelizar** T01/T02, T05–T15, T22–T27, T32–T34 e a onda de missões: todas tocam os mesmos fluxos/arquivos.

### Como iniciar no VS Code — prompt do orquestrador

Abra um chat em **Agent mode** (não use o mesmo chat para as subtarefas) e cole
o prompt abaixo:

```text
Você é o orquestrador do plano em docs/plano/pedencias.
Leia docs/plano/pedencias/00-orquestracao.md, docs/plano/pedencias/00-memoria.md
e docs/plano/pedencias/README.md. Não implemente código nesta conversa.

Execute o plano em subtarefas independentes, uma por vez, cada uma em um
contexto novo (subagente/chat novo), usando o template de prompt da seção 8 de
00-orquestracao.md. Comece pela próxima tarefa Tnn pendente em 00-memoria.md
(hoje T05 — NEBLINA), confirme dependências entregues e portões G0 antes de
delegar, e nunca reaproveite o contexto de outra subtarefa.

Para cada subtarefa concluída, nesta ordem:
1. revisar o diff (apenas arquivos do escopo) e as regras não negociáveis (seção 7);
2. validar com os comandos da seção 9 e com os testes citados na carta da tarefa;
3. marcar ☐ → ✅ na tabela da tarefa em 00-orquestracao.md com a evidência;
4. anexar a entrada em 00-memoria.md ("Registro de execução"), atualizar
   "Estado atual", "Handoff para a próxima subtarefa" e, se houver,
   decisões/G0/bloqueios — sem apagar histórico;
5. fazer commit local incluindo código, testes, 00-orquestracao.md e
   00-memoria.md, com mensagem descritiva ("Tnn: ...") e o trailer
   Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>.

Nunca avance para a próxima tarefa com teste vermelho, dependência pendente ou
pendência G0 em aberto. Se a subtarefa falhar, abra uma subtarefa corretiva só
com o erro e o contexto necessário. Ao concluir cada onda, rode `mvn -B test`
na raiz. Pare e pergunte ao usuário nos casos da seção 10, registrando o
bloqueio em 00-memoria.md.
```

## 7. Regras não negociáveis por tarefa

- Estratégias/capacidades sem estado; estado da partida em `Partida`/estruturas de estado existentes.
- `dominio.efeito.*` não importa `Partida` fora do adaptador de contexto; sem lógica de regra em telas.
- Decisões novas usam `ContinuacaoDecisao` selada e `DecisaoPendente.opcoes`/`dadosSelecionaveis`; sem callbacks novos.
- Visão privada contém só o necessário ao jogador da decisão; visão pública permanece igual entre jogadores.
- Textos/mensagens/eventos/ajuda e nome da carta (não código cru) atualizados.
- Carta consumida/descartada na janela correta; flags/estado temporário limpos ao fim do combate, ataque, turno ou missão.
- Pendência de catálogo não confirmada mantém bloqueio explícito; não inventar regra.

## 8. Template de prompt para o executor

```markdown
# Subtarefa T{NN} — {EFEITO} ({CARTAS})

Você executa somente esta subtarefa, em contexto isolado. Não leia arquivos de outras ondas nem a conversa do orquestrador.

## Ler primeiro
- docs/plano/pedencias/README.md (Arquitetura transversal)
- docs/plano/pedencias/00-orquestracao.md (seção desta tarefa)
- docs/plano/pedencias/{ARQUIVO_DA_CARTA}
- docs/relatorio-cartas-efeitos-nao-implementados.md (somente a linha/seção da carta)
- Código: {LISTA_DE_ARQUIVOS}

## Objetivo
{OBJETIVO_DA_TAREFA}

## Escopo e restrições
- Alterar somente: {ARQUIVOS_PERMITIDOS}
- Fora de escopo: {ARQUIVOS_PROIBIDOS}
- Seguir {REGRAS_NAO_NEGOCIAVEIS}; sem mudar comportamento observável fora do efeito da carta.
- Resolver pendências G0 listadas para a tarefa antes de codificar; se faltar decisão, devolver bloqueio.

## Validação
{COMANDOS}
Critério de pronto: {CRITERIOS_DA_CARTA}

## Entrega
1. Resumo do que mudou e por quê.
2. Arquivos alterados/criados e testes adicionados.
3. Comandos executados e resultado.
4. Riscos, pendências ou decisões tomadas.
5. Status sugerido para T{NN} (concluído/bloqueado) e próximo passo.
```

## 9. Validação

| Escopo | Comando |
|---|---|
| Domínio | `mvn -B -pl mermar-core test` |
| Plugin/UI (compila core e rede) | `mvn -B -pl plugin-mermar -am test` |
| Fechamento de onda/fase | `mvn -B test` |

Critérios de pronto globais:

- `☐` da tarefa marcado com evidência; dependências registradas.
- Testes unitários de domínio da carta + testes de projeção/UI quando houver tela.
- Nenhuma flag morta nova; `FronteiraDominioTest`/`FronteiraEfeitoTest` e suítes existentes verdes.
- Texto de resolução/mensagem privada/evento público/ajuda atualizados.
- Pendências de catálogo refletidas no arquivo da carta e no catálogo, quando confirmadas.

## 10. Quando parar e perguntar ao usuário

- Decisão de regra em aberto (G0) que altere texto, custo, alvo, janela ou consequência.
- Necessidade de alterar arquivo/família fora do escopo da tarefa.
- Falha de teste na linha de base ou regressão sem correção clara dentro do escopo.
- Conflito entre duas cartas sobre o mesmo hook/estado (ex.: imunidade e exceção) que exija mudar o contrato.
- Descoberta de que a pendência de catálogo muda a estratégia de várias tarefas (reordenar o backlog antes de seguir).

## 11. Cobertura das tarefas

- **51 tarefas** cobrem **72 cartas** (cópias do mesmo efeito agrupadas; `T38–T41` cobrem as quatro cartas de corso).
- Conferência por família: GLORIA 51 cartas em 32 tarefas (25 efeitos + 7 passivos de especialista, com cópias agrupadas), MISSAO 17 cartas em 17 tarefas (as quatro de corso em T38–T41 reutilizam o mesmo hook), MODIFICACAO 4 cartas em 2 tarefas.
- Prioridades nominais: **P0 = 24**, **P1 = 22**, **P2 = 26**; a ordem real está descrita nas seções 3 e 5.
