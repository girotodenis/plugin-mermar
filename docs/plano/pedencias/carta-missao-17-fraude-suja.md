# CARTA-MISSAO-17 — Fraude suja

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `FRAUDE_SUJA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-17 — Fraude suja |
| Família | MISSAO |
| Código de efeito | `FRAUDE_SUJA` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`pagamento-12-ouros,empate-sem-vencedor`~~ — ✅ resolvida em 2026-12-27 (D-59): os 12 ouros são **exigidos e não debitados**; no **empate sem vencedor a missão permanece ativa** (sem 10 ouros, sem remoção de recompensa e sem morte do capitão); o combate de tripulação (adversário fixo 1/2) começa **direto na ação de porto de conclusão** em P09 |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Fraude suja — mostrar 12 ouros para enfrentar adversário com tripulação 1 e Liderança 2 em combate de tripulação; vence recebendo 10 ouros e removendo recompensa inglesa.
- **Comportamento atual:** Exige 12 ouros na reivindicação, testa Influência; vencer combate de tripulação paga 10 ouros e remove 1 recompensa INGLATERRA.
- **Lacuna a fechar:** Os 12 ouros não são debitados, os atributos do adversário não são lidos pelo domínio da missão e empate sem vencedor não é modelado (pendências `pagamento-12-ouros,empate-sem-vencedor`).
- **Evidência no código:** `Partida.reivindicarMissaoPorto`, `concluirMissaoPorCombateTripulacao`; pendências no catálogo.

## 1. Solução proposta
- Completar `FraudeSuja`: usar o adversário configurado no catálogo (tripulação 1, Liderança 2) no combate de tripulação em vez de valores genéricos; implementar a regra dos 12 ouros conforme `pagamento-12-ouros` (mostrar/exigir sem debitar, salvo confirmação contrária).
- Tratar empate sem vencedor (`empate-sem-vencedor`): definir se a missão permanece/repete; não conceder 10 ouros nem remover recompensa em empate.
- Ajustar conclusão: vencer remove 1 recompensa inglesa e paga 10 ouros; registrar atributos do adversário no relatório.
- Exibir adversário e regras na tela de combate/relatório.

## 2. Como o usuário percebe a mudança
1. Ao reivindicar/concluir Fraude suja, o relatório mostra o adversário 'tripulação 1, Liderança 2' e a exigência dos 12 ouros.
2. O combate de tripulação na tela de combate exibe os atributos fixos do adversário; ao vencer, o jogador vê 10 ouros e a remoção de 1 recompensa inglesa.
3. Em empate, a tela informa o resultado sem vencedor e o que acontece com a missão.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de combate de tripulação | Combate da missão | Exibe adversário com atributos fixos e resultado. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Reivindicação/conclusão | Mostra requisito dos 12 ouros, adversário e recompensas. |
| AjudaContextual | Tópico de missão | Ajuda contextual | Explica o requisito e o adversário. |

## 4. Plano de implementação

### Fase 1 — Atributos e requisito
- [ ] Definir e aplicar o adversário fixo (tripulação 1/Liderança 2) e a regra dos 12 ouros no domínio.
- [ ] Adicionar testes de reivindicação e combate.

### Fase 2 — Combate e empate
- [ ] Integrar o adversário no fluxo de combate de tripulação e tratar empate sem vencedor.
- [ ] Aplicar pagamento/remoção de recompensa apenas na vitória e registrar extra.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, relatório de missão e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `CombateTripulacaoCompletoTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Reivindicar com <12 / >=12 ouros | Rejeitado / aceito conforme regra confirmada (débito ou não). |
| Domínio | Vencer combate contra 1/2 | 10 ouros e -1 recompensa INGLATERRA. |
| Domínio | Empate | Sem vencedor, sem recompensa/remoção; missão conforme decisão. |
| UI | Adversário e relatório | Atributos fixos e requisito visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `pagamento-12-ouros,empate-sem-vencedor`: confirmar se os 12 ouros são pagos ou apenas exibidos.~~ ✅ **G0 resolvida em 2026-12-27 (D-59)** (decisão do usuário):
  - **12 ouros:** apenas **exigidos/exibidos** (precisa ter ≥ 12 na reivindicação) — **não são debitados**.
  - **Empate sem vencedor:** a **missão permanece ativa** e o jogador pode tentar de novo; **não** concede 10 ouros, **não** remove recompensa e o **capitão não morre**.
  - **Início do combate:** na ação de porto de conclusão em P09 o **combate de tripulação avulso contra o adversário fixo (tripulação 1, Liderança 2)** começa **direto**, sem decisão do jogador; a **derrota** mantém a regra do texto-fonte (morte do capitão).
- O texto diz 'enfrentar adversário' — confirmado (D-59): combate de tripulação avulso contra grupo fixo, sem escolha do jogador.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
