package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum FalsasAcusacoes implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		PosicaoNavio posicao = contexto.posicaoDe(jogadorId).orElse(null);
		if (posicao == null || !posicao.emPorto() || !contexto.possuiTabuleiro()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ACAO_PORTO_INVALIDA,
					"Falsas acusações exigem estar em um porto");
		}
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (!teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Falsas acusações falharam no teste de Influência",
					extra.put("recompensaAdicionada", BigDecimal.ZERO).build());
		}
		String alvo = null;
		for (String outro : contexto.jogadores()) {
			if (outro.equals(jogadorId)) {
				continue;
			}
			PosicaoNavio posOutro = contexto.posicaoDe(outro).orElse(null);
			if (posOutro != null && !posOutro.emPorto() && contexto.ehPirata(outro)) {
				alvo = outro;
				break;
			}
		}
		if (alvo == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Falsas acusações sem jogador pirata no mar");
		}
		Nacao nacao = contexto.porto(posicao.portoId()).map(porto -> porto.nacao()).orElse(null);
		if (nacao == null || nacao == Nacao.DESCONHECIDA) {
			nacao = Nacao.INGLATERRA;
		}
		int nivel = contexto.adicionarRecompensa(alvo, nacao, 1, "GLORIA_FALSAS_ACUSACOES");
		return new ResultadoEfeitoGloria(false,
				"Falsas acusações: " + alvo + " recebeu recompensa de " + nacao.name(),
				extra.put("alvo", alvo).put("nacao", nacao.name())
						.put("recompensaAdicionada", BigDecimal.ONE)
						.put("recompensaNivel", BigDecimal.valueOf(nivel)).build());
	}
}
