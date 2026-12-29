# CARTA-GLORIA-52 — Ele foi por ali

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `ELE_FOI_POR_ALI`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-52 — Ele foi por ali |
| Família | GLORIA |
| Código de efeito | `ELE_FOI_POR_ALI` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Ele foi por ali — depois de encontrar um NPC, evitar a batalha e, opcionalmente, mover esse NPC a uma zona marítima adjacente.
- **Comportamento atual:** Move o primeiro NPC encontrado (qualquer categoria) para a primeira zona adjacente.
- **Lacuna a fechar:** Evitar a batalha após encontrar um NPC e, opcionalmente, mover esse NPC a uma zona adjacente; alvo/direção automáticos e sem vínculo com o encontro.
- **Evidência no código:** `EleFoiPorAli.java`; sem consumidor no fluxo de encontro de NPC.

## 1. Solução proposta
- Adicionar hook no encontro com NPC (rastreio/movimento/início de turno que inicia combate contra NPC): oferecer ao dono da carta evitar a batalha e, opcionalmente, mover esse NPC para uma zona adjacente.
- Modelar a escolha: 'Evitar batalha' + zona adjacente opcional; usar `Partida` para cancelar o combate e mover o NPC alvo específico (não o primeiro NPC qualquer) via `ContextoEfeitoGloria.moverNpc`.
- Substituir o comportamento atual (primeiro NPC/primeira zona adjacente) por alvo real do encontro; registrar no histórico e consumir carta.
- Garantir que após evitar, o jogador não seja imediatamente re-encontrado/re-rastreado no mesmo passo.

## 2. Como o usuário percebe a mudança
1. Quando um NPC é encontrado e o combate vai começar, o jogador com a carta vê 'Ele foi por ali: evitar batalha?'.
2. A tela permite escolher uma zona adjacente para mover o NPC (ou não mover) e confirma; o tabuleiro atualiza a posição.
3. O combate é cancelado e o histórico registra; recusando, o combate segue normal.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoDecisaoGloria (novo) / TelaCombate | Diálogo pré-combate | Antes de abrir combate com NPC | Oferece evitar batalha e escolher movimento opcional. |
| DialogoEscolhaNpc / TabuleiroPanel | Diálogo/submenu | Tabuleiro | Lista zonas adjacentes para mover o NPC alvo e atualiza o mapa. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica o gatilho e o movimento opcional. |

## 4. Plano de implementação

### Fase 1 — Estratégia e alvo
- [ ] Reescrever `EleFoiPorAli` para cancelar o encontro com o NPC alvo e mover opcionalmente para zona adjacente escolhida.
- [ ] Adicionar testes de alvo correto, adjacência e recusa.

### Fase 2 — Integração no encontro NPC
- [ ] Inserir a decisão antes do combate nos pontos de encontro/rastreio/início de turno de NPC; usar continuação tipada.
- [ ] Registrar evento e evitar reencontro no mesmo passo.

### Fase 3 — UI e testes
- [ ] Criar/reutilizar diálogo pré-combate e seleção de zona; atualizar tabuleiro/ajuda.
- [ ] Cobrir `GloriaCartasTest`, `EventoNpcTest`, `CombateNavalTest`, `TabuleiroPanelVisaoTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Encontro com NPC + carta | Evita combate e, se escolhido, move o NPC uma zona adjacente; carta descartada. |
| Domínio | Sem zona adjacente ou recusa | Combate normal; sem efeito. |
| Domínio | NPC em outra zona/não alvo | Nenhum outro NPC é movido; estado coerente. |
| UI | Diálogo e tabuleiro | Opções, zonas adjacentes e posição atualizada visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Evitar loop de reencontro e interação com NPCs que caçam (ex.: missão Caçado); confirmar se pode mover para zona com porto/jogador.
- Respeitar a exclusividade de `DecisaoPendente` se o encontro ocorrer junto com outra decisão.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
