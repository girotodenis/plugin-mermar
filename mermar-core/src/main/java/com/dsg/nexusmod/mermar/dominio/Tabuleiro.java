package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Tabuleiro canônico do servidor. Enquanto o mapa oficial não é
 * disponibilizado (regras, seção 19), usa uma malha placeholder explicitamente
 * marcada: 17 zonas em anel, 16 portos provisórios, fichas viradas para baixo e
 * trilhas indicadas como pendentes. A topologia fica isolada em
 * {@link #criarTopologiaPlaceholder()} para ser substituída pelo catálogo
 * conferido sem alterar as visões.
 */
public final class Tabuleiro {

	public static final int QUANTIDADE_ZONAS = 17;
	public static final int QUANTIDADE_PORTOS = 16;
	public static final int META_GLORIA_PADRAO = 10;
	public static final String AVISO_MAPA_PLACEHOLDER = "MAPA PLACEHOLDER — topologia provisória; "
			+ "adjacências, nomes, portos e nacionalidades oficiais pendentes (regras, seção 19)";

	private static final List<String> ZONAS_PADRAO = List.of(
			"Z01", "Z02", "Z03", "Z04", "Z05", "Z06", "Z07", "Z08", "Z09",
			"Z10", "Z11", "Z12", "Z13", "Z14", "Z15", "Z16", "Z17");
	private static final Map<String, List<String>> TOPOLOGIA_PLACEHOLDER = criarTopologiaPlaceholder();

	/** Ficha revelada na trilha com a nacionalidade conhecida no encontro. */
	private record MercadorTrilha(Ficha ficha, Nacao nacionalidadeRevelada) {

		MercadorTrilha {
			Objects.requireNonNull(ficha, "ficha da trilha é obrigatória");
			nacionalidadeRevelada = nacionalidadeRevelada == null ? Nacao.DESCONHECIDA : nacionalidadeRevelada;
		}
	}

	private final List<ZonaMaritima> zonas;
	private final Map<String, ZonaMaritima> zonaPorId;
	private final Map<String, Map<Direcao, String>> direcoesPorZona = new LinkedHashMap<>();
	private final Map<String, Map<DirecaoMapa, String>> direcoesMapaPorZona = new LinkedHashMap<>();
	private final Map<String, Porto> portoPorId;
	private final Map<String, Porto> portoPorZona;
	private final Map<String, Ficha> mercadorPorZona;
	private final Map<String, Nacao> mercadoresReveladosPorZona = new LinkedHashMap<>();
	private final Map<String, Nacao> nacaoPorZona = new LinkedHashMap<>();
	private final List<MercadorTrilha> mercadoresNaTrilha = new ArrayList<>();
	private final Aleatoriedade aleatoriedade;
	private List<Carta> missoesReveladas;
	private final Map<String, Integer> gloriaPorJogador;
	private final Map<String, Map<Nacao, Integer>> recompensasPorJogador;
	private final Map<String, Integer> reservas;
	private final boolean placeholder;
	private final Catalogo catalogo;
	private final MapaCatalogo mapaCatalogo;
	private final List<Ficha> fichasRecompensa;
	private final boolean trilhaRecompensasPlaceholder;
	private final Set<String> demandasReveladas = new LinkedHashSet<>();
	private final Set<String> modificacoesReveladas = new LinkedHashSet<>();

	public Tabuleiro(Preparacao preparacao) {
		Objects.requireNonNull(preparacao, "preparação é obrigatória");
		List<String> zonasInformadas = preparacao.zonas();
		if (zonasInformadas.size() != QUANTIDADE_ZONAS) {
			throw new IllegalArgumentException("Tabuleiro exige " + QUANTIDADE_ZONAS + " zonas, recebido "
					+ zonasInformadas.size());
		}
		MapaCatalogo catalogoMapa = Objects.requireNonNull(preparacao.catalogo().mapa(), "mapa é obrigatório");
		boolean mapaOficial = catalogoMapa.conferido();
		if (mapaOficial && !catalogoMapa.porId().keySet().equals(new LinkedHashSet<>(zonasInformadas))) {
			throw new IllegalStateException("Zonas da preparação divergem do mapa oficial: " + zonasInformadas);
		}
		Map<String, List<String>> topologia = mapaOficial ? criarTopologiaOficial(catalogoMapa)
				: topologiaPara(zonasInformadas);
		Map<String, String> zonaPorPorto = new LinkedHashMap<>();
		for (String porto : preparacao.portos()) {
			zonaPorPorto.put(porto, preparacao.zonaDoPorto(porto));
		}

		List<ZonaMaritima> zonasConstruidas = new ArrayList<>(zonasInformadas.size());
		Map<String, ZonaMaritima> mapaZonas = new LinkedHashMap<>();
		for (String zonaId : zonasInformadas) {
			List<String> adjacentes = topologia.get(zonaId);
			if (adjacentes == null) {
				throw new IllegalStateException((mapaOficial ? "Mapa oficial" : "Topologia placeholder")
						+ " sem adjacências para " + zonaId);
			}
			ZonaMaritima zona;
			if (mapaOficial) {
				ZonaMapa zonaMapa = catalogoMapa.zona(zonaId)
						.orElseThrow(() -> new IllegalStateException("Mapa oficial sem zona " + zonaId));
				zona = new ZonaMaritima(zonaId, zonaMapa.nome(), adjacentes, zonaMapa.possuiPorto(),
						zonaMapa.placeholder());
			} else {
				zona = new ZonaMaritima(zonaId, "Zona " + zonaId + " (placeholder)", adjacentes,
						zonaPorPorto.containsValue(zonaId), true);
			}
			zonasConstruidas.add(zona);
			mapaZonas.put(zonaId, zona);
		}

		Map<String, Ficha> demandas = preparacao.demandaPorPorto();
		Map<String, Carta> modificacoes = preparacao.modificacaoPorPorto();
		Map<String, Porto> mapaPortos = new LinkedHashMap<>();
		Map<String, Porto> mapaPortosPorZona = new LinkedHashMap<>();
		for (String portoId : preparacao.portos()) {
			String zonaId = zonaPorPorto.get(portoId);
			if (zonaId == null || zonaId.isBlank()) {
				throw new IllegalStateException("Porto sem zona no tabuleiro: " + portoId);
			}
			Carta moduloCarta = modificacoes.get(portoId);
			TipoModificacao tipoModificacao = moduloCarta == null ? null
					: preparacao.catalogo().tipoModificacaoDaCarta(moduloCarta.id()).orElse(null);
			Porto porto;
			if (mapaOficial) {
				ZonaMapa zonaMapa = catalogoMapa.zona(zonaId)
						.orElseThrow(() -> new IllegalStateException("Mapa oficial sem zona " + zonaId));
				if (!zonaMapa.possuiPorto()) {
					throw new IllegalStateException(
							"Porto " + portoId + " associado a zona sem porto no mapa oficial: " + zonaId);
				}
				String nomePorto = zonaMapa.porto().isBlank() ? portoId : zonaMapa.porto();
				porto = new Porto(portoId, nomePorto, zonaId, zonaMapa.nacao(), demandas.get(portoId),
						moduloCarta, zonaMapa.placeholder(), tipoModificacao);
			} else {
				porto = new Porto(portoId, "Porto " + portoId + " (placeholder)", zonaId, Nacao.DESCONHECIDA,
						demandas.get(portoId), moduloCarta, true, tipoModificacao);
			}
			mapaPortos.put(portoId, porto);
			mapaPortosPorZona.put(zonaId, porto);
		}
		if (mapaOficial) {
			for (ZonaMaritima zona : zonasConstruidas) {
				if (zona.possuiPorto() && !mapaPortosPorZona.containsKey(zona.id())) {
					throw new IllegalStateException("Mapa oficial possui zona com porto sem porto no tabuleiro: "
							+ zona.id());
				}
			}
		}

		this.zonas = List.copyOf(zonasConstruidas);
		this.zonaPorId = Collections.unmodifiableMap(mapaZonas);
		this.catalogo = preparacao.catalogo();
		this.mapaCatalogo = catalogoMapa;
		if (mapaOficial) {
			configurarDirecoesOficiais();
		} else {
			configurarDirecoesPlaceholder();
		}
		this.portoPorId = mapaPortos;
		this.portoPorZona = mapaPortosPorZona;
		// Regra do plugin-mermar: os tokens de demanda são sempre públicos.
		this.demandasReveladas.addAll(mapaPortos.keySet());
		this.mercadorPorZona = new LinkedHashMap<>(preparacao.mercadorPorZona());
		this.aleatoriedade = preparacao.aleatoriedade();
		this.missoesReveladas = List.copyOf(preparacao.missoesReveladas());
		// Enquanto o catálogo de mapa estiver em placeholder (CM-01 pendente de
		// conferência visual), a topologia placeholder em anel permanece em uso.
		this.placeholder = !mapaOficial;
		List<Ficha> recompensasFichas = preparacao.catalogo().fichas(TipoFicha.RECOMPENSA);
		this.fichasRecompensa = List.copyOf(recompensasFichas);
		this.trilhaRecompensasPlaceholder = recompensasFichas.isEmpty()
				|| recompensasFichas.stream().anyMatch(ficha -> !FichaRecompensa.dadosMinimos(ficha));

		Map<String, Integer> gloria = new LinkedHashMap<>();
		Map<String, Map<Nacao, Integer>> recompensas = new LinkedHashMap<>();
		for (String jogador : preparacao.jogadores()) {
			gloria.put(jogador, preparacao.gloriaPublica(jogador));
			recompensas.put(jogador, new LinkedHashMap<>());
		}
		this.gloriaPorJogador = gloria;
		this.recompensasPorJogador = recompensas;

		Map<String, Integer> reservasIniciais = new LinkedHashMap<>();
		reservasIniciais.put("demandas", preparacao.fichasRestantes(TipoFicha.DEMANDA));
		reservasIniciais.put("modificacoes", preparacao.cartasRestantes(TipoCarta.MODIFICACAO));
		reservasIniciais.put("mercadores", preparacao.fichasRestantes(TipoFicha.MERCADOR));
		reservasIniciais.put("missoes", preparacao.cartasRestantes(TipoCarta.MISSAO));
		reservasIniciais.put("gloria", preparacao.cartasRestantes(TipoCarta.GLORIA));
		reservasIniciais.put("recompensas", preparacao.fichasRestantes(TipoFicha.RECOMPENSA));
		this.reservas = new LinkedHashMap<>(reservasIniciais);
	}

	private void configurarDirecoesPlaceholder() {
		for (ZonaMaritima zona : zonas) {
			Map<Direcao, String> direcoes = new java.util.EnumMap<>(Direcao.class);
			List<String> adjacentes = zona.adjacentes();
			if (!adjacentes.isEmpty()) {
				direcoes.put(Direcao.LESTE, adjacentes.get(0));
			}
			if (adjacentes.size() > 1) {
				direcoes.put(Direcao.OESTE, adjacentes.get(1));
			}
			if (adjacentes.size() > 2) {
				direcoes.put(Direcao.SUL, adjacentes.get(2));
			}
			if (adjacentes.size() > 3) {
				direcoes.put(Direcao.NORTE, adjacentes.get(3));
			}
			direcoesPorZona.put(zona.id(), direcoes);
		}
	}

	private void configurarDirecoesOficiais() {
		for (ZonaMapa zona : mapaCatalogo.zonas()) {
			Map<DirecaoMapa, String> direcoesMapa = new java.util.EnumMap<>(DirecaoMapa.class);
			Map<Direcao, String> direcoes = new java.util.EnumMap<>(Direcao.class);
			for (AdjacenciaMapa adjacencia : zona.adjacencias()) {
				direcoesMapa.put(adjacencia.direcao(), adjacencia.zonaVizinha());
				Direcao cardinal = direcaoCardinal(adjacencia.direcao());
				if (cardinal != null) {
					direcoes.put(cardinal, adjacencia.zonaVizinha());
				}
			}
			// Fronteiras diagonais cobrem as direções cardeais quando não há
			// borda exata naquele sentido, pois as cartas de evento usam N/L/S/O.
			for (AdjacenciaMapa adjacencia : zona.adjacencias()) {
				if (direcaoCardinal(adjacencia.direcao()) != null) {
					continue;
				}
				for (Direcao projecao : direcoesProjetadas(adjacencia.direcao())) {
					direcoes.putIfAbsent(projecao, adjacencia.zonaVizinha());
				}
			}
			direcoesMapaPorZona.put(zona.id(), direcoesMapa);
			direcoesPorZona.put(zona.id(), direcoes);
		}
	}

	private static List<Direcao> direcoesProjetadas(DirecaoMapa direcao) {
		if (direcao == null) {
			return List.of();
		}
		return switch (direcao) {
			case NORDESTE -> List.of(Direcao.NORTE, Direcao.LESTE);
			case SUDESTE -> List.of(Direcao.SUL, Direcao.LESTE);
			case SUDOESTE -> List.of(Direcao.SUL, Direcao.OESTE);
			case NOROESTE -> List.of(Direcao.NORTE, Direcao.OESTE);
			default -> List.of();
		};
	}

	private static Direcao direcaoCardinal(DirecaoMapa direcao) {
		if (direcao == null) {
			return null;
		}
		return switch (direcao) {
			case NORTE -> Direcao.NORTE;
			case LESTE -> Direcao.LESTE;
			case SUL -> Direcao.SUL;
			case OESTE -> Direcao.OESTE;
			default -> null;
		};
	}

	/** Associa uma direção cardeal a uma zona adjacente (topologia em confirmação). */
	public synchronized void definirDirecaoZona(String zonaId, Direcao direcao, String destinoId) {
		ZonaMaritima zona = zona(zonaId);
		if (zona == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Zona desconhecida no tabuleiro: " + zonaId);
		}
		if (direcao == null) {
			throw new IllegalArgumentException("Direção é obrigatória");
		}
		if (destinoId == null || !zona.adjacenteA(destinoId)) {
			throw new RegraJogoException(RegraJogoException.MOVIMENTO_INVALIDO,
					"Destino não é adjacente à zona " + zonaId + ": " + destinoId);
		}
		direcoesPorZona.computeIfAbsent(zona.id(), chave -> new java.util.EnumMap<>(Direcao.class))
				.put(direcao, destinoId);
	}

	/** Zona adjacente na direção solicitada, ou nulo quando indisponível. */
	public synchronized String destinoNaDirecao(String zonaId, Direcao direcao) {
		Map<Direcao, String> direcoes = zonaId == null ? null : direcoesPorZona.get(zonaId);
		return direcoes == null || direcao == null ? null : direcoes.get(direcao);
	}

	/** Zona adjacente na borda/direção do mapa (inclui diagonais), ou nulo quando indisponível. */
	public synchronized String destinoNaDirecaoMapa(String zonaId, DirecaoMapa direcao) {
		Map<DirecaoMapa, String> direcoes = zonaId == null ? null : direcoesMapaPorZona.get(zonaId);
		return direcoes == null || direcao == null ? null : direcoes.get(direcao);
	}

	/** Topologia oficial derivada do catálogo do mapa, validando a simetria das bordas. */
	public static Map<String, List<String>> criarTopologiaOficial(MapaCatalogo mapa) {
		Objects.requireNonNull(mapa, "mapa é obrigatório");
		List<String> divergencias = mapa.divergenciasSimetria();
		if (!divergencias.isEmpty()) {
			throw new IllegalStateException("Mapa oficial com adjacências assimétricas: " + divergencias);
		}
		Map<String, List<String>> topologia = new LinkedHashMap<>();
		for (ZonaMapa zona : mapa.zonas()) {
			topologia.put(zona.id(), List.copyOf(zona.zonasVizinhas()));
		}
		return Collections.unmodifiableMap(topologia);
	}

	/** Topologia placeholder simples em anel, isolada para edição/substituição. */
	public static Map<String, List<String>> criarTopologiaPlaceholder() {
		Map<String, List<String>> mapa = new LinkedHashMap<>();
		int total = ZONAS_PADRAO.size();
		for (int i = 0; i < total; i++) {
			String id = ZONAS_PADRAO.get(i);
			String proxima = ZONAS_PADRAO.get((i + 1) % total);
			String anterior = ZONAS_PADRAO.get((i - 1 + total) % total);
			mapa.put(id, List.of(proxima, anterior));
		}
		return Collections.unmodifiableMap(mapa);
	}

	private static Map<String, List<String>> topologiaPara(List<String> zonas) {
		if (zonas.equals(ZONAS_PADRAO)) {
			return TOPOLOGIA_PLACEHOLDER;
		}
		Map<String, List<String>> mapa = new LinkedHashMap<>();
		int total = zonas.size();
		for (int i = 0; i < total; i++) {
			mapa.put(zonas.get(i), List.of(zonas.get((i + 1) % total), zonas.get((i - 1 + total) % total)));
		}
		return mapa;
	}

	public synchronized ObjetoJson visaoPublicaJson() {
		List<ValorJson> zonasJson = new ArrayList<>(zonas.size());
		for (ZonaMaritima zona : zonas) {
			ZonaMapa zonaCatalogo = mapaCatalogo.zona(zona.id()).orElse(null);
			ObjetoJson.Builder zonaJson = ObjetoJson.builder()
					.put("id", zona.id())
					.put("nome", zona.nome())
					.putStrings("adjacentes", zona.adjacentes())
					.put("possuiPorto", zona.possuiPorto())
					.put("nacionalidade", nacaoDaZona(zona.id()).name())
					.put("placeholder", zona.placeholder());
			if (zonaCatalogo != null) {
				if (zonaCatalogo.possuiLayout()) {
					zonaJson.put("x", BigDecimal.valueOf(zonaCatalogo.posicaoX()))
							.put("y", BigDecimal.valueOf(zonaCatalogo.posicaoY()));
				}
				if (zonaCatalogo.possuiLayoutPorto()) {
					zonaJson.put("portoX", BigDecimal.valueOf(zonaCatalogo.portoX()))
							.put("portoY", BigDecimal.valueOf(zonaCatalogo.portoY()));
				}
				zonaJson.put("transparencia", BigDecimal.valueOf(zonaCatalogo.transparencia()))
						.put("efeitoLocal", zonaCatalogo.efeitoLocal())
						.put("efeitoConfirmado", zonaCatalogo.efeitoConfirmado());
			}
			zonasJson.add(zonaJson.build());
		}

		List<ValorJson> portosJson = new ArrayList<>(portoPorId.size());
		for (Porto porto : portoPorId.values()) {
			boolean demandaRevelada = demandasReveladas.contains(porto.id());
			boolean modificacaoRevelada = modificacoesReveladas.contains(porto.id());
			ObjetoJson.Builder portoJson = ObjetoJson.builder()
					.put("id", porto.id())
					.put("nome", porto.nome())
					.put("zona", porto.zonaId())
					.put("nacionalidade", porto.nacao().name())
					.put("nacao", porto.nacao().name())
					.put("placeholder", porto.placeholder())
					.put("demanda", fichaOcultaOuRevelada(porto.demanda(), demandaRevelada,
							mercadoriaDaDemanda(porto.demanda())))
					.put("modificacao", modificacaoOcultaOuRevelada(porto, modificacaoRevelada));
			portosJson.add(portoJson.build());
		}

		List<ValorJson> mercadoresJson = new ArrayList<>(zonas.size());
		for (ZonaMaritima zona : zonas) {
			Ficha ficha = mercadorPorZona.get(zona.id());
			boolean mercadorPlaceholder = ficha == null || ficha.placeholder() || !ficha.nacionalidadeConhecida();
			Nacao nacionalidadeRevelada = mercadoresReveladosPorZona.get(zona.id());
			boolean revelado = ficha != null && nacionalidadeRevelada != null;
			ObjetoJson.Builder mercadorJson = ObjetoJson.builder()
					.put("zona", zona.id())
					.put("presente", ficha != null)
					.put("viradaParaBaixo", !revelado)
					.put("revelada", revelado)
					.put("placeholder", mercadorPlaceholder)
					.put("provisoriaAplicavel",
							FichaMercador.efeitoProvisorioAplicavel(ficha, nacaoDaZona(zona.id())));
			if (revelado) {
				mercadorJson.put("id", ficha.id())
						.put("nacionalidade", nacionalidadeRevelada.name());
			}
			mercadoresJson.add(mercadorJson.build());
		}
		List<ValorJson> mercadoresNaTrilhaJson = new ArrayList<>(mercadoresNaTrilha.size());
		for (MercadorTrilha entrada : mercadoresNaTrilha) {
			Ficha ficha = entrada.ficha();
			mercadoresNaTrilhaJson.add(ObjetoJson.builder()
					.put("id", ficha.id())
					.put("nacionalidade", entrada.nacionalidadeRevelada().name())
					.put("placeholder", ficha.placeholder())
					.build());
		}

		List<ValorJson> missoesJson = new ArrayList<>(missoesReveladas.size());
		for (Carta missao : missoesReveladas) {
			missoesJson.add(cartaJson(missao));
		}

		ObjetoJson.Builder gloriaValores = ObjetoJson.builder();
		ObjetoJson.Builder recompensasPorJogadorJson = ObjetoJson.builder();
		for (String jogador : gloriaPorJogador.keySet()) {
			gloriaValores.put(jogador, BigDecimal.valueOf(gloriaPorJogador.get(jogador)));
			List<String> linhasRecompensa = new ArrayList<>();
			for (Map.Entry<Nacao, Integer> entrada : recompensasPorJogador
					.getOrDefault(jogador, Map.of()).entrySet()) {
				if (entrada.getValue() != null && entrada.getValue() > 0) {
					linhasRecompensa.add(entrada.getKey().name() + "=" + entrada.getValue());
				}
			}
			recompensasPorJogadorJson.putStrings(jogador, linhasRecompensa);
		}

		ObjetoJson.Builder reservasJson = ObjetoJson.builder();
		for (Map.Entry<String, Integer> entrada : reservas.entrySet()) {
			reservasJson.put(entrada.getKey(), BigDecimal.valueOf(entrada.getValue()));
		}

		ListaJson mercadoresArray = ListaJson.of(mercadoresJson.toArray(ValorJson[]::new));
		return ObjetoJson.builder()
				.put("mapaPlaceholder", placeholder)
				.put("placeholder", placeholder)
				.put("avisoMapa", avisoMapa())
				.put("zonas", ListaJson.of(zonasJson.toArray(ValorJson[]::new)))
				.put("portos", ListaJson.of(portosJson.toArray(ValorJson[]::new)))
				.put("gloriaPublica", gloriaValores.build())
				.put("trilhaGloria", ObjetoJson.builder()
						.put("meta", BigDecimal.valueOf(META_GLORIA_PADRAO))
						.put("valores", gloriaValores.build())
						.put("placeholder", false)
						.build())
				.put("trilhaRecompensas", trilhaRecompensasJson(recompensasPorJogadorJson.build()))
				.put("trilhaMercadores", mercadoresArray)
				.put("mercadoresPorZona", mercadoresArray)
				.put("fichasNaTrilhaMercadores", BigDecimal.valueOf(mercadoresNaTrilha.size()))
				.put("mercadoresNaTrilha", ListaJson.of(mercadoresNaTrilhaJson.toArray(ValorJson[]::new)))
				.put("missoesReveladas", ListaJson.of(missoesJson.toArray(ValorJson[]::new)))
				.put("reservas", reservasJson.build())
				.build();
	}

	private ObjetoJson trilhaRecompensasJson(ObjetoJson porJogador) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("placeholder", trilhaRecompensasPlaceholder)
				.put("implementado", true)
				.put("maximoPorNacao", BigDecimal.valueOf(5))
				.put("fichasOficiais", BigDecimal.valueOf(reservas.getOrDefault("recompensas", 0)))
				.put("porJogador", porJogador);
		if (trilhaRecompensasPlaceholder) {
			builder.put("aviso", "Mecânica de recompensa implementada; fichas oficiais de valores/posições "
					+ "pendentes de confirmação (seção 19)");
			builder.put("motivoPlaceholder", motivoRecompensasPendentes());
			return builder.build();
		}
		List<ValorJson> fichasJson = new ArrayList<>(fichasRecompensa.size());
		for (Ficha ficha : fichasRecompensa) {
			ObjetoJson.Builder fichaJson = ObjetoJson.builder()
					.put("id", ficha.id())
					.put("descricao", ficha.descricao())
					.put("placeholder", ficha.placeholder());
			FichaRecompensa.nacao(ficha)
					.filter(nacao -> nacao != Nacao.DESCONHECIDA)
					.ifPresent(nacao -> fichaJson.put("nacionalidade", nacao.name()));
			if (!ficha.posicao().isEmpty()) {
				fichaJson.put("posicao", ficha.posicao());
			}
			if (ficha.valor() != null) {
				fichaJson.put("valor", BigDecimal.valueOf(ficha.valor()));
			}
			fichasJson.add(fichaJson.build());
		}
		builder.put("fichas", ListaJson.of(fichasJson.toArray(ValorJson[]::new)));
		return builder.build();
	}

	private String motivoRecompensasPendentes() {
		if (fichasRecompensa.isEmpty()) {
			return "nenhuma ficha de recompensa no catálogo";
		}
		List<String> pendentes = new ArrayList<>();
		for (Ficha ficha : fichasRecompensa) {
			List<String> faltantes = FichaRecompensa.dadosFaltantes(ficha);
			if (!faltantes.isEmpty()) {
				pendentes.add(ficha.id() + " (" + String.join(", ", faltantes) + ")");
			}
		}
		return "fichas sem dados mínimos: " + String.join("; ", pendentes);
	}

	/**
	 * A mercadoria classificada no catálogo é o dado estruturado aplicável da
	 * demanda; o selo placeholder diz respeito apenas à conferência do texto.
	 */
	private String mercadoriaDaDemanda(Ficha ficha) {
		return ficha == null ? "" : catalogo.mercadoriaDaFicha(ficha.id()).orElse("");
	}

	private static ObjetoJson fichaOcultaOuRevelada(Ficha ficha, boolean revelada, String mercadoria) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("viradaParaBaixo", !revelada)
				.put("revelada", revelada);
		if (revelada && ficha != null) {
			builder.put("id", ficha.id())
					.put("tipo", ficha.tipo().name())
					.put("descricao", ficha.descricao())
					.put("mercadoria", mercadoria == null ? "" : mercadoria)
					.put("placeholder", ficha.placeholder());
		}
		return builder.build();
	}

	private static ObjetoJson modificacaoOcultaOuRevelada(Porto porto, boolean revelada) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("viradaParaBaixo", !revelada)
				.put("revelada", revelada);
		if (revelada) {
			Carta carta = porto.modificacao();
			if (carta != null) {
				builder.put("id", carta.id())
						.put("tipo", carta.tipo().name())
						.put("texto", carta.texto())
						.put("efeitoResolvido", carta.efeitoResolvido())
						.put("placeholder", carta.placeholder())
						.put("provisorio", carta.placeholder());
				String nome = carta.detalhes().nome();
				if (nome.isBlank() && porto.tipoModificacao() != null) {
					nome = porto.tipoModificacao().rotulo();
				}
				if (!nome.isBlank()) {
					builder.put("nome", nome);
				}
			}
			if (porto.tipoModificacao() != null) {
				builder.put("modificacao", porto.tipoModificacao().name())
						.put("rotulo", porto.tipoModificacao().rotulo())
						.put("efeito", porto.tipoModificacao().efeito());
			}
		}
		return builder.build();
	}

	private static ObjetoJson cartaJson(Carta carta) {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", carta.id())
				.put("tipo", carta.tipo().name())
				.put("texto", carta.texto())
				.put("efeitoResolvido", carta.efeitoResolvido())
				.put("placeholder", carta.placeholder());
		if (carta.detalhes().temDados()) {
			builder.put("detalhes", carta.detalhes().paraJson());
		}
		return builder.build();
	}

	/** Atualiza a lista pública de missões expostas conforme o estado da partida. */
	public synchronized void definirMissoesReveladas(List<Carta> missoes) {
		this.missoesReveladas = missoes == null ? List.of() : List.copyOf(missoes);
	}

	public synchronized Ficha revelarDemanda(String portoId) {
		Porto porto = exigirPorto(portoId);
		demandasReveladas.add(porto.id());
		return porto.demanda();
	}

	public synchronized Carta revelarModificacao(String portoId) {
		Porto porto = exigirPorto(portoId);
		modificacoesReveladas.add(porto.id());
		return porto.modificacao();
	}

	public synchronized boolean demandaRevelada(String portoId) {
		exigirPorto(portoId);
		return demandasReveladas.contains(portoId);
	}

	public synchronized boolean modificacaoRevelada(String portoId) {
		exigirPorto(portoId);
		return modificacoesReveladas.contains(portoId);
	}

	/** Troca a ficha de demanda do porto; a ficha reposta entra sempre virada para cima (pública). */
	public synchronized void substituirDemanda(String portoId, Ficha novaDemanda) {
		Porto porto = exigirPorto(portoId);
		substituirPorto(porto, porto.comDemanda(novaDemanda));
		demandasReveladas.add(portoId);
	}

	private void substituirPorto(Porto antigo, Porto novo) {
		portoPorId.put(antigo.id(), novo);
		portoPorZona.put(antigo.zonaId(), novo);
	}

	public synchronized Ficha demandaDe(String portoId) {
		return exigirPorto(portoId).demanda();
	}

	public synchronized TipoModificacao tipoModificacaoDisponivel(String portoId) {
		return exigirPorto(portoId).tipoModificacao();
	}

	/** Remove a modificação disponível do porto após a compra. */
	public synchronized void removerModificacao(String portoId) {
		Porto porto = exigirPorto(portoId);
		substituirPorto(porto, porto.comModificacao(null, null));
		modificacoesReveladas.remove(portoId);
	}

	/** Coloca uma modificação redistribuída em um porto elegível (virada para baixo). */
	public synchronized void definirModificacao(String portoId, TipoModificacao tipo) {
		Porto porto = exigirPorto(portoId);
		substituirPorto(porto, porto.comModificacao(null, tipo));
		modificacoesReveladas.remove(portoId);
	}

	public synchronized List<String> portosSemModificacao() {
		List<String> ids = new ArrayList<>();
		for (Porto porto : portoPorId.values()) {
			if (!porto.possuiModificacao()) {
				ids.add(porto.id());
			}
		}
		return List.copyOf(ids);
	}

	public synchronized int adicionarGloria(String jogadorId, int pontos) {
		if (jogadorId == null || !gloriaPorJogador.containsKey(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
					"Jogador não pertence ao tabuleiro: " + jogadorId);
		}
		int novo = gloriaPorJogador.getOrDefault(jogadorId, 0) + pontos;
		gloriaPorJogador.put(jogadorId, novo);
		return novo;
	}

	private Porto exigirPorto(String portoId) {
		Porto porto = portoId == null ? null : portoPorId.get(portoId);
		if (porto == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Porto desconhecido no tabuleiro: " + portoId);
		}
		return porto;
	}

	public List<ZonaMaritima> zonas() {
		return zonas;
	}

	public synchronized List<Porto> portos() {
		return List.copyOf(portoPorId.values());
	}

	public ZonaMaritima zona(String zonaId) {
		return zonaId == null ? null : zonaPorId.get(zonaId);
	}

	public synchronized Porto porto(String portoId) {
		return portoId == null ? null : portoPorId.get(portoId);
	}

	public synchronized Porto portoDaZona(String zonaId) {
		return zonaId == null ? null : portoPorZona.get(zonaId);
	}

	public synchronized Map<String, Ficha> mercadorPorZona() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(mercadorPorZona));
	}

	public synchronized Ficha mercadorDaZona(String zonaId) {
		return zonaId == null ? null : mercadorPorZona.get(zonaId);
	}

	/**
	 * Remove a ficha de mercador da zona e a coloca na trilha de mercadores já
	 * revelada; a nacionalidade revelada é a da ficha ou, na revelação
	 * provisória, a da zona (regra 10.2).
	 */
	public synchronized Ficha removerMercador(String zonaId) {
		Ficha ficha = zonaId == null ? null : mercadorPorZona.remove(zonaId);
		if (ficha != null) {
			mercadoresReveladosPorZona.remove(zonaId);
			Nacao nacionalidade = FichaMercador.nacionalidadeRevelada(ficha, nacaoDaZona(zonaId))
					.orElse(ficha.nacionalidade());
			mercadoresNaTrilha.add(new MercadorTrilha(ficha, nacionalidade));
		}
		return ficha;
	}

	/**
	 * Devolve à zona uma ficha de mercador cujo ataque foi recusado, mantendo-a
	 * revelada com a nacionalidade conhecida no encontro.
	 */
	public synchronized void devolverMercadorRevelado(String zonaId, Ficha ficha, Nacao nacionalidade) {
		ZonaMaritima zona = zonaId == null ? null : zonaPorId.get(zonaId);
		if (zona == null || ficha == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Zona inválida ao devolver mercador: " + zonaId);
		}
		mercadorPorZona.put(zonaId, ficha);
		mercadoresNaTrilha.removeIf(entrada -> entrada.ficha().id().equals(ficha.id()));
		Nacao revelada = nacionalidade == null || nacionalidade == Nacao.DESCONHECIDA
				? FichaMercador.nacionalidadeRevelada(ficha, nacaoDaZona(zonaId)).orElse(Nacao.DESCONHECIDA)
				: nacionalidade;
		if (revelada == Nacao.DESCONHECIDA) {
			mercadoresReveladosPorZona.remove(zonaId);
		} else {
			mercadoresReveladosPorZona.put(zonaId, revelada);
		}
	}

	public synchronized int fichasNaTrilhaMercadores() {
		return mercadoresNaTrilha.size();
	}

	/**
	 * Reposição do início da rodada: com oito ou mais fichas na trilha, as
	 * fichas são embaralhadas sem olhar e recolocadas uma por zona vazia, de
	 * volta viradas para baixo.
	 */
	public synchronized boolean reporMercadores() {
		if (mercadoresNaTrilha.size() < 8) {
			return false;
		}
		List<String> zonasVazias = new ArrayList<>();
		for (ZonaMaritima zona : zonas) {
			if (!mercadorPorZona.containsKey(zona.id())) {
				zonasVazias.add(zona.id());
			}
		}
		if (zonasVazias.isEmpty()) {
			return false;
		}
		List<MercadorTrilha> fichas = new ArrayList<>(mercadoresNaTrilha);
		aleatoriedade.embaralhar(fichas);
		mercadoresNaTrilha.clear();
		int recolocadas = Math.min(fichas.size(), zonasVazias.size());
		for (int i = 0; i < recolocadas; i++) {
			mercadorPorZona.put(zonasVazias.get(i), fichas.get(i).ficha());
			mercadoresReveladosPorZona.remove(zonasVazias.get(i));
		}
		for (int i = recolocadas; i < fichas.size(); i++) {
			mercadoresNaTrilha.add(fichas.get(i));
		}
		return recolocadas > 0;
	}

	/**
	 * Nacionalidade conhecida da zona: valor explícito, nacionalidade oficial do
	 * mapa conferido ou, no placeholder, a nacionalidade do porto.
	 */
	public synchronized Nacao nacaoDaZona(String zonaId) {
		if (zonaId != null && nacaoPorZona.containsKey(zonaId)) {
			return nacaoPorZona.get(zonaId);
		}
		if (!placeholder) {
			ZonaMapa zonaCatalogo = mapaCatalogo.zona(zonaId).orElse(null);
			if (zonaCatalogo != null && zonaCatalogo.nacao() != Nacao.DESCONHECIDA) {
				return zonaCatalogo.nacao();
			}
		}
		Porto porto = zonaId == null ? null : portoPorZona.get(zonaId);
		return porto == null ? Nacao.DESCONHECIDA : porto.nacao();
	}

	public synchronized void definirNacaoZona(String zonaId, Nacao nacao) {
		if (zonaId == null || zonaPorId.get(zonaId) == null) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Zona desconhecida no tabuleiro: " + zonaId);
		}
		if (nacao == null) {
			throw new IllegalArgumentException("nação da zona é obrigatória");
		}
		nacaoPorZona.put(zonaId, nacao);
	}

	public synchronized void definirNacaoPorto(String portoId, Nacao nacao) {
		Porto porto = exigirPorto(portoId);
		substituirPorto(porto, porto.comNacao(Objects.requireNonNull(nacao, "nação do porto é obrigatória")));
	}

	public synchronized void definirNomePorto(String portoId, String nome) {
		Porto porto = exigirPorto(portoId);
		if (nome == null || nome.isBlank()) {
			throw new IllegalArgumentException("nome do porto é obrigatório");
		}
		substituirPorto(porto, porto.comNome(nome.trim()));
	}

	public synchronized Map<String, Integer> reservas() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(reservas));
	}

	public synchronized void definirReserva(String chave, int valor) {
		if (chave != null && reservas.containsKey(chave)) {
			reservas.put(chave, Math.max(0, valor));
		}
	}

	public synchronized Map<String, Integer> gloriaPorJogador() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(gloriaPorJogador));
	}

	/** Nível de recompensa pública de um jogador contra uma nação (0 quando não procurado). */
	public synchronized int recompensa(String jogadorId, Nacao nacao) {
		if (nacao == null) {
			return 0;
		}
		Map<Nacao, Integer> trilha = recompensasPorJogador.get(jogadorId);
		return trilha == null ? 0 : trilha.getOrDefault(nacao, 0);
	}

	/** Atualiza a trilha de recompensas por nação; zero remove a recompensa. */
	public synchronized void definirRecompensa(String jogadorId, Nacao nacao, int nivel) {
		if (jogadorId == null || !recompensasPorJogador.containsKey(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
					"Jogador não pertence ao tabuleiro: " + jogadorId);
		}
		Objects.requireNonNull(nacao, "nação da recompensa é obrigatória");
		if (nivel < 0 || nivel > 5) {
			throw new IllegalArgumentException("Nível de recompensa deve estar entre 0 e 5: " + nivel);
		}
		Map<Nacao, Integer> trilha = recompensasPorJogador.get(jogadorId);
		if (nivel == 0) {
			trilha.remove(nacao);
		} else {
			trilha.put(nacao, nivel);
		}
	}

	public synchronized int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos) {
		if (jogadorId == null || !recompensasPorJogador.containsKey(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
					"Jogador não pertence ao tabuleiro: " + jogadorId);
		}
		Objects.requireNonNull(nacao, "nação da recompensa é obrigatória");
		if (pontos < 0) {
			throw new IllegalArgumentException("Pontos de recompensa não podem ser negativos: " + pontos);
		}
		Map<Nacao, Integer> trilha = recompensasPorJogador.get(jogadorId);
		int novo = Math.min(5, trilha.getOrDefault(nacao, 0) + pontos);
		if (novo == 0) {
			trilha.remove(nacao);
		} else {
			trilha.put(nacao, novo);
		}
		return novo;
	}

	public synchronized int removerRecompensa(String jogadorId, Nacao nacao, int pontos) {
		if (jogadorId == null || !recompensasPorJogador.containsKey(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
					"Jogador não pertence ao tabuleiro: " + jogadorId);
		}
		Objects.requireNonNull(nacao, "nação da recompensa é obrigatória");
		if (pontos < 0) {
			throw new IllegalArgumentException("Pontos de recompensa não podem ser negativos: " + pontos);
		}
		Map<Nacao, Integer> trilha = recompensasPorJogador.get(jogadorId);
		int novo = Math.max(0, trilha.getOrDefault(nacao, 0) - pontos);
		if (novo == 0) {
			trilha.remove(nacao);
		} else {
			trilha.put(nacao, novo);
		}
		return novo;
	}

	public synchronized int recompensaTotal(String jogadorId) {
		Map<Nacao, Integer> trilha = recompensasPorJogador.get(jogadorId);
		if (trilha == null) {
			return 0;
		}
		int total = 0;
		for (Integer nivel : trilha.values()) {
			if (nivel != null) {
				total += nivel;
			}
		}
		return total;
	}

	public synchronized boolean ehPirata(String jogadorId) {
		return recompensaTotal(jogadorId) > 0;
	}

	public synchronized Map<Nacao, Integer> recompensasDe(String jogadorId) {
		Map<Nacao, Integer> trilha = recompensasPorJogador.get(jogadorId);
		return trilha == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(trilha));
	}

	/** Remove todas as recompensas do jogador (descarte do capitão morto/aposentado). */
	public synchronized void limparRecompensas(String jogadorId) {
		if (jogadorId == null || !recompensasPorJogador.containsKey(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
					"Jogador não pertence ao tabuleiro: " + jogadorId);
		}
		recompensasPorJogador.get(jogadorId).clear();
	}

	public boolean placeholder() {
		return placeholder;
	}

	/** Catálogo estruturado do mapa consumido pelo tabuleiro (ainda placeholder). */
	public MapaCatalogo mapaCatalogo() {
		return mapaCatalogo;
	}

	public String avisoMapa() {
		return placeholder ? AVISO_MAPA_PLACEHOLDER : "";
	}
}
