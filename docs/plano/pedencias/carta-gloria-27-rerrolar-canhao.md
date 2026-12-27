# CARTA-GLORIA-27 — Rerrolar canhão

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `RERROLAR_CANHAO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-27 — Rerrolar canhão |
| Família | GLORIA |
| Código de efeito | `RERROLAR_CANHAO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-33](./carta-gloria-33-rerrolar-canhao.md), [CARTA-GLORIA-35](./carta-gloria-35-rerrolar-canhao.md) |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Rerrolar canhão — em combate naval, repetir o próprio teste de Navegação ou obrigar o oponente a repeti-lo ao atirar; no ataque mercante, cancelar um ícone de impacto.
- **Comportamento atual:** No combate naval, janela inline permite repetir o teste inteiro de Navegação quando a ação é ATIRAR; no ataque mercante, a janela de ícones cancela um impacto.
- **Lacuna a fechar:** O texto permite repetir o próprio teste ou obrigar o oponente a repeti-lo ao atirar; obrigar o oponente não é implementado; o ataque mercante só oferece cancelamento de ícone (não repetição de dados).
- **Evidência no código:** `RerrolarCanhao.java`; `Partida.processarGloriaNavegacaoNaval`; `abrirJanelaGloriaIconesMercante`.

## 1. Solução proposta
- Estender `RerrolarCanhao`/combate naval para, ao atirar, oferecer a escolha entre repetir o próprio teste de Navegação ou obrigar o oponente a repetir o dele; adicionar alvo (`AGRESSOR`/`DEFENSOR`) à decisão e à `ContinuacaoDecisao`.
- Implementar a repetição sobre o teste existente (`testeAgressor`/`testeDefensor`) com seleção de dados via `dadosSelecionaveis`, recalculando impactos/resultado do disparo; manter o cancelamento de ícone no ataque mercante.
- Corrigir `Partida`/`RerrolarCanhao` para não limitar a carta ao próprio teste; consultar imunidades (ex.: Mestre atirador) antes de obrigar o oponente.
- Consumir a carta após a rolagem e registrar no histórico o alvo/teste repetido.

## 2. Como o usuário percebe a mudança
1. Ao declarar 'Atirar' no combate naval, o jogador com Rerrolar canhão vê a decisão de repetir o próprio teste ou forçar o oponente a repetir.
2. Escolhida a opção, a tela de combate exibe os dados do teste afetado e a nova rolagem; os impactos são recalculados.
3. No ataque mercante, a carta continua disponível para cancelar um ícone de impacto.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de decisão | Após declarar ATIRAR no combate naval | Opções 'Repetir meu teste' / 'Forçar oponente' / 'Não usar' e seleção de dados. |
| TelaAtaqueMercante | Extensão de janela | Janela MERCANTE_GLORIA_ICONES | Cancelamento de impacto com nome da carta e resolução. |
| AjudaContextual | Tópico COMBATE | Ajuda contextual | Explica as duas opções e a imunidade do Mestre atirador. |

## 4. Plano de implementação

### Fase 1 — Capacidade e estratégia
- [ ] Ampliar `EfeitoCombate`/estratégia para declarar alvos permitidos e reescrever `RerrolarCanhao` com escolha de alvo.
- [ ] Adicionar testes unitários dos dois alvos e da imunidade.

### Fase 2 — Máquina de combate
- [ ] Integrar no passo pós-ATIRAR: abrir decisão com alvo/dados, repetir o teste escolhido e recalcular impactos.
- [ ] Registrar evento e consumir a carta; manter o caminho do ataque mercante.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate` (opções/alvo/dados), `TelaAtaqueMercante` e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateNavalTest`, `TelaCombateTest`, `TelaAtaqueMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | ATIRAR com Rerrolar canhão | Opções próprias/oponente; escolher oponente repete `testeDefensor` e altera impactos. |
| Domínio | Oponente com Mestre atirador | Opção de forçar repetição bloqueada/explicada; própria repetição segue permitida. |
| Domínio | Ataque mercante | Cancela 1 ícone de impacto; sem carta, fluxo normal. |
| UI | Decisão no combate | Opções, seleção de dados e resultado exibidos corretamente. |

## 6. Dependências, riscos e decisões de catálogo
- Confirmar se a repetição é do teste inteiro ou de dados escolhidos e como impactos já resolvidos são afetados.
- Interage com Mestre atirador (imunidade a Rerrolar canhão) e com Recarga rápida/canhões giratórios.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
