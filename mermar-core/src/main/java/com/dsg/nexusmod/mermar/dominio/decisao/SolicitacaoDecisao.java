package com.dsg.nexusmod.mermar.dominio.decisao;

import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Partida.DecisaoPendente;

/**
 * Estado interno de uma decisão em aberto no agregado: a decisão serializável,
 * a continuação e validação associadas e o comportamento posterior à resolução.
 */
public record SolicitacaoDecisao(DecisaoPendente decisao, ContinuacaoDecisao continuacao,
		ValidadorDecisao validador, AposResolver aposResolver) {

	public SolicitacaoDecisao {
		Objects.requireNonNull(decisao, "decisão pendente é obrigatória");
		// Continuar/validar/pós-resolver são opcionais: ausência vira o no-op correspondente.
		continuacao = Objects.requireNonNullElse(continuacao, ContinuacaoDecisao.NENHUMA);
		validador = Objects.requireNonNullElse(validador, ValidadorDecisao.NENHUM);
		aposResolver = Objects.requireNonNullElse(aposResolver, AposResolver.NENHUM);
	}

	/**
	 * Cria uma solicitação sem continuação, validador nem comportamento
	 * pós-resolução.
	 *
	 * @param decisao decisão pendente, obrigatória
	 * @return solicitação com os três componentes em no-op
	 * @throws NullPointerException se {@code decisao} for nula
	 */
	public static SolicitacaoDecisao semContinuacao(DecisaoPendente decisao) {
		return new SolicitacaoDecisao(decisao, ContinuacaoDecisao.NENHUMA, ValidadorDecisao.NENHUM,
				AposResolver.NENHUM);
	}
}
