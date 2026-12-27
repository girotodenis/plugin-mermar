package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code EXPLORACAO_HABIL}.
 *
 * <p>Ativa a flag de capacidade passiva de exploração hábil do jogador e
 * executa um teste de Rastrear ({@code CARTA_GLORIA}), convertendo falha em
 * sucesso. Estratégia sem estado.</p>
 */
public enum ExploracaoHabil implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Ativa a capacidade passiva e executa o teste de Rastrear com sucesso
	 * garantido.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste} e
	 *         {@code convertido}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		contexto.ativarExploracaoHabil(jogadorId);
		TestePericia original = contexto.executarTestePericia(jogadorId, Pericia.RASTREAR, "CARTA_GLORIA");
		boolean convertido = !original.sucesso();
		TestePericia teste = convertido ? contexto.forcarSucessoUltimoTeste(original) : original;
		ObjetoJson extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("convertido", convertido)
				.build();
		return new ResultadoEfeitoGloria(false,
				"Exploração hábil: " + (convertido ? "falha convertida em sucesso" : "teste já bem-sucedido"),
				extra);
	}
}
