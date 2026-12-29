package com.dsg.nexusmod.mermar.apresentacao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.json.BooleanoJson;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NuloJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Modelo neutro de objeto de apresentação consumido por telas/controllers.
 * Não expõe JSON do host nem tipos gráficos; oferece leitura tipada e cópia
 * defensiva, além de conversão de/para o documento neutro do núcleo.
 */
public final class ObjetoApresentacao implements ValorApresentacao {

	private static final ObjetoApresentacao VAZIO = new ObjetoApresentacao(Map.of());

	private final Map<String, ValorApresentacao> valores;

	private ObjetoApresentacao(Map<String, ValorApresentacao> valores) {
		LinkedHashMap<String, ValorApresentacao> copia = new LinkedHashMap<>();
		for (Map.Entry<String, ValorApresentacao> entrada : valores.entrySet()) {
			if (entrada.getKey() == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			copia.put(entrada.getKey(),
					entrada.getValue() == null ? AusenteApresentacao.INSTANCE : entrada.getValue());
		}
		this.valores = Collections.unmodifiableMap(copia);
	}

	/**
	 * @return instância vazia compartilhada e imutável
	 */
	public static ObjetoApresentacao empty() {
		return VAZIO;
	}

	/**
	 * Alias de compatibilidade para {@link #empty()}.
	 *
	 * @return instância vazia compartilhada e imutável
	 */
	public static ObjetoApresentacao vazio() {
		return VAZIO;
	}

	/**
	 * @return novo builder com ordem de inserção preservada
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Converte um objeto do documento neutro do domínio, preservando a ordem
	 * das chaves e mapeando valores nulos para
	 * {@link AusenteApresentacao#INSTANCE}.
	 *
	 * @param objeto objeto do documento neutro
	 * @return objeto de apresentação imutável
	 * @throws NullPointerException se {@code objeto} for {@code null}
	 */
	public static ObjetoApresentacao de(ObjetoJson objeto) {
		Objects.requireNonNull(objeto, "objeto é obrigatório");
		if (objeto.isEmpty()) {
			return VAZIO;
		}
		LinkedHashMap<String, ValorApresentacao> convertidos = new LinkedHashMap<>();
		for (String chave : objeto.keys()) {
			convertidos.put(chave, converter(objeto.get(chave)));
		}
		return new ObjetoApresentacao(convertidos);
	}

	/**
	 * Converte um valor do documento neutro para a hierarquia de apresentação:
	 * nulo vira ausente; texto, número, booleano, lista e objeto são mapeados
	 * recursivamente; tipos desconhecidos viram texto via {@code String.valueOf}.
	 *
	 * @param valor valor do documento neutro (pode ser {@code null})
	 * @return valor de apresentação correspondente
	 */
	static ValorApresentacao converter(ValorJson valor) {
		if (valor == null || valor instanceof NuloJson) {
			return AusenteApresentacao.INSTANCE;
		}
		if (valor instanceof TextoJson texto) {
			return new TextoApresentacao(texto.value());
		}
		if (valor instanceof NumeroJson numero) {
			return new NumeroApresentacao(numero.value());
		}
		if (valor instanceof BooleanoJson booleano) {
			return new IndicadorApresentacao(booleano.value());
		}
		if (valor instanceof ListaJson lista) {
			return ListaApresentacao.de(lista);
		}
		if (valor instanceof ObjetoJson objeto) {
			return de(objeto);
		}
		return new TextoApresentacao(String.valueOf(valor.toJavaObject()));
	}

	/**
	 * Operação inversa de {@link #converter(ValorJson)}: {@code null} e
	 * {@link AusenteApresentacao} viram {@code NuloJson}; os demais tipos são
	 * convertidos recursivamente.
	 *
	 * @param valor valor de apresentação (pode ser {@code null})
	 * @return valor equivalente do documento neutro
	 */
	static ValorJson paraValorJson(ValorApresentacao valor) {
		if (valor == null || valor instanceof AusenteApresentacao) {
			return NuloJson.INSTANCE;
		}
		if (valor instanceof TextoApresentacao texto) {
			return new TextoJson(texto.value());
		}
		if (valor instanceof NumeroApresentacao numero) {
			return new NumeroJson(numero.value());
		}
		if (valor instanceof IndicadorApresentacao indicador) {
			return new BooleanoJson(indicador.value());
		}
		if (valor instanceof ListaApresentacao lista) {
			return lista.paraListaJson();
		}
		if (valor instanceof ObjetoApresentacao objeto) {
			return objeto.paraObjetoJson();
		}
		return new TextoJson(String.valueOf(valor.toJavaObject()));
	}

	/**
	 * Converte para o documento neutro do domínio preservando a ordem de
	 * inserção das chaves.
	 *
	 * @return objeto JSON neutro equivalente
	 */
	public ObjetoJson paraObjetoJson() {
		LinkedHashMap<String, ValorJson> convertidos = new LinkedHashMap<>();
		for (Map.Entry<String, ValorApresentacao> entrada : valores.entrySet()) {
			convertidos.put(entrada.getKey(), paraValorJson(entrada.getValue()));
		}
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (Map.Entry<String, ValorJson> entrada : convertidos.entrySet()) {
			builder.put(entrada.getKey(), entrada.getValue());
		}
		return builder.build();
	}

	/**
	 * Retorna uma cópia com a chave definida para o texto informado, mantendo a
	 * posição original da chave ou acrescentando-a ao final. Valor {@code null}
	 * vira {@link AusenteApresentacao#INSTANCE}.
	 *
	 * @param chave chave a definir
	 * @param valor texto do valor
	 * @return novo objeto imutável
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public ObjetoApresentacao com(String chave, String valor) {
		return emCopia().put(chave, valor).build();
	}

	/**
	 * Retorna uma cópia com a chave definida para o indicador booleano
	 * informado, mantendo a posição original da chave ou acrescentando-a ao
	 * final.
	 *
	 * @param chave chave a definir
	 * @param valor valor booleano
	 * @return novo objeto imutável
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public ObjetoApresentacao com(String chave, boolean valor) {
		return emCopia().put(chave, valor).build();
	}

	/**
	 * Retorna uma cópia com a chave definida para o número informado, mantendo a
	 * posição original da chave ou acrescentando-a ao final. Valor {@code null}
	 * vira {@link AusenteApresentacao#INSTANCE}.
	 *
	 * @param chave chave a definir
	 * @param valor número decimal
	 * @return novo objeto imutável
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public ObjetoApresentacao com(String chave, BigDecimal valor) {
		return emCopia().put(chave, valor).build();
	}

	/**
	 * Retorna uma cópia com a chave definida para o valor de apresentação
	 * informado, mantendo a posição original da chave ou acrescentando-a ao
	 * final. Valor {@code null} vira
	 * {@link AusenteApresentacao#INSTANCE}.
	 *
	 * @param chave chave a definir
	 * @param valor valor de apresentação
	 * @return novo objeto imutável
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public ObjetoApresentacao com(String chave, ValorApresentacao valor) {
		return emCopia().put(chave, valor).build();
	}

	private Builder emCopia() {
		Builder builder = builder();
		for (Map.Entry<String, ValorApresentacao> entrada : valores.entrySet()) {
			builder.put(entrada.getKey(), entrada.getValue());
		}
		return builder;
	}

	/**
	 * Retorna o valor bruto de uma chave, incluindo
	 * {@link AusenteApresentacao#INSTANCE} quando o valor existe mas é ausente.
	 *
	 * @param chave chave consultada
	 * @return valor na chave ou {@code null} se a chave não existir
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public ValorApresentacao get(String chave) {
		if (chave == null) {
			throw new IllegalArgumentException("chave não pode ser nula");
		}
		return valores.get(chave);
	}

	/**
	 * @param chave chave consultada
	 * @return texto se o valor for {@link TextoApresentacao}; vazio se a chave
	 *         não existir ou tiver outro tipo
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public Optional<String> getString(String chave) {
		return asType(chave, TextoApresentacao.class).map(TextoApresentacao::value);
	}

	/**
	 * @param chave chave consultada
	 * @return objeto filho se o valor for {@link ObjetoApresentacao}; vazio caso
	 *         contrário
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public Optional<ObjetoApresentacao> getObject(String chave) {
		return asType(chave, ObjetoApresentacao.class);
	}

	/**
	 * @param chave chave consultada
	 * @return lista filha se o valor for {@link ListaApresentacao}; vazio caso
	 *         contrário
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public Optional<ListaApresentacao> getArray(String chave) {
		return asType(chave, ListaApresentacao.class);
	}

	/**
	 * @param chave chave consultada
	 * @return booleano se o valor for {@link IndicadorApresentacao}; vazio caso
	 *         contrário
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public Optional<Boolean> getBoolean(String chave) {
		return asType(chave, IndicadorApresentacao.class).map(IndicadorApresentacao::value);
	}

	/**
	 * @param chave chave consultada
	 * @return número se o valor for {@link NumeroApresentacao}; vazio caso
	 *         contrário
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public Optional<BigDecimal> getNumber(String chave) {
		return asType(chave, NumeroApresentacao.class).map(NumeroApresentacao::value);
	}

	/**
	 * @param chave  chave consultada
	 * @param padrao valor devolvido quando a chave falta ou não é texto
	 * @return texto da chave ou {@code padrao}
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public String texto(String chave, String padrao) {
		return getString(chave).orElse(padrao);
	}

	/**
	 * Lê um inteiro a partir de um valor numérico, usando truncamento de
	 * {@link BigDecimal#intValue()} quando necessário.
	 *
	 * @param chave  chave consultada
	 * @param padrao valor devolvido quando a chave falta ou não é número
	 * @return inteiro da chave ou {@code padrao}
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public int inteiro(String chave, int padrao) {
		return getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	/**
	 * @param chave  chave consultada
	 * @param padrao valor devolvido quando a chave falta ou não é indicador
	 * @return booleano da chave ou {@code padrao}
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public boolean booleano(String chave, boolean padrao) {
		return getBoolean(chave).orElse(padrao);
	}

	/**
	 * @param chave chave consultada
	 * @return {@code true} se a chave existir, mesmo com valor ausente
	 * @throws IllegalArgumentException se {@code chave} for {@code null}
	 */
	public boolean contains(String chave) {
		if (chave == null) {
			throw new IllegalArgumentException("chave não pode ser nula");
		}
		return valores.containsKey(chave);
	}

	/**
	 * @return conjunto imutável das chaves na ordem de inserção
	 */
	public Set<String> keys() {
		return valores.keySet();
	}

	/**
	 * @return quantidade de chaves
	 */
	public int size() {
		return valores.size();
	}

	/**
	 * @return {@code true} se não houver chaves
	 */
	public boolean isEmpty() {
		return valores.isEmpty();
	}

	/**
	 * @return cópia independente com o mesmo conteúdo; devolve a instância vazia
	 *         compartilhada quando não há chaves
	 */
	public ObjetoApresentacao copia() {
		return valores.isEmpty() ? VAZIO : new ObjetoApresentacao(valores);
	}

	private <T extends ValorApresentacao> Optional<T> asType(String chave, Class<T> tipo) {
		ValorApresentacao valor = get(chave);
		return tipo.isInstance(valor) ? Optional.of(tipo.cast(valor)) : Optional.empty();
	}

	/**
	 * @return mapa Java não modificável preservando a ordem de inserção das
	 *         chaves; valores ausentes resultam em {@code null} na chave presente
	 */
	@Override
	public Object toJavaObject() {
		Map<String, Object> resultado = new LinkedHashMap<>();
		for (Map.Entry<String, ValorApresentacao> entrada : valores.entrySet()) {
			resultado.put(entrada.getKey(), entrada.getValue().toJavaObject());
		}
		return Collections.unmodifiableMap(resultado);
	}

	@Override
	public boolean equals(Object outro) {
		return outro instanceof ObjetoApresentacao objeto && valores.equals(objeto.valores);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(valores);
	}

	@Override
	public String toString() {
		return valores.toString();
	}

	/**
	 * Builder mutável de {@link ObjetoApresentacao} que preserva a ordem de
	 * inserção e normaliza valores nulos para
	 * {@link AusenteApresentacao#INSTANCE}.
	 */
	public static final class Builder {

		private final Map<String, ValorApresentacao> valores = new LinkedHashMap<>();

		private Builder() {
		}

		/**
		 * Define a chave como texto; valor {@code null} vira ausente.
		 *
		 * @param chave chave a definir
		 * @param valor texto do valor
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} for {@code null}
		 */
		public Builder put(String chave, String valor) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			valores.put(chave, valor == null ? AusenteApresentacao.INSTANCE : new TextoApresentacao(valor));
			return this;
		}

		/**
		 * Define a chave como indicador booleano.
		 *
		 * @param chave chave a definir
		 * @param valor valor booleano
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} for {@code null}
		 */
		public Builder put(String chave, boolean valor) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			valores.put(chave, new IndicadorApresentacao(valor));
			return this;
		}

		/**
		 * Define a chave como número; valor {@code null} vira ausente.
		 *
		 * @param chave chave a definir
		 * @param valor número decimal
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} for {@code null}
		 */
		public Builder put(String chave, BigDecimal valor) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			valores.put(chave, valor == null ? AusenteApresentacao.INSTANCE : new NumeroApresentacao(valor));
			return this;
		}

		/**
		 * Define a chave como valor de apresentação; valor {@code null} vira
		 * ausente.
		 *
		 * @param chave chave a definir
		 * @param valor valor de apresentação
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} for {@code null}
		 */
		public Builder put(String chave, ValorApresentacao valor) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			valores.put(chave, valor == null ? AusenteApresentacao.INSTANCE : valor);
			return this;
		}

		/**
		 * Define a chave como lista de textos, preservando a ordem da coleção.
		 *
		 * @param chave        chave a definir
		 * @param valoresTexto textos dos itens
		 * @return este builder
		 * @throws IllegalArgumentException se {@code chave} ou
		 *                                  {@code valoresTexto} forem {@code null}
		 */
		public Builder putStrings(String chave, Collection<String> valoresTexto) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			if (valoresTexto == null) {
				throw new IllegalArgumentException("values não pode ser nulo");
			}
			valores.put(chave, ListaApresentacao.ofStrings(new ArrayList<>(valoresTexto)));
			return this;
		}

		/**
		 * @return objeto imutável com as entradas atuais; a instância vazia
		 *         compartilhada é devolvida quando não há chaves
		 */
		public ObjetoApresentacao build() {
			return valores.isEmpty() ? VAZIO : new ObjetoApresentacao(valores);
		}
	}
}
