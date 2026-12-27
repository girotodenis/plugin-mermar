package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

/**
 * Modificação {@code CANHOES_GIRATORIOS} (CARTA-MODIFICACAO-13/14).
 *
 * <p>Regra confirmada no manual: antes do Combate de Tripulação (no mar), rola
 * 2 dados e inflige 1 impacto à {@code TRIPULACAO} inimiga independentemente
 * da quantidade de sucessos; não importa quem iniciou a abordagem. Não pode ser
 * usada em Ataques Mercantes. Estratégia sem estado.</p>
 */
public enum CanhoesGiratorios implements EfeitoCombateAbordagemModificacao {
	INSTANCIA;

	private static final int DADOS_ROLADOS = 2;

	@Override
	public TipoModificacao tipo() {
		return TipoModificacao.CANHOES_GIRATORIOS;
	}

	@Override
	public boolean atuaEm(Momento momento, ContextoUso contexto) {
		if (momento != Momento.ANTES_COMBATE_TRIPULACAO) {
			return false;
		}
		// Modificações de combate não podem ser usadas em Ataques Mercantes.
		return contexto == null || contexto == ContextoUso.COMBATE_TRIPULACAO
				|| contexto == ContextoUso.COMBATE_NAVAL;
	}

	@Override
	public int dadosRolados() {
		return DADOS_ROLADOS;
	}

	@Override
	public LocalImpacto localImpacto() {
		return LocalImpacto.TRIPULACAO;
	}
}
