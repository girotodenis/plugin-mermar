package com.dsg.nexusmod.mermar.dominio.json;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Lista JSON imutável do núcleo do jogo. Os valores são copiados na construção
 * (ordem preservada), {@code null} vira {@link NuloJson} e instâncias vazias são
 * compartilhadas pelo singleton interno. A igualdade é estrutural.
 */
public final class ListaJson implements ValorJson {

	private static final ListaJson VAZIA = new ListaJson(List.of());

	private final List<ValorJson> valores;

	private ListaJson(List<ValorJson> valores) {
		this.valores = List.copyOf(valores);
	}

	/**
	 * Lista vazia compartilhada.
	 *
	 * @return instância imutável de lista vazia
	 */
	public static ListaJson empty() {
		return VAZIA;
	}

	/**
	 * Cria uma lista a partir das variantes informadas; elementos nulos são
	 * convertidos em {@link NuloJson#INSTANCE}.
	 *
	 * @param valores valores da lista, não pode ser nulo
	 * @return lista JSON imutável
	 * @throws IllegalArgumentException se {@code valores} for nulo
	 */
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

	/**
	 * Cria uma lista de textos; textos nulos viram {@link NuloJson#INSTANCE}.
	 *
	 * @param valores textos da lista, não pode ser nulo
	 * @return lista JSON imutável
	 * @throws IllegalArgumentException se {@code valores} for nulo
	 */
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

	/**
	 * Quantidade de elementos da lista.
	 *
	 * @return tamanho da lista
	 */
	public int size() {
		return valores.size();
	}

	/**
	 * Indica se a lista não tem elementos.
	 *
	 * @return {@code true} quando vazia
	 */
	public boolean isEmpty() {
		return valores.isEmpty();
	}

	/**
	 * Obtém o valor na posição informada.
	 *
	 * @param indice índice base zero
	 * @return valor JSON na posição
	 * @throws IndexOutOfBoundsException se o índice estiver fora do intervalo
	 */
	public ValorJson get(int indice) {
		return valores.get(indice);
	}

	/**
	 * Visão não modificável e ordenada dos valores da lista.
	 *
	 * @return lista imutável de valores JSON
	 */
	public List<ValorJson> values() {
		return valores;
	}

	/**
	 * Cópia segura da lista (o conteúdo é imutável).
	 *
	 * @return nova instância equivalente, ou a lista vazia compartilhada
	 */
	public ListaJson copia() {
		return valores.isEmpty() ? VAZIA : new ListaJson(valores);
	}

	/** Converte para lista Java não modificável, preservando a ordem. */
	@Override
	public Object toJavaObject() {
		List<Object> resultado = new ArrayList<>(valores.size());
		for (ValorJson valor : valores) {
			resultado.add(valor.toJavaObject());
		}
		return Collections.unmodifiableList(resultado);
	}

	/** Igualdade estrutural por ordem e valores. */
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
