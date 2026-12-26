package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

public enum CombateTesouro implements EfeitoRumor {
	ILHA_DO_TESOURO("Ilha do tesouro"),
	TESOURO_INDIANO("Tesouro indiano");

	private final String nome;

	CombateTesouro(String nome) {
		this.nome = nome;
	}

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		Tripulacao combate = contexto.iniciarCombateTripulacao(jogadorId, "RUMOR:" + rumor.id(),
				rumor.parametroInteiro("adversario-tripulacao", 0),
				rumor.parametroInteiro("adversario-lideranca", 0));
		if (contexto.capitaoMorto(jogadorId)) {
			return new ResultadoEfeitoRumor(false,
					nome + ": derrota no combate de tripulação; capitão morreu", 0);
		}
		if (jogadorId.equals(combate.vencedorId())) {
			RumorApoio.concederOuro(contexto, jogadorId, rumor.recompensaOuro());
			return new ResultadoEfeitoRumor(false,
					nome + ": vitória no combate de tripulação; " + rumor.recompensaOuro()
							+ " ouros recebidos",
					rumor.recompensaOuro());
		}
		return new ResultadoEfeitoRumor(false,
				nome + ": combate de tripulação sem vitória (" + combate.desfecho().name() + ")", 0);
	}
}
