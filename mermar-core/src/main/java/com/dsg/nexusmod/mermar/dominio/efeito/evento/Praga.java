package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

public enum Praga implements EfeitoEvento {
	INSTANCIA;

	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		int quantidade = evento.parametroInteiro("fichas", 4);
		if (!contexto.possuiPreparacao() || quantidade <= 0) {
			return new ResultadoEfeito(false, false, "Fichas de demanda insuficientes para Praga");
		}
		List<Ficha> fichas = contexto.retirarFichasDemandaReserva(quantidade);
		if (fichas.size() < quantidade) {
			return new ResultadoEfeito(false, false, "Fichas de demanda insuficientes para Praga");
		}
		contexto.registrarDemandasPraga(evento.id(), fichas);
		return new ResultadoEfeito(true, false,
				"Praga: " + fichas.size()
						+ " fichas de demanda sorteadas; portos correspondentes inacessíveis até o fim da rodada");
	}
}
