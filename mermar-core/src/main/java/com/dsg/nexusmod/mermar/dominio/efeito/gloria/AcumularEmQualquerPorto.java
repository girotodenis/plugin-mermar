package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code ACUMULAR_EM_QUALQUER_PORTO}.
 *
 * <p>Habilita o capitão a enterrar ouro no porto em que se encontra, sem exigir
 * que seja um porto com acumulação liberada. A flag é persistida pelo contexto
 * e consumida no fluxo externo ao executar o enterro de ouro.</p>
 *
 * <p>Estratégia sem estado; pré-condição: estar em um porto.</p>
 */
public enum AcumularEmQualquerPorto implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Marca o jogador como apto a acumular ouro em qualquer porto.
	 *
	 * @param contexto   contrato de estado da partida
	 * @param jogadorId  jogador que ativou a carta
	 * @param sequencia  sequência da resolução
	 * @param gloria     carta de glória avaliada
	 * @return resultado com o porto atual no extra
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code ACAO_PORTO_INVALIDA} se o jogador não estiver em porto
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		PosicaoNavio posicao = contexto.posicaoDe(jogadorId).orElse(null);
		if (posicao == null || !posicao.emPorto()) {
			throw new RegraJogoException(RegraJogoException.ACAO_PORTO_INVALIDA,
					"Acumular em qualquer porto exige estar em um porto");
		}
		contexto.permitirAcumularQualquerPorto(jogadorId);
		return new ResultadoEfeitoGloria(false,
				"Acumular em qualquer porto: ouro pode ser enterrado neste porto",
				ObjetoJson.builder().put("porto", posicao.portoId()).build());
	}
}
