# Ficha — MODIFICACAO · Dormitórios extras (`DORMITORIOS_EXTRAS`)

| Campo | Valor |
|---|---|
| Cartas | `CARTA-MODIFICACAO-01` (cópia 1/2), `CARTA-MODIFICACAO-02` (cópia 2/2) |
| Efeito | `DORMITORIOS_EXTRAS` |
| Texto do catálogo | Dormitórios extras — aumenta a capacidade de tripulação em 1; a tripulação extra precisa ser recrutada. |
| Parâmetros | `incremento-tripulacao=1` |
| `confirmacao-pendente` | `classificacao-individual,excecoes-locais,direitos` |
| Tarefa | C02 |
| Implementação atual | relatório 2026-12-27: **OK** (sem lacuna de efeito); estratégia `DormitoriosExtras` em `RegistroModificacoes`. |

## Situação
- O relatório de 2026-12-27 classifica as 12 cartas de MODIFICACAO 01–12 como **OK**
  (sem lacuna de efeito); as 4 cartas 13–16 (Canhões giratórios / Armas de longo
  alcance) já foram fechadas em T01/T02 do plano de pedências.
- O que falta é confirmar a classificação individual, as exceções locais e os
  direitos do texto transcrito (pendência de transcrição provisória).

## Perguntas a confirmar (G0)
1. `classificacao-individual` — confirmar que a classificação da carta é `DORMITORIOS_EXTRAS` e que o parâmetro é **+1 de capacidade de tripulação**, exigindo recrutar a tripulação extra (fluxo normal de recrutamento).
2. `excecoes-locais` — confirmar se há exceções locais: limite de cópias instaladas no mesmo navio (2 cópias = +2?), acúmulo com outras fontes de tripulação (especialista/habilidade) e se vale em qualquer porto/navio.

## Conferência após a decisão
- [ ] Conferir `DormitoriosExtras`/`RegistroModificacoes` e o cálculo de capacidade de tripulação; atualizar testes/ajuda se a decisão divergir do atual.
- [ ] Aplicar `confirmacao-resolvida` nas duas cópias do catálogo (substituir `confirmacao-pendente`).
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- D-72 (2026-12-29): manter a classificação `DORMITORIOS_EXTRAS`, +1 de capacidade de tripulação e recrutamento normal; manter as regras/exceções locais já implementadas no código.
