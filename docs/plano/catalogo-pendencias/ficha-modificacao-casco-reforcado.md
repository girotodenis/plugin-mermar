# Ficha — MODIFICACAO · Casco reforçado (`CASCO_REFORCADO`)

| Campo | Valor |
|---|---|
| Cartas | `CARTA-MODIFICACAO-05` (cópia 1/2), `CARTA-MODIFICACAO-06` (cópia 2/2) |
| Efeito | `CASCO_REFORCADO` |
| Texto do catálogo | Casco reforçado — pode absorver um impacto após a localização ser determinada; reativação custa 3 ouros no porto. |
| Parâmetros | `absorve-impacto=1`, `custo-reativacao=3` |
| `confirmacao-pendente` | `classificacao-individual,excecoes-locais,momento-reativacao,direitos` |
| Tarefa | C02 |
| Implementação atual | relatório 2026-12-27: **OK**; estratégia `CascoReforcado` em `RegistroModificacoes` (+ `ReativacaoModificacao`). |

> Nota: esta ficha tem a pendência adicional `momento-reativacao` (só nas cópias 05 e 06).

## Situação
- O relatório de 2026-12-27 classifica as 12 cartas de MODIFICACAO 01–12 como **OK**
  (sem lacuna de efeito); as 4 cartas 13–16 (Canhões giratórios / Armas de longo
  alcance) já foram fechadas em T01/T02 do plano de pedências.
- O que falta é confirmar a classificação individual, as exceções locais e os
  direitos do texto transcrito (pendência de transcrição provisória).

## Perguntas a confirmar (G0)
1. `classificacao-individual` — confirmar a classificação e os parâmetros: **absorve 1 impacto** após a localização ser determinada (escolha do jogador) e **reativação custa 3 ouros no porto**.
2. `excecoes-locais` — confirmar se há exceções locais: absorve qualquer local de impacto (casco, carga, mastros, canhões, tripulação)? Vale em combate naval, ataque mercante e/ou abordagem? Limite de cópias/uso por batalha.
3. `momento-reativacao` — confirmar **quando** a modificação reativa após absorver o impacto — no porto pagando 3 ouros (em qualquer porto? em que momento da estadia no porto?), e o que ocorre se o jogador não pagar.

## Conferência após a decisão
- [ ] Conferir `CascoReforcado`/`ReativacaoModificacao` e a janela de absorção de impacto; se a decisão mudar o momento da reativação, abrir corretiva.
- [ ] Aplicar `confirmacao-resolvida` nas duas cópias do catálogo (substituir `confirmacao-pendente`).
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- D-72 (2026-12-29): manter `CASCO_REFORCADO`, o impacto único absorvido após localização e a reativação paga no porto por 3 ouros conforme a implementação atual.
