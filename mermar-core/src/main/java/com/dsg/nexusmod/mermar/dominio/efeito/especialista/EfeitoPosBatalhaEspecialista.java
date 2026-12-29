package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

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
	 * Rótulo legível do especialista exibido nos resultados e mensagens.
	 *
	 * @return rótulo do especialista
	 */
	default String rotuloPosBatalha() {
		return "Especialista";
	}

	/**
	 * Executa o passivo pós-batalha do especialista, incluindo teste, recuperação
	 * e registros de evento/mensagem quando aplicável.
	 *
	 * @param contexto operações de especialista no agregado
	 * @param jogadorId jogador dono do especialista
	 * @param especialista especialista contratado
	 * @return resultado do passivo, ou {@code null} quando não aplicável
	 */
	ResultadoPosBatalhaEspecialista aplicarNoPosBatalha(ContextoEspecialista contexto, String jogadorId,
			Especialista especialista);
}
