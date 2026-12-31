package com.dsg.nexusmod.mermar.apresentacao.isometrica;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Leitor JSON mínimo e sem dependências usado exclusivamente para carregar o
 * layout isométrico. Suporta objetos, arrays, strings (com escapes Unicode),
 * números, booleanos e nulo. Falhas apontam a posição no texto e lançam
 * {@link LayoutIsometricoException}.
 */
final class JsonIsometrico {

	private final String texto;
	private int posicao;

	private JsonIsometrico(String texto) {
		this.texto = texto;
	}

	/**
	 * Lê um documento JSON completo (objeto ou array na raiz).
	 *
	 * @param json texto JSON
	 * @return estrutura com {@code Map<String,Object>}, {@code List<Object>},
	 *         {@code String}, {@code Double}, {@code Boolean} ou {@code null}
	 * @throws LayoutIsometricoException se o texto for nulo, vazio ou malformado
	 */
	static Object ler(String json) {
		if (json == null || json.isBlank()) {
			throw new LayoutIsometricoException("JSON de layout vazio");
		}
		JsonIsometrico leitor = new JsonIsometrico(json);
		leitor.pularEspacos();
		Object valor = leitor.valor();
		leitor.pularEspacos();
		if (leitor.posicao != json.length()) {
			throw leitor.erro("conteúdo inesperado após o valor JSON");
		}
		return valor;
	}

	private LayoutIsometricoException erro(String mensagem) {
		return new LayoutIsometricoException("JSON inválido na posição " + posicao + ": " + mensagem);
	}

	private void pularEspacos() {
		while (posicao < texto.length() && Character.isWhitespace(texto.charAt(posicao))) {
			posicao++;
		}
	}

	private Object valor() {
		if (posicao >= texto.length()) {
			throw erro("fim inesperado do JSON");
		}
		char c = texto.charAt(posicao);
		return switch (c) {
			case '{' -> objeto();
			case '[' -> array();
			case '"' -> texto();
			case 't' -> literal("true", Boolean.TRUE);
			case 'f' -> literal("false", Boolean.FALSE);
			case 'n' -> literal("null", null);
			default -> numero();
		};
	}

	private Object literal(String esperado, Object valor) {
		if (!texto.startsWith(esperado, posicao)) {
			throw erro("esperado '" + esperado + "'");
		}
		posicao += esperado.length();
		return valor;
	}

	private Map<String, Object> objeto() {
		Map<String, Object> mapa = new LinkedHashMap<>();
		posicao++;
		pularEspacos();
		if (posicao < texto.length() && texto.charAt(posicao) == '}') {
			posicao++;
			return mapa;
		}
		while (true) {
			pularEspacos();
			if (posicao >= texto.length() || texto.charAt(posicao) != '"') {
				throw erro("esperada chave textual entre aspas");
			}
			String chave = texto();
			pularEspacos();
			if (posicao >= texto.length() || texto.charAt(posicao) != ':') {
				throw erro("esperado ':' após a chave '" + chave + "'");
			}
			posicao++;
			pularEspacos();
			Object valor = valor();
			if (mapa.containsKey(chave)) {
				throw erro("chave duplicada no objeto: '" + chave + "'");
			}
			mapa.put(chave, valor);
			pularEspacos();
			if (posicao >= texto.length()) {
				throw erro("objeto não fechado");
			}
			char separador = texto.charAt(posicao);
			if (separador == ',') {
				posicao++;
				continue;
			}
			if (separador == '}') {
				posicao++;
				return mapa;
			}
			throw erro("esperado ',' ou '}' no objeto");
		}
	}

	private List<Object> array() {
		List<Object> lista = new ArrayList<>();
		posicao++;
		pularEspacos();
		if (posicao < texto.length() && texto.charAt(posicao) == ']') {
			posicao++;
			return lista;
		}
		while (true) {
			pularEspacos();
			lista.add(valor());
			pularEspacos();
			if (posicao >= texto.length()) {
				throw erro("array não fechado");
			}
			char separador = texto.charAt(posicao);
			if (separador == ',') {
				posicao++;
				continue;
			}
			if (separador == ']') {
				posicao++;
				return lista;
			}
			throw erro("esperado ',' ou ']' no array");
		}
	}

	private String texto() {
		posicao++;
		StringBuilder sb = new StringBuilder();
		while (true) {
			if (posicao >= texto.length()) {
				throw erro("string não fechada");
			}
			char c = texto.charAt(posicao++);
			if (c == '"') {
				return sb.toString();
			}
			if (c == '\\') {
				if (posicao >= texto.length()) {
					throw erro("escape incompleto em string");
				}
				char escape = texto.charAt(posicao++);
				switch (escape) {
					case '"' -> sb.append('"');
					case '\\' -> sb.append('\\');
					case '/' -> sb.append('/');
					case 'b' -> sb.append('\b');
					case 'f' -> sb.append('\f');
					case 'n' -> sb.append('\n');
					case 'r' -> sb.append('\r');
					case 't' -> sb.append('\t');
					case 'u' -> {
						if (posicao + 4 > texto.length()) {
							throw erro("escape Unicode incompleto");
						}
						String hex = texto.substring(posicao, posicao + 4);
						try {
							sb.append((char) Integer.parseInt(hex, 16));
						} catch (NumberFormatException e) {
							throw erro("escape Unicode inválido: \\u" + hex);
						}
						posicao += 4;
					}
					default -> throw erro("escape inválido: \\" + escape);
				}
				continue;
			}
			if (c < 0x20) {
				throw erro("caractere de controle não escapado em string");
			}
			sb.append(c);
		}
	}

	private Double numero() {
		int inicio = posicao;
		if (posicao < texto.length() && texto.charAt(posicao) == '-') {
			posicao++;
		}
		int digitos = 0;
		while (posicao < texto.length() && Character.isDigit(texto.charAt(posicao))) {
			posicao++;
			digitos++;
		}
		if (digitos == 0) {
			throw erro("número inválido");
		}
		if (posicao < texto.length() && texto.charAt(posicao) == '.') {
			posicao++;
			int fracao = 0;
			while (posicao < texto.length() && Character.isDigit(texto.charAt(posicao))) {
				posicao++;
				fracao++;
			}
			if (fracao == 0) {
				throw erro("parte fracionária ausente no número");
			}
		}
		if (posicao < texto.length() && (texto.charAt(posicao) == 'e' || texto.charAt(posicao) == 'E')) {
			posicao++;
			if (posicao < texto.length() && (texto.charAt(posicao) == '+' || texto.charAt(posicao) == '-')) {
				posicao++;
			}
			int expoente = 0;
			while (posicao < texto.length() && Character.isDigit(texto.charAt(posicao))) {
				posicao++;
				expoente++;
			}
			if (expoente == 0) {
				throw erro("expoente ausente no número");
			}
		}
		String trecho = texto.substring(inicio, posicao);
		try {
			double valor = Double.parseDouble(trecho);
			if (!Double.isFinite(valor)) {
				throw erro("número fora da faixa finita: " + trecho);
			}
			return valor;
		} catch (NumberFormatException e) {
			throw erro("número inválido: " + trecho);
		}
	}
}
