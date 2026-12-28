package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code SOBREVIVENTE}.
 *
 * <p>Protege o capitão contra a próxima derrota: a carta é ativada fora do
 * combate; no fluxo de morte, a proteção é consumida, o capitão é conservado
 * (perdendo ouro, cargas, modificações, armas especiais e especialistas do
 * navio perdido e mantendo cartas de glória, rumores, missão e recompensas) e o
 * retorno ao porto de origem com escuna ou caravela é agendado para o início do
 * próximo turno. Estratégia sem estado.</p>
 */
public enum Sobrevivente implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Registra a proteção do capitão para a próxima derrota.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code protegido=true}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (contexto.contextoUso() != ContextoUso.FORA_COMBATE) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
					"Sobrevivente só pode ser usada fora de combate; o efeito é ativado ao sofrer a derrota");
		}
		contexto.protegerSobrevivente(jogadorId);
		return new ResultadoEfeitoGloria(false,
				"Sobrevivente: capitão protegido contra a próxima derrota",
				ObjetoJson.builder().put("protegido", true).build());
	}
}
