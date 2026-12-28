# CARTA-GLORIA-13 — Escolta

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `ESCOLTA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-13 — Escolta |
| Família | GLORIA |
| Código de efeito | `ESCOLTA` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `FORA_COMBATE,COMBATE_NAVAL` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-19](./carta-gloria-19-escolta.md) |
| Pendências de catálogo | ✅ `controle-naval,resultados,saque,significado-ocupado` resolvidas em 2026-12-27: o navio naval luta **no lugar do jogador** (combate resolvido com os valores do NPC), basta estar **presente na zona** (sem estado "ocupado") e o **jogador recebe o saque/prêmio normal** (ver D-25) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Escolta — pagar 5 ouros, não ter recompensa e usar navio naval presente para lutar por você contra jogador ou evitar batalha contra NPC pirata.
- **Comportamento atual:** Exige não pirata, 5 ouros e um NPC naval; paga 5 e move o primeiro navio naval para a zona do jogador.
- **Lacuna a fechar:** Usar o navio naval para lutar pelo jogador contra outro capitão ou evitar batalha contra NPC pirata; controle/resultados/saque/significado de "ocupado" pendentes.
- **Evidência no código:** `Escolta.java`; pendência `controle-naval,resultados,saque,significado-ocupado`.

## 1. Solução proposta
- Integrar Escolta ao combate/encontro: ao iniciar combate naval contra jogador ou contra NPC pirata, oferecer a carta se houver NPC naval na zona, jogador sem recompensa e 5 ouros; pagar 5 e escolher o navio naval.
- Implementar os dois resultados do texto: usar o navio naval como combatente aliado contra o outro jogador, ou evitar a batalha contra NPC pirata; conforme D-25, o combate é resolvido com os valores do navio naval no lugar do jogador, sem estado 'ocupado' e com o saque/prêmio indo para o jogador.
- Registrar no estado do combate o aliado/efeito de evitação e limpar ao final; não mover o NPC antes do combate se a regra exigir presença na zona.
- Usar `abrirDecisaoTipada`/`ContinuacaoDecisao` para seleção de navio/ação; validar custo/recompensa e registrar evento.

## 2. Como o usuário percebe a mudança
1. Antes do combate (ou na tela de combate), com um navio naval na zona, o jogador vê 'Usar Escolta (5 ouros)' e escolhe o navio e a ação: lutar por você ou evitar batalha contra pirata.
2. Pago o valor, o navio naval aparece como aliado/participante no combate ou o encontro é encerrado sem batalha; o histórico registra a escolha.
3. Sem 5 ouros, sem navio ou com recompensa, a opção aparece desabilitada com o motivo.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de decisão/painel | Início do combate naval | Mostra opção 'Usar Escolta', seleção do navio e exibe o aliado na mesa. |
| DialogoEscolhaNpc (novo) / MenuAcoesFlutuante | Diálogo/submenu | Pré-combate ou tabuleiro | Lista NPCs navais da zona e ações (lutar/evitar); mostra custo e requisitos. |
| AjudaContextual / CartasJogadorPanel | Extensão informativa | Ajuda de combate e aba de cartas | Explica custo, requisito de recompensa e o papel do navio aliado. |

## 4. Plano de implementação

### Fase 1 — Regra e seleção
- [ ] Reescrever `Escolta` para validar custo/recompensa e escolher NPC naval/action, sem mover automaticamente o primeiro navio.
- [ ] Definir com o catálogo/manual o comportamento do navio aliado/evitação e estado de 'ocupado'.

### Fase 2 — Orquestração do combate
- [ ] Integrar em `Partida.iniciarCombateNaval`/máquina de combate e no fluxo de evitação de NPC pirata; adicionar aliado ao combate ou encerrar o encontro.
- [ ] Registrar evento e limpar estado no fim do combate.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, criar/selecionar diálogo de NPC e atualizar ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateNavalTest`, `EventoNpcTest` e `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | 5 ouros, sem recompensa, navio naval na zona | Paga e combate com aliado; ou evita batalha contra NPC pirata, conforme escolha. |
| Domínio | Sem navio/sem ouro/com recompensa | Rejeita com motivo; sem carta não altera o combate. |
| Domínio | Resultado com o navio aliado | Regras de controle/saque/ocupado confirmadas e limpeza ao final. |
| UI | Seleção de navio/ação | Opções e motivos visíveis em TelaCombate/diálogo. |

## 6. Dependências, riscos e decisões de catálogo
- ✅ `controle-naval,resultados,saque,significado-ocupado` resolvidas em 2026-12-27 (usuário): o navio naval **substitui** o jogador no combate (valores do NPC; o jogador não sofre dano), basta estar **presente na mesma zona** (não há estado "ocupado") e o **jogador recebe o saque/prêmio normal** do derrotado (ver D-25).
- Pode interagir com NPCs hostis, guerra e eventos; garantir que o navio não seja duplicado.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
