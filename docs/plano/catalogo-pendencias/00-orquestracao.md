# Orquestração — pendências de catálogo (Sessão 05)

Plano para fechar os `confirmacao-pendente` das **82 cartas** de EVENTO (16),
NPC (18), RUMOR (24), MODIFICACAO (12) e ARMA_ESPECIAL (12) — ver
[README.md](./README.md). A base de estado é [00-memoria.md](./00-memoria.md).

## 1. Ordem de implementação (C01–C07)

Além do plano de pedências (T01–T51), as tarefas aqui usam o prefixo **C**
(`C01`..`C07`) e as decisões continuam a numeração **D-69** em diante (D-01..D-68
pertencem ao plano de pedências).

| Ordem | Tarefa | Cartas | Pendência(s) a decidir | Status |
|---:|---|---|---|---|
| C01 | Tokens globais de EVENTO/NPC | EVENTO 01–16 e NPC 01–18 (34 cartas) | `direitos`, `grafia-nomes`, `significado-temporal-final-do-turno` | ☐ |
| C02 | MODIFICACAO (6 tipos pendentes) | MOD 01–12 | `classificacao-individual,excecoes-locais,direitos` (12); `momento-reativacao` (05, 06) | ☐ |
| C03 | ARMA_ESPECIAL (3 tipos) | ARM 01–12 | `distribuicao-por-tipo,detalhes-individuais,direitos` (12) | ☐ |
| C04 | NPC (família) | NPC 01–18 | `pilha-oficial`, `momento-retorno-apos-derrota`, `rodada-de-entrada-na-carta` (18); `aplicacao-rastrear-por-recompensa` (12); `identidade-laurens-de-graaf` (05, 09) | ☐ |
| C05 | EVENTO (família, por grupo) | EVT 01–16 | tokens por grupo (ver `ficha-evento.md`) | ☐ |
| C06 | RUMOR (parte 1) | RUM 01–07, 09–12 | tokens por carta (ver `ficha-rumor.md`) | ☐ |
| C07 | RUMOR (parte 2) | RUM 13–25 | tokens por carta (ver `ficha-rumor.md`) | ☐ |

Dependências:
- C02, C03, C04, C05, C06 e C07 dependem de C01 (tokens globais) para não repetir
  `direitos`, `grafia-nomes` e `significado-temporal-final-do-turno` em cada
  família.
- C06/C07 (`RUMOR`) são independentes entre si; podem ser feitas em sequência.

## 2. Portão G0 — decisões de catálogo

Cada tarefa começa pela decisão de catálogo (pergunta ao usuário via `ask_user`).
Regras:

1. Fazer a pergunta com o texto do catálogo e o comportamento atual (ver ficha).
2. Aplicar `confirmacao-resolvida` no `cartas.xml` **substituindo**
   `confirmacao-pendente` (mesma chave/valor em todas as cartas do tipo/grupo).
3. Registrar a decisão como `D-nn` em `00-memoria.md` (data, decisão, motivo,
   impacto) e no "Registro de execução".
4. Atualizar a ficha correspondente (seção "Registro da decisão").
5. Conferir o código/testes contra a decisão; se divergir, abrir tarefa
   corretiva na memória (só com o erro e o contexto) e não marcar a tarefa como
   ✅ antes de corrigir.

## 3. Protocolo de orquestração

1. **Ler estado:** próximo `Cnn` com `☐` em `00-memoria.md` e dependências
   entregues.
2. **Checar portão:** a pendência da tarefa está aberta no catálogo?
3. **Perguntar:** `ask_user` com as perguntas da tarefa/ficha (pode agrupar
   tokens do mesmo tipo/grupo).
4. **Aplicar:** catálogo + ficha + orquestração + memória; commit `Cnn: ...` (ou
   `G0 Cnn: ...` para a decisão e `Cnn: ...` para a conferência/corretiva).
5. **Conferir o código:** comparar a decisão com o comportamento atual e os
   testes existentes; rodar `mvn -B -pl mermar-core test` e
   `mvn -B -pl plugin-mermar -am test`; no fechamento de cada onda, `mvn -B test`
   na raiz.
6. **Registrar:** ✅ na tabela, entrada na memória, commit local com trailer
   `Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>`.

### Paralelismo

Mesmo padrão do plano de pedências: **padrão sequencial**; paralelo apenas em
leitura/decisão (G0s e análise de código). C01 é pré-requisito das demais.

## 4. Regras não negociáveis

- **Não inventar regra:** onde não houver decisão do usuário nem texto-fonte
  claro (manual/transcrição), registrar bloqueio na memória e perguntar.
- Decisões do usuário sempre em `ask_user` (nunca em texto solto).
- `cartas.xml`: trocar apenas a meta `confirmacao-pendente` pela
  `confirmacao-resolvida` (sem mexer em outros metadados sem decisão).
- Não alterar `docs/missoes.md`, `docs/gloria.md`, `docs/eventos.md`,
  `docs/rumores.md` (fontes de leitura).
- Estar dentro do escopo da família/tarefa: efeitos já implementados não devem
  mudar de comportamento fora do que a decisão exigir; mudanças de código só
  via corretiva registrada.
- Visão privada mínima; visão pública igual; textos com o nome da carta;
  estado temporário limpo ao fim da janela.
- Executor: não escreve `00-memoria.md`, não edita `docs/**` que não seja o
  próprio relatório, não dá commit.

## 5. Validação

| Escopo | Comando |
|---|---|
| Domínio | `mvn -B -pl mermar-core test` |
| Plugin/UI | `mvn -B -pl plugin-mermar -am test` |
| Fechamento de onda | `mvn -B test` (na raiz) |

Critérios de pronto de cada tarefa:
- `confirmacao-pendente` da(s) carta(s)/token(s) substituída por
  `confirmacao-resolvida` no catálogo;
- ficha com "Registro da decisão" preenchido;
- decisão D-nn e entrada no "Registro de execução" da memória;
- conferência de código registrada (com ou sem corretiva aberta);
- testes verdes (`mermar-core` e `plugin-mermar`).

## 6. Modelo de relatório do executor

```markdown
# Subtarefa C{nn} — {FAMÍLIA/TIPO} ({CARTAS})

## Ler primeiro
- docs/plano/catalogo-pendencias/README.md
- docs/plano/catalogo-pendencias/00-orquestracao.md (seção da tarefa)
- ficha: docs/plano/catalogo-pendencias/{FICHA}.md
- docs/relatorio-cartas-efeitos-nao-implementados.md (seção da família)
- docs/relatorio-casos-de-teste-cartas.md (casos da família)
- código: {ARQUIVOS}

## Decisão G0 já tomada (obrigatória, não reabrir)
{decisões D-nn e o que aplicar no catálogo}

## Objetivo
{conferir código/testes contra a decisão; corrigir divergência; registrar}

## Escopo e restrições
- Alterar somente: {ARQUIVOS_PERMITIDOS}
- Fora de escopo: docs/** (exceto o relatório), 00-memoria.md, 00-orquestracao.md, cartas de outras famílias; sem commit.
- Seguir as regras não negociáveis.

## Validação
mvn -B -pl mermar-core test
mvn -B -pl plugin-mermar -am test

## Entrega
1. Resumo do que mudou e por quê.
2. Arquivos alterados/criados e testes.
3. Comandos e resultado.
4. Riscos, pendências ou decisões.
5. Status sugerido e próximo passo.
```

## 7. Quando parar e perguntar ao usuário

- Decisão de regra em aberto (G0) que altere texto, custo, alvo, janela ou
  consequência.
- Necessidade de alterar arquivo/família fora do escopo da tarefa.
- Falha de teste na linha de base ou regressão sem correção clara no escopo.
- Conflito com decisões já tomadas no plano de pedências (D-01..D-68).
- Descoberta de que uma decisão muda a estratégia de várias famílias (reordenar
  antes de seguir).
