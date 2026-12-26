package com.dsg.nexusmod.mermar.dominio.decisao;

import com.dsg.nexusmod.mermar.dominio.Rumor;

/** Dados imutáveis necessários para continuar uma escolha de efeito de glória. */
public record DadosEscolhaGloria(Rumor rumorAtual, Rumor rumorNovo) {

	public static DadosEscolhaGloria vazios() {
		return new DadosEscolhaGloria(null, null);
	}
}
