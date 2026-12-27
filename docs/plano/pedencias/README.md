# Pendências de cartas — planos de implementação por carta

> Baseado em [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) (246 cartas; **24 N + 48 P = 72 cartas com lacuna**). Cada carta tem seu próprio arquivo de solução, percepção do usuário, telas/menus e plano de implementação.

## Como usar esta pasta
- **Ordem recomendada e protocolo de delegação:** [00-orquestracao.md](./00-orquestracao.md).
- **Memória viva (feito x falta, decisões e handoff):** [00-memoria.md](./00-memoria.md).
- Abra o arquivo da carta que será implementada: ele é autocontido e traz texto, lacuna, solução, telas, fases, testes e checklist.
- Cartas cópias (mesmo código de efeito) têm arquivos próprios e apontam para a carta gêmea; a solução é compartilhada.
- Resolva primeiro as pendências de catálogo marcadas no arquivo quando a regra depender delas (ex.: `teste-gatilho`, `momento-uso`).
- Use `mvn -B -pl mermar-core test` para o domínio e `mvn -B -pl plugin-mermar -am test` para a UI; feche com `mvn -B test` quando a fase estiver completa.
- A seção [Arquitetura transversal](#arquitetura-transversal) lista os pontos comuns de domínio, decisão, projeção, fluxo e UI citados pelos planos.

## Resumo

| Família | N | P | Total com lacuna |
|---|---:|---:|---:|
| GLORIA | 20 | 31 | 51 |
| MISSAO | 0 | 17 | 17 |
| MODIFICACAO | 4 | 0 | 4 |
| **Total** | **24** | **48** | **72** |

## Índice por família, prioridade e situação

### GLORIA

| Carta | Nome | Efeito | Situação | Prioridade | Arquivo |
|---|---|---|---|---|---|
| CARTA-GLORIA-12 | Neblina | `NEBLINA` | N | P0 | [abrir](./carta-gloria-12-neblina.md) |
| CARTA-GLORIA-16 | Presa fácil | `PRESA_FACIL` | N | P0 | [abrir](./carta-gloria-16-presa-facil.md) |
| CARTA-GLORIA-20 | Presa fácil | `PRESA_FACIL` | N | P0 | [abrir](./carta-gloria-20-presa-facil.md) |
| CARTA-GLORIA-36 | Neblina | `NEBLINA` | N | P0 | [abrir](./carta-gloria-36-neblina.md) |
| CARTA-GLORIA-37 | Navio com uma história | `NAVIO_COM_UMA_HISTORIA` | N | P0 | [abrir](./carta-gloria-37-navio-com-uma-historia.md) |
| CARTA-GLORIA-40 | Navio com uma história | `NAVIO_COM_UMA_HISTORIA` | N | P0 | [abrir](./carta-gloria-40-navio-com-uma-historia.md) |
| CARTA-GLORIA-42 | Suborno no mar | `SUBORNO_NO_MAR` | N | P0 | [abrir](./carta-gloria-42-suborno-no-mar.md) |
| CARTA-GLORIA-57 | Médico: Adrien van Obdam | `MEDICO_DO_NAVIO` | N | P0 | [abrir](./carta-gloria-57-medico-adrien-van-obdam.md) |
| CARTA-GLORIA-58 | Mestre em velejar: Floris Maet | `MESTRE_EM_VELEJAR` | N | P0 | [abrir](./carta-gloria-58-mestre-em-velejar-floris-maet.md) |
| CARTA-GLORIA-59 | Mestre em velejar: François de la Charette | `MESTRE_EM_VELEJAR` | N | P0 | [abrir](./carta-gloria-59-mestre-em-velejar-francois-de-la-charette.md) |
| CARTA-GLORIA-60 | Médico: David Byfield | `MEDICO_DO_NAVIO` | N | P0 | [abrir](./carta-gloria-60-medico-david-byfield.md) |
| CARTA-GLORIA-61 | Mestre das armas: Joseph Hays | `MESTRE_DAS_ARMAS` | N | P0 | [abrir](./carta-gloria-61-mestre-das-armas-joseph-hays.md) |
| CARTA-GLORIA-63 | Carpinteiro: Andrew Cobb | `MESTRE_CARPINTEIRO` | N | P0 | [abrir](./carta-gloria-63-carpinteiro-andrew-cobb.md) |
| CARTA-GLORIA-64 | Mestre das armas: Jacques Bonnaire | `MESTRE_DAS_ARMAS` | N | P0 | [abrir](./carta-gloria-64-mestre-das-armas-jacques-bonnaire.md) |
| CARTA-GLORIA-65 | Mestre atirador: Ramón de Rojas | `MESTRE_ATIRADOR` | N | P0 | [abrir](./carta-gloria-65-mestre-atirador-ramon-de-rojas.md) |
| CARTA-GLORIA-66 | Mestre atirador: Jacob Rapenburgh | `MESTRE_ATIRADOR` | N | P0 | [abrir](./carta-gloria-66-mestre-atirador-jacob-rapenburgh.md) |
| CARTA-GLORIA-67 | Observador: Kofi Brunsveldt | `OBSERVADOR` | N | P0 | [abrir](./carta-gloria-67-observador-kofi-brunsveldt.md) |
| CARTA-GLORIA-68 | Observador: Julien Dubois | `OBSERVADOR` | N | P0 | [abrir](./carta-gloria-68-observador-julien-dubois.md) |
| CARTA-GLORIA-69 | Capitão atirador: Raúl de Torres | `CAPITAO_ATIRADOR` | N | P0 | [abrir](./carta-gloria-69-capitao-atirador-raul-de-torres.md) |
| CARTA-GLORIA-70 | Capitão atirador: John Mitchell | `CAPITAO_ATIRADOR` | N | P0 | [abrir](./carta-gloria-70-capitao-atirador-john-mitchell.md) |
| CARTA-GLORIA-02 | Sobrevivente | `SOBREVIVENTE` | P | P1 | [abrir](./carta-gloria-02-sobrevivente.md) |
| CARTA-GLORIA-06 | Exploração hábil | `EXPLORACAO_HABIL` | P | P1 | [abrir](./carta-gloria-06-exploracao-habil.md) |
| CARTA-GLORIA-13 | Escolta | `ESCOLTA` | P | P1 | [abrir](./carta-gloria-13-escolta.md) |
| CARTA-GLORIA-17 | Rerrolar combate de tripulação | `RERROLAR_COMBATE_DE_TRIPULACAO` | P | P1 | [abrir](./carta-gloria-17-rerrolar-combate-de-tripulacao.md) |
| CARTA-GLORIA-18 | Rerrolar combate de tripulação | `RERROLAR_COMBATE_DE_TRIPULACAO` | P | P1 | [abrir](./carta-gloria-18-rerrolar-combate-de-tripulacao.md) |
| CARTA-GLORIA-19 | Escolta | `ESCOLTA` | P | P1 | [abrir](./carta-gloria-19-escolta.md) |
| CARTA-GLORIA-21 | Rerrolar combate de tripulação | `RERROLAR_COMBATE_DE_TRIPULACAO` | P | P1 | [abrir](./carta-gloria-21-rerrolar-combate-de-tripulacao.md) |
| CARTA-GLORIA-27 | Rerrolar canhão | `RERROLAR_CANHAO` | P | P1 | [abrir](./carta-gloria-27-rerrolar-canhao.md) |
| CARTA-GLORIA-28 | Recarga rápida | `RECARGA_RAPIDA` | P / D | P1 | [abrir](./carta-gloria-28-recarga-rapida.md) |
| CARTA-GLORIA-30 | Recarga rápida | `RECARGA_RAPIDA` | P / D | P1 | [abrir](./carta-gloria-30-recarga-rapida.md) |
| CARTA-GLORIA-31 | Tiro frouxo | `TIRO_FROUXO` | P | P1 | [abrir](./carta-gloria-31-tiro-frouxo.md) |
| CARTA-GLORIA-32 | Evitar abordagem | `EVITAR_ABORDAGEM` | P | P1 | [abrir](./carta-gloria-32-evitar-abordagem.md) |
| CARTA-GLORIA-33 | Rerrolar canhão | `RERROLAR_CANHAO` | P | P1 | [abrir](./carta-gloria-33-rerrolar-canhao.md) |
| CARTA-GLORIA-34 | Rajada de vento | `RAJADA_DE_VENTO` | P | P1 | [abrir](./carta-gloria-34-rajada-de-vento.md) |
| CARTA-GLORIA-35 | Rerrolar canhão | `RERROLAR_CANHAO` | P | P1 | [abrir](./carta-gloria-35-rerrolar-canhao.md) |
| CARTA-GLORIA-39 | Vítima de influência | `VITIMA_DE_INFLUENCIA` | P | P1 | [abrir](./carta-gloria-39-vitima-de-influencia.md) |
| CARTA-GLORIA-41 | Diário do capitão | `DIARIO_DO_CAPITAO` | P | P1 | [abrir](./carta-gloria-41-diario-do-capitao.md) |
| CARTA-GLORIA-43 | Grande escapada | `GRANDE_ESCAPADA` | P | P1 | [abrir](./carta-gloria-43-grande-escapada.md) |
| CARTA-GLORIA-44 | Acabar com o rum | `ACABAR_COM_O_RUM` | P | P1 | [abrir](./carta-gloria-44-acabar-com-o-rum.md) |
| CARTA-GLORIA-45 | Diário do capitão | `DIARIO_DO_CAPITAO` | P | P1 | [abrir](./carta-gloria-45-diario-do-capitao.md) |
| CARTA-GLORIA-47 | Exploração hábil | `EXPLORACAO_HABIL` | P | P1 | [abrir](./carta-gloria-47-exploracao-habil.md) |
| CARTA-GLORIA-52 | Ele foi por ali | `ELE_FOI_POR_ALI` | P | P1 | [abrir](./carta-gloria-52-ele-foi-por-ali.md) |
| CARTA-GLORIA-04 | Contrabando | `CONTRABANDO` | P / D | P2 | [abrir](./carta-gloria-04-contrabando.md) |
| CARTA-GLORIA-05 | Motim | `MOTIM` | P / D | P2 | [abrir](./carta-gloria-05-motim.md) |
| CARTA-GLORIA-09 | Motim | `MOTIM` | P / D | P2 | [abrir](./carta-gloria-09-motim.md) |
| CARTA-GLORIA-11 | Traído | `TRAIDO` | P | P2 | [abrir](./carta-gloria-11-traido.md) |
| CARTA-GLORIA-15 | Brindem rapazes | `BRINDEM_RAPAZES` | P | P2 | [abrir](./carta-gloria-15-brindem-rapazes.md) |
| CARTA-GLORIA-46 | Salve o que puder | `SALVE_O_QUE_PUDER` | P | P2 | [abrir](./carta-gloria-46-salve-o-que-puder.md) |
| CARTA-GLORIA-49 | Interrogar | `INTERROGAR` | P | P2 | [abrir](./carta-gloria-49-interrogar.md) |
| CARTA-GLORIA-55 | Comissário: Luis Moreno | `COMISSARIO_DE_BORDO` | P | P2 | [abrir](./carta-gloria-55-comissario-luis-moreno.md) |
| CARTA-GLORIA-56 | Comissário: Adrien van Obdam | `COMISSARIO_DE_BORDO` | P | P2 | [abrir](./carta-gloria-56-comissario-adrien-van-obdam.md) |

### MISSAO

| Carta | Nome | Efeito | Situação | Prioridade | Arquivo |
|---|---|---|---|---|---|
| CARTA-MISSAO-01 | Caçado | `CACADO` | P | P2 | [abrir](./carta-missao-01-cacado.md) |
| CARTA-MISSAO-03 | Carta holandesa de corso | `CARTA_HOLANDESA_DE_CORSO` | P | P2 | [abrir](./carta-missao-03-carta-holandesa-de-corso.md) |
| CARTA-MISSAO-04 | O pai da desculpa | `O_PAI_DA_DESCULPA` | P | P2 | [abrir](./carta-missao-04-o-pai-da-desculpa.md) |
| CARTA-MISSAO-05 | Contrabando de armas | `CONTRABANDO_DE_ARMAS` | P | P2 | [abrir](./carta-missao-05-contrabando-de-armas.md) |
| CARTA-MISSAO-06 | Magia negra | `MAGIA_NEGRA` | P | P2 | [abrir](./carta-missao-06-magia-negra.md) |
| CARTA-MISSAO-07 | Carta francesa de corso | `CARTA_FRANCESA_DE_CORSO` | P | P2 | [abrir](./carta-missao-07-carta-francesa-de-corso.md) |
| CARTA-MISSAO-10 | Reunir poder | `REUNIR_PODER` | P | P2 | [abrir](./carta-missao-10-reunir-poder.md) |
| CARTA-MISSAO-11 | Carta espanhola de corso | `CARTA_ESPANHOLA_DE_CORSO` | P | P2 | [abrir](./carta-missao-11-carta-espanhola-de-corso.md) |
| CARTA-MISSAO-14 | Siga o caminho | `SIGA_O_CAMINHO` | P | P2 | [abrir](./carta-missao-14-siga-o-caminho.md) |
| CARTA-MISSAO-15 | Carta inglesa de corso | `CARTA_INGLESA_DE_CORSO` | P | P2 | [abrir](./carta-missao-15-carta-inglesa-de-corso.md) |
| CARTA-MISSAO-17 | Fraude suja | `FRAUDE_SUJA` | P | P2 | [abrir](./carta-missao-17-fraude-suja.md) |
| CARTA-MISSAO-18 | Colonos em perigo | `COLONOS_EM_PERIGO` | P | P2 | [abrir](./carta-missao-18-colonos-em-perigo.md) |
| CARTA-MISSAO-19 | Carga preciosa | `CARGA_PRECIOSA` | P | P2 | [abrir](./carta-missao-19-carga-preciosa.md) |
| CARTA-MISSAO-20 | Lilly livre | `LILLY_LIVRE` | P | P2 | [abrir](./carta-missao-20-lilly-livre.md) |
| CARTA-MISSAO-21 | Contratador de navio | `CONTRATADOR_DE_NAVIO` | P | P2 | [abrir](./carta-missao-21-contratador-de-navio.md) |
| CARTA-MISSAO-22 | Transporte de prisioneiro | `TRANSPORTE_DE_PRISIONEIRO` | P | P2 | [abrir](./carta-missao-22-transporte-de-prisioneiro.md) |
| CARTA-MISSAO-25 | O perito | `O_PERITO` | P | P2 | [abrir](./carta-missao-25-o-perito.md) |

### MODIFICACAO

| Carta | Nome | Efeito | Situação | Prioridade | Arquivo |
|---|---|---|---|---|---|
| CARTA-MODIFICACAO-13 | Canhões giratórios | `CANHOES_GIRATORIOS` | N | P0 | [abrir](./carta-modificacao-13-canhoes-giratorios.md) |
| CARTA-MODIFICACAO-14 | Canhões giratórios | `CANHOES_GIRATORIOS` | N | P0 | [abrir](./carta-modificacao-14-canhoes-giratorios.md) |
| CARTA-MODIFICACAO-15 | Armas de longo alcance | `ARMAS_DE_LONGO_ALCANCE` | N | P0 | [abrir](./carta-modificacao-15-armas-de-longo-alcance.md) |
| CARTA-MODIFICACAO-16 | Armas de longo alcance | `ARMAS_DE_LONGO_ALCANCE` | N | P0 | [abrir](./carta-modificacao-16-armas-de-longo-alcance.md) |

## Arquitetura transversal
Os planos por carta reutilizam os mesmos pontos de extensão. Ao implementar uma carta, prefira criar capacidade/estratégia nova em vez de adicionar `if` de carta em `Partida`.

### Domínio

| Ponto | Papel nos planos |
|---|---|
| `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/RegistroEfeitos.java` | Registro das estratégias GLORIA/MISSAO/EVENTO/RUMOR; ponto de descoberta das capacidades (`EfeitoCombate`, `EfeitoAtaqueMercante`, novas capacidades). |
| `dominio/efeito/gloria/EfeitoGloria.java` + `ContextoEfeitoGloria.java` | Contrato/serviços de leitura e mutação para estratégias de glória; ampliar com operações necessárias (NPC, venda, sucessão etc.) via `ContextoEfeitoPartida`. |
| `dominio/efeito/EfeitoCombate.java`, `EfeitoAtaqueMercante.java` | Capacidades passivas em combate/ataque mercante; novas capacidades (início de combate, mitigação, reação a impacto, rerrolagem de tripulação etc.) devem nascer aqui. |
| `dominio/efeito/EfeitoMissao.java` + `ContextoEfeitoMissao.java` | Hooks do ciclo de vida da missão (reivindicar, progresso, conclusão, venda, rastreio, ataque mercante). |
| `dominio/efeito/especialista/RegistroEspecialistas.java` | Registro dos passivos de especialista; as capacidades são consultadas por `capacidade(tipo, Classe.class)`. |
| `dominio/efeito/modificacao/RegistroModificacoes.java` | Registro das estratégias de modificação; `CANHOES_GIRATORIOS` e `ARMAS_DE_LONGO_ALCANCE` estão ausentes hoje. |
| `dominio/Partida.java` | Raiz do agregado: orquestra gatilhos, validações, decisões e efeitos colaterais; não deve ganhar regra de carta fora das estratégias/adaptadores. |
| `dominio/estado/EfeitosPersistentes.java` | Flags/estados por jogador; `exploracaoHabilAtiva`, `neblinaCombateAtiva` e `navioComHistoriaAtivo` são escritas sem leitor e devem virar estado real ou ser removidas. |
| `dominio/decisao/ContinuacaoDecisao.java` | Interface selada das continuações tipadas; cada nova decisão cria uma variante imutável (sem callback). |
| `dominio/combate/*` e `dominio/testes/*` | Máquinas de combate naval/tripulação e rolagens; é onde entram passos de decisão de glória/especialista/modificação. |

### Aplicação, projeção e fluxo

| Ponto | Papel nos planos |
|---|---|
| `aplicacao/CodecComandoJogo.java`, `IntencaoJogo.java`, `dominio/comando/ComandoJogo.java` | Comandos tipados (`UsarCartaGloria`, `ResolverDecisao` com `dadosSelecionados`, novos comandos quando necessários). |
| `apresentacao/evento/EventoJogo.java`, `apresentacao/controlador/ControladorTurnoAcoes.java` | Eventos da UI e encaminhamento para a fachada/caso de uso. |
| `aplicacao/projecao/ProjecaoVisaoPrivada.java`, `ProjecaoVisaoPublica.java`, `ProjecaoVisaoPreparacao.java` | Estado privado/público exposto (decisão pendente, cartas, especialistas, modificações, missão ativa). |
| `aplicacao/fluxo/VisaoFluxo.java`, `CoordenadorFluxoJogo.java`, `EtapaFluxo.java`, `EfeitoFluxo.java`, `ContextoTelasFluxo.java`, `AdaptadorVisaoFluxo.java` | Quando abrir/atualizar/fechar telas dedicadas; novas etapas só se a tela não couber nas existentes. |

### Interface (`plugin-mermar`)

| Tela | Uso nos planos |
|---|---|
| `TelaCombate.java` | Combate naval/tripulação: decisões de cartas, seleção de dados, resultado pós-batalha, aliados e modificações. |
| `TelaAtaqueMercante.java` | Ataque mercante: janela `MERCANTE_GLORIA_ICONES`, seleção de dados de Navegação, resumo de dano/prescrição. |
| `TelaResolucaoGloria.java` | Resolução/uso de carta de glória com opções e dados selecionáveis (pode ser estendida para decisões reativas). |
| `TelaResolucaoMissao.java`, `TelaRelatorioMissao.java` | Relatório/sequência de testes e efeitos ativos de missão. |
| `TelaVendaMercadoria.java`, `TelaCompraMercadoria.java`, `PainelAcaoPortoModal.java`, `DialogoAcaoPorto.java` | Venda, porão, ações de porto e gatilhos de missão/carta no porto. |
| `CartasJogadorPanel.java`, `CartasCatalogoPanel.java`, `AcoesPanel.java`, `MenuAcoesFlutuante.java`, `TabuleiroPanel.java` | Inventário/cartão de especialista/modificação, submenus, tabuleiro e foco/hover. |
| `AjudaContextual.java` | Texto de ajuda por tela/tópico e motivos de indisponibilidade. |
| `MermarTelaController.java` | Abertura/fechamento das telas dedicadas, envio de eventos e integração com o fluxo. |

### Componentes de UI compartilhados propostos

| Componente | Finalidade |
|---|---|
| `DialogoDecisaoGloria` (JDialog modal) | Diálogo genérico para decisões reativas de cartas/especialistas fora das telas dedicadas (ex.: pós-Rastrear, pós-venda, saída de porto), com opções e seleção de dados vinda de `decisaoPendente`. |
| `DialogoEscolhaNpc` | Seleção de NPC/jogador e de zona adjacente (Diário do capitão, Ele foi por ali, Escolta, Vítima de influência). |
| `TelaResultadoPosBatalha` (ou extensão dos resultados existentes) | Exibe testes/recuperações pós-batalha de especialistas e opções de cartas (Salve o que puder, Interrogar, Médico, Mestre em velejar etc.). |
| Extensão de `TelaResolucaoGloria` | Suporte a `dadosSelecionaveis` e decisões `GLORIA_EFEITO_*` mais ricas, reutilizado por várias cartas. |

### Ordem sugerida (backlog)

1. **P0 — efeitos inertes/ausentes:** modificações 13–16; passivos de especialistas 57–61 e 64–70; carta 63 (decisão de catálogo); GLORIA 12/36, 37/40, 16/20, 42.
2. **P1 — núcleo do efeito não aplicado:** 13/19, 32, 34, 17/18/21, 31, 27/33/35, 28/30, 43, 52, 44, 41/45, 39, 02, 06/47.
3. **P2 — divergências e cláusulas:** 05/09, 04, 11, 15, 46, 49, comissários 55/56 e as 17 cartas de MISSÃO.
4. **Fechamento:** confirmar pendências de catálogo, remover flags mortas de `EfeitosPersistentes`, rodar `mvn -B test` e revisar ajuda/documentação.

### Definição de pronto (por carta)

- Regra isolada em estratégia/capacidade registrada, com estado apenas onde o agregado já guarda estado; `Partida` só orquestra.
- Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda; sem callbacks novos.
- `VisaoPrivada` expõe somente o necessário ao jogador da decisão; visão pública permanece igual entre jogadores.
- UI alterada/criada, ajuda contextual e nomes de carta exibidos (nunca código cru quando houver nome).
- Testes de domínio + projeção/UI onde houver tela; suíte direcionada e completa verdes.
