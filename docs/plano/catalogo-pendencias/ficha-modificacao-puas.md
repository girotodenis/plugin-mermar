# Ficha — MODIFICACAO · Puas (`PUAS`)

| Campo | Valor |
|---|---|
| Cartas | `CARTA-MODIFICACAO-09` (cópia 1/2), `CARTA-MODIFICACAO-10` (cópia 2/2) |
| Efeito | `PUAS` |
| Texto do catálogo | Puas — pode causar um impacto após declaração de fuga; é reativada depois do combate. |
| Parâmetros | `impacto-apos-fuga=1` |
| `confirmacao-pendente` | `classificacao-individual,excecoes-locais,direitos` |
| Tarefa | C02 |
| Implementação atual | relatório 2026-12-27: **OK**; estratégia `Puas`/`PuasCombateModificacao` em `RegistroModificacoes`. |

## Situação
- O relatório de 2026-12-27 classifica as 12 cartas de MODIFICACAO 01–12 como **OK**
  (sem lacuna de efeito); as 4 cartas 13–16 (Canhões giratórios / Armas de longo
  alcance) já foram fechadas em T01/T02 do plano de pedências.
- O que falta é confirmar a classificação individual, as exceções locais e os
  direitos do texto transcrito (pendência de transcrição provisória).

## Perguntas a confirmar (G0)
1. `classificacao-individual` — confirmar a classificação `PUAS` com **1 impacto após a declaração de fuga** e reativação depois do combate.
2. `excecoes-locais` — confirmar se há exceções locais: em que fuga o impacto se aplica (fuga de abordagem/combate de tripulação, fuga naval, ataque mercante?), qual o local do impacto e se o texto "é reativada depois do combate" significa uso único por combate.

## Conferência após a decisão
- [ ] Conferir `Puas`/`PuasCombateModificacao` e as janelas de fuga (inclui a exceção de `TIRO_FROUXO`/Puas registrada em T07).
- [ ] Aplicar `confirmacao-resolvida` nas duas cópias do catálogo (substituir `confirmacao-pendente`).
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- D-72 (2026-12-29): manter `PUAS`, com impacto após fuga e reativação após combate conforme a implementação atual.
