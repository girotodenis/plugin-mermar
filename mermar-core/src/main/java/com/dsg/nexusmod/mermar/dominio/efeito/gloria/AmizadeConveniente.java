package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code AMIZADE_CONVENIENTE}.
 *
 * <p>Executa um teste de Influência ({@code CARTA_GLORIA}) e converte eventual
 * falha em sucesso por meio de {@code forcarSucessoUltimoTeste}, sem descartar
 * cargas nem alterar outros estados. Estratégia sem estado.</p>
 */
public enum AmizadeConveniente implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Executa o teste de Influência garantindo sucesso.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste} e
	 *         {@code convertido=true} quando a falha foi convertida
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia original = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		boolean convertido = !original.sucesso();
		TestePericia teste = convertido ? contexto.forcarSucessoUltimoTeste(original) : original;
		ObjetoJson extra = ObjetoJson.builder().put("teste", teste.paraJson()).put("convertido", convertido).build();
		return new ResultadoEfeitoGloria(false,
				"Amizade conveniente: " + (convertido ? "falha convertida em sucesso" : "teste já bem-sucedido"),
				extra);
	}
}
