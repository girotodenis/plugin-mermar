# CARTA-GLORIA-02 — Sobrevivente

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P1** · código de efeito `SOBREVIVENTE`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-02 — Sobrevivente |
| Família | GLORIA |
| Código de efeito | `SOBREVIVENTE` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P1** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ✅ `bens-navio-perdido` resolvida em 2026-12-27: **perde ouro, cargas, modificações/armas especiais e especialistas** do navio perdido (mantém cartas de glória, rumores, missão e recompensas); o jogador **escolhe escuna ou caravela** em decisão no início do próximo turno (ver D-37) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Sobrevivente — conservar o capitão após a morte e retomar no próximo turno com escuna ou caravela no porto de origem.
- **Comportamento atual:** `Sobrevivente.java` registra a proteção; `Partida.processarMorteJogador` consome a proteção e conserva o capitão com tripulação mínima 1.
- **Lacuna a fechar:** Retomar no próximo turno com escuna/caravela no porto de origem após a morte; bens do navio perdido permanecem pendentes.
- **Evidência no código:** `Sobrevivente.java`; `Partida.processarMorteJogador`; pendência `bens-navio-perdido`.

## 1. Solução proposta
- Completar `Partida.processarMorteJogador`: além de conservar o capitão e a tripulação mínima 1, registrar o retorno para o próximo turno com escuna/caravela no porto de origem do capitão (ou no porto definido pelo manual) e limpar a proteção consumida.
- Guardar o plano de retorno em `EfeitosPersistentes`/estado de sucessão (capitão, porto de origem, tipo de navio escolhido e prazo) e aplicá-lo em `aplicarSucessaoPendente`/início do próximo turno, criando o navio via `NaviosIniciais` em vez da sucessão normal.
- Definir e implementar o destino dos bens do navio perdido (pendência `bens-navio-perdido`: ouro, cargas, cartas, rumores, modificações) em coordenação com `descartarPossesDoCapitao`/`Saque`; nunca descartar bens em silêncio.
- Registrar evento público/mensagem privada (`GLORIA`/`SUCESSAO`) e expor em `ProjecaoVisaoPrivada` o status de retorno para a UI.

## 2. Como o usuário percebe a mudança
1. Ao perder o navio com Sobrevivente, o resultado/combate informa que o capitão sobreviveu e que o retorno ocorrerá no próximo turno com escuna ou caravela no porto de origem.
2. No início do próximo turno, o resumo/tabuleiro mostra o retorno; se a escolha do tipo ainda for necessária, o jogador escolhe escuna ou caravela e aparece atracado no porto de origem.
3. O painel de cartas mostra a resolução da carta e o que ocorreu com os bens do navio perdido; sem Sobrevivente, a sucessão normal continua.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaResumoInicioTurno | Tela existente | Início do turno seguinte à derrota | Mostra o retorno do capitão, o porto de origem e a escolha de escuna/caravela, se necessária. |
| TelaCombate (PainelResultado) / TelaAtaqueMercante | Extensão de resultado | Fim do combate/ataque em que o navio foi perdido | Exibe 'Sobrevivente: capitão conservado; retorno no próximo turno' e o que acontece com os bens. |
| CartasJogadorPanel / AjudaContextual | Extensão informativa | Aba de cartas de glória e ajuda | Mostra a resolução da carta e a regra de retorno. |

## 4. Plano de implementação

### Fase 1 — Estado e domínio
- [ ] Modelar `RetornoPortoOrigem` em `EfeitosPersistentes`/estado de sucessão e ajustar `Partida.processarMorteJogador` para registrá-lo em vez de abrir sucessão comum.
- [ ] Definir a regra de bens (pendência `bens-navio-perdido`) e extrair a criação/posicionamento do navio em helper reutilizado por `aplicarSucessaoPendente`.

### Fase 2 — Fluxo de turno e projeção
- [ ] Aplicar o retorno no início do próximo turno (`Partida`/resumo), criar o navio no porto de origem e consumir a proteção/carta.
- [ ] Expor o estado em `ProjecaoVisaoPrivada` e registrar eventos/mensagens; atualizar `VisaoFluxo`/`CoordenadorFluxoJogo` se a tela de resumo precisar destacar o retorno.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaResumoInicioTurno`, resultado de combate/ataque, `CartasJogadorPanel` e `AjudaContextual`.
- [ ] Adicionar testes em `GloriaCartasTest`, `SucessaoLoteTest`/`Sucessao...` e `Mercador...` conforme o fluxo afetado.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Derrota com Sobrevivente em mão/ativa | Capitão conservado; no próximo turno retorna no porto de origem com escuna/caravela; carta descartada. |
| Domínio | Derrota sem Sobrevivente | Fluxo de sucessão/morte atual inalterado. |
| Domínio | Bens do navio perdido | Comportamento escolhido para ouro/cargas/cartas é aplicado e documentado; sem descarte silencioso. |
| UI | Abertura do resumo no turno seguinte | Tela mostra retorno/porto e, quando aplicável, seleção de navio; ajuda explica o efeito. |

## 6. Dependências, riscos e decisões de catálogo
- Pendência `bens-navio-perdido` bloqueia a decisão sobre ouro/cargas/cartas; confirmar no manual antes de fechar a regra.
- Interage com ouro enterrado, porto de origem do capitão e limite de ações no turno; testar com sucessão normal.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
