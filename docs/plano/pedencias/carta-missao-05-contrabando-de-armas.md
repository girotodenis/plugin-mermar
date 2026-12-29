# CARTA-MISSAO-05 — Contrabando de armas

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `CONTRABANDO_DE_ARMAS`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-05 — Contrabando de armas |
| Família | MISSAO |
| Código de efeito | `CONTRABANDO_DE_ARMAS` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`destino-missao-armas-na-falha,pagamento-capacidade`~~ — ✅ resolvida em 2026-12-28 (D-64): na falha do teste de entrega a **missão fracassa e as armas saem do porão**; o jogador **volta ao mar** (zona de Trinidad); o pagamento usa a **capacidade atual** do navio |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Contrabando de armas — transportar armas a Trinidad ocupando toda a capacidade; em ação de porto em Trinidad, sucesso em Influência concede 5 ouros por espaço de carga.
- **Comportamento atual:** Ação de porto P14→P16; Influência na reivindicação; conclusão paga 5 × capacidade de carga.
- **Lacuna a fechar:** Carga de armas ocupando toda a capacidade do navio não é modelada (pendências `destino-missao-armas-na-falha,pagamento-capacidade`).
- **Evidência no código:** `Partida.concluirMissaoPorto`/`ouroConclusaoMissao`; sem entidade de carga de armas.

## 1. Solução proposta
- Modelar a carga de armas como carga especial de missão que ocupa toda a capacidade do navio enquanto ativa (entidade/estado de carga de missão ou carta de carga marcada); impedir outras cargas quando aplicável.
- Ajustar reivindicação/conclusão: em ação de porto em Trinidad (P16), Influência com sucesso paga 5 ouros por espaço de carga ocupado; definir o destino da carga de armas em falha (pendência `destino-missao-armas-na-falha`) e refletir em `ouroConclusaoMissao`.
- Atualizar projeção/telas para mostrar a carga de armas e a capacidade ocupada; bloquear compras/vendas que violem a regra.
- Registrar no relatório a origem/destino e o cálculo do pagamento.

## 2. Como o usuário percebe a mudança
1. Ao reivindicar Contrabando de armas, o inventário/porão mostra 'Armas da missão: ocupa toda a capacidade' e não permite carregar outras cargas.
2. Na conclusão em Trinidad, o relatório exibe o teste de Influência, os espaços de carga e o total (5 ouros por espaço).
3. Em falha/descarte, o jogador vê o que aconteceu com as armas e a capacidade é liberada.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| CartasJogadorPanel | Extensão de aba de carga | Porão do jogador | Mostra a carga especial de armas e a capacidade ocupada. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de resultado | Reivindicação/conclusão | Exibe cálculo por espaço e destino das armas. |
| TelaCompraMercadoria / TelaVendaMercadoria | Extensão de bloqueio/aviso | Porto | Impede/avisa cargas incompatíveis com a capacidade ocupada. |

## 4. Plano de implementação

### Fase 1 — Carga especial
- [ ] Definir no domínio como as armas ocupam a capacidade (marcador de missão vs carta de carga) e persistir no estado da missão/jogador.
- [ ] Implementar bloqueio de outras cargas e liberação em falha/conclusão.

### Fase 2 — Pagamento e fluxo
- [ ] Ajustar conclusão em P16 para pagar 5 × capacidade ocupada e registrar os detalhes no extra.
- [ ] Integrar com compra/venda e porto, sem duplicar pagamento.

### Fase 3 — UI e testes
- [ ] Atualizar `CartasJogadorPanel`, telas de compra/venda, relatório e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `ComercioPortoTest`, `CartasJogadorPanelTest`, `TelaRelatorioMissaoTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Reivindicar Contrabando de armas | Capacidade total ocupada pelas armas; compra de outras cargas bloqueada. |
| Domínio | Concluir em P16 com Influência | Paga 5 × capacidade de carga; armas removidas. |
| Domínio | Falha/descarte | Armas tratadas conforme decisão; capacidade liberada; sem pagamento indevido. |
| UI | Porão e relatório | Carga especial, capacidade e cálculo visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `destino-missao-armas-na-falha,pagamento-capacidade`: confirmar se as armas são cartas reais ou marcador e quem paga a capacidade (inclui modificações de porão?).~~ ✅ **G0 resolvida em 2026-12-28 (D-64)** (decisão do usuário):
  - **Destino na falha:** a missão **fracassa (descartada)** e as **armas saem do porão** (recebida a recompensa espanhola do texto-fonte).
  - **Posição após a falha:** "voltar ao mar" = o navio vai para a **zona marítima de Trinidad (P16)**.
  - **Pagamento:** 5 ouros por espaço de carga usando a **capacidade atual** do navio (com modificações de porão).
- Interage com venda/compra e troca de demanda; evitar bloqueio permanente após falha.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
