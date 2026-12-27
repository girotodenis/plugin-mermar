package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.RegrasEstaleiro;

public enum ModificacoesPorUmOuro implements CustoModificacaoHabilidade {
	INSTANCIA;

	@Override
	public int custoModificacao(HabilidadeCapitao habilidade) {
		return RegrasEstaleiro.custoModificacao(habilidade.parametroInteiro("custo", 1));
	}
}
