package com.dsg.nexusmod.mermar.dominio;

/** Realizações gerais que concedem um ponto de glória pública e uma carta. */
public enum MotivoGloria {
	COMBATE_VENCIDO("Derrotar e sobreviver a combate"),
	VENDA_DEMANDA("Vender ao menos três cartas da mercadoria em demanda"),
	SAQUE_MERCANTE("Saquear ao menos 12 ouros em ataque mercante"),
	MISSAO_CONCLUIDA("Concluir missão"),
	RUMOR_VERDADEIRO("Resolver rumor verdadeiro"),
	PRIMEIRA_FRAGATA_OU_GALEAO("Comprar fragata ou galeão pela primeira vez");

	private final String descricao;

	MotivoGloria(String descricao) {
		this.descricao = descricao;
	}

	/** Descrição textual da realização, exibida ao jogador. */
	public String descricao() {
		return descricao;
	}
}
