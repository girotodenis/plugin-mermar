# plugin-mermar

Plugin PF4J do NexusMod para o jogo de tabuleiro **Merchants & Marauders**
(jogo base) em rede (local ou pela internet). A interface usa **Swing + Java2D** (tela central do
NexusMod, sem engine externa) e a comunicação usa exclusivamente
**`java.net.Socket`/`ServerSocket`** (servidor autoritativo no anfitrião).

> **Status: validação técnica e documentação concluídas, com pendências
> registradas. O produto NÃO pode ser declarado 100% fiel ao jogo base.**
> Os 343 itens dos catálogos e o mapa (17 zonas/16 portos) estão consolidados
> sem marcação de placeholder; as pendências de conferência de conteúdo e
> direitos seguem registradas nos metadados e há decisões de regra em aberto
> (seção 19 das regras). A janela expõe os controles de
> jogo (turno, porto, decisão e saque) com seleção guiada de alvos, armas,
> especialistas e itens de saque; o fluxo padrão carrega o catálogo pelo
> adaptador `CatalogoXml.carregar()` e o perfil provisório
> `CatalogoXml.carregarProvisorio()` fica restrito a testes
> explícitos. Ver
> [Limitações e pendências](#limitações-e-pendências) e o
> [relatório de validação da fase 14](https://github.com/girotodenis/NexusMod/blob/main/docs/plano-plugin-mermar/relatorio-validacao-fase-14.md).

## Requisitos

- **JDK 25+** (`maven.compiler.release=25`) e **Apache Maven 3.9+**.
- Host **NexusMod** para carregar o plugin (PF4J) e exibir a tela; a biblioteca
  `mermar-core` pode ser consumida sem o host (veja
  [Arquitetura MVC e consumo da biblioteca](#arquitetura-mvc-e-consumo-da-biblioteca)).
- **Nenhuma engine externa**: o tabuleiro é pintado com `Graphics2D`; a rede
  usa a biblioteca padrão. Dependências em tempo de execução do plugin:
  `nexusmod-api` do host, com `slf4j-api` e `flatlaf` `provided` pelo host.
  O JAR `mermar-core` não declara dependências de runtime além do JDK.
- Para partidas em rede local: todos os jogadores na mesma rede e a porta TCP
  do anfitrião liberada no firewall (padrão `45213`).
- Para partidas pela internet: instale o plugin opcional
  [`plugin-zrok`](https://girotodenis.github.io/plugin-zrok/) e use
  **Publicar para internet** na tela **Sala em rede**. Sem o plugin-zrok, o
  Mermar continua funcionando normalmente em rede local e informa que o plugin
  é necessário para a publicação pública. O anfitrião habilita o zrok uma única vez com o
  token gratuito da conta zrok.io (`~/.zrok2/environment.json`); os convidados
  não precisam do `zrok2` nem de conta — recebem uma URL pública HTTPS/WSS e
  podem usar qualquer SO suportado pelo NexusMod. A senha de sala é opcional.

## Compilar e testar

Na raiz do repositório do plugin (requer `nexusmod-api` instalado no
repositório Maven local, por exemplo via
`mvn -f ../NexusMod/pom.xml -pl nexusmod-api -am install -DskipTests`):

O reator Maven tem os módulos: `nexusmod-network-api` (contratos neutros de
rede), `nexusmod-network-rpc` (ponte RPC da capability `nexusmod.network`),
`plugin-nexusmod-network` (provedor genérico TCP/WebSocket/heartbeat e
publicação opcional), `mermar-core` (domínio, aplicação/fluxo, apresentação
neutra, catálogos e recursos XML), `mermar-rede-adapter` (protocolo Mermar,
servidor autoritativo e adaptação sobre a API genérica) e `plugin-mermar`
(interface Swing, controllers de borda, recursos de arte e descritor PF4J). O
empacotamento incorpora `mermar-core`, `mermar-rede-adapter`, as bibliotecas
neutras `nexusmod-network-api`/`nexusmod-network-rpc` e, transitoriamente, o
provedor `plugin-nexusmod-network` no JAR do plugin Mermar (até o provedor ser
publicado como plugin independente no catálogo). As APIs fornecidas pelo host
(`nexusmod-api`, `pf4j`, `slf4j-api`, `flatlaf`) não são sombreadas. Veja
[arquitetura-api-rede.md](docs/arquitetura-api-rede.md) e
[plano-separacao-api-rede.md](docs/plano-separacao-api-rede.md).

```bash
# Testes de todos os módulos
mvn -B test
# Verificação completa (testes e empacotamento)
mvn -B clean verify

# Empacotar o plugin
mvn clean package -DskipTests
# gera plugin-mermar/target/plugin-mermar-0.0.18.jar
```

Os testes de rede/API rodam por módulo: `nexusmod-network-api` (contrato em
memória), `plugin-nexusmod-network` (protocolo, transporte, contrato TCP/WS,
ponte RPC e publicação), `mermar-rede-adapter` (fluxos do Mermar sobre o
provedor e o núcleo reais) e `plugin-mermar` (UI/integração). Há ainda o
teste isolado do consumidor do núcleo e o consumidor independente da API
(`consumidor-rede-teste`, executado com
`mvn -f consumidor-rede-teste/pom.xml test`). Os testes de mapa
(`TabuleiroTest`, `CatalogoMetadadosTest`, `MapaXmlEditorTest`) refletem
divergência de dados do mapa já presente no repositório; o teste real opcional
do zrok (`TunelPublicoRealTest`) é ignorado por padrão.
O fluxo padrão do plugin (`MermarPlugin`, `MermarEstadoJogo` e telas) carrega o
catálogo pelo adaptador de recursos `CatalogoXml.carregar()`; o modelo
`Catalogo` não lê XML nem recursos e pode ser construído por um consumidor
independente com `Catalogo.de(new Catalogo.Dados(...))`. O perfil provisório
`CatalogoXml.carregarProvisorio()` não é aplicado silenciosamente e existe
apenas para testes explícitos (ele só preenche perícias 2/2/2/2 em capitães
sem valores; não são valores oficiais).

O módulo `mermar-core` não depende de `nexusmod-api`, Swing/AWT, PF4J, `slf4j`
nem de transporte de rede: comandos, resultados, eventos e snapshots usam o
modelo neutro `com.dsg.nexusmod.mermar.dominio.json`, com adaptação para o JSON
do host nas bordas (`AdaptadorProtocoloJson` em `mermar-rede-adapter`). Os catálogos
XML reais continuam em `mermar-core/src/main/resources/mermar/catalogos/` e
estão no JAR do núcleo; um consumidor independente pode fornecer os dados
programaticamente pelo modelo ou fornecer os recursos XML pelo seu próprio
`ClassLoader` ao adaptador `CatalogoXml`.

## Arquitetura

O projeto separa três responsabilidades que antes ficavam misturadas: **domínio
e regras autoritativas** (`Partida`, preparação, combate, visões),
**aplicação/fluxo reutilizável** (casos de uso, portas, fluxo de telas, rota de
movimento, previsões) e **apresentação** (models, eventos, controllers neutros e
as views Swing do plugin). O servidor continua sendo a única autoridade: o
cliente envia intenções tipadas e recebe apenas a visão autorizada para a sua
identidade.

### Visão geral dos módulos

| Módulo | Conteúdo | Dependências de compilação | Artefato |
|---|---|---|---|
| `mermar-core` | domínio, aplicação/casos de uso, fluxo, rota, previsões, apresentação neutra, catálogo e `CatalogoXml` | somente JDK (`java.base` e `java.xml`); JUnit em `test` | `mermar-core-0.0.18.jar` e `mermar-core-0.0.18-tests.jar` |
| `mermar-apresentacao-isometrica` | layout geométrico isométrico (17 zonas/16 portos), câmera, hit-test e painel Java2D/Swing da view isométrica; sem regras de jogo | `mermar-core`; JUnit em `test` (somente JDK/Swing/Java2D) | `mermar-apresentacao-isometrica-0.0.22.jar` (incorporado por shade no JAR do plugin Mermar) |
| `nexusmod-network-api` | contratos neutros de sala/sessão/mensagem/eventos, versão da API e testes de contrato em memória | somente JDK; JUnit em `test` | `nexusmod-network-api-0.0.18.jar` (incorporado por shade no JAR do plugin Mermar) |
| `nexusmod-network-rpc` | ponte RPC sobre `EventBus` (`PluginRpcRequest`/`PluginRpcResponse`/`PluginNotification`) | `nexusmod-network-api`, `nexusmod-api` | `nexusmod-network-rpc-0.0.18.jar` (incorporado por shade no JAR do plugin Mermar) |
| `plugin-nexusmod-network` | provedor genérico: TCP/WebSocket/gateway, heartbeat, salas, reconexão, publicação zrok opcional | `nexusmod-network-api`, `nexusmod-network-rpc`, `nexusmod-api`, `slf4j-api` (`provided`) | `plugin-nexusmod-network-0.0.18.jar` (módulo mantido para publicação futura como plugin independente; incorporado por shade no plugin Mermar) |
| `mermar-rede-adapter` | protocolo Mermar em payload opaco, `ServidorPartida`/`ClientePartida`, `SessaoRede`, `BarramentoRede`, adaptadores de protocolo e porta remota | `nexusmod-network-api`, `mermar-core`, `nexusmod-api`, `slf4j-api` (`provided`) | `mermar-rede-adapter-0.0.18.jar` (sombreado no JAR do plugin Mermar) |
| `plugin-mermar` | views Swing/Java2D (clássica e isométrica), controllers e adaptadores de borda, providers PF4J, recursos de arte | `mermar-core`, `mermar-apresentacao-isometrica`, `mermar-rede-adapter`, `nexusmod-network-api`, `nexusmod-network-rpc`, `plugin-nexusmod-network`, `nexusmod-api`; `slf4j-api` e `flatlaf` (`provided`) | `plugin-mermar-0.0.18.jar` (shade incorpora core, apresentação isométrica, adaptador, provedor de rede e API/RPC neutros, sem APIs do host) |
| `consumidor-teste` | prova de reutilização do núcleo sem plugin/host/rede | `mermar-core` + JUnit (`test`) | projeto Maven independente, fora do reator |
| `consumidor-rede-teste` | consumidor independente da API genérica com dois formatos de payload opaco | `nexusmod-network-api` + JUnit (`test`) | projeto Maven independente, fora do reator |

```text
mermar-core (biblioteca independente do host)
├── dominio/        Partida, Preparacao, regras, catálogo, visões autorizadas, JSON neutro
├── aplicacao/      ServicoPartida, portas (local/remota), fluxo, rota, previsões
├── apresentacao/   ModeloPartida, EventoJogo, ControladorPartida (sem Swing/JSON do host)
└── recursos/       CatalogoXml (carregador XML → modelo Catalogo)

nexusmod-network-api (contratos neutros, sem host/Mermar)
nexusmod-network-rpc (capability RPC nexusmod.network sobre o EventBus do host)
plugin-nexusmod-network (provedor TCP/WebSocket/heartbeat; sala genérica e zrok opcional)

mermar-apresentacao-isometrica (layout/câmera/hit-test/painel da view isométrica; depende só de mermar-core)
├── LayoutIsometrico, CameraIsometrica, HitTestIsometrico, FornecedorArtes
└── TabuleiroIsometricoPanel (sem plugin-mermar, SLF4J ou host)

mermar-rede-adapter (adaptador do Mermar; consome apenas nexusmod-network-api)
├── ProtocoloJogo/Envelope/TipoMensagem  envelope Mermar em payload opaco
├── ServidorPartida/ClientePartida/SessaoRede/BarramentoRede(Executor)
├── AdaptadorProtocoloJson            JSON neutro do núcleo ↔ JSON do host
└── AdaptadorPartidaRemota            PortaPartida sobre o cliente de rede

plugin-mermar (apresentação Swing + integração PF4J)
├── MermarPlugin / providers PF4J / plugin.properties / arte
├── MermarEstadoJogo, MermarTelaController, MermarAcoesController, MermarSalaController
├── AdaptadorEventosRede, ControladorSala   (única borda com protocolo/JSON)
├── SuperficieTabuleiro/SuperficieTabuleiroIsometrica, ArtesMermarFornecedor, SnapshotMenuIsometrico
├── ExecutorEdtSwing, AgendadorEdtSwing, AdaptadorVisaoFluxo, AdaptadorRotaRede
└── telas Swing, tabuleiro/menus, catálogos visuais, editores de mapa (XML e layout isométrico)
```

### Camadas e limites de dependência

```text
view tecnológica (Swing no plugin, ou outra apresentação)
        |
        v
ControladorPartida / EventoJogo / IntencaoJogo / ModeloPartida   (apresentacao, neutro)
        |
        v
ServicoPartida / CoordenadorFluxoJogo / previsões / portas      (aplicacao)
        |
        v
Partida / Preparacao / Tabuleiro / regras e visões autorizadas   (dominio)
        |
        v
Catalogo / CatalogoXml + recursos XML                            (dominio/recursos)

mermar-rede-adapter: AdaptadorProtocoloJson + ServidorPartida/ClientePartida + AdaptadorPartidaRemota
              sobre nexusmod-network-api (opcional; troca JSON do host nas bordas)
plugin-nexusmod-network: provedor genérico de salas/mensagens (não conhece o Mermar)
plugin-mermar: views Swing, AdaptadorEventosRede/ControladorSala, PF4J e arte
```

- `mermar-core` contém somente domínio, aplicação/casos de uso, fluxo, rota,
  previsões, modelos/eventos/controllers neutros de apresentação, catálogo e
  carregador XML (`java.base` e `java.xml`; nenhuma dependência Maven de
  runtime). `mermar-rede-adapter` e o plugin ficam fora do caminho necessário
  para jogar em uma apresentação local; a rede entra por `PortaPartida`/
  `AdaptadorPartidaRemota` quando o consumidor quiser usá-la.
- `mermar-apresentacao-isometrica` depende apenas de `mermar-core` e do JDK/Swing/Java2D; não importa `plugin-mermar`, `SLF4J`, host ou rede. O `plugin-mermar` implementa `FornecedorArtes` (`ArtesMermarFornecedor`) e `SuperficieTabuleiro` (clássico e isométrico) e incorpora o módulo por shade.
- `mermar-core` não pode importar `com.dsg.nexusmod.json.*` (JSON do host),
  `javax.swing`/`java.awt`, `org.pf4j`, `java.net`/sockets, `org.slf4j` nem
  classes do plugin. A conversão de/para o JSON do host vive somente em
  `mermar-rede-adapter` (`AdaptadorProtocoloJson`) e na borda do plugin.
- `nexusmod-network-api` e `plugin-nexusmod-network` não podem depender de
  `mermar-core` nem importar `com.dsg.nexusmod.mermar.*`.
  `mermar-rede-adapter` depende da API genérica e do núcleo; o plugin pode
  depender do adaptador e das APIs do host para Swing/FlatLaf (com o provedor
  resolvido em runtime pelo host). Nem `mermar-rede-adapter` nem
  `plugin-mermar` são dependências do núcleo.
- `ModeloPartida` deriva de uma `VisaoJogador` já autorizada e contém apenas
  visão pública, visão privada do próprio jogador, preparação e decisão
  autorizadas. `ObjetoApresentacao`/`ListaApresentacao` são valores neutros,
  sem `BufferedImage`, Swing, JSON do host ou rede.
- O servidor/agregado `Partida` continua sendo a única autoridade: controllers
  traduzem eventos de tela em intenções tipadas, não recriam agregados nem
  validam regras; o resultado de uma rejeição chega tipado (`ErroJogo`/
  `RegraJogoException`) e a visão permanece autorizada por identidade.

### Núcleo — domínio (`mermar-core/.../dominio`)

- **`Partida`** é o agregado canônico sincronizado: aplica comandos por
  identidade/sequência (`aplicarComando(jogadorId, sequencia, ComandoJogo)`),
  valida invariantes, mantém turnos, fases, decisões pendentes, combate,
  porto/comércio, rumores, missões, saque, sucessão e encerramento. Devolve
  `Partida.ResultadoComando` (`aplicado`, `duplicado`, `sequencia`,
  `resultado`) e gera `VisaoJogador` por destinatário (`visaoPara`). Não tem
  estado global nem depende de UI/rede.
- **`Preparacao`** conduz sorteio/baralho, escolha secreta de capitão/
  embarcação e draft, mantendo visão pública e privada por jogador.
- **Subcamada de efeitos (`dominio.efeito`):** o comportamento das cartas é
  separado do estado e indexado pelo código de `EfeitoCarta`.
  - **Resultados e contratos:** os records `ResultadoEfeito`,
    `ResultadoEfeitoRumor` e `ResultadoEfeitoGloria` preservam os contratos e
    as chaves JSON por família; `EfeitoRumor`, `EfeitoGloria`, `EfeitoEvento`
    e `EfeitoMissao` são as interfaces de estratégia/capacidade de cada
    família (MISSÃO expõe hooks de validação, conclusão, progresso, prazo e
    pós-conclusão).
  - **Contextos e adapter:** `ContextoEfeitoRumor`, `ContextoEfeitoGloria`,
    `ContextoEfeitoEvento` e `ContextoEfeitoMissao` expõem somente as
    operações de cada família; `contexto.ContextoEfeitoPartida` é a única
    classe da camada que importa `Partida` e implementa os quatro contextos.
  - **Registro único:** `RegistroEfeitos` (`PADRAO`) mantém mapas imutáveis
    `código → estratégia` por família — RUMOR (26), GLORIA (37; os 8 códigos
    de especialista ficam fora), EVENTO (8, incluindo `NPC_ENTRADA`) e MISSÃO
    (25). “Estar no registro” é a única definição de efeito implementado;
    `RegistroEfeitos.PADRAO.contem(TipoCarta, codigo)` e
    `Partida.efeitoImplementado(TipoCarta, codigo)` consultam o registro, e
    `Partida.efeitoGloriaImplementado`/`efeitoRumorImplementado` delegam a ele
    (mantidas por compatibilidade com `Preparacao`/`CartasCatalogo`). `CARGA`,
    `MODIFICACAO` e `ARMA_ESPECIAL` continuam orientadas a dados.
  - **Estratégias e capacidades:** estratégias sem estado em
    `dominio.efeito.rumor`, `gloria`, `evento` e `missao` (uma por código, com
    parametrização para códigos equivalentes como `CartaCorsaria`); as
    capacidades `EfeitoAtaqueMercante`, `EfeitoCombate` e `EfeitoMissao`
    cobrem participação passiva em ataque mercante/combate e fluxos de missão
    sem obrigar toda estratégia a aplicar carta.
  - **Fronteira:** `FronteiraEfeitoTest` garante por importações que nenhuma
    classe de `dominio.efeito.*` importa `Partida` fora de
    `contexto.ContextoEfeitoPartida` nem `apresentacao`/UI; `Partida` continua
    sendo a raiz do agregado, dona do estado, das visões e do JSON.
- **`DiarioComandos`** registra a última sequência e os resultados idempotentes
  por jogador; reenviar a mesma sequência devolve o resultado anterior com
  `duplicado=true` sem reaplicar o comando.
- **`VisaoPublica` / `VisaoPrivada` / `VisaoPreparacao` / `VisaoJogador`**
  encapsulam cópias defensivas da visão autorizada. `VisaoJogador` reúne a
  visão pública (idêntica para todos), a privada do destinatário, a preparação
  e a decisão pendente somente quando pertencem a ele.
- **Regras e políticas:** `Combate`, `Tabuleiro`, `RegrasComercioPorto`,
  `RegrasEstaleiro`, `RegrasRumor` (compartilhadas entre agregado e
  previsões), políticas de troca/revelação/descarte/ouro enterrado e
  `RegraJogoException` para rejeições de regra.
- **Aleatoriedade:** `Aleatoriedade` e `Dado` são injetados (`deProducao()`/
  `aleatorio()` em produção; `comSorteio`/`comResultadosFixos` em testes).
- **Catálogo:** `Catalogo` é um modelo imutável de dados; o carregador XML
  `recursos.CatalogoXml` valida e converte os recursos `mermar/catalogos/*.xml`
  (parser DOM com proteção XXE/DTD externa). Um consumidor independente pode
  usar `Catalogo.de(new Catalogo.Dados(...))` sem XML.
- **JSON neutro:** `dominio.json` (`ObjetoJson`, `ListaJson`, `TextoJson`,
  `NumeroJson`, `BooleanoJson`, `NuloJson`, `ValorJson`) é o documento neutro
  de comandos/resultados/visões dentro do núcleo, independente do JSON do host.

### Núcleo — aplicação (`mermar-core/.../aplicacao`)

- **`ServicoPartida`** é a fachada dos casos de uso autoritativos: recebe
  `IntencaoJogo`/ações tipadas, valida identidade e sequência, devolve
  `ResultadoJogo` e visões. É a mesma fachada usada pelo servidor, pelo
  adaptador local e por `PoliticaJogadorAutomatico`.
- **`IntencaoJogo` / `ResultadoJogo`** são os contratos tipados de
  entrada/saída. `IntencaoJogo` apenas monta o documento neutro do comando;
  nenhuma regra é decidida nele. `ResultadoJogo` preserva `aplicado`,
  `duplicado`, `sequencia`, `resultado` e expõe acesso tipado a
  `rejeitado`, `codigo`, `detalhe` etc.
- **`PoliticaJogadorAutomatico`** é a política testável dos jogadores
  automáticos do modo teste (escolha de embarcação, draft/decisões, sucessor,
  navegação); produz apenas intenções, limitada a `LIMITE_PASSOS` comandos por
  chamada, e não valida regras.
- **Projeções (`aplicacao.projecao`):** `ProjecaoTabuleiro`,
  `ProjecaoVisaoPublica`, `ProjecaoCombatePublico`, `ProjecaoVisaoPrivada`,
  `ProjecaoVisaoJogador` e `ProjecaoVisaoPreparacao` (com os helpers
  `ProjecaoVisoesComuns`/`ProjecaoAtaqueMercante`) montam visões e snapshots
  fora do domínio, com as mesmas chaves, ordem e regras de sigilo do JSON
  anterior. `Partida`, `Preparacao` e `Tabuleiro` mantêm as fachadas públicas
  (`visaoPara`, `visaoPublicaPara`, `visaoPrivadaPara`, `visaoPublicaJson`,
  `decisaoPendenteJson` etc.) e expõem pontes somente-leitura `AcessoVisao`; a
  delegação usa o SPI `dominio.projecao.ProjetorVisoes`, resolvido por
  `Projecoes` (`ServiceLoader`, implementação `ProjetorVisoesAplicacao`
  registrada em `META-INF/services`), para o domínio não depender da aplicação.
  Os JSONs de entidades (carta, rumor, missão, glória, tripulação etc.)
  permanecem no domínio.
- **Portas (`aplicacao.porta`):** `PortaPartida` (`jogadorId`, `visao`,
  `sala`, `executar(IntencaoJogo)`, `assinar(OuvintePartida)`, `close`) é o
  acesso de partida para um jogador autenticado; `OuvintePartida` recebe
  visão/sala, resultado, erro e estado de conexão; `Assinatura` é cancelável;
  `DistribuidorOuvintesPartida` entrega no `Executor` injetado;
  `AdaptadorPartidaLocal` usa o mesmo `ServicoPartida` para testes/uso
  independente (não simula autoridade de cliente); `AdaptadorPartidaRemota`
  (em `mermar-rede-adapter`) implementa `PortaPartida` sobre o protocolo. O método
  `executar` pode bloquear: não deve ser chamado na thread de UI.
- **Fluxo (`aplicacao.fluxo`):** `VisaoFluxo` é a projeção neutra da visão
  autorizada; `ContextoTelasFluxo` informa quais telas estão abertas;
  `CoordenadorFluxoJogo.avaliar` devolve `EstadoFluxoJogo` (origem, etapa,
  ação, opções, bloqueios, efeitos e `encerrada`) sem criar componentes nem
  ler JSON. `EtapaFluxo` cobre `TABULEIRO`, `SELECAO_EVENTO`,
  `RESOLUCAO_GLORIA`, `DRAFT`, `SELECAO_CAPITAES`, `COMBATE`,
  `ATAQUE_MERCANTE`, `RESUMO_INICIO_TURNO` e `ENCERRADA`; `AcaoFluxo` indica
  abrir/atualizar/manter/fechar; `EfeitoFluxo` descreve efeitos de transição;
  `MotivoBloqueio`/`OpcaoFluxo` explicam bloqueios e indisponibilidades. O
  coordenador mantém apenas as supressões observáveis do fluxo (decisão
  mercante/combate dispensada, resultado de combate mostrado, resumo
  confirmado).
- **Rota (`aplicacao.rota`):** `CoordenadorRotaMovimento` envia um trecho por
  vez, correlaciona resultados/estado por sequência (em qualquer ordem),
  interrompe em erro/timeout/desconexão ou evento de jogo e emite `EventoRota`
  (`EnviarTrecho`, `TrechoConfirmado`, `RotaConcluida`, `RotaInterrompida` com
  `FALHA`/`AVISO`). Usa `Agendador`/`Agendamento` injetados para timeout
  (`TIMEOUT_PADRAO_MS = 20_000`) e não contém temporizador Swing; a view
  sinaliza quando a animação terminou. O servidor valida cada trecho.
- **Previsões (`aplicacao.previsao`):** `Disponibilidade` (disponível ou
  bloqueado com `codigo`/`motivo`), `PrevisaoPorto` (com
  `ContextoOperacaoPorto`), `PrevisaoEstaleiro`, `PrevisaoRumor`,
  `PrevisaoMissao` e `PrevisaoCombate`. Elas reutilizam `RegrasComercioPorto`,
  `RegrasEstaleiro`, `RegrasRumor` e `Combate`, e servem para habilitar a UI e
  explicar bloqueios; a validação final é sempre do agregado.
- **`ContextoOperacaoPorto`** é um record neutro de entrada das previsões de
  porto (conexão, encerramento, jogador ativo, ações restantes, ação de porto
  aberta, aguardando, decisão pendente, em porto, porto, atividades usadas,
  compra em andamento, vendas bloqueadas, ouro, capacidade e carga) com
  derivações como `meuTurnoNoPorto()`, `espacoLivreNoPorao()` e
  `atividadeUsada(...)`. Não contém payload JSON nem tipos Swing.

### Núcleo — apresentação neutra (`mermar-core/.../apresentacao`)

- **Models:** `ModeloPartida` (visão pública, privada do próprio jogador,
  preparação, decisão pendente, aguardando e nomes), `ModeloSala`,
  `ModeloResultado`, `ModeloItemZona` (itens públicos de zona como navio, NPC,
  mercador, demanda, modificação, missão e evento), `DecisaoApresentacao`,
  `PreparacaoApresentacao`. Valores neutros: `ObjetoApresentacao`,
  `ListaApresentacao`, `TextoApresentacao`, `NumeroApresentacao`,
  `IndicadorApresentacao`, `AusenteApresentacao` e `ValorApresentacao`.
- **Eventos:** `EventoJogo` é a interface de eventos tipados emitidos por
  telas (ex.: `Mover`, `Rastrear`, `ConfirmarResumo`, `ResolverDecisao`,
  `Vender`, `Comprar`, `Estaleiro`, `Recrutar`, `Missao`, `Rumor`,
  `EscolherNavio`, `EscolherCapitaoDraft`, `EscolherEvento`, `PagarPerdao`,
  `AplicarSaque`, `Passar`, `DeclararVitoria`, `Aposentar`). Contém apenas
  dados da interação/seleção, sem protocolo, JSON do host ou agregados.
- **Controllers:** `ControladorPartida` (`CanalIntencoes`, `traduzir(EventoJogo)`/
  `despachar(EventoJogo)`, `enviarIntencao`, `assinar`, cache de
  `modeloAtual`/`salaAtual`, `atualizarVisao`, `atualizarSala`,
  `atualizarConexao`, `receberResultado`, `receberErro`, `limparCache`). Ele
  delega a tradução a `ControladorPreparacao`, `ControladorTurnoAcoes` e
  `ControladorPorto`, e notifica telas por `OuvinteTelaPartida`. `CanalIntencoes`
  é a porta pela qual o controller entrega `IntencaoJogo` ao adaptador de
  transporte; `FonteAtualizacoesPartida` expõe o modelo atual e assinaturas.
- Nenhuma classe deste pacote importa Swing, AWT, PF4J, rede ou JSON do host.

### Rede (`nexusmod-network-*` e `mermar-rede-adapter`)

A arquitetura completa está em
[arquitetura-api-rede.md](docs/arquitetura-api-rede.md); em resumo:

- **`nexusmod-network-api`** define `ProvedorRede`, `SessaoRede`,
  `OpcoesSala`/`OpcoesEntrada`, `MensagemRede` (payload textual opaco),
  `EstadoSalaRede`/`JogadorRede`, `OuvinteRede`, `AssinaturaRede` e
  `VersaoProtocolo`, sem dependências do Mermar, Swing, PF4J ou sockets.
- **`nexusmod-network-rpc`** expõe a API como capability `nexusmod.network`
  sobre `PluginRpcRequest`/`PluginRpcResponse` correlacionados, com notificações
  em `nexusmod.network.eventos`; o provedor publica `PluginCapabilityChanged`
  e o consumidor recebe `FalhaRedeException` explícita quando o provedor falta.
- **`plugin-nexusmod-network`** implementa o provedor: enquadramento binário
  4 bytes big-endian + JSON UTF-8, TCP, WebSocket/gateway, heartbeat,
  prontidão/início/reconexão genéricos e publicação zrok opcional; não conhece
  regras nem tipos do Mermar. Nesta versão suas classes e recursos são
  incorporados por shade no JAR do plugin Mermar (provedor embutido via
  `ServiceLoader`); o módulo permanece no reator para publicação futura como
  plugin independente.
- **`mermar-rede-adapter`** preserva o envelope do Mermar (`TipoMensagem`,
  `partida`, `jogador`, `sequencia`, `payload`) dentro do payload opaco.
  `ServidorPartida` mantém a autoridade (sala, `ServicoPartida`/`Partida`,
  identidade, visões autorizadas e `PoliticaJogadorAutomatico`); o cliente
  local do anfitrião usa a ponte local em processo, e convidados usam a sessão
  genérica. `AdaptadorProtocoloJson` converte documentos neutros ↔ JSON do
  host e `AdaptadorPartidaRemota` implementa `PortaPartida` sem cópia
  autoritativa, descartando envelopes de outra identidade.
- **`BarramentoRede`** continua sendo o barramento local de entrega à UI, com
  `Executor` obrigatório injetado (`ExecutorEdtSwing` no plugin); não é o
  transporte entre computadores.
- O `EventBus` do host é local entre plugins da mesma instância; mensagens
  entre computadores trafegam pelo provedor (TCP/WebSocket).

### Plugin (`plugin-mermar`)

- **Integração PF4J:** `MermarPlugin` carrega `CatalogoXml.carregar()`, cria
  `MermarEstadoJogo` e é registrado por `plugin.properties`/`META-INF`
  com os providers `MermarTemaProvider`, `MermarSettingsContributor`,
  `MermarTelaProvider` e `MermarCabecalhoProvider`.
- **`MermarEstadoJogo`** mantém o estado no escopo do plugin (catálogo,
  `ConfiguracaoRede`, `SessaoRede`, `ControladorPartida`, `ControladorSala`,
  assinatura de estado e `Notificador`), sem estado de rede estático;
  `MermarTelaController`, `MermarAcoesController`, `MermarSalaController`,
  `MermarCabecalhoPanel`, `MermarCapitaesController` e
  `MermarCartasCatalogoController` são os pontos de integração do host.
- **Borda de protocolo/JSON:** `AdaptadorEventosRede` (ouvinte do
  `BarramentoRede`) valida identidade/destinatário e converte `Envelope` em
  `VisaoJogador`/`ModeloPartida`/`ModeloResultado`/`ErroJogo` para o
  `ControladorPartida`; `ControladorSala` concentra hospedar/entrar/pronto/
  iniciar/reconectar/publicar/sair e adapta `SessaoRede`/`AdaptadorPartidaRemota`
  aos models de sala. É a única região do plugin que conhece protocolo e JSON.
- **Adaptadores tecnológicos:** `ExecutorEdtSwing` (entrega do barramento na
  EDT), `AgendadorEdtSwing` (timeout da rota com `javax.swing.Timer`),
  `AdaptadorVisaoFluxo` (payload autorizado → `VisaoFluxo`),
  `AdaptadorRotaRede` (models → `EstadoRota`/`ResultadoRota`).
- **Views:** `SalaPanel`, `AcoesPanel`, `TabuleiroPanel`, menus flutuantes
  (`MenuAcoesFlutuante`, `MenuZonaFlutuante`), `ItensZona`/`DetalheItemZona`,
  `ArtesMermar`, telas de preparação/draft/comércio/estaleiro/recrutamento/
  porto/combate/ataque mercante/glória/decisões/saque/sucessão/fim, catálogos
  visuais (`CapitaesPanel`, `CartasCatalogoPanel`, `CartasJogadorPanel`,
  `InformacoesPanel`, etc.), `Notificador`, `RotulosMapa`, `TokensCarga`.
  `ItensZona` devolve `ModeloItemZona` neutro; `DetalheItemZona` mantém
  `BufferedImage`, dimensionamento e desenho na apresentação.
- **Editores de mapa:** `EditorMapaMermar`, `EditorMapaPanel`, `EditorMapaPrevia`
  e `MapaXmlEditor` continuam no plugin e leem/escrevem o mapa do catálogo do
  núcleo; `EditorIsometricoMermar`, `EditorIsometricoPanel`,
  `EditorIsometricoPrevia` e `MapaIsometricoEditor` editam o layout isométrico
  de desenvolvimento usando a API `LayoutIsometrico` do módulo de apresentação;

### Fluxo de uma interação

```text
View Swing (ou outra apresentação)
   │  emite EventoJogo / IntencaoJogo
   ▼
ControladorPartida (apresentacao neutra)
   │  traduz evento → IntencaoJogo via CanalIntencoes
   ▼
PortaPartida ──(local)  AdaptadorPartidaLocal ──▶ ServicoPartida ─┐
       │                                                           ├─▶ Partida (valida invariantes)
       └──(remota) AdaptadorPartidaRemota ─▶ ClientePartida       │
                   │ protocolo TCP (Envelope + JSON)              │
                   ▼                                              │
                 ServidorPartida ─▶ ServicoPartida ───────────────┘
                   │
                   ▼  visão/resultado autorizados por identidade
   VisaoJogador/ResultadoJogo → ModeloPartida/ModeloResultado → OuvinteTelaPartida → View
```

1. A tela emite um `EventoJogo` tipado (ou o controller decide a etapa via
   `CoordenadorFluxoJogo`); o `ControladorPartida` traduz para `IntencaoJogo`
   e envia pelo `CanalIntencoes`/`PortaPartida`.
2. O `ServicoPartida`/`Partida` (no servidor ou no adaptador local) valida
   identidade, sequência e regras; comandos repetidos retornam `duplicado=true`
   e rejeições retornam `aplicado=false`/`rejeitado`/código/mensagem.
3. A visão autorizada é convertida em `ModeloPartida` (pelo controller ou pelo
   `AdaptadorEventosRede` na borda remota) e entregue aos ouvintes da tela
   sempre no executor da apresentação (`ExecutorEdtSwing` no plugin).
4. `AdaptadorVisaoFluxo` alimenta `VisaoFluxo` para o `CoordenadorFluxoJogo`
   decidir qual etapa abrir; `AgendadorEdtSwing` agenda o timeout da rota sem
   colocar temporizador no núcleo.

### Fluxo de jogo, decisões pendentes e rota

- `CoordenadorFluxoJogo.avaliar(visao, contexto)` é chamado a cada atualização
  autorizada e devolve a etapa/ação/opções/bloqueios/efeitos. A prioridade e as
  supressões observáveis (seleção de evento, glória, draft, seleção de
  capitães, combate, ataque mercante, resumo, comércio, relatório, recrutamento,
  rumor, missão, encerramento) são responsabilidade do coordenador neutro, não
  da view.
- `CoordenadorRotaMovimento` cadencia o envio de um trecho por vez, correlaciona
  as respostas pelo número de sequência (independente da ordem de chegada do
  estado), interrompe em falha/timeout/desconexão/evento de jogo e emite
  `EventoRota` para a view concluir a animação; a animação e o desenho
  permanecem na apresentação.
- `PrevisaoPorto`/`PrevisaoEstaleiro`/`PrevisaoRumor`/`PrevisaoMissao`/
  `PrevisaoCombate` só habilitam a UI e explicam bloqueios; qualquer operação
  continua sendo revalidada pelo agregado autoritativo.

### Portas, ouvintes e privacidade

- `PortaPartida` é a única entrada de casos de uso para o cliente; ela entrega
  apenas a visão do jogador autenticado (`jogadorId`), nunca o estado completo
  do servidor. `AdaptadorPartidaRemota` descarta envelopes de outra identidade
  e o `AdaptadorPartidaLocal` expõe somente a visão do jogador informado.
- `OuvintePartida` (porta) e `OuvinteTelaPartida` (apresentação) recebem
  atualizações modeladas; `Assinatura`/`DistribuidorOuvintesPartida` garantem
  cancelamento idempotente e entrega no executor da UI. Nenhuma assinatura
  carrega dados privados de outro jogador.
- `ErroJogo`/`FalhaPortaException`/`EstadoConexao` tipam erros e ciclo de
  conexão sem vazar payload de terceiros.

### Threads e ciclo de vida

- I/O de rede, heartbeat e leitura rodam fora da EDT (threads virtuais e
  agendador do servidor/cliente); o `BarramentoRede` exige `Executor` e o plugin
  injeta `ExecutorEdtSwing`.
- O timeout da rota usa `Agendador` injetado; o plugin fornece
  `AgendadorEdtSwing`, os testes uma agenda determinística.
- `PortaPartida.executar` pode bloquear (especialmente na porta remota); ele não
  deve rodar na thread de UI. O controller e os adaptadores de borda fazem a
  ponte entre a thread de trabalho e a EDT.
- Listeners/assinaturas e timers são cancelados ao esconder/descartar telas
  (`onHide`/`onDispose`, `limparCache`, `encerrar`); `MermarEstadoJogo` não usa
  campos estáticos para estado de rede.

### Verificar as fronteiras da arquitetura

```bash
# O núcleo compila e testa isoladamente, sem host/Swing/rede
mvn -B -f mermar-core/pom.xml clean test
mvn -B -f mermar-core/pom.xml dependency:tree
jdeps --ignore-missing-deps --multi-release 25 -summary mermar-core/target/mermar-core-0.0.18.jar
# ⇒ somente java.base e java.xml; sem nexusmod-api/slf4j/Swing/PF4J/rede
grep -R "com.dsg.nexusmod.json\|javax.swing\|java.awt\|org.pf4j\|java.net\|org.slf4j" \
  mermar-core/src/main/java || echo "sem imports proibidos no núcleo"
# Camada de efeitos: somente o adapter de contexto importa Partida
grep -R "import com.dsg.nexusmod.mermar.dominio.Partida" \
  mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/efeito \
  --exclude-dir=contexto || echo "somente o adapter de contexto importa Partida"
mvn -B -pl mermar-core test -Dtest=FronteiraEfeitoTest,RegistroEfeitosTest,FronteiraDominioTest
```

### Arquitetura MVC e consumo da biblioteca

#### Consumir a biblioteca sem o plugin

O JAR do núcleo pode ser consumido como dependência Maven normal (o exemplo
`consumidor-teste/pom.xml` faz isso, sem parent do plugin):

```xml
<dependency>
  <groupId>com.dsg.nexusmod</groupId>
  <artifactId>mermar-core</artifactId>
  <version>0.0.18</version>
</dependency>
```

Fluxo mínimo de uso autorizado (os mesmos contratos usados pelo plugin):

```java
Catalogo catalogo = CatalogoXml.carregar(MinhaAplicacao.class.getClassLoader());
// ou forneça Catalogo.de(new Catalogo.Dados(...)) programaticamente
Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
        aleatoriedadeControlada); // Aleatoriedade é injetada; produção usa deProducao()
Partida partida = new Partida("P-1", List.of("J1", "J2"), preparacao,
        Dado.comSorteio(...)); // Dado também é injetado; produção usa aleatorio()
ServicoPartida servico = ServicoPartida.de(partida);

// Intenções tipadas e resultados autorizados, sem JSON do host:
ResultadoJogo escolha = servico.escolherNavio("J1", 1, TipoNavio.ESCUNA);
VisaoJogador visaoJ1 = servico.visaoPara("J1"); // visão autorizada de J1
ModeloPartida modeloJ1 = ModeloPartida.de(visaoJ1);

// Para uma porta de partida (local/remota) e um controller neutro:
PortaPartida porta = new AdaptadorPartidaLocal(servico, "J1", Runnable::run);
ControladorPartida controller = new ControladorPartida(
        intencao -> porta.executar(intencao).sequencia());
controller.atualizarVisao(visaoJ1, null);
controller.despachar(new EventoJogo.ConfirmarResumo(resumoId));
```

Para rede, use `mermar-rede-adapter` (`AdaptadorPartidaRemota` sobre `ClientePartida`
e `BarramentoRede`) implementando `PortaPartida`; o núcleo não abre sockets,
não conhece o host e não depende do adaptador de protocolo. O adaptador de
apresentação deve executar/entregar respostas fora da thread de UI quando a
porta for remota, pois `executar` pode aguardar o servidor.

#### Implementar outra apresentação sem duplicar o fluxo

1. Implemente as telas na tecnologia escolhida emitindo `EventoJogo` (ou
   `IntencaoJogo` tipada) e recebendo `ModeloPartida`/`ModeloSala`/
   `ModeloResultado`/`ErroJogo` por `OuvinteTelaPartida`.
2. Use `ControladorPartida` + um `CanalIntencoes` apontando para a
   `PortaPartida` (remota ou local). Não leia agregados nem reimplemente
   validações: o servidor/agregado valida e devolve resultado autorizado.
3. Para decidir qual tela/etapa mostrar, preencha a projeção neutra
   `VisaoFluxo` a partir do `ModeloPartida`/`VisaoJogador` e deixe
   `CoordenadorFluxoJogo` decidir etapa, ação, opções e bloqueios (resumo,
   decisão, combate, seleção, encerramento, supressões). Para
   disponibilidade/preços de porto, estaleiro, rumor, missão e combate use
   `PrevisaoPorto`, `PrevisaoEstaleiro`, `PrevisaoRumor`, `PrevisaoMissao` e
   `PrevisaoCombate`; o desenho, animação e foco de tela são da apresentação.
4. Para rota de movimento animada, injete um `Agendador` da sua tecnologia no
   `CoordenadorRotaMovimento`; para persistência/descoberta/rede, implemente
   adaptadores externos à `PortaPartida`/`BarramentoRede`.

O consumidor de referência está em `consumidor-teste/` (projeto Maven
independente, sem parent, sem `plugin-mermar`, sem `mermar-rede-adapter`, sem
`nexusmod-api` e sem PF4J). Ele carrega o catálogo do JAR do núcleo pelo
`ClassLoader`, usa `Aleatoriedade`/`Dado` determinísticos e exercita preparação,
resumo, decisão pendente, movimento, erro de regra, avanço de turno,
declaração de vitória/encerramento, vistas autorizadas de dois jogadores e o
`CoordenadorFluxoJogo`. O script reproduzível é:

```bash
# Confira antes o build da raiz (mvn -B clean verify)
./scripts/validar-consumidor-isolado.sh
# Equivalente manual: instala o JAR do núcleo no repositório local e roda o
# consumidor somente com mermar-core + JUnit (sem plugin/host)
mvn -B -q -pl mermar-core -am install -DskipTests
mvn -B -f consumidor-teste/pom.xml clean test
```

O script também imprime o classpath resolvido (somente `mermar-core-0.0.18.jar`
e JUnit, em escopo de teste) e o SHA-256 do JAR do núcleo. Este consumidor é
uma prova de reutilização da biblioteca; não é o plugin nem declara cobertura
completa das regras do jogo base.

## Editor visual do mapa (desenvolvimento)

O ajuste fino das posições de zonas e portos em
`mermar-core/src/main/resources/mermar/catalogos/mapa.xml` pode ser feito pelo editor de
desenvolvimento [`EditorMapaMermar`](plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/EditorMapaMermar.java).
Ele abre em uma **janela separada** ao executar o `main` pela IDE (ou via
`java` com o classpath do módulo) e não é exposto no menu do host. Na raiz do
repositório, o script `./editor-mapa.sh` compila o módulo e abre o editor
(aceita o caminho do `mapa.xml` como argumento opcional):

1. Selecione uma zona na lista (ex.: `Z01 — Nassau`).
2. Escolha **Posicionar zona** e clique no tabuleiro no ponto desejado; a
   prévia atualiza o marcador imediatamente.
3. Escolha **Posicionar porto** (habilitado apenas para zonas com porto) e
   clique no ponto do porto.
4. Use **Salvar mapa.xml** para gravar as coordenadas; **Recarregar** relê o
   arquivo do disco.

As coordenadas gravadas são pixels da arte `arte_tabuleiro.jpeg` (1024×1024),
nos atributos `x`, `y`, `porto-x` e `porto-y` da `<zona>` correspondente; o
restante do XML (comentários, adjacências, efeitos e demais zonas) é
preservado. Por padrão o editor procura
`mermar-core/src/main/resources/mermar/catalogos/mapa.xml` a partir do diretório atual e
do local das classes; também aceita o caminho como primeiro argumento do
`main` ou a propriedade `-Dmermar.mapa.xml=/caminho/mapa.xml`.
É uma ferramenta apenas de desenvolvimento: para o jogo usar as novas
coordenadas, recompile/copie o plugin (ou reinicie a aplicação).

## Editor visual do layout isométrico (desenvolvimento)

O ajuste fino do layout isométrico
`mermar-apresentacao-isometrica/src/main/resources/mermar/isometrico/mapa-isometrico.json`
pode ser feito pelo editor de desenvolvimento
[`EditorIsometricoMermar`](plugin-mermar/src/main/java/com/dsg/nexusmod/mermar/EditorIsometricoMermar.java)
(`MapaIsometricoEditor`, `EditorIsometricoPanel`, `EditorIsometricoPrevia`).
É uma **ferramenta apenas de desenvolvimento**, sem registro PF4J nem menu no
host; abre em uma **janela separada** (~1280×800) ao executar o `main` pela
IDE (ou via `java` com o classpath do módulo). Na raiz do repositório:

```bash
./editoriso.sh
./editoriso.sh caminho/do/mapa-isometrico.json
```

O script compila o plugin (`mvn`), resolve o classpath e executa o editor; na
primeira execução o `maven-dependency-plugin` pode precisar de rede/baixar o
plugin, assim como o `editor-mapa.sh`. O arquivo a abrir segue a precedência:
**1º argumento** > propriedade `-Dmermar.mapa.isometrico=/caminho/...` > caminho
padrão `mermar-apresentacao-isometrica/src/main/resources/mermar/isometrico/mapa-isometrico.json`
procurado a partir do diretório atual; se não existir, uma mensagem clara
(`JOptionPane`) é exibida.

**O que o editor edita (só o JSON; não regenera arte):**

- **Portos (`P01..P16`):** arrastar o porto selecionado move a âncora e
  **todos os vértices do polígono** juntos, preservando forma/tamanho e
  `zonaId`; o sprite desenhado 180×135 mundo (pivô base) também precisa caber
  na zona e no mundo. `Z17` (Mar do Caribe) não possui porto.
- **Âncora de zona (`Z01..Z17`):** move **somente** `ancora`; o polígono de
  hit e os slots de navio/NPC ficam fixos. A âncora precisa ficar dentro do
  polígono e não exatamente sobre a fronteira (evita ambiguidade em `zonaEm`).
- **Slots existentes:** até **4 slots de jogador (4 jogadores)** e **6 slots de
  NPC (4 nacionalidades + 2 piratas)** por zona (o JSON mantém as listas sem
  tipagem; a atribuição de quem ocupa cada slot é feita pelo jogo). Os handles
  podem ser reposicionados dentro da respectiva zona; não é possível
  adicionar/remover slots. Cada uma das 17 zonas também tem **1 âncora de
  mercador** (`ancoraMercador`, com fallback para `ancora`), exibida com uma
  alça Distinta em forma de bandeira e selecionável na lista como `Zona ... ·
  mercador (slot fixo)`; move-se dentro do polígono/mundo, sem exigir posição
  diferente da âncora da zona.
- **Snap opcional:** caixa **Snap grade 10** (padrão **desligado**) arredonda
  os movimentos para múltiplos de 10 unidades de mundo.
- **Câmera e seleção:** a prévia usa o mapa-base real
  (`mermar/isometrico/mapa_base_iso_2560x1440.png`, mar contínuo em aquarela
  sem ilhas/portos/quadrantes pintados — zonas são apenas polígonos de
  hit-test/hover) e a `CameraIsometrica` do tabuleiro em **fit contain do
  editor**: o fit inicial e **Ver tudo** mostram 100% do mapa e todas as
  âncoras/slots dentro do viewport (o tabuleiro/jogo continua usando o fit
  cover). **Roda do mouse** dá zoom ancorado no cursor; **arrastar o fundo**
  ou **botão direito/meio** faz pan; botões **+**, **-**, **Ver tudo** e teclas
  `+`, `-`, `0`/`Home` controlam zoom/reset para fit contain. Selecione zonas,
  portos e slots pela **lista lateral** ou clicando no mapa; selecionar um item
  fora da vista após zoom/pan recentraliza a câmera nele; o item
  selecionado/hover é destacado, o cursor e o item selecionado mostram
  coordenadas de mundo na barra de status. Arraste o item selecionado para
  movê-lo; alças fora da zona/mundo aparecem em vermelho com X e podem ser
  reposicionadas.
- **Salvar/recarregar/descartar:** **Salvar JSON** (ou `Ctrl+S`) grava;
  **Recarregar** relê o disco; **Descartar** restaura o último salvo. Em
  ambiente com interface, recarregar/descartar pedem confirmação se houver
  alterações não salvas.
- **Não move:** vértices dos polígonos de zona, arte-base ou outros campos; o
  editor não regenera ilustrações nem o mapa clássico.

**Validação, backup e gravação:** cada movimento inválido é **recusado sem
mutar o estado** com o motivo no status (o item permanece na posição anterior).
A montagem/validação usa a API pública do módulo
`LayoutIsometrico.deGeometria(...)` (17 zonas/16 portos, IDs, portos na zona,
âncoras/slots/polígonos dentro do mundo e da zona, cobertura sem
lacunas/sobreposição) — sem duplicar regras — e o salvamento revalida o texto
com `LayoutIsometrico.deJson(...)`; se inválido, o arquivo **não** é
sobrescrito e nenhum backup é criado. Quando válido, o editor grava a forma
canônica `LayoutIsometrico.paraJson()` de forma **atômica** (temporário no
mesmo diretório + move), preserva a versão anterior em
`mapa-isometrico.json.bak` (sobrescrevendo o backup anterior a cada novo
salvamento) e, **somente ao salvar o JSON fonte canônico do módulo**
(`mermar-apresentacao-isometrica/src/main/resources/mermar/isometrico/mapa-isometrico.json`),
copia em **melhor esforço** para
`mermar-apresentacao-isometrica/target/classes/mermar/isometrico/mapa-isometrico.json`
quando esse diretório de desenvolvimento existir; salvar cópias temporárias ou
outros caminhos nunca altera `target/classes` (conveniência de teste, não
substitui o rebuild/instalação do JAR).

**Rebuild necessário após salvar:** o JSON fonte em
`mermar-apresentacao-isometrica/src/main/resources/...` só chega ao jogo
depois de rebuildar o plugin e instalar o JAR no host conforme o fluxo normal
(ex.: `mvn -o -pl plugin-mermar -am package -DskipTests` ou `./mermar.sh`,
copiando/instalando o JAR no NexusMod) e reabrir a tela **Jogo**. `mvn install`
somente do módulo `mermar-apresentacao-isometrica` serve a consumidores locais,
mas **não** atualiza sozinho um JAR já instalado no host.

Testes do editor: `MapaIsometricoEditorTest`, `EditorIsometricoPreviaTest`,
`EditorIsometricoPanelTest` e `EditorIsoScriptTest` (headless, sem JFrame).

## Instalar no NexusMod (hot deploy)

O host monitora a pasta `plugins/` e instala/inicia automaticamente qualquer
`.jar` copiado para lá (hot deploy); ao remover o arquivo, o plugin é
desinstalado.

```bash
mvn clean package -DskipTests
cp plugin-mermar/target/plugin-mermar-0.0.18.jar \
   ../NexusMod/dist/target/NexusMod-app/plugins/
```

O JAR do Mermar é autocontido: incorpora `nexusmod-network-api`,
`nexusmod-network-rpc` e o provedor `plugin-nexusmod-network` (classes de
transporte, salas e recursos do zrok) até o provedor ser publicado como plugin
independente no catálogo. O Mermar não declara `plugin.dependencies`; o
provedor embutido é localizado via `ServiceLoader` no classloader do plugin.
Quando o provedor for distribuído separadamente, ele poderá ser removido do
shade e consumido por RPC (`nexusmod.network`) como no `plugin-oauth`.
`./mermar.sh` já copia apenas `plugin-mermar-*.jar`.

- Para buildar o plugin, instalar somente ele no host e iniciar o NexusMod:
  `./mermar.sh` (usa o repositório `../NexusMod` por padrão; defina
  `NEXUSMOD_HOME` se o host estiver em outro caminho).
- Para iniciar a aplicação montada: `cd ../NexusMod/dist && ./executar.sh`.
- Também é possível rodar o host e copiar o `.jar` com a aplicação aberta: o
  monitor instala e inicia o plugin sem reiniciar o NexusMod (comportamento
  verificado na fase 14).
- No AppImage, a pasta de plugins do usuário fica em
  `~/.local/share/nexusmod/plugins` (ou `${XDG_DATA_HOME}/nexusmod/plugins`);
  remova o `.jar` de lá para desinstalar.
- Descritor embutido em `plugin.properties` (`plugin.id=mermar`,
  `plugin.class=com.dsg.nexusmod.mermar.MermarPlugin`).

## Publicação (GitHub Pages)

O workflow `.github/workflows/publicar-pages.yml` é disparado por tags `v*`:
valida `plugin.version` contra a tag, compila o plugin, gera o site com
`scripts/gerar-site.py` (`index.html`, `plugin.xml`, `SHA256SUMS.txt` e
`releases/mermar-<versao>.jar`) e publica no GitHub Pages. A página fica em
`https://girotodenis.github.io/plugin-mermar/`.

```bash
mvn clean package -DskipTests
python3 scripts/gerar-site.py --jar plugin-mermar/target/plugin-mermar-0.0.18.jar \
  --properties plugin-mermar/target/classes/plugin.properties --output site
git tag v0.0.18
git push origin main v0.0.18
```

O plugin está cadastrado no catálogo central (`plugins.xml` em
`girotodenis.github.io`) com `id=mermar` e a URL acima. Novas versões exigem
apenas a tag com a mesma versão de `pom.xml` (`plugin.version`); o catálogo
central não precisa ser alterado.

## Iniciar e conectar em rede

1. Abra o NexusMod e use o grupo **Mermar** no menu lateral: **Sala em rede**
   para criar/entrar em uma sala, **Jogo** para o tabuleiro e as ações
   da partida, **Demanda** (logo abaixo de **Jogo**) para ver as zonas e a
   demanda vigente de cada porto e **Capitães** para consultar os cartões de
   todos os capitães do catálogo; **Eventos**, **Glória**, **Carga**,
   **Missões**, **Rumores** e **Barcos** abrem os catálogos visuais de cartas e
   embarcações.
2. **Anfitrião** (na tela **Sala em rede**): informe o nome da sala, o nome do
   anfitrião, a porta (padrão `45213`) e, opcionalmente, uma **senha da sala**,
   e clique em **Criar sala e aguardar**. A tela exibe os endereços IPv4 locais
   e a porta a compartilhar. Para jogar pela internet, use **Publicar para
   internet** (veja a seção abaixo).
3. **Convidados** (na tela **Sala em rede**): informe o IP/endereço do
   anfitrião, a porta, o nome e, se a sala exigir, a senha; clique em **Entrar
   na sala**. Também é possível usar **Colar convite** com o texto enviado pelo
   anfitrião (endereço `host:porta` e senha opcional preenchidos
   automaticamente).
4. Cada participante clica em **Estou pronto**; o anfitrião inicia com
   **Iniciar partida** (somente com todos prontos, conectados e dentro do
   intervalo configurado). Ao ficar pronto como convidado ou ao iniciar a
   partida como anfitrião, a aplicação redireciona automaticamente para a tela
   **Jogo**.
5. Nas configurações globais do NexusMod, **Seleção manual de capitães** ativa
   a distribuição em lotes. **Card Drafting / Pick and Pass** ativa o draft
   apenas quando a seleção manual também está ligada; caso contrário, o modo
   de capitães sorteados é mantido. O draft pode ser combinado com o jogador
   automático do modo teste.
6. Na preparação em lote com draft ativo, a tela substitui o tabuleiro por
   **Card Drafting / Pick and Pass**: cada jogador escolhe uma carta da mão,
   confirma e aguarda os demais. Os capitães restantes passam no sentido
   indicado e o sentido alterna nas próximas rodadas. Quando sobra uma carta,
   ela entra automaticamente na reserva. Ao terminar, o lote reservado de cada
   jogador é usado na seleção inicial e nas sucessões futuras.
7. Na preparação, cada jogador escolhe **Escuna** ou **Caravela** em segredo
   diretamente no card **Sua embarcação** (tela **Jogo**) pelos botões-token das
   embarcações; depois da escolha os botões somem e o card mostra a embarcação
   registrada aguardando a revelação. Com todas as escolhas, capitães, navios,
   posições e o primeiro jogador são revelados. A tela **Jogo** mostra o
   painel de ações integrado com largura fixa de 600 px à direita e o
   tabuleiro flexível à esquerda, que absorve o espaço extra da janela —
   com as abas **Jogador** (cartões **Seu capitão**, **Sua embarcação** e
   **Zona atual**, além das abas **Turno**, **Porto**, **Decisão** e **Saque**
   acessíveis pelo botão **Abrir ações da partida**, abertas automaticamente
   quando há decisão ou saque pendente), **Partida** (indicadores, mesa,
   testes de perícia, histórico público e mensagens privadas em cartões).
   Telas dedicadas substituem somente o conteúdo da área do mapa; o painel de
   ações continua visível durante toda a partida;
   **Demanda** (zonas do mapa com o porto e a demanda vigente de cada uma) e
   **Ajuda** (o que fazer agora e a regra do contexto atual).
6. Use **Reconectar** (na tela **Sala em rede**) para retomar a conexão
   com a mesma identidade/token enquanto a aplicação e o anfitrião estiverem
   ativos.
7. **Modo teste local:** nas configurações globais do Mermar, informe de **0 a
   4** em **Quantidade de jogadores automáticos para teste** antes de criar a
   sala. O padrão é **0**, que desativa o modo teste. Cada jogador automático
   entra conectado e pronto, escolhe cartas no draft e **Escuna** na preparação,
   navega aleatoriamente, atraca e desatraca quando permitido, evitando zonas
   marítimas com NPCs piratas. Em combate, tenta fugir quando a regra permite;
   nas demais decisões, escolhe a primeira opção legal. Se não puder se mover,
   passa a vez. A soma de
   jogadores automáticos e anfitrião deve respeitar o limite da sala. A antiga
   opção booleana não é migrada: configure a quantidade desejada. Com o modo
   teste ativo e a opção **Seleção manual de capitães** ligada, os eventos
   deixam de ser sorteados: ao iniciar cada rodada o anfitrião escolhe a carta
   de evento em uma tela de seleção que lista apenas os eventos ainda não
   utilizados; com a seleção manual de capitães desligada, o evento continua
   sendo sorteado normalmente. Também ficam disponíveis, nas abas **Cartas
   de glória**, **Missão** e **Rumor** do card **A bordo**, controles para
   adicionar uma carta desses tipos ao inventário do jogador. Na aba **Carga**,
   é possível adicionar ouro e cartas de carga disponíveis no baralho ou
   descarte, respeitando a capacidade do navio.

Observações de operação:

- No início de cada rodada a mesa compra uma carta de evento e, ao iniciar a
  rodada seguinte, compra outra. Os efeitos estruturados das cartas de evento
  são aplicados respeitando o momento indicado (imediato, durante turnos ou
  fim da rodada); as ativações de NPC e entradas de NPC também são aplicadas.
- Falhas de conexão e recusas do servidor (sala cheia, partida já iniciada,
  jogador fora do turno etc.) são exibidas sem afirmar sucesso.
- O intervalo de participantes padrão é **2–5** e permanece **provisório**
  (`mermar.sala.intervaloConfirmado=false`); ajuste em
  `mermar-rede-adapter/src/main/resources/mermar/rede.properties` antes de empacotar.
  A tela sinaliza que o intervalo não foi confirmado.
- Não há descoberta automática de sala: o IP/porta são informados manualmente.
- Se a porta estiver bloqueada, libere TCP `45213` no firewall do anfitrião ou
  configure outra porta nas duas pontas.

### Jogar pela internet

O anfitrião pode expor a sala sem abrir porta no roteador usando o binário
`zrok2` v2.0.12 embutido no plugin (Linux x86_64, extraído para
`$XDG_CACHE_HOME/nexusmod-network/zrok/v2.0.12/zrok2` ou
`~/.cache/nexusmod-network/zrok/v2.0.12/zrok2`, com fallback para `~/.local/share/...` e
depois para o diretório temporário). O zrok exige uma conta gratuita
habilitada uma única vez por usuário; o ambiente fica em
`~/.zrok2/environment.json`.

1. Crie a sala (com ou sem senha) na tela **Sala em rede**.
2. Clique em **Publicar para internet**. Na primeira vez o plugin pede o token
   da conta gratuita em <https://zrok.io> e executa
   `zrok2 enable --headless <token>`; depois disso o ambiente já permanece
   habilitado (o token também pode ser fixado em `NEXUSMOD_NETWORK_ZROK_TOKEN` ou em
   `nexusmod.network.zrok.token` no provedor). O plugin sobe um gateway WebSocket local
   apontando para o servidor TCP da partida e executa
   `zrok2 share public http://127.0.0.1:<gateway> --headless`, exibindo a URL
   pública (`https://<nome>.shares.zrok.io`) no campo somente leitura.
3. Clique em **Copiar convite** e envie o texto aos convidados; eles clicam em
   **Colar convite** e depois em **Entrar na sala** (ou colam a URL diretamente
   no campo de endereço). O convidado conecta por WebSocket/WSS à URL pública,
   sem instalar zrok, sem conta e sem abrir porta.
4. Mantenha o app e a publicação ativos durante toda a partida. Use **Parar
   publicação** ou **Sair da sala** para encerrar o túnel; ao sair da sala ou
   fechar o plugin o processo do `zrok2` e o gateway WebSocket são encerrados.

Avisos e limitações da publicação:

- O serviço público `zrok.io` é de terceiros, sem SLA; a URL pública muda a
  cada publicação e o túnel só funciona enquanto o processo estiver ativo. O
  binário e a licença Apache 2.0 estão em
  `plugin-nexusmod-network/src/main/resources-bin/nexusmod-network/zrok/v2.0.12/` (veja também
  `THIRD-PARTY-NOTICES.md` e `scripts/atualizar-zrok.sh`).
- O tráfego do convidado até o zrok e do anfitrião até o zrok é cifrado pelo
  zrok (HTTPS/WSS); entre o gateway local e o servidor da partida o tráfego é
  loopback `127.0.0.1`. A senha da sala continua sendo proteção básica contra
  acesso casual de quem tiver a URL.
- Todos os jogadores devem usar a mesma versão do plugin; os timeouts de rede
  passaram a ser `timeoutConexaoMs=10000`, `intervaloHeartbeatMs=3000` e
  `timeoutInatividadeMs=15000` (o menor timeout entre os lados vence).
- Se o túnel cair e for republicado com outra URL, um convidado ainda
  conectado pode não conseguir reconectar com a mesma identidade; pare e
  republique antes de iniciar a partida.
- A senha de sala é verificada apenas na entrada de novos jogadores; a
  reconexão usa a identidade/token já salvos.
- Configuração do provedor em
  `plugin-nexusmod-network/src/main/resources/nexusmod-network/rede.properties`
  (`nexusmod.network.publicacao.habilitada`, `nexusmod.network.publicacao.timeoutMs`,
  `nexusmod.network.zrok.token`, `nexusmod.network.zrok.binario`). `habilitada=false`
  esconde o botão; o token também pode vir da variável
  `NEXUSMOD_NETWORK_ZROK_TOKEN`. Os timeouts de heartbeat do provedor usam
  `nexusmod.network.timeoutConexaoMs`, `nexusmod.network.intervaloHeartbeatMs`
  e `nexusmod.network.timeoutInatividadeMs`.

### Configurações do Mermar

As configurações globais do plugin ficam em **Configurações → Mermar** no
NexusMod (seção `mermar`):

- `preparacao.capitaesPorLote` (booleano, padrão `true`): seleção manual de
  capitães em lotes; quando ativa, também habilita a escolha manual do evento
  da rodada no modo teste;
- `preparacao.cardDrafting` (booleano, padrão `false`): Card Drafting / Pick
  and Pass quando a seleção manual também está ativa;
- `rede.quantidadeJogadoresTeste` (texto, padrão `0`): quantidade de jogadores
  automáticos para teste (0 a 4; 0 desativa);
- `partida.metaGloria` (texto, padrão `10`): quantidade de glórias para
  finalizar o jogo;
- `partida.rebaralharEventos` (booleano, padrão `false`): rebaralhar eventos;
- `dados.rolagemAnimacao` (booleano, padrão `true`): animação de rolagem de
  dados;
- `visualizacao.mapa2D` (booleano, padrão `false`, rótulo
  **Mapa 2D (somente modo teste)**): o tabuleiro isométrico é sempre o padrão
  da tela **Jogo**; o mapa 2D (tabuleiro clássico) só é usado quando esta
  opção está marcada **e** o modo teste está ativo (jogadores automáticos de
  teste configurados em `rede.quantidadeJogadoresTeste`). Fora do modo teste a
  opção é ignorada e a tela usa o tabuleiro isométrico. Se o layout/arte
  isométrica falhar, a tela cai no tabuleiro clássico automaticamente sem
  alterar a chave.
- `visualizacao.barraAcoesJogador` (booleano, padrão `true`, rótulo
  **Barra de ações do jogador**): exibe a barra de ações no rodapé do mapa
  (clássico e isométrico) e, enquanto ativa, impede o menu flutuante de ações
  de aparecer ao clicar no próprio navio ou ao iniciar a vez do jogador. Para
  desativar a barra e voltar a usar o menu flutuante, desmarque a opção e
  reabra a tela **Jogo**.

## O que a tela atual faz (e o que não faz)

O plugin Mermar possui nove telas no grupo `Mermar`:

- **Sala em rede** (`mermar.sala`): criação/entrada de sala (senha
  opcional), publicação na internet via zrok público (URL WebSocket) com convite
  copiável/colável,
  lista de participantes, prontidão, validação de início, reconexão, saída e
  resumo público/privado da preparação. A escolha secreta de embarcação não
  fica mais nesta tela, e a sessão de rede continua ativa ao alternar para
  **Jogo**;
- **Capitães** (`mermar.capitaes`): cartões de todos os capitães do catálogo
  (retrato, nome, nacionalidade, porto de origem, perícias e habilidade
  especial). Quando há partida ativa, os cartões dos capitães em jogo aparecem
  primeiro e mostram o nome do jogador; os demais ficam esmaecidos. Na
  preparação secreta, só o capitão do próprio jogador é destacado;
- **Eventos** (`mermar.eventos`), **Glória** (`mermar.gloria`), **Carga**
  (`mermar.carga`), **Missões** (`mermar.missoes`), **Rumores**
  (`mermar.rumores`) e **Barcos** (`mermar.barcos`): catálogos visuais em
  cartões ilustrados de tamanho fixo (290×480 px) distribuídos em quantas
  colunas couberem na largura da tela (3 ou 4 cartões por linha em janelas
  usuais), no layout de referência
  `docs/plano-plugin-mermar/arte/cartas.png`, com ilustração no topo, medalhão
  da família, moldura dourada e pergaminho com o texto; abaixo ficam os
  destaques numéricos e os atributos estruturados do catálogo (por exemplo
  efeito, momento, ativações, NPC e perícias em **Eventos**; especialista,
  local e janelas em **Glória**; local, conclusão, perícia e recompensa em
  **Missões**; local, ação, perícia e opções em **Rumores**; mercadoria, saque,
  fuga e impactos em **Carga**; rigidez, carga, tripulação, canhões, manobra e
  preços em **Barcos**). O texto é exibido sem o prefixo técnico `[placeholder]`
  e as pendências de conferência aparecem no tooltip do cartão quando presentes;
- **Jogo** (`mermar.jogo`):
  - tabuleiro Java2D sobre a arte `mermar/arte/arte_tabuleiro.jpeg`, com as 17
    zonas e 16 portos do mapa conferido (`mapa.xml`), nomes das zonas, adjacências
    desenhadas pelos vizinhos, posições públicas, demandas/modificações viradas
    para baixo (a ficha de demanda reposta após venda em demanda entra sempre
    virada para cima, pública), navios desenhados com sprites recortados de
    `mermar/arte/barcos.jpeg` (cor do jogador × tipo do navio), portos com
    ícones recortados de `mermar/arte/porto.jpeg` (175×90 px) conforme a nacionalidade
    (Espanha, Inglaterra, França ou Holanda; nacionalidade desconhecida mantém
    o anel de reserva), NPCs com sprites recortados de
    `mermar/arte/arte_npc.jpeg` (nação naval ou pirata × embarcação) e um
    rótulo curto por NPC; os navios de jogadores e os NPCs são distribuídos por
    zona e uma passagem de separação impede que qualquer sprite de barco
    sobreponha outro (inclusive entre jogadores e NPCs); quando a célula de arte não é mapeável ou a folha
    está ausente, o NPC usa o sprite/reserva de embarcação como fallback;
    posição
    (`x`, `y`, `porto-x`, `porto-y`) e transparência da bola com o nome da zona
    (`transparencia` por zona e `transparencia-padrao` na raiz) são
    configuráveis no `mapa.xml`;
  - **view isométrica (padrão da tela Jogo):** a tela **Jogo** constrói a view
    isométrica 2.5D do módulo `mermar-apresentacao-isometrica`. O mapa 2D
    (tabuleiro clássico) só é usado no modo teste, com a chave booleana
    `visualizacao.mapa2D` marcada como `true` nas configurações globais do
    Mermar e ao menos um jogador automático de teste configurado em
    `rede.quantidadeJogadoresTeste`. As artes reais ficam em
    `plugin-mermar/src/main/resources/mermar/isometrico/`: mapa-base
    `mapa_base_iso_2560x1440.png` (2560×1440, estilo 2D com mar em aquarela
    contínuo e contraste; sem portos, poços, elipses, quadrantes ou ilhas
    pintados — zonas e portos vêm do `mapa.xml`/layout na disposição do mapa
    clássico), portos
    `portos/porto_<nacao>_iso.png` (Inglaterra, Espanha, França e Holanda),
    sprites NPC/pirata/naval em `sprites/npc/`, kit Corsários em
    `sprites/corsarios/` e artes dos mercantes em `mermar/isometrico/mercantes/`
    (`ship_mercante_<nacao>_SW.png` 256×256, pivô 128,240, padding 16, para
    Espanha/Inglaterra/França/Holanda; `naufragio_SW.png` 256×256, pivô
    128,240; `carga_flutuante.png` 224×224, pivô 112,208; nomes originais do
    Artista mantidos e todas RGBA; revisão final com faixa lateral do casco
    branca/marfim e bandeira nacional também na vela principal). O anel vermelho `#C62828` é desenhado em
    Java2D no painel (os sprites não contêm anel/sombra/texto).
    Após **Rastrear** e escolher deixar o mercador partir, o mercador revelado
    aparece na zona com bandeira e **anel vermelho único** (`#C62828`, somente
    contorno com interior transparente/mar visível e sem sombra preenchida) sem
    rótulo adicional, sem sobrepor portos ou outros barcos; o **barco do
    mercador é 40% menor** que um navio comum (fator 0,6 no sprite, sombra,
    anel e colisão), enquanto naufrágio e caixas de carga mantêm o tamanho
    atual. Após o ataque
    mercante: sucesso → cena de **naufrágio**; fuga (`mercadorEscapou`) →
    **caixas de carga**; local destruído → **nenhuma cena**. As cenas ficam
    visíveis em R e R+1 e são expurgadas no início de R+2 (criadas em R,
    `rodadaExpiracao = R+2`), lidas de `mercadoresPorZona` + `desfechosMercador`.
    O tabuleiro clássico (`TabuleiroPanel`) permanece como fallback e **não**
    desenha mercador nem cenas (o estado continua no domínio/visão pública).
    O mar usa tratamento de contraste próprio e cada
    barco recebe sombra/halo e um anel colorido: Jogador 1 vermelho, Jogador 2
    verde, Jogador 3 amarelo e Jogador 4 azul (paleta existente); NPC pirata
    preto e NPC não pirata branco. Durante o deslocamento cada barco (jogador e
    NPC) é desenhado virado para o lado para onde está indo (sprites de 8
    direções) e, ao parar em alto-mar, mantém o último rumo; o navio atracado
    fica virado para a esquerda. Barcos nunca se sobrepõem a outros barcos nem a
    portos alheios: em
    porto ficam atracados 40% menores, com o anel colorido encostado na arte do
    porto; em zona passam por separação determinística, a pintura ordena por
    profundidade (base Y) e a animação também respeita a separação. Controles de
    câmera: o fit é **cover** — o mapa cobre toda a tela sem faixas vazias,
    podendo cortar temporariamente as bordas; use pan/arrastar ou as setas para
    alcançá-las. A roda do mouse dá zoom ancorado no cursor; arrastar faz pan;
    os botões `+`, `-` e `fit` ficam
    no canto do painel e os atalhos `+`/`-` dão zoom, `0`/`Home` resetam no fit
    e as setas fazem pan; o zoom varia de `fitZoom` a `4 × fitZoom`, o pan é
    limitado às bordas do mapa (no fit o mapa cobre o viewport e o pan permite
    alcançar as bordas). Os mesmos menus flutuantes (ações do navio e da zona)
    são desenhados em overlay e ancorados pelas âncoras de tela do painel
    isométrico; com um menu aberto, clique/hover/roda são consumidos pelo
    overlay (a roda rola o menu de zona e não dá zoom; clique fora fecha o menu
    sem agir no tabuleiro) e o hit-test prioriza navio/NPC > porto > zona; no
    navio do jogador, clicar em qualquer ponto do anel colorido (não apenas no
    casco) abre o menu flutuante do jogador. A
    chave é lida na construção da
    tela (reabra **Jogo** após alterar). Se o layout ou a arte-base faltarem, ou
    se a inicialização/pintura do painel isométrico lançar exceção, o plugin
    registra o erro com stack trace e usa automaticamente o tabuleiro clássico
    naquela tela/sessão, sem alterar a configuração;
  - **barra de ações do jogador no rodapé do mapa:** ligada por padrão pela
    configuração global `visualizacao.barraAcoesJogador`, está disponível no
    tabuleiro clássico e no isométrico quando o jogador possui navio, reúne em
    uma barra
    horizontal Mover, Atracar/Desatracar, Porto, Rastrear, Missão, Rumor
    (conforme o contexto), Declarar vitória (quando elegível) e Passar a vez,
    com o estado desabilitado indicado visualmente. Os submenus de **Porto**,
    **Missão**, **Rumor**, **Rastrear** e da decisão pendente só aparecem ao
    clicar na ação correspondente (o hover apenas destaca o item, sem abrir
    submenu); clicar novamente na ação fecha o submenu. A ação **Mover** entra
    em modo de seleção: todas as zonas adjacentes alcançáveis ficam destacadas
    no mapa, clicar em uma delas conclui o movimento (enviando a rota curta) e
    clicar em qualquer ação da barra cancela o modo sem executar ação alguma.
    No isométrico a barra ocupa o rodapé à esquerda dos botões de câmera; nos
    dois tabuleiros um submenu aberto intercepta clique/hover como os demais
    menus. Enquanto a barra está ativa, o menu flutuante de ações do jogador
    não aparece ao clicar no próprio navio nem automaticamente ao iniciar a
    vez (e a abertura explícita pelo painel lateral retorna indisponível);
    desmarcando a chave, a barra é ocultada e o menu flutuante volta a
    funcionar como antes;
  - **menu flutuante de ações do jogador** sobre o tabuleiro (usado quando a
    barra de ações do rodapé está desativada): clicar no próprio navio abre
    Mover, Atracar/Desatracar, Rastrear, Porto e Passar a vez, além de
    **Declarar vitória** quando o jogador é elegível e é a sua vez (ação livre,
    que não consome ações e aparece mesmo com 0 ações restantes; a condição é
    partida ativa, preparação revelada, ser a vez do jogador, sem decisão nem
    sucessão pendente, ainda não ter declarado e glória pública + pontos
    secretos >= meta). O botão **Declarar vitória** da aba Turno continua como
    alternativa de acessibilidade, habilitado pela mesma condição. A partida
    encerra ao fim da rodada em que houve ao menos uma declaração, com
    desempate por glória pública, depois ouro enterrado e, persistindo,
    vencedores conjuntos; a tela final detalha apenas o(s) vencedor(es). Quando
    o turno passa para o jogador, o próprio navio é selecionado
    automaticamente e o menu abre como se tivesse sido clicado (atualizações do
    mesmo turno não reabrem o menu que o jogador fechou); pairar
    em **Mover** lista as zonas marítimas adjacentes e, sobre cada destino,
    as próximas zonas em submenus, até o limite de ações restantes e três
    trechos. Clicar em um destino confirma a zona e o custo total antes de
    mover (sem confirmação no modo teste). O navio é animado trecho a trecho;
    se houver uma interrupção, como combate, para na zona alcançada e apenas
    as ações dos trechos executados são consumidas. Pairar em
    **Porto** lista **Vender
    mercadoria**, **Comprar mercadoria**, **Visitar o estaleiro**,
    **Recrutar**, **Obter um rumor**, **Reivindicar missão** e **Enterrar
    ouro** (que abre a tela dedicada de Enterrar Tesouro). Pairar em
    **Rastrear** expande os alvos válidos da mesma zona
    agrupados em **Outro Jogador** (somente quem está no mar, nunca atracado),
    **NPC** e **Mercador** (ficha de mercador presente na zona); clicar em um
    alvo envia `RASTREAR` com o campo `alvo`, consome uma ação e, em caso de
    sucesso com mercador, abre a tela de ataque mercante. Com o navio atracado
    no porto, **Rastrear** (menu flutuante e aba Turno) fica desabilitado com a
    indicação **Indisponível enquanto atracado no porto**, e o servidor também
    recusa o comando `RASTREAR` fora do mar. Alvos já rastreados
    neste turno (segundo `turno.alvosRastreados` da visão pública) aparecem
    desabilitados com o motivo **Já rastreado neste turno**; sem alvos ou com
    todos bloqueados, **Rastrear** fica desabilitado explicando o motivo em
    dica. Se o submenu expandido ficar sem o mouse, ele recolhe após um pequeno
    atraso para não fechar em movimentos diagonais. Quando há uma **decisão
    pendente** para o próprio jogador (por exemplo, a declaração de combate
    naval aberta por um rastreio bem-sucedido contra outro jogador), o menu
    abre/foca o item **DECISÃO PENDENTE** com as opções legais no submenu
    (`RESOLVER_DECISAO` com `decisaoId` e `opcao`), mantendo as demais ações
    desabilitadas; quando a decisão é de outro jogador, o menu apenas aguarda
    desabilitado. Para decisões de **combate naval** (`COMBATE_*`) a tela
    dedicada de combate abre automaticamente para os dois participantes (ver
    abaixo); o item do menu e a aba **Decisão** do painel integrado continuam
    como alternativa (inclusive para escolher dados específicos). A ação de
    ancoragem muda
    conforme o contexto: com o barco no porto mostra **Desatracar** (volta ao
    mar da própria zona) e, no mar, mostra **Atracar** (entra no porto da zona
    atual, quando houver). Os submenus ficam encostados ao menu (sem vão que
    feche o submenu ao mover o mouse). Atracar/Desatracar e Passar a vez
    enviam o comando direto. **Passar a vez** só fica habilitado depois de usar
    todas as 3 ações do turno (0 restantes), exceto no modo teste, em que fica
    sempre disponível. Com a sessão de Aportar aberta (ação de porto iniciada),
    com 0 ações restantes o menu e o painel mantêm **Porto** e **Passar a vez**
    habilitados para concluir as atividades gratuitas de porto e encerrar o
    turno; Mover, Atracar/Desatracar e Rastrear continuam exigindo ações.
    O item **OBTER UM RUMOR** do submenu **Porto** abre a **tela dedicada de
    Obter Rumor** (taverna do porto), que envia o comando `OBTER` e mostra o
    custo pago e o teste de Influência com os dados (`[face] (N Sucessos)`).
    Em sucesso sem rumor anterior, a tela exibe a carta do novo rumor sacado
    do deck (`cartas_rumor.jpeg`, requisito e ganho) e aguarda confirmação para
    voltar ao mapa; em falha, informa que nenhum rumor foi obtido. Quando o
    jogador já possui o limite de rumores, o servidor abre a decisão
    `RUMOR_ESCOLHA_*` e a tela mostra lado a lado **Rumor Atual (Tabuleiro do
    Jogador)** e **Novo Rumor (Sacado do Deck)**, com os botões **MANTER RUMOR
    ATUAL** e **TROCAR PELO NOVO RUMOR** (enviam `RESOLVER_DECISAO`), nota de
    que o rumor rejeitado volta ao Deck de Rumores e rodapé **CONFIRMAR
    DECISÃO & VOLTAR AO MAPA**. Os botões legados "Obter rumor" do painel de
    ações e da modal de porto também redirecionam para essa tela.
    Quando há rumor ativo e o navio está no local correto do rumor (atracado
    no porto do rumor `PORTO` ou no mar da zona do rumor `RASTREAR`), o menu
    oferece **RESOLVER RUMOR** no submenu **Porto** (junto de **Obter um
    rumor**) ou no submenu **Rastrear**; o item fica desabilitado com o motivo
    quando o rumor ainda não tem dados estruturados ou quando a atividade
    `INVESTIGAR_RUMOR` já foi usada neste turno. Clicar abre a **tela dedicada
    de Resolução de Rumor** no lugar do tabuleiro, em três blocos — carta do
    rumor revelada (`cartas_rumor.jpeg`, requisito, recompensa e nota de
    descarte), teste de perícia com os dados e a dificuldade, e
    veredito/desfecho com banner **RUMOR VERDADEIRO!**/**RUMOR FALSO!**, glória,
    carta de glória e destino da carta — e envia o comando de investigação
    (porto ou mar); o botão **CONFIRMAR E RETORNAR AO MAPA** (ou Esc) volta ao
    tabuleiro.
    Para a **missão ativa** do jogador (UC-09), o menu oferece **RESOLVER
    MISSÃO** no submenu **Porto** (conclusões por ação de porto) ou **RESOLVER
    MISSÃO — RASTREAR** no submenu **Rastrear** (missão com conclusão em zona
    marítima), sempre que a carta existe e o tipo de conclusão casa com o
    submenu; o item fica desabilitado com o motivo quando o porto/zona não
    confere, a atividade `MISSAO` já foi usada no turno, faltam postos
    comerciais ou a missão ainda não tem dados estruturados. Clicar abre a **tela dedicada
    de Resolução de Missão** no lugar do tabuleiro, em três blocos — carta de
    missão ativa (`cartas_missao.jpeg`, requisito, recompensas, objetivo e
    selo **MISSÃO ATIVA**), teste de perícia com os dados (ou duas fileiras
    Rastrear/Influência na sequência de testes) e veredito/desfecho com banner
    **MISSÃO CONCLUÍDA!**/**MISSÃO NÃO CONCLUÍDA!**, ouro, glória, carta de
    glória, recompensa de nação, cargas/rumor e destino da carta — enviando o
    comando `CONCLUIR` (porto) ou `RASTREAR` (mar) e comandando o retorno pelo
    botão **REIVINDICAR RECOMPENSAS & VOLTAR AO MAPA** (ou Esc), que apenas
    fecha o relatório sem reenviar o comando. O combo legado de missão na
    modal/painel de porto oferece apenas **REIVINDICAR**; a conclusão de
    missão acontece pela tela dedicada. A falha de conclusão continua
    descartando a carta, salvo quando a própria carta declara o metadado
    `mantem-em-falha=true`, caso em que a missão permanece reivindicada no
    Tabuleiro do Jogador.
    **Comprar mercadoria** e **Vender mercadoria** abrem **telas dedicadas**
    no lugar do tabuleiro, com cabeçalho do capitão/demanda/ouro/porão/ações,
    cartões de mercadoria com token e controles de quantidade, porão/resumo e
    os botões **CONFIRMAR COMPRA**/**CONFIRMAR VENDA** e **VOLTAR AO PORTO**;
    a compra consulta a oferta secreta ao abrir e agrupa as cartas por
    mercadoria, e a venda destaca as mercadorias em demanda local. Confirmar a
    operação aplicada ou cancelar (botão ou Esc) volta ao tabuleiro.
    **Enterrar ouro** abre a **tela dedicada de Enterrar Tesouro** no lugar do
    tabuleiro, com o baú e o seletor de quantia (botões −/+, campo editável,
    atalhos **COMPLETAR +1 GLÓRIA** e **DEPOSITAR TODO O OURO**), o mapa do
    esconderijo com o progresso das 5 marcas de 10 Ouro enterrado, o aviso de
    que o ouro enterrado é secreto, o resumo de **PONTOS DE GLÓRIA
    GARANTIDOS** (com pendentes da quantia selecionada) e os botões **ENTERRAR
    TESOURO (1 AÇÃO)** e **SAIR DA ENSEADA**; o comando `ACAO_PORTO` com
    `atividade=ENTERRAR_OURO` só é enviado ao confirmar, e a tela mostra a taxa
    de 5 Ouro quando em St. Maarten. As demais ações de porto abrem uma
    **modal presa à janela do NexusMod** com as abas
    **Estaleiro**, **Tripulação/Missão/Rumor** e **Especialista/Ouro**, já na
    aba da atividade escolhida. Abrir a modal não envia comando: a operação só
    é enviada ao confirmar um botão dentro dela, e fechar a modal (X, Esc ou
    **Cancelar**) cancela a ação não confirmada. Quando uma decisão do
    **ataque mercante** fica pendente (encontro após rastrear a ficha de
    mercador), abre uma **tela dedicada de ataque** no lugar do tabuleiro,
    no estilo de mesa de combate: cabeçalho com capitão/força de combate, fase
    de combate e navio mercante (nacionalidade, carga, ouro esperado e fuga),
    painel **Seu plano de ataque** com dados de combate e opções legais da
    decisão atual (atacar/desistir, arma especial, operações de carga,
    nacionalidade), cena com os navios, painel **Carga estimada & recompensa**
    com cartas ocultas/reveladas e riscos, e botão principal
    **Lançar ataque / disparar** (ou a ação selecionada) com **Desistir /
    recuar**; confirmar a ação, resolver todas as decisões do ataque ou
    desistir (botão ou Esc) volta ao tabuleiro. Quando a resolução termina em
    **derrota** (mercador escapou, local destruído ou embarcação afundada), a
    tela permanece aberta no modo **relatório de derrota inline**: os controles
    de ataque e cartas ficam ocultos/desabilitados e um painel mostra o motivo,
    os danos por local (Casco, Mastros, Canhões, Carga e Tripulação, com estados
    **DESTRUÍDO**/**CRÍTICO**), as perdas (cargas, ouro não obtido,
    recompensa/hostilidade, afundamento/morte) e o estado da ficha devolvida à
    trilha. Só o botão **CONFIRMAR** fecha a tela e volta ao tabuleiro;
    Fora da vez do jogador o menu fica desabilitado;
  - **tela dedicada de combate naval:** quando um combate naval começa (por
    exemplo, após um **Rastrear** bem-sucedido contra outro jogador ou NPC, ou
    uma abordagem), a tela abre automaticamente no lugar do tabuleiro para o
    agressor, o defensor e o controlador do NPC (espectadores continuam no
    mapa). O cabeçalho pintado mostra a zona, a rodada, a fase (`DECLARACAO`,
    `GANCHOS`, `IMPACTOS` etc.) e o papel do jogador (**AGRESSOR**,
    **DEFENSOR** ou **CONTROLADOR_NPC**); a mesa traz os dois navios lado a
    lado com sprites, retrato do capitão no card, navegação e manobra junto da
    identificação/ilustração e barras de casco/velame/tripulação/canhões/carga
    atuais, além de declarações da rodada, teste de Navegação com os dados e
    resultado da última rodada; a coluna da esquerda lista as opções legais da
    decisão `COMBATE_*` (Atirar, Abordar, Fugir, puas, ganchos, habilidades,
    local do impacto, arma especial, casco reforçado), permite marcar dados
    específicos (`dados` no `RESOLVER_DECISAO`) quando a decisão aceita seleção
    e traz abaixo os botões **CONFIRMAR** e **OCULTAR / VOLTAR AO MAPA**; a
    coluna da direita mostra o feedback, os impactos aplicados e o registro
    público do combate (com códigos internos de habilidades, locais e cartas
    traduzidos para texto legível e apenas eventos do combate atual). Enquanto a
    decisão é do adversário a tela aguarda com o botão principal desabilitado
    (**AGUARDANDO <jogador>**); a visão pública do combate
    (`visaoPublica.combate`) passa a trazer `numero`, `fase`, `papel`,
    `participantes` (atributos atuais), `impactos` e `impactosPendentes`, e a
    decisão pendente expõe `tipo` (ex.: `COMBATE_DECLARACAO`). O botão
    **OCULTAR / VOLTAR AO MAPA** (ou Esc) devolve o tabuleiro sem resolver a
    decisão e a tela não reabre sozinha até surgir uma nova decisão; ao encerrar
    o combate a tela mostra o resultado (**VITÓRIA NAVAL**, **FUGA**,
    **ABORDAGEM**, **EMPATE** etc.), vencedor/perdedor/motivo e **SEU
    RESULTADO**, mantendo-se até **VOLTAR AO TABULEIRO**;
  - **resumo do turno — início da sua vez (UC-10):** quando o servidor entrega
    `visaoPrivada.resumoTurno` não lido para o jogador da vez, o cliente abre a
    **tela dedicada de Resumo do Turno** no lugar do tabuleiro, em três blocos:
    **Eventos da Mesa & Tabuleiro** (evento ativo, trocas de demanda, NPCs,
    missões reveladas/concluídas, com selo **MESA ATUALIZADA** ou **SEM
    ALTERAÇÕES**), **Ações dos Outros Jogadores** (agrupadas por capitão/nação,
    com frases públicas allowlist — nunca ids/nomes de cartas de rumor, mão ou
    mensagens privadas) e **Status da Sua Embarcação** (tipo/nome, casco,
    posição, tripulação, carga, ouro, glória, missão/rumor ativos e alertas).
    O resumo é montado no servidor em `Partida.iniciarTurno` a partir do marco
    de eventos do jogador e exposto em `visaoPrivada.resumoTurno` enquanto não
    confirmado; o botão **OK / VOLTAR AO TABULEIRO** (ou Esc) envia o comando
    livre `CONFIRMAR_RESUMO` (`{acao:"CONFIRMAR_RESUMO", resumoId}`), marca o
    resumo como lido e devolve o tabuleiro com as 3 ações intactas — confirmar
    não consome ação nem entra no histórico público, e o mesmo resumo não
    reabre no turno (RN03). Decisões pendentes têm precedência: o resumo abre
    depois que a decisão é resolvida. Vender em demanda e revelar nova missão
    passam a registrar os eventos públicos `DEMANDA_TROCADA` e
    `MISSAO_REVELADA`;
  - **menu flutuante da zona** sobre o tabuleiro: clicar em uma zona abre um
    menu com os itens públicos presentes nela — navios de jogadores, NPCs,
    ficha de mercador, token de demanda do porto, carta de modificação e carta
    de evento vigente — com nome e token, inclusive cartas/fichas viradas
    (ocultas). Pairar sobre um item abre um submenu encostado ao lado com os
    detalhes (card do capitão e dados públicos do navio, texto e atributos da
    carta, dados do NPC com o sprite de `mermar/arte/arte_npc.jpeg`): ao descer
    para o próximo item o submenu é fechado e atualizado; itens sem detalhes,
    como o token de demanda, não abrem submenu; no mapa, clicar em um NPC abre
    o mesmo menu da zona do NPC. Durante sua vez, se o navio estiver no mar e
    houver ações suficientes para alcançar a zona, **Mover para aqui** permite
    navegar até ela. Quando houver mais de uma rota, o submenu apresenta os
    trechos e o custo de cada uma, com rolagem para as demais opções. O
    movimento usa a mesma confirmação (dispensada no modo teste), animação e
    interrupção por encontros do menu do jogador, cobrando apenas os trechos
    efetivamente percorridos;
  - **painel integrado de ações** à direita do tabuleiro, com rolagem vertical
    e quatro abas superiores — **Jogador**,
    **Partida**, **Demanda** e **Ajuda** —, com cartões em fontes compactas no
    tema do estaleiro (fundo de madeira, cartões de pergaminho, títulos e
    bordas em ouro, abas em madeira/ouro e placa **AÇÕES DA PARTIDA** no topo):
    - **Seu capitão:** retrato recortado de `mermar/arte/capitaes.jpeg`,
      nome e porto de origem, **ouro disponível** e **ações restantes**
      (`x / 3`) ao lado do nome, no mesmo estilo do cabeçalho do estaleiro;
      habilidade especial, perícias (Navegação, Rastrear, Liderança e
      Influência), situação de pirataria e nações que o
      caçam com o nível de recompensa de cada uma (extraídos da trilha pública
      de recompensas), glória pública e ouro enterrado privado. Clicar na
      imagem do capitão abre o menu flutuante de ações do jogador; fora da vez
      do jogador as opções ficam desabilitadas. No menu
      **Capitães**, os cartões dos capitães em jogo também mostram o nome do
      jogador e essa situação de pirataria/recompensas;
    - **Sua embarcação:** imagem recortada de `mermar/arte/barcos.jpeg`
      conforme a cor do jogador e o tipo do navio, locais de impacto (Casco,
      Mastros, Carga, Tripulação e Canhões) com barras atuais/máximas,
      indicação de danos, **melhorias** instaladas e **armas especiais** a
      bordo, manobrabilidade e ouro a bordo; contém o cartão
      **A bordo** com abas **Carga**, **Cartas de glória**, **Missão** e
      **Rumor** (contagens e conteúdo da visão privada), exibindo cartas de
      glória, missão e rumor como **cartas pequenas**; a lista de carga exibe
      o token da mercadoria recortado de `mermar/arte/carga.jpeg` ao lado do
      nome (mercadorias sem token na folha usam um selo vetorial com iniciais, e
      cartas ainda sem mercadoria classificada usam o selo `?`).
      Durante a preparação
      pendente, o card exibe os botões-token de **Escuna** e **Caravela**
      (`ESCOLHER_NAVIO`); após escolher, os botões somem e o card mostra a
      escolha registrada até a revelação;
    - **Zona atual** (no lugar das abas de ações): card no estilo do card do
      capitão com nome da zona, posição (porto ou mar), nacionalidade,
      **habilidade da zona** (`efeitoLocal`), estado da **demanda** do porto
      (disponível/revelada, oculta virada para baixo, já usada neste turno ou
      sem demanda) e da **modificação à venda** (pública com rótulo/efeito,
      oculta virada para baixo ou ausente); clicar no nome ou no ícone da zona
      abre o menu flutuante da zona no tabuleiro;
    - botão **Abrir ações da partida** exibindo as abas **Turno**, **Porto**,
      **Decisão** e **Saque** (abertas automaticamente quando há decisão ou
      saque pendente), com **Voltar à zona**:
      - **Turno:** mover (zona/porto), rastrear alvo em lista guiada (jogadores
        no mar da zona atual, NPCs da zona e ficha de mercador local),
        investigar rumor no mar (o botão legado fica habilitado só no mar da
        zona do rumor e abre a tela de Resolução de Rumor), passar, declarar
        vitória, aposentar, usar carta de glória e enterrar ouro (o botão
        legado abre a tela dedicada de Enterrar Tesouro);
      - **Porto:** abrir ação de porto, vender cargas, consultar/comprar oferta,
        estaleiro (comprar navio, reparar, modificação e arma especial escolhida
        do catálogo/armas possuídas), recrutar, missão (reivindicar/concluir),
        obter/investigar rumor (o botão legado de investigar fica habilitado só
        no porto do rumor e abre a tela de Resolução de Rumor), especialista em
        lista guiada pelo porto atual e
        enterrar ouro (abre a tela dedicada de Enterrar Tesouro); as listas de
        venda e da oferta de compra mostram o token
        e o nome da mercadoria;
      - **Decisão:** opções legais de qualquer janela pendente (combate, reação,
        escolha de evento, rumor, especialista etc.), inclusive quando a decisão
        vem só da visão privada, com seleção de subconjunto de dados quando expõe
        `dadosSelecionaveis`;
      - **Saque:** saquear tudo, capturar navio ou ignorar espólio pendente, além
        da seleção item a item (ouro, cargas, cartas, rumor, armas, especialistas
        e captura do navio) enviada em `APLICAR_SAQUE` com `modo=SELECAO`;
  - **aba Partida** do painel integrado de ações: informações da partida em
    cartões com indicadores, mesa pública, testes de perícia, histórico
    público, mensagens privadas, decisão pendente,
    declaração de vitória e resultado/encerramento, atualizadas pela visão
    autorizada do servidor;
  - **aba Demanda** do painel integrado de ações: lista as 17 zonas do mapa
    com o porto e a demanda vigente de cada uma, atualizada pela visão pública
    da partida. Cada demanda visível é exibida com o token da mercadoria em
    tamanho grande (108 px; mercadorias sem token na folha usam um token
    circular de reserva com iniciais) e o nome da mercadoria; demandas ocultas
    mostram o token virado e as zonas sem porto ou sem partida ativa aparecem
    com o estado correspondente. Sem partida ativa, as zonas do catálogo são
    listadas com o aviso **Sem partida ativa**;
  - **aba Ajuda** do painel integrado de ações: mostra a cada momento **O que
    fazer agora** e, abaixo, a **Regra** referente ao contexto atual. Durante a
    preparação explica a escolha de capitão e embarcação (lote ou sorteio
    direto); no mapa (mar) traz movimento, atracar e desatracar; atracado lista
    as ações de porto e suas regras; com a ação de porto aberta acompanha a
    subaba selecionada (**Vender**, **Comprar**, **Estaleiro**,
    **Tripulação/Missão/Rumor** — incluindo obter e investigar rumor — e
    **Especialista/Ouro**); e nas telas dedicadas (seleção de capitães, compra,
    venda, estaleiro, recrutamento, obter/resolver rumor e missão, combate,
    ataque mercante e resumo do turno) mostra a ajuda específica daquela tela.
    Decisão pendente, saque, sucessão, partida encerrada e espera pela vez de
    outro jogador também atualizam o contexto.

Apenas os avisos de erro e os resultados de testes de perícia (sucesso ou
falha) das telas do plugin continuam aparecendo no próprio Mermar e também são
encaminhados ao sistema de notificações do NexusMod
(`NotificationService.addNotification`): erros usam `ERROR` e os resultados de
teste usam `SUCCESS` (sucesso) ou `WARN` (falha). Avisos informativos e
mensagens transitórias de andamento (`Enviando: ...` e `Rolando ...`) não
geram notificação.

O cabeçalho do Mermar organiza em quatro divisões o indicador de vez/ações,
carta de evento e rodada, cartas de missão com suas zonas e estado de guerra.
Cada divisão ocupa duas linhas (título e conteúdo); o restante fica no lado
direito da linha de conteúdo — “Ações usadas” ao lado do indicador de vez, a
rodada ao lado do evento e as missões lado a lado separadas por “|”. Em guerra, a
divisão exibe em fundo vermelho os ícones das nações em conflito, separados
por “×”; em paz, exibe “PAZ” em amarelo sobre fundo azul. Ao passar o mouse
sobre ou clicar no nome de uma carta, a prévia ilustrada da própria carta
aparece.

Quando o jogador perde a conexão de rede, o cabeçalho notifica a falha
(`ERROR`), tenta reconectar automaticamente com a identidade/token salvos e
exibe a divisão **REDE** com o estado da tentativa e o botão **Reconectar**
para nova tentativa manual; o restabelecimento gera notificação de sucesso
(`SUCCESS`) e oculta o alerta.

O plugin contribui ainda o tema **Mermar Estaleiro** (`mermar-estaleiro`,
`MermarTemaProvider` + `MermarLookAndFeel`) para o NexusMod. Ele aparece em
**Configurações → Aparência** junto dos temas nativos do FlatLaf e aplica no
shell inteiro a paleta do estaleiro — fundo de madeira escura, cartões e campos
em madeira, texto creme, destaque/bordas/abas em ouro, seleção em madeira e
tooltips em pergaminho — combinando com a tela de jogo. As cores ficam em
`MermarLookAndFeel.properties`, complementando as propriedades do
`FlatDarkLaf`.

O servidor expõe o comando `APLICAR_SAQUE` (modos `TUDO`, `CAPTURAR`,
`NENHUM` e `SELECAO`) para completar o fluxo de saque pela rede; em `SELECAO`
podem ser informados `ouro`, `cargas`, `cartas`, `rumor`, `armas`,
`especialistas` e `capturarNavio` para escolha item a item. O espólio continua
somente na visão privada do vencedor. Com o mapa conferido, os portos
`P01..P16` e as 17 zonas vêm do `mapa.xml`; os capitães usam esses portos,
permitindo movimento e porto, enquanto efeitos sem dados estruturados continuam
bloqueados e as respostas do servidor aparecem no painel de ações. Ainda faltam dados oficiais para uma partida completa fiel ao jogo
base.

## Rede, visões e consistência

- **Servidor autoritativo:** o anfitrião roda `ServidorPartida`; o cliente só
  envia intenções e recebe a visão autorizada.
- **Framing:** 4 bytes big-endian com o tamanho + envelope JSON UTF-8 usando o
  modelo `com.dsg.nexusmod.json.*` do host (sem biblioteca externa).
- **Mensagens:** `ENTRAR`, `PRONTO`, `INICIAR`, `COMANDO`,
  `RESULTADO_COMANDO`, `ESTADO_SALA`, `ESTADO_PARTIDA`, `BEM_VINDO`, `PING`,
  `PONG`, `SAIR`, `ERRO`.
- **Visões:** a visão pública é igual para todos e não contém segredos; cada
  jogador recebe apenas a própria visão privada. Tokens de reconexão não
  entram no snapshot público.
- **Heartbeat:** ping/pong periódico com detecção de inatividade
  (`intervaloHeartbeatMs=2000`, `timeoutInatividadeMs=7000` por padrão).
- **Idempotência:** cada comando tem sequência por jogador; reenviar a mesma
  sequência retorna `duplicado=true` sem aplicar o comando duas vezes.
- **Reconexão:** restaura a visão autorizada e a decisão pendente no servidor
  sem avançar nem rerrolar dados. Decisões pendentes aguardam pelo jogador;
  não há avanço automático. O `BEM_VINDO` carrega a última sequência aceita
  pelo anfitrião (`ultimaSequencia`) e o cliente realinha o contador local ao
  reconectar — o host é a fonte autoritativa da sequência; envios que falham
  não consomem sequência, evitando `FORA_DE_ORDEM` permanente após a queda.
- **Perda do anfitrião (limitação real):** o anfitrião é o servidor. Se o
  processo do anfitrião cair ou sair, os clientes detectam a desconexão e não
  conseguem reconectar; **não há migração de anfitrião nem persistência da
  partida em disco**. O comportamento foi definido como limitação, não como
  capacidade coberta.
- **Abandono (limitação real):** após o início, um jogador que sai ou cai
  permanece na sala como desconectado (o assento não é expulso, substituído
  por bot nem reiniciado). A decisão pendente e a partida aguardam; a mesma
  identidade/token pode retomar enquanto o servidor estiver ativo. Abandono
  permanente/desistência não foi decidido nem implementado.
- **Reinício da aplicação:** identidade/token e sequências ficam apenas na
  memória da sessão do cliente; não há persistência em disco.

## Conteúdo autorizado e direitos

- **Nenhum PDF, texto ou dado oficial protegido é distribuído no JAR.** Os
  recursos em `mermar-core/src/main/resources/mermar/catalogos/` estão consolidados sem
  marcação de placeholder e mantêm as quantidades oficiais citadas no manual
  (p. 2); o `Catalogo` gera itens faltantes como placeholders identificados e
  registra avisos no log.
- O tabuleiro usa como pano de fundo a arte fornecida em
  `plugin-mermar/src/main/resources/mermar/arte/arte_tabuleiro.jpeg`, alinhada às 17 zonas e
  16 portos do `mapa.xml` conferido (nomes e vizinhos de `zonas-e-vizinhos.md`);
  os retratos dos capitães são recortados de `mermar/arte/capitaes.jpeg`, as
  embarcações do tabuleiro e do cartão **Sua embarcação** de
  `mermar/arte/barcos.jpeg`, os ícones de porto de
  `mermar/arte/porto.jpeg` (por nacionalidade) e os NPCs do mapa, do menu da
  zona e do detalhe usam recortes de `mermar/arte/arte_npc.jpeg` (artes
  provisórias, com direitos de distribuição pendentes conforme o relatório de
  pendências); as demais famílias do catálogo foram consolidadas sem marcação
  de placeholder, mantendo as pendências de conferência nos metadados.
- A view isométrica empacota arte própria em
  `plugin-mermar/src/main/resources/mermar/isometrico/`: mapa-base 2560×1440
  em estilo 2D (mar em aquarela contínuo, sem portos/poços/elipses/quadrantes/
  ilhas pintados, com contraste), portos por nação, sprites NPC/pirata/naval e o
  kit Corsários das embarcações; o tabuleiro clássico continua usando as artes
  em `mermar/arte/`.
- As ilustrações de topo das telas de catálogo
  (`mermar/arte/cartas_evento.jpeg`, `cartas_gloria.jpeg`, `cartas_carga.jpeg`,
  `cartas_missao.jpeg`, `cartas_rumor.jpeg` e `cartas_barcos.jpeg`) foram
  criadas para a interface do plugin no mesmo estilo do layout de referência,
  sem copiar arte oficial do jogo base.
- Fixtures determinísticas existem somente nos módulos em `*/src/test` e são marcadas como
  conteúdo de teste (`fixture-teste-*`), sem valor de regra oficial.
- Não há licença que autorize distribuir conteúdo do jogo base; qualquer
  catálogo oficial futuro depende de conferência e autorização prévias. Ver
  [relatório de pendências de conteúdo](https://github.com/girotodenis/NexusMod/blob/main/docs/plano-plugin-mermar/relatorio-pendencias-conteudo.md).

## Testes e evidências

Além dos testes de domínio das fases 01–13, a fase 14 acrescentou:

- `rede/PartidaCompletaRedeTest` — partida completa sala → preparação →
  rodadas → resultado em sockets reais, com visões autorizadas, e encerramento
  por declaração de vitória ou por ausência de carta de evento;
- `rede/ConsistenciaRedeFase14Test` — reconexão durante turno, reação e
  combate sem duplicação nem rerrolagem, controlador de NPC desconectado,
  perda do anfitrião, comportamento de abandono, saque item a item e dados
  autorizados para seleção guiada (alvos e armas);
- `rede/JogabilidadePlaceholderRedeTest` — porto válido, abertura de ação de
  porto, consulta de compra e movimento com perfil placeholder explícito;
- `AcoesPanelTest` — habilitação por turno, comandos das abas Turno, Porto,
  Decisão e Saque, escolha de embarcação pelos botões-token no card
  **Sua embarcação**, ouro disponível/ações restantes e atalhos do menu no card
  do capitão, melhorias e armas especiais no card da embarcação, cartas
  pequenas nas abas **A bordo**, seleção guiada de alvos/armas/especialistas,
  decisão vinda da visão privada, seleção item a item do saque e card da zona
  atual (incluindo o clique no nome/ícone que abre o menu flutuante da zona);
- `MermarTemaProviderTest` — contribuição do tema `mermar-estaleiro`, carga do
  `MermarLookAndFeel` por reflexão (como o host faz) e cores principais do
  tema (madeira, ouro, pergaminho);
- `TelaCombateTest` — decisão de declaração do agressor com opções e envio de
  `RESOLVER_DECISAO`, aguardo do defensor sem poder confirmar, seleção de dados
  em `COMBATE_GANCHOS`, troca de decisão para `COMBATE_LOCAL` com rótulo do
  local, resultado encerrado com retorno ao tabuleiro, ocultar durante combate,
  registro do combate restrito ao combate atual com textos amigáveis
  (habilidades/locais/cartas) e pintura headless da tela ativa/encerrada;
- `MermarTelaControllerTest` — abertura automática da tela de combate para
  agressor e defensor (não para espectador), resultado encerrado com retorno
  ao tabuleiro sem reabrir, e ocultar sem reabrir até a próxima decisão;
- `MenuAcoesFlutuanteTest` — abertura pelo clique no próprio navio e pelos
  atalhos de ações, submenu de
  Mover com destinos legais, submenu de Porto com as sete atividades,
  submenus encostados ao menu, desabilitação fora da vez, limites do layout no
  painel e abertura da modal de porto sem envio imediato de comando;
- `PainelAcaoPortoModalTest` — abas Compra/Vender e seleção inicial por
  atividade, operação não enviada ao abrir, venda de cargas selecionadas,
  consulta de oferta seguida de compra, desabilitação fora da vez e feedback
  de comando aplicado;
- `CapitaesPanelTest` e `MermarCapitaesControllerTest` — cartões de todos os
  capitães, destaque e ordenação dos capitães em jogo com nome do jogador,
  esmaecimento dos demais, preparação secreta, partida encerrada e listener
  do estado da partida/sala;
- `CartasCatalogoPanelTest`, `MermarTelaProviderTest` e `ArtesMermarTest` —
  itens de menu e cartões das telas **Eventos**, **Glória**, **Carga**,
  **Missões**, **Rumores** e **Barcos** (contagem, título, texto sem prefixo
  técnico, destaques, atributos, selo provisório, pintura headless), as seis
  ilustrações de topo, os sprites de NPC recortados de `arte_npc.jpeg` e os
  ícones de porto recortados de `porto.jpeg`;
- `DemandasPanelTest` e `AcoesPanelTest` — aba **Demanda** do painel de ações
  (zonas do catálogo sem partida, demanda vigente com nome/token, demanda
  oculta, zona sem porto, partida encerrada, resumo e sincronização com o
  estado da partida);
- `IntegracaoIsometricaTest`, `ArtesMermarFornecedorTest`, `SuperficieTabuleiroTest`,
  `BarraAcoesJogadorTest` e `mermar-apresentacao-isometrica` — seleção clássico
  × isométrico, fallback automático sem alterar a setting, artes reais
  (mapa-base 2560×1440, portos e sprites), smoke headless de pintura,
  câmera/hit-test/layout, menus ancorados e barra do rodapé (submenus por
  clique, destaque das zonas adjacentes no Mover, conclusão e cancelamento);
- `AjudaContextualTest` e `AcoesPanelTest` — aba **Ajuda** do painel de ações
  (preparação de capitão/embarcação, mar com movimento/atracar/desatracar,
  porto e subabas Vender/Comprar/Estaleiro/Tripulação-Rumor/Especialista,
  telas dedicadas de compra, venda, obter rumor e enterrar tesouro, decisão,
  saque, encerramento e espera pela decisão de outro jogador);
- `MermarSalaControllerTest`, `MermarAcoesControllerTest`,
  `MermarInformacoesControllerTest` e `MermarTelaControllerTest` — tela dedicada
  da sala, integração do painel de ações, dimensionamento do tabuleiro,
  rehidratação do estado em cache e ciclo de vida dos listeners;
- `rede/RedeFase14Fixture` — apoio de teste com catálogo de capitães marcado
  como fixture.

A refatoração MVC acrescentou ainda cobertura neutra no núcleo
(`CasosUsoPartidaTest`, `CoordenadorFluxoJogoTest`,
`CoordenadorRotaMovimentoTest`, `ControladorApresentacaoTest`,
`ModelosApresentacaoTest`, `PrevisoesTest`) e de fronteira no plugin/rede
(`ApresentacaoPrivacidadeECicloVidaTest`, `AdaptadorPartidaRemotaTest`,
`BarramentoRedeAssinaturaTest`, além dos testes de rede e caracterização de
`ConsistenciaRedeFase14Test`/`PartidaCompletaRedeTest`). A camada
`dominio.efeito` acrescentou `FronteiraEfeitoTest` (importações entre
`dominio.efeito`, `Partida` e `apresentacao`/UI, com o adapter de contexto
como única exceção) e `RegistroEfeitosTest` (conteúdo dos registros RUMOR,
GLORIA, EVENTO e MISSÃO, consulta genérica `contem`/`efeitoImplementado` e
concordância com as allow-lists e o catálogo). O consumidor isolado
`consumidor-teste` roda fora do reator com o JAR `mermar-core-0.0.18.jar` e
JUnit, sem plugin, host ou rede; o comando e o resultado estão na seção
[Arquitetura MVC e consumo da biblioteca](#arquitetura-mvc-e-consumo-da-biblioteca).

A cobertura cenário → teste e catálogo → evidência, os comandos executados e
as limitações do ambiente estão em
[relatório de validação da fase 14](https://github.com/girotodenis/NexusMod/blob/main/docs/plano-plugin-mermar/relatorio-validacao-fase-14.md).

## Limitações e pendências

1. **Conteúdo:** os 343 itens dos catálogos e o mapa estão consolidados sem
   marcação de placeholder; as pendências de conferência de atributos, efeitos,
   fichas, textos e direitos individuais seguem registradas nos metadados. O
   fluxo padrão usa `CatalogoXml.carregar()` (sem aplicar `carregarProvisorio()`
   silenciosamente) e os capitães usam os portos `P01..P16` do mapa.
2. **Regras:** permanecem divergências da seção 19 (interpretação do preço de
   compra, manobrabilidade +2 provisória, quantidade de jogadores, exaustão e
   colisão de efeitos etc.), além dos efeitos bloqueados registrados em cada
   fase no relatório de pendências.
3. **Intervalo de jogadores:** 2–5 é provisório e configurável; a confirmação
   oficial está pendente.
4. **Interface:** há painel de ações guiado para turno, porto, decisões e
   saque, incluindo alvos da zona, armas do catálogo, especialistas do porto
   atual e seleção item a item do saque; ainda não há persistência de partida,
   descoberta de sala nem conferência oficial das cartas/efeitos. A
   apresentação neutra (`apresentacao`/fluxo no núcleo) é consumível por outra
   tecnologia, mas o editor de mapa, catálogos visuais, notificações e todas as
   telas continuam sendo Swing/PF4J no plugin.
5. **Biblioteca e limites verificados:** `mermar-core` pode jogar localmente sem
   plugin/host/rede para o que está demonstrado no consumidor; a rede continua
   opcional em `mermar-rede-adapter` sobre `nexusmod-network-api` (o provedor
   genérico `plugin-nexusmod-network` não depende do Mermar), o plugin continua sendo o artefato PF4J e não há
   publicação remota/Maven Central. Alguns overloads/wrappers package-private
   mantidos para a suíte de caracterização legada (`Partida.aplicarComando` com
   `ObjetoJson`, wrappers de jogador passivo em `ServidorPartida`) continuam
   documentados como dívida interna, não como API recomendada a novos
   consumidores.
6. **Completude de regras:** a existência do núcleo reutilizável não altera as
   pendências de regra/conteúdo do jogo base; as limitações dos itens 1–4 e o
   relatório de pendências de conteúdo continuam válidos.
7. **Rede:** perda definitiva do anfitrião não tem migração; abandono
   permanente não foi implementado; reconexão exige o processo do cliente
   ainda com a identidade/token em memória; o jogo pela internet depende do
   túnel público zrok (binário `zrok2` embutido para anfitrião Linux x86_64,
   conta gratuita habilitada uma vez no anfitrião, URL pública HTTPS/WSS por
   publicação, senha opcional como proteção básica) e não há descoberta
   automática de sala.
8. **Protocolo:** o saque/captura está exposto por `APLICAR_SAQUE` com os
   modos `TUDO`/`CAPTURAR`/`NENHUM` e `SELECAO` (seleção item a item no
   domínio, na rede e na UI); os comportamentos de perda do anfitrião e
   abandono permanente seguem documentados como limitação real.
9. **Validação física:** a fase 14 não teve segundo dispositivo físico
   disponível; os testes de rede abrem `ServerSocket`/`Socket` reais em
   loopback e o host foi iniciado com o plugin instalado/hot deployado. O
   roteiro para dois dispositivos está acima, na seção de conexão.
10. **Fora do escopo:** expansões, módulos caseiros, variante solo, combate
    simplificado e bots para substituir jogadores.
