package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code NEBLINA}.
 *
 * <p>Ativa a flag passiva de neblina do jogador durante o contexto de uso
 * corrente (combate naval ou ataque mercante) e o devolve no extra. Estratégia
 * sem estado.</p>
 */
public enum Neblina implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Ativa a neblina e registra o contexto de uso vigente.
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
		contexto.ativarNeblina(jogadorId);
		ContextoUso uso = contexto.contextoUso();
		return new ResultadoEfeitoGloria(false,
				"Neblina: efeito preparado para " + uso.name(),
				ObjetoJson.builder().put("contexto", uso.name()).put("neblinaAtiva", true).build());
	}
}
