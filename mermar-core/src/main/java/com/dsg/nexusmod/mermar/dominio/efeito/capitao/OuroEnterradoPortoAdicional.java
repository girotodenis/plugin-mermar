package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.LinkedHashSet;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

public enum OuroEnterradoPortoAdicional implements PortosOuroEnterradoHabilidade {
	INSTANCIA;

	@Override
	public Set<String> portosAdicionais(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade) {
		String portos = habilidade.parametro("portos");
		if (portos == null || portos.isBlank()) {
			return Set.of();
		}
		Set<String> ids = new LinkedHashSet<>();
		for (String nome : portos.split(",")) {
			contexto.portoIdPorNome(nome).ifPresent(ids::add);
		}
		return ids;
	}
}
