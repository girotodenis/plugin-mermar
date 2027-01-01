package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.projecao.Projecoes;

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
	public record MercadorTrilha(Ficha ficha, Nacao nacionalidadeRevelada) {

		public MercadorTrilha {
			Objects.requireNonNull(ficha, "ficha da trilha é obrigatória");
			nacionalidadeRevelada = nacionalidadeRevelada == null ? Nacao.DESCONHECIDA : nacionalidadeRevelada;
		}
	}

	/**
	 * Cena pública deixada no mar após a resolução de um ataque mercante. Fica
	 * associada à zona de origem e expira no início da rodada
	 * {@code rodadaCriacao + 2}.
	 *
	 * @param zonaId zona onde o mercador foi atacado
	 * @param fichaId id da ficha de mercador atacada
	 * @param nacionalidade nacionalidade revelada do mercador
	 * @param tipo {@link Tipo#NAUFRAGIO} em caso de sucesso ou {@link Tipo#CARGAS}
	 *        quando o mercador escapou
	 * @param rodadaCriacao número da rodada em que a cena foi criada
	 */
	public record CenaMercador(String zonaId, String fichaId, Nacao nacionalidade, Tipo tipo,
			int rodadaCriacao) {

		/** Tipo público da cena mercante: naufrágio (saque bem-sucedido) ou caixas de carga (fuga). */
		public enum Tipo {
			NAUFRAGIO, CARGAS
		}

		public CenaMercador {
			if (zonaId == null || zonaId.isBlank()) {
				throw new IllegalArgumentException("Zona da cena de mercador é obrigatória");
			}
			if (fichaId == null || fichaId.isBlank()) {
				throw new IllegalArgumentException("Ficha da cena de mercador é obrigatória");
			}
			if (nacionalidade == null) {
				throw new IllegalArgumentException("Nacionalidade da cena de mercador é obrigatória");
			}
			if (tipo == null) {
				throw new IllegalArgumentException("Tipo da cena de mercador é obrigatório");
			}
			if (rodadaCriacao < 1) {
				throw new IllegalArgumentException("Rodada de criação deve ser positiva: " + rodadaCriacao);
			}
			zonaId = zonaId.trim();
			fichaId = fichaId.trim();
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
	private final Map<String, CenaMercador> cenaMercadorPorZona = new LinkedHashMap<>();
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

	/**
	 * Constrói o tabuleiro a partir da preparação: escolhe topologia oficial (se
	 * o catálogo do mapa estiver conferido e simétrico) ou placeholder em anel,
	 * associa portos/demandas/modificações e inicializa reservas, glória e
	 * recompensas.
	 *
	 * @param preparacao estado da preparação já validado
	 * @throws IllegalArgumentException quando a quantidade de zonas não é 17
	 * @throws IllegalStateException quando o mapa oficial diverge da preparação
	 */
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

	/** Serializa a visão pública do tabuleiro via projeções registradas. */
	public synchronized ObjetoJson visaoPublicaJson() {
		return Projecoes.atual().tabuleiroPublico(acessoVisao());
	}

	/** Ponte somente-leitura do estado do tabuleiro para as projeções da aplicação. */
	public synchronized AcessoVisao acessoVisao() {
		return new AcessoVisao(this);
	}

	/** Atualiza a lista pública de missões expostas conforme o estado da partida. */
	public synchronized void definirMissoesReveladas(List<Carta> missoes) {
		this.missoesReveladas = missoes == null ? List.of() : List.copyOf(missoes);
	}

	/** Marca a demanda do porto como revelada e devolve a ficha correspondente. */
	public synchronized Ficha revelarDemanda(String portoId) {
		Porto porto = exigirPorto(portoId);
		demandasReveladas.add(porto.id());
		return porto.demanda();
	}

	/** Marca a modificação do porto como revelada e devolve a carta correspondente. */
	public synchronized Carta revelarModificacao(String portoId) {
		Porto porto = exigirPorto(portoId);
		modificacoesReveladas.add(porto.id());
		return porto.modificacao();
	}

	/** Indica se a demanda do porto já foi revelada aos jogadores. */
	public synchronized boolean demandaRevelada(String portoId) {
		exigirPorto(portoId);
		return demandasReveladas.contains(portoId);
	}

	/** Indica se a modificação do porto já foi revelada aos jogadores. */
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

	/** Ficha de demanda atualmente associada ao porto. */
	public synchronized Ficha demandaDe(String portoId) {
		return exigirPorto(portoId).demanda();
	}

	/** Tipo de modificação disponível no porto, ou {@code null} se houver apenas carta sem classificação. */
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

	/** Ids dos portos sem modificação disponível, na ordem do tabuleiro. */
	public synchronized List<String> portosSemModificacao() {
		List<String> ids = new ArrayList<>();
		for (Porto porto : portoPorId.values()) {
			if (!porto.possuiModificacao()) {
				ids.add(porto.id());
			}
		}
		return List.copyOf(ids);
	}

	/**
	 * Soma pontos de glória pública ao jogador (sem limite superior).
	 *
	 * @return novo total de glória do jogador
	 * @throws RegraJogoException quando o jogador não pertence ao tabuleiro
	 */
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

	/** Zonas do tabuleiro na ordem canônica (imutável). */
	public List<ZonaMaritima> zonas() {
		return zonas;
	}

	/** Portos do tabuleiro (cópia imutável). */
	public synchronized List<Porto> portos() {
		return List.copyOf(portoPorId.values());
	}

	/** Zona pelo id, ou {@code null}. */
	public ZonaMaritima zona(String zonaId) {
		return zonaId == null ? null : zonaPorId.get(zonaId);
	}

	/** Porto pelo id, ou {@code null}. */
	public synchronized Porto porto(String portoId) {
		return portoId == null ? null : portoPorId.get(portoId);
	}

	/** Porto localizado na zona informada, ou {@code null}. */
	public synchronized Porto portoDaZona(String zonaId) {
		return zonaId == null ? null : portoPorZona.get(zonaId);
	}

	/** Fichas de mercador por zona (cópia imutável). */
	public synchronized Map<String, Ficha> mercadorPorZona() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(mercadorPorZona));
	}

	/** Ficha de mercador na zona, ou {@code null}. */
	public synchronized Ficha mercadorDaZona(String zonaId) {
		return zonaId == null ? null : mercadorPorZona.get(zonaId);
	}

	/**
	 * Registra (ou substitui) a cena pública de mercador da zona informada. O
	 * registro valida zona existente, ficha/nacionalidade/tipo e rodada positiva;
	 * aceita a nacionalidade já revelada do mercador e não aplica regras de jogo
	 * adicionais.
	 *
	 * @param cena cena pública a registrar
	 * @throws RegraJogoException se a zona não existir no tabuleiro
	 */
	public synchronized void registrarCenaMercador(CenaMercador cena) {
		if (cena == null) {
			throw new IllegalArgumentException("Cena de mercador é obrigatória");
		}
		if (!zonaPorId.containsKey(cena.zonaId())) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Zona desconhecida para cena de mercador: " + cena.zonaId());
		}
		cenaMercadorPorZona.put(cena.zonaId(), cena);
	}

	/**
	 * Expurga cenas mercantes cuja expiração já chegou: remove quando
	 * {@code rodadaAtual >= rodadaCriacao + 2} (criada em R, visível em R/R+1 e
	 * removida no início de R+2).
	 *
	 * @param rodadaAtual número da rodada corrente
	 */
	public synchronized void expurgarCenasMercador(int rodadaAtual) {
		cenaMercadorPorZona.entrySet().removeIf(entrada ->
				rodadaAtual >= entrada.getValue().rodadaCriacao() + 2);
	}

	/** Cenas públicas de mercador por zona (cópia somente leitura). */
	public synchronized Map<String, CenaMercador> cenasMercador() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(cenaMercadorPorZona));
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

	/** Atualiza a nacionalidade revelada de uma ficha já colocada na trilha. */
	public synchronized void definirNacionalidadeMercadorNaTrilha(String fichaId, Nacao nacionalidade) {
		if (fichaId == null || fichaId.isBlank() || nacionalidade == null
				|| nacionalidade == Nacao.DESCONHECIDA) {
			return;
		}
		for (int i = 0; i < mercadoresNaTrilha.size(); i++) {
			MercadorTrilha entrada = mercadoresNaTrilha.get(i);
			if (entrada.ficha().id().equals(fichaId)) {
				mercadoresNaTrilha.set(i, new MercadorTrilha(entrada.ficha(), nacionalidade));
				return;
			}
		}
	}

	/** Quantidade de fichas de mercador atualmente na trilha (reveladas). */
	public synchronized int fichasNaTrilhaMercadores() {
		return mercadoresNaTrilha.size();
	}

	/**
	 * Reposição do início da rodada: com oito ou mais fichas na trilha, as
	 * fichas são embaralhadas sem olhar e recolocadas uma por zona vazia, de
	 * volta viradas para baixo.
	 */
	public synchronized boolean reporMercadores() {
		// Limiar de reposição da trilha: 8 ou mais fichas.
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

	/** Sobrescreve a nacionalidade conhecida da zona (mapa placeholder). */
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

	/** Sobrescreve a nacionalidade do porto (mapa placeholder). */
	public synchronized void definirNacaoPorto(String portoId, Nacao nacao) {
		Porto porto = exigirPorto(portoId);
		substituirPorto(porto, porto.comNacao(Objects.requireNonNull(nacao, "nação do porto é obrigatória")));
	}

	/** Sobrescreve o nome exibível do porto (normalizado com trim). */
	public synchronized void definirNomePorto(String portoId, String nome) {
		Porto porto = exigirPorto(portoId);
		if (nome == null || nome.isBlank()) {
			throw new IllegalArgumentException("nome do porto é obrigatório");
		}
		substituirPorto(porto, porto.comNome(nome.trim()));
	}

	/** Reservas de cartas/fichas por categoria (cópia imutável). */
	public synchronized Map<String, Integer> reservas() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(reservas));
	}

	/** Atualiza uma reserva conhecida (valor saturado em 0; chave desconhecida é ignorada). */
	public synchronized void definirReserva(String chave, int valor) {
		if (chave != null && reservas.containsKey(chave)) {
			reservas.put(chave, Math.max(0, valor));
		}
	}

	/** Glória pública por jogador (cópia imutável). */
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

	/**
	 * Soma pontos de recompensa, saturando no máximo 5 por nação.
	 *
	 * @return o novo nível de recompensa contra a nação
	 */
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

	/**
	 * Remove pontos de recompensa, saturando em zero (recompensa zerada é
	 * removida da trilha).
	 *
	 * @return o novo nível de recompensa contra a nação
	 */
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

	/** Soma dos níveis de recompensa do jogador em todas as nações. */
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

	/** Jogador com qualquer recompensa é considerado pirata pelas nações. */
	public synchronized boolean ehPirata(String jogadorId) {
		return recompensaTotal(jogadorId) > 0;
	}

	/** Trilha de recompensas do jogador por nação (cópia imutável). */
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

	/** Indica se o tabuleiro ainda usa a topologia placeholder em anel. */
	public boolean placeholder() {
		return placeholder;
	}

	/** Catálogo estruturado do mapa consumido pelo tabuleiro (ainda placeholder). */
	public MapaCatalogo mapaCatalogo() {
		return mapaCatalogo;
	}

	/** Aviso textual exibido quando o mapa é placeholder (vazio no mapa oficial). */
	public String avisoMapa() {
		return placeholder ? AVISO_MAPA_PLACEHOLDER : "";
	}

	/**
	 * Visão somente-leitura do estado do tabuleiro consumida pelas projeções da
	 * aplicação; não expõe operações mutáveis nem a instância do tabuleiro.
	 */
	public static final class AcessoVisao {

		private final Tabuleiro tabuleiro;

		private AcessoVisao(Tabuleiro tabuleiro) {
			this.tabuleiro = tabuleiro;
		}

		/** Zonas do tabuleiro (somente leitura). */
		public List<ZonaMaritima> zonas() {
			return tabuleiro.zonas();
		}

		/** Portos do tabuleiro (somente leitura). */
		public List<Porto> portos() {
			return tabuleiro.portos();
		}

		/** Catálogo estruturado do mapa. */
		public MapaCatalogo mapaCatalogo() {
			return tabuleiro.mapaCatalogo();
		}

		/** Nacionalidade conhecida da zona. */
		public Nacao nacaoDaZona(String zonaId) {
			return tabuleiro.nacaoDaZona(zonaId);
		}

		/** Indica se a demanda do porto está pública. */
		public boolean demandaRevelada(String portoId) {
			return tabuleiro.demandaRevelada(portoId);
		}

		/** Indica se a modificação do porto está pública. */
		public boolean modificacaoRevelada(String portoId) {
			return tabuleiro.modificacaoRevelada(portoId);
		}

		/**
		 * A mercadoria classificada no catálogo é o dado estruturado aplicável
		 * da demanda; o selo placeholder diz respeito apenas à conferência do
		 * texto.
		 */
		public String mercadoriaDaDemanda(Ficha ficha) {
			return ficha == null ? "" : tabuleiro.catalogo.mercadoriaDaFicha(ficha.id()).orElse("");
		}

		/** Fichas de mercador por zona. */
		public Map<String, Ficha> mercadorPorZona() {
			return tabuleiro.mercadorPorZona();
		}

		/** Nacionalidade revelada do mercador na zona, ou {@code null}. */
		public Nacao nacionalidadeMercadorRevelada(String zonaId) {
			synchronized (tabuleiro) {
				return tabuleiro.mercadoresReveladosPorZona.get(zonaId);
			}
		}

		/** Mercadores já revelados na trilha. */
		public List<MercadorTrilha> mercadoresNaTrilha() {
			synchronized (tabuleiro) {
				return List.copyOf(tabuleiro.mercadoresNaTrilha);
			}
		}

		/** Cenas públicas de mercador por zona (cópia somente leitura). */
		public Map<String, CenaMercador> cenasMercador() {
			return tabuleiro.cenasMercador();
		}

		/** Missões públicas reveladas no tabuleiro. */
		public List<Carta> missoesReveladas() {
			synchronized (tabuleiro) {
				return tabuleiro.missoesReveladas;
			}
		}

		/** Glória pública por jogador. */
		public Map<String, Integer> gloriaPorJogador() {
			return tabuleiro.gloriaPorJogador();
		}

		/** Recompensas por nação do jogador. */
		public Map<Nacao, Integer> recompensasDe(String jogadorId) {
			return tabuleiro.recompensasDe(jogadorId);
		}

		/** Reservas de cartas/fichas. */
		public Map<String, Integer> reservas() {
			return tabuleiro.reservas();
		}

		/** Indica se o tabuleiro está em modo placeholder. */
		public boolean placeholder() {
			return tabuleiro.placeholder();
		}

		/** Aviso de mapa placeholder. */
		public String avisoMapa() {
			return tabuleiro.avisoMapa();
		}

		/** Indica se a trilha de recompensas ainda depende de dados placeholder. */
		public boolean trilhaRecompensasPlaceholder() {
			return tabuleiro.trilhaRecompensasPlaceholder;
		}

		/** Fichas de recompensa catalogadas. */
		public List<Ficha> fichasRecompensa() {
			return tabuleiro.fichasRecompensa;
		}
	}
}
