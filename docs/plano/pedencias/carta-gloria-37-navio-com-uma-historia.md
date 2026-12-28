# CARTA-GLORIA-37 — Navio com uma história

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `NAVIO_COM_UMA_HISTORIA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-37 — Navio com uma história |
| Família | GLORIA |
| Código de efeito | `NAVIO_COM_UMA_HISTORIA` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `FORA_COMBATE,COMBATE_TRIPULACAO` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-40](./carta-gloria-40-navio-com-uma-historia.md) |
| Pendências de catálogo | ✅ `momento-uso,porto-inicial,descarte-carta` resolvidas em 2026-12-27: **decisão logo após a derrota** no combate de tripulação sem reivindicação do navio; o novo capitão começa **na mesma zona do combate**; a carta é **descartada** ao usar (ver D-39) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Navio com uma história — ao perder combate de tripulação sem que o adversário reivindique o navio, permitir que o novo capitão inicie com essa embarcação, mantendo dano e recuperando tripulação.
- **Comportamento atual:** `NavioComUmaHistoria.java` marca `navioComHistoriaAtivo` (sem leitor) e devolve `navioPreservado` com o tipo do navio atual.
- **Lacuna a fechar:** Permitir que o novo capitão inicie com a embarcação perdida em combate de tripulação sem reivindicação do adversário, mantendo o dano e recuperando a tripulação; porto inicial e descarte da carta pendentes.
- **Evidência no código:** `NavioComUmaHistoria.java`; `EfeitosPersistentes.ativarNavioComHistoria` (sem consulta); `Partida.processarMorteJogador` sem uso da flag.

## 1. Solução proposta
- Guardar o navio perdido em `EfeitosPersistentes`/estado de sucessão (tipo, danos por local, tripulação e capitão morto) quando o jogador perde combate de tripulação e o adversário não reivindica/captura o navio, em `processarMorteJogador` + fluxo de `Saque`/`capturarNavio`.
- Alterar `aplicarSucessaoPendente`/sucessão em lote para, havendo a carta `NAVIO_COM_UMA_HISTORIA` e o navio preservado, criar o navio com o mesmo tipo/danos e tripulação recuperada em vez de `NaviosIniciais.criar`; decidir porto inicial e descarte conforme pendências `porto-inicial,descarte-carta`.
- Expor no estado de sucessão/saque o motivo e o navio preservado; usar `abrirDecisaoTipada` para o adversário declarar se reivindica o navio (quando o texto exigir) e para o novo capitão escolher usá-lo.
- Remover a flag global `navioComHistoriaAtivo` sem leitor e registrar resolução/evento público.

## 2. Como o usuário percebe a mudança
1. Ao perder um combate de tripulação sem que o vencedor capture o navio, o resultado informa 'Navio preservado por Navio com uma história' e, na escolha do novo capitão, aparece a opção de iniciar com a mesma embarcação.
2. A tela de sucessão/capitães mostra o tipo e os danos do navio preservado; ao confirmar, o jogador recebe o navio com a tripulação recuperada e a carta é descartada.
3. Se o adversário reivindicar o navio, a opção não aparece e a sucessão/saque seguem o fluxo atual.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaSelecaoCapitaes | Extensão de sucessão | Escolha do novo capitão/navio | Exibe bloco 'Navio preservado' com tipo, danos e opção de usá-lo. |
| TelaCombate (PainelResultado) / Saque | Extensão de resultado | Fim do combate de tripulação/saque | Mostra a preservação do navio e a decisão de reivindicação quando aplicável. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas e ajuda | Explica a preservação e o descarte da carta. |

## 4. Plano de implementação

### Fase 1 — Estado do navio
- [ ] Criar registro de navio preservado em `EfeitosPersistentes`/estado de sucessão e preencher no fim do combate de tripulação quando não houver captura.
- [ ] Integrar com `criarOportunidadeSaqueJogador`/`capturarNavio` para decidir quando o navio pode ser preservado.

### Fase 2 — Sucessão
- [ ] Alterar `aplicarSucessaoPendente`/lote e `reivindicarNavio` para usar o navio preservado (tipo/danos/tripulação) e descartar a carta no ponto confirmado.
- [ ] Definir porto inicial conforme catálogo e registrar evento/mensagem.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaSelecaoCapitaes`, resultado de combate/saque, cartas e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `Sucessao...`/`SaqueSucessaoTest`, `CombateTripulacaoCompletoTest` e `TelaSelecaoCapitaesTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Perder combate de tripulação sem captura + carta | Novo capitão recebe o mesmo tipo/danos, tripulação recuperada e carta descartada. |
| Domínio | Adversário captura/reivindica o navio | Navio não é preservado; fluxo de saque/sucessão atual. |
| Domínio | Sem carta | Sucessão normal inalterada. |
| UI | Tela de sucessão | Mostra tipo/danos e permite escolher o navio preservado. |

## 6. Dependências, riscos e decisões de catálogo
- Pendências `momento-uso,porto-inicial,descarte-carta`: confirmar no manual antes de fixar porto e descarte.
- Interage com `Saque`, captura de navio e sucessão em lote; evitar duplicar criação de navio.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
