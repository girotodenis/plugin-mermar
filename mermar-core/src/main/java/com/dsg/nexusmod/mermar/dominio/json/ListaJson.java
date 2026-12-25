package com.dsg.nexusmod.mermar.dominio.json;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ListaJson implements ValorJson {

	private static final ListaJson VAZIA = new ListaJson(List.of());

	private final List<ValorJson> valores;

	private ListaJson(List<ValorJson> valores) {
		this.valores = List.copyOf(valores);
	}

	public static ListaJson empty() {
		return VAZIA;
	}

	public static ListaJson of(ValorJson... valores) {
		if (valores == null) {
			throw new IllegalArgumentException("values não pode ser nulo");
		}
		if (valores.length == 0) {
			return VAZIA;
		}
		List<ValorJson> lista = new ArrayList<>(valores.length);
		for (ValorJson valor : valores) {
			lista.add(valor == null ? NuloJson.INSTANCE : valor);
		}
		return new ListaJson(lista);
	}

	public static ListaJson ofStrings(Collection<String> valores) {
		if (valores == null) {
			throw new IllegalArgumentException("values não pode ser nulo");
		}
		if (valores.isEmpty()) {
			return VAZIA;
		}
		List<ValorJson> lista = new ArrayList<>(valores.size());
		for (String valor : valores) {
			lista.add(valor == null ? NuloJson.INSTANCE : new TextoJson(valor));
		}
		return new ListaJson(lista);
	}

	public int size() {
		return valores.size();
	}

	public boolean isEmpty() {
		return valores.isEmpty();
	}

	public ValorJson get(int indice) {
		return valores.get(indice);
	}

	public List<ValorJson> values() {
		return valores;
	}

	public ListaJson copia() {
		return valores.isEmpty() ? VAZIA : new ListaJson(valores);
	}

	@Override
	public Object toJavaObject() {
		List<Object> resultado = new ArrayList<>(valores.size());
		for (ValorJson valor : valores) {
			resultado.add(valor.toJavaObject());
		}
		return Collections.unmodifiableList(resultado);
	}

	@Override
	public boolean equals(Object outro) {
		return outro instanceof ListaJson lista && valores.equals(lista.valores);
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
