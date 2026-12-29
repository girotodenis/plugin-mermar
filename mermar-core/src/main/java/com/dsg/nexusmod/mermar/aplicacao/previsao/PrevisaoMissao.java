package com.dsg.nexusmod.mermar.aplicacao.previsao;

/**
 * Previsão da operação de missão conforme conclusão e progresso autorizados.
 * Decide apenas qual operação sugerir ({@code PROGRESSO} x {@code CONCLUIR}) e
 * se a conclusão exige rastreio no mar.
 */
public final class PrevisaoMissao {

	private PrevisaoMissao() {
	}

	/** Conclusão {@code RASTREAR_NO_MAR} indica que a missão se resolve rastreando no mar. */
	public static boolean usaRastrearNoMar(String conclusao) {
		return "RASTREAR_NO_MAR".equalsIgnoreCase(conclusao == null ? "" : conclusao.trim());
	}

	/**
	 * Sugere {@code PROGRESSO} quando a conclusão é {@code PROGRESSO_EM_PORTOS}
	 * e ainda faltam postos; caso contrário, sugere {@code CONCLUIR}.
	 */
	public static String operacaoPorto(String conclusao, int postosEstabelecidos, int postosNecessarios) {
		if ("PROGRESSO_EM_PORTOS".equalsIgnoreCase(conclusao == null ? "" : conclusao.trim())
				&& postosNecessarios > 0 && postosEstabelecidos < postosNecessarios) {
			return "PROGRESSO";
		}
		return "CONCLUIR";
	}
}
