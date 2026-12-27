package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;

public enum ControlarMovimentoNavioEspanhol implements ControlarNavioEspanholHabilidade {
	INSTANCIA;

	@Override
	public boolean podeControlar(ContextoHabilidadeCapitao contexto, String jogadorId,
			HabilidadeCapitao habilidade, Npc npc) {
		if (npc == null || npc.categoria() != CategoriaNpc.NAVAL || npc.nacao() != Nacao.ESPANHA) {
			return false;
		}
		String navio = habilidade.parametro("navio");
		if (navio != null && !navio.isBlank() && !"ESPANHOL".equalsIgnoreCase(navio.trim())) {
			return false;
		}
		return contexto.recompensaDe(jogadorId, Nacao.ESPANHA) <= 0;
	}
}
