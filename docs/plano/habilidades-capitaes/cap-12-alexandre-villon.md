# H04 — `CAP-12` Alexandre Villon — `ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA`

| Campo | Valor |
|---|---|
| Tarefa | H04 |
| Capitão | Alexandre Villon (`CAP-12`, porto Basse-Terre) |
| Código | `ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA` |
| Fonte (leitura) | `docs/capitaes.md` §Alexandre Villon |
| Parâmetros no catálogo | `pericia=INFLUENCIA` |
| Estado | ✅ concluída (2026-12-30) |
| Pendência (G0) | resultado de uma falha e eventuais restrições adicionais |
| Implementação atual | provisória: teste de Influência; falha consome ação e bloqueia nova tentativa no turno |

## Regra resumida (texto-fonte)

> Pode entrar em qualquer porto; para realizar ação de porto em local
> normalmente proibido, precisa testar Influência. O resultado de uma falha e
> eventuais restrições adicionais precisam ser confirmados.

## Perguntas para G0 (usar `ask_user`)

1. **O que acontece quando o teste de Influência falha?**
   - (a) a ação é consumida, o navio permanece no mar e não pode tentar
     Aportar novamente no mesmo turno (comportamento atual:
     `falhaAportar`);
   - (b) a ação é consumida, mas pode tentar novamente enquanto tiver ações;
   - (c) a ação não é consumida;
   - (d) consequência adicional (ex.: dano, recompensa, fim do turno).
2. **Quais portos/restrições a habilidade abrange?**
   - (a) portos bloqueados por recompensa e por guerra (comportamento atual);
   - (b) também portos bloqueados por Praga (`PORTO_BLOQUEADO`);
   - (c) também outros bloqueios (descrever).
   Lembrar: porto de origem, Port Royal e efeitos que já permitem entrada não
   exigem teste (comportamento atual).
3. **A perícia é fixa em Influência?** — atual: parâmetro `pericia` padrão
   `INFLUENCIA`; confirmar se outro valor pode ser usado.
4. **A habilidade vale para ação de porto em local proibido ou também para
   apenas entrar/atracar?** — texto fala "entrar em qualquer porto" e "para
   realizar ação de porto em local normalmente proibido". Atual: o teste
   acontece no movimento de Aportar; depois de atracado, a ação de porto segue
   normal. Confirmar se a restrição se aplica ao ato de entrar ou à ação de
   porto.
5. **Falha durante reação de carta de glória:** atual pode abrir reação de
   glória à falha antes de considerar a tentativa falha; confirmar se mantém.

## Comportamento atual (provisório)

- Estratégia: `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito/capitao/EntrarEmQualquerPortoComTesteInfluencia.java`
  (`EntrarQualquerPortoHabilidade`). `ativa` exige `pericia`
  ausente/em branco ou `INFLUENCIA`; `periciaAporte` converte o parâmetro
  (padrão `INFLUENCIA`).
- `Partida.validarMovimento` (entrada em porto):
  - bloqueio por Praga continua sendo `PORTO_BLOQUEADO` (a habilidade não
    contorna);
  - bloqueio por recompensa ou guerra: se a habilidade estiver ativa, retorna
    `true` (exige teste de aporte) em vez de lançar `PORTO_PROIBIDO`.
- `Partida.continuarMovimentoAposNavioFantasma` (teste de aporte):
  - executa teste da perícia (`CONTEXTO_APORTAR`);
  - sucesso: registra evento público/privado e finaliza o movimento (consome
    ação);
  - falha: verifica reação de glória; se não houver, `falharMovimentoAporte`
    consome a ação, registra `falhaAportar`, mantém o navio no mar e devolve
    resultado com `aporte=true`, `sucesso=false`.
- Bloqueio de nova tentativa: `validarMovimento` rejeita com
  `MOVIMENTO_INVALIDO` ("Tentativa de Aportar já falhou neste turno").
- Teste atual: `EfeitosHabilidadesCapitaesTest.cap12AlexandreTestaInfluenciaParaEntrarEmPortoBloqueado`
  (falha, sucesso, guerra e porto livre).
- Catálogo: `capitaes.xml` item `CAP-12` (`pericia=INFLUENCIA`); texto ainda
  diz "resultado da falha e restrições pendentes".

## Plano de implementação

### Passo 1 — G0

Perguntar os itens acima via `ask_user`; registrar `D-nn` na memória e nesta
seção.

### Passo 2 — Comparar decisão x comportamento atual

- **Se a decisão confirmar o comportamento atual** (falha consome ação, bloqueia
  nova tentativa no turno, permanece no mar; Praga não contornada): registrar
  evidência, atualizar o texto do catálogo e concluir sem mudança de código.
- **Se a consequência da falha mudar:**
  - permitir nova tentativa: remover `turnoAtual.registrarFalhaAportar()` e o
    bloqueio em `validarMovimento` (ou ajustar a condição);
  - não consumir ação: deixar de chamar `turnoAtual.consumirAcao()` em
    `falharMovimentoAporte`;
  - consequência adicional (dano/recompensa): aplicar no mesmo ponto, com
    registro público/privado coerente.
- **Se a abrangência de portos mudar:**
  - contornar Praga: ajustar `portaBloqueadaPorPragaPara`/`validarMovimento`
    para permitir teste em vez de rejeição direta, tomando cuidado com a
    imunidade de especialista (`portaBloqueadaPorPraga` já tem fluxo de
    imunidade);
  - outros bloqueios: mapear em `validarMovimento` mantendo o teste apenas para
    os casos decididos.
- **Se perícia/parâmetro mudar:** ajustar `EntrarEmQualquerPortoComTesteInfluencia`
  e o parâmetro no catálogo.

### Passo 3 — Catálogo e textos

- Atualizar `capitaes.xml` somente no item `CAP-12`: remover "resultado da
  falha e restrições pendentes" e descrever a decisão no
  `<habilidade-especial>`.
- Atualizar ajuda/UI apenas se o texto mudar (`CapitaesPanel`, `TelaCombate`).

### Passo 4 — Testes

Atualizar/adicionar em `EfeitosHabilidadesCapitaesTest`:

- falha conforma decisão (ação consumida ou não; nova tentativa permitida ou
  bloqueada; posição do navio);
- sucesso entra no porto e consome ação;
- porto bloqueado por recompensa, por guerra e por Praga (conforme decisão);
- porto sem restrição não exige teste;
- reação de glória à falha, se a decisão mantiver;
- visão pública/privada e evento `HABILIDADE_CAPITAO`.

### Passo 5 — Registro

Atualizar `00-memoria.md` (D-nn, status, evidência, handoff) e o status neste
arquivo; commit `H04: ...`.

## Critérios de pronto

- [x] decisão G0 registrada em `00-memoria.md` (D-76) e nesta seção;
- [x] comportamento confere com a decisão (código/catálogo/testes);
- [x] `mvn -B -pl mermar-core test` executado (7 falhas herdadas no código
      base, não relacionadas a `CAP-12`);
- [x] `mvn -B -o -pl plugin-mermar -am test` executado (3 falhas herdadas);
- [x] plano, orquestrador e memória atualizados (✅ e handoff);
- [x] nenhuma outra habilidade ou família alterada.

## Validação

```bash
mvn -B -pl mermar-core test
mvn -B -pl plugin-mermar -am test
```

## Registro da decisão

- **D-76 (2026-12-30, G0 respondido pelo usuário):**
  - **Falha do teste:** a ação é consumida, o navio permanece no mar e não
    pode tentar Aportar novamente no mesmo turno (`falhaAportar`).
  - **Portos abrangidos:** bloqueados por recompensa e por guerra; portos
    bloqueados por Praga (`PORTO_BLOQUEADO`) **não** são contornados.
  - **Perícia:** Influência (`pericia`, padrão `INFLUENCIA`).
  - **Momento:** teste no movimento de Aportar; depois a ação de porto segue
    normal.
  - **Reação de glória à falha:** mantida.
- **Implementação aplicada:** nenhum código de produção alterado (comportamento
  atual já coincide com D-76). Catálogo `CAP-12` atualizado (sem a frase de
  pendência) e cenário de Praga adicionado em `EfeitosHabilidadesCapitaesTest`.
- **Evidência:** `cap12AlexandreTestaInfluenciaParaEntrarEmPortoBloqueado`
  (falha, sucesso, guerra, porto livre) e
  `cap12AlexandreNaoContornaPortoBloqueadoPorPraga`.
