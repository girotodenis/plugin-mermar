package com.dsg.nexusmod.mermar.rede;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/**
 * Endereço público devolvido pelo túnel após a publicação da sala. Para
 * endereços diretos {@code host:porta} é o que o anfitrião compartilha; para
 * endereços HTTPS/WSS (zrok público) o convite usa a própria URL.
 */
public record EnderecoPublico(String host, int porta, String url) {

	public EnderecoPublico(String host, int porta) {
		this(host, porta, null);
	}

	public EnderecoPublico {
		if (url != null) {
			url = url.trim();
			if (url.isEmpty()) {
				url = null;
			} else {
				URI uri;
				try {
					uri = new URI(url);
				} catch (URISyntaxException e) {
					throw new IllegalArgumentException("URL pública inválida: " + url, e);
				}
				String esquema = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
				if (!esquema.equals("http") && !esquema.equals("https") && !esquema.equals("ws")
						&& !esquema.equals("wss")) {
					throw new IllegalArgumentException("Esquema de URL pública não suportado: " + url);
				}
				if (uri.getHost() == null || uri.getHost().isBlank()) {
					throw new IllegalArgumentException("URL pública sem host: " + url);
				}
				host = uri.getHost();
				porta = porta > 0 ? porta : portaPadrao(esquema, uri);
			}
		}
		if (host == null || host.isBlank()) {
			throw new IllegalArgumentException("Endereço público é obrigatório");
		}
		host = host.trim();
		if (porta < 1 || porta > 65535) {
			throw new IllegalArgumentException("Porta pública inválida: " + porta);
		}
	}

	public static EnderecoPublico deUrl(String url) {
		if (url == null || url.isBlank()) {
			throw new IllegalArgumentException("URL pública é obrigatória");
		}
		String limpa = url.trim();
		URI uri;
		try {
			uri = new URI(limpa);
		} catch (URISyntaxException e) {
			throw new IllegalArgumentException("URL pública inválida: " + url, e);
		}
		String esquema = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
		if (!esquema.equals("http") && !esquema.equals("https") && !esquema.equals("ws")
				&& !esquema.equals("wss")) {
			throw new IllegalArgumentException("Esquema de URL pública não suportado: " + url);
		}
		if (uri.getHost() == null || uri.getHost().isBlank()) {
			throw new IllegalArgumentException("URL pública sem host: " + url);
		}
		return new EnderecoPublico(uri.getHost(), portaPadrao(esquema, uri), limpa);
	}

	public boolean internet() {
		return url != null;
	}

	public String texto() {
		return url != null ? url : host + ":" + porta;
	}

	private static int portaPadrao(String esquema, URI uri) {
		if (uri.getPort() > 0) {
			return uri.getPort();
		}
		return esquema.equals("https") || esquema.equals("wss") ? 443 : 80;
	}
}
