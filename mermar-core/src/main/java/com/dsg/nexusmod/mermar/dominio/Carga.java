package com.dsg.nexusmod.mermar.dominio;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.TextoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Carta de carga na posse de um jogador, identificada pelo id da carta e pela
 * mercadoria correspondente. A classificação de mercadorias do catálogo
 * oficial ainda está pendente (seção 19); quando vazia, a carga não casa com
 * nenhuma demanda.
 */
public record Carga(String id, String mercadoria) {

	public Carga {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id da carga é obrigatório");
		}
		mercadoria = mercadoria == null ? "" : mercadoria.trim();
	}

	public ObjetoJson paraJson() {
		return ObjetoJson.builder()
				.put("id", id)
				.put("mercadoria", mercadoria)
				.build();
	}

	/**
	 * Reconstrói a carga a partir de JSON: aceita objeto ({@code id}/{@code mercadoria})
	 * ou texto legado (somente id, sem mercadoria).
	 *
	 * @param valor valor JSON da carga
	 * @return a carga reconstruída
	 * @throws IllegalArgumentException quando o valor não é objeto nem texto
	 */
	public static Carga deJson(ValorJson valor) {
		if (valor instanceof ObjetoJson objeto) {
			String id = objeto.getString("id").map(String::trim).orElse("");
			return new Carga(id, objeto.getString("mercadoria").orElse(""));
		}
		if (valor instanceof TextoJson texto) {
			return new Carga(texto.value(), "");
		}
		throw new IllegalArgumentException("Registro de carga inválido: " + valor);
	}
}
