# Pendências de catálogo — Sessão 05 (EVENTO, NPC, RUMOR, MODIFICACAO, ARMA_ESPECIAL)

> Plano novo (continuação do esforço de cartas, depois do plano de
> [pedências](../pedencias/README.md)) para fechar os `confirmacao-pendente` das
> famílias que **não** entraram no backlog de 72 cartas.
> Base: [relatorio-cartas-efeitos-nao-implementados.md](../../relatorio-cartas-efeitos-nao-implementados.md),
> [relatorio-casos-de-teste-cartas.md](../../relatorio-casos-de-teste-cartas.md) e
> `mermar-core/src/main/resources/mermar/catalogos/cartas.xml`.

## Por que este plano é diferente do plano de pedências

O relatório de 2026-12-27 classifica as famílias deste plano como **sem lacuna
de efeito** no código atual:

| Família | Total | Com `confirmacao-pendente` | Implementação (relatório 2026-12-27) |
|---|---:|---:|---|
| EVENTO | 16 (E01–E16) | 16 | 8 códigos de evento em `RegistroEfeitos` + consumidores em `Partida` |
| NPC | 18 (N01–N18) | 18 | `NPC_ENTRADA` + `RegistroNpcs` (`NavalNpc`/`PirataNpc`) |
| RUMOR | 25 (R01–R25) | 24 (R08 sem pendência) | 24 códigos em `RegistroEfeitos` + fluxos especiais em `Partida` |
| MODIFICACAO | 16 | 12 (01–12; as 13–16 foram fechadas em T01/T02) | 8 tipos em `RegistroModificacoes` |
| ARMA_ESPECIAL | 12 | 12 (01–12) | 3 tipos em `ArmasEspeciais` + `MaquinaCombateNaval`/`EtapaCombate` |
| **Total** | | **82** | |

O que falta é **confirmar os metadados/regras** registrados como
`confirmacao-pendente` no catálogo (transcrição provisória). Portanto, cada
tarefa deste plano é:

1. **G0** — perguntar ao usuário (perguntas da ficha/tarefa) e aplicar
   `confirmacao-resolvida` no catálogo (substituindo `confirmacao-pendente`);
2. **conferência** — comparar o código/testes atuais com a decisão; se divergir,
   abrir subtarefa corretiva (só com o erro e o contexto) e registrar na memória;
3. **registro** — decisão D-nn em `00-memoria.md`, ficha tocada, commit local.

## Inventário e fichas

- **MODIFICACAO** (6 tipos × 2 cópias): `ficha-modificacao-dormitorios-extras.md`,
  `ficha-modificacao-velas-e-amarracacoes-avancadas.md`,
  `ficha-modificacao-casco-reforcado.md`, `ficha-modificacao-porao-estendido.md`,
  `ficha-modificacao-puas.md`, `ficha-modificacao-abertura-para-canhao-extra.md`.
- **ARMA_ESPECIAL** (3 tipos × 4 cópias): `ficha-arma-especial-ganchos.md`,
  `ficha-arma-especial-tiros-de-corrente.md`, `ficha-arma-especial-tiros-de-estilhacos.md`.
- **EVENTO** (16 cartas, 7 grupos): `ficha-evento.md`.
- **NPC** (18 cartas): `ficha-npc.md`.
- **RUMOR** (24 cartas): `ficha-rumor.md`.

## Fora deste plano (14 cartas)

Seguem com `confirmacao-pendente` no catálogo e ficam para outro momento (não
fazem parte das 82 cartas deste plano):
- **MISSAO**: 08 (Data proibida), 09 (Mercadores franceses devem morrer), 13
  (Reunir informação), 16 (Postos comerciais holandeses), 23 (Escolta real),
  24 (Intimidar estaleiro) — 10 tokens;
- **GLORIA**: 01, 03, 07, 08, 23, 48, 50, 51 — 11 tokens.

Todas têm efeito implementado (Apêndice A do relatório) e foram registradas na
memória do plano de pedências ("Descobertas").

## Como usar esta pasta

- **Ordem e protocolo:** [00-orquestracao.md](./00-orquestracao.md).
- **Memória viva:** [00-memoria.md](./00-memoria.md).
- Abra a ficha do tipo/família antes de delegar; ela lista cartas, texto,
  metadados, pendência e o que conferir no código.
- Resolva primeiro os **tokens globais** (C01), que aparecem em 34 cartas de
  EVENTO/NPC, antes das famílias.
- Validação: `mvn -B -pl mermar-core test` (domínio),
  `mvn -B -pl plugin-mermar -am test` (UI) e `mvn -B test` na raiz no
  fechamento de onda.
