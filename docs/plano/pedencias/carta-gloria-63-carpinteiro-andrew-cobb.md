# CARTA-GLORIA-63 — Carpinteiro: Andrew Cobb

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `MESTRE_CARPINTEIRO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-63 — Carpinteiro: Andrew Cobb |
| Família | GLORIA |
| Código de efeito | `MESTRE_CARPINTEIRO` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | **Resolvida (manual, §Especialistas):** são 8 tipos, dois de cada; `CARTA-GLORIA-58/59` já são os dois Mestres em velejar, logo Andrew Cobb é o segundo Carpinteiro — mantém `MESTRE_CARPINTEIRO` (reparo de fim de turno) e o bloqueio `efeito-impresso-repeticao-navegacao` é removido. |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Carpinteiro: Andrew Cobb — ao fim do turno, reparar gratuitamente um impacto em casco, carga ou mastros.
- **Comportamento atual:** Contratação funciona; reparo de fim de turno bloqueado: `MestreCarpinteiro` retorna `false` quando a pendência `efeito-impresso-repeticao-navegacao` está presente, e a carta 63 tem essa pendência.
- **Lacuna a fechar:** Efeito correto pendente de confirmação no catálogo (texto impresso descreve repetição de dados de Navegação de mestre em velejar).
- **Evidência no código:** `MestreCarpinteiro.repararFimDeTurno`; `cartas.xml` carta 63; pendência `efeito-impresso-repeticao-navegacao`.

## 1. Solução proposta
- Decisão de catálogo primeiro: confirmar com o manual/editor o efeito impresso de Andrew Cobb (pendência `efeito-impresso-repeticao-navegacao`). Até a confirmação, manter o bloqueio explícito e não atribuir passivo errado.
- Se o texto confirmar 'repetição de dados de Navegação de mestre em velejar', corrigir o metadado da carta 63 para `MESTRE_EM_VELEJAR` (ou criar exceção por carta com estratégia específica) e remover a pendência/bloqueio.
- Se o texto confirmar carpinteiro, manter o reparo de fim de turno em `MestreCarpinteiro` e remover apenas o motivo de bloqueio (`efeito-impresso-repeticao-navegacao`).
- Adicionar teste de catálogo garantindo que a carta 63 tem estratégia registrada e não fica sem efeito; atualizar cartão/ajuda.

## 2. Como o usuário percebe a mudança
1. Hoje a carta 63 aparece como especialista bloqueado/sem passivo; após a decisão de catálogo, o cartão mostrará o efeito confirmado.
2. Se virar Mestre em velejar, a janela de repetição de Navegação lista Andrew Cobb (1 uso por batalha); se continuar carpinteiro, o reparo de fim de turno funciona sem bloqueio.
3. A ajuda contextual e o catálogo deixam de exibir a pendência e explicam o efeito real.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| CartasCatalogoPanel / CartasJogadorPanel | Extensão informativa | Catálogo e cartão do especialista | Mostra o efeito confirmado e remove status de bloqueio. |
| TelaCombate / TelaAtaqueMercante / TelaResumoInicioTurno | Extensão conforme decisão | Janela de Navegação ou fim de turno | Oferece repetição de Navegação (se mestre em velejar) ou reparo (se carpinteiro). |
| AjudaContextual | Tópico do especialista | Ajuda contextual | Explica o passivo confirmado. |

## 4. Plano de implementação

### Fase 0 — Decisão editorial
- [ ] Registrar em `docs/plano`/catálogo a decisão sobre `efeito-impresso-repeticao-navegacao` (mestre em velejar vs carpinteiro) e atualizar `cartas.xml` quando confirmado.
- [ ] Criar teste de catálogo/registro que falhe se a carta ficar sem estratégia.

### Fase 1 — Implementação conforme decisão
- [ ] Se mestre em velejar: mapear a carta para `MESTRE_EM_VELEJAR`/estratégia equivalente e remover o bloqueio.
- [ ] Se carpinteiro: remover a pendência de bloqueio de `MestreCarpinteiro` e manter o reparo de fim de turno.

### Fase 2 — UI e testes
- [ ] Atualizar `CartasCatalogoPanel`, `CartasJogadorPanel` e `AjudaContextual`; garantir que o cartão exiba o passivo correto.
- [ ] Cobrir `GloriaEspecialistaTest`, `RegistroEspecialistasTest`, `CartasCatalogoPanelTest`, `Tela...` afetada.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Catálogo | Carta 63 sem pendência bloqueante | Possui estratégia registrada compatível com o texto confirmado. |
| Domínio | Se Mestre em velejar | Janela de Navegação oferece Andrew Cobb; uso único por batalha. |
| Domínio | Se Carpinteiro | Reparo de fim de turno repara 1 impacto; não bloqueado. |
| UI | Cartão/catálogo | Exibe efeito confirmado sem selo de pendência. |

## 6. Dependências, riscos e decisões de catálogo
- Bloqueado por confirmação de catálogo; não implementar efeito divergente do texto impresso.
- Evitar duplicar lógica de `MESTRE_EM_VELEJAR`/`MESTRE_CARPINTEIRO` só para uma carta; preferir corrigir metadado/estratégia.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
