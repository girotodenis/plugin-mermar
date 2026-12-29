# CARTA-MISSAO-22 — Transporte de prisioneiro

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `TRANSPORTE_DE_PRISIONEIRO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-22 — Transporte de prisioneiro |
| Família | MISSAO |
| Código de efeito | `TRANSPORTE_DE_PRISIONEIRO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`frequencia-duracao-protecao,custos-limites`~~ — ✅ resolvida em 2026-12-28 (D-66): o especialista anula 1 impacto de tripulação **uma vez por batalha/ataque**, **permanente enquanto contratado**; a libertação é **decisão ao sair do porto** (Port Royal); **sem custo**, gera especialista da missão e a recompensa inglesa |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Transporte de prisioneiro — levar prisioneiro a Nassau por 10 ouros ou libertá-lo após sair do porto e contratá-lo como especialista gerando recompensa inglesa.
- **Comportamento atual:** Transporte P09→P01; Influência na reivindicação; conclusão em P01 paga 10 ouros.
- **Lacuna a fechar:** Alternativa de libertar o prisioneiro após sair do porto e contratá-lo como especialista gerando recompensa inglesa; frequência/duração/proteção/custos pendentes.
- **Evidência no código:** `Partida.concluirMissaoPorto`; `TransporteDePrisioneiro.java`; pendências `frequencia-duracao-protecao,custos-limites`.

## 1. Solução proposta
- Adicionar decisão ao sair do porto de origem (após reivindicar e sair para o mar) para libertar o prisioneiro e contratá-lo como especialista, gerando recompensa inglesa; alternativamente concluir em Nassau por 10 ouros (`frequencia-duracao-protecao,custos-limites`).
- Modelar o prisioneiro como estado da missão; ao libertar, criar especialista via `RegistroEspecialistas`/`Partida` e adicionar recompensa INGLATERRA; registrar a escolha.
- Definir frequência/duração/proteção/custos conforme manual e refletir na reivindicação/conclusão; limpar ao concluir/falhar.
- Exibir a opção na saída do porto e no relatório da missão.

## 2. Como o usuário percebe a mudança
1. Depois de reivindicar Transporte de prisioneiro e sair de Port Royal para o mar, o jogador vê a decisão 'Libertar o prisioneiro e contratá-lo como especialista?'.
2. Aceitando, o especialista aparece nos especialistas do jogador, a recompensa inglesa sobe e a missão é encerrada; recusando, segue para Nassau.
3. Ao concluir em Nassau, o relatório mostra os 10 ouros e o fim da missão.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| DialogoDecisaoGloria (novo) / diálogo de saída do porto | Diálogo/decisão | Ao sair de Port Royal para o mar | Oferece libertar o prisioneiro e explica a consequência. |
| CartasJogadorPanel / TelaRecrutamento / especialistas | Extensão de inventário | Especialistas do jogador | Mostra o prisioneiro contratado como especialista. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de resultado | Reivindicação/conclusão | Exibe 10 ouros em Nassau ou a escolha de libertação. |

## 4. Plano de implementação

### Fase 1 — Estado do prisioneiro
- [ ] Modelar prisioneiro/especialista e recompensa inglesa conforme regra; definir frequência/duração/proteção/custos.
- [ ] Implementar em `TransporteDePrisioneiro`/`ContextoEfeitoMissao` e adicionar testes.

### Fase 2 — Gatilho de saída e conclusão
- [ ] Integrar a decisão no ponto de saída do porto para o mar (após reivindicar) e a conclusão em Nassau.
- [ ] Aplicar especialista/recompensa, encerrar a missão e registrar eventos.

### Fase 3 — UI e testes
- [ ] Criar/reutilizar diálogo de decisão, atualizar inventário/especialistas, relatório e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `MovimentoTest`, `RegistroEspecialistasTest`, `CartasJogadorPanelTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Reivindicar, sair do porto | Decisão; libertar cria especialista e recompensa INGLATERRA, encerra a missão. |
| Domínio | Concluir em Nassau | 10 ouros e fim da missão; libertação só na janela correta. |
| Domínio | Licenças/custos confirmados | Restrições aplicadas sem travar o fluxo; sem missão, nada muda. |
| UI | Diálogo e especialista | Opção, resultado e especialista visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `frequencia-duracao-protecao,custos-limites`: confirmar momento exato da libertação e qual especialista é gerado.~~ ✅ **G0 resolvida em 2026-12-28 (D-66)** (decisão do usuário):
  - **Frequência da proteção:** o especialista anula 1 impacto na tripulação **uma vez por batalha/ataque** (combate de tripulação e ataque mercante), renovando em cada combate.
  - **Duração:** **permanente enquanto o especialista estiver contratado**.
  - **Momento da libertação:** **decisão tipada ao sair do porto** (Port Royal), logo após reivindicar.
  - **Custos/limites:** **sem custo**; gera um **especialista da missão** (anula 1 impacto de tripulação) e concede a **recompensa inglesa**.
- Evitar criar especialista duplicado ou conceder recompensa múltiplas vezes.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
