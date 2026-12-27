package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Ponto único de decisão do IM-06: descarte do excedente de carga ao sair do
 * porto. O padrão determinístico (primeiras cartas) permanece até a confirmação
 * da regra de escolha manual.
 */
public enum PoliticaDescarteCarga {
	/** Descarta automaticamente as últimas cartas, mantendo as primeiras. */
	AUTOMATICO_MANTEM_PRIMEIRAS(false),
	/** Exige que o jogador escolha manualmente o que manter. */
	ESCOLHA_MANUAL(true);

	public static final PoliticaDescarteCarga PADRAO = AUTOMATICO_MANTEM_PRIMEIRAS;

	private final boolean exigeEscolhaManual;

	PoliticaDescarteCarga(boolean exigeEscolhaManual) {
		this.exigeEscolhaManual = exigeEscolhaManual;
	}

	/** Indica se a política exige seleção manual do jogador. */
	public boolean exigeEscolhaManual() {
		return exigeEscolhaManual;
	}

	/**
	 * Índices mantidos após limitar a capacidade. Em escolha manual é obrigatório
	 * informar a seleção do jogador; sem ela a decisão permanece bloqueada.
	 */
	public List<Integer> indicesMantidos(int total, int capacidade, List<Integer> escolhaManual) {
		int limite = Math.max(0, Math.min(total, capacidade));
		if (!exigeEscolhaManual) {
			List<Integer> mantidos = new ArrayList<>(limite);
			for (int i = 0; i < limite; i++) {
				mantidos.add(i);
			}
			return List.copyOf(mantidos);
		}
		if (escolhaManual == null || escolhaManual.size() != limite) {
			throw new IllegalStateException(
					"Descarte manual de carga exige seleção explícita do jogador (IM-06 pendente)");
		}
		List<Integer> mantidos = new ArrayList<>(limite);
		for (Integer indice : escolhaManual) {
			if (indice == null || indice < 0 || indice >= total || mantidos.contains(indice)) {
				throw new IllegalArgumentException("Seleção manual de carga inválida: " + indice);
			}
			mantidos.add(indice);
		}
		return List.copyOf(mantidos);
	}
}
