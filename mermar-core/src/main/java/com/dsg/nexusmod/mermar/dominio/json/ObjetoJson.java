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

	/**
	 * Objeto vazio compartilhado.
	 *
	 * @return instância imutável sem chaves
	 */
	public static ObjetoJson empty() {
		return VAZIO;
	}

	/**
	 * Abre um builder mutável para montar um objeto JSON; eventos e resultados
	 * usam o builder para ganhar legibilidade na borda.
	 *
	 * @return novo builder vazio
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Obtém o valor bruto de uma chave.
	 *
	 * @param chave nome da chave, não nulo
	 * @return valor JSON da chave, ou {@code null} se ausente
	 * @throws IllegalArgumentException se {@code chave} for nulo
	 */
	public ValorJson get(String chave) {
		requireKey(chave);
		return valores.get(chave);
	}

	/**
	 * Lê uma chave textual, tolerando ausência ou tipo divergente.
	 *
	 * @param chave nome da chave
	 * @return texto da chave, ou vazio
	 */
	public Optional<String> getString(String chave) {
		return asType(chave, TextoJson.class).map(TextoJson::value);
	}

	/**
	 * Lê uma chave como objeto JSON, tolerando ausência ou tipo divergente.
	 *
	 * @param chave nome da chave
	 * @return objeto JSON aninhado, ou vazio
	 */
	public Optional<ObjetoJson> getObject(String chave) {
		return asType(chave, ObjetoJson.class);
	}

	/**
	 * Lê uma chave como lista JSON, tolerando ausência ou tipo divergente.
	 *
	 * @param chave nome da chave
	 * @return lista JSON aninhada, ou vazio
	 */
	public Optional<ListaJson> getArray(String chave) {
		return asType(chave, ListaJson.class);
	}

	/**
	 * Lê uma chave booleana, tolerando ausência ou tipo divergente.
	 *
	 * @param chave nome da chave
	 * @return booleano da chave, ou vazio
	 */
	public Optional<Boolean> getBoolean(String chave) {
		return asType(chave, BooleanoJson.class).map(BooleanoJson::value);
	}

	/**
	 * Lê uma chave numérica exata, tolerando ausência ou tipo divergente.
	 *
	 * @param chave nome da chave
	 * @return número da chave, ou vazio
	 */
	public Optional<BigDecimal> getNumber(String chave) {
		return asType(chave, NumeroJson.class).map(NumeroJson::value);
	}

	/**
	 * Lê um texto com valor padrão quando a chave falta ou não é textual.
	 *
	 * @param chave nome da chave
	 * @param padrao valor devolvido na ausência ou divergência de tipo
	 * @return texto encontrado ou {@code padrao}
	 */
	public String texto(String chave, String padrao) {
		return getString(chave).orElse(padrao);
	}

	/**
	 * Lê um inteiro por truncamento do número textual armazenado; devolve o
	 * padrão quando a chave falta ou não é numérica.
	 *
	 * @param chave nome da chave
	 * @param padrao valor devolvido na ausência ou divergência de tipo
	 * @return inteiro encontrado ou {@code padrao}
	 */
	public int inteiro(String chave, int padrao) {
		return getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	/**
	 * Lê um booleano com valor padrão quando a chave falta ou não é booleana.
	 *
	 * @param chave nome da chave
	 * @param padrao valor devolvido na ausência ou divergência de tipo
	 * @return booleano encontrado ou {@code padrao}
	 */
	public boolean booleano(String chave, boolean padrao) {
		return getBoolean(chave).orElse(padrao);
	}

	/**
	 * Indica se a chave existe, inclusive quando seu valor é {@link NuloJson}.
	 *
	 * @param chave nome da chave, não nulo
	 * @return {@code true} se a chave estiver presente
	 * @throws IllegalArgumentException se {@code chave} for nulo
	 */
	public boolean contains(String chave) {
		requireKey(chave);
		return valores.containsKey(chave);
	}

	/**
	 * Visão ordenada e não modificável das chaves na ordem de inserção.
	 *
	 * @return conjunto imutável de chaves
	 */
	public Set<String> keys() {
		return valores.keySet();
	}

	/**
	 * Quantidade de chaves do objeto.
	 *
	 * @return tamanho do objeto
	 */
	public int size() {
		return valores.size();
	}

	/**
	 * Indica se o objeto não tem chaves.
	 *
	 * @return {@code true} quando vazio
	 */
	public boolean isEmpty() {
		return valores.isEmpty();
	}

	/** Cópia segura e destacada deste objeto (o conteúdo é imutável). */
	public ObjetoJson copia() {
		return valores.isEmpty() ? VAZIO : new ObjetoJson(valores);
	}

	/** Converte para mapa Java não modificável, preservando a ordem das chaves. */
	@Override
	public Object toJavaObject() {
		Map<String, Object> resultado = new LinkedHashMap<>();
		for (Map.Entry<String, ValorJson> entrada : valores.entrySet()) {
			resultado.put(entrada.getKey(), entrada.getValue().toJavaObject());
		}
		return Collections.unmodifiableMap(resultado);
	}

	/** Igualdade estrutural por chaves, valores e ordem de inserção. */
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

	// Acessores tipados são tolerantes: tipo divergente vira Optional.empty() em
	// vez de exceção, deixando a validação semântica para o agregado.
	private <T extends ValorJson> Optional<T> asType(String chave, Class<T> tipo) {
		ValorJson valor = get(chave);
		return tipo.isInstance(valor) ? Optional.of(tipo.cast(valor)) : Optional.empty();
	}

	private static void requireKey(String chave) {
		if (chave == null) {
			throw new IllegalArgumentException("key não pode ser nula");
		}
	}

	/**
	 * Builder mutável e não thread-safe de {@link ObjetoJson}; cada {@code put}
	 * retorna o próprio builder e valores nulos viram {@link NuloJson#INSTANCE}.
	 */
	public static final class Builder {

		private final Map<String, ValorJson> valores = new LinkedHashMap<>();

		private Builder() {
		}

		/**
		 * Define uma chave textual; valor nulo vira {@link NuloJson#INSTANCE}.
		 *
		 * @param chave nome da chave, não nulo
		 * @param valor texto (pode ser nulo)
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} for nulo
		 */
		public Builder put(String chave, String valor) {
			requireKey(chave);
			valores.put(chave, valor == null ? NuloJson.INSTANCE : new TextoJson(valor));
			return this;
		}

		/**
		 * Define uma chave booleana.
		 *
		 * @param chave nome da chave, não nulo
		 * @param valor booleano
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} for nulo
		 */
		public Builder put(String chave, boolean valor) {
			requireKey(chave);
			valores.put(chave, new BooleanoJson(valor));
			return this;
		}

		/**
		 * Define uma chave numérica; valor nulo vira {@link NuloJson#INSTANCE}.
		 *
		 * @param chave nome da chave, não nulo
		 * @param valor número (pode ser nulo)
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} for nulo
		 */
		public Builder put(String chave, BigDecimal valor) {
			requireKey(chave);
			valores.put(chave, valor == null ? NuloJson.INSTANCE : new NumeroJson(valor));
			return this;
		}

		/**
		 * Define uma chave com valor JSON arbitrário; nulo vira
		 * {@link NuloJson#INSTANCE}.
		 *
		 * @param chave nome da chave, não nulo
		 * @param valor valor JSON (pode ser nulo)
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} for nulo
		 */
		public Builder put(String chave, ValorJson valor) {
			requireKey(chave);
			valores.put(chave, valor == null ? NuloJson.INSTANCE : valor);
			return this;
		}

		/**
		 * Define uma chave como lista de textos (textos nulos viram nulo JSON).
		 *
		 * @param chave nome da chave, não nulo
		 * @param valoresTexto textos da lista, não pode ser nulo
		 * @return este builder
		 * @throws IllegalArgumentException se a chave ou a coleção forem nulas
		 */
		public Builder putStrings(String chave, Collection<String> valoresTexto) {
			requireKey(chave);
			if (valoresTexto == null) {
				throw new IllegalArgumentException("values não pode ser nulo");
			}
			valores.put(chave, ListaJson.ofStrings(new ArrayList<>(valoresTexto)));
			return this;
		}

		/**
		 * Constrói o objeto imutável com o conteúdo atual do builder.
		 *
		 * @return objeto JSON imutável; o vazio compartilhado quando sem chaves
		 */
		public ObjetoJson build() {
			return valores.isEmpty() ? VAZIO : new ObjetoJson(valores);
		}
	}
}
