package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code ELE_FOI_POR_ALI}.
 *
 * <p>Desloca o primeiro NPC de qualquer categoria que esteja em uma zona com
 * zona adjacente para a primeira zona adjacente disponível. Diferente de
 * {@link DiarioDoCapitao}, não restringe a categoria naval. Estratégia sem
 * estado.</p>
 */
public enum EleFoiPorAli implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Move o primeiro NPC elegível para a primeira zona adjacente.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code npc}, {@code origem} e
	 *         {@code destino}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code ALVO_INVALIDO} se não houver NPC com zona adjacente
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		Npc npc = null;
		String destino = null;
		if (contexto.possuiTabuleiro()) {
			for (Npc candidato : contexto.npcs()) {
				ZonaMaritima zona = contexto.zona(candidato.zonaId()).orElse(null);
				if (zona != null && !zona.adjacentes().isEmpty()) {
					npc = candidato;
					destino = zona.adjacentes().get(0);
					break;
				}
			}
		}
		if (npc == null || destino == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Ele foi por ali exige um NPC com zona adjacente");
		}
		String origem = npc.zonaId();
		contexto.moverNpc(npc, destino);
		return new ResultadoEfeitoGloria(false,
				"Ele foi por ali: NPC " + npc.id() + " movido de " + origem + " para " + destino,
				ObjetoJson.builder().put("npc", npc.id()).put("origem", origem).put("destino", destino).build());
	}
}
