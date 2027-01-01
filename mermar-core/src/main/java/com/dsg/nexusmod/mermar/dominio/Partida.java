package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.combate.AmbienteCombateNaval;
import com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.*;
import com.dsg.nexusmod.mermar.dominio.combate.AmbienteCombateTripulacao;
import com.dsg.nexusmod.mermar.dominio.combate.EstadoCombateNaval;
import com.dsg.nexusmod.mermar.dominio.combate.EstadoCombateTripulacao;
import com.dsg.nexusmod.mermar.dominio.combate.EtapaCombate;
import com.dsg.nexusmod.mermar.dominio.combate.ImpactoPendente;
import com.dsg.nexusmod.mermar.dominio.combate.MaquinaCombateNaval;
import com.dsg.nexusmod.mermar.dominio.combate.MaquinaCombateTripulacao;
import com.dsg.nexusmod.mermar.dominio.combate.PassoCombate;
import com.dsg.nexusmod.mermar.dominio.combate.RecargaPendente;
import com.dsg.nexusmod.mermar.dominio.decisao.AposResolver;
import com.dsg.nexusmod.mermar.dominio.decisao.ContinuacaoDecisao;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.decisao.SolicitacaoDecisao;
import com.dsg.nexusmod.mermar.dominio.decisao.ValidadorDecisao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAjusteSucessosNavegacao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombateNavioMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCompraRumorGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEscoltaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEvitarAbordagem;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEvitarEncontroNpc;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoFugaAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoFugaEncontro;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoInicioCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMitigacaoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMovimentoNavalGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPosBatalha;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPreservacaoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecebimentoOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoImpacto;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoAcaoPorto;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoTeste;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecompensaVitoriaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReparoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoRecargaRapida;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoSubornoNpc;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoVenda;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.capitao.*;
import com.dsg.nexusmod.mermar.dominio.efeito.contexto.ContextoEfeitoPartida;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.*;
import com.dsg.nexusmod.mermar.dominio.efeito.modificacao.*;
import com.dsg.nexusmod.mermar.dominio.efeito.npc.*;
import com.dsg.nexusmod.mermar.dominio.erro.CodigoErro;
import com.dsg.nexusmod.mermar.dominio.erro.ErroDominio;
import com.dsg.nexusmod.mermar.dominio.estado.EfeitosPersistentes;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoEmbarcacao;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoEventos;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoGuerras;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoGuerras.ParGuerra;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoNpcs;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoNpcs.EncontroNpcPendente;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoNpcs.RemocaoNpc;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoRumores;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoRumores.EfeitoRumorAtivo;
import com.dsg.nexusmod.mermar.dominio.estado.EstadoRumores.UsoGloria;
import com.dsg.nexusmod.mermar.dominio.estado.Frota;
import com.dsg.nexusmod.mermar.dominio.estado.MissoesAtivas;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.BooleanoJson;
import com.dsg.nexusmod.mermar.dominio.json.NuloJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;
import com.dsg.nexusmod.mermar.dominio.projecao.Projecoes;
import com.dsg.nexusmod.mermar.dominio.testes.AcoesModoTeste;
import com.dsg.nexusmod.mermar.dominio.testes.HarnessModoTeste;
import com.dsg.nexusmod.mermar.dominio.testes.ModoTeste;
import com.dsg.nexusmod.mermar.dominio.testes.PortaModoTeste;

/**
 * Raiz do agregado de uma partida de Mermar e única fronteira transacional do
 * domínio: comandos, transições de turno e rodada, combate, decisões, saque,
 * sucessão e encerramento passam todos por esta classe, sempre sob o monitor
 * intrínseco da instância ({@code synchronized}).
 *
 * <p>Valida a identidade do jogador, garante ordem e aplicação única das
 * sequências recebidas, mantém decisões pendentes sem avançar automaticamente e
 * gera a visão autorizada de cada participante (pública + privada apenas do
 * próprio jogador).
 *
 * <p>Grupos principais de estado:
 * <ul>
 *   <li>Estado de domínio em {@code dominio.estado} ({@link Frota},
 *   {@link Tabuleiro}, {@link EstadoGuerras}, {@link EstadoNpcs},
 *   {@link EstadoEventos}, {@link EstadoRumores}, {@link MissoesAtivas},
 *   {@link EfeitosPersistentes}) e registros públicos de glória/eventos.</li>
 *   <li>Preparação ({@link Preparacao}) e escolha inicial de capitão/navio,
 *   incluindo Card Drafting e o modo de sucessão por lote.</li>
 *   <li>Combate naval e de tripulação, delegado às máquinas
 *   {@code MaquinaCombateNaval}/{@code MaquinaCombateTripulacao} por meio das
 *   portas internas {@link AmbienteCombateNaval} e
 *   {@link AmbienteCombateTripulacao}.</li>
 *   <li>Decisões tipadas ({@link SolicitacaoDecisao}, {@link ContinuacaoDecisao},
 *   {@link ValidadorDecisao} e {@link AposResolver}) como única forma de pausar
 *   fluxos e retomá-los quando o jogador responde.</li>
 * </ul>
 *
 * <p>Concorrência: operações públicas de leitura/escrita são {@code synchronized}
 * na instância; {@link AcessoVisao} sincroniza por {@code synchronized (partida)}
 * ao ler para projeções. Cada mudança relevante incrementa {@link #versao()}.
 *
 * <p>Fronteiras arquiteturais: esta classe não depende de {@code aplicacao.*}
 * nem de {@code apresentacao.*}. Camadas externas observam o estado por
 * {@link AcessoVisao} (projeções somente-leitura) e a camada de efeitos acessa
 * operações privadas por {@link AcessoEfeitos}. Extensões externas entram por
 * {@link GanchosPartida}; modo de teste por {@code ModoTeste}/
 * {@link HarnessModoTeste} via {@code PortaModoTeste}.
 *
 * <p>Fachadas e compatibilidade: {@link #aplicarComando(String, long, ComandoJogo)}
 * aceita o protocolo legado em JSON e
 * {@link #aplicarComandoTipado(String, long, com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo)}
 * recebe a hierarquia tipada; ambos convergem para o mesmo despacho, preservando
 * os nomes de ações legados. Getters públicos devolvem cópias/imutáveis do estado.
 */
public final class Partida {

	public static final String ACAO_RESOLVER_DECISAO = "RESOLVER_DECISAO";
	public static final String ACAO_CONFIRMAR_RESUMO = "CONFIRMAR_RESUMO";
	/** Confirmação do feedback de evento (rolagem/dano) exibido a todos. */
	public static final String ACAO_CONFIRMAR_FEEDBACK = "CONFIRMAR_FEEDBACK";
	public static final String ACAO_CONFIRMAR_RELATORIO_BATALHA = "CONFIRMAR_RELATORIO_BATALHA";
	public static final String ACAO_ESCOLHER_EVENTO = AcoesModoTeste.ESCOLHER_EVENTO;
	public static final String ACAO_ADICIONAR_CARTA_TESTE = AcoesModoTeste.ADICIONAR_CARTA_TESTE;
	public static final String ACAO_ADICIONAR_RECURSO_TESTE = AcoesModoTeste.ADICIONAR_RECURSO_TESTE;
	public static final String EVENTO_DEMANDA_TROCADA = "DEMANDA_TROCADA";
	public static final String EVENTO_MISSAO_REVELADA = "MISSAO_REVELADA";
	public static final String ACAO_MOVER = "MOVER";
	public static final String ACAO_RASTREAR = "RASTREAR";
	public static final String ACAO_PORTO = "ACAO_PORTO";
	public static final String ACAO_PASSAR = "PASSAR";
	public static final String ACAO_USAR_CARTA_GLORIA = "USAR_CARTA_GLORIA";
	public static final String ACAO_APOSENTAR = "APOSENTAR";
	public static final String ACAO_ESCOLHER_SUCESSOR = "ESCOLHER_SUCESSOR";
	public static final String ACAO_ESCOLHER_CAPITAO_DRAFT = Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT;
	public static final String ID_DECISAO_SUCESSAO_LOTE = "SUCESSAO_ESCOLHER_CAPITAO";
	/** Prefixo da decisão tipada de retorno de {@code SOBREVIVENTE}. */
	public static final String DECISAO_RETORNO_SOBREVIVENTE = "RETORNO_SOBREVIVENTE";
	/** Prefixo da decisão de oferta de {@code NAVIO_COM_UMA_HISTORIA} após derrota em tripulação. */
	public static final String DECISAO_GLORIA_NAVIO_HISTORIA = "GLORIA_NAVIO_HISTORIA_";
	public static final String ACAO_DECLARAR_VITORIA = "DECLARAR_VITORIA";
	public static final String ACAO_DECLARAR_META = ACAO_DECLARAR_VITORIA;
	public static final String ACAO_APLICAR_SAQUE = "APLICAR_SAQUE";
	public static final String ACAO_PAGAR_PERDAO = "PAGAR_PERDAO";
	public static final String ACAO_ENTERRAR_OURO = "ENTERRAR_OURO";
	public static final String MOTIVO_SEM_EVENTO = EncerramentoImediato.SEM_CARTA_EVENTO;
	public static final String MOTIVO_SEM_CAPITAO_SUBSTITUTO = EncerramentoImediato.SEM_CAPITAO_SUBSTITUTO;
	public static final String CONDICAO_DECLARACAO_VITORIA = "DECLARACAO_VITORIA";
	public static final String OPCAO_PAGAR_DOIS = "PAGAR_2";
	public static final String OPCAO_DESISTIR = "DESISTIR";
	public static final int LIMITE_MAO_GLORIA = 4;
	public static final int CUSTO_RUMOR = RegrasRumor.CUSTO_RUMOR;
	public static final int CUSTO_ESPECIALISTA_FALHA = 2;
	public static final int CUSTO_PERDAO_POR_NIVEL = 3;
	public static final int CUSTO_ATIVIDADE_NAVAL = 5;
	public static final int OURO_MALANDRAGEM = 5;
	public static final String OPCAO_ATACAR_MERCANTE = "ATACAR";
	public static final String OPCAO_DEIXAR_PARTIR_MERCANTE = "DEIXAR_PARTIR";
	public static final String OPCAO_PARAR = "PARAR";
	public static final String OPCAO_ADICIONAR_CARGA = "ADICIONAR";
	public static final String OPCAO_DESCARTAR_CARGA = "DESCARTAR:";
	public static final String OPCAO_TROCAR_CARGA = "TROCAR:";
	public static final String OPCAO_MANTER_CARGAS = "MANTER_CARGAS:";
	/** Prefixo da decisão de mitigação de glória no ataque mercante. */
	public static final String DECISAO_MERCANTE_MITIGACAO_GLORIA = "MERCANTE_GLORIA_MITIGACAO_";
	/** Prefixo da decisão reativa de glória a um impacto de canhão no combate naval. */
	public static final String DECISAO_COMBATE_REACAO_IMPACTO = "COMBATE_REACAO_IMPACTO_";
	/** Prefixo da decisão de recarga rápida após impactos de canhão recém-causados. */
	public static final String DECISAO_COMBATE_RECARGA_RAPIDA = "COMBATE_RECARGA_RAPIDA_";
	/** Prefixo da decisão de distribuição de reparos de carta de glória (ex.: Salve o que puder). */
	public static final String DECISAO_GLORIA_REPARO = "GLORIA_REPARO_";
	/** Prefixo da decisão de compra/escolha de rumor de carta de glória (ex.: Interrogar). */
	public static final String DECISAO_GLORIA_INTERROGAR = "GLORIA_INTERROGAR_";
	/** Prefixo da decisão de escolha de direção do Diário do capitão. */
	public static final String DECISAO_GLORIA_DIARIO = "GLORIA_ESCOLHA_NPC_DIARIO_";
	/** Prefixo da decisão de atribuição de recompensa da Vítima de influência. */
	public static final String DECISAO_GLORIA_VITIMA = "GLORIA_VITIMA_INFLUENCIA_";
	/** Prefixo da decisão reativa quando outro jogador escolhe uma ação de porto (ex.: Traído, Brindem rapazes). */
	public static final String DECISAO_GLORIA_REACAO_ACAO_PORTO = "GLORIA_REACAO_ACAO_PORTO_";
	/** Prefixo da decisão do alvo de uma reação à ação de porto (ex.: Traído: pagar ou escapar). */
	public static final String DECISAO_GLORIA_REACAO_ACAO_PORTO_ESCOLHA =
			"GLORIA_REACAO_ACAO_PORTO_ESCOLHA_";
	/** Prefixo da decisão de oferta de {@code CONTRABANDO} após a venda de mercadorias no porto. */
	public static final String DECISAO_GLORIA_CONTRABANDO_VENDA = "GLORIA_CONTRABANDO_VENDA_";
	/** Prefixo da decisão de oferta de {@code MOTIM} após receber ao menos 12 ouros de ouro base. */
	public static final String DECISAO_GLORIA_MOTIM = "GLORIA_MOTIM_";

	/** Decisão reativa de carta de glória após falha em teste de Rastrear (ex.: Exploração hábil). */
	public static final String DECISAO_GLORIA_REACAO_RASTREIO = "GLORIA_REATIVA_RASTREIO_";
	/** Decisão reativa de especialista a um teste de Rastrear (ex.: Observador). */
	public static final String DECISAO_ESPECIALISTA_REACAO_RASTREIO = "ESPECIALISTA_REATIVA_RASTREIO_";
	/** Decisão reativa de carta de glória a um teste de perícia fora de combate (ex.: Acabar com o rum). */
	public static final String DECISAO_GLORIA_REACAO_TESTE = "GLORIA_REACAO_TESTE_";
	/** Decisão reativa de carta de glória para fugir antes do combate ao ser encontrado por Rastrear. */
	public static final String DECISAO_GLORIA_FUGA_ENCONTRO = "GLORIA_FUGA_ENCONTRO_";
	/** Prefixo da decisão de oferta do Suborno no mar antes do combate contra NPC hostil. */
	public static final String DECISAO_GLORIA_SUBORNO = "GLORIA_SUBORNO_NPC_";
	/** Prefixo da decisão de oferta de Ele foi por ali antes do combate contra NPC encontrado. */
	public static final String DECISAO_GLORIA_ELE_FOI_POR_ALI = "GLORIA_ELE_FOI_POR_ALI_NPC_";
	/** Decisão de carta de glória para encerrar o ataque mercante ativo descartando as cartas compradas. */
	public static final String DECISAO_MERCANTE_FUGA_GLORIA = "MERCANTE_FUGA_GLORIA_";
	/** Prefixo da decisão de cancelamento de impacto por especialista no combate naval. */
	public static final String DECISAO_COMBATE_ESPECIALISTA_IMPACTO = "COMBATE_ESPECIALISTA_IMPACTO_";
	/** Prefixo da decisão de repetição de localização de impacto por especialista no combate naval. */
	public static final String DECISAO_COMBATE_ESPECIALISTA_LOCAL = "COMBATE_ESPECIALISTA_LOCAL_";
	/** Prefixo da decisão de cancelamento de impacto por especialista no ataque mercante. */
	public static final String DECISAO_MERCANTE_ESPECIALISTA_IMPACTO = "MERCANTE_ESPECIALISTA_IMPACTO_";
	/** Opção para confirmar o cancelamento de impacto pelo especialista. */
	public static final String OPCAO_USAR_ESPECIALISTA_IMPACTO = "USAR_ESPECIALISTA_IMPACTO";
	/** Prefixo da decisão reativa de glória à abordagem bem-sucedida no combate naval. */
	public static final String DECISAO_COMBATE_EVITAR_ABORDAGEM = "COMBATE_EVITAR_ABORDAGEM_";
	/** Prefixo da decisão reativa de glória após disputa de Navegação com fuga. */
	public static final String DECISAO_COMBATE_AJUSTE_SUCESSOS = "COMBATE_AJUSTE_SUCESSOS_";
	/** Prefixo da decisão de oferta da carta Escolta no início do combate naval. */
	public static final String DECISAO_COMBATE_ESCOLTA = "COMBATE_ESCOLTA_";
	/** Prefixo da decisão de oferta do navio alternativo de missão no início do combate naval. */
	public static final String DECISAO_COMBATE_NAVIO_MISSAO = "COMBATE_NAVIO_MISSAO_";
	/** Prefixo da decisão de escolha do almirante/adversário do combate de tripulação de missão. */
	public static final String DECISAO_MISSAO_COMBATE_TRIPULACAO_ALMIRANTE =
			"MISSAO_COMBATE_TRIPULACAO_ALMIRANTE_";
	/** Prefixo da decisão de interromper ou continuar o combate de tripulação de missão. */
	public static final String DECISAO_COMBATE_TRIPULACAO_MISSAO = "COMBATE_TRIPULACAO_MISSAO_";
	/** Prefixo da decisão de oferta ao sair do porto de origem de uma missão ativa (ex.: Transporte de prisioneiro). */
	public static final String DECISAO_MISSAO_SAIDA_PORTO = "MISSAO_SAIDA_PORTO_";
	/** Prefixo da decisão de conclusão oferecida após venda elegível de missão (ex.: Contratador de navio). */
	public static final String DECISAO_MISSAO_CONCLUIR_VENDA = "MISSAO_CONCLUIR_VENDA_";
	/** Prefixo da decisão de rerrolagem de dados de Liderança no combate de tripulação. */
	public static final String DECISAO_COMBATE_TRIPULACAO_GLORIA = "COMBATE_TRIPULACAO_GLORIA_";
	/** Prefixo da decisão de seleção de dados da rerrolagem de Liderança no combate de tripulação. */
	public static final String DECISAO_COMBATE_TRIPULACAO_GLORIA_DADOS = "COMBATE_TRIPULACAO_GLORIA_DADOS_";
	/** Sufixo de opção para repetir o próprio teste de Liderança no combate de tripulação. */
	public static final String OPCAO_RERROLAR_TESTE_PROPRIO = "PROPRIO";
	/** Sufixo de opção para repetir o teste de Liderança do oponente no combate de tripulação. */
	public static final String OPCAO_RERROLAR_TESTE_OPONENTE = "OPONENTE";
	/** Sufixo de opção da decisão de cancelar a abordagem bem-sucedida. */
	public static final String OPCAO_TIPO_CANCELAR_ABORDAGEM = "CANCELAR_ABORDAGEM";
	public static final String CONTEXTO_ATAQUE_MERCANTE = "ATAQUE_MERCANTE";
	public static final int LIMITE_RECOMPENSA_POR_NACAO = 5;
	public static final int VALOR_PREMIO_POR_NIVEL = 5;
	public static final int VALOR_PREMIO_NPC_ESCUNA = PirataNpc.VALOR_PREMIO_ESCUNA;
	public static final int VALOR_PREMIO_NPC_FRAGATA = PirataNpc.VALOR_PREMIO_FRAGATA;
	public static final String CONTEXTO_COMBATE_NAVAL = Combate.CONTEXTO_NAVEGACAO;
	public static final String CONTEXTO_COMBATE_TRIPULACAO = Combate.CONTEXTO_TRIPULACAO;
	public static final String OPCAO_USAR_PUAS = "USAR_PUAS";
	/** Opção da janela de Navegação do ataque mercante para usar Mestre em velejar. */
	public static final String OPCAO_ESPECIALISTA_NAVEGACAO = "ESPECIALISTA_NAVEGACAO";
	public static final String OPCAO_USAR_CASCO_REFORCADO = "USAR_CASCO_REFORCADO";
	public static final String OPCAO_USAR_GANCHOS = "USAR_GANCHOS";
	public static final String OPCAO_USAR_HABILIDADE = "USAR_HABILIDADE";
	public static final String OPCAO_NAO_USAR = "NAO_USAR";
	public static final String OPCAO_CANCELAR_MOVIMENTO = "CANCELAR_MOVIMENTO";
	public static final String CONTEXTO_APORTAR = "APORTAR";
	public static final String ZONA_NASSAU = "Z01";
	public static final String ZONA_HAVANA = "Z02";
	public static final String ZONA_OLD_PROVIDENCE = "Z03";
	public static final String ZONA_TORTUGA = "Z04";
	public static final String ZONA_PETITE_GOAVE = "Z05";
	public static final String ZONA_BASSE_TERRE = "Z06";
	public static final String ZONA_SANTO_DOMINGO = "Z07";
	public static final String ZONA_SAN_JUAN = "Z08";
	public static final String ZONA_PORT_ROYAL = "Z09";
	public static final String ZONA_CARTAGENA = "Z10";
	public static final String ZONA_CARACAS = "Z11";
	public static final String ZONA_CURACAO = "Z12";
	public static final String ZONA_ST_MAARTEN = "Z13";
	public static final String ZONA_BRIDGETOWN = "Z14";
	public static final String ZONA_ST_JOHN = "Z15";
	public static final String ZONA_TRINIDAD = "Z16";
	public static final String ZONA_MAR_DO_CARIBE = "Z17";
	public static final String NPC_ALERTA_PIRATA = "ALERTA-PIRATA";
	private static final String CONTEXTO_ENCONTRO_RASTREIO_MISSAO = "MISSAO_RASTREIO_PIRATA";
	public static final String OPCAO_REIVINDICAR_NAVIO = "reivindicar-navio";
	public static final String OPCAO_CAVERNAS_DEPOSITAR = "DEPOSITAR";
	public static final String OPCAO_CAVERNAS_RECUPERAR = "RECUPERAR";

	/** Evento público já sanitizado, publicado na mesa e nas visões. */
	public record Evento(long sequencia, String jogadorId, String acao, String detalhePublico) {

		public Evento {
			detalhePublico = detalhePublico == null ? "" : detalhePublico;
		}

		public Evento(long sequencia, String jogadorId, String acao) {
			this(sequencia, jogadorId, acao, "");
		}

		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("sequencia", BigDecimal.valueOf(sequencia))
					.put("jogador", jogadorId)
					.put("acao", acao)
					.put("publico", true);
			if (!detalhePublico.isBlank()) {
				builder.put("detalhe", detalhePublico);
			}
			return builder.build();
		}
	}

	/**
	 * Feedback de evento com rolagem de dados (ex.: tempestade no fim do
	 * turno). Fica pendente até que todos os jogadores que visualizam a tela
	 * confirmem; o avanço do turno só ocorre após a última confirmação.
	 */
	public record FeedbackEvento(String id, String tipo, String titulo, String descricao,
			String jogadorAfetado, String pericia, TestePericia teste, int intensidade,
			boolean escapou, List<String> locaisDano, List<String> confirmacoes, String resultado,
			List<String> jogadoresAlvo) {

		public FeedbackEvento {
			id = id == null ? "" : id.trim();
			tipo = tipo == null ? "" : tipo.trim();
			titulo = titulo == null ? "" : titulo.trim();
			descricao = descricao == null ? "" : descricao.trim();
			jogadorAfetado = jogadorAfetado == null ? "" : jogadorAfetado.trim();
			pericia = pericia == null ? "" : pericia.trim();
			locaisDano = List.copyOf(locaisDano == null ? List.of() : locaisDano);
			confirmacoes = List.copyOf(confirmacoes == null ? List.of() : confirmacoes);
			resultado = resultado == null ? "" : resultado.trim();
			jogadoresAlvo = List.copyOf(jogadoresAlvo == null ? List.of() : jogadoresAlvo);
		}

		public boolean confirmadoPor(String jogadorId) {
			return jogadorId != null && confirmacoes.contains(jogadorId);
		}

		public boolean visivelPara(String jogadorId) {
			return jogadoresAlvo.isEmpty() || (jogadorId != null && jogadoresAlvo.contains(jogadorId));
		}

		public FeedbackEvento confirmar(String jogadorId) {
			if (jogadorId == null || jogadorId.isBlank() || confirmadoPor(jogadorId)) {
				return this;
			}
			List<String> novas = new ArrayList<>(confirmacoes);
			novas.add(jogadorId);
			return new FeedbackEvento(id, tipo, titulo, descricao, jogadorAfetado, pericia, teste, intensidade,
					escapou, locaisDano, novas, resultado, jogadoresAlvo);
		}

		public boolean todosConfirmaram(List<String> jogadores) {
			List<String> esperados = jogadoresAlvo.isEmpty()
					? (jogadores == null ? List.of() : jogadores)
					: jogadoresAlvo;
			if (esperados.isEmpty()) {
				return true;
			}
			for (String jogador : esperados) {
				if (!confirmadoPor(jogador)) {
					return false;
				}
			}
			return true;
		}

		public ObjetoJson paraJson(String jogadorId) {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("id", id)
					.put("tipo", tipo)
					.put("titulo", titulo)
					.put("descricao", descricao)
					.put("jogadorAfetado", jogadorAfetado)
					.put("pericia", pericia)
					.put("intensidade", BigDecimal.valueOf(intensidade))
					.put("escapou", escapou)
					.put("locaisDano", ListaJson.ofStrings(locaisDano))
					.put("confirmado", confirmadoPor(jogadorId));
			if (!resultado.isBlank()) {
				builder.put("resultado", resultado);
			}
			if (teste != null) {
				builder.put("teste", teste.paraJson());
			}
			return builder.build();
		}
	}

	/**
	 * Resumo do início do turno de um jogador: o que aconteceu na mesa e o que
	 * os outros jogadores fizeram desde o último turno dele. Só contém dados
	 * públicos já sanitizados por {@link ResumoEventosPublicos}.
	 */
	public static final class ResumoInicioTurno {

		private final String id;
		private final int rodada;
		private final int turnoDoJogador;
		private final ListaJson mesa;
		private final ListaJson outrosJogadores;
		private final ObjetoJson retornoPortoOrigem;
		private final ObjetoJson navioPreservado;
		private boolean lido;

		ResumoInicioTurno(String id, int rodada, int turnoDoJogador, ListaJson mesa,
				ListaJson outrosJogadores, ObjetoJson retornoPortoOrigem, ObjetoJson navioPreservado) {
			this.id = id;
			this.rodada = rodada;
			this.turnoDoJogador = turnoDoJogador;
			this.mesa = mesa == null ? ListaJson.empty() : mesa;
			this.outrosJogadores = outrosJogadores == null ? ListaJson.empty() : outrosJogadores;
			this.retornoPortoOrigem = retornoPortoOrigem == null ? null : retornoPortoOrigem.copia();
			this.navioPreservado = navioPreservado == null ? null : navioPreservado.copia();
		}

		public String id() {
			return id;
		}

		public int rodada() {
			return rodada;
		}

		public int turnoDoJogador() {
			return turnoDoJogador;
		}

		public boolean lido() {
			return lido;
		}

		void marcarLido() {
			lido = true;
		}

		public ListaJson mesa() {
			return mesa;
		}

		public ListaJson outrosJogadores() {
			return outrosJogadores;
		}

		/** Resumo do retorno de {@code SOBREVIVENTE} neste turno, se houver. */
		public Optional<ObjetoJson> retornoPortoOrigem() {
			return Optional.ofNullable(retornoPortoOrigem);
		}

		/** Resumo do navio preservado por {@code NAVIO_COM_UMA_HISTORIA} neste turno, se houver. */
		public Optional<ObjetoJson> navioPreservado() {
			return Optional.ofNullable(navioPreservado);
		}

		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("id", id)
					.put("rodada", BigDecimal.valueOf(rodada))
					.put("turnoDoJogador", BigDecimal.valueOf(turnoDoJogador))
					.put("lido", lido)
					.put("mesa", mesa)
					.put("outrosJogadores", outrosJogadores);
			if (retornoPortoOrigem != null) {
				builder.put("retornoPortoOrigem", retornoPortoOrigem);
			}
			if (navioPreservado != null) {
				builder.put("navioPreservado", navioPreservado);
			}
			return builder.build();
		}
	}

	public record MensagemPrivada(long ordem, String destinatarioId, String texto) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("ordem", BigDecimal.valueOf(ordem))
					.put("destinatario", destinatarioId)
					.put("texto", texto)
					.build();
		}
	}

	/** Glória pública concedida, com a rodada em que foi obtida. */
	public record RegistroGloria(int ordem, String jogadorId, MotivoGloria motivo, int gloriaPublica,
			boolean cartaConcedida, int rodada) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("ordem", BigDecimal.valueOf(ordem))
					.put("rodada", BigDecimal.valueOf(rodada))
					.put("jogador", jogadorId)
					.put("motivo", motivo.name())
					.put("descricao", motivo.descricao())
					.put("gloriaPublica", BigDecimal.valueOf(gloriaPublica))
					.put("cartaConcedida", cartaConcedida)
					.build();
		}
	}

	/**
	 * Movimento de ouro enterrado para auditoria e detalhamento final. A
	 * {@code quantidade} é assinada (positiva em depósitos/enterros, negativa em
	 * retiradas, gastos e sucessão) e {@code totalAcumulado} é o saldo após o
	 * movimento.
	 */
	public record RegistroOuroEnterrado(int rodada, String jogadorId, String tipo, int quantidade,
			int totalAcumulado) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("rodada", BigDecimal.valueOf(rodada))
					.put("jogador", jogadorId)
					.put("tipo", tipo)
					.put("quantidade", BigDecimal.valueOf(quantidade))
					.put("totalAcumulado", BigDecimal.valueOf(totalAcumulado))
					.build();
		}
	}

	/**
	 * Variação consolidada do ouro enterrado em uma rodada: {@code delta} é
	 * assinado (depósitos positivos; retiradas, gastos e sucessão negativos) e
	 * {@code totalAcumulado} é o saldo após a rodada.
	 */
	public record RegistroOuroEnterradoConsolidado(int rodada, int delta, int totalAcumulado) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("rodada", BigDecimal.valueOf(rodada))
					.put("delta", BigDecimal.valueOf(delta))
					.put("totalAcumulado", BigDecimal.valueOf(totalAcumulado))
					.build();
		}
	}

	/**
	 * Decisão pendente exposta ao jogador: id, dono, descrição, opções aceitas,
	 * índices de dados selecionáveis (quando a decisão permite escolher dados) e
	 * motivos das opções exibidas como indisponíveis.
	 * Cada decisão é exclusiva da partida por vez.
	 */
	public record DecisaoPendente(String id, String jogadorId, String descricao, List<String> opcoes,
			List<Integer> dadosSelecionaveis, Map<String, String> opcoesIndisponiveis) {

		public DecisaoPendente {
			Objects.requireNonNull(id, "id é obrigatório");
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(descricao, "descrição é obrigatória");
			opcoes = List.copyOf(Objects.requireNonNull(opcoes, "opções são obrigatórias"));
			dadosSelecionaveis = List.copyOf(
					Objects.requireNonNull(dadosSelecionaveis, "dados selecionáveis são obrigatórios"));
			LinkedHashMap<String, String> motivos = new LinkedHashMap<>();
			if (opcoesIndisponiveis != null) {
				for (Map.Entry<String, String> entrada : opcoesIndisponiveis.entrySet()) {
					if (entrada.getKey() != null && entrada.getValue() != null
							&& !entrada.getValue().isBlank()) {
						motivos.put(entrada.getKey(), entrada.getValue());
					}
				}
			}
			opcoesIndisponiveis = Collections.unmodifiableMap(motivos);
		}

		public DecisaoPendente(String id, String jogadorId, String descricao, List<String> opcoes,
				List<Integer> dadosSelecionaveis) {
			this(id, jogadorId, descricao, opcoes, dadosSelecionaveis, Map.of());
		}

		public DecisaoPendente(String id, String jogadorId, String descricao, List<String> opcoes) {
			this(id, jogadorId, descricao, opcoes, List.of(), Map.of());
		}

		/**
		 * Tipo da decisão derivado do id (prefixo antes do contador numérico),
		 * como em {@code COMBATE_DECLARACAO} ou {@code MERCANTE_ATAQUE}.
		 */
		public String tipo() {
			int corte = id.lastIndexOf('_');
			if (corte > 0 && corte < id.length() - 1) {
				String sufixo = id.substring(corte + 1);
				boolean numerico = true;
				for (int i = 0; i < sufixo.length(); i++) {
					if (!Character.isDigit(sufixo.charAt(i))) {
						numerico = false;
						break;
					}
				}
				if (numerico) {
					return id.substring(0, corte);
				}
			}
			return id;
		}

		public ObjetoJson paraJson() {
			List<ValorJson> valores = new ArrayList<>(opcoes.size());
			for (String opcao : opcoes) {
				valores.add(new com.dsg.nexusmod.mermar.dominio.json.TextoJson(opcao));
			}
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("id", id)
					.put("tipo", tipo())
					.put("jogador", jogadorId)
					.put("descricao", descricao)
					.put("opcoes", ListaJson.of(valores.toArray(ValorJson[]::new)));
			if (!dadosSelecionaveis.isEmpty()) {
				List<ValorJson> dados = new ArrayList<>(dadosSelecionaveis.size());
				for (Integer indice : dadosSelecionaveis) {
					dados.add(new NumeroJson(BigDecimal.valueOf(indice)));
				}
				builder.put("dadosSelecionaveis", ListaJson.of(dados.toArray(ValorJson[]::new)));
			}
			if (!opcoesIndisponiveis.isEmpty()) {
				ObjetoJson.Builder motivos = ObjetoJson.builder();
				for (Map.Entry<String, String> entrada : opcoesIndisponiveis.entrySet()) {
					motivos.put(entrada.getKey(), entrada.getValue());
				}
				builder.put("opcoesIndisponiveis", motivos.build());
			}
			return builder.build();
		}
	}

	public record DeclaracaoRegistrada(int rodada, String jogadorId, int gloriaPublica, int ouroEnterrado,
			int pontosSecretos, int pontosTotais, int meta) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("rodada", BigDecimal.valueOf(rodada))
					.put("jogador", jogadorId)
					.put("gloriaPublica", BigDecimal.valueOf(gloriaPublica))
					.put("ouroEnterrado", BigDecimal.valueOf(ouroEnterrado))
					.put("pontosSecretos", BigDecimal.valueOf(pontosSecretos))
					.put("pontosTotais", BigDecimal.valueOf(pontosTotais))
					.put("meta", BigDecimal.valueOf(meta))
					.put("verificada", true)
					.build();
		}
	}

	/** Pontuação de um jogador no resultado final, incluindo os pontos secretos. */
	public record PontuacaoFinal(String jogadorId, int gloriaPublica, int ouroEnterrado, int pontosSecretos,
			int pontosTotais, boolean atingiuMeta) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("jogador", jogadorId)
					.put("gloriaPublica", BigDecimal.valueOf(gloriaPublica))
					.put("ouroEnterrado", BigDecimal.valueOf(ouroEnterrado))
					.put("pontosSecretos", BigDecimal.valueOf(pontosSecretos))
					.put("pontosTotais", BigDecimal.valueOf(pontosTotais))
					.put("atingiuMeta", atingiuMeta)
					.build();
		}
	}

	/**
	 * Detalhamento final de um vencedor: rodada da declaração (0 se não
	 * declarou), glórias com causa e rodada, ouro enterrado consolidado por
	 * rodada e a pontuação final.
	 */
	public record DetalheVencedor(String jogadorId, int rodadaDeclaracao, List<RegistroGloria> glorias,
			List<RegistroOuroEnterradoConsolidado> ouroEnterrado, PontuacaoFinal pontuacao) {

		public DetalheVencedor {
			jogadorId = jogadorId == null ? "" : jogadorId;
			glorias = List.copyOf(glorias == null ? List.of() : glorias);
			ouroEnterrado = List.copyOf(ouroEnterrado == null ? List.of() : ouroEnterrado);
		}

		public ObjetoJson paraJson() {
			List<ValorJson> gloriasJson = new ArrayList<>(glorias.size());
			for (RegistroGloria gloria : glorias) {
				gloriasJson.add(gloria.paraJson());
			}
			List<ValorJson> ouroJson = new ArrayList<>(ouroEnterrado.size());
			for (RegistroOuroEnterradoConsolidado ouro : ouroEnterrado) {
				ouroJson.add(ouro.paraJson());
			}
			return ObjetoJson.builder()
					.put("jogador", jogadorId)
					.put("rodadaDeclaracao", BigDecimal.valueOf(rodadaDeclaracao))
					.put("glorias", ListaJson.of(gloriasJson.toArray(ValorJson[]::new)))
					.put("ouroEnterradoPorRodada", ListaJson.of(ouroJson.toArray(ValorJson[]::new)))
					.put("pontuacao", pontuacao == null ? NuloJson.INSTANCE : pontuacao.paraJson())
					.build();
		}
	}

	/** Resultado final com condição de encerramento, desempate e vencedores. */
	public record ResultadoPartida(String condicaoEncerramento, String motivoEncerramento, String desempate,
			List<String> vencedores, List<PontuacaoFinal> pontuacoes, int meta, int rodada,
			List<String> declarantes, String detalhe, List<DetalheVencedor> detalhesVencedores) {

		public ResultadoPartida {
			condicaoEncerramento = condicaoEncerramento == null ? "" : condicaoEncerramento;
			motivoEncerramento = motivoEncerramento == null ? "" : motivoEncerramento;
			desempate = desempate == null ? DeclaracaoVitoria.Desempate.NENHUM.name() : desempate;
			vencedores = List.copyOf(vencedores == null ? List.of() : vencedores);
			pontuacoes = List.copyOf(pontuacoes == null ? List.of() : pontuacoes);
			declarantes = List.copyOf(declarantes == null ? List.of() : declarantes);
			detalhe = detalhe == null ? "" : detalhe;
			detalhesVencedores = List.copyOf(detalhesVencedores == null ? List.of() : detalhesVencedores);
		}

		public ObjetoJson paraJson() {
			List<ValorJson> pontuacoesJson = new ArrayList<>(pontuacoes.size());
			for (PontuacaoFinal pontuacao : pontuacoes) {
				pontuacoesJson.add(pontuacao.paraJson());
			}
			List<ValorJson> detalhesJson = new ArrayList<>(detalhesVencedores.size());
			for (DetalheVencedor detalheVencedor : detalhesVencedores) {
				detalhesJson.add(detalheVencedor.paraJson());
			}
			return ObjetoJson.builder()
					.put("condicaoEncerramento", condicaoEncerramento)
					.put("motivoEncerramento", motivoEncerramento)
					.put("desempate", desempate)
					.putStrings("vencedores", vencedores)
					.put("vencedor", vencedores.isEmpty() ? "" : vencedores.get(0))
					.put("pontuacoes", ListaJson.of(pontuacoesJson.toArray(ValorJson[]::new)))
					.put("detalhesVencedores", ListaJson.of(detalhesJson.toArray(ValorJson[]::new)))
					.put("meta", BigDecimal.valueOf(meta))
					.put("rodada", BigDecimal.valueOf(rodada))
					.putStrings("declarantes", declarantes)
					.put("detalhe", detalhe)
					.build();
		}
	}

	private record UltimaCompra(String portoId, int turnoDoJogador) {
	}

	private record RecrutamentoPendente(String jogadorId, String portoId, TestePericia teste, boolean sucesso,
			boolean abandonado, boolean muitasBruxas, int capacidade, int tripulacaoAntes, int faltantes) {
	}

	public record ResolucaoEvento(String eventoId, String efeito, MomentoEvento momento, boolean confirmado,
			boolean placeholderBloqueado, boolean aplicado, boolean mantido, String detalhe,
			List<String> ativacoes) {

		public ResolucaoEvento {
			ativacoes = ativacoes == null ? List.of() : List.copyOf(ativacoes);
			detalhe = detalhe == null ? "" : detalhe;
		}

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("evento", eventoId)
					.put("efeito", efeito == null ? "" : efeito)
					.put("momento", momento == null ? "" : momento.name())
					.put("confirmado", confirmado)
					.put("placeholderBloqueado", placeholderBloqueado)
					.put("aplicado", aplicado)
					.put("mantido", mantido)
					.put("detalhe", detalhe)
					.putStrings("ativacoes", ativacoes)
					.build();
		}
	}

	public record ResultadoAtivacaoNpc(String npcId, String zonaOrigem, String zonaDestino, Direcao direcaoUsada,
			String alvoPerseguido) {

		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("npc", npcId)
					.put("zonaOrigem", zonaOrigem)
					.put("zonaDestino", zonaDestino)
					.put("direcao", direcaoUsada == null ? "" : direcaoUsada.name());
			if (alvoPerseguido != null && !alvoPerseguido.isBlank()) {
				builder.put("alvo", alvoPerseguido);
			}
			return builder.build();
		}
	}

	public record EncontroNpc(String jogadorId, String npcId, int ordem, String contexto) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("jogador", jogadorId)
					.put("npc", npcId)
					.put("ordem", BigDecimal.valueOf(ordem))
					.put("contexto", contexto == null ? "" : contexto)
					.build();
		}
	}

	public record ResolucaoRumor(String rumorId, String efeitoCodigo, boolean verdadeiro,
			boolean cartaRevelada, String detalhe, boolean escolhaPendente, boolean cartaMantida,
			boolean cartaDescartada, boolean gloriaGanha, boolean cartaGloriaConcedida, int ouroRecebido,
			Rumor rumor) {

		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("rumorId", rumorId)
					.put("efeitoCodigo", efeitoCodigo)
					.put("verdadeiro", verdadeiro)
					.put("cartaRevelada", cartaRevelada)
					.put("detalhe", detalhe)
					.put("escolhaPendente", escolhaPendente)
					.put("cartaMantida", cartaMantida)
					.put("cartaDescartada", cartaDescartada)
					.put("gloriaGanha", gloriaGanha)
					.put("cartaGloriaConcedida", cartaGloriaConcedida)
					.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido));
			if (rumor != null) {
				builder.put("rumor", rumor.paraJson());
			}
			return builder.build();
		}
	}

	public record ResolucaoGloria(String cartaId, String nome, String efeitoCodigo, String detalhe,
			boolean escolhaPendente, ObjetoJson extra) {

		public ResolucaoGloria {
			extra = extra == null ? ObjetoJson.empty() : extra;
		}

		public ResolucaoGloria(String cartaId, String nome, String efeitoCodigo, String detalhe,
				boolean escolhaPendente) {
			this(cartaId, nome, efeitoCodigo, detalhe, escolhaPendente, ObjetoJson.empty());
		}

		public ResolucaoGloria(String cartaId, String efeitoCodigo, String detalhe, boolean escolhaPendente) {
			this(cartaId, "", efeitoCodigo, detalhe, escolhaPendente, ObjetoJson.empty());
		}

		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder();
			for (String chave : extra.keys()) {
				builder.put(chave, extra.get(chave));
			}
			builder.put("cartaId", cartaId)
					.put("efeitoCodigo", efeitoCodigo)
					.put("detalhe", detalhe)
					.put("escolhaPendente", escolhaPendente);
			if (nome != null && !nome.isBlank()) {
				builder.put("nome", nome);
			}
			return builder.build();
		}
	}

	/** Impacto de combate já resolvido, preservado para auditoria e reconexão. */
	public record ImpactoCombate(int ordem, String origemId, String alvoId, FaceDado faceLocalizacao,
			LocalImpacto localRolado, LocalImpacto localFinal, boolean escolhaDoAlvo, boolean redirecionadoCasco,
			boolean anulado, boolean absorvido, String armaEspecial, String habilidade, boolean refletido) {

		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("ordem", BigDecimal.valueOf(ordem))
					.put("origem", origemId)
					.put("alvo", alvoId)
					.put("faceLocalizacao", faceLocalizacao == null ? "" : faceLocalizacao.name())
					.put("escolhaDoAlvo", escolhaDoAlvo)
					.put("redirecionadoCasco", redirecionadoCasco)
					.put("anulado", anulado)
					.put("absorvido", absorvido)
					.put("refletido", refletido);
			if (localRolado != null) {
				builder.put("localRolado", localRolado.name());
			}
			if (localFinal != null) {
				builder.put("localFinal", localFinal.name());
			}
			if (armaEspecial != null && !armaEspecial.isBlank()) {
				builder.put("armaEspecial", armaEspecial);
			}
			if (habilidade != null && !habilidade.isBlank()) {
				builder.put("habilidade", habilidade);
			}
			return builder.build();
		}
	}

	private static final class SucessaoPendente {
		private final String jogadorId;
		private final Sucessao.Motivo motivo;
		private Capitao capitao;
		private TipoNavio navioEscolhido;

		private SucessaoPendente(String jogadorId, Sucessao.Motivo motivo, Capitao capitao,
				TipoNavio navioEscolhido) {
			this.jogadorId = jogadorId;
			this.motivo = motivo;
			this.capitao = capitao;
			this.navioEscolhido = navioEscolhido;
		}

		private boolean escolhaPendente() {
			return capitao == null;
		}
	}

	/**
	 * Retorno padronizado da aplicação de um comando: {@code duplicado} indica
	 * reentrega de uma sequência já aplicada (sem novo efeito), e {@code resultado}
	 * é o documento público produzido.
	 */
	public record ResultadoComando(boolean aplicado, boolean duplicado, long sequencia, ObjetoJson resultado) {

		public ResultadoComando {
			resultado = resultado == null ? ObjetoJson.empty() : resultado.copia();
		}

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("sequencia", BigDecimal.valueOf(sequencia))
					.put("aplicado", aplicado)
					.put("duplicado", duplicado)
					.put("resultado", resultado)
					.build();
		}

		public ObjetoJson paraDocumento() {
			return paraJson();
		}

		public String jogador() {
			return resultado.getString("jogador").orElse("");
		}

		public String acao() {
			return resultado.getString("acao").orElse("");
		}

		public String detalhe() {
			return resultado.getString("detalhe").orElse("");
		}

		public String opcao() {
			return resultado.getString("opcao").orElse("");
		}

		public int rodada() {
			return resultado.getNumber("rodada").map(BigDecimal::intValue).orElse(0);
		}
	}

	private final String id;
	private final List<String> jogadores;
	private final Preparacao preparacao;
	private final DiarioComandos diarioComandos = new DiarioComandos();
	private final List<Evento> eventos = new ArrayList<>();
	private final List<MensagemPrivada> mensagensPrivadas = new ArrayList<>();
	private final Map<String, ObjetoJson> estadosPrivados = new LinkedHashMap<>();
	private final Frota frota = new Frota();
	private final Map<String, Integer> ouroEnterrado = new LinkedHashMap<>();
	private final Map<String, Integer> ouroCavernasPorJogador = new LinkedHashMap<>();
	private final List<DeclaracaoRegistrada> declaracoesVitoria = new ArrayList<>();
	private final Map<String, Integer> turnosJogados = new LinkedHashMap<>();
	private final Map<String, ResumoInicioTurno> resumoTurnoPorJogador = new LinkedHashMap<>();
	private final Map<String, ObjetoJson> retornoSobreviventeResumoPorJogador = new LinkedHashMap<>();
	private final Map<String, ObjetoJson> navioComUmaHistoriaResumoPorJogador = new LinkedHashMap<>();
	private FeedbackEvento feedbackEventoPendente;
	private final List<FeedbackEvento> feedbackEventoFila = new ArrayList<>();
	private boolean turnoPendenteAvanco;
	private int proximoIdFeedback;
	private final Map<String, Integer> marcoEventosPorJogador = new LinkedHashMap<>();
	private final Map<String, UltimaCompra> ultimaCompraPorJogador = new LinkedHashMap<>();
	private final Set<String> comprasComGloria = new HashSet<>();
	private final List<TipoModificacao> modificacoesRedistribuidasPendentes = new ArrayList<>();
	private final MissoesAtivas missoesAtivas = new MissoesAtivas();
	private final EstadoRumores estadoRumores = new EstadoRumores();
	private final EfeitosPersistentes efeitosPersistentes = new EfeitosPersistentes();
	private final List<RegistroGloria> registrosGloria = new ArrayList<>();
	private final List<RegistroOuroEnterrado> registrosOuroEnterrado = new ArrayList<>();
	private final EstadoGuerras estadoGuerras = new EstadoGuerras();
	private final EstadoNpcs estadoNpcs = new EstadoNpcs();
	private final EstadoEventos estadoEventos = new EstadoEventos();
	private final Set<String> perdoesUsados = new LinkedHashSet<>();
	private Aleatoriedade aleatoriedadeExplicita;
	private final Tabuleiro tabuleiro;
	private final Dado dado;
	private final List<TestePericia> testesPericia = new ArrayList<>();
	private GanchosPartida ganchos = GanchosPartida.NENHUM;
	private SolicitacaoDecisao decisaoEmAberto;
	private AtaqueMercante ataqueMercante;
	private final Map<String, ObjetoJson> relatoriosAtaqueMercante = new LinkedHashMap<>();
	private final Map<String, String> relatoriosBatalhaPendentes = new LinkedHashMap<>();
	private Rodada rodadaAtual;
	private Turno turnoAtual;
	private final ModoTeste modoTeste = new ModoTeste();
	private final HarnessModoTeste harnessModoTeste = new HarnessModoTeste(modoTeste,
			new PortaModoTestePartida(this));
	private List<Carta> selecaoEventoPendente = List.of();
	private AcaoPorto acaoPortoAtual;
	private RecrutamentoPendente recrutamentoPendente;
	private InterpretacaoPrecoCompra interpretacaoPreco = InterpretacaoPrecoCompra.COMPRA;
	private PoliticaRevelacaoPorto politicaRevelacaoPorto = PoliticaRevelacaoPorto.PADRAO;
	private int metaVitoria = DeclaracaoVitoria.META_PADRAO;
	private boolean rebaralharEventosAoEsgotar;
	private ResultadoPartida resultado;
	private String motivoEncerramento = "";
	private long proximoTesteId = 1;
	private long proximoIdDecisao = 1;
	private long proximoIdAtaqueMercante = 1;
	private ContextoUso contextoUso = ContextoUso.FORA_COMBATE;
	private long versao;
	private boolean encerrada;
	private final EstadoCombateNaval estadoCombateNaval = new EstadoCombateNaval();
	private final MaquinaCombateNaval maquinaCombateNaval = new MaquinaCombateNaval(estadoCombateNaval,
			new PortaCombateNaval(this));
	private final List<Combate> combates = new ArrayList<>();
	private final EstadoCombateTripulacao estadoCombateTripulacao = new EstadoCombateTripulacao();
	private final MaquinaCombateTripulacao maquinaCombateTripulacao = new MaquinaCombateTripulacao(
			estadoCombateTripulacao, new PortaCombateTripulacao(this));
	private FluxoTripulacao fluxoTripulacao;
	private EfeitoMissao.AdversarioCombateTripulacao adversarioCombateMissaoAtual;
	private String ultimaDecisaoCombateMissao = "";
	private boolean combateTripulacaoMissaoInterrompido;
	private ObjetoJson extraResultadoDecisao;
	private final Set<String> capitaesMortos = new LinkedHashSet<>();
	private final Map<String, Saque.Oportunidade> saquesPendentes = new LinkedHashMap<>();
	private final Map<String, SucessaoPendente> sucessoesPendentes = new LinkedHashMap<>();
	private final Map<String, String> portoOuroEnterrado = new LinkedHashMap<>();
	private boolean encerrandoPorMorte;
	private final Set<String> efeitosIniciaisHabilidadeAplicados = new LinkedHashSet<>();
	private final ContextoHabilidadeCapitao contextoHabilidadeCapitao = new ContextoHabilidadeCapitaoPartida(this);
	private final ContextoEspecialista contextoEspecialista = new ContextoEspecialistaPartida(this);
	private final ContextoNpc contextoNpc = new ContextoNpcPartida(this);
	private Runnable aoTerminarCombate;

	/**
	 * Cria uma partida sem preparação (sem tabuleiro/fase de preparação).
	 *
	 * @param id identificador da partida
	 * @param jogadores identificadores únicos dos jogadores, na ordem de turno
	 */
	public Partida(String id, Collection<String> jogadores) {
		this(id, jogadores, null, Dado.aleatorio());
	}

	/**
	 * Cria uma partida vinculada a uma preparação já existente.
	 *
	 * @param id identificador da partida
	 * @param jogadores identificadores únicos dos jogadores, na ordem de turno
	 * @param preparacao preparação com os mesmos jogadores (pode ser nula)
	 */
	public Partida(String id, Collection<String> jogadores, Preparacao preparacao) {
		this(id, jogadores, preparacao, Dado.aleatorio());
	}

	/**
	 * Construtor principal: valida o id, a lista de jogadores (não nula, não
	 * vazia, sem vazios/duplicados) e a correspondência com os jogadores da
	 * preparação; quando há preparação, cria o tabuleiro.
	 *
	 * @param id identificador da partida
	 * @param jogadores identificadores únicos dos jogadores, na ordem de turno
	 * @param preparacao preparação vinculada (pode ser nula)
	 * @param dado fonte de aleatoriedade nas rolagens (obrigatória)
	 * @throws IllegalArgumentException se id/jogadores/preparação forem inválidos
	 * @throws NullPointerException se {@code dado} for nulo
	 */
	public Partida(String id, Collection<String> jogadores, Preparacao preparacao, Dado dado) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da partida é obrigatório");
		}
		if (jogadores == null || jogadores.isEmpty()) {
			throw new IllegalArgumentException("partida exige ao menos um jogador");
		}
		LinkedHashSet<String> unicos = new LinkedHashSet<>();
		for (String jogador : jogadores) {
			if (jogador == null || jogador.isBlank()) {
				throw new IllegalArgumentException("identificação de jogador inválida");
			}
			if (!unicos.add(jogador)) {
				throw new IllegalArgumentException("jogador duplicado na partida: " + jogador);
			}
		}
		this.id = id;
		this.jogadores = List.copyOf(unicos);
		if (preparacao != null && !preparacao.jogadores().equals(this.jogadores)) {
			throw new IllegalArgumentException("Jogadores da preparação não correspondem aos da partida");
		}
		this.preparacao = preparacao;
		this.tabuleiro = preparacao == null ? null : new Tabuleiro(preparacao);
		this.dado = Objects.requireNonNull(dado, "dado de rolagem é obrigatório");
	}

	/**
	 * Define os ganchos de extensão externa usados em pontos de suspensão
	 * (encontros NPC, trilha de mercadores). Nulo equivale a
	 * {@link GanchosPartida#NENHUM}.
	 */
	public synchronized void definirGanchos(GanchosPartida ganchos) {
		this.ganchos = ganchos == null ? GanchosPartida.NENHUM : ganchos;
	}

	/**
	 * Aplica um comando no formato legado ({@link ComandoJogo#documento()}).
	 * Delega ao mesmo pipeline de validação/despacho do comando tipado.
	 *
	 * @param jogadorId jogador emissor
	 * @param sequencia sequência monotônica do jogador
	 * @param comando comando recebido (nulo é rejeitado como comando inválido)
	 * @return resultado padronizado (aplicado/duplicado + documento)
	 * @throws RegraJogoException se o comando violar regras de jogo
	 */
	public synchronized ResultadoComando aplicarComando(String jogadorId, long sequencia, ComandoJogo comando) {
		return aplicarComando(jogadorId, sequencia, comando == null ? null : comando.documento());
	}

	/**
	 * Aplica um comando da hierarquia tipada, preservando as ações legadas via
	 * {@code HandlerComandos}. Comandos {@code Desconhecida} caem no despacho
	 * legado por string.
	 *
	 * @param jogadorId jogador emissor
	 * @param sequencia sequência monotônica do jogador
	 * @param comando comando tipado (nulo é rejeitado como comando inválido)
	 * @return resultado padronizado (aplicado/duplicado + documento)
	 * @throws RegraJogoException se o comando violar regras de jogo
	 */
	public synchronized ResultadoComando aplicarComandoTipado(String jogadorId, long sequencia,
			com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo comando) {
		return aplicarComando(jogadorId, sequencia, comando == null ? null : comando.documento(), comando);
	}

	synchronized ResultadoComando aplicarComando(String jogadorId, long sequencia, ObjetoJson comando) {
		return aplicarComando(jogadorId, sequencia, comando, null);
	}

	private ResultadoComando aplicarComando(String jogadorId, long sequencia, ObjetoJson comando,
			com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo tipada) {
		// Ordem: valida jogador/partida/sequência/idempotência, normaliza aliases de
		// ação, trata preparação/decisão pendente e só então despacha a ação de turno.
		ValidacaoBaseComando validacao = validarComandoBase(jogadorId, sequencia, comando);
		if (validacao.duplicado() != null) {
			return validacao.duplicado();
		}
		String acao = validacao.acao();
		if ("DECLARAR".equalsIgnoreCase(acao) || "DECLARAR_META".equalsIgnoreCase(acao)) {
			acao = ACAO_DECLARAR_VITORIA;
		} else if ("ENTERRAR".equalsIgnoreCase(acao)) {
			acao = ACAO_ENTERRAR_OURO;
		}
		if (tipada != null) {
			String esperada = new HandlerComandos().acaoTipada(tipada, acao);
			if (!acao.equals(esperada)) {
				// O codec reconhece caixa diferente; o protocolo legado não reconhece todas.
				tipada = null;
			}
		}
		boolean despachoLegado = tipada == null || tipada instanceof Desconhecida;
		if (tipada instanceof EscolherCapitaoDraft
				|| (despachoLegado && Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT.equals(acao))) {
			return aplicarComandoDraft(jogadorId, sequencia, comando);
		}
		if (preparacao != null && (tipada instanceof EscolherNavio
				|| (despachoLegado && Preparacao.ACAO_ESCOLHER_NAVIO.equals(acao)))) {
			if (!preparacao.revelada()) {
				return aplicarComandoPreparacao(jogadorId, sequencia, acao, comando);
			}
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"A escolha secreta de embarcação já foi revelada");
		}
		if (tipada instanceof EscolherSucessor
				|| (despachoLegado && ACAO_ESCOLHER_SUCESSOR.equals(acao))) {
			return aplicarEscolhaSucessor(jogadorId, sequencia, comando);
		}
		boolean jogoEmTurnos = preparacao != null && preparacao.revelada();
		if (ACAO_DECLARAR_VITORIA.equals(acao)) {
			// Valida em modo somente-leitura antes de qualquer sincronização: a recusa
			// não pode iniciar rodada/turno, mudar a vez nem incrementar versão,
			// eventos ou ações, tanto no jogo em turnos quanto fora dele.
			ValidacaoDeclaracao validacaoDeclaracao = validarDeclaracaoVitoria(jogadorId);
			if (!validacaoDeclaracao.valida()) {
				rejeitarDeclaracao(jogadorId, sequencia, validacaoDeclaracao.codigo(),
						validacaoDeclaracao.mensagem());
			}
		}
		if ((tipada instanceof PagarPerdao || (despachoLegado && ACAO_PAGAR_PERDAO.equals(acao)))
				&& !jogoEmTurnos) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Perdão exige uma partida em andamento");
		}
		if (jogoEmTurnos) {
			sincronizarAndamentoComPreparacao();
		}
		if (tipada instanceof EscolherEvento
				|| (despachoLegado && ACAO_ESCOLHER_EVENTO.equals(acao))) {
			return aplicarEscolhaEvento(jogadorId, sequencia, comando);
		}
		if (tipada instanceof AdicionarCartaTeste
				|| (despachoLegado && ACAO_ADICIONAR_CARTA_TESTE.equals(acao))) {
			return aplicarAdicionarCartaTeste(jogadorId, sequencia, comando);
		}
		if (tipada instanceof AdicionarRecursoTeste
				|| (despachoLegado && ACAO_ADICIONAR_RECURSO_TESTE.equals(acao))) {
			return aplicarAdicionarRecursoTeste(jogadorId, sequencia, comando);
		}
		if ((tipada instanceof ConfirmarResumo
				|| (despachoLegado && ACAO_CONFIRMAR_RESUMO.equals(acao))) && decisaoEmAberto == null) {
			return aplicarConfirmarResumo(jogadorId, sequencia, comando);
		}
		if (tipada instanceof ConfirmarFeedback
				|| (despachoLegado && ACAO_CONFIRMAR_FEEDBACK.equals(acao))) {
			return aplicarConfirmarFeedback(jogadorId, sequencia, comando);
		}
		if (tipada instanceof ConfirmarRelatorioBatalha
				|| (despachoLegado && ACAO_CONFIRMAR_RELATORIO_BATALHA.equals(acao))) {
			return aplicarConfirmarRelatorioBatalha(jogadorId, sequencia);
		}
		if (feedbackEventoPendente != null && feedbackEventoPendente.visivelPara(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.AGUARDANDO_DECISAO,
					"Aguardando confirmação do feedback do evento para continuar");
		}
		String opcaoEscolhida = null;
		List<Integer> dadosEscolhidos = List.of();
		SolicitacaoDecisao decisaoARetomar = null;
		boolean decisaoResolvida = false;
		if (decisaoEmAberto != null) {
			DecisaoPendente decisao = decisaoEmAberto.decisao();
			boolean resolve = ACAO_RESOLVER_DECISAO.equals(acao)
					&& decisao.jogadorId().equals(jogadorId)
					&& decisao.id().equals(comando.getString("decisaoId").orElse(""))
					&& !ID_DECISAO_SUCESSAO_LOTE.equals(decisao.id());
			if (!resolve) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.AGUARDANDO_DECISAO,
						"Partida aguarda decisão pendente de " + decisao.jogadorId());
			}
			opcaoEscolhida = comando.getString("opcao").map(String::trim)
					.filter(texto -> !texto.isEmpty()).orElse(null);
			if (opcaoEscolhida != null && !decisao.opcoes().isEmpty()
					&& !decisao.opcoes().contains(opcaoEscolhida)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
						"Opção ilegal para a decisão " + decisao.id() + ": " + opcaoEscolhida);
			}
			if (comando.contains("dados")) {
				if (decisao.dadosSelecionaveis().isEmpty()) {
					throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
							"Decisão " + decisao.id() + " não aceita seleção de dados");
				}
				List<Integer> lidos = dadosArrayOpcional(comando, "dados");
				if (lidos == null) {
					throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
							"Campo 'dados' deve conter índices numéricos");
				}
				List<Integer> unicos = new ArrayList<>(new LinkedHashSet<>(lidos));
				for (Integer indice : unicos) {
					if (!decisao.dadosSelecionaveis().contains(indice)) {
						throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
								"Índice de dado não disponível na decisão " + decisao.id() + ": "
										+ indice);
					}
				}
				dadosEscolhidos = List.copyOf(unicos);
			}
			executarValidador(decisaoEmAberto.validador(), decisao.id(), opcaoEscolhida, jogadorId, sequencia);
			// Fecha a decisão antes de executar a continuação, para que ela possa abrir
			// uma nova decisão encadeada sem conflitar com a atual.
			decisaoARetomar = decisaoEmAberto;
			decisaoEmAberto = null;
			decisaoResolvida = true;
		}
		String detalhePublico = "";
		ObjetoJson extra = null;
		boolean encerrarTurno = false;
		boolean acaoDeTurnoExecutada = false;
		if (jogoEmTurnos && !decisaoResolvida) {
			if (ACAO_RESOLVER_DECISAO.equals(acao)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
						"Não existe decisão pendente para resolver");
			}
			boolean acaoLivre = ACAO_DECLARAR_VITORIA.equals(acao) || ACAO_APLICAR_SAQUE.equals(acao)
					|| ACAO_PAGAR_PERDAO.equals(acao)
					|| ACAO_CONFIRMAR_RELATORIO_BATALHA.equals(acao);
			boolean permiteSemAcoes = ACAO_PASSAR.equals(acao)
					|| (sessaoAportarAtiva(jogadorId)
							&& (ACAO_PASSAR.equals(acao) || comandoDeAtividadePortuaria(acao, comando)));
			if (!acaoLivre
					&& !(ACAO_USAR_CARTA_GLORIA.equals(acao) && contextoUso != ContextoUso.FORA_COMBATE)) {
				exigirTurnoDe(jogadorId, sequencia, permiteSemAcoes);
			}
			if (!acaoLivre) {
				verificarPrazoMissoes(jogadorId);
			}
			ResultadoAcao resultadoAcao = tipada == null
					? new HandlerComandos().despacharAcaoTurno(acao, jogadorId, sequencia, comando)
					: new HandlerComandos().despacharAcaoTurno(tipada, acao, jogadorId, sequencia, comando);
			detalhePublico = resultadoAcao.detalhePublico();
			extra = resultadoAcao.extra();
			encerrarTurno = resultadoAcao.encerrarTurno();
			acaoDeTurnoExecutada = !acaoLivre;
			if (!acaoLivre && turnoAtual != null) {
				turnoAtual.marcarAcaoExecutada();
			}
		}
		eventos.add(new Evento(sequencia, jogadorId, acao, detalhePublico));
		ObjetoJson.Builder resultadoBuilder = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", acao);
		if (opcaoEscolhida != null) {
			resultadoBuilder.put("opcao", opcaoEscolhida);
		}
		if (!dadosEscolhidos.isEmpty()) {
			resultadoBuilder.put("dados", inteirosJson(dadosEscolhidos));
		}
		if (!detalhePublico.isBlank()) {
			resultadoBuilder.put("detalhe", detalhePublico);
		}
		if (extra != null) {
			for (String chave : extra.keys()) {
				resultadoBuilder.put(chave, extra.get(chave));
			}
		}
		// Só encerra o turno se a ação de turno não abriu decisão e não resta sessão
		// de porto ativa (que pode continuar sem ações).
		if (acaoDeTurnoExecutada && decisaoEmAberto == null
				&& (encerrarTurno || (turnoAtual != null && turnoAtual.acoesRestantes() == 0
						&& !sessaoAportarAtiva(turnoAtual.jogadorId())))) {
			encerrarTurnoAtual();
		}
		if (decisaoResolvida && decisaoARetomar != null) {
			extraResultadoDecisao = null;
			executarContinuacao(decisaoARetomar.continuacao(), opcaoEscolhida == null ? "" : opcaoEscolhida,
					dadosEscolhidos);
			if (extraResultadoDecisao != null) {
				for (String chave : extraResultadoDecisao.keys()) {
					resultadoBuilder.put(chave, extraResultadoDecisao.get(chave));
				}
				extraResultadoDecisao = null;
			}
			executarAposResolver(decisaoARetomar.aposResolver());
		}
		encerrarTurnoSeJogadorMorto();
		resultadoBuilder.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("jogadorAtivo", turnoAtual == null ? "" : turnoAtual.jogadorId())
				.put("acoesRestantes", BigDecimal.valueOf(turnoAtual == null ? 0 : turnoAtual.acoesRestantes()));
		ObjetoJson resultado = resultadoBuilder.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		versao++;
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	private ValidacaoBaseComando validarComandoBase(String jogadorId, long sequencia, ObjetoJson comando) {
		validarJogador(jogadorId);
		if (encerrada) {
			throw ErroDominio.de(CodigoErro.PARTIDA_ENCERRADA, "A partida já foi encerrada")
					.paraRegraJogoException();
		}
		if (sequencia < 1) {
			throw ErroDominio.de(CodigoErro.COMANDO_INVALIDO,
					"Sequência de comando deve ser maior que zero")
					.comContexto("sequencia", String.valueOf(sequencia))
					.paraRegraJogoException();
		}
		long ultima = diarioComandos.ultimaSequencia(jogadorId);
		// Sequência já vista é reentrega idempotente: devolve o resultado anterior
		// marcado como duplicado, sem reaplicar efeitos nem avançar estado.
		if (sequencia <= ultima) {
			ObjetoJson anterior = diarioComandos.resultadoAnterior(jogadorId, sequencia);
			return new ValidacaoBaseComando(null, new ResultadoComando(false, true, sequencia,
					anterior == null ? ObjetoJson.empty() : anterior));
		}
		if (sequencia != ultima + 1) {
			throw ErroDominio.de(CodigoErro.FORA_DE_ORDEM,
					"Sequência fora de ordem para " + jogadorId + ": esperada " + (ultima + 1)
							+ ", recebida " + sequencia)
					.comContexto("jogador", jogadorId)
					.comContexto("esperada", String.valueOf(ultima + 1))
					.comContexto("recebida", String.valueOf(sequencia))
					.paraRegraJogoException();
		}
		if (comando == null) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.COMANDO_INVALIDO, "Comando ausente");
		}
		String acao = comando.getString("acao").map(String::trim).filter(texto -> !texto.isEmpty()).orElse(null);
		if (acao == null) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.COMANDO_INVALIDO,
					"Comando deve informar 'acao'");
		}
		return new ValidacaoBaseComando(acao, null);
	}

	private record ValidacaoBaseComando(String acao, ResultadoComando duplicado) {
	}

	private record ResultadoAcao(String detalhePublico, ObjetoJson extra, boolean encerrarTurno) {
	}

	/**
	 * Despachante interno de comandos: traduz ações legadas (string) e comandos
	 * tipados para os executores de turno/porto, mantendo compatibilidade entre
	 * os dois protocolos. Não mantém estado próprio.
	 */
	private final class HandlerComandos {

		private String acaoTipada(com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo tipada, String acao) {
			return switch (tipada) {
				case EscolherNavio _ -> Preparacao.ACAO_ESCOLHER_NAVIO;
				case EscolherCapitaoDraft _ -> Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT;
				case EscolherSucessor _ -> ACAO_ESCOLHER_SUCESSOR;
				case EscolherEvento _ -> ACAO_ESCOLHER_EVENTO;
				case AdicionarCartaTeste _ -> ACAO_ADICIONAR_CARTA_TESTE;
				case AdicionarRecursoTeste _ -> ACAO_ADICIONAR_RECURSO_TESTE;
				case ConfirmarResumo _ -> ACAO_CONFIRMAR_RESUMO;
				case ConfirmarFeedback _ -> ACAO_CONFIRMAR_FEEDBACK;
				case ConfirmarRelatorioBatalha _ -> ACAO_CONFIRMAR_RELATORIO_BATALHA;
				case ResolverDecisao _ -> ACAO_RESOLVER_DECISAO;
				case Mover _ -> ACAO_MOVER;
				case Rastrear _ -> ACAO_RASTREAR;
				case Passar _ -> ACAO_PASSAR;
				case UsarCartaGloria _ -> ACAO_USAR_CARTA_GLORIA;
				case Aposentar _ -> ACAO_APOSENTAR;
				case DeclararVitoria _ -> ACAO_DECLARAR_VITORIA;
				case AplicarSaque _ -> ACAO_APLICAR_SAQUE;
				case PagarPerdao _ -> ACAO_PAGAR_PERDAO;
				case EnterrarOuroDireto _ -> ACAO_ENTERRAR_OURO;
				case AbrirAcaoPorto _, Vender _, ConsultarOfertaCompra _, Comprar _, ComprarNavio _,
						Reparar _, ReparoCompleto _, ComprarModificacao _, ReativarCasco _, ArmaEspecial _,
						RecrutarTestar _, RecrutarConfirmar _, RecrutarCancelar _, ObterRumor _,
						InvestigarRumorNoPorto _, InvestigarRumorDireto _, ReivindicarMissao _,
						ProgressoMissao _, ConcluirMissao _, ContratarEspecialista _, EnterrarOuro _,
						AcaoPortoDesconhecida _ -> ACAO_PORTO;
				case Desconhecida _ -> acao;
			};
		}

		private ResultadoAcao despacharAcaoTurno(com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo tipada,
				String acao, String jogadorId, long sequencia, ObjetoJson comando) {
			return switch (tipada) {
				case Mover _ -> executarMovimento(jogadorId, sequencia, comando);
				case Rastrear _ -> executarRastreio(jogadorId, sequencia, comando);
				case EnterrarOuroDireto _ -> executarEnterroOuroOuCavernas(jogadorId, sequencia, comando);
				case Passar _ -> executarPassar(jogadorId);
				case UsarCartaGloria _ -> executarUsoCartaGloria(jogadorId, sequencia, comando);
				case Aposentar _ -> executarAposentadoria(jogadorId, sequencia);
				case DeclararVitoria _ -> executarDeclaracaoVitoria(jogadorId, sequencia);
				case AplicarSaque _ -> executarSaque(jogadorId, sequencia, comando);
				case PagarPerdao _ -> executarPerdaoClemencia(jogadorId, sequencia, comando);
				case AbrirAcaoPorto _, Vender _, ConsultarOfertaCompra _, Comprar _, ComprarNavio _,
						Reparar _, ReparoCompleto _, ComprarModificacao _, ReativarCasco _, ArmaEspecial _,
						RecrutarTestar _, RecrutarConfirmar _, RecrutarCancelar _, ObterRumor _,
						InvestigarRumorNoPorto _, InvestigarRumorDireto _, ReivindicarMissao _,
						ProgressoMissao _, ConcluirMissao _, ContratarEspecialista _, EnterrarOuro _,
						AcaoPortoDesconhecida _ -> executarAcaoPorto(jogadorId, sequencia, comando, tipada);
				case EscolherNavio _, EscolherCapitaoDraft _, EscolherSucessor _, EscolherEvento _,
						AdicionarCartaTeste _, AdicionarRecursoTeste _, ConfirmarResumo _, ConfirmarFeedback _,
						ConfirmarRelatorioBatalha _, ResolverDecisao _, Desconhecida _ ->
						throw registrarRejeicao(jogadorId, sequencia,
								RegraJogoException.COMANDO_INVALIDO, "Ação desconhecida no turno: " + acao);
			};
		}

		private ResultadoAcao despacharAcaoTurno(String acao, String jogadorId, long sequencia,
				ObjetoJson comando) {
			return switch (acao) {
				case ACAO_MOVER -> executarMovimento(jogadorId, sequencia, comando);
				case ACAO_RASTREAR -> executarRastreio(jogadorId, sequencia, comando);
				case ACAO_PORTO -> executarAcaoPorto(jogadorId, sequencia, comando);
				case ACAO_ENTERRAR_OURO -> executarEnterroOuroOuCavernas(jogadorId, sequencia, comando);
				case ACAO_PASSAR -> executarPassar(jogadorId);
				case ACAO_USAR_CARTA_GLORIA -> executarUsoCartaGloria(jogadorId, sequencia, comando);
				case ACAO_APOSENTAR -> executarAposentadoria(jogadorId, sequencia);
				case ACAO_DECLARAR_VITORIA -> executarDeclaracaoVitoria(jogadorId, sequencia);
				case ACAO_APLICAR_SAQUE -> executarSaque(jogadorId, sequencia, comando);
				case ACAO_PAGAR_PERDAO -> executarPerdaoClemencia(jogadorId, sequencia, comando);
				default -> throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
						"Ação desconhecida no turno: " + acao);
			};
		}

		private ResultadoAcao despacharAtividadePorto(String atividade, String jogadorId, long sequencia,
				ObjetoJson comando, PosicaoNavio posicao) {
			return switch (atividade) {
				case AcaoPorto.ATIVIDADE_VENDER -> executarVendaPorto(jogadorId, sequencia, comando, posicao);
				case AcaoPorto.ATIVIDADE_COMPRAR -> executarCompraPorto(jogadorId, sequencia, comando, posicao);
				case AcaoPorto.ATIVIDADE_ESTALEIRO -> executarEstaleiro(jogadorId, sequencia, comando, posicao);
				case AcaoPorto.ATIVIDADE_RECRUTAR -> executarRecrutamento(jogadorId, sequencia, comando, posicao);
				case AcaoPorto.ATIVIDADE_MISSAO -> executarMissaoPorto(jogadorId, sequencia, comando, posicao);
				case AcaoPorto.ATIVIDADE_RUMOR -> executarRumorPorto(jogadorId, sequencia, comando, posicao);
				case AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR -> executarInvestigarRumorPorto(jogadorId, sequencia,
						comando, posicao);
				case AcaoPorto.ATIVIDADE_ESPECIALISTA -> executarEspecialistaPorto(jogadorId, sequencia, comando,
						posicao);
				case AcaoPorto.ATIVIDADE_ENTERRAR_OURO -> executarEnterroOuro(jogadorId, sequencia, comando, posicao);
				default -> throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
						"Atividade de porto desconhecida: " + atividade);
			};
		}

		private ResultadoAcao despacharAtividadePorto(
				com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo tipada, String atividade,
				String jogadorId, long sequencia, ObjetoJson comando, PosicaoNavio posicao) {
			return switch (tipada) {
				case Vender _ -> executarVendaPorto(jogadorId, sequencia, comando, posicao);
				case ConsultarOfertaCompra _, Comprar _ ->
					executarCompraPorto(jogadorId, sequencia, comando, posicao);
				case ComprarNavio _ -> executarCompraNavio(jogadorId, sequencia, comando);
				case Reparar _, ReparoCompleto _ -> executarReparo(jogadorId, sequencia, comando);
				case ComprarModificacao _ -> executarCompraModificacao(jogadorId, sequencia);
				case ReativarCasco _ -> executarReativarCasco(jogadorId, sequencia);
				case ArmaEspecial _ -> executarArmaEspecial(jogadorId, sequencia, comando);
				case RecrutarTestar _ -> testarRecrutamento(jogadorId, sequencia, posicao);
				case RecrutarConfirmar _ -> confirmarRecrutamento(jogadorId, sequencia, comando, posicao);
				case RecrutarCancelar _ -> cancelarRecrutamento(jogadorId, posicao);
				case ObterRumor _ -> executarRumorPorto(jogadorId, sequencia, comando, posicao);
				case InvestigarRumorNoPorto _, InvestigarRumorDireto _ ->
					executarInvestigarRumorPorto(jogadorId, sequencia, comando, posicao);
				case ReivindicarMissao _, ProgressoMissao _, ConcluirMissao _ ->
					executarMissaoPorto(jogadorId, sequencia, comando, posicao, tipada);
				case ContratarEspecialista _ -> executarEspecialistaPorto(jogadorId, sequencia, comando, posicao);
				case EnterrarOuro _ -> executarEnterroOuro(jogadorId, sequencia, comando, posicao);
				default -> despacharAtividadePorto(atividade, jogadorId, sequencia, comando, posicao);
			};
		}

		private boolean subacaoPortoCompativel(
				com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo tipada, ObjetoJson comando) {
			String atividade = comando.getString("atividade").map(String::trim)
					.map(texto -> texto.toUpperCase(Locale.ROOT)).orElse("");
			String servico = comando.getString("servico").map(String::trim)
					.map(texto -> texto.toUpperCase(Locale.ROOT)).orElse("");
			String operacao = comando.getString("operacao").map(String::trim)
					.map(texto -> texto.toUpperCase(Locale.ROOT)).orElse("");
			return switch (tipada) {
				case AbrirAcaoPorto _ -> atividade.isEmpty();
				case Vender _ -> AcaoPorto.ATIVIDADE_VENDER.equals(atividade);
				case ConsultarOfertaCompra _ -> AcaoPorto.ATIVIDADE_COMPRAR.equals(atividade)
						&& !comando.contains("cargas");
				case Comprar _ -> AcaoPorto.ATIVIDADE_COMPRAR.equals(atividade)
						&& comando.contains("cargas");
				case ComprarNavio _ -> AcaoPorto.ATIVIDADE_ESTALEIRO.equals(atividade)
						&& AcaoPorto.SERVICO_COMPRAR_NAVIO.equals(servico);
				case Reparar _ -> AcaoPorto.ATIVIDADE_ESTALEIRO.equals(atividade)
						&& AcaoPorto.SERVICO_REPARAR.equals(servico) && comando.contains("local");
				case ReparoCompleto _ -> AcaoPorto.ATIVIDADE_ESTALEIRO.equals(atividade)
						&& AcaoPorto.SERVICO_REPARAR.equals(servico) && !comando.contains("local");
				case ComprarModificacao _ -> AcaoPorto.ATIVIDADE_ESTALEIRO.equals(atividade)
						&& AcaoPorto.SERVICO_MODIFICACAO.equals(servico);
				case ReativarCasco _ -> AcaoPorto.ATIVIDADE_ESTALEIRO.equals(atividade)
						&& AcaoPorto.SERVICO_REATIVAR_CASCO.equals(servico);
				case ArmaEspecial _ -> AcaoPorto.ATIVIDADE_ESTALEIRO.equals(atividade)
						&& AcaoPorto.SERVICO_ARMA_ESPECIAL.equals(servico);
				case RecrutarTestar _ -> AcaoPorto.ATIVIDADE_RECRUTAR.equals(atividade)
						&& AcaoPorto.RECRUTAMENTO_TESTAR.equals(operacao);
				case RecrutarConfirmar _ -> AcaoPorto.ATIVIDADE_RECRUTAR.equals(atividade)
						&& AcaoPorto.RECRUTAMENTO_CONFIRMAR.equals(operacao);
				case RecrutarCancelar _ -> AcaoPorto.ATIVIDADE_RECRUTAR.equals(atividade)
						&& AcaoPorto.RECRUTAMENTO_CANCELAR.equals(operacao);
				case ObterRumor _ -> AcaoPorto.ATIVIDADE_RUMOR.equals(atividade) && "OBTER".equals(operacao);
				case InvestigarRumorNoPorto _ -> AcaoPorto.ATIVIDADE_RUMOR.equals(atividade)
						&& "INVESTIGAR".equals(operacao);
				case InvestigarRumorDireto _ -> AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR.equals(atividade);
				case ReivindicarMissao _ -> AcaoPorto.ATIVIDADE_MISSAO.equals(atividade)
						&& "REIVINDICAR".equals(operacao);
				case ProgressoMissao _ -> AcaoPorto.ATIVIDADE_MISSAO.equals(atividade)
						&& "PROGRESSO".equals(operacao);
				case ConcluirMissao _ -> AcaoPorto.ATIVIDADE_MISSAO.equals(atividade)
						&& "CONCLUIR".equals(operacao);
				case ContratarEspecialista _ -> AcaoPorto.ATIVIDADE_ESPECIALISTA.equals(atividade);
				case EnterrarOuro _ -> AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(atividade)
						|| "ENTERRAR".equals(atividade) || "ENTERRAR_OURO_NO_PORTO".equals(atividade);
				default -> false;
			};
		}
	}

	private static ObjetoJson comandoComAtividade(ObjetoJson comando, String atividade) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (comando != null) {
			for (String chave : comando.keys()) {
				builder.put(chave, comando.get(chave));
			}
		}
		builder.put("atividade", atividade);
		return builder.build();
	}

	private void exigirTurnoDe(String jogadorId, long sequencia, boolean permiteSemAcoes) {
		if (turnoAtual == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Não há turno ativo para " + jogadorId);
		}
		if (!turnoAtual.jogadorId().equals(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Não é o turno de " + jogadorId + " (jogador ativo: " + turnoAtual.jogadorId() + ")");
		}
		if (!turnoAtual.possuiAcoes() && !permiteSemAcoes) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.SEM_ACOES,
					"Sem ações restantes no turno de " + jogadorId);
		}
	}

	private boolean sessaoAportarAtiva(String jogadorId) {
		if (acaoPortoAtual == null || turnoAtual == null || !acaoPortoAtual.jogadorId().equals(jogadorId)) {
			return false;
		}
		PosicaoNavio posicao = frota.posicao(jogadorId);
		return posicao != null && posicao.emPorto()
				&& acaoPortoAtual.pertenceA(jogadorId, posicao.portoId());
	}

	private boolean comandoDeAtividadePortuaria(String acao, ObjetoJson comando) {
		if (ACAO_ENTERRAR_OURO.equals(acao)) {
			return true;
		}
		return ACAO_PORTO.equals(acao) && textoObrigatorio(comando, "atividade") != null;
	}

	private ResultadoAcao executarMovimento(String jogadorId, long sequencia, ObjetoJson comando) {
		String zonaId = textoObrigatorio(comando, "zona");
		if (zonaId == null) {
			ObjetoJson destino = comando.getObject("destino").orElse(null);
			if (destino != null) {
				zonaId = textoObrigatorio(destino, "zona");
			}
		}
		String portoId = comando.getString("porto").map(String::trim).orElse("");
		if (!comando.contains("porto")) {
			ObjetoJson destino = comando.getObject("destino").orElse(null);
			if (destino != null) {
				portoId = destino.getString("porto").map(String::trim).orElse("");
			}
		}
		if (zonaId == null || zonaId.isBlank()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MOVIMENTO_INVALIDO,
					"Movimento deve informar a zona de destino");
		}
		PosicaoNavio origem = frota.posicao(jogadorId);
		if (origem == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MOVIMENTO_INVALIDO,
					"Posição do navio indisponível para " + jogadorId);
		}
		PosicaoNavio destino = portoId.isBlank() ? PosicaoNavio.noMar(zonaId) : PosicaoNavio.emPorto(zonaId, portoId);
		boolean exigeTesteAporte;
		try {
			exigeTesteAporte = validarMovimento(jogadorId, origem, destino);
		} catch (RegraJogoException e) {
			throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
		}
		return iniciarMovimento(jogadorId, origem, destino, exigeTesteAporte);
	}

	private ResultadoAcao iniciarMovimento(String jogadorId, PosicaoNavio origem, PosicaoNavio destino,
			boolean exigeTesteAporte) {
		TestePericia testeNavioFantasma = null;
		if (!destino.emPorto()) {
			Rumor navioFantasma = rumorVisivelPorEfeito(jogadorId, EfeitoCarta.NAVIO_FANTASMA);
			Capitao capitaoOrigem = preparacao == null ? null : preparacao.capitao(jogadorId);
			String zonaOrigem = capitaoOrigem == null ? "" : zonaDoPorto(capitaoOrigem.portoOrigem());
			if (navioFantasma != null && !zonaOrigem.isBlank() && destino.zonaId().equals(zonaOrigem)) {
				consumirRumorVisivel(jogadorId, EfeitoCarta.NAVIO_FANTASMA);
				testeNavioFantasma = executarTestePericia(jogadorId, Pericia.LIDERANCA,
						"RUMOR:" + navioFantasma.id());
				if (testeNavioFantasma.sucesso()) {
					registrarEventoPublico(jogadorId, "RUMOR",
							"Navio fantasma: teste de Liderança na tentativa de mover para "
									+ destino.zonaId() + " (SUCESSO)");
				}
				if (!testeNavioFantasma.sucesso()) {
					ReacaoTeste reacao = localizarReacaoTeste(jogadorId, testeNavioFantasma);
					if (reacao != null) {
						abrirDecisaoReacaoTeste(jogadorId, reacao,
								new ContinuacaoDecisao.ContinuacaoGloriaReacaoMovimento(jogadorId,
										reacao.carta().id(), reacao.gloria(), origem, destino,
										exigeTesteAporte, false, null, "", testeNavioFantasma));
						ObjetoJson extra = ObjetoJson.builder()
								.put("origem", origem.paraJson())
								.put("destino", destino.paraJson())
								.put("efeitoRumor", EfeitoCarta.NAVIO_FANTASMA)
								.put("teste", testeNavioFantasma.paraJson())
								.put("escolhaPendente", true)
								.put("reacaoGloria", reacao.gloria().efeitoCodigo())
								.build();
						return new ResultadoAcao("Navio fantasma: oferta de reação à falha no teste de "
								+ "Liderança", extra, false);
					}
					return falharMovimentoNavioFantasma(jogadorId, origem, destino, testeNavioFantasma);
				}
			}
		}
		return continuarMovimentoAposNavioFantasma(jogadorId, origem, destino, exigeTesteAporte,
				testeNavioFantasma);
	}

	private ResultadoAcao falharMovimentoNavioFantasma(String jogadorId, PosicaoNavio origem,
			PosicaoNavio destino, TestePericia teste) {
		turnoAtual.consumirAcao();
		registrarEventoPublico(jogadorId, "RUMOR",
				"Navio fantasma: teste de Liderança na tentativa de mover para " + destino.zonaId()
						+ " (FALHA)");
		String detalheFalha = "Navio fantasma: falha no teste de Liderança; movimento para "
				+ destino.zonaId() + " bloqueado";
		ObjetoJson extraFalha = ObjetoJson.builder()
				.put("origem", origem.paraJson())
				.put("destino", destino.paraJson())
				.put("efeitoRumor", EfeitoCarta.NAVIO_FANTASMA)
				.put("teste", teste.paraJson())
				.put("sucesso", false)
				.build();
		return new ResultadoAcao(detalheFalha, extraFalha, false);
	}

	private ResultadoAcao continuarMovimentoAposNavioFantasma(String jogadorId, PosicaoNavio origem,
			PosicaoNavio destino, boolean exigeTesteAporte, TestePericia testeNavioFantasma) {
		TestePericia testeAporte = null;
		String habilidadeAporte = "";
		if (exigeTesteAporte) {
			HabilidadeAtiva<EntrarQualquerPortoHabilidade> ativa = habilidadeEntrarQualquerPorto(jogadorId)
					.orElseThrow();
			HabilidadeCapitao habilidade = ativa.habilidade();
			Pericia pericia = ativa.estrategia().periciaAporte(habilidade);
			testeAporte = executarTestePericia(jogadorId, pericia, CONTEXTO_APORTAR);
			habilidadeAporte = habilidade.codigo();
			if (!testeAporte.sucesso()) {
				ReacaoTeste reacao = localizarReacaoTeste(jogadorId, testeAporte);
				if (reacao != null) {
					abrirDecisaoReacaoTeste(jogadorId, reacao,
							new ContinuacaoDecisao.ContinuacaoGloriaReacaoMovimento(jogadorId,
									reacao.carta().id(), reacao.gloria(), origem, destino, true, true,
									testeNavioFantasma, habilidadeAporte, testeAporte));
					ObjetoJson extra = ObjetoJson.builder()
							.put("origem", origem.paraJson())
							.put("destino", destino.paraJson())
							.put("aporte", true)
							.put("teste", testeAporte.paraJson())
							.put("habilidade", habilidadeAporte)
							.put("escolhaPendente", true)
							.put("reacaoGloria", reacao.gloria().efeitoCodigo())
							.build();
					return new ResultadoAcao("Aporte: oferta de reação à falha no teste de "
							+ nomePericiaTeste(testeAporte), extra, false);
				}
				return falharMovimentoAporte(jogadorId, origem, destino, habilidadeAporte, pericia,
						testeAporte);
			}
			String detalheSucesso = "Habilidade do capitão " + habilidade.codigo() + ": teste de "
					+ pericia + " aprovado para aportar em " + destino.portoId();
			registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalheSucesso);
			registrarMensagemPrivada(jogadorId, detalheSucesso);
		}
		return finalizarMovimento(jogadorId, origem, destino, testeNavioFantasma, testeAporte,
				habilidadeAporte);
	}

	private ResultadoAcao falharMovimentoAporte(String jogadorId, PosicaoNavio origem, PosicaoNavio destino,
			String habilidadeAporte, Pericia pericia, TestePericia teste) {
		turnoAtual.consumirAcao();
		turnoAtual.registrarFalhaAportar();
		String detalheFalha = "Habilidade do capitão " + habilidadeAporte + ": teste de "
				+ pericia + " falhou ao tentar aportar em " + destino.portoId() + " ("
				+ teste.sucessos() + " sucesso(s)); tentativa de Aportar encerrada neste turno";
		registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalheFalha);
		registrarMensagemPrivada(jogadorId, detalheFalha);
		ObjetoJson extraFalha = ObjetoJson.builder()
				.put("origem", origem.paraJson())
				.put("destino", destino.paraJson())
				.put("aporte", true)
				.put("sucesso", false)
				.put("teste", teste.paraJson())
				.put("habilidade", habilidadeAporte)
				.build();
		return new ResultadoAcao(detalheFalha, extraFalha, false);
	}

	private ResultadoAcao finalizarMovimento(String jogadorId, PosicaoNavio origem, PosicaoNavio destino,
			TestePericia testeNavioFantasma, TestePericia testeAporte, String habilidadeAporte) {
		int cargaDescartada = 0;
		if (origem.emPorto() && !destino.emPorto()) {
			cargaDescartada = descartarExcedenteDeCarga(jogadorId);
			if (acaoPortoAtual != null && acaoPortoAtual.pertenceA(jogadorId, origem.portoId())) {
				finalizarAcaoPortoAtual();
			}
		}
		frota.moverPara(jogadorId, destino);
		if (destino.emPorto()) {
			if (portaBloqueadaPorPraga(destino.portoId())
					&& jogadorImuneAEfeito(jogadorId, EfeitoCarta.PRAGA)) {
				String rotulo = rotuloEspecialistaImune(jogadorId, EfeitoCarta.PRAGA);
				String detalhePraga = "Praga: " + rotulo + " permitiu a entrada no porto "
						+ nomePorto(destino.portoId()) + " (imunidade)";
				registrarEventoPublico(jogadorId, "EVENTO", detalhePraga);
				registrarMensagemPrivada(jogadorId, detalhePraga);
			}
			revelarModificacaoDoPorto(destino.portoId());
		}
		if (!destino.emPorto()) {
			aplicarEntradaEmZonaMaritimaMissao(jogadorId, destino.zonaId());
		}
		TestePericia testeZonaBridgetown = null;
		boolean danoCascoBridgetown = false;
		if (destino.emPorto() && zonaOficial(ZONA_BRIDGETOWN)
				&& ZONA_BRIDGETOWN.equals(destino.zonaId()) && preparacao != null) {
			Navio navioMovimento = preparacao.navio(jogadorId);
			if (navioMovimento != null && (navioMovimento.tipo() == TipoNavio.FRAGATA
					|| navioMovimento.tipo() == TipoNavio.GALEAO
					|| navioMovimento.tipo() == TipoNavio.MAN_O_WAR)) {
				testeZonaBridgetown = executarTestePericia(jogadorId, Pericia.NAVEGACAO,
						"ZONA:" + ZONA_BRIDGETOWN);
				if (!testeZonaBridgetown.sucesso()) {
					aplicarDano(jogadorId, LocalImpacto.CASCO, 1);
					danoCascoBridgetown = true;
				}
			}
		}
		turnoAtual.consumirAcao();
		boolean decisaoSaidaPorto = abrirDecisaoSaidaPortoMissao(jogadorId, origem, destino);
		String detalhe = destino.emPorto()
				? "Zona " + destino.zonaId() + ", porto " + destino.portoId()
				: "Zona " + destino.zonaId() + ", no mar";
		if (cargaDescartada > 0) {
			detalhe += " (carga excedente descartada: " + cargaDescartada + ")";
		}
		if (danoCascoBridgetown) {
			detalhe += "; efeito de Bridgetown: casco danificado (+1)";
		}
		if (testeNavioFantasma != null) {
			detalhe += "; navio fantasma: Liderança SUCESSO";
		}
		ObjetoJson.Builder extraMovimento = ObjetoJson.builder()
				.put("origem", origem.paraJson())
				.put("destino", destino.paraJson())
				.put("cargaDescartada", BigDecimal.valueOf(cargaDescartada));
		if (testeNavioFantasma != null) {
			extraMovimento.put("efeitoRumor", EfeitoCarta.NAVIO_FANTASMA)
					.put("teste", testeNavioFantasma.paraJson())
					.put("sucesso", true);
		}
		if (testeZonaBridgetown != null) {
			extraMovimento.put("efeitoZona", ZONA_BRIDGETOWN)
					.put("testeZona", testeZonaBridgetown.paraJson())
					.put("danoCasco", danoCascoBridgetown);
		}
		if (testeAporte != null) {
			extraMovimento.put("aporte", true)
					.put("sucesso", true)
					.put("teste", testeAporte.paraJson())
					.put("habilidade", habilidadeAporte);
		}
		boolean movimentoInterrompido = decisaoSaidaPorto;
		if (decisaoSaidaPorto) {
			extraMovimento.put("escolhaPendente", true);
		}
		if (!destino.emPorto() && !decisaoSaidaPorto) {
			boolean abriuSuspensao = verificarRastreioNpcs(jogadorId, "ENTRADA_MAR");
			if (!abriuSuspensao) {
				Optional<JanelaSuspensao> suspensao = ganchos.aoEntrarNoMar(this, jogadorId, origem, destino);
				if (suspensao.isPresent()) {
					abrirSuspensaoDeGancho(suspensao.get(), AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
					abriuSuspensao = true;
				}
			}
			movimentoInterrompido = abriuSuspensao;
		}
		if (movimentoInterrompido) {
			extraMovimento.put("movimentoInterrompido", true);
		}
		return new ResultadoAcao(detalhe, extraMovimento.build(), false);
	}

	/**
	 * Calcula os destinos de movimento permitidos pelas regras atuais sem
	 * executar a ação. Em porto, o único candidato é voltar ao mar na mesma
	 * zona; no mar, considera zonas adjacentes e portos da própria zona.
	 * Candidatos que falham na validação são apenas omitidos.
	 */
	public synchronized List<PosicaoNavio> destinosMovimento(String jogadorId) {
		validarJogador(jogadorId);
		PosicaoNavio origem = frota.posicao(jogadorId);
		if (tabuleiro == null || origem == null) {
			return List.of();
		}
		List<PosicaoNavio> candidatos = new ArrayList<>();
		if (origem.emPorto()) {
			if (!origem.zonaId().isBlank()) {
				candidatos.add(PosicaoNavio.noMar(origem.zonaId()));
			}
		} else {
			ZonaMaritima zona = tabuleiro.zona(origem.zonaId());
			if (zona != null) {
				for (String adjacente : zona.adjacentes()) {
					candidatos.add(PosicaoNavio.noMar(adjacente));
				}
				for (Porto porto : tabuleiro.portos()) {
					if (origem.zonaId().equals(porto.zonaId())) {
						candidatos.add(PosicaoNavio.emPorto(origem.zonaId(), porto.id()));
					}
				}
			}
		}
		List<PosicaoNavio> permitidos = new ArrayList<>();
		for (PosicaoNavio destino : candidatos) {
			try {
				validarMovimento(jogadorId, origem, destino);
				permitidos.add(destino);
			} catch (RegraJogoException e) {
				// Restrições de movimento eliminam o candidato sem rejeitar um comando.
			}
		}
		return List.copyOf(permitidos);
	}

	private boolean validarMovimento(String jogadorId, PosicaoNavio origem, PosicaoNavio destino) {
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					"A partida não possui tabuleiro");
		}
		if (destino.zonaId().isBlank() || tabuleiro.zona(destino.zonaId()) == null) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					"Zona desconhecida no tabuleiro: " + destino.zonaId());
		}
		if (origem.emPorto()) {
			if (tabuleiro.porto(origem.portoId()) == null) {
				throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
						"Posição inicial pendente de confirmação do mapa; movimento indisponível");
			}
			if (destino.emPorto()) {
				throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
						"Saída de porto só pode ir para o mar da própria zona");
			}
			if (!destino.zonaId().equals(origem.zonaId())) {
				throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
						"Saída de porto só pode ir para o mar da própria zona " + origem.zonaId());
			}
			return false;
		}
		ZonaMaritima zonaOrigem = tabuleiro.zona(origem.zonaId());
		if (zonaOrigem == null) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					"Zona de origem desconhecida no tabuleiro: " + origem.zonaId());
		}
		if (destino.emPorto()) {
			if (turnoAtual != null && turnoAtual.falhaAportar()) {
				throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
						"Tentativa de Aportar já falhou neste turno");
			}
			Porto porto = tabuleiro.porto(destino.portoId());
			if (porto == null || !porto.zonaId().equals(origem.zonaId())) {
				throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
						"Porto " + destino.portoId() + " não pertence à zona atual " + origem.zonaId());
			}
			if (!destino.zonaId().equals(origem.zonaId())) {
				throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
						"Entrada em porto só é permitida na própria zona " + origem.zonaId());
			}
			if (portaBloqueadaPorPragaPara(jogadorId, porto.id())) {
				throw new RegraJogoException(RegraJogoException.PORTO_BLOQUEADO,
						"Entrada bloqueada no porto " + porto.nome() + ": efeito de Praga ativo");
			}
			boolean entradaSemprePermitida = portoEhDoEfeitoVisivel(jogadorId, EfeitoCarta.ABANDONADO, porto.id());
			boolean bloqueioRecompensa = !entradaSemprePermitida
					&& tabuleiro.recompensa(jogadorId, porto.nacao()) > 0 && !portoPermitido(jogadorId, porto);
			boolean bloqueioGuerra = !entradaSemprePermitida && guerraProibePorto(jogadorId, porto);
			if (bloqueioRecompensa || bloqueioGuerra) {
				if (habilidadeEntrarQualquerPorto(jogadorId).isPresent()) {
					return true;
				}
				throw new RegraJogoException(RegraJogoException.PORTO_PROIBIDO,
						"Entrada proibida no porto " + porto.nome() + " (" + porto.nacao() + "): "
								+ (bloqueioRecompensa ? "recompensa ativa" : "nação em guerra"));
			}
			return false;
		}
		if (zonaOrigem.id().equals(destino.zonaId())) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					"Destino no mar deve ser uma zona adjacente; a zona atual não é um movimento");
		}
		if (!zonaOrigem.adjacenteA(destino.zonaId())) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					"Zona " + destino.zonaId() + " não é adjacente à zona atual " + zonaOrigem.id());
		}
		return false;
	}

	private boolean portoPermitido(String jogadorId, Porto porto) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		if (capitao != null && porto.id().equals(capitao.portoOrigem())) {
			return true;
		}
		if (ehPortRoyal(porto)) {
			return true;
		}
		return ganchos.excecaoPortoProibido(this, jogadorId, porto);
	}

	private boolean guerraProibePorto(String jogadorId, Porto porto) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		if (capitao == null || porto.nacao() == null || porto.nacao() == Nacao.DESCONHECIDA) {
			return false;
		}
		Nacao nacionalidade = capitao.nacionalidade();
		return nacionalidade != null && nacionalidade != Nacao.DESCONHECIDA
				&& emGuerra(nacionalidade, porto.nacao());
	}

	private boolean portaBloqueadaPorPragaPara(String jogadorId, String portoId) {
		return portaBloqueadaPorPraga(portoId) && !jogadorImuneAEfeito(jogadorId, EfeitoCarta.PRAGA);
	}

	private boolean portaBloqueadaPorPraga(String portoId) {
		Porto porto = tabuleiro == null ? null : tabuleiro.porto(portoId);
		if (porto == null || porto.demanda() == null) {
			return false;
		}
		for (com.dsg.nexusmod.mermar.dominio.Evento evento : eventosVigentes()) {
			if (!EfeitoCarta.PRAGA.equals(evento.efeitoCodigo())) {
				continue;
			}
			List<Ficha> demandas = estadoEventos.demandasPraga(evento.id());
			if (demandas.isEmpty()) {
				continue;
			}
			if (demandas.stream().anyMatch(ficha -> ficha.id().equals(porto.demanda().id()))) {
				return true;
			}
			String mercadoriaPorto = preparacao == null ? ""
					: preparacao.catalogo().mercadoriaDaFicha(porto.demanda().id()).orElse("");
			if (!mercadoriaPorto.isEmpty()) {
				for (Ficha demanda : demandas) {
					String mercadoriaDemanda = preparacao.catalogo().mercadoriaDaFicha(demanda.id()).orElse("");
					if (mercadoriaPorto.equals(mercadoriaDemanda)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static boolean ehPortRoyal(Porto porto) {
		return porto != null && (contemPortRoyal(porto.id()) || contemPortRoyal(porto.nome()));
	}

	private static boolean contemPortRoyal(String texto) {
		if (texto == null) {
			return false;
		}
		String normalizado = texto.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
		return normalizado.contains("portroyal");
	}

	private int descartarExcedenteDeCarga(String jogadorId) {
		if (estadosPrivados.get(jogadorId) == null) {
			return 0;
		}
		List<Carga> antes = cargaDe(jogadorId);
		EstadoEmbarcacao.DescarteCarga descarte = estadoEmbarcacao(jogadorId)
				.descartarExcedenteDeCarga(capacidadeCargaDisponivel(jogadorId));
		if (descarte.descartados() == 0) {
			return 0;
		}
		salvarEstadoEmbarcacao(jogadorId, descarte.estado());
		notificarPerdaDeCargas(jogadorId, antes, cargaDe(jogadorId));
		return descarte.descartados();
	}

	private int capacidadeDeCarga(String jogadorId) {
		if (preparacao == null) {
			return Integer.MAX_VALUE;
		}
		Navio navio = preparacao.navio(jogadorId);
		if (navio == null) {
			return Integer.MAX_VALUE;
		}
		int capacidade = Math.max(0, navio.carga() - danoDe(jogadorId, LocalImpacto.CARGA));
		return capacidade + cargaAdicionalHabilidade(jogadorId);
	}

	private int capacidadeCargaDisponivel(String jogadorId) {
		int base = capacidadeDeCarga(jogadorId);
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia == null) {
			return base;
		}
		int ajustada = estrategia.capacidadeCargaMissao(new ContextoEfeitoPartida(this), jogadorId,
				missao, base);
		return Math.max(0, Math.min(base, ajustada));
	}

	private Optional<HabilidadeCapitao> habilidadeProvisoria(String jogadorId) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		if (capitao == null || capitao.habilidade() == null) {
			return Optional.empty();
		}
		HabilidadeCapitao habilidade = capitao.habilidade();
		return habilidade.efeitoProvisorioAplicavel() ? Optional.of(habilidade) : Optional.empty();
	}

	private Optional<HabilidadeCapitao> habilidadeProvisoria(String jogadorId, String codigo) {
		return habilidadeProvisoria(jogadorId)
				.filter(habilidade -> habilidade.codigo().equalsIgnoreCase(codigo));
	}

	private record HabilidadeAtiva<T extends EstrategiaHabilidadeCapitao>(HabilidadeCapitao habilidade,
			T estrategia) {
	}

	private <T extends EstrategiaHabilidadeCapitao> Optional<HabilidadeAtiva<T>> habilidadeAtiva(
			String jogadorId, Class<T> tipo) {
		return habilidadeProvisoria(jogadorId)
				.flatMap(habilidade -> RegistroHabilidadesCapitao.PADRAO
						.capacidade(habilidade.codigo(), tipo)
						.map(estrategia -> new HabilidadeAtiva<>(habilidade, estrategia)));
	}

	private Optional<HabilidadeAtiva<EntrarQualquerPortoHabilidade>> habilidadeEntrarQualquerPorto(
			String jogadorId) {
		return habilidadeAtiva(jogadorId, EntrarQualquerPortoHabilidade.class)
				.filter(ativa -> ativa.estrategia().ativa(ativa.habilidade()));
	}

	private int cargaAdicionalHabilidade(String jogadorId) {
		return habilidadeAtiva(jogadorId, CargaAdicionalHabilidade.class)
				.map(ativa -> ativa.estrategia().cargaAdicional(ativa.habilidade()))
				.orElse(0);
	}

	private int limiteMaoGloria(String jogadorId) {
		return habilidadeAtiva(jogadorId, LimiteMaoGloriaHabilidade.class)
				.map(ativa -> ativa.estrategia().limiteMao(ativa.habilidade(), LIMITE_MAO_GLORIA))
				.orElse(LIMITE_MAO_GLORIA);
	}

	private int limiteRumores(String jogadorId) {
		return habilidadeAtiva(jogadorId, LimiteRumoresHabilidade.class)
				.map(ativa -> ativa.estrategia().limiteRumores(ativa.habilidade()))
				.orElse(1);
	}

	private Optional<HabilidadeCapitao> habilidadeMudarLocalImpacto(String jogadorId) {
		return habilidadeAtiva(jogadorId, MudarLocalImpactoHabilidade.class)
				.map(HabilidadeAtiva::habilidade);
	}

	private Optional<HabilidadeCapitao> habilidadeEvitarImpactoCanhaoPirata(String jogadorId,
			String oponenteId) {
		return habilidadeAtiva(jogadorId, EvitarImpactoCanhaoPirataHabilidade.class)
				.filter(ativa -> ativa.estrategia().podeEvitar(contextoHabilidadeCapitao,
						ativa.habilidade(), oponenteId))
				.map(HabilidadeAtiva::habilidade);
	}

	private int usosHabilidadeCombate(String jogadorId, HabilidadeCapitao habilidade) {
		if (habilidade == null) {
			return 1;
		}
		return RegistroHabilidadesCapitao.PADRAO
				.capacidade(habilidade.codigo(), EfeitoCombateHabilidade.class)
				.map(estrategia -> estrategia.usosPorBatalha(habilidade))
				.orElseGet(() -> Math.max(1, habilidade.parametroInteiro("usos", 1)));
	}

	private List<Rumor> rumoresSecretos(String jogadorId) {
		return estadoRumores.rumoresSecretos(jogadorId);
	}

	private Rumor rumorSecretoPrincipal(String jogadorId) {
		return estadoRumores.rumorSecretoPrincipal(jogadorId);
	}

	private void adicionarRumorSecreto(String jogadorId, Rumor rumor) {
		estadoRumores.adicionarRumorSecreto(jogadorId, rumor);
	}

	private boolean removerRumorSecreto(String jogadorId, String rumorId) {
		return estadoRumores.removerRumorSecreto(jogadorId, rumorId);
	}

	private List<Rumor> removerTodosRumoresSecretos(String jogadorId) {
		return estadoRumores.removerTodosRumoresSecretos(jogadorId);
	}

	private Rumor selecionarRumorSecreto(String jogadorId, String rumorId) {
		List<Rumor> lista = rumoresSecretos(jogadorId);
		if (rumorId != null && !rumorId.isBlank()) {
			return lista.stream().filter(rumor -> rumor.id().equals(rumorId.trim())).findFirst().orElse(null);
		}
		return lista.size() == 1 ? lista.get(0) : null;
	}

	private boolean alvoEhPirata(String id) {
		if (id == null || id.isBlank()) {
			return false;
		}
		if (jogadores.contains(id)) {
			return ehPirata(id);
		}
		return npcPorId(id).map(npc -> npc.categoria() == CategoriaNpc.PIRATA).orElse(false);
	}

	private Nacao nacaoHabilidade(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return Nacao.valueOf(valor.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private Set<String> portosAdicionaisOuroEnterrado(String jogadorId) {
		return habilidadeAtiva(jogadorId, PortosOuroEnterradoHabilidade.class)
				.map(ativa -> ativa.estrategia().portosAdicionais(contextoHabilidadeCapitao,
						ativa.habilidade()))
				.orElse(Set.of());
	}

	private boolean podeEnterrarOuroNoPorto(String jogadorId, String portoAtual) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		if (capitao == null || portoAtual == null || portoAtual.isBlank()) {
			return false;
		}
		if (OuroEnterrado.podeEnterrar(portoAtual, capitao.portoOrigem())) {
			return true;
		}
		if (efeitosPersistentes.possuiAcumularOuroQualquerPorto(jogadorId)) {
			return true;
		}
		return portosAdicionaisOuroEnterrado(jogadorId).contains(portoAtual);
	}

	/**
	 * Motivo pelo qual o jogador não pode enterrar ouro agora, ou string vazia
	 * quando pode enterrar (porto de origem, portos adicionais, Acumular em
	 * qualquer porto, caixa de St. Maarten ou Cavernas Costeiras no mar).
	 */
	private synchronized String motivoEnterroOuroIndisponivel(String jogadorId) {
		validarJogador(jogadorId);
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao == null) {
			return "Posição do navio indisponível";
		}
		if (!posicao.emPorto()) {
			if (ZONA_CARTAGENA.equals(posicao.zonaId())
					&& possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.CAVERNAS_COSTEIRAS)) {
				return "";
			}
			return "Enterrar ouro exige estar atracado no porto de origem ou em portos liberados";
		}
		String portoId = posicao.portoId();
		if (!podeEnterrarOuroNoPorto(jogadorId, portoId) && !jogadorNaZona(jogadorId, ZONA_ST_MAARTEN)) {
			Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
			String origem = capitao == null ? "" : capitao.portoOrigem();
			return "Só no porto de origem (" + nomePorto(origem) + ") ou portos liberados por habilidade";
		}
		if (acaoPortoAtual != null && acaoPortoAtual.pertenceA(jogadorId, portoId)
				&& acaoPortoAtual.utilizada(AcaoPorto.ATIVIDADE_ENTERRAR_OURO)) {
			return "Enterrar ouro já foi usado nesta ação de porto";
		}
		if (turnoAtual != null && turnoAtual.acaoPortoUtilizada()
				&& (acaoPortoAtual == null || !acaoPortoAtual.pertenceA(jogadorId, portoId))) {
			return "Ação de porto já utilizada neste turno";
		}
		return "";
	}

	private boolean podeUsarOuroEnterradoNoPorto(String jogadorId, String portoAtual) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		if (capitao == null || portoAtual == null || portoAtual.isBlank()) {
			return false;
		}
		if (OuroEnterrado.podeUsarOuroEnterrado(portoAtual, capitao.portoOrigem())) {
			return true;
		}
		return portosAdicionaisOuroEnterrado(jogadorId).contains(portoAtual);
	}

	private void aplicarEfeitosIniciaisDeHabilidade() {
		if (preparacao == null || !preparacao.revelada()) {
			return;
		}
		for (String jogador : jogadores) {
			Capitao capitao = preparacao.capitao(jogador);
			if (capitao == null || capitao.habilidade() == null) {
				continue;
			}
			HabilidadeCapitao habilidade = capitao.habilidade();
			if (!habilidade.efeitoProvisorioAplicavel()) {
				continue;
			}
			String chave = jogador + ":" + capitao.id() + ":" + habilidade.codigo();
			if (!efeitosIniciaisHabilidadeAplicados.add(chave)) {
				continue;
			}
			RegistroHabilidadesCapitao.PADRAO
					.capacidade(habilidade.codigo(), EfeitoInicialHabilidade.class)
					.ifPresent(efeito -> efeito.aplicarInicial(contextoHabilidadeCapitao, jogador, habilidade));
		}
	}

	private List<TestePericia.Modificador> modificadorHabilidadeNavegacaoNaoPirata(String jogadorId) {
		return habilidadeAtiva(jogadorId, ModificadorTestePericiaHabilidade.class)
				.map(ativa -> ativa.estrategia().modificadores(ativa.habilidade()))
				.orElse(List.of());
	}

	private enum TipoAlvoRastreio {
		MERCADOR, JOGADOR, NPC
	}

	private record AlvoRastreio(TipoAlvoRastreio tipo, String identificador) {
	}

	private record ReacaoRastreio(Carta carta, Gloria gloria, EfeitoReacaoTeste estrategia) {
	}

	private record ReacaoTeste(Carta carta, Gloria gloria, EfeitoReacaoTeste estrategia) {
	}

	private record OfertaVenda(Carta carta, Gloria gloria, EfeitoVenda estrategia) {
	}

	private record BonusEspecialistaVenda(int valor, String rotulo, String tipo) {

		private static final BonusEspecialistaVenda NENHUM = new BonusEspecialistaVenda(0, "", "");
	}

	private record ReacaoEspecialistaRastreio(Especialista especialista,
			EfeitoReacaoTesteEspecialista estrategia) {
	}

	private record ReacaoAcaoPorto(Carta carta, Gloria gloria, String donoId,
			EfeitoReacaoAcaoPorto estrategia) {
	}

	private record FugaEncontro(Carta carta, Gloria gloria, EfeitoFugaEncontro estrategia) {
	}

	private record SubornoNpc(Carta carta, Gloria gloria, EfeitoSubornoNpc estrategia) {
	}

	private record OfertaSuborno(List<String> opcoes, Map<String, String> indisponiveis, String descricao) {
	}

	private record EleFoiPorAliNpc(Carta carta, Gloria gloria, EfeitoEvitarEncontroNpc estrategia) {
	}

	private record DadoConvertido(int indice, FaceDado original, FaceDado nova) {
	}

	private record ResolucaoAtaqueMercante(Map<LocalImpacto, Integer> impactos, int fuga, int ouroSaque,
			int manobrabilidade, List<String> locaisDestruidos, boolean mercadorEscapou, boolean sucesso) {
	}

	/** Fluxo do combate de tripulação em andamento, necessário para concluir após pausa de decisão. */
	private record FluxoTripulacao(Tipo tipo, String primeiroId, String segundoId,
			ContextoUso contextoAnterior) {

		enum Tipo {
			AVULSO, ENTRE_JOGADORES, ABORDAGEM
		}
	}

	private record MitigacaoGloria(Carta carta, Rolagem rolagem, int sucessos) {
	}

	private static final class AtaqueMercante {
		final long identidade;
		final String jogadorId;
		final String zonaId;
		final Ficha ficha;
		final Nacao nacionalidade;
		final List<Carta> cartas;
		final int recompensasNoEncontro;
		TestePericia teste;
		int sucessosRestantes;
		int falhasRestantes;
		final List<String> armasUtilizadas = new ArrayList<>();
		final List<String> operacoesCarga = new ArrayList<>();
		final Map<LocalImpacto, Integer> impactosCancelados = new EnumMap<>(LocalImpacto.class);
		int fugasCanceladas;
		boolean janelaGloriaIconesConcluida;
		boolean fugaGloriaAvaliada;
		boolean mitigacaoGloriaConcluida;
		boolean especialistaNavegacaoUsado;
		boolean especialistaImpactoDecidido;
		boolean especialistaImpactoUsado;
		final Set<String> mitigacoesGloriaAvaliadas = new HashSet<>();
		MitigacaoGloria mitigacaoGloria;
		ResolucaoAtaqueMercante resolucao;
		List<String> escolhaCargasMantidas;

		AtaqueMercante(long identidade, String jogadorId, String zonaId, Ficha ficha, Nacao nacionalidade,
				List<Carta> cartas, TestePericia teste, int sucessosRestantes, int falhasRestantes,
				int recompensasNoEncontro) {
			this.identidade = identidade;
			this.jogadorId = jogadorId;
			this.zonaId = zonaId;
			this.ficha = ficha;
			this.nacionalidade = nacionalidade;
			this.cartas = new ArrayList<>(cartas);
			this.teste = teste;
			this.sucessosRestantes = sucessosRestantes;
			this.falhasRestantes = falhasRestantes;
			this.recompensasNoEncontro = recompensasNoEncontro;
		}
	}

	private AlvoRastreio validarAlvoRastreio(String jogadorId, long sequencia, String alvo) {
		if (alvo == null || tabuleiro == null || preparacao == null) {
			return null;
		}
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Posição do navio indisponível para rastrear alvo");
		}
		String zonaAtual = posicao.zonaId();
		String maiusculo = alvo.toUpperCase(Locale.ROOT);
		if (maiusculo.startsWith("MERCADOR")) {
			String zonaAlvo = zonaAtual;
			int separador = alvo.indexOf('-');
			if (separador >= 0) {
				String sufixo = alvo.substring(separador + 1).trim();
				if (!sufixo.isEmpty()) {
					zonaAlvo = sufixo;
				}
			}
			if (!zonaAlvo.equalsIgnoreCase(zonaAtual)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
						"Ficha de mercador " + alvo + " não está na zona atual " + zonaAtual);
			}
			if (tabuleiro.mercadorDaZona(zonaAtual) == null) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
						"Não há ficha de mercador na zona " + zonaAtual);
			}
			return new AlvoRastreio(TipoAlvoRastreio.MERCADOR, zonaAtual);
		}
		if (jogadores.contains(alvo)) {
			if (jogadorId.equals(alvo)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
						"Não é possível rastrear o próprio navio");
			}
			if (efeitosPersistentes.possuiRetornoPortoOrigem(alvo)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
						"Jogador " + alvo + " está retornando ao porto de origem e não pode ser rastreado");
			}
			PosicaoNavio alvoPosicao = frota.posicao(alvo);
			if (alvoPosicao == null || alvoPosicao.emPorto() || !alvoPosicao.zonaId().equals(zonaAtual)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
						"Jogador " + alvo + " não está no mar da mesma zona " + zonaAtual);
			}
			return new AlvoRastreio(TipoAlvoRastreio.JOGADOR, alvo);
		}
		if (ganchos.alvoNpcNaZona(this, zonaAtual, alvo)) {
			return new AlvoRastreio(TipoAlvoRastreio.NPC, alvo);
		}
		Npc npcAlvo = estadoNpcs.porIdNaZona(alvo, zonaAtual).orElse(null);
		if (npcAlvo != null) {
			return new AlvoRastreio(TipoAlvoRastreio.NPC, npcAlvo.id());
		}
		Ficha fichaZona = tabuleiro.mercadorDaZona(zonaAtual);
		if (fichaZona != null && fichaZona.id().equals(alvo)) {
			return new AlvoRastreio(TipoAlvoRastreio.MERCADOR, zonaAtual);
		}
		throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
				"Alvo inválido ou ausente na zona " + zonaAtual + ": " + alvo);
	}

	private String chaveAlvoRastreio(String jogadorId, String alvo) {
		if (alvo == null || alvo.isBlank()) {
			return alvo;
		}
		String maiusculo = alvo.toUpperCase(Locale.ROOT);
		if (maiusculo.startsWith("MERCADOR")) {
			String zona = "";
			int separador = alvo.indexOf('-');
			if (separador >= 0) {
				zona = alvo.substring(separador + 1).trim();
			}
			if (zona.isEmpty() && frota.posicao(jogadorId) != null) {
				zona = frota.posicao(jogadorId).zonaId();
			}
			return "MERCADOR:" + zona;
		}
		if (jogadores.contains(alvo)) {
			return "JOGADOR:" + alvo;
		}
		if (maiusculo.startsWith("NPC")) {
			return "NPC:" + alvo;
		}
		return alvo;
	}

	private String detalheTesteRastreio(String alvo, TestePericia teste) {
		String detalhe = "Perícia RASTREAR: " + teste.quantidadeDados() + " dado(s), "
				+ teste.sucessos() + " sucesso(s), resultado " + (teste.sucesso() ? "SUCESSO" : "FALHA");
		if (alvo != null) {
			detalhe += "; alvo " + alvo;
		}
		return detalhe;
	}

	private ObjetoJson.Builder extraBaseRastreio(String alvo, AlvoRastreio alvoValidado, TestePericia teste) {
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("sucesso", teste.sucesso())
				.put("sucessos", BigDecimal.valueOf(teste.sucessos()))
				.put("somaNumerica", BigDecimal.valueOf(teste.somaNumerica()));
		if (alvo != null) {
			extraBuilder.put("alvo", alvo);
		}
		if (alvoValidado != null) {
			extraBuilder.put("tipoAlvo", alvoValidado.tipo().name());
		}
		return extraBuilder;
	}

	private ResultadoAcao executarRastreio(String jogadorId, long sequencia, ObjetoJson comando) {
		boolean investigarRumor = comando.getBoolean("investigarRumor").orElse(false)
				|| comando.getString("rumor").map(texto -> !texto.isBlank()).orElse(false);
		if (investigarRumor) {
			return executarInvestigacaoRumorNoMar(jogadorId, sequencia, comando);
		}
		PosicaoNavio posicaoRastreio = frota.posicao(jogadorId);
		if (posicaoRastreio == null || posicaoRastreio.emPorto()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Rastrear exige que o navio esteja no mar");
		}
		String alvo = comando.getString("alvo").map(String::trim).filter(texto -> !texto.isEmpty()).orElse(null);
		String chaveAlvo = chaveAlvoRastreio(jogadorId, alvo);
		if (alvo != null && (turnoAtual.alvoRastreado(alvo) || turnoAtual.alvoRastreado(chaveAlvo))) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_REPETIDO,
					"Alvo " + alvo + " já foi rastreado neste turno");
		}
		AlvoRastreio alvoValidado = validarAlvoRastreio(jogadorId, sequencia, alvo);
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		int valorPericia = capitao == null ? 0 : capitao.valor(Pericia.RASTREAR);
		List<TestePericia.Modificador> modificadores = ganchos.modificadoresTeste(this, jogadorId,
				Pericia.RASTREAR, ACAO_RASTREAR);
		String idTeste = "T" + (proximoTesteId++);
		TestePericia teste = TestePericia.executar(idTeste, jogadorId, Pericia.RASTREAR, valorPericia, modificadores,
				TestePericia.Criterio.SUCESSO, ACAO_RASTREAR, dado);
		testesPericia.add(teste);
		turnoAtual.consumirAcao();
		turnoAtual.registrarAlvoRastreado(alvo);
		turnoAtual.registrarAlvoRastreado(chaveAlvo);
		ReacaoEspecialistaRastreio reacaoEspecialista = localizarReacaoEspecialistaRastreio(jogadorId, teste, null);
		if (reacaoEspecialista != null) {
			abrirDecisaoEspecialistaReacaoRastreio(jogadorId, alvo, alvoValidado, teste, reacaoEspecialista);
			String detalhe = detalheTesteRastreio(alvo, teste);
			ObjetoJson extra = extraBaseRastreio(alvo, alvoValidado, teste)
					.put("escolhaPendente", true)
					.put("reacaoEspecialista", reacaoEspecialista.especialista().tipo().name())
					.put("nomeEspecialista", reacaoEspecialista.estrategia().rotuloReacao())
					.build();
			return new ResultadoAcao(detalhe, extra, false);
		}
		return continuarFluxoAposTesteRastreio(jogadorId, alvo, alvoValidado, teste);
	}

	private ResultadoAcao continuarFluxoAposTesteRastreio(String jogadorId, String alvo, AlvoRastreio alvoValidado,
			TestePericia teste) {
		if (!teste.sucesso() && !espiarDispensadoZona(jogadorId, alvoValidado)) {
			ReacaoRastreio reacao = localizarReacaoRastreio(jogadorId, teste);
			if (reacao != null) {
				abrirDecisaoGloriaReacaoRastreio(jogadorId, alvo, alvoValidado, teste, reacao);
				String detalhe = detalheTesteRastreio(alvo, teste);
				ObjetoJson extra = extraBaseRastreio(alvo, alvoValidado, teste)
						.put("escolhaPendente", true)
						.put("reacaoGloria", reacao.gloria().efeitoCodigo())
						.build();
				return new ResultadoAcao(detalhe, extra, false);
			}
		}
		return concluirRastreio(jogadorId, alvo, alvoValidado, teste);
	}

	private ResultadoAcao concluirRastreio(String jogadorId, String alvo, AlvoRastreio alvoValidado,
			TestePericia teste) {
		boolean espiarDispensado = espiarDispensadoZona(jogadorId, alvoValidado);
		boolean sucesso = teste.sucesso() || espiarDispensado;
		String detalhe = detalheTesteRastreio(alvo, teste);
		if (espiarDispensado) {
			detalhe += "; Espiar dispensado pela zona " + ZONA_CARTAGENA;
		}
		ObjetoJson.Builder extraBuilder = extraBaseRastreio(alvo, alvoValidado, teste);
		if (espiarDispensado) {
			extraBuilder.put("espiarDispensado", true).put("efeitoZona", ZONA_CARTAGENA)
					.put("sucesso", true);
		}
		if (!sucesso && alvoValidado != null && alvoValidado.tipo() == TipoAlvoRastreio.MERCADOR) {
			FeedbackEvento feedbackFalha = criarFeedbackFalhaRastreioMercador(jogadorId,
					alvoValidado.identificador(), alvo, teste);
			registrarFeedbackEvento(feedbackFalha);
			extraBuilder.put("feedbackRastreioId", feedbackFalha.id());
		}
		Missao missaoRastreio = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.RASTREAR_NO_MAR);
		EfeitoMissao estrategiaRastreio = registroMissao(missaoRastreio);
		Optional<EfeitoMissao.DesfechoRastreioPirata> desfechoRastreioPirata = Optional.empty();
		if (missaoRastreio != null) {
			PosicaoNavio posicaoAtual = frota.posicao(jogadorId);
			String zonaConclusao = missaoRastreio.metadado("conclusao-zona");
			if (posicaoAtual != null && !posicaoAtual.emPorto()
					&& posicaoAtual.zonaId().equals(zonaConclusao)) {
				if (sucesso) {
					int porSucesso = missaoRastreio.parametroInteiro("recompensa-por-sucesso", 0);
					int ouroMissao = porSucesso > 0 ? porSucesso * Math.max(0, teste.sucessos())
							: missaoRastreio.detalhes().recompensaOuro();
					ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missaoRastreio, jogadorId,
							ouroMissao);
					preencherConclusaoMissao(extraBuilder, missaoRastreio, resultado, jogadorId);
					if (estrategiaRastreio != null) {
						estrategiaRastreio.camposConclusaoMissao(extraBuilder, missaoRastreio);
					}
					detalhe += "; missão " + missaoRastreio.id() + " concluída";
				} else {
					boolean mantida = falharMissao(missaoRastreio, jogadorId,
							"Rastrear falhou na zona de conclusão " + zonaConclusao);
					extraBuilder.put("missao", missaoRastreio.id()).put("missaoFalhada", true)
							.put("missaoCarta", missaoRastreio.paraJson())
							.put("missaoRemovidaDoTabuleiro", !mantida)
							.put("missaoMantida", mantida);
					detalhe += "; missão " + missaoRastreio.id() + " fracassou";
				}
			} else if (estrategiaRastreio != null
					&& estrategiaRastreio.concluiRastreioPirata(new ContextoEfeitoPartida(this), jogadorId,
							missaoRastreio, sucesso,
							alvoValidado != null && alvoValidado.tipo() == TipoAlvoRastreio.JOGADOR,
							alvoValidado == null ? "" : alvoValidado.identificador())) {
				String alvoPirataId = alvoValidado == null ? "" : alvoValidado.identificador();
				ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missaoRastreio, jogadorId,
						missaoRastreio.detalhes().recompensaOuro());
				preencherConclusaoMissao(extraBuilder, missaoRastreio, resultado, jogadorId);
				estrategiaRastreio.camposConclusaoMissao(extraBuilder, missaoRastreio);
				detalhe += "; missão " + missaoRastreio.id() + " concluída";
				desfechoRastreioPirata = estrategiaRastreio.aoConcluirRastreioPirata(
						new ContextoEfeitoPartida(this), jogadorId, missaoRastreio, alvoPirataId,
						extraBuilder);
				if (desfechoRastreioPirata.isPresent()
						&& !desfechoRastreioPirata.get().detalhe().isBlank()) {
					detalhe += "; " + desfechoRastreioPirata.get().detalhe();
				}
			}
		}
		if (desfechoRastreioPirata.isPresent() && desfechoRastreioPirata.get().confronto()) {
			EfeitoMissao.DesfechoRastreioPirata confronto = desfechoRastreioPirata.get();
			estadoNpcs.registrarEncontro(new EncontroNpc(confronto.jogadorEncontradoId(), confronto.npcId(), 1,
					CONTEXTO_ENCONTRO_RASTREIO_MISSAO));
			processarProximosEncontrosNpc();
			return new ResultadoAcao(detalhe, extraBuilder.build(), false);
		}
		if (sucesso && alvoValidado != null && alvoValidado.tipo() == TipoAlvoRastreio.MERCADOR) {
			return iniciarEncontroMercador(jogadorId, alvoValidado, teste, detalhe, extraBuilder);
		}
		if (sucesso && alvoValidado != null && alvoValidado.tipo() == TipoAlvoRastreio.JOGADOR
				&& (combateNaval() == null || combateNaval().encerrado())) {
			FugaEncontro fuga = localizarFugaEncontro(alvoValidado.identificador());
			if (fuga != null) {
				abrirDecisaoGloriaFugaRastreio(jogadorId, alvo, alvoValidado, teste, fuga);
				extraBuilder.put("escolhaPendente", true)
						.put("fugaGloria", fuga.gloria().efeitoCodigo())
						.put("cartaFuga", fuga.carta().id());
				return new ResultadoAcao(detalhe, extraBuilder.build(), false);
			}
		}
		if (sucesso && alvoValidado != null && alvoValidado.tipo() == TipoAlvoRastreio.NPC
				&& (combateNaval() == null || combateNaval().encerrado())) {
			SubornoNpc suborno = localizarSubornoNpc(jogadorId);
			if (suborno != null) {
				abrirDecisaoGloriaSubornoRastreio(jogadorId, alvoValidado, teste, suborno);
				extraBuilder.put("escolhaPendente", true)
						.put("subornoGloria", suborno.gloria().efeitoCodigo())
						.put("cartaSuborno", suborno.carta().id());
				return new ResultadoAcao(detalhe, extraBuilder.build(), false);
			}
			EleFoiPorAliNpc eleFoi = localizarEleFoiPorAliNpc(jogadorId);
			if (eleFoi != null && abrirDecisaoEleFoiPorAliRastreio(jogadorId, alvoValidado, teste, eleFoi)) {
				extraBuilder.put("escolhaPendente", true)
						.put("eleFoiPorAliGloria", eleFoi.gloria().efeitoCodigo())
						.put("cartaEleFoiPorAli", eleFoi.carta().id());
				return new ResultadoAcao(detalhe, extraBuilder.build(), false);
			}
		}
		ObjetoJson extra = extraBuilder.build();
		if (sucesso) {
			iniciarEncontroRastreio(jogadorId, alvoValidado, teste);
		}
		return new ResultadoAcao(detalhe, extra, false);
	}

	private void iniciarEncontroRastreio(String jogadorId, AlvoRastreio alvoValidado, TestePericia teste) {
		Optional<JanelaSuspensao> suspensao = alvoValidado != null
				&& (alvoValidado.tipo() == TipoAlvoRastreio.JOGADOR || alvoValidado.tipo() == TipoAlvoRastreio.NPC)
						? ganchos.aoRastrearAlvo(this, jogadorId, teste, alvoValidado.identificador(),
								alvoValidado.tipo() == TipoAlvoRastreio.NPC)
						: ganchos.aoRastrear(this, jogadorId, teste);
		if (suspensao.isPresent()) {
			abrirSuspensaoDeGancho(suspensao.get(), AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		} else if ((combateNaval() == null || combateNaval().encerrado()) && alvoValidado != null
				&& (alvoValidado.tipo() == TipoAlvoRastreio.JOGADOR
						|| alvoValidado.tipo() == TipoAlvoRastreio.NPC)) {
			abrirCombateInterno(jogadorId, alvoValidado.identificador(), this::avancarTurnoSeSemAcoes);
		}
	}

	private FugaEncontro localizarFugaEncontro(String jogadorId) {
		if (preparacao == null || jogadorId == null || !jogadores.contains(jogadorId)) {
			return null;
		}
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		if (mao.size() > limiteMaoGloria(jogadorId)) {
			return null;
		}
		for (Carta carta : mao) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoFugaEncontro> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoFugaEncontro.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			return new FugaEncontro(carta, gloria, capacidade.get());
		}
		return null;
	}

	private void abrirDecisaoGloriaFugaRastreio(String rastreadorId, String alvo, AlvoRastreio alvoValidado,
			TestePericia teste, FugaEncontro fuga) {
		String jogadorEncontrado = alvoValidado.identificador();
		String idDecisao = DECISAO_GLORIA_FUGA_ENCONTRO + (proximoIdDecisao++);
		List<String> opcoes = List.of(OPCAO_NAO_USAR, fuga.carta().id());
		String descricao = fuga.estrategia().descricaoOferta(fuga.gloria(), rastreadorId, false);
		abrirDecisaoTipada(idDecisao, jogadorEncontrado, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaFugaRastreio(jogadorEncontrado, rastreadorId,
						fuga.carta().id(), fuga.gloria(), alvo,
						alvoValidado == null ? null : alvoValidado.tipo().name(),
						alvoValidado == null ? null : alvoValidado.identificador(), teste),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private SubornoNpc localizarSubornoNpc(String jogadorId) {
		if (preparacao == null || jogadorId == null || !jogadores.contains(jogadorId)) {
			return null;
		}
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		if (mao.size() > limiteMaoGloria(jogadorId)) {
			return null;
		}
		for (Carta carta : mao) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoSubornoNpc> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoSubornoNpc.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			return new SubornoNpc(carta, gloria, capacidade.get());
		}
		return null;
	}

	private OfertaSuborno montarOfertaSuborno(SubornoNpc suborno, String jogadorId, String npcId) {
		String motivo = suborno.estrategia().motivoIndisponivel(new ContextoEfeitoPartida(this),
				jogadorId, suborno.gloria());
		List<String> opcoes = new ArrayList<>();
		opcoes.add(OPCAO_NAO_USAR);
		Map<String, String> indisponiveis = new LinkedHashMap<>();
		if (motivo == null || motivo.isBlank()) {
			opcoes.add(suborno.carta().id());
		} else {
			String opcaoIndisponivel = EfeitoSubornoNpc.opcaoIndisponivel(suborno.carta().id());
			opcoes.add(opcaoIndisponivel);
			indisponiveis.put(opcaoIndisponivel, motivo);
		}
		String descricao = suborno.estrategia().descricaoOferta(suborno.gloria(), npcId, motivo);
		return new OfertaSuborno(List.copyOf(opcoes), Collections.unmodifiableMap(indisponiveis),
				descricao);
	}

	private void abrirDecisaoGloriaSubornoRastreio(String jogadorId, AlvoRastreio alvoValidado,
			TestePericia teste, SubornoNpc suborno) {
		OfertaSuborno oferta = montarOfertaSuborno(suborno, jogadorId, alvoValidado.identificador());
		String idDecisao = DECISAO_GLORIA_SUBORNO + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, oferta.descricao(), oferta.opcoes(), List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaSubornoRastreio(jogadorId,
						alvoValidado.tipo().name(), alvoValidado.identificador(), teste,
						suborno.carta().id(), suborno.gloria()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM, oferta.indisponiveis());
	}

	private EleFoiPorAliNpc localizarEleFoiPorAliNpc(String jogadorId) {
		if (preparacao == null || jogadorId == null || !jogadores.contains(jogadorId)) {
			return null;
		}
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		if (mao.size() > limiteMaoGloria(jogadorId)) {
			return null;
		}
		for (Carta carta : mao) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoEvitarEncontroNpc> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoEvitarEncontroNpc.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			return new EleFoiPorAliNpc(carta, gloria, capacidade.get());
		}
		return null;
	}

	private List<String> opcoesEleFoiPorAli(String cartaId, EfeitoEvitarEncontroNpc.Alvo alvo) {
		List<String> opcoes = new ArrayList<>();
		opcoes.add(OPCAO_NAO_USAR);
		opcoes.add(EfeitoEvitarEncontroNpc.opcaoEvitar(cartaId));
		for (String destino : alvo.destinos()) {
			opcoes.add(EfeitoEvitarEncontroNpc.opcaoMover(cartaId, destino));
		}
		return List.copyOf(opcoes);
	}

	private boolean abrirDecisaoEleFoiPorAliEncontroNpc(String jogadorId, String npcId, int ordem,
			EleFoiPorAliNpc eleFoi) {
		Optional<EfeitoEvitarEncontroNpc.Alvo> alvo = eleFoi.estrategia().alvo(new ContextoEfeitoPartida(this),
				jogadorId, eleFoi.gloria(), npcId);
		if (alvo.isEmpty()) {
			return false;
		}
		String idDecisao = DECISAO_GLORIA_ELE_FOI_POR_ALI + (proximoIdDecisao++);
		String descricao = eleFoi.estrategia().descricaoOferta(eleFoi.gloria(), alvo.get());
		abrirDecisaoTipada(idDecisao, jogadorId, descricao,
				opcoesEleFoiPorAli(eleFoi.carta().id(), alvo.get()), List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaEleFoiPorAliNpc(jogadorId, npcId, ordem,
						eleFoi.carta().id(), eleFoi.gloria()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
		return true;
	}

	private boolean abrirDecisaoEleFoiPorAliRastreio(String jogadorId, AlvoRastreio alvoValidado,
			TestePericia teste, EleFoiPorAliNpc eleFoi) {
		String npcId = alvoValidado.identificador();
		Optional<EfeitoEvitarEncontroNpc.Alvo> alvo = eleFoi.estrategia().alvo(new ContextoEfeitoPartida(this),
				jogadorId, eleFoi.gloria(), npcId);
		if (alvo.isEmpty()) {
			return false;
		}
		String idDecisao = DECISAO_GLORIA_ELE_FOI_POR_ALI + (proximoIdDecisao++);
		String descricao = eleFoi.estrategia().descricaoOferta(eleFoi.gloria(), alvo.get());
		abrirDecisaoTipada(idDecisao, jogadorId, descricao,
				opcoesEleFoiPorAli(eleFoi.carta().id(), alvo.get()), List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaEleFoiPorAliRastreio(jogadorId,
						alvoValidado.tipo().name(), npcId, teste, eleFoi.carta().id(), eleFoi.gloria()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
		return true;
	}

	private boolean espiarDispensadoZona(String jogadorId, AlvoRastreio alvo) {
		return jogadorNaZona(jogadorId, ZONA_CARTAGENA) && alvo != null
				&& alvo.tipo() == TipoAlvoRastreio.MERCADOR && tabuleiro != null
				&& tabuleiro.nacaoDaZona(ZONA_CARTAGENA) == Nacao.ESPANHA;
	}

	private ResultadoAcao iniciarEncontroMercador(String jogadorId, AlvoRastreio alvo, TestePericia teste,
			String detalheBase, ObjetoJson.Builder extraBuilder) {
		String zonaId = alvo.identificador();
		Nacao nacaoZona = tabuleiro == null ? Nacao.DESCONHECIDA : tabuleiro.nacaoDaZona(zonaId);
		Ficha ficha = tabuleiro == null ? null : tabuleiro.removerMercador(zonaId);
		if (ficha == null) {
			throw new RegraJogoException(RegraJogoException.ALVO_INVALIDO,
					"Não há ficha de mercador para revelar na zona " + zonaId);
		}
		Optional<Nacao> nacionalidadeRevelada = FichaMercador.nacionalidadeRevelada(ficha, nacaoZona);
		boolean nacionalidadeProvisoria = false;
		if (nacionalidadeRevelada.isEmpty()) {
			nacionalidadeRevelada = nacaoZona != null && nacaoZona != Nacao.DESCONHECIDA
					? Optional.of(nacaoZona)
					: Optional.of(FichaMercador.nacionalidadeProvisoria(ficha));
			nacionalidadeProvisoria = true;
		}
		extraBuilder.put("mercador", ObjetoJson.builder()
				.put("id", ficha.id())
				.put("tipo", ficha.tipo().name())
				.put("nacionalidade", nacionalidadeRevelada.map(Enum::name).orElse(Nacao.DESCONHECIDA.name()))
				.put("placeholder", ficha.placeholder() || !ficha.nacionalidadeConhecida())
				.put("provisoriaAplicavel", true)
				.put("zona", zonaId)
				.put("naTrilha", true)
				.build());
		extraBuilder.put("fichaNaTrilha", true);
		if (nacionalidadeProvisoria) {
			extraBuilder.put("nacionalidadeProvisoria", true);
		}
		List<Nacao> opcoesNacionalidade = new ArrayList<>();
		opcoesNacionalidade.add(nacionalidadeRevelada.get());
		if (ficha.nacionalidadeConhecida() && nacaoZona != null && nacaoZona != Nacao.DESCONHECIDA
				&& !opcoesNacionalidade.contains(nacaoZona)) {
			opcoesNacionalidade.add(nacaoZona);
		}
		tabuleiro.definirNacionalidadeMercadorNaTrilha(ficha.id(), nacionalidadeRevelada.get());
		String detalhe = detalheBase + "; mercador encontrado em " + zonaId + " ("
				+ nacionalidadeRevelada.get().name() + "); ficha segue para a trilha";
		if (opcoesNacionalidade.size() > 1) {
			String idDecisao = "MERCANTE_NACIONALIDADE_" + (proximoIdDecisao++);
			List<String> opcoes = opcoesNacionalidade.stream().map(Enum::name).toList();
			extraBuilder.put("escolhaPendente", true).put("escolhaNacionalidade", true)
					.putStrings("opcoes", opcoes);
			abrirDecisaoTipada(idDecisao, jogadorId,
					"Escolher entre a nacionalidade da ficha e a da zona para o mercador em " + zonaId,
					opcoes, List.of(),
					new ContinuacaoDecisao.ContinuacaoMercanteNacionalidade(jogadorId, zonaId, ficha, teste),
					ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			return new ResultadoAcao(detalhe, extraBuilder.build(), false);
		}
		Nacao nacionalidade = opcoesNacionalidade.get(0);
		extraBuilder.put("escolhaPendente", true)
				.put("nacionalidade", nacionalidade.name());
		abrirDecisaoAtaqueMercante(jogadorId, zonaId, ficha, nacionalidade, teste);
		return new ResultadoAcao(detalhe, extraBuilder.build(), false);
	}

	private void abrirDecisaoAtaqueMercante(String jogadorId, String zonaId, Ficha ficha, Nacao nacionalidade,
			TestePericia teste) {
		String idDecisao = "MERCANTE_ATAQUE_" + (proximoIdDecisao++);
		List<String> opcoes = List.of(OPCAO_ATACAR_MERCANTE, OPCAO_DEIXAR_PARTIR_MERCANTE);
		abrirDecisaoTipada(idDecisao, jogadorId,
				"Mercador " + ficha.id() + " (" + nacionalidade.name() + ") em " + zonaId
						+ ": atacar ou deixar partir?",
				opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoMercanteAtaque(jogadorId, zonaId, ficha, nacionalidade),
				new ValidadorDecisao.ValidadorMercanteAtaquePossivel(jogadorId),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private void validarAtaqueMercantePossivel(String jogadorId) {
		if (possuiLocalDestruido(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.LOCAL_DESTRUIDO,
					"Ataque mercante bloqueado: navio atacante possui local de impacto destruído");
		}
		if (preparacao == null) {
			throw new RegraJogoException(RegraJogoException.ATAQUE_MERCANTE_INVALIDO,
					"Ataque mercante exige preparação com cartas de carga");
		}
		List<Carta> proximas = preparacao.espiarCartasCarga(3);
		if (proximas.size() < 3) {
			throw new RegraJogoException(RegraJogoException.CONTEUDO_INSUFICIENTE,
					"Cartas de carga insuficientes para revelar as três cartas do ataque mercante");
		}
		for (Carta carta : proximas) {
			exigirCartaCargaAtaqueConfirmada(carta);
		}
	}

	private void exigirCartaCargaAtaqueConfirmada(Carta carta) {
		if (carta == null || !carta.possuiDadosCargaProvisorios()) {
			String idCarta = carta == null ? "?" : carta.id();
			throw new RegraJogoException(RegraJogoException.EFEITO_PLACEHOLDER,
					"Carta de carga " + idCarta + " sem dados estruturados de saque, fuga ou impacto");
		}
	}

	private boolean possuiLocalDestruido(String jogadorId) {
		for (LocalImpacto local : LocalImpacto.values()) {
			if (localDestruido(jogadorId, local)) {
				return true;
			}
		}
		return false;
	}

	private boolean localDestruido(String jogadorId, LocalImpacto local) {
		if (preparacao == null) {
			return false;
		}
		Navio navio = preparacao.navio(jogadorId);
		int valorLocal = navio == null ? 0 : navio.valorInicial(local);
		if (valorLocal <= 0) {
			return false;
		}
		if (local == LocalImpacto.TRIPULACAO) {
			return tripulacaoAtualDe(jogadorId) <= 0;
		}
		return danoDe(jogadorId, local) >= valorLocal;
	}

	private void iniciarAtaqueMercante(String jogadorId, String zonaId, Ficha ficha, Nacao nacionalidade) {
		validarAtaqueMercantePossivel(jogadorId);
		List<Carta> cartas = new ArrayList<>(3);
		for (int i = 0; i < 3; i++) {
			Optional<Carta> carta = preparacao.comprarCartaCarga();
			if (carta.isEmpty()) {
				for (Carta devolvida : cartas) {
					preparacao.devolverCartaEmbaralhada(TipoCarta.CARGA, devolvida);
				}
				throw new RegraJogoException(RegraJogoException.CONTEUDO_INSUFICIENTE,
						"Cartas de carga insuficientes para o ataque mercante");
			}
			cartas.add(carta.get());
		}
		try {
			for (Carta carta : cartas) {
				exigirCartaCargaAtaqueConfirmada(carta);
			}
		} catch (RegraJogoException e) {
			for (Carta devolvida : cartas) {
				preparacao.devolverCartaEmbaralhada(TipoCarta.CARGA, devolvida);
			}
			throw e;
		}
		if (zonaOficial(ZONA_HAVANA) && ZONA_HAVANA.equals(zonaId) && nacionalidade == Nacao.ESPANHA) {
			Optional<Carta> quarta = preparacao.comprarCartaCarga();
			if (quarta.isPresent()) {
				Carta extra = quarta.get();
				boolean temImpacto = false;
				for (LocalImpacto local : LocalImpacto.values()) {
					if (extra.detalhes().impacto(local) > 0) {
						temImpacto = true;
					}
				}
				if (temImpacto && extra.possuiDadosCargaProvisorios()) {
					cartas.add(extra);
				} else {
					preparacao.devolverCartaEmbaralhada(TipoCarta.CARGA, extra);
				}
			}
		}
		Missao missaoAtaque = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.ATAQUE_MERCANTE);
		EfeitoMissao estrategiaAtaque = registroMissao(missaoAtaque);
		boolean excecaoDataProibida = estrategiaAtaque != null
				&& estrategiaAtaque.suspendeRecompensaAcaoAtaqueMercante(new ContextoEfeitoPartida(this),
						jogadorId, missaoAtaque);
		int recompensasNoEncontro = totalRecompensasDe(jogadorId);
		int nivelRecompensa = excecaoDataProibida ? 0
				: adicionarRecompensa(jogadorId, nacionalidade, 1, "ATAQUE_MERCANTE");
		TestePericia teste = executarTestePericiaCriterio(jogadorId, Pericia.NAVEGACAO,
				CONTEXTO_ATAQUE_MERCANTE, TestePericia.Criterio.QUANTIDADE_SUCESSOS);
		int sucessos = teste.sucessos();
		int falhas = Math.max(0, teste.quantidadeDados() - teste.sucessos());
		AtaqueMercante ataque = new AtaqueMercante(proximoIdAtaqueMercante++, jogadorId, zonaId, ficha,
				nacionalidade, cartas, teste, sucessos, falhas, recompensasNoEncontro);
		ataqueMercante = ataque;
		relatoriosAtaqueMercante.remove(jogadorId);
		registrarEventoPublico(jogadorId, "ATAQUE_MERCANTE",
				"Ataque mercante em " + zonaId + " (" + nacionalidade.name() + "); ficha " + ficha.id()
						+ " na trilha; " + (excecaoDataProibida
								? "recompensa da ação suspensa pela missão " + missaoAtaque.id()
								: "recompensa " + nacionalidade.name() + " nível " + nivelRecompensa));
		abrirJanelaGloriaNavegacaoMercante(ataque);
	}

	private void abrirJanelaGloriaNavegacaoMercante(AtaqueMercante ataque) {
		if (ataque != ataqueMercante) {
			return;
		}
		List<String> cartas = cartasGloriaRerrolarNavegacao(ataque.jogadorId, ContextoUso.ATAQUE_MERCANTE);
		boolean especialista = !ataque.especialistaNavegacaoUsado
				&& possuiEspecialistaRerrolarNavegacao(ataque.jogadorId, ContextoUso.ATAQUE_MERCANTE);
		if ((cartas.isEmpty() && !especialista) || ataque.teste.quantidadeDados() == 0) {
			continuarConversaoArmasAtaqueMercante(ataque);
			return;
		}
		List<String> opcoes = new ArrayList<>(cartas);
		if (especialista) {
			opcoes.add(OPCAO_ESPECIALISTA_NAVEGACAO);
		}
		opcoes.add(OPCAO_NAO_USAR);
		List<Integer> indices = java.util.stream.IntStream.range(0, ataque.teste.quantidadeDados())
				.boxed().toList();
		String id = "MERCANTE_GLORIA_NAVEGACAO_" + (proximoIdDecisao++);
		abrirDecisaoTipada(id, ataque.jogadorId,
				"Usar Rerrolar navegação? Selecione os dados a repetir (nenhum selecionado = todos).",
				opcoes, indices,
				new ContinuacaoDecisao.ContinuacaoMercanteGloriaNavegacao(ataque.jogadorId, ataque.identidade,
						indices),
				new ValidadorDecisao.ValidadorMercanteGloriaNavegacao(ataque.jogadorId, opcoes),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private List<String> cartasGloriaRerrolarNavegacao(String jogadorId, ContextoUso contexto) {
		if (preparacao == null) {
			return List.of();
		}
		if (preparacao.cartasGloria(jogadorId).size() > limiteMaoGloria(jogadorId)) {
			return List.of();
		}
		return preparacao.cartasGloria(jogadorId).stream()
				.filter(carta -> {
					Gloria gloria = new Gloria(carta);
					return RegistroEfeitos.PADRAO.gloria()
							.obter(gloria.efeitoCodigo(), EfeitoCombate.class)
							.map(capacidade -> capacidade.podeRerrolarEm(contexto))
							.orElse(false)
							&& gloria.efeitoProvisorioAplicavel()
							&& gloria.podeSerUsadaEm(contexto);
				})
				.map(Carta::id).toList();
	}

	/**
	 * Indica se o jogador possui um especialista com capacidade de rerrolar dados
	 * de Navegação no contexto informado (ex.: Mestre em velejar).
	 */
	private boolean possuiEspecialistaRerrolarNavegacao(String jogadorId, ContextoUso contexto) {
		if (preparacao == null) {
			return false;
		}
		for (Especialista especialista : especialistasDe(jogadorId)) {
			if (!especialista.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoCombateEspecialista> capacidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), EfeitoCombateEspecialista.class);
			if (capacidade.isPresent() && capacidade.get().podeRerrolarEm(contexto)) {
				return true;
			}
		}
		return false;
	}

	private boolean podeRerrolarNavegacaoEspecialistaCombate(String jogadorId) {
		return !estadoCombateNaval.especialistasNavegacaoUsados().contains(jogadorId)
				&& possuiEspecialistaRerrolarNavegacao(jogadorId, ContextoUso.COMBATE_NAVAL);
	}

	/**
	 * Indica se o jogador possui um especialista com capacidade de repetir 1 dado
	 * próprio de Liderança no combate de tripulação (ex.: Mestre das armas).
	 */
	private boolean possuiEspecialistaRerrolarLideranca(String jogadorId) {
		if (jogadorId == null || !jogadores.contains(jogadorId) || preparacao == null) {
			return false;
		}
		for (Especialista especialista : especialistasDe(jogadorId)) {
			if (!especialista.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoCombateTripulacaoEspecialista> capacidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), EfeitoCombateTripulacaoEspecialista.class);
			if (capacidade.isPresent()
					&& capacidade.get().podeRerrolarEm(ContextoUso.COMBATE_TRIPULACAO)) {
				return true;
			}
		}
		return false;
	}

	/** Rótulo do especialista de repetição de Liderança do jogador. */
	private String rotuloEspecialistaRerrolarLideranca(String jogadorId) {
		if (jogadorId == null || !jogadores.contains(jogadorId) || preparacao == null) {
			return "Especialista";
		}
		for (Especialista especialista : especialistasDe(jogadorId)) {
			if (!especialista.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoCombateTripulacaoEspecialista> capacidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), EfeitoCombateTripulacaoEspecialista.class);
			if (capacidade.isPresent()
					&& capacidade.get().podeRerrolarEm(ContextoUso.COMBATE_TRIPULACAO)) {
				return capacidade.get().rotuloRerrolagem();
			}
		}
		return "Especialista";
	}

	/**
	 * Consome (uma vez por combate de tripulação) a mitigação de 1 impacto na
	 * tripulação do participante, quando possui especialista com capacidade para
	 * {@code TRIPULACAO} no contexto {@code COMBATE_TRIPULACAO}.
	 */
	private boolean consumirMitigacaoImpactoTripulacao(String participanteId) {
		if (participanteId == null || !jogadores.contains(participanteId) || preparacao == null) {
			return false;
		}
		if (estadoCombateTripulacao.especialistaImpactoUsado(participanteId)) {
			return false;
		}
		Optional<EfeitoMitigacaoImpactoEspecialista> capacidade = mitigacaoImpactoEspecialistaDe(
				participanteId, LocalImpacto.TRIPULACAO, ContextoUso.COMBATE_TRIPULACAO);
		if (capacidade.isEmpty()) {
			return false;
		}
		estadoCombateTripulacao.marcarEspecialistaImpactoUsado(participanteId);
		String nome = capacidade.get().rotuloMitigacaoImpacto();
		String detalhe = nome + ": 1 impacto na tripulação cancelado no combate de tripulação "
				+ "(1 uso por batalha)";
		registrarEventoCombate(participanteId, "COMBATE_ESPECIALISTA", detalhe);
		registrarMensagemPrivada(participanteId, detalhe);
		return true;
	}

	/**
	 * Localiza a capacidade de cancelamento de impacto de especialista do jogador
	 * para o local e contexto informados (ex.: Mestre atirador em {@code CANHOES}).
	 */
	private Optional<EfeitoMitigacaoImpactoEspecialista> mitigacaoImpactoEspecialistaDe(String jogadorId,
			LocalImpacto local, ContextoUso contexto) {
		if (jogadorId == null || local == null || preparacao == null) {
			return Optional.empty();
		}
		for (Especialista especialista : especialistasDe(jogadorId)) {
			if (!especialista.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoMitigacaoImpactoEspecialista> capacidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), EfeitoMitigacaoImpactoEspecialista.class);
			if (capacidade.isPresent() && capacidade.get().podeMitigarImpactoEm(local, contexto)) {
				return capacidade;
			}
		}
		return Optional.empty();
	}

	/**
	 * Localiza a capacidade de repetição de localização de impacto do jogador
	 * (ex.: Capitão atirador) considerando o contexto e se o acerto foi por Puas.
	 */
	private Optional<EfeitoLocalImpactoEspecialista> repeticaoLocalImpactoEspecialistaDe(String jogadorId,
			boolean origemPuas) {
		if (jogadorId == null || preparacao == null) {
			return Optional.empty();
		}
		for (Especialista especialista : especialistasDe(jogadorId)) {
			if (!especialista.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoLocalImpactoEspecialista> capacidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), EfeitoLocalImpactoEspecialista.class);
			if (capacidade.isPresent()
					&& capacidade.get().podeRepetirLocalImpactoEm(ContextoUso.COMBATE_NAVAL)
					&& (!origemPuas || capacidade.get().aceitaPuas())) {
				return capacidade;
			}
		}
		return Optional.empty();
	}

	private static String descreverRolagemLocal(LocalizacaoDano.RolagemLocal rolagem) {
		if (rolagem == null) {
			return "";
		}
		return rolagem.escolhaDoAlvo() ? "Caveira (escolha do alvo)" : rotuloLocalImpacto(rolagem.local());
	}

	/** Texto das imunidades de efeito declaradas pelos especialistas do jogador. */
	private String nomesImunidadesEspecialista(String jogadorId) {
		List<String> nomes = new ArrayList<>();
		for (Especialista especialista : especialistasDe(jogadorId)) {
			Optional<ImunidadeEfeitoEspecialista> imunidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ImunidadeEfeitoEspecialista.class);
			if (imunidade.isPresent()) {
				for (String codigo : imunidade.get().efeitosImunizados()) {
					String nome = nomeEfeitoImunizado(codigo);
					if (!nomes.contains(nome)) {
						nomes.add(nome);
					}
				}
			}
			if (RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ImunidadeGloriaCargaOuroEspecialista.class)
					.isPresent()) {
				for (String codigo : RegistroEfeitos.PADRAO.gloria().codigos()) {
					if (!ImunidadeGloriaCargaOuroEspecialista.efeitoNegativoCargaOuro(codigo)) {
						continue;
					}
					String nome = nomeEfeitoImunizado(codigo);
					if (!nomes.contains(nome)) {
						nomes.add(nome);
					}
				}
			}
		}
		return String.join(" e ", nomes);
	}

	/** Rótulo do especialista do jogador que concede imunidade ao efeito informado. */
	private String rotuloEspecialistaImune(String jogadorId, String codigoEfeito) {
		for (Especialista especialista : especialistasDe(jogadorId)) {
			Optional<ImunidadeEfeitoEspecialista> imunidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ImunidadeEfeitoEspecialista.class);
			if (imunidade.isPresent() && imunidade.get().efeitosImunizados().contains(codigoEfeito)) {
				return imunidade.get().rotuloImunidade();
			}
		}
		return ImunidadeGloriaCargaOuroEspecialista.rotuloImunidadeJogador(especialistasDe(jogadorId),
				codigoEfeito);
	}

	private static String nomeEfeitoImunizado(String codigo) {
		if (EfeitoCarta.RERROLAR_CANHAO.equals(codigo)) {
			return "Rerrolar canhão";
		}
		if (EfeitoCarta.TIRO_FROUXO.equals(codigo)) {
			return "Tiro frouxo";
		}
		if (EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO.equals(codigo)) {
			return "Rerrolar combate de tripulação";
		}
		if (EfeitoCarta.NEBLINA.equals(codigo)) {
			return "Neblina";
		}
		if (EfeitoCarta.ESCOLTA.equals(codigo)) {
			return "Escolta";
		}
		if (EfeitoCarta.PRAGA.equals(codigo)) {
			return "Praga";
		}
		if (EfeitoCarta.MALANDRAGEM.equals(codigo)) {
			return "Malandragem";
		}
		return codigo == null ? "" : codigo;
	}

	private void registrarRerrolagemGloria(String jogadorId, Carta carta, TestePericia teste,
			List<Integer> indices) {
		registrarRerrolagemGloria(jogadorId, carta, teste, indices, null, false);
	}

	private void registrarRerrolagemGloria(String jogadorId, Carta carta, TestePericia teste,
			List<Integer> indices, String alvoId, boolean alvoEhProprio) {
		Gloria gloria = new Gloria(carta);
		String nome = nomeCartaGloria(gloria);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder().put("teste", teste.paraJson())
				.put("dadosRepetidos", inteirosJson(indices));
		String detalhe;
		if (alvoId == null) {
			detalhe = nome + ": " + indices.size() + " dado(s) repetido(s), "
					+ teste.sucessos() + " sucesso(s)";
		} else {
			String alvoDescricao = alvoEhProprio ? "o próprio teste de Navegação"
					: "o teste de Navegação de " + alvoId;
			detalhe = nome + ": repetiu " + alvoDescricao + " (" + indices.size()
					+ " dado(s), " + teste.sucessos() + " sucesso(s))";
			extraBuilder.put("alvo", alvoId)
					.put("repeticaoForcada", !alvoEhProprio)
					.put("sucessos", BigDecimal.valueOf(teste.sucessos()));
		}
		ObjetoJson extra = extraBuilder.build();
		registrarResolucaoGloria(jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, carta, gloria.efeitoCodigo(), detalhe, extra));
		if (alvoId != null) {
			registrarEventoCombate(jogadorId, "COMBATE_RERROLAGEM_GLORIA", detalhe);
		}
		descartarCartaGloria(jogadorId, carta);
	}

	private void continuarConversaoArmasAtaqueMercante(AtaqueMercante ataque) {
		List<String> armas = armasDe(ataque.jogadorId);
		if (ataque.falhasRestantes <= 0 || armas.isEmpty()) {
			iniciarGastoSucessosAtaqueMercante(ataque);
			return;
		}
		String idDecisao = "MERCANTE_ARMA_" + (proximoIdDecisao++);
		List<String> opcoes = new ArrayList<>(armas);
		opcoes.add(OPCAO_PARAR);
		abrirDecisaoTipada(idDecisao, ataque.jogadorId,
				"Conversão de falha em sucesso com arma especial (falhas restantes: " + ataque.falhasRestantes
						+ ")",
				opcoes,
				new ContinuacaoDecisao.ContinuacaoMercanteArma(ataque.identidade),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private boolean podeAlterarCargaComNovaCarta() {
		if (preparacao == null || preparacao.cartasCargaRestantes() <= 0) {
			return false;
		}
		List<Carta> proximas = preparacao.espiarCartasCarga(1);
		if (proximas.isEmpty()) {
			return false;
		}
		Carta proxima = proximas.get(0);
		return proxima.possuiDadosCargaProvisorios();
	}

	private List<String> opcoesOperacaoCarga(AtaqueMercante ataque) {
		List<String> opcoes = new ArrayList<>();
		if (podeAlterarCargaComNovaCarta()) {
			opcoes.add(OPCAO_ADICIONAR_CARGA);
		}
		for (Carta carta : ataque.cartas) {
			opcoes.add(OPCAO_DESCARTAR_CARGA + carta.id());
			if (podeAlterarCargaComNovaCarta()) {
				opcoes.add(OPCAO_TROCAR_CARGA + carta.id());
			}
		}
		return opcoes;
	}

	private void iniciarGastoSucessosAtaqueMercante(AtaqueMercante ataque) {
		if (ataque != ataqueMercante) {
			return;
		}
		if (ataque.sucessosRestantes <= 0) {
			resolverAtaqueMercante(ataque);
			return;
		}
		List<String> opcoes = opcoesOperacaoCarga(ataque);
		if (opcoes.isEmpty()) {
			resolverAtaqueMercante(ataque);
			return;
		}
		opcoes.add(OPCAO_PARAR);
		String idDecisao = "MERCANTE_CARGA_" + (proximoIdDecisao++);
		List<String> idsCartas = ataque.cartas.stream().map(Carta::id).toList();
		abrirDecisaoTipada(idDecisao, ataque.jogadorId,
				"Navegação: usar um sucesso para alterar a carga (sucessos restantes: " + ataque.sucessosRestantes
						+ "); reveladas: " + resumoCartasAtaque(ataque),
				opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoMercanteCarga(ataque.identidade),
				new ValidadorDecisao.ValidadorMercanteCarga(idsCartas),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private void validarOperacaoCarga(List<String> idsCartas, String opcao) {
		if (OPCAO_ADICIONAR_CARGA.equals(opcao) || opcao.startsWith(OPCAO_TROCAR_CARGA)) {
			if (!podeAlterarCargaComNovaCarta()) {
				throw new RegraJogoException(RegraJogoException.OPERACAO_CARGA_INVALIDA,
						"Não há carta de carga com dados provisórios disponível para esta operação");
			}
		}
		if (opcao.startsWith(OPCAO_DESCARTAR_CARGA) || opcao.startsWith(OPCAO_TROCAR_CARGA)) {
			String idCarta = extrairIdCartaOperacao(opcao);
			if (idCarta == null || !idsCartas.contains(idCarta)) {
				throw new RegraJogoException(RegraJogoException.OPERACAO_CARGA_INVALIDA,
						"Carta de carga não está entre as cartas reveladas: " + opcao);
			}
		}
	}

	private static String extrairIdCartaOperacao(String opcao) {
		if (opcao.startsWith(OPCAO_DESCARTAR_CARGA)) {
			return opcao.substring(OPCAO_DESCARTAR_CARGA.length());
		}
		if (opcao.startsWith(OPCAO_TROCAR_CARGA)) {
			return opcao.substring(OPCAO_TROCAR_CARGA.length());
		}
		return null;
	}

	private static String resumoCartasAtaque(AtaqueMercante ataque) {
		List<String> cartas = new ArrayList<>(ataque.cartas.size());
		for (Carta carta : ataque.cartas) {
			cartas.add(resumoCartaCargaAtaque(carta));
		}
		return String.join("; ", cartas);
	}

	private static String resumoCartaCargaAtaque(Carta carta) {
		DetalhesCarta detalhes = carta.detalhes();
		List<String> partes = new ArrayList<>();
		partes.add("saque " + detalhes.saqueOuro());
		if (detalhes.iconeFuga() > 0) {
			partes.add("fuga " + detalhes.iconeFuga());
		}
		for (LocalImpacto local : LocalImpacto.values()) {
			int valor = detalhes.impacto(local);
			if (valor > 0) {
				partes.add(local.name().toLowerCase(Locale.ROOT) + " " + valor);
			}
		}
		return carta.id() + " (" + String.join(", ", partes) + ")";
	}

	private void aplicarOperacaoCarga(AtaqueMercante ataque, String opcao) {
		if (OPCAO_ADICIONAR_CARGA.equals(opcao)) {
			Carta nova = comprarCartaCargaValida("adicionar");
			ataque.cartas.add(nova);
			ataque.operacoesCarga.add("adicionada " + mercadoriaDaCargaId(nova.id()) + " (" + nova.id() + ")");
			return;
		}
		String idCarta = extrairIdCartaOperacao(opcao);
		if (idCarta == null) {
			throw new RegraJogoException(RegraJogoException.OPERACAO_CARGA_INVALIDA,
					"Operação de carga desconhecida: " + opcao);
		}
		for (int i = 0; i < ataque.cartas.size(); i++) {
			Carta carta = ataque.cartas.get(i);
			if (!carta.id().equals(idCarta)) {
				continue;
			}
			if (opcao.startsWith(OPCAO_DESCARTAR_CARGA)) {
				ataque.cartas.remove(i);
				preparacao.descartarCartaCarga(carta);
				ataque.operacoesCarga.add("descartada " + mercadoriaDaCargaId(carta.id()) + " (" + carta.id() + ")");
				return;
			}
			if (opcao.startsWith(OPCAO_TROCAR_CARGA)) {
				Carta nova = comprarCartaCargaValida("trocar");
				ataque.cartas.set(i, nova);
				preparacao.descartarCartaCarga(carta);
				ataque.operacoesCarga.add("trocada " + mercadoriaDaCargaId(carta.id()) + " (" + carta.id()
						+ ") por " + mercadoriaDaCargaId(nova.id()) + " (" + nova.id() + ")");
				return;
			}
		}
		throw new RegraJogoException(RegraJogoException.OPERACAO_CARGA_INVALIDA,
				"Carta de carga não encontrada para a operação: " + opcao);
	}

	private Carta comprarCartaCargaValida(String operacao) {
		Carta nova = preparacao.comprarCartaCarga().orElseThrow(
				() -> new RegraJogoException(RegraJogoException.CONTEUDO_INSUFICIENTE,
						"Sem cartas de carga para " + operacao));
		if (!nova.possuiDadosCargaProvisorios()) {
			preparacao.devolverCartaEmbaralhada(TipoCarta.CARGA, nova);
			throw new RegraJogoException(RegraJogoException.EFEITO_PLACEHOLDER,
					"Carta de carga " + nova.id() + " sem dados estruturados para " + operacao);
		}
		return nova;
	}

	private List<String> opcoesSelecaoCargasAtaque(AtaqueMercante ataque, int quantidade) {
		List<String> opcoes = new ArrayList<>();
		adicionarCombinacoesCargasAtaque(ataque.cartas, quantidade, 0, new ArrayList<>(), opcoes);
		return List.copyOf(opcoes);
	}

	private void adicionarCombinacoesCargasAtaque(List<Carta> cartas, int quantidade, int inicio,
			List<String> selecionadas, List<String> opcoes) {
		if (selecionadas.size() == quantidade) {
			opcoes.add(OPCAO_MANTER_CARGAS + String.join(",", selecionadas));
			return;
		}
		for (int indice = inicio; indice <= cartas.size() - (quantidade - selecionadas.size()); indice++) {
			selecionadas.add(cartas.get(indice).id());
			adicionarCombinacoesCargasAtaque(cartas, quantidade, indice + 1, selecionadas, opcoes);
			selecionadas.remove(selecionadas.size() - 1);
		}
	}

	private boolean abrirJanelaMitigacaoGloriaMercante(AtaqueMercante ataque) {
		if (ataque.mitigacaoGloria != null) {
			return true;
		}
		if (ataque.mitigacaoGloriaConcluida) {
			return false;
		}
		if (preparacao == null
				|| preparacao.cartasGloria(ataque.jogadorId).size() > limiteMaoGloria(ataque.jogadorId)) {
			return false;
		}
		Map<LocalImpacto, Integer> disponiveis = impactosDisponiveisAtaque(ataque);
		int totalDisponiveis = 0;
		for (int quantidade : disponiveis.values()) {
			totalDisponiveis += quantidade;
		}
		if (totalDisponiveis <= 0) {
			return false;
		}
		for (Carta carta : preparacao.cartasGloria(ataque.jogadorId)) {
			if (ataque.mitigacoesGloriaAvaliadas.contains(carta.id())) {
				continue;
			}
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel() || !gloria.podeSerUsadaEm(ContextoUso.ATAQUE_MERCANTE)) {
				continue;
			}
			Optional<EfeitoMitigacaoAtaqueMercante> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoMitigacaoAtaqueMercante.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			ataque.mitigacoesGloriaAvaliadas.add(carta.id());
			String nome = nomeCartaGloria(gloria);
			int dados = capacidade.get().dadosMitigacao(ataque.recompensasNoEncontro);
			Rolagem rolagem = dado.rolar(dados);
			int sucessos = rolagem.sucessos();
			String faces = facesDaRolagem(rolagem);
			if (sucessos <= 0) {
				registrarMensagemPrivada(ataque.jogadorId, nome + ": " + dados + " dado(s) rolado(s) ["
						+ faces + "]; " + sucessos + " sucesso(s) — nenhum impacto ignorado");
				continue;
			}
			int ignorar = Math.min(sucessos, totalDisponiveis);
			List<String> opcoes = new ArrayList<>();
			opcoes.add(OPCAO_NAO_USAR);
			adicionarOpcoesMitigacaoGloria(opcoes, carta, disponiveis, ignorar);
			if (opcoes.size() <= 1) {
				continue;
			}
			ataque.mitigacaoGloria = new MitigacaoGloria(carta, rolagem, sucessos);
			String descricao = nome + ": " + dados + " dado(s) rolado(s) [" + faces + "]; " + sucessos
					+ " sucesso(s). Escolha os " + ignorar
					+ " ícone(s) de impacto a ignorar ou continue sem usar a carta.";
			abrirDecisaoTipada(DECISAO_MERCANTE_MITIGACAO_GLORIA + (proximoIdDecisao++), ataque.jogadorId,
					descricao, opcoes, List.of(),
					new ContinuacaoDecisao.ContinuacaoMercanteMitigacaoGloria(ataque.identidade),
					new ValidadorDecisao.ValidadorMercanteGloriaIcones(ataque.jogadorId, opcoes),
					AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			return true;
		}
		return false;
	}

	private static Map<LocalImpacto, Integer> impactosDisponiveisAtaque(AtaqueMercante ataque) {
		Map<LocalImpacto, Integer> disponiveis = new EnumMap<>(LocalImpacto.class);
		for (Carta carga : ataque.cartas) {
			for (LocalImpacto local : LocalImpacto.values()) {
				int icones = carga.detalhes().impacto(local);
				if (icones > 0) {
					disponiveis.merge(local, icones, Integer::sum);
				}
			}
		}
		for (Map.Entry<LocalImpacto, Integer> cancelado : ataque.impactosCancelados.entrySet()) {
			int restante = disponiveis.getOrDefault(cancelado.getKey(), 0) - cancelado.getValue();
			if (restante > 0) {
				disponiveis.put(cancelado.getKey(), restante);
			} else {
				disponiveis.remove(cancelado.getKey());
			}
		}
		return disponiveis;
	}

	private static void adicionarOpcoesMitigacaoGloria(List<String> opcoes, Carta carta,
			Map<LocalImpacto, Integer> disponiveis, int ignorar) {
		List<LocalImpacto> locais = new ArrayList<>();
		List<Integer> quantidades = new ArrayList<>();
		for (LocalImpacto local : ordemDanosAtaque()) {
			int quantidade = disponiveis.getOrDefault(local, 0);
			if (quantidade > 0) {
				locais.add(local);
				quantidades.add(quantidade);
			}
		}
		combinarMitigacaoGloria(opcoes, carta.id(), locais, quantidades, 0, ignorar, new ArrayList<>());
	}

	private static void combinarMitigacaoGloria(List<String> opcoes, String cartaId,
			List<LocalImpacto> locais, List<Integer> quantidades, int indice, int restante,
			List<String> escolhidos) {
		if (restante == 0) {
			opcoes.add(cartaId + "@" + String.join(",", escolhidos));
			return;
		}
		if (indice >= locais.size()) {
			return;
		}
		LocalImpacto local = locais.get(indice);
		int maximo = Math.min(quantidades.get(indice), restante);
		int tamanhoAntes = escolhidos.size();
		for (int quantidade = 0; quantidade <= maximo; quantidade++) {
			while (escolhidos.size() > tamanhoAntes) {
				escolhidos.remove(escolhidos.size() - 1);
			}
			for (int i = 0; i < quantidade; i++) {
				escolhidos.add(local.name());
			}
			combinarMitigacaoGloria(opcoes, cartaId, locais, quantidades, indice + 1,
					restante - quantidade, escolhidos);
		}
	}

	private static String facesDaRolagem(Rolagem rolagem) {
		StringBuilder faces = new StringBuilder();
		for (FaceDado face : rolagem.dados()) {
			if (faces.length() > 0) {
				faces.append(", ");
			}
			faces.append(face.sucesso() ? "CAVEIRA" : String.valueOf(face.valorNumerico()));
		}
		return faces.toString();
	}

	private static List<String> facesNomesRolagem(Rolagem rolagem) {
		List<String> nomes = new ArrayList<>();
		for (FaceDado face : rolagem.dados()) {
			nomes.add(face.name());
		}
		return nomes;
	}

	private static String nomeCartaGloria(Gloria gloria) {
		String nome = gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? "Carta de glória" : nome;
	}

	private boolean abrirJanelaGloriaIconesMercante(AtaqueMercante ataque) {
		if (ataque.janelaGloriaIconesConcluida || preparacao == null
				|| preparacao.cartasGloria(ataque.jogadorId).size() > limiteMaoGloria(ataque.jogadorId)) {
			return false;
		}
		Map<LocalImpacto, Integer> disponiveis = new EnumMap<>(LocalImpacto.class);
		int fugas = 0;
		for (Carta carga : ataque.cartas) {
			fugas += carga.detalhes().iconeFuga();
			for (LocalImpacto local : LocalImpacto.values()) {
				disponiveis.merge(local, carga.detalhes().impacto(local), Integer::sum);
			}
		}
		fugas -= ataque.fugasCanceladas;
		List<String> opcoes = new ArrayList<>();
		opcoes.add(OPCAO_NAO_USAR);
		LinkedHashSet<String> nomes = new LinkedHashSet<>();
		for (Carta carta : preparacao.cartasGloria(ataque.jogadorId)) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel() || !gloria.podeSerUsadaEm(ContextoUso.ATAQUE_MERCANTE)) {
				continue;
			}
			Optional<EfeitoAtaqueMercante> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoAtaqueMercante.class);
			if (capacidade.isPresent()) {
				EfeitoAtaqueMercante efeito = capacidade.get();
				int antes = opcoes.size();
				switch (efeito.tipoCancelamento()) {
					case IMPACTO -> adicionarOpcoesIconeImpacto(opcoes, carta, disponiveis, ataque, efeito);
					case FUGA -> {
						if (fugas > 0) {
							opcoes.add(carta.id() + "@FUGA");
						}
					}
					case ICONE_LIVRE -> {
						adicionarOpcoesIconeImpacto(opcoes, carta, disponiveis, ataque, efeito);
						if (fugas > 0) {
							opcoes.add(carta.id() + "@FUGA");
						}
					}
				}
				if (opcoes.size() > antes) {
					nomes.add(nomeCartaGloria(gloria));
				}
			}
		}
		if (opcoes.size() == 1) {
			ataque.janelaGloriaIconesConcluida = true;
			return false;
		}
		String id = "MERCANTE_GLORIA_ICONES_" + (proximoIdDecisao++);
		String descricao = String.join(", ", nomes)
				+ ": escolha uma carta e o ícone a cancelar, ou continue sem usar carta. "
				+ "Impactos cancelados: " + ataque.impactosCancelados + "; fugas canceladas: "
				+ ataque.fugasCanceladas;
		abrirDecisaoTipada(id, ataque.jogadorId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoMercanteGloriaIcones(ataque.identidade),
				new ValidadorDecisao.ValidadorMercanteGloriaIcones(ataque.jogadorId, opcoes),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		return true;
	}

	private static void adicionarOpcoesIconeImpacto(List<String> opcoes, Carta carta,
			Map<LocalImpacto, Integer> disponiveis, AtaqueMercante ataque, EfeitoAtaqueMercante efeito) {
		for (LocalImpacto local : LocalImpacto.values()) {
			if (!efeito.podeCancelarImpactoEm(local)) {
				continue;
			}
			if (disponiveis.getOrDefault(local, 0) > ataque.impactosCancelados.getOrDefault(local, 0)) {
				opcoes.add(carta.id() + "@" + local.name());
			}
		}
	}

	/**
	 * Oferece ao especialista do jogador cancelar 1 impacto no local aceito pela
	 * capacidade no ataque mercante (ex.: Mestre atirador em {@code CANHOES},
	 * Prisioneiro libertado em {@code TRIPULACAO}). Só abre quando ainda há
	 * impacto disponível no local, o uso do ataque não foi decidido e a
	 * capacidade aceita o contexto {@code ATAQUE_MERCANTE}.
	 */
	private boolean abrirJanelaMitigacaoImpactoEspecialistaMercante(AtaqueMercante ataque) {
		if (ataque.especialistaImpactoDecidido || ataque.especialistaImpactoUsado) {
			return false;
		}
		Map<LocalImpacto, Integer> disponiveis = impactosDisponiveisAtaque(ataque);
		LocalImpacto local = null;
		EfeitoMitigacaoImpactoEspecialista capacidade = null;
		for (LocalImpacto candidato : ordemDanosAtaque()) {
			if (disponiveis.getOrDefault(candidato, 0) <= 0) {
				continue;
			}
			Optional<EfeitoMitigacaoImpactoEspecialista> encontrada = mitigacaoImpactoEspecialistaDe(
					ataque.jogadorId, candidato, ContextoUso.ATAQUE_MERCANTE);
			if (encontrada.isPresent()) {
				local = candidato;
				capacidade = encontrada.get();
				break;
			}
		}
		if (capacidade == null) {
			return false;
		}
		String nome = capacidade.rotuloMitigacaoImpacto();
		String imunidades = nomesImunidadesEspecialista(ataque.jogadorId);
		String sufixoImunidade = imunidades.isBlank() ? ""
				: " O portador é imune a " + imunidades + ".";
		String localTexto = local == LocalImpacto.CANHOES ? "nos canhões"
				: "em " + rotuloLocalImpacto(local).toLowerCase(Locale.ROOT);
		String descricao = nome + ": cancelar 1 impacto " + localTexto + " no ataque mercante"
				+ " (1 uso por ataque mercante; uso restante: 1)?" + sufixoImunidade;
		List<String> opcoes = List.of(OPCAO_USAR_ESPECIALISTA_IMPACTO, OPCAO_NAO_USAR);
		abrirDecisaoTipada(DECISAO_MERCANTE_ESPECIALISTA_IMPACTO + (proximoIdDecisao++), ataque.jogadorId,
				descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoMercanteMitigacaoImpactoEspecialista(ataque.identidade,
						ataque.jogadorId, local, nome),
				ValidadorDecisao.EXIGIR_OPCAO,
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		return true;
	}

	private boolean abrirJanelaFugaGloriaAtaqueMercante(AtaqueMercante ataque) {
		if (ataque.fugaGloriaAvaliada) {
			return false;
		}
		ataque.fugaGloriaAvaliada = true;
		if (preparacao == null
				|| preparacao.cartasGloria(ataque.jogadorId).size() > limiteMaoGloria(ataque.jogadorId)) {
			return false;
		}
		for (Carta carta : preparacao.cartasGloria(ataque.jogadorId)) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel() || !gloria.podeSerUsadaEm(ContextoUso.ATAQUE_MERCANTE)) {
				continue;
			}
			Optional<EfeitoFugaAtaqueMercante> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoFugaAtaqueMercante.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			List<String> opcoes = List.of(OPCAO_NAO_USAR, carta.id());
			String descricao = capacidade.get().descricaoOferta(gloria, ataque.cartas.size());
			abrirDecisaoTipada(DECISAO_MERCANTE_FUGA_GLORIA + (proximoIdDecisao++), ataque.jogadorId,
					descricao, opcoes, List.of(),
					new ContinuacaoDecisao.ContinuacaoMercanteFugaGloria(ataque.identidade, ataque.jogadorId,
							carta.id(), gloria),
					ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			return true;
		}
		return false;
	}

	private void resolverAtaqueMercante(AtaqueMercante ataque) {
		if (ataque != ataqueMercante) {
			return;
		}
		if (abrirJanelaFugaGloriaAtaqueMercante(ataque)) {
			return;
		}
		String jogadorId = ataque.jogadorId;
		if (ataque.resolucao == null) {
			if (abrirJanelaMitigacaoGloriaMercante(ataque)) {
				return;
			}
			if (abrirJanelaGloriaIconesMercante(ataque)) {
				return;
			}
			if (abrirJanelaMitigacaoImpactoEspecialistaMercante(ataque)) {
				return;
			}
			Map<LocalImpacto, Integer> impactos = new EnumMap<>(LocalImpacto.class);
			int fuga = 0;
			int ouroSaque = 0;
			for (Carta carta : ataque.cartas) {
				DetalhesCarta detalhes = carta.detalhes();
				fuga += detalhes.iconeFuga();
				ouroSaque += detalhes.saqueOuro();
				for (LocalImpacto local : LocalImpacto.values()) {
					int icones = detalhes.impacto(local);
					if (icones > 0) {
						impactos.merge(local, icones, Integer::sum);
					}
				}
			}
			for (Map.Entry<LocalImpacto, Integer> cancelado : ataque.impactosCancelados.entrySet()) {
				impactos.computeIfPresent(cancelado.getKey(),
						(local, quantidade) -> quantidade > cancelado.getValue()
								? quantidade - cancelado.getValue() : null);
			}
			fuga -= ataque.fugasCanceladas;
			for (Map.Entry<LocalImpacto, Integer> entrada : impactos.entrySet()) {
				aplicarDano(jogadorId, entrada.getKey(), entrada.getValue());
			}
			List<String> locaisDestruidos = new ArrayList<>();
			for (LocalImpacto local : LocalImpacto.values()) {
				if (localDestruido(jogadorId, local)) {
					locaisDestruidos.add(local.name());
				}
			}
			Navio navio = preparacao.navio(jogadorId);
			int manobrabilidade = navio == null ? 0 : navio.manobrabilidade();
			boolean mercadorEscapou = fuga >= manobrabilidade;
			ataque.resolucao = new ResolucaoAtaqueMercante(Map.copyOf(impactos), fuga, ouroSaque,
					manobrabilidade, List.copyOf(locaisDestruidos), mercadorEscapou,
					!mercadorEscapou && locaisDestruidos.isEmpty());
		}
		ResolucaoAtaqueMercante resolucao = ataque.resolucao;
		Map<LocalImpacto, Integer> impactos = resolucao.impactos();
		int fuga = resolucao.fuga();
		int ouroSaque = resolucao.ouroSaque();
		List<String> locaisDestruidos = resolucao.locaisDestruidos();
		boolean cascoDestruido = locaisDestruidos.contains(LocalImpacto.CASCO.name());
		Navio navio = preparacao.navio(jogadorId);
		int manobrabilidade = resolucao.manobrabilidade();
		boolean mercadorEscapou = resolucao.mercadorEscapou();
		boolean sucesso = resolucao.sucesso();
		if (sucesso && impactos.getOrDefault(LocalImpacto.CARGA, 0) > 0) {
			int espacoLivre = Math.max(0, capacidadeCargaDisponivel(jogadorId)
					- cargaDe(jogadorId).size());
			if (ataque.escolhaCargasMantidas == null && espacoLivre > 0
					&& ataque.cartas.size() > espacoLivre) {
				List<String> opcoes = opcoesSelecaoCargasAtaque(ataque, espacoLivre);
				String idDecisao = "MERCANTE_MANTER_CARGA_" + (proximoIdDecisao++);
				abrirDecisaoTipada(idDecisao, jogadorId,
						"Capacidade restante: " + espacoLivre + " carta(s). Escolha quais cargas do saque manter",
						opcoes,
						new ContinuacaoDecisao.ContinuacaoMercanteManterCarga(ataque.identidade),
						AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
				return;
			}
		}
		ataqueMercante = null;
		Missao missaoAtaque = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.ATAQUE_MERCANTE);
		EfeitoMissao estrategiaAtaque = registroMissao(missaoAtaque);
		boolean excecaoDataProibida = estrategiaAtaque != null
				&& estrategiaAtaque.suspendeGloriaSaqueAtaqueMercante(new ContextoEfeitoPartida(this),
						jogadorId, missaoAtaque);
		int cargasRestantes = ataque.cartas.size();
		int ouroRecebido = 0;
		List<Carga> cargasMantidas = new ArrayList<>();
		List<Carta> cargasPerdidas = new ArrayList<>();
		int cargasDescartadas = 0;
		if (sucesso) {
			ouroRecebido = ouroSaque;
			if (ouroRecebido > 0) {
				definirOuro(jogadorId, ouroDe(jogadorId) + ouroRecebido);
			}
			List<Carga> cargaAtual = cargaDe(jogadorId);
			int capacidade = capacidadeCargaDisponivel(jogadorId);
			int espacoLivre = Math.max(0, capacidade - cargaAtual.size());
			List<Integer> indicesEscolhidos = null;
			if (ataque.escolhaCargasMantidas != null) {
				indicesEscolhidos = new ArrayList<>();
				for (String idCarta : ataque.escolhaCargasMantidas) {
					for (int indice = 0; indice < ataque.cartas.size(); indice++) {
						if (ataque.cartas.get(indice).id().equals(idCarta)) {
							indicesEscolhidos.add(indice);
							break;
						}
					}
				}
			}
			PoliticaCargasAtaqueMercante politica = indicesEscolhidos == null
					? PoliticaCargasAtaqueMercante.PADRAO : PoliticaCargasAtaqueMercante.ESCOLHA_MANUAL;
			Set<Integer> manterIndices = new HashSet<>(politica
					.indicesMantidos(ataque.cartas.size(), espacoLivre, indicesEscolhidos));
			for (int indice = 0; indice < ataque.cartas.size(); indice++) {
				Carta carta = ataque.cartas.get(indice);
				if (manterIndices.contains(indice)) {
					cargasMantidas.add(new Carga(carta.id(), mercadoriaDaCargaId(carta.id())));
				} else {
					cargasDescartadas++;
					cargasPerdidas.add(carta);
					preparacao.descartarCartaCarga(carta);
				}
			}
			if (!cargasMantidas.isEmpty()) {
				List<Carga> novaCarga = new ArrayList<>(cargaAtual);
				novaCarga.addAll(cargasMantidas);
				definirCarga(jogadorId, novaCarga);
			}
		} else {
			for (Carta carta : ataque.cartas) {
				cargasDescartadas++;
				cargasPerdidas.add(carta);
				preparacao.descartarCartaCarga(carta);
			}
		}
		int bonusMissao = 0;
		Missao missaoBonus = sucesso ? missaoAtivaDoJogador(jogadorId) : null;
		EfeitoMissao estrategiaBonus = registroMissao(missaoBonus);
		if (estrategiaBonus != null) {
			bonusMissao += estrategiaBonus.bonusAtaqueMercante(new ContextoEfeitoPartida(this), jogadorId,
					missaoBonus, ataque.nacionalidade);
		}
		int bonusZona = sucesso && ataque.nacionalidade == Nacao.ESPANHA
				&& zonaOficial(ZONA_SAN_JUAN) && ZONA_SAN_JUAN.equals(ataque.zonaId) ? 3 : 0;
		if (bonusMissao > 0 || bonusZona > 0) {
			definirOuro(jogadorId, ouroDe(jogadorId) + bonusMissao + bonusZona);
		}
		if (estrategiaBonus != null
				&& estrategiaBonus.contaEventoAtaqueMercante(new ContextoEfeitoPartida(this), jogadorId,
						missaoBonus, ataque.nacionalidade)) {
			int eventos = incrementarContadorMissao(jogadorId, missaoBonus.id());
			int necessarios = missaoBonus.parametroInteiro("eventos-necessarios", 3);
			if (eventos >= necessarios) {
				aplicarConclusaoMissao(missaoBonus, jogadorId, 0);
			}
		}
		Set<String> cartasGloriaAntes = preparacao == null ? Set.of()
				: preparacao.cartasGloria(jogadorId).stream().map(Carta::id).collect(java.util.stream.Collectors.toSet());
		int registrosGloriaAntes = registrosGloria.size();
		boolean gloriaGanha = false;
		String cartaGloriaId = "";
		String cartaGloriaNome = "";
		if (sucesso && ouroRecebido >= 12 && !excecaoDataProibida) {
			gloriaGanha = concederGloriaPublica(jogadorId, MotivoGloria.SAQUE_MERCANTE);
			if (gloriaGanha && preparacao != null) {
				for (Carta carta : preparacao.cartasGloria(jogadorId)) {
					if (!cartasGloriaAntes.contains(carta.id())) {
						cartaGloriaId = carta.id();
						cartaGloriaNome = nomeCartaGloria(new Gloria(carta));
						break;
					}
				}
				if (registrosGloria.size() > registrosGloriaAntes) {
					RegistroGloria registro = registrosGloria.get(registrosGloria.size() - 1);
					gloriaGanha = registro.cartaConcedida() || !cartaGloriaId.isBlank();
				}
			}
		}
		StringBuilder detalhe = new StringBuilder("Ataque mercante em ").append(ataque.zonaId).append(": ");
		if (sucesso) {
			detalhe.append("SAQUE com sucesso, ").append(ouroRecebido).append(" ouros e ")
					.append(cargasMantidas.size()).append(" carga(s) guardada(s)");
		} else if (mercadorEscapou) {
			detalhe.append("mercador escapou");
		} else {
			detalhe.append("ataque sem saque: local destruído (")
					.append(String.join(", ", locaisDestruidos)).append(")");
		}
		detalhe.append("; saque ").append(ouroSaque).append(" ouros; fuga ").append(fuga)
				.append(" (manobrabilidade ").append(manobrabilidade).append(")");
		if (!impactos.isEmpty()) {
			List<String> partes = new ArrayList<>();
			for (Map.Entry<LocalImpacto, Integer> entrada : impactos.entrySet()) {
				partes.add(entrada.getKey().name() + "+" + entrada.getValue());
			}
			detalhe.append("; impactos aplicados: ").append(String.join(", ", partes));
		}
		List<String> iconesIgnorados = iconesIgnoradosDoAtaque(ataque);
		if (!iconesIgnorados.isEmpty()) {
			detalhe.append("; ícones ignorados: ").append(String.join(", ", iconesIgnorados));
		}
		if (!ataque.operacoesCarga.isEmpty()) {
			detalhe.append("; operações de carga: ").append(String.join(", ", ataque.operacoesCarga));
		}
		if (!cargasMantidas.isEmpty()) {
			detalhe.append("; cargas mantidas: ").append(cargasMantidas.stream()
					.map(carga -> mercadoriaDaCargaId(carga.id())).collect(java.util.stream.Collectors.joining(", ")));
		}
		if (cascoDestruido) {
			detalhe.append("; casco destruído (morte do capitão: sucessão na fase 12)");
		}
		if (cargasDescartadas > 0) {
			detalhe.append("; cargas descartadas: ").append(cargasDescartadas);
		}
		if (bonusMissao > 0) {
			detalhe.append("; bônus de missão +").append(bonusMissao).append(" ouros");
		}
		if (bonusZona > 0) {
			detalhe.append("; bônus da zona ").append(ZONA_SAN_JUAN).append(" +").append(bonusZona)
					.append(" ouros");
		}
		if (sucesso && missaoAtaque != null) {
			int ouroMissao = missaoAtaque.detalhes().recompensaOuro();
			aplicarConclusaoMissao(missaoAtaque, jogadorId, ouroMissao);
			detalhe.append("; missão ").append(missaoAtaque.id()).append(" concluída")
					.append(ouroMissao > 0 ? " (+" + ouroMissao + " ouros)" : "");
		}
		if (tabuleiro != null && ataque != null && ataque.ficha != null && ataque.zonaId != null
				&& ataque.nacionalidade != null && rodadaAtual != null) {
			if (sucesso) {
				tabuleiro.registrarCenaMercador(new Tabuleiro.CenaMercador(ataque.zonaId,
						ataque.ficha.id(), ataque.nacionalidade,
						Tabuleiro.CenaMercador.Tipo.NAUFRAGIO, rodadaAtual.numero()));
			} else if (mercadorEscapou) {
				tabuleiro.registrarCenaMercador(new Tabuleiro.CenaMercador(ataque.zonaId,
						ataque.ficha.id(), ataque.nacionalidade,
						Tabuleiro.CenaMercador.Tipo.CARGAS, rodadaAtual.numero()));
			}
		}
		registrarEventoPublico(jogadorId, "ATAQUE_MERCANTE", detalhe.toString());
		StringBuilder privado = new StringBuilder(detalhe);
		if (sucesso) {
			privado.append("; ouro total ").append(ouroDe(jogadorId));
			if (ouroRecebido >= 12 && !excecaoDataProibida) {
				privado.append("; glória +1 por saque >= 12 ouros");
			}
		}
		privado.append("; cartas restantes: ").append(cargasRestantes);
		registrarMensagemPrivada(jogadorId, privado.toString());
		if (sucesso) {
			relatoriosAtaqueMercante.put(jogadorId, relatorioAtaqueMercanteSucessoJson(
					jogadorId, ataque, navio, impactos, fuga, manobrabilidade, ouroSaque, ouroRecebido,
					bonusMissao, bonusZona, cargasMantidas, cargasPerdidas, locaisDestruidos,
					gloriaGanha, cartaGloriaId, cartaGloriaNome));
		} else {
			relatoriosAtaqueMercante.put(jogadorId, relatorioAtaqueMercanteJson(jogadorId, ataque, navio,
					impactos, fuga, manobrabilidade, ouroSaque, ouroRecebido, locaisDestruidos, cargasPerdidas,
					detalhe.toString()));
		}
		registrarRelatorioBatalhaPendente(jogadorId, "MERCANTE");
		repararCanhaoAlanMacCall(jogadorId);
		aplicarEspecialistasPosBatalha(jogadorId);
		if (sucesso) {
			List<EfeitoPosBatalha.Momento> momentosAposAtaque = List.of(
					EfeitoPosBatalha.Momento.APOS_ATAQUE_MERCANTE);
			boolean motimOferecido = oferecerGloriaRecebimentoOuro(jogadorId,
					EfeitoRecebimentoOuro.Origem.ATAQUE_MERCANTE, ouroRecebido,
					ataque.nacionalidade == null ? "" : ataque.nacionalidade.name(),
					momentosAposAtaque).isPresent();
			if (!motimOferecido) {
				oferecerGloriaVitoriaAlheia(jogadorId, ataque.nacionalidade,
						EfeitoRecompensaVitoriaGloria.Origem.ATAQUE_MERCANTE, momentosAposAtaque);
				oferecerGloriaPosBatalha(jogadorId, EfeitoPosBatalha.Momento.APOS_ATAQUE_MERCANTE, null);
			}
		}
		versao++;
	}

	private static List<String> iconesIgnoradosDoAtaque(AtaqueMercante ataque) {
		List<String> ignorados = new ArrayList<>();
		for (Map.Entry<LocalImpacto, Integer> entrada : ataque.impactosCancelados.entrySet()) {
			for (int i = 0; i < entrada.getValue(); i++) {
				ignorados.add(entrada.getKey().name());
			}
		}
		for (int i = 0; i < ataque.fugasCanceladas; i++) {
			ignorados.add("FUGA");
		}
		return ignorados;
	}

	private static List<LocalImpacto> ordemDanosAtaque() {
		return List.of(LocalImpacto.CASCO, LocalImpacto.MASTROS, LocalImpacto.CANHOES, LocalImpacto.CARGA,
				LocalImpacto.TRIPULACAO);
	}

	private static String rotuloLocalImpacto(LocalImpacto local) {
		return switch (local) {
		case CASCO -> "Casco";
		case MASTROS -> "Mastros";
		case CANHOES -> "Canhões";
		case CARGA -> "Carga";
		case TRIPULACAO -> "Tripulação";
		};
	}

	private static String fraseLocalDestruido(String local) {
		try {
			return switch (LocalImpacto.valueOf(local)) {
			case CASCO -> "Casco destruído";
			case MASTROS -> "Mastros destruídos";
			case CANHOES -> "Canhões destruídos";
			case CARGA -> "Carga destruída";
			case TRIPULACAO -> "Tripulação destruída";
			};
		} catch (IllegalArgumentException e) {
			return local + " destruído";
		}
	}

	private ObjetoJson relatorioAtaqueMercanteSucessoJson(String jogadorId, AtaqueMercante ataque, Navio navio,
			Map<LocalImpacto, Integer> impactos, int fuga, int manobrabilidade, int ouroSaque,
			int ouroRecebido, int bonusMissao, int bonusZona, List<Carga> cargasMantidas,
			List<Carta> cargasPerdidas, List<String> locaisDestruidos, boolean gloriaGanha,
			String cartaGloriaId, String cartaGloriaNome) {
		List<ValorJson> danosJson = new ArrayList<>();
		for (LocalImpacto local : ordemDanosAtaque()) {
			int valorInicial = navio == null ? 0 : navio.valorInicial(local);
			int danoFinal = danoDe(jogadorId, local);
			boolean destruido = locaisDestruidos.contains(local.name());
			boolean critico = !destruido && valorInicial > 0 && danoFinal > 0
					&& danoFinal >= valorInicial - 1;
			danosJson.add(ObjetoJson.builder()
					.put("local", local.name())
					.put("rotulo", rotuloLocalImpacto(local))
					.put("dano", BigDecimal.valueOf(danoFinal))
					.put("valorInicial", BigDecimal.valueOf(valorInicial))
					.put("impactoAtaque", BigDecimal.valueOf(impactos.getOrDefault(local, 0)))
					.put("destruido", destruido)
					.put("critico", critico)
					.build());
		}
		List<ValorJson> cargasMantidasJson = new ArrayList<>();
		for (Carga carga : cargasMantidas) {
			cargasMantidasJson.add(ObjetoJson.builder()
					.put("id", carga.id())
					.put("mercadoria", carga.mercadoria())
					.build());
		}
		List<ValorJson> cargasPerdidasJson = new ArrayList<>();
		for (Carta carta : cargasPerdidas) {
			cargasPerdidasJson.add(ObjetoJson.builder()
					.put("id", carta.id())
					.put("mercadoria", mercadoriaDaCargaId(carta.id()))
					.build());
		}
		ObjetoJson.Builder cartaGloria = ObjetoJson.builder()
				.put("id", cartaGloriaId)
				.put("nome", cartaGloriaNome);
		return ObjetoJson.builder()
				.put("jogador", jogadorId)
				.put("zona", ataque.zonaId)
				.put("ficha", ataque.ficha.id())
				.put("nacionalidade", ataque.nacionalidade.name())
				.put("venceu", true)
				.put("sucesso", true)
				.put("motivoCodigo", "SAQUE_SUCESSO")
				.put("motivo", "Ataque mercante bem-sucedido")
				.put("fuga", BigDecimal.valueOf(fuga))
				.put("manobrabilidade", BigDecimal.valueOf(manobrabilidade))
				.put("ouroSaque", BigDecimal.valueOf(ouroSaque))
				.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido))
				.put("bonusMissao", BigDecimal.valueOf(bonusMissao))
				.put("bonusZona", BigDecimal.valueOf(bonusZona))
				.put("danos", ListaJson.of(danosJson.toArray(ValorJson[]::new)))
				.put("cargasMantidas", ListaJson.of(cargasMantidasJson.toArray(ValorJson[]::new)))
				.put("cargasPerdidas", ListaJson.of(cargasPerdidasJson.toArray(ValorJson[]::new)))
				.put("gloriaGanha", gloriaGanha)
				.put("cartaGloriaConcedida", !cartaGloriaId.isBlank())
				.put("cartaGloria", cartaGloria.build())
				.put("gloriaMotivo", gloriaGanha ? MotivoGloria.SAQUE_MERCANTE.descricao() : "")
				.put("estadoFicha", "Ficha de Mercador devolvida virada para baixo à trilha")
				.build();
	}

	private ObjetoJson relatorioAtaqueMercanteJson(String jogadorId, AtaqueMercante ataque, Navio navio,
			Map<LocalImpacto, Integer> impactos, int fuga, int manobrabilidade, int ouroSaque, int ouroRecebido,
			List<String> locaisDestruidos, List<Carta> cargasPerdidas, String detalhe) {
		boolean cascoDestruido = locaisDestruidos.contains(LocalImpacto.CASCO.name());
		boolean mercadorEscapou = fuga >= manobrabilidade;
		List<String> frasesDestruidas = new ArrayList<>();
		for (String local : locaisDestruidos) {
			frasesDestruidas.add(fraseLocalDestruido(local));
		}
		String motivoCodigo;
		String motivo;
		if (cascoDestruido) {
			motivoCodigo = "EMBARCACAO_AFUNDADA";
			motivo = "Embarcação afundada";
		} else if (!frasesDestruidas.isEmpty()) {
			motivoCodigo = "LOCAL_DESTRUIDO";
			motivo = "Ataque falhou: " + String.join(", ", frasesDestruidas);
		} else {
			motivoCodigo = mercadorEscapou ? "MERCADOR_ESCAPOU" : "ATAQUE_SEM_SAQUE";
			motivo = mercadorEscapou ? "Mercador escapou" : "Ataque mercante sem saque";
		}
		List<ValorJson> danosJson = new ArrayList<>();
		for (LocalImpacto local : ordemDanosAtaque()) {
			int valorInicial = navio == null ? 0 : navio.valorInicial(local);
			int danoFinal = danoDe(jogadorId, local);
			boolean destruido = locaisDestruidos.contains(local.name());
			boolean critico = !destruido && valorInicial > 0 && danoFinal > 0
					&& danoFinal >= valorInicial - 1;
			danosJson.add(ObjetoJson.builder()
					.put("local", local.name())
					.put("rotulo", rotuloLocalImpacto(local))
					.put("dano", BigDecimal.valueOf(danoFinal))
					.put("valorInicial", BigDecimal.valueOf(valorInicial))
					.put("impactoAtaque", BigDecimal.valueOf(impactos.getOrDefault(local, 0)))
					.put("destruido", destruido)
					.put("critico", critico)
					.build());
		}
		List<ValorJson> cargasPerdidasJson = new ArrayList<>();
		for (Carta carta : cargasPerdidas) {
			cargasPerdidasJson.add(ObjetoJson.builder()
					.put("id", carta.id())
					.put("mercadoria", mercadoriaDaCargaId(carta.id()))
					.build());
		}
		int recompensaNivel = tabuleiro == null ? 0
				: tabuleiro.recompensa(jogadorId, ataque.nacionalidade);
		String retornoPorto = efeitosPersistentes.retornoPortoOrigem(jogadorId)
				.map(EfeitosPersistentes.RetornoPortoOrigem::portoOrigem).orElse("");
		boolean capitaoConservado = !capitaesMortos.contains(jogadorId) && !retornoPorto.isBlank();
		ObjetoJson perdas = ObjetoJson.builder()
				.put("cargasPerdidas", BigDecimal.valueOf(cargasPerdidas.size()))
				.put("cartasCargaPerdidas", ListaJson.of(cargasPerdidasJson.toArray(ValorJson[]::new)))
				.put("ouroNaoObtido", BigDecimal.valueOf(ouroSaque))
				.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido))
				.put("recompensaNacao", ataque.nacionalidade.name())
				.put("recompensaNivel", BigDecimal.valueOf(recompensaNivel))
				.put("hostilidade", recompensaNivel > 0)
				.put("embarcacaoAfundada", cascoDestruido)
				.put("capitaoMorto", capitaesMortos.contains(jogadorId))
				.put("capitaoConservado", capitaoConservado)
				.put("retornoPortoOrigem", retornoPorto)
				.build();
		String estadoFicha = "Ficha de Mercador devolvida virada para baixo à trilha";
		return ObjetoJson.builder()
				.put("jogador", jogadorId)
				.put("iconesIgnorados", ListaJson.ofStrings(iconesIgnoradosDoAtaque(ataque)))
				.put("zona", ataque.zonaId)
				.put("ficha", ataque.ficha.id())
				.put("nacionalidade", ataque.nacionalidade.name())
				.put("venceu", false)
				.put("sucesso", false)
				.put("motivoCodigo", motivoCodigo)
				.put("motivo", motivo)
				.put("fuga", BigDecimal.valueOf(fuga))
				.put("manobrabilidade", BigDecimal.valueOf(manobrabilidade))
				.putStrings("locaisDestruidos", locaisDestruidos)
				.put("danos", ListaJson.of(danosJson.toArray(ValorJson[]::new)))
				.put("perdas", perdas)
				.put("estadoFicha", estadoFicha)
				.put("fichaNaTrilha", true)
				.put("detalhe", detalhe)
				.build();
	}

	private ResultadoAcao executarAcaoPorto(String jogadorId, long sequencia, ObjetoJson comando) {
		return executarAcaoPorto(jogadorId, sequencia, comando, null);
	}

	private ResultadoAcao executarAcaoPorto(String jogadorId, long sequencia, ObjetoJson comando,
			com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo tipada) {
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao == null || !posicao.emPorto() || tabuleiro == null
				|| tabuleiro.porto(posicao.portoId()) == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_INVALIDA,
					"Ação de porto exige estar em um porto confirmado do mapa");
		}
		String portoId = posicao.portoId();
		if (acaoPortoAtual != null && !acaoPortoAtual.pertenceA(jogadorId, portoId)) {
			finalizarAcaoPortoAtual();
		}
		String atividade = textoObrigatorio(comando, "atividade");
		if (atividade != null) {
			atividade = atividade.toUpperCase(Locale.ROOT);
		}
		HandlerComandos handlers = new HandlerComandos();
		boolean subacaoTipadaCompativel = tipada != null && handlers.subacaoPortoCompativel(tipada, comando);
		if (tipada != null && !(tipada instanceof AcaoPortoDesconhecida)
				&& !(tipada instanceof Desconhecida) && !subacaoTipadaCompativel) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Variante de comando de porto incompatível com o documento");
		}
		if ((tipada instanceof AbrirAcaoPorto && subacaoTipadaCompativel)
				|| (tipada == null && atividade == null)) {
			if (turnoAtual.acaoPortoUtilizada()) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_LIMITE,
						"Já foi realizada uma ação de porto neste turno");
			}
			abrirAcaoPorto(jogadorId, posicao);
			turnoAtual.registrarAcaoPorto();
			turnoAtual.consumirAcao();
			ResultadoAcao reacao = oferecerReacaoAcaoPorto(jogadorId, portoId, "", comando, sequencia);
			if (reacao != null) {
				return reacao;
			}
			ObjetoJson extra = extraPorto(servicosPortoJson());
			return new ResultadoAcao("Ação de porto em " + portoId, extra, false);
		}
		if ("ENTERRAR".equals(atividade) || "ENTERRAR_OURO_NO_PORTO".equals(atividade)) {
			atividade = AcaoPorto.ATIVIDADE_ENTERRAR_OURO;
		}
		if (AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(atividade)) {
			Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
			String portoOrigem = capitao == null ? "" : capitao.portoOrigem();
			if (capitao == null || (!podeEnterrarOuroNoPorto(jogadorId, portoId)
					&& !jogadorNaZona(jogadorId, ZONA_ST_MAARTEN))) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_ENTERRO_INVALIDO,
						"Ouro só pode ser enterrado no porto de origem do capitão (" + portoOrigem
								+ ") ou nos portos adicionais da habilidade");
			}
		}
		if (!turnoAtual.acaoPortoUtilizada()) {
			abrirAcaoPorto(jogadorId, posicao);
			turnoAtual.registrarAcaoPorto();
			turnoAtual.consumirAcao();
			ResultadoAcao reacao = oferecerReacaoAcaoPorto(jogadorId, portoId, atividade, comando,
					sequencia);
			if (reacao != null) {
				return reacao;
			}
		} else if (acaoPortoAtual == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_LIMITE,
					"Já foi realizada uma ação de porto neste turno");
		}
		if (acaoPortoAtual.compraEmAndamento() && !AcaoPorto.ATIVIDADE_COMPRAR.equals(atividade)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ATIVIDADE_EM_ANDAMENTO,
					"Conclua a consulta de compra antes de iniciar outra atividade");
		}
		if (!AcaoPorto.ATIVIDADE_RECRUTAR.equals(atividade)) {
			recrutamentoPendente = null;
		}
		atualizarPreferenciaOuro(comando);
		return tipada == null ? handlers.despacharAtividadePorto(atividade, jogadorId, sequencia, comando, posicao)
				: handlers.despacharAtividadePorto(tipada, atividade, jogadorId, sequencia, comando, posicao);
	}

	private void atualizarPreferenciaOuro(ObjetoJson comando) {
		if (acaoPortoAtual == null || comando == null) {
			return;
		}
		if (comando.getBoolean("usarOuroEnterrado").isPresent()) {
			acaoPortoAtual.definirPreferirOuroEnterrado(comando.getBoolean("usarOuroEnterrado").get());
		}
		String fonte = comando.getString("fonteOuro").map(String::trim).orElse("");
		if (!fonte.isEmpty()) {
			acaoPortoAtual.definirPreferirOuroEnterrado("ENTERRADO".equalsIgnoreCase(fonte)
					|| "OURO_ENTERRADO".equalsIgnoreCase(fonte));
		}
	}

	private ResultadoAcao executarEnterroOuroOuCavernas(String jogadorId, long sequencia,
			ObjetoJson comando) {
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao != null && !posicao.emPorto() && ZONA_CARTAGENA.equals(posicao.zonaId())
				&& possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.CAVERNAS_COSTEIRAS)) {
			return executarCavernasCosteiras(jogadorId, sequencia, comando);
		}
		return executarAcaoPorto(jogadorId, sequencia,
				comandoComAtividade(comando, AcaoPorto.ATIVIDADE_ENTERRAR_OURO));
	}

	private ResultadoAcao executarCavernasCosteiras(String jogadorId, long sequencia,
			ObjetoJson comando) {
		String operacao = textoObrigatorio(comando, "operacao");
		operacao = operacao == null ? OPCAO_CAVERNAS_DEPOSITAR : operacao.toUpperCase(Locale.ROOT);
		if (!OPCAO_CAVERNAS_DEPOSITAR.equals(operacao) && !OPCAO_CAVERNAS_RECUPERAR.equals(operacao)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Operação de cavernas inválida: " + operacao);
		}
		int quantidade = quantidadeOuro(comando);
		if (quantidade <= 0) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_ENTERRO_INVALIDO,
					"Informe uma quantidade positiva de ouro para as cavernas costeiras");
		}
		int cavernas = ouroCavernasPorJogador.getOrDefault(jogadorId, 0);
		if (OPCAO_CAVERNAS_DEPOSITAR.equals(operacao)) {
			int aBordo = ouroDe(jogadorId);
			if (quantidade > aBordo) {
				throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
						"Ouro a bordo insuficiente para depositar nas cavernas: pedido " + quantidade
								+ ", disponível " + aBordo);
			}
			definirOuro(jogadorId, aBordo - quantidade);
			cavernas += quantidade;
			ouroCavernasPorJogador.put(jogadorId, cavernas);
			int total = ouroEnterrado.getOrDefault(jogadorId, 0) + quantidade;
			ouroEnterrado.put(jogadorId, total);
			registrarMovimentoOuroEnterrado(jogadorId, "DEPOSITO", quantidade, total);
		} else {
			if (quantidade > cavernas) {
				throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
						"Ouro acumulado insuficiente nas cavernas: pedido " + quantidade
								+ ", disponível " + cavernas);
			}
			cavernas -= quantidade;
			if (cavernas == 0) {
				ouroCavernasPorJogador.remove(jogadorId);
			} else {
				ouroCavernasPorJogador.put(jogadorId, cavernas);
			}
			definirOuro(jogadorId, ouroDe(jogadorId) + quantidade);
			int anterior = ouroEnterrado.getOrDefault(jogadorId, 0);
			int enterrado = Math.max(0, anterior - quantidade);
			if (enterrado == 0) {
				ouroEnterrado.remove(jogadorId);
			} else {
				ouroEnterrado.put(jogadorId, enterrado);
			}
			if (enterrado != anterior) {
				registrarMovimentoOuroEnterrado(jogadorId, "RETIRADA", enterrado - anterior, enterrado);
			}
		}
		turnoAtual.consumirAcao();
		registrarEventoPublico(jogadorId, "CAVERNAS_COSTEIRAS",
				"Cavernas costeiras: " + operacao + " de ouro (quantia não revelada)");
		ObjetoJson extra = ObjetoJson.builder()
				.put("atividade", EfeitoCarta.CAVERNAS_COSTEIRAS)
				.put("operacao", operacao)
				.put("quantidade", BigDecimal.valueOf(quantidade))
				.put("ouroCavernas", BigDecimal.valueOf(ouroCavernasPorJogador.getOrDefault(jogadorId, 0)))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.build();
		return new ResultadoAcao("Cavernas costeiras: " + operacao + " de " + quantidade + " ouro(s) na zona "
				+ ZONA_CARTAGENA, extra, false);
	}

	private ResultadoAcao executarEnterroOuro(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		String portoOrigem = capitao == null ? "" : capitao.portoOrigem();
		boolean caixaStMaarten = jogadorNaZona(jogadorId, ZONA_ST_MAARTEN);
		if (capitao == null || (!podeEnterrarOuroNoPorto(jogadorId, posicao.portoId()) && !caixaStMaarten)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_ENTERRO_INVALIDO,
					"Ouro só pode ser enterrado no porto de origem do capitão (" + portoOrigem
							+ ") ou nos portos adicionais da habilidade");
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_ENTERRAR_OURO);
		int quantidade = quantidadeOuro(comando);
		if (quantidade <= 0) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_ENTERRO_INVALIDO,
					"Informe uma quantidade positiva de ouro a enterrar");
		}
		int taxaZona = caixaStMaarten ? 5 : 0;
		int aBordo = ouroDe(jogadorId);
		if (quantidade + taxaZona > aBordo) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro a bordo insuficiente para esconder no baú: pedido " + quantidade
							+ (taxaZona > 0 ? " + taxa " + taxaZona : "") + ", disponível " + aBordo);
		}
		int total = ouroEnterrado.getOrDefault(jogadorId, 0) + quantidade;
		ouroEnterrado.put(jogadorId, total);
		registrarMovimentoOuroEnterrado(jogadorId, "ENTERRO", quantidade, total);
		definirOuro(jogadorId, aBordo - quantidade - taxaZona);
		efeitosPersistentes.removerAcumularOuroQualquerPorto(jogadorId);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_ENTERRAR_OURO);
		int pontos = OuroEnterrado.pontosSecretos(total);
		boolean portoAdicional = !OuroEnterrado.podeEnterrar(posicao.portoId(), portoOrigem);
		registrarEventoPublico(jogadorId, "ENTERRO_OURO",
				"Anúncio público: enterro de ouro (quantia não revelada)");
		registrarMensagemPrivada(jogadorId, "Ouro enterrado: " + quantidade + "; total enterrado: " + total
				+ "; pontos secretos: " + pontos
				+ (portoAdicional ? "; porto adicional pela habilidade "
						+ HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL : ""));
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidadeEnterrada", BigDecimal.valueOf(quantidade))
				.put("ouroEnterrado", BigDecimal.valueOf(total))
				.put("pontosSecretos", BigDecimal.valueOf(pontos))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (portoAdicional) {
			extraBuilder.put("habilidade", HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL);
		}
		if (taxaZona > 0) {
			extraBuilder.put("taxaZona", BigDecimal.valueOf(taxaZona))
					.put("efeitoZona", ZONA_ST_MAARTEN);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		return new ResultadoAcao("Enterrou ouro no porto de origem (quantia não revelada)", extra, false);
	}

	private static int quantidadeOuro(ObjetoJson comando) {
		if (comando == null) {
			return 0;
		}
		for (String chave : List.of("quantidade", "quantidadeOuro", "quantia", "ouro", "valor")) {
			Optional<BigDecimal> numero = comando.getNumber(chave);
			if (numero.isPresent()) {
				return numero.get().intValue();
			}
			Optional<String> texto = comando.getString(chave);
			if (texto.isPresent()) {
				try {
					return new BigDecimal(texto.get().trim()).intValue();
				} catch (RuntimeException ignored) {
					// valor textual inválido é tratado como quantidade zero
				}
			}
		}
		return 0;
	}

	private void abrirAcaoPorto(String jogadorId, PosicaoNavio posicao) {
		finalizarAcaoPortoAtual();
		if (politicaRevelacaoPorto.revelarDemandaAoAbrir()) {
			tabuleiro.revelarDemanda(posicao.portoId());
		}
		revelarModificacaoDoPorto(posicao.portoId());
		acaoPortoAtual = new AcaoPorto(jogadorId, posicao.zonaId(), posicao.portoId());
	}

	private void revelarModificacaoDoPorto(String portoId) {
		if (tabuleiro == null || !politicaRevelacaoPorto.revelarModificacaoAoAbrir()) {
			return;
		}
		Porto porto = tabuleiro.porto(portoId);
		if (porto != null && porto.possuiModificacao()) {
			tabuleiro.revelarModificacao(portoId);
		}
	}

	private void finalizarAcaoPortoAtual() {
		if (acaoPortoAtual == null) {
			return;
		}
		for (AcaoPorto.ItemOferta item : acaoPortoAtual.fecharOferta()) {
			descartarCartaCargaSeCatalogo(item.id());
		}
		acaoPortoAtual = null;
		recrutamentoPendente = null;
	}

	private ResultadoAcao oferecerReacaoAcaoPorto(String alvoId, String portoId, String atividade,
			ObjetoJson comando, long sequencia) {
		if (decisaoEmAberto != null) {
			return null;
		}
		ReacaoAcaoPorto reacao = localizarReacaoAcaoPorto(alvoId);
		if (reacao == null) {
			return null;
		}
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		String descricao = reacao.estrategia().descricaoOferta(contexto, reacao.donoId(), alvoId,
				portoId, reacao.gloria());
		List<String> opcoes = reacao.estrategia().opcoesOferta(contexto, reacao.donoId(), alvoId,
				reacao.gloria());
		if (opcoes == null || opcoes.isEmpty()) {
			opcoes = List.of(EfeitoReacaoAcaoPorto.OPCAO_NAO_USAR, EfeitoReacaoAcaoPorto.OPCAO_USAR);
		}
		String idDecisao = DECISAO_GLORIA_REACAO_ACAO_PORTO + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, reacao.donoId(), descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaReacaoAcaoPorto(reacao.donoId(), alvoId,
						reacao.carta().id(), reacao.gloria(), portoId,
						atividade == null ? "" : atividade, sequencia,
						comando == null ? ObjetoJson.empty() : comando.copia()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
		ObjetoJson extra = extraPorto(ObjetoJson.builder()
				.put("escolhaPendente", true)
				.put("atividade", atividade == null ? "" : atividade)
				.build());
		return new ResultadoAcao("Ação de porto aguardando reação de carta", extra, false);
	}

	private ReacaoAcaoPorto localizarReacaoAcaoPorto(String alvoId) {
		if (preparacao == null || alvoId == null || !jogadores.contains(alvoId)) {
			return null;
		}
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		for (String donoId : jogadores) {
			if (donoId.equals(alvoId)) {
				continue;
			}
			List<Carta> mao = preparacao.cartasGloria(donoId);
			if (mao.size() > limiteMaoGloria(donoId)) {
				continue;
			}
			for (Carta carta : mao) {
				Gloria gloria = new Gloria(carta);
				if (!gloria.efeitoProvisorioAplicavel()) {
					continue;
				}
				Optional<EfeitoReacaoAcaoPorto> capacidade = RegistroEfeitos.PADRAO.gloria()
						.obter(gloria.efeitoCodigo(), EfeitoReacaoAcaoPorto.class);
				if (capacidade.isEmpty()) {
					continue;
				}
				EfeitoReacaoAcaoPorto estrategia = capacidade.get();
				if (!estrategia.reageA(contexto, donoId, alvoId, gloria)) {
					continue;
				}
				return new ReacaoAcaoPorto(carta, gloria, donoId, estrategia);
			}
		}
		return null;
	}

	private void continuarAcaoPortoAposReacao(String alvoId, String atividade, long sequencia,
			ObjetoJson comando) {
		if (atividade == null || atividade.isBlank() || turnoAtual == null
				|| !turnoAtual.jogadorId().equals(alvoId) || acaoPortoAtual == null
				|| !acaoPortoAtual.jogadorId().equals(alvoId)) {
			return;
		}
		executarAcaoPorto(alvoId, sequencia, comando == null ? ObjetoJson.empty() : comando.copia(), null);
	}

	private ObjetoJson servicosPortoJson() {
		return ObjetoJson.builder()
				.putStrings("atividades", List.of(AcaoPorto.ATIVIDADE_VENDER, AcaoPorto.ATIVIDADE_COMPRAR,
						AcaoPorto.ATIVIDADE_ESTALEIRO, AcaoPorto.ATIVIDADE_RECRUTAR,
						AcaoPorto.ATIVIDADE_MISSAO, AcaoPorto.ATIVIDADE_RUMOR,
						AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR, AcaoPorto.ATIVIDADE_ESPECIALISTA,
						AcaoPorto.ATIVIDADE_ENTERRAR_OURO))
				.putStrings("servicosEstaleiro", List.of(AcaoPorto.SERVICO_COMPRAR_NAVIO,
						AcaoPorto.SERVICO_REPARAR, AcaoPorto.SERVICO_MODIFICACAO,
						AcaoPorto.SERVICO_REATIVAR_CASCO, AcaoPorto.SERVICO_ARMA_ESPECIAL))
				.put("ordemVenda", "VENDER deve ser a primeira atividade, se houver venda")
				.build();
	}

	private ObjetoJson extraPorto(ObjetoJson detalhes) {
		return extraPortoCom(acaoPortoAtual.portoId(), acaoPortoAtual.zonaId(), detalhes);
	}

	private static ObjetoJson extraPortoCom(String portoId, String zonaId, ObjetoJson detalhes) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("porto", portoId)
				.put("zona", zonaId);
		if (detalhes != null) {
			for (String chave : detalhes.keys()) {
				builder.put(chave, detalhes.get(chave));
			}
		}
		return builder.build();
	}

	private void exigirAtividadeNaoUsada(String jogadorId, long sequencia, String chave) {
		if (acaoPortoAtual.utilizada(chave)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ATIVIDADE_REPETIDA,
					"Atividade já realizada nesta ação de porto: " + chave);
		}
	}

	private ResultadoAcao executarVendaPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		String portoId = posicao.portoId();
		if (acaoPortoAtual.vendasBloqueadas()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.VENDAS_BLOQUEADAS,
					"Não são permitidas novas vendas neste turno após a troca de demanda");
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_VENDER);
		EfeitoRumorAtivo casamento = efeitoRumorAtivo(jogadorId, EfeitoCarta.CASAMENTO);
		boolean aplicaCasamento = casamento != null && portoId.equals(portoDoLocal(casamento.rumor().local()));
		if (acaoPortoAtual.possuiAtividade() && !aplicaCasamento) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.VENDA_NAO_PRIMEIRA,
					"A venda, quando realizada, deve ser a primeira atividade da ação de porto");
		}
		List<String> ids = textoArrayOpcional(comando, "cargas");
		if (ids == null || ids.isEmpty()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.VENDA_INVALIDA,
					"Informe ao menos uma carga para vender em 'cargas'");
		}
		Map<String, Carga> porId = new LinkedHashMap<>();
		for (Carga carga : cargaDe(jogadorId)) {
			porId.put(carga.id(), carga);
		}
		Set<String> vendidasIds = new LinkedHashSet<>();
		List<Carga> vendidas = new ArrayList<>();
		Missao missaoAtivaVenda = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategiaAtivaVenda = registroMissao(missaoAtivaVenda);
		ContextoEfeitoPartida contextoAtivaVenda = estrategiaAtivaVenda == null ? null
				: new ContextoEfeitoPartida(this);
		for (String id : ids) {
			if (id == null || id.isBlank() || !vendidasIds.add(id)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.VENDA_INVALIDA,
						"Carga repetida ou inválida na venda: " + id);
			}
			Carga carga = porId.get(id);
			if (carga == null) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.VENDA_INVALIDA,
						"Carga não pertence ao jogador: " + id);
			}
			String motivoProtegida = estrategiaAtivaVenda == null ? ""
					: estrategiaAtivaVenda.motivoCargaNaoVendavel(contextoAtivaVenda, jogadorId,
							missaoAtivaVenda, carga.id());
			if (!motivoProtegida.isBlank()) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.VENDA_INVALIDA,
						motivoProtegida);
			}
			vendidas.add(carga);
		}
		OfertaVenda candidataVenda = localizarOfertaVenda(jogadorId);
		String mercadoriaDemanda = mercadoriaDaFicha(tabuleiro.demandaDe(portoId));
		int bonusCasamento = aplicaCasamento ? casamento.rumor().parametroInteiro("bonus-ouro", 0) : 0;
		String excecaoCasamento = aplicaCasamento ? casamento.rumor().metadado("excecao") : "";
		Missao missaoVenda = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.VENDA);
		EfeitoMissao estrategiaVenda = registroMissao(missaoVenda);
		ContextoEfeitoPartida contextoVenda = estrategiaVenda == null ? null
				: new ContextoEfeitoPartida(this);
		int bonusRumorTotal = 0;
		int emDemanda = 0;
		int total = 0;
		Rumor donaldo = rumorVisivelPorEfeito(jogadorId, EfeitoCarta.DONALDO_DOZE_BOLSOS);
		Especialista donaldoEspecialista = estadoRumores.especialistas(jogadorId).stream()
				.filter(especialista -> especialista.tipo() == TipoEspecialista.DONALDO_DOZE_BOLSOS)
				.findFirst().orElse(null);
		String donaldoId = donaldo != null ? donaldo.id()
				: donaldoEspecialista != null ? donaldoEspecialista.id() : "";
		boolean temDonaldo = !donaldoId.isBlank();
		TestePericia testeDonaldo = null;
		int bonusDonaldo = 0;
		String cargaPerdidaDonaldo = "";
		boolean donaldoEscolhaPendente = false;
		List<String> donaldoOpcoes = List.of();
		int bonusMissaoVenda = 0;
		int bonusAcucarTotal = 0;
		int bonusAcucarPorCarta = habilidadeAtiva(jogadorId, CargaExtraGratuitaPortoHabilidade.class)
				.map(ativa -> ativa.estrategia().ouroExtraPorAcucar(ativa.habilidade()))
				.orElse(0);
		boolean peritoConcluido = false;
		int cargasElegiveisMissao = 0;
		int valorPorCartaMissao = 0;
		boolean temAjusteVendaAditivo = false;
		List<ValorJson> detalhesVenda = new ArrayList<>();
		List<EfeitoVenda.ItemVenda> itensVenda = new ArrayList<>();
		int ouroBaseVenda = 0;
		for (Carga carga : vendidas) {
			Optional<EfeitoMissao.AjusteVenda> ajusteVenda = estrategiaVenda == null ? Optional.empty()
					: estrategiaVenda.ajusteVenda(contextoVenda, jogadorId, missaoVenda, portoId,
							carga.mercadoria(), carga.id());
			boolean elegivelPerito = ajusteVenda.map(EfeitoMissao.AjusteVenda::substituiPreco).orElse(false);
			boolean ajusteAditivoMissao = ajusteVenda.isPresent() && !elegivelPerito;
			boolean casaDemanda = !elegivelPerito && !mercadoriaDemanda.isEmpty()
					&& mercadoriaDemanda.equalsIgnoreCase(carga.mercadoria());
			int precoBasePorto;
			if (casaDemanda && jogadorNaZona(jogadorId, ZONA_HAVANA) && !ehPirata(jogadorId)) {
				precoBasePorto = 7;
			} else {
				precoBasePorto = RegrasComercioPorto.precoVendaBase(casaDemanda);
			}
			if (!casaDemanda && jogadorNaZona(jogadorId, ZONA_NASSAU)) {
				precoBasePorto = Math.min(precoBasePorto, 2);
			}
			ouroBaseVenda += precoBasePorto;
			int preco;
			if (elegivelPerito) {
				preco = ajusteVenda.get().valor();
				peritoConcluido = true;
				cargasElegiveisMissao++;
				valorPorCartaMissao = preco;
			} else {
				preco = precoBasePorto;
			}
			int bonusCarga = bonusCasamento > 0
					&& !mercadoriaIsenta(carga.mercadoria(), excecaoCasamento) ? bonusCasamento : 0;
			preco += bonusCarga;
			bonusRumorTotal += bonusCarga;
			int bonusMissaoCarga = 0;
			if (ajusteAditivoMissao) {
				bonusMissaoCarga = ajusteVenda.get().valor();
				preco += bonusMissaoCarga;
				bonusMissaoVenda += bonusMissaoCarga;
				temAjusteVendaAditivo = true;
			}
			int bonusAcucarCarga = 0;
			if (bonusAcucarPorCarta > 0 && "ACUCAR".equalsIgnoreCase(carga.mercadoria())) {
				bonusAcucarCarga = bonusAcucarPorCarta;
				preco += bonusAcucarCarga;
				bonusAcucarTotal += bonusAcucarCarga;
			}
			if (casaDemanda) {
				emDemanda++;
			}
			total += preco;
			itensVenda.add(new EfeitoVenda.ItemVenda(carga.id(), preco));
			ObjetoJson.Builder detalheCarga = ObjetoJson.builder()
					.put("id", carga.id())
					.put("mercadoria", carga.mercadoria())
					.put("preco", BigDecimal.valueOf(preco))
					.put("bonusRumor", BigDecimal.valueOf(bonusCarga))
					.put("bonusMissao", BigDecimal.valueOf(bonusMissaoCarga))
					.put("emDemanda", casaDemanda);
			if (bonusAcucarCarga > 0) {
				detalheCarga.put("bonusAcucar", BigDecimal.valueOf(bonusAcucarCarga));
			}
			detalhesVenda.add(detalheCarga.build());
		}
		EfeitoMissao.OfertaConclusaoVenda ofertaConclusaoVenda = null;
		if (missaoVenda != null && temAjusteVendaAditivo && bonusMissaoVenda > 0
				&& estrategiaVenda != null) {
			ofertaConclusaoVenda = estrategiaVenda.ofertaConclusaoVenda(contextoVenda, jogadorId,
					missaoVenda, portoId, bonusMissaoVenda).orElse(null);
		}
		List<Carga> restantes = new ArrayList<>();
		for (Carga carga : cargaDe(jogadorId)) {
			if (!vendidasIds.contains(carga.id())) {
				restantes.add(carga);
			}
		}
		definirCarga(jogadorId, restantes);
		BonusEspecialistaVenda bonusVendaEspecialista = bonusEspecialistaVenda(jogadorId);
		if (bonusVendaEspecialista.valor() > 0) {
			total += bonusVendaEspecialista.valor();
		}
		ReacaoTeste ofertaReacaoDonaldo = null;
		if (temDonaldo) {
			testeDonaldo = executarTestePericia(jogadorId, Pericia.INFLUENCIA, "RUMOR:" + donaldoId);
			if (testeDonaldo.sucesso()) {
				bonusDonaldo = Math.max(0, testeDonaldo.sucessos());
				total += bonusDonaldo;
			} else {
				ofertaReacaoDonaldo = localizarReacaoTeste(jogadorId, testeDonaldo);
				if (ofertaReacaoDonaldo != null) {
					abrirDecisaoReacaoTeste(jogadorId, ofertaReacaoDonaldo,
							new ContinuacaoDecisao.ContinuacaoGloriaReacaoVendaDonaldo(jogadorId,
									ofertaReacaoDonaldo.carta().id(), ofertaReacaoDonaldo.gloria(),
									donaldoId, testeDonaldo));
				}
			}
		}
		int ouroDepois = ouroDe(jogadorId) + total;
		definirOuro(jogadorId, ouroDepois);
		for (Carga carga : vendidas) {
			descartarCartaCargaSeCatalogo(carga.id());
			removerOrigemCarga(jogadorId, carga.id());
		}
		if (ofertaReacaoDonaldo == null && testeDonaldo != null && !testeDonaldo.sucesso()) {
			List<Carga> cargasRestantes = cargaDe(jogadorId);
			if (cargasRestantes.size() == 1) {
				Carga perdida = cargasRestantes.get(0);
				definirCarga(jogadorId, List.of());
				if (preparacao != null) {
					descartarCartaCargaSeCatalogo(perdida.id());
				}
				cargaPerdidaDonaldo = perdida.id();
				registrarMensagemPrivada(jogadorId,
						"Donaldo Doze Bolsos: falha no teste de Influência; carga perdida " + perdida.id());
			} else if (!cargasRestantes.isEmpty()) {
				donaldoOpcoes = cargasRestantes.stream().map(Carga::id).toList();
				donaldoEscolhaPendente = true;
				String idDecisao = "DONALDO_CARGA_" + (proximoIdDecisao++);
				abrirDecisaoTipada(idDecisao, jogadorId,
						"Donaldo Doze Bolsos: falha no teste de Influência; escolha uma carga para perder",
						donaldoOpcoes,
						new ContinuacaoDecisao.ContinuacaoDonaldoCarga(jogadorId, donaldoId),
						AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			}
		}
		boolean missaoVendaConcluida = false;
		ResultadoConclusaoMissao resultadoConclusaoVenda = null;
		if (missaoVenda != null && peritoConcluido) {
			resultadoConclusaoVenda = aplicarConclusaoMissao(missaoVenda, jogadorId, 0);
			missaoVendaConcluida = true;
		} else if (missaoVenda != null && temAjusteVendaAditivo && ofertaConclusaoVenda == null) {
			resultadoConclusaoVenda = aplicarConclusaoMissao(missaoVenda, jogadorId, 0);
			missaoVendaConcluida = true;
		}
		boolean gloriaGanha = false;
		if (emDemanda >= 3) {
			concederGloriaPublica(jogadorId, MotivoGloria.VENDA_DEMANDA);
			gloriaGanha = true;
		}
		boolean demandaTrocada = false;
		if (politicaRevelacaoPorto.revelarDemandaNaVenda() && !tabuleiro.demandaRevelada(portoId)) {
			tabuleiro.revelarDemanda(portoId);
		}
		if (emDemanda > 0) {
			Optional<Ficha> nova = preparacao.trocarDemandaDoPorto(portoId);
			tabuleiro.substituirDemanda(portoId, nova.orElse(null));
			tabuleiro.definirReserva("demandas", preparacao.demandasReserva().size());
			acaoPortoAtual.bloquearVendas();
			demandaTrocada = true;
			String mercadoriaNova = mercadoriaDaFicha(tabuleiro.demandaDe(portoId));
			registrarEventoPublico(jogadorId, EVENTO_DEMANDA_TROCADA,
					"Demanda trocada no porto " + nomePorto(portoId)
							+ (mercadoriaNova.isBlank() ? "" : ": agora " + mercadoriaNova));
		}
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_VENDER);
		OfertaVenda ofertaVenda = null;
		EfeitoVenda.Venda dadosVenda = new EfeitoVenda.Venda(portoId, itensVenda);
		if (decisaoEmAberto == null && !itensVenda.isEmpty() && candidataVenda != null) {
			ContextoEfeitoPartida contextoOferta = new ContextoEfeitoPartida(this);
			List<String> opcoesVenda = candidataVenda.estrategia().opcoesOferta(contextoOferta, jogadorId,
					candidataVenda.gloria(), dadosVenda);
			if (opcoesVenda == null || opcoesVenda.isEmpty()) {
				opcoesVenda = List.of(EfeitoVenda.OPCAO_NAO_USAR, EfeitoVenda.OPCAO_USAR);
			}
			String descricaoVenda = candidataVenda.estrategia().descricaoOferta(contextoOferta, jogadorId,
					candidataVenda.gloria(), dadosVenda);
			String idDecisao = DECISAO_GLORIA_CONTRABANDO_VENDA + (proximoIdDecisao++);
			abrirDecisaoTipada(idDecisao, jogadorId, descricaoVenda, opcoesVenda, List.of(),
					new ContinuacaoDecisao.ContinuacaoGloriaContrabandoVenda(jogadorId,
							candidataVenda.carta().id(), candidataVenda.gloria(), dadosVenda, ouroBaseVenda),
					ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			ofertaVenda = candidataVenda;
		}
		Carta cartaMotim = null;
		if (ofertaVenda == null && decisaoEmAberto == null) {
			cartaMotim = oferecerGloriaRecebimentoOuro(jogadorId,
					EfeitoRecebimentoOuro.Origem.VENDA, ouroBaseVenda).orElse(null);
		}
		boolean decisaoConclusaoVendaAberta = false;
		if (!missaoVendaConcluida && ofertaConclusaoVenda != null && missaoVenda != null
				&& missaoVenda.reivindicadaPor(jogadorId)
				&& missaoVenda.status() == Missao.Status.REIVINDICADA
				&& decisaoEmAberto == null) {
			abrirDecisaoTipada(DECISAO_MISSAO_CONCLUIR_VENDA + (proximoIdDecisao++), jogadorId,
					ofertaConclusaoVenda.descricao(), ofertaConclusaoVenda.opcoes(), List.of(),
					new ContinuacaoDecisao.ContinuacaoMissaoConcluirVenda(jogadorId, missaoVenda.id(),
							portoId, ofertaConclusaoVenda),
					ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			decisaoConclusaoVendaAberta = true;
		}
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargasVendidas", ListaJson.of(detalhesVenda.toArray(ValorJson[]::new)))
				.put("totalOuros", BigDecimal.valueOf(total))
				.put("ouroBase", BigDecimal.valueOf(ouroBaseVenda))
				.put("cartasEmDemanda", BigDecimal.valueOf(emDemanda))
				.put("bonusRumor", BigDecimal.valueOf(bonusRumorTotal))
				.put("gloriaGanha", gloriaGanha)
				.put("demandaTrocada", demandaTrocada)
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (bonusMissaoVenda > 0) {
			extraBuilder.put("bonusMissao", BigDecimal.valueOf(bonusMissaoVenda));
			if (missaoVenda != null) {
				extraBuilder.put("missaoBonus", missaoVenda.id());
			}
		}
		if (bonusVendaEspecialista.valor() > 0) {
			extraBuilder.put("bonusComissario", BigDecimal.valueOf(bonusVendaEspecialista.valor()))
					.put("especialistaVenda", bonusVendaEspecialista.tipo());
		}
		if (ofertaVenda != null) {
			extraBuilder.put("escolhaPendente", true)
					.put("ofertaVenda", ofertaVenda.gloria().efeitoCodigo())
					.put("cartaOfertada", ofertaVenda.carta().id());
		}
		if (cartaMotim != null) {
			extraBuilder.put("escolhaPendente", true)
					.put("gloriaMotim", nomeCartaGloria(new Gloria(cartaMotim)))
					.put("cartaOfertada", cartaMotim.id());
		}
		if (bonusAcucarTotal > 0) {
			extraBuilder.put("bonusAcucar", BigDecimal.valueOf(bonusAcucarTotal))
					.put("habilidade", HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR);
		}
		if (missaoVendaConcluida && missaoVenda != null && resultadoConclusaoVenda != null) {
			extraBuilder.put("sucesso", true);
			preencherConclusaoMissao(extraBuilder, missaoVenda, resultadoConclusaoVenda, jogadorId);
			if (estrategiaVenda != null) {
				estrategiaVenda.camposConclusaoMissao(extraBuilder, missaoVenda);
			}
		}
		if (decisaoConclusaoVendaAberta) {
			extraBuilder.put("escolhaPendente", true).put("missaoDecisao", missaoVenda.id());
		}
		if (testeDonaldo != null) {
			extraBuilder.put("testeDonaldo", testeDonaldo.paraJson())
					.put("bonusDonaldo", BigDecimal.valueOf(bonusDonaldo))
					.put("efeitoRumor", EfeitoCarta.DONALDO_DOZE_BOLSOS);
		}
		if (!cargaPerdidaDonaldo.isEmpty()) {
			extraBuilder.put("cargaPerdida", cargaPerdidaDonaldo);
		}
		if (donaldoEscolhaPendente) {
			extraBuilder.put("escolhaPendente", true).putStrings("opcoes", donaldoOpcoes);
		}
		if (ofertaReacaoDonaldo != null) {
			extraBuilder.put("escolhaPendente", true)
					.put("reacaoGloria", ofertaReacaoDonaldo.gloria().efeitoCodigo());
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		String detalhe = "Vendeu " + vendidas.size() + " carga(s) no porto " + portoId + " (" + total
				+ " ouros)";
		if (bonusRumorTotal > 0) {
			detalhe += " — bônus de casamento: +" + bonusRumorTotal + " ouros";
		}
		if (bonusMissaoVenda > 0) {
			detalhe += " — bônus do " + nomeMissaoTexto(missaoVenda) + ": +" + bonusMissaoVenda + " ouros";
		}
		if (peritoConcluido && missaoVenda != null) {
			detalhe += " — " + nomeMissaoTexto(missaoVenda) + ": " + cargasElegiveisMissao
					+ " carta(s) elegível(is) a " + valorPorCartaMissao + " ouros cada";
			if (vendidas.size() > cargasElegiveisMissao) {
				detalhe += "; outras cargas ao preço normal";
			}
		}
		if (bonusVendaEspecialista.valor() > 0) {
			detalhe += " — bônus do " + bonusVendaEspecialista.rotulo() + ": +"
					+ bonusVendaEspecialista.valor() + " ouros";
		}
		if (ofertaVenda != null) {
			detalhe += " — " + ofertaVenda.estrategia().nomeCarta(ofertaVenda.gloria())
					+ ": venda concluída; aguardando decisão de uso da carta";
		}
		if (cartaMotim != null) {
			detalhe += " — " + nomeCartaGloria(new Gloria(cartaMotim)) + ": recebimento de "
					+ ouroBaseVenda + " ouros de ouro base; aguardando decisão";
		}
		if (bonusAcucarTotal > 0) {
			detalhe += " — bônus de açúcar: +" + bonusAcucarTotal + " ouros";
		}
		if (decisaoConclusaoVendaAberta) {
			detalhe += " — " + nomeMissaoTexto(missaoVenda)
					+ ": escolha concluir a missão ou continuar vendendo";
		}
		if (missaoVendaConcluida) {
			detalhe += " — " + nomeMissaoTexto(missaoVenda) + " concluída";
		}
		if (bonusDonaldo > 0) {
			detalhe += " — bônus de Donaldo Doze Bolsos: +" + bonusDonaldo + " ouros";
		}
		if (!cargaPerdidaDonaldo.isEmpty()) {
			detalhe += " — Donaldo Doze Bolsos: carga perdida " + cargaPerdidaDonaldo;
		}
		if (donaldoEscolhaPendente) {
			detalhe += " — Donaldo Doze Bolsos: escolha uma carga para perder";
		}
		if (gloriaGanha) {
			detalhe += " — glória +1 e carta de glória (venda em demanda)";
		}
		if (ofertaReacaoDonaldo != null) {
			detalhe += " — Donaldo Doze Bolsos: oferta de reação à falha no teste de Influência";
		}
		return new ResultadoAcao(detalhe, extra, false);
	}

	/**
	 * Bônus de venda oferecido pelos especialistas do jogador, aplicado uma vez
	 * por operação de venda. Entre especialistas com o mesmo passivo (ou cópias
	 * do mesmo tipo), vale o maior bônus sem acumular.
	 */
	private BonusEspecialistaVenda bonusEspecialistaVenda(String jogadorId) {
		BonusEspecialistaVenda melhor = BonusEspecialistaVenda.NENHUM;
		for (Especialista especialista : especialistasDe(jogadorId)) {
			if (!especialista.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoVendaEspecialista> capacidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), EfeitoVendaEspecialista.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			int bonus = capacidade.get().bonusVenda(contextoEspecialista, jogadorId, especialista);
			if (bonus > melhor.valor()) {
				melhor = new BonusEspecialistaVenda(bonus, capacidade.get().rotuloVenda(),
						especialista.tipo().name());
			}
		}
		return melhor;
	}

	private OfertaVenda localizarOfertaVenda(String jogadorId) {
		if (preparacao == null || jogadorId == null) {
			return null;
		}
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		if (mao.size() > limiteMaoGloria(jogadorId)) {
			return null;
		}
		for (Carta carta : mao) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel() || !gloria.podeSerUsadaEm(ContextoUso.FORA_COMBATE)) {
				continue;
			}
			Optional<EfeitoVenda> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoVenda.class);
			if (capacidade.isPresent()) {
				return new OfertaVenda(carta, gloria, capacidade.get());
			}
		}
		return null;
	}

	private Optional<Carta> oferecerGloriaRecebimentoOuro(String jogadorId,
			EfeitoRecebimentoOuro.Origem origem, int ouroBase) {
		return oferecerGloriaRecebimentoOuro(jogadorId, origem, ouroBase, "", List.of());
	}

	private Optional<Carta> oferecerGloriaRecebimentoOuro(String jogadorId,
			EfeitoRecebimentoOuro.Origem origem, int ouroBase, String nacaoVitoria,
			List<EfeitoPosBatalha.Momento> momentosVencedor) {
		if (preparacao == null || encerrada || jogadorId == null || origem == null
				|| ouroBase < 0 || !jogadores.contains(jogadorId) || capitaesMortos.contains(jogadorId)
				|| decisaoEmAberto != null) {
			return Optional.empty();
		}
		if (preparacao.cartasGloria(jogadorId).size() > limiteMaoGloria(jogadorId)) {
			return Optional.empty();
		}
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		EfeitoRecebimentoOuro.Recebimento recebimento = new EfeitoRecebimentoOuro.Recebimento(origem,
				ouroBase);
		for (Carta carta : new ArrayList<>(preparacao.cartasGloria(jogadorId))) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoRecebimentoOuro> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoRecebimentoOuro.class);
			if (capacidade.isEmpty() || !capacidade.get().seAplica(contexto, jogadorId, gloria,
					recebimento)) {
				continue;
			}
			String idDecisao = DECISAO_GLORIA_MOTIM + (proximoIdDecisao++);
			String descricao = capacidade.get().descricaoOferta(contexto, jogadorId, gloria, recebimento);
			List<String> opcoes = capacidade.get().opcoesOferta(contexto, jogadorId, gloria, recebimento);
			abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(),
					new ContinuacaoDecisao.ContinuacaoGloriaMotim(jogadorId, carta.id(), gloria, origem,
							ouroBase, nacaoVitoria, momentosVencedor),
					ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			return Optional.of(carta);
		}
		return Optional.empty();
	}

	private void executarGloriaContrabandoVenda(
			ContinuacaoDecisao.ContinuacaoGloriaContrabandoVenda escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || EfeitoVenda.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nome
					+ ": oferta recusada; carta mantida na mão e venda sem o efeito");
			versao++;
			oferecerGloriaRecebimentoOuro(jogadorId, EfeitoRecebimentoOuro.Origem.VENDA,
					escolha.ouroBaseVenda());
			return;
		}
		if (!EfeitoVenda.OPCAO_USAR.equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(escolha.cartaId()))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"A carta " + escolha.cartaId() + " não está mais na mão de " + jogadorId);
		}
		EfeitoVenda estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoVenda.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de venda não disponível: " + gloria.efeitoCodigo()));
		EfeitoVenda.Resultado resultado = estrategia.aplicar(new ContextoEfeitoPartida(this), jogadorId,
				gloria, escolha.venda());
		preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
				.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		String detalhe = resultado.detalhe();
		ObjetoJson extra = mesclarExtra(resultado.extra(), ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("porto", escolha.venda().portoId())
				.put("cargasVendidas", BigDecimal.valueOf(escolha.venda().cargasVendidas()))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.build());
		estadoRumores.definirResolucaoGloria(jogadorId,
				new ResolucaoGloria(escolha.cartaId(), nome, gloria.efeitoCodigo(), detalhe, false, extra));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(),
				detalhe, extra));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
		oferecerGloriaRecebimentoOuro(jogadorId, EfeitoRecebimentoOuro.Origem.VENDA,
				escolha.ouroBaseVenda());
	}

	private void executarGloriaMotim(ContinuacaoDecisao.ContinuacaoGloriaMotim escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(escolha.cartaId()))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"A carta " + escolha.cartaId() + " não está mais na mão de " + jogadorId);
		}
		EfeitoRecebimentoOuro estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoRecebimentoOuro.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de recebimento de ouro não disponível: " + gloria.efeitoCodigo()));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		EfeitoRecebimentoOuro.Recebimento recebimento = new EfeitoRecebimentoOuro.Recebimento(
				escolha.origem(), escolha.ouroBase());
		EfeitoRecebimentoOuro.Resultado resultado = estrategia.aplicarEscolha(contexto, jogadorId, gloria,
				opcao == null ? "" : opcao.trim(), recebimento);
		preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
				.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		ObjetoJson extra = mesclarExtra(resultado.extra(), ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("origem", escolha.origem().name())
				.put("ouroBase", BigDecimal.valueOf(escolha.ouroBase()))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.build());
		String detalhe = resultado.detalhe().isBlank() ? nome : resultado.detalhe();
		estadoRumores.definirResolucaoGloria(jogadorId,
				new ResolucaoGloria(escolha.cartaId(), nome, gloria.efeitoCodigo(), detalhe, false, extra));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(),
				detalhe, extra));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
		oferecerOfertasPosAtaqueAposMotim(escolha);
	}

	private void oferecerOfertasPosAtaqueAposMotim(ContinuacaoDecisao.ContinuacaoGloriaMotim escolha) {
		if (escolha.momentosVencedor().isEmpty()) {
			return;
		}
		String nacaoTexto = escolha.nacaoVitoria();
		Nacao nacao = null;
		if (!nacaoTexto.isBlank()) {
			try {
				nacao = Nacao.valueOf(nacaoTexto);
			} catch (IllegalArgumentException ignorada) {
				nacao = null;
			}
		}
		if (nacao != null && nacao != Nacao.DESCONHECIDA) {
			oferecerGloriaVitoriaAlheia(escolha.jogadorId(), nacao,
					EfeitoRecompensaVitoriaGloria.Origem.ATAQUE_MERCANTE,
					escolha.momentosVencedor());
		}
		for (EfeitoPosBatalha.Momento momento : escolha.momentosVencedor()) {
			if (oferecerGloriaPosBatalha(escolha.jogadorId(), momento, null)) {
				break;
			}
		}
	}

	private void perderCargaDonaldo(String jogadorId, String rumorId, String cargaId) {
		List<Carga> cargas = new ArrayList<>(cargaDe(jogadorId));
		Carga removida = cargas.stream().filter(carga -> carga.id().equals(cargaId)).findFirst().orElse(null);
		if (removida == null) {
			return;
		}
		cargas.remove(removida);
		definirCarga(jogadorId, cargas);
		if (preparacao != null) {
			descartarCartaCargaSeCatalogo(removida.id());
		}
		registrarMensagemPrivada(jogadorId, "Rumor " + rumorId
				+ " (Donaldo Doze Bolsos): carga perdida " + removida.id());
	}

	private ResultadoAcao executarCompraPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		String portoId = posicao.portoId();
		Missao missaoCarga = missaoAtivaDoJogador(jogadorId);
		if (missaoCarga != null && capacidadeDeCarga(jogadorId) > 0
				&& capacidadeCargaDisponivel(jogadorId) <= 0) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
					nomeMissaoTexto(missaoCarga)
							+ ": a carga especial da missão ocupa toda a capacidade do porão; "
							+ "não é possível carregar outras cargas");
		}
		if (!acaoPortoAtual.compraEmAndamento()) {
			exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_COMPRAR);
			if (comando.contains("cargas")) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
						"Consulte a oferta antes de escolher as cargas");
			}
			Rumor milhares = efeitoRumorTurnoNoPorto(jogadorId,
					EfeitoCarta.MILHARES_DE_PRODUTOS, portoId);
			Optional<HabilidadeCapitao> habilidadeOfertaExtra = habilidadeOfertaCompraAdicional(jogadorId,
					portoId);
			int tamanho = (milhares != null ? milhares.parametroInteiro("quantidade", 5)
					: tamanhoOfertaCompra(jogadorId, portoId))
					+ (habilidadeOfertaExtra.isPresent() ? 1 : 0);
			List<AcaoPorto.ItemOferta> oferta = new ArrayList<>(
					montarOfertaCompra(portoId, tamanho, milhares != null));
			acaoPortoAtual.abrirOferta(oferta);
			if (habilidadeOfertaExtra.isPresent()) {
				String detalhe = "Habilidade do capitão " + habilidadeOfertaExtra.get().codigo()
						+ ": oferta de compra com uma carta adicional em " + portoId;
				registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalhe);
				registrarMensagemPrivada(jogadorId, detalhe);
			}
			return consultaAbertaResultado(portoId,
					habilidadeOfertaExtra.map(HabilidadeCapitao::codigo).orElse(""),
					milhares == null ? "" : EfeitoCarta.MILHARES_DE_PRODUTOS);
		}
		if (comando.getBoolean("rerrolar").orElse(false)
				|| "RERROLAR".equalsIgnoreCase(comando.getString("operacao").map(String::trim).orElse(""))) {
			return executarRerolarOfertaCompra(jogadorId, sequencia, portoId);
		}
		if (!comando.contains("cargas")) {
			return consultaAbertaResultado(portoId);
		}
		List<String> ids = textoArrayOpcional(comando, "cargas");
		if (ids == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
					"Lista 'cargas' deve conter identificações de cartas");
		}
		List<AcaoPorto.ItemOferta> oferta = acaoPortoAtual.ofertaAberta().orElse(List.of());
		Map<String, AcaoPorto.ItemOferta> itens = new LinkedHashMap<>();
		for (AcaoPorto.ItemOferta item : oferta) {
			itens.put(item.id(), item);
		}
		Set<String> escolhidosIds = new LinkedHashSet<>();
		List<AcaoPorto.ItemOferta> escolhidos = new ArrayList<>();
		for (String id : ids) {
			if (id == null || id.isBlank() || !escolhidosIds.add(id)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
						"Carga repetida ou inválida na compra: " + id);
			}
			AcaoPorto.ItemOferta item = itens.get(id);
			if (item == null) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
						"Carga não está na oferta consultada: " + id);
			}
			escolhidos.add(item);
		}
		int capacidadeCarga = capacidadeCargaDisponivel(jogadorId);
		int cargaAtual = cargaDe(jogadorId).size();
		if (cargaAtual + escolhidos.size() > capacidadeCarga) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
					"Carga selecionada excede a capacidade do navio: " + (cargaAtual + escolhidos.size())
							+ " de " + capacidadeCarga + " (já a bordo: " + cargaAtual + ")");
		}
		Map<String, Integer> quantidadeOferta = new LinkedHashMap<>();
		for (AcaoPorto.ItemOferta item : oferta) {
			quantidadeOferta.merge(item.mercadoria(), 1, Integer::sum);
		}
		Map<String, Integer> quantidadeCompra = new LinkedHashMap<>();
		for (AcaoPorto.ItemOferta item : escolhidos) {
			quantidadeCompra.merge(item.mercadoria(), 1, Integer::sum);
		}
		EfeitoRumorAtivo grandeSuprimento = efeitoRumorAtivo(jogadorId, EfeitoCarta.GRANDE_SUPRIMENTO);
		boolean aplicaGrandeSuprimento = grandeSuprimento != null
				&& portoId.equals(portoDoLocal(grandeSuprimento.rumor().local()));
		int custoGrandeSuprimento = aplicaGrandeSuprimento
				? grandeSuprimento.rumor().parametroInteiro("custo-por-carta", 1) : 0;
		int total = 0;
		int descontoZona = 0;
		int itensNormais = 0;
		List<ValorJson> detalhesCompra = new ArrayList<>();
		for (AcaoPorto.ItemOferta item : escolhidos) {
			int qtdOferta = quantidadeOferta.getOrDefault(item.mercadoria(), 0);
			int qtdCompra = quantidadeCompra.getOrDefault(item.mercadoria(), 0);
			int preco = aplicaGrandeSuprimento ? custoGrandeSuprimento
					: interpretacaoPreco.precoUnitario(qtdOferta, qtdCompra);
			if (jogadorNaZona(jogadorId, ZONA_NASSAU)) {
				preco = Math.min(preco, 2);
			}
			itensNormais++;
			if (preco > descontoZona) {
				descontoZona = preco;
			}
			total += preco;
			detalhesCompra.add(ObjetoJson.builder()
					.put("id", item.id())
					.put("mercadoria", item.mercadoria())
					.put("quantidadeNaOferta", BigDecimal.valueOf(qtdOferta))
					.put("quantidadeComprada", BigDecimal.valueOf(qtdCompra))
					.put("precoUnitario", BigDecimal.valueOf(preco))
					.build());
		}
		if (jogadorNaZona(jogadorId, ZONA_CARTAGENA) && itensNormais >= 3 && descontoZona > 0) {
			total = Math.max(0, total - descontoZona);
		} else {
			descontoZona = 0;
		}
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (total > disponivel) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente para a compra: custo " + total + ", disponível " + disponivel);
		}
		int ouroDepois = debitarOuroNoPorto(jogadorId, total);
		List<Carga> carga = new ArrayList<>(cargaDe(jogadorId));
		for (AcaoPorto.ItemOferta item : escolhidos) {
			carga.add(new Carga(item.id(), item.mercadoria()));
			registrarOrigemCarga(jogadorId, item.id(), portoId);
		}
		definirCarga(jogadorId, carga);
		for (AcaoPorto.ItemOferta item : acaoPortoAtual.fecharOferta()) {
			if (!escolhidosIds.contains(item.id())) {
				descartarCartaCargaSeCatalogo(item.id());
			}
		}
		ultimaCompraPorJogador.put(jogadorId,
				new UltimaCompra(portoId, turnosJogados.getOrDefault(jogadorId, 0)));
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_COMPRAR);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("consulta", false)
				.put("cargasCompradas", ListaJson.of(detalhesCompra.toArray(ValorJson[]::new)))
				.put("totalOuros", BigDecimal.valueOf(total))
				.put("interpretacaoPreco", interpretacaoPreco.name())
				.put("ouro", BigDecimal.valueOf(ouroDepois));
		if (descontoZona > 0) {
			extraBuilder.put("descontoZona", BigDecimal.valueOf(descontoZona))
					.put("efeitoZona", ZONA_CARTAGENA);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		String detalhe = "Comprou " + escolhidos.size() + " carga(s) no porto " + portoId;
		if (total > 0) {
			detalhe += " (" + total + " ouros)";
		}
		return new ResultadoAcao(detalhe, extra, false);
	}

	/**
	 * Habilidades que ampliam a oferta de compra em uma carta de carga do
	 * baralho, comprável pelas regras e preços normais:
	 * {@code CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR} em porto francês
	 * (D-77) e {@code COMPRAR_CARGA_EXTRA_PORTO_INGLES} em porto inglês (D-78).
	 */
	private Optional<HabilidadeCapitao> habilidadeOfertaCompraAdicional(String jogadorId, String portoId) {
		Optional<HabilidadeAtiva<CargaExtraGratuitaPortoHabilidade>> francesa = habilidadeAtiva(jogadorId,
				CargaExtraGratuitaPortoHabilidade.class);
		if (francesa.isPresent() && francesa.get().estrategia().portoElegivel(contextoHabilidadeCapitao,
				francesa.get().habilidade(), portoId)) {
			return Optional.of(francesa.get().habilidade());
		}
		Optional<HabilidadeAtiva<CompraCargaExtraPortoHabilidade>> inglesa = habilidadeAtiva(jogadorId,
				CompraCargaExtraPortoHabilidade.class);
		if (inglesa.isPresent() && inglesa.get().estrategia().portoElegivel(contextoHabilidadeCapitao,
				inglesa.get().habilidade(), portoId)) {
			return Optional.of(inglesa.get().habilidade());
		}
		return Optional.empty();
	}

	private ResultadoAcao executarRerolarOfertaCompra(String jogadorId, long sequencia, String portoId) {
		if (!jogadorNaZona(jogadorId, ZONA_SANTO_DOMINGO)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_INVALIDA,
					"Rerrolar a oferta de compra só é possível em Santo Domingo");
		}
		if (acaoPortoAtual.ofertaRerrolada()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
					"A oferta de compra já foi rerrolada nesta ação de porto");
		}
		int custo = 1;
		if (saldoDisponivelNoPorto(jogadorId) < custo) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente para rerrolar a oferta: custo " + custo);
		}
		debitarOuroNoPorto(jogadorId, custo);
		for (AcaoPorto.ItemOferta item : acaoPortoAtual.fecharOferta()) {
			descartarCartaCargaSeCatalogo(item.id());
		}
		int tamanho = 6 + (habilidadeOfertaCompraAdicional(jogadorId, portoId).isPresent() ? 1 : 0);
		List<AcaoPorto.ItemOferta> nova = montarOfertaCompra(portoId, tamanho);
		acaoPortoAtual.abrirOferta(nova);
		acaoPortoAtual.marcarOfertaRerrolada();
		ObjetoJson extra = extraPorto(ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("consulta", true)
				.put("rerolada", true)
				.put("custoRerrolar", BigDecimal.valueOf(custo))
				.put("tamanhoOferta", BigDecimal.valueOf(nova.size()))
				.put("interpretacaoPreco", interpretacaoPreco.name())
				.put("oferta", ofertaJson(nova))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.build());
		return new ResultadoAcao("Oferta de compra rerrolada em " + portoId, extra, false);
	}

	private ResultadoAcao consultaAbertaResultado(String portoId) {
		return consultaAbertaResultado(portoId, "");
	}

	private ResultadoAcao consultaAbertaResultado(String portoId, String habilidadeOfertaExtra) {
		return consultaAbertaResultado(portoId, habilidadeOfertaExtra, "");
	}

	private ResultadoAcao consultaAbertaResultado(String portoId, String habilidadeOfertaExtra,
			String efeitoRumor) {
		List<AcaoPorto.ItemOferta> oferta = acaoPortoAtual.ofertaAberta().orElse(List.of());
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_COMPRAR)
				.put("consulta", true)
				.put("tamanhoOferta", BigDecimal.valueOf(oferta.size()))
				.put("interpretacaoPreco", interpretacaoPreco.name())
				.put("oferta", ofertaJson(oferta));
		if (!efeitoRumor.isBlank()) {
			extraBuilder.put("efeitoRumor", efeitoRumor);
		}
		if (habilidadeOfertaExtra != null && !habilidadeOfertaExtra.isBlank()) {
			extraBuilder.put("habilidade", habilidadeOfertaExtra);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		return new ResultadoAcao("Consulta de compra secreta no porto " + portoId, extra, false);
	}

	private int tamanhoOfertaCompra(String jogadorId, String portoId) {
		String zona = zonaDoPorto(portoId);
		if (zonaOficial(zona)) {
			if (ZONA_CARACAS.equals(zona)) {
				return 8;
			}
			if (ZONA_ST_MAARTEN.equals(zona)) {
				return capitaoHolandes(jogadorId) ? 8 : 7;
			}
			if (ZONA_SANTO_DOMINGO.equals(zona)) {
				return 6;
			}
		}
		UltimaCompra ultima = ultimaCompraPorJogador.get(jogadorId);
		if (ultima != null && ultima.portoId().equals(portoId)
				&& turnosJogados.getOrDefault(jogadorId, 0) == ultima.turnoDoJogador() + 1) {
			return 3;
		}
		return 6;
	}

	private List<AcaoPorto.ItemOferta> montarOfertaCompra(String portoId, int tamanho) {
		return montarOfertaCompra(portoId, tamanho, false);
	}

	private List<AcaoPorto.ItemOferta> montarOfertaCompra(String portoId, int tamanho,
			boolean ignorarDemanda) {
		String mercadoriaDemanda = ignorarDemanda ? "" : mercadoriaDaFicha(tabuleiro.demandaDe(portoId));
		List<AcaoPorto.ItemOferta> oferta = new ArrayList<>();
		int disponiveis = preparacao.cartasCargaRestantes() + preparacao.cargaNoDescarte();
		int limiteTentativas = Math.max(tamanho, disponiveis * 2 + tamanho);
		int tentativas = 0;
		while (oferta.size() < tamanho && tentativas < limiteTentativas) {
			tentativas++;
			Optional<Carta> carta = preparacao.comprarCartaCarga();
			if (carta.isEmpty()) {
				break;
			}
			String mercadoria = preparacao.catalogo().mercadoriaDaCarta(carta.get().id()).orElse("");
			if (!mercadoriaDemanda.isEmpty() && mercadoriaDemanda.equalsIgnoreCase(mercadoria)) {
				preparacao.descartarCartaCarga(carta.get());
				continue;
			}
			oferta.add(new AcaoPorto.ItemOferta(carta.get().id(), mercadoria));
		}
		return oferta;
	}

	private static ListaJson ofertaJson(List<AcaoPorto.ItemOferta> oferta) {
		Map<String, Integer> quantidade = new LinkedHashMap<>();
		for (AcaoPorto.ItemOferta item : oferta) {
			quantidade.merge(item.mercadoria(), 1, Integer::sum);
		}
		List<ValorJson> valores = new ArrayList<>(oferta.size());
		for (AcaoPorto.ItemOferta item : oferta) {
			valores.add(ObjetoJson.builder()
					.put("id", item.id())
					.put("mercadoria", item.mercadoria())
					.put("quantidadeNaOferta",
							BigDecimal.valueOf(quantidade.getOrDefault(item.mercadoria(), 0)))
					.build());
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private ResultadoAcao executarEstaleiro(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		String servico = textoObrigatorio(comando, "servico");
		if (servico == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Serviço do estaleiro é obrigatório: " + String.join(", ", List.of(
							AcaoPorto.SERVICO_COMPRAR_NAVIO, AcaoPorto.SERVICO_REPARAR,
							AcaoPorto.SERVICO_MODIFICACAO, AcaoPorto.SERVICO_REATIVAR_CASCO,
							AcaoPorto.SERVICO_ARMA_ESPECIAL)));
		}
		servico = servico.toUpperCase(Locale.ROOT);
		return switch (servico) {
			case AcaoPorto.SERVICO_COMPRAR_NAVIO -> executarCompraNavio(jogadorId, sequencia, comando);
			case AcaoPorto.SERVICO_REPARAR -> executarReparo(jogadorId, sequencia, comando);
			case AcaoPorto.SERVICO_MODIFICACAO -> executarCompraModificacao(jogadorId, sequencia);
			case AcaoPorto.SERVICO_REATIVAR_CASCO -> executarReativarCasco(jogadorId, sequencia);
			case AcaoPorto.SERVICO_ARMA_ESPECIAL -> executarArmaEspecial(jogadorId, sequencia, comando);
			case "VENDER_NAVIO" -> throw registrarRejeicao(jogadorId, sequencia,
					RegraJogoException.VENDA_AVULSA_PROIBIDA,
					"Navio só pode ser vendido na mesma operação de compra de outro navio");
			default -> throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Serviço de estaleiro desconhecido: " + servico);
		};
	}

	private ResultadoAcao executarCompraNavio(String jogadorId, long sequencia, ObjetoJson comando) {
		String chave = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_COMPRAR_NAVIO);
		exigirAtividadeNaoUsada(jogadorId, sequencia, chave);
		String tipoTexto = textoObrigatorio(comando, "navio");
		if (tipoTexto == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Informe o navio a comprar no campo 'navio'");
		}
		TipoNavio tipo;
		try {
			tipo = TipoNavio.valueOf(tipoTexto.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Tipo de navio inválido: " + tipoTexto);
		}
		if (!tipo.podeComprar()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.NAVIO_NAO_COMPRAVEL,
					"O navio " + tipo.rotulo() + " não pode ser comprado no estaleiro");
		}
		Navio atual = preparacao.navio(jogadorId);
		if (atual == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Embarcação atual indisponível para " + jogadorId);
		}
		List<TipoModificacao> mods = modificacoesDe(jogadorId);
		int valorVenda = RegrasEstaleiro.valorVendaNavio(atual.tipo(), mods.size(),
				danoTotalNaoTripulacao(jogadorId));
		int valorCompra = tipo.precoCompra();
		Rumor naviosBaratos = efeitoRumorTurnoNoPorto(jogadorId,
				EfeitoCarta.NAVIOS_BARATOS_E_REPAROS, acaoPortoAtual.portoId());
		if (naviosBaratos != null && (tipo == TipoNavio.FRAGATA || tipo == TipoNavio.GALEAO)) {
			valorCompra = naviosBaratos.parametroInteiro("custo-navio", valorCompra);
		}
		if (portoAtualNaZona(ZONA_CURACAO)
				&& (tipo == TipoNavio.FRAGATA || tipo == TipoNavio.GALEAO)) {
			valorCompra = 30;
		}
		boolean transferirModificacoes = portoAtualNaZona(ZONA_ST_JOHN) && !mods.isEmpty();
		int custoTransferencia = transferirModificacoes ? mods.size() : 0;
		int custoLiquido = RegrasEstaleiro.custoCompraNavio(valorCompra, valorVenda, custoTransferencia);
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (custoLiquido > disponivel) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente para comprar " + tipo.rotulo() + ": custo líquido " + custoLiquido
							+ ", disponível " + disponivel);
		}
		int tripulacaoAntes = tripulacaoAtualDe(jogadorId);
		Navio novo = NaviosIniciais.criarDoTipo("NAVIO-" + jogadorId, tipo, preparacao.catalogo());
		if (transferirModificacoes) {
			for (TipoModificacao mod : mods) {
				Navio aplicado = mod.aplicar(novo);
				if (aplicado != null) {
					novo = aplicado;
				}
			}
		} else {
			redistribuirModificacoesJogador(jogadorId, mods);
		}
		preparacao.substituirNavio(jogadorId, novo);
		int ouroDepois = debitarOuroNoPorto(jogadorId, custoLiquido);
		int tripulacaoDepois = PoliticaTrocaNavio.PADRAO.tripulacaoTransferida(tripulacaoAntes, novo.tripulacao());
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId).trocarNavio(tripulacaoDepois));
		boolean gloriaGanha = concederGloriaCompraNavio(jogadorId, tipo);
		acaoPortoAtual.registrar(chave);
		ObjetoJson.Builder extraNavio = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_COMPRAR_NAVIO)
				.put("navio", tipo.name())
				.put("navioAnterior", atual.tipo().name())
				.put("valorCompra", BigDecimal.valueOf(valorCompra))
				.put("valorVenda", BigDecimal.valueOf(valorVenda))
				.put("custoLiquido", BigDecimal.valueOf(custoLiquido))
				.put("tripulacaoTransferida", BigDecimal.valueOf(tripulacaoDepois))
				.put("gloriaGanha", gloriaGanha)
				.put("ouro", BigDecimal.valueOf(ouroDepois));
		if (transferirModificacoes) {
			extraNavio.put("custoTransferenciaModificacoes", BigDecimal.valueOf(custoTransferencia))
					.put("modificacoesTransferidas", BigDecimal.valueOf(mods.size()))
					.put("efeitoZona", ZONA_ST_JOHN);
		}
		if (naviosBaratos != null && (tipo == TipoNavio.FRAGATA || tipo == TipoNavio.GALEAO)) {
			extraNavio.put("efeitoRumor", EfeitoCarta.NAVIOS_BARATOS_E_REPAROS);
		}
		if (portoAtualNaZona(ZONA_CURACAO)
				&& (tipo == TipoNavio.FRAGATA || tipo == TipoNavio.GALEAO)) {
			extraNavio.put("efeitoZona", ZONA_CURACAO);
		}
		ObjetoJson extra = extraPorto(extraNavio.build());
		String detalhe = "Comprou " + tipo.rotulo() + " no porto " + acaoPortoAtual.portoId();
		if (atual.tipo().podeVender()) {
			detalhe += " (vendeu " + atual.tipo().rotulo() + ")";
		} else {
			detalhe += " (abandonou " + atual.tipo().rotulo() + ")";
		}
		if (gloriaGanha) {
			detalhe += " — glória +1 e carta de glória";
		}
		return new ResultadoAcao(detalhe, extra, false);
	}

	private ResultadoAcao executarReparo(String jogadorId, long sequencia, ObjetoJson comando) {
		String chave = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_REPARAR);
		Rumor naviosBaratos = efeitoRumorTurnoNoPorto(jogadorId,
				EfeitoCarta.NAVIOS_BARATOS_E_REPAROS, acaoPortoAtual.portoId());
		String localTexto = textoObrigatorio(comando, "local");
		if (localTexto == null) {
			if (naviosBaratos != null) {
				return executarReparoCompletoNaviosBaratos(jogadorId, sequencia, naviosBaratos, chave);
			}
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Informe o local a reparar no campo 'local'");
		}
		LocalImpacto local;
		try {
			local = LocalImpacto.valueOf(localTexto.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.REPARO_INVALIDO,
					"Local de impacto inválido: " + localTexto);
		}
		if (local == LocalImpacto.TRIPULACAO) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.REPARO_INVALIDO,
					"Reparos não cobrem tripulação; recupere tripulantes por recrutamento");
		}
		if (portoAtualNaZona(ZONA_PETITE_GOAVE) && ehPirata(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.REPARO_INVALIDO,
					"Piratas não podem reparar em Petite Goave");
		}
		int danoAtual = danoDe(jogadorId, local);
		if (danoAtual <= 0) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.REPARO_INVALIDO,
					"Sem dano a reparar em " + local.name());
		}
		int pontos = naviosBaratos != null ? danoAtual
				: comando.getNumber("pontos").map(BigDecimal::intValue).orElse(danoAtual);
		if (pontos <= 0 || pontos > danoAtual) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.REPARO_INVALIDO,
					"Quantidade de pontos a reparar inválida: " + pontos + " (dano atual " + danoAtual + ")");
		}
		int custo = naviosBaratos != null
				? naviosBaratos.parametroInteiro("custo-reparo", RegrasEstaleiro.CUSTO_REPARO_POR_PONTO)
				: pontos * RegrasEstaleiro.CUSTO_REPARO_POR_PONTO;
		int pontosGratuitos = 0;
		String habilidadeAplicada = "";
		String efeitoZona = "";
		if (portoAtualNaZona(ZONA_PETITE_GOAVE)) {
			custo = 0;
			pontosGratuitos = pontos;
			habilidadeAplicada = "ZONA:" + ZONA_PETITE_GOAVE;
			efeitoZona = ZONA_PETITE_GOAVE;
		} else if (portoAtualNaZona(ZONA_OLD_PROVIDENCE)
				&& recompensaDe(jogadorId, Nacao.ESPANHA) > 0) {
			custo = 0;
			pontosGratuitos = pontos;
			habilidadeAplicada = "ZONA:" + ZONA_OLD_PROVIDENCE;
			efeitoZona = ZONA_OLD_PROVIDENCE;
		}
		Optional<HabilidadeAtiva<ReparoGratuitoHabilidade>> habilidadeReparo = habilidadeAtiva(jogadorId,
				ReparoGratuitoHabilidade.class);
		if (efeitoZona.isEmpty() && habilidadeReparo.isPresent()) {
			int gratuitos = habilidadeReparo.get().estrategia().pontosGratuitos(contextoHabilidadeCapitao,
					habilidadeReparo.get().habilidade(), acaoPortoAtual.portoId(), pontos,
					acaoPortoAtual.pontosReparoGratuitosUtilizados());
			if (gratuitos > 0) {
				pontosGratuitos = gratuitos;
				custo = RegrasEstaleiro.custoReparo(pontos, pontosGratuitos);
				habilidadeAplicada = habilidadeReparo.get().habilidade().codigo();
			}
		}
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (disponivel < custo) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente para reparar " + pontos + " ponto(s): custo " + custo + ", disponível "
							+ disponivel);
		}
		aplicarDano(jogadorId, local, -pontos);
		int ouroDepois = debitarOuroNoPorto(jogadorId, custo);
		acaoPortoAtual.registrar(chave);
		acaoPortoAtual.registrarPontosReparoGratuitos(pontosGratuitos);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR)
				.put("local", local.name())
				.put("pontosReparados", BigDecimal.valueOf(pontos))
				.put("custo", BigDecimal.valueOf(custo))
				.put("ouro", BigDecimal.valueOf(ouroDepois));
		if (pontosGratuitos > 0) {
			extraBuilder.put("pontosGratuitos", BigDecimal.valueOf(pontosGratuitos))
					.put("habilidade", habilidadeAplicada);
			if (!efeitoZona.isEmpty()) {
				extraBuilder.put("efeitoZona", efeitoZona);
			}
			registrarMensagemPrivada(jogadorId, "Habilidade do capitão " + habilidadeAplicada + ": "
					+ pontosGratuitos + " ponto(s) reparado(s) gratuitamente no porto inglês");
		}
		if (naviosBaratos != null) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.NAVIOS_BARATOS_E_REPAROS);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		String sufixoGratuito = pontosGratuitos > 0
				? "; " + pontosGratuitos + " gratuito(s) pela habilidade " + habilidadeAplicada
				: "";
		return new ResultadoAcao("Reparou " + pontos + " ponto(s) em " + local.name() + " no porto "
				+ acaoPortoAtual.portoId() + " (" + custo + " ouros" + sufixoGratuito + ")", extra, false);
	}

	private ResultadoAcao executarReparoCompletoNaviosBaratos(String jogadorId, long sequencia,
			Rumor rumor, String chave) {
		EnumMap<LocalImpacto, Integer> reparados = new EnumMap<>(LocalImpacto.class);
		int total = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local == LocalImpacto.TRIPULACAO) {
				continue;
			}
			int dano = danoDe(jogadorId, local);
			if (dano > 0) {
				reparados.put(local, dano);
				total += dano;
			}
		}
		if (total <= 0) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.REPARO_INVALIDO,
					"Sem dano a reparar no navio");
		}
		int custo = rumor.parametroInteiro("custo-reparo", 2);
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (disponivel < custo) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente para o reparo completo: custo " + custo + ", disponível " + disponivel);
		}
		for (Map.Entry<LocalImpacto, Integer> entrada : reparados.entrySet()) {
			definirDano(jogadorId, entrada.getKey(), 0);
		}
		int ouroDepois = debitarOuroNoPorto(jogadorId, custo);
		acaoPortoAtual.registrar(chave);
		ObjetoJson.Builder reparos = ObjetoJson.builder();
		for (Map.Entry<LocalImpacto, Integer> entrada : reparados.entrySet()) {
			reparos.put(entrada.getKey().name().toLowerCase(Locale.ROOT),
					BigDecimal.valueOf(entrada.getValue()));
		}
		ObjetoJson extra = extraPorto(ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR)
				.put("local", "TODOS")
				.put("pontosReparados", BigDecimal.valueOf(total))
				.put("reparos", reparos.build())
				.put("custo", BigDecimal.valueOf(custo))
				.put("ouro", BigDecimal.valueOf(ouroDepois))
				.put("efeitoRumor", EfeitoCarta.NAVIOS_BARATOS_E_REPAROS)
				.build());
		return new ResultadoAcao("Reparo completo do navio no porto " + acaoPortoAtual.portoId()
				+ " (" + custo + " ouros)", extra, false);
	}

	private ResultadoAcao executarCompraModificacao(String jogadorId, long sequencia) {
		String chave = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_MODIFICACAO);
		exigirAtividadeNaoUsada(jogadorId, sequencia, chave);
		String portoId = acaoPortoAtual.portoId();
		Porto porto = tabuleiro.porto(portoId);
		if (porto == null || !porto.possuiModificacao()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_INDISPONIVEL,
					"O porto " + portoId + " não possui modificação disponível");
		}
		TipoModificacao tipo = porto.tipoModificacao();
		if (tipo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_PENDENTE,
					"Tipo da modificação do porto " + portoId + " ainda não confirmado no catálogo");
		}
		List<TipoModificacao> mods = modificacoesDe(jogadorId);
		if (mods.contains(tipo)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_DUPLICADA,
					"Não é permitido possuir duas modificações do mesmo tipo: " + tipo.name());
		}
		if (mods.size() >= RegrasEstaleiro.limiteModificacoes()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.LIMITE_MODIFICACOES,
					"Limite de " + RegrasEstaleiro.limiteModificacoes() + " modificações por embarcação");
		}
		int custo = RegrasEstaleiro.CUSTO_MODIFICACAO_PADRAO;
		String habilidadeAplicada = "";
		String efeitoZona = "";
		boolean naviosBaratosAplicado = false;
		Rumor naviosBaratos = efeitoRumorTurnoNoPorto(jogadorId,
				EfeitoCarta.NAVIOS_BARATOS_E_REPAROS, portoId);
		if (portoAtualNaZona(ZONA_ST_JOHN)) {
			custo = 1;
			habilidadeAplicada = "ZONA:" + ZONA_ST_JOHN;
			efeitoZona = ZONA_ST_JOHN;
		} else {
			Optional<HabilidadeAtiva<CustoModificacaoHabilidade>> habilidadeModificacao = habilidadeAtiva(
					jogadorId, CustoModificacaoHabilidade.class);
			if (habilidadeModificacao.isPresent()) {
				custo = habilidadeModificacao.get().estrategia()
						.custoModificacao(habilidadeModificacao.get().habilidade());
				habilidadeAplicada = habilidadeModificacao.get().habilidade().codigo();
			} else {
				ContextoEfeitoPartida contextoMissao = new ContextoEfeitoPartida(this);
				Optional<EfeitoMissao.BeneficioCompraModificacao> beneficioMissao = RegistroEfeitos.PADRAO
						.missao()
						.codigos()
						.stream()
						.sorted()
						.map(codigo -> RegistroEfeitos.PADRAO.missao().obter(codigo))
						.flatMap(Optional::stream)
						.map(estrategia -> estrategia.beneficioCompraModificacao(contextoMissao, jogadorId))
						.flatMap(Optional::stream)
						.findFirst();
				if (beneficioMissao.isPresent()) {
					custo = RegrasEstaleiro.custoModificacao(beneficioMissao.get().custo());
					habilidadeAplicada = beneficioMissao.get().rotulo();
				} else if (naviosBaratos != null) {
					custo = RegrasEstaleiro.custoModificacao(
							naviosBaratos.parametroInteiro("custo-modificacao", 1));
					naviosBaratosAplicado = true;
				}
			}
		}
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (disponivel < custo) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente para comprar a modificação: custo " + custo + ", disponível "
							+ disponivel);
		}
		Navio atual = preparacao.navio(jogadorId);
		int tripulacaoAntes = tripulacaoAtualDe(jogadorId);
		Navio novo = atual == null ? null : tipo.aplicar(atual);
		if (novo != null) {
			preparacao.substituirNavio(jogadorId, novo);
		}
		definirTripulacaoAtual(jogadorId, tripulacaoAntes);
		List<TipoModificacao> novos = new ArrayList<>(mods);
		novos.add(tipo);
		definirModificacoes(jogadorId, novos);
		int ouroDepois = debitarOuroNoPorto(jogadorId, custo);
		tabuleiro.removerModificacao(portoId);
		preparacao.removerModificacaoDoPorto(portoId);
		redistribuirModificacoesPendentes();
		acaoPortoAtual.registrar(chave);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_MODIFICACAO)
				.put("modificacao", tipo.name())
				.put("custo", BigDecimal.valueOf(custo))
				.put("ouro", BigDecimal.valueOf(ouroDepois));
		if (!habilidadeAplicada.isEmpty()) {
			extraBuilder.put("habilidade", habilidadeAplicada);
			if (!efeitoZona.isEmpty()) {
				extraBuilder.put("efeitoZona", efeitoZona);
			}
			registrarMensagemPrivada(jogadorId, "Habilidade do capitão " + habilidadeAplicada
					+ ": modificação comprada por " + custo + " ouro(s)");
		}
		if (naviosBaratosAplicado) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.NAVIOS_BARATOS_E_REPAROS);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		return new ResultadoAcao("Comprou a modificação " + tipo.rotulo() + " no porto " + portoId + " ("
				+ custo + " ouros)", extra, false);
	}

	private ResultadoAcao executarReativarCasco(String jogadorId, long sequencia) {
		String chave = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_REATIVAR_CASCO);
		exigirAtividadeNaoUsada(jogadorId, sequencia, chave);
		Optional<ReativacaoModificacao> reativacaoOpt = RegistroModificacoes.PADRAO
				.capacidades(ReativacaoModificacao.class).stream().findFirst();
		if (reativacaoOpt.isEmpty() || !modificacoesDe(jogadorId).contains(reativacaoOpt.get().tipo())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_INDISPONIVEL,
					"O jogador não possui a modificação Casco reforçado");
		}
		ReativacaoModificacao reativacao = reativacaoOpt.get();
		Map<String, String> parametros = parametrosModificacao(reativacao.tipo());
		if (!reativacao.regraConfirmada(parametros)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_PENDENTE,
					"Regra do Casco reforçado ainda não confirmada no catálogo");
		}
		if (cascoReforcadoAtivo(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_INDISPONIVEL,
					"O Casco reforçado já está ativo");
		}
		int custo = reativacao.custoReativacao(parametros);
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (disponivel < custo) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente para reativar o Casco reforçado: custo " + custo
							+ ", disponível " + disponivel);
		}
		int ouroDepois = debitarOuroNoPorto(jogadorId, custo);
		definirCascoReforcadoUsado(jogadorId, false);
		acaoPortoAtual.registrar(chave);
		String portoId = acaoPortoAtual.portoId();
		ObjetoJson extra = extraPorto(ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REATIVAR_CASCO)
				.put("modificacao", reativacao.tipo().name())
				.put("custo", BigDecimal.valueOf(custo))
				.put("ouro", BigDecimal.valueOf(ouroDepois))
				.build());
		return new ResultadoAcao("Reativou a modificação Casco reforçado no porto " + portoId + " ("
				+ custo + " ouros)", extra, false);
	}

	private ResultadoAcao executarArmaEspecial(String jogadorId, long sequencia, ObjetoJson comando) {
		String chave = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_ARMA_ESPECIAL);
		exigirAtividadeNaoUsada(jogadorId, sequencia, chave);
		String operacao = textoObrigatorio(comando, "operacao");
		operacao = operacao == null ? "COMPRAR" : operacao.toUpperCase(Locale.ROOT);
		String armaId = textoObrigatorio(comando, "arma");
		if (armaId == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Informe a arma especial no campo 'arma'");
		}
		List<String> armas = new ArrayList<>(armasDe(jogadorId));
		int valor;
		if ("COMPRAR".equals(operacao)) {
			Optional<Carta> carta = cartaDoCatalogo(TipoCarta.ARMA_ESPECIAL, armaId);
			if (carta.isEmpty()) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ARMA_INVALIDA,
						"Arma especial indisponível: " + armaId);
			}
			if (preparacao == null || !preparacao.cartaDisponivel(TipoCarta.ARMA_ESPECIAL, armaId)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ARMA_INVALIDA,
						"Arma especial indisponível: não há cópia de " + armaId + " no baralho");
			}
			if (!ArmasEspeciais.possuiDadosProvisorios(carta.get())) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ARMA_INVALIDA,
						"Arma especial sem classificação de tipo: " + armaId);
			}
			String tipoNova = chaveTipoArmaEspecial(armaId);
			if (armas.contains(armaId) || armas.stream()
					.anyMatch(existente -> chaveTipoArmaEspecial(existente).equals(tipoNova))) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ARMA_DUPLICADA,
						"É permitido possuir apenas uma arma especial de cada tipo: " + armaId);
			}
			boolean alanMacCall = possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.ALAN_MACCALL);
			valor = RegrasEstaleiro.custoCompraArma(alanMacCall || (portoAtualNaZona(ZONA_OLD_PROVIDENCE)
					&& recompensaDe(jogadorId, Nacao.ESPANHA) > 0));
			int disponivel = saldoDisponivelNoPorto(jogadorId);
			if (disponivel < valor) {
				throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
						"Ouro insuficiente para comprar a arma especial: custo " + valor + ", disponível "
								+ disponivel);
			}
			Optional<Carta> retirada = preparacao.retirarCarta(TipoCarta.ARMA_ESPECIAL, armaId);
			if (retirada.isEmpty()) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ARMA_INVALIDA,
						"Arma especial indisponível: " + armaId);
			}
			armas.add(armaId);
			definirArmas(jogadorId, armas);
			int ouroDepois = debitarOuroNoPorto(jogadorId, valor);
			acaoPortoAtual.registrar(chave);
			ObjetoJson extra = extraPorto(ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
					.put("servico", AcaoPorto.SERVICO_ARMA_ESPECIAL)
					.put("operacao", "COMPRAR")
					.put("arma", armaId)
					.put("custo", BigDecimal.valueOf(valor))
					.put("ouro", BigDecimal.valueOf(ouroDepois))
					.build());
			return new ResultadoAcao("Comprou a arma especial " + armaId + " (" + valor + " ouros)", extra,
					false);
		}
		if ("VENDER".equals(operacao)) {
			if (!armas.contains(armaId)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ARMA_NAO_POSSIDA,
						"Jogador não possui a arma especial: " + armaId);
			}
			valor = RegrasEstaleiro.VALOR_VENDA_ARMA;
			armas.remove(armaId);
			definirArmas(jogadorId, armas);
			Carta carta = cartaPorId(TipoCarta.ARMA_ESPECIAL, armaId);
			preparacao.devolverCarta(TipoCarta.ARMA_ESPECIAL, carta);
			int ouroDepois = ouroDe(jogadorId) + valor;
			definirOuro(jogadorId, ouroDepois);
			acaoPortoAtual.registrar(chave);
			ObjetoJson extra = extraPorto(ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
					.put("servico", AcaoPorto.SERVICO_ARMA_ESPECIAL)
					.put("operacao", "VENDER")
					.put("arma", armaId)
					.put("valor", BigDecimal.valueOf(valor))
					.put("ouro", BigDecimal.valueOf(ouroDepois))
					.build());
			return new ResultadoAcao("Vendeu a arma especial " + armaId + " (" + valor + " ouro)", extra, false);
		}
		throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
				"Operação de arma especial inválida: " + operacao);
	}

	private ResultadoAcao executarRecrutamento(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		String operacao = comando.getString("operacao").map(texto -> texto.trim().toUpperCase(Locale.ROOT))
				.orElse("");
		if (AcaoPorto.RECRUTAMENTO_TESTAR.equals(operacao)) {
			return testarRecrutamento(jogadorId, sequencia, posicao);
		}
		if (AcaoPorto.RECRUTAMENTO_CONFIRMAR.equals(operacao)) {
			return confirmarRecrutamento(jogadorId, sequencia, comando, posicao);
		}
		if (AcaoPorto.RECRUTAMENTO_CANCELAR.equals(operacao)) {
			return cancelarRecrutamento(jogadorId, posicao);
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_RECRUTAR);
		if (portoAtualNaZona(ZONA_PETITE_GOAVE) && ehPirata(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_INVALIDA,
					"Piratas não podem recrutar em Petite Goave");
		}
		boolean gratuitoZona = recrutamentoGratuitoZona(jogadorId, posicao);
		Navio navio = preparacao.navio(jogadorId);
		int capacidade = navio == null ? 0 : navio.tripulacao();
		int atual = tripulacaoAtualDe(jogadorId);
		int faltantes = PoliticaTripulantesPerdidos.PADRAO.vagasDisponiveis(capacidade, atual);
		int solicitados = faltantes;
		if (comando.contains("tripulantes")) {
			Optional<BigDecimal> numero = comando.getNumber("tripulantes");
			if (numero.isEmpty()) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
						"Campo 'tripulantes' deve ser numérico");
			}
			solicitados = numero.get().intValue();
			if (solicitados < 0) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.LIMITE_TRIPULACAO,
						"Quantidade de tripulantes inválida: " + solicitados);
			}
			if (solicitados > faltantes) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.LIMITE_TRIPULACAO,
						"Não é possível recrutar além da capacidade atual (" + capacidade + "); faltam "
								+ faltantes);
			}
		}
		boolean abandonado = portoEhDoEfeitoVisivel(jogadorId, EfeitoCarta.ABANDONADO, posicao.portoId());
		boolean muitasBruxas = possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.MUITAS_BRUXAS);
		TestePericia teste = null;
		boolean sucesso;
		if (abandonado || muitasBruxas) {
			sucesso = true;
		} else {
			teste = executarTestePericia(jogadorId, Pericia.LIDERANCA, AcaoPorto.ATIVIDADE_RECRUTAR);
			sucesso = teste.sucesso();
		}
		ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
		if (reacao != null) {
			abrirDecisaoReacaoTeste(jogadorId, reacao,
					new ContinuacaoDecisao.ContinuacaoGloriaReacaoRecrutamento(jogadorId,
							reacao.carta().id(), reacao.gloria(), posicao.portoId(), solicitados, false,
							teste));
			ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
					.put("teste", teste.paraJson())
					.put("escolhaPendente", true)
					.put("reacaoGloria", reacao.gloria().efeitoCodigo())
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
			return new ResultadoAcao("Recrutar em " + posicao.portoId()
					+ ": oferta de reação ao teste de Liderança", extraPorto(extraBuilder.build()), false);
		}
		return finalizarRecrutamento(jogadorId, posicao.portoId(), solicitados, teste);
	}

	private ResultadoAcao finalizarRecrutamento(String jogadorId, String portoId, int solicitados,
			TestePericia teste) {
		PosicaoNavio posicao = PosicaoNavio.emPorto(zonaDoPorto(portoId), portoId);
		boolean gratuitoZona = recrutamentoGratuitoZona(jogadorId, posicao);
		Navio navio = preparacao.navio(jogadorId);
		int capacidade = navio == null ? 0 : navio.tripulacao();
		int atual = tripulacaoAtualDe(jogadorId);
		int faltantes = PoliticaTripulantesPerdidos.PADRAO.vagasDisponiveis(capacidade, atual);
		boolean abandonado = portoEhDoEfeitoVisivel(jogadorId, EfeitoCarta.ABANDONADO, portoId);
		boolean muitasBruxas = possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.MUITAS_BRUXAS);
		boolean sucesso = teste == null || teste.sucesso();
		int contratados = 0;
		int custo = 0;
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (sucesso) {
			contratados = faltantes;
			if (contratados > 0) {
				definirTripulacaoSincronizada(jogadorId, capacidade);
			}
		} else if (gratuitoZona) {
			contratados = faltantes;
			if (contratados > 0) {
				definirTripulacaoSincronizada(jogadorId, capacidade);
			}
		} else if (solicitados > 0) {
			int custoUnitario = RegrasEstaleiro.CUSTO_RECRUTAMENTO_POR_TRIPULANTE;
			contratados = Math.min(solicitados, disponivel / custoUnitario);
			custo = RegrasEstaleiro.custoRecrutamento(contratados);
			if (contratados > 0) {
				definirTripulacaoSincronizada(jogadorId, atual + contratados);
				debitarOuroNoPorto(jogadorId, custo);
			}
		}
		int ouroDepois = ouroDe(jogadorId);
		int tripulacaoDepois = tripulacaoAtualDe(jogadorId);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_RECRUTAR);
		recrutamentoPendente = null;
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.put("sucesso", sucesso)
				.put("contratados", BigDecimal.valueOf(contratados))
				.put("solicitados", BigDecimal.valueOf(solicitados))
				.put("custo", BigDecimal.valueOf(custo))
				.put("capacidade", BigDecimal.valueOf(capacidade))
				.put("tripulacaoAtual", BigDecimal.valueOf(tripulacaoDepois))
				.put("ouro", BigDecimal.valueOf(ouroDepois));
		if (teste != null) {
			extraBuilder.put("teste", teste.paraJson());
		}
		if (gratuitoZona) {
			extraBuilder.put("efeitoZona", zonaDoPorto(posicao.portoId()));
		}
		if (abandonado) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.ABANDONADO);
		} else if (muitasBruxas) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.MUITAS_BRUXAS);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		String detalhe = "Recrutar em " + posicao.portoId() + ": "
				+ (abandonado ? "ABANDONADO (sem teste)"
						: muitasBruxas ? "MUITAS BRUXAS (sem teste)"
								: "LIDERANCA " + (sucesso ? "SUCESSO" : "FALHA"))
				+ "; contratados " + contratados;
		if (custo > 0) {
			detalhe += " (" + custo + " ouros)";
		}
		return new ResultadoAcao(detalhe, extra, false);
	}

	private ResultadoAcao testarRecrutamento(String jogadorId, long sequencia, PosicaoNavio posicao) {
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_RECRUTAR);
		if (portoAtualNaZona(ZONA_PETITE_GOAVE) && ehPirata(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_INVALIDA,
					"Piratas não podem recrutar em Petite Goave");
		}
		boolean gratuitoZona = recrutamentoGratuitoZona(jogadorId, posicao);
		Navio navio = preparacao.navio(jogadorId);
		int capacidade = navio == null ? 0 : navio.tripulacao();
		int atual = tripulacaoAtualDe(jogadorId);
		int faltantes = PoliticaTripulantesPerdidos.PADRAO.vagasDisponiveis(capacidade, atual);
		boolean abandonado = portoEhDoEfeitoVisivel(jogadorId, EfeitoCarta.ABANDONADO, posicao.portoId());
		boolean muitasBruxas = possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.MUITAS_BRUXAS);
		TestePericia teste = null;
		boolean sucesso;
		if (abandonado || muitasBruxas) {
			sucesso = true;
		} else {
			teste = executarTestePericia(jogadorId, Pericia.LIDERANCA, AcaoPorto.ATIVIDADE_RECRUTAR);
			sucesso = teste.sucesso();
		}
		ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
		if (reacao != null) {
			abrirDecisaoReacaoTeste(jogadorId, reacao,
					new ContinuacaoDecisao.ContinuacaoGloriaReacaoRecrutamento(jogadorId,
							reacao.carta().id(), reacao.gloria(), posicao.portoId(), 0, true, teste));
			ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
					.put("operacao", AcaoPorto.RECRUTAMENTO_TESTAR)
					.put("teste", teste.paraJson())
					.put("escolhaPendente", true)
					.put("reacaoGloria", reacao.gloria().efeitoCodigo())
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
			return new ResultadoAcao("Teste de recrutamento em " + posicao.portoId()
					+ ": oferta de reação ao teste de Liderança", extraPorto(extraBuilder.build()), false);
		}
		return finalizarTestarRecrutamento(jogadorId, posicao.portoId(), teste);
	}

	private ResultadoAcao finalizarTestarRecrutamento(String jogadorId, String portoId,
			TestePericia teste) {
		PosicaoNavio posicao = PosicaoNavio.emPorto(zonaDoPorto(portoId), portoId);
		boolean gratuitoZona = recrutamentoGratuitoZona(jogadorId, posicao);
		Navio navio = preparacao.navio(jogadorId);
		int capacidade = navio == null ? 0 : navio.tripulacao();
		int atual = tripulacaoAtualDe(jogadorId);
		int faltantes = PoliticaTripulantesPerdidos.PADRAO.vagasDisponiveis(capacidade, atual);
		boolean abandonado = portoEhDoEfeitoVisivel(jogadorId, EfeitoCarta.ABANDONADO, portoId);
		boolean muitasBruxas = possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.MUITAS_BRUXAS);
		boolean sucesso = teste == null || teste.sucesso();
		recrutamentoPendente = new RecrutamentoPendente(jogadorId, portoId, teste, sucesso,
				abandonado, muitasBruxas, capacidade, atual, faltantes);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.put("operacao", AcaoPorto.RECRUTAMENTO_TESTAR)
				.put("sucesso", sucesso)
				.put("capacidade", BigDecimal.valueOf(capacidade))
				.put("tripulacaoAtual", BigDecimal.valueOf(atual))
				.put("faltantes", BigDecimal.valueOf(faltantes))
				.put("custoPorTripulante", BigDecimal.valueOf(gratuitoZona || muitasBruxas ? 0
						: RegrasEstaleiro.CUSTO_RECRUTAMENTO_POR_TRIPULANTE))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (gratuitoZona) {
			extraBuilder.put("efeitoZona", zonaDoPorto(portoId));
		}
		if (teste != null) {
			extraBuilder.put("teste", teste.paraJson());
		}
		if (abandonado) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.ABANDONADO);
		} else if (muitasBruxas) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.MUITAS_BRUXAS);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		String detalhe = "Teste de recrutamento em " + portoId + ": "
				+ (abandonado ? "ABANDONADO (sem teste)"
						: muitasBruxas ? "MUITAS BRUXAS (sem teste)"
								: "LIDERANCA " + (sucesso ? "SUCESSO" : "FALHA"))
				+ "; aguardando confirmação";
		return new ResultadoAcao(detalhe, extra, false);
	}

	private ResultadoAcao confirmarRecrutamento(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_RECRUTAR);
		if (portoAtualNaZona(ZONA_PETITE_GOAVE) && ehPirata(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_INVALIDA,
					"Piratas não podem recrutar em Petite Goave");
		}
		boolean gratuitoZona = recrutamentoGratuitoZona(jogadorId, posicao);
		RecrutamentoPendente pendente = recrutamentoPendente;
		if (pendente == null || !pendente.jogadorId().equals(jogadorId)
				|| !pendente.portoId().equals(posicao.portoId())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Nenhum teste de recrutamento pendente para confirmação");
		}
		Navio navio = preparacao.navio(jogadorId);
		int capacidade = navio == null ? 0 : navio.tripulacao();
		int atual = tripulacaoAtualDe(jogadorId);
		int faltantes = PoliticaTripulantesPerdidos.PADRAO.vagasDisponiveis(capacidade, atual);
		int solicitados = faltantes;
		if (!pendente.sucesso() && comando.contains("tripulantes")) {
			Optional<BigDecimal> numero = comando.getNumber("tripulantes");
			if (numero.isEmpty()) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
						"Campo 'tripulantes' deve ser numérico");
			}
			solicitados = numero.get().intValue();
			if (solicitados < 0) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.LIMITE_TRIPULACAO,
						"Quantidade de tripulantes inválida: " + solicitados);
			}
			if (solicitados > faltantes) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.LIMITE_TRIPULACAO,
						"Não é possível recrutar além da capacidade atual (" + capacidade + "); faltam "
								+ faltantes);
			}
		}
		int contratados = 0;
		int custo = 0;
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (pendente.sucesso()) {
			contratados = faltantes;
			if (contratados > 0) {
				definirTripulacaoSincronizada(jogadorId, capacidade);
			}
		} else if (gratuitoZona) {
			contratados = faltantes;
			if (contratados > 0) {
				definirTripulacaoSincronizada(jogadorId, capacidade);
			}
		} else if (solicitados > 0) {
			int custoUnitario = RegrasEstaleiro.CUSTO_RECRUTAMENTO_POR_TRIPULANTE;
			contratados = Math.min(solicitados, disponivel / custoUnitario);
			custo = RegrasEstaleiro.custoRecrutamento(contratados);
			if (contratados > 0) {
				definirTripulacaoSincronizada(jogadorId, atual + contratados);
				debitarOuroNoPorto(jogadorId, custo);
			}
		}
		int ouroDepois = ouroDe(jogadorId);
		int tripulacaoDepois = tripulacaoAtualDe(jogadorId);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_RECRUTAR);
		recrutamentoPendente = null;
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.put("operacao", AcaoPorto.RECRUTAMENTO_CONFIRMAR)
				.put("sucesso", pendente.sucesso())
				.put("contratados", BigDecimal.valueOf(contratados))
				.put("solicitados", BigDecimal.valueOf(solicitados))
				.put("custo", BigDecimal.valueOf(custo))
				.put("capacidade", BigDecimal.valueOf(capacidade))
				.put("tripulacaoAtual", BigDecimal.valueOf(tripulacaoDepois))
				.put("ouro", BigDecimal.valueOf(ouroDepois));
		if (pendente.teste() != null) {
			extraBuilder.put("teste", pendente.teste().paraJson());
		}
		if (pendente.abandonado()) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.ABANDONADO);
		} else if (pendente.muitasBruxas()) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.MUITAS_BRUXAS);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		String detalhe = "Recrutar em " + posicao.portoId() + ": "
				+ (pendente.abandonado() ? "ABANDONADO (sem teste)"
						: pendente.muitasBruxas() ? "MUITAS BRUXAS (sem teste)"
								: "LIDERANCA " + (pendente.sucesso() ? "SUCESSO" : "FALHA"))
				+ "; contratados " + contratados;
		if (custo > 0) {
			detalhe += " (" + custo + " ouros)";
		}
		return new ResultadoAcao(detalhe, extra, false);
	}

	private ResultadoAcao cancelarRecrutamento(String jogadorId, PosicaoNavio posicao) {
		boolean cancelado = recrutamentoPendente != null && recrutamentoPendente.jogadorId().equals(jogadorId)
				&& recrutamentoPendente.portoId().equals(posicao.portoId());
		recrutamentoPendente = null;
		ObjetoJson extra = extraPorto(ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.put("operacao", AcaoPorto.RECRUTAMENTO_CANCELAR)
				.put("cancelado", cancelado)
				.build());
		return new ResultadoAcao("Recrutamento cancelado sem consumir a atividade de porto", extra, false);
	}

	/**
	 * Registra um ponto de glória pública com a causa correspondente (seção
	 * 9.3), entrega uma carta de glória se o baralho permitir e exige o
	 * descarte obrigatório quando a mão ultrapassa quatro cartas.
	 */
	public synchronized boolean concederGloriaPublica(String jogadorId, MotivoGloria motivo) {
		validarJogador(jogadorId);
		Objects.requireNonNull(motivo, "motivo da glória é obrigatório");
		if (tabuleiro != null) {
			tabuleiro.adicionarGloria(jogadorId, 1);
		}
		Optional<Carta> carta = preparacao == null ? Optional.empty()
				: preparacao.comprarCarta(TipoCarta.GLORIA);
		if (carta.isPresent() && preparacao != null) {
			preparacao.adicionarCartaGloria(jogadorId, carta.get());
			if (preparacao.cartasGloria(jogadorId).size() > limiteMaoGloria(jogadorId)) {
				abrirDescarteObrigatorioGloria(jogadorId);
			}
		}
		if (tabuleiro != null && preparacao != null) {
			tabuleiro.definirReserva("gloria", preparacao.cartasRestantes(TipoCarta.GLORIA));
		}
		int total = tabuleiro == null ? 0 : tabuleiro.gloriaPorJogador().getOrDefault(jogadorId, 0);
		registrosGloria.add(new RegistroGloria(registrosGloria.size() + 1, jogadorId, motivo, total,
				carta.isPresent(), rodadaAtual == null ? 0 : rodadaAtual.numero()));
		registrarMensagemPrivada(jogadorId, "Glória +1 (" + motivo.name() + ")"
				+ (carta.isPresent() ? " e carta de glória" : " (sem cartas de glória disponíveis)"));
		if (carta.isPresent() && preparacao != null
				&& preparacao.cartasGloria(jogadorId).size() <= limiteMaoGloria(jogadorId)) {
			oferecerGloriaPosBatalha(jogadorId, EfeitoPosBatalha.Momento.AO_RECEBER_CARTA, carta.get());
		}
		versao++;
		return true;
	}

	private void descartarCartaGloria(String donoId, Carta carta) {
		if (carta == null) {
			return;
		}
		if (preparacao != null) {
			preparacao.descartarCartaGloria(carta);
		}
		if (donoId == null) {
			return;
		}
		for (String jogador : jogadores) {
			if (jogador.equals(donoId) || capitaesMortos.contains(jogador)) {
				continue;
			}
			if (habilidadeAtiva(jogador, RecolhaCartaGloriaHabilidade.class).isEmpty()) {
				continue;
			}
			estadoRumores.adicionarCartaGloriaParaRecolher(jogador, carta);
		}
	}

	/**
	 * Habilidade do capitão Thomas Nelson (D-79): no início do turno oferece a
	 * recolha das cartas de glória descartadas por outros jogadores, uma de cada
	 * vez e até esgotar o espaço no limite de mão, com opção de recusar (a
	 * recusa retira as cartas da fila de recolha).
	 */
	private void processarRecolhaGloriaDescartada(String jogadorId) {
		if (habilidadeAtiva(jogadorId, RecolhaCartaGloriaHabilidade.class).isEmpty()) {
			return;
		}
		List<Carta> disponiveis = estadoRumores.cartasGloriaParaRecolher(jogadorId);
		if (disponiveis.isEmpty() || decisaoEmAberto != null) {
			return;
		}
		if (preparacao == null || preparacao.cartasGloria(jogadorId).size() >= limiteMaoGloria(jogadorId)) {
			registrarMensagemPrivada(jogadorId, "Habilidade do capitão "
					+ HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS
					+ ": sem espaço no limite de cartas de glória; nenhuma carta recolhida");
			return;
		}
		List<String> opcoes = new ArrayList<>(disponiveis.stream().map(Carta::id).toList());
		opcoes.add(OPCAO_NAO_USAR);
		String idDecisao = "GLORIA_RECOLHA_" + (proximoIdDecisao++);
		registrarMensagemPrivada(jogadorId, "Habilidade do capitão "
				+ HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS
				+ ": cartas de glória descartadas disponíveis para recolha: "
				+ String.join(", ", disponiveis.stream().map(Carta::id).toList()));
		abrirDecisaoTipada(idDecisao, jogadorId,
				"Habilidade do capitão " + HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS
						+ ": escolher uma carta de glória descartada para recolher ou recusar",
				opcoes,
				new ContinuacaoDecisao.ContinuacaoGloriaRecolha(jogadorId, disponiveis),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private void coletarCartaGloriaDescartada(String jogadorId, Carta carta) {
		estadoRumores.removerCartaGloriaParaRecolher(jogadorId, carta);
		if (preparacao == null) {
			return;
		}
		preparacao.removerCartaGloriaDoDescarte(carta.id());
		preparacao.adicionarCartaGloria(jogadorId, carta);
		String detalhe = "Habilidade do capitão " + HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS
				+ ": carta de glória descartada " + carta.id() + " recolhida no início do turno";
		registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		if (preparacao.cartasGloria(jogadorId).size() > limiteMaoGloria(jogadorId)) {
			abrirDescarteObrigatorioGloria(jogadorId);
		} else {
			oferecerGloriaPosBatalha(jogadorId, EfeitoPosBatalha.Momento.AO_RECEBER_CARTA, carta);
		}
		versao++;
	}

	private void abrirDescarteObrigatorioGloria(String jogadorId) {
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		if (mao.size() <= limiteMaoGloria(jogadorId) || decisaoEmAberto != null) {
			return;
		}
		List<String> opcoes = mao.stream().map(Carta::id).toList();
		String idDecisao = "DESCARTE_GLORIA_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId,
				"Mão de glória com " + mao.size() + " cartas: escolher uma para descartar antes de usar qualquer carta",
				opcoes,
				new ContinuacaoDecisao.ContinuacaoDescarteGloria(jogadorId),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private boolean concederGloriaCompraNavio(String jogadorId, TipoNavio tipo) {
		if (tipo != TipoNavio.FRAGATA && tipo != TipoNavio.GALEAO) {
			return false;
		}
		if (!comprasComGloria.add(jogadorId)) {
			return false;
		}
		return concederGloriaPublica(jogadorId, MotivoGloria.PRIMEIRA_FRAGATA_OU_GALEAO);
	}

	private void redistribuirModificacoesJogador(String jogadorId, List<TipoModificacao> mods) {
		definirModificacoes(jogadorId, List.of());
		for (TipoModificacao mod : mods) {
			List<String> livres = tabuleiro.portosSemModificacao();
			if (livres.isEmpty()) {
				modificacoesRedistribuidasPendentes.add(mod);
			} else {
				tabuleiro.definirModificacao(livres.get(0), mod);
			}
		}
	}

	private void redistribuirModificacoesPendentes() {
		while (!modificacoesRedistribuidasPendentes.isEmpty()) {
			List<String> livres = tabuleiro.portosSemModificacao();
			if (livres.isEmpty()) {
				return;
			}
			TipoModificacao mod = modificacoesRedistribuidasPendentes.remove(0);
			tabuleiro.definirModificacao(livres.get(0), mod);
		}
	}

	/**
	 * Redistribui as modificações de uma embarcação afundada ou abandonada
	 * em portos elegíveis (exceções locais permanecem pendentes de catálogo).
	 */
	public synchronized void redistribuirModificacoesDoNavio(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui tabuleiro");
		}
		redistribuirModificacoesJogador(jogadorId, modificacoesDe(jogadorId));
		redistribuirModificacoesPendentes();
		versao++;
	}

	private static List<String> textoArrayOpcional(ObjetoJson comando, String chave) {
		if (comando == null || !comando.contains(chave)) {
			return null;
		}
		ListaJson array = comando.getArray(chave).orElse(null);
		if (array == null) {
			return null;
		}
		List<String> valores = new ArrayList<>();
		for (ValorJson valor : array.values()) {
			if (valor instanceof TextoJson texto) {
				valores.add(texto.value().trim());
			} else {
				return null;
			}
		}
		return valores;
	}

	private static List<Integer> dadosArrayOpcional(ObjetoJson comando, String chave) {
		if (comando == null || !comando.contains(chave)) {
			return null;
		}
		ListaJson array = comando.getArray(chave).orElse(null);
		if (array == null) {
			return null;
		}
		List<Integer> valores = new ArrayList<>();
		for (ValorJson valor : array.values()) {
			if (valor instanceof NumeroJson numero) {
				try {
					valores.add(numero.value().intValueExact());
				} catch (ArithmeticException e) {
					return null;
				}
			} else if (valor instanceof TextoJson texto) {
				try {
					valores.add(Integer.parseInt(texto.value().trim()));
				} catch (NumberFormatException e) {
					return null;
				}
			} else {
				return null;
			}
		}
		return valores;
	}

	private static ListaJson inteirosJson(List<Integer> valores) {
		List<ValorJson> elementos = new ArrayList<>(valores.size());
		for (Integer valor : valores) {
			elementos.add(new NumeroJson(BigDecimal.valueOf(valor)));
		}
		return ListaJson.of(elementos.toArray(ValorJson[]::new));
	}

	private Map<String, ValorJson> mapaEstado(String jogadorId) {
		Map<String, ValorJson> valores = new LinkedHashMap<>();
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		if (estado != null) {
			for (String chave : estado.keys()) {
				valores.put(chave, estado.get(chave));
			}
		}
		return valores;
	}

	private void salvarEstado(String jogadorId, Map<String, ValorJson> valores) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (Map.Entry<String, ValorJson> entrada : valores.entrySet()) {
			builder.put(entrada.getKey(), entrada.getValue());
		}
		estadosPrivados.put(jogadorId, builder.build());
	}

	private int ouroDe(String jogadorId) {
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		if (estado != null) {
			Optional<BigDecimal> ouro = estado.getNumber("ouro");
			if (ouro.isPresent()) {
				return ouro.get().intValue();
			}
		}
		return preparacao == null ? 0 : preparacao.ouro(jogadorId);
	}

	private void definirOuro(String jogadorId, int ouro) {
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		estado.put("ouro", new NumeroJson(BigDecimal.valueOf(Math.max(0, ouro))));
		salvarEstado(jogadorId, estado);
	}

	private EstadoEmbarcacao estadoEmbarcacao(String jogadorId) {
		return EstadoEmbarcacao.de(estadosPrivados.get(jogadorId));
	}

	private void salvarEstadoEmbarcacao(String jogadorId, EstadoEmbarcacao estado) {
		estadosPrivados.put(jogadorId, estado.paraJson());
	}

	private Navio navioDoJogador(String jogadorId) {
		return preparacao == null ? null : preparacao.navio(jogadorId);
	}

	private List<Carga> cargaDe(String jogadorId) {
		return estadoEmbarcacao(jogadorId).cargas(this::mercadoriaDaCargaId);
	}

	private void definirCarga(String jogadorId, List<Carga> cargas) {
		List<Carga> antes = cargaDe(jogadorId);
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId).comCargas(cargas));
		notificarPerdaDeCargas(jogadorId, antes, cargas);
	}

	private void notificarPerdaDeCargas(String jogadorId, List<Carga> antes, List<Carga> depois) {
		if (antes.isEmpty() || depois == null) {
			return;
		}
		List<String> perdidas = new ArrayList<>();
		for (Carga carga : antes) {
			boolean aindaPresente = depois.stream().anyMatch(atual -> atual.id().equals(carga.id()));
			if (!aindaPresente) {
				perdidas.add(carga.id());
			}
		}
		if (perdidas.isEmpty()) {
			return;
		}
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		if (missao == null || estrategia == null) {
			return;
		}
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		for (String cargaId : perdidas) {
			if (missao.status() != Missao.Status.REIVINDICADA) {
				break;
			}
			estrategia.aoPerderCarga(contexto, jogadorId, missao, cargaId);
		}
	}

	private void adicionarCarga(String jogadorId, Carga carga) {
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId)
				.comCargaAdicionada(carga, this::mercadoriaDaCargaId));
	}

	private List<TipoModificacao> modificacoesDe(String jogadorId) {
		List<TipoModificacao> resultado = new ArrayList<>();
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		if (estado == null) {
			return resultado;
		}
		ListaJson array = estado.getArray("modificacoes").orElse(null);
		if (array == null) {
			return resultado;
		}
		for (ValorJson valor : array.values()) {
			if (valor instanceof TextoJson texto) {
				try {
					resultado.add(TipoModificacao.valueOf(texto.value().trim().toUpperCase(Locale.ROOT)));
				} catch (IllegalArgumentException ignored) {
					// tipo desconhecido permanece fora da lista
				}
			}
		}
		return resultado;
	}

	private void definirModificacoes(String jogadorId, List<TipoModificacao> mods) {
		List<TipoModificacao> anteriores = modificacoesDe(jogadorId);
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		estado.put("modificacoes", ListaJson.ofStrings(mods.stream().map(Enum::name).toList()));
		for (TipoModificacao tipo : RegistroModificacoes.PADRAO.tipos()) {
			Optional<AbsorcaoImpactoModificacao> absorcao = RegistroModificacoes.PADRAO
					.capacidade(tipo, AbsorcaoImpactoModificacao.class);
			if (absorcao.isPresent() && (!anteriores.contains(tipo) || !mods.contains(tipo))) {
				estado.remove(absorcao.get().chaveEstadoUsado());
			}
		}
		salvarEstado(jogadorId, estado);
	}

	private Map<String, String> parametrosModificacao(TipoModificacao tipo) {
		if (preparacao == null || tipo == null) {
			return Map.of();
		}
		return preparacao.catalogo().parametrosModificacao(tipo);
	}

	private boolean cascoReforcadoAtivo(String jogadorId) {
		if (jogadorId == null || !jogadores.contains(jogadorId)) {
			return false;
		}
		Optional<AbsorcaoImpactoModificacao> absorcaoOpt = RegistroModificacoes.PADRAO
				.capacidadeDeAlguma(modificacoesDe(jogadorId), AbsorcaoImpactoModificacao.class);
		if (absorcaoOpt.isEmpty()) {
			return false;
		}
		AbsorcaoImpactoModificacao absorcao = absorcaoOpt.get();
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		boolean usado = estado != null && estado.getBoolean(absorcao.chaveEstadoUsado()).orElse(false);
		return absorcao.ativo(parametrosModificacao(absorcao.tipo()), usado);
	}

	private boolean possuiPuas(String jogadorId) {
		return RegistroModificacoes.PADRAO
				.capacidadeDeAlguma(modificacoesDe(jogadorId), PuasCombateModificacao.class)
				.isPresent();
	}

	private void definirCascoReforcadoUsado(String jogadorId, boolean usado) {
		Optional<AbsorcaoImpactoModificacao> absorcao = RegistroModificacoes.PADRAO
				.capacidadeDeAlguma(modificacoesDe(jogadorId), AbsorcaoImpactoModificacao.class);
		if (absorcao.isEmpty()) {
			return;
		}
		String chaveEstado = absorcao.get().chaveEstadoUsado();
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		if (usado) {
			estado.put(chaveEstado, new BooleanoJson(true));
		} else {
			estado.remove(chaveEstado);
		}
		salvarEstado(jogadorId, estado);
	}

	private List<String> armasDe(String jogadorId) {
		List<String> resultado = new ArrayList<>();
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		if (estado == null) {
			return resultado;
		}
		ListaJson array = estado.getArray("armasEspeciais").orElse(null);
		if (array == null) {
			return resultado;
		}
		for (ValorJson valor : array.values()) {
			if (valor instanceof TextoJson texto) {
				resultado.add(texto.value());
			}
		}
		return resultado;
	}

	private void definirArmas(String jogadorId, List<String> armas) {
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		estado.put("armasEspeciais", ListaJson.ofStrings(armas));
		salvarEstado(jogadorId, estado);
	}

	private int danoDe(String jogadorId, LocalImpacto local) {
		return estadoEmbarcacao(jogadorId).dano(local);
	}

	private void definirDano(String jogadorId, LocalImpacto local, int pontos) {
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId).comDano(local, pontos));
	}

	private void aplicarDano(String jogadorId, LocalImpacto local, int delta) {
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId).comDanoAdicional(local, delta));
	}

	private void limparDanos(String jogadorId) {
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId).semDanos());
	}

	private int danoTotalNaoTripulacao(String jogadorId) {
		return estadoEmbarcacao(jogadorId).danoTotalNaoTripulacao();
	}

	private int tripulacaoAtualDe(String jogadorId) {
		return estadoEmbarcacao(jogadorId).tripulacaoAtual(navioDoJogador(jogadorId));
	}

	private void definirTripulacaoAtual(String jogadorId, int tripulacao) {
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId).comTripulacaoAtual(tripulacao));
	}

	private void definirTripulacaoSincronizada(String jogadorId, int tripulacao) {
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId)
				.comTripulacaoAtualSincronizada(tripulacao, navioDoJogador(jogadorId)));
	}

	private void sincronizarDanoTripulacao(String jogadorId) {
		Navio navio = navioDoJogador(jogadorId);
		if (navio == null) {
			return;
		}
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId).sincronizarDanoTripulacao(navio));
	}

	private void aplicarUmPontoDanoTripulacaoJogador(String jogadorId) {
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId)
				.comPerdaDeTripulacao(1, navioDoJogador(jogadorId)));
	}

	private int recuperarTripulacaoJogador(String jogadorId, int quantidade) {
		if (quantidade <= 0) {
			return 0;
		}
		Navio navio = navioDoJogador(jogadorId);
		int maxima = navio == null ? 0 : navio.tripulacao();
		int antes = tripulacaoAtualDe(jogadorId);
		int depois = Math.min(maxima, antes + quantidade);
		int recuperados = Math.max(0, depois - antes);
		if (recuperados > 0) {
			definirTripulacaoSincronizada(jogadorId, depois);
		}
		return recuperados;
	}

	private String mercadoriaDaCargaId(String id) {
		return preparacao == null ? "" : preparacao.catalogo().mercadoriaDaCarta(id).orElse("");
	}

	private String mercadoriaDaFicha(Ficha ficha) {
		return ficha == null || preparacao == null ? ""
				: preparacao.catalogo().mercadoriaDaFicha(ficha.id()).orElse("");
	}

	private Carta cartaCargaPorId(String id) {
		return cartaPorId(TipoCarta.CARGA, id);
	}

	/**
	 * Descarta ao monte de carga somente quando o id corresponde a uma carta de
	 * carga do catálogo; cargas especiais de missão (ex.: joias) não poluem o
	 * baralho.
	 */
	private void descartarCartaCargaSeCatalogo(String cargaId) {
		if (preparacao == null || cargaId == null) {
			return;
		}
		cartaDoCatalogo(TipoCarta.CARGA, cargaId).ifPresent(preparacao::descartarCartaCarga);
	}

	private Carta cartaPorId(TipoCarta tipo, String id) {
		return cartaDoCatalogo(tipo, id)
				.orElseGet(() -> new Carta(id, tipo, Carta.TEXTO_PENDENTE, false, true));
	}

	private Optional<Carta> cartaDoCatalogo(TipoCarta tipo, String id) {
		if (preparacao == null || id == null) {
			return Optional.empty();
		}
		for (Carta carta : preparacao.catalogo().cartas(tipo)) {
			if (carta.id().equals(id)) {
				return Optional.of(carta);
			}
		}
		return Optional.empty();
	}

	private record ResultadoInvestigacao(boolean verdadeiro, String detalhePublico, boolean cartaRevelada,
			String efeitoCodigo, String efeitoDetalhe, boolean escolhaPendente, Rumor rumor,
			boolean cartaMantida, boolean cartaDescartada, boolean gloriaGanha,
			boolean cartaGloriaConcedida, int ouroRecebido) {
	}

	private void sincronizarMissoes() {
		if (preparacao == null || !preparacao.revelada()) {
			return;
		}
		if (!missoesAtivas.inicializadas()) {
			missoesAtivas.inicializar(preparacao.missoesReveladas());
		}
		if (tabuleiro != null) {
			tabuleiro.definirMissoesReveladas(missoesAtivas.cartasRevelaveisNoTabuleiro());
		}
	}

	private Missao localizarMissao(String id) {
		sincronizarMissoes();
		return missoesAtivas.localizar(id);
	}

	private Missao missaoAtivaDoJogador(String jogadorId) {
		sincronizarMissoes();
		return missoesAtivas.ativaDoJogador(jogadorId);
	}

	private int contadorMissao(String jogadorId, String missaoId) {
		return missoesAtivas.contador(jogadorId, missaoId);
	}

	private int incrementarContadorMissao(String jogadorId, String missaoId) {
		return missoesAtivas.incrementarContador(jogadorId, missaoId);
	}

	private Set<String> portosMissao(String jogadorId, String missaoId) {
		return missoesAtivas.portos(jogadorId, missaoId);
	}

	private void adicionarPostoMissao(String jogadorId, String missaoId, String portoId) {
		missoesAtivas.adicionarPorto(jogadorId, missaoId, portoId);
	}

	private void definirPrazoMissao(String jogadorId, String missaoId, int prazo) {
		missoesAtivas.definirPrazo(jogadorId, missaoId, prazo);
	}

	private int prazoMissao(String jogadorId, String missaoId) {
		return missoesAtivas.prazo(jogadorId, missaoId);
	}

	private void limparEstadoMissao(String jogadorId, String missaoId) {
		missoesAtivas.limparEstado(jogadorId, missaoId);
	}

	private void registrarOrigemCarga(String jogadorId, String cargaId, String portoId) {
		missoesAtivas.registrarOrigemCarga(jogadorId, cargaId, portoId);
	}

	private String origemCarga(String jogadorId, String cargaId) {
		return missoesAtivas.origemCarga(jogadorId, cargaId);
	}

	private void removerOrigemCarga(String jogadorId, String cargaId) {
		missoesAtivas.removerOrigemCarga(jogadorId, cargaId);
	}

	private boolean possuiBeneficioMissao(String jogadorId, String codigo) {
		return missoesAtivas.possuiBeneficio(jogadorId, codigo);
	}

	private void ativarBeneficioMissao(String jogadorId, String codigo) {
		missoesAtivas.ativarBeneficio(jogadorId, codigo);
	}

	private void verificarPrazoMissoes(String jogadorId) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		if (missao == null) {
			return;
		}
		OptionalInt prazo = missoesAtivas.prazoArmazenado(jogadorId, missao.id());
		if (prazo.isEmpty()) {
			return;
		}
		int restante = prazo.getAsInt() - 1;
		missoesAtivas.definirPrazo(jogadorId, missao.id(), restante);
		if (restante >= 0) {
			return;
		}
		String efeito = missao.detalhes().efeito().codigo();
		falharMissao(missao, jogadorId, "prazo de ações expirado");
		RegistroEfeitos.PADRAO.missao().obter(efeito)
				.ifPresent(estrategia -> estrategia.aoExpirarPrazo(new ContextoEfeitoPartida(this), jogadorId,
						missao));
	}

	private static Nacao nacaoCorsaria(Missao missao) {
		if (missao == null) {
			return null;
		}
		return RegistroEfeitos.PADRAO.missao()
				.obter(missao.detalhes().efeito().codigo())
				.map(EfeitoMissao::nacaoCorsaria)
				.orElse(null);
	}

	private static EfeitoMissao registroMissao(Missao missao) {
		if (missao == null) {
			return null;
		}
		return RegistroEfeitos.PADRAO.missao()
				.obter(missao.detalhes().efeito().codigo())
				.orElse(null);
	}

	private void aplicarReivindicacaoMissao(String jogadorId, Missao missao) {
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null) {
			estrategia.aoReivindicar(new ContextoEfeitoPartida(this), jogadorId, missao);
		}
	}

	private void aplicarInicioTurnoMissao(String jogadorId) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null) {
			estrategia.aoIniciarTurno(new ContextoEfeitoPartida(this), jogadorId, missao);
		}
	}

	private void encerrarMissaoAtiva(String jogadorId, Missao missao, boolean concluida) {
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null) {
			estrategia.aoEncerrarMissao(new ContextoEfeitoPartida(this), jogadorId, missao, concluida);
		}
	}

	private void aplicarEntradaEmZonaMaritimaMissao(String jogadorId, String zonaId) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null) {
			estrategia.aoEntrarEmZonaMaritima(new ContextoEfeitoPartida(this), jogadorId, missao, zonaId);
		}
	}

	private boolean abrirDecisaoSaidaPortoMissao(String jogadorId, PosicaoNavio origem,
			PosicaoNavio destino) {
		if (!origem.emPorto() || destino.emPorto() || decisaoEmAberto != null) {
			return false;
		}
		Missao missao = missaoAtivaDoJogador(jogadorId);
		if (missao == null || !missao.reivindicadaPor(jogadorId)) {
			return false;
		}
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia == null) {
			return false;
		}
		Optional<EfeitoMissao.OfertaSaidaPorto> oferta = estrategia.aoSairDoPorto(
				new ContextoEfeitoPartida(this), jogadorId, missao, origem.portoId());
		if (oferta.isEmpty()) {
			return false;
		}
		EfeitoMissao.OfertaSaidaPorto dados = oferta.get();
		abrirDecisaoTipada(DECISAO_MISSAO_SAIDA_PORTO + (proximoIdDecisao++), jogadorId,
				dados.descricao(), dados.opcoes(), List.of(),
				new ContinuacaoDecisao.ContinuacaoSaidaPortoMissao(jogadorId, missao.id(),
						origem.portoId(), dados),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		return true;
	}

	private void executarSaidaPortoMissao(ContinuacaoDecisao.ContinuacaoSaidaPortoMissao escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Missao missao = localizarMissao(escolha.missaoId());
		String nomeCarta = nomeMissaoTexto(missao);
		if (missao == null || !missao.reivindicadaPor(jogadorId)) {
			registrarMensagemPrivada(jogadorId,
					nomeCarta + ": decisão de libertação ignorada; a missão não está mais ativa");
			return;
		}
		EfeitoMissao.OfertaSaidaPorto oferta = escolha.oferta();
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (!oferta.opcaoAceitar().equals(opcaoNormalizada)) {
			String detalhe = nomeCarta + ": prisioneiro mantido a bordo; a missão continua ativa para "
					+ "conclusão em Nassau (" + missao.detalhes().recompensaOuro() + " ouros)";
			registrarEventoPublico(jogadorId, "MISSAO", detalhe);
			registrarMensagemPrivada(jogadorId, detalhe);
			return;
		}
		aplicarLibertacaoPrisioneiro(missao, jogadorId, oferta);
	}

	private void aplicarLibertacaoPrisioneiro(Missao missao, String jogadorId,
			EfeitoMissao.OfertaSaidaPorto oferta) {
		String nomeCarta = nomeMissaoTexto(missao);
		Carta cartaEspecialista = oferta.cartaEspecialista();
		TipoEspecialista tipo = new Especialista(jogadorId, cartaEspecialista, cartaEspecialista.detalhes())
				.tipo();
		String nomeEspecialista = oferta.nomeEspecialista().isBlank() ? nomeTipoEspecialista(tipo)
				: oferta.nomeEspecialista();
		boolean especialistaAdicionado = false;
		if (!possuiEspecialista(jogadorId, tipo)) {
			contratarEspecialista(jogadorId, cartaEspecialista);
			especialistaAdicionado = true;
		}
		Nacao nacaoRecompensa = oferta.nacaoRecompensa();
		boolean recompensaConcedida = nacaoRecompensa != null && nacaoRecompensa != Nacao.DESCONHECIDA;
		if (recompensaConcedida) {
			adicionarRecompensa(jogadorId, nacaoRecompensa, 1, "MISSAO:" + missao.id());
		}
		ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missao, jogadorId, 0);
		String detalhe = nomeCarta + ": prisioneiro libertado e contratado como especialista "
				+ nomeEspecialista + " (anula 1 impacto na tripulação uma vez por batalha/ataque, "
				+ "permanente enquanto contratado)"
				+ (recompensaConcedida ? "; +1 recompensa " + nacaoRecompensa.name() : "")
				+ "; missão concluída";
		registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("missao", missao.id())
				.put("operacao", "LIBERTAR_PRISIONEIRO")
				.put("sucesso", true)
				.put("prisioneiroLibertado", true)
				.put("especialista", nomeEspecialista)
				.put("especialistaConcedido", especialistaAdicionado);
		preencherConclusaoMissao(extra, missao, resultado, jogadorId);
		if (recompensaConcedida) {
			extra.put("recompensaNacao", nacaoRecompensa.name());
		}
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null) {
			estrategia.camposConclusaoMissao(extra, missao);
		}
		extra.put("efeitoEncerradoTexto", nomeCarta + " encerrado: prisioneiro libertado e contratado "
				+ "como especialista " + nomeEspecialista);
		extraResultadoDecisao = extra.build();
		versao++;
	}

	private void executarMissaoConcluirVenda(ContinuacaoDecisao.ContinuacaoMissaoConcluirVenda escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Missao missao = localizarMissao(escolha.missaoId());
		String nomeCarta = nomeMissaoTexto(missao);
		if (missao == null || !missao.reivindicadaPor(jogadorId)
				|| missao.status() != Missao.Status.REIVINDICADA) {
			registrarMensagemPrivada(jogadorId, nomeCarta
					+ ": decisão de conclusão na venda ignorada; a missão não está mais ativa");
			return;
		}
		EfeitoMissao.OfertaConclusaoVenda oferta = escolha.oferta();
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (!opcaoNormalizada.isEmpty() && !oferta.opcoes().isEmpty()
				&& !oferta.opcoes().contains(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para a decisão da missão " + nomeCarta + ": " + opcaoNormalizada);
		}
		if (!oferta.opcaoConcluir().equals(opcaoNormalizada)) {
			String detalhe = nomeCarta
					+ ": jogador optou por continuar vendendo; a missão permanece ativa";
			registrarEventoPublico(jogadorId, "MISSAO", detalhe);
			registrarMensagemPrivada(jogadorId, detalhe);
			extraResultadoDecisao = ObjetoJson.builder()
					.put("missao", missao.id())
					.put("operacao", "CONTINUAR_VENDA")
					.put("sucesso", false)
					.put("decisaoMissao", "CONTINUAR_VENDENDO")
					.put("missaoConcluida", false)
					.put("missaoMantida", true)
					.put("missaoRemovidaDoTabuleiro", false)
					.build();
			return;
		}
		int recompensa = missao.detalhes().recompensaOuro();
		ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missao, jogadorId, recompensa);
		String detalhe = nomeCarta + ": missão concluída por decisão na venda";
		registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("missao", missao.id())
				.put("operacao", "CONCLUIR_VENDA")
				.put("sucesso", true)
				.put("decisaoMissao", "CONCLUIR_MISSAO")
				.put("missaoMantida", false);
		preencherConclusaoMissao(extra, missao, resultado, jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null) {
			estrategia.camposConclusaoMissao(extra, missao);
		}
		extraResultadoDecisao = extra.build();
	}

	private int prioridadeEncontroPirataMissao(String jogadorId) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		return estrategia == null ? 0
				: estrategia.prioridadeEncontroPirata(new ContextoEfeitoPartida(this), jogadorId, missao);
	}

	private boolean npcNavalIgnoraJogadorPelaMissao(String jogadorId, Nacao nacaoNpc) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		return estrategia != null && estrategia.npcNavalIgnoraJogador(new ContextoEfeitoPartida(this),
				jogadorId, missao, nacaoNpc);
	}

	private boolean jogadorTratadoComoPirataPelaMissao(String jogadorId, Nacao nacaoNpc) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		return estrategia != null && estrategia.npcNavalTrataJogadorComoPirata(new ContextoEfeitoPartida(this),
				jogadorId, missao, nacaoNpc);
	}

	private String textoNpcNavalIgnoraJogadorPelaMissao(String jogadorId, Nacao nacaoNpc) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia == null) {
			return "";
		}
		return estrategia.textoNpcNavalIgnoraJogador(new ContextoEfeitoPartida(this), jogadorId, missao,
				nacaoNpc);
	}

	private TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto) {
		return executarTestePericiaCriterio(jogadorId, pericia, contexto, TestePericia.Criterio.SUCESSO);
	}

	private TestePericia executarTestePericiaCriterio(String jogadorId, Pericia pericia, String contexto,
			TestePericia.Criterio criterio) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		int valorPericia = capitao == null ? 0 : capitao.valor(pericia);
		List<TestePericia.Modificador> modificadores = new ArrayList<>(ganchos.modificadoresTeste(this,
				jogadorId, pericia, contexto));
		if (pericia == Pericia.NAVEGACAO && CONTEXTO_ATAQUE_MERCANTE.equals(contexto)) {
			Optional<HabilidadeAtiva<ModificadorTestePericiaHabilidade>> ativa = habilidadeAtiva(jogadorId,
					ModificadorTestePericiaHabilidade.class);
			if (ativa.isPresent() && ativa.get().estrategia()
					.ativaEmAtaqueMercante(ativa.get().habilidade())) {
				List<TestePericia.Modificador> modsHabilidade = ativa.get().estrategia()
						.modificadores(ativa.get().habilidade());
				modificadores.addAll(modsHabilidade);
				if (!modsHabilidade.isEmpty()) {
					registrarMensagemPrivada(jogadorId, "Habilidade do capitão "
							+ HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS
							+ ": dado adicional em ataque mercante");
				}
			}
		}
		String idTeste = "T" + (proximoTesteId++);
		TestePericia teste = TestePericia.executar(idTeste, jogadorId, pericia, valorPericia, modificadores,
				criterio, contexto, dado);
		testesPericia.add(teste);
		return teste;
	}

	private void atribuirMissaoEExporNova(String jogadorId, Missao missao) {
		missao.reivindicar(jogadorId);
		int prazo = missao.parametroInteiro("prazo-acoes", 0);
		if (prazo > 0) {
			definirPrazoMissao(jogadorId, missao.id(), prazo);
		}
		if (preparacao != null) {
			preparacao.revelarMissaoDoBaralho().ifPresent(nova -> {
				missoesAtivas.adicionar(new Missao(nova));
				registrarEventoPublico(jogadorId, EVENTO_MISSAO_REVELADA,
						"Nova missão disponível no porto " + nomePorto(nova.detalhes().local()));
			});
		}
		sincronizarMissoes();
		aplicarReivindicacaoMissao(jogadorId, missao);
	}

	private ResultadoAcao executarMissaoPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		return executarMissaoPorto(jogadorId, sequencia, comando, posicao, null);
	}

	private ResultadoAcao executarMissaoPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao, com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo tipada) {
		String operacao = textoObrigatorio(comando, "operacao");
		operacao = operacao == null ? "REIVINDICAR" : operacao.toUpperCase(Locale.ROOT);
		String missaoId = textoObrigatorio(comando, "missao");
		if (missaoId == null) {
			missaoId = textoObrigatorio(comando, "carta");
		}
		if (missaoId == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Informe a missão no campo 'missao'");
		}
		if (tipada instanceof com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.ReivindicarMissao) {
			return reivindicarMissaoPorto(jogadorId, sequencia, missaoId, posicao);
		}
		if (tipada instanceof com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.ConcluirMissao) {
			return concluirMissaoPorto(jogadorId, sequencia, missaoId, posicao);
		}
		if (tipada instanceof com.dsg.nexusmod.mermar.dominio.comando.ComandoJogo.ProgressoMissao) {
			return executarProgressoMissao(jogadorId, sequencia, missaoId, posicao);
		}
		return switch (operacao) {
			case "REIVINDICAR" -> reivindicarMissaoPorto(jogadorId, sequencia, missaoId, posicao);
			case "CONCLUIR" -> concluirMissaoPorto(jogadorId, sequencia, missaoId, posicao);
			case "PROGRESSO" -> executarProgressoMissao(jogadorId, sequencia, missaoId, posicao);
			default -> throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Operação de missão desconhecida: " + operacao);
		};
	}

	private ResultadoAcao executarProgressoMissao(String jogadorId, long sequencia, String missaoId,
			PosicaoNavio posicao) {
		Missao missao = localizarMissao(missaoId);
		if (missao == null || !missao.reivindicadaPor(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_NAO_REIVINDICADA,
					"Missão não reivindicada por " + jogadorId + ": " + missaoId);
		}
		EfeitoMissao estrategia = registroMissao(missao);
		String portoId = posicao == null ? "" : posicao.portoId();
		EfeitoMissao.ResultadoProgresso progresso = estrategia == null ? null
				: estrategia.progresso(new ContextoEfeitoPartida(this), jogadorId, sequencia, missao, portoId)
						.orElse(null);
		if (progresso == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Missão " + missaoId + " não possui progresso de postos comerciais");
		}
		TestePericia teste = progresso.teste();
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "PROGRESSO")
				.put("missao", missao.id())
				.put("porto", portoId)
				.put("sucesso", teste.sucesso())
				.put("teste", teste.paraJson())
				.put("ouroRecebido", BigDecimal.valueOf(progresso.ouroRecebido()))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.put("postos", BigDecimal.valueOf(progresso.postosEstabelecidos()))
				.put("postosNecessarios", BigDecimal.valueOf(progresso.postosNecessarios()));
		return new ResultadoAcao("Missão " + missao.id() + ": posto comercial em " + portoId
				+ (teste.sucesso() ? " estabelecido" : " não estabelecido") + " ("
				+ progresso.postosEstabelecidos() + "/" + progresso.postosNecessarios() + ")",
				extraPorto(extraBuilder.build()), false);
	}

	private ResultadoAcao reivindicarMissaoPorto(String jogadorId, long sequencia, String missaoId,
			PosicaoNavio posicao) {
		Missao missao = localizarMissao(missaoId);
		if (missao == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_INVALIDA,
					"Missão não exposta no tabuleiro: " + missaoId);
		}
		if (!missao.disponivel()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Missão indisponível para reivindicação: " + missaoId);
		}
		if (!missao.efeitoProvisorioAplicavel()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_PLACEHOLDER,
					"Missão " + missaoId + " sem dados estruturados para jogar (placeholder): "
							+ missao.motivoPlaceholder());
		}
		if (!posicao.portoId().equals(missao.portoReivindicacao())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					"Missão " + missaoId + " deve ser reivindicada no porto " + missao.portoReivindicacao());
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_MISSAO);
		int turnoDoJogador = turnosJogados.getOrDefault(jogadorId, 0);
		if (!missao.podeTentar(jogadorId, turnoDoJogador)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_TENTATIVA_MESMO_TURNO,
					"Nova tentativa para a missão " + missaoId + " exige o próximo turno e outra ação de porto");
		}
		EfeitoMissao estrategia = registroMissao(missao);
		ContextoEfeitoPartida contexto = estrategia == null ? null : new ContextoEfeitoPartida(this);
		if (estrategia != null) {
			estrategia.validarReivindicacao(contexto, jogadorId, sequencia, missaoId, missao);
		}
		int seguroPago = estrategia == null ? 0
				: estrategia.pagarSeguroReivindicacao(contexto, jogadorId, missao);
		boolean visitaMarques = missao.requisito() == Pericia.INFLUENCIA
				&& portoEhFrances(posicao.portoId())
				&& possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.VISITA_AO_MARQUES);
		TestePericia teste = null;
		if (missao.requisito() != null && !visitaMarques) {
			teste = executarTestePericia(jogadorId, missao.requisito(), AcaoPorto.ATIVIDADE_MISSAO);
			ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
			if (reacao != null) {
				abrirDecisaoReacaoTeste(jogadorId, reacao,
						new ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoReivindicar(jogadorId,
								reacao.carta().id(), reacao.gloria(), missao.id(), teste));
				ObjetoJson.Builder extraReacao = ObjetoJson.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
						.put("operacao", "REIVINDICAR")
						.put("missao", missao.id())
						.put("teste", teste.paraJson())
						.put("escolhaPendente", true)
						.put("reacaoGloria", reacao.gloria().efeitoCodigo());
				if (seguroPago > 0) {
					extraReacao.put("seguroPago", BigDecimal.valueOf(seguroPago))
							.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
				}
				ObjetoJson extra = extraPorto(extraReacao.build());
				return new ResultadoAcao("Tentativa de reivindicar a missão " + missao.id()
						+ ": oferta de reação ao teste de " + nomePericiaTeste(teste), extra, false);
			}
		}
		return finalizarReivindicacaoMissao(jogadorId, missao, teste, visitaMarques, seguroPago);
	}

	private ResultadoAcao finalizarReivindicacaoMissao(String jogadorId, Missao missao, TestePericia teste,
			boolean visitaMarques, int seguroPago) {
		int turnoDoJogador = turnosJogados.getOrDefault(jogadorId, 0);
		if (teste != null && !teste.sucesso()) {
			missao.registrarFalha(jogadorId, turnoDoJogador);
			acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
			ObjetoJson.Builder extraFalha = ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
					.put("operacao", "REIVINDICAR")
					.put("missao", missao.id())
					.put("sucesso", false)
					.put("teste", teste.paraJson())
					.put("missaoMantidaDisponivel", true);
			if (seguroPago > 0) {
				extraFalha.put("seguroPago", BigDecimal.valueOf(seguroPago))
						.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
			}
			ObjetoJson extra = extraPorto(extraFalha.build());
			String detalheFalha = "Tentativa de reivindicar a missão " + missao.id()
					+ " frustrada; missão continua disponível";
			if (seguroPago > 0) {
				detalheFalha += " (seguro de " + seguroPago + " ouros pago e não reembolsado)";
			}
			return new ResultadoAcao(detalheFalha, extra, false);
		}
		EfeitoMissao estrategia = registroMissao(missao);
		ContextoEfeitoPartida contexto = estrategia == null ? null : new ContextoEfeitoPartida(this);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		Missao atual = missaoAtivaDoJogador(jogadorId);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", missao.id())
				.put("sucesso", true);
		if (seguroPago > 0) {
			extraBuilder.put("seguroPago", BigDecimal.valueOf(seguroPago))
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		}
		if (teste != null) {
			extraBuilder.put("teste", teste.paraJson());
		}
		if (visitaMarques) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.VISITA_AO_MARQUES);
		}
		if (atual == null) {
			String portoId = acaoPortoAtual.portoId();
			String zonaId = acaoPortoAtual.zonaId();
			atribuirMissaoEExporNova(jogadorId, missao);
			extraBuilder.put("novaMissao", ultimaMissaoReveladaId());
			if (estrategia != null) {
				estrategia.camposReivindicacaoMissao(contexto, jogadorId, missao, extraBuilder);
			}
			ResultadoCombateReivindicacao combate = combaterNaReivindicacaoMissao(jogadorId, missao,
					estrategia, contexto);
			if (combate != null) {
				return resultadoReivindicacaoComCombate(jogadorId, missao, estrategia, combate,
						extraBuilder, portoId, zonaId);
			}
			return new ResultadoAcao("Missão " + nomeMissaoTexto(missao) + " reivindicada por " + jogadorId,
					extraPorto(extraBuilder.build()), false);
		}
		String idDecisao = "MISSAO_ESCOLHA_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId,
				"Limite de uma missão por jogador: escolher qual conservar",
				List.of(atual.id(), missao.id()),
				new ContinuacaoDecisao.ContinuacaoMissaoEscolha(jogadorId, atual.id(), missao.id()),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		extraBuilder.put("escolhaPendente", true).put("missaoAtual", atual.id());
		return new ResultadoAcao("Missão " + nomeMissaoTexto(missao)
				+ " disponível para reivindicação; escolher qual missão conservar",
				extraPorto(extraBuilder.build()), false);
	}

	private record ResultadoCombateReivindicacao(EfeitoMissao.AdversarioCombateTripulacao adversario,
			Tripulacao combate, boolean encerrado, boolean vitoria, boolean empate, boolean derrota) {
	}

	private ResultadoCombateReivindicacao combaterNaReivindicacaoMissao(String jogadorId, Missao missao,
			EfeitoMissao estrategia, ContextoEfeitoPartida contexto) {
		if (estrategia == null) {
			return null;
		}
		String portoId = acaoPortoAtual == null ? missao.portoReivindicacao() : acaoPortoAtual.portoId();
		EfeitoMissao.AdversarioCombateTripulacao adversario = estrategia
				.adversarioCombateTripulacaoNaReivindicacao(contexto, jogadorId, missao, portoId)
				.orElse(null);
		if (adversario == null) {
			return null;
		}
		Tripulacao combate = iniciarCombateTripulacao(jogadorId, adversario.id(), adversario.tripulacao(),
				adversario.lideranca());
		boolean encerrado = combate.encerrado();
		boolean vitoria = encerrado && jogadorId.equals(combate.vencedorId());
		boolean empate = encerrado && combate.vencedorId() == null;
		boolean derrota = encerrado && !vitoria && !empate;
		return new ResultadoCombateReivindicacao(adversario, combate, encerrado, vitoria, empate, derrota);
	}

	private ResultadoAcao resultadoReivindicacaoComCombate(String jogadorId, Missao missao,
			EfeitoMissao estrategia, ResultadoCombateReivindicacao combate, ObjetoJson.Builder extraBuilder,
			String portoId, String zonaId) {
		EfeitoMissao.AdversarioCombateTripulacao adversario = combate.adversario();
		String nomeCarta = nomeMissaoTexto(missao);
		String adversarioDetalhe = adversario.nome() + " (tripulação " + adversario.tripulacao()
				+ ", Liderança " + adversario.lideranca() + ")";
		boolean encerrado = combate.encerrado();
		boolean vitoria = combate.vitoria();
		boolean empate = combate.empate();
		boolean derrota = combate.derrota();
		boolean missaoConcluida = missao.status() == Missao.Status.CONCLUIDA;
		boolean missaoRemovida = missao.status() != Missao.Status.REIVINDICADA;
		extraBuilder
				.put("adversarioNome", adversario.nome())
				.put("adversarioTripulacao", BigDecimal.valueOf(adversario.tripulacao()))
				.put("adversarioLideranca", BigDecimal.valueOf(adversario.lideranca()))
				.put("combateEncerrado", encerrado)
				.put("combateDesfecho", combate.combate().desfecho().name())
				.put("vitoria", vitoria)
				.put("empate", empate)
				.put("derrota", derrota)
				.put("missaoConcluida", missaoConcluida)
				.put("capitaoMorto", capitaesMortos.contains(jogadorId))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (!encerrado) {
			extraBuilder.put("sucesso", true)
					.put("combateEmAndamento", true)
					.put("missaoMantida", true)
					.put("missaoRemovidaDoTabuleiro", false)
					.put("missaoCarta", missao.paraJson())
					.put("desfechoCombateTexto", nomeCarta + ": combate de tripulação contra "
							+ adversarioDetalhe + " em andamento");
			return new ResultadoAcao(nomeCarta + ": reivindicada; combate de tripulação contra "
					+ adversarioDetalhe + " em andamento",
					extraPortoCom(portoId, zonaId, extraBuilder.build()), false);
		}
		if (missaoConcluida) {
			int ouroRecebido = missao.detalhes().recompensaOuro();
			String desfecho = (vitoria
					? nomeCarta + ": vitória no combate de tripulação contra " + adversarioDetalhe
					: nomeCarta + ": combate de tripulação contra " + adversarioDetalhe
							+ " empatou sem vencedor")
					+ "; sobreviveu e a missão foi concluída com +" + ouroRecebido + " ouros";
			extraBuilder.put("sucesso", true)
					.put("missaoConcluida", true)
					.put("missaoRemovidaDoTabuleiro", true)
					.put("missaoMantida", false)
					.put("missaoCarta", missao.paraJson())
					.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido))
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
					.put("desfechoCombateTexto", desfecho);
			if (estrategia != null) {
				estrategia.camposConclusaoMissao(extraBuilder, missao);
			}
			return new ResultadoAcao(desfecho, extraPortoCom(portoId, zonaId, extraBuilder.build()),
					false);
		}
		String desfecho = nomeCarta + ": derrota no combate de tripulação contra " + adversarioDetalhe
				+ "; o capitão morreu";
		extraBuilder.put("sucesso", false)
				.put("combateEmAndamento", false)
				.put("missaoFalhada", missaoRemovida)
				.put("missaoRemovidaDoTabuleiro", missaoRemovida)
				.put("missaoMantida", !missaoRemovida)
				.put("missaoCarta", missao.paraJson())
				.put("desfechoCombateTexto", desfecho);
		return new ResultadoAcao(desfecho, extraPortoCom(portoId, zonaId, extraBuilder.build()), false);
	}

	private String ultimaMissaoReveladaId() {
		return missoesAtivas.ultimaDisponivelId();
	}

	private ResultadoAcao concluirMissaoPorto(String jogadorId, long sequencia, String missaoId,
			PosicaoNavio posicao) {
		Missao missao = localizarMissao(missaoId);
		if (missao == null || !missao.reivindicadaPor(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_NAO_REIVINDICADA,
					"Missão não reivindicada por " + jogadorId + ": " + missaoId);
		}
		if (!missao.efeitoProvisorioAplicavel()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_PLACEHOLDER,
					"Conclusão da missão " + missaoId + " sem dados estruturados (placeholder): "
							+ missao.motivoPlaceholder());
		}
		TipoConclusaoMissao tipo = missao.detalhes().conclusaoMissao();
		if (tipo != TipoConclusaoMissao.ACAO_PORTO && tipo != TipoConclusaoMissao.TRANSPORTE_ENTRE_PORTOS
				&& tipo != TipoConclusaoMissao.SEQUENCIA_DE_TESTES
				&& tipo != TipoConclusaoMissao.PROGRESSO_EM_PORTOS
				&& tipo != TipoConclusaoMissao.COMBATE_TRIPULACAO) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Conclusão da missão " + missaoId + " pelo tipo " + tipo
							+ " não é feita pela ação de porto: " + mensagemConclusaoForaDoPorto(tipo));
		}
		EfeitoMissao estrategia = registroMissao(missao);
		ContextoEfeitoPartida contexto = estrategia == null ? null : new ContextoEfeitoPartida(this);
		Optional<String> localConclusao = missao.localConclusao();
		boolean portoValidadoPelaEstrategia = estrategia != null
				&& estrategia.validarPortoConclusaoProprio(contexto, jogadorId, sequencia, missaoId, missao,
						posicao.portoId());
		if (!portoValidadoPelaEstrategia && localConclusao.isPresent()
				&& !posicao.portoId().equals(localConclusao.get())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					"Missão " + missaoId + " deve ser concluída no porto " + localConclusao.get());
		}
		if (estrategia != null) {
			estrategia.validarConclusaoPorto(contexto, jogadorId, sequencia, missaoId, missao,
					posicao.portoId());
		}
		if (estrategia != null && estrategia.concluirForaDoPorto()) {
			return concluirMissaoForaDoPorto(jogadorId, sequencia, missao, posicao, estrategia);
		}
		if (tipo == TipoConclusaoMissao.COMBATE_TRIPULACAO) {
			return concluirMissaoComCombateTripulacao(jogadorId, sequencia, missaoId, missao, estrategia,
					contexto, posicao);
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_MISSAO);
		if (tipo == TipoConclusaoMissao.SEQUENCIA_DE_TESTES) {
			return concluirSequenciaTestes(jogadorId, missao, estrategia);
		}
		int ouroBase = ouroConclusaoMissao(missao, jogadorId);
		EfeitoMissao.RecompensaConclusao recompensa = estrategia == null
				? new EfeitoMissao.RecompensaConclusao(ouroBase, null)
				: estrategia.recompensaConclusao(contexto, jogadorId, missao, posicao.portoId(), ouroBase);
		int ouroRecebido = recompensa.ouro();
		Nacao nacaoRecompensa = recompensa.nacao();
		boolean descartaExcedente = estrategia != null && estrategia.descartaExcedenteRecompensa();
		int rumores = missao.parametroInteiro("recompensa-rumor", 0);
		int cargasPedidas = missao.parametroInteiro("recompensa-carga", 0);
		if (rumores > 0 && !descartaExcedente) {
			if (rumoresSecretos(jogadorId).size() + rumores > limiteRumores(jogadorId)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_PLACEHOLDER,
						"Recompensa de rumor da missão " + missaoId
								+ ": limite de rumores atingido (" + limiteRumores(jogadorId) + ")");
			}
			if (preparacao == null || preparacao.cartasRestantes(TipoCarta.RUMOR) < rumores) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.CONTEUDO_INSUFICIENTE,
						"Baralho de rumores insuficiente para a recompensa da missão " + missaoId);
			}
		}
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		Rumor rumorRecebido = null;
		List<String> cargasRecebidas = List.of();
		List<String> avisosRecompensa = List.of();
		int cargasDescartadas = 0;
		int rumoresDescartados = 0;
		if (descartaExcedente) {
			RecompensaMissaoComDescarte aplicada = aplicarRecompensaMissaoComDescarte(jogadorId, missao,
					rumores, cargasPedidas);
			rumorRecebido = aplicada.rumorRecebido();
			cargasRecebidas = aplicada.cargasRecebidas();
			cargasDescartadas = aplicada.cargasDescartadas();
			rumoresDescartados = aplicada.rumoresDescartados();
			avisosRecompensa = aplicada.avisos();
		} else {
			if (rumores > 0) {
				Carta cartaRumor = preparacao.comprarCarta(TipoCarta.RUMOR).orElseThrow(
						() -> new RegraJogoException(RegraJogoException.CONTEUDO_INSUFICIENTE,
								"Baralho de rumores esgotado para a recompensa da missão " + missaoId));
				rumorRecebido = new Rumor(cartaRumor);
				adicionarRumorSecreto(jogadorId, rumorRecebido);
				registrarMensagemPrivada(jogadorId,
						"Recompensa da missão " + missao.id() + ": rumor obtido em segredo");
			}
			cargasRecebidas = concederCargaMissao(jogadorId, cargasPedidas);
		}
		if (nacaoRecompensa != null && nacaoRecompensa != Nacao.DESCONHECIDA) {
			adicionarRecompensa(jogadorId, nacaoRecompensa, 1, "MISSAO:" + missao.id());
		}
		ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missao, jogadorId, ouroRecebido);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("sucesso", true);
		preencherConclusaoMissao(extraBuilder, missao, resultado, jogadorId);
		if (rumorRecebido != null) {
			extraBuilder.put("rumor", rumorRecebido.paraJson());
		}
		if (!cargasRecebidas.isEmpty()) {
			extraBuilder.putStrings("cargasRecebidas", cargasRecebidas);
		}
		if (descartaExcedente) {
			extraBuilder.put("cargasDescartadas", BigDecimal.valueOf(cargasDescartadas))
					.put("rumoresDescartados", BigDecimal.valueOf(rumoresDescartados));
			if (!avisosRecompensa.isEmpty()) {
				extraBuilder.putStrings("avisosRecompensa", avisosRecompensa);
				for (String aviso : avisosRecompensa) {
					registrarMensagemPrivada(jogadorId, aviso);
					registrarEventoPublico(jogadorId, "MISSAO", aviso);
				}
			}
		}
		if (nacaoRecompensa != null && nacaoRecompensa != Nacao.DESCONHECIDA) {
			extraBuilder.put("recompensaNacao", nacaoRecompensa.name());
		}
		if (estrategia != null) {
			estrategia.camposConclusaoMissao(extraBuilder, missao);
		}
		return new ResultadoAcao("Missão " + missao.id() + " concluída por " + jogadorId
				+ (ouroRecebido > 0 ? " (" + ouroRecebido + " ouros)" : ""),
				extraPorto(extraBuilder.build()), false);
	}

	private ResultadoAcao concluirMissaoComCombateTripulacao(String jogadorId, long sequencia,
			String missaoId, Missao missao, EfeitoMissao estrategia, ContextoEfeitoPartida contexto,
			PosicaoNavio posicao) {
		EfeitoMissao.AdversarioCombateTripulacao adversario = estrategia == null ? null
				: estrategia.adversarioCombateTripulacao(contexto, jogadorId, missao, posicao.portoId())
						.orElse(null);
		if (adversario == null && estrategia != null) {
			Optional<EfeitoMissao.EscolhaAdversarioCombateTripulacao> escolha = estrategia
					.escolhaAdversarioCombateTripulacao(contexto, jogadorId, missao, posicao.portoId());
			if (escolha.isPresent()) {
				return abrirEscolhaAdversarioCombateTripulacaoMissao(jogadorId, sequencia, missao, escolha.get(),
						posicao);
			}
		}
		if (adversario == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Conclusão da missão " + missaoId + " pelo tipo "
							+ TipoConclusaoMissao.COMBATE_TRIPULACAO
							+ " não é feita pela ação de porto: "
							+ mensagemConclusaoForaDoPorto(TipoConclusaoMissao.COMBATE_TRIPULACAO));
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_MISSAO);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		String nomeCarta = nomeMissaoTexto(missao);
		Tripulacao combate = iniciarCombateTripulacao(jogadorId, adversario.id(),
				adversario.tripulacao(), adversario.lideranca());
		boolean encerrado = combate.encerrado();
		boolean vitoria = encerrado && jogadorId.equals(combate.vencedorId());
		boolean empate = encerrado && combate.vencedorId() == null;
		boolean derrota = encerrado && !vitoria && !empate;
		String adversarioDetalhe = adversario.nome() + " (tripulação " + adversario.tripulacao()
				+ ", Liderança " + adversario.lideranca() + ")";
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", missao.id())
				.put("adversarioNome", adversario.nome())
				.put("adversarioTripulacao", BigDecimal.valueOf(adversario.tripulacao()))
				.put("adversarioLideranca", BigDecimal.valueOf(adversario.lideranca()))
				.put("combateEncerrado", encerrado)
				.put("combateDesfecho", combate.desfecho().name())
				.put("vitoria", vitoria)
				.put("empate", empate)
				.put("derrota", derrota)
				.put("capitaoMorto", capitaesMortos.contains(jogadorId))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (!encerrado) {
			extraBuilder.put("sucesso", false)
					.put("escolhaPendente", true)
					.put("missaoMantida", true)
					.put("missaoRemovidaDoTabuleiro", false)
					.put("missaoCarta", missao.paraJson())
					.put("desfechoCombateTexto", nomeCarta + ": combate de tripulação contra "
							+ adversarioDetalhe + " em andamento");
			return new ResultadoAcao(nomeCarta + ": combate de tripulação em andamento",
					extraPortoCom(posicao.portoId(), posicao.zonaId(), extraBuilder.build()), false);
		}
		if (vitoria) {
			int ouroRecebido = missao.detalhes().recompensaOuro();
			extraBuilder.put("sucesso", true)
					.put("missaoConcluida", true)
					.put("missaoCarta", missao.paraJson())
					.put("missaoRemovidaDoTabuleiro", true)
					.put("missaoMantida", false)
					.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido))
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
					.put("desfechoCombateTexto", nomeCarta + ": vitória no combate de tripulação contra "
							+ adversarioDetalhe + "; missão concluída com +" + ouroRecebido
							+ " ouros e remoção de 1 recompensa inglesa");
			if (estrategia != null) {
				estrategia.camposConclusaoMissao(extraBuilder, missao);
			}
			return new ResultadoAcao(nomeCarta + ": vitória no combate de tripulação contra "
					+ adversarioDetalhe + "; missão concluída",
					extraPortoCom(posicao.portoId(), posicao.zonaId(), extraBuilder.build()), false);
		}
		if (empate) {
			extraBuilder.put("sucesso", false)
					.put("missaoMantida", true)
					.put("missaoRemovidaDoTabuleiro", false)
					.put("missaoCarta", missao.paraJson())
					.put("desfechoCombateTexto", nomeCarta + ": combate de tripulação contra "
							+ adversarioDetalhe + " empatou sem vencedor; a missão permanece ativa");
			return new ResultadoAcao(nomeCarta + ": combate de tripulação contra " + adversarioDetalhe
					+ " empatou sem vencedor; missão mantida",
					extraPortoCom(posicao.portoId(), posicao.zonaId(), extraBuilder.build()), false);
		}
		extraBuilder.put("sucesso", false)
				.put("missaoFalhada", true)
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("missaoCarta", missao.paraJson())
				.put("desfechoCombateTexto", nomeCarta + ": derrota no combate de tripulação contra "
						+ adversarioDetalhe + "; o capitão morreu");
		return new ResultadoAcao(nomeCarta + ": derrota no combate de tripulação contra "
				+ adversarioDetalhe + "; o capitão morreu",
				extraPortoCom(posicao.portoId(), posicao.zonaId(), extraBuilder.build()), false);
	}

	private ResultadoAcao abrirEscolhaAdversarioCombateTripulacaoMissao(String jogadorId, long sequencia,
			Missao missao, EfeitoMissao.EscolhaAdversarioCombateTripulacao escolha, PosicaoNavio posicao) {
		if (escolha.adversarios().isEmpty()) {
			String motivo = escolha.textoIndisponivel().isBlank()
					? "Missão " + missao.id()
							+ ": nenhum NPC naval ativo disponível como almirante do combate de tripulação"
					: escolha.textoIndisponivel();
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL, motivo);
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_MISSAO);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		List<String> opcoes = escolha.adversarios().stream()
				.map(EfeitoMissao::opcaoAdversarioCombateTripulacao).toList();
		String detalhe = escolha.descricao().isBlank()
				? nomeMissaoTexto(missao)
						+ ": escolha o almirante adversário do combate de tripulação entre os NPCs navais ativos"
				: escolha.descricao();
		String idDecisao = DECISAO_MISSAO_COMBATE_TRIPULACAO_ALMIRANTE + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, detalhe, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoMissaoAdversarioCombateTripulacao(jogadorId, missao.id(),
						escolha.adversarios()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		ObjetoJson extra = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", missao.id())
				.put("sucesso", false)
				.put("escolhaPendente", true)
				.put("escolhaAdversario", true)
				.put("missaoMantida", true)
				.put("missaoRemovidaDoTabuleiro", false)
				.put("missaoCarta", missao.paraJson())
				.put("desfechoCombateTexto", detalhe)
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.build();
		return new ResultadoAcao(detalhe, extraPortoCom(posicao.portoId(), posicao.zonaId(), extra), false);
	}

	private RecompensaMissaoComDescarte aplicarRecompensaMissaoComDescarte(String jogadorId, Missao missao,
			int rumoresPedidos, int cargasPedidas) {
		String nomeCarta = nomeMissaoTexto(missao);
		List<String> avisos = new ArrayList<>();
		List<String> cargasRecebidas = new ArrayList<>();
		int cargasDescartadas = 0;
		int cargasSemBaralho = 0;
		if (cargasPedidas > 0) {
			List<Carga> atuais = new ArrayList<>(cargaDe(jogadorId));
			int limiteCarga = capacidadeCargaDisponivel(jogadorId);
			for (int i = 0; i < cargasPedidas; i++) {
				Optional<Carta> carta = preparacao == null ? Optional.empty()
						: preparacao.comprarCartaCarga();
				if (carta.isEmpty()) {
					cargasSemBaralho++;
					continue;
				}
				if (atuais.size() < limiteCarga) {
					Carga carga = new Carga(carta.get().id(), mercadoriaDaCargaId(carta.get().id()));
					atuais.add(carga);
					cargasRecebidas.add(carga.id());
				} else {
					cargasDescartadas++;
					preparacao.descartarCartaCarga(carta.get());
				}
			}
			if (!cargasRecebidas.isEmpty()) {
				definirCarga(jogadorId, atuais);
			}
			if (cargasDescartadas > 0) {
				avisos.add(nomeCarta + ": capacidade de carga do navio atingida (" + limiteCarga + "); "
						+ cargasDescartadas + " carta(s) de carga descartada(s)");
			}
			if (cargasSemBaralho > 0) {
				avisos.add(nomeCarta + ": baralho de carga sem cartas suficientes; " + cargasSemBaralho
						+ " carta(s) de carga não recebida(s)");
			}
		}
		Rumor rumorRecebido = null;
		int rumoresDescartados = 0;
		int rumoresSemBaralho = 0;
		if (rumoresPedidos > 0) {
			int limite = limiteRumores(jogadorId);
			for (int i = 0; i < rumoresPedidos; i++) {
				Optional<Carta> carta = preparacao == null ? Optional.empty()
						: preparacao.comprarCarta(TipoCarta.RUMOR);
				if (carta.isEmpty()) {
					rumoresSemBaralho++;
					continue;
				}
				Rumor rumor = new Rumor(carta.get());
				if (rumoresSecretos(jogadorId).size() < limite) {
					adicionarRumorSecreto(jogadorId, rumor);
					if (rumorRecebido == null) {
						rumorRecebido = rumor;
					}
					registrarMensagemPrivada(jogadorId,
							"Recompensa da missão " + nomeCarta + ": rumor obtido em segredo");
				} else {
					rumoresDescartados++;
					preparacao.descartarCartaRumor(carta.get());
				}
			}
			if (rumoresDescartados > 0) {
				avisos.add(nomeCarta + ": limite de rumores atingido (" + limite + "); "
						+ rumoresDescartados + " rumor(es) descartado(s)");
			}
			if (rumoresSemBaralho > 0) {
				avisos.add(nomeCarta + ": baralho de rumores sem carta; " + rumoresSemBaralho
						+ " rumor(es) não recebido(s)");
			}
		}
		return new RecompensaMissaoComDescarte(rumorRecebido, List.copyOf(cargasRecebidas),
				cargasDescartadas, rumoresDescartados, List.copyOf(avisos));
	}

	private List<String> concederCargaMissao(String jogadorId, int quantidade) {
		List<String> ganhas = new ArrayList<>();
		if (quantidade <= 0 || preparacao == null) {
			return ganhas;
		}
		List<Carga> atuais = new ArrayList<>(cargaDe(jogadorId));
		int espaco = Math.max(0, capacidadeCargaDisponivel(jogadorId) - atuais.size());
		int adicionar = Math.min(quantidade, espaco);
		for (int i = 0; i < adicionar; i++) {
			Optional<Carta> carta = preparacao.comprarCartaCarga();
			if (carta.isEmpty()) {
				break;
			}
			Carga carga = new Carga(carta.get().id(), mercadoriaDaCargaId(carta.get().id()));
			atuais.add(carga);
			ganhas.add(carga.id());
		}
		if (!ganhas.isEmpty()) {
			definirCarga(jogadorId, atuais);
		}
		return ganhas;
	}

	private ResultadoAcao concluirSequenciaTestes(String jogadorId, Missao missao, EfeitoMissao estrategia) {
		List<EfeitoMissao.TesteSequenciaConclusao> definicoes = definicoesSequenciaTestes(estrategia);
		return continuarSequenciaTestes(jogadorId, missao, estrategia, definicoes, 0, new ArrayList<>());
	}

	private static List<EfeitoMissao.TesteSequenciaConclusao> definicoesSequenciaTestes(EfeitoMissao estrategia) {
		List<EfeitoMissao.TesteSequenciaConclusao> definicoes = estrategia == null
				? List.of()
				: estrategia.testesSequenciaConclusao();
		if (definicoes.isEmpty()) {
			definicoes = List.of(
					new EfeitoMissao.TesteSequenciaConclusao(Pericia.RASTREAR, "testeRastrear"),
					new EfeitoMissao.TesteSequenciaConclusao(Pericia.INFLUENCIA, "testeInfluencia"));
		}
		return definicoes;
	}

	private ResultadoAcao continuarSequenciaTestes(String jogadorId, Missao missao, EfeitoMissao estrategia,
			List<EfeitoMissao.TesteSequenciaConclusao> definicoes, int indice, List<TestePericia> testes) {
		if (indice < definicoes.size()) {
			EfeitoMissao.TesteSequenciaConclusao definicao = definicoes.get(indice);
			TestePericia teste = executarTestePericia(jogadorId, definicao.pericia(),
					"MISSAO:" + missao.id() + ":" + definicao.pericia().name());
			ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
			if (reacao != null) {
				abrirDecisaoReacaoTeste(jogadorId, reacao,
						new ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoSequencia(jogadorId,
								reacao.carta().id(), reacao.gloria(), missao.id(), indice, testes, teste));
				ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
						.put("operacao", "CONCLUIR")
						.put("missao", missao.id())
						.put("teste", teste.paraJson())
						.put("escolhaPendente", true)
						.put("reacaoGloria", reacao.gloria().efeitoCodigo());
				return new ResultadoAcao("Missão " + missao.id() + ": oferta de reação ao teste de "
						+ nomePericiaTeste(teste) + " na sequência de conclusão",
						extraPorto(extraBuilder.build()), false);
			}
			testes.add(teste);
			if (estrategia != null && estrategia.interrompeSequenciaNaFalha() && !teste.sucesso()) {
				return finalizarSequenciaTestes(jogadorId, missao, estrategia, definicoes, testes);
			}
			return continuarSequenciaTestes(jogadorId, missao, estrategia, definicoes, indice + 1, testes);
		}
		return finalizarSequenciaTestes(jogadorId, missao, estrategia, definicoes, testes);
	}

	private ResultadoAcao finalizarSequenciaTestes(String jogadorId, Missao missao, EfeitoMissao estrategia,
			List<EfeitoMissao.TesteSequenciaConclusao> definicoes, List<TestePericia> testes) {
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		String nomeCarta = nomeMissaoTexto(missao);
		String portoFinal = acaoPortoAtual.portoId();
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("posicaoFinal", "PORTO")
				.put("portoFinal", portoFinal);
		int executados = Math.min(definicoes.size(), testes.size());
		for (int i = 0; i < executados; i++) {
			extraBuilder.put(definicoes.get(i).chaveJson(), testes.get(i).paraJson());
		}
		boolean sucesso = testes.stream().allMatch(TestePericia::sucesso);
		boolean interrompida = executados < definicoes.size();
		if (sucesso) {
			ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missao, jogadorId,
					ouroConclusaoMissao(missao, jogadorId));
			extraBuilder.put("sucesso", true);
			preencherConclusaoMissao(extraBuilder, missao, resultado, jogadorId);
			if (estrategia != null) {
				estrategia.camposConclusaoMissao(extraBuilder, missao);
			}
			return new ResultadoAcao(nomeCarta + " concluída por " + jogadorId,
					extraPorto(extraBuilder.build()), false);
		}
		TestePericia testeFalho = testes.isEmpty() ? null : testes.get(testes.size() - 1);
		String nomeTesteFalho = testeFalho == null ? "" : nomePericiaTeste(testeFalho);
		String motivo = interrompida
				? "sequência interrompida na falha do teste de " + nomeTesteFalho
				: "sequência de testes não concluída com sucesso";
		boolean mantida = falharMissao(missao, jogadorId, motivo);
		extraBuilder.put("sucesso", false).put("missao", missao.id()).put("missaoFalhada", true)
				.put("missaoCarta", missao.paraJson())
				.put("missaoRemovidaDoTabuleiro", !mantida)
				.put("missaoMantida", mantida)
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.put("sequenciaInterrompida", interrompida);
		if (testeFalho != null) {
			extraBuilder.put("testeSequenciaFalho", testeFalho.pericia().name());
		}
		if (interrompida) {
			extraBuilder.put("testeSequenciaNaoRealizado", definicoes.get(executados).pericia().name());
		}
		String detalhe = interrompida
				? nomeCarta + " fracassou: sequência interrompida na falha do teste de " + nomeTesteFalho
				: nomeCarta + " fracassou na sequência de testes";
		return new ResultadoAcao(detalhe, extraPorto(extraBuilder.build()), false);
	}

	private ResultadoAcao concluirMissaoForaDoPorto(String jogadorId, long sequencia, Missao missao,
			PosicaoNavio posicao, EfeitoMissao estrategia) {
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_MISSAO);
		Pericia pericia = missao.requisito() == null ? Pericia.INFLUENCIA : missao.requisito();
		String testeNome = missao.metadado("teste-conclusao");
		if (!testeNome.isBlank()) {
			try {
				pericia = Pericia.valueOf(testeNome.toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException ignored) {
				// mantém Influência como teste provisório da carta
			}
		}
		TestePericia teste = executarTestePericia(jogadorId, pericia, "MISSAO:" + missao.id());
		ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
		if (reacao != null) {
			abrirDecisaoReacaoTeste(jogadorId, reacao,
					new ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoConcluir(jogadorId,
							reacao.carta().id(), reacao.gloria(), missao.id(), pericia,
							posicao.zonaId(), teste));
			ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
					.put("operacao", "CONCLUIR")
					.put("missao", missao.id())
					.put("teste", teste.paraJson())
					.put("foraDoPorto", true)
					.put("escolhaPendente", true)
					.put("reacaoGloria", reacao.gloria().efeitoCodigo());
			return new ResultadoAcao("Missão " + missao.id()
					+ ": oferta de reação ao teste de " + nomePericiaTeste(teste),
					extraPorto(extraBuilder.build()), false);
		}
		return finalizarConclusaoMissaoForaDoPorto(jogadorId, missao, estrategia, pericia,
				posicao.zonaId(), teste);
	}

	private ResultadoAcao finalizarConclusaoMissaoForaDoPorto(String jogadorId, Missao missao,
			EfeitoMissao estrategia, Pericia pericia, String zonaId, TestePericia teste) {
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		String portoFinal = acaoPortoAtual.portoId();
		boolean sucesso = teste.sucesso();
		Nacao nacaoRecompensa = estrategia.aposTesteConclusaoForaDoPorto(contexto, jogadorId, missao,
				sucesso);
		boolean moverParaMar = estrategia.moveParaMarNaConclusaoForaDoPorto(contexto, jogadorId, missao,
				sucesso);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", missao.id())
				.put("teste", teste.paraJson());
		if (nacaoRecompensa != null) {
			extraBuilder.put("recompensaNacao", nacaoRecompensa.name());
		}
		extraBuilder.put("foraDoPorto", true);
		String detalhe;
		if (sucesso) {
			String beneficio = estrategia.aoConcluirConclusaoForaDoPorto(contexto, jogadorId, missao);
			ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missao, jogadorId,
					ouroConclusaoMissao(missao, jogadorId));
			extraBuilder.put("sucesso", true);
			if (!beneficio.isBlank()) {
				extraBuilder.put("beneficio", beneficio);
			}
			preencherConclusaoMissao(extraBuilder, missao, resultado, jogadorId);
			detalhe = nomeMissaoTexto(missao) + " concluída"
					+ (resultado.ouroRecebido() > 0 ? " (+" + resultado.ouroRecebido() + " ouros)" : "")
					+ (beneficio.isBlank() ? "" : "; benefício ativado");
		} else {
			boolean mantida = falharMissao(missao, jogadorId,
					"teste de " + nomePericiaTeste(teste) + " falhou");
			extraBuilder.put("sucesso", false).put("missaoFalhada", true)
					.put("missaoCarta", missao.paraJson())
					.put("missaoRemovidaDoTabuleiro", !mantida)
					.put("missaoMantida", mantida)
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
			detalhe = nomeMissaoTexto(missao) + " fracassou no teste de " + nomePericiaTeste(teste);
			if (nacaoRecompensa != null && nacaoRecompensa != Nacao.DESCONHECIDA) {
				detalhe += "; +1 recompensa " + nacaoRecompensa.name();
			}
		}
		estrategia.camposConclusaoMissao(contexto, jogadorId, missao, sucesso, extraBuilder);
		if (moverParaMar) {
			frota.moverParaMar(jogadorId, zonaId);
			extraBuilder.put("posicaoFinal", PosicaoNavio.LOCAL_MAR).put("zonaFinal", zonaId);
		} else {
			extraBuilder.put("posicaoFinal", PosicaoNavio.LOCAL_PORTO);
			if (!portoFinal.isBlank()) {
				extraBuilder.put("portoFinal", portoFinal);
			}
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		finalizarAcaoPortoAtual();
		return new ResultadoAcao(detalhe, extra, false);
	}

	private int ouroConclusaoMissao(Missao missao, String jogadorId) {
		int ouro = missao.detalhes().recompensaOuro();
		int porEspaco = missao.parametroInteiro("recompensa-por-espaco-carga", 0);
		if (porEspaco > 0) {
			Navio navio = preparacao == null ? null : preparacao.navio(jogadorId);
			int capacidade = navio == null ? 0 : Math.max(0, capacidadeDeCarga(jogadorId));
			ouro += porEspaco * capacidade;
		}
		return ouro;
	}

	private static String mensagemConclusaoForaDoPorto(TipoConclusaoMissao tipo) {
		return switch (tipo) {
			case RASTREAR_NO_MAR -> "a conclusão ocorre por ação Rastrear na zona marítima indicada";
			case DERROTAR_EMBARCACAO -> "a conclusão depende de derrotar uma embarcação ainda não implementada";
			case DERROTAR_PIRATA -> "a conclusão ocorre ao derrotar um pirata";
			case ATAQUE_MERCANTE -> "a conclusão ocorre em ataque mercante bem-sucedido";
			case COMBATE_TRIPULACAO -> "a conclusão depende de combate de tripulação ainda não implementado";
			case VENDA -> "a conclusão depende de venda em porto ainda não implementada";
			case SEQUENCIA_DE_TESTES -> "a conclusão depende de sequência de testes ainda não implementada";
			case CONTAGEM_DE_BONUS -> "a conclusão depende de contagem de bônus ainda não implementada";
			case PROGRESSO_EM_PORTOS -> "a conclusão depende de progresso em portos ainda não implementado";
			default -> "tipo de conclusão não implementado pela ação de porto";
		};
	}

	private record ResultadoConclusaoMissao(int ouroRecebido, boolean gloriaGanha,
			boolean cartaGloriaConcedida) {
	}

	private record RecompensaMissaoComDescarte(Rumor rumorRecebido, List<String> cargasRecebidas,
			int cargasDescartadas, int rumoresDescartados, List<String> avisos) {
	}

	private ResultadoConclusaoMissao aplicarConclusaoMissao(Missao missao, String jogadorId, int ouroRecebido) {
		if (ouroRecebido > 0) {
			definirOuro(jogadorId, ouroDe(jogadorId) + ouroRecebido);
		}
		missao.concluir();
		encerrarMissaoAtiva(jogadorId, missao, true);
		limparEstadoMissao(jogadorId, missao.id());
		sincronizarMissoes();
		int registrosAntes = registrosGloria.size();
		boolean gloriaGanha = concederGloriaPublica(jogadorId, MotivoGloria.MISSAO_CONCLUIDA);
		boolean cartaGloriaConcedida = registrosGloria.size() > registrosAntes
				&& registrosGloria.get(registrosGloria.size() - 1).cartaConcedida();
		String detalhe = nomeMissaoTexto(missao) + " concluída"
				+ (ouroRecebido > 0 ? " (+" + ouroRecebido + " ouros)" : "");
		registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		acionarUmEmpregadorDesesperado(jogadorId, missao);
		return new ResultadoConclusaoMissao(ouroRecebido, gloriaGanha, cartaGloriaConcedida);
	}

	private void acionarUmEmpregadorDesesperado(String jogadorId, Missao missao) {
		if (missao != null && !RegistroEfeitos.PADRAO.missao()
				.obter(missao.detalhes().efeito().codigo())
				.map(EfeitoMissao::permiteAcionarEmpregadorDesesperado)
				.orElse(true)) {
			return;
		}
		Rumor rumor = rumoresSecretos(jogadorId).stream()
				.filter(candidato -> EfeitoCarta.UM_EMPREGADOR_DESESPERADO.equals(candidato.efeitoCodigo()))
				.findFirst().orElse(null);
		if (rumor == null) {
			return;
		}
		removerRumorSecreto(jogadorId, rumor.id());
		if (preparacao != null) {
			preparacao.descartarCartaRumor(rumor.carta());
		}
		Pericia pericia = rumor.pericia() == null ? Pericia.INFLUENCIA : rumor.pericia();
		TestePericia teste = executarTestePericia(jogadorId, pericia, "RUMOR:" + rumor.id());
		int ouro = Math.max(0, rumor.recompensaOuro());
		String detalhe;
		if (teste.sucesso()) {
			concederOuroRumor(jogadorId, ouro);
			detalhe = "Rumor " + rumor.id() + " (Um empregador desesperado) revelado após a missão: "
					+ pericia + " SUCESSO; +" + ouro + " ouros";
		} else {
			detalhe = "Rumor " + rumor.id() + " (Um empregador desesperado) revelado após a missão: "
					+ pericia + " FALHA; sem bônus";
		}
		registrarEventoPublico(jogadorId, "RUMOR", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
	}

	private void preencherConclusaoMissao(ObjetoJson.Builder builder, Missao missao,
			ResultadoConclusaoMissao resultado, String jogadorId) {
		builder.put("missao", missao.id())
				.put("missaoConcluida", true)
				.put("missaoCarta", missao.paraJson())
				.put("missaoRemovidaDoTabuleiro", true)
				.put("missaoMantida", false)
				.put("ouroRecebido", BigDecimal.valueOf(resultado.ouroRecebido()))
				.put("gloriaGanha", resultado.gloriaGanha())
				.put("cartaGloriaConcedida", resultado.cartaGloriaConcedida())
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
	}

	/** A carta pode pedir, via metadado {@code mantem-em-falha}, que a missão continue ativa. */
	private boolean falharMissao(Missao missao, String jogadorId, String motivo) {
		boolean mantida = "true".equalsIgnoreCase(missao.metadado("mantem-em-falha"));
		if (mantida) {
			missao.registrarFalha(jogadorId, turnosJogados.getOrDefault(jogadorId, 0));
		} else {
			missao.descartar();
			encerrarMissaoAtiva(jogadorId, missao, false);
			limparEstadoMissao(jogadorId, missao.id());
		}
		sincronizarMissoes();
		String detalhe = nomeMissaoTexto(missao) + " fracassou: " + motivo
				+ (mantida ? " (missão mantida no Tabuleiro do Jogador)" : "");
		registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		return mantida;
	}

	private Missao missaoAtivaDoTipo(String jogadorId, TipoConclusaoMissao tipo) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		if (missao == null || missao.detalhes().conclusaoMissao() != tipo
				|| !missao.efeitoProvisorioAplicavel()) {
			return null;
		}
		return missao;
	}

	private Optional<HabilidadeCapitao> habilidadeRepetirInfluenciaRumor(String jogadorId) {
		return habilidadeAtiva(jogadorId, RepetirInfluenciaRumorHabilidade.class)
				.filter(ativa -> ativa.estrategia().aplica(ativa.habilidade()))
				.map(HabilidadeAtiva::habilidade);
	}

	private ResultadoAcao executarRumorPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		String operacao = textoObrigatorio(comando, "operacao");
		operacao = operacao == null ? "OBTER" : operacao.toUpperCase(Locale.ROOT);
		if ("INVESTIGAR".equals(operacao)) {
			return executarInvestigarRumorPorto(jogadorId, sequencia, comando, posicao);
		}
		if (!"OBTER".equals(operacao)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Operação de rumor desconhecida: " + operacao);
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_RUMOR);
		boolean abandonado = portoEhDoEfeitoVisivel(jogadorId, EfeitoCarta.ABANDONADO, posicao.portoId());
		boolean visitaMarques = portoEhFrances(posicao.portoId())
				&& possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.VISITA_AO_MARQUES);
		boolean muitasBruxas = possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.MUITAS_BRUXAS);
		int custo = RegrasRumor.custoObterRumor(abandonado, muitasBruxas,
				jogadorNaZona(jogadorId, ZONA_CURACAO));
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (disponivel < custo) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente para obter rumor: custo " + custo + ", disponível " + disponivel);
		}
		if (preparacao == null || preparacao.cartasRestantes(TipoCarta.RUMOR) == 0) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.CONTEUDO_INSUFICIENTE,
					"Baralho de rumores esgotado");
		}
		if (custo > 0) {
			debitarOuroNoPorto(jogadorId, custo);
		}
		TestePericia teste = (abandonado || visitaMarques || muitasBruxas) ? null
				: executarTestePericia(jogadorId, Pericia.INFLUENCIA, AcaoPorto.ATIVIDADE_RUMOR);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_RUMOR);
		Optional<HabilidadeCapitao> habilidadeReroll = teste == null ? Optional.empty()
				: habilidadeRepetirInfluenciaRumor(jogadorId);
		if (habilidadeReroll.isPresent() && teste.quantidadeDados() > 0) {
			List<Integer> selecionaveis = new ArrayList<>();
			for (int i = 0; i < teste.quantidadeDados(); i++) {
				selecionaveis.add(i);
			}
			ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
					.put("operacao", "OBTER")
					.put("teste", teste.paraJson())
					.put("escolhaPendente", true)
					.put("habilidade", HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA)
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
			String idDecisao = "RUMOR_HABILIDADE_" + (proximoIdDecisao++);
			final TestePericia testeOriginal = teste;
			abrirDecisaoTipada(idDecisao, jogadorId,
					"Habilidade do capitão " + HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA
							+ ": escolher dados de Influência para repetir uma vez (vazio = nenhum)",
					List.of(OPCAO_USAR_HABILIDADE, OPCAO_NAO_USAR), selecionaveis,
					new ContinuacaoDecisao.ContinuacaoRumorHabilidade(jogadorId, abandonado, visitaMarques,
							muitasBruxas, testeOriginal, custo),
					ValidadorDecisao.NENHUM, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			return new ResultadoAcao("Atividade de porto: rumor",
					extraPorto(extraBuilder.build()), false);
		}
		return finalizarObterRumorPortoComReacao(jogadorId, abandonado, visitaMarques, muitasBruxas, teste,
				custo, false);
	}

	private ResultadoAcao finalizarObterRumorPortoComReacao(String jogadorId, boolean abandonado,
			boolean visitaMarques, boolean muitasBruxas, TestePericia teste, int custo,
			boolean habilidadeAplicada) {
		ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
		if (reacao != null) {
			abrirDecisaoReacaoTeste(jogadorId, reacao,
					new ContinuacaoDecisao.ContinuacaoGloriaReacaoRumorPorto(jogadorId, reacao.carta().id(),
							reacao.gloria(), abandonado, visitaMarques, muitasBruxas, teste, custo,
							habilidadeAplicada));
			ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
					.put("operacao", "OBTER")
					.put("teste", teste.paraJson())
					.put("escolhaPendente", true)
					.put("reacaoGloria", reacao.gloria().efeitoCodigo())
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
			return new ResultadoAcao("Atividade de porto: rumor",
					extraPorto(extraBuilder.build()), false);
		}
		return finalizarObterRumorPorto(jogadorId, abandonado, visitaMarques, muitasBruxas, teste, custo,
				habilidadeAplicada);
	}

	private ResultadoAcao finalizarObterRumorPorto(String jogadorId, boolean abandonado,
			boolean visitaMarques, boolean muitasBruxas, TestePericia teste, int custo,
			boolean habilidadeAplicada) {
		boolean sucesso = abandonado || visitaMarques || muitasBruxas
				|| (teste != null && teste.sucesso());
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.put("operacao", "OBTER")
				.put("sucesso", sucesso)
				.put("custo", BigDecimal.valueOf(custo))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (teste != null) {
			extraBuilder.put("teste", teste.paraJson());
		}
		if (habilidadeAplicada) {
			extraBuilder.put("habilidade", HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA);
		}
		if (abandonado) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.ABANDONADO);
		} else if (visitaMarques) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.VISITA_AO_MARQUES);
		} else if (muitasBruxas) {
			extraBuilder.put("efeitoRumor", EfeitoCarta.MUITAS_BRUXAS);
		}
		if (!sucesso) {
			registrarMensagemPrivada(jogadorId, "Tentativa de obter rumor falhou (" + custo
					+ " ouros pagos)");
			return new ResultadoAcao("Atividade de porto: rumor", extraPorto(extraBuilder.build()), false);
		}
		Optional<Carta> comprada = preparacao.comprarCarta(TipoCarta.RUMOR);
		if (comprada.isEmpty()) {
			registrarMensagemPrivada(jogadorId, "Sem rumor disponível no baralho");
			return new ResultadoAcao("Atividade de porto: rumor", extraPorto(extraBuilder.build()), false);
		}
		Rumor novo = new Rumor(comprada.get());
		if (novo.permiteOutroRumor()) {
			estadoRumores.adicionarRumorVisivel(jogadorId, novo);
			registrarMensagemPrivada(jogadorId, "Rumor especial mantido visível: " + novo.id());
			extraBuilder.put("rumor", novo.paraJson()).put("rumorEspecial", true);
			return new ResultadoAcao("Atividade de porto: rumor especial", extraPorto(extraBuilder.build()), false);
		}
		List<Rumor> atuais = rumoresSecretos(jogadorId);
		int limite = limiteRumores(jogadorId);
		if (atuais.size() < limite) {
			adicionarRumorSecreto(jogadorId, novo);
			registrarMensagemPrivada(jogadorId, "Rumor obtido em segredo: " + novo.id());
			extraBuilder.put("rumor", novo.paraJson());
			return new ResultadoAcao("Atividade de porto: rumor", extraPorto(extraBuilder.build()), false);
		}
		String idDecisao = "RUMOR_ESCOLHA_" + (proximoIdDecisao++);
		if (limite <= 1) {
			final Rumor atualFinal = atuais.get(0);
			abrirDecisaoTipada(idDecisao, jogadorId,
					"Limite de um rumor: escolher qual manter; o rejeitado volta ao baralho",
					List.of(atualFinal.id(), novo.id()),
					new ContinuacaoDecisao.ContinuacaoRumorEscolhaUnico(jogadorId, atualFinal, novo),
					AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			extraBuilder.put("escolhaPendente", true).put("rumorAtual", atualFinal.id())
					.put("rumorNovo", novo.paraJson());
			return new ResultadoAcao("Atividade de porto: rumor", extraPorto(extraBuilder.build()), false);
		}
		List<String> opcoes = new ArrayList<>();
		for (Rumor rumor : atuais) {
			opcoes.add(rumor.id());
		}
		opcoes.add(novo.id());
		abrirDecisaoTipada(idDecisao, jogadorId,
				"Limite de " + limite + " rumores: escolher qual descartar; o descartado volta ao baralho",
				opcoes,
				new ContinuacaoDecisao.ContinuacaoRumorEscolhaMultiplo(jogadorId, atuais, novo),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		extraBuilder.put("escolhaPendente", true)
				.put("rumorAtual", atuais.get(0).id())
				.put("limiteRumores", BigDecimal.valueOf(limite))
				.put("rumorNovo", novo.paraJson());
		return new ResultadoAcao("Atividade de porto: rumor", extraPorto(extraBuilder.build()), false);
	}

	private ResultadoAcao executarInvestigarRumorPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		String idInformado = textoObrigatorio(comando, "rumor");
		Rumor rumor = selecionarRumorSecreto(jogadorId, idInformado);
		if (rumor == null) {
			if (rumoresSecretos(jogadorId).isEmpty()) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_INVALIDO,
						"Jogador não possui rumor para investigar");
			}
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_INVALIDO,
					"Informe no campo 'rumor' qual rumor investigar: " + rumoresSecretos(jogadorId).stream()
							.map(Rumor::id).toList());
		}
		validarRumorInvestigavel(jogadorId, sequencia, rumor, TipoAcaoRumor.PORTO);
		if (rumor.local().isEmpty() || !rumor.local().equals(posicao.portoId())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_LOCAL_INVALIDO,
					"Rumor " + rumor.id() + " deve ser investigado no porto " + rumor.local());
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR);
		TestePericia teste = executarTestePericia(jogadorId, rumor.pericia(),
				AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR);
		ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
		if (reacao != null) {
			abrirDecisaoReacaoTeste(jogadorId, reacao,
					new ContinuacaoDecisao.ContinuacaoGloriaReacaoInvestigarRumor(jogadorId,
							reacao.carta().id(), reacao.gloria(), rumor, false, teste));
			return resultadoInvestigacaoReacaoPendente(jogadorId, reacao, teste);
		}
		return finalizarInvestigacaoRumor(jogadorId, rumor, teste, false);
	}

	private ResultadoAcao resultadoInvestigacaoReacaoPendente(String jogadorId, ReacaoTeste reacao,
			TestePericia teste) {
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)
				.put("operacao", "INVESTIGAR")
				.put("teste", teste.paraJson())
				.put("escolhaPendente", true)
				.put("reacaoGloria", reacao.gloria().efeitoCodigo())
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		return new ResultadoAcao("Investigação de rumor: oferta de reação ao teste de "
				+ nomePericiaTeste(teste), extraPorto(extraBuilder.build()), false);
	}

	private ResultadoAcao finalizarInvestigacaoRumor(String jogadorId, Rumor rumor, TestePericia teste,
			boolean noMar) {
		ResultadoInvestigacao resolucao = resolverInvestigacaoRumor(jogadorId, rumor, teste);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)
				.put("operacao", "INVESTIGAR")
				.put("sucesso", resolucao.verdadeiro())
				.put("teste", teste.paraJson())
				.put("cartaRevelada", resolucao.cartaRevelada())
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		preencherResolucaoRumor(extraBuilder, resolucao);
		ObjetoJson extra = noMar ? extraBuilder.build() : extraPorto(extraBuilder.build());
		return new ResultadoAcao(resolucao.detalhePublico(), extra, false);
	}

	private ResultadoAcao executarInvestigacaoRumorNoMar(String jogadorId, long sequencia, ObjetoJson comando) {
		List<Rumor> lista = rumoresSecretos(jogadorId);
		if (lista.isEmpty()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_INVALIDO,
					"Jogador não possui rumor para investigar");
		}
		String idInformado = textoObrigatorio(comando, "rumor");
		Rumor rumor;
		if (idInformado != null) {
			rumor = lista.stream().filter(candidato -> candidato.id().equals(idInformado))
					.findFirst().orElse(null);
			if (rumor == null) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_INVALIDO,
						"Rumor informado não pertence ao jogador: " + idInformado);
			}
		} else if (lista.size() == 1) {
			rumor = lista.get(0);
		} else {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_INVALIDO,
					"Informe no campo 'rumor' qual rumor investigar: "
							+ lista.stream().map(Rumor::id).toList());
		}
		validarRumorInvestigavel(jogadorId, sequencia, rumor, TipoAcaoRumor.RASTREAR);
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao == null || posicao.emPorto() || rumor.local().isEmpty()
				|| !rumor.local().equals(posicao.zonaId())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_LOCAL_INVALIDO,
					"Rumor " + rumor.id() + " deve ser investigado no mar da zona " + rumor.local());
		}
		TestePericia teste = executarTestePericia(jogadorId, rumor.pericia(), AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR);
		turnoAtual.consumirAcao();
		ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
		if (reacao != null) {
			abrirDecisaoReacaoTeste(jogadorId, reacao,
					new ContinuacaoDecisao.ContinuacaoGloriaReacaoInvestigarRumor(jogadorId,
							reacao.carta().id(), reacao.gloria(), rumor, true, teste));
			ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
					.put("atividade", AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)
					.put("operacao", "INVESTIGAR")
					.put("teste", teste.paraJson())
					.put("escolhaPendente", true)
					.put("reacaoGloria", reacao.gloria().efeitoCodigo())
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
			return new ResultadoAcao("Investigação de rumor: oferta de reação ao teste de "
					+ nomePericiaTeste(teste), extraBuilder.build(), false);
		}
		return finalizarInvestigacaoRumor(jogadorId, rumor, teste, true);
	}

	private static void preencherResolucaoRumor(ObjetoJson.Builder builder, ResultadoInvestigacao resolucao) {
		if (!resolucao.efeitoCodigo().isBlank()) {
			builder.put("efeitoCodigo", resolucao.efeitoCodigo());
		}
		if (!resolucao.efeitoDetalhe().isBlank()) {
			builder.put("efeitoDetalhe", resolucao.efeitoDetalhe());
		}
		if (resolucao.escolhaPendente()) {
			builder.put("escolhaPendente", true);
		}
		if (resolucao.rumor() != null) {
			builder.put("rumor", resolucao.rumor().paraJson());
		}
		builder.put("cartaMantida", resolucao.cartaMantida())
				.put("cartaDescartada", resolucao.cartaDescartada())
				.put("gloriaGanha", resolucao.gloriaGanha())
				.put("cartaGloriaConcedida", resolucao.cartaGloriaConcedida())
				.put("ouroRecebido", BigDecimal.valueOf(resolucao.ouroRecebido()));
	}

	private void validarRumorInvestigavel(String jogadorId, long sequencia, Rumor rumor,
			TipoAcaoRumor acaoEsperada) {
		if (!rumor.efeitoProvisorioAplicavel()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_PLACEHOLDER,
					"Rumor " + rumor.id() + " sem dados estruturados para jogar (placeholder): "
							+ rumor.motivoPlaceholder());
		}
		if (!efeitoRumorImplementado(rumor.efeitoCodigo())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Efeito de rumor não implementado nesta fase: " + rumor.efeitoCodigo()
							+ " (" + rumor.id() + ")");
		}
		if (rumor.acao() != acaoEsperada) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_ACAO_INVALIDA,
					"Rumor " + rumor.id() + " exige a ação " + rumor.acao().name());
		}
		if (EfeitoCarta.CORES_FALSAS.equals(rumor.efeitoCodigo())) {
			int custo = rumor.parametroInteiro("custo-ouro", 0);
			if (custo > 0 && ouroDe(jogadorId) < custo) {
				throw registrarRejeicao(jogadorId, sequencia, CodigoErro.OURO_INSUFICIENTE,
						"Rumor " + rumor.id() + " exige pagar " + custo + " ouros");
			}
		}
	}

	/** Indica se o registro padrão possui efeito implementado para o tipo/código. */
	public static boolean efeitoImplementado(TipoCarta tipo, String codigo) {
		return RegistroEfeitos.PADRAO.contem(tipo, codigo);
	}

	/** Atalho de {@link #efeitoImplementado(TipoCarta, String)} para cartas de rumor. */
	public static boolean efeitoRumorImplementado(String codigo) {
		return efeitoImplementado(TipoCarta.RUMOR, codigo);
	}

	private static boolean recompensaAutomaticaRumor(String codigo) {
		return !EfeitoCarta.ILHA_DO_TESOURO.equals(codigo)
				&& !EfeitoCarta.TESOURO_INDIANO.equals(codigo);
	}

	private ResultadoInvestigacao resolverInvestigacaoRumor(String jogadorId, Rumor rumor, TestePericia teste) {
		removerRumorSecreto(jogadorId, rumor.id());
		boolean revelar = rumor.revelarAoInvestigar() || rumor.manterVisivelAposInvestigar();
		if (!teste.sucesso()) {
			if (preparacao != null) {
				preparacao.descartarCartaRumor(rumor.carta());
			}
			registrarMensagemPrivada(jogadorId,
					"Rumor " + rumor.id() + " investigado: FALSO; carta descartada");
			String detalhe = revelar ? "Rumor falso revelado e descartado: " + rumor.id()
					: "Rumor investigado: falso e descartado (carta não revelada)";
			ResultadoInvestigacao resolucao = new ResultadoInvestigacao(false, detalhe, revelar,
					rumor.efeitoCodigo(), "", false, rumor, false, true, false, false, 0);
			registrarResolucaoRumor(jogadorId, resolucao, detalhe);
			return resolucao;
		}
		boolean decisaoDeCarta = EfeitoCarta.MUITAS_BRUXAS.equals(rumor.efeitoCodigo());
		int ouroRecebido = recompensaAutomaticaRumor(rumor.efeitoCodigo()) ? rumor.recompensaOuro() : 0;
		if (ouroRecebido > 0) {
			definirOuro(jogadorId, ouroDe(jogadorId) + ouroRecebido);
		}
		boolean cartaMantida = rumor.manterVisivelAposInvestigar();
		if (!decisaoDeCarta) {
			if (cartaMantida) {
				estadoRumores.adicionarRumorVisivel(jogadorId, rumor);
				registrarMensagemPrivada(jogadorId,
						"Rumor " + rumor.id() + " verdadeiro; carta mantida visível");
			} else {
				if (preparacao != null) {
					preparacao.descartarCartaRumor(rumor.carta());
				}
				registrarMensagemPrivada(jogadorId, "Rumor " + rumor.id() + " verdadeiro; resolvido");
			}
		}
		if (EfeitoCarta.DONALDO_DOZE_BOLSOS.equals(rumor.efeitoCodigo())
				&& estadoRumores.especialistas(jogadorId).stream()
						.noneMatch(especialista -> especialista.id().equals(rumor.id()))) {
			estadoRumores.adicionarEspecialista(jogadorId,
					new Especialista(jogadorId, rumor.carta(), rumor.detalhes()));
		}
		ResultadoEfeitoRumor efeito = aplicarEfeitoRumor(jogadorId, rumor);
		ouroRecebido += efeito.ouroRecebido();
		int registrosAntes = registrosGloria.size();
		boolean gloriaGanha = concederGloriaPublica(jogadorId, MotivoGloria.RUMOR_VERDADEIRO);
		boolean cartaGloriaConcedida = registrosGloria.size() > registrosAntes
				&& registrosGloria.get(registrosGloria.size() - 1).cartaConcedida();
		String detalhe = revelar ? "Rumor verdadeiro resolvido: " + rumor.id()
				: "Rumor verdadeiro resolvido (carta não revelada)";
		String detalhePrivado = efeito.detalhe().isBlank() ? detalhe : detalhe + " — " + efeito.detalhe();
		ResultadoInvestigacao resolucao = new ResultadoInvestigacao(true, detalhe, revelar,
				rumor.efeitoCodigo(), efeito.detalhe(), efeito.escolhaPendente(), rumor, cartaMantida,
				!decisaoDeCarta && !cartaMantida, gloriaGanha, cartaGloriaConcedida, ouroRecebido);
		registrarResolucaoRumor(jogadorId, resolucao, detalhePrivado);
		return resolucao;
	}

	private ResultadoEfeitoRumor aplicarEfeitoRumor(String jogadorId, Rumor rumor) {
		String codigo = rumor.efeitoCodigo();
		if (codigo == null || codigo.isBlank()) {
			return new ResultadoEfeitoRumor(false, "");
		}
		return RegistroEfeitos.PADRAO.rumor().obter(codigo)
				.map(efeito -> efeito.aplicar(new ContextoEfeitoPartida(this), jogadorId, rumor))
				.orElseGet(() -> new ResultadoEfeitoRumor(false, ""));
	}

	private void solicitarEscolhaRumor(String jogadorId, Rumor rumor, String descricao, List<String> opcoes,
			DadosEscolhaRumor dados) {
		String idDecisao = "RUMOR_EFEITO_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes,
				new ContinuacaoDecisao.ContinuacaoEfeitoRumor(rumor.efeitoCodigo(), jogadorId, rumor, dados),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private String reivindicarNavio(String jogadorId, TipoNavio tipo, Map<LocalImpacto, Integer> danos) {
		List<TipoModificacao> modificacoes = modificacoesDe(jogadorId);
		if (tabuleiro != null && !modificacoes.isEmpty()) {
			redistribuirModificacoesJogador(jogadorId, modificacoes);
			redistribuirModificacoesPendentes();
		} else {
			definirModificacoes(jogadorId, List.of());
		}
		int tripulacaoAntes = tripulacaoAtualDe(jogadorId);
		Navio novo = preparacao == null
				? NaviosIniciais.criarDoTipo("NAVIO-" + jogadorId, tipo)
				: NaviosIniciais.criarDoTipo("NAVIO-" + jogadorId, tipo, preparacao.catalogo());
		if (preparacao != null) {
			preparacao.substituirNavio(jogadorId, novo);
		}
		salvarEstadoEmbarcacao(jogadorId, estadoEmbarcacao(jogadorId).assumirNavio(novo,
				Math.min(Math.max(0, tripulacaoAntes), novo.tripulacao()), danos, preparacao != null));
		return novo.tipo().name();
	}

	private int repararCanhaoAlanMacCall(String jogadorId) {
		if (!possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.ALAN_MACCALL)
				|| capitaesMortos.contains(jogadorId)) {
			return 0;
		}
		int dano = danoDe(jogadorId, LocalImpacto.CANHOES);
		if (dano <= 0) {
			return 0;
		}
		aplicarDano(jogadorId, LocalImpacto.CANHOES, -1);
		registrarMensagemPrivada(jogadorId,
				"Alan Armeiro MacCall: 1 ponto de dano reparado em CANHOES após a batalha");
		return 1;
	}

	private void concederOuroRumor(String jogadorId, int valor) {
		if (valor > 0) {
			definirOuro(jogadorId, ouroDe(jogadorId) + valor);
		}
	}

	private int concederCargasDoBaralho(String jogadorId, int quantidade) {
		if (preparacao == null || quantidade <= 0) {
			return 0;
		}
		List<Carga> cargas = new ArrayList<>(cargaDe(jogadorId));
		int adicionadas = 0;
		for (int i = 0; i < quantidade; i++) {
			Optional<Carta> carta = preparacao.comprarCartaCarga();
			if (carta.isEmpty()) {
				break;
			}
			cargas.add(new Carga(carta.get().id(), mercadoriaDaCargaId(carta.get().id())));
			adicionadas++;
		}
		if (adicionadas > 0) {
			definirCarga(jogadorId, cargas);
		}
		return adicionadas;
	}

	private int recompensaDe(String jogadorId, Nacao nacao) {
		return tabuleiro == null ? 0 : tabuleiro.recompensa(jogadorId, nacao);
	}

	private int totalRecompensasDe(String jogadorId) {
		int total = 0;
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA) {
				total += recompensaDe(jogadorId, nacao);
			}
		}
		return total;
	}

	private int definirRecompensaRumor(String jogadorId, Nacao nacao, int nivel) {
		if (tabuleiro == null) {
			return recompensaDe(jogadorId, nacao);
		}
		int alvo = Math.max(0, Math.min(LIMITE_RECOMPENSA_POR_NACAO, nivel));
		tabuleiro.definirRecompensa(jogadorId, nacao, alvo);
		versao++;
		return alvo;
	}

	private void registrarEfeitoRumorTurno(String jogadorId, Rumor rumor) {
		int turno = turnosJogados.getOrDefault(jogadorId, 0);
		estadoRumores.registrarEfeitoRumorTurno(jogadorId, rumor, turno);
	}

	private EfeitoRumorAtivo efeitoRumorAtivo(String jogadorId, String codigo) {
		int turno = turnosJogados.getOrDefault(jogadorId, 0);
		return estadoRumores.efeitoRumorAtivo(jogadorId, codigo, turno);
	}

	private boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo) {
		return estadoRumores.possuiEfeitoVisivel(jogadorId, codigo);
	}

	private Rumor rumorVisivelPorEfeito(String jogadorId, String codigo) {
		return estadoRumores.rumorVisivelPorEfeito(jogadorId, codigo);
	}

	private boolean consumirRumorVisivel(String jogadorId, String codigo) {
		Rumor rumor = estadoRumores.consumirRumorVisivel(jogadorId, codigo);
		if (rumor == null) {
			return false;
		}
		if (preparacao != null) {
			preparacao.descartarCartaRumor(rumor.carta());
		}
		versao++;
		return true;
	}

	private Rumor efeitoRumorTurnoNoPorto(String jogadorId, String codigo, String portoId) {
		EfeitoRumorAtivo ativo = efeitoRumorAtivo(jogadorId, codigo);
		if (ativo == null || portoId == null || portoId.isBlank()) {
			return null;
		}
		return portoId.equals(portoDoLocal(ativo.rumor().local())) ? ativo.rumor() : null;
	}

	private boolean portoEhDoEfeitoVisivel(String jogadorId, String codigo, String portoId) {
		return portoId != null && estadoRumores.rumoresVisiveis(jogadorId).stream()
				.filter(rumor -> codigo.equals(rumor.efeitoCodigo()))
				.anyMatch(rumor -> portoId.equals(portoDoLocal(rumor.local())));
	}

	private boolean portoEhFrances(String portoId) {
		Porto porto = tabuleiro == null ? null : tabuleiro.porto(portoId);
		return porto != null && porto.nacao() == Nacao.FRANCA;
	}

	private String zonaDoJogador(String jogadorId) {
		PosicaoNavio posicao = frota.posicao(jogadorId);
		return posicao == null ? "" : posicao.zonaId();
	}

	private boolean zonaOficial(String zonaId) {
		if (zonaId == null || preparacao == null || preparacao.catalogo() == null
				|| preparacao.catalogo().mapa() == null) {
			return false;
		}
		String fonte = preparacao.catalogo().mapa().fonte();
		return fonte != null && fonte.contains("zonas-e-vizinhos");
	}

	private boolean jogadorNaZona(String jogadorId, String zonaId) {
		return zonaOficial(zonaId) && zonaId.equals(zonaDoJogador(jogadorId));
	}

	private boolean portoAtualNaZona(String zonaId) {
		return zonaOficial(zonaId) && acaoPortoAtual != null && zonaId.equals(acaoPortoAtual.zonaId());
	}

	private boolean portoDaZona(String portoId, String zonaId) {
		return zonaId != null && zonaId.equals(zonaDoPorto(portoId));
	}

	private boolean capitaoHolandes(String jogadorId) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		return capitao != null && capitao.nacionalidade() == Nacao.HOLANDA;
	}

	private boolean ignoraTempestadesHabilidade(String jogadorId) {
		return habilidadeAtiva(jogadorId, IgnorarTempestadesHabilidade.class).isPresent();
	}

	private boolean ignoraTempestadesPorZona(String jogadorId) {
		return jogadorNaZona(jogadorId, ZONA_TORTUGA);
	}

	private boolean recrutamentoGratuitoZona(String jogadorId, PosicaoNavio posicao) {
		if (posicao == null || posicao.portoId() == null || posicao.portoId().isBlank()) {
			return false;
		}
		String zona = zonaDoPorto(posicao.portoId());
		if (!zonaOficial(zona)) {
			return false;
		}
		if (ZONA_PETITE_GOAVE.equals(zona)) {
			return !ehPirata(jogadorId);
		}
		if (ZONA_PORT_ROYAL.equals(zona)) {
			return ehPirata(jogadorId);
		}
		return false;
	}

	private String portoDoLocal(String local) {
		if (local == null) {
			return "";
		}
		String valor = local.trim();
		if (valor.isEmpty()) {
			return "";
		}
		if (valor.startsWith("P")) {
			return valor;
		}
		if (tabuleiro != null) {
			Porto porto = tabuleiro.portoDaZona(valor);
			if (porto != null) {
				return porto.id();
			}
		}
		if (preparacao != null && preparacao.catalogo() != null && preparacao.catalogo().mapa() != null) {
			ZonaMapa zona = preparacao.catalogo().mapa().porId().get(valor);
			if (zona != null && zona.possuiPorto()) {
				return preparacao.catalogo().mapa().portoIdPorNome(zona.porto()).orElse("");
			}
		}
		return "";
	}

	private static boolean mercadoriaIsenta(String mercadoria, String excecao) {
		if (excecao == null || excecao.isBlank()) {
			return false;
		}
		String valor = mercadoria == null ? "" : mercadoria.trim();
		return valor.equalsIgnoreCase(excecao.trim());
	}

	private void registrarResolucaoRumor(String jogadorId, ResultadoInvestigacao resolucao, String detalhe) {
		Rumor rumor = resolucao.rumor();
		estadoRumores.definirResolucaoRumor(jogadorId, new ResolucaoRumor(
				rumor == null ? "" : rumor.id(), rumor == null ? "" : rumor.efeitoCodigo(),
				resolucao.verdadeiro(), resolucao.cartaRevelada(), detalhe, resolucao.escolhaPendente(),
				resolucao.cartaMantida(), resolucao.cartaDescartada(), resolucao.gloriaGanha(),
				resolucao.cartaGloriaConcedida(), resolucao.ouroRecebido(), rumor));
	}

	private void atualizarResolucaoRumor(String jogadorId, Rumor rumor, String detalhe) {
		ResolucaoRumor atual = estadoRumores.resolucaoRumor(jogadorId);
		boolean verdadeiro = atual == null || atual.verdadeiro();
		boolean revelar = atual == null
				? rumor.revelarAoInvestigar() || rumor.manterVisivelAposInvestigar()
				: atual.cartaRevelada();
		boolean cartaMantida = atual != null && atual.cartaMantida();
		boolean cartaDescartada = atual != null ? atual.cartaDescartada()
				: !rumor.manterVisivelAposInvestigar();
		boolean gloriaGanha = atual != null && atual.gloriaGanha();
		boolean cartaGloriaConcedida = atual != null && atual.cartaGloriaConcedida();
		int ouroRecebido = atual == null ? 0 : atual.ouroRecebido();
		String texto = "Rumor " + rumor.id() + " resolvido: " + detalhe;
		estadoRumores.definirResolucaoRumor(jogadorId, new ResolucaoRumor(rumor.id(), rumor.efeitoCodigo(),
				verdadeiro, revelar, texto, false, cartaMantida, cartaDescartada, gloriaGanha,
				cartaGloriaConcedida, ouroRecebido, rumor));
		registrarMensagemPrivada(jogadorId, "Rumor " + rumor.id() + " efeito: " + detalhe);
	}

	private void atualizarDestinoCartaRumor(String jogadorId, boolean mantida, boolean descartada) {
		ResolucaoRumor atual = estadoRumores.resolucaoRumor(jogadorId);
		if (atual == null) {
			return;
		}
		estadoRumores.definirResolucaoRumor(jogadorId, new ResolucaoRumor(atual.rumorId(),
				atual.efeitoCodigo(), atual.verdadeiro(), atual.cartaRevelada(), atual.detalhe(),
				atual.escolhaPendente(), mantida, descartada, atual.gloriaGanha(),
				atual.cartaGloriaConcedida(), atual.ouroRecebido(), atual.rumor()));
	}

	private ResultadoAcao executarEspecialistaPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		String cartaId = textoObrigatorio(comando, "carta");
		if (cartaId == null) {
			cartaId = textoObrigatorio(comando, "especialista");
		}
		if (cartaId == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Informe o especialista no campo 'carta'");
		}
		final String cartaIdFinal = cartaId;
		Carta carta = cartaPorId(TipoCarta.GLORIA, cartaIdFinal);
		DetalhesCarta detalhes = carta.detalhes();
		String motivoEspecialista = Especialista.motivoPlaceholder(detalhes);
		if (!motivoEspecialista.isEmpty()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_PLACEHOLDER,
					"Especialista " + cartaIdFinal + " sem dados para contratação provisória (placeholder): "
							+ motivoEspecialista);
		}
		boolean muitasBruxas = possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.MUITAS_BRUXAS);
		if (!muitasBruxas && !posicao.portoId().equals(detalhes.local())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ESPECIALISTA_PORTO_INVALIDO,
					"Especialista " + cartaIdFinal + " deve ser contratado no porto " + detalhes.local());
		}
		List<Especialista> atuais = estadoRumores.especialistas(jogadorId);
		if (atuais.stream().anyMatch(especialista -> especialista.tipo() == detalhes.especialista())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ESPECIALISTA_DUPLICADO,
					"Jogador já possui especialista do tipo " + detalhes.especialista().name());
		}
		boolean cartaContratada = estadoRumores.especialistaJaContratado(cartaIdFinal);
		if (cartaContratada) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ESPECIALISTA_DUPLICADO,
					"Especialista já contratado: " + cartaIdFinal);
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_ESPECIALISTA);
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_ESPECIALISTA);
		if (muitasBruxas) {
			Especialista contratado = contratarEspecialista(jogadorId, carta);
			registrarMensagemPrivada(jogadorId,
					"Muitas bruxas: especialista contratado gratuitamente: " + cartaIdFinal);
			return new ResultadoAcao("Especialista " + cartaIdFinal
					+ " contratado gratuitamente (Muitas bruxas)",
					extraPorto(ObjetoJson.builder()
							.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
							.put("carta", cartaIdFinal)
							.put("sucesso", true)
							.put("contratado", true)
							.put("custo", BigDecimal.ZERO)
							.put("efeitoRumor", EfeitoCarta.MUITAS_BRUXAS)
							.put("especialista", contratado.paraJson())
							.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
							.build()),
					false);
		}
		TestePericia teste = executarTestePericia(jogadorId, Pericia.LIDERANCA,
				AcaoPorto.ATIVIDADE_ESPECIALISTA);
		ReacaoTeste reacao = localizarReacaoTeste(jogadorId, teste);
		if (reacao != null) {
			abrirDecisaoReacaoTeste(jogadorId, reacao,
					new ContinuacaoDecisao.ContinuacaoGloriaReacaoEspecialista(jogadorId,
							reacao.carta().id(), reacao.gloria(), cartaIdFinal, teste));
			return new ResultadoAcao("Falha no teste de Liderança para contratar " + cartaIdFinal
					+ ": oferta de reação ao teste",
					extraPorto(ObjetoJson.builder()
							.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
							.put("carta", cartaIdFinal)
							.put("teste", teste.paraJson())
							.put("escolhaPendente", true)
							.put("reacaoGloria", reacao.gloria().efeitoCodigo())
							.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
							.build()),
					false);
		}
		return finalizarContratacaoEspecialista(jogadorId, carta, teste);
	}

	private ResultadoAcao finalizarContratacaoEspecialista(String jogadorId, Carta carta, TestePericia teste) {
		final String cartaIdFinal = carta.id();
		if (teste.sucesso()) {
			Especialista contratado = contratarEspecialista(jogadorId, carta);
			registrarMensagemPrivada(jogadorId, "Especialista contratado sem custo: " + cartaIdFinal);
			return new ResultadoAcao("Especialista " + cartaIdFinal + " contratado por " + jogadorId,
					extraPorto(ObjetoJson.builder()
							.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
							.put("carta", cartaIdFinal)
							.put("teste", teste.paraJson())
							.put("sucesso", true)
							.put("contratado", true)
							.put("custo", BigDecimal.ZERO)
							.put("especialista", contratado.paraJson())
							.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
							.build()),
					false);
		}
		int ouro = ouroDe(jogadorId);
		if (saldoDisponivelNoPorto(jogadorId) < CUSTO_ESPECIALISTA_FALHA) {
			registrarMensagemPrivada(jogadorId,
					"Falha no teste de Liderança e ouro insuficiente para contratar " + cartaIdFinal);
			return new ResultadoAcao("Falha no teste de Liderança; sem ouro para pagar 2 ouros",
					extraPorto(ObjetoJson.builder()
							.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
							.put("carta", cartaIdFinal)
							.put("teste", teste.paraJson())
							.put("sucesso", false)
							.put("contratado", false)
							.put("ouro", BigDecimal.valueOf(ouro))
							.build()),
					false);
		}
		String idDecisao = "ESPECIALISTA_PAGAMENTO_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId,
				"Falha no teste de Liderança: pagar 2 ouros para contratar " + cartaIdFinal + " ou desistir",
				List.of(OPCAO_PAGAR_DOIS, OPCAO_DESISTIR),
				new ContinuacaoDecisao.ContinuacaoEspecialistaPagamento(jogadorId, carta),
				AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		return new ResultadoAcao("Falha no teste de Liderança para contratar " + cartaIdFinal,
				extraPorto(ObjetoJson.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
						.put("carta", cartaIdFinal)
						.put("teste", teste.paraJson())
						.put("sucesso", false)
						.put("contratado", false)
						.put("escolhaPendente", true)
						.put("opcoes", ListaJson.ofStrings(List.of(OPCAO_PAGAR_DOIS, OPCAO_DESISTIR)))
						.put("ouro", BigDecimal.valueOf(ouro))
						.build()),
				false);
	}

	private Especialista contratarEspecialista(String jogadorId, Carta carta) {
		Especialista especialista = new Especialista(jogadorId, carta, carta.detalhes());
		estadoRumores.adicionarEspecialista(jogadorId, especialista);
		return especialista;
	}

	private ResultadoAcao executarUsoCartaGloria(String jogadorId, long sequencia, ObjetoJson comando) {
		String cartaId = textoObrigatorio(comando, "carta");
		if (cartaId == null) {
			cartaId = textoObrigatorio(comando, "cartaId");
		}
		if (cartaId == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Informe a carta de glória no campo 'carta'");
		}
		if (preparacao == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui preparação com cartas de glória");
		}
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		int limiteMao = limiteMaoGloria(jogadorId);
		if (mao.size() > limiteMao) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DESCARTE_OBRIGATORIO,
					"Mão de glória acima de " + limiteMao + " cartas: conclua o descarte obrigatório");
		}
		Carta carta = null;
		for (Carta candidata : mao) {
			if (candidata.id().equals(cartaId)) {
				carta = candidata;
				break;
			}
		}
		if (carta == null) {
			throw registrarRejeicao(jogadorId, sequencia, CodigoErro.CARTA_NAO_POSSIDA,
					"Carta de glória não pertence ao jogador: " + cartaId);
		}
		Gloria gloria = new Gloria(carta);
		if (!gloria.efeitoProvisorioAplicavel()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_PLACEHOLDER,
					"Carta de glória " + cartaId + " sem dados estruturados para uso (placeholder): "
							+ gloria.motivoPlaceholder());
		}
		if (!gloria.podeSerUsadaEm(contextoUso)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Carta " + cartaId + " não permite uso na janela " + contextoUso.name());
		}
		String codigo = gloria.efeito().codigo();
		if (!efeitoGloriaImplementado(codigo)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Efeito da carta " + cartaId + " não implementado nesta fase: " + codigo);
		}
		ResultadoEfeitoGloria resultado = aplicarEfeitoGloria(jogadorId, sequencia, gloria);
		boolean manterCarta = resultado.extra().getBoolean("manterCarta").orElse(false);
		boolean devolverAoBaralho = resultado.extra().getBoolean("devolverCartaAoBaralho").orElse(false);
		if (!manterCarta) {
			preparacao.removerCartaGloria(jogadorId, cartaId).ifPresent(descartada -> {
				if (devolverAoBaralho) {
					preparacao.devolverCartaEmbaralhada(TipoCarta.GLORIA, descartada);
				} else {
					descartarCartaGloria(jogadorId, descartada);
				}
			});
		}
		registrarResolucaoGloria(jogadorId, gloria, resultado);
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, carta, codigo, resultado.detalhe(), resultado.extra()));
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("carta", cartaId)
				.put("efeito", codigo)
				.put("detalhe", resultado.detalhe());
		for (String chave : resultado.extra().keys()) {
			if (!"manterCarta".equals(chave) && !"devolverCartaAoBaralho".equals(chave)) {
				extra.put(chave, resultado.extra().get(chave));
			}
		}
		if (resultado.escolhaPendente()) {
			extra.put("escolhaPendente", true);
		}
		extra.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		String detalhe = "Usou a carta de glória " + nomeCartaGloria(gloria) + ": " + resultado.detalhe();
		return new ResultadoAcao(detalhe, extra.build(), false);
	}

	/** Atalho de {@link #efeitoImplementado(TipoCarta, String)} para cartas de glória. */
	public static boolean efeitoGloriaImplementado(String codigo) {
		return efeitoImplementado(TipoCarta.GLORIA, codigo);
	}

	private ResultadoEfeitoGloria aplicarEfeitoGloria(String jogadorId, long sequencia, Gloria gloria) {
		return RegistroEfeitos.PADRAO.gloria().obter(gloria.efeitoCodigo())
				.map(efeito -> efeito.aplicar(new ContextoEfeitoPartida(this), jogadorId, sequencia, gloria))
				.orElseThrow(() -> registrarRejeicao(jogadorId, sequencia,
						RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de glória não implementado nesta fase: " + gloria.efeitoCodigo()));
	}

	private Carga descartarCargaAleatoria(String jogadorId) {
		List<Carga> cargas = new ArrayList<>(cargaDe(jogadorId));
		if (cargas.isEmpty()) {
			return null;
		}
		int indice = aleatoriedade().proximoInt(cargas.size());
		Carga perdida = cargas.remove(indice);
		definirCarga(jogadorId, cargas);
		if (preparacao != null) {
			descartarCartaCargaSeCatalogo(perdida.id());
		}
		return perdida;
	}

	private int repararDanosJogador(String jogadorId, int limite) {
		int restantes = Math.max(0, limite);
		int reparados = 0;
		for (LocalImpacto local : List.of(LocalImpacto.CASCO, LocalImpacto.CARGA, LocalImpacto.MASTROS,
				LocalImpacto.CANHOES, LocalImpacto.TRIPULACAO)) {
			while (restantes > 0 && danoDe(jogadorId, local) > 0) {
				if (local == LocalImpacto.TRIPULACAO) {
					definirTripulacaoSincronizada(jogadorId, tripulacaoAtualDe(jogadorId) + 1);
				} else {
					aplicarDano(jogadorId, local, -1);
				}
				restantes--;
				reparados++;
			}
		}
		return reparados;
	}

	private TestePericia forcarSucessoUltimoTeste(TestePericia original) {
		List<FaceDado> faces = new ArrayList<>(original.rolagem().dados());
		if (faces.isEmpty()) {
			faces.add(FaceDado.SUCESSO_1);
		} else {
			faces.set(0, FaceDado.SUCESSO_1);
		}
		TestePericia novo = new TestePericia(original.id(), original.jogadorId(), original.pericia(),
				original.valorPericia(), original.modificadores(), original.criterio(), original.contexto(),
				faces.size(), new Rolagem(faces));
		if (!testesPericia.isEmpty()) {
			testesPericia.set(testesPericia.size() - 1, novo);
		} else {
			testesPericia.add(novo);
		}
		return novo;
	}

	private void solicitarEscolhaGloria(String jogadorId, Gloria gloria, String descricao,
			List<String> opcoes, DadosEscolhaGloria dados, List<Integer> dadosSelecionaveis) {
		String idDecisao = "GLORIA_EFEITO_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, dadosSelecionaveis,
				new ContinuacaoDecisao.ContinuacaoEfeitoGloria(gloria.efeitoCodigo(), jogadorId, gloria, dados),
				ValidadorDecisao.NENHUM, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private void solicitarGloriaReativa(String gatilho, String jogadorId, Gloria gloria, String descricao,
			List<String> opcoes, List<Integer> dadosSelecionaveis, DadosEscolhaGloria dados,
			AposResolver aposResolver) {
		String idDecisao = "GLORIA_REATIVA_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, dadosSelecionaveis,
				new ContinuacaoDecisao.ContinuacaoGloriaReativa(gatilho, gloria.efeitoCodigo(), jogadorId,
						gloria, dados),
				ValidadorDecisao.NENHUM, aposResolver);
	}

	/**
	 * Procura entre os especialistas do jogador a primeira capacidade de reação
	 * ao teste de perícia informado (ex.: Observador em Rastrear). O tipo
	 * opcional restringe a procura ao especialista que abriu a decisão.
	 */
	private ReacaoEspecialistaRastreio localizarReacaoEspecialistaRastreio(String jogadorId,
			TestePericia teste, TipoEspecialista tipoFiltro) {
		if (preparacao == null || teste == null || !jogadores.contains(jogadorId)
				|| teste.quantidadeDados() <= 0) {
			return null;
		}
		for (Especialista especialista : especialistasDe(jogadorId)) {
			if (!especialista.efeitoProvisorioAplicavel()) {
				continue;
			}
			if (tipoFiltro != null && especialista.tipo() != tipoFiltro) {
				continue;
			}
			Optional<EfeitoReacaoTesteEspecialista> capacidade = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), EfeitoReacaoTesteEspecialista.class);
			if (capacidade.isEmpty() || !capacidade.get().periciasReagidas().contains(teste.pericia())) {
				continue;
			}
			if (capacidade.get().dadosRepetidos(contextoEspecialista, jogadorId, especialista) > 0) {
				return new ReacaoEspecialistaRastreio(especialista, capacidade.get());
			}
		}
		return null;
	}

	private void abrirDecisaoEspecialistaReacaoRastreio(String jogadorId, String alvo,
			AlvoRastreio alvoValidado, TestePericia teste, ReacaoEspecialistaRastreio reacao) {
		String idDecisao = DECISAO_ESPECIALISTA_REACAO_RASTREIO + (proximoIdDecisao++);
		List<String> opcoes = new ArrayList<>();
		for (int i = 0; i < teste.quantidadeDados(); i++) {
			opcoes.add(EfeitoReacaoTesteEspecialista.opcaoRepetirDado(reacao.estrategia().rotuloReacao(), i));
		}
		opcoes.add(EfeitoReacaoTesteEspecialista.OPCAO_NAO_USAR);
		String descricao = reacao.estrategia().descricaoOferta(teste);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoEspecialistaReacaoRastreio(jogadorId, alvo,
						alvoValidado == null ? null : alvoValidado.tipo().name(),
						alvoValidado == null ? null : alvoValidado.identificador(), teste,
						reacao.especialista().tipo()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private void executarEspecialistaReacaoRastreio(
			ContinuacaoDecisao.ContinuacaoEspecialistaReacaoRastreio escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		TestePericia original = escolha.testeOriginal();
		AlvoRastreio alvoValidado = alvoRastreioDe(escolha.alvoValidadoTipo(),
				escolha.alvoValidadoIdentificador());
		ReacaoEspecialistaRastreio atual = localizarReacaoEspecialistaRastreio(jogadorId, original,
				escolha.tipoEspecialista());
		if (atual == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Especialista " + nomeTipoEspecialista(escolha.tipoEspecialista())
							+ " não está mais disponível para reagir ao teste de Rastrear");
		}
		String rotulo = atual.estrategia().rotuloReacao();
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty()
				|| EfeitoReacaoTesteEspecialista.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, rotulo
					+ ": oferta recusada; resultado do teste de Rastrear mantido");
			continuarFluxoAposTesteRastreio(jogadorId, escolha.alvo(), alvoValidado, original);
			return;
		}
		if (!EfeitoReacaoTesteEspecialista.ehOpcaoRepetirDado(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + rotulo + ": " + opcaoNormalizada);
		}
		int indice = EfeitoReacaoTesteEspecialista.indiceOpcaoRepetirDado(opcaoNormalizada);
		if (indice < 0 || indice >= original.quantidadeDados()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Índice de dado inválido para repetição de " + rotulo + ": " + indice);
		}
		TestePericia repetido = ArmasEspeciais.repetirDados(original, List.of(indice), dado);
		substituirTestePericia(original, repetido);
		String detalhe = atual.estrategia().detalheReacao(original, repetido, indice);
		registrarEventoPublico(jogadorId, "ESPECIALISTA", detalhe);
		registrarEventoPublico(jogadorId, ACAO_RASTREAR, detalheTesteRastreio(escolha.alvo(), repetido));
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
		continuarFluxoAposTesteRastreio(jogadorId, escolha.alvo(), alvoValidado, repetido);
	}

	private static String nomeTipoEspecialista(TipoEspecialista tipo) {
		if (tipo == null) {
			return "Especialista";
		}
		return switch (tipo) {
			case OBSERVADOR -> "Observador";
			case MESTRE_ATIRADOR -> "Mestre atirador";
			case MESTRE_DAS_ARMAS -> "Mestre das armas";
			case MESTRE_EM_VELEJAR -> "Mestre em velejar";
			case MESTRE_CARPINTEIRO -> "Mestre carpinteiro";
			case MEDICO_DO_NAVIO -> "Médico do navio";
			case COMISSARIO_DE_BORDO -> "Comissário de bordo";
			case CAPITAO_ATIRADOR -> "Capitão atirador";
			case DONALDO_DOZE_BOLSOS -> "Donaldo Doze Bolsos";
			case PRISIONEIRO_LIBERTADO -> "Prisioneiro libertado";
		};
	}

	/**
	 * Procura na mão do jogador a primeira carta cujo efeito declara reação a
	 * testes de Rastrear. A ordem da mão é preservada para tornar a oferta
	 * determinística; apenas uma reação é oferecida por teste.
	 */
	private ReacaoRastreio localizarReacaoRastreio(String jogadorId, TestePericia teste) {
		if (preparacao == null || teste == null || !jogadores.contains(jogadorId)) {
			return null;
		}
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		if (mao.size() > limiteMaoGloria(jogadorId)) {
			return null;
		}
		for (Carta carta : mao) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoReacaoTeste> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoReacaoTeste.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			EfeitoReacaoTeste estrategia = capacidade.get();
			if (!estrategia.periciasReagidas().contains(teste.pericia())) {
				continue;
			}
			if (estrategia.somenteEmFalha() && teste.sucesso()) {
				continue;
			}
			return new ReacaoRastreio(carta, gloria, estrategia);
		}
		return null;
	}

	private void abrirDecisaoGloriaReacaoRastreio(String jogadorId, String alvo, AlvoRastreio alvoValidado,
			TestePericia teste, ReacaoRastreio reacao) {
		String idDecisao = DECISAO_GLORIA_REACAO_RASTREIO + (proximoIdDecisao++);
		String descricao = reacao.estrategia().descricaoOferta(reacao.gloria(), teste);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao,
				List.of(EfeitoReacaoTeste.OPCAO_NAO_USAR, EfeitoReacaoTeste.OPCAO_USAR), List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaReacaoRastreio(jogadorId, reacao.carta().id(),
						reacao.gloria(), alvo,
						alvoValidado == null ? null : alvoValidado.tipo().name(),
						alvoValidado == null ? null : alvoValidado.identificador(), teste),
				ValidadorDecisao.NENHUM, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private void executarGloriaReacaoRastreio(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoRastreio escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		AlvoRastreio alvoValidado = alvoRastreioDe(escolha.alvoValidadoTipo(),
				escolha.alvoValidadoIdentificador());
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || EfeitoReacaoTeste.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nome + ": oferta recusada; carta mantida na mão");
			concluirRastreio(jogadorId, escolha.alvo(), alvoValidado, escolha.testeOriginal());
			return;
		}
		if (!EfeitoReacaoTeste.OPCAO_USAR.equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(escolha.cartaId()))) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"A carta " + escolha.cartaId() + " não está mais na mão de " + jogadorId);
		}
		EfeitoReacaoTeste estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoReacaoTeste.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de reação a teste não disponível: " + gloria.efeitoCodigo()));
		TestePericia original = escolha.testeOriginal();
		if (estrategia.somenteEmFalha() && original.sucesso()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					nome + " só pode reagir a testes que falharam");
		}
		EfeitoReacaoTeste.Reacao reacao = estrategia.aplicarReacao(new ContextoEfeitoPartida(this),
				jogadorId, gloria, original);
		TestePericia convertido = reacao.teste();
		if (convertido == null || !convertido.sucesso()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					nome + ": reação não resultou em sucesso no teste de " + original.pericia().name());
		}
		substituirTestePericia(original, convertido);
		List<DadoConvertido> alteracoes = alteracoesDados(original, convertido);
		String detalhe = reacao.detalhe().isBlank()
				? nome + ": teste de " + original.pericia().name() + " convertido em sucesso"
				: reacao.detalhe();
		ObjetoJson extra = extraReacaoRastreio(escolha, gloria, original, convertido, alteracoes);
		preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
				.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		estadoRumores.definirResolucaoGloria(jogadorId,
				new ResolucaoGloria(escolha.cartaId(), nome, gloria.efeitoCodigo(), detalhe, false));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(),
				detalhe, extra));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		registrarEventoPublico(jogadorId, ACAO_RASTREAR, detalheTesteRastreio(escolha.alvo(), convertido));
		concluirRastreio(jogadorId, escolha.alvo(), alvoValidado, convertido);
		versao++;
	}

	private ReacaoTeste localizarReacaoTeste(String jogadorId, TestePericia teste) {
		if (preparacao == null || teste == null || teste.sucesso() || !jogadores.contains(jogadorId)
				|| decisaoEmAberto != null) {
			return null;
		}
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		if (mao.size() > limiteMaoGloria(jogadorId)) {
			return null;
		}
		for (Carta carta : mao) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoReacaoTeste> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoReacaoTeste.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			EfeitoReacaoTeste estrategia = capacidade.get();
			if (!estrategia.periciasReagidas().contains(teste.pericia())) {
				continue;
			}
			if (estrategia.somenteEmFalha() && teste.sucesso()) {
				continue;
			}
			return new ReacaoTeste(carta, gloria, estrategia);
		}
		return null;
	}

	private void abrirDecisaoReacaoTeste(String jogadorId, ReacaoTeste reacao, ContinuacaoDecisao continuacao) {
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		TestePericia testeOriginal = extrairTesteOriginal(continuacao);
		String descricao = reacao.estrategia().descricaoOferta(contexto, jogadorId, reacao.gloria(),
				testeOriginal);
		List<String> opcoes = reacao.estrategia().opcoesReacao(contexto, jogadorId, reacao.gloria(),
				testeOriginal);
		if (opcoes == null || opcoes.isEmpty()) {
			opcoes = List.of(EfeitoReacaoTeste.OPCAO_NAO_USAR, EfeitoReacaoTeste.OPCAO_USAR);
		}
		String idDecisao = DECISAO_GLORIA_REACAO_TESTE + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(), continuacao,
				ValidadorDecisao.NENHUM, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	private static TestePericia extrairTesteOriginal(ContinuacaoDecisao continuacao) {
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoRumorPorto escolha) {
			return escolha.testeOriginal();
		}
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoInvestigarRumor escolha) {
			return escolha.testeOriginal();
		}
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoRecrutamento escolha) {
			return escolha.testeOriginal();
		}
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoEspecialista escolha) {
			return escolha.testeOriginal();
		}
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoReivindicar escolha) {
			return escolha.testeOriginal();
		}
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoConcluir escolha) {
			return escolha.testeOriginal();
		}
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoSequencia escolha) {
			return escolha.testeOriginal();
		}
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoVendaDonaldo escolha) {
			return escolha.testeOriginal();
		}
		if (continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReacaoMovimento escolha) {
			return escolha.testeOriginal();
		}
		return null;
	}

	private TestePericia resolverReacaoTeste(String jogadorId, String cartaId, Gloria gloria,
			TestePericia original, String opcao) {
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		String nome = nomeCartaGloria(gloria);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || EfeitoReacaoTeste.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nome + ": oferta recusada; resultado do teste de "
					+ nomePericiaTeste(original) + " mantido; carta mantida na mão");
			return original;
		}
		EfeitoReacaoTeste estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoReacaoTeste.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de reação a teste não disponível: " + gloria.efeitoCodigo()));
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(cartaId))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"A carta " + cartaId + " não está mais na mão de " + jogadorId);
		}
		List<String> opcoes = estrategia.opcoesReacao(contexto, jogadorId, gloria, original);
		if (opcoes == null || !opcoes.contains(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (estrategia.somenteEmFalha() && original.sucesso()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					nome + " só pode reagir a testes que falharam");
		}
		EfeitoReacaoTeste.Reacao reacao = estrategia.aplicarReacao(contexto, jogadorId, gloria, original,
				opcaoNormalizada);
		TestePericia convertido = reacao.teste();
		if (convertido == null || !convertido.sucesso()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					nome + ": reação não resultou em sucesso no teste de " + nomePericiaTeste(original));
		}
		substituirTestePericia(original, convertido);
		if (!reacao.manterCarta()) {
			preparacao.removerCartaGloria(jogadorId, cartaId)
					.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		}
		List<DadoConvertido> alteracoes = alteracoesDados(original, convertido);
		String detalhePublico = reacao.detalhe().isBlank()
				? nome + ": teste de " + nomePericiaTeste(original) + " convertido em sucesso"
				: reacao.detalhe();
		String detalhePrivado = detalhePublico;
		if (!reacao.cargaDescartada().isBlank()) {
			detalhePrivado += " (carga de RUM descartada: " + reacao.cargaDescartada() + ")";
		}
		ObjetoJson extra = extraReacaoTeste(cartaId, gloria, original, convertido, alteracoes, reacao);
		estadoRumores.definirResolucaoGloria(jogadorId,
				new ResolucaoGloria(cartaId, nome, gloria.efeitoCodigo(), detalhePrivado, false));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(),
				detalhePrivado, extra));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhePublico);
		registrarMensagemPrivada(jogadorId, detalhePrivado);
		versao++;
		return convertido;
	}

	private static String nomePericiaTeste(TestePericia teste) {
		if (teste == null || teste.pericia() == null) {
			return "perícia";
		}
		return switch (teste.pericia()) {
			case LIDERANCA -> "Liderança";
			case INFLUENCIA -> "Influência";
			case NAVEGACAO -> "Navegação";
			case RASTREAR -> "Rastrear";
		};
	}

	private ObjetoJson extraReacaoTeste(String cartaId, Gloria gloria, TestePericia original,
			TestePericia convertido, List<DadoConvertido> alteracoes, EfeitoReacaoTeste.Reacao reacao) {
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("carta", cartaId)
				.put("efeito", gloria.efeitoCodigo())
				.put("pericia", original.pericia().name())
				.put("contexto", original.contexto())
				.put("testeOriginal", original.paraJson())
				.put("teste", convertido.paraJson())
				.put("convertido", true)
				.put("sucesso", convertido.sucesso())
				.put("sucessosOriginais", BigDecimal.valueOf(original.sucessos()))
				.put("sucessos", BigDecimal.valueOf(convertido.sucessos()))
				.put("manterCarta", reacao.manterCarta());
		if (!reacao.cargaDescartada().isBlank()) {
			extra.put("cargaDescartada", reacao.cargaDescartada());
		}
		if (!alteracoes.isEmpty()) {
			List<ValorJson> dados = new ArrayList<>();
			for (DadoConvertido alteracao : alteracoes) {
				dados.add(ObjetoJson.builder()
						.put("indice", BigDecimal.valueOf(alteracao.indice()))
						.put("faceOriginal", alteracao.original() == null ? "nenhum" : alteracao.original().name())
						.put("faceConvertida", alteracao.nova() == null ? "nenhum" : alteracao.nova().name())
						.build());
			}
			extra.put("dadosConvertidos", ListaJson.of(dados.toArray(ValorJson[]::new)))
					.put("dadoConvertido", BigDecimal.valueOf(alteracoes.get(0).indice()));
		}
		return extra.build();
	}

	private void executarGloriaReacaoRumorPorto(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoRumorPorto escolha, String opcao) {
		TestePericia finalTest = resolverReacaoTeste(escolha.jogadorId(), escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		finalizarObterRumorPorto(escolha.jogadorId(), escolha.abandonado(), escolha.visitaMarques(),
				escolha.muitasBruxas(), finalTest, escolha.custo(), escolha.habilidadeAplicada());
	}

	private void executarGloriaReacaoInvestigarRumor(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoInvestigarRumor escolha, String opcao) {
		TestePericia finalTest = resolverReacaoTeste(escolha.jogadorId(), escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		finalizarInvestigacaoRumor(escolha.jogadorId(), escolha.rumor(), finalTest, escolha.noMar());
	}

	private void executarGloriaReacaoRecrutamento(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoRecrutamento escolha, String opcao) {
		TestePericia finalTest = resolverReacaoTeste(escolha.jogadorId(), escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		if (escolha.testarApenas()) {
			finalizarTestarRecrutamento(escolha.jogadorId(), escolha.portoId(), finalTest);
		} else {
			finalizarRecrutamento(escolha.jogadorId(), escolha.portoId(), escolha.solicitados(), finalTest);
		}
	}

	private void executarGloriaReacaoEspecialista(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoEspecialista escolha, String opcao) {
		TestePericia finalTest = resolverReacaoTeste(escolha.jogadorId(), escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		Carta carta = cartaPorId(TipoCarta.GLORIA, escolha.especialistaCartaId());
		finalizarContratacaoEspecialista(escolha.jogadorId(), carta, finalTest);
	}

	private void executarGloriaReacaoMissaoReivindicar(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoReivindicar escolha, String opcao) {
		Missao missao = localizarMissao(escolha.missaoId());
		if (missao == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"A missão " + escolha.missaoId() + " não está mais disponível para reivindicação");
		}
		TestePericia finalTest = resolverReacaoTeste(escolha.jogadorId(), escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		finalizarReivindicacaoMissao(escolha.jogadorId(), missao, finalTest, false, 0);
	}

	private void executarGloriaReacaoMissaoConcluir(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoConcluir escolha, String opcao) {
		Missao missao = localizarMissao(escolha.missaoId());
		EfeitoMissao estrategia = registroMissao(missao);
		if (missao == null || estrategia == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"A missão " + escolha.missaoId() + " não está mais disponível para conclusão");
		}
		TestePericia finalTest = resolverReacaoTeste(escolha.jogadorId(), escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		finalizarConclusaoMissaoForaDoPorto(escolha.jogadorId(), missao, estrategia, escolha.pericia(),
				escolha.zonaId(), finalTest);
	}

	private void executarGloriaReacaoMissaoSequencia(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoSequencia escolha, String opcao) {
		Missao missao = localizarMissao(escolha.missaoId());
		EfeitoMissao estrategia = registroMissao(missao);
		if (missao == null || estrategia == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"A missão " + escolha.missaoId() + " não está mais disponível para conclusão");
		}
		TestePericia finalTest = resolverReacaoTeste(escolha.jogadorId(), escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		List<TestePericia> acumulados = new ArrayList<>(escolha.testesAcumulados());
		acumulados.add(finalTest);
		List<EfeitoMissao.TesteSequenciaConclusao> definicoes = definicoesSequenciaTestes(estrategia);
		if (estrategia.interrompeSequenciaNaFalha() && !finalTest.sucesso()) {
			finalizarSequenciaTestes(escolha.jogadorId(), missao, estrategia, definicoes, acumulados);
			return;
		}
		continuarSequenciaTestes(escolha.jogadorId(), missao, estrategia, definicoes,
				escolha.indice() + 1, acumulados);
	}

	private void executarGloriaReacaoVendaDonaldo(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoVendaDonaldo escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		TestePericia finalTest = resolverReacaoTeste(jogadorId, escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		if (finalTest.sucesso()) {
			int bonus = Math.max(0, finalTest.sucessos());
			if (bonus > 0) {
				definirOuro(jogadorId, ouroDe(jogadorId) + bonus);
				registrarMensagemPrivada(jogadorId, "Donaldo Doze Bolsos: teste de Influência convertido "
						+ "em sucesso; bônus +" + bonus + " ouros");
			}
			return;
		}
		List<Carga> cargasRestantes = cargaDe(jogadorId);
		if (cargasRestantes.size() == 1) {
			Carga perdida = cargasRestantes.get(0);
			definirCarga(jogadorId, List.of());
			if (preparacao != null) {
				descartarCartaCargaSeCatalogo(perdida.id());
			}
			registrarMensagemPrivada(jogadorId,
					"Donaldo Doze Bolsos: falha no teste de Influência; carga perdida " + perdida.id());
		} else if (!cargasRestantes.isEmpty()) {
			List<String> opcoes = cargasRestantes.stream().map(Carga::id).toList();
			String idDecisao = "DONALDO_CARGA_" + (proximoIdDecisao++);
			abrirDecisaoTipada(idDecisao, jogadorId,
					"Donaldo Doze Bolsos: falha no teste de Influência; escolha uma carga para perder",
					opcoes,
					new ContinuacaoDecisao.ContinuacaoDonaldoCarga(jogadorId, escolha.donaldoId()),
					AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
		}
	}

	private void executarGloriaReacaoMovimento(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoMovimento escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		TestePericia finalTest = resolverReacaoTeste(jogadorId, escolha.cartaId(), escolha.gloria(),
				escolha.testeOriginal(), opcao);
		if (escolha.etapaAporte()) {
			if (finalTest.sucesso()) {
				String detalheSucesso = "Habilidade do capitão " + escolha.habilidadeAporte() + ": teste de "
						+ finalTest.pericia() + " aprovado para aportar em " + escolha.destino().portoId();
				registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalheSucesso);
				registrarMensagemPrivada(jogadorId, detalheSucesso);
				finalizarMovimento(jogadorId, escolha.origem(), escolha.destino(),
						escolha.testeNavioFantasma(), finalTest, escolha.habilidadeAporte());
			} else {
				falharMovimentoAporte(jogadorId, escolha.origem(), escolha.destino(),
						escolha.habilidadeAporte(), escolha.testeOriginal().pericia(), finalTest);
			}
			return;
		}
		if (finalTest.sucesso()) {
			registrarEventoPublico(jogadorId, "RUMOR",
					"Navio fantasma: teste de Liderança na tentativa de mover para "
							+ escolha.destino().zonaId() + " (SUCESSO)");
			continuarMovimentoAposNavioFantasma(jogadorId, escolha.origem(), escolha.destino(),
					escolha.exigeTesteAporte(), finalTest);
		} else {
			falharMovimentoNavioFantasma(jogadorId, escolha.origem(), escolha.destino(), finalTest);
		}
	}

	private void substituirTestePericia(TestePericia original, TestePericia ajustado) {
		for (int i = testesPericia.size() - 1; i >= 0; i--) {
			if (testesPericia.get(i).id().equals(original.id())) {
				testesPericia.set(i, ajustado);
				return;
			}
		}
		testesPericia.add(ajustado);
	}

	private List<DadoConvertido> alteracoesDados(TestePericia original, TestePericia ajustado) {
		List<FaceDado> antes = original.rolagem().dados();
		List<FaceDado> depois = ajustado.rolagem().dados();
		List<DadoConvertido> alteracoes = new ArrayList<>();
		int total = Math.max(antes.size(), depois.size());
		for (int i = 0; i < total; i++) {
			FaceDado faceAntes = i < antes.size() ? antes.get(i) : null;
			FaceDado faceDepois = i < depois.size() ? depois.get(i) : null;
			if (!Objects.equals(faceAntes, faceDepois)) {
				alteracoes.add(new DadoConvertido(i, faceAntes, faceDepois));
			}
		}
		return alteracoes;
	}

	private ObjetoJson extraReacaoRastreio(ContinuacaoDecisao.ContinuacaoGloriaReacaoRastreio escolha,
			Gloria gloria, TestePericia original, TestePericia convertido, List<DadoConvertido> alteracoes) {
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("testeOriginal", original.paraJson())
				.put("teste", convertido.paraJson())
				.put("convertido", true)
				.put("sucesso", convertido.sucesso())
				.put("sucessosOriginais", BigDecimal.valueOf(original.sucessos()))
				.put("sucessos", BigDecimal.valueOf(convertido.sucessos()));
		if (escolha.alvo() != null) {
			extra.put("alvo", escolha.alvo());
		}
		if (escolha.alvoValidadoTipo() != null) {
			extra.put("tipoAlvo", escolha.alvoValidadoTipo());
		}
		if (!alteracoes.isEmpty()) {
			List<ValorJson> dados = new ArrayList<>();
			for (DadoConvertido alteracao : alteracoes) {
				dados.add(ObjetoJson.builder()
						.put("indice", BigDecimal.valueOf(alteracao.indice()))
						.put("faceOriginal", alteracao.original() == null ? "nenhum" : alteracao.original().name())
						.put("faceConvertida", alteracao.nova() == null ? "nenhum" : alteracao.nova().name())
						.build());
			}
			extra.put("dadosConvertidos", ListaJson.of(dados.toArray(ValorJson[]::new)))
					.put("dadoConvertido", BigDecimal.valueOf(alteracoes.get(0).indice()));
		}
		return extra.build();
	}

	private boolean oferecerGloriaPosBatalha(String jogadorId, EfeitoPosBatalha.Momento momento,
			Carta cartaEspecifica) {
		if (preparacao == null || encerrada || jogadorId == null || !jogadores.contains(jogadorId)
				|| capitaesMortos.contains(jogadorId) || decisaoEmAberto != null) {
			return false;
		}
		if (preparacao.cartasGloria(jogadorId).size() > limiteMaoGloria(jogadorId)) {
			return false;
		}
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		List<Carta> candidatas = cartaEspecifica == null ? new ArrayList<>(mao)
				: mao.stream().filter(carta -> carta.id().equals(cartaEspecifica.id())).findFirst()
						.map(List::of).orElse(List.of());
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		for (Carta carta : candidatas) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()) {
				continue;
			}
			Optional<EfeitoPosBatalha> posBatalha = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoPosBatalha.class);
			if (posBatalha.isEmpty() || !posBatalha.get().momentosDisponiveis().contains(momento)) {
				continue;
			}
			boolean aguardarRetomadaCombate = aoTerminarCombate != null
					&& (momento == EfeitoPosBatalha.Momento.APOS_COMBATE_NAVAL
							|| (combateNaval() != null && combateNaval().encerrado()));
			AposResolver aposResolver = aguardarRetomadaCombate ? AposResolver.NENHUM
					: AposResolver.AVANCAR_TURNO_SE_SEM_ACOES;
			Optional<EfeitoReparoGloria> reparo = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoReparoGloria.class);
			if (reparo.isPresent()) {
				Map<LocalImpacto, Integer> danos = reparo.get().danosReparaveis(contexto, jogadorId);
				int limite = reparo.get().limiteReparos(gloria);
				if (danos.isEmpty() || limite <= 0) {
					continue;
				}
				abrirDecisaoReparoGloria(jogadorId, carta.id(), gloria, reparo.get(), limite, 0,
						List.of(), aposResolver, contexto);
				return true;
			}
			Optional<EfeitoCompraRumorGloria> compra = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoCompraRumorGloria.class);
			if (compra.isPresent()) {
				EfeitoCompraRumorGloria.Impedimento impedimento = compra.get().impedimento(contexto, jogadorId,
						gloria);
				if (impedimento != null) {
					registrarMensagemPrivada(jogadorId, nomeCartaGloria(gloria) + " indisponível: "
							+ impedimento.mensagem() + "; carta mantida na mão");
					continue;
				}
				abrirDecisaoInterrogar(jogadorId, carta.id(), gloria, compra.get(), aposResolver, contexto);
				return true;
			}
			Optional<EfeitoMovimentoNavalGloria> movimento = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoMovimentoNavalGloria.class);
			if (movimento.isPresent()) {
				EfeitoMovimentoNavalGloria.Alvo alvo = movimento.get().alvo(contexto, jogadorId, gloria)
						.orElse(null);
				if (alvo == null) {
					continue;
				}
				abrirDecisaoGloriaEscolhaNpc(jogadorId, carta.id(), gloria, movimento.get(), alvo,
						aposResolver);
				return true;
			}
		}
		return false;
	}

	private boolean oferecerGloriaVitoriaAlheia(String vencedorId, Nacao nacao,
			EfeitoRecompensaVitoriaGloria.Origem origem,
			List<EfeitoPosBatalha.Momento> momentosVencedor) {
		if (preparacao == null || encerrada || vencedorId == null || nacao == null
				|| nacao == Nacao.DESCONHECIDA || origem == null || decisaoEmAberto != null
				|| !jogadores.contains(vencedorId)) {
			return false;
		}
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		for (String donoId : jogadores) {
			if (donoId.equals(vencedorId) || capitaesMortos.contains(donoId)) {
				continue;
			}
			if (preparacao.cartasGloria(donoId).size() > limiteMaoGloria(donoId)) {
				continue;
			}
			for (Carta carta : new ArrayList<>(preparacao.cartasGloria(donoId))) {
				Gloria gloria = new Gloria(carta);
				if (!gloria.efeitoProvisorioAplicavel()) {
					continue;
				}
				Optional<EfeitoRecompensaVitoriaGloria> capacidade = RegistroEfeitos.PADRAO.gloria()
						.obter(gloria.efeitoCodigo(), EfeitoRecompensaVitoriaGloria.class);
				if (capacidade.isEmpty()) {
					continue;
				}
				EfeitoRecompensaVitoriaGloria.Alvo alvo = capacidade.get().alvo(contexto, donoId, gloria,
						vencedorId, nacao, origem).orElse(null);
				if (alvo == null) {
					continue;
				}
				boolean aguardarRetomadaCombate = aoTerminarCombate != null
						&& (origem == EfeitoRecompensaVitoriaGloria.Origem.NAVIO_NAVAL_NPC
								|| (combateNaval() != null && combateNaval().encerrado()));
				AposResolver aposResolver = aguardarRetomadaCombate ? AposResolver.NENHUM
						: AposResolver.AVANCAR_TURNO_SE_SEM_ACOES;
				abrirDecisaoGloriaVitimaInfluencia(donoId, carta.id(), gloria, capacidade.get(), alvo,
						momentosVencedor, aposResolver, contexto);
				return true;
			}
		}
		return false;
	}

	private void abrirDecisaoGloriaVitimaInfluencia(String donoId, String cartaId, Gloria gloria,
			EfeitoRecompensaVitoriaGloria capacidade, EfeitoRecompensaVitoriaGloria.Alvo alvo,
			List<EfeitoPosBatalha.Momento> momentosVencedor, AposResolver aposResolver,
			ContextoEfeitoPartida contexto) {
		String idDecisao = DECISAO_GLORIA_VITIMA + (proximoIdDecisao++);
		String descricao = capacidade.descricaoOferta(contexto, donoId, gloria, alvo);
		List<String> opcoes = List.of(EfeitoRecompensaVitoriaGloria.OPCAO_NAO_USAR,
				EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR);
		abrirDecisaoTipada(idDecisao, donoId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaVitimaInfluencia(donoId, cartaId, gloria,
						alvo.vencedorId(), alvo.nacao(), alvo.origem(), momentosVencedor, aposResolver),
				ValidadorDecisao.NENHUM, aposResolver);
	}

	private void executarGloriaVitimaInfluencia(
			ContinuacaoDecisao.ContinuacaoGloriaVitimaInfluencia escolha, String opcao) {
		String donoId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty()
				|| EfeitoRecompensaVitoriaGloria.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(donoId, nome + ": oferta recusada; carta mantida na mão");
			oferecerGloriaPosBatalhaVencedorAposVitima(escolha);
			return;
		}
		if (!EfeitoRecompensaVitoriaGloria.OPCAO_ATRIBUIR.equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		EfeitoRecompensaVitoriaGloria estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoRecompensaVitoriaGloria.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de recompensa por vitória alheia não disponível: " + gloria.efeitoCodigo()));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		EfeitoRecompensaVitoriaGloria.Alvo alvo = new EfeitoRecompensaVitoriaGloria.Alvo(escolha.vencedorId(),
				escolha.nacao(), escolha.origem());
		EfeitoRecompensaVitoriaGloria.Aplicacao aplicacao = estrategia.atribuir(contexto, donoId, gloria, alvo);
		finalizarGloriaVitimaInfluencia(escolha, aplicacao);
		oferecerGloriaPosBatalhaVencedorAposVitima(escolha);
	}

	private void finalizarGloriaVitimaInfluencia(
			ContinuacaoDecisao.ContinuacaoGloriaVitimaInfluencia escolha,
			EfeitoRecompensaVitoriaGloria.Aplicacao aplicacao) {
		String donoId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String detalhe = aplicacao.detalhe().isBlank()
				? nome + ": recompensa atribuída a " + aplicacao.vencedorId()
				: aplicacao.detalhe();
		ObjetoJson extra = ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("alvo", aplicacao.vencedorId())
				.put("vencedor", aplicacao.vencedorId())
				.put("nacao", aplicacao.nacao().name())
				.put("origem", escolha.origem().name())
				.put("recompensaNivel", BigDecimal.valueOf(aplicacao.nivel()))
				.build();
		if (preparacao != null) {
			preparacao.removerCartaGloria(donoId, escolha.cartaId())
					.ifPresent(descartada -> descartarCartaGloria(donoId, descartada));
		}
		estadoRumores.definirResolucaoGloria(donoId, new ResolucaoGloria(escolha.cartaId(), nome,
				gloria.efeitoCodigo(), detalhe, false));
		estadoRumores.registrarUsoGloria(new UsoGloria(donoId, gloria.carta(), gloria.efeitoCodigo(), detalhe,
				extra));
		registrarEventoPublico(donoId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(donoId, detalhe);
		versao++;
	}

	private void oferecerGloriaPosBatalhaVencedorAposVitima(
			ContinuacaoDecisao.ContinuacaoGloriaVitimaInfluencia escolha) {
		for (EfeitoPosBatalha.Momento momento : escolha.momentosVencedor()) {
			if (oferecerGloriaPosBatalha(escolha.vencedorId(), momento, null)) {
				return;
			}
		}
	}

	private void abrirDecisaoInterrogar(String jogadorId, String cartaId, Gloria gloria,
			EfeitoCompraRumorGloria compra, AposResolver aposResolver, ContextoEfeitoPartida contexto) {
		String idDecisao = DECISAO_GLORIA_INTERROGAR + (proximoIdDecisao++);
		String descricao = compra.descricaoOferta(contexto, jogadorId, gloria);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao,
				List.of(OPCAO_NAO_USAR, EfeitoCompraRumorGloria.OPCAO_COMPRAR), List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaInterrogar(jogadorId, cartaId, gloria, aposResolver),
				ValidadorDecisao.NENHUM, aposResolver);
	}

	private void abrirDecisaoInterrogarEscolha(String jogadorId, String cartaId, Gloria gloria,
			EfeitoCompraRumorGloria compra, EfeitoCompraRumorGloria.CompraRumor resultado,
			AposResolver aposResolver) {
		String idDecisao = DECISAO_GLORIA_INTERROGAR + "ESCOLHA_" + (proximoIdDecisao++);
		List<String> opcoes = new ArrayList<>();
		for (Rumor rumor : resultado.atuais()) {
			opcoes.add(rumor.id());
		}
		opcoes.add(resultado.novo().id());
		String descricao = compra.descricaoEscolha(resultado.atuais(), resultado.novo(), resultado.limite(),
				resultado.conservarEscolhido());
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaInterrogarEscolha(jogadorId, cartaId, gloria,
						resultado.atuais(), resultado.novo(), resultado.conservarEscolhido(), aposResolver),
				ValidadorDecisao.NENHUM, aposResolver);
	}

	private void executarGloriaInterrogar(ContinuacaoDecisao.ContinuacaoGloriaInterrogar escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		EfeitoCompraRumorGloria compra = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoCompraRumorGloria.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de compra de rumor não disponível: " + gloria.efeitoCodigo()));
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nomeCartaGloria(gloria)
					+ ": oferta recusada; carta mantida na mão");
			return;
		}
		if (!EfeitoCompraRumorGloria.OPCAO_COMPRAR.equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nomeCartaGloria(gloria) + ": " + opcaoNormalizada);
		}
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		EfeitoCompraRumorGloria.CompraRumor resultado = compra.comprar(contexto, jogadorId, gloria);
		if (resultado.escolhaPendente()) {
			abrirDecisaoInterrogarEscolha(jogadorId, escolha.cartaId(), gloria, compra, resultado,
					escolha.aposResolver());
			return;
		}
		finalizarGloriaInterrogar(jogadorId, escolha.cartaId(), gloria, resultado.detalhe(),
				resultado.novo());
	}

	private void executarGloriaInterrogarEscolha(
			ContinuacaoDecisao.ContinuacaoGloriaInterrogarEscolha escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		EfeitoCompraRumorGloria compra = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoCompraRumorGloria.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de compra de rumor não disponível: " + gloria.efeitoCodigo()));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		String detalhe = compra.resolverEscolha(contexto, jogadorId, gloria, escolha.atuais(),
				escolha.novo(), escolha.conservarEscolhido(), opcao);
		finalizarGloriaInterrogar(jogadorId, escolha.cartaId(), gloria, detalhe, escolha.novo());
	}

	private void finalizarGloriaInterrogar(String jogadorId, String cartaId, Gloria gloria, String detalhe,
			Rumor novo) {
		if (detalhe == null || detalhe.isBlank()) {
			detalhe = nomeCartaGloria(gloria) + ": rumor comprado";
		}
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("carta", cartaId)
				.put("efeito", gloria.efeitoCodigo())
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (novo != null) {
			extraBuilder.put("rumor", novo.id());
		}
		List<String> mantidos = estadoRumores.rumoresSecretos(jogadorId).stream().map(Rumor::id).toList();
		if (!mantidos.isEmpty()) {
			extraBuilder.put("rumoresSecretos", ListaJson.ofStrings(mantidos));
		}
		ObjetoJson extra = extraBuilder.build();
		if (preparacao != null) {
			preparacao.removerCartaGloria(jogadorId, cartaId)
					.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		}
		estadoRumores.definirResolucaoGloria(jogadorId, new ResolucaoGloria(cartaId, nomeCartaGloria(gloria),
				gloria.efeitoCodigo(), detalhe, false));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(),
				detalhe, extra));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
	}

	private void abrirDecisaoGloriaEscolhaNpc(String jogadorId, String cartaId, Gloria gloria,
			EfeitoMovimentoNavalGloria movimento, EfeitoMovimentoNavalGloria.Alvo alvo,
			AposResolver aposResolver) {
		String idDecisao = DECISAO_GLORIA_DIARIO + (proximoIdDecisao++);
		List<String> opcoes = new ArrayList<>();
		opcoes.add(OPCAO_NAO_USAR);
		opcoes.addAll(alvo.destinos());
		String descricao = movimento.descricaoOferta(gloria, alvo);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaEscolhaNpc(jogadorId, cartaId, gloria,
						alvo.npcId(), alvo.destinos(), aposResolver),
				ValidadorDecisao.NENHUM, aposResolver);
	}

	private void executarGloriaEscolhaNpc(ContinuacaoDecisao.ContinuacaoGloriaEscolhaNpc escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId,
					nomeCartaGloria(gloria) + ": oferta recusada; carta mantida na mão");
			return;
		}
		if (!escolha.destinos().contains(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Direção inválida para " + nomeCartaGloria(gloria) + ": " + opcaoNormalizada);
		}
		EfeitoMovimentoNavalGloria movimento = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoMovimentoNavalGloria.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de movimento naval não disponível: " + gloria.efeitoCodigo()));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		EfeitoMovimentoNavalGloria.Movimento aplicado = movimento.mover(contexto, jogadorId, gloria,
				escolha.npcId(), opcaoNormalizada);
		finalizarGloriaEscolhaNpc(escolha, aplicado);
	}

	private void finalizarGloriaEscolhaNpc(ContinuacaoDecisao.ContinuacaoGloriaEscolhaNpc escolha,
			EfeitoMovimentoNavalGloria.Movimento movimento) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String detalhe = movimento.detalhe().isBlank() ? nome + ": navio naval movido 1 zona"
				: movimento.detalhe();
		ObjetoJson extra = ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("npc", movimento.npcId())
				.put("origem", movimento.origem())
				.put("destino", movimento.destino())
				.put("origemNome", movimento.origemNome())
				.put("destinoNome", movimento.destinoNome())
				.build();
		if (preparacao != null) {
			preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
					.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		}
		estadoRumores.definirResolucaoGloria(jogadorId,
				new ResolucaoGloria(escolha.cartaId(), nome, gloria.efeitoCodigo(), detalhe, false));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(),
				gloria.efeitoCodigo(), detalhe, extra));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
	}

	private void abrirDecisaoReparoGloria(String jogadorId, String cartaId, Gloria gloria,
			EfeitoReparoGloria reparo, int restantes, int reparados, List<String> locaisReparados,
			AposResolver aposResolver, ContextoEfeitoPartida contexto) {
		String idDecisao = DECISAO_GLORIA_REPARO + (proximoIdDecisao++);
		Map<LocalImpacto, Integer> danos = reparo.danosReparaveis(contexto, jogadorId);
		List<String> opcoes = new ArrayList<>();
		if (reparados == 0) {
			opcoes.add(EfeitoReparoGloria.OPCAO_NAO_USAR);
		} else {
			opcoes.add(EfeitoReparoGloria.OPCAO_CONCLUIR);
		}
		for (LocalImpacto local : danos.keySet()) {
			opcoes.add(local.name());
		}
		String descricao = reparo.descricaoDecisao(nomeCartaGloria(gloria), danos, restantes, reparados);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaReparo(jogadorId, cartaId, gloria, restantes,
						reparados, locaisReparados, aposResolver),
				ValidadorDecisao.NENHUM, aposResolver);
	}

	private void executarGloriaReparo(ContinuacaoDecisao.ContinuacaoGloriaReparo escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		EfeitoReparoGloria reparo = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoReparoGloria.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de reparo não disponível: " + gloria.efeitoCodigo()));
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || EfeitoReparoGloria.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			if (escolha.reparados() == 0) {
				registrarMensagemPrivada(jogadorId, nomeCartaGloria(gloria)
						+ ": oferta recusada; carta mantida na mão");
				return;
			}
			finalizarGloriaReparo(escolha);
			return;
		}
		if (EfeitoReparoGloria.OPCAO_CONCLUIR.equals(opcaoNormalizada)) {
			if (escolha.reparados() == 0) {
				registrarMensagemPrivada(jogadorId, nomeCartaGloria(gloria)
						+ ": reparo encerrado sem uso; carta mantida na mão");
				return;
			}
			finalizarGloriaReparo(escolha);
			return;
		}
		LocalImpacto local;
		try {
			local = LocalImpacto.valueOf(opcaoNormalizada.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Local de reparo inválido: " + opcaoNormalizada);
		}
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		if (escolha.restantes() <= 0 || !reparo.repararUmPonto(contexto, jogadorId, local)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Sem dano reparável em " + local.name());
		}
		int reparados = escolha.reparados() + 1;
		int restantes = escolha.restantes() - 1;
		List<String> locais = new ArrayList<>(escolha.locaisReparados());
		locais.add(local.name());
		if (restantes > 0 && !reparo.danosReparaveis(contexto, jogadorId).isEmpty()) {
			abrirDecisaoReparoGloria(jogadorId, escolha.cartaId(), gloria, reparo,
					restantes, reparados, locais, escolha.aposResolver(), contexto);
			return;
		}
		finalizarGloriaReparo(new ContinuacaoDecisao.ContinuacaoGloriaReparo(jogadorId,
				escolha.cartaId(), gloria, restantes, reparados, locais, escolha.aposResolver()));
	}

	private void finalizarGloriaReparo(ContinuacaoDecisao.ContinuacaoGloriaReparo escolha) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		int reparados = escolha.reparados();
		if (reparados <= 0) {
			return;
		}
		Map<String, Integer> contagem = new LinkedHashMap<>();
		for (String local : escolha.locaisReparados()) {
			contagem.merge(local, 1, Integer::sum);
		}
		List<String> partes = new ArrayList<>();
		for (Map.Entry<String, Integer> entrada : contagem.entrySet()) {
			partes.add(entrada.getKey() + " " + entrada.getValue());
		}
		String nome = nomeCartaGloria(gloria);
		String detalhe = nome + ": reparou " + reparados + " ponto(s) de dano"
				+ (partes.isEmpty() ? "" : " (" + String.join(", ", partes) + ")");
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("danosReparados", BigDecimal.valueOf(reparados))
				.put("locaisReparados", ListaJson.ofStrings(escolha.locaisReparados()));
		if (!contagem.isEmpty()) {
			ObjetoJson.Builder reparos = ObjetoJson.builder();
			for (Map.Entry<String, Integer> entrada : contagem.entrySet()) {
				reparos.put(entrada.getKey().toLowerCase(Locale.ROOT), BigDecimal.valueOf(entrada.getValue()));
			}
			extraBuilder.put("reparosPorLocal", reparos.build());
		}
		ObjetoJson extra = extraBuilder.build();
		if (preparacao != null) {
			preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
					.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		}
		estadoRumores.definirResolucaoGloria(jogadorId, new ResolucaoGloria(escolha.cartaId(), nome,
				gloria.efeitoCodigo(), detalhe, false));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(), detalhe,
				extra));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
	}

	private void registrarResolucaoGloria(String jogadorId, Gloria gloria, ResultadoEfeitoGloria resultado) {
		estadoRumores.definirResolucaoGloria(jogadorId, new ResolucaoGloria(gloria.id(),
				gloria.detalhes().nome(), gloria.efeitoCodigo(), resultado.detalhe(),
				resultado.escolhaPendente()));
		registrarMensagemPrivada(jogadorId, "Carta de glória " + nomeCartaGloria(gloria) + ": "
				+ resultado.detalhe());
	}

	private void atualizarResolucaoGloria(String jogadorId, Gloria gloria, String detalhe) {
		estadoRumores.definirResolucaoGloria(jogadorId, new ResolucaoGloria(gloria.id(),
				gloria.detalhes().nome(), gloria.efeitoCodigo(), detalhe, false));
		registrarMensagemPrivada(jogadorId, "Carta de glória " + nomeCartaGloria(gloria) + ": " + detalhe);
		versao++;
	}

	private boolean possuiEspecialista(String jogadorId, TipoEspecialista tipo) {
		return estadoRumores.possuiEspecialista(jogadorId, tipo);
	}

	private ResultadoAcao executarPassar(String jogadorId) {
		if (relatorioBatalhaPendentePara(jogadorId)) {
			String tipo = relatoriosBatalhaPendentes.get(jogadorId);
			relatoriosBatalhaPendentes.remove(jogadorId);
			if ("MERCANTE".equals(tipo)) {
				relatoriosAtaqueMercante.remove(jogadorId);
			}
			aoTerminarCombate = null;
		} else {
			if (emCombate()) {
				throw new RegraJogoException(RegraJogoException.COMBATE_EM_ANDAMENTO,
						"Não é possível passar a vez durante combate ativo");
			}
			if (decisaoEmAberto != null) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Resolva a decisão pendente antes de passar a vez");
			}
		}
		turnoAtual.encerrar();
		return new ResultadoAcao("Passou o turno (ações restantes encerradas)", ObjetoJson.empty(), true);
	}

	private void avancarTurnoSeSemAcoes() {
		if (turnoAtual != null && relatorioBatalhaPendentePara(turnoAtual.jogadorId())) {
			return;
		}
		if (!encerrada && turnoAtual != null && turnoAtual.acoesRestantes() == 0
				&& !sessaoAportarAtiva(turnoAtual.jogadorId())) {
			encerrarTurnoAtual();
		}
	}

	private void encerrarTurnoAtual() {
		if (turnoAtual != null && relatorioBatalhaPendentePara(turnoAtual.jogadorId())) {
			return;
		}
		finalizarAcaoPortoAtual();
		String encerrandoId = turnoAtual == null ? null : turnoAtual.jogadorId();
		if (turnoAtual != null) {
			// Fim de turno não roda para capitão morto, em sucessão pendente ou em retorno.
			if (encerrandoId != null && !capitaesMortos.contains(encerrandoId)
					&& !sucessoesPendentes.containsKey(encerrandoId)
					&& !efeitosPersistentes.possuiRetornoPortoOrigem(encerrandoId)) {
				aplicarFimDeTurno(encerrandoId);
			}
			turnoAtual.encerrar();
			if (encerrandoId != null) {
				estadoRumores.removerEfeitosRumorTurno(encerrandoId);
			}
		}
		if (encerrada || rodadaAtual == null) {
			turnoAtual = null;
			return;
		}
		if (feedbackEventoPendente != null) {
			turnoPendenteAvanco = true;
			versao++;
			return;
		}
		avancarTurnoAposEncerramento();
	}

	private void avancarTurnoAposEncerramento() {
		if (encerrada || rodadaAtual == null) {
			turnoAtual = null;
			return;
		}
		if (rodadaAtual.avancarJogador()) {
			iniciarTurno(rodadaAtual.jogadorAtual());
		} else {
			finalizarRodadaAtual();
			// Declaração de vitória encerra a partida no fim da rodada em que foi feita.
			if (!declaracoesVitoria.isEmpty()) {
				finalizarPorDeclaracaoVitoria();
			} else {
				iniciarNovaRodada();
			}
		}
	}

	private void iniciarTurno(String jogadorId) {
		if (!encerrada && sucessoesPendentes.containsKey(jogadorId)) {
			EfeitosPersistentes.NavioPreservado preservado = efeitosPersistentes
					.navioPreservado(jogadorId).orElse(null);
			if (preservado != null && !preservado.confirmado()) {
				liberarNavioPreservadoDeSaque(jogadorId);
				if (tentarOferecerNavioComUmaHistoria(jogadorId)) {
					turnoAtual = null;
					versao++;
					return;
				}
				if (efeitosPersistentes.possuiNavioPreservado(jogadorId)) {
					turnoAtual = null;
					versao++;
					return;
				}
			}
			if (!aplicarSucessaoPendente(jogadorId)) {
				turnoAtual = null;
				abrirDecisaoSucessaoLote(jogadorId);
				versao++;
				return;
			}
		}
		if (encerrada) {
			turnoAtual = null;
			return;
		}
		if (efeitosPersistentes.possuiRetornoPortoOrigem(jogadorId)) {
			turnoAtual = null;
			abrirDecisaoRetornoSobrevivente(jogadorId);
			versao++;
			return;
		}
		turnoAtual = new Turno(jogadorId);
		turnosJogados.merge(jogadorId, 1, Integer::sum);
		aplicarInicioDeTurno(jogadorId);
		montarResumoInicioTurno(jogadorId);
		versao++;
		if (!encerrada && turnoAtual != null && turnoAtual.jogadorId().equals(jogadorId)
				&& decisaoEmAberto == null) {
			PosicaoNavio posicao = frota.posicao(jogadorId);
			if (posicao != null && !posicao.emPorto()) {
				verificarRastreioNpcs(jogadorId, "INICIO_TURNO");
			}
		}
	}

	private void montarResumoInicioTurno(String jogadorId) {
		int marco = marcoEventosPorJogador.getOrDefault(jogadorId, 0);
		int fim = eventos.size();
		int inicio = Math.min(Math.max(0, marco), fim);
		List<Evento> periodo = List.copyOf(eventos.subList(inicio, fim));
		int numeroRodada = rodadaAtual == null ? 0 : rodadaAtual.numero();
		int turnoDoJogador = turnosJogados.getOrDefault(jogadorId, 0);
		String id = "R" + numeroRodada + "-" + jogadorId + "-T" + turnoDoJogador;
		String eventoAtivoId = "";
		String eventoAtivoNome = "";
		String eventoAtivoTexto = "";
		String detalheResolvido = "";
		Carta eventoAtivo = rodadaAtual == null ? null : rodadaAtual.evento();
		if (eventoAtivo != null) {
			eventoAtivoId = eventoAtivo.id();
			eventoAtivoNome = eventoAtivo.detalhes().nome();
			eventoAtivoTexto = eventoAtivo.texto();
			detalheResolvido = estadoEventos.detalheUltimaResolucaoDoEvento(eventoAtivoId);
		}
		ListaJson mesa = ResumoEventosPublicos.montarMesa(periodo, eventoAtivoId, eventoAtivoNome,
				eventoAtivoTexto, detalheResolvido, nomesPublicos());
		ListaJson outros = ResumoEventosPublicos.agruparOutrosJogadores(periodo, jogadorId,
				this::nomeCapitao, this::nacaoCapitao, nomesPublicos());
		ObjetoJson retorno = retornoSobreviventeResumoPorJogador.remove(jogadorId);
		ObjetoJson navioPreservado = navioComUmaHistoriaResumoPorJogador.remove(jogadorId);
		ResumoInicioTurno resumo = new ResumoInicioTurno(id, numeroRodada, turnoDoJogador, mesa, outros,
				retorno, navioPreservado);
		marcoEventosPorJogador.put(jogadorId, fim);
		resumoTurnoPorJogador.put(jogadorId, resumo);
	}

	private ResumoEventosPublicos.Nomes nomesPublicos() {
		return new ResumoEventosPublicos.Nomes() {
			@Override
			public String porto(String id) {
				return nomePorto(id);
			}

			@Override
			public String zona(String id) {
				return nomeZona(id);
			}

			@Override
			public String npc(String id) {
				return nomeNpc(id);
			}

			@Override
			public String jogador(String id) {
				return nomeCapitao(id);
			}

			@Override
			public String carta(String id) {
				return nomeCarta(id);
			}

			@Override
			public Map<String, String> nomesJogadores() {
				Map<String, String> nomes = new LinkedHashMap<>();
				for (String jogador : jogadores) {
					nomes.put(jogador, nomeCapitao(jogador));
				}
				return nomes;
			}
		};
	}

	private String nomeNpc(String npcId) {
		if (npcId == null || npcId.isBlank()) {
			return "";
		}
		String id = npcId.trim().toUpperCase(Locale.ROOT);
		for (Npc ativo : estadoNpcs.todos()) {
			if (ativo.id().equalsIgnoreCase(id) && ativo.capitao() != null && !ativo.capitao().isBlank()) {
				return ativo.capitao();
			}
		}
		if (preparacao != null) {
			for (Carta carta : preparacao.catalogo().cartas()) {
				EntradaNpc entrada = carta.detalhes().evento().entradaNpc();
				if (entrada != null && id.equalsIgnoreCase(entrada.id())) {
					return entrada.capitao();
				}
			}
		}
		return id;
	}

	private String nomeCarta(String cartaId) {
		if (cartaId == null || cartaId.isBlank() || preparacao == null) {
			return "";
		}
		String id = cartaId.trim();
		for (Carta carta : preparacao.catalogo().cartas()) {
			if (carta.id().equalsIgnoreCase(id)) {
				if (carta.tipo() != TipoCarta.EVENTO && carta.tipo() != TipoCarta.MISSAO) {
					return "";
				}
				String nome = carta.detalhes().nome();
				if (nome != null && !nome.isBlank()) {
					return nome;
				}
				String texto = carta.texto() == null ? "" : carta.texto().trim();
				if (texto.startsWith("[placeholder]")) {
					texto = texto.substring("[placeholder]".length()).trim();
				}
				return texto;
			}
		}
		return "";
	}

	private String nomePorto(String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return "";
		}
		if (tabuleiro != null) {
			Porto porto = tabuleiro.porto(portoId.trim());
			if (porto != null && porto.nome() != null && !porto.nome().isBlank()) {
				return porto.nome();
			}
		}
		return portoId;
	}

	private String nomeZona(String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return "";
		}
		if (tabuleiro != null) {
			ZonaMaritima zona = tabuleiro.zona(zonaId.trim());
			if (zona != null && zona.nome() != null && !zona.nome().isBlank()) {
				return zona.nome();
			}
		}
		return zonaId;
	}

	private String nomeCapitao(String jogadorId) {
		if (preparacao != null) {
			Capitao capitao = preparacao.capitao(jogadorId);
			if (capitao != null && capitao.nome() != null && !capitao.nome().isBlank()) {
				return capitao.nome();
			}
		}
		return jogadorId;
	}

	private String nacaoCapitao(String jogadorId) {
		if (preparacao != null) {
			Capitao capitao = preparacao.capitao(jogadorId);
			if (capitao != null && capitao.nacionalidade() != null) {
				return capitao.nacionalidade().name();
			}
		}
		return "";
	}

	private ResultadoComando aplicarConfirmarResumo(String jogadorId, long sequencia, ObjetoJson comando) {
		ResumoInicioTurno resumo = resumoTurnoPorJogador.get(jogadorId);
		if (resumo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Não há resumo de início de turno para " + jogadorId);
		}
		if (turnoAtual != null && !turnoAtual.jogadorId().equals(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Não é o turno de " + jogadorId + " (jogador ativo: " + turnoAtual.jogadorId() + ")");
		}
		String resumoId = comando.getString("resumoId").map(String::trim).orElse("");
		if (!resumoId.isBlank() && !resumo.id().equals(resumoId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Resumo informado não corresponde ao resumo pendente: " + resumoId);
		}
		if (!resumo.lido()) {
			resumo.marcarLido();
		}
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", ACAO_CONFIRMAR_RESUMO)
				.put("resumoId", resumo.id())
				.put("lido", true)
				.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("jogadorAtivo", turnoAtual == null ? "" : turnoAtual.jogadorId())
				.put("acoesRestantes", BigDecimal.valueOf(turnoAtual == null ? 0 : turnoAtual.acoesRestantes()))
				.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		versao++;
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	private boolean relatorioBatalhaPendentePara(String jogadorId) {
		return jogadorId != null && relatoriosBatalhaPendentes.containsKey(jogadorId);
	}

	private void registrarRelatorioBatalhaPendente(String jogadorId, String tipo) {
		if (jogadorId == null || jogadorId.isBlank()) {
			return;
		}
		relatoriosBatalhaPendentes.put(jogadorId, tipo);
		versao++;
	}

	private ResultadoComando aplicarConfirmarRelatorioBatalha(String jogadorId, long sequencia) {
		if (turnoAtual != null && !turnoAtual.jogadorId().equals(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Não é o turno de " + jogadorId);
		}
		String tipo = relatoriosBatalhaPendentes.remove(jogadorId);
		if (tipo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Não há relatório de batalha pendente para " + jogadorId);
		}
		if ("MERCANTE".equals(tipo)) {
			relatoriosAtaqueMercante.remove(jogadorId);
		}
		Runnable continuacao = aoTerminarCombate;
		if ("NAVAL".equals(tipo) && continuacao != null
				&& (combateNaval() == null || combateNaval().encerrado())) {
			aoTerminarCombate = null;
			continuacao.run();
		} else {
			avancarTurnoSeSemAcoes();
		}
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", ACAO_CONFIRMAR_RELATORIO_BATALHA)
				.put("tipo", tipo)
				.put("confirmado", true)
				.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("jogadorAtivo", turnoAtual == null ? "" : turnoAtual.jogadorId())
				.put("acoesRestantes", BigDecimal.valueOf(turnoAtual == null ? 0 : turnoAtual.acoesRestantes()))
				.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		versao++;
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	private ResultadoComando aplicarConfirmarFeedback(String jogadorId, long sequencia, ObjetoJson comando) {
		FeedbackEvento feedback = feedbackEventoPendente;
		if (feedback == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Não há feedback de evento pendente para confirmar");
		}
		if (!feedback.visivelPara(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Feedback pendente não pertence ao jogador " + jogadorId);
		}
		String feedbackId = comando.getString("feedbackId").map(String::trim).orElse("");
		if (!feedbackId.isBlank() && !feedback.id().equals(feedbackId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Feedback informado não corresponde ao feedback pendente: " + feedbackId);
		}
		FeedbackEvento atualizado = feedback.confirmar(jogadorId);
		feedbackEventoPendente = atualizado;
		boolean todosConfirmaram = atualizado.todosConfirmaram(jogadores);
		String proximoFeedbackId = "";
		if (todosConfirmaram) {
			if (!feedbackEventoFila.isEmpty()) {
				FeedbackEvento proximo = feedbackEventoFila.remove(0);
				feedbackEventoPendente = proximo;
				proximoFeedbackId = proximo.id();
			} else {
				feedbackEventoPendente = null;
				if (turnoPendenteAvanco) {
					turnoPendenteAvanco = false;
					avancarTurnoAposEncerramento();
				}
			}
		}
		ObjetoJson.Builder resultadoBuilder = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", ACAO_CONFIRMAR_FEEDBACK)
				.put("feedbackId", feedback.id())
				.put("confirmado", true)
				.put("todosConfirmaram", todosConfirmaram)
				.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("jogadorAtivo", turnoAtual == null ? "" : turnoAtual.jogadorId())
				.put("acoesRestantes", BigDecimal.valueOf(turnoAtual == null ? 0 : turnoAtual.acoesRestantes()));
		if (!proximoFeedbackId.isBlank()) {
			resultadoBuilder.put("proximoFeedbackId", proximoFeedbackId);
		}
		ObjetoJson resultado = resultadoBuilder.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		versao++;
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	/**
	 * Feedback de evento pendente para o jogador (nulo quando não há, quando
	 * ele não é o destinatário ou quando já confirmou).
	 */
	public synchronized FeedbackEvento feedbackPendentePara(String jogadorId) {
		if (feedbackEventoPendente == null || !feedbackEventoPendente.visivelPara(jogadorId)
				|| feedbackEventoPendente.confirmadoPor(jogadorId)) {
			return null;
		}
		return feedbackEventoPendente;
	}

	/** Feedback de evento atualmente pendente (qualquer confirmação), ou nulo. */
	public synchronized FeedbackEvento feedbackEventoPendente() {
		return feedbackEventoPendente;
	}

	private ResultadoComando aplicarEscolhaEvento(String jogadorId, long sequencia, ObjetoJson comando) {
		return new ResultadoComando(true, false, sequencia,
				harnessModoTeste.escolherEvento(jogadorId, sequencia, comando));
	}

	private ResultadoComando aplicarAdicionarRecursoTeste(String jogadorId, long sequencia, ObjetoJson comando) {
		return new ResultadoComando(true, false, sequencia,
				harnessModoTeste.adicionarRecurso(jogadorId, sequencia, comando));
	}

	private ResultadoComando aplicarAdicionarCartaTeste(String jogadorId, long sequencia, ObjetoJson comando) {
		return new ResultadoComando(true, false, sequencia,
				harnessModoTeste.adicionarCarta(jogadorId, sequencia, comando));
	}

	private String adicionarCartaMissaoTeste(String jogadorId, Carta carta) {
		preparacao.retirarCarta(TipoCarta.MISSAO, carta.id());
		sincronizarMissoes();
		Missao ativa = missaoAtivaDoJogador(jogadorId);
		if (ativa != null && !ativa.id().equals(carta.id())) {
			ativa.descartar();
			encerrarMissaoAtiva(jogadorId, ativa, false);
			limparEstadoMissao(jogadorId, ativa.id());
		}
		Missao missao = localizarMissao(carta.id());
		if (missao == null) {
			missao = new Missao(carta);
			missao.reivindicar(jogadorId);
			missoesAtivas.adicionar(missao);
		} else if (missao.reivindicadaPor(jogadorId)) {
			// já está na mão do jogador
		} else if (missao.disponivel()) {
			missao.reivindicar(jogadorId);
		} else {
			missoesAtivas.remover(missao);
			missao = new Missao(carta);
			missao.reivindicar(jogadorId);
			missoesAtivas.adicionar(missao);
		}
		int prazo = missao.parametroInteiro("prazo-acoes", 0);
		if (prazo > 0) {
			definirPrazoMissao(jogadorId, missao.id(), prazo);
		}
		sincronizarMissoes();
		return "Missão adicionada ao inventário de " + jogadorId + " (modo teste): " + missao.id();
	}

	private String adicionarCartaGloriaTeste(String jogadorId, Carta carta) {
		Carta origem = preparacao.retirarCarta(TipoCarta.GLORIA, carta.id())
				.or(() -> preparacao.removerCartaGloriaDoDescarte(carta.id()))
				.orElse(carta);
		preparacao.adicionarCartaGloria(jogadorId, origem);
		oferecerGloriaPosBatalha(jogadorId, EfeitoPosBatalha.Momento.AO_RECEBER_CARTA, origem);
		return "Carta de glória adicionada ao inventário de " + jogadorId + " (modo teste): " + origem.id();
	}

	private String adicionarCartaRumorTeste(String jogadorId, Carta carta) {
		Carta origem = preparacao.retirarCarta(TipoCarta.RUMOR, carta.id()).orElse(carta);
		adicionarRumorSecreto(jogadorId, new Rumor(origem));
		return "Rumor adicionado ao inventário de " + jogadorId + " (modo teste): " + origem.id();
	}

	private void encerrarTurnoSeJogadorMorto() {
		if (encerrandoPorMorte || encerrada || turnoAtual == null) {
			return;
		}
		String ativo = turnoAtual.jogadorId();
		if (!capitaesMortos.contains(ativo)
				&& !efeitosPersistentes.possuiRetornoPortoOrigem(ativo)) {
			return;
		}
		encerrandoPorMorte = true;
		try {
			encerrarTurnoAtual();
		} finally {
			encerrandoPorMorte = false;
		}
	}

	private static String textoObrigatorio(ObjetoJson objeto, String chave) {
		if (objeto == null) {
			return null;
		}
		return objeto.getString(chave).map(String::trim).filter(texto -> !texto.isEmpty()).orElse(null);
	}

	private ResultadoComando aplicarComandoDraft(String jogadorId, long sequencia, ObjetoJson comando) {
		if (preparacao == null || !preparacao.draftAtivo()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"Não existe Card Drafting ativo");
		}
		String capitaoId = textoObrigatorio(comando, "capitao");
		if (capitaoId == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"Informe o capitão escolhido da mão atual");
		}
		boolean aplicado;
		try {
			aplicado = preparacao.escolherCapitaoDraft(jogadorId, capitaoId);
		} catch (RegraJogoException e) {
			throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
		}
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)
				.put("aplicado", aplicado)
				.put("duplicado", !aplicado)
				.put("capitao", capitaoId)
				.put("draftAtivo", preparacao.draftAtivo())
				.put("rodadaDraft", BigDecimal.valueOf(preparacao.rodadaDraft()))
				.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		if (aplicado) {
			eventos.add(new Evento(sequencia, jogadorId, Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT,
					"Capitão escolhido no Card Drafting: " + capitaoId));
			versao++;
		}
		return new ResultadoComando(aplicado, !aplicado, sequencia, resultado);
	}

	private ResultadoComando aplicarComandoPreparacao(String jogadorId, long sequencia, String acao,
			ObjetoJson comando) {
		if (preparacao.draftAtivo()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"Conclua o Card Drafting antes de escolher capitão e embarcação");
		}
		String tipoTexto = comando.getString("navio")
				.or(() -> comando.getString("tipoNavio"))
				.map(String::trim)
				.orElse("");
		TipoNavio tipo;
		try {
			tipo = TipoNavio.valueOf(tipoTexto);
		} catch (IllegalArgumentException e) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"Escolha inicial inválida: informe ESCUNA ou CARAVELA");
		}
		String capitaoId = textoObrigatorio(comando, "capitao");
		Preparacao.ResultadoEscolha escolha;
		try {
			escolha = preparacao.escolherInicial(jogadorId, capitaoId, tipo);
		} catch (RegraJogoException e) {
			throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
		}
		ObjetoJson.Builder resultadoBuilder = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", acao)
				.put("navio", tipo.name())
				.put("aplicado", escolha.aplicado())
				.put("duplicado", escolha.duplicado())
				.put("revelada", preparacao.revelada());
		Capitao capitaoEscolhido = preparacao.capitao(jogadorId);
		if (capitaoEscolhido != null) {
			resultadoBuilder.put("capitao", capitaoEscolhido.id());
		}
		ObjetoJson resultado = resultadoBuilder.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		if (escolha.duplicado()) {
			return new ResultadoComando(false, true, sequencia, resultado);
		}
		eventos.add(new Evento(sequencia, jogadorId, acao));
		versao++;
		if (escolha.revelou()) {
			versao++;
		}
		sincronizarAndamentoComPreparacao();
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	private ResultadoComando aplicarEscolhaSucessor(String jogadorId, long sequencia, ObjetoJson comando) {
		SucessaoPendente pendente = sucessoesPendentes.get(jogadorId);
		if (preparacao == null || preparacao.modo() != ModoCapitaes.LOTE_ESCOLHA
				|| pendente == null || !pendente.escolhaPendente()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.SUCESSAO_INVALIDA,
					"Não há escolha de sucessor pendente para " + jogadorId);
		}
		String capitaoId = textoObrigatorio(comando, "capitao");
		if (capitaoId == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.SUCESSAO_INVALIDA,
					"Informe o capitão do seu lote para a sucessão");
		}
		String navioTexto = textoObrigatorio(comando, "navio");
		if (navioTexto == null) {
			navioTexto = textoObrigatorio(comando, "tipoNavio");
		}
		TipoNavio tipo = null;
		try {
			tipo = TipoNavio.valueOf(navioTexto == null ? "" : navioTexto);
		} catch (IllegalArgumentException e) {
			tipo = null;
		}
		if (tipo == null || !tipo.escolhaInicial()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.SUCESSAO_INVALIDA,
					"Navio de sucessão deve ser escuna ou caravela");
		}
		Capitao escolhido;
		try {
			escolhido = preparacao.escolherCapitaoSucessor(jogadorId, capitaoId)
					.orElseThrow(() -> new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
							"Capitão indisponível no lote de " + jogadorId));
		} catch (RegraJogoException e) {
			throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
		}
		pendente.capitao = escolhido;
		pendente.navioEscolhido = tipo;
		DecisaoPendente decisaoAtual = decisaoPendenteAtual();
		boolean turnoAguardando = decisaoAtual != null
				&& ID_DECISAO_SUCESSAO_LOTE.equals(decisaoAtual.id())
				&& jogadorId.equals(decisaoAtual.jogadorId());
		if (turnoAguardando) {
			decisaoEmAberto = null;
		}
		String detalhe = "Sucessão: " + escolhido.id() + " escolhido por " + jogadorId
				+ " (" + tipo.name() + ")";
		eventos.add(new Evento(sequencia, jogadorId, ACAO_ESCOLHER_SUCESSOR, detalhe));
		versao++;
		if (turnoAguardando) {
			iniciarTurno(jogadorId);
		}
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", ACAO_ESCOLHER_SUCESSOR)
				.put("aplicado", true)
				.put("capitao", escolhido.id())
				.put("navio", tipo.name())
				.put("detalhe", detalhe)
				.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("jogadorAtivo", turnoAtual == null ? "" : turnoAtual.jogadorId())
				.put("acoesRestantes", BigDecimal.valueOf(turnoAtual == null ? 0 : turnoAtual.acoesRestantes()))
				.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		versao++;
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	private DecisaoPendente decisaoPendenteAtual() {
		return decisaoEmAberto == null ? null : decisaoEmAberto.decisao();
	}

	/**
	 * Abre (ou reafirma) uma decisão pendente sem continuação associada, usada
	 * por integrações e testes. Não substitui uma decisão de id diferente.
	 *
	 * @param idDecisao identificação da decisão
	 * @param jogadorId dono da decisão
	 * @param descricao texto público da decisão
	 * @param opcoes opções aceitas (nula vira lista vazia)
	 * @throws RegraJogoException se já houver decisão pendente com outro id
	 */
	public synchronized void definirDecisaoPendente(String idDecisao, String jogadorId, String descricao,
			List<String> opcoes) {
		validarJogador(jogadorId);
		if (idDecisao == null || idDecisao.isBlank() || descricao == null || descricao.isBlank()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Decisão pendente exige identificação e descrição");
		}
		DecisaoPendente decisaoAtual = decisaoPendenteAtual();
		if (decisaoAtual != null && !decisaoAtual.id().equals(idDecisao)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Já existe decisão pendente " + decisaoAtual.id());
		}
		decisaoEmAberto = SolicitacaoDecisao.semContinuacao(
				new DecisaoPendente(idDecisao, jogadorId, descricao, opcoes == null ? List.of() : opcoes));
		versao++;
	}

	/**
	 * Adapta uma {@link JanelaSuspensao} devolvida por {@link GanchosPartida}
	 * para uma decisão tipada. É o único ponto do agregado que aceita
	 * continuação/validação legada por callback: {@code GanchosPartida} é o
	 * contrato externo de extensão ainda baseado em janelas, e nenhum fluxo
	 * interno usa este adaptador (fluxos internos usam
	 * {@link #abrirDecisaoTipada}).
	 */
	private void abrirSuspensaoDeGancho(JanelaSuspensao janela, AposResolver aposResolver) {
		Objects.requireNonNull(janela, "janela de suspensão é obrigatória");
		validarJogador(janela.jogadorId());
		if (decisaoEmAberto != null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Já existe decisão pendente " + decisaoEmAberto.decisao().id());
		}
		decisaoEmAberto = new SolicitacaoDecisao(janela.decisaoPendente(),
				new ContinuacaoDecisao.Legada(janela.continuacao()),
				ValidadorDecisao.legado(janela.validador()), aposResolver);
		versao++;
	}

	private void abrirDecisaoTipada(String idDecisao, String jogadorId, String descricao, List<String> opcoes,
			ContinuacaoDecisao continuacao, AposResolver aposResolver) {
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(), continuacao,
				ValidadorDecisao.NENHUM, aposResolver);
	}

	private void abrirDecisaoTipada(String idDecisao, String jogadorId, String descricao, List<String> opcoes,
			List<Integer> dadosSelecionaveis, ContinuacaoDecisao continuacao, ValidadorDecisao validador,
			AposResolver aposResolver) {
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, dadosSelecionaveis, continuacao, validador,
				aposResolver, Map.of());
	}

	private void abrirDecisaoTipada(String idDecisao, String jogadorId, String descricao, List<String> opcoes,
			List<Integer> dadosSelecionaveis, ContinuacaoDecisao continuacao, ValidadorDecisao validador,
			AposResolver aposResolver, Map<String, String> opcoesIndisponiveis) {
		if (idDecisao == null || idDecisao.isBlank()) {
			throw new IllegalArgumentException("id da janela de suspensão é obrigatório");
		}
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador da janela de suspensão é obrigatório");
		}
		if (descricao == null || descricao.isBlank()) {
			throw new IllegalArgumentException("descrição da janela de suspensão é obrigatória");
		}
		LinkedHashSet<Integer> dados = new LinkedHashSet<>();
		if (dadosSelecionaveis != null) {
			for (Integer indice : dadosSelecionaveis) {
				if (indice == null || indice < 0) {
					throw new IllegalArgumentException("Índice de dado inválido na janela: " + indice);
				}
				dados.add(indice);
			}
		}
		String id = idDecisao.trim();
		String dono = jogadorId.trim();
		String descricaoFinal = descricao.trim();
		List<String> opcoesFinal = opcoes == null ? List.of() : List.copyOf(opcoes);
		validarJogador(dono);
		if (decisaoEmAberto != null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Já existe decisão pendente " + decisaoEmAberto.decisao().id());
		}
		decisaoEmAberto = new SolicitacaoDecisao(
				new DecisaoPendente(id, dono, descricaoFinal, opcoesFinal, List.copyOf(dados),
						opcoesIndisponiveis),
				continuacao, validador, aposResolver);
		versao++;
	}

	private void executarContinuacao(ContinuacaoDecisao continuacao, String opcao, List<Integer> dados) {
		if (continuacao == null) {
			return;
		}
		switch (continuacao) {
			case ContinuacaoDecisao.Nenhuma ignored -> {
			}
			case ContinuacaoDecisao.Legada legada -> legada.callback().accept(opcao, dados);
			case ContinuacaoDecisao.ContinuacaoEfeitoRumor escolha -> executarEscolhaEfeitoRumor(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoEfeitoGloria escolha -> executarEscolhaEfeitoGloria(escolha,
					opcao, dados);
			case ContinuacaoDecisao.ContinuacaoGloriaReativa escolha -> executarGloriaReativa(escolha, opcao,
					dados);
			case ContinuacaoDecisao.ContinuacaoRastrearPirataHabilidade escolha ->
				executarRastrearPirataHabilidade(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoDonaldoCarga escolha -> executarDonaldoCarga(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaRecolha escolha -> executarGloriaRecolha(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoDescarteGloria escolha ->
				executarDescarteGloria(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMissaoEscolha escolha -> executarMissaoEscolha(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoSaidaPortoMissao escolha ->
				executarSaidaPortoMissao(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMissaoConcluirVenda escolha ->
				executarMissaoConcluirVenda(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMissaoAdversarioCombateTripulacao escolha ->
				executarMissaoAdversarioCombateTripulacao(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMissaoCombateTripulacaoInterromper escolha ->
				executarMissaoCombateTripulacaoInterromper(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoRumorHabilidade escolha ->
				executarRumorHabilidade(escolha, opcao, dados);
			case ContinuacaoDecisao.ContinuacaoRumorEscolhaUnico escolha ->
				executarRumorEscolhaUnico(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoRumorEscolhaMultiplo escolha ->
				executarRumorEscolhaMultiplo(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoEspecialistaPagamento escolha ->
				executarEspecialistaPagamento(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoNpcEspanhol escolha -> executarNpcEspanhol(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoNpcEspanholMovimento escolha ->
				executarNpcEspanholMovimento(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteNacionalidade escolha ->
				executarMercanteNacionalidade(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteAtaque escolha ->
				executarMercanteAtaque(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteGloriaNavegacao escolha ->
				executarMercanteGloriaNavegacao(escolha, opcao, dados);
			case ContinuacaoDecisao.ContinuacaoMercanteArma escolha ->
				executarMercanteArma(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteCarga escolha ->
				executarMercanteCarga(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteGloriaIcones escolha ->
				executarMercanteGloriaIcones(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteMitigacaoGloria escolha ->
				executarMercanteMitigacaoGloria(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteMitigacaoImpactoEspecialista escolha ->
				executarMercanteMitigacaoImpactoEspecialista(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteManterCarga escolha ->
				executarMercanteManterCarga(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateInicioGloria escolha ->
				executarCombateInicioGloria(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateEscolta escolha ->
				executarCombateEscolta(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateNavioMissao escolha ->
				executarCombateNavioMissao(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateDeclaracao escolha ->
				executarCombateDeclaracao(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombatePuas escolha -> executarCombatePuas(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateGloriaNavegacao escolha ->
				executarCombateGloriaNavegacao(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateGloriaDados escolha ->
				executarCombateGloriaDados(escolha, opcao, dados);
			case ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloria escolha ->
				executarCombateTripulacaoGloria(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloriaDados escolha ->
				executarCombateTripulacaoGloriaDados(escolha, opcao, dados);
			case ContinuacaoDecisao.ContinuacaoCombateEspecialistaNavegacao escolha ->
				executarCombateEspecialistaNavegacao(escolha, opcao, dados);
			case ContinuacaoDecisao.ContinuacaoCombateGanchos escolha ->
				executarCombateGanchos(escolha, opcao, dados);
			case ContinuacaoDecisao.ContinuacaoCombateEvitarImpacto escolha ->
				executarCombateEvitarImpacto(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateArmaEspecial escolha ->
				executarCombateArmaEspecial(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateLocalImpacto escolha ->
				executarCombateLocalImpacto(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateRepeticaoLocalImpacto escolha ->
				executarCombateRepeticaoLocalImpacto(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateCascoReforcado escolha ->
				executarCombateCascoReforcado(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateHabilidadeMudarLocal escolha ->
				executarCombateHabilidadeMudarLocal(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateReacaoImpacto escolha ->
				executarCombateReacaoImpacto(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateRecargaRapida escolha ->
				executarCombateRecargaRapida(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateMitigacaoImpactoEspecialista escolha ->
				executarCombateMitigacaoImpactoEspecialista(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateEvitarAbordagem escolha ->
				executarCombateEvitarAbordagem(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoCombateAjusteSucessosNavegacao escolha ->
				executarCombateAjusteSucessosNavegacao(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReparo escolha ->
				executarGloriaReparo(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaInterrogar escolha ->
				executarGloriaInterrogar(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaInterrogarEscolha escolha ->
				executarGloriaInterrogarEscolha(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaEscolhaNpc escolha ->
				executarGloriaEscolhaNpc(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaVitimaInfluencia escolha ->
				executarGloriaVitimaInfluencia(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoRastreio escolha ->
				executarGloriaReacaoRastreio(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoEspecialistaReacaoRastreio escolha ->
				executarEspecialistaReacaoRastreio(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoRumorPorto escolha ->
				executarGloriaReacaoRumorPorto(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoInvestigarRumor escolha ->
				executarGloriaReacaoInvestigarRumor(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoRecrutamento escolha ->
				executarGloriaReacaoRecrutamento(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoEspecialista escolha ->
				executarGloriaReacaoEspecialista(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoReivindicar escolha ->
				executarGloriaReacaoMissaoReivindicar(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoConcluir escolha ->
				executarGloriaReacaoMissaoConcluir(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoMissaoSequencia escolha ->
				executarGloriaReacaoMissaoSequencia(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoVendaDonaldo escolha ->
				executarGloriaReacaoVendaDonaldo(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoMovimento escolha ->
				executarGloriaReacaoMovimento(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoAcaoPorto escolha ->
				executarGloriaReacaoAcaoPorto(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaReacaoAcaoPortoEscolha escolha ->
				executarGloriaReacaoAcaoPortoEscolha(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaFugaRastreio escolha ->
				executarGloriaFugaRastreio(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaFugaNpc escolha ->
				executarGloriaFugaNpc(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaSubornoNpc escolha ->
				executarGloriaSubornoNpc(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaSubornoRastreio escolha ->
				executarGloriaSubornoRastreio(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaEleFoiPorAliNpc escolha ->
				executarGloriaEleFoiPorAliNpc(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaEleFoiPorAliRastreio escolha ->
				executarGloriaEleFoiPorAliRastreio(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoMercanteFugaGloria escolha ->
				executarMercanteFugaGloria(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoRetornoSobrevivente escolha ->
				executarRetornoSobrevivente(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaNavioHistoria escolha ->
				executarGloriaNavioHistoria(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaContrabandoVenda escolha ->
				executarGloriaContrabandoVenda(escolha, opcao);
			case ContinuacaoDecisao.ContinuacaoGloriaMotim escolha ->
				executarGloriaMotim(escolha, opcao);
		}
	}

	private void executarEscolhaEfeitoRumor(ContinuacaoDecisao.ContinuacaoEfeitoRumor escolha, String opcao) {
		RegistroEfeitos.PADRAO.rumor().obter(escolha.codigoEfeito())
				.ifPresent(efeito -> {
					String detalhe = efeito.aplicarEscolha(new ContextoEfeitoPartida(this),
							escolha.jogadorId(), escolha.rumor(), opcao, escolha.dados());
					atualizarResolucaoRumor(escolha.jogadorId(), escolha.rumor(), detalhe);
				});
	}

	private void executarEscolhaEfeitoGloria(ContinuacaoDecisao.ContinuacaoEfeitoGloria escolha, String opcao,
			List<Integer> dadosSelecionados) {
		aplicarEscolhaGloria(escolha.codigoEfeito(), escolha.jogadorId(), escolha.gloria(), opcao,
				escolha.dados().comDadosSelecionados(dadosSelecionados));
	}

	private void executarGloriaReativa(ContinuacaoDecisao.ContinuacaoGloriaReativa escolha, String opcao,
			List<Integer> dadosSelecionados) {
		aplicarEscolhaGloria(escolha.codigoEfeito(), escolha.jogadorId(), escolha.gloria(), opcao,
				escolha.dados().comDadosSelecionados(dadosSelecionados));
		registrarMensagemPrivada(escolha.jogadorId(), "Reação de glória (" + escolha.gatilho() + "): "
				+ escolha.gloria().detalhes().nome());
	}

	private void aplicarEscolhaGloria(String codigoEfeito, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		RegistroEfeitos.PADRAO.gloria().obter(codigoEfeito)
				.ifPresent(efeito -> {
					String detalhe = efeito.aplicarEscolha(new ContextoEfeitoPartida(this),
							jogadorId, gloria, opcao, dados);
					atualizarResolucaoGloria(jogadorId, gloria, detalhe);
				});
	}

	private void executarRastrearPirataHabilidade(ContinuacaoDecisao.ContinuacaoRastrearPirataHabilidade escolha,
			String opcao) {
		TestePericia testeFinal = escolha.testeOriginal();
		if (OPCAO_USAR_HABILIDADE.equals(opcao)) {
			List<Integer> indices = escolha.indicesSucessos();
			TestePericia repetido = repetirTesteComNovoId(ArmasEspeciais.repetirDados(testeFinal, indices, dado));
			testesPericia.add(repetido);
			testeFinal = repetido;
			String detalheHab = "Habilidade do capitão "
					+ HabilidadeCapitao.REPETIR_SUCESSOS_RASTREAR_PIRATAS + ": pirata " + escolha.npcId()
					+ " repetiu os dados bem-sucedidos do teste de Rastrear (" + indices.size() + "/"
					+ escolha.testeOriginal().quantidadeDados() + "; " + repetido.sucessos() + " sucesso(s))";
			registrarEventoPublico(escolha.jogadorId(), "HABILIDADE_CAPITAO", detalheHab);
			registrarMensagemPrivada(escolha.jogadorId(), detalheHab);
		}
		List<Npc> encontraram = new ArrayList<>(escolha.encontraram());
		Npc npc = npcPorId(escolha.npcId()).orElse(null);
		EncontroRastreioNpc encontro = npc == null ? null
				: capacidadeNpc(npc, EncontroRastreioNpc.class).orElse(null);
		if (encontro != null && processarSucessoRastreioNpc(escolha.jogadorRastreadoId(), escolha.contexto(), npc,
				encontro, testeFinal, valorRastreioNpc(npc.id(), escolha.jogadorRastreadoId()))) {
			encontraram.add(npc);
		}
		processarRastreioNpcs(escolha.jogadorRastreadoId(), escolha.contexto(), escolha.candidatos(),
				escolha.proximoIndice(), encontraram);
	}

	private static AlvoRastreio alvoRastreioDe(String tipo, String identificador) {
		if (tipo == null || tipo.isBlank()) {
			return null;
		}
		return new AlvoRastreio(TipoAlvoRastreio.valueOf(tipo), identificador);
	}

	private void executarDonaldoCarga(ContinuacaoDecisao.ContinuacaoDonaldoCarga escolha, String opcao) {
		perderCargaDonaldo(escolha.jogadorId(), escolha.rumorId(), opcao);
	}

	private void executarGloriaRecolha(ContinuacaoDecisao.ContinuacaoGloriaRecolha escolha, String opcao) {
		if (OPCAO_NAO_USAR.equals(opcao)) {
			for (Carta carta : escolha.cartas()) {
				estadoRumores.removerCartaGloriaParaRecolher(escolha.jogadorId(), carta);
			}
			registrarMensagemPrivada(escolha.jogadorId(), "Habilidade do capitão "
					+ HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS
					+ ": recolha recusada; cartas descartadas permanecem no descarte");
			return;
		}
		Carta escolhida = escolha.cartas().stream().filter(carta -> carta.id().equals(opcao))
				.findFirst().orElse(null);
		if (escolhida != null) {
			coletarCartaGloriaDescartada(escolha.jogadorId(), escolhida);
		}
		if (decisaoEmAberto == null) {
			processarRecolhaGloriaDescartada(escolha.jogadorId());
		}
	}

	private void executarDescarteGloria(ContinuacaoDecisao.ContinuacaoDescarteGloria escolha, String opcao) {
		preparacao.removerCartaGloria(escolha.jogadorId(), opcao).ifPresent(carta -> {
			descartarCartaGloria(escolha.jogadorId(), carta);
			registrarMensagemPrivada(escolha.jogadorId(),
					"Carta de glória descartada pelo limite de mão: " + carta.id());
		});
	}

	private void executarMissaoEscolha(ContinuacaoDecisao.ContinuacaoMissaoEscolha escolha, String opcao) {
		Missao missaoAtual = localizarMissao(escolha.missaoAtualId());
		Missao novaMissao = localizarMissao(escolha.novaMissaoId());
		if (opcao.equals(escolha.novaMissaoId())) {
			missaoAtual.descartar();
			encerrarMissaoAtiva(escolha.jogadorId(), missaoAtual, false);
			atribuirMissaoEExporNova(escolha.jogadorId(), novaMissao);
			registrarEventoPublico(escolha.jogadorId(), "MISSAO",
					"Missão " + novaMissao.id() + " reivindicada (anterior descartada)");
			EfeitoMissao estrategia = registroMissao(novaMissao);
			combaterNaReivindicacaoMissao(escolha.jogadorId(), novaMissao, estrategia,
					estrategia == null ? null : new ContextoEfeitoPartida(this));
		} else {
			registrarEventoPublico(escolha.jogadorId(), "MISSAO",
					"Missão " + novaMissao.id() + " permanece disponível");
		}
	}

	private void executarMissaoAdversarioCombateTripulacao(
			ContinuacaoDecisao.ContinuacaoMissaoAdversarioCombateTripulacao escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		Missao missao = localizarMissao(escolha.missaoId());
		if (missao == null || !missao.reivindicadaPor(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Missão do almirante não está mais ativa para " + jogadorId + ": " + escolha.missaoId());
		}
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		EfeitoMissao.AdversarioCombateTripulacao adversario = escolha.adversarios().stream()
				.filter(candidato -> EfeitoMissao.opcaoAdversarioCombateTripulacao(candidato)
						.equals(opcaoNormalizada))
				.findFirst().orElse(null);
		if (adversario == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Almirante inválido para " + nomeMissaoTexto(missao) + ": " + opcaoNormalizada);
		}
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia == null) {
			throw new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Missão " + missao.id() + " sem estratégia de efeito: " + missao.detalhes().efeito().codigo());
		}
		Tripulacao combate = iniciarCombateTripulacaoMissao(jogadorId, adversario);
		extraResultadoDecisao = montarExtraMissaoCombateTripulacao(jogadorId, missao, estrategia, adversario,
				combate, false, combate == null ? 0 : combate.numeroRodada(), "combate até o fim");
	}

	private Tripulacao iniciarCombateTripulacaoMissao(String jogadorId,
			EfeitoMissao.AdversarioCombateTripulacao adversario) {
		adversarioCombateMissaoAtual = adversario;
		ultimaDecisaoCombateMissao = "";
		combateTripulacaoMissaoInterrompido = false;
		try {
			return iniciarCombateTripulacao(jogadorId, adversario.id(), adversario.tripulacao(),
					adversario.lideranca());
		} catch (RuntimeException e) {
			limparEstadoCombateMissaoTripulacao();
			throw e;
		}
	}

	private void executarMissaoCombateTripulacaoInterromper(
			ContinuacaoDecisao.ContinuacaoMissaoCombateTripulacaoInterromper escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (!EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO.equals(opcaoNormalizada)
				&& !EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO.equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para o combate de tripulação da missão: " + opcaoNormalizada);
		}
		Missao missao = localizarMissao(escolha.missaoId());
		EfeitoMissao estrategia = missao == null ? null : registroMissao(missao);
		EfeitoMissao.AdversarioCombateTripulacao adversario = escolha.adversario();
		if (EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO.equals(opcaoNormalizada)) {
			ultimaDecisaoCombateMissao = "continuar";
			continuarCombateTripulacao();
			Tripulacao atual = estadoCombateTripulacao.atual();
			extraResultadoDecisao = montarExtraMissaoCombateTripulacao(jogadorId, missao, estrategia,
					adversario, atual, false, escolha.rodada(), "continuar");
			return;
		}
		ultimaDecisaoCombateMissao = "interromper";
		Tripulacao tripulacao = estadoCombateTripulacao.atual();
		int rodadas = tripulacao == null ? escolha.rodada() : tripulacao.numeroRodada();
		interromperCombateTripulacaoMissao(jogadorId, missao, estrategia, adversario);
		extraResultadoDecisao = montarExtraMissaoCombateTripulacao(jogadorId, missao, estrategia,
				adversario, tripulacao, true, rodadas, "interromper/fugir");
	}

	private void interromperCombateTripulacaoMissao(String jogadorId, Missao missao, EfeitoMissao estrategia,
			EfeitoMissao.AdversarioCombateTripulacao adversario) {
		Tripulacao tripulacao = estadoCombateTripulacao.atual();
		if (tripulacao == null) {
			return;
		}
		int rodadas = tripulacao.numeroRodada();
		tripulacao.encerrar(Tripulacao.Desfecho.SEM_VENCEDOR, null, null,
				"Combate interrompido após sobreviver a " + rodadas + " rodada(s)");
		maquinaCombateTripulacao.avancar();
		combateTripulacaoMissaoInterrompido = true;
		if (estrategia != null && missao != null) {
			estrategia.aoInterromperCombateTripulacao(new ContextoEfeitoPartida(this), jogadorId, missao,
					adversario, rodadas);
		}
		if (missao != null) {
			aplicarConclusaoMissao(missao, jogadorId, missao.detalhes().recompensaOuro());
		}
		concluirFluxoTripulacao(tripulacao, true);
		versao++;
	}

	private ObjetoJson montarExtraMissaoCombateTripulacao(String jogadorId, Missao missao,
			EfeitoMissao estrategia, EfeitoMissao.AdversarioCombateTripulacao adversario, Tripulacao combate,
			boolean interrompido, int rodadasOferta, String decisaoInformada) {
		int rodadas = combate == null ? rodadasOferta
				: Math.max(combate.numeroRodada(), rodadasOferta);
		boolean encerrado = combate == null || combate.encerrado();
		boolean vitoria = encerrado && !interrompido && jogadorId.equals(combate.vencedorId());
		boolean empate = encerrado && !interrompido && combate.vencedorId() == null;
		boolean derrota = encerrado && !interrompido && !vitoria && !empate;
		boolean missaoConcluida = missao != null && missao.status() == Missao.Status.CONCLUIDA;
		boolean missaoRemovida = missao != null && missao.status() != Missao.Status.REIVINDICADA;
		String nomeCarta = missao == null ? "Missão" : nomeMissaoTexto(missao);
		String adversarioDetalhe = adversario == null ? "adversário"
				: adversario.nome() + " (tripulação " + adversario.tripulacao() + ", Liderança "
						+ adversario.lideranca() + ")";
		String decisao = decisaoInformada == null || decisaoInformada.isBlank()
				? decisaoCombateMissaoTexto() : decisaoInformada.trim();
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", missao == null ? "" : missao.id())
				.put("adversarioNome", adversario == null ? "" : adversario.nome())
				.put("adversarioTripulacao",
						BigDecimal.valueOf(adversario == null ? 0 : adversario.tripulacao()))
				.put("adversarioLideranca",
						BigDecimal.valueOf(adversario == null ? 0 : adversario.lideranca()))
				.put("rodadasSobrevividas", BigDecimal.valueOf(rodadas))
				.put("decisao", decisao)
				.put("combateEncerrado", encerrado)
				.put("combateDesfecho", combate == null ? "" : combate.desfecho().name())
				.put("vitoria", vitoria)
				.put("empate", empate)
				.put("derrota", derrota)
				.put("capitaoMorto", capitaesMortos.contains(jogadorId))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (missao != null) {
			extra.put("missaoCarta", missao.paraJson());
		}
		if (!encerrado) {
			DecisaoPendente pendente = decisaoPendente();
			String texto = pendente == null ? nomeCarta + ": combate de tripulação em andamento"
					: pendente.descricao();
			extra.put("sucesso", false)
					.put("escolhaPendente", true)
					.put("combateEmAndamento", true)
					.put("missaoMantida", true)
					.put("missaoRemovidaDoTabuleiro", false)
					.put("desfechoCombateTexto", texto);
			return extra.build();
		}
		if (missaoConcluida) {
			int ouroRecebido = missao.detalhes().recompensaOuro();
			String desfecho;
			if (interrompido) {
				desfecho = nomeCarta + ": combate de tripulação contra " + adversarioDetalhe
						+ " interrompido após sobreviver a " + rodadas + " rodada(s); a pessoa foi resgatada e a missão concluída com +"
						+ ouroRecebido + " ouros";
			} else if (vitoria) {
				desfecho = nomeCarta + ": vitória no combate de tripulação contra " + adversarioDetalhe
						+ " após sobreviver a " + rodadas + " rodada(s); missão concluída com +"
						+ ouroRecebido + " ouros";
			} else {
				desfecho = nomeCarta + ": combate de tripulação contra " + adversarioDetalhe
						+ " terminou sem vencedor; a missão foi concluída com +" + ouroRecebido + " ouros";
			}
			extra.put("sucesso", true)
					.put("missaoConcluida", true)
					.put("missaoRemovidaDoTabuleiro", true)
					.put("missaoMantida", false)
					.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido))
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
					.put("desfechoCombateTexto", desfecho);
			if (estrategia != null) {
				estrategia.camposConclusaoMissao(extra, missao);
			}
			return extra.build();
		}
		if (empate) {
			extra.put("sucesso", false)
					.put("missaoMantida", true)
					.put("missaoRemovidaDoTabuleiro", false)
					.put("desfechoCombateTexto", nomeCarta + ": combate de tripulação contra "
							+ adversarioDetalhe + " empatou sem vencedor; a missão permanece ativa");
			return extra.build();
		}
		extra.put("sucesso", false)
				.put("missaoFalhada", missaoRemovida)
				.put("missaoRemovidaDoTabuleiro", missaoRemovida)
				.put("missaoMantida", !missaoRemovida)
				.put("desfechoCombateTexto", nomeCarta + ": derrota no combate de tripulação contra "
						+ adversarioDetalhe + "; o capitão morreu");
		return extra.build();
	}

	private String decisaoCombateMissaoTexto() {
		String decisao = ultimaDecisaoCombateMissao == null ? "" : ultimaDecisaoCombateMissao.trim();
		return decisao.isEmpty() ? "combate até o fim" : decisao;
	}

	private void limparEstadoCombateMissaoTripulacao() {
		adversarioCombateMissaoAtual = null;
		ultimaDecisaoCombateMissao = "";
		combateTripulacaoMissaoInterrompido = false;
	}

	private void executarRumorHabilidade(ContinuacaoDecisao.ContinuacaoRumorHabilidade escolha, String opcao,
			List<Integer> dados) {
		TestePericia testeOriginal = escolha.testeOriginal();
		TestePericia testeFinal = testeOriginal;
		if (OPCAO_USAR_HABILIDADE.equals(opcao) && dados != null && !dados.isEmpty()) {
			TestePericia repetido = repetirTesteComNovoId(
					ArmasEspeciais.repetirDados(testeOriginal, dados, dado));
			testesPericia.add(repetido);
			testeFinal = repetido;
			String detalhe = "Habilidade do capitão "
					+ HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA + ": dados de "
					+ Pericia.INFLUENCIA + " repetidos (" + dados.size() + "/"
					+ testeOriginal.quantidadeDados() + "; " + repetido.sucessos()
					+ " sucesso(s))";
			registrarEventoPublico(escolha.jogadorId(), "HABILIDADE_CAPITAO", detalhe);
			registrarMensagemPrivada(escolha.jogadorId(), detalhe);
		}
		finalizarObterRumorPortoComReacao(escolha.jogadorId(), escolha.abandonado(), escolha.visitaMarques(),
				escolha.muitasBruxas(), testeFinal, escolha.custo(), true);
	}

	private void executarRumorEscolhaUnico(ContinuacaoDecisao.ContinuacaoRumorEscolhaUnico escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Rumor atual = escolha.atual();
		Rumor novo = escolha.novo();
		if (opcao.equals(novo.id())) {
			preparacao.devolverCartaEmbaralhada(TipoCarta.RUMOR, atual.carta());
			removerRumorSecreto(jogadorId, atual.id());
			adicionarRumorSecreto(jogadorId, novo);
		} else {
			preparacao.devolverCartaEmbaralhada(TipoCarta.RUMOR, novo.carta());
		}
		List<Rumor> mantidos = rumoresSecretos(jogadorId);
		registrarMensagemPrivada(jogadorId,
				"Rumor mantido em segredo: " + (mantidos.isEmpty() ? "" : mantidos.get(0).id()));
	}

	private void executarRumorEscolhaMultiplo(ContinuacaoDecisao.ContinuacaoRumorEscolhaMultiplo escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Rumor novo = escolha.novo();
		Rumor removido = escolha.atuais().stream().filter(rumor -> rumor.id().equals(opcao))
				.findFirst().orElse(null);
		if (removido != null) {
			preparacao.devolverCartaEmbaralhada(TipoCarta.RUMOR, removido.carta());
			removerRumorSecreto(jogadorId, removido.id());
		}
		if (novo.id().equals(opcao)) {
			preparacao.devolverCartaEmbaralhada(TipoCarta.RUMOR, novo.carta());
		} else {
			adicionarRumorSecreto(jogadorId, novo);
		}
		List<String> mantidos = rumoresSecretos(jogadorId).stream().map(Rumor::id).toList();
		registrarMensagemPrivada(jogadorId,
				"Rumores mantidos em segredo: " + String.join(", ", mantidos));
	}

	private void executarEspecialistaPagamento(ContinuacaoDecisao.ContinuacaoEspecialistaPagamento escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Carta carta = escolha.carta();
		if (OPCAO_PAGAR_DOIS.equals(opcao)
				&& saldoDisponivelNoPorto(jogadorId) >= CUSTO_ESPECIALISTA_FALHA) {
			debitarOuroNoPorto(jogadorId, CUSTO_ESPECIALISTA_FALHA);
			contratarEspecialista(jogadorId, carta);
			registrarEventoPublico(jogadorId, "ESPECIALISTA",
					"Especialista " + carta.id() + " contratado por 2 ouros");
			registrarMensagemPrivada(jogadorId,
					"Especialista contratado por 2 ouros: " + carta.id());
		} else {
			registrarMensagemPrivada(jogadorId,
					"Contratação do especialista abandonada: " + carta.id());
		}
	}

	private void executarMercanteNacionalidade(ContinuacaoDecisao.ContinuacaoMercanteNacionalidade escolha,
			String opcao) {
		Nacao nacionalidade = Nacao.valueOf(opcao);
		tabuleiro.definirNacionalidadeMercadorNaTrilha(escolha.ficha().id(), nacionalidade);
		abrirDecisaoAtaqueMercante(escolha.jogadorId(), escolha.zonaId(), escolha.ficha(), nacionalidade,
				escolha.teste());
	}

	private void executarMercanteAtaque(ContinuacaoDecisao.ContinuacaoMercanteAtaque escolha, String opcao) {
		if (OPCAO_ATACAR_MERCANTE.equals(opcao)) {
			iniciarAtaqueMercante(escolha.jogadorId(), escolha.zonaId(), escolha.ficha(),
					escolha.nacionalidade());
		} else {
			relatoriosAtaqueMercante.remove(escolha.jogadorId());
			tabuleiro.devolverMercadorRevelado(escolha.zonaId(), escolha.ficha(), escolha.nacionalidade());
			String detalhe = "Mercador " + escolha.ficha().id() + " deixado partir em " + escolha.zonaId()
					+ "; ficha revelada permanece na zona";
			registrarEventoPublico(escolha.jogadorId(), "MERCANTE", detalhe);
			registrarMensagemPrivada(escolha.jogadorId(), detalhe);
		}
	}

	private void executarMercanteGloriaNavegacao(ContinuacaoDecisao.ContinuacaoMercanteGloriaNavegacao escolha,
			String opcao, List<Integer> dados) {
		AtaqueMercante ataque = ataqueMercantePorIdentidade(escolha.identidadeAtaque());
		if (ataque == null) {
			return;
		}
		if (OPCAO_ESPECIALISTA_NAVEGACAO.equals(opcao)) {
			if (ataque.especialistaNavegacaoUsado
					|| !possuiEspecialistaRerrolarNavegacao(ataque.jogadorId,
							ContextoUso.ATAQUE_MERCANTE)) {
				continuarConversaoArmasAtaqueMercante(ataque);
				return;
			}
			List<Integer> escolhidos = dados.isEmpty() ? escolha.indices() : dados;
			TestePericia repetido = repetirTesteComNovoId(
					ArmasEspeciais.repetirDados(ataque.teste, escolhidos, dado));
			ataque.teste = repetido;
			testesPericia.add(repetido);
			ataque.sucessosRestantes = repetido.sucessos();
			ataque.falhasRestantes = Math.max(0, repetido.quantidadeDados() - repetido.sucessos());
			ataque.especialistaNavegacaoUsado = true;
			String detalhe = "Mestre em velejar: dados de Navegação repetidos no ataque mercante ("
					+ escolhidos.size() + "/" + ataque.teste.quantidadeDados() + "; "
					+ repetido.sucessos() + " sucesso(s))";
			registrarEventoPublico(ataque.jogadorId, "ESPECIALISTA", detalhe);
			registrarMensagemPrivada(ataque.jogadorId, detalhe);
			abrirJanelaGloriaNavegacaoMercante(ataque);
			return;
		}
		if (!OPCAO_NAO_USAR.equals(opcao)) {
			Carta carta = preparacao.removerCartaGloria(ataque.jogadorId, opcao).orElseThrow(
					() -> ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
							"Carta de glória não pertence ao jogador: " + opcao)
							.comContexto("carta", opcao)
							.paraRegraJogoException());
			List<Integer> escolhidos = dados.isEmpty() ? escolha.indices() : dados;
			TestePericia repetido = repetirTesteComNovoId(
					ArmasEspeciais.repetirDados(ataque.teste, escolhidos, dado));
			ataque.teste = repetido;
			testesPericia.add(repetido);
			ataque.sucessosRestantes = repetido.sucessos();
			ataque.falhasRestantes = Math.max(0, repetido.quantidadeDados() - repetido.sucessos());
			registrarRerrolagemGloria(ataque.jogadorId, carta, repetido, escolhidos);
			abrirJanelaGloriaNavegacaoMercante(ataque);
		} else {
			continuarConversaoArmasAtaqueMercante(ataque);
		}
	}

	private void executarMercanteArma(ContinuacaoDecisao.ContinuacaoMercanteArma escolha, String opcao) {
		AtaqueMercante ataque = ataqueMercantePorIdentidade(escolha.identidadeAtaque());
		if (ataque == null) {
			return;
		}
		if (OPCAO_PARAR.equals(opcao)) {
			iniciarGastoSucessosAtaqueMercante(ataque);
			return;
		}
		List<String> atuais = new ArrayList<>(armasDe(ataque.jogadorId));
		if (atuais.remove(opcao)) {
			definirArmas(ataque.jogadorId, atuais);
			ataque.armasUtilizadas.add(opcao);
			ataque.falhasRestantes--;
			ataque.sucessosRestantes++;
			registrarMensagemPrivada(ataque.jogadorId,
					"Arma especial " + opcao + " gastada: uma falha convertida em sucesso");
		}
		continuarConversaoArmasAtaqueMercante(ataque);
	}

	private void executarMercanteCarga(ContinuacaoDecisao.ContinuacaoMercanteCarga escolha, String opcao) {
		AtaqueMercante ataque = ataqueMercantePorIdentidade(escolha.identidadeAtaque());
		if (ataque == null) {
			return;
		}
		if (OPCAO_PARAR.equals(opcao)) {
			ataque.sucessosRestantes = 0;
			resolverAtaqueMercante(ataque);
			return;
		}
		aplicarOperacaoCarga(ataque, opcao);
		ataque.sucessosRestantes--;
		iniciarGastoSucessosAtaqueMercante(ataque);
	}

	private void executarMercanteGloriaIcones(ContinuacaoDecisao.ContinuacaoMercanteGloriaIcones escolha,
			String opcao) {
		AtaqueMercante ataque = ataqueMercantePorIdentidade(escolha.identidadeAtaque());
		if (ataque == null) {
			return;
		}
		if (OPCAO_NAO_USAR.equals(opcao)) {
			ataque.janelaGloriaIconesConcluida = true;
		} else {
			int separador = opcao.indexOf('@');
			String cartaId = opcao.substring(0, separador);
			String alvo = opcao.substring(separador + 1);
			Carta carta = preparacao.removerCartaGloria(ataque.jogadorId, cartaId).orElseThrow(
					() -> ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
							"Carta de glória não pertence ao jogador: " + cartaId)
							.comContexto("carta", cartaId)
							.paraRegraJogoException());
			Gloria gloria = new Gloria(carta);
			String detalhe;
			if ("FUGA".equals(alvo)) {
				ataque.fugasCanceladas++;
				detalhe = nomeCartaGloria(gloria) + ": ícone de fuga cancelado no ataque mercante";
			} else {
				LocalImpacto local = LocalImpacto.valueOf(alvo);
				ataque.impactosCancelados.merge(local, 1, Integer::sum);
				detalhe = nomeCartaGloria(gloria) + ": 1 impacto em "
						+ rotuloLocalImpacto(local) + " cancelado no ataque mercante";
			}
			ObjetoJson extra = ObjetoJson.builder().put("iconeCancelado", alvo).build();
			registrarResolucaoGloria(ataque.jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
			estadoRumores.registrarUsoGloria(new UsoGloria(ataque.jogadorId, carta, gloria.efeitoCodigo(), detalhe,
					extra));
			registrarEventoPublico(ataque.jogadorId, "USAR_CARTA_GLORIA", detalhe);
			descartarCartaGloria(ataque.jogadorId, carta);
		}
		resolverAtaqueMercante(ataque);
	}

	private void executarMercanteMitigacaoGloria(
			ContinuacaoDecisao.ContinuacaoMercanteMitigacaoGloria escolha, String opcao) {
		AtaqueMercante ataque = ataqueMercantePorIdentidade(escolha.identidadeAtaque());
		if (ataque == null) {
			return;
		}
		MitigacaoGloria pendente = ataque.mitigacaoGloria;
		ataque.mitigacaoGloria = null;
		if (pendente == null || OPCAO_NAO_USAR.equals(opcao)) {
			if (OPCAO_NAO_USAR.equals(opcao)) {
				ataque.mitigacaoGloriaConcluida = true;
			}
			resolverAtaqueMercante(ataque);
			return;
		}
		int separador = opcao.indexOf('@');
		String cartaId = opcao.substring(0, separador);
		String alvos = opcao.substring(separador + 1);
		Map<LocalImpacto, Integer> selecao = new EnumMap<>(LocalImpacto.class);
		for (String parte : alvos.split(",")) {
			LocalImpacto local = LocalImpacto.valueOf(parte.trim());
			selecao.merge(local, 1, Integer::sum);
		}
		Map<LocalImpacto, Integer> disponiveis = impactosDisponiveisAtaque(ataque);
		for (Map.Entry<LocalImpacto, Integer> escolhido : selecao.entrySet()) {
			if (escolhido.getValue() > disponiveis.getOrDefault(escolhido.getKey(), 0)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Ícone de impacto indisponível no ataque mercante: " + escolhido.getKey().name());
			}
		}
		Carta carta = preparacao.removerCartaGloria(ataque.jogadorId, cartaId).orElseThrow(
				() -> ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + cartaId)
						.comContexto("carta", cartaId)
						.paraRegraJogoException());
		Gloria gloria = new Gloria(carta);
		List<String> ignorados = new ArrayList<>();
		for (Map.Entry<LocalImpacto, Integer> escolhido : selecao.entrySet()) {
			ataque.impactosCancelados.merge(escolhido.getKey(), escolhido.getValue(), Integer::sum);
			for (int i = 0; i < escolhido.getValue(); i++) {
				ignorados.add(escolhido.getKey().name());
			}
		}
		String faces = facesDaRolagem(pendente.rolagem());
		int dadosRolados = pendente.rolagem().quantidade();
		int sucessos = pendente.sucessos();
		String detalhe = nomeCartaGloria(gloria) + ": " + dadosRolados + " dado(s) rolado(s) [" + faces + "]; "
				+ sucessos + " sucesso(s); ícones de impacto ignorados: " + String.join(", ", ignorados);
		ObjetoJson extra = ObjetoJson.builder()
				.put("dadosRolados", BigDecimal.valueOf(dadosRolados))
				.put("sucessos", BigDecimal.valueOf(sucessos))
				.put("impactosIgnorados", BigDecimal.valueOf(ignorados.size()))
				.put("faces", ListaJson.ofStrings(facesNomesRolagem(pendente.rolagem())))
				.put("iconesIgnorados", ListaJson.ofStrings(ignorados))
				.build();
		registrarResolucaoGloria(ataque.jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
		estadoRumores.registrarUsoGloria(new UsoGloria(ataque.jogadorId, carta, gloria.efeitoCodigo(), detalhe,
				extra));
		registrarEventoPublico(ataque.jogadorId, "USAR_CARTA_GLORIA", detalhe);
		descartarCartaGloria(ataque.jogadorId, carta);
		resolverAtaqueMercante(ataque);
	}

	private void executarMercanteMitigacaoImpactoEspecialista(
			ContinuacaoDecisao.ContinuacaoMercanteMitigacaoImpactoEspecialista escolha, String opcao) {
		AtaqueMercante ataque = ataqueMercantePorIdentidade(escolha.identidadeAtaque());
		if (ataque == null) {
			return;
		}
		ataque.especialistaImpactoDecidido = true;
		if (OPCAO_USAR_ESPECIALISTA_IMPACTO.equals(opcao) && !ataque.especialistaImpactoUsado) {
			boolean disponivel = mitigacaoImpactoEspecialistaDe(ataque.jogadorId, escolha.local(),
					ContextoUso.ATAQUE_MERCANTE).isPresent()
					&& impactosDisponiveisAtaque(ataque).getOrDefault(escolha.local(), 0) > 0;
			if (!disponivel) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						escolha.nomeEspecialista()
								+ " não pode cancelar outro impacto neste ataque mercante");
			}
			ataque.especialistaImpactoUsado = true;
			ataque.impactosCancelados.merge(escolha.local(), 1, Integer::sum);
			String localTexto = escolha.local() == LocalImpacto.TRIPULACAO ? "na tripulação"
					: "nos " + rotuloLocalImpacto(escolha.local()).toLowerCase(Locale.ROOT);
			String detalhe = escolha.nomeEspecialista() + ": 1 impacto " + localTexto
					+ " cancelado no ataque mercante (1 uso por ataque mercante)";
			registrarEventoPublico(ataque.jogadorId, "ESPECIALISTA", detalhe);
			registrarMensagemPrivada(ataque.jogadorId, detalhe);
		}
		resolverAtaqueMercante(ataque);
	}

	private void executarMercanteManterCarga(ContinuacaoDecisao.ContinuacaoMercanteManterCarga escolha,
			String opcao) {
		AtaqueMercante ataque = ataqueMercantePorIdentidade(escolha.identidadeAtaque());
		if (ataque == null) {
			return;
		}
		ataque.escolhaCargasMantidas = List.of(opcao.substring(OPCAO_MANTER_CARGAS.length()).split(","));
		resolverAtaqueMercante(ataque);
	}

	private void executarMercanteFugaGloria(ContinuacaoDecisao.ContinuacaoMercanteFugaGloria escolha,
			String opcao) {
		AtaqueMercante ataque = ataqueMercantePorIdentidade(escolha.identidadeAtaque());
		if (ataque == null) {
			return;
		}
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nome + ": oferta recusada; carta mantida na mão");
			resolverAtaqueMercante(ataque);
			return;
		}
		if (!escolha.cartaId().equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(escolha.cartaId()))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"Carta de glória não pertence ao jogador: " + escolha.cartaId());
		}
		EfeitoFugaAtaqueMercante estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoFugaAtaqueMercante.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de fuga do ataque mercante não disponível: " + gloria.efeitoCodigo()));
		ResultadoEfeitoGloria resultado = estrategia
				.aplicarFuga(new ContextoEfeitoPartida(this), jogadorId, gloria)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Ataque mercante não está mais ativo para " + nome));
		preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
				.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		registrarResolucaoGloria(jogadorId, gloria, resultado);
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(),
				resultado.detalhe(), resultado.extra()));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, resultado.detalhe());
		versao++;
	}

	private void executarGloriaFugaRastreio(ContinuacaoDecisao.ContinuacaoGloriaFugaRastreio escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		AlvoRastreio alvoValidado = alvoRastreioDe(escolha.alvoValidadoTipo(),
				escolha.alvoValidadoIdentificador());
		if (opcaoNormalizada.isEmpty() || OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nome + ": oferta recusada; carta mantida na mão");
			iniciarEncontroRastreio(escolha.rastreadorId(), alvoValidado, escolha.testeOriginal());
			return;
		}
		if (!escolha.cartaId().equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(escolha.cartaId()))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"Carta de glória não pertence ao jogador: " + escolha.cartaId());
		}
		EfeitoFugaEncontro estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoFugaEncontro.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de fuga de encontro não disponível: " + gloria.efeitoCodigo()));
		String detalhe = estrategia.detalheFuga(gloria, jogadorId, escolha.rastreadorId(), false);
		PosicaoNavio posicao = frota.posicao(jogadorId);
		ObjetoJson extra = ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("fugaEncontro", true)
				.put("combateEvitado", true)
				.put("alvo", jogadorId)
				.put("rastreador", escolha.rastreadorId())
				.put("rastreadorNpc", false)
				.put("zona", posicao == null ? "" : posicao.zonaId())
				.put("permaneceNaZona", true)
				.build();
		consumirGloriaEmCombateEvitado(jogadorId, escolha.cartaId(), gloria, detalhe, extra);
	}

	private void executarGloriaFugaNpc(ContinuacaoDecisao.ContinuacaoGloriaFugaNpc escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nome + ": oferta recusada; carta mantida na mão");
			continuarOfertasEncontroNpc(jogadorId, escolha.npcId(), escolha.ordem());
			return;
		}
		if (!escolha.cartaId().equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(escolha.cartaId()))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"Carta de glória não pertence ao jogador: " + escolha.cartaId());
		}
		EfeitoFugaEncontro estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoFugaEncontro.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de fuga de encontro não disponível: " + gloria.efeitoCodigo()));
		String detalhe = estrategia.detalheFuga(gloria, jogadorId, escolha.npcId(), true);
		PosicaoNavio posicao = frota.posicao(jogadorId);
		ObjetoJson extra = ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("fugaEncontro", true)
				.put("combateEvitado", true)
				.put("alvo", jogadorId)
				.put("rastreador", escolha.npcId())
				.put("rastreadorNpc", true)
				.put("zona", posicao == null ? "" : posicao.zonaId())
				.put("permaneceNaZona", true)
				.build();
		consumirGloriaEmCombateEvitado(jogadorId, escolha.cartaId(), gloria, detalhe, extra);
		processarProximosEncontrosNpc();
		avancarTurnoSeSemAcoes();
	}

	private void consumirGloriaEmCombateEvitado(String jogadorId, String cartaId, Gloria gloria, String detalhe,
			ObjetoJson extra) {
		preparacao.removerCartaGloria(jogadorId, cartaId)
				.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		registrarResolucaoGloria(jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(),
				detalhe, extra));
		registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhe);
		versao++;
	}

	private void executarGloriaSubornoNpc(ContinuacaoDecisao.ContinuacaoGloriaSubornoNpc escolha, String opcao) {
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (!pagarSubornoNpc(escolha.jogadorId(), escolha.npcId(), escolha.cartaId(), escolha.gloria(),
				opcaoNormalizada)) {
			if (!oferecerEleFoiPorAliEncontroNpc(escolha.jogadorId(), escolha.npcId(), escolha.ordem())) {
				iniciarEncontroNpc(escolha.jogadorId(), escolha.npcId(), escolha.ordem());
			}
			return;
		}
		processarProximosEncontrosNpc();
		avancarTurnoSeSemAcoes();
	}

	private void executarGloriaSubornoRastreio(ContinuacaoDecisao.ContinuacaoGloriaSubornoRastreio escolha,
			String opcao) {
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (!pagarSubornoNpc(escolha.jogadorId(), escolha.alvoValidadoIdentificador(), escolha.cartaId(),
				escolha.gloria(), opcaoNormalizada)) {
			AlvoRastreio alvoValidado = alvoRastreioDe(escolha.alvoValidadoTipo(),
					escolha.alvoValidadoIdentificador());
			EleFoiPorAliNpc eleFoi = localizarEleFoiPorAliNpc(escolha.jogadorId());
			if (eleFoi == null || !abrirDecisaoEleFoiPorAliRastreio(escolha.jogadorId(), alvoValidado,
					escolha.testeOriginal(), eleFoi)) {
				iniciarEncontroRastreio(escolha.jogadorId(), alvoValidado, escolha.testeOriginal());
			}
			return;
		}
		avancarTurnoSeSemAcoes();
	}

	private void executarGloriaEleFoiPorAliNpc(ContinuacaoDecisao.ContinuacaoGloriaEleFoiPorAliNpc escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nomeCartaGloria(escolha.gloria())
					+ ": oferta recusada; carta mantida na mão");
			iniciarEncontroNpc(jogadorId, escolha.npcId(), escolha.ordem());
			return;
		}
		aplicarEleFoiPorAli(jogadorId, escolha.npcId(), escolha.cartaId(), escolha.gloria(), opcaoNormalizada);
		processarProximosEncontrosNpc();
		avancarTurnoSeSemAcoes();
	}

	private void executarGloriaEleFoiPorAliRastreio(
			ContinuacaoDecisao.ContinuacaoGloriaEleFoiPorAliRastreio escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nomeCartaGloria(escolha.gloria())
					+ ": oferta recusada; carta mantida na mão");
			AlvoRastreio alvoValidado = alvoRastreioDe(escolha.alvoValidadoTipo(),
					escolha.alvoValidadoIdentificador());
			iniciarEncontroRastreio(jogadorId, alvoValidado, escolha.testeOriginal());
			return;
		}
		aplicarEleFoiPorAli(jogadorId, escolha.alvoValidadoIdentificador(), escolha.cartaId(),
				escolha.gloria(), opcaoNormalizada);
		avancarTurnoSeSemAcoes();
	}

	/**
	 * Resolve a confirmação de Ele foi por ali: valida a opção (evitar mantendo o
	 * NPC na zona ou mover para a zona adjacente escolhida), revalida a posse da
	 * carta, aplica a evitação via capacidade, consome a carta e registra evento
	 * público, mensagem privada, resolução/uso e projeção privada.
	 */
	private void aplicarEleFoiPorAli(String jogadorId, String npcId, String cartaId, Gloria gloria,
			String opcaoNormalizada) {
		String nome = nomeCartaGloria(gloria);
		String opcaoEvitar = EfeitoEvitarEncontroNpc.opcaoEvitar(cartaId);
		String prefixoMover = cartaId + EfeitoEvitarEncontroNpc.SEPARADOR_OPCAO
				+ EfeitoEvitarEncontroNpc.PREFIXO_MOVER;
		String destino;
		if (opcaoEvitar.equals(opcaoNormalizada)) {
			destino = "";
		} else if (opcaoNormalizada.startsWith(prefixoMover)) {
			destino = opcaoNormalizada.substring(prefixoMover.length()).trim();
		} else {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(cartaId))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"Carta de glória não pertence ao jogador: " + cartaId);
		}
		EfeitoEvitarEncontroNpc estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoEvitarEncontroNpc.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de evitar encontro com NPC não disponível: " + gloria.efeitoCodigo()));
		EfeitoEvitarEncontroNpc.Evitacao aplicado = estrategia.evitar(new ContextoEfeitoPartida(this),
				jogadorId, gloria, npcId, destino);
		ObjetoJson extra = ObjetoJson.builder()
				.put("carta", cartaId)
				.put("efeito", gloria.efeitoCodigo())
				.put("combateEvitado", true)
				.put("npc", aplicado.npcId())
				.put("origem", aplicado.origem())
				.put("origemNome", aplicado.origemNome())
				.put("destino", aplicado.destino())
				.put("destinoNome", aplicado.destinoNome())
				.put("movido", aplicado.movido())
				.put("permaneceNaZona", !aplicado.movido())
				.put("zona", aplicado.movido() ? aplicado.destino() : aplicado.origem())
				.build();
		consumirGloriaEmCombateEvitado(jogadorId, cartaId, gloria, aplicado.detalhe(), extra);
	}

	/**
	 * Resolve a opção do suborno: recusa, opção indisponível ou falta de saldo
	 * mantêm a carta e o fluxo de combate; a confirmação revalida o saldo,
	 * debita 5 ouros, descarta a carta e registra o evento sem mover o NPC.
	 */
	private boolean pagarSubornoNpc(String jogadorId, String npcId, String cartaId, Gloria gloria,
			String opcaoNormalizada) {
		String nome = nomeCartaGloria(gloria);
		if (opcaoNormalizada.isEmpty() || OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nome + ": oferta recusada; carta mantida na mão");
			return false;
		}
		if (!cartaId.equals(opcaoNormalizada)) {
			if (!opcaoNormalizada.startsWith(cartaId + EfeitoSubornoNpc.SEPARADOR_OPCAO)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção inválida para " + nome + ": " + opcaoNormalizada);
			}
			EfeitoSubornoNpc estrategia = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoSubornoNpc.class).orElse(null);
			String motivo = estrategia == null ? ""
					: estrategia.motivoIndisponivel(new ContextoEfeitoPartida(this), jogadorId, gloria);
			String texto = motivo == null || motivo.isBlank() ? "requisitos não atendidos" : motivo;
			registrarMensagemPrivada(jogadorId, nome + " indisponível: " + texto
					+ "; carta mantida na mão");
			return false;
		}
		if (preparacao == null || preparacao.cartasGloria(jogadorId).stream()
				.noneMatch(carta -> carta.id().equals(cartaId))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"Carta de glória não pertence ao jogador: " + cartaId);
		}
		EfeitoSubornoNpc estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoSubornoNpc.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de suborno contra NPC não disponível: " + gloria.efeitoCodigo()));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		Optional<EfeitoSubornoNpc.Impedimento> bloqueio = estrategia.impedimento(contexto, jogadorId,
				gloria);
		if (bloqueio.isPresent()) {
			registrarMensagemPrivada(jogadorId, nome + " indisponível: " + bloqueio.get().motivo()
					+ "; carta mantida na mão");
			return false;
		}
		EfeitoSubornoNpc.Aplicacao aplicado = estrategia.ativar(contexto, jogadorId, gloria);
		String detalhe = estrategia.detalheSuborno(gloria, jogadorId, npcId);
		String zona = npcPorId(npcId).map(Npc::zonaId)
				.orElseGet(() -> frota.posicao(jogadorId) == null ? ""
						: frota.posicao(jogadorId).zonaId());
		ObjetoJson extra = ObjetoJson.builder()
				.put("carta", cartaId)
				.put("efeito", gloria.efeitoCodigo())
				.put("suborno", true)
				.put("combateEvitado", true)
				.put("npc", npcId)
				.put("zona", zona)
				.put("custo", BigDecimal.valueOf(aplicado.custo()))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.put("permaneceNaZona", true)
				.build();
		consumirGloriaEmCombateEvitado(jogadorId, cartaId, gloria, detalhe, extra);
		return true;
	}

	private AtaqueMercante ataqueMercantePorIdentidade(long identidade) {
		return ataqueMercante != null && ataqueMercante.identidade == identidade ? ataqueMercante : null;
	}

	private void executarNpcEspanhol(ContinuacaoDecisao.ContinuacaoNpcEspanhol escolha, String opcao) {
		List<String> ativacoes = new ArrayList<>(escolha.ativacoes());
		Npc npc = npcPorId(escolha.npcId()).orElse(null);
		if (npc != null) {
			aplicarMovimentoNpcEspanhol(escolha.jogadorId(), npc, opcao);
			ativacoes.add(npc.id() + ":"
					+ (OPCAO_CANCELAR_MOVIMENTO.equals(opcao) ? escolha.origem() : opcao));
			versao++;
		}
		com.dsg.nexusmod.mermar.dominio.Evento evento = escolha.evento();
		processarAtivacoesDoEvento(evento, evento.carta(), escolha.indice() + 1, ativacoes,
				escolha.rodada());
	}

	private void executarNpcEspanholMovimento(ContinuacaoDecisao.ContinuacaoNpcEspanholMovimento escolha,
			String opcao) {
		Npc npc = npcPorId(escolha.npcId()).orElse(null);
		if (npc == null) {
			return;
		}
		aplicarMovimentoNpcEspanhol(escolha.jogadorId(), npc, opcao);
		versao++;
	}

	private void aplicarMovimentoNpcEspanhol(String jogadorId, Npc npc, String opcao) {
		if (OPCAO_CANCELAR_MOVIMENTO.equals(opcao)) {
			String detalhe = "Habilidade do capitão "
					+ HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL
					+ ": movimento do navio espanhol " + npc.id() + " cancelado neste turno";
			registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalhe);
			registrarMensagemPrivada(jogadorId, detalhe);
			return;
		}
		npc.moverPara(opcao);
		String detalhe = "Habilidade do capitão "
				+ HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL
				+ ": navio espanhol " + npc.id() + " movido para " + opcao;
		registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		registrarEventoPublico(jogadores.get(0), "NPC_MOVIMENTO",
				"NPC " + npc.id() + " moveu para " + npc.zonaId());
	}

	private void executarCombateDeclaracao(ContinuacaoDecisao.ContinuacaoCombateDeclaracao escolha,
			String opcao) {
		String declarante = escolha.declarante();
		Combate.Acao acao = Combate.Acao.interpretar(opcao).orElseThrow(
				() -> new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Ação de combate inválida: " + opcao));
		combateNaval().declarar(declarante, acao, mastrosDestruidosParticipante(declarante),
				tripulacaoAtualParticipante(declarante) <= 0, podeFugirParticipante(declarante),
				canhoesAtuaisParticipante(declarante));
		registrarEventoCombate(declarante, "COMBATE_DECLARACAO",
				declarante + " declarou " + acao.name() + " na rodada " + combateNaval().rodada());
		continuarCombate();
	}

	private void executarCombatePuas(ContinuacaoDecisao.ContinuacaoCombatePuas escolha, String opcao) {
		if (OPCAO_USAR_PUAS.equals(opcao)) {
			maquinaCombateNaval.usarPuas(escolha.donoId(), escolha.alvoId());
		}
		continuarCombate();
	}

	private void executarCombateGloriaNavegacao(ContinuacaoDecisao.ContinuacaoCombateGloriaNavegacao escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		if (OPCAO_NAO_USAR.equals(opcao)) {
			continuarCombate();
			return;
		}
		int separador = opcao.indexOf('@');
		String chave = opcao.substring(0, separador);
		String alvo = opcao.substring(separador + 1);
		if (EfeitoCombateEspecialista.OPCAO_RERROLAR_NAVEGACAO.equals(chave)) {
			abrirEscolhaDadosEspecialistaNaval(jogadorId, alvo);
		} else {
			abrirEscolhaDadosGloriaNaval(jogadorId, chave, alvo);
		}
	}

	private void abrirEscolhaDadosEspecialistaNaval(String jogadorId, String alvo) {
		TestePericia original = "AGRESSOR".equals(alvo) ? combateNaval().testeAgressor()
				: combateNaval().testeDefensor();
		List<Integer> indices = java.util.stream.IntStream.range(0, original.quantidadeDados()).boxed()
				.toList();
		String id = "COMBATE_ESPECIALISTA_DADOS_" + alvo + "_" + (proximoIdDecisao++);
		abrirDecisaoTipada(id, jogadorId,
				"Mestre em velejar (1 uso por batalha): selecione dados do teste de Navegação de "
						+ original.jogadorId() + " (nenhum selecionado = todos).",
				List.of(OPCAO_NAO_USAR, ACAO_USAR_CARTA_GLORIA), indices,
				new ContinuacaoDecisao.ContinuacaoCombateEspecialistaNavegacao(jogadorId, alvo, original,
						indices),
				new ValidadorDecisao.ValidadorCombateParticipante(jogadorId, false), AposResolver.NENHUM);
	}

	private void executarCombateEspecialistaNavegacao(
			ContinuacaoDecisao.ContinuacaoCombateEspecialistaNavegacao escolha, String opcao,
			List<Integer> dados) {
		String jogadorId = escolha.jogadorId();
		if (ACAO_USAR_CARTA_GLORIA.equals(opcao) && podeRerrolarNavegacaoEspecialistaCombate(jogadorId)) {
			TestePericia original = escolha.original();
			List<Integer> escolhidos = dados.isEmpty() ? escolha.indices() : dados;
			TestePericia repetido = repetirTesteComNovoId(
					ArmasEspeciais.repetirDados(original, escolhidos, dado));
			testesPericia.add(repetido);
			if ("AGRESSOR".equals(escolha.alvo())) {
				combateNaval().registrarTestes(repetido, combateNaval().testeDefensor());
			} else {
				combateNaval().registrarTestes(combateNaval().testeAgressor(), repetido);
			}
			maquinaCombateNaval.marcarEspecialistaNavegacaoUsado(jogadorId);
			String detalhe = "Mestre em velejar: dados de Navegação repetidos (" + escolhidos.size()
					+ "/" + original.quantidadeDados() + "; " + repetido.sucessos() + " sucesso(s))";
			registrarEventoCombate(jogadorId, "COMBATE_ESPECIALISTA", detalhe);
			registrarMensagemPrivada(jogadorId, detalhe);
		}
		continuarCombate();
	}

	private void executarCombateGloriaDados(ContinuacaoDecisao.ContinuacaoCombateGloriaDados escolha,
			String opcao, List<Integer> dados) {
		String jogadorId = escolha.jogadorId();
		String cartaId = escolha.cartaId();
		String alvo = escolha.alvo();
		TestePericia original = escolha.original();
		List<Integer> indices = escolha.indices();
		if (ACAO_USAR_CARTA_GLORIA.equals(opcao)) {
			Carta carta = preparacao == null ? null
					: preparacao.cartasGloria(jogadorId).stream()
							.filter(item -> item.id().equals(cartaId)).findFirst().orElse(null);
			if (carta == null) {
				throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + cartaId)
						.comContexto("carta", cartaId)
						.paraRegraJogoException();
			}
			String alvoJogador = validarAlvoRerrolagemNavegacao(jogadorId, carta, alvo);
			if (!alvoJogador.equals(original.jogadorId())) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Teste de Navegação da decisão não corresponde ao alvo " + alvo);
			}
			List<Integer> escolhidos = dados.isEmpty() ? indices : dados;
			TestePericia repetido = repetirTesteComNovoId(
					ArmasEspeciais.repetirDados(original, escolhidos, dado));
			testesPericia.add(repetido);
			if ("AGRESSOR".equals(alvo)) {
				combateNaval().registrarTestes(repetido, combateNaval().testeDefensor());
			} else {
				combateNaval().registrarTestes(combateNaval().testeAgressor(), repetido);
			}
			Carta removida = preparacao.removerCartaGloria(jogadorId, cartaId).orElse(carta);
			registrarRerrolagemGloria(jogadorId, removida, repetido, escolhidos, alvoJogador,
					jogadorId.equals(alvoJogador));
			maquinaCombateNaval.reenfileirarGloriaNavegacao(jogadorId);
		}
		continuarCombate();
	}

	private void executarCombateTripulacaoGloria(
			ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloria escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		if (OPCAO_NAO_USAR.equals(opcao)) {
			continuarCombateTripulacao();
			return;
		}
		if (opcao != null && opcao.startsWith(
				EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@")) {
			executarCombateTripulacaoEspecialista(escolha, opcao);
			return;
		}
		int separador = opcao.indexOf('@');
		if (separador <= 0) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para rerrolar Liderança: " + opcao);
		}
		String cartaId = opcao.substring(0, separador);
		String alvo = opcao.substring(separador + 1);
		Carta carta = cartaGloriaNaMao(jogadorId, cartaId);
		Gloria gloria = new Gloria(carta);
		Optional<EfeitoCombate> capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoCombate.class);
		if (capacidade.isEmpty() || !capacidade.get().podeRerrolarEm(ContextoUso.COMBATE_TRIPULACAO)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Carta não pode repetir o teste de Liderança: " + carta.id());
		}
		boolean alvoEhProprio;
		if (OPCAO_RERROLAR_TESTE_PROPRIO.equals(alvo)) {
			alvoEhProprio = true;
		} else if (OPCAO_RERROLAR_TESTE_OPONENTE.equals(alvo)) {
			alvoEhProprio = false;
		} else {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Alvo de repetição de Liderança inválido: " + alvo);
		}
		String alvoJogador = alvoEhProprio ? jogadorId
				: (escolha.primeiroId().equals(jogadorId) ? escolha.segundoId() : escolha.primeiroId());
		TestePericia original = testeTripulacaoDe(alvoJogador, escolha);
		if (!alvoEhProprio) {
			if (!capacidade.get().permiteForcarOponente()) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						nomeCartaGloria(gloria) + " não pode repetir o teste do oponente");
			}
			if (jogadorImuneAEfeito(alvoJogador, gloria.efeitoCodigo())) {
				String rotuloImune = rotuloEspecialistaImune(alvoJogador, gloria.efeitoCodigo());
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Oponente imune a " + nomeCartaGloria(gloria)
								+ (rotuloImune.isBlank() ? "" : " (" + rotuloImune + ")")
								+ ": só é possível repetir o próprio teste");
			}
		}
		List<Integer> indices = java.util.stream.IntStream.range(0, original.quantidadeDados()).boxed()
				.toList();
		String id = DECISAO_COMBATE_TRIPULACAO_GLORIA_DADOS + alvo + "_" + (proximoIdDecisao++);
		String descricao = nomeCartaGloria(gloria)
				+ ": selecione os dados do teste de Liderança de " + alvoJogador
				+ " a repetir (nenhum selecionado = todos); sucessos atuais: "
				+ original.sucessos() + ". A carta é consumida ao confirmar.";
		abrirDecisaoTipada(id, jogadorId, descricao,
				List.of(OPCAO_NAO_USAR, ACAO_USAR_CARTA_GLORIA), indices,
				new ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloriaDados(jogadorId, cartaId, alvo,
						original, indices),
				new ValidadorDecisao.ValidadorCombateGloriaDados(jogadorId, cartaId), AposResolver.NENHUM);
	}

	private void executarCombateTripulacaoGloriaDados(
			ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloriaDados escolha, String opcao,
			List<Integer> dados) {
		String jogadorId = escolha.jogadorId();
		if (!ACAO_USAR_CARTA_GLORIA.equals(opcao)) {
			continuarCombateTripulacao();
			return;
		}
		String cartaId = escolha.cartaId();
		Carta carta = cartaGloriaNaMao(jogadorId, cartaId);
		Gloria gloria = new Gloria(carta);
		Optional<EfeitoCombate> capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoCombate.class);
		if (capacidade.isEmpty() || !capacidade.get().podeRerrolarEm(ContextoUso.COMBATE_TRIPULACAO)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Carta não pode repetir o teste de Liderança: " + carta.id());
		}
		boolean alvoEhProprio = OPCAO_RERROLAR_TESTE_PROPRIO.equals(escolha.alvo());
		String alvoJogador = escolha.original().jogadorId();
		if (alvoEhProprio != jogadorId.equals(alvoJogador)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Teste de Liderança da decisão não corresponde ao alvo " + escolha.alvo());
		}
		if (!alvoEhProprio && jogadorImuneAEfeito(alvoJogador, gloria.efeitoCodigo())) {
			String rotuloImune = rotuloEspecialistaImune(alvoJogador, gloria.efeitoCodigo());
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Oponente imune a " + nomeCartaGloria(gloria)
							+ (rotuloImune.isBlank() ? "" : " (" + rotuloImune + ")")
							+ ": só é possível repetir o próprio teste");
		}
		List<Integer> escolhidos = dados.isEmpty() ? escolha.indices() : dados;
		TestePericia original = escolha.original();
		TestePericia repetido = repetirTesteComNovoId(
				ArmasEspeciais.repetirDados(original, escolhidos, dado));
		testesPericia.add(repetido);
		maquinaCombateTripulacao.atualizarTestePendente(alvoJogador, repetido);
		Carta removida = preparacao.removerCartaGloria(jogadorId, cartaId).orElse(carta);
		registrarRerrolagemTripulacao(jogadorId, removida, original, repetido, escolhidos, alvoJogador,
				alvoEhProprio);
		maquinaCombateTripulacao.reenfileirarJogador(jogadorId);
		continuarCombateTripulacao();
	}

	private void executarCombateTripulacaoEspecialista(
			ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloria escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		if (!possuiEspecialistaRerrolarLideranca(jogadorId)
				|| !maquinaCombateTripulacao.podeUsarEspecialistaRodada(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					rotuloEspecialistaRerrolarLideranca(jogadorId)
							+ " já usou a repetição de Liderança nesta rodada");
		}
		String prefixo = EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@";
		int indice;
		try {
			indice = Integer.parseInt(opcao.substring(prefixo.length()).trim());
		} catch (NumberFormatException e) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para repetir dado de Liderança: " + opcao);
		}
		TestePericia original = testeTripulacaoDe(jogadorId, escolha);
		if (indice < 0 || indice >= original.quantidadeDados()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Índice de dado inválido para repetir Liderança: " + indice);
		}
		if (!maquinaCombateTripulacao.consumirEspecialistaRodada(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					rotuloEspecialistaRerrolarLideranca(jogadorId)
							+ " já usou a repetição de Liderança nesta rodada");
		}
		TestePericia repetido = repetirTesteComNovoId(
				ArmasEspeciais.repetirDados(original, List.of(indice), dado));
		testesPericia.add(repetido);
		maquinaCombateTripulacao.atualizarTestePendente(jogadorId, repetido);
		registrarRerrolagemEspecialistaTripulacao(jogadorId, original, repetido, indice);
		maquinaCombateTripulacao.reenfileirarJogador(jogadorId);
		continuarCombateTripulacao();
	}

	private void registrarRerrolagemEspecialistaTripulacao(String jogadorId, TestePericia original,
			TestePericia repetido, int indice) {
		String rotulo = rotuloEspecialistaRerrolarLideranca(jogadorId);
		String detalhe = rotulo + ": repetiu 1 dado do próprio teste de Liderança — dado "
				+ (indice + 1) + " (1 uso por rodada); " + original.sucessos() + "→"
				+ repetido.sucessos() + " sucesso(s); rolagem ["
				+ facesDaRolagem(repetido.rolagem()) + "]";
		registrarEventoCombate(jogadorId, "COMBATE_TRIPULACAO_ESPECIALISTA", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
	}

	private Carta cartaGloriaNaMao(String jogadorId, String cartaId) {
		if (preparacao == null) {
			throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
					"Carta de glória não pertence ao jogador: " + cartaId)
					.comContexto("carta", cartaId)
					.paraRegraJogoException();
		}
		return preparacao.cartasGloria(jogadorId).stream()
				.filter(item -> item.id().equals(cartaId)).findFirst()
				.orElseThrow(() -> ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + cartaId)
						.comContexto("carta", cartaId)
						.paraRegraJogoException());
	}

	private static TestePericia testeTripulacaoDe(String participanteId,
			ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloria escolha) {
		if (escolha.primeiroId().equals(participanteId)) {
			return escolha.testePrimeiro();
		}
		if (escolha.segundoId().equals(participanteId)) {
			return escolha.testeSegundo();
		}
		throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
				"Participante fora do combate de tripulação: " + participanteId);
	}

	private void registrarRerrolagemTripulacao(String jogadorId, Carta carta, TestePericia original,
			TestePericia repetido, List<Integer> indices, String alvoJogador, boolean alvoEhProprio) {
		Gloria gloria = new Gloria(carta);
		String nome = nomeCartaGloria(gloria);
		String alvoDescricao = alvoEhProprio ? "o próprio teste de Liderança"
				: "o teste de Liderança de " + alvoJogador;
		String dadosEscolhidos = indices.stream().map(indice -> String.valueOf(indice + 1))
				.collect(java.util.stream.Collectors.joining(", "));
		String detalhe = nome + ": repetiu " + alvoDescricao + " — dados " + dadosEscolhidos
				+ " (" + indices.size() + " dado(s) repetido(s)); " + original.sucessos() + "→"
				+ repetido.sucessos() + " sucesso(s); rolagem ["
				+ facesDaRolagem(repetido.rolagem()) + "]";
		ObjetoJson extra = ObjetoJson.builder()
				.put("teste", repetido.paraJson())
				.put("dadosRepetidos", inteirosJson(indices))
				.put("alvo", alvoJogador)
				.put("repeticaoForcada", !alvoEhProprio)
				.put("sucessos", BigDecimal.valueOf(repetido.sucessos()))
				.put("sucessosAntes", BigDecimal.valueOf(original.sucessos()))
				.build();
		registrarResolucaoGloria(jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, carta, gloria.efeitoCodigo(), detalhe,
				extra));
		registrarEventoCombate(jogadorId, "COMBATE_TRIPULACAO_RERROLAGEM", detalhe);
		descartarCartaGloria(jogadorId, carta);
	}

	private String validarAlvoRerrolagemNavegacao(String jogadorId, Carta carta, String alvo) {
		Combate combate = combateNaval();
		if (combate == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Nenhum combate naval ativo para repetir a Navegação");
		}
		Gloria gloria = new Gloria(carta);
		Optional<EfeitoCombate> capacidade = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoCombate.class);
		if (capacidade.isEmpty() || !capacidade.get().podeRerrolarEm(ContextoUso.COMBATE_NAVAL)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Carta não pode repetir o teste de Navegação: " + carta.id());
		}
		String alvoJogador = "AGRESSOR".equals(alvo) ? combate.agressorId()
				: "DEFENSOR".equals(alvo) ? combate.defensorId() : null;
		if (alvoJogador == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Alvo de repetição de Navegação inválido: " + alvo);
		}
		if (!alvoJogador.equals(jogadorId) && !alvoJogador.equals(combate.oponenteDe(jogadorId))) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Alvo de repetição de Navegação fora do combate: " + alvoJogador);
		}
		boolean alvoEhProprio = alvoJogador.equals(jogadorId);
		boolean jogadorAtirou = combate.acaoDe(jogadorId) == Combate.Acao.ATIRAR;
		if (capacidade.get().exigeAcaoAtirar()) {
			if (alvoEhProprio) {
				if (!jogadorAtirou) {
					throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
							nomeCartaGloria(gloria) + " só pode ser usada por quem declarou ATIRAR");
				}
			} else if (jogadorAtirou) {
				if (!capacidade.get().permiteForcarOponente()) {
					throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
							nomeCartaGloria(gloria) + " não pode obrigar o oponente a repetir o teste");
				}
				if (jogadorImuneAEfeito(alvoJogador, gloria.efeitoCodigo())) {
					throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
							"Oponente imune a " + nomeCartaGloria(gloria)
									+ ": só é possível repetir o próprio teste");
				}
			} else {
				if (combate.acaoDe(alvoJogador) != Combate.Acao.ATIRAR) {
					throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
							nomeCartaGloria(gloria)
									+ " só pode repetir o teste de quem declarou ATIRAR");
				}
				if (jogadorImuneAEfeito(alvoJogador, gloria.efeitoCodigo())) {
					throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
							"Oponente imune a " + nomeCartaGloria(gloria)
									+ ": teste não pode ser repetido");
				}
			}
		} else if (!alvoEhProprio && jogadorImuneAEfeito(alvoJogador, gloria.efeitoCodigo())) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Oponente imune a " + nomeCartaGloria(gloria)
							+ ": só é possível repetir o próprio teste");
		}
		return alvoJogador;
	}

	private boolean jogadorImuneAEfeito(String jogadorId, String codigoEfeito) {
		if (jogadorId == null || codigoEfeito == null || !jogadores.contains(jogadorId)) {
			return false;
		}
		List<EstrategiaEspecialista> estrategias = new ArrayList<>();
		for (Especialista especialista : especialistasDe(jogadorId)) {
			RegistroEspecialistas.PADRAO.obter(especialista.tipo()).ifPresent(estrategias::add);
		}
		return ImunidadeEfeitoEspecialista.algumaImuneA(estrategias, codigoEfeito);
	}

	private void executarCombateGanchos(ContinuacaoDecisao.ContinuacaoCombateGanchos escolha, String opcao,
			List<Integer> dados) {
		String participante = escolha.participante();
		String armaEscolhida = escolha.armaId();
		TestePericia original = escolha.original();
		if (OPCAO_USAR_GANCHOS.equals(opcao)) {
			gastarArma(participante, armaEscolhida);
			maquinaCombateNaval.marcarGanchoUsado(participante, armaEscolhida);
			List<Integer> indices = dados == null || dados.isEmpty()
					? java.util.stream.IntStream.range(0, original.quantidadeDados()).boxed().toList()
					: dados;
			TestePericia repetido = repetirTesteComNovoId(
					ArmasEspeciais.repetirDados(original, indices, dado));
			testesPericia.add(repetido);
			if (participante.equals(combateNaval().agressorId())) {
				combateNaval().registrarTestes(repetido, combateNaval().testeDefensor());
			} else {
				combateNaval().registrarTestes(combateNaval().testeAgressor(), repetido);
			}
			registrarEventoCombate(participante, "COMBATE_GANCHOS",
					"Ganchos usados por " + participante + " (" + armaEscolhida
							+ "): dados de Navegação repetidos ("
							+ indices.size() + "/" + original.quantidadeDados() + "; "
							+ repetido.sucessos() + " sucesso(s))");
		}
		continuarCombate();
	}

	private void executarCombateEvitarImpacto(ContinuacaoDecisao.ContinuacaoCombateEvitarImpacto escolha,
			String opcao) {
		if (OPCAO_USAR_HABILIDADE.equals(opcao)) {
			maquinaCombateNaval.consumirImpactoEvitado(escolha.participanteAgressor());
			maquinaCombateNaval.registrarUsoHabilidade(escolha.participante(), escolha.habilidade());
			String detalhe = "Habilidade do capitão " + escolha.habilidade().codigo()
					+ ": impacto de canhão de " + escolha.oponente() + " evitado";
			registrarEventoCombate(escolha.participante(), "HABILIDADE_CAPITAO", detalhe);
			registrarMensagemPrivada(escolha.participante(), detalhe);
		}
		continuarCombate();
	}

	private void executarCombateArmaEspecial(ContinuacaoDecisao.ContinuacaoCombateArmaEspecial escolha,
			String opcao) {
		if (escolha.armaId().equals(opcao)) {
			gastarArma(escolha.donoId(), escolha.armaId());
			maquinaCombateNaval.redirecionarImpactosComArma(escolha.donoId(), escolha.armaId(),
					escolha.tipo());
			registrarEventoCombate(escolha.donoId(), "COMBATE_ARMA_ESPECIAL",
					"Arma especial " + escolha.armaId() + " usada por " + escolha.donoId()
							+ ": sucessos direcionados a "
							+ escolha.tipo().localRedirecionado().name());
		}
		continuarCombate();
	}

	private void executarCombateLocalImpacto(ContinuacaoDecisao.ContinuacaoCombateLocalImpacto escolha,
			String opcao) {
		maquinaCombateNaval.escolherLocalImpacto(escolha.indiceImpacto(), LocalImpacto.valueOf(opcao));
		continuarCombate();
	}

	/**
	 * Executa a decisão de repetição do dado de localização de impacto pelo
	 * especialista do atacante (ex.: Capitão atirador): valida a capacidade e o
	 * uso por acerto, repete a rolagem na máquina e registra evento público e
	 * mensagem privada com a localização original e a nova. A recusa mantém a
	 * localização sorteada.
	 */
	private void executarCombateRepeticaoLocalImpacto(
			ContinuacaoDecisao.ContinuacaoCombateRepeticaoLocalImpacto escolha, String opcao) {
		if (opcao == null || opcao.isBlank() || OPCAO_NAO_USAR.equals(opcao)) {
			continuarCombate();
			return;
		}
		if (!EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO.equals(opcao)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção de repetição de localização inválida: " + opcao);
		}
		Optional<EfeitoLocalImpactoEspecialista> capacidade = repeticaoLocalImpactoEspecialistaDe(
				escolha.origemId(), escolha.origemPuas());
		if (capacidade.isEmpty()
				|| !maquinaCombateNaval.podeRepetirLocalizacaoImpacto(escolha.indiceImpacto())) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					escolha.nomeEspecialista() + " não pode repetir a localização deste impacto");
		}
		String nome = capacidade.get().rotuloRepeticaoLocal();
		LocalizacaoDano.RolagemLocal nova = maquinaCombateNaval
				.repetirLocalizacaoImpacto(escolha.indiceImpacto());
		String detalhe = nome + ": impacto de " + escolha.origemId() + " em " + escolha.alvoId()
				+ " (" + (escolha.origemPuas() ? "disparo das Puas" : "acerto com canhões")
				+ ") — localização repetida: " + descreverRolagemLocal(escolha.rolagemOriginal())
				+ " → " + descreverRolagemLocal(nova)
				+ (nova.escolhaDoAlvo() ? " (o alvo escolhe o local)" : "");
		registrarEventoCombate(escolha.origemId(), "COMBATE_ESPECIALISTA", detalhe);
		registrarMensagemPrivada(escolha.origemId(), detalhe);
		continuarCombate();
	}

	private void executarCombateCascoReforcado(ContinuacaoDecisao.ContinuacaoCombateCascoReforcado escolha,
			String opcao) {
		if (OPCAO_USAR_CASCO_REFORCADO.equals(opcao)) {
			ImpactoPendente imp = maquinaCombateNaval.absorverImpactoPorCasco(escolha.indiceImpacto());
			definirCascoReforcadoUsado(imp.alvoId, true);
			String detalhe = "Casco reforçado de " + imp.alvoId + " absorveu impacto de "
					+ imp.origemId + " em " + escolha.local().name();
			registrarEventoCombate(imp.alvoId, "COMBATE_CASCO_REFORCADO", detalhe);
			registrarMensagemPrivada(imp.alvoId, detalhe);
		}
		continuarCombate();
	}

	private void executarCombateHabilidadeMudarLocal(
			ContinuacaoDecisao.ContinuacaoCombateHabilidadeMudarLocal escolha, String opcao) {
		if (!OPCAO_NAO_USAR.equals(opcao)) {
			LocalImpacto novo = LocalImpacto.valueOf(opcao);
			if (novo != escolha.atual()) {
				ImpactoPendente imp = maquinaCombateNaval.alterarLocalPorHabilidade(
						escolha.indiceImpacto(), novo);
				maquinaCombateNaval.registrarUsoHabilidade(imp.alvoId, escolha.habilidade());
				String detalhe = "Habilidade do capitão " + escolha.habilidade().codigo()
						+ ": impacto recebido de " + imp.origemId + " mudou de "
						+ escolha.atual().name() + " para " + novo.name();
				registrarEventoCombate(imp.alvoId, "HABILIDADE_CAPITAO", detalhe);
				registrarMensagemPrivada(imp.alvoId, detalhe);
			}
		}
		continuarCombate();
	}

	/**
	 * Executa a reação de glória escolhida ao impacto de canhão: valida a carta e
	 * o tipo de reação, marca o impacto como cancelado/refletido na máquina,
	 * consome a carta e registra resolução, evento público e mensagem privada.
	 */
	private void executarCombateReacaoImpacto(
			ContinuacaoDecisao.ContinuacaoCombateReacaoImpacto escolha, String opcao) {
		if (opcao != null && !opcao.isBlank() && !OPCAO_NAO_USAR.equals(opcao)) {
			String[] partes = opcao.split("@", 2);
			if (partes.length != 2) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção de reação de impacto inválida: " + opcao);
			}
			String cartaId = partes[0];
			EfeitoReacaoImpacto.Tipo tipo;
			try {
				tipo = EfeitoReacaoImpacto.Tipo.valueOf(partes[1]);
			} catch (IllegalArgumentException e) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Tipo de reação de impacto inválido: " + partes[1]);
			}
			Carta carta = preparacao == null || escolha.alvoId() == null ? null
					: preparacao.cartasGloria(escolha.alvoId()).stream()
							.filter(item -> item.id().equals(cartaId)).findFirst().orElse(null);
			if (carta == null) {
				throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + cartaId)
						.comContexto("carta", cartaId)
						.paraRegraJogoException();
			}
			Gloria gloria = new Gloria(carta);
			Optional<EfeitoReacaoImpacto> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoReacaoImpacto.class);
			if (capacidade.isEmpty() || !capacidade.get().tiposReacao().contains(tipo)
					|| (maquinaCombateNaval.impactoEhDePuas(escolha.indiceImpacto())
							&& !capacidade.get().reageAPuas())
					|| !capacidade.get().podeReagirEm(escolha.local(), ContextoUso.COMBATE_NAVAL)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Carta não pode reagir a este impacto: " + cartaId);
			}
			List<TipoModificacao> modsAtacante = jogadores.contains(escolha.origemId())
					? modificacoesDe(escolha.origemId()) : List.of();
			List<TipoModificacao> impeditivas = capacidade.get().modificacoesAtacanteImpeditivas().stream()
					.filter(modsAtacante::contains).toList();
			if (!impeditivas.isEmpty()) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Reação impedida pelas modificações do atacante: "
								+ rotulosModificacoes(impeditivas));
			}
			String nome = nomeCartaGloria(gloria);
			if (jogadores.contains(escolha.origemId())
					&& jogadorImuneAEfeito(escolha.origemId(), gloria.efeitoCodigo())) {
				String rotuloImune = rotuloEspecialistaImune(escolha.origemId(), gloria.efeitoCodigo());
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Reação impedida: o atacante " + escolha.origemId() + " é imune a " + nome
								+ (rotuloImune.isBlank() ? "" : " (" + rotuloImune + ")"));
			}
			boolean refletir = tipo == EfeitoReacaoImpacto.Tipo.REFLETIR;
			maquinaCombateNaval.reagirImpacto(escolha.indiceImpacto(), refletir);
			preparacao.removerCartaGloria(escolha.alvoId(), cartaId)
					.ifPresent(descartada -> descartarCartaGloria(escolha.alvoId(), descartada));
			String detalhe = refletir
					? nome + ": impacto de " + escolha.origemId() + " em " + escolha.alvoId() + " ("
							+ escolha.local().name() + ") cancelado e refletido ao atacante "
							+ escolha.origemId()
					: nome + ": impacto de " + escolha.origemId() + " em " + escolha.alvoId() + " ("
							+ escolha.local().name() + ") cancelado";
			ObjetoJson extra = ObjetoJson.builder()
					.put("nomeCarta", nome)
					.put("localImpacto", escolha.local().name())
					.put("origem", escolha.origemId())
					.put("impactoCancelado", true)
					.put("impactoRefletido", refletir)
					.build();
			registrarResolucaoGloria(escolha.alvoId(), gloria,
					new ResultadoEfeitoGloria(false, detalhe, extra));
			estadoRumores.registrarUsoGloria(new UsoGloria(escolha.alvoId(), carta,
					gloria.efeitoCodigo(), detalhe, extra));
			registrarEventoCombate(escolha.alvoId(), "COMBATE_REACAO_GLORIA", detalhe);
			registrarMensagemPrivada(escolha.alvoId(), detalhe);
		}
		continuarCombate();
	}

	/**
	 * Executa a decisão de recarga rápida após impactos de canhão recém-causados:
	 * valida a carta e a capacidade, rola 1 dado por impacto recém-causado
	 * (limitado a 5), consome a carta, enfileira um novo impacto com nova
	 * localização por sucesso (sem encadear nova recarga) e registra resolução,
	 * evento público e mensagem privada. A recusa consome apenas a pendência.
	 */
	private void executarCombateRecargaRapida(
			ContinuacaoDecisao.ContinuacaoCombateRecargaRapida escolha, String opcao) {
		RecargaPendente recarga = new RecargaPendente(escolha.origemId(), escolha.alvoId(),
				escolha.impactosCausados());
		Optional<RecargaPendente> atual = maquinaCombateNaval.recargaPendenteAtual();
		if (atual.isEmpty() || !atual.get().equals(recarga)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Não há recarga rápida pendente para esta decisão");
		}
		if (opcao != null && !opcao.isBlank() && !OPCAO_NAO_USAR.equals(opcao)) {
			String[] partes = opcao.split("@", 2);
			if (partes.length != 2 || !EfeitoRecargaRapida.OPCAO_GERAR_IMPACTOS.equals(partes[1])) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção de recarga rápida inválida: " + opcao);
			}
			String cartaId = partes[0];
			Carta carta = preparacao == null ? null
					: preparacao.cartasGloria(escolha.origemId()).stream()
							.filter(item -> item.id().equals(cartaId)).findFirst().orElse(null);
			if (carta == null) {
				throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + cartaId)
						.comContexto("carta", cartaId)
						.paraRegraJogoException();
			}
			Gloria gloria = new Gloria(carta);
			Optional<EfeitoRecargaRapida> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoRecargaRapida.class);
			if (capacidade.isEmpty() || !capacidade.get().podeUsarEm(ContextoUso.COMBATE_NAVAL)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Carta não pode executar recarga rápida neste combate: " + cartaId);
			}
			int dados = capacidade.get().dadosRecarga(escolha.impactosCausados());
			if (dados <= 0) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Recarga rápida sem impactos de canhão recém-causados: " + cartaId);
			}
			Rolagem rolagem = dado.rolar(dados);
			int sucessos = rolagem.sucessos();
			String faces = facesDaRolagem(rolagem);
			String nome = nomeCartaGloria(gloria);
			preparacao.removerCartaGloria(escolha.origemId(), cartaId)
					.ifPresent(descartada -> descartarCartaGloria(escolha.origemId(), descartada));
			List<LocalizacaoDano.RolagemLocal> locais = maquinaCombateNaval.concluirRecargaPendente(recarga,
					sucessos);
			String locaisTexto = locais.stream()
					.map(local -> local.escolhaDoAlvo() ? "escolha do alvo" : local.local().name())
					.collect(java.util.stream.Collectors.joining(", "));
			String detalhe = sucessos <= 0
					? nome + ": " + dados + " dado(s) rolado(s) [" + faces
							+ "]; 0 sucesso(s) — nenhum novo impacto gerado"
					: nome + ": " + dados + " dado(s) rolado(s) [" + faces + "]; " + sucessos
							+ " sucesso(s) — " + sucessos + " novo(s) impacto(s) em "
							+ escolha.alvoId() + " com nova localização: " + locaisTexto;
			ObjetoJson extra = ObjetoJson.builder()
					.put("nomeCarta", nome)
					.put("dadosRolados", BigDecimal.valueOf(dados))
					.put("faces", faces)
					.put("sucessos", BigDecimal.valueOf(sucessos))
					.put("impactosCausados", BigDecimal.valueOf(escolha.impactosCausados()))
					.put("impactosGerados", BigDecimal.valueOf(sucessos))
					.put("novasLocalizacoes", locaisTexto)
					.put("alvo", escolha.alvoId())
					.build();
			registrarResolucaoGloria(escolha.origemId(), gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
			estadoRumores.registrarUsoGloria(new UsoGloria(escolha.origemId(), carta,
					gloria.efeitoCodigo(), detalhe, extra));
			registrarEventoCombate(escolha.origemId(), "COMBATE_RECARGA_RAPIDA", detalhe);
			registrarMensagemPrivada(escolha.origemId(), detalhe);
		} else {
			maquinaCombateNaval.consumirRecargaPendente();
		}
		continuarCombate();
	}

	/**
	 * Abre a janela de recarga rápida para um participante que causou impactos de
	 * canhão. Sem carta elegível, consome a pendência e retoma o fluxo.
	 */
	private void abrirJanelaRecargaRapida(PassoCombate.PedidoDecisaoRecargaRapida pedido) {
		RecargaPendente recarga = pedido.recarga();
		List<RecargaRapidaDisponivel> disponiveis = recargasRapidasDisponiveis(recarga.origemId(),
				recarga.impactosCausados());
		if (disponiveis.isEmpty()) {
			maquinaCombateNaval.consumirRecargaPendente();
			continuarCombate();
			return;
		}
		List<String> opcoes = new ArrayList<>();
		List<String> nomes = new ArrayList<>();
		for (RecargaRapidaDisponivel disponivel : disponiveis) {
			opcoes.add(disponivel.carta().id() + "@" + EfeitoRecargaRapida.OPCAO_GERAR_IMPACTOS);
			nomes.add(nomeCartaGloria(disponivel.gloria()));
		}
		opcoes.add(OPCAO_NAO_USAR);
		int dados = disponiveis.get(0).capacidade().dadosRecarga(recarga.impactosCausados());
		String descricao = String.join(", ", nomes) + ": após causar " + recarga.impactosCausados()
				+ " impacto(s) de canhão, rolar " + dados + " dado(s) para gerar novos impactos em "
				+ recarga.alvoId() + " com nova localização? Cada sucesso gera 1 novo impacto; a carta é descartada ao confirmar.";
		String idDecisao = DECISAO_COMBATE_RECARGA_RAPIDA + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, recarga.origemId(), descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateRecargaRapida(recarga.origemId(), recarga.alvoId(),
						recarga.impactosCausados()),
				new ValidadorDecisao.ValidadorCombateParticipante(recarga.origemId(), false),
				AposResolver.NENHUM);
	}

	private record RecargaRapidaDisponivel(Carta carta, Gloria gloria, EfeitoRecargaRapida capacidade) {
	}

	/**
	 * Lista cartas em mão do participante com capacidade {@link EfeitoRecargaRapida}
	 * aplicável aos impactos de canhão recém-causados.
	 */
	private List<RecargaRapidaDisponivel> recargasRapidasDisponiveis(String jogadorId, int impactosCausados) {
		List<RecargaRapidaDisponivel> disponiveis = new ArrayList<>();
		if (preparacao == null || jogadorId == null || !jogadores.contains(jogadorId)
				|| preparacao.cartasGloria(jogadorId).size() > limiteMaoGloria(jogadorId)) {
			return disponiveis;
		}
		for (Carta carta : preparacao.cartasGloria(jogadorId)) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel() || !gloria.podeSerUsadaEm(ContextoUso.COMBATE_NAVAL)) {
				continue;
			}
			Optional<EfeitoRecargaRapida> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoRecargaRapida.class);
			if (capacidade.isEmpty() || !capacidade.get().podeUsarEm(ContextoUso.COMBATE_NAVAL)
					|| capacidade.get().dadosRecarga(impactosCausados) <= 0) {
				continue;
			}
			disponiveis.add(new RecargaRapidaDisponivel(carta, gloria, capacidade.get()));
		}
		return disponiveis;
	}

	/**
	 * Executa a decisão de cancelamento de impacto pelo especialista no combate
	 * naval: valida a capacidade, o local e o uso único da batalha, marca o
	 * impacto como cancelado na máquina e registra evento público e mensagem
	 * privada.
	 */
	private void executarCombateMitigacaoImpactoEspecialista(
			ContinuacaoDecisao.ContinuacaoCombateMitigacaoImpactoEspecialista escolha, String opcao) {
		if (OPCAO_USAR_ESPECIALISTA_IMPACTO.equals(opcao)) {
			boolean disponivel = !estadoCombateNaval.especialistasImpactoUsados()
					.contains(escolha.jogadorId())
					&& mitigacaoImpactoEspecialistaDe(escolha.jogadorId(), escolha.local(),
							ContextoUso.COMBATE_NAVAL).isPresent();
			if (!disponivel) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						escolha.nomeEspecialista() + " não pode cancelar outro impacto nesta batalha");
			}
			ImpactoPendente imp = maquinaCombateNaval.cancelarImpactoPorEspecialista(
					escolha.indiceImpacto(), escolha.nomeEspecialista());
			String detalhe = escolha.nomeEspecialista() + ": impacto de " + imp.origemId + " em "
					+ imp.alvoId + " nos " + rotuloLocalImpacto(escolha.local())
					+ " cancelado (1 uso por batalha)";
			registrarEventoCombate(imp.alvoId, "COMBATE_ESPECIALISTA", detalhe);
			registrarMensagemPrivada(imp.alvoId, detalhe);
		}
		continuarCombate();
	}

	/**
	 * Executa a reação de glória escolhida à abordagem bem-sucedida do oponente:
	 * valida a carta, a capacidade {@link EfeitoEvitarAbordagem} e a exceção de
	 * Ganchos do abordador, marca a abordagem como cancelada na máquina, consome
	 * a carta e registra resolução, evento público e mensagem privada. O combate
	 * naval continua na rodada seguinte.
	 */
	private void executarCombateEvitarAbordagem(
			ContinuacaoDecisao.ContinuacaoCombateEvitarAbordagem escolha, String opcao) {
		if (opcao != null && !opcao.isBlank() && !OPCAO_NAO_USAR.equals(opcao)) {
			String[] partes = opcao.split("@", 2);
			if (partes.length != 2 || !OPCAO_TIPO_CANCELAR_ABORDAGEM.equals(partes[1])) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção de cancelamento de abordagem inválida: " + opcao);
			}
			String cartaId = partes[0];
			Carta carta = preparacao == null || escolha.alvoId() == null ? null
					: preparacao.cartasGloria(escolha.alvoId()).stream()
							.filter(item -> item.id().equals(cartaId)).findFirst().orElse(null);
			if (carta == null) {
				throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + cartaId)
						.comContexto("carta", cartaId)
						.paraRegraJogoException();
			}
			Gloria gloria = new Gloria(carta);
			Optional<EfeitoEvitarAbordagem> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoEvitarAbordagem.class);
			if (capacidade.isEmpty()
					|| !capacidade.get().podeEvitarAbordagemEm(ContextoUso.COMBATE_NAVAL)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Carta não pode evitar a abordagem: " + cartaId);
			}
			if (escolha.abordadorUsouGanchos() && capacidade.get().impedidoPorGanchosDoAbordador()) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Cancelamento da abordagem impedido: o abordador usou Ganchos");
			}
			maquinaCombateNaval.cancelarAbordagem();
			preparacao.removerCartaGloria(escolha.alvoId(), cartaId)
					.ifPresent(descartada -> descartarCartaGloria(escolha.alvoId(), descartada));
			String nome = nomeCartaGloria(gloria);
			String detalhe = nome + ": abordagem de " + escolha.abordadorId() + " contra "
					+ escolha.alvoId() + " cancelada; o combate naval continua";
			ObjetoJson extra = ObjetoJson.builder()
					.put("nomeCarta", nome)
					.put("abordagemCancelada", true)
					.put("abordador", escolha.abordadorId())
					.put("alvo", escolha.alvoId())
					.build();
			registrarResolucaoGloria(escolha.alvoId(), gloria,
					new ResultadoEfeitoGloria(false, detalhe, extra));
			estadoRumores.registrarUsoGloria(new UsoGloria(escolha.alvoId(), carta,
					gloria.efeitoCodigo(), detalhe, extra));
			registrarEventoCombate(escolha.alvoId(), "COMBATE_ABORDAGEM_CANCELADA", detalhe);
			registrarMensagemPrivada(escolha.alvoId(), detalhe);
		}
		continuarCombate();
	}

	/**
	 * Executa o ajuste de sucessos escolhido na disputa de Navegação com fuga:
	 * valida a carta e a capacidade {@link EfeitoAjusteSucessosNavegacao}, aplica
	 * o ajuste na máquina antes da resolução (adiciona 1 sucesso próprio ou
	 * remove 1 do oponente), consome a carta e registra resolução, evento público
	 * e mensagem privada com os sucessos antes/depois. A resolução da rodada
	 * ocorre uma única vez com os sucessos ajustados.
	 */
	private void executarCombateAjusteSucessosNavegacao(
			ContinuacaoDecisao.ContinuacaoCombateAjusteSucessosNavegacao escolha, String opcao) {
		if (opcao != null && !opcao.isBlank() && !OPCAO_NAO_USAR.equals(opcao)) {
			String[] partes = opcao.split("@", 2);
			if (partes.length != 2) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção de ajuste de sucessos inválida: " + opcao);
			}
			String cartaId = partes[0];
			EfeitoAjusteSucessosNavegacao.TipoAjuste tipo;
			try {
				tipo = EfeitoAjusteSucessosNavegacao.TipoAjuste.valueOf(partes[1]);
			} catch (IllegalArgumentException e) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Tipo de ajuste de sucessos inválido: " + partes[1]);
			}
			String jogadorId = escolha.jogadorId();
			String oponenteId = escolha.oponenteId();
			Carta carta = preparacao == null ? null
					: preparacao.cartasGloria(jogadorId).stream()
							.filter(item -> item.id().equals(cartaId)).findFirst().orElse(null);
			if (carta == null) {
				throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + cartaId)
						.comContexto("carta", cartaId)
						.paraRegraJogoException();
			}
			Gloria gloria = new Gloria(carta);
			Optional<EfeitoAjusteSucessosNavegacao> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoAjusteSucessosNavegacao.class);
			if (capacidade.isEmpty()
					|| !capacidade.get().podeAjustarEm(ContextoUso.COMBATE_NAVAL)
					|| !capacidade.get().tiposAjuste().contains(tipo)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Carta não pode ajustar os sucessos desta disputa: " + cartaId);
			}
			Combate combate = combateNaval();
			if (combate == null || (combate.acaoDe(combate.agressorId()) != Combate.Acao.FUGIR
					&& combate.acaoDe(combate.defensorId()) != Combate.Acao.FUGIR)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"A carta só pode ser usada após disputa de Navegação em que alguém fugiu");
			}
			int propriosAntes = combate.sucessosAjustados(jogadorId);
			int oponenteAntes = combate.sucessosAjustados(oponenteId);
			boolean adicionarProprio = tipo == EfeitoAjusteSucessosNavegacao.TipoAjuste.ADICIONAR_SUCESSO_PROPRIO;
			if (!adicionarProprio && oponenteAntes <= 0) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"O oponente não possui sucessos para remover");
			}
			maquinaCombateNaval.ajustarSucessosNavegacao(adicionarProprio ? jogadorId : oponenteId,
					adicionarProprio ? 1 : -1);
			int propriosDepois = combate.sucessosAjustados(jogadorId);
			int oponenteDepois = combate.sucessosAjustados(oponenteId);
			preparacao.removerCartaGloria(jogadorId, cartaId)
					.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
			String nome = nomeCartaGloria(gloria);
			String acao = adicionarProprio ? "1 sucesso próprio adicionado"
					: "1 sucesso do oponente removido";
			String detalhe = nome + ": " + acao + " na disputa de Navegação (sucessos: você "
					+ propriosAntes + "→" + propriosDepois + ", oponente " + oponenteAntes + "→"
					+ oponenteDepois + ")";
			ObjetoJson extra = ObjetoJson.builder()
					.put("nomeCarta", nome)
					.put("opcao", tipo.name())
					.put("jogador", jogadorId)
					.put("oponente", oponenteId)
					.put("sucessosPropiosAntes", BigDecimal.valueOf(propriosAntes))
					.put("sucessosPropiosDepois", BigDecimal.valueOf(propriosDepois))
					.put("sucessosOponenteAntes", BigDecimal.valueOf(oponenteAntes))
					.put("sucessosOponenteDepois", BigDecimal.valueOf(oponenteDepois))
					.build();
			registrarResolucaoGloria(jogadorId, gloria,
					new ResultadoEfeitoGloria(false, detalhe, extra));
			estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, carta, gloria.efeitoCodigo(),
					detalhe, extra));
			registrarEventoCombate(jogadorId, "COMBATE_AJUSTE_SUCESSOS_GLORIA", detalhe);
			registrarMensagemPrivada(jogadorId, detalhe);
		}
		continuarCombate();
	}

	private void executarValidador(ValidadorDecisao validador, String idDecisao, String opcaoEscolhida,
			String jogadorId, long sequencia) {
		if (validador == null) {
			return;
		}
		switch (validador) {
			case ValidadorDecisao.Nenhum ignored -> {
			}
			case ValidadorDecisao.ExigirOpcao ignored -> exigirOpcaoEscolhida(idDecisao, opcaoEscolhida,
					jogadorId, sequencia);
			case ValidadorDecisao.Legado legado -> {
				exigirOpcaoEscolhida(idDecisao, opcaoEscolhida, jogadorId, sequencia);
				try {
					legado.validador().accept(opcaoEscolhida);
				} catch (RegraJogoException e) {
					throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
				}
			}
			case ValidadorDecisao.ValidadorMercanteAtaquePossivel validadorMercante ->
				executarValidadorMercanteAtaquePossivel(validadorMercante, idDecisao, opcaoEscolhida, jogadorId,
						sequencia);
			case ValidadorDecisao.ValidadorMercanteGloriaNavegacao validadorNavegacao ->
				executarValidadorMercanteGloriaNavegacao(validadorNavegacao, idDecisao, opcaoEscolhida, jogadorId,
						sequencia);
			case ValidadorDecisao.ValidadorMercanteGloriaIcones validadorIcones ->
				executarValidadorMercanteGloriaIcones(validadorIcones, idDecisao, opcaoEscolhida, jogadorId,
						sequencia);
			case ValidadorDecisao.ValidadorMercanteCarga validadorCarga ->
				executarValidadorMercanteCarga(validadorCarga, idDecisao, opcaoEscolhida, jogadorId, sequencia);
			case ValidadorDecisao.ValidadorCombateParticipante validadorCombate ->
				executarValidadorCombateParticipante(validadorCombate, idDecisao, opcaoEscolhida, jogadorId,
						sequencia);
			case ValidadorDecisao.ValidadorCombateGloriaNavegacao validadorNaval ->
				executarValidadorCombateGloriaNavegacao(validadorNaval, idDecisao, opcaoEscolhida, jogadorId,
						sequencia);
			case ValidadorDecisao.ValidadorCombateGloriaDados validadorDados ->
				executarValidadorCombateGloriaDados(validadorDados, idDecisao, opcaoEscolhida, jogadorId,
						sequencia);
		}
	}

	private void executarValidadorCombateParticipante(
			ValidadorDecisao.ValidadorCombateParticipante validador, String idDecisao, String opcaoEscolhida,
			String jogadorId, long sequencia) {
		validarComRejeicao(idDecisao, opcaoEscolhida, jogadorId, sequencia,
				() -> validarDecisaoParticipante(validador.participanteId(), opcaoEscolhida,
						validador.acaoDeCombate()));
	}

	private void executarValidadorCombateGloriaNavegacao(
			ValidadorDecisao.ValidadorCombateGloriaNavegacao validador, String idDecisao, String opcaoEscolhida,
			String jogadorId, long sequencia) {
		validarComRejeicao(idDecisao, opcaoEscolhida, jogadorId, sequencia, () -> {
			if (!validador.opcoes().contains(opcaoEscolhida)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção inválida para rerrolagem naval: " + opcaoEscolhida);
			}
		});
	}

	private void executarValidadorCombateGloriaDados(ValidadorDecisao.ValidadorCombateGloriaDados validador,
			String idDecisao, String opcaoEscolhida, String jogadorId, long sequencia) {
		validarComRejeicao(idDecisao, opcaoEscolhida, jogadorId, sequencia, () -> {
			if (!OPCAO_NAO_USAR.equals(opcaoEscolhida) && !ACAO_USAR_CARTA_GLORIA.equals(opcaoEscolhida)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção inválida para rerrolagem naval: " + opcaoEscolhida);
			}
			if (ACAO_USAR_CARTA_GLORIA.equals(opcaoEscolhida)
					&& preparacao.cartasGloria(validador.jogadorId()).stream()
							.noneMatch(carta -> carta.id().equals(validador.cartaId()))) {
				throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + validador.cartaId())
						.comContexto("carta", validador.cartaId())
						.paraRegraJogoException();
			}
		});
	}

	private void executarValidadorMercanteAtaquePossivel(ValidadorDecisao.ValidadorMercanteAtaquePossivel validador,
			String idDecisao, String opcaoEscolhida, String jogadorId, long sequencia) {
		validarComRejeicao(idDecisao, opcaoEscolhida, jogadorId, sequencia, () -> {
			if (OPCAO_ATACAR_MERCANTE.equals(opcaoEscolhida)) {
				validarAtaqueMercantePossivel(validador.jogadorId());
			}
		});
	}

	private void executarValidadorMercanteGloriaNavegacao(
			ValidadorDecisao.ValidadorMercanteGloriaNavegacao validador, String idDecisao, String opcaoEscolhida,
			String jogadorId, long sequencia) {
		validarComRejeicao(idDecisao, opcaoEscolhida, jogadorId, sequencia, () -> {
			if (!validador.opcoes().contains(opcaoEscolhida)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção inválida para rerrolagem de navegação: " + opcaoEscolhida);
			}
			if (!OPCAO_NAO_USAR.equals(opcaoEscolhida)
					&& !OPCAO_ESPECIALISTA_NAVEGACAO.equals(opcaoEscolhida)
					&& preparacao.cartasGloria(validador.jogadorId()).stream()
							.noneMatch(carta -> carta.id().equals(opcaoEscolhida))) {
				throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
						"Carta de glória não pertence ao jogador: " + opcaoEscolhida)
						.comContexto("carta", opcaoEscolhida)
						.paraRegraJogoException();
			}
		});
	}

	private void executarValidadorMercanteGloriaIcones(ValidadorDecisao.ValidadorMercanteGloriaIcones validador,
			String idDecisao, String opcaoEscolhida, String jogadorId, long sequencia) {
		validarComRejeicao(idDecisao, opcaoEscolhida, jogadorId, sequencia, () -> {
			if (!validador.opcoes().contains(opcaoEscolhida)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção inválida para cancelar ícone: " + opcaoEscolhida);
			}
			if (!OPCAO_NAO_USAR.equals(opcaoEscolhida)) {
				String cartaId = opcaoEscolhida.substring(0, opcaoEscolhida.indexOf('@'));
				if (preparacao.cartasGloria(validador.jogadorId()).stream()
						.noneMatch(carta -> carta.id().equals(cartaId))) {
					throw ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
							"Carta de glória não pertence ao jogador: " + cartaId)
							.comContexto("carta", cartaId)
							.paraRegraJogoException();
				}
			}
		});
	}

	private void executarValidadorMercanteCarga(ValidadorDecisao.ValidadorMercanteCarga validador, String idDecisao,
			String opcaoEscolhida, String jogadorId, long sequencia) {
		validarComRejeicao(idDecisao, opcaoEscolhida, jogadorId, sequencia,
				() -> validarOperacaoCarga(validador.idsCartas(), opcaoEscolhida));
	}

	private void validarComRejeicao(String idDecisao, String opcaoEscolhida, String jogadorId, long sequencia,
			Runnable validacao) {
		exigirOpcaoEscolhida(idDecisao, opcaoEscolhida, jogadorId, sequencia);
		try {
			validacao.run();
		} catch (RegraJogoException e) {
			throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
		}
	}

	private void exigirOpcaoEscolhida(String idDecisao, String opcaoEscolhida, String jogadorId,
			long sequencia) {
		if (opcaoEscolhida == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"Decisão " + idDecisao + " exige a opção escolhida");
		}
	}

	private void executarAposResolver(AposResolver aposResolver) {
		if (aposResolver == null || encerrada || decisaoEmAberto != null) {
			return;
		}
		Runnable retomadaCombate = aoTerminarCombate;
		if (retomadaCombate != null && (combateNaval() == null || combateNaval().encerrado())) {
			aoTerminarCombate = null;
			retomadaCombate.run();
			if (encerrada || decisaoEmAberto != null) {
				return;
			}
		}
		switch (aposResolver) {
			case AposResolver.Nenhum ignored -> {
			}
			case AposResolver.AvancarTurnoSeSemAcoes ignored -> avancarTurnoSeSemAcoes();
			case AposResolver.ProcessarProximosEncontrosNpc ignored -> processarProximosEncontrosNpc();
			case AposResolver.ConcluirRodadaEIniciarTurnos concluir -> concluirRodadaEIniciarTurnos(
					concluir.rodada(), concluir.evento());
		}
	}

	/**
	 * Resolve a decisão pendente em aberto sem opção escolhida (fechamento
	 * programático), executando a continuação e o pós-resolver associados.
	 * Exige que o jogador seja o dono e que o id corresponda à decisão atual.
	 *
	 * @param idDecisao identificação da decisão pendente
	 * @param jogadorId jogador que resolve a decisão
	 * @throws RegraJogoException se não houver decisão com esse id ou o jogador
	 * não for o dono
	 */
	public synchronized void resolverDecisao(String idDecisao, String jogadorId) {
		validarJogador(jogadorId);
		DecisaoPendente decisaoAtual = decisaoPendenteAtual();
		if (decisaoAtual == null || !decisaoAtual.id().equals(idDecisao)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Não existe decisão pendente com identificação " + idDecisao);
		}
		if (!decisaoAtual.jogadorId().equals(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Somente " + decisaoAtual.jogadorId() + " pode resolver esta decisão");
		}
		// Fecha a decisão antes de rodar a continuação para permitir encadeamento.
		SolicitacaoDecisao solicitacao = decisaoEmAberto;
		decisaoEmAberto = null;
		versao++;
		if (solicitacao != null) {
			executarContinuacao(solicitacao.continuacao(), "", List.of());
			executarAposResolver(solicitacao.aposResolver());
		}
	}

	/**
	 * Define o documento de estado privado do jogador (cópia defensiva); nulo
	 * equivale a objeto vazio. Consumido apenas pela visão privada do dono.
	 */
	public synchronized void definirEstadoPrivado(String jogadorId, ObjetoJson privado) {
		validarJogador(jogadorId);
		estadosPrivados.put(jogadorId, privado == null ? ObjetoJson.empty() : privado.copia());
		versao++;
	}

	/**
	 * Visão completa autorizada do jogador: estado público da mesa mais os dados
	 * privados exclusivos do próprio jogador. Sincroniza o andamento com a
	 * preparação antes de projetar.
	 *
	 * @throws RegraJogoException se o jogador não pertencer à partida
	 */
	public synchronized VisaoJogador visaoPara(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		return Projecoes.atual().visaoJogador(acessoVisao(), jogadorId);
	}

	/**
	 * Visão pública calculada no servidor: idêntica para todos os participantes
	 * e sem dados privados de qualquer jogador.
	 */
	public synchronized VisaoPublica visaoPublicaPara(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		return Projecoes.atual().visaoPublica(acessoVisao(), jogadorId);
	}

	/** Ponte somente-leitura do estado da partida para as projeções da aplicação. */
	public synchronized AcessoVisao acessoVisao() {
		return new AcessoVisao(this);
	}

	/**
	 * Visão privada calculada exclusivamente para o destinatário.
	 */
	public synchronized VisaoPrivada visaoPrivadaPara(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		return Projecoes.atual().visaoPrivada(acessoVisao(), jogadorId);
	}

	private String fasePublica() {
		if (encerrada) {
			return "ENCERRADA";
		}
		return preparacao == null ? "EM_ANDAMENTO" : preparacao.fase().name();
	}

	private void sincronizarAndamentoComPreparacao() {
		if (preparacao == null || !preparacao.revelada() || encerrada) {
			return;
		}
		for (String jogador : jogadores) {
			PosicaoNavio posicao = frota.posicaoOuInicial(jogador, () -> posicaoInicialDe(jogador));
			if (posicao.emPorto()) {
				revelarModificacaoDoPorto(posicao.portoId());
			}
		}
		aplicarEfeitosIniciaisDeHabilidade();
		sincronizarMissoes();
		if (rodadaAtual == null) {
			iniciarNovaRodada();
		}
	}

	private List<String> ordemDeTurnos() {
		String primeiro = preparacao == null ? null : preparacao.primeiroJogador();
		int inicio = primeiro == null ? 0 : Math.max(0, jogadores.indexOf(primeiro));
		List<String> ordem = new ArrayList<>(jogadores.size());
		for (int i = 0; i < jogadores.size(); i++) {
			ordem.add(jogadores.get((inicio + i) % jogadores.size()));
		}
		return ordem;
	}

	/** Substitui a aleatoriedade usada em sorteios e baralhamentos (nulo volta ao dado padrão). */
	public synchronized void definirAleatoriedade(Aleatoriedade aleatoriedade) {
		this.aleatoriedadeExplicita = aleatoriedade;
	}

	/** Ativa o modo teste: eventos escolhidos manualmente e cartas adicionadas ao inventário. */
	public synchronized void definirModoTeste(boolean ativo) {
		harnessModoTeste.definir(ativo);
	}

	public synchronized boolean modoTeste() {
		return harnessModoTeste.ativo();
	}

	private Aleatoriedade aleatoriedade() {
		if (aleatoriedadeExplicita != null) {
			return aleatoriedadeExplicita;
		}
		return preparacao == null ? Aleatoriedade.deProducao() : preparacao.aleatoriedade();
	}

	public synchronized Optional<com.dsg.nexusmod.mermar.dominio.Evento> eventoAtual() {
		if (rodadaAtual == null || rodadaAtual.evento() == null) {
			return Optional.empty();
		}
		return Optional.of(new com.dsg.nexusmod.mermar.dominio.Evento(rodadaAtual.evento()));
	}

	public synchronized List<com.dsg.nexusmod.mermar.dominio.Evento> eventosAtivos() {
		return estadoEventos.eventosAtivos();
	}

	public synchronized List<ResolucaoEvento> resolucoesEvento() {
		return estadoEventos.resolucoes();
	}

	public synchronized Optional<ResolucaoEvento> ultimaResolucaoEvento() {
		return estadoEventos.ultimaResolucao();
	}

	private List<com.dsg.nexusmod.mermar.dominio.Evento> eventosVigentes() {
		return estadoEventos.eventosVigentes();
	}

	private String jogadorControladorNavioEspanhol(Npc npc) {
		for (String jogador : ordemDeTurnos()) {
			if (capitaesMortos.contains(jogador)) {
				continue;
			}
			Optional<HabilidadeAtiva<ControlarNavioEspanholHabilidade>> ativa = habilidadeAtiva(jogador,
					ControlarNavioEspanholHabilidade.class);
			if (ativa.isEmpty()) {
				continue;
			}
			if (ativa.get().estrategia().podeControlar(contextoHabilidadeCapitao, jogador,
					ativa.get().habilidade(), npc)) {
				return jogador;
			}
		}
		return null;
	}

	private List<String> opcoesControleNpcEspanhol(String origem) {
		List<String> opcoes = new ArrayList<>();
		ZonaMaritima zona = tabuleiro == null ? null : tabuleiro.zona(origem);
		if (zona != null) {
			for (String adjacente : zona.adjacentes()) {
				if (!adjacente.equals(origem) && tabuleiro.zona(adjacente) != null) {
					opcoes.add(adjacente);
				}
			}
		}
		opcoes.add(OPCAO_CANCELAR_MOVIMENTO);
		return opcoes;
	}

	private void abrirDecisaoControleNpcEspanhol(String controlador, Npc npc, String origem,
			ContinuacaoDecisao continuacao) {
		String idDecisao = "NPC_ESPANHOL_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, controlador,
				"Habilidade do capitão " + HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL
						+ ": escolher direção alternativa ou cancelar o movimento do navio espanhol "
						+ npc.id() + " em " + origem,
				opcoesControleNpcEspanhol(origem), continuacao, AposResolver.NENHUM);
	}

	private void processarAtivacoesDoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento, Carta cartaEvento,
			int indice, List<String> resultado, Rodada rodada) {
		if (evento == null || indice >= evento.ativacoes().size()) {
			concluirAtivacoesDoEvento(evento, cartaEvento, resultado, rodada);
			return;
		}
		AtivacaoNpc ativacao = evento.ativacoes().get(indice);
		Npc npc = estadoNpcs.porChave(ativacao.chaveNpc()).orElse(null);
		if (npc == null) {
			processarAtivacoesDoEvento(evento, cartaEvento, indice + 1, resultado, rodada);
			return;
		}
		String controlador = jogadorControladorNavioEspanhol(npc);
		if (controlador != null && tabuleiro != null) {
			String origem = npc.zonaId();
			abrirDecisaoControleNpcEspanhol(controlador, npc, origem,
					new ContinuacaoDecisao.ContinuacaoNpcEspanhol(controlador, npc.id(), origem, evento,
							indice, resultado, rodada));
			return;
		}
		ResultadoAtivacaoNpc movimentacao = ativarNpcPorChaveInterno(ativacao.chaveNpc(), ativacao.direcao());
		if (movimentacao != null) {
			resultado.add(movimentacao.npcId() + ":" + movimentacao.zonaDestino());
		}
		processarAtivacoesDoEvento(evento, cartaEvento, indice + 1, resultado, rodada);
	}

	private void concluirAtivacoesDoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento, Carta cartaEvento,
			List<String> ativacoes, Rodada rodada) {
		ganchos.ativarNpcs(this, rodada.numero(), cartaEvento);
		rodada.registrarEtapa(Rodada.Etapa.ATIVAR_NPCS, String.join(",", ativacoes));
		resolverEventoDaRodada(evento, ativacoes);
		Optional<JanelaSuspensao> suspensao = ganchos.resolverEvento(this, rodada.numero(), cartaEvento);
		if (suspensao.isPresent()) {
			abrirSuspensaoDeGancho(suspensao.get(), AposResolver.concluirRodadaEIniciarTurnos(rodada, cartaEvento));
			return;
		}
		concluirRodadaEIniciarTurnos(rodada, cartaEvento);
	}

	private List<String> ativarNpcsDoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		List<String> resultado = new ArrayList<>();
		if (evento == null) {
			return resultado;
		}
		for (AtivacaoNpc ativacao : evento.ativacoes()) {
			Npc npc = estadoNpcs.porChave(ativacao.chaveNpc()).orElse(null);
			if (npc == null) {
				continue;
			}
			// Ativação disparada dentro do efeito do evento (ex.: Muito quieto): o efeito
			// em andamento não pode ser suspenso por uma decisão de habilidade.
			ResultadoAtivacaoNpc movimentacao = ativarNpcPorChaveInterno(ativacao.chaveNpc(), ativacao.direcao(),
					false);
			if (movimentacao != null) {
				resultado.add(movimentacao.npcId() + ":" + movimentacao.zonaDestino());
			}
		}
		return resultado;
	}

	private void resolverEventoDaRodada(com.dsg.nexusmod.mermar.dominio.Evento evento, List<String> ativacoes) {
		if (evento == null) {
			return;
		}
		List<String> ativacoesRegistradas = ativacoes == null ? List.of() : List.copyOf(ativacoes);
		estadoEventos.adicionarEventoDaRodadaSeAusente(evento);
		if (!evento.efeitoProvisorioAplicavel()) {
			estadoEventos.registrarResolucao(new ResolucaoEvento(evento.id(), evento.efeitoCodigo(),
					evento.momento(), evento.confirmado(), true, false, evento.manter(),
					"Carta de evento " + evento.id() + " sem dados estruturados para efeito provisório; bloqueado",
					ativacoesRegistradas));
			return;
		}
		ResultadoEfeito efeito = aplicarEfeitoEvento(evento);
		estadoEventos.registrarResolucao(new ResolucaoEvento(evento.id(), evento.efeitoCodigo(),
				evento.momento(), evento.confirmado(), efeito.placeholderBloqueado(), efeito.aplicado(),
				evento.manter(), efeito.detalhe(), ativacoesRegistradas));
	}

	private ResultadoEfeito aplicarEfeitoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		String codigo = evento.efeitoCodigo();
		if (evento.entradaNpc().isPresent() || EfeitoCarta.NPC_ENTRADA.equals(codigo)) {
			codigo = EfeitoCarta.NPC_ENTRADA;
		} else if (codigo == null || codigo.isBlank()) {
			return new ResultadoEfeito(false, true,
					"Evento " + evento.id() + " sem código de efeito estruturado");
		}
		String codigoEfeito = codigo;
		return RegistroEfeitos.PADRAO.evento().obter(codigoEfeito)
				.map(efeito -> efeito.aplicar(new ContextoEfeitoPartida(this), evento))
				.orElseGet(() -> new ResultadoEfeito(false, false,
						"Efeito de evento não implementado nesta fase: " + codigoEfeito));
	}

	private String portoDoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		String porto = evento.parametro("porto");
		if (porto == null || porto.isBlank()) {
			porto = evento.local();
		}
		return porto == null || porto.isBlank() ? null : porto.trim();
	}

	private void aplicarInicioDeTurno(String jogadorId) {
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao == null) {
			return;
		}
		for (com.dsg.nexusmod.mermar.dominio.Evento evento : eventosVigentes()) {
			if (EfeitoCarta.ATAQUE_SAN_JUAN.equals(evento.efeitoCodigo())) {
				String portoId = portoDoEvento(evento);
				Porto porto = tabuleiro == null || portoId == null ? null : tabuleiro.porto(portoId);
				if (porto != null && posicao.emPorto() && posicao.portoId().equals(portoId)) {
					PosicaoNavio destino = PosicaoNavio.noMar(porto.zonaId());
					frota.moverPara(jogadorId, destino);
					posicao = destino;
					registrarEventoPublico(jogadorId, "EVENTO",
							"Ataque em San Juan: capitão deslocado do porto " + portoId + " para o mar da zona "
									+ porto.zonaId());
				}
			}
			if (EfeitoCarta.PRAGA.equals(evento.efeitoCodigo()) && posicao.emPorto()
					&& portaBloqueadaPorPraga(posicao.portoId())) {
				if (jogadorImuneAEfeito(jogadorId, EfeitoCarta.PRAGA)) {
					String rotulo = rotuloEspecialistaImune(jogadorId, EfeitoCarta.PRAGA);
					String portoNome = nomePorto(posicao.portoId());
					String detalhe = "Praga: " + rotulo + " manteve a tripulação protegida no porto bloqueado "
							+ portoNome + " (imunidade)";
					registrarEventoPublico(jogadorId, "EVENTO", detalhe);
					registrarMensagemPrivada(jogadorId, detalhe);
					registrarFeedbackEvento(new FeedbackEvento("FB" + (++proximoIdFeedback), "PRAGA", "Praga",
							"Praga: " + rotulo + " protegeu a tripulação de " + jogadorId
									+ " no porto bloqueado " + portoNome + ".",
							jogadorId, "", null, 0, true, List.of(), List.of(),
							"IMUNE à Praga — nenhum impacto em tripulação", List.of(jogadorId)));
				} else if (tripulacaoAtualDe(jogadorId) <= 0) {
					registrarEventoPublico(jogadorId, "EVENTO",
							"Praga: tripulação já destruída no porto bloqueado " + posicao.portoId()
									+ "; impacto sem redução adicional");
				} else {
					aplicarUmPontoDanoTripulacaoJogador(jogadorId);
					registrarEventoPublico(jogadorId, "EVENTO",
							"Praga: impacto em tripulação no porto " + posicao.portoId());
				}
			}
		}
		int intensidade = intensidadeTempestadeAtual();
		if (intensidade > 0 && !posicao.emPorto() && turnoAtual != null) {
			if (ignoraTempestadesHabilidade(jogadorId) || ignoraTempestadesPorZona(jogadorId)) {
				registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO",
						HabilidadeCapitao.IGNORAR_TEMPESTADES + ": tempestade (intensidade " + intensidade
								+ ") ignorada; ações preservadas neste turno");
			} else {
				turnoAtual.reduzirAcoes(1);
				registrarEventoPublico(jogadorId, "TEMPESTADE",
						"Tempestade (intensidade " + intensidade + "): uma ação a menos neste turno");
			}
		}
		processarRecolhaGloriaDescartada(jogadorId);
		aplicarInicioTurnoMissao(jogadorId);
	}

	private int intensidadeTempestadeAtual() {
		int maior = 0;
		for (com.dsg.nexusmod.mermar.dominio.Evento evento : eventosVigentes()) {
			if (EfeitoCarta.TEMPESTADE.equals(evento.efeitoCodigo())) {
				maior = Math.max(maior, evento.parametroInteiro("intensidade", 0));
			}
		}
		return maior;
	}

	private void aplicarFimDeTurno(String jogadorId) {
		aplicarEspecialistasFimDeTurno(jogadorId);
		PosicaoNavio posicao = frota.posicao(jogadorId);
		int intensidade = intensidadeTempestadeAtual();
		if (posicao == null || posicao.emPorto() || intensidade <= 0) {
			return;
		}
		if (ignoraTempestadesHabilidade(jogadorId) || ignoraTempestadesPorZona(jogadorId)) {
			String detalhe = "Habilidade do capitão " + HabilidadeCapitao.IGNORAR_TEMPESTADES
					+ ": efeitos de fim de turno da tempestade (intensidade " + intensidade + ") ignorados";
			registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalhe);
			registrarMensagemPrivada(jogadorId, detalhe);
			return;
		}
		TestePericia teste = executarTestePericia(jogadorId, Pericia.NAVEGACAO, "TEMPESTADE");
		int impactos = Math.max(0, intensidade - teste.sucessos());
		List<String> locais = new ArrayList<>();
		for (int i = 0; i < impactos; i++) {
			LocalImpacto local = LocalImpacto.values()[aleatoriedade().proximoInt(LocalImpacto.values().length)];
			if (local != LocalImpacto.CASCO && localDestruido(jogadorId, local)) {
				local = LocalImpacto.CASCO;
			}
			if (local == LocalImpacto.TRIPULACAO) {
				aplicarUmPontoDanoTripulacaoJogador(jogadorId);
			} else {
				aplicarDano(jogadorId, local, 1);
			}
			locais.add(local.name());
		}
		String detalhe = "Fim de turno no mar durante tempestade: " + impactos + " impacto(s)"
				+ (locais.isEmpty() ? "" : " em " + String.join(", ", locais));
		registrarEventoPublico(jogadorId, "TEMPESTADE", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe + " (sucessos de Navegação: " + teste.sucessos() + ")");
		boolean escapou = impactos == 0;
		String descricao = "Tempestade (intensidade " + intensidade + "): " + (escapou
				? "o jogador " + jogadorId + " escapou sem sofrer dano"
				: "o jogador " + jogadorId + " sofreu " + impactos + " dano(s) em "
						+ String.join(", ", locais));
		registrarFeedbackEvento(new FeedbackEvento("FB" + (++proximoIdFeedback), "TEMPESTADE",
				"Tempestade", descricao, jogadorId, Pericia.NAVEGACAO.name(), teste, intensidade, escapou,
				locais, List.of(), "", List.of()));
	}

	private void registrarFeedbackEvento(FeedbackEvento feedback) {
		if (feedback == null) {
			return;
		}
		if (feedbackEventoPendente == null) {
			feedbackEventoPendente = feedback;
		} else {
			feedbackEventoFila.add(feedback);
		}
	}

	private FeedbackEvento criarFeedbackFalhaRastreioMercador(String jogadorId, String zonaId, String alvo,
			TestePericia teste) {
		String alvoTexto = alvo == null || alvo.isBlank() ? "MERCADOR-" + zonaId : alvo;
		String descricao = "O teste de RASTREAR contra o mercador " + alvoTexto
				+ " falhou; o mercador não foi revelado e a ação foi consumida.";
		return new FeedbackEvento("FB" + (++proximoIdFeedback), "RASTREIO_MERCADOR",
				"Rastreio de mercador falhou", descricao, jogadorId, Pericia.RASTREAR.name(), teste, 0,
				false, List.of(), List.of(), "FALHA no teste de RASTREAR — mercador não encontrado",
				List.of(jogadorId));
	}

	private void aplicarEspecialistasFimDeTurno(String jogadorId) {
		for (Especialista especialista : estadoRumores.especialistas(jogadorId)) {
			Optional<ReparoFimDeTurnoEspecialista> reparo = RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ReparoFimDeTurnoEspecialista.class);
			if (reparo.isPresent()
					&& reparo.get().repararFimDeTurno(contextoEspecialista, jogadorId, especialista)) {
				return;
			}
		}
	}

	/**
	 * Aciona os especialistas com passivo pós-batalha dos participantes que
	 * sobreviveram ao combate/ataque mercante. Sem estado temporário: o teste e a
	 * recuperação ocorrem imediatamente ao fim da batalha.
	 */
	private void aplicarEspecialistasPosBatalha(String... participantes) {
		if (preparacao == null || participantes == null || encerrada) {
			return;
		}
		Set<String> considerados = new LinkedHashSet<>();
		for (String participante : participantes) {
			if (participante == null || !jogadores.contains(participante)
					|| !considerados.add(participante) || capitaesMortos.contains(participante)) {
				continue;
			}
			for (Especialista especialista : new ArrayList<>(especialistasDe(participante))) {
				Optional<EfeitoPosBatalhaEspecialista> capacidade = RegistroEspecialistas.PADRAO
						.capacidade(especialista.tipo(), EfeitoPosBatalhaEspecialista.class);
				if (capacidade.isEmpty()
						|| !capacidade.get().disponivelNoPosBatalha(contextoEspecialista, participante,
								especialista)) {
					continue;
				}
				ResultadoPosBatalhaEspecialista resultado = capacidade.get()
						.aplicarNoPosBatalha(contextoEspecialista, participante, especialista);
				if (resultado != null) {
					registrarFeedbackPosBatalha(participante, resultado);
				}
			}
		}
	}

	private void registrarFeedbackPosBatalha(String jogadorId, ResultadoPosBatalhaEspecialista resultado) {
		TestePericia teste = resultado.teste();
		String textoResultado = resultado.recuperados() > 0
				? "Recuperou " + resultado.recuperados() + " tripulação(ões)"
				: "Nenhuma tripulação recuperada";
		boolean sucesso = resultado.recuperados() > 0 || (teste != null && teste.sucesso());
		registrarFeedbackEvento(new FeedbackEvento("FB" + (++proximoIdFeedback),
				"ESPECIALISTA_POS_BATALHA", resultado.nomeEspecialista() + " — pós-batalha",
				resultado.detalhe(), jogadorId, teste == null ? "" : teste.pericia().name(), teste, 0,
				sucesso, List.of(), List.of(), textoResultado, List.of(jogadorId)));
	}

	private void finalizarRodadaAtual() {
		int numero = rodadaAtual == null ? 0 : rodadaAtual.numero();
		for (EntradaNpc entrada : estadoNpcs.retirarEntradasAgendadasAte(numero)) {
			processarEntradaNpc(entrada);
		}
		for (com.dsg.nexusmod.mermar.dominio.Evento evento : estadoEventos.eventosDaRodada()) {
			if (evento.manter()) {
				estadoEventos.adicionarEventoAtivoSeAusente(evento);
			} else {
				if (preparacao != null) {
					preparacao.descartarCartaEvento(evento.carta());
				}
				List<Ficha> fichasPraga = estadoEventos.retirarDemandasPraga(evento.id());
				if (!fichasPraga.isEmpty() && preparacao != null) {
					preparacao.devolverFichasDemandaReserva(fichasPraga);
				}
				Nacao anterior = estadoEventos.retirarNacaoPortoAnterior(evento.id());
				if (anterior != null && tabuleiro != null) {
					String portoId = portoDoEvento(evento);
					if (portoId != null && tabuleiro.porto(portoId) != null) {
						tabuleiro.definirNacaoPorto(portoId, anterior);
					}
				}
			}
		}
		estadoEventos.limparEventosDaRodada();
	}

	/** Busca um NPC pelo identificador de instância. */
	public synchronized Optional<Npc> npcPorId(String npcId) {
		return estadoNpcs.porId(npcId);
	}

	/** Busca um NPC pela chave de tipo/categoria (primeiro da pilha). */
	public synchronized Optional<Npc> npcPorChave(String chave) {
		return estadoNpcs.porChave(chave);
	}

	/** Todos os NPCs ativos no tabuleiro. */
	public synchronized List<Npc> npcs() {
		return estadoNpcs.todos();
	}

	/** Pilha completa de NPCs de uma mesma chave. */
	public synchronized List<Npc> pilhaNpc(String chave) {
		return estadoNpcs.pilha(chave);
	}

	/**
	 * Insere um NPC no estado; quando há tabuleiro, exige que a zona exista.
	 * Publica o evento de entrada e incrementa a versão.
	 *
	 * @throws NullPointerException se {@code npc} for nulo
	 * @throws RegraJogoException se a zona do NPC não existir no tabuleiro
	 */
	public synchronized void inserirNpc(Npc npc) {
		Objects.requireNonNull(npc, "NPC é obrigatório");
		if (tabuleiro != null && tabuleiro.zona(npc.zonaId()) == null) {
			throw new RegraJogoException(RegraJogoException.EVENTO_INVALIDO,
					"Zona do NPC não existe no tabuleiro: " + npc.zonaId());
		}
		estadoNpcs.inserir(npc);
		registrarEventoPublico(jogadores.get(0), "NPC_ENTRADA",
				"NPC " + npc.id() + " (" + npc.capitao() + ") entrou na zona " + npc.zonaId());
		versao++;
	}

	/**
	 * Insere um NPC dedicado de missão no estado com validação de zona. O evento
	 * público de entrada usa o nome do capitão em vez do identificador técnico.
	 *
	 * @throws NullPointerException se {@code npc} for nulo
	 * @throws RegraJogoException se a zona do NPC não existir no tabuleiro
	 */
	public synchronized void inserirNpcMissao(Npc npc) {
		Objects.requireNonNull(npc, "NPC é obrigatório");
		if (tabuleiro != null && tabuleiro.zona(npc.zonaId()) == null) {
			throw new RegraJogoException(RegraJogoException.EVENTO_INVALIDO,
					"Zona do NPC não existe no tabuleiro: " + npc.zonaId());
		}
		estadoNpcs.inserir(npc);
		registrarEventoPublico(jogadores.get(0), "NPC_ENTRADA",
				"NPC " + npc.capitao() + " entrou na zona " + npc.zonaId());
		versao++;
	}

	/**
	 * Remove um NPC ativo pelo identificador (ex.: NPC temporário de missão),
	 * restaurando o NPC empilhado para a mesma chave, se houver.
	 *
	 * @param npcId identificador lógico do NPC
	 * @return {@code true} quando um NPC foi removido
	 */
	public synchronized boolean removerNpc(String npcId) {
		Npc npc = npcId == null ? null : estadoNpcs.porId(npcId).orElse(null);
		if (npc == null) {
			return false;
		}
		RemocaoNpc remocao = estadoNpcs.removerDerrotado(npcId);
		if (!remocao.removido()) {
			return false;
		}
		if (remocao.retorno() != null) {
			registrarEventoPublico(jogadores.get(0), "NPC_RETORNO",
					"NPC " + remocao.retorno().capitao() + " retorna à zona "
							+ remocao.retorno().zonaId());
		}
		versao++;
		return true;
	}

	/**
	 * Processa uma entrada programada de NPC: consulta a capacidade da
	 * categoria (inclusive se entra em guerra), cria o NPC no estado e publica
	 * a entrada.
	 */
	public synchronized void processarEntradaNpc(EntradaNpc entrada) {
		Objects.requireNonNull(entrada, "Entrada de NPC é obrigatória");
		boolean emGuerra = RegistroNpcs.PADRAO.capacidade(entrada.categoria(), EmbarcacaoNpc.class)
				.map(capacidade -> capacidade.emGuerraNaEntrada(contextoNpc, entrada))
				.orElse(false);
		inserirNpc(entrada.criarNpc(emGuerra));
	}

	/**
	 * Remove um NPC derrotado. Retorna {@code false} se não houver remoção e
	 * publica evento de retorno quando a categoria devolve o NPC à pilha.
	 */
	public synchronized boolean removerNpcDerrotado(String npcId) {
		RemocaoNpc remocao = estadoNpcs.removerDerrotado(npcId);
		if (!remocao.removido()) {
			return false;
		}
		Npc retorno = remocao.retorno();
		if (retorno != null) {
			registrarEventoPublico(jogadores.get(0), "NPC_RETORNO",
					"NPC " + retorno.id() + " retorna à zona " + retorno.zonaId());
		}
		versao++;
		return true;
	}

	/**
	 * Ativa um NPC pelo id: persegue o alvo prioritário (se houver) ou tenta
	 * movimentar na direção indicada/rotação horária até achar zona válida.
	 *
	 * @return resultado da ativação, ou {@code null} se o NPC não existir
	 */
	public synchronized ResultadoAtivacaoNpc ativarNpc(String npcId, Direcao direcao) {
		Npc npc = npcPorId(npcId).orElse(null);
		return npc == null ? null : ativarNpcPorChaveInterno(npc.chave(), direcao);
	}

	/**
	 * Ativa o primeiro NPC da pilha de uma chave, com o mesmo comportamento de
	 * {@link #ativarNpc(String, Direcao)}.
	 */
	public synchronized ResultadoAtivacaoNpc ativarNpcPorChave(String chave, Direcao direcao) {
		return ativarNpcPorChaveInterno(chave, direcao);
	}

	private ResultadoAtivacaoNpc ativarNpcPorChaveInterno(String chave, Direcao direcao) {
		return ativarNpcPorChaveInterno(chave, direcao, true);
	}

	/**
	 * Ativa um NPC pelo id, consultando o dono da habilidade
	 * {@code CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL} quando o movimento é permitido
	 * ({@code permiteControle}); nesse caso a ativação é suspensa pela decisão
	 * {@code NPC_ESPANHOL_n} e o resultado devolve o NPC ainda na origem.
	 */
	private ResultadoAtivacaoNpc ativarNpcPorChaveInterno(String chave, Direcao direcao, boolean permiteControle) {
		Npc npc = estadoNpcs.porChave(chave).orElse(null);
		if (npc == null) {
			return null;
		}
		String origem = npc.zonaId();
		List<String> alvos = alvosEmPrioridadeInterno(npc);
		String alvo = alvos.isEmpty() ? null : alvos.get(0);
		String destino = null;
		Direcao usada = null;
		if (alvo != null) {
			PosicaoNavio posicaoAlvo = frota.posicao(alvo);
			if (posicaoAlvo != null) {
				destino = posicaoAlvo.zonaId();
			}
		}
		if (destino == null && tabuleiro != null) {
			Direcao tentativa = direcao == null ? Direcao.NORTE : direcao;
			for (int i = 0; i < Direcao.values().length; i++) {
				String candidato = tabuleiro.destinoNaDirecao(origem, tentativa);
				if (candidato != null && !candidato.isBlank()) {
					destino = candidato;
					usada = tentativa;
					break;
				}
				tentativa = tentativa.horaria();
			}
		}
		if (destino == null) {
			return new ResultadoAtivacaoNpc(npc.id(), origem, origem, null, alvo);
		}
		if (!destino.equals(origem)) {
			String controlador = permiteControle && tabuleiro != null ? jogadorControladorNavioEspanhol(npc)
					: null;
			if (controlador != null) {
				abrirDecisaoControleNpcEspanhol(controlador, npc, origem,
						new ContinuacaoDecisao.ContinuacaoNpcEspanholMovimento(controlador, npc.id(), origem));
				return new ResultadoAtivacaoNpc(npc.id(), origem, origem, null, alvo);
			}
			npc.moverPara(destino);
		}
		String detalhe = alvo != null
				? "NPC " + npc.id() + " perseguiu alvo na zona " + npc.zonaId()
				: "NPC " + npc.id() + " moveu para " + npc.zonaId()
						+ (usada == null ? "" : " (direção " + usada.name() + ")");
		registrarEventoPublico(jogadores.get(0), "NPC_MOVIMENTO", detalhe);
		versao++;
		return new ResultadoAtivacaoNpc(npc.id(), origem, npc.zonaId(), usada, alvo);
	}

	/**
	 * Lista jogadores elegíveis na zona ou adjacentes em ordem de prioridade;
	 * empates de prioridade são desempatados por embaralhamento aleatório.
	 */
	public synchronized List<String> alvosEmPrioridade(String npcId) {
		Npc npc = npcPorId(npcId).orElse(null);
		return npc == null ? List.of() : alvosEmPrioridadeInterno(npc);
	}

	private List<String> alvosEmPrioridadeInterno(Npc npc) {
		if (tabuleiro == null) {
			return List.of();
		}
		ZonaMaritima zonaNpc = tabuleiro.zona(npc.zonaId());
		List<AlvoPriorizado> candidatos = new ArrayList<>();
		for (String jogador : jogadores) {
			PosicaoNavio posicao = frota.posicao(jogador);
			if (posicao == null) {
				continue;
			}
			boolean mesmaOuAdjacente = posicao.zonaId().equals(npc.zonaId())
					|| (zonaNpc != null && zonaNpc.adjacenteA(posicao.zonaId()));
			if (!mesmaOuAdjacente || !alvoElegivel(npc, jogador)) {
				continue;
			}
			candidatos.add(new AlvoPriorizado(jogador, prioridadeAlvo(npc, jogador)));
		}
		candidatos.sort((a, b) -> compararPrioridade(b.prioridade(), a.prioridade()));
		List<AlvoPriorizado> ordenados = new ArrayList<>();
		int inicio = 0;
		while (inicio < candidatos.size()) {
			int fim = inicio + 1;
			while (fim < candidatos.size()
					&& compararPrioridade(candidatos.get(inicio).prioridade(), candidatos.get(fim).prioridade()) == 0) {
				fim++;
			}
			List<AlvoPriorizado> grupo = new ArrayList<>(candidatos.subList(inicio, fim));
			aleatoriedade().embaralhar(grupo);
			ordenados.addAll(grupo);
			inicio = fim;
		}
		return ordenados.stream().map(AlvoPriorizado::jogadorId).toList();
	}

	private record AlvoPriorizado(String jogadorId, int[] prioridade) {
	}

	private static int compararPrioridade(int[] primeiro, int[] segundo) {
		int limite = Math.min(primeiro.length, segundo.length);
		for (int i = 0; i < limite; i++) {
			int comparacao = Integer.compare(primeiro[i], segundo[i]);
			if (comparacao != 0) {
				return comparacao;
			}
		}
		return 0;
	}

	private static <T> Optional<T> capacidadeNpc(Npc npc, Class<T> capacidade) {
		return npc == null ? Optional.empty() : RegistroNpcs.PADRAO.capacidade(npc.categoria(), capacidade);
	}

	private boolean alvoElegivel(Npc npc, String jogadorId) {
		return capacidadeNpc(npc, ComportamentoAlvoNpc.class)
				.map(capacidade -> capacidade.elegivel(contextoNpc, npc, jogadorId))
				.orElse(false);
	}

	private int[] prioridadeAlvo(Npc npc, String jogadorId) {
		int[] base = capacidadeNpc(npc, ComportamentoAlvoNpc.class)
				.map(capacidade -> capacidade.prioridade(contextoNpc, npc, jogadorId))
				.orElse(new int[] { 0, 0, 0 });
		if (npc.categoria() != CategoriaNpc.PIRATA) {
			return base;
		}
		int[] priorizada = new int[base.length + 1];
		priorizada[0] = prioridadeEncontroPirataMissao(jogadorId);
		System.arraycopy(base, 0, priorizada, 1, base.length);
		return priorizada;
	}

	private int recompensasDeOutrasNacoes(String jogadorId, Nacao nacaoIgnorada) {
		if (tabuleiro == null) {
			return 0;
		}
		int total = 0;
		for (Nacao nacao : Nacao.values()) {
			if (nacao == Nacao.DESCONHECIDA || nacao == nacaoIgnorada) {
				continue;
			}
			total += tabuleiro.recompensa(jogadorId, nacao);
		}
		return total;
	}

	private boolean capitaoEmGuerraCom(String jogadorId, Nacao nacaoNpc) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		if (capitao == null || capitao.nacionalidade() == null
				|| capitao.nacionalidade() == Nacao.DESCONHECIDA || nacaoNpc == null) {
			return false;
		}
		return emGuerra(capitao.nacionalidade(), nacaoNpc);
	}

	/**
	 * Valor de rastreio do NPC contra o jogador informado, conforme capacidade
	 * de alvo (com fallback para a perícia rastrear do NPC).
	 *
	 * @throws RegraJogoException se o NPC não existir ou o jogador for inválido
	 */
	public synchronized int valorRastreioNpc(String npcId, String jogadorAlvo) {
		Npc npc = npcPorId(npcId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.EVENTO_INVALIDO, "NPC desconhecido: " + npcId));
		validarJogador(jogadorAlvo);
		return capacidadeNpc(npc, ComportamentoAlvoNpc.class)
				.map(capacidade -> capacidade.valorRastreio(contextoNpc, npc, jogadorAlvo))
				.orElse(npc.pericias().rastrear());
	}

	/** NPCs na mesma zona do jogador para os quais ele é alvo elegível. */
	public synchronized List<Npc> npcsHostisNaZona(String jogadorId) {
		validarJogador(jogadorId);
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao == null) {
			return List.of();
		}
		List<Npc> hostis = new ArrayList<>();
		for (Npc npc : estadoNpcs.todos()) {
			if (npc.zonaId().equals(posicao.zonaId()) && alvoElegivel(npc, jogadorId)) {
				hostis.add(npc);
			}
		}
		return hostis;
	}

	private boolean verificarRastreioNpcs(String jogadorId, String contexto) {
		if (tabuleiro == null || preparacao == null || decisaoEmAberto != null) {
			return false;
		}
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao == null || posicao.emPorto()) {
			return false;
		}
		List<Npc> candidatos = new ArrayList<>();
		for (Npc npc : estadoNpcs.todos()) {
			if (!npc.zonaId().equals(posicao.zonaId())) {
				continue;
			}
			if (npc.categoria() == CategoriaNpc.NAVAL
					&& npcNavalIgnoraJogadorPelaMissao(jogadorId, npc.nacao())) {
				String texto = textoNpcNavalIgnoraJogadorPelaMissao(jogadorId, npc.nacao());
				if (!texto.isBlank()) {
					registrarEventoPublico(jogadorId, "MISSAO", texto);
					registrarMensagemPrivada(jogadorId, texto);
				}
				continue;
			}
			EncontroRastreioNpc encontro = capacidadeNpc(npc, EncontroRastreioNpc.class).orElse(null);
			if (!alvoElegivel(npc, jogadorId) || encontro == null
					|| !encontro.podeRastrear(contextoNpc, npc, jogadorId)) {
				continue;
			}
			candidatos.add(npc);
		}
		if (candidatos.isEmpty()) {
			return false;
		}
		return processarRastreioNpcs(jogadorId, contexto, candidatos, 0, new ArrayList<>());
	}

	/**
	 * Processa os testes de Rastrear dos NPCs candidatos a partir do índice
	 * informado. Quando um pirata obtém sucesso e o dono da habilidade
	 * {@code REPETIR_SUCESSOS_RASTREAR_PIRATAS} decide repetir os dados, a
	 * verificação é retomada pela continuação da decisão no mesmo índice.
	 */
	private boolean processarRastreioNpcs(String jogadorId, String contexto, List<Npc> candidatos, int inicio,
			List<Npc> encontraram) {
		for (int i = inicio; i < candidatos.size(); i++) {
			Npc npc = candidatos.get(i);
			EncontroRastreioNpc encontro = capacidadeNpc(npc, EncontroRastreioNpc.class).orElse(null);
			if (encontro == null) {
				continue;
			}
			int valor = valorRastreioNpc(npc.id(), jogadorId);
			String idTeste = "T" + (proximoTesteId++);
			TestePericia teste = TestePericia.executar(idTeste, "NPC:" + npc.id(), Pericia.RASTREAR, valor,
					List.of(), TestePericia.Criterio.SUCESSO, "NPC_RASTREIO:" + contexto, dado);
			testesPericia.add(teste);
			if (abrirDecisaoRepetirSucessosRastrearPirata(jogadorId, contexto, candidatos, i + 1, encontraram, npc,
					teste)) {
				return true;
			}
			if (processarSucessoRastreioNpc(jogadorId, contexto, npc, encontro, teste, valor)) {
				encontraram.add(npc);
			}
		}
		return concluirRastreioNpcs(jogadorId, contexto, encontraram);
	}

	/**
	 * Habilidade do capitão Sikuma ({@code REPETIR_SUCESSOS_RASTREAR_PIRATAS}):
	 * quando um NPC pirata realiza um teste de Rastrear com ao menos um sucesso,
	 * o dono da habilidade decide se o pirata repete os dados bem-sucedidos do
	 * próprio teste. Devolve {@code true} quando a decisão foi aberta.
	 */
	private boolean abrirDecisaoRepetirSucessosRastrearPirata(String jogadorId, String contexto,
			List<Npc> candidatos, int proximoIndice, List<Npc> encontraram, Npc npc, TestePericia teste) {
		if (npc.categoria() != CategoriaNpc.PIRATA || teste.sucessos() <= 0) {
			return false;
		}
		for (String dono : ordemDeTurnos()) {
			if (capitaesMortos.contains(dono)) {
				continue;
			}
			Optional<HabilidadeAtiva<RastrearPirataHabilidade>> ativa = habilidadeAtiva(dono,
					RastrearPirataHabilidade.class);
			if (ativa.isEmpty() || !ativa.get().estrategia().aplica(contextoHabilidadeCapitao,
					ativa.get().habilidade(), npc.id(), teste.sucessos())) {
				continue;
			}
			List<Integer> indicesSucessos = indicesSucesso(teste);
			String idDecisao = "RASTREAR_PIRATA_HABILIDADE_" + (proximoIdDecisao++);
			abrirDecisaoTipada(idDecisao, dono,
					"Habilidade do capitão " + ativa.get().habilidade().codigo() + ": obrigar o pirata "
							+ npc.id() + " a repetir os " + indicesSucessos.size()
							+ " dado(s) bem-sucedido(s) do teste de Rastrear uma vez?",
					List.of(OPCAO_USAR_HABILIDADE, OPCAO_NAO_USAR),
					new ContinuacaoDecisao.ContinuacaoRastrearPirataHabilidade(dono, jogadorId, contexto,
							npc.id(), candidatos, proximoIndice, encontraram, teste, indicesSucessos),
					AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
			return true;
		}
		return false;
	}

	private static List<Integer> indicesSucesso(TestePericia teste) {
		List<Integer> indices = new ArrayList<>();
		List<FaceDado> faces = teste.rolagem().dados();
		for (int i = 0; i < faces.size(); i++) {
			if (faces.get(i).sucesso()) {
				indices.add(i);
			}
		}
		return indices;
	}

	private boolean processarSucessoRastreioNpc(String jogadorId, String contexto, Npc npc,
			EncontroRastreioNpc encontro, TestePericia teste, int valor) {
		boolean sucessoTeste = teste.sucesso();
		boolean coresFalsas = encontro.coresFalsasAplicavel(contextoNpc, npc, jogadorId);
		boolean exigeDoisSucessos = encontro.exigeDoisSucessos(contextoNpc, npc, jogadorId);
		if (sucessoTeste && exigeDoisSucessos) {
			sucessoTeste = teste.sucessos() >= 2;
		}
		if (!sucessoTeste && encontro.permiteRerrolagemBasseTerre(contextoNpc, npc, jogadorId)) {
			String idRerrolagem = "T" + (proximoTesteId++);
			TestePericia rerrolagem = TestePericia.executar(idRerrolagem, "NPC:" + npc.id(),
					Pericia.RASTREAR, valor, List.of(), TestePericia.Criterio.SUCESSO,
					"NPC_RASTREIO:" + contexto + ":Z06", dado);
			testesPericia.add(rerrolagem);
			sucessoTeste = rerrolagem.sucesso()
					&& (!exigeDoisSucessos || rerrolagem.sucessos() >= 2);
		}
		if (!sucessoTeste) {
			return false;
		}
		if (encontro.consumirNobresEspanhois(contextoNpc, npc, jogadorId)) {
			registrarEventoPublico(jogadorId, "RUMOR",
					"Nobres espanhóis: combate naval espanhol evitado e carta descartada");
			return false;
		}
		if (coresFalsas && consumirRumorVisivel(jogadorId, EfeitoCarta.CORES_FALSAS)) {
			int antes = recompensaDe(jogadorId, npc.nacao());
			int depois = definirRecompensaRumor(jogadorId, npc.nacao(), antes + 1);
			registrarEventoPublico(jogadorId, "RUMOR", "Cores falsas: navio naval " + npc.id()
					+ " encontrou " + jogadorId + "; carta descartada e recompensa "
					+ npc.nacao().name() + " nível " + depois);
		}
		registrarEventoPublico(jogadores.get(0), "NPC_RASTREIO",
				"NPC " + npc.id() + " rastreou " + jogadorId + " (" + contexto + ")");
		return true;
	}

	private boolean concluirRastreioNpcs(String jogadorId, String contexto, List<Npc> encontraram) {
		if (encontraram.isEmpty()) {
			return false;
		}
		// Vários NPCs bem-sucedidos são embaralhados e processados em ordem
		// sequencial de encontros (um combate/decisão por vez).
		aleatoriedade().embaralhar(encontraram);
		for (int i = 0; i < encontraram.size(); i++) {
			Npc npc = encontraram.get(i);
			int ordem = i + 1;
			estadoNpcs.registrarEncontro(new EncontroNpc(jogadorId, npc.id(), ordem, contexto));
		}
		return processarProximosEncontrosNpc();
	}

	private boolean processarProximosEncontrosNpc() {
		while (true) {
			EncontroNpcPendente encontro = estadoNpcs.retirarProximoEncontroPendente().orElse(null);
			if (encontro == null) {
				return false;
			}
			if (oferecerFugaEncontroNpc(encontro)) {
				return true;
			}
			if (oferecerSubornoEncontroNpc(encontro)) {
				return true;
			}
			if (oferecerEleFoiPorAliEncontroNpc(encontro)) {
				return true;
			}
			if (iniciarEncontroNpc(encontro)) {
				return true;
			}
		}
	}

	private void continuarOfertasEncontroNpc(String jogadorId, String npcId, int ordem) {
		if (oferecerSubornoEncontroNpc(jogadorId, npcId, ordem)) {
			return;
		}
		if (oferecerEleFoiPorAliEncontroNpc(jogadorId, npcId, ordem)) {
			return;
		}
		iniciarEncontroNpc(jogadorId, npcId, ordem);
	}

	private boolean oferecerEleFoiPorAliEncontroNpc(EncontroNpcPendente encontro) {
		return oferecerEleFoiPorAliEncontroNpc(encontro.jogadorId(), encontro.npcId(), encontro.ordem());
	}

	private boolean oferecerEleFoiPorAliEncontroNpc(String jogadorId, String npcId, int ordem) {
		if (combateNaval() != null && !combateNaval().encerrado()) {
			return false;
		}
		EleFoiPorAliNpc eleFoi = localizarEleFoiPorAliNpc(jogadorId);
		if (eleFoi == null) {
			return false;
		}
		return abrirDecisaoEleFoiPorAliEncontroNpc(jogadorId, npcId, ordem, eleFoi);
	}

	private boolean oferecerSubornoEncontroNpc(EncontroNpcPendente encontro) {
		return oferecerSubornoEncontroNpc(encontro.jogadorId(), encontro.npcId(), encontro.ordem());
	}

	private boolean oferecerSubornoEncontroNpc(String jogadorId, String npcId, int ordem) {
		if (combateNaval() != null && !combateNaval().encerrado()) {
			return false;
		}
		SubornoNpc suborno = localizarSubornoNpc(jogadorId);
		if (suborno == null) {
			return false;
		}
		OfertaSuborno oferta = montarOfertaSuborno(suborno, jogadorId, npcId);
		String idDecisao = DECISAO_GLORIA_SUBORNO + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, oferta.descricao(), oferta.opcoes(), List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaSubornoNpc(jogadorId, npcId, ordem,
						suborno.carta().id(), suborno.gloria()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM, oferta.indisponiveis());
		return true;
	}

	private boolean oferecerFugaEncontroNpc(EncontroNpcPendente encontro) {
		if (combateNaval() != null && !combateNaval().encerrado()) {
			return false;
		}
		FugaEncontro fuga = localizarFugaEncontro(encontro.jogadorId());
		if (fuga == null) {
			return false;
		}
		String idDecisao = DECISAO_GLORIA_FUGA_ENCONTRO + (proximoIdDecisao++);
		List<String> opcoes = List.of(OPCAO_NAO_USAR, fuga.carta().id());
		String descricao = fuga.estrategia().descricaoOferta(fuga.gloria(), encontro.npcId(), true);
		abrirDecisaoTipada(idDecisao, encontro.jogadorId(), descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaFugaNpc(encontro.jogadorId(), encontro.npcId(),
						encontro.ordem(), fuga.carta().id(), fuga.gloria()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
		return true;
	}

	private boolean iniciarEncontroNpc(EncontroNpcPendente encontro) {
		return iniciarEncontroNpc(encontro.jogadorId(), encontro.npcId(), encontro.ordem());
	}

	private boolean iniciarEncontroNpc(String jogadorId, String npcId, int ordem) {
		Optional<JanelaSuspensao> janela = ganchos.aoEncontrarNpc(this, jogadorId, npcId, ordem);
		if (janela.isPresent()) {
			abrirSuspensaoDeGancho(janela.get(), AposResolver.PROCESSAR_PROXIMOS_ENCONTROS_NPC);
			return true;
		}
		if (combateNaval() == null || combateNaval().encerrado()) {
			abrirCombateInterno(npcId, jogadorId, () -> {
				processarProximosEncontrosNpc();
				avancarTurnoSeSemAcoes();
			});
			return true;
		}
		return false;
	}

	/** Histórico/ordem dos encontros com NPCs registrados para o jogador. */
	public synchronized List<EncontroNpc> encontrosNpc() {
		return estadoNpcs.encontros();
	}

	// ---- Fase 11: combate naval, localização de dano, armas e tripulação ----

	private Combate combateNaval() {
		return estadoCombateNaval.combateAtual();
	}

	/** Combate naval em andamento, se houver. */
	public synchronized Optional<Combate> combateAtual() {
		return Optional.ofNullable(combateNaval());
	}

	/** Histórico de combates navais abertos na partida. */
	public synchronized List<Combate> combates() {
		return List.copyOf(combates);
	}

	/** Combate de tripulação em andamento, se houver. */
	public synchronized Optional<Tripulacao> tripulacaoCombateAtual() {
		return Optional.ofNullable(estadoCombateTripulacao.atual());
	}

	/** Histórico de combates de tripulação. */
	public synchronized List<Tripulacao> combatesTripulacao() {
		return estadoCombateTripulacao.historico();
	}

	/** Impactos já resolvidos do combate naval atual, em ordem de resolução. */
	public synchronized List<ImpactoCombate> impactosCombateAtual() {
		return List.copyOf(estadoCombateNaval.impactosCombateAtual());
	}

	/** Indica se há combate naval ativo e não encerrado. */
	public synchronized boolean emCombate() {
		return combateNaval() != null && !combateNaval().encerrado();
	}

	/** Indica se o capitão do jogador já morreu na partida corrente. */
	public synchronized boolean capitaoMorto(String jogadorId) {
		validarJogador(jogadorId);
		return capitaesMortos.contains(jogadorId);
	}

	/** Cópia imutável dos jogadores com capitão morto aguardando sucessão. */
	public synchronized java.util.Set<String> capitaesMortos() {
		return java.util.Collections.unmodifiableSet(new LinkedHashSet<>(capitaesMortos));
	}

	/** Alias compatível de {@link #iniciarCombateNaval(String, String)}. */
	public synchronized Combate iniciarCombate(String agressorId, String defensorId) {
		return iniciarCombateNaval(agressorId, defensorId);
	}

	/**
	 * Inicia e conduz um combate naval até a primeira pausa (decisão) ou fim.
	 * Exige partida não encerrada, sem decisão em aberto e sem combate ativo.
	 *
	 * @throws RegraJogoException se a partida estiver encerrada, houver decisão
	 * pendente ou já existir combate em andamento
	 */
	public synchronized Combate iniciarCombateNaval(String agressorId, String defensorId) {
		if (encerrada) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		if (decisaoEmAberto != null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Existe decisão pendente: conclua a janela atual antes de iniciar combate");
		}
		if (combateNaval() != null && !combateNaval().encerrado()) {
			throw new RegraJogoException(RegraJogoException.COMBATE_EM_ANDAMENTO,
					"Já existe combate em andamento");
		}
		Combate combate = prepararCombateNaval(agressorId, defensorId);
		aoTerminarCombate = null;
		iniciarFasePreRodadaCombate(combate);
		return combate;
	}

	/**
	 * Inicia combate de tripulação contra adversário genérico sem estado de jogo
	 * (alias de {@link #iniciarCombateTripulacao(String, String, int, int)} com id
	 * {@code ADVERSARIO}).
	 */
	public synchronized Tripulacao iniciarCombateTripulacao(String jogadorId, int tripulacaoAdversario,
			int liderancaAdversario) {
		return iniciarCombateTripulacao(jogadorId, "ADVERSARIO", tripulacaoAdversario, liderancaAdversario);
	}

	/**
	 * Inicia combate de tripulação avulso, como os previstos em missões e
	 * rumores confirmados. O adversário genérico não possui estado de jogo.
	 */
	public synchronized Tripulacao iniciarCombateTripulacao(String jogadorId, String adversarioId,
			int tripulacaoAdversario, int liderancaAdversario) {
		validarJogador(jogadorId);
		if (encerrada) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		String adversario = adversarioId == null || adversarioId.isBlank() ? "ADVERSARIO" : adversarioId.trim();
		if (adversario.equals(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.COMBATE_INVALIDO,
					"Adversário do combate de tripulação deve ser distinto do jogador");
		}
		if (tripulacaoAdversario < 0) {
			throw new RegraJogoException(RegraJogoException.COMBATE_INVALIDO,
					"Tripulação do adversário não pode ser negativa");
		}
		if (combateNaval() != null && !combateNaval().encerrado()) {
			throw new RegraJogoException(RegraJogoException.COMBATE_EM_ANDAMENTO,
					"Já existe combate naval em andamento");
		}
		ContextoUso contextoAnterior = contextoUso;
		contextoUso = ContextoUso.COMBATE_TRIPULACAO;
		fluxoTripulacao = new FluxoTripulacao(FluxoTripulacao.Tipo.AVULSO, jogadorId, adversario,
				contextoAnterior);
		Tripulacao tripulacao = maquinaCombateTripulacao.iniciarAvulso(jogadorId, adversario,
				tripulacaoAdversario, liderancaAdversario);
		concluirOuTratarPassoTripulacao(tripulacao, false);
		return tripulacao;
	}

	/**
	 * Inicia combate de tripulação entre dois jogadores, aplica consequências de
	 * vitória/derrota (glória, missão, morte/saque) e limpa o combate atual.
	 *
	 * @throws RegraJogoException para participantes inválidos/iguais, partida
	 * encerrada, decisão pendente ou combate em andamento
	 */
	public synchronized Tripulacao iniciarCombateTripulacaoEntreJogadores(String primeiroId, String segundoId) {
		validarJogador(primeiroId);
		validarJogador(segundoId);
		if (encerrada) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		if (primeiroId.equals(segundoId)) {
			throw new RegraJogoException(RegraJogoException.COMBATE_INVALIDO,
					"Jogadores do combate de tripulação devem ser distintos");
		}
		if (decisaoEmAberto != null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Existe decisão pendente: conclua a janela atual antes de iniciar combate");
		}
		if (combateNaval() != null && !combateNaval().encerrado()) {
			throw new RegraJogoException(RegraJogoException.COMBATE_EM_ANDAMENTO,
					"Já existe combate em andamento");
		}
		ContextoUso contextoAnterior = contextoUso;
		contextoUso = ContextoUso.COMBATE_TRIPULACAO;
		fluxoTripulacao = new FluxoTripulacao(FluxoTripulacao.Tipo.ENTRE_JOGADORES, primeiroId, segundoId,
				contextoAnterior);
		Tripulacao tripulacao = maquinaCombateTripulacao.iniciarEntreJogadores(primeiroId, segundoId);
		concluirOuTratarPassoTripulacao(tripulacao, false);
		return tripulacao;
	}

	private Combate prepararCombateNaval(String agressorId, String defensorId) {
		validarParticipanteCombate(agressorId);
		validarParticipanteCombate(defensorId);
		if (agressorId.equals(defensorId)) {
			throw new RegraJogoException(RegraJogoException.COMBATE_INVALIDO,
					"Combatentes devem ser distintos");
		}
		Combate combate = new Combate(agressorId, tipoParticipanteCombate(agressorId), defensorId,
				tipoParticipanteCombate(defensorId));
		combates.add(combate);
		maquinaCombateNaval.iniciar(combate);
		contextoUso = ContextoUso.COMBATE_NAVAL;
		garantirControladorNpcEmCombate(combate);
		registrarEventoCombate(agressorId, "COMBATE_INICIO",
				"Combate naval entre " + agressorId + " (agressor) e " + defensorId + " (defensor)");
		versao++;
		return combate;
	}

	/**
	 * Abre a janela de início de combate (cartas com capacidade de início de
	 * combate, ex.: Neblina) antes de aplicar armas de longo alcance e iniciar a
	 * declaração da primeira rodada.
	 */
	private void iniciarFasePreRodadaCombate(Combate combate) {
		continuarFasePreRodadaCombate(combate);
	}

	private void continuarFasePreRodadaCombate(Combate combate) {
		if (combate == null) {
			return;
		}
		if (abrirDecisaoInicioCombateEscolta(combate)) {
			return;
		}
		if (abrirDecisaoInicioCombateNavioMissao(combate)) {
			return;
		}
		if (abrirDecisaoInicioCombateNaval(combate)) {
			return;
		}
		aplicarArmasDeLongoAlcance(combate);
		continuarCombate();
	}

	/**
	 * Oferece a carta Escolta no início do combate quando o jogador possui a
	 * carta, não tem recompensa, tem 5 ouros e há um navio naval na mesma zona:
	 * contra outro jogador o navio luta no lugar do jogador; contra NPC pirata a
	 * batalha é evitada. Quando a carta está indisponível, a opção da carta é
	 * exibida desabilitada com o motivo e a recusa mantém a carta na mão.
	 */
	private boolean abrirDecisaoInicioCombateEscolta(Combate combate) {
		if (preparacao == null || combate == null || combate.encerrado() || combate.rodada() != 1) {
			return false;
		}
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!jogadores.contains(participante) || estadoCombateNaval.escoltaDecidida(participante)) {
				continue;
			}
			if (preparacao.cartasGloria(participante).size() > limiteMaoGloria(participante)) {
				estadoCombateNaval.marcarEscoltaDecidida(participante);
				continue;
			}
			String oponente = combate.oponenteDe(participante);
			EfeitoEscoltaGloria.Acao acao;
			if (jogadores.contains(oponente)) {
				acao = EfeitoEscoltaGloria.Acao.LUTAR;
			} else {
				Npc npcOponente = npcPorId(oponente).orElse(null);
				if (npcOponente == null || npcOponente.categoria() != CategoriaNpc.PIRATA) {
					estadoCombateNaval.marcarEscoltaDecidida(participante);
					continue;
				}
				acao = EfeitoEscoltaGloria.Acao.EVITAR;
			}
			Carta cartaEscolta = null;
			Gloria gloriaEscolta = null;
			EfeitoEscoltaGloria estrategia = null;
			for (Carta carta : preparacao.cartasGloria(participante)) {
				Gloria gloria = new Gloria(carta);
				if (!gloria.efeitoProvisorioAplicavel()
						|| !gloria.podeSerUsadaEm(ContextoUso.COMBATE_NAVAL)) {
					continue;
				}
				Optional<EfeitoEscoltaGloria> capacidade = RegistroEfeitos.PADRAO.gloria()
						.obter(gloria.efeitoCodigo(), EfeitoEscoltaGloria.class);
				if (capacidade.isPresent()) {
					cartaEscolta = carta;
					gloriaEscolta = gloria;
					estrategia = capacidade.get();
					break;
				}
			}
			if (cartaEscolta == null) {
				estadoCombateNaval.marcarEscoltaDecidida(participante);
				continue;
			}
			ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
			String motivo = estrategia.motivoIndisponivel(contexto, participante, gloriaEscolta);
			if (jogadores.contains(oponente) && jogadorImuneAEfeito(oponente, EfeitoCarta.ESCOLTA)) {
				String rotuloImune = rotuloEspecialistaImune(oponente, EfeitoCarta.ESCOLTA);
				registrarMensagemPrivada(oponente, "Imune por "
						+ (rotuloImune.isBlank() ? "especialista" : rotuloImune)
						+ ": Escolta de " + participante + " bloqueada");
			}
			List<EfeitoEscoltaGloria.Navio> navios = estrategia.naviosPresentes(contexto, participante);
			List<String> opcoes = new ArrayList<>();
			opcoes.add(EfeitoEscoltaGloria.OPCAO_NAO_USAR);
			Map<String, String> indisponiveis = new LinkedHashMap<>();
			if (motivo == null || motivo.isBlank()) {
				for (EfeitoEscoltaGloria.Navio navio : navios) {
					opcoes.add(EfeitoEscoltaGloria.opcao(acao, cartaEscolta.id(), navio.npcId()));
				}
			} else {
				String opcao = EfeitoEscoltaGloria.opcaoIndisponivel(cartaEscolta.id());
				opcoes.add(opcao);
				indisponiveis.put(opcao, motivo);
			}
			String descricao = estrategia.descricaoOferta(gloriaEscolta, acao, participante, oponente,
					navios, motivo);
			String idDecisao = DECISAO_COMBATE_ESCOLTA + (proximoIdDecisao++);
			abrirDecisaoTipada(idDecisao, participante, descricao, opcoes, List.of(),
					new ContinuacaoDecisao.ContinuacaoCombateEscolta(participante, cartaEscolta.id(),
							gloriaEscolta, acao, List.copyOf(opcoes), oponente),
					ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM, indisponiveis);
			return true;
		}
		return false;
	}

	private void executarCombateEscolta(ContinuacaoDecisao.ContinuacaoCombateEscolta escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		estadoCombateNaval.marcarEscoltaDecidida(jogadorId);
		if (opcaoNormalizada.isEmpty() || EfeitoEscoltaGloria.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(jogadorId, nome + ": oferta recusada; carta mantida na mão");
			continuarFasePreRodadaCombate(combateNaval());
			return;
		}
		EfeitoEscoltaGloria estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoEscoltaGloria.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de escolta não disponível: " + gloria.efeitoCodigo()));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		String motivo = estrategia.motivoIndisponivel(contexto, jogadorId, gloria);
		if (opcaoNormalizada.endsWith("@" + EfeitoEscoltaGloria.SUFIXO_INDISPONIVEL)
				|| !escolha.opcoesValidas().contains(opcaoNormalizada)) {
			String texto = motivo == null || motivo.isBlank() ? "requisitos não atendidos" : motivo;
			registrarMensagemPrivada(jogadorId, nome + " indisponível: " + texto + "; carta mantida na mão");
			continuarFasePreRodadaCombate(combateNaval());
			return;
		}
		if (motivo != null && !motivo.isBlank()) {
			registrarMensagemPrivada(jogadorId, nome + " indisponível: " + motivo + "; carta mantida na mão");
			continuarFasePreRodadaCombate(combateNaval());
			return;
		}
		String[] partes = opcaoNormalizada.split(EfeitoEscoltaGloria.SEPARADOR_OPCAO, -1);
		if (partes.length != 3 || !escolha.cartaId().equals(partes[0])
				|| !escolha.acao().name().equals(partes[1])) {
			registrarMensagemPrivada(jogadorId, nome + ": opção inválida; carta mantida na mão");
			continuarFasePreRodadaCombate(combateNaval());
			return;
		}
		EfeitoEscoltaGloria.Aplicacao aplicado = estrategia.ativar(contexto, jogadorId, gloria, partes[2]);
		EfeitoEscoltaGloria.Navio navio = aplicado.navio();
		String detalhe = escolha.acao() == EfeitoEscoltaGloria.Acao.LUTAR
				? nome + ": o navio naval de " + navio.capitao() + " (" + navio.embarcacaoRotulo()
						+ ") luta no lugar de " + jogadorId + " contra " + escolha.oponente() + " por "
						+ aplicado.custo() + " ouros"
				: nome + ": o navio naval de " + navio.capitao() + " (" + navio.embarcacaoRotulo()
						+ ") evita a batalha contra o pirata " + escolha.oponente() + " por "
						+ aplicado.custo() + " ouros";
		ObjetoJson extra = ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("npc", navio.npcId())
				.put("capitao", navio.capitao())
				.put("acao", escolha.acao().name())
				.put("oponente", escolha.oponente())
				.put("custo", BigDecimal.valueOf(aplicado.custo()))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.build();
		preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
				.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
		estadoRumores.definirResolucaoGloria(jogadorId, new ResolucaoGloria(escolha.cartaId(), nome,
				gloria.efeitoCodigo(), detalhe, false));
		registrarResolucaoGloria(jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
		estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(), gloria.efeitoCodigo(),
				detalhe, extra));
		registrarEventoCombate(jogadorId, "COMBATE_ESCOLTA", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
		if (escolha.acao() == EfeitoEscoltaGloria.Acao.LUTAR) {
			estadoCombateNaval.registrarEscolta(jogadorId, navio.npcId());
			continuarFasePreRodadaCombate(combateNaval());
		} else {
			maquinaCombateNaval.encerrarCombate(Combate.Desfecho.SEM_VENCEDOR, null, null, detalhe);
			continuarCombate();
		}
	}

	/**
	 * Oferece o navio alternativo de missão no início do combate naval quando o
	 * dono da missão ativa tem um NPC elegível na mesma zona ou em zona adjacente
	 * (ex.: Reunir poder: o primeiro NPC pirata ativo é o "Alerta Pirata").
	 * Confirmar o uso move o NPC à zona do jogador e passa a usá-lo como
	 * combatente no lugar do navio próprio; recusar (ou não haver NPC elegível)
	 * segue o combate normal. Jogadores já escoltados por navio naval não
	 * recebem a oferta.
	 */
	private boolean abrirDecisaoInicioCombateNavioMissao(Combate combate) {
		if (combate == null || combate.encerrado() || combate.rodada() != 1) {
			return false;
		}
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!jogadores.contains(participante) || estadoCombateNaval.navioMissaoDecidido(participante)) {
				continue;
			}
			if (escoltaNavalAtivaDe(participante).isPresent()) {
				estadoCombateNaval.marcarNavioMissaoDecidido(participante);
				continue;
			}
			Missao missao = missaoAtivaDoJogador(participante);
			Optional<EfeitoCombateNavioMissao> capacidade = capacidadeNavioMissao(missao);
			if (capacidade.isEmpty()) {
				estadoCombateNaval.marcarNavioMissaoDecidido(participante);
				continue;
			}
			String oponente = combate.oponenteDe(participante);
			ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
			Optional<EfeitoCombateNavioMissao.Navio> navio = capacidade.get().navioDisponivel(contexto,
					participante, missao, oponente);
			if (navio.isEmpty()) {
				estadoCombateNaval.marcarNavioMissaoDecidido(participante);
				continue;
			}
			String opcaoUsar = EfeitoCombateNavioMissao.opcaoUsar(navio.get().npcId());
			List<String> opcoes = List.of(OPCAO_NAO_USAR, opcaoUsar);
			String descricao = capacidade.get().descricaoOferta(contexto, participante, missao, navio.get(),
					oponente);
			String idDecisao = DECISAO_COMBATE_NAVIO_MISSAO + (proximoIdDecisao++);
			abrirDecisaoTipada(idDecisao, participante, descricao, opcoes, List.of(),
					new ContinuacaoDecisao.ContinuacaoCombateNavioMissao(participante, missao.id(),
							navio.get().npcId(), opcaoUsar),
					ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
			return true;
		}
		return false;
	}

	private Optional<EfeitoCombateNavioMissao> capacidadeNavioMissao(Missao missao) {
		if (missao == null) {
			return Optional.empty();
		}
		return RegistroEfeitos.PADRAO.missao()
				.obter(missao.detalhes().efeito().codigo(), EfeitoCombateNavioMissao.class);
	}

	private void executarCombateNavioMissao(ContinuacaoDecisao.ContinuacaoCombateNavioMissao escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		estadoCombateNaval.marcarNavioMissaoDecidido(jogadorId);
		if (!escolha.opcaoUsar().equals(opcaoNormalizada)) {
			continuarFasePreRodadaCombate(combateNaval());
			return;
		}
		Missao missao = missaoAtivaDoJogador(jogadorId);
		if (missao != null && !missao.id().equals(escolha.missaoId())) {
			missao = null;
		}
		Optional<EfeitoCombateNavioMissao> capacidade = capacidadeNavioMissao(missao);
		if (capacidade.isEmpty() || combateNaval() == null || combateNaval().encerrado()) {
			continuarFasePreRodadaCombate(combateNaval());
			return;
		}
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		String oponente = combateNaval().oponenteDe(jogadorId);
		Optional<EfeitoCombateNavioMissao.Navio> navio = capacidade.get()
				.navioDisponivel(contexto, jogadorId, missao, oponente)
				.filter(candidato -> candidato.npcId().equals(escolha.npcId()));
		if (navio.isEmpty()) {
			registrarMensagemPrivada(jogadorId,
					nomeMissaoTexto(missao) + ": o navio " + EfeitoCombateNavioMissao.NOME_ALERTA_PIRATA
							+ " não está mais disponível; o combate segue com o seu navio");
			continuarFasePreRodadaCombate(combateNaval());
			return;
		}
		String detalhe = capacidade.get().ativar(contexto, jogadorId, missao, navio.get());
		estadoCombateNaval.registrarNavioMissao(jogadorId, navio.get().npcId());
		registrarEventoCombate(jogadorId, "COMBATE_ALERTA_PIRATA", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
		continuarFasePreRodadaCombate(combateNaval());
	}

	private static String nomeMissaoTexto(Missao missao) {
		String nome = missao == null || missao.detalhes() == null ? ""
				: missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Missão" : nome.trim();
	}

	/**
	 * Derrota o navio alternativo de missão durante o combate naval: o NPC é
	 * removido sem saque nem prêmio de NPC hostil e o combate continua com o
	 * navio próprio do jogador na mesma batalha.
	 */
	private void derrotarNavioMissaoCombate(String jogadorId, String npcId) {
		estadoCombateNaval.removerNavioMissao(jogadorId);
		Missao missao = missaoAtivaDoJogador(jogadorId);
		Optional<EfeitoCombateNavioMissao> capacidade = capacidadeNavioMissao(missao);
		String detalhe = capacidade
				.map(efeito -> efeito.descricaoDerrota(new ContextoEfeitoPartida(this), jogadorId, missao,
						npcId))
				.orElse(EfeitoCombateNavioMissao.NOME_ALERTA_PIRATA
						+ ": o navio alternativo da missão foi derrotado; o combate continua com o seu navio");
		if (npcPorId(npcId).isPresent()) {
			removerNpcDerrotado(npcId);
		}
		registrarEventoCombate(jogadorId, "COMBATE_ALERTA_PIRATA_DERROTADO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		versao++;
	}

	private boolean abrirDecisaoInicioCombateNaval(Combate combate) {
		if (preparacao == null || combate == null || combate.encerrado() || combate.rodada() != 1) {
			return false;
		}
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!jogadores.contains(participante)
					|| estadoCombateNaval.inicioCombateDecidido(participante)) {
				continue;
			}
			if (preparacao.cartasGloria(participante).size() > limiteMaoGloria(participante)) {
				estadoCombateNaval.marcarInicioCombateDecidido(participante);
				continue;
			}
			for (Carta carta : preparacao.cartasGloria(participante)) {
				Gloria gloria = new Gloria(carta);
				if (!gloria.efeitoProvisorioAplicavel()
						|| !gloria.podeSerUsadaEm(ContextoUso.COMBATE_NAVAL)) {
					continue;
				}
				Optional<EfeitoInicioCombate> capacidade = RegistroEfeitos.PADRAO.gloria()
						.obter(gloria.efeitoCodigo(), EfeitoInicioCombate.class);
				if (capacidade.isEmpty() || !capacidade.get()
						.atuaEm(EfeitoInicioCombate.Momento.ANTES_PRIMEIRA_RODADA_NAVAL,
								ContextoUso.COMBATE_NAVAL)) {
					continue;
				}
				String oponente = combate.oponenteDe(participante);
				if (jogadores.contains(oponente)
						&& jogadorImuneAEfeito(oponente, gloria.efeitoCodigo())) {
					String nomeBloqueado = nomeCartaGloria(gloria);
					String rotuloImune = rotuloEspecialistaImune(oponente, gloria.efeitoCodigo());
					registrarMensagemPrivada(participante, nomeBloqueado + ": bloqueada — " + oponente
							+ " é imune a " + nomeBloqueado
							+ (rotuloImune.isBlank() ? "" : " (" + rotuloImune + ")"));
					registrarMensagemPrivada(oponente, "Imune por "
							+ (rotuloImune.isBlank() ? "especialista" : rotuloImune)
							+ ": " + nomeBloqueado + " de " + participante + " bloqueada");
					continue;
				}
				List<String> opcoes = new ArrayList<>();
				for (Combate.Acao acao : Combate.Acao.values()) {
					opcoes.add(acao.name());
				}
				opcoes.add(OPCAO_NAO_USAR);
				String nome = gloria.detalhes().nome().isBlank() ? "Carta de glória"
						: gloria.detalhes().nome();
				String id = "COMBATE_INICIO_GLORIA_" + (proximoIdDecisao++);
				String descricao = "Usar " + nome
						+ ": escolha a ação de combate para proteger na primeira rodada "
						+ "(impede armas de longo alcance contra você)";
				abrirDecisaoTipada(id, participante, descricao, opcoes, List.of(),
						new ContinuacaoDecisao.ContinuacaoCombateInicioGloria(participante, carta.id(),
								gloria.efeitoCodigo(), nome),
						ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
				return true;
			}
			estadoCombateNaval.marcarInicioCombateDecidido(participante);
		}
		return false;
	}

	private void executarCombateInicioGloria(
			ContinuacaoDecisao.ContinuacaoCombateInicioGloria escolha, String opcao) {
		String jogadorId = escolha.jogadorId();
		if (!OPCAO_NAO_USAR.equals(opcao)) {
			String oponente = combateNaval() == null ? null : combateNaval().oponenteDe(jogadorId);
			if (oponente != null && jogadores.contains(oponente)
					&& jogadorImuneAEfeito(oponente, escolha.codigoEfeito())) {
				String rotuloImune = rotuloEspecialistaImune(oponente, escolha.codigoEfeito());
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						escolha.nomeCarta() + " bloqueada: " + oponente + " é imune a "
								+ escolha.nomeCarta()
								+ (rotuloImune.isBlank() ? "" : " (" + rotuloImune + ")"));
			}
			Carta carta = preparacao.cartasGloria(jogadorId).stream()
					.filter(candidata -> candidata.id().equals(escolha.cartaId()))
					.findFirst().orElseThrow(() -> ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
							"Carta de glória não pertence ao jogador: " + escolha.cartaId())
							.comContexto("carta", escolha.cartaId())
							.paraRegraJogoException());
			Gloria gloria = new Gloria(carta);
			String detalhe = RegistroEfeitos.PADRAO.gloria().obter(escolha.codigoEfeito())
					.map(efeito -> efeito.aplicarEscolha(new ContextoEfeitoPartida(this), jogadorId,
							gloria, opcao, DadosEscolhaGloria.vazios()))
					.orElse("Carta de glória: proteção de início de combate registrada");
			preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
					.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
			ObjetoJson extra = ObjetoJson.builder()
					.put("acaoProtegida", opcao)
					.put("nomeCarta", escolha.nomeCarta())
					.build();
			registrarResolucaoGloria(jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
			estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, carta, escolha.codigoEfeito(),
					detalhe, extra));
			registrarEventoCombate(jogadorId, "COMBATE_INICIO_GLORIA", detalhe);
			registrarMensagemPrivada(jogadorId, detalhe);
		}
		estadoCombateNaval.marcarInicioCombateDecidido(jogadorId);
		continuarAposInicioCombateNaval();
	}

	private void continuarAposInicioCombateNaval() {
		Combate combate = combateNaval();
		if (combate == null) {
			return;
		}
		continuarFasePreRodadaCombate(combate);
	}

	/**
	 * Resolve Armas de longo alcance antes da primeira rodada naval: cada
	 * participante com a modificação rola 1 dado por Canhão e enfileira 1 impacto
	 * por sucesso no oponente. Tiro de Corrente e Tiros de Estilhaços não são
	 * aplicáveis a esses impactos (resolvidos antes da rodada de armas). A
	 * proteção de início de combate ativa contra o alvo bloqueia o disparo.
	 */
	private void aplicarArmasDeLongoAlcance(Combate combate) {
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!jogadores.contains(participante)) {
				continue;
			}
			Optional<DisparoAntesPrimeiraRodadaModificacao> capacidade = RegistroModificacoes.PADRAO
					.capacidadeDeAlguma(modificacoesDe(participante),
							DisparoAntesPrimeiraRodadaModificacao.class);
			if (capacidade.isEmpty() || !capacidade.get().podeDispararAntes(contextoUso)) {
				continue;
			}
			DisparoAntesPrimeiraRodadaModificacao efeito = capacidade.get();
			String oponente = combate.oponenteDe(participante);
			Optional<EstadoCombateNaval.ProtecaoInicioCombate> protecao = estadoCombateNaval
					.protecaoInicioCombateDe(oponente)
					.filter(EstadoCombateNaval.ProtecaoInicioCombate::bloqueiaArmasLongoAlcance);
			if (protecao.isPresent()) {
				String detalhe = protecao.get().nomeCarta() + ": proteção ativa — armas de longo alcance de "
						+ participante + " bloqueadas contra " + oponente
						+ " (ação protegida " + protecao.get().acao() + ")";
				registrarEventoCombate(participante, "COMBATE_MODIFICACAO", detalhe);
				registrarMensagemPrivada(participante, detalhe);
				registrarMensagemPrivada(oponente, detalhe);
				continue;
			}
			int dados = efeito.dadosDisparo(canhoesAtuaisParticipante(participante));
			if (dados <= 0) {
				continue;
			}
			Rolagem rolagem = dado.rolar(dados);
			int impactos = rolagem.sucessos();
			maquinaCombateNaval.enfileirarImpactosAntecipados(participante, oponente, impactos);
			String detalhe = "Armas de longo alcance de " + participante + ": " + dados
					+ " dado(s) rolado(s) " + rolagem.dados() + "; " + impactos + " impacto(s) em "
					+ oponente;
			registrarEventoCombate(participante, "COMBATE_MODIFICACAO", detalhe);
			registrarMensagemPrivada(participante, detalhe);
		}
	}

	private void abrirCombateInterno(String agressorId, String defensorId, Runnable aoTerminar) {
		if (combateNaval() != null && !combateNaval().encerrado()) {
			return;
		}
		if (decisaoEmAberto != null) {
			return;
		}
		Combate combate = prepararCombateNaval(agressorId, defensorId);
		aoTerminarCombate = aoTerminar;
		iniciarFasePreRodadaCombate(combate);
	}

	private void validarParticipanteCombate(String participanteId) {
		if (participanteId != null && jogadores.contains(participanteId)) {
			return;
		}
		if (participanteId != null && npcPorId(participanteId).isPresent()) {
			return;
		}
		throw new RegraJogoException(RegraJogoException.ALVO_INVALIDO,
				"Participante de combate desconhecido: " + participanteId);
	}

	private Combate.TipoParticipante tipoParticipanteCombate(String participanteId) {
		if (jogadores.contains(participanteId)) {
			return Combate.TipoParticipante.JOGADOR;
		}
		if (npcPorId(participanteId).isPresent()) {
			return Combate.TipoParticipante.NPC;
		}
		return Combate.TipoParticipante.ADVERSARIO;
	}

	private void garantirControladorNpcEmCombate(Combate combate) {
		for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
			if (!combate.tipoDo(participante).equals(Combate.TipoParticipante.NPC)) {
				continue;
			}
			String oponente = combate.oponenteDe(participante);
			ControleNpc existente = estadoNpcs.controlePorChave(participante).orElse(null);
			if (existente != null && existente.oponenteId().equals(oponente)) {
				continue;
			}
			String controlador = null;
			for (String jogador : jogadores) {
				if (!jogador.equals(oponente)) {
					controlador = jogador;
					break;
				}
			}
			if (controlador == null) {
				throw new RegraJogoException(RegraJogoException.CONTROLADOR_INVALIDO,
						"Nenhum jogador disponível para controlar o NPC " + participante
								+ " em combate (oponente: " + oponente + ")");
			}
			designarControleNpc(participante, controlador, oponente);
		}
	}

	private void continuarCombate() {
		Optional<PassoCombate> passo = maquinaCombateNaval.avancar();
		if (passo.isPresent()) {
			tratarPassoCombate(passo.get());
		}
	}

	private void tratarPassoCombate(PassoCombate passo) {
		switch (passo) {
			case PassoCombate.FinalizarCombate ignored -> finalizarCombateAtual();
			case PassoCombate.PedidoDecisaoDeclaracao pedido -> abrirJanelaDeclaracaoCombate(pedido.declarante());
			case PassoCombate.PedidoDecisaoPuas pedido -> abrirJanelaPuas(pedido.donoId(), pedido.alvoId());
			case PassoCombate.PedidoDecisaoGloriaNavegacao pedido -> abrirJanelaGloriaNavegacao(
					pedido.jogadorId(), pedido.opcoes());
			case PassoCombate.PedidoDecisaoGanchos pedido -> abrirJanelaGanchos(pedido);
			case PassoCombate.PedidoDecisaoEvitarImpacto pedido -> abrirJanelaEvitarImpacto(pedido);
			case PassoCombate.PedidoDecisaoArmaEspecial pedido -> abrirJanelaArmaEspecial(pedido);
			case PassoCombate.PedidoDecisaoLocalImpacto pedido -> abrirJanelaLocalImpacto(pedido);
			case PassoCombate.PedidoDecisaoRepeticaoLocalImpactoEspecialista pedido ->
				abrirJanelaRepeticaoLocalImpactoEspecialista(pedido);
			case PassoCombate.PedidoDecisaoCascoReforcado pedido -> abrirJanelaCascoReforcado(pedido);
			case PassoCombate.PedidoDecisaoHabilidadeMudarLocal pedido -> abrirJanelaHabilidadeMudarLocal(pedido);
			case PassoCombate.PedidoDecisaoMitigacaoImpactoEspecialista pedido ->
				abrirJanelaMitigacaoImpactoEspecialista(pedido);
			case PassoCombate.PedidoDecisaoReacaoImpacto pedido -> abrirJanelaReacaoImpacto(pedido);
			case PassoCombate.PedidoDecisaoRecargaRapida pedido -> abrirJanelaRecargaRapida(pedido);
			case PassoCombate.PedidoDecisaoEvitarAbordagem pedido -> abrirJanelaEvitarAbordagem(pedido);
			case PassoCombate.PedidoDecisaoAjusteSucessosNavegacao pedido ->
				abrirJanelaAjusteSucessosNavegacao(pedido);
			case PassoCombate.PedidoDecisaoGloriaTripulacao pedido -> abrirJanelaGloriaTripulacao(pedido);
			case PassoCombate.PedidoDecisaoInterrupcaoMissao pedido -> abrirDecisaoInterrupcaoMissao(pedido);
			case PassoCombate.AguardandoDecisaoExterna ignored -> {
			}
		}
	}

	private void abrirEscolhaDadosGloriaNaval(String jogadorId, String cartaId, String alvo) {
		Carta cartaSelecionada = preparacao.cartasGloria(jogadorId).stream()
				.filter(carta -> carta.id().equals(cartaId)).findFirst().orElseThrow(
						() -> ErroDominio.de(CodigoErro.CARTA_NAO_POSSIDA,
								"Carta de glória não pertence ao jogador: " + cartaId)
								.comContexto("carta", cartaId)
								.paraRegraJogoException());
		validarAlvoRerrolagemNavegacao(jogadorId, cartaSelecionada, alvo);
		TestePericia original = "AGRESSOR".equals(alvo) ? combateNaval().testeAgressor()
				: combateNaval().testeDefensor();
		List<Integer> indices = java.util.stream.IntStream.range(0, original.quantidadeDados()).boxed().toList();
		Gloria gloria = new Gloria(cartaSelecionada);
		boolean repeteTodoOTeste = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoCombate.class)
				.map(EfeitoCombate::repeteTodoOTeste)
				.orElse(false);
		String nome = nomeCartaGloria(gloria);
		String alvoJogador = original.jogadorId();
		boolean alvoEhProprio = jogadorId.equals(alvoJogador);
		boolean jogadorAtirou = combateNaval().acaoDe(jogadorId) == Combate.Acao.ATIRAR;
		String descricao;
		if (repeteTodoOTeste) {
			if (alvoEhProprio) {
				descricao = nome + ": repetir todo o seu teste de Navegação ("
						+ original.sucessos() + " sucesso(s))?";
			} else if (jogadorAtirou) {
				descricao = nome + ": obrigar " + alvoJogador
						+ " a repetir todo o teste de Navegação dele ("
						+ original.sucessos() + " sucesso(s))?";
			} else {
				descricao = nome + ": repetir o teste de Navegação de " + alvoJogador
						+ " (que declarou ATIRAR; " + original.sucessos() + " sucesso(s))?";
			}
		} else {
			descricao = "Selecione dados do teste de " + alvoJogador
					+ " (nenhum selecionado = todos).";
		}
		String id = "COMBATE_GLORIA_DADOS_" + alvo + "_" + (proximoIdDecisao++);
		abrirDecisaoTipada(id, jogadorId, descricao,
				List.of(OPCAO_NAO_USAR, ACAO_USAR_CARTA_GLORIA), repeteTodoOTeste ? List.of() : indices,
				new ContinuacaoDecisao.ContinuacaoCombateGloriaDados(jogadorId, cartaId, alvo, original, indices),
				new ValidadorDecisao.ValidadorCombateGloriaDados(jogadorId, cartaId), AposResolver.NENHUM);
	}

	private void abrirJanelaDeclaracaoCombate(String declarante) {
		String dono = donoDecisaoParticipante(declarante);
		List<String> opcoes = acoesLegaisParticipante(declarante).stream().map(Enum::name).toList();
		String idDecisao = "COMBATE_DECLARACAO_" + (proximoIdDecisao++);
		String descricao = "Combate naval (rodada " + combateNaval().rodada() + "): " + declarante
				+ " declara sua ação";
		abrirDecisaoTipada(idDecisao, dono, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateDeclaracao(declarante),
				new ValidadorDecisao.ValidadorCombateParticipante(declarante, true), AposResolver.NENHUM);
	}

	private void abrirJanelaPuas(String donoId, String alvoId) {
		String idDecisao = "COMBATE_PUAS_" + (proximoIdDecisao++);
		List<String> opcoes = List.of(OPCAO_USAR_PUAS, OPCAO_NAO_USAR);
		abrirDecisaoTipada(idDecisao, donoDecisaoParticipante(donoId),
				"Puas de " + donoId + ": causar um impacto em " + alvoId
						+ " após a declaração de fuga?",
				opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombatePuas(donoId, alvoId),
				new ValidadorDecisao.ValidadorCombateParticipante(donoId, false),
				AposResolver.NENHUM);
	}

	private void abrirJanelaGloriaNavegacao(String jogadorId, List<String> opcoes) {
		String id = "COMBATE_GLORIA_NAVEGACAO_" + (proximoIdDecisao++);
		abrirDecisaoTipada(id, jogadorId, descricaoGloriaNavegacao(jogadorId, opcoes), opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateGloriaNavegacao(jogadorId),
				new ValidadorDecisao.ValidadorCombateGloriaNavegacao(opcoes), AposResolver.NENHUM);
	}

	private String descricaoGloriaNavegacao(String jogadorId, List<String> opcoes) {
		boolean temRerrolarCanhao = false;
		for (String opcao : opcoes) {
			int separador = opcao == null ? -1 : opcao.indexOf('@');
			if (separador <= 0) {
				continue;
			}
			String cartaId = opcao.substring(0, separador);
			Carta carta = preparacao == null ? null
					: preparacao.cartasGloria(jogadorId).stream()
							.filter(item -> item.id().equals(cartaId)).findFirst().orElse(null);
			if (carta != null && EfeitoCarta.RERROLAR_CANHAO.equals(new Gloria(carta).efeitoCodigo())) {
				temRerrolarCanhao = true;
				break;
			}
		}
		Combate combate = combateNaval();
		if (!temRerrolarCanhao || combate == null) {
			return "Escolha uma carta e o teste de Navegação que deseja repetir.";
		}
		String oponenteId = combate.oponenteDe(jogadorId);
		if (combate.acaoDe(jogadorId) != Combate.Acao.ATIRAR) {
			return "Rerrolar canhão: repetir o teste de Navegação de " + oponenteId
					+ " (que declarou ATIRAR).";
		}
		boolean oponenteImune = jogadorImuneAEfeito(oponenteId, EfeitoCarta.RERROLAR_CANHAO);
		String rotuloImune = oponenteImune
				? rotuloEspecialistaImune(oponenteId, EfeitoCarta.RERROLAR_CANHAO) : "";
		return "Rerrolar canhão: ao atirar, repetir todo o seu teste de Navegação ou obrigar o oponente "
				+ "a repetir o dele."
				+ (oponenteImune
						? " O oponente é imune a Rerrolar canhão"
								+ (rotuloImune.isBlank() ? "" : " (" + rotuloImune + ")")
								+ ": só é possível repetir o próprio teste."
						: "");
	}

	private void abrirJanelaGloriaTripulacao(PassoCombate.PedidoDecisaoGloriaTripulacao pedido) {
		String jogadorId = pedido.jogadorId();
		TestePericia testeProprio = pedido.primeiroId().equals(jogadorId)
				? pedido.testePrimeiro() : pedido.testeSegundo();
		TestePericia testeOponente = pedido.primeiroId().equals(jogadorId)
				? pedido.testeSegundo() : pedido.testePrimeiro();
		String oponenteId = testeOponente.jogadorId();
		boolean oponenteImune = jogadorImuneAEfeito(oponenteId, EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO);
		List<String> opcoes = new ArrayList<>();
		LinkedHashSet<String> nomes = new LinkedHashSet<>();
		boolean especialistaDisponivel = pedido.especialistaDisponivel()
				&& maquinaCombateTripulacao.podeUsarEspecialistaRodada(jogadorId)
				&& testeProprio.quantidadeDados() > 0;
		String rotuloEspecialista = especialistaDisponivel
				? rotuloEspecialistaRerrolarLideranca(jogadorId) : "";
		if (especialistaDisponivel) {
			for (int indice = 0; indice < testeProprio.quantidadeDados(); indice++) {
				opcoes.add(EfeitoCombateTripulacaoEspecialista.OPCAO_RERROLAR_LIDERANCA + "@" + indice);
			}
		}
		for (String cartaId : pedido.cartas()) {
			Carta carta = preparacao == null ? null
					: preparacao.cartasGloria(jogadorId).stream()
							.filter(item -> item.id().equals(cartaId)).findFirst().orElse(null);
			if (carta == null) {
				continue;
			}
			Gloria gloria = new Gloria(carta);
			Optional<EfeitoCombate> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoCombate.class);
			if (capacidade.isEmpty()
					|| !capacidade.get().podeRerrolarEm(ContextoUso.COMBATE_TRIPULACAO)
					|| !gloria.efeitoProvisorioAplicavel()
					|| !gloria.podeSerUsadaEm(ContextoUso.COMBATE_TRIPULACAO)) {
				continue;
			}
			boolean podeProprio = testeProprio.quantidadeDados() > 0;
			boolean podeOponente = testeOponente.quantidadeDados() > 0
					&& capacidade.get().permiteForcarOponente() && !oponenteImune;
			if (!podeProprio && !podeOponente) {
				continue;
			}
			if (podeProprio) {
				opcoes.add(cartaId + "@" + OPCAO_RERROLAR_TESTE_PROPRIO);
			}
			if (podeOponente) {
				opcoes.add(cartaId + "@" + OPCAO_RERROLAR_TESTE_OPONENTE);
			}
			nomes.add(nomeCartaGloria(gloria));
		}
		if (opcoes.isEmpty()) {
			continuarCombateTripulacao();
			return;
		}
		opcoes.add(OPCAO_NAO_USAR);
		StringBuilder descricao = new StringBuilder();
		if (!nomes.isEmpty()) {
			descricao.append(String.join(", ", nomes))
					.append(": rerrolar dados de Liderança no combate de tripulação — repetir qualquer ")
					.append("quantidade de dados do seu teste ou do teste de ").append(oponenteId)
					.append(". A carta é consumida ao confirmar.");
		}
		if (especialistaDisponivel) {
			if (descricao.length() > 0) {
				descricao.append(' ');
			}
			descricao.append(rotuloEspecialista)
					.append(": repetir 1 dado próprio do teste de Liderança por rodada (1 uso por rodada; ")
					.append("sucessos atuais: ").append(testeProprio.sucessos())
					.append("). Escolha qual dado repetir.");
		}
		if (oponenteImune && !nomes.isEmpty()) {
			String rotuloImune = rotuloEspecialistaImune(oponenteId,
					EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO);
			if (descricao.length() > 0) {
				descricao.append(' ');
			}
			descricao.append("O oponente é imune a Rerrolar combate de tripulação")
					.append(rotuloImune.isBlank() ? "" : " (" + rotuloImune + ")")
					.append(": só é possível repetir o próprio teste.");
		}
		String idDecisao = DECISAO_COMBATE_TRIPULACAO_GLORIA + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao.toString(), opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateTripulacaoGloria(jogadorId, pedido.primeiroId(),
						pedido.segundoId(), pedido.testePrimeiro(), pedido.testeSegundo()),
				new ValidadorDecisao.ValidadorCombateGloriaNavegacao(opcoes), AposResolver.NENHUM);
	}

	private void abrirJanelaGanchos(PassoCombate.PedidoDecisaoGanchos pedido) {
		String idDecisao = "COMBATE_GANCHOS_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, donoDecisaoParticipante(pedido.participante()),
				"Ganchos de " + pedido.participante() + " após escolher abordar: repetir dados de Navegação? "
						+ "Selecione os dados (vazio = todos).",
				List.of(OPCAO_USAR_GANCHOS, OPCAO_NAO_USAR), pedido.dadosSelecionaveis(),
				new ContinuacaoDecisao.ContinuacaoCombateGanchos(pedido.participante(), pedido.armaId(),
						pedido.original()),
				new ValidadorDecisao.ValidadorCombateParticipante(pedido.participante(), false),
				AposResolver.NENHUM);
	}

	private void abrirJanelaEvitarImpacto(PassoCombate.PedidoDecisaoEvitarImpacto pedido) {
		String idDecisao = "COMBATE_HABILIDADE_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, donoDecisaoParticipante(pedido.participante()),
				"Habilidade do capitão " + pedido.habilidade().codigo()
						+ ": evitar um impacto de canhão causado por " + pedido.oponente()
						+ " antes de definir os locais?",
				List.of(OPCAO_USAR_HABILIDADE, OPCAO_NAO_USAR), List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateEvitarImpacto(pedido.participante(),
						pedido.participanteAgressor(), pedido.oponente(), pedido.habilidade()),
				new ValidadorDecisao.ValidadorCombateParticipante(pedido.participante(), false),
				AposResolver.NENHUM);
	}

	private void abrirJanelaArmaEspecial(PassoCombate.PedidoDecisaoArmaEspecial pedido) {
		String idDecisao = "COMBATE_ARMA_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, donoDecisaoParticipante(pedido.donoId()),
				"Arma especial após rolar localizações: usar " + pedido.armaId() + " ("
						+ pedido.tipo().rotulo() + ") para direcionar sucessos a "
						+ pedido.tipo().localRedirecionado().name() + "?",
				List.of(pedido.armaId(), OPCAO_NAO_USAR), List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateArmaEspecial(pedido.donoId(), pedido.armaId(),
						pedido.tipo()),
				new ValidadorDecisao.ValidadorCombateParticipante(pedido.donoId(), false),
				AposResolver.NENHUM);
	}

	private void abrirJanelaLocalImpacto(PassoCombate.PedidoDecisaoLocalImpacto pedido) {
		ImpactoPendente imp = pedido.impacto();
		String dono = donoDecisaoParticipante(imp.alvoId);
		List<String> opcoes = LocalizacaoDano.locaisDeEscolha().stream().map(Enum::name).toList();
		String idDecisao = "COMBATE_LOCAL_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, dono,
				"Impacto de sucesso em " + imp.alvoId + ": escolha o local atingido",
				opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateLocalImpacto(pedido.indiceImpacto()),
				new ValidadorDecisao.ValidadorCombateParticipante(imp.alvoId, false),
				AposResolver.NENHUM);
	}

	/**
	 * Abre a decisão de repetição do dado de localização de impacto do
	 * especialista do atacante (ex.: Capitão atirador). A máquina só pede quando
	 * a capacidade está presente e o acerto ainda não usou a repetição.
	 */
	private void abrirJanelaRepeticaoLocalImpactoEspecialista(
			PassoCombate.PedidoDecisaoRepeticaoLocalImpactoEspecialista pedido) {
		ImpactoPendente imp = pedido.impacto();
		Optional<EfeitoLocalImpactoEspecialista> capacidade = repeticaoLocalImpactoEspecialistaDe(
				imp.origemId, imp.origemPuas);
		if (capacidade.isEmpty()) {
			continuarCombate();
			return;
		}
		String nome = capacidade.get().rotuloRepeticaoLocal();
		LocalizacaoDano.RolagemLocal atual = imp.rolagemEfetiva();
		String tipoDisparo = imp.origemPuas ? "disparo das Puas" : "acerto com canhões";
		String descricao = nome + ": " + tipoDisparo + " de " + imp.origemId + " em " + imp.alvoId
				+ " — repetir 1 dado de localização de impacto? Dado atual: "
				+ descreverRolagemLocal(atual)
				+ ". 1 repetição por acerto; a nova localização substitui a sorteada.";
		List<String> opcoes = List.of(EfeitoLocalImpactoEspecialista.OPCAO_REPETIR_LOCALIZACAO,
				OPCAO_NAO_USAR);
		String idDecisao = DECISAO_COMBATE_ESPECIALISTA_LOCAL + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, imp.origemId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateRepeticaoLocalImpacto(pedido.indiceImpacto(),
						imp.origemId, imp.alvoId, imp.origemPuas, atual, nome),
				new ValidadorDecisao.ValidadorCombateParticipante(imp.origemId, false),
				AposResolver.NENHUM);
	}

	private void abrirJanelaCascoReforcado(PassoCombate.PedidoDecisaoCascoReforcado pedido) {
		ImpactoPendente imp = pedido.impacto();
		String idDecisao = "COMBATE_CASCO_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, donoDecisaoParticipante(imp.alvoId),
				"Casco reforçado de " + imp.alvoId + ": absorver o impacto de " + imp.origemId + " em "
						+ pedido.local().name() + "?",
				List.of(OPCAO_USAR_CASCO_REFORCADO, OPCAO_NAO_USAR), List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateCascoReforcado(pedido.indiceImpacto(),
						pedido.local()),
				new ValidadorDecisao.ValidadorCombateParticipante(imp.alvoId, false), AposResolver.NENHUM);
	}

	private void abrirJanelaHabilidadeMudarLocal(PassoCombate.PedidoDecisaoHabilidadeMudarLocal pedido) {
		ImpactoPendente imp = pedido.impacto();
		String idDecisao = "COMBATE_HABILIDADE_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, donoDecisaoParticipante(imp.alvoId),
				"Habilidade do capitão " + pedido.habilidade().codigo()
						+ ": mudar o local do impacto recebido de " + imp.origemId + " (atual "
						+ pedido.atual().name() + ")?",
				pedido.opcoes(), List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateHabilidadeMudarLocal(pedido.indiceImpacto(),
						pedido.habilidade(), pedido.atual()),
				new ValidadorDecisao.ValidadorCombateParticipante(imp.alvoId, false), AposResolver.NENHUM);
	}

	private static final List<EfeitoReacaoImpacto.Tipo> TIPOS_REACAO_IMPLEMENTADOS = List.of(
			EfeitoReacaoImpacto.Tipo.REFLETIR, EfeitoReacaoImpacto.Tipo.CANCELAR);

	/**
	 * Abre a janela reativa de carta de glória ao impacto de canhão que está sendo
	 * resolvido (ex.: Tiro frouxo). Quando não há carta/reação elegível (ou o
	 * atacante possui modificação impeditiva), retoma a fila de impactos sem abrir
	 * decisão e o impacto original é aplicado ao alvo.
	 */
	/**
	 * Abre a decisão de cancelamento de impacto pelo especialista do alvo (ex.:
	 * Mestre atirador em {@code CANHOES}). A máquina só pede quando a capacidade
	 * aceita o local e o uso único da batalha está disponível.
	 */
	private void abrirJanelaMitigacaoImpactoEspecialista(
			PassoCombate.PedidoDecisaoMitigacaoImpactoEspecialista pedido) {
		ImpactoPendente imp = pedido.impacto();
		String nome = mitigacaoImpactoEspecialistaDe(imp.alvoId, pedido.local(), ContextoUso.COMBATE_NAVAL)
				.map(EfeitoMitigacaoImpactoEspecialista::rotuloMitigacaoImpacto)
				.orElse("Mestre atirador");
		String imunidades = nomesImunidadesEspecialista(imp.alvoId);
		String sufixoImunidade = imunidades.isBlank() ? ""
				: " O portador é imune a " + imunidades + ".";
		String descricao = nome + ": cancelar o impacto de " + imp.origemId + " em " + imp.alvoId
				+ " nos " + rotuloLocalImpacto(pedido.local())
				+ " (1 uso por batalha; uso restante: 1)?" + sufixoImunidade;
		String id = DECISAO_COMBATE_ESPECIALISTA_IMPACTO + (proximoIdDecisao++);
		abrirDecisaoTipada(id, imp.alvoId, descricao,
				List.of(OPCAO_USAR_ESPECIALISTA_IMPACTO, OPCAO_NAO_USAR), List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateMitigacaoImpactoEspecialista(pedido.indiceImpacto(),
						imp.alvoId, pedido.local(), nome),
				new ValidadorDecisao.ValidadorCombateParticipante(imp.alvoId, false), AposResolver.NENHUM);
	}

	private void abrirJanelaReacaoImpacto(PassoCombate.PedidoDecisaoReacaoImpacto pedido) {
		ImpactoPendente imp = pedido.impacto();
		List<String> opcoesReacao = opcoesReacaoImpacto(imp.alvoId, imp.origemId, pedido.local(),
				imp.origemPuas);
		if (opcoesReacao.isEmpty()) {
			continuarCombate();
			return;
		}
		List<String> opcoes = new ArrayList<>(opcoesReacao);
		opcoes.add(OPCAO_NAO_USAR);
		String descricao = nomesCartasReacao(imp.alvoId, opcoesReacao)
				+ ": cancelar o impacto de " + imp.origemId + " em " + imp.alvoId + " ("
				+ pedido.local().name() + ") e refleti-lo ao atacante " + imp.origemId + "?";
		String idDecisao = DECISAO_COMBATE_REACAO_IMPACTO + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, imp.alvoId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateReacaoImpacto(pedido.indiceImpacto(), imp.alvoId,
						imp.origemId, pedido.local()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
	}

	/**
	 * Descobre as reações de impacto disponíveis na mão do alvo para o local que
	 * está sendo resolvido, no formato {@code CARTA@TIPO}. A capacidade
	 * {@link EfeitoReacaoImpacto} declara os tipos, se aceita Puas e as
	 * modificações do atacante que impedem a reação.
	 */
	private List<String> opcoesReacaoImpacto(String alvoId, String origemId, LocalImpacto local,
			boolean origemPuas) {
		List<String> opcoes = new ArrayList<>();
		for (ReacaoImpactoDisponivel disponivel : reacoesImpactoDisponiveis(alvoId, local, origemPuas)) {
			List<TipoModificacao> modsAtacante = jogadores.contains(origemId) ? modificacoesDe(origemId)
					: List.of();
			List<TipoModificacao> impeditivas = disponivel.reacao().modificacoesAtacanteImpeditivas().stream()
					.filter(modsAtacante::contains).toList();
			if (!impeditivas.isEmpty()) {
				registrarMensagemPrivada(alvoId, nomeCartaGloria(disponivel.gloria())
						+ ": reação impedida — atacante usa " + rotulosModificacoes(impeditivas));
				continue;
			}
			if (jogadores.contains(origemId)
					&& jogadorImuneAEfeito(origemId, disponivel.gloria().efeitoCodigo())) {
				String nome = nomeCartaGloria(disponivel.gloria());
				String rotuloImune = rotuloEspecialistaImune(origemId, disponivel.gloria().efeitoCodigo());
				registrarMensagemPrivada(alvoId, nome + ": reação impedida — o atacante é imune a " + nome
						+ (rotuloImune.isBlank() ? "" : " (" + rotuloImune + ")"));
				continue;
			}
			for (EfeitoReacaoImpacto.Tipo tipo : TIPOS_REACAO_IMPLEMENTADOS) {
				if (disponivel.reacao().tiposReacao().contains(tipo)) {
					opcoes.add(disponivel.carta().id() + "@" + tipo.name());
				}
			}
		}
		return opcoes;
	}

	private record ReacaoImpactoDisponivel(Carta carta, Gloria gloria, EfeitoReacaoImpacto reacao) {
	}

	/**
	 * Lista cartas em mão do alvo cuja capacidade {@link EfeitoReacaoImpacto}
	 * aceita reagir ao local informado; impacto de Puas exige
	 * {@link EfeitoReacaoImpacto#reageAPuas()}.
	 */
	private List<ReacaoImpactoDisponivel> reacoesImpactoDisponiveis(String alvoId, LocalImpacto local,
			boolean origemPuas) {
		List<ReacaoImpactoDisponivel> reacoes = new ArrayList<>();
		if (preparacao == null || alvoId == null || !jogadores.contains(alvoId)
				|| preparacao.cartasGloria(alvoId).size() > limiteMaoGloria(alvoId)) {
			return reacoes;
		}
		for (Carta carta : preparacao.cartasGloria(alvoId)) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()
					|| !gloria.podeSerUsadaEm(ContextoUso.COMBATE_NAVAL)) {
				continue;
			}
			Optional<EfeitoReacaoImpacto> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoReacaoImpacto.class);
			if (capacidade.isEmpty()
					|| (origemPuas && !capacidade.get().reageAPuas())
					|| !capacidade.get().podeReagirEm(local, ContextoUso.COMBATE_NAVAL)) {
				continue;
			}
			reacoes.add(new ReacaoImpactoDisponivel(carta, gloria, capacidade.get()));
		}
		return reacoes;
	}

	private boolean existeReacaoImpactoPuas(String alvoId, LocalImpacto local) {
		return !reacoesImpactoDisponiveis(alvoId, local, true).isEmpty();
	}

	/**
	 * Abre a janela reativa de carta de glória à abordagem bem-sucedida do
	 * oponente (ex.: Evitar abordagem). Quando não há carta elegível, o alvo não
	 * é jogador, ou o abordador usou Ganchos (exceção "salvo com ganchos"), a
	 * decisão não é aberta e o combate de tripulação inicia normalmente.
	 */
	private void abrirJanelaEvitarAbordagem(PassoCombate.PedidoDecisaoEvitarAbordagem pedido) {
		String alvoId = pedido.alvoId();
		List<String> opcoes = new ArrayList<>();
		List<String> nomes = new ArrayList<>();
		for (EvitarAbordagemDisponivel disponivel : evitarAbordagemDisponiveis(alvoId)) {
			if (pedido.abordadorUsouGanchos() && disponivel.capacidade().impedidoPorGanchosDoAbordador()) {
				registrarMensagemPrivada(alvoId, nomeCartaGloria(disponivel.gloria())
						+ ": cancelamento da abordagem impedido — o abordador usou Ganchos");
				continue;
			}
			opcoes.add(disponivel.carta().id() + "@" + OPCAO_TIPO_CANCELAR_ABORDAGEM);
			nomes.add(nomeCartaGloria(disponivel.gloria()));
		}
		if (opcoes.isEmpty()) {
			continuarCombate();
			return;
		}
		String descricao = String.join(", ", nomes) + ": cancelar a abordagem bem-sucedida de "
				+ pedido.abordadorId() + " contra " + alvoId
				+ "? O combate naval continua e a carta é consumida";
		opcoes.add(OPCAO_NAO_USAR);
		String idDecisao = DECISAO_COMBATE_EVITAR_ABORDAGEM + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, alvoId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateEvitarAbordagem(pedido.abordadorId(), alvoId,
						pedido.abordadorUsouGanchos()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
	}

	private void abrirJanelaAjusteSucessosNavegacao(
			PassoCombate.PedidoDecisaoAjusteSucessosNavegacao pedido) {
		String jogadorId = pedido.jogadorId();
		String oponenteId = pedido.oponenteId();
		int sucessosProprios = combateNaval().sucessosAjustados(jogadorId);
		int sucessosOponente = combateNaval().sucessosAjustados(oponenteId);
		List<String> opcoes = new ArrayList<>();
		List<String> nomes = new ArrayList<>();
		for (String cartaId : pedido.cartas()) {
			Carta carta = preparacao == null ? null
					: preparacao.cartasGloria(jogadorId).stream()
							.filter(item -> item.id().equals(cartaId)).findFirst().orElse(null);
			if (carta == null) {
				continue;
			}
			Gloria gloria = new Gloria(carta);
			Optional<EfeitoAjusteSucessosNavegacao> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoAjusteSucessosNavegacao.class);
			if (capacidade.isEmpty()
					|| !capacidade.get().podeAjustarEm(ContextoUso.COMBATE_NAVAL)) {
				continue;
			}
			String nome = nomeCartaGloria(gloria);
			for (EfeitoAjusteSucessosNavegacao.TipoAjuste tipo : capacidade.get().tiposAjuste()) {
				if (tipo == EfeitoAjusteSucessosNavegacao.TipoAjuste.REMOVER_SUCESSO_OPONENTE
						&& sucessosOponente <= 0) {
					continue;
				}
				opcoes.add(cartaId + "@" + tipo.name());
				if (!nomes.contains(nome)) {
					nomes.add(nome);
				}
			}
		}
		if (opcoes.isEmpty()) {
			continuarCombate();
			return;
		}
		opcoes.add(OPCAO_NAO_USAR);
		String descricao = String.join(", ", nomes)
				+ ": sucessos da disputa de Navegação — você (" + jogadorId + "): " + sucessosProprios
				+ "; oponente (" + oponenteId + "): " + sucessosOponente
				+ ". Adicionar 1 sucesso próprio ou remover 1 do oponente? "
				+ "A carta é consumida ao confirmar e o desfecho da rodada é reavaliado.";
		String idDecisao = DECISAO_COMBATE_AJUSTE_SUCESSOS + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoCombateAjusteSucessosNavegacao(jogadorId, oponenteId),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
	}

	/**
	 * Lista cartas em mão do jogador cuja capacidade
	 * {@link EfeitoAjusteSucessosNavegacao} ajusta os sucessos após a disputa de
	 * Navegação com fuga no combate naval.
	 */
	private List<String> cartasGloriaAjustarSucessosNavegacao(String jogadorId) {
		if (preparacao == null || jogadorId == null || !jogadores.contains(jogadorId)
				|| preparacao.cartasGloria(jogadorId).size() > limiteMaoGloria(jogadorId)) {
			return List.of();
		}
		List<String> cartas = new ArrayList<>();
		for (Carta carta : preparacao.cartasGloria(jogadorId)) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()
					|| !gloria.podeSerUsadaEm(ContextoUso.COMBATE_NAVAL)) {
				continue;
			}
			Optional<EfeitoAjusteSucessosNavegacao> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoAjusteSucessosNavegacao.class);
			if (capacidade.isPresent() && capacidade.get().podeAjustarEm(ContextoUso.COMBATE_NAVAL)) {
				cartas.add(carta.id());
			}
		}
		return cartas;
	}

	private record EvitarAbordagemDisponivel(Carta carta, Gloria gloria, EfeitoEvitarAbordagem capacidade) {
	}

	/**
	 * Lista cartas em mão do alvo cuja capacidade {@link EfeitoEvitarAbordagem}
	 * cancela a abordagem bem-sucedida no combate naval.
	 */
	private List<EvitarAbordagemDisponivel> evitarAbordagemDisponiveis(String alvoId) {
		List<EvitarAbordagemDisponivel> disponiveis = new ArrayList<>();
		if (preparacao == null || alvoId == null || !jogadores.contains(alvoId)
				|| preparacao.cartasGloria(alvoId).size() > limiteMaoGloria(alvoId)) {
			return disponiveis;
		}
		for (Carta carta : preparacao.cartasGloria(alvoId)) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()
					|| !gloria.podeSerUsadaEm(ContextoUso.COMBATE_NAVAL)) {
				continue;
			}
			Optional<EfeitoEvitarAbordagem> capacidade = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoEvitarAbordagem.class);
			if (capacidade.isEmpty()
					|| !capacidade.get().podeEvitarAbordagemEm(ContextoUso.COMBATE_NAVAL)) {
				continue;
			}
			disponiveis.add(new EvitarAbordagemDisponivel(carta, gloria, capacidade.get()));
		}
		return disponiveis;
	}

	private static String rotulosModificacoes(List<TipoModificacao> modificacoes) {
		StringBuilder texto = new StringBuilder();
		for (TipoModificacao modificacao : modificacoes) {
			if (texto.length() > 0) {
				texto.append(", ");
			}
			texto.append(modificacao.rotulo());
		}
		return texto.toString();
	}

	private String nomesCartasReacao(String alvoId, List<String> opcoes) {
		LinkedHashSet<String> nomes = new LinkedHashSet<>();
		for (String opcao : opcoes) {
			int separador = opcao.indexOf('@');
			String cartaId = separador < 0 ? opcao : opcao.substring(0, separador);
			nomes.add(nomeCartaGloriaPorId(alvoId, cartaId));
		}
		return String.join(", ", nomes);
	}

	private String nomeCartaGloriaPorId(String alvoId, String cartaId) {
		if (preparacao == null || cartaId == null) {
			return "Carta de glória";
		}
		if (alvoId != null) {
			for (Carta carta : preparacao.cartasGloria(alvoId)) {
				String nome = carta.detalhes().nome();
				if (carta.id().equals(cartaId) && nome != null && !nome.isBlank()) {
					return nome;
				}
			}
		}
		for (Carta carta : preparacao.catalogo().cartas(TipoCarta.GLORIA)) {
			String nome = carta.detalhes().nome();
			if (carta.id().equals(cartaId) && nome != null && !nome.isBlank()) {
				return nome;
			}
		}
		return "Carta de glória";
	}

	private List<Combate.Acao> acoesLegaisParticipante(String participanteId) {
		return combateNaval().acoesLegaisPara(participanteId, mastrosDestruidosParticipante(participanteId),
				tripulacaoAtualParticipante(participanteId) <= 0, podeFugirParticipante(participanteId),
				canhoesAtuaisParticipante(participanteId));
	}

	private boolean podeFugirParticipante(String participanteId) {
		if (jogadores.contains(participanteId)) {
			return true;
		}
		Npc npc = npcPorId(participanteId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.ALVO_INVALIDO, "NPC desconhecido no combate: " + participanteId));
		String oponente = combateNaval().oponenteDe(participanteId);
		return ControleNpc.podeFugir(npc.canhoesAtuais(), npc.tripulacaoAtual(),
				canhoesAtuaisParticipante(oponente), tripulacaoAtualParticipante(oponente));
	}

	private String donoDecisaoParticipante(String participanteId) {
		if (jogadores.contains(participanteId)) {
			return participanteId;
		}
		Npc npc = npcPorId(participanteId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.ALVO_INVALIDO, "NPC desconhecido no combate: " + participanteId));
		String oponente = combateNaval().oponenteDe(participanteId);
		ControleNpc controle = estadoNpcs.controlePorChave(npc.id()).orElse(null);
		if (controle == null || !controle.oponenteId().equals(oponente)) {
			String controlador = null;
			for (String jogador : jogadores) {
				if (!jogador.equals(oponente)) {
					controlador = jogador;
					break;
				}
			}
			if (controlador == null) {
				throw new RegraJogoException(RegraJogoException.CONTROLADOR_INVALIDO,
						"Nenhum jogador disponível para controlar o NPC " + participanteId);
			}
			controle = designarControleNpc(participanteId, controlador, oponente);
		}
		return controle.controladorId();
	}

	private void validarDecisaoParticipante(String participanteId, String opcao, boolean acaoDeCombate) {
		if (jogadores.contains(participanteId)) {
			return;
		}
		ControleNpc controle = estadoNpcs.controlePorChave(participanteId).orElse(null);
		if (controle == null) {
			throw new RegraJogoException(RegraJogoException.CONTROLADOR_INVALIDO,
					"NPC sem controlador designado: " + participanteId);
		}
		if (controle.controladorDesconectado()) {
			throw new RegraJogoException(RegraJogoException.AGUARDANDO_CONTROLADOR,
					"Controlador do NPC desconectado: decisão aguarda reconexão");
		}
		if (acaoDeCombate) {
			Npc npc = npcPorId(participanteId).orElseThrow(() -> new RegraJogoException(
					RegraJogoException.ALVO_INVALIDO, "NPC desconhecido no combate: " + participanteId));
			String oponente = combateNaval().oponenteDe(participanteId);
			controle.validarEscolha(opcao, npc.canhoesAtuais(), npc.tripulacaoAtual(),
					canhoesAtuaisParticipante(oponente), tripulacaoAtualParticipante(oponente));
		}
	}

	/** NPC naval que substitui o jogador no combate corrente como escolta, se houver. */
	private Optional<String> escoltaNavalAtivaDe(String participanteId) {
		if (participanteId == null || !jogadores.contains(participanteId)) {
			return Optional.empty();
		}
		return estadoCombateNaval.escoltaDe(participanteId);
	}

	/** NPC de missão que substitui o jogador no combate corrente (ex.: Alerta Pirata), se houver. */
	private Optional<String> navioMissaoAtivoDe(String participanteId) {
		if (participanteId == null || !jogadores.contains(participanteId)) {
			return Optional.empty();
		}
		return estadoCombateNaval.navioMissaoDe(participanteId);
	}

	/** NPC que substitui o jogador no combate corrente (escolta ou navio alternativo de missão). */
	private Optional<String> navioAlternativoAtivoDe(String participanteId) {
		Optional<String> escolta = escoltaNavalAtivaDe(participanteId);
		return escolta.isPresent() ? escolta : navioMissaoAtivoDe(participanteId);
	}

	/** Indica se o NPC está sendo usado como escolta no combate corrente. */
	public synchronized boolean npcEmEscoltaAtiva(String npcId) {
		return npcId != null && estadoCombateNaval.escoltas().containsValue(npcId);
	}

	/** Indica se o NPC está sendo usado como navio alternativo de missão no combate corrente. */
	public synchronized boolean npcEmNavioMissaoAtiva(String npcId) {
		return npcId != null && estadoCombateNaval.naviosMissao().containsValue(npcId);
	}

	private Combate.CombatenteNaval estadoNaval(String participanteId) {
		if (jogadores.contains(participanteId)) {
			Optional<String> alternativo = navioAlternativoAtivoDe(participanteId);
			if (alternativo.isPresent()) {
				Npc npcAlternativo = npcPorId(alternativo.get()).orElse(null);
				if (npcAlternativo != null) {
					Navio navioAlternativo = npcAlternativo.navioBase();
					return new Combate.CombatenteNaval(participanteId, npcAlternativo.pericias().navegacao(),
							navioAlternativo.manobrabilidade(), npcAlternativo.canhoesAtuais(),
							npcAlternativo.tripulacaoAtual(), mastrosDestruidosParticipante(participanteId),
							List.of());
				}
			}
			Capitao capitao = preparacao == null ? null : preparacao.capitao(participanteId);
			int navegacao = capitao == null ? 0 : capitao.valor(Pericia.NAVEGACAO);
			Navio navio = preparacao == null ? null : preparacao.navio(participanteId);
			List<TestePericia.Modificador> mods = new ArrayList<>(ganchos.modificadoresTeste(this,
					participanteId, Pericia.NAVEGACAO, CONTEXTO_COMBATE_NAVAL));
			if (combateNaval() != null) {
				String oponente = combateNaval().oponenteDe(participanteId);
				if (oponente != null && !alvoEhPirata(oponente)) {
					mods.addAll(modificadorHabilidadeNavegacaoNaoPirata(participanteId));
				}
			}
			return new Combate.CombatenteNaval(participanteId, navegacao,
					navio == null ? 0 : navio.manobrabilidade(), canhoesAtuaisParticipante(participanteId),
					tripulacaoAtualDe(participanteId), mastrosDestruidosParticipante(participanteId), mods);
		}
		Npc npc = npcPorId(participanteId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.ALVO_INVALIDO, "NPC desconhecido no combate: " + participanteId));
		Navio navio = npc.navioBase();
		return new Combate.CombatenteNaval(participanteId, npc.pericias().navegacao(),
				navio.manobrabilidade(), npc.canhoesAtuais(), npc.tripulacaoAtual(),
				mastrosDestruidosParticipante(participanteId), List.of());
	}

	private Optional<ArmasEspeciais.Tipo> tipoArmaEspecial(String armaId) {
		Optional<ArmasEspeciais.Tipo> direto = ArmasEspeciais.classificarId(armaId);
		if (direto.isPresent() || preparacao == null || armaId == null) {
			return direto;
		}
		for (Carta carta : preparacao.catalogo().cartas(TipoCarta.ARMA_ESPECIAL)) {
			if (carta.id().equals(armaId)) {
				return ArmasEspeciais.classificar(carta);
			}
		}
		return Optional.empty();
	}

	/**
	 * Identidade oficial da arma especial: o tipo classificado (ganchos,
	 * correntes, estilhaços) quando confirmado no catálogo; sem classificação, o
	 * id da carta continua servindo como tipo provisório (IM-09).
	 */
	private String chaveTipoArmaEspecial(String armaId) {
		return tipoArmaEspecial(armaId).map(tipo -> "TIPO:" + tipo.name()).orElse("ID:" + armaId);
	}

	private TestePericia repetirTesteComNovoId(TestePericia repetido) {
		return new TestePericia("T" + (proximoTesteId++), repetido.jogadorId(), repetido.pericia(),
				repetido.valorPericia(), repetido.modificadores(), repetido.criterio(), repetido.contexto(),
				repetido.quantidadeDados(), repetido.rolagem());
	}

	private void gastarArma(String jogadorId, String armaId) {
		List<String> armas = new ArrayList<>(armasDe(jogadorId));
		if (armas.remove(armaId)) {
			definirArmas(jogadorId, armas);
		}
	}

	private int aplicarUmPontoDanoParticipante(String participanteId, LocalImpacto local) {
		if (jogadores.contains(participanteId)) {
			Optional<String> alternativo = navioAlternativoAtivoDe(participanteId);
			if (alternativo.isPresent()) {
				String npcId = alternativo.get();
				int descartadas = aplicarUmPontoDanoParticipante(npcId, local);
				if (local == LocalImpacto.CASCO
						&& navioMissaoAtivoDe(participanteId).filter(npcId::equals).isPresent()
						&& localDestruidoParticipante(npcId, LocalImpacto.CASCO)) {
					derrotarNavioMissaoCombate(participanteId, npcId);
				}
				return descartadas;
			}
			if (local == LocalImpacto.TRIPULACAO) {
				aplicarUmPontoDanoTripulacaoJogador(participanteId);
				return 0;
			}
			aplicarDano(participanteId, local, 1);
			if (local == LocalImpacto.CARGA) {
				return descartarCargaExcedenteAleatoria(participanteId);
			}
			return 0;
		}
		Npc npc = npcPorId(participanteId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.ALVO_INVALIDO, "Participante desconhecido no combate: " + participanteId));
		npc.aplicarDano(local, 1);
		return 0;
	}

	private int descartarCargaExcedenteAleatoria(String jogadorId) {
		List<Carga> cargas = new ArrayList<>(cargaDe(jogadorId));
		int capacidade = capacidadeCargaDisponivel(jogadorId);
		int descartadas = 0;
		while (cargas.size() > capacidade) {
			int indice = aleatoriedade().proximoInt(cargas.size());
			Carga descartada = cargas.remove(indice);
			if (preparacao != null) {
				descartarCartaCargaSeCatalogo(descartada.id());
			}
			descartadas++;
		}
		if (descartadas > 0) {
			definirCarga(jogadorId, cargas);
			registrarMensagemPrivada(jogadorId,
					"Dano em carga: " + descartadas + " carga(s) descartada(s) aleatoriamente");
		}
		return descartadas;
	}

	private void iniciarCombateTripulacaoPorAbordagem(String abordadorId, String alvoId) {
		contextoUso = ContextoUso.COMBATE_TRIPULACAO;
		fluxoTripulacao = new FluxoTripulacao(FluxoTripulacao.Tipo.ABORDAGEM, abordadorId, alvoId,
				contextoUso);
		Tripulacao tripulacao = maquinaCombateTripulacao.iniciarPorAbordagem(abordadorId, alvoId);
		concluirOuTratarPassoTripulacao(tripulacao, true);
	}

	private void concluirOuTratarPassoTripulacao(Tripulacao tripulacao, boolean dentroDoCombateNaval) {
		Optional<PassoCombate> passo = maquinaCombateTripulacao.passoPendente();
		if (passo.isPresent()) {
			tratarPassoCombate(passo.get());
			return;
		}
		concluirFluxoTripulacao(tripulacao, !dentroDoCombateNaval);
	}

	private void concluirFluxoTripulacao(Tripulacao tripulacao, boolean retomarCombateNaval) {
		FluxoTripulacao fluxo = fluxoTripulacao;
		fluxoTripulacao = null;
		if (fluxo == null) {
			return;
		}
		switch (fluxo.tipo()) {
			case AVULSO -> {
				if (tripulacao.vencedorId() != null || tripulacao.encerrado()) {
					processarConsequenciasTripulacaoAvulsa(fluxo.primeiroId(), fluxo.segundoId(), tripulacao);
				}
				registrarEventoCombate(fluxo.primeiroId(), "COMBATE_TRIPULACAO_FIM",
						"Combate de tripulação contra " + fluxo.segundoId() + ": "
								+ tripulacao.desfecho().name()
								+ (tripulacao.vencedorId() == null ? ""
										: " (vencedor " + tripulacao.vencedorId() + ")"));
				aplicarEspecialistasPosBatalha(fluxo.primeiroId(), fluxo.segundoId());
				estadoCombateTripulacao.limparAtual();
				contextoUso = fluxo.contextoAnterior();
				oferecerGloriaPosBatalhaVencedorTripulacao(tripulacao);
				encerrarTurnoSeJogadorMorto();
				versao++;
			}
			case ENTRE_JOGADORES -> {
				if (tripulacao.vencedorId() != null) {
					processarConsequenciasTripulacaoEntreJogadores(tripulacao);
				}
				registrarEventoCombate(fluxo.primeiroId(), "COMBATE_TRIPULACAO_FIM",
						"Combate de tripulação entre " + fluxo.primeiroId() + " e " + fluxo.segundoId()
								+ ": " + tripulacao.desfecho().name());
				aplicarEspecialistasPosBatalha(fluxo.primeiroId(), fluxo.segundoId());
				estadoCombateTripulacao.limparAtual();
				contextoUso = fluxo.contextoAnterior();
				oferecerGloriaPosBatalhaVencedorTripulacao(tripulacao);
				encerrarTurnoSeJogadorMorto();
				versao++;
			}
			case ABORDAGEM -> {
				String vencedorTripulacao = tripulacao.vencedorId();
				String perdedorTripulacao = tripulacao.perdedorId();
				String navioMissaoPerdedor = perdedorTripulacao == null ? null
						: estadoCombateNaval.navioMissaoDe(perdedorTripulacao).orElse(null);
				if (vencedorTripulacao != null && navioMissaoPerdedor != null
						&& !vencedorTripulacao.equals(perdedorTripulacao)) {
					// A tripulação do navio alternativo de missão foi derrotada na abordagem:
					// o NPC é removido e o combate continua com o navio próprio na mesma batalha.
					derrotarNavioMissaoCombate(perdedorTripulacao, navioMissaoPerdedor);
					estadoCombateTripulacao.limparAtual();
					contextoUso = ContextoUso.COMBATE_NAVAL;
					estadoCombateNaval.marcarAbordagemCancelada();
					if (retomarCombateNaval) {
						continuarCombate();
					}
				} else {
					if (vencedorTripulacao != null) {
						maquinaCombateNaval.encerrarCombate(Combate.Desfecho.VITORIA_TRIPULACAO,
								vencedorTripulacao, perdedorTripulacao,
								"Combate de tripulação vencido por " + vencedorTripulacao);
					} else {
						maquinaCombateNaval.encerrarCombate(Combate.Desfecho.SEM_VENCEDOR, null, null,
								"Combate de tripulação encerrado sem vencedor");
					}
					if (retomarCombateNaval) {
						continuarCombate();
					}
				}
			}
		}
		limparEstadoCombateMissaoTripulacao();
	}

	private void oferecerGloriaPosBatalhaVencedorTripulacao(Tripulacao tripulacao) {
		if (tripulacao == null || tripulacao.vencedorId() == null
				|| !jogadores.contains(tripulacao.vencedorId())
				|| capitaesMortos.contains(tripulacao.vencedorId())
				|| participanteAfundado(tripulacao.vencedorId())) {
			return;
		}
		oferecerGloriaPosBatalha(tripulacao.vencedorId(),
				EfeitoPosBatalha.Momento.APOS_COMBATE_TRIPULACAO, null);
	}

	private void continuarCombateTripulacao() {
		Optional<PassoCombate> passo = maquinaCombateTripulacao.avancar();
		if (passo.isPresent()) {
			tratarPassoCombate(passo.get());
			return;
		}
		Tripulacao tripulacao = estadoCombateTripulacao.atual();
		if (tripulacao != null) {
			concluirFluxoTripulacao(tripulacao, true);
		}
	}

	/**
	 * Pausa o combate de tripulação de missão após sobreviver a uma rodada para
	 * oferecer interromper (fugir) ou continuar, quando a estratégia da missão
	 * ativa o permite.
	 */
	private Optional<PassoCombate.PedidoDecisaoInterrupcaoMissao> pausaAposRodadaTripulacao(
			Tripulacao tripulacao) {
		if (tripulacao == null || tripulacao.encerrado() || tripulacao.numeroRodada() < 1
				|| adversarioCombateMissaoAtual == null || fluxoTripulacao == null) {
			return Optional.empty();
		}
		String jogadorId = fluxoTripulacao.primeiroId();
		if (!jogadores.contains(jogadorId)) {
			return Optional.empty();
		}
		Missao missao = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.COMBATE_TRIPULACAO);
		if (missao == null) {
			return Optional.empty();
		}
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia == null) {
			return Optional.empty();
		}
		EfeitoMissao.AdversarioCombateTripulacao adversario = adversarioCombateMissaoAtual;
		int tripulacaoJogador = tripulacao.tripulacaoDe(jogadorId);
		int tripulacaoAdversario = tripulacao.tripulacaoDe(adversario.id());
		Optional<String> oferta = estrategia.ofertaInterrupcaoCombateTripulacao(new ContextoEfeitoPartida(this),
				jogadorId, missao, adversario, tripulacao.numeroRodada(), tripulacaoJogador,
				tripulacaoAdversario);
		if (oferta.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new PassoCombate.PedidoDecisaoInterrupcaoMissao(jogadorId, adversario.id(),
				tripulacao.numeroRodada(), tripulacaoJogador, tripulacaoAdversario));
	}

	private void abrirDecisaoInterrupcaoMissao(PassoCombate.PedidoDecisaoInterrupcaoMissao pedido) {
		String jogadorId = pedido.jogadorId();
		Missao missao = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.COMBATE_TRIPULACAO);
		EfeitoMissao.AdversarioCombateTripulacao adversario = adversarioCombateMissaoAtual;
		if (missao == null || registroMissao(missao) == null || adversario == null
				|| !adversario.id().equals(pedido.adversarioId())) {
			continuarCombateTripulacao();
			return;
		}
		EfeitoMissao estrategia = registroMissao(missao);
		Optional<String> oferta = estrategia.ofertaInterrupcaoCombateTripulacao(new ContextoEfeitoPartida(this),
				jogadorId, missao, adversario, pedido.rodada(), pedido.tripulacaoJogador(),
				pedido.tripulacaoAdversario());
		if (oferta.isEmpty()) {
			continuarCombateTripulacao();
			return;
		}
		List<String> opcoes = List.of(EfeitoMissao.OPCAO_CONTINUAR_COMBATE_TRIPULACAO,
				EfeitoMissao.OPCAO_INTERROMPER_COMBATE_TRIPULACAO);
		String idDecisao = DECISAO_COMBATE_TRIPULACAO_MISSAO + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, oferta.get(), opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoMissaoCombateTripulacaoInterromper(jogadorId, missao.id(),
						adversario, pedido.rodada()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES);
	}

	/**
	 * Resolve Canhões giratórios (e outras modificações de combate de abordagem)
	 * antes do combate de tripulação: cada participante com a modificação rola
	 * seus dados e inflige o impacto no local configurado do oponente,
	 * independentemente de quem iniciou a abordagem. Devolve os impactos de
	 * canhão recém-causados para a oferta de recarga rápida.
	 */
	private List<RecargaPendente> aplicarCanhoesGiratoriosAbordagem(String abordadorId, String alvoId) {
		List<RecargaPendente> recargas = new ArrayList<>();
		for (String participante : List.of(abordadorId, alvoId)) {
			if (!jogadores.contains(participante)) {
				continue;
			}
			Optional<EfeitoCombateAbordagemModificacao> capacidade = RegistroModificacoes.PADRAO
					.capacidadeDeAlguma(modificacoesDe(participante),
							EfeitoCombateAbordagemModificacao.class);
			if (capacidade.isEmpty()) {
				continue;
			}
			EfeitoCombateAbordagemModificacao efeito = capacidade.get();
			if (!efeito.atuaEm(EfeitoCombateAbordagemModificacao.Momento.ANTES_COMBATE_TRIPULACAO,
					contextoUso)) {
				continue;
			}
			String oponente = participante.equals(abordadorId) ? alvoId : abordadorId;
			Rolagem rolagem = dado.rolar(efeito.dadosRolados());
			aplicarUmPontoDanoParticipante(oponente, efeito.localImpacto());
			String detalhe = "Canhões giratórios de " + participante + ": " + efeito.dadosRolados()
					+ " dado(s) rolado(s) " + rolagem.dados() + "; impacto em "
					+ efeito.localImpacto().name() + " de " + oponente;
			registrarEventoCombate(participante, "COMBATE_MODIFICACAO", detalhe);
			registrarMensagemPrivada(participante, detalhe);
			recargas.add(new RecargaPendente(participante, oponente, 1));
		}
		return recargas;
	}

	private List<TestePericia.Modificador> modificadoresLideranca(String participanteId) {
		if (!jogadores.contains(participanteId) || navioAlternativoAtivoDe(participanteId).isPresent()) {
			return List.of();
		}
		return ganchos.modificadoresTeste(this, participanteId, Pericia.LIDERANCA, CONTEXTO_COMBATE_TRIPULACAO);
	}

	private void aplicarTripulacaoAoParticipante(String participanteId, int tripulacaoFinal) {
		String alvo = jogadores.contains(participanteId)
				? navioAlternativoAtivoDe(participanteId).orElse(participanteId)
				: participanteId;
		if (jogadores.contains(alvo)) {
			definirTripulacaoSincronizada(alvo, tripulacaoFinal);
			return;
		}
		Npc npc = npcPorId(alvo).orElse(null);
		if (npc == null) {
			return;
		}
		int atual = npc.tripulacaoAtual();
		if (tripulacaoFinal < atual) {
			npc.aplicarDano(LocalImpacto.TRIPULACAO, atual - tripulacaoFinal);
		}
	}

	private boolean participanteAfundado(String participanteId) {
		return localDestruidoParticipante(participanteId, LocalImpacto.CASCO);
	}

	private void finalizarCombateAtual() {
		if (combateNaval() == null) {
			return;
		}
		boolean posCombate = maquinaCombateNaval.iniciarPosCombate();
		if (posCombate) {
			finalizarConsequenciasCombate();
		}
		for (String participante : List.of(combateNaval().agressorId(), combateNaval().defensorId())) {
			if (!npcPorId(participante).isPresent()) {
				continue;
			}
			boolean derrotado = participante.equals(combateNaval().perdedorId())
					|| participanteAfundado(participante)
					|| tripulacaoAtualParticipante(participante) <= 0
					|| capitaesMortos.contains(participante);
			if (derrotado) {
				removerNpcDerrotado(participante);
			} else if (npcPorId(participante).isPresent()) {
				restaurarDanosNpcSobrevivente(participante);
			}
		}
		for (String participante : List.of(combateNaval().agressorId(), combateNaval().defensorId())) {
			if (jogadores.contains(participante)) {
				repararCanhaoAlanMacCall(participante);
			}
		}
		if (posCombate) {
			aplicarEspecialistasPosBatalha(combateNaval().agressorId(), combateNaval().defensorId());
		}
		finalizarEscoltasCombate();
		finalizarNaviosMissaoCombate();
		estadoCombateNaval.limparNaviosMissao();
		contextoUso = ContextoUso.FORA_COMBATE;
		estadoCombateTripulacao.limparAtual();
		estadoCombateNaval.limparRecargasPendentes();
		estadoCombateNaval.limparProtecoesInicioCombate();
		estadoCombateNaval.limparGanchosDaRodada();
		estadoCombateNaval.limparDecisaoAbordagem();
		estadoCombateNaval.limparAjusteSucessosOportunidades();
		estadoCombateNaval.limparEspecialistasImpactoUsados();
		estadoCombateNaval.limparRepeticoesLocais();
		maquinaCombateNaval.encerrarEtapa();
		if (posCombate) {
			Combate.Desfecho desfecho = combateNaval().desfecho();
			String vencedor = combateNaval().vencedorId();
			if ((desfecho == Combate.Desfecho.VITORIA_NAVAL
					|| desfecho == Combate.Desfecho.VITORIA_TRIPULACAO)
					&& vencedor != null && jogadores.contains(vencedor)
					&& !capitaesMortos.contains(vencedor) && !participanteAfundado(vencedor)) {
				if (desfecho == Combate.Desfecho.VITORIA_TRIPULACAO) {
					oferecerGloriaPosBatalha(vencedor,
							EfeitoPosBatalha.Momento.APOS_COMBATE_TRIPULACAO, null);
				}
				if (decisaoEmAberto == null) {
					oferecerGloriaPosBatalha(vencedor, EfeitoPosBatalha.Momento.APOS_COMBATE_NAVAL, null);
				}
			}
		}
		boolean posBatalhaGloriaPendente = decisaoPosBatalhaGloriaPendente();
		Runnable continuacao = aoTerminarCombate;
		if (!posBatalhaGloriaPendente) {
			aoTerminarCombate = null;
		}
		versao++;
		if (!posBatalhaGloriaPendente) {
			String jogadorAtivo = turnoAtual == null ? "" : turnoAtual.jogadorId();
			if (!jogadorAtivo.isBlank()) {
				registrarRelatorioBatalhaPendente(jogadorAtivo, "NAVAL");
				aoTerminarCombate = continuacao;
			} else if (continuacao != null) {
				continuacao.run();
			}
		}
		encerrarTurnoSeJogadorMorto();
	}

	private boolean decisaoPosBatalhaGloriaPendente() {
		if (decisaoEmAberto == null) {
			return false;
		}
		ContinuacaoDecisao continuacao = decisaoEmAberto.continuacao();
		return continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaReparo
				|| continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaInterrogar
				|| continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaInterrogarEscolha
				|| continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaEscolhaNpc
				|| continuacao instanceof ContinuacaoDecisao.ContinuacaoGloriaVitimaInfluencia;
	}

	private void registrarEventoCombate(String atorId, String acao, String detalhe) {
		String ator = jogadores.contains(atorId) ? atorId : jogadores.get(0);
		registrarEventoPublico(ator, acao, detalhe);
	}

	private boolean mastrosDestruidosParticipante(String participanteId) {
		return localDestruidoParticipante(participanteId, LocalImpacto.MASTROS);
	}

	private boolean localDestruidoParticipante(String participanteId, LocalImpacto local) {
		if (jogadores.contains(participanteId)) {
			Optional<String> alternativo = navioAlternativoAtivoDe(participanteId);
			if (alternativo.isPresent()) {
				return localDestruidoParticipante(alternativo.get(), local);
			}
			return localDestruido(participanteId, local);
		}
		Npc npc = npcPorId(participanteId).orElse(null);
		if (npc == null) {
			return false;
		}
		if (local == LocalImpacto.TRIPULACAO) {
			return npc.navioBase().tripulacao() > 0 && npc.tripulacaoAtual() <= 0;
		}
		int valor = npc.navioBase().valorInicial(local);
		return LocalizacaoDano.localDestruido(valor, npc.dano(local));
	}

	private int tripulacaoAtualParticipante(String participanteId) {
		if (jogadores.contains(participanteId)) {
			Optional<String> alternativo = navioAlternativoAtivoDe(participanteId);
			if (alternativo.isPresent()) {
				return tripulacaoAtualParticipante(alternativo.get());
			}
			return tripulacaoAtualDe(participanteId);
		}
		Npc npc = npcPorId(participanteId).orElse(null);
		return npc == null ? 0 : npc.tripulacaoAtual();
	}

	private int canhoesAtuaisParticipante(String participanteId) {
		if (jogadores.contains(participanteId)) {
			Optional<String> alternativo = navioAlternativoAtivoDe(participanteId);
			if (alternativo.isPresent()) {
				return canhoesAtuaisParticipante(alternativo.get());
			}
			Navio navio = preparacao == null ? null : preparacao.navio(participanteId);
			if (navio == null) {
				return 0;
			}
			return Math.max(0, navio.canhoes() - danoDe(participanteId, LocalImpacto.CANHOES));
		}
		Npc npc = npcPorId(participanteId).orElse(null);
		return npc == null ? 0 : npc.canhoesAtuais();
	}

	private int liderancaParticipante(String participanteId) {
		if (jogadores.contains(participanteId)) {
			Optional<String> alternativo = navioAlternativoAtivoDe(participanteId);
			if (alternativo.isPresent()) {
				return liderancaParticipante(alternativo.get());
			}
			Capitao capitao = preparacao == null ? null : preparacao.capitao(participanteId);
			return capitao == null ? 0 : capitao.valor(Pericia.LIDERANCA);
		}
		Npc npc = npcPorId(participanteId).orElse(null);
		return npc == null ? 0 : npc.pericias().lideranca();
	}

	// ---- Fase 12: saque, captura, morte, sucessão e aposentadoria ----

	private void finalizarConsequenciasCombate() {
		Combate.Desfecho desfecho = combateNaval().desfecho();
		String vencedor = combateNaval().vencedorId();
		String perdedor = combateNaval().perdedorId();
		if (desfecho == Combate.Desfecho.VITORIA_TRIPULACAO
				|| desfecho == Combate.Desfecho.VITORIA_NAVAL) {
			boolean porAbordagem = desfecho == Combate.Desfecho.VITORIA_TRIPULACAO;
			boolean permiteSaqueECaptura = perdedor != null && !participanteAfundado(perdedor);
			List<EfeitoPosBatalha.Momento> momentosVencedor = porAbordagem
					? List.of(EfeitoPosBatalha.Momento.APOS_COMBATE_TRIPULACAO,
							EfeitoPosBatalha.Momento.APOS_COMBATE_NAVAL)
					: List.of(EfeitoPosBatalha.Momento.APOS_COMBATE_NAVAL);
			if (vencedor != null && jogadores.contains(vencedor) && !participanteAfundado(vencedor)) {
				concederGloriaCombate(vencedor);
			}
			if (perdedor != null) {
				if (jogadores.contains(perdedor)) {
					Optional<String> escoltaPerdedor = escoltaNavalAtivaDe(perdedor);
					Optional<String> navioMissaoPerdedor = navioMissaoAtivoDe(perdedor);
					if (escoltaPerdedor.isPresent()) {
						Npc escolta = npcPorId(escoltaPerdedor.get()).orElse(null);
						if (escolta != null) {
							processarDerrotaNpc(vencedor, escolta, porAbordagem, momentosVencedor);
						}
					} else if (navioMissaoPerdedor.isPresent()) {
						// Caminho defensivo: o navio alternativo de missão é removido e o jogador não é morto.
						derrotarNavioMissaoCombate(perdedor, navioMissaoPerdedor.get());
					} else {
						processarMorteJogador(perdedor, vencedor, permiteSaqueECaptura,
								participanteAfundado(perdedor),
								desfecho == Combate.Desfecho.VITORIA_TRIPULACAO);
					}
				} else {
					Npc npc = npcPorId(perdedor).orElse(null);
					if (npc != null) {
						processarDerrotaNpc(vencedor, npc, permiteSaqueECaptura, momentosVencedor);
					}
				}
			}
		} else if (desfecho == Combate.Desfecho.EMPATE) {
			for (String participante : List.of(combateNaval().agressorId(), combateNaval().defensorId())) {
				if (jogadores.contains(participante) && participanteAfundado(participante)
						&& navioAlternativoAtivoDe(participante).isEmpty()) {
					processarMorteJogador(participante, null, false, true, false);
				}
			}
		}
	}

	/**
	 * Limpa o estado de escolta ao final do combate: o navio naval que perdeu ou
	 * afundou é removido; o sobrevivente recupera os danos (como qualquer NPC de
	 * combate). O jogador escoltado nunca é morto por dano sofrido no lugar dele.
	 */
	private void finalizarEscoltasCombate() {
		Map<String, String> escoltas = estadoCombateNaval.escoltas();
		for (Map.Entry<String, String> entrada : escoltas.entrySet()) {
			String jogadorId = entrada.getKey();
			String npcId = entrada.getValue();
			if (npcPorId(npcId).isEmpty()) {
				continue;
			}
			boolean derrotado = jogadorId.equals(combateNaval().perdedorId())
					|| participanteAfundado(jogadorId)
					|| tripulacaoAtualParticipante(jogadorId) <= 0
					|| capitaesMortos.contains(jogadorId);
			if (derrotado) {
				removerNpcDerrotado(npcId);
			} else {
				restaurarDanosNpcSobrevivente(npcId);
			}
		}
		estadoCombateNaval.limparEscoltas();
	}

	/**
	 * Limpa o estado do navio alternativo de missão ao final do combate: o NPC
	 * derrotado é removido; o sobrevivente recupera os danos (como qualquer NPC
	 * de combate). O jogador dono da missão nunca é morto por dano sofrido no
	 * lugar dele.
	 */
	private void finalizarNaviosMissaoCombate() {
		Map<String, String> navios = estadoCombateNaval.naviosMissao();
		for (Map.Entry<String, String> entrada : navios.entrySet()) {
			String jogadorId = entrada.getKey();
			String npcId = entrada.getValue();
			if (npcPorId(npcId).isEmpty()) {
				continue;
			}
			boolean derrotado = jogadorId.equals(combateNaval().perdedorId())
					|| participanteAfundado(jogadorId)
					|| tripulacaoAtualParticipante(jogadorId) <= 0
					|| capitaesMortos.contains(jogadorId);
			if (derrotado) {
				removerNpcDerrotado(npcId);
			} else {
				restaurarDanosNpcSobrevivente(npcId);
			}
		}
		estadoCombateNaval.limparNaviosMissao();
	}

	private void processarConsequenciasTripulacaoAvulsa(String jogadorId, String adversarioId,
			Tripulacao tripulacao) {
		String vencedor = tripulacao.vencedorId();
		String perdedor = tripulacao.perdedorId();
		if (vencedor == null || perdedor == null) {
			if (!combateTripulacaoMissaoInterrompido) {
				notificarEmpateCombateTripulacao(jogadorId);
			}
			return;
		}
		if (jogadores.contains(vencedor)) {
			concederGloriaCombate(vencedor);
			concluirMissaoPorCombateTripulacao(vencedor);
			if (jogadores.contains(perdedor)) {
				notificarDerrotaCombateTripulacao(perdedor);
				processarMorteJogador(perdedor, vencedor, true, false, true);
			} else {
				Npc npc = npcPorId(perdedor).orElse(null);
				if (npc != null) {
					processarDerrotaNpc(vencedor, npc, true,
							List.of(EfeitoPosBatalha.Momento.APOS_COMBATE_TRIPULACAO));
					removerNpcDerrotado(npc.id());
				}
			}
		} else if (jogadores.contains(perdedor)) {
			notificarDerrotaCombateTripulacao(perdedor);
			processarMorteJogador(perdedor, vencedor, false, false, true);
		}
		repararCanhaoAlanMacCall(jogadorId);
	}

	private void notificarEmpateCombateTripulacao(String jogadorId) {
		Missao missao = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.COMBATE_TRIPULACAO);
		if (missao == null) {
			return;
		}
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null && estrategia.aoEmpatarCombateTripulacao(new ContextoEfeitoPartida(this),
				jogadorId, missao)) {
			aplicarConclusaoMissao(missao, jogadorId, missao.detalhes().recompensaOuro());
		}
	}

	private void notificarDerrotaCombateTripulacao(String jogadorId) {
		Missao missao = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.COMBATE_TRIPULACAO);
		if (missao == null) {
			return;
		}
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null) {
			EfeitoMissao.AdversarioCombateTripulacao adversario = adversarioCombateMissaoAtual;
			if (adversario != null) {
				estrategia.aoPerderCombateTripulacao(new ContextoEfeitoPartida(this), jogadorId, missao,
						adversario, rodadasCombateTripulacao(), decisaoCombateMissaoTexto());
			} else {
				estrategia.aoPerderCombateTripulacao(new ContextoEfeitoPartida(this), jogadorId, missao);
			}
		}
	}

	private void concluirMissaoPorCombateTripulacao(String jogadorId) {
		Missao missao = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.COMBATE_TRIPULACAO);
		if (missao == null) {
			return;
		}
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia != null) {
			EfeitoMissao.AdversarioCombateTripulacao adversario = adversarioCombateMissaoAtual;
			if (adversario != null) {
				estrategia.aoVencerCombateTripulacao(new ContextoEfeitoPartida(this), jogadorId, missao,
						adversario, rodadasCombateTripulacao(), decisaoCombateMissaoTexto());
			} else {
				estrategia.aoVencerCombateTripulacao(new ContextoEfeitoPartida(this), jogadorId, missao);
			}
		}
		aplicarConclusaoMissao(missao, jogadorId, missao.detalhes().recompensaOuro());
	}

	private int rodadasCombateTripulacao() {
		Tripulacao atual = estadoCombateTripulacao.atual();
		return atual == null ? 0 : atual.numeroRodada();
	}

	private void processarConsequenciasTripulacaoEntreJogadores(Tripulacao tripulacao) {
		String vencedor = tripulacao.vencedorId();
		String perdedor = tripulacao.perdedorId();
		if (vencedor == null || perdedor == null) {
			return;
		}
		if (jogadores.contains(vencedor)) {
			concederGloriaCombate(vencedor);
			concluirMissaoPorCombateTripulacao(vencedor);
		}
		processarMorteJogador(perdedor, vencedor, jogadores.contains(vencedor), false, true);
		for (String participante : List.of(tripulacao.primeiroId(), tripulacao.segundoId())) {
			if (jogadores.contains(participante)) {
				repararCanhaoAlanMacCall(participante);
			}
		}
	}

	private void concederGloriaCombate(String jogadorId) {
		if (jogadorId == null || !jogadores.contains(jogadorId) || capitaesMortos.contains(jogadorId)) {
			return;
		}
		concederGloriaPublica(jogadorId, MotivoGloria.COMBATE_VENCIDO);
	}

	private void processarDerrotaNpc(String vencedorId, Npc npc, boolean porAbordagem,
			List<EfeitoPosBatalha.Momento> momentosVencedor) {
		if (npc == null || vencedorId == null || !jogadores.contains(vencedorId)) {
			return;
		}
		concluirMissoesPorDerrotaEmbarcacao(vencedorId);
		capacidadeNpc(npc, DerrotaNpc.class)
				.ifPresent(capacidade -> capacidade.aoDerrotar(contextoNpc, vencedorId, npc));
		if (npc.categoria() == CategoriaNpc.NAVAL && npc.nacao() != null
				&& npc.nacao() != Nacao.DESCONHECIDA) {
			oferecerGloriaVitoriaAlheia(vencedorId, npc.nacao(),
					EfeitoRecompensaVitoriaGloria.Origem.NAVIO_NAVAL_NPC, momentosVencedor);
		}
		if (!porAbordagem) {
			return;
		}
		Saque.Oportunidade oportunidade = criarOportunidadeSaqueNpc(vencedorId, npc);
		if (oportunidade != null) {
			saquesPendentes.put(vencedorId, oportunidade);
			registrarMensagemPrivada(vencedorId,
					"Saque disponível após vencer " + npc.id() + " (" + oportunidade.tipoAlvo().name() + ")");
			versao++;
		}
	}

	private Saque.Oportunidade criarOportunidadeSaqueNpc(String vencedorId, Npc npc) {
		return capacidadeNpc(npc, DerrotaNpc.class)
				.map(capacidade -> capacidade.criarOportunidadeSaque(contextoNpc, vencedorId, npc))
				.orElse(null);
	}

	private Saque.Oportunidade criarOportunidadeSaqueJogador(String vencedorId, String derrotadoId) {
		int ouro = ouroDe(derrotadoId);
		List<Carga> cargas = new ArrayList<>(cargaDe(derrotadoId));
		List<Carta> cartas = preparacao == null ? List.of()
				: new ArrayList<>(preparacao.cartasGloria(derrotadoId));
		Rumor rumor = rumorSecretoPrincipal(derrotadoId);
		List<String> armas = new ArrayList<>(armasDe(derrotadoId));
		List<Especialista> especialistas = new ArrayList<>(estadoRumores.especialistas(derrotadoId));
		Navio navio = preparacao == null ? null : preparacao.navio(derrotadoId);
		boolean afundado = navio == null || localDestruido(derrotadoId, LocalImpacto.CASCO);
		EnumMap<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local == LocalImpacto.TRIPULACAO) {
				continue;
			}
			int valor = danoDe(derrotadoId, local);
			if (valor > 0) {
				danos.put(local, valor);
			}
		}
		return new Saque.Oportunidade(vencedorId, derrotadoId, Saque.TipoAlvo.JOGADOR, true, afundado,
				ouro, cargas, cartas, rumor, armas, especialistas, afundado ? null : navio, danos,
				Captura.podeReivindicar(true, afundado), 0);
	}

	private void processarMorteJogador(String jogadorId, String vencedorId, boolean permitirSaque,
			boolean navioAfundado, boolean derrotaTripulacao) {
		if (jogadorId == null || !jogadores.contains(jogadorId) || capitaesMortos.contains(jogadorId)) {
			return;
		}
		if (efeitosPersistentes.removerSobreviventeProtegido(jogadorId)) {
			sobreviverADerrota(jogadorId, vencedorId);
			return;
		}
		if (vencedorId != null && !vencedorId.equals(jogadorId) && jogadores.contains(vencedorId)) {
			concluirMissoesPorDerrotaEmbarcacao(vencedorId);
			Capitao capitaoDerrotado = preparacao == null ? null : preparacao.capitao(jogadorId);
			if (capitaoDerrotado != null && capitaoDerrotado.nacionalidade() == Nacao.FRANCA
					&& !ehPirata(jogadorId)) {
				concederBonusMercadoresFranceses(vencedorId, "derrota de jogador francês");
			}
		}
		Carta cartaPreservacao = null;
		EfeitoPreservacaoNavio.Alvo alvoPreservacao = null;
		if (derrotaTripulacao && !navioAfundado && preparacao != null) {
			Carta candidata = localizarCartaPreservacaoNavio(jogadorId);
			if (candidata != null) {
				alvoPreservacao = capturarAlvoPreservacaoNavio(jogadorId, candidata);
				if (alvoPreservacao != null) {
					cartaPreservacao = candidata;
				}
			}
		}
		capitaesMortos.add(jogadorId);
		if (vencedorId != null && !vencedorId.equals(jogadorId) && jogadores.contains(vencedorId)) {
			concederPremioDerrotaJogadorPirata(vencedorId, jogadorId);
		}
		Saque.Oportunidade oportunidade = null;
		if (permitirSaque && !navioAfundado && vencedorId != null && !vencedorId.equals(jogadorId)
				&& jogadores.contains(vencedorId)) {
			oportunidade = criarOportunidadeSaqueJogador(vencedorId, jogadorId);
			if (cartaPreservacao != null) {
				oportunidade = semCartaDaOportunidade(oportunidade, cartaPreservacao.id());
			}
		}
		descartarPossesDoCapitao(jogadorId, oportunidade != null, cartaPreservacao);
		if (cartaPreservacao != null && alvoPreservacao != null) {
			efeitosPersistentes.registrarNavioPreservado(jogadorId, cartaPreservacao.id(),
					alvoPreservacao.tipo(), alvoPreservacao.danos(), alvoPreservacao.posicao());
		}
		if (oportunidade != null) {
			saquesPendentes.put(vencedorId, oportunidade);
			registrarMensagemPrivada(vencedorId,
					"Saque disponível após derrotar " + jogadorId + " por abordagem");
		}
		// No modo por lote o capitão é escolhido pelo jogador; nos demais modos o
		// sucessor é sorteado da reserva (evitando origem com pirata se possível).
		if (preparacao != null && preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA) {
			if (!preparacao.temCapitaoNoLote(jogadorId)) {
				encerrarSemSubstituto();
				limparPreservacaoSemSucessor(jogadorId);
				registrarEventoPublico(jogadorId, "MORTE",
						"Capitão de " + jogadorId + " morreu sem capitão substituto; partida encerrada");
			} else {
				sucessoesPendentes.put(jogadorId, new SucessaoPendente(jogadorId, Sucessao.Motivo.MORTE,
						null, null));
				registrarEventoPublico(jogadorId, "MORTE",
						"Capitão de " + jogadorId + " morreu; escolha o próximo capitão do lote");
				if (cartaPreservacao != null) {
					tentarOferecerNavioComUmaHistoria(jogadorId);
				}
			}
			versao++;
			return;
		}
		Optional<Capitao> sucessor = sortearSucessor(jogadorId);
		if (sucessor.isEmpty()) {
			encerrarSemSubstituto();
			limparPreservacaoSemSucessor(jogadorId);
			registrarEventoPublico(jogadorId, "MORTE",
					"Capitão de " + jogadorId + " morreu sem capitão substituto; partida encerrada");
		} else {
			SucessaoPendente pendente = new SucessaoPendente(jogadorId, Sucessao.Motivo.MORTE,
					sucessor.get(), null);
			sucessoesPendentes.put(jogadorId, pendente);
			portoOuroEnterrado.put(jogadorId, sucessor.get().portoOrigem());
			registrarEventoPublico(jogadorId, "MORTE",
					"Capitão de " + jogadorId + " morreu; novo capitão " + sucessor.get().id()
							+ " assumirá no próximo turno");
			if (cartaPreservacao != null) {
				tentarOferecerNavioComUmaHistoria(jogadorId);
			}
		}
		versao++;
	}

	private Carta localizarCartaPreservacaoNavio(String jogadorId) {
		if (preparacao == null) {
			return null;
		}
		for (Carta carta : preparacao.cartasGloria(jogadorId)) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel()) {
				continue;
			}
			if (RegistroEfeitos.PADRAO.gloria().obter(gloria.efeitoCodigo(),
					EfeitoPreservacaoNavio.class).isPresent()) {
				return carta;
			}
		}
		return null;
	}

	private EfeitoPreservacaoNavio.Alvo capturarAlvoPreservacaoNavio(String jogadorId, Carta carta) {
		Gloria gloria = new Gloria(carta);
		EfeitoPreservacaoNavio estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoPreservacaoNavio.class).orElse(null);
		if (estrategia == null) {
			return null;
		}
		PosicaoNavio posicao = posicaoAtualOuInicial(jogadorId);
		if (posicao == null) {
			return null;
		}
		return estrategia.alvo(new ContextoEfeitoPartida(this), jogadorId, gloria, posicao).orElse(null);
	}

	private PosicaoNavio posicaoAtualOuInicial(String jogadorId) {
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao != null) {
			return posicao;
		}
		return preparacao == null ? null : posicaoInicialDe(jogadorId);
	}

	private static Saque.Oportunidade semCartaDaOportunidade(Saque.Oportunidade op, String cartaId) {
		if (op == null || cartaId == null || op.cartasGloria().stream()
				.noneMatch(carta -> carta.id().equals(cartaId))) {
			return op;
		}
		List<Carta> cartas = op.cartasGloria().stream()
				.filter(carta -> !carta.id().equals(cartaId)).toList();
		return new Saque.Oportunidade(op.vencedorId(), op.alvoId(), op.tipoAlvo(), op.porAbordagem(),
				op.navioAfundado(), op.ouroDisponivel(), op.cargas(), cartas, op.rumor(), op.armas(),
				op.especialistas(), op.navio(), op.danosNavio(), op.podeCapturarNavio(), op.impactosCarga());
	}

	private void limparPreservacaoSemSucessor(String jogadorId) {
		efeitosPersistentes.removerNavioPreservado(jogadorId);
	}

	private boolean tentarOferecerNavioComUmaHistoria(String jogadorId) {
		if (preparacao == null || encerrada || decisaoEmAberto != null
				|| !sucessoesPendentes.containsKey(jogadorId)) {
			return false;
		}
		EfeitosPersistentes.NavioPreservado navio = efeitosPersistentes
				.navioPreservado(jogadorId).orElse(null);
		if (navio == null || navio.confirmado()) {
			return false;
		}
		if (adversarioPodeReivindicarNavio(jogadorId)) {
			return false;
		}
		Carta carta = null;
		for (Carta candidata : preparacao.cartasGloria(jogadorId)) {
			if (candidata.id().equals(navio.cartaId())) {
				carta = candidata;
				break;
			}
		}
		if (carta == null) {
			cancelarNavioPreservado(jogadorId);
			return false;
		}
		Gloria gloria = new Gloria(carta);
		EfeitoPreservacaoNavio estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoPreservacaoNavio.class).orElse(null);
		if (estrategia == null) {
			cancelarNavioPreservado(jogadorId);
			return false;
		}
		EfeitoPreservacaoNavio.Alvo alvo = new EfeitoPreservacaoNavio.Alvo(navio.tipo(), navio.danos(),
				navio.posicao());
		String descricao = estrategia.descricaoOferta(new ContextoEfeitoPartida(this), jogadorId, gloria,
				alvo);
		String idDecisao = DECISAO_GLORIA_NAVIO_HISTORIA + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, estrategia.opcoes(), List.of(),
				new ContinuacaoDecisao.ContinuacaoGloriaNavioHistoria(jogadorId, navio.cartaId(), gloria),
				ValidadorDecisao.NENHUM, AposResolver.NENHUM);
		return true;
	}

	private boolean adversarioPodeReivindicarNavio(String jogadorId) {
		for (Saque.Oportunidade op : saquesPendentes.values()) {
			if (op.tipoAlvo() == Saque.TipoAlvo.JOGADOR && jogadorId.equals(op.alvoId())
					&& op.podeCapturarNavio() && op.navio() != null) {
				return true;
			}
		}
		return false;
	}

	private void liberarNavioPreservadoDeSaque(String jogadorId) {
		List<Map.Entry<String, Saque.Oportunidade>> entradas = new ArrayList<>(saquesPendentes.entrySet());
		for (Map.Entry<String, Saque.Oportunidade> entrada : entradas) {
			Saque.Oportunidade op = entrada.getValue();
			if (op.tipoAlvo() != Saque.TipoAlvo.JOGADOR || !jogadorId.equals(op.alvoId())
					|| !op.podeCapturarNavio()) {
				continue;
			}
			saquesPendentes.put(entrada.getKey(), new Saque.Oportunidade(op.vencedorId(), op.alvoId(),
					op.tipoAlvo(), op.porAbordagem(), op.navioAfundado(), op.ouroDisponivel(), op.cargas(),
					op.cartasGloria(), op.rumor(), op.armas(), op.especialistas(), null, Map.of(), false,
					op.impactosCarga()));
		}
	}

	private void cancelarNavioPreservado(String jogadorId) {
		EfeitosPersistentes.NavioPreservado navio = efeitosPersistentes
				.navioPreservado(jogadorId).orElse(null);
		if (navio == null) {
			return;
		}
		efeitosPersistentes.removerNavioPreservado(jogadorId);
		descartarCartaPreservacao(jogadorId, navio.cartaId());
		versao++;
	}

	private void descartarCartaPreservacao(String jogadorId, String cartaId) {
		if (preparacao == null || cartaId == null || cartaId.isBlank()) {
			return;
		}
		for (Carta carta : new ArrayList<>(preparacao.cartasGloria(jogadorId))) {
			if (carta.id().equals(cartaId)) {
				preparacao.removerCartaGloria(jogadorId, cartaId)
						.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
				return;
			}
		}
	}

	private static ObjetoJson danosJson(Map<LocalImpacto, Integer> danos) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (LocalImpacto local : LocalImpacto.values()) {
			int valor = danos == null ? 0 : danos.getOrDefault(local, 0);
			builder.put(local.name().toLowerCase(Locale.ROOT), BigDecimal.valueOf(valor));
		}
		return builder.build();
	}

	private void executarGloriaNavioHistoria(ContinuacaoDecisao.ContinuacaoGloriaNavioHistoria escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		EfeitosPersistentes.NavioPreservado navio = efeitosPersistentes.navioPreservado(jogadorId)
				.filter(estado -> estado.cartaId().equals(escolha.cartaId())).orElse(null);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty()
				|| EfeitoPreservacaoNavio.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			if (navio != null) {
				efeitosPersistentes.removerNavioPreservado(jogadorId);
			}
			registrarMensagemPrivada(jogadorId, nome
					+ ": oferta recusada; carta mantida e fluxo normal de sucessão/morte");
			versao++;
		} else if (EfeitoPreservacaoNavio.OPCAO_USAR.equals(opcaoNormalizada)) {
			EfeitoPreservacaoNavio estrategia = RegistroEfeitos.PADRAO.gloria()
					.obter(gloria.efeitoCodigo(), EfeitoPreservacaoNavio.class)
					.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
							"Efeito de preservação de navio não disponível: " + gloria.efeitoCodigo()));
			if (navio == null) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						nome + ": navio preservado não está mais disponível");
			}
			EfeitoPreservacaoNavio.Alvo alvo = new EfeitoPreservacaoNavio.Alvo(navio.tipo(), navio.danos(),
					navio.posicao());
			String detalhe = estrategia.detalheUso(new ContextoEfeitoPartida(this), jogadorId, gloria, alvo);
			efeitosPersistentes.confirmarNavioPreservado(jogadorId);
			liberarNavioPreservadoDeSaque(jogadorId);
			if (preparacao != null) {
				preparacao.removerCartaGloria(jogadorId, escolha.cartaId())
						.ifPresent(descartada -> descartarCartaGloria(jogadorId, descartada));
			}
			ObjetoJson extra = ObjetoJson.builder()
					.put("carta", escolha.cartaId())
					.put("efeito", gloria.efeitoCodigo())
					.put("navio", navio.tipo().name())
					.put("navioRotulo", navio.tipo().rotulo())
					.put("zona", navio.posicao().zonaId())
					.put("zonaNome", nomeZona(navio.posicao().zonaId()))
					.put("danos", danosJson(navio.danos()))
					.put("tripulacaoRecuperada", true)
					.put("navioPreservado", navio.tipo().name())
					.build();
			estadoRumores.definirResolucaoGloria(jogadorId,
					new ResolucaoGloria(escolha.cartaId(), nome, gloria.efeitoCodigo(), detalhe, false));
			estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, gloria.carta(),
					gloria.efeitoCodigo(), detalhe, extra));
			registrarEventoPublico(jogadorId, ACAO_USAR_CARTA_GLORIA, detalhe);
			registrarMensagemPrivada(jogadorId, detalhe);
			versao++;
		} else {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (!encerrada && turnoAtual == null && rodadaAtual != null
				&& rodadaAtual.jogadorAtual().equals(jogadorId)
				&& sucessoesPendentes.containsKey(jogadorId)) {
			iniciarTurno(jogadorId);
		}
	}

	private void executarGloriaReacaoAcaoPorto(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoAcaoPorto escolha, String opcao) {
		String donoId = escolha.donoId();
		String alvoId = escolha.alvoId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		String opcaoNormalizada = opcao == null ? "" : opcao.trim();
		if (opcaoNormalizada.isEmpty() || EfeitoReacaoAcaoPorto.OPCAO_NAO_USAR.equals(opcaoNormalizada)) {
			registrarMensagemPrivada(donoId, nome + ": oferta recusada; carta mantida na mão");
			continuarAcaoPortoAposReacao(alvoId, escolha.atividade(), escolha.sequenciaComando(),
					escolha.comando());
			return;
		}
		if (!EfeitoReacaoAcaoPorto.OPCAO_USAR.equals(opcaoNormalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Opção inválida para " + nome + ": " + opcaoNormalizada);
		}
		if (preparacao == null || preparacao.cartasGloria(donoId).stream()
				.noneMatch(carta -> carta.id().equals(escolha.cartaId()))) {
			throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
					"A carta " + escolha.cartaId() + " não está mais na mão de " + donoId);
		}
		EfeitoReacaoAcaoPorto estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoReacaoAcaoPorto.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de reação à ação de porto não disponível: " + gloria.efeitoCodigo()));
		ContextoEfeitoPartida contexto = new ContextoEfeitoPartida(this);
		if (!estrategia.reageA(contexto, donoId, alvoId, gloria)) {
			throw new RegraJogoException(RegraJogoException.ALVO_INVALIDO,
					nome + ": o jogador " + alvoId + " não é elegível para a reação");
		}
		EfeitoReacaoAcaoPorto.Resultado resultado = estrategia.aplicar(contexto, donoId, alvoId,
				escolha.sequenciaComando(), escolha.portoId(), gloria);
		preparacao.removerCartaGloria(donoId, escolha.cartaId())
				.ifPresent(descartada -> descartarCartaGloria(donoId, descartada));
		String detalhe = resultado.detalhe();
		ObjetoJson extra = mesclarExtra(resultado.extra(), ObjetoJson.builder()
				.put("carta", escolha.cartaId())
				.put("efeito", gloria.efeitoCodigo())
				.put("porto", escolha.portoId())
				.put("atividade", escolha.atividade())
				.build());
		estadoRumores.definirResolucaoGloria(donoId,
				new ResolucaoGloria(escolha.cartaId(), nome, gloria.efeitoCodigo(), detalhe,
						resultado.escolhaPendente()));
		estadoRumores.registrarUsoGloria(new UsoGloria(donoId, gloria.carta(), gloria.efeitoCodigo(),
				detalhe, extra));
		registrarMensagemPrivada(donoId, detalhe);
		if (resultado.escolhaPendente()) {
			EfeitoReacaoAcaoPorto.Escolha escolhaAlvo = resultado.escolha();
			registrarMensagemPrivada(alvoId, detalhe + ". " + escolhaAlvo.descricao());
			String idDecisao = DECISAO_GLORIA_REACAO_ACAO_PORTO_ESCOLHA + (proximoIdDecisao++);
			abrirDecisaoTipada(idDecisao, alvoId, escolhaAlvo.descricao(), escolhaAlvo.opcoes(), List.of(),
					new ContinuacaoDecisao.ContinuacaoGloriaReacaoAcaoPortoEscolha(donoId, alvoId,
							escolha.cartaId(), gloria, escolha.portoId(), escolha.atividade(),
							escolha.sequenciaComando(), escolha.comando(), detalhe, extra),
					ValidadorDecisao.EXIGIR_OPCAO, AposResolver.AVANCAR_TURNO_SE_SEM_ACOES,
					escolhaAlvo.opcoesIndisponiveis());
			versao++;
			return;
		}
		registrarEventoPublico(donoId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(alvoId, detalhe);
		continuarAcaoPortoAposReacao(alvoId, escolha.atividade(), escolha.sequenciaComando(),
				escolha.comando());
		versao++;
	}

	private void executarGloriaReacaoAcaoPortoEscolha(
			ContinuacaoDecisao.ContinuacaoGloriaReacaoAcaoPortoEscolha escolha, String opcao) {
		String donoId = escolha.donoId();
		String alvoId = escolha.alvoId();
		Gloria gloria = escolha.gloria();
		String nome = nomeCartaGloria(gloria);
		EfeitoReacaoAcaoPorto estrategia = RegistroEfeitos.PADRAO.gloria()
				.obter(gloria.efeitoCodigo(), EfeitoReacaoAcaoPorto.class)
				.orElseThrow(() -> new RegraJogoException(RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
						"Efeito de reação à ação de porto não disponível: " + gloria.efeitoCodigo()));
		EfeitoReacaoAcaoPorto.ResultadoEscolha resultado = estrategia.aplicarEscolha(
				new ContextoEfeitoPartida(this), donoId, alvoId, escolha.sequenciaComando(),
				escolha.portoId(), gloria, opcao);
		if (resultado.encerrarTurno()) {
			finalizarAcaoPortoAtual();
			if (turnoAtual != null && turnoAtual.jogadorId().equals(alvoId)) {
				turnoAtual.encerrar();
			}
		}
		int acoesRestantes = turnoAtual == null ? 0 : turnoAtual.acoesRestantes();
		String detalhe = escolha.detalheReacao().isBlank() ? resultado.detalhe()
				: escolha.detalheReacao() + "; " + resultado.detalhe();
		ObjetoJson extra = mesclarExtra(escolha.extraReacao(), mesclarExtra(resultado.extra(),
				ObjetoJson.builder().put("acoesRestantes", BigDecimal.valueOf(acoesRestantes)).build()));
		estadoRumores.definirResolucaoGloria(donoId,
				new ResolucaoGloria(escolha.cartaId(), nome, gloria.efeitoCodigo(), detalhe, false));
		estadoRumores.registrarUsoGloria(new UsoGloria(donoId, gloria.carta(), gloria.efeitoCodigo(),
				detalhe, extra));
		registrarEventoPublico(donoId, ACAO_USAR_CARTA_GLORIA, detalhe);
		registrarMensagemPrivada(donoId, detalhe);
		registrarMensagemPrivada(alvoId, detalhe);
		if (!resultado.encerrarTurno()) {
			continuarAcaoPortoAposReacao(alvoId, escolha.atividade(), escolha.sequenciaComando(),
					escolha.comando());
		}
		versao++;
	}

	private static ObjetoJson mesclarExtra(ObjetoJson base, ObjetoJson adicional) {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (base != null) {
			for (String chave : base.keys()) {
				builder.put(chave, base.get(chave));
			}
		}
		if (adicional != null) {
			for (String chave : adicional.keys()) {
				builder.put(chave, adicional.get(chave));
			}
		}
		return builder.build();
	}

	/**
	 * Aplica a proteção de {@code SOBREVIVENTE} na derrota: o capitão é
	 * conservado, perde ouro, cargas, modificações, armas especiais e
	 * especialistas do navio perdido, mantém cartas de glória, rumores, missão e
	 * recompensas, e o retorno ao porto de origem com escuna/caravela fica
	 * agendado para o início do próximo turno. O derrotador ainda recebe o prêmio
	 * aplicável da derrota.
	 */
	private void sobreviverADerrota(String jogadorId, String vencedorId) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		String portoOrigem = capitao == null ? "" : capitao.portoOrigem();
		if (portoOrigem == null) {
			portoOrigem = "";
		}
		if (vencedorId != null && !vencedorId.equals(jogadorId) && jogadores.contains(vencedorId)) {
			concluirMissoesPorDerrotaEmbarcacao(vencedorId);
			if (capitao != null && capitao.nacionalidade() == Nacao.FRANCA && !ehPirata(jogadorId)) {
				concederBonusMercadoresFranceses(vencedorId, "derrota de jogador francês");
			}
			concederPremioDerrotaJogadorPirata(vencedorId, jogadorId);
		}
		int ouroPerdido = ouroDe(jogadorId);
		List<Carga> cargasPerdidas = new ArrayList<>(cargaDe(jogadorId));
		List<TipoModificacao> modificacoesPerdidas = new ArrayList<>(modificacoesDe(jogadorId));
		List<String> armasPerdidas = new ArrayList<>(armasDe(jogadorId));
		List<Especialista> especialistasPerdidos = new ArrayList<>(
				estadoRumores.especialistas(jogadorId));
		int cartasGloriaMantidas = preparacao == null ? 0 : preparacao.cartasGloria(jogadorId).size();
		int rumoresMantidos = rumoresSecretos(jogadorId).size()
				+ estadoRumores.rumoresVisiveis(jogadorId).size();
		int recompensasMantidas = tabuleiro == null ? 0 : tabuleiro.recompensaTotal(jogadorId);

		aplicarPerdaDeBensSobrevivente(jogadorId, cargasPerdidas);
		boolean missaoMantida = missaoAtivaDoJogador(jogadorId) != null;
		efeitosPersistentes.registrarRetornoPortoOrigem(jogadorId, portoOrigem);

		String portoNome = nomePorto(portoOrigem);
		List<String> perdidos = new ArrayList<>();
		if (ouroPerdido > 0) {
			perdidos.add(ouroPerdido + " ouro(s)");
		}
		if (!cargasPerdidas.isEmpty()) {
			perdidos.add(cargasPerdidas.size() + " carga(s)");
		}
		if (!modificacoesPerdidas.isEmpty()) {
			perdidos.add(modificacoesPerdidas.size() + " modificação(ões)");
		}
		if (!armasPerdidas.isEmpty()) {
			perdidos.add(armasPerdidas.size() + " arma(s) especial(is)");
		}
		if (!especialistasPerdidos.isEmpty()) {
			perdidos.add(especialistasPerdidos.size() + " especialista(s)");
		}
		List<String> mantidos = new ArrayList<>();
		if (cartasGloriaMantidas > 0) {
			mantidos.add(cartasGloriaMantidas + " carta(s) de glória");
		}
		if (rumoresMantidos > 0) {
			mantidos.add(rumoresMantidos + " rumor(es)");
		}
		if (missaoMantida) {
			mantidos.add("missão");
		}
		if (recompensasMantidas > 0) {
			mantidos.add("recompensas");
		}
		String textoPerdidos = perdidos.isEmpty() ? "nenhum bem do navio" : String.join(", ", perdidos);
		String textoMantidos = mantidos.isEmpty() ? "nenhum item opcional" : String.join(", ", mantidos);
		String local = portoNome.isBlank() ? "porto de origem" : "porto de origem (" + portoNome + ")";
		String detalhePublico = "Sobrevivente: capitão de " + jogadorId
				+ " conservado após a derrota; retorna no próximo turno no " + local
				+ " com escolha de escuna ou caravela. Perdeu: " + textoPerdidos
				+ ". Manteve: " + textoMantidos + ".";
		StringBuilder detalhePrivado = new StringBuilder(detalhePublico)
				.append(" Sem novas cartas de glória por esta morte.");
		if (!cargasPerdidas.isEmpty()) {
			detalhePrivado.append(" Cargas perdidas: ")
					.append(cargasPerdidas.stream().map(Carga::id).toList()).append('.');
		}
		if (!modificacoesPerdidas.isEmpty()) {
			detalhePrivado.append(" Modificações perdidas: ")
					.append(modificacoesPerdidas.stream().map(Enum::name).toList()).append('.');
		}
		if (!armasPerdidas.isEmpty()) {
			detalhePrivado.append(" Armas especiais perdidas: ").append(armasPerdidas).append('.');
		}
		if (!especialistasPerdidos.isEmpty()) {
			detalhePrivado.append(" Especialistas perdidos: ")
					.append(especialistasPerdidos.stream().map(Especialista::id).toList()).append('.');
		}
		registrarEventoPublico(jogadorId, "SUCESSAO", detalhePublico);
		registrarMensagemPrivada(jogadorId, detalhePrivado.toString());
		registrarResolucaoGloriaSobrevivente(jogadorId, detalhePrivado.toString());
		versao++;
	}

	private void aplicarPerdaDeBensSobrevivente(String jogadorId, List<Carga> cargasPerdidas) {
		List<TipoModificacao> modificacoes = new ArrayList<>(modificacoesDe(jogadorId));
		definirOuro(jogadorId, 0);
		definirCarga(jogadorId, List.of());
		if (preparacao != null) {
			for (Carga carga : cargasPerdidas) {
				descartarCartaCargaSeCatalogo(carga.id());
			}
			preparacao.definirOuroInicial(jogadorId, 0);
		}
		if (tabuleiro != null && !modificacoes.isEmpty()) {
			redistribuirModificacoesJogador(jogadorId, modificacoes);
			redistribuirModificacoesPendentes();
		} else {
			definirModificacoes(jogadorId, List.of());
		}
		definirArmas(jogadorId, List.of());
		estadoRumores.removerEspecialistas(jogadorId);
		Map<String, ValorJson> estado = new LinkedHashMap<>();
		estado.put("ouro", new NumeroJson(BigDecimal.ZERO));
		estado.put("tripulacaoAtual", new NumeroJson(BigDecimal.ZERO));
		estado.put("danos", EstadoEmbarcacao.danosZeradosJson());
		estado.put("carga", ListaJson.empty());
		estado.put("armasEspeciais", ListaJson.empty());
		estado.put("modificacoes", ListaJson.empty());
		salvarEstado(jogadorId, estado);
	}

	private void registrarResolucaoGloriaSobrevivente(String jogadorId, String detalhe) {
		Carta carta = cartaSobrevivente();
		String cartaId = carta == null ? "CARTA-GLORIA-02" : carta.id();
		String nome = carta == null ? "Sobrevivente" : carta.detalhes().nome();
		estadoRumores.definirResolucaoGloria(jogadorId,
				new ResolucaoGloria(cartaId, nome, EfeitoCarta.SOBREVIVENTE, detalhe, false));
		versao++;
	}

	private Carta cartaSobrevivente() {
		if (preparacao == null) {
			return null;
		}
		for (Carta carta : preparacao.catalogo().cartas(TipoCarta.GLORIA)) {
			if (EfeitoCarta.SOBREVIVENTE.equals(carta.detalhes().efeito().codigo())) {
				return carta;
			}
		}
		return null;
	}

	private void abrirDecisaoRetornoSobrevivente(String jogadorId) {
		EfeitosPersistentes.RetornoPortoOrigem retorno = efeitosPersistentes
				.retornoPortoOrigem(jogadorId).orElse(null);
		if (retorno == null) {
			return;
		}
		String portoNome = nomePorto(retorno.portoOrigem());
		String descricao = "Sobrevivente: escolha a embarcação para retornar no porto de origem"
				+ (portoNome.isBlank() ? "" : " (" + portoNome + ")");
		List<String> opcoes = List.of(TipoNavio.ESCUNA.name(), TipoNavio.CARAVELA.name());
		String idDecisao = DECISAO_RETORNO_SOBREVIVENTE + "_" + (proximoIdDecisao++);
		abrirDecisaoTipada(idDecisao, jogadorId, descricao, opcoes, List.of(),
				new ContinuacaoDecisao.ContinuacaoRetornoSobrevivente(jogadorId, retorno.portoOrigem()),
				ValidadorDecisao.EXIGIR_OPCAO, AposResolver.NENHUM);
	}

	private void executarRetornoSobrevivente(ContinuacaoDecisao.ContinuacaoRetornoSobrevivente escolha,
			String opcao) {
		String jogadorId = escolha.jogadorId();
		TipoNavio tipo = tipoNavioInicial(opcao);
		if (tipo == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Escolha de embarcação inválida para o retorno do Sobrevivente: " + opcao);
		}
		EfeitosPersistentes.RetornoPortoOrigem retorno = efeitosPersistentes
				.retornoPortoOrigem(jogadorId).orElse(null);
		if (retorno == null) {
			return;
		}
		String portoOrigem = retorno.portoOrigem().isBlank() ? escolha.portoOrigem() : retorno.portoOrigem();
		efeitosPersistentes.removerRetornoPortoOrigem(jogadorId);
		aplicarRetornoSobrevivente(jogadorId, tipo, portoOrigem);
		iniciarTurno(jogadorId);
	}

	private static TipoNavio tipoNavioInicial(String opcao) {
		if (opcao == null) {
			return null;
		}
		String limpo = opcao.trim();
		for (TipoNavio tipo : List.of(TipoNavio.ESCUNA, TipoNavio.CARAVELA)) {
			if (tipo.name().equalsIgnoreCase(limpo) || tipo.rotulo().equalsIgnoreCase(limpo)) {
				return tipo;
			}
		}
		return null;
	}

	private void aplicarRetornoSobrevivente(String jogadorId, TipoNavio tipo, String portoOrigem) {
		Navio navio = preparacao == null
				? NaviosIniciais.criar("NAVIO-" + jogadorId, tipo)
				: NaviosIniciais.criar("NAVIO-" + jogadorId, tipo, preparacao.catalogo());
		if (preparacao != null) {
			preparacao.substituirNavio(jogadorId, navio);
			preparacao.definirOuroInicial(jogadorId, 0);
		}
		Map<String, ValorJson> estado = new LinkedHashMap<>();
		estado.put("ouro", new NumeroJson(BigDecimal.ZERO));
		estado.put("tripulacaoAtual", new NumeroJson(BigDecimal.valueOf(navio.tripulacao())));
		estado.put("danos", EstadoEmbarcacao.danosZeradosJson());
		estado.put("carga", ListaJson.empty());
		estado.put("armasEspeciais", ListaJson.empty());
		estado.put("modificacoes", ListaJson.empty());
		salvarEstado(jogadorId, estado);
		String zona = zonaDoPorto(portoOrigem);
		if (!portoOrigem.isBlank() && !zona.isBlank()) {
			frota.moverParaPorto(jogadorId, zona, portoOrigem);
			revelarModificacaoDoPorto(portoOrigem);
		} else {
			frota.moverPara(jogadorId, posicaoInicialDe(jogadorId));
		}
		aplicarEfeitosIniciaisDeHabilidade();
		String portoNome = nomePorto(portoOrigem);
		String detalhe = "Sobrevivente: retorno no porto de origem"
				+ (portoNome.isBlank() ? "" : " (" + portoNome + ")")
				+ " com " + tipo.rotulo();
		registrarEventoPublico(jogadorId, "SUCESSAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		registrarResolucaoGloriaSobrevivente(jogadorId, detalhe);
		retornoSobreviventeResumoPorJogador.put(jogadorId, ObjetoJson.builder()
				.put("portoOrigem", portoOrigem)
				.put("portoOrigemNome", portoNome)
				.put("navio", tipo.name())
				.put("navioRotulo", tipo.rotulo())
				.put("escolhaPendente", false)
				.build());
		versao++;
	}

	private void descartarPossesDoCapitao(String jogadorId, boolean preservarParaSaque,
			Carta cartaPreservada) {
		List<TipoModificacao> modificacoes = modificacoesDe(jogadorId);
		if (tabuleiro != null && !modificacoes.isEmpty()) {
			redistribuirModificacoesJogador(jogadorId, modificacoes);
			redistribuirModificacoesPendentes();
		} else {
			definirModificacoes(jogadorId, List.of());
		}
		Missao missao = missaoAtivaDoJogador(jogadorId);
		if (missao != null) {
			missao.descartar();
			encerrarMissaoAtiva(jogadorId, missao, false);
		}
		if (preparacao != null) {
			List<Carta> cartas = preparacao.removerTodasCartasGloria(jogadorId);
			Carta paraSaque = null;
			if (preservarParaSaque) {
				for (Carta carta : cartas) {
					if (cartaPreservada != null && carta.id().equals(cartaPreservada.id())) {
						continue;
					}
					paraSaque = carta;
					break;
				}
			}
			for (Carta carta : cartas) {
				if (cartaPreservada != null && carta.id().equals(cartaPreservada.id())) {
					// Mantém a carta na mão para a decisão de uso logo após a derrota.
					preparacao.adicionarCartaGloria(jogadorId, carta);
				} else if (paraSaque == null || !carta.id().equals(paraSaque.id())) {
					descartarCartaGloria(jogadorId, carta);
				}
			}
		}
		List<Rumor> rumores = removerTodosRumoresSecretos(jogadorId);
		if (!preservarParaSaque && preparacao != null) {
			for (Rumor rumor : rumores) {
				preparacao.descartarCartaRumor(rumor.carta());
			}
		}
		estadoRumores.removerRumoresVisiveis(jogadorId);
		List<Carga> cargas = cargaDe(jogadorId);
		definirCarga(jogadorId, List.of());
		if (!preservarParaSaque && preparacao != null) {
			for (Carga carga : cargas) {
				descartarCartaCargaSeCatalogo(carga.id());
			}
		}
		definirArmas(jogadorId, List.of());
		estadoRumores.removerEspecialistas(jogadorId);
		if (tabuleiro != null) {
			tabuleiro.limparRecompensas(jogadorId);
		}
		ultimaCompraPorJogador.remove(jogadorId);
		comprasComGloria.remove(jogadorId);
		perdoesUsados.removeIf(chave -> chave.endsWith(":" + jogadorId));
		Map<String, ValorJson> estado = new LinkedHashMap<>();
		estado.put("ouro", new NumeroJson(BigDecimal.ZERO));
		estado.put("tripulacaoAtual", new NumeroJson(BigDecimal.ZERO));
		estado.put("danos", EstadoEmbarcacao.danosZeradosJson());
		estado.put("carga", ListaJson.empty());
		estado.put("armasEspeciais", ListaJson.empty());
		estado.put("modificacoes", ListaJson.empty());
		salvarEstado(jogadorId, estado);
		if (preparacao != null) {
			preparacao.definirOuroInicial(jogadorId, 0);
		}
	}

	private Optional<Capitao> sortearSucessor(String jogadorId) {
		if (preparacao == null || preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA) {
			return Optional.empty();
		}
		Optional<Capitao> primeiro = preparacao.retirarCapitaoReserva();
		if (primeiro.isEmpty()) {
			return Optional.empty();
		}
		Capitao candidato = primeiro.get();
		int tentativas = preparacao.capitaesReservaRestantes() + 1;
		while (npcPirataNaZonaOrigem(candidato) && tentativas > 0 && preparacao.temCapitaoReserva()) {
			preparacao.devolverCapitaoReserva(candidato);
			candidato = preparacao.retirarCapitaoReserva().orElse(candidato);
			tentativas--;
		}
		return Optional.of(candidato);
	}

	private boolean npcPirataNaZonaOrigem(Capitao capitao) {
		if (capitao == null) {
			return false;
		}
		String zona = zonaDoPorto(capitao.portoOrigem());
		if (zona.isBlank()) {
			return false;
		}
		return RegistroNpcs.PADRAO.capacidade(CategoriaNpc.PIRATA, PresencaNpc.class)
				.map(capacidade -> capacidade.bloqueiaOrigemCapitao(contextoNpc, zona))
				.orElse(false);
	}

	private String zonaDoPorto(String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return "";
		}
		if (tabuleiro != null && tabuleiro.porto(portoId) != null) {
			return tabuleiro.porto(portoId).zonaId();
		}
		return preparacao == null ? "" : preparacao.zonaDoPorto(portoId);
	}

	private void abrirDecisaoSucessaoLote(String jogadorId) {
		if (preparacao == null) {
			return;
		}
		List<String> opcoes = preparacao.capitaesDisponiveisSucessao(jogadorId).stream()
				.map(Capitao::id).toList();
		decisaoEmAberto = SolicitacaoDecisao.semContinuacao(
				new DecisaoPendente(ID_DECISAO_SUCESSAO_LOTE, jogadorId,
						"Escolha o capitão sucessor do seu lote e a embarcação (ESCUNA ou CARAVELA)",
						opcoes));
	}

	private boolean aplicarSucessaoPendente(String jogadorId) {
		SucessaoPendente pendente = sucessoesPendentes.get(jogadorId);
		if (pendente == null || preparacao == null) {
			return true;
		}
		if (pendente.capitao == null) {
			return false;
		}
		sucessoesPendentes.remove(jogadorId);
		Capitao novo = pendente.capitao;
		preparacao.definirCapitao(jogadorId, novo);
		EfeitosPersistentes.NavioPreservado preservado = efeitosPersistentes
				.navioPreservado(jogadorId).filter(EfeitosPersistentes.NavioPreservado::confirmado)
				.orElse(null);
		Navio navio;
		if (preservado != null) {
			navio = NaviosIniciais.criarDoTipo("NAVIO-" + jogadorId, preservado.tipo(),
					preparacao.catalogo());
		} else {
			TipoNavio tipo = pendente.navioEscolhido;
			if (tipo == null) {
				tipo = preparacao.escolhaNavio(jogadorId);
				if (tipo == null || !tipo.escolhaInicial()) {
					tipo = TipoNavio.ESCUNA;
				}
			}
			navio = NaviosIniciais.criar("NAVIO-" + jogadorId, tipo, preparacao.catalogo());
		}
		preparacao.substituirNavio(jogadorId, navio);
		int enterrado = ouroEnterrado.getOrDefault(jogadorId, 0);
		Sucessao.OuroInicial regra = Sucessao.ouroInicial(enterrado);
		ouroEnterrado.put(jogadorId, regra.ouroEnterradoRestante());
		if (regra.ouroEnterradoRestante() != enterrado) {
			registrarMovimentoOuroEnterrado(jogadorId, "SUCESSAO",
					regra.ouroEnterradoRestante() - enterrado, regra.ouroEnterradoRestante());
		}
		portoOuroEnterrado.put(jogadorId, novo.portoOrigem());
		preparacao.definirOuroInicial(jogadorId, regra.ouroABordo());
		for (Carta restante : preparacao.removerTodasCartasGloria(jogadorId)) {
			descartarCartaGloria(jogadorId, restante);
		}
		List<Carta> cartasIniciais = preparacao.adicionarCartasGloriaIniciais(jogadorId);
		Map<String, ValorJson> estado = new LinkedHashMap<>();
		estado.put("ouro", new NumeroJson(BigDecimal.valueOf(regra.ouroABordo())));
		estado.put("tripulacaoAtual", new NumeroJson(BigDecimal.valueOf(navio.tripulacao())));
		estado.put("danos", preservado != null ? danosJson(preservado.danos())
				: EstadoEmbarcacao.danosZeradosJson());
		estado.put("carga", ListaJson.empty());
		estado.put("armasEspeciais", ListaJson.empty());
		estado.put("modificacoes", ListaJson.empty());
		salvarEstado(jogadorId, estado);
		if (preservado != null) {
			PosicaoNavio posicao = preservado.posicao();
			if (posicao.emPorto()) {
				frota.moverParaPorto(jogadorId, posicao.zonaId(), posicao.portoId());
				revelarModificacaoDoPorto(posicao.portoId());
			} else {
				frota.moverPara(jogadorId, PosicaoNavio.noMar(posicao.zonaId()));
			}
		} else {
			frota.moverParaPorto(jogadorId, zonaDoPorto(novo.portoOrigem()),
					novo.portoOrigem());
			revelarModificacaoDoPorto(novo.portoOrigem());
		}
		aplicarEfeitosIniciaisDeHabilidade();
		capitaesMortos.remove(jogadorId);
		String detalhe;
		if (preservado != null) {
			String zonaNome = nomeZona(preservado.posicao().zonaId());
			detalhe = "Sucessão: " + novo.id() + " assume com " + preservado.tipo().rotulo()
					+ " preservada por Navio com uma história"
					+ (zonaNome.isBlank() ? "" : " na zona " + zonaNome)
					+ " (dano mantido; tripulação recuperada)";
			ObjetoJson resumoNavio = ObjetoJson.builder()
					.put("navio", preservado.tipo().name())
					.put("navioRotulo", preservado.tipo().rotulo())
					.put("zona", preservado.posicao().zonaId())
					.put("zonaNome", zonaNome)
					.put("danos", danosJson(preservado.danos()))
					.put("danoTotal", BigDecimal.valueOf(preservado.danos().values().stream()
							.mapToInt(Integer::intValue).sum()))
					.put("tripulacaoRecuperada", true)
					.put("escolhaPendente", false)
					.build();
			navioComUmaHistoriaResumoPorJogador.put(jogadorId, resumoNavio);
			efeitosPersistentes.removerNavioPreservado(jogadorId);
		} else {
			detalhe = "Sucessão: " + novo.id() + " assume em " + novo.portoOrigem()
					+ " (" + pendente.motivo.name() + ")";
		}
		registrarEventoPublico(jogadorId, "SUCESSAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe + "; ouro a bordo: " + regra.ouroABordo()
				+ ", ouro enterrado restante: " + regra.ouroEnterradoRestante()
				+ (cartasIniciais.isEmpty() ? ""
						: "; cartas de glória iniciais: " + cartasIniciais.size()));
		versao++;
		return true;
	}

	private void encerrarSemSubstituto() {
		if (!encerrada) {
			finalizarPorEncerramentoImediato(MOTIVO_SEM_CAPITAO_SUBSTITUTO);
		}
	}

	private List<PontuacaoFinal> pontuacoesAtuais() {
		List<PontuacaoFinal> pontuacoes = new ArrayList<>(jogadores.size());
		for (String jogador : jogadores) {
			int gloria = gloriaPublica(jogador);
			int enterrado = ouroEnterrado.getOrDefault(jogador, 0);
			int secretos = OuroEnterrado.pontosSecretos(enterrado);
			int total = gloria + secretos;
			pontuacoes.add(new PontuacaoFinal(jogador, gloria, enterrado, secretos, total,
					total >= metaVitoria));
		}
		return pontuacoes;
	}

	private List<DeclaracaoVitoria.Pontuacao> pontuacoesParaRegra() {
		List<DeclaracaoVitoria.Pontuacao> pontuacoes = new ArrayList<>(jogadores.size());
		for (String jogador : jogadores) {
			pontuacoes.add(new DeclaracaoVitoria.Pontuacao(jogador, gloriaPublica(jogador),
					ouroEnterrado.getOrDefault(jogador, 0)));
		}
		return pontuacoes;
	}

	private List<String> declarantesAtuais() {
		return declaracoesVitoria.stream().map(DeclaracaoRegistrada::jogadorId).toList();
	}

	private static String detalheResultado(String condicao, DeclaracaoVitoria.Desempate desempate,
			List<String> vencedores) {
		String vencedor = vencedores.isEmpty() ? "sem vencedor" : String.join(", ", vencedores);
		return "Encerramento (" + condicao + "): vencedor(es) " + vencedor + "; desempate " + desempate.name();
	}

	private List<DetalheVencedor> detalhesVencedoresDe(List<String> vencedores,
			List<PontuacaoFinal> pontuacoes) {
		List<DetalheVencedor> detalhes = new ArrayList<>(vencedores.size());
		for (String vencedor : vencedores) {
			PontuacaoFinal pontuacao = pontuacoes.stream()
					.filter(p -> p.jogadorId().equals(vencedor)).findFirst().orElse(null);
			int rodadaDeclaracao = declaracoesVitoria.stream()
					.filter(declaracao -> declaracao.jogadorId().equals(vencedor))
					.mapToInt(DeclaracaoRegistrada::rodada).findFirst().orElse(0);
			List<RegistroGloria> glorias = registrosGloria.stream()
					.filter(registro -> registro.jogadorId().equals(vencedor)).toList();
			detalhes.add(new DetalheVencedor(vencedor, rodadaDeclaracao, glorias,
					consolidarOuroEnterradoPorRodada(vencedor), pontuacao));
		}
		return List.copyOf(detalhes);
	}

	private List<RegistroOuroEnterradoConsolidado> consolidarOuroEnterradoPorRodada(String jogadorId) {
		Map<Integer, RegistroOuroEnterradoConsolidado> porRodada = new LinkedHashMap<>();
		for (RegistroOuroEnterrado registro : registrosOuroEnterrado) {
			if (!registro.jogadorId().equals(jogadorId)) {
				continue;
			}
			RegistroOuroEnterradoConsolidado atual = porRodada.get(registro.rodada());
			int delta = (atual == null ? 0 : atual.delta()) + registro.quantidade();
			porRodada.put(registro.rodada(),
					new RegistroOuroEnterradoConsolidado(registro.rodada(), delta, registro.totalAcumulado()));
		}
		return List.copyOf(porRodada.values());
	}

	private String detalheDeclaracao(DeclaracaoRegistrada declaracao) {
		return "Declarou vitória: glória pública " + declaracao.gloriaPublica() + " + "
				+ declaracao.pontosSecretos() + " ponto(s) secreto(s) = " + declaracao.pontosTotais()
				+ " (ouro enterrado " + declaracao.ouroEnterrado() + ", meta " + declaracao.meta() + ")";
	}

	private void finalizarPorDeclaracaoVitoria() {
		DeclaracaoVitoria.Resultado resolucao = DeclaracaoVitoria.resolver(pontuacoesParaRegra(), metaVitoria);
		int numeroRodada = rodadaAtual == null ? 0 : rodadaAtual.numero();
		List<PontuacaoFinal> pontuacoes = pontuacoesAtuais();
		String detalhe = detalheResultado(CONDICAO_DECLARACAO_VITORIA, resolucao.desempate(),
				resolucao.vencedores());
		resultado = new ResultadoPartida(CONDICAO_DECLARACAO_VITORIA, CONDICAO_DECLARACAO_VITORIA,
				resolucao.desempate().name(), resolucao.vencedores(), pontuacoes, metaVitoria,
				numeroRodada, declarantesAtuais(), detalhe,
				detalhesVencedoresDe(resolucao.vencedores(), pontuacoes));
		motivoEncerramento = CONDICAO_DECLARACAO_VITORIA;
		encerrada = true;
		turnoAtual = null;
		eventos.add(new Evento(0, jogadores.get(0), "FIM_DE_JOGO", detalhe));
		versao++;
	}

	private void finalizarPorEncerramentoImediato(String motivo) {
		EncerramentoImediato.Resultado resolucao = EncerramentoImediato.resolver(motivo, pontuacoesParaRegra());
		int numeroRodada = rodadaAtual == null ? 0 : rodadaAtual.numero();
		List<PontuacaoFinal> pontuacoes = pontuacoesAtuais();
		String detalhe = detalheResultado(resolucao.condicao().name(), resolucao.desempate(),
				resolucao.vencedores());
		resultado = new ResultadoPartida(resolucao.condicao().name(), motivo, resolucao.desempate().name(),
				resolucao.vencedores(), pontuacoes, metaVitoria, numeroRodada, declarantesAtuais(), detalhe,
				detalhesVencedoresDe(resolucao.vencedores(), pontuacoes));
		motivoEncerramento = motivo;
		encerrada = true;
		turnoAtual = null;
		eventos.add(new Evento(0, jogadores.get(0), "FIM_DE_JOGO", detalhe));
		versao++;
	}

	private ResultadoAcao executarAposentadoria(String jogadorId, long sequencia) {
		PosicaoNavio posicao = frota.posicao(jogadorId);
		boolean emPortoConfirmado = posicao != null && posicao.emPorto() && tabuleiro != null
				&& tabuleiro.porto(posicao.portoId()) != null;
		boolean turnoAtivo = turnoAtual != null && turnoAtual.jogadorId().equals(jogadorId);
		boolean jaAgiu = turnoAtual != null && turnoAtual.acaoExecutada();
		if (!Aposentadoria.permitida(turnoAtivo, emPortoConfirmado, jaAgiu, decisaoEmAberto != null)) {
			String mensagem;
			if (!emPortoConfirmado) {
				mensagem = "Aposentadoria só é permitida no início do turno em um porto confirmado";
			} else if (jaAgiu) {
				mensagem = "Aposentadoria exige que nenhuma ação tenha sido executada no turno";
			} else {
				mensagem = "Aposentadoria não permitida no estado atual da partida";
			}
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.APOSENTADORIA_INVALIDA,
					mensagem);
		}
		descartarPossesDoCapitao(jogadorId, false, null);
		if (preparacao != null && preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA) {
			ObjetoJson.Builder extraLote = ObjetoJson.builder().put("aposentado", true);
			if (!preparacao.temCapitaoNoLote(jogadorId)) {
				encerrarSemSubstituto();
				registrarEventoPublico(jogadorId, "APOSENTADORIA",
						"Capitão de " + jogadorId + " aposentou-se sem substituto; partida encerrada");
				extraLote.put("partidaEncerrada", true).put("motivoEncerramento", motivoEncerramento);
				return new ResultadoAcao("Capitão aposentado; sem substituto disponível", extraLote.build(), true);
			}
			sucessoesPendentes.put(jogadorId, new SucessaoPendente(jogadorId,
					Sucessao.Motivo.APOSENTADORIA, null, null));
			registrarEventoPublico(jogadorId, "APOSENTADORIA",
					"Capitão de " + jogadorId + " aposentou-se; escolha o sucessor do lote");
			extraLote.put("escolhaSucessorPendente", true);
			versao++;
			return new ResultadoAcao("Capitão de " + jogadorId
					+ " aposentou-se; escolha o sucessor do lote", extraLote.build(), true);
		}
		Optional<Capitao> sucessor = sortearSucessor(jogadorId);
		ObjetoJson.Builder extra = ObjetoJson.builder().put("aposentado", true);
		if (sucessor.isEmpty()) {
			encerrarSemSubstituto();
			registrarEventoPublico(jogadorId, "APOSENTADORIA",
					"Capitão de " + jogadorId + " aposentou-se sem substituto; partida encerrada");
			extra.put("partidaEncerrada", true).put("motivoEncerramento", motivoEncerramento);
			return new ResultadoAcao("Capitão aposentado; sem substituto disponível", extra.build(), true);
		}
		SucessaoPendente pendente = new SucessaoPendente(jogadorId, Sucessao.Motivo.APOSENTADORIA,
				sucessor.get(), null);
		sucessoesPendentes.put(jogadorId, pendente);
		portoOuroEnterrado.put(jogadorId, sucessor.get().portoOrigem());
		registrarEventoPublico(jogadorId, "APOSENTADORIA",
				"Capitão de " + jogadorId + " aposentou-se; sucessão no próximo turno");
		extra.put("sucessor", sucessor.get().id())
				.put("portoOrigemSucessor", sucessor.get().portoOrigem());
		versao++;
		return new ResultadoAcao("Capitão de " + jogadorId
				+ " aposentou-se; sucessão preparada para o próximo turno", extra.build(), true);
	}

	private ResultadoAcao executarSaque(String jogadorId, long sequencia, ObjetoJson comando) {
		String modo = textoObrigatorio(comando, "modo");
		if (modo == null) {
			modo = textoObrigatorio(comando, "operacao");
		}
		modo = modo == null ? (possuiCamposSelecaoSaque(comando) ? "SELECAO" : "TUDO")
				: modo.toUpperCase(Locale.ROOT);
		if (!List.of("TUDO", "SAQUEAR_TUDO", "CAPTURAR", "CAPTURAR_NAVIO", "NENHUM", "IGNORAR", "DESCARTAR",
				"SELECAO", "SELECIONAR", "ESCOLHA", "PERSONALIZADO", "MANUAL", "ITENS").contains(modo)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Modo de saque inválido: " + modo);
		}
		if (!saquesPendentes.containsKey(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.SEM_SAQUE,
					"Não há saque pendente para " + jogadorId);
		}
		Saque.Resultado resultado;
		try {
			resultado = switch (modo) {
				case "TUDO", "SAQUEAR_TUDO" -> saquearTudo(jogadorId);
				case "CAPTURAR", "CAPTURAR_NAVIO" -> capturarNavio(jogadorId);
				case "SELECAO", "SELECIONAR", "ESCOLHA", "PERSONALIZADO", "MANUAL", "ITENS" ->
					aplicarSaque(jogadorId, lerEscolhaSaque(comando));
				default -> aplicarSaque(jogadorId, Saque.Escolha.nenhuma());
			};
		} catch (RegraJogoException e) {
			throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
		}
		ObjetoJson extra = ObjetoJson.builder()
				.put("saque", resultado.paraJson())
				.put("ouroRecebido", BigDecimal.valueOf(resultado.ouroRecebido()))
				.put("navioCapturado", resultado.navioCapturado())
				.build();
		return new ResultadoAcao("Saque aplicado: " + resultado.ouroRecebido() + " ouro(s), "
				+ resultado.cargasRecebidas().size() + " carga(s), "
				+ resultado.cartasRecebidas().size() + " carta(s)"
				+ (resultado.navioCapturado() ? ", navio capturado" : ""), extra, false);
	}

	private static boolean possuiCamposSelecaoSaque(ObjetoJson comando) {
		if (comando == null) {
			return false;
		}
		for (String chave : List.of("ouro", "ouroSaque", "cargas", "cartas", "cartasGloria", "rumor", "armas",
				"especialistas", "capturarNavio")) {
			if (comando.contains(chave)) {
				return true;
			}
		}
		return false;
	}

	private static Saque.Escolha lerEscolhaSaque(ObjetoJson comando) {
		ObjetoJson cmd = comando == null ? ObjetoJson.empty() : comando;
		return new Saque.Escolha(ouroSaque(cmd), listaTextoSaque(cmd, "cargas"),
				listaTextoSaque(cmd, "cartas", "cartasGloria"), booleanoSaque(cmd, "rumor"),
				listaTextoSaque(cmd, "armas"), listaTextoSaque(cmd, "especialistas"),
				booleanoSaque(cmd, "capturarNavio"));
	}

	private static int ouroSaque(ObjetoJson comando) {
		for (String chave : List.of("ouro", "ouroSaque")) {
			if (!comando.contains(chave)) {
				continue;
			}
			Optional<BigDecimal> numero = comando.getNumber(chave);
			if (numero.isPresent()) {
				try {
					int valor = numero.get().intValueExact();
					if (valor < 0) {
						throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
								"Ouro do saque não pode ser negativo");
					}
					return valor;
				} catch (ArithmeticException e) {
					throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
							"Ouro do saque deve ser inteiro em '" + chave + "'");
				}
			}
			Optional<String> texto = comando.getString(chave);
			if (texto.isPresent()) {
				try {
					int valor = new BigDecimal(texto.get().trim()).intValueExact();
					if (valor < 0) {
						throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
								"Ouro do saque não pode ser negativo");
					}
					return valor;
				} catch (NumberFormatException | ArithmeticException e) {
					throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
							"Ouro do saque deve ser inteiro em '" + chave + "'");
				}
			}
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Ouro do saque inválido em '" + chave + "'");
		}
		return 0;
	}

	private static List<String> listaTextoSaque(ObjetoJson comando, String... chaves) {
		for (String chave : chaves) {
			if (!comando.contains(chave)) {
				continue;
			}
			List<String> valores = textoArrayOpcional(comando, chave);
			if (valores == null) {
				throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
						"Lista '" + chave + "' deve conter textos");
			}
			return valores;
		}
		return List.of();
	}

	private static boolean booleanoSaque(ObjetoJson comando, String chave) {
		if (!comando.contains(chave)) {
			return false;
		}
		return comando.getBoolean(chave).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.COMANDO_INVALIDO, "Campo '" + chave + "' deve ser booleano"));
	}

	private ResultadoAcao executarDeclaracaoVitoria(String jogadorId, long sequencia) {
		DeclaracaoRegistrada declaracao = registrarDeclaracaoVitoria(jogadorId, sequencia);
		ObjetoJson extra = ObjetoJson.builder()
				.put("declaracaoVitoria", declaracao.paraJson())
				.put("gloriaPublica", BigDecimal.valueOf(declaracao.gloriaPublica()))
				.put("ouroEnterrado", BigDecimal.valueOf(declaracao.ouroEnterrado()))
				.put("pontosSecretos", BigDecimal.valueOf(declaracao.pontosSecretos()))
				.put("pontosTotais", BigDecimal.valueOf(declaracao.pontosTotais()))
				.put("meta", BigDecimal.valueOf(declaracao.meta()))
				.put("rodadaFinalDeclarada", BigDecimal.valueOf(declaracao.rodada()))
				.build();
		return new ResultadoAcao(detalheDeclaracao(declaracao), extra, false);
	}

	/**
	 * Validação única da declaração de vitória, somente-leitura, usada tanto
	 * pela consulta ({@code podeDeclararVitoria}) quanto pelo registro. A ordem
	 * das recusas espelha o caminho de comando: encerrada, preparação não
	 * revelada, fora da vez, feedback de evento pendente visível ao jogador,
	 * decisão pendente, sucessão pendente do próprio jogador, já declarou e
	 * total abaixo da meta.
	 */
	private ValidacaoDeclaracao validarDeclaracaoVitoria(String jogadorId) {
		if (encerrada || resultado != null) {
			return ValidacaoDeclaracao.recusa(RegraJogoException.PARTIDA_ENCERRADA,
					"A partida já foi encerrada");
		}
		if (preparacao != null && !preparacao.revelada()) {
			return ValidacaoDeclaracao.recusa(RegraJogoException.DECLARACAO_INVALIDA,
					"Declaração de vitória exige preparação revelada");
		}
		if (turnoAtual == null || !turnoAtual.jogadorId().equals(jogadorId)) {
			return ValidacaoDeclaracao.recusa(RegraJogoException.FORA_DO_TURNO,
					"Só pode declarar vitória na sua vez");
		}
		if (feedbackEventoPendente != null && feedbackEventoPendente.visivelPara(jogadorId)) {
			return ValidacaoDeclaracao.recusa(RegraJogoException.AGUARDANDO_DECISAO,
					"Aguardando confirmação do feedback do evento para continuar");
		}
		if (decisaoEmAberto != null) {
			return ValidacaoDeclaracao.recusa(RegraJogoException.AGUARDANDO_DECISAO,
					"Partida aguarda decisão pendente de " + decisaoEmAberto.decisao().jogadorId());
		}
		if (sucessoesPendentes.containsKey(jogadorId)) {
			return ValidacaoDeclaracao.recusa(RegraJogoException.DECLARACAO_INVALIDA,
					"Jogador não pode declarar vitória com sucessão pendente: " + jogadorId);
		}
		if (declaracoesVitoria.stream().anyMatch(declaracao -> declaracao.jogadorId().equals(jogadorId))) {
			return ValidacaoDeclaracao.recusa(RegraJogoException.DECLARACAO_INVALIDA,
					"Jogador já declarou vitória nesta partida: " + jogadorId);
		}
		int gloria = gloriaPublica(jogadorId);
		int enterrado = ouroEnterrado.getOrDefault(jogadorId, 0);
		int secretos = OuroEnterrado.pontosSecretos(enterrado);
		int total = gloria + secretos;
		if (!DeclaracaoVitoria.elegivel(gloria, enterrado, metaVitoria)) {
			return ValidacaoDeclaracao.recusa(RegraJogoException.DECLARACAO_INVALIDA,
					"Jogador ainda não atingiu a meta " + metaVitoria + ": glória pública " + gloria
							+ " + pontos secretos " + secretos + " = " + total);
		}
		return new ValidacaoDeclaracao(true, "", "", gloria, enterrado, secretos, total);
	}

	/** Resultado somente-leitura da validação central da declaração de vitória. */
	private record ValidacaoDeclaracao(boolean valida, String codigo, String mensagem, int gloriaPublica,
			int ouroEnterrado, int pontosSecretos, int pontosTotais) {

		static ValidacaoDeclaracao recusa(String codigo, String mensagem) {
			return new ValidacaoDeclaracao(false, codigo, mensagem, 0, 0, 0, 0);
		}
	}

	private DeclaracaoRegistrada registrarDeclaracaoVitoria(String jogadorId, Long sequencia) {
		ValidacaoDeclaracao validacao = validarDeclaracaoVitoria(jogadorId);
		if (!validacao.valida()) {
			rejeitarDeclaracao(jogadorId, sequencia, validacao.codigo(), validacao.mensagem());
		}
		DeclaracaoRegistrada declaracao = new DeclaracaoRegistrada(
				rodadaAtual == null ? 0 : rodadaAtual.numero(), jogadorId, validacao.gloriaPublica(),
				validacao.ouroEnterrado(), validacao.pontosSecretos(), validacao.pontosTotais(), metaVitoria);
		declaracoesVitoria.add(declaracao);
		return declaracao;
	}

	private void rejeitarDeclaracao(String jogadorId, Long sequencia, String codigo, String mensagem) {
		if (sequencia == null) {
			throw new RegraJogoException(codigo, mensagem);
		}
		throw registrarRejeicao(jogadorId, sequencia, codigo, mensagem);
	}

	/**
	 * Declara vitória fora do fluxo de comando (útil para integrações e testes):
	 * registra a declaração, revela o necessário para verificá-la e mantém a
	 * partida ativa até o fim da rodada.
	 */
	public synchronized DeclaracaoRegistrada declararVitoria(String jogadorId) {
		validarJogador(jogadorId);
		// Valida com o estado já existente, antes de qualquer sincronização: a
		// recusa não pode sincronizar, iniciar turno/rodada nem alterar estado.
		DeclaracaoRegistrada declaracao = registrarDeclaracaoVitoria(jogadorId, null);
		eventos.add(new Evento(0, jogadorId, ACAO_DECLARAR_VITORIA, detalheDeclaracao(declaracao)));
		versao++;
		return declaracao;
	}

	/** Oportunidade de saque pendente do vencedor, se houver. */
	public synchronized Optional<Saque.Oportunidade> saquePendente(String vencedorId) {
		validarJogador(vencedorId);
		return Optional.ofNullable(saquesPendentes.get(vencedorId));
	}

	/** Todas as oportunidades de saque aguardando decisão. */
	public synchronized List<Saque.Oportunidade> saquesPendentes() {
		return List.copyOf(saquesPendentes.values());
	}

	/** Indica se o jogador tem capitão morto aguardando sucessão. */
	public synchronized boolean capitaoEmSucessao(String jogadorId) {
		validarJogador(jogadorId);
		return sucessoesPendentes.containsKey(jogadorId);
	}

	/** Capitão sucessor já definido para o jogador, se a sucessão estiver pendente. */
	public synchronized Optional<Capitao> capitaoSucessor(String jogadorId) {
		validarJogador(jogadorId);
		SucessaoPendente pendente = sucessoesPendentes.get(jogadorId);
		return pendente == null || pendente.capitao == null ? Optional.empty() : Optional.of(pendente.capitao);
	}

	/** Porto de origem do capitão sucessor, onde o ouro enterrado permanece válido. */
	public synchronized Optional<String> portoOuroEnterrado(String jogadorId) {
		validarJogador(jogadorId);
		return Optional.ofNullable(portoOuroEnterrado.get(jogadorId));
	}

	/**
	 * Define a embarcação (escuna/caravela) da sucessão pendente. Exige sucessão
	 * em aberto e tipo de escolha inicial.
	 *
	 * @throws RegraJogoException se não houver sucessão ou o tipo for inválido
	 */
	public synchronized void definirNavioSucessao(String jogadorId, TipoNavio tipo) {
		validarJogador(jogadorId);
		SucessaoPendente pendente = sucessoesPendentes.get(jogadorId);
		if (pendente == null) {
			throw new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
					"Não há sucessão pendente para " + jogadorId);
		}
		if (tipo == null || !tipo.escolhaInicial()) {
			throw new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
					"Navio de sucessão deve ser escuna ou caravela");
		}
		pendente.navioEscolhido = tipo;
		versao++;
	}

	/**
	 * Monta e aplica uma escolha de saque máxima respeitando limites: ouro
	 * disponível, espaço de carga, limite de mão de glória, armas de tipo único,
	 * especialistas de tipo único e limite de rumores secretos.
	 *
	 * @throws RegraJogoException se não houver saque pendente
	 */
	public synchronized Saque.Resultado saquearTudo(String vencedorId) {
		validarJogador(vencedorId);
		Saque.Oportunidade op = saquesPendentes.get(vencedorId);
		if (op == null) {
			throw new RegraJogoException(RegraJogoException.SEM_SAQUE,
					"Não há saque pendente para " + vencedorId);
		}
		List<Carga> cargaAtual = cargaDe(vencedorId);
		int espacoCarga = Math.max(0, capacidadeCargaDisponivel(vencedorId) - cargaAtual.size());
		List<String> cargas = op.cargas().stream().map(Carga::id).limit(espacoCarga).toList();
		int espacoCartas = Math.max(0, limiteMaoGloria(vencedorId) - cartasGloriaDe(vencedorId).size());
		List<String> cartas = op.cartasGloria().stream().map(Carta::id).limit(espacoCartas).toList();
		Set<String> tiposArmas = new LinkedHashSet<>();
		for (String arma : armasDe(vencedorId)) {
			tiposArmas.add(chaveTipoArmaEspecial(arma));
		}
		List<String> armas = new ArrayList<>();
		for (String id : op.armas()) {
			String tipo = chaveTipoArmaEspecial(id);
			if (armas.contains(id) || !tiposArmas.add(tipo)) {
				continue;
			}
			armas.add(id);
		}
		List<Especialista> atuais = estadoRumores.especialistas(vencedorId);
		List<TipoEspecialista> tipos = new ArrayList<>();
		List<String> idsEspecialistas = new ArrayList<>();
		for (Especialista especialista : atuais) {
			tipos.add(especialista.tipo());
			idsEspecialistas.add(especialista.id());
		}
		List<String> especialistas = new ArrayList<>();
		for (Especialista especialista : op.especialistas()) {
			if (!tipos.contains(especialista.tipo()) && !idsEspecialistas.contains(especialista.id())) {
				tipos.add(especialista.tipo());
				idsEspecialistas.add(especialista.id());
				especialistas.add(especialista.id());
			}
		}
		boolean rumor = op.rumor() != null && rumoresSecretos(vencedorId).size() < limiteRumores(vencedorId);
		Saque.Escolha escolha = new Saque.Escolha(op.ouroDisponivel(), cargas, cartas, rumor, armas,
				especialistas, false);
		return aplicarSaque(vencedorId, escolha);
	}

	/** Aplica um saque contendo apenas a captura do navio reivindicável. */
	public synchronized Saque.Resultado capturarNavio(String vencedorId) {
		validarJogador(vencedorId);
		return aplicarSaque(vencedorId, Saque.Escolha.apenasNavio());
	}

	/**
	 * Valida e aplica a escolha de saque do vencedor: exige oportunidade
	 * pendente, saque permitido (não afundado) e solicitações dentro dos limites
	 * disponíveis; transfere ouro/cargas/cartas/armas/especialistas/rumor e, se
	 * pedido, captura o navio, descartando o que não foi reivindicado.
	 *
	 * @param vencedorId jogador com saque pendente
	 * @param escolha itens selecionados (não pode ser nula)
	 * @throws RegraJogoException se a partida encerrou, não houver saque, o saque
	 * for inválido ou a escolha exceder limites/ids duplicados
	 */
	public synchronized Saque.Resultado aplicarSaque(String vencedorId, Saque.Escolha escolha) {
		validarJogador(vencedorId);
		if (encerrada) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		Objects.requireNonNull(escolha, "escolha de saque é obrigatória");
		Saque.Oportunidade op = saquesPendentes.get(vencedorId);
		if (op == null) {
			throw new RegraJogoException(RegraJogoException.SEM_SAQUE,
					"Não há saque pendente para " + vencedorId);
		}
		if (!op.permiteSaque()) {
			throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
					"Saque indisponível: afundar não é vitória por abordagem");
		}
		if (escolha.ouro() > op.ouroDisponivel()) {
			throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
					"Ouro pedido no saque excede o disponível: " + escolha.ouro() + " > "
							+ op.ouroDisponivel());
		}
		Map<String, Carga> cargasDisponiveis = new LinkedHashMap<>();
		for (Carga carga : op.cargas()) {
			cargasDisponiveis.put(carga.id(), carga);
		}
		validarIdsUnicos(escolha.cargas(), "cargas");
		for (String id : escolha.cargas()) {
			if (!cargasDisponiveis.containsKey(id)) {
				throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
						"Carga não disponível no saque: " + id);
			}
		}
		boolean capturar = escolha.capturarNavio();
		if (capturar) {
			if (!op.podeCapturarNavio() || op.navio() == null) {
				throw new RegraJogoException(RegraJogoException.CAPTURA_INVALIDA,
						"Navio do alvo não pode ser reivindicado");
			}
			if (preparacao == null) {
				throw new RegraJogoException(RegraJogoException.CAPTURA_INVALIDA,
						"Partida sem preparação não permite captura de navio");
			}
		}
		List<Carga> cargaAtual = cargaDe(vencedorId);
		// Ao capturar, a capacidade é a do navio reivindicado (já considerando danos).
		int capacidade = capturar ? Captura.capacidadeCarga(op.navio(), op.danosNavio())
				: capacidadeCargaDisponivel(vencedorId);
		if (cargaAtual.size() + escolha.cargas().size() > capacidade) {
			throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
					"Carga selecionada excede a capacidade do navio: " + capacidade);
		}
		Map<String, Carta> cartasDisponiveis = new LinkedHashMap<>();
		for (Carta carta : op.cartasGloria()) {
			cartasDisponiveis.put(carta.id(), carta);
		}
		validarIdsUnicos(escolha.cartas(), "cartas");
		for (String id : escolha.cartas()) {
			if (!cartasDisponiveis.containsKey(id)) {
				throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
						"Carta de glória não disponível no saque: " + id);
			}
		}
		int cartasAtuais = cartasGloriaDe(vencedorId).size();
		int limiteCartas = limiteMaoGloria(vencedorId);
		if (cartasAtuais + escolha.cartas().size() > limiteCartas) {
			throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
					"Mão de glória excederia o limite de " + limiteCartas + " cartas");
		}
		if (escolha.rumor() && op.rumor() == null) {
			throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
					"Alvo não possui rumor para saquear");
		}
		if (escolha.rumor() && rumoresSecretos(vencedorId).size() >= limiteRumores(vencedorId)) {
			throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
					"Limite de rumores atingido: jogador já possui " + limiteRumores(vencedorId));
		}
		validarIdsUnicos(escolha.armas(), "armas");
		Set<String> tiposArmas = new LinkedHashSet<>();
		for (String arma : armasDe(vencedorId)) {
			tiposArmas.add(chaveTipoArmaEspecial(arma));
		}
		for (String id : escolha.armas()) {
			if (!op.armas().contains(id)) {
				throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
						"Arma especial não disponível no saque: " + id);
			}
			String tipo = chaveTipoArmaEspecial(id);
			if (tiposArmas.contains(tipo)) {
				throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
						"Jogador já possui arma especial do tipo " + tipo);
			}
			tiposArmas.add(tipo);
		}
		Map<String, Especialista> especialistasDisponiveis = new LinkedHashMap<>();
		for (Especialista especialista : op.especialistas()) {
			especialistasDisponiveis.put(especialista.id(), especialista);
		}
		validarIdsUnicos(escolha.especialistas(), "especialistas");
		List<Especialista> atuais = estadoRumores.especialistas(vencedorId);
		Set<TipoEspecialista> tipos = new LinkedHashSet<>();
		Set<String> idsEspecialistas = new LinkedHashSet<>();
		for (Especialista especialista : atuais) {
			tipos.add(especialista.tipo());
			idsEspecialistas.add(especialista.id());
		}
		for (String id : escolha.especialistas()) {
			Especialista especialista = especialistasDisponiveis.get(id);
			if (especialista == null) {
				throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
						"Especialista não disponível no saque: " + id);
			}
			if (!tipos.add(especialista.tipo()) || !idsEspecialistas.add(especialista.id())) {
				throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
						"Especialista duplicado no saque: " + id);
			}
		}

		Saque.Resultado resultado = aplicarTransferenciasSaque(op, escolha, cargasDisponiveis,
				cartasDisponiveis, especialistasDisponiveis);
		descartarItensNaoReivindicados(op, escolha);
		saquesPendentes.remove(vencedorId);
		registrarEventoPublico(vencedorId, "SAQUE",
				"Saque de " + op.alvoId() + " (" + op.tipoAlvo().name() + "): " + resultado.ouroRecebido()
						+ " ouro(s), " + resultado.cargasRecebidas().size() + " carga(s), "
						+ resultado.cartasRecebidas().size() + " carta(s)"
						+ (resultado.navioCapturado() ? ", navio capturado" : ""));
		registrarMensagemPrivada(vencedorId, "Saque aplicado: " + resultado.paraJson());
		if (op.tipoAlvo() == Saque.TipoAlvo.JOGADOR) {
			if (escolha.capturarNavio()) {
				cancelarNavioPreservado(op.alvoId());
			} else {
				tentarOferecerNavioComUmaHistoria(op.alvoId());
			}
		}
		versao++;
		return resultado;
	}

	private void validarIdsUnicos(List<String> ids, String campo) {
		Set<String> vistos = new LinkedHashSet<>();
		for (String id : ids) {
			if (id == null || id.isBlank() || !vistos.add(id.trim())) {
				throw new RegraJogoException(RegraJogoException.SAQUE_INVALIDO,
						"Identificador repetido ou inválido em " + campo + ": " + id);
			}
		}
	}

	private List<Carta> cartasGloriaDe(String jogadorId) {
		return preparacao == null ? List.of() : preparacao.cartasGloria(jogadorId);
	}

	private Saque.Resultado aplicarTransferenciasSaque(Saque.Oportunidade op, Saque.Escolha escolha,
			Map<String, Carga> cargasDisponiveis, Map<String, Carta> cartasDisponiveis,
			Map<String, Especialista> especialistasDisponiveis) {
		String vencedorId = op.vencedorId();
		if (escolha.ouro() > 0) {
			definirOuro(vencedorId, ouroDe(vencedorId) + escolha.ouro());
		}
		List<String> cargasRecebidas = new ArrayList<>();
		List<Carga> novaCarga = new ArrayList<>(cargaDe(vencedorId));
		for (String id : escolha.cargas()) {
			novaCarga.add(cargasDisponiveis.get(id));
			cargasRecebidas.add(id);
		}
		if (!cargasRecebidas.isEmpty()) {
			definirCarga(vencedorId, novaCarga);
		}
		List<String> cartasRecebidas = new ArrayList<>();
		if (preparacao != null) {
			for (String id : escolha.cartas()) {
				preparacao.adicionarCartaGloria(vencedorId, cartasDisponiveis.get(id));
				cartasRecebidas.add(id);
			}
			for (String id : cartasRecebidas) {
				oferecerGloriaPosBatalha(vencedorId, EfeitoPosBatalha.Momento.AO_RECEBER_CARTA,
						cartasDisponiveis.get(id));
			}
		}
		String rumorRecebido = null;
		if (escolha.rumor() && op.rumor() != null) {
			adicionarRumorSecreto(vencedorId, op.rumor());
			rumorRecebido = op.rumor().id();
		}
		List<String> armasRecebidas = new ArrayList<>();
		if (!escolha.armas().isEmpty()) {
			List<String> armas = new ArrayList<>(armasDe(vencedorId));
			armas.addAll(escolha.armas());
			definirArmas(vencedorId, armas);
			armasRecebidas.addAll(escolha.armas());
		}
		List<String> especialistasRecebidos = new ArrayList<>();
		for (String id : escolha.especialistas()) {
			Especialista origem = especialistasDisponiveis.get(id);
			Especialista transferido = new Especialista(vencedorId, origem.carta(), origem.detalhes());
			estadoRumores.adicionarEspecialista(vencedorId, transferido);
			especialistasRecebidos.add(id);
		}
		boolean navioCapturado = false;
		String tipoNavioCapturado = null;
		if (escolha.capturarNavio()) {
			tipoNavioCapturado = aplicarCapturaSaque(op, vencedorId);
			navioCapturado = true;
		}
		List<String> descartados = new ArrayList<>();
		for (Carga carga : op.cargas()) {
			if (!escolha.cargas().contains(carga.id())) {
				descartados.add("CARGA:" + carga.id());
			}
		}
		for (Carta carta : op.cartasGloria()) {
			if (!escolha.cartas().contains(carta.id())) {
				descartados.add("CARTA:" + carta.id());
			}
		}
		if (op.rumor() != null && !escolha.rumor()) {
			descartados.add("RUMOR:" + op.rumor().id());
		}
		for (String arma : op.armas()) {
			if (!escolha.armas().contains(arma)) {
				descartados.add("ARMA:" + arma);
			}
		}
		for (Especialista especialista : op.especialistas()) {
			if (!escolha.especialistas().contains(especialista.id())) {
				descartados.add("ESPECIALISTA:" + especialista.id());
			}
		}
		return new Saque.Resultado(vencedorId, op.alvoId(), op.tipoAlvo(), op.porAbordagem(),
				escolha.ouro(), cargasRecebidas, cartasRecebidas, rumorRecebido, armasRecebidas,
				especialistasRecebidos, navioCapturado, tipoNavioCapturado, descartados);
	}

	private String aplicarCapturaSaque(Saque.Oportunidade op, String vencedorId) {
		Navio capturado = op.navio();
		int tripulacaoAntes = tripulacaoAtualDe(vencedorId);
		List<TipoModificacao> modificacoes = modificacoesDe(vencedorId);
		if (tabuleiro != null && !modificacoes.isEmpty()) {
			redistribuirModificacoesJogador(vencedorId, modificacoes);
			redistribuirModificacoesPendentes();
		} else {
			definirModificacoes(vencedorId, List.of());
		}
		Navio novo = Captura.novoNavioDoVencedor(vencedorId, capturado);
		preparacao.substituirNavio(vencedorId, novo);
		salvarEstadoEmbarcacao(vencedorId, estadoEmbarcacao(vencedorId).assumirNavio(novo,
				Captura.tripulacaoTransferida(tripulacaoAntes, novo), op.danosNavio(), true));
		return novo.tipo().name();
	}

	private void descartarItensNaoReivindicados(Saque.Oportunidade op, Saque.Escolha escolha) {
		if (preparacao == null) {
			return;
		}
		for (Carga carga : op.cargas()) {
			if (!escolha.cargas().contains(carga.id())) {
				descartarCartaCargaSeCatalogo(carga.id());
			}
		}
		for (Carta carta : op.cartasGloria()) {
			if (!escolha.cartas().contains(carta.id())) {
				descartarCartaGloria(op.alvoId(), carta);
			}
		}
		if (op.rumor() != null && !escolha.rumor()) {
			preparacao.descartarCartaRumor(op.rumor().carta());
		}
	}

	/**
	 * Designa um jogador para controlar um NPC contra um oponente, registrando o
	 * controle e publicando o evento correspondente.
	 *
	 * @throws RegraJogoException se os jogadores forem inválidos ou o NPC não existir
	 */
	public synchronized ControleNpc designarControleNpc(String npcId, String controladorId, String oponenteId) {
		validarJogador(controladorId);
		validarJogador(oponenteId);
		Npc npc = npcPorId(npcId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.EVENTO_INVALIDO, "NPC desconhecido: " + npcId));
		ControleNpc controle = new ControleNpc(npc.id(), oponenteId, controladorId);
		estadoNpcs.definirControle(npc.id(), controle);
		registrarEventoPublico(jogadores.get(0), "NPC_CONTROLE",
				"NPC " + npc.id() + " controlado por " + controladorId + " contra " + oponenteId);
		versao++;
		return controle;
	}

	/** Controle designado para um NPC, se houver. */
	public synchronized Optional<ControleNpc> controleNpc(String npcId) {
		return estadoNpcs.controle(npcId);
	}

	/** Todos os controles de NPC ativos. */
	public synchronized List<ControleNpc> controlesNpc() {
		return estadoNpcs.controles();
	}

	/** Marca o controlador do NPC como desconectado (pausa decisões delegadas). */
	public synchronized void marcarControladorNpcDesconectado(String npcId) {
		ControleNpc controle = exigirControleNpc(npcId);
		controle.marcarDesconectado();
		versao++;
	}

	/** Reconecta o controlador previamente marcado como desconectado. */
	public synchronized void reconectarControladorNpc(String npcId) {
		ControleNpc controle = exigirControleNpc(npcId);
		controle.reconectar();
		versao++;
	}

	/**
	 * Valida se a ação escolhida pelo controlador do NPC é legal frente aos
	 * valores atuais do NPC e do oponente.
	 *
	 * @throws RegraJogoException se não houver controle/NPC ou a escolha for ilegal
	 */
	public synchronized void validarEscolhaNpc(String npcId, String acao, int canhoesOponente,
			int tripulacaoOponente) {
		ControleNpc controle = exigirControleNpc(npcId);
		Npc npc = npcPorId(npcId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.EVENTO_INVALIDO, "NPC desconhecido: " + npcId));
		controle.validarEscolha(acao, npc.canhoesAtuais(), npc.tripulacaoAtual(), canhoesOponente,
				tripulacaoOponente);
	}

	/** Restaura os danos do NPC sobrevivente ao fim de um combate. */
	public synchronized void restaurarDanosNpcSobrevivente(String npcId) {
		Npc npc = npcPorId(npcId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.EVENTO_INVALIDO, "NPC desconhecido: " + npcId));
		npc.restaurarDanos();
		versao++;
	}

	private ControleNpc exigirControleNpc(String npcId) {
		return controleNpc(npcId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.CONTROLADOR_INVALIDO, "NPC sem controlador designado: " + npcId));
	}

	private com.dsg.nexusmod.mermar.dominio.Evento eventoClemenciaAtivo() {
		return eventosVigentes().stream()
				.filter(evento -> EfeitoCarta.CLEMENCIA.equals(evento.efeitoCodigo()))
				.findFirst().orElse(null);
	}

	private ResultadoAcao executarPerdaoClemencia(String jogadorId, long sequencia, ObjetoJson comando) {
		if (emCombate() || ataqueMercante != null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Perdão não pode ser usado durante combate ou ataque mercante");
		}
		if (turnoAtual == null || !turnoAtual.jogadorId().equals(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Perdão só pode ser usado durante o próprio turno");
		}
		com.dsg.nexusmod.mermar.dominio.Evento clemencia = eventoClemenciaAtivo();
		String eventoId = textoObrigatorio(comando, "evento");
		if (clemencia == null || eventoId == null || !clemencia.id().equals(eventoId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"O evento de Clemência informado não está ativo");
		}
		Nacao nacao = nacaoHabilidade(textoObrigatorio(comando, "nacao"));
		if (nacao == null || nacao == Nacao.DESCONHECIDA || tabuleiro.recompensa(jogadorId, nacao) != 1) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
					"Escolha uma nação com exatamente uma recompensa");
		}
		try {
			pagarPerdao(jogadorId, nacao);
		} catch (RegraJogoException e) {
			throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
		}
		String detalhe = "Perdão de " + nacao.name() + " obtido por 5 ouros";
		return new ResultadoAcao(detalhe, ObjetoJson.builder()
				.put("evento", eventoId).put("nacao", nacao.name())
				.put("custo", BigDecimal.valueOf(5))
				.put("recompensaRestante", BigDecimal.ZERO).build(), false);
	}

	/** Pagamento de perdão durante o próximo turno de cada capitão (evento Clemência). */
	public synchronized int pagarPerdao(String jogadorId, Nacao nacao) {
		validarJogador(jogadorId);
		if (nacao == null || nacao == Nacao.DESCONHECIDA) {
			throw new RegraJogoException(RegraJogoException.RECOMPENSA_INVALIDA,
					"Nacionalidade do perdão é obrigatória");
		}
		com.dsg.nexusmod.mermar.dominio.Evento clemencia = eventoClemenciaAtivo();
		if (clemencia == null) {
			throw new RegraJogoException(RegraJogoException.EVENTO_INVALIDO,
					"Não há evento de Clemência ativo");
		}
		if (turnoAtual == null || !turnoAtual.jogadorId().equals(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.FORA_DO_TURNO,
					"Perdão só pode ser usado durante o próprio turno");
		}
		String chaveUso = clemencia.id() + ":" + jogadorId;
		if (perdoesUsados.contains(chaveUso)) {
			throw new RegraJogoException(RegraJogoException.EVENTO_INVALIDO,
					"Perdão desta carta já utilizado por " + jogadorId);
		}
		int nivel = tabuleiro == null ? 0 : tabuleiro.recompensa(jogadorId, nacao);
		if (nivel > 1) {
			throw new RegraJogoException(RegraJogoException.RECOMPENSA_INVALIDA,
					"Perdão exige no máximo uma recompensa da nação escolhida");
		}
		if (saldoDisponivelNoPorto(jogadorId) < 5) {
			throw ErroDominio.de(CodigoErro.OURO_INSUFICIENTE, "Perdão exige 5 ouros")
					.paraRegraJogoException();
		}
		debitarOuroNoPorto(jogadorId, 5);
		if (nivel > 0) {
			removerRecompensa(jogadorId, nacao, 1);
		}
		perdoesUsados.add(chaveUso);
		registrarEventoPublico(jogadorId, "PERDAO",
				"Perdão obtido da nação " + nacao.name() + " por 5 ouros");
		versao++;
		return 0;
	}

	private void iniciarNovaRodada() {
		int numero = rodadaAtual == null ? 1 : rodadaAtual.numero() + 1;
		Rodada nova = new Rodada(numero, ordemDeTurnos());
		rodadaAtual = nova;
		if (tabuleiro != null) {
			tabuleiro.expurgarCenasMercador(numero);
		}
		turnoAtual = null;
		versao++;
		boolean reposicaoHook = ganchos.verificarTrilhaMercadores(this, numero);
		boolean reposicao = reposicaoHook || (tabuleiro != null && tabuleiro.reporMercadores());
		nova.registrarEtapa(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES,
				reposicao ? (reposicaoHook ? "reposicao_solicitada" : "reposicao_realizada") : "");
		selecaoEventoPendente = List.of();
		estadoEventos.limparEventosDaRodada();
		if (harnessModoTeste.ativo() && harnessModoTeste.prepararSelecaoEvento(nova)) {
			return;
		}
		Optional<Carta> evento = rebaralharEventosAoEsgotar
				? preparacao.comprarCartaRecompondoDescarte(TipoCarta.EVENTO)
				: preparacao.comprarCarta(TipoCarta.EVENTO);
		if (evento.isEmpty()) {
			nova.registrarEtapa(Rodada.Etapa.COMPRAR_EVENTO, "sem_carta");
			finalizarPorEncerramentoImediato(MOTIVO_SEM_EVENTO);
			return;
		}
		Carta cartaEvento = evento.get();
		iniciarEventoDaRodada(nova, cartaEvento);
	}

	private void iniciarEventoDaRodada(Rodada nova, Carta cartaEvento) {
		nova.definirEvento(cartaEvento);
		nova.registrarEtapa(Rodada.Etapa.COMPRAR_EVENTO, cartaEvento.id());
		estadoEventos.limparEventosDaRodada();
		com.dsg.nexusmod.mermar.dominio.Evento eventoRodada = new com.dsg.nexusmod.mermar.dominio.Evento(
				cartaEvento);
		processarAtivacoesDoEvento(eventoRodada, cartaEvento, 0, new ArrayList<>(), nova);
	}

	private void concluirRodadaEIniciarTurnos(Rodada rodada, Carta evento) {
		if (encerrada || rodada != rodadaAtual || turnoAtual != null) {
			return;
		}
		rodada.registrarEtapa(Rodada.Etapa.RESOLVER_EVENTO, evento.id());
		rodada.registrarEtapa(Rodada.Etapa.TURNOS, "");
		rodada.iniciarTurnos();
		iniciarTurno(rodada.jogadorAtual());
	}

	private PosicaoNavio posicaoInicialDe(String jogador) {
		Preparacao.PosicaoInicial posicao = preparacao.posicao(jogador);
		String porto = posicao.porto() == null ? "" : posicao.porto().trim();
		String zona = posicao.zona() == null ? "" : posicao.zona().trim();
		if (!porto.isEmpty()) {
			return PosicaoNavio.emPorto(zona, porto);
		}
		if (!zona.isEmpty()) {
			return PosicaoNavio.noMar(zona);
		}
		return PosicaoNavio.emPorto(zona, "POSICAO_PENDENTE");
	}

	/**
	 * Atualiza a posição pública de um navio (porto ou mar). As regras de
	 * custo de ação e adjacência pertencem à fase 06; aqui o servidor valida a
	 * coerência entre zona e porto e publica apenas a posição.
	 */
	public synchronized void registrarMovimento(String jogadorId, String zonaId, String portoId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui tabuleiro");
		}
		ZonaMaritima zona = tabuleiro.zona(zonaId);
		if (zona == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Zona desconhecida no tabuleiro: " + zonaId);
		}
		String portoLimpo = portoId == null ? "" : portoId.trim();
		PosicaoNavio nova;
		if (portoLimpo.isEmpty()) {
			nova = PosicaoNavio.noMar(zona.id());
		} else {
			Porto porto = tabuleiro.porto(portoLimpo);
			if (porto == null || !porto.zonaId().equals(zona.id())) {
				throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
						"Porto " + portoLimpo + " não pertence à zona " + zona.id());
			}
			nova = PosicaoNavio.emPorto(zona.id(), porto.id());
		}
		frota.moverPara(jogadorId, nova);
		if (nova.emPorto()) {
			revelarModificacaoDoPorto(nova.portoId());
		}
		String detalhe = nova.emPorto()
				? "Posição pública: zona " + nova.zonaId() + ", porto " + nova.portoId()
				: "Posição pública: zona " + nova.zonaId() + ", no mar";
		eventos.add(new Evento(0, jogadorId, "MOVER", detalhe));
		versao++;
	}

	/**
	 * Registra um evento público (sem sequência de comando) atribuído ao jogador,
	 * visível na mesa e nas visões públicas.
	 *
	 * @throws RegraJogoException se o jogador for inválido ou a ação estiver vazia
	 */
	public synchronized void registrarEventoPublico(String jogadorId, String acao, String detalhePublico) {
		validarJogador(jogadorId);
		if (acao == null || acao.isBlank()) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Ação do evento público é obrigatória");
		}
		eventos.add(new Evento(0, jogadorId, acao.trim(), detalhePublico));
		versao++;
	}

	/**
	 * Registra mensagem privada para o destinatário; o texto é exibido apenas na
	 * visão privada dele e recebe ordem sequencial.
	 *
	 * @throws RegraJogoException se o destinatário for inválido ou o texto vazio
	 */
	public synchronized void registrarMensagemPrivada(String destinatarioId, String texto) {
		validarJogador(destinatarioId);
		if (texto == null || texto.isBlank()) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Mensagem privada não pode ser vazia");
		}
		mensagensPrivadas.add(new MensagemPrivada(mensagensPrivadas.size() + 1L, destinatarioId, texto.trim()));
		versao++;
	}

	/**
	 * Anuncia publicamente um enterro de ouro sem revelar a quantia; o total
	 * enterrado permanece somente na visão privada do dono.
	 */
	public synchronized void anunciarEnterroOuro(String jogadorId, int quantidade) {
		validarJogador(jogadorId);
		if (quantidade <= 0) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Quantidade enterrada deve ser maior que zero");
		}
		int total = ouroEnterrado.getOrDefault(jogadorId, 0) + quantidade;
		ouroEnterrado.put(jogadorId, total);
		registrarMovimentoOuroEnterrado(jogadorId, "ENTERRO", quantidade, total);
		eventos.add(new Evento(0, jogadorId, "ENTERRO_OURO",
				"Anúncio público: enterro de ouro (quantia não revelada)"));
		versao++;
	}

	/**
	 * Enterra ouro retirado do saldo a bordo, somente quando o capitão está no
	 * próprio porto de origem. O ato é anunciado sem revelar a quantia.
	 */
	public synchronized int enterrarOuro(String jogadorId, int quantidade) {
		validarJogador(jogadorId);
		if (encerrada) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		sincronizarAndamentoComPreparacao();
		PosicaoNavio posicao = frota.posicao(jogadorId);
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		String portoOrigem = capitao == null ? "" : capitao.portoOrigem();
		if (posicao == null || !posicao.emPorto()
				|| !podeEnterrarOuroNoPorto(jogadorId, posicao.portoId())) {
			throw new RegraJogoException(RegraJogoException.OURO_ENTERRO_INVALIDO,
					"Ouro só pode ser enterrado no porto de origem do capitão (" + portoOrigem
							+ ") ou nos portos adicionais da habilidade");
		}
		if (quantidade <= 0) {
			throw new RegraJogoException(RegraJogoException.OURO_ENTERRO_INVALIDO,
					"Quantidade a enterrar deve ser positiva");
		}
		int aBordo = ouroDe(jogadorId);
		if (quantidade > aBordo) {
			throw ErroDominio.de(CodigoErro.OURO_INSUFICIENTE,
					"Ouro a bordo insuficiente para enterrar: pedido " + quantidade + ", disponível " + aBordo)
					.paraRegraJogoException();
		}
		int total = ouroEnterrado.getOrDefault(jogadorId, 0) + quantidade;
		ouroEnterrado.put(jogadorId, total);
		registrarMovimentoOuroEnterrado(jogadorId, "ENTERRO", quantidade, total);
		definirOuro(jogadorId, aBordo - quantidade);
		int pontos = OuroEnterrado.pontosSecretos(total);
		boolean portoAdicional = !OuroEnterrado.podeEnterrar(posicao.portoId(), portoOrigem);
		eventos.add(new Evento(0, jogadorId, "ENTERRO_OURO",
				"Anúncio público: enterro de ouro (quantia não revelada)"));
		mensagensPrivadas.add(new MensagemPrivada(mensagensPrivadas.size() + 1L, jogadorId,
				"Ouro enterrado: " + quantidade + "; total enterrado: " + total + "; pontos secretos: "
						+ pontos + (portoAdicional ? "; porto adicional pela habilidade "
								+ HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL : "")));
		versao++;
		return pontos;
	}

	/** Alias de compatibilidade para {@link #enterrarOuro(String, int)}. */
	public synchronized int enterrarOuroNoPorto(String jogadorId, int quantidade) {
		return enterrarOuro(jogadorId, quantidade);
	}

	/** Indica se o ouro enterrado pode ser gasto no porto atual (origem ou adicional). */
	public synchronized boolean podeUsarOuroEnterrado(String jogadorId) {
		validarJogador(jogadorId);
		return podeUsarOuroEnterradoNoPorto(jogadorId);
	}

	private boolean podeUsarOuroEnterradoNoPorto(String jogadorId) {
		PosicaoNavio posicao = frota.posicao(jogadorId);
		if (posicao == null || !posicao.emPorto()) {
			return false;
		}
		return podeUsarOuroEnterradoNoPorto(jogadorId, posicao.portoId());
	}

	private int saldoDisponivelNoPorto(String jogadorId) {
		int aBordo = ouroDe(jogadorId);
		if (!podeUsarOuroEnterradoNoPorto(jogadorId)) {
			return aBordo;
		}
		return aBordo + ouroEnterrado.getOrDefault(jogadorId, 0);
	}

	private int debitarOuroNoPorto(String jogadorId, int custo) {
		boolean podeEnterrado = podeUsarOuroEnterradoNoPorto(jogadorId);
		boolean preferir = acaoPortoAtual != null && acaoPortoAtual.preferirOuroEnterrado();
		int aBordo = ouroDe(jogadorId);
		int enterrado = ouroEnterrado.getOrDefault(jogadorId, 0);
		OuroEnterrado.Gasto gasto = OuroEnterrado.gastar(aBordo, enterrado, custo, podeEnterrado, preferir);
		definirOuro(jogadorId, gasto.ouroABordoRestante());
		if (gasto.usouOuroEnterrado()) {
			ouroEnterrado.put(jogadorId, gasto.ouroEnterradoRestante());
			registrarMovimentoOuroEnterrado(jogadorId, "GASTO",
					gasto.ouroEnterradoRestante() - enterrado, gasto.ouroEnterradoRestante());
		}
		return gasto.ouroABordoRestante();
	}

	/**
	 * Gasta ouro a bordo ou enterrado no porto de origem. O ouro enterrado só
	 * pode ser consumido no próprio porto de origem do capitão atual.
	 */
	public synchronized OuroEnterrado.Gasto gastarOuroNoPortoOrigem(String jogadorId, int custo,
			boolean preferirEnterrado) {
		validarJogador(jogadorId);
		if (encerrada) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		sincronizarAndamentoComPreparacao();
		if (custo < 0) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Custo do gasto não pode ser negativo");
		}
		PosicaoNavio posicao = frota.posicao(jogadorId);
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		String portoOrigem = capitao == null ? "" : capitao.portoOrigem();
		if (posicao == null || !posicao.emPorto()
				|| !podeUsarOuroEnterradoNoPorto(jogadorId, posicao.portoId())) {
			throw new RegraJogoException(RegraJogoException.OURO_ENTERRO_INVALIDO,
					"Gasto com ouro enterrado exige estar no porto de origem do capitão (" + portoOrigem
							+ ") ou nos portos adicionais da habilidade");
		}
		int aBordo = ouroDe(jogadorId);
		int enterrado = ouroEnterrado.getOrDefault(jogadorId, 0);
		if (custo > aBordo + enterrado) {
			throw ErroDominio.de(CodigoErro.OURO_INSUFICIENTE,
					"Ouro insuficiente: custo " + custo + ", disponível " + (aBordo + enterrado))
					.paraRegraJogoException();
		}
		OuroEnterrado.Gasto gasto = OuroEnterrado.gastar(aBordo, enterrado, custo, true, preferirEnterrado);
		definirOuro(jogadorId, gasto.ouroABordoRestante());
		if (gasto.usouOuroEnterrado()) {
			ouroEnterrado.put(jogadorId, gasto.ouroEnterradoRestante());
			registrarMovimentoOuroEnterrado(jogadorId, "GASTO",
					gasto.ouroEnterradoRestante() - enterrado, gasto.ouroEnterradoRestante());
		}
		versao++;
		return gasto;
	}

	/** Variante de {@link #gastarOuroNoPortoOrigem(String, int, boolean)} que prioriza ouro a bordo. */
	public synchronized OuroEnterrado.Gasto gastarOuroNoPortoOrigem(String jogadorId, int custo) {
		return gastarOuroNoPortoOrigem(jogadorId, custo, false);
	}

	/** Alias semântico de {@link #gastarOuroNoPortoOrigem(String, int, boolean)}. */
	public synchronized OuroEnterrado.Gasto gastarOuro(String jogadorId, int custo, boolean preferirEnterrado) {
		return gastarOuroNoPortoOrigem(jogadorId, custo, preferirEnterrado);
	}

	/** Revela publicamente a demanda do porto no tabuleiro. */
	public synchronized void revelarDemanda(String portoId) {
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui tabuleiro");
		}
		tabuleiro.revelarDemanda(portoId);
		versao++;
	}

	/** Revela publicamente a modificação (evento de porto) do porto informado. */
	public synchronized void revelarModificacao(String portoId) {
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui tabuleiro");
		}
		tabuleiro.revelarModificacao(portoId);
		versao++;
	}

	/**
	 * Encerra a partida (idempotente): bloqueia novos comandos e incrementa a
	 * versão apenas na primeira chamada.
	 */
	public synchronized void encerrar() {
		if (!encerrada) {
			encerrada = true;
			versao++;
		}
	}

	/** Identificador da partida. */
	public String id() {
		return id;
	}

	/** Jogadores na ordem de turno (lista imutável). */
	public synchronized List<String> jogadores() {
		return jogadores;
	}

	/** Versão monotônica do estado, usada para invalidar caches e notificar mudanças. */
	public synchronized long versao() {
		return versao;
	}

	/** Última sequência de comando aplicada para o jogador (0 se nenhuma). */
	public synchronized long ultimaSequencia(String jogadorId) {
		return diarioComandos.ultimaSequencia(jogadorId);
	}

	/** Cópia imutável de todos os eventos públicos registrados. */
	public synchronized List<Evento> eventos() {
		return List.copyOf(eventos);
	}

	/** Quantidade de eventos públicos registrados. */
	public synchronized int totalEventos() {
		return eventos.size();
	}

	/** Resumo do último início de turno montado para o jogador, se existir. */
	public synchronized Optional<ResumoInicioTurno> resumoInicioTurno(String jogadorId) {
		return Optional.ofNullable(resumoTurnoPorJogador.get(jogadorId));
	}

	/** Marco de eventos já consumidos no resumo de início de turno do jogador. */
	public synchronized int marcoEventos(String jogadorId) {
		return marcoEventosPorJogador.getOrDefault(jogadorId, 0);
	}

	/** Decisão pendente atualmente aberta, ou {@code null}. */
	public synchronized DecisaoPendente decisaoPendente() {
		return decisaoPendenteAtual();
	}

	/** Preparação vinculada à partida (pode ser nula). */
	public Preparacao preparacao() {
		return preparacao;
	}

	/** Cópia do documento de estado privado definido para o jogador, ou {@code null}. */
	public synchronized ObjetoJson estadoPrivado(String jogadorId) {
		ObjetoJson privado = estadosPrivados.get(jogadorId);
		return privado == null ? null : privado.copia();
	}

	/** Tabuleiro da partida (pode ser nulo sem preparação). */
	public synchronized Tabuleiro tabuleiro() {
		return tabuleiro;
	}

	public synchronized PosicaoNavio posicaoNavio(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		return frota.posicao(jogadorId);
	}

	public synchronized int ouroEnterrado(String jogadorId) {
		validarJogador(jogadorId);
		return ouroEnterrado.getOrDefault(jogadorId, 0);
	}

	public synchronized int pontosSecretos(String jogadorId) {
		validarJogador(jogadorId);
		return OuroEnterrado.pontosSecretos(ouroEnterrado.getOrDefault(jogadorId, 0));
	}

	public synchronized int pontuacaoTotal(String jogadorId) {
		validarJogador(jogadorId);
		return gloriaPublica(jogadorId) + pontosSecretos(jogadorId);
	}

	/**
	 * Indica se o jogador pode declarar vitória: partida ativa, preparação
	 * revelada, é a vez dele, sem decisão nem sucessão pendente, ainda não
	 * declarou e atingiu glória pública + pontos secretos >= meta. Consulta
	 * somente-leitura: não sincroniza, não inicia turno/rodada e não altera o
	 * estado nem a versão da partida.
	 */
	public synchronized boolean podeDeclararVitoria(String jogadorId) {
		validarJogador(jogadorId);
		return validarDeclaracaoVitoria(jogadorId).valida();
	}

	/**
	 * Ajusta a meta de vitória para a partida (deve ser positiva).
	 *
	 * @throws IllegalArgumentException se {@code meta <= 0}
	 */
	public synchronized void definirMetaVitoria(int meta) {
		if (meta <= 0) {
			throw new IllegalArgumentException("Meta de vitória deve ser positiva: " + meta);
		}
		metaVitoria = meta;
		versao++;
	}

	public synchronized int metaVitoria() {
		return metaVitoria;
	}

	/** Define se eventos esgotados devem ser recompostos a partir do descarte. */
	public synchronized void definirRebaralharEventosAoEsgotar(boolean rebaralhar) {
		this.rebaralharEventosAoEsgotar = rebaralhar;
		versao++;
	}

	public synchronized boolean rebaralharEventosAoEsgotar() {
		return rebaralharEventosAoEsgotar;
	}

	public synchronized List<DeclaracaoRegistrada> declaracoesVitoria() {
		return List.copyOf(declaracoesVitoria);
	}

	public synchronized Optional<DeclaracaoRegistrada> ultimaDeclaracaoVitoria() {
		return declaracoesVitoria.isEmpty() ? Optional.empty()
				: Optional.of(declaracoesVitoria.get(declaracoesVitoria.size() - 1));
	}

	/** Há declaração de vitória registrada aguardando o fim da rodada para encerrar. */
	public synchronized boolean declaracaoVitoriaPendente() {
		return !encerrada && !declaracoesVitoria.isEmpty();
	}

	/** Resultado final consolidado, ou {@code null} se a partida não encerrou. */
	public synchronized ResultadoPartida resultado() {
		return resultado;
	}

	/** Alias em {@code Optional} de {@link #resultado()}. */
	public synchronized Optional<ResultadoPartida> resultadoFinal() {
		return Optional.ofNullable(resultado);
	}

	/** Alias em {@code Optional} de {@link #resultado()} (compatibilidade). */
	public synchronized Optional<ResultadoPartida> resultadoPartida() {
		return Optional.ofNullable(resultado);
	}

	public synchronized List<String> vencedores() {
		return resultado == null ? List.of() : resultado.vencedores();
	}

	public synchronized String condicaoEncerramento() {
		return resultado == null ? "" : resultado.condicaoEncerramento();
	}

	public synchronized String desempateUtilizado() {
		return resultado == null ? "" : resultado.desempate();
	}

	/** Número da rodada atual (0 antes da primeira rodada). */
	public synchronized int rodada() {
		sincronizarAndamentoComPreparacao();
		return rodadaAtual == null ? 0 : rodadaAtual.numero();
	}

	/** Jogador ativo no turno atual, ou string vazia sem turno. */
	public synchronized String jogadorAtivo() {
		sincronizarAndamentoComPreparacao();
		return turnoAtual == null ? "" : turnoAtual.jogadorId();
	}

	/** Ações restantes do turno atual (0 sem turno). */
	public synchronized int acoesRestantes() {
		sincronizarAndamentoComPreparacao();
		return turnoAtual == null ? 0 : turnoAtual.acoesRestantes();
	}

	public synchronized Rodada rodadaAtual() {
		sincronizarAndamentoComPreparacao();
		return rodadaAtual;
	}

	public synchronized Turno turnoAtual() {
		sincronizarAndamentoComPreparacao();
		return turnoAtual;
	}

	public synchronized List<TestePericia> testesPericia() {
		return List.copyOf(testesPericia);
	}

	public synchronized String motivoEncerramento() {
		return motivoEncerramento;
	}

	public synchronized boolean encerrada() {
		return encerrada;
	}

	/** Define diretamente o nível de recompensa do jogador contra a nação. */
	public synchronized void definirRecompensa(String jogadorId, Nacao nacao, int nivel) {
		validarJogador(jogadorId);
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO, "A partida não possui tabuleiro");
		}
		tabuleiro.definirRecompensa(jogadorId, nacao, nivel);
		versao++;
	}

	/**
	 * Recebe recompensa por iniciar combate contra um alvo não pirata (inclusive
	 * ataque mercante). Piratas não geram nova recompensa por essa ação.
	 */
	public synchronized int registrarRecompensaPorAcaoHostil(String agressorId, String alvoId, Nacao nacao) {
		validarJogador(agressorId);
		if (alvoId != null && !alvoId.isBlank() && jogadores.contains(alvoId) && ehPirata(alvoId)) {
			return tabuleiro == null ? 0 : tabuleiro.recompensa(agressorId, nacao);
		}
		return adicionarRecompensa(agressorId, nacao, 1, "ACAO_HOSTIL");
	}

	/** Derrotar uma embarcação naval gera outra recompensa da nação da embarcação. */
	public synchronized int registrarRecompensaPorDerrotaNaval(String vencedorId, Nacao nacaoEmbarcacao) {
		validarJogador(vencedorId);
		return adicionarRecompensa(vencedorId, nacaoEmbarcacao, 1, "DERROTA_NAVAL");
	}

	/**
	 * Soma pontos de recompensa (limitados ao máximo por nação), publica evento e
	 * mensagem privada e falha missão de corso cujo alvo seja essa nação.
	 * Pontos não positivos apenas devolvem o nível atual.
	 */
	public synchronized int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo) {
		validarJogador(jogadorId);
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO, "A partida não possui tabuleiro");
		}
		if (nacao == null || nacao == Nacao.DESCONHECIDA) {
			throw new RegraJogoException(RegraJogoException.RECOMPENSA_INVALIDA,
					"Recompensa exige uma nação confirmada");
		}
		if (pontos <= 0) {
			return tabuleiro.recompensa(jogadorId, nacao);
		}
		int novo = tabuleiro.adicionarRecompensa(jogadorId, nacao, pontos);
		registrarEventoPublico(jogadorId, "RECOMPENSA",
				"Recompensa " + nacao.name() + " +" + pontos + " (" + motivo + "); nível " + novo
						+ " (máximo " + LIMITE_RECOMPENSA_POR_NACAO + ")");
		registrarMensagemPrivada(jogadorId,
				"Recompensa " + nacao.name() + " agora nível " + novo + " (" + motivo + ")");
		Missao missaoCorsaria = missaoAtivaDoJogador(jogadorId);
		if (missaoCorsaria != null && nacaoCorsaria(missaoCorsaria) == nacao) {
			falharMissao(missaoCorsaria, jogadorId,
					"recompensa " + nacao.name() + " encerrou a carta de corso");
		}
		versao++;
		return novo;
	}

	/** Perdão/redução de recompensa; ao chegar a zero a respectiva recompensa é retirada. */
	public synchronized int removerRecompensa(String jogadorId, Nacao nacao, int pontos) {
		validarJogador(jogadorId);
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO, "A partida não possui tabuleiro");
		}
		if (nacao == null) {
			throw new RegraJogoException(RegraJogoException.RECOMPENSA_INVALIDA,
					"Nacionalidade da recompensa é obrigatória");
		}
		int novo = tabuleiro.removerRecompensa(jogadorId, nacao, Math.max(0, pontos));
		registrarEventoPublico(jogadorId, "RECOMPENSA",
				"Recompensa " + nacao.name() + " reduzida para nível " + novo);
		versao++;
		return novo;
	}

	/** Indica se o jogador é considerado pirata perante alguma nação reconhecida. */
	public synchronized boolean ehPirata(String jogadorId) {
		validarJogador(jogadorId);
		return tabuleiro != null && tabuleiro.ehPirata(jogadorId);
	}

	/**
	 * Prêmio por derrotar um jogador pirata: 5 ouros por nível de recompensa
	 * elegível. A elegibilidade exclui nações em guerra com a nacionalidade do
	 * vencedor (regra provisória até confirmação da seção 19).
	 */
	public synchronized int concederPremioDerrotaJogadorPirata(String vencedorId, String derrotadoId) {
		validarJogador(vencedorId);
		validarJogador(derrotadoId);
		if (!ehPirata(derrotadoId)) {
			return 0;
		}
		concluirMissaoPorDerrotaPirata(vencedorId);
		concluirMissoesPorDerrotaEmbarcacao(vencedorId);
		int niveisElegiveis = 0;
		for (Nacao nacao : Nacao.values()) {
			if (nacao == Nacao.DESCONHECIDA) {
				continue;
			}
			int nivel = tabuleiro == null ? 0 : tabuleiro.recompensa(derrotadoId, nacao);
			if (nivel > 0 && premioElegivel(vencedorId, nacao)) {
				niveisElegiveis += nivel;
			}
		}
		int premio = niveisElegiveis * VALOR_PREMIO_POR_NIVEL;
		if (premio > 0) {
			definirOuro(vencedorId, ouroDe(vencedorId) + premio);
			registrarEventoPublico(vencedorId, "PREMIO",
					"Prêmio por derrotar o pirata " + derrotadoId + ": " + premio + " ouros ("
							+ niveisElegiveis + " nível(is) elegível(is))");
			registrarMensagemPrivada(vencedorId, "Prêmio recebido: " + premio + " ouros");
			versao++;
		}
		return premio;
	}

	/**
	 * Prêmio por derrotar NPC pirata: 5 ouros por escuna ou 15 por fragata,
	 * exclusivo para vencedor não pirata.
	 */
	public synchronized int concederPremioDerrotaNpcPirata(String vencedorId, TipoNavio tipoNpc) {
		validarJogador(vencedorId);
		if (tipoNpc != null) {
			concluirMissaoPorDerrotaPirata(vencedorId);
			concluirMissoesPorDerrotaEmbarcacao(vencedorId);
		}
		if (ehPirata(vencedorId) || tipoNpc == null) {
			return 0;
		}
		int premio = RegistroNpcs.PADRAO.capacidade(CategoriaNpc.PIRATA, DerrotaNpc.class)
				.map(capacidade -> capacidade.premioDerrota(tipoNpc))
				.orElse(0);
		if (premio > 0) {
			definirOuro(vencedorId, ouroDe(vencedorId) + premio);
			registrarEventoPublico(vencedorId, "PREMIO",
					"Prêmio por derrotar NPC pirata (" + tipoNpc.name() + "): " + premio + " ouros");
			registrarMensagemPrivada(vencedorId,
					"Prêmio por NPC pirata " + tipoNpc.name() + ": " + premio + " ouros");
			versao++;
		}
		return premio;
	}

	private void concluirMissaoPorDerrotaPirata(String vencedorId) {
		Missao missao = missaoAtivaDoTipo(vencedorId, TipoConclusaoMissao.DERROTAR_PIRATA);
		if (missao == null) {
			return;
		}
		aplicarConclusaoMissao(missao, vencedorId, missao.detalhes().recompensaOuro());
	}

	private void concluirMissoesPorDerrotaEmbarcacao(String vencedorId) {
		Missao missao = missaoAtivaDoTipo(vencedorId, TipoConclusaoMissao.DERROTAR_EMBARCACAO);
		if (missao == null) {
			return;
		}
		aplicarConclusaoMissao(missao, vencedorId, missao.detalhes().recompensaOuro());
	}

	private void concederBonusMercadoresFranceses(String jogadorId, String motivo) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		EfeitoMissao estrategia = registroMissao(missao);
		if (estrategia == null) {
			return;
		}
		Optional<EfeitoMissao.ResultadoBonusEvento> resultado = estrategia
				.bonusPorDerrotaMercadorFrances(new ContextoEfeitoPartida(this), jogadorId, missao, motivo);
		if (resultado.isEmpty()) {
			return;
		}
		if (resultado.get().concluir()) {
			aplicarConclusaoMissao(missao, jogadorId, 0);
		}
		versao++;
	}

	private boolean premioElegivel(String vencedorId, Nacao nacaoPagadora) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(vencedorId);
		if (capitao == null || capitao.nacionalidade() == null
				|| capitao.nacionalidade() == Nacao.DESCONHECIDA) {
			return true;
		}
		return !emGuerra(capitao.nacionalidade(), nacaoPagadora);
	}

	/**
	 * Declara guerra entre duas nações conhecidas e distintas, atualiza as
	 * embarcações NPC afetadas e publica o evento.
	 *
	 * @throws IllegalArgumentException para nações nulas/iguais/desconhecidas
	 */
	public synchronized void definirGuerra(Nacao primeira, Nacao segunda) {
		if (primeira == null || segunda == null || primeira == Nacao.DESCONHECIDA
				|| segunda == Nacao.DESCONHECIDA || primeira == segunda) {
			throw new IllegalArgumentException("Guerra exige duas nações conhecidas e distintas");
		}
		estadoGuerras.declarar(primeira, segunda);
		atualizarEmbarcacoesNpcPorGuerra();
		registrarEventoPublico(jogadores.get(0), "GUERRA",
				"Guerra entre " + primeira.name() + " e " + segunda.name());
		versao++;
	}

	/** Encerra a guerra entre as nações (idempotente) e reavalia NPCs. */
	public synchronized void encerrarGuerra(Nacao primeira, Nacao segunda) {
		if (primeira == null || segunda == null) {
			return;
		}
		estadoGuerras.encerrar(primeira, segunda);
		atualizarEmbarcacoesNpcPorGuerra();
		versao++;
	}

	/** Indica se as duas nações estão em guerra atualmente. */
	public synchronized boolean emGuerra(Nacao primeira, Nacao segunda) {
		if (primeira == null || segunda == null) {
			return false;
		}
		return estadoGuerras.emGuerra(primeira, segunda);
	}

	/** Indica se a nação está em guerra com ao menos outra nação. */
	public synchronized boolean nacaoEmGuerra(Nacao nacao) {
		if (nacao == null || nacao == Nacao.DESCONHECIDA) {
			return false;
		}
		return estadoGuerras.nacaoEmGuerra(nacao);
	}

	private void atualizarEmbarcacoesNpcPorGuerra() {
		for (Npc npc : estadoNpcs.todos()) {
			atualizarEmbarcacaoNpc(npc);
		}
		for (Npc npc : estadoNpcs.emPilhas()) {
			atualizarEmbarcacaoNpc(npc);
		}
	}

	private void atualizarEmbarcacaoNpc(Npc npc) {
		if (npc == null) {
			return;
		}
		RegistroNpcs.PADRAO.capacidade(npc.categoria(), EmbarcacaoNpc.class)
				.ifPresent(capacidade -> capacidade.atualizarEmbarcacao(contextoNpc, npc));
	}

	/** Cópia imutável de todas as mensagens privadas (a filtragem por dono ocorre nas projeções). */
	public synchronized List<MensagemPrivada> mensagensPrivadas() {
		return List.copyOf(mensagensPrivadas);
	}

	public synchronized void definirInterpretacaoPrecoCompra(InterpretacaoPrecoCompra interpretacao) {
		this.interpretacaoPreco = Objects.requireNonNull(interpretacao,
				"interpretação de preço de compra é obrigatória");
	}

	public synchronized InterpretacaoPrecoCompra interpretacaoPrecoCompra() {
		return interpretacaoPreco;
	}

	/** Troca o ponto único de decisão do IM-05 (padrão preserva o comportamento atual). */
	public synchronized void definirPoliticaRevelacaoPorto(PoliticaRevelacaoPorto politica) {
		this.politicaRevelacaoPorto = Objects.requireNonNull(politica, "política de revelação é obrigatória");
	}

	public synchronized PoliticaRevelacaoPorto politicaRevelacaoPorto() {
		return politicaRevelacaoPorto;
	}

	/** Ouro a bordo do jogador (exclui ouro enterrado). */
	public synchronized int ouro(String jogadorId) {
		validarJogador(jogadorId);
		return ouroDe(jogadorId);
	}

	/** Cargas atuais do jogador (cópia imutável). */
	public synchronized List<Carga> carga(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(cargaDe(jogadorId));
	}

	/** Capacidade de carga vigente (base + habilidades/modificações). */
	public synchronized int capacidadeCarga(String jogadorId) {
		validarJogador(jogadorId);
		return capacidadeDeCarga(jogadorId);
	}

	/** Modificações instaladas na embarcação do jogador (cópia imutável). */
	public synchronized List<TipoModificacao> modificacoes(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(modificacoesDe(jogadorId));
	}

	/** Armas especiais disponíveis ao jogador (cópia imutável). */
	public synchronized List<String> armasEspeciais(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(armasDe(jogadorId));
	}

	/** Tripulação atual da embarcação do jogador. */
	public synchronized int tripulacaoAtual(String jogadorId) {
		validarJogador(jogadorId);
		return tripulacaoAtualDe(jogadorId);
	}

	/** Glória pública acumulada pelo jogador no tabuleiro. */
	public synchronized int gloriaPublica(String jogadorId) {
		validarJogador(jogadorId);
		return tabuleiro == null ? 0 : tabuleiro.gloriaPorJogador().getOrDefault(jogadorId, 0);
	}

	/** Missões ativas sincronizadas com a preparação. */
	public synchronized List<Missao> missoes() {
		sincronizarMissoes();
		return missoesAtivas.todas();
	}

	/** Missão ativa do jogador, se houver. */
	public synchronized Optional<Missao> missaoDoJogador(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarMissoes();
		return Optional.ofNullable(missaoAtivaDoJogador(jogadorId));
	}

	/** Rumor secreto principal do jogador, se houver. */
	public synchronized Optional<Rumor> rumorDe(String jogadorId) {
		validarJogador(jogadorId);
		return Optional.ofNullable(rumorSecretoPrincipal(jogadorId));
	}

	/** Rumores secretos do jogador (visíveis apenas para ele). */
	public synchronized List<Rumor> rumoresSecretosDe(String jogadorId) {
		validarJogador(jogadorId);
		return rumoresSecretos(jogadorId);
	}

	/** Cartas de glória descartadas que o jogador pode recolher. */
	public synchronized List<Carta> cartasGloriaDescartadasParaRecolher(String jogadorId) {
		validarJogador(jogadorId);
		return estadoRumores.cartasGloriaParaRecolher(jogadorId);
	}

	/** Rumores visíveis (efeitos ativos) do jogador. */
	public synchronized List<Rumor> rumoresVisiveisDe(String jogadorId) {
		validarJogador(jogadorId);
		return estadoRumores.rumoresVisiveis(jogadorId);
	}

	/** Especialistas contratados pelo jogador. */
	public synchronized List<Especialista> especialistasDe(String jogadorId) {
		validarJogador(jogadorId);
		return estadoRumores.especialistas(jogadorId);
	}

	/** Cópia imutável de todos os registros de glória pública da partida. */
	public synchronized List<RegistroGloria> registrosGloria() {
		return List.copyOf(registrosGloria);
	}

	/** Registros de glória pública do jogador informado. */
	public synchronized List<RegistroGloria> registrosGloriaDe(String jogadorId) {
		validarJogador(jogadorId);
		return registrosGloria.stream().filter(registro -> registro.jogadorId().equals(jogadorId)).toList();
	}

	/** Movimentos de ouro enterrado registrados (ordem cronológica). */
	public synchronized List<RegistroOuroEnterrado> registrosOuroEnterrado() {
		return List.copyOf(registrosOuroEnterrado);
	}

	/** Movimentos de ouro enterrado do jogador informado. */
	public synchronized List<RegistroOuroEnterrado> registrosOuroEnterradoDe(String jogadorId) {
		validarJogador(jogadorId);
		return registrosOuroEnterrado.stream()
				.filter(registro -> registro.jogadorId().equals(jogadorId)).toList();
	}

	private void registrarMovimentoOuroEnterrado(String jogadorId, String tipo, int delta, int totalAcumulado) {
		if (delta == 0) {
			return;
		}
		registrosOuroEnterrado.add(new RegistroOuroEnterrado(
				rodadaAtual == null ? 0 : rodadaAtual.numero(), jogadorId, tipo, delta, totalAcumulado));
	}

	/** Define o contexto de uso corrente (fora de combate, navegação, tripulação). */
	public synchronized void definirContextoUso(ContextoUso contexto) {
		this.contextoUso = Objects.requireNonNull(contexto, "contexto de uso é obrigatório");
		versao++;
	}

	public synchronized ContextoUso contextoUso() {
		return contextoUso;
	}

	/** Danos atuais no local de impacto da embarcação do jogador. */
	public synchronized int dano(String jogadorId, LocalImpacto local) {
		validarJogador(jogadorId);
		return danoDe(jogadorId, Objects.requireNonNull(local, "local é obrigatório"));
	}

	/** Ação de porto em andamento (fluxo de atividades no porto), ou {@code null}. */
	public synchronized AcaoPorto acaoPortoAtual() {
		return acaoPortoAtual;
	}

	/**
	 * Ponte mínima para o adapter da camada de efeitos acessar operações e estado
	 * privados de Partida.
	 */
	public synchronized AcessoEfeitos acessoEfeitos() {
		return new AcessoEfeitos(this);
	}

	private static final class PortaModoTestePartida implements PortaModoTeste {

		private final Partida partida;

		private PortaModoTestePartida(Partida partida) {
			this.partida = partida;
		}

		@Override
		public RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem) {
			return partida.registrarRejeicao(jogadorId, sequencia, codigo, mensagem);
		}

		@Override
		public String anfitriaoId() {
			return partida.jogadores.get(0);
		}

		@Override
		public void validarJogador(String jogadorId) {
			partida.validarJogador(jogadorId);
		}

		@Override
		public boolean partidaEmAndamento() {
			return partida.preparacao != null && partida.preparacao.revelada();
		}

		@Override
		public boolean selecaoManualCapitaes() {
			return partida.preparacao != null
					&& partida.preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA;
		}

		@Override
		public List<Carta> cartasEventoDisponiveis() {
			return partida.preparacao.cartasEventoDisponiveis();
		}

		@Override
		public boolean rebaralharEventosAoEsgotar() {
			return partida.rebaralharEventosAoEsgotar;
		}

		@Override
		public void recomporEventosDescartados() {
			if (partida.preparacao != null) {
				partida.preparacao.embaralharDescarteEvento();
			}
		}

		@Override
		public void definirSelecaoEventoPendente(List<Carta> cartas) {
			partida.selecaoEventoPendente = cartas;
		}

		@Override
		public List<Carta> selecaoEventoPendente() {
			return List.copyOf(partida.selecaoEventoPendente);
		}

		@Override
		public boolean rodadaAguardandoEvento() {
			return partida.rodadaAtual != null && partida.rodadaAtual.evento() == null;
		}

		@Override
		public Optional<Carta> retirarCartaEvento(String cartaId) {
			return partida.preparacao == null ? Optional.empty()
					: partida.preparacao.retirarCarta(TipoCarta.EVENTO, cartaId);
		}

		@Override
		public void iniciarEventoDaRodada(Carta carta) {
			partida.iniciarEventoDaRodada(partida.rodadaAtual, carta);
		}

		@Override
		public void finalizarPorEncerramentoImediato(String motivo) {
			partida.finalizarPorEncerramentoImediato(motivo);
		}

		@Override
		public int ouroDe(String jogadorId) {
			return partida.ouroDe(jogadorId);
		}

		@Override
		public void definirOuro(String jogadorId, int ouro) {
			partida.definirOuro(jogadorId, ouro);
		}

		@Override
		public List<Carga> cargaDe(String jogadorId) {
			return partida.cargaDe(jogadorId);
		}

		@Override
		public int capacidadeDeCarga(String jogadorId) {
			return partida.capacidadeDeCarga(jogadorId);
		}

		@Override
		public Optional<Carta> retirarCartaCargaDisponivel(String cartaId) {
			return partida.preparacao == null ? Optional.empty()
					: partida.preparacao.retirarCartaCargaDisponivel(cartaId);
		}

		@Override
		public void adicionarCarga(String jogadorId, Carga carga) {
			partida.adicionarCarga(jogadorId, carga);
		}

		@Override
		public String mercadoriaDaCargaId(String cartaId) {
			return partida.mercadoriaDaCargaId(cartaId);
		}

		@Override
		public Optional<Carta> cartaDoCatalogo(TipoCarta tipo, String cartaId) {
			return partida.cartaDoCatalogo(tipo, cartaId);
		}

		@Override
		public List<Carta> cartasGloria(String jogadorId) {
			return partida.preparacao == null ? List.of() : partida.preparacao.cartasGloria(jogadorId);
		}

		@Override
		public List<Rumor> rumoresSecretos(String jogadorId) {
			return partida.rumoresSecretos(jogadorId);
		}

		@Override
		public String adicionarCartaMissaoTeste(String jogadorId, Carta carta) {
			return partida.adicionarCartaMissaoTeste(jogadorId, carta);
		}

		@Override
		public String adicionarCartaGloriaTeste(String jogadorId, Carta carta) {
			return partida.adicionarCartaGloriaTeste(jogadorId, carta);
		}

		@Override
		public String adicionarCartaRumorTeste(String jogadorId, Carta carta) {
			return partida.adicionarCartaRumorTeste(jogadorId, carta);
		}

		@Override
		public void registrarEvento(long sequencia, String jogadorId, String acao, String detalhe) {
			partida.eventos.add(new Evento(sequencia, jogadorId, acao, detalhe));
		}

		@Override
		public void registrarMensagemPrivada(String jogadorId, String detalhe) {
			partida.registrarMensagemPrivada(jogadorId, detalhe);
		}

		@Override
		public void registrarResultado(String jogadorId, long sequencia, ObjetoJson resultado) {
			partida.diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		}

		@Override
		public void incrementarVersao() {
			partida.versao++;
		}

		@Override
		public int rodadaNumero() {
			return partida.rodadaAtual == null ? 0 : partida.rodadaAtual.numero();
		}

		@Override
		public String jogadorAtivo() {
			return partida.turnoAtual == null ? "" : partida.turnoAtual.jogadorId();
		}

		@Override
		public int acoesRestantes() {
			return partida.turnoAtual == null ? 0 : partida.turnoAtual.acoesRestantes();
		}
	}

	private static final class PortaCombateNaval implements AmbienteCombateNaval {

		private final Partida partida;

		private PortaCombateNaval(Partida partida) {
			this.partida = partida;
		}

		@Override
		public boolean ehJogador(String participanteId) {
			return partida.jogadores.contains(participanteId);
		}

		@Override
		public boolean localDestruido(String participanteId, LocalImpacto local) {
			return partida.localDestruidoParticipante(participanteId, local);
		}

		@Override
		public int aplicarDano(String participanteId, LocalImpacto local) {
			return partida.aplicarUmPontoDanoParticipante(participanteId, local);
		}

		@Override
		public boolean alvoEhPirata(String participanteId) {
			return partida.alvoEhPirata(participanteId);
		}

		@Override
		public int tripulacaoAtualParticipante(String participanteId) {
			return partida.tripulacaoAtualParticipante(participanteId);
		}

		@Override
		public Combate.CombatenteNaval estadoNaval(String participanteId) {
			return partida.estadoNaval(participanteId);
		}

		@Override
		public List<String> armasDe(String jogadorId) {
			return partida.armasDe(jogadorId);
		}

		@Override
		public Optional<ArmasEspeciais.Tipo> tipoArmaEspecial(String armaId) {
			return partida.tipoArmaEspecial(armaId);
		}

		@Override
		public boolean possuiPuas(String jogadorId) {
			return partida.possuiPuas(jogadorId);
		}

		@Override
		public Dado dado() {
			return partida.dado;
		}

		@Override
		public String proximoTesteId() {
			return "T" + (partida.proximoTesteId++);
		}

		@Override
		public void registrarTestePericia(TestePericia teste) {
			partida.testesPericia.add(teste);
		}

		@Override
		public List<String> cartasGloriaRerrolarNavegacao(String jogadorId) {
			return partida.cartasGloriaRerrolarNavegacao(jogadorId, ContextoUso.COMBATE_NAVAL);
		}

		@Override
		public List<String> cartasGloriaAjustarSucessosNavegacao(String jogadorId) {
			return partida.cartasGloriaAjustarSucessosNavegacao(jogadorId);
		}

		@Override
		public boolean podeRerrolarNavegacaoEspecialista(String jogadorId) {
			return partida.podeRerrolarNavegacaoEspecialistaCombate(jogadorId);
		}

		@Override
		public boolean podeMitigarImpactoEspecialista(String alvoId, LocalImpacto local) {
			return !partida.estadoCombateNaval.especialistasImpactoUsados().contains(alvoId)
					&& partida.mitigacaoImpactoEspecialistaDe(alvoId, local, ContextoUso.COMBATE_NAVAL)
							.isPresent();
		}

		@Override
		public boolean podeRepetirLocalImpactoEspecialista(String origemId, boolean origemPuas) {
			return partida.repeticaoLocalImpactoEspecialistaDe(origemId, origemPuas).isPresent();
		}

		@Override
		public boolean cartaGloriaExigeAtirar(String jogadorId, String cartaId) {
			return partida.preparacao.cartasGloria(jogadorId).stream()
					.filter(item -> item.id().equals(cartaId))
					.map(Gloria::new)
					.anyMatch(gloria -> RegistroEfeitos.PADRAO.gloria()
							.obter(gloria.efeitoCodigo(), EfeitoCombate.class)
							.map(EfeitoCombate::exigeAcaoAtirar)
							.orElse(false));
		}

		@Override
		public boolean cartaGloriaPodeRepetirTesteDoOponente(String jogadorId, String cartaId,
				String alvoId) {
			if (partida.preparacao == null || alvoId == null) {
				return false;
			}
			return partida.preparacao.cartasGloria(jogadorId).stream()
					.filter(item -> item.id().equals(cartaId))
					.map(Gloria::new)
					.anyMatch(gloria -> {
						Optional<EfeitoCombate> capacidade = RegistroEfeitos.PADRAO.gloria()
								.obter(gloria.efeitoCodigo(), EfeitoCombate.class);
						if (capacidade.isEmpty()) {
							return false;
						}
						boolean permite = capacidade.get().exigeAcaoAtirar()
								? capacidade.get().permiteForcarOponente()
								: true;
						return permite && !partida.jogadorImuneAEfeito(alvoId, gloria.efeitoCodigo());
					});
		}

		@Override
		public void iniciarCombateTripulacaoPorAbordagem(String abordadorId, String alvoId) {
			partida.iniciarCombateTripulacaoPorAbordagem(abordadorId, alvoId);
		}

		@Override
		public List<RecargaPendente> aplicarCanhoesGiratoriosAbordagem(String abordadorId, String alvoId) {
			return partida.aplicarCanhoesGiratoriosAbordagem(abordadorId, alvoId);
		}

		@Override
		public boolean tripulacaoCombatePendente() {
			return partida.fluxoTripulacao != null
					&& partida.fluxoTripulacao.tipo() == FluxoTripulacao.Tipo.ABORDAGEM;
		}

		@Override
		public boolean cascoReforcadoAtivo(String participanteId) {
			return partida.cascoReforcadoAtivo(participanteId);
		}

		@Override
		public boolean existeReacaoImpactoPuas(String alvoId, LocalImpacto local) {
			return partida.existeReacaoImpactoPuas(alvoId, local);
		}

		@Override
		public Optional<HabilidadeCapitao> habilidadeProvisoria(String jogadorId, String codigo) {
			return partida.habilidadeProvisoria(jogadorId, codigo);
		}

		@Override
		public Optional<HabilidadeCapitao> habilidadeMudarLocalImpacto(String jogadorId) {
			return partida.habilidadeMudarLocalImpacto(jogadorId);
		}

		@Override
		public Optional<HabilidadeCapitao> habilidadeEvitarImpactoCanhaoPirata(String jogadorId,
				String oponenteId) {
			return partida.habilidadeEvitarImpactoCanhaoPirata(jogadorId, oponenteId);
		}

		@Override
		public int usosHabilidadeCombate(String jogadorId, HabilidadeCapitao habilidade) {
			return partida.usosHabilidadeCombate(jogadorId, habilidade);
		}

		@Override
		public void registrarEventoCombate(String atorId, String acao, String detalhe) {
			partida.registrarEventoCombate(atorId, acao, detalhe);
		}

		@Override
		public void registrarImpactoResolvido(ImpactoPendente impacto, LocalImpacto localFinal,
				boolean redirecionadoCasco, boolean anulado, boolean absorvido) {
			boolean refletido = impacto.refletidoAoAtacante;
			String origem = refletido ? impacto.alvoId : impacto.origemId;
			String alvo = refletido ? impacto.origemId : impacto.alvoId;
			LocalizacaoDano.RolagemLocal efetiva = impacto.rolagemEfetiva();
			partida.estadoCombateNaval.impactosCombateAtual().add(new ImpactoCombate(impacto.ordem,
					origem, alvo, efetiva.face(), efetiva.local(),
					localFinal, efetiva.escolhaDoAlvo(), redirecionadoCasco, anulado, absorvido,
					impacto.armaEspecial,
					impacto.localAlteradoPorHabilidade
							? HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA
							: null,
					refletido));
		}
	}

	private static final class PortaCombateTripulacao implements AmbienteCombateTripulacao {

		private final Partida partida;

		private PortaCombateTripulacao(Partida partida) {
			this.partida = partida;
		}

		@Override
		public int tripulacaoAtual(String participanteId) {
			return partida.tripulacaoAtualParticipante(participanteId);
		}

		@Override
		public int lideranca(String participanteId) {
			return partida.liderancaParticipante(participanteId);
		}

		@Override
		public List<TestePericia.Modificador> modificadoresLideranca(String participanteId) {
			return partida.modificadoresLideranca(participanteId);
		}

		@Override
		public String proximoTesteId() {
			return "T" + (partida.proximoTesteId++);
		}

		@Override
		public Dado dado() {
			return partida.dado;
		}

		@Override
		public void registrarTestePericia(TestePericia teste) {
			partida.testesPericia.add(teste);
		}

		@Override
		public void registrarEventoCombate(String atorId, String acao, String detalhe) {
			partida.registrarEventoCombate(atorId, acao, detalhe);
		}

		@Override
		public void aplicarTripulacaoAoParticipante(String participanteId, int tripulacaoFinal) {
			partida.aplicarTripulacaoAoParticipante(participanteId, tripulacaoFinal);
		}

		@Override
		public boolean ehJogador(String participanteId) {
			return partida.jogadores.contains(participanteId);
		}

		@Override
		public List<String> cartasGloriaRerrolarLideranca(String jogadorId) {
			return partida.cartasGloriaRerrolarNavegacao(jogadorId, ContextoUso.COMBATE_TRIPULACAO);
		}

		@Override
		public boolean podeRerrolarLiderancaEspecialista(String participanteId) {
			return partida.possuiEspecialistaRerrolarLideranca(participanteId);
		}

		@Override
		public boolean consumirMitigacaoImpactoTripulacao(String participanteId) {
			return partida.consumirMitigacaoImpactoTripulacao(participanteId);
		}

		@Override
		public Optional<PassoCombate.PedidoDecisaoInterrupcaoMissao> pausaAposRodada(
				Tripulacao tripulacao) {
			return partida.pausaAposRodadaTripulacao(tripulacao);
		}
	}

	private static final class ContextoHabilidadeCapitaoPartida implements ContextoHabilidadeCapitao {

		private final Partida partida;

		private ContextoHabilidadeCapitaoPartida(Partida partida) {
			this.partida = partida;
		}

		@Override
		public Optional<Porto> porto(String portoId) {
			return partida.tabuleiro == null ? Optional.empty()
					: Optional.ofNullable(partida.tabuleiro.porto(portoId));
		}

		@Override
		public Optional<String> portoIdPorNome(String nome) {
			if (partida.preparacao == null || partida.preparacao.catalogo() == null
					|| partida.preparacao.catalogo().mapa() == null
					|| !partida.preparacao.catalogo().mapa().conferido()) {
				return Optional.empty();
			}
			return partida.preparacao.catalogo().mapa().portoIdPorNome(nome);
		}

		@Override
		public boolean alvoEhPirata(String alvoId) {
			return partida.alvoEhPirata(alvoId);
		}

		@Override
		public int recompensaDe(String jogadorId, Nacao nacao) {
			return partida.recompensaDe(jogadorId, nacao);
		}

		@Override
		public List<String> armasDe(String jogadorId) {
			return partida.armasDe(jogadorId);
		}

		@Override
		public void definirArmas(String jogadorId, List<String> armas) {
			partida.definirArmas(jogadorId, armas);
		}

		@Override
		public void registrarMensagemPrivada(String jogadorId, String detalhe) {
			partida.registrarMensagemPrivada(jogadorId, detalhe);
		}
	}

	private static final class ContextoEspecialistaPartida implements ContextoEspecialista {

		private final Partida partida;

		private ContextoEspecialistaPartida(Partida partida) {
			this.partida = partida;
		}

		@Override
		public int dano(String jogadorId, LocalImpacto local) {
			return partida.danoDe(jogadorId, local);
		}

		@Override
		public void aplicarDano(String jogadorId, LocalImpacto local, int delta) {
			partida.aplicarDano(jogadorId, local, delta);
		}

		@Override
		public int tripulacaoAtual(String jogadorId) {
			return partida.tripulacaoAtualDe(jogadorId);
		}

		@Override
		public int tripulacaoMaxima(String jogadorId) {
			Navio navio = partida.navioDoJogador(jogadorId);
			return navio == null ? 0 : navio.tripulacao();
		}

		@Override
		public int recuperarTripulacao(String jogadorId, int quantidade) {
			return partida.recuperarTripulacaoJogador(jogadorId, quantidade);
		}

		@Override
		public TestePericia executarTesteLideranca(String jogadorId, String contexto) {
			return partida.executarTestePericiaCriterio(jogadorId, Pericia.LIDERANCA, contexto,
					TestePericia.Criterio.QUANTIDADE_SUCESSOS);
		}

		@Override
		public void registrarEventoPublico(String jogadorId, String tipo, String detalhe) {
			partida.registrarEventoPublico(jogadorId, tipo, detalhe);
		}

		@Override
		public void registrarMensagemPrivada(String jogadorId, String detalhe) {
			partida.registrarMensagemPrivada(jogadorId, detalhe);
		}

		@Override
		public void incrementarVersao() {
			partida.versao++;
		}
	}

	private static final class ContextoNpcPartida implements ContextoNpc {

		private final Partida partida;

		private ContextoNpcPartida(Partida partida) {
			this.partida = partida;
		}

		@Override
		public boolean temTabuleiro() {
			return partida.tabuleiro != null;
		}

		@Override
		public int recompensa(String jogadorId, Nacao nacao) {
			return partida.recompensaDe(jogadorId, nacao);
		}

		@Override
		public int recompensasDeOutrasNacoes(String jogadorId, Nacao nacaoIgnorada) {
			return partida.recompensasDeOutrasNacoes(jogadorId, nacaoIgnorada);
		}

		@Override
		public boolean capitaoEmGuerraCom(String jogadorId, Nacao nacaoNpc) {
			return partida.capitaoEmGuerraCom(jogadorId, nacaoNpc);
		}

		@Override
		public boolean jogadorEhPirata(String jogadorId) {
			return partida.ehPirata(jogadorId);
		}

		@Override
		public int prioridadeEncontroPirata(String jogadorId) {
			return partida.prioridadeEncontroPirataMissao(jogadorId);
		}

		@Override
		public boolean npcNavalIgnoraJogador(String jogadorId, Nacao nacaoNpc) {
			return partida.npcNavalIgnoraJogadorPelaMissao(jogadorId, nacaoNpc);
		}

		@Override
		public boolean jogadorTratadoComoPirataPelaMissao(String jogadorId, Nacao nacaoNpc) {
			return partida.jogadorTratadoComoPirataPelaMissao(jogadorId, nacaoNpc);
		}

		@Override
		public boolean jogadorNaZona(String jogadorId, String zonaId) {
			return partida.jogadorNaZona(jogadorId, zonaId);
		}

		@Override
		public boolean zonaOficial(String zonaId) {
			return partida.zonaOficial(zonaId);
		}

		@Override
		public String zonaDoJogador(String jogadorId) {
			return partida.zonaDoJogador(jogadorId);
		}

		@Override
		public Nacao nacionalidadeDoCapitao(String jogadorId) {
			Capitao capitao = partida.preparacao == null ? null : partida.preparacao.capitao(jogadorId);
			return capitao == null ? null : capitao.nacionalidade();
		}

		@Override
		public int ouroDe(String jogadorId) {
			return partida.ouroDe(jogadorId);
		}

		@Override
		public int tamanhoCarga(String jogadorId) {
			return partida.cargaDe(jogadorId).size();
		}

		@Override
		public List<Npc> npcsAtivos() {
			return partida.estadoNpcs.todos();
		}

		@Override
		public boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo) {
			return partida.possuiEfeitoRumorVisivel(jogadorId, codigo);
		}

		@Override
		public boolean consumirRumorVisivel(String jogadorId, String codigo) {
			return partida.consumirRumorVisivel(jogadorId, codigo);
		}

		@Override
		public int definirRecompensaRumor(String jogadorId, Nacao nacao, int nivel) {
			return partida.definirRecompensaRumor(jogadorId, nacao, nivel);
		}

		@Override
		public void registrarEventoPublico(String jogadorId, String tipo, String detalhe) {
			partida.registrarEventoPublico(jogadorId, tipo, detalhe);
		}

		@Override
		public boolean nacaoEmGuerra(Nacao nacao) {
			return partida.nacaoEmGuerra(nacao);
		}

		@Override
		public void registrarRecompensaPorDerrotaNaval(String vencedorId, Nacao nacao) {
			partida.registrarRecompensaPorDerrotaNaval(vencedorId, nacao);
		}

		@Override
		public void concederPremioDerrotaNpcPirata(String vencedorId, TipoNavio tipo) {
			partida.concederPremioDerrotaNpcPirata(vencedorId, tipo);
		}

		@Override
		public boolean localDestruido(String npcId, LocalImpacto local) {
			return partida.localDestruidoParticipante(npcId, local);
		}

		@Override
		public boolean temPreparacao() {
			return partida.preparacao != null;
		}

		@Override
		public Optional<Carta> comprarCartaCarga() {
			return partida.preparacao == null ? Optional.empty() : partida.preparacao.comprarCartaCarga();
		}

		@Override
		public void descartarCartaCarga(Carta carta) {
			if (partida.preparacao != null) {
				partida.preparacao.descartarCartaCarga(carta);
			}
		}

		@Override
		public int proximoInt(int limite) {
			return partida.aleatoriedade().proximoInt(limite);
		}

		@Override
		public String mercadoriaDaCargaId(String cartaId) {
			return partida.mercadoriaDaCargaId(cartaId);
		}
	}

	/**
	 * Ponte de leitura/escrita mínima exposta à camada de efeitos (adaptador de
	 * {@code dominio.efeito}): permite consultar e alterar ouro, carga, rumores,
	 * missões, tabuleiro e executar testes sem expor a instância de {@link Partida}
	 * nem seus fluxos de comando. As implementações de efeito usam esta fachada
	 * em vez de recursos de aplicação/apresentação.
	 */
	public static final class AcessoEfeitos {

		private final Partida partida;

		private AcessoEfeitos(Partida partida) {
			this.partida = partida;
		}

		public int ouroDe(String jogadorId) {
			return partida.ouroDe(jogadorId);
		}

		public void definirOuro(String jogadorId, int ouro) {
			partida.definirOuro(jogadorId, ouro);
		}

		public int recompensaDe(String jogadorId, Nacao nacao) {
			return partida.recompensaDe(jogadorId, nacao);
		}

		public int definirRecompensa(String jogadorId, Nacao nacao, int nivel) {
			return partida.definirRecompensaRumor(jogadorId, nacao, nivel);
		}

		public TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto) {
			return partida.executarTestePericia(jogadorId, pericia, contexto);
		}

		public Optional<Carta> comprarCarta(TipoCarta tipo) {
			return partida.preparacao == null ? Optional.empty() : partida.preparacao.comprarCarta(tipo);
		}

		public void descartarCartaRumor(Carta carta) {
			if (partida.preparacao != null) {
				partida.preparacao.descartarCartaRumor(carta);
			}
		}

		public int concederCargasDoBaralho(String jogadorId, int quantidade) {
			return partida.concederCargasDoBaralho(jogadorId, quantidade);
		}

		public List<Carga> cargaDe(String jogadorId) {
			return partida.cargaDe(jogadorId);
		}

		public void definirCarga(String jogadorId, List<Carga> cargas) {
			partida.definirCarga(jogadorId, cargas);
		}

		public void descartarCartaCarga(Carta carta) {
			if (partida.preparacao != null) {
				partida.preparacao.descartarCartaCarga(carta);
			}
		}

		public void descartarCartaCarga(String cargaId) {
			if (partida.preparacao != null) {
				partida.descartarCartaCargaSeCatalogo(cargaId);
			}
		}

		public List<Rumor> rumoresSecretos(String jogadorId) {
			return partida.rumoresSecretos(jogadorId);
		}

		public void adicionarRumorSecreto(String jogadorId, Rumor rumor) {
			partida.adicionarRumorSecreto(jogadorId, rumor);
		}

		public boolean removerRumorSecreto(String jogadorId, String rumorId) {
			return partida.removerRumorSecreto(jogadorId, rumorId);
		}

		public int limiteRumores(String jogadorId) {
			return partida.limiteRumores(jogadorId);
		}

		public void adicionarRumorVisivel(String jogadorId, Rumor rumor) {
			partida.estadoRumores.adicionarRumorVisivel(jogadorId, rumor);
		}

		public boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo) {
			return partida.possuiEfeitoRumorVisivel(jogadorId, codigo);
		}

		public Rumor rumorVisivelPorEfeito(String jogadorId, String codigo) {
			return partida.rumorVisivelPorEfeito(jogadorId, codigo);
		}

		public boolean consumirRumorVisivel(String jogadorId, String codigo) {
			return partida.consumirRumorVisivel(jogadorId, codigo);
		}

		public boolean portoEhDoEfeitoVisivel(String jogadorId, String codigo, String portoId) {
			return partida.portoEhDoEfeitoVisivel(jogadorId, codigo, portoId);
		}

		public void registrarEfeitoRumorTurno(String jogadorId, Rumor rumor) {
			partida.registrarEfeitoRumorTurno(jogadorId, rumor);
		}

		public Rumor efeitoRumorAtivo(String jogadorId, String codigo) {
			EfeitoRumorAtivo ativo = partida.efeitoRumorAtivo(jogadorId, codigo);
			return ativo == null ? null : ativo.rumor();
		}

		public Rumor efeitoRumorTurnoNoPorto(String jogadorId, String codigo, String portoId) {
			return partida.efeitoRumorTurnoNoPorto(jogadorId, codigo, portoId);
		}

		public void solicitarEscolhaRumor(String jogadorId, Rumor rumor, String descricao, List<String> opcoes,
				DadosEscolhaRumor dados) {
			partida.solicitarEscolhaRumor(jogadorId, rumor, descricao, opcoes, dados);
		}

		public void atualizarDestinoCartaRumor(String jogadorId, boolean cartaMantida, boolean cartaDescartada) {
			partida.atualizarDestinoCartaRumor(jogadorId, cartaMantida, cartaDescartada);
		}

		public String proximoIdDecisao(String prefixo) {
			return prefixo + (partida.proximoIdDecisao++);
		}

		public int danoDe(String jogadorId, LocalImpacto local) {
			return partida.danoDe(jogadorId, local);
		}

		public void definirDano(String jogadorId, LocalImpacto local, int pontos) {
			partida.definirDano(jogadorId, local, pontos);
		}

		public int valorInicialNavio(TipoNavio tipo, LocalImpacto local) {
			Navio navio = partida.preparacao == null
					? NaviosIniciais.criarDoTipo("NAVIO", tipo)
					: NaviosIniciais.criarDoTipo("NAVIO", tipo, partida.preparacao.catalogo());
			return navio.valorInicial(local);
		}

		public String reivindicarNavio(String jogadorId, TipoNavio tipo, Map<LocalImpacto, Integer> danos) {
			return partida.reivindicarNavio(jogadorId, tipo, danos);
		}

		public String portoDoLocal(String local) {
			return partida.portoDoLocal(local);
		}

		public String zonaDoPorto(String portoId) {
			return partida.zonaDoPorto(portoId);
		}

		public void moverNpc(Npc npc, String zonaId) {
			npc.moverPara(zonaId);
		}

		public void incrementarVersao() {
			partida.versao++;
		}

		public String nomeZona(String zonaId) {
			return partida.nomeZona(zonaId);
		}

		public void agendarNpcMissao(String jogadorId, String missaoId, String npcId) {
			partida.efeitosPersistentes.agendarNpcMissao(jogadorId, missaoId, npcId);
		}

		public Optional<EfeitosPersistentes.NpcMissao> npcMissaoDe(String jogadorId) {
			return partida.efeitosPersistentes.npcMissaoDe(jogadorId);
		}

		public void marcarNpcMissaoColocada(String jogadorId, String missaoId, String zonaId, String npcId) {
			partida.efeitosPersistentes.marcarNpcMissaoColocada(jogadorId, missaoId, zonaId, npcId);
		}

		public Optional<EfeitosPersistentes.NpcMissao> removerNpcMissao(String jogadorId) {
			return partida.efeitosPersistentes.removerNpcMissao(jogadorId);
		}

		public Set<String> zonasTestadasMissao(String jogadorId, String missaoId) {
			return partida.efeitosPersistentes.zonasTestadasMissao(jogadorId, missaoId);
		}

		public boolean registrarZonaTestadaMissao(String jogadorId, String missaoId, String zonaId) {
			return partida.efeitosPersistentes.registrarZonaTestadaMissao(jogadorId, missaoId, zonaId);
		}

		public void limparZonasTestadasMissao(String jogadorId, String missaoId) {
			partida.efeitosPersistentes.limparZonasTestadasMissao(jogadorId, missaoId);
		}

		public int saldoDisponivelNoPorto(String jogadorId) {
			return partida.saldoDisponivelNoPorto(jogadorId);
		}

		public int debitarOuroNoPorto(String jogadorId, int custo) {
			return partida.debitarOuroNoPorto(jogadorId, custo);
		}

		public TestePericia forcarSucessoUltimoTeste(TestePericia original) {
			return partida.forcarSucessoUltimoTeste(original);
		}

		public int proximoInt(int limite) {
			return partida.aleatoriedade().proximoInt(limite);
		}

		public Rolagem rolarDados(int quantidade) {
			return partida.dado.rolar(quantidade);
		}

		public boolean possuiPreparacao() {
			return partida.preparacao != null;
		}

		public List<Carta> cartasGloria(String jogadorId) {
			return partida.preparacao == null ? List.of() : partida.preparacao.cartasGloria(jogadorId);
		}

		public void adicionarCartaGloria(String jogadorId, Carta carta) {
			if (partida.preparacao != null) {
				partida.preparacao.adicionarCartaGloria(jogadorId, carta);
				partida.oferecerGloriaPosBatalha(jogadorId, EfeitoPosBatalha.Momento.AO_RECEBER_CARTA, carta);
			}
		}

		public Optional<Carta> removerCartaGloria(String jogadorId, String cartaId) {
			return partida.preparacao == null ? Optional.empty()
					: partida.preparacao.removerCartaGloria(jogadorId, cartaId);
		}

		public void descartarCartaGloria(String donoId, Carta carta) {
			partida.descartarCartaGloria(donoId, carta);
		}

		public int limiteMaoGloria(String jogadorId) {
			return partida.limiteMaoGloria(jogadorId);
		}

		public int embaralharDescarteGloria() {
			return partida.preparacao == null ? 0 : partida.preparacao.embaralharDescarteGloria();
		}

		public Carta cartaCargaPorId(String cargaId) {
			return partida.cartaCargaPorId(cargaId);
		}

		public Carga descartarCargaAleatoria(String jogadorId) {
			return partida.descartarCargaAleatoria(jogadorId);
		}

		public int repararDanosJogador(String jogadorId, int limite) {
			return partida.repararDanosJogador(jogadorId, limite);
		}

		public int tripulacaoAtualDe(String jogadorId) {
			return partida.tripulacaoAtualDe(jogadorId);
		}

		public void definirTripulacaoAtual(String jogadorId, int tripulacao) {
			partida.definirTripulacaoAtual(jogadorId, tripulacao);
		}

		public void sincronizarDanoTripulacao(String jogadorId) {
			partida.sincronizarDanoTripulacao(jogadorId);
		}

		public Rumor rumorSecretoPrincipal(String jogadorId) {
			return partida.rumorSecretoPrincipal(jogadorId);
		}

		public void definirEspecialistas(String jogadorId, List<Especialista> especialistas) {
			partida.estadoRumores.definirEspecialistas(jogadorId, especialistas);
		}

		public boolean possuiEspecialista(String jogadorId, TipoEspecialista tipo) {
			return partida.possuiEspecialista(jogadorId, tipo);
		}

		public Optional<PosicaoNavio> posicaoDe(String jogadorId) {
			return Optional.ofNullable(partida.frota.posicao(jogadorId));
		}

		public boolean turnoDe(String jogadorId) {
			return partida.turnoAtual != null && partida.turnoAtual.jogadorId().equals(jogadorId);
		}

		public boolean possuiAcoesNoTurno(String jogadorId) {
			return partida.turnoAtual != null && partida.turnoAtual.jogadorId().equals(jogadorId)
					&& partida.turnoAtual.possuiAcoes();
		}

		public void consumirAcaoNoTurno(String jogadorId) {
			if (partida.turnoAtual != null && partida.turnoAtual.jogadorId().equals(jogadorId)) {
				partida.turnoAtual.consumirAcao();
			}
		}

		public void adicionarAcoesNoTurno(String jogadorId, int quantidade) {
			if (partida.turnoAtual != null && partida.turnoAtual.jogadorId().equals(jogadorId)) {
				partida.turnoAtual.adicionarAcoes(quantidade);
			}
		}

		public void encerrarTurnoDoJogador(String jogadorId) {
			if (partida.turnoAtual != null && partida.turnoAtual.jogadorId().equals(jogadorId)) {
				partida.turnoAtual.encerrar();
			}
		}

		public int impactosCombateAtualQuantidade() {
			return partida.estadoCombateNaval.impactosCombateAtual().size();
		}

		public String oponenteCombate(String jogadorId) {
			return partida.combateNaval() == null ? null : partida.combateNaval().oponenteDe(jogadorId);
		}

		public void aplicarUmPontoDanoParticipante(String participanteId, LocalImpacto local) {
			partida.aplicarUmPontoDanoParticipante(participanteId, local);
		}

		public int cancelarImpactoPendente(String jogadorId) {
			return partida.maquinaCombateNaval.cancelarImpactoPendente(jogadorId);
		}

		public int cancelarImpactoPendenteForaTripulacao(String jogadorId) {
			return partida.maquinaCombateNaval.cancelarImpactoPendenteForaTripulacao(jogadorId);
		}

		public OptionalInt encerrarAtaqueMercante(String jogadorId) {
			if (partida.ataqueMercante == null
					|| !partida.ataqueMercante.jogadorId.equals(jogadorId)) {
				return OptionalInt.empty();
			}
			int descartadas = partida.ataqueMercante.cartas.size();
			for (Carta carta : partida.ataqueMercante.cartas) {
				partida.preparacao.descartarCartaCarga(carta);
			}
			partida.ataqueMercante.cartas.clear();
			partida.ataqueMercante = null;
			return OptionalInt.of(descartadas);
		}

		public boolean possuiTabuleiro() {
			return partida.tabuleiro != null;
		}

		public Optional<ZonaMaritima> zona(String zonaId) {
			return partida.tabuleiro == null ? Optional.empty()
					: Optional.ofNullable(partida.tabuleiro.zona(zonaId));
		}

		public Optional<Porto> porto(String portoId) {
			return partida.tabuleiro == null ? Optional.empty()
					: Optional.ofNullable(partida.tabuleiro.porto(portoId));
		}

		public Navio navioDoJogador(String jogadorId) {
			return partida.preparacao == null ? null : partida.preparacao.navio(jogadorId);
		}

		public void solicitarEscolhaGloria(String jogadorId, Gloria gloria, String descricao,
				List<String> opcoes, DadosEscolhaGloria dados, List<Integer> dadosSelecionaveis) {
			partida.solicitarEscolhaGloria(jogadorId, gloria, descricao, opcoes, dados,
					dadosSelecionaveis);
		}

		public void abrirGloriaReativa(String gatilho, String jogadorId, Gloria gloria, String descricao,
				List<String> opcoes, List<Integer> dadosSelecionaveis, DadosEscolhaGloria dados,
				AposResolver aposResolver) {
			partida.solicitarGloriaReativa(gatilho, jogadorId, gloria, descricao, opcoes,
					dadosSelecionaveis, dados, aposResolver);
		}

		public void registrarResolucaoGloria(String jogadorId, Gloria gloria, ResultadoEfeitoGloria resultado) {
			partida.registrarResolucaoGloria(jogadorId, gloria, resultado);
		}

		public void registrarUsoGloria(String jogadorId, Carta carta, String efeito, String detalhe,
				ObjetoJson extra) {
			partida.estadoRumores.registrarUsoGloria(new UsoGloria(jogadorId, carta, efeito, detalhe, extra));
		}

		public void registrarProtecaoInicioCombate(String jogadorId, String nomeCarta, String acao,
				boolean bloqueiaArmasLongoAlcance) {
			partida.estadoCombateNaval.registrarProtecaoInicioCombate(jogadorId, nomeCarta, acao,
					bloqueiaArmasLongoAlcance);
		}

		public Optional<Carta> ultimaCartaGloriaDeOutroJogador(String jogadorId) {
			return partida.estadoRumores.ultimoUsoDeOutroJogador(jogadorId)
					.map(UsoGloria::carta);
		}

		public Optional<ContextoEfeitoGloria.UsoGloriaAnterior> ultimoUsoGloriaDeOutroJogador(
				String jogadorId) {
			return partida.estadoRumores.ultimoUsoDeOutroJogador(jogadorId)
					.map(uso -> new ContextoEfeitoGloria.UsoGloriaAnterior(uso.carta(), uso.efeito()));
		}

		public ResultadoEfeitoGloria aplicarEfeitoGloria(String jogadorId, long sequencia, Gloria gloria) {
			return partida.aplicarEfeitoGloria(jogadorId, sequencia, gloria);
		}

		public void protegerSobrevivente(String jogadorId) {
			partida.efeitosPersistentes.adicionarSobreviventeProtegido(jogadorId);
		}

		public void permitirAcumularQualquerPorto(String jogadorId) {
			partida.efeitosPersistentes.permitirAcumularOuroQualquerPorto(jogadorId);
		}

		public void derrotarCapitao(String jogadorId) {
			partida.processarMorteJogador(jogadorId, null, false, false, false);
		}

		public boolean possuiGuerraAtiva() {
			return partida.estadoGuerras.possuiGuerraAtiva();
		}

		public void encerrarGuerras() {
			for (ParGuerra par : partida.estadoGuerras.paresAtivos()) {
				partida.encerrarGuerra(par.primeira(), par.segunda());
			}
		}

		public void definirNacaoPorto(String portoId, Nacao nacao) {
			if (partida.tabuleiro != null) {
				partida.tabuleiro.definirNacaoPorto(portoId, nacao);
			}
		}

		public void guardarNacaoPortoAnterior(String eventoId, Nacao nacao) {
			partida.estadoEventos.guardarNacaoPortoAnterior(eventoId, nacao);
		}

		public boolean zonaNaoConfirmadaNoTabuleiro(String zonaId) {
			return partida.tabuleiro != null && partida.tabuleiro.zona(zonaId) == null;
		}

		public int rodadaAtualNumero() {
			return partida.rodadaAtual == null ? 0 : partida.rodadaAtual.numero();
		}

		public int cartasRestantes(TipoCarta tipo) {
			return partida.preparacao == null ? 0 : partida.preparacao.cartasRestantes(tipo);
		}

		public List<Ficha> retirarFichasDemandaReserva(int quantidade) {
			return partida.preparacao == null ? List.of()
					: partida.preparacao.retirarFichasDemandaReserva(quantidade);
		}

		public void registrarDemandasPraga(String eventoId, List<Ficha> fichas) {
			partida.estadoEventos.registrarDemandasPraga(eventoId, fichas);
		}

		public boolean portaBloqueadaPorPraga(String portoId) {
			return partida.portaBloqueadaPorPraga(portoId);
		}

		public List<com.dsg.nexusmod.mermar.dominio.Evento> eventosVigentes() {
			return partida.eventosVigentes();
		}

		public List<String> ativarNpcsDoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento) {
			return partida.ativarNpcsDoEvento(evento);
		}

		public void resolverEventoDaRodada(com.dsg.nexusmod.mermar.dominio.Evento evento, List<String> ativacoes) {
			partida.resolverEventoDaRodada(evento, ativacoes);
		}

		public void registrarResolucaoIgnorada(com.dsg.nexusmod.mermar.dominio.Evento evento, String detalhe) {
			partida.estadoEventos.adicionarEventoDaRodada(evento);
			partida.estadoEventos.registrarResolucao(new ResolucaoEvento(evento.id(), evento.efeitoCodigo(),
					evento.momento(), evento.confirmado(), false, false, evento.manter(), detalhe, List.of()));
		}

		public void agendarEntradaNpc(int rodada, EntradaNpc entrada) {
			partida.estadoNpcs.agendarEntrada(rodada, entrada);
		}

		public int intensidadeTempestadeAtual() {
			return partida.intensidadeTempestadeAtual();
		}

		public boolean ignoraTempestades(String jogadorId) {
			return partida.ignoraTempestadesHabilidade(jogadorId)
					|| partida.ignoraTempestadesPorZona(jogadorId);
		}

		public void reduzirAcoesNoTurno(String jogadorId, int quantidade) {
			if (partida.turnoAtual != null && partida.turnoAtual.jogadorId().equals(jogadorId)) {
				partida.turnoAtual.reduzirAcoes(quantidade);
			}
		}

		public boolean localDestruido(String jogadorId, LocalImpacto local) {
			return partida.localDestruido(jogadorId, local);
		}

		public void aplicarUmPontoDanoTripulacao(String jogadorId) {
			partida.aplicarUmPontoDanoTripulacaoJogador(jogadorId);
		}

		public boolean emCombateOuAtaqueMercante() {
			return partida.emCombate() || partida.ataqueMercante != null;
		}

		public Optional<com.dsg.nexusmod.mermar.dominio.Evento> eventoClemenciaAtivo() {
			return Optional.ofNullable(partida.eventoClemenciaAtivo());
		}

		public boolean perdaoUsado(String eventoId, String jogadorId) {
			return partida.perdoesUsados.contains(eventoId + ":" + jogadorId);
		}

		public void registrarPerdaoUsado(String eventoId, String jogadorId) {
			partida.perdoesUsados.add(eventoId + ":" + jogadorId);
		}

		public int capacidadeDeCarga(String jogadorId) {
			return partida.capacidadeDeCarga(jogadorId);
		}

		public List<String> concederCargaMissao(String jogadorId, int quantidade) {
			return partida.concederCargaMissao(jogadorId, quantidade);
		}

		public Set<String> portosMissao(String jogadorId, String missaoId) {
			return partida.portosMissao(jogadorId, missaoId);
		}

		public void adicionarPostoMissao(String jogadorId, String missaoId, String portoId) {
			partida.adicionarPostoMissao(jogadorId, missaoId, portoId);
		}

		public void exigirAtividadeMissaoNaoUsada(String jogadorId, long sequencia) {
			partida.exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_MISSAO);
		}

		public void registrarAtividadeMissao(String jogadorId) {
			partida.acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		}

		public Nacao nacaoDe(String valor) {
			return partida.nacaoHabilidade(valor);
		}

		public int contadorMissao(String jogadorId, String missaoId) {
			return partida.contadorMissao(jogadorId, missaoId);
		}

		public int incrementarContadorMissao(String jogadorId, String missaoId) {
			return partida.incrementarContadorMissao(jogadorId, missaoId);
		}

		public int prazoMissao(String jogadorId, String missaoId) {
			return partida.prazoMissao(jogadorId, missaoId);
		}

		public void definirPrazoMissao(String jogadorId, String missaoId, int prazo) {
			partida.definirPrazoMissao(jogadorId, missaoId, prazo);
		}

		public boolean possuiBeneficioMissao(String jogadorId, String codigo) {
			return partida.possuiBeneficioMissao(jogadorId, codigo);
		}

		public void ativarBeneficioMissao(String jogadorId, String codigo) {
			partida.ativarBeneficioMissao(jogadorId, codigo);
		}

		public String origemCarga(String jogadorId, String cargaId) {
			return partida.origemCarga(jogadorId, cargaId);
		}

		public void registrarOrigemCarga(String jogadorId, String cargaId, String portoId) {
			partida.registrarOrigemCarga(jogadorId, cargaId, portoId);
		}

		public void removerOrigemCarga(String jogadorId, String cargaId) {
			partida.removerOrigemCarga(jogadorId, cargaId);
		}

		public Optional<Missao> missaoAtivaDoJogador(String jogadorId) {
			return Optional.ofNullable(partida.missaoAtivaDoJogador(jogadorId));
		}

		public Optional<Missao> missaoAtivaDoTipo(String jogadorId, TipoConclusaoMissao tipo) {
			return Optional.ofNullable(partida.missaoAtivaDoTipo(jogadorId, tipo));
		}

		public boolean falharMissao(Missao missao, String jogadorId, String motivo) {
			return partida.falharMissao(missao, jogadorId, motivo);
		}

		public boolean portoEhFrances(String portoId) {
			return partida.portoEhFrances(portoId);
		}

		public boolean alvoEhPirata(String alvoId) {
			return partida.alvoEhPirata(alvoId);
		}

		public RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem) {
			return partida.registrarRejeicao(jogadorId, sequencia, codigo, mensagem);
		}
	}

	/**
	 * Visão somente-leitura do estado da partida consumida pelas projeções da
	 * aplicação; não expõe operações mutáveis nem a instância de {@link Partida}.
	 * Cada leitura sincroniza no monitor da partida para obter um retrato coerente.
	 */
	public static final class AcessoVisao {

		private final Partida partida;

		private AcessoVisao(Partida partida) {
			this.partida = partida;
		}

		public List<String> catalogoCartasArmaEspecialDisponiveis() {
			synchronized (partida) {
				if (partida.preparacao == null) {
					return List.of();
				}
				return partida.preparacao.catalogo().cartas(TipoCarta.ARMA_ESPECIAL).stream()
						.map(Carta::id)
						.filter(id -> partida.preparacao.cartaDisponivel(TipoCarta.ARMA_ESPECIAL, id))
						.toList();
			}
		}

		/** Identificador da partida (imutável). */
		public String id() {
			return partida.id;
		}

		/** Versão corrente usada pelas projeções para detectar mudanças. */
		public long versao() {
			synchronized (partida) {
				return partida.versao;
			}
		}

		public boolean encerrada() {
			synchronized (partida) {
				return partida.encerrada;
			}
		}

		public String fasePublica() {
			synchronized (partida) {
				return partida.fasePublica();
			}
		}

		public List<String> jogadores() {
			return List.copyOf(partida.jogadores);
		}

		public int rodadaNumero() {
			synchronized (partida) {
				return partida.rodadaAtual == null ? 0 : partida.rodadaAtual.numero();
			}
		}

		public String jogadorAtivo() {
			synchronized (partida) {
				return partida.turnoAtual == null ? "" : partida.turnoAtual.jogadorId();
			}
		}

		public int acoesRestantes() {
			synchronized (partida) {
				return partida.turnoAtual == null ? 0 : partida.turnoAtual.acoesRestantes();
			}
		}

		public boolean acaoPortoUtilizada() {
			synchronized (partida) {
				return partida.turnoAtual != null && partida.turnoAtual.acaoPortoUtilizada();
			}
		}

		public String aguardandoDecisaoDe() {
			synchronized (partida) {
				DecisaoPendente decisao = partida.decisaoPendenteAtual();
				return decisao == null ? "" : decisao.jogadorId();
			}
		}

		public String motivoEncerramento() {
			synchronized (partida) {
				return partida.motivoEncerramento;
			}
		}

		public ResultadoPartida resultado() {
			synchronized (partida) {
				return partida.resultado;
			}
		}

		public List<String> ordemTurnos() {
			synchronized (partida) {
				return partida.rodadaAtual == null ? List.of() : partida.rodadaAtual.ordem();
			}
		}

		public ListaJson etapasRodadaJson() {
			synchronized (partida) {
				return partida.rodadaAtual == null ? ListaJson.empty() : partida.rodadaAtual.etapasJson();
			}
		}

		public ValorJson eventoAtualJson() {
			synchronized (partida) {
				if (partida.rodadaAtual == null) {
					return NuloJson.INSTANCE;
				}
				ObjetoJson evento = partida.rodadaAtual.eventoJson();
				return evento == null ? NuloJson.INSTANCE : evento;
			}
		}

		public ValorJson turnoJson() {
			synchronized (partida) {
				return partida.turnoAtual == null ? NuloJson.INSTANCE : partida.turnoAtual.paraJson();
			}
		}

		public List<TestePericia> testesPericia() {
			synchronized (partida) {
				return List.copyOf(partida.testesPericia);
			}
		}

		public boolean modoTeste() {
			synchronized (partida) {
				return partida.modoTeste.ativo();
			}
		}

		public List<Carta> selecaoEventoPendente() {
			synchronized (partida) {
				return List.copyOf(partida.selecaoEventoPendente);
			}
		}

		public List<String> eventosUtilizados() {
			synchronized (partida) {
				return partida.preparacao == null ? List.of()
						: List.copyOf(partida.preparacao.eventosUtilizados());
			}
		}

		public List<Evento> eventos() {
			synchronized (partida) {
				return List.copyOf(partida.eventos);
			}
		}

		public Optional<ObjetoJson> tabuleiroPublicoJson() {
			synchronized (partida) {
				return partida.tabuleiro == null ? Optional.empty()
						: Optional.of(partida.tabuleiro.visaoPublicaJson());
			}
		}

		public boolean preparacaoRevelada() {
			synchronized (partida) {
				return partida.preparacao != null && partida.preparacao.revelada();
			}
		}

		public Capitao capitaoDe(String jogadorId) {
			synchronized (partida) {
				return partida.preparacao == null ? null : partida.preparacao.capitao(jogadorId);
			}
		}

		public Navio navioDe(String jogadorId) {
			synchronized (partida) {
				return partida.preparacao == null ? null : partida.preparacao.navio(jogadorId);
			}
		}

		public PosicaoNavio posicaoNavio(String jogadorId) {
			synchronized (partida) {
				return partida.frota.posicao(jogadorId);
			}
		}

		public int gloriaPublicaDe(String jogadorId) {
			synchronized (partida) {
				return partida.tabuleiro == null ? 0
						: partida.tabuleiro.gloriaPorJogador().getOrDefault(jogadorId, 0);
			}
		}

		public List<Npc> npcsAtivos() {
			synchronized (partida) {
				return partida.estadoNpcs.todos();
			}
		}

		public boolean emCombate() {
			synchronized (partida) {
				return partida.emCombate();
			}
		}

		public Combate combateNaval() {
			synchronized (partida) {
				return partida.combateNaval();
			}
		}

		public List<EstadoCombateNaval.ProtecaoInicioCombate> protecoesInicioCombate() {
			synchronized (partida) {
				return List.copyOf(partida.estadoCombateNaval.protecoesInicioCombate().values());
			}
		}

		public int numeroCombate(Combate combate) {
			synchronized (partida) {
				return partida.combates.indexOf(combate) + 1;
			}
		}

		public EtapaCombate etapaCombateNaval() {
			synchronized (partida) {
				return partida.estadoCombateNaval.etapaCombate();
			}
		}

		public List<ImpactoCombate> impactosCombateAtual() {
			synchronized (partida) {
				return List.copyOf(partida.estadoCombateNaval.impactosCombateAtual());
			}
		}

		public int impactosPendentesCombate() {
			synchronized (partida) {
				return partida.estadoCombateNaval.impactosPendentesCombate().size();
			}
		}

		public String controladorDeNpc(String participanteId) {
			synchronized (partida) {
				return partida.estadoNpcs.controlePorChave(participanteId)
						.map(ControleNpc::controladorId).orElse(null);
			}
		}

		public String zonaDoJogador(String jogadorId) {
			synchronized (partida) {
				return partida.zonaDoJogador(jogadorId);
			}
		}

		public String nomeZona(String zonaId) {
			synchronized (partida) {
				return partida.nomeZona(zonaId);
			}
		}

		public Combate.TipoParticipante tipoParticipanteCombate(String participanteId) {
			synchronized (partida) {
				return partida.tipoParticipanteCombate(participanteId);
			}
		}

		public Optional<Npc> npcPorId(String npcId) {
			synchronized (partida) {
				return partida.npcPorId(npcId);
			}
		}

		public int danoDe(String jogadorId, LocalImpacto local) {
			synchronized (partida) {
				return partida.danoDe(jogadorId, local);
			}
		}

		public int tripulacaoAtualDe(String jogadorId) {
			synchronized (partida) {
				return partida.tripulacaoAtualDe(jogadorId);
			}
		}

		public List<Carga> cargasDe(String jogadorId) {
			synchronized (partida) {
				return List.copyOf(partida.cargaDe(jogadorId));
			}
		}

		public int capacidadeCargaDe(String jogadorId) {
			synchronized (partida) {
				return partida.capacidadeCargaDisponivel(jogadorId);
			}
		}

		public List<TipoModificacao> modificacoesDe(String jogadorId) {
			synchronized (partida) {
				return List.copyOf(partida.modificacoesDe(jogadorId));
			}
		}

		public List<String> armasEspeciaisDe(String jogadorId) {
			synchronized (partida) {
				return List.copyOf(partida.armasDe(jogadorId));
			}
		}

		public int canhoesAtuaisParticipante(String participanteId) {
			synchronized (partida) {
				return partida.canhoesAtuaisParticipante(participanteId);
			}
		}

		/** NPC que substitui o participante jogador no combate (escolta ou navio alternativo de missão). */
		public Optional<String> escoltaAtivaDe(String participanteId) {
			synchronized (partida) {
				return partida.navioAlternativoAtivoDe(participanteId);
			}
		}

		public int liderancaParticipante(String participanteId) {
			synchronized (partida) {
				return partida.liderancaParticipante(participanteId);
			}
		}

		public boolean localDestruidoParticipante(String participanteId, LocalImpacto local) {
			synchronized (partida) {
				return partida.localDestruidoParticipante(participanteId, local);
			}
		}

		public Tripulacao tripulacaoCombateAtual() {
			synchronized (partida) {
				return partida.estadoCombateTripulacao.atual();
			}
		}

		public List<ResolucaoEvento> resolucoesEvento() {
			synchronized (partida) {
				return partida.estadoEventos.resolucoes();
			}
		}

		public List<EncontroNpc> encontrosNpc() {
			synchronized (partida) {
				return partida.estadoNpcs.encontros();
			}
		}

		public List<Missao> missoes() {
			synchronized (partida) {
				return partida.missoesAtivas.todas();
			}
		}

		public Map<String, List<Rumor>> rumoresVisiveisPorJogador() {
			synchronized (partida) {
				return partida.estadoRumores.copiaRumoresVisiveisPorJogador();
			}
		}

		public Map<String, List<Especialista>> especialistasPorJogador() {
			synchronized (partida) {
				return partida.estadoRumores.copiaEspecialistasPorJogador();
			}
		}

		public List<RegistroGloria> registrosGloria() {
			synchronized (partida) {
				return List.copyOf(partida.registrosGloria);
			}
		}

		public List<RegistroOuroEnterrado> registrosOuroEnterrado() {
			synchronized (partida) {
				return List.copyOf(partida.registrosOuroEnterrado);
			}
		}

		public List<RegistroOuroEnterrado> registrosOuroEnterradoDe(String jogadorId) {
			synchronized (partida) {
				return partida.registrosOuroEnterradoDe(jogadorId);
			}
		}

		public boolean podeDeclararVitoria(String jogadorId) {
			synchronized (partida) {
				return partida.podeDeclararVitoria(jogadorId);
			}
		}

		public List<String> capitaesMortos() {
			synchronized (partida) {
				return List.copyOf(partida.capitaesMortos);
			}
		}

		public List<String> capitaesEmSucessao() {
			synchronized (partida) {
				return List.copyOf(partida.sucessoesPendentes.keySet());
			}
		}

		public List<DeclaracaoRegistrada> declaracoesVitoria() {
			synchronized (partida) {
				return List.copyOf(partida.declaracoesVitoria);
			}
		}

		public Map<Nacao, List<Nacao>> guerras() {
			synchronized (partida) {
				return partida.estadoGuerras.copiaPorNacao();
			}
		}

		public Optional<AtaqueMercanteVisao> ataqueMercante() {
			synchronized (partida) {
				AtaqueMercante ataque = partida.ataqueMercante;
				if (ataque == null) {
					return Optional.empty();
				}
				Map<LocalImpacto, Integer> cancelados = new EnumMap<>(LocalImpacto.class);
				cancelados.putAll(ataque.impactosCancelados);
				return Optional.of(new AtaqueMercanteVisao(ataque.jogadorId, ataque.zonaId,
						ataque.ficha.id(), ataque.nacionalidade, ataque.sucessosRestantes,
						ataque.falhasRestantes, cancelados, ataque.fugasCanceladas, ataque.cartas));
			}
		}

		public Optional<MitigacaoAtaqueMercanteVisao> mitigacaoAtaqueMercante() {
			synchronized (partida) {
				AtaqueMercante ataque = partida.ataqueMercante;
				if (ataque == null || ataque.mitigacaoGloria == null) {
					return Optional.empty();
				}
				MitigacaoGloria mitigacao = ataque.mitigacaoGloria;
				return Optional.of(new MitigacaoAtaqueMercanteVisao(ataque.jogadorId, mitigacao.carta().id(),
						mitigacao.carta().detalhes().nome(), mitigacao.rolagem(), mitigacao.sucessos()));
			}
		}

		public String mercadoriaDaCarga(String cartaId) {
			synchronized (partida) {
				return partida.mercadoriaDaCargaId(cartaId);
			}
		}

		public ObjetoJson estadoPrivado(String jogadorId) {
			synchronized (partida) {
				return partida.estadosPrivados.getOrDefault(jogadorId, ObjetoJson.empty()).copia();
			}
		}

		public Optional<VisaoPreparacao> visaoPreparacao(String jogadorId) {
			synchronized (partida) {
				return partida.preparacao == null ? Optional.empty()
						: Optional.of(partida.preparacao.visaoPara(jogadorId));
			}
		}

		public ResumoInicioTurno resumoTurno(String jogadorId) {
			synchronized (partida) {
				return partida.resumoTurnoPorJogador.get(jogadorId);
			}
		}

		public List<MensagemPrivada> mensagensPrivadasDe(String jogadorId) {
			synchronized (partida) {
				List<MensagemPrivada> mensagens = new ArrayList<>();
				for (MensagemPrivada mensagem : partida.mensagensPrivadas) {
					if (mensagem.destinatarioId().equals(jogadorId)) {
						mensagens.add(mensagem);
					}
				}
				return List.copyOf(mensagens);
			}
		}

		public Optional<com.dsg.nexusmod.mermar.dominio.Evento> eventoClemenciaAtivo() {
			synchronized (partida) {
				return Optional.ofNullable(partida.eventoClemenciaAtivo());
			}
		}

		public boolean perdaoUsado(String eventoId, String jogadorId) {
			synchronized (partida) {
				return partida.perdoesUsados.contains(eventoId + ":" + jogadorId);
			}
		}

		public boolean perdaoDisponivel(String eventoId, String jogadorId) {
			synchronized (partida) {
				boolean usado = partida.perdoesUsados.contains(eventoId + ":" + jogadorId);
				return !partida.encerrada && !usado && partida.turnoAtual != null
						&& partida.turnoAtual.jogadorId().equals(jogadorId)
						&& partida.decisaoEmAberto == null && !partida.emCombate()
						&& partida.ataqueMercante == null;
			}
		}

		public int custoPerdao() {
			return 5;
		}

		public boolean saldoSuficientePerdao(String jogadorId) {
			synchronized (partida) {
				return partida.saldoDisponivelNoPorto(jogadorId) >= 5;
			}
		}

		public DecisaoPendente decisaoPendente() {
			synchronized (partida) {
				return partida.decisaoPendenteAtual();
			}
		}

		public Optional<ObjetoJson> relatorioAtaqueMercante(String jogadorId) {
			synchronized (partida) {
				ObjetoJson relatorio = partida.relatoriosAtaqueMercante.get(jogadorId);
				return relatorio == null ? Optional.empty() : Optional.of(relatorio.copia());
			}
		}

		public Optional<AcaoPortoVisao> acaoPortoAtual(String jogadorId) {
			synchronized (partida) {
				AcaoPorto acao = partida.acaoPortoAtual;
				if (acao == null || !acao.jogadorId().equals(jogadorId)) {
					return Optional.empty();
				}
				return Optional.of(new AcaoPortoVisao(acao.portoId(), acao.zonaId(),
						List.copyOf(acao.atividadesUtilizadas()),
						acao.pontosReparoGratuitosUtilizados(), acao.vendasBloqueadas(),
						acao.compraEmAndamento(), partida.interpretacaoPreco,
						acao.ofertaAberta().orElse(List.of())));
			}
		}

		public ListaJson ofertaJson(List<AcaoPorto.ItemOferta> oferta) {
			return Partida.ofertaJson(oferta);
		}

		public Optional<Saque.Oportunidade> saquePendente(String jogadorId) {
			synchronized (partida) {
				return Optional.ofNullable(partida.saquesPendentes.get(jogadorId));
			}
		}

		public Optional<SucessaoVisao> sucessaoPendente(String jogadorId) {
			synchronized (partida) {
				SucessaoPendente sucessao = partida.sucessoesPendentes.get(jogadorId);
				if (sucessao == null) {
					return Optional.empty();
				}
				return Optional.of(new SucessaoVisao(sucessao.motivo, sucessao.escolhaPendente(),
						sucessao.capitao == null ? null : sucessao.capitao.id(),
						sucessao.capitao == null ? null : sucessao.capitao.portoOrigem(),
						sucessao.navioEscolhido));
			}
		}

		/** Retorno pendente de {@code SOBREVIVENTE} do jogador, se houver. */
		public Optional<RetornoPortoOrigemVisao> retornoPortoOrigem(String jogadorId) {
			synchronized (partida) {
				return partida.efeitosPersistentes.retornoPortoOrigem(jogadorId)
						.map(retorno -> new RetornoPortoOrigemVisao(retorno.jogadorId(),
								retorno.portoOrigem()));
			}
		}

		/** Navio preservado por {@code NAVIO_COM_UMA_HISTORIA} do jogador, se houver. */
		public Optional<NavioPreservadoVisao> navioPreservado(String jogadorId) {
			synchronized (partida) {
				return partida.efeitosPersistentes.navioPreservado(jogadorId)
						.map(navio -> new NavioPreservadoVisao(navio.jogadorId(), navio.cartaId(),
								partida.nomeCartaGloriaPorId(jogadorId, navio.cartaId()), navio.tipo(),
								navio.danos(), navio.posicao().zonaId(),
								partida.nomeZona(navio.posicao().zonaId()), !navio.confirmado()));
			}
		}

		public ModoCapitaes modoCapitaes() {
			synchronized (partida) {
				return partida.preparacao == null ? null : partida.preparacao.modo();
			}
		}

		public ListaJson capitaesDisponiveisSucessaoJson(String jogadorId) {
			synchronized (partida) {
				return partida.preparacao == null ? ListaJson.empty()
						: partida.preparacao.capitaesDisponiveisSucessaoJson(jogadorId);
			}
		}

		public int capitaesRestantesNoLote(String jogadorId) {
			synchronized (partida) {
				return partida.preparacao == null ? 0
						: partida.preparacao.capitaesRestantesNoLote(jogadorId);
			}
		}

		public Optional<Missao> missaoAtivaDoJogador(String jogadorId) {
			synchronized (partida) {
				return Optional.ofNullable(partida.missaoAtivaDoJogador(jogadorId));
			}
		}

		public Optional<ObjetoJson> detalhesPrivadosMissao(Missao missao, String jogadorId) {
			synchronized (partida) {
				EfeitoMissao estrategia = registroMissao(missao);
				if (estrategia == null || !estrategia.possuiDetalhesPrivadosMissao()) {
					return Optional.empty();
				}
				ObjetoJson.Builder builder = ObjetoJson.builder();
				estrategia.detalhesPrivadosMissao(new ContextoEfeitoPartida(partida), jogadorId, missao,
						builder);
				return Optional.of(builder.build());
			}
		}

		public List<Rumor> rumoresSecretos(String jogadorId) {
			synchronized (partida) {
				return partida.rumoresSecretos(jogadorId);
			}
		}

		public List<Carta> cartasGloriaDescartadas(String jogadorId) {
			synchronized (partida) {
				return partida.estadoRumores.cartasGloriaParaRecolher(jogadorId);
			}
		}

		public ResolucaoRumor resolucaoRumor(String jogadorId) {
			synchronized (partida) {
				return partida.estadoRumores.resolucaoRumor(jogadorId);
			}
		}

		public String motivoEnterrarOuroIndisponivel(String jogadorId) {
			synchronized (partida) {
				return partida.motivoEnterroOuroIndisponivel(jogadorId);
			}
		}

		public Optional<ObjetoJson> feedbackEventoPara(String jogadorId) {
			synchronized (partida) {
				FeedbackEvento feedback = partida.feedbackEventoPendente;
				if (feedback == null || !feedback.visivelPara(jogadorId) || feedback.confirmadoPor(jogadorId)) {
					return Optional.empty();
				}
				return Optional.of(feedback.paraJson(jogadorId));
			}
		}

		public ResolucaoGloria resolucaoGloria(String jogadorId) {
			synchronized (partida) {
				return partida.estadoRumores.resolucaoGloria(jogadorId);
			}
		}

		public ObjetoJson danosZeradosJson() {
			return EstadoEmbarcacao.danosZeradosJson();
		}

		public PontuacaoVisao pontuacaoVisao(String jogadorId) {
			synchronized (partida) {
				int enterrado = partida.ouroEnterrado.getOrDefault(jogadorId, 0);
				int secretos = OuroEnterrado.pontosSecretos(enterrado);
				int total = (partida.tabuleiro == null ? 0
						: partida.tabuleiro.gloriaPorJogador().getOrDefault(jogadorId, 0)) + secretos;
				return new PontuacaoVisao(enterrado, secretos, total);
			}
		}

		public record AtaqueMercanteVisao(String jogadorId, String zonaId, String fichaId, Nacao nacionalidade,
				int sucessosRestantes, int falhasRestantes, Map<LocalImpacto, Integer> impactosCancelados,
				int fugasCanceladas, List<Carta> cartas) {

			public AtaqueMercanteVisao {
				cartas = List.copyOf(cartas == null ? List.of() : cartas);
				EnumMap<LocalImpacto, Integer> copia = new EnumMap<>(LocalImpacto.class);
				if (impactosCancelados != null) {
					copia.putAll(impactosCancelados);
				}
				impactosCancelados = Collections.unmodifiableMap(copia);
			}
		}

		public record MitigacaoAtaqueMercanteVisao(String jogadorId, String cartaId, String nome,
				Rolagem rolagem, int sucessos) {

			public MitigacaoAtaqueMercanteVisao {
				Objects.requireNonNull(rolagem, "rolagem é obrigatória");
			}
		}

		public record AcaoPortoVisao(String portoId, String zonaId, List<String> atividadesUtilizadas,
				int pontosReparoGratuitosUtilizados, boolean vendasBloqueadas, boolean compraEmAndamento,
				InterpretacaoPrecoCompra interpretacaoPreco, List<AcaoPorto.ItemOferta> oferta) {

			public AcaoPortoVisao {
				atividadesUtilizadas = List.copyOf(atividadesUtilizadas == null ? List.of()
						: atividadesUtilizadas);
				oferta = List.copyOf(oferta == null ? List.of() : oferta);
			}
		}

		public record SucessaoVisao(Sucessao.Motivo motivo, boolean escolhaPendente, String capitaoId,
				String portoOrigem, TipoNavio navioEscolhido) {
		}

		public record RetornoPortoOrigemVisao(String jogadorId, String portoOrigem) {
		}

		public record NavioPreservadoVisao(String jogadorId, String cartaId, String cartaNome, TipoNavio tipo,
				Map<LocalImpacto, Integer> danos, String zonaId, String zonaNome, boolean escolhaPendente) {

			public NavioPreservadoVisao {
				cartaId = cartaId == null ? "" : cartaId.trim();
				cartaNome = cartaNome == null ? "" : cartaNome.trim();
				EnumMap<LocalImpacto, Integer> copia = new EnumMap<>(LocalImpacto.class);
				if (danos != null) {
					copia.putAll(danos);
				}
				danos = Collections.unmodifiableMap(copia);
				zonaId = zonaId == null ? "" : zonaId.trim();
				zonaNome = zonaNome == null ? "" : zonaNome.trim();
			}
		}

		public record PontuacaoVisao(int ouroEnterrado, int pontosSecretos, int pontuacaoTotal) {
		}
	}

	private void validarJogador(String jogadorId) {
		if (jogadorId == null || !jogadores.contains(jogadorId)) {
			throw ErroDominio.de(CodigoErro.JOGADOR_DESCONHECIDO,
					"Jogador não pertence à partida: " + jogadorId)
					.comContexto("jogador", jogadorId)
					.paraRegraJogoException();
		}
	}

	/**
	 * Consome a sequência de um comando recusado por regra de negócio, para
	 * que o cliente continue na sequência seguinte sem repetir a tentativa.
	 */
	private RegraJogoException registrarRejeicao(String jogadorId, long sequencia, String codigo, String mensagem) {
		registrarRejeicaoNoDiario(jogadorId, sequencia, codigo, mensagem);
		return new RegraJogoException(codigo, mensagem);
	}

	private RegraJogoException registrarRejeicao(String jogadorId, long sequencia, CodigoErro codigo,
			String mensagem) {
		return registrarRejeicao(jogadorId, sequencia, ErroDominio.de(codigo, mensagem));
	}

	private RegraJogoException registrarRejeicao(String jogadorId, long sequencia, ErroDominio erro) {
		registrarRejeicaoNoDiario(jogadorId, sequencia, erro.codigo().codigo(), erro.mensagem());
		return erro.paraRegraJogoException();
	}

	private void registrarRejeicaoNoDiario(String jogadorId, long sequencia, String codigo, String mensagem) {
		ObjetoJson rejeicao = ObjetoJson.builder()
				.put("rejeitado", true)
				.put("codigo", codigo)
				.put("mensagem", mensagem)
				.build();
		diarioComandos.registrarRejeicao(jogadorId, sequencia, rejeicao);
	}
}
