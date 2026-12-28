# CARTA-MISSAO-01 — Caçado

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **MISSAO** · situação **P** · prioridade **P2** · código de efeito `CACADO`.

| Campo | Valor |
|---|---|
| Carta | CARTA-MISSAO-01 — Caçado |
| Família | MISSAO |
| Código de efeito | `CACADO` |
| Situação no relatório | **P — aplicação parcial ou divergente** |
| Prioridade | **P2** |
| Janelas de uso | `—` |
| Cartas gêmeas (mesmo plano) | — |
| Pendências de catálogo | ~~`npc-criado,se-ja-em-jogo,momento-colocacao`~~ — ✅ resolvida em 2026-12-27 (D-50): NPC **dedicado da missão** (`CACADO-PIRATA`, escuna, perícias 2/2/2/2); **não cria** outro se já houver NPC pirata na zona; colocado no **início do próximo turno** do jogador; a prioridade de caça vale para **qualquer NPC pirata** enquanto a missão estiver ativa |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Caçado — transportar passageiro de Tortuga a Trinidad; enquanto ativa, prioridade de caça pirata e novo NPC pirata na zona.
- **Comportamento atual:** Transporte P04→P16, teste de Influência na reivindicação, 15 ouros em P16.
- **Lacuna a fechar:** Prioridade de caça pirata e novo NPC pirata na zona (pendência `npc-criado,se-ja-em-jogo,momento-colocacao`).
- **Evidência no código:** `Cacado.java`; `Partida.concluirMissaoPorto`/`ouroConclusaoMissao`; pendência no catálogo.

## 1. Solução proposta
- Adicionar hook de ativação/manutenção em `EfeitoMissao`/`Partida` para `CACADO`: enquanto a missão estiver ativa, priorizar a caça pirata e colocar um novo NPC pirata na zona conforme a pendência `npc-criado,se-ja-em-jogo,momento-colocacao`.
- Registrar na missão/estado um marcador do NPC criado (id, zona, regras de prioridade) e integrar no fluxo de NPCs (`RegistroNpcs`/`EventoNpc`/`Partida`): prioridade de caça pirata ao jogador e verificação de NPC já existente; remover/tratar ao concluir/falhar.
- Exibir no relatório/status da missão e no tabuleiro o NPC/efeito ativo; registrar eventos públicos/privados.
- Testar a criação no momento confirmado, a prioridade em encontro e a limpeza na conclusão/falha.

## 2. Como o usuário percebe a mudança
1. Ao reivindicar Caçado, o relatório da missão passa a mostrar 'Caçado ativo: prioridade de caça pirata e navio pirata em <zona>'.
2. No tabuleiro surge/marca-se o NPC pirata; quando um pirata/NPC entra em jogo, a prioridade de caça é aplicada e o jogador vê no histórico.
3. Ao concluir ou falhar, o marcador/NPC é removido ou marcado como inativo conforme a regra.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaRelatorioMissao / TelaResolucaoMissao | Extensão de relatório | Reivindicação/status da missão | Bloco de efeito ativo e zona do NPC/prioridade. |
| TabuleiroPanel | Extensão de estado | Zona marítima do NPC | Marcador/posição do NPC pirata criado pela missão. |
| MenuAcoesFlutuante / AjudaContextual | Extensão informativa | Menu e ajuda | Explica prioridade de caça e presença do NPC. |

## 4. Plano de implementação

### Fase 1 — Missão/NPC
- [ ] Definir no catálogo/manual o momento de colocação e se cria NPC quando já existe um na zona; modelar o marcador na missão/estado.
- [ ] Implementar em `Cacado`/`ContextoEfeitoMissao` a criação/remoção do NPC e a prioridade de caça.

### Fase 2 — Integração no fluxo de NPC
- [ ] Integrar a criação/prioridade em `Partida`/`EventoNpc`/`RegistroNpcs`, sem duplicar NPC em reivindicações repetidas.
- [ ] Registrar eventos e limpar ao concluir/falhar.

### Fase 3 — UI e testes
- [ ] Atualizar relatório de missão, tabuleiro e ajuda.
- [ ] Cobrir `MissaoEfeitosTest`, `EventoNpcTest`, `RegistroNpcsTest`, `TelaRelatorioMissaoTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | Reivindicar Caçado | Cria/registra NPC pirata na zona conforme regra confirmada; NPC aparece para encontros. |
| Domínio | Prioridade de caça pirata | Aplicada quando NPC pirata relevante entra; se já existir, comportamento confirmado. |
| Domínio | Concluir/falhar | NPC/prioridade removidos ou inativados; estado limpo. |
| UI | Relatório/tabuleiro | Efeito ativo e NPC visíveis ao jogador. |

## 6. Dependências, riscos e decisões de catálogo
- ~~Pendências `npc-criado,se-ja-em-jogo,momento-colocacao`: confirmar no manual antes de fixar criação/colocação.~~ ✅ **G0 resolvida em 2026-12-27 (D-50)**, o manual não detalha a carta:
  - **NPC criado:** NPC pirata **dedicado da missão** (id próprio, ex. `CACADO-PIRATA`), **escuna**, perícias `2/2/2/2` (mesmo perfil do `ALERTA-PIRATA` do rumor "O estoque pirata"); não reutiliza NPCs do catálogo de eventos (N04–N09).
  - **Se já em jogo:** **não cria** outro NPC — se já existir NPC pirata na zona marítima do jogador, mantém o existente e aplica apenas a prioridade de caça.
  - **Momento da colocação:** no **início do próximo turno** do jogador após a reivindicação (na zona marítima atual dele).
  - **Alcance da prioridade de caça:** **qualquer NPC pirata ativo** (não só o criado pela missão), enquanto a missão estiver ativa.
- Evitar NPC duplicado em reivindicações/tentativas e interação com outros NPCs/eventos.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
