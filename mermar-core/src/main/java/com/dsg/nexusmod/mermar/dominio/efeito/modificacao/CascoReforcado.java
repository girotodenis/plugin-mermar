package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.RegrasEstaleiro;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;

public enum CascoReforcado implements AbsorcaoImpactoModificacao, ReativacaoModificacao {
	INSTANCIA;

	private static final String PARAMETRO_ABSORVE_IMPACTO = "absorve-impacto";
	private static final String PARAMETRO_CUSTO_REATIVACAO = "custo-reativacao";
	private static final String CHAVE_ESTADO_USADO = "cascoReforcadoUsado";

	@Override
	public TipoModificacao tipo() {
		return TipoModificacao.CASCO_REFORCADO;
	}

	@Override
	public boolean regraConfirmada(Map<String, String> parametros) {
		return RegrasModificacao.parametroInteiro(parametros, PARAMETRO_ABSORVE_IMPACTO, 0) > 0;
	}

	@Override
	public boolean ativo(Map<String, String> parametros, boolean usado) {
		return regraConfirmada(parametros) && !usado;
	}

	@Override
	public int custoReativacao(Map<String, String> parametros) {
		return RegrasEstaleiro.custoReativarCasco(RegrasModificacao.parametroInteiro(parametros,
				PARAMETRO_CUSTO_REATIVACAO, TipoModificacao.CUSTO_REATIVACAO_CASCO));
	}

	@Override
	public String chaveEstadoUsado() {
		return CHAVE_ESTADO_USADO;
	}
}
