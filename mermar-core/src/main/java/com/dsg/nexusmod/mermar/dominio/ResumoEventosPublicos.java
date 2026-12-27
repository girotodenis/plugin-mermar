package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Traduz eventos públicos em texto seguro para o resumo de início de turno
 * (RN02): nunca expõe ids/nomes de cartas de rumor, mão ou detalhes privados.
 * Usado pelo servidor ao montar {@code resumoTurno}.
 */
public final class ResumoEventosPublicos {

	public static final String TIPO_EVENTO_ATIVO = "EVENTO_ATIVO";
	public static final String TIPO_DEMANDA = "DEMANDA";
	public static final String TIPO_NPC = "NPC";
	public static final String TIPO_MISSAO = "MISSAO";
	public static final String TIPO_EVENTO = "EVENTO";

	private static final Pattern ID_PORTO = Pattern.compile("\\b[Pp]\\d+\\b");
	private static final Pattern ID_ZONA = Pattern.compile("\\b[Zz]\\d+\\b");
	private static final Pattern ID_NPC = Pattern.compile("\\b[Nn]\\d+\\b");
	private static final Pattern ID_CARTA = Pattern.compile(
			"(?i)\\b(?:CARTA|FICHA|MOD|ARMA|NAVIO|CARGA|GLORIA|MISSAO|RUMOR)-[A-Z0-9-]+\\b");
	private static final Pattern ESPACOS = Pattern.compile("\\s+");
	private static final Pattern ESPACO_ANTES_PONTUACAO = Pattern.compile("\\s+([,.;:!?])");

	private ResumoEventosPublicos() {
	}

	/**
	 * Resolve ids públicos para nomes exibíveis, sem expor identificadores. Os
	 * métodos padrão devolvem o próprio id (ou vazio para cartas), permitindo
	 * projeções mínimas sem nomes.
	 */
	public interface Nomes {

		/** Implementação de identidade: devolve o próprio id para porto e zona. */
		Nomes IDENTIDADE = new Nomes() {
			@Override
			public String porto(String id) {
				return id == null ? "" : id;
			}

			@Override
			public String zona(String id) {
				return id == null ? "" : id;
			}
		};

		/** Nome exibível do porto pelo id. */
		String porto(String id);

		/** Nome exibível da zona pelo id. */
		String zona(String id);

		/** Nome exibível do NPC pelo id (padrão: o próprio id). */
		default String npc(String id) {
			return id == null ? "" : id;
		}

		/** Nome exibível do jogador pelo id (padrão: o próprio id). */
		default String jogador(String id) {
			return id == null ? "" : id;
		}

		/** Nome exibível de carta pelo id (padrão: vazio, nunca revelando o id). */
		default String carta(String id) {
			return "";
		}

		/** Mapa de ids de jogadores para nomes, aplicado na humanização de textos. */
		default Map<String, String> nomesJogadores() {
			return Map.of();
		}
	}

	/** Item genérico da mesa pública (tipo + texto humano). */
	public record ItemMesa(String tipo, String texto) {

		/** Serializa o item da mesa como {@code {"tipo","texto"}}. */
		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("tipo", tipo)
					.put("texto", texto)
					.build();
		}
	}

	/**
	 * Monta os itens públicos da mesa no início do turno: o evento ativo (se
	 * houver) e os eventos de mesa dos demais jogadores, sempre humanizados.
	 *
	 * @param eventos eventos acumulados da rodada
	 * @param eventoAtivoId id do evento ativo (vazio/ausente omite o item)
	 * @param eventoAtivoNome nome, texto e detalhe do evento ativo são humanizados
	 * @param detalheResolvido complemento textual do evento ativo
	 * @param nomes resolvedor de nomes exibíveis
	 * @return lista JSON dos itens da mesa
	 */
	public static ListaJson montarMesa(List<Partida.Evento> eventos, String eventoAtivoId,
			String eventoAtivoNome, String eventoAtivoTexto, String detalheResolvido, Nomes nomes) {
		List<ValorJson> itens = new ArrayList<>();
		if (eventoAtivoId != null && !eventoAtivoId.isBlank()) {
			String nome = humanizar(eventoAtivoNome, nomes);
			String textoEvento = humanizar(eventoAtivoTexto, nomes);
			String detalhe = humanizar(detalheResolvido, nomes);
			StringBuilder texto = new StringBuilder();
			if (!nome.isBlank() && !textoEvento.startsWith(nome)) {
				texto.append(nome);
				if (!textoEvento.isBlank()) {
					texto.append(": ");
				}
			}
			texto.append(textoEvento);
			if (!detalhe.isBlank()) {
				if (texto.length() > 0) {
					texto.append(" — ");
				}
				texto.append(detalhe);
			}
			if (texto.length() == 0) {
				texto.append("Evento ativo da rodada");
			}
			itens.add(new ItemMesa(TIPO_EVENTO_ATIVO, texto.toString()).paraJson());
		}
		if (eventos != null) {
			for (Partida.Evento evento : eventos) {
				if (evento == null) {
					continue;
				}
				String tipo = tipoMesa(evento.acao());
				if (tipo == null) {
					continue;
				}
				String texto = textoMesa(evento.acao(), evento.detalhePublico(), nomes);
				if (texto == null || texto.isBlank()) {
					continue;
				}
				itens.add(new ItemMesa(tipo, texto).paraJson());
			}
		}
		return ListaJson.of(itens.toArray(ValorJson[]::new));
	}

	/**
	 * Agrupa as ações públicas dos demais jogadores (exceto as já representadas na
	 * mesa e a escolha inicial de navio) por jogador, com frase allowlisted (RN02).
	 *
	 * @param destinatario jogador que verá o resumo (suas próprias ações são omitidas)
	 * @param nomeCapitao resolvedor de nome do capitão por jogador
	 * @param nacaoCapitao resolvedor de nação do capitão por jogador
	 * @param nomes resolvedor de nomes exibíveis
	 */
	public static ListaJson agruparOutrosJogadores(List<Partida.Evento> eventos, String destinatario,
			Function<String, String> nomeCapitao, Function<String, String> nacaoCapitao, Nomes nomes) {
		Map<String, List<ValorJson>> acoesPorJogador = new LinkedHashMap<>();
		if (eventos != null) {
			for (Partida.Evento evento : eventos) {
				if (evento == null) {
					continue;
				}
				String jogador = evento.jogadorId();
				if (jogador == null || jogador.isBlank() || jogador.equals(destinatario)) {
					continue;
				}
				if (tipoMesa(evento.acao()) != null) {
					continue;
				}
				if (Preparacao.ACAO_ESCOLHER_NAVIO.equals(normalizarCodigo(evento.acao()))) {
					continue;
				}
				String frase = fraseAcaoJogador(evento.acao(), evento.detalhePublico(), nomes);
				ObjetoJson acao = ObjetoJson.builder()
						.put("acao", normalizarCodigo(evento.acao()))
						.put("texto", frase)
						.build();
				acoesPorJogador.computeIfAbsent(jogador, chave -> new ArrayList<>()).add(acao);
			}
		}
		List<ValorJson> grupos = new ArrayList<>();
		for (Map.Entry<String, List<ValorJson>> entrada : acoesPorJogador.entrySet()) {
			String jogador = entrada.getKey();
			String capitao = nomeCapitao == null ? null : nomeCapitao.apply(jogador);
			if (capitao == null || capitao.isBlank()) {
				capitao = jogador;
			}
			String nacao = nacaoCapitao == null ? "" : nacaoCapitao.apply(jogador);
			grupos.add(ObjetoJson.builder()
					.put("jogador", jogador)
					.put("capitao", capitao)
					.put("nacao", nacao == null ? "" : nacao)
					.put("acoes", ListaJson.of(entrada.getValue().toArray(ValorJson[]::new)))
					.build());
		}
		return ListaJson.of(grupos.toArray(ValorJson[]::new));
	}

	/** Classifica a ação em um tipo de item de mesa, ou {@code null} se não for pública de mesa. */
	static String tipoMesa(String acao) {
		String codigo = normalizarCodigo(acao);
		return switch (codigo) {
			case "DEMANDA_TROCADA" -> TIPO_DEMANDA;
			case "MISSAO_REVELADA", "MISSAO" -> TIPO_MISSAO;
			case "NPC_ENTRADA", "NPC_RETORNO", "NPC_MOVIMENTO", "NPC_RASTREIO", "NPC_CONTROLE" -> TIPO_NPC;
			case "EVENTO", "TEMPESTADE", "HABILIDADE_CAPITAO", "GUERRA", "PREMIO", "RECOMPENSA",
					"PERDAO", "MORTE", "SUCESSAO", "APOSENTADORIA", "FIM_DE_JOGO" -> TIPO_EVENTO;
			default -> null;
		};
	}

	/** Texto humano de um item de mesa, com frases padrão para ações sem detalhe. */
	static String textoMesa(String acao, String detalhePublico, Nomes nomes) {
		String codigo = normalizarCodigo(acao);
		String texto = detalhePublico == null ? "" : detalhePublico.trim();
		return switch (codigo) {
			case "DEMANDA_TROCADA" -> texto.isBlank() ? "Demanda trocada em um porto" : humanizar(texto, nomes);
			case "MISSAO_REVELADA" -> texto.isBlank() ? "Nova missão revelada" : humanizar(texto, nomes);
			case "MISSAO" -> fraseMissaoMesa(texto);
			default -> humanizar(texto, nomes);
		};
	}

	/**
	 * Remove marcadores técnicos e substitui ids públicos (NPC, zona, porto,
	 * jogador, carta) pelos nomes correspondentes. Garante que o resumo e as
	 * demais telas não exibam identificadores crus.
	 */
	public static String humanizar(String texto, Nomes nomes) {
		if (texto == null || texto.isBlank()) {
			return "";
		}
		String limpo = limparPlaceholder(texto);
		limpo = limpo.replaceAll("(?i)\\bNPC\\s+[Nn]\\d+\\s+\\(([^)]+)\\)", "$1");
		limpo = substituir(limpo, ID_NPC,
				achado -> nomeOu(achado,
						nomes == null ? null : nomes.npc(achado.toUpperCase(Locale.ROOT))));
		limpo = substituir(limpo, ID_ZONA,
				achado -> nomeOu(achado,
						nomes == null ? null : nomes.zona(achado.toUpperCase(Locale.ROOT))));
		limpo = substituir(limpo, ID_PORTO,
				achado -> nomeOu(achado,
						nomes == null ? null : nomes.porto(achado.toUpperCase(Locale.ROOT))));
		limpo = substituir(limpo, ID_CARTA, achado -> {
			// Sigilo: ids de rumor nunca aparecem no resumo público.
			if (achado.toUpperCase(Locale.ROOT).contains("RUMOR")) {
				return "";
			}
			return nomes == null ? "" : nomes.carta(achado);
		});
		if (nomes != null) {
			for (Map.Entry<String, String> entrada : nomes.nomesJogadores().entrySet()) {
				if (entrada.getKey() == null || entrada.getKey().isBlank()) {
					continue;
				}
				String nome = entrada.getValue();
				if (nome == null || nome.isBlank()) {
					continue;
				}
				limpo = limpo.replaceAll("(?<![A-Za-z0-9])" + Pattern.quote(entrada.getKey())
						+ "(?![A-Za-z0-9])", Matcher.quoteReplacement(nome));
			}
		}
		limpo = ESPACOS.matcher(limpo).replaceAll(" ");
		limpo = ESPACO_ANTES_PONTUACAO.matcher(limpo).replaceAll("$1");
		return limpo.trim();
	}

	private static String limparPlaceholder(String texto) {
		String limpo = texto == null ? "" : texto.trim();
		if (limpo.startsWith("[placeholder]")) {
			limpo = limpo.substring("[placeholder]".length()).trim();
		}
		return limpo;
	}

	private static String nomeOu(String id, String nome) {
		return nome == null || nome.isBlank() ? id : nome;
	}

	private static String substituir(String texto, Pattern padrao, Function<String, String> resolvedor) {
		Matcher matcher = padrao.matcher(texto);
		StringBuilder resultado = new StringBuilder();
		while (matcher.find()) {
			String achado = matcher.group();
			String substituto = resolvedor.apply(achado);
			if (substituto == null) {
				substituto = "";
			}
			matcher.appendReplacement(resultado, Matcher.quoteReplacement(substituto));
		}
		matcher.appendTail(resultado);
		return resultado.toString();
	}

	/** Rótulo legível para o código de uma ação pública (sem expor o código). */
	public static String rotuloAcao(String acao) {
		String codigo = normalizarCodigo(acao);
		return switch (codigo) {
			case "MOVER" -> "Mover";
			case "ACAO_PORTO" -> "Ação de porto";
			case "RASTREAR" -> "Rastrear";
			case "PASSAR" -> "Passar a vez";
			case "USAR_CARTA_GLORIA" -> "Usar carta de glória";
			case "APOSENTAR" -> "Aposentar";
			case "DECLARAR_VITORIA" -> "Declarar vitória";
			case "APLICAR_SAQUE", "SAQUE" -> "Saque";
			case "ENTERRAR_OURO" -> "Enterrar ouro";
			case "ATACAR_MERCANTE" -> "Ataque mercante";
			case "MERCANTE" -> "Mercador";
			case "MORTE" -> "Capitão morto";
			case "SUCESSAO" -> "Sucessão";
			case "APOSENTADORIA" -> "Aposentadoria";
			case "GUERRA" -> "Guerra";
			case "PREMIO" -> "Prêmio";
			case "RECOMPENSA" -> "Recompensa";
			case "PERDAO" -> "Perdão";
			case "MALANDRAGEM" -> "Malandragem";
			case "ATIVIDADE_NAVAL" -> "Atividade naval";
			case "ESPECIALISTA" -> "Especialista";
			case "TEMPESTADE" -> "Tempestade";
			case "EVENTO" -> "Evento";
			case "HABILIDADE_CAPITAO" -> "Habilidade do capitão";
			case "DEMANDA_TROCADA" -> "Troca de demanda";
			case "MISSAO", "MISSAO_REVELADA" -> "Missão";
			case "NPC_ENTRADA", "NPC_RETORNO", "NPC_MOVIMENTO", "NPC_RASTREIO", "NPC_CONTROLE" -> "NPC";
			case "ESCOLHER_NAVIO" -> "Escolha de embarcação";
			case "VENDA" -> "Venda";
			case "COMPRA" -> "Compra";
			case "CONFIRMAR_RESUMO" -> "Confirmação do resumo";
			case "CONFIRMAR_FEEDBACK" -> "Confirmação de evento";
			case "" -> "Ação";
			default -> "Ação pública";
		};
	}

	/** Allowlist de frases públicas para ações de jogadores (RN02). */
	static String fraseAcaoJogador(String acao, String detalhePublico, Nomes nomes) {
		String codigo = normalizarCodigo(acao);
		String detalhe = detalhePublico == null ? "" : detalhePublico.trim();
		return switch (codigo) {
			case "MOVER" -> fraseMovimento(detalhe, nomes);
			case "ACAO_PORTO" -> frasePorto(detalhe, nomes);
			case "RASTREAR" -> fraseRastrear(detalhe, nomes);
			case "ATACAR_MERCANTE", "MERCANTE" -> "Atacou um mercador";
			case "SAQUE", "APLICAR_SAQUE" -> "Aplicou um saque";
			case "PASSAR" -> "Passou a vez";
			case "USAR_CARTA_GLORIA" -> "Usou uma carta de glória";
			case "APOSENTAR" -> "Aposentou o capitão";
			case "DECLARAR_VITORIA" -> "Declarou vitória";
			case "ENTERRAR_OURO" -> "Enterrou ouro em um porto";
			case "ESPECIALISTA" -> "Contratou um especialista";
			case "MALANDRAGEM" -> "Realizou uma malandragem";
			case "ATIVIDADE_NAVAL" -> "Realizou atividade naval";
			default -> "Realizou uma ação pública";
		};
	}

	private static String fraseMissaoMesa(String detalhe) {
		String minusculo = detalhe.toLowerCase(Locale.ROOT);
		if (minusculo.contains("conclu")) {
			return "Uma missão foi concluída";
		}
		if (minusculo.contains("fracass") || minusculo.contains("falh")) {
			return "Uma missão fracassou";
		}
		if (minusculo.contains("reivindic")) {
			return "Uma missão foi reivindicada";
		}
		return "Movimento de missão na mesa";
	}

	private static String fraseMovimento(String detalhe, Nomes nomes) {
		String portoId = idPorto(detalhe);
		if (!portoId.isBlank()) {
			return "Aportou em " + nomePorto(portoId, nomes);
		}
		String zonaId = idZona(detalhe);
		if (!zonaId.isBlank()) {
			return "Navegou para " + nomeZona(zonaId, nomes);
		}
		return "Navegou";
	}

	private static String fraseRastrear(String detalhe, Nomes nomes) {
		String zonaId = idZona(detalhe);
		if (zonaId.isBlank()) {
			return "Rastreou";
		}
		return "Rastreou na zona " + nomeZona(zonaId, nomes);
	}

	private static String frasePorto(String detalhe, Nomes nomes) {
		if (detalhe == null || detalhe.isBlank()) {
			return "Realizou uma ação de porto";
		}
		String texto = detalhe.trim();
		if (texto.startsWith("Vendeu ")) {
			int quantidade = quantidadeCargas(texto, "Vendeu ");
			String porto = nomePortoDetalhe(texto, nomes);
			return "Vendeu " + Math.max(1, quantidade) + " carga(s)"
					+ (porto.isBlank() ? "" : " em " + porto);
		}
		if (texto.startsWith("Comprou ")) {
			if (texto.contains(" carga(s)")) {
				int quantidade = quantidadeCargas(texto, "Comprou ");
				String porto = nomePortoDetalhe(texto, nomes);
				return "Comprou " + Math.max(1, quantidade) + " carga(s)"
						+ (porto.isBlank() ? "" : " em " + porto);
			}
			String porto = nomePortoDetalhe(texto, nomes);
			return "Comprou uma embarcação" + (porto.isBlank() ? "" : " em " + porto);
		}
		if (texto.startsWith("Consulta de compra") || texto.startsWith("Oferta de compra")) {
			String porto = nomePortoDetalhe(texto, nomes);
			return "Consultou ofertas" + (porto.isBlank() ? "" : " em " + porto);
		}
		if (texto.startsWith("Reparou ") || texto.startsWith("Comprou a modificação")
				|| texto.startsWith("Reativou a modificação") || texto.startsWith("Comprou a arma especial")
				|| texto.startsWith("Vendeu a arma especial")) {
			String porto = nomePortoDetalhe(texto, nomes);
			return "Visitou o estaleiro" + (porto.isBlank() ? "" : " em " + porto);
		}
		if (texto.startsWith("Recrutar ") || texto.startsWith("Teste de recrutamento")
				|| texto.startsWith("Recrutamento")) {
			String porto = nomePortoDetalhe(texto, nomes);
			return "Recrutou tripulação" + (porto.isBlank() ? "" : " em " + porto);
		}
		if (texto.startsWith("Atividade de porto: rumor")) {
			return "Obteve 1 rumor";
		}
		if (texto.startsWith("Rumor ")) {
			return "Resolveu um rumor";
		}
		if (texto.startsWith("Missão ") || texto.startsWith("Tentativa de reivindicar a missão")) {
			return "Cuidou de uma missão";
		}
		if (texto.startsWith("Especialista ")) {
			return "Contratou um especialista";
		}
		if (texto.startsWith("Falha no teste de Liderança")) {
			return "Tentou contratar um especialista";
		}
		if (texto.startsWith("Ação de porto")) {
			String porto = nomePortoDetalhe(texto, nomes);
			return "Realizou uma ação de porto" + (porto.isBlank() ? "" : " em " + porto);
		}
		if (texto.startsWith("Enterrou ouro")) {
			return "Enterrou ouro em um porto";
		}
		return "Realizou uma ação de porto";
	}

	private static int quantidadeCargas(String texto, String prefixo) {
		String resto = texto.substring(Math.min(prefixo.length(), texto.length())).trim();
		int fim = 0;
		while (fim < resto.length() && Character.isDigit(resto.charAt(fim))) {
			fim++;
		}
		if (fim == 0) {
			return 1;
		}
		try {
			return Integer.parseInt(resto.substring(0, fim));
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static String nomePortoDetalhe(String texto, Nomes nomes) {
		String portoId = idPorto(texto);
		if (portoId.isBlank()) {
			return "";
		}
		return nomePorto(portoId, nomes);
	}

	private static String nomePorto(String portoId, Nomes nomes) {
		String nome = nomes == null ? null : nomes.porto(portoId);
		return nome == null || nome.isBlank() ? portoId : nome;
	}

	private static String nomeZona(String zonaId, Nomes nomes) {
		String nome = nomes == null ? null : nomes.zona(zonaId);
		return nome == null || nome.isBlank() ? zonaId : nome;
	}

	private static String idPorto(String texto) {
		return primeiroId(ID_PORTO, texto);
	}

	private static String idZona(String texto) {
		return primeiroId(ID_ZONA, texto);
	}

	private static String primeiroId(Pattern padrao, String texto) {
		if (texto == null || texto.isBlank()) {
			return "";
		}
		Matcher matcher = padrao.matcher(texto);
		return matcher.find() ? matcher.group().toUpperCase(Locale.ROOT) : "";
	}

	private static String normalizarCodigo(String acao) {
		return acao == null ? "" : acao.trim().toUpperCase(Locale.ROOT);
	}
}
