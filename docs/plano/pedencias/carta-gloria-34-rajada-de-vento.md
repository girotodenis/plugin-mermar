# CARTA-GLORIA-34 — Rajada de vento

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `RAJADA_DE_VENTO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-34 — Rajada de vento |
| Família | GLORIA |
| Código de efeito | `RAJADA_DE_VENTO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Rajada de vento — depois de disputa de Navegação em que alguém fugiu, adicionar um sucesso próprio ou remover um do oponente; no ataque mercante, cancelar um ícone de fuga.
- **Comportamento atual:** No dispatcher apenas devolve `sucessoAdicionado=1` e `sucessoRemovidoOponente=false`; na janela inline do ataque mercante cancela uma fuga pendente.
- **Lacuna a fechar:** Após disputa de Navegação em que alguém fugiu, adicionar um sucesso próprio ou remover um do oponente; não há consumidor dos campos no combate naval.
- **Evidência no código:** `RajadaDeVento.java`; `Partida` sem consumidor de `sucessoAdicionado`; `EfeitoAtaqueMercante` tipo FUGA.

## 1. Solução proposta
- Adicionar hook pós-disputa de Navegação em `Partida`/máquina de combate quando alguém declara fuga: oferecer ao dono da carta adicionar um sucesso próprio ou remover um sucesso do oponente.
- Implementar o ajuste real no `TestePericia`/resultado da fuga, permitindo escolher entre as duas opções e reavaliar o desfecho (fuga bem-sucedida ou não); consumir carta.
- Substituir os campos inertes `sucessoAdicionado`/`sucessoRemovidoOponente` por mutação/estado real; manter o cancelamento de fuga no ataque mercante.
- Registrar a opção escolhida e os sucessos antes/depois; usar `abrirDecisaoTipada`/`ContinuacaoDecisao`.

## 2. Como o usuário percebe a mudança
1. Após uma disputa de Navegação em que um lado tentou fugir, o jogador recebe a decisão 'Rajada de vento: adicionar 1 sucesso seu ou remover 1 do oponente?'.
2. A tela mostra os sucessos atuais e o resultado após a escolha; a fuga pode ser revertida/confirmada.
3. No ataque mercante, a carta continua cancelando um ícone de fuga.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de decisão | Após a disputa de Navegação/fuga | Mostra opções, sucessos antes/depois e o novo desfecho. |
| TelaAtaqueMercante | Extensão de janela | Janela de ícones | Mantém cancelamento de fuga. |
| AjudaContextual / CartasJogadorPanel | Extensão informativa | Ajuda e aba de cartas | Explica a janela pós-fuga e as duas opções. |

## 4. Plano de implementação

### Fase 1 — Máquina de combate
- [ ] Identificar o ponto exato da disputa de Navegação/fuga e adicionar passo de decisão com ajuste de sucessos.
- [ ] Definir como a mudança afeta o desfecho e quando a carta é ofertada.

### Fase 2 — Estratégia e integração
- [ ] Reescrever `RajadaDeVento` para mutar o teste/resultado e registrar extra; remover campos inertes.
- [ ] Adicionar continuação tipada e consumir a carta.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante` e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateNavalTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Fuga falha por 1 sucesso de diferença | Adicionar 1 sucesso próprio ou remover 1 do oponente altera o desfecho conforme escolha. |
| Domínio | Sem carta ou recusa | Nenhuma alteração; fluxo normal. |
| Domínio | Ataque mercante | Cancela 1 fuga; resumo atualizado. |
| UI | Decisão pós-disputa | Sucessos e resultado atualizado visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Confirmar em quais janelas de fuga do combate a carta vale (jogador e/ou NPC) e se 'sucesso' é do teste de Navegação de fuga.
- Garantir que alterar sucessos não desencadeie efeitos colaterais duplicados no combate.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
