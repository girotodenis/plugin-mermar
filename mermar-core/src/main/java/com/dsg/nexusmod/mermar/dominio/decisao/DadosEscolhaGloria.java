package com.dsg.nexusmod.mermar.dominio.decisao;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Rumor;

/**
 * Dados imutáveis necessários para continuar uma escolha de efeito de glória;
 * ambos os rumores são opcionais (podem ser nulos quando a escolha não envolve
 * troca de rumor) e {@code dadosSelecionados} traz os índices de dados
 * escolhidos pelo jogador na decisão pendente.
 */
public record DadosEscolhaGloria(Rumor rumorAtual, Rumor rumorNovo, List<Integer> dadosSelecionados) {

	public DadosEscolhaGloria {
		dadosSelecionados = List.copyOf(
				Objects.requireNonNullElse(dadosSelecionados, List.of()));
	}

	/**
	 * Dados sem índices de dados selecionados.
	 *
	 * @param rumorAtual rumor atual do jogador, opcional
	 * @param rumorNovo  rumor novo oferecido, opcional
	 */
	public DadosEscolhaGloria(Rumor rumorAtual, Rumor rumorNovo) {
		this(rumorAtual, rumorNovo, List.of());
	}

	/**
	 * Instância sem rumores nem dados selecionados.
	 *
	 * @return dados vazios
	 */
	public static DadosEscolhaGloria vazios() {
		return new DadosEscolhaGloria(null, null, List.of());
	}

	/**
	 * Copia os dados com os índices de dados escolhidos pelo jogador.
	 *
	 * @param indices índices selecionados (nulo vira lista vazia)
	 * @return cópia com os índices selecionados
	 */
	public DadosEscolhaGloria comDadosSelecionados(List<Integer> indices) {
		return new DadosEscolhaGloria(rumorAtual, rumorNovo, indices);
	}
}
