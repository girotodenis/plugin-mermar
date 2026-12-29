# CARTA-MISSAO-10 — Reunir poder

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `REUNIR_PODER`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-10 — Reunir poder |
| Família | MISSAO |
| Código de efeito | `REUNIR_PODER` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`identificar-alerta-pirata,movimento-controle,expressao-reivindicacao`~~ — ✅ resolvida em 2026-12-27 (D-54): "Alerta Pirata" = **qualquer NPC pirata em jogo** (o primeiro na ordem); move para a zona do jogador apenas se estiver na **mesma zona ou adjacente**; **decisão no início do combate** (lutar com o NPC pirata ou com o próprio navio; se o NPC for derrotado, o combate continua com o navio próprio); reivindicação exige **ao menos uma recompensa**, sem teste |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Reunir poder — derrotar embarcação naval com direito a saque; pode usar o navio Alerta Pirata no combate e continuar com o próprio navio se ele for derrotado.
- **Comportamento atual:** Conclui ao derrotar pirata/embarcação pela máquina genérica; sem perícia e sem ouro de missão.
- **Lacuna a fechar:** Usar o navio Alerta Pirata no combate e continuar com o próprio navio se ele for derrotado (pendências `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao`).
- **Evidência no código:** `Partida.concluirMissoesPorDerrotaEmbarcacao`; `ReunirPoder.java`; pendências no catálogo.

## 1. Solução proposta
- Integrar o navio Alerta Pirata (`NPC_ALERTA_PIRATA`) como combatente alternativo do jogador na missão `REUNIR_PODER`, definindo identificação/controle/movimento e expressão da reivindicação (pendências `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao`).
- Na máquina de combate naval, permitir que o jogador lute usando o navio Alerta Pirata; se ele for derrotado, o jogador continua com o próprio navio (não perde o capitão/navio).
- Ajustar reivindicação/conclusão para refletir o requisito (ao menos uma recompensa) e registrar a expressão/estado; limpar ao concluir/falhar.
- Exibir no combate que o Alerta Pirata está disponível e no relatório da missão.

## 2. Como o usuário percebe a mudança
1. Com Reunir poder ativa, a tela de combate mostra o navio Alerta Pirata como opção de embarcação para lutar.
2. Se o Alerta Pirata for derrotado, a tela informa que o jogador continua com seu próprio navio; se vencer, a missão conclui.
3. O relatório/status da missão mostra a recompensa exigida e o resultado.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de participante/aliado | Combate naval com missão ativa | Exibe Alerta Pirata como opção de luta e o resultado de retomada. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Reivindicação/status | Mostra requisito e efeito de usar o Alerta Pirata. |
| AjudaContextual | Tópico de missão/combate | Ajuda contextual | Explica o navio alternativo e a consequência de derrota. |

## 4. Plano de implementação

### Fase 1 — Modelagem
- [ ] Definir no catálogo/manual como identificar o Alerta Pirata, quem o controla e como ele se move/participa; modelar no combate/estado.
- [ ] Implementar em `ReunirPoder`/`ContextoEfeitoMissao` a disponibilidade e o requisito.

### Fase 2 — Integração no combate
- [ ] Permitir escolher/usar o Alerta Pirata no combate e retomar o navio próprio em caso de derrota, sem eliminar o jogador.
- [ ] Registrar eventos e limpar estado ao concluir/falhar.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, relatório de missão e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `CombateNavalTest`, `CombateTripulacao...`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Missão ativa | Alerta Pirata disponível no combate; derrotá-lo não elimina o jogador; vitória conclui. |
| Domínio | Sem missão/sem direito | Alerta Pirata não aparece; requisito de recompensa validado na reivindicação. |
| Domínio | Saude/limpeza | Alerta Pirata não é tratado como NPC hostil nem vaza para saque. |
| UI | Opção/participante | Alerta Pirata e resultado visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `identificar-alerta-pirata,movimento-controle,expressao-reivindicacao`: confirmar no manual antes de fixar identificação/controle.~~ ✅ **G0 resolvida em 2026-12-27 (D-54)** (o `docs/missoes.md` §10 não fecha a regra; decisão do usuário):
  - **"Alerta Pirata":** **qualquer NPC pirata em jogo** — o primeiro ativo na ordem dos NPCs (não é um NPC fixo do rumor "O estoque pirata").
  - **Movimento:** o NPC pirata é movido para a zona marítima do jogador **somente se já estiver nessa zona ou em zona adjacente**; caso contrário a opção não é oferecida.
  - **Controle:** **decisão tipada no início do combate naval** do dono da missão (`ContinuacaoDecisao`), escolhendo lutar com o NPC pirata (atributos/perícias dele; quem controla o NPC é o jogador dono da missão) ou com o próprio navio; se o NPC pirata for derrotado, o **combate continua com o navio próprio** na mesma batalha.
  - **Reivindicação:** exige **ao menos uma recompensa**, de qualquer nação, **sem teste de perícia** (mantém o catálogo atual).
- Cuidar para não confundir o Alerta Pirata com NPC pirata genérico nem duplicar participante no combate.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
