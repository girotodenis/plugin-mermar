package com.dsg.nexusmod.mermar.aplicacao.fluxo;

/**
 * Opção disponível em uma etapa de decisão/seleção do fluxo. Rótulo vazio
 * assume o próprio id; opção indisponível carrega o código do motivo (ex.:
 * {@code NAO_E_MINHA_DECISAO}, {@code PARTIDA_ENCERRADA}).
 */
public record OpcaoFluxo(String id, String rotulo, boolean disponivel, String motivoIndisponivel) {

	public OpcaoFluxo {
		id = id == null ? "" : id;
		rotulo = rotulo == null || rotulo.isBlank() ? id : rotulo;
		motivoIndisponivel = motivoIndisponivel == null ? "" : motivoIndisponivel;
	}

	/** Opção habilitada com rótulo igual ao id. */
	public static OpcaoFluxo disponivel(String id) {
		return new OpcaoFluxo(id, id, true, "");
	}

	/** Opção desabilitada com motivo (o rótulo assume o id). */
	public static OpcaoFluxo indisponivel(String id, String motivo) {
		return new OpcaoFluxo(id, id, false, motivo);
	}
}
