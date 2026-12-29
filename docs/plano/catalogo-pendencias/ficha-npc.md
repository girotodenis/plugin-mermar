# Ficha — NPC (família) — 18 cartas

| Campo | Valor |
|---|---|
| Cartas | `CARTA-NPC-01`..`CARTA-NPC-18` (18) |
| Efeito | `NPC_ENTRADA` (18) — `RegistroNpcs` (`NavalNpc`/`PirataNpc`) |
| Fonte | `docs/eventos.md` §NPCs (somente leitura) |
| Pendência comum (C01) | `direitos`, `grafia-nomes`, `significado-temporal-final-do-turno` (todas as 18) |
| Pendências de NPC (C04) | `pilha-oficial`, `momento-retorno-apos-derrota`, `rodada-de-entrada-na-carta` (18); `aplicacao-rastrear-por-recompensa` (12); `identidade-laurens-de-graaf` (05, 09) |
| Implementação atual | relatório 2026-12-27: **OK** — `NPC_ENTRADA` + `RegistroNpcs`. |

## Cartas e pendências específicas

| Carta | Nome | Pendências específicas (fora os 3 globais) |
|---|---|---|
| `CARTA-NPC-01` | Philip van Almonde | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-02` | Hendrick Gravê | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-03` | Pieter Gilles Schey | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-04` | Barba Negra | `pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-05` | Laurens de Graaf | `identidade-laurens-de-graaf,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-06` | “Grande Bem” Avery | `pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-07` | Juan Guartem | `pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-08` | Benjamim Hornigold | `pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-09` | Laurens de Graaf | `identidade-laurens-de-graaf,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-10` | Manuel de Velasco | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-11` | José Chacon | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-12` | Blas de Lezo y Olavarrieta | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-13` | Abraham Guitton | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-14` | Pierre LeMoyne | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-15` | Jean Bart | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-16` | Chaloner Ogle | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-17` | Willian Rhett | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |
| `CARTA-NPC-18` | Robert Maynard | `aplicacao-rastrear-por-recompensa,pilha-oficial,momento-retorno-apos-derrota,rodada-de-entrada-na-carta` |

## Perguntas a confirmar (G0)
Os 3 globais são feitos em **C01**. As perguntas de NPC, em **C04**:
1. `pilha-oficial` — confirmar a ordem/pilha oficial de entrada dos NPCs (ordem numérica N01..N18?).
2. `momento-retorno-apos-derrota` — confirmar quando um NPC derrotado retorna ao jogo (volta para a pilha? em que rodada?).
3. `rodada-de-entrada-na-carta` — confirmar se a entrada do NPC ocorre na rodada indicada na carta (contagem a partir da rodada atual) e em qual momento da rodada (fim/início).
4. `aplicacao-rastrear-por-recompensa` (NPC 01–03, 10–18) — confirmar como a nacionalidade/recompensa do NPC se relaciona com o rastreio (ex.: NPC de nação com recompensa do jogador).
5. `identidade-laurens-de-graaf` (NPC 05 e 09) — confirmar a identidade de Laurens de Graaf: dois NPCs distintos, cópias do mesmo pirata, ou a carta 09 é o mesmo NPC da 05?

## Conferência após a decisão
- [ ] Conferir `RegistroNpcs`/`NpcEntrada`/`NavalNpc`/`PirataNpc` contra a decisão.
- [ ] Conferir a ordem dos NPCs e atributos no catálogo (`atributos`, `zona`, `capitao`, `embarcacao`).
- [ ] Aplicar `confirmacao-resolvida` nas 18 cartas.
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- C01 — D-69, D-70 e D-71 registrados em `00-memoria.md`:
  - D-69: substituir os textos provisórios por resumos próprios.
  - D-70: manter a grafia já usada no catálogo e nas fontes.
  - D-71: "fim do turno"/"fim da rodada" significa o fim do turno completo de todos os jogadores.
- C04 — pendências específicas permanecem abertas até decisão de família.
