# CARTA-GLORIA-42 — Suborno no mar

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `SUBORNO_NO_MAR`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-42 — Suborno no mar |
| Família | GLORIA |
| Código de efeito | `SUBORNO_NO_MAR` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `FORA_COMBATE,COMBATE_NAVAL` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ✅ `participante-pagador,consequencias` resolvidas em 2026-12-27: **o dono da carta** paga os 5 ouros; a batalha é **cancelada sem recompensa/glória extra** (o NPC permanece na zona e a carta é descartada); o gatilho é **qualquer NPC hostil** que iniciaria combate com o jogador (ver D-31) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Suborno no mar — antes de combater um NPC, pagar 5 ouros para evitar a batalha.
- **Comportamento atual:** `SubornoNoMar.java` exige e debita 5 ouros e devolve `batalhaEvitada=true`; nenhum consumidor lê esse campo.
- **Lacuna a fechar:** Evitar de fato a batalha contra NPC; não há gatilho/janela de decisão antes do combate que consome o suborno.
- **Evidência no código:** `SubornoNoMar.java`; `Partida` sem consumidor de `batalhaEvitada`; flag não persiste em estado.

## 1. Solução proposta
- Adicionar gancho pré-combate em `Partida` quando um NPC (naval/pirata) for encontrado/rastreado e o combate for iniciado: oferecer ao dono da carta a decisão 'Pagar 5 ouros para evitar a batalha' antes de `iniciarCombate`/`iniciarCombateNaval`.
- Consumir de fato `batalhaEvitada`: ao confirmar e debitar 5 ouros, encerrar/interromper o encontro sem combate (NPC permanece na zona, jogador não entra em combate), registrar evento e consumir a carta; recusando, seguir o fluxo normal.
- Remover o campo `batalhaEvitada` sem consumidor do resultado de `SubornoNoMar` ou transformá-lo em estado/decisão real; usar `abrirDecisaoTipada` + `ContinuacaoDecisao` e validar saldo em `ContextoEfeitoGloria`.
- Limitar o gatilho a encontros com NPCs hostis (naval hostil ou pirata), no encontro por movimento, rastreio ou início de turno; ataque mercante entre jogador e mercador não é NPC (D-31: o dono da carta paga os 5 ouros e a batalha é cancelada sem recompensa/glória extra, com o NPC permanecendo na zona).

## 2. Como o usuário percebe a mudança
1. Quando um NPC hostil é encontrado (por movimento, início de turno ou rastreio), antes da tela de combate abre a decisão 'Suborno no mar: pagar 5 ouros para evitar a batalha?'.
2. Ao confirmar, o saldo cai 5, a carta é descartada, o histórico confirma a batalha evitada e o tabuleiro volta ao estado sem combate.
3. Sem saldo ou escolhendo 'Não pagar', o combate abre normalmente.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoDecisaoGloria (novo) / TelaCombate | Diálogo pré-combate | Antes de abrir o combate com NPC | Mostra opção, custo e motivo quando sem saldo. |
| TelaCombate / TabuleiroPanel | Extensão de resultado/estado | Após evitar ou recusar | Registra a batalha evitada e mantém o jogador/NPC na zona. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica o gatilho e as consequências. |

## 4. Plano de implementação

### Fase 1 — Estratégia e validação
- [ ] Reescrever `SubornoNoMar` para ser usado no gatilho, validar saldo e devolver resultado/decisão real.
- [ ] Remover `batalhaEvitada` inerte e testes antigos do uso antecipado.

### Fase 2 — Integração nos encontros NPC
- [ ] Localizar em `Partida`/fluxo de NPC onde o combate é iniciado e inserir a decisão antes de `iniciarCombate`/`iniciarCombateNaval`.
- [ ] Consumir 5 ouros, carta e impedir o combate; registrar evento e limpar estado.

### Fase 3 — UI e testes
- [ ] Criar/reutilizar diálogo pré-combate e atualizar ajuda/cartas.
- [ ] Cobrir `GloriaCartasTest`, `EventoNpcTest`, `CombateNavalTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | NPC encontrado + carta + 5 ouros | Decisão; pagar evita combate, debita 5 e descarta a carta. |
| Domínio | Saldo < 5 ou recusa | Opção indisponível/erro ou combate normal. |
| Domínio | Combate entre jogadores/ataque mercante | Suborno não dispara; sem carta nada muda. |
| UI | Diálogo pré-combate | Custo, opção e consequência visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Pendências `participante-pagador,consequencias`: confirmar se o pagador é o jogador encontrado, se o NPC sai da zona e se vale para qualquer NPC.
- Não vazar a decisão para outros jogadores; respeitar a exclusividade de `DecisaoPendente`.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
