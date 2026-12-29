# CARTA-MISSAO-04 — O pai da desculpa

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `O_PAI_DA_DESCULPA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-04 — O pai da desculpa |
| Família | MISSAO |
| Código de efeito | `O_PAI_DA_DESCULPA` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`posicao-resultante,segundo-teste-na-falha`~~ — ✅ resolvida em 2026-12-28 (D-63): depois das rolagens o jogador termina **no porto** de Curaçao; se o teste de Rastrear falhar o teste de Influência **não ocorre**; a sequência é uma **atividade de missão** escolhida pelo jogador como ação de porto |

## Texto da carta e lacuna atual
- **Texto do catálogo:** O pai da desculpa — após terminar a ação de porto, testar Rastrear e depois Influência; ambos os sucessos concluem com 10 ouros e terminam em Curaçao.
- **Comportamento atual:** Em P12 executa Rastrear e Influência; ambos com sucesso concluem e pagam 10 ouros; falha descarta a missão.
- **Lacuna a fechar:** Condição "após terminar a ação de porto", posição resultante e segundo teste na falha (pendência `posicao-resultante,segundo-teste-na-falha`).
- **Evidência no código:** `Partida.concluirSequenciaTestes`; pendência no catálogo.

## 1. Solução proposta
- Adicionar hook de conclusão após terminar a ação de porto em Curaçao (P12): executar a sequência Rastrear→Influência e só então concluir, integrando `executarAcaoPorto`/`concluirMissaoPorto` e `concluirSequenciaTestes`.
- Definir posição resultante (pendência `posicao-resultante`) e o segundo teste na falha (`segundo-teste-na-falha`): implementar o comportamento confirmado e registrar no extra/relatório.
- Garantir que a missão só conclui quando ambos os testes sucedem, pagando 10 ouros; em falha, descartar/manter conforme regra; não permitir conclusão fora da janela.
- Exibir os dois testes e o resultado/posição na tela de relatório.

## 2. Como o usuário percebe a mudança
1. Ao terminar a ação de porto em Curaçao com O pai da desculpa ativa, a tela mostra a sequência de testes Rastrear e Influência.
2. Se ambos sucedem, o relatório exibe os 10 ouros e a posição final em Curaçao; se falham, mostra o teste falho e o que acontece com a missão/posição.
3. Fora da janela (ação de porto não concluída), a missão não oferece conclusão.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de resultado | Conclusão da missão | Sequência de testes, resultado e posição final. |
| PainelAcaoPortoModal / MenuAcoesFlutuante | Extensão de indicação | Ação de porto em Curaçao | Indica a janela 'após terminar ação de porto' e o motivo quando indisponível. |
| AjudaContextual | Tópico de missão | Ajuda contextual | Explica a sequência e a condição de conclusão. |

## 4. Plano de implementação

### Fase 1 — Domínio
- [ ] Definir com o manual a posição resultante e o segundo teste em falha; modelar no estado/extra da missão.
- [ ] Ajustar `OPaiDaDesculpa`/fluxo de `concluirSequenciaTestes` para exigir o término da ação de porto.

### Fase 2 — Integração no fluxo
- [ ] Conectar a conclusão ao fim da ação de porto (não apenas ao abrir/concluir no porto) e aplicar pagamento/posição/falha.
- [ ] Registrar eventos e atualizar a projeção/relatório.

### Fase 3 — UI e testes
- [ ] Atualizar telas de porto/relatório e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `ComercioPortoTest`/`RegraAcoesTurnoTest`, `TelaRelatorioMissaoTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Concluir ação de porto em P12 com ambos os testes OK | Paga 10 ouros e aplica a posição final confirmada. |
| Domínio | Falha em Rastrear ou Influência | Comportamento confirmado (segundo teste/missão mantida/descartada) e posição correta. |
| Domínio | Tentativa fora da janela | Rejeitada; outra missão não afetada. |
| UI | Relatório da missão | Sequência, resultado e posição visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `posicao-resultante,segundo-teste-na-falha`: confirmar se 'terminar ação de porto' inclui qualquer atividade e como o navio é movido.~~ ✅ **G0 resolvida em 2026-12-28 (D-63)** (decisão do usuário):
  - **Posição resultante:** depois das rolagens (no sucesso ou na falha) o jogador termina **no porto** de Curaçao (P12).
  - **Segundo teste na falha:** se o teste de Rastrear falhar, o teste de Influência **não ocorre** — a sequência para e a missão fracassa.
  - **Momento da sequência:** Rastrear→Influência é uma **atividade de missão** escolhida pelo jogador como ação de porto em Curaçao (consome a ação de porto), e não um gatilho automático ao encerrar outra atividade.
- Cuidar da ordem com outras atividades de porto e com o bloqueio de vendas.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
