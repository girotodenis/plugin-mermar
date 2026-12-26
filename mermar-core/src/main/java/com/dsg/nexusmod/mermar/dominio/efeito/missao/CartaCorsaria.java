package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum CartaCorsaria implements EfeitoMissao {
	HOLANDA(Nacao.HOLANDA),
	FRANCA(Nacao.FRANCA),
	ESPANHA(Nacao.ESPANHA),
	INGLATERRA(Nacao.INGLATERRA);

	private final Nacao nacao;

	CartaCorsaria(Nacao nacao) {
		this.nacao = nacao;
	}

	@Override
	public Nacao nacaoCorsaria() {
		return nacao;
	}

	@Override
	public int bonusAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return nacao != null && nacionalidade != nacao ? missao.parametroInteiro("bonus-ouro", 0) : 0;
	}
}
