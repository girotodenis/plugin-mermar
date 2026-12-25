package com.dsg.nexusmod.mermar.aplicacao;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Resultado tipado de um caso de uso autoritativo. Preserva o contrato
 * observável do agregado ({@code aplicado}, {@code duplicado}, {@code sequencia}
 * e {@code resultado}) sem expor o agregado nem entidades completas.
 */
public record ResultadoJogo(boolean aplicado, boolean duplicado, long sequencia, ObjetoJson resultado) {

	public ResultadoJogo {
		resultado = resultado == null ? ObjetoJson.empty() : resultado.copia();
	}

	public static ResultadoJogo de(Partida.ResultadoComando resultado) {
		Objects.requireNonNull(resultado, "resultado do comando é obrigatório");
		return new ResultadoJogo(resultado.aplicado(), resultado.duplicado(), resultado.sequencia(),
				resultado.resultado());
	}

	public Partida.ResultadoComando paraDominio() {
		return new Partida.ResultadoComando(aplicado, duplicado, sequencia, resultado);
	}

	public boolean rejeitado() {
		return resultado.getBoolean("rejeitado").orElse(false);
	}

	public String codigoRejeicao() {
		return resultado.getString("codigo").orElse("");
	}

	public String jogador() {
		return resultado.getString("jogador").orElse("");
	}

	public String acao() {
		return resultado.getString("acao").orElse("");
	}

	public String detalhe() {
		return resultado.getString("detalhe").orElse("");
	}

	public Optional<String> opcao() {
		return resultado.getString("opcao");
	}

	public Optional<String> texto(String chave) {
		return resultado.getString(chave);
	}

	public Optional<Boolean> booleano(String chave) {
		return resultado.getBoolean(chave);
	}

	public Optional<BigDecimal> numero(String chave) {
		return resultado.getNumber(chave);
	}

	public Optional<ObjetoJson> objeto(String chave) {
		return resultado.getObject(chave);
	}

	public ObjetoJson paraJson() {
		return ObjetoJson.builder()
				.put("aplicado", aplicado)
				.put("duplicado", duplicado)
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("resultado", resultado)
				.build();
	}
}
