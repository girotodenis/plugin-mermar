package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Carta EVENTO {@code GUERRA_E_PAZ}.
 *
 * <p>Alterna o estado de guerra: havendo guerra ativa, encerra todos os pares
 * (embarcações navais voltam a fragatas); não havendo, sorteia duas nações
 * distintas entre Espanha, Inglaterra, França e Holanda, declara a guerra e
 * converte as fragatas navais das nações envolvidas em Man-o-Wars. Estratégia
 * sem estado.</p>
 */
public enum GuerraEPaz implements EfeitoEvento {
	INSTANCIA;

	/**
	 * Encerra as guerras ativas ou declara uma nova guerra entre duas nações.
	 *
	 * @param contexto contrato de estado da partida
	 * @param evento   carta de evento resolvida
	 * @return resultado aplicado com o detalhe do encerramento ou das nações em
	 *         guerra
	 */
	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		if (contexto.possuiGuerraAtiva()) {
			contexto.encerrarGuerras();
			return new ResultadoEfeito(true, false, "Guerra encerrada; embarcações navais voltam a fragatas");
		}
		List<Nacao> conhecidas = new ArrayList<>(List.of(Nacao.ESPANHA, Nacao.INGLATERRA, Nacao.FRANCA,
				Nacao.HOLANDA));
		// Sorteio sem reposição: retira a primeira nação antes de sortear a parceira.
		Nacao primeira = conhecidas.remove(contexto.proximoInt(conhecidas.size()));
		Nacao segunda = conhecidas.remove(contexto.proximoInt(conhecidas.size()));
		contexto.definirGuerra(primeira, segunda);
		return new ResultadoEfeito(true, false,
				"Guerra declarada entre " + primeira.name() + " e " + segunda.name()
						+ "; fragatas navais das nações envolvidas viram Man-o-Wars");
	}
}
