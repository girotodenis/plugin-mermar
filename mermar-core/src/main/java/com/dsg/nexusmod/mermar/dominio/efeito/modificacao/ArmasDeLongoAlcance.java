package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

/**
 * Modificação {@code ARMAS_DE_LONGO_ALCANCE} (CARTA-MODIFICACAO-15/16).
 *
 * <p>Regra confirmada no manual: antes da primeira rodada do combate naval,
 * rola 1 dado por Canhão e inflige 1 impacto por sucesso; Tiro de Corrente e
 * Tiros de Estilhaços não podem ser utilizados; não pode ser usada em Ataques
 * Mercantes. Estratégia sem estado.</p>
 */
public enum ArmasDeLongoAlcance implements DisparoAntesPrimeiraRodadaModificacao {
	INSTANCIA;

	private static final Set<String> ARMAS_BANIDAS = Set.of(
			ArmasEspeciais.Tipo.TIROS_DE_CORRENTE.name(),
			ArmasEspeciais.Tipo.TIROS_DE_ESTILHACOS.name());

	@Override
	public TipoModificacao tipo() {
		return TipoModificacao.ARMAS_DE_LONGO_ALCANCE;
	}

	@Override
	public boolean podeDispararAntes(ContextoUso contexto) {
		// Modificações de combate não podem ser usadas em Ataques Mercantes.
		return contexto == null || contexto == ContextoUso.COMBATE_NAVAL;
	}

	@Override
	public int dadosDisparo(int canhoes) {
		return Math.max(0, canhoes);
	}

	@Override
	public Set<String> armasEspeciaisBanidas() {
		return ARMAS_BANIDAS;
	}
}
