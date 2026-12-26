package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum OPerito implements EfeitoMissao {
	INSTANCIA;

	@Override
	public Optional<AjusteVenda> ajusteVenda(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String portoId, String mercadoria, String cargaId) {
		if (!portoId.equals(missao.detalhes().local())) {
			return Optional.empty();
		}
		if (!"ESPECIARIAS".equalsIgnoreCase(mercadoria)) {
			return Optional.empty();
		}
		if (!missao.metadado("origem-carga").equals(contexto.origemCarga(jogadorId, cargaId))) {
			return Optional.empty();
		}
		return Optional.of(new AjusteVenda(true, missao.parametroInteiro("valor-por-carta", 9)));
	}
}
