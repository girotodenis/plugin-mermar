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
		contexto = contexto == null || contexto.isEmpty()
				? Map.of()
				: Collections.unmodifiableMap(new LinkedHashMap<>(contexto));
	}

	public static ErroDominio de(CodigoErro codigo, String mensagem) {
		return new ErroDominio(codigo, mensagem, Map.of());
	}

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

	public Optional<String> contexto(String chave) {
		return Optional.ofNullable(contexto.get(chave));
	}

	public RegraJogoException paraRegraJogoException() {
		return new RegraJogoException(this);
	}
}
