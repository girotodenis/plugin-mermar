package com.dsg.nexusmod.network;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Versão do protocolo de uma aplicação sobre a API de rede. A compatibilidade
 * exige o mesmo número principal; a versão secundária pode avançar sem quebrar
 * clientes existentes.
 */
public record VersaoProtocolo(int principal, int secundaria) implements Comparable<VersaoProtocolo> {

	private static final Pattern FORMATO = Pattern.compile("(\\d+)\\.(\\d+)");

	public VersaoProtocolo {
		if (principal < 0 || secundaria < 0) {
			throw new IllegalArgumentException("Versão de protocolo não pode ser negativa");
		}
	}

	public static VersaoProtocolo de(String texto) {
		String limpo = texto == null ? "" : texto.trim();
		Matcher matcher = FORMATO.matcher(limpo);
		if (!matcher.matches()) {
			throw new IllegalArgumentException("Versão de protocolo inválida: " + texto);
		}
		try {
			return new VersaoProtocolo(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Versão de protocolo inválida: " + texto, e);
		}
	}

	public boolean compativelCom(VersaoProtocolo outra) {
		return outra != null && principal == outra.principal;
	}

	public String formato() {
		return principal + "." + secundaria;
	}

	@Override
	public int compareTo(VersaoProtocolo outra) {
		Objects.requireNonNull(outra, "outra versão é obrigatória");
		int porPrincipal = Integer.compare(principal, outra.principal);
		return porPrincipal != 0 ? porPrincipal : Integer.compare(secundaria, outra.secundaria);
	}

	@Override
	public String toString() {
		return formato();
	}
}
