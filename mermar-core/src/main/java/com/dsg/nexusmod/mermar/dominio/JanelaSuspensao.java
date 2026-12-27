package com.dsg.nexusmod.mermar.dominio;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Janela de suspensão de uma resolução: efeitos que exigem escolha param a
 * resolução neste ponto e só continuam quando o participante responsável
 * responde. A continuação recebe a opção escolhida e deve apenas concluir o
 * efeito já calculado (sem repetir rolagens). Infraestrutura externa das fases
 * 09–11, retornada por {@link GanchosPartida}; os fluxos internos usam
 * decisões tipadas em {@code dominio.decisao}.
 */
public final class JanelaSuspensao {

	private final String id;
	private final String jogadorId;
	private final String descricao;
	private final List<String> opcoes;
	private final List<Integer> dadosSelecionaveis;
	private final BiConsumer<String, List<Integer>> continuacao;
	private final Consumer<String> validador;

	/** Janela simples sem validador nem seleção de dados. */
	public JanelaSuspensao(String id, String jogadorId, String descricao, List<String> opcoes,
			Consumer<String> continuacao) {
		this(id, jogadorId, descricao, opcoes, continuacao, null);
	}

	/** Janela sem seleção de dados, com validador opcional da opção escolhida. */
	public JanelaSuspensao(String id, String jogadorId, String descricao, List<String> opcoes,
			Consumer<String> continuacao, Consumer<String> validador) {
		this(id, jogadorId, descricao, opcoes, List.of(),
				continuacao == null ? null : (opcao, dados) -> continuacao.accept(opcao), validador);
	}

	/**
	 * Janela completa: opção escolhida e, opcionalmente, índices de dados
	 * selecionáveis (sem duplicatas e não negativos). Continuador ausente vira
	 * no-op.
	 */
	public JanelaSuspensao(String id, String jogadorId, String descricao, List<String> opcoes,
			List<Integer> dadosSelecionaveis, BiConsumer<String, List<Integer>> continuacao,
			Consumer<String> validador) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da janela de suspensão é obrigatório");
		}
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador da janela de suspensão é obrigatório");
		}
		if (descricao == null || descricao.isBlank()) {
			throw new IllegalArgumentException("descrição da janela de suspensão é obrigatória");
		}
		this.id = id.trim();
		this.jogadorId = jogadorId.trim();
		this.descricao = descricao.trim();
		this.opcoes = opcoes == null ? List.of() : List.copyOf(opcoes);
		LinkedHashSet<Integer> dados = new LinkedHashSet<>();
		if (dadosSelecionaveis != null) {
			for (Integer indice : dadosSelecionaveis) {
				if (indice == null || indice < 0) {
					throw new IllegalArgumentException("Índice de dado inválido na janela: " + indice);
				}
				dados.add(indice);
			}
		}
		this.dadosSelecionaveis = List.copyOf(dados);
		this.continuacao = Objects.requireNonNullElse(continuacao,
				(opcao, selecionados) -> {
				});
		this.validador = validador;
	}

	/** Janela sem continuador (útil quando apenas suspende para exibir decisão). */
	public static JanelaSuspensao de(String id, String jogadorId, String descricao, List<String> opcoes) {
		return new JanelaSuspensao(id, jogadorId, descricao, opcoes, null);
	}

	public String id() {
		return id;
	}

	public String jogadorId() {
		return jogadorId;
	}

	public String descricao() {
		return descricao;
	}

	public List<String> opcoes() {
		return opcoes;
	}

	public List<Integer> dadosSelecionaveis() {
		return dadosSelecionaveis;
	}

	BiConsumer<String, List<Integer>> continuacao() {
		return continuacao;
	}

	Consumer<String> validador() {
		return validador;
	}

	Partida.DecisaoPendente decisaoPendente() {
		return new Partida.DecisaoPendente(id, jogadorId, descricao, opcoes, dadosSelecionaveis);
	}
}
