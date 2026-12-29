package com.dsg.nexusmod.mermar.apresentacao;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/** Resultado tipado de um comando/evento entregue a uma tela. */
public record ModeloResultado(boolean aplicado, boolean duplicado, long sequencia,
		ObjetoApresentacao dados) {

	/**
	 * Normaliza dados nulos para objeto vazio.
	 */
	public ModeloResultado {
		dados = dados == null ? ObjetoApresentacao.empty() : dados;
	}

	/**
	 * Converte o resultado de aplicação do domínio em modelo neutro de tela.
	 *
	 * @param resultado resultado tipado do caso de uso
	 * @return modelo de resultado equivalente
	 */
	public static ModeloResultado de(ResultadoJogo resultado) {
		return new ModeloResultado(resultado.aplicado(), resultado.duplicado(), resultado.sequencia(),
				ObjetoApresentacao.de(resultado.resultado()));
	}

	/**
	 * Lê o payload de resposta do protocolo/host: {@code aplicado} e
	 * {@code duplicado} (default {@code false}), {@code sequencia} (default
	 * {@code 0}) e {@code resultado} como objeto de dados (default vazio).
	 *
	 * @param payload documento neutro da resposta
	 * @return modelo de resultado
	 * @throws NullPointerException se {@code payload} for {@code null}
	 */
	public static ModeloResultado deDocumento(ObjetoJson payload) {
		boolean aplicado = payload.getBoolean("aplicado").orElse(false);
		boolean duplicado = payload.getBoolean("duplicado").orElse(false);
		long sequencia = payload.getNumber("sequencia").map(BigDecimal::longValue).orElse(0L);
		ObjetoApresentacao dados = payload.getObject("resultado")
				.map(ObjetoApresentacao::de).orElse(ObjetoApresentacao.empty());
		return new ModeloResultado(aplicado, duplicado, sequencia, dados);
	}

	/**
	 * @param chave chave consultada nos dados do resultado
	 * @return texto da chave, se presente e do tipo texto
	 */
	public Optional<String> getString(String chave) {
		return dados.getString(chave);
	}

	/**
	 * @param chave chave consultada nos dados do resultado
	 * @return booleano da chave, se presente e do tipo indicador
	 */
	public Optional<Boolean> getBoolean(String chave) {
		return dados.getBoolean(chave);
	}

	/**
	 * @param chave chave consultada nos dados do resultado
	 * @return número da chave, se presente e do tipo numérico
	 */
	public Optional<BigDecimal> getNumber(String chave) {
		return dados.getNumber(chave);
	}

	/**
	 * @param chave chave consultada nos dados do resultado
	 * @return objeto filho da chave, se presente
	 */
	public Optional<ObjetoApresentacao> getObject(String chave) {
		return dados.getObject(chave);
	}

	/**
	 * @param chave chave consultada nos dados do resultado
	 * @return lista filha da chave, se presente
	 */
	public Optional<ListaApresentacao> getArray(String chave) {
		return dados.getArray(chave);
	}

	/**
	 * @return {@code true} quando os dados indicam {@code rejeitado = true}
	 */
	public boolean rejeitado() {
		return dados.getBoolean("rejeitado").orElse(false);
	}

	/**
	 * @return código de rejeição/erro em {@code dados.codigo} ou string vazia
	 */
	public String codigo() {
		return dados.getString("codigo").orElse("");
	}

	/**
	 * @return detalhe textual de {@code dados.detalhe} ou string vazia
	 */
	public String detalhe() {
		return dados.getString("detalhe").orElse("");
	}
}
