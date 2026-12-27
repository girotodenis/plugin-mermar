package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code EVITAR_ABORDAGEM} com capacidade de ataque mercante.
 *
 * <p>Na janela de ícones do ataque mercante, cancela uma fuga pendente
 * ({@link TipoCancelamento#FUGA}); quando a fuga pendente é zero, a opção nem é
 * oferecida ao jogador. A resolução direta apenas sinaliza
 * {@code abordagemEvitada=true}, sem mutar estado. Estratégia sem estado.</p>
 */
public enum EvitarAbordagem implements EfeitoGloria, EfeitoAtaqueMercante {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de fuga do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.FUGA;
	}

	/**
	 * Aplica o efeito informativo de abordagem evitada.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code abordagemEvitada=true}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		return new ResultadoEfeitoGloria(false, "Evitar abordagem: abordagem oponente cancelada",
				ObjetoJson.builder().put("abordagemEvitada", true).build());
	}
}
