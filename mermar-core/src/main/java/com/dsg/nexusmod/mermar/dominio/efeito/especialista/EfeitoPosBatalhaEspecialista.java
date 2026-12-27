package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Capacidade de especialista atuar depois de uma batalha/ataque mercante
 * (ex.: Médico do navio recuperando tripulação).
 *
 * <p>O agregado consulta esta capacidade no fim de combate naval, combate de
 * tripulação e ataque mercante para oferecer o teste de recuperação ao dono do
 * especialista. A estratégia é sem estado.</p>
 */
public interface EfeitoPosBatalhaEspecialista extends EstrategiaEspecialista {

	/**
	 * Indica se o especialista tem um passivo de pós-batalha aplicável ao
	 * jogador.
	 *
	 * @param contexto    operações de especialista no agregado
	 * @param jogadorId   jogador dono do especialista
	 * @param especialista especialista contratado
	 * @return {@code true} quando o passivo pode ser oferecido
	 */
	boolean disponivelNoPosBatalha(ContextoEspecialista contexto, String jogadorId, Especialista especialista);

	/**
	 * Local de impacto/ficha recuperado pelo passivo pós-batalha (por exemplo
	 * {@link LocalImpacto#TRIPULACAO} para o Médico), ou {@code null} quando o
	 * passivo não recupera local de impacto.
	 *
	 * @return local recuperado ou {@code null}
	 */
	default LocalImpacto localRecuperado() {
		return null;
	}

	/**
	 * Limite máximo de pontos recuperados pelo passivo em um único pós-batalha.
	 *
	 * @return limite de recuperação por batalha
	 */
	default int limiteRecuperacaoPorBatalha() {
		return 1;
	}

	/**
	 * Códigos de evento ({@code EfeitoCarta}) contra os quais o especialista
	 * torna o jogador imune (ex.: {@code PRAGA} para o Médico).
	 *
	 * @return códigos imunizados
	 */
	default Set<String> eventosImunizados() {
		return Set.of();
	}
}
