package com.dsg.nexusmod.mermar.dominio.combate;

import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.LocalizacaoDano;

/**
 * Impacto aguardando resolução na fila do combate naval. Os campos mutáveis
 * guardam as decisões de local, arma especial, habilidade do capitão e casco
 * reforçado até a aplicação do impacto.
 */
public final class ImpactoPendente {
	public final int ordem;
	public final String origemId;
	public final String alvoId;
	public final LocalizacaoDano.RolagemLocal rolagem;
	/** Indica impacto gerado por Puas (não é dano de canhão). */
	public final boolean origemPuas;
	public LocalImpacto localEscolhido;
	public boolean redirecionadoPorArma;
	public LocalImpacto localArma;
	public String armaEspecial;
	public boolean habilidadeDecidida;
	public boolean localAlteradoPorHabilidade;
	public LocalImpacto localHabilidade;
	public boolean cascoDecidido;
	public boolean absorvidoPorCasco;
	public boolean reacaoDecidida;
	public boolean canceladoPorReacao;
	public boolean refletidoAoAtacante;
	public boolean especialistaDecidido;
	public boolean canceladoPorEspecialista;
	public String especialistaRotulo;

	public ImpactoPendente(int ordem, String origemId, String alvoId, LocalizacaoDano.RolagemLocal rolagem) {
		this(ordem, origemId, alvoId, rolagem, false);
	}

	public ImpactoPendente(int ordem, String origemId, String alvoId, LocalizacaoDano.RolagemLocal rolagem,
			boolean origemPuas) {
		this.ordem = ordem;
		this.origemId = origemId;
		this.alvoId = alvoId;
		this.rolagem = rolagem;
		this.origemPuas = origemPuas;
	}

	public boolean precisaEscolha() {
		return rolagem.escolhaDoAlvo() && !redirecionadoPorArma && localEscolhido == null;
	}

	public LocalImpacto localPretendido() {
		if (localAlteradoPorHabilidade && localHabilidade != null) {
			return localHabilidade;
		}
		if (redirecionadoPorArma) {
			return localArma;
		}
		return rolagem.escolhaDoAlvo() ? localEscolhido : rolagem.local();
	}
}
