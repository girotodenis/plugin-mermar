package com.dsg.nexusmod.mermar.dominio.erro;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.RegraJogoException;

/**
 * Erro de domínio tipado: código, mensagem pública e contexto opcional de
 * diagnóstico (identificadores, campos, valores). O contexto nunca altera a
 * mensagem pública nem o JSON de erro; serve apenas a uso interno e testes.
 * A tradução para o contrato público existente acontece em
 * {@link #paraRegraJogoException()} e no construtor
 * {@link RegraJogoException#RegraJogoException(ErroDominio)}.
 */
public record ErroDominio(CodigoErro codigo, String mensagem, Map<String, String> contexto) {

	public ErroDominio {
		Objects.requireNonNull(codigo, "código é obrigatório");
		// Cópia ordenada e não modificável: o contexto recebido não é retido e não
		// pode ser alterado por quem chamou.
		contexto = contexto == null || contexto.isEmpty()
				? Map.of()
				: Collections.unmodifiableMap(new LinkedHashMap<>(contexto));
	}

	/**
	 * Cria um erro sem contexto de diagnóstico.
	 *
	 * @param codigo código de domínio, obrigatório
	 * @param mensagem mensagem pública do erro
	 * @return erro de domínio com contexto vazio
	 * @throws NullPointerException se {@code codigo} for nulo
	 */
	public static ErroDominio de(CodigoErro codigo, String mensagem) {
		return new ErroDominio(codigo, mensagem, Map.of());
	}

	/**
	 * Retorna uma nova instância com a chave de contexto adicionada ou removida,
	 * sem mutar este erro.
	 *
	 * @param chave chave de diagnóstico, não nula e não em branco
	 * @param valor valor a registrar, ou {@code null} para remover a chave
	 * @return novo erro com o contexto atualizado
	 * @throws NullPointerException se {@code chave} for nula
	 * @throws IllegalArgumentException se {@code chave} for em branco
	 */
	public ErroDominio comContexto(String chave, String valor) {
		Objects.requireNonNull(chave, "chave de contexto é obrigatória");
		if (chave.isBlank()) {
			throw new IllegalArgumentException("chave de contexto não pode ser em branco");
		}
		Map<String, String> copia = new LinkedHashMap<>(contexto);
		if (valor == null) {
			copia.remove(chave);
		} else {
			copia.put(chave, valor);
		}
		return new ErroDominio(codigo, mensagem, copia);
	}

	/**
	 * Consulta um valor de diagnóstico do contexto.
	 *
	 * @param chave chave consultada
	 * @return valor registrado para a chave, ou vazio
	 */
	public Optional<String> contexto(String chave) {
		return Optional.ofNullable(contexto.get(chave));
	}

	/**
	 * Traduz este erro para a exceção pública de regra de jogo preservando
	 * código, mensagem e contexto.
	 *
	 * @return exceção de regra de jogo equivalente
	 */
	public RegraJogoException paraRegraJogoException() {
		return new RegraJogoException(this);
	}
}
