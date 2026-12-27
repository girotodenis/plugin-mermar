package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code DIARIO_DO_CAPITAO}.
 *
 * <p>Desloca o primeiro navio NPC de categoria {@code NAVAL} que esteja em uma
 * zona com zona adjacente para a primeira zona adjacente disponível. Exige
 * tabuleiro e ao menos um NPC naval elegível. Estratégia sem estado.</p>
 */
public enum DiarioDoCapitao implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Move o primeiro NPC naval elegível para a primeira zona adjacente.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code npc}, {@code origem} e
	 *         {@code destino}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code ALVO_INVALIDO} se não houver navio naval no tabuleiro
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		Npc naval = null;
		String destino = null;
		if (contexto.possuiTabuleiro()) {
			for (Npc npc : contexto.npcs()) {
				if (npc.categoria() != CategoriaNpc.NAVAL) {
					continue;
				}
				ZonaMaritima zona = contexto.zona(npc.zonaId()).orElse(null);
				if (zona != null && !zona.adjacentes().isEmpty()) {
					naval = npc;
					destino = zona.adjacentes().get(0);
					break;
				}
			}
		}
		if (naval == null || destino == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Diário do capitão exige um navio naval no tabuleiro");
		}
		String origem = naval.zonaId();
		contexto.moverNpc(naval, destino);
		return new ResultadoEfeitoGloria(false,
				"Diário do capitão: " + naval.id() + " moveu de " + origem + " para " + destino,
				ObjetoJson.builder().put("npc", naval.id()).put("origem", origem).put("destino", destino).build());
	}
}
