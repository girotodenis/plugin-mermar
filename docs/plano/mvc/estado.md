# Estado da execução

Controlador: [00-controlador-orquestracao.md](00-controlador-orquestracao.md).
Este arquivo registra a execução futura; a criação dos planos não executa
nenhuma fase.

| Fase | Plano | Estado | Agente | Commit | Resultado |
|---|---|---|---|---|---|
| 1 | [Diagnóstico e contratos](01-diagnostico-contratos.md) | concluída | Agente fase 1 (Copilot) | 71b0b6a | Linha de base verde: 1025 testes, 0 falhas, 1 ignorado esperado; contratos, inventário e estratégia registrados |
| 2 | [Modularização](02-modularizacao.md) | concluída | Agente fase 2 (Copilot) | 176e0ee | Reator Maven com 3 módulos; plugin carregado via PF4J; 1031 testes, 0 falhas, 1 ignorado esperado; scripts/CI/README ajustados |
| 3 | [Fronteira do domínio](03-fronteira-dominio.md) | concluída | Agente fase 3 (Copilot) | bdd54f1 | Núcleo independente de nexusmod-api/Swing/PF4J/rede (JSON neutro próprio, adaptador de protocolo na rede, catálogo sem XML/logging, snapshots autorizados); 1042 testes, 0 falhas, 1 ignorado esperado; JAR/PF4J OK |
| 4 | [Casos de uso e fluxo](04-casos-de-uso-fluxo.md) | concluída | Agente fase 4 (Copilot) | 962b577 | Casos de uso/serviço tipados, porta local/remota, política automática, fluxo neutro, rota por etapas com agenda injetada, previsões compartilhadas e contratos de listeners; 1073 testes, 0 falhas, 1 ignorado esperado; núcleo independente e JAR/PF4J OK |
| 5 | [MVC da apresentação](05-mvc-apresentacao.md) | concluída | Agente fase 5 (Copilot) | b2e4858 | Models/eventos/controllers neutros no núcleo; telas Swing sem JSON/rede diretos; adaptador de borda único; 1089 testes, 0 falhas, 1 ignorado esperado; núcleo independente e JAR/PF4J OK |
| 6 | [Validação da biblioteca](06-validacao-biblioteca.md) | concluída | Agente fase 6 (Copilot) | — (commit final local; hash obtido no Git, não pode constar do próprio commit) | Consumidor isolado (3 testes) usando somente o JAR do núcleo + JUnit; API/artefato do núcleo sem host/Swing/PF4J/rede; caminho remoto validado (32 testes); JAR/PF4J/scripts/CI conferidos; 1089 testes na raiz, 0 falhas, 1 ignorado esperado; adaptações mortas removidas; documentação atualizada |

Preencher o hash de uma fase ao iniciar a seguinte, consultando o Git; o último
hash pode ser obtido no histórico. Não antecipar um hash nem alterar um commit
para gravá-lo nele mesmo.

## Transferências

Adicionar uma seção por fase ao executá-la:

```text
Fase e agente:
Commit anterior:
Entregas e contratos:
Adaptações temporárias / fase responsável pela remoção:
Verificações, quantidade de testes e resultados:
Compatibilidade e limitações:
Bloqueios / decisões:
Próximo passo:
```

Se uma fase estiver bloqueada, anotar o motivo e as evidências aqui sem marcar
conclusão. Respeitar o protocolo de isolamento de alterações e commit do
controlador.

## Fase 1 — concluída

```text
Fase e agente: Fase 1 — Diagnóstico e contratos; Agente fase 1 (Copilot)
Commit anterior: 36ea9ce ("o plano mvc"); branch mvc; worktree inicial tinha apenas
  docs/plano/mvc/estado.md modificado (linha da Fase 1 em bloqueada, sem commit).
Commit desta fase: criado localmente ao final desta execução; o hash não pode constar
  do próprio commit e deve ser lido do Git e registrado na Fase 2 (ver git log -1).

Entregas e contratos:
  1) Restauração da linha de base (ajuste de fixture preexistente, autorizado pelo
     usuário/orquestrador como opção 1):
     - Falha anterior: mvn -B clean verify = BUILD FAILURE; Tests run: 1025, Failures: 1,
       Errors: 0, Skipped: 1. Falha em
       ConsistenciaRedeFase14Test.selecaoParcialDeDadosDeGanchosPelaRedeEConservadaNaReconexao:
       "Opção ilegal para a decisão COMBATE_DECLARACAO_4: ATIRAR" (ERRO DECISAO_INVALIDA).
       Causa preexistente: navios do fixture tinham canhoes=0 e Combate.acaoPermitida
       (commit 1b03a60) exige canhoesAtuais > 0 para ATIRAR na rodada 2. Reprodução
       isolada 9/9 antes do ajuste.
     - Ajuste em
       src/test/java/com/dsg/nexusmod/mermar/rede/ConsistenciaRedeFase14Test.java:
       os dois navios criados passaram a ter canhoes=1 (substituindo canhoes=0). Para
       preservar a intenção determinística do teste (janela de ganchos sem impactos
       aleatórios da rodada 1), o helper de fixture definirDanoCanhoes marca dano 1 em
       CANHOES durante a rodada 1; após a declaração ATIRAR do convidado na rodada 1,
       restaura o dano para 0 antes de a declaração da rodada 2 ser montada. A rodada 1
       continua usando ATIRAR (legal por rodada <= 1) sem impactos; na rodada 2 o
       convidado usa ATIRAR com canhões ativos, exercitando a regra atual. Nenhuma
       linha de produção, regra ou expectativa não decorrente do fixture foi alterada.
       Um ensaio inicial apenas com canhoes=1 sem o estado de dano apresentou flutuação
       (8 falhas em 20 execuções, por decisões/impactos aleatórios), por isso foi
       substituído pelo fixture determinístico acima.
     - Resultado após o ajuste: mvn -B clean verify = BUILD SUCCESS; Tests run: 1025,
       Failures: 0, Errors: 0, Skipped: 1 (relatórios Surefire: 113 suítes XML).
       Teste isolado do cenário ajustado: 20/20 execuções passaram.
       Teste ignorado esperado: TunelPublicoRealTest (Assumptions.assumeTrue em
       mermar.teste.bore.real=false; integração com bore.pub real desativada por padrão).

  2) Inventário de fronteiras reais e consumidores (tarefa 2):
     - Domínio (`com.dsg.nexusmod.mermar.dominio`, ~24.534 linhas):
       * Partida.java (13.853 linhas): agregado autoritativo sincronizado; aplicarComando,
         sequência/idempotência por jogador, evento público, estado privado por jogador,
         turnos/ações, preparação sincronizada, decisões pendentes, combate naval e de
         tripulação, porto/comércio, rumores/missões, saque/sucessão, visões e JSON do host.
       * Preparacao.java (1.560 linhas): escolha secreta/draft de capitães, lotes,
         suprimento inicial, visão pública/privada de preparação; usa Catalogo e JSON do host.
       * Catalogo.java (1.016 linhas): catálogo imutável carregado por
         ClassLoader.getResourceAsStream("mermar/catalogos/{mapa,capitaes,navios,cartas,fichas}.xml"),
         parser DOM com proteção XXE/DTD externa, validação de placeholders, mapa e fichas;
         consome apenas JDK/XML + slf4j (sem JSON do host).
       * VisaoPublica/VisaoPrivada/VisaoPreparacao: invólucros de JsonObject; pública igual
         para todos, privada calculada por destinatário; Partida.visaoPara compõe
         publica/privada/privado/eventos/decisão pendente.
       * Sala/SalaSnapshot: sala autoritativa de lobby (limites, senha, pronto, conexão,
         reconexão, estado) com snapshot JSON; consumido por ServidorPartida e sala/UI.
       * Demais tipos de domínio que usam JSON do host (27 arquivos): AcaoPorto, AtivacaoNpc,
         Carga, Combate, ControleNpc, DetalhesCarta, EntradaNpc, Especialista,
         EventoDetalhes, Gloria, HabilidadeCapitao, LocalizacaoDano, Missao, Npc, Partida,
         PosicaoNavio, Preparacao, ResumoEventosPublicos, Rodada, Rumor, SalaSnapshot, Saque,
         Tabuleiro, TestePericia, Tripulacao, Turno, VisaoPreparacao, VisaoPrivada,
         VisaoPublica. O domínio não importa Swing/AWT, PF4J nem UI; depende de
         com.dsg.nexusmod.json.* e slf4j.
       * Demais tipos de domínio (Navio, Capitao, Carta, Ficha, MapaCatalogo, Npc, Dado, etc.)
         são usados pelos controllers/telas e por Preparacao/Partida; Dado e Aleatoriedade são
         as portas de aleatoriedade (Partida usa Dado.aleatorio() por padrão; testes injetam
         Dado.comResultadosFixos/comSorteio).
     - Rede (`com.dsg.nexusmod.mermar.rede`, ~3.737 linhas):
       * ServidorPartida.java (850): ServerSocket/TCP, handshake ENTRAR, identidade/token,
         senha, prontidão/início, validação de envelope, aplicação de COMANDO, envio de
         RESULTADO_COMANDO/ERRO, publicação de ESTADO_SALA/ESTADO_PARTIDA autorizada por
         jogador, heartbeat, reconexão/substituição de conexão, processarJogadorPassivo
         (loop limitado a 64 comandos) e contratação de Partida/Dado.aleatorio().
       * ClientePartida.java (624): handshake, identidade/token de reconexão, leitura em
         thread virtual, heartbeat, sequência crescente de comandos (AtomicLong), helpers
         tipados (escolherNavio, mover, rastrear, acaoPorto, resolverDecisao etc.),
         reenviar envelope, desconectar/reconectar/fechar; entrega ao BarramentoRede.
       * SessaoRede.java (342): ciclo de vida anfitrião/convidado, servidor + cliente loopback
         do anfitrião, reconexão, publicação/parada de túnel bore, fechamento de recursos.
       * BarramentoRede.java (108): publicação de Envelope/EstadoConexao para Ouvintes;
         executor padrão = SwingUtilities::invokeLater (EDT) — ponto de acoplamento tecnológico
         a neutralizar na fase 3/4; construtor aceita Executor para testes.
       * Protocolo.java (118): framing 4 bytes big-endian + JSON UTF-8, máximo 1 MiB,
         validação de tamanho/UTF-8/JSON/Envelope, PING/PONG.
       * Envelope.java, TipoMensagem.java, CodigosErro.java, CanalMensagens.java,
         Heartbeat.java, JsonTexto.java, ConfiguracaoRede.java, ConfiguracaoPublicacao.java,
         BinarioBore.java (extração/hash/cache do bore embutido), TunelPublico.java,
         ConviteSala.java, SalaHospedada.java, EnderecoPublico.java, FalhaConexaoException.java,
         ProtocoloException.java.
       * ConfiguracaoRede/ConfiguracaoPublicacao leem mermar/rede.properties; BinarioBore lê
         mermar/bore/v0.6.0/{bore-linux-x86_64,SHA256SUMS} e usa properties do SO/PATH/cache.
     - Apresentação, controllers e estado compartilhado (pacote raiz):
       * MermarEstadoJogo.java: estado da sessão do plugin; catalogo, configuracaoRede,
         SessaoRede, BarramentoRede, cache volátil de último ESTADO_SALA/ESTADO_PARTIDA,
         notificador, callbacks de abertura e modo/capitaes/draft via settings do host;
         não usa campos estáticos de rede/partida.
       * MermarTelaController.java (1.983 linhas): dono do TabuleiroPanel e telas dedicadas,
         ouvinte de rede, timers Swing, rota de movimento (enviarProximoTrecho/verificarProximoTrecho),
         leitura direta de JSON e envio de comandos JSON via SessaoRede. Prioridade de
         apresentação em apresentarVisaoPartida: selecaoEvento do responsável primeiro (retorna),
         atualização de telaResolucaoGloria (retorna), draft/seleção de capitães (draft
         substitui seleção), depois combate/ataque/resumo de início de turno; resumo só abre
         para o jogador ativo, sem decisão pendente, não lido e sem telas dedicadas abertas.
         fecharTelasDedicadas/fecharTelasDedicadasExcetoResumo/onHide/onDispose restauram o
         tabuleiro, param animação, fecham menus/listeners e liberam recursos.
       * MermarAcoesController, MermarSalaController, MermarCapitaesController,
         MermarCartasCatalogoController, MermarCabecalhoPanel/Provider, MermarTelaProvider,
         MermarTemaProvider, MermarSettingsContributor, MermarPlugin: integração PF4J/host,
         contribuições de tela/cabeçalho/tema/settings e injeção de PluginServices/sessão.
       * TabuleiroPanel.java (2.382 linhas): desenho Java2D/Swing + leitura direta de
         visão pública/privada JSON, menus flutuantes, disponibilidade de ações, animação,
         correlação de rota; mistura dados, formatação e desenho.
       * ItensZona.java (coleta itens públicos da zona: navios/NPCs/mercador/fichas/cartas de
         modificação/missões/eventos, rótulos e dados para clique) e DetalheItemZona.java
         (monta seções/linhas/formatos e imagens a partir do JSON/catálogo): misturam
         seleção de dados, regras de apresentação, formatação e desenho. Consumidores:
         TabuleiroPanel, MenuZonaFlutuante, MermarTelaController e testes de painel.
       * Demais telas Swing (TelaCombate, TelaAtaqueMercante, TelaEstaleiro, TelaComercioPorto,
         TelaCompraMercadoria, TelaVendaMercadoria, TelaDraft, TelaSelecaoCapitaes,
         TelaResumoInicioTurno, TelaSelecaoEvento, telas de resolução/relatório, ajuda etc.):
         consomem JSON, catálogo, regras de disponibilidade e SessaoRede; formatam/desenham.
       * Editor de mapa (EditorMapaMermar/Panel/Previa, MapaXmlEditor), ArtesMermar,
         RotulosMapa, TokensCarga, RecompensasPublicas, Notificador/Notificavel, etc.:
         recursos/arte/mapa e utilidades de apresentação; preservar no módulo do plugin.
     - Testes, fixtures, recursos, scripts e CI:
       * 125 arquivos Java de teste (59 em dominio, 20 em rede — incluindo
         RedeFase14Fixture.java — e 46 no pacote raiz incluindo fixtures/apoio);
         113 classes de teste executadas na linha de base; 570 testes de domínio,
         81 de rede e 374 de UI/raiz.
       * Fixtures relevantes: FixtureFase06..12, FixtureMetadados, FixtureMapaOficial,
         RedeFase14Fixture, UiHostFake, NotificacoesFake; resources de teste em
         src/test/resources/{fixture-bore,mermar/catalogos/fixture-teste-*}.
       * Recursos de produção: src/main/resources/mermar/catalogos/*.xml,
         src/main/resources/mermar/rede.properties, src/main/resources/mermar/arte/*.jpeg,
         src/main/resources/plugin.properties, src/main/resources-bin/mermar/bore/v0.6.0/*.
       * PF4J/extensões: MermarTelaProvider, MermarCabecalhoProvider, MermarTemaProvider,
         MermarSettingsContributor (META-INF/extensions.idx gerado pelo
         ExtensionAnnotationProcessor); plugin.properties filtrado pelo Maven com
         plugin.id=mermar/plugin.version=${project.version}.
       * Scripts/CI: mermar.sh (mvn -B -DskipTests clean package; procura
         target/plugin-mermar-*.jar; instala em plugins do NexusMod), editor-mapa.sh
         (mvn compile dependency:build-classpath e classes em target/classes),
         scripts/gerar-site.py (lê target/classes/plugin.properties e recebe JAR),
         scripts/atualizar-bore.sh (caminho src/main/resources-bin e BinarioBore),
         .github/workflows/publicar-pages.yml (instala nexusmod-api do checkout NexusMod,
         mvn -B -DskipTests package, valida target/classes/plugin.properties e
         target/plugin-mermar-${VERSION}.jar). README documenta build/paths/JAR (nota:
         contagem antiga de 857 testes no README está desatualizada; não alterada nesta fase).
     - Acoplamentos de build/host: pom.xml tem nexusmod-api compile (não embutido hoje),
       slf4j-api/flatlaf provided, JUnit test, compiler release 25, resource filtering em
       src/main/resources e resources-bin sem filtro, annotationProcessor PF4J; não há
       shading/dependências de plugin no JAR atual.

  3) Contratos observáveis atuais (tarefa 3):
     - Transporte: TCP; cada mensagem = 4 bytes big-endian de tamanho + corpo JSON UTF-8;
       tamanho >0 e <=1.048.576 bytes; UTF-8 estrito; envelope objeto JSON com campos
       tipo, partida, jogador, sequencia, payload (payload objeto; ausente/null vira vazio).
       Tipos: ENTRAR, BEM_VINDO, ESTADO_SALA, PRONTO, INICIAR, SAIR, COMANDO,
       RESULTADO_COMANDO, ESTADO_PARTIDA, ERRO, PING, PONG. Sequência de envelope >=0;
       comandos exigem sequência >=1 e crescente por jogador.
     - Handshake/identidade: ENTRAR sem token cria J<n> novo com tokenReconexao; com token e
       id reconecta o mesmo assento, exige id/token válidos, devolve BEM_VINDO (jogadorId,
       nome, tokenReconexao, anfitriao, partida, sala) e, se a partida já iniciou, reenvia
       ESTADO_PARTIDA ao reconectado; nova entrada após início é recusada; senha opcional
       da sala; identidade do envelope deve bater com a conexão autenticada; partida
       desconhecida -> PARTIDA_DESCONHECIDA.
     - Comandos: COMANDO transporta {acao,...}. Ações observáveis: ESCOLHER_NAVIO,
       ESCOLHER_CAPITAO_DRAFT, ESCOLHER_SUCESSOR, RESOLVER_DECISAO (decisaoId, opcao,
       dados opcionais), CONFIRMAR_RESUMO (resumoId), ESCOLHER_EVENTO, ADICIONAR_CARTA_TESTE,
       MOVER (zona/porto ou destino), RASTREAR (alvo/investigarRumor), ACAO_PORTO (atividade
       e parâmetros), PASSAR, USAR_CARTA_GLORIA (carta), APOSENTAR, DECLARAR_VITORIA
       (aliases DECLARAR/DECLARAR_META), APLICAR_SAQUE (modo), PAGAR_PERDAO,
       ENTERRAR_OURO (alias ENTERRAR). Atividades de porto em AcaoPorto (vender, comprar,
       estaleiro, recrutar, missão, rumor, investigar rumor, especialista, enterrar ouro etc.).
       Opções de decisões incluem ATIRAR/ABORDAR/FUGIR, USAR_GANCHOS/NAO_USAR,
       USAR_PUAS/NAO_USAR, USAR_CASCO_REFORCADO/NAO_USAR, USAR_HABILIDADE/NAO_USAR,
       opções/índices de cartas/dados e locais de impacto.
     - Respostas e efeitos: RESULTADO_COMANDO tem {sequencia, aplicado, duplicado, resultado};
       resultado aplicado contém sequencia, jogador, acao, opcionalmente opcao/dados/detalhe,
       chaves extras da ação, rodada, jogadorAtivo, acoesRestantes; aplicado=true publica
       ESTADO_PARTIDA autorizado a todos os conectados (mais ESTADO_SALA quando aplicável).
       Sequência <= última sequência do jogador: não reaplica; devolve duplicado=true,
       aplicado=false e o resultado anterior armazenado (inclusive rejeições armazenadas).
       Sequência fora de ordem -> ERRO FORA_DE_ORDEM e não avança estado nem sequência.
       Rejeição de regra -> ERRO {codigo, mensagem}; a sequência é consumida e o resultado
       rejeitado fica armazenado (repetir a mesma sequência retorna duplicado com rejeitado=true);
       não publica ESTADO_PARTIDA. Códigos de rede em CodigosErro (CONEXAO_RECUSADA,
       PARTIDA_DESCONHECIDA, MENSAGEM_INVALIDA, PARTIDA_NAO_INICIADA, COMANDO_INVALIDO,
       FORA_DE_ORDEM) e códigos de RegraJogoException (SALA_CHEIA, NAO_ANFITRIAO,
       INICIO_INVALIDO, FORA_DO_TURNO, SEM_ACOES, AGUARDANDO_DECISAO, DECISAO_INVALIDA,
       MOVIMENTO_INVALIDO, PORTO_PROIBIDO, ACAO_PORTO_*, OURO_INSUFICIENTE,
       DECISAO_INVALIDA, PARTIDA_ENCERRADA, etc.).
     - Visões/autorização: ESTADO_PARTIDA para cada destinatário = visaoPara(jogador) +
       sala (SalaSnapshot). visaoPara contém partida, versao, estado, jogadores, eventos,
       privado (somente do próprio jogador), visaoPublica (idêntica para todos, sem dados
       privados de terceiros), visaoPrivada (somente do destinatário), preparacao (quando há)
       e decisaoPendente somente para o dono (para os demais, aguardandoJogador). Dados
       privados incluem mãos/cartas, carga, ouro enterrado, rumor/missão secreta, saque
       pendente, decisão/mensagens privadas; nunca devem aparecer na visão pública nem em
       outro destinatário. Partida/publicação é calculada no servidor; cliente não envia
       agregados.
     - Fluxo de apresentação: eventos/views da rede chegam via BarramentoRede (por padrão
       EDT) e alimentam MermarEstadoJogo/MermarTelaController; controllers/telas leem JSON e
       enviam comandos via SessaoRede/ClientePartida em threads virtuais quando fora da EDT;
       prioridade/fechamento de telas conforme item 2; rota de movimento correlaciona
       RESULTADO_COMANDO por sequência e ESTADO_PARTIDA, interrompe em falha/timeout/decisão,
       chama animação no TabuleiroPanel e só então apresenta a próxima tela; onHide/onDispose
       cancelam timers, fecham menus/telas, removem ouvintes e param animação; notificações
       são encaminhadas pelo Notificador ao host. A animação/renderização permanecem na view.

  4) Contratos-alvo iniciais definidos para a migração (tarefa 4; não são formato definitivo
     antes da validação das fases seguintes):
     - Comando de caso de uso: intenção tipada (ação + parâmetros validados) despachada ao
       agregado/serviço autoritativo; resultado tipado com aplicado/duplicado/sequência e
       dados públicos da transição; erro tipado por código estável equivalente aos códigos
       atuais; consulta/visão autorizada devolve snapshot público idêntico para todos e
       snapshot privado somente do destinatário. Nada de entidades/agregados completos no
       cliente. Na Fase 2 o adaptador XML/JSON do host pode permanecer no núcleo como dívida
       explícita; a troca para tipos próprios é da Fase 3.
     - Model de tela -> controller MVC -> entrada tipada -> caso de uso: model contém apenas
       dados de apresentação já autorizados e disponibilidade/motivos; controller traduz
       seleção em comando tipado e resultado/visão em novo model; não altera entidades nem
       recalcula regras; identidade/authorização vêm da sessão autenticada, não do payload
       da tela; ações indisponíveis exibem motivo derivado do estado neutro, e a validação
       final permanece no domínio/servidor.
     - Estado de fluxo compartilhável: estado neutro com etapa atual, opções disponíveis,
       motivos de bloqueio, identificação de decisão pendente e efeitos de transição; sem
       Swing, sem JSON do host e sem dados privados de terceiros; criação de componentes,
       layout, desenho, ícones e animação continuam na tecnologia; sinais explícitos de
       conclusão de animação e agenda/relógio injetados.
     - Adaptadores: porta de partida/casos de uso com adaptador local (testes/consumidor
       independente) e adaptador remoto sobre o protocolo existente; ambos usam os mesmos
       casos de uso autoritativos; o servidor continua autoritativo; adaptadores de
       protocolo/resource/configuração ficam nas bordas, preservando compatibilidade por
       conversão de nomes/valores opcionais/erros/sequências. Barramento neutro com executor
       injetado; adapter Swing/EDT fica no plugin (Fase 3/4/5).
     - Dono das decisões: domínio/agregado decide regras, invariantes, fases, desfechos e
       aleatoriedade; servidor decide autenticação, sequência/idempotência, reconexão e
       publicação autorizada; aplicação/coordenação compartilhável (Fase 4) decide caso de
       uso, fluxo e disponibilidades; controller traduz model<->comando; view decide
       renderização/interação/animação; adaptadores decidem wire/transporte/recursos.
       Modelos são atualizados somente a partir de visões autorizadas e resultados de casos
       de uso; incompatibilidades de protocolo são evitadas por conversão na borda e testes
       de contrato com dois jogadores, duplicata, rejeição, reconexão e visualização pública
       contra vazamento privado.

  5) Estratégia de extração gradual para a Fase 2 (tarefa 5):
     - Recomendação de reator mínimo com 3 módulos, justificada pelo grafo real de
       dependências (o domínio não usa rede/UI; a rede usa domínio; o plugin usa ambos) e
       pela exigência da Fase 3 de compilar o núcleo sem rede/Swing:
       * mermar-core: com.dsg.nexusmod.mermar.dominio (e, na Fase 4, aplicação/fluxo
         compartilhável). Mantém temporariamente dependência compile de nexusmod-api para
         JSON do host e slf4j-api; recursos mermar/catalogos/*.xml.
       * mermar-rede: com.dsg.nexusmod.mermar.rede (protocolo, cliente/servidor, sessão,
         bore, configurações e BarramentoRede). Depende de mermar-core, nexusmod-api JSON e
         slf4j-api; recursos mermar/rede.properties e mermar/bore/. É adaptador externo,
         não parte do núcleo independente. Alternativa mínima de 2 módulos (dominio+rede no
         mesmo JAR) é possível, mas exigirá uma nova divisão na Fase 3 para cumprir a
         ausência de rede/Swing; por isso a divisão em 3 é preferível já na Fase 2.
       * plugin-mermar (pacote raiz atual): UI Swing/Java2D, controllers, estado do plugin,
         providers PF4J, recursos de arte e plugin.properties; depende de mermar-core e
         mermar-rede; mantém flatlaf/slf4j provided e nexusmod-api.
     - Dívidas explícitas a manter e remover nas fases responsáveis: JSON do host no
       mermar-core (remover na Fase 3, movendo conversão para adaptadores externos ao
       núcleo); Catalogo/leitura XML e logging no core (separar carregador na Fase 3);
       BarramentoRede com default SwingUtilities::invokeLater (neutralizar executor na
       Fase 3 e manter implementação EDT no plugin; até lá não declarar neutralidade total);
       Dado.aleatorio()/sessão/Partida default e automação de jogador passivo (injetar
       portas/políticas nas Fases 3/4); previsões/regras duplicadas em telas e
       ItensZona/DetalheItemZona (Fase 5).
     - Conservação do empacotamento e caminhos: manter o pom raiz como artifactId
       plugin-mermar (jar) com <modules> para mermar-core/mermar-rede, ou, se virar
       agregador, ajustar todos os consumidores conjuntamente. Preferência: manter
       target/plugin-mermar-0.0.7.jar e target/classes/plugin.properties na raiz para não
       quebrar mermar.sh, scripts/gerar-site.py e CI. O plugin deve incorporar as classes
       de mermar-core/mermar-rede no JAR do plugin (shade/unpack seguro) sem embutir
       nexusmod-api, flatlaf, slf4j-api ou PF4J do host, sem duplicar APIs do host e sem
       assumir que o host/PF4J resolverá dependências Maven; verificar com jar tf,
       plugin.properties, META-INF/extensions.idx (4 providers), recursos XML/imagens,
       bore/SHA256 e smoke test no host se possível. Não alterar a versão Java (release 25)
       nem scopes provided.
     - Recursos e testes: mover catalogs XML junto com Catalogo (core), rede.properties e
       resources-bin/bore junto com rede, arte/plugin.properties junto com o plugin; manter
       caminhos lógicos mermar/... para não alterar ClassLoader e fixtures; mover testes
       de dominio (59 arquivos/570 testes + FixtureFase*/FixtureMetadados) e rede (20/81 +
       RedeFase14Fixture) com seus recursos de teste; manter testes de UI/fixtures raiz no
       plugin; preservar pacotes para reduzir mudanças; investigar descoberta Surefire e
       contagens (esperado 1025 executados, 1 ignorado permitido) em mvn -B clean verify.
     - Scripts/CI: ajustar editor-mapa.sh (classpath precisa incluir classes/JARs dos
       módulos se o plugin não expuser target/classes do core; hoje usa target/classes +
       dependency:build-classpath), mermar.sh (se JAR final continuar na raiz, manter; se
       não, alterar find/cópia), scripts/atualizar-bore.sh (novo caminho de
       resources-bin/BinarioBore se mover), scripts/gerar-site.py e workflow (JAR/properties
       e mvn package de todos os módulos), README (comandos/paths/contagem antiga de testes)
       e .vscode settings; não presumir que um JAR Maven com dependências seja carregado
       automaticamente pelo host.

  6) Testes de caracterização (tarefa 6):
     - Cobertura existente considerada linha de base comportamental: 1025 testes verdes
       (570 domínio, 81 rede, 374 UI/raiz), incluindo PartidaTest/PartidaVisaoTest/
       RegraAcoesTurnoTest/PreparacaoTest/CombateNaval*/CombateRegras*/Rumor*/Missao*/Saque/
       Sucessao, ProtocoloTest/ServidorClienteTest/ConsistenciaRedeFase14Test/
       TabuleiroRedeTest/TurnoRedeTest/ComercioRedeTest/PreparacaoRedeTest/
       PartidaCompletaRedeTest/JogadorPassivoRedeTest/HeartbeatTest/TunelPublicoTest/
       SessaoRedePublicacaoTest, e UI MermarTelaControllerTest/MermarAcoesControllerTest/
       MermarEstadoJogoTest/TabuleiroPanelVisaoTest/TelaCombateTest/InformacoesPanelTest/
       DemandasPanelTest etc. A suíte atual cobre ordem de telas, decisões, rejeição,
       duplicata, reconexão, isolamento privado e renderização headless; serve de
       caracterização para a modularização estrutural da Fase 2.
     - Lacunas identificadas para as próximas fases (não foram adicionadas agora porque a
       Fase 1 não migrou fluxo de comportamento e a Fase 2 é estrutural; adicionar somente
       quando o fluxo correspondente for migrado):
       * Fase 3: contrato de compatibilidade serializada/golden de todos os campos de
         visões/resultados e conversão de adaptadores; ERRO/rejeição/duplicata no nível de
         protocolo com sequência consumida; visões de dois jogadores para cada decisão
         migrada.
       * Fase 3/5: política de entrega do BarramentoRede no executor padrão EDT,
         remoção/cancelamento de ouvintes e ciclo de vida de timers/recursos.
       * Fase 4/5: prioridade combinada de telas concorrentes (seleção de evento x glória x
         draft/seleção x combate/ataque x resumo), transições de reconexão com múltiplas
         pendências e rota de movimento com respostas fora de ordem/timeout/interrupção.
       * Fase 5: testes diretos de ItensZona/DetalheItemZona (seleção de dados, rótulos,
         formatação e privacidade) e de models de tela/controllers sem Swing/JSON.
       * Fase 2/6: carregamento do plugin empacotado/PF4J e do bore a partir do JAR,
         resources pelo ClassLoader e smoke test do host no ambiente disponível.
     - Nenhum teste novo de comportamento foi adicionado nesta fase; a única alteração de
       teste foi o fixture autorizado de ConsistenciaRedeFase14Test descrito acima.

Adaptações temporárias / fase responsável pela remoção:
  Nenhuma adaptação temporária em produção foi introduzida nesta fase. O ajuste de fixture
  em ConsistenciaRedeFase14Test fica no teste e pode ser mantido enquanto esse cenário
  usar rodada 1 sem impactos; a Fase 2 deve preservá-lo ao mover os testes de rede.
  Dívidas a remover nas fases seguintes: JSON do host no núcleo (Fase 3), carregador XML/
  logging fora do núcleo (Fase 3), Swing/EDT no BarramentoRede (Fase 3, com adaptador no
  plugin), políticas/aleatoriedade/automação de jogador passivo no núcleo (Fases 3/4),
  regras de disponibilidade/formatação em telas e ItensZona/DetalheItemZona (Fase 5).

Verificações, quantidade de testes e resultados:
  Ambiente: OpenJDK 25.0.4 (Amazon Corretto 25.0.4.7.1), Apache Maven 3.9.16,
  nexusmod-api 1.0.0 presente em ~/.m2/repository/com/dsg/nexusmod/nexusmod-api/1.0.0/.
  Antes do ajuste (baseline bloqueada):
    Comando: mvn -B clean verify
    Resultado: BUILD FAILURE (exit 1) — Tests run: 1025, Failures: 1, Errors: 0, Skipped: 1
    Falha: ConsistenciaRedeFase14Test.selecaoParcialDeDadosDeGanchosPelaRedeEConservadaNaReconexao
  Depois do ajuste (baseline restaurada):
    Comando: mvn -B clean verify
    Resultado: BUILD SUCCESS (exit 0) — Tests run: 1025, Failures: 0, Errors: 0, Skipped: 1
    Evidência: 113 arquivos TEST-*.xml em target/surefire-reports; soma reportada = tests=1025,
    failures=0, errors=0, skipped=1. Único teste ignorado:
    com.dsg.nexusmod.mermar.rede.TunelPublicoRealTest (Assumptions.assumeTrue em
    mermar.teste.bore.real=false; integração com bore.pub real desativada por padrão).
    Isolado do cenário ajustado: 20 execuções, 20 passes.
    Empacotamento verificado: target/plugin-mermar-0.0.7.jar (10.319.438 bytes),
    target/classes/plugin.properties com plugin.version=0.0.7, META-INF/extensions.idx com
    4 providers PF4J, recursos mermar/catalogos/*.xml, rede.properties e
    mermar/bore/v0.6.0/bore-linux-x86_64 + SHA256SUMS presentes no JAR.
  Nenhum comando com -DskipTests foi usado na verificação da fase.

Compatibilidade e limitações:
  - Nenhuma regra de produção, protocolo, UI, formato de mensagem, ordem de fluxo ou
    conteúdo foi alterada nesta fase; a aplicação compilou e os 1024 testes restantes
    continuaram verdes após o ajuste de fixture. O JAR, plugin.properties, recursos,
    processador PF4J e scripts permanecem compatíveis no estado atual (não modularizado).
  - Limitação assumida: a linha de base só foi possível após decisão do usuário/orquestrador
    de ajustar o fixture (opção 1); a regra Combate.acaoPermitida permanece intacta.
  - Limitação de ambiente: TunelPublicoRealTest é ignorado por padrão (depende de rede
    externa bore.pub); não é falha nem teste não descoberto.
  - Limitação de evidência: o carregamento pelo NexusMod host e a integração PF4J em tempo
    de execução não foram executados nesta fase (sem host/ambiente de desktop); o JAR e
    metadados foram inspecionados, e a verificação real de carregamento é responsabilidade
    da Fase 2/6 conforme o plano.
  - README ainda menciona contagem antiga de 857 testes; não foi alterado nesta fase porque
    a contagem atual e os comandos de build serão atualizados ao ajustar scripts/CI na
    Fase 2/6 (registrado como pendência documental).
  - O inventário/contratos acima descrevem símbolos e arquivos atuais; não usar números de
    linha antigos após a modularização.

Bloqueios / decisões:
  - Bloqueio anterior (linha de base vermelha) resolvido: decisão explícita do
    usuário/orquestrador pela opção 1 (ajustar fixture, sem alterar produção nem regra de
    Combate.acaoPermitida); evidências antes/depois acima. Sem bloqueios remanescentes.
  - Decisão registrada para a Fase 2: não assumir que PF4J/host carrega dependências Maven;
    preferir 3 módulos e incorporar core/rede ao JAR do plugin, preservando o caminho do
    artefato ou atualizando todos os consumidores (scripts/CI/README) conjuntamente.
  - Decisão/limitação de escopo: BarramentoRede permanece com default Swing/EDT na Fase 2;
    sua neutralização pertence à Fase 3 (adaptador Swing no plugin) e não se deve declarar
    o núcleo independente antes disso nem antes de remover JSON do host.

Próximo passo:
  Iniciar a Fase 2 ([02-modularizacao.md](02-modularizacao.md)) com agente novo, lendo este
  estado, os contratos/inventário acima e o commit desta fase. Ponto de entrada concreto:
  criar o reator mantendo o caminho do plugin/JAR; mover dominio (com catalogos/*.xml,
  testes e fixtures) para mermar-core, rede (com rede.properties, bore e testes/fixture)
  para mermar-rede, deixando UI/controllers/PF4J no plugin-mermar; configurar o
  empacotamento embutindo core/rede sem APIs provided/host; ajustar/verificar scripts,
  editor, gerador de site, workflow PF4J e README; e executar mvn -B clean verify com
  relatórios comparáveis (esperado 1025 executados, 1 ignorado permitido) antes de
  inspecionar o JAR e criar o commit local da Fase 2. Registrar o hash desta Fase 1
  na transferência da Fase 2.
```

## Fase 2 — concluída

```text
Fase e agente: Fase 2 — Modularização incremental; Agente fase 2 (Copilot)
Commit anterior: d80a3e6 ("ajustes"), sucessor de 71b0b6a (commit da Fase 1), branch mvc;
  worktree limpo no início (git status --short vazio; git log -3 = d80a3e6, 71b0b6a, 36ea9ce).
  Hash 71b0b6a registrado na linha da Fase 1 do estado.md. Commit desta fase: criado
  localmente ao final; hash não pode constar do próprio commit e fica para a Fase 3.

Entregas e contratos:
  1) Reator Maven mínimo na raiz (`mvn -B clean verify` percorre todos os módulos):
     - `pom.xml` raiz: `com.dsg.nexusmod:plugin-mermar-parent:0.0.7` (packaging pom),
       parent/agregador, dependencyManagement e pluginManagement; Java release/source/target 25
       preservados; surefire headless/UseG1GC preservado.
     - `mermar-core` (`com.dsg.nexusmod:mermar-core:0.0.7`): `com.dsg.nexusmod.mermar.dominio`
       (87 arquivos main), `src/main/resources/mermar/catalogos/*.xml` (6 arquivos, filtragem
       true como antes), 60 arquivos de teste (59 de domínio + `FixtureMapaOficial`) e 5
       `fixture-teste-*.xml` em test resources. Dependências: nexusmod-api compile
       (temporariamente para `com.dsg.nexusmod.json.*`), slf4j-api provided, junit-jupiter
       test. Publica `mermar-core-0.0.7.jar` e `mermar-core-0.0.7-tests.jar` (maven-jar-plugin
       test-jar ligado em process-test-classes para o fixture `FixtureMapaOficial` usado pelos
       testes do plugin; `mvn -B clean test` validado).
     - `mermar-rede` (`com.dsg.nexusmod:mermar-rede:0.0.7`): `com.dsg.nexusmod.mermar.rede`
       (20 arquivos main), `src/main/resources/mermar/rede.properties` (filtragem true),
       `src/main/resources-bin/mermar/bore/v0.6.0/{bore-linux-x86_64,SHA256SUMS,LICENSE-bore.txt}`
       (filtragem false), 20 arquivos de teste (inclui `RedeFase14Fixture`) e
       `fixture-bore/{bore-fake,SHA256SUMS}` em test resources. Dependências: mermar-core,
       nexusmod-api compile, slf4j-api provided, junit-jupiter test. Continua módulo adaptador
       externo (não é o núcleo independente).
     - `plugin-mermar` (`com.dsg.nexusmod:plugin-mermar:0.0.7`): 60 arquivos main restantes do
       pacote raiz (UI Swing/Java2D, controllers, estado, editor de mapa, providers PF4J),
       45 arquivos de teste restantes (inclui `UiHostFake`/`NotificacoesFake` e fixtures de UI)
       e 17 recursos (plugin.properties filtrado, 15 imagens em mermar/arte e
       MermarLookAndFeel.properties). Dependências: mermar-core, mermar-rede, nexusmod-api
       compile, slf4j-api provided, flatlaf provided, junit-jupiter test e mermar-core test-jar
       test. ExtensionAnnotationProcessor PF4J fica somente neste módulo.
     - Empacotamento: maven-shade-plugin 3.6.0 no `package` de plugin-mermar inclui SOMENTE
       `mermar-core` e `mermar-rede` no JAR final; `createDependencyReducedPom=false`; filtros
       removem MANIFEST e META-INF/maven das dependências. Host APIs (`nexusmod-api`/json,
       nexusmod-domain, pf4j, java-semver, slf4j, flatlaf) não são embutidas.
     - Pacotes, caminhos lógicos dos recursos (`mermar/...`) e fixtures foram preservados; não
       houve ampliação de API pública.
  2) Contrato de artefato/caminhos e consumidores atualizados conjuntamente:
     - O JAR público passou de `target/plugin-mermar-0.0.7.jar` para
       `plugin-mermar/target/plugin-mermar-0.0.7.jar`; o descritor filtrado passou para
       `plugin-mermar/target/classes/plugin.properties` (plugin.version=0.0.7).
     - Atualizados: `mermar.sh` (find em plugin-mermar/target), `editor-mapa.sh`
       (mvn -pl plugin-mermar -am package dependency:build-classpath, classpath em
       plugin-mermar/target/editor-classpath.txt + plugin-mermar/target/classes, que resolve
       mermar-core/mermar-rede e dependências), `scripts/gerar-site.py` (default de properties),
       `.github/workflows/publicar-pages.yml` (PROPS/JAR/gerar-site nos novos caminhos),
       `scripts/atualizar-bore.sh` (diretório e BinarioBore em mermar-rede),
       `THIRD-PARTY-NOTICES.md`, `.gitignore` (`target/` em todos os módulos) e `README.md`
       (módulos, comandos, caminhos de JAR/properties/recursos/editor e contagem atual de
       testes). `MapaXmlEditor`/`EditorMapaMermar` resolvem o mapa padrão em
       `mermar-core/src/main/resources/mermar/catalogos/mapa.xml`; adicionado teste em
       `MapaXmlEditorTest` cobrindo a resolução padrão do arquivo do módulo core.
  3) Dívidas temporárias explícitas transferidas à Fase 3:
     - `mermar-core` depende de `nexusmod-api` compile para JSON do host
       (`com.dsg.nexusmod.json.*`; 29 arquivos de domínio usam JSON) — remover na Fase 3,
       criando tipos/adaptadores próprios; o núcleo NÃO é declarado independente.
     - `mermar-core` ainda contém carregamento/validação de catálogos XML e logging slf4j —
       separar carregador/adaptadores na Fase 3.
     - `BarramentoRede` em `mermar-rede` mantém executor padrão `SwingUtilities::invokeLater`
       (EDT) — neutralizar na Fase 3 com executor injetado; adaptador Swing/EDT fica no
       plugin.
     - `Dado.aleatorio()`/defaults de Partida e automação de jogador passivo permanecem como
       nas fases 3/4; previsões/regras duplicadas em telas/ItensZona/DetalheItemZona na Fase 5.
     - `nexusmod-api` compile também traz transitivamente nexusmod-domain/pf4j/java-semver ao
       classpath de compilação do core; não são embutidos no JAR e devem sair quando o core
       deixar de depender do host (Fase 3).
     - `plugin-mermar` usa `mermar-core-0.0.7-tests.jar` para o fixture `FixtureMapaOficial`
       nos testes de UI; se a Fase 3/6 reorganizar fixtures, manter o test-jar ou substituir
       conjuntamente. O editor de desenvolvimento depende do caminho de fonte do core
       (`mermar-core/src/main/resources/...`) para o mapa padrão.
  4) Compatibilidade preservada: comportamento, regras, protocolo, recursos e mesmos 113
     suites de teste; nenhuma regra/UI/algoritmo foi alterado, só estrutura de módulos,
     caminho do artefato/consumidores e resolução do caminho do editor.

Adaptações temporárias / fase responsável pela remoção:
  - Dependência compile de nexusmod-api/json no mermar-core: remover na Fase 3.
  - Carregador XML/logging no mermar-core: separar na Fase 3.
  - Swing/EDT padrão no BarramentoRede: neutralizar na Fase 3 (adaptador Swing no plugin).
  - Defaults de aleatoriedade/sessão/automação de jogador passivo (Dado/Partida): Fases 3/4.
  - Regras/previsões duplicadas em telas e ItensZona/DetalheItemZona: Fase 5.
  - Test-jar de fixtures do core consumido por testes do plugin e caminho de fonte do editor:
    revisar nas Fases 3/6 se a estrutura de módulos/fixtures mudar.

Verificações, quantidade de testes e resultados:
  Ambiente: OpenJDK 25.0.4 (Amazon Corretto 25.0.4.7.1), Apache Maven 3.9.16,
  nexusmod-api 1.0.0 em ~/.m2/repository.
  Linha de base antes da modularização (handoff d80a3e6): `mvn -B clean verify` = BUILD SUCCESS;
  Tests run: 1030, Failures: 0, Errors: 0, Skipped: 1 (113 suítes). Diferença em relação ao
  relato da Fase 1 (1025): o commit d80a3e6 ("ajustes", posterior à Fase 1) adicionou 5 testes
  em MenuAcoesFlutuanteTest e alterou MenuZonaFlutuante/TabuleiroPanel/README; nenhum teste
  foi removido ou ocultado. Após a movimentação estrutural pura, `mvn -B clean verify` =
  BUILD SUCCESS com 1030 testes, mesmas 113 suítes (diff da lista de suítes vazio).
  Execução final (com 1 teste novo de resolução do mapa do editor):
    Comando: mvn -B clean verify
    Resultado: BUILD SUCCESS (exit 0) — Tests run: 1031, Failures: 0, Errors: 0, Skipped: 1
    Evidência Surefire (soma de TEST-*.xml):
      mermar-core: 51 suítes, 570 testes, 0 falhas/erros, 0 ignorados;
      mermar-rede: 19 suítes, 81 testes, 0 falhas/erros, 1 ignorado
        (TunelPublicoRealTest, Assumptions.assumeTrue em mermar.teste.bore.real=false);
      plugin-mermar: 43 suítes, 380 testes, 0 falhas/erros, 0 ignorados;
      total: 113 suítes, 1031 testes, 0 falhas, 0 erros, 1 ignorado esperado.
    `mvn -B clean test` = BUILD SUCCESS (1031 testes, 1 ignorado), comprovando o test-jar do
    core a partir de build limpo. Nenhum uso de -DskipTests na
    verificação; nenhum teste existente removido ou alterado (somente 1 teste novo no editor).
  Artefato empacotado e metadados:
    - plugin-mermar/target/plugin-mermar-0.0.7.jar: 10.335.684 bytes, SHA-256
      04b5719381e08a925cf2417d34e7ecd1c76d8b4ba52058271500772b142ed6a3.
    - plugin.properties produzido com plugin.version=0.0.7; META-INF/extensions.idx com 4
      providers (MermarTemaProvider, MermarSettingsContributor, MermarTelaProvider,
      MermarCabecalhoProvider); MANIFEST Java-Version 25; 172 entradas de domínio, 35 de rede
      e 311 classes raiz do plugin.
    - Recursos no JAR: mermar/catalogos/{mapa,mapa_v1,capitaes,cartas,fichas,navios}.xml,
      mermar/rede.properties, mermar/bore/v0.6.0/{bore-linux-x86_64,SHA256SUMS,LICENSE-bore.txt},
      15 imagens mermar/arte/*.jpeg, MermarLookAndFeel.properties. Binário bore confere com
      SHA-256 60548b7a145ba334981b19fda7cd0210d24a108a3d0dc113919b33fd2eaa90ab (fonte e JAR).
    - Jar sem classes/recursos de host: nenhuma entrada org/pf4j, com/dsg/nexusmod/json,
      com/dsg/nexusmod/domain, com/dsg/nexusmod/osgi|di|ui, org/slf4j ou com/formdev;
      META-INF/maven contém apenas plugin-mermar (poms das dependências filtrados).
  Smoke test real de carregamento PF4J (sem GUI, host libs de ../NexusMod):
    - Com DefaultPluginManager (pf4j 3.13.0) apontado para o JAR do plugin, com
      classpath das libs do NexusMod-app: loadPlugins/startPlugins => loaded=1,
      plugin=mermar version=0.0.7 state=STARTED class=com.dsg.nexusmod.mermar.MermarPlugin;
      MermarPlugin.start carregou o Catalogo (log "343 itens conferidos") com classloader
      org.pf4j.PluginClassLoader; resources (mapa/capitaes.xml, rede.properties, bore,
      arte_tabuleiro.jpeg, plugin.properties, extensions.idx) resolveram via URL jar:file;
      extensions=4; stopPlugins/unloadPlugins OK.
  Scripts/CI: `bash -n` em mermar.sh, editor-mapa.sh e scripts/atualizar-bore.sh OK; compilação
    sintática de scripts/gerar-site.py OK; gerar-site.py gerou index/plugin.xml/SHA256SUMS e
    copiou o JAR para releases/mermar-0.0.7.jar usando os novos caminhos (saída temporária
    removida); editor-mapa.sh resolveu 18 entradas de classpath incluindo mermar-core/rede,
    plugin classes, nexusmod-api e flatlaf (execução headless atingiu Swing/HeadlessException
    como esperado; GUI requer display). Workflow CI e README revisados; não executados no
    GitHub nem no GUI completo do NexusMod neste ambiente.

Compatibilidade e limitações:
  - Comportamento, regras, protocolos, formatos de mensagem, UI e fixtures preservados: os
    1030 testes preexistentes continuaram verdes e as 113 suítes são as mesmas; o único
    acréscimo é 1 teste de resolução de caminho do editor.
  - Pacotes Java e caminhos lógicos de recursos foram mantidos, evitando alteração de
    ClassLoader/descoberta; o JAR do plugin incorpora core/rede sem APIs do host.
  - Limitação de contrato externo: consumidores fora deste repositório que usavam
    `target/plugin-mermar-*.jar` ou `target/classes/plugin.properties` precisam usar o novo
    caminho em `plugin-mermar/target/`; todos os consumidores internos foram atualizados.
  - Limitação de ambiente: não há display para abrir a UI completa do NexusMod nem validar
    hot deploy/AppImage; o carregamento PF4J foi comprovado com as bibliotecas do host em
    modo headless (MermarPlugin STARTED, catálogo e recursos carregados).
  - `mvn install`/publicação remota não foram executados; o workflow de GitHub Pages foi
    validado apenas por inspeção e pelo gerador de site local.

Bloqueios / decisões:
  - Sem bloqueios. Decisão de layout: raiz como parent/agregador `plugin-mermar-parent`
    com três módulos (`mermar-core`, `mermar-rede`, `plugin-mermar`); o JAR do plugin
    permanece único e carregável via shade restrito, e todos os consumidores de caminho
    foram atualizados conjuntamente.
  - O núcleo NÃO é declarado independente nesta fase; JSON do host, XML/logging e
    BarramentoRede/Swing permanecem dívidas explícitas para a Fase 3.

Próximo passo:
  Iniciar a Fase 3 ([03-fronteira-dominio.md](03-fronteira-dominio.md)) com agente novo e
  contexto próprio, lendo este estado, o commit da Fase 2 e os pontos de entrada atuais:
  `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio` (29 arquivos usando JSON do
  host), `mermar-core/src/main/java/com/dsg/nexusmod/mermar/dominio/Catalogo.java`,
  `mermar-rede/src/main/java/com/dsg/nexusmod/mermar/rede/BarramentoRede.java`, os POMs dos
  três módulos e os testes/fixtures movidos. A Fase 3 deve registrar o hash do commit desta
  Fase 2 na linha da Fase 2 da tabela acima.
```

## Fase 3 — concluída

```text
Fase e agente: Fase 3 — Fronteira tipada e domínio independente; Agente fase 3 (Copilot)
Commit anterior: 176e0ee ("Fase 2: modularização incremental do plugin Mermar"), sucessor de
  d80a3e6 e 71b0b6a, branch mvc; worktree limpo no início (git status --short vazio;
  git log -3 = 176e0ee, d80a3e6, 71b0b6a). Hash 176e0ee registrado na linha da Fase 2.
  Commit desta fase: criado localmente ao final; o hash não pode constar do próprio commit
  e deve ser lido do Git e registrado pela Fase 4.

Entregas e contratos:
  1) Modelo neutro do núcleo (`com.dsg.nexusmod.mermar.dominio.json`):
     `ValorJson` selado, `ObjetoJson`, `ListaJson`, `TextoJson`, `NumeroJson`,
     `BooleanoJson`, `NuloJson`, com imutabilidade profunda, cópias defensivas (`copia()`),
     validação equivalente ao JSON do host (chave nula, tipos divergentes, nulos explícitos,
     ausência de chave, `toJavaObject` imutável, coleções copiadas). Todos os arquivos
     main/test de `mermar-core` migrados; nenhuma referência a `com.dsg.nexusmod.json`
     permanece no núcleo. `mermar-core/pom.xml` perdeu `nexusmod-api` e `slf4j-api`:
     dependency:tree mostra somente JUnit em escopo test; jdeps do JAR do core mostra apenas
     `java.base` e `java.xml`.
  2) Fronteira tipada e snapshots autorizados:
     - `ComandoJogo` (ação normalizada, cópia segura, acessores tipados, `copiaBuilder`/`com`);
       `Partida.aplicarComando(String,long,ComandoJogo)` é a API pública; o overload de
       `ObjetoJson` ficou apenas package-private para os testes de domínio existentes.
     - `Partida.ResultadoComando` mantém `aplicado/duplicado/sequencia/resultado` com cópia
       defensiva, `paraDocumento()`/`paraJson()` e acessores tipados (`jogador`, `acao`,
       `detalhe`, `opcao`, `rodada`). Rejeição consome sequência e fica armazenada; duplicata
       devolve o resultado anterior inclusive rejeitado; sequência fora de ordem não avança.
     - `VisaoJogador` (retorno de `Partida.visaoPara`) reúne visão pública, visão privada do
       dono, preparação, decisão pendente somente do dono e `aguardandoJogador`, valida
       identidade (`paraJogador` recusa outro solicitante), compara o documento com as
       visões pública/privada e usa cópias seguras. `VisaoPublica`, `VisaoPrivada` (dono e
       `paraJogador`), `VisaoPreparacao` (dono e `privadaParaJogador`) e `SalaSnapshot`
       passaram a usar o modelo neutro com validações/cópias. `Preparacao.visaoPara` passa o
       dono da preparação; `definirEstadoPrivado`/`estadoPrivado` copiam o estado privado.
     - `DiarioComandos` (package-private) foi extraído internamente de `Partida` para a
       memória de sequências/resultados/rejeições; a sincronização (`synchronized` em
       `Partida`), a ordem e o tratamento de duplicata/rejeição foram preservados. Nenhuma
       divisão ampla ou arriscada de `Partida` foi feita.
  3) Adaptador externo de protocolo (`mermar-rede`):
     - `AdaptadorProtocoloJson`: conversões host<->núcleo (`paraNucleo`/`paraHost`),
       `paraComando`, `paraHost(ResultadoComando/VisaoJogador/VisaoPublica/VisaoPrivada/
       VisaoPreparacao/SalaSnapshot)` e `salaSnapshotDeHost`; preserva nomes, ordem das
       chaves, tipos, nulos explícitos, ausência de opcionais e formato de resultado
       (`sequencia`, `aplicado`, `duplicado`, `resultado`). Usado em `ServidorPartida` e no
       `SalaPanel` do plugin; nenhum tipo do host atravessa o núcleo.
     - `Partida`/`ServidorPartida`/`ClientePartida`/plugin consumindo a borda adaptada;
       `JogadorPassivo` continua na rede com conversão pelo adaptador.
  4) Catálogo separado do carregador/recursos/logging:
     - `Catalogo` ficou como modelo puro de dados, sem XML, `ClassLoader` ou logging, com
       `Catalogo.Dados` e `Catalogo.de(Dados)` (cópia defensiva e validação de nulos/
       quantidades); `dados()` permite reconstrução por adaptadores.
     - `com.dsg.nexusmod.mermar.recursos.CatalogoXml` concentra todo o parser/validação XML
       (XXE/DTD, placeholders, mapa, fichas, quantidades etc.) e entrega avisos por
       `Consumer<String>` injetado; recursos `mermar/catalogos/*.xml` permanecem entregues no
       core/JAR. Chamadas de produção e testes migradas para `CatalogoXml.carregar`/
       `carregarProvisorio`. README e javadocs documentam o consumidor independente (dados
       programáticos via `Catalogo.de` ou recursos XML fornecidos pelo seu ClassLoader).
  5) Fronteira de notificações/executores neutra:
     - `BarramentoRede` não importa mais Swing nem possui construtor sem executor; o
       `Executor` é obrigatório e injetado. `SessaoRede` trocou o construtor de um argumento
       por `(ConfiguracaoRede, Executor)`.
     - O adaptador de apresentação `ExecutorEdtSwing` (SwingUtilities.invokeLater) ficou no
       plugin e é injetado em `MermarEstadoJogo`, preservando a política EDT do plugin.
  6) Testes novos (11): `ObjetoJsonTest` (2), `FronteiraDominioTest` (2),
     `CatalogoIndependenteTest` (2), `AdaptadorProtocoloJsonTest` (3),
     `FronteiraRedeDoisJogadoresTest` (1) e `ExecutorEdtSwingTest` (1). Cobrem cópias/
     validação neutra, comandos/resultados, rejeição/duplicata/sequência, sigilo de dois
     jogadores (decisão, cartas/preparação, estado privado), autorização por identidade,
     conversão host<->núcleo, catálogo independente/validação XML e despacho na EDT.

Adaptações temporárias / fase responsável pela remoção:
  - A UI do plugin (telas, controllers, `TabuleiroPanel`, `ItensZona`/`DetalheItemZona`)
    ainda lê o JSON do host recebido da rede; a migração de modelos de tela/controllers para
    models neutros é das Fases 4/5 (o adaptador de protocolo fica só na borda).
  - O overload package-private `Partida.aplicarComando(String,long,ObjetoJson)` e os
    acessores tipo JSON de `VisaoJogador` existem para os testes de domínio ainda não
    migrados; remover/estreitar quando os testes forem convertidos a `ComandoJogo` e aos
    snapshots tipados (Fase 4/6).
  - `mermar-rede` mantém `nexusmod-api` (JSON do host) no adaptador externo de protocolo e
    o plugin mantém `nexusmod-api`/`flatlaf`/`slf4j-api` provided para UI; revisar na Fase 6
    se a biblioteca final exigir adaptador de rede sem o JSON do host.
  - `CatalogoXml` está no módulo `mermar-core` em pacote próprio `recursos` (separado do
    modelo) porque os testes de domínio e o plugin consomem os XML reais; se a Fase 6 exigir
    um artefato de núcleo sem qualquer classe XML, mover o adaptador e os recursos para um
    módulo de recursos, mantendo `Catalogo.dados()/de(Dados)` para consumidores independentes.
  - `Dado.aleatorio()`/defaults de aleatoriedade e automação de jogador passivo continuam
    como antes; políticas/portas de aleatoriedade e de fluxo ficam para a Fase 4.
  - Logging do carregador: `CatalogoXml` injeta avisos em um `Consumer<String>`; chamadas
    internas de produção do plugin usam o sink vazio e `MermarPlugin` mantém o log de
    resumo/início. Se a Fase 6 quiser um sink global/estruturado, injetar o logger do plugin
    nas chamadas; validações não foram removidas.

Verificações, quantidade de testes e resultados:
  Ambiente: OpenJDK 25.0.4 (Amazon Corretto 25.0.4.7.1), Apache Maven 3.9.16,
  nexusmod-api 1.0.0 em ~/.m2/repository.
  - Isolado do núcleo:
    `mvn -B -f mermar-core/pom.xml clean test` => BUILD SUCCESS; Tests run: 576,
    Failures: 0, Errors: 0, Skipped: 0 (repetido com `mvn -B -f mermar-core/pom.xml test`
    após a organização final de imports: BUILD SUCCESS, 576 testes).
    `mvn -B -f mermar-core/pom.xml dependency:tree` => árvore somente com
    `org.junit.jupiter:junit-jupiter:5.13.4:test` e transitivas de teste; nenhuma
    `nexusmod-api`, `slf4j-api`, PF4J ou rede.
    `jdeps --ignore-missing-deps --multi-release 25 -summary mermar-core/target/mermar-core-0.0.7.jar`
    => apenas `java.base` e `java.xml`; grep de imports/referências qualificadas em
    `mermar-core/src` por `com.dsg.nexusmod.json`, `javax.swing`, `java.awt`, `org.pf4j`,
    `java.net`, `org.slf4j` e `com.dsg.nexusmod.mermar.rede` => nenhuma ocorrência.
  - Reator completo:
    Comando: `mvn -B clean verify` (sem `-DskipTests` e sem perfis que omitam testes)
    Resultado: BUILD SUCCESS (exit 0) — soma dos relatórios Surefire:
      mermar-core: 54 suítes, 576 testes, 0 falhas, 0 erros, 0 ignorados;
      mermar-rede: 21 suítes, 85 testes, 0 falhas, 0 erros, 1 ignorado
        (TunelPublicoRealTest, Assumptions.assumeTrue em mermar.teste.bore.real=false);
      plugin-mermar: 44 suítes, 381 testes, 0 falhas, 0 erros, 0 ignorados;
      total: 119 suítes, 1042 testes, 0 falhas, 0 erros, 1 ignorado esperado.
  - Artefato e PF4J:
    `plugin-mermar/target/plugin-mermar-0.0.7.jar`: 10.363.768 bytes, SHA-256
    88d778b054d8aca8dd81cbcd8f2f461b933b9ee1caf18223c6328ef0ed6816c5; shade inclui somente
    mermar-core/mermar-rede; `plugin.properties` com plugin.version=0.0.7;
    META-INF/extensions.idx com 4 providers; recursos mermar/catalogos/*.xml,
    mermar/rede.properties, mermar/bore/v0.6.0/*, 15 imagens e MermarLookAndFeel.properties
    presentes; contagem de entradas proibidas (org/pf4j, com/dsg/nexusmod/json,
    com/dsg/nexusmod/domain, osgi, slf4j, formdev, javax/swing, java/net) = 0.
    Smoke headless PF4J com libs de ../NexusMod/dist/target/NexusMod-app/lib: loaded=1,
    started=1, extensions=4, plugin=mermar version=0.0.7 state=STARTED class=
    com.dsg.nexusmod.mermar.MermarPlugin com PluginClassLoader; recursos resolveram
    `jar:file` (mapa/capitaes/rede.properties/bore/arte/plugin.properties/extensions.idx);
    stopPlugins/unloadPlugins OK ("Plugin Mermar parado").
    (Arquivos temporários do smoke em plugin-mermar/target foram removidos.)
  - Os 1031 testes preexistentes permaneceram verdes; acrescentados 11 testes focados
    (2+2+2+3+1+1). Nenhum uso de -DskipTests na verificação; nenhum teste removido.

Compatibilidade e limitações:
  - Protocolo e comportamento observável preservados: os testes existentes de rede e UI
    continuam verdes; o adaptador cobre round-trip de todos os tipos/valores, resultado de
    comando, visões autorizadas, rejeição/duplicata/reconexão com dois jogadores e sala.
    Não houve mudança intencional de regras, conteúdo, ordem de fluxo ou formato de wire.
  - Limitação arquitetural documentada: `mermar-core` ainda contém o adaptador JDK-XML
    `CatalogoXml` e recursos XML no mesmo módulo, porém fora do modelo e sem logging; o
    consumidor independente usa `Catalogo.de(Dados)` sem XML. Se o artefato final de
    biblioteca exigir ausência total de classes XML, mover o adaptador/recursos na Fase 6.
  - Limitação de apresentação: a UI ainda consome JSON do host e o plugin mantém
    `nexusmod-api`/`flatlaf`/`slf4j-api` provided; migrar models/controllers na Fase 5
    (e casos de uso na Fase 4).
  - Limitação de ambiente: GUI completa do NexusMod não foi aberta (sem display);
    validação foi headless (testes Swing + smoke PF4J). `mvn install`/publicação remota/
    GitHub Pages e hot deploy não foram executados.
  - API alterada: `SessaoRede` não tem mais construtor de um argumento (usar
    `(ConfiguracaoRede, Executor)`); `BarramentoRede` não tem mais construtor sem executor;
    todos os chamadores internos foram ajustados.

Bloqueios / decisões:
  - Sem bloqueios. Decisões: (a) criar modelo JSON neutro próprio no core em vez de manter
    o JSON do host; (b) manter adaptador de conversão somente em `mermar-rede`
    (`AdaptadorProtocoloJson`) e usar `paraNucleo` no `SalaPanel` do plugin; (c) snapshots
    tipados com `VisaoJogador`/dono obrigatório em visões privadas e preparação; (d) manter
    `CatalogoXml` como adaptador explícito em pacote `recursos` do core para preservar os
    testes/recursos e a entrega do JAR; (e) extrair apenas `DiarioComandos` de `Partida`;
    (f) executor obrigatório no `BarramentoRede` com `ExecutorEdtSwing` no plugin.

Próximo passo:
  Iniciar a Fase 4 ([04-casos-de-uso-fluxo.md](04-casos-de-uso-fluxo.md)) com agente novo
  e contexto próprio. Pontos de entrada atuais: `mermar-core` (`ComandoJogo`, `VisaoJogador`,
  `Partida.aplicarComando/visaoPara`, `ResultadoComando`, `Catalogo.de`, `DiarioComandos`,
  `dominio/json/*`), `mermar-rede` (`AdaptadorProtocoloJson`, `BarramentoRede(Executor)`,
  `ServidorPartida`, `ClientePartida`, `SessaoRede(ConfiguracaoRede, Executor)`),
  `plugin-mermar` (`ExecutorEdtSwing`, `MermarEstadoJogo`, `SalaPanel`, telas/controllers
  ainda sobre JSON do host), testes novos `FronteiraDominioTest`/`AdaptadorProtocoloJsonTest`/
  `FronteiraRedeDoisJogadoresTest`/`CatalogoIndependenteTest`/`ObjetoJsonTest`/
  `ExecutorEdtSwingTest`, e `estado.md`. Registrar o hash deste commit da Fase 3 na linha
  da Fase 3 ao iniciar a Fase 4.
## Fase 4 — concluída

```text
Fase e agente: Fase 4 — Casos de uso e fluxo reutilizável; Agente fase 4 (Copilot)
Commit anterior: bdd54f1 ("Fase 3: fronteira tipada e núcleo independente do host"),
  sucessor de 176e0ee, d80a3e6 e 71b0b6a, branch mvc; worktree limpo no início
  (git status --short vazio; git log -3 = bdd54f1, 176e0ee, d80a3e6). O hash bdd54f1 foi
  registrado na linha da Fase 3 desta tabela.
  Commit desta fase: criado localmente ao final; o hash não pode constar do próprio commit
  e deve ser lido do Git e registrado pela Fase 5.

Entregas e contratos:
  1) Aplicação/casos de uso tipados no núcleo (`com.dsg.nexusmod.mermar.aplicacao`):
     - `IntencaoJogo`: fábricas tipadas para preparação/navio/draft/sucessão, escolha de
       evento, confirmação de resumo, resolução de decisão (com dados opcionais), movimento,
       rastreio/investigação de rumor, passar, glória, aposentar, declarar vitória, saque
       (modos e seleção), pagar perdão, enterro de ouro, atividades de porto (abrir, vender,
       consultar/confirmar compra, navio, reparo, modificação, reativação de casco, arma,
       recrutamento testar/confirmar/cancelar, rumor, missão, especialista etc.) e
       `adicionarCartaTeste`. As intenções apenas montam `ComandoJogo`; nenhuma regra é
       decidida nelas.
     - `ResultadoJogo`: resultado tipado imutável (`aplicado`, `duplicado`, `sequencia`,
       `resultado`) com acessores (`rejeitado`, `codigoRejeicao`, `jogador`, `acao`,
       `detalhe`, `opcao`, `texto`, `booleano`, `numero`, `objeto`, `paraJson`,
       `paraDominio`).
     - `ServicoPartida`: fachada autoritativa única usada pelo servidor, adaptador local e
       política automática. Expõe casos de uso por área (preparação/draft/sucessão,
       decisões/turno/movimento/encerramento, porto/comércio/estaleiro/rumor/missão,
       combate/saque) e consultas autorizadas (`visaoPara`, `visaoPublicaPara`,
       `visaoPrivadaPara`, `preparacaoPara`, `decisaoPendente`, `resumoInicioTurno`,
       `destinosMovimento`, `acoesRestantes`, `jogadorAtivo`, `ultimaSequencia`). Executa
       somente `Partida.aplicarComando`; o agregado continua sendo a autoridade sobre
       invariantes, sequência, rejeição, duplicata e autorização.
     - `VisaoJogador.deDocumento(String, ObjetoJson)`: reconstrução validada de snapshot
       autorizado na borda remota, ignorando chave de borda `sala`, verificando dono da
       visão privada e da decisão pendente e normalizando a visão de preparação.
  2) Porta de partida e adaptadores:
     - `aplicacao.porta`: `PortaPartida` (identidade do jogador, visão/sala opcionais,
       executar intenção, assinar ouvinte, `fechada`, `close`/`fechar`), `OuvintePartida`
       (`aoReceberVisao`, `aoReceberResultado`, `aoReceberErro`, `aoMudarConexao`),
       `Assinatura` cancelável/idempotente, `EstadoConexao`, `ErroJogo`,
       `FalhaPortaException` (FECHADA/SEM_CONEXAO/TEMPO_ESGOTADO/PROTOCOLO/IDENTIDADE).
     - `DistribuidorOuvintesPartida`: entrega por assinante em ordem FIFO via `Executor`
       injetado, captura falhas de ouvinte, descarta fila pendente ao cancelar e encerra
       todas as assinaturas ao fechar; `AdaptadorPartidaLocal` aplica as mesmas intenções
       pelo `ServicoPartida` autoritativo, controla sequência como cliente de rede, publica
       resultado/visão apenas do jogador autenticado e propaga erro tipado; destinado a
       testes/uso independente, não ao cliente remoto como autoridade.
     - `mermar-rede.AdaptadorPartidaRemota`: implementa `PortaPartida` sobre
       `ClientePartida` + `BarramentoRede`, sem cópia autoritativa local. Envia intenções
       pelo protocolo existente, correlaciona resposta por sequência e timeout configurável,
       descarta envelopes `ESTADO_PARTIDA`/`RESULTADO_COMANDO` não endereçados à identidade
       autenticada (e qualquer envelope dirigido a outra identidade), valida a visão com
       `VisaoJogador.deDocumento`, converte `ERRO` em `RegraJogoException`/falha tipada,
       remove seu ouvinte ao fechar e entrega eventos pelo executor injetado.
     - `BarramentoRede` ganhou assinatura cancelável (`Assinatura`/`assinar`) e
       `quantidadeOuvintes`, mantendo `adicionarOuvinte`/`removerOuvinte` para compatibilidade.
  3) Servidor e política de jogador passivo:
     - `ServidorPartida` cria `ServicoPartida` ao iniciar a partida e executa comandos e
       publicação de estado pelos mesmos casos de uso autoritativos; mantém os wrappers
       package-private `proximoComandoJogadorPassivo(Partida,String)` e
       `processarJogadorPassivo()` para os testes existentes.
     - `PoliticaJogadorAutomatico` (núcleo) substitui a política embutida no servidor:
       escolhe navio/draft, sucessão em lote, resolve decisão pendente (com fallback para
       fuga em declaração de combate quando aplicável), evita zonas com piratas e passa
       quando não há destino legal; `processar` aplica intenções pelo `ServicoPartida` até
       64 passos com callback de falha/diagnóstico.
  4) Fluxo neutro de apresentação (`aplicacao.fluxo`):
     - `EtapaFluxo` (TABULEIRO, SELECAO_EVENTO, RESOLUCAO_GLORIA, DRAFT,
       SELECAO_CAPITAES, COMBATE, ATAQUE_MERCANTE, RESUMO_INICIO_TURNO, ENCERRADA),
       `AcaoFluxo`, `EfeitoFluxo`, `MotivoBloqueio`, `OpcaoFluxo`, `VisaoFluxo`
       (projeção neutra de decisão/preparação/seleção de evento/combate/resumo/sucessão),
       `ContextoTelasFluxo`, `EstadoFluxoJogo` e `CoordenadorFluxoJogo`.
     - `CoordenadorFluxoJogo` decide etapa/ação/opções disponíveis/razões de bloqueio e
       efeitos de fechamento sem Swing/JSON/rede, preservando prioridade do fluxo antigo
       (seleção de evento → glória → draft → seleção/sucessão → combate participante →
       ataque mercante bloqueado por telas dedicadas → resumo → tabuleiro/encerrada) e
       supressões observáveis (`ocultarCombate`, `ocultarAtaqueMercante`,
       `marcarResumoMostrado`, assinatura de resultado de combate e reset por número).
  5) Rota de movimento por etapas (`aplicacao.rota`):
     - `Agendador`/`Agendamento` injetados (adaptador `AgendadorEdtSwing` fica no plugin;
       nenhum `javax.swing` no núcleo), `EstadoRota`, `ResultadoRota`, `EventoRota`
       (`EnviarTrecho`, `TrechoConfirmado`, `RotaConcluida`, `RotaInterrompida` com
       FALHA/AVISO) e `CoordenadorRotaMovimento`.
     - Correlaciona número de sequência e zona esperada; aceita estado/resultado em qualquer
       ordem; mantém um trecho por vez; espera confirmação explícita de animação
       (`aguardarAnimacao`/`aoTerminarAnimacao`); interrompe por erro, falha de envio,
       desconexão, timeout com geração (evento assíncrono entregue ao consumidor injetado),
       combate/decisão/fim de turno/encerramento e cancela em reconexão; cada comando de
       movimento continua validado pelo servidor.
  6) Previsões e regras compartilhadas (`aplicacao.previsao` e domínio):
     - `RegrasComercioPorto`, `RegrasEstaleiro` e `RegrasRumor` centralizam constantes e
       fórmulas antes duplicadas; `Partida` passou a usá-las na validação autoritativa sem
       alterar regras especiais de portos (ex.: Havana/Nassau e transferência em St. John).
     - `Disponibilidade`, `ContextoOperacaoPorto`, `PrevisaoPorto` (operação, venda,
       consulta/confirmação de compra, adição de carga, preços, menus de vender/recrutar/
       missão), `PrevisaoEstaleiro` (reparo, venda/compra de navio, modificações, armas,
       recrutamento), `PrevisaoCombate` (ações legais e decisão), `PrevisaoRumor`
       (custo/requisitos/investigação) e `PrevisaoMissao` (operação de porto/rastreio).
       Previsão só informa disponibilidade; não muta estado e separa-se da validação final.
     - Telas adaptadas para as previsões: `TelaComercioPorto`, `TelaCompraMercadoria`,
       `TelaVendaMercadoria`, `TelaEstaleiro`, `TelaRecrutamentoTripulacao`,
       `TabuleiroPanel` (motivos de vender/recrutar/missão) e `TelaCombate` (decisão);
       `MermarTelaController` usa previsões de rumor/missão e fluxo/rota neutros.
  7) Integração de apresentação preservada:
     - `MermarTelaController` passou a usar `CoordenadorFluxoJogo`, `AdaptadorVisaoFluxo`,
       `CoordenadorRotaMovimento`, `AdaptadorRotaRede` e `AgendadorEdtSwing`; removeu
       `RotaPendente`/timer Swing direto do controller e os antigos métodos de fluxo
       duplicados, mantendo criação/atualização de telas Swing e comportamento observável.
     - Testes novos (31): núcleo 27 em `CasosUsoPartidaTest` (6),
       `CoordenadorFluxoJogoTest` (6), `CoordenadorRotaMovimentoTest` (6),
       `PoliticaJogadorAutomaticoTest` (2), `PortaPartidaLocalTest` (3) e `PrevisoesTest`
       (4); rede 4 em `AdaptadorPartidaRemotaTest` (3) e
       `BarramentoRedeAssinaturaTest` (1). Cobrem preparação/draft/sucessão, decisões,
       resumo, movimento (fora de ordem, timeout, interrupção, reconexão e animação),
       combate, porto/comércio/estaleiro/rumor/missão/saque, encerramento por declaração,
       política automática, fluxo neutral, ciclo de vida/cancelamento de listeners, entrega
       por executor, contrato local/remoto equivalente, autoridade do servidor e sigilo
       entre dois jogadores.

Adaptações temporárias / fase responsável pela remoção:
  - A UI ainda consome JSON do host e o controller usa adaptadores de borda
    (`AdaptadorVisaoFluxo`, `AdaptadorRotaRede`) sobre o payload do protocolo; a migração
    completa das telas/controllers para models/eventos tipados é da Fase 5 (MVC da
    apresentação). `TabuleiroPanel`, `TelaCombate`, telas de comércio/estaleiro/recrutamento
    e as demais telas continuam responsáveis por layout/desenho/interação Swing.
  - `MermarTelaController` ainda registra `BarramentoRede.Ouvinte` para receber envelopes
    e traduzir para o fluxo/rota; o contrato novo `PortaPartida`/`OuvintePartida` está no
    núcleo/rede e a adoção pela apresentação (incluindo entrega EDT via executor) deve ser
    concluída na Fase 5. `AgendadorEdtSwing` permanece no plugin como adaptador de agenda.
  - Wrappers package-private do servidor (`proximoComandoJogadorPassivo`,
    `processarJogadorPassivo`) e o overload package-private
    `Partida.aplicarComando(String,long,ObjetoJson)` continuam para compatibilidade com
    testes existentes; remover/estreitar quando os testes forem migrados (Fase 5/6).
  - `mermar-rede` mantém `nexusmod-api` (JSON do host) apenas no adaptador de protocolo; o
    plugin mantém dependências provided do host; revisão final da biblioteca na Fase 6.
  - Previsões cobrem as regras hoje duplicadas nas telas de compra/venda/estaleiro/
    recrutamento/rumor/missão/combate/menu; outras regras de disponibilidade ou regras
    específicas de telas remanescentes devem ser migradas na Fase 5 quando os models de
    apresentação forem extraídos.

Verificações, quantidade de testes e resultados:
  Ambiente: OpenJDK 25.0.4 (Amazon Corretto 25.0.4.7.1), Apache Maven 3.9.16,
  nexusmod-api 1.0.0 em ~/.m2/repository.
  - Validação completa: `mvn -B clean verify` (sem `-DskipTests` e sem perfis que omitam
    testes) => BUILD SUCCESS (exit 0).
    Soma dos relatórios Surefire:
      mermar-core: 60 suítes, 603 testes, 0 falhas, 0 erros, 0 ignorados;
      mermar-rede: 23 suítes, 89 testes, 0 falhas, 0 erros, 1 ignorado esperado
        (TunelPublicoRealTest, Assumptions.assumeTrue em mermar.teste.bore.real=false);
      plugin-mermar: 44 suítes, 381 testes, 0 falhas, 0 erros, 0 ignorados;
      total: 127 suítes, 1073 testes, 0 falhas, 0 erros, 1 ignorado esperado.
    Linha de base anterior (1042) preservada: 576 core + 85 rede + 381 plugin; novos 31
    testes (27 core + 4 rede). Nenhum teste removido ou alterado para mascarar falha.
  - Isolamento do núcleo:
    `mvn -B -f mermar-core/pom.xml dependency:tree` => somente a árvore de JUnit Jupiter
    em escopo test; nenhuma dependência de nexusmod-api, slf4j, PF4J, Swing ou rede.
    `jdeps --ignore-missing-deps --multi-release 25 -summary mermar-core/target/mermar-core-0.0.7.jar`
    => apenas `java.base` e `java.xml`.
    Busca de imports/referências em `mermar-core/src/main/java` por `javax.swing`, `java.awt`,
    `com.dsg.nexusmod.json`, `org.pf4j`, `java.net`, `org.slf4j` e `mermar.rede` => nenhuma
    ocorrência. As classes novas de `aplicacao` importam somente JDK e domínio/aplicação
    neutros do próprio núcleo.
  - Artefato e PF4J:
    `plugin-mermar/target/plugin-mermar-0.0.7.jar`: 10.468.456 bytes, SHA-256
    9c7a2726c3b10ed9d8fbb69aab5561f7f6eab63f8d4c58ea98ce8d4026febc49; 643 entradas;
    shade inclui somente mermar-core/mermar-rede; 47 classes de aplicação, 41 de rede e
    187 de domínio; `plugin.properties` com plugin.id=mermar/plugin.version=0.0.7;
    `META-INF/extensions.idx` com 4 providers (MermarTemaProvider,
    MermarSettingsContributor, MermarTelaProvider, MermarCabecalhoProvider); recursos
    mermar/catalogos/mapa.xml, capitaes.xml, mermar/rede.properties e arte_tabuleiro.jpeg
    presentes; contagem de entradas proibidas (org/pf4j, com/dsg/nexusmod/json,
    com/dsg/nexusmod/domain, osgi, slf4j, formdev, javax/swing, java/net) = 0.
    Smoke headless PF4J com libs de ../NexusMod/dist/target/NexusMod-app/lib em jshell:
    loadPlugins => loaded=1; startPlugins => started=1, plugin=mermar state=STARTED com
    PluginClassLoader; recursos (mapa/capitaes/rede.properties/arte/plugin.properties/
    extensions.idx) resolveram por `jar:`; extensions=4; stopPlugins/unloadPlugins OK
    ("Plugin Mermar iniciado" / "Plugin Mermar parado"). Sem display, não foi aberta a GUI
    completa do NexusMod; arquivos temporários do smoke em plugin-mermar/target foram
    removidos.

Compatibilidade e limitações:
  - Protocolo, regras e comportamento observável preservados: o fluxo de apresentação
    antigo continua com a mesma prioridade/supressões e os testes de rede/UI existentes
    (incluindo rota animada, combate, compra/venda/estaleiro e jogador passivo) passaram.
    Nenhuma regra de jogo foi transferida para o cliente; o servidor continua validando
    cada intenção pelo agregado e publicando visões autorizadas por destinatário.
  - Limitação de apresentação: a IU ainda lê JSON do host e usa adaptadores de borda no
    controller; models/eventos tipados, remoção de assinaturas diretas de rede nas views e
    migração dos testes/wrappers legados são pendências explícitas da Fase 5.
  - Limitação de ambiente: sem display para abrir a UI completa do NexusMod; validação
    headless por testes Swing, rede loopback e smoke PF4J. `mvn install`/publicação remota/
    GitHub Pages/hot deploy não foram executados.
  - `AdaptadorPartidaRemota.executar` bloqueia aguardando resposta/estado com timeout
    configurável (padrão 10 s) e não deve ser chamado na thread de UI; `PortaPartida` e
    `MermarTelaController` documentam essa separação. `AdaptadorPartidaLocal` é auxiliar
    de testes/uso independente, não uma autoridade de cliente.

Bloqueios / decisões:
  - Sem bloqueios. Decisões: (a) manter `Partida` como único agregado autoritativo e
    `ServicoPartida` como fachada fina de intenções/visões; (b) `AdaptadorPartidaRemota`
    nunca aplica estado localmente; valida identidade/destinatário e delega validação final
    ao servidor; (c) fluxo/rota/previsões foram para `aplicacao` do núcleo com tipos neutros
    e portas de agenda/executor injetadas; (d) regras compartilhadas extraídas para
    `RegrasComercioPorto`/`RegrasEstaleiro`/`RegrasRumor` apenas nas fórmulas usadas por
    agregado e telas, preservando exceções de portos; (e) timeout da rota usa geração e
    callback assíncrono explícito para não perder o evento na borda Swing; (f)
    `ocultarCombate` atualiza o último número visto para manter a supressão de resultado
    mesmo quando a tela é fechada antes de nova avaliação do fluxo.

Próximo passo:
  Iniciar a Fase 5 ([05-mvc-apresentacao.md](05-mvc-apresentacao.md)) com agente novo e
  contexto próprio. Pontos de entrada atuais: tipos/casos de uso em
  `mermar-core/.../aplicacao` (`ServicoPartida`, `IntencaoJogo`, `ResultadoJogo`,
  `porta/*`, `fluxo/*`, `rota/*`, `previsao/*`), borda remota
  `mermar-rede/.../AdaptadorPartidaRemota`, servidor `ServidorPartida` + política
  `PoliticaJogadorAutomatico`, integração atual em
  `plugin-mermar/.../MermarTelaController`/`AdaptadorVisaoFluxo`/`AdaptadorRotaRede`/
  `AgendadorEdtSwing`, telas Swing ainda sobre JSON do host, testes novos e este estado.
  A Fase 5 deve registrar o hash do commit desta Fase 4 na linha da Fase 4 da tabela acima.
```

## Fase 5 — concluída

```text
Fase e agente: Fase 5 — MVC da apresentação; Agente fase 5 (Copilot)
Commit anterior: 962b577 ("Fase 4: casos de uso, fluxo neutro e porta de partida");
  branch mvc. Hash do commit desta Fase 5 lido do Git e registrado na linha da Fase 5
  da tabela pela Fase 6 (não antecipado aqui).

Entregas e contratos:
  1) Camada de apresentação neutra em `mermar-core/.../apresentacao` (sem JSON do host,
     Swing/AWT, PF4J, rede, slf4j ou nexusmod-api):
     - valores/modelos neutros: `ValorApresentacao`, `TextoApresentacao`,
       `NumeroApresentacao`, `IndicadorApresentacao`, `AusenteApresentacao`,
       `ObjetoApresentacao`, `ListaApresentacao`, `ModeloPartida`, `ModeloResultado`,
       `ModeloSala`, `ModeloItemZona`, `DecisaoApresentacao`, `PreparacaoApresentacao`;
     - eventos tipados em `apresentacao.evento.EventoJogo` cobrindo preparação/draft/
       sucessão/evento/carta, turno/movimento/rastreio/rumor/decisão/resumo/glória,
       saque/perdão, porto/comércio/estaleiro/recrutamento/missão/rumor/especialista/
       enterro; cada evento expõe somente a seleção do usuário e um documento neutro de
       inspeção compatível com os nomes de campo do domínio;
     - contratos de controller em `apresentacao.controlador`: `CanalIntencoes`,
       `OuvinteTelaPartida`, `FonteAtualizacoesPartida`, `ControladorPreparacao`,
       `ControladorTurnoAcoes`, `ControladorPorto` e `ControladorPartida` (tradução
       evento→IntencaoJogo, despacho pelo canal injetado, cache de ModeloPartida/
       ModeloSala, entrega de resultado/erro/conexão e assinaturas canceláveis);
     - `ModeloPartida` deriva da VisaoJogador autorizada (visão pública, privada do próprio
       jogador, decisão/preparação autorizadas e nomes resolvidos); `ModeloSala` contém
       snapshot público e conexão sem tokens; `ModeloItemZona` é neutro e não contém
       BufferedImage/AWT/JSON do host/rede; imagens, dimensionamento e desenho continuam em
       `DetalheItemZona`/`ItensZona` no plugin.
  2) Fatias migradas no plugin (views recebem models/eventos e emitem eventos; controllers
     traduzem para intenções e devolvem models):
     - sala/conexão/preparação/draft/seleção: `AdaptadorEventosRede` (único ponto de
       protocolo/JSON/rede do plugin, valida identidade/destinatário/privacidade, converte
       ESTADO_PARTIDA/ESTADO_SALA/RESULTADO_COMANDO/ERRO/conexão e implementa o canal de
       intenções via AdaptadorProtocoloJson+SessaoRede), `ControladorSala` (hospedar/entrar/
       pronto/iniciar/reconectar/sair/publicar/pararPublicacao/convite/conexão sobre
       SessaoRede), `MermarEstadoJogo` com cache tipado e limpeza, `SalaPanel`,
       `MermarSalaController`, `MermarCapitaesController`, `MermarCabecalhoPanel`,
       `TelaDraft`, `TelaSelecaoCapitaes`, `TelaSelecaoEvento`, `TelaResumoInicioTurno`;
     - tabuleiro/menus/ações/detalhes/ajuda: `TabuleiroPanel`, `MenuZonaFlutuante`,
       `ItensZona` (retorna List<ModeloItemZona>), `DetalheItemZona` (mantém BufferedImage/
       desenho), `AcoesPanel`, `PainelAcaoPortoModal`, `DialogoAcaoPorto`,
       `CartasJogadorPanel`, rejeições/ajuda contextual preservados; `MermarTelaController`,
       `MermarAcoesController`, `AdaptadorVisaoFluxo`/`AdaptadorRotaRede` passaram a aceitar
       ModeloPartida/ModeloResultado neutralizados (sem Assinatura direta de rede nas views);
       `MermarTelaController` assina o ControladorPartida e envia eventos pelo canal;
     - compra/venda/estaleiro/recrutamento/rumor/missões: `TelaComercioPorto` e subclasses
       `TelaCompraMercadoria`, `TelaVendaMercadoria`, `TelaEstaleiro`,
       `TelaRecrutamentoTripulacao`, `TelaObterRumor`, `TelaEnterrarOuro`,
       `TelaResolucaoRumor`, `TelaResolucaoMissao`, `TelaRelatorioMissao`; cálculos de
       disponibilidade/preço passam por `PrevisaoPorto`/`PrevisaoEstaleiro` do núcleo
       (incluído `PrevisaoEstaleiro.custoModificacao`), removendo chamadas diretas de regra
       nas views;
     - combate/ataque mercante/glória/decisões/saque/sucessão/fim: `TelaCombate`,
       `TelaAtaqueMercante`, `TelaResolucaoGloria`, `TelaSelecaoCapitaes` e ações de
       resumo/saque/sucessão via EventoJogo (incluindo timeout, decisões pendentes e
       fechamento de telas dedicadas);
     - catálogos/editor de mapa/cabeçalho/notificações/ciclo de vida: editor e catálogos
       mantidos no plugin sem perda de funcionalidades; cabeçalho/notificações preservados;
       listener de views/controllers cancelado em desativar/onHide/onDispose; atualizações
       aplicadas na EDT; `MermarEstadoJogo.encerrar/limparCache` cancela assinaturas,
       adaptador de rede e limpa snapshot/conexão.
  3) Fronteira de protocolo e privacidade:
     - apenas `AdaptadorEventosRede` importa `com.dsg.nexusmod.json` no `main` do plugin;
       apenas `AdaptadorEventosRede`, `ControladorSala` e `MermarEstadoJogo` importam
       `mermar.rede` no `main` do plugin; nenhuma view importa rede/protocolo/JSON do host;
     - `AdaptadorEventosRede` descarta envelope cuja visão privada pertence a outro jogador
       (ou cujo destinatário não é a identidade autenticada) sem entregar modelo à view e
       converte documento inválido em erro PROTOCOLO, sem fallback permissivo de dados
       privados; `ModeloPartida` separa público/privado;
     - `AdaptadorProtocoloJson` permanece em `mermar-rede` e mantém compatibilidade de
       protocolo; nenhum agregado/entidade completa é reconstruído nas views.
  4) Remoção de adaptadores temporários:
     - nenhum adaptador temporário ficou sem consumidor: `AdaptadorPartidaLocal`,
       `AdaptadorProtocoloJson`, `AdaptadorPartidaRemota`, `AdaptadorRotaRede`,
       `AdaptadorVisaoFluxo` e `AdaptadorEventosRede` têm consumidores/testes e foram
       mantidos; `ControladorSala` substitui o acesso direto de `SalaPanel` à SessaoRede;
       `MermarEstadoJogo` deixa de expor JSON/rede às views.
  5) Testes novos e adaptação de caracterização:
     - núcleo: `ControladorApresentacaoTest` (7 testes: tradução de todas as fatias,
       rejeição de dados ausentes, despacho/erro de canal, assinatura/cache/resultado/erro/
       conexão, rejeição de visão privada de outro jogador) e `ModelosApresentacaoTest`
       (5 testes: separação público/privado, preparação/draft/decisão, resultado, sala sem
       tokens, neutralidade dos modelos sem BufferedImage/AWT/JSON/rede);
     - plugin: `ApresentacaoPrivacidadeECicloVidaTest` (4 testes: privacidade/descarte de
       visão alheia na fronteira do adapter, erro de documento inválido, cancelamento
       idempotente de assinatura em compra/ataque/draft, fonte de resultados/erros e
       ciclo de vida de SalaPanel);
     - fixtures/helpers existentes adaptados para models/eventos (`ModelosTeste` para
       conversão de fixtures de teste); nenhum teste removido; 2 esperas sensíveis a
       timing foram reforçadas sem alterar comportamento (botão de publicar habilitado em
       SalaPanelPublicacaoTest e polling de animação em MenuAcoesFlutuanteTest).

Adaptações temporárias / fase responsável pela remoção:
  - Views ainda populam widgets extraindo campos de `ObjetoApresentacao` (modelo neutro);
    não acessam JSON do host, rede, agregados nem decidem regras. Um refinamento opcional
    de submodels específicos por widget (cartas/comércio/estaleiro) pode ser avaliado na
    Fase 6, se necessário; não há adaptador temporário bloqueante.
  - Payloads de teste/fixtures legados que omitiam `visaoPrivada` ou campos completos de
    `SalaSnapshot` foram completados nos testes; o adapter de produção continua estrito
    quanto à identidade/privacidade e ao snapshot autorizado.
  - `plugin-mermar` mantém dependências provided do host e `mermar-rede` mantém JSON do
    host somente no adaptador de protocolo; revisão final de dependências/limites e
    remoção de eventuais wrappers legados de compatibilidade (ex.: overloads package-private
    de `Partida`/servidor usados por testes) fica para a Fase 6.
  - Editor de mapa, catálogos e notificações permanecem como apresentação Swing no plugin
    (não migram para o núcleo); nenhuma funcionalidade foi removida.

Verificações, quantidade de testes e resultados:
  Ambiente: OpenJDK 25.0.4 (Amazon Corretto 25.0.4.7.1), Apache Maven 3.9.16,
  nexusmod-api 1.0.0 em ~/.m2/repository; sem display (headless).
  - `mvn -B clean verify` (raiz; sem -DskipTests e sem perfis que omitam testes)
    => BUILD SUCCESS (exit 0); soma dos relatórios Surefire:
      mermar-core: 62 suítes, 615 testes, 0 falhas, 0 erros, 0 ignorados;
      mermar-rede: 23 suítes, 89 testes, 0 falhas, 0 erros, 1 ignorado esperado
        (TunelPublicoRealTest, Assumptions.assumeTrue em mermar.teste.bore.real=false);
      plugin-mermar: 45 suítes, 385 testes, 0 falhas, 0 erros, 0 ignorados;
      total: 130 suítes, 1089 testes, 0 falhas, 0 erros, 1 ignorado esperado.
    Linha de base anterior (1073) preservada: 603 core + 89 rede + 381 plugin; novos 16
    testes (12 core + 4 plugin). Nenhum teste existente foi removido ou alterado para
    mascarar falha; cenários de UX de caracterização (ordem/prioridade de telas, rota e
    animação, confirmações, ajuda, notificações, reabertura/reconexão, ajuda contextual,
    foco e fechamento) continuam verdes.
  - Isolamento do núcleo:
    `mvn -B -f mermar-core/pom.xml dependency:tree` => apenas JUnit Jupiter em escopo test;
    `jdeps --ignore-missing-deps --multi-release 25 -summary
    mermar-core/target/mermar-core-0.0.7.jar` => apenas `java.base` e `java.xml`;
    busca em `mermar-core/src/main/java` por imports de `javax.swing`, `java.awt`,
    `com.dsg.nexusmod.json`, `org.pf4j`, `java.net`, `org.slf4j` e `mermar.rede` => 0
    ocorrências.
  - Artefato e PF4J:
    `plugin-mermar/target/plugin-mermar-0.0.7.jar`: 10.568.694 bytes, SHA-256
    558f0c2b0daf957646daa8e6306ac2b18ffd767f4a37ca69990687eef1f2efd0; 711 entradas;
    `plugin.properties` com plugin.id=mermar/plugin.version=0.0.7; `META-INF/extensions.idx`
    com 4 providers (MermarTemaProvider, MermarSettingsContributor, MermarTelaProvider,
    MermarCabecalhoProvider); 54 classes de apresentação, 52 de aplicação, 189 de domínio,
    42 de rede; entradas proibidas de host (org/pf4j, com/dsg/nexusmod/json,
    com/dsg/nexusmod/domain, osgi, di, ui, org/slf4j, formdev, javax/swing, java/net) = 0;
    recursos mermar/catalogos/{mapa,mapa_v1,capitaes,cartas,fichas,navios}.xml,
    mermar/rede.properties, mermar/arte/arte_tabuleiro.jpeg,
    META-INF/extensions.idx e plugin.properties presentes.
    Smoke headless PF4J com libs de ../NexusMod/dist/target/NexusMod-app/lib em jshell:
    loadPlugins => loaded=1; startPlugins => started=1, plugin=mermar version=0.0.7
    state=STARTED class=com.dsg.nexusmod.mermar.MermarPlugin com PluginClassLoader;
    extensions=4; recursos (mapa.xml, capitaes.xml, rede.properties, arte_tabuleiro.jpeg,
    plugin.properties, extensions.idx) resolveram por `jar:`; stopPlugins => STOPPED,
    unloadPlugins => 0 plugins; artefatos temporários do smoke removidos
    (plugin-mermar/target/smoke-plugins e app.home_IS_UNDEFINED). Sem display, a GUI
    completa do NexusMod não foi aberta.

Compatibilidade e limitações:
  - Protocolo, regras e comportamento observável preservados: o servidor continua sendo
    a autoridade única; o cliente apenas traduz eventos de apresentação em IntencaoJogo
    e entrega models autorizados. Os testes de rede/UI de caracterização e os novos testes
    de controller/view/privacidade/ciclo de vida passaram.
  - A borda `AdaptadorEventosRede` mantém compatibilidade com o protocolo JSON atual e
    converte para tipos neutros; payloads sem visão privada/vínculo de identidade ou com
    snapshot de sala incompleto são rejeitados como PROTOCOLO (comportamento intencional
    de privacidade/autorização), não havendo fallback que exponha dados privados.
  - Limitação de ambiente: validação headless por testes Swing, rede loopback e smoke
    PF4J; `mvn install`, publicação remota, GitHub Pages, hot deploy e GUI completa do
    host não foram executados por ausência de display. Não há bloqueios.

Bloqueios / decisões:
  - Sem bloqueios. Decisões: (a) concentrar JSON/protocolo/rede do plugin em
    `AdaptadorEventosRede` e `ControladorSala`; (b) manter `ObjetoApresentacao` como
    documento neutro compatível de inspeção/leitura para as views e `EventoJogo` como
    contrato de entrada, com tradução exclusiva nos controllers; (c) validar
    identidade/privacidade no adapter e separar público/privado no ModeloPartida;
    (d) manter previsões/regras no núcleo (`PrevisaoPorto`, `PrevisaoEstaleiro`, fluxo e
    rota neutros) e desenho/animação/seleção visual em Swing; (e) limpar snapshot/conexão
    em `ControladorPartida.limparCache` e cancelar assinaturas/adaptador em
    encerrar/desativar/onHide/onDispose.

Próximo passo:
  Iniciar a Fase 6 ([06-validacao-biblioteca.md](06-validacao-biblioteca.md)) com agente
  novo e contexto próprio, registrando na linha da Fase 5 da tabela o hash deste commit
  (obtido com `git log -1`). Pontos de entrada atuais: modelos/eventos/controllers em
  `mermar-core/.../apresentacao`, adaptador de borda `AdaptadorEventosRede` e
  `ControladorSala` no plugin, integração `MermarEstadoJogo`/`MermarTelaController`,
  views Swing sobre models/eventos, testes novos (`ControladorApresentacaoTest`,
  `ModelosApresentacaoTest`, `ApresentacaoPrivacidadeECicloVidaTest`) e este estado.
```

## Fase 6 — concluída

```text
Fase e agente: Fase 6 — Validação e extração da biblioteca; Agente fase 6 (Copilot)
Commit anterior: b2e4858 ("Fase 5: MVC da apresentação"), sucessor de 962b577, bdd54f1,
  176e0ee, d80a3e6 e 71b0b6a, branch mvc; worktree limpo no início (git status --short
  vazio; git log -3 = b2e4858, 962b577, bdd54f1). O hash b2e4858 foi registrado na linha
  da Fase 5 desta tabela. Esta é a fase final; o hash do commit desta fase é lido do Git
  após o commit (`git log -1 --oneline`), pois um commit não pode conter o próprio hash.

Entregas e contratos:
  1) Verificação da API pública, dependências transitivas e artefato do núcleo:
     - `mvn -B -f mermar-core/pom.xml dependency:tree` => somente JUnit Jupiter 5.13.4
       em escopo test; nenhuma dependência compile/runtime.
     - `jdeps --ignore-missing-deps --multi-release 25 -summary
       mermar-core/target/mermar-core-0.0.7.jar` => apenas `java.base` e `java.xml`;
       não há nexusmod-api, Swing/AWT, PF4J, slf4j ou sockets no caminho do núcleo.
     - Busca em `mermar-core/src/main/java` por imports de `javax.swing`, `java.awt`,
       `com.dsg.nexusmod.json`, `org.pf4j`, `java.net`, `org.slf4j` e `mermar.rede` => 0;
       `jar tf mermar-core/target/mermar-core-0.0.7.jar` não contém entradas de host,
       plugin, rede, Swing/AWT ou PF4J (0); JAR final: 793.503 bytes, 316 entradas,
       SHA-256 2af2d26fec2be7f98749d8518234f6e25eff716af3a187c7a59bcb11856c3ff4.
     - `mermar-core` permanece consumível localmente sem `mermar-rede`; a rede é adaptador
       externo opcional (`AdaptadorPartidaRemota` em `mermar-rede`), que mantém o JSON do
       host somente na borda de protocolo. O plugin mantém as dependências provided do host.
  2) Consumidor de teste isolado (`consumidor-teste/`), projeto Maven próprio sem parent,
     sem plugin no classpath:
     - `consumidor-teste/pom.xml` declara somente `com.dsg.nexusmod:mermar-core:0.0.7` e
       JUnit Jupiter 5.13.4 (test); `consumidor-teste/src/test/java/.../ConsumidorIsoladoTest`
       tem 3 testes.
     - Carrega o catálogo real pelo contrato `CatalogoXml.carregar(ClassLoader)` a partir
       do JAR do núcleo (`mermar/catalogos/mapa.xml` resolve para `jar:.../mermar-core-0.0.7.jar!/...`);
       usa `Aleatoriedade` determinística e `Dado.comSorteio(...)`, sem caminho de recurso do
       plugin nem `target/classes` do plugin.
     - O teste de artefato verifica o classpath (`mermar-core-0.0.7.jar` presente; ausentes
       JAR/target de plugin, `mermar-rede`, `nexusmod-api`, PF4J), a ausência das classes
       `MermarPlugin`, `rede.Protocolo`, `com.dsg.nexusmod.json.JsonObject` e `org.pf4j.Plugin`,
       e a presença de catálogo/mapa no JAR.
     - O cenário representativo exercita preparação secreta de dois jogadores, confirmação
       de resumo de início de turno, decisão pendente (`Partida.definirDecisaoPendente`, hook
       público usado pelo servidor, sem atalho novo de teste), movimento inválido com erro de
       regra (`MOVIMENTO_INVALIDO` entregue como `ErroJogo`), movimento válido, avanço de
       turno, declaração de vitória com enterro/glória de fixture pública e encerramento por
       fim de rodada; valida privacidade de preparação/decisão e modelos de dois jogadores,
       erros/resultados/visões pelo `ControladorPartida` + `AdaptadorPartidaLocal` e etapas
       RESUMO_INICIO_TURNO → TABULEIRO → bloqueio de decisão → ENCERRADA pelo
       `CoordenadorFluxoJogo` com projeção `VisaoFluxo` feita pelo consumidor.
     - Comandos exatos: `./scripts/validar-consumidor-isolado.sh` (instala o JAR do núcleo no
       repositório Maven local e executa `mvn -B -f consumidor-teste/pom.xml clean test`;
       equivalente manual: `mvn -B -q -pl mermar-core -am install -DskipTests` e
       `mvn -B -f consumidor-teste/pom.xml clean test`). Resultado: 3 testes, 0 falhas,
       0 erros, 0 ignorados; classpath impresso contém somente
       `.../mermar-core/0.0.7/mermar-core-0.0.7.jar` + JUnit (8 JARs de teste), sem host,
       plugin, PF4J ou rede; SHA-256 instalado igual ao JAR final
       2af2d26fec2be7f98749d8518234f6e25eff716af3a187c7a59bcb11856c3ff4.
  3) Validação separada do caminho remoto: comando
     `mvn -B -pl mermar-rede -am test -Dtest=AdaptadorProtocoloJsonTest,ProtocoloTest,PartidaCompletaRedeTest,FronteiraRedeDoisJogadoresTest,ConsistenciaRedeFase14Test,AdaptadorPartidaRemotaTest,BarramentoRedeAssinaturaTest,ServidorClienteTest -Dsurefire.failIfNoSpecifiedTests=false`
     => 32 testes, 0 falhas, 0 erros, 0 ignorados (9 ConsistenciaRedeFase14Test,
     6 ServidorClienteTest, 7 ProtocoloTest, 3 AdaptadorProtocoloJsonTest,
     3 AdaptadorPartidaRemotaTest, 2 PartidaCompletaRedeTest,
     1 FronteiraRedeDoisJogadoresTest e 1 BarramentoRedeAssinaturaTest). Cobrem servidor
     autoritativo e partida completa, compatibilidade host<->núcleo de protocolo/mensagens,
     isolamento de visões de dois jogadores, rejeição/duplicata, reconexão em turno/reação/
     combate/NPC, perda do anfitrião/abandono e ciclo de vida/cancelamento de ouvintes.
  4) Plugins, empacotamento, extensões e recursos conferidos:
     `plugin-mermar/target/plugin-mermar-0.0.7.jar`: 10.568.072 bytes, 711 entradas,
     SHA-256 ebd49a636bca42d26694dfdbdf64cd2b577427e3b67c34bebe8af77907855726;
     `plugin.properties` com plugin.id=mermar, plugin.version=0.0.7,
     plugin.class=com.dsg.nexusmod.mermar.MermarPlugin; `META-INF/extensions.idx` com 4
     providers (MermarTemaProvider, MermarSettingsContributor, MermarTelaProvider,
     MermarCabecalhoProvider); recursos mermar/catalogos/{mapa,mapa_v1,capitaes,cartas,
     fichas,navios}.xml, mermar/rede.properties, 15 imagens mermar/arte/*.jpeg,
     mermar/bore/v0.6.0/*, plugin.properties e extensions.idx presentes; entradas
     proibidas de host/Swing/rede/PF4J = 0; classes de apresentação=51, aplicação=47,
     domínio=187, rede=41. Smoke headless PF4J com libs de
     ../NexusMod/dist/target/NexusMod-app/lib e `DefaultPluginManager` sobre cópia do JAR:
     loadPlugins => loaded=1 ids=[mermar]; startPlugins => started=1, plugin=mermar
     version=0.0.7 state=STARTED class=com.dsg.nexusmod.mermar.MermarPlugin
     loader=org.pf4j.PluginClassLoader; extensions=4; recursos (mapa.xml, capitaes.xml,
     rede.properties, arte_tabuleiro.jpeg, plugin.properties, extensions.idx) resolveram
     por URL `jar:file:`; stopPlugins => state=STOPPED; unloadPlugins => 0 plugins.
     Cópia temporária smoke-plugins/app.home_IS_UNDEFINED removida. Sem display, a GUI
     completa do NexusMod não foi aberta.
  5) Scripts/CI e documentação:
     `bash -n` em mermar.sh, editor-mapa.sh, scripts/atualizar-bore.sh e
     scripts/validar-consumidor-isolado.sh OK; `python3 -m py_compile scripts/gerar-site.py`
     OK; `gerar-site.py` gerou index.html/plugin.xml/SHA256SUMS/releases com o JAR final e
     o SHA-256 correspondente (saída em plugin-mermar/target removida); comando do
     editor-mapa.sh resolveu 16 entradas de classpath incluindo JARs de mermar-core e
     mermar-rede, nexusmod-api/pf4j/slf4j/flatlaf e JUnit (saída temporária removida);
     workflow `.github/workflows/publicar-pages.yml` confere paths de empacotamento
     (`plugin-mermar/target/plugin-mermar-${VERSION}.jar`,
     `plugin-mermar/target/classes/plugin.properties`, `mvn -B -DskipTests package` e
     `scripts/gerar-site.py`) sem alterações necessárias; workflow não executado no
     GitHub neste ambiente. `README.md` recebeu a seção "Arquitetura MVC e consumo da
     biblioteca" (camadas, limites de dependência, consumo via JAR, exemplo autorizado,
     como implementar outra apresentação sem duplicar fluxo, consumidor isolado e
     comandos), contagem de testes atualizada para 1089 e limitações reais registradas
     sem declarar completude de regras do jogo base.
  6) Remoção de adaptações temporárias sem consumidores:
     removidos `ListaApresentacao.deValorJson` (comentário de compatibilidade, 0
     consumidores), `ModeloPartida.textos(ValorJson)` (0 consumidores) e
     `VisaoJogador.paraJson()` (comentário de compatibilidade, 0 consumidores); imports
     não usados ajustados. `mvn -B test-compile -DskipTests` e a suíte completa passaram
     depois da remoção. Wrappers package-private que ainda têm consumidores na suíte
     legada (`Partida.aplicarComando(String,long,ObjetoJson)` e
     `ServidorPartida.proximoComandoJogadorPassivo/processarJogadorPassivo`) foram
     preservados deliberadamente (não estão sem consumidor) e ficam documentados como
     dívida interna, não como API recomendada a novos consumidores. Nenhum conteúdo do
     usuário ou mudança não relacionada foi alterado.

Adaptações temporárias / fase responsável pela remoção:
  - As adaptações temporárias explicitamente listadas nas fases anteriores já foram
    removidas nas fases 3/4/5 e, nesta fase, as três helpers de compatibilidade sem
    consumidores acima; não há fase seguinte para remover dívidas desta migração.
  - Mantidos para compatibilidade da suíte legada (não são adaptações temporárias sem
    consumidor): overload package-private `Partida.aplicarComando(...,ObjetoJson)` usado
    por testes de domínio e wrappers de jogador passivo usados por `JogadorPassivoRedeTest`.
    `mermar-rede` mantém `nexusmod-api` no adaptador de protocolo; o plugin mantém
    dependências provided do host.
  - O consumidor de teste fica fora do reator Maven para provar isolamento de classpath;
    `scripts/validar-consumidor-isolado.sh` é o ponto de entrada reproduzível.

Verificações, quantidade de testes e resultados:
  Ambiente: OpenJDK 25.0.4 (Amazon Corretto 25.0.4.7.1), Apache Maven 3.9.16,
  nexusmod-api 1.0.0 em ~/.m2/repository; sem display (headless).
  - `mvn -B clean verify` (raiz; sem -DskipTests e sem perfis que omitam testes)
    => BUILD SUCCESS (exit 0); soma dos relatórios Surefire:
      mermar-core: 62 suítes, 615 testes, 0 falhas, 0 erros, 0 ignorados;
      mermar-rede: 23 suítes, 89 testes, 0 falhas, 0 erros, 1 ignorado esperado
        (TunelPublicoRealTest, Assumptions.assumeTrue em mermar.teste.bore.real=false);
      plugin-mermar: 45 suítes, 385 testes, 0 falhas, 0 erros, 0 ignorados;
      total: 130 suítes, 1089 testes, 0 falhas, 0 erros, 1 ignorado esperado.
    Contagens idênticas à linha de base da Fase 5 (615 + 89 + 385); o teste isolado do
    consumidor adiciona 3 testes fora do reator. Nenhum teste foi removido/alterado para
    mascarar falha. Observação de transparência: a primeira execução completa desta fase
    apresentou um timeout transitório pré-existente em
    `MenuAcoesFlutuanteTest.rotaEmRedeExecutaCadaTrechoComUmaAcao` (espera de 6000 ms
    na rota rede/Swing); a execução isolada e a classe completa passaram em seguida e as
    duas execuções completas posteriores de `mvn -B clean verify` passaram com 1089
    testes; o teste não foi alterado nesta fase.
  - Consumidor isolado: `./scripts/validar-consumidor-isolado.sh` => BUILD SUCCESS,
    3 testes, 0 falhas, 0 erros, 0 ignorados; classpath de dependências somente
    `mermar-core-0.0.7.jar` + JUnit 5.13.4; SHA-256 do JAR instalado
    2af2d26fec2be7f98749d8518234f6e25eff716af3a187c7a59bcb11856c3ff4.
  - Caminho remoto targeted: 32 testes, 0 falhas, 0 erros, 0 ignorados (comando acima).
  - Isolamento do núcleo: POM core somente JUnit test; `jdeps` apenas `java.base` e
    `java.xml`; imports proibidos 0; entradas proibidas no JAR 0; JAR 793.503 bytes,
    316 entradas, SHA-256 2af2d26f...ff4.
  - Plugin/PF4J: JAR final 10.568.072 bytes, 711 entradas, SHA-256 ebd49a...55726;
    4 extensões; recursos presentes; entradas proibidas 0; smoke headless PF4J STARTED/
    STOPPED/unload OK (detalhes acima).

Compatibilidade e limitações:
  - Comportamento, regras, protocolo, telas e recursos preservados; o servidor continua
    autoritativo e o cliente recebe somente visão autorizada. O consumidor isolado prova
    reutilização local do núcleo (domínio, aplicação, fluxo, apresentação neutra, catálogo)
    sem host, plugin, Swing, PF4J ou rede no classpath.
  - Limitações reais remanescentes: `mermar-core` não inclui servidor/cliente de rede;
    para jogar em rede é necessário `mermar-rede` (que adapta o JSON do host via
    `nexusmod-api`) e uma porta `AdaptadorPartidaRemota`/`PortaPartida`; a apresentação
    Swing/editor/catálogos visuais/notificações permanecem no plugin; não houve publicação
    remota/Maven Central, `mvn install` de todos os módulos, GitHub Pages, hot deploy nem
    abertura da GUI completa do NexusMod por ausência de display; a completude de regras
    do jogo base continua limitada pelas pendências de conteúdo/regra já registradas
    (seção 19 e relatório de pendências), não alteradas por esta fase.
  - Decisões: consumidor fora do reator para manter classpath isolado; fixture usa os
    pontos públicos existentes (`Partida.definirDecisaoPendente`, `adicionarGloria`,
    `anunciarEnterroOuro`, `Dado.comSorteio`, `Aleatoriedade`), sem adicionar atalhos de
    teste à API de produção; remoção restrita a helpers sem consumidores e preservação de
    wrappers ainda usados pela suíte legada.

Bloqueios / decisões:
  - Sem bloqueios. A única flutuação de execução (timeout transitório de rota em teste
    pré-existente) foi investigada e não indicou regressão funcional: teste isolado,
    classe completa e duas execuções completas posteriores passaram; registrada como
    risco de timing do ambiente headless, sem mascaramento.

Próximo passo:
  Fase 6 é a fase final do plano MVC; não há fase seguinte nem hash pendente a registrar.
  O commit local final desta fase contém apenas as alterações desta fase e este estado;
  seu hash deve ser lido com `git log -1 --oneline` após o commit (não pode constar do
  próprio commit). Para retomada futura, os pontos de entrada são `README.md` (seção
  "Arquitetura MVC e consumo da biblioteca"), `consumidor-teste/`,
  `scripts/validar-consumidor-isolado.sh`, `mermar-core/.../aplicacao`,
  `mermar-core/.../apresentacao`, `mermar-rede/.../AdaptadorPartidaRemota` e
  `plugin-mermar/.../AdaptadorEventosRede`/`MermarTelaController`.
```
