# Ficha — ARMA_ESPECIAL · Tiros de corrente (`TIROS_DE_CORRENTE`)

| Campo | Valor |
|---|---|
| Cartas | `CARTA-ARMA_ESPECIAL-05`..`CARTA-ARMA_ESPECIAL-08` (4 cópias: 1/4..4/4) |
| Efeito | `TIROS_DE_CORRENTE` |
| Texto do catálogo | Tiros de corrente — após rolar localizações, a ficha direciona os impactos de sucesso aos mastros; aplicar a exceção que impede transferir ao casco impactos em mastros destruídos nessa rodada de uso. |
| Parâmetros | `gatilho=apos-rolar-localizacoes`, `acao=redirecionar-sucessos`, `local-impacto=MASTROS` |
| `confirmacao-pendente` | `distribuicao-por-tipo,detalhes-individuais,direitos` |
| Tarefa | C03 |
| Implementação atual | relatório: **OK**; tipo `TIROS_DE_CORRENTE` em `ArmasEspeciais`, consumido no combate naval e no ataque mercante. |

## Situação
- O relatório de 2026-12-27 classifica as 12 cartas de ARMA_ESPECIAL como **OK**
  (3 tipos implementados em `ArmasEspeciais`, `MaquinaCombateNaval`,
  `EtapaCombate`, com conversão de falha de Navegação no ataque mercante).
- A distribuição **4/4/4** (4 cópias de cada tipo) é **hipótese de transcrição**
  (`Plano 09` no cabeçalho do catálogo) a confirmar.

## Perguntas a confirmar (G0)
1. `distribuicao-por-tipo` — confirmar a distribuição **4 cópias de Ganchos, 4 de Tiros de corrente e 4 de Tiros de estilhaços** (12 cartas no total; a hipótese do catálogo).
2. `detalhes-individuais` — confirmar que, **após rolar as localizações**, a ficha direciona os **impactos de sucesso aos mastros** e que vale a **exceção que impede transferir ao casco** os impactos em mastros destruídos nessa rodada de uso.
3. `direitos` — confirmar direitos de uso do texto transcrito (o catálogo registra transcrição provisória).

## Conferência após a decisão
- [ ] Conferir `ArmasEspeciais`/`MaquinaCombateNaval`/`EtapaCombate` contra a decisão.
- [ ] Conferir a distribuição de cópias nas 4 cartas (metadado `copia` = 1/4..4/4; `ficha` de cada carta).
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- _(a preencher em C03: data, resposta do usuário, D-nn, divergências encontradas)_
