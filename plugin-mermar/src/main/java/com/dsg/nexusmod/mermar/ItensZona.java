package com.dsg.nexusmod.mermar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Coleta os itens públicos que estão presentes em uma zona a partir da visão
 * pública autorizada: navios de jogadores, NPCs, ficha de mercador, token de
 * demanda, carta de modificação do porto e carta de evento vigente.
 */
final class ItensZona {

	enum Tipo {
		NAVIO, NPC, MERCADOR, DEMANDA, MODIFICACAO, MISSAO, EVENTO
	}

	record Item(Tipo tipo, String id, String titulo, String subtitulo, String zona, boolean oculto,
			boolean clicavel, int corIndice, JsonObject dados) {

		Item {
			tipo = tipo == null ? Tipo.MERCADOR : tipo;
			id = id == null ? "" : id;
			titulo = titulo == null ? "" : titulo;
			subtitulo = subtitulo == null ? "" : subtitulo;
			zona = zona == null ? "" : zona;
			dados = dados == null ? JsonObject.empty() : dados;
		}
	}

	private ItensZona() {
	}

	static List<Item> coletar(JsonObject visaoPublica, String zonaId, Map<String, String> nomesJogadores,
			Catalogo catalogo) {
		if (visaoPublica == null || zonaId == null || zonaId.isBlank()) {
			return List.of();
		}
		Map<String, String> nomes = nomesJogadores == null ? Map.of() : nomesJogadores;
		JsonObject mesa = visaoPublica.getObject("tabuleiro").orElse(visaoPublica);
		List<Item> itens = new ArrayList<>();

		coletarNavios(visaoPublica, mesa, zonaId, nomes, itens);
		coletarNpcs(visaoPublica, mesa, zonaId, itens);
		coletarMercador(visaoPublica, mesa, zonaId, itens);
		coletarPorto(visaoPublica, mesa, zonaId, catalogo, itens);
		coletarMissoes(visaoPublica, mesa, zonaId, catalogo, itens);
		coletarEvento(visaoPublica, mesa, zonaId, catalogo, itens);
		return List.copyOf(itens);
	}

	private static void coletarNavios(JsonObject visaoPublica, JsonObject mesa, String zonaId,
			Map<String, String> nomes, List<Item> itens) {
		for (JsonValue valor : array(visaoPublica, mesa, "navios").values()) {
			if (!(valor instanceof JsonObject navio)) {
				continue;
			}
			JsonObject posicao = navio.getObject("posicao").orElse(JsonObject.empty());
			if (!zonaId.equals(posicao.getString("zona").orElse(""))) {
				continue;
			}
			String jogador = navio.getString("jogador").orElse("");
			if (jogador.isBlank()) {
				continue;
			}
			JsonObject dadosNavio = navio.getObject("navio").orElse(JsonObject.empty());
			String tipoRotulo = dadosNavio.getString("tipoRotulo")
					.or(() -> dadosNavio.getString("tipo"))
					.orElse("Navio");
			String nomeJogador = nomes.getOrDefault(jogador, jogador);
			boolean emPorto = !"MAR".equalsIgnoreCase(posicao.getString("local").orElse("MAR"));
			String subtitulo = "Jogador " + nomeJogador + (emPorto ? " · porto" : " · mar");
			Map<String, Integer> recompensas = RecompensasPublicas.doJogador(visaoPublica, jogador);
			JsonObject dados = copiar(navio)
					.put("jogadorNome", nomeJogador)
					.put("situacaoPirata", RecompensasPublicas.situacao(recompensas))
					.put("recompensasTexto", RecompensasPublicas.descrever(recompensas))
					.put("zona", zonaId)
					.build();
			itens.add(new Item(Tipo.NAVIO, "navio:" + jogador, tipoRotulo, subtitulo, zonaId, false, true,
					ArtesMermar.corJogador(visaoPublica, jogador), dados));
		}
	}

	private static void coletarNpcs(JsonObject visaoPublica, JsonObject mesa, String zonaId, List<Item> itens) {
		for (JsonValue valor : array(visaoPublica, mesa, "npcs").values()) {
			if (!(valor instanceof JsonObject npc)) {
				continue;
			}
			if (!zonaId.equals(npc.getString("zona").orElse(""))) {
				continue;
			}
			String id = npc.getString("id").orElse("npc-" + itens.size());
			String capitao = npc.getString("capitao").orElse("?");
			String embarcacao = npc.getString("embarcacaoRotulo")
					.or(() -> npc.getString("embarcacao"))
					.orElse("Navio");
			String categoria = npc.getString("categoria").orElse("");
			String nacao = npc.getString("nacao").orElse("");
			StringBuilder subtitulo = new StringBuilder("Capitão ").append(capitao);
			if (!categoria.isBlank()) {
				subtitulo.append(" · ").append(rotuloCategoria(categoria));
			}
			if (!nacao.isBlank() && !"DESCONHECIDA".equalsIgnoreCase(nacao)) {
				subtitulo.append(" · ").append(rotuloNacao(nacao));
			}
			JsonObject dados = copiar(npc).put("zona", zonaId).build();
			itens.add(new Item(Tipo.NPC, "npc:" + id, "NPC " + embarcacao, subtitulo.toString(), zonaId,
					false, true, corNpc(categoria, nacao), dados));
		}
	}

	private static void coletarMercador(JsonObject visaoPublica, JsonObject mesa, String zonaId,
			List<Item> itens) {
		for (JsonValue valor : array(visaoPublica, mesa, "mercadoresPorZona").values()) {
			if (!(valor instanceof JsonObject mercador)) {
				continue;
			}
			if (!zonaId.equals(mercador.getString("zona").orElse(""))
					|| !mercador.getBoolean("presente").orElse(false)) {
				continue;
			}
			boolean oculto = mercador.getBoolean("viradaParaBaixo").orElse(true);
			String nacionalidade = mercador.getString("nacionalidade").orElse("");
			String subtitulo = oculto ? "Virada para baixo · oculta"
					: (nacionalidade.isBlank() ? "Presente na zona"
							: "Presente na zona · " + rotuloNacao(nacionalidade));
			JsonObject dados = copiar(mercador).put("zona", zonaId).build();
			itens.add(new Item(Tipo.MERCADOR, "mercador:" + zonaId, "Ficha de mercador", subtitulo, zonaId,
					oculto, true, 2, dados));
		}
	}

	private static void coletarPorto(JsonObject visaoPublica, JsonObject mesa, String zonaId, Catalogo catalogo,
			List<Item> itens) {
		for (JsonValue valor : array(visaoPublica, mesa, "portos").values()) {
			if (!(valor instanceof JsonObject porto)) {
				continue;
			}
			if (!zonaId.equals(porto.getString("zona").orElse(""))) {
				continue;
			}
			String portoId = porto.getString("id").orElse("");
			String portoNome = RotulosMapa.nomeZona(catalogo, zonaId, porto.getString("nome").orElse(""));
			if (portoNome.isBlank()) {
				portoNome = portoId;
			}
			coletarDemanda(zonaId, portoId, portoNome, porto, itens);
			coletarModificacao(zonaId, portoId, portoNome, porto, catalogo, itens);
		}
	}

	private static void coletarDemanda(String zonaId, String portoId, String portoNome, JsonObject porto,
			List<Item> itens) {
		JsonObject demanda = porto.getObject("demanda").orElse(JsonObject.empty());
		if (demanda.isEmpty()) {
			return;
		}
		boolean revelada = demanda.getBoolean("revelada").orElse(false);
		boolean oculta = !revelada || demanda.getBoolean("viradaParaBaixo").orElse(false);
		String mercadoria = demanda.getString("mercadoria").orElse("");
		String nomeDemanda = mercadoria.isBlank() ? "" : TokensCarga.nome(mercadoria);
		String titulo;
		if (oculta) {
			titulo = "Token de demanda (virado)";
		} else if (!nomeDemanda.isBlank()) {
			titulo = "Token de demanda — " + nomeDemanda;
		} else {
			String descricao = demanda.getString("descricao").orElse(demanda.getString("id").orElse("?"));
			titulo = "Token de demanda — " + descricao;
		}
		JsonObject dados = JsonObject.builder()
				.put("portoId", portoId)
				.put("portoNome", portoNome)
				.put("zona", zonaId)
				.put("revelada", revelada)
				.put("viradaParaBaixo", oculta)
				.put("id", demanda.getString("id").orElse(""))
				.put("tipo", demanda.getString("tipo").orElse(""))
				.put("descricao", demanda.getString("descricao").orElse(""))
				.put("mercadoria", mercadoria)
				.put("mercadoriaNome", nomeDemanda)
				.put("placeholder", demanda.getBoolean("placeholder").orElse(false))
				.build();
		itens.add(new Item(Tipo.DEMANDA, "demanda:" + portoId, titulo, portoNome, zonaId, oculta, false, 2, dados));
	}

	private static void coletarModificacao(String zonaId, String portoId, String portoNome, JsonObject porto,
			Catalogo catalogo, List<Item> itens) {
		JsonObject modificacao = porto.getObject("modificacao").orElse(JsonObject.empty());
		if (modificacao.isEmpty()) {
			return;
		}
		boolean revelada = modificacao.getBoolean("revelada").orElse(false);
		boolean oculta = !revelada || modificacao.getBoolean("viradaParaBaixo").orElse(false);
		String idCarta = modificacao.getString("id").orElse("");
		CartasCatalogo.Dados dadosCarta = dadosCarta(catalogo, idCarta);
		String rotulo = modificacao.getString("rotulo").orElse("");
		String titulo;
		if (oculta) {
			titulo = "Modificação (virada para baixo)";
		} else if (!rotulo.isBlank()) {
			titulo = rotulo;
		} else if (dadosCarta != null && !dadosCarta.titulo().isBlank()) {
			titulo = dadosCarta.titulo();
		} else {
			titulo = idCarta.isBlank() ? "Carta de modificação" : idCarta;
		}
		TipoModificacao tipoModificacao = tipoModificacao(modificacao, catalogo);
		JsonObject.Builder dadosBuilder = copiar(modificacao)
				.put("portoId", portoId)
				.put("portoNome", portoNome)
				.put("zona", zonaId)
				.put("revelada", revelada)
				.put("oculta", oculta);
		if (tipoModificacao != null) {
			dadosBuilder.put("modificacao", tipoModificacao.name());
		}
		JsonObject dados = dadosBuilder.build();
		itens.add(new Item(Tipo.MODIFICACAO, "modificacao:" + portoId, titulo,
				"Carta de modificação · " + portoNome, zonaId, oculta, true, 2, dados));
	}

	static TipoModificacao tipoModificacao(JsonObject dados, Catalogo catalogo) {
		if (dados == null || dados.isEmpty()) {
			return null;
		}
		String nome = dados.getString("modificacao").orElse("").trim();
		if (!nome.isBlank()) {
			try {
				return TipoModificacao.valueOf(nome.toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException ignorado) {
				// Tenta resolver pelo catálogo ou pelo rótulo.
			}
		}
		String id = dados.getString("id").orElse("").trim();
		if (catalogo != null && !id.isBlank()) {
			Optional<TipoModificacao> doCatalogo = catalogo.tipoModificacaoDaCarta(id);
			if (doCatalogo.isPresent()) {
				return doCatalogo.get();
			}
		}
		String rotulo = dados.getString("rotulo").orElse("").trim();
		if (!rotulo.isBlank()) {
			for (TipoModificacao tipo : TipoModificacao.values()) {
				if (tipo.rotulo().equalsIgnoreCase(rotulo)) {
					return tipo;
				}
			}
		}
		return null;
	}

	private static void coletarMissoes(JsonObject visaoPublica, JsonObject mesa, String zonaId, Catalogo catalogo,
			List<Item> itens) {
		for (JsonValue valor : array(visaoPublica, mesa, "missoesReveladas").values()) {
			if (!(valor instanceof JsonObject missao)) {
				continue;
			}
			String id = missao.getString("id").orElse("");
			JsonObject detalhes = missao.getObject("detalhes").orElse(JsonObject.empty());
			Carta carta = buscarCarta(catalogo, id);
			String local = detalhes.getString("local").filter(texto -> !texto.isBlank())
					.or(() -> carta == null ? Optional.empty() : Optional.ofNullable(carta.detalhes().local()))
					.orElse("");
			if (local.isBlank() || !localPertenceAZona(local, zonaId, visaoPublica, mesa, catalogo)) {
				continue;
			}
			CartasCatalogo.Dados dadosCarta = carta == null ? null : CartasCatalogo.dadoDeCarta(catalogo, carta);
			String nome = dadosCarta != null && !dadosCarta.titulo().isBlank() ? dadosCarta.titulo()
					: detalhes.getString("nome").filter(texto -> !texto.isBlank())
							.orElse(id.isBlank() ? "Carta de missão" : id);
			String nomeLocal = nomeLocal(local, visaoPublica, mesa, catalogo);
			String subtitulo = "Carta de missão" + (nomeLocal.isBlank() ? "" : " · " + nomeLocal);
			JsonObject dados = copiar(missao)
					.put("zona", zonaId)
					.put("nome", nome)
					.put("local", local)
					.build();
			itens.add(new Item(Tipo.MISSAO, "missao:" + (id.isBlank() ? zonaId : id), nome, subtitulo, zonaId,
					false, true, 2, dados));
		}
	}

	private static String nomeLocal(String local, JsonObject visaoPublica, JsonObject mesa, Catalogo catalogo) {
		for (JsonValue valor : array(visaoPublica, mesa, "portos").values()) {
			if (valor instanceof JsonObject porto && local.equalsIgnoreCase(porto.getString("id").orElse(""))) {
				String zonaId = porto.getString("zona").orElse("");
				return RotulosMapa.rotuloPorto(porto.getString("nome").orElse(""), zonaId, "", catalogo);
			}
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa porto = catalogo.mapa().portosPorId().get(local);
			if (porto != null) {
				return porto.nome();
			}
			ZonaMapa zona = catalogo.mapa().zona(local).orElse(null);
			if (zona != null && !zona.nome().isBlank()) {
				return zona.nome();
			}
		}
		return local;
	}

	private static void coletarEvento(JsonObject visaoPublica, JsonObject mesa, String zonaId, Catalogo catalogo,
			List<Item> itens) {
		JsonObject evento = visaoPublica.getObject("eventoAtual")
				.or(() -> mesa.getObject("eventoAtual"))
				.orElse(visaoPublica.getObject("evento").orElse(null));
		if (evento == null || evento.isEmpty()) {
			return;
		}
		String eventoId = evento.getString("id").orElse("");
		Carta carta = buscarCarta(catalogo, eventoId);
		CartasCatalogo.Dados dadosCarta = carta == null ? null : CartasCatalogo.dadoDeCarta(catalogo, carta);
		String local = carta == null ? evento.getString("local").orElse("")
				: carta.detalhes().local();
		if (!local.isBlank() && !localPertenceAZona(local, zonaId, visaoPublica, mesa, catalogo)) {
			return;
		}
		String titulo = dadosCarta != null && !dadosCarta.titulo().isBlank() ? dadosCarta.titulo()
				: evento.getString("nome").orElse(eventoId.isBlank() ? "Carta de evento" : "Evento " + eventoId);
		JsonObject.Builder dados = copiar(evento).put("zona", zonaId);
		if (dadosCarta != null) {
			dados.put("nome", dadosCarta.titulo());
		}
		if (!local.isBlank()) {
			dados.put("local", local);
		}
		String nomeLocal = local.isBlank() ? "" : nomeLocal(local, visaoPublica, mesa, catalogo);
		itens.add(new Item(Tipo.EVENTO, "evento:" + (eventoId.isBlank() ? zonaId : eventoId), titulo,
				"Carta de evento" + (nomeLocal.isBlank() ? "" : " · " + nomeLocal), zonaId, false, true, 2,
				dados.build()));
	}

	private static boolean localPertenceAZona(String local, String zonaId, JsonObject visaoPublica, JsonObject mesa,
			Catalogo catalogo) {
		if (local.equalsIgnoreCase(zonaId)) {
			return true;
		}
		for (JsonValue valor : array(visaoPublica, mesa, "portos").values()) {
			if (valor instanceof JsonObject porto && local.equalsIgnoreCase(porto.getString("id").orElse(""))) {
				return zonaId.equalsIgnoreCase(porto.getString("zona").orElse(""));
			}
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa porto = catalogo.mapa().portosPorId().get(local);
			if (porto != null) {
				return zonaId.equalsIgnoreCase(porto.id());
			}
			ZonaMapa zona = catalogo.mapa().zona(local).orElse(null);
			if (zona != null) {
				return zonaId.equalsIgnoreCase(zona.id());
			}
		}
		return false;
	}

	private static CartasCatalogo.Dados dadosCarta(Catalogo catalogo, String idCarta) {
		Carta carta = buscarCarta(catalogo, idCarta);
		return carta == null ? null : CartasCatalogo.dadoDeCarta(catalogo, carta);
	}

	private static Carta buscarCarta(Catalogo catalogo, String idCarta) {
		if (catalogo == null || idCarta == null || idCarta.isBlank()) {
			return null;
		}
		for (Carta carta : catalogo.cartas()) {
			if (carta.id().equalsIgnoreCase(idCarta.trim())) {
				return carta;
			}
		}
		return null;
	}

	private static JsonArray array(JsonObject principal, JsonObject mesa, String chave) {
		Optional<JsonArray> direto = principal.getArray(chave);
		if (direto.isPresent()) {
			return direto.get();
		}
		return mesa.getArray(chave).orElse(JsonArray.empty());
	}

	private static JsonObject.Builder copiar(JsonObject origem) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String chave : origem.keys()) {
			builder.put(chave, origem.get(chave));
		}
		return builder;
	}

	private static int corNpc(String categoria, String nacao) {
		String normalizada = nacao == null ? "" : nacao.trim().toUpperCase(Locale.ROOT);
		return switch (normalizada) {
			case "INGLATERRA" -> 0;
			case "FRANCA" -> 1;
			case "ESPANHA" -> 2;
			case "HOLANDA" -> 3;
			default -> "PIRATA".equalsIgnoreCase(categoria) ? 0 : 2;
		};
	}

	private static String rotuloCategoria(String categoria) {
		String normalizada = categoria == null ? "" : categoria.trim().toUpperCase(Locale.ROOT);
		return switch (normalizada) {
			case "NAVAL" -> "Naval";
			case "PIRATA" -> "Pirata";
			default -> categoria == null ? "" : categoria;
		};
	}

	private static String rotuloNacao(String nacao) {
		String normalizada = nacao == null ? "" : nacao.trim().toUpperCase(Locale.ROOT);
		return switch (normalizada) {
			case "ESPANHA" -> "Espanha";
			case "INGLATERRA" -> "Inglaterra";
			case "FRANCA" -> "França";
			case "HOLANDA" -> "Holanda";
			case "PIRATA" -> "Pirata";
			case "DESCONHECIDA" -> "Desconhecida";
			default -> nacao == null ? "" : nacao;
		};
	}
}
