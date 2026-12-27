# CARTA-GLORIA-17 — Rerrolar combate de tripulação

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `RERROLAR_COMBATE_DE_TRIPULACAO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-17 — Rerrolar combate de tripulação |
| Família | GLORIA |
| Código de efeito | `RERROLAR_COMBATE_DE_TRIPULACAO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `COMBATE_TRIPULACAO,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-18](./carta-gloria-18-rerrolar-combate-de-tripulacao.md), [CARTA-GLORIA-21](./carta-gloria-21-rerrolar-combate-de-tripulacao.md) |
| Pendências de catálogo | nenhuma (G0 `um-ou-todos-impactos-tripulacao` resolvida em 2026-12-27: cancela **1** impacto de tripulação por uso) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Rerrolar combate de tripulação — repetir qualquer quantidade de dados de Liderança próprios ou do oponente em combate de tripulação; no ataque mercante, cancelar impacto na própria tripulação.
- **Comportamento atual:** Executa um novo teste completo de Liderança (`CARTA_GLORIA`) e devolve o teste; não seleciona dados nem altera teste existente.
- **Lacuna a fechar:** Repetir qualquer quantidade de dados de Liderança próprios ou do oponente em combate de tripulação; no ataque mercante, cancelar impacto na própria tripulação (não implementa `EfeitoAtaqueMercante`; sem janela inline).
- **Evidência no código:** `RerrolarCombateDeTripulacao.java`; `Partida` sem janela inline do código; pendência `um-ou-todos-impactos-tripulacao`.

## 1. Solução proposta
- Estender `EfeitoCombate`/máquina de combate de tripulação (`MaquinaCombateTripulacao`/`Tripulacao`) para aceitar a carta na resolução de testes de Liderança, permitindo selecionar qualquer quantidade de dados próprios ou do oponente e repeti-los sobre o teste existente.
- Implementar no ataque mercante o cancelamento de impacto na própria tripulação: capacidade específica (`EfeitoAtaqueMercante` com restrição de local `TRIPULACAO` ou `EfeitoAtaqueMercanteLocal`) integrada em `abrirJanelaGloriaIconesMercante`/`resolverAtaqueMercante`; não executar novo teste completo.
- Remover o comportamento atual de novo teste de Liderança e usar `abrirDecisaoTipada`/`ContinuacaoDecisao` com `dadosSelecionaveis`; consumir a carta.
- Pendência `um-ou-todos-impactos-tripulacao` resolvida (2026-12-27): cancelar **1** impacto de tripulação por uso; registrar a escolha nos testes.

## 2. Como o usuário percebe a mudança
1. Durante um combate de tripulação, após rolar Liderança, o jogador vê 'Usar Rerrolar combate de tripulação' e seleciona os dados (seus ou do oponente) a repetir.
2. A tela mostra os dados originais, os selecionados e a nova rolagem com o resultado atualizado; a carta é descartada.
3. No ataque mercante, a janela de ícones oferece cancelar um impacto de tripulação, e o resumo de dano é atualizado.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de combate de tripulação | Rolagem de Liderança no combate de tripulação | Seleção de dados próprios/oponente e opção da carta; nova rolagem visível. |
| TelaAtaqueMercante | Extensão de janela | Janela de ícones do ataque mercante | Opção de cancelar impacto TRIPULACAO e resumo de dano atualizado. |
| AjudaContextual / CartasJogadorPanel | Extensão informativa | Ajuda e aba de cartas | Explica as duas janelas e o cancelamento no mercante. |

## 4. Plano de implementação

### Fase 1 — Contrato e máquina
- [ ] Adicionar suporte a reservar dados de Liderança em combate de tripulação e nova capacidade/local de cancelamento no ataque mercante.
- [ ] Criar continuação tipada para a seleção de dados e testes unitários da máquina.

### Fase 2 — Estratégia e integração
- [ ] Reescrever `RerrolarCombateDeTripulacao` para atuar sobre o teste existente; integrar no combate de tripulação e na janela mercante.
- [ ] Consumir carta e registrar extra/evento; aplicar a decisão de um/todos os impactos.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate` (dados de tripulação), `TelaAtaqueMercante` e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateTripulacaoCompletoTest`/`MaquinaCombateTripulacaoTest`, `TelaAtaqueMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Combate de tripulação falho com carta | Permite repetir dados próprios/oponente e altera os sucessos; carta descartada. |
| Domínio | Ataque mercante com impacto de tripulação | Cancela 1 (ou todos, conforme decisão) impacto(s) de tripulação e reduz o dano. |
| Domínio | Uso fora da janela/sem carta | Rejeitado ou fluxo normal sem alteração. |
| UI | Seleção de dados e cancelamento | Dados selecionados, rolagem e resumo corretos. |

## 6. Dependências, riscos e decisões de catálogo
- Pendência `um-ou-todos-impactos-tripulacao` resolvida (2026-12-27): cancelar **1** impacto de tripulação por uso.
- Interage com Mestre das armas (imunidade a ser forçado a repetir) e com o novo fluxo de combate de tripulação.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
