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

	public static ObjetoApresentacao empty() {
		return VAZIO;
	}

	public static ObjetoApresentacao vazio() {
		return VAZIO;
	}

	public static Builder builder() {
		return new Builder();
	}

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

	public ObjetoApresentacao com(String chave, String valor) {
		return emCopia().put(chave, valor).build();
	}

	public ObjetoApresentacao com(String chave, boolean valor) {
		return emCopia().put(chave, valor).build();
	}

	public ObjetoApresentacao com(String chave, BigDecimal valor) {
		return emCopia().put(chave, valor).build();
	}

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

	public ValorApresentacao get(String chave) {
		if (chave == null) {
			throw new IllegalArgumentException("chave não pode ser nula");
		}
		return valores.get(chave);
	}

	public Optional<String> getString(String chave) {
		return asType(chave, TextoApresentacao.class).map(TextoApresentacao::value);
	}

	public Optional<ObjetoApresentacao> getObject(String chave) {
		return asType(chave, ObjetoApresentacao.class);
	}

	public Optional<ListaApresentacao> getArray(String chave) {
		return asType(chave, ListaApresentacao.class);
	}

	public Optional<Boolean> getBoolean(String chave) {
		return asType(chave, IndicadorApresentacao.class).map(IndicadorApresentacao::value);
	}

	public Optional<BigDecimal> getNumber(String chave) {
		return asType(chave, NumeroApresentacao.class).map(NumeroApresentacao::value);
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
		if (chave == null) {
			throw new IllegalArgumentException("chave não pode ser nula");
		}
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

	public ObjetoApresentacao copia() {
		return valores.isEmpty() ? VAZIO : new ObjetoApresentacao(valores);
	}

	private <T extends ValorApresentacao> Optional<T> asType(String chave, Class<T> tipo) {
		ValorApresentacao valor = get(chave);
		return tipo.isInstance(valor) ? Optional.of(tipo.cast(valor)) : Optional.empty();
	}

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

	public static final class Builder {

		private final Map<String, ValorApresentacao> valores = new LinkedHashMap<>();

		private Builder() {
		}

		public Builder put(String chave, String valor) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			valores.put(chave, valor == null ? AusenteApresentacao.INSTANCE : new TextoApresentacao(valor));
			return this;
		}

		public Builder put(String chave, boolean valor) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			valores.put(chave, new IndicadorApresentacao(valor));
			return this;
		}

		public Builder put(String chave, BigDecimal valor) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			valores.put(chave, valor == null ? AusenteApresentacao.INSTANCE : new NumeroApresentacao(valor));
			return this;
		}

		public Builder put(String chave, ValorApresentacao valor) {
			if (chave == null) {
				throw new IllegalArgumentException("chave não pode ser nula");
			}
			valores.put(chave, valor == null ? AusenteApresentacao.INSTANCE : valor);
			return this;
		}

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

		public ObjetoApresentacao build() {
			return valores.isEmpty() ? VAZIO : new ObjetoApresentacao(valores);
		}
	}
}
