# Arquitetura da API genérica de rede e adaptador do Mermar

Documento de referência da arquitetura implementada a partir do
[plano de separação da API de rede](plano-separacao-api-rede.md) e da
[decisão de integração com o NexusMod](decisao-integracao-nexusmod.md).

## Módulos

| Módulo | Responsabilidade | Dependências | Artefato |
|---|---|---|---|
| `nexusmod-network-api` | contratos neutros de sala, sessão, mensagem opaca, eventos e publicação; testes de contrato com provedor em memória | somente JDK; JUnit em `test` | `nexusmod-network-api-0.0.18.jar` (incorporado por shade no plugin Mermar) |
| `nexusmod-network-rpc` | ponte RPC sobre o `EventBus` do NexusMod: capability `nexusmod.network`, notificações e mapeamento `JsonObject` | `nexusmod-network-api`, `nexusmod-api` | `nexusmod-network-rpc-0.0.18.jar` (incorporado por shade no plugin Mermar) |
| `plugin-nexusmod-network` | provedor genérico: TCP, WebSocket/gateway, heartbeat, salas e reconexão; sem binário zrok | `nexusmod-network-api`, `nexusmod-network-rpc`, `nexusmod-api`, `slf4j-api` | `plugin-nexusmod-network-0.0.18.jar` (módulo mantido para futura publicação independente; classes incorporadas por shade no plugin Mermar) |
| `mermar-apresentacao-isometrica` | layout geométrico isométrico (17 zonas/16 portos), câmera, hit-test, `FornecedorArtes` e painel Java2D/Swing da view isométrica; sem regras de jogo | somente `mermar-core` + JDK/Swing/Java2D; JUnit em `test`; sem `plugin-mermar`, `SLF4J` ou host | `mermar-apresentacao-isometrica-0.0.22.jar` (incorporado por shade no JAR do plugin Mermar) |
| `mermar-rede-adapter` | adaptação do protocolo Mermar, servidor autoritativo, bots, regras de sala, `BarramentoRede` e `AdaptadorPartidaRemota`; consome apenas a API genérica | `nexusmod-network-api`, `mermar-core`, `nexusmod-api`, `slf4j-api` | `mermar-rede-adapter-0.0.18.jar` (sombreado no JAR do plugin Mermar) |
| `plugin-mermar` | UI Swing (clássica e isométrica), controllers de borda, providers PF4J e integração com o host; implementa `FornecedorArtes`/`SuperficieTabuleiro`; usa o provedor de rede embutido via `ServiceLoader` | `mermar-core`, `mermar-apresentacao-isometrica`, `mermar-rede-adapter`, `nexusmod-network-api`, `nexusmod-network-rpc`, `plugin-nexusmod-network`, `nexusmod-api` | `plugin-mermar-0.0.18.jar` (shade incorpora core, apresentação isométrica, adaptador, provedor e API/RPC neutros) |
| `consumidor-rede-teste` | consumidor independente que compila usando apenas `nexusmod-network-api` e exercita dois formatos de payload opaco | `nexusmod-network-api`, JUnit (`test`) | projeto Maven independente, fora do reator |

```text
nexusmod-network-api (contratos neutros; sem Mermar, Swing, PF4J, sockets ou JSON do host)
        ↑                                     ↑
nexusmod-network-rpc                   mermar-rede-adapter
  (capability nexusmod.network)          (protocolo e partida do Mermar; depende de mermar-core)
        ↑                                     ↑
plugin-nexusmod-network (TCP/WebSocket)       |
        ↑  (embutido no plugin-mermar nesta fase)   |
mermar-core ──→ mermar-apresentacao-isometrica (layout/câmera/hit-test/painel; só depende de mermar-core)
                      ↑
                      |  (adaptadores FornecedorArtes/SuperficieTabuleiro no plugin)
        └────────────── plugin-mermar ────────┘
```

Regras de fronteira:

- `plugin-nexusmod-network` e `nexusmod-network-api` não importam
  `com.dsg.nexusmod.mermar.*` nem dependem de `mermar-core`.
- `mermar-rede-adapter` depende da API genérica e do núcleo, nunca o inverso.
- `mermar-apresentacao-isometrica` depende somente de `mermar-core` e do
  JDK/Swing/Java2D; não depende de `plugin-mermar`, `SLF4J`, host ou rede. O
  `plugin-mermar` implementa `FornecedorArtes` (`ArtesMermarFornecedor`) e
  `SuperficieTabuleiro` (`TabuleiroPanel` clássico e
  `SuperficieTabuleiroIsometrica` com overlay de menus) e incorpora o módulo
  por shade; a view isométrica nunca conhece regras de jogo nem comandos.
- `plugin-mermar` é autocontido nesta fase: incorpora por shade
  `nexusmod-network-api`, `nexusmod-network-rpc` e as classes/recursos do
  provedor `plugin-nexusmod-network` (excluindo descritor PF4J e extensão RPC),
  pois a publicação atual do catálogo entrega apenas esse JAR. O provedor é
  localizado via `ServiceLoader` no classloader do plugin; o jogo permanece
  funcional offline e não declara `plugin.dependencies`.
- Quando o provedor for publicado como plugin independente, o `plugin-mermar`
  poderá deixar de sombreá-lo e voltar a consumir a capability
  `nexusmod.network` por RPC, mantendo `plugin-nexusmod-network` como provedor
  separado e o mesmo contrato neutro da API.

## Contrato da API genérica

- **Operações:** `ProvedorRede.criarSala`/`entrar` e, por sessão,
  `marcarPronto`, `iniciar`, `enviar`, `enviarPara`, `desconectar`,
  `reconectar`, `sair`, `fechar` e publicação opcional
  (`publicar`/`pararPublicacao`).
- **Eventos (`OuvinteRede`, assinatura cancelável):** sala criada/atualizada,
  jogador entrou/saiu, mensagem recebida, estado da conexão alterado e falha.
- **Envelope de mensagem:** `gameId` + versão de protocolo + `tipo` +
  `payload` textual opaco + `sequencia`. O provedor nunca interpreta o payload
  do jogo.
- **Versão da API:** `VersaoApi.ATUAL = 1.0` (compatibilidade por versão
  principal). O protocolo do jogo é versionado separadamente
  (`ProtocoloJogo.VERSAO = 1.0` no adaptador Mermar). O provedor rejeita
  explicitamente `jogo_incompativel`, `versao_incompativel`,
  `senha_invalida`, `sala_cheia`, `partida_ja_iniciada` e `nao_anfitriao`.
- **Correlação e timeout:** cada chamada RPC carrega `correlationId` gerado
  pelo `PluginRpcClient`, com timeout e `errorCode`/`errorMessage` associados
  à operação; falhas do provedor chegam como `FalhaRedeException`.
- **Concorrência e ciclo de vida:** operações de sessão são serializadas pelo
  provedor; eventos são entregues fora de locks internos, em ordem por sessão,
  nunca duplicados na entrega; cancelar uma assinatura é idempotente e
  interrompe entregas futuras.

## Ponte RPC do NexusMod

- Capability: `nexusmod.network` (`ProtocoloRpcRede.CAPABILITY`).
- Ações: `capacidades`, `criarSala`, `entrar`, `marcarPronto`, `iniciar`,
  `enviar`, `enviarPara`, `desconectar`, `reconectar`, `sair`, `fechar`,
  `publicar`, `pararPublicacao`.
- Eventos: `PluginNotification` no tópico `nexusmod.network.eventos`, com
  `sessaoId` + evento; o cliente RPC converte notificações em `OuvinteRede`.
- Disponibilidade: o provedor publica `PluginCapabilityChanged` ao
  iniciar/encerrar. Ausência ou indisponibilidade do provedor produz erro
  explícito nas operações de sala (`provedor_indisponivel`), exibido na UI,
  sem falha silenciosa.
- **Importante:** o `EventBus` do host é local entre plugins da mesma
  instância do NexusMod. As mensagens entre computadores continuam sendo
  responsabilidade do transporte TCP/WebSocket do provedor.

## Adaptador do Mermar

- O envelope JSON do Mermar (`tipo`, `partida`, `jogador`, `sequencia`,
  `payload`) é preservado no adaptador e transportado como payload opaco da
  API genérica, isolando a compatibilidade do protocolo do jogo.
- O anfitrião continua sendo a autoridade: `ServidorPartida` mantém `Sala`,
  `Partida`/`ServicoPartida`, identidade dos jogadores, visões autorizadas e a
  política de jogadores automáticos. A sala genérica do provedor registra
  apenas membros/conexão/prontidão; a validação de regras (mínimo de jogadores,
  todos prontos/conectados, início pelo anfitrião, bots) fica no adaptador.
- O cliente local do anfitrião usa uma ponte local em processo
  (`RegistroHostLocal`), sem segundo socket; convidados usam a sessão genérica
  (TCP ou WebSocket/gateway).
- Publicação para internet é capacidade opcional do provedor
  (`PUBLICACAO_INTERNET`), com o mesmo túnel zrok/gateway WebSocket antes em
  `mermar-rede`.

## Compilar, testar e instalar

```bash
# Instalar o parent e compilar/testar os módulos novos
mvn -B -N install
mvn -B -pl nexusmod-network-api install -DskipTests
mvn -B -pl nexusmod-network-rpc,plugin-nexusmod-network,mermar-rede-adapter test
mvn -B -pl mermar-apresentacao-isometrica test
mvn -B -pl plugin-mermar test

# Consumidor independente da API (somente nexusmod-network-api + JUnit)
mvn -B -f consumidor-rede-teste/pom.xml test

# Empacotar todos os módulos
mvn -B clean package -DskipTests
```

Instalação no host NexusMod:

```bash
# JAR autocontido: core, adaptador, provedor de rede e API/RPC neutros
cp plugin-mermar/target/plugin-mermar-0.0.18.jar ../NexusMod/dist/target/NexusMod-app/plugins/
```

As bibliotecas `nexusmod-network-api`/`nexusmod-network-rpc` e o provedor não
são copiados separadamente para o host: tudo já está incorporado no JAR do
plugin Mermar. O script `./mermar.sh` faz esse build e cópia.

## Configuração

- `mermar-rede-adapter/src/main/resources/mermar/rede.properties`:
  limites de jogadores do Mermar, porta padrão e timeouts de conexão usados
  pelo adaptador (`mermar.sala.*`, `mermar.rede.*`).
- `plugin-nexusmod-network/src/main/resources/nexusmod-network/rede.properties`:
  timeouts/heartbeat do provedor e publicação zrok
  (`nexusmod.network.timeoutConexaoMs`, `nexusmod.network.intervaloHeartbeatMs`,
  `nexusmod.network.timeoutInatividadeMs`,
  `nexusmod.network.publicacao.habilitada`, `nexusmod.network.publicacao.timeoutMs`,
  `nexusmod.network.zrok.token`, `nexusmod.network.zrok.binario`). O token
  também pode vir de `NEXUSMOD_NETWORK_ZROK_TOKEN`.
- O binário zrok embutido fica em
  `plugin-nexusmod-network/src/main/resources-bin/nexusmod-network/zrok/v2.0.12/`
  (atualizado por `scripts/atualizar-zrok.sh`).

## Política de versões

- Mudanças compatíveis incrementam a versão secundária de `VersaoApi`
  (`1.x`) e apenas adicionam métodos/eventos com padrão seguro.
- Mudanças incompatíveis na API genérica incrementam a versão principal
  (`2.0`); provedor e consumidores devem recusar explicitamente provedores
  com principal diferente (`versao_incompativel`).
- O protocolo do jogo tem versão própria em `ProtocoloJogo.VERSAO`; mudanças
  nesse formato seguem a regra de versão principal do jogo, independente da
  versão da API. Clientes de arquiteturas anteriores (antes da separação da
  API) não são compatíveis no enquadramento do provedor e devem ser
  atualizados em conjunto.

## Testes de referência

- `nexusmod-network-api`: contrato do provedor em memória (ciclo de vida,
  mensagens, erros, cancelamento, reconexão, publicação).
- `consumidor-rede-teste`: consumidor isolado com dois formatos de payload
  opaco.
- `plugin-nexusmod-network`: protocolo/enquadramento, heartbeat, transporte
  WebSocket/gateway, túnel público (fake e integração real opcional), contrato
  do provedor TCP/WebSocket e ponte RPC sobre barramento simulado.
- `mermar-rede-adapter`: testes do Mermar portados (partida completa, turno,
  preparação, tabuleiro, comércio, senha, reconexão, jogador automático,
  visão autorizada, publicação) rodando sobre o provedor e o núcleo reais,
  mais fluxo WebSocket e diagnóstico de provedor ausente/desabilitado.
