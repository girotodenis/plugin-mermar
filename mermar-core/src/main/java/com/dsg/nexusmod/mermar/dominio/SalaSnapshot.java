package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Retrato imutável e público da sala. Não contém tokens de reconexão nem
 * qualquer estado privado dos participantes.
 */
public record SalaSnapshot(String id, String nome, Sala.Estado estado, int limiteMinimo, int limiteMaximo,
		boolean intervaloConfirmado, String anfitriaoId, List<Participante> participantes) {

	/** Dados públicos de um participante (sem token de reconexão). */
	public record Participante(String id, String nome, boolean anfitriao, boolean pronto, boolean conectado) {

		public Participante {
			Objects.requireNonNull(id, "id é obrigatório");
			Objects.requireNonNull(nome, "nome é obrigatório");
		}
	}

	public SalaSnapshot {
		Objects.requireNonNull(id, "id é obrigatório");
		Objects.requireNonNull(nome, "nome é obrigatório");
		Objects.requireNonNull(estado, "estado é obrigatório");
		Objects.requireNonNull(anfitriaoId, "anfitrião é obrigatório");
		participantes = List.copyOf(Objects.requireNonNull(participantes, "participantes são obrigatórios"));
	}

	/** Serializa o snapshot público em JSON. */
	public ObjetoJson paraJson() {
		List<ValorJson> itens = new ArrayList<>(participantes.size());
		for (Participante participante : participantes) {
			itens.add(ObjetoJson.builder()
					.put("id", participante.id())
					.put("nome", participante.nome())
					.put("anfitriao", participante.anfitriao())
					.put("pronto", participante.pronto())
					.put("conectado", participante.conectado())
					.build());
		}
		return ObjetoJson.builder()
				.put("id", id)
				.put("nome", nome)
				.put("estado", estado.name())
				.put("limiteMinimo", BigDecimal.valueOf(limiteMinimo))
				.put("limiteMaximo", BigDecimal.valueOf(limiteMaximo))
				.put("intervaloConfirmado", intervaloConfirmado)
				.put("anfitriao", anfitriaoId)
				.put("participantes", ListaJson.of(itens.toArray(ValorJson[]::new)))
				.build();
	}

	/**
	 * Reconstrói o snapshot a partir do JSON público.
	 *
	 * @throws IllegalArgumentException quando falta um campo ou ele é inválido
	 */
	public static SalaSnapshot deJson(ObjetoJson json) {
		Objects.requireNonNull(json, "json é obrigatório");
		List<Participante> participantes = new ArrayList<>();
		ListaJson array = json.getArray("participantes")
				.orElseThrow(() -> new IllegalArgumentException("campo 'participantes' ausente"));
		for (ValorJson valor : array.values()) {
			if (!(valor instanceof ObjetoJson item)) {
				throw new IllegalArgumentException("participante deve ser objeto JSON");
			}
			participantes.add(new Participante(
					texto(item, "id"),
					texto(item, "nome"),
					booleano(item, "anfitriao"),
					booleano(item, "pronto"),
					booleano(item, "conectado")));
		}
		Sala.Estado estado;
		try {
			estado = Sala.Estado.valueOf(texto(json, "estado"));
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("estado de sala inválido: " + texto(json, "estado"), e);
		}
		return new SalaSnapshot(
				texto(json, "id"),
				texto(json, "nome"),
				estado,
				inteiro(json, "limiteMinimo"),
				inteiro(json, "limiteMaximo"),
				booleano(json, "intervaloConfirmado"),
				texto(json, "anfitriao"),
				participantes);
	}

	/** Participante com o id informado, ou {@code null}. */
	public Participante participante(String idJogador) {
		return participantes.stream().filter(p -> p.id().equals(idJogador)).findFirst().orElse(null);
	}

	private static String texto(ObjetoJson json, String chave) {
		return json.getString(chave)
				.orElseThrow(() -> new IllegalArgumentException("campo '" + chave + "' ausente ou inválido"));
	}

	private static boolean booleano(ObjetoJson json, String chave) {
		return json.getBoolean(chave)
				.orElseThrow(() -> new IllegalArgumentException("campo '" + chave + "' ausente ou inválido"));
	}

	private static int inteiro(ObjetoJson json, String chave) {
		BigDecimal valor = json.getNumber(chave)
				.orElseThrow(() -> new IllegalArgumentException("campo '" + chave + "' ausente ou inválido"));
		try {
			return valor.intValueExact();
		} catch (ArithmeticException e) {
			throw new IllegalArgumentException("campo '" + chave + "' deve ser inteiro", e);
		}
	}
}
