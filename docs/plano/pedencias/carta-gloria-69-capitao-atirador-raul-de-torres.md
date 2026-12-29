# CARTA-GLORIA-69 — Capitão atirador: Raúl de Torres

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `CAPITAO_ATIRADOR`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-69 — Capitão atirador: Raúl de Torres |
| Família | GLORIA |
| Código de efeito | `CAPITAO_ATIRADOR` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-70](./carta-gloria-70-capitao-atirador-john-mitchell.md) |
| Pendências de catálogo | nenhuma (G0 `cada-vez-multiplos-impactos` resolvida em 2026-12-27: repetição **por acerto** — 1 dado por disparo que causa impacto; escopo canhões + Puas) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Capitão atirador: Raúl de Torres — ao acertar com canhões, pode repetir um dado de localização de impacto; inclui disparos das Puas.
- **Comportamento atual:** Apenas contratação, posse, saque, sucessão e catálogo/JSON.
- **Lacuna a fechar:** Ao acertar com canhões, repetir um dado de localização de impacto; inclui disparos das Puas; pendência `cada-vez-multiplos-impactos`.
- **Evidência no código:** `TipoEspecialista.CAPITAO_ATIRADOR` sem estratégia em `RegistroEspecialistas`.

## 1. Solução proposta
- Adicionar capacidade de especialista de localização de impacto (`EfeitoLocalImpactoEspecialista`) para `CAPITAO_ATIRADOR`: ao acertar com canhões (incluindo Puas), repetir 1 dado de localização de impacto.
- Integrar no `PassoCombate.PedidoDecisaoLocalImpacto`/`abrirJanelaLocalImpacto`: quando o jogador obtém sucesso com canhão, oferecer repetir o dado de localização (conforme G0/D-17: 1 repetição por acerto — por disparo que causa impacto — em canhões e Puas).
- Implementar também nos disparos de Puas (`PUAS`) e no ataque mercante se aplicável; controlar uso por impacto/batalha conforme decisão.
- Registrar no histórico e expor no cartão do especialista/ajuda.

## 2. Como o usuário percebe a mudança
1. Ao acertar um disparo de canhão, a tela de combate mostra 'Capitão atirador: repetir o dado de localização?' com o resultado atual.
2. Ao repetir, a nova localização de impacto aparece e o dano é aplicado nela; o uso é contabilizado.
3. Disparos das Puas seguem a mesma oferta; o cartão do especialista explica o passivo.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de decisão de localização | Rolagem de localização de impacto | Opção de repetir 1 dado e prévia da nova localização. |
| TelaAtaqueMercante | Extensão de janela | Ataque mercante (se aplicável) | Opção equivalente na rolagem de impacto. |
| CartasJogadorPanel / CartasCatalogoPanel / AjudaContextual | Extensão informativa | Cartão do especialista e ajuda | Explica a repetição de localização e inclusão das Puas. |

## 4. Plano de implementação

### Fase 1 — Capacidade e estado
- [ ] Criar capacidade de repetição de dado de localização e implementar `CapitaoAtirador` com limite conforme decisão.
- [ ] Adicionar testes de repetição, Puas e múltiplos impactos.

### Fase 2 — Integração
- [ ] Integrar no passo de localização de impacto do combate naval e no ataque mercante quando aplicável; usar continuação tipada.
- [ ] Consumir uso, registrar evento e recalcular dano.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante`, cartão/ajuda.
- [ ] Cobrir `GloriaEspecialistaTest`, `RegistroEspecialistasTest`, `CombateNavalTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Acerto com canhão + Capitão atirador | Oferece repetir localização; nova localização aplicada. |
| Domínio | Múltiplos impactos | Limite/regra confirmada por acerto ou batalha; não repetir sem acerto. |
| Domínio | Puas | Disparo das Puas também oferece a repetição conforme regra. |
| UI | Decisão de localização | Dado atual, opção de repetir e nova localização visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Pendência `cada-vez-multiplos-impactos` resolvida (2026-12-27): a repetição é **por acerto** (1 dado por disparo que causa impacto), com escopo canhões (ATIRAR e Armas de longo alcance) + Puas.
- Interage com canhões giratórios e com a rolagem de localização existente; evitar duas rolagens simultâneas.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
