# CARTA-MISSAO-14 — Siga o caminho

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `SIGA_O_CAMINHO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-14 — Siga o caminho |
| Família | MISSAO |
| Código de efeito | `SIGA_O_CAMINHO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`quem-luta-sem-navio-espanhol,criacao-controle-batalha`~~ — ✅ resolvida em 2026-12-27 (D-52): **encontro NPC padrão** (fila de encontros, pirata controla o próprio navio); **sem navio espanhol em jogo nada mais acontece** (só os 10 ouros e a conclusão); **qualquer NPC naval espanhol ativo** é movido para a zona do pirata e ali permanece se sobreviver |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Siga o caminho — encontrar por Rastrear um jogador pirata escolhido e receber 10 ouros; o pirata enfrenta o navio naval espanhol se presente.
- **Comportamento atual:** Rastrear um jogador pirata com sucesso conclui a missão e paga 10 ouros.
- **Lacuna a fechar:** O pirata enfrentar o navio naval espanhol se presente (pendências `quem-luta-sem-navio-espanhol,criacao-controle-batalha`).
- **Evidência no código:** `Partida.concluirRastreio`; `SigaOCaminho.java`; pendências no catálogo.

## 1. Solução proposta
- Adicionar hook pós-rastreio bem-sucedido: se o alvo é jogador pirata, concluir (10 ouros) e, se houver navio naval espanhol na zona, criar/enfrentar a batalha do pirata contra esse navio (`quem-luta-sem-navio-espanhol,criacao-controle-batalha`).
- Definir quem controla a batalha e o que ocorre sem navio espanhol; modelar com `Partida`/máquina de combate e NPC existente, respeitando alvo e zona.
- Registrar no relatório/resultado do rastreio o encontro e a batalha; limpar/tratar a missão.
- Manter reivindicação sem teste em P08 e conclusão apenas para alvo pirata.

## 2. Como o usuário percebe a mudança
1. Ao rastrear com sucesso um jogador pirata, o relatório mostra a conclusão (10 ouros) e, se houver navio espanhol na zona, informa que o pirata o enfrenta.
2. A batalha aparece na tela de combate com os participantes corretos; sem navio espanhol, o jogador vê o resultado conforme regra confirmada.
3. O histórico registra a conclusão da missão e o desfecho do encontro.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaRelatorioMissao / resultado de Rastrear | Extensão de resultado | Rastreio bem-sucedido de pirata | Mostra conclusão, 10 ouros e aviso do navio espanhol. |
| TelaCombate | Extensão de participante | Batalha pirata x navio espanhol | Exibe participantes/resultados e controle. |
| AjudaContextual | Tópico de missão | Ajuda contextual | Explica o gatilho e a batalha opcional. |

## 4. Plano de implementação

### Fase 1 — Conclusão e batalha
- [ ] Estender `SigaOCaminho`/fluxo de rastreio para concluir e iniciar a batalha com o navio espanhol quando presente.
- [ ] Definir o comportamento sem navio espanhol e quem controla o NPC espanhol.

### Fase 2 — Integração no combate
- [ ] Criar/integrar o combate pirata x navio espanhol na máquina de combate, registrando eventos e tratando o resultado.
- [ ] Limpar a missão/estado e cobrir turno/ações.

### Fase 3 — UI e testes
- [ ] Atualizar resultado de rastreio, `TelaCombate` e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `RastreioMercanteTest`, `CombateNavalTest`, `TelaCombateTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Rastrear pirata com sucesso e navio espanhol na zona | 10 ouros + batalha pirata x navio espanhol. |
| Domínio | Sem navio espanhol / alvo não pirata | Comportamento confirmado / não conclui. |
| Domínio | Limpeza/registro | Missão concluída e eventos registrados; sem efeitos residuais. |
| UI | Resultado do rastreio | Conclusão, ouro e aviso/batalha visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `quem-luta-sem-navio-espanhol,criacao-controle-batalha`: confirmar controlador e resultado da batalha.~~ ✅ **G0 resolvida em 2026-12-27 (D-52)** (o `docs/missoes.md` §14 não fecha a regra; decisão do usuário):
  - **Criação e controle da batalha:** **encontro NPC padrão** — o confronto entra na mesma fila de encontros usada quando um NPC rastreia um jogador (`EncontroNpc` → ofertas de reação das cartas de glória (Grande escapada / Suborno no mar / Ele foi por ali) → `iniciarEncontroNpc`), com o **pirata controlando o próprio navio**; o combate abre na sequência da ação de Rastrear que concluiu a missão.
  - **Sem navio espanhol em jogo:** **nada mais acontece** — o jogador recebe os 10 ouros e a missão conclui; nenhum outro combate é inventado.
  - **Alcance do navio espanhol:** **qualquer NPC naval espanhol ativo** (o primeiro na ordem dos NPCs) é **movido para a zona do pirata** para o confronto e, se sobreviver, **permanece nessa zona** (texto-fonte: "permanece na zona onde encontrou o pirata").
- Pode criar combate NPC x jogador fora do turno; cuidar de ações/prioridade e evitar loop.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
