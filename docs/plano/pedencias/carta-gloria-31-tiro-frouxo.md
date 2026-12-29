# CARTA-GLORIA-31 — Tiro frouxo

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `TIRO_FROUXO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-31 — Tiro frouxo |
| Família | GLORIA |
| Código de efeito | `TIRO_FROUXO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Tiro frouxo — ao receber dano de canhão, exceto de canhões giratórios, cancelar um impacto e aplicá-lo ao atacante; no ataque mercante, cancelar um ícone de impacto.
- **Comportamento atual:** Cancela o primeiro `ImpactoPendente` do jogador no combate naval; na janela de ícones do ataque mercante cancela o ícone escolhido.
- **Lacuna a fechar:** Aplicar o impacto cancelado ao atacante e respeitar a exceção de canhões giratórios; no combate cancela apenas o primeiro impacto.
- **Evidência no código:** `TiroFrouxo.java`; `Partida` (cancelamento de impacto pendente e janela de ícones).

## 1. Solução proposta
- Adicionar capacidade reativa no combate naval (`PassoCombate.PedidoDecisaoTiroFrouxo`/extensão de `EfeitoCombate`) disparada quando o jogador recebe dano de canhão, oferecendo cancelar um impacto e aplicá-lo ao atacante.
- Implementar a reflexão do impacto: remover o impacto cancelado do alvo e aplicar o mesmo impacto/localização (ou novo local conforme regra) ao atacante; respeitar a exceção de `CANHOES_GIRATORIOS` do atacante.
- Corrigir o cancelamento atual (apenas primeiro `ImpactoPendente`) para identificar/selecionar o impacto elegível; consumir a carta e registrar no histórico.
- Manter o cancelamento de ícone de impacto no ataque mercante e usar `abrirDecisaoTipada`/`ContinuacaoDecisao`.

## 2. Como o usuário percebe a mudança
1. Ao sofrer dano de canhão, a tela de combate mostra 'Tiro frouxo: cancelar este impacto e devolvê-lo ao atacante?'.
2. Ao confirmar, o impacto é retirado do navio do jogador e aplicado ao atacante; o registro mostra a troca.
3. Se o atacante usa canhões giratórios, a opção não aparece (ou explica o motivo); no ataque mercante continua cancelando um ícone de impacto.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de decisão de impacto | Ao receber impacto de canhão | Mostra opção, impacto elegível, prévia de reflexão e registro. |
| TelaAtaqueMercante | Extensão de janela | Janela de ícones | Mantém cancelamento de impacto e exibe nome da carta. |
| AjudaContextual / CartasJogadorPanel | Extensão informativa | Ajuda e aba de cartas | Explica a reflexão e a exceção de canhões giratórios. |

## 4. Plano de implementação

### Fase 1 — Capacidade e efeito
- [ ] Criar passo de reação a impacto de canhão e implementar `TiroFrouxo` com cancelamento/reflexão e exceção.
- [ ] Adicionar operação de refletir impacto no contexto/máquina de combate.

### Fase 2 — Integração
- [ ] Integrar na máquina de impactos antes de aplicar o dano; abrir decisão e consumir carta.
- [ ] Garantir que o impacto refletido respeite regras de localização/afundamento do atacante.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante` e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateNavalTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Impacto de canhão recebido + Tiro frouxo | Cancela no alvo e aplica ao atacante; carta descartada. |
| Domínio | Atacante com CANHOES_GIRATORIOS | Opção indisponível/rejeitada; impacto original permanece. |
| Domínio | Uso fora do combate/ataque mercante | Rejeitado no combate; no mercante cancela 1 ícone de impacto. |
| UI | Decisão na tela de combate | Opções e reflexão visíveis no registro. |

## 6. Dependências, riscos e decisões de catálogo
- Depende de `CANHOES_GIRATORIOS` (MODIFICACAO 13/14) para a exceção; validar também com modificação ausente.
- Definir se o impacto refletido usa a mesma localização e pode afundar o atacante; evitar dupla aplicação de dano.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
