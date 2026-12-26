package com.dsg.nexusmod.mermar.rede;

import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonBoolean;
import com.dsg.nexusmod.json.JsonNull;
import com.dsg.nexusmod.json.JsonNumber;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.ComandoJogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.VisaoPrivada;
import com.dsg.nexusmod.mermar.dominio.VisaoPublica;
import com.dsg.nexusmod.mermar.dominio.json.BooleanoJson;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.NuloJson;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Adaptador externo de protocolo: converte os documentos neutros do núcleo
 * para o modelo JSON do host usado na rede e vice-versa. Preserva nomes de
 * campos, tipos, nulos e ausência de valores opcionais; nenhum tipo do host
 * atravessa o núcleo.
 */
public final class AdaptadorProtocoloJson {

	private AdaptadorProtocoloJson() {
	}

	public static JsonObject paraHost(ObjetoJson objeto) {
		if (objeto == null) {
			return JsonObject.empty();
		}
		JsonObject.Builder builder = JsonObject.builder();
		for (String chave : objeto.keys()) {
			builder.put(chave, paraHost(objeto.get(chave)));
		}
		return builder.build();
	}

	public static JsonValue paraHost(ValorJson valor) {
		if (valor == null || valor instanceof NuloJson) {
			return JsonNull.INSTANCE;
		}
		if (valor instanceof ObjetoJson objeto) {
			return paraHost(objeto);
		}
		if (valor instanceof ListaJson lista) {
			List<JsonValue> itens = new ArrayList<>(lista.size());
			for (ValorJson item : lista.values()) {
				itens.add(paraHost(item));
			}
			return JsonArray.of(itens.toArray(JsonValue[]::new));
		}
		if (valor instanceof TextoJson texto) {
			return new JsonString(texto.value());
		}
		if (valor instanceof NumeroJson numero) {
			return new JsonNumber(numero.value());
		}
		if (valor instanceof BooleanoJson booleano) {
			return new JsonBoolean(booleano.value());
		}
		throw new IllegalArgumentException("valor JSON do núcleo não suportado: " + valor.getClass().getName());
	}

	public static JsonObject paraHost(VisaoJogador visao) {
		return paraHost(visao.paraDocumento());
	}

	public static JsonObject paraHost(VisaoPublica visao) {
		return paraHost(visao.paraJson());
	}

	public static JsonObject paraHost(VisaoPrivada visao) {
		return paraHost(visao.paraJson());
	}

	public static JsonObject paraHost(VisaoPreparacao visao) {
		return paraHost(visao.paraJson());
	}

	public static JsonObject paraHost(SalaSnapshot snapshot) {
		return paraHost(snapshot.paraJson());
	}

	public static JsonObject paraHost(Partida.ResultadoComando resultado) {
		return paraHost(resultado.paraJson());
	}

	public static ObjetoJson paraNucleo(JsonObject objeto) {
		if (objeto == null) {
			return ObjetoJson.empty();
		}
		ObjetoJson.Builder builder = ObjetoJson.builder();
		for (String chave : objeto.keys()) {
			builder.put(chave, paraNucleo(objeto.get(chave)));
		}
		return builder.build();
	}

	public static ValorJson paraNucleo(JsonValue valor) {
		if (valor == null || valor instanceof JsonNull) {
			return NuloJson.INSTANCE;
		}
		if (valor instanceof JsonObject objeto) {
			return paraNucleo(objeto);
		}
		if (valor instanceof JsonArray lista) {
			List<ValorJson> itens = new ArrayList<>(lista.size());
			for (JsonValue item : lista.values()) {
				itens.add(paraNucleo(item));
			}
			return ListaJson.of(itens.toArray(ValorJson[]::new));
		}
		if (valor instanceof JsonString texto) {
			return new TextoJson(texto.value());
		}
		if (valor instanceof JsonNumber numero) {
			return new NumeroJson(numero.value());
		}
		if (valor instanceof JsonBoolean booleano) {
			return new BooleanoJson(booleano.value());
		}
		throw new IllegalArgumentException("valor JSON do host não suportado: " + valor.getClass().getName());
	}

	public static ComandoJogo paraComando(JsonObject payload) {
		return payload == null ? null : ComandoJogo.de(paraNucleo(payload));
	}

	public static SalaSnapshot salaSnapshotDeHost(JsonObject json) {
		return SalaSnapshot.deJson(paraNucleo(json));
	}
}
