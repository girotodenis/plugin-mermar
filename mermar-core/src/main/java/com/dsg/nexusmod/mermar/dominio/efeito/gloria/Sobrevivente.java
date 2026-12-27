package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code SOBREVIVENTE}.
 *
 * <p>Protege o capitão contra a próxima derrota: no fluxo de morte, a proteção é
 * consumida e o capitão é conservado com tripulação mínima 1. Estratégia sem
 * estado.</p>
 */
public enum Sobrevivente implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Registra a proteção do capitão para a próxima derrota.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code protegido=true}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		contexto.protegerSobrevivente(jogadorId);
		return new ResultadoEfeitoGloria(false,
				"Sobrevivente: capitão protegido contra a próxima derrota",
				ObjetoJson.builder().put("protegido", true).build());
	}
}
