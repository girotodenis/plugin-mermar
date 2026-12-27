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

	/**
	 * Traduz o valor cru de uma opção de decisão pendente para exibição. Códigos
	 * de zona/porto (ex.: {@code Z09}, {@code P09} ou {@code NPC-1->Z09}) viram o
	 * nome da zona; os demais códigos mantêm a formatação genérica.
	 */
	static String rotuloOpcaoDecisao(Catalogo catalogo, String opcao) {
		String limpo = opcao == null ? "" : opcao.trim();
		if (limpo.isEmpty()) {
			return "";
		}
		if (limpo.contains("->")) {
			String[] partes = limpo.split("->", 2);
			String destino = nomeZonaDaOpcao(catalogo, partes[1]);
			if (!destino.isBlank()) {
				return partes[0].trim() + " → " + destino;
			}
			return limpo.replace("->", " → ");
		}
		String nome = nomeZonaDaOpcao(catalogo, limpo);
		if (!nome.isBlank()) {
			return nome;
		}
		if (limpo.startsWith("ESPECIALISTA@")) {
			return "MESTRE EM VELEJAR (RERROLAR)";
		}
		if ("ESPECIALISTA_NAVEGACAO".equals(limpo)) {
			return "MESTRE EM VELEJAR";
		}
		String chave = limpo.startsWith("OPCAO_") ? limpo.substring("OPCAO_".length()) : limpo;
		return chave.replace('_', ' ').trim().replace("NAO", "NÃO").toUpperCase(Locale.ROOT);
	}

	static String nomeZonaDaOpcao(Catalogo catalogo, String valor) {
		String id = valor == null ? "" : valor.trim();
		if (id.isEmpty()) {
			return "";
		}
		String nome = nomeZona(catalogo, id, "");
		return textoInvalido(nome, id) ? "" : nome;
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
