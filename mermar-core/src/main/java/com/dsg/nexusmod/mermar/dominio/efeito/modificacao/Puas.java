package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

public enum Puas implements PuasCombateModificacao {
	INSTANCIA;

	@Override
	public TipoModificacao tipo() {
		return TipoModificacao.PUAS;
	}
}
