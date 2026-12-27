package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAjusteSucessosNavegacao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code RAJADA_DE_VENTO} (CARTA-GLORIA-34).
 *
 * <p>No combate naval, depois da disputa de Navegação em que alguém declarou
 * fuga, oferece ao dono da carta adicionar 1 sucesso próprio ou remover 1
 * sucesso do oponente, reavaliando o desfecho da rodada e consumindo a carta
 * ao confirmar. No ataque mercante cancela um ícone de fuga
 * ({@link TipoCancelamento#FUGA}) na janela de ícones. O uso direto da carta
 * fora dessas janelas é rejeitado. Estratégia sem estado.</p>
 */
public enum RajadaDeVento implements EfeitoGloria, EfeitoAtaqueMercante, EfeitoAjusteSucessosNavegacao {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de fuga do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.FUGA;
	}

	/**
	 * A carta oferece os dois ajustes de sucessos da disputa de Navegação.
	 */
	@Override
	public Set<TipoAjuste> tiposAjuste() {
		return Collections.unmodifiableSet(EnumSet.allOf(TipoAjuste.class));
	}

	/**
	 * O ajuste de sucessos vale somente no combate naval.
	 */
	@Override
	public boolean podeAjustarEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_NAVAL;
	}

	/**
	 * Rejeita o uso direto da carta: no combate naval ela é usada pela janela
	 * reativa à disputa de Navegação com fuga e no ataque mercante pela janela
	 * de ícones.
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
		if (uso == ContextoUso.COMBATE_NAVAL) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Rajada de vento deve ser usada na janela após a disputa de Navegação em que alguém fugiu");
		}
		if (uso == ContextoUso.ATAQUE_MERCANTE) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Rajada de vento deve ser usada na janela de ícones do ataque mercante");
		}
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				"Rajada de vento só pode ser usada em combate naval ou ataque mercante");
	}
}
