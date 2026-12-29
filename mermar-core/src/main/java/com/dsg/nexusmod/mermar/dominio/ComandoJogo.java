package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Intenção tipada enviada ao agregado autoritativo. Encapsula uma cópia segura
 * do documento neutro do comando e valida o campo {@code acao} sob demanda,
 * preservando a rejeição observável quando ele está ausente.
 */
public final class ComandoJogo {

	private final ObjetoJson documento;

	private ComandoJogo(ObjetoJson documento) {
		this.documento = Objects.requireNonNull(documento, "documento do comando é obrigatório").copia();
	}

	/**
	 * Envolve o documento neutro do comando; {@code null} é devolvido como
	 * {@code null} (comportamento preservado).
	 */
	public static ComandoJogo de(ObjetoJson documento) {
		return documento == null ? null : new ComandoJogo(documento);
	}

	/** Cria o comando mínimo contendo apenas o campo {@code acao}. */
	public static ComandoJogo deAcao(String acao) {
		return new ComandoJogo(ObjetoJson.builder().put("acao", acao).build());
	}

	/** Documento neutro imutável; cópia defensiva já garantida na construção. */
	public ObjetoJson documento() {
		return documento;
	}

	/** Ação normalizada (trim) do comando, ou vazio quando ausente/em branco. */
	public Optional<String> acao() {
		return documento.getString("acao").map(String::trim).filter(texto -> !texto.isEmpty());
	}

	/** Indica se o documento contém a chave informada, mesmo com valor nulo. */
	public boolean contem(String chave) {
		return documento.contains(chave);
	}

	/** Valor textual da chave, se presente e compatível. */
	public Optional<String> texto(String chave) {
		return documento.getString(chave);
	}

	/** Valor numérico da chave, se presente e compatível. */
	public Optional<BigDecimal> numero(String chave) {
		return documento.getNumber(chave);
	}

	/** Valor booleano da chave, se presente e compatível. */
	public Optional<Boolean> booleano(String chave) {
		return documento.getBoolean(chave);
	}

	/** Objeto JSON aninhado da chave, se presente. */
	public Optional<ObjetoJson> objeto(String chave) {
		return documento.getObject(chave);
	}

	/** Lista JSON aninhada da chave, se presente. */
	public Optional<ListaJson> lista(String chave) {
		return documento.getArray(chave);
	}

	/** Builder iniciado com cópia de todas as chaves do documento atual. */
	public ObjetoJson.Builder copiaBuilder() {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (String chave : documento.keys()) {
			builder.put(chave, documento.get(chave));
		}
		return builder;
	}

	/** Devolve novo comando com a chave substituída/inserida, sem alterar o original. */
	public ComandoJogo com(String chave, ValorJson valor) {
		return new ComandoJogo(copiaBuilder().put(chave, valor).build());
	}

	/** Devolve novo comando com a chave definida como texto. */
	public ComandoJogo comTexto(String chave, String valor) {
		return com(chave, new TextoJson(valor));
	}

	/** Devolve novo comando com o campo {@code atividade} preenchido. */
	public ComandoJogo comAtividade(String atividade) {
		return comTexto("atividade", atividade);
	}
}
