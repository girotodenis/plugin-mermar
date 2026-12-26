package com.dsg.nexusmod.mermar.dominio;

/**
 * Ponto único de decisão do IM-05: quando demanda e modificação do porto se
 * tornam públicas. O padrão preserva o comportamento atual até a decisão da
 * Sessão 00/03.
 */
public enum PoliticaRevelacaoPorto {
	REVELAR_DEMANDA_E_MODIFICACAO_AO_ABRIR(true, true, false),
	MANTER_DEMANDA_OCULTA_ATE_VENDA(false, true, true);

	public static final PoliticaRevelacaoPorto PADRAO = REVELAR_DEMANDA_E_MODIFICACAO_AO_ABRIR;

	private final boolean revelarDemandaAoAbrir;
	private final boolean revelarModificacaoAoAbrir;
	private final boolean revelarDemandaNaVenda;

	PoliticaRevelacaoPorto(boolean revelarDemandaAoAbrir, boolean revelarModificacaoAoAbrir,
			boolean revelarDemandaNaVenda) {
		this.revelarDemandaAoAbrir = revelarDemandaAoAbrir;
		this.revelarModificacaoAoAbrir = revelarModificacaoAoAbrir;
		this.revelarDemandaNaVenda = revelarDemandaNaVenda;
	}

	public boolean revelarDemandaAoAbrir() {
		return revelarDemandaAoAbrir;
	}

	public boolean revelarModificacaoAoAbrir() {
		return revelarModificacaoAoAbrir;
	}

	public boolean revelarDemandaNaVenda() {
		return revelarDemandaNaVenda;
	}
}
