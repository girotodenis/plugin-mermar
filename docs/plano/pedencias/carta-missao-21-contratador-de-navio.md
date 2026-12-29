# CARTA-MISSAO-21 — Contratador de navio

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `CONTRATADOR_DE_NAVIO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-21 — Contratador de navio |
| Família | MISSAO |
| Código de efeito | `CONTRATADOR_DE_NAVIO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`madeira-recomprada,troca-demanda`~~ — ✅ resolvida em 2026-12-28 (D-67): madeira comprada em Old Providence **não é elegível** (sem +3 e não conclui); a **demanda não altera** o bônus; cada venda elegível **oferece decisão** (concluir ou continuar vendendo) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Contratador de navio — em Old Providence, receber 3 ouros extras por carta de madeira vendida e poder concluir a missão a cada venda; tratamento especial da madeira comprada está pendente.
- **Comportamento atual:** Vender MADEIRA em P03 concede +3 ouros por carta e conclui na primeira venda elegível.
- **Lacuna a fechar:** Madeira recomprada e troca de demanda pendentes (pendências `madeira-recomprada,troca-demanda`).
- **Evidência no código:** `Partida.executarVendaPorto`; pendências no catálogo.

## 1. Solução proposta
- Completar `ContratadorDeNavio`: rastrear origem das cargas de MADEIRA compradas (para não bonificar madeira recomprada/ilegítima) e tratar a troca de demanda (`madeira-recomprada,troca-demanda`).
- Manter o bônus de +3 ouros por carta vendida em Old Providence e a conclusão na primeira venda elegível; registrar a origem da madeira e o resultado.
- Integrar com `executarVendaPorto`/registro de origem de carga e com a troca de demanda do porto; atualizar projeção/tela de venda.
- Exibir no relatório/tela de venda o bônus e o motivo de elegibilidade.

## 2. Como o usuário percebe a mudança
1. Na venda em Old Providence com a missão ativa, cada carta de MADEIRA elegível mostra '+3 ouros (Contratador de navio)' no detalhe.
2. Madeira recomprada/trocada é identificada e tratada conforme a regra confirmada (não bonifica ou bonifica com aviso).
3. A primeira venda elegível conclui a missão; o relatório mostra o total e o histórico registra.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaVendaMercadoria | Extensão de detalhe | Tela de venda em P03 | Mostra bônus por carta e elegibilidade da madeira. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Missão ativa/conclusão | Exibe status e regra de encerramento. |
| AjudaContextual | Tópico de missão/venda | Ajuda contextual | Explica o bônus e a madeira elegível. |

## 4. Plano de implementação

### Fase 1 — Regra da madeira
- [ ] Registrar origem da madeira comprada e definir o tratamento de madeira recomprada/troca de demanda conforme manual.
- [ ] Adicionar testes de elegibilidade e bônus.

### Fase 2 — Integração na venda
- [ ] Ajustar `ContratadorDeNavio`/`executarVendaPorto` para considerar origem/demanda e concluir na primeira venda elegível.
- [ ] Registrar extra/evento e evitar bônus em madeira não elegível.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaVendaMercadoria`, relatório e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `ComercioPortoTest`, `TelaVendaMercadoriaTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Vender MADEIRA em P03 com missão | Bônus +3 por carta e conclusão na primeira venda elegível. |
| Domínio | Madeira recomprada | Comportamento confirmado; não aplicar bônus indevido. |
| Domínio | Outra mercadoria/porto/demanda trocada | Sem bônus; valores atuais preservados. |
| UI | Detalhe na venda | Bônus e motivo de elegibilidade visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `madeira-recomprada,troca-demanda`: definir o que é madeira legítima e como a demanda trocada afeta a venda.~~ ✅ **G0 resolvida em 2026-12-28 (D-67)** (decisão do usuário):
  - **Madeira recomprada:** madeira comprada em Old Providence **não é elegível** — sem +3 e não conclui (só a madeira comprada em outros portos bonifica).
  - **Troca de demanda:** a demanda (atual ou trocada) **não altera** o bônus de +3 nem a elegibilidade — o bônus é fixo pela carta.
  - **Conclusão a cada venda:** cada venda de madeira elegível em Old Providence **oferece uma decisão tipada** (concluir agora ou continuar vendendo).
- Interage com demanda do porto e troca de demanda; não duplicar bônus.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
