# Ficha — MODIFICACAO · Abertura para canhão extra (`ABERTURA_PARA_CANHAO_EXTRA`)

| Campo | Valor |
|---|---|
| Cartas | `CARTA-MODIFICACAO-11` (cópia 1/2), `CARTA-MODIFICACAO-12` (cópia 2/2) |
| Efeito | `ABERTURA_PARA_CANHAO_EXTRA` |
| Texto do catálogo | Abertura para canhão extra — aumenta a capacidade e o local de canhões em 1. |
| Parâmetros | `incremento-canhoes=1` |
| `confirmacao-pendente` | `classificacao-individual,excecoes-locais,direitos` |
| Tarefa | C02 |
| Implementação atual | relatório 2026-12-27: **OK**; estratégia `AberturaParaCanhaoExtra` em `RegistroModificacoes`. |

## Situação
- O relatório de 2026-12-27 classifica as 12 cartas de MODIFICACAO 01–12 como **OK**
  (sem lacuna de efeito); as 4 cartas 13–16 (Canhões giratórios / Armas de longo
  alcance) já foram fechadas em T01/T02 do plano de pedências.
- O que falta é confirmar a classificação individual, as exceções locais e os
  direitos do texto transcrito (pendência de transcrição provisória).

## Perguntas a confirmar (G0)
1. `classificacao-individual` — confirmar a classificação `ABERTURA_PARA_CANHAO_EXTRA` com **+1 de capacidade e de local de canhões**.
2. `excecoes-locais` — confirmar se há exceções locais (limite de cópias, acúmulo, interação com Armamentos/habilidades que dão canhões).

## Conferência após a decisão
- [ ] Conferir `AberturaParaCanhaoExtra` e os locais de impacto `CANHOES`/capacidade de canhões.
- [ ] Aplicar `confirmacao-resolvida` nas duas cópias do catálogo (substituir `confirmacao-pendente`).
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- D-72 (2026-12-29): manter `ABERTURA_PARA_CANHAO_EXTRA` com +1 de capacidade e local de canhões, conforme a implementação atual.
