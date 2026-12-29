package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "O estoque pirata": cria (ou reposiciona para a zona marítima do porto
 * do local) o NPC "Alerta Pirata", que rastreia o jogador ao sair do porto,
 * inclusive jogadores piratas. O {@code recompensaOuro} da carta é creditado
 * automaticamente pelo fluxo de resolução.
 *
 * <p>Quando o NPC já existe, movê-lo registra o evento público
 * {@code NPC_MOVIMENTO} e incrementa a versão da partida; na criação não há
 * evento de movimento.</p>
 */
public enum OEstoquePirata implements EfeitoRumor {
	INSTANCIA;

	private static final String NPC_ALERTA_PIRATA = "ALERTA-PIRATA";

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		String zona = contexto.zonaDoPorto(rumor.local());
		Npc alerta = contexto.npcPorId(NPC_ALERTA_PIRATA).orElse(null);
		if (alerta == null) {
			alerta = new Npc(NPC_ALERTA_PIRATA, "Alerta Pirata", CategoriaNpc.PIRATA,
					Nacao.DESCONHECIDA, TipoNavio.ESCUNA, new Pericias(2, 2, 2, 2), zona, false);
			contexto.inserirNpc(alerta);
		} else {
			contexto.moverNpc(alerta, zona);
			contexto.registrarEventoPublico(jogadorId, "NPC_MOVIMENTO",
					"NPC " + alerta.id() + " movido para " + zona);
			contexto.incrementarVersao();
		}
		return new ResultadoEfeitoRumor(false, "O estoque pirata: " + rumor.recompensaOuro()
				+ " ouros; NPC Alerta Pirata posicionado em " + zona
				+ " (ao sair do porto, rastreia o jogador mesmo sendo pirata)");
	}
}
