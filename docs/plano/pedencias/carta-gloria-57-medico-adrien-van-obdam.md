# CARTA-GLORIA-57 — Médico: Adrien van Obdam

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `MEDICO_DO_NAVIO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-57 — Médico: Adrien van Obdam |
| Família | GLORIA |
| Código de efeito | `MEDICO_DO_NAVIO` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `COMBATE_NAVAL,COMBATE_TRIPULACAO,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-60](./carta-gloria-60-medico-david-byfield.md) |
| Pendências de catálogo | `identidade-adrien-van-obdam` — ✅ resolvida em 2026-12-27: dois especialistas distintos com o mesmo nome (Comissário em P13 e Médico em P12); pendência removida do catálogo (ver D-19) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Médico: Adrien van Obdam — médico do navio: após batalha, inclusive ataque mercante, testar Liderança e recuperar uma tripulação por sucesso; imunidade a Praga.
- **Comportamento atual:** Apenas contratação, posse, saque, sucessão e exibição em catálogo/JSON.
- **Lacuna a fechar:** Após batalha (inclusive ataque mercante), testar Liderança e recuperar 1 tripulação por sucesso; imunidade a Praga.
- **Evidência no código:** `TipoEspecialista.MEDICO_DO_NAVIO` sem estratégia em `RegistroEspecialistas`.

## 1. Solução proposta
- Adicionar capacidade pós-batalha de especialista (`EfeitoPosBatalhaEspecialista`/`RecuperacaoTripulacaoEspecialista`) registrada em `RegistroEspecialistas` para `MEDICO_DO_NAVIO` e implementada por uma estratégia `MedicoDoNavio`.
- Gatilho ao fim de batalha naval, combate de tripulação e ataque mercante: testar Liderança e recuperar 1 tripulação por sucesso, respeitando o máximo do navio; registrar evento privado/público e não disparar sem batalha.
- Implementar a imunidade a Praga no evento `PRAGA`/`Praga.java`: o jogador com Médico a bordo não sofre o impacto/bloqueio correspondente, conforme a regra confirmada.
- Ampliar `ContextoEspecialista` com operações de teste de perícia/tripulação (ou novo contexto específico) e expor o passivo no cartão do especialista/ajuda.

## 2. Como o usuário percebe a mudança
1. Ao final de uma batalha naval, combate de tripulação ou ataque mercante, a tela de resultado mostra 'Médico do navio: teste de Liderança' e os dados rolados.
2. Cada sucesso recupera 1 tripulante; a barra de tripulação é atualizada e o histórico registra.
3. Quando o evento Praga ocorre, o jogador com Adrien van Obdam a bordo vê que está imune e não recebe o impacto correspondente.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate / TelaAtaqueMercante | Extensão de resultado | Fim de batalha/ataque mercante | Bloco de pós-batalha com teste de Liderança e tripulação recuperada. |
| TelaFeedbackEvento / TelaResolucaoEvento | Extensão de evento | Evento Praga | Exibe imunidade do Médico e evita aplicação do impacto/dano. |
| CartasJogadorPanel / CartasCatalogoPanel / AjudaContextual | Extensão informativa | Cartão do especialista e ajuda | Mostra o passivo de recuperação e a imunidade a Praga. |

## 4. Plano de implementação

### Fase 1 — Contrato e estratégia
- [ ] Criar capacidade pós-batalha de especialista e registrar `MEDICO_DO_NAVIO` em `RegistroEspecialistas` com a estratégia `MedicoDoNavio`.
- [ ] Ampliar o contexto de especialista com teste de Liderança e alteração de tripulação; adicionar testes unitários.

### Fase 2 — Gatilhos pós-batalha e Praga
- [ ] Invocar o passivo em `finalizarCombateAtual` e no fim de `resolverAtaqueMercante`, limitando a tripulação ao máximo e registrando eventos.
- [ ] Integrar a imunidade em `Praga`/cálculo de impacto do evento, sem alterar a visão pública.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante`, `TelaFeedbackEvento` e cartões de especialista/ajuda.
- [ ] Cobrir `GloriaEspecialistaTest`, `RegistroEspecialistasTest`, `CombateNavalTest`, `EventoCartaResolucaoTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Batalha/ataque mercante com Médico | Teste de Liderança executado; recupera 1 tripulação por sucesso até o máximo. |
| Domínio | Sem Médico ou sem batalha | Nenhum teste/recuperação. |
| Domínio | Evento Praga com Médico | Imunidade aplicada; sem Médico, efeito normal. |
| UI | Resultado e feedback de evento | Teste, recuperação e imunidade exibidos corretamente. |

## 6. Dependências, riscos e decisões de catálogo
- ✅ `identidade-adrien-van-obdam` resolvida em 2026-12-27 (usuário): "Adrien van Obdam" em CARTA-GLORIA-56 (Comissário, P13) e CARTA-GLORIA-57 (Médico, P12) são **dois especialistas distintos** com o mesmo nome; ambas as cartas permanecem e a pendência saiu do catálogo (D-19).
- Definir se o teste ocorre após qualquer batalha (inclusive derrota/empate) e se o médico precisa continuar a bordo.
- Interage com tripulação zero/limite do navio e com o evento Praga; confirmar alcance da imunidade no manual.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
