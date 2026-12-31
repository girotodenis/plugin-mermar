package com.dsg.nexusmod.mermar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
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

	private ItensZona() {
	}

	static List<ModeloItemZona> coletar(ObjetoApresentacao visaoPublica, String zonaId, Map<String, String> nomesJogadores,
			Catalogo catalogo) {
		return coletar(visaoPublica, zonaId, nomesJogadores, catalogo, ObjetoApresentacao.empty(), "");
	}

	/**
	 * Coleta os itens da zona usando também a visão privada do próprio jogador:
	 * armas especiais do navio próprio vêm de
	 * {@code visaoPrivada.recursos.armasEspeciais}; navios de terceiros nunca
	 * expõem armas (o campo público foi removido por privacidade) e as
	 * modificações continuam sendo lidas da visão pública.
	 */
	static List<ModeloItemZona> coletar(ObjetoApresentacao visaoPublica, String zonaId, Map<String, String> nomesJogadores,
			Catalogo catalogo, ObjetoApresentacao visaoPrivada, String meuJogadorId) {
		if (visaoPublica == null || zonaId == null || zonaId.isBlank()) {
			return List.of();
		}
		Map<String, String> nomes = nomesJogadores == null ? Map.of() : nomesJogadores;
		ObjetoApresentacao privada = visaoPrivada == null ? ObjetoApresentacao.empty() : visaoPrivada;
		String meuId = meuJogadorId == null ? "" : meuJogadorId;
		ObjetoApresentacao mesa = visaoPublica.getObject("tabuleiro").orElse(visaoPublica);
		List<ModeloItemZona> itens = new ArrayList<>();

		coletarHabilidadeZona(visaoPublica, mesa, zonaId, catalogo, itens);
		coletarNavios(visaoPublica, mesa, zonaId, nomes, privada, meuId, itens);
		coletarNpcs(visaoPublica, mesa, zonaId, itens);
		coletarMercador(visaoPublica, mesa, zonaId, itens);
		coletarPorto(visaoPublica, mesa, zonaId, catalogo, itens);
		coletarMissoes(visaoPublica, mesa, zonaId, catalogo, itens);
		coletarEvento(visaoPublica, mesa, zonaId, catalogo, itens);
		return List.copyOf(itens);
	}

	private static void coletarHabilidadeZona(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa,
			String zonaId, Catalogo catalogo, List<ModeloItemZona> itens) {
		String efeito = "";
		String nomeZona = "";
		String nacionalidade = "";
		boolean confirmado = false;

		for (ValorApresentacao valor : array(visaoPublica, mesa, "zonas").values()) {
			if (valor instanceof ObjetoApresentacao zona
					&& zonaId.equals(zona.getString("id").orElse(""))) {
				nomeZona = zona.getString("nome").orElse("");
				efeito = zona.getString("efeitoLocal").orElse("");
				confirmado = zona.getBoolean("efeitoConfirmado").orElse(false);
				nacionalidade = zona.getString("nacionalidade").orElse("");
				break;
			}
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zonaCatalogo = catalogo.mapa().zona(zonaId).orElse(null);
			if (zonaCatalogo != null) {
				if (nomeZona.isBlank()) {
					nomeZona = zonaCatalogo.nome();
				}
				if (efeito.isBlank()) {
					efeito = zonaCatalogo.efeitoLocal();
					confirmado = zonaCatalogo.efeitoConfirmado();
				}
				if (nacionalidade.isBlank()) {
					nacionalidade = zonaCatalogo.nacao().name();
				}
			}
		}
		if (efeito.isBlank()) {
			return;
		}
		if (nomeZona.isBlank()) {
			nomeZona = zonaId;
		}
		String numeroZona = numeroZona(zonaId);
		String titulo = numeroZona.isBlank() ? nomeZona
				: "Zona " + numeroZona + " - " + nomeZona;
		ObjetoApresentacao dados = ObjetoApresentacao.builder()
				.put("zona", zonaId)
				.put("nome", nomeZona)
				.put("efeitoLocal", efeito)
				.put("efeitoConfirmado", confirmado)
				.put("nacionalidade", nacionalidade)
				.build();
		itens.add(new ModeloItemZona(ModeloItemZona.Tipo.ZONA, "zona:" + zonaId,
				titulo, "Habilidade da zona", zonaId, false, true, 2, dados));
	}

	private static String numeroZona(String zonaId) {
		if (zonaId == null) {
			return "";
		}
		String id = zonaId.trim();
		if (!id.regionMatches(true, 0, "Z", 0, 1) || id.length() <= 1) {
			return "";
		}
		String numero = id.substring(1);
		if (!numero.matches("\\d+")) {
			return "";
		}
		return String.valueOf(Integer.parseInt(numero));
	}

	private static void coletarNavios(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa, String zonaId,
			Map<String, String> nomes, ObjetoApresentacao visaoPrivada, String meuJogadorId,
			List<ModeloItemZona> itens) {
		for (ValorApresentacao valor : array(visaoPublica, mesa, "navios").values()) {
			if (!(valor instanceof ObjetoApresentacao navio)) {
				continue;
			}
			ObjetoApresentacao posicao = navio.getObject("posicao").orElse(ObjetoApresentacao.empty());
			if (!zonaId.equals(posicao.getString("zona").orElse(""))) {
				continue;
			}
			String jogador = navio.getString("jogador").orElse("");
			if (jogador.isBlank()) {
				continue;
			}
			ObjetoApresentacao dadosNavio = navio.getObject("navio").orElse(ObjetoApresentacao.empty());
			String tipoRotulo = dadosNavio.getString("tipoRotulo")
					.or(() -> dadosNavio.getString("tipo"))
					.orElse("Navio");
			String nomeJogador = nomes.getOrDefault(jogador, jogador);
			boolean emPorto = !"MAR".equalsIgnoreCase(posicao.getString("local").orElse("MAR"));
			String subtitulo = "Jogador " + nomeJogador + (emPorto ? " · porto" : " · mar");
			Map<String, Integer> recompensas = RecompensasPublicas.doJogador(visaoPublica, jogador);
			ObjetoApresentacao.Builder dadosBuilder = copiar(navio)
					.put("jogadorNome", nomeJogador)
					.put("situacaoPirata", RecompensasPublicas.situacao(recompensas))
					.put("recompensasTexto", RecompensasPublicas.descrever(recompensas))
					.put("zona", zonaId);
			ObjetoApresentacao estadoComArmas = estadoNavioComArmas(navio, jogador, visaoPrivada, meuJogadorId);
			if (estadoComArmas != null) {
				dadosBuilder.put("danos", estadoComArmas);
			}
			ObjetoApresentacao dados = dadosBuilder.build();
			itens.add(new ModeloItemZona(ModeloItemZona.Tipo.NAVIO, "navio:" + jogador, tipoRotulo, subtitulo, zonaId, false, true,
					ArtesMermar.corJogador(visaoPublica, jogador), dados));
		}
	}

	private static void coletarNpcs(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa, String zonaId, List<ModeloItemZona> itens) {
		for (ValorApresentacao valor : array(visaoPublica, mesa, "npcs").values()) {
			if (!(valor instanceof ObjetoApresentacao npc)) {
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
			ObjetoApresentacao dados = copiar(npc).put("zona", zonaId).build();
			itens.add(new ModeloItemZona(ModeloItemZona.Tipo.NPC, "npc:" + id, "NPC " + embarcacao, subtitulo.toString(), zonaId,
					false, true, corNpc(categoria, nacao), dados));
		}
	}

	private static void coletarMercador(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa, String zonaId,
			List<ModeloItemZona> itens) {
		for (ValorApresentacao valor : array(visaoPublica, mesa, "mercadoresPorZona").values()) {
			if (!(valor instanceof ObjetoApresentacao mercador)) {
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
			ObjetoApresentacao dados = copiar(mercador).put("zona", zonaId).build();
			itens.add(new ModeloItemZona(ModeloItemZona.Tipo.MERCADOR, "mercador:" + zonaId, "Ficha de mercador", subtitulo, zonaId,
					oculto, true, 2, dados));
		}
	}

	private static void coletarPorto(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa, String zonaId, Catalogo catalogo,
			List<ModeloItemZona> itens) {
		for (ValorApresentacao valor : array(visaoPublica, mesa, "portos").values()) {
			if (!(valor instanceof ObjetoApresentacao porto)) {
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

	private static void coletarDemanda(String zonaId, String portoId, String portoNome, ObjetoApresentacao porto,
			List<ModeloItemZona> itens) {
		ObjetoApresentacao demanda = porto.getObject("demanda").orElse(ObjetoApresentacao.empty());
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
		ObjetoApresentacao dados = ObjetoApresentacao.builder()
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
		itens.add(new ModeloItemZona(ModeloItemZona.Tipo.DEMANDA, "demanda:" + portoId, titulo, portoNome, zonaId, oculta, false, 2, dados));
	}

	private static void coletarModificacao(String zonaId, String portoId, String portoNome, ObjetoApresentacao porto,
			Catalogo catalogo, List<ModeloItemZona> itens) {
		ObjetoApresentacao modificacao = porto.getObject("modificacao").orElse(ObjetoApresentacao.empty());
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
		ObjetoApresentacao.Builder dadosBuilder = copiar(modificacao)
				.put("portoId", portoId)
				.put("portoNome", portoNome)
				.put("zona", zonaId)
				.put("revelada", revelada)
				.put("oculta", oculta);
		if (tipoModificacao != null) {
			dadosBuilder.put("modificacao", tipoModificacao.name());
		}
		ObjetoApresentacao dados = dadosBuilder.build();
		itens.add(new ModeloItemZona(ModeloItemZona.Tipo.MODIFICACAO, "modificacao:" + portoId, titulo,
				"Carta de modificação · " + portoNome, zonaId, oculta, true, 2, dados));
	}

	static TipoModificacao tipoModificacao(ObjetoApresentacao dados, Catalogo catalogo) {
		return ModeloItemZona.tipoModificacao(dados, catalogo);
	}

	private static void coletarMissoes(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa, String zonaId, Catalogo catalogo,
			List<ModeloItemZona> itens) {
		for (ValorApresentacao valor : array(visaoPublica, mesa, "missoesReveladas").values()) {
			if (!(valor instanceof ObjetoApresentacao missao)) {
				continue;
			}
			String id = missao.getString("id").orElse("");
			ObjetoApresentacao detalhes = missao.getObject("detalhes").orElse(ObjetoApresentacao.empty());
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
			ObjetoApresentacao dados = copiar(missao)
					.put("zona", zonaId)
					.put("nome", nome)
					.put("local", local)
					.build();
			itens.add(new ModeloItemZona(ModeloItemZona.Tipo.MISSAO, "missao:" + (id.isBlank() ? zonaId : id), nome, subtitulo, zonaId,
					false, true, 2, dados));
		}
	}

	private static String nomeLocal(String local, ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa, Catalogo catalogo) {
		for (ValorApresentacao valor : array(visaoPublica, mesa, "portos").values()) {
			if (valor instanceof ObjetoApresentacao porto && local.equalsIgnoreCase(porto.getString("id").orElse(""))) {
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

	private static void coletarEvento(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa, String zonaId, Catalogo catalogo,
			List<ModeloItemZona> itens) {
		ObjetoApresentacao evento = visaoPublica.getObject("eventoAtual")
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
		ObjetoApresentacao.Builder dados = copiar(evento).put("zona", zonaId);
		if (dadosCarta != null) {
			dados.put("nome", dadosCarta.titulo());
		}
		if (!local.isBlank()) {
			dados.put("local", local);
		}
		String nomeLocal = local.isBlank() ? "" : nomeLocal(local, visaoPublica, mesa, catalogo);
		itens.add(new ModeloItemZona(ModeloItemZona.Tipo.EVENTO, "evento:" + (eventoId.isBlank() ? zonaId : eventoId), titulo,
				"Carta de evento" + (nomeLocal.isBlank() ? "" : " · " + nomeLocal), zonaId, false, true, 2,
				dados.build()));
	}

	private static boolean localPertenceAZona(String local, String zonaId, ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa,
			Catalogo catalogo) {
		if (local.equalsIgnoreCase(zonaId)) {
			return true;
		}
		for (ValorApresentacao valor : array(visaoPublica, mesa, "portos").values()) {
			if (valor instanceof ObjetoApresentacao porto && local.equalsIgnoreCase(porto.getString("id").orElse(""))) {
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

	private static ListaApresentacao array(ObjetoApresentacao principal, ObjetoApresentacao mesa, String chave) {
		Optional<ListaApresentacao> direto = principal.getArray(chave);
		if (direto.isPresent()) {
			return direto.get();
		}
		return mesa.getArray(chave).orElse(ListaApresentacao.empty());
	}

	/**
	 * Monta uma cópia do estado do navio ({@code dados.danos}) sem mutar o
	 * objeto original. Para o próprio jogador, substitui {@code armasEspeciais}
	 * pela lista da visão privada ({@code recursos.armasEspeciais}); para os
	 * demais, remove qualquer {@code armasEspeciais} legado do objeto público,
	 * pois armas são privadas e nunca devem vazar para terceiros. As demais
	 * propriedades públicas ({@code modificacoes} etc.) são preservadas.
	 */
	private static ObjetoApresentacao estadoNavioComArmas(ObjetoApresentacao navio, String jogador,
			ObjetoApresentacao visaoPrivada, String meuJogadorId) {
		ObjetoApresentacao estado = navio.getObject("danos").orElse(ObjetoApresentacao.empty());
		boolean proprio = meuJogadorId != null && !meuJogadorId.isBlank() && meuJogadorId.equals(jogador);
		if (!proprio && estado.isEmpty()) {
			return null;
		}
		ObjetoApresentacao.Builder copia = ObjetoApresentacao.builder();
		for (String chave : estado.keys()) {
			if (!"armasEspeciais".equals(chave)) {
				copia.put(chave, estado.get(chave));
			}
		}
		if (proprio) {
			ListaApresentacao armas = visaoPrivada == null ? ListaApresentacao.empty()
					: visaoPrivada.getObject("recursos")
							.flatMap(recursos -> recursos.getArray("armasEspeciais"))
							.orElse(ListaApresentacao.empty());
			copia.put("armasEspeciais", armas);
		}
		return copia.build();
	}

	private static ObjetoApresentacao.Builder copiar(ObjetoApresentacao origem) {
		ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder();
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
