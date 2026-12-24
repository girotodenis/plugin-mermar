package com.dsg.nexusmod.mermar.dominio;

/**
 * Ponto único de decisão do IM-27/DR-07: limites de gasto do ouro enterrado
 * por local/tipo e exceções locais de enterro. O padrão restringe tudo ao
 * próprio porto de origem até a confirmação da tabela oficial.
 */
public enum PoliticaOuroEnterrado {
	SOMENTE_PORTO_ORIGEM(true),
	EXIGIR_TABELA_LOCAL_E_TIPO(false);

	public static final PoliticaOuroEnterrado PADRAO = SOMENTE_PORTO_ORIGEM;

	private final boolean regraAtual;

	PoliticaOuroEnterrado(boolean regraAtual) {
		this.regraAtual = regraAtual;
	}

	public boolean usaRegraAtual() {
		return regraAtual;
	}

	public boolean permiteEnterro(String portoAtual, String portoOrigem) {
		if (!regraAtual) {
			throw new IllegalStateException("Exceções locais de enterro pendentes de decisão (DR-07/IM-27)");
		}
		return mesmoPorto(portoAtual, portoOrigem);
	}

	public boolean permiteGasto(String portoAtual, String portoOrigem, TipoGastoOuro tipo) {
		if (!regraAtual) {
			throw new IllegalStateException(
					"Limites de gasto do ouro enterrado por local/tipo pendentes de decisão (DR-07/IM-27)");
		}
		return mesmoPorto(portoAtual, portoOrigem);
	}

	private static boolean mesmoPorto(String portoAtual, String portoOrigem) {
		return portoAtual != null && portoOrigem != null && !portoAtual.isBlank() && !portoOrigem.isBlank()
				&& portoAtual.trim().equals(portoOrigem.trim());
	}
}
