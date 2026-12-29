package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Carta EVENTO {@code MUITO_QUIETO}.
 *
 * <p>Compra até dois eventos do baralho {@code EVENTO}, ativa os NPCs de cada
 * carta e os resolve recursivamente via {@code resolverEventoDaRodada}. Casos:</p>
 * <ul>
 *   <li>sem preparação ou baralho de eventos vazio: não aplicado;</li>
 *   <li>somente uma carta disponível: resolve apenas a primeira;</li>
 *   <li>duas {@code TEMPESTADE} de intensidades diferentes: aplica apenas a de
 *       maior intensidade e registra a menor como resolução ignorada;</li>
 *   <li>demais combinações (incluindo tempestades de mesma intensidade):
 *       resolve as duas em ordem.</li>
 * </ul>
 * O aninhamento é suportado (um evento comprado pode ser {@code MUITO_QUIETO}).
 * Estratégia sem estado.</p>
 */
public enum MuitoQuieto implements EfeitoEvento {
	INSTANCIA;

	/**
	 * Compra e resolve até dois eventos adicionais.
	 *
	 * @param contexto contrato de estado da partida
	 * @param evento   carta de evento resolvida
	 * @return resultado não aplicado se faltar preparação/baralho; caso contrário,
	 *         aplicado com o detalhe do que foi resolvido
	 */
	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		if (!contexto.possuiPreparacao()) {
			return new ResultadoEfeito(false, false, "Muito quieto sem preparação para comprar eventos");
		}
		int disponiveis = contexto.cartasRestantes(TipoCarta.EVENTO);
		if (disponiveis <= 0) {
			return new ResultadoEfeito(false, false,
					"Baralho de eventos esgotado para comprar os eventos de Muito quieto");
		}
		Evento primeiro = new Evento(contexto.comprarCarta(TipoCarta.EVENTO).orElseThrow());
		List<String> ativacoesPrimeiro = contexto.ativarNpcsDoEvento(primeiro);
		if (disponiveis < 2) {
			contexto.resolverEventoDaRodada(primeiro, ativacoesPrimeiro);
			return new ResultadoEfeito(true, false,
					"Baralho de eventos esgotado após a primeira compra; apenas um evento resolvido");
		}
		Evento segundo = new Evento(contexto.comprarCarta(TipoCarta.EVENTO).orElseThrow());
		List<String> ativacoesSegundo = contexto.ativarNpcsDoEvento(segundo);
		// Duas tempestades na mesma rodada não se acumulam: prevalece a intensidade máxima
		// (parâmetro 'intensidade', padrão 0); a menor entra no histórico como ignorada.
		boolean ambosTempestade = EfeitoCarta.TEMPESTADE.equals(primeiro.efeitoCodigo())
				&& EfeitoCarta.TEMPESTADE.equals(segundo.efeitoCodigo());
		if (ambosTempestade) {
			int i1 = primeiro.parametroInteiro("intensidade", 0);
			int i2 = segundo.parametroInteiro("intensidade", 0);
			if (i1 != i2) {
				Evento maior = i1 > i2 ? primeiro : segundo;
				Evento menor = i1 > i2 ? segundo : primeiro;
				List<String> ativacoesMaior = i1 > i2 ? ativacoesPrimeiro : ativacoesSegundo;
				contexto.resolverEventoDaRodada(maior, ativacoesMaior);
				contexto.registrarResolucaoIgnorada(menor,
						"Tempestade de menor intensidade ignorada (Muito quieto)");
				return new ResultadoEfeito(true, false,
						"Dois eventos comprados e resolvidos; apenas a tempestade de maior intensidade aplicada");
			}
			contexto.resolverEventoDaRodada(primeiro, ativacoesPrimeiro);
			contexto.resolverEventoDaRodada(segundo, ativacoesSegundo);
			return new ResultadoEfeito(true, false,
					"Dois eventos comprados e resolvidos; tempestades de mesma intensidade aplicadas");
		}
		contexto.resolverEventoDaRodada(primeiro, ativacoesPrimeiro);
		contexto.resolverEventoDaRodada(segundo, ativacoesSegundo);
		return new ResultadoEfeito(true, false, "Dois eventos comprados e resolvidos");
	}
}
