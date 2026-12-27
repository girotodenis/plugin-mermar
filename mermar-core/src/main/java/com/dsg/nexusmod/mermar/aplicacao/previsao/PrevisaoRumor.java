package com.dsg.nexusmod.mermar.aplicacao.previsao;

import com.dsg.nexusmod.mermar.dominio.RegrasRumor;

/** Previsão da atividade de rumor (custo/requisitos) sem executar a ação. */
/**
 * Previsão da atividade de rumor (custo/requisitos) sem executar a ação.
 * Reutiliza {@link RegrasRumor} para o custo; a cobrança/efeito efetivos são
 * validados pelo agregado.
 */
public final class PrevisaoRumor {

	private PrevisaoRumor() {
	}

	/** Custo de obter rumor conforme estado/local (abandono, bruxas, curação). */
	public static int custoObterRumor(boolean abandonado, boolean muitasBruxas, boolean zonaCuracao) {
		return RegrasRumor.custoObterRumor(abandonado, muitasBruxas, zonaCuracao);
	}

	/**
	 * Prevê se obter rumor está disponível. A ordem de checagem é: partida
	 * encerrada → decisão pendente → turno → porto → atividade já usada →
	 * baralho vazio → ouro suficiente para o custo (custo negativo normalizado
	 * para zero).
	 */
	public static Disponibilidade obterRumor(boolean emPorto, boolean atividadeUsada, boolean meuTurno,
			boolean decisaoPendente, boolean encerrada, int ouroDisponivel, int custo, boolean baralhoVazio) {
		if (encerrada) {
			return Disponibilidade.bloqueado("PARTIDA_ENCERRADA", "Partida encerrada.");
		}
		if (decisaoPendente) {
			return Disponibilidade.bloqueado("DECISAO_PENDENTE",
					"Resolva a decisão pendente antes de agir no porto.");
		}
		if (!meuTurno) {
			return Disponibilidade.bloqueado("FORA_DO_TURNO",
					"Aguarde sua vez para realizar operações no porto.");
		}
		if (!emPorto) {
			return Disponibilidade.bloqueado("FORA_DO_PORTO",
					"O navio precisa estar em um porto para negociar.");
		}
		if (atividadeUsada) {
			return Disponibilidade.bloqueado("ATIVIDADE_REPETIDA",
					"A atividade de obter rumor já foi realizada nesta ação de porto.");
		}
		if (baralhoVazio) {
			return Disponibilidade.bloqueado("CONTEUDO_INSUFICIENTE", "Baralho de rumores esgotado");
		}
		if (ouroDisponivel < Math.max(0, custo)) {
			return Disponibilidade.bloqueado("OURO_INSUFICIENTE",
					"Ouro insuficiente para obter rumor: custo " + custo + ", disponível " + ouroDisponivel);
		}
		return Disponibilidade.ok();
	}

	/** Investigações via ação {@code RASTREAR} são tratadas como rastreio de rumor. */
	public static boolean investigaRastreando(String acaoRumor) {
		return "RASTREAR".equalsIgnoreCase(acaoRumor == null ? "" : acaoRumor.trim());
	}

	/** Operação sugerida de investigação: {@code RASTREAR} ou {@code INVESTIGAR}. */
	public static String operacaoInvestigacaoRumor(String acaoRumor) {
		return investigaRastreando(acaoRumor) ? "RASTREAR" : "INVESTIGAR";
	}
}
