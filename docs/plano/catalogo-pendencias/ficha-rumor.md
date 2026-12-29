# Ficha — RUMOR (família) — 24 cartas pendentes (de 25)

| Campo | Valor |
|---|---|
| Cartas | `CARTA-RUMOR-01`..`CARTA-RUMOR-25` (25; **R08 sem pendência**) |
| Efeito | 24 códigos em `RegistroEfeitos` + fluxos especiais em `Partida` (R19 e R25) |
| Fonte | `docs/rumores.md` (somente leitura) |
| Pendência comum (C01) | `direitos` (todas as 24 pendentes) |
| Tarefas | C06 (R01–R07, R09–R12) e C07 (R13–R25) |
| Implementação atual | relatório 2026-12-27: **OK** — nenhum rumor com efeito não implementado. |

## Cartas e pendências por carta

| Carta | Nome | Efeito | `confirmacao-pendente` |
|---|---|---|---|
| `CARTA-RUMOR-01` | O covarde | `O_COVARDE` | `recompensas-opcao-matar,obtencao-limite-cargas` |
| `CARTA-RUMOR-02` | Ilha do tesouro | `ILHA_DO_TESOURO` | `empate-sem-vencedor,momento-ouro` |
| `CARTA-RUMOR-03` | Muitas bruxas | `MUITAS_BRUXAS` | `testes-condicoes-contratacao,limite-rumores` |
| `CARTA-RUMOR-04` | O navio de escravos | `O_NAVIO_DE_ESCRAVOS` | `tipo-estado-navio,condicao-15-ouros,empate` |
| `CARTA-RUMOR-05` | Posto comercial holandês | `POSTO_COMERCIAL_HOLANDES` | `alcance-reparos,escolha-cargas,limites` |
| `CARTA-RUMOR-06` | Las Tres Torres | `LAS_TRES_TORRES` | `verificacao-antes-escolha,limite-rumores` |
| `CARTA-RUMOR-07` | Cavernas costeiras | `CAVERNAS_COSTEIRAS` | `vinculo-ouro-enterrado,visibilidade-limites` |
| `CARTA-RUMOR-09` | Nobres espanhóis | `NOBRES_ESPANHOIS` | `janela-descarte,efeitos-anteriores` |
| `CARTA-RUMOR-10` | Cores falsas | `CORES_FALSAS` | `pagamento-2-ouros,abrangencia-dois-sucessos` |
| `CARTA-RUMOR-11` | Casamento | `CASAMENTO` | `bonus-por-carta,jogadores-beneficiados` |
| `CARTA-RUMOR-12` | Navios baratos e reparos | `NAVIOS_BARATOS_E_REPAROS` | `reparo-tripulacao,desconto-venda-disponibilidade` |
| `CARTA-RUMOR-13` | Alan Armeiro MacCall | `ALAN_MACCALL` | `custos-restricoes-contratacao,conflito-tipo` |
| `CARTA-RUMOR-14` | Cores falsas | `CORES_FALSAS` | `pagamento-2-ouros,abrangencia-dois-sucessos` |
| `CARTA-RUMOR-15` | Abandonado | `ABANDONADO` | `dispensa-teste-recrutamento,alcance-gratuidade` |
| `CARTA-RUMOR-16` | Visita ao marquês | `VISITA_AO_MARQUES` | `custos-rumores` |
| `CARTA-RUMOR-17` | Grande suprimento | `GRANDE_SUPRIMENTO` | `alcance-compras-excepcionais` |
| `CARTA-RUMOR-18` | Milhares de produtos | `MILHARES_DE_PRODUTOS` | `escolha-ou-sorteio,custo,reorganizacao-baralho` |
| `CARTA-RUMOR-19` | Um empregador desesperado | `UM_EMPREGADOR_DESESPERADO` | `momento-gloria,destino-carta-falha` |
| `CARTA-RUMOR-20` | Tesouro indiano | `TESOURO_INDIANO` | `simbolo-porto-vs-texto-rastrear,empate` |
| `CARTA-RUMOR-21` | A dama de branco | `A_DAMA_DE_BRANCO` | `simbolo-porto-vs-texto-rastrear,estado-recursos-troca` |
| `CARTA-RUMOR-22` | O estoque pirata | `O_ESTOQUE_PIRATA` | `identificar-alerta-pirata,momento-rastreio,comportamento-inativo` |
| `CARTA-RUMOR-23` | Filha tagarela | `FILHA_TAGARELA` | `escolha-descarte-navio-fantasma,interacao-rumor-atual` |
| `CARTA-RUMOR-24` | Donaldo Doze Bolsos | `DONALDO_DOZE_BOLSOS` | `momento-teste,frequencia,tipo-especialista` |
| `CARTA-RUMOR-25` | Navio fantasma | `NAVIO_FANTASMA` | `custo-movimento,compra-carta-gloria` |

## Perguntas a confirmar (G0)
- `direitos` → feito em **C01**.
- Os 46 tokens individuais acima → **C06** (parte 1) e **C07** (parte 2), uma pergunta por token, com o texto do catálogo de cada carta em mãos.

Atenção aos tokens que se repetem (uma resposta resolve os dois):
- `pagamento-2-ouros,abrangencia-dois-sucessos` — R10 e R14 (Cores falsas)
- `simbolo-porto-vs-texto-rastrear` — R20 e R21 (contradição símbolo × texto; a decisão deve escolher uma regra)
- `empate` — R04, R20
- `limite-rumores` — R03, R06

## Conferência após a decisão
- [ ] Conferir `RegistroEfeitos` e os fluxos especiais de R19 (`UM_EMPREGADOR_DESESPERADO`) e R25 (`NAVIO_FANTASMA`).
- [ ] Conferir testes de rumores existentes.
- [ ] Aplicar `confirmacao-resolvida` nas cartas decididas.
- [ ] Rodar `mvn -B -pl mermar-core test` e `mvn -B -pl plugin-mermar -am test`.

## Registro da decisão
- _(a preencher em C01, C06 e C07)_
