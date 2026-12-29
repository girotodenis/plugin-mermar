# CARTA-GLORIA-16 — Presa fácil

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `PRESA_FACIL`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-16 — Presa fácil |
| Família | GLORIA |
| Código de efeito | `PRESA_FACIL` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-20](./carta-gloria-20-presa-facil.md) |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Presa fácil — ao encontrar um mercante, rolar um dado por recompensa existente (até cinco), ignorando um ícone de impacto por sucesso.
- **Comportamento atual:** `PresaFacil.java` rola `min(5, recompensas)` dados e devolve `dadosRolados`, `sucessos` e `impactosIgnorados`; não altera estado.
- **Lacuna a fechar:** Ignorar um ícone de impacto por sucesso no ataque mercante; a estratégia não implementa `EfeitoAtaqueMercante` e não há janela inline para o código.
- **Evidência no código:** `PresaFacil.java`; `Partida` sem ponto inline para `PRESA_FACIL`; sem consumidor de `impactosIgnorados`.

## 1. Solução proposta
- Implementar capacidade de mitigação no ataque mercante (`EfeitoIconeMercante`/extensão de `EfeitoAtaqueMercante`) que, ao encontrar um mercante, role `min(5, recompensas)` dados e devolva os sucessos; em `resolverAtaqueMercante`, antes de aplicar dano, ignore um ícone de impacto por sucesso (escolha do local ou ordem confirmada).
- Substituir o retorno inerte `impactosIgnorados` por cancelamento real no `AtaqueMercante` (mapa de impactos cancelados) e registrar os dados/sucessos no extra; não rolar no dispatcher genérico sem consumidor.
- Adicionar janela/decisão (`MERCANTE_PRESA_FACIL` ou `MERCANTE_GLORIA_ICONES` estendida) quando houver impactos disponíveis, mostrando dados, sucessos e escolha de ícones; consumir a carta após confirmar.
- Cobrir a interação com as outras cartas da janela de ícones (`TiroFrouxo`, `ReparosEmergenciais`, `Neblina`) para não cancelar o mesmo ícone duas vezes.

## 2. Como o usuário percebe a mudança
1. Ao abrir o ataque mercante com Presa fácil na mão, a tela mostra 'Presa fácil: rolar por recompensa' com os dados e sucessos.
2. O jogador vê os ícones de impacto do mercador e quais serão ignorados; ao confirmar, o resumo de dano do navio é reduzido e a carta vai para o descarte.
3. Sem sucessos, a janela informa 'nenhum impacto ignorado' e o ataque segue normal.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaAtaqueMercante | Extensão de janela | Ataque mercante antes de aplicar dano | Exibe rolagem, sucessos, seleção de impactos e resumo atualizado. |
| TelaResolucaoGloria / CartasJogadorPanel | Extensão informativa | Resolução de carta e aba de cartas | Mostra a resolução/mensagem privada e o descarte da carta. |
| AjudaContextual | Tópico ATAQUE_MERCANTE | Ajuda contextual | Explica a rolagem por recompensa e o limite de 5 dados. |

## 4. Plano de implementação

### Fase 1 — Contrato e estratégia
- [ ] Criar capacidade de mitigação/ícone no ataque mercante e implementar `PresaFacil` (rolagem, limite 5, sucessos).
- [ ] Estender `AtaqueMercante` para armazenar impactos ignorados/rolagem e consumir no resumo de dano.

### Fase 2 — Orquestração
- [ ] Integrar em `abrirJanelaGloriaIconesMercante`/`resolverAtaqueMercante` antes de calcular o dano; abrir decisão tipada quando houver ícones.
- [ ] Consumir a carta e registrar extra/evento; evitar dupla mitigação com outras cartas.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaAtaqueMercante` (janela e resumo), `CartasJogadorPanel` e ajuda.
- [ ] Testes em `GloriaCartasTest`, `TelaAtaqueMercanteTest`, `RastreioMercanteTest`/`AtaqueMercante...`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Recompensas 1..7 no ataque mercante | Rola min(5, recompensas) dados; cada sucesso ignora 1 ícone de impacto; dano final confere. |
| Domínio | Sem recompensas / sem sucessos | Rola 0 ou ignora 0; ataque segue normal. |
| Domínio | Uso com outras cartas na janela | Não cancela o mesmo ícone duas vezes; ordem/contabilidade corretas. |
| UI | Janela na TelaAtaqueMercante | Dados, sucessos, seleção e resumo visíveis; carta descartada. |

## 6. Dependências, riscos e decisões de catálogo
- Definir se o jogador escolhe os impactos ou se a ordem é automática (texto fala 'ignorando um ícone de impacto por sucesso'); validar com o manual.
- Usar `aleatoriedade()` injetada e registrar a rolagem para testes determinísticos.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
