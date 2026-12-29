# CARTA-MISSAO-06 — Magia negra

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `MAGIA_NEGRA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-06 — Magia negra |
| Família | MISSAO |
| Código de efeito | `MAGIA_NEGRA` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor`~~ — ✅ resolvida em 2026-12-27 (D-58): primeiro teste de Liderança **ao sair do porto de reivindicação** (zona marítima de Havana); recompensa **sorteada** das pilhas, com **excedente descartado com aviso** (a missão conclui normalmente); valem os **limites atuais** (capacidade do navio e limite de rumores do capitão) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Magia negra — levar passageira a Petite Goave por 5 ouros, duas cartas de carga e um rumor; testar Liderança em cada zona marítima alcançada.
- **Comportamento atual:** Transporte P02→P05; conclusão em P05 paga 5 ouros, 2 cartas de carga e 1 rumor secreto.
- **Lacuna a fechar:** Teste de Liderança em cada zona marítima alcançada e custos/limites de carga-rumor (pendências `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor`).
- **Evidência no código:** `Partida.concluirMissaoPorto`; `MagiaNegra.java`; pendências no catálogo.

## 1. Solução proposta
- Adicionar hook de movimentação: enquanto `MAGIA_NEGRA` estiver ativa, ao entrar em cada zona marítima alcançada, executar teste de Liderança (conforme `momento-primeiro-teste`); registrar resultado/consequência no estado.
- Manter a conclusão em Petite Goave entregando 5 ouros + 2 cargas + 1 rumor, respeitando limites/capacidade; implementar armazenamento/limites conforme `armazenamento-cartas,limites-carga-rumor`.
- Definir se o teste ocorre também na zona inicial e o que acontece na falha; registrar no histórico e na tela de movimento/feedback.
- Exibir passageira/carga de missão e testes já realizados no relatório.

## 2. Como o usuário percebe a mudança
1. Ao se mover para uma nova zona marítima com Magia negra ativa, a tela mostra 'Magia negra: teste de Liderança na zona X' e o resultado.
2. O relatório/status da missão lista os testes de Liderança já feitos e o que falta; a falha mostra a consequência confirmada.
3. Na conclusão em Petite Goave, o jogador vê 5 ouros, 2 cartas de carga e 1 rumor (ou o motivo de limite).

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoDecisaoGloria (novo) / TelaFeedbackEvento / TabuleiroPanel | Extensão de feedback | Ao entrar em nova zona marítima | Mostra o teste de Liderança, resultado e consequência. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Missão ativa/conclusão | Lista testes por zona e recompensas. |
| CartasJogadorPanel | Extensão de inventário | Porão/rumores | Mostra passageira/carga de missão e rumores. |

## 4. Plano de implementação

### Fase 1 — Hook de zona e estado
- [ ] Criar hook de entrada em zona marítima para missão ativa, com registro de testes já feitos e consequência de falha.
- [ ] Implementar em `MagiaNegra`/`ContextoEfeitoMissao` e adicionar testes.

### Fase 2 — Conclusão e limites
- [ ] Garantir 5 ouros + 2 cargas + 1 rumor na conclusão, validando capacidade/limite/baralho.
- [ ] Integrar com fluxo de movimento e conclusão, sem repetir teste na mesma zona.

### Fase 3 — UI e testes
- [ ] Atualizar feedback de movimento, relatório e inventário; ajuda contextual.
- [ ] Cobrir `MissaoEfeitosTest`, `MovimentoTest`, `EventoNpcTest`/`Relatorio...`, `TelaRelatorioMissaoTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Mover para nova zona com missão ativa | Teste de Liderança executado uma vez por zona; falha registrada conforme regra. |
| Domínio | Repetir movimento na mesma zona/voltar | Comportamento confirmado; não duplicar testes indevidamente. |
| Domínio | Concluir em P05 | 5 ouros + 2 cargas + 1 rumor, respeitando capacidade/limite. |
| UI | Feedback de movimento | Teste, resultado e consequência visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `momento-primeiro-teste,armazenamento-cartas,limites-carga-rumor`: confirmar no manual antes de fixar falha e armazenamento.~~ ✅ **G0 resolvida em 2026-12-27 (D-58)** (decisão do usuário):
  - **Momento do primeiro teste:** **ao sair do porto de reivindicação** e alcançar a primeira zona marítima (a **zona de Havana**, onde a passageira embarca). Depois, um teste de **Liderança por zona marítima alcançada**, sem repetir na mesma zona (a carta §4 já prevê "sem repetir teste na mesma zona"); a **falha encerra a missão sem sucesso** (fluxo de falha comum).
  - **Armazenamento das cartas:** a recompensa é **sorteada** das pilhas (2 cartas de carga e 1 rumor); o que **não couber** (capacidade de carga do navio ou limite de rumores) é **descartado com aviso** e a **missão conclui normalmente** — não se rejeita mais a conclusão.
  - **Limites:** valem os **limites atuais** do jogo — capacidade de carga do navio para as cargas e o limite de rumores do capitão (2 por padrão, ampliável por habilidade); o baralho de rumores precisa ter carta disponível (senão o rumor simplesmente não é recebido, com aviso).
- Pode interagir com tempestades/eventos e com o limite de rumores; garantir que a falha não trave o turno.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
