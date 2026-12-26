package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Porta de efeitos externos usados pelo fluxo de tripulação/abordagem:
 * tripulação/Liderança dos participantes, dados, registro de testes e
 * eventos, e aplicação da tripulação resultante.
 */
public interface AmbienteCombateTripulacao {

	int tripulacaoAtual(String participanteId);

	int lideranca(String participanteId);

	List<TestePericia.Modificador> modificadoresLideranca(String participanteId);

	String proximoTesteId();

	Dado dado();

	void registrarTestePericia(TestePericia teste);

	void registrarEventoCombate(String atorId, String acao, String detalhe);

	void aplicarTripulacaoAoParticipante(String participanteId, int tripulacaoFinal);
}
