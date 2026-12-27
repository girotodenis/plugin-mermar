package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

public enum DadoAdicionalNavegacaoNaoPiratas implements ModificadorTestePericiaHabilidade {
	INSTANCIA;

	@Override
	public boolean ativaEmAtaqueMercante(HabilidadeCapitao habilidade) {
		return habilidade.parametroBooleano("ataqueMercante", true);
	}

	@Override
	public List<TestePericia.Modificador> modificadores(HabilidadeCapitao habilidade) {
		String pericia = habilidade.parametro("pericia");
		if (pericia != null && !Pericia.NAVEGACAO.name().equalsIgnoreCase(pericia)) {
			return List.of();
		}
		String alvo = habilidade.parametro("alvo");
		if (alvo != null) {
			String normalizado = Normalizer.normalize(alvo, Normalizer.Form.NFD)
					.replaceAll("\\p{M}", "").trim().toLowerCase(Locale.ROOT);
			if (!"nao-piratas".equals(normalizado)) {
				return List.of();
			}
		}
		int dados = habilidade.parametroInteiro("dados", 1);
		if (dados <= 0) {
			return List.of();
		}
		return List.of(new TestePericia.Modificador("Habilidade do capitão " + habilidade.codigo()
				+ ": +" + dados + " dado(s) de " + Pericia.NAVEGACAO + " contra não piratas", dados));
	}
}
