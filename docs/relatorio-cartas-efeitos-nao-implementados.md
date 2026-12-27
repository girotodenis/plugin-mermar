# Relatório de cartas com efeitos não implementados ou aplicação incompleta

- **Projeto:** `plugin-mermar` (Merchants & Marauders)
- **Data:** 2026-12-27
- **Base:** commit `c364232` (`v0.0.12: ajusta layout e registro da tela de combate naval`)
- **Escopo:** todas as 246 cartas do catálogo oficial em `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`, nas 7 famílias (`EVENTO`, `GLORIA`, `MISSAO`, `RUMOR`, `CARGA`, `MODIFICACAO`, `ARMA_ESPECIAL`).
- **Natureza:** relatório somente leitura; **nenhum código de produção ou teste foi alterado**.
- **Planos de implementação por carta:** [docs/plano/pedencias/README.md](plano/pedencias/README.md) (um arquivo `.md` para cada uma das 72 cartas com lacuna).

## 1. Resumo executivo

O catálogo tem **246 cartas**. Deste total, **24 cartas** estão sem efeito implementado/sem aplicação efetiva (`N`) e **48 cartas** têm aplicação parcial ou divergente do texto (`P`). As demais **174 cartas** não apresentam lacuna de efeito identificada no código atual (algumas ainda mantêm apenas pendências de confirmação de metadados no catálogo; ver Apêndice A).

| Família | Total | N (não implementado / sem aplicação) | P (parcial / divergente) | OK | Observação |
|---|---:|---:|---:|---:|---|
| GLORIA | 70 | 20 | 31 | 19 | Maior concentração de lacunas; 16 cartas de especialista, sendo 13 sem passivo. |
| MISSAO | 25 | 0 | 17 | 8 | Todas as 25 têm efeito base; 17 têm cláusulas do texto não aplicadas. |
| MODIFICACAO | 16 | 4 | 0 | 12 | 4 cartas (2 tipos) sem regra de combate. |
| EVENTO | 34 | 0 | 0 | 34 | 8 códigos de evento e 18 NPCs implementados. |
| RUMOR | 25 | 0 | 0 | 25 | 24 códigos registrados; cartas 19 e 25 têm fluxo especial implementado. |
| CARGA | 64 | 0 | 0 | 64 | Efeitos data-driven aplicados no ataque mercante. |
| ARMA_ESPECIAL | 12 | 0 | 0 | 12 | 3 tipos implementados em combate naval e ataque mercante. |
| **Total** | **246** | **24** | **48** | **174** | **72 cartas com lacuna identificada.** |

### 1.1 Legenda de classificação

- **N — Não implementado / sem aplicação efetiva:** não existe estratégia registrada/consumida, ou a estratégia existe mas apenas devolve flags/rolagens sem alterar estado nem produzir o resultado do texto.
- **P — Parcial / divergente (`P / D` quando há divergência explícita):** parte do efeito funciona, mas um trecho relevante do texto (gatilho, escolha, alvo, janela de uso, combate, ataque mercante, valor etc.) não é aplicado ou difere do texto.
- **OK:** o efeito descrito para o modelo atual está aplicado no fluxo correspondente. Pendências de confirmação de catálogo (`confirmacao-pendente`) são registradas no Apêndice A e não são contadas como lacuna de efeito.
- *Importante:* `efeito-resolvido=false` no XML é um marcador de conferência editorial e não significa, por si só, que o efeito esteja ausente no código (é o caso de todas as cartas CARGA, por exemplo).

### 1.2 Metodologia

1. Comparação mecânica entre os códigos do catálogo (`cartas.xml`) e os registros/dispatchers de produção (`RegistroEfeitos`, `RegistroModificacoes`, `RegistroEspecialistas`, `RegistroNpcs`) e os `switch`/pontos inline de `Partida`.
2. Leitura das estratégias em `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/` (`gloria`, `missao`, `evento`, `rumor`, `modificacao`, `especialista`, `npc`) e consulta ao estado persistente (`EfeitosPersistentes`).
3. Uso do inventário de efeitos (`docs/plano/efeitos/inventario-efeitos.md`) e da memória de execução (`docs/plano/efeitos/memoria.md`) como áudito de base, com reverificação no código da base atual.
4. Testes existentes como caracterização do comportamento atual (Apêndice B); nenhum teste foi alterado.

### 1.3 Prioridades sugeridas de implementação

- **P0 — Efeito inexistente ou inerte:** modificações `CANHOES_GIRATORIOS` (13, 14) e `ARMAS_DE_LONGO_ALCANCE` (15, 16); passivos dos especialistas 57–61 e 64–70; card 63; GLORIA `NEBLINA` (12, 36), `NAVIO_COM_UMA_HISTORIA` (37, 40), `PRESA_FACIL` (16, 20), `SUBORNO_NO_MAR` (42).
- **P1 — Núcleo do efeito não aplicado:** `ESCOLTA` (13, 19), `EVITAR_ABORDAGEM` (32), `RAJADA_DE_VENTO` (34), `RERROLAR_COMBATE_DE_TRIPULACAO` (17, 18, 21), `TIRO_FROUXO` (31), `RERROLAR_CANHAO` (27, 33, 35), `RECARGA_RAPIDA` (28, 30), `GRANDE_ESCAPADA` (43), `ELE_FOI_POR_ALI` (52), `ACABAR_COM_O_RUM` (44), `DIARIO_DO_CAPITAO` (41, 45), `VITIMA_DE_INFLUENCIA` (39), `SOBREVIVENTE` (2).
- **P2 — Divergências/limites:** `MOTIM` (5, 9), `CONTRABANDO` (4), `TRAIDO` (11), `BRINDEM_RAPAZES` (15), `SALVE_O_QUE_PUDER` (46), `INTERROGAR` (49), comissários 55–56 e cláusulas extras de 17 missões.

---

## 2. Família GLORIA (70 cartas)

**Contagem:** 20 N, 31 P e 19 OK. As cartas de especialista (55–70) são tratadas na seção 2.2.

### 2.1 Cartas de efeito (CARTA-GLORIA-01..54)

#### N — sem aplicação efetiva (7 cartas)

| Cartas | Código | Comportamento atual | Lacuna (texto não aplicado) | Evidência |
|---|---|---|---|---|
| CARTA-GLORIA-12, CARTA-GLORIA-36 — Neblina | `NEBLINA` | `Neblina.java` marca o jogador na flag `neblinaCombateAtiva` (sem leitor) e devolve `neblinaAtiva=true` com o contexto. Nenhum estado de combate/ataque é alterado. | Escolher uma ação de combate na primeira rodada para impedir o uso de armas de longo alcance contra o jogador; no ataque mercante, ignorar um ícone escolhido. | `Neblina.java`; `EfeitosPersistentes.ativarNeblina` (sem consulta); `Partida` sem consumidor; estratégia não implementa `EfeitoAtaqueMercante`. |
| CARTA-GLORIA-37, CARTA-GLORIA-40 — Navio com uma história | `NAVIO_COM_UMA_HISTORIA` | `NavioComUmaHistoria.java` marca `navioComHistoriaAtivo` (sem leitor) e devolve `navioPreservado` com o tipo do navio atual. | Permitir que o novo capitão inicie com a embarcação perdida em combate de tripulação sem reivindicação do adversário, mantendo o dano e recuperando a tripulação; porto inicial e descarte da carta pendentes. | `NavioComUmaHistoria.java`; `EfeitosPersistentes.ativarNavioComHistoria` (sem consulta); `Partida.processarMorteJogador` sem uso da flag. |
| CARTA-GLORIA-16, CARTA-GLORIA-20 — Presa fácil | `PRESA_FACIL` | `PresaFacil.java` rola `min(5, recompensas)` dados e devolve `dadosRolados`, `sucessos` e `impactosIgnorados`; não altera estado. | Ignorar um ícone de impacto por sucesso no ataque mercante; a estratégia não implementa `EfeitoAtaqueMercante` e não há janela inline para o código. | `PresaFacil.java`; `Partida` sem ponto inline para `PRESA_FACIL`; sem consumidor de `impactosIgnorados`. |
| CARTA-GLORIA-42 — Suborno no mar | `SUBORNO_NO_MAR` | `SubornoNoMar.java` exige e debita 5 ouros e devolve `batalhaEvitada=true`; nenhum consumidor lê esse campo. | Evitar de fato a batalha contra NPC; não há gatilho/janela de decisão antes do combate que consome o suborno. | `SubornoNoMar.java`; `Partida` sem consumidor de `batalhaEvitada`; flag não persiste em estado. |

#### P — aplicação parcial ou divergente (29 cartas)

| Cartas | Código | Status | Comportamento atual | Lacuna (texto não aplicado) | Evidência |
|---|---|---|---|---|---|
| CARTA-GLORIA-02 — Sobrevivente | `SOBREVIVENTE` | P | `Sobrevivente.java` registra a proteção; `Partida.processarMorteJogador` consome a proteção e conserva o capitão com tripulação mínima 1. | Retomar no próximo turno com escuna/caravela no porto de origem após a morte; bens do navio perdido permanecem pendentes. | `Sobrevivente.java`; `Partida.processarMorteJogador`; pendência `bens-navio-perdido`. |
| CARTA-GLORIA-04 — Contrabando | `CONTRABANDO` | P / D | Teste de Influência grava `bonusContrabandoPorJogador`, consumido na próxima venda (`+2 × sucessos × cargas vendidas`); falha descarta carga aleatória imediatamente. | O texto dispara o teste ao vender mercadorias (não pelo uso antecipado da carta) e a perda da carga ocorre na falha da venda; momento da perda/venda na falha pendentes. | `Contrabando.java`; `Partida.executarVendaPorto`; pendência `momento-perda,venda-na-falha`. |
| CARTA-GLORIA-05, CARTA-GLORIA-09 — Motim | `MOTIM` | P / D | Teste de Liderança imediato: sucesso nada; falha com >= 10 ouros paga 10; falha com < 10 mata o capitão. | Gatilho "após receber ao menos 12 ouros por venda ou ataque mercante" e escolha "pagar 5 ouros ou testar Liderança"; valor implementado difere (10 em vez de 5). | `Motim.java`; testes de caracterização em `GloriaCartasTest`; pendência `limiar,impossibilidade-pagamento`. |
| CARTA-GLORIA-06, CARTA-GLORIA-47 — Exploração hábil | `EXPLORACAO_HABIL` | P | Marca `exploracaoHabilAtiva` (sem leitor) e executa um novo teste de Rastrear, convertendo falha em sucesso via `forcarSucessoUltimoTeste`. | Comportamento reativo "depois de falhar em um teste de Rastrear, considerar um sucesso" não é conectado ao fluxo normal de Rastrear; a flag não é consumida. | `ExploracaoHabil.java`; `EfeitosPersistentes.ativarExploracaoHabil` (sem consulta); `Partida.executarRastreio` sem uso do código. |
| CARTA-GLORIA-11 — Traído | `TRAIDO` | P | Exige capitão pirata; teste de Liderança; falha com >= 5 ouros paga 5, sem 5 encerra o turno do jogador. | Gatilho "após jogador pirata escolher ação de porto"; escolha explícita entre pagar 5 e continuar ou tentar escapar pelo restante do turno; pendências `sem-ouro,atividades-pendentes`. | `Traido.java`; sem gatilho em `executarAcaoPorto`; pendência no catálogo. |
| CARTA-GLORIA-13, CARTA-GLORIA-19 — Escolta | `ESCOLTA` | P | Exige não pirata, 5 ouros e um NPC naval; paga 5 e move o primeiro navio naval para a zona do jogador. | Usar o navio naval para lutar pelo jogador contra outro capitão ou evitar batalha contra NPC pirata; controle/resultados/saque/significado de "ocupado" pendentes. | `Escolta.java`; pendência `controle-naval,resultados,saque,significado-ocupado`. |
| CARTA-GLORIA-15 — Brindem rapazes | `BRINDEM_RAPAZES` | P | Escolhe o primeiro outro jogador, testa Liderança; em falha zera a tripulação do alvo e descarta uma carta de glória aleatória. | Escolha do alvo e gatilho "jogador que acabou de selecionar ação de porto" não são verificados; alvo é automático. | `BrindemRapazes.java`; helper `GloriaApoio.outroJogador`. |
| CARTA-GLORIA-17, CARTA-GLORIA-18, CARTA-GLORIA-21 — Rerrolar combate de tripulação | `RERROLAR_COMBATE_DE_TRIPULACAO` | P | Executa um novo teste completo de Liderança (`CARTA_GLORIA`) e devolve o teste; não seleciona dados nem altera teste existente. | Repetir qualquer quantidade de dados de Liderança próprios ou do oponente em combate de tripulação; no ataque mercante, cancelar impacto na própria tripulação (não implementa `EfeitoAtaqueMercante`; sem janela inline). | `RerrolarCombateDeTripulacao.java`; `Partida` sem janela inline do código; pendência `um-ou-todos-impactos-tripulacao`. |
| CARTA-GLORIA-27, CARTA-GLORIA-33, CARTA-GLORIA-35 — Rerrolar canhão | `RERROLAR_CANHAO` | P | No combate naval, janela inline permite repetir o teste inteiro de Navegação quando a ação é ATIRAR; no ataque mercante, a janela de ícones cancela um impacto. | O texto permite repetir o próprio teste ou obrigar o oponente a repeti-lo ao atirar; obrigar o oponente não é implementado; o ataque mercante só oferece cancelamento de ícone (não repetição de dados). | `RerrolarCanhao.java`; `Partida.processarGloriaNavegacaoNaval`; `abrirJanelaGloriaIconesMercante`. |
| CARTA-GLORIA-28, CARTA-GLORIA-30 — Recarga rápida | `RECARGA_RAPIDA` | P / D | Rola `max(1, min(5, impactos))` dados e aplica os sucessos diretamente como dano em CASCO do oponente; sem combate apenas devolve a rolagem. | Gerar novo impacto com nova localização (e não dano direto em CASCO); considerar canhões giratórios; limites/encadeamento pendentes; no ataque mercante não há aplicação. | `RecargaRapida.java`; pendência `limites,encadeamento`. |
| CARTA-GLORIA-31 — Tiro frouxo | `TIRO_FROUXO` | P | Cancela o primeiro `ImpactoPendente` do jogador no combate naval; na janela de ícones do ataque mercante cancela o ícone escolhido. | Aplicar o impacto cancelado ao atacante e respeitar a exceção de canhões giratórios; no combate cancela apenas o primeiro impacto. | `TiroFrouxo.java`; `Partida` (cancelamento de impacto pendente e janela de ícones). |
| CARTA-GLORIA-32 — Evitar abordagem | `EVITAR_ABORDAGEM` | P | No dispatcher apenas devolve `abordagemEvitada=true` sem mutar estado; na janela inline do ataque mercante cancela uma fuga pendente. | Cancelar abordagem bem-sucedida do oponente no combate de tripulação (salvo Ganchos), que é o efeito principal da carta. | `EvitarAbordagem.java`; `Partida` sem consumidor de `abordagemEvitada`; `EfeitoAtaqueMercante` tipo FUGA. |
| CARTA-GLORIA-34 — Rajada de vento | `RAJADA_DE_VENTO` | P | No dispatcher apenas devolve `sucessoAdicionado=1` e `sucessoRemovidoOponente=false`; na janela inline do ataque mercante cancela uma fuga pendente. | Após disputa de Navegação em que alguém fugiu, adicionar um sucesso próprio ou remover um do oponente; não há consumidor dos campos no combate naval. | `RajadaDeVento.java`; `Partida` sem consumidor de `sucessoAdicionado`; `EfeitoAtaqueMercante` tipo FUGA. |
| CARTA-GLORIA-39 — Vítima de influência | `VITIMA_DE_INFLUENCIA` | P | Adiciona 1 recompensa a um outro jogador no mar; nação = primeira recompensa do alvo, senão nação do porto do usuário, senão INGLATERRA; alvo é o primeiro outro jogador no mar. | Gatilho "após outro jogador derrotar navio naval ou concluir ataque mercante"; associação da recompensa à embarcação derrotada e escolha de alvo não são modeladas. | `VitimaDeInfluencia.java`; sem gatilho em derrota de NPC/ataque mercante. |
| CARTA-GLORIA-41, CARTA-GLORIA-45 — Diário do capitão | `DIARIO_DO_CAPITAO` | P | Move o primeiro NPC naval encontrado para a primeira zona adjacente; não escolhe o navio mais próximo nem a direção. | Regra do texto: após ataque mercante ou batalha de abordagem, mover o navio naval mais próximo uma zona na direção escolhida; janela "pode ser usada ao ser recebida" não existe. | `DiarioDoCapitao.java`; `Partida` sem janela de uso ao receber; sem gatilho pós-batalha. |
| CARTA-GLORIA-43 — Grande escapada | `GRANDE_ESCAPADA` | P | Com ataque mercante ativo, descarta as cartas do ataque e encerra o ataque; sem ataque, devolve apenas `fuga=true`. | Ao ser encontrado por Rastrear, fugir antes do combate; o campo `fuga` não tem consumidor no fluxo de Rastrear/combate. | `GrandeEscapada.java`; `Partida` sem consumidor de `fuga`; pendência `recompensa,efeitos-ja-disparados`. |
| CARTA-GLORIA-44 — Acabar com o rum | `ACABAR_COM_O_RUM` | P | Sempre executa teste de Influência (converte falha em sucesso); se houver carga RUM, descarta-a para manter a carta na mão. | Aceitar também falha em teste de Liderança; comportamento reativo "após falhar em teste fora de combate" não é conectado aos testes de Liderança/Influência existentes. | `AcabarComORum.java`; sem ponto reativo em testes fora de combate; implementa apenas Influência. |
| CARTA-GLORIA-46 — Salve o que puder | `SALVE_O_QUE_PUDER` | P | Repara até 3 pontos de dano via `repararDanosJogador` (ordem CASCO, CARGA, MASTROS, CANHOES, TRIPULACAO). | Gatilho "imediatamente após vencer batalha naval ou ataque mercante" e janela "pode ser usada ao ser adquirida" não são modelados; o efeito de reparo em si funciona. | `SalveOQuePuder.java`; `Partida` sem janela específica de uso após vitória/ao receber. |
| CARTA-GLORIA-49 — Interrogar | `INTERROGAR` | P | Compra uma carta de rumor e, se já houver rumor secreto, abre escolha entre atual e novo (descarta o não escolhido). | Gatilho "após vencer combate de tripulação ou ataque mercante" e janela "pode ser usada ao ser adquirida" não são modelados; o efeito de compra/escolha funciona. | `Interrogar.java`; `Partida` sem janela específica pós-vitória/ao receber. |
| CARTA-GLORIA-52 — Ele foi por ali | `ELE_FOI_POR_ALI` | P | Move o primeiro NPC encontrado (qualquer categoria) para a primeira zona adjacente. | Evitar a batalha após encontrar um NPC e, opcionalmente, mover esse NPC a uma zona adjacente; alvo/direção automáticos e sem vínculo com o encontro. | `EleFoiPorAli.java`; sem consumidor no fluxo de encontro de NPC. |

### 2.2 Especialistas (CARTA-GLORIA-55..70)

Os 8 tipos de especialista têm recrutamento, posse, transferência por saque/sucessão, exibição em catálogo/JSON e registro em `especialistasPorJogador`. Apenas `MESTRE_CARPINTEIRO` e `COMISSARIO_DE_BORDO` têm estratégia em `RegistroEspecialistas`.

#### N — passivo não implementado / bloqueado (13 cartas)

| Cartas | Tipo | Comportamento atual | Lacuna | Evidência |
|---|---|---|---|---|
| CARTA-GLORIA-57 — Médico: Adrien van Obdam; CARTA-GLORIA-60 — Médico: David Byfield | `MEDICO_DO_NAVIO` | Apenas contratação, posse, saque, sucessão e exibição em catálogo/JSON. | Após batalha (inclusive ataque mercante), testar Liderança e recuperar 1 tripulação por sucesso; imunidade a Praga. | `TipoEspecialista.MEDICO_DO_NAVIO` sem estratégia em `RegistroEspecialistas`. |
| CARTA-GLORIA-58 — Mestre em velejar: Floris Maet; CARTA-GLORIA-59 — Mestre em velejar: François de la Charette | `MESTRE_EM_VELEJAR` | Apenas contratação, posse, saque, sucessão e catálogo/JSON. | Uma vez por batalha (inclusive ataque mercante), repetir qualquer quantidade de dados de um teste de Navegação. | `TipoEspecialista.MESTRE_EM_VELEJAR` sem estratégia em `RegistroEspecialistas`. |
| CARTA-GLORIA-61 — Mestre das armas: Joseph Hays; CARTA-GLORIA-64 — Mestre das armas: Jacques Bonnaire | `MESTRE_DAS_ARMAS` | Apenas contratação, posse, saque, sucessão e catálogo/JSON. | Em combate de tripulação, não poder ser forçado a repetir Liderança e poder repetir um dado próprio em cada rodada. | `TipoEspecialista.MESTRE_DAS_ARMAS` sem estratégia em `RegistroEspecialistas`. |
| CARTA-GLORIA-63 — Carpinteiro: Andrew Cobb | `MESTRE_CARPINTEIRO (Andrew Cobb)` | Contratação funciona; reparo de fim de turno bloqueado: `MestreCarpinteiro` retorna `false` quando a pendência `efeito-impresso-repeticao-navegacao` está presente, e a carta 63 tem essa pendência. | Efeito correto pendente de confirmação no catálogo (texto impresso descreve repetição de dados de Navegação de mestre em velejar). | `MestreCarpinteiro.repararFimDeTurno`; `cartas.xml` carta 63; pendência `efeito-impresso-repeticao-navegacao`. |
| CARTA-GLORIA-65 — Mestre atirador: Ramón de Rojas; CARTA-GLORIA-66 — Mestre atirador: Jacob Rapenburgh | `MESTRE_ATIRADOR` | Apenas contratação, posse, saque, sucessão e catálogo/JSON. | Uma vez por batalha (inclusive ataque mercante), cancelar um impacto nos próprios canhões; imunidade a Rerrolar canhão e Tiro frouxo. | `TipoEspecialista.MESTRE_ATIRADOR` sem estratégia em `RegistroEspecialistas`. |
| CARTA-GLORIA-67 — Observador: Kofi Brunsveldt; CARTA-GLORIA-68 — Observador: Julien Dubois | `OBSERVADOR` | Apenas contratação, posse, saque, sucessão e catálogo/JSON. | Repetir um dado ao Rastrear e ter imunidade a Neblina e Escolta; frequência/alcance da imunidade pendentes. | `TipoEspecialista.OBSERVADOR` sem estratégia em `RegistroEspecialistas`; pendência `frequencia-repeticao,alcance-imunidade`. |
| CARTA-GLORIA-69 — Capitão atirador: Raúl de Torres; CARTA-GLORIA-70 — Capitão atirador: John Mitchell | `CAPITAO_ATIRADOR` | Apenas contratação, posse, saque, sucessão e catálogo/JSON. | Ao acertar com canhões, repetir um dado de localização de impacto; inclui disparos das Puas; pendência `cada-vez-multiplos-impactos`. | `TipoEspecialista.CAPITAO_ATIRADOR` sem estratégia em `RegistroEspecialistas`. |

#### P — passivo parcial (2 cartas)

| Cartas | Tipo | Status | Comportamento atual | Lacuna | Evidência |
|---|---|---|---|---|---|
| CARTA-GLORIA-55 — Comissário: Luis Moreno; CARTA-GLORIA-56 — Comissário: Adrien van Obdam | `COMISSARIO_DE_BORDO` | P | Contratação funciona; imunidade a Malandragem funciona via `ImunidadeMalandragemEspecialista` (o alvo não é elegível). | Receber 2 ouros extras ao vender mercadorias; não há bônus de venda implementado para o comissário. | `ComissarioDeBordo.java`; `Malandragem.protegidoContraMalandragem`; `Partida.executarVendaPorto` sem regra de comissário. |

#### OK — sem lacuna de efeito (19 cartas)

| Carta | Código | Situação |
|---|---|---|
| CARTA-GLORIA-01 — Aprendiz adepto | `APRENDIZ_ADEPTO` | Copia o último uso de glória de outro jogador; rejeita especialista/ele mesmo. Pendência de elegibilidade de efeitos permanentes/custos. |
| CARTA-GLORIA-03 — Acumular em qualquer porto | `ACUMULAR_EM_QUALQUER_PORTO` | Permite enterrar ouro em qualquer porto enquanto em porto; flag consumida no enterro. |
| CARTA-GLORIA-07 — Falsas acusações | `FALSAS_ACUSACOES` | Teste de Influência em porto adiciona 1 recompensa da nação do porto ao primeiro pirata no mar. Pendência de destinatário. |
| CARTA-GLORIA-08 — Tramar | `TRAMAR` | Transfere 1 recompensa para outro jogador no mar; alvo não pirata resiste com Influência. Pendências de ordem/falha. |
| CARTA-GLORIA-10 — O azarado | `O_AZARADO` | Sorteia especialista de outro jogador; alvo testa Liderança e perde o especialista em falha. |
| CARTA-GLORIA-14 — Reparos emergenciais | `REPAROS_EMERGENCIAIS` | Cancela impacto pendente não-TRIPULACAO no combate; no ataque mercante cancela ícone de impacto. |
| CARTA-GLORIA-22 — Perdoar | `PERDOAR` | Paga 3 ouros por nível de recompensa removido; abre escolha de nação quando há várias. |
| CARTA-GLORIA-23 — Malandragem | `MALANDRAGEM` | Rouba 5 ouros em porto; alvos com comissário são imunes; escolha quando há vários alvos. |
| CARTA-GLORIA-24 — Navegar perfeitamente | `NAVEGAR_PERFEITAMENTE` | Teste de Navegação concede ação adicional por sucesso (mínimo 1). |
| CARTA-GLORIA-25 — Navegar perfeitamente | `NAVEGAR_PERFEITAMENTE` | Cópia de Navegar perfeitamente. |
| CARTA-GLORIA-26 — Perdoar | `PERDOAR` | Cópia de Perdoar. |
| CARTA-GLORIA-29 — Rerrolar navegação | `RERROLAR_NAVEGACAO` | Repetição de dados de Navegação no combate naval e no ataque mercante, com seleção de dados e inclusão do oponente. |
| CARTA-GLORIA-38 — Amizade conveniente | `AMIZADE_CONVENIENTE` | Converte falha em sucesso em teste de Influência. |
| CARTA-GLORIA-48 — Novos truques | `NOVOS_TRUQUES` | Embaralha descarte de glória, compra 2 cartas e devolve a própria carta ao baralho. Pendências de descarte/limite. |
| CARTA-GLORIA-50 — Atividade naval | `ATIVIDADE_NAVAL` | Paga 5 ouros e consome 1 ação para mover NPC a zona adjacente; escolha quando há várias opções. Pendência sobre categoria do NPC. |
| CARTA-GLORIA-51 — Atividade naval | `ATIVIDADE_NAVAL` | Cópia de Atividade naval. |
| CARTA-GLORIA-53 — Perdoar | `PERDOAR` | Cópia de Perdoar. |
| CARTA-GLORIA-54 — Rerrolar navegação | `RERROLAR_NAVEGACAO` | Cópia de Rerrolar navegação. |
| CARTA-GLORIA-62 — Carpinteiro: Diego Pérez | `MESTRE_CARPINTEIRO` | Passivo de reparo de 1 impacto ao fim do turno em CASCO/CARGA/MASTROS; carta sem pendência bloqueante. |

---

## 3. Família MISSAO (25 cartas)

**Contagem:** 0 N, 17 P e 8 OK. As 25 cartas têm o efeito base (reivindicação, conclusão, recompensa) implementado; as lacunas abaixo são cláusulas do texto ainda não modeladas.

### 3.1 P — aplicação parcial (17 cartas)

| Carta | Código | Implementado hoje | Lacuna (texto não aplicado) | Evidência / pendência |
|---|---|---|---|---|
| CARTA-MISSAO-01 — Caçado | `CACADO` | Transporte P04→P16, teste de Influência na reivindicação, 15 ouros em P16. | Prioridade de caça pirata e novo NPC pirata na zona (pendência `npc-criado,se-ja-em-jogo,momento-colocacao`). | `Cacado.java`; `Partida.concluirMissaoPorto`/`ouroConclusaoMissao`; pendência no catálogo. |
| CARTA-MISSAO-03 — Carta holandesa de corso | `CARTA_HOLANDESA_DE_CORSO` | Conclui ao derrotar embarcação; +3 ouros em ataque mercante contra outra nação; ganhar recompensa HOLANDA falha a missão. | Navios holandeses ignorarem o jogador enquanto a missão está ativa (pendência `alcance-navios-da-holanda,bonus-com-saque`). | `Partida.nacaoCorsaria`, `resolverAtaqueMercante`, `adicionarRecompensa`, `concluirMissoesPorDerrotaEmbarcacao`. |
| CARTA-MISSAO-04 — O pai da desculpa | `O_PAI_DA_DESCULPA` | Em P12 executa Rastrear e Influência; ambos com sucesso concluem e pagam 10 ouros; falha descarta a missão. | Condição "após terminar a ação de porto", posição resultante e segundo teste na falha (pendência `posicao-resultante,segundo-teste-na-falha`). | `Partida.concluirSequenciaTestes`; pendência no catálogo. |
| CARTA-MISSAO-05 — Contrabando de armas | `CONTRABANDO_DE_ARMAS` | Ação de porto P14→P16; Influência na reivindicação; conclusão paga 5 × capacidade de carga. | Carga de armas ocupando toda a capacidade do navio não é modelada (pendências `destino-missao-armas-na-falha,pagamento-capacidade`). | `Partida.concluirMissaoPorto`/`ouroConclusaoMissao`; sem entidade de carga de armas. |
| CARTA-MISSAO-06 — Magia negra | `MAGIA_NEGRA` | Transporte P02→P05; conclusão em P05 paga 5 ouros, 2 cartas de carga e 1 rumor secreto. | Teste de Liderança em cada zona marítima alcançada e custos/limites de carga-rumor (pendências `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor`). | `Partida.concluirMissaoPorto`; `MagiaNegra.java`; pendências no catálogo. |
| CARTA-MISSAO-07 — Carta francesa de corso | `CARTA_FRANCESA_DE_CORSO` | Conclui ao derrotar embarcação; +3 em ataque mercante contra outra nação; recompensa FRANCA falha a missão. | Navios franceses ignorarem o jogador (pendência `alcance-navios-da-franca,bonus-com-saque`). | `Partida.nacaoCorsaria`, `resolverAtaqueMercante`, `adicionarRecompensa`. |
| CARTA-MISSAO-10 — Reunir poder | `REUNIR_PODER` | Conclui ao derrotar pirata/embarcação pela máquina genérica; sem perícia e sem ouro de missão. | Usar o navio Alerta Pirata no combate e continuar com o próprio navio se ele for derrotado (pendências `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao`). | `Partida.concluirMissoesPorDerrotaEmbarcacao`; `ReunirPoder.java`; pendências no catálogo. |
| CARTA-MISSAO-11 — Carta espanhola de corso | `CARTA_ESPANHOLA_DE_CORSO` | Conclui ao derrotar embarcação; +3 em ataque mercante contra outra nação; recompensa ESPANHA falha a missão. | Navios espanhóis ignorarem o jogador (pendência `alcance-navios-da-espanha,bonus-com-saque`). | `Partida.nacaoCorsaria`, `resolverAtaqueMercante`, `adicionarRecompensa`. |
| CARTA-MISSAO-14 — Siga o caminho | `SIGA_O_CAMINHO` | Rastrear um jogador pirata com sucesso conclui a missão e paga 10 ouros. | O pirata enfrentar o navio naval espanhol se presente (pendências `quem-luta-sem-navio-espanhol,criacao-controle-batalha`). | `Partida.concluirRastreio`; `SigaOCaminho.java`; pendências no catálogo. |
| CARTA-MISSAO-15 — Carta inglesa de corso | `CARTA_INGLESA_DE_CORSO` | Conclui ao derrotar embarcação; +3 em ataque mercante contra outra nação; recompensa INGLATERRA falha a missão. | Navios ingleses ignorarem o jogador (pendência `alcance-navios-da-inglaterra,bonus-com-saque`). | `Partida.nacaoCorsaria`, `resolverAtaqueMercante`, `adicionarRecompensa`. |
| CARTA-MISSAO-17 — Fraude suja | `FRAUDE_SUJA` | Exige 12 ouros na reivindicação, testa Influência; vencer combate de tripulação paga 10 ouros e remove 1 recompensa INGLATERRA. | Os 12 ouros não são debitados, os atributos do adversário não são lidos pelo domínio da missão e empate sem vencedor não é modelado (pendências `pagamento-12-ouros,empate-sem-vencedor`). | `Partida.reivindicarMissaoPorto`, `concluirMissaoPorCombateTripulacao`; pendências no catálogo. |
| CARTA-MISSAO-18 — Colonos em perigo | `COLONOS_EM_PERIGO` | Influência na reivindicação; vencer combate de tripulação conclui e paga 10 ouros. | Regras de sobrevivência e de atividades em Santo Domingo (pendências `combate-sem-vencedor,ordem-atividades-porto`). | `Partida.concluirMissaoPorCombateTripulacao`; pendências no catálogo. |
| CARTA-MISSAO-19 — Carga preciosa | `CARGA_PRECIOSA` | Paga seguro de 15 ouros na reivindicação; conclusão em P14 paga 35 ou em porto francês paga 25 + recompensa INGLATERRA. | Carga de joias e perda de capacidade não são modeladas; momento do seguro pendente (pendências `momento-cobranca-seguro,joias-capacidade-perda`). | `Partida.reivindicarMissaoPorto`, `concluirMissaoPorto`; `TabuleiroPanel` replica exceção do porto francês. |
| CARTA-MISSAO-20 — Lilly livre | `LILLY_LIVRE` | Influência na reivindicação; vencer combate de tripulação conclui e paga 15 ouros. | Rodadas de combate e interrupção/fuga após sobreviver (pendências `rodadas-combate,detalhes-fuga`). | `Partida.concluirMissaoPorCombateTripulacao`; pendências no catálogo. |
| CARTA-MISSAO-21 — Contratador de navio | `CONTRATADOR_DE_NAVIO` | Vender MADEIRA em P03 concede +3 ouros por carta e conclui na primeira venda elegível. | Madeira recomprada e troca de demanda pendentes (pendências `madeira-recomprada,troca-demanda`). | `Partida.executarVendaPorto`; pendências no catálogo. |
| CARTA-MISSAO-22 — Transporte de prisioneiro | `TRANSPORTE_DE_PRISIONEIRO` | Transporte P09→P01; Influência na reivindicação; conclusão em P01 paga 10 ouros. | Alternativa de libertar o prisioneiro após sair do porto e contratá-lo como especialista gerando recompensa inglesa; frequência/duração/proteção/custos pendentes. | `Partida.concluirMissaoPorto`; `TransporteDePrisioneiro.java`; pendências `frequencia-duracao-protecao,custos-limites`. |
| CARTA-MISSAO-25 — O perito | `O_PERITO` | Vender ESPECIARIAS originadas de P12 em P06 substitui o preço por 9 ouros e conclui na primeira venda elegível. | Venda de outras cargas e pontuação de demanda pendentes (pendências `venda-outras-cargas,pontuacao-demanda`). | `Partida.executarVendaPorto`; `OPerito.java`; pendências no catálogo. |

### 3.2 OK — sem lacuna de efeito (8 cartas)

| Carta | Código | Situação |
|---|---|---|
| CARTA-MISSAO-02 — Flora de fauna | `FLORA_DE_FAUNA` | Rastrear em Z14; sucesso conclui e paga 5 × sucessos; falha descarta. |
| CARTA-MISSAO-08 — Data proibida | `DATA_PROIBIDA` | Ataque mercante: suspende recompensa da ação e glória de saque >=12; sucesso conclui com 5 ouros. Pendência `nao-atacar-ou-falha`. |
| CARTA-MISSAO-09 — Mercadores franceses devem morrer | `MERCADORES_FRANCESES_DEVEM_MORRER` | Conta 3 eventos de mercador francês ou jogador francês não pirata derrotado; +5 por evento; conclui ao terceiro. Pendência `sobrevivencia-contagem`. |
| CARTA-MISSAO-12 — Mate a escória pirata | `MATE_A_ESCORIA_PIRATA` | Derrotar pirata jogador/NPC paga 10 ouros adicionais; não dispara "Um empregador desesperado". |
| CARTA-MISSAO-13 — Reunir informação | `REUNIR_INFORMACAO` | Conclusão em P02 paga 10 ouros e 1 rumor secreto; valida limite/baralho. Pendência `limite-rumores`. |
| CARTA-MISSAO-16 — Postos comerciais holandeses | `POSTOS_COMERCIAIS_HOLANDESES` | Estabelece até 4 postos em portos não holandeses distintos por 5 ouros cada; conclusão em P12 com 4 postos paga 20 ouros. |
| CARTA-MISSAO-23 — Escolta real | `ESCOLTA_REAL` | Transporte P11→P02 em até 6 ações por 20 ouros; expiração falha e gera recompensa ESPANHA. |
| CARTA-MISSAO-24 — Intimidar estaleiro | `INTIMIDAR_ESTALEIRO` | Teste de Influência em P16; +1 recompensa ESPANHA e saída do porto; em sucesso, benefício de modificações por 1 ouro. |

---

## 4. Família MODIFICACAO (16 cartas)

**Contagem:** 4 N, 0 P e 12 OK. `RegistroModificacoes` registra 6 dos 8 tipos; os tipos sem estratégia podem ser comprados/possuídos, mas não têm efeito em combate/abordagem.

### 4.1 N — sem efeito implementado (4 cartas)

| Cartas | Código | Comportamento atual | Lacuna | Evidência |
|---|---|---|---|---|
| CARTA-MODIFICACAO-13, CARTA-MODIFICACAO-14 — Canhões giratórios | `CANHOES_GIRATORIOS` | O tipo existe em `TipoModificacao`, pode ser comprado/possuído e aparece no catálogo/JSON, mas não há estratégia em `RegistroModificacoes` nem uso no combate. | Efeito de combate de abordagem: podem causar impacto em tripulação conforme o teste; restrições/exceções pendentes. | `RegistroModificacoes` só registra 6 dos 8 tipos; ausência de referência de combate a `CANHOES_GIRATORIOS`; pendência `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`. |
| CARTA-MODIFICACAO-15, CARTA-MODIFICACAO-16 — Armas de longo alcance | `ARMAS_DE_LONGO_ALCANCE` | O tipo existe em `TipoModificacao`, pode ser comprado/possuído e aparece no catálogo/JSON, mas não há estratégia em `RegistroModificacoes` nem uso no combate. | Disparar antes da primeira rodada naval, conforme teste e restrições do efeito; detalhes pendentes. | `RegistroModificacoes` sem o tipo; ausência de referência de combate a `ARMAS_DE_LONGO_ALCANCE`; mesma pendência de catálogo. |

### 4.2 OK — sem lacuna de efeito (12 cartas)

| Carta | Código | Situação |
|---|---|---|
| CARTA-MODIFICACAO-01 — Dormitórios extras | `DORMITORIOS_EXTRAS` | Aumenta capacidade de tripulação; recrutamento extra pelo fluxo normal. |
| CARTA-MODIFICACAO-02 — Dormitórios extras | `DORMITORIOS_EXTRAS` | Cópia. |
| CARTA-MODIFICACAO-03 — Velas e amarrações avançadas | `VELAS_E_AMARRACOES_AVANCADAS` | Aumenta manobrabilidade. |
| CARTA-MODIFICACAO-04 — Velas e amarrações avançadas | `VELAS_E_AMARRACOES_AVANCADAS` | Cópia. |
| CARTA-MODIFICACAO-05 — Casco reforçado | `CASCO_REFORCADO` | Absorve um impacto após a localização; reativação custa 3 ouros. |
| CARTA-MODIFICACAO-06 — Casco reforçado | `CASCO_REFORCADO` | Cópia. |
| CARTA-MODIFICACAO-07 — Porão estendido | `PORAO_ESTENDIDO` | Aumenta capacidade e local de carga. |
| CARTA-MODIFICACAO-08 — Porão estendido | `PORAO_ESTENDIDO` | Cópia. |
| CARTA-MODIFICACAO-09 — Puas | `PUAS` | Impacto após declaração de fuga; reativada depois do combate. |
| CARTA-MODIFICACAO-10 — Puas | `PUAS` | Cópia. |
| CARTA-MODIFICACAO-11 — Abertura para canhão extra | `ABERTURA_PARA_CANHAO_EXTRA` | Aumenta capacidade e local de canhões. |
| CARTA-MODIFICACAO-12 — Abertura para canhão extra | `ABERTURA_PARA_CANHAO_EXTRA` | Cópia. |

---

## 5. Família EVENTO (34 cartas)

**Nenhuma carta com efeito não implementado identificada.** Os 8 códigos de evento estão em `RegistroEfeitos` e têm consumidores em `Partida`; os 18 NPCs usam `NPC_ENTRADA` (`NpcEntrada`) + `RegistroNpcs` (`NavalNpc`/`PirataNpc`).

| Código | Cartas | Pontos de aplicação verificados |
|---|---:|---|
| `GUERRA_E_PAZ` | 4 (1, 2, 4, 8) | `GuerraEPaz`; guerra ativa/encerramento, conversão de fragatas navais em Man-o-Wars e retorno. |
| `CLEMENCIA` | 2 (3, 16) | `Clemencia`; perdão disponível no próximo turno via `ACAO_PAGAR_PERDAO` (5 ouros, no máximo 1 recompensa). |
| `ATAQUE_SAN_JUAN` | 1 (5) | `AtaqueSanJuan`; troca de nação do porto, deslocamento de capitães no porto para o mar e restauração ao final. |
| `MUITO_QUIETO` | 1 (6) | `MuitoQuieto`; compra até 2 eventos, resolve ambos e aplica apenas a maior intensidade entre tempestades distintas. |
| `FORTE_NO_CRIME` | 2 (7, 10) | `ForteNoCrime`; +1 recompensa inglesa/holandesa para quem já possui, respeitando o limite da trilha. |
| `PRAGA` | 1 (9) | `Praga`; retira 4 fichas de demanda, bloqueia portos e aplica impacto em tripulação no porto bloqueado. |
| `TEMPESTADE` | 5 (11–15) | `Tempestade`; intensidade 1/3/5/4/2, perda de ação e impactos no fim do turno fora de porto reduzidos por Navegação. |
| `NPC_ENTRADA` | 18 (17–34) | `NpcEntrada`; agenda entrada ao final da rodada; `RegistroNpcs` aplica regras de rastreio, combate, saque, guerra e recompensas. |

As pendências de confirmação de metadados das cartas de EVENTO/NPC permanecem no catálogo (ver Apêndice A) e não indicam ausência de código de efeito.

---

## 6. Família RUMOR (25 cartas)

**Nenhuma carta com efeito não implementado identificada.** As 25 cartas cobrem 24 códigos distintos (`CORES_FALSAS` aparece em duas cartas), todos com estratégia em `RegistroEfeitos` e fluxo em `Partida`.

- `CARTA-RUMOR-19` (`UM_EMPREGADOR_DESESPERADO`): o dispatcher é no-op por desenho; o efeito ocorre no gatilho pós-conclusão de missão (`Partida.aplicarConclusaoMissao` → `acionarUmEmpregadorDesesperado`), com teste de Influência e 5 ouros; incompatível com `MATE_A_ESCORIA_PIRATA`.
- `CARTA-RUMOR-25` (`NAVIO_FANTASMA`): fluxo especial em `Partida` — carta visível que não impede outro rumor e testa Liderança na primeira tentativa de movimento para a zona do porto de origem.
- As pendências de confirmação de metadados permanecem no catálogo (Apêndice A).

---

## 7. Família CARGA (64 cartas)

**Nenhuma carta com efeito não implementado identificada.** Não há código de efeito na família: os atributos estruturados das 64 cartas (`saque-ouro`, `fuga`, `impacto-mastros`, `impacto-tripulacao`, mercadoria etc.) são lidos e aplicados pelo fluxo de ataque mercante (`Partida.resolverAtaqueMercante`/`AtaqueMercante`) e pelo saque. `efeito-resolvido=false` é apenas marcador editorial do catálogo.

---

## 8. Família ARMA_ESPECIAL (12 cartas)

**Nenhuma carta com efeito não implementado identificada.** Os 3 tipos (`GANCHOS`, `TIROS_DE_CORRENTE`, `TIROS_DE_ESTILHACOS`, 4 cópias cada) estão implementados no combate naval (`CombateNavalTest`) e a conversão de falha de Navegação por arma especial no ataque mercante (`RastreioMercanteTest`).

---

## Apêndice A — Pendências de catálogo x implementação

`confirmacao-pendente` no XML (`meta`) registra dúvidas editoriais sobre o texto/regras do jogo, não necessariamente ausência de implementação. Exemplos:

- Cartas GLORIA `APRENDIZ_ADEPTO` (1), `ACUMULAR_EM_QUALQUER_PORTO` (3), `FALSAS_ACUSACOES` (7), `TRAMAR` (8), `MALANDRAGEM` (23), `NOVOS_TRUQUES` (48), `ATIVIDADE_NAVAL` (50, 51) têm efeito implementado no modelo atual e pendências de confirmação listadas no catálogo.
- Cartas MISSAO `DATA_PROIBIDA` (8), `MERCADORES_FRANCESES_DEVEM_MORRER` (9), `REUNIR_INFORMACAO` (13), `POSTOS_COMERCIAIS_HOLANDESES` (16), `ESCOLTA_REAL` (23) e `INTIMIDAR_ESTALEIRO` (24) têm efeito base implementado e pendências de confirmação.
- As cartas MODIFICACAO 13–16 e os especialistas sem passivo também têm pendências, mas nelas a pendência está acompanhada de ausência real de estratégia/consumo no código (por isso estão nas seções N/P).
- A lista completa de `confirmacao-pendente` por carta está no Apêndice A do relatório de casos de teste (`docs/relatorio-casos-de-teste-cartas.md`).

## Apêndice B — Evidências e mapa de testes

| Arquivo / classe | Uso neste relatório |
|---|---|
| `mermar-core/src/main/resources/mermar/catalogos/cartas.xml` | Fonte das 246 cartas, códigos, textos e pendências. |
| `mermar-core/.../dominio/efeito/RegistroEfeitos.java` | Registro dos códigos de EVENTO/GLORIA/MISSAO/RUMOR. |
| `mermar-core/.../dominio/efeito/RegistroEfeitos.java` + `Partida.efeitoGloriaImplementado` | Confirma os 37 códigos GLORIA implementados e os 8 de especialista fora do fluxo de uso. |
| `mermar-core/.../dominio/Partida.java` | Dispatcher e fluxos inline (combate naval, ataque mercante, porto, missão, venda, rastreio, morte). |
| `mermar-core/.../dominio/estado/EfeitosPersistentes.java` | Flags persistentes; `neblinaCombateAtiva`, `exploracaoHabilAtiva` e `navioComHistoriaAtivo` são escritas sem leitor. |
| `mermar-core/.../dominio/efeito/gloria/*.java` | Estratégias de GLORIA (ex.: `Neblina`, `PresaFacil`, `Escolta`, `SubornoNoMar`, `GrandeEscapada`, `RecargaRapida`, `TiroFrouxo` etc.). |
| `mermar-core/.../dominio/efeito/missao/*.java` | Estratégias de MISSAO; as lacunas vêm dos `if`/metadados de `Partida` e das pendências do catálogo. |
| `mermar-core/.../dominio/efeito/modificacao/RegistroModificacoes.java` | Confirma 6/8 tipos registrados; `CANHOES_GIRATORIOS` e `ARMAS_DE_LONGO_ALCANCE` ausentes. |
| `mermar-core/.../dominio/efeito/especialista/RegistroEspecialistas.java` | Confirma apenas `MESTRE_CARPINTEIRO` e `COMISSARIO_DE_BORDO` registrados. |
| `mermar-core/.../dominio/efeito/npc/RegistroNpcs.java`, `NavalNpc.java`, `PirataNpc.java`, `RegrasNpc.java` | Regras de NPC/EVENTO verificadas como implementadas. |
| `docs/plano/efeitos/inventario-efeitos.md` e `docs/plano/efeitos/memoria.md` | Inventário de base e histórico das refatorações sem mudança de comportamento. |
| `mermar-core/src/test/.../GloriaCartasTest.java` | Caracterização das 70 cartas GLORIA. |
| `mermar-core/src/test/.../GloriaEspecialistaTest.java` | Contratação/windows/passivos de especialistas; inclui `efeitoNaoImplementadoFicaBloqueadoEIdentificado`. |
| `mermar-core/src/test/.../MissaoEfeitosTest.java` | Um teste de caracterização por carta MISSAO (25). |
| `mermar-core/src/test/.../RumorEfeitosTest.java` | Caracterização das 25 cartas RUMOR. |
| `mermar-core/src/test/.../EventoCartaResolucaoTest.java`, `EventoNpcTest.java` | Eventos e NPCs. |
| `mermar-core/src/test/.../CombateNavalTest.java`, `RastreioMercanteTest.java`, `EstaleiroTest.java` | Combate naval, ataque mercante, armas especiais e modificações. |
| `mermar-core/src/test/.../RegistroEfeitosTest.java`, `RegistroModificacoesTest.java` | Registros por família. |

### Comandos de verificação existentes

```bash
mvn -B -pl mermar-core test
mvn -B test
```

## Apêndice C — Conferência de cobertura

- GLORIA: N 20 + P 31 + OK 19 = 70.
- MISSAO: N 0 + P 17 + OK 8 = 25.
- MODIFICACAO: N 4 + P 0 + OK 12 = 16.
- EVENTO: 34 cartas, 0 lacunas; RUMOR: 25 cartas, 0 lacunas; CARGA: 64 cartas, 0 lacunas; ARMA_ESPECIAL: 12 cartas, 0 lacunas.
- Total: 24 N + 48 P + 174 OK = 246 cartas.
