package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.efeito.modificacao.AplicacaoNavioModificacao;
import com.dsg.nexusmod.mermar.dominio.efeito.modificacao.RegistroModificacoes;

/**
 * Modificações de embarcação conforme a tabela 8.4 das regras. Os detalhes e
 * condições individuais de cada ficha continuam pendentes de confirmação no
 * catálogo; aqui ficam registrados apenas os efeitos gerais confirmados.
 */
public enum TipoModificacao {
	DORMITORIOS_EXTRAS("Dormitórios extras",
			"Aumenta a capacidade de tripulação em 1; a tripulação extra precisa ser recrutada"),
	VELAS_E_AMARRACOES_AVANCADAS("Velas e amarrações avançadas", "Aumenta a manobrabilidade em 1"),
	CASCO_REFORCADO("Casco reforçado",
			"Pode absorver um impacto após a localização ser determinada; reativação custa 3 ouros no porto"),
	PORAO_ESTENDIDO("Porão estendido", "Aumenta a capacidade e o local de carga em 1"),
	PUAS("Puas", "Pode causar um impacto após declaração de fuga; é reativada depois do combate"),
	ABERTURA_PARA_CANHAO_EXTRA("Abertura para canhão extra",
			"Aumenta a capacidade e o local de canhões em 1"),
	CANHOES_GIRATORIOS("Canhões giratórios",
			"Antes do Combate de Tripulação (no mar), rola 2 dados e inflige 1 impacto à Tripulação inimiga; não pode ser usada em Ataques Mercantes"),
	ARMAS_DE_LONGO_ALCANCE("Armas de longo alcance",
			"Antes da primeira rodada naval, rola 1 dado por Canhão e inflige 1 impacto por sucesso; não pode ser usada em Ataques Mercantes");

	public static final int LIMITE_POR_EMBARCACAO = 5;
	public static final int CUSTO_REATIVACAO_CASCO = 3;

	private final String rotulo;
	private final String efeito;

	TipoModificacao(String rotulo, String efeito) {
		this.rotulo = rotulo;
		this.efeito = efeito;
	}

	/** Rótulo em português da modificação. */
	public String rotulo() {
		return rotulo;
	}

	/** Descrição do efeito geral confirmado da modificação. */
	public String efeito() {
		return efeito;
	}

	/**
	 * Aplica o efeito geral confirmado da modificação aos valores atuais do
	 * navio, respeitando o limite de 5 das regras.
	 */
	public Navio aplicar(Navio navio) {
		Objects.requireNonNull(navio, "navio é obrigatório");
		return RegistroModificacoes.PADRAO.capacidade(this, AplicacaoNavioModificacao.class)
				.map(capacidade -> capacidade.aplicar(navio))
				.orElse(navio);
	}
}
