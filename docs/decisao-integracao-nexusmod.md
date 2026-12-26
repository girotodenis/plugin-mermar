# Decisão — integração da API de rede entre plugins NexusMod

> **Etapa 0** do [plano de separação da API de rede](plano-separacao-api-rede.md).

## Mecanismo oficial observado no host NexusMod

O host (`nexusmod-api`) fornece, para integração entre plugins:

- **`EventBus`** com `subscribe(Class<T>, Consumer<T>)` e `publish(T)`;
  entrega síncrona na thread do publicador.
- **Envelopes genéricos de RPC** no pacote `com.dsg.nexusmod.rpc`:
  `PluginRpcRequest(capability, action, correlationId, payload, timeoutMillis)`
  e `PluginRpcResponse(capability, action, correlationId, success, payload,
  errorCode, errorMessage)`, com payloads `JsonObject` imutáveis.
- **`PluginRpcClient`** sobre o `EventBus`: gera o `correlationId`, assina
  temporariamente a resposta correspondente, aplica timeout, cancela a
  assinatura na conclusão/falha/fechamento e oferece
  `onNotification(topic, Consumer<JsonObject>)` e
  `onCapabilityChanged(capability, Consumer<PluginCapabilityChanged>)`.
- **`PluginNotification(topic, payload)`** para eventos assíncronos e
  **`PluginCapabilityChanged(capability, providerId, available)`** para
  disponibilidade do provedor.
- **Observadores** (`@Observer`) recebem eventos publicados no barramento;
  o plugin provedor de uma capability assina `PluginRpcRequest` e publica
  `PluginRpcResponse` correlacionada (padrão usado pelo `plugin-oauth`).
- **Dependências entre plugins** são declaradas em `plugin.properties` com
  `plugin.dependencies=<id>@<faixa>` (formato PF4J), validadas na instalação
  pelo host; plugins consumidores que chamam RPC por capability **não**
  dependem do JAR do provedor nem declaram a dependência obrigatória quando
  querem funcionar sem ele.

## Capacidades verificadas para operações e eventos

| Requisito | Suporte no host |
|---|---|
| Correlação de pedido e resposta | Sim — `capability` + `action` + `correlationId` |
| Timeout por operação | Sim — `PluginRpcClient.call(..., Duration)` |
| Erro atribuído à operação | Sim — `PluginRpcResponse.failure(request, errorCode, errorMessage)` |
| Cancelamento de assinaturas | Sim — `Subscription` / `PluginRpcClient.close()` |
| Eventos sem resposta correlacionada | Sim — `PluginNotification` por tópico |
| Disponibilidade do provedor | Sim — `PluginCapabilityChanged` |
| Dependência/versão declarada | Sim — `plugin.dependencies` (PF4J) |
| Entrega fora da EDT | Sim — callbacks do RPC podem executar fora da EDT; o consumidor agenda o trabalho de UI |

## Decisão

Adotar o modelo **híbrido** previsto no plano:

1. **Operações** (criar sala, entrar, sair, marcar pronto, iniciar,
   reconectar, enviar mensagem, publicar, parar publicação) são expostas como
   uma capability RPC `nexusmod.network` (ações correlacionadas com resposta,
   timeout e código de erro). O contrato Java neutro correspondente é
   `ProvedorRede` / `SessaoRede` em `nexusmod-network-api`.
2. **Eventos** (sala criada/atualizada, jogador entrou/saiu, mensagem
   recebida, estado da conexão, falha) são entregues via `PluginNotification`
   no tópico `nexusmod.network.eventos`, com um `sessaoId` que identifica a
   sessão de origem; a ponte RPC client-side reconverte notificações em
   `OuvinteRede` para o consumidor.
3. A API neutra (`nexusmod-network-api`) **não** depende de `nexusmod-api`,
   Mermar, Swing, PF4J ou sockets. A ponte RPC fica em um módulo separado
   (`nexusmod-network-rpc`), usado pelo provedor e pelo consumidor para
   conversar via `JsonObject`, sem compartilhar classes de domínio.
4. O provedor (`plugin-nexusmod-network`) implementa a API com o transporte
   atual (TCP, WebSocket/gateway, heartbeat) e publica
   `PluginCapabilityChanged` ao iniciar/encerrar. Publicação para internet é
   uma capability opcional declarada pelo provedor.
5. O consumidor `plugin-mermar` **não** declara `plugin.dependencies` no
   provedor: tal como o `plugin-teste` do `plugin-oauth`, consome a capability
   `nexusmod.network` por RPC, mantém o jogo funcional offline e trata
   explicitamente a ausência/versão incompatível do provedor com erro de sala
   (`provedor_indisponivel`/`versao_incompativel`), sem falha silenciosa. O
   `PluginLoader` de hot deploy do host instala JARs locais em ordem arbitrária;
   dependência obrigatória em `plugin.dependencies` geraria `LOAD_FAILED` até
   um novo ciclo de varredura.
6. `nexusmod-network-api` e `nexusmod-network-rpc` são incorporados por shade
   em cada plugin (o classpath do host expõe apenas `nexusmod-api`); a
   conversa entre plugins usa `JsonObject`/eventos do `nexusmod-api`. A
   implementação do provedor nunca é sombreada no JAR do Mermar.

## Consequências

- O `EventBus` do host continua sendo um barramento **local entre plugins**
  na mesma instância do NexusMod; as mensagens entre computadores continuam
  sendo responsabilidade do transporte do provedor.
- Mensagens de jogo não atravessam os contratos genéricos em tipos de
  domínio: viajam como texto/JSON opaco em `MensagemRede`, validado e
  versionado por `gameId` + versão de protocolo declarada pelo jogo.
- Versões de protocolo incompatíveis são rejeitadas explicitamente pelo
  provedor na entrada da sala (erro `versao_incompativel`), com a versão do
  protocolo do jogo separada da versão da API.
