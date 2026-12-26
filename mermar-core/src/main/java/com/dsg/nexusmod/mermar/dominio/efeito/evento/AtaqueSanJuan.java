package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

public enum AtaqueSanJuan implements EfeitoEvento {
	INSTANCIA;

	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		String portoId = portoDoEvento(evento);
		Porto porto = portoId == null ? null : contexto.porto(portoId).orElse(null);
		if (portoId == null || porto == null) {
			return new ResultadoEfeito(false, false,
					"Porto do evento de San Juan não confirmado no mapa: " + portoId);
		}
		List<Nacao> candidatas = new ArrayList<>(List.of(Nacao.INGLATERRA, Nacao.FRANCA, Nacao.HOLANDA));
		Nacao escolhida = candidatas.get(contexto.proximoInt(candidatas.size()));
		contexto.guardarNacaoPortoAnterior(evento.id(), porto.nacao());
		contexto.definirNacaoPorto(portoId, escolhida);
		return new ResultadoEfeito(true, false,
				"Porto " + portoId + " passa a " + escolhida.name() + " até o fim do efeito");
	}

	private static String portoDoEvento(Evento evento) {
		String porto = evento.parametro("porto");
		if (porto == null || porto.isBlank()) {
			porto = evento.local();
		}
		return porto == null || porto.isBlank() ? null : porto.trim();
	}
}
