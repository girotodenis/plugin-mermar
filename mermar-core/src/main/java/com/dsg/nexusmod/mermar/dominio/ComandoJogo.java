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

	public static ComandoJogo de(ObjetoJson documento) {
		return documento == null ? null : new ComandoJogo(documento);
	}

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

	public boolean contem(String chave) {
		return documento.contains(chave);
	}

	public Optional<String> texto(String chave) {
		return documento.getString(chave);
	}

	public Optional<BigDecimal> numero(String chave) {
		return documento.getNumber(chave);
	}

	public Optional<Boolean> booleano(String chave) {
		return documento.getBoolean(chave);
	}

	public Optional<ObjetoJson> objeto(String chave) {
		return documento.getObject(chave);
	}

	public Optional<ListaJson> lista(String chave) {
		return documento.getArray(chave);
	}

	public ObjetoJson.Builder copiaBuilder() {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (String chave : documento.keys()) {
			builder.put(chave, documento.get(chave));
		}
		return builder;
	}

	public ComandoJogo com(String chave, ValorJson valor) {
		return new ComandoJogo(copiaBuilder().put(chave, valor).build());
	}

	public ComandoJogo comTexto(String chave, String valor) {
		return com(chave, new TextoJson(valor));
	}

	public ComandoJogo comAtividade(String atividade) {
		return comTexto("atividade", atividade);
	}
}
