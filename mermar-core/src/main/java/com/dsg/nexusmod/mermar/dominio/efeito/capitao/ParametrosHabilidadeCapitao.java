package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;

final class ParametrosHabilidadeCapitao {

	private ParametrosHabilidadeCapitao() {
	}

	static Nacao nacao(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return Nacao.valueOf(valor.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	static boolean portoDaNacao(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade,
			String portoId, Nacao padrao) {
		if (portoId == null || portoId.isBlank()) {
			return true;
		}
		Nacao alvo = habilidade == null ? null : nacao(habilidade.parametro("nacao"));
		if (alvo == null) {
			alvo = padrao;
		}
		Porto porto = contexto.porto(portoId).orElse(null);
		return porto != null && porto.nacao() == alvo;
	}
}
