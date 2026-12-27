# CARTA-MODIFICACAO-14 — Canhões giratórios

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MODIFICACAO** · situação **N** · prioridade **P0** · código de efeito `CANHOES_GIRATORIOS`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MODIFICACAO-14 — Canhões giratórios |
| Família | MODIFICACAO |
| Código de efeito | `CANHOES_GIRATORIOS` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | [CARTA-MODIFICACAO-13](./carta-modificacao-13-canhoes-giratorios.md) |
| Pendências de catálogo | **Resolvidas (manual, Canhões Giratórios):** antes do Combate de Tripulação (no mar), rola 2 dados e inflige 1 impacto em `TRIPULACAO` independentemente dos sucessos; não importa quem iniciou a abordagem; não pode ser usada em Ataques Mercantes. |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Canhões giratórios — antes do Combate de Tripulação (no mar), role 2 dados. Inflija um impacto à "Tripulação" inimiga independentemente da quantidade de sucessos. Não importa quem iniciou a abordagem.
- **Comportamento atual:** O tipo existe em `TipoModificacao`, pode ser comprado/possuído e aparece no catálogo/JSON, mas não há estratégia em `RegistroModificacoes` nem uso no combate.
- **Lacuna a fechar:** Efeito de combate de abordagem: podem causar impacto em tripulação conforme o teste; restrições/exceções pendentes.
- **Evidência no código:** `RegistroModificacoes` só registra 6 dos 8 tipos; ausência de referência de combate a `CANHOES_GIRATORIOS`; pendência `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`.

## 1. Solução proposta
- Registrar estratégia em `RegistroModificacoes` e criar capacidade de combate de abordagem (`CanhoesGiratoriosModificacao`/`EfeitoCombateAbordagemModificacao`) para o tipo `CANHOES_GIRATORIOS` (hoje ausente do registro).
- Implementar o efeito no combate de abordagem: causar impacto em tripulação conforme o teste definido no manual (`teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`), respeitando restrições/exceções.
- Integrar na máquina de combate naval/abordagem (`Partida`/`MaquinaCombateNaval`) e no fluxo de impacto em `LocalImpacto.TRIPULACAO` do alvo; registrar uso/evento e limpar por batalha.
- Expor no catálogo/estaleiro/cartão do navio e na tela de combate (modificação ativa).

## 2. Como o usuário percebe a mudança
1. No estaleiro/cartão do navio, Canhões giratórios aparece como modificação instalada com o efeito 'pode causar impacto em tripulação na abordagem'.
2. Em um combate de abordagem, a tela de combate mostra o passo/opção de usar Canhões giratórios e rola o teste; o impacto em tripulação do alvo é aplicado.
3. O histórico/registro de combate mostra a modificação usada e o resultado.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaEstaleiro / CartasJogadorPanel / CartasCatalogoPanel | Extensão informativa | Estaleiro, cartão do navio e catálogo | Exibe descrição e status da modificação instalada. |
| TelaCombate | Extensão de passo/decisão | Combate de abordagem | Mostra opção/rolagem de Canhões giratórios e aplica impacto em TRIPULACAO. |
| AjudaContextual | Tópicos COMBATE / ESTALEIRO | Ajuda contextual | Explica o efeito e as restrições confirmadas. |

## 4. Plano de implementação

### Fase 1 — Estratégia e regra
- [ ] Definir no manual o teste/gatilho e restrições de Canhões giratórios; criar a estratégia e o registro em `RegistroModificacoes`.
- [ ] Adicionar testes unitários em `RegistroModificacoesTest` e da rolagem de impacto.

### Fase 2 — Integração no combate
- [ ] Integrar a capacidade na máquina de combate naval/abordagem e no fluxo de dano em TRIPULACAO do alvo.
- [ ] Registrar uso/evento e limpar estado por batalha; tratar exceções de local.

### Fase 3 — UI e testes
- [ ] Atualizar catálogo/estaleiro/cartão do navio, `TelaCombate` e ajuda.
- [ ] Cobrir `CombateNavalTest`, `CombateTripulacaoCompletoTest`, `EstaleiroTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Navio com Canhões giratórios em abordagem | Teste/rolagem gera impacto em TRIPULACAO conforme regra; sem modificação, não. |
| Domínio | Restrições/exceções confirmadas | Aplicadas conforme manual; nenhum impacto fora do permitido. |
| Domínio | Registro/limpeza | Tipo presente em `RegistroModificacoes`; uso/evento registrados; estado limpo. |
| UI | Estaleiro/catálogo e combate | Descrição e passo de combate visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Pendências `teste-gatilho,restricoes,classificacao-individual,excecoes-locais,direitos`: confirmar a regra completa no manual antes de implementar.
- Garantir que o tipo já existente em `TipoModificacao`/catálogo não quebre compra/posse e não afete as 6 modificações já registradas.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
