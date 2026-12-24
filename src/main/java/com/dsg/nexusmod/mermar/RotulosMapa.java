package com.dsg.nexusmod.mermar;

import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Resolve os rótulos exibidos no mapa: códigos de zona/porto viram o nome da
 * zona e portos recebem o prefixo "Porto".
 */
final class RotulosMapa {

	private RotulosMapa() {
	}

	static String nomeZona(Catalogo catalogo, String zonaId, String nomeInformado) {
		String nome = limparNome(nomeInformado);
		if (!textoInvalido(nome, zonaId)) {
			return nome;
		}
		MapaCatalogo mapa = mapa(catalogo);
		if (mapa != null && zonaId != null && !zonaId.isBlank()) {
			String id = zonaId.trim();
			ZonaMapa zona = mapa.zona(id).orElse(null);
			if (zona != null && !zona.nome().isBlank()) {
				return zona.nome();
			}
			ZonaMapa porto = mapa.portosPorId().get(id);
			if (porto != null && !porto.nome().isBlank()) {
				return porto.nome();
			}
		}
		return nome;
	}

	static String rotuloPorto(String nomeInformado, String zonaId, String zonaNomeFallback, Catalogo catalogo) {
		String nome = limparNome(nomeInformado);
		if (textoInvalido(nome, zonaId)) {
			nome = nomeZona(catalogo, zonaId, zonaNomeFallback);
		}
		if (textoInvalido(nome, zonaId)) {
			nome = limparNome(zonaNomeFallback);
		}
		return nome;
	}

	static boolean textoInvalido(String valor, String id) {
		String texto = limparNome(valor);
		if (texto.isBlank()) {
			return true;
		}
		if (id != null && !id.isBlank() && texto.equalsIgnoreCase(id.trim())) {
			return true;
		}
		String maiusculo = texto.toUpperCase(Locale.ROOT);
		if (maiusculo.matches("[ZP]\\d{2}")) {
			return true;
		}
		return maiusculo.contains("(PLACEHOLDER)");
	}

	private static MapaCatalogo mapa(Catalogo catalogo) {
		return catalogo == null ? null : catalogo.mapa();
	}

	private static String limparNome(String nome) {
		if (nome == null) {
			return "";
		}
		return nome.replace("\\n", " ").replaceAll("\\s+", " ").trim();
	}
}
