# CARTA-GLORIA-15 — Brindem rapazes

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P2** · código de efeito `BRINDEM_RAPAZES`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-15 — Brindem rapazes |
| Família | GLORIA |
| Código de efeito | `BRINDEM_RAPAZES` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Brindem rapazes — escolher jogador que acabou de selecionar ação de porto; em falha de Liderança, a tripulação vai a zero e ele perde uma carta de glória aleatória.
- **Comportamento atual:** Escolhe o primeiro outro jogador, testa Liderança; em falha zera a tripulação do alvo e descarta uma carta de glória aleatória.
- **Lacuna a fechar:** Escolha do alvo e gatilho "jogador que acabou de selecionar ação de porto" não são verificados; alvo é automático.
- **Evidência no código:** `BrindemRapazes.java`; helper `GloriaApoio.outroJogador`.

## 1. Solução proposta
- Adicionar gatilho de reação quando outro jogador acabou de selecionar ação de porto: em `Partida`/abertura da ação de porto, oferecer ao dono da carta escolher um alvo elegível (não usar o primeiro outro jogador automaticamente).
- Reescrever `BrindemRapazes` para receber o alvo da decisão, testar Liderança e, em falha, zerar a tripulação do alvo e fazê-lo perder uma carta de glória aleatória; registrar os dados e a carta descartada.
- Usar `abrirDecisaoTipada`/`ContinuacaoDecisao` para escolha do alvo e confirmação; validar que o alvo escolheu ação de porto e consumir a carta.
- Não disparar fora da janela nem contra quem não escolheu ação de porto.

## 2. Como o usuário percebe a mudança
1. Logo após outro jogador escolher uma ação de porto, o dono de Brindem rapazes recebe a decisão de escolher um alvo entre os jogadores que agiram.
2. A tela lista os alvos elegíveis; ao confirmar, mostra o teste de Liderança e o resultado (tripulação zerada e carta de glória perdida em falha).
3. O alvo vê mensagem privada/registro público do ocorrido; a carta é descartada.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoSelecaoJogador (novo) / TelaResolucaoGloria | Diálogo/decisão | Sobreposição após ação de porto de outro jogador | Lista alvos elegíveis, mostra teste e resultado. |
| TelaResolucaoGloria / CartasJogadorPanel | Extensão informativa | Resolução de carta e aba de cartas | Mostra o alvo, o teste e os efeitos aplicados. |
| AjudaContextual | Tópico PORTO/DECISÃO | Ajuda contextual | Explica o gatilho e a escolha de alvo. |

## 4. Plano de implementação

### Fase 1 — Estratégia e alvo
- [ ] Ajustar `BrindemRapazes` para receber alvo escolhido, remover o alvo automático e validar o alvo.
- [ ] Adicionar testes de sucesso/falha, tripulação zero e descarte de glória.

### Fase 2 — Gatilho no porto
- [ ] Integrar no ponto de escolha da ação de porto em `Partida`, abrindo decisão tipada e continuando o fluxo do jogador alvo.
- [ ] Aplicar os efeitos no alvo e registrar eventos/mensagens.

### Fase 3 — UI e testes
- [ ] Criar/reutilizar diálogo de seleção de jogador e atualizar `TelaResolucaoGloria`/ajuda.
- [ ] Cobrir `GloriaCartasTest`, `RegraAcoesTurnoTest`, `AcoesPanelTest`/`Dialogo...Test`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Dois jogadores escolheram ação de porto | Decisão lista ambos; alvo escolhido testa Liderança. |
| Domínio | Falha no teste | Tripulação do alvo vai a 0 e uma carta de glória aleatória é descartada; sucesso não altera. |
| Domínio | Sem alvo elegível ou alvo inválido | Não oferece/rejeita com motivo; carta não é consumida. |
| UI | Seleção de alvo e resultado | Diálogo e histórico exibem alvo, teste e efeitos. |

## 6. Dependências, riscos e decisões de catálogo
- Definir se o efeito atinge tripulação atual máxima/atual e como interage com navio destruído/afundado.
- Ordem em multiplayer: o alvo pode já ter outras decisões pendentes; respeitar a exclusividade de `DecisaoPendente`.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
