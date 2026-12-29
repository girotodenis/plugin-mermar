# CARTA-GLORIA-12 — Neblina

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `NEBLINA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-12 — Neblina |
| Família | GLORIA |
| Código de efeito | `NEBLINA` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-36](./carta-gloria-36-neblina.md) |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Neblina — no início de um combate, escolher uma ação de combate na primeira rodada e impedir uso de armas de longo alcance contra o jogador; no ataque mercante, ignorar um ícone escolhido.
- **Comportamento atual:** `Neblina.java` marca o jogador na flag `neblinaCombateAtiva` (sem leitor) e devolve `neblinaAtiva=true` com o contexto. Nenhum estado de combate/ataque é alterado.
- **Lacuna a fechar:** Escolher uma ação de combate na primeira rodada para impedir o uso de armas de longo alcance contra o jogador; no ataque mercante, ignorar um ícone escolhido.
- **Evidência no código:** `Neblina.java`; `EfeitosPersistentes.ativarNeblina` (sem consulta); `Partida` sem consumidor; estratégia não implementa `EfeitoAtaqueMercante`.

## 1. Solução proposta
- Substituir a flag global sem leitor `EfeitosPersistentes.neblinaCombateAtiva` por estado de combate (indexado por combate/jogador) que guarde a ação escolhida na primeira rodada e seja limpo em `finalizarCombateAtual`.
- Criar capacidade de início de combate (`EfeitoInicioCombate`/`EfeitoPrimeiraRodada`) implementada por `Neblina`, consultada pela máquina de combate antes da declaração da primeira rodada; enquanto ativa, bloquear armas de longo alcance (`ARMAS_DE_LONGO_ALCANCE` e armas equivalentes) contra o jogador protegido.
- No ataque mercante, estender `EfeitoAtaqueMercante` com um tipo de cancelamento livre (`ICONE`/`ESCOLHA_LIVRE`) ou criar `EfeitoIconeMercante`, permitindo escolher qualquer ícone disponível (impacto por local ou fuga) e registrando o cancelamento em `AtaqueMercante`.
- Usar `abrirDecisaoTipada`/`ContinuacaoDecisao` para escolher a ação protegida e o ícone; consumir a carta após a confirmação e registrar resolução/evento.

## 2. Como o usuário percebe a mudança
1. No início do combate, antes da declaração da primeira rodada, a tela de combate oferece 'Usar Neblina' e o jogador escolhe a ação de combate que quer proteger.
2. Durante a primeira rodada, tentativas de usar armas de longo alcance contra ele ficam bloqueadas com o aviso 'Neblina: proteção ativa'.
3. No ataque mercante, a janela de cartas lista todos os ícones disponíveis (impacto por local ou fuga); o escolhido aparece riscado no resumo e não causa dano/perda.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de decisão | Início da primeira rodada do combate naval | Mostra 'Usar Neblina', seleção da ação protegida e status no cabeçalho/registro. |
| TelaAtaqueMercante | Extensão de janela | Janela MERCANTE_GLORIA_ICONES | Lista `carta@LOCAL` e `carta@FUGA` de qualquer ícone; marca o ignorado no resumo. |
| AjudaContextual / CartasJogadorPanel | Extensão informativa | Ajuda de combate/ataque e aba de cartas | Explica a janela da primeira rodada e o ícone ignorado no mercante. |

## 4. Plano de implementação

### Fase 1 — Contrato e estado
- [ ] Definir estado por combate em `EfeitosPersistentes`/`Combate` e capacidade de início de rodada em `dominio/efeito`; implementar `Neblina`.
- [ ] Adicionar `ContinuacaoDecisao` para escolha da ação/ícone e testes unitários da estratégia.

### Fase 2 — Orquestração
- [ ] Integrar o hook na máquina de combate naval antes da declaração da primeira rodada e no ponto de uso de armas de longo alcance.
- [ ] Estender `abrirJanelaGloriaIconesMercante`/`resolverAtaqueMercante` para ícone livre e registrar o cancelamento.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante`, `CartasJogadorPanel` e `AjudaContextual`.
- [ ] Testes em `GloriaCartasTest`, `CombateNavalTest`, `TelaAtaqueMercanteTest` e `AtaqueMercante...`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Neblina em mão no início do combate | Decisão aparece; após escolher a ação, arma de longo alcance contra o jogador é bloqueada; estado limpo ao final. |
| Domínio | Ataque mercante com impactos e fuga disponíveis | Janela lista todos os ícones; escolher um reduz o total aplicado em 1. |
| Regressão | Sem Neblina | Combate e ataque mercante mantêm as opções atuais. |
| UI | Fluxo em TelaCombate/TelaAtaqueMercante | Opções, status e resumo de ícones ignorados visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- O bloqueio completo depende de `ARMAS_DE_LONGO_ALCANCE` (MODIFICACAO 15/16); validar também com arma de teste se a modificação ainda não existir.
- Confirmar se armas especiais/Puas contam como longo alcance; a pendência de catálogo não impede a base.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
