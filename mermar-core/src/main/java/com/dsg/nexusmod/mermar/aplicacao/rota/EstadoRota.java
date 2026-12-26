package com.dsg.nexusmod.mermar.aplicacao.rota;

/** Projeção neutra do estado público relevante para a rota de movimento. */
public record EstadoRota(String zonaAtual, boolean emCombate, boolean encerrada,
		String aguardandoJogador, String aguardandoDecisaoDe, String jogadorAtivo, int acoesRestantes) {

	public EstadoRota {
		zonaAtual = zonaAtual == null ? "" : zonaAtual;
		aguardandoJogador = aguardandoJogador == null ? "" : aguardandoJogador;
		aguardandoDecisaoDe = aguardandoDecisaoDe == null ? "" : aguardandoDecisaoDe;
		jogadorAtivo = jogadorAtivo == null ? "" : jogadorAtivo;
	}
}
