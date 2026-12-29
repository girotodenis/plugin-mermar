package com.dsg.nexusmod.mermar.aplicacao.porta;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;

/** Capacidade de consulta do snapshot de sala exposto pela porta de partida. */
public interface PortaSalaPartida {

	/** Snapshot da sala/lobby, quando a porta suporta esse conceito. */
	Optional<SalaSnapshot> sala();
}
