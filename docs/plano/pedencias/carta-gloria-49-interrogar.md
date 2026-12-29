# CARTA-GLORIA-49 — Interrogar

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P2** · código de efeito `INTERROGAR`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-49 — Interrogar |
| Família | GLORIA |
| Código de efeito | `INTERROGAR` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `COMBATE_TRIPULACAO,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Interrogar — após vencer combate de tripulação ou ataque mercante, comprar um rumor e escolher qual conservar se já tiver; pode ser usada ao ser adquirida.
- **Comportamento atual:** Compra uma carta de rumor e, se já houver rumor secreto, abre escolha entre atual e novo (descarta o não escolhido).
- **Lacuna a fechar:** Gatilho "após vencer combate de tripulação ou ataque mercante" e janela "pode ser usada ao ser adquirida" não são modelados; o efeito de compra/escolha funciona.
- **Evidência no código:** `Interrogar.java`; `Partida` sem janela específica pós-vitória/ao receber.

## 1. Solução proposta
- Adicionar gatilho pós-vitória em combate de tripulação (`finalizarCombateAtual`/conclusão por combate) e ataque mercante, bem como janela 'ao adquirir', para oferecer comprar um rumor e escolher qual conservar.
- Reutilizar o fluxo de compra de rumor e a escolha entre rumor atual e novo (`ContinuacaoRumorEscolhaUnico`/`Multiplo`), garantindo pagamento/custo, limite de mão e descarte do não escolhido.
- Mover o gatilho para os pontos corretos; hoje a estratégia compra/abre escolha sem validar janela. Usar `abrirDecisaoTipada`.
- Registrar rumor comprado/escolhido e consumir a carta.

## 2. Como o usuário percebe a mudança
1. Após vencer um combate de tripulação ou ataque mercante, o jogador vê 'Interrogar: comprar um rumor?' com custo/limite.
2. Se já tiver rumor, a tela mostra os dois e permite escolher qual conservar; o outro é descartado.
3. Ao receber a carta, a janela imediata oferece a mesma ação; sem dinheiro/limite/baralho, mostra o motivo.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate / TelaAtaqueMercante | Extensão de resultado | Pós-vitória em combate de tripulação/ataque mercante | Decisão de usar Interrogar e custo/resultado. |
| TelaObterRumor / TelaResolucaoRumor | Reuso/estensão | Compra e escolha de rumor | Seleção entre rumor atual e novo, com descarte do não escolhido. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica as janelas de uso e a escolha de rumor. |

## 4. Plano de implementação

### Fase 1 — Regra e validações
- [ ] Reescrever `Interrogar` para validar janela, custo, limite e baralho, e integrar com o fluxo de escolha de rumor existente.
- [ ] Remover o comportamento fora de janela do dispatcher e adicionar testes.

### Fase 2 — Gatilhos
- [ ] Integrar pós-vitória em combate de tripulação/ataque mercante e janela ao adquirir carta; abrir decisão tipada.
- [ ] Registrar rumor/resolução e consumir a carta.

### Fase 3 — UI e testes
- [ ] Atualizar telas de resultado, reutilizar `TelaObterRumor`/`TelaResolucaoRumor` e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `RumorTest`/`InvestigacaoRumorTest`, `CombateTripulacao...`, `TelaAtaqueMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Vitória em combate de tripulação/ataque mercante | Compra rumor e permite escolher entre atual/novo; carta descartada. |
| Domínio | Sem ouro/limite/baralho ou fora da janela | Rejeita com motivo; estado inalterado. |
| Domínio | Ao receber a carta | Janela imediata funciona; recusar mantém a carta. |
| UI | Escolha de rumor | Rumor atual/novo e descarte visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Definir se o rumor é comprado pagando o custo normal ou gratuito (texto diz 'comprar'); confirmar no manual.
- Interage com limite de rumores, rumor visível (Navio Fantasma) e descarte; não duplicar compra.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
