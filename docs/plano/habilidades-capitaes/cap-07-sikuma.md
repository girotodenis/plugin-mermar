# H01 — `CAP-07` Sikuma — `REPETIR_SUCESSOS_RASTREAR_PIRATAS`

| Campo | Valor |
|---|---|
| Tarefa | H01 |
| Capitão | Sikuma (`CAP-07`, porto Curaçao) |
| Código | `REPETIR_SUCESSOS_RASTREAR_PIRATAS` |
| Fonte (leitura) | `docs/capitaes.md` §Sikuma |
| Parâmetros no catálogo | `pericia=RASTREAR` |
| Estado | ✅ concluída (2026-12-30) |
| Pendência (G0) | abrangência exata de "piratas" e momento da decisão |
| Implementação atual | provisória: estratégia + decisão `RASTREAR_HABILIDADE_n` + teste |

## Regra resumida (texto-fonte)

> Pode obrigar piratas a repetir os dados bem-sucedidos em um teste de
> Rastrear. A abrangência exata de “piratas” e o momento da decisão precisam
> ser confirmados antes da implementação.

## Perguntas para G0 (usar `ask_user`)

1. **O que conta como "pirata" para a habilidade?**
   - (a) somente NPCs da categoria `PIRATA`;
   - (b) somente jogadores marcados como piratas (`Tabuleiro.ehPirata`);
   - (c) ambos (comportamento atual);
   - (d) outro critério (descrever).
2. **Qual é o momento da decisão?**
   - (a) quando Sikuma realiza um teste de Rastrear contra um alvo pirata
     (comportamento atual: oferta após a rolagem, antes de concluir o
     rastreio);
   - (b) quando um pirata realiza um teste de Rastrear (obrigar o pirata a
     repetir os dados bem-sucedidos do teste dele);
   - (c) outro momento (ex.: antes da rolagem, só quando o rastreio falha,
     etc.).
3. **Quem repete os dados?** — ponto crítico; ver "Comportamento atual".
   - (a) o pirata repete os dados bem-sucedidos do próprio teste de Rastrear;
   - (b) Sikuma repete os próprios dados bem-sucedidos no teste contra o pirata
     (implementação atual);
   - (c) outro.
4. **A repetição é opcional?** — atual: abre decisão
   `USAR_HABILIDADE`/`NAO_USAR` para Sikuma; sem uso, vale o teste original.
5. **Quantas vezes e quais dados?** — atual: uma vez por teste, somente os
   dados com sucesso, substituindo-os no resultado final.
6. **Em quais testes de Rastrear do pirata vale?** — qualquer alvo/zona ou
   somente quando o pirata rastreia Sikuma/um jogador? Inclui NPC pirata?

## Comportamento atual (provisório)

- Estratégia: `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/capitao/RepetirSucessosRastrearPiratas.java`
  (`RastrearPirataHabilidade`). Aplica quando `alvoId` não nulo, `sucessos > 0`,
  `contexto.alvoEhPirata(alvoId)` e `pericia` ausente/em branco ou
  `RASTREAR`.
- `Partida.alvoEhPirata`: jogador -> `Tabuleiro.ehPirata`; NPC ->
  `CategoriaNpc.PIRATA`.
- Fluxo em `Partida`:
  - `executarRastreio` executa o teste de Rastrear do **jogador ativo** e
    chama `continuarFluxoAposTesteRastreio`;
  - `habilidadeRepetirSucessosRastrear` localiza a habilidade e
    `continuarFluxoAposTesteRastreio` abre `RASTREAR_HABILIDADE_n` com opções
    `USAR_HABILIDADE`/`NAO_USAR`, guardando os índices dos dados com sucesso;
  - `executarRastrearHabilidade` chama `ArmasEspeciais.repetirDados` sobre
    `testeOriginal` (o teste do **próprio Sikuma**) e conclui o rastreio com o
    teste repetido.
- **Divergência semântica a confirmar:** hoje o efeito rerrola os dados
  bem-sucedidos do **teste de Sikuma** contra um alvo pirata. A leitura literal
  do texto ("obrigar piratas a repetir os dados bem-sucedidos em um teste de
  Rastrear") sugere que o **pirata** é quem deve repetir os sucessos do teste
  dele (possivelmente quando um pirata rastreia Sikuma/outro alvo). Confirmar
  a intenção em G0.
- Decisão tipada: `ContinuacaoDecisao.ContinuacaoRastrearHabilidade`.
- Teste atual: `mermar-core/src/test/java/com/dsg/nexusmod/mermar/dominio/EfeitosHabilidadesCapitaesTest.java`
  (`cap07SikumaObrigaPirataARepetirDadosBemSucedidosNoRastrear`).
- Catálogo: `capitaes.xml` item `CAP-07` (`pericia=RASTREAR`); texto ainda
  contém "abrangência e momento da decisão pendentes".

## Plano de implementação

### Passo 1 — G0

Perguntar os itens acima via `ask_user`; registrar `D-nn` na memória e nesta
seção.

### Passo 2 — Comparar decisão x comportamento atual

- **Se a decisão confirmar o comportamento atual** (Sikuma rerrola os próprios
  sucessos contra pirata, oferta após a rolagem, uma vez): apenas registrar
  evidência/testes, atualizar texto do catálogo se necessário e concluir sem
  mudança de código.
- **Se a decisão for "pirata repete os sucessos do teste dele"** (leitura
  literal): replanejar o gancho:
  - mover/duplicar a oferta para o fluxo do **pirata** que realiza Rastrear
    (jogador pirata ou NPC pirata, conforme decisão), em vez do fluxo do
    jogador ativo em `continuarFluxoAposTesteRastreio`;
  - reutilizar `ArmasEspeciais.repetirDados`/`repetirTesteComNovoId` para
    rerrolar os dados com sucesso do teste do pirata;
  - garantir que a decisão (se houver) seja apresentada ao jogador dono da
    habilidade (Sikuma), não ao pirata;
  - criar/ajustar continuação em `ContinuacaoDecisao` se o fluxo precisar
    retomar depois da decisão.
- **Se a abrangência de "pirata" mudar:** ajustar
  `RepetirSucessosRastrearPiratas.aplica` e/ou `Partida.alvoEhPirata`
  (ouvir `ContextoHabilidadeCapitao.alvoEhPirata`).

### Passo 3 — Catálogo e textos

- Atualizar `mermar-core/src/main/resources/mermar/catalogos/capitaes.xml`
  somente no item `CAP-07`, removendo a frase de pendência do
  `<habilidade-especial>` conforme a decisão.
- Se a decisão inserir novo parâmetro (ex.: escopo do alvo), adicionar em
  `HabilidadeCapitao.EfeitoProvisorio.REPETIR_SUCESSOS_RASTREAR_PIRATAS` se for
  obrigatório.
- Conferir rótulos de ajuda/UI que descrevem a habilidade
  (`plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/TelaCombate.java`,
  `CapitaesPanel.java`) e atualizar somente se a decisão mudar o texto.

### Passo 4 — Testes

Atualizar/adicionar em `EfeitosHabilidadesCapitaesTest`:

- cenário principal conforme a decisão (pirata NPC e/ou jogador pirata);
- alvo não pirata não oferta a habilidade;
- sem sucesso no teste não oferta;
- opção `NAO_USAR` mantém o resultado original;
- opção `USAR_HABILIDADE` repete somente os dados bem-sucedidos, uma vez, e
  recalcula sucessos;
- se o gatilho mudar para o teste do pirata: cobrir o fluxo do pirata como
  jogador ativo/NPC e a visão pública/privada.

### Passo 5 — Registro

Atualizar `00-memoria.md` (D-nn, status, evidência, handoff) e o status neste
arquivo; commit `H01: ...`.

## Critérios de pronto

- [x] decisão G0 registrada em `00-memoria.md` (D-73) e nesta seção;
- [x] comportamento confere com a decisão (código/catálogo/testes);
- [x] `mvn -B -pl mermar-core test` executado (7 falhas herdadas no código
      base, não relacionadas a `CAP-07`: `CatalogoSessao05Test`, `CatalogoTest`,
      `EventoNpcTest`, `MovimentoTest` (2), `PartidaVisaoTest`, `RumorEfeitosTest`);
- [x] `mvn -B -o -pl plugin-mermar -am test` executado após o ajuste de texto
      do catálogo (3 falhas herdadas no código base: `CartasCatalogoPanelTest`
      (2) e `MenuAcoesFlutuanteTest`);
- [x] plano, orquestrador e memória atualizados (✅ e handoff);
- [x] nenhuma outra habilidade ou família alterada.

## Validação

```bash
mvn -B -pl mermar-core test
mvn -B -pl plugin-mermar -am test
```

## Registro da decisão

- **D-73 (2026-12-30, G0 respondido pelo usuário):**
  - **Abrangência de "pirata":** somente **NPCs da categoria `PIRATA`**.
  - **Momento da decisão:** quando um **NPC pirata realiza um teste de Rastrear**
    (qualquer alvo/zona, em `verificarRastreioNpcs`).
  - **Quem repete:** o **próprio pirata** repete os dados bem-sucedidos do
    teste dele, **uma vez por teste**.
  - **Opcional:** o dono da habilidade (Sikuma) decide
    `USAR_HABILIDADE`/`NAO_USAR`; sem uso, vale o teste original.
  - **Decisão:** `RASTREAR_PIRATA_HABILIDADE_n`; continuação
    `ContinuacaoDecisao.ContinuacaoRastrearPirataHabilidade` retoma o loop de
    testes dos NPCs candidatos.
- **Implementação aplicada:** estratégia `RepetirSucessosRastrearPiratas`
  mantida (mesma assinatura de `RastrearPirataHabilidade.aplica`, com alvo =
  id do NPC pirata); gancho movido do fluxo do jogador ativo
  (`continuarFluxoAposTesteRastreio`/`ContinuacaoRastrearHabilidade`, removidos)
  para o fluxo `verificarRastreioNpcs`/`processarRastreioNpcs`; catálogo
  `CAP-07` com texto sem a frase de pendência.
- **Evidência:** `EfeitosHabilidadesCapitaesTest`
  (`cap07SikumaObrigaPirataNpcARepetirDadosBemSucedidosDoProprioRastrear`,
  `cap07SikumaRecusarMantemRastreioBemSucedidoDoPirata`,
  `cap07SikumaNaoOfereceQuandoPirataNaoTemSucesso`,
  `cap07SikumaNaoDisparaQuandoProprioJogadorRastreiaPirata`).
