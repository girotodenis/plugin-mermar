# CARTA-GLORIA-11 — Traído

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P** · prioridade **P2** · código de efeito `TRAIDO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-11 — Traído |
| Família | GLORIA |
| Código de efeito | `TRAIDO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `FORA_COMBATE` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ✅ `sem-ouro,atividades-pendentes` resolvidas em 2026-12-27: sem 5 ouros o pirata **é obrigado a escapar**; "escapar pelo restante do turno" **encerra o turno** do pirata, consumindo as ações restantes (ver D-41) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Traído — após jogador pirata escolher ação de porto, testar Liderança; em falha, pagar 5 ouros e continuar ou tentar escapar pelo restante do turno.
- **Comportamento atual:** Exige capitão pirata; teste de Liderança; falha com >= 5 ouros paga 5, sem 5 encerra o turno do jogador.
- **Lacuna a fechar:** Gatilho "após jogador pirata escolher ação de porto"; escolha explícita entre pagar 5 e continuar ou tentar escapar pelo restante do turno; pendências `sem-ouro,atividades-pendentes`.
- **Evidência no código:** `Traido.java`; sem gatilho em `executarAcaoPorto`; pendência no catálogo.

## 1. Solução proposta
- Adicionar gatilho quando um jogador pirata escolhe ação de porto: em `Partida`/`executarAcaoPorto` (ou abertura da ação de porto) verificar se outro jogador tem `TRAIDO` e oferecer a reação 'Testar Liderança'.
- Implementar a escolha após a falha: 'Pagar 5 ouros e continuar' ou 'Tentar escapar pelo restante do turno'; definir pela pendência `atividades-pendentes` quais ações/atividades ficam bloqueadas e tratar `sem-ouro`.
- Corrigir `Traido` para não depender de uso antecipado da carta, exigir capitão pirata e validar saldo; consumir carta após a reação.
- Usar `abrirDecisaoTipada`/`ContinuacaoDecisao` e registrar evento público/mensagem privada com o resultado.

## 2. Como o usuário percebe a mudança
1. Quando um jogador pirata escolhe uma ação de porto, o dono de Traído recebe a janela de reação para testar Liderança.
2. Em falha, a tela oferece 'Pagar 5 ouros e continuar' ou 'Tentar escapar pelo restante do turno'; o pirata vê o resultado e as ações disponíveis atualizadas.
3. Sem 5 ouros, a opção de pagar fica desabilitada com o motivo; sem carta ou sem pirata, nada acontece.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| PainelAcaoPortoModal / DialogoAcaoPorto | Extensão/decisão | Ao abrir a ação de porto de um pirata | Exibe reação do dono da carta e, no pirata, o resultado e as ações bloqueadas. |
| DialogoDecisaoGloria (novo) | Diálogo de reação | Sobreposição ao fluxo de porto | Mostra teste, opções pagar/escapar e motivo quando sem ouro. |
| MenuAcoesFlutuante / AcoesPanel / AjudaContextual | Extensão de estado/ajuda | Submenus do pirata | Reflete o bloqueio do restante do turno e explica a carta. |

## 4. Plano de implementação

### Fase 1 — Regra e estado
- [ ] Revisar `Traido` e o estado de reação (quem testa, o que bloqueia no turno) conforme padrão do manual/catálogo.
- [ ] Adicionar testes unitários do teste de Liderança, pagamento e bloqueio.

### Fase 2 — Gatilho no porto e decisão
- [ ] Integrar no ponto de escolha/ação de porto em `Partida`, abrindo decisão tipada sem interromper a ação do pirata antes do resultado.
- [ ] Aplicar efeito de bloqueio no restante do turno e registrar evento.

### Fase 3 — UI e testes
- [ ] Atualizar `PainelAcaoPortoModal`/`DialogoAcaoPorto`, submenus e ajuda; exibir motivo de indisponibilidade.
- [ ] Cobrir `GloriaCartasTest`, `RegraAcoesTurnoTest`, `AcoesPanelTest`/`MenuAcoesFlutuanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Pirata escolhe ação de porto com Traído em mão | Reação oferecida; falha + pagar 5 mantém ação de porto; sucesso nada. |
| Domínio | Falha + tentar escapar | Ações/atividades ficam bloqueadas conforme a decisão; o turno continua pelo restante. |
| Domínio | Sem 5 ouros ou jogador não pirata | Opção indisponível/motivo; efeito não dispara. |
| UI | Fluxo do porto | Janela de reação e estado de ações refletidos; ajuda atualizada. |

## 6. Dependências, riscos e decisões de catálogo
- Pendências `sem-ouro,atividades-pendentes`: confirmar quem testa e exatamente quais atividades ficam bloqueadas.
- Não bloquear permanentemente o turno por engano; limpar o bloqueio no fim do turno.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
