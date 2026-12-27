package com.dsg.nexusmod.mermar.aplicacao.fluxo;

/**
 * Telas atualmente abertas na apresentação, informadas ao coordenador de
 * fluxo. É um retrato somente-leitura das flags de abertura; o coordenador usa
 * esse contexto para decidir entre abrir/atualizar/manter telas e para
 * suprimir decisões já dispensadas pelo jogador.
 */
public record ContextoTelasFluxo(boolean selecaoEventoAberta, boolean draftAberto,
		boolean selecaoCapitaesAberta, boolean combateAberto, boolean ataqueAberto, boolean resumoAberto,
		boolean comercioAberto, boolean relatorioAberto, boolean recrutamentoAberto,
		boolean resolucaoRumorAberta, boolean resolucaoMissaoAberta, boolean gloriaAberta,
		boolean feedbackAberto) {

	/** Contexto com nenhuma tela aberta (todos os flags falsos). */
	public static ContextoTelasFluxo nenhum() {
		return new ContextoTelasFluxo(false, false, false, false, false, false, false, false, false, false,
				false, false, false);
	}

	/** Inicia o construtor fluente de contexto. */
	public static Builder builder() {
		return new Builder();
	}

	public static final class Builder {

		private boolean selecaoEventoAberta;
		private boolean draftAberto;
		private boolean selecaoCapitaesAberta;
		private boolean combateAberto;
		private boolean ataqueAberto;
		private boolean resumoAberto;
		private boolean comercioAberto;
		private boolean relatorioAberto;
		private boolean recrutamentoAberto;
		private boolean resolucaoRumorAberta;
		private boolean resolucaoMissaoAberta;
		private boolean gloriaAberta;
		private boolean feedbackAberto;

		public Builder selecaoEventoAberta(boolean valor) {
			this.selecaoEventoAberta = valor;
			return this;
		}

		public Builder draftAberto(boolean valor) {
			this.draftAberto = valor;
			return this;
		}

		public Builder selecaoCapitaesAberta(boolean valor) {
			this.selecaoCapitaesAberta = valor;
			return this;
		}

		public Builder combateAberto(boolean valor) {
			this.combateAberto = valor;
			return this;
		}

		public Builder ataqueAberto(boolean valor) {
			this.ataqueAberto = valor;
			return this;
		}

		public Builder resumoAberto(boolean valor) {
			this.resumoAberto = valor;
			return this;
		}

		public Builder comercioAberto(boolean valor) {
			this.comercioAberto = valor;
			return this;
		}

		public Builder relatorioAberto(boolean valor) {
			this.relatorioAberto = valor;
			return this;
		}

		public Builder recrutamentoAberto(boolean valor) {
			this.recrutamentoAberto = valor;
			return this;
		}

		public Builder resolucaoRumorAberta(boolean valor) {
			this.resolucaoRumorAberta = valor;
			return this;
		}

		public Builder resolucaoMissaoAberta(boolean valor) {
			this.resolucaoMissaoAberta = valor;
			return this;
		}

		public Builder gloriaAberta(boolean valor) {
			this.gloriaAberta = valor;
			return this;
		}

		public Builder feedbackAberto(boolean valor) {
			this.feedbackAberto = valor;
			return this;
		}

		public ContextoTelasFluxo build() {
			return new ContextoTelasFluxo(selecaoEventoAberta, draftAberto, selecaoCapitaesAberta,
					combateAberto, ataqueAberto, resumoAberto, comercioAberto, relatorioAberto,
					recrutamentoAberto, resolucaoRumorAberta, resolucaoMissaoAberta, gloriaAberta,
					feedbackAberto);
		}
	}
}
