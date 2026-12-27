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

/**
 * Carta GLÓRIA {@code O_AZARADO}.
 *
 * <p>Escolhe o primeiro outro jogador que possua especialista, sorteia um
 * especialista do alvo e testa a Liderança do alvo ({@code CARTA_GLORIA}). Em
 * sucesso o alvo resiste; em falha perde o especialista sorteado. Estratégia
 * sem estado.</p>
 */
public enum OAzarado implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Sorteia e eventualmente remove um especialista do alvo após o teste de
	 * Liderança.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code alvo}, {@code especialista},
	 *         {@code teste} e {@code descartado}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code ALVO_INVALIDO} se não houver outro jogador com especialista
	 */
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
