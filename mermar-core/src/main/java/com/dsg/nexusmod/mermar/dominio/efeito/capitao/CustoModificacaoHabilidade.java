package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/** Capacidade de habilidade de capitão alterar o custo de compra de modificação. */
public interface CustoModificacaoHabilidade extends EstrategiaHabilidadeCapitao {

	int custoModificacao(HabilidadeCapitao habilidade);
}
