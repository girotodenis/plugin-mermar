package com.dsg.nexusmod.network.provedor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonBoolean;
import com.dsg.nexusmod.json.JsonNull;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;

/**
 * Conversão entre {@link JsonValue} e texto JSON. O modelo do host não possui
 * parser/escritor textual; este código vive no plugin e não usa biblioteca
 * externa. A leitura é estrita (UTF-8 já decodificado, sem vírgula/trailing
 * extra, com limite de profundidade).
 */
public final class JsonTexto {

	private static final int PROFUNDIDADE_MAXIMA = 64;

	private JsonTexto() {
	}

	public static String paraTexto(JsonValue valor) {
		Objects.requireNonNull(valor, "valor JSON é obrigatório");
		StringBuilder sb = new StringBuilder();
		escrever(valor, sb);
		return sb.toString();
	}

	public static JsonValue ler(String texto) {
		if (texto == null) {
			throw new IllegalArgumentException("texto JSON é obrigatório");
		}
		Leitor leitor = new Leitor(texto);
		JsonValue valor = leitor.lerValor();
		leitor.pularEspacos();
		if (!leitor.fim()) {
			throw new IllegalArgumentException("conteúdo extra após o valor JSON na posição " + leitor.posicao());
		}
		return valor;
	}

	public static JsonObject lerObjeto(String texto) {
		JsonValue valor = ler(texto);
		if (valor instanceof JsonObject objeto) {
			return objeto;
		}
		throw new IllegalArgumentException("JSON deve ser um objeto");
	}

	private static void escrever(JsonValue valor, StringBuilder sb) {
		if (valor instanceof JsonObject objeto) {
			sb.append('{');
			boolean primeiro = true;
			for (String chave : objeto.keys()) {
				if (!primeiro) {
					sb.append(',');
				}
				primeiro = false;
				escreverTexto(chave, sb);
				sb.append(':');
				escrever(objeto.get(chave), sb);
			}
			sb.append('}');
		} else if (valor instanceof JsonArray array) {
			sb.append('[');
			boolean primeiro = true;
			for (JsonValue item : array.values()) {
				if (!primeiro) {
					sb.append(',');
				}
				primeiro = false;
				escrever(item, sb);
			}
			sb.append(']');
		} else if (valor instanceof JsonString texto) {
			escreverTexto(texto.value(), sb);
		} else if (valor instanceof JsonNumber numero) {
			sb.append(numero.value().toString());
		} else if (valor instanceof JsonBoolean booleano) {
			sb.append(booleano.value());
		} else if (valor instanceof JsonNull) {
			sb.append("null");
		} else {
			throw new IllegalArgumentException("valor JSON não suportado: " + valor.getClass().getName());
		}
	}

	private static void escreverTexto(String texto, StringBuilder sb) {
		sb.append('"');
		for (int i = 0; i < texto.length(); i++) {
			char c = texto.charAt(i);
			switch (c) {
			case '"' -> sb.append("\\\"");
			case '\\' -> sb.append("\\\\");
			case '\b' -> sb.append("\\b");
			case '\f' -> sb.append("\\f");
			case '\n' -> sb.append("\\n");
			case '\r' -> sb.append("\\r");
			case '\t' -> sb.append("\\t");
			default -> {
				if (c < 0x20) {
					escaparUnicode(c, sb);
				} else if (Character.isHighSurrogate(c) && i + 1 < texto.length()
						&& Character.isLowSurrogate(texto.charAt(i + 1))) {
					sb.append(c).append(texto.charAt(++i));
				} else if (Character.isSurrogate(c)) {
					escaparUnicode(c, sb);
				} else {
					sb.append(c);
				}
			}
			}
		}
		sb.append('"');
	}

	private static void escaparUnicode(char c, StringBuilder sb) {
		sb.append(String.format("\\u%04x", (int) c));
	}

	private static final class Leitor {

		private final String texto;
		private int pos;
		private int profundidade;

		private Leitor(String texto) {
			this.texto = texto;
		}

		private JsonValue lerValor() {
			profundidade++;
			if (profundidade > PROFUNDIDADE_MAXIMA) {
				throw erro("profundidade máxima de JSON excedida");
			}
			try {
				pularEspacos();
				if (fim()) {
					throw erro("fim inesperado do JSON");
				}
				char c = texto.charAt(pos);
				if (c == '{') {
					return lerObjeto();
				}
				if (c == '[') {
					return lerArray();
				}
				if (c == '"') {
					return new JsonString(lerString());
				}
				if (c == 't') {
					return lerLiteral("true", new JsonBoolean(true));
				}
				if (c == 'f') {
					return lerLiteral("false", new JsonBoolean(false));
				}
				if (c == 'n') {
					return lerLiteral("null", JsonNull.INSTANCE);
				}
				if (c == '-' || (c >= '0' && c <= '9')) {
					return lerNumero();
				}
				throw erro("caractere inesperado '" + c + "'");
			} finally {
				profundidade--;
			}
		}

		private JsonObject lerObjeto() {
			exigir('{');
			pularEspacos();
			JsonObject.Builder builder = JsonObject.builder();
			Set<String> chaves = new HashSet<>();
			if (consumir('}')) {
				return builder.build();
			}
			while (true) {
				pularEspacos();
				if (fim() || texto.charAt(pos) != '"') {
					throw erro("chave de objeto deve ser texto");
				}
				String chave = lerString();
				if (!chaves.add(chave)) {
					throw erro("chave duplicada no objeto: " + chave);
				}
				pularEspacos();
				exigir(':');
				JsonValue valor = lerValor();
				builder.put(chave, valor);
				pularEspacos();
				if (consumir(',')) {
					continue;
				}
				if (consumir('}')) {
					return builder.build();
				}
				throw erro("esperado ',' ou '}' no objeto");
			}
		}

		private JsonArray lerArray() {
			exigir('[');
			pularEspacos();
			if (consumir(']')) {
				return JsonArray.empty();
			}
			List<JsonValue> itens = new ArrayList<>();
			while (true) {
				itens.add(lerValor());
				pularEspacos();
				if (consumir(',')) {
					continue;
				}
				if (consumir(']')) {
					return JsonArray.of(itens.toArray(JsonValue[]::new));
				}
				throw erro("esperado ',' ou ']' no array");
			}
		}

		private String lerString() {
			exigir('"');
			StringBuilder sb = new StringBuilder();
			while (!fim()) {
				char c = texto.charAt(pos++);
				if (c == '"') {
					return sb.toString();
				}
				if (c == '\\') {
					if (fim()) {
						throw erro("escape incompleto em texto");
					}
					char escape = texto.charAt(pos++);
					switch (escape) {
					case '"' -> sb.append('"');
					case '\\' -> sb.append('\\');
					case '/' -> sb.append('/');
					case 'b' -> sb.append('\b');
					case 'f' -> sb.append('\f');
					case 'n' -> sb.append('\n');
					case 'r' -> sb.append('\r');
					case 't' -> sb.append('\t');
					case 'u' -> sb.append(lerUnicode());
					default -> throw erro("escape inválido: \\" + escape);
					}
				} else if (c < 0x20) {
					throw erro("caractere de controle não escapado em texto");
				} else {
					sb.append(c);
				}
			}
			throw erro("texto não encerrado");
		}

		private char lerUnicode() {
			if (pos + 4 > texto.length()) {
				throw erro("escape unicode incompleto");
			}
			int valor = 0;
			for (int i = 0; i < 4; i++) {
				int digito = Character.digit(texto.charAt(pos++), 16);
				if (digito < 0) {
					throw erro("escape unicode inválido");
				}
				valor = (valor << 4) | digito;
			}
			return (char) valor;
		}

		private JsonValue lerNumero() {
			int inicio = pos;
			if (texto.charAt(pos) == '-') {
				pos++;
				if (fim()) {
					throw erro("número incompleto");
				}
			}
			char primeiro = texto.charAt(pos);
			if (primeiro == '0') {
				pos++;
				if (!fim() && texto.charAt(pos) >= '0' && texto.charAt(pos) <= '9') {
					throw erro("zero à esquerda não permitido em número");
				}
			} else if (primeiro >= '1' && primeiro <= '9') {
				while (!fim() && digito(texto.charAt(pos))) {
					pos++;
				}
			} else {
				throw erro("número inválido");
			}
			if (!fim() && texto.charAt(pos) == '.') {
				pos++;
				if (fim() || !digito(texto.charAt(pos))) {
					throw erro("fração de número incompleta");
				}
				while (!fim() && digito(texto.charAt(pos))) {
					pos++;
				}
			}
			if (!fim() && (texto.charAt(pos) == 'e' || texto.charAt(pos) == 'E')) {
				pos++;
				if (!fim() && (texto.charAt(pos) == '+' || texto.charAt(pos) == '-')) {
					pos++;
				}
				if (fim() || !digito(texto.charAt(pos))) {
					throw erro("expoente de número incompleto");
				}
				while (!fim() && digito(texto.charAt(pos))) {
					pos++;
				}
			}
			String token = texto.substring(inicio, pos);
			try {
				return new JsonNumber(new BigDecimal(token));
			} catch (NumberFormatException e) {
				throw erro("número inválido: " + token);
			}
		}

		private JsonValue lerLiteral(String literal, JsonValue valor) {
			if (!texto.startsWith(literal, pos)) {
				throw erro("literal inválido; esperado " + literal);
			}
			pos += literal.length();
			return valor;
		}

		private void exigir(char esperado) {
			if (fim() || texto.charAt(pos) != esperado) {
				throw erro("esperado '" + esperado + "'");
			}
			pos++;
		}

		private boolean consumir(char c) {
			if (!fim() && texto.charAt(pos) == c) {
				pos++;
				return true;
			}
			return false;
		}

		private void pularEspacos() {
			while (!fim()) {
				char c = texto.charAt(pos);
				if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
					pos++;
				} else {
					break;
				}
			}
		}

		private boolean fim() {
			return pos >= texto.length();
		}

		private int posicao() {
			return pos;
		}

		private boolean digito(char c) {
			return c >= '0' && c <= '9';
		}

		private IllegalArgumentException erro(String mensagem) {
			return new IllegalArgumentException(mensagem + " na posição " + pos);
		}
	}
}
