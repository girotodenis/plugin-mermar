package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;

/**
 * Fluxo do combate de tripulação/abordagem: cria o combate com o estado atual
 * dos participantes, executa as rodadas de Liderança e aplica a tripulação
 * resultante via porta. Quando algum combatente possui carta elegível para
 * repetir dados de Liderança, a máquina pausa após a rolagem da rodada e
 * devolve um {@link PassoCombate.PedidoDecisaoGloriaTripulacao}; o anfitrião
 * abre a janela, atualiza os testes pendentes e retoma com {@link #avancar()}.
 * O estado fica em {@link EstadoCombateTripulacao}; as consequências globais
 * permanecem em {@code Partida}.
 */
public final class MaquinaCombateTripulacao {

	private static final String CONTEXTO_TRIPULACAO = Combate.CONTEXTO_TRIPULACAO;

	private final EstadoCombateTripulacao estado;
	private final AmbienteCombateTripulacao ambiente;

	private TestePericia testePrimeiroPendente;
	private TestePericia testeSegundoPendente;
	private final Deque<String> filaDecisao = new ArrayDeque<>();
	private boolean rodadaPendente;
	private final List<String> participantesAplicar = new ArrayList<>();
	private boolean aplicado;
	private PassoCombate passoPendente;

	public MaquinaCombateTripulacao(EstadoCombateTripulacao estado, AmbienteCombateTripulacao ambiente) {
		this.estado = Objects.requireNonNull(estado, "estado é obrigatório");
		this.ambiente = Objects.requireNonNull(ambiente, "ambiente é obrigatório");
	}

	public Tripulacao iniciarAvulso(String jogadorId, String adversarioId, int tripulacaoAdversario,
			int liderancaAdversario) {
		Tripulacao tripulacao = new Tripulacao(jogadorId, ambiente.tripulacaoAtual(jogadorId),
				ambiente.lideranca(jogadorId), adversarioId, tripulacaoAdversario, liderancaAdversario);
		estado.registrar(tripulacao);
		iniciarRodadas(tripulacao, List.of(jogadorId));
		return tripulacao;
	}

	public Tripulacao iniciarEntreJogadores(String primeiroId, String segundoId) {
		Tripulacao tripulacao = new Tripulacao(primeiroId, ambiente.tripulacaoAtual(primeiroId),
				ambiente.lideranca(primeiroId), segundoId, ambiente.tripulacaoAtual(segundoId),
				ambiente.lideranca(segundoId));
		estado.registrar(tripulacao);
		iniciarRodadas(tripulacao, List.of(primeiroId, segundoId));
		return tripulacao;
	}

	public Tripulacao iniciarPorAbordagem(String abordadorId, String alvoId) {
		Tripulacao tripulacao = new Tripulacao(abordadorId, ambiente.tripulacaoAtual(abordadorId),
				ambiente.lideranca(abordadorId), alvoId, ambiente.tripulacaoAtual(alvoId),
				ambiente.lideranca(alvoId));
		estado.registrar(tripulacao);
		iniciarRodadas(tripulacao, List.of(abordadorId, alvoId));
		return tripulacao;
	}

	private void iniciarRodadas(Tripulacao tripulacao, List<String> aplicar) {
		participantesAplicar.clear();
		participantesAplicar.addAll(aplicar);
		aplicado = false;
		rodadaPendente = false;
		filaDecisao.clear();
		testePrimeiroPendente = null;
		testeSegundoPendente = null;
		estado.limparEspecialistasDaRodada();
		avancar();
	}

	/**
	 * Avança o combate até concluir ou até uma janela de decisão de rerrolagem
	 * de Liderança. Retorna o passo pendente (quando houver) e limpa o passo
	 * anterior quando o combate termina.
	 *
	 * @return passo pendente, ou vazio quando o combate de tripulação terminou
	 */
	public Optional<PassoCombate> avancar() {
		PassoCombate passo = calcularProximoPasso();
		passoPendente = passo;
		return Optional.ofNullable(passo);
	}

	/** Último passo devolvido por {@link #avancar()}, quando pendente. */
	public Optional<PassoCombate> passoPendente() {
		return Optional.ofNullable(passoPendente);
	}

	/**
	 * Atualiza o teste pendente do participante com a versão rerrolada pela
	 * janela de carta de glória.
	 *
	 * @param participanteId participante cujo teste de Liderança foi repetido
	 * @param teste          novo teste com os dados repetidos
	 */
	public void atualizarTestePendente(String participanteId, TestePericia teste) {
		Objects.requireNonNull(teste, "teste é obrigatório");
		Tripulacao tripulacao = estado.atual();
		if (tripulacao == null || !rodadaPendente) {
			throw new IllegalStateException("Nenhuma rodada pendente no combate de tripulação");
		}
		if (tripulacao.primeiroId().equals(participanteId)) {
			testePrimeiroPendente = teste;
		} else if (tripulacao.segundoId().equals(participanteId)) {
			testeSegundoPendente = teste;
		} else {
			throw new IllegalArgumentException(
					"Participante não pertence ao combate de tripulação: " + participanteId);
		}
	}

	/**
	 * Reenfileira o jogador para a janela da rodada pendente quando ele ainda
	 * possui cartas elegíveis (ex.: outra cópia após ter usado uma) ou o
	 * especialista de repetição de Liderança ainda disponível.
	 *
	 * @param jogadorId jogador a reavaliar
	 */
	public void reenfileirarJogador(String jogadorId) {
		if (!rodadaPendente || jogadorId == null) {
			return;
		}
		if (!ambiente.cartasGloriaRerrolarLideranca(jogadorId).isEmpty()
				|| podeUsarEspecialistaRodada(jogadorId)) {
			filaDecisao.addFirst(jogadorId);
		}
	}

	/**
	 * Indica se o participante pode usar nesta rodada o especialista de
	 * repetição de 1 dado próprio de Liderança (ex.: Mestre das armas).
	 *
	 * @param participanteId participante do combate de tripulação
	 * @return {@code true} quando a capacidade está disponível na rodada
	 */
	public boolean podeUsarEspecialistaRodada(String participanteId) {
		return rodadaPendente && participanteId != null
				&& !estado.especialistaRerrolouNaRodada(participanteId)
				&& ambiente.podeRerrolarLiderancaEspecialista(participanteId);
	}

	/**
	 * Consome o uso por rodada do especialista de repetição de Liderança.
	 *
	 * @param participanteId participante que repetiu o dado
	 * @return {@code true} quando o uso foi consumido; {@code false} quando
	 *         indisponível
	 */
	public boolean consumirEspecialistaRodada(String participanteId) {
		if (!podeUsarEspecialistaRodada(participanteId)) {
			return false;
		}
		estado.marcarEspecialistaRerrolouNaRodada(participanteId);
		return true;
	}

	private PassoCombate calcularProximoPasso() {
		Tripulacao tripulacao = estado.atual();
		if (tripulacao == null) {
			return null;
		}
		while (!tripulacao.encerrado()) {
			if (!rodadaPendente) {
				int antesPrimeiro = tripulacao.tripulacaoDe(tripulacao.primeiroId());
				int antesSegundo = tripulacao.tripulacaoDe(tripulacao.segundoId());
				if (antesPrimeiro <= 0 || antesSegundo <= 0) {
					encerrarSemRodada(tripulacao, antesPrimeiro, antesSegundo);
					break;
				}
				rolarRodadaPendente(tripulacao);
			}
			if (!filaDecisao.isEmpty()) {
				String jogadorId = filaDecisao.removeFirst();
				List<String> cartas = ambiente.cartasGloriaRerrolarLideranca(jogadorId);
				boolean especialista = podeUsarEspecialistaRodada(jogadorId)
						&& testeLiderancaDe(jogadorId, tripulacao).quantidadeDados() > 0;
				if (cartas.isEmpty() && !especialista) {
					continue;
				}
				return new PassoCombate.PedidoDecisaoGloriaTripulacao(jogadorId, tripulacao.primeiroId(),
						tripulacao.segundoId(), testePrimeiroPendente, testeSegundoPendente, cartas,
						especialista);
			}
			aplicarRodadaPendente(tripulacao);
			if (!tripulacao.encerrado()) {
				Optional<PassoCombate.PedidoDecisaoInterrupcaoMissao> pausa = ambiente
						.pausaAposRodada(tripulacao);
				if (pausa.isPresent()) {
					return pausa.get();
				}
			}
		}
		if (tripulacao.encerrado()) {
			aplicarResultadoSeNecessario(tripulacao);
		}
		return null;
	}

	private TestePericia testeLiderancaDe(String participanteId, Tripulacao tripulacao) {
		return tripulacao.primeiroId().equals(participanteId) ? testePrimeiroPendente
				: testeSegundoPendente;
	}

	private void rolarRodadaPendente(Tripulacao tripulacao) {
		estado.limparEspecialistasDaRodada();
		String idPrimeiro = ambiente.proximoTesteId();
		String idSegundo = ambiente.proximoTesteId();
		TestePericia testePrimeiro = Tripulacao.executarTesteLideranca(idPrimeiro,
				tripulacao.primeiroId(), tripulacao.liderancaDe(tripulacao.primeiroId()),
				ambiente.modificadoresLideranca(tripulacao.primeiroId()), ambiente.dado(),
				CONTEXTO_TRIPULACAO);
		TestePericia testeSegundo = Tripulacao.executarTesteLideranca(idSegundo,
				tripulacao.segundoId(), tripulacao.liderancaDe(tripulacao.segundoId()),
				ambiente.modificadoresLideranca(tripulacao.segundoId()), ambiente.dado(),
				CONTEXTO_TRIPULACAO);
		ambiente.registrarTestePericia(testePrimeiro);
		ambiente.registrarTestePericia(testeSegundo);
		testePrimeiroPendente = testePrimeiro;
		testeSegundoPendente = testeSegundo;
		rodadaPendente = true;
		filaDecisao.clear();
		for (String participante : List.of(tripulacao.primeiroId(), tripulacao.segundoId())) {
			if (ambiente.ehJogador(participante)
					&& (!ambiente.cartasGloriaRerrolarLideranca(participante).isEmpty()
							|| podeUsarEspecialistaRodada(participante))) {
				filaDecisao.addLast(participante);
			}
		}
	}

	private void aplicarRodadaPendente(Tripulacao tripulacao) {
		int antesPrimeiro = tripulacao.tripulacaoDe(tripulacao.primeiroId());
		int antesSegundo = tripulacao.tripulacaoDe(tripulacao.segundoId());
		Tripulacao.Rodada rodada = Tripulacao.calcularRodada(tripulacao.numeroRodada() + 1,
				tripulacao.primeiroId(), antesPrimeiro, tripulacao.liderancaDe(tripulacao.primeiroId()),
				tripulacao.segundoId(), antesSegundo, tripulacao.liderancaDe(tripulacao.segundoId()),
				testePrimeiroPendente, testeSegundoPendente);
		int mitigacaoPrimeiro = rodada.impactosSegundo() > 0
				&& ambiente.consumirMitigacaoImpactoTripulacao(tripulacao.primeiroId()) ? 1 : 0;
		int mitigacaoSegundo = rodada.impactosPrimeiro() > 0
				&& ambiente.consumirMitigacaoImpactoTripulacao(tripulacao.segundoId()) ? 1 : 0;
		if (mitigacaoPrimeiro > 0 || mitigacaoSegundo > 0) {
			rodada = Tripulacao.calcularRodada(tripulacao.numeroRodada() + 1,
					tripulacao.primeiroId(), antesPrimeiro, tripulacao.liderancaDe(tripulacao.primeiroId()),
					tripulacao.segundoId(), antesSegundo, tripulacao.liderancaDe(tripulacao.segundoId()),
					testePrimeiroPendente, testeSegundoPendente, mitigacaoPrimeiro, mitigacaoSegundo);
		}
		tripulacao.aplicarRodada(rodada);
		ambiente.registrarEventoCombate(tripulacao.primeiroId(), "COMBATE_TRIPULACAO",
				"Liderança: " + tripulacao.primeiroId() + " " + testePrimeiroPendente.sucessos()
						+ " sucesso(s), " + tripulacao.segundoId() + " " + testeSegundoPendente.sucessos()
						+ " sucesso(s); tripulação " + rodada.tripulacaoDepoisPrimeiro() + " x "
						+ rodada.tripulacaoDepoisSegundo());
		rodadaPendente = false;
		testePrimeiroPendente = null;
		testeSegundoPendente = null;
		filaDecisao.clear();
		estado.limparEspecialistasDaRodada();
	}

	private void aplicarResultadoSeNecessario(Tripulacao tripulacao) {
		if (aplicado) {
			return;
		}
		aplicado = true;
		for (String participante : participantesAplicar) {
			ambiente.aplicarTripulacaoAoParticipante(participante, tripulacao.tripulacaoDe(participante));
		}
	}

	private void encerrarSemRodada(Tripulacao tripulacao, int antesPrimeiro, int antesSegundo) {
		if (antesPrimeiro <= 0 && antesSegundo <= 0) {
			tripulacao.encerrar(Tripulacao.Desfecho.SEM_VENCEDOR, null, null, "Ambos sem tripulação");
		} else if (antesPrimeiro <= 0) {
			tripulacao.encerrar(Tripulacao.Desfecho.VITORIA_SEGUNDO, tripulacao.segundoId(),
					tripulacao.primeiroId(), "Tripulação do primeiro combatente já estava a zero");
		} else {
			tripulacao.encerrar(Tripulacao.Desfecho.VITORIA_PRIMEIRO, tripulacao.primeiroId(),
					tripulacao.segundoId(), "Tripulação do segundo combatente já estava a zero");
		}
	}
}
