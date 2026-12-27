package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code VITIMA_DE_INFLUENCIA}.
 *
 * <p>Adiciona 1 nível de recompensa ao primeiro outro jogador no mar, com
 * motivo {@code GLORIA_VITIMA_DE_INFLUENCIA}. A nação é, por ordem: a primeira
 * em que o alvo já tem recompensa; a nação do porto atual do jogador (quando em
 * porto e com tabuleiro); ou {@code INGLATERRA} como fallback (também quando o
 * porto não tem nação conhecida). Sem outro jogador no mar, rejeita. Estratégia
 * sem estado.</p>
 */
public enum VitimaDeInfluencia implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Aplica 1 nível de recompensa ao alvo elegível.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code alvo}, {@code nacao} e
	 *         {@code recompensaNivel}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com
	 *         {@code ALVO_INVALIDO} se não houver outro jogador no mar
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		String alvo = GloriaApoio.outroJogadorNoMar(contexto, jogadorId);
		if (alvo == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Vítima de influência exige outro jogador no mar");
		}
		Nacao nacao = GloriaApoio.primeiraNacaoComRecompensa(contexto, alvo);
		if (nacao == null) {
			PosicaoNavio posicao = contexto.posicaoDe(jogadorId).orElse(null);
			nacao = contexto.possuiTabuleiro() && posicao != null && posicao.emPorto()
					? contexto.porto(posicao.portoId()).map(porto -> porto.nacao()).orElse(null)
					: Nacao.INGLATERRA;
			if (nacao == null || nacao == Nacao.DESCONHECIDA) {
				nacao = Nacao.INGLATERRA;
			}
		}
		int nivel = contexto.adicionarRecompensa(alvo, nacao, 1, "GLORIA_VITIMA_DE_INFLUENCIA");
		return new ResultadoEfeitoGloria(false,
				"Vítima de influência: " + alvo + " recebeu recompensa de " + nacao.name(),
				ObjetoJson.builder().put("alvo", alvo).put("nacao", nacao.name())
						.put("recompensaNivel", BigDecimal.valueOf(nivel)).build());
	}
}
