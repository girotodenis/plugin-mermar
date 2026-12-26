# Fase 6 — MISSÃO (25 códigos)

> Corresponde à "Etapa 5" do desenho original. É a família mais acoplada:
> regras por código aparecem em vários pontos do fluxo de porto, expiração,
> rastreio e recompensa. Migrar por capacidade, não por um método único.

## Briefing para contexto novo

- Ler: `00-contexto-arquitetura.md`, `memoria.md` (estado, decisões, handoff),
  este arquivo, a **seção MISSÃO** de `inventario-efeitos.md`,
  `Missao.java`, `TipoConclusaoMissao`, `EfeitoMissao`/contexto/registro da
  Fase 2 e os pontos de missão em `Partida.java`.
- Não ler: arquivos das fases 1–5, 7 nem inventário de outras famílias.
- Preservar ordem de validação, mensagens de `RegraJogoException`, códigos de
  erro e a máquina genérica de missão (`TipoConclusaoMissao`, contadores,
  portos, sequência de testes).

## Pré-requisitos

- Fase 5 concluída na memória.
- Interface `EfeitoMissao` (capacidades) desenhada; se precisar mudar
  assinaturas públicas de `Partida` ou comportamento de validação, parar e
  consultar o orquestrador/usuário.

## Objetivo

- Migrar os 25 códigos de missão para classes em `dominio.efeito.missao`,
  parametrizando `CartaCorsaria` para os quatro códigos de corso
  (`CARTA_HOLANDESA_DE_CORSO`, `CARTA_FRANCESA_DE_CORSO`,
  `CARTA_ESPANHOLA_DE_CORSO`, `CARTA_INGLESA_DE_CORSO`) com a nação como
  parâmetro.
- Substituir verificações inline `EfeitoCarta.X.equals(...)` por capacidades
  de `EfeitoMissao` / registro.
- Manter `MISSAO_PADRAO` e missões sem efeito especial no fluxo genérico.

## Subtarefas sugeridas (delegação)

### 6.1 — Interface `EfeitoMissao` e `CartaCorsaria`

- Definir capacidades mínimas (`validarConclusao`, `concluir`, recompensa,
  `nacaoCorsaria`, `aoExpirarPrazo` — nomes decididos no contexto).
- Migrar `nacaoCorsaria` (linha 5262) para a estratégia/registro.
- Implementar `CartaCorsaria` parametrizada e registrar os quatro códigos.

### 6.2 — Validações e conclusões específicas de porto

- Migrar regras de `POSTOS_COMERCIAIS_HOLANDESES` (contagem de postos),
  `CARGA_PRECIOSA` (porto/local/recompensas A/B), `INTIMIDAR_ESTALEIRO`,
  `FRAUDE_SUJA`, `SIGA_O_CAMINHO`, `DATA_PROIBIDA` e demais apontadas no
  inventário.
- Preservar a ordem de validação, a exceção lançada e o texto da mensagem em
  cada caso.

### 6.3 — Expiração, recompensas e pontos em outros fluxos

- Migrar `ESCOLTA_REAL` (expiração/recompensa), `MATE_A_ESCORIA_PIRATA`,
  `UM_EMPREGADOR_DESESPERADO`, `MERCADORES_FRANCESES_DEVEM_MORRER`,
  `REUNIR_PODER`, `REUNIR_INFORMACAO` e demais regras inline listadas no
  inventário (rastreio, ataques, vendas, recompensas).
- Preservar `beneficiosMissao`, prazos e registros atuais.

### 6.4 — Limpar dispatch e verificações inline

- Substituir o `switch`/verificações por consulta ao registro e capacidades.
- Remover métodos privados órfãos de missão em `Partida`.
- Confirmar que não resta `EfeitoCarta.X.equals(...)` de missão fora da camada
  de efeitos.

### 6.5 — Validação ampliada

- Rodar `mvn -pl mermar-core test`, com foco em:
  `MissaoEfeitosTest`, `MissaoTest`, `ResolucaoMissaoTest`, `ComercioPortoTest`,
  `AtaqueMercanteTrocaCargaCompletoTest`, `RastreioMercanteTest`,
  `RecompensaPremioTest`, `CasosUsoPartidaTest`.
- Registrar resultado e atualizar memória/handoff para a Fase 7.

## Fora de escopo

- Reescrever a máquina de estados de missão ou `TipoConclusaoMissao`.
- Alterar `cartas.xml` ou metadados de missão.
- Mudar mensagens de erro, códigos ou ordem de validação.

## Validação

- `mvn -pl mermar-core test`
- `mvn -pl plugin-mermar -am test` se a fase tocar fluxos consumidos pela UI.
- Nenhuma regra por código de efeito de missão restante inline em `Partida`.
- Registro de missão cobre os 25 códigos.

## Critério de aceite

- 25 códigos registrados; `CartaCorsaria` atende os quatro códigos de corso.
- Verificações inline migradas para capacidades; ordem/mensagens/erros
  preservados.
- Fluxo genérico de missão preservado; nenhum teste de missão alterado sem
  decisão registrada.

## Registro na memória

- Status da Fase 6 = `concluída`.
- Interface de capacidade, classes criadas, verificações inline substituídas.
- Métodos removidos de `Partida`.
- Comandos/testes e resultado.
- Handoff para a Fase 7 (limpeza final e suíte completa).
