package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

public enum NpcEntrada implements EfeitoEvento {
	INSTANCIA;

	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		Optional<EntradaNpc> entradaOpt = evento.entradaNpc();
		if (entradaOpt.isEmpty()) {
			return new ResultadoEfeito(false, true,
					"Carta de NPC " + evento.id() + " sem dados de entrada confirmados");
		}
		EntradaNpc entrada = entradaOpt.get();
		if (entrada.zonaId().isBlank()) {
			return new ResultadoEfeito(false, false,
					"Carta de NPC " + evento.id() + " sem zona de entrada");
		}
		if (contexto.zonaNaoConfirmadaNoTabuleiro(entrada.zonaId())) {
			return new ResultadoEfeito(false, false,
					"Zona de entrada do NPC não confirmada no tabuleiro: " + entrada.zonaId());
		}
		int rodadaEntrada = entrada.rodada() <= 0 ? contexto.rodadaAtual() : entrada.rodada();
		contexto.agendarEntradaNpc(rodadaEntrada, entrada);
		return new ResultadoEfeito(true, false,
				"NPC " + entrada.id() + " agendado para o final da rodada " + rodadaEntrada
						+ " em " + entrada.zonaId());
	}
}
