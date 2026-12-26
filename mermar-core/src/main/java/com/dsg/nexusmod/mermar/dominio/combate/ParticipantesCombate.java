package com.dsg.nexusmod.mermar.dominio.combate;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Combate;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Porta de consulta e efeito de dano sobre os participantes do combate naval.
 */
public interface ParticipantesCombate {

	boolean ehJogador(String participanteId);

	boolean localDestruido(String participanteId, LocalImpacto local);

	int aplicarDano(String participanteId, LocalImpacto local);

	boolean alvoEhPirata(String participanteId);

	int tripulacaoAtualParticipante(String participanteId);

	Combate.CombatenteNaval estadoNaval(String participanteId);

	List<String> armasDe(String jogadorId);

	Optional<ArmasEspeciais.Tipo> tipoArmaEspecial(String armaId);

	boolean possuiPuas(String jogadorId);
}
