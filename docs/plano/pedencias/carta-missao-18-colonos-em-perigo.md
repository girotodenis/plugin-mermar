# CARTA-MISSAO-18 — Colonos em perigo

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `COLONOS_EM_PERIGO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-18 — Colonos em perigo |
| Família | MISSAO |
| Código de efeito | `COLONOS_EM_PERIGO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`combate-sem-vencedor,ordem-atividades-porto`~~ — ✅ resolvida em 2026-12-27 (D-60): no **empate o jogador sobrevive** e a missão **conclui** com 10 ouros; o **combate e a conclusão ocorrem na reivindicação** (ação de porto em P07) e, ao sobreviver, o jogador **permanece em Santo Domingo**, podendo usar as demais atividades de porto no mesmo turno |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Colonos em perigo — após reivindicar, enfrentar grupo com tripulação 2 e Liderança 1; sobreviver conclui com 10 ouros e permite atividades em Santo Domingo.
- **Comportamento atual:** Influência na reivindicação; vencer combate de tripulação conclui e paga 10 ouros.
- **Lacuna a fechar:** Regras de sobrevivência e de atividades em Santo Domingo (pendências `combate-sem-vencedor,ordem-atividades-porto`).
- **Evidência no código:** `Partida.concluirMissaoPorCombateTripulacao`; pendências no catálogo.

## 1. Solução proposta
- Adicionar hooks em `EfeitoMissao`/`Partida` para `COLONOS_EM_PERIGO`: combate de tripulação contra grupo com tripulação 2/Liderança 1; tratar 'sobreviver' e combate sem vencedor conforme `combate-sem-vencedor`.
- Implementar a permissão de atividades em Santo Domingo após sobreviver (`ordem-atividades-porto`): liberar/registrar benefício no estado da missão e integrar no porto (`AcaoPorto`/`Partida`).
- Concluir pagando 10 ouros ao sobreviver; registrar atributos do adversário e desfecho.
- Exibir no relatório e nas ações de porto o benefício/restrição.

## 2. Como o usuário percebe a mudança
1. Ao reivindicar Colonos em perigo, o relatório mostra o grupo adversário (tripulação 2, Liderança 1).
2. Após sobreviver ao combate de tripulação, a tela informa a conclusão (10 ouros) e que atividades em Santo Domingo estão liberadas.
3. Se o combate empatar/sem vencedor, a tela mostra o tratamento confirmado.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de combate de tripulação | Combate da missão | Adversário fixo e resultado de sobrevivência. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Reivindicação/conclusão | Mostra adversário, 10 ouros e benefício. |
| PainelAcaoPortoModal / AcoesPanel | Extensão de porto | Santo Domingo | Indica atividades liberadas/bloqueadas conforme missão. |

## 4. Plano de implementação

### Fase 1 — Combate e sobrevivência
- [ ] Definir no domínio o adversário 2/1 e o critério de sobrevivência (incluindo empate).
- [ ] Implementar em `ColonosEmPerigo`/`Partida` e adicionar testes.

### Fase 2 — Benefício em Santo Domingo
- [ ] Modelar e integrar o benefício/atividades em Santo Domingo no fluxo de porto.
- [ ] Limpar ao concluir/falhar e registrar eventos.

### Fase 3 — UI e testes
- [ ] Atualizar telas de combate/relatório/porto e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `CombateTripulacaoCompletoTest`, `RegraAcoesTurnoTest`, `PainelAcaoPortoModalTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Combate contra 2/1 | Sobreviver → conclui com 10 ouros e ativa atividades em Santo Domingo; derrota não. |
| Domínio | Empate/sem vencedor | Regra confirmada aplicada; sem efeito indevido. |
| Domínio | Sem missão | Porto não alterado; estado normal. |
| UI | Porto e relatório | Benefício e resultado visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `combate-sem-vencedor,ordem-atividades-porto`: definir 'sobreviver' vs 'vencer' e exatamente quais atividades em Santo Domingo.~~ ✅ **G0 resolvida em 2026-12-27 (D-60)** (decisão do usuário):
  - **Sobreviver x vencer:** "sobreviver" **inclui o empate sem vencedor** — se o combate de tripulação terminar empatado, o jogador **sobrevive** e a missão **conclui** com os 10 ouros (não há morte nem nova tentativa).
  - **Ordem das atividades de porto:** o **combate e a conclusão ocorrem na reivindicação** (a ação de porto em P07 com o teste de Influência); ao sobreviver o jogador **permanece em Santo Domingo** e pode usar as **demais atividades de porto** no mesmo turno — a atividade `MISSAO` fica marcada como usada, as outras não.
- Interage com atividades de porto já usadas e bloqueios; limpar o benefício corretamente.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
