# CARTA-MISSAO-20 — Lilly livre

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `LILLY_LIVRE`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-20 — Lilly livre |
| Família | MISSAO |
| Código de efeito | `LILLY_LIVRE` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`rodadas-combate,detalhes-fuga`~~ — ✅ resolvida em 2026-12-27 (D-61): o adversário é um **NPC naval ativo escolhido pelo jogador** (almirante; usa a tripulação e a Liderança dele); basta **sobreviver a 1 rodada** para poder interromper; interromper **conclui a missão** com os 15 ouros (resgate bem-sucedido) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Lilly livre — resgatar pessoa de almirante de embarcação naval escolhida; o combate pode ser interrompido após sobreviver a rodadas de combate de tripulação.
- **Comportamento atual:** Influência na reivindicação; vencer combate de tripulação conclui e paga 15 ouros.
- **Lacuna a fechar:** Rodadas de combate e interrupção/fuga após sobreviver (pendências `rodadas-combate,detalhes-fuga`).
- **Evidência no código:** `Partida.concluirMissaoPorCombateTripulacao`; pendências no catálogo.

## 1. Solução proposta
- Adicionar suporte no combate de tripulação para `LILLY_LIVRE`: adversário escolhido/almirante e opção de interromper o combate/fugir após sobreviver a rodadas (`rodadas-combate,detalhes-fuga`).
- Implementar a regra confirmada de rodadas: contar rodadas sobrevividas, oferecer interrupção/fuga após o número definido e concluir (15 ouros) ao resgatar/vencer; registrar desfecho.
- Integrar com `MaquinaCombateTripulacao`/`Partida` e com o relatório da missão.
- Exibir rodadas e opção de interrupção na tela de combate de tripulação.

## 2. Como o usuário percebe a mudança
1. Com Lilly livre ativa e combate de tripulação iniciado, a tela mostra as rodadas e, após sobreviver ao limite confirmado, a opção 'Interromper/fugir com a pessoa resgatada'.
2. Ao concluir/vencer, o relatório mostra os 15 ouros; ao interromper, mostra o resultado e se a missão conclui/falha conforme regra.
3. O histórico registra rodadas e decisão.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de combate de tripulação | Rodadas do combate da missão | Contador de rodadas e botão/decisão de interrupção/fuga. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de resultado | Conclusão da missão | Mostra 15 ouros e desfecho. |
| AjudaContextual | Tópico de missão | Ajuda contextual | Explica o limite de rodadas e a interrupção. |

## 4. Plano de implementação

### Fase 1 — Regra e estado
- [ ] Definir no manual/catálogo o número de rodadas, adversário e o que significa interromper/fugir; modelar no estado da missão.
- [ ] Implementar em `LillyLivre`/`ContextoEfeitoMissao` e adicionar testes.

### Fase 2 — Integração no combate
- [ ] Integrar contador/rodadas e oferta de interrupção na máquina de combate de tripulação.
- [ ] Aplicar conclusão (15 ouros) ou falha/estado conforme decisão e registrar evento.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, relatório de missão e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `MaquinaCombateTripulacaoTest`/`CombateTripulacaoCompletoTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Combate de tripulação com Lilly livre | Sobreviver às rodadas → oferece interrupção/fuga e conclui conforme regra. |
| Domínio | Vitória direta / derrota | 15 ouros / missão tratada conforme regra. |
| Domínio | Contador de rodadas | Incrementa/reset corretamente e exibe desfecho. |
| UI | Contador e opção | Rodadas, opção e resultado visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `rodadas-combate,detalhes-fuga`: confirmar quem é o adversário (almirante de embarcação escolhida) e o que interromper significa.~~ ✅ **G0 resolvida em 2026-12-27 (D-61)** (decisão do usuário; a tradução-fonte não fechava a regra):
  - **Adversário:** um **NPC naval ativo escolhido pelo jogador** em decisão tipada (o "almirante"); o combate de tripulação usa a **tripulação e a Liderança desse NPC**.
  - **Rodadas:** basta **sobreviver a 1 rodada** do combate de tripulação para poder interromper.
  - **Fuga/interrupção:** interromper **encerra o combate de tripulação sem vencedor** e **conclui a missão** pagando os **15 ouros** (a pessoa é resgatada); vencer o combate também conclui.
- Interage com a máquina de combate de tripulação e com empates; não permitir fuga infinita.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
