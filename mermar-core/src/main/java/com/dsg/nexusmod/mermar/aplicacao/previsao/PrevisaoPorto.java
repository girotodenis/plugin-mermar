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

	public static int precoCompraUnitario(InterpretacaoPrecoCompra interpretacao, int quantidadeNaOferta,
			int quantidadeSelecionada) {
		return RegrasComercioPorto.precoUnitarioCompra(interpretacao, quantidadeNaOferta,
				Math.max(1, quantidadeSelecionada));
	}

	public static int precoVendaUnitario(boolean emDemanda) {
		return RegrasComercioPorto.precoVendaBase(emDemanda);
	}

	public static int custoCompra(int quantidadeSelecionada, int precoUnitario) {
		return Math.max(0, quantidadeSelecionada) * Math.max(0, precoUnitario);
	}

	public static int totalVenda(int quantidade, boolean emDemanda) {
		return Math.max(0, quantidade) * precoVendaUnitario(emDemanda);
	}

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
