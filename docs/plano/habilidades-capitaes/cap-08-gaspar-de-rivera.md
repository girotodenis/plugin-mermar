# H02 — `CAP-08` Gaspar de Rivera — `CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL`

| Campo | Valor |
|---|---|
| Tarefa | H02 |
| Capitão | Gaspar de Rivera (`CAP-08`, porto Cartagena) |
| Código | `CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL` |
| Fonte (leitura) | `docs/capitaes.md` §Gaspar de Rivera e "Pendências para implementação" §1 |
| Parâmetros no catálogo | `navio=ESPANHOL` |
| Estado | ✅ concluída (2026-12-30) |
| Pendência (G0) | condição "ausência de recompensas" (versão anterior: "vantagem"), a quem se refere e qual navio espanhol aciona |
| Implementação atual | provisória: estratégia + decisão `NPC_ESPANHOL_n` + teste |

## Regra resumida (texto-fonte)

> Quando um navio espanhol se move, pode escolher sua direção ou cancelar o
> movimento, sob uma condição que a versão revisada descreve como ausência de
> recompensas. O significado e a abrangência dessa condição precisam de
> confirmação; a versão anterior utiliza outra expressão.

Pendência adicional em `docs/capitaes.md`:

> **Gaspar de Rivera:** a versão anterior menciona ausência de “vantagem”; a
> revisada menciona ausência de “recompensas”. Não são condições equivalentes.
> Confirmar a versão aplicável, a quem se refere a condição e qual navio
> espanhol aciona o efeito.

## Perguntas para G0 (usar `ask_user`)

1. **Qual é a condição correta?**
   - (a) "ausência de recompensas" = o jogador de Gaspar não tem recompensa
     contra a Espanha (comportamento atual: `recompensaDe(jogador, ESPANHA) <= 0`);
   - (b) "ausência de recompensas" = o navio/alvo espanhol não tem recompensa
     ativa;
   - (c) a versão anterior "ausência de vantagem" — descrever o significado;
   - (d) outra condição.
2. **A quem se refere a condição?** —
   - (a) ao jogador dono da habilidade (Gaspar);
   - (b) ao navio espanhol que se move;
   - (c) a outro jogador/capitão.
3. **Qual navio espanhol aciona o efeito?** —
   - (a) qualquer NPC naval espanhol (comportamento atual:
     `CategoriaNpc.NAVAL` + `Nacao.ESPANHA`);
   - (b) qualquer embarcação espanhola (NPC ou de jogador);
   - (c) somente embarcações de uma categoria/tipo específico.
4. **Qual movimento é controlável?**
   - (a) somente a ativação de NPC espanhol pelo evento da rodada
     (comportamento atual: `processarAtivacoesDoEvento`);
   - (b) qualquer movimento de navio espanhol em qualquer caminho (ativação
     pública `ativarNpc`, ganchos, etc.);
   - (c) outro.
5. **Quais opções de escolha?** — atual: zonas adjacentes à origem (excluindo a
   própria zona) **ou** `CANCELAR_MOVIMENTO`. Confirmar se pode escolher
   qualquer zona adjacente e se a direção original deve ser mantida fora das
   opções.
6. **Quem decide quando há mais de um jogador com Gaspar na partida?** — atual:
   primeiro jogador vivo na ordem de turnos que satisfaça a condição
   (`jogadorControladorNavioEspanhol`); confirmar prioridade.

## Comportamento atual (provisório)

- Estratégia: `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/capitao/ControlarMovimentoNavioEspanhol.java`
  (`ControlarNavioEspanholHabilidade`). Exige NPC `NAVAL` + `ESPANHA`,
  parâmetro `navio` ausente/em branco ou `ESPANHOL`, e
  `contexto.recompensaDe(jogadorId, ESPANHA) <= 0`.
- `Partida.jogadorControladorNavioEspanhol` percorre a ordem de turnos, ignora
  capitães mortos, consulta
  `habilidadeAtiva(jogador, ControlarNavioEspanholHabilidade.class)` e devolve
  o primeiro jogador cuja estratégia `podeControlar` retorne `true`.
- Único ponto de chamada atual: `Partida.processarAtivacoesDoEvento` (ativações
  de NPC do evento da rodada). Quando há controlador, abre `NPC_ESPANHOL_n`
  com as zonas adjacentes + `CANCELAR_MOVIMENTO`; `executarNpcEspanhol` aplica
  a direção escolhida ou cancela o movimento e registra evento público/privado.
- **Caminhos não cobertos hoje:** `Partida.ativarNpc` /
  `Partida.ativarNpcPorChave` (API pública) chamam
  `ativarNpcPorChaveInterno` diretamente, sem passar pelo controlador; ganchos
  (`GanchosPartida.ativarNpcs`, `ContextoNpc.moverNpc`) também movem NPCs sem
  o controle. Confirmar em G0 se a decisão exige centralizar o gancho em
  `ativarNpcPorChaveInterno`/wrapper.
- Decisão tipada: `ContinuacaoDecisao.ContinuacaoNpcEspanhol`.
- Teste atual: `EfeitosHabilidadesCapitaesTest.cap08GasparAlteraDirecaoOuCancelaMovimentoDeNavioEspanhol`
  (cobre alterar direção, cancelar e recompensa ativa bloqueando).
- Catálogo: `capitaes.xml` item `CAP-08` (`navio=ESPANHOL`); texto ainda diz
  "sob condição ainda não confirmada".

## Plano de implementação

### Passo 1 — G0

Perguntar os itens acima via `ask_user`; registrar `D-nn` na memória e nesta
seção.

### Passo 2 — Comparar decisão x comportamento atual

- **Se a decisão confirmar o comportamento atual** (NPC naval espanhol,
  `recompensaDe(jogador, ESPANHA) <= 0`, somente ativação de evento): registrar
  evidência, atualizar o texto do catálogo e concluir sem mudança de código.
- **Se a condição mudar:** ajustar
  `ControlarMovimentoNavioEspanhol.podeControlar` e, se necessário, expor no
  `ContextoHabilidadeCapitao` a informação correta (ex.: recompensa do navio),
  mantendo a estratégia sem importar `Partida`.
- **Se o alcance do movimento mudar para "qualquer movimento de navio
  espanhol":** centralizar a consulta ao controlador no caminho comum de
  movimentação de NPC (avaliar `ativarNpcPorChaveInterno` e os usos em
  `processarAtivacoesDoEvento`/`ativarNpcsDoEvento`/ganchos), evitando abrir
  decisão para NPC que não é espanhol ou para movimento que não ocorre. Cuidado
  para não duplicar decisão no caminho do evento (que já chama
  `processarAtivacoesDoEvento`).
- **Se o tipo de navio mudar** (jogador/NPC/categoria): restringir em
  `podeControlar` e no fluxo de decisão; se houver navio de jogador, definir a
  origem/destino e o efeito de cancelar.

### Passo 3 — Catálogo e textos

- Atualizar `capitaes.xml` somente no item `CAP-08`: remover a frase de
  condição não confirmada e registrar a condição decidida no
  `<habilidade-especial>`; ajustar `<parametro nome="navio">` se a decisão
  mudar.
- Atualizar rótulos de ajuda/UI apenas se o texto da habilidade mudar
  (`CapitaesPanel`, `TelaCombate`).

### Passo 4 — Testes

Atualizar/adicionar em `EfeitosHabilidadesCapitaesTest`:

- NPC naval espanhol: escolher direção adjacente, cancelar e manter movimento
  normal sem habilidade;
- condição de recompensa conforme decisão (bloqueia/permite);
- NPC de nação/categoria diferente não aciona a habilidade;
- se o alcance mudar: cobrir `ativarNpc`/`ativarNpcPorChave` e ganchos;
- prioridade entre múltiplos jogadores com a habilidade, se decidido.

### Passo 5 — Registro

Atualizar `00-memoria.md` (D-nn, status, evidência, handoff) e o status neste
arquivo; commit `H02: ...`.

## Critérios de pronto

- [x] decisão G0 registrada em `00-memoria.md` (D-74) e nesta seção;
- [x] comportamento confere com a decisão (código/catálogo/testes);
- [x] `mvn -B -pl mermar-core test` executado (7 falhas herdadas no código
      base, não relacionadas a `CAP-08`);
- [x] `mvn -B -o -pl plugin-mermar -am test` executado (3 falhas herdadas);
- [x] plano, orquestrador e memória atualizados (✅ e handoff);
- [x] nenhuma outra habilidade ou família alterada.

## Validação

```bash
mvn -B -pl mermar-core test
mvn -B -pl plugin-mermar -am test
```

## Registro da decisão

- **D-74 (2026-12-30, G0 respondido pelo usuário):**
  - **Condição:** "ausência de recompensas" = o **jogador dono da habilidade**
    (Gaspar) não tem recompensa contra a Espanha
    (`recompensaDe(jogador, ESPANHA) <= 0`).
  - **Navio que aciona:** qualquer **NPC naval espanhol** (`CategoriaNpc.NAVAL`
    + `Nacao.ESPANHA`).
  - **Movimento controlável:** **qualquer ativação/movimento de NPC espanhol**
    pelo agregado — evento da rodada, `Partida.ativarNpc`/`ativarNpcPorChave`
    (API pública e ganchos `GanchosPartida.ativarNpcs`).
  - **Opções:** zonas adjacentes à origem (sem a própria) ou
    `CANCELAR_MOVIMENTO`.
  - **Prioridade:** primeiro jogador vivo na ordem de turnos que satisfaz a
    condição.
  - **Exclusão confirmada em G0:** movimentos causados por efeitos de carta
    (`ContextoEfeitoRumor#moverNpc`: Ele foi por ali, Diário do capitão,
    Atividade naval, Siga o caminho) **não** são controláveis pela habilidade.
- **Implementação aplicada:** consulta ao controlador centralizada em
  `ativarNpcPorChaveInterno` (cobre `ativarNpc`/`ativarNpcPorChave` e a
  ativação de evento, que mantém `ContinuacaoNpcEspanhol`); nova continuação
  `ContinuacaoNpcEspanholMovimento` para a ativação avulsa; helpers
  `opcoesControleNpcEspanhol`/`abrirDecisaoControleNpcEspanhol` e
  `aplicarMovimentoNpcEspanhol` compartilhados. Catálogo `CAP-08` sem a frase
  de condição não confirmada.
- **Limitação técnica registrada:** ativações de NPC disparadas **dentro do
  efeito do evento** (`ativarNpcsDoEvento`, usado por "Muito quieto") não
  suspendem para a decisão (`permitirControle=false`) porque o pipeline de
  `EfeitoEvento` é síncrono; suspender exigiria refatorar esse pipeline (fora
  do escopo mínimo). Registrar em `00-memoria.md` se for necessário evoluir.
- **Evidência:** `EfeitosHabilidadesCapitaesTest`
  (`cap08GasparAlteraDirecaoOuCancelaMovimentoDeNavioEspanhol`,
  `cap08GasparControlaAtivacaoAvulsaDeNpcEspanhol`,
  `cap08GasparCancelaAtivacaoAvulsaDeNpcEspanhol`,
  `cap08GasparNaoControlaNpcNaoEspanhol`,
  `cap08GasparDecidePeloPrimeiroJogadorSemRecompensaNaOrdemDeTurnos`).
