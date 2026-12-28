# CARTA-GLORIA-04 — Contrabando

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P / D** · prioridade **P2** · código de efeito `CONTRABANDO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-04 — Contrabando |
| Família | GLORIA |
| Código de efeito | `CONTRABANDO` |
| Situação no relatório | **P / D — aplicação parcial com divergência explícita** |
| Prioridade | **P2** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ✅ `momento-perda,venda-na-falha` resolvidas em 2026-12-27: na falha a **venda prossegue** (sem o bônus de +2 por sucesso) e, **depois de concluir a venda**, o jogador **perde o ouro ganho na venda de uma das cartas vendidas** (ver D-44) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Contrabando — ao vender mercadorias, testar Influência: cada sucesso soma 2 ouros por carga vendida e a falha perde uma carga aleatória.
- **Comportamento atual:** Teste de Influência grava `bonusContrabandoPorJogador`, consumido na próxima venda (`+2 × sucessos × cargas vendidas`); falha descarta carga aleatória imediatamente.
- **Lacuna a fechar:** O texto dispara o teste ao vender mercadorias (não pelo uso antecipado da carta) e a perda da carga ocorre na falha da venda; momento da perda/venda na falha pendentes.
- **Evidência no código:** `Contrabando.java`; `Partida.executarVendaPorto`; pendência `momento-perda,venda-na-falha`.

## 1. Solução proposta
- Mover o gatilho do uso antecipado para a venda: criar capacidade de efeito de venda (`EfeitoVendaGloria`/`EfeitoGloriaVenda`) consultada em `Partida.executarVendaPorto`, que oferece usar Contrabando ao vender mercadorias e executa o teste de Influência no momento da venda.
- Reescrever `Contrabando` para aplicar `+2 ouros por sucesso por carga vendida` no total da venda e, em falha, perder uma carga aleatória; definir pela pendência `momento-perda,venda-na-falha` se a perda ocorre entre as cargas vendidas ou as restantes.
- Eliminar o uso de `bonusContrabandoPorJogador` como bônus diferido (ou mantê-lo só como compatibilidade interna sem dupla cobrança) e impedir uso fora da janela de venda.
- Usar `abrirDecisaoTipada`/`ContinuacaoDecisao` para confirmar o uso e continuar a venda; registrar teste, sucessos, bônus e carga perdida no `extra` da venda.

## 2. Como o usuário percebe a mudança
1. Na tela de venda, ao selecionar cargas e ter Contrabando na mão, o jogador vê a opção 'Usar Contrabando (testar Influência)' com o custo/benefício descrito.
2. Ao confirmar, a tela mostra os dados e sucessos do teste, o bônus em ouro por carga e, em falha, qual carga aleatória foi perdida.
3. O resumo final exibe total normal + bônus de Contrabando e a carta é descartada; recusando ou sem carta, a venda permanece atual.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaVendaMercadoria | Extensão | Tela de venda no porto | Adiciona bloco/checkbox 'Usar Contrabando', rolagem do teste e detalhe do bônus/perda no resumo. |
| TelaResolucaoGloria / CartasJogadorPanel | Extensão informativa | Resolução de carta e aba de cartas | Mostra a resolução com os sucessos e a carga perdida; evita exibir código cru. |
| AjudaContextual | Tópico VENDA | Aba de ajuda no porto | Explica que o teste ocorre ao vender e como funciona a falha. |

## 4. Plano de implementação

### Fase 1 — Contrato de venda
- [ ] Criar a capacidade de efeito de venda em `dominio/efeito` e implementá-la em `Contrabando` (teste, bônus, perda e parâmetros de catálogo).
- [ ] Adicionar testes unitários da estratégia cobrindo sucesso, falha, zero cargas e uso fora da janela.

### Fase 2 — Integração na venda
- [ ] Em `Partida.executarVendaPorto`, oferecer a carta antes do cálculo final, abrir decisão tipada (`ContinuacaoDecisao`) e aplicar o resultado sem duplicar o bônus existente.
- [ ] Ajustar `EfeitosPersistentes`/`removerBonusContrabando` e os pontos de consumo; registrar no extra e no evento/mensagem.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaVendaMercadoria` para a opção/decisão, `CartasJogadorPanel` e `AjudaContextual`.
- [ ] Cobrir `ComercioPortoTest`, `GloriaCartasTest` e `TelaVendaMercadoriaTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Venda de 2 cargas com 2 sucessos | Bônus de 2 × 2 × 2 = 8 ouros aplicado uma única vez; carta descartada. |
| Domínio | Falha no teste de Influência | Uma carga aleatória é perdida conforme a decisão de catálogo; o restante da venda/estado fica coerente. |
| Domínio | Sem carta ou recusa | Venda e total atuais inalterados; nenhum bônus diferido consumido. |
| UI | Fluxo na TelaVendaMercadoria | Opção aparece somente com carta e venda elegível; resumo e mensagem exibem bônus/perda. |

## 6. Dependências, riscos e decisões de catálogo
- Pendências `momento-perda,venda-na-falha` precisam de decisão do manual/catálogo antes de fixar quando a carga é perdida.
- Usar `aleatoriedade()` injetada para permitir teste determinístico da carga perdida; não capturar Random diretamente.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
