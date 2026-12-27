package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code MOTIM}.
 *
 * <p>Teste de Liderança ({@code CARTA_GLORIA}). Em sucesso não há pagamento. Em
 * falha, com 10 ouros ou mais, paga 10 ouros; sem saldo suficiente, o capitão é
 * derrotado (podendo consumir a proteção de {@code SOBREVIVENTE} no fluxo
 * externo). Estratégia sem estado.</p>
 */
public enum Motim implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Executa o teste de Liderança e aplica pagamento ou derrota do capitão.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste} e {@code ouroPago}
	 *         ou {@code capitaoMorto=true}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.LIDERANCA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Motim: teste de Liderança vencido; nenhum pagamento",
					extra.put("ouroPago", BigDecimal.ZERO).build());
		}
		int disponivel = contexto.ouroDe(jogadorId);
		if (disponivel >= 10) {
			contexto.definirOuro(jogadorId, disponivel - 10);
			return new ResultadoEfeitoGloria(false, "Motim: falha no teste; pagou 10 ouros",
					extra.put("ouroPago", BigDecimal.TEN).build());
		}
		contexto.derrotarCapitao(jogadorId);
		return new ResultadoEfeitoGloria(false, "Motim: falha no teste sem 10 ouros; capitão morreu",
				extra.put("capitaoMorto", true).build());
	}
}
