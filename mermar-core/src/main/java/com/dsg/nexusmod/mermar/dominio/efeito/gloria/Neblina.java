package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code NEBLINA}.
 *
 * <p>Devolve no extra o contexto de uso corrente (combate naval ou ataque
 * mercante). Estratégia sem estado.</p>
 */
public enum Neblina implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Informa o contexto de uso vigente da carta.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code contexto} e
	 *         {@code neblinaAtiva=true}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		ContextoUso uso = contexto.contextoUso();
		return new ResultadoEfeitoGloria(false,
				"Neblina: efeito preparado para " + uso.name(),
				ObjetoJson.builder().put("contexto", uso.name()).put("neblinaAtiva", true).build());
	}
}
