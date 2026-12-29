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
	/**
	 * Identificador do acerto/disparo que gerou o impacto (0 quando o impacto não
	 * decorre de um disparo elegível, ex.: Recarga rápida ou Canhões giratórios).
	 * Todos os impactos do mesmo disparo compartilham o identificador para
	 * limitar a repetição de localização a 1 por acerto.
	 */
	public final int acertoId;
	/** Nova rolagem de localização após repetição do especialista, se houver. */
	public LocalizacaoDano.RolagemLocal rolagemSubstituida;
	/** Indica que a oferta de repetição de localização já foi decidida para este impacto. */
	public boolean repeticaoLocalDecidida;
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
		this(ordem, origemId, alvoId, rolagem, false, 0);
	}

	public ImpactoPendente(int ordem, String origemId, String alvoId, LocalizacaoDano.RolagemLocal rolagem,
			boolean origemPuas) {
		this(ordem, origemId, alvoId, rolagem, origemPuas, 0);
	}

	public ImpactoPendente(int ordem, String origemId, String alvoId, LocalizacaoDano.RolagemLocal rolagem,
			boolean origemPuas, int acertoId) {
		this.ordem = ordem;
		this.origemId = origemId;
		this.alvoId = alvoId;
		this.rolagem = rolagem;
		this.origemPuas = origemPuas;
		this.acertoId = acertoId;
	}

	/** Rolagem de localização efetiva: a repetida, quando houver, ou a original. */
	public LocalizacaoDano.RolagemLocal rolagemEfetiva() {
		return rolagemSubstituida != null ? rolagemSubstituida : rolagem;
	}

	public boolean precisaEscolha() {
		return rolagemEfetiva().escolhaDoAlvo() && !redirecionadoPorArma && localEscolhido == null;
	}

	public LocalImpacto localPretendido() {
		if (localAlteradoPorHabilidade && localHabilidade != null) {
			return localHabilidade;
		}
		if (redirecionadoPorArma) {
			return localArma;
		}
		LocalizacaoDano.RolagemLocal efetiva = rolagemEfetiva();
		return efetiva.escolhaDoAlvo() ? localEscolhido : efetiva.local();
	}
}
