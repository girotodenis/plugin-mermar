package com.dsg.nexusmod.mermar.dominio.json;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Objeto JSON imutável do núcleo. Todos os valores são copiados em estruturas
 * imutáveis, garantindo cópias seguras para comandos, resultados, eventos e
 * snapshots autorizados.
 */
public final class ObjetoJson implements ValorJson {

	private static final ObjetoJson VAZIO = new ObjetoJson(Map.of());

	private final Map<String, ValorJson> valores;

	private ObjetoJson(Map<String, ValorJson> valores) {
		LinkedHashMap<String, ValorJson> copia = new LinkedHashMap<>();
		for (Map.Entry<String, ValorJson> entrada : valores.entrySet()) {
			requireKey(entrada.getKey());
			copia.put(entrada.getKey(), entrada.getValue() == null ? NuloJson.INSTANCE : entrada.getValue());
		}
		this.valores = Collections.unmodifiableMap(copia);
	}

	public static ObjetoJson empty() {
		return VAZIO;
	}

	public static Builder builder() {
		return new Builder();
	}

	public ValorJson get(String chave) {
		requireKey(chave);
		return valores.get(chave);
	}

	public Optional<String> getString(String chave) {
		return asType(chave, TextoJson.class).map(TextoJson::value);
	}

	public Optional<ObjetoJson> getObject(String chave) {
		return asType(chave, ObjetoJson.class);
	}

	public Optional<ListaJson> getArray(String chave) {
		return asType(chave, ListaJson.class);
	}

	public Optional<Boolean> getBoolean(String chave) {
		return asType(chave, BooleanoJson.class).map(BooleanoJson::value);
	}

	public Optional<BigDecimal> getNumber(String chave) {
		return asType(chave, NumeroJson.class).map(NumeroJson::value);
	}

	public String texto(String chave, String padrao) {
		return getString(chave).orElse(padrao);
	}

	public int inteiro(String chave, int padrao) {
		return getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	public boolean booleano(String chave, boolean padrao) {
		return getBoolean(chave).orElse(padrao);
	}

	public boolean contains(String chave) {
		requireKey(chave);
		return valores.containsKey(chave);
	}

	public Set<String> keys() {
		return valores.keySet();
	}

	public int size() {
		return valores.size();
	}

	public boolean isEmpty() {
		return valores.isEmpty();
	}

	/** Cópia segura e destacada deste objeto (o conteúdo é imutável). */
	public ObjetoJson copia() {
		return valores.isEmpty() ? VAZIO : new ObjetoJson(valores);
	}

	@Override
	public Object toJavaObject() {
		Map<String, Object> resultado = new LinkedHashMap<>();
		for (Map.Entry<String, ValorJson> entrada : valores.entrySet()) {
			resultado.put(entrada.getKey(), entrada.getValue().toJavaObject());
		}
		return Collections.unmodifiableMap(resultado);
	}

	@Override
	public boolean equals(Object outro) {
		return outro instanceof ObjetoJson objeto && valores.equals(objeto.valores);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(valores);
	}

	@Override
	public String toString() {
		return valores.toString();
	}

	private <T extends ValorJson> Optional<T> asType(String chave, Class<T> tipo) {
		ValorJson valor = get(chave);
		return tipo.isInstance(valor) ? Optional.of(tipo.cast(valor)) : Optional.empty();
	}

	private static void requireKey(String chave) {
		if (chave == null) {
			throw new IllegalArgumentException("key não pode ser nula");
		}
	}

	public static final class Builder {

		private final Map<String, ValorJson> valores = new LinkedHashMap<>();

		private Builder() {
		}

		public Builder put(String chave, String valor) {
			requireKey(chave);
			valores.put(chave, valor == null ? NuloJson.INSTANCE : new TextoJson(valor));
			return this;
		}

		public Builder put(String chave, boolean valor) {
			requireKey(chave);
			valores.put(chave, new BooleanoJson(valor));
			return this;
		}

		public Builder put(String chave, BigDecimal valor) {
			requireKey(chave);
			valores.put(chave, valor == null ? NuloJson.INSTANCE : new NumeroJson(valor));
			return this;
		}

		public Builder put(String chave, ValorJson valor) {
			requireKey(chave);
			valores.put(chave, valor == null ? NuloJson.INSTANCE : valor);
			return this;
		}

		public Builder putStrings(String chave, Collection<String> valoresTexto) {
			requireKey(chave);
			if (valoresTexto == null) {
				throw new IllegalArgumentException("values não pode ser nulo");
			}
			valores.put(chave, ListaJson.ofStrings(new ArrayList<>(valoresTexto)));
			return this;
		}

		public ObjetoJson build() {
			return valores.isEmpty() ? VAZIO : new ObjetoJson(valores);
		}
	}
}
