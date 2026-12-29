package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.Especialista;

/**
 * Capacidade de especialista conceder bônus em ouros na venda de cargas
 * (ex.: Comissário de bordo).
 *
 * <p>O fluxo de venda no porto consulta esta capacidade para somar o bônus ao
 * total da venda do jogador. A estratégia é sem estado.</p>
 */
public interface EfeitoVendaEspecialista extends EstrategiaEspecialista {

	/**
	 * Bônus em ouros concedido na venda de cargas.
	 *
	 * @param contexto    operações de especialista no agregado
	 * @param jogadorId   jogador dono do especialista
	 * @param especialista especialista contratado
	 * @return bônus em ouros (0 quando não se aplica)
	 */
	int bonusVenda(ContextoEspecialista contexto, String jogadorId, Especialista especialista);

	/**
	 * Rótulo legível do especialista exibido no detalhe da venda.
	 *
	 * @return rótulo do especialista
	 */
	default String rotuloVenda() {
		return "Especialista";
	}
}
