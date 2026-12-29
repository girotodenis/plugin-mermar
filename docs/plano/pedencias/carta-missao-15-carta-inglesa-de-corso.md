# CARTA-MISSAO-15 — Carta inglesa de corso

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `CARTA_INGLESA_DE_CORSO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-15 — Carta inglesa de corso |
| Família | MISSAO |
| Código de efeito | `CARTA_INGLESA_DE_CORSO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`alcance-navios-da-inglaterra,bonus-com-saque`~~ — ✅ resolvida em 2026-12-27 **por analogia à D-56** (mesma redação da carta holandesa): NPCs navais da nação corsária ignoram o jogador; outras nações o tratam como pirata; **+3 ouros** fixo no resumo do ataque mercante, fora do saque |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Carta inglesa de corso — enquanto ativa, navios ingleses ignoram o jogador e ataques a não ingleses recebem +3 ouros; após derrotar navio, descartar a carta completa.
- **Comportamento atual:** Conclui ao derrotar embarcação; +3 em ataque mercante contra outra nação; recompensa INGLATERRA falha a missão.
- **Lacuna a fechar:** Navios ingleses ignorarem o jogador (pendência `alcance-navios-da-inglaterra,bonus-com-saque`).
- **Evidência no código:** `Partida.nacaoCorsaria`, `resolverAtaqueMercante`, `adicionarRecompensa`.

## 1. Solução proposta
- Adicionar hook em `EfeitoMissao`/`Partida` para navios da nação corsária (INGLATERRA) ignorarem o jogador enquanto a missão está ativa; integrar nos pontos de encontro/rastreio/caça de NPCs navais dessa nação (não iniciar combate/ataque automático e registrar 'ignora o jogador').
- Confirmar o alcance (`alcance-navios-da-inglaterra`) e a interação com o bônus de +3 ouros em ataques a outras nações, já implementado em `CartaCorsaria.bonusAtaqueMercante`, conferindo também o saque.
- Manter a falha ao receber recompensa da nação corsária e a conclusão por derrota de embarcação; limpar o efeito ao concluir/falhar.
- Exibir no relatório/status da missão e no histórico quando um navio da nação ignora o jogador.

## 2. Como o usuário percebe a mudança
1. Com a carta de corso ativa, ao encontrar/rastrear um navio INGLATERRA, o jogo não inicia combate e mostra 'Navio INGLATERRA ignora você (carta de corso)'.
2. Ataques mercantes contra outras nações mostram o bônus de +3 ouros no resumo; ataques contra a própria nação seguem/fracassam conforme a regra.
3. O relatório da missão exibe o efeito ativo e o motivo de falha ao ganhar recompensa de INGLATERRA.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Status da missão ativa | Mostra o efeito ativo, o bônus de +3 e a condição de falha. |
| TelaCombate / TelaAtaqueMercante | Extensão de aviso/resultado | Encontro com navio INGLATERRA ou ataque mercante | Exibe 'ignorado' e o bônus de ouro no resumo. |
| TabuleiroPanel / AjudaContextual | Extensão informativa | Tabuleiro e ajuda | Explica quais navios ignoram o jogador e como a missão falha. |

## 4. Plano de implementação

### Fase 1 — Regra e hook
- [ ] Adicionar hook de 'navio da nação corsária ignora jogador' em `EfeitoMissao`/`ContextoEfeitoMissao` e implementá-lo em `CartaCorsaria`.
- [ ] Adicionar testes do hook, do bônus de +3 e da falha por recompensa.

### Fase 2 — Integração no encontro/NPC
- [ ] Integrar no fluxo de encontro/rastreio/caça de NPCs navais em `Partida`/`EventoNpc`, suprimindo o combate quando a nação casar e registrando evento.
- [ ] Conferir o bônus no saque/ataque mercante e limpar o efeito ao concluir/falhar.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaRelatorioMissao`/`TelaResolucaoMissao`, `TelaCombate`, `TelaAtaqueMercante` e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `EventoNpcTest`, `RastreioMercanteTest`/`AtaqueMercante...`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Missão ativa + encontro com navio INGLATERRA | Navio ignora o jogador; não inicia combate; registro emitido. |
| Domínio | Encontro com navio de outra nação / sem missão | Combate normal; efeito inativo. |
| Domínio | Ataque mercante a outra nação | Bônus de +3 ouros aplicado; ataque à nação corsária sem bônus/falha conforme regra. |
| Domínio | Concluir/falhar ou receber recompensa corsária | Efeito desligado e missão tratada conforme regra. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `alcance-navios-da-inglaterra,bonus-com-saque`: definir 'ignorar' (não rastrear, não atacar, não ser atacado) e se o +3 vale com saque.~~ ✅ **G0 resolvida em 2026-12-27 por analogia à D-56** (a carta tem a mesma redação da CARTA-MISSAO-03, decidida pelo usuário): **NPCs navais da nação corsária (Inglaterra)** deixam de rastrear e de gerar encontro/combate com o jogador dono da missão (evento "ignora você"); NPCs navais das **outras nações** passam a persegui-lo **como pirata**; o **+3 ouros** é **ouro fixo** no resumo do ataque mercante bem-sucedido contra nação ≠ Inglaterra, uma vez por ataque, **fora do saque**.
- Pode interagir com NPCs hostis/guerra e com missão Caçado; evitar que o NPC seja removido indevidamente.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
