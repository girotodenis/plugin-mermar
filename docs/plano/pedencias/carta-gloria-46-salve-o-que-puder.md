# CARTA-GLORIA-46 — Salve o que puder

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P2** · código de efeito `SALVE_O_QUE_PUDER`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-46 — Salve o que puder |
| Família | GLORIA |
| Código de efeito | `SALVE_O_QUE_PUDER` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Salve o que puder — imediatamente após vencer batalha naval ou ataque mercante, reparar até três pontos de dano, incluindo canhões ou tripulação; pode ser usada ao ser adquirida.
- **Comportamento atual:** Repara até 3 pontos de dano via `repararDanosJogador` (ordem CASCO, CARGA, MASTROS, CANHOES, TRIPULACAO).
- **Lacuna a fechar:** Gatilho "imediatamente após vencer batalha naval ou ataque mercante" e janela "pode ser usada ao ser adquirida" não são modelados; o efeito de reparo em si funciona.
- **Evidência no código:** `SalveOQuePuder.java`; `Partida` sem janela específica de uso após vitória/ao receber.

## 1. Solução proposta
- Adicionar gatilho pós-vitória em `finalizarCombateAtual` (batalha naval) e `resolverAtaqueMercante` (ataque vencido) para oferecer a carta; criar também janela 'ao adquirir' (compra/ganho) via decisão.
- Implementar escolha de até 3 pontos de dano entre locais (`CASCO`, `CARGA`, `MASTROS`, `CANHOES`, `TRIPULACAO`), respeitando o texto; substituir a reparação em ordem fixa de `repararDanosJogador`.
- Registrar reparo detalhado, consumir carta e validar que só é usável nas janelas corretas; a janela 'ao receber' não deve bloquear o jogo.
- Usar `abrirDecisaoTipada`/`ContinuacaoDecisao` para seleção dos locais/pontos e atualizar projeção/UI.

## 2. Como o usuário percebe a mudança
1. Ao vencer uma batalha naval ou ataque mercante, o jogador vê 'Usar Salve o que puder para reparar até 3 pontos'.
2. A tela lista os locais danificados e permite distribuir até 3 reparos; ao confirmar, as barras são atualizadas e o histórico mostra os reparos.
3. Ao receber a carta, a mesma opção aparece como janela imediata; sem danos ou fora da janela, mostra o motivo.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate / TelaAtaqueMercante | Extensão de resultado | Vitória em combate naval/ataque mercante | Botão/decisão para reparar e resumo dos pontos. |
| DialogoDecisaoGloria / DialogoReparoGloria (novo) | Diálogo | Sobreposição ao resultado | Seleção dos locais e distribuição de até 3 reparos. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica as janelas de pós-vitória e ao receber. |

## 4. Plano de implementação

### Fase 1 — Reparo escolhido
- [ ] Criar operação de reparo com distribuição escolhida (até 3 pontos) e implementar `SalveOQuePuder`.
- [ ] Adicionar testes de distribuição, limite e locais incluindo canhões/tripulação.

### Fase 2 — Gatilhos e decisão
- [ ] Integrar pós-vitória em combate naval/ataque mercante e janela de aquisição de carta; abrir decisão tipada.
- [ ] Consumir carta e registrar extra/evento; evitar oferta em derrota/empate.

### Fase 3 — UI e testes
- [ ] Atualizar telas de resultado, criar/reutilizar diálogo de reparo e atualizar ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateNavalTest`, `RastreioMercanteTest`/`AtaqueMercante...`, `TelaCombateTest`, `TelaAtaqueMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Vitória com 3+ danos | Permite distribuir até 3 reparos, incluindo CANHOES/TRIPULACAO; carta descartada. |
| Domínio | Derrota/fora da janela | Rejeita com motivo; nada muda. |
| Domínio | Ao receber a carta | Janela imediata oferece reparo; recusar mantém a carta. |
| UI | Seleção de reparos | Locais, pontos e barras atualizadas visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Definir se o jogador deve distribuir obrigatoriamente ou pode escolher menos pontos/locais e como interage com limite de tripulação.
- Janela 'ao receber' pode ocorrer durante compra/draft; garantir que não trave o fluxo nem crie decisão concorrente.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
