# Fase 7 — Consolidação e limpeza

> Corresponde à "Etapa 6" do desenho original. Fecha o plano: remove o que
> sobrou, atualiza documentação e executa a validação final.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `memoria.md` (estado, decisões,
  pendências, handoff), este arquivo, `inventario-efeitos.md` e o código já
  migrado nas fases 3–6.
- Não ler: arquivos das fases 1–6 exceto por referência da memória.
- O orquestrador deve revisar as decisões em aberto A-002, A-003 e A-004 antes
  ou durante esta fase; não inventar decisão sem registro.

## Pré-requisitos

- Fases 1–6 concluídas na memória.
- Suíte de `mermar-core` e testes do plugin verdes (ou falhas pré-existentes
  registradas e não agravadas).

## Objetivo

- Remover `switch` e métodos privados órfãos de `Partida`; deixar apenas
  orquestração, estado, visões e delegação aos registros.
- Remover listas manuais remanescentes e consolidar o registro como ponto
  único de "implementado x não implementado".
- Revisar métodos públicos de consulta e decidir sobre equivalente genérico
  ou depreciação futura sem quebrar `plugin-mermar`.
- Atualizar documentação de arquitetura do repositório.
- Rodar suíte completa e fechar a memória.

## Subtarefas sugeridas (delegação)

### 7.1 — Limpeza de `Partida`

- Remover switches/verificações residuais por código de efeito e métodos
  privados órfãos.
- Conferir imports/tipos não usados e tamanho/responsabilidades de `Partida`.
- Garantir que `Partida` continua sendo a dona do estado e das visões/JSON.

### 7.2 — Registro único e API pública

- Confirmar que não resta allow-list manual duplicada.
- Decidir/implementar (se aprovado em memória) a consulta genérica
  `implementado(TipoCarta, codigo)` ou manter apenas as consultas por família.
- Manter compatibilidade de `efeitoGloriaImplementado`/
  `efeitoRumorImplementado` e de `Preparacao`/`CartasCatalogo`; marcar
  depreciação apenas se decidido e documentado.

### 7.3 — Documentação e teste de arquitetura final

- Atualizar documentação de arquitetura do repositório com a estrutura
  `dominio.efeito`, registro, contextos e capacidades.
- Revisar o teste de arquitetura (fronteira `dominio.efeito` x `Partida` x
  `apresentacao`).
- Adicionar/ajustar teste de registro (cada código implementado tem estratégia;
  desconhecido não tem; consultas públicas refletem o registro).

### 7.4 — Validação final e encerramento

- Rodar `mvn test` na raiz e registrar resultado.
- Opcional: pedir revisão de código a um agente revisor de diff.
- Conferir manualmente os critérios globais de conclusão do `README.md`.
- Atualizar `memoria.md`: status da Fase 7, decisões finais, pendências
  residuais e resumo executivo.
- Entregar resumo ao usuário.

## Fora de escopo

- Novas funcionalidades, refatorações fora da camada de efeitos, mudanças de
  UI ou de protocolo de rede.
- Generalizar CARGA/MODIFICACAO/ARMA_ESPECIAL.
- Alterar snapshots/visões JSON.

## Validação

- `mvn test` (suíte completa na raiz).
- `FronteiraDominioTest` e testes de fluxo com `JanelaSuspensao` verdes.
- Nenhuma referência a `switch` de código de carta em `Partida`.
- Critérios globais do `README.md` atendidos.

## Critério de aceite

- `Partida` sem dispatch por código de carta.
- Registro é a única definição de efeito implementado.
- Documentação atualizada.
- Suíte completa verde e memória fechada.

## Registro na memória

- Status da Fase 7 = `concluída`; estado final do plano.
- Decisões A-002/A-003/A-004 fechadas e registradas.
- Comandos/testes finais e resultado.
- Pendências residuais (se houver) e resumo para o usuário.
