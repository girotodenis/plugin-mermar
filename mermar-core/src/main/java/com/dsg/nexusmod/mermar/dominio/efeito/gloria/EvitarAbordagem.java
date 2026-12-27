package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoEvitarAbordagem;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code EVITAR_ABORDAGEM} (CARTA-GLORIA-32).
 *
 * <p>No combate naval, ao fim da rodada em que o oponente obtém sucesso em
 * abordar, oferece ao alvo cancelar a abordagem e manter o combate naval, salvo
 * quando o abordador usou Ganchos (declarado por
 * {@link #impedidoPorGanchosDoAbordador()}). No ataque mercante cancela um
 * ícone de fuga ({@link TipoCancelamento#FUGA}) na janela de ícones. O uso
 * direto é rejeitado. Estratégia sem estado.</p>
 */
public enum EvitarAbordagem implements EfeitoGloria, EfeitoAtaqueMercante, EfeitoEvitarAbordagem {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de fuga do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.FUGA;
	}

	/**
	 * A carta reage à abordagem bem-sucedida no combate naval.
	 */
	@Override
	public boolean podeEvitarAbordagemEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_NAVAL;
	}

	/**
	 * O texto "salvo com ganchos": o uso de Ganchos pelo abordador impede a
	 * carta.
	 */
	@Override
	public boolean impedidoPorGanchosDoAbordador() {
		return true;
	}

	/**
	 * Rejeita o uso direto da carta: no combate naval ela é usada pela janela
	 * reativa à abordagem bem-sucedida e no ataque mercante pela janela de
	 * ícones.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return nunca retorna; sempre lança rejeição de janela
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		ContextoUso uso = contexto.contextoUso();
		if (uso == ContextoUso.COMBATE_NAVAL || uso == ContextoUso.COMBATE_TRIPULACAO) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Evitar abordagem deve ser usada na janela reativa à abordagem bem-sucedida do oponente");
		}
		if (uso == ContextoUso.ATAQUE_MERCANTE) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Evitar abordagem deve ser usada na janela de ícones do ataque mercante");
		}
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				"Evitar abordagem só pode ser usada em combate naval ou ataque mercante");
	}
}
