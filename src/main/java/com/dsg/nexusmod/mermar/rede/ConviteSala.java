package com.dsg.nexusmod.mermar.rede;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Formata e interpreta o texto de convite da sala (endereço público ou local
 * e senha opcional) copiado pelo anfitrião e colado pelo convidado.
 */
public final class ConviteSala {

	private static final Pattern PADRAO_ENDERECO = Pattern
			.compile("(?<![A-Za-z0-9_.-])([A-Za-z0-9][A-Za-z0-9_.-]{0,252}):(\\d{1,5})(?!\\d)");
	private static final Pattern PADRAO_SENHA = Pattern.compile("(?im)^\\s*senha\\s*:\\s*(.+?)\\s*$");

	public record Convite(String host, int porta, String senha) {

		public Convite {
			if (host == null || host.isBlank()) {
				throw new IllegalArgumentException("Endereço do convite é obrigatório");
			}
			host = host.trim();
			if (porta < 1 || porta > 65535) {
				throw new IllegalArgumentException("Porta do convite inválida: " + porta);
			}
			senha = normalizarSenha(senha);
		}

		public String texto() {
			return formatar(host, porta, senha);
		}
	}

	private ConviteSala() {
	}

	public static String formatar(EnderecoPublico endereco, String senha) {
		if (endereco == null) {
			throw new IllegalArgumentException("Endereço público é obrigatório");
		}
		return formatar(endereco.host(), endereco.porta(), senha);
	}

	public static String formatar(String host, int porta, String senha) {
		if (host == null || host.isBlank()) {
			throw new IllegalArgumentException("Endereço do convite é obrigatório");
		}
		StringBuilder texto = new StringBuilder("Sala Mermar\n");
		texto.append("Endereço: ").append(host.trim()).append(':').append(porta);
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
