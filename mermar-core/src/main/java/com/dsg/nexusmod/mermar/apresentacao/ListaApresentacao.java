package com.dsg.nexusmod.mermar.apresentacao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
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

	/**
	 * @return instância vazia compartilhada e imutável
	 */
	public static ListaApresentacao empty() {
		return VAZIA;
	}

	/**
	 * Cria uma lista imutável na ordem informada. Elementos {@code null} são
	 * substituídos por {@link AusenteApresentacao#INSTANCE}.
	 *
	 * @param valores valores da lista
	 * @return lista imutável
	 * @throws IllegalArgumentException se {@code valores} for {@code null}
	 */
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

	/**
	 * Cria uma lista de {@link TextoApresentacao} na ordem da coleção informada.
	 * Strings {@code null} são normalizadas para texto vazio.
	 *
	 * @param valores textos dos itens
	 * @return lista imutável de textos
	 * @throws IllegalArgumentException se {@code valores} for {@code null}
	 */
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

	/**
	 * Converte uma lista do documento neutro do domínio, preservando a ordem
	 * dos itens e tratando nulos como {@link AusenteApresentacao#INSTANCE}.
	 *
	 * @param lista lista do documento neutro
	 * @return lista de apresentação imutável
	 * @throws NullPointerException se {@code lista} for {@code null}
	 */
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

	/**
	 * Retorna uma nova lista concatenando esta com {@code outra}, preservando a
	 * ordem. Não altera as listas de origem.
	 *
	 * @param outra lista acrescentada ao final; {@code null} ou vazia devolve a
	 *              própria instância
	 * @return nova lista imutável ou {@code this}
	 */
	public ListaApresentacao complementar(ListaApresentacao outra) {
		if (outra == null || outra.isEmpty()) {
			return this;
		}
		List<ValorApresentacao> combinados = new ArrayList<>(valores.size() + outra.valores.size());
		combinados.addAll(valores);
		combinados.addAll(outra.valores);
		return new ListaApresentacao(combinados);
	}

	/**
	 * @return quantidade de valores da lista
	 */
	public int size() {
		return valores.size();
	}

	/**
	 * @return {@code true} se a lista não possui valores
	 */
	public boolean isEmpty() {
		return valores.isEmpty();
	}

	/**
	 * @param indice índice baseado em zero
	 * @return valor na posição informada
	 * @throws IndexOutOfBoundsException se o índice estiver fora do intervalo
	 */
	public ValorApresentacao get(int indice) {
		return valores.get(indice);
	}

	/**
	 * @return visão imutável dos valores na ordem de inserção
	 */
	public List<ValorApresentacao> values() {
		return valores;
	}

	/**
	 * Extrai apenas os valores de texto não em branco, ignorando números,
	 * indicadores, ausentes e textos vazios.
	 *
	 * @return lista imutável de textos na ordem original
	 */
	public List<String> textos() {
		List<String> textos = new ArrayList<>();
		for (ValorApresentacao valor : valores) {
			if (valor instanceof TextoApresentacao texto && !texto.value().isBlank()) {
				textos.add(texto.value());
			}
		}
		return List.copyOf(textos);
	}

	/**
	 * Converte os valores para o documento neutro do domínio na ordem original.
	 * Valores ausentes viram {@code NuloJson}; conversões nulas são omitidas
	 * defensivamente.
	 *
	 * @return {@link ListaJson} equivalente
	 */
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

	/**
	 * @return lista Java não modificável com a conversão de cada valor na ordem
	 *         original; itens ausentes resultam em {@code null}
	 */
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
