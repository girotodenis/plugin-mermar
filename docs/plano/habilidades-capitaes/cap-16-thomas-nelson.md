# H07 — `CAP-16` Thomas Nelson — `PEGAR_CARTAS_GLORIA_DESCARTADAS`

| Campo | Valor |
|---|---|
| Tarefa | H07 |
| Capitão | Thomas Nelson (`CAP-16`, porto Port Royal) |
| Código | `PEGAR_CARTAS_GLORIA_DESCARTADAS` |
| Fonte (leitura) | `docs/capitaes.md` §Thomas Nelson |
| Parâmetros no catálogo | nenhum |
| Estado | ✅ concluída (2026-12-30) |
| Pendência (G0) | confirmar o momento da escolha e a interação com o limite de cartas |
| Implementação atual | provisória: recolha no início do turno, uma por turno, com descarte obrigatório se exceder o limite |

## Regra resumida (texto-fonte)

> Pode pegar cartas de glória descartadas por outros jogadores, inclusive as
> descartadas em consequência de mortes. Confirmar o momento da escolha e a
> interação com o limite de cartas.

## Perguntas para G0 (usar `ask_user`)

1. **Qual o momento da escolha/recolha?**
   - (a) no **início do turno** de Thomas (comportamento atual: automática se
     houver 1 carta; decisão `GLORIA_RECOLHA_n` se houver várias; no máximo
     uma carta por turno);
   - (b) imediatamente quando outro jogador descarta (reação);
   - (c) em qualquer momento do turno de Thomas;
   - (d) no fim do turno;
   - (e) outra.
2. **Quais descartes entram na fila?**
   - (a) todos os descartes de outros jogadores — limite de mão, uso de carta,
     combate, eventos, missões e mortes (comportamento atual via
     `descartarCartaGloria`);
   - (b) somente descartes por morte;
   - (c) outro subconjunto.
3. **Interação com o limite de cartas de glória na mão:**
   - (a) pode recolher e, se exceder o limite, abre descarte obrigatório
     `DESCARTE_GLORIA_n` (comportamento atual; a carta recém-recolhida pode ser
     descartada);
   - (b) só pode recolher se houver espaço no limite;
   - (c) a carta recolhida não conta para o limite;
   - (d) outra.
4. **Quantas cartas por turno?** — atual: uma (se houver várias, escolhe uma e
   as demais ficam para os próximos turnos). Confirmar se pode recolher todas
   ou uma escolha por carta.
5. **Descarte de Thomas reentra na fila?** — atual: não; a carta descartada por
   Thomas vai para o descarte e não volta para a fila de recolha dele.
   Confirmar.
6. **Thomas pode escolher não recolher?** — atual: com 1 carta recolhe
   automaticamente; com várias a decisão lista as cartas (sem opção de recusar
   explicitamente). Confirmar se precisa permitir "não recolher".

## Comportamento atual (provisório)

- Estratégia: `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/capitao/PegarCartasGloriaDescartadas.java`
  (`RecolhaCartaGloriaHabilidade`), sem estado e sem parâmetros.
- `Partida.descartarCartaGloria(donoId, carta)`: envia a carta descartada
  (`preparacao.descartarCartaGloria`) e, para cada outro jogador vivo com
  `RecolhaCartaGloriaHabilidade`, enfileira a carta em
  `estadoRumores.adicionarCartaGloriaParaRecolher`. É chamado por todos os
  fluxos de descarte (limite de mão, uso de carta, combate, eventos, missões e
  descarte de posses na morte em `descartarPossesDoCapitao`).
- `Partida.aplicarInicioTurno` chama `processarRecolhaGloriaDescartada`:
  - sem cartas ou com decisão em aberto: não faz nada;
  - uma carta: `coletarCartaGloriaDescartada` automaticamente;
  - várias: abre `GLORIA_RECOLHA_n` com os ids disponíveis
    (`ContinuacaoDecisao.ContinuacaoGloriaRecolha`); `executarGloriaRecolha`
    coleta a escolhida.
- `coletarCartaGloriaDescartada`: remove da fila e do descarte, adiciona à mão;
  se a mão exceder `limiteMaoGloria`, abre `DESCARTE_GLORIA_n`
  (`abrirDescarteObrigatorioGloria`); senão oferece glória pós-batalha
  (`AO_RECEBER_CARTA`).
- Testes atuais: `EfeitosHabilidadesCapitaesTest.cap16ThomasRecolheCartaDeGloriaDescartadaNoInicioDoProprioTurno`
  e `cap16ThomasEscolheEntreDescartesEDescartaExcedenteSemReenfileirar`.
- Catálogo: `capitaes.xml` item `CAP-16`; texto ainda diz "momento e limite
  pendentes".

## Plano de implementação

### Passo 1 — G0

Perguntar os itens acima via `ask_user`; registrar `D-nn` na memória e nesta
seção.

### Passo 2 — Comparar decisão x comportamento atual

- **Se a decisão confirmar o comportamento atual** (início do turno, uma por
  turno, descarte obrigatório se exceder o limite, todos os descartes alheios):
  registrar evidência, atualizar o texto do catálogo e concluir sem mudança de
  código.
- **Se o momento mudar:**
  - **reação imediata ao descarte:** em `descartarCartaGloria`, abrir decisão
    para Thomas (respeitando `decisaoEmAberto` e a ordem de prioridade); cuidar
    para não abrir decisão durante fluxo de outro jogador sem suspensão
    coerente;
  - **qualquer momento do turno / fim do turno:** criar comando/atividade ou
    deslocar `processarRecolhaGloriaDescartada` para o novo ponto.
- **Se o limite de mão mudar:**
  - não permitir recolher acima do limite: verificar
    `cartasGloria.size() < limiteMaoGloria` antes de coletar;
  - carta recolhida fora do limite: ajustar `coletarCartaGloriaDescartada` e
    `limiteMaoGloria`/contagem;
  - permitir recusar: adicionar opção `OPCAO_NAO_USAR`/equivalente na decisão
    `GLORIA_RECOLHA_n` e tratar no `executarGloriaRecolha`.
- **Se a quantidade/escopo mudar:** permitir coletar todas (encadear recolhas) ou
  filtrar em `descartarCartaGloria` por origem do descarte (morte etc.),
  passando a origem ao enfileirar se necessário.

### Passo 3 — Catálogo e textos

- Atualizar `capitaes.xml` somente no item `CAP-16`: remover "momento e limite
  pendentes" e descrever a decisão no `<habilidade-especial>`; ajustar
  `<parametro>` se a decisão criar parâmetro.
- Atualizar ajuda/UI apenas se o texto mudar (`CapitaesPanel`, `TelaCombate`).

### Passo 4 — Testes

Atualizar/adicionar em `EfeitosHabilidadesCapitaesTest`:

- momento decidido: recolha no início do turno (ou reação/outro) e não em outro;
- 1 carta (automática) e várias (escolha) conforme decisão;
- descarte por limite de mão, por uso de carta e por morte de outro jogador
  entram na fila;
- interação com limite de mão conforme decisão (descarte obrigatório, bloqueio
  ou não contagem);
- carta descartada por Thomas não reentra;
- limite de uma por turno (ou regra decidida);
- visão pública/privada e eventos `HABILIDADE_CAPITAO`.

### Passo 5 — Registro

Atualizar `00-memoria.md` (D-nn, status, evidência, handoff) e o status neste
arquivo; commit `H07: ...`.

## Critérios de pronto

- [x] decisão G0 registrada em `00-memoria.md` (D-79) e nesta seção;
- [x] comportamento confere com a decisão (código/catálogo/testes);
- [x] `mvn -B -pl mermar-core test` executado (7 falhas herdadas no código
      base, não relacionadas a `CAP-16`);
- [x] `mvn -B -o -pl plugin-mermar -am test` executado (3 falhas herdadas);
- [x] plano, orquestrador e memória atualizados (✅ e handoff);
- [x] nenhuma outra habilidade ou família alterada.

## Validação

```bash
mvn -B -pl mermar-core test
mvn -B -pl plugin-mermar -am test
```

## Registro da decisão

- **D-79 (2026-12-30, G0 respondido pelo usuário):**
  - **Momento:** mantido **no início do turno** de Thomas (o usuário optou por
    não refatorar os ~25 pontos de descarte para reação imediata).
  - **Descartes abrangidos:** todos os de outros jogadores, inclusive mortes.
  - **Limite de mão:** só recolhe **se houver espaço** no limite
    (`cartasGloria < limiteMaoGloria`); não há mais descarte obrigatório
    gerado pela recolha.
  - **Quantidade:** pode recolher **todas** as disponíveis — a decisão é
    encadeada, uma carta por vez, até esgotar o espaço ou as cartas.
  - **Recusar:** opção `NAO_USAR` na decisão `GLORIA_RECOLHA_n`; a recusa
    retira as cartas da fila de recolha de Thomas.
  - **Descarte do próprio Thomas:** não reentra na fila (mantido).
- **Implementação aplicada:** `processarRecolhaGloriaDescartada` sempre abre
  `GLORIA_RECOLHA_n` com as cartas disponíveis + `NAO_USAR`, somente com
  espaço no limite; `executarGloriaRecolha` trata a recusa (remove da fila) e
  encadeia a próxima oferta quando a decisão anterior não abriu outra. Catálogo
  `CAP-16` e javadoc da estratégia atualizados.
- **Evidência:** `EfeitosHabilidadesCapitaesTest`
  `cap16ThomasRecolheCartaDeGloriaDescartadaNoInicioDoProprioTurno`,
  `cap16ThomasRecolheTodasEnquantoHouverEspacoNoLimite`,
  `cap16ThomasRecusaRemoveCartasDaFila`.
