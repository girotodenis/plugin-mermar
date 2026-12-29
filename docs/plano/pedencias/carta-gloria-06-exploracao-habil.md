# CARTA-GLORIA-06 — Exploração hábil

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `EXPLORACAO_HABIL`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-06 — Exploração hábil |
| Família | GLORIA |
| Código de efeito | `EXPLORACAO_HABIL` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-47](./carta-gloria-47-exploracao-habil.md) |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Exploração hábil — depois de falhar em um teste de Rastrear, considerar que a rolagem teve um sucesso.
- **Comportamento atual:** Marca `exploracaoHabilAtiva` (sem leitor) e executa um novo teste de Rastrear, convertendo falha em sucesso via `forcarSucessoUltimoTeste`.
- **Lacuna a fechar:** Comportamento reativo "depois de falhar em um teste de Rastrear, considerar um sucesso" não é conectado ao fluxo normal de Rastrear; a flag não é consumida.
- **Evidência no código:** `ExploracaoHabil.java`; `EfeitosPersistentes.ativarExploracaoHabil` (sem consulta); `Partida.executarRastreio` sem uso do código.

## 1. Solução proposta
- Conectar o efeito ao fluxo normal de Rastrear: em `Partida.executarRastreio`/`concluirRastreio`, quando o teste falhar, oferecer ao dono da carta a decisão 'Usar Exploração hábil: considerar a rolagem com um sucesso'.
- Substituir o comportamento atual (novo teste de Rastrear + `forcarSucessoUltimoTeste` + flag `exploracaoHabilAtiva` sem leitor) por uma reação sobre o teste existente; ao aceitar, adicionar 1 sucesso/recalcular `TestePericia` e seguir o fluxo de sucesso do alvo (NPC, jogador ou mercador).
- Consumir a carta após a conversão; rejeitar uso direto fora da janela de falha em Rastrear.
- Usar `abrirDecisaoTipada`/`ContinuacaoDecisao`, registrar no resultado/evento qual dado virou sucesso e exibir o rastreio atualizado.

## 2. Como o usuário percebe a mudança
1. Ao falhar em um teste de Rastrear com Exploração hábil na mão, o jogador vê a decisão 'Transformar a falha em um sucesso?' com a rolagem atual.
2. Ao confirmar, o resultado de Rastrear é atualizado para sucesso e o encontro prossegue normalmente; a carta é descartada.
3. Recusando, o rastreio falha como antes e a carta permanece na mão; o histórico mostra o ajuste quando usado.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoDecisaoGloria (novo) / TelaResolucaoGloria | Diálogo/decisão | Após o teste de Rastrear falhar | Mostra a rolagem, o botão de usar a carta e a prévia do sucesso. |
| AcoesPanel / MenuAcoesFlutuante / TabuleiroPanel | Extensão de resultado | Fluxo de Rastrear no tabuleiro | Exibe o rastreio ajustado, o alvo encontrado e o consumo da carta. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica que o efeito é reativo a uma falha de Rastrear. |

## 4. Plano de implementação

### Fase 1 — Capacidade reativa
- [ ] Criar capacidade de reação a teste de Rastrear em `dominio/efeito` e implementá-la em `ExploracaoHabil` (ajuste do teste/resultado).
- [ ] Adicionar operação ao `ContextoEfeitoGloria`/`ContextoEfeitoPartida` para recomputar o teste de Rastrear sem duplicar rolagens.

### Fase 2 — Integração no rastreio
- [ ] Em `executarRastreio`/`concluirRastreio`, após falha, abrir decisão com continuação `ContinuacaoDecisao`; ao aceitar, reutilizar o caminho de sucesso do alvo.
- [ ] Remover a flag `exploracaoHabilAtiva`/`forcarSucessoUltimoTeste` do caminho de uso antecipado e registrar extra/evento.

### Fase 3 — UI e testes
- [ ] Criar/reutilizar diálogo de decisão no controller e atualizar mensagens/ajuda.
- [ ] Testes em `GloriaCartasTest`, `RastreioMercanteTest`, `PartidaTest`/`Mercador...` para alvos jogador/NPC/mercador.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Rastrear falho com Exploração hábil | Decisão oferecida; usar converte em 1 sucesso e prossegue o encontro; carta descartada. |
| Domínio | Rastrear bem-sucedido ou recusa | Nenhuma oferta/efeito; falha original mantida e carta permanece. |
| Domínio | Uso direto da carta fora da janela | Rejeitado com mensagem clara; não cria novo teste. |
| UI | Diálogo pós-rastreio | Mostra rolagem, opção de usar e resultado atualizado. |

## 6. Dependências, riscos e decisões de catálogo
- Garantir que o sucesso convertido dispare todas as regras do alvo (combate, ataque mercante, missão).
- Interage com Observador (repetir dado) e com outras reações de Rastrear; definir ordem de oferta.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
