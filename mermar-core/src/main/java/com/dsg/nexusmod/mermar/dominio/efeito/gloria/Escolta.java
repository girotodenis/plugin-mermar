package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code ESCOLTA}.
 *
 * <p>Paga 5 ouros para deslocar um navio NPC naval até a zona do jogador (ou
 * manter a zona atual do NPC quando o jogador não tem posição). Pré-condições:
 * o jogador não pode ser pirata (não possuir recompensas), precisa ter 5 ouros
 * e deve existir ao menos um NPC de categoria {@code NAVAL} no tabuleiro.
 * Estratégia sem estado.</p>
 */
public enum Escolta implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Debita 5 ouros e move o primeiro NPC naval para a zona do jogador.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code npc}, {@code zona} e
	 *         {@code custo}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com códigos
	 *         {@code RECOMPENSA_INVALIDA} (jogador pirata), {@code OURO_INSUFICIENTE}
	 *         ou {@code ALVO_INVALIDO} (sem navio naval)
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (contexto.ehPirata(jogadorId)) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
					"Escolta exige não possuir recompensas");
		}
		int ouro = contexto.ouroDe(jogadorId);
		if (ouro < 5) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Escolta exige 5 ouros");
		}
		Npc naval = null;
		for (Npc candidato : contexto.npcs()) {
			if (candidato.categoria() == CategoriaNpc.NAVAL) {
				naval = candidato;
				break;
			}
		}
		if (naval == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Escolta exige um navio naval no tabuleiro");
		}
		contexto.definirOuro(jogadorId, ouro - 5);
		PosicaoNavio posicao = contexto.posicaoDe(jogadorId).orElse(null);
		String destino = posicao == null || posicao.zonaId().isBlank() ? naval.zonaId() : posicao.zonaId();
		contexto.moverNpc(naval, destino);
		return new ResultadoEfeitoGloria(false,
				"Escolta: navio naval " + naval.id() + " movido para " + destino + " por 5 ouros",
				ObjetoJson.builder().put("npc", naval.id()).put("zona", destino)
						.put("custo", BigDecimal.valueOf(5)).build());
	}
}
