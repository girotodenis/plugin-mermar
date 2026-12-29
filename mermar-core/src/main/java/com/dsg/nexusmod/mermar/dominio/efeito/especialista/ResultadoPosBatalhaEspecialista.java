package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Resultado de um passivo de especialista aplicado após batalha/ataque
 * mercante.
 *
 * @param nomeEspecialista rótulo legível do especialista
 * @param teste teste de perícia executado (pode ser nulo)
 * @param recuperados pontos/tripulantes efetivamente recuperados
 * @param detalhe descrição textual registrada em evento e mensagem
 */
public record ResultadoPosBatalhaEspecialista(String nomeEspecialista, TestePericia teste, int recuperados,
		String detalhe) {

	public ResultadoPosBatalhaEspecialista {
		nomeEspecialista = nomeEspecialista == null ? "" : nomeEspecialista.trim();
		detalhe = detalhe == null ? "" : detalhe.trim();
		recuperados = Math.max(0, recuperados);
	}
}
