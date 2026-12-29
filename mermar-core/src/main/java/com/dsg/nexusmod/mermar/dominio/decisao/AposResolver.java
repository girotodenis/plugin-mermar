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

	/** Não dispara nenhum comportamento adicional após a resolução. */
	record Nenhum() implements AposResolver {
	}

	/** Avança o turno quando o jogador ativo ficou sem ações restantes. */
	record AvancarTurnoSeSemAcoes() implements AposResolver {
	}

	/** Processa a fila de encontros com NPCs pendentes. */
	record ProcessarProximosEncontrosNpc() implements AposResolver {
	}

	/**
	 * Conclui a rodada corrente e inicia os turnos da próxima, propagando o
	 * evento da rodada; {@code rodada} e {@code evento} são obrigatórios.
	 */
	record ConcluirRodadaEIniciarTurnos(Rodada rodada, Carta evento) implements AposResolver {

		public ConcluirRodadaEIniciarTurnos {
			Objects.requireNonNull(rodada, "rodada é obrigatória");
			Objects.requireNonNull(evento, "evento é obrigatório");
		}
	}

	/** Instância compartilhada de {@link Nenhum}. */
	AposResolver NENHUM = new Nenhum();
	/** Instância compartilhada de {@link AvancarTurnoSeSemAcoes}. */
	AposResolver AVANCAR_TURNO_SE_SEM_ACOES = new AvancarTurnoSeSemAcoes();
	/** Instância compartilhada de {@link ProcessarProximosEncontrosNpc}. */
	AposResolver PROCESSAR_PROXIMOS_ENCONTROS_NPC = new ProcessarProximosEncontrosNpc();

	/**
	 * Fábrica de {@link ConcluirRodadaEIniciarTurnos}.
	 *
	 * @param rodada rodada concluída, obrigatória
	 * @param evento evento da rodada, obrigatório
	 * @return comportamento de conclusão de rodada
	 * @throws NullPointerException se algum argumento for nulo
	 */
	static AposResolver concluirRodadaEIniciarTurnos(Rodada rodada, Carta evento) {
		return new ConcluirRodadaEIniciarTurnos(rodada, evento);
	}
}
