package com.dsg.nexusmod.network.rpc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.ErroRede;
import com.dsg.nexusmod.network.EstadoPublicacao;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.JogadorRede;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.VersaoProtocolo;

/**
 * Conversão entre os tipos neutros da API de rede e {@link JsonObject} usados
 * na ponte RPC do NexusMod. Campos opcionais ausentes assumem os padrões da
 * API; tipos divergentes produzem {@link IllegalArgumentException}.
 */
public final class JsonRede {

	private JsonRede() {
	}

	public static JsonObject opcoesSalaParaJson(OpcoesSala opcoes) {
		JsonObject.Builder parametros = JsonObject.builder();
		for (Map.Entry<String, String> entrada : opcoes.parametros().entrySet()) {
			parametros.put(entrada.getKey(), entrada.getValue());
		}
		return JsonObject.builder()
				.put("gameId", opcoes.gameId())
				.put("versao", opcoes.versaoProtocolo().formato())
				.put("nomeSala", opcoes.nomeSala())
				.put("nomeAnfitriao", opcoes.nomeAnfitriao())
				.put("porta", BigDecimal.valueOf(opcoes.porta()))
				.put("senha", opcoes.senha())
				.put("limiteMinimo", BigDecimal.valueOf(opcoes.limiteMinimoJogadores()))
				.put("limiteMaximo", BigDecimal.valueOf(opcoes.limiteMaximoJogadores()))
				.put("parametros", parametros.build())
				.build();
	}

	public static OpcoesSala opcoesSalaDe(JsonObject json) {
		return new OpcoesSala(
				textoObrigatorio(json, "gameId"),
				versaoObrigatoria(json, "versao"),
				textoObrigatorio(json, "nomeSala"),
				textoObrigatorio(json, "nomeAnfitriao"),
				inteiro(json, "porta", 0),
				texto(json, "senha", ""),
				inteiro(json, "limiteMinimo", 1),
				inteiro(json, "limiteMaximo", 1),
				mapaDeStrings(json.getObject("parametros").orElse(JsonObject.empty())));
	}

	public static JsonObject opcoesEntradaParaJson(OpcoesEntrada opcoes) {
		return JsonObject.builder()
				.put("gameId", opcoes.gameId())
				.put("versao", opcoes.versaoProtocolo().formato())
				.put("host", opcoes.host())
				.put("porta", BigDecimal.valueOf(opcoes.porta()))
				.put("nome", opcoes.nome())
				.put("senha", opcoes.senha())
				.build();
	}

	public static OpcoesEntrada opcoesEntradaDe(JsonObject json) {
		return new OpcoesEntrada(
				textoObrigatorio(json, "gameId"),
				versaoObrigatoria(json, "versao"),
				textoObrigatorio(json, "host"),
				inteiro(json, "porta", 0),
				textoObrigatorio(json, "nome"),
				texto(json, "senha", ""));
	}

	public static JsonObject jogadorParaJson(JogadorRede jogador) {
		return JsonObject.builder()
				.put("id", jogador.id())
				.put("nome", jogador.nome())
				.put("anfitriao", jogador.anfitriao())
				.put("pronto", jogador.pronto())
				.put("conectado", jogador.conectado())
				.build();
	}

	public static JogadorRede jogadorDe(JsonObject json) {
		return new JogadorRede(
				textoObrigatorio(json, "id"),
				textoObrigatorio(json, "nome"),
				booleano(json, "anfitriao", false),
				booleano(json, "pronto", false),
				booleano(json, "conectado", false));
	}

	public static JsonObject estadoParaJson(EstadoSalaRede estado) {
		List<JsonValue> jogadores = new ArrayList<>();
		for (JogadorRede jogador : estado.jogadores()) {
			jogadores.add(jogadorParaJson(jogador));
		}
		return JsonObject.builder()
				.put("id", estado.id())
				.put("gameId", estado.gameId())
				.put("versao", estado.versaoProtocolo().formato())
				.put("nome", estado.nome())
				.put("anfitriaoId", estado.anfitriaoId())
				.put("iniciada", estado.iniciada())
				.put("limiteMinimo", BigDecimal.valueOf(estado.limiteMinimo()))
				.put("limiteMaximo", BigDecimal.valueOf(estado.limiteMaximo()))
				.put("jogadores", JsonArray.of(jogadores.toArray(JsonValue[]::new)))
				.build();
	}

	public static EstadoSalaRede estadoDe(JsonObject json) {
		List<JogadorRede> jogadores = new ArrayList<>();
		JsonArray array = json.getArray("jogadores").orElse(JsonArray.empty());
		for (JsonValue valor : array.values()) {
			if (!(valor instanceof JsonObject objeto)) {
				throw new IllegalArgumentException("participante deve ser objeto JSON");
			}
			jogadores.add(jogadorDe(objeto));
		}
		return new EstadoSalaRede(
				textoObrigatorio(json, "id"),
				textoObrigatorio(json, "gameId"),
				versaoObrigatoria(json, "versao"),
				textoObrigatorio(json, "nome"),
				textoObrigatorio(json, "anfitriaoId"),
				booleano(json, "iniciada", false),
				inteiro(json, "limiteMinimo", 1),
				inteiro(json, "limiteMaximo", 1),
				jogadores);
	}

	public static JsonObject mensagemParaJson(MensagemRede mensagem) {
		return JsonObject.builder()
				.put("gameId", mensagem.gameId())
				.put("versao", mensagem.versaoProtocolo().formato())
				.put("tipo", mensagem.tipo())
				.put("payload", mensagem.payload())
				.put("sequencia", BigDecimal.valueOf(mensagem.sequencia()))
				.build();
	}

	public static MensagemRede mensagemDe(JsonObject json) {
		return new MensagemRede(
				textoObrigatorio(json, "gameId"),
				versaoObrigatoria(json, "versao"),
				textoObrigatorio(json, "tipo"),
				texto(json, "payload", ""),
				longo(json, "sequencia", 0));
	}

	public static JsonObject erroParaJson(ErroRede erro) {
		return JsonObject.builder()
				.put("codigo", erro.codigo())
				.put("mensagem", erro.mensagem())
				.build();
	}

	public static ErroRede erroDe(JsonObject json) {
		return new ErroRede(textoObrigatorio(json, "codigo"), texto(json, "mensagem", ""));
	}

	public static JsonObject enderecoPublicoParaJson(EnderecoPublico endereco) {
		if (endereco == null) {
			return JsonObject.empty();
		}
		JsonObject.Builder builder = JsonObject.builder()
				.put("host", endereco.host())
				.put("porta", BigDecimal.valueOf(endereco.porta()));
		if (endereco.url() != null) {
			builder.put("url", endereco.url());
		}
		return builder.build();
	}

	public static EnderecoPublico enderecoPublicoDe(JsonObject json) {
		if (json == null || json.isEmpty()) {
			return null;
		}
		String url = json.getString("url").orElse(null);
		if (url != null && !url.isBlank()) {
			return new EnderecoPublico(texto(json, "host", ""), inteiro(json, "porta", 443), url);
		}
		return new EnderecoPublico(textoObrigatorio(json, "host"), inteiro(json, "porta", 0));
	}

	public static String estadoPublicacaoNome(EstadoPublicacao estado) {
		return (estado == null ? EstadoPublicacao.PARADO : estado).name();
	}

	public static EstadoPublicacao estadoPublicacaoDe(String nome) {
		if (nome == null || nome.isBlank()) {
			return EstadoPublicacao.PARADO;
		}
		try {
			return EstadoPublicacao.valueOf(nome);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("Estado de publicação desconhecido: " + nome, e);
		}
	}

	public static List<String> enderecosParaJson(List<String> enderecos) {
		return List.copyOf(enderecos);
	}

	public static JsonArray stringsParaJson(List<String> textos) {
		List<JsonValue> valores = new ArrayList<>(textos.size());
		for (String texto : textos) {
			valores.add(new JsonString(texto));
		}
		return JsonArray.of(valores.toArray(JsonValue[]::new));
	}

	public static List<String> stringsDe(JsonObject json, String chave) {
		List<String> valores = new ArrayList<>();
		JsonArray array = json.getArray(chave).orElse(JsonArray.empty());
		for (JsonValue valor : array.values()) {
			if (valor instanceof JsonString texto) {
				valores.add(texto.value());
			} else {
				throw new IllegalArgumentException("campo '" + chave + "' deve conter apenas strings");
			}
		}
		return List.copyOf(valores);
	}

	private static Map<String, String> mapaDeStrings(JsonObject json) {
		Map<String, String> mapa = new LinkedHashMap<>();
		for (String chave : json.keys()) {
			JsonValue valor = json.get(chave);
			if (valor instanceof JsonString texto) {
				mapa.put(chave, texto.value());
			} else {
				throw new IllegalArgumentException("parâmetro '" + chave + "' deve ser string");
			}
		}
		return mapa;
	}

	private static VersaoProtocolo versaoObrigatoria(JsonObject json, String chave) {
		String texto = textoObrigatorio(json, chave);
		try {
			return VersaoProtocolo.de(texto);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("campo '" + chave + "' inválido: " + texto, e);
		}
	}

	private static String textoObrigatorio(JsonObject json, String chave) {
		String valor = texto(json, chave, null);
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException("campo '" + chave + "' é obrigatório");
		}
		return valor;
	}

	private static String texto(JsonObject json, String chave, String padrao) {
		JsonValue valor = json.get(chave);
		if (valor == null) {
			return padrao;
		}
		if (valor instanceof JsonString texto) {
			return texto.value();
		}
		throw new IllegalArgumentException("campo '" + chave + "' deve ser string");
	}

	private static int inteiro(JsonObject json, String chave, int padrao) {
		JsonValue valor = json.get(chave);
		if (valor == null) {
			return padrao;
		}
		if (valor instanceof com.dsg.nexusmod.json.JsonNumber numero) {
			try {
				return numero.value().intValueExact();
			} catch (ArithmeticException e) {
				throw new IllegalArgumentException("campo '" + chave + "' deve ser inteiro", e);
			}
		}
		throw new IllegalArgumentException("campo '" + chave + "' deve ser número");
	}

	private static long longo(JsonObject json, String chave, long padrao) {
		JsonValue valor = json.get(chave);
		if (valor == null) {
			return padrao;
		}
		if (valor instanceof com.dsg.nexusmod.json.JsonNumber numero) {
			try {
				return numero.value().longValueExact();
			} catch (ArithmeticException e) {
				throw new IllegalArgumentException("campo '" + chave + "' deve ser inteiro", e);
			}
		}
		throw new IllegalArgumentException("campo '" + chave + "' deve ser número");
	}

	private static boolean booleano(JsonObject json, String chave, boolean padrao) {
		JsonValue valor = json.get(chave);
		if (valor == null) {
			return padrao;
		}
		if (valor instanceof com.dsg.nexusmod.json.JsonBoolean booleano) {
			return booleano.value();
		}
		throw new IllegalArgumentException("campo '" + chave + "' deve ser booleano");
	}
}
