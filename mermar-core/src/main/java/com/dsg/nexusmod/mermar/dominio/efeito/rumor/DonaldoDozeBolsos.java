package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Efeito passivo do rumor "Donaldo Doze Bolsos" (carta visível funciona como
 * especialista de venda): testa Influência ao vender, concedendo 1 ouro por
 * sucesso e, em falha, perdendo uma carga escolhida. A estratégia não muta
 * estado.
 */
public enum DonaldoDozeBolsos implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		return new ResultadoEfeitoRumor(false,
				"Donaldo Doze Bolsos: carta visível funciona como especialista de venda "
						+ "(testa Influência ao vender: 1 ouro por sucesso; falha perde uma carga escolhida)");
	}
}
