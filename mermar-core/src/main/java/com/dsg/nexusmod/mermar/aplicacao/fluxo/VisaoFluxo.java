package com.dsg.nexusmod.mermar.aplicacao.fluxo;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Preparacao;

/**
 * Projeção neutra da visão autorizada usada para decidir a etapa de fluxo.
 * Não contém JSON do transporte nem tipos de interface gráfica; o adaptador de
 * cada apresentação preenche este modelo a partir do snapshot autorizado.
 */
public final class VisaoFluxo {

	public record DecisaoFluxo(String id, String jogadorId, String descricao, List<String> opcoes,
			List<Integer> dadosSelecionaveis) {

		public DecisaoFluxo {
			id = id == null ? "" : id;
			jogadorId = jogadorId == null ? "" : jogadorId;
			descricao = descricao == null ? "" : descricao;
			opcoes = List.copyOf(opcoes == null ? List.of() : opcoes);
			dadosSelecionaveis = List.copyOf(dadosSelecionaveis == null ? List.of() : dadosSelecionaveis);
		}

		public String tipo() {
			return tipoDe(id);
		}
	}

	public record PreparacaoFluxo(boolean presente, String modoCapitaes, boolean revelada, boolean draftAtivo,
			String decisaoPendenteId, List<String> opcoes) {

		public PreparacaoFluxo {
			modoCapitaes = modoCapitaes == null ? "" : modoCapitaes;
			decisaoPendenteId = decisaoPendenteId == null ? "" : decisaoPendenteId;
			opcoes = List.copyOf(opcoes == null ? List.of() : opcoes);
		}

		public boolean selecaoInicialPendente() {
			return "LOTE_ESCOLHA".equalsIgnoreCase(modoCapitaes) && !revelada
					&& Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO.equals(decisaoPendenteId);
		}

		public static PreparacaoFluxo ausente() {
			return new PreparacaoFluxo(false, "", false, false, "", List.of());
		}
	}

	public record SelecaoEventoFluxo(boolean presente, boolean pendente, String responsavel,
			List<String> opcoes) {

		public SelecaoEventoFluxo {
			responsavel = responsavel == null ? "" : responsavel;
			opcoes = List.copyOf(opcoes == null ? List.of() : opcoes);
		}

		public static SelecaoEventoFluxo ausente() {
			return new SelecaoEventoFluxo(false, false, "", List.of());
		}
	}

	public record CombateFluxo(boolean presente, int numero, boolean encerrado, String agressor,
			String defensor, String papel, String desfecho, String participanteControlado) {

		public CombateFluxo {
			agressor = agressor == null ? "" : agressor;
			defensor = defensor == null ? "" : defensor;
			papel = papel == null ? "" : papel;
			desfecho = desfecho == null ? "" : desfecho;
			participanteControlado = participanteControlado == null ? "" : participanteControlado;
		}

		public static CombateFluxo ausente() {
			return new CombateFluxo(false, 0, true, "", "", "", "", "");
		}
	}

	public record ResumoFluxo(boolean presente, String id, boolean lido) {

		public ResumoFluxo {
			id = id == null ? "" : id;
		}

		public static ResumoFluxo ausente() {
			return new ResumoFluxo(false, "", false);
		}
	}

	public record FeedbackFluxo(boolean presente, String id) {

		public FeedbackFluxo {
			id = id == null ? "" : id;
		}

		public static FeedbackFluxo ausente() {
			return new FeedbackFluxo(false, "");
		}
	}

	private final String jogadorId;
	private final String estado;
	private final String jogadorAtivo;
	private final int acoesRestantes;
	private final boolean emCombate;
	private final String aguardandoJogador;
	private final String aguardandoDecisaoDe;
	private final DecisaoFluxo decisaoPendente;
	private final PreparacaoFluxo preparacao;
	private final SelecaoEventoFluxo selecaoEvento;
	private final CombateFluxo combate;
	private final ResumoFluxo resumo;
	private final FeedbackFluxo feedback;
	private final boolean sucessaoEscolhaPendente;

	private VisaoFluxo(Builder builder) {
		this.jogadorId = builder.jogadorId == null ? "" : builder.jogadorId;
		this.estado = builder.estado == null ? "" : builder.estado;
		this.jogadorAtivo = builder.jogadorAtivo == null ? "" : builder.jogadorAtivo;
		this.acoesRestantes = builder.acoesRestantes;
		this.emCombate = builder.emCombate;
		this.aguardandoJogador = builder.aguardandoJogador == null ? "" : builder.aguardandoJogador;
		this.aguardandoDecisaoDe = builder.aguardandoDecisaoDe == null ? "" : builder.aguardandoDecisaoDe;
		this.decisaoPendente = builder.decisaoPendente;
		this.preparacao = builder.preparacao == null ? PreparacaoFluxo.ausente() : builder.preparacao;
		this.selecaoEvento = builder.selecaoEvento == null
				? SelecaoEventoFluxo.ausente() : builder.selecaoEvento;
		this.combate = builder.combate == null ? CombateFluxo.ausente() : builder.combate;
		this.resumo = builder.resumo == null ? ResumoFluxo.ausente() : builder.resumo;
		this.feedback = builder.feedback == null ? FeedbackFluxo.ausente() : builder.feedback;
		this.sucessaoEscolhaPendente = builder.sucessaoEscolhaPendente;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static VisaoFluxo vazia() {
		return builder().build();
	}

	public String jogadorId() {
		return jogadorId;
	}

	public String estado() {
		return estado;
	}

	public boolean encerrada() {
		return "ENCERRADA".equalsIgnoreCase(estado);
	}

	public String jogadorAtivo() {
		return jogadorAtivo;
	}

	public int acoesRestantes() {
		return acoesRestantes;
	}

	public boolean emCombate() {
		return emCombate;
	}

	public String aguardandoJogador() {
		return aguardandoJogador;
	}

	public String aguardandoDecisaoDe() {
		return aguardandoDecisaoDe;
	}

	public DecisaoFluxo decisaoPendente() {
		return decisaoPendente;
	}

	public PreparacaoFluxo preparacao() {
		return preparacao;
	}

	public SelecaoEventoFluxo selecaoEvento() {
		return selecaoEvento;
	}

	public CombateFluxo combate() {
		return combate;
	}

	public ResumoFluxo resumo() {
		return resumo;
	}

	public FeedbackFluxo feedback() {
		return feedback;
	}

	public boolean sucessaoEscolhaPendente() {
		return sucessaoEscolhaPendente;
	}

	public static String tipoDe(String id) {
		if (id == null) {
			return "";
		}
		int corte = id.lastIndexOf('_');
		if (corte > 0 && corte < id.length() - 1) {
			String sufixo = id.substring(corte + 1);
			boolean numerico = true;
			for (int i = 0; i < sufixo.length(); i++) {
				if (!Character.isDigit(sufixo.charAt(i))) {
					numerico = false;
					break;
				}
			}
			if (numerico) {
				return id.substring(0, corte);
			}
		}
		return id;
	}

	public static final class Builder {

		private String jogadorId = "";
		private String estado = "";
		private String jogadorAtivo = "";
		private int acoesRestantes;
		private boolean emCombate;
		private String aguardandoJogador = "";
		private String aguardandoDecisaoDe = "";
		private DecisaoFluxo decisaoPendente;
		private PreparacaoFluxo preparacao;
		private SelecaoEventoFluxo selecaoEvento;
		private CombateFluxo combate;
		private ResumoFluxo resumo;
		private FeedbackFluxo feedback;
		private boolean sucessaoEscolhaPendente;

		public Builder jogadorId(String valor) {
			this.jogadorId = valor;
			return this;
		}

		public Builder estado(String valor) {
			this.estado = valor;
			return this;
		}

		public Builder jogadorAtivo(String valor) {
			this.jogadorAtivo = valor;
			return this;
		}

		public Builder acoesRestantes(int valor) {
			this.acoesRestantes = valor;
			return this;
		}

		public Builder emCombate(boolean valor) {
			this.emCombate = valor;
			return this;
		}

		public Builder aguardandoJogador(String valor) {
			this.aguardandoJogador = valor;
			return this;
		}

		public Builder aguardandoDecisaoDe(String valor) {
			this.aguardandoDecisaoDe = valor;
			return this;
		}

		public Builder decisaoPendente(DecisaoFluxo valor) {
			this.decisaoPendente = valor;
			return this;
		}

		public Builder preparacao(PreparacaoFluxo valor) {
			this.preparacao = valor;
			return this;
		}

		public Builder selecaoEvento(SelecaoEventoFluxo valor) {
			this.selecaoEvento = valor;
			return this;
		}

		public Builder combate(CombateFluxo valor) {
			this.combate = valor;
			return this;
		}

		public Builder resumo(ResumoFluxo valor) {
			this.resumo = valor;
			return this;
		}

		public Builder feedback(FeedbackFluxo valor) {
			this.feedback = valor;
			return this;
		}

		public Builder sucessaoEscolhaPendente(boolean valor) {
			this.sucessaoEscolhaPendente = valor;
			return this;
		}

		public VisaoFluxo build() {
			return new VisaoFluxo(this);
		}
	}

	@Override
	public String toString() {
		return "VisaoFluxo[jogador=" + jogadorId + ", estado=" + estado + ", ativo=" + jogadorAtivo
				+ ", acoes=" + acoesRestantes + ", combate=" + combate.presente()
				+ ", decisao=" + (decisaoPendente == null ? "" : decisaoPendente.id()) + "]";
	}

	public static void exigirNaoNulo(VisaoFluxo visao) {
		Objects.requireNonNull(visao, "visão de fluxo é obrigatória");
	}
}
