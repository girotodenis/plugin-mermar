# Orquestração — habilidades especiais de capitão

Orquestrador dos planos de implementação das **7 habilidades especiais de
capitão** com pendência de confirmação/implementação. A base de estado é
[00-memoria.md](./00-memoria.md); o inventário completo (16 capitães, 9 já 100%)
está em [README.md](./README.md).

**Regra de execução:** **um arquivo de plano por vez**, em sequência
(`H01` → `H07`). Cada subtarefa lê apenas o seu arquivo de plano (mais o
orquestrador e a memória), executa o portão G0, implementa, valida e atualiza a
memória antes de passar para o próximo arquivo.

## 1. Ordem de implementação (H01–H07)

Cada linha corresponde a **um arquivo de plano** dentro desta pasta.

| Ordem | Tarefa | Capitão / Código | Pendência a decidir (G0) | Arquivo do plano | Status |
|---:|---|---|---|---|---|
| H01 | `CAP-07` | Sikuma — `REPETIR_SUCESSOS_RASTREAR_PIRATAS` | abrangência de "piratas", quem repete e momento da decisão | [cap-07-sikuma.md](./cap-07-sikuma.md) | ✅ |
| H02 | `CAP-08` | Gaspar de Rivera — `CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL` | condição "ausência de recompensas", quem a satisfaz e alcance do movimento espanhol | [cap-08-gaspar-de-rivera.md](./cap-08-gaspar-de-rivera.md) | ✅ |
| H03 | `CAP-09` | Frederico de Silva — `DOIS_RUMORES_E_REPETIR_INFLUENCIA` | repetição de todos os dados ou de uma seleção; limite de dois rumores | [cap-09-frederico-de-silva.md](./cap-09-frederico-de-silva.md) | ✅ |
| H04 | `CAP-12` | Alexandre Villon — `ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA` | consequência da falha e restrições de portos abrangidos | [cap-12-alexandre-villon.md](./cap-12-alexandre-villon.md) | ✅ |
| H05 | `CAP-13` | Nicolas Jaurés — `CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR` | janela exata da carta extra de carga em porto francês | [cap-13-nicolas-jaures.md](./cap-13-nicolas-jaures.md) | ✅ |
| H06 | `CAP-15` | Percival Whitewood — `COMPRAR_CARGA_EXTRA_PORTO_INGLES` | interação da carta extra com a oferta e com os preços | [cap-15-percival-whitewood.md](./cap-15-percival-whitewood.md) | ✅ |
| H07 | `CAP-16` | Thomas Nelson — `PEGAR_CARTAS_GLORIA_DESCARTADAS` | momento da escolha e interação com o limite de mão | [cap-16-thomas-nelson.md](./cap-16-thomas-nelson.md) | ☐ |

Dependências: **nenhuma** entre as tarefas. A ordem é sequencial para cumprir
"um arquivo de cada vez"; não executar H0x+1 antes de H0x estar marcada ✅ na
memória.

## 2. Portão G0 — decisão do usuário

Toda tarefa começa pela decisão de regra. Regras:

1. Fazer as perguntas do plano correspondente com `ask_user` (nunca em texto
   solto e nunca responder pelo usuário).
2. Registrar a decisão como `D-nn` em [00-memoria.md](./00-memoria.md) com:
   data, decisão, motivo e impacto. A numeração continua a numeração global —
   a última registrada é **D-72**; a primeira deste plano é **D-73**.
3. Preencher a seção **"Registro da decisão"** do arquivo do plano.
4. Comparar a decisão com o comportamento atual descrito no plano:
   - se **já coincide**: registrar evidência (testes/arquivos), marcar a
     habilidade como 100% e concluir a tarefa **sem mudança de código**;
   - se **diverge**: implementar o ajuste mínimo descrito no plano e cobrir com
     testes.
5. Atualizar o catálogo `capitaes.xml` somente se a decisão exigir mudança de
   texto/parâmetros daquela habilidade (ver regras não negociáveis).
6. Se a decisão afetar outra habilidade ou outra família, parar e perguntar
   antes de continuar.

## 3. Protocolo de execução (uma subtarefa = um arquivo)

1. **Ler:** [00-memoria.md](./00-memoria.md) e o próximo plano `☐` da tabela
   `H01..H07`. Não abrir planos de outras tarefas.
2. **Conferir estado:** a tarefa está `☐`/`em andamento` e não há bloqueio
   aberto para ela.
3. **Perguntar (G0):** executar `ask_user` com as perguntas do plano.
4. **Registrar decisão:** `D-nn` na memória + "Registro da decisão" no plano.
5. **Implementar:** seguir somente o "Plano de implementação" do arquivo lido;
   manter o escopo da habilidade.
6. **Validar:** rodar os comandos da seção "Validação".
7. **Memória:** ao final da subtarefa, atualizar [00-memoria.md](./00-memoria.md):
   status da tarefa, decisão, evidência/testes, descobertas, bloqueios e
   "Handoff para a próxima subtarefa". Adicionar entrada append-only no
   "Registro de execução" (formato do modelo abaixo).
8. **Fechar a tarefa:** marcar ✅ no plano, no orquestrador e na memória; commit
   local `Hnn: ...` com trailer
   `Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>`.
9. **Próximo arquivo:** só depois de ✅, abrir o próximo `Hnn` da tabela.

### Paralelismo

**Não.** Execução estritamente sequencial, um arquivo de plano por vez. Leitura
e análise podem ser feitas antes de perguntar, mas alterações, testes e
fechamento são de uma tarefa por vez.

## 4. Regras não negociáveis

- **Não inventar regra:** sem decisão do usuário (G0) ou texto-fonte claro,
  registrar bloqueio na memória e perguntar.
- Decisões sempre via `ask_user`.
- `docs/capitaes.md` é **fonte de leitura**: não alterar neste plano. A decisão
  vai para a memória e para o "Registro da decisão" do plano.
- `capitaes.xml`: alterar apenas o item do capitão da tarefa e somente o que a
  decisão exigir (`<habilidade-especial>` e/ou `<parametro>`). Manter
  `quantidade-oficial` e os demais capitães intactos.
- Não alterar habilidades 100% implementadas nem outras famílias/planos.
- O comportamento padrão das demais cartas, regras e testes não pode mudar.
- Visão privada mínima; visão pública coerente; mensagens com o código da
  habilidade; estado temporário limpo ao fim da janela.
- Manter a arquitetura: estratégias sem estado em
  `dominio/efeito/capitao`, registro em `RegistroHabilidadesCapitao`; se a
  assinatura de capacidade mudar, atualizar o `ContextoHabilidadeCapitao` e o
  adaptador do agregado sem importar `Partida` nas estratégias.
- Executor não edita `docs/capitaes.md`, não cria planos de habilidades não
  listadas e não dá commit fora do escopo de `Hnn`.

## 5. Validação

| Escopo | Comando |
|---|---|
| Domínio | `mvn -B -pl mermar-core test` |
| Plugin/UI | `mvn -B -pl plugin-mermar -am test` |
| Fechamento de onda | `mvn -B test` (na raiz) |

Critérios de pronto de cada tarefa:

- decisão G0 registrada como `D-nn` na memória e no plano;
- comportamento atual conferido contra a decisão (com evidência);
- se divergente, código/catálogo ajustado e testes novos/ajustados passando;
- `mvn -B -pl mermar-core test` verde (e plugin quando houver impacto de UI);
- plano, orquestrador e memória atualizados (status ✅, evidência, handoff);
- commit local `Hnn: ...` com trailer.

## 6. Modelo de relatório do executor

```markdown
# Subtarefa H{nn} — CAP-{xx} {NOME} ({CODIGO})

## Ler primeiro
- docs/plano/habilidades-capitaes/00-memoria.md
- docs/plano/habilidades-capitaes/00-orquestracao.md (seção da tarefa)
- docs/plano/habilidades-capitaes/{ARQUIVO_DO_PLANO}
- docs/capitaes.md (seção do capitão, somente leitura)
- código: {ARQUIVOS}

## Decisão G0 já tomada (obrigatória, não reabrir)
{decisões D-nn e o que aplicar}

## Objetivo
{conferir/implementar o comportamento decidido e registrar}

## Escopo e restrições
- Alterar somente: {ARQUIVOS_PERMITIDOS}
- Fora de escopo: docs/capitaes.md, outros planos, outras habilidades; sem commit fora de Hnn.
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

- Decisão de regra em aberto (G0) que altere alvo, custo, janela, quantidade
  ou consequência.
- Necessidade de alterar arquivo ou habilidade fora do escopo da tarefa.
- Falha de teste na linha de base ou regressão sem correção clara no escopo.
- Conflito com decisões já registradas (D-01..D-72 ou D-73+).
- Descoberta de que uma decisão muda a estratégia de várias habilidades
  (reordenar antes de seguir).
