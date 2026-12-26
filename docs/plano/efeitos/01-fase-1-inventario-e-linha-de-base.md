# Fase 1 — Inventário executável e linha de base

> Corresponde à "Etapa 0" do desenho original. É a única fase que pode rodar
> antes das demais; produz o `inventario-efeitos.md` usado como contexto
> recortado pelas fases seguintes.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `memoria.md` (estado atual e handoff),
  este arquivo, `EfeitoCarta.java`, `DetalhesCarta.java`, `cartas.xml` e os
  arquivos de código citados na subtarefa.
- Não ler: arquivos das fases 2–7.
- Atenção ao working tree: pode haver alterações não relacionadas ao plano.
  Não reverter nem alterar arquivos fora do escopo; se afetarem testes,
  registrar em `memoria.md`.

## Pré-requisitos

- Nenhum de execução do plano.
- Acesso ao repositório e ao Maven (Java 25).

## Objetivo

- Registrar a linha de base dos testes.
- Produzir `docs/plano/efeitos/inventario-efeitos.md` com o mapa completo
  `código de efeito → método atual → dispatcher → pontos inline fora do
  dispatcher → janelas de decisão → campos de estado`.
- Fixar explicitamente o que fica fora da generalização.

## Subtarefas sugeridas (delegação)

### 1.1 — Linha de base dos testes

- Rodar `mvn -pl mermar-core test` e registrar resultado, incluindo falhas
  pré-existentes (se houver).
- Se possível, rodar também `mvn -pl plugin-mermar -am test` (compila
  `mermar-core`/`mermar-rede`) e registrar.
- Verificar `git status --short` e registrar arquivos já modificados antes do
  plano (não alterar).
- Anotar na memória: data, comandos, contagem/resultado, falhas pré-existentes.

### 1.2 — Inventário RUMOR

- 25 cartas / 24 códigos de catálogo; no código, 26 códigos implementados
  (inclui `RUMOR_PADRAO` e `RUMOR_TESTE`).
- Mapear em `inventario-efeitos.md` (seção RUMOR): método atual de cada código,
  dispatcher (`aplicarEfeitoRumor`), janelas de decisão
  (`O_COVARDE`, `MUITAS_BRUXAS`, `FILHA_TAGARELA` etc.), regras inline
  (validação de custo de `CORES_FALSAS`, exceções de recompensa automática
  `ILHA_DO_TESOURO`/`TESOURO_INDIANO`, `MUITAS_BRUXAS` mantendo carta etc.) e
  campos de estado usados.

### 1.3 — Inventário GLORIA

- 70 cartas / 45 códigos de catálogo; 37 implementados em `Partida`; 8 de
  especialista fora do fluxo de uso de carta: `COMISSARIO_DE_BORDO`,
  `MEDICO_DO_NAVIO`, `MESTRE_EM_VELEJAR`, `MESTRE_DAS_ARMAS`,
  `MESTRE_CARPINTEIRO`, `MESTRE_ATIRADOR`, `OBSERVADOR`, `CAPITAO_ATIRADOR`.
- Mapear: método/dispatcher por código, janelas de decisão, usos passivos fora
  do dispatcher (ataque mercante linhas 2484–2498; combate linhas 2239–2241,
  10811, 10853; porto/estaleiro para `CASCO_REFORCADO`), campos de estado e
  consumidores externos de `efeitoGloriaImplementado` (`Preparacao` linha 1095,
  `CartasCatalogo` linha 250, testes).

### 1.4 — Inventário EVENTO

- 34 cartas / 8 códigos: `GUERRA_E_PAZ`, `CLEMENCIA`, `ATAQUE_SAN_JUAN`,
  `MUITO_QUIETO`, `FORTE_NO_CRIME`, `PRAGA`, `TEMPESTADE` e `NPC_ENTRADA`
  (18 cartas).
- Mapear ativações/NPCs/encontros, janelas de decisão (`TEMPESTADE` é a maior),
  `ResolucaoEvento` e comportamento de placeholder/sem código.

### 1.5 — Inventário MISSÃO

- 25 cartas / 25 códigos.
- Mapear: regras por código no fluxo de conclusão, `nacaoCorsaria`, prazos,
  recompensas, e todos os pontos inline fora do dispatcher de porto
  (verificações `EfeitoCarta.X.equals(...)` em conclusão, expiração, rastreio,
  ataques e recompensas).
- Separar o que é máquina genérica de missão (`TipoConclusaoMissao`, contadores,
  portos, sequência de testes) do que é regra por efeito.

### 1.6 — Consolidar, revisar e validar

- Consolidar `inventario-efeitos.md` com cabeçalho de como usar e índice por
  família.
- Conferir que todos os códigos implementados hoje estão cobertos (comparar com
  as allow-lists de `Partida` e com os switches) e que os excluídos estão
  explícitos.
- Conferir links/linhas de referência e registrar data/base do inventário.
- Atualizar a memória (estado da Fase 1, handoff para a Fase 2).

## Fora de escopo

- Alterar qualquer código de produção ou teste.
- Decidir nomes definitivos de pacotes/classes (apenas registrar opções).
- Generalizar `CARGA`, `MODIFICACAO` ou `ARMA_ESPECIAL`.

## Validação

- `mvn -pl mermar-core test` (registrado na linha de base).
- Opcional: `mvn -pl plugin-mermar -am test`.
- `inventario-efeitos.md` existe e cobre todos os códigos das quatro famílias e
  os excluídos explícitos.

## Critério de aceite

- Linha de base registrada na memória, com falhas pré-existentes identificadas.
- Inventário revisado cobrindo todos os códigos implementados hoje.
- Nenhuma alteração de código feita.

## Registro na memória

- Status da Fase 1 = `concluída`.
- Linha de base e comandos usados.
- Caminho do inventário e observações (ex.: códigos que exigem decisão).
- Handoff para a Fase 2 (ler inventário, contexto, arquivo da Fase 2).
