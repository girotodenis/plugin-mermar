# CARTA-GLORIA-44 — Acabar com o rum

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `ACABAR_COM_O_RUM`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-44 — Acabar com o rum |
| Família | GLORIA |
| Código de efeito | `ACABAR_COM_O_RUM` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Acabar com o rum — depois de falhar em teste de Liderança ou Influência fora de combate, transformá-lo em sucesso; descartar uma carga de rum mantém a carta na mão.
- **Comportamento atual:** Sempre executa teste de Influência (converte falha em sucesso); se houver carga RUM, descarta-a para manter a carta na mão.
- **Lacuna a fechar:** Aceitar também falha em teste de Liderança; comportamento reativo "após falhar em teste fora de combate" não é conectado aos testes de Liderança/Influência existentes.
- **Evidência no código:** `AcabarComORum.java`; sem ponto reativo em testes fora de combate; implementa apenas Influência.

## 1. Solução proposta
- Adicionar hook reativo em `Partida.executarTestePericia` (fora de combate) quando o teste falhar: havendo `ACABAR_COM_O_RUM` na mão, oferecer convertê-lo em sucesso.
- Suportar Liderança e Influência (hoje só Influência) e excluir testes de combate; usar `abrirDecisaoTipada`/`ContinuacaoDecisao` e continuar o fluxo que originou o teste.
- Na conversão, manter a carta na mão se o jogador optar por descartar uma carga de `RUM`; caso contrário, consumir a carta; registrar a escolha.
- Remover/ajustar o comportamento síncrono atual que sempre executa Influência e não é reativo.

## 2. Como o usuário percebe a mudança
1. Ao falhar em um teste de Liderança ou Influência fora de combate, o jogador vê 'Acabar com o rum: transformar a falha em sucesso?'.
2. Quando houver carga de RUM, a decisão oferece 'Descartar carga de RUM e manter a carta'; sem RUM, usar consome a carta.
3. O resultado do teste na tela de origem é atualizado; em teste de combate ou sem carta, nada aparece.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoDecisaoGloria (novo) / TelaResolucaoGloria | Diálogo/decisão | Após teste fora de combate falhar | Mostra opções de conversão/descarte de RUM e prévia do sucesso. |
| TelaResolucaoMissao / TelaRelatorioMissao / TelaVendaMercadoria | Extensão de resultado | Telas que exibem testes de perícia | Passam a exibir o teste convertido/consumo da carta. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica o gatilho reativo e a permanência com RUM. |

## 4. Plano de implementação

### Fase 1 — Hook genérico de teste
- [ ] Adicionar ponto de reação a teste falho fora de combate em `executarTestePericia`/contexto, sem afetar testes internos de combate.
- [ ] Reescrever `AcabarComORum` para suportar Liderança/Influência e a opção de manter com carga de RUM.

### Fase 2 — Continuação e efeitos
- [ ] Criar continuação tipada que reentra no fluxo original com o teste ajustado; consumir/descartar carta e carga corretamente.
- [ ] Registrar evento/mensagem e testar efeitos colaterais (venda, missão, rastreio).

### Fase 3 — UI e testes
- [ ] Criar/reutilizar diálogo de decisão e atualizar ajuda/cartas.
- [ ] Cobrir `GloriaCartasTest`, `ComercioPortoTest`, `MissaoEfeitosTest`, `RastreioMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Falha em Influência fora de combate + carta | Converte em sucesso; sem RUM, carta descartada. |
| Domínio | Falha em Liderança fora de combate | Também oferece conversão; em combate não oferece. |
| Domínio | Com carga de RUM | Opção de descartar RUM mantém a carta; sem carga, consome. |
| UI | Diálogo pós-teste | Opções e resultado atualizado visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Alguns testes têm consequências imediatas (venda, missão, rastreio); garantir que a conversão reentre no mesmo fluxo sem duplicar efeitos.
- Definir se 'carga de rum' é uma carta de carga específica e se o jogador escolhe qual descartar.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
