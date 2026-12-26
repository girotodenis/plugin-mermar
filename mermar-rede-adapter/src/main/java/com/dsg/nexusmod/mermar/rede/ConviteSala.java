package com.dsg.nexusmod.mermar.rede;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.dsg.nexusmod.network.EnderecoPublico;

/**
 * Formata e interpreta o texto de convite da sala (endereço local
 * {@code host:porta}, URL pública zrok ou senha opcional) copiado pelo
 * anfitrião e colado pelo convidado.
 */
public final class ConviteSala {

	private static final Pattern PADRAO_URL = Pattern
			.compile("(?i)\\b(?:https?|wss?)://[A-Za-z0-9._~:/?#\\[\\]@!$&'()*+,;=%-]+");
	private static final Pattern PADRAO_ENDERECO = Pattern
			.compile("(?<![A-Za-z0-9_.-])([A-Za-z0-9][A-Za-z0-9_.-]{0,252}):(\\d{1,5})(?!\\d)");
	private static final Pattern PADRAO_SENHA = Pattern.compile("(?im)^\\s*senha\\s*:\\s*(.+?)\\s*$");

	public record Convite(String host, int porta, String senha, String url) {

		public Convite(String host, int porta, String senha) {
			this(host, porta, senha, null);
		}

		public Convite {
			if (url != null) {
				url = url.trim();
				if (url.isEmpty()) {
					url = null;
				} else {
					URI uri = uriDe(url);
					host = uri.getHost();
					if (host == null || host.isBlank()) {
						throw new IllegalArgumentException("Endereço do convite é obrigatório");
					}
					if (porta < 1 || porta > 65535) {
						porta = portaPadrao(uri);
					}
				}
			}
			if (host == null || host.isBlank()) {
				throw new IllegalArgumentException("Endereço do convite é obrigatório");
			}
			host = host.trim();
			if (porta < 1 || porta > 65535) {
				throw new IllegalArgumentException("Porta do convite inválida: " + porta);
			}
			senha = normalizarSenha(senha);
		}

		public boolean internet() {
			return url != null;
		}

		public String texto() {
			return montar(url != null ? url : host + ":" + porta, senha);
		}
	}

	private ConviteSala() {
	}

	public static String formatar(EnderecoPublico endereco, String senha) {
		if (endereco == null) {
			throw new IllegalArgumentException("Endereço público é obrigatório");
		}
		return montar(endereco.texto(), senha);
	}

	public static String formatar(String host, int porta, String senha) {
		if (host == null || host.isBlank()) {
			throw new IllegalArgumentException("Endereço do convite é obrigatório");
		}
		return montar(host.trim() + ":" + porta, senha);
	}

	private static String montar(String endereco, String senha) {
		StringBuilder texto = new StringBuilder("Sala Mermar\n");
		texto.append("Endereço: ").append(endereco);
		String senhaLimpa = normalizarSenha(senha);
		if (senhaLimpa != null) {
			texto.append('\n').append("Senha: ").append(senhaLimpa);
		}
		return texto.toString();
	}

	public static Optional<Convite> parse(String texto) {
		if (texto == null || texto.isBlank()) {
			return Optional.empty();
		}
		String senha = extrairSenha(texto);
		Matcher url = PADRAO_URL.matcher(texto);
		while (url.find()) {
			String candidato = url.group();
			try {
				URI uri = new URI(candidato);
				if (uri.getHost() == null || uri.getHost().isBlank()) {
					continue;
				}
				return Optional.of(new Convite(uri.getHost(), portaPadrao(uri), senha, candidato));
			} catch (URISyntaxException | IllegalArgumentException e) {
				// tenta o próximo candidato
			}
		}
		Matcher endereco = PADRAO_ENDERECO.matcher(texto);
		while (endereco.find()) {
			String host = endereco.group(1);
			if (rotuloIgnorado(host)) {
				continue;
			}
			int porta;
			try {
				porta = Integer.parseInt(endereco.group(2));
			} catch (NumberFormatException e) {
				continue;
			}
			if (porta < 1 || porta > 65535) {
				continue;
			}
			return Optional.of(new Convite(host, porta, senha));
		}
		return Optional.empty();
	}

	private static URI uriDe(String url) {
		try {
			URI uri = new URI(url);
			if (uri.getScheme() == null || uri.getHost() == null || uri.getHost().isBlank()) {
				throw new IllegalArgumentException("URL do convite inválida: " + url);
			}
			return uri;
		} catch (URISyntaxException e) {
			throw new IllegalArgumentException("URL do convite inválida: " + url, e);
		}
	}

	private static int portaPadrao(URI uri) {
		if (uri.getPort() > 0) {
			return uri.getPort();
		}
		String esquema = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
		return esquema.equals("https") || esquema.equals("wss") ? 443 : 80;
	}

	private static String extrairSenha(String texto) {
		Matcher matcher = PADRAO_SENHA.matcher(texto);
		if (matcher.find()) {
			return normalizarSenha(matcher.group(1));
		}
		return null;
	}

	private static boolean rotuloIgnorado(String host) {
		String normalizado = host.toLowerCase(Locale.ROOT);
		return normalizado.equals("senha") || normalizado.equals("endereco") || normalizado.equals("endereço")
				|| normalizado.equals("host") || normalizado.equals("ip") || normalizado.equals("porta")
				|| normalizado.equals("sala");
	}

	private static String normalizarSenha(String senha) {
		if (senha == null) {
			return null;
		}
		String limpa = senha.trim();
		return limpa.isEmpty() ? null : limpa;
	}
}
