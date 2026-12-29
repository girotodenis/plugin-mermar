# CARTA-MISSAO-03 — Carta holandesa de corso

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `CARTA_HOLANDESA_DE_CORSO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-03 — Carta holandesa de corso |
| Família | MISSAO |
| Código de efeito | `CARTA_HOLANDESA_DE_CORSO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`alcance-navios-da-holanda,bonus-com-saque`~~ — ✅ resolvida em 2026-12-27 (D-56): "navios holandeses ignoram o jogador" = **NPCs navais da nação corsária** deixam de rastrear e de gerar encontro/combate com o jogador; **outras nações o tratam como pirata** (NPCs navais das outras nações passam a persegui-lo); o **+3 ouros** é ouro fixo no resumo do ataque mercante, uma vez por ataque, fora do saque |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Carta holandesa de corso — enquanto ativa, navios holandeses ignoram o jogador e ataques a não holandeses recebem +3 ouros; após derrotar navio, descartar a carta completa.
- **Comportamento atual:** Conclui ao derrotar embarcação; +3 ouros em ataque mercante contra outra nação; ganhar recompensa HOLANDA falha a missão.
- **Lacuna a fechar:** Navios holandeses ignorarem o jogador enquanto a missão está ativa (pendência `alcance-navios-da-holanda,bonus-com-saque`).
- **Evidência no código:** `Partida.nacaoCorsaria`, `resolverAtaqueMercante`, `adicionarRecompensa`, `concluirMissoesPorDerrotaEmbarcacao`.

## 1. Solução proposta
- Adicionar hook em `EfeitoMissao`/`Partida` para navios da nação corsária (HOLANDA) ignorarem o jogador enquanto a missão está ativa; integrar nos pontos de encontro/rastreio/caça de NPCs navais dessa nação (não iniciar combate/ataque automático e registrar 'ignora o jogador').
- Confirmar o alcance (`alcance-navios-da-holanda`) e a interação com o bônus de +3 ouros em ataques a outras nações, já implementado em `CartaCorsaria.bonusAtaqueMercante`, conferindo também o saque.
- Manter a falha ao receber recompensa da nação corsária e a conclusão por derrota de embarcação; limpar o efeito ao concluir/falhar.
- Exibir no relatório/status da missão e no histórico quando um navio da nação ignora o jogador.

## 2. Como o usuário percebe a mudança
1. Com a carta de corso ativa, ao encontrar/rastrear um navio HOLANDA, o jogo não inicia combate e mostra 'Navio HOLANDA ignora você (carta de corso)'.
2. Ataques mercantes contra outras nações mostram o bônus de +3 ouros no resumo; ataques contra a própria nação seguem/fracassam conforme a regra.
3. O relatório da missão exibe o efeito ativo e o motivo de falha ao ganhar recompensa de HOLANDA.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Status da missão ativa | Mostra o efeito ativo, o bônus de +3 e a condição de falha. |
| TelaCombate / TelaAtaqueMercante | Extensão de aviso/resultado | Encontro com navio HOLANDA ou ataque mercante | Exibe 'ignorado' e o bônus de ouro no resumo. |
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
| Domínio | Missão ativa + encontro com navio HOLANDA | Navio ignora o jogador; não inicia combate; registro emitido. |
| Domínio | Encontro com navio de outra nação / sem missão | Combate normal; efeito inativo. |
| Domínio | Ataque mercante a outra nação | Bônus de +3 ouros aplicado; ataque à nação corsária sem bônus/falha conforme regra. |
| Domínio | Concluir/falhar ou receber recompensa corsária | Efeito desligado e missão tratada conforme regra. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `alcance-navios-da-holanda,bonus-com-saque`: definir 'ignorar' (não rastrear, não atacar, não ser atacado) e se o +3 vale com saque.~~ ✅ **G0 resolvida em 2026-12-27 (D-56)** (decisão do usuário):
  - **Alcance de "navios holandeses":** **NPCs navais da nação corsária** (aqui HOLANDA) deixam de **rastrear** e de **gerar encontro/combate** com o jogador enquanto a missão estiver ativa, registrando o evento "ignora você"; não há mudança para mercadores.
  - **"Considerado holandês / outras nações o tratam como pirata":** implementar a parte de **"outras nações o tratam como pirata"** — enquanto a missão estiver ativa, NPCs navais das **outras nações** passam a perseguir/caçar o jogador como pirata (alvo elegível mesmo sem recompensa). Não implementar outras regras de nacionalidade (porto, prêmios, recompensas).
  - **Bônus de +3 ouros:** **ouro fixo** somado ao resumo do ataque mercante bem-sucedido contra nação ≠ corsária, **uma vez por ataque**, sem multiplicar por carga e **sem entrar no saque** (não vale para o saque de combate naval).
- Pode interagir com NPCs hostis/guerra e com missão Caçado; evitar que o NPC seja removido indevidamente.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
