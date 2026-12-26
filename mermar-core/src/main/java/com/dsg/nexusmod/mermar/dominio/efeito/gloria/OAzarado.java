package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum OAzarado implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		String alvo = null;
		for (String outro : contexto.jogadores()) {
			if (!outro.equals(jogadorId) && !contexto.especialistasDe(outro).isEmpty()) {
				alvo = outro;
				break;
			}
		}
		if (alvo == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"O azarado exige outro jogador com especialista");
		}
		List<Especialista> lista = new ArrayList<>(contexto.especialistasDe(alvo));
		int indice = contexto.proximoInt(lista.size());
		Especialista sorteado = lista.get(indice);
		TestePericia teste = contexto.executarTestePericia(alvo, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder()
				.put("alvo", alvo)
				.put("especialista", sorteado.id())
				.put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false,
					"O azarado: " + alvo + " resistiu ao teste de Liderança",
					extra.put("descartado", false).build());
		}
		lista.remove(indice);
		contexto.definirEspecialistas(alvo, lista);
		return new ResultadoEfeitoGloria(false,
				"O azarado: " + alvo + " perdeu o especialista " + sorteado.id(),
				extra.put("descartado", true).build());
	}
}
