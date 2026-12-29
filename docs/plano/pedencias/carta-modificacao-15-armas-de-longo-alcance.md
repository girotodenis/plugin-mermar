# CARTA-MODIFICACAO-15 — Armas de longo alcance

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MODIFICACAO** · situação **N** · prioridade **P0** · código de efeito `ARMAS_DE_LONGO_ALCANCE`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MODIFICACAO-15 — Armas de longo alcance |
| Família | MODIFICACAO |
| Código de efeito | `ARMAS_DE_LONGO_ALCANCE` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | [CARTA-MODIFICACAO-16](./carta-modificacao-16-armas-de-longo-alcance.md) |
| Pendências de catálogo | **Resolvidas (manual, Armas de Longo Alcance):** antes da 1ª rodada do combate naval, rola 1 dado por Canhão e inflige 1 impacto por sucesso; Tiro de Corrente e Tiros de Estilhaços não podem ser usados; não pode ser usada em Ataques Mercantes. |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Armas de longo alcance — antes da primeira rodada do combate naval, role um dado para cada um de seus "Canhões". Inflija um impacto para cada sucesso. Tiro de Corrente e Tiros de Estilhaços não podem ser utilizados.
- **Comportamento atual:** O tipo existe em `TipoModificacao`, pode ser comprado/possuído e aparece no catálogo/JSON, mas não há estratégia em `RegistroModificacoes` nem uso no combate.
- **Lacuna a fechar:** Disparar antes da primeira rodada naval, conforme teste e restrições do efeito; detalhes pendentes.
- **Evidência no código:** `RegistroModificacoes` sem o tipo; ausência de referência de combate a `ARMAS_DE_LONGO_ALCANCE`; mesma pendência de catálogo.

## 1. Solução proposta
- Registrar estratégia em `RegistroModificacoes` e criar capacidade de combate (`ArmasLongoAlcanceModificacao`) para `ARMAS_DE_LONGO_ALCANCE` (hoje ausente do registro).
- Implementar o disparo antes da primeira rodada naval conforme teste/restrições do manual (`teste-gatilho,restricoes,...`), integrando no início de `Combate`/`iniciarCombateNaval` antes da declaração da primeira rodada.
- Interagir com Neblina (bloquear armas de longo alcance contra o jogador protegido) e registrar uso/impactos; documentar restrições.
- Expor no estaleiro/cartão e na tela de combate (fase pré-rodada).

## 2. Como o usuário percebe a mudança
1. No estaleiro/cartão do navio, Armas de longo alcance aparece como modificação instalada com o efeito 'dispara antes da primeira rodada naval'.
2. Ao iniciar um combate naval, antes da primeira rodada a tela mostra a opção/passo 'Armas de longo alcance: disparar' com o teste e o resultado.
3. O impacto é aplicado ao alvo e o histórico registra; se o alvo tiver Neblina ativa, o disparo é bloqueado/explicado.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaEstaleiro / CartasJogadorPanel / CartasCatalogoPanel | Extensão informativa | Estaleiro, cartão do navio e catálogo | Exibe descrição e status da modificação instalada. |
| TelaCombate | Extensão de fase pré-rodada | Início do combate naval | Mostra opção/passo de disparo, teste e impacto antes da primeira rodada. |
| AjudaContextual | Tópicos COMBATE / ESTALEIRO | Ajuda contextual | Explica a janela pré-rodada e a interação com Neblina. |

## 4. Plano de implementação

### Fase 1 — Estratégia e regra
- [ ] Definir no manual o teste/restrições; criar a estratégia e registro em `RegistroModificacoes`.
- [ ] Adicionar testes unitários em `RegistroModificacoesTest` e da rolagem/impacto.

### Fase 2 — Integração no combate
- [ ] Integrar o disparo no início do combate naval antes da primeira rodada; aplicar impacto e registrar evento.
- [ ] Integrar com Neblina e com a exceção/limites confirmados; limpar estado.

### Fase 3 — UI e testes
- [ ] Atualizar catálogo/estaleiro/cartão, `TelaCombate` e ajuda.
- [ ] Cobrir `CombateNavalTest`, `RegistroModificacoesTest`, `EstaleiroTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Combate naval com Armas de longo alcance | Disparo/teste antes da primeira rodada; impacto conforme regra. |
| Domínio | Sem modificação / alvo com Neblina | Combate atual inalterado / disparo bloqueado com motivo. |
| Domínio | Restrições confirmadas | Limites/exceções aplicados; estado limpo ao final. |
| UI | Pré-rodada no combate | Opção, teste, resultado e impacto visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Pendências `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`: confirmar a regra no manual antes de implementar.
- Depende de Neblina (GLORIA 12/36) e pode interagir com ordem de impacto/Puas; confirmar se consome ação/rodada.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
