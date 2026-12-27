package com.dsg.nexusmod.mermar.dominio.decisao;

import com.dsg.nexusmod.mermar.dominio.Rumor;

/**
 * Dados imutáveis necessários para continuar uma escolha de efeito de glória;
 * ambos os rumores são opcionais (podem ser nulos quando a escolha não envolve
 * troca de rumor).
 */
public record DadosEscolhaGloria(Rumor rumorAtual, Rumor rumorNovo) {

	/**
	 * Instância sem rumores associados (ambos nulos).
	 *
	 * @return dados vazios
	 */
	public static DadosEscolhaGloria vazios() {
		return new DadosEscolhaGloria(null, null);
	}
}
