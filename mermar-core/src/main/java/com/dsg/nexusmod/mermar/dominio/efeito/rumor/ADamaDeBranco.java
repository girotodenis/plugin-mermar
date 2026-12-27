package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import java.util.EnumMap;
import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "A dama de branco": reivindica uma fragata para o jogador com o casco
 * avariado em 2 pontos e mastros, canhões e carga totalmente destruídos (valor
 * inicial de dano do tipo FRAGATA), transferindo a tripulação atual.
 */
public enum ADamaDeBranco implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		Map<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
		// Casco com 2 danos; os demais locais recebem o dano máximo inicial da fragata (destruição total).
		danos.put(LocalImpacto.CASCO, 2);
		danos.put(LocalImpacto.MASTROS, contexto.valorInicialNavio(TipoNavio.FRAGATA, LocalImpacto.MASTROS));
		danos.put(LocalImpacto.CANHOES, contexto.valorInicialNavio(TipoNavio.FRAGATA, LocalImpacto.CANHOES));
		danos.put(LocalImpacto.CARGA, contexto.valorInicialNavio(TipoNavio.FRAGATA, LocalImpacto.CARGA));
		String tipo = contexto.reivindicarNavio(jogadorId, TipoNavio.FRAGATA, danos);
		return new ResultadoEfeitoRumor(false, "A dama de branco: " + tipo
				+ " reivindicada com mastros, canhões e carga destruídos, casco com 2 danos e "
						+ "tripulação transferida");
	}
}
