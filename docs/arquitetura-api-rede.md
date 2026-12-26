# Arquitetura da API genérica de rede e adaptador do Mermar

Documento de referência da arquitetura implementada a partir do
[plano de separação da API de rede](plano-separacao-api-rede.md) e da
[decisão de integração com o NexusMod](decisao-integracao-nexusmod.md).

## Módulos

| Módulo | Responsabilidade | Dependências | Artefato |
|---|---|---|---|
| `nexusmod-network-api` | contratos neutros de sala, sessão, mensagem opaca, eventos e publicação; testes de contrato com provedor em memória | somente JDK; JUnit em `test` | `nexusmod-network-api-0.0.10.jar` (incorporado por shade nos dois plug-ins) |
| `nexusmod-network-rpc` | ponte RPC sobre o `EventBus` do NexusMod: capability `nexusmod.network`, notificações e mapeamento `JsonObject` | `nexusmod-network-api`, `nexusmod-api` | `nexusmod-network-rpc-0.0.10.jar` (incorporado por shade nos dois plug-ins) |
| `plugin-nexusmod-network` | plugin PF4J provedor: TCP, WebSocket/gateway, heartbeat, salas, reconexão e publicação zrok opcional | `nexusmod-network-api`, `nexusmod-network-rpc`, `nexusmod-api`, `slf4j-api` | `plugin-nexusmod-network-0.0.10.jar` (instalado em `plugins/` do host; shade incorpora API/RPC neutros) |
| `mermar-rede-adapter` | adaptação do protocolo Mermar, servidor autoritativo, bots, regras de sala, `BarramentoRede` e `AdaptadorPartidaRemota`; consome apenas a API genérica | `nexusmod-network-api`, `mermar-core`, `nexusmod-api`, `slf4j-api` | `mermar-rede-adapter-0.0.10.jar` (sombreado no JAR do plugin Mermar) |
| `plugin-mermar` | UI Swing, controllers de borda, providers PF4J e integração com o host; injeta o provedor RPC obtido de `PluginServices.events()` | `mermar-core`, `mermar-rede-adapter`, `nexusmod-network-api`, `nexusmod-network-rpc`, `nexusmod-api` | `plugin-mermar-0.0.10.jar` (shade incorpora core, adaptador e API/RPC neutros) |
| `consumidor-rede-teste` | consumidor independente que compila usando apenas `nexusmod-network-api` e exercita dois formatos de payload opaco | `nexusmod-network-api`, JUnit (`test`) | projeto Maven independente, fora do reator |

```text
nexusmod-network-api (contratos neutros; sem Mermar, Swing, PF4J, sockets ou JSON do host)
        ↑                                     ↑
nexusmod-network-rpc                   mermar-rede-adapter
  (capability nexusmod.network)          (protocolo e partida do Mermar; depende de mermar-core)
        ↑                                     ↑
plugin-nexusmod-network (TCP/WebSocket)       |
        ↑                                     |
        └────────────── plugin-mermar ────────┘
```

Regras de fronteira:

- `plugin-nexusmod-network` e `nexusmod-network-api` não importam
  `com.dsg.nexusmod.mermar.*` nem dependem de `mermar-core`.
- `mermar-rede-adapter` depende da API genérica e do núcleo, nunca o inverso.
- `plugin-mermar` não sombreia a implementação do provedor e não declara
  `plugin.dependencies` em `nexusmod-network`: o provedor é uma capability
  opcional consumida por RPC (`nexusmod.network`), com `PluginCapabilityChanged`
  e diagnóstico `provedor_indisponivel` quando ausente; o jogo permanece
  funcional offline. Dependência obrigatória em `plugin.dependencies` também
  sofre com a ordem de instalação dos JARs locais no `PluginLoader` do host.
- `nexusmod-network-api` e `nexusmod-network-rpc` são bibliotecas neutras de
  compilação incorporadas por shade nos dois plugins (o classpath do host só
  expõe `nexusmod-api`); cada plugin as carrega no próprio classloader PF4J e
  a conversa entre plugins acontece por `JsonObject`/eventos do `nexusmod-api`,
  sem compartilhar tipos Java da API. A implementação do provedor continua
  somente em `plugin-nexusmod-network` e nunca é sombreada no Mermar.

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
mvn -B -pl plugin-mermar test

# Consumidor independente da API (somente nexusmod-network-api + JUnit)
mvn -B -f consumidor-rede-teste/pom.xml test

# Empacotar todos os módulos
mvn -B clean package -DskipTests
```

Instalação no host NexusMod:

```bash
# Plugins: Mermar consome o provedor como capability RPC opcional (sem plugin.dependencies)
cp plugin-mermar/target/plugin-mermar-0.0.10.jar ../NexusMod/dist/target/NexusMod-app/plugins/
cp plugin-nexusmod-network/target/plugin-nexusmod-network-0.0.10.jar ../NexusMod/dist/target/NexusMod-app/plugins/
```

As bibliotecas `nexusmod-network-api`/`nexusmod-network-rpc` não são copiadas
para o `lib/` do host: cada plugin já as incorpora no próprio JAR.

O script `./mermar.sh` faz esse build e cópia. O plugin Mermar carrega mesmo
sem o provedor (o jogo continua offline); as operações de sala retornam
`provedor_indisponivel`/`versao_incompativel` com mensagem explícita quando o
provedor não está instalado, parado ou incompatível.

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
