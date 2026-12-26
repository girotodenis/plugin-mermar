# Contexto e arquitetura — generalização dos efeitos de cartas

Referência comum para as subtarefas da Parte I (fases 1–7). Contém as decisões
de desenho já fechadas, o retrato do código atual, a arquitetura-alvo e os
riscos/decisões que acompanham a execução.

> Para a Parte II (fases 8–17, melhorias arquiteturais correlatas), ver
> [`00-contexto-melhorias.md`](00-contexto-melhorias.md).

## Decisões de desenho

- **Dados x comportamento:** `Carta`, `DetalhesCarta`, `Gloria`, `Rumor`,
  `Missao` e `Evento` continuam como registros/wrappers de dados de instância;
  `cartas.xml` permanece a fonte da verdade por carta (nome, texto, custos,
  parâmetros, janelas, pendências).
- **Uma classe por código de efeito, não por carta.** Cartas que compartilham
  código compartilham estratégia; diferenças por carta continuam em metadados
  (`detalhes.metadado(...)`) e parâmetros do catálogo.
- **Parametrização de códigos equivalentes:** um mesmo tipo pode atender
  vários códigos registrados (ex.: `CartaCorsaria` para
  `CARTA_HOLANDESA_DE_CORSO`, `CARTA_FRANCESA_DE_CORSO`,
  `CARTA_ESPANHOLA_DE_CORSO` e `CARTA_INGLESA_DE_CORSO`, com a nação como
  parâmetro).
- **Registro como definição de implementação:** "estar no registro da família"
  substitui as allow-lists manuais `efeitoGloriaImplementado` e
  `efeitoRumorImplementado`. Código ausente ou não confirmado continua
  bloqueado (`EFEITO_PLACEHOLDER` / `EFEITO_NAO_IMPLEMENTADO`), com as mesmas
  mensagens atuais.
- **Capacidades além de "usar carta":** efeitos passivos/modificadores são
  expostos por interfaces de capacidade (ataque mercante, combate, teste de
  perícia, turno/porto), sem obrigar toda estratégia a implementar
  `executar(Partida)`.
- **Contexto estreito:** estratégias veem apenas um `ContextoEfeito*` da
  família, nunca `Partida` diretamente. O adapter que encapsula `Partida` é a
  única classe da camada de efeitos que conhece a classe `Partida`.
- **Estratégias sem estado de partida:** instâncias imutáveis/singletons. Todo
  estado continua em `Partida` e nos campos serializados; nada de estado
  global ou por instância de efeito que possa vazar entre partidas ou quebrar
  snapshots.
- **Famílias orientadas a dados não mudam:** `CARGA` (64 cartas, efeito por
  `saqueOuro`/`iconeFuga`/`impactos`), `MODIFICACAO` (16 cartas, 8 tipos em
  `TipoModificacao` + parâmetros) e `ARMA_ESPECIAL` (12 cartas, 3 tipos em
  `ArmasEspeciais`) permanecem como estão.
- **Migração incremental por família:** RUMOR → GLORIA → EVENTO → MISSÃO, com
  os testes atuais como caracterização e nenhuma mudança de comportamento
  observável (textos, chaves de JSON, opções de decisão, erros, consumo ou
  descarte de cartas).

## Situação atual

### Catálogo (`cartas.xml`)

- 246 cartas, 182 com efeito confirmado, 113 códigos distintos em
  `EfeitoCarta`.
- GLORIA: 70 cartas / 45 códigos — 37 implementados em `Partida` e 8 códigos de
  recrutamento de especialista (`COMISSARIO_DE_BORDO`, `MEDICO_DO_NAVIO`,
  `MESTRE_EM_VELEJAR`, `MESTRE_DAS_ARMAS`, `MESTRE_CARPINTEIRO`,
  `MESTRE_ATIRADOR`, `OBSERVADOR`, `CAPITAO_ATIRADOR`) tratados por
  `Especialista`/`TipoEspecialista`, fora do fluxo de uso de carta de glória.
- RUMOR: 25 cartas / 24 códigos, mais `RUMOR_PADRAO` e `RUMOR_TESTE` (26
  códigos implementados).
- EVENTO: 34 cartas / 8 códigos — 7 efeitos (`GUERRA_E_PAZ`, `CLEMENCIA`,
  `ATAQUE_SAN_JUAN`, `MUITO_QUIETO`, `FORTE_NO_CRIME`, `PRAGA`, `TEMPESTADE`)
  e `NPC_ENTRADA` (18 cartas).
- MISSAO: 25 cartas / 25 códigos.
- CARGA: 64 cartas sem código de efeito; MODIFICACAO: 16 cartas / 8 códigos;
  ARMA_ESPECIAL: 12 cartas / 3 códigos — todos já dirigidos por dados.

### Pontos de concentração em `Partida`

Arquivo:
[`Partida.java`](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/Partida.java).

- 13.946 linhas, cerca de 750 declarações de método e 89 métodos `aplicar*`.
- Dispatches por código em `aplicarEfeitoGloria` (linha 7113),
  `aplicarEfeitoRumor` (linha 6229), `aplicarEfeitoEvento` (linha 9722) e
  regras de missão em `nacaoCorsaria` (linha 5262).
- Allow-lists duplicadas: `efeitoRumorImplementado` (linha 6155) e
  `efeitoGloriaImplementado` (linha 7093). São públicas e usadas fora de
  `Partida`:
  - [`Preparacao.java`](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/Preparacao.java)
    (linha 1095, campo JSON `efeitoImplementado`);
  - [`CartasCatalogo.java`](../../../plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/CartasCatalogo.java)
    (linha 250);
  - `RumorEfeitosTest` e `RumorTest`.
- Regras de carta dentro de fluxos alheios:
  - opções de cartas no ataque mercante (linhas 2484–2498);
  - `RERROLAR_CANHAO`/`RERROLAR_NAVEGACAO` no combate (linhas 2239–2241,
    10811, 10853);
  - `CASCO_REFORCADO` no porto/estaleiro (linhas 4192–4968);
  - verificações pontuais em prazo de missão, rastreio de mercante, recompensa
    e `POSTOS_COMERCIAIS_HOLANDESES`.
- Resultados hoje são records privados de `Partida`: `ResultadoEfeito` (417),
  `ResultadoEfeitoRumor` (423), `ResultadoEfeitoGloria` (430),
  `ResultadoInvestigacao` (5122) e `ResultadoAcao` (963).
- Há 34 chamadas de `abrirJanelaSuspensao` em `Partida`, várias dentro de
  métodos de efeito (ex.: `O_COVARDE`, `MUITAS_BRUXAS`, `FILHA_TAGARELA`,
  `ELE_FOI_POR_ALI`, `TEMPESTADE`), com continuação assíncrona.
- Campos de estado dirigidos por efeitos incluem: `guerras`, `npcsAtivos`,
  `perdoesUsados`, `rumoresSecretosPorJogador`, `resolucaoRumorPorJogador`,
  `resolucaoGloriaPorJogador`, `usosGloria`, `sobreviventesProtegidos`,
  `acumularOuroQualquerPorto`, `bonusContrabandoPorJogador`,
  `exploracaoHabilAtiva`, `neblinaCombateAtiva`, `navioComHistoriaAtivo`,
  `especialistasPorJogador`, `registrosGloria`, entre outros.
- Já existem bons precedentes de extensão por capacidade em
  [`GanchosPartida.java`](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/GanchosPartida.java)
  e de regras dirigidas por dados em
  [`ArmasEspeciais.java`](../../../mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/ArmasEspeciais.java).

## Arquitetura-alvo

Os nomes abaixo são provisórios.

```text
com.dsg.nexusmod.mermar.dominio
    Carta, DetalhesCarta, EfeitoCarta, Gloria, Rumor, Missao, Evento,
    Partida, Preparacao, ...                         (dados e estado)
com.dsg.nexusmod.mermar.dominio.efeito
    ContextoEfeito / ResultadoEfeito / PedidoDecisao
    RegistroEfeitos
    EfeitoRumor        (usar carta de rumor)
    EfeitoGloria       (usar carta de glória)
    EfeitoEvento       (resolver evento)
    EfeitoMissao       (participar de conclusão, recompensa e prazo)
    EfeitoAtaqueMercante  (cancelar ícone/fuga, opções)
    EfeitoCombate         (rerolar canhão/navegação/tripulação, recarga)
    EfeitoTestePericia    (modificadores de teste)
    EfeitoTurno           (efeitos persistentes/por turno)
    contexto/ContextoEfeitoPartida   (único adapter que importa Partida)
    rumor/    OoCovarde, IlhaDoTesouro, MuitasBruxas, ...
    gloria/   NavegarPerfeitamente, AprendizAdepto, Contrabando, ...
    evento/   GuerraEPaz, Tempestade, Praga, NpcEntrada, ...
    missao/   CartaCorsaria, CargaPreciosa, PostosComerciaisHolandeses, ...
```

### Contratos

- `EfeitoRumor`: `ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, Rumor rumor)`.
- `EfeitoGloria`: `ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, long sequencia, Gloria gloria)`.
- `EfeitoEvento`: `ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento)`.
- `EfeitoMissao`: capacidades separadas (`validarConclusao(...)`,
  `concluir(...)`, `nacaoCorsaria()`, `aoExpirarPrazo(...)`) em vez de um
  método único, porque a missão é validada em vários pontos do fluxo de porto.
- `EfeitoAtaqueMercante`: consulta de opções disponíveis e resolução da carta
  escolhida (ícone ou fuga), sem duplicar a decisão de ataque.
- `EfeitoCombate`: decisões de rerrolagem/recarga/tiro durante o combate.
- `EfeitoTestePericia`: modificadores de teste por contexto.
- `EfeitoTurno`: ativação/expiração de efeitos persistentes entre turnos.
- `RegistroEfeitos`: mapas imutáveis `código → estratégia` por família, com
  `contem(codigo)`, `obter(codigo)` e varredura de códigos; construído em um
  único ponto para evitar listas duplicadas.
- `ContextoEfeito*`: fachada mínima com operações de que a família precisa
  (ouro, testes de perícia, mensagens privadas, tabuleiro/portos, cartas,
  decisões/janelas, registros de resolução). Operações não usadas pela família
  não entram no contexto dela.
- `PedidoDecisao`: descrição, jogador, opções e continuação; o contexto abre a
  janela e registra a continuação, preservando a forma atual de
  `JanelaSuspensao` e a serialização das decisões pendentes.

### Regras de fronteira

- Nenhuma classe de `dominio.efeito.*` importa `Partida` (exceto o adapter em
  `dominio.efeito.contexto`), `apresentacao.*` ou UI.
- Estratégias não guardam referência a `Partida`, jogador, partida atual ou
  cache mutável; são seguras para uso concorrente e entre partidas.
- O JSON de resultado/visão é responsabilidade de `Partida` e dos adapters de
  contexto; as chaves emitidas hoje não mudam.
- Ausência no registro = efeito não implementado; `placeholder` continua
  bloqueado. A confirmação continua vindo do catálogo (`EfeitoCarta.confirmado`),
  não da existência da classe.

## Riscos e decisões a acompanhar

| Risco | Mitigação |
|---|---|
| Contexto amplo demais virar fachada de `Partida` e não separar de fato | Definir contexto mínimo por família, começando por RUMOR; revisar métodos expostos a cada etapa |
| Efeitos abertos para decisões assíncronas perderem continuação ou ordem | Extrair `PedidoDecisao`/continuação explicitamente e validar com testes de fluxo existentes |
| Estado de efeitos (flags, bônus, listas) mudar de lugar e quebrar snapshots/visões | Manter todo estado em `Partida`; estratégias apenas operam via contexto |
| Códigos de especialista em GLORIA e códigos de teste (`RUMOR_PADRAO`/`RUMOR_TESTE`) serem tratados como efeitos comuns | Listá-los explicitamente no inventário e no teste de registro |
| `efeitoGloriaImplementado`/`efeitoRumorImplementado` quebrarem `plugin-mermar` | Manter assinatura pública delegando ao registro e validar testes do plugin |
| MISSÃO estar acoplada a validações espalhadas e gerar diff arriscado | Migrar por capacidade, preservando ordem de validação, mensagens e códigos de erro; deixar por último |
| Crescer para "classe por carta" e duplicar dados do XML | Limitar a uma estratégia por código; dados e variações por carta ficam no catálogo e metadados |
| Regressão silenciosa em textos/JSON de resultado | Testes de caracterização e comparação de JSON nos fluxos afetados antes de remover os métodos antigos |

## Decisões em aberto

Registrar em [`memoria.md`](memoria.md) quando forem fechadas. Decisões das
fases 8–17 (A-005 em diante) estão em
[`00-contexto-melhorias.md`](00-contexto-melhorias.md) e na memória.

- Nome e localização finais da camada (`dominio.efeito` vs. subpacote por
  família dentro de `dominio`), mantendo as classes de dados onde estão para
  evitar diff amplo de imports.
- Manter os records de resultado específicos por família (`ResultadoEfeitoRumor`,
  `ResultadoEfeitoGloria`, `ResultadoEfeito`) ou unificá-los depois da
  migração; na primeira versão, preservar os específicos.
- Expor ou não uma consulta genérica `implementado(TipoCarta, codigo)` para
  substituir gradualmente as consultas por família em `plugin-mermar`.
- Confirmar se `GET`/visões devem continuar calculando "efeito implementado" no
  domínio ou no adapter de apresentação após a consolidação.
