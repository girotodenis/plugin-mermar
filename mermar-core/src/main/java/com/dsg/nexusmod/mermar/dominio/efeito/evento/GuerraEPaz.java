package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

public enum GuerraEPaz implements EfeitoEvento {
	INSTANCIA;

	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		if (contexto.possuiGuerraAtiva()) {
			contexto.encerrarGuerras();
			return new ResultadoEfeito(true, false, "Guerra encerrada; embarcações navais voltam a fragatas");
		}
		List<Nacao> conhecidas = new ArrayList<>(List.of(Nacao.ESPANHA, Nacao.INGLATERRA, Nacao.FRANCA,
				Nacao.HOLANDA));
		Nacao primeira = conhecidas.remove(contexto.proximoInt(conhecidas.size()));
		Nacao segunda = conhecidas.remove(contexto.proximoInt(conhecidas.size()));
		contexto.definirGuerra(primeira, segunda);
		return new ResultadoEfeito(true, false,
				"Guerra declarada entre " + primeira.name() + " e " + segunda.name()
						+ "; fragatas navais das nações envolvidas viram Man-o-Wars");
	}
}
