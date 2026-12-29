# Ficha — MODIFICACAO · Porão estendido (`PORAO_ESTENDIDO`)

| Campo | Valor |
|---|---|
| Cartas | `CARTA-MODIFICACAO-07` (cópia 1/2), `CARTA-MODIFICACAO-08` (cópia 2/2) |
| Efeito | `PORAO_ESTENDIDO` |
| Texto do catálogo | Porão estendido — aumenta a capacidade e o local de carga em 1. |
| Parâmetros | `incremento-carga=1` |
| `confirmacao-pendente` | `classificacao-individual,excecoes-locais,direitos` |
| Tarefa | C02 |
| Implementação atual | relatório 2026-12-27: **OK**; estratégia `PoraoEstendido` em `RegistroModificacoes`. |

## Situação
- O relatório de 2026-12-27 classifica as 12 cartas de MODIFICACAO 01–12 como **OK**
  (sem lacuna de efeito); as 4 cartas 13–16 (Canhões giratórios / Armas de longo
  alcance) já foram fechadas em T01/T02 do plano de pedências.
- O que falta é confirmar a classificação individual, as exceções locais e os
  direitos do texto transcrito (pendência de transcrição provisória).

## Perguntas a confirmar (G0)
1. `classificacao-individual` — confirmar a classificação `PORAO_ESTENDIDO` com **+1 de capacidade e de local de carga** (aumenta o limite do porão e o número de espaços danificáveis em `CARGA`).
2. `excecoes-locais` — confirmar se há exceções locais (limite de cópias, acúmulo com o Porão estendido de outro navio, interação com modificações/habilidades de carga).

## Conferência após a decisão
- [ ] Conferir `PoraoEstendido` e `capacidadeDeCarga`/locais de impacto `CARGA`.
- [ ] Aplicar `confirmacao-resolvida` nas duas cópias do catálogo (substituir `confirmacao-pendente`).
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- D-72 (2026-12-29): manter `PORAO_ESTENDIDO` com +1 de capacidade e local de carga, conforme a implementação atual.
