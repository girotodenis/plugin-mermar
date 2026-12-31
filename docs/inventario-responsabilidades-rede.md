# Inventário e separação de responsabilidades — rede do Mermar

> **Etapa 1** do [plano de separação da API de rede](plano-separacao-api-rede.md).
>
> **Nota histórica:** este inventário registra o estado anterior à migração. A
> implementação final está descrita em [arquitetura-api-rede.md](arquitetura-api-rede.md);
> o antigo módulo `mermar-rede` foi removido na etapa 6.

## Classificação das classes atuais de `mermar-rede`

| Classe | Camada-alvo | Responsabilidade | Depende de Mermar? |
|---|---|---|---|
| `TransporteConexao`, `TransporteTcp`, `TransporteWebSocket` | provedor genérico | Abrir conexão TCP/WebSocket e expor fluxos de bytes | Não |
| `GatewayLocal`, `GatewayWebSocket` | provedor genérico | Ponte WebSocket ↔ TCP local para túnel público | Não |
| `TunelPublico`, `BinarioZrok`, `ConfiguracaoPublicacao`, `EnderecoPublico` | provedor genérico (capacidade opcional) | Publicação para internet via zrok | Não |
| `Heartbeat` | provedor genérico | Ping/pong e detecção de inatividade | Não |
| `CanalMensagens`, `Protocolo`, `ProtocoloException`, `JsonTexto` | provedor genérico | Enquadramento, leitura/escrita e JSON utilitário | Não |
| `Envelope`, `TipoMensagem`, `CodigosErro` | provedor genérico / adaptador | Envelope e tipos do protocolo de sala e mensagens | Não (mas hoje mistura tipos do protocolo Mermar) |
| `ConfiguracaoRede` | adaptador (mapeada para opções da API) | Parâmetros de rede/sala do Mermar (`mermar/rede.properties`) | Não |
| `BarramentoRede` | adaptador | Distribuição local (UI) de mensagens/estado da sessão | Não |
| `ClientePartida` | adaptador | Conexão de jogador, comando de jogo, reconexão | Sim (domínio) |
| `ServidorPartida` | adaptador | Autoridade da sala/partida, regras, bots, visões autorizadas | Sim (domínio/aplicação) |
| `SessaoRede` | adaptador | Orquestração hospedar/entrar/publicar/sair | Sim (domínio/aplicação) |
| `AdaptadorPartidaRemota` | adaptador | `PortaPartida` remota sobre mensagens recebidas | Sim (portas/domínio) |
| `AdaptadorProtocoloJson` | adaptador | Conversão entre JSON do host e documentos neutros do núcleo | Sim (domínio) |
| `SalaHospedada`, `ConviteSala`, `FalhaConexaoException` | adaptador | Modelos de apresentação/sessão do Mermar | Não (mas vocabulário do Mermar) |

Pontos em que `mermar-rede` usa tipos de `mermar-core`: `ServidorPartida`
(`ServicoPartida`, `Partida`, `Sala`, `VisaoJogador`, `PoliticaJogadorAutomatico`,
`Catalogo`), `ClientePartida` (`Partida`, `Preparacao`, `TipoNavio`),
`SessaoRede` (`Catalogo`, `Aleatoriedade`, `ModoCapitaes`),
`AdaptadorPartidaRemota` (`PortaPartida`, `IntencaoJogo`, `ResultadoJogo`,
`SalaSnapshot`, `VisaoJogador`), `AdaptadorProtocoloJson` (documentos neutros
do núcleo).

## Mapa de operações da sala → contrato genérico

| Operação atual | Contrato genérico (`nexusmod-network-api`) | Observações |
|---|---|---|
| `SessaoRede.hospedar(...)` | `ProvedorRede.criarSala(OpcoesSala)` | Provedor abre servidor TCP/WS, atribui identidade de sessão e emite `SalaCriada` |
| `SessaoRede.entrar(...)` | `ProvedorRede.entrar(OpcoesEntrada)` | Provedor valida `gameId`, versão e senha; emite `SalaAtualizada`/`ConexaoAlterada` |
| `ClientePartida.sair` / `SessaoRede.sair` | `SessaoRede.sair()` | Envia `SAIR`, libera conexão e recursos |
| `ClientePartida.marcarPronto` / `ServidorPartida.tratarPronto` | `SessaoRede.marcarPronto(boolean)` | Estado genérico de prontidão na sala |
| `ClientePartida.iniciarPartida` / `tratarIniciar` | `SessaoRede.iniciar()` | Validação de regras do Mermar fica no adaptador antes de chamar |
| `ClientePartida.reconectar` | `SessaoRede.reconectar()` | Provedor reabre transporte com identidade/token da sessão |
| `ClientePartida.enviarComando` | `SessaoRede.enviar(MensagemRede)` | Payload opaco com a intenção do jogo |
| `ServidorPartida.enviar` (por jogador/difusão) | `SessaoRede.enviarPara(id, MensagemRede)` / `difundir(MensagemRede)` | Visão autorizada por destinatário |
| `SessaoRede.publicarSala` / `pararPublicacao` | `SessaoRede.publicar(token)` / `pararPublicacao()` | Capacidade opcional `PUBLICACAO_INTERNET` |
| Eventos de `BarramentoRede` | `OuvinteRede` + `AssinaturaRede` | Entrega via executor do consumidor |

## Mapa de `TipoMensagem` → destino

| `TipoMensagem` atual | Destino |
|---|---|
| `PING`, `PONG` | Provedor (heartbeat interno; não atravessa a API de aplicação) |
| `ENTRAR`, `BEM_VINDO` | Provedor (handshake genérico de entrada + identidade de sessão) e adaptador (identidade de jogo) |
| `SAIR` | Provedor (encerramento de sessão) |
| `ESTADO_SALA`, `PRONTO`, `INICIAR` | Provedor (estado genérico de sala/prontidão/início) e adaptador (espelho na `Sala` do Mermar) |
| `COMANDO`, `RESULTADO_COMANDO`, `ESTADO_PARTIDA` | Adaptador (`MensagemRede` com payload opaco do jogo) |
| `ERRO` | Provedor (erro de protocolo/sala) e adaptador (erro de jogo) |

## Compatibilidade entre versões

- O formato das mensagens de jogo do Mermar (envelope `tipo`/`partida`/
  `jogador`/`sequencia`/`payload`) permanece codificado no adaptador como
  payload opaco (`MensagemRede`), isolando mudanças do protocolo do jogo da
  API genérica.
- O provedor negocia `gameId` + versão de protocolo na entrada da sala e
  rejeita versões com principal diferente (`versao_incompativel`).
- A API genérica é versionada separadamente (`VersaoApi` no módulo
  `nexusmod-network-api`) e o provedor declara a versão suportada.
- Mensagens com `sequencia` de comando são mantidas como campo opaco do
  envelope do jogo; o provedor garante ordenação por conexão e o adaptador
  mantém a aplicação única por `(jogador, sequencia)`.

## Fluxos cobertos pelo mapeamento

- Hospedar: criar sala → sessão anfitriã → conexão local do anfitrião →
  publicação opcional.
- Entrar: sessão convidada → handshake → identidade de jogo → estado da sala.
- Pronto/iniciar: prontidão genérica → validação de regras no adaptador →
  início da partida no servidor autoritativo.
- Comandos/estado: intenção do cliente → mensagem opaca → processamento
  autoritativo → visão autorizada por destinatário.
- Reconexão: provedor reabre transporte com identidade/token; adaptador
  reaplica estado e reenvia mensagens pendentes, realinhando a sequência do
  cliente à última sequência aceita pelo anfitrião (`ultimaSequencia` no
  `BEM_VINDO`), que é a fonte autoritativa.
- Saída: `SAIR` → desconexão/remoção do membro → atualização da sala.
- Publicação: gateway WebSocket + túnel zrok como capacidade do provedor.
