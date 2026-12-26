package com.dsg.nexusmod.mermar.aplicacao.fluxo;

/** Opção disponível em uma etapa de decisão/seleção do fluxo. */
public record OpcaoFluxo(String id, String rotulo, boolean disponivel, String motivoIndisponivel) {

	public OpcaoFluxo {
		id = id == null ? "" : id;
		rotulo = rotulo == null || rotulo.isBlank() ? id : rotulo;
		motivoIndisponivel = motivoIndisponivel == null ? "" : motivoIndisponivel;
	}

	public static OpcaoFluxo disponivel(String id) {
		return new OpcaoFluxo(id, id, true, "");
	}

	public static OpcaoFluxo indisponivel(String id, String motivo) {
		return new OpcaoFluxo(id, id, false, motivo);
	}
}
