package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Dados de uma carta que coloca ou substitui um capitão NPC. {@code rodada <= 0}
 * indica que a colocação ocorre ao final da rodada em que a carta foi resolvida.
 */
public record EntradaNpc(String id, String capitao, CategoriaNpc categoria, Nacao nacao, TipoNavio embarcacao,
		String zonaId, Pericias pericias, int rodada, boolean placeholder) {

	public EntradaNpc {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id do NPC é obrigatório");
		}
		if (capitao == null || capitao.isBlank()) {
			throw new IllegalArgumentException("capitão do NPC é obrigatório");
		}
		Objects.requireNonNull(categoria, "categoria do NPC é obrigatória");
		Objects.requireNonNull(pericias, "perícias do NPC são obrigatórias");
		zonaId = zonaId == null ? "" : zonaId.trim();
		if (rodada < 0) {
			throw new IllegalArgumentException("Rodada de entrada não pode ser negativa");
		}
		if (categoria == CategoriaNpc.NAVAL) {
			if (nacao == null || nacao == Nacao.DESCONHECIDA) {
				throw new IllegalArgumentException("NPC naval exige nação conhecida");
			}
			if (embarcacao != null && embarcacao != TipoNavio.FRAGATA && embarcacao != TipoNavio.MAN_O_WAR) {
				throw new IllegalArgumentException("Embarcação naval inválida: " + embarcacao);
			}
		} else {
			if (embarcacao != TipoNavio.ESCUNA && embarcacao != TipoNavio.FRAGATA) {
				throw new IllegalArgumentException("NPC pirata deve ser ESCUNA ou FRAGATA");
			}
			nacao = nacao == null ? Nacao.DESCONHECIDA : nacao;
		}
	}

	/**
	 * Cria o NPC da entrada: navais usam fragata em paz e man-of-war em guerra; o
	 * pirata usa a embarcação declarada.
	 *
	 * @param nacaoEmGuerra indica se a nação do NPC naval está em guerra
	 * @return o NPC criado
	 */
	public Npc criarNpc(boolean nacaoEmGuerra) {
		TipoNavio embarcacaoFinal = categoria == CategoriaNpc.NAVAL
				? (nacaoEmGuerra ? TipoNavio.MAN_O_WAR : TipoNavio.FRAGATA)
				: embarcacao;
		return new Npc(id, capitao, categoria, nacao, embarcacaoFinal, pericias, zonaId, placeholder);
	}

	/** Serializa a entrada do NPC em JSON. */
	public ObjetoJson paraJson() {
		return ObjetoJson.builder()
				.put("id", id)
				.put("capitao", capitao)
				.put("categoria", categoria.name())
				.put("nacao", nacao == null ? Nacao.DESCONHECIDA.name() : nacao.name())
				.put("embarcacao", embarcacao == null ? TipoNavio.FRAGATA.name() : embarcacao.name())
				.put("zona", zonaId)
				.put("navegacao", BigDecimal.valueOf(pericias.navegacao()))
				.put("rastrear", BigDecimal.valueOf(pericias.rastrear()))
				.put("lideranca", BigDecimal.valueOf(pericias.lideranca()))
				.put("rodada", BigDecimal.valueOf(rodada))
				.put("placeholder", placeholder)
				.build();
	}
}
