package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Fraude suja" ({@code FRAUDE_SUJA}): combate de tripulação em Port
 * Royal (P09).
 *
 * <p>Estratégia sem estado. Na reivindicação exige ao menos 12 ouros (valor
 * fixo do código, não descontado) antes do teste de Influência; vencer o
 * combate de tripulação remove 1 nível de recompensa da {@code INGLATERRA} e
 * conclui a missão, pagando 10 ouros do catálogo. Estatísticas do adversário e
 * empate permanecem pendências de catálogo.</p>
 */
public enum FraudeSuja implements EfeitoMissao {
	INSTANCIA;

	/**
	 * Exige ao menos 12 ouros para reivindicar a missão; o valor não é
	 * debitado.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que reivindica
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missaoId id da missão
	 * @param missao missão reivindicada
	 * @throws RegraJogoException com {@code OURO_INSUFICIENTE} quando o jogador
	 *         tem menos de 12 ouros
	 */
	@Override
	public void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
		if (contexto.ouroDe(jogadorId) < 12) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Fraude suja exige ao menos 12 ouros para reivindicar a missão " + missaoId);
		}
	}

	/**
	 * Ao vencer o combate de tripulação, remove 1 nível de recompensa da
	 * {@code INGLATERRA} do jogador.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId vencedor do combate
	 * @param missao missão do jogador
	 */
	@Override
	public void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		contexto.removerRecompensa(jogadorId, Nacao.INGLATERRA, 1);
	}
}
