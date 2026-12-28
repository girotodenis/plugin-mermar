# CARTA-GLORIA-67 — Observador: Kofi Brunsveldt

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `OBSERVADOR`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-67 — Observador: Kofi Brunsveldt |
| Família | GLORIA |
| Código de efeito | `OBSERVADOR` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-68](./carta-gloria-68-observador-julien-dubois.md) |
| Pendências de catálogo | ✅ `frequencia-repeticao,alcance-imunidade` resolvidas em 2026-12-27: **1 dado por teste de Rastrear**; imunidade **de qualquer origem** (cartas de glória, eventos/NPC e modificações) bloqueando o **efeito por inteiro** de Neblina e Escolta (ver D-34) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Observador: Kofi Brunsveldt — repetir um dado ao Rastrear e ter imunidade a Neblina e Escolta.
- **Comportamento atual:** Apenas contratação, posse, saque, sucessão e catálogo/JSON.
- **Lacuna a fechar:** Repetir um dado ao Rastrear e ter imunidade a Neblina e Escolta; frequência/alcance da imunidade pendentes.
- **Evidência no código:** `TipoEspecialista.OBSERVADOR` sem estratégia em `RegistroEspecialistas`; pendência `frequencia-repeticao,alcance-imunidade`.

## 1. Solução proposta
- Adicionar capacidade de especialista de Rastrear (`EfeitoRastreioEspecialista`) registrada em `RegistroEspecialistas`: ao Rastrear, repetir 1 dado (frequência/alcance conforme pendências `frequencia-repeticao,alcance-imunidade`).
- Integrar no fluxo `Partida.executarRastreio`/`concluirRastreio`: oferecer repetir 1 dado da rolagem de Rastrear e recalcular sucesso; controlar uso conforme decisão (proposta: 1 dado por teste).
- Implementar imunidade a Neblina e Escolta: ao sofrer efeitos `NEBLINA`/`ESCOLTA`, se o alvo possui Observador, bloquear os efeitos correspondentes conforme o alcance confirmado.
- Expor no cartão/ajuda e registrar no histórico.

## 2. Como o usuário percebe a mudança
1. Ao fazer um teste de Rastrear com Observador, o resultado mostra 'Repetir 1 dado (Observador)' após a rolagem.
2. Ao sofrer Neblina ou Escolta, o jogador vê 'Imune por Observador' e o efeito não se aplica.
3. O cartão do especialista mostra o passivo e a ajuda explica a frequência/alcance confirmados.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| AcoesPanel / MenuAcoesFlutuante / TabuleiroPanel | Extensão de resultado | Fluxo de Rastrear no tabuleiro | Exibe botão/opção de repetir 1 dado do teste de Rastrear. |
| TelaCombate / TelaAtaqueMercante | Extensão de aviso | Uso de Neblina/Escolta contra o possuidor | Mostra imunidade e motivo. |
| CartasJogadorPanel / CartasCatalogoPanel / AjudaContextual | Extensão informativa | Cartão do especialista e ajuda | Explica a repetição e as imunidades. |

## 4. Plano de implementação

### Fase 1 — Capacidade e registro
- [ ] Criar capacidade de repetição de dado em Rastrear e imunidade a Neblina/Escolta; implementar `Observador`.
- [ ] Adicionar testes unitários da repetição e das imunidades.

### Fase 2 — Integração
- [ ] Integrar no fluxo de Rastrear com decisão/seleção de dado e limite confirmado.
- [ ] Consultar o especialista nos efeitos Neblina/Escolta para bloquear o alvo protegido e registrar evento.

### Fase 3 — UI e testes
- [ ] Atualizar resultado de Rastrear, avisos de imunidade, cartão/ajuda.
- [ ] Cobrir `GloriaEspecialistaTest`, `RegistroEspecialistasTest`, `RastreioMercanteTest`, `CombateNavalTest`, `Tela...`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Rastrear com Observador | Pode repetir 1 dado e alterar o resultado; frequência/limite conforme decisão. |
| Domínio | Neblina/Escolta contra possuidor | Efeito bloqueado; sem Observador, efeito normal. |
| Domínio | Fora de Rastrear/sem alvo | Nenhum efeito; estado inalterado. |
| UI | Resultado de Rastrear e aviso | Opção de repetição e imunidade visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ✅ `frequencia-repeticao,alcance-imunidade` resolvidas em 2026-12-27 (usuário): repetição de **1 dado por teste de Rastrear**; imunidade **de qualquer origem** (cartas de glória, eventos/NPC e modificações), bloqueando o **efeito por inteiro** de Neblina e Escolta (ver D-34).
- Interage com Exploração hábil e outras reações de Rastrear; definir ordem de oferta.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
