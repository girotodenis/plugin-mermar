# Orquestração de execução — `docs/plano/efeitos`

Este arquivo governa a execução do plano. O orquestrador **não implementa
código** na conversa principal: ele prepara subtarefas, delega cada uma a um
contexto novo e integra os resultados, mantendo a [`memoria.md`](memoria.md).

As fases 1–7 cobrem a generalização dos efeitos de cartas (Parte I, contexto em
[`00-contexto-arquitetura.md`](00-contexto-arquitetura.md)); as fases 8–17
cobrem melhorias arquiteturais correlatas (Parte II, contexto em
[`00-contexto-melhorias.md`](00-contexto-melhorias.md)). O protocolo de
delegação, validação e memória é o mesmo para ambas; a Parte II começa após a
Fase 7, salvo antecipação explícita.

## Papéis

- **Orquestrador:** chat persistente em Agent mode no VS Code. Lê o plano e a
  memória, escolhe a próxima subtarefa, monta o prompt, delega, revisa o
  resultado, roda/confere validação, consolida a memória e decide o próximo
  passo.
- **Executor de subtarefa:** chat novo ou subagente com contexto limpo.
  Executa uma única subtarefa (uma fase ou um item numerado dela), altera
  apenas os arquivos do escopo, valida e devolve um relatório curto com a
  atualização de memória.

## Modelo de contexto (isolamento)

- Cada subtarefa roda em um contexto próprio e novo; não reaproveite o chat de
  outra subtarefa nem a conversa do orquestrador para editar código.
- O executor deve receber **somente**:
  - o arquivo da fase e o recorte da subtarefa;
  - [`00-contexto-arquitetura.md`](00-contexto-arquitetura.md);
  - da [`memoria.md`](memoria.md): estado atual, decisões, bloqueios e handoff
    relevantes;
  - a seção da sua família em `inventario-efeitos.md` (a partir da Fase 1);
  - a lista explícita de arquivos de código a ler/alterar.
- O executor não lê arquivos de outras fases, não relê o plano inteiro e não
  explora o restante de `Partida` além do necessário à subtarefa.
- Informação necessária para a subtarefa deve estar na memória, no contexto de
  arquitetura, no inventário ou no arquivo da fase. Se faltar, o executor
  devolve bloqueio em vez de procurar fora do escopo.
- Execuções são sequenciais por padrão. Paralelismo só é permitido para
  subtarefas explicitamente independentes (ex.: inventários somente-leitura de
  famílias diferentes na Fase 1), com o orquestrador consolidando os
  resultados ao final.

## Como iniciar no VS Code

Abra um chat em **Agent mode** (não use o mesmo chat para as subtarefas) e
cole o prompt abaixo, anexando os três arquivos indicados ou informando os
caminhos:

```text
Você é o orquestrador do plano em docs/plano/efeitos.
Leia docs/plano/efeitos/00-orquestracao.md, docs/plano/efeitos/00-contexto-arquitetura.md
e docs/plano/efeitos/memoria.md. Não implemente código nesta conversa.

Execute o plano em subtarefas sequenciais, cada uma em um contexto novo, seguindo
o loop de execução e o template de prompt de subtarefa definidos em 00-orquestracao.md.
Comece pela próxima subtarefa pendente em memoria.md, valide cada entrega antes de
avançar, atualize a memória após cada subtarefa e pare quando houver bloqueio ou
decisão que exija o usuário.
```

Opcional: se o time usar agentes customizados, crie definições em
`.github/agents/` para orquestrador e executor apenas duplicando estas regras;
o plano funciona sem elas.

## Loop de execução do orquestrador

1. **Ler estado:** consultar `memoria.md` (estado atual, decisões, bloqueios,
   handoff) e localizar a próxima subtarefa pendente.
2. **Checar portão de entrada:** fase anterior concluída e validada? Existe
   bloqueio aberto? Sem isso, não delegue.
3. **Montar a subtarefa:** quebrar a fase em subtarefas delimitadas (ver
   "Subtarefas sugeridas" no arquivo da fase), com objetivo único e arquivos
   permitidos.
4. **Delegar em contexto novo:** abrir novo chat/subagente com o template de
   prompt de subtarefa preenchido. Não incluir histórico de outras subtarefas.
5. **Revisar a entrega:** conferir relatório, diff (apenas arquivos do escopo)
   e aderência às regras não negociáveis; opcionalmente pedir revisão a um
   agente de revisão.
6. **Validar:** rodar ou conferir o comando de validação da subtarefa/fase e os
   critérios de pronto. Falha = subtarefa não concluída.
7. **Registrar na memória:** atualizar `memoria.md` com resultado, data,
   arquivos, comandos, decisões e pendências; marcar estado da subtarefa/fase.
8. **Avançar ou corrigir:** se passou, escolher a próxima subtarefa; se falhou,
   abrir subtarefa corretiva com apenas o erro e o contexto necessário.
9. **Encerrar:** ao concluir a Fase 7, rodar a suíte completa, preencher o
   fechamento na memória e reportar ao usuário.

## Template de prompt de subtarefa

Use este formato ao delegar cada subtarefa; substitua os campos entre chaves.

```markdown
# Subtarefa {FASE}.{N} — {TITULO}

Você executa somente esta subtarefa, em contexto isolado. Não leia arquivos de
outras fases nem a conversa do orquestrador.

## Ler primeiro
- docs/plano/efeitos/00-contexto-arquitetura.md
- docs/plano/efeitos/memoria.md (Estado atual, Decisões, Bloqueios, Handoff)
- docs/plano/efeitos/{ARQUIVO_DA_FASE}
- docs/plano/efeitos/inventario-efeitos.md (somente a seção da família, se aplicável)
- Código: {LISTA_DE_ARQUIVOS}

## Objetivo
{OBJETIVO_DA_SUBTAREFA}

## Escopo e restrições
- Alterar somente: {ARQUIVOS_PERMITIDOS}
- Fora de escopo: {ARQUIVOS_PROIBIDOS}
- Sem mudança de comportamento observável (JSON, mensagens, ordem de validação,
  consumo/descarte de cartas).
- Seguir as decisões do contexto e da memória. Se alguma decisão pendente mudar
  comportamento/API e não estiver fechada, registre bloqueio e pare.

## Validação
{COMANDOS}
Critério de pronto: {CRITERIO_DE_PRONTO}

## Entrega
Responda com:
1. Resumo do que mudou e por quê.
2. Arquivos alterados/criados.
3. Comandos executados e resultado.
4. Riscos, pendências ou decisões tomadas.
5. Bloco "Atualização de memória" no formato do final de memoria.md.
```

## Contrato de resposta do executor

- Relatório curto e verificável, sem despejar código.
- Indicar explicitamente qualquer desvio de escopo (idealmente nenhum).
- Se não conseguir concluir, devolver o bloqueio com evidência e o que já foi
  alterado; não deixar testes quebrados sem registro.
- Incluir o bloco `Atualização de memória` pronto para o orquestrador
  consolidar.

## Política de memória

- [`memoria.md`](memoria.md) é a fonte de verdade do estado da execução.
- Apenas uma subtarefa escreve/atualiza a memória por vez (execução
  sequencial). O orquestrador consolida e valida o registro.
- Toda subtarefa deve registrar: data, fase/subtarefa, alterações, comandos e
  resultado, decisões, pendências e próximo passo.
- Antes de delegar, o orquestrador atualiza a seção "Handoff para a próxima
  subtarefa" com o recorte mínimo que o executor precisa ler.
- Não apagar entradas antigas; corrigir com nova entrada que referencie a
  anterior.
- Não gravar segredos, credenciais ou dados sensíveis.

## Portões de qualidade

- **Escopo:** diff contém apenas arquivos permitidos pela subtarefa.
- **Comportamento:** testes de caracterização verdes; nenhuma expectativa
  alterada sem decisão registrada.
- **Fronteira:** `dominio.efeito.*` sem import de `Partida` fora do adapter e
  sem import de `apresentacao.*`.
- **Estado:** nenhuma estratégia com campo mutável de partida.
- **Compatibilidade:** métodos públicos existentes (`efeitoGloriaImplementado`,
  `efeitoRumorImplementado`) mantêm assinatura e resultado enquanto houver
  consumidores.
- **Placeholder:** código desconhecido/não confirmado continua bloqueado com o
  mesmo erro e sem efeito colateral.

Comandos por escopo:

| Escopo | Comando |
|---|---|
| Domínio | `mvn -pl mermar-core test` |
| Plugin consumidor | `mvn -pl plugin-mermar -am test` |
| Fechamento | `mvn test` |

## Quando parar e perguntar ao usuário

- Decisão em aberto no contexto que altere comportamento observável, API
  pública ou estrutura de pacotes além do previsto.
- Necessidade de alterar arquivo/família fora do escopo do plano.
- Falha de teste na linha de base ou regressão sem correção clara dentro do
  escopo.
- Pedido de expansão de escopo (ex.: criar classe por carta, generalizar
  CARGA/MODIFICACAO/ARMA_ESPECIAL).
- Dúvida sobre compatibilidade com consumidores externos.

Ao parar: registrar bloqueio na memória com pergunta objetiva e opções, e
informar o usuário.

## Encerramento

- Rodar `mvn test` na raiz e registrar resultado.
- Conferir critérios globais de conclusão no [`README.md`](README.md).
- Atualizar a memória com estado final, decisões fechadas e eventuais
  pendências residuais (ex.: depreciação futura de métodos públicos).
- Entregar ao usuário um resumo: fases concluídas, arquivos principais, testes
  e pendências.
