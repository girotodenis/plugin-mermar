package com.dsg.nexusmod.mermar;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;

/**
 * Lê a trilha pública de recompensas e descreve a situação de pirataria de um
 * jogador. Pela regra do jogo base, qualquer recompensa ativa (nível maior que
 * zero) torna o capitão pirata.
 */
final class RecompensasPublicas {

	private RecompensasPublicas() {
	}

	static Map<String, Integer> doJogador(ObjetoApresentacao visaoPublica, String jogadorId) {
		Map<String, Integer> resultado = new LinkedHashMap<>();
		if (visaoPublica == null || jogadorId == null || jogadorId.isBlank()) {
			return resultado;
		}
		ObjetoApresentacao tabuleiro = visaoPublica.getObject("tabuleiro").orElse(ObjetoApresentacao.empty());
		for (ObjetoApresentacao fonte : List.of(visaoPublica, tabuleiro)) {
			ObjetoApresentacao trilha = fonte.getObject("trilhaRecompensas").orElse(null);
			if (trilha == null) {
				continue;
			}
			ObjetoApresentacao porJogador = trilha.getObject("porJogador").orElse(null);
			if (porJogador == null) {
				continue;
			}
			ValorApresentacao valor = porJogador.get(jogadorId);
			if (valor instanceof ListaApresentacao linhas) {
				for (ValorApresentacao item : linhas.values()) {
					String linha = item instanceof TextoApresentacao texto ? texto.value()
							: item == null ? "" : String.valueOf(item.toJavaObject());
					adicionar(resultado, linha);
				}
			} else if (valor instanceof ObjetoApresentacao objeto) {
				for (String nacao : objeto.keys()) {
					int nivel = objeto.getNumber(nacao).map(BigDecimal::intValue).orElse(0);
					if (nivel > 0) {
						resultado.put(nacao, nivel);
					}
				}
			}
			if (!resultado.isEmpty()) {
				break;
			}
		}
		return resultado;
	}

	static String situacao(Map<String, Integer> recompensas) {
		return recompensas == null || recompensas.isEmpty() ? "Não pirata" : "Pirata";
	}

	static String descrever(Map<String, Integer> recompensas) {
		if (recompensas == null || recompensas.isEmpty()) {
			return "nenhuma nação";
		}
		List<String> partes = new ArrayList<>(recompensas.size());
		for (Map.Entry<String, Integer> entrada : recompensas.entrySet()) {
			partes.add(rotuloNacao(entrada.getKey()) + " (nível " + entrada.getValue() + ")");
		}
		return String.join(", ", partes);
	}

	private static void adicionar(Map<String, Integer> resultado, String linha) {
		if (linha == null || linha.isBlank()) {
			return;
		}
		int separador = linha.indexOf('=');
		if (separador <= 0) {
			return;
		}
		String nacao = linha.substring(0, separador).trim();
		try {
			int nivel = Integer.parseInt(linha.substring(separador + 1).trim());
			if (!nacao.isEmpty() && nivel > 0) {
				resultado.put(nacao, nivel);
			}
		} catch (NumberFormatException ignored) {
			// linha de recompensa inválida é ignorada
		}
	}

	static String rotuloNacao(String codigo) {
		String chave = codigo == null ? "" : codigo.trim().toUpperCase(Locale.ROOT);
		return switch (chave) {
			case "ESPANHA" -> "Espanha";
			case "INGLATERRA" -> "Inglaterra";
			case "FRANCA" -> "França";
			case "HOLANDA" -> "Holanda";
			case "DESCONHECIDA", "" -> "Desconhecida";
			default -> codigo == null ? "" : codigo;
		};
	}
}
