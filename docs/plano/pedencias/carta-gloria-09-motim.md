# CARTA-GLORIA-09 — Motim

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P / D** · prioridade **P2** · código de efeito `MOTIM`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-09 — Motim |
| Família | GLORIA |
| Código de efeito | `MOTIM` |
| Situação no relatório | **P / D — aplicação parcial com divergência explícita** |
| Prioridade | **P2** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-05](./carta-gloria-05-motim.md) |
| Pendências de catálogo | ✅ `limiar,impossibilidade-pagamento` resolvidas em 2026-12-27: o limiar de 12 ouros conta **somente o ouro base** da venda/do saque do ataque mercante (sem bônus de cartas/missão); **sem ouro para pagar (5 ou 10), o capitão morre** (ver D-48) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Motim — cópia de Motim: após receber ao menos 12 ouros por venda ou ataque mercante, escolher pagar 5 ou testar Liderança.
- **Comportamento atual:** Teste de Liderança imediato: sucesso nada; falha com >= 10 ouros paga 10; falha com < 10 mata o capitão.
- **Lacuna a fechar:** Gatilho "após receber ao menos 12 ouros por venda ou ataque mercante" e escolha "pagar 5 ouros ou testar Liderança"; valor implementado difere (10 em vez de 5).
- **Evidência no código:** `Motim.java`; testes de caracterização em `GloriaCartasTest`; pendência `limiar,impossibilidade-pagamento`.

## 1. Solução proposta
- Adicionar gatilho pós-ganho em `executarVendaPorto` e `resolverAtaqueMercante` quando o jogador receber pelo menos 12 ouros na mesma ação (valor/limiar conforme pendência `limiar`), oferecendo a carta.
- Substituir o teste imediato do uso da carta por uma decisão: 'Pagar 5 ouros' ou 'Testar Liderança'; corrigir o valor de 10 para 5 e definir a consequência da falha/sem ouro pela pendência `impossibilidade-pagamento`.
- Consumir a carta após a decisão, registrar a origem (venda/ataque), o valor recebido e o resultado; rejeitar uso fora do gatilho.
- Integrar a decisão via `abrirDecisaoTipada`/`ContinuacaoDecisao` e refletir o pagamento no ouro e no extra da operação.

## 2. Como o usuário percebe a mudança
1. Ao receber 12 ouros ou mais em uma venda ou ataque mercante, o jogador com Motim vê a decisão 'Motim: pagar 5 ouros ou testar Liderança?'.
2. Escolhendo pagar, o saldo cai 5 e o efeito termina; escolhendo testar, a tela mostra os dados e o resultado (com a consequência confirmada em falha).
3. A carta é descartada após a decisão e o histórico registra o motivo; o valor pago passa a ser 5, não 10.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaVendaMercadoria / TelaAtaqueMercante | Extensão de resultado/decisão | Resultado da venda ou do ataque mercante | Exibe a decisão Motim com opções e prévia do custo/teste. |
| TelaResolucaoGloria / CartasJogadorPanel | Extensão informativa | Resolução de carta e aba de cartas | Mostra o teste, o valor pago e a consequência. |
| AjudaContextual | Tópicos VENDA / ATAQUE_MERCANTE | Ajuda contextual | Explica o gatilho de 12+ ouros e as opções. |

## 4. Plano de implementação

### Fase 1 — Estratégia e regras
- [ ] Reescrever `Motim` para receber contexto de venda/ataque, validar o limiar e tratar as opções pagar/testar com os valores confirmados.
- [ ] Adicionar testes de caracterização para o gatilho (>=12, <12), pagamento e falha.

### Fase 2 — Gatilhos e decisão
- [ ] Chamar o gatilho em `executarVendaPorto` e `resolverAtaqueMercante` após calcular o ouro recebido; abrir decisão com `ContinuacaoDecisao`.
- [ ] Aplicar a continuação no mesmo fluxo sem perder o cálculo original da venda/ataque.

### Fase 3 — UI e testes
- [ ] Atualizar as telas de venda/ataque e a ajuda contextual; exibir o nome da carta.
- [ ] Rodar `GloriaCartasTest`, `ComercioPortoTest`, `TelaAtaqueMercanteTest` e `TelaVendaMercadoriaTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Venda/ataque rende >= 12 ouros com Motim | Decisão aparece; pagar 5 debita e não testa; testar executa Liderança. |
| Domínio | Venda/ataque rende < 12 ou sem carta | Nenhuma decisão/efeito; operação normal. |
| Domínio | Falha no teste sem saldo suficiente | Comportamento definido pela pendência; nunca usar o valor antigo de 10. |
| UI | Decisão na tela de venda/ataque | Opções e resultado visíveis, carta descartada e histórico atualizado. |

## 6. Dependências, riscos e decisões de catálogo
- Pendências `limiar,impossibilidade-pagamento`: confirmar limiar exato e consequência de não conseguir pagar (não inventar regra).
- Evitar disparo em ouro inicial, recompensas de missão ou outras entradas que não sejam venda/ataque mercante.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
