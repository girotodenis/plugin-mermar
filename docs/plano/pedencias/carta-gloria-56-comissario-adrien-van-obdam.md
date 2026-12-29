# CARTA-GLORIA-56 — Comissário: Adrien van Obdam

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P2** · código de efeito `COMISSARIO_DE_BORDO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-56 — Comissário: Adrien van Obdam |
| Família | GLORIA |
| Código de efeito | `COMISSARIO_DE_BORDO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-55](./carta-gloria-55-comissario-luis-moreno.md) |
| Pendências de catálogo | `negacao-duvidosa,bonus-por-venda-ou-carga,imunidade-malandragem` — ✅ resolvidas em 2026-12-27: os **+2 ouros são por venda** e o Comissário é **imune a todas as cartas de glória que afetam negativamente carga ou ouro** (ver D-46); `identidade-adrien-van-obdam` — ✅ resolvida em 2026-12-27: dois especialistas distintos com o mesmo nome (ver D-19) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Comissário: Adrien van Obdam — comissário de bordo: recebe 2 ouros extras ao vender mercadorias; nome também aparece no médico G57.
- **Comportamento atual:** Contratação funciona; imunidade a Malandragem funciona via `ImunidadeMalandragemEspecialista` (o alvo não é elegível).
- **Lacuna a fechar:** Receber 2 ouros extras ao vender mercadorias; não há bônus de venda implementado para o comissário.
- **Evidência no código:** `ComissarioDeBordo.java`; `Malandragem.protegidoContraMalandragem`; `Partida.executarVendaPorto` sem regra de comissário.

## 1. Solução proposta
- Adicionar capacidade de venda ao especialista (`EfeitoVendaEspecialista`/`EfeitoEspecialistaVenda`) implementada por `ComissarioDeBordo` e consultada em `Partida.executarVendaPorto`.
- Implementar o bônus de +2 ouros extras ao vender mercadorias, definindo com o manual se é por venda ou por carga (pendência `bonus-por-venda-ou-carga`) e aplicando apenas com o comissário a bordo.
- Manter a imunidade a Malandragem existente (`ImunidadeMalandragemEspecialista`) e registrar o bônus no detalhe da venda/extra.
- Atualizar testes do especialista e eventual metadado de catálogo, sem alterar a imunidade.

## 2. Como o usuário percebe a mudança
1. Na tela de venda, com Comissário a bordo, o resumo mostra uma linha 'Bônus do Comissário: +2 ouros' (por venda ou por carga conforme decisão).
2. O total recebido aumenta sem mudar o preço unitário exibido; o histórico/mensagem registra o bônus.
3. Sem comissário, a venda permanece idêntica; a imunidade a Malandragem continua indicada no cartão do especialista.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaVendaMercadoria | Extensão | Tela de venda no porto | Linha de bônus do Comissário no resumo e detalhe do total. |
| CartasJogadorPanel / CartasCatalogoPanel | Extensão informativa | Cartão do especialista/catálogo | Indica o passivo de venda e a imunidade a Malandragem. |
| AjudaContextual | Tópico VENDA | Ajuda contextual | Explica o bônus e a imunidade. |

## 4. Plano de implementação

### Fase 1 — Capacidade de venda
- [ ] Criar capacidade de bônus de venda de especialista e implementá-la em `ComissarioDeBordo`.
- [ ] Adicionar testes unitários de bônus e imunidade.

### Fase 2 — Integração na venda
- [ ] Em `Partida.executarVendaPorto`, consultar a capacidade e somar o bônus ao total/detalhe.
- [ ] Registrar extra/mensagem e impedir acúmulo indevido.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaVendaMercadoria`, cartão do especialista e ajuda.
- [ ] Cobrir `ComercioPortoTest`, `GloriaEspecialistaTest`/`RegistroEspecialistasTest`, `TelaVendaMercadoriaTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Venda com Comissário | Total recebe +2 conforme decisão (por venda/carga); sem comissário, total atual. |
| Domínio | Imunidade a Malandragem | Alvo com comissário continua inelegível; bônus não interfere. |
| Domínio | Dois comissários/outros especialistas | Não acumula indevidamente; somente passivo aplicável. |
| UI | Resumo da venda | Linha de bônus e total atualizado visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ✅ `identidade-adrien-van-obdam` resolvida em 2026-12-27 (usuário): "Adrien van Obdam" em CARTA-GLORIA-56 (Comissário, P13) e CARTA-GLORIA-57 (Médico, P12) são **dois especialistas distintos** com o mesmo nome; a pendência saiu do catálogo (D-19).
- Pendências `bonus-por-venda-ou-carga,negacao-duvidosa`: confirmar no manual se +2 é por venda ou por carga e a redação exata.
- Manter compatibilidade com `ImunidadeMalandragemEspecialista` e com o fluxo de venda existente.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
