package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code SUBORNO_NO_MAR}.
 *
 * <p>Paga 5 ouros do jogador para evitar a batalha corrente. Exige saldo
 * suficiente no ouro do jogador. Estratégia sem estado.</p>
 */
public enum SubornoNoMar implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Debita 5 ouros do jogador.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code custo=5} e
	 *         {@code batalhaEvitada=true}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com
	 *         {@code OURO_INSUFICIENTE} se o jogador tiver menos de 5 ouros
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int ouro = contexto.ouroDe(jogadorId);
		if (ouro < 5) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Suborno no mar exige 5 ouros");
		}
		contexto.definirOuro(jogadorId, ouro - 5);
		return new ResultadoEfeitoGloria(false, "Suborno no mar: pagou 5 ouros para evitar a batalha",
				ObjetoJson.builder().put("custo", BigDecimal.valueOf(5)).put("batalhaEvitada", true).build());
	}
}
