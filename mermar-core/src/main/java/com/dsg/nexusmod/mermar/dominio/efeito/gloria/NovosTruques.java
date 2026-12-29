package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code NOVOS_TRUQUES}.
 *
 * <p>Exige preparação com baralho de glória. Embaralha o descarte de glória,
 * compra até 2 cartas GLÓRIA e as adiciona à mão do jogador. Sinaliza
 * {@code devolverCartaAoBaralho=true} para que o fluxo externo devolva esta
 * carta ao baralho em vez de descartá-la. Estratégia sem estado.</p>
 */
public enum NovosTruques implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Reembaralha o descarte e compra até duas cartas de glória.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code cartasEmbaralhadas},
	 *         {@code cartasCompradas} e {@code devolverCartaAoBaralho=true}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com
	 *         {@code COMANDO_INVALIDO} sem preparação
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (!contexto.possuiPreparacao()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Novos truques exige preparação com baralho de glória");
		}
		int embaralhadas = contexto.embaralharDescarteGloria();
		int compradas = 0;
		for (int i = 0; i < 2; i++) {
			Optional<Carta> carta = contexto.comprarCarta(TipoCarta.GLORIA);
			if (carta.isEmpty()) {
				break;
			}
			contexto.adicionarCartaGloria(jogadorId, carta.get());
			compradas++;
		}
		return new ResultadoEfeitoGloria(false,
				"Novos truques: embaralhou " + embaralhadas + " carta(s) e comprou " + compradas,
				ObjetoJson.builder().put("cartasEmbaralhadas", BigDecimal.valueOf(embaralhadas))
						.put("cartasCompradas", BigDecimal.valueOf(compradas))
						.put("devolverCartaAoBaralho", true).build());
	}
}
