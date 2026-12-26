package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum ContratadorDeNavio implements EfeitoMissao {
	INSTANCIA;

	@Override
	public Optional<AjusteVenda> ajusteVenda(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String mercadoria, String cargaId) {
		if (!portoId.equals(missao.detalhes().local())) {
			return Optional.empty();
		}
		if (!"MADEIRA".equalsIgnoreCase(mercadoria)) {
			return Optional.empty();
		}
		return Optional.of(new AjusteVenda(false, missao.parametroInteiro("bonus-por-carta", 0)));
	}
}
