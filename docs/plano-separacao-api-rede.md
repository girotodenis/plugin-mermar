# Plano — API genérica de rede e adaptador do Mermar

> **Status:** implementado nas etapas 0–6 (commits locais por etapa); veja
> [arquitetura-api-rede.md](arquitetura-api-rede.md) para o resultado final e
> [decisao-integracao-nexusmod.md](decisao-integracao-nexusmod.md) para a
> decisão de integração do host. Ajuste de empacotamento na etapa 5: o JAR
> publicado do Mermar é autocontido e incorpora por shade a API/RPC neutras e
> o provedor `plugin-nexusmod-network` (até o provedor ser publicado como
> plugin independente no catálogo), sem `plugin.dependencies`, pois o
> classpath do host só expõe `nexusmod-api`.
>
> **Objetivo:** separar a API de salas e sessões de rede da implementação de
> transporte atual e retirar do módulo genérico as regras e a orquestração
> específicas de uma partida do Mermar. Outros jogos devem poder usar o
> provedor de rede sem depender de `mermar-core`.

## Objetivos

- Definir contratos neutros para criar, localizar/entrar, administrar e sair
  de salas, além de trocar mensagens entre jogadores.
- Disponibilizar esses contratos pelo mecanismo oficial de integração entre
  plugins do NexusMod.
- Manter transporte, protocolo de conexão e heartbeat no provedor de rede,
  sem dependência de tipos do Mermar.
- Manter regras, identidade e fluxo autoritativo da partida no núcleo/adaptador
  do Mermar.
- Preservar o comportamento atual durante a migração: sala local, conexão do
  anfitrião, convidados, reconexão, jogadores automáticos de teste e publicação
  para internet.

## Fora de escopo

- Reescrever as regras de jogo ou a interface Swing.
- Definir um protocolo universal de gameplay para todos os jogos.
- Tornar descoberta de salas, relay, matchmaking ou publicação pública
  obrigatórios para todo provedor.
- Remover suporte ao fluxo atual antes de haver equivalência funcional e testes
  de integração.

## Arquitetura atual relevante

- [`mermar-core`](../mermar-core) contém o domínio, a aplicação e contratos
  neutros, sem dependência de transporte.
- [`mermar-rede`](../mermar-rede) contém transporte e protocolo, mas também
  componentes que conhecem o jogo, como `ServidorPartida`, `SessaoRede` e o
  uso de tipos do núcleo.
- [`plugin-mermar`](../plugin-mermar) integra a UI com a sessão de rede; seu
  POM atualmente empacota os módulos `mermar-core` e `mermar-rede` dentro do
  JAR.
- [`BarramentoRede`](../mermar-rede/src/main/java/com/dsg/nexusmod/mermar/rede/BarramentoRede.java)
  já oferece notificações locais e assinaturas canceláveis, mas não deve ser
  confundido com o transporte entre computadores.
- [`CanalIntencoes`](../mermar-core/src/main/java/com/dsg/nexusmod/mermar/apresentacao/controlador/CanalIntencoes.java)
  é uma fronteira existente entre a apresentação e o envio de comandos.

## Arquitetura-alvo

Os nomes abaixo são provisórios. A organização final deve seguir as
convenções de publicação, descoberta e ciclo de vida de plugins do NexusMod.

```text
nexusmod-network-api
    contratos neutros de sessão/sala, mensagens e eventos
                  ↑                         ↑
plugin-nexusmod-network                 mermar-rede-adapter
    provedor de transporte                 adaptação de protocolo e partida
    TCP/WebSocket/heartbeat                depende de mermar-core
                  ↑                         ↑
                  └──────── plugin-mermar ──┘
```

### 1. API genérica (`nexusmod-network-api`)

Definir contratos independentes de Mermar, Swing, PF4J, sockets e JSON
específico do host:

- Operações: criar sala, entrar, sair, marcar pronto, iniciar, reconectar e
  enviar mensagem.
- Eventos: sala criada/atualizada, jogador entrou/saiu, mensagem recebida,
  estado da conexão alterado e falha.
- Tipos neutros: identificadores, opções de sala, jogador, estado, erro e
  envelope de mensagem com `gameId`, versão de protocolo, tipo e payload.
- Payload de jogo opaco para a API genérica. Cada jogo define e valida seu
  próprio formato e sua própria versão.
- Assinaturas canceláveis e regras explícitas para concorrência, ordenação,
  entrega duplicada, timeout, cancelamento e ciclo de vida.
- Correlacionar pedido e resposta, para que falhas e resultados sejam
  atribuídos à operação que os originou.

**Decisão obrigatória antes de implementar:** confirmar no NexusMod qual é o
contrato oficial de eventos/serviços entre plugins, como os provedores são
encontrados e como dependências e versões são declaradas. Usar eventos para
operações apenas se o mecanismo suportar respostas correlacionadas e falhas.
Caso contrário, expor operações por um serviço/API injetável e usar eventos
para notificações.

### 2. Provedor genérico (`plugin-nexusmod-network`)

- Implementar a API sem importar `com.dsg.nexusmod.mermar.*` nem depender de
  `mermar-core`.
- Extrair e adaptar componentes reutilizáveis do módulo atual: framing,
  conexão TCP/WebSocket, heartbeat, ciclo de vida da sessão e gateway.
- Manter detalhes de socket, threads, reconexão e serialização dentro do
  provedor.
- Tratar publicação/túnel para internet como capacidade opcional do provedor,
  não como requisito para criar uma sala local.
- Não decidir ações de gameplay, validar regras de jogo nem fabricar estados
  de uma partida.
- Declarar dependência da API pelo mecanismo do host; evitar sombrear (shade)
  a implementação dentro de cada plugin consumidor.

### 3. Adaptador do Mermar (`mermar-rede-adapter`)

- Depender da API genérica e de `mermar-core`; nunca ser dependência do
  provedor genérico.
- Mover para esta camada a tradução entre mensagens da rede e tipos do Mermar,
  incluindo intenções, resultados, visões autorizadas, identidade e protocolo
  de gameplay.
- Manter a autoridade da partida no servidor do anfitrião e delegar as regras
  a `ServicoPartida`/domínio, em vez de colocá-las no provedor de transporte.
- Preservar a política dos jogadores automáticos e configuráveis como recurso
  do Mermar, não como conceito da API compartilhada.
- Isolar a compatibilidade com o formato de mensagens atualmente usado pelos
  clientes Mermar.

### 4. Integração do plugin Mermar

- Fazer a tela/controller de sala consumir o adaptador e os contratos da API,
  sem conhecer sockets ou classes internas do provedor.
- Manter o fluxo da UI e dos comandos; substituir primeiro a implementação
  atrás das fronteiras atuais, como `CanalIntencoes` e os adaptadores de
  eventos.
- Atualizar o descritor PF4J e o build para declarar a dependência no provedor
  instalado pelo host, em vez de embutir `mermar-rede`.
- Definir comportamento explícito se o provedor estiver ausente ou
  incompatível: erro claro na funcionalidade de sala, sem falha silenciosa.

## Etapas de execução

### Etapa 0 — Confirmar os contratos do NexusMod

- Localizar e documentar o padrão oficial para API de plugins, eventos,
  serviços, descoberta de provider, dependências e compatibilidade de versões.
- Verificar se pedidos e respostas assíncronos podem ser correlacionados e como
  assinaturas são encerradas quando um plugin para.
- Fechar a decisão entre API de serviço, eventos ou uma combinação dos dois.

**Saída:** decisão de integração e dependências aprovadas antes de desenhar
contratos públicos.

### Etapa 1 — Inventariar e separar responsabilidades

- Classificar as classes atuais em: transporte genérico, protocolo genérico,
  protocolo Mermar, orquestração da partida e UI/host.
- Mapear cada operação da sala e cada `TipoMensagem` para o contrato novo.
- Identificar os pontos em que `mermar-rede` usa tipos de `mermar-core` ou
  JSON do NexusMod.
- Registrar quais mensagens precisam de compatibilidade entre versões.

**Aceite:** mapa de dependências e fluxos cobrindo hospedar, entrar, pronto,
iniciar, comandos, atualização de estado, reconexão, saída e publicação.

### Etapa 2 — Criar e validar a API genérica

- Criar o módulo da API com contratos e eventos sem dependências de Mermar.
- Escrever testes de contrato para ciclo de vida, correlação de pedido/resposta,
  cancelamento de assinatura, falhas e entrega de mensagens.
- Criar um consumidor de teste independente que compile usando apenas a API.
- Validar a API com ao menos dois formatos de payload de jogo sem compartilhar
  classes de domínio.

**Aceite:** a API compila isoladamente e não exige `mermar-core`, UI ou
transporte concreto.

### Etapa 3 — Extrair o provedor de transporte

- Implementar a API com o transporte atual, preservando TCP e o caminho
  WebSocket/gateway existente.
- Mover apenas infraestrutura genérica; manter tipos e regras do Mermar fora
  do artefato.
- Tornar capacidades opcionais explícitas, incluindo publicação para internet.
- Cobrir timeouts, encerramento de recursos, conexões simultâneas, mensagens
  inválidas e provedor indisponível.

**Aceite:** o módulo do provedor compila sem `mermar-core` e passa testes de
contrato usando a API.

### Etapa 4 — Criar o adaptador de partida do Mermar

- Mover a integração entre sessões, mensagens e lógica autoritativa para o
  adaptador.
- Preservar identidade e privacidade: cada cliente recebe somente a visão que
  lhe é autorizada.
- Adaptar jogadores automáticos, preparação e regras de sala como recursos do
  Mermar.
- Testar o adaptador contra o provedor e contra os modelos reais do núcleo.

**Aceite:** nenhuma regra ou tipo de gameplay é exigido pelo provedor genérico.

### Etapa 5 — Migrar o plugin sem regressão

- Conectar a UI ao adaptador novo por suas fronteiras existentes.
- Configurar dependência e ciclo de vida no host; remover o empacotamento da
  implementação de rede no JAR do Mermar somente quando o provider for
  resolvido pelo NexusMod.
- Manter uma etapa transitória, se necessária, em que a API nova delega à
  implementação existente.
- Testar sala hospedada localmente, convidados, reconexão, jogadores
  automáticos, encerramento do plugin e publicação pública.

**Aceite:** o fluxo do usuário permanece funcional e a ausência do provider
produz diagnóstico explícito, não uma falha de inicialização sem explicação.

### Etapa 6 — Remover a implementação antiga

- Remover duplicações e adaptadores temporários após confirmar que todos os
  consumidores migraram.
- Atualizar documentação de arquitetura, build, instalação e configuração.
- Marcar versões da API e definir política para evolução incompatível.

## Testes e critérios de conclusão

- `nexusmod-network-api` compila e é consumida sem `mermar-core`.
- O provedor não possui imports nem dependências de pacotes do Mermar.
- O adaptador do Mermar depende da API e do núcleo, nunca o inverso.
- Testes de contrato cobrem criação/entrada/saída de salas, mensagens,
  desconexão, reconexão, erros e cancelamento de assinaturas.
- Testes de integração comprovam o fluxo completo do Mermar em loopback e em
  duas instâncias, incluindo jogador automático de teste.
- Testes garantem que payloads inválidos, identidades divergentes e versões de
  protocolo incompatíveis são rejeitados explicitamente.
- Build final instala/carrega os plugins pela forma oficial do NexusMod e não
  carrega duas cópias da API/provedor.
- Documentação explica que o barramento de eventos do host é local entre
  plugins; as mensagens entre computadores continuam sendo responsabilidade
  do transporte.

## Riscos e decisões a acompanhar

| Risco | Mitigação |
|---|---|
| API baseada em eventos não conseguir representar resposta, timeout ou erro por operação | Confirmar as capacidades do NexusMod na etapa 0; usar serviço injetável para operações e eventos para notificações se necessário |
| Separar sockets e lógica de jogo exigir mudanças amplas em `ServidorPartida` | Migrar por adaptadores e preservar testes/contratos existentes enquanto as responsabilidades são extraídas |
| Alterações incompatíveis interromperem clientes Mermar de versões anteriores | Versionar protocolo do jogo separadamente da API e negociar/rejeitar versões explicitamente |
| Plugins carregarem versões duplicadas ou incompatíveis da API | Usar o mecanismo oficial de dependências do host e testar instalação/carregamento real |
| Escopo crescer para matchmaking, descoberta global ou relay | Manter essas funções como capacidades opcionais e fora da primeira versão da API |
| Jogadores automáticos serem confundidos com recursos genéricos de rede | Manter bots e política de ações no adaptador/domínio Mermar |
