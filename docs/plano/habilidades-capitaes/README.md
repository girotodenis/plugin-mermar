# Habilidades especiais de capitão — plano de implementação

> Plano para fechar as **7 habilidades especiais de capitão** que ainda têm
> pendência de confirmação de regra ou de implementação. As outras **9
> habilidades** já estão 100% implementadas e **não têm plano**.
>
> Fontes de leitura: [docs/capitaes.md](../../capitaes.md) e
> `mermar-core/src/main/resources/mermar/catalogos/capitaes.xml`.

## Escopo

O catálogo oficial tem **16 capitães** (`CAP-01`..`CAP-16`), cada um com uma
habilidade especial em `capitaes.xml`. A classificação usada aqui:

- **100% implementada (sem plano):** a habilidade não tem pendência de
  confirmação em `docs/capitaes.md`, possui estratégia registrada em
  `RegistroHabilidadesCapitao`, consumo no agregado (`Partida`/`Preparacao`) e
  cenário coberto em `EfeitosHabilidadesCapitaesTest`.
- **Com plano (H01..H07):** a habilidade tem, em `docs/capitaes.md`, uma
  pendência explícita de confirmação ("precisam ser confirmados", "confirmar",
  "pendente"). O código atual é **provisório** e precisa de decisão do usuário
  (portão G0) antes de ser considerado definitivo.

## Inventário das 16 habilidades

| Capitão | Código | Status | Plano |
|---|---|---|---|
| `CAP-01` Yu Quan | `MODIFICACOES_POR_UM_OURO` | ✅ 100% — sem plano | — |
| `CAP-02` Pepijn van Avezaath | `CARGA_ADICIONAL_E_MUNICOES_INICIAIS` | ✅ 100% — sem plano | — |
| `CAP-03` Frances Wright | `REPARO_GRATUITO_PORTO_INGLES` | ✅ 100% — sem plano | — |
| `CAP-04` Cinco de Irapuato | `OURO_ENTERRADO_PORTO_ADICIONAL` | ✅ 100% — sem plano | — |
| `CAP-05` Meike Beerens | `DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS` | ✅ 100% — sem plano | — |
| `CAP-06` Felipe de los Reyes | `MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA` | ✅ 100% — sem plano | — |
| `CAP-07` Sikuma | `REPETIR_SUCESSOS_RASTREAR_PIRATAS` | ☐ pendente de G0 | [cap-07-sikuma.md](./cap-07-sikuma.md) |
| `CAP-08` Gaspar de Rivera | `CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL` | ☐ pendente de G0 | [cap-08-gaspar-de-rivera.md](./cap-08-gaspar-de-rivera.md) |
| `CAP-09` Frederico de Silva | `DOIS_RUMORES_E_REPETIR_INFLUENCIA` | ☐ pendente de G0 | [cap-09-frederico-de-silva.md](./cap-09-frederico-de-silva.md) |
| `CAP-10` Machiel van Riebeeck | `EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA` | ✅ 100% — sem plano | — |
| `CAP-11` Dominique de Richery | `DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO` | ✅ 100% — sem plano | — |
| `CAP-12` Alexandre Villon | `ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA` | ☐ pendente de G0 | [cap-12-alexandre-villon.md](./cap-12-alexandre-villon.md) |
| `CAP-13` Nicolas Jaurés | `CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR` | ☐ pendente de G0 | [cap-13-nicolas-jaures.md](./cap-13-nicolas-jaures.md) |
| `CAP-14` Christian Marquis | `IGNORAR_TEMPESTADES` | ✅ 100% — sem plano | — |
| `CAP-15` Percival Whitewood | `COMPRAR_CARGA_EXTRA_PORTO_INGLES` | ☐ pendente de G0 | [cap-15-percival-whitewood.md](./cap-15-percival-whitewood.md) |
| `CAP-16` Thomas Nelson | `PEGAR_CARTAS_GLORIA_DESCARTADAS` | ☐ pendente de G0 | [cap-16-thomas-nelson.md](./cap-16-thomas-nelson.md) |

## Por que as 7 habilidades têm plano

`docs/capitaes.md` registra, para cada uma delas, uma decisão de regra em
aberto:

| Capitão | Pendência explícita em `docs/capitaes.md` |
|---|---|
| Sikuma | abrangência exata de "piratas" e momento da decisão |
| Gaspar de Rivera | condição "ausência de recompensas" (versão anterior dizia "vantagem"), a quem se refere e qual navio espanhol aciona |
| Frederico de Silva | a repetição cobre todos os dados ou uma seleção deles |
| Alexandre Villon | resultado de uma falha e eventuais restrições adicionais |
| Nicolas Jaurés | janela exata em que a carta extra de carga é obtida |
| Percival Whitewood | como a carta extra interage com a oferta e com o preço das mercadorias |
| Thomas Nelson | momento da escolha e interação com o limite de cartas |

As 9 demais não têm pendência de confirmação em `docs/capitaes.md` e estão
cobertas por `EfeitosHabilidadesCapitaesTest` — por isso **não** têm arquivo de
plano.

## Como usar esta pasta

- **Orquestrador (executa um arquivo por vez):**
  [00-orquestracao.md](./00-orquestracao.md).
- **Memória viva (atualizada em cada subtarefa):**
  [00-memoria.md](./00-memoria.md).
- Abra **um único arquivo de plano por subtarefa** (H01..H07), na ordem indicada
  pelo orquestrador.
- Cada plano começa pelo portão **G0** (perguntas ao usuário via `ask_user`) e
  só depois aplica código/catálogo/testes.
- Validação: `mvn -B -pl mermar-core test`,
  `mvn -B -pl plugin-mermar -am test` e `mvn -B test` na raiz no fechamento de
  onda.

## Fora deste plano

- **9 habilidades 100% implementadas:** `CAP-01`, `CAP-02`, `CAP-03`,
  `CAP-04`, `CAP-05`, `CAP-06`, `CAP-10`, `CAP-11`, `CAP-14` — não criar plano
  nem alterar código sem decisão específica.
- `docs/capitaes.md` é fonte de leitura; não editar neste plano.
- Demais planos em `docs/plano/` não fazem parte deste escopo.
