package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

public enum Tempestade implements EfeitoEvento {
	INSTANCIA;

	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		int intensidade = evento.parametroInteiro("intensidade", 0);
		if (intensidade <= 0) {
			return new ResultadoEfeito(false, false,
					"Tempestade sem intensidade confirmada (parâmetro 'intensidade')");
		}
		return new ResultadoEfeito(true, false,
				"Tempestade intensidade " + intensidade + " ativa até o fim da rodada");
	}
}
