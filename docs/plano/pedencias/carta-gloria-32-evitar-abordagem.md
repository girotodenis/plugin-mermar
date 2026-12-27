# CARTA-GLORIA-32 — Evitar abordagem

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `EVITAR_ABORDAGEM`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-32 — Evitar abordagem |
| Família | GLORIA |
| Código de efeito | `EVITAR_ABORDAGEM` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` (confirmada em T08: reação no passo de abordagem ao fim da rodada naval) |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Evitar abordagem — cancelar abordagem bem-sucedida do oponente, salvo com ganchos; no ataque mercante, cancelar um ícone de fuga.
- **Comportamento atual:** No dispatcher apenas devolve `abordagemEvitada=true` sem mutar estado; na janela inline do ataque mercante cancela uma fuga pendente.
- **Lacuna a fechar:** Cancelar abordagem bem-sucedida do oponente no combate de tripulação (salvo Ganchos), que é o efeito principal da carta.
- **Evidência no código:** `EvitarAbordagem.java`; `Partida` sem consumidor de `abordagemEvitada`; `EfeitoAtaqueMercante` tipo FUGA.

## 1. Solução proposta
- Adicionar passo reativo na máquina de combate naval quando o oponente obtiver sucesso em abordagem: consultar a carta `EVITAR_ABORDAGEM` e oferecer cancelar a abordagem bem-sucedida.
- Implementar o cancelamento real: manter o combate naval em vez de iniciar o combate de tripulação; impedir o uso se o oponente usar `GANCHOS` (exceção do texto).
- Substituir o campo inerte `abordagemEvitada` por estado/resultado do combate; manter o cancelamento de ícone de fuga no ataque mercante.
- Expor decisão e registro no histórico; consumir a carta após a confirmação.

## 2. Como o usuário percebe a mudança
1. Quando o oponente obtém sucesso em abordar, o jogador com Evitar abordagem recebe a decisão 'Cancelar a abordagem?'.
2. Ao confirmar, o combate de tripulação não começa e o combate naval continua; a tela registra 'Abordagem cancelada'.
3. Se o oponente usou Ganchos, a opção fica indisponível com o motivo; no ataque mercante continua cancelando uma fuga.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de decisão | Passo de abordagem do combate naval | Mostra a decisão, a exceção de Ganchos e o registro da abordagem cancelada. |
| TelaAtaqueMercante | Extensão de janela | Janela MERCANTE_GLORIA_ICONES | Mantém cancelamento de fuga com nome da carta. |
| AjudaContextual / CartasJogadorPanel | Extensão informativa | Ajuda e aba de cartas | Explica a janela de abordagem e a exceção dos Ganchos. |

## 4. Plano de implementação

### Fase 1 — Máquina de combate
- [ ] Adicionar passo/decisão de reação à abordagem bem-sucedida no combate naval e a exceção de Ganchos.
- [ ] Testar o fluxo com/sem Ganchos e com cartas em mão.

### Fase 2 — Estratégia e integração
- [ ] Reescrever `EvitarAbordagem` para cancelar a abordagem e registrar o efeito; remover o campo inerte do dispatcher.
- [ ] Integrar continuação tipada e manter o caminho FUGA do ataque mercante.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante` e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateNavalTest`, `CombateTripulacao...`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Abordagem bem-sucedida sem Ganchos + carta | Abordagem cancelada; combate naval continua; carta descartada. |
| Domínio | Oponente com Ganchos | Opção não oferecida/rejeitada; combate de tripulação ocorre. |
| Domínio | Ataque mercante | Cancela 1 ícone de fuga; sem carta nada muda. |
| UI | Decisão no combate | Opção, motivo e registro visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Ordem de passos do combate (declaração, abordagem, Ganchos) deve ser preservada; testar também com Puas.
- Confirmar se a carta pode ser usada contra abordagem de NPC e em que janela do combate.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
