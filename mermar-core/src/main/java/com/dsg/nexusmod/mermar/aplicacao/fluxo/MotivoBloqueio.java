package com.dsg.nexusmod.mermar.aplicacao.fluxo;

/**
 * Razão neutra pela qual uma etapa ou ação está bloqueada no estado atual.
 * Códigos são estáveis para lógica/serialização (ex.: {@code TURNO_ALHEIO},
 * {@code DECISAO_PENDENTE}); descrição é legível por humanos. Código
 * nulo/vazio vira {@code "BLOQUEIO"}.
 */
public record MotivoBloqueio(String codigo, String descricao) {

	public MotivoBloqueio {
		codigo = codigo == null || codigo.isBlank() ? "BLOQUEIO" : codigo;
		descricao = descricao == null ? "" : descricao;
	}
}
