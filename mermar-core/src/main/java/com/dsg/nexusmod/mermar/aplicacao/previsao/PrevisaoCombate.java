package com.dsg.nexusmod.mermar.aplicacao.previsao;

import java.util.List;
import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.Combate;

/**
 * Previsão das ações legais de combate, reutilizando as regras autoritativas
 * de {@link Combate}. Serve para habilitar/explicar a interface; a validação
 * final continua no agregado.
 */
public final class PrevisaoCombate {

	private PrevisaoCombate() {
	}

	/** Lista os nomes das ações legais no contexto informado. */
	public static List<String> acoesLegais(int rodada, boolean mastrosDestruidos, boolean tripulacaoZero,
			boolean podeFugir, int canhoesAtuais) {
		return Combate.acoesLegais(rodada, mastrosDestruidos, tripulacaoZero, podeFugir, canhoesAtuais)
				.stream().map(Enum::name).toList();
	}

	/**
	 * Avalia uma ação de combate pelo nome (sem diferenciar caixa). Se não for
	 * permitida, devolve o primeiro motivo aplicável na ordem: ação inválida,
	 * falta de canhões para ATIRAR, restrição da primeira rodada, mastros
	 * destruídos, falta de tripulação para ABORDAR e fuga proibida.
	 */
	public static Disponibilidade acao(String acao, int rodada, boolean mastrosDestruidos,
			boolean tripulacaoZero, boolean podeFugir, int canhoesAtuais) {
		Combate.Acao tipo;
		try {
			tipo = Combate.Acao.valueOf(acao == null ? "" : acao.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return Disponibilidade.bloqueado("COMBATE_ACAO_INVALIDA", "Ação de combate inválida: " + acao);
		}
		if (Combate.acaoPermitida(rodada, tipo, mastrosDestruidos, tripulacaoZero, podeFugir, canhoesAtuais)) {
			return Disponibilidade.ok();
		}
		if (tipo == Combate.Acao.ATIRAR) {
			return Disponibilidade.bloqueado("COMBATE_SEM_CANHOES",
					"ATIRAR exige canhões ativos após a primeira rodada");
		}
		if (rodada <= 1) {
			return Disponibilidade.bloqueado("COMBATE_PRIMEIRA_RODADA",
					"Na primeira rodada só é permitido ATIRAR");
		}
		if (mastrosDestruidos) {
			return Disponibilidade.bloqueado("COMBATE_MASTROS_DESTRUIDOS",
					"Mastros destruídos impedem ABORDAR e FUGIR");
		}
		if (tipo == Combate.Acao.ABORDAR) {
			return Disponibilidade.bloqueado("COMBATE_SEM_TRIPULACAO",
					"ABORDAR exige tripulação");
		}
		return Disponibilidade.bloqueado("COMBATE_FUGA_PROIBIDA", "FUGIR não está permitido agora");
	}

	/**
	 * Verifica se o jogador pode resolver a decisão de combate pendente:
	 * exige prefixo {@code COMBATE_}, combate não encerrado e decisão própria
	 * (quando o responsável é conhecido).
	 */
	public static Disponibilidade resolverDecisao(String decisaoId, String jogadorDecisao, String meuId,
			boolean encerrado) {
		if (decisaoId == null || decisaoId.isBlank() || !decisaoId.startsWith("COMBATE_")) {
			return Disponibilidade.bloqueado("SEM_DECISAO_COMBATE",
					"Nenhuma decisão de combate pendente");
		}
		if (encerrado) {
			return Disponibilidade.bloqueado("COMBATE_ENCERRADO", "Combate encerrado");
		}
		if (jogadorDecisao != null && !jogadorDecisao.isBlank() && meuId != null && !meuId.isBlank()
				&& !jogadorDecisao.equals(meuId)) {
			return Disponibilidade.bloqueado("NAO_E_MINHA_DECISAO",
					"Aguardando a decisão de " + jogadorDecisao);
		}
		return Disponibilidade.ok();
	}
}
