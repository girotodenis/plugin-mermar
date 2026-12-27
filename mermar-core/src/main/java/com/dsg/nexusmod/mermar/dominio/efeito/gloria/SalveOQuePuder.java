package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code SALVE_O_QUE_PUDER}.
 *
 * <p>Repara até 3 pontos de dano do jogador, respeitando a ordem de locais do
 * contexto ({@code CASCO}, {@code CARGA}, {@code MASTROS}, {@code CANHOES},
 * {@code TRIPULACAO}) e sincronizando a tripulação. Estratégia sem estado.</p>
 */
public enum SalveOQuePuder implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Repara até 3 pontos de dano.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code danosReparados}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int reparados = contexto.repararDanosJogador(jogadorId, 3);
		return new ResultadoEfeitoGloria(false, "Salve o que puder: " + reparados + " ponto(s) de dano reparado(s)",
				ObjetoJson.builder().put("danosReparados", BigDecimal.valueOf(reparados)).build());
	}
}
