# Ficha — EVENTO (família) — 16 cartas

| Campo | Valor |
|---|---|
| Cartas | `CARTA-EVENTO-01`..`CARTA-EVENTO-16` (16) |
| Efeito | 8 códigos em `RegistroEfeitos` (ver tabela) |
| Fonte | `docs/eventos.md` (somente leitura) |
| Pendência comum (C01) | `direitos`, `grafia-nomes`, `significado-temporal-final-do-turno` (todas as 16) |
| Tarefa | C05 (grupos); C01 (globais) |
| Implementação atual | relatório 2026-12-27: **OK** — nenhuma carta de EVENTO com efeito não implementado; `RegistroEfeitos` + consumidores em `Partida`. |

## Cartas e pendências por grupo

| Carta | Nome | Efeito | Pendências específicas do grupo |
|---|---|---|---|
| `CARTA-EVENTO-01` | Guerra e paz | `GUERRA_E_PAZ` | `navios-ausentes-capturados,mudanca-controle-porto,efeitos-concorrentes` |
| `CARTA-EVENTO-02` | Guerra e paz | `GUERRA_E_PAZ` | `navios-ausentes-capturados,mudanca-controle-porto,efeitos-concorrentes` |
| `CARTA-EVENTO-03` | Clemência | `CLEMENCIA` | `momento-pagamento,condicao-zero-recompensa,interacao-perdoes-cartas` |
| `CARTA-EVENTO-04` | Guerra e paz | `GUERRA_E_PAZ` | `navios-ausentes-capturados,mudanca-controle-porto,efeitos-concorrentes` |
| `CARTA-EVENTO-05` | Ataque em San Juan | `ATAQUE_SAN_JUAN` | `duracao-controle,recompensas,capitaes-no-mar-npcs` |
| `CARTA-EVENTO-06` | Muito quieto | `MUITO_QUIETO` | `comparacao-tempestades-iguais,eventos-aninhados,baralho-esgotado-entre-compras` |
| `CARTA-EVENTO-07` | Forte no crime | `FORTE_NO_CRIME` | — (só os 3 globais) |
| `CARTA-EVENTO-08` | Guerra e paz | `GUERRA_E_PAZ` | `navios-ausentes-capturados,mudanca-controle-porto,efeitos-concorrentes` |
| `CARTA-EVENTO-09` | Praga | `PRAGA` | `duracao,tratamento-fichas-sorteadas,porto-bloqueado-tripulacao-destruida` |
| `CARTA-EVENTO-10` | Forte no crime | `FORTE_NO_CRIME` | — (só os 3 globais) |
| `CARTA-EVENTO-11` | Alto mar | `TEMPESTADE` | `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos` |
| `CARTA-EVENTO-12` | Depressão tropical | `TEMPESTADE` | `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos` |
| `CARTA-EVENTO-13` | Furacão | `TEMPESTADE` | `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos` |
| `CARTA-EVENTO-14` | Tempestade violenta | `TEMPESTADE` | `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos` |
| `CARTA-EVENTO-15` | Vendaval forte | `TEMPESTADE` | `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos` |
| `CARTA-EVENTO-16` | Clemência | `CLEMENCIA` | `momento-pagamento,condicao-zero-recompensa,interacao-perdoes-cartas` |

Grupos (mesma pendência específica):
- **Guerra e paz** — 01, 02, 04, 08: `navios-ausentes-capturados,mudanca-controle-porto,efeitos-concorrentes`
- **Clemência** — 03, 16: `momento-pagamento,condicao-zero-recompensa,interacao-perdoes-cartas`
- **Ataque em San Juan** — 05: `duracao-controle,recompensas,capitaes-no-mar-npcs`
- **Muito quieto** — 06: `comparacao-tempestades-iguais,eventos-aninhados,baralho-esgotado-entre-compras`
- **Forte no crime** — 07, 10: — (só os 3 globais)
- **Praga** — 09: `duracao,tratamento-fichas-sorteadas,porto-bloqueado-tripulacao-destruida`
- **Tempestade** — 11, 12, 13, 14, 15: `momento-condicao-no-mar,locais-aleatorios-oficiais,imunidades-vs-reducao-por-sucessos`

## Perguntas a confirmar (G0)
Os 3 globais são feitos em **C01** (`direitos`, `grafia-nomes`, `significado-temporal-final-do-turno`).
Os específicos, por grupo, em **C05**:
- **Guerra e paz** — (a) `navios-ausentes-capturados`: o que acontece com navios que estavam fora quando o controle do porto muda; (b) `mudanca-controle-porto`: o que muda (o porto passa a ser de qual nação/uso); (c) `efeitos-concorrentes`: como tratar efeitos já ativos no porto afetado.
- **Clemência** — (a) `momento-pagamento`: quando o perdão de 5 ouros é pago (próximo turno via `ACAO_PAGAR_PERDAO`?); (b) `condicao-zero-recompensa`: o que ocorre com 0 recompensas; (c) `interacao-perdoes-cartas`: como tratar cartas/efeitos de perdão concorrentes.
- **Ataque em San Juan** — `duracao-controle`, `recompensas`, `capitaes-no-mar-npcs`: por quanto tempo o controle do porto dura, quais recompensas são afetadas e o que acontece com capitães no mar/NPCs.
- **Muito quieto** — `comparacao-tempestades-iguais`, `eventos-aninhados`, `baralho-esgotado-entre-compras`.
- **Praga** — `duracao`, `tratamento-fichas-sorteadas`, `porto-bloqueado-tripulacao-destruida`.
- **Tempestade** — `momento-condicao-no-mar`, `locais-aleatorios-oficiais`, `imunidades-vs-reducao-por-sucessos`.

## Conferência após a decisão
- [ ] Conferir `RegistroEfeitos`/`GuerraEPaz`, `Clemencia`, `AtaqueSanJuan`, `MuitoQuieto`, `ForteNoCrime`, `Praga`, `Tempestade` contra a decisão.
- [ ] Conferir os testes de evento existentes e o texto/ajuda de eventos.
- [ ] Aplicar `confirmacao-resolvida` nas 16 cartas (globais) e nas cartas/grupo (específicos).
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- C01 — D-69, D-70 e D-71 registrados em `00-memoria.md`:
  - D-69: substituir os textos provisórios por resumos próprios.
  - D-70: manter a grafia já usada no catálogo e nas fontes.
  - D-71: "fim do turno"/"fim da rodada" significa o fim do turno completo de todos os jogadores.
- C05 — pendências específicas permanecem abertas até decisão por grupo.
