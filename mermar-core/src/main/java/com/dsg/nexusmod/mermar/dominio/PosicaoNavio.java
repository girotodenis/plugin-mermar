package com.dsg.nexusmod.mermar.dominio;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Posição pública de uma embarcação. Estar no porto e estar no mar da mesma
 * zona são posições distintas (regras, seção 2.1).
 */
public record PosicaoNavio(String zonaId, String portoId, String local) {

	public static final String LOCAL_PORTO = "PORTO";
	public static final String LOCAL_MAR = "MAR";

	public PosicaoNavio {
		zonaId = zonaId == null ? "" : zonaId.trim();
		portoId = portoId == null ? "" : portoId.trim();
		// Local ausente assume PORTO; estar no porto exige portoId e no mar exige zonaId.
		local = local == null || local.isBlank() ? LOCAL_PORTO : local.trim();
		if (!LOCAL_PORTO.equals(local) && !LOCAL_MAR.equals(local)) {
			throw new IllegalArgumentException("Local de posição inválido: " + local);
		}
		if (LOCAL_PORTO.equals(local) && portoId.isEmpty()) {
			throw new IllegalArgumentException("Posição em porto exige o porto");
		}
		if (LOCAL_MAR.equals(local) && zonaId.isEmpty()) {
			throw new IllegalArgumentException("Posição no mar exige a zona");
		}
	}

	/** Cria a posição de embarcação atracada no porto informado. */
	public static PosicaoNavio emPorto(String zonaId, String portoId) {
		return new PosicaoNavio(zonaId, portoId, LOCAL_PORTO);
	}

	/** Cria a posição de embarcação no mar da zona informada. */
	public static PosicaoNavio noMar(String zonaId) {
		return new PosicaoNavio(zonaId, "", LOCAL_MAR);
	}

	/** Indica se a embarcação está atracada em porto. */
	public boolean emPorto() {
		return LOCAL_PORTO.equals(local);
	}

	/** Serializa a posição com zona, porto, local e flag lógica {@code emPorto}. */
	public ObjetoJson paraJson() {
		return ObjetoJson.builder()
				.put("zona", zonaId)
				.put("porto", portoId)
				.put("local", local)
				.put("emPorto", emPorto())
				.build();
	}
}
