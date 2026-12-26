# Controlador de estado e orquestração do plano MVC

Este documento é o controlador **do trabalho dos agentes**; não é o controller
MVC da aplicação nem um programa executável. Ele organiza a execução, registra
transferências e permite retomar o trabalho. O estado persistente está em
[estado.md](estado.md).

## Objetivo e arquitetura

Separar a lógica do jogo e a lógica compartilhável de fluxo/apresentação da
tecnologia gráfica, preservando comportamento e protocolo. Ao final deve existir
uma biblioteca Java consumível sem NexusMod, Swing ou rede obrigatória.

Dependências pretendidas:

```text
View tecnológica -> Controller MVC -> aplicação/fluxo -> domínio
                                      ^                  ^
                                      |                  |
                        adaptadores de rede e recursos --+
```

O controller MVC converte o model da apresentação em **comandos/entradas
tipadas** para os casos de uso e transforma resultados autorizados em models de
apresentação. Não recria agregados autoritativos nem altera entidades diretamente
a partir de dados enviados por uma tela. O domínio valida suas invariantes. O
fluxo de jogo pertence ao domínio/aplicação; o fluxo reutilizável de apresentação
pertence a uma camada neutra em tecnologia, sem exigir que entidades conheçam
telas Swing.

O servidor continua autoritativo: o cliente envia intenções e recebe apenas sua
visão autorizada. Persistem identidade, isolamento de dados privados,
sequenciamento, idempotência, tratamento de rejeição e reconexão. A sincronização
de animação e os detalhes de renderização não viram regra autoritativa.

## Ordem obrigatória

| Ordem | Plano | Dependência | Responsável |
|---|---|---|---|
| 1 | [Diagnóstico e contratos](01-diagnostico-contratos.md) | Nenhuma | Agente novo da fase 1 |
| 2 | [Modularização incremental](02-modularizacao.md) | Fase 1 concluída | Agente novo da fase 2 |
| 3 | [Fronteira tipada e domínio independente](03-fronteira-dominio.md) | Fase 2 concluída | Agente novo da fase 3 |
| 4 | [Casos de uso e fluxo reutilizável](04-casos-de-uso-fluxo.md) | Fase 3 concluída | Agente novo da fase 4 |
| 5 | [MVC da apresentação](05-mvc-apresentacao.md) | Fase 4 concluída | Agente novo da fase 5 |
| 6 | [Validação e extração da biblioteca](06-validacao-biblioteca.md) | Fase 5 concluída | Agente novo da fase 6 |

Cada fase é uma atribuição separada a um agente **diferente**, iniciado com
contexto próprio. O orquestrador pode consultar agentes auxiliares apenas se
necessário, mas a responsabilidade e o commit final da fase continuam com seu
agente. Não iniciar fases concorrentes nem reutilizar o agente da fase anterior.
Os documentos de plano não executam nem iniciam agentes automaticamente.

## Protocolo do orquestrador

1. Ler este controlador, [estado.md](estado.md), o plano da fase pronta e a
   transferência da fase anterior. Conferir branch, `git status --short` e
   `git log -1 --oneline`. Não substituir nem incluir alterações de terceiros.
2. Se houver alterações pré-existentes que impeçam isolar a fase, ou se houver
   divergência entre estado e Git, marcar bloqueio quando for seguro e pedir
   orientação; não executar limpeza destrutiva. Sem conflitos, preservar as
   alterações externas e não as incluir no commit.
3. Delegar a fase completa a um agente novo, fornecendo os caminhos destes
   documentos, a branch, a referência do commit anterior e a obrigação de seguir
   este protocolo. Só uma fase pode ficar `em_andamento`.
4. O agente atualiza [estado.md](estado.md) para `em_andamento`, executa o plano
   e registra evidências reais. Cada fase deve preservar a aplicação funcional
   ao terminar; adaptações temporárias devem ser explícitas e removidas na fase
   responsável.
5. Antes do commit, executar as verificações da fase **e a suíte completa do
   reator**, sem desabilitar testes, sem `-DskipTests` ou perfis que omitam
   testes. Com o build atual: `mvn -B clean verify`; após modularizar, esse
   comando deve verificar todos os módulos. Usar JDK 25 e dependências do
   projeto. Registrar comando, resultado, quantidade de testes executados e
   eventuais testes ignorados, com evidência dos relatórios.
6. Falhas, testes ignorados inesperadamente, testes não descobertos ou ausência
   de dependências impedem a conclusão. Investigar e corrigir sem mascarar
   falhas, remover testes ou alterar expectativas para encaixar o resultado.
   Se houver falha preexistente ou impedimento externo, registrar evidência,
   marcar `bloqueada` e solicitar orientação. **Não declarar concluída nem
   criar commit de conclusão com testes falhando.**
7. Após os testes passarem, atualizar `estado.md` para `concluída`, incluir
   entregas, testes, limitações, próximo passo e identificar o commit anterior.
   Revisar `git diff --check`, diff e arquivos selecionados; criar **um commit
   local ao final da fase**, incluindo apenas suas alterações e a atualização
   de estado. Incluir no fim da mensagem:

   ```text
   Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>
   ```

8. Após o commit, conferir `git log -1` e `git status --short`; informar hash,
   resultado dos testes e eventuais alterações externas ao orquestrador. Um
   commit não pode conter seu próprio hash: o hash da fase é obtido no Git e
   registrado na transferência pela fase seguinte. Não usar `--amend`,
   reescrever histórico ou fazer push sem pedido explícito.
9. O orquestrador verifica o commit, estado, testes e condições de saída antes
   de designar o próximo agente. Se algo estiver incompleto, devolver ao mesmo
   agente da fase; depois de um commit, correções usam novo commit, sem amend.
   Em bloqueio, não avançar.

### Transições de estado

`pendente -> em_andamento -> concluída`; `em_andamento -> bloqueada ->
em_andamento` após resolver o impedimento. Somente o agente da fase altera sua
linha e sua transferência; o orquestrador resolve conflitos antes de delegar.
O estado `concluída` só é válido quando o commit correspondente existir e a
verificação pós-commit tiver sido feita. Arquivo alterado, sem commit, não é
evidência de conclusão.

## Critérios gerais

- Não mudar regras, aparência, interação, conteúdo, ordem dos fluxos ou protocolo
  intencionalmente. Caracterizar o comportamento existente, inclusive
  confirmações, prioridade de telas, notificações, estados intermediários,
  tratamento de erros e animações.
- Mudanças de política ou ambiguidades que alterem comportamento exigem decisão
  do usuário; registrar limitações conhecidas sem corrigir problemas não
  relacionados.
- Evitar acesso do cliente a agregados/estado completo do servidor; validar
  privacidade também nos novos models e testes de transporte.
- Testes novos devem cobrir comportamento migrado e bordas, não apenas tipos,
  constantes ou detalhes internos. Manter testes existentes e fixtures.
- Verificar build, empacotamento, metadados PF4J, recursos filtrados/binários,
  scripts e publicação após mudanças pertinentes; não presumir que um JAR com
  dependências Maven será carregado automaticamente pelo host.
- Não criar bibliotecas, camadas ou interfaces só por formalidade. Um
  serviço/caso de uso deve ter responsabilidade e consumidor claros.
- Este controlador e os planos já padronizam a execução. Não criar skills
  adicionais preventivamente; se um agente demonstrar necessidade concreta e o
  ambiente suportar sua criação, propor ao usuário antes de criar/instalar
  qualquer skill fora de `docs/plano/mvc`.

## Transferência mínima entre agentes

Cada agente registra em [estado.md](estado.md): contratos efetivamente criados,
adaptações temporárias e quem as remove, comandos/resultados dos testes,
compatibilidade verificada, riscos ou decisões pendentes e próximo ponto de
entrada. Não registrar segredos nem reproduzir dados de sessão de jogadores.
Ao delegar, apontar para arquivos e símbolos atuais; não confiar em números de
linha ou contagens antigas após a refatoração.
