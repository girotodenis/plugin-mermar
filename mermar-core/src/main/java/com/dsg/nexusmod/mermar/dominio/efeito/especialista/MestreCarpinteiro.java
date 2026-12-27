package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.List;
import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

public enum MestreCarpinteiro implements ReparoFimDeTurnoEspecialista {
	INSTANCIA;

	private static final String PENDENCIA_REPETICAO_NAVEGACAO = "efeito-impresso-repeticao-navegacao";
	private static final List<LocalImpacto> LOCAIS = List.of(LocalImpacto.CASCO, LocalImpacto.CARGA,
			LocalImpacto.MASTROS);

	@Override
	public boolean repararFimDeTurno(ContextoEspecialista contexto, String jogadorId, Especialista especialista) {
		if (!especialista.efeitoProvisorioAplicavel()
				|| especialista.possuiPendencia(PENDENCIA_REPETICAO_NAVEGACAO)) {
			return false;
		}
		for (LocalImpacto local : LOCAIS) {
			if (contexto.dano(jogadorId, local) <= 0) {
				continue;
			}
			contexto.aplicarDano(jogadorId, local, -1);
			String detalhe = "Carpinteiro " + especialista.id() + " reparou 1 impacto em "
					+ local.name().toLowerCase(Locale.ROOT) + " ao fim do turno";
			contexto.registrarEventoPublico(jogadorId, "ESPECIALISTA", detalhe);
			contexto.registrarMensagemPrivada(jogadorId, detalhe);
			contexto.incrementarVersao();
			return true;
		}
		return false;
	}
}
