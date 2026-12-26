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

public enum BrindemRapazes implements EfeitoGloria {
	INSTANCIA;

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
