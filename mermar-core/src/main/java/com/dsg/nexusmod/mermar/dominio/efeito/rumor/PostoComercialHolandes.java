package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "Posto comercial holandês": repara gratuitamente todas as avarias do
 * navio exceto {@link LocalImpacto#TRIPULACAO}, saca {@code recompensa-carga}
 * cartas de carga do baralho e concede recompensa HOLANDA +1 nível. O
 * {@code recompensaOuro} da carta é creditado automaticamente pelo fluxo de
 * resolução.
 */
public enum PostoComercialHolandes implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		int reparos = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			// Tripulação não é dano de estrutura e fica fora do reparo do posto.
			if (local == LocalImpacto.TRIPULACAO) {
				continue;
			}
			int dano = contexto.danoDe(jogadorId, local);
			if (dano > 0) {
				contexto.definirDano(jogadorId, local, 0);
				reparos += dano;
			}
		}
		int cargasPedidas = rumor.parametroInteiro("recompensa-carga", 0);
		int cargasRecebidas = contexto.concederCargasDoBaralho(jogadorId, cargasPedidas);
		int antes = contexto.recompensaDe(jogadorId, Nacao.HOLANDA);
		int depois = contexto.definirRecompensa(jogadorId, Nacao.HOLANDA, antes + 1);
		return new ResultadoEfeitoRumor(false, "Posto comercial holandês: " + rumor.recompensaOuro()
				+ " ouros; reparos gratuitos (" + reparos + " ponto(s)); cargas recebidas "
				+ cargasRecebidas + "/" + cargasPedidas + "; recompensa HOLANDA nível " + depois);
	}
}
