package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

public interface EfeitoGloria extends RegistroEfeitos.EstrategiaEfeito {

	ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia, Gloria gloria);

	/** Sobrecarga tipada (D-022); delega ao contrato String das estratégias. */
	default ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, JogadorId jogadorId, long sequencia,
			Gloria gloria) {
		return aplicar(contexto, jogadorId.value(), sequencia, gloria);
	}

	default String aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		throw new UnsupportedOperationException(
				"Efeito de glória sem escolha pendente: " + gloria.efeitoCodigo());
	}

	/** Sobrecarga tipada (D-022); delega ao contrato String das estratégias. */
	default String aplicarEscolha(ContextoEfeitoGloria contexto, JogadorId jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		return aplicarEscolha(contexto, jogadorId.value(), gloria, opcao, dados);
	}
}
