# CARTA-MISSAO-25 — O perito

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `O_PERITO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-25 — O perito |
| Família | MISSAO |
| Código de efeito | `O_PERITO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`venda-outras-cargas,pontuacao-demanda`~~ — ✅ resolvida em 2026-12-28 (D-68): outras cargas **vendem normalmente** na mesma ação; a **demanda não pontua** (9 ouros fixos por carta); a missão **conclui automaticamente** após a venda elegível |

## Texto da carta e lacuna atual
- **Texto do catálogo:** O perito — vender em Basse-Terre especiarias compradas em Curaçao durante ação de porto, recebendo 9 ouros por carta elegível antes de concluir.
- **Comportamento atual:** Vender ESPECIARIAS originadas de P12 em P06 substitui o preço por 9 ouros e conclui na primeira venda elegível.
- **Lacuna a fechar:** Venda de outras cargas e pontuação de demanda pendentes (pendências `venda-outras-cargas,pontuacao-demanda`).
- **Evidência no código:** `Partida.executarVendaPorto`; `OPerito.java`; pendências no catálogo.

## 1. Solução proposta
- Completar `OPerito`: manter a substituição de preço por 9 ouros para ESPECIARIAS originadas de Curaçao vendidas em Basse-Terre e definir o tratamento de outras cargas/pontuação de demanda (`venda-outras-cargas,pontuacao-demanda`).
- Registrar a origem das especiarias na compra (já usado `origemCarga`) e validar a venda elegível; concluir a missão na primeira venda elegível.
- Implementar a pontuação de demanda confirmada (se a venda em demanda altera o valor/conclusão) e exibir no detalhe da venda.
- Exibir no relatório/tela de venda o preço de 9 ouros e a elegibilidade.

## 2. Como o usuário percebe a mudança
1. Na venda em Basse-Terre, especiarias compradas em Curaçao aparecem com preço '9 ouros (O perito)' no detalhe.
2. Outras cargas/origens mostram o preço normal; a primeira venda elegível conclui a missão e o relatório mostra o resultado.
3. Se a demanda pontuar, o resumo exibe o efeito conforme a regra confirmada.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaVendaMercadoria | Extensão de detalhe | Venda de especiarias em P06 | Mostra preço de 9 ouros e origem elegível. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Conclusão da missão | Exibe resultado e recompensa. |
| AjudaContextual | Tópico de missão/venda | Ajuda contextual | Explica origem e preço especial. |

## 4. Plano de implementação

### Fase 1 — Regra de venda
- [ ] Definir o tratamento de outras cargas e da demanda no manual; ajustar `OPerito`/`ContextoEfeitoMissao`.
- [ ] Adicionar testes de elegibilidade, preço e conclusão.

### Fase 2 — Integração na venda
- [ ] Integrar no `executarVendaPorto` garantindo que origem/preço/conclusão ocorram apenas na venda elegível.
- [ ] Registrar extra/evento e não afetar venda normal de outras cargas.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaVendaMercadoria`, relatório e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `ComercioPortoTest`, `TelaVendaMercadoriaTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Vender especiarias de Curaçao em Basse-Terre | 9 ouros por carta e conclusão da missão. |
| Domínio | Especiarias de outra origem/outra mercadoria/outro porto | Preço normal; não conclui. |
| Domínio | Demanda/outras cargas | Comportamento confirmado sem quebrar a venda normal. |
| UI | Detalhe da venda | Preço especial e origem visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `venda-outras-cargas,pontuacao-demanda`: confirmar se a demanda altera o preço de 9 ou pontua separadamente.~~ ✅ **G0 resolvida em 2026-12-28 (D-68)** (decisão do usuário):
  - **Venda de outras cargas:** na mesma ação de porto, outras cargas **vendem ao preço normal**; só as especiarias elegíveis rendem 9 ouros e concluem.
  - **Pontuação de demanda:** a demanda local **não altera nem pontua** — 9 ouros fixos por carta elegível.
  - **Conclusão:** **automática** após a venda elegível.
- Depende do registro de origem da carga; garantir que compra/troca de demanda não apaguem a elegibilidade indevidamente.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
