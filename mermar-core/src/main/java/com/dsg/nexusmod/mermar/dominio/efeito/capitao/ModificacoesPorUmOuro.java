package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.RegrasEstaleiro;

/**
 * Habilidade do capitão Yu Quan ({@code MODIFICACOES_POR_UM_OURO}): compra de
 * modificações de embarcação pelo custo configurado (padrão 1 ouro).
 *
 * <p>Implementa {@link CustoModificacaoHabilidade}; o parâmetro {@code custo}
 * é sanitizado por {@code RegrasEstaleiro.custoModificacao} (nunca negativo).
 * Estratégia sem estado.</p>
 */
public enum ModificacoesPorUmOuro implements CustoModificacaoHabilidade {
	INSTANCIA;

	/**
	 * Custo substituto da modificação: {@code custo} (padrão 1), não negativo.
	 *
	 * @param habilidade habilidade com o parâmetro {@code custo}
	 * @return custo final da modificação
	 */
	@Override
	public int custoModificacao(HabilidadeCapitao habilidade) {
		return RegrasEstaleiro.custoModificacao(habilidade.parametroInteiro("custo", 1));
	}
}
