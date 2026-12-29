# Ficha — MODIFICACAO · Velas e amarrações avançadas (`VELAS_E_AMARRACOES_AVANCADAS`)

| Campo | Valor |
|---|---|
| Cartas | `CARTA-MODIFICACAO-03` (cópia 1/2), `CARTA-MODIFICACAO-04` (cópia 2/2) |
| Efeito | `VELAS_E_AMARRACOES_AVANCADAS` |
| Texto do catálogo | Velas e amarrações avançadas — aumenta a manobrabilidade em 1. |
| Parâmetros | `incremento-manobrabilidade=1` |
| `confirmacao-pendente` | `classificacao-individual,excecoes-locais,direitos` |
| Tarefa | C02 |
| Implementação atual | relatório 2026-12-27: **OK**; estratégia `VelasEAmarracoesAvancadas` em `RegistroModificacoes`. |

## Situação
- O relatório de 2026-12-27 classifica as 12 cartas de MODIFICACAO 01–12 como **OK**
  (sem lacuna de efeito); as 4 cartas 13–16 (Canhões giratórios / Armas de longo
  alcance) já foram fechadas em T01/T02 do plano de pedências.
- O que falta é confirmar a classificação individual, as exceções locais e os
  direitos do texto transcrito (pendência de transcrição provisória).

## Perguntas a confirmar (G0)
1. `classificacao-individual` — confirmar que a classificação é `VELAS_E_AMARRACOES_AVANCADAS` com **+1 de manobrabilidade**.
2. `excecoes-locais` — confirmar se há exceções locais (limite de cópias, acúmulo com outras modificações/habilidades de manobrabilidade, efeito em fuga/abordagem/ataque mercante).

## Conferência após a decisão
- [ ] Conferir `VelasEAmarracoesAvancadas` e os pontos que leem manobrabilidade (navegação, abordagem, fuga).
- [ ] Aplicar `confirmacao-resolvida` nas duas cópias do catálogo (substituir `confirmacao-pendente`).
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- D-72 (2026-12-29): manter `VELAS_E_AMARRACOES_AVANCADAS` com +1 de manobrabilidade e manter as regras/exceções locais já implementadas.
