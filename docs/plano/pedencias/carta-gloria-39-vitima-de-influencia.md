# CARTA-GLORIA-39 — Vítima de influência

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `VITIMA_DE_INFLUENCIA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-39 — Vítima de influência |
| Família | GLORIA |
| Código de efeito | `VITIMA_DE_INFLUENCIA` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo`; regra da carta §6 esclarecida em 2026-12-27: **alvo** = o jogador que venceu; **nação** = a da embarcação derrotada; **gatilho** = derrota de navio naval NPC ou ataque mercante concluído (ver D-27) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Vítima de influência — após outro jogador derrotar navio naval ou concluir ataque mercante, atribuir ao alvo recompensa adicional associada à embarcação derrotada.
- **Comportamento atual:** Adiciona 1 recompensa a um outro jogador no mar; nação = primeira recompensa do alvo, senão nação do porto do usuário, senão INGLATERRA; alvo é o primeiro outro jogador no mar.
- **Lacuna a fechar:** Gatilho "após outro jogador derrotar navio naval ou concluir ataque mercante"; associação da recompensa à embarcação derrotada e escolha de alvo não são modeladas.
- **Evidência no código:** `VitimaDeInfluencia.java`; sem gatilho em derrota de NPC/ataque mercante.

## 1. Solução proposta
- Adicionar gatilho após outro jogador derrotar navio naval (NPC/jogador conforme regra) ou concluir ataque mercante: identificar o alvo elegível e a embarcação derrotada e oferecer ao dono da carta escolher o alvo.
- Modelar a recompensa adicional associada à embarcação derrotada: determinar a nação a partir da embarcação/NPC (em vez de fallback atual) e adicionar 1 recompensa ao alvo via `ContextoEfeitoGloria.adicionarRecompensa`, registrando a origem.
- Substituir o alvo automático `GloriaApoio.outroJogador` por decisão tipada quando houver mais de um elegível; rejeitar uso fora do gatilho.
- Definir nação/alvo conforme manual/catálogo e refletir em eventos/histórico.

## 2. Como o usuário percebe a mudança
1. Após outro jogador derrotar um navio naval ou concluir um ataque mercante, o dono de Vítima de influência recebe a decisão de escolher o jogador que receberá a recompensa.
2. A tela lista os alvos elegíveis e mostra a nação/recompensa que será adicionada; ao confirmar, o alvo vê o aumento na trilha de recompensa.
3. Sem alvo elegível ou fora do gatilho, a carta não pode ser usada e mostra o motivo.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoSelecaoJogador (novo) / TelaResolucaoGloria | Diálogo/decisão | Após derrota de navio/ataque mercante de outro jogador | Lista alvos, nação e confirmação. |
| TelaCombate / TelaAtaqueMercante | Extensão de resultado | Resultado do combate/ataque | Aviso/entrada para usar a carta. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica o gatilho e a recompensa associada. |

## 4. Plano de implementação

### Fase 1 — Gatilho e regra
- [ ] Mapear os pontos de derrota de navio naval e conclusão de ataque mercante em `Partida` e definir alvo/nação conforme catálogo.
- [ ] Reescrever `VitimaDeInfluencia` para receber alvo da decisão e aplicar recompensa correta.

### Fase 2 — Decisão e integração
- [ ] Abrir decisão tipada após o gatilho, validar alvos e aplicar `adicionarRecompensa`/evento.
- [ ] Registrar extra/resolução e consumir a carta.

### Fase 3 — UI e testes
- [ ] Criar/reutilizar seleção de jogador e atualizar telas de resultado/ajuda.
- [ ] Cobrir `GloriaCartasTest`, `EventoNpcTest`/`CombateNavalTest` (derrota NPC), `AtaqueMercante...`, `TelaAtaqueMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Outro jogador vence navio naval/ataque mercante | Decisão oferecida; alvo recebe +1 recompensa da nação correta. |
| Domínio | Múltiplos alvos | Escolha respeitada; nenhum alvo fora da regra recebe. |
| Domínio | Fora do gatilho / sem carta | Rejeitado ou trilha inalterada. |
| UI | Seleção de alvo | Lista, nação e resultado visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ✅ Esclarecido em 2026-12-27 (usuário): "navio naval" = navio naval **NPC**; a recompensa vai para o **jogador vencedor** (quem derrotou o navio naval NPC ou concluiu o ataque mercante) e a **nação** é a da **embarcação derrotada**; o gatilho é a derrota de navio naval NPC ou o ataque mercante concluído (ver D-27).
- Respeitar limites da trilha de recompensa e não disparar quando o próprio dono for o alvo/vencedor.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
