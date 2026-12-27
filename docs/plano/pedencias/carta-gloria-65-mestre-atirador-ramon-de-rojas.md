# CARTA-GLORIA-65 — Mestre atirador: Ramón de Rojas

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `MESTRE_ATIRADOR`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-65 — Mestre atirador: Ramón de Rojas |
| Família | GLORIA |
| Código de efeito | `MESTRE_ATIRADOR` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-66](./carta-gloria-66-mestre-atirador-jacob-rapenburgh.md) |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Mestre atirador: Ramón de Rojas — uma vez por batalha, inclusive ataque mercante, cancelar um impacto nos próprios canhões; imunidade a Rerrolar canhão e Tiro frouxo.
- **Comportamento atual:** Apenas contratação, posse, saque, sucessão e catálogo/JSON.
- **Lacuna a fechar:** Uma vez por batalha (inclusive ataque mercante), cancelar um impacto nos próprios canhões; imunidade a Rerrolar canhão e Tiro frouxo.
- **Evidência no código:** `TipoEspecialista.MESTRE_ATIRADOR` sem estratégia em `RegistroEspecialistas`.

## 1. Solução proposta
- Adicionar capacidade de especialista de mitigação de impacto (`EfeitoMitigacaoImpactoEspecialista`) para `MESTRE_ATIRADOR`: uma vez por batalha (incluindo ataque mercante), cancelar um impacto nos próprios canhões (`LocalImpacto.CANHOES`).
- Integrar na máquina de impactos antes de aplicar dano, oferecendo decisão ao jogador quando um impacto for direcionado a CANHOES; controlar o uso por batalha.
- Implementar imunidade a Rerrolar canhão e Tiro frouxo: ao consultar essas cartas contra o jogador com Mestre atirador, bloquear/rejeitar o uso (como já ocorre com Comissário/Malandragem).
- Registrar evento/uso e expor no cartão do especialista/ajuda.

## 2. Como o usuário percebe a mudança
1. Ao receber um impacto em canhões, o jogador com Ramón de Rojas vê 'Cancelar este impacto nos canhões (1 por batalha)?'.
2. Ao confirmar, o dano em canhões é anulado e o uso é marcado; novas tentativas na mesma batalha não aparecem.
3. Se um oponente tentar usar Rerrolar canhão/Tiro frouxo contra ele, a ação é bloqueada com aviso; no ataque mercante o cancelamento de impacto em canhões também é oferecido quando aplicável.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de decisão de impacto | Impacto em CANHOES no combate naval | Decisão de cancelar impacto e aviso de imunidade a cartas. |
| TelaAtaqueMercante | Extensão de janela | Ataque mercante | Opção de cancelar impacto em canhões quando aplicável. |
| CartasJogadorPanel / CartasCatalogoPanel / AjudaContextual | Extensão informativa | Cartão do especialista e ajuda | Mostra o passivo e as imunidades. |

## 4. Plano de implementação

### Fase 1 — Capacidade e estado
- [ ] Criar capacidade de mitigação de impacto de especialista e implementar `MestreAtirador` com uso por batalha.
- [ ] Adicionar testes de cancelamento em CANHOES e imunidades.

### Fase 2 — Integração
- [ ] Integrar na resolução de impactos do combate naval/ataque mercante antes de aplicar dano.
- [ ] Bloquear Rerrolar canhão/Tiro frouxo contra o possuidor e registrar uso/evento.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante`, cartão/ajuda.
- [ ] Cobrir `GloriaEspecialistaTest`, `RegistroEspecialistasTest`, `CombateNavalTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Impacto em CANHOES com Mestre atirador | Cancela 1 uma vez por batalha; segundo impacto na mesma batalha não cancela. |
| Domínio | Nova batalha | Uso restaurado; sem especialista, impacto normal. |
| Domínio | Rerrolar canhão/Tiro frouxo contra ele | Uso bloqueado; impacto em outros locais não é cancelado. |
| UI | Decisão de cancelamento | Opção, uso restante e aviso de imunidade visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Definir se 'próprios canhões' vale para qualquer origem e se o uso é por batalha ou por ataque mercante.
- Interage com Casco reforçado e ordem de impactos; garantir que o cancelamento não duplique mitigação.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
