package com.dsg.nexusmod.mermar.dominio;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Ficha do jogo base. {@code placeholder=true} indica apenas que o texto ainda
 * depende de conferência oficial; dados estruturados como a mercadoria de uma
 * ficha de {@link TipoFicha#DEMANDA} (consultada em
 * {@link Catalogo#mercadoriaDaFicha(String)}) continuam aplicáveis.
 */
public record Ficha(String id, TipoFicha tipo, String descricao, boolean placeholder, Nacao nacionalidade,
		String posicao, Integer valor, Map<String, String> metadados) {

	public static final String DESCRICAO_PENDENTE = "[placeholder] Ficha pendente de confirmação";

	public Ficha {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da ficha é obrigatório");
		}
		Objects.requireNonNull(tipo, "tipo da ficha é obrigatório");
		if (descricao == null || descricao.isBlank()) {
			throw new IllegalArgumentException("descrição da ficha é obrigatória");
		}
		nacionalidade = nacionalidade == null ? Nacao.DESCONHECIDA : nacionalidade;
		posicao = posicao == null ? "" : posicao.trim();
		if (valor != null && valor < 0) {
			throw new IllegalArgumentException("Valor da ficha não pode ser negativo: " + valor);
		}
		Map<String, String> copia = new LinkedHashMap<>();
		if (metadados != null) {
			metadados.forEach((chave, conteudo) -> {
				if (chave != null && !chave.isBlank() && conteudo != null && !conteudo.isBlank()) {
					copia.put(chave.trim(), conteudo.trim());
				}
			});
		}
		metadados = Map.copyOf(copia);
	}

	/** Construtor de conveniência sem posição, valor nem metadados. */
	public Ficha(String id, TipoFicha tipo, String descricao, boolean placeholder, Nacao nacionalidade) {
		this(id, tipo, descricao, placeholder, nacionalidade, "", null, Map.of());
	}

	/** Construtor de conveniência com nacionalidade desconhecida. */
	public Ficha(String id, TipoFicha tipo, String descricao, boolean placeholder) {
		this(id, tipo, descricao, placeholder, Nacao.DESCONHECIDA);
	}

	/** Cria ficha placeholder com descrição pendente e nacionalidade desconhecida. */
	public static Ficha placeholder(String id, TipoFicha tipo) {
		return new Ficha(id, tipo, DESCRICAO_PENDENTE, true, Nacao.DESCONHECIDA);
	}

	/** Valor do metadado informado (chave em trim), ou {@code null}. */
	public String metadado(String nome) {
		return nome == null ? null : metadados.get(nome.trim());
	}

	/** Indica se a nacionalidade foi efetivamente impressa/transcrita na ficha. */
	public boolean nacionalidadeConhecida() {
		return nacionalidade != Nacao.DESCONHECIDA;
	}
}
