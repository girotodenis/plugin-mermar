package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

public enum DuasCartasGloriaSemLimiteMao
		implements LimiteMaoGloriaHabilidade, CartasGloriaIniciaisHabilidade {
	INSTANCIA;

	@Override
	public int limiteMao(HabilidadeCapitao habilidade, int limitePadrao) {
		String limite = habilidade.parametro("limiteMao");
		if (limite == null || limite.equalsIgnoreCase("sem-limite")) {
			return Integer.MAX_VALUE;
		}
		try {
			return Math.max(limitePadrao, Integer.parseInt(limite.trim()));
		} catch (NumberFormatException e) {
			return Integer.MAX_VALUE;
		}
	}

	@Override
	public int cartasGloriaIniciais(HabilidadeCapitao habilidade) {
		return Math.max(1, habilidade.parametroInteiro("cartasGloriaIniciais", 2));
	}
}
