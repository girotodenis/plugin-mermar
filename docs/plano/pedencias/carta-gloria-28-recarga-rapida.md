# CARTA-GLORIA-28 — Recarga rápida

> Relatório de origem: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md) · família **GLORIA** · situação **P / D** · prioridade **P1** · código de efeito `RECARGA_RAPIDA`.

| Campo | Valor |
|---|---|
| Carta | CARTA-GLORIA-28 — Recarga rápida |
| Família | GLORIA |
| Código de efeito | `RECARGA_RAPIDA` |
| Situação no relatório | **P / D — aplicação parcial com divergência explícita** |
| Prioridade | **P1** |
| Janelas de uso | `COMBATE_NAVAL,ATAQUE_MERCANTE` |
| Cartas gêmeas (mesmo plano) | [CARTA-GLORIA-30](./carta-gloria-30-recarga-rapida.md) |
| Pendências de catálogo | nenhuma (G0 `limites,encadeamento` resolvida em 2026-12-27: rola 1 dado por impacto recém-causado, limite de 5 dados; impactos gerados **não** encadeiam nova recarga; o impacto de Canhões giratórios também dispara a recarga) |

## Texto da carta e lacuna atual
- **Texto do catálogo:** Recarga rápida — após causar impactos de canhão, rolar um dado por impacto recém-causado para novo impacto com nova localização; prevê canhões giratórios.
- **Comportamento atual:** Rola `max(1, min(5, impactos))` dados e aplica os sucessos diretamente como dano em CASCO do oponente; sem combate apenas devolve a rolagem.
- **Lacuna a fechar:** Gerar novo impacto com nova localização (e não dano direto em CASCO); considerar canhões giratórios; limites/encadeamento pendentes; no ataque mercante não há aplicação.
- **Evidência no código:** `RecargaRapida.java`; pendência `limites,encadeamento`.

## 1. Solução proposta
- Alterar `RecargaRapida`/fluxo de combate para, após causar impactos de canhão, rolar `min(5, impactos recém-causados)` dados e, por sucesso, gerar novo impacto com nova localização via máquina de combate (`PedidoDecisaoLocalImpacto`), em vez de aplicar dano direto em CASCO.
- Modelar a interação com `CANHOES_GIRATORIOS` e a pendência `limites,encadeamento` (se impactos gerados contam para nova recarga, limite por uso) para evitar loop e divergência.
- Definir e cobrir o ataque mercante conforme o texto/janela; se não suportado, exibir indisponibilidade explícita e registrar pendência em teste.
- Usar decisão/janela para a rolagem e novas localizações, consumir a carta e registrar rolagem/sucessos/impactos no histórico.

## 2. Como o usuário percebe a mudança
1. Após um disparo que causa impactos, a tela de combate mostra 'Recarga rápida' com os dados rolados por impacto e os sucessos.
2. Cada sucesso gera um novo impacto no oponente; a tela pede/seleciona a nova localização e atualiza o navio.
3. O resumo/histórico exibe os impactos extras e a carta descartada; no ataque mercante o comportamento é o definido.

## 3. Telas e menus criados ou alterados

| Tela / menu | Tipo | Onde aparece | O que muda para o jogador |
|---|---|---|---|
| TelaCombate | Extensão de resolução de impactos | Após impactos de canhão | Rolagem de recarga, sucessos e nova localização de impacto. |
| TelaAtaqueMercante | Extensão ou aviso | Ataque mercante | Janela de recarga quando suportado ou indicação de indisponibilidade até definição. |
| AjudaContextual / CartasJogadorPanel | Extensão informativa | Ajuda e aba de cartas | Explica a geração de novos impactos e limites. |

## 4. Plano de implementação

### Fase 1 — Regra e máquina
- [ ] Reescrever `RecargaRapida` e integrar ao pós-disparo da máquina de combate gerando novos impactos/localizações, não dano direto.
- [ ] Definir regras de encadeamento e interação com canhões giratórios; testes de não-loop.

### Fase 2 — Ataque mercante e decisão
- [ ] Implementar/decidir o comportamento no ataque mercante e registrar a pendência se ficar fora do escopo.
- [ ] Adicionar continuação tipada se houver escolha de localização; consumir carta.

### Fase 3 — UI e testes
- [ ] Atualizar `TelaCombate`, `TelaAtaqueMercante` e ajuda.
- [ ] Cobrir `GloriaCartasTest`, `CombateNavalTest`, `TelaCombateTest` e `TelaAtaqueMercanteTest`.

## 5. Testes e critérios de aceite

| Nível | Teste / cenário | Resultado esperado |
|---|---|---|
| Domínio | 2 impactos causados, 1 sucesso na recarga | Gera 1 novo impacto com localização sorteada; não aplica dano direto em CASCO. |
| Domínio | 0 sucessos | Nenhum impacto extra; carta descartada. |
| Domínio | Encadeamento/canhões giratórios | Limite aplicado conforme decisão; sem loop infinito; exceção tratada. |
| UI | Resolução na tela de combate | Dados, sucessos, nova localização e resumo visíveis. |

## 6. Dependências, riscos e decisões de catálogo
- Pendência `limites,encadeamento` resolvida (2026-12-27): rola 1 dado por impacto recém-causado (limite 5 dados); impactos gerados **não** encadeiam nova recarga; o impacto de Canhões giratórios também dispara a recarga.
- Depende de `CANHOES_GIRATORIOS` (MODIFICACAO 13/14) para a exceção; usar aleatoriedade injetada.

## 7. Checklist de conclusão
- [ ] Regra implementada na estratégia/capacidade correta, sem lógica de carta espalhada em `Partida`.
- [ ] Estado/flag temporário limpo ao fim da janela (combate, ataque, turno ou missão).
- [ ] Decisão tipada com continuação em `ContinuacaoDecisao` e validação na borda.
- [ ] Textos de resolução, mensagem privada, evento público e projeção privada atualizados.
- [ ] Tela/menu e ajuda contextual atualizados; cartão de especialista/catálogo quando aplicável.
- [ ] Testes de domínio, projeção e UI adicionados; suíte direcionada e completa verdes.
- [ ] Pendências de catálogo relacionadas confirmadas no manual ou mantidas explicitamente documentadas.
