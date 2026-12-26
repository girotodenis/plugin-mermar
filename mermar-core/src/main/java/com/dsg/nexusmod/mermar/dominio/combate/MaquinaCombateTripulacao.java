package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;

/**
 * Fluxo do combate de tripulação/abordagem: cria o combate com o estado atual
 * dos participantes, executa as rodadas síncronas de Liderança e aplica a
 * tripulação resultante via porta. O estado fica em
 * {@link EstadoCombateTripulacao}; as consequências globais permanecem em
 * {@code Partida}.
 */
public final class MaquinaCombateTripulacao {

	private static final String CONTEXTO_TRIPULACAO = Combate.CONTEXTO_TRIPULACAO;

	private final EstadoCombateTripulacao estado;
	private final AmbienteCombateTripulacao ambiente;

	public MaquinaCombateTripulacao(EstadoCombateTripulacao estado, AmbienteCombateTripulacao ambiente) {
		this.estado = Objects.requireNonNull(estado, "estado é obrigatório");
		this.ambiente = Objects.requireNonNull(ambiente, "ambiente é obrigatório");
	}

	public Tripulacao iniciarAvulso(String jogadorId, String adversarioId, int tripulacaoAdversario,
			int liderancaAdversario) {
		Tripulacao tripulacao = new Tripulacao(jogadorId, ambiente.tripulacaoAtual(jogadorId),
				ambiente.lideranca(jogadorId), adversarioId, tripulacaoAdversario, liderancaAdversario);
		estado.registrar(tripulacao);
		executarRodadas(tripulacao);
		ambiente.aplicarTripulacaoAoParticipante(jogadorId, tripulacao.tripulacaoDe(jogadorId));
		return tripulacao;
	}

	public Tripulacao iniciarEntreJogadores(String primeiroId, String segundoId) {
		Tripulacao tripulacao = new Tripulacao(primeiroId, ambiente.tripulacaoAtual(primeiroId),
				ambiente.lideranca(primeiroId), segundoId, ambiente.tripulacaoAtual(segundoId),
				ambiente.lideranca(segundoId));
		estado.registrar(tripulacao);
		executarRodadas(tripulacao);
		ambiente.aplicarTripulacaoAoParticipante(primeiroId, tripulacao.tripulacaoDe(primeiroId));
		ambiente.aplicarTripulacaoAoParticipante(segundoId, tripulacao.tripulacaoDe(segundoId));
		return tripulacao;
	}

	public Tripulacao iniciarPorAbordagem(String abordadorId, String alvoId) {
		Tripulacao tripulacao = new Tripulacao(abordadorId, ambiente.tripulacaoAtual(abordadorId),
				ambiente.lideranca(abordadorId), alvoId, ambiente.tripulacaoAtual(alvoId),
				ambiente.lideranca(alvoId));
		estado.registrar(tripulacao);
		executarRodadas(tripulacao);
		ambiente.aplicarTripulacaoAoParticipante(abordadorId, tripulacao.tripulacaoDe(abordadorId));
		ambiente.aplicarTripulacaoAoParticipante(alvoId, tripulacao.tripulacaoDe(alvoId));
		return tripulacao;
	}

	private void executarRodadas(Tripulacao tripulacao) {
		while (!tripulacao.encerrado()) {
			int antesPrimeiro = tripulacao.tripulacaoDe(tripulacao.primeiroId());
			int antesSegundo = tripulacao.tripulacaoDe(tripulacao.segundoId());
			if (antesPrimeiro <= 0 || antesSegundo <= 0) {
				encerrarSemRodada(tripulacao, antesPrimeiro, antesSegundo);
				break;
			}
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
			Tripulacao.Rodada rodada = Tripulacao.calcularRodada(tripulacao.numeroRodada() + 1,
					tripulacao.primeiroId(), antesPrimeiro, tripulacao.liderancaDe(tripulacao.primeiroId()),
					tripulacao.segundoId(), antesSegundo, tripulacao.liderancaDe(tripulacao.segundoId()),
					testePrimeiro, testeSegundo);
			tripulacao.aplicarRodada(rodada);
			ambiente.registrarEventoCombate(tripulacao.primeiroId(), "COMBATE_TRIPULACAO",
					"Liderança: " + tripulacao.primeiroId() + " " + testePrimeiro.sucessos()
							+ " sucesso(s), " + tripulacao.segundoId() + " " + testeSegundo.sucessos()
							+ " sucesso(s); tripulação " + rodada.tripulacaoDepoisPrimeiro() + " x "
							+ rodada.tripulacaoDepoisSegundo());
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
