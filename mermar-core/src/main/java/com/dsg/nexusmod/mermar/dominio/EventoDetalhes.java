package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Metadados estruturados de uma carta de evento: momento de aplicação,
 * permanência, ícones de ativação de NPC, entrada de NPC e parâmetros
 * específicos (por exemplo, intensidade da tempestade).
 */
public record EventoDetalhes(MomentoEvento momento, boolean manter, List<AtivacaoNpc> ativacoes,
		EntradaNpc entradaNpc, Map<String, String> parametros) {

	private static final EventoDetalhes VAZIO = new EventoDetalhes(null, false, List.of(), null, Map.of());

	public EventoDetalhes {
		ativacoes = ativacoes == null ? List.of() : List.copyOf(ativacoes);
		Map<String, String> copia = new LinkedHashMap<>();
		if (parametros != null) {
			parametros.forEach((chave, valor) -> {
				if (chave != null && !chave.isBlank() && valor != null && !valor.isBlank()) {
					copia.put(chave.trim(), valor.trim());
				}
			});
		}
		parametros = Map.copyOf(copia);
	}

	/** Instância compartilhada sem nenhum dado de evento. */
	public static EventoDetalhes vazio() {
		return VAZIO;
	}

	/** Indica se há algum dado de evento preenchido. */
	public boolean temDados() {
		return momento != null || manter || !ativacoes.isEmpty() || entradaNpc != null || !parametros.isEmpty();
	}

	/** Valor do parâmetro com o nome informado (chave em trim), ou {@code null}. */
	public String parametro(String nome) {
		return nome == null ? null : parametros.get(nome.trim());
	}

	/**
	 * Interpreta um parâmetro como inteiro, usando o padrão quando ausente.
	 *
	 * @throws IllegalStateException quando o parâmetro existe mas não é numérico
	 */
	public int parametroInteiro(String nome, int padrao) {
		String valor = parametro(nome);
		if (valor == null) {
			return padrao;
		}
		try {
			return Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			throw new IllegalStateException("Parâmetro de evento não numérico: " + nome + "=" + valor, e);
		}
	}

	/** Serializa os detalhes do evento, omitindo campos ausentes/vazios. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder();
		if (momento != null) {
			builder.put("momento", momento.name());
		}
		builder.put("manter", manter);
		if (!ativacoes.isEmpty()) {
			List<ValorJson> valores = new ArrayList<>(ativacoes.size());
			for (AtivacaoNpc ativacao : ativacoes) {
				valores.add(ativacao.paraJson());
			}
			builder.put("ativacoes", ListaJson.of(valores.toArray(ValorJson[]::new)));
		}
		if (entradaNpc != null) {
			builder.put("entradaNpc", entradaNpc.paraJson());
		}
		if (!parametros.isEmpty()) {
			ObjetoJson.Builder params = ObjetoJson.builder();
			for (Map.Entry<String, String> entrada : parametros.entrySet()) {
				params.put(entrada.getKey(), entrada.getValue());
			}
			builder.put("parametros", params.build());
		}
		return builder.build();
	}
}
