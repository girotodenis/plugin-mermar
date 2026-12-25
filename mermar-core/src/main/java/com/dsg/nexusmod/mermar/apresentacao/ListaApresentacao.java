package com.dsg.nexusmod.mermar.apresentacao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Lista imutável de um modelo de apresentação. Converte-se do documento neutro
 * do núcleo sem introduzir dependência de JSON do host na camada de telas.
 */
public final class ListaApresentacao implements ValorApresentacao {

	private static final ListaApresentacao VAZIA = new ListaApresentacao(List.of());

	private final List<ValorApresentacao> valores;

	private ListaApresentacao(List<ValorApresentacao> valores) {
		this.valores = List.copyOf(valores);
	}

	public static ListaApresentacao empty() {
		return VAZIA;
	}

	public static ListaApresentacao of(ValorApresentacao... valores) {
		if (valores == null) {
			throw new IllegalArgumentException("valores não pode ser nulo");
		}
		if (valores.length == 0) {
			return VAZIA;
		}
		List<ValorApresentacao> lista = new ArrayList<>(valores.length);
		for (ValorApresentacao valor : valores) {
			lista.add(valor == null ? AusenteApresentacao.INSTANCE : valor);
		}
		return new ListaApresentacao(lista);
	}

	public static ListaApresentacao ofStrings(Collection<String> valores) {
		if (valores == null) {
			throw new IllegalArgumentException("valores não pode ser nulo");
		}
		if (valores.isEmpty()) {
			return VAZIA;
		}
		List<ValorApresentacao> lista = new ArrayList<>(valores.size());
		for (String valor : valores) {
			lista.add(new TextoApresentacao(valor));
		}
		return new ListaApresentacao(lista);
	}

	public static ListaApresentacao de(ListaJson lista) {
		Objects.requireNonNull(lista, "lista é obrigatória");
		if (lista.isEmpty()) {
			return VAZIA;
		}
		List<ValorApresentacao> convertidos = new ArrayList<>(lista.size());
		for (ValorJson valor : lista.values()) {
			convertidos.add(ObjetoApresentacao.converter(valor));
		}
		return new ListaApresentacao(convertidos);
	}

	public ListaApresentacao complementar(ListaApresentacao outra) {
		if (outra == null || outra.isEmpty()) {
			return this;
		}
		List<ValorApresentacao> combinados = new ArrayList<>(valores.size() + outra.valores.size());
		combinados.addAll(valores);
		combinados.addAll(outra.valores);
		return new ListaApresentacao(combinados);
	}

	public int size() {
		return valores.size();
	}

	public boolean isEmpty() {
		return valores.isEmpty();
	}

	public ValorApresentacao get(int indice) {
		return valores.get(indice);
	}

	public List<ValorApresentacao> values() {
		return valores;
	}

	public List<String> textos() {
		List<String> textos = new ArrayList<>();
		for (ValorApresentacao valor : valores) {
			if (valor instanceof TextoApresentacao texto && !texto.value().isBlank()) {
				textos.add(texto.value());
			}
		}
		return List.copyOf(textos);
	}

	public ListaJson paraListaJson() {
		List<ValorJson> lista = new ArrayList<>(valores.size());
		for (ValorApresentacao valor : valores) {
			ValorJson convertido = ObjetoApresentacao.paraValorJson(valor);
			if (convertido != null) {
				lista.add(convertido);
			}
		}
		return ListaJson.of(lista.toArray(ValorJson[]::new));
	}

	/** Compatibilidade de leitura para modelos que ainda recebem texto do núcleo. */
	static ValorApresentacao deValorJson(ValorJson valor) {
		if (valor instanceof TextoJson texto) {
			return new TextoApresentacao(texto.value());
		}
		if (valor instanceof NumeroJson numero) {
			return new NumeroApresentacao(numero.value());
		}
		return ObjetoApresentacao.converter(valor);
	}

	@Override
	public Object toJavaObject() {
		List<Object> resultado = new ArrayList<>(valores.size());
		for (ValorApresentacao valor : valores) {
			resultado.add(valor.toJavaObject());
		}
		return Collections.unmodifiableList(resultado);
	}

	@Override
	public boolean equals(Object outro) {
		return outro instanceof ListaApresentacao lista && valores.equals(lista.valores);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(valores);
	}

	@Override
	public String toString() {
		return valores.toString();
	}
}
