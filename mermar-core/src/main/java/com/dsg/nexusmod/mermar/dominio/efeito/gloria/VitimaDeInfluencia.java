package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum VitimaDeInfluencia implements EfeitoGloria {
	INSTANCIA;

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
