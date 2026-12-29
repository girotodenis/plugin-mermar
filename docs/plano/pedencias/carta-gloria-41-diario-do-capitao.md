# CARTA-GLORIA-41 — Diário do capitão

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `DIARIO_DO_CAPITAO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-41 — Diário do capitão |
| Família | GLORIA |
| Código de efeito | `DIARIO_DO_CAPITAO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `COMBATE_TRIPULACAO,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-45](./carta-gloria-45-diario-do-capitao.md) |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Diário do capitão — depois de ataque mercante ou batalha de abordagem, mover o navio naval mais próximo uma zona na direção escolhida; pode ser usada ao ser recebida.
- **Comportamento atual:** Move o primeiro NPC naval encontrado para a primeira zona adjacente; não escolhe o navio mais próximo nem a direção.
- **Lacuna a fechar:** Regra do texto: após ataque mercante ou batalha de abordagem, mover o navio naval mais próximo uma zona na direção escolhida; janela "pode ser usada ao ser recebida" não existe.
- **Evidência no código:** `DiarioDoCapitao.java`; `Partida` sem janela de uso ao receber; sem gatilho pós-batalha.

## 1. Solução proposta
- Adicionar gatilho pós-ataque mercante/batalha de abordagem (fim de `resolverAtaqueMercante`/`finalizarCombateAtual`) e janela 'ao receber' para oferecer o Diário do capitão.
- Implementar escolha do navio naval mais próximo e da direção (zona adjacente): consultar `Partida.npcs()`/`ZonaMaritima`, calcular o mais próximo e abrir decisão com zonas adjacentes; mover exatamente uma zona via `ContextoEfeitoGloria.moverNpc`.
- Substituir o comportamento atual (primeiro NPC + primeira zona adjacente) por seleção real; consumir a carta e implementar a janela de uso imediato ao receber (decisão pós-ganho).
- Registrar movimento no histórico/evento e atualizar o tabuleiro/projeção.

## 2. Como o usuário percebe a mudança
1. Ao terminar um ataque mercante ou batalha de abordagem, o jogador com a carta vê a opção 'Usar Diário do capitão'.
2. A tela mostra o navio naval mais próximo e as zonas adjacentes; o jogador escolhe a direção e confirma; o NPC se move uma zona.
3. Ao receber a carta (compra/efeito), aparece a janela 'Usar agora?' com a mesma escolha; recusando, ela permanece na mão.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaAtaqueMercante / TelaCombate | Extensão de resultado | Resultado de ataque mercante/batalha de abordagem | Botão/entrada 'Usar Diário do capitão'. |
| DialogoEscolhaNpc (novo) | Diálogo de movimento | Tabuleiro/controller | Mostra o NPC naval mais próximo, zonas adjacentes e confirmação. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica a janela pós-batalha e o uso ao receber. |

## 4. Plano de implementação

### Fase 1 — Efeito e seleção
- [ ] Implementar cálculo do navio naval mais próximo/direções e reescrever `DiarioDoCapitao` para receber escolha via decisão.
- [ ] Adicionar testes de escolha, adjacência e ausência de NPC.

### Fase 2 — Gatilhos
- [ ] Integrar nos pontos de fim de ataque mercante/abordagem e no recebimento de carta (compra/efeito), com decisão tipada e janela imediata.
- [ ] Mover o NPC e registrar evento; consumir a carta.

### Fase 3 — UI e testes
- [ ] Criar/reutilizar diálogo de escolha de NPC/direção e atualizar resultado/ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateNavalTest`, `RastreioMercanteTest`/`AtaqueMercante...`, `TelaCombateTest`, `TelaAtaqueMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Após ataque mercante/abordagem com carta | Janela oferecida; mover o NPC mais próximo 1 zona na direção escolhida. |
| Domínio | Ao receber a carta | Janela imediata; recusar mantém a carta. |
| Domínio | Sem NPC naval | Nenhuma opção de movimento; nada é alterado. |
| UI | Escolha de NPC/direção | Nomes, zonas adjacentes e resultado visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Definir 'mais próximo' (distância no mapa/rota) e se pode mover para zona com jogador/porto; pendências de catálogo.
- Evitar mover o NPC errado em zonas com vários navais; ordenar critério de desempate.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
