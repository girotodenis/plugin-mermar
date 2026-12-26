package com.dsg.nexusmod.mermar.dominio;

import java.util.Objects;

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
			"Podem causar impacto em tripulação no combate de abordagem, conforme seu teste"),
	ARMAS_DE_LONGO_ALCANCE("Armas de longo alcance",
			"Disparam antes da primeira rodada naval, conforme o teste e as restrições do efeito");

	public static final int LIMITE_POR_EMBARCACAO = 5;
	public static final int CUSTO_REATIVACAO_CASCO = 3;

	private final String rotulo;
	private final String efeito;

	TipoModificacao(String rotulo, String efeito) {
		this.rotulo = rotulo;
		this.efeito = efeito;
	}

	public String rotulo() {
		return rotulo;
	}

	public String efeito() {
		return efeito;
	}

	/**
	 * Aplica o efeito geral confirmado da modificação aos valores atuais do
	 * navio, respeitando o limite de 5 das regras.
	 */
	public Navio aplicar(Navio navio) {
		Objects.requireNonNull(navio, "navio é obrigatório");
		return switch (this) {
			case DORMITORIOS_EXTRAS -> new Navio(navio.id(), navio.tipo(), navio.rigidez(), navio.carga(),
					incrementar(navio.tripulacao()), navio.canhoes(), navio.manobrabilidade(), navio.placeholder(),
					navio.miniaturas());
			case VELAS_E_AMARRACOES_AVANCADAS -> new Navio(navio.id(), navio.tipo(), navio.rigidez(), navio.carga(),
					navio.tripulacao(), navio.canhoes(), incrementar(navio.manobrabilidade()), navio.placeholder(),
					navio.miniaturas());
			case PORAO_ESTENDIDO -> new Navio(navio.id(), navio.tipo(), navio.rigidez(),
					incrementar(navio.carga()), navio.tripulacao(), navio.canhoes(), navio.manobrabilidade(),
					navio.placeholder(), navio.miniaturas());
			case ABERTURA_PARA_CANHAO_EXTRA -> new Navio(navio.id(), navio.tipo(), navio.rigidez(), navio.carga(),
					navio.tripulacao(), incrementar(navio.canhoes()), navio.manobrabilidade(), navio.placeholder(),
					navio.miniaturas());
			case CASCO_REFORCADO, PUAS, CANHOES_GIRATORIOS, ARMAS_DE_LONGO_ALCANCE -> navio;
		};
	}

	private static int incrementar(int valor) {
		return Math.min(Navio.VALOR_MAXIMO, valor + 1);
	}
}
