package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReacaoImpacto;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code TIRO_FROUXO} (CARTA-GLORIA-31).
 *
 * <p>No combate naval, ao receber dano de canhão, reage ao impacto que está
 * sendo resolvido: cancela o impacto no alvo e o reflete ao atacante, no mesmo
 * local. A exceção de Canhões giratórios do atacante é declarada por
 * {@link #modificacoesAtacanteImpeditivas()} e verificada pelo orquestrador.
 * No ataque mercante cancela um ícone de impacto ({@link TipoCancelamento#IMPACTO}).
 * O uso direto da carta fora dessas janelas é rejeitado. Estratégia sem
 * estado.</p>
 */
public enum TiroFrouxo implements EfeitoGloria, EfeitoAtaqueMercante, EfeitoReacaoImpacto {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de impacto do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.IMPACTO;
	}

	/**
	 * A carta reage ao impacto de canhão refletindo-o ao atacante.
	 */
	@Override
	public Set<Tipo> tiposReacao() {
		return Set.of(Tipo.REFLETIR);
	}

	/**
	 * Pode reagir a qualquer impacto de canhão do combate naval.
	 */
	@Override
	public boolean podeReagirEm(LocalImpacto local, ContextoUso contexto) {
		return local != null && contexto == ContextoUso.COMBATE_NAVAL;
	}

	/**
	 * O atacante com Canhões giratórios impede a reação.
	 */
	@Override
	public Set<TipoModificacao> modificacoesAtacanteImpeditivas() {
		return Set.of(TipoModificacao.CANHOES_GIRATORIOS);
	}

	/**
	 * Rejeita o uso direto da carta: no combate naval ela é usada pela janela
	 * reativa ao receber dano de canhão e no ataque mercante pela janela de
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
		if (uso == ContextoUso.COMBATE_NAVAL) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Tiro frouxo deve ser usado na janela reativa ao receber dano de canhão no combate naval");
		}
		if (uso == ContextoUso.ATAQUE_MERCANTE) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Tiro frouxo deve ser usado na janela de ícones do ataque mercante");
		}
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				"Tiro frouxo só pode ser usado em combate naval ou ataque mercante");
	}
}
