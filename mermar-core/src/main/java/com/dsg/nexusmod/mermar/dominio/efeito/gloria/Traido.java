package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code TRAIDO}.
 *
 * <p>Exige que o jogador seja pirata. Teste de Liderança ({@code CARTA_GLORIA}):
 * em sucesso nada acontece; em falha, pagando 5 ouros o jogador continua; sem
 * 5 ouros, encerra o restante do turno atual se este for do jogador. Estratégia
 * sem estado.</p>
 */
public enum Traido implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Executa o teste de Liderança e aplica pagamento ou encerramento do turno.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste} e {@code ouroPago}
	 *         ou {@code turnoEncerrado=true}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com
	 *         {@code ALVO_INVALIDO} se o jogador não for pirata
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (!contexto.ehPirata(jogadorId)) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Traído exige um capitão pirata");
		}
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Traído: teste de Liderança vencido",
					extra.put("ouroPago", BigDecimal.ZERO).build());
		}
		int ouro = contexto.ouroDe(jogadorId);
		if (ouro >= 5) {
			contexto.definirOuro(jogadorId, ouro - 5);
			return new ResultadoEfeitoGloria(false, "Traído: pagou 5 ouros para continuar",
					extra.put("ouroPago", BigDecimal.valueOf(5)).build());
		}
		if (contexto.turnoDe(jogadorId)) {
			contexto.encerrarTurnoDoJogador(jogadorId);
		}
		return new ResultadoEfeitoGloria(false,
				"Traído: sem 5 ouros; restante do turno encerrado",
				extra.put("ouroPago", BigDecimal.ZERO).put("turnoEncerrado", true).build());
	}
}
