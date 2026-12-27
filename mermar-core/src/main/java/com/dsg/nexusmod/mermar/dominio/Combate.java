package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Estado autoritativo de um combate naval (seção 13.1): declarações em ordem
 * (agressor primeiro), testes de navegação, comparação de sucessos/desempate e
 * cálculo dos impactos devidos. A aplicação dos impactos e os efeitos de estado
 * ficam a cargo da {@link Partida}.
 */
public final class Combate {

	public static final String CONTEXTO_NAVEGACAO = "COMBATE_NAVAL";
	public static final String CONTEXTO_TRIPULACAO = "COMBATE_TRIPULACAO";
	public static final int DIFERENCA_MANOBRABILIDADE_BONUS = 2;

	/** Ações possíveis em uma rodada de combate naval. */
	public enum Acao {
		/** Disparar canhões contra o oponente. */
		ATIRAR,
		/** Tentar abordar o oponente (combate de tripulação). */
		ABORDAR,
		/** Tentar fugir do combate. */
		FUGIR;

		/** Interpreta texto em {@link Acao} (case-insensitive); vazio quando ausente ou inválido. */
		public static Optional<Acao> interpretar(String valor) {
			if (valor == null || valor.isBlank()) {
				return Optional.empty();
			}
			try {
				return Optional.of(Acao.valueOf(valor.trim().toUpperCase(Locale.ROOT)));
			} catch (IllegalArgumentException e) {
				return Optional.empty();
			}
		}
	}

	/** Natureza do combatente no combate naval. */
	public enum TipoParticipante {
		JOGADOR, NPC, ADVERSARIO
	}

	/** Desfecho final do combate naval. */
	public enum Desfecho {
		/** Combate ainda em andamento. */
		EM_ANDAMENTO,
		/** Vitória naval (oponente destruído/neutralizado). */
		VITORIA_NAVAL,
		/** Vitória do abordador que iniciou o combate de tripulação. */
		ABORDAGEM,
		/** Vitória no combate de tripulação após a abordagem. */
		VITORIA_TRIPULACAO,
		/** Fuga bem-sucedida de um dos lados. */
		FUGA,
		/** Ambos declararam fuga na mesma rodada. */
		FUGA_DUPLA,
		/** Empate sem vencedor. */
		EMPATE,
		/** Sem vencedor definido. */
		SEM_VENCEDOR,
		/** Navio afundado. */
		AFUNDADO
	}

	/**
	 * Instantâneo dos valores necessários para o teste de navegação de um
	 * participante. Modificadores externos (cartas, especialistas e ganchos)
	 * podem ser somados antes da rolagem.
	 */
	public record CombatenteNaval(String id, int navegacao, int manobrabilidade, int canhoes, int tripulacao,
			boolean mastrosDestruidos, List<TestePericia.Modificador> modificadores) {

		public CombatenteNaval {
			if (id == null || id.isBlank()) {
				throw new IllegalArgumentException("id do combatente é obrigatório");
			}
			if (navegacao < 0 || navegacao > Pericias.VALOR_MAXIMO) {
				throw new IllegalArgumentException("Navegação inválida: " + navegacao);
			}
			if (manobrabilidade < 0 || canhoes < 0 || tripulacao < 0) {
				throw new IllegalArgumentException("Atributos do combatente não podem ser negativos");
			}
			modificadores = modificadores == null ? List.of() : List.copyOf(modificadores);
		}

		/** Construtor de conveniência sem modificadores externos. */
		public CombatenteNaval(String id, int navegacao, int manobrabilidade, int canhoes, int tripulacao,
				boolean mastrosDestruidos) {
			this(id, navegacao, manobrabilidade, canhoes, tripulacao, mastrosDestruidos, List.of());
		}
	}

	/**
	 * Resultado da comparação dos testes de navegação: vencedor/perdedor (nulos
	 * quando sem vencedor), flag de empate e sucessos de ambos.
	 */
	public record DesfechoDisputa(String vencedorId, String perdedorId, boolean semVencedor, int sucessosVencedor,
			int sucessosPerdedor) {

		/** Indica se a disputa teve vencedor. */
		public boolean houveVencedor() {
			return vencedorId != null;
		}

		/** Serializa o desfecho da disputa em JSON. */
		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("semVencedor", semVencedor)
					.put("sucessosVencedor", BigDecimal.valueOf(sucessosVencedor))
					.put("sucessosPerdedor", BigDecimal.valueOf(sucessosPerdedor));
			if (vencedorId != null) {
				builder.put("vencedor", vencedorId);
			}
			if (perdedorId != null) {
				builder.put("perdedor", perdedorId);
			}
			return builder.build();
		}
	}

	public record ResultadoRodadaNaval(int rodada, Acao acaoAgressor, Acao acaoDefensor, TestePericia testeAgressor,
			TestePericia testeDefensor, DesfechoDisputa disputa, int impactosAgressor, int impactosDefensor,
			boolean abordagem, boolean fugaDupla, boolean fugaBemSucedida, boolean fugaBloqueada,
			int ajusteSucessosAgressor, int ajusteSucessosDefensor) {

		/** Construtor sem ajuste de sucessos (cartas de disputa). */
		public ResultadoRodadaNaval(int rodada, Acao acaoAgressor, Acao acaoDefensor,
				TestePericia testeAgressor, TestePericia testeDefensor, DesfechoDisputa disputa,
				int impactosAgressor, int impactosDefensor, boolean abordagem, boolean fugaDupla,
				boolean fugaBemSucedida, boolean fugaBloqueada) {
			this(rodada, acaoAgressor, acaoDefensor, testeAgressor, testeDefensor, disputa, impactosAgressor,
					impactosDefensor, abordagem, fugaDupla, fugaBemSucedida, fugaBloqueada, 0, 0);
		}

		/** Indica se o vencedor da disputa escolheu abordar. */
		public boolean vencedorEscolheuAbordar() {
			return abordagem;
		}

		/** Serializa o resultado da rodada naval (ações, testes, impactos e bandeiras). */
		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("rodada", BigDecimal.valueOf(rodada))
					.put("acaoAgressor", acaoAgressor == null ? "" : acaoAgressor.name())
					.put("acaoDefensor", acaoDefensor == null ? "" : acaoDefensor.name())
					.put("impactosAgressor", BigDecimal.valueOf(impactosAgressor))
					.put("impactosDefensor", BigDecimal.valueOf(impactosDefensor))
					.put("abordagem", abordagem)
					.put("fugaDupla", fugaDupla)
					.put("fugaBemSucedida", fugaBemSucedida)
					.put("fugaBloqueada", fugaBloqueada)
					.put("disputa", disputa == null ? ObjetoJson.empty() : disputa.paraJson());
			if (testeAgressor != null) {
				builder.put("testeAgressor", testePericiaJsonAjustado(testeAgressor, ajusteSucessosAgressor));
			}
			if (testeDefensor != null) {
				builder.put("testeDefensor", testePericiaJsonAjustado(testeDefensor, ajusteSucessosDefensor));
			}
			if (ajusteSucessosAgressor != 0 || ajusteSucessosDefensor != 0) {
				builder.put("ajusteSucessosAgressor", BigDecimal.valueOf(ajusteSucessosAgressor));
				builder.put("ajusteSucessosDefensor", BigDecimal.valueOf(ajusteSucessosDefensor));
			}
			return builder.build();
		}
	}

	private final String agressorId;
	private final String defensorId;
	private final TipoParticipante tipoAgressor;
	private final TipoParticipante tipoDefensor;
	private int rodada = 1;
	private final Map<String, Acao> declaracoes = new LinkedHashMap<>();
	private TestePericia testeAgressor;
	private TestePericia testeDefensor;
	private int ajusteSucessosAgressor;
	private int ajusteSucessosDefensor;
	private DesfechoDisputa ultimaDisputa;
	private ResultadoRodadaNaval ultimaRodada;
	private final List<ResultadoRodadaNaval> rodadas = new ArrayList<>();
	private boolean encerrado;
	private Desfecho desfecho = Desfecho.EM_ANDAMENTO;
	private String vencedorId;
	private String perdedorId;
	private String fugitivoId;
	private String motivoEncerramento = "";

	/** Combate entre dois jogadores. */
	public Combate(String agressorId, String defensorId) {
		this(agressorId, TipoParticipante.JOGADOR, defensorId, TipoParticipante.JOGADOR);
	}

	/**
	 * Cria o combate naval entre agressor e defensor (ids distintos e não vazios).
	 */
	public Combate(String agressorId, TipoParticipante tipoAgressor, String defensorId,
			TipoParticipante tipoDefensor) {
		if (agressorId == null || agressorId.isBlank()) {
			throw new IllegalArgumentException("agressor é obrigatório");
		}
		if (defensorId == null || defensorId.isBlank()) {
			throw new IllegalArgumentException("defensor é obrigatório");
		}
		if (agressorId.trim().equals(defensorId.trim())) {
			throw new IllegalArgumentException("combatentes devem ser distintos");
		}
		this.agressorId = agressorId.trim();
		this.defensorId = defensorId.trim();
		this.tipoAgressor = Objects.requireNonNull(tipoAgressor, "tipo do agressor é obrigatório");
		this.tipoDefensor = Objects.requireNonNull(tipoDefensor, "tipo do defensor é obrigatório");
	}

	public String agressorId() {
		return agressorId;
	}

	public String defensorId() {
		return defensorId;
	}

	public TipoParticipante tipoDo(String participanteId) {
		if (agressorId.equals(participanteId)) {
			return tipoAgressor;
		}
		if (defensorId.equals(participanteId)) {
			return tipoDefensor;
		}
		return null;
	}

	public boolean participa(String participanteId) {
		return agressorId.equals(participanteId) || defensorId.equals(participanteId);
	}

	public String oponenteDe(String participanteId) {
		if (agressorId.equals(participanteId)) {
			return defensorId;
		}
		if (defensorId.equals(participanteId)) {
			return agressorId;
		}
		throw new IllegalArgumentException("Participante não pertence ao combate: " + participanteId);
	}

	public int rodada() {
		return rodada;
	}

	public boolean encerrado() {
		return encerrado;
	}

	public Desfecho desfecho() {
		return desfecho;
	}

	public String vencedorId() {
		return vencedorId;
	}

	public String perdedorId() {
		return perdedorId;
	}

	public String fugitivoId() {
		return fugitivoId;
	}

	public String motivoEncerramento() {
		return motivoEncerramento;
	}

	public Map<String, Acao> declaracoes() {
		return Map.copyOf(declaracoes);
	}

	public Acao acaoDe(String participanteId) {
		return declaracoes.get(participanteId);
	}

	public TestePericia testeAgressor() {
		return testeAgressor;
	}

	public TestePericia testeDefensor() {
		return testeDefensor;
	}

	public ResultadoRodadaNaval ultimaRodada() {
		return ultimaRodada;
	}

	public List<ResultadoRodadaNaval> rodadas() {
		return List.copyOf(rodadas);
	}

	public DesfechoDisputa ultimaDisputa() {
		return ultimaDisputa;
	}

	/** O agressor declara primeiro; em seguida o defensor. */
	public String proximoDeclarante() {
		if (encerrado) {
			return null;
		}
		if (!declaracoes.containsKey(agressorId)) {
			return agressorId;
		}
		if (!declaracoes.containsKey(defensorId)) {
			return defensorId;
		}
		return null;
	}

	/** Versão de {@link #acaoPermitida(int, Acao, boolean, boolean, boolean, int)} sem limite de canhões. */
	public static boolean acaoPermitida(int rodada, Acao acao, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir) {
		return acaoPermitida(rodada, acao, mastrosDestruidos, tripulacaoZero, podeFugir, Integer.MAX_VALUE);
	}

	/**
	 * Regras de ação legal por rodada: atirar é permitido na 1ª rodada ou com
	 * canhões; abordar/fugir só a partir da 2ª rodada, exigem mastros intactos;
	 * abordar exige tripulação não zerada; fugir exige {@code podeFugir}.
	 */
	public static boolean acaoPermitida(int rodada, Acao acao, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir, int canhoesAtuais) {
		if (acao == null) {
			return false;
		}
		if (acao == Acao.ATIRAR) {
			// Na 1ª rodada há sempre tiro disponível; depois disso exige canhões.
			return rodada <= 1 || canhoesAtuais > 0;
		}
		if (rodada <= 1) {
			return false;
		}
		if (mastrosDestruidos) {
			return false;
		}
		if (acao == Acao.ABORDAR) {
			return !tripulacaoZero;
		}
		return podeFugir;
	}

	public static List<Acao> acoesLegais(int rodada, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir) {
		return acoesLegais(rodada, mastrosDestruidos, tripulacaoZero, podeFugir, Integer.MAX_VALUE);
	}

	/** Lista em ordem de enum as ações legais na rodada segundo as regras vigentes. */
	public static List<Acao> acoesLegais(int rodada, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir, int canhoesAtuais) {
		List<Acao> acoes = new ArrayList<>();
		for (Acao acao : Acao.values()) {
			if (acaoPermitida(rodada, acao, mastrosDestruidos, tripulacaoZero, podeFugir, canhoesAtuais)) {
				acoes.add(acao);
			}
		}
		return List.copyOf(acoes);
	}

	public List<Acao> acoesLegaisPara(String participanteId, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir) {
		return acoesLegaisPara(participanteId, mastrosDestruidos, tripulacaoZero, podeFugir, Integer.MAX_VALUE);
	}

	/** Ações legais para o participante na rodada atual (valida participação no combate). */
	public List<Acao> acoesLegaisPara(String participanteId, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir, int canhoesAtuais) {
		if (!participa(participanteId)) {
			throw new IllegalArgumentException("Participante não pertence ao combate: " + participanteId);
		}
		return acoesLegais(rodada, mastrosDestruidos, tripulacaoZero, podeFugir, canhoesAtuais);
	}

	/** Declaração sem limite de canhões. */
	public void declarar(String participanteId, Acao acao, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir) {
		declarar(participanteId, acao, mastrosDestruidos, tripulacaoZero, podeFugir, Integer.MAX_VALUE);
	}

	/**
	 * Registra a declaração do participante na rodada, validando ordem (agressor
	 * primeiro) e legalidade da ação.
	 *
	 * @throws RegraJogoException quando o combate acabou, o participante não
	 *         pertence, chega fora de ordem ou a ação é ilegal
	 */
	public void declarar(String participanteId, Acao acao, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir, int canhoesAtuais) {
		if (encerrado) {
			throw new RegraJogoException(RegraJogoException.EVENTO_INVALIDO, "Combate já encerrado");
		}
		if (!participa(participanteId)) {
			throw new RegraJogoException(RegraJogoException.ALVO_INVALIDO,
					"Participante não pertence ao combate: " + participanteId);
		}
		String esperado = proximoDeclarante();
		if (!participanteId.equals(esperado)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Ação fora de ordem: aguardando declaração de " + esperado);
		}
		if (!acaoPermitida(rodada, acao, mastrosDestruidos, tripulacaoZero, podeFugir, canhoesAtuais)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Ação ilegal na rodada " + rodada + ": " + acao);
		}
		declaracoes.put(participanteId, acao);
	}

	/** Declaração com os padrões permissivos (mastros intactos, tripulação > 0, pode fugir). */
	public void declarar(String participanteId, Acao acao) {
		declarar(participanteId, acao, false, false, true);
	}

	/** Armazena os testes de navegação da rodada corrente. */
	public void registrarTestes(TestePericia agressor, TestePericia defensor) {
		if (this.testeAgressor != agressor || this.testeDefensor != defensor) {
			ajusteSucessosAgressor = 0;
			ajusteSucessosDefensor = 0;
		}
		this.testeAgressor = agressor;
		this.testeDefensor = defensor;
	}

	/**
	 * Ajusta os sucessos do teste de Navegação de um participante na disputa
	 * corrente (ex.: Rajada de vento adiciona 1 sucesso próprio ou remove 1 do
	 * oponente). O total nunca fica negativo.
	 *
	 * @param participanteId participante do combate
	 * @param delta          ajuste aplicado aos sucessos (+1 ou -1)
	 */
	public void ajustarSucessos(String participanteId, int delta) {
		if (delta == 0) {
			return;
		}
		if (agressorId.equals(participanteId)) {
			int base = testeAgressor == null ? 0 : testeAgressor.sucessos();
			ajusteSucessosAgressor = Math.max(-base, ajusteSucessosAgressor + delta);
			return;
		}
		if (defensorId.equals(participanteId)) {
			int base = testeDefensor == null ? 0 : testeDefensor.sucessos();
			ajusteSucessosDefensor = Math.max(-base, ajusteSucessosDefensor + delta);
			return;
		}
		throw new IllegalArgumentException("Participante não pertence ao combate: " + participanteId);
	}

	/**
	 * Sucessos do teste de Navegação do participante já considerando os ajustes
	 * de cartas da rodada corrente.
	 *
	 * @param participanteId participante do combate
	 * @return sucessos ajustados (nunca negativos)
	 */
	public int sucessosAjustados(String participanteId) {
		if (agressorId.equals(participanteId)) {
			return Math.max(0, (testeAgressor == null ? 0 : testeAgressor.sucessos()) + ajusteSucessosAgressor);
		}
		if (defensorId.equals(participanteId)) {
			return Math.max(0, (testeDefensor == null ? 0 : testeDefensor.sucessos()) + ajusteSucessosDefensor);
		}
		throw new IllegalArgumentException("Participante não pertence ao combate: " + participanteId);
	}

	private static ObjetoJson testePericiaJsonAjustado(TestePericia teste, int ajusteSucessos) {
		if (teste == null) {
			return ObjetoJson.empty();
		}
		if (ajusteSucessos == 0) {
			return teste.paraJson();
		}
		ObjetoJson base = teste.paraJson();
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (String chave : base.keys()) {
			builder.put(chave, base.get(chave));
		}
		int sucessos = Math.max(0, teste.sucessos() + ajusteSucessos);
		builder.put("sucessos", BigDecimal.valueOf(sucessos))
				.put("sucesso", sucessos > 0)
				.put("ajusteSucessos", BigDecimal.valueOf(ajusteSucessos));
		return builder.build();
	}

	/** Registra o resultado resolvido da rodada (última rodada, disputa e histórico). */
	public void registrarResultadoRodada(ResultadoRodadaNaval resultado) {
		Objects.requireNonNull(resultado, "resultado da rodada é obrigatório");
		ultimaRodada = resultado;
		ultimaDisputa = resultado.disputa();
		rodadas.add(resultado);
	}

	/** Avança a rodada e limpa declarações/testes da rodada anterior (no-op se encerrado). */
	public void proximaRodada() {
		if (encerrado) {
			return;
		}
		rodada++;
		declaracoes.clear();
		testeAgressor = null;
		testeDefensor = null;
		ajusteSucessosAgressor = 0;
		ajusteSucessosDefensor = 0;
		ultimaDisputa = null;
	}

	/** Encerra o combate com o desfecho e o motivo informados. */
	public void encerrar(Desfecho desfecho, String vencedorId, String perdedorId, String motivo) {
		Objects.requireNonNull(desfecho, "desfecho é obrigatório");
		this.encerrado = true;
		this.desfecho = desfecho;
		this.vencedorId = vencedorId;
		this.perdedorId = perdedorId;
		this.motivoEncerramento = motivo == null ? "" : motivo.trim();
	}

	/** Encerra o combate registrando fuga bem-sucedida do fugitivo informado. */
	public void encerrarComFuga(String fugitivoId, String motivo) {
		this.fugitivoId = fugitivoId;
		encerrar(Desfecho.FUGA, null, null, motivo);
	}

	/**
	 * Bônus de 1 dado quando a manobrabilidade própria supera a do oponente em
	 * pelo menos {@link #DIFERENCA_MANOBRABILIDADE_BONUS} (2).
	 */
	public static int bonusManobrabilidade(int manobrabilidadePropria, int manobrabilidadeOponente) {
		return manobrabilidadePropria - manobrabilidadeOponente >= DIFERENCA_MANOBRABILIDADE_BONUS ? 1 : 0;
	}

	/**
	 * Executa o teste de navegação do participante: mastros destruídos reduzem a
	 * rolagem a 1 dado; caso contrário aplica o bônus de manobrabilidade e os
	 * modificadores externos.
	 */
	public static TestePericia executarTesteNavegacao(String idTeste, CombatenteNaval participante,
			CombatenteNaval oponente, Dado dado, String contexto) {
		Objects.requireNonNull(participante, "participante é obrigatório");
		Objects.requireNonNull(oponente, "oponente é obrigatório");
		List<TestePericia.Modificador> modificadores = new ArrayList<>();
		if (participante.mastrosDestruidos()) {
			// Ajusta o valor da navegação para que o total de dados seja exatamente 1.
			int ajuste = 1 - participante.navegacao();
			if (ajuste != 0) {
				modificadores.add(new TestePericia.Modificador("Mastros destruídos: apenas 1 dado", ajuste));
			}
		} else {
			int bonus = bonusManobrabilidade(participante.manobrabilidade(), oponente.manobrabilidade());
			if (bonus > 0) {
				modificadores.add(new TestePericia.Modificador("Manobrabilidade superior (+2)", bonus));
			}
			modificadores.addAll(participante.modificadores());
		}
		return TestePericia.executar(idTeste, participante.id(), Pericia.NAVEGACAO, participante.navegacao(),
				modificadores, TestePericia.Criterio.QUANTIDADE_SUCESSOS,
				contexto == null ? CONTEXTO_NAVEGACAO : contexto, dado);
	}

	/**
	 * Compara os testes de navegação: mais sucessos vence; com sucessos iguais
	 * e positivos, desempata pela soma das faces numéricas. Sem sucessos ou
	 * empate persistente, ninguém vence a disputa.
	 */
	public static DesfechoDisputa compararTestes(TestePericia agressor, TestePericia defensor,
			String agressorId, String defensorId) {
		return compararTestes(agressor, defensor, agressorId, defensorId, 0, 0);
	}

	/**
	 * Compara os testes de navegação com ajustes de sucessos opcionais (ex.:
	 * Rajada de vento). O desempate pela soma das faces numéricas permanece o das
	 * rolagens originais.
	 */
	public static DesfechoDisputa compararTestes(TestePericia agressor, TestePericia defensor,
			String agressorId, String defensorId, int ajusteSucessosAgressor, int ajusteSucessosDefensor) {
		Objects.requireNonNull(agressor, "teste do agressor é obrigatório");
		Objects.requireNonNull(defensor, "teste do defensor é obrigatório");
		int sucessosAgressor = Math.max(0, agressor.sucessos() + ajusteSucessosAgressor);
		int sucessosDefensor = Math.max(0, defensor.sucessos() + ajusteSucessosDefensor);
		if (sucessosAgressor == 0 && sucessosDefensor == 0) {
			return new DesfechoDisputa(null, null, true, sucessosAgressor, sucessosDefensor);
		}
		if (sucessosAgressor > sucessosDefensor) {
			return new DesfechoDisputa(agressorId, defensorId, false, sucessosAgressor, sucessosDefensor);
		}
		if (sucessosDefensor > sucessosAgressor) {
			return new DesfechoDisputa(defensorId, agressorId, false, sucessosDefensor, sucessosAgressor);
		}
		int somaAgressor = agressor.somaNumerica();
		int somaDefensor = defensor.somaNumerica();
		if (somaAgressor > somaDefensor) {
			return new DesfechoDisputa(agressorId, defensorId, false, sucessosAgressor, sucessosDefensor);
		}
		if (somaDefensor > somaAgressor) {
			return new DesfechoDisputa(defensorId, agressorId, false, sucessosDefensor, sucessosAgressor);
		}
		return new DesfechoDisputa(null, null, true, sucessosAgressor, sucessosDefensor);
	}

	/**
	 * Impactos devidos por um tiro: 0 se a ação não foi atirar; o vencedor da
	 * disputa causa todos os canhões; o perdedor causa no máximo o número de
	 * sucessos, limitado pelos canhões.
	 */
	public static int impactosDeTiro(Acao acao, int canhoes, int sucessos, boolean venceu) {
		if (acao != Acao.ATIRAR) {
			return 0;
		}
		int canhoesValidos = Math.max(0, canhoes);
		if (venceu) {
			return canhoesValidos;
		}
		return Math.min(Math.max(0, sucessos), canhoesValidos);
	}

	/**
	 * Resolve a rodada naval completa: valida as ações, rola os testes de
	 * navegação e calcula impactos/abordagem/fuga.
	 *
	 * @throws RegraJogoException quando alguma das ações é ilegal
	 */
	public static ResultadoRodadaNaval resolverRodadaNaval(int rodada, CombatenteNaval agressor,
			CombatenteNaval defensor, Acao acaoAgressor, Acao acaoDefensor, Dado dado,
			String idTesteAgressor, String idTesteDefensor, String contexto) {
		Objects.requireNonNull(agressor, "agressor é obrigatório");
		Objects.requireNonNull(defensor, "defensor é obrigatório");
		if (!acaoPermitida(rodada, acaoAgressor, agressor.mastrosDestruidos(),
				agressor.tripulacao() <= 0, true, agressor.canhoes())) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Ação ilegal para o agressor: " + acaoAgressor);
		}
		if (!acaoPermitida(rodada, acaoDefensor, defensor.mastrosDestruidos(),
				defensor.tripulacao() <= 0, true, defensor.canhoes())) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Ação ilegal para o defensor: " + acaoDefensor);
		}
		TestePericia testeAgressor = executarTesteNavegacao(idTesteAgressor, agressor, defensor, dado, contexto);
		TestePericia testeDefensor = executarTesteNavegacao(idTesteDefensor, defensor, agressor, dado, contexto);
		return resolverRodadaComTestes(rodada, agressor, defensor, acaoAgressor, acaoDefensor, testeAgressor,
				testeDefensor);
	}

	/**
	 * Resolve a rodada a partir de testes já obtidos: compara a disputa, calcula
	 * impactos de tiro e as bandeiras de abordagem/fuga (fuga é bem-sucedida
	 * quando o oponente obtém zero sucessos; bloqueada quando ele obtém sucessos).
	 */
	public static ResultadoRodadaNaval resolverRodadaComTestes(int rodada, CombatenteNaval agressor,
			CombatenteNaval defensor, Acao acaoAgressor, Acao acaoDefensor, TestePericia testeAgressor,
			TestePericia testeDefensor) {
		return resolverRodadaComTestes(rodada, agressor, defensor, acaoAgressor, acaoDefensor, testeAgressor,
				testeDefensor, 0, 0);
	}

	/**
	 * Resolve a rodada a partir de testes já obtidos, com ajustes opcionais de
	 * sucessos (ex.: Rajada de vento). Os ajustes afetam a disputa, os impactos de
	 * tiro e as bandeiras de fuga, sem alterar as faces roladas nem duplicar
	 * efeitos da rodada.
	 */
	public static ResultadoRodadaNaval resolverRodadaComTestes(int rodada, CombatenteNaval agressor,
			CombatenteNaval defensor, Acao acaoAgressor, Acao acaoDefensor, TestePericia testeAgressor,
			TestePericia testeDefensor, int ajusteSucessosAgressor, int ajusteSucessosDefensor) {
		DesfechoDisputa disputa = compararTestes(testeAgressor, testeDefensor, agressor.id(), defensor.id(),
				ajusteSucessosAgressor, ajusteSucessosDefensor);
		int sucessosAgressor = Math.max(0, testeAgressor.sucessos() + ajusteSucessosAgressor);
		int sucessosDefensor = Math.max(0, testeDefensor.sucessos() + ajusteSucessosDefensor);
		boolean agressorVenceu = agressor.id().equals(disputa.vencedorId());
		boolean defensorVenceu = defensor.id().equals(disputa.vencedorId());
		int impactosAgressor = impactosDeTiro(acaoAgressor, agressor.canhoes(), sucessosAgressor,
				agressorVenceu);
		int impactosDefensor = impactosDeTiro(acaoDefensor, defensor.canhoes(), sucessosDefensor,
				defensorVenceu);
		Acao acaoVencedor = agressorVenceu ? acaoAgressor : defensorVenceu ? acaoDefensor : null;
		Integer sucessosOponente = null;
		if (agressorVenceu) {
			sucessosOponente = Integer.valueOf(sucessosDefensor);
		} else if (defensorVenceu) {
			sucessosOponente = Integer.valueOf(sucessosAgressor);
		}
		boolean fugaDupla = acaoAgressor == Acao.FUGIR && acaoDefensor == Acao.FUGIR;
		boolean abordagem = acaoVencedor == Acao.ABORDAR;
		boolean fugaBemSucedida = !fugaDupla && acaoVencedor == Acao.FUGIR
				&& sucessosOponente != null && sucessosOponente == 0;
		boolean fugaBloqueada = !fugaDupla && acaoVencedor == Acao.FUGIR
				&& sucessosOponente != null && sucessosOponente > 0;
		return new ResultadoRodadaNaval(rodada, acaoAgressor, acaoDefensor, testeAgressor, testeDefensor, disputa,
				impactosAgressor, impactosDefensor, abordagem, fugaDupla, fugaBemSucedida, fugaBloqueada,
				ajusteSucessosAgressor, ajusteSucessosDefensor);
	}

	/** Resolve a rodada corrente usando os estados atuais e ids/contexto padrão. */
	public ResultadoRodadaNaval resolverRodada(Dado dado, CombatenteNaval agressorEstado,
			CombatenteNaval defensorEstado) {
		String idA = "COMBATE-" + rodada + "-" + agressorId;
		String idD = "COMBATE-" + rodada + "-" + defensorId;
		return resolverRodada(dado, agressorEstado, defensorEstado, idA, idD, CONTEXTO_NAVEGACAO);
	}

	/** Resolve a rodada corrente, registrando testes e resultado no estado do combate. */
	public ResultadoRodadaNaval resolverRodada(Dado dado, CombatenteNaval agressorEstado,
			CombatenteNaval defensorEstado, String idTesteAgressor, String idTesteDefensor, String contexto) {
		ResultadoRodadaNaval resultado = resolverRodadaNaval(rodada, agressorEstado, defensorEstado,
				declaracoes.get(agressorId), declaracoes.get(defensorId), dado, idTesteAgressor,
				idTesteDefensor, contexto);
		registrarTestes(resultado.testeAgressor(), resultado.testeDefensor());
		registrarResultadoRodada(resultado);
		return resultado;
	}

	/**
	 * Resolve a rodada corrente com testes fornecidos (usa os armazenados quando
	 * {@code null}) e registra o resultado.
	 */
	public ResultadoRodadaNaval resolverRodadaComTestes(TestePericia agressor, TestePericia defensor,
			CombatenteNaval agressorEstado, CombatenteNaval defensorEstado) {
		TestePericia testeA = agressor == null ? testeAgressor : agressor;
		TestePericia testeD = defensor == null ? testeDefensor : defensor;
		int ajusteA = testeA == testeAgressor ? ajusteSucessosAgressor : 0;
		int ajusteD = testeD == testeDefensor ? ajusteSucessosDefensor : 0;
		ResultadoRodadaNaval resultado = resolverRodadaComTestes(rodada, agressorEstado, defensorEstado,
				declaracoes.get(agressorId), declaracoes.get(defensorId), testeA, testeD, ajusteA, ajusteD);
		registrarTestes(testeA, testeD);
		registrarResultadoRodada(resultado);
		return resultado;
	}

	/** Serializa o estado completo do combate naval e o histórico de rodadas. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("agressor", agressorId)
				.put("agressorTipo", tipoAgressor.name())
				.put("defensor", defensorId)
				.put("defensorTipo", tipoDefensor.name())
				.put("rodada", BigDecimal.valueOf(rodada))
				.put("encerrado", encerrado)
				.put("desfecho", desfecho.name())
				.put("motivoEncerramento", motivoEncerramento);
		if (vencedorId != null) {
			builder.put("vencedor", vencedorId);
		}
		if (perdedorId != null) {
			builder.put("perdedor", perdedorId);
		}
		if (fugitivoId != null) {
			builder.put("fugitivo", fugitivoId);
		}
		ObjetoJson.Builder declaracoesJson = ObjetoJson.builder();
		for (Map.Entry<String, Acao> entrada : declaracoes.entrySet()) {
			declaracoesJson.put(entrada.getKey(), entrada.getValue().name());
		}
		builder.put("declaracoes", declaracoesJson.build());
		if (testeAgressor != null) {
			builder.put("testeAgressor", testePericiaJsonAjustado(testeAgressor, ajusteSucessosAgressor));
		}
		if (testeDefensor != null) {
			builder.put("testeDefensor", testePericiaJsonAjustado(testeDefensor, ajusteSucessosDefensor));
		}
		if (ultimaRodada != null) {
			builder.put("ultimaRodada", ultimaRodada.paraJson());
		}
		List<ValorJson> historico = new ArrayList<>(rodadas.size());
		for (ResultadoRodadaNaval resultado : rodadas) {
			historico.add(resultado.paraJson());
		}
		builder.put("rodadas", ListaJson.of(historico.toArray(ValorJson[]::new)));
		return builder.build();
	}
}
