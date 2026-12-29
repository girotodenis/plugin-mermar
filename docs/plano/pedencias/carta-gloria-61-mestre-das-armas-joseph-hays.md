# CARTA-GLORIA-61 — Mestre das armas: Joseph Hays

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `MESTRE_DAS_ARMAS`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-61 — Mestre das armas: Joseph Hays |
| Família | GLORIA |
| Código de efeito | `MESTRE_DAS_ARMAS` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `COMBATE_TRIPULACAO` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-64](./carta-gloria-64-mestre-das-armas-jacques-bonnaire.md) |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Mestre das armas: Joseph Hays — em combate de tripulação, não pode ser forçado a repetir Liderança e pode repetir um dado próprio em cada rodada.
- **Comportamento atual:** Apenas contratação, posse, saque, sucessão e catálogo/JSON.
- **Lacuna a fechar:** Em combate de tripulação, não poder ser forçado a repetir Liderança e poder repetir um dado próprio em cada rodada.
- **Evidência no código:** `TipoEspecialista.MESTRE_DAS_ARMAS` sem estratégia em `RegistroEspecialistas`.

## 1. Solução proposta
- Adicionar capacidade de especialista de combate de tripulação (`EfeitoCombateTripulacaoEspecialista`) com duas regras: imunidade a ser forçado a repetir Liderança e opção de repetir um dado próprio em cada rodada.
- Integrar na máquina de combate de tripulação: bloquear cartas que forçam o jogador a repetir (ex.: Rerrolar combate de tripulação usado pelo oponente) e oferecer rerrolar 1 dado próprio por rodada.
- Controlar `usoNestaRodada` e resetar no início de cada rodada; registrar o dado repetido no histórico.
- Registrar em `RegistroEspecialistas` e expor no cartão/ajuda.

## 2. Como o usuário percebe a mudança
1. Em cada rodada do combate de tripulação, o dono de Joseph Hays vê o botão 'Repetir 1 dado (Mestre das armas)' na sua rolagem.
2. Se o oponente tentar forçar a repetição do seu teste de Liderança, a ação é bloqueada com o aviso 'Mestre das armas impede'.
3. O histórico mostra o dado repetido e o uso da rodada; o cartão do especialista explica o passivo.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de combate de tripulação | Rolagem de Liderança em cada rodada | Botão de repetir 1 dado próprio e aviso de imunidade. |
| CartasJogadorPanel / CartasCatalogoPanel | Extensão informativa | Cartão do especialista | Mostra o passivo e a imunidade a repetição forçada. |
| AjudaContextual | Tópico COMBATE | Ajuda contextual | Explica o uso por rodada e a imunidade. |

## 4. Plano de implementação

### Fase 1 — Capacidade e estado
- [ ] Criar capacidade de combate de tripulação de especialista e implementar `MestreDasArmas` com estado por rodada.
- [ ] Adicionar testes unitários de repetição própria e bloqueio de repetição forçada.

### Fase 2 — Integração na máquina
- [ ] Integrar no combate de tripulação para oferecer 1 dado por rodada e bloquear efeitos que forçam repetição.
- [ ] Resetar o uso a cada rodada e registrar histórico.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, cartão/ajuda.
- [ ] Cobrir `GloriaEspecialistaTest`, `RegistroEspecialistasTest`, `MaquinaCombateTripulacaoTest`/`CombateTripulacaoCompletoTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Rodada de combate de tripulação | Pode repetir 1 dado próprio; segundo dado na mesma rodada indisponível. |
| Domínio | Oponente tenta forçar repetição | Bloqueado pelo Mestre das armas; sem especialista, permitido. |
| Domínio | Nova rodada | Uso restaurado; histórico registra. |
| UI | Botão e aviso no combate | Opção de repetir e resposta de imunidade visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Interage com Rerrolar combate de tripulação (oponente) e com empates/rodadas; confirmar se a repetição é de um dado já rolado.
- Definir se a imunidade vale contra cartas de jogador e/ou efeitos de NPC.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
