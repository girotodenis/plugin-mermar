package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code BRINDEM_RAPAZES}.
 *
 * <p>Escolhe o primeiro outro jogador como alvo. O alvo faz teste de Liderança
 * ({@code CARTA_GLORIA}); em sucesso nada acontece. Em falha, a tripulação do
 * alvo é zerada (com sincronização do dano de tripulação) e uma carta de glória
 * aleatória da mão do alvo é descartada, se houver. Estratégia sem estado.</p>
 */
public enum BrindemRapazes implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Aplica o teste de Liderança no alvo e, em falha, zera tripulação e descarta
	 * uma carta de glória do alvo.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code alvo}, {@code teste},
	 *         {@code tripulacaoZerada} e {@code cartaPerdida}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code ALVO_INVALIDO} se não houver outro jogador
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		String alvo = GloriaApoio.outroJogador(contexto, jogadorId);
		if (alvo == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Brindem rapazes exige outro jogador");
		}
		TestePericia teste = contexto.executarTestePericia(alvo, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("alvo", alvo).put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false,
					"Brindem rapazes: " + alvo + " passou no teste de Liderança",
					extra.put("tripulacaoZerada", false).put("cartaPerdida", "").build());
		}
		contexto.definirTripulacaoAtual(alvo, 0);
		contexto.sincronizarDanoTripulacao(alvo);
		String cartaPerdida = "";
		List<Carta> mao = new ArrayList<>(contexto.cartasGloria(alvo));
		if (!mao.isEmpty()) {
			Carta perdida = mao.get(contexto.proximoInt(mao.size()));
			contexto.removerCartaGloria(alvo, perdida.id())
					.ifPresent(carta -> contexto.descartarCartaGloria(alvo, carta));
			cartaPerdida = perdida.id();
		}
		return new ResultadoEfeitoGloria(false,
				"Brindem rapazes: " + alvo + " perdeu a tripulação" + (cartaPerdida.isEmpty() ? ""
						: " e a carta " + cartaPerdida),
				extra.put("tripulacaoZerada", true).put("cartaPerdida", cartaPerdida).build());
	}
}
