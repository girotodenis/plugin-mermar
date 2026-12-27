package com.dsg.nexusmod.mermar.dominio;

/**
 * Ponto único de decisão do IM-05: quando demanda e modificação do porto se
 * tornam públicas. O padrão preserva o comportamento atual até a decisão da
 * Sessão 00/03.
 */
public enum PoliticaRevelacaoPorto {
	/** Revela demanda e modificação ao abrir a ação de porto. */
	REVELAR_DEMANDA_E_MODIFICACAO_AO_ABRIR(true, true, false),
	/** Mantém a demanda oculta até a venda; modificação continua revelada ao abrir. */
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

	/** Indica se a demanda do porto é revelada ao abrir a ação de porto. */
	public boolean revelarDemandaAoAbrir() {
		return revelarDemandaAoAbrir;
	}

	/** Indica se a modificação do porto é revelada ao abrir a ação de porto. */
	public boolean revelarModificacaoAoAbrir() {
		return revelarModificacaoAoAbrir;
	}

	/** Indica se a demanda só é revelada no momento da venda. */
	public boolean revelarDemandaNaVenda() {
		return revelarDemandaNaVenda;
	}
}
