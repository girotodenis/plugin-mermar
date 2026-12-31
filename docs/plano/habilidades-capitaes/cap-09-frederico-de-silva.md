# H03 — `CAP-09` Frederico de Silva — `DOIS_RUMORES_E_REPETIR_INFLUENCIA`

| Campo | Valor |
|---|---|
| Tarefa | H03 |
| Capitão | Frederico de Silva (`CAP-09`, porto San Juan) |
| Código | `DOIS_RUMORES_E_REPETIR_INFLUENCIA` |
| Fonte (leitura) | `docs/capitaes.md` §Frederico de Silva |
| Parâmetros no catálogo | `limiteRumores=2`, `pericia=INFLUENCIA` |
| Estado | ☐ pendente |
| Pendência (G0) | confirmar se a repetição cobre todos os dados ou uma seleção deles |
| Implementação atual | provisória: seleção de qualquer subconjunto + limite de 2 rumores + testes |

## Regra resumida (texto-fonte)

> Pode manter dois rumores e repetir dados em testes de Influência ao tentar
> obter rumores. Confirmar se a repetição cobre todos os dados ou uma seleção
> deles.

## Perguntas para G0 (usar `ask_user`)

1. **Qual o alcance da repetição?**
   - (a) repetir **todos** os dados de Influência do teste automaticamente;
   - (b) repetir uma **seleção** de dados escolhida pelo jogador
     (comportamento atual: qualquer subconjunto dos índices, inclusive todos);
   - (c) repetir somente dados específicos (ex.: só os sem sucesso ou só os com
     sucesso);
   - (d) outra regra.
2. **Quantas vezes e quando?** — atual: uma vez, depois da rolagem do teste de
   Influência ao tentar obter rumor, antes de concluir o resultado; o jogador
   pode optar por não repetir (`USAR_HABILIDADE`/`NAO_USAR`); seleção vazia
   equivale a nenhum dado repetido.
3. **Quais testes de Influência são elegíveis?** — atual: somente a atividade
   de porto "obter rumor" (`ATIVIDADE_RUMOR`, operação `OBTER`), quando o
   teste de Influência realmente acontece. Confirmar se vale para outros
   testes de Influência ou contextos de rumor.
4. **Limite de dois rumores:** — atual: `limiteRumores=2`; ao obter o terceiro
   rumor bem-sucedido abre `RUMOR_ESCOLHA_n` com os rumores atuais + o novo e
   o jogador escolhe **qual descartar** (a opção escolhida volta ao baralho;
   escolher o novo mantém os atuais). Confirmar limite 2 e a regra de troca.
5. **O parâmetro `pericia` deve exigir `INFLUENCIA`?** — atual: ausente/em
   branco ou `INFLUENCIA` ativa a repetição; confirmar se outro valor desativa
   a habilidade.

## Comportamento atual (provisório)

- Estratégia: `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/capitao/DoisRumoresERepetirInfluencia.java`
  (`LimiteRumoresHabilidade`, `RepetirInfluenciaRumorHabilidade`).
  `limiteRumores` padrão 2 (mínimo 1); `aplica` aceita `pericia` ausente/em
  branco ou `INFLUENCIA`.
- `Partida.limiteRumores` consulta a habilidade e é usado nos fluxos de rumor
  (obtenção, escolha, saque etc.).
- `Partida.executarRumorPorto` (operação `OBTER`):
  - executa o teste de Influência (salvo efeitos que dispensam teste);
  - se a habilidade existe e há dados, abre `RUMOR_HABILIDADE_n` com
    `dadosSelecionaveis` = todos os índices `0..quantidadeDados-1` e opções
    `USAR_HABILIDADE`/`NAO_USAR`; descrição: "escolher dados de Influência para
    repetir uma vez (vazio = nenhum)";
  - `executarRumorHabilidade` (em `ContinuacaoDecisao.ContinuacaoRumorHabilidade`)
    repete os dados escolhidos uma vez com `ArmasEspeciais.repetirDados` e
    conclui com o teste repetido; sem repetição usa o teste original.
- Limite de rumores: em `finalizarObterRumorPorto`, quando o jogador já tem o
  limite e obtém um novo rumor, abre `RUMOR_ESCOLHA_n` com os rumores atuais e
  o novo; a opção escolhida é a **descartada** e volta ao baralho
  (`executarRumorEscolhaMultiplo`); escolher o novo mantém os atuais.
- Testes atuais: `EfeitosHabilidadesCapitaesTest.cap09FredericoRepeteDadosSelecionadosNoTesteDeInfluenciaParaRumor`
  e `cap09FredericoMantemDoisRumoresESoExigeTrocaNoTerceiro`.
- Catálogo: `capitaes.xml` item `CAP-09` (`limiteRumores=2`, `pericia=INFLUENCIA`);
  texto ainda diz "abrangência da repetição pendente".

## Plano de implementação

### Passo 1 — G0

Perguntar os itens acima via `ask_user`; registrar `D-nn` na memória e nesta
seção.

### Passo 2 — Comparar decisão x comportamento atual

- **Se a decisão confirmar a seleção de dados (atual):** registrar evidência,
  atualizar o texto do catálogo e concluir sem mudança de código.
- **Se a decisão for "repetir todos os dados automaticamente":**
  - remover/limitar a escolha de dados: em `executarRumorPorto`, abrir decisão
    apenas `USAR_HABILIDADE`/`NAO_USAR` (ou aplicar automaticamente, conforme
    decisão) e passar `List<Integer>` com todos os índices em
    `executarRumorHabilidade`;
  - ajustar descrição da decisão e, se não houver seleção, validar que
    `ContinuacaoRumorHabilidade` continua coerente.
- **Se a decisão for "somente uma seleção com regra específica"** (ex.: só
  falhas/sucessos, quantidade fixa): filtrar `selecionaveis` e validar no
  `ValidadorDecisao`/execução; manter o mesmo fluxo.
- **Se o escopo de testes de Influência mudar:** localizar os outros pontos que
  executam testes de Influência e aplicar a habilidade somente onde a decisão
  autorizar, sem afetar outros capitães.
- **Limite de rumores:** se a decisão mudar o valor/regra, ajustar
  `DoisRumoresERepetirInfluencia.limiteRumores`/`.aplica` e o fluxo
  `RUMOR_ESCOLHA_n`.

### Passo 3 — Catálogo e textos

- Atualizar `capitaes.xml` somente no item `CAP-09`: remover "abrangência da
  repetição pendente" e descrever a regra decidida no `<habilidade-especial>`;
  ajustar `<parametro>` se a decisão exigir (ex.: parâmetro de escopo).
- Atualizar ajuda/UI apenas se o texto mudar (`CapitaesPanel`, `TelaCombate`).

### Passo 4 — Testes

Atualizar/adicionar em `EfeitosHabilidadesCapitaesTest`:

- cenário de repetição conforme a decisão (todos os dados vs seleção);
- opção `NAO_USAR` mantém o resultado original;
- seleção vazia não altera dados, se a seleção permanecer;
- limite de dois rumores e troca no terceiro;
- teste de Influência fora de rumor não recebe a habilidade (se decidido
  restringir);
- visão pública/privada e eventos `HABILIDADE_CAPITAO`.

### Passo 5 — Registro

Atualizar `00-memoria.md` (D-nn, status, evidência, handoff) e o status neste
arquivo; commit `H03: ...`.

## Critérios de pronto

- [ ] decisão G0 registrada em `00-memoria.md` (D-nn) e nesta seção;
- [ ] comportamento confere com a decisão (código/catálogo/testes);
- [ ] `mvn -B -pl mermar-core test` verde;
- [ ] `mvn -B -pl plugin-mermar -am test` verde se houver mudança de UI/texto;
- [ ] plano, orquestrador e memória atualizados (✅ e handoff);
- [ ] nenhuma outra habilidade ou família alterada.

## Validação

```bash
mvn -B -pl mermar-core test
mvn -B -pl plugin-mermar -am test
```

## Registro da decisão

- (a preencher após G0)
