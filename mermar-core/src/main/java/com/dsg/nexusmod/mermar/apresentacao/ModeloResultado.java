package com.dsg.nexusmod.mermar.apresentacao;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/** Resultado tipado de um comando/evento entregue a uma tela. */
public record ModeloResultado(boolean aplicado, boolean duplicado, long sequencia,
		ObjetoApresentacao dados) {

	public ModeloResultado {
		dados = dados == null ? ObjetoApresentacao.empty() : dados;
	}

	public static ModeloResultado de(ResultadoJogo resultado) {
		return new ModeloResultado(resultado.aplicado(), resultado.duplicado(), resultado.sequencia(),
				ObjetoApresentacao.de(resultado.resultado()));
	}

	public static ModeloResultado deDocumento(ObjetoJson payload) {
		boolean aplicado = payload.getBoolean("aplicado").orElse(false);
		boolean duplicado = payload.getBoolean("duplicado").orElse(false);
		long sequencia = payload.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		ObjetoApresentacao dados = payload.getObject("resultado")
				.map(ObjetoApresentacao::de).orElse(ObjetoApresentacao.empty());
		return new ModeloResultado(aplicado, duplicado, sequencia, dados);
	}

	public Optional<String> getString(String chave) {
		return dados.getString(chave);
	}

	public Optional<Boolean> getBoolean(String chave) {
		return dados.getBoolean(chave);
	}

	public Optional<BigDecimal> getNumber(String chave) {
		return dados.getNumber(chave);
	}

	public Optional<ObjetoApresentacao> getObject(String chave) {
		return dados.getObject(chave);
	}

	public Optional<ListaApresentacao> getArray(String chave) {
		return dados.getArray(chave);
	}

	public boolean rejeitado() {
		return dados.getBoolean("rejeitado").orElse(false);
	}

	public String codigo() {
		return dados.getString("codigo").orElse("");
	}

	public String detalhe() {
		return dados.getString("detalhe").orElse("");
	}
}
