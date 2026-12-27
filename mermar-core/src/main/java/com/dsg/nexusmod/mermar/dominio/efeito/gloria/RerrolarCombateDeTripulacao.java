package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code RERROLAR_COMBATE_DE_TRIPULACAO}.
 *
 * <p>Executa um novo teste de Liderança ({@code CARTA_GLORIA}) para o combate
 * de tripulação, sem abrir janela inline própria. O teste fica registrado pelo
 * contexto. Estratégia sem estado.</p>
 */
public enum RerrolarCombateDeTripulacao implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Executa o novo teste de Liderança.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste} e
	 *         {@code rerrolado=true}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.LIDERANCA, "CARTA_GLORIA");
		return new ResultadoEfeitoGloria(false,
				"Rerrolar combate de tripulação: novo teste de Liderança com " + teste.sucessos() + " sucesso(s)",
				ObjetoJson.builder().put("teste", teste.paraJson()).put("rerrolado", true).build());
	}
}
