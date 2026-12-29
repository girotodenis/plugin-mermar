# CARTA-GLORIA-43 — Grande escapada

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `GRANDE_ESCAPADA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-43 — Grande escapada |
| Família | GLORIA |
| Código de efeito | `GRANDE_ESCAPADA` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ✅ `recompensa,efeitos-ja-disparados` resolvidas em 2026-12-27: a fuga **não gera recompensa**; os **efeitos já disparados são mantidos** (descarta as cartas compradas e encerra o ataque); o **rastreador perde o encontro** (a ação já gasta permanece gasta) e o jogador apenas foge, permanecendo na zona (ver D-29) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Grande escapada — ao ser encontrado por Rastrear, fugir antes do combate; no ataque mercante, descartar todas as cartas compradas e encerrar o ataque.
- **Comportamento atual:** Com ataque mercante ativo, descarta as cartas do ataque e encerra o ataque; sem ataque, devolve apenas `fuga=true`.
- **Lacuna a fechar:** Ao ser encontrado por Rastrear, fugir antes do combate; o campo `fuga` não tem consumidor no fluxo de Rastrear/combate.
- **Evidência no código:** `GrandeEscapada.java`; `Partida` sem consumidor de `fuga`; pendência `recompensa,efeitos-ja-disparados`.

## 1. Solução proposta
- Integrar o campo `fuga` ao fluxo de Rastrear: quando o jogador for encontrado por Rastrear (jogador/NPC/mercador), antes do combate/ataque, oferecer usar Grande escapada para fugir.
- Implementar o efeito no ataque mercante: descartar todas as cartas compradas (`ataque.cartas`) e encerrar o ataque via `encerrarAtaqueMercante`, registrando o descarte e o encerramento; não apenas devolver `fuga=true`.
- Definir recompensa/efeitos já disparados (pendência `recompensa,efeitos-ja-disparados`) e implementar a decisão de usar/não usar via `abrirDecisaoTipada`/`ContinuacaoDecisao`.
- Consumir a carta, registrar evento e manter o comportamento de ataque mercante corrigido.

## 2. Como o usuário percebe a mudança
1. Ao ser encontrado por Rastrear, o jogador com Grande escapada vê a decisão 'Fugir antes do combate?'.
2. No ataque mercante, a opção descarta as cartas compradas, encerra o ataque e mostra o resumo do que foi descartado.
3. Recusando ou sem carta, o combate/ataque ocorre normalmente.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoDecisaoGloria (novo) / TelaResolucaoGloria | Diálogo/decisão | Resultado de Rastrear antes do combate | Mostra a opção de fugir e o que será encerrado. |
| TelaAtaqueMercante | Extensão de decisão/resultado | Ataque mercante com cartas compradas | Botão/decisão de Grande escapada e resumo do descarte/encerramento. |
| TelaCombate / AjudaContextual | Extensão de fluxo/ajuda | Pré-combate e ajuda | Não abre combate quando fugir; explica as janelas. |

## 4. Plano de implementação

### Fase 1 — Efeito e fuga no rastreio
- [ ] Reescrever `GrandeEscapada` para interromper o encontro de Rastrear antes do combate e registrar o resultado.
- [ ] Adicionar continuação tipada e testes de fuga em rastreio.

### Fase 2 — Ataque mercante
- [ ] Alterar o caminho do ataque mercante para descartar todas as cartas compradas e encerrar via `encerrarAtaqueMercante`.
- [ ] Definir recompensa/efeitos já disparados e registrar extra/evento.

### Fase 3 — UI e testes
- [ ] Atualizar resultado de Rastrear (diálogo), `TelaAtaqueMercante` e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `RastreioMercanteTest`, `CombateNavalTest`, `TelaAtaqueMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Rastreio encontra alvo + carta | Decisão; fugir evita combate/ataque e aplica o estado confirmado. |
| Domínio | Ataque mercante com cartas compradas | Descarta todas as cartas e encerra o ataque; sem cartas encerra sem erro. |
| Domínio | Sem carta/recusa | Fluxo normal; carta permanece. |
| UI | Decisão e resumo no ataque | Descarte e encerramento visíveis ao jogador. |

## 6. Dependências, riscos e decisões de catálogo
- ✅ `recompensa,efeitos-ja-disparados` resolvidas em 2026-12-27 (usuário): a fuga **não gera recompensa**; os **efeitos já disparados são mantidos** no ataque mercante (só se descartam as cartas compradas e se encerra o ataque); ao fugir de um Rastrear, o **rastreador perde o encontro** e o jogador permanece na zona (ver D-29).
- Vale também quando quem encontra é NPC hostil; o rastreador perde o encontro e a ação já gasta permanece gasta (D-29).

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
