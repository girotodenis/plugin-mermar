package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Partida;

/** Casos de uso de leitura do estado básico da partida. */
public final class CasoUsoEstadoPartida {

	private final Partida partida;

	public CasoUsoEstadoPartida(Partida partida) {
		this.partida = Objects.requireNonNull(partida, "partida é obrigatória");
	}

	public Partida partida() {
		return partida;
	}

	public String id() {
		return partida.id();
	}

	public List<String> jogadores() {
		return partida.jogadores();
	}

	public long versao() {
		return partida.versao();
	}

	public boolean encerrada() {
		return partida.encerrada();
	}
}
