package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;

public interface EfeitoMissao {

	default void validarConclusao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}

	default ResultadoEfeito concluir(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		return new ResultadoEfeito(true, false, "");
	}

	default Nacao nacaoCorsaria() {
		return null;
	}

	default void aoExpirarPrazo(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
	}
}
