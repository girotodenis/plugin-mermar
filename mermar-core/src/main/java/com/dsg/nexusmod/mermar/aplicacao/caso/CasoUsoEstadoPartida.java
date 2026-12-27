package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Partida;

/**
 * Casos de uso de leitura do estado básico da partida. Somente consultas
 * observáveis (id, jogadores, versão e encerramento), sem expor estado
 * interno nem dados privados de jogadores.
 */
public final class CasoUsoEstadoPartida {

	private final Partida partida;

	public CasoUsoEstadoPartida(Partida partida) {
		this.partida = Objects.requireNonNull(partida, "partida é obrigatória");
	}

	/** Agregado subjacente (leitura compartilhada pelos casos de uso). */
	public Partida partida() {
		return partida;
	}

	/** Identificador da partida. */
	public String id() {
		return partida.id();
	}

	/** Lista imutável de jogadores na ordem de entrada. */
	public List<String> jogadores() {
		return partida.jogadores();
	}

	/** Versão monotônica incrementada a cada mudança relevante. */
	public long versao() {
		return partida.versao();
	}

	/** Indica se a partida já foi encerrada. */
	public boolean encerrada() {
		return partida.encerrada();
	}
}
