package com.dsg.nexusmod.mermar.aplicacao.previsao;

/** Previsão da operação de missão conforme conclusão e progresso autorizados. */
public final class PrevisaoMissao {

	private PrevisaoMissao() {
	}

	public static boolean usaRastrearNoMar(String conclusao) {
		return "RASTREAR_NO_MAR".equalsIgnoreCase(conclusao == null ? "" : conclusao.trim());
	}

	public static String operacaoPorto(String conclusao, int postosEstabelecidos, int postosNecessarios) {
		if ("PROGRESSO_EM_PORTOS".equalsIgnoreCase(conclusao == null ? "" : conclusao.trim())
				&& postosNecessarios > 0 && postosEstabelecidos < postosNecessarios) {
			return "PROGRESSO";
		}
		return "CONCLUIR";
	}
}
