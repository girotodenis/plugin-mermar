package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Navio NPC em jogo. Navais são limitados a um por nação; piratas, a uma
 * escuna e uma fragata. A embarcação e a zona podem mudar durante a partida
 * (guerra e movimento), enquanto a identidade do capitão permanece.
 */
public final class Npc {

	private final String id;
	private final String capitao;
	private final CategoriaNpc categoria;
	private final Nacao nacao;
	private final Pericias pericias;
	private final boolean placeholder;
	private final Map<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
	private TipoNavio embarcacao;
	private String zonaId;

	public Npc(String id, String capitao, CategoriaNpc categoria, Nacao nacao, TipoNavio embarcacao,
			Pericias pericias, String zonaId, boolean placeholder) {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id do NPC é obrigatório");
		}
		if (capitao == null || capitao.isBlank()) {
			throw new IllegalArgumentException("capitão do NPC é obrigatório");
		}
		Objects.requireNonNull(categoria, "categoria do NPC é obrigatória");
		Objects.requireNonNull(embarcacao, "embarcação do NPC é obrigatória");
		Objects.requireNonNull(pericias, "perícias do NPC são obrigatórias");
		if (categoria == CategoriaNpc.NAVAL) {
			if (nacao == null || nacao == Nacao.DESCONHECIDA) {
				throw new IllegalArgumentException("NPC naval exige nação conhecida");
			}
			if (embarcacao != TipoNavio.FRAGATA && embarcacao != TipoNavio.MAN_O_WAR) {
				throw new IllegalArgumentException("Embarcação naval inválida: " + embarcacao);
			}
		} else if (embarcacao != TipoNavio.ESCUNA && embarcacao != TipoNavio.FRAGATA) {
			throw new IllegalArgumentException("NPC pirata deve ser ESCUNA ou FRAGATA");
		}
		if (zonaId == null || zonaId.isBlank()) {
			throw new IllegalArgumentException("Zona do NPC é obrigatória");
		}
		this.id = id;
		this.capitao = capitao;
		this.categoria = categoria;
		this.nacao = nacao == null ? Nacao.DESCONHECIDA : nacao;
		this.embarcacao = embarcacao;
		this.pericias = pericias;
		this.zonaId = zonaId.trim();
		this.placeholder = placeholder;
	}

	public String id() {
		return id;
	}

	public String capitao() {
		return capitao;
	}

	public CategoriaNpc categoria() {
		return categoria;
	}

	public Nacao nacao() {
		return nacao;
	}

	public TipoNavio embarcacao() {
		return embarcacao;
	}

	public Pericias pericias() {
		return pericias;
	}

	public String zonaId() {
		return zonaId;
	}

	public boolean placeholder() {
		return placeholder;
	}

	public String chave() {
		return AtivacaoNpc.chaveNpc(categoria, nacao, embarcacao);
	}

	public void moverPara(String novaZonaId) {
		if (novaZonaId == null || novaZonaId.isBlank()) {
			throw new IllegalArgumentException("Zona de destino do NPC é obrigatória");
		}
		zonaId = novaZonaId.trim();
	}

	public void definirEmbarcacao(TipoNavio novaEmbarcacao) {
		Objects.requireNonNull(novaEmbarcacao, "embarcação do NPC é obrigatória");
		embarcacao = novaEmbarcacao;
	}

	public int dano(LocalImpacto local) {
		return local == null ? 0 : danos.getOrDefault(local, 0);
	}

	public void aplicarDano(LocalImpacto local, int pontos) {
		Objects.requireNonNull(local, "local de impacto é obrigatório");
		if (pontos <= 0) {
			return;
		}
		danos.merge(local, pontos, Integer::sum);
	}

	public void restaurarDanos() {
		danos.clear();
	}

	/** Navio-base derivado do tipo da embarcação (atributos ainda provisórios). */
	public Navio navioBase() {
		return NaviosIniciais.criarDoTipo("NPC-" + id, embarcacao);
	}

	public int canhoesAtuais() {
		return Math.max(0, navioBase().canhoes() - dano(LocalImpacto.CANHOES));
	}

	public int tripulacaoAtual() {
		return Math.max(0, navioBase().tripulacao() - dano(LocalImpacto.TRIPULACAO));
	}

	public ObjetoJson paraJson() {
		ObjetoJson.Builder danosJson = ObjetoJson.builder();
		for (Map.Entry<LocalImpacto, Integer> entrada : danos.entrySet()) {
			danosJson.put(entrada.getKey().name(), BigDecimal.valueOf(entrada.getValue()));
		}
		return ObjetoJson.builder()
				.put("id", id)
				.put("capitao", capitao)
				.put("categoria", categoria.name())
				.put("nacao", nacao.name())
				.put("embarcacao", embarcacao.name())
				.put("embarcacaoRotulo", embarcacao.rotulo())
				.put("zona", zonaId)
				.put("navegacao", BigDecimal.valueOf(pericias.navegacao()))
				.put("rastrear", BigDecimal.valueOf(pericias.rastrear()))
				.put("lideranca", BigDecimal.valueOf(pericias.lideranca()))
				.put("placeholder", placeholder)
				.put("danos", danosJson.build())
				.build();
	}

	public Npc copia() {
		Npc copia = new Npc(id, capitao, categoria, nacao, embarcacao, pericias, zonaId, placeholder);
		for (LocalImpacto local : LocalImpacto.values()) {
			if (dano(local) > 0) {
				copia.aplicarDano(local, dano(local));
			}
		}
		return copia;
	}
}
