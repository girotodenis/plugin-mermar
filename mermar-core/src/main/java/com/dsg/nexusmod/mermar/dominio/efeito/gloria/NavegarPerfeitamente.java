package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code NAVEGAR_PERFEITAMENTE}.
 *
 * <p>Teste de Navegação ({@code CARTA_GLORIA}); concede ações adicionais no
 * turno do jogador. Em sucesso, {@code max(1, sucessos)} ações; em falha, ainda
 * concede 1 ação. As ações só são somadas se o turno atual for do jogador.
 * Estratégia sem estado.</p>
 */
public enum NavegarPerfeitamente implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Executa o teste de Navegação e soma ações ao turno atual, quando aplicável.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste}, {@code sucesso} e
	 *         {@code acoesAdicionais}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.NAVEGACAO, "CARTA_GLORIA");
		int acoesAdicionais = teste.sucesso() ? Math.max(1, teste.sucessos()) : 1;
		if (contexto.turnoDe(jogadorId)) {
			contexto.adicionarAcoesNoTurno(jogadorId, acoesAdicionais);
		}
		ObjetoJson extra = ObjetoJson.builder()
				.put("teste", teste.paraJson())
				.put("sucesso", teste.sucesso())
				.put("acoesAdicionais", BigDecimal.valueOf(acoesAdicionais))
				.build();
		String detalhe = "Navegar perfeitamente: +" + acoesAdicionais + " ação(ões) adicional(is)";
		return new ResultadoEfeitoGloria(false, detalhe, extra);
	}
}
