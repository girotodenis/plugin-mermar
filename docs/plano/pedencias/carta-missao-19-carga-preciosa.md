# CARTA-MISSAO-19 — Carga preciosa

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `CARGA_PRECIOSA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-19 — Carga preciosa |
| Família | MISSAO |
| Código de efeito | `CARGA_PRECIOSA` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`momento-cobranca-seguro,joias-capacidade-perda`~~ — ✅ resolvida em 2026-12-28 (D-65): seguro de 15 ouros cobrado **antes do teste de Influência** na reivindicação (sem reembolso se o teste falhar); joias ocupam **1 espaço** de carga; joias **perdem-se como carga comum** (se perdidas, a missão fracassa) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Carga preciosa — pagar seguro de 15 ouros antes de reivindicar; transportar joias a Bridgetown rende 35 ouros, ou devolvê-las em porto francês rende 25 ouros e recompensa inglesa.
- **Comportamento atual:** Paga seguro de 15 ouros na reivindicação; conclusão em P14 paga 35 ou em porto francês paga 25 + recompensa INGLATERRA.
- **Lacuna a fechar:** Carga de joias e perda de capacidade não são modeladas; momento do seguro pendente (pendências `momento-cobranca-seguro,joias-capacidade-perda`).
- **Evidência no código:** `Partida.reivindicarMissaoPorto`, `concluirMissaoPorto`; `TabuleiroPanel` replica exceção do porto francês.

## 1. Solução proposta
- Modelar a carga de joias da missão e a perda de capacidade correspondente; criá-la na reivindicação (após seguro) e removê-la na conclusão/descarte; integrar com `capacidadeDeCarga`/cargas existentes.
- Definir o momento da cobrança do seguro (`momento-cobranca-seguro`) e manter o pagamento de 15 ouros na reivindicação conforme decisão; refletir em `reivindicarMissaoPorto`.
- Implementar as duas opções de conclusão: Bridgetown (P14) paga 35; porto francês paga 25 + recompensa INGLATERRA; validar a presença das joias e remover a carga ao concluir.
- Exibir joias/capacidade no porão e o resultado no relatório.

## 2. Como o usuário percebe a mudança
1. Ao reivindicar Carga preciosa, o jogador vê o seguro de 15 ouros e a carga de joias ocupando espaço no porão.
2. Na tela de venda/porão, as joias aparecem como carga especial e reduzem a capacidade disponível.
3. Ao concluir em Bridgetown ou porto francês, o relatório mostra a opção escolhida, o pagamento e a recompensa inglesa (na opção B).

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| CartasJogadorPanel / TelaCompraMercadoria / TelaVendaMercadoria | Extensão de inventário | Porão do jogador | Mostra joias e capacidade ocupada; bloqueia compras incompatíveis. |
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de resultado | Reivindicação/conclusão | Mostra seguro, opções e recompensa. |
| AjudaContextual | Tópico de missão | Ajuda contextual | Explica seguro, joias e destinos. |

## 4. Plano de implementação

### Fase 1 — Carga e seguro
- [ ] Modelar carga especial de joias/capacidade e ajustar seguro na reivindicação conforme `momento-cobranca-seguro`.
- [ ] Adicionar testes de criação/remoção e bloqueio de capacidade.

### Fase 2 — Conclusão e opções
- [ ] Implementar as opções P14 (35) e porto francês (25 + recompensa INGLATERRA), exigindo as joias.
- [ ] Integrar com venda/compra e conclusão, registrando extra/evento.

### Fase 3 — UI e testes
- [ ] Atualizar porão/telas de comércio, relatório e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `ComercioPortoTest`, `CartasJogadorPanelTest`, `TelaRelatorioMissaoTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Reivindicar Carga preciosa | Paga seguro confirmado e cria joias ocupando capacidade. |
| Domínio | Concluir em P14 / porto francês | 35 ouros / 25 ouros + recompensa INGLATERRA; joias removidas. |
| Domínio | Sem joias ou capacidade violada | Rejeita; tentativa em outro porto rejeitada. |
| UI | Porão e relatório | Joias, capacidade e opções visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `momento-cobranca-seguro,joias-capacidade-perda`: confirmar se o seguro é pago na reivindicação ou depois e como as joias ocupam capacidade.~~ ✅ **G0 resolvida em 2026-12-28 (D-65)** (decisão do usuário):
  - **Momento do seguro:** os 15 ouros são cobrados **antes do teste de Influência** na reivindicação; se o teste falhar, o seguro fica pago e **não é reembolsado**.
  - **Capacidade:** as joias da missão ocupam **1 espaço** de carga enquanto ativas.
  - **Perda de carga:** as joias **perdem-se como carga comum** (dano/perda de carga pode descartá-las; se as joias se perderem, a **missão fracassa**).
- Interage com modificações de porão, compra/venda e troca de demanda.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
