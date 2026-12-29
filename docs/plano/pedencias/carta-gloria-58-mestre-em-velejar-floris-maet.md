# CARTA-GLORIA-58 — Mestre em velejar: Floris Maet

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **N** · prioridade **P0** · código de efeito `MESTRE_EM_VELEJAR`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-58 — Mestre em velejar: Floris Maet |
| Família | GLORIA |
| Código de efeito | `MESTRE_EM_VELEJAR` |
| Situação no relatório | **N — não implementado / sem aplicação efetiva** |
| Prioridade | **P0** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-59](./carta-gloria-59-mestre-em-velejar-francois-de-la-charette.md) |
| Pendências de catálogo | `nenhuma registrada no catálogo` |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Mestre em velejar: Floris Maet — uma vez por batalha, inclusive ataque mercante, repetir qualquer quantidade de dados de um teste de Navegação.
- **Comportamento atual:** Apenas contratação, posse, saque, sucessão e catálogo/JSON.
- **Lacuna a fechar:** Uma vez por batalha (inclusive ataque mercante), repetir qualquer quantidade de dados de um teste de Navegação.
- **Evidência no código:** `TipoEspecialista.MESTRE_EM_VELEJAR` sem estratégia em `RegistroEspecialistas`.

## 1. Solução proposta
- Adicionar capacidade de especialista para rerrolar dados de Navegação em combate/ataque mercante (`EfeitoCombateEspecialista`/`MestreEmVelejarEspecialista`) e registrá-la em `RegistroEspecialistas`.
- Integrar o especialista do jogador nas janelas de Navegação (`cartasGloriaRerrolarNavegacao`, `abrirJanelaGloriaNavegacaoMercante` e combate naval) como opção de repetir qualquer quantidade de dados, uma vez por batalha (incluindo ataque mercante).
- Controlar o uso por batalha/ataque em estado próprio e resetar em `finalizarCombateAtual`/fim do ataque; consumir apenas o uso, não o especialista.
- Exibir a opção mesmo sem carta de glória, indicar uso restante no cartão e registrar no histórico.

## 2. Como o usuário percebe a mudança
1. Durante uma rolagem de Navegação em combate ou ataque mercante, a janela de repetição lista 'Mestre em velejar — Floris Maet (1 uso por batalha)' além das cartas.
2. O jogador seleciona os dados e repete; após o uso, a opção desaparece até a próxima batalha.
3. O cartão do especialista mostra o passivo e o status de uso; a ajuda contextual explica.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate / TelaAtaqueMercante | Extensão de janela de Navegação | Rolagem de Navegação em combate/ataque mercante | Inclui o especialista na seleção de dados e indica uso restante. |
| CartasJogadorPanel / CartasCatalogoPanel | Extensão informativa | Cartão do especialista | Mostra o passivo de repetição e o uso por batalha. |
| AjudaContextual | Tópicos COMBATE / ATAQUE_MERCANTE | Ajuda contextual | Explica o uso único por batalha e a seleção de dados. |

## 4. Plano de implementação

### Fase 1 — Capacidade e registro
- [ ] Criar capacidade de rerrolagem de Navegação de especialista, registrá-la e implementar `MestreEmVelejar`.
- [ ] Adicionar estado de uso por batalha e testes unitários.

### Fase 2 — Integração nas janelas
- [ ] Alterar `cartasGloriaRerrolarNavegacao`/`abrirJanelaGloriaNavegacaoMercante` e o passo de Navegação do combate para listar o especialista.
- [ ] Consumir o uso ao repetir, resetar ao final e registrar resolução/evento.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante`, cartão/ajuda.
- [ ] Cobrir `GloriaEspecialistaTest`, `RegistroEspecialistasTest`, `CombateNavalTest`, `RastreioMercanteTest`/`AtaqueMercante...`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Combate naval/ataque mercante com Mestre | Opção de repetir dados de Navegação disponível; uso único por batalha. |
| Domínio | Após usar o especialista | Nova rolagem na mesma batalha não oferece; nova batalha restaura o uso. |
| Domínio | Sem especialista | Janela permanece como antes; nenhuma alteração. |
| UI | Seleção de dados e status | Especialista listado, dados selecionados e uso restante visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Definir o que conta como 'batalha' quando há várias rolagens de Navegação/rodadas; alinhar com `EfeitoCombate` das cartas.
- Evitar conflito com Rerrolar navegação/Canhão e com a seleção de dados existente.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
