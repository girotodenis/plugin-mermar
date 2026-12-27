package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code REPAROS_EMERGENCIAIS} com capacidade de ataque mercante.
 *
 * <p>Na janela de ícones do ataque mercante cancela um impacto pendente
 * ({@link TipoCancelamento#IMPACTO}). Na resolução direta, cancela o primeiro
 * impacto pendente fora da tripulação; se nenhum for cancelado, repara 1 ponto
 * de dano do jogador (ordem {@code CASCO}, {@code CARGA}, {@code MASTROS},
 * {@code CANHOES}, {@code TRIPULACAO}). Estratégia sem estado.</p>
 */
public enum ReparosEmergenciais implements EfeitoGloria, EfeitoAtaqueMercante {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de impacto do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.IMPACTO;
	}

	/**
	 * Cancela um impacto pendente fora da tripulação ou repara 1 ponto de dano.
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
		int cancelados = contexto.cancelarImpactoPendenteForaTripulacao(jogadorId);
		if (cancelados == 0) {
			cancelados = contexto.repararDanosJogador(jogadorId, 1);
		}
		return new ResultadoEfeitoGloria(false,
				"Reparos emergenciais: " + cancelados + " impacto(s) cancelado(s)/reparado(s)",
				ObjetoJson.builder().put("impactosCancelados", BigDecimal.valueOf(cancelados)).build());
	}
}
