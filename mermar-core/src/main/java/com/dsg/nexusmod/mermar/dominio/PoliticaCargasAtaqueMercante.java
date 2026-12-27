package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Ponto único de decisão do IM-18: quais cargas restantes do ataque mercante
 * são guardadas quando excedem a capacidade livre. O padrão determinístico
 * (ordem das cartas) permanece até a confirmação da escolha manual.
 */
public enum PoliticaCargasAtaqueMercante {
	/** Mantém automaticamente as primeiras cargas na ordem da carta. */
	MANTER_PRIMEIRAS_NA_ORDEM(false),
	/** Exige seleção manual das cargas a manter (regra pendente de confirmação). */
	ESCOLHA_MANUAL(true);

	public static final PoliticaCargasAtaqueMercante PADRAO = MANTER_PRIMEIRAS_NA_ORDEM;

	private final boolean exigeEscolhaManual;

	PoliticaCargasAtaqueMercante(boolean exigeEscolhaManual) {
		this.exigeEscolhaManual = exigeEscolhaManual;
	}

	/** Indica se a política exige que o jogador escolha manualmente as cargas. */
	public boolean exigeEscolhaManual() {
		return exigeEscolhaManual;
	}

	/**
	 * Calcula os índices das cargas mantidas: {@code limite = min(total, espaço livre)}.
	 * Na escolha manual, a seleção deve conter exatamente {@code limite} índices
	 * válidos e distintos; sem seleção, a decisão permanece pendente.
	 *
	 * @throws IllegalStateException quando falta a escolha manual (IM-18)
	 * @throws IllegalArgumentException quando a seleção contém índice inválido ou repetido
	 */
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
