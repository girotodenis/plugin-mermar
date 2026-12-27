package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão conceder pontos de reparo gratuitos em porto. */
public interface ReparoGratuitoHabilidade extends EstrategiaHabilidadeCapitao {

	int pontosGratuitos(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String portoId,
			int pontos, int gratuitosJaUtilizados);
}
