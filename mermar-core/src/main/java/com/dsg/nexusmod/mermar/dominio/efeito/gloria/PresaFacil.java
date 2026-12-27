package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code PRESA_FACIL}.
 *
 * <p>Rola {@code min(5, totalRecompensas)} dados e informa os sucessos como
 * impactos ignorados durante o ataque mercante. No estado atual é apenas
 * informativa: não altera estado nem cancela impactos diretamente. Estratégia
 * sem estado.</p>
 */
public enum PresaFacil implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Rola os dados proporcionais às recompensas do jogador.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code dadosRolados},
	 *         {@code sucessos} e {@code impactosIgnorados}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		int recompensas = GloriaApoio.totalRecompensas(contexto, jogadorId);
		int dados = Math.min(5, recompensas);
		Rolagem rolagem = contexto.rolarDados(dados);
		int sucessos = rolagem.sucessos();
		return new ResultadoEfeitoGloria(false,
				"Presa fácil: " + sucessos + " sucesso(s) para ignorar impactos",
				ObjetoJson.builder().put("dadosRolados", BigDecimal.valueOf(dados))
						.put("sucessos", BigDecimal.valueOf(sucessos))
						.put("impactosIgnorados", BigDecimal.valueOf(sucessos)).build());
	}
}
