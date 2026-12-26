package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.BooleanoJson;
import com.dsg.nexusmod.mermar.dominio.json.NuloJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Estado canônico mínimo de uma partida iniciada. Valida a identidade do
 * jogador, garante ordem e aplicação única das sequências recebidas, mantém
 * decisões pendentes sem avançar automaticamente e gera a visão autorizada de
 * cada participante (pública + privada apenas do próprio jogador).
 */
public final class Partida {

	public static final String ACAO_RESOLVER_DECISAO = "RESOLVER_DECISAO";
	public static final String ACAO_CONFIRMAR_RESUMO = "CONFIRMAR_RESUMO";
	public static final String ACAO_ESCOLHER_EVENTO = "ESCOLHER_EVENTO";
	public static final String ACAO_ADICIONAR_CARTA_TESTE = "ADICIONAR_CARTA_TESTE";
	public static final String ACAO_ADICIONAR_RECURSO_TESTE = "ADICIONAR_RECURSO_TESTE";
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
	public static final String CONTEXTO_ATAQUE_MERCANTE = "ATAQUE_MERCANTE";
	public static final int LIMITE_RECOMPENSA_POR_NACAO = 5;
	public static final int VALOR_PREMIO_POR_NIVEL = 5;
	public static final int VALOR_PREMIO_NPC_ESCUNA = 5;
	public static final int VALOR_PREMIO_NPC_FRAGATA = 15;
	public static final String CONTEXTO_COMBATE_NAVAL = Combate.CONTEXTO_NAVEGACAO;
	public static final String CONTEXTO_COMBATE_TRIPULACAO = Combate.CONTEXTO_TRIPULACAO;
	public static final String OPCAO_USAR_PUAS = "USAR_PUAS";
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
	public static final String OPCAO_REIVINDICAR_NAVIO = "reivindicar-navio";
	public static final String OPCAO_CAVERNAS_DEPOSITAR = "DEPOSITAR";
	public static final String OPCAO_CAVERNAS_RECUPERAR = "RECUPERAR";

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
		private boolean lido;

		ResumoInicioTurno(String id, int rodada, int turnoDoJogador, ListaJson mesa, ListaJson outrosJogadores) {
			this.id = id;
			this.rodada = rodada;
			this.turnoDoJogador = turnoDoJogador;
			this.mesa = mesa == null ? ListaJson.empty() : mesa;
			this.outrosJogadores = outrosJogadores == null ? ListaJson.empty() : outrosJogadores;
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

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("id", id)
					.put("rodada", BigDecimal.valueOf(rodada))
					.put("turnoDoJogador", BigDecimal.valueOf(turnoDoJogador))
					.put("lido", lido)
					.put("mesa", mesa)
					.put("outrosJogadores", outrosJogadores)
					.build();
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

	public record RegistroGloria(int ordem, String jogadorId, MotivoGloria motivo, int gloriaPublica,
			boolean cartaConcedida) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("ordem", BigDecimal.valueOf(ordem))
					.put("jogador", jogadorId)
					.put("motivo", motivo.name())
					.put("descricao", motivo.descricao())
					.put("gloriaPublica", BigDecimal.valueOf(gloriaPublica))
					.put("cartaConcedida", cartaConcedida)
					.build();
		}
	}

	public record DecisaoPendente(String id, String jogadorId, String descricao, List<String> opcoes,
			List<Integer> dadosSelecionaveis) {

		public DecisaoPendente {
			Objects.requireNonNull(id, "id é obrigatório");
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(descricao, "descrição é obrigatória");
			opcoes = List.copyOf(Objects.requireNonNull(opcoes, "opções são obrigatórias"));
			dadosSelecionaveis = List.copyOf(
					Objects.requireNonNull(dadosSelecionaveis, "dados selecionáveis são obrigatórios"));
		}

		public DecisaoPendente(String id, String jogadorId, String descricao, List<String> opcoes) {
			this(id, jogadorId, descricao, opcoes, List.of());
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

	/** Resultado final com condição de encerramento, desempate e vencedores. */
	public record ResultadoPartida(String condicaoEncerramento, String motivoEncerramento, String desempate,
			List<String> vencedores, List<PontuacaoFinal> pontuacoes, int meta, int rodada,
			List<String> declarantes, String detalhe) {

		public ResultadoPartida {
			condicaoEncerramento = condicaoEncerramento == null ? "" : condicaoEncerramento;
			motivoEncerramento = motivoEncerramento == null ? "" : motivoEncerramento;
			desempate = desempate == null ? DeclaracaoVitoria.Desempate.NENHUM.name() : desempate;
			vencedores = List.copyOf(vencedores == null ? List.of() : vencedores);
			pontuacoes = List.copyOf(pontuacoes == null ? List.of() : pontuacoes);
			declarantes = List.copyOf(declarantes == null ? List.of() : declarantes);
			detalhe = detalhe == null ? "" : detalhe;
		}

		public ObjetoJson paraJson() {
			List<ValorJson> pontuacoesJson = new ArrayList<>(pontuacoes.size());
			for (PontuacaoFinal pontuacao : pontuacoes) {
				pontuacoesJson.add(pontuacao.paraJson());
			}
			return ObjetoJson.builder()
					.put("condicaoEncerramento", condicaoEncerramento)
					.put("motivoEncerramento", motivoEncerramento)
					.put("desempate", desempate)
					.putStrings("vencedores", vencedores)
					.put("vencedor", vencedores.isEmpty() ? "" : vencedores.get(0))
					.put("pontuacoes", ListaJson.of(pontuacoesJson.toArray(ValorJson[]::new)))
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

	private record EntradaNpcAgendada(int rodada, EntradaNpc entrada) {
	}

	private record EncontroNpcPendente(String jogadorId, String npcId, int ordem, String contexto) {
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

	private record ResultadoEfeito(boolean aplicado, boolean placeholderBloqueado, String detalhe) {
	}

	private record EfeitoRumorAtivo(Rumor rumor, int turno) {
	}

	private record ResultadoEfeitoRumor(boolean escolhaPendente, String detalhe, int ouroRecebido) {

		private ResultadoEfeitoRumor(boolean escolhaPendente, String detalhe) {
			this(escolhaPendente, detalhe, 0);
		}
	}

	private record ResultadoEfeitoGloria(boolean escolhaPendente, String detalhe, ObjetoJson extra) {
	}

	private record UsoGloria(String jogadorId, Carta carta, String efeito, String detalhe, ObjetoJson extra) {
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

	public record ResolucaoGloria(String cartaId, String efeitoCodigo, String detalhe, boolean escolhaPendente) {

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("cartaId", cartaId)
					.put("efeitoCodigo", efeitoCodigo)
					.put("detalhe", detalhe)
					.put("escolhaPendente", escolhaPendente)
					.build();
		}
	}

	/** Impacto de combate já resolvido, preservado para auditoria e reconexão. */
	public record ImpactoCombate(int ordem, String origemId, String alvoId, FaceDado faceLocalizacao,
			LocalImpacto localRolado, LocalImpacto localFinal, boolean escolhaDoAlvo, boolean redirecionadoCasco,
			boolean anulado, boolean absorvido, String armaEspecial, String habilidade) {

		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("ordem", BigDecimal.valueOf(ordem))
					.put("origem", origemId)
					.put("alvo", alvoId)
					.put("faceLocalizacao", faceLocalizacao == null ? "" : faceLocalizacao.name())
					.put("escolhaDoAlvo", escolhaDoAlvo)
					.put("redirecionadoCasco", redirecionadoCasco)
					.put("anulado", anulado)
					.put("absorvido", absorvido);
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

	private enum EtapaCombate {
		DECLARACAO, PUAS, NAVEGACAO, GLORIA_NAVEGACAO, GANCHOS, RESOLUCAO, EVITAR_IMPACTO, ARMA_ESPECIAL,
		IMPACTOS, POS_IMPACTOS
	}

	private static final class ImpactoPendente {
		final int ordem;
		final String origemId;
		final String alvoId;
		final LocalizacaoDano.RolagemLocal rolagem;
		LocalImpacto localEscolhido;
		boolean redirecionadoPorArma;
		LocalImpacto localArma;
		String armaEspecial;
		boolean habilidadeDecidida;
		boolean localAlteradoPorHabilidade;
		LocalImpacto localHabilidade;
		boolean cascoDecidido;
		boolean absorvidoPorCasco;

		ImpactoPendente(int ordem, String origemId, String alvoId, LocalizacaoDano.RolagemLocal rolagem) {
			this.ordem = ordem;
			this.origemId = origemId;
			this.alvoId = alvoId;
			this.rolagem = rolagem;
		}

		boolean precisaEscolha() {
			return rolagem.escolhaDoAlvo() && !redirecionadoPorArma && localEscolhido == null;
		}

		LocalImpacto localPretendido() {
			if (localAlteradoPorHabilidade && localHabilidade != null) {
				return localHabilidade;
			}
			if (redirecionadoPorArma) {
				return localArma;
			}
			return rolagem.escolhaDoAlvo() ? localEscolhido : rolagem.local();
		}
	}

	private record PuaOportunidade(String donoId, String alvoId) {
	}

	private record ArmaOportunidadeCombate(String donoId, String alvoId, String armaId,
			ArmasEspeciais.Tipo tipo) {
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
	private final Map<String, PosicaoNavio> posicoesNavios = new LinkedHashMap<>();
	private final Map<String, Integer> ouroEnterrado = new LinkedHashMap<>();
	private final Map<String, Integer> ouroCavernasPorJogador = new LinkedHashMap<>();
	private final List<DeclaracaoRegistrada> declaracoesVitoria = new ArrayList<>();
	private final Map<String, Integer> turnosJogados = new LinkedHashMap<>();
	private final Map<String, ResumoInicioTurno> resumoTurnoPorJogador = new LinkedHashMap<>();
	private final Map<String, Integer> marcoEventosPorJogador = new LinkedHashMap<>();
	private final Map<String, UltimaCompra> ultimaCompraPorJogador = new LinkedHashMap<>();
	private final Set<String> comprasComGloria = new HashSet<>();
	private final List<TipoModificacao> modificacoesRedistribuidasPendentes = new ArrayList<>();
	private final List<Missao> missoes = new ArrayList<>();
	private final Map<String, Integer> contadorMissaoPorChave = new LinkedHashMap<>();
	private final Map<String, Integer> prazoMissaoPorChave = new LinkedHashMap<>();
	private final Map<String, Set<String>> portosMissaoPorChave = new LinkedHashMap<>();
	private final Map<String, String> origemCargaPorChave = new LinkedHashMap<>();
	private final Set<String> beneficiosMissao = new LinkedHashSet<>();
	private final Map<String, List<Rumor>> rumoresSecretosPorJogador = new LinkedHashMap<>();
	private final Map<String, List<Carta>> cartasGloriaParaRecolherPorJogador = new LinkedHashMap<>();
	private final Map<String, List<Rumor>> rumoresVisiveisPorJogador = new LinkedHashMap<>();
	private final Map<String, List<EfeitoRumorAtivo>> efeitosRumorTurnoPorJogador = new LinkedHashMap<>();
	private final Map<String, ResolucaoRumor> resolucaoRumorPorJogador = new LinkedHashMap<>();
	private final Map<String, ResolucaoGloria> resolucaoGloriaPorJogador = new LinkedHashMap<>();
	private final List<UsoGloria> usosGloria = new ArrayList<>();
	private final Set<String> sobreviventesProtegidos = new LinkedHashSet<>();
	private final Set<String> acumularOuroQualquerPorto = new LinkedHashSet<>();
	private final Map<String, Integer> bonusContrabandoPorJogador = new LinkedHashMap<>();
	private final Set<String> exploracaoHabilAtiva = new LinkedHashSet<>();
	private final Set<String> neblinaCombateAtiva = new LinkedHashSet<>();
	private final Set<String> navioComHistoriaAtivo = new LinkedHashSet<>();
	private final Map<String, List<Especialista>> especialistasPorJogador = new LinkedHashMap<>();
	private final List<RegistroGloria> registrosGloria = new ArrayList<>();
	private final Map<Nacao, Set<Nacao>> guerras = new EnumMap<>(Nacao.class);
	private final Map<String, Npc> npcsAtivos = new LinkedHashMap<>();
	private final Map<String, Deque<Npc>> pilhasNpc = new LinkedHashMap<>();
	private final List<com.dsg.nexusmod.mermar.dominio.Evento> eventosDaRodada = new ArrayList<>();
	private final List<com.dsg.nexusmod.mermar.dominio.Evento> eventosAtivos = new ArrayList<>();
	private final List<ResolucaoEvento> resolucoesEvento = new ArrayList<>();
	private final List<EntradaNpcAgendada> entradasNpcAgendadas = new ArrayList<>();
	private final List<EncontroNpc> encontrosNpc = new ArrayList<>();
	private final List<EncontroNpcPendente> encontrosNpcPendentes = new ArrayList<>();
	private final Map<String, ControleNpc> controlesNpc = new LinkedHashMap<>();
	private final Map<String, List<Ficha>> demandasPragaPorEvento = new LinkedHashMap<>();
	private final Map<String, Nacao> nacaoPortoAnteriorEvento = new LinkedHashMap<>();
	private final Set<String> perdoesUsados = new LinkedHashSet<>();
	private Aleatoriedade aleatoriedadeExplicita;
	private final Tabuleiro tabuleiro;
	private final Dado dado;
	private final List<TestePericia> testesPericia = new ArrayList<>();
	private GanchosPartida ganchos = GanchosPartida.NENHUM;
	private DecisaoPendente decisaoPendente;
	private BiConsumer<String, List<Integer>> continuacaoDecisao;
	private Consumer<String> validadorDecisao;
	private AtaqueMercante ataqueMercante;
	private final Map<String, ObjetoJson> relatoriosAtaqueMercante = new LinkedHashMap<>();
	private Rodada rodadaAtual;
	private Turno turnoAtual;
	private boolean modoTeste;
	private List<Carta> selecaoEventoPendente = List.of();
	private AcaoPorto acaoPortoAtual;
	private RecrutamentoPendente recrutamentoPendente;
	private InterpretacaoPrecoCompra interpretacaoPreco = InterpretacaoPrecoCompra.OFERTA;
	private PoliticaRevelacaoPorto politicaRevelacaoPorto = PoliticaRevelacaoPorto.PADRAO;
	private int metaVitoria = DeclaracaoVitoria.META_PADRAO;
	private ResultadoPartida resultado;
	private String motivoEncerramento = "";
	private long proximoTesteId = 1;
	private long proximoIdDecisao = 1;
	private ContextoUso contextoUso = ContextoUso.FORA_COMBATE;
	private boolean missoesInicializadas;
	private long versao;
	private boolean encerrada;
	private Combate combateAtual;
	private final List<Combate> combates = new ArrayList<>();
	private Tripulacao tripulacaoCombateAtual;
	private final List<Tripulacao> combatesTripulacao = new ArrayList<>();
	private final List<ImpactoPendente> impactosPendentesCombate = new ArrayList<>();
	private final List<ImpactoCombate> impactosCombateAtual = new ArrayList<>();
	private final Set<String> locaisDestruidosNaRodada = new LinkedHashSet<>();
	private final Set<String> capitaesMortos = new LinkedHashSet<>();
	private final Map<String, Saque.Oportunidade> saquesPendentes = new LinkedHashMap<>();
	private final Map<String, SucessaoPendente> sucessoesPendentes = new LinkedHashMap<>();
	private final Map<String, String> portoOuroEnterrado = new LinkedHashMap<>();
	private boolean posCombateProcessado;
	private boolean encerrandoPorMorte;
	private final Set<String> puasUsadasNoCombate = new LinkedHashSet<>();
	private final Set<String> ganchosUsadosNoCombate = new LinkedHashSet<>();
	private final Map<String, Integer> usosHabilidadesNoCombate = new LinkedHashMap<>();
	private final Set<String> habilidadesDecididasNaRodada = new LinkedHashSet<>();
	private final Set<String> efeitosIniciaisHabilidadeAplicados = new LinkedHashSet<>();
	private int impactosRodadaAgressor;
	private int impactosRodadaDefensor;
	private final List<PuaOportunidade> puasOportunidades = new ArrayList<>();
	private final List<ArmaOportunidadeCombate> armasOportunidades = new ArrayList<>();
	private final List<String> ganchosOportunidades = new ArrayList<>();
	private final List<String> gloriaNavegacaoOportunidades = new ArrayList<>();
	private EtapaCombate etapaCombate;
	private EtapaCombate aposFilaImpactos;
	private int indiceImpactoAtual;
	private Runnable aoTerminarCombate;

	public Partida(String id, Collection<String> jogadores) {
		this(id, jogadores, null, Dado.aleatorio());
	}

	public Partida(String id, Collection<String> jogadores, Preparacao preparacao) {
		this(id, jogadores, preparacao, Dado.aleatorio());
	}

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

	public synchronized void definirGanchos(GanchosPartida ganchos) {
		this.ganchos = ganchos == null ? GanchosPartida.NENHUM : ganchos;
	}

	public synchronized ResultadoComando aplicarComando(String jogadorId, long sequencia, ComandoJogo comando) {
		return aplicarComando(jogadorId, sequencia, comando == null ? null : comando.documento());
	}

	synchronized ResultadoComando aplicarComando(String jogadorId, long sequencia, ObjetoJson comando) {
		validarJogador(jogadorId);
		if (encerrada) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		if (sequencia < 1) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Sequência de comando deve ser maior que zero");
		}
		long ultima = diarioComandos.ultimaSequencia(jogadorId);
		if (sequencia <= ultima) {
			ObjetoJson anterior = diarioComandos.resultadoAnterior(jogadorId, sequencia);
			return new ResultadoComando(false, true, sequencia,
					anterior == null ? ObjetoJson.empty() : anterior);
		}
		if (sequencia != ultima + 1) {
			throw new RegraJogoException(RegraJogoException.FORA_DE_ORDEM,
					"Sequência fora de ordem para " + jogadorId + ": esperada " + (ultima + 1)
							+ ", recebida " + sequencia);
		}
		if (comando == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO, "Comando ausente");
		}
		String acao = comando.getString("acao").map(String::trim).filter(texto -> !texto.isEmpty()).orElse(null);
		if (acao == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Comando deve informar 'acao'");
		}
		if ("DECLARAR".equalsIgnoreCase(acao) || "DECLARAR_META".equalsIgnoreCase(acao)) {
			acao = ACAO_DECLARAR_VITORIA;
		} else if ("ENTERRAR".equalsIgnoreCase(acao)) {
			acao = ACAO_ENTERRAR_OURO;
		}
		if (Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT.equals(acao)) {
			return aplicarComandoDraft(jogadorId, sequencia, comando);
		}
		if (preparacao != null && Preparacao.ACAO_ESCOLHER_NAVIO.equals(acao)) {
			if (!preparacao.revelada()) {
				return aplicarComandoPreparacao(jogadorId, sequencia, acao, comando);
			}
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"A escolha secreta de embarcação já foi revelada");
		}
		if (ACAO_ESCOLHER_SUCESSOR.equals(acao)) {
			return aplicarEscolhaSucessor(jogadorId, sequencia, comando);
		}
		boolean jogoEmTurnos = preparacao != null && preparacao.revelada();
		if (ACAO_PAGAR_PERDAO.equals(acao) && !jogoEmTurnos) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Perdão exige uma partida em andamento");
		}
		if (jogoEmTurnos) {
			sincronizarAndamentoComPreparacao();
		}
		if (ACAO_ESCOLHER_EVENTO.equals(acao)) {
			return aplicarEscolhaEvento(jogadorId, sequencia, comando);
		}
		if (ACAO_ADICIONAR_CARTA_TESTE.equals(acao)) {
			return aplicarAdicionarCartaTeste(jogadorId, sequencia, comando);
		}
		if (ACAO_ADICIONAR_RECURSO_TESTE.equals(acao)) {
			return aplicarAdicionarRecursoTeste(jogadorId, sequencia, comando);
		}
		if (ACAO_CONFIRMAR_RESUMO.equals(acao) && decisaoPendente == null) {
			return aplicarConfirmarResumo(jogadorId, sequencia, comando);
		}
		String opcaoEscolhida = null;
		List<Integer> dadosEscolhidos = List.of();
		BiConsumer<String, List<Integer>> continuacaoARetomar = null;
		boolean decisaoResolvida = false;
		if (decisaoPendente != null) {
			boolean resolve = ACAO_RESOLVER_DECISAO.equals(acao)
					&& decisaoPendente.jogadorId().equals(jogadorId)
					&& decisaoPendente.id().equals(comando.getString("decisaoId").orElse(""))
					&& !ID_DECISAO_SUCESSAO_LOTE.equals(decisaoPendente.id());
			if (!resolve) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.AGUARDANDO_DECISAO,
						"Partida aguarda decisão pendente de " + decisaoPendente.jogadorId());
			}
			opcaoEscolhida = comando.getString("opcao").map(String::trim)
					.filter(texto -> !texto.isEmpty()).orElse(null);
			if (opcaoEscolhida != null && !decisaoPendente.opcoes().isEmpty()
					&& !decisaoPendente.opcoes().contains(opcaoEscolhida)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
						"Opção ilegal para a decisão " + decisaoPendente.id() + ": " + opcaoEscolhida);
			}
			if (comando.contains("dados")) {
				if (decisaoPendente.dadosSelecionaveis().isEmpty()) {
					throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
							"Decisão " + decisaoPendente.id() + " não aceita seleção de dados");
				}
				List<Integer> lidos = dadosArrayOpcional(comando, "dados");
				if (lidos == null) {
					throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
							"Campo 'dados' deve conter índices numéricos");
				}
				List<Integer> unicos = new ArrayList<>(new LinkedHashSet<>(lidos));
				for (Integer indice : unicos) {
					if (!decisaoPendente.dadosSelecionaveis().contains(indice)) {
						throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
								"Índice de dado não disponível na decisão " + decisaoPendente.id() + ": "
										+ indice);
					}
				}
				dadosEscolhidos = List.copyOf(unicos);
			}
			if (validadorDecisao != null) {
				if (opcaoEscolhida == null) {
					throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
							"Decisão " + decisaoPendente.id() + " exige a opção escolhida");
				}
				try {
					validadorDecisao.accept(opcaoEscolhida);
				} catch (RegraJogoException e) {
					throw registrarRejeicao(jogadorId, sequencia, e.codigo(), e.getMessage());
				}
			}
			continuacaoARetomar = continuacaoDecisao;
			decisaoPendente = null;
			continuacaoDecisao = null;
			validadorDecisao = null;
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
					|| ACAO_PAGAR_PERDAO.equals(acao);
			boolean permiteSemAcoes = sessaoAportarAtiva(jogadorId)
					&& (ACAO_PASSAR.equals(acao) || comandoDeAtividadePortuaria(acao, comando));
			if (!acaoLivre
					&& !(ACAO_USAR_CARTA_GLORIA.equals(acao) && contextoUso != ContextoUso.FORA_COMBATE)) {
				exigirTurnoDe(jogadorId, sequencia, permiteSemAcoes);
			}
			if (!acaoLivre) {
				verificarPrazoMissoes(jogadorId);
			}
			ResultadoAcao resultadoAcao = switch (acao) {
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
		if (acaoDeTurnoExecutada && decisaoPendente == null
				&& (encerrarTurno || (turnoAtual != null && turnoAtual.acoesRestantes() == 0
						&& !sessaoAportarAtiva(turnoAtual.jogadorId())))) {
			encerrarTurnoAtual();
		}
		if (decisaoResolvida && continuacaoARetomar != null) {
			continuacaoARetomar.accept(opcaoEscolhida == null ? "" : opcaoEscolhida, dadosEscolhidos);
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

	private record ResultadoAcao(String detalhePublico, ObjetoJson extra, boolean encerrarTurno) {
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
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
		PosicaoNavio origem = posicoesNavios.get(jogadorId);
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
		TestePericia testeNavioFantasma = null;
		if (!destino.emPorto()) {
			Rumor navioFantasma = rumorVisivelPorEfeito(jogadorId, EfeitoCarta.NAVIO_FANTASMA);
			Capitao capitaoOrigem = preparacao == null ? null : preparacao.capitao(jogadorId);
			String zonaOrigem = capitaoOrigem == null ? "" : zonaDoPorto(capitaoOrigem.portoOrigem());
			if (navioFantasma != null && !zonaOrigem.isBlank() && destino.zonaId().equals(zonaOrigem)) {
				consumirRumorVisivel(jogadorId, EfeitoCarta.NAVIO_FANTASMA);
				testeNavioFantasma = executarTestePericia(jogadorId, Pericia.LIDERANCA,
						"RUMOR:" + navioFantasma.id());
				registrarEventoPublico(jogadorId, "RUMOR",
						"Navio fantasma: teste de Liderança na tentativa de mover para " + destino.zonaId()
								+ " (" + (testeNavioFantasma.sucesso() ? "SUCESSO" : "FALHA") + ")");
				if (!testeNavioFantasma.sucesso()) {
					turnoAtual.consumirAcao();
					String detalheFalha = "Navio fantasma: falha no teste de Liderança; movimento para "
							+ destino.zonaId() + " bloqueado";
					ObjetoJson extraFalha = ObjetoJson.builder()
							.put("origem", origem.paraJson())
							.put("destino", destino.paraJson())
							.put("efeitoRumor", EfeitoCarta.NAVIO_FANTASMA)
							.put("teste", testeNavioFantasma.paraJson())
							.put("sucesso", false)
							.build();
					return new ResultadoAcao(detalheFalha, extraFalha, false);
				}
			}
		}
		TestePericia testeAporte = null;
		String habilidadeAporte = "";
		if (exigeTesteAporte) {
			HabilidadeCapitao habilidade = habilidadeEntrarQualquerPorto(jogadorId).orElseThrow();
			Pericia pericia = Pericia.INFLUENCIA;
			String periciaParam = habilidade.parametro("pericia");
			if (periciaParam != null && !periciaParam.isBlank()) {
				pericia = Pericia.valueOf(periciaParam.trim().toUpperCase(Locale.ROOT));
			}
			testeAporte = executarTestePericia(jogadorId, pericia, CONTEXTO_APORTAR);
			habilidadeAporte = habilidade.codigo();
			if (!testeAporte.sucesso()) {
				turnoAtual.consumirAcao();
				turnoAtual.registrarFalhaAportar();
				String detalheFalha = "Habilidade do capitão " + habilidade.codigo() + ": teste de "
						+ pericia + " falhou ao tentar aportar em " + portoId + " ("
						+ testeAporte.sucessos() + " sucesso(s)); tentativa de Aportar encerrada neste turno";
				registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalheFalha);
				registrarMensagemPrivada(jogadorId, detalheFalha);
				ObjetoJson extraFalha = ObjetoJson.builder()
						.put("origem", origem.paraJson())
						.put("destino", destino.paraJson())
						.put("aporte", true)
						.put("sucesso", false)
						.put("teste", testeAporte.paraJson())
						.put("habilidade", habilidade.codigo())
						.build();
				return new ResultadoAcao(detalheFalha, extraFalha, false);
			}
			String detalheSucesso = "Habilidade do capitão " + habilidade.codigo() + ": teste de "
					+ pericia + " aprovado para aportar em " + portoId;
			registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalheSucesso);
			registrarMensagemPrivada(jogadorId, detalheSucesso);
		}
		int cargaDescartada = 0;
		if (origem.emPorto() && !destino.emPorto()) {
			cargaDescartada = descartarExcedenteDeCarga(jogadorId);
			if (acaoPortoAtual != null && acaoPortoAtual.pertenceA(jogadorId, origem.portoId())) {
				finalizarAcaoPortoAtual();
			}
		}
		posicoesNavios.put(jogadorId, destino);
		if (destino.emPorto()) {
			revelarModificacaoDoPorto(destino.portoId());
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
					definirDano(jogadorId, LocalImpacto.CASCO,
							danoDe(jogadorId, LocalImpacto.CASCO) + 1);
					danoCascoBridgetown = true;
				}
			}
		}
		turnoAtual.consumirAcao();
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
		boolean movimentoInterrompido = false;
		if (!destino.emPorto()) {
			boolean abriuSuspensao = verificarRastreioNpcs(jogadorId, "ENTRADA_MAR");
			if (!abriuSuspensao) {
				Optional<JanelaSuspensao> suspensao = ganchos.aoEntrarNoMar(this, jogadorId, origem, destino);
				if (suspensao.isPresent()) {
					abrirJanelaSuspensao(suspensao.get(), this::avancarTurnoSeSemAcoes);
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

	/** Destinos de movimento permitidos pelas regras atuais, sem executar ações. */
	public synchronized List<PosicaoNavio> destinosMovimento(String jogadorId) {
		validarJogador(jogadorId);
		PosicaoNavio origem = posicoesNavios.get(jogadorId);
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
			if (portaBloqueadaPorPraga(porto.id())) {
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

	private boolean portaBloqueadaPorPraga(String portoId) {
		Porto porto = tabuleiro == null ? null : tabuleiro.porto(portoId);
		if (porto == null || porto.demanda() == null) {
			return false;
		}
		for (com.dsg.nexusmod.mermar.dominio.Evento evento : eventosVigentes()) {
			if (!EfeitoCarta.PRAGA.equals(evento.efeitoCodigo())) {
				continue;
			}
			List<Ficha> demandas = demandasPragaPorEvento.get(evento.id());
			if (demandas == null || demandas.isEmpty()) {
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
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		if (estado == null) {
			return 0;
		}
		ListaJson carga = estado.getArray("carga").orElse(null);
		int capacidade = capacidadeDeCarga(jogadorId);
		if (carga == null || carga.size() <= capacidade) {
			return 0;
		}
		List<ValorJson> mantidos = new ArrayList<>(capacidade);
		for (int indice : PoliticaDescarteCarga.PADRAO.indicesMantidos(carga.size(), capacidade, null)) {
			mantidos.add(carga.get(indice));
		}
		int descartados = carga.size() - mantidos.size();
		ObjetoJson.Builder copia = ObjetoJson.builder();
		for (String chave : estado.keys()) {
			if (!"carga".equals(chave)) {
				copia.put(chave, estado.get(chave));
			}
		}
		copia.put("carga", ListaJson.of(mantidos.toArray(ValorJson[]::new)));
		estadosPrivados.put(jogadorId, copia.build());
		return descartados;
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

	private boolean possuiHabilidadeProvisoria(String jogadorId, String codigo) {
		return habilidadeProvisoria(jogadorId, codigo).isPresent();
	}

	private Optional<HabilidadeCapitao> habilidadeEntrarQualquerPorto(String jogadorId) {
		Optional<HabilidadeCapitao> habilidade = habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA);
		if (habilidade.isEmpty()) {
			return Optional.empty();
		}
		String pericia = habilidade.get().parametro("pericia");
		if (pericia != null && !pericia.isBlank()
				&& !Pericia.INFLUENCIA.name().equalsIgnoreCase(pericia.trim())) {
			return Optional.empty();
		}
		return habilidade;
	}

	private Optional<HabilidadeCapitao> habilidadeCargaExtraPortoFrances(String jogadorId) {
		return habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR);
	}

	private Optional<HabilidadeCapitao> habilidadeCompraCargaExtraPortoIngles(String jogadorId) {
		return habilidadeProvisoria(jogadorId, HabilidadeCapitao.COMPRAR_CARGA_EXTRA_PORTO_INGLES);
	}

	private boolean portoDaNacaoHabilidade(String portoId, HabilidadeCapitao habilidade, Nacao padrao) {
		if (portoId == null || portoId.isBlank()) {
			return true;
		}
		Nacao alvo = habilidade == null ? null : nacaoHabilidade(habilidade.parametro("nacao"));
		if (alvo == null) {
			alvo = padrao;
		}
		Porto porto = tabuleiro == null ? null : tabuleiro.porto(portoId);
		return porto != null && porto.nacao() == alvo;
	}

	private boolean portoDaNacaoHabilidade(String portoId, HabilidadeCapitao habilidade) {
		return portoDaNacaoHabilidade(portoId, habilidade, Nacao.DESCONHECIDA);
	}

	private int cargaAdicionalHabilidade(String jogadorId) {
		return habilidadeProvisoria(jogadorId, HabilidadeCapitao.CARGA_ADICIONAL_E_MUNICOES_INICIAIS)
				.map(habilidade -> Math.max(0, habilidade.parametroInteiro("cargaAdicional", 1)))
				.orElse(0);
	}

	private int limiteMaoGloria(String jogadorId) {
		Optional<HabilidadeCapitao> habilidade = habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO);
		if (habilidade.isEmpty()) {
			return LIMITE_MAO_GLORIA;
		}
		String limite = habilidade.get().parametro("limiteMao");
		if (limite == null || limite.equalsIgnoreCase("sem-limite")) {
			return Integer.MAX_VALUE;
		}
		try {
			return Math.max(LIMITE_MAO_GLORIA, Integer.parseInt(limite.trim()));
		} catch (NumberFormatException e) {
			return Integer.MAX_VALUE;
		}
	}

	private int limiteRumores(String jogadorId) {
		return habilidadeProvisoria(jogadorId, HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA)
				.map(habilidade -> Math.max(1, habilidade.parametroInteiro("limiteRumores", 2)))
				.orElse(1);
	}

	private List<Rumor> rumoresSecretos(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.get(jogadorId);
		return lista == null ? List.of() : List.copyOf(lista);
	}

	private List<Rumor> rumoresSecretosMutaveis(String jogadorId) {
		return rumoresSecretosPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>());
	}

	private Rumor rumorSecretoPrincipal(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.get(jogadorId);
		return lista == null || lista.isEmpty() ? null : lista.get(0);
	}

	private void adicionarRumorSecreto(String jogadorId, Rumor rumor) {
		if (rumor == null) {
			return;
		}
		List<Rumor> lista = rumoresSecretosMutaveis(jogadorId);
		if (lista.stream().noneMatch(existente -> existente.id().equals(rumor.id()))) {
			lista.add(rumor);
		}
	}

	private boolean removerRumorSecreto(String jogadorId, String rumorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.get(jogadorId);
		if (lista == null || rumorId == null || rumorId.isBlank()) {
			return false;
		}
		boolean removido = lista.removeIf(rumor -> rumor.id().equals(rumorId));
		if (lista.isEmpty()) {
			rumoresSecretosPorJogador.remove(jogadorId);
		}
		return removido;
	}

	private List<Rumor> removerTodosRumoresSecretos(String jogadorId) {
		List<Rumor> lista = rumoresSecretosPorJogador.remove(jogadorId);
		return lista == null ? List.of() : List.copyOf(lista);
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

	private String chaveHabilidadeCombate(String jogadorId, String codigo) {
		return jogadorId + ":" + codigo;
	}

	private boolean habilidadeCombateDisponivel(String jogadorId, HabilidadeCapitao habilidade) {
		int usos = Math.max(1, habilidade.parametroInteiro("usos", 1));
		return usosHabilidadesNoCombate.getOrDefault(chaveHabilidadeCombate(jogadorId, habilidade.codigo()),
				0) < usos;
	}

	private void registrarUsoHabilidadeCombate(String jogadorId, HabilidadeCapitao habilidade) {
		String chave = chaveHabilidadeCombate(jogadorId, habilidade.codigo());
		usosHabilidadesNoCombate.merge(chave, 1, Integer::sum);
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
		Optional<HabilidadeCapitao> habilidade = habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL);
		if (habilidade.isEmpty()) {
			return Set.of();
		}
		String portos = habilidade.get().parametro("portos");
		if (portos == null || portos.isBlank() || preparacao == null
				|| preparacao.catalogo() == null || preparacao.catalogo().mapa() == null
				|| !preparacao.catalogo().mapa().conferido()) {
			return Set.of();
		}
		MapaCatalogo mapa = preparacao.catalogo().mapa();
		Set<String> ids = new LinkedHashSet<>();
		for (String nome : portos.split(",")) {
			mapa.portoIdPorNome(nome).ifPresent(ids::add);
		}
		return ids;
	}

	private boolean podeEnterrarOuroNoPorto(String jogadorId, String portoAtual) {
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		if (capitao == null || portoAtual == null || portoAtual.isBlank()) {
			return false;
		}
		if (OuroEnterrado.podeEnterrar(portoAtual, capitao.portoOrigem())) {
			return true;
		}
		if (acumularOuroQualquerPorto.contains(jogadorId)) {
			return true;
		}
		return portosAdicionaisOuroEnterrado(jogadorId).contains(portoAtual);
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
			if (HabilidadeCapitao.CARGA_ADICIONAL_E_MUNICOES_INICIAIS.equals(habilidade.codigo())) {
				aplicarMunicoesIniciais(jogador, habilidade);
			}
		}
	}

	private void aplicarMunicoesIniciais(String jogadorId, HabilidadeCapitao habilidade) {
		List<String> armas = new ArrayList<>(armasDe(jogadorId));
		List<String> adicionadas = new ArrayList<>();
		int correntes = Math.max(0, habilidade.parametroInteiro("municaoCorrente", 0));
		int estilhacos = Math.max(0, habilidade.parametroInteiro("municaoEstilhacos", 0));
		if (correntes > 0 && !armas.contains(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name())) {
			armas.add(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name());
			adicionadas.add(ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name());
		}
		if (estilhacos > 0 && !armas.contains(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name())) {
			armas.add(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name());
			adicionadas.add(ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name());
		}
		// Mesmo com multiplicidade maior no parâmetro, o estado de armas mantém um
		// exemplar por tipo (a compra também bloqueia duplicidade por tipo).
		if (adicionadas.isEmpty()) {
			return;
		}
		definirArmas(jogadorId, armas);
		String detalhe = "Habilidade do capitão " + habilidade.codigo() + ": munições iniciais "
				+ String.join(", ", adicionadas);
		registrarMensagemPrivada(jogadorId, detalhe);
	}

	private List<TestePericia.Modificador> modificadorHabilidadeNavegacaoNaoPirata(String jogadorId) {
		Optional<HabilidadeCapitao> habilidade = habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS);
		if (habilidade.isEmpty()) {
			return List.of();
		}
		String pericia = habilidade.get().parametro("pericia");
		if (pericia != null && !Pericia.NAVEGACAO.name().equalsIgnoreCase(pericia)) {
			return List.of();
		}
		String alvo = habilidade.get().parametro("alvo");
		if (alvo != null) {
			String normalizado = java.text.Normalizer.normalize(alvo, java.text.Normalizer.Form.NFD)
					.replaceAll("\\p{M}", "").trim().toLowerCase(Locale.ROOT);
			if (!"nao-piratas".equals(normalizado)) {
				return List.of();
			}
		}
		int dados = habilidade.get().parametroInteiro("dados", 1);
		if (dados <= 0) {
			return List.of();
		}
		return List.of(new TestePericia.Modificador("Habilidade do capitão " + habilidade.get().codigo()
				+ ": +" + dados + " dado(s) de " + Pericia.NAVEGACAO + " contra não piratas", dados));
	}

	private enum TipoAlvoRastreio {
		MERCADOR, JOGADOR, NPC
	}

	private record AlvoRastreio(TipoAlvoRastreio tipo, String identificador) {
	}

	private record ResolucaoAtaqueMercante(Map<LocalImpacto, Integer> impactos, int fuga, int ouroSaque,
			int manobrabilidade, List<String> locaisDestruidos, boolean mercadorEscapou, boolean sucesso) {
	}

	private static final class AtaqueMercante {
		final String jogadorId;
		final String zonaId;
		final Ficha ficha;
		final Nacao nacionalidade;
		final List<Carta> cartas;
		TestePericia teste;
		int sucessosRestantes;
		int falhasRestantes;
		final List<String> armasUtilizadas = new ArrayList<>();
		final List<String> operacoesCarga = new ArrayList<>();
		final Map<LocalImpacto, Integer> impactosCancelados = new EnumMap<>(LocalImpacto.class);
		int fugasCanceladas;
		boolean janelaGloriaIconesConcluida;
		ResolucaoAtaqueMercante resolucao;
		List<String> escolhaCargasMantidas;

		AtaqueMercante(String jogadorId, String zonaId, Ficha ficha, Nacao nacionalidade, List<Carta> cartas,
				TestePericia teste, int sucessosRestantes, int falhasRestantes) {
			this.jogadorId = jogadorId;
			this.zonaId = zonaId;
			this.ficha = ficha;
			this.nacionalidade = nacionalidade;
			this.cartas = new ArrayList<>(cartas);
			this.teste = teste;
			this.sucessosRestantes = sucessosRestantes;
			this.falhasRestantes = falhasRestantes;
		}
	}

	private AlvoRastreio validarAlvoRastreio(String jogadorId, long sequencia, String alvo) {
		if (alvo == null || tabuleiro == null || preparacao == null) {
			return null;
		}
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
			PosicaoNavio alvoPosicao = posicoesNavios.get(alvo);
			if (alvoPosicao == null || alvoPosicao.emPorto() || !alvoPosicao.zonaId().equals(zonaAtual)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
						"Jogador " + alvo + " não está no mar da mesma zona " + zonaAtual);
			}
			return new AlvoRastreio(TipoAlvoRastreio.JOGADOR, alvo);
		}
		if (ganchos.alvoNpcNaZona(this, zonaAtual, alvo)) {
			return new AlvoRastreio(TipoAlvoRastreio.NPC, alvo);
		}
		Npc npcAlvo = npcsAtivos.values().stream()
				.filter(npc -> npc.id().equals(alvo) && npc.zonaId().equals(zonaAtual))
				.findFirst().orElse(null);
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
			if (zona.isEmpty() && posicoesNavios.get(jogadorId) != null) {
				zona = posicoesNavios.get(jogadorId).zonaId();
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

	private Optional<HabilidadeCapitao> habilidadeRepetirSucessosRastrear(String jogadorId,
			AlvoRastreio alvo, TestePericia teste) {
		if (alvo == null || teste == null || teste.sucessos() <= 0
				|| !alvoEhPirata(alvo.identificador())) {
			return Optional.empty();
		}
		Optional<HabilidadeCapitao> habilidade = habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.REPETIR_SUCESSOS_RASTREAR_PIRATAS);
		if (habilidade.isEmpty()) {
			return Optional.empty();
		}
		String pericia = habilidade.get().parametro("pericia");
		if (pericia != null && !pericia.isBlank() && !Pericia.RASTREAR.name().equalsIgnoreCase(pericia.trim())) {
			return Optional.empty();
		}
		return habilidade;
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
		PosicaoNavio posicaoRastreio = posicoesNavios.get(jogadorId);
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
		Optional<HabilidadeCapitao> habilidade = habilidadeRepetirSucessosRastrear(jogadorId, alvoValidado, teste);
		if (habilidade.isPresent()) {
			String detalhe = detalheTesteRastreio(alvo, teste);
			ObjetoJson.Builder extraBuilder = extraBaseRastreio(alvo, alvoValidado, teste)
					.put("escolhaPendente", true)
					.put("habilidade", habilidade.get().codigo());
			String idDecisao = "RASTREAR_HABILIDADE_" + (proximoIdDecisao++);
			final TestePericia testeOriginal = teste;
			List<Integer> indiceSucessos = new ArrayList<>();
			List<FaceDado> faces = teste.rolagem().dados();
			for (int i = 0; i < faces.size(); i++) {
				if (faces.get(i).sucesso()) {
					indiceSucessos.add(i);
				}
			}
			abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
					"Habilidade do capitão " + habilidade.get().codigo() + ": obrigar o alvo pirata " + alvo
							+ " a repetir os " + indiceSucessos.size() + " dado(s) bem-sucedido(s) uma vez?",
					List.of(OPCAO_USAR_HABILIDADE, OPCAO_NAO_USAR), opcao -> {
						TestePericia testeFinal = testeOriginal;
						if (OPCAO_USAR_HABILIDADE.equals(opcao)) {
							TestePericia repetido = repetirTesteComNovoId(ArmasEspeciais.repetirDados(
									testeOriginal, indiceSucessos, dado));
							testesPericia.add(repetido);
							testeFinal = repetido;
							String detalheHab = "Habilidade do capitão "
									+ HabilidadeCapitao.REPETIR_SUCESSOS_RASTREAR_PIRATAS
									+ ": dados bem-sucedidos repetidos (" + indiceSucessos.size() + "/"
									+ testeOriginal.quantidadeDados() + "; " + repetido.sucessos()
									+ " sucesso(s))";
							registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalheHab);
							registrarMensagemPrivada(jogadorId, detalheHab);
						}
						concluirRastreio(jogadorId, alvo, alvoValidado, testeFinal);
					}, null), this::avancarTurnoSeSemAcoes);
			return new ResultadoAcao(detalhe, extraBuilder.build(), false);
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
		Missao missaoRastreio = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.RASTREAR_NO_MAR);
		if (missaoRastreio != null) {
			PosicaoNavio posicaoAtual = posicoesNavios.get(jogadorId);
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
			} else if (EfeitoCarta.SIGA_O_CAMINHO.equals(missaoRastreio.detalhes().efeito().codigo())
					&& sucesso && alvoValidado != null
					&& alvoValidado.tipo() == TipoAlvoRastreio.JOGADOR
					&& alvoEhPirata(alvoValidado.identificador())) {
				ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missaoRastreio, jogadorId,
						missaoRastreio.detalhes().recompensaOuro());
				preencherConclusaoMissao(extraBuilder, missaoRastreio, resultado, jogadorId);
				detalhe += "; missão " + missaoRastreio.id() + " concluída";
			}
		}
		if (sucesso && alvoValidado != null && alvoValidado.tipo() == TipoAlvoRastreio.MERCADOR) {
			return iniciarEncontroMercador(jogadorId, alvoValidado, teste, detalhe, extraBuilder);
		}
		ObjetoJson extra = extraBuilder.build();
		if (sucesso) {
			Optional<JanelaSuspensao> suspensao = alvoValidado != null
					&& (alvoValidado.tipo() == TipoAlvoRastreio.JOGADOR || alvoValidado.tipo() == TipoAlvoRastreio.NPC)
							? ganchos.aoRastrearAlvo(this, jogadorId, teste, alvoValidado.identificador(),
									alvoValidado.tipo() == TipoAlvoRastreio.NPC)
							: ganchos.aoRastrear(this, jogadorId, teste);
			if (suspensao.isPresent()) {
				abrirJanelaSuspensao(suspensao.get(), this::avancarTurnoSeSemAcoes);
			} else if ((combateAtual == null || combateAtual.encerrado()) && alvoValidado != null
					&& (alvoValidado.tipo() == TipoAlvoRastreio.JOGADOR
							|| alvoValidado.tipo() == TipoAlvoRastreio.NPC)) {
				abrirCombateInterno(jogadorId, alvoValidado.identificador(), this::avancarTurnoSeSemAcoes);
			}
		}
		return new ResultadoAcao(detalhe, extra, false);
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
		boolean provisoriaAplicavel = nacionalidadeRevelada.isPresent();
		extraBuilder.put("mercador", ObjetoJson.builder()
				.put("id", ficha.id())
				.put("tipo", ficha.tipo().name())
				.put("nacionalidade", nacionalidadeRevelada.map(Enum::name).orElse(Nacao.DESCONHECIDA.name()))
				.put("placeholder", ficha.placeholder() || !ficha.nacionalidadeConhecida())
				.put("provisoriaAplicavel", provisoriaAplicavel)
				.put("zona", zonaId)
				.put("naTrilha", true)
				.build());
		extraBuilder.put("fichaNaTrilha", true);
		if (!provisoriaAplicavel) {
			String detalhe = detalheBase + "; mercador encontrado em " + zonaId
					+ " com ficha em placeholder (sem dados mínimos de nacionalidade); ataque indisponível";
			registrarMensagemPrivada(jogadorId, "Mercador encontrado em " + zonaId
					+ ": ficha em placeholder; conteúdo pendente de confirmação");
			extraBuilder.put("fluxoMercadorPendente", true);
			return new ResultadoAcao(detalhe, extraBuilder.build(), false);
		}
		List<Nacao> opcoesNacionalidade = new ArrayList<>();
		opcoesNacionalidade.add(nacionalidadeRevelada.get());
		if (ficha.nacionalidadeConhecida() && nacaoZona != null && nacaoZona != Nacao.DESCONHECIDA
				&& !opcoesNacionalidade.contains(nacaoZona)) {
			opcoesNacionalidade.add(nacaoZona);
		}
		String detalhe = detalheBase + "; mercador encontrado em " + zonaId + " ("
				+ nacionalidadeRevelada.get().name() + "); ficha segue para a trilha";
		if (opcoesNacionalidade.size() > 1) {
			String idDecisao = "MERCANTE_NACIONALIDADE_" + (proximoIdDecisao++);
			List<String> opcoes = opcoesNacionalidade.stream().map(Enum::name).toList();
			extraBuilder.put("escolhaPendente", true).put("escolhaNacionalidade", true)
					.putStrings("opcoes", opcoes);
			abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
					"Escolher entre a nacionalidade da ficha e a da zona para o mercador em " + zonaId,
					opcoes, opcao -> abrirDecisaoAtaqueMercante(jogadorId, zonaId, ficha,
							Nacao.valueOf(opcao), teste), opcao -> {
					}),
					this::avancarTurnoSeSemAcoes);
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
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
				"Mercador " + ficha.id() + " (" + nacionalidade.name() + ") em " + zonaId
						+ ": atacar ou deixar partir?",
				opcoes, opcao -> {
					if (OPCAO_ATACAR_MERCANTE.equals(opcao)) {
						iniciarAtaqueMercante(jogadorId, zonaId, ficha, nacionalidade);
					} else {
						relatoriosAtaqueMercante.remove(jogadorId);
						tabuleiro.devolverMercadorRevelado(zonaId, ficha, nacionalidade);
						String detalhe = "Mercador " + ficha.id() + " deixado partir em " + zonaId
								+ "; ficha revelada permanece na zona";
						registrarEventoPublico(jogadorId, "MERCANTE", detalhe);
						registrarMensagemPrivada(jogadorId, detalhe);
					}
				}, opcao -> {
					if (OPCAO_ATACAR_MERCANTE.equals(opcao)) {
						validarAtaqueMercantePossivel(jogadorId);
					}
				}), this::avancarTurnoSeSemAcoes);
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
		boolean excecaoDataProibida = missaoAtaque != null
				&& EfeitoCarta.DATA_PROIBIDA.equals(missaoAtaque.detalhes().efeito().codigo());
		int nivelRecompensa = excecaoDataProibida ? 0
				: adicionarRecompensa(jogadorId, nacionalidade, 1, "ATAQUE_MERCANTE");
		TestePericia teste = executarTestePericiaCriterio(jogadorId, Pericia.NAVEGACAO,
				CONTEXTO_ATAQUE_MERCANTE, TestePericia.Criterio.QUANTIDADE_SUCESSOS);
		int sucessos = teste.sucessos();
		int falhas = Math.max(0, teste.quantidadeDados() - teste.sucessos());
		AtaqueMercante ataque = new AtaqueMercante(jogadorId, zonaId, ficha, nacionalidade, cartas, teste, sucessos,
				falhas);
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
		if (cartas.isEmpty() || ataque.teste.quantidadeDados() == 0) {
			continuarConversaoArmasAtaqueMercante(ataque);
			return;
		}
		List<String> opcoes = new ArrayList<>(cartas);
		opcoes.add(OPCAO_NAO_USAR);
		List<Integer> indices = java.util.stream.IntStream.range(0, ataque.teste.quantidadeDados())
				.boxed().toList();
		String id = "MERCANTE_GLORIA_NAVEGACAO_" + (proximoIdDecisao++);
		abrirJanelaSuspensao(new JanelaSuspensao(id, ataque.jogadorId,
				"Usar Rerrolar navegação? Selecione os dados a repetir (nenhum selecionado = todos).",
				opcoes, indices, (opcao, dados) -> {
					if (!OPCAO_NAO_USAR.equals(opcao)) {
						Carta carta = preparacao.removerCartaGloria(ataque.jogadorId, opcao).orElseThrow(
								() -> new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
										"Carta de glória não pertence ao jogador: " + opcao));
						List<Integer> escolhidos = dados.isEmpty() ? indices : dados;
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
				}, opcao -> {
					if (!opcoes.contains(opcao)) {
						throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
								"Opção inválida para rerrolagem de navegação: " + opcao);
					}
					if (!OPCAO_NAO_USAR.equals(opcao)
							&& preparacao.cartasGloria(ataque.jogadorId).stream()
									.noneMatch(carta -> carta.id().equals(opcao))) {
						throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
								"Carta de glória não pertence ao jogador: " + opcao);
					}
				}), this::avancarTurnoSeSemAcoes);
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
					return (EfeitoCarta.RERROLAR_NAVEGACAO.equals(gloria.efeitoCodigo())
							|| (contexto == ContextoUso.COMBATE_NAVAL
									&& EfeitoCarta.RERROLAR_CANHAO.equals(gloria.efeitoCodigo())))
							&& gloria.efeitoProvisorioAplicavel()
							&& gloria.podeSerUsadaEm(contexto);
				})
				.map(Carta::id).toList();
	}

	private void registrarRerrolagemGloria(String jogadorId, Carta carta, TestePericia teste,
			List<Integer> indices) {
		Gloria gloria = new Gloria(carta);
		ObjetoJson extra = ObjetoJson.builder().put("teste", teste.paraJson())
				.put("dadosRepetidos", inteirosJson(indices)).build();
		String detalhe = carta.detalhes().nome() + ": " + indices.size() + " dado(s) repetido(s), "
				+ teste.sucessos() + " sucesso(s)";
		registrarResolucaoGloria(jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
		usosGloria.add(new UsoGloria(jogadorId, carta, gloria.efeitoCodigo(), detalhe, extra));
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
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, ataque.jogadorId,
				"Conversão de falha em sucesso com arma especial (falhas restantes: " + ataque.falhasRestantes
						+ ")",
				opcoes, opcao -> {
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
				}), this::avancarTurnoSeSemAcoes);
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
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, ataque.jogadorId,
				"Navegação: usar um sucesso para alterar a carga (sucessos restantes: " + ataque.sucessosRestantes
						+ "); reveladas: " + resumoCartasAtaque(ataque),
				opcoes, opcao -> {
					if (OPCAO_PARAR.equals(opcao)) {
						ataque.sucessosRestantes = 0;
						resolverAtaqueMercante(ataque);
						return;
					}
					aplicarOperacaoCarga(ataque, opcao);
					ataque.sucessosRestantes--;
					iniciarGastoSucessosAtaqueMercante(ataque);
				}, opcao -> validarOperacaoCarga(ataque, opcao)), this::avancarTurnoSeSemAcoes);
	}

	private void validarOperacaoCarga(AtaqueMercante ataque, String opcao) {
		if (OPCAO_ADICIONAR_CARGA.equals(opcao) || opcao.startsWith(OPCAO_TROCAR_CARGA)) {
			if (!podeAlterarCargaComNovaCarta()) {
				throw new RegraJogoException(RegraJogoException.OPERACAO_CARGA_INVALIDA,
						"Não há carta de carga com dados provisórios disponível para esta operação");
			}
		}
		if (opcao.startsWith(OPCAO_DESCARTAR_CARGA) || opcao.startsWith(OPCAO_TROCAR_CARGA)) {
			String idCarta = extrairIdCartaOperacao(opcao);
			if (idCarta == null || ataque.cartas.stream().noneMatch(carta -> carta.id().equals(idCarta))) {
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
		for (Carta carta : preparacao.cartasGloria(ataque.jogadorId)) {
			Gloria gloria = new Gloria(carta);
			if (!gloria.efeitoProvisorioAplicavel() || !gloria.podeSerUsadaEm(ContextoUso.ATAQUE_MERCANTE)) {
				continue;
			}
			switch (gloria.efeitoCodigo()) {
				case EfeitoCarta.REPAROS_EMERGENCIAIS, EfeitoCarta.RERROLAR_CANHAO, EfeitoCarta.TIRO_FROUXO -> {
					for (LocalImpacto local : LocalImpacto.values()) {
						if (disponiveis.getOrDefault(local, 0)
								> ataque.impactosCancelados.getOrDefault(local, 0)) {
							opcoes.add(carta.id() + "@" + local.name());
						}
					}
				}
				case EfeitoCarta.EVITAR_ABORDAGEM, EfeitoCarta.RAJADA_DE_VENTO -> {
					if (fugas > 0) {
						opcoes.add(carta.id() + "@FUGA");
					}
				}
				default -> {
				}
			}
		}
		if (opcoes.size() == 1) {
			ataque.janelaGloriaIconesConcluida = true;
			return false;
		}
		String id = "MERCANTE_GLORIA_ICONES_" + (proximoIdDecisao++);
		String descricao = "Escolha uma carta e o ícone a cancelar, ou continue sem usar carta. "
				+ "Impactos cancelados: " + ataque.impactosCancelados + "; fugas canceladas: "
				+ ataque.fugasCanceladas;
		abrirJanelaSuspensao(new JanelaSuspensao(id, ataque.jogadorId, descricao, opcoes, opcao -> {
			if (OPCAO_NAO_USAR.equals(opcao)) {
				ataque.janelaGloriaIconesConcluida = true;
			} else {
				int separador = opcao.indexOf('@');
				String cartaId = opcao.substring(0, separador);
				String alvo = opcao.substring(separador + 1);
				Carta carta = preparacao.removerCartaGloria(ataque.jogadorId, cartaId).orElseThrow(
						() -> new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
								"Carta de glória não pertence ao jogador: " + cartaId));
				if ("FUGA".equals(alvo)) {
					ataque.fugasCanceladas++;
				} else {
					ataque.impactosCancelados.merge(LocalImpacto.valueOf(alvo), 1, Integer::sum);
				}
				Gloria gloria = new Gloria(carta);
				String detalhe = "Ícone de " + alvo + " cancelado no ataque mercante";
				ObjetoJson extra = ObjetoJson.builder().put("iconeCancelado", alvo).build();
				registrarResolucaoGloria(ataque.jogadorId, gloria, new ResultadoEfeitoGloria(false, detalhe, extra));
				usosGloria.add(new UsoGloria(ataque.jogadorId, carta, gloria.efeitoCodigo(), detalhe, extra));
				descartarCartaGloria(ataque.jogadorId, carta);
			}
			resolverAtaqueMercante(ataque);
		}, opcao -> {
			if (!opcoes.contains(opcao)) {
				throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
						"Opção inválida para cancelar ícone: " + opcao);
			}
			if (!OPCAO_NAO_USAR.equals(opcao)) {
				String cartaId = opcao.substring(0, opcao.indexOf('@'));
				if (preparacao.cartasGloria(ataque.jogadorId).stream()
						.noneMatch(carta -> carta.id().equals(cartaId))) {
					throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
							"Carta de glória não pertence ao jogador: " + cartaId);
				}
			}
		}), this::avancarTurnoSeSemAcoes);
		return true;
	}

	private void resolverAtaqueMercante(AtaqueMercante ataque) {
		if (ataque != ataqueMercante) {
			return;
		}
		String jogadorId = ataque.jogadorId;
		if (ataque.resolucao == null) {
			if (abrirJanelaGloriaIconesMercante(ataque)) {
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
				definirDano(jogadorId, entrada.getKey(), danoDe(jogadorId, entrada.getKey()) + entrada.getValue());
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
			int espacoLivre = Math.max(0, capacidadeDeCarga(jogadorId) - cargaDe(jogadorId).size());
			if (ataque.escolhaCargasMantidas == null && espacoLivre > 0
					&& ataque.cartas.size() > espacoLivre) {
				List<String> opcoes = opcoesSelecaoCargasAtaque(ataque, espacoLivre);
				String idDecisao = "MERCANTE_MANTER_CARGA_" + (proximoIdDecisao++);
				abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
						"Capacidade restante: " + espacoLivre + " carta(s). Escolha quais cargas do saque manter",
						opcoes, opcao -> {
							ataque.escolhaCargasMantidas = List.of(opcao
									.substring(OPCAO_MANTER_CARGAS.length()).split(","));
							resolverAtaqueMercante(ataque);
						}), this::avancarTurnoSeSemAcoes);
				return;
			}
		}
		ataqueMercante = null;
		Missao missaoAtaque = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.ATAQUE_MERCANTE);
		boolean excecaoDataProibida = missaoAtaque != null
				&& EfeitoCarta.DATA_PROIBIDA.equals(missaoAtaque.detalhes().efeito().codigo());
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
			int capacidade = capacidadeDeCarga(jogadorId);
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
		if (missaoBonus != null) {
			String efeitoMissao = missaoBonus.detalhes().efeito().codigo();
			if (EfeitoCarta.MERCADORES_FRANCESES_DEVEM_MORRER.equals(efeitoMissao)
					&& ataque.nacionalidade == Nacao.FRANCA) {
				bonusMissao += missaoBonus.parametroInteiro("bonus-por-evento", 5);
			}
			Nacao corsaria = nacaoCorsaria(missaoBonus);
			if (corsaria != null && ataque.nacionalidade != corsaria) {
				bonusMissao += missaoBonus.parametroInteiro("bonus-ouro", 0);
			}
		}
		int bonusZona = sucesso && ataque.nacionalidade == Nacao.ESPANHA
				&& zonaOficial(ZONA_SAN_JUAN) && ZONA_SAN_JUAN.equals(ataque.zonaId) ? 3 : 0;
		if (bonusMissao > 0 || bonusZona > 0) {
			definirOuro(jogadorId, ouroDe(jogadorId) + bonusMissao + bonusZona);
		}
		if (missaoBonus != null
				&& EfeitoCarta.MERCADORES_FRANCESES_DEVEM_MORRER.equals(missaoBonus.detalhes().efeito().codigo())
				&& ataque.nacionalidade == Nacao.FRANCA) {
			int eventos = incrementarContadorMissao(jogadorId, missaoBonus.id());
			int necessarios = missaoBonus.parametroInteiro("eventos-necessarios", 3);
			if (eventos >= necessarios) {
				aplicarConclusaoMissao(missaoBonus, jogadorId, 0);
			}
		}
		if (sucesso && ouroRecebido >= 12 && !excecaoDataProibida) {
			concederGloriaPublica(jogadorId, MotivoGloria.SAQUE_MERCANTE);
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
			relatoriosAtaqueMercante.remove(jogadorId);
		} else {
			relatoriosAtaqueMercante.put(jogadorId, relatorioAtaqueMercanteJson(jogadorId, ataque, navio,
					impactos, fuga, manobrabilidade, ouroSaque, ouroRecebido, locaisDestruidos, cargasPerdidas,
					detalhe.toString()));
		}
		repararCanhaoAlanMacCall(jogadorId);
		versao++;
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
				.build();
		String estadoFicha = "Ficha de Mercador devolvida virada para baixo à trilha";
		return ObjetoJson.builder()
				.put("jogador", jogadorId)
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
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
		if (atividade == null) {
			if (turnoAtual.acaoPortoUtilizada()) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_LIMITE,
						"Já foi realizada uma ação de porto neste turno");
			}
			abrirAcaoPorto(jogadorId, posicao);
			turnoAtual.registrarAcaoPorto();
			turnoAtual.consumirAcao();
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
		return switch (atividade) {
			case AcaoPorto.ATIVIDADE_VENDER -> executarVendaPorto(jogadorId, sequencia, comando, posicao);
			case AcaoPorto.ATIVIDADE_COMPRAR -> executarCompraPorto(jogadorId, sequencia, comando, posicao);
			case AcaoPorto.ATIVIDADE_ESTALEIRO -> executarEstaleiro(jogadorId, sequencia, comando, posicao);
			case AcaoPorto.ATIVIDADE_RECRUTAR -> executarRecrutamento(jogadorId, sequencia, comando, posicao);
			case AcaoPorto.ATIVIDADE_MISSAO -> executarMissaoPorto(jogadorId, sequencia, comando, posicao);
			case AcaoPorto.ATIVIDADE_RUMOR -> executarRumorPorto(jogadorId, sequencia, comando, posicao);
			case AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR -> executarInvestigarRumorPorto(jogadorId, sequencia, comando,
					posicao);
			case AcaoPorto.ATIVIDADE_ESPECIALISTA -> executarEspecialistaPorto(jogadorId, sequencia, comando, posicao);
			case AcaoPorto.ATIVIDADE_ENTERRAR_OURO -> executarEnterroOuro(jogadorId, sequencia, comando, posicao);
			default -> throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Atividade de porto desconhecida: " + atividade);
		};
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
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
						"Ouro a bordo insuficiente para depositar nas cavernas: pedido " + quantidade
								+ ", disponível " + aBordo);
			}
			definirOuro(jogadorId, aBordo - quantidade);
			cavernas += quantidade;
			ouroCavernasPorJogador.put(jogadorId, cavernas);
			ouroEnterrado.merge(jogadorId, quantidade, Integer::sum);
		} else {
			if (quantidade > cavernas) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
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
			int enterrado = Math.max(0, ouroEnterrado.getOrDefault(jogadorId, 0) - quantidade);
			if (enterrado == 0) {
				ouroEnterrado.remove(jogadorId);
			} else {
				ouroEnterrado.put(jogadorId, enterrado);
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
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Ouro a bordo insuficiente para esconder no baú: pedido " + quantidade
							+ (taxaZona > 0 ? " + taxa " + taxaZona : "") + ", disponível " + aBordo);
		}
		int total = ouroEnterrado.getOrDefault(jogadorId, 0) + quantidade;
		ouroEnterrado.put(jogadorId, total);
		definirOuro(jogadorId, aBordo - quantidade - taxaZona);
		acumularOuroQualquerPorto.remove(jogadorId);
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
			preparacao.descartarCartaCarga(cartaCargaPorId(item.id()));
		}
		acaoPortoAtual = null;
		recrutamentoPendente = null;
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
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("porto", acaoPortoAtual.portoId())
				.put("zona", acaoPortoAtual.zonaId());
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
			vendidas.add(carga);
		}
		String mercadoriaDemanda = mercadoriaDaFicha(tabuleiro.demandaDe(portoId));
		int bonusCasamento = aplicaCasamento ? casamento.rumor().parametroInteiro("bonus-ouro", 0) : 0;
		String excecaoCasamento = aplicaCasamento ? casamento.rumor().metadado("excecao") : "";
		Missao missaoVenda = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.VENDA);
		String efeitoVenda = missaoVenda == null ? "" : missaoVenda.detalhes().efeito().codigo();
		boolean peritoAtivo = EfeitoCarta.O_PERITO.equals(efeitoVenda)
				&& portoId.equals(missaoVenda.detalhes().local());
		boolean contratadorAtivo = EfeitoCarta.CONTRATADOR_DE_NAVIO.equals(efeitoVenda)
				&& portoId.equals(missaoVenda.detalhes().local());
		int bonusRumorTotal = 0;
		int emDemanda = 0;
		int total = 0;
		Rumor donaldo = rumorVisivelPorEfeito(jogadorId, EfeitoCarta.DONALDO_DOZE_BOLSOS);
		TestePericia testeDonaldo = null;
		int bonusDonaldo = 0;
		String cargaPerdidaDonaldo = "";
		boolean donaldoEscolhaPendente = false;
		List<String> donaldoOpcoes = List.of();
		int bonusMissaoVenda = 0;
		int bonusAcucarTotal = 0;
		int bonusAcucarPorCarta = habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR)
				.map(habilidade -> Math.max(0, habilidade.parametroInteiro("ouroExtraPorAcucar", 1)))
				.orElse(0);
		boolean peritoConcluido = false;
		boolean contratadorConcluido = false;
		List<ValorJson> detalhesVenda = new ArrayList<>();
		for (Carga carga : vendidas) {
			boolean elegivelPerito = peritoAtivo
					&& "ESPECIARIAS".equalsIgnoreCase(carga.mercadoria())
					&& missaoVenda.metadado("origem-carga").equals(origemCarga(jogadorId, carga.id()));
			boolean madeiraContratador = contratadorAtivo
					&& "MADEIRA".equalsIgnoreCase(carga.mercadoria());
			boolean casaDemanda = !elegivelPerito && !mercadoriaDemanda.isEmpty()
					&& mercadoriaDemanda.equalsIgnoreCase(carga.mercadoria());
			int preco;
			if (elegivelPerito) {
				preco = missaoVenda.parametroInteiro("valor-por-carta", 9);
				peritoConcluido = true;
			} else {
				if (casaDemanda && jogadorNaZona(jogadorId, ZONA_HAVANA) && !ehPirata(jogadorId)) {
					preco = 7;
				} else {
					preco = RegrasComercioPorto.precoVendaBase(casaDemanda);
				}
				if (!casaDemanda && jogadorNaZona(jogadorId, ZONA_NASSAU)) {
					preco = Math.min(preco, 2);
				}
			}
			int bonusCarga = bonusCasamento > 0
					&& !mercadoriaIsenta(carga.mercadoria(), excecaoCasamento) ? bonusCasamento : 0;
			preco += bonusCarga;
			bonusRumorTotal += bonusCarga;
			int bonusMissaoCarga = 0;
			if (madeiraContratador) {
				bonusMissaoCarga = missaoVenda.parametroInteiro("bonus-por-carta", 0);
				preco += bonusMissaoCarga;
				bonusMissaoVenda += bonusMissaoCarga;
				contratadorConcluido = true;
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
		List<Carga> restantes = new ArrayList<>();
		for (Carga carga : cargaDe(jogadorId)) {
			if (!vendidasIds.contains(carga.id())) {
				restantes.add(carga);
			}
		}
		definirCarga(jogadorId, restantes);
		int bonusContrabando = 0;
		Integer sucessosContrabando = bonusContrabandoPorJogador.remove(jogadorId);
		if (sucessosContrabando != null && sucessosContrabando > 0) {
			bonusContrabando = 2 * sucessosContrabando * vendidas.size();
			total += bonusContrabando;
		}
		if (donaldo != null) {
			testeDonaldo = executarTestePericia(jogadorId, Pericia.INFLUENCIA, "RUMOR:" + donaldo.id());
			if (testeDonaldo.sucesso()) {
				bonusDonaldo = Math.max(0, testeDonaldo.sucessos());
				total += bonusDonaldo;
			}
		}
		int ouroDepois = ouroDe(jogadorId) + total;
		definirOuro(jogadorId, ouroDepois);
		for (Carga carga : vendidas) {
			preparacao.descartarCartaCarga(cartaCargaPorId(carga.id()));
			removerOrigemCarga(jogadorId, carga.id());
		}
		if (testeDonaldo != null && !testeDonaldo.sucesso()) {
			List<Carga> cargasRestantes = cargaDe(jogadorId);
			if (cargasRestantes.size() == 1) {
				Carga perdida = cargasRestantes.get(0);
				definirCarga(jogadorId, List.of());
				if (preparacao != null) {
					preparacao.descartarCartaCarga(cartaCargaPorId(perdida.id()));
				}
				cargaPerdidaDonaldo = perdida.id();
				registrarMensagemPrivada(jogadorId,
						"Donaldo Doze Bolsos: falha no teste de Influência; carga perdida " + perdida.id());
			} else if (!cargasRestantes.isEmpty()) {
				donaldoOpcoes = cargasRestantes.stream().map(Carga::id).toList();
				donaldoEscolhaPendente = true;
				String idDecisao = "DONALDO_CARGA_" + (proximoIdDecisao++);
				abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
						"Donaldo Doze Bolsos: falha no teste de Influência; escolha uma carga para perder",
						donaldoOpcoes, opcao -> perderCargaDonaldo(jogadorId, donaldo.id(), opcao)),
						this::avancarTurnoSeSemAcoes);
			}
		}
		boolean missaoVendaConcluida = false;
		if (missaoVenda != null && (peritoConcluido || contratadorConcluido)) {
			aplicarConclusaoMissao(missaoVenda, jogadorId, 0);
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
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_VENDER)
				.put("cargasVendidas", ListaJson.of(detalhesVenda.toArray(ValorJson[]::new)))
				.put("totalOuros", BigDecimal.valueOf(total))
				.put("cartasEmDemanda", BigDecimal.valueOf(emDemanda))
				.put("bonusRumor", BigDecimal.valueOf(bonusRumorTotal))
				.put("gloriaGanha", gloriaGanha)
				.put("demandaTrocada", demandaTrocada)
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		if (bonusMissaoVenda > 0) {
			extraBuilder.put("bonusMissao", BigDecimal.valueOf(bonusMissaoVenda));
		}
		if (bonusContrabando > 0) {
			extraBuilder.put("bonusContrabando", BigDecimal.valueOf(bonusContrabando));
		}
		if (bonusAcucarTotal > 0) {
			extraBuilder.put("bonusAcucar", BigDecimal.valueOf(bonusAcucarTotal))
					.put("habilidade", HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR);
		}
		if (missaoVendaConcluida) {
			extraBuilder.put("missao", missaoVenda.id()).put("missaoConcluida", true);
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
		ObjetoJson extra = extraPorto(extraBuilder.build());
		String detalhe = "Vendeu " + vendidas.size() + " carga(s) no porto " + portoId + " (" + total
				+ " ouros)";
		if (bonusRumorTotal > 0) {
			detalhe += " — bônus de casamento: +" + bonusRumorTotal + " ouros";
		}
		if (bonusMissaoVenda > 0) {
			detalhe += " — bônus de missão: +" + bonusMissaoVenda + " ouros";
		}
		if (bonusContrabando > 0) {
			detalhe += " — bônus de contrabando: +" + bonusContrabando + " ouros";
		}
		if (bonusAcucarTotal > 0) {
			detalhe += " — bônus de açúcar: +" + bonusAcucarTotal + " ouros";
		}
		if (missaoVendaConcluida) {
			detalhe += " — missão " + missaoVenda.id() + " concluída";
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
		return new ResultadoAcao(detalhe, extra, false);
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
			preparacao.descartarCartaCarga(cartaCargaPorId(removida.id()));
		}
		registrarMensagemPrivada(jogadorId, "Rumor " + rumorId
				+ " (Donaldo Doze Bolsos): carga perdida " + removida.id());
	}

	private ResultadoAcao executarCompraPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
		String portoId = posicao.portoId();
		if (!acaoPortoAtual.compraEmAndamento()) {
			exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_COMPRAR);
			if (comando.contains("cargas")) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
						"Consulte a oferta antes de escolher as cargas");
			}
			Rumor milhares = efeitoRumorTurnoNoPorto(jogadorId,
					EfeitoCarta.MILHARES_DE_PRODUTOS, portoId);
			int tamanho = milhares != null ? milhares.parametroInteiro("quantidade", 5)
					: tamanhoOfertaCompra(jogadorId, portoId);
			List<AcaoPorto.ItemOferta> oferta = new ArrayList<>(
					montarOfertaCompra(portoId, tamanho, milhares != null));
			AcaoPorto.ItemOferta ofertaExtraIngles = criarOfertaCargaExtraIngles(jogadorId, portoId);
			if (ofertaExtraIngles != null) {
				oferta.add(0, ofertaExtraIngles);
			}
			Carta cargaExtraFrancesa = concederCargaExtraFrancesa(jogadorId, portoId);
			acaoPortoAtual.abrirOferta(oferta);
			return consultaAbertaResultado(portoId, cargaExtraFrancesa,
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
		int capacidadeCarga = capacidadeDeCarga(jogadorId);
		int cargaAtual = cargaDe(jogadorId).size();
		if (cargaAtual + escolhidos.size() > capacidadeCarga) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
					"Carga selecionada excede a capacidade do navio: " + (cargaAtual + escolhidos.size())
							+ " de " + capacidadeCarga + " (já a bordo: " + cargaAtual + ")");
		}
		Map<String, Integer> quantidadeOferta = new LinkedHashMap<>();
		for (AcaoPorto.ItemOferta item : oferta) {
			if (!item.ofertaExtra()) {
				quantidadeOferta.merge(item.mercadoria(), 1, Integer::sum);
			}
		}
		Map<String, Integer> quantidadeCompra = new LinkedHashMap<>();
		for (AcaoPorto.ItemOferta item : escolhidos) {
			if (!item.ofertaExtra()) {
				quantidadeCompra.merge(item.mercadoria(), 1, Integer::sum);
			}
		}
		EfeitoRumorAtivo grandeSuprimento = efeitoRumorAtivo(jogadorId, EfeitoCarta.GRANDE_SUPRIMENTO);
		boolean aplicaGrandeSuprimento = grandeSuprimento != null
				&& portoId.equals(portoDoLocal(grandeSuprimento.rumor().local()));
		int custoGrandeSuprimento = aplicaGrandeSuprimento
				? grandeSuprimento.rumor().parametroInteiro("custo-por-carta", 1) : 0;
		int total = 0;
		int custoExtra = 0;
		int descontoZona = 0;
		int itensNormais = 0;
		String habilidadeExtra = "";
		List<ValorJson> detalhesCompra = new ArrayList<>();
		for (AcaoPorto.ItemOferta item : escolhidos) {
			int qtdOferta = quantidadeOferta.getOrDefault(item.mercadoria(), 0);
			int qtdCompra = quantidadeCompra.getOrDefault(item.mercadoria(), 0);
			int preco;
			if (item.ofertaExtra()) {
				preco = item.custoFixo();
				custoExtra += preco;
				if (habilidadeExtra.isEmpty()) {
					habilidadeExtra = item.habilidade();
				}
			} else {
				preco = aplicaGrandeSuprimento ? custoGrandeSuprimento
						: interpretacaoPreco.precoUnitario(qtdOferta, qtdCompra);
				if (jogadorNaZona(jogadorId, ZONA_NASSAU)) {
					preco = Math.min(preco, 2);
				}
				itensNormais++;
				if (preco > descontoZona) {
					descontoZona = preco;
				}
			}
			total += preco;
			ObjetoJson.Builder detalheItem = ObjetoJson.builder()
					.put("id", item.id())
					.put("mercadoria", item.mercadoria())
					.put("quantidadeNaOferta", BigDecimal.valueOf(qtdOferta))
					.put("quantidadeComprada", BigDecimal.valueOf(qtdCompra))
					.put("precoUnitario", BigDecimal.valueOf(preco));
			if (item.ofertaExtra()) {
				detalheItem.put("ofertaExtra", true).put("habilidade", item.habilidade());
			}
			detalhesCompra.add(detalheItem.build());
		}
		if (jogadorNaZona(jogadorId, ZONA_CARTAGENA) && itensNormais >= 3 && descontoZona > 0) {
			total = Math.max(0, total - descontoZona);
		} else {
			descontoZona = 0;
		}
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (total > disponivel) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Ouro insuficiente para a compra: custo " + total + ", disponível " + disponivel);
		}
		int ouroDepois = debitarOuroNoPorto(jogadorId, total);
		List<Carga> carga = cargaDe(jogadorId);
		for (AcaoPorto.ItemOferta item : escolhidos) {
			carga.add(new Carga(item.id(), item.mercadoria()));
			registrarOrigemCarga(jogadorId, item.id(), portoId);
		}
		definirCarga(jogadorId, carga);
		for (AcaoPorto.ItemOferta item : acaoPortoAtual.fecharOferta()) {
			if (!escolhidosIds.contains(item.id())) {
				preparacao.descartarCartaCarga(cartaCargaPorId(item.id()));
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
		if (!habilidadeExtra.isEmpty()) {
			extraBuilder.put("custoExtra", BigDecimal.valueOf(custoExtra))
					.put("habilidade", habilidadeExtra);
		}
		if (descontoZona > 0) {
			extraBuilder.put("descontoZona", BigDecimal.valueOf(descontoZona))
					.put("efeitoZona", ZONA_CARTAGENA);
		}
		ObjetoJson extra = extraPorto(extraBuilder.build());
		String detalhe = "Comprou " + escolhidos.size() + " carga(s) no porto " + portoId;
		if (total > 0) {
			detalhe += " (" + total + " ouros)";
		}
		if (!habilidadeExtra.isEmpty()) {
			detalhe += " — inclui carga extra da habilidade " + habilidadeExtra;
		}
		return new ResultadoAcao(detalhe, extra, false);
	}

	private AcaoPorto.ItemOferta criarOfertaCargaExtraIngles(String jogadorId, String portoId) {
		Optional<HabilidadeCapitao> habilidade = habilidadeCompraCargaExtraPortoIngles(jogadorId);
		if (habilidade.isEmpty() || !portoDaNacaoHabilidade(portoId, habilidade.get(), Nacao.INGLATERRA)) {
			return null;
		}
		Optional<Carta> carta = preparacao.comprarCartaCarga();
		if (carta.isEmpty()) {
			return null;
		}
		int custo = Math.max(0, habilidade.get().parametroInteiro("custo", 1));
		String mercadoria = preparacao.catalogo().mercadoriaDaCarta(carta.get().id()).orElse("");
		registrarMensagemPrivada(jogadorId, "Habilidade do capitão " + habilidade.get().codigo()
				+ ": oferta de carga extra por " + custo + " ouro(s) antes das compras normais");
		return new AcaoPorto.ItemOferta(carta.get().id(), mercadoria, custo, habilidade.get().codigo());
	}

	private Carta concederCargaExtraFrancesa(String jogadorId, String portoId) {
		Optional<HabilidadeCapitao> habilidade = habilidadeCargaExtraPortoFrances(jogadorId);
		if (habilidade.isEmpty() || !portoDaNacaoHabilidade(portoId, habilidade.get(), Nacao.FRANCA)) {
			return null;
		}
		List<Carga> carga = new ArrayList<>(cargaDe(jogadorId));
		if (carga.size() >= capacidadeDeCarga(jogadorId)) {
			registrarMensagemPrivada(jogadorId, "Habilidade do capitão " + habilidade.get().codigo()
					+ ": sem espaço livre no porão para a carta de carga extra");
			return null;
		}
		Optional<Carta> carta = preparacao.comprarCartaCarga();
		if (carta.isEmpty()) {
			registrarMensagemPrivada(jogadorId, "Habilidade do capitão " + habilidade.get().codigo()
					+ ": baralho de carga esgotado para a carta extra");
			return null;
		}
		String mercadoria = preparacao.catalogo().mercadoriaDaCarta(carta.get().id()).orElse("");
		carga.add(new Carga(carta.get().id(), mercadoria));
		definirCarga(jogadorId, carga);
		registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO",
				"Habilidade do capitão " + habilidade.get().codigo() + ": carta de carga extra recebida em "
						+ portoId + " (" + carta.get().id() + ")");
		registrarMensagemPrivada(jogadorId,
				"Habilidade do capitão " + habilidade.get().codigo() + ": carta de carga extra recebida ("
						+ carta.get().id() + ", " + mercadoria + ")");
		return carta.get();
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
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Ouro insuficiente para rerrolar a oferta: custo " + custo);
		}
		debitarOuroNoPorto(jogadorId, custo);
		for (AcaoPorto.ItemOferta item : acaoPortoAtual.fecharOferta()) {
			preparacao.descartarCartaCarga(cartaCargaPorId(item.id()));
		}
		List<AcaoPorto.ItemOferta> nova = montarOfertaCompra(portoId, 6);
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
		return consultaAbertaResultado(portoId, null);
	}

	private ResultadoAcao consultaAbertaResultado(String portoId, Carta cargaExtraFrancesa) {
		return consultaAbertaResultado(portoId, cargaExtraFrancesa, "");
	}

	private ResultadoAcao consultaAbertaResultado(String portoId, Carta cargaExtraFrancesa,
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
		if (cargaExtraFrancesa != null) {
			extraBuilder.put("cargaExtra", ObjetoJson.builder()
					.put("id", cargaExtraFrancesa.id())
					.put("mercadoria", preparacao.catalogo().mercadoriaDaCarta(cargaExtraFrancesa.id())
							.orElse(""))
					.put("habilidade", HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR)
					.build())
					.put("habilidade", HabilidadeCapitao.CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR);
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
			if (!item.ofertaExtra()) {
				quantidade.merge(item.mercadoria(), 1, Integer::sum);
			}
		}
		List<ValorJson> valores = new ArrayList<>(oferta.size());
		for (AcaoPorto.ItemOferta item : oferta) {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("id", item.id())
					.put("mercadoria", item.mercadoria());
			if (item.ofertaExtra()) {
				builder.put("quantidadeNaOferta", BigDecimal.ONE)
						.put("custo", BigDecimal.valueOf(item.custoFixo()))
						.put("habilidade", item.habilidade());
			} else {
				builder.put("quantidadeNaOferta",
						BigDecimal.valueOf(quantidade.getOrDefault(item.mercadoria(), 0)));
			}
			valores.add(builder.build());
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private ObjetoJson acaoPortoPrivadoJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("porto", acaoPortoAtual.portoId())
				.put("zona", acaoPortoAtual.zonaId())
				.putStrings("atividadesUtilizadas", acaoPortoAtual.atividadesUtilizadas())
				.put("pontosReparoGratuitosUtilizados",
						BigDecimal.valueOf(acaoPortoAtual.pontosReparoGratuitosUtilizados()))
				.put("vendasBloqueadas", acaoPortoAtual.vendasBloqueadas())
				.put("compraEmAndamento", acaoPortoAtual.compraEmAndamento())
				.put("interpretacaoPreco", interpretacaoPreco.name());
		if (acaoPortoAtual.compraEmAndamento()) {
			builder.put("oferta", ofertaJson(acaoPortoAtual.ofertaAberta().orElse(List.of())));
		}
		return builder.build();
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
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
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
		definirTripulacaoAtual(jogadorId, tripulacaoDepois);
		limparDanos(jogadorId);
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
		Optional<HabilidadeCapitao> habilidadeReparo = habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES);
		if (efeitoZona.isEmpty() && habilidadeReparo.isPresent()) {
			Porto porto = tabuleiro == null ? null : tabuleiro.porto(acaoPortoAtual.portoId());
			Nacao nacaoAlvo = nacaoHabilidade(habilidadeReparo.get().parametro("nacao"));
			int gratuitos = Math.max(0, habilidadeReparo.get().parametroInteiro("pontos", 1));
			int gratuitosRestantes = Math.max(0,
					gratuitos - acaoPortoAtual.pontosReparoGratuitosUtilizados());
			if (porto != null && nacaoAlvo != null && porto.nacao() == nacaoAlvo
					&& gratuitosRestantes > 0) {
				pontosGratuitos = Math.min(pontos, gratuitosRestantes);
				custo = RegrasEstaleiro.custoReparo(pontos, pontosGratuitos);
				habilidadeAplicada = habilidadeReparo.get().codigo();
			}
		}
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (disponivel < custo) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Ouro insuficiente para reparar " + pontos + " ponto(s): custo " + custo + ", disponível "
							+ disponivel);
		}
		definirDano(jogadorId, local, danoAtual - pontos);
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
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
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
			Optional<HabilidadeCapitao> habilidadeModificacao = habilidadeProvisoria(jogadorId,
					HabilidadeCapitao.MODIFICACOES_POR_UM_OURO);
			if (habilidadeModificacao.isPresent()) {
				custo = RegrasEstaleiro.custoModificacao(
						habilidadeModificacao.get().parametroInteiro("custo", 1));
				habilidadeAplicada = habilidadeModificacao.get().codigo();
			} else if (possuiBeneficioMissao(jogadorId, EfeitoCarta.INTIMIDAR_ESTALEIRO)) {
				custo = RegrasEstaleiro.custoModificacao(1);
				habilidadeAplicada = EfeitoCarta.INTIMIDAR_ESTALEIRO;
			} else if (naviosBaratos != null) {
				custo = RegrasEstaleiro.custoModificacao(
						naviosBaratos.parametroInteiro("custo-modificacao", 1));
				naviosBaratosAplicado = true;
			}
		}
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (disponivel < custo) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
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
		if (!modificacoesDe(jogadorId).contains(TipoModificacao.CASCO_REFORCADO)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_INDISPONIVEL,
					"O jogador não possui a modificação Casco reforçado");
		}
		if (parametroInteiroModificacao(TipoModificacao.CASCO_REFORCADO, "absorve-impacto", 0) <= 0) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_PENDENTE,
					"Regra do Casco reforçado ainda não confirmada no catálogo");
		}
		if (cascoReforcadoAtivo(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MODIFICACAO_INDISPONIVEL,
					"O Casco reforçado já está ativo");
		}
		int custo = custoReativacaoCasco();
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (disponivel < custo) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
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
				.put("modificacao", TipoModificacao.CASCO_REFORCADO.name())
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
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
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
			Capitao capitao = preparacao.capitao(jogadorId);
			int valorPericia = capitao == null ? 0 : capitao.valor(Pericia.LIDERANCA);
			List<TestePericia.Modificador> modificadores = ganchos.modificadoresTeste(this, jogadorId,
					Pericia.LIDERANCA, AcaoPorto.ATIVIDADE_RECRUTAR);
			String idTeste = "T" + (proximoTesteId++);
			teste = TestePericia.executar(idTeste, jogadorId, Pericia.LIDERANCA, valorPericia,
					modificadores, TestePericia.Criterio.SUCESSO, AcaoPorto.ATIVIDADE_RECRUTAR, dado);
			testesPericia.add(teste);
			sucesso = teste.sucesso();
		}
		int contratados = 0;
		int custo = 0;
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		if (sucesso) {
			contratados = faltantes;
			if (contratados > 0) {
				definirTripulacaoAtual(jogadorId, capacidade);
				sincronizarDanoTripulacao(jogadorId);
			}
		} else if (gratuitoZona) {
			contratados = faltantes;
			if (contratados > 0) {
				definirTripulacaoAtual(jogadorId, capacidade);
				sincronizarDanoTripulacao(jogadorId);
			}
		} else if (solicitados > 0) {
			int custoUnitario = RegrasEstaleiro.CUSTO_RECRUTAMENTO_POR_TRIPULANTE;
			contratados = Math.min(solicitados, disponivel / custoUnitario);
			custo = RegrasEstaleiro.custoRecrutamento(contratados);
			if (contratados > 0) {
				definirTripulacaoAtual(jogadorId, atual + contratados);
				sincronizarDanoTripulacao(jogadorId);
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
			Capitao capitao = preparacao.capitao(jogadorId);
			int valorPericia = capitao == null ? 0 : capitao.valor(Pericia.LIDERANCA);
			List<TestePericia.Modificador> modificadores = ganchos.modificadoresTeste(this, jogadorId,
					Pericia.LIDERANCA, AcaoPorto.ATIVIDADE_RECRUTAR);
			String idTeste = "T" + (proximoTesteId++);
			teste = TestePericia.executar(idTeste, jogadorId, Pericia.LIDERANCA, valorPericia,
					modificadores, TestePericia.Criterio.SUCESSO, AcaoPorto.ATIVIDADE_RECRUTAR, dado);
			testesPericia.add(teste);
			sucesso = teste.sucesso();
		}
		recrutamentoPendente = new RecrutamentoPendente(jogadorId, posicao.portoId(), teste, sucesso,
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
			extraBuilder.put("efeitoZona", zonaDoPorto(posicao.portoId()));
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
		String detalhe = "Teste de recrutamento em " + posicao.portoId() + ": "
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
				definirTripulacaoAtual(jogadorId, capacidade);
				sincronizarDanoTripulacao(jogadorId);
			}
		} else if (gratuitoZona) {
			contratados = faltantes;
			if (contratados > 0) {
				definirTripulacaoAtual(jogadorId, capacidade);
				sincronizarDanoTripulacao(jogadorId);
			}
		} else if (solicitados > 0) {
			int custoUnitario = RegrasEstaleiro.CUSTO_RECRUTAMENTO_POR_TRIPULANTE;
			contratados = Math.min(solicitados, disponivel / custoUnitario);
			custo = RegrasEstaleiro.custoRecrutamento(contratados);
			if (contratados > 0) {
				definirTripulacaoAtual(jogadorId, atual + contratados);
				sincronizarDanoTripulacao(jogadorId);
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
				carta.isPresent()));
		registrarMensagemPrivada(jogadorId, "Glória +1 (" + motivo.name() + ")"
				+ (carta.isPresent() ? " e carta de glória" : " (sem cartas de glória disponíveis)"));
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
			if (!possuiHabilidadeProvisoria(jogador, HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS)) {
				continue;
			}
			List<Carta> fila = cartasGloriaParaRecolherPorJogador.computeIfAbsent(jogador,
					chave -> new ArrayList<>());
			if (fila.stream().noneMatch(existente -> existente.id().equals(carta.id()))) {
				fila.add(carta);
			}
		}
	}

	private void processarRecolhaGloriaDescartada(String jogadorId) {
		if (!possuiHabilidadeProvisoria(jogadorId, HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS)) {
			return;
		}
		List<Carta> disponiveis = cartasGloriaParaRecolherPorJogador.get(jogadorId);
		if (disponiveis == null || disponiveis.isEmpty() || decisaoPendente != null) {
			return;
		}
		List<Carta> copia = List.copyOf(disponiveis);
		if (copia.size() == 1) {
			coletarCartaGloriaDescartada(jogadorId, copia.get(0));
			return;
		}
		List<String> opcoes = copia.stream().map(Carta::id).toList();
		String idDecisao = "GLORIA_RECOLHA_" + (proximoIdDecisao++);
		registrarMensagemPrivada(jogadorId, "Habilidade do capitão "
				+ HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS
				+ ": cartas de glória descartadas disponíveis para recolha: "
				+ String.join(", ", opcoes));
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
				"Habilidade do capitão " + HabilidadeCapitao.PEGAR_CARTAS_GLORIA_DESCARTADAS
						+ ": escolher qual carta de glória descartada recolher",
				opcoes, opcao -> {
					Carta escolhida = copia.stream().filter(carta -> carta.id().equals(opcao))
							.findFirst().orElse(null);
					if (escolhida != null) {
						coletarCartaGloriaDescartada(jogadorId, escolhida);
					}
				}, null), this::avancarTurnoSeSemAcoes);
	}

	private void coletarCartaGloriaDescartada(String jogadorId, Carta carta) {
		List<Carta> fila = cartasGloriaParaRecolherPorJogador.get(jogadorId);
		if (fila != null) {
			fila.removeIf(existente -> existente.id().equals(carta.id()));
			if (fila.isEmpty()) {
				cartasGloriaParaRecolherPorJogador.remove(jogadorId);
			}
		}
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
		}
		versao++;
	}

	private void abrirDescarteObrigatorioGloria(String jogadorId) {
		List<Carta> mao = preparacao.cartasGloria(jogadorId);
		if (mao.size() <= limiteMaoGloria(jogadorId) || decisaoPendente != null) {
			return;
		}
		List<String> opcoes = mao.stream().map(Carta::id).toList();
		String idDecisao = "DESCARTE_GLORIA_" + (proximoIdDecisao++);
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
				"Mão de glória com " + mao.size() + " cartas: escolher uma para descartar antes de usar qualquer carta",
				opcoes, opcao -> preparacao.removerCartaGloria(jogadorId, opcao).ifPresent(carta -> {
					descartarCartaGloria(jogadorId, carta);
					registrarMensagemPrivada(jogadorId,
							"Carta de glória descartada pelo limite de mão: " + carta.id());
				})), this::avancarTurnoSeSemAcoes);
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

	private List<Carga> cargaDe(String jogadorId) {
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		if (estado == null) {
			return new ArrayList<>();
		}
		ListaJson array = estado.getArray("carga").orElse(null);
		if (array == null) {
			return new ArrayList<>();
		}
		List<Carga> cargas = new ArrayList<>();
		for (ValorJson valor : array.values()) {
			try {
				Carga carga = Carga.deJson(valor);
				if (carga.mercadoria().isEmpty()) {
					carga = new Carga(carga.id(), mercadoriaDaCargaId(carga.id()));
				}
				cargas.add(carga);
			} catch (RuntimeException ignored) {
				// registros de carga inválidos não entram na seleção
			}
		}
		return cargas;
	}

	private void definirCarga(String jogadorId, List<Carga> cargas) {
		List<ValorJson> valores = new ArrayList<>(cargas.size());
		for (Carga carga : cargas) {
			valores.add(carga.paraJson());
		}
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		estado.put("carga", ListaJson.of(valores.toArray(ValorJson[]::new)));
		salvarEstado(jogadorId, estado);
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
		boolean tinhaCasco = modificacoesDe(jogadorId).contains(TipoModificacao.CASCO_REFORCADO);
		boolean temCasco = mods.contains(TipoModificacao.CASCO_REFORCADO);
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		estado.put("modificacoes", ListaJson.ofStrings(mods.stream().map(Enum::name).toList()));
		if (!temCasco || !tinhaCasco) {
			estado.remove("cascoReforcadoUsado");
		}
		salvarEstado(jogadorId, estado);
	}

	private int parametroInteiroModificacao(TipoModificacao tipo, String chave, int padrao) {
		if (preparacao == null || tipo == null || chave == null) {
			return padrao;
		}
		String valor = preparacao.catalogo().parametrosModificacao(tipo).get(chave);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		try {
			return Integer.parseInt(valor.trim());
		} catch (NumberFormatException e) {
			return padrao;
		}
	}

	private boolean cascoReforcadoAtivo(String jogadorId) {
		if (jogadorId == null || !jogadores.contains(jogadorId)
				|| !modificacoesDe(jogadorId).contains(TipoModificacao.CASCO_REFORCADO)) {
			return false;
		}
		if (parametroInteiroModificacao(TipoModificacao.CASCO_REFORCADO, "absorve-impacto", 0) <= 0) {
			return false;
		}
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		return estado == null || !estado.getBoolean("cascoReforcadoUsado").orElse(false);
	}

	private void definirCascoReforcadoUsado(String jogadorId, boolean usado) {
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		if (usado) {
			estado.put("cascoReforcadoUsado", new BooleanoJson(true));
		} else {
			estado.remove("cascoReforcadoUsado");
		}
		salvarEstado(jogadorId, estado);
	}

	private int custoReativacaoCasco() {
		int custo = parametroInteiroModificacao(TipoModificacao.CASCO_REFORCADO, "custo-reativacao",
				TipoModificacao.CUSTO_REATIVACAO_CASCO);
		return RegrasEstaleiro.custoReativarCasco(custo);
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
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		if (estado == null) {
			return 0;
		}
		ObjetoJson danos = estado.getObject("danos").orElse(null);
		if (danos == null) {
			return 0;
		}
		String chave = local.name().toLowerCase(Locale.ROOT);
		Optional<BigDecimal> valor = danos.getNumber(chave);
		if (valor.isEmpty()) {
			valor = danos.getNumber(local.name());
		}
		return valor.map(BigDecimal::intValue).orElse(0);
	}

	private void definirDano(String jogadorId, LocalImpacto local, int pontos) {
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		Map<String, ValorJson> danos = new LinkedHashMap<>();
		ObjetoJson atual = estado.get("danos") instanceof ObjetoJson objeto ? objeto : ObjetoJson.empty();
		for (String chave : atual.keys()) {
			danos.put(chave, atual.get(chave));
		}
		danos.remove(local.name());
		danos.put(local.name().toLowerCase(Locale.ROOT),
				new NumeroJson(BigDecimal.valueOf(Math.max(0, pontos))));
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (Map.Entry<String, ValorJson> entrada : danos.entrySet()) {
			builder.put(entrada.getKey(), entrada.getValue());
		}
		estado.put("danos", builder.build());
		salvarEstado(jogadorId, estado);
	}

	private void limparDanos(String jogadorId) {
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		estado.put("danos", danosZeradosJson());
		salvarEstado(jogadorId, estado);
	}

	private int danoTotalNaoTripulacao(String jogadorId) {
		int total = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local != LocalImpacto.TRIPULACAO) {
				total += danoDe(jogadorId, local);
			}
		}
		return total;
	}

	private int tripulacaoAtualDe(String jogadorId) {
		ObjetoJson estado = estadosPrivados.get(jogadorId);
		if (estado != null) {
			Optional<BigDecimal> valor = estado.getNumber("tripulacaoAtual");
			if (valor.isPresent()) {
				return Math.max(0, valor.get().intValue());
			}
		}
		Navio navio = preparacao == null ? null : preparacao.navio(jogadorId);
		if (navio == null) {
			return 0;
		}
		return Math.max(0, navio.tripulacao() - danoDe(jogadorId, LocalImpacto.TRIPULACAO));
	}

	private void definirTripulacaoAtual(String jogadorId, int tripulacao) {
		Map<String, ValorJson> estado = mapaEstado(jogadorId);
		estado.put("tripulacaoAtual", new NumeroJson(BigDecimal.valueOf(Math.max(0, tripulacao))));
		salvarEstado(jogadorId, estado);
	}

	private void sincronizarDanoTripulacao(String jogadorId) {
		Navio navio = preparacao == null ? null : preparacao.navio(jogadorId);
		if (navio == null) {
			return;
		}
		int dano = Math.max(0, navio.tripulacao() - tripulacaoAtualDe(jogadorId));
		definirDano(jogadorId, LocalImpacto.TRIPULACAO, dano);
	}

	private void aplicarUmPontoDanoTripulacaoJogador(String jogadorId) {
		int atual = tripulacaoAtualDe(jogadorId);
		definirTripulacaoAtual(jogadorId, Math.max(0, atual - 1));
		sincronizarDanoTripulacao(jogadorId);
	}

	private static ObjetoJson danosZeradosJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (LocalImpacto local : LocalImpacto.values()) {
			builder.put(local.name().toLowerCase(Locale.ROOT), BigDecimal.ZERO);
		}
		return builder.build();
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
		if (!missoesInicializadas) {
			missoesInicializadas = true;
			for (Carta carta : preparacao.missoesReveladas()) {
				missoes.add(new Missao(carta));
			}
		}
		if (tabuleiro != null) {
			tabuleiro.definirMissoesReveladas(missoes.stream()
					.filter(missao -> missao.status() == Missao.Status.DISPONIVEL
							|| missao.status() == Missao.Status.REIVINDICADA)
					.map(Missao::carta)
					.toList());
		}
	}

	private Missao localizarMissao(String id) {
		sincronizarMissoes();
		if (id == null) {
			return null;
		}
		for (Missao missao : missoes) {
			if (missao.id().equals(id.trim())) {
				return missao;
			}
		}
		return null;
	}

	private Missao missaoAtivaDoJogador(String jogadorId) {
		sincronizarMissoes();
		for (Missao missao : missoes) {
			if (missao.reivindicadaPor(jogadorId)) {
				return missao;
			}
		}
		return null;
	}

	private static String chaveMissao(String jogadorId, String missaoId) {
		return jogadorId + "|" + missaoId;
	}

	private int contadorMissao(String jogadorId, String missaoId) {
		return contadorMissaoPorChave.getOrDefault(chaveMissao(jogadorId, missaoId), 0);
	}

	private int incrementarContadorMissao(String jogadorId, String missaoId) {
		String chave = chaveMissao(jogadorId, missaoId);
		int novo = contadorMissaoPorChave.getOrDefault(chave, 0) + 1;
		contadorMissaoPorChave.put(chave, novo);
		return novo;
	}

	private Set<String> portosMissao(String jogadorId, String missaoId) {
		return portosMissaoPorChave.computeIfAbsent(chaveMissao(jogadorId, missaoId),
				chave -> new LinkedHashSet<>());
	}

	private void definirPrazoMissao(String jogadorId, String missaoId, int prazo) {
		prazoMissaoPorChave.put(chaveMissao(jogadorId, missaoId), prazo);
	}

	private int prazoMissao(String jogadorId, String missaoId) {
		return prazoMissaoPorChave.getOrDefault(chaveMissao(jogadorId, missaoId), 0);
	}

	private void limparEstadoMissao(String jogadorId, String missaoId) {
		String chave = chaveMissao(jogadorId, missaoId);
		contadorMissaoPorChave.remove(chave);
		prazoMissaoPorChave.remove(chave);
		portosMissaoPorChave.remove(chave);
	}

	private static String chaveCarga(String jogadorId, String cargaId) {
		return jogadorId + "|" + cargaId;
	}

	private void registrarOrigemCarga(String jogadorId, String cargaId, String portoId) {
		if (jogadorId != null && !jogadorId.isBlank() && cargaId != null && !cargaId.isBlank()
				&& portoId != null && !portoId.isBlank()) {
			origemCargaPorChave.put(chaveCarga(jogadorId, cargaId), portoId);
		}
	}

	private String origemCarga(String jogadorId, String cargaId) {
		return origemCargaPorChave.getOrDefault(chaveCarga(jogadorId, cargaId), "");
	}

	private void removerOrigemCarga(String jogadorId, String cargaId) {
		origemCargaPorChave.remove(chaveCarga(jogadorId, cargaId));
	}

	private static String chaveBeneficio(String jogadorId, String codigo) {
		return jogadorId + "|" + codigo;
	}

	private boolean possuiBeneficioMissao(String jogadorId, String codigo) {
		return beneficiosMissao.contains(chaveBeneficio(jogadorId, codigo));
	}

	private void ativarBeneficioMissao(String jogadorId, String codigo) {
		beneficiosMissao.add(chaveBeneficio(jogadorId, codigo));
	}

	private void verificarPrazoMissoes(String jogadorId) {
		Missao missao = missaoAtivaDoJogador(jogadorId);
		if (missao == null) {
			return;
		}
		String chave = chaveMissao(jogadorId, missao.id());
		Integer prazo = prazoMissaoPorChave.get(chave);
		if (prazo == null) {
			return;
		}
		int restante = prazo - 1;
		prazoMissaoPorChave.put(chave, restante);
		if (restante >= 0) {
			return;
		}
		String efeito = missao.detalhes().efeito().codigo();
		falharMissao(missao, jogadorId, "prazo de ações expirado");
		if (EfeitoCarta.ESCOLTA_REAL.equals(efeito)) {
			adicionarRecompensa(jogadorId, Nacao.ESPANHA, 1, "MISSAO:" + missao.id());
		}
	}

	private static Nacao nacaoCorsaria(Missao missao) {
		if (missao == null) {
			return null;
		}
		return switch (missao.detalhes().efeito().codigo()) {
			case EfeitoCarta.CARTA_HOLANDESA_DE_CORSO -> Nacao.HOLANDA;
			case EfeitoCarta.CARTA_FRANCESA_DE_CORSO -> Nacao.FRANCA;
			case EfeitoCarta.CARTA_ESPANHOLA_DE_CORSO -> Nacao.ESPANHA;
			case EfeitoCarta.CARTA_INGLESA_DE_CORSO -> Nacao.INGLATERRA;
			default -> null;
		};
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
			Optional<HabilidadeCapitao> habilidade = habilidadeProvisoria(jogadorId,
					HabilidadeCapitao.DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS);
			if (habilidade.isPresent() && habilidade.get().parametroBooleano("ataqueMercante", true)) {
				List<TestePericia.Modificador> modsHabilidade = modificadorHabilidadeNavegacaoNaoPirata(
						jogadorId);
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
				missoes.add(new Missao(nova));
				registrarEventoPublico(jogadorId, EVENTO_MISSAO_REVELADA,
						"Nova missão disponível no porto " + nomePorto(nova.detalhes().local()));
			});
		}
		sincronizarMissoes();
	}

	private ResultadoAcao executarMissaoPorto(String jogadorId, long sequencia, ObjetoJson comando,
			PosicaoNavio posicao) {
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
		if (!EfeitoCarta.POSTOS_COMERCIAIS_HOLANDESES.equals(missao.detalhes().efeito().codigo())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Missão " + missaoId + " não possui progresso de postos comerciais");
		}
		Porto porto = tabuleiro == null ? null : tabuleiro.porto(posicao.portoId());
		if (porto == null || porto.nacao() == Nacao.HOLANDA) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					"Postos comerciais só podem ser estabelecidos em portos não holandeses");
		}
		Set<String> portos = portosMissao(jogadorId, missao.id());
		int necessarios = missao.parametroInteiro("postos", 4);
		if (portos.size() >= necessarios) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Todos os postos já foram estabelecidos; conclua a missão em "
							+ missao.localConclusao().orElse(""));
		}
		if (portos.contains(posicao.portoId())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Já existe um posto comercial neste porto");
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_MISSAO);
		TestePericia teste = executarTestePericia(jogadorId, Pericia.INFLUENCIA,
				"MISSAO:" + missao.id() + ":POSTO");
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		int ouroRecebido = 0;
		if (teste.sucesso()) {
			portos.add(posicao.portoId());
			ouroRecebido = Math.max(0, missao.parametroInteiro("valor-por-posto", 0));
			definirOuro(jogadorId, ouroDe(jogadorId) + ouroRecebido);
		}
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "PROGRESSO")
				.put("missao", missao.id())
				.put("porto", posicao.portoId())
				.put("sucesso", teste.sucesso())
				.put("teste", teste.paraJson())
				.put("ouroRecebido", BigDecimal.valueOf(ouroRecebido))
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)))
				.put("postos", BigDecimal.valueOf(portos.size()))
				.put("postosNecessarios", BigDecimal.valueOf(necessarios));
		return new ResultadoAcao("Missão " + missao.id() + ": posto comercial em " + posicao.portoId()
				+ (teste.sucesso() ? " estabelecido" : " não estabelecido") + " (" + portos.size() + "/"
				+ necessarios + ")", extraPorto(extraBuilder.build()), false);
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
		if (EfeitoCarta.FRAUDE_SUJA.equals(missao.detalhes().efeito().codigo())
				&& ouroDe(jogadorId) < 12) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Fraude suja exige ao menos 12 ouros para reivindicar a missão " + missaoId);
		}
		if (EfeitoCarta.CARGA_PRECIOSA.equals(missao.detalhes().efeito().codigo())
				&& ouroDe(jogadorId) < missao.parametroInteiro("seguro-ouro", 0)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Missão " + missaoId + " exige pagar seguro de "
							+ missao.parametroInteiro("seguro-ouro", 0) + " ouros antes da reivindicação");
		}
		boolean visitaMarques = missao.requisito() == Pericia.INFLUENCIA
				&& portoEhFrances(posicao.portoId())
				&& possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.VISITA_AO_MARQUES);
		TestePericia teste = null;
		if (missao.requisito() != null && !visitaMarques) {
			teste = executarTestePericia(jogadorId, missao.requisito(), AcaoPorto.ATIVIDADE_MISSAO);
			if (!teste.sucesso()) {
				missao.registrarFalha(jogadorId, turnoDoJogador);
				acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
				ObjetoJson extra = extraPorto(ObjetoJson.builder()
						.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
						.put("operacao", "REIVINDICAR")
						.put("missao", missao.id())
						.put("sucesso", false)
						.put("teste", teste.paraJson())
						.put("missaoMantidaDisponivel", true)
						.build());
				return new ResultadoAcao("Tentativa de reivindicar a missão " + missao.id()
						+ " frustrada; missão continua disponível", extra, false);
			}
		}
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		int seguroPago = 0;
		if (EfeitoCarta.CARGA_PRECIOSA.equals(missao.detalhes().efeito().codigo())) {
			seguroPago = missao.parametroInteiro("seguro-ouro", 0);
			if (seguroPago > 0) {
				definirOuro(jogadorId, Math.max(0, ouroDe(jogadorId) - seguroPago));
			}
		}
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
			atribuirMissaoEExporNova(jogadorId, missao);
			extraBuilder.put("novaMissao", ultimaMissaoReveladaId());
			return new ResultadoAcao("Missão " + missao.id() + " reivindicada por " + jogadorId, extraPorto(
					extraBuilder.build()), false);
		}
		String idDecisao = "MISSAO_ESCOLHA_" + (proximoIdDecisao++);
		final Missao novaMissao = missao;
		final Missao missaoAtual = atual;
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
				"Limite de uma missão por jogador: escolher qual conservar",
				List.of(missaoAtual.id(), novaMissao.id()), opcao -> {
					if (opcao.equals(novaMissao.id())) {
						missaoAtual.descartar();
						atribuirMissaoEExporNova(jogadorId, novaMissao);
						registrarEventoPublico(jogadorId, "MISSAO",
								"Missão " + novaMissao.id() + " reivindicada (anterior descartada)");
					} else {
						registrarEventoPublico(jogadorId, "MISSAO",
								"Missão " + novaMissao.id() + " permanece disponível");
					}
				}), this::avancarTurnoSeSemAcoes);
		extraBuilder.put("escolhaPendente", true).put("missaoAtual", atual.id());
		return new ResultadoAcao("Missão " + missao.id()
				+ " disponível para reivindicação; escolher qual missão conservar", extraPorto(extraBuilder.build()),
				false);
	}

	private String ultimaMissaoReveladaId() {
		for (int i = missoes.size() - 1; i >= 0; i--) {
			Missao missao = missoes.get(i);
			if (missao.status() == Missao.Status.DISPONIVEL) {
				return missao.id();
			}
		}
		return "";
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
				&& tipo != TipoConclusaoMissao.PROGRESSO_EM_PORTOS) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Conclusão da missão " + missaoId + " pelo tipo " + tipo
							+ " não é feita pela ação de porto: " + mensagemConclusaoForaDoPorto(tipo));
		}
		String efeito = missao.detalhes().efeito().codigo();
		if (EfeitoCarta.INTIMIDAR_ESTALEIRO.equals(efeito)) {
			return concluirIntimidarEstaleiro(jogadorId, sequencia, missao, posicao);
		}
		boolean cargaPreciosa = EfeitoCarta.CARGA_PRECIOSA.equals(efeito);
		Optional<String> localConclusao = missao.localConclusao();
		boolean portoFrances = portoEhFrances(posicao.portoId());
		if (cargaPreciosa) {
			boolean opcaoA = localConclusao.isPresent() && posicao.portoId().equals(localConclusao.get());
			if (!opcaoA && !portoFrances) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
						"Missão " + missaoId + " deve ser concluída em "
								+ localConclusao.orElse("porto francês") + " ou em porto francês");
			}
		} else if (localConclusao.isPresent() && !posicao.portoId().equals(localConclusao.get())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					"Missão " + missaoId + " deve ser concluída no porto " + localConclusao.get());
		}
		if (EfeitoCarta.POSTOS_COMERCIAIS_HOLANDESES.equals(efeito)) {
			int necessarios = missao.parametroInteiro("postos", 4);
			if (portosMissao(jogadorId, missao.id()).size() < necessarios) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
						"Missão " + missaoId + ": estabeleça " + necessarios + " postos antes de concluir ("
								+ portosMissao(jogadorId, missao.id()).size() + " estabelecidos)");
			}
		}
		exigirAtividadeNaoUsada(jogadorId, sequencia, AcaoPorto.ATIVIDADE_MISSAO);
		if (tipo == TipoConclusaoMissao.SEQUENCIA_DE_TESTES) {
			return concluirSequenciaTestes(jogadorId, missao);
		}
		int ouroRecebido = ouroConclusaoMissao(missao, jogadorId);
		Nacao nacaoRecompensa = null;
		if (cargaPreciosa) {
			boolean opcaoA = localConclusao.isPresent() && posicao.portoId().equals(localConclusao.get());
			if (opcaoA) {
				ouroRecebido = missao.parametroInteiro("recompensa-opcao-a", ouroRecebido);
			} else {
				ouroRecebido = missao.parametroInteiro("recompensa-opcao-b", ouroRecebido);
				nacaoRecompensa = nacaoHabilidade(missao.metadado("recompensa-opcao-b-nacao"));
			}
		}
		int rumores = missao.parametroInteiro("recompensa-rumor", 0);
		if (rumores > 0) {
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
		if (rumores > 0) {
			Carta cartaRumor = preparacao.comprarCarta(TipoCarta.RUMOR).orElseThrow(
					() -> new RegraJogoException(RegraJogoException.CONTEUDO_INSUFICIENTE,
							"Baralho de rumores esgotado para a recompensa da missão " + missaoId));
			rumorRecebido = new Rumor(cartaRumor);
			adicionarRumorSecreto(jogadorId, rumorRecebido);
			registrarMensagemPrivada(jogadorId,
					"Recompensa da missão " + missao.id() + ": rumor obtido em segredo");
		}
		List<String> cargasRecebidas = concederCargaMissao(jogadorId,
				missao.parametroInteiro("recompensa-carga", 0));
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
		if (nacaoRecompensa != null && nacaoRecompensa != Nacao.DESCONHECIDA) {
			extraBuilder.put("recompensaNacao", nacaoRecompensa.name());
		}
		if (EfeitoCarta.POSTOS_COMERCIAIS_HOLANDESES.equals(efeito)) {
			extraBuilder.put("postos", BigDecimal.valueOf(missao.parametroInteiro("postos", 4)));
		}
		return new ResultadoAcao("Missão " + missao.id() + " concluída por " + jogadorId
				+ (ouroRecebido > 0 ? " (" + ouroRecebido + " ouros)" : ""),
				extraPorto(extraBuilder.build()), false);
	}

	private List<String> concederCargaMissao(String jogadorId, int quantidade) {
		List<String> ganhas = new ArrayList<>();
		if (quantidade <= 0 || preparacao == null) {
			return ganhas;
		}
		List<Carga> atuais = cargaDe(jogadorId);
		int espaco = Math.max(0, capacidadeDeCarga(jogadorId) - atuais.size());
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

	private ResultadoAcao concluirSequenciaTestes(String jogadorId, Missao missao) {
		TestePericia rastrear = executarTestePericia(jogadorId, Pericia.RASTREAR,
				"MISSAO:" + missao.id() + ":RASTREAR");
		TestePericia influencia = executarTestePericia(jogadorId, Pericia.INFLUENCIA,
				"MISSAO:" + missao.id() + ":INFLUENCIA");
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("testeRastrear", rastrear.paraJson())
				.put("testeInfluencia", influencia.paraJson());
		if (rastrear.sucesso() && influencia.sucesso()) {
			ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missao, jogadorId,
					ouroConclusaoMissao(missao, jogadorId));
			extraBuilder.put("sucesso", true);
			preencherConclusaoMissao(extraBuilder, missao, resultado, jogadorId);
			return new ResultadoAcao("Missão " + missao.id() + " concluída por " + jogadorId,
					extraPorto(extraBuilder.build()), false);
		}
		boolean mantida = falharMissao(missao, jogadorId, "sequência de testes não concluída com sucesso");
		extraBuilder.put("sucesso", false).put("missao", missao.id()).put("missaoFalhada", true)
				.put("missaoCarta", missao.paraJson())
				.put("missaoRemovidaDoTabuleiro", !mantida)
				.put("missaoMantida", mantida)
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		return new ResultadoAcao("Missão " + missao.id() + " fracassou na sequência de testes",
				extraPorto(extraBuilder.build()), false);
	}

	private ResultadoAcao concluirIntimidarEstaleiro(String jogadorId, long sequencia, Missao missao,
			PosicaoNavio posicao) {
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
		acaoPortoAtual.registrar(AcaoPorto.ATIVIDADE_MISSAO);
		adicionarRecompensa(jogadorId, Nacao.ESPANHA, 1, "MISSAO:" + missao.id());
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "CONCLUIR")
				.put("missao", missao.id())
				.put("teste", teste.paraJson())
				.put("recompensaNacao", Nacao.ESPANHA.name())
				.put("foraDoPorto", true);
		String detalhe;
		if (teste.sucesso()) {
			ativarBeneficioMissao(jogadorId, EfeitoCarta.INTIMIDAR_ESTALEIRO);
			ResultadoConclusaoMissao resultado = aplicarConclusaoMissao(missao, jogadorId,
					ouroConclusaoMissao(missao, jogadorId));
			extraBuilder.put("sucesso", true)
					.put("beneficio", EfeitoCarta.INTIMIDAR_ESTALEIRO);
			preencherConclusaoMissao(extraBuilder, missao, resultado, jogadorId);
			detalhe = "Missão " + missao.id() + " concluída: modificações custam 1 ouro";
		} else {
			boolean mantida = falharMissao(missao, jogadorId, "teste de " + pericia + " falhou");
			extraBuilder.put("sucesso", false).put("missaoFalhada", true)
					.put("missaoCarta", missao.paraJson())
					.put("missaoRemovidaDoTabuleiro", !mantida)
					.put("missaoMantida", mantida)
					.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
			detalhe = "Missão " + missao.id() + " fracassou no teste de " + pericia;
		}
		posicoesNavios.put(jogadorId, PosicaoNavio.noMar(posicao.zonaId()));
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

	private ResultadoConclusaoMissao aplicarConclusaoMissao(Missao missao, String jogadorId, int ouroRecebido) {
		if (ouroRecebido > 0) {
			definirOuro(jogadorId, ouroDe(jogadorId) + ouroRecebido);
		}
		missao.concluir();
		limparEstadoMissao(jogadorId, missao.id());
		sincronizarMissoes();
		int registrosAntes = registrosGloria.size();
		boolean gloriaGanha = concederGloriaPublica(jogadorId, MotivoGloria.MISSAO_CONCLUIDA);
		boolean cartaGloriaConcedida = registrosGloria.size() > registrosAntes
				&& registrosGloria.get(registrosGloria.size() - 1).cartaConcedida();
		String detalhe = "Missão " + missao.id() + " concluída"
				+ (ouroRecebido > 0 ? " (+" + ouroRecebido + " ouros)" : "");
		registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe);
		acionarUmEmpregadorDesesperado(jogadorId, missao);
		return new ResultadoConclusaoMissao(ouroRecebido, gloriaGanha, cartaGloriaConcedida);
	}

	private void acionarUmEmpregadorDesesperado(String jogadorId, Missao missao) {
		if (missao != null && EfeitoCarta.MATE_A_ESCORIA_PIRATA.equals(missao.detalhes().efeito().codigo())) {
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
			limparEstadoMissao(jogadorId, missao.id());
		}
		sincronizarMissoes();
		String detalhe = "Missão " + missao.id() + " fracassou: " + motivo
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
		Optional<HabilidadeCapitao> habilidade = habilidadeProvisoria(jogadorId,
				HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA);
		if (habilidade.isEmpty()) {
			return Optional.empty();
		}
		String pericia = habilidade.get().parametro("pericia");
		if (pericia != null && !pericia.isBlank()
				&& !Pericia.INFLUENCIA.name().equalsIgnoreCase(pericia.trim())) {
			return Optional.empty();
		}
		return habilidade;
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
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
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
			abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
					"Habilidade do capitão " + HabilidadeCapitao.DOIS_RUMORES_E_REPETIR_INFLUENCIA
							+ ": escolher dados de Influência para repetir uma vez (vazio = nenhum)",
					List.of(OPCAO_USAR_HABILIDADE, OPCAO_NAO_USAR), selecionaveis, (opcao, dados) -> {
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
							registrarEventoPublico(jogadorId, "HABILIDADE_CAPITAO", detalhe);
							registrarMensagemPrivada(jogadorId, detalhe);
						}
						finalizarObterRumorPorto(jogadorId, abandonado, visitaMarques, muitasBruxas,
								testeFinal, custo, true);
					}, null), this::avancarTurnoSeSemAcoes);
			return new ResultadoAcao("Atividade de porto: rumor",
					extraPorto(extraBuilder.build()), false);
		}
		return finalizarObterRumorPorto(jogadorId, abandonado, visitaMarques, muitasBruxas, teste, custo,
				false);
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
			rumoresVisiveisPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(novo);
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
			abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
					"Limite de um rumor: escolher qual manter; o rejeitado volta ao baralho",
					List.of(atualFinal.id(), novo.id()), opcao -> {
						if (opcao.equals(novo.id())) {
							preparacao.devolverCartaEmbaralhada(TipoCarta.RUMOR, atualFinal.carta());
							removerRumorSecreto(jogadorId, atualFinal.id());
							adicionarRumorSecreto(jogadorId, novo);
						} else {
							preparacao.devolverCartaEmbaralhada(TipoCarta.RUMOR, novo.carta());
						}
						List<Rumor> mantidos = rumoresSecretos(jogadorId);
						registrarMensagemPrivada(jogadorId,
								"Rumor mantido em segredo: " + (mantidos.isEmpty() ? "" : mantidos.get(0).id()));
					}), this::avancarTurnoSeSemAcoes);
			extraBuilder.put("escolhaPendente", true).put("rumorAtual", atualFinal.id())
					.put("rumorNovo", novo.paraJson());
			return new ResultadoAcao("Atividade de porto: rumor", extraPorto(extraBuilder.build()), false);
		}
		List<String> opcoes = new ArrayList<>();
		for (Rumor rumor : atuais) {
			opcoes.add(rumor.id());
		}
		opcoes.add(novo.id());
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
				"Limite de " + limite + " rumores: escolher qual descartar; o descartado volta ao baralho",
				opcoes, opcao -> {
					Rumor removido = atuais.stream().filter(rumor -> rumor.id().equals(opcao))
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
				}), this::avancarTurnoSeSemAcoes);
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
		ResultadoInvestigacao resolucao = resolverInvestigacaoRumor(jogadorId, rumor, teste);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)
				.put("operacao", "INVESTIGAR")
				.put("sucesso", resolucao.verdadeiro())
				.put("teste", teste.paraJson())
				.put("cartaRevelada", resolucao.cartaRevelada())
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		preencherResolucaoRumor(extraBuilder, resolucao);
		ObjetoJson extra = extraPorto(extraBuilder.build());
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
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		if (posicao == null || posicao.emPorto() || rumor.local().isEmpty()
				|| !rumor.local().equals(posicao.zonaId())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_LOCAL_INVALIDO,
					"Rumor " + rumor.id() + " deve ser investigado no mar da zona " + rumor.local());
		}
		TestePericia teste = executarTestePericia(jogadorId, rumor.pericia(), AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR);
		turnoAtual.consumirAcao();
		ResultadoInvestigacao resolucao = resolverInvestigacaoRumor(jogadorId, rumor, teste);
		ObjetoJson.Builder extraBuilder = ObjetoJson.builder()
				.put("atividade", AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR)
				.put("operacao", "INVESTIGAR")
				.put("sucesso", resolucao.verdadeiro())
				.put("teste", teste.paraJson())
				.put("cartaRevelada", resolucao.cartaRevelada())
				.put("ouro", BigDecimal.valueOf(ouroDe(jogadorId)));
		preencherResolucaoRumor(extraBuilder, resolucao);
		ObjetoJson extra = extraBuilder.build();
		return new ResultadoAcao(resolucao.detalhePublico(), extra, false);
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
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
						"Rumor " + rumor.id() + " exige pagar " + custo + " ouros");
			}
		}
	}

	public static boolean efeitoRumorImplementado(String codigo) {
		return switch (codigo == null ? "" : codigo) {
			case EfeitoCarta.RUMOR_PADRAO, EfeitoCarta.RUMOR_TESTE, EfeitoCarta.O_COVARDE,
					EfeitoCarta.ILHA_DO_TESOURO, EfeitoCarta.MUITAS_BRUXAS,
					EfeitoCarta.O_NAVIO_DE_ESCRAVOS, EfeitoCarta.POSTO_COMERCIAL_HOLANDES,
					EfeitoCarta.LAS_TRES_TORRES, EfeitoCarta.CAVERNAS_COSTEIRAS,
					EfeitoCarta.PERDIDO_NO_MAR, EfeitoCarta.NOBRES_ESPANHOIS,
					EfeitoCarta.CORES_FALSAS, EfeitoCarta.CASAMENTO,
					EfeitoCarta.NAVIOS_BARATOS_E_REPAROS, EfeitoCarta.ALAN_MACCALL,
					EfeitoCarta.ABANDONADO, EfeitoCarta.VISITA_AO_MARQUES,
					EfeitoCarta.GRANDE_SUPRIMENTO, EfeitoCarta.MILHARES_DE_PRODUTOS,
					EfeitoCarta.UM_EMPREGADOR_DESESPERADO, EfeitoCarta.TESOURO_INDIANO,
					EfeitoCarta.A_DAMA_DE_BRANCO, EfeitoCarta.O_ESTOQUE_PIRATA,
					EfeitoCarta.FILHA_TAGARELA, EfeitoCarta.DONALDO_DOZE_BOLSOS,
					EfeitoCarta.NAVIO_FANTASMA -> true;
			default -> false;
		};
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
				rumoresVisiveisPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(rumor);
				registrarMensagemPrivada(jogadorId,
						"Rumor " + rumor.id() + " verdadeiro; carta mantida visível");
			} else {
				if (preparacao != null) {
					preparacao.descartarCartaRumor(rumor.carta());
				}
				registrarMensagemPrivada(jogadorId, "Rumor " + rumor.id() + " verdadeiro; resolvido");
			}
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
		return switch (codigo) {
			case EfeitoCarta.RUMOR_PADRAO, EfeitoCarta.RUMOR_TESTE -> new ResultadoEfeitoRumor(false, "");
			case EfeitoCarta.O_COVARDE -> {
				String opcao1 = rumor.metadado("opcao-1");
				String opcao2 = rumor.metadado("opcao-2");
				yield abrirEscolhaRumor(jogadorId, rumor,
						"Rumor " + rumor.id() + " (O covarde): escolher efeito",
						List.of(opcao1, opcao2),
						opcao -> aplicarOoCovarde(jogadorId, rumor, opcao));
			}
			case EfeitoCarta.ILHA_DO_TESOURO -> aplicarCombateTesouro(jogadorId, rumor, "Ilha do tesouro");
			case EfeitoCarta.MUITAS_BRUXAS -> aplicarMuitasBruxas(jogadorId, rumor);
			case EfeitoCarta.O_NAVIO_DE_ESCRAVOS -> aplicarONavioDeEscravos(jogadorId, rumor);
			case EfeitoCarta.POSTO_COMERCIAL_HOLANDES -> aplicarPostoComercialHolandes(jogadorId, rumor);
			case EfeitoCarta.LAS_TRES_TORRES -> aplicarLasTresTorres(jogadorId, rumor);
			case EfeitoCarta.CAVERNAS_COSTEIRAS -> new ResultadoEfeitoRumor(false,
					"Cavernas costeiras: carta visível permite depositar ou recuperar ouro na zona marítima "
							+ "de Cartagena");
			case EfeitoCarta.PERDIDO_NO_MAR -> aplicarPerdidoNoMar(jogadorId, rumor);
			case EfeitoCarta.NOBRES_ESPANHOIS -> aplicarNobresEspanhois(jogadorId, rumor);
			case EfeitoCarta.CORES_FALSAS -> aplicarCoresFalsas(jogadorId, rumor);
			case EfeitoCarta.CASAMENTO -> aplicarCasamento(jogadorId, rumor);
			case EfeitoCarta.NAVIOS_BARATOS_E_REPAROS -> aplicarNaviosBaratosEReparos(jogadorId, rumor);
			case EfeitoCarta.ALAN_MACCALL -> new ResultadoEfeitoRumor(false,
					"Alan Armeiro MacCall: carta visível funciona como especialista (armas especiais por 1 ouro "
							+ "e reparo gratuito de um canhão após cada batalha)");
			case EfeitoCarta.ABANDONADO -> new ResultadoEfeitoRumor(false,
					"Abandonado: em Havana, recrutamento e obtenção de rumores são gratuitos e dispensam "
							+ "Influência; entrada sempre permitida");
			case EfeitoCarta.VISITA_AO_MARQUES -> new ResultadoEfeitoRumor(false,
					"Visita ao marquês: em portos franceses, reivindicar missões e obter rumores dispensam "
							+ "Influência");
			case EfeitoCarta.GRANDE_SUPRIMENTO -> aplicarGrandeSuprimento(jogadorId, rumor);
			case EfeitoCarta.MILHARES_DE_PRODUTOS -> aplicarMilharesDeProdutos(jogadorId, rumor);
			case EfeitoCarta.UM_EMPREGADOR_DESESPERADO -> new ResultadoEfeitoRumor(false,
					"Um empregador desesperado: revelado após concluir uma missão (teste de Influência)");
			case EfeitoCarta.TESOURO_INDIANO -> aplicarCombateTesouro(jogadorId, rumor, "Tesouro indiano");
			case EfeitoCarta.A_DAMA_DE_BRANCO -> aplicarADamaDeBranco(jogadorId, rumor);
			case EfeitoCarta.O_ESTOQUE_PIRATA -> aplicarOEstoquePirata(jogadorId, rumor);
			case EfeitoCarta.FILHA_TAGARELA -> aplicarFilhaTagarela(jogadorId, rumor);
			case EfeitoCarta.DONALDO_DOZE_BOLSOS -> new ResultadoEfeitoRumor(false,
					"Donaldo Doze Bolsos: carta visível funciona como especialista de venda "
							+ "(testa Influência ao vender: 1 ouro por sucesso; falha perde uma carga escolhida)");
			case EfeitoCarta.NAVIO_FANTASMA -> new ResultadoEfeitoRumor(false,
					"Navio fantasma: carta visível; a primeira tentativa de mover à zona marítima do porto "
							+ "de origem exige teste de Liderança");
			default -> new ResultadoEfeitoRumor(false, "");
		};
	}

	private ResultadoEfeitoRumor abrirEscolhaRumor(String jogadorId, Rumor rumor, String descricao,
			List<String> opcoes, Function<String, String> continuacao) {
		String idDecisao = "RUMOR_EFEITO_" + (proximoIdDecisao++);
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId, descricao, opcoes, opcao -> {
			String detalhe = continuacao.apply(opcao);
			atualizarResolucaoRumor(jogadorId, rumor, detalhe);
		}), this::avancarTurnoSeSemAcoes);
		return new ResultadoEfeitoRumor(true, "Escolha pendente: " + descricao);
	}

	private String aplicarOoCovarde(String jogadorId, Rumor rumor, String opcao) {
		String opcao1 = rumor.metadado("opcao-1");
		if (opcao.equals(opcao1)) {
			concederOuroRumor(jogadorId, 5);
			int cargas = concederCargasDoBaralho(jogadorId, 4);
			return "O covarde: opção 1 (5 ouros e " + cargas + " carga(s))";
		}
		concederOuroRumor(jogadorId, 10);
		int antes = recompensaDe(jogadorId, Nacao.INGLATERRA);
		int depois = definirRecompensaRumor(jogadorId, Nacao.INGLATERRA, antes + 2);
		return "O covarde: opção 2 (10 ouros adicionais e recompensa INGLATERRA nível " + depois + ")";
	}

	private ResultadoEfeitoRumor aplicarLasTresTorres(String jogadorId, Rumor rumor) {
		String opcao1 = rumor.metadado("opcao-1");
		String opcao2 = rumor.metadado("opcao-2");
		if (recompensaDe(jogadorId, Nacao.ESPANHA) > 0) {
			String detalhe = aplicarLasTresTorresOpcao1(jogadorId);
			return new ResultadoEfeitoRumor(false, detalhe);
		}
		return abrirEscolhaRumor(jogadorId, rumor,
				"Rumor " + rumor.id() + " (Las Tres Torres): escolher efeito",
				List.of(opcao1, opcao2),
				opcao -> opcao.equals(opcao1) ? aplicarLasTresTorresOpcao1(jogadorId)
						: aplicarLasTresTorresOpcao2(jogadorId));
	}

	private String aplicarLasTresTorresOpcao1(String jogadorId) {
		concederOuroRumor(jogadorId, 15);
		int antes = recompensaDe(jogadorId, Nacao.ESPANHA);
		int depois = definirRecompensaRumor(jogadorId, Nacao.ESPANHA, antes + 1);
		return "Las Tres Torres: opção 1 (15 ouros e recompensa ESPANHA nível " + depois + ")";
	}

	private String aplicarLasTresTorresOpcao2(String jogadorId) {
		concederOuroRumor(jogadorId, 5);
		Rumor novo = null;
		if (preparacao != null && rumoresSecretos(jogadorId).isEmpty()) {
			Optional<Carta> carta = preparacao.comprarCarta(TipoCarta.RUMOR);
			if (carta.isPresent()) {
				novo = new Rumor(carta.get());
				adicionarRumorSecreto(jogadorId, novo);
				registrarMensagemPrivada(jogadorId, "Rumor obtido em segredo: " + novo.id());
			}
		}
		return "Las Tres Torres: opção 2 (5 ouros"
				+ (novo == null ? "; sem rumor disponível no baralho" : " e rumor obtido em segredo") + ")";
	}

	private ResultadoEfeitoRumor aplicarPostoComercialHolandes(String jogadorId, Rumor rumor) {
		int reparos = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local == LocalImpacto.TRIPULACAO) {
				continue;
			}
			int dano = danoDe(jogadorId, local);
			if (dano > 0) {
				definirDano(jogadorId, local, 0);
				reparos += dano;
			}
		}
		int cargasPedidas = rumor.parametroInteiro("recompensa-carga", 0);
		int cargasRecebidas = concederCargasDoBaralho(jogadorId, cargasPedidas);
		int antes = recompensaDe(jogadorId, Nacao.HOLANDA);
		int depois = definirRecompensaRumor(jogadorId, Nacao.HOLANDA, antes + 1);
		return new ResultadoEfeitoRumor(false, "Posto comercial holandês: " + rumor.recompensaOuro()
				+ " ouros; reparos gratuitos (" + reparos + " ponto(s)); cargas recebidas "
				+ cargasRecebidas + "/" + cargasPedidas + "; recompensa HOLANDA nível " + depois);
	}

	private ResultadoEfeitoRumor aplicarPerdidoNoMar(String jogadorId, Rumor rumor) {
		int antes = recompensaDe(jogadorId, Nacao.HOLANDA);
		if (antes > 0) {
			definirRecompensaRumor(jogadorId, Nacao.HOLANDA, 0);
		}
		return new ResultadoEfeitoRumor(false, "Perdido no mar: " + rumor.recompensaOuro()
				+ " ouros; recompensas HOLANDA removidas (eram " + antes + ")");
	}

	private ResultadoEfeitoRumor aplicarCasamento(String jogadorId, Rumor rumor) {
		registrarEfeitoRumorTurno(jogadorId, rumor);
		int bonus = rumor.parametroInteiro("bonus-ouro", 0);
		String excecao = rumor.metadado("excecao");
		return new ResultadoEfeitoRumor(false, "Casamento: bônus de " + bonus + " ouro(s) por carta vendida "
				+ "neste turno em " + portoDoLocal(rumor.local())
				+ (excecao.isEmpty() ? "" : " (exceto " + excecao + ")"));
	}

	private ResultadoEfeitoRumor aplicarGrandeSuprimento(String jogadorId, Rumor rumor) {
		registrarEfeitoRumorTurno(jogadorId, rumor);
		return new ResultadoEfeitoRumor(false, "Grande suprimento: compras neste turno em "
				+ portoDoLocal(rumor.local()) + " por "
				+ rumor.parametroInteiro("custo-por-carta", 1) + " ouro(s) por carta");
	}

	private ResultadoEfeitoRumor aplicarCombateTesouro(String jogadorId, Rumor rumor, String nome) {
		Tripulacao combate = iniciarCombateTripulacao(jogadorId, "RUMOR:" + rumor.id(),
				rumor.parametroInteiro("adversario-tripulacao", 0),
				rumor.parametroInteiro("adversario-lideranca", 0));
		if (capitaoMorto(jogadorId)) {
			return new ResultadoEfeitoRumor(false,
					nome + ": derrota no combate de tripulação; capitão morreu", 0);
		}
		if (jogadorId.equals(combate.vencedorId())) {
			concederOuroRumor(jogadorId, rumor.recompensaOuro());
			return new ResultadoEfeitoRumor(false,
					nome + ": vitória no combate de tripulação; " + rumor.recompensaOuro() + " ouros recebidos",
					rumor.recompensaOuro());
		}
		return new ResultadoEfeitoRumor(false,
				nome + ": combate de tripulação sem vitória (" + combate.desfecho().name() + ")", 0);
	}

	private ResultadoEfeitoRumor aplicarMuitasBruxas(String jogadorId, Rumor rumor) {
		String opcao1 = rumor.metadado("opcao-1");
		String opcao2 = rumor.metadado("opcao-2");
		return abrirEscolhaRumor(jogadorId, rumor,
				"Rumor " + rumor.id() + " (Muitas bruxas): escolher efeito",
				List.of(opcao1, opcao2),
				opcao -> {
					if (opcao.equals(opcao1)) {
						concederOuroRumor(jogadorId, 10);
						if (preparacao != null) {
							preparacao.descartarCartaRumor(rumor.carta());
						}
						atualizarDestinoCartaRumor(jogadorId, false, true);
						return "Muitas bruxas: opção 1 (10 ouros)";
					}
					if (!possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.MUITAS_BRUXAS)) {
						rumoresVisiveisPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>())
								.add(rumor);
						registrarMensagemPrivada(jogadorId,
								"Rumor " + rumor.id() + " (Muitas bruxas) mantido visível");
					}
					atualizarDestinoCartaRumor(jogadorId, true, false);
					Rumor novo = obterRumorDoBaralho(jogadorId);
					return "Muitas bruxas: opção 2 (carta visível; recrutamento, especialista e rumor "
							+ "dispensam teste e custo em qualquer porto"
							+ (novo == null ? "" : "; rumor obtido: " + novo.id()) + ")";
				});
	}

	private ResultadoEfeitoRumor aplicarONavioDeEscravos(String jogadorId, Rumor rumor) {
		Tripulacao combate = iniciarCombateTripulacao(jogadorId, "RUMOR:" + rumor.id(),
				rumor.parametroInteiro("adversario-tripulacao", 0),
				rumor.parametroInteiro("adversario-lideranca", 0));
		if (capitaoMorto(jogadorId)) {
			return new ResultadoEfeitoRumor(false,
					"O navio de escravos: derrota no combate de tripulação; capitão morreu", 0);
		}
		if (recompensaDe(jogadorId, Nacao.ESPANHA) > 0) {
			String opcao1 = OPCAO_REIVINDICAR_NAVIO;
			String opcao2 = rumor.metadado("opcao-2").isBlank() ? "15-ouros" : rumor.metadado("opcao-2");
			return abrirEscolhaRumor(jogadorId, rumor,
					"Rumor " + rumor.id() + " (O navio de escravos): escolher efeito",
					List.of(opcao1, opcao2),
					opcao -> opcao.equals(opcao1)
							? "O navio de escravos: navio reivindicado (" + reivindicarNavio(jogadorId,
									TipoNavio.GALEAO, Map.of()) + ")"
							: receberQuinzeOurosRumor(jogadorId));
		}
		concederOuroRumor(jogadorId, 15);
		return new ResultadoEfeitoRumor(false,
				"O navio de escravos: sobreviveu ao combate; sem recompensa ESPANHA, recebeu 15 ouros", 15);
	}

	private String receberQuinzeOurosRumor(String jogadorId) {
		concederOuroRumor(jogadorId, 15);
		return "O navio de escravos: 15 ouros recebidos";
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
		limparDanos(jogadorId);
		if (danos != null) {
			for (Map.Entry<LocalImpacto, Integer> entrada : danos.entrySet()) {
				if (entrada.getKey() != LocalImpacto.TRIPULACAO && entrada.getValue() != null
						&& entrada.getValue() > 0) {
					definirDano(jogadorId, entrada.getKey(), entrada.getValue());
				}
			}
		}
		definirTripulacaoAtual(jogadorId, Math.min(Math.max(0, tripulacaoAntes), novo.tripulacao()));
		sincronizarDanoTripulacao(jogadorId);
		return novo.tipo().name();
	}

	private ResultadoEfeitoRumor aplicarNobresEspanhois(String jogadorId, Rumor rumor) {
		int antes = recompensaDe(jogadorId, Nacao.ESPANHA);
		int depois = definirRecompensaRumor(jogadorId, Nacao.ESPANHA, antes + 1);
		return new ResultadoEfeitoRumor(false, "Nobres espanhóis: " + rumor.recompensaOuro()
				+ " ouros e recompensa ESPANHA nível " + depois
				+ "; carta visível evita combate naval espanhol");
	}

	private ResultadoEfeitoRumor aplicarCoresFalsas(String jogadorId, Rumor rumor) {
		int custo = rumor.parametroInteiro("custo-ouro", 0);
		if (custo > 0) {
			definirOuro(jogadorId, Math.max(0, ouroDe(jogadorId) - custo));
		}
		return new ResultadoEfeitoRumor(false, "Cores falsas: " + custo
				+ " ouros pagos; carta visível (navios navais exigem 2 sucessos em Rastrear e, ao encontrar "
						+ "o jogador, a carta é descartada e gera recompensa da nação naval)");
	}

	private ResultadoEfeitoRumor aplicarNaviosBaratosEReparos(String jogadorId, Rumor rumor) {
		registrarEfeitoRumorTurno(jogadorId, rumor);
		return new ResultadoEfeitoRumor(false, "Navios baratos e reparos: nesta rodada em "
				+ portoDoLocal(rumor.local()) + " reparo completo por "
				+ rumor.parametroInteiro("custo-reparo", 2) + " ouros, fragata ou galeão por "
				+ rumor.parametroInteiro("custo-navio", 25) + " ouros e modificação por "
				+ rumor.parametroInteiro("custo-modificacao", 1) + " ouro");
	}

	private ResultadoEfeitoRumor aplicarMilharesDeProdutos(String jogadorId, Rumor rumor) {
		registrarEfeitoRumorTurno(jogadorId, rumor);
		return new ResultadoEfeitoRumor(false, "Milhares de produtos: na próxima compra em "
				+ portoDoLocal(rumor.local()) + ", oferta de "
				+ rumor.parametroInteiro("quantidade", 5) + " cartas de carga fora de demanda");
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
		definirDano(jogadorId, LocalImpacto.CANHOES, dano - 1);
		registrarMensagemPrivada(jogadorId,
				"Alan Armeiro MacCall: 1 ponto de dano reparado em CANHOES após a batalha");
		return 1;
	}

	private ResultadoEfeitoRumor aplicarADamaDeBranco(String jogadorId, Rumor rumor) {
		Navio fragata = preparacao == null
				? NaviosIniciais.criarDoTipo("NAVIO-" + jogadorId, TipoNavio.FRAGATA)
				: NaviosIniciais.criarDoTipo("NAVIO-" + jogadorId, TipoNavio.FRAGATA, preparacao.catalogo());
		Map<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
		danos.put(LocalImpacto.CASCO, 2);
		danos.put(LocalImpacto.MASTROS, fragata.valorInicial(LocalImpacto.MASTROS));
		danos.put(LocalImpacto.CANHOES, fragata.valorInicial(LocalImpacto.CANHOES));
		danos.put(LocalImpacto.CARGA, fragata.valorInicial(LocalImpacto.CARGA));
		String tipo = reivindicarNavio(jogadorId, TipoNavio.FRAGATA, danos);
		return new ResultadoEfeitoRumor(false, "A dama de branco: " + tipo
				+ " reivindicada com mastros, canhões e carga destruídos, casco com 2 danos e "
						+ "tripulação transferida");
	}

	private ResultadoEfeitoRumor aplicarOEstoquePirata(String jogadorId, Rumor rumor) {
		String zona = zonaDoPorto(rumor.local());
		Npc alerta = npcPorId(NPC_ALERTA_PIRATA).orElse(null);
		if (alerta == null) {
			alerta = new Npc(NPC_ALERTA_PIRATA, "Alerta Pirata", CategoriaNpc.PIRATA,
					Nacao.DESCONHECIDA, TipoNavio.ESCUNA, new Pericias(2, 2, 2, 2), zona, false);
			inserirNpc(alerta);
		} else {
			alerta.moverPara(zona);
			registrarEventoPublico(jogadorId, "NPC_MOVIMENTO",
					"NPC " + alerta.id() + " movido para " + zona);
			versao++;
		}
		return new ResultadoEfeitoRumor(false, "O estoque pirata: " + rumor.recompensaOuro()
				+ " ouros; NPC Alerta Pirata posicionado em " + zona
				+ " (ao sair do porto, rastreia o jogador mesmo sendo pirata)");
	}

	private ResultadoEfeitoRumor aplicarFilhaTagarela(String jogadorId, Rumor rumor) {
		List<Carta> cartas = new ArrayList<>();
		if (preparacao != null) {
			int quantidade = rumor.parametroInteiro("quantidade", 3);
			for (int i = 0; i < quantidade; i++) {
				Optional<Carta> carta = preparacao.comprarCarta(TipoCarta.RUMOR);
				if (carta.isEmpty()) {
					break;
				}
				cartas.add(carta.get());
			}
		}
		if (cartas.isEmpty()) {
			return new ResultadoEfeitoRumor(false, "Filha tagarela: baralho de rumores vazio");
		}
		final List<Carta> desenhadas = List.copyOf(cartas);
		Carta fantasma = desenhadas.stream()
				.filter(carta -> EfeitoCarta.NAVIO_FANTASMA.equals(carta.detalhes().efeito().codigo()))
				.findFirst().orElse(null);
		List<Carta> opcoesCartas = fantasma == null ? desenhadas : List.of(fantasma);
		List<String> opcoes = opcoesCartas.stream().map(Carta::id).toList();
		Map<String, Carta> porId = new LinkedHashMap<>();
		for (Carta carta : opcoesCartas) {
			porId.put(carta.id(), carta);
		}
		return abrirEscolhaRumor(jogadorId, rumor,
				"Rumor " + rumor.id() + " (Filha tagarela): escolher rumor",
				opcoes,
				opcao -> {
					Carta escolhida = porId.get(opcao);
					for (Carta carta : desenhadas) {
						if (escolhida == null || !carta.id().equals(escolhida.id())) {
							if (preparacao != null) {
								preparacao.descartarCartaRumor(carta);
							}
						}
					}
					if (escolhida == null) {
						return "Filha tagarela: opção inválida " + opcao;
					}
					return "Filha tagarela: escolhido " + escolhida.id() + "; "
							+ entregarRumorDeEfeito(jogadorId, escolhida);
				});
	}

	private String entregarRumorDeEfeito(String jogadorId, Carta carta) {
		Rumor novo = new Rumor(carta);
		if (novo.permiteOutroRumor()) {
			rumoresVisiveisPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(novo);
			registrarMensagemPrivada(jogadorId, "Rumor especial visível: " + novo.id());
			return "rumor especial mantido visível: " + novo.id();
		}
		if (rumoresSecretos(jogadorId).size() >= limiteRumores(jogadorId)) {
			if (preparacao != null) {
				preparacao.descartarCartaRumor(carta);
			}
			return "limite de rumores atingido; " + novo.id() + " descartado";
		}
		adicionarRumorSecreto(jogadorId, novo);
		registrarMensagemPrivada(jogadorId, "Rumor obtido em segredo: " + novo.id());
		return "rumor obtido em segredo: " + novo.id();
	}

	private Rumor obterRumorDoBaralho(String jogadorId) {
		if (preparacao == null) {
			return null;
		}
		if (rumoresSecretos(jogadorId).size() >= limiteRumores(jogadorId)) {
			return null;
		}
		Optional<Carta> carta = preparacao.comprarCarta(TipoCarta.RUMOR);
		if (carta.isEmpty()) {
			return null;
		}
		Rumor novo = new Rumor(carta.get());
		if (novo.permiteOutroRumor()) {
			rumoresVisiveisPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(novo);
			registrarMensagemPrivada(jogadorId, "Rumor especial visível: " + novo.id());
		} else {
			adicionarRumorSecreto(jogadorId, novo);
			registrarMensagemPrivada(jogadorId, "Rumor obtido em segredo: " + novo.id());
		}
		return novo;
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
		List<Carga> cargas = cargaDe(jogadorId);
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
		efeitosRumorTurnoPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>())
				.add(new EfeitoRumorAtivo(rumor, turno));
	}

	private EfeitoRumorAtivo efeitoRumorAtivo(String jogadorId, String codigo) {
		int turno = turnosJogados.getOrDefault(jogadorId, 0);
		return efeitosRumorTurnoPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.filter(ativo -> ativo.turno() == turno && codigo.equals(ativo.rumor().efeitoCodigo()))
				.findFirst().orElse(null);
	}

	private boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo) {
		return rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.anyMatch(rumor -> codigo.equals(rumor.efeitoCodigo()));
	}

	private Rumor rumorVisivelPorEfeito(String jogadorId, String codigo) {
		return rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.filter(rumor -> codigo.equals(rumor.efeitoCodigo())).findFirst().orElse(null);
	}

	private boolean consumirRumorVisivel(String jogadorId, String codigo) {
		List<Rumor> lista = rumoresVisiveisPorJogador.get(jogadorId);
		if (lista == null || lista.isEmpty()) {
			return false;
		}
		for (int i = 0; i < lista.size(); i++) {
			Rumor rumor = lista.get(i);
			if (!codigo.equals(rumor.efeitoCodigo())) {
				continue;
			}
			lista.remove(i);
			if (lista.isEmpty()) {
				rumoresVisiveisPorJogador.remove(jogadorId);
			}
			if (preparacao != null) {
				preparacao.descartarCartaRumor(rumor.carta());
			}
			versao++;
			return true;
		}
		return false;
	}

	private Rumor efeitoRumorTurnoNoPorto(String jogadorId, String codigo, String portoId) {
		EfeitoRumorAtivo ativo = efeitoRumorAtivo(jogadorId, codigo);
		if (ativo == null || portoId == null || portoId.isBlank()) {
			return null;
		}
		return portoId.equals(portoDoLocal(ativo.rumor().local())) ? ativo.rumor() : null;
	}

	private boolean portoEhDoEfeitoVisivel(String jogadorId, String codigo, String portoId) {
		return portoId != null && rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.filter(rumor -> codigo.equals(rumor.efeitoCodigo()))
				.anyMatch(rumor -> portoId.equals(portoDoLocal(rumor.local())));
	}

	private boolean portoEhFrances(String portoId) {
		Porto porto = tabuleiro == null ? null : tabuleiro.porto(portoId);
		return porto != null && porto.nacao() == Nacao.FRANCA;
	}

	private String zonaDoJogador(String jogadorId) {
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
		resolucaoRumorPorJogador.put(jogadorId, new ResolucaoRumor(
				rumor == null ? "" : rumor.id(), rumor == null ? "" : rumor.efeitoCodigo(),
				resolucao.verdadeiro(), resolucao.cartaRevelada(), detalhe, resolucao.escolhaPendente(),
				resolucao.cartaMantida(), resolucao.cartaDescartada(), resolucao.gloriaGanha(),
				resolucao.cartaGloriaConcedida(), resolucao.ouroRecebido(), rumor));
	}

	private void atualizarResolucaoRumor(String jogadorId, Rumor rumor, String detalhe) {
		ResolucaoRumor atual = resolucaoRumorPorJogador.get(jogadorId);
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
		resolucaoRumorPorJogador.put(jogadorId, new ResolucaoRumor(rumor.id(), rumor.efeitoCodigo(),
				verdadeiro, revelar, texto, false, cartaMantida, cartaDescartada, gloriaGanha,
				cartaGloriaConcedida, ouroRecebido, rumor));
		registrarMensagemPrivada(jogadorId, "Rumor " + rumor.id() + " efeito: " + detalhe);
	}

	private void atualizarDestinoCartaRumor(String jogadorId, boolean mantida, boolean descartada) {
		ResolucaoRumor atual = resolucaoRumorPorJogador.get(jogadorId);
		if (atual == null) {
			return;
		}
		resolucaoRumorPorJogador.put(jogadorId, new ResolucaoRumor(atual.rumorId(),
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
		List<Especialista> atuais = especialistasPorJogador.getOrDefault(jogadorId, List.of());
		if (atuais.stream().anyMatch(especialista -> especialista.tipo() == detalhes.especialista())) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ESPECIALISTA_DUPLICADO,
					"Jogador já possui especialista do tipo " + detalhes.especialista().name());
		}
		boolean cartaContratada = especialistasPorJogador.values().stream()
				.flatMap(List::stream)
				.anyMatch(especialista -> especialista.id().equals(cartaIdFinal));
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
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId,
				"Falha no teste de Liderança: pagar 2 ouros para contratar " + cartaIdFinal + " ou desistir",
				List.of(OPCAO_PAGAR_DOIS, OPCAO_DESISTIR), opcao -> {
					if (OPCAO_PAGAR_DOIS.equals(opcao)
							&& saldoDisponivelNoPorto(jogadorId) >= CUSTO_ESPECIALISTA_FALHA) {
						debitarOuroNoPorto(jogadorId, CUSTO_ESPECIALISTA_FALHA);
						contratarEspecialista(jogadorId, carta);
						registrarEventoPublico(jogadorId, "ESPECIALISTA",
								"Especialista " + cartaIdFinal + " contratado por 2 ouros");
						registrarMensagemPrivada(jogadorId,
								"Especialista contratado por 2 ouros: " + cartaIdFinal);
					} else {
						registrarMensagemPrivada(jogadorId,
								"Contratação do especialista abandonada: " + cartaIdFinal);
					}
				}), this::avancarTurnoSeSemAcoes);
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
		especialistasPorJogador.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).add(especialista);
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
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.CARTA_NAO_POSSIDA,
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
		usosGloria.add(new UsoGloria(jogadorId, carta, codigo, resultado.detalhe(), resultado.extra()));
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
		String detalhe = "Usou a carta de glória " + cartaId + " (" + codigo + "): " + resultado.detalhe();
		return new ResultadoAcao(detalhe, extra.build(), false);
	}

	public static boolean efeitoGloriaImplementado(String codigo) {
		return switch (codigo == null ? "" : codigo) {
			case EfeitoCarta.APRENDIZ_ADEPTO, EfeitoCarta.SOBREVIVENTE,
					EfeitoCarta.ACUMULAR_EM_QUALQUER_PORTO, EfeitoCarta.CONTRABANDO, EfeitoCarta.MOTIM,
					EfeitoCarta.EXPLORACAO_HABIL, EfeitoCarta.FALSAS_ACUSACOES, EfeitoCarta.TRAMAR,
					EfeitoCarta.O_AZARADO, EfeitoCarta.TRAIDO, EfeitoCarta.NEBLINA, EfeitoCarta.ESCOLTA,
					EfeitoCarta.REPAROS_EMERGENCIAIS, EfeitoCarta.BRINDEM_RAPAZES, EfeitoCarta.PRESA_FACIL,
					EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO, EfeitoCarta.PERDOAR, EfeitoCarta.MALANDRAGEM,
					EfeitoCarta.NAVEGAR_PERFEITAMENTE, EfeitoCarta.RERROLAR_CANHAO,
					EfeitoCarta.RECARGA_RAPIDA, EfeitoCarta.RERROLAR_NAVEGACAO, EfeitoCarta.TIRO_FROUXO,
					EfeitoCarta.EVITAR_ABORDAGEM, EfeitoCarta.RAJADA_DE_VENTO,
					EfeitoCarta.NAVIO_COM_UMA_HISTORIA, EfeitoCarta.AMIZADE_CONVENIENTE,
					EfeitoCarta.VITIMA_DE_INFLUENCIA, EfeitoCarta.DIARIO_DO_CAPITAO,
					EfeitoCarta.SUBORNO_NO_MAR, EfeitoCarta.GRANDE_ESCAPADA, EfeitoCarta.ACABAR_COM_O_RUM,
					EfeitoCarta.SALVE_O_QUE_PUDER, EfeitoCarta.NOVOS_TRUQUES, EfeitoCarta.INTERROGAR,
					EfeitoCarta.ATIVIDADE_NAVAL, EfeitoCarta.ELE_FOI_POR_ALI -> true;
			default -> false;
		};
	}

	private ResultadoEfeitoGloria aplicarEfeitoGloria(String jogadorId, long sequencia, Gloria gloria) {
		return switch (gloria.efeitoCodigo()) {
			case EfeitoCarta.APRENDIZ_ADEPTO -> aplicarAprendizAdepto(jogadorId, sequencia, gloria);
			case EfeitoCarta.SOBREVIVENTE -> aplicarSobrevivente(jogadorId);
			case EfeitoCarta.ACUMULAR_EM_QUALQUER_PORTO -> aplicarAcumularQualquerPorto(jogadorId);
			case EfeitoCarta.CONTRABANDO -> aplicarContrabando(jogadorId, sequencia);
			case EfeitoCarta.MOTIM -> aplicarMotim(jogadorId, sequencia);
			case EfeitoCarta.EXPLORACAO_HABIL -> aplicarExploracaoHabil(jogadorId);
			case EfeitoCarta.FALSAS_ACUSACOES -> aplicarFalsasAcusacoes(jogadorId, sequencia);
			case EfeitoCarta.TRAMAR -> aplicarTramar(jogadorId, sequencia);
			case EfeitoCarta.O_AZARADO -> aplicarOAZarado(jogadorId, sequencia);
			case EfeitoCarta.TRAIDO -> aplicarTraido(jogadorId, sequencia);
			case EfeitoCarta.NEBLINA -> aplicarNeblina(jogadorId);
			case EfeitoCarta.ESCOLTA -> aplicarEscolta(jogadorId, sequencia);
			case EfeitoCarta.REPAROS_EMERGENCIAIS -> aplicarReparosEmergenciais(jogadorId);
			case EfeitoCarta.BRINDEM_RAPAZES -> aplicarBrindemRapazes(jogadorId, sequencia);
			case EfeitoCarta.PRESA_FACIL -> aplicarPresaFacil(jogadorId);
			case EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO -> aplicarRerrolarCombateTripulacao(jogadorId);
			case EfeitoCarta.PERDOAR -> aplicarPerdoar(jogadorId, sequencia, gloria);
			case EfeitoCarta.MALANDRAGEM -> aplicarMalandragem(jogadorId, sequencia, gloria);
			case EfeitoCarta.NAVEGAR_PERFEITAMENTE -> aplicarNavegarPerfeitamente(jogadorId, gloria);
			case EfeitoCarta.RERROLAR_CANHAO -> aplicarRerrolarCanhao(jogadorId);
			case EfeitoCarta.RECARGA_RAPIDA -> aplicarRecargaRapida(jogadorId);
			case EfeitoCarta.RERROLAR_NAVEGACAO -> aplicarRerrolarNavegacao(jogadorId);
			case EfeitoCarta.TIRO_FROUXO -> aplicarTiroFrouxo(jogadorId);
			case EfeitoCarta.EVITAR_ABORDAGEM -> aplicarEvitarAbordagem(jogadorId);
			case EfeitoCarta.RAJADA_DE_VENTO -> aplicarRajadaDeVento(jogadorId);
			case EfeitoCarta.NAVIO_COM_UMA_HISTORIA -> aplicarNavioComHistoria(jogadorId);
			case EfeitoCarta.AMIZADE_CONVENIENTE -> aplicarAmizadeConveniente(jogadorId);
			case EfeitoCarta.VITIMA_DE_INFLUENCIA -> aplicarVitimaDeInfluencia(jogadorId, sequencia);
			case EfeitoCarta.DIARIO_DO_CAPITAO -> aplicarDiarioDoCapitao(jogadorId, sequencia);
			case EfeitoCarta.SUBORNO_NO_MAR -> aplicarSubornoNoMar(jogadorId, sequencia);
			case EfeitoCarta.GRANDE_ESCAPADA -> aplicarGrandeEscapada(jogadorId);
			case EfeitoCarta.ACABAR_COM_O_RUM -> aplicarAcabarComORum(jogadorId);
			case EfeitoCarta.SALVE_O_QUE_PUDER -> aplicarSalveOQuePuder(jogadorId);
			case EfeitoCarta.NOVOS_TRUQUES -> aplicarNovosTruques(jogadorId, sequencia);
			case EfeitoCarta.INTERROGAR -> aplicarInterrogar(jogadorId, sequencia, gloria);
			case EfeitoCarta.ATIVIDADE_NAVAL -> aplicarAtividadeNaval(jogadorId, sequencia, gloria);
			case EfeitoCarta.ELE_FOI_POR_ALI -> aplicarEleFoiPorAli(jogadorId, sequencia);
			default -> throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EFEITO_NAO_IMPLEMENTADO,
					"Efeito de glória não implementado nesta fase: " + gloria.efeitoCodigo());
		};
	}

	private ResultadoEfeitoGloria aplicarNavegarPerfeitamente(String jogadorId, Gloria gloria) {
		TestePericia teste = executarTestePericia(jogadorId, Pericia.NAVEGACAO, "CARTA_GLORIA");
		int acoesAdicionais = teste.sucesso() ? Math.max(1, teste.sucessos()) : 1;
		if (turnoAtual != null && turnoAtual.jogadorId().equals(jogadorId)) {
			turnoAtual.adicionarAcoes(acoesAdicionais);
		}
		ObjetoJson extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("sucesso", teste.sucesso())
				.put("acoesAdicionais", BigDecimal.valueOf(acoesAdicionais))
				.build();
		String detalhe = "Navegar perfeitamente: +" + acoesAdicionais + " ação(ões) adicional(is)";
		return new ResultadoEfeitoGloria(false, detalhe, extra);
	}

	private ResultadoEfeitoGloria aplicarPerdoar(String jogadorId, long sequencia, Gloria gloria) {
		if (tabuleiro == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui tabuleiro para perdão de recompensas");
		}
		List<Nacao> nacoes = new ArrayList<>();
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA && recompensaDe(jogadorId, nacao) > 0) {
				nacoes.add(nacao);
			}
		}
		if (nacoes.isEmpty()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
					"Perdão sem recompensas para remover");
		}
		if (saldoDisponivelNoPorto(jogadorId) < CUSTO_PERDAO_POR_NIVEL) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Perdão exige " + CUSTO_PERDAO_POR_NIVEL + " ouros por nível de recompensa");
		}
		if (nacoes.size() == 1) {
			return aplicarPerdoarNacao(jogadorId, nacoes.get(0));
		}
		List<String> opcoes = nacoes.stream().map(Enum::name).toList();
		return abrirEscolhaGloria(jogadorId, gloria, "Perdão: escolher nação para remover recompensas",
				opcoes, opcao -> {
					try {
						return aplicarPerdoarNacao(jogadorId, Nacao.valueOf(opcao)).detalhe();
					} catch (IllegalArgumentException e) {
						return "Perdão: nação inválida " + opcao;
					}
				});
	}

	private ResultadoEfeitoGloria aplicarPerdoarNacao(String jogadorId, Nacao nacao) {
		int nivel = recompensaDe(jogadorId, nacao);
		if (nivel <= 0) {
			return new ResultadoEfeitoGloria(false,
					"Perdão: " + nacao.name() + " sem recompensa para remover", ObjetoJson.empty());
		}
		int disponivel = saldoDisponivelNoPorto(jogadorId);
		int remover = Math.min(nivel, disponivel / CUSTO_PERDAO_POR_NIVEL);
		if (remover <= 0) {
			return new ResultadoEfeitoGloria(false,
					"Perdão: ouro insuficiente para remover recompensa de " + nacao.name(), ObjetoJson.empty());
		}
		int pago = remover * CUSTO_PERDAO_POR_NIVEL;
		debitarOuroNoPorto(jogadorId, pago);
		int restante = removerRecompensa(jogadorId, nacao, remover);
		versao++;
		String detalhe = "Perdão: removeu " + remover + " nível(is) de recompensa " + nacao.name()
				+ " por " + pago + " ouros; nível restante " + restante;
		ObjetoJson extra = ObjetoJson.builder()
				.put("nacao", nacao.name())
				.put("niveisRemovidos", BigDecimal.valueOf(remover))
				.put("ouroPago", BigDecimal.valueOf(pago))
				.build();
		return new ResultadoEfeitoGloria(false, detalhe, extra);
	}

	private ResultadoEfeitoGloria aplicarMalandragem(String jogadorId, long sequencia, Gloria gloria) {
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		if (posicao == null || !posicao.emPorto()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Malandragem exige que o jogador esteja em um porto");
		}
		List<String> alvos = new ArrayList<>();
		for (String outro : jogadores) {
			if (outro.equals(jogadorId)) {
				continue;
			}
			if (ouroDe(outro) >= OURO_MALANDRAGEM
					&& !possuiEspecialista(outro, TipoEspecialista.COMISSARIO_DE_BORDO)) {
				alvos.add(outro);
			}
		}
		if (alvos.isEmpty()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Malandragem sem alvo elegível (5 ouros e sem comissário de bordo)");
		}
		if (alvos.size() == 1) {
			return aplicarMalandragemAlvo(jogadorId, alvos.get(0));
		}
		return abrirEscolhaGloria(jogadorId, gloria, "Malandragem: escolher jogador para roubar 5 ouros",
				alvos, alvo -> aplicarMalandragemAlvo(jogadorId, alvo).detalhe());
	}

	private ResultadoEfeitoGloria aplicarMalandragemAlvo(String jogadorId, String alvoId) {
		int ouroAlvo = ouroDe(alvoId);
		if (ouroAlvo < OURO_MALANDRAGEM) {
			return new ResultadoEfeitoGloria(false,
					"Malandragem: " + alvoId + " não possui 5 ouros", ObjetoJson.empty());
		}
		definirOuro(alvoId, ouroAlvo - OURO_MALANDRAGEM);
		definirOuro(jogadorId, ouroDe(jogadorId) + OURO_MALANDRAGEM);
		registrarEventoPublico(jogadorId, "MALANDRAGEM",
				"Malandragem: " + jogadorId + " roubou 5 ouros de " + alvoId);
		registrarMensagemPrivada(alvoId, "Malandragem: perdeu 5 ouros para " + jogadorId);
		versao++;
		ObjetoJson extra = ObjetoJson.builder()
				.put("alvo", alvoId)
				.put("ouroRoubado", BigDecimal.valueOf(OURO_MALANDRAGEM))
				.build();
		return new ResultadoEfeitoGloria(false,
				"Malandragem: roubou 5 ouros de " + alvoId, extra);
	}

	private ResultadoEfeitoGloria aplicarAtividadeNaval(String jogadorId, long sequencia, Gloria gloria) {
		if (turnoAtual == null || !turnoAtual.jogadorId().equals(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Atividade naval exige o próprio turno");
		}
		if (!turnoAtual.possuiAcoes()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.SEM_ACOES,
					"Atividade naval exige uma ação disponível");
		}
		if (saldoDisponivelNoPorto(jogadorId) < CUSTO_ATIVIDADE_NAVAL) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Atividade naval exige " + CUSTO_ATIVIDADE_NAVAL + " ouros");
		}
		List<String> opcoes = movimentosNavalDisponiveis();
		if (opcoes.isEmpty()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Atividade naval sem navio NPC em zona com vizinha adjacente");
		}
		if (opcoes.size() == 1) {
			return aplicarMovimentoNpcGloria(jogadorId, opcoes.get(0));
		}
		return abrirEscolhaGloria(jogadorId, gloria,
				"Atividade naval: escolher navio NPC e zona adjacente ("
						+ CUSTO_ATIVIDADE_NAVAL + " ouros e 1 ação)",
				opcoes, opcao -> aplicarMovimentoNpcGloria(jogadorId, opcao).detalhe());
	}

	private List<String> movimentosNavalDisponiveis() {
		List<String> opcoes = new ArrayList<>();
		if (tabuleiro == null) {
			return opcoes;
		}
		for (Npc npc : npcsAtivos.values()) {
			ZonaMaritima zona = tabuleiro.zona(npc.zonaId());
			if (zona == null) {
				continue;
			}
			for (String destino : zona.adjacentes()) {
				opcoes.add(npc.id() + "->" + destino);
			}
		}
		return opcoes;
	}

	private ResultadoEfeitoGloria aplicarMovimentoNpcGloria(String jogadorId, String opcao) {
		int seta = opcao == null ? -1 : opcao.indexOf("->");
		if (seta <= 0 || seta >= opcao.length() - 2) {
			return new ResultadoEfeitoGloria(false, "Atividade naval: opção inválida " + opcao,
					ObjetoJson.empty());
		}
		String npcId = opcao.substring(0, seta).trim();
		String destino = opcao.substring(seta + 2).trim();
		Npc npc = npcsAtivos.values().stream()
				.filter(candidato -> candidato.id().equals(npcId))
				.findFirst().orElse(null);
		if (npc == null || tabuleiro == null) {
			return new ResultadoEfeitoGloria(false, "Atividade naval: NPC não encontrado " + npcId,
					ObjetoJson.empty());
		}
		ZonaMaritima zona = tabuleiro.zona(npc.zonaId());
		if (zona == null || !zona.adjacenteA(destino)) {
			return new ResultadoEfeitoGloria(false,
					"Atividade naval: destino não adjacente a " + npc.zonaId() + ": " + destino,
					ObjetoJson.empty());
		}
		if (saldoDisponivelNoPorto(jogadorId) < CUSTO_ATIVIDADE_NAVAL) {
			return new ResultadoEfeitoGloria(false,
					"Atividade naval: ouro insuficiente para pagar " + CUSTO_ATIVIDADE_NAVAL, ObjetoJson.empty());
		}
		if (turnoAtual == null || !turnoAtual.jogadorId().equals(jogadorId) || !turnoAtual.possuiAcoes()) {
			return new ResultadoEfeitoGloria(false,
					"Atividade naval: ação indisponível no turno de " + jogadorId, ObjetoJson.empty());
		}
		debitarOuroNoPorto(jogadorId, CUSTO_ATIVIDADE_NAVAL);
		turnoAtual.consumirAcao();
		npc.moverPara(destino);
		registrarEventoPublico(jogadorId, "ATIVIDADE_NAVAL",
				"Atividade naval: NPC " + npc.id() + " movido para " + destino);
		registrarMensagemPrivada(jogadorId,
				"Atividade naval: NPC " + npc.id() + " movido para " + destino + " por "
						+ CUSTO_ATIVIDADE_NAVAL + " ouros");
		versao++;
		ObjetoJson extra = ObjetoJson.builder()
				.put("npc", npc.id())
				.put("zona", destino)
				.put("custo", BigDecimal.valueOf(CUSTO_ATIVIDADE_NAVAL))
				.build();
		return new ResultadoEfeitoGloria(false,
				"Atividade naval: NPC " + npc.id() + " movido para " + destino, extra);
	}

	private ResultadoEfeitoGloria aplicarAprendizAdepto(String jogadorId, long sequencia, Gloria gloria) {
		UsoGloria ultimo = null;
		for (int i = usosGloria.size() - 1; i >= 0; i--) {
			UsoGloria uso = usosGloria.get(i);
			if (!uso.jogadorId().equals(jogadorId)) {
				ultimo = uso;
				break;
			}
		}
		if (ultimo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Aprendiz adepto exige uma carta de glória usada por outro jogador");
		}
		if (EfeitoCarta.APRENDIZ_ADEPTO.equals(ultimo.efeito())
				|| ultimo.carta().detalhes().especialista() != null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Aprendiz adepto não pode repetir esta carta: " + ultimo.carta().id());
		}
		ResultadoEfeitoGloria repetido = aplicarEfeitoGloria(jogadorId, sequencia, new Gloria(ultimo.carta()));
		ObjetoJson extra = ObjetoJson.builder()
				.put("cartaRepetida", ultimo.carta().id())
				.put("efeitoRepetido", ultimo.efeito())
				.put("detalheRepetido", repetido.detalhe())
				.build();
		return new ResultadoEfeitoGloria(repetido.escolhaPendente(),
				"Aprendiz adepto repetiu " + ultimo.carta().id() + ": " + repetido.detalhe(), extra);
	}

	private ResultadoEfeitoGloria aplicarSobrevivente(String jogadorId) {
		sobreviventesProtegidos.add(jogadorId);
		return new ResultadoEfeitoGloria(false,
				"Sobrevivente: capitão protegido contra a próxima derrota",
				ObjetoJson.builder().put("protegido", true).build());
	}

	private ResultadoEfeitoGloria aplicarAcumularQualquerPorto(String jogadorId) {
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		if (posicao == null || !posicao.emPorto()) {
			throw new RegraJogoException(RegraJogoException.ACAO_PORTO_INVALIDA,
					"Acumular em qualquer porto exige estar em um porto");
		}
		acumularOuroQualquerPorto.add(jogadorId);
		return new ResultadoEfeitoGloria(false,
				"Acumular em qualquer porto: ouro pode ser enterrado neste porto",
				ObjetoJson.builder().put("porto", posicao.portoId()).build());
	}

	private ResultadoEfeitoGloria aplicarContrabando(String jogadorId, long sequencia) {
		TestePericia teste = executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (teste.sucesso()) {
			bonusContrabandoPorJogador.put(jogadorId, teste.sucessos());
			extra.put("sucessos", BigDecimal.valueOf(teste.sucessos()));
			return new ResultadoEfeitoGloria(false,
					"Contrabando: +" + (2 * teste.sucessos()) + " ouros por carga na próxima venda",
					extra.build());
		}
		Carga perdida = descartarCargaAleatoria(jogadorId);
		extra.put("cargaPerdida", perdida == null ? "" : perdida.id());
		return new ResultadoEfeitoGloria(false,
				"Contrabando falhou: " + (perdida == null ? "nenhuma carga perdida"
						: "carga perdida " + perdida.id()),
				extra.build());
	}

	private ResultadoEfeitoGloria aplicarMotim(String jogadorId, long sequencia) {
		TestePericia teste = executarTestePericia(jogadorId, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Motim: teste de Liderança vencido; nenhum pagamento",
					extra.put("ouroPago", BigDecimal.ZERO).build());
		}
		int disponivel = ouroDe(jogadorId);
		if (disponivel >= 10) {
			definirOuro(jogadorId, disponivel - 10);
			return new ResultadoEfeitoGloria(false, "Motim: falha no teste; pagou 10 ouros",
					extra.put("ouroPago", BigDecimal.TEN).build());
		}
		processarMorteJogador(jogadorId, null, false, false);
		return new ResultadoEfeitoGloria(false, "Motim: falha no teste sem 10 ouros; capitão morreu",
				extra.put("capitaoMorto", true).build());
	}

	private ResultadoEfeitoGloria aplicarExploracaoHabil(String jogadorId) {
		exploracaoHabilAtiva.add(jogadorId);
		TestePericia original = executarTestePericia(jogadorId, Pericia.RASTREAR, "CARTA_GLORIA");
		boolean convertido = !original.sucesso();
		TestePericia teste = convertido ? forcarSucessoUltimoTeste(original) : original;
		ObjetoJson extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("convertido", convertido)
				.build();
		return new ResultadoEfeitoGloria(false,
				"Exploração hábil: " + (convertido ? "falha convertida em sucesso" : "teste já bem-sucedido"),
				extra);
	}

	private ResultadoEfeitoGloria aplicarFalsasAcusacoes(String jogadorId, long sequencia) {
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		if (posicao == null || !posicao.emPorto() || tabuleiro == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_INVALIDA,
					"Falsas acusações exigem estar em um porto");
		}
		TestePericia teste = executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (!teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Falsas acusações falharam no teste de Influência",
					extra.put("recompensaAdicionada", BigDecimal.ZERO).build());
		}
		String alvo = null;
		for (String outro : jogadores) {
			if (outro.equals(jogadorId)) {
				continue;
			}
			PosicaoNavio posOutro = posicoesNavios.get(outro);
			if (posOutro != null && !posOutro.emPorto() && ehPirata(outro)) {
				alvo = outro;
				break;
			}
		}
		if (alvo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Falsas acusações sem jogador pirata no mar");
		}
		Nacao nacao = tabuleiro.porto(posicao.portoId()).nacao();
		if (nacao == null || nacao == Nacao.DESCONHECIDA) {
			nacao = Nacao.INGLATERRA;
		}
		int nivel = adicionarRecompensa(alvo, nacao, 1, "GLORIA_FALSAS_ACUSACOES");
		return new ResultadoEfeitoGloria(false,
				"Falsas acusações: " + alvo + " recebeu recompensa de " + nacao.name(),
				extra.put("alvo", alvo).put("nacao", nacao.name())
						.put("recompensaAdicionada", BigDecimal.ONE)
						.put("recompensaNivel", BigDecimal.valueOf(nivel)).build());
	}

	private ResultadoEfeitoGloria aplicarTramar(String jogadorId, long sequencia) {
		String alvo = outroJogadorNoMar(jogadorId);
		if (alvo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Tramar exige outro jogador no mar");
		}
		Nacao nacao = null;
		for (Nacao candidata : Nacao.values()) {
			if (candidata != Nacao.DESCONHECIDA && recompensaDe(jogadorId, candidata) > 0) {
				nacao = candidata;
				break;
			}
		}
		if (nacao == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
					"Tramar exige uma recompensa para transferir");
		}
		TestePericia teste = executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (!teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Tramar falhou no teste de Influência",
					extra.put("transferida", false).build());
		}
		if (!ehPirata(alvo)) {
			TestePericia resistencia = executarTestePericia(alvo, Pericia.INFLUENCIA,
					"CARTA_GLORIA_RESISTENCIA");
			extra.put("testeResistencia", resistencia.paraJson());
			if (resistencia.sucesso()) {
				return new ResultadoEfeitoGloria(false,
						"Tramar: " + alvo + " resistiu à transferência de recompensa",
						extra.put("transferida", false).put("resistiu", true).build());
			}
		}
		removerRecompensa(jogadorId, nacao, 1);
		int nivel = adicionarRecompensa(alvo, nacao, 1, "GLORIA_TRAMAR");
		return new ResultadoEfeitoGloria(false,
				"Tramar: recompensa de " + nacao.name() + " transferida para " + alvo,
				extra.put("transferida", true).put("alvo", alvo).put("nacao", nacao.name())
						.put("recompensaNivel", BigDecimal.valueOf(nivel)).build());
	}

	private ResultadoEfeitoGloria aplicarOAZarado(String jogadorId, long sequencia) {
		String alvo = null;
		for (String outro : jogadores) {
			if (!outro.equals(jogadorId)
					&& !especialistasPorJogador.getOrDefault(outro, List.of()).isEmpty()) {
				alvo = outro;
				break;
			}
		}
		if (alvo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"O azarado exige outro jogador com especialista");
		}
		List<Especialista> lista = new ArrayList<>(especialistasPorJogador.getOrDefault(alvo, List.of()));
		int indice = aleatoriedade().proximoInt(lista.size());
		Especialista sorteado = lista.get(indice);
		TestePericia teste = executarTestePericia(alvo, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("alvo", alvo)
				.put("especialista", sorteado.id())
				.put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false,
					"O azarado: " + alvo + " resistiu ao teste de Liderança", extra.put("descartado", false).build());
		}
		lista.remove(indice);
		especialistasPorJogador.put(alvo, lista);
		return new ResultadoEfeitoGloria(false,
				"O azarado: " + alvo + " perdeu o especialista " + sorteado.id(),
				extra.put("descartado", true).build());
	}

	private ResultadoEfeitoGloria aplicarTraido(String jogadorId, long sequencia) {
		if (!ehPirata(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Traído exige um capitão pirata");
		}
		TestePericia teste = executarTestePericia(jogadorId, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Traído: teste de Liderança vencido",
					extra.put("ouroPago", BigDecimal.ZERO).build());
		}
		int ouro = ouroDe(jogadorId);
		if (ouro >= 5) {
			definirOuro(jogadorId, ouro - 5);
			return new ResultadoEfeitoGloria(false, "Traído: pagou 5 ouros para continuar",
					extra.put("ouroPago", BigDecimal.valueOf(5)).build());
		}
		if (turnoAtual != null && turnoAtual.jogadorId().equals(jogadorId)) {
			turnoAtual.encerrar();
		}
		return new ResultadoEfeitoGloria(false,
				"Traído: sem 5 ouros; restante do turno encerrado",
				extra.put("ouroPago", BigDecimal.ZERO).put("turnoEncerrado", true).build());
	}

	private ResultadoEfeitoGloria aplicarNeblina(String jogadorId) {
		neblinaCombateAtiva.add(jogadorId);
		return new ResultadoEfeitoGloria(false,
				"Neblina: efeito preparado para " + contextoUso.name(),
				ObjetoJson.builder().put("contexto", contextoUso.name()).put("neblinaAtiva", true).build());
	}

	private ResultadoEfeitoGloria aplicarEscolta(String jogadorId, long sequencia) {
		if (ehPirata(jogadorId)) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
					"Escolta exige não possuir recompensas");
		}
		int ouro = ouroDe(jogadorId);
		if (ouro < 5) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Escolta exige 5 ouros");
		}
		Npc naval = npcsAtivos.values().stream()
				.filter(npc -> npc.categoria() == CategoriaNpc.NAVAL)
				.findFirst().orElse(null);
		if (naval == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Escolta exige um navio naval no tabuleiro");
		}
		definirOuro(jogadorId, ouro - 5);
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		String destino = posicao == null || posicao.zonaId().isBlank() ? naval.zonaId() : posicao.zonaId();
		naval.moverPara(destino);
		return new ResultadoEfeitoGloria(false,
				"Escolta: navio naval " + naval.id() + " movido para " + destino + " por 5 ouros",
				ObjetoJson.builder().put("npc", naval.id()).put("zona", destino)
						.put("custo", BigDecimal.valueOf(5)).build());
	}

	private ResultadoEfeitoGloria aplicarReparosEmergenciais(String jogadorId) {
		int cancelados = 0;
		for (int i = 0; i < impactosPendentesCombate.size(); i++) {
			ImpactoPendente impacto = impactosPendentesCombate.get(i);
			if (jogadorId.equals(impacto.alvoId) && impacto.localPretendido() != LocalImpacto.TRIPULACAO) {
				impactosPendentesCombate.remove(i);
				cancelados++;
				break;
			}
		}
		if (cancelados == 0) {
			cancelados = repararDanosJogador(jogadorId, 1);
		}
		return new ResultadoEfeitoGloria(false,
				"Reparos emergenciais: " + cancelados + " impacto(s) cancelado(s)/reparado(s)",
				ObjetoJson.builder().put("impactosCancelados", BigDecimal.valueOf(cancelados)).build());
	}

	private ResultadoEfeitoGloria aplicarBrindemRapazes(String jogadorId, long sequencia) {
		String alvo = outroJogador(jogadorId);
		if (alvo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Brindem rapazes exige outro jogador");
		}
		TestePericia teste = executarTestePericia(alvo, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("alvo", alvo).put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false,
					"Brindem rapazes: " + alvo + " passou no teste de Liderança",
					extra.put("tripulacaoZerada", false).put("cartaPerdida", "").build());
		}
		definirTripulacaoAtual(alvo, 0);
		sincronizarDanoTripulacao(alvo);
		String cartaPerdida = "";
		List<Carta> mao = new ArrayList<>(preparacao.cartasGloria(alvo));
		if (!mao.isEmpty()) {
			Carta perdida = mao.get(aleatoriedade().proximoInt(mao.size()));
			preparacao.removerCartaGloria(alvo, perdida.id())
					.ifPresent(carta -> descartarCartaGloria(alvo, carta));
			cartaPerdida = perdida.id();
		}
		return new ResultadoEfeitoGloria(false,
				"Brindem rapazes: " + alvo + " perdeu a tripulação" + (cartaPerdida.isEmpty() ? ""
						: " e a carta " + cartaPerdida),
				extra.put("tripulacaoZerada", true).put("cartaPerdida", cartaPerdida).build());
	}

	private ResultadoEfeitoGloria aplicarPresaFacil(String jogadorId) {
		int recompensas = totalRecompensas(jogadorId);
		int dados = Math.min(5, recompensas);
		Rolagem rolagem = dado.rolar(dados);
		int sucessos = rolagem.sucessos();
		return new ResultadoEfeitoGloria(false,
				"Presa fácil: " + sucessos + " sucesso(s) para ignorar impactos",
				ObjetoJson.builder().put("dadosRolados", BigDecimal.valueOf(dados))
						.put("sucessos", BigDecimal.valueOf(sucessos))
						.put("impactosIgnorados", BigDecimal.valueOf(sucessos)).build());
	}

	private ResultadoEfeitoGloria aplicarRerrolarCombateTripulacao(String jogadorId) {
		TestePericia teste = executarTestePericia(jogadorId, Pericia.LIDERANCA, "CARTA_GLORIA");
		return new ResultadoEfeitoGloria(false,
				"Rerrolar combate de tripulação: novo teste de Liderança com " + teste.sucessos() + " sucesso(s)",
				ObjetoJson.builder().put("teste", teste.paraJson()).put("rerrolado", true).build());
	}

	private ResultadoEfeitoGloria aplicarRerrolarCanhao(String jogadorId) {
		TestePericia teste = executarTestePericia(jogadorId, Pericia.NAVEGACAO, "CARTA_GLORIA");
		return new ResultadoEfeitoGloria(false,
				"Rerrolar canhão: novo teste de Navegação com " + teste.sucessos() + " sucesso(s)",
				ObjetoJson.builder().put("teste", teste.paraJson()).put("rerrolado", true).build());
	}

	private ResultadoEfeitoGloria aplicarRecargaRapida(String jogadorId) {
		int impactos = impactosCombateAtual.size();
		int dados = Math.max(1, Math.min(5, impactos));
		Rolagem rolagem = dado.rolar(dados);
		int sucessos = rolagem.sucessos();
		String alvo = combateAtual == null ? null : combateAtual.oponenteDe(jogadorId);
		int causados = 0;
		if (alvo != null && sucessos > 0) {
			for (int i = 0; i < sucessos; i++) {
				aplicarUmPontoDanoParticipante(alvo, LocalImpacto.CASCO);
				causados++;
			}
		}
		return new ResultadoEfeitoGloria(false,
				"Recarga rápida: " + sucessos + " impacto(s) adicional(is)"
						+ (alvo == null ? "" : " em " + alvo),
				ObjetoJson.builder().put("dadosRolados", BigDecimal.valueOf(dados))
						.put("sucessos", BigDecimal.valueOf(sucessos))
						.put("impactosAdicionais", BigDecimal.valueOf(causados))
						.put("alvo", alvo == null ? "" : alvo).build());
	}

	private ResultadoEfeitoGloria aplicarRerrolarNavegacao(String jogadorId) {
		TestePericia teste = executarTestePericia(jogadorId, Pericia.NAVEGACAO, "CARTA_GLORIA");
		return new ResultadoEfeitoGloria(false,
				"Rerrolar navegação: novo teste de Navegação com " + teste.sucessos() + " sucesso(s)",
				ObjetoJson.builder().put("teste", teste.paraJson()).put("rerrolado", true).build());
	}

	private ResultadoEfeitoGloria aplicarTiroFrouxo(String jogadorId) {
		int cancelados = 0;
		for (int i = 0; i < impactosPendentesCombate.size(); i++) {
			ImpactoPendente impacto = impactosPendentesCombate.get(i);
			if (jogadorId.equals(impacto.alvoId)) {
				impactosPendentesCombate.remove(i);
				cancelados++;
				break;
			}
		}
		return new ResultadoEfeitoGloria(false,
				"Tiro frouxo: " + cancelados + " impacto(s) cancelado(s)",
				ObjetoJson.builder().put("impactosCancelados", BigDecimal.valueOf(cancelados)).build());
	}

	private ResultadoEfeitoGloria aplicarEvitarAbordagem(String jogadorId) {
		return new ResultadoEfeitoGloria(false, "Evitar abordagem: abordagem oponente cancelada",
				ObjetoJson.builder().put("abordagemEvitada", true).build());
	}

	private ResultadoEfeitoGloria aplicarRajadaDeVento(String jogadorId) {
		return new ResultadoEfeitoGloria(false, "Rajada de vento: sucesso adicionado à disputa",
				ObjetoJson.builder().put("sucessoAdicionado", BigDecimal.ONE)
						.put("sucessoRemovidoOponente", false).build());
	}

	private ResultadoEfeitoGloria aplicarNavioComHistoria(String jogadorId) {
		navioComHistoriaAtivo.add(jogadorId);
		Navio navio = preparacao == null ? null : preparacao.navio(jogadorId);
		return new ResultadoEfeitoGloria(false, "Navio com uma história: navio preservado para o sucessor",
				ObjetoJson.builder().put("navioPreservado", navio == null ? "" : navio.tipo().name()).build());
	}

	private ResultadoEfeitoGloria aplicarAmizadeConveniente(String jogadorId) {
		TestePericia original = executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		boolean convertido = !original.sucesso();
		TestePericia teste = convertido ? forcarSucessoUltimoTeste(original) : original;
		ObjetoJson extra = ObjetoJson.builder().put("teste", teste.paraJson()).put("convertido", convertido).build();
		return new ResultadoEfeitoGloria(false,
				"Amizade conveniente: " + (convertido ? "falha convertida em sucesso" : "teste já bem-sucedido"),
				extra);
	}

	private ResultadoEfeitoGloria aplicarVitimaDeInfluencia(String jogadorId, long sequencia) {
		String alvo = outroJogadorNoMar(jogadorId);
		if (alvo == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Vítima de influência exige outro jogador no mar");
		}
		Nacao nacao = null;
		for (Nacao candidata : Nacao.values()) {
			if (candidata != Nacao.DESCONHECIDA && recompensaDe(alvo, candidata) > 0) {
				nacao = candidata;
				break;
			}
		}
		if (nacao == null) {
			PosicaoNavio posicao = posicoesNavios.get(jogadorId);
			nacao = tabuleiro != null && posicao != null && posicao.emPorto()
					? tabuleiro.porto(posicao.portoId()).nacao() : Nacao.INGLATERRA;
			if (nacao == null || nacao == Nacao.DESCONHECIDA) {
				nacao = Nacao.INGLATERRA;
			}
		}
		int nivel = adicionarRecompensa(alvo, nacao, 1, "GLORIA_VITIMA_DE_INFLUENCIA");
		return new ResultadoEfeitoGloria(false,
				"Vítima de influência: " + alvo + " recebeu recompensa de " + nacao.name(),
				ObjetoJson.builder().put("alvo", alvo).put("nacao", nacao.name())
						.put("recompensaNivel", BigDecimal.valueOf(nivel)).build());
	}

	private ResultadoEfeitoGloria aplicarDiarioDoCapitao(String jogadorId, long sequencia) {
		Npc naval = npcsAtivos.values().stream()
				.filter(npc -> npc.categoria() == CategoriaNpc.NAVAL)
				.filter(npc -> {
					ZonaMaritima zona = tabuleiro == null ? null : tabuleiro.zona(npc.zonaId());
					return zona != null && !zona.adjacentes().isEmpty();
				})
				.findFirst().orElse(null);
		if (naval == null || tabuleiro == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Diário do capitão exige um navio naval no tabuleiro");
		}
		String origem = naval.zonaId();
		String destino = tabuleiro.zona(origem).adjacentes().get(0);
		naval.moverPara(destino);
		return new ResultadoEfeitoGloria(false,
				"Diário do capitão: " + naval.id() + " moveu de " + origem + " para " + destino,
				ObjetoJson.builder().put("npc", naval.id()).put("origem", origem).put("destino", destino).build());
	}

	private ResultadoEfeitoGloria aplicarSubornoNoMar(String jogadorId, long sequencia) {
		int ouro = ouroDe(jogadorId);
		if (ouro < 5) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Suborno no mar exige 5 ouros");
		}
		definirOuro(jogadorId, ouro - 5);
		return new ResultadoEfeitoGloria(false, "Suborno no mar: pagou 5 ouros para evitar a batalha",
				ObjetoJson.builder().put("custo", BigDecimal.valueOf(5)).put("batalhaEvitada", true).build());
	}

	private ResultadoEfeitoGloria aplicarGrandeEscapada(String jogadorId) {
		if (ataqueMercante != null) {
			int descartadas = ataqueMercante.cartas.size();
			for (Carta carta : ataqueMercante.cartas) {
				preparacao.descartarCartaCarga(carta);
			}
			ataqueMercante.cartas.clear();
			ataqueMercante = null;
			return new ResultadoEfeitoGloria(false,
					"Grande escapada: ataque mercante encerrado; " + descartadas + " carta(s) descartada(s)",
					ObjetoJson.builder().put("ataqueEncerrado", true)
							.put("cartasDescartadas", BigDecimal.valueOf(descartadas)).build());
		}
		return new ResultadoEfeitoGloria(false, "Grande escapada: fuga preparada",
				ObjetoJson.builder().put("fuga", true).put("ataqueEncerrado", false).build());
	}

	private ResultadoEfeitoGloria aplicarAcabarComORum(String jogadorId) {
		TestePericia original = executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		boolean convertido = !original.sucesso();
		TestePericia teste = convertido ? forcarSucessoUltimoTeste(original) : original;
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("convertido", convertido);
		Carga rum = cargaDe(jogadorId).stream()
				.filter(carga -> "RUM".equalsIgnoreCase(carga.mercadoria()))
				.findFirst().orElse(null);
		if (rum != null) {
			List<Carga> restantes = new ArrayList<>(cargaDe(jogadorId));
			restantes.removeIf(carga -> carga.id().equals(rum.id()));
			definirCarga(jogadorId, restantes);
			preparacao.descartarCartaCarga(cartaCargaPorId(rum.id()));
			extra.put("manterCarta", true).put("cargaDescartada", rum.id());
			return new ResultadoEfeitoGloria(false,
					"Acabar com o rum: teste convertido em sucesso; descartou " + rum.id()
							+ " para manter a carta",
					extra.build());
		}
		return new ResultadoEfeitoGloria(false,
				"Acabar com o rum: " + (convertido ? "falha convertida em sucesso" : "teste já bem-sucedido"),
				extra.build());
	}

	private ResultadoEfeitoGloria aplicarSalveOQuePuder(String jogadorId) {
		int reparados = repararDanosJogador(jogadorId, 3);
		return new ResultadoEfeitoGloria(false, "Salve o que puder: " + reparados + " ponto(s) de dano reparado(s)",
				ObjetoJson.builder().put("danosReparados", BigDecimal.valueOf(reparados)).build());
	}

	private ResultadoEfeitoGloria aplicarNovosTruques(String jogadorId, long sequencia) {
		if (preparacao == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Novos truques exige preparação com baralho de glória");
		}
		int embaralhadas = preparacao.embaralharDescarteGloria();
		int compradas = 0;
		for (int i = 0; i < 2; i++) {
			Optional<Carta> carta = preparacao.comprarCarta(TipoCarta.GLORIA);
			if (carta.isEmpty()) {
				break;
			}
			preparacao.adicionarCartaGloria(jogadorId, carta.get());
			compradas++;
		}
		return new ResultadoEfeitoGloria(false,
				"Novos truques: embaralhou " + embaralhadas + " carta(s) e comprou " + compradas,
				ObjetoJson.builder().put("cartasEmbaralhadas", BigDecimal.valueOf(embaralhadas))
						.put("cartasCompradas", BigDecimal.valueOf(compradas))
						.put("devolverCartaAoBaralho", true).build());
	}

	private ResultadoEfeitoGloria aplicarInterrogar(String jogadorId, long sequencia, Gloria gloria) {
		if (preparacao == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Interrogar exige preparação com baralho de rumor");
		}
		Optional<Carta> comprada = preparacao.comprarCarta(TipoCarta.RUMOR);
		if (comprada.isEmpty()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.CONTEUDO_INSUFICIENTE,
					"Sem cartas de rumor para Interrogar");
		}
		Rumor novo = new Rumor(comprada.get());
		Rumor atual = rumorSecretoPrincipal(jogadorId);
		if (atual == null) {
			adicionarRumorSecreto(jogadorId, novo);
			return new ResultadoEfeitoGloria(false, "Interrogar: rumor " + novo.id() + " obtido",
					ObjetoJson.builder().put("rumor", novo.id()).build());
		}
		List<String> opcoes = List.of(atual.id(), novo.id());
		return abrirEscolhaGloria(jogadorId, gloria, "Interrogar: escolher rumor para conservar", opcoes,
				opcao -> {
					removerRumorSecreto(jogadorId, atual.id());
					if (novo.id().equals(opcao)) {
						adicionarRumorSecreto(jogadorId, novo);
						return "Interrogar: rumor " + novo.id() + " conservado";
					}
					adicionarRumorSecreto(jogadorId, atual);
					preparacao.descartarCartaRumor(novo.carta());
					return "Interrogar: rumor " + atual.id() + " conservado";
				});
	}

	private ResultadoEfeitoGloria aplicarEleFoiPorAli(String jogadorId, long sequencia) {
		Npc npc = null;
		String destino = null;
		if (tabuleiro != null) {
			for (Npc candidato : npcsAtivos.values()) {
				ZonaMaritima zona = tabuleiro.zona(candidato.zonaId());
				if (zona != null && !zona.adjacentes().isEmpty()) {
					npc = candidato;
					destino = zona.adjacentes().get(0);
					break;
				}
			}
		}
		if (npc == null || destino == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Ele foi por ali exige um NPC com zona adjacente");
		}
		String origem = npc.zonaId();
		npc.moverPara(destino);
		return new ResultadoEfeitoGloria(false,
				"Ele foi por ali: NPC " + npc.id() + " movido de " + origem + " para " + destino,
				ObjetoJson.builder().put("npc", npc.id()).put("origem", origem).put("destino", destino).build());
	}

	private String outroJogadorNoMar(String jogadorId) {
		for (String outro : jogadores) {
			if (outro.equals(jogadorId)) {
				continue;
			}
			PosicaoNavio posicao = posicoesNavios.get(outro);
			if (posicao != null && !posicao.emPorto()) {
				return outro;
			}
		}
		return null;
	}

	private String outroJogador(String jogadorId) {
		for (String outro : jogadores) {
			if (!outro.equals(jogadorId)) {
				return outro;
			}
		}
		return null;
	}

	private int totalRecompensas(String jogadorId) {
		int total = 0;
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA) {
				total += recompensaDe(jogadorId, nacao);
			}
		}
		return total;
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
			preparacao.descartarCartaCarga(cartaCargaPorId(perdida.id()));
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
					definirTripulacaoAtual(jogadorId, tripulacaoAtualDe(jogadorId) + 1);
					sincronizarDanoTripulacao(jogadorId);
				} else {
					definirDano(jogadorId, local, danoDe(jogadorId, local) - 1);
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

	private ResultadoEfeitoGloria abrirEscolhaGloria(String jogadorId, Gloria gloria, String descricao,
			List<String> opcoes, Function<String, String> continuacao) {
		String idDecisao = "GLORIA_EFEITO_" + (proximoIdDecisao++);
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, jogadorId, descricao, opcoes, opcao -> {
			String detalhe = continuacao.apply(opcao);
			atualizarResolucaoGloria(jogadorId, gloria, detalhe);
		}), this::avancarTurnoSeSemAcoes);
		return new ResultadoEfeitoGloria(true, "Escolha pendente: " + descricao, ObjetoJson.empty());
	}

	private void registrarResolucaoGloria(String jogadorId, Gloria gloria, ResultadoEfeitoGloria resultado) {
		resolucaoGloriaPorJogador.put(jogadorId, new ResolucaoGloria(gloria.id(), gloria.efeitoCodigo(),
				resultado.detalhe(), resultado.escolhaPendente()));
		registrarMensagemPrivada(jogadorId, "Carta de glória " + gloria.id() + " ("
				+ gloria.efeitoCodigo() + "): " + resultado.detalhe());
	}

	private void atualizarResolucaoGloria(String jogadorId, Gloria gloria, String detalhe) {
		resolucaoGloriaPorJogador.put(jogadorId, new ResolucaoGloria(gloria.id(), gloria.efeitoCodigo(),
				detalhe, false));
		registrarMensagemPrivada(jogadorId, "Carta de glória " + gloria.id() + " ("
				+ gloria.efeitoCodigo() + "): " + detalhe);
		versao++;
	}

	private boolean possuiEspecialista(String jogadorId, TipoEspecialista tipo) {
		return especialistasPorJogador.getOrDefault(jogadorId, List.of()).stream()
				.anyMatch(especialista -> especialista.tipo() == tipo);
	}

	private ResultadoAcao executarPassar(String jogadorId) {
		turnoAtual.encerrar();
		return new ResultadoAcao("Passou o turno (ações restantes encerradas)", ObjetoJson.empty(), true);
	}

	private void avancarTurnoSeSemAcoes() {
		if (!encerrada && turnoAtual != null && turnoAtual.acoesRestantes() == 0
				&& !sessaoAportarAtiva(turnoAtual.jogadorId())) {
			encerrarTurnoAtual();
		}
	}

	private void encerrarTurnoAtual() {
		finalizarAcaoPortoAtual();
		String encerrandoId = turnoAtual == null ? null : turnoAtual.jogadorId();
		if (turnoAtual != null) {
			if (encerrandoId != null && !capitaesMortos.contains(encerrandoId)
					&& !sucessoesPendentes.containsKey(encerrandoId)) {
				aplicarFimDeTurno(encerrandoId);
			}
			turnoAtual.encerrar();
			if (encerrandoId != null) {
				efeitosRumorTurnoPorJogador.remove(encerrandoId);
			}
		}
		if (encerrada || rodadaAtual == null) {
			turnoAtual = null;
			return;
		}
		if (rodadaAtual.avancarJogador()) {
			iniciarTurno(rodadaAtual.jogadorAtual());
		} else {
			finalizarRodadaAtual();
			if (!declaracoesVitoria.isEmpty()) {
				finalizarPorDeclaracaoVitoria();
			} else {
				iniciarNovaRodada();
			}
		}
	}

	private void iniciarTurno(String jogadorId) {
		if (!encerrada && sucessoesPendentes.containsKey(jogadorId)) {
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
		turnoAtual = new Turno(jogadorId);
		turnosJogados.merge(jogadorId, 1, Integer::sum);
		aplicarInicioDeTurno(jogadorId);
		montarResumoInicioTurno(jogadorId);
		versao++;
		if (!encerrada && turnoAtual != null && turnoAtual.jogadorId().equals(jogadorId)
				&& decisaoPendente == null) {
			PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
			for (int i = resolucoesEvento.size() - 1; i >= 0; i--) {
				ResolucaoEvento resolucao = resolucoesEvento.get(i);
				if (eventoAtivoId.equals(resolucao.eventoId())) {
					detalheResolvido = resolucao.detalhe();
					break;
				}
			}
		}
		ListaJson mesa = ResumoEventosPublicos.montarMesa(periodo, eventoAtivoId, eventoAtivoNome,
				eventoAtivoTexto, detalheResolvido, nomesPublicos());
		ListaJson outros = ResumoEventosPublicos.agruparOutrosJogadores(periodo, jogadorId,
				this::nomeCapitao, this::nacaoCapitao, nomesPublicos());
		ResumoInicioTurno resumo = new ResumoInicioTurno(id, numeroRodada, turnoDoJogador, mesa, outros);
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
		for (Npc ativo : npcsAtivos.values()) {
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

	private ResultadoComando aplicarEscolhaEvento(String jogadorId, long sequencia, ObjetoJson comando) {
		if (!modoTeste) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"A escolha manual de evento só está disponível no modo teste");
		}
		if (!jogadorId.equals(jogadores.get(0))) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.NAO_ANFITRIAO,
					"Somente o anfitrião escolhe o evento no modo teste");
		}
		if (selecaoEventoPendente.isEmpty() || rodadaAtual == null || rodadaAtual.evento() != null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.DECISAO_INVALIDA,
					"Não há seleção de evento pendente");
		}
		String eventoId = textoObrigatorio(comando, "evento");
		if (eventoId == null) {
			eventoId = textoObrigatorio(comando, "carta");
		}
		if (eventoId == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Informe o evento escolhido no campo 'evento'");
		}
		String escolhido = eventoId;
		boolean disponivel = selecaoEventoPendente.stream().anyMatch(carta -> carta.id().equals(escolhido));
		if (!disponivel) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Evento indisponível ou já utilizado: " + escolhido);
		}
		Optional<Carta> retirada = preparacao == null ? Optional.empty()
				: preparacao.retirarCarta(TipoCarta.EVENTO, escolhido);
		if (retirada.isEmpty()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Evento não está mais disponível: " + escolhido);
		}
		selecaoEventoPendente = List.of();
		Carta cartaEvento = retirada.get();
		Rodada rodada = rodadaAtual;
		iniciarEventoDaRodada(rodada, cartaEvento);
		String detalhe = "Evento escolhido no modo teste: " + cartaEvento.id();
		eventos.add(new Evento(sequencia, jogadorId, ACAO_ESCOLHER_EVENTO, detalhe));
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", ACAO_ESCOLHER_EVENTO)
				.put("aplicado", true)
				.put("evento", cartaEvento.id())
				.put("detalhe", detalhe)
				.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("jogadorAtivo", turnoAtual == null ? "" : turnoAtual.jogadorId())
				.put("acoesRestantes", BigDecimal.valueOf(turnoAtual == null ? 0 : turnoAtual.acoesRestantes()))
				.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		versao++;
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	private ResultadoComando aplicarAdicionarRecursoTeste(String jogadorId, long sequencia, ObjetoJson comando) {
		if (!modoTeste) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Adicionar recursos só está disponível no modo teste");
		}
		if (preparacao == null || !preparacao.revelada()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Adicionar recursos exige uma partida em andamento");
		}
		String tipo = textoObrigatorio(comando, "tipo");
		String detalhe;
		if ("OURO".equals(tipo)) {
			int quantidade;
			try {
				quantidade = comando.getNumber("quantidade").orElse(BigDecimal.ZERO).intValueExact();
				if (quantidade <= 0) {
					throw new ArithmeticException();
				}
				int total = Math.addExact(ouroDe(jogadorId), quantidade);
				definirOuro(jogadorId, total);
			} catch (ArithmeticException e) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
						"Informe uma quantidade válida de ouro");
			}
			detalhe = quantidade + " ouro(s) adicionado(s) ao inventário (modo teste)";
		} else if ("CARGA".equals(tipo)) {
			String cartaId = textoObrigatorio(comando, "carta");
			List<Carga> carga = cargaDe(jogadorId);
			if (carga.size() >= capacidadeDeCarga(jogadorId)) {
				throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMPRA_INVALIDA,
						"Sem espaço livre no porão");
			}
			Carta carta = preparacao.retirarCartaCargaDisponivel(cartaId).orElseThrow(
					() -> registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
							"Carta de carga indisponível: " + cartaId));
			carga.add(new Carga(carta.id(), mercadoriaDaCargaId(carta.id())));
			definirCarga(jogadorId, carga);
			detalhe = "Carga adicionada ao inventário (modo teste): " + carta.id();
		} else {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Tipo de recurso inválido: " + tipo);
		}
		eventos.add(new Evento(sequencia, jogadorId, ACAO_ADICIONAR_RECURSO_TESTE,
				"Recurso adicionado ao inventário (modo teste)"));
		registrarMensagemPrivada(jogadorId, detalhe);
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", ACAO_ADICIONAR_RECURSO_TESTE)
				.put("aplicado", true)
				.put("tipo", tipo)
				.put("detalhe", detalhe)
				.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		versao++;
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	private ResultadoComando aplicarAdicionarCartaTeste(String jogadorId, long sequencia, ObjetoJson comando) {
		if (!modoTeste) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Adicionar cartas ao inventário só está disponível no modo teste");
		}
		if (preparacao == null || !preparacao.revelada()) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Adicionar cartas no modo teste exige uma partida em andamento");
		}
		String tipoTexto = textoObrigatorio(comando, "tipo");
		TipoCarta tipo;
		try {
			tipo = TipoCarta.valueOf(tipoTexto == null ? "" : tipoTexto.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Tipo de carta inválido para o modo teste: " + tipoTexto);
		}
		if (tipo != TipoCarta.MISSAO && tipo != TipoCarta.GLORIA && tipo != TipoCarta.RUMOR) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Tipo de carta não permitido no modo teste: " + tipo.name());
		}
		String cartaId = textoObrigatorio(comando, "carta");
		if (cartaId == null) {
			cartaId = textoObrigatorio(comando, "cartaId");
		}
		if (cartaId == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Informe a carta no campo 'carta'");
		}
		String alvo = textoObrigatorio(comando, "jogador");
		if (alvo == null) {
			alvo = jogadorId;
		}
		validarJogador(alvo);
		if (!alvo.equals(jogadorId) && !jogadorId.equals(jogadores.get(0))) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.NAO_ANFITRIAO,
					"Somente o anfitrião pode adicionar cartas ao inventário de outro jogador");
		}
		Carta carta = cartaDoCatalogo(tipo, cartaId).orElse(null);
		if (carta == null) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Carta não encontrada no catálogo: " + cartaId);
		}
		String idCarta = cartaId;
		String alvoFinal = alvo;
		if (tipo == TipoCarta.GLORIA
				&& preparacao.cartasGloria(alvoFinal).stream().anyMatch(item -> item.id().equals(idCarta))) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Carta de glória já está no inventário de " + alvoFinal + ": " + idCarta);
		}
		if (tipo == TipoCarta.RUMOR && rumoresSecretos(alvoFinal).stream()
				.anyMatch(rumor -> rumor.id().equals(idCarta))) {
			throw registrarRejeicao(jogadorId, sequencia, RegraJogoException.RUMOR_INVALIDO,
					"Rumor já está no inventário de " + alvoFinal + ": " + idCarta);
		}
		String detalhe = switch (tipo) {
			case MISSAO -> adicionarCartaMissaoTeste(alvo, carta);
			case GLORIA -> adicionarCartaGloriaTeste(alvo, carta);
			case RUMOR -> adicionarCartaRumorTeste(alvo, carta);
			default -> throw new IllegalStateException("Tipo inesperado: " + tipo);
		};
		eventos.add(new Evento(sequencia, jogadorId, ACAO_ADICIONAR_CARTA_TESTE, detalhe));
		registrarMensagemPrivada(alvo, detalhe);
		ObjetoJson resultado = ObjetoJson.builder()
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("jogador", jogadorId)
				.put("acao", ACAO_ADICIONAR_CARTA_TESTE)
				.put("aplicado", true)
				.put("tipo", tipo.name())
				.put("carta", carta.id())
				.put("jogadorAlvo", alvo)
				.put("detalhe", detalhe)
				.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("jogadorAtivo", turnoAtual == null ? "" : turnoAtual.jogadorId())
				.put("acoesRestantes", BigDecimal.valueOf(turnoAtual == null ? 0 : turnoAtual.acoesRestantes()))
				.build();
		diarioComandos.registrarResultado(jogadorId, sequencia, resultado);
		versao++;
		return new ResultadoComando(true, false, sequencia, resultado);
	}

	private String adicionarCartaMissaoTeste(String jogadorId, Carta carta) {
		preparacao.retirarCarta(TipoCarta.MISSAO, carta.id());
		sincronizarMissoes();
		Missao ativa = missaoAtivaDoJogador(jogadorId);
		if (ativa != null && !ativa.id().equals(carta.id())) {
			ativa.descartar();
			limparEstadoMissao(jogadorId, ativa.id());
		}
		Missao missao = localizarMissao(carta.id());
		if (missao == null) {
			missao = new Missao(carta);
			missao.reivindicar(jogadorId);
			missoes.add(missao);
		} else if (missao.reivindicadaPor(jogadorId)) {
			// já está na mão do jogador
		} else if (missao.disponivel()) {
			missao.reivindicar(jogadorId);
		} else {
			missoes.remove(missao);
			missao = new Missao(carta);
			missao.reivindicar(jogadorId);
			missoes.add(missao);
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
		if (!capitaesMortos.contains(ativo)) {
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
		boolean turnoAguardando = decisaoPendente != null
				&& ID_DECISAO_SUCESSAO_LOTE.equals(decisaoPendente.id())
				&& jogadorId.equals(decisaoPendente.jogadorId());
		if (turnoAguardando) {
			decisaoPendente = null;
			continuacaoDecisao = null;
			validadorDecisao = null;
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

	public synchronized void definirDecisaoPendente(String idDecisao, String jogadorId, String descricao,
			List<String> opcoes) {
		validarJogador(jogadorId);
		if (idDecisao == null || idDecisao.isBlank() || descricao == null || descricao.isBlank()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Decisão pendente exige identificação e descrição");
		}
		if (decisaoPendente != null && !decisaoPendente.id().equals(idDecisao)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Já existe decisão pendente " + decisaoPendente.id());
		}
		decisaoPendente = new DecisaoPendente(idDecisao, jogadorId, descricao, opcoes == null ? List.of() : opcoes);
		continuacaoDecisao = null;
		validadorDecisao = null;
		versao++;
	}

	/**
	 * Abre uma janela de suspensão: a resolução para neste ponto e só retoma
	 * quando o responsável resolver a decisão. A continuação do gancho e o
	 * avanço pendente não repetem efeitos já calculados.
	 */
	private void abrirJanelaSuspensao(JanelaSuspensao janela, Runnable aposResolver) {
		Objects.requireNonNull(janela, "janela de suspensão é obrigatória");
		validarJogador(janela.jogadorId());
		if (decisaoPendente != null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Já existe decisão pendente " + decisaoPendente.id());
		}
		decisaoPendente = janela.decisaoPendente();
		BiConsumer<String, List<Integer>> continuacao = janela.continuacao();
		validadorDecisao = janela.validador();
		continuacaoDecisao = (opcao, dadosSelecionados) -> {
			continuacao.accept(opcao, dadosSelecionados);
			if (aposResolver != null && !encerrada && decisaoPendente == null) {
				aposResolver.run();
			}
		};
		versao++;
	}

	public synchronized void resolverDecisao(String idDecisao, String jogadorId) {
		validarJogador(jogadorId);
		if (decisaoPendente == null || !decisaoPendente.id().equals(idDecisao)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Não existe decisão pendente com identificação " + idDecisao);
		}
		if (!decisaoPendente.jogadorId().equals(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Somente " + decisaoPendente.jogadorId() + " pode resolver esta decisão");
		}
		BiConsumer<String, List<Integer>> continuacao = continuacaoDecisao;
		decisaoPendente = null;
		continuacaoDecisao = null;
		validadorDecisao = null;
		versao++;
		if (continuacao != null) {
			continuacao.accept("", List.of());
		}
	}

	public synchronized void definirEstadoPrivado(String jogadorId, ObjetoJson privado) {
		validarJogador(jogadorId);
		estadosPrivados.put(jogadorId, privado == null ? ObjetoJson.empty() : privado.copia());
		versao++;
	}

	public synchronized VisaoJogador visaoPara(String jogadorId) {
		validarJogador(jogadorId);
		VisaoPublica publica = visaoPublicaPara(jogadorId);
		VisaoPrivada privada = visaoPrivadaPara(jogadorId);
		VisaoPreparacao preparacaoVisao = preparacao == null ? null : preparacao.visaoPara(jogadorId);
		ObjetoJson privado = estadosPrivados.getOrDefault(jogadorId, ObjetoJson.empty());
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("partida", id)
				.put("versao", BigDecimal.valueOf(versao))
				.put("estado", encerrada ? "ENCERRADA" : "EM_ANDAMENTO")
				.putStrings("jogadores", jogadores)
				.put("eventos", eventosJsonArray())
				.put("privado", privado)
				.put("visaoPublica", publica.paraJson())
				.put("visaoPrivada", privada.paraJson());
		if (preparacaoVisao != null) {
			builder.put("preparacao", preparacaoVisao.paraJson());
		}
		DecisaoPendente decisaoPropria = null;
		String aguardando = "";
		if (decisaoPendente != null) {
			if (decisaoPendente.jogadorId().equals(jogadorId)) {
				decisaoPropria = decisaoPendente;
				builder.put("decisaoPendente", decisaoPendente.paraJson());
			} else {
				aguardando = decisaoPendente.jogadorId();
				builder.put("aguardandoJogador", aguardando);
			}
		}
		return new VisaoJogador(jogadorId, publica, privada, preparacaoVisao, decisaoPropria, aguardando,
				builder.build());
	}

	/**
	 * Visão pública calculada no servidor: idêntica para todos os participantes
	 * e sem dados privados de qualquer jogador.
	 */
	public synchronized VisaoPublica visaoPublicaPara(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("partida", id)
				.put("versao", BigDecimal.valueOf(versao))
				.put("estado", encerrada ? "ENCERRADA" : "EM_ANDAMENTO")
				.put("fase", fasePublica())
				.putStrings("jogadores", jogadores)
				.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("jogadorAtivo", turnoAtual == null ? "" : turnoAtual.jogadorId())
				.put("acoesRestantes", BigDecimal.valueOf(turnoAtual == null ? 0 : turnoAtual.acoesRestantes()))
				.put("acaoPortoUtilizada", turnoAtual != null && turnoAtual.acaoPortoUtilizada())
				.put("aguardandoDecisaoDe", decisaoPendente == null ? "" : decisaoPendente.jogadorId())
				.put("aguardandoJogador", decisaoPendente == null ? "" : decisaoPendente.jogadorId())
				.put("motivoEncerramento", motivoEncerramento)
				.put("condicaoEncerramento", resultado == null ? "" : resultado.condicaoEncerramento())
				.put("desempateUtilizado", resultado == null ? "" : resultado.desempate())
				.put("guerras", guerrasPublicasJson())
				.putStrings("ordemTurnos", rodadaAtual == null ? List.of() : rodadaAtual.ordem())
				.put("etapasRodada", rodadaAtual == null ? ListaJson.empty() : rodadaAtual.etapasJson())
				.put("eventoAtual", rodadaAtual == null ? null : rodadaAtual.eventoJson())
				.put("turno", turnoAtual == null ? NuloJson.INSTANCE : turnoAtual.paraJson())
				.put("testesPericia", testesPericiaJson())
				.put("eventos", eventosJsonArray())
				.put("modoTeste", modoTeste);
		if (!selecaoEventoPendente.isEmpty()) {
			builder.put("selecaoEvento", selecaoEventoJson());
		}
		if (tabuleiro != null) {
			ObjetoJson mesa = tabuleiro.visaoPublicaJson();
			builder.put("tabuleiro", mesa);
			for (String chave : mesa.keys()) {
				builder.put(chave, mesa.get(chave));
			}
		} else {
			builder.put("mapaPlaceholder", false).put("avisoMapa", "");
		}
		builder.put("navios", naviosPublicosJson());
		builder.put("posicoes", posicoesPublicasJson());
		builder.put("npcs", npcsPublicosJson());
		builder.put("emCombate", emCombate());
		builder.put("combate", combateAtual == null ? NuloJson.INSTANCE : combatePublicoJson(jogadorId));
		builder.put("combateTripulacao",
				tripulacaoCombateAtual == null ? NuloJson.INSTANCE : tripulacaoCombateAtual.paraJson());
		builder.put("eventosResolvidos", ListaJson.of(resolucoesEvento.stream()
				.map(ResolucaoEvento::paraJson).toArray(ValorJson[]::new)));
		builder.put("encontrosNpc", ListaJson.of(encontrosNpc.stream()
				.map(EncontroNpc::paraJson).toArray(ValorJson[]::new)));
		builder.put("missoes", missoesPublicasJson());
		builder.put("rumoresVisiveis", rumoresVisiveisJson());
		builder.put("especialistas", especialistasPublicosJson());
		builder.put("gloriaCausas", registrosGloriaJson());
		builder.put("limiteMaoGloria", BigDecimal.valueOf(LIMITE_MAO_GLORIA));
		builder.put("capitaesMortos", ListaJson.ofStrings(List.copyOf(capitaesMortos)));
		builder.put("capitaesEmSucessao", ListaJson.ofStrings(List.copyOf(sucessoesPendentes.keySet())));
		if (!declaracoesVitoria.isEmpty()) {
			List<ValorJson> declaracoesJson = new ArrayList<>(declaracoesVitoria.size());
			for (DeclaracaoRegistrada declaracao : declaracoesVitoria) {
				declaracoesJson.add(declaracao.paraJson());
			}
			builder.put("declaracoesVitoria", ListaJson.of(declaracoesJson.toArray(ValorJson[]::new)));
			builder.put("declaracaoVitoria",
					declaracoesVitoria.get(declaracoesVitoria.size() - 1).paraJson());
		}
		if (resultado != null) {
			builder.put("resultado", resultado.paraJson());
			builder.putStrings("vencedores", resultado.vencedores());
		}
		if (ataqueMercante != null) {
			builder.put("ataqueMercante", ataqueMercanteJson());
		}
		return new VisaoPublica(builder.build());
	}

	/**
	 * Visão pública do combate naval com o estado atual dos dois participantes
	 * (casco, velame, tripulação, canhões, carga e destruídos), fase corrente,
	 * impactos já aplicados e o papel do destinatário (agressor, defensor,
	 * controlador de NPC ou espectador). Não expõe mão, carga nem cartas
	 * privadas de qualquer jogador.
	 */
	private ObjetoJson combatePublicoJson(String visualizadorId) {
		Combate combate = combateAtual;
		if (combate == null) {
			return ObjetoJson.empty();
		}
		ObjetoJson.Builder builder = ObjetoJson.builder();
		ObjetoJson base = combate.paraJson();
		for (String chave : base.keys()) {
			builder.put(chave, base.get(chave));
		}
		builder.put("numero", BigDecimal.valueOf(combates.indexOf(combate) + 1));
		builder.put("fase", combate.encerrado() || etapaCombate == null ? "" : etapaCombate.name());
		String papel = "ESPECTADOR";
		String controlado = "";
		if (visualizadorId != null && visualizadorId.equals(combate.agressorId())) {
			papel = "AGRESSOR";
		} else if (visualizadorId != null && visualizadorId.equals(combate.defensorId())) {
			papel = "DEFENSOR";
		} else if (visualizadorId != null) {
			for (String participante : List.of(combate.agressorId(), combate.defensorId())) {
				ControleNpc controle = controlesNpc.get(participante);
				if (controle != null && visualizadorId.equals(controle.controladorId())) {
					papel = "CONTROLADOR_NPC";
					controlado = participante;
					break;
				}
			}
		}
		builder.put("papel", papel);
		if (!controlado.isBlank()) {
			builder.put("participanteControlado", controlado);
		}
		String zonaId = zonaDoParticipanteCombate(combate.agressorId());
		if (zonaId.isBlank()) {
			zonaId = zonaDoParticipanteCombate(combate.defensorId());
		}
		String zonaNome = nomeZona(zonaId);
		builder.put("zonaId", zonaId);
		builder.put("zonaNome", zonaNome == null || zonaNome.isBlank() ? "Mar das Antilhas" : zonaNome);
		builder.put("participantes", ListaJson.of(
				participanteCombateJson(combate.agressorId(), "AGRESSOR"),
				participanteCombateJson(combate.defensorId(), "DEFENSOR")));
		List<ValorJson> impactos = new ArrayList<>(impactosCombateAtual.size());
		for (ImpactoCombate impacto : impactosCombateAtual) {
			impactos.add(impacto.paraJson());
		}
		builder.put("impactos", ListaJson.of(impactos.toArray(ValorJson[]::new)));
		builder.put("impactosPendentes", BigDecimal.valueOf(impactosPendentesCombate.size()));
		return builder.build();
	}

	private String zonaDoParticipanteCombate(String participanteId) {
		if (jogadores.contains(participanteId)) {
			return zonaDoJogador(participanteId);
		}
		return npcPorId(participanteId).map(Npc::zonaId).orElse("");
	}

	private ObjetoJson participanteCombateJson(String participanteId, String papel) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", participanteId)
				.put("papel", papel)
				.put("tipo", tipoParticipanteCombate(participanteId).name())
				.put("nome", participanteId);
		int casco;
		int cascoMax;
		int velame;
		int velameMax;
		int tripulacao;
		int tripulacaoMax;
		int canhoes;
		int canhoesMax;
		int carga;
		int cargaMax;
		int manobrabilidade;
		int navegacao;
		int lideranca;
		if (jogadores.contains(participanteId)) {
			Capitao capitao = preparacao == null ? null : preparacao.capitao(participanteId);
			Navio navio = preparacao == null ? null : preparacao.navio(participanteId);
			String nacionalidade = capitao == null || capitao.nacionalidade() == null
					? "" : capitao.nacionalidade().name();
			builder.put("capitaoId", capitao == null || capitao.id() == null ? "" : capitao.id());
			builder.put("capitaoNome", capitao == null || capitao.nome() == null ? "" : capitao.nome());
			builder.put("nacionalidade", nacionalidade);
			builder.put("categoria", "");
			builder.put("navioTipo", navio == null ? "" : navio.tipo().name());
			builder.put("navioTipoRotulo", navio == null ? "" : navio.tipo().rotulo());
			int rigidez = navio == null ? 0 : navio.rigidez();
			cascoMax = rigidez;
			casco = Math.max(0, rigidez - danoDe(participanteId, LocalImpacto.CASCO));
			velameMax = rigidez;
			velame = Math.max(0, rigidez - danoDe(participanteId, LocalImpacto.MASTROS));
			tripulacaoMax = navio == null ? 0 : navio.tripulacao();
			tripulacao = tripulacaoAtualDe(participanteId);
			canhoesMax = navio == null ? 0 : navio.canhoes();
			canhoes = canhoesAtuaisParticipante(participanteId);
			cargaMax = navio == null ? 0 : navio.carga();
			carga = Math.max(0, cargaMax - danoDe(participanteId, LocalImpacto.CARGA));
			manobrabilidade = navio == null ? 0 : navio.manobrabilidade();
			navegacao = capitao == null ? 0 : capitao.valor(Pericia.NAVEGACAO);
			lideranca = liderancaParticipante(participanteId);
		} else {
			Npc npc = npcPorId(participanteId).orElse(null);
			Navio navio = npc == null ? null : npc.navioBase();
			builder.put("capitaoId", "");
			builder.put("capitaoNome", npc == null || npc.capitao() == null ? "" : npc.capitao());
			builder.put("nacionalidade", npc == null || npc.nacao() == null ? "" : npc.nacao().name());
			builder.put("categoria", npc == null || npc.categoria() == null ? "" : npc.categoria().name());
			builder.put("navioTipo", npc == null || npc.embarcacao() == null ? "" : npc.embarcacao().name());
			builder.put("navioTipoRotulo",
					npc == null || npc.embarcacao() == null ? "" : npc.embarcacao().rotulo());
			cascoMax = navio == null ? 0 : navio.rigidez();
			casco = Math.max(0, cascoMax - (npc == null ? 0 : npc.dano(LocalImpacto.CASCO)));
			velameMax = cascoMax;
			velame = Math.max(0, velameMax - (npc == null ? 0 : npc.dano(LocalImpacto.MASTROS)));
			tripulacaoMax = navio == null ? 0 : navio.tripulacao();
			tripulacao = npc == null ? 0 : npc.tripulacaoAtual();
			canhoesMax = navio == null ? 0 : navio.canhoes();
			canhoes = npc == null ? 0 : npc.canhoesAtuais();
			cargaMax = navio == null ? 0 : navio.carga();
			carga = Math.max(0, cargaMax - (npc == null ? 0 : npc.dano(LocalImpacto.CARGA)));
			manobrabilidade = navio == null ? 0 : navio.manobrabilidade();
			navegacao = npc == null ? 0 : npc.pericias().navegacao();
			lideranca = npc == null ? 0 : npc.pericias().lideranca();
		}
		List<String> destruidos = new ArrayList<>();
		for (LocalImpacto local : LocalImpacto.values()) {
			if (localDestruidoParticipante(participanteId, local)) {
				destruidos.add(local.name());
			}
		}
		builder.put("casco", BigDecimal.valueOf(casco))
				.put("cascoMax", BigDecimal.valueOf(cascoMax))
				.put("velame", BigDecimal.valueOf(velame))
				.put("velameMax", BigDecimal.valueOf(velameMax))
				.put("tripulacao", BigDecimal.valueOf(tripulacao))
				.put("tripulacaoMax", BigDecimal.valueOf(tripulacaoMax))
				.put("canhoes", BigDecimal.valueOf(canhoes))
				.put("canhoesMax", BigDecimal.valueOf(canhoesMax))
				.put("carga", BigDecimal.valueOf(carga))
				.put("cargaMax", BigDecimal.valueOf(cargaMax))
				.put("manobrabilidade", BigDecimal.valueOf(manobrabilidade))
				.put("navegacao", BigDecimal.valueOf(navegacao))
				.put("lideranca", BigDecimal.valueOf(lideranca))
				.put("afundado", localDestruidoParticipante(participanteId, LocalImpacto.CASCO))
				.put("destruidos", ListaJson.ofStrings(destruidos));
		return builder.build();
	}

	private ObjetoJson ataqueMercanteJson() {
		if (ataqueMercante == null) {
			return ObjetoJson.empty();
		}
		List<ValorJson> cartas = new ArrayList<>(ataqueMercante.cartas.size());
		for (Carta carta : ataqueMercante.cartas) {
			cartas.add(cartaCargaAtaqueJson(carta));
		}
		ObjetoJson.Builder cancelados = ObjetoJson.builder();
		for (Map.Entry<LocalImpacto, Integer> entrada : ataqueMercante.impactosCancelados.entrySet()) {
			cancelados.put(entrada.getKey().name(), BigDecimal.valueOf(entrada.getValue()));
		}
		return ObjetoJson.builder()
				.put("jogador", ataqueMercante.jogadorId)
				.put("zona", ataqueMercante.zonaId)
				.put("ficha", ataqueMercante.ficha.id())
				.put("nacionalidade", ataqueMercante.nacionalidade.name())
				.put("sucessosRestantes", BigDecimal.valueOf(ataqueMercante.sucessosRestantes))
				.put("falhasRestantes", BigDecimal.valueOf(ataqueMercante.falhasRestantes))
				.put("impactosCancelados", cancelados.build())
				.put("fugasCanceladas", BigDecimal.valueOf(ataqueMercante.fugasCanceladas))
				.put("cartas", ListaJson.of(cartas.toArray(ValorJson[]::new)))
				.build();
	}

	private ObjetoJson cartaCargaAtaqueJson(Carta carta) {
		DetalhesCarta detalhes = carta.detalhes();
		ObjetoJson.Builder impactos = ObjetoJson.builder();
		for (LocalImpacto local : LocalImpacto.values()) {
			int valor = detalhes.impacto(local);
			if (valor > 0) {
				impactos.put(local.name().toLowerCase(Locale.ROOT), BigDecimal.valueOf(valor));
			}
		}
		return ObjetoJson.builder()
				.put("id", carta.id())
				.put("mercadoria", mercadoriaDaCargaId(carta.id()))
				.put("saqueOuro", BigDecimal.valueOf(detalhes.saqueOuro()))
				.put("fuga", BigDecimal.valueOf(detalhes.iconeFuga()))
				.put("impactos", impactos.build())
				.put("placeholder", carta.placeholder())
				.put("dadosProvisorios", carta.possuiDadosCargaProvisorios())
				.build();
	}

	private ListaJson npcsPublicosJson() {
		List<ValorJson> valores = new ArrayList<>(npcsAtivos.size());
		for (Npc npc : npcsAtivos.values()) {
			valores.add(npc.paraJson());
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	/**
	 * Visão privada calculada exclusivamente para o destinatário.
	 */
	public synchronized VisaoPrivada visaoPrivadaPara(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		ObjetoJson estadoPrivado = estadosPrivados.getOrDefault(jogadorId, ObjetoJson.empty());
		ObjetoJson preparacaoPrivada = preparacao == null ? ObjetoJson.empty()
				: preparacao.visaoPara(jogadorId).privada();
		ObjetoJson recursos = montarRecursos(jogadorId, preparacaoPrivada, estadoPrivado);
		ObjetoJson.Builder builder = ObjetoJson.builder().put("jogador", jogadorId);
		ResumoInicioTurno resumo = resumoTurnoPorJogador.get(jogadorId);
		if (resumo != null && !resumo.lido()) {
			builder.put("resumoTurno", resumo.paraJson());
		}
		builder.put("recursos", recursos)
				.put("dados", estadoPrivado)
				.put("mensagensPrivadas", mensagensPrivadasJson(jogadorId));
		com.dsg.nexusmod.mermar.dominio.Evento clemencia = eventoClemenciaAtivo();
		if (clemencia != null) {
			boolean usado = perdoesUsados.contains(clemencia.id() + ":" + jogadorId);
			boolean disponivel = !encerrada && !usado && turnoAtual != null
					&& turnoAtual.jogadorId().equals(jogadorId) && decisaoPendente == null
					&& !emCombate() && ataqueMercante == null;
			builder.put("clemencia", ObjetoJson.builder()
					.put("evento", clemencia.id())
					.put("custo", BigDecimal.valueOf(5))
					.put("usado", usado)
					.put("disponivel", disponivel)
					.put("saldoSuficiente", saldoDisponivelNoPorto(jogadorId) >= 5)
					.build());
		}
		if (decisaoPendente != null && decisaoPendente.jogadorId().equals(jogadorId)) {
			builder.put("decisaoPendente", decisaoPendente.paraJson());
		}
		if (ataqueMercante != null && ataqueMercante.jogadorId.equals(jogadorId)) {
			builder.put("ataqueMercante", ataqueMercanteJson());
		}
		ObjetoJson relatorioAtaque = relatoriosAtaqueMercante.get(jogadorId);
		if (relatorioAtaque != null) {
			builder.put("relatorioAtaqueMercante", relatorioAtaque);
		}
		if (acaoPortoAtual != null && acaoPortoAtual.jogadorId().equals(jogadorId)) {
			builder.put("porto", acaoPortoPrivadoJson());
		}
		Saque.Oportunidade saque = saquesPendentes.get(jogadorId);
		if (saque != null) {
			builder.put("saquePendente", saque.paraJson());
		}
		SucessaoPendente sucessao = sucessoesPendentes.get(jogadorId);
		if (sucessao != null) {
			ObjetoJson.Builder sucessaoBuilder = ObjetoJson.builder()
					.put("motivo", sucessao.motivo.name())
					.put("escolhaPendente", sucessao.escolhaPendente())
					.put("capitao", sucessao.capitao == null ? "" : sucessao.capitao.id())
					.put("portoOrigem", sucessao.capitao == null ? "" : sucessao.capitao.portoOrigem())
					.put("navio", sucessao.navioEscolhido == null ? "" : sucessao.navioEscolhido.name());
			if (preparacao != null && preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA
					&& sucessao.escolhaPendente()) {
				sucessaoBuilder
						.put("lote", preparacao.capitaesDisponiveisSucessaoJson(jogadorId))
						.put("capitaesRestantesNoLote",
								BigDecimal.valueOf(preparacao.capitaesRestantesNoLote(jogadorId)));
			}
			builder.put("sucessaoPendente", sucessaoBuilder.build());
		}
		if (!preparacaoPrivada.isEmpty()) {
			builder.put("preparacao", preparacaoPrivada);
		}
		return new VisaoPrivada(jogadorId, builder.build());
	}

	private ListaJson eventosJsonArray() {
		List<ValorJson> eventosJson = new ArrayList<>(eventos.size());
		for (Evento evento : eventos) {
			eventosJson.add(evento.paraJson());
		}
		return ListaJson.of(eventosJson.toArray(ValorJson[]::new));
	}

	private ListaJson guerrasPublicasJson() {
		List<ValorJson> guerrasJson = new ArrayList<>();
		for (Nacao primeira : Nacao.values()) {
			Set<Nacao> adversarias = guerras.get(primeira);
			if (adversarias == null) {
				continue;
			}
			for (Nacao segunda : adversarias) {
				if (primeira.ordinal() < segunda.ordinal()) {
					guerrasJson.add(ObjetoJson.builder()
							.put("primeira", primeira.name())
							.put("segunda", segunda.name())
							.build());
				}
			}
		}
		return ListaJson.of(guerrasJson.toArray(ValorJson[]::new));
	}

	private ListaJson mensagensPrivadasJson(String jogadorId) {
		List<ValorJson> mensagens = new ArrayList<>();
		for (MensagemPrivada mensagem : mensagensPrivadas) {
			if (mensagem.destinatarioId().equals(jogadorId)) {
				mensagens.add(mensagem.paraJson());
			}
		}
		return ListaJson.of(mensagens.toArray(ValorJson[]::new));
	}

	private ListaJson testesPericiaJson() {
		List<ValorJson> testes = new ArrayList<>(testesPericia.size());
		for (TestePericia teste : testesPericia) {
			testes.add(teste.paraJson());
		}
		return ListaJson.of(testes.toArray(ValorJson[]::new));
	}

	private ObjetoJson missaoPrivadaJson(Missao missao, String jogadorId) {
		ObjetoJson base = missao.paraJson();
		String conclusaoZona = missao.metadado("conclusao-zona");
		boolean postos = EfeitoCarta.POSTOS_COMERCIAIS_HOLANDESES.equals(missao.detalhes().efeito().codigo());
		boolean eventos = EfeitoCarta.MERCADORES_FRANCESES_DEVEM_MORRER
				.equals(missao.detalhes().efeito().codigo());
		if (conclusaoZona.isBlank() && !postos && !eventos) {
			return base;
		}
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (String chave : base.keys()) {
			builder.put(chave, base.get(chave));
		}
		if (!conclusaoZona.isBlank()) {
			builder.put("conclusaoZona", conclusaoZona);
		}
		if (postos) {
			builder.put("postosEstabelecidos",
					BigDecimal.valueOf(portosMissao(jogadorId, missao.id()).size()))
					.put("postosNecessarios", BigDecimal.valueOf(missao.parametroInteiro("postos", 4)))
					.putStrings("portosComPostos", List.copyOf(portosMissao(jogadorId, missao.id())));
		}
		if (eventos) {
			builder.put("eventosConcluidos", BigDecimal.valueOf(contadorMissao(jogadorId, missao.id())))
					.put("eventosNecessarios", BigDecimal.valueOf(missao.parametroInteiro("eventos-necessarios", 3)));
		}
		return builder.build();
	}

	private ObjetoJson montarRecursos(String jogadorId, ObjetoJson preparacaoPrivada, ObjetoJson estadoPrivado) {		Map<String, ValorJson> valores = new LinkedHashMap<>();
		for (String chave : List.of("capitao", "navio", "posicao", "locaisImpacto", "tripulacao", "ouro",
				"cartasGloria")) {
			ValorJson valor = preparacaoPrivada.get(chave);
			if (valor != null) {
				valores.put(chave, valor);
			}
		}
		for (String chave : estadoPrivado.keys()) {
			valores.put(chave, estadoPrivado.get(chave));
		}
		valores.putIfAbsent("carga", ListaJson.empty());
		if (!valores.containsKey("cartas")) {
			ValorJson cartasGloria = valores.get("cartasGloria");
			valores.put("cartas", cartasGloria == null ? ListaJson.empty() : cartasGloria);
		}
		Missao missao = missaoAtivaDoJogador(jogadorId);
		if (missao != null) {
			valores.put("missao", missaoPrivadaJson(missao, jogadorId));
		} else {
			valores.putIfAbsent("missao", NuloJson.INSTANCE);
		}
		List<Rumor> rumoresSecretosJogador = rumoresSecretos(jogadorId);
		Rumor rumor = rumoresSecretosJogador.isEmpty() ? null : rumoresSecretosJogador.get(0);
		if (rumor != null) {
			valores.put("rumor", rumor.paraJson());
			valores.put("rumores", ListaJson.of(rumoresSecretosJogador.stream().map(Rumor::paraJson)
					.toArray(ValorJson[]::new)));
		} else {
			valores.putIfAbsent("rumor", NuloJson.INSTANCE);
		}
		valores.putIfAbsent("modificacoes", ListaJson.empty());
		valores.putIfAbsent("armasEspeciais", ListaJson.empty());
		List<Especialista> especialistas = especialistasPorJogador.getOrDefault(jogadorId, List.of());
		if (!especialistas.isEmpty()) {
			valores.put("especialistas", ListaJson.of(especialistasParaJson(especialistas)
					.toArray(ValorJson[]::new)));
		} else {
			valores.putIfAbsent("especialistas", ListaJson.empty());
		}
		List<Carta> gloriaDescartada = cartasGloriaParaRecolherPorJogador.getOrDefault(jogadorId, List.of());
		if (!gloriaDescartada.isEmpty()) {
			valores.put("cartasGloriaDescartadas", ListaJson.ofStrings(
					gloriaDescartada.stream().map(Carta::id).toList()));
		}
		List<Rumor> visiveis = rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of());
		if (!visiveis.isEmpty()) {
			valores.put("rumoresVisiveis", ListaJson.of(visiveis.stream().map(Rumor::paraJson)
					.toArray(ValorJson[]::new)));
		}
		ResolucaoRumor resolucaoRumor = resolucaoRumorPorJogador.get(jogadorId);
		if (resolucaoRumor != null) {
			valores.put("resolucaoRumor", resolucaoRumor.paraJson());
		}
		ResolucaoGloria resolucaoGloria = resolucaoGloriaPorJogador.get(jogadorId);
		if (resolucaoGloria != null) {
			valores.put("resolucaoGloria", resolucaoGloria.paraJson());
		}
		if (!valores.containsKey("tripulacaoAtual")) {
			ValorJson tripulacao = valores.get("tripulacao");
			valores.put("tripulacaoAtual", tripulacao == null ? new NumeroJson(BigDecimal.ZERO) : tripulacao);
		}
		if (!valores.containsKey("danos")) {
			valores.put("danos", danosZeradosJson());
		}
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (Map.Entry<String, ValorJson> entrada : valores.entrySet()) {
			builder.put(entrada.getKey(), entrada.getValue());
		}
		int enterrado = ouroEnterrado.getOrDefault(jogadorId, 0);
		int secretos = OuroEnterrado.pontosSecretos(enterrado);
		builder.put("ouroEnterrado", BigDecimal.valueOf(enterrado));
		builder.put("pontosSecretos", BigDecimal.valueOf(secretos));
		builder.put("pontuacaoTotal", BigDecimal.valueOf(
				(tabuleiro == null ? 0 : tabuleiro.gloriaPorJogador().getOrDefault(jogadorId, 0)) + secretos));
		return builder.build();
	}

	private ObjetoJson posicoesPublicasJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (preparacao == null || !preparacao.revelada()) {
			return builder.build();
		}
		for (String jogador : jogadores) {
			PosicaoNavio posicao = posicoesNavios.get(jogador);
			if (posicao != null) {
				builder.put(jogador, posicao.paraJson());
			}
		}
		return builder.build();
	}

	private ListaJson missoesPublicasJson() {
		return ListaJson.of(missoes.stream().map(Missao::paraJson).toArray(ValorJson[]::new));
	}

	private ListaJson rumoresVisiveisJson() {
		List<ValorJson> valores = new ArrayList<>();
		for (Map.Entry<String, List<Rumor>> entrada : rumoresVisiveisPorJogador.entrySet()) {
			for (Rumor rumor : entrada.getValue()) {
				valores.add(ObjetoJson.builder()
						.put("jogador", entrada.getKey())
						.put("rumor", rumor.paraJson())
						.build());
			}
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private List<ValorJson> especialistasParaJson(List<Especialista> especialistas) {
		List<ValorJson> valores = new ArrayList<>(especialistas.size());
		for (Especialista especialista : especialistas) {
			valores.add(especialista.paraJson());
		}
		return valores;
	}

	private ListaJson especialistasPublicosJson() {
		List<ValorJson> valores = new ArrayList<>();
		for (List<Especialista> lista : especialistasPorJogador.values()) {
			valores.addAll(especialistasParaJson(lista));
		}
		return ListaJson.of(valores.toArray(ValorJson[]::new));
	}

	private ListaJson registrosGloriaJson() {
		return ListaJson.of(registrosGloria.stream().map(RegistroGloria::paraJson)
				.toArray(ValorJson[]::new));
	}

	private ListaJson naviosPublicosJson() {
		List<ValorJson> naviosJson = new ArrayList<>();
		if (preparacao == null || !preparacao.revelada()) {
			return ListaJson.of(naviosJson.toArray(ValorJson[]::new));
		}
		for (String jogador : jogadores) {
			PosicaoNavio posicao = posicoesNavios.get(jogador);
			if (posicao == null) {
				continue;
			}
			Capitao capitao = preparacao.capitao(jogador);
			Navio navio = preparacao.navio(jogador);
			naviosJson.add(ObjetoJson.builder()
					.put("jogador", jogador)
					.put("posicao", posicao.paraJson())
					.put("capitao", capitaoPublicoJson(capitao))
					.put("navio", navioPublicoJson(navio))
					.put("gloriaPublica", BigDecimal.valueOf(tabuleiro == null ? 0
							: tabuleiro.gloriaPorJogador().getOrDefault(jogador, 0)))
					.put("recompensas", ListaJson.empty())
					.build());
		}
		return ListaJson.of(naviosJson.toArray(ValorJson[]::new));
	}

	private static ObjetoJson capitaoPublicoJson(Capitao capitao) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", capitao.id())
				.put("nome", capitao.nome())
				.put("nacionalidade", capitao.nacionalidade().name())
				.put("portoOrigem", capitao.portoOrigem())
				.put("pericias", ObjetoJson.builder()
						.put("navegacao", BigDecimal.valueOf(capitao.pericias().navegacao()))
						.put("rastrear", BigDecimal.valueOf(capitao.pericias().rastrear()))
						.put("lideranca", BigDecimal.valueOf(capitao.pericias().lideranca()))
						.put("influencia", BigDecimal.valueOf(capitao.pericias().influencia()))
						.build())
				.put("habilidadeEspecial", capitao.habilidadeEspecial())
				.put("placeholder", capitao.placeholder());
		if (capitao.habilidade() != null) {
			builder.put("habilidade", capitao.habilidade().paraJson());
		}
		return builder.build();
	}

	private static ObjetoJson navioPublicoJson(Navio navio) {
		return ObjetoJson.builder()
				.put("id", navio.id())
				.put("tipo", navio.tipo().name())
				.put("tipoRotulo", navio.tipo().rotulo())
				.put("rigidez", BigDecimal.valueOf(navio.rigidez()))
				.put("carga", BigDecimal.valueOf(navio.carga()))
				.put("tripulacao", BigDecimal.valueOf(navio.tripulacao()))
				.put("canhoes", BigDecimal.valueOf(navio.canhoes()))
				.put("manobrabilidade", BigDecimal.valueOf(navio.manobrabilidade()))
				.put("placeholder", navio.placeholder())
				.build();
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
			PosicaoNavio posicao = posicoesNavios.computeIfAbsent(jogador, this::posicaoInicialDe);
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

	public synchronized void definirAleatoriedade(Aleatoriedade aleatoriedade) {
		this.aleatoriedadeExplicita = aleatoriedade;
	}

	/** Ativa o modo teste: eventos escolhidos manualmente e cartas adicionadas ao inventário. */
	public synchronized void definirModoTeste(boolean ativo) {
		this.modoTeste = ativo;
	}

	public synchronized boolean modoTeste() {
		return modoTeste;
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
		return List.copyOf(eventosAtivos);
	}

	public synchronized List<ResolucaoEvento> resolucoesEvento() {
		return List.copyOf(resolucoesEvento);
	}

	public synchronized Optional<ResolucaoEvento> ultimaResolucaoEvento() {
		return resolucoesEvento.isEmpty() ? Optional.empty()
				: Optional.of(resolucoesEvento.get(resolucoesEvento.size() - 1));
	}

	private ObjetoJson selecaoEventoJson() {
		List<ValorJson> opcoes = new ArrayList<>(selecaoEventoPendente.size());
		for (Carta carta : selecaoEventoPendente) {
			ObjetoJson.Builder opcao = ObjetoJson.builder()
					.put("id", carta.id())
					.put("texto", carta.texto())
					.put("efeitoResolvido", carta.efeitoResolvido())
					.put("placeholder", carta.placeholder())
					.put("efeitoCodigo", carta.detalhes().efeito().codigo())
					.put("efeitoConfirmado", carta.detalhes().possuiEfeitoConfirmado())
					.put("manterEvento", carta.detalhes().evento().manter());
			if (!carta.detalhes().nome().isEmpty()) {
				opcao.put("nome", carta.detalhes().nome());
			}
			if (carta.detalhes().evento().momento() != null) {
				opcao.put("momento", carta.detalhes().evento().momento().name());
			}
			opcoes.add(opcao.build());
		}
		return ObjetoJson.builder()
				.put("pendente", true)
				.put("rodada", BigDecimal.valueOf(rodadaAtual == null ? 0 : rodadaAtual.numero()))
				.put("responsavel", jogadores.get(0))
				.putStrings("utilizados", preparacao == null ? List.of()
						: preparacao.eventosUtilizados().stream().sorted().toList())
				.put("opcoes", ListaJson.of(opcoes.toArray(ValorJson[]::new)))
				.build();
	}

	private List<com.dsg.nexusmod.mermar.dominio.Evento> eventosVigentes() {
		List<com.dsg.nexusmod.mermar.dominio.Evento> vigentes = new ArrayList<>(eventosDaRodada);
		for (com.dsg.nexusmod.mermar.dominio.Evento evento : eventosAtivos) {
			boolean repetido = vigentes.stream().anyMatch(ativo -> ativo.id().equals(evento.id()));
			if (!repetido) {
				vigentes.add(evento);
			}
		}
		return vigentes;
	}

	private String jogadorControladorNavioEspanhol(Npc npc) {
		if (npc == null || npc.categoria() != CategoriaNpc.NAVAL || npc.nacao() != Nacao.ESPANHA) {
			return null;
		}
		for (String jogador : ordemDeTurnos()) {
			if (capitaesMortos.contains(jogador)) {
				continue;
			}
			Optional<HabilidadeCapitao> habilidade = habilidadeProvisoria(jogador,
					HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL);
			if (habilidade.isEmpty()) {
				continue;
			}
			String navio = habilidade.get().parametro("navio");
			if (navio != null && !navio.isBlank() && !"ESPANHOL".equalsIgnoreCase(navio.trim())) {
				continue;
			}
			if (tabuleiro != null && tabuleiro.recompensa(jogador, Nacao.ESPANHA) > 0) {
				continue;
			}
			return jogador;
		}
		return null;
	}

	private void processarAtivacoesDoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento, int indice,
			List<String> resultado, Runnable aoConcluir) {
		if (evento == null || indice >= evento.ativacoes().size()) {
			aoConcluir.run();
			return;
		}
		AtivacaoNpc ativacao = evento.ativacoes().get(indice);
		Npc npc = npcsAtivos.get(ativacao.chaveNpc());
		if (npc == null) {
			processarAtivacoesDoEvento(evento, indice + 1, resultado, aoConcluir);
			return;
		}
		String controlador = jogadorControladorNavioEspanhol(npc);
		if (controlador != null && tabuleiro != null) {
			String origem = npc.zonaId();
			ZonaMaritima zona = tabuleiro.zona(origem);
			List<String> opcoes = new ArrayList<>();
			if (zona != null) {
				for (String adjacente : zona.adjacentes()) {
					if (!adjacente.equals(origem) && tabuleiro.zona(adjacente) != null) {
						opcoes.add(adjacente);
					}
				}
			}
			opcoes.add(OPCAO_CANCELAR_MOVIMENTO);
			String idDecisao = "NPC_ESPANHOL_" + (proximoIdDecisao++);
			abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, controlador,
					"Habilidade do capitão " + HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL
							+ ": escolher direção alternativa ou cancelar o movimento do navio espanhol "
							+ npc.id() + " em " + origem,
					opcoes, opcao -> {
						if (OPCAO_CANCELAR_MOVIMENTO.equals(opcao)) {
							resultado.add(npc.id() + ":" + origem);
							String detalhe = "Habilidade do capitão "
									+ HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL
									+ ": movimento do navio espanhol " + npc.id() + " cancelado neste turno";
							registrarEventoPublico(controlador, "HABILIDADE_CAPITAO", detalhe);
							registrarMensagemPrivada(controlador, detalhe);
						} else {
							npc.moverPara(opcao);
							resultado.add(npc.id() + ":" + opcao);
							String detalhe = "Habilidade do capitão "
									+ HabilidadeCapitao.CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL
									+ ": navio espanhol " + npc.id() + " movido para " + opcao;
							registrarEventoPublico(controlador, "HABILIDADE_CAPITAO", detalhe);
							registrarMensagemPrivada(controlador, detalhe);
							registrarEventoPublico(jogadores.get(0), "NPC_MOVIMENTO",
									"NPC " + npc.id() + " moveu para " + npc.zonaId());
						}
						versao++;
						processarAtivacoesDoEvento(evento, indice + 1, resultado, aoConcluir);
					}), null);
			return;
		}
		ResultadoAtivacaoNpc movimentacao = ativarNpcPorChaveInterno(ativacao.chaveNpc(), ativacao.direcao());
		if (movimentacao != null) {
			resultado.add(movimentacao.npcId() + ":" + movimentacao.zonaDestino());
		}
		processarAtivacoesDoEvento(evento, indice + 1, resultado, aoConcluir);
	}

	private List<String> ativarNpcsDoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		List<String> resultado = new ArrayList<>();
		if (evento == null) {
			return resultado;
		}
		for (AtivacaoNpc ativacao : evento.ativacoes()) {
			Npc npc = npcsAtivos.get(ativacao.chaveNpc());
			if (npc == null) {
				continue;
			}
			ResultadoAtivacaoNpc movimentacao = ativarNpcPorChaveInterno(ativacao.chaveNpc(), ativacao.direcao());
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
		if (!eventosDaRodada.contains(evento)) {
			eventosDaRodada.add(evento);
		}
		if (!evento.efeitoProvisorioAplicavel()) {
			resolucoesEvento.add(new ResolucaoEvento(evento.id(), evento.efeitoCodigo(), evento.momento(),
					evento.confirmado(), true, false, evento.manter(),
					"Carta de evento " + evento.id() + " sem dados estruturados para efeito provisório; bloqueado",
					ativacoesRegistradas));
			return;
		}
		ResultadoEfeito efeito = aplicarEfeitoEvento(evento);
		resolucoesEvento.add(new ResolucaoEvento(evento.id(), evento.efeitoCodigo(), evento.momento(),
				evento.confirmado(), efeito.placeholderBloqueado(), efeito.aplicado(), evento.manter(),
				efeito.detalhe(), ativacoesRegistradas));
	}

	private ResultadoEfeito aplicarEfeitoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		String codigo = evento.efeitoCodigo();
		if (evento.entradaNpc().isPresent() || EfeitoCarta.NPC_ENTRADA.equals(codigo)) {
			return aplicarEntradaNpcEvento(evento);
		}
		if (codigo == null || codigo.isBlank()) {
			return new ResultadoEfeito(false, true,
					"Evento " + evento.id() + " sem código de efeito estruturado");
		}
		return switch (codigo) {
			case EfeitoCarta.GUERRA_E_PAZ -> aplicarGuerraEPaz(evento);
			case EfeitoCarta.CLEMENCIA -> new ResultadoEfeito(true, false,
					"Perdão disponível no próximo turno de cada capitão (custo 5 ouros, no máximo 1 recompensa)");
			case EfeitoCarta.ATAQUE_SAN_JUAN -> aplicarAtaqueSanJuan(evento);
			case EfeitoCarta.MUITO_QUIETO -> aplicarMuitoQuieto(evento);
			case EfeitoCarta.FORTE_NO_CRIME -> aplicarForteNoCrime(evento);
			case EfeitoCarta.PRAGA -> aplicarPraga(evento);
			case EfeitoCarta.TEMPESTADE -> aplicarTempestade(evento);
			default -> new ResultadoEfeito(false, false,
					"Efeito de evento não implementado nesta fase: " + codigo);
		};
	}

	private ResultadoEfeito aplicarGuerraEPaz(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		List<Nacao[]> guerrasAtuais = new ArrayList<>();
		for (Nacao primeira : Nacao.values()) {
			Set<Nacao> contra = guerras.get(primeira);
			if (contra == null) {
				continue;
			}
			for (Nacao segunda : contra) {
				if (primeira.ordinal() < segunda.ordinal()) {
					guerrasAtuais.add(new Nacao[] { primeira, segunda });
				}
			}
		}
		if (!guerrasAtuais.isEmpty()) {
			for (Nacao[] par : guerrasAtuais) {
				encerrarGuerra(par[0], par[1]);
			}
			return new ResultadoEfeito(true, false, "Guerra encerrada; embarcações navais voltam a fragatas");
		}
		List<Nacao> conhecidas = new ArrayList<>(List.of(Nacao.ESPANHA, Nacao.INGLATERRA, Nacao.FRANCA,
				Nacao.HOLANDA));
		Nacao primeira = conhecidas.remove(aleatoriedade().proximoInt(conhecidas.size()));
		Nacao segunda = conhecidas.remove(aleatoriedade().proximoInt(conhecidas.size()));
		definirGuerra(primeira, segunda);
		return new ResultadoEfeito(true, false,
				"Guerra declarada entre " + primeira.name() + " e " + segunda.name()
						+ "; fragatas navais das nações envolvidas viram Man-o-Wars");
	}

	private ResultadoEfeito aplicarAtaqueSanJuan(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		String portoId = portoDoEvento(evento);
		if (portoId == null || tabuleiro == null || tabuleiro.porto(portoId) == null) {
			return new ResultadoEfeito(false, false,
					"Porto do evento de San Juan não confirmado no mapa: " + portoId);
		}
		List<Nacao> candidatas = new ArrayList<>(List.of(Nacao.INGLATERRA, Nacao.FRANCA, Nacao.HOLANDA));
		Nacao escolhida = candidatas.get(aleatoriedade().proximoInt(candidatas.size()));
		Porto porto = tabuleiro.porto(portoId);
		nacaoPortoAnteriorEvento.putIfAbsent(evento.id(), porto.nacao());
		tabuleiro.definirNacaoPorto(portoId, escolhida);
		return new ResultadoEfeito(true, false,
				"Porto " + portoId + " passa a " + escolhida.name() + " até o fim do efeito");
	}

	private ResultadoEfeito aplicarMuitoQuieto(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		if (preparacao == null) {
			return new ResultadoEfeito(false, false, "Muito quieto sem preparação para comprar eventos");
		}
		int disponiveis = preparacao.cartasRestantes(TipoCarta.EVENTO);
		if (disponiveis <= 0) {
			return new ResultadoEfeito(false, false,
					"Baralho de eventos esgotado para comprar os eventos de Muito quieto");
		}
		com.dsg.nexusmod.mermar.dominio.Evento primeiro = new com.dsg.nexusmod.mermar.dominio.Evento(
				preparacao.comprarCarta(TipoCarta.EVENTO).orElseThrow());
		List<String> ativacoesPrimeiro = ativarNpcsDoEvento(primeiro);
		if (disponiveis < 2) {
			resolverEventoDaRodada(primeiro, ativacoesPrimeiro);
			return new ResultadoEfeito(true, false,
					"Baralho de eventos esgotado após a primeira compra; apenas um evento resolvido");
		}
		com.dsg.nexusmod.mermar.dominio.Evento segundo = new com.dsg.nexusmod.mermar.dominio.Evento(
				preparacao.comprarCarta(TipoCarta.EVENTO).orElseThrow());
		List<String> ativacoesSegundo = ativarNpcsDoEvento(segundo);
		boolean ambosTempestade = EfeitoCarta.TEMPESTADE.equals(primeiro.efeitoCodigo())
				&& EfeitoCarta.TEMPESTADE.equals(segundo.efeitoCodigo());
		if (ambosTempestade) {
			int i1 = primeiro.parametroInteiro("intensidade", 0);
			int i2 = segundo.parametroInteiro("intensidade", 0);
			if (i1 != i2) {
				com.dsg.nexusmod.mermar.dominio.Evento maior = i1 > i2 ? primeiro : segundo;
				com.dsg.nexusmod.mermar.dominio.Evento menor = i1 > i2 ? segundo : primeiro;
				List<String> ativacoesMaior = i1 > i2 ? ativacoesPrimeiro : ativacoesSegundo;
				resolverEventoDaRodada(maior, ativacoesMaior);
				eventosDaRodada.add(menor);
				resolucoesEvento.add(new ResolucaoEvento(menor.id(), menor.efeitoCodigo(), menor.momento(),
						menor.confirmado(), false, false, menor.manter(),
						"Tempestade de menor intensidade ignorada (Muito quieto)", List.of()));
				return new ResultadoEfeito(true, false,
						"Dois eventos comprados e resolvidos; apenas a tempestade de maior intensidade aplicada");
			}
			resolverEventoDaRodada(primeiro, ativacoesPrimeiro);
			resolverEventoDaRodada(segundo, ativacoesSegundo);
			return new ResultadoEfeito(true, false,
					"Dois eventos comprados e resolvidos; tempestades de mesma intensidade aplicadas");
		}
		resolverEventoDaRodada(primeiro, ativacoesPrimeiro);
		resolverEventoDaRodada(segundo, ativacoesSegundo);
		return new ResultadoEfeito(true, false, "Dois eventos comprados e resolvidos");
	}

	private ResultadoEfeito aplicarForteNoCrime(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		int aumentos = 0;
		for (String jogador : jogadores) {
			if (tabuleiro == null) {
				break;
			}
			if (tabuleiro.recompensa(jogador, Nacao.INGLATERRA) > 0) {
				adicionarRecompensa(jogador, Nacao.INGLATERRA, 1, "EVENTO_FORTE_NO_CRIME");
				aumentos++;
			}
			if (tabuleiro.recompensa(jogador, Nacao.HOLANDA) > 0) {
				adicionarRecompensa(jogador, Nacao.HOLANDA, 1, "EVENTO_FORTE_NO_CRIME");
				aumentos++;
			}
		}
		return new ResultadoEfeito(true, false,
				"Recompensas inglesas e holandesas existentes aumentadas (" + aumentos + " aumento(s))");
	}

	private ResultadoEfeito aplicarPraga(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		int quantidade = evento.parametroInteiro("fichas", 4);
		if (preparacao == null || quantidade <= 0) {
			return new ResultadoEfeito(false, false, "Fichas de demanda insuficientes para Praga");
		}
		List<Ficha> fichas = preparacao.retirarFichasDemandaReserva(quantidade);
		if (fichas.size() < quantidade) {
			return new ResultadoEfeito(false, false, "Fichas de demanda insuficientes para Praga");
		}
		demandasPragaPorEvento.put(evento.id(), List.copyOf(fichas));
		return new ResultadoEfeito(true, false,
				"Praga: " + fichas.size()
						+ " fichas de demanda sorteadas; portos correspondentes inacessíveis até o fim da rodada");
	}

	private ResultadoEfeito aplicarTempestade(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		int intensidade = evento.parametroInteiro("intensidade", 0);
		if (intensidade <= 0) {
			return new ResultadoEfeito(false, false,
					"Tempestade sem intensidade confirmada (parâmetro 'intensidade')");
		}
		return new ResultadoEfeito(true, false,
				"Tempestade intensidade " + intensidade + " ativa até o fim da rodada");
	}

	private ResultadoEfeito aplicarEntradaNpcEvento(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		Optional<EntradaNpc> entradaOpt = evento.entradaNpc();
		if (entradaOpt.isEmpty()) {
			return new ResultadoEfeito(false, true,
					"Carta de NPC " + evento.id() + " sem dados de entrada confirmados");
		}
		EntradaNpc entrada = entradaOpt.get();
		if (entrada.zonaId().isBlank()) {
			return new ResultadoEfeito(false, false,
					"Carta de NPC " + evento.id() + " sem zona de entrada");
		}
		if (tabuleiro != null && tabuleiro.zona(entrada.zonaId()) == null) {
			return new ResultadoEfeito(false, false,
					"Zona de entrada do NPC não confirmada no tabuleiro: " + entrada.zonaId());
		}
		int rodadaEntrada = entrada.rodada() <= 0
				? (rodadaAtual == null ? 0 : rodadaAtual.numero())
				: entrada.rodada();
		entradasNpcAgendadas.add(new EntradaNpcAgendada(rodadaEntrada, entrada));
		return new ResultadoEfeito(true, false,
				"NPC " + entrada.id() + " agendado para o final da rodada " + rodadaEntrada
						+ " em " + entrada.zonaId());
	}

	private String portoDoEvento(com.dsg.nexusmod.mermar.dominio.Evento evento) {
		String porto = evento.parametro("porto");
		if (porto == null || porto.isBlank()) {
			porto = evento.local();
		}
		return porto == null || porto.isBlank() ? null : porto.trim();
	}

	private void aplicarInicioDeTurno(String jogadorId) {
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		if (posicao == null) {
			return;
		}
		for (com.dsg.nexusmod.mermar.dominio.Evento evento : eventosVigentes()) {
			if (EfeitoCarta.ATAQUE_SAN_JUAN.equals(evento.efeitoCodigo())) {
				String portoId = portoDoEvento(evento);
				Porto porto = tabuleiro == null || portoId == null ? null : tabuleiro.porto(portoId);
				if (porto != null && posicao.emPorto() && posicao.portoId().equals(portoId)) {
					PosicaoNavio destino = PosicaoNavio.noMar(porto.zonaId());
					posicoesNavios.put(jogadorId, destino);
					posicao = destino;
					registrarEventoPublico(jogadorId, "EVENTO",
							"Ataque em San Juan: capitão deslocado do porto " + portoId + " para o mar da zona "
									+ porto.zonaId());
				}
			}
			if (EfeitoCarta.PRAGA.equals(evento.efeitoCodigo()) && posicao.emPorto()
					&& portaBloqueadaPorPraga(posicao.portoId())) {
				if (tripulacaoAtualDe(jogadorId) <= 0) {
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
			if (possuiHabilidadeProvisoria(jogadorId, HabilidadeCapitao.IGNORAR_TEMPESTADES)
					|| ignoraTempestadesPorZona(jogadorId)) {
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
		aplicarReparoCarpinteiroFimDeTurno(jogadorId);
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		int intensidade = intensidadeTempestadeAtual();
		if (posicao == null || posicao.emPorto() || intensidade <= 0) {
			return;
		}
		if (possuiHabilidadeProvisoria(jogadorId, HabilidadeCapitao.IGNORAR_TEMPESTADES)
				|| ignoraTempestadesPorZona(jogadorId)) {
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
				definirDano(jogadorId, local, danoDe(jogadorId, local) + 1);
			}
			locais.add(local.name());
		}
		String detalhe = "Fim de turno no mar durante tempestade: " + impactos + " impacto(s)"
				+ (locais.isEmpty() ? "" : " em " + String.join(", ", locais));
		registrarEventoPublico(jogadorId, "TEMPESTADE", detalhe);
		registrarMensagemPrivada(jogadorId, detalhe + " (sucessos de Navegação: " + teste.sucessos() + ")");
	}

	private void aplicarReparoCarpinteiroFimDeTurno(String jogadorId) {
		for (Especialista especialista : especialistasPorJogador.getOrDefault(jogadorId, List.of())) {
			if (especialista.tipo() != TipoEspecialista.MESTRE_CARPINTEIRO
					|| !especialista.efeitoProvisorioAplicavel()
					|| especialista.possuiPendencia("efeito-impresso-repeticao-navegacao")) {
				continue;
			}
			for (LocalImpacto local : List.of(LocalImpacto.CASCO, LocalImpacto.CARGA, LocalImpacto.MASTROS)) {
				int dano = danoDe(jogadorId, local);
				if (dano <= 0) {
					continue;
				}
				definirDano(jogadorId, local, dano - 1);
				String detalhe = "Carpinteiro " + especialista.id() + " reparou 1 impacto em "
						+ local.name().toLowerCase(Locale.ROOT) + " ao fim do turno";
				registrarEventoPublico(jogadorId, "ESPECIALISTA", detalhe);
				registrarMensagemPrivada(jogadorId, detalhe);
				versao++;
				return;
			}
		}
	}

	private void finalizarRodadaAtual() {
		int numero = rodadaAtual == null ? 0 : rodadaAtual.numero();
		List<EntradaNpcAgendada> paraAplicar = new ArrayList<>();
		for (EntradaNpcAgendada agendada : entradasNpcAgendadas) {
			if (agendada.rodada() <= numero) {
				paraAplicar.add(agendada);
			}
		}
		entradasNpcAgendadas.removeAll(paraAplicar);
		for (EntradaNpcAgendada agendada : paraAplicar) {
			processarEntradaNpc(agendada.entrada());
		}
		for (com.dsg.nexusmod.mermar.dominio.Evento evento : eventosDaRodada) {
			if (evento.manter()) {
				boolean existente = eventosAtivos.stream().anyMatch(ativo -> ativo.id().equals(evento.id()));
				if (!existente) {
					eventosAtivos.add(evento);
				}
			} else {
				if (preparacao != null) {
					preparacao.descartarCartaEvento(evento.carta());
				}
				List<Ficha> fichasPraga = demandasPragaPorEvento.remove(evento.id());
				if (fichasPraga != null && !fichasPraga.isEmpty() && preparacao != null) {
					preparacao.devolverFichasDemandaReserva(fichasPraga);
				}
				Nacao anterior = nacaoPortoAnteriorEvento.remove(evento.id());
				if (anterior != null && tabuleiro != null) {
					String portoId = portoDoEvento(evento);
					if (portoId != null && tabuleiro.porto(portoId) != null) {
						tabuleiro.definirNacaoPorto(portoId, anterior);
					}
				}
			}
		}
		eventosDaRodada.clear();
	}

	public synchronized Optional<Npc> npcPorId(String npcId) {
		if (npcId == null) {
			return Optional.empty();
		}
		return npcsAtivos.values().stream().filter(npc -> npc.id().equals(npcId)).findFirst();
	}

	public synchronized Optional<Npc> npcPorChave(String chave) {
		return chave == null ? Optional.empty() : Optional.ofNullable(npcsAtivos.get(chave));
	}

	public synchronized List<Npc> npcs() {
		return List.copyOf(npcsAtivos.values());
	}

	public synchronized List<Npc> pilhaNpc(String chave) {
		Deque<Npc> pilha = chave == null ? null : pilhasNpc.get(chave);
		return pilha == null ? List.of() : List.copyOf(pilha);
	}

	public synchronized void inserirNpc(Npc npc) {
		Objects.requireNonNull(npc, "NPC é obrigatório");
		if (tabuleiro != null && tabuleiro.zona(npc.zonaId()) == null) {
			throw new RegraJogoException(RegraJogoException.EVENTO_INVALIDO,
					"Zona do NPC não existe no tabuleiro: " + npc.zonaId());
		}
		String chave = npc.chave();
		Npc anterior = npcsAtivos.put(chave, npc);
		if (anterior != null) {
			pilhasNpc.computeIfAbsent(chave, valor -> new ArrayDeque<>()).push(anterior.copia());
		}
		registrarEventoPublico(jogadores.get(0), "NPC_ENTRADA",
				"NPC " + npc.id() + " (" + npc.capitao() + ") entrou na zona " + npc.zonaId());
		versao++;
	}

	public synchronized void processarEntradaNpc(EntradaNpc entrada) {
		Objects.requireNonNull(entrada, "Entrada de NPC é obrigatória");
		boolean emGuerra = entrada.categoria() == CategoriaNpc.NAVAL && nacaoEmGuerra(entrada.nacao());
		inserirNpc(entrada.criarNpc(emGuerra));
	}

	public synchronized boolean removerNpcDerrotado(String npcId) {
		Npc npc = npcPorId(npcId).orElse(null);
		if (npc == null) {
			return false;
		}
		String chave = npc.chave();
		npcsAtivos.remove(chave);
		Deque<Npc> pilha = pilhasNpc.get(chave);
		if (pilha != null && !pilha.isEmpty()) {
			Npc retorno = pilha.pop();
			npcsAtivos.put(chave, retorno);
			registrarEventoPublico(jogadores.get(0), "NPC_RETORNO",
					"NPC " + retorno.id() + " retorna à zona " + retorno.zonaId());
		}
		controlesNpc.remove(npcId);
		versao++;
		return true;
	}

	public synchronized ResultadoAtivacaoNpc ativarNpc(String npcId, Direcao direcao) {
		Npc npc = npcPorId(npcId).orElse(null);
		return npc == null ? null : ativarNpcPorChaveInterno(npc.chave(), direcao);
	}

	public synchronized ResultadoAtivacaoNpc ativarNpcPorChave(String chave, Direcao direcao) {
		return ativarNpcPorChaveInterno(chave, direcao);
	}

	private ResultadoAtivacaoNpc ativarNpcPorChaveInterno(String chave, Direcao direcao) {
		Npc npc = npcsAtivos.get(chave);
		if (npc == null) {
			return null;
		}
		String origem = npc.zonaId();
		List<String> alvos = alvosEmPrioridadeInterno(npc);
		String alvo = alvos.isEmpty() ? null : alvos.get(0);
		String destino = null;
		Direcao usada = null;
		if (alvo != null) {
			PosicaoNavio posicaoAlvo = posicoesNavios.get(alvo);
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
			PosicaoNavio posicao = posicoesNavios.get(jogador);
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

	private boolean alvoElegivel(Npc npc, String jogadorId) {
		if (npc.categoria() == CategoriaNpc.NAVAL) {
			if (invisivelParaMarinha(jogadorId, npc)) {
				return false;
			}
			int propria = tabuleiro == null ? 0 : tabuleiro.recompensa(jogadorId, npc.nacao());
			int outras = recompensasDeOutrasNacoes(jogadorId, npc.nacao());
			return propria > 0 || outras > 0 || capitaoEmGuerraCom(jogadorId, npc.nacao());
		}
		if (NPC_ALERTA_PIRATA.equals(npc.id())) {
			return true;
		}
		return !ehPirata(jogadorId);
	}

	private boolean invisivelParaMarinha(String jogadorId, Npc npc) {
		if (npc == null || npc.categoria() != CategoriaNpc.NAVAL) {
			return false;
		}
		if (jogadorNaZona(jogadorId, ZONA_TRINIDAD)) {
			return true;
		}
		if (jogadorNaZona(jogadorId, ZONA_TORTUGA) && npc.nacao() == Nacao.FRANCA
				&& ehPirata(jogadorId) && tabuleiro != null
				&& tabuleiro.recompensa(jogadorId, Nacao.FRANCA) == 0) {
			return true;
		}
		return false;
	}

	private boolean pirataNpcNaoRastreiaFrances(String jogadorId, Npc npc) {
		if (npc == null || npc.categoria() != CategoriaNpc.PIRATA) {
			return false;
		}
		if (!jogadorNaZona(jogadorId, ZONA_TORTUGA)) {
			return false;
		}
		Capitao capitao = preparacao == null ? null : preparacao.capitao(jogadorId);
		return capitao != null && capitao.nacionalidade() == Nacao.FRANCA;
	}

	private int[] prioridadeAlvo(Npc npc, String jogadorId) {
		if (npc.categoria() == CategoriaNpc.NAVAL) {
			int propria = tabuleiro == null ? 0 : tabuleiro.recompensa(jogadorId, npc.nacao());
			int outras = recompensasDeOutrasNacoes(jogadorId, npc.nacao());
			int guerra = capitaoEmGuerraCom(jogadorId, npc.nacao()) ? 1 : 0;
			return new int[] { propria, outras, guerra };
		}
		int ouro = ouroDe(jogadorId);
		int carga = cargaDe(jogadorId).size();
		return new int[] { ouro, carga, 0 };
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

	public synchronized int valorRastreioNpc(String npcId, String jogadorAlvo) {
		Npc npc = npcPorId(npcId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.EVENTO_INVALIDO, "NPC desconhecido: " + npcId));
		validarJogador(jogadorAlvo);
		int pericia = npc.pericias().rastrear();
		if (npc.categoria() == CategoriaNpc.NAVAL && tabuleiro != null) {
			return Math.max(pericia, tabuleiro.recompensa(jogadorAlvo, npc.nacao()));
		}
		return pericia;
	}

	public synchronized List<Npc> npcsHostisNaZona(String jogadorId) {
		validarJogador(jogadorId);
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		if (posicao == null) {
			return List.of();
		}
		List<Npc> hostis = new ArrayList<>();
		for (Npc npc : npcsAtivos.values()) {
			if (npc.zonaId().equals(posicao.zonaId()) && alvoElegivel(npc, jogadorId)) {
				hostis.add(npc);
			}
		}
		return hostis;
	}

	private boolean rastreioPermitido(Npc npc, String jogadorId) {
		if (npc.categoria() == CategoriaNpc.PIRATA) {
			for (Npc outro : npcsAtivos.values()) {
				if (outro != npc && outro.categoria() == CategoriaNpc.NAVAL
						&& outro.zonaId().equals(npc.zonaId())) {
					return false;
				}
			}
		}
		if (npc.embarcacao() == TipoNavio.MAN_O_WAR) {
			long manOWars = npcsAtivos.values().stream()
					.filter(outro -> outro.zonaId().equals(npc.zonaId())
							&& outro.embarcacao() == TipoNavio.MAN_O_WAR)
					.count();
			if (manOWars >= 2) {
				return false;
			}
		}
		return true;
	}

	private boolean verificarRastreioNpcs(String jogadorId, String contexto) {
		if (tabuleiro == null || preparacao == null || decisaoPendente != null) {
			return false;
		}
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		if (posicao == null || posicao.emPorto()) {
			return false;
		}
		List<Npc> candidatos = new ArrayList<>();
		for (Npc npc : npcsAtivos.values()) {
			if (!npc.zonaId().equals(posicao.zonaId())) {
				continue;
			}
			if (!alvoElegivel(npc, jogadorId) || !rastreioPermitido(npc, jogadorId)) {
				continue;
			}
			candidatos.add(npc);
		}
		if (candidatos.isEmpty()) {
			return false;
		}
		List<Npc> encontraram = new ArrayList<>();
		for (Npc npc : candidatos) {
			if (pirataNpcNaoRastreiaFrances(jogadorId, npc)) {
				continue;
			}
			int valor = valorRastreioNpc(npc.id(), jogadorId);
			String idTeste = "T" + (proximoTesteId++);
			TestePericia teste = TestePericia.executar(idTeste, "NPC:" + npc.id(), Pericia.RASTREAR, valor,
					List.of(), TestePericia.Criterio.SUCESSO, "NPC_RASTREIO:" + contexto, dado);
			testesPericia.add(teste);
			boolean sucessoTeste = teste.sucesso();
			boolean coresFalsas = npc.categoria() == CategoriaNpc.NAVAL
					&& possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.CORES_FALSAS);
			boolean exigeDoisSucessos = (zonaOficial(ZONA_NASSAU) && ZONA_NASSAU.equals(posicao.zonaId())
					&& npc.categoria() == CategoriaNpc.NAVAL) || coresFalsas;
			if (sucessoTeste && exigeDoisSucessos) {
				sucessoTeste = teste.sucessos() >= 2;
			}
			if (!sucessoTeste && npc.categoria() == CategoriaNpc.NAVAL
					&& npc.nacao() == Nacao.FRANCA && zonaOficial(ZONA_BASSE_TERRE)
					&& ZONA_BASSE_TERRE.equals(posicao.zonaId())) {
				String idRerrolagem = "T" + (proximoTesteId++);
				TestePericia rerrolagem = TestePericia.executar(idRerrolagem, "NPC:" + npc.id(),
						Pericia.RASTREAR, valor, List.of(), TestePericia.Criterio.SUCESSO,
						"NPC_RASTREIO:" + contexto + ":Z06", dado);
				testesPericia.add(rerrolagem);
				sucessoTeste = rerrolagem.sucesso()
						&& (!exigeDoisSucessos || rerrolagem.sucessos() >= 2);
			}
			if (sucessoTeste) {
				if (npc.categoria() == CategoriaNpc.NAVAL && npc.nacao() == Nacao.ESPANHA
						&& possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.NOBRES_ESPANHOIS)
						&& consumirRumorVisivel(jogadorId, EfeitoCarta.NOBRES_ESPANHOIS)) {
					registrarEventoPublico(jogadorId, "RUMOR",
							"Nobres espanhóis: combate naval espanhol evitado e carta descartada");
					continue;
				}
				if (coresFalsas && consumirRumorVisivel(jogadorId, EfeitoCarta.CORES_FALSAS)) {
					int antes = recompensaDe(jogadorId, npc.nacao());
					int depois = definirRecompensaRumor(jogadorId, npc.nacao(), antes + 1);
					registrarEventoPublico(jogadorId, "RUMOR", "Cores falsas: navio naval " + npc.id()
							+ " encontrou " + jogadorId + "; carta descartada e recompensa "
							+ npc.nacao().name() + " nível " + depois);
				}
				encontraram.add(npc);
				registrarEventoPublico(jogadores.get(0), "NPC_RASTREIO",
						"NPC " + npc.id() + " rastreou " + jogadorId + " (" + contexto + ")");
			}
		}
		if (encontraram.isEmpty()) {
			return false;
		}
		aleatoriedade().embaralhar(encontraram);
		for (int i = 0; i < encontraram.size(); i++) {
			Npc npc = encontraram.get(i);
			int ordem = i + 1;
			encontrosNpc.add(new EncontroNpc(jogadorId, npc.id(), ordem, contexto));
			encontrosNpcPendentes.add(new EncontroNpcPendente(jogadorId, npc.id(), ordem, contexto));
		}
		return processarProximosEncontrosNpc();
	}

	private boolean processarProximosEncontrosNpc() {
		while (!encontrosNpcPendentes.isEmpty()) {
			EncontroNpcPendente encontro = encontrosNpcPendentes.remove(0);
			Optional<JanelaSuspensao> janela = ganchos.aoEncontrarNpc(this, encontro.jogadorId(),
					encontro.npcId(), encontro.ordem());
			if (janela.isPresent()) {
				abrirJanelaSuspensao(janela.get(), () -> processarProximosEncontrosNpc());
				return true;
			}
			if (combateAtual == null || combateAtual.encerrado()) {
				abrirCombateInterno(encontro.npcId(), encontro.jogadorId(), () -> {
					processarProximosEncontrosNpc();
					avancarTurnoSeSemAcoes();
				});
				return true;
			}
		}
		return false;
	}

	public synchronized List<EncontroNpc> encontrosNpc() {
		return List.copyOf(encontrosNpc);
	}

	// ---- Fase 11: combate naval, localização de dano, armas e tripulação ----

	public synchronized Optional<Combate> combateAtual() {
		return Optional.ofNullable(combateAtual);
	}

	public synchronized List<Combate> combates() {
		return List.copyOf(combates);
	}

	public synchronized Optional<Tripulacao> tripulacaoCombateAtual() {
		return Optional.ofNullable(tripulacaoCombateAtual);
	}

	public synchronized List<Tripulacao> combatesTripulacao() {
		return List.copyOf(combatesTripulacao);
	}

	public synchronized List<ImpactoCombate> impactosCombateAtual() {
		return List.copyOf(impactosCombateAtual);
	}

	public synchronized boolean emCombate() {
		return combateAtual != null && !combateAtual.encerrado();
	}

	public synchronized boolean capitaoMorto(String jogadorId) {
		validarJogador(jogadorId);
		return capitaesMortos.contains(jogadorId);
	}

	public synchronized java.util.Set<String> capitaesMortos() {
		return java.util.Collections.unmodifiableSet(new LinkedHashSet<>(capitaesMortos));
	}

	public synchronized Combate iniciarCombate(String agressorId, String defensorId) {
		return iniciarCombateNaval(agressorId, defensorId);
	}

	public synchronized Combate iniciarCombateNaval(String agressorId, String defensorId) {
		if (encerrada) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		if (decisaoPendente != null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Existe decisão pendente: conclua a janela atual antes de iniciar combate");
		}
		if (combateAtual != null && !combateAtual.encerrado()) {
			throw new RegraJogoException(RegraJogoException.COMBATE_EM_ANDAMENTO,
					"Já existe combate em andamento");
		}
		Combate combate = prepararCombateNaval(agressorId, defensorId);
		aoTerminarCombate = null;
		continuarCombate();
		return combate;
	}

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
		if (combateAtual != null && !combateAtual.encerrado()) {
			throw new RegraJogoException(RegraJogoException.COMBATE_EM_ANDAMENTO,
					"Já existe combate naval em andamento");
		}
		ContextoUso contextoAnterior = contextoUso;
		contextoUso = ContextoUso.COMBATE_TRIPULACAO;
		Tripulacao tripulacao = new Tripulacao(jogadorId, tripulacaoAtualDe(jogadorId),
				liderancaParticipante(jogadorId), adversario, tripulacaoAdversario, liderancaAdversario);
		combatesTripulacao.add(tripulacao);
		tripulacaoCombateAtual = tripulacao;
		executarRodadasTripulacao(tripulacao);
		definirTripulacaoAtual(jogadorId, tripulacao.tripulacaoDe(jogadorId));
		sincronizarDanoTripulacao(jogadorId);
		if (tripulacao.vencedorId() != null) {
			processarConsequenciasTripulacaoAvulsa(jogadorId, adversario, tripulacao);
		}
		registrarEventoCombate(jogadorId, "COMBATE_TRIPULACAO_FIM",
				"Combate de tripulação contra " + adversario + ": " + tripulacao.desfecho().name()
						+ (tripulacao.vencedorId() == null ? "" : " (vencedor " + tripulacao.vencedorId() + ")"));
		tripulacaoCombateAtual = null;
		contextoUso = contextoAnterior;
		encerrarTurnoSeJogadorMorto();
		versao++;
		return tripulacao;
	}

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
		if (decisaoPendente != null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Existe decisão pendente: conclua a janela atual antes de iniciar combate");
		}
		if (combateAtual != null && !combateAtual.encerrado()) {
			throw new RegraJogoException(RegraJogoException.COMBATE_EM_ANDAMENTO,
					"Já existe combate em andamento");
		}
		ContextoUso contextoAnterior = contextoUso;
		contextoUso = ContextoUso.COMBATE_TRIPULACAO;
		Tripulacao tripulacao = new Tripulacao(primeiroId, tripulacaoAtualDe(primeiroId),
				liderancaParticipante(primeiroId), segundoId, tripulacaoAtualDe(segundoId),
				liderancaParticipante(segundoId));
		combatesTripulacao.add(tripulacao);
		tripulacaoCombateAtual = tripulacao;
		executarRodadasTripulacao(tripulacao);
		definirTripulacaoAtual(primeiroId, tripulacao.tripulacaoDe(primeiroId));
		sincronizarDanoTripulacao(primeiroId);
		definirTripulacaoAtual(segundoId, tripulacao.tripulacaoDe(segundoId));
		sincronizarDanoTripulacao(segundoId);
		if (tripulacao.vencedorId() != null) {
			processarConsequenciasTripulacaoEntreJogadores(tripulacao);
		}
		registrarEventoCombate(primeiroId, "COMBATE_TRIPULACAO_FIM",
				"Combate de tripulação entre " + primeiroId + " e " + segundoId + ": "
						+ tripulacao.desfecho().name());
		tripulacaoCombateAtual = null;
		contextoUso = contextoAnterior;
		encerrarTurnoSeJogadorMorto();
		versao++;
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
		combateAtual = combate;
		combates.add(combate);
		impactosPendentesCombate.clear();
		impactosCombateAtual.clear();
		locaisDestruidosNaRodada.clear();
		puasUsadasNoCombate.clear();
		ganchosUsadosNoCombate.clear();
		usosHabilidadesNoCombate.clear();
		habilidadesDecididasNaRodada.clear();
		impactosRodadaAgressor = 0;
		impactosRodadaDefensor = 0;
		puasOportunidades.clear();
		armasOportunidades.clear();
		ganchosOportunidades.clear();
		gloriaNavegacaoOportunidades.clear();
		etapaCombate = EtapaCombate.DECLARACAO;
		aposFilaImpactos = null;
		indiceImpactoAtual = 0;
		posCombateProcessado = false;
		contextoUso = ContextoUso.COMBATE_NAVAL;
		garantirControladorNpcEmCombate(combate);
		registrarEventoCombate(agressorId, "COMBATE_INICIO",
				"Combate naval entre " + agressorId + " (agressor) e " + defensorId + " (defensor)");
		versao++;
		return combate;
	}

	private void abrirCombateInterno(String agressorId, String defensorId, Runnable aoTerminar) {
		if (combateAtual != null && !combateAtual.encerrado()) {
			return;
		}
		if (decisaoPendente != null) {
			return;
		}
		prepararCombateNaval(agressorId, defensorId);
		aoTerminarCombate = aoTerminar;
		continuarCombate();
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
			ControleNpc existente = controlesNpc.get(participante);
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
		if (combateAtual == null) {
			return;
		}
		while (true) {
			if (combateAtual == null) {
				return;
			}
			if (combateAtual.encerrado()) {
				finalizarCombateAtual();
				return;
			}
			if (etapaCombate == null) {
				etapaCombate = EtapaCombate.DECLARACAO;
			}
			switch (etapaCombate) {
				case DECLARACAO -> {
					if (abrirJanelaDeclaracaoCombate()) {
						return;
					}
					prepararOportunidadesPuas();
					etapaCombate = EtapaCombate.PUAS;
				}
				case PUAS -> {
					if (processarProximaPua()) {
						return;
					}
					if (alguemAfundouEmCombate()) {
						etapaCombate = EtapaCombate.POS_IMPACTOS;
					} else if (ambosEscolheramFugir()) {
						encerrarCombate(Combate.Desfecho.FUGA_DUPLA, null, null,
								"Ambos escolheram fugir; combate encerrado sem disputa");
					} else {
						etapaCombate = EtapaCombate.NAVEGACAO;
					}
				}
				case NAVEGACAO -> {
					if (combateAtual.testeAgressor() == null || combateAtual.testeDefensor() == null) {
						rolarTestesNavegacao();
					}
					prepararOportunidadesGanchos();
					gloriaNavegacaoOportunidades.clear();
					for (String participante : List.of(combateAtual.agressorId(), combateAtual.defensorId())) {
						if (jogadores.contains(participante)
								&& !cartasGloriaRerrolarNavegacao(participante, ContextoUso.COMBATE_NAVAL).isEmpty()) {
							gloriaNavegacaoOportunidades.add(participante);
						}
					}
					etapaCombate = EtapaCombate.GLORIA_NAVEGACAO;
				}
				case GLORIA_NAVEGACAO -> {
					if (processarGloriaNavegacaoNaval()) {
						return;
					}
					etapaCombate = EtapaCombate.GANCHOS;
				}
				case GANCHOS -> {
					if (processarProximoGancho()) {
						return;
					}
					etapaCombate = EtapaCombate.RESOLUCAO;
				}
				case RESOLUCAO -> {
					prepararResolucaoRodadaNaval();
					etapaCombate = EtapaCombate.EVITAR_IMPACTO;
				}
				case EVITAR_IMPACTO -> {
					if (processarHabilidadeEvitarImpactoPirata()) {
						return;
					}
					rolarLocalizacoesPendentes();
					etapaCombate = EtapaCombate.ARMA_ESPECIAL;
				}
				case ARMA_ESPECIAL -> {
					if (processarProximaArmaEspecial()) {
						return;
					}
					indiceImpactoAtual = 0;
					aposFilaImpactos = EtapaCombate.POS_IMPACTOS;
					etapaCombate = EtapaCombate.IMPACTOS;
				}
				case IMPACTOS -> {
					if (processarFilaImpactos()) {
						return;
					}
					etapaCombate = aposFilaImpactos == null ? EtapaCombate.POS_IMPACTOS : aposFilaImpactos;
				}
				case POS_IMPACTOS -> {
					processarPosImpactos();
				}
				default -> throw new IllegalStateException("Etapa de combate desconhecida: " + etapaCombate);
			}
		}
	}

	private boolean processarGloriaNavegacaoNaval() {
		while (!gloriaNavegacaoOportunidades.isEmpty()) {
			String jogadorId = gloriaNavegacaoOportunidades.remove(0);
			List<String> opcoes = new ArrayList<>();
			opcoes.add(OPCAO_NAO_USAR);
			for (String carta : cartasGloriaRerrolarNavegacao(jogadorId, ContextoUso.COMBATE_NAVAL)) {
				boolean canhao = preparacao.cartasGloria(jogadorId).stream()
						.filter(item -> item.id().equals(carta))
						.anyMatch(item -> EfeitoCarta.RERROLAR_CANHAO.equals(new Gloria(item).efeitoCodigo()));
				if (combateAtual.testeAgressor().quantidadeDados() > 0
						&& (!canhao || combateAtual.acaoDe(combateAtual.agressorId()) == Combate.Acao.ATIRAR)) {
					opcoes.add(carta + "@AGRESSOR");
				}
				if (combateAtual.testeDefensor().quantidadeDados() > 0
						&& (!canhao || combateAtual.acaoDe(combateAtual.defensorId()) == Combate.Acao.ATIRAR)) {
					opcoes.add(carta + "@DEFENSOR");
				}
			}
			if (opcoes.size() == 1) {
				continue;
			}
			String id = "COMBATE_GLORIA_NAVEGACAO_" + (proximoIdDecisao++);
			abrirJanelaSuspensao(new JanelaSuspensao(id, jogadorId,
					"Escolha uma carta e o teste de Navegação que deseja repetir.", opcoes, opcao -> {
						if (OPCAO_NAO_USAR.equals(opcao)) {
							continuarCombate();
						} else {
							int separador = opcao.indexOf('@');
							abrirEscolhaDadosGloriaNaval(jogadorId, opcao.substring(0, separador),
									opcao.substring(separador + 1));
						}
					}, opcao -> {
						if (!opcoes.contains(opcao)) {
							throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
									"Opção inválida para rerrolagem naval: " + opcao);
						}
					}), null);
			return true;
		}
		return false;
	}

	private void abrirEscolhaDadosGloriaNaval(String jogadorId, String cartaId, String alvo) {
		TestePericia original = "AGRESSOR".equals(alvo) ? combateAtual.testeAgressor()
				: combateAtual.testeDefensor();
		List<Integer> indices = java.util.stream.IntStream.range(0, original.quantidadeDados()).boxed().toList();
		Carta cartaSelecionada = preparacao.cartasGloria(jogadorId).stream()
				.filter(carta -> carta.id().equals(cartaId)).findFirst().orElseThrow(
						() -> new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
								"Carta de glória não pertence ao jogador: " + cartaId));
		boolean canhao = EfeitoCarta.RERROLAR_CANHAO.equals(new Gloria(cartaSelecionada).efeitoCodigo());
		String id = "COMBATE_GLORIA_DADOS_" + alvo + "_" + (proximoIdDecisao++);
		abrirJanelaSuspensao(new JanelaSuspensao(id, jogadorId,
				canhao ? "Repetir todo o teste de Navegação de " + original.jogadorId() + "?"
						: "Selecione dados do teste de " + original.jogadorId() + " (nenhum selecionado = todos).",
				List.of(OPCAO_NAO_USAR, ACAO_USAR_CARTA_GLORIA), canhao ? List.of() : indices, (opcao, dados) -> {
					if (ACAO_USAR_CARTA_GLORIA.equals(opcao)) {
						Carta carta = preparacao.removerCartaGloria(jogadorId, cartaId).orElseThrow(
								() -> new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
										"Carta de glória não pertence ao jogador: " + cartaId));
						List<Integer> escolhidos = dados.isEmpty() ? indices : dados;
						TestePericia repetido = repetirTesteComNovoId(
								ArmasEspeciais.repetirDados(original, escolhidos, dado));
						testesPericia.add(repetido);
						if ("AGRESSOR".equals(alvo)) {
							combateAtual.registrarTestes(repetido, combateAtual.testeDefensor());
						} else {
							combateAtual.registrarTestes(combateAtual.testeAgressor(), repetido);
						}
						registrarRerrolagemGloria(jogadorId, carta, repetido, escolhidos);
						gloriaNavegacaoOportunidades.add(0, jogadorId);
					}
					continuarCombate();
				}, opcao -> {
					if (!OPCAO_NAO_USAR.equals(opcao) && !ACAO_USAR_CARTA_GLORIA.equals(opcao)) {
						throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
								"Opção inválida para rerrolagem naval: " + opcao);
					}
					if (ACAO_USAR_CARTA_GLORIA.equals(opcao)
							&& preparacao.cartasGloria(jogadorId).stream()
									.noneMatch(carta -> carta.id().equals(cartaId))) {
						throw new RegraJogoException(RegraJogoException.CARTA_NAO_POSSIDA,
								"Carta de glória não pertence ao jogador: " + cartaId);
					}
				}), null);
	}

	private boolean abrirJanelaDeclaracaoCombate() {
		String declarante = combateAtual.proximoDeclarante();
		if (declarante == null) {
			return false;
		}
		String dono = donoDecisaoParticipante(declarante);
		List<String> opcoes = acoesLegaisParticipante(declarante).stream().map(Enum::name).toList();
		String idDecisao = "COMBATE_DECLARACAO_" + (proximoIdDecisao++);
		String descricao = "Combate naval (rodada " + combateAtual.rodada() + "): " + declarante
				+ " declara sua ação";
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, dono, descricao, opcoes,
				opcao -> {
					Combate.Acao acao = Combate.Acao.interpretar(opcao).orElseThrow(
							() -> new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
									"Ação de combate inválida: " + opcao));
					combateAtual.declarar(declarante, acao, mastrosDestruidosParticipante(declarante),
							tripulacaoAtualParticipante(declarante) <= 0,
							podeFugirParticipante(declarante),
							canhoesAtuaisParticipante(declarante));
					registrarEventoCombate(declarante, "COMBATE_DECLARACAO",
							declarante + " declarou " + acao.name() + " na rodada " + combateAtual.rodada());
					continuarCombate();
				}, opcao -> validarDecisaoParticipante(declarante, opcao, true)), null);
		return true;
	}

	private List<Combate.Acao> acoesLegaisParticipante(String participanteId) {
		return combateAtual.acoesLegaisPara(participanteId, mastrosDestruidosParticipante(participanteId),
				tripulacaoAtualParticipante(participanteId) <= 0, podeFugirParticipante(participanteId),
				canhoesAtuaisParticipante(participanteId));
	}

	private boolean podeFugirParticipante(String participanteId) {
		if (jogadores.contains(participanteId)) {
			return true;
		}
		Npc npc = npcPorId(participanteId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.ALVO_INVALIDO, "NPC desconhecido no combate: " + participanteId));
		String oponente = combateAtual.oponenteDe(participanteId);
		return ControleNpc.podeFugir(npc.canhoesAtuais(), npc.tripulacaoAtual(),
				canhoesAtuaisParticipante(oponente), tripulacaoAtualParticipante(oponente));
	}

	private String donoDecisaoParticipante(String participanteId) {
		if (jogadores.contains(participanteId)) {
			return participanteId;
		}
		Npc npc = npcPorId(participanteId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.ALVO_INVALIDO, "NPC desconhecido no combate: " + participanteId));
		String oponente = combateAtual.oponenteDe(participanteId);
		ControleNpc controle = controlesNpc.get(npc.id());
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
		ControleNpc controle = controlesNpc.get(participanteId);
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
			String oponente = combateAtual.oponenteDe(participanteId);
			controle.validarEscolha(opcao, npc.canhoesAtuais(), npc.tripulacaoAtual(),
					canhoesAtuaisParticipante(oponente), tripulacaoAtualParticipante(oponente));
		}
	}

	private void prepararOportunidadesPuas() {
		puasOportunidades.clear();
		for (String participante : List.of(combateAtual.agressorId(), combateAtual.defensorId())) {
			if (!jogadores.contains(participante) || puasUsadasNoCombate.contains(participante)) {
				continue;
			}
			if (!modificacoesDe(participante).contains(TipoModificacao.PUAS)) {
				continue;
			}
			String oponente = combateAtual.oponenteDe(participante);
			if (combateAtual.acaoDe(oponente) == Combate.Acao.FUGIR) {
				puasOportunidades.add(new PuaOportunidade(participante, oponente));
			}
		}
	}

	private boolean processarProximaPua() {
		if (puasOportunidades.isEmpty()) {
			return false;
		}
		PuaOportunidade oportunidade = puasOportunidades.remove(0);
		String idDecisao = "COMBATE_PUAS_" + (proximoIdDecisao++);
		List<String> opcoes = List.of(OPCAO_USAR_PUAS, OPCAO_NAO_USAR);
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, donoDecisaoParticipante(oportunidade.donoId()),
				"Puas de " + oportunidade.donoId() + ": causar um impacto em " + oportunidade.alvoId()
						+ " após a declaração de fuga?",
				opcoes, opcao -> {
					if (OPCAO_USAR_PUAS.equals(opcao)) {
						puasUsadasNoCombate.add(oportunidade.donoId());
						registrarEventoCombate(oportunidade.donoId(), "COMBATE_PUAS",
								"Puas de " + oportunidade.donoId() + " acionadas contra "
										+ oportunidade.alvoId());
						impactosPendentesCombate.clear();
						impactosPendentesCombate.add(new ImpactoPendente(1, oportunidade.donoId(),
								oportunidade.alvoId(), LocalizacaoDano.rolar(dado, 1)));
						indiceImpactoAtual = 0;
						aposFilaImpactos = EtapaCombate.PUAS;
						etapaCombate = EtapaCombate.IMPACTOS;
					}
					continuarCombate();
				}, opcao -> validarDecisaoParticipante(oportunidade.donoId(), opcao, false)), null);
		return true;
	}

	private boolean ambosEscolheramFugir() {
		return combateAtual.acaoDe(combateAtual.agressorId()) == Combate.Acao.FUGIR
				&& combateAtual.acaoDe(combateAtual.defensorId()) == Combate.Acao.FUGIR;
	}

	private void rolarTestesNavegacao() {
		String agressor = combateAtual.agressorId();
		String defensor = combateAtual.defensorId();
		Combate.CombatenteNaval estadoAgressor = estadoNaval(agressor);
		Combate.CombatenteNaval estadoDefensor = estadoNaval(defensor);
		String idA = "T" + (proximoTesteId++);
		String idD = "T" + (proximoTesteId++);
		TestePericia testeA = Combate.executarTesteNavegacao(idA, estadoAgressor, estadoDefensor, dado,
				CONTEXTO_COMBATE_NAVAL);
		TestePericia testeD = Combate.executarTesteNavegacao(idD, estadoDefensor, estadoAgressor, dado,
				CONTEXTO_COMBATE_NAVAL);
		testesPericia.add(testeA);
		testesPericia.add(testeD);
		combateAtual.registrarTestes(testeA, testeD);
		registrarEventoCombate(agressor, "COMBATE_NAVEGACAO",
				"Navegação: " + agressor + " " + testeA.sucessos() + " sucesso(s) / soma "
						+ testeA.somaNumerica() + "; " + defensor + " " + testeD.sucessos()
						+ " sucesso(s) / soma " + testeD.somaNumerica());
	}

	private Combate.CombatenteNaval estadoNaval(String participanteId) {
		if (jogadores.contains(participanteId)) {
			Capitao capitao = preparacao == null ? null : preparacao.capitao(participanteId);
			int navegacao = capitao == null ? 0 : capitao.valor(Pericia.NAVEGACAO);
			Navio navio = preparacao == null ? null : preparacao.navio(participanteId);
			List<TestePericia.Modificador> mods = new ArrayList<>(ganchos.modificadoresTeste(this,
					participanteId, Pericia.NAVEGACAO, CONTEXTO_COMBATE_NAVAL));
			if (combateAtual != null) {
				String oponente = combateAtual.oponenteDe(participanteId);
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

	private void prepararOportunidadesGanchos() {
		ganchosOportunidades.clear();
		for (String participante : List.of(combateAtual.agressorId(), combateAtual.defensorId())) {
			if (!jogadores.contains(participante)) {
				continue;
			}
			if (combateAtual.acaoDe(participante) != Combate.Acao.ABORDAR) {
				continue;
			}
			for (String armaId : armasDe(participante)) {
				String chave = participante + ":" + armaId;
				if (ganchosUsadosNoCombate.contains(chave)) {
					continue;
				}
				Optional<ArmasEspeciais.Tipo> tipo = tipoArmaEspecial(armaId);
				if (tipo.isPresent() && tipo.get() == ArmasEspeciais.Tipo.GANCHOS) {
					ganchosOportunidades.add(participante);
					break;
				}
			}
		}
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

	private boolean processarProximoGancho() {
		while (!ganchosOportunidades.isEmpty()) {
			String participante = ganchosOportunidades.remove(0);
			String armaId = null;
			for (String idArma : armasDe(participante)) {
				if (ganchosUsadosNoCombate.contains(participante + ":" + idArma)) {
					continue;
				}
				Optional<ArmasEspeciais.Tipo> tipo = tipoArmaEspecial(idArma);
				if (tipo.isPresent() && tipo.get() == ArmasEspeciais.Tipo.GANCHOS) {
					armaId = idArma;
					break;
				}
			}
			if (armaId == null) {
				continue;
			}
			String idDecisao = "COMBATE_GANCHOS_" + (proximoIdDecisao++);
			String armaEscolhida = armaId;
			TestePericia original = participante.equals(combateAtual.agressorId())
					? combateAtual.testeAgressor()
					: combateAtual.testeDefensor();
			if (original == null) {
				continue;
			}
			List<Integer> dadosSelecionaveis = new ArrayList<>();
			for (int i = 0; i < original.quantidadeDados(); i++) {
				dadosSelecionaveis.add(i);
			}
			abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, donoDecisaoParticipante(participante),
					"Ganchos de " + participante + " após escolher abordar: repetir dados de Navegação? "
							+ "Selecione os dados (vazio = todos).",
					List.of(OPCAO_USAR_GANCHOS, OPCAO_NAO_USAR), dadosSelecionaveis, (opcao, dados) -> {
						if (OPCAO_USAR_GANCHOS.equals(opcao)) {
							gastarArma(participante, armaEscolhida);
							ganchosUsadosNoCombate.add(participante + ":" + armaEscolhida);
							List<Integer> indices = dados == null || dados.isEmpty()
									? java.util.stream.IntStream.range(0, original.quantidadeDados()).boxed().toList()
									: dados;
							TestePericia repetido = repetirTesteComNovoId(
									ArmasEspeciais.repetirDados(original, indices, dado));
							testesPericia.add(repetido);
							if (participante.equals(combateAtual.agressorId())) {
								combateAtual.registrarTestes(repetido, combateAtual.testeDefensor());
							} else {
								combateAtual.registrarTestes(combateAtual.testeAgressor(), repetido);
							}
							registrarEventoCombate(participante, "COMBATE_GANCHOS",
									"Ganchos usados por " + participante + " (" + armaEscolhida
											+ "): dados de Navegação repetidos ("
											+ indices.size() + "/" + original.quantidadeDados() + "; "
											+ repetido.sucessos() + " sucesso(s))");
						}
						continuarCombate();
					}, opcao -> validarDecisaoParticipante(participante, opcao, false)), null);
			return true;
		}
		return false;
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

	private void prepararResolucaoRodadaNaval() {
		String agressor = combateAtual.agressorId();
		String defensor = combateAtual.defensorId();
		Combate.CombatenteNaval estadoAgressor = estadoNaval(agressor);
		Combate.CombatenteNaval estadoDefensor = estadoNaval(defensor);
		Combate.ResultadoRodadaNaval resultado = combateAtual.resolverRodadaComTestes(null, null,
				estadoAgressor, estadoDefensor);
		StringBuilder detalhe = new StringBuilder("Rodada naval ").append(resultado.rodada()).append(": ")
				.append(agressor).append("=").append(resultado.acaoAgressor()).append(", ")
				.append(defensor).append("=").append(resultado.acaoDefensor());
		if (resultado.disputa().houveVencedor()) {
			detalhe.append("; vencedor ").append(resultado.disputa().vencedorId());
		} else {
			detalhe.append("; ninguém venceu a disputa");
		}
		detalhe.append("; impactos devidos: ").append(agressor).append("=")
				.append(resultado.impactosAgressor()).append(", ").append(defensor).append("=")
				.append(resultado.impactosDefensor());
		registrarEventoCombate(agressor, "COMBATE_RODADA", detalhe.toString());
		impactosPendentesCombate.clear();
		impactosCombateAtual.clear();
		locaisDestruidosNaRodada.clear();
		habilidadesDecididasNaRodada.clear();
		armasOportunidades.clear();
		impactosRodadaAgressor = resultado.impactosAgressor();
		impactosRodadaDefensor = resultado.impactosDefensor();
	}

	/**
	 * Antes de rolar os locais, a habilidade CAP-10 pode cancelar um impacto de
	 * canhão causado por pirata contra o capitão (uma vez por batalha).
	 */
	private boolean processarHabilidadeEvitarImpactoPirata() {
		for (String participante : List.of(combateAtual.agressorId(), combateAtual.defensorId())) {
			if (!jogadores.contains(participante)) {
				continue;
			}
			Optional<HabilidadeCapitao> habilidadeOpt = habilidadeProvisoria(participante,
					HabilidadeCapitao.EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA);
			if (habilidadeOpt.isEmpty()) {
				continue;
			}
			HabilidadeCapitao habilidade = habilidadeOpt.get();
			if (!habilidadeCombateDisponivel(participante, habilidade)) {
				continue;
			}
			String origem = habilidade.parametro("origem");
			if (origem != null && !"pirata".equalsIgnoreCase(origem)) {
				continue;
			}
			String oponente = combateAtual.oponenteDe(participante);
			if (!alvoEhPirata(oponente)) {
				continue;
			}
			boolean participanteAgressor = participante.equals(combateAtual.agressorId());
			int impactosRecebidos = participanteAgressor ? impactosRodadaDefensor : impactosRodadaAgressor;
			if (impactosRecebidos <= 0) {
				continue;
			}
			String chave = chaveHabilidadeCombate(participante, habilidade.codigo());
			if (!habilidadesDecididasNaRodada.add(chave)) {
				continue;
			}
			String idDecisao = "COMBATE_HABILIDADE_" + (proximoIdDecisao++);
			abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, donoDecisaoParticipante(participante),
					"Habilidade do capitão " + habilidade.codigo() + ": evitar um impacto de canhão causado por "
							+ oponente + " antes de definir os locais?",
					List.of(OPCAO_USAR_HABILIDADE, OPCAO_NAO_USAR), opcao -> {
						if (OPCAO_USAR_HABILIDADE.equals(opcao)) {
							if (participanteAgressor) {
								impactosRodadaDefensor = Math.max(0, impactosRodadaDefensor - 1);
							} else {
								impactosRodadaAgressor = Math.max(0, impactosRodadaAgressor - 1);
							}
							registrarUsoHabilidadeCombate(participante, habilidade);
							String detalhe = "Habilidade do capitão " + habilidade.codigo()
									+ ": impacto de canhão de " + oponente + " evitado";
							registrarEventoCombate(participante, "HABILIDADE_CAPITAO", detalhe);
							registrarMensagemPrivada(participante, detalhe);
						}
						continuarCombate();
					}, opcao -> validarDecisaoParticipante(participante, opcao, false)), null);
			return true;
		}
		return false;
	}

	private void rolarLocalizacoesPendentes() {
		String agressor = combateAtual.agressorId();
		String defensor = combateAtual.defensorId();
		int ordem = 1;
		for (int i = 0; i < impactosRodadaAgressor; i++) {
			impactosPendentesCombate.add(new ImpactoPendente(ordem++, agressor, defensor,
					LocalizacaoDano.rolar(dado, ordem - 1)));
		}
		for (int i = 0; i < impactosRodadaDefensor; i++) {
			impactosPendentesCombate.add(new ImpactoPendente(ordem++, defensor, agressor,
					LocalizacaoDano.rolar(dado, ordem - 1)));
		}
		impactosPendentesCombate.sort((a, b) -> Boolean.compare(a.rolagem.escolhaDoAlvo(),
				b.rolagem.escolhaDoAlvo()));
		prepararOportunidadesArmasEspeciais();
		impactosRodadaAgressor = 0;
		impactosRodadaDefensor = 0;
	}

	private void prepararOportunidadesArmasEspeciais() {
		for (String participante : List.of(combateAtual.agressorId(), combateAtual.defensorId())) {
			if (!jogadores.contains(participante)) {
				continue;
			}
			boolean possuiSucesso = impactosPendentesCombate.stream()
					.anyMatch(imp -> imp.origemId.equals(participante) && imp.rolagem.escolhaDoAlvo());
			if (!possuiSucesso) {
				continue;
			}
			for (String armaId : armasDe(participante)) {
				Optional<ArmasEspeciais.Tipo> tipo = tipoArmaEspecial(armaId);
				if (tipo.isEmpty()) {
					continue;
				}
				LocalImpacto redirecionado = tipo.get().localRedirecionado();
				if (redirecionado == null) {
					continue;
				}
				armasOportunidades.add(new ArmaOportunidadeCombate(participante,
						combateAtual.oponenteDe(participante), armaId, tipo.get()));
			}
		}
	}

	private boolean processarProximaArmaEspecial() {
		while (!armasOportunidades.isEmpty()) {
			ArmaOportunidadeCombate oportunidade = armasOportunidades.remove(0);
			if (!armasDe(oportunidade.donoId()).contains(oportunidade.armaId())) {
				continue;
			}
			boolean possuiSucesso = impactosPendentesCombate.stream()
					.anyMatch(imp -> imp.origemId.equals(oportunidade.donoId())
							&& imp.rolagem.escolhaDoAlvo() && !imp.redirecionadoPorArma);
			if (!possuiSucesso) {
				continue;
			}
			String idDecisao = "COMBATE_ARMA_" + (proximoIdDecisao++);
			abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, donoDecisaoParticipante(oportunidade.donoId()),
					"Arma especial após rolar localizações: usar " + oportunidade.armaId() + " ("
							+ oportunidade.tipo().rotulo() + ") para direcionar sucessos a "
							+ oportunidade.tipo().localRedirecionado().name() + "?",
					List.of(oportunidade.armaId(), OPCAO_NAO_USAR), opcao -> {
						if (oportunidade.armaId().equals(opcao)) {
							gastarArma(oportunidade.donoId(), oportunidade.armaId());
							for (ImpactoPendente imp : impactosPendentesCombate) {
								if (imp.origemId.equals(oportunidade.donoId())
										&& imp.rolagem.escolhaDoAlvo() && !imp.redirecionadoPorArma) {
									imp.redirecionadoPorArma = true;
									imp.localArma = oportunidade.tipo().localRedirecionado();
									imp.armaEspecial = oportunidade.armaId();
								}
							}
							registrarEventoCombate(oportunidade.donoId(), "COMBATE_ARMA_ESPECIAL",
									"Arma especial " + oportunidade.armaId() + " usada por "
											+ oportunidade.donoId() + ": sucessos direcionados a "
											+ oportunidade.tipo().localRedirecionado().name());
						}
						continuarCombate();
					}, opcao -> validarDecisaoParticipante(oportunidade.donoId(), opcao, false)), null);
			return true;
		}
		return false;
	}

	private boolean processarFilaImpactos() {
		while (indiceImpactoAtual < impactosPendentesCombate.size()) {
			ImpactoPendente imp = impactosPendentesCombate.get(indiceImpactoAtual);
			if (imp.precisaEscolha()) {
				String dono = donoDecisaoParticipante(imp.alvoId);
				List<String> opcoes = LocalizacaoDano.locaisDeEscolha().stream().map(Enum::name).toList();
				String idDecisao = "COMBATE_LOCAL_" + (proximoIdDecisao++);
				abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, dono,
						"Impacto de sucesso em " + imp.alvoId + ": escolha o local atingido",
						opcoes, opcao -> {
							imp.localEscolhido = LocalImpacto.valueOf(opcao);
							continuarCombate();
						}, opcao -> validarDecisaoParticipante(imp.alvoId, opcao, false)), null);
				return true;
			}
			if (abrirJanelaMudarLocalImpacto(imp)) {
				return true;
			}
			if (abrirJanelaCascoReforcado(imp)) {
				return true;
			}
			aplicarImpacto(imp);
			indiceImpactoAtual++;
		}
		return false;
	}

	/**
	 * Casco reforçado: após a localização do impacto ser determinada, o alvo
	 * pode absorvê-lo uma vez; a modificação fica inativa até a reativação no
	 * porto por 3 ouros. Sem os parâmetros de regra no catálogo, não é ofertado.
	 */
	private boolean abrirJanelaCascoReforcado(ImpactoPendente imp) {
		if (imp.cascoDecidido || !cascoReforcadoAtivo(imp.alvoId)) {
			return false;
		}
		LocalImpacto local = imp.localPretendido();
		if (local == null) {
			return false;
		}
		imp.cascoDecidido = true;
		String idDecisao = "COMBATE_CASCO_" + (proximoIdDecisao++);
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, donoDecisaoParticipante(imp.alvoId),
				"Casco reforçado de " + imp.alvoId + ": absorver o impacto de " + imp.origemId + " em "
						+ local.name() + "?",
				List.of(OPCAO_USAR_CASCO_REFORCADO, OPCAO_NAO_USAR), opcao -> {
					if (OPCAO_USAR_CASCO_REFORCADO.equals(opcao)) {
						imp.absorvidoPorCasco = true;
						definirCascoReforcadoUsado(imp.alvoId, true);
						String detalhe = "Casco reforçado de " + imp.alvoId + " absorveu impacto de "
								+ imp.origemId + " em " + local.name();
						registrarEventoCombate(imp.alvoId, "COMBATE_CASCO_REFORCADO", detalhe);
						registrarMensagemPrivada(imp.alvoId, detalhe);
					}
					continuarCombate();
				}, opcao -> validarDecisaoParticipante(imp.alvoId, opcao, false)), null);
		return true;
	}

	/**
	 * Habilidade CAP-06: uma vez por batalha, o capitão pode mudar o local de um
	 * impacto recebido (não se aplica a ataques mercantes, fora do combate).
	 */
	private boolean abrirJanelaMudarLocalImpacto(ImpactoPendente imp) {
		if (imp.habilidadeDecidida || imp.rolagem.escolhaDoAlvo() || imp.redirecionadoPorArma) {
			return false;
		}
		if (!jogadores.contains(imp.alvoId)) {
			return false;
		}
		Optional<HabilidadeCapitao> habilidadeOpt = habilidadeProvisoria(imp.alvoId,
				HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA);
		if (habilidadeOpt.isEmpty() || !habilidadeCombateDisponivel(imp.alvoId, habilidadeOpt.get())) {
			return false;
		}
		LocalImpacto atual = imp.localPretendido();
		if (atual == null) {
			return false;
		}
		HabilidadeCapitao habilidade = habilidadeOpt.get();
		imp.habilidadeDecidida = true;
		List<String> opcoes = new ArrayList<>();
		opcoes.add(OPCAO_NAO_USAR);
		for (LocalImpacto local : LocalizacaoDano.locaisDeEscolha()) {
			if (local != atual) {
				opcoes.add(local.name());
			}
		}
		String idDecisao = "COMBATE_HABILIDADE_" + (proximoIdDecisao++);
		abrirJanelaSuspensao(new JanelaSuspensao(idDecisao, donoDecisaoParticipante(imp.alvoId),
				"Habilidade do capitão " + habilidade.codigo() + ": mudar o local do impacto recebido de "
						+ imp.origemId + " (atual " + atual.name() + ")?",
				opcoes, opcao -> {
					if (!OPCAO_NAO_USAR.equals(opcao)) {
						LocalImpacto novo = LocalImpacto.valueOf(opcao);
						if (novo != atual) {
							imp.localAlteradoPorHabilidade = true;
							imp.localHabilidade = novo;
							registrarUsoHabilidadeCombate(imp.alvoId, habilidade);
							String detalhe = "Habilidade do capitão " + habilidade.codigo()
									+ ": impacto recebido de " + imp.origemId + " mudou de "
									+ atual.name() + " para " + novo.name();
							registrarEventoCombate(imp.alvoId, "HABILIDADE_CAPITAO", detalhe);
							registrarMensagemPrivada(imp.alvoId, detalhe);
						}
					}
					continuarCombate();
				}, opcao -> validarDecisaoParticipante(imp.alvoId, opcao, false)), null);
		return true;
	}

	private void aplicarImpacto(ImpactoPendente imp) {
		LocalImpacto local = imp.localPretendido();
		if (local == null) {
			return;
		}
		String alvo = imp.alvoId;
		boolean destruidoAntes = localDestruidoParticipante(alvo, local);
		LocalImpacto destino = local;
		boolean redirecionadoCasco = false;
		boolean anulado = false;
		if (local != LocalImpacto.CASCO && destruidoAntes) {
			boolean impedirTransferencia = imp.redirecionadoPorArma
					&& locaisDestruidosNaRodada.contains(chaveLocal(alvo, local));
			LocalImpacto efetivo = LocalizacaoDano.destinoEfetivo(local, true, impedirTransferencia);
			if (efetivo == null) {
				anulado = true;
			} else {
				destino = efetivo;
				redirecionadoCasco = efetivo != local;
			}
		}
		boolean absorvido = imp.absorvidoPorCasco;
		int cargasDescartadas = 0;
		if (!anulado && !absorvido) {
			cargasDescartadas = aplicarUmPontoDanoParticipante(alvo, destino);
			if (localDestruidoParticipante(alvo, destino)) {
				locaisDestruidosNaRodada.add(chaveLocal(alvo, destino));
			}
		}
		impactosCombateAtual.add(new ImpactoCombate(imp.ordem, imp.origemId, alvo,
				imp.rolagem.face(), imp.rolagem.local(), anulado ? null : destino,
				imp.rolagem.escolhaDoAlvo(), redirecionadoCasco, anulado, absorvido, imp.armaEspecial,
				imp.localAlteradoPorHabilidade
						? HabilidadeCapitao.MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA
						: null));
		StringBuilder detalhe = new StringBuilder("Impacto de ").append(imp.origemId).append(" em ")
				.append(alvo).append(": ");
		if (anulado) {
			detalhe.append("anulado por exceção de arma especial em ").append(local.name());
		} else if (absorvido) {
			detalhe.append(destino.name()).append(" (absorvido pelo casco reforçado)");
		} else {
			detalhe.append(destino.name());
			if (redirecionadoCasco) {
				detalhe.append(" (redirecionado ao casco)");
			}
			if (cargasDescartadas > 0) {
				detalhe.append("; cargas descartadas: ").append(cargasDescartadas);
			}
		}
		registrarEventoCombate(imp.origemId, "COMBATE_IMPACTO", detalhe.toString());
	}

	private String chaveLocal(String participanteId, LocalImpacto local) {
		return participanteId + ":" + local.name();
	}

	private int aplicarUmPontoDanoParticipante(String participanteId, LocalImpacto local) {
		if (jogadores.contains(participanteId)) {
			if (local == LocalImpacto.TRIPULACAO) {
				int atual = tripulacaoAtualDe(participanteId);
				definirTripulacaoAtual(participanteId, Math.max(0, atual - 1));
				sincronizarDanoTripulacao(participanteId);
				return 0;
			}
			definirDano(participanteId, local, danoDe(participanteId, local) + 1);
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
		int capacidade = capacidadeDeCarga(jogadorId);
		int descartadas = 0;
		while (cargas.size() > capacidade) {
			int indice = aleatoriedade().proximoInt(cargas.size());
			Carga descartada = cargas.remove(indice);
			if (preparacao != null) {
				preparacao.descartarCartaCarga(cartaCargaPorId(descartada.id()));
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

	private void processarPosImpactos() {
		Combate.ResultadoRodadaNaval resultado = combateAtual.ultimaRodada();
		if (resultado != null && resultado.fugaBloqueada()) {
			String vencedorFuga = resultado.disputa() == null ? null : resultado.disputa().vencedorId();
			registrarEventoCombate(vencedorFuga == null ? combateAtual.agressorId() : vencedorFuga,
					"COMBATE_FUGA_BLOQUEADA",
					"Fuga de " + vencedorFuga + " bloqueada: o oponente obteve sucesso");
		}
		if (alguemAfundouEmCombate()) {
			String agressor = combateAtual.agressorId();
			String defensor = combateAtual.defensorId();
			boolean agressorAfundou = participanteAfundado(agressor);
			boolean defensorAfundou = participanteAfundado(defensor);
			if (agressorAfundou && defensorAfundou) {
				encerrarCombate(Combate.Desfecho.EMPATE, null, null,
						"Ambos os navios afundaram na mesma rodada");
			} else if (agressorAfundou) {
				encerrarCombate(Combate.Desfecho.VITORIA_NAVAL, defensor, agressor,
						"Navio do agressor afundou");
			} else {
				encerrarCombate(Combate.Desfecho.VITORIA_NAVAL, agressor, defensor,
						"Navio do defensor afundou");
			}
			return;
		}
		if (resultado == null) {
			iniciarProximaRodadaCombate();
			return;
		}
		if (resultado.fugaDupla()) {
			encerrarCombate(Combate.Desfecho.FUGA_DUPLA, null, null,
					"Ambos escolheram fugir; combate encerrado sem disputa");
			return;
		}
		String vencedor = resultado.disputa() == null ? null : resultado.disputa().vencedorId();
		if (resultado.fugaBemSucedida() && vencedor != null) {
			encerrarCombateComFuga(vencedor, "Fuga bem-sucedida de " + vencedor);
			return;
		}
		if (resultado.fugaBloqueada()) {
			iniciarProximaRodadaCombate();
			return;
		}
		if (resultado.abordagem() && vencedor != null) {
			String alvo = combateAtual.oponenteDe(vencedor);
			if (Abordagem.batalhaNavalContinua(participanteAfundado(vencedor),
					tripulacaoAtualParticipante(vencedor))) {
				registrarEventoCombate(vencedor, "COMBATE_ABORDAGEM_CANCELADA",
						"Abordagem de " + vencedor + " cancelada: tripulação reduzida a zero; batalha naval continua");
				iniciarProximaRodadaCombate();
				return;
			}
			if (!Abordagem.podeIniciarCombateTripulacao(participanteAfundado(vencedor),
					tripulacaoAtualParticipante(vencedor))) {
				iniciarProximaRodadaCombate();
				return;
			}
			iniciarCombateTripulacaoPorAbordagem(vencedor, alvo);
			return;
		}
		iniciarProximaRodadaCombate();
	}

	private void iniciarProximaRodadaCombate() {
		combateAtual.proximaRodada();
		puasOportunidades.clear();
		armasOportunidades.clear();
		ganchosOportunidades.clear();
		impactosPendentesCombate.clear();
		locaisDestruidosNaRodada.clear();
		indiceImpactoAtual = 0;
		aposFilaImpactos = null;
		etapaCombate = EtapaCombate.DECLARACAO;
		registrarEventoCombate(combateAtual.agressorId(), "COMBATE_NOVA_RODADA",
				"Combate naval entra na rodada " + combateAtual.rodada());
	}

	private void iniciarCombateTripulacaoPorAbordagem(String abordadorId, String alvoId) {
		int tripulacaoAbordador = tripulacaoAtualParticipante(abordadorId);
		int tripulacaoAlvo = tripulacaoAtualParticipante(alvoId);
		contextoUso = ContextoUso.COMBATE_TRIPULACAO;
		Tripulacao tripulacao = new Tripulacao(abordadorId, tripulacaoAbordador,
				liderancaParticipante(abordadorId), alvoId, tripulacaoAlvo, liderancaParticipante(alvoId));
		combatesTripulacao.add(tripulacao);
		tripulacaoCombateAtual = tripulacao;
		executarRodadasTripulacao(tripulacao);
		aplicarTripulacaoAoParticipante(abordadorId, tripulacao.tripulacaoDe(abordadorId));
		aplicarTripulacaoAoParticipante(alvoId, tripulacao.tripulacaoDe(alvoId));
		if (tripulacao.vencedorId() != null) {
			encerrarCombate(Combate.Desfecho.VITORIA_TRIPULACAO, tripulacao.vencedorId(),
					tripulacao.perdedorId(), "Combate de tripulação vencido por " + tripulacao.vencedorId());
		} else {
			encerrarCombate(Combate.Desfecho.SEM_VENCEDOR, null, null,
					"Combate de tripulação encerrado sem vencedor");
		}
	}

	private void executarRodadasTripulacao(Tripulacao tripulacao) {
		while (!tripulacao.encerrado()) {
			int antesPrimeiro = tripulacao.tripulacaoDe(tripulacao.primeiroId());
			int antesSegundo = tripulacao.tripulacaoDe(tripulacao.segundoId());
			if (antesPrimeiro <= 0 || antesSegundo <= 0) {
				encerrarTripulacaoSemRodada(tripulacao, antesPrimeiro, antesSegundo);
				break;
			}
			String idPrimeiro = "T" + (proximoTesteId++);
			String idSegundo = "T" + (proximoTesteId++);
			TestePericia testePrimeiro = Tripulacao.executarTesteLideranca(idPrimeiro,
					tripulacao.primeiroId(), tripulacao.liderancaDe(tripulacao.primeiroId()),
					modificadoresLideranca(tripulacao.primeiroId()), dado, CONTEXTO_COMBATE_TRIPULACAO);
			TestePericia testeSegundo = Tripulacao.executarTesteLideranca(idSegundo,
					tripulacao.segundoId(), tripulacao.liderancaDe(tripulacao.segundoId()),
					modificadoresLideranca(tripulacao.segundoId()), dado, CONTEXTO_COMBATE_TRIPULACAO);
			testesPericia.add(testePrimeiro);
			testesPericia.add(testeSegundo);
			Tripulacao.Rodada rodada = Tripulacao.calcularRodada(tripulacao.numeroRodada() + 1,
					tripulacao.primeiroId(), antesPrimeiro, tripulacao.liderancaDe(tripulacao.primeiroId()),
					tripulacao.segundoId(), antesSegundo, tripulacao.liderancaDe(tripulacao.segundoId()),
					testePrimeiro, testeSegundo);
			tripulacao.aplicarRodada(rodada);
			registrarEventoCombate(tripulacao.primeiroId(), "COMBATE_TRIPULACAO",
					"Liderança: " + tripulacao.primeiroId() + " " + testePrimeiro.sucessos()
							+ " sucesso(s), " + tripulacao.segundoId() + " " + testeSegundo.sucessos()
							+ " sucesso(s); tripulação " + rodada.tripulacaoDepoisPrimeiro() + " x "
							+ rodada.tripulacaoDepoisSegundo());
		}
	}

	private void encerrarTripulacaoSemRodada(Tripulacao tripulacao, int antesPrimeiro, int antesSegundo) {
		if (antesPrimeiro <= 0 && antesSegundo <= 0) {
			tripulacao.encerrar(Tripulacao.Desfecho.SEM_VENCEDOR, null, null,
					"Ambos sem tripulação");
		} else if (antesPrimeiro <= 0) {
			tripulacao.encerrar(Tripulacao.Desfecho.VITORIA_SEGUNDO, tripulacao.segundoId(),
					tripulacao.primeiroId(), "Tripulação do primeiro combatente já estava a zero");
		} else {
			tripulacao.encerrar(Tripulacao.Desfecho.VITORIA_PRIMEIRO, tripulacao.primeiroId(),
					tripulacao.segundoId(), "Tripulação do segundo combatente já estava a zero");
		}
	}

	private List<TestePericia.Modificador> modificadoresLideranca(String participanteId) {
		if (!jogadores.contains(participanteId)) {
			return List.of();
		}
		return ganchos.modificadoresTeste(this, participanteId, Pericia.LIDERANCA, CONTEXTO_COMBATE_TRIPULACAO);
	}

	private void aplicarTripulacaoAoParticipante(String participanteId, int tripulacaoFinal) {
		if (jogadores.contains(participanteId)) {
			definirTripulacaoAtual(participanteId, tripulacaoFinal);
			sincronizarDanoTripulacao(participanteId);
			return;
		}
		Npc npc = npcPorId(participanteId).orElse(null);
		if (npc == null) {
			return;
		}
		int atual = npc.tripulacaoAtual();
		if (tripulacaoFinal < atual) {
			npc.aplicarDano(LocalImpacto.TRIPULACAO, atual - tripulacaoFinal);
		}
	}

	private boolean alguemAfundouEmCombate() {
		return participanteAfundado(combateAtual.agressorId())
				|| participanteAfundado(combateAtual.defensorId());
	}

	private boolean participanteAfundado(String participanteId) {
		return localDestruidoParticipante(participanteId, LocalImpacto.CASCO);
	}

	private void encerrarCombate(Combate.Desfecho desfecho, String vencedorId, String perdedorId, String motivo) {
		if (combateAtual == null || combateAtual.encerrado()) {
			return;
		}
		combateAtual.encerrar(desfecho, vencedorId, perdedorId, motivo);
		registrarEventoCombate(combateAtual.agressorId(), "COMBATE_FIM",
				motivo + (vencedorId == null ? "" : " (vencedor: " + vencedorId + ")"));
		etapaCombate = null;
	}

	private void encerrarCombateComFuga(String fugitivoId, String motivo) {
		if (combateAtual == null || combateAtual.encerrado()) {
			return;
		}
		combateAtual.encerrarComFuga(fugitivoId, motivo);
		registrarEventoCombate(fugitivoId, "COMBATE_FIM", motivo);
		etapaCombate = null;
	}

	private void finalizarCombateAtual() {
		if (combateAtual == null) {
			return;
		}
		if (!posCombateProcessado) {
			posCombateProcessado = true;
			finalizarConsequenciasCombate();
		}
		for (String participante : List.of(combateAtual.agressorId(), combateAtual.defensorId())) {
			if (!npcPorId(participante).isPresent()) {
				continue;
			}
			boolean derrotado = participante.equals(combateAtual.perdedorId())
					|| participanteAfundado(participante)
					|| tripulacaoAtualParticipante(participante) <= 0
					|| capitaesMortos.contains(participante);
			if (derrotado) {
				removerNpcDerrotado(participante);
			} else if (npcPorId(participante).isPresent()) {
				restaurarDanosNpcSobrevivente(participante);
			}
		}
		for (String participante : List.of(combateAtual.agressorId(), combateAtual.defensorId())) {
			if (jogadores.contains(participante)) {
				repararCanhaoAlanMacCall(participante);
			}
		}
		contextoUso = ContextoUso.FORA_COMBATE;
		tripulacaoCombateAtual = null;
		etapaCombate = null;
		Runnable continuacao = aoTerminarCombate;
		aoTerminarCombate = null;
		versao++;
		if (continuacao != null) {
			continuacao.run();
		}
		encerrarTurnoSeJogadorMorto();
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
			return tripulacaoAtualDe(participanteId);
		}
		Npc npc = npcPorId(participanteId).orElse(null);
		return npc == null ? 0 : npc.tripulacaoAtual();
	}

	private int canhoesAtuaisParticipante(String participanteId) {
		if (jogadores.contains(participanteId)) {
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
			Capitao capitao = preparacao == null ? null : preparacao.capitao(participanteId);
			return capitao == null ? 0 : capitao.valor(Pericia.LIDERANCA);
		}
		Npc npc = npcPorId(participanteId).orElse(null);
		return npc == null ? 0 : npc.pericias().lideranca();
	}

	// ---- Fase 12: saque, captura, morte, sucessão e aposentadoria ----

	private void finalizarConsequenciasCombate() {
		Combate.Desfecho desfecho = combateAtual.desfecho();
		String vencedor = combateAtual.vencedorId();
		String perdedor = combateAtual.perdedorId();
		if (desfecho == Combate.Desfecho.VITORIA_TRIPULACAO
				|| desfecho == Combate.Desfecho.VITORIA_NAVAL) {
			boolean porAbordagem = desfecho == Combate.Desfecho.VITORIA_TRIPULACAO;
			if (vencedor != null && jogadores.contains(vencedor) && !participanteAfundado(vencedor)) {
				concederGloriaCombate(vencedor);
			}
			if (perdedor != null) {
				if (jogadores.contains(perdedor)) {
					processarMorteJogador(perdedor, vencedor, porAbordagem,
							desfecho == Combate.Desfecho.VITORIA_NAVAL);
				} else {
					Npc npc = npcPorId(perdedor).orElse(null);
					if (npc != null) {
						processarDerrotaNpc(vencedor, npc, porAbordagem);
					}
				}
			}
		} else if (desfecho == Combate.Desfecho.EMPATE) {
			for (String participante : List.of(combateAtual.agressorId(), combateAtual.defensorId())) {
				if (jogadores.contains(participante) && participanteAfundado(participante)) {
					processarMorteJogador(participante, null, false, true);
				}
			}
		}
	}

	private void processarConsequenciasTripulacaoAvulsa(String jogadorId, String adversarioId,
			Tripulacao tripulacao) {
		String vencedor = tripulacao.vencedorId();
		String perdedor = tripulacao.perdedorId();
		if (vencedor == null || perdedor == null) {
			return;
		}
		if (jogadores.contains(vencedor)) {
			concederGloriaCombate(vencedor);
			concluirMissaoPorCombateTripulacao(vencedor);
			if (jogadores.contains(perdedor)) {
				processarMorteJogador(perdedor, vencedor, true, false);
			} else {
				Npc npc = npcPorId(perdedor).orElse(null);
				if (npc != null) {
					processarDerrotaNpc(vencedor, npc, true);
					removerNpcDerrotado(npc.id());
				}
			}
		} else if (jogadores.contains(perdedor)) {
			processarMorteJogador(perdedor, vencedor, false, false);
		}
		repararCanhaoAlanMacCall(jogadorId);
	}

	private void concluirMissaoPorCombateTripulacao(String jogadorId) {
		Missao missao = missaoAtivaDoTipo(jogadorId, TipoConclusaoMissao.COMBATE_TRIPULACAO);
		if (missao == null) {
			return;
		}
		if (EfeitoCarta.FRAUDE_SUJA.equals(missao.detalhes().efeito().codigo())) {
			removerRecompensa(jogadorId, Nacao.INGLATERRA, 1);
		}
		aplicarConclusaoMissao(missao, jogadorId, missao.detalhes().recompensaOuro());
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
		processarMorteJogador(perdedor, vencedor, jogadores.contains(vencedor), false);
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

	private void processarDerrotaNpc(String vencedorId, Npc npc, boolean porAbordagem) {
		if (npc == null || vencedorId == null || !jogadores.contains(vencedorId)) {
			return;
		}
		concluirMissoesPorDerrotaEmbarcacao(vencedorId);
		if (npc.categoria() == CategoriaNpc.PIRATA) {
			concederPremioDerrotaNpcPirata(vencedorId, npc.embarcacao());
		} else if (npc.categoria() == CategoriaNpc.NAVAL && npc.nacao() != null
				&& npc.nacao() != Nacao.DESCONHECIDA) {
			registrarRecompensaPorDerrotaNaval(vencedorId, npc.nacao());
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
		boolean afundado = localDestruidoParticipante(npc.id(), LocalImpacto.CASCO);
		boolean podeCapturar = Captura.podeReivindicar(true, afundado);
		Navio navio = afundado ? null : npc.navioBase();
		EnumMap<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local == LocalImpacto.TRIPULACAO) {
				continue;
			}
			int valor = npc.dano(local);
			if (valor > 0) {
				danos.put(local, valor);
			}
		}
		if (npc.categoria() == CategoriaNpc.NAVAL) {
			List<Carta> compradas = new ArrayList<>();
			int ouro = 0;
			for (int i = 0; i < 3 && preparacao != null; i++) {
				Optional<Carta> comprada = preparacao.comprarCartaCarga();
				if (comprada.isEmpty()) {
					break;
				}
				compradas.add(comprada.get());
				ouro += comprada.get().detalhes().saqueOuro();
			}
			int impactos = npc.dano(LocalImpacto.CARGA);
			List<Carta> restantes = new ArrayList<>(compradas);
			for (int i = 0; i < impactos && !restantes.isEmpty(); i++) {
				Carta descartada = restantes.remove(aleatoriedade().proximoInt(restantes.size()));
				if (preparacao != null) {
					preparacao.descartarCartaCarga(descartada);
				}
			}
			List<Carga> cargas = new ArrayList<>();
			for (Carta carta : restantes) {
				cargas.add(new Carga(carta.id(), mercadoriaDaCargaId(carta.id())));
			}
			return new Saque.Oportunidade(vencedorId, npc.id(), Saque.TipoAlvo.EMBARCACAO_NAVAL, true,
					afundado, ouro, cargas, List.of(), null, List.of(), List.of(), navio, danos,
					podeCapturar, impactos);
		}
		return new Saque.Oportunidade(vencedorId, npc.id(), Saque.TipoAlvo.NPC_PIRATA, true, afundado,
				0, List.of(), List.of(), null, List.of(), List.of(), navio, danos, podeCapturar, 0);
	}

	private Saque.Oportunidade criarOportunidadeSaqueJogador(String vencedorId, String derrotadoId) {
		int ouro = ouroDe(derrotadoId);
		List<Carga> cargas = new ArrayList<>(cargaDe(derrotadoId));
		List<Carta> cartas = preparacao == null ? List.of()
				: new ArrayList<>(preparacao.cartasGloria(derrotadoId));
		Rumor rumor = rumorSecretoPrincipal(derrotadoId);
		List<String> armas = new ArrayList<>(armasDe(derrotadoId));
		List<Especialista> especialistas = new ArrayList<>(
				especialistasPorJogador.getOrDefault(derrotadoId, List.of()));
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
			boolean navioAfundado) {
		if (jogadorId == null || !jogadores.contains(jogadorId) || capitaesMortos.contains(jogadorId)) {
			return;
		}
		if (sobreviventesProtegidos.remove(jogadorId)) {
			int tripulacao = Math.max(1, tripulacaoAtualDe(jogadorId));
			definirTripulacaoAtual(jogadorId, tripulacao);
			sincronizarDanoTripulacao(jogadorId);
			registrarEventoPublico(jogadorId, "GLORIA",
					"Sobrevivente: capitão conservado após a derrota");
			registrarMensagemPrivada(jogadorId,
					"Sobrevivente: capitão conservado após a derrota com tripulação mínima " + tripulacao);
			versao++;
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
		capitaesMortos.add(jogadorId);
		if (vencedorId != null && !vencedorId.equals(jogadorId) && jogadores.contains(vencedorId)) {
			concederPremioDerrotaJogadorPirata(vencedorId, jogadorId);
		}
		Saque.Oportunidade oportunidade = null;
		if (permitirSaque && !navioAfundado && vencedorId != null && !vencedorId.equals(jogadorId)
				&& jogadores.contains(vencedorId)) {
			oportunidade = criarOportunidadeSaqueJogador(vencedorId, jogadorId);
		}
		descartarPossesDoCapitao(jogadorId, oportunidade != null);
		if (oportunidade != null) {
			saquesPendentes.put(vencedorId, oportunidade);
			registrarMensagemPrivada(vencedorId,
					"Saque disponível após derrotar " + jogadorId + " por abordagem");
		}
		if (preparacao != null && preparacao.modo() == ModoCapitaes.LOTE_ESCOLHA) {
			if (!preparacao.temCapitaoNoLote(jogadorId)) {
				encerrarSemSubstituto();
				registrarEventoPublico(jogadorId, "MORTE",
						"Capitão de " + jogadorId + " morreu sem capitão substituto; partida encerrada");
			} else {
				sucessoesPendentes.put(jogadorId, new SucessaoPendente(jogadorId, Sucessao.Motivo.MORTE,
						null, null));
				registrarEventoPublico(jogadorId, "MORTE",
						"Capitão de " + jogadorId + " morreu; escolha o próximo capitão do lote");
			}
			versao++;
			return;
		}
		Optional<Capitao> sucessor = sortearSucessor(jogadorId);
		if (sucessor.isEmpty()) {
			encerrarSemSubstituto();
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
		}
		versao++;
	}

	private void descartarPossesDoCapitao(String jogadorId, boolean preservarParaSaque) {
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
		}
		if (preparacao != null) {
			List<Carta> cartas = preparacao.removerTodasCartasGloria(jogadorId);
			if (!preservarParaSaque) {
				for (Carta carta : cartas) {
					descartarCartaGloria(jogadorId, carta);
				}
			} else if (cartas.size() > 1) {
				for (int i = 1; i < cartas.size(); i++) {
					descartarCartaGloria(jogadorId, cartas.get(i));
				}
			}
		}
		List<Rumor> rumores = removerTodosRumoresSecretos(jogadorId);
		if (!preservarParaSaque && preparacao != null) {
			for (Rumor rumor : rumores) {
				preparacao.descartarCartaRumor(rumor.carta());
			}
		}
		rumoresVisiveisPorJogador.remove(jogadorId);
		List<Carga> cargas = cargaDe(jogadorId);
		definirCarga(jogadorId, List.of());
		if (!preservarParaSaque && preparacao != null) {
			for (Carga carga : cargas) {
				preparacao.descartarCartaCarga(cartaCargaPorId(carga.id()));
			}
		}
		definirArmas(jogadorId, List.of());
		especialistasPorJogador.remove(jogadorId);
		if (tabuleiro != null) {
			tabuleiro.limparRecompensas(jogadorId);
		}
		ultimaCompraPorJogador.remove(jogadorId);
		comprasComGloria.remove(jogadorId);
		perdoesUsados.removeIf(chave -> chave.endsWith(":" + jogadorId));
		Map<String, ValorJson> estado = new LinkedHashMap<>();
		estado.put("ouro", new NumeroJson(BigDecimal.ZERO));
		estado.put("tripulacaoAtual", new NumeroJson(BigDecimal.ZERO));
		estado.put("danos", danosZeradosJson());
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
		for (Npc npc : npcsAtivos.values()) {
			if (npc.categoria() == CategoriaNpc.PIRATA && zona.equals(npc.zonaId())) {
				return true;
			}
		}
		return false;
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
		decisaoPendente = new DecisaoPendente(ID_DECISAO_SUCESSAO_LOTE, jogadorId,
				"Escolha o capitão sucessor do seu lote e a embarcação (ESCUNA ou CARAVELA)",
				opcoes);
		continuacaoDecisao = null;
		validadorDecisao = null;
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
		TipoNavio tipo = pendente.navioEscolhido;
		if (tipo == null) {
			tipo = preparacao.escolhaNavio(jogadorId);
			if (tipo == null || !tipo.escolhaInicial()) {
				tipo = TipoNavio.ESCUNA;
			}
		}
		Navio navio = NaviosIniciais.criar("NAVIO-" + jogadorId, tipo, preparacao.catalogo());
		preparacao.substituirNavio(jogadorId, navio);
		int enterrado = ouroEnterrado.getOrDefault(jogadorId, 0);
		Sucessao.OuroInicial regra = Sucessao.ouroInicial(enterrado);
		ouroEnterrado.put(jogadorId, regra.ouroEnterradoRestante());
		portoOuroEnterrado.put(jogadorId, novo.portoOrigem());
		preparacao.definirOuroInicial(jogadorId, regra.ouroABordo());
		List<Carta> cartasIniciais = preparacao.adicionarCartasGloriaIniciais(jogadorId);
		Map<String, ValorJson> estado = new LinkedHashMap<>();
		estado.put("ouro", new NumeroJson(BigDecimal.valueOf(regra.ouroABordo())));
		estado.put("tripulacaoAtual", new NumeroJson(BigDecimal.valueOf(navio.tripulacao())));
		estado.put("danos", danosZeradosJson());
		estado.put("carga", ListaJson.empty());
		estado.put("armasEspeciais", ListaJson.empty());
		estado.put("modificacoes", ListaJson.empty());
		salvarEstado(jogadorId, estado);
		posicoesNavios.put(jogadorId, PosicaoNavio.emPorto(zonaDoPorto(novo.portoOrigem()),
				novo.portoOrigem()));
		revelarModificacaoDoPorto(novo.portoOrigem());
		aplicarEfeitosIniciaisDeHabilidade();
		capitaesMortos.remove(jogadorId);
		String detalhe = "Sucessão: " + novo.id() + " assume em " + novo.portoOrigem()
				+ " (" + pendente.motivo.name() + ")";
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
				numeroRodada, declarantesAtuais(), detalhe);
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
				resolucao.vencedores(), pontuacoes, metaVitoria, numeroRodada, declarantesAtuais(), detalhe);
		motivoEncerramento = motivo;
		encerrada = true;
		turnoAtual = null;
		eventos.add(new Evento(0, jogadores.get(0), "FIM_DE_JOGO", detalhe));
		versao++;
	}

	private ResultadoAcao executarAposentadoria(String jogadorId, long sequencia) {
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
		boolean emPortoConfirmado = posicao != null && posicao.emPorto() && tabuleiro != null
				&& tabuleiro.porto(posicao.portoId()) != null;
		boolean turnoAtivo = turnoAtual != null && turnoAtual.jogadorId().equals(jogadorId);
		boolean jaAgiu = turnoAtual != null && turnoAtual.acaoExecutada();
		if (!Aposentadoria.permitida(turnoAtivo, emPortoConfirmado, jaAgiu, decisaoPendente != null)) {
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
		descartarPossesDoCapitao(jogadorId, false);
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

	private DeclaracaoRegistrada registrarDeclaracaoVitoria(String jogadorId, Long sequencia) {
		if (encerrada || resultado != null) {
			rejeitarDeclaracao(jogadorId, sequencia, RegraJogoException.PARTIDA_ENCERRADA,
					"A partida já foi encerrada");
		}
		if (preparacao != null && !preparacao.revelada()) {
			rejeitarDeclaracao(jogadorId, sequencia, RegraJogoException.DECLARACAO_INVALIDA,
					"Declaração de vitória exige preparação revelada");
		}
		if (declaracoesVitoria.stream().anyMatch(declaracao -> declaracao.jogadorId().equals(jogadorId))) {
			rejeitarDeclaracao(jogadorId, sequencia, RegraJogoException.DECLARACAO_INVALIDA,
					"Jogador já declarou vitória nesta partida: " + jogadorId);
		}
		int gloria = gloriaPublica(jogadorId);
		int enterrado = ouroEnterrado.getOrDefault(jogadorId, 0);
		int secretos = OuroEnterrado.pontosSecretos(enterrado);
		int total = gloria + secretos;
		if (!DeclaracaoVitoria.elegivel(gloria, enterrado, metaVitoria)) {
			rejeitarDeclaracao(jogadorId, sequencia, RegraJogoException.DECLARACAO_INVALIDA,
					"Jogador ainda não atingiu a meta " + metaVitoria + ": glória pública " + gloria
							+ " + pontos secretos " + secretos + " = " + total);
		}
		DeclaracaoRegistrada declaracao = new DeclaracaoRegistrada(
				rodadaAtual == null ? 0 : rodadaAtual.numero(), jogadorId, gloria, enterrado, secretos,
				total, metaVitoria);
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
		if (encerrada || resultado != null) {
			throw new RegraJogoException(RegraJogoException.PARTIDA_ENCERRADA, "A partida já foi encerrada");
		}
		sincronizarAndamentoComPreparacao();
		DeclaracaoRegistrada declaracao = registrarDeclaracaoVitoria(jogadorId, null);
		eventos.add(new Evento(0, jogadorId, ACAO_DECLARAR_VITORIA, detalheDeclaracao(declaracao)));
		versao++;
		return declaracao;
	}

	public synchronized Optional<Saque.Oportunidade> saquePendente(String vencedorId) {
		validarJogador(vencedorId);
		return Optional.ofNullable(saquesPendentes.get(vencedorId));
	}

	public synchronized List<Saque.Oportunidade> saquesPendentes() {
		return List.copyOf(saquesPendentes.values());
	}

	public synchronized boolean capitaoEmSucessao(String jogadorId) {
		validarJogador(jogadorId);
		return sucessoesPendentes.containsKey(jogadorId);
	}

	public synchronized Optional<Capitao> capitaoSucessor(String jogadorId) {
		validarJogador(jogadorId);
		SucessaoPendente pendente = sucessoesPendentes.get(jogadorId);
		return pendente == null || pendente.capitao == null ? Optional.empty() : Optional.of(pendente.capitao);
	}

	public synchronized Optional<String> portoOuroEnterrado(String jogadorId) {
		validarJogador(jogadorId);
		return Optional.ofNullable(portoOuroEnterrado.get(jogadorId));
	}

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

	public synchronized Saque.Resultado saquearTudo(String vencedorId) {
		validarJogador(vencedorId);
		Saque.Oportunidade op = saquesPendentes.get(vencedorId);
		if (op == null) {
			throw new RegraJogoException(RegraJogoException.SEM_SAQUE,
					"Não há saque pendente para " + vencedorId);
		}
		List<Carga> cargaAtual = cargaDe(vencedorId);
		int espacoCarga = Math.max(0, capacidadeDeCarga(vencedorId) - cargaAtual.size());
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
		List<Especialista> atuais = especialistasPorJogador.getOrDefault(vencedorId, List.of());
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

	public synchronized Saque.Resultado capturarNavio(String vencedorId) {
		validarJogador(vencedorId);
		return aplicarSaque(vencedorId, Saque.Escolha.apenasNavio());
	}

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
		int capacidade = capturar ? Captura.capacidadeCarga(op.navio(), op.danosNavio())
				: capacidadeDeCarga(vencedorId);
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
		List<Especialista> atuais = especialistasPorJogador.getOrDefault(vencedorId, List.of());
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
			especialistasPorJogador.computeIfAbsent(vencedorId, chave -> new ArrayList<>()).add(transferido);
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
		limparDanos(vencedorId);
		for (Map.Entry<LocalImpacto, Integer> entrada : op.danosNavio().entrySet()) {
			if (entrada.getKey() != LocalImpacto.TRIPULACAO && entrada.getValue() > 0) {
				definirDano(vencedorId, entrada.getKey(), entrada.getValue());
			}
		}
		definirTripulacaoAtual(vencedorId, Captura.tripulacaoTransferida(tripulacaoAntes, novo));
		sincronizarDanoTripulacao(vencedorId);
		return novo.tipo().name();
	}

	private void descartarItensNaoReivindicados(Saque.Oportunidade op, Saque.Escolha escolha) {
		if (preparacao == null) {
			return;
		}
		for (Carga carga : op.cargas()) {
			if (!escolha.cargas().contains(carga.id())) {
				preparacao.descartarCartaCarga(cartaCargaPorId(carga.id()));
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

	public synchronized ControleNpc designarControleNpc(String npcId, String controladorId, String oponenteId) {
		validarJogador(controladorId);
		validarJogador(oponenteId);
		Npc npc = npcPorId(npcId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.EVENTO_INVALIDO, "NPC desconhecido: " + npcId));
		ControleNpc controle = new ControleNpc(npc.id(), oponenteId, controladorId);
		controlesNpc.put(npc.id(), controle);
		registrarEventoPublico(jogadores.get(0), "NPC_CONTROLE",
				"NPC " + npc.id() + " controlado por " + controladorId + " contra " + oponenteId);
		versao++;
		return controle;
	}

	public synchronized Optional<ControleNpc> controleNpc(String npcId) {
		return npcId == null ? Optional.empty() : Optional.ofNullable(controlesNpc.get(npcId.trim()));
	}

	public synchronized List<ControleNpc> controlesNpc() {
		return List.copyOf(controlesNpc.values());
	}

	public synchronized void marcarControladorNpcDesconectado(String npcId) {
		ControleNpc controle = exigirControleNpc(npcId);
		controle.marcarDesconectado();
		versao++;
	}

	public synchronized void reconectarControladorNpc(String npcId) {
		ControleNpc controle = exigirControleNpc(npcId);
		controle.reconectar();
		versao++;
	}

	public synchronized void validarEscolhaNpc(String npcId, String acao, int canhoesOponente,
			int tripulacaoOponente) {
		ControleNpc controle = exigirControleNpc(npcId);
		Npc npc = npcPorId(npcId).orElseThrow(() -> new RegraJogoException(
				RegraJogoException.EVENTO_INVALIDO, "NPC desconhecido: " + npcId));
		controle.validarEscolha(acao, npc.canhoesAtuais(), npc.tripulacaoAtual(), canhoesOponente,
				tripulacaoOponente);
	}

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
			throw new RegraJogoException(RegraJogoException.OURO_INSUFICIENTE,
					"Perdão exige 5 ouros");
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
		turnoAtual = null;
		versao++;
		boolean reposicaoHook = ganchos.verificarTrilhaMercadores(this, numero);
		boolean reposicao = reposicaoHook || (tabuleiro != null && tabuleiro.reporMercadores());
		nova.registrarEtapa(Rodada.Etapa.VERIFICAR_TRILHA_MERCADORES,
				reposicao ? (reposicaoHook ? "reposicao_solicitada" : "reposicao_realizada") : "");
		selecaoEventoPendente = List.of();
		eventosDaRodada.clear();
		if (modoTeste) {
			List<Carta> disponiveis = preparacao.cartasEventoDisponiveis();
			if (disponiveis.isEmpty()) {
				nova.registrarEtapa(Rodada.Etapa.COMPRAR_EVENTO, "sem_carta");
				finalizarPorEncerramentoImediato(MOTIVO_SEM_EVENTO);
				return;
			}
			selecaoEventoPendente = disponiveis;
			return;
		}
		Optional<Carta> evento = preparacao.comprarCarta(TipoCarta.EVENTO);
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
		eventosDaRodada.clear();
		com.dsg.nexusmod.mermar.dominio.Evento eventoRodada = new com.dsg.nexusmod.mermar.dominio.Evento(
				cartaEvento);
		List<String> ativacoes = new ArrayList<>();
		processarAtivacoesDoEvento(eventoRodada, 0, ativacoes, () -> {
			ganchos.ativarNpcs(this, nova.numero(), cartaEvento);
			nova.registrarEtapa(Rodada.Etapa.ATIVAR_NPCS, String.join(",", ativacoes));
			resolverEventoDaRodada(eventoRodada, ativacoes);
			Optional<JanelaSuspensao> suspensao = ganchos.resolverEvento(this, nova.numero(), cartaEvento);
			if (suspensao.isPresent()) {
				abrirJanelaSuspensao(suspensao.get(), () -> concluirRodadaEIniciarTurnos(nova, cartaEvento));
				return;
			}
			concluirRodadaEIniciarTurnos(nova, cartaEvento);
		});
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
		posicoesNavios.put(jogadorId, nova);
		if (nova.emPorto()) {
			revelarModificacaoDoPorto(nova.portoId());
		}
		String detalhe = nova.emPorto()
				? "Posição pública: zona " + nova.zonaId() + ", porto " + nova.portoId()
				: "Posição pública: zona " + nova.zonaId() + ", no mar";
		eventos.add(new Evento(0, jogadorId, "MOVER", detalhe));
		versao++;
	}

	public synchronized void registrarEventoPublico(String jogadorId, String acao, String detalhePublico) {
		validarJogador(jogadorId);
		if (acao == null || acao.isBlank()) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Ação do evento público é obrigatória");
		}
		eventos.add(new Evento(0, jogadorId, acao.trim(), detalhePublico));
		versao++;
	}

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
		ouroEnterrado.merge(jogadorId, quantidade, Integer::sum);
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
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
			throw new RegraJogoException(RegraJogoException.OURO_INSUFICIENTE,
					"Ouro a bordo insuficiente para enterrar: pedido " + quantidade + ", disponível " + aBordo);
		}
		int total = ouroEnterrado.getOrDefault(jogadorId, 0) + quantidade;
		ouroEnterrado.put(jogadorId, total);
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

	public synchronized int enterrarOuroNoPorto(String jogadorId, int quantidade) {
		return enterrarOuro(jogadorId, quantidade);
	}

	public synchronized boolean podeUsarOuroEnterrado(String jogadorId) {
		validarJogador(jogadorId);
		return podeUsarOuroEnterradoNoPorto(jogadorId);
	}

	private boolean podeUsarOuroEnterradoNoPorto(String jogadorId) {
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
		PosicaoNavio posicao = posicoesNavios.get(jogadorId);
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
			throw new RegraJogoException(RegraJogoException.OURO_INSUFICIENTE,
					"Ouro insuficiente: custo " + custo + ", disponível " + (aBordo + enterrado));
		}
		OuroEnterrado.Gasto gasto = OuroEnterrado.gastar(aBordo, enterrado, custo, true, preferirEnterrado);
		definirOuro(jogadorId, gasto.ouroABordoRestante());
		if (gasto.usouOuroEnterrado()) {
			ouroEnterrado.put(jogadorId, gasto.ouroEnterradoRestante());
		}
		versao++;
		return gasto;
	}

	public synchronized OuroEnterrado.Gasto gastarOuroNoPortoOrigem(String jogadorId, int custo) {
		return gastarOuroNoPortoOrigem(jogadorId, custo, false);
	}

	public synchronized OuroEnterrado.Gasto gastarOuro(String jogadorId, int custo, boolean preferirEnterrado) {
		return gastarOuroNoPortoOrigem(jogadorId, custo, preferirEnterrado);
	}

	public synchronized void revelarDemanda(String portoId) {
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui tabuleiro");
		}
		tabuleiro.revelarDemanda(portoId);
		versao++;
	}

	public synchronized void revelarModificacao(String portoId) {
		if (tabuleiro == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui tabuleiro");
		}
		tabuleiro.revelarModificacao(portoId);
		versao++;
	}

	public synchronized void encerrar() {
		if (!encerrada) {
			encerrada = true;
			versao++;
		}
	}

	public String id() {
		return id;
	}

	public synchronized List<String> jogadores() {
		return jogadores;
	}

	public synchronized long versao() {
		return versao;
	}

	public synchronized long ultimaSequencia(String jogadorId) {
		return diarioComandos.ultimaSequencia(jogadorId);
	}

	public synchronized List<Evento> eventos() {
		return List.copyOf(eventos);
	}

	public synchronized int totalEventos() {
		return eventos.size();
	}

	public synchronized Optional<ResumoInicioTurno> resumoInicioTurno(String jogadorId) {
		return Optional.ofNullable(resumoTurnoPorJogador.get(jogadorId));
	}

	public synchronized int marcoEventos(String jogadorId) {
		return marcoEventosPorJogador.getOrDefault(jogadorId, 0);
	}

	public synchronized DecisaoPendente decisaoPendente() {
		return decisaoPendente;
	}

	public Preparacao preparacao() {
		return preparacao;
	}

	public synchronized ObjetoJson estadoPrivado(String jogadorId) {
		ObjetoJson privado = estadosPrivados.get(jogadorId);
		return privado == null ? null : privado.copia();
	}

	public synchronized Tabuleiro tabuleiro() {
		return tabuleiro;
	}

	public synchronized PosicaoNavio posicaoNavio(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarAndamentoComPreparacao();
		return posicoesNavios.get(jogadorId);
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

	public synchronized boolean podeDeclararVitoria(String jogadorId) {
		validarJogador(jogadorId);
		if (encerrada || resultado != null) {
			return false;
		}
		boolean jaDeclarou = declaracoesVitoria.stream()
				.anyMatch(declaracao -> declaracao.jogadorId().equals(jogadorId));
		return !jaDeclarou && DeclaracaoVitoria.elegivel(gloriaPublica(jogadorId),
				ouroEnterrado.getOrDefault(jogadorId, 0), metaVitoria);
	}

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

	public synchronized List<DeclaracaoRegistrada> declaracoesVitoria() {
		return List.copyOf(declaracoesVitoria);
	}

	public synchronized Optional<DeclaracaoRegistrada> ultimaDeclaracaoVitoria() {
		return declaracoesVitoria.isEmpty() ? Optional.empty()
				: Optional.of(declaracoesVitoria.get(declaracoesVitoria.size() - 1));
	}

	public synchronized boolean declaracaoVitoriaPendente() {
		return !encerrada && !declaracoesVitoria.isEmpty();
	}

	public synchronized ResultadoPartida resultado() {
		return resultado;
	}

	public synchronized Optional<ResultadoPartida> resultadoFinal() {
		return Optional.ofNullable(resultado);
	}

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

	public synchronized int rodada() {
		sincronizarAndamentoComPreparacao();
		return rodadaAtual == null ? 0 : rodadaAtual.numero();
	}

	public synchronized String jogadorAtivo() {
		sincronizarAndamentoComPreparacao();
		return turnoAtual == null ? "" : turnoAtual.jogadorId();
	}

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
		int premio = switch (tipoNpc) {
			case ESCUNA -> VALOR_PREMIO_NPC_ESCUNA;
			case FRAGATA -> VALOR_PREMIO_NPC_FRAGATA;
			default -> 0;
		};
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
		if (missao == null || !EfeitoCarta.MERCADORES_FRANCESES_DEVEM_MORRER
				.equals(missao.detalhes().efeito().codigo())) {
			return;
		}
		int bonus = missao.parametroInteiro("bonus-por-evento", 5);
		int eventos = incrementarContadorMissao(jogadorId, missao.id());
		if (bonus > 0) {
			definirOuro(jogadorId, ouroDe(jogadorId) + bonus);
		}
		registrarMensagemPrivada(jogadorId,
				"Missão " + missao.id() + ": bônus de " + bonus + " ouros por " + motivo + " ("
						+ eventos + " evento(s)); glória de saque não é afetada");
		int necessarios = missao.parametroInteiro("eventos-necessarios", 3);
		if (eventos >= necessarios) {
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

	public synchronized void definirGuerra(Nacao primeira, Nacao segunda) {
		if (primeira == null || segunda == null || primeira == Nacao.DESCONHECIDA
				|| segunda == Nacao.DESCONHECIDA || primeira == segunda) {
			throw new IllegalArgumentException("Guerra exige duas nações conhecidas e distintas");
		}
		guerras.computeIfAbsent(primeira, chave -> new LinkedHashSet<>()).add(segunda);
		guerras.computeIfAbsent(segunda, chave -> new LinkedHashSet<>()).add(primeira);
		atualizarEmbarcacoesNavaisPorGuerra();
		registrarEventoPublico(jogadores.get(0), "GUERRA",
				"Guerra entre " + primeira.name() + " e " + segunda.name());
		versao++;
	}

	public synchronized void encerrarGuerra(Nacao primeira, Nacao segunda) {
		if (primeira == null || segunda == null) {
			return;
		}
		Set<Nacao> contraPrimeira = guerras.get(primeira);
		if (contraPrimeira != null) {
			contraPrimeira.remove(segunda);
		}
		Set<Nacao> contraSegunda = guerras.get(segunda);
		if (contraSegunda != null) {
			contraSegunda.remove(primeira);
		}
		atualizarEmbarcacoesNavaisPorGuerra();
		versao++;
	}

	public synchronized boolean emGuerra(Nacao primeira, Nacao segunda) {
		if (primeira == null || segunda == null) {
			return false;
		}
		Set<Nacao> contra = guerras.get(primeira);
		return contra != null && contra.contains(segunda);
	}

	public synchronized boolean nacaoEmGuerra(Nacao nacao) {
		if (nacao == null || nacao == Nacao.DESCONHECIDA) {
			return false;
		}
		Set<Nacao> contra = guerras.get(nacao);
		return contra != null && !contra.isEmpty();
	}

	private void atualizarEmbarcacoesNavaisPorGuerra() {
		for (Npc npc : npcsAtivos.values()) {
			atualizarEmbarcacaoNpcNaval(npc);
		}
		for (Deque<Npc> pilha : pilhasNpc.values()) {
			for (Npc npc : pilha) {
				atualizarEmbarcacaoNpcNaval(npc);
			}
		}
	}

	private void atualizarEmbarcacaoNpcNaval(Npc npc) {
		if (npc == null || npc.categoria() != CategoriaNpc.NAVAL) {
			return;
		}
		npc.definirEmbarcacao(nacaoEmGuerra(npc.nacao()) ? TipoNavio.MAN_O_WAR : TipoNavio.FRAGATA);
	}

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

	public synchronized int ouro(String jogadorId) {
		validarJogador(jogadorId);
		return ouroDe(jogadorId);
	}

	public synchronized List<Carga> carga(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(cargaDe(jogadorId));
	}

	public synchronized int capacidadeCarga(String jogadorId) {
		validarJogador(jogadorId);
		return capacidadeDeCarga(jogadorId);
	}

	public synchronized List<TipoModificacao> modificacoes(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(modificacoesDe(jogadorId));
	}

	public synchronized List<String> armasEspeciais(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(armasDe(jogadorId));
	}

	public synchronized int tripulacaoAtual(String jogadorId) {
		validarJogador(jogadorId);
		return tripulacaoAtualDe(jogadorId);
	}

	public synchronized int gloriaPublica(String jogadorId) {
		validarJogador(jogadorId);
		return tabuleiro == null ? 0 : tabuleiro.gloriaPorJogador().getOrDefault(jogadorId, 0);
	}

	public synchronized List<Missao> missoes() {
		sincronizarMissoes();
		return List.copyOf(missoes);
	}

	public synchronized Optional<Missao> missaoDoJogador(String jogadorId) {
		validarJogador(jogadorId);
		sincronizarMissoes();
		return Optional.ofNullable(missaoAtivaDoJogador(jogadorId));
	}

	public synchronized Optional<Rumor> rumorDe(String jogadorId) {
		validarJogador(jogadorId);
		return Optional.ofNullable(rumorSecretoPrincipal(jogadorId));
	}

	public synchronized List<Rumor> rumoresSecretosDe(String jogadorId) {
		validarJogador(jogadorId);
		return rumoresSecretos(jogadorId);
	}

	public synchronized List<Carta> cartasGloriaDescartadasParaRecolher(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(cartasGloriaParaRecolherPorJogador.getOrDefault(jogadorId, List.of()));
	}

	public synchronized List<Rumor> rumoresVisiveisDe(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(rumoresVisiveisPorJogador.getOrDefault(jogadorId, List.of()));
	}

	public synchronized List<Especialista> especialistasDe(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(especialistasPorJogador.getOrDefault(jogadorId, List.of()));
	}

	public synchronized List<RegistroGloria> registrosGloria() {
		return List.copyOf(registrosGloria);
	}

	public synchronized List<RegistroGloria> registrosGloriaDe(String jogadorId) {
		validarJogador(jogadorId);
		return registrosGloria.stream().filter(registro -> registro.jogadorId().equals(jogadorId)).toList();
	}

	public synchronized void definirContextoUso(ContextoUso contexto) {
		this.contextoUso = Objects.requireNonNull(contexto, "contexto de uso é obrigatório");
		versao++;
	}

	public synchronized ContextoUso contextoUso() {
		return contextoUso;
	}

	public synchronized int dano(String jogadorId, LocalImpacto local) {
		validarJogador(jogadorId);
		return danoDe(jogadorId, Objects.requireNonNull(local, "local é obrigatório"));
	}

	public synchronized AcaoPorto acaoPortoAtual() {
		return acaoPortoAtual;
	}

	private void validarJogador(String jogadorId) {
		if (jogadorId == null || !jogadores.contains(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
					"Jogador não pertence à partida: " + jogadorId);
		}
	}

	/**
	 * Consome a sequência de um comando recusado por regra de negócio, para
	 * que o cliente continue na sequência seguinte sem repetir a tentativa.
	 */
	private RegraJogoException registrarRejeicao(String jogadorId, long sequencia, String codigo, String mensagem) {
		ObjetoJson rejeicao = ObjetoJson.builder()
				.put("rejeitado", true)
				.put("codigo", codigo)
				.put("mensagem", mensagem)
				.build();
		diarioComandos.registrarRejeicao(jogadorId, sequencia, rejeicao);
		return new RegraJogoException(codigo, mensagem);
	}
}
