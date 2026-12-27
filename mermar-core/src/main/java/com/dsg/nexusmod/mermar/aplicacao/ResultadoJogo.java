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
 *
 * <p>{@code duplicado} sinaliza reenvio idempotente da mesma sequência pelo
 * mesmo jogador; {@code aplicado} indica se a intenção produziu efeito. O
 * documento {@code resultado} é uma cópia defensiva e carrega o payload
 * específico de cada caso de uso, inclusive chaves de rejeição ({@code rejeitado}
 * e {@code codigo}) quando a regra recusa o comando sem lançar exceção.</p>
 */
public record ResultadoJogo(boolean aplicado, boolean duplicado, long sequencia, ObjetoJson resultado) {

	public ResultadoJogo {
		resultado = resultado == null ? ObjetoJson.empty() : resultado.copia();
	}

	/**
	 * Converte o resultado produzido pela fronteira do agregado.
	 *
	 * @param resultado resultado do comando devolvido por {@link Partida}
	 * @return resultado tipado correspondente
	 * @throws NullPointerException se {@code resultado} for {@code null}
	 */
	public static ResultadoJogo de(Partida.ResultadoComando resultado) {
		Objects.requireNonNull(resultado, "resultado do comando é obrigatório");
		return new ResultadoJogo(resultado.aplicado(), resultado.duplicado(), resultado.sequencia(),
				resultado.resultado());
	}

	/** Reconverte para o tipo de retorno do agregado sem alterar campos. */
	public Partida.ResultadoComando paraDominio() {
		return new Partida.ResultadoComando(aplicado, duplicado, sequencia, resultado);
	}

	/** Indica que o comando foi recusado pela regra (chave {@code rejeitado}). */
	public boolean rejeitado() {
		return resultado.getBoolean("rejeitado").orElse(false);
	}

	/** Código de rejeição de regra; vazio quando não rejeitado ou ausente. */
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

	/** Serializa o envelope completo do resultado para transporte. */
	public ObjetoJson paraJson() {
		return ObjetoJson.builder()
				.put("aplicado", aplicado)
				.put("duplicado", duplicado)
				.put("sequencia", BigDecimal.valueOf(sequencia))
				.put("resultado", resultado)
				.build();
	}
}
