package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum IntimidarEstaleiro implements EfeitoMissao {
	INSTANCIA;

	@Override
	public Optional<BeneficioCompraModificacao> beneficioCompraModificacao(ContextoEfeitoMissao contexto,
			String jogadorId) {
		if (contexto.possuiBeneficioMissao(jogadorId, EfeitoCarta.INTIMIDAR_ESTALEIRO)) {
			return Optional.of(new BeneficioCompraModificacao(1, EfeitoCarta.INTIMIDAR_ESTALEIRO));
		}
		return Optional.empty();
	}

	@Override
	public boolean concluirForaDoPorto() {
		return true;
	}

	@Override
	public Nacao aposTesteConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		contexto.adicionarRecompensa(jogadorId, Nacao.ESPANHA, 1, "MISSAO:" + missao.id());
		return Nacao.ESPANHA;
	}

	@Override
	public String aoConcluirConclusaoForaDoPorto(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		contexto.ativarBeneficioMissao(jogadorId, EfeitoCarta.INTIMIDAR_ESTALEIRO);
		return EfeitoCarta.INTIMIDAR_ESTALEIRO;
	}
}
