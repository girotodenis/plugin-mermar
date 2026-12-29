package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombate;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code RERROLAR_NAVEGACAO} com capacidade de rerrolagem em
 * combate.
 *
 * <p>Habilitada nas janelas inline de rerrolagem de Navegação em
 * {@code COMBATE_NAVAL} e {@code ATAQUE_MERCANTE}. A resolução direta executa
 * um novo teste de Navegação ({@code CARTA_GLORIA}). Estratégia sem estado.</p>
 */
public enum RerrolarNavegacao implements EfeitoGloria, EfeitoCombate {
	INSTANCIA;

	/**
	 * Permite rerrolar em combate naval e em ataque mercante.
	 */
	@Override
	public boolean podeRerrolarEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_NAVAL || contexto == ContextoUso.ATAQUE_MERCANTE;
	}

	/**
	 * Executa o novo teste de Navegação.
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
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.NAVEGACAO, "CARTA_GLORIA");
		return new ResultadoEfeitoGloria(false,
				"Rerrolar navegação: novo teste de Navegação com " + teste.sucessos() + " sucesso(s)",
				ObjetoJson.builder().put("teste", teste.paraJson()).put("rerrolado", true).build());
	}
}
