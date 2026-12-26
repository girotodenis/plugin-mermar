package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum Tramar implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		String alvo = GloriaApoio.outroJogadorNoMar(contexto, jogadorId);
		if (alvo == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Tramar exige outro jogador no mar");
		}
		Nacao nacao = GloriaApoio.primeiraNacaoComRecompensa(contexto, jogadorId);
		if (nacao == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
					"Tramar exige uma recompensa para transferir");
		}
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (!teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Tramar falhou no teste de Influência",
					extra.put("transferida", false).build());
		}
		if (!contexto.ehPirata(alvo)) {
			TestePericia resistencia = contexto.executarTestePericia(alvo, Pericia.INFLUENCIA,
					"CARTA_GLORIA_RESISTENCIA");
			extra.put("testeResistencia", resistencia.paraJson());
			if (resistencia.sucesso()) {
				return new ResultadoEfeitoGloria(false,
						"Tramar: " + alvo + " resistiu à transferência de recompensa",
						extra.put("transferida", false).put("resistiu", true).build());
			}
		}
		contexto.removerRecompensa(jogadorId, nacao, 1);
		int nivel = contexto.adicionarRecompensa(alvo, nacao, 1, "GLORIA_TRAMAR");
		return new ResultadoEfeitoGloria(false,
				"Tramar: recompensa de " + nacao.name() + " transferida para " + alvo,
				extra.put("transferida", true).put("alvo", alvo).put("nacao", nacao.name())
						.put("recompensaNivel", BigDecimal.valueOf(nivel)).build());
	}
}
