package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Ponto único de decisão do IM-18: quais cargas restantes do ataque mercante
 * são guardadas quando excedem a capacidade livre. O padrão determinístico
 * (ordem das cartas) permanece até a confirmação da escolha manual.
 */
public enum PoliticaCargasAtaqueMercante {
	MANTER_PRIMEIRAS_NA_ORDEM(false),
	ESCOLHA_MANUAL(true);

	public static final PoliticaCargasAtaqueMercante PADRAO = MANTER_PRIMEIRAS_NA_ORDEM;

	private final boolean exigeEscolhaManual;

	PoliticaCargasAtaqueMercante(boolean exigeEscolhaManual) {
		this.exigeEscolhaManual = exigeEscolhaManual;
	}

	public boolean exigeEscolhaManual() {
		return exigeEscolhaManual;
	}

	public List<Integer> indicesMantidos(int total, int espacoLivre, List<Integer> escolhaManual) {
		int limite = Math.max(0, Math.min(total, espacoLivre));
		if (!exigeEscolhaManual) {
			List<Integer> mantidos = new ArrayList<>(limite);
			for (int i = 0; i < limite; i++) {
				mantidos.add(i);
			}
			return List.copyOf(mantidos);
		}
		if (escolhaManual == null || escolhaManual.size() != limite) {
			throw new IllegalStateException(
					"Escolha manual das cargas excedentes do ataque mercante pendente de decisão (IM-18)");
		}
		List<Integer> mantidos = new ArrayList<>(limite);
		for (Integer indice : escolhaManual) {
			if (indice == null || indice < 0 || indice >= total || mantidos.contains(indice)) {
				throw new IllegalArgumentException("Seleção manual de carga do ataque inválida: " + indice);
			}
			mantidos.add(indice);
		}
		return List.copyOf(mantidos);
	}
}
