package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

public interface EfeitoRumor {

	ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor);

	/** Sobrecarga tipada (D-022); delega ao contrato String das estratégias (D-011). */
	default ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, JogadorId jogadorId, Rumor rumor) {
		return aplicar(contexto, jogadorId.value(), rumor);
	}

	default String aplicarEscolha(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		throw new UnsupportedOperationException(
				"Efeito de rumor sem escolha pendente: " + rumor.efeitoCodigo());
	}

	/** Sobrecarga tipada (D-022); delega ao contrato String das estratégias (D-011). */
	default String aplicarEscolha(ContextoEfeitoRumor contexto, JogadorId jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		return aplicarEscolha(contexto, jogadorId.value(), rumor, opcao, dados);
	}
}
