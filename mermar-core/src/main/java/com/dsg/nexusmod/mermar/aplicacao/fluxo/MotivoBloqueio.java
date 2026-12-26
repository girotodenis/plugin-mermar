package com.dsg.nexusmod.mermar.aplicacao.fluxo;

/** Razão neutra pela qual uma etapa ou ação está bloqueada no estado atual. */
public record MotivoBloqueio(String codigo, String descricao) {

	public MotivoBloqueio {
		codigo = codigo == null || codigo.isBlank() ? "BLOQUEIO" : codigo;
		descricao = descricao == null ? "" : descricao;
	}
}
