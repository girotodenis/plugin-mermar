package com.dsg.nexusmod.mermar.aplicacao.previsao;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.InterpretacaoPrecoCompra;
import com.dsg.nexusmod.mermar.dominio.RegrasComercioPorto;

/**
 * Previsões de disponibilidade, preço e limites do porto. Reaproveita as
 * regras autoritativas de comércio e distingue a previsão (para habilitar a
 * interface e explicar bloqueios) da validação final feita pelo agregado.
 */
public final class PrevisaoPorto {

	private PrevisaoPorto() {
	}

	/**
	 * Condição base de qualquer operação de porto. Ordem: estado ausente →
	 * sem conexão → partida encerrada → identidade ausente → decisão pendente →
	 * fora do turno → fora do porto.
	 */
	public static Disponibilidade operacao(ContextoOperacaoPorto contexto) {
		if (contexto == null) {
			return Disponibilidade.bloqueado("SEM_ESTADO", "Aguardando o estado da partida.");
		}
		if (!contexto.conectado()) {
			return Disponibilidade.bloqueado("SEM_CONEXAO", "Sem conexão ativa para enviar comandos.");
		}
		if (contexto.encerrada()) {
			return Disponibilidade.bloqueado("PARTIDA_ENCERRADA", "Partida encerrada.");
		}
		if (contexto.meuId().isBlank()) {
			return Disponibilidade.bloqueado("AGUARDANDO_ESTADO", "Aguardando o estado da partida.");
		}
		if (contexto.decisaoPendente()) {
			return Disponibilidade.bloqueado("DECISAO_PENDENTE",
					"Resolva a decisão pendente antes de agir no porto.");
		}
		if (!contexto.meuTurnoNoPorto()) {
			return Disponibilidade.bloqueado("FORA_DO_TURNO",
					"Aguarde sua vez para realizar operações no porto.");
		}
		if (!contexto.emPorto()) {
			return Disponibilidade.bloqueado("FORA_DO_PORTO",
					"O navio precisa estar em um porto para negociar.");
		}
		return Disponibilidade.ok();
	}

	/**
	 * Prevê venda: além da condição base, bloqueia vendas em porto com demanda
	 * trocada, compra em andamento ou venda já realizada nesta ação de porto.
	 */
	public static Disponibilidade venda(ContextoOperacaoPorto contexto) {
		Disponibilidade base = operacao(contexto);
		if (!base.disponivel()) {
			return base;
		}
		if (contexto.vendasBloqueadas()) {
			return Disponibilidade.bloqueado("VENDAS_BLOQUEADAS",
					"Novas vendas estão bloqueadas neste porto após a troca de demanda.");
		}
		if (contexto.compraEmAndamento()) {
			return Disponibilidade.bloqueado("COMPRA_EM_ANDAMENTO",
					"Conclua a consulta de compra antes de iniciar outra atividade.");
		}
		if (contexto.atividadeUsada(AcaoPorto.ATIVIDADE_VENDER)) {
			return Disponibilidade.bloqueado("ATIVIDADE_REPETIDA",
					"A venda já foi realizada nesta ação de porto.");
		}
		return Disponibilidade.ok();
	}

	/** Prevê consulta da oferta de compra (bloqueia se já usada ou já consultada). */
	public static Disponibilidade consultaCompra(ContextoOperacaoPorto contexto) {
		Disponibilidade base = operacao(contexto);
		if (!base.disponivel()) {
			return base;
		}
		if (contexto.atividadeUsada(AcaoPorto.ATIVIDADE_COMPRAR)) {
			return Disponibilidade.bloqueado("ATIVIDADE_REPETIDA",
					"A compra já foi realizada nesta ação de porto.");
		}
		if (contexto.compraEmAndamento()) {
			return Disponibilidade.bloqueado("OFERTA_JA_CONSULTADA", "A oferta já está consultada.");
		}
		return Disponibilidade.ok();
	}

	/** Prevê confirmação da compra (exige oferta consultada e compra não usada). */
	public static Disponibilidade confirmarCompra(ContextoOperacaoPorto contexto) {
		Disponibilidade base = operacao(contexto);
		if (!base.disponivel()) {
			return base;
		}
		if (contexto.atividadeUsada(AcaoPorto.ATIVIDADE_COMPRAR)) {
			return Disponibilidade.bloqueado("ATIVIDADE_REPETIDA",
					"A compra já foi realizada nesta ação de porto.");
		}
		if (!contexto.compraEmAndamento()) {
			return Disponibilidade.bloqueado("OFERTA_NAO_CONSULTADA",
					"Consulte a oferta antes de confirmar");
		}
		return Disponibilidade.ok();
	}

	/**
	 * Prevê ajuste de quantidade selecionada de um grupo na oferta: exige
	 * oferta em andamento, não ultrapassa a quantidade ofertada e respeita o
	 * espaço livre no porão ao adicionar (delta positivo).
	 */
	public static Disponibilidade adicionarCargaCompra(ContextoOperacaoPorto contexto, boolean compraEmAndamento,
			int quantidadeNaOferta, int quantidadeSelecionadaNoGrupo, int totalSelecionado, int delta) {
		Disponibilidade base = operacao(contexto);
		if (!base.disponivel()) {
			return base;
		}
		if (!compraEmAndamento) {
			return Disponibilidade.bloqueado("OFERTA_NAO_CONSULTADA",
					"Consulte a oferta antes de escolher as cargas.");
		}
		int novo = Math.max(0, quantidadeSelecionadaNoGrupo + delta);
		if (novo > quantidadeNaOferta) {
			return Disponibilidade.bloqueado("LIMITE_OFERTA",
					"Só há " + quantidadeNaOferta + " unidade(s) na oferta.");
		}
		if (novo > quantidadeSelecionadaNoGrupo && totalSelecionado >= contexto.espacoLivreNoPorao()) {
			return Disponibilidade.bloqueado("PORAO_CHEIO",
					"Espaço insuficiente no porão (livre: " + contexto.espacoLivreNoPorao() + ").");
		}
		return Disponibilidade.ok();
	}

	public static boolean temMercadoriaParaVender(List<String> idsCarga) {
		if (idsCarga == null) {
			return false;
		}
		return idsCarga.stream().anyMatch(id -> id != null && !id.isBlank());
	}

	/** Preço unitário de compra (quantidade selecionada mínima de 1 para cálculo). */
	public static int precoCompraUnitario(InterpretacaoPrecoCompra interpretacao, int quantidadeNaOferta,
			int quantidadeSelecionada) {
		return RegrasComercioPorto.precoUnitarioCompra(interpretacao, quantidadeNaOferta,
				Math.max(1, quantidadeSelecionada));
	}

	/** Preço unitário de venda conforme demanda do porto. */
	public static int precoVendaUnitario(boolean emDemanda) {
		return RegrasComercioPorto.precoVendaBase(emDemanda);
	}

	/** Custo total de compra; quantidades/preços negativos viram zero. */
	public static int custoCompra(int quantidadeSelecionada, int precoUnitario) {
		return Math.max(0, quantidadeSelecionada) * Math.max(0, precoUnitario);
	}

	/** Total de venda; quantidade negativa vira zero. */
	public static int totalVenda(int quantidade, boolean emDemanda) {
		return Math.max(0, quantidade) * precoVendaUnitario(emDemanda);
	}

	/** Prevê venda pelo menu: bloqueia se já vendido no turno ou porão vazio. */
	public static Disponibilidade venderNoMenu(boolean jaVendeuNoTurno, boolean temMercadoria) {
		if (jaVendeuNoTurno) {
			return Disponibilidade.bloqueado("ATIVIDADE_REPETIDA",
					"Já vendeu mercadorias neste turno");
		}
		if (!temMercadoria) {
			return Disponibilidade.bloqueado("PORAO_VAZIO",
					"Sem mercadorias no porão para vender");
		}
		return Disponibilidade.ok();
	}

	public static Disponibilidade recrutarNoMenu(boolean jaRecrutouNoTurno, boolean tripulacaoDisponivel,
			int capacidadeTripulacao, int tripulacaoAtual) {
		if (jaRecrutouNoTurno) {
			return Disponibilidade.bloqueado("ATIVIDADE_REPETIDA",
					"Já recrutou tripulação neste turno");
		}
		if (tripulacaoDisponivel && capacidadeTripulacao > 0 && tripulacaoAtual >= capacidadeTripulacao) {
			return Disponibilidade.bloqueado("TRIPULACAO_COMPLETA",
					"Tripulação já está completa");
		}
		return Disponibilidade.ok();
	}

	public static Disponibilidade reivindicarMissaoNoMenu(boolean jaTentouNoTurno, int missoesDisponiveis) {
		if (jaTentouNoTurno) {
			return Disponibilidade.bloqueado("ATIVIDADE_REPETIDA",
					"Já tentou reivindicar missão neste turno");
		}
		if (missoesDisponiveis <= 0) {
			return Disponibilidade.bloqueado("SEM_MISSAO",
					"Nenhuma missão disponível neste porto");
		}
		return Disponibilidade.ok();
	}
}
