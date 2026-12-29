package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Combate de tripulação por abordagem (seção 13.4): liderança simultânea,
 * impactos limitados à tripulação existente antes da rodada, perda simultânea
 * e desempate por sucessos e soma das faces numéricas.
 */
public final class Tripulacao {

	/** Desfecho do combate de tripulação. */
	public enum Desfecho {
		/** Combate ainda em andamento. */
		EM_ANDAMENTO,
		/** Primeiro combatente venceu. */
		VITORIA_PRIMEIRO,
		/** Segundo combatente venceu. */
		VITORIA_SEGUNDO,
		/** Ambos perderam a tripulação sem desempate (empate exato). */
		SEM_VENCEDOR
	}

	/**
	 * Resultado de uma rodada de liderança simultânea: tripulações antes/depois,
	 * impactos causados e vencedor/perdedor (quando houver).
	 */
	public record Rodada(int numero, TestePericia testePrimeiro, TestePericia testeSegundo,
			int tripulacaoAntesPrimeiro, int tripulacaoAntesSegundo, int impactosPrimeiro, int impactosSegundo,
			int tripulacaoDepoisPrimeiro, int tripulacaoDepoisSegundo, String vencedorId, String perdedorId,
			boolean semVencedor) {

		/** Serializa a rodada com testes, tripulações e desfecho. */
		public ObjetoJson paraJson() {
			ObjetoJson.Builder builder = ObjetoJson.builder()
					.put("numero", BigDecimal.valueOf(numero))
					.put("tripulacaoAntesPrimeiro", BigDecimal.valueOf(tripulacaoAntesPrimeiro))
					.put("tripulacaoAntesSegundo", BigDecimal.valueOf(tripulacaoAntesSegundo))
					.put("impactosPrimeiro", BigDecimal.valueOf(impactosPrimeiro))
					.put("impactosSegundo", BigDecimal.valueOf(impactosSegundo))
					.put("tripulacaoDepoisPrimeiro", BigDecimal.valueOf(tripulacaoDepoisPrimeiro))
					.put("tripulacaoDepoisSegundo", BigDecimal.valueOf(tripulacaoDepoisSegundo))
					.put("semVencedor", semVencedor)
					.put("testePrimeiro", testePrimeiro.paraJson())
					.put("testeSegundo", testeSegundo.paraJson());
			if (vencedorId != null) {
				builder.put("vencedor", vencedorId);
			}
			if (perdedorId != null) {
				builder.put("perdedor", perdedorId);
			}
			return builder.build();
		}
	}

	private final String primeiroId;
	private final String segundoId;
	private final int liderancaPrimeiro;
	private final int liderancaSegundo;
	private int tripulacaoPrimeiro;
	private int tripulacaoSegundo;
	private int numeroRodada;
	private final List<Rodada> rodadas = new ArrayList<>();
	private boolean encerrado;
	private Desfecho desfecho = Desfecho.EM_ANDAMENTO;
	private String vencedorId;
	private String perdedorId;
	private String motivoEncerramento = "";

	/**
	 * Inicia o combate de tripulação entre dois combatentes distintos; a liderança
	 * respeita o limite 0..{@link Pericias#VALOR_MAXIMO}.
	 */
	public Tripulacao(String primeiroId, int tripulacaoPrimeiro, int liderancaPrimeiro, String segundoId,
			int tripulacaoSegundo, int liderancaSegundo) {
		if (primeiroId == null || primeiroId.isBlank()) {
			throw new IllegalArgumentException("primeiro combatente é obrigatório");
		}
		if (segundoId == null || segundoId.isBlank()) {
			throw new IllegalArgumentException("segundo combatente é obrigatório");
		}
		if (primeiroId.trim().equals(segundoId.trim())) {
			throw new IllegalArgumentException("combatentes de tripulação devem ser distintos");
		}
		if (tripulacaoPrimeiro < 0 || tripulacaoSegundo < 0) {
			throw new IllegalArgumentException("tripulação não pode ser negativa");
		}
		if (liderancaPrimeiro < 0 || liderancaPrimeiro > Pericias.VALOR_MAXIMO
				|| liderancaSegundo < 0 || liderancaSegundo > Pericias.VALOR_MAXIMO) {
			throw new IllegalArgumentException("Liderança inválida");
		}
		this.primeiroId = primeiroId.trim();
		this.segundoId = segundoId.trim();
		this.tripulacaoPrimeiro = tripulacaoPrimeiro;
		this.tripulacaoSegundo = tripulacaoSegundo;
		this.liderancaPrimeiro = liderancaPrimeiro;
		this.liderancaSegundo = liderancaSegundo;
	}

	public String primeiroId() {
		return primeiroId;
	}

	public String segundoId() {
		return segundoId;
	}

	public int liderancaDe(String id) {
		if (primeiroId.equals(id)) {
			return liderancaPrimeiro;
		}
		if (segundoId.equals(id)) {
			return liderancaSegundo;
		}
		throw new IllegalArgumentException("Participante não pertence ao combate de tripulação: " + id);
	}

	public int tripulacaoDe(String id) {
		if (primeiroId.equals(id)) {
			return tripulacaoPrimeiro;
		}
		if (segundoId.equals(id)) {
			return tripulacaoSegundo;
		}
		throw new IllegalArgumentException("Participante não pertence ao combate de tripulação: " + id);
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

	public String motivoEncerramento() {
		return motivoEncerramento;
	}

	public int numeroRodada() {
		return numeroRodada;
	}

	public List<Rodada> rodadas() {
		return List.copyOf(rodadas);
	}

	/** Executa o teste de liderança de um combatente (critério: quantidade de sucessos). */
	public static TestePericia executarTesteLideranca(String idTeste, String jogadorId, int lideranca,
			List<TestePericia.Modificador> modificadores, Dado dado, String contexto) {
		return TestePericia.executar(idTeste, jogadorId, Pericia.LIDERANCA, lideranca, modificadores,
				TestePericia.Criterio.QUANTIDADE_SUCESSOS,
				contexto == null ? Combate.CONTEXTO_TRIPULACAO : contexto, dado);
	}

	public static TestePericia executarTesteLideranca(String idTeste, String jogadorId, int lideranca, Dado dado,
			String contexto) {
		return executarTesteLideranca(idTeste, jogadorId, lideranca, List.of(), dado, contexto);
	}

	/**
	 * Calcula a rodada simultânea: cada lado causa no máximo a tripulação
	 * existente do adversário; se ambas as tripulações zeram, desempata-se por
	 * sucessos e depois soma das faces numéricas (empate persiste → sem vencedor).
	 */
	public static Rodada calcularRodada(int numero, String primeiroId, int tripulacaoAntesPrimeiro,
			int liderancaPrimeiro, String segundoId, int tripulacaoAntesSegundo, int liderancaSegundo,
			TestePericia testePrimeiro, TestePericia testeSegundo) {
		return calcularRodada(numero, primeiroId, tripulacaoAntesPrimeiro, liderancaPrimeiro, segundoId,
				tripulacaoAntesSegundo, liderancaSegundo, testePrimeiro, testeSegundo, 0, 0);
	}

	/**
	 * Calcula a rodada simultânea com mitigação opcional de 1 impacto sofrido por
	 * cada lado (ex.: especialista que anula 1 impacto na tripulação por batalha).
	 *
	 * @param mitigacaoSofridaPrimeiro impactos cancelados contra o primeiro combatente
	 * @param mitigacaoSofridaSegundo impactos cancelados contra o segundo combatente
	 * @return rodada calculada com os impactos efetivos após a mitigação
	 */
	public static Rodada calcularRodada(int numero, String primeiroId, int tripulacaoAntesPrimeiro,
			int liderancaPrimeiro, String segundoId, int tripulacaoAntesSegundo, int liderancaSegundo,
			TestePericia testePrimeiro, TestePericia testeSegundo, int mitigacaoSofridaPrimeiro,
			int mitigacaoSofridaSegundo) {
		Objects.requireNonNull(testePrimeiro, "teste do primeiro combatente é obrigatório");
		Objects.requireNonNull(testeSegundo, "teste do segundo combatente é obrigatório");
		int impactosPrimeiro = Math.min(testePrimeiro.sucessos(), Math.max(0, tripulacaoAntesPrimeiro));
		int impactosSegundo = Math.min(testeSegundo.sucessos(), Math.max(0, tripulacaoAntesSegundo));
		impactosPrimeiro = Math.max(0, impactosPrimeiro - Math.max(0, mitigacaoSofridaSegundo));
		impactosSegundo = Math.max(0, impactosSegundo - Math.max(0, mitigacaoSofridaPrimeiro));
		int depoisPrimeiro = Math.max(0, tripulacaoAntesPrimeiro - impactosSegundo);
		int depoisSegundo = Math.max(0, tripulacaoAntesSegundo - impactosPrimeiro);
		String vencedor = null;
		String perdedor = null;
		boolean semVencedor = false;
		boolean primeiroZero = depoisPrimeiro == 0 && tripulacaoAntesPrimeiro > 0;
		boolean segundoZero = depoisSegundo == 0 && tripulacaoAntesSegundo > 0;
		if (tripulacaoAntesPrimeiro == 0 && tripulacaoAntesSegundo == 0) {
			semVencedor = true;
		} else if (primeiroZero && segundoZero) {
			int comparacao = TestePericia.compararParaDesempate(testePrimeiro, testeSegundo);
			if (comparacao > 0) {
				vencedor = primeiroId;
				perdedor = segundoId;
			} else if (comparacao < 0) {
				vencedor = segundoId;
				perdedor = primeiroId;
			} else {
				semVencedor = true;
			}
		} else if (primeiroZero || tripulacaoAntesPrimeiro == 0) {
			vencedor = segundoId;
			perdedor = primeiroId;
		} else if (segundoZero || tripulacaoAntesSegundo == 0) {
			vencedor = primeiroId;
			perdedor = segundoId;
		}
		return new Rodada(numero, testePrimeiro, testeSegundo, tripulacaoAntesPrimeiro,
				tripulacaoAntesSegundo, impactosPrimeiro, impactosSegundo, depoisPrimeiro, depoisSegundo,
				vencedor, perdedor, semVencedor);
	}

	public Rodada resolverRodada(Dado dado) {
		String idA = "TRIP-" + (numeroRodada + 1) + "-" + primeiroId;
		String idB = "TRIP-" + (numeroRodada + 1) + "-" + segundoId;
		return resolverRodada(dado, idA, idB);
	}

	public Rodada resolverRodada(Dado dado, String idTestePrimeiro, String idTesteSegundo) {
		return resolverRodada(dado, idTestePrimeiro, idTesteSegundo, Combate.CONTEXTO_TRIPULACAO);
	}

	public Rodada resolverRodada(Dado dado, String idTestePrimeiro, String idTesteSegundo, String contexto) {
		if (encerrado) {
			throw new RegraJogoException(RegraJogoException.EVENTO_INVALIDO,
					"Combate de tripulação já encerrado");
		}
		if (tripulacaoPrimeiro <= 0 || tripulacaoSegundo <= 0) {
			Rodada rodada = calcularRodada(numeroRodada + 1, primeiroId, tripulacaoPrimeiro, liderancaPrimeiro,
					segundoId, tripulacaoSegundo, liderancaSegundo,
					TestePericia.executar(idTestePrimeiro, primeiroId, Pericia.LIDERANCA, liderancaPrimeiro,
							List.of(), TestePericia.Criterio.QUANTIDADE_SUCESSOS, contexto, dado),
					TestePericia.executar(idTesteSegundo, segundoId, Pericia.LIDERANCA, liderancaSegundo,
							List.of(), TestePericia.Criterio.QUANTIDADE_SUCESSOS, contexto, dado));
			aplicarRodada(rodada);
			return rodada;
		}
		TestePericia testePrimeiro = executarTesteLideranca(idTestePrimeiro, primeiroId, liderancaPrimeiro, dado,
				contexto);
		TestePericia testeSegundo = executarTesteLideranca(idTesteSegundo, segundoId, liderancaSegundo, dado,
				contexto);
		Rodada rodada = calcularRodada(numeroRodada + 1, primeiroId, tripulacaoPrimeiro, liderancaPrimeiro,
				segundoId, tripulacaoSegundo, liderancaSegundo, testePrimeiro, testeSegundo);
		aplicarRodada(rodada);
		return rodada;
	}

	/** Resolve e aplica uma rodada a partir de testes já rolados (uso interno/testes). */
	public Rodada resolverRodadaComTestes(TestePericia testePrimeiro, TestePericia testeSegundo) {
		Objects.requireNonNull(testePrimeiro, "teste do primeiro é obrigatório");
		Objects.requireNonNull(testeSegundo, "teste do segundo é obrigatório");
		Rodada rodada = calcularRodada(numeroRodada + 1, primeiroId, tripulacaoPrimeiro, liderancaPrimeiro,
				segundoId, tripulacaoSegundo, liderancaSegundo, testePrimeiro, testeSegundo);
		aplicarRodada(rodada);
		return rodada;
	}

	/** Encerra sem rolagem quando a tripulação já está a zero (ex.: abordagem cancelada). */
	public void encerrar(Desfecho desfecho, String vencedorId, String perdedorId, String motivo) {
		Objects.requireNonNull(desfecho, "desfecho é obrigatório");
		this.encerrado = true;
		this.desfecho = desfecho;
		this.vencedorId = vencedorId;
		this.perdedorId = perdedorId;
		this.motivoEncerramento = motivo == null ? "" : motivo.trim();
	}

	/**
	 * Aplica a rodada ao estado do combate: atualiza tripulações, registra a
	 * rodada e encerra o combate quando há vencedor ou empate sem vencedor.
	 */
	public void aplicarRodada(Rodada rodada) {
		Objects.requireNonNull(rodada, "rodada é obrigatória");
		numeroRodada++;
		tripulacaoPrimeiro = rodada.tripulacaoDepoisPrimeiro();
		tripulacaoSegundo = rodada.tripulacaoDepoisSegundo();
		rodadas.add(rodada);
		if (rodada.vencedorId() != null) {
			encerrado = true;
			vencedorId = rodada.vencedorId();
			perdedorId = rodada.perdedorId();
			desfecho = primeiroId.equals(vencedorId) ? Desfecho.VITORIA_PRIMEIRO : Desfecho.VITORIA_SEGUNDO;
			motivoEncerramento = "Tripulação reduzida a zero";
		} else if (rodada.semVencedor()) {
			encerrado = true;
			desfecho = Desfecho.SEM_VENCEDOR;
			motivoEncerramento = "Ambos perderam a tripulação sem desempate";
		}
	}

	/** Serializa o estado completo do combate de tripulação e o histórico de rodadas. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("primeiro", primeiroId)
				.put("segundo", segundoId)
				.put("tripulacaoPrimeiro", BigDecimal.valueOf(tripulacaoPrimeiro))
				.put("tripulacaoSegundo", BigDecimal.valueOf(tripulacaoSegundo))
				.put("liderancaPrimeiro", BigDecimal.valueOf(liderancaPrimeiro))
				.put("liderancaSegundo", BigDecimal.valueOf(liderancaSegundo))
				.put("rodada", BigDecimal.valueOf(numeroRodada))
				.put("encerrado", encerrado)
				.put("desfecho", desfecho.name())
				.put("motivoEncerramento", motivoEncerramento);
		if (vencedorId != null) {
			builder.put("vencedor", vencedorId);
		}
		if (perdedorId != null) {
			builder.put("perdedor", perdedorId);
		}
		List<ValorJson> historico = new ArrayList<>(rodadas.size());
		for (Rodada rodada : rodadas) {
			historico.add(rodada.paraJson());
		}
		builder.put("rodadas", ListaJson.of(historico.toArray(ValorJson[]::new)));
		return builder.build();
	}
}
