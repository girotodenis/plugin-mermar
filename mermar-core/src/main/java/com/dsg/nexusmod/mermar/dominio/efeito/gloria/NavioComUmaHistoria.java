package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code NAVIO_COM_UMA_HISTORIA}.
 *
 * <p>Informa o tipo do navio atual do jogador no extra. Estratégia sem
 * estado.</p>
 */
public enum NavioComUmaHistoria implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Devolve o tipo do navio atual.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code navioPreservado}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		Navio navio = contexto.navioDoJogador(jogadorId);
		return new ResultadoEfeitoGloria(false, "Navio com uma história: navio preservado para o sucessor",
				ObjetoJson.builder().put("navioPreservado", navio == null ? "" : navio.tipo().name()).build());
	}
}
