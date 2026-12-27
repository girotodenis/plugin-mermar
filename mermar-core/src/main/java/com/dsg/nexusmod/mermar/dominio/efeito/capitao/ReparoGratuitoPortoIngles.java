package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;

public enum ReparoGratuitoPortoIngles implements ReparoGratuitoHabilidade {
	INSTANCIA;

	@Override
	public int pontosGratuitos(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade, String portoId,
			int pontos, int gratuitosJaUtilizados) {
		Porto porto = contexto.porto(portoId).orElse(null);
		Nacao nacaoAlvo = ParametrosHabilidadeCapitao.nacao(habilidade.parametro("nacao"));
		int gratuitos = Math.max(0, habilidade.parametroInteiro("pontos", 1));
		int gratuitosRestantes = Math.max(0, gratuitos - gratuitosJaUtilizados);
		if (porto != null && nacaoAlvo != null && porto.nacao() == nacaoAlvo && gratuitosRestantes > 0) {
			return Math.min(pontos, gratuitosRestantes);
		}
		return 0;
	}
}
