package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code TIRO_FROUXO} com capacidade de ataque mercante.
 *
 * <p>Na janela de ícones do ataque mercante cancela um impacto pendente
 * ({@link TipoCancelamento#IMPACTO}). Na resolução direta cancela o primeiro
 * impacto pendente do jogador. Estratégia sem estado.</p>
 */
public enum TiroFrouxo implements EfeitoGloria, EfeitoAtaqueMercante {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de impacto do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.IMPACTO;
	}

	/**
	 * Cancela um impacto pendente do jogador.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code impactosCancelados}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int cancelados = contexto.cancelarImpactoPendente(jogadorId);
		return new ResultadoEfeitoGloria(false,
				"Tiro frouxo: " + cancelados + " impacto(s) cancelado(s)",
				ObjetoJson.builder().put("impactosCancelados", BigDecimal.valueOf(cancelados)).build());
	}
}
