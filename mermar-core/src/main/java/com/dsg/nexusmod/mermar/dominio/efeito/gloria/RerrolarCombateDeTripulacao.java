package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoAtaqueMercante;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code RERROLAR_COMBATE_DE_TRIPULACAO} (CARTA-GLORIA-17/18/21).
 *
 * <p>Gatilhos e capacidades passivas:</p>
 * <ul>
 *   <li>combate de tripulação: após a rolagem de Liderança, permite repetir
 *       qualquer quantidade de dados do próprio teste ou do teste do oponente
 *       ({@link EfeitoCombate}), recalculando os sucessos e o resultado da
 *       rodada;</li>
 *   <li>ataque mercante: cancela 1 ícone de impacto na própria tripulação
 *       ({@link TipoCancelamento#IMPACTO} restrito a
 *       {@link LocalImpacto#TRIPULACAO}).</li>
 * </ul>
 * O uso direto da carta fora dessas janelas é rejeitado. Estratégia sem
 * estado.</p>
 */
public enum RerrolarCombateDeTripulacao implements EfeitoGloria, EfeitoAtaqueMercante, EfeitoCombate {
	INSTANCIA;

	/**
	 * Indica que a carta cancela um ícone de impacto do ataque mercante.
	 */
	@Override
	public TipoCancelamento tipoCancelamento() {
		return TipoCancelamento.IMPACTO;
	}

	/**
	 * Restringe o cancelamento no ataque mercante à própria tripulação
	 * (G0/D-12: cancela 1 impacto de tripulação por uso).
	 */
	@Override
	public boolean podeCancelarImpactoEm(LocalImpacto local) {
		return local == LocalImpacto.TRIPULACAO;
	}

	/**
	 * Permite rerrolar dados somente no combate de tripulação.
	 */
	@Override
	public boolean podeRerrolarEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_TRIPULACAO;
	}

	/**
	 * Permite escolher dados individuais em vez de repetir o teste inteiro.
	 */
	@Override
	public boolean repeteTodoOTeste() {
		return false;
	}

	/**
	 * Permite repetir o teste de Liderança do oponente, sujeito à imunidade do
	 * alvo (ex.: Mestre das armas).
	 */
	@Override
	public boolean permiteForcarOponente() {
		return true;
	}

	/**
	 * Rejeita o uso direto da carta: no combate de tripulação ela é usada pela
	 * janela após a rolagem de Liderança e no ataque mercante pela janela de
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
		if (uso == ContextoUso.COMBATE_TRIPULACAO) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Rerrolar combate de tripulação deve ser usado na janela após a rolagem de Liderança do combate de tripulação");
		}
		if (uso == ContextoUso.ATAQUE_MERCANTE) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Rerrolar combate de tripulação deve ser usado na janela de ícones do ataque mercante");
		}
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				"Rerrolar combate de tripulação só pode ser usado em combate de tripulação ou ataque mercante");
	}
}
