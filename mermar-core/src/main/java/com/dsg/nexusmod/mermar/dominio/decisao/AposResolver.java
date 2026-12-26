package com.dsg.nexusmod.mermar.dominio.decisao;

import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Rodada;

/**
 * Comportamento executado logo após a resolução de uma decisão pendente,
 * quando a partida não está encerrada e nenhuma nova decisão foi aberta.
 */
public sealed interface AposResolver
		permits AposResolver.Nenhum, AposResolver.AvancarTurnoSeSemAcoes,
		AposResolver.ProcessarProximosEncontrosNpc, AposResolver.ConcluirRodadaEIniciarTurnos {

	record Nenhum() implements AposResolver {
	}

	record AvancarTurnoSeSemAcoes() implements AposResolver {
	}

	record ProcessarProximosEncontrosNpc() implements AposResolver {
	}

	record ConcluirRodadaEIniciarTurnos(Rodada rodada, Carta evento) implements AposResolver {

		public ConcluirRodadaEIniciarTurnos {
			Objects.requireNonNull(rodada, "rodada é obrigatória");
			Objects.requireNonNull(evento, "evento é obrigatório");
		}
	}

	AposResolver NENHUM = new Nenhum();
	AposResolver AVANCAR_TURNO_SE_SEM_ACOES = new AvancarTurnoSeSemAcoes();
	AposResolver PROCESSAR_PROXIMOS_ENCONTROS_NPC = new ProcessarProximosEncontrosNpc();

	static AposResolver concluirRodadaEIniciarTurnos(Rodada rodada, Carta evento) {
		return new ConcluirRodadaEIniciarTurnos(rodada, evento);
	}
}
