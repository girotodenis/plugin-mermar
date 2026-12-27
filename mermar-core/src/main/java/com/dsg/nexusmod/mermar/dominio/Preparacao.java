package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.projecao.Projecoes;

/**
 * Preparação canônica da partida no servidor: embaralha os baralhos, distribui
 * fichas viradas para baixo, revela duas missões, sorteia capitães e conduz a
 * escolha secreta de escuna/caravela até a revelação simultânea. Cada jogador
 * recebe apenas a própria visão privada; capitães e embarcações alheios só
 * entram na visão pública depois que todos escolhem.
 */
public final class Preparacao {

	public static final String ACAO_ESCOLHER_NAVIO = "ESCOLHER_NAVIO";
	public static final String ACAO_ESCOLHER_CAPITAO_DRAFT = "ESCOLHER_CAPITAO_DRAFT";
	public static final String ID_DECISAO_ESCOLHA_NAVIO = "PREPARACAO_ESCOLHA_NAVIO";
	public static final String ID_DECISAO_ESCOLHER_CAPITAO_NAVIO = "PREPARACAO_ESCOLHA_CAPITAO_NAVIO";
	public static final String ID_DECISAO_DRAFT_CAPITAO = "PREPARACAO_DRAFT_CAPITAO";
	public static final int TAMANHO_MAO_DRAFT = 3;
	public static final int QUANTIDADE_ZONAS = 17;
	public static final int QUANTIDADE_PORTOS = 16;
	public static final int OURO_INICIAL = 10;
	public static final int GLORIA_PUBLICA_INICIAL = 0;
	public static final int MISSOES_REVELADAS = 2;
	public static final String METODO_SORTEIO_PRIMEIRO_JOGADOR = "ALEATORIO_EQUIVALENTE";

	private static final List<String> ZONAS_PADRAO = List.of(
			"Z01", "Z02", "Z03", "Z04", "Z05", "Z06", "Z07", "Z08", "Z09",
			"Z10", "Z11", "Z12", "Z13", "Z14", "Z15", "Z16", "Z17");
	private static final List<String> PORTOS_PADRAO = List.of(
			"P01", "P02", "P03", "P04", "P05", "P06", "P07", "P08",
			"P09", "P10", "P11", "P12", "P13", "P14", "P15", "P16");

	public enum Fase {
		ESCOLHA_NAVIO, REVELADA
	}

	public record ResultadoEscolha(boolean aplicado, boolean duplicado, boolean revelou) {
	}

	public record PosicaoInicial(String porto, String zona) {

		public PosicaoInicial {
			Objects.requireNonNull(porto, "porto é obrigatório");
			zona = zona == null ? "" : zona;
		}

		public ObjetoJson paraJson() {
			return ObjetoJson.builder().put("porto", porto).put("zona", zona).build();
		}
	}

	public record Sorteio(String finalidade, List<String> candidatos, String resultado, String metodo) {

		public Sorteio {
			Objects.requireNonNull(finalidade, "finalidade é obrigatória");
			candidatos = List.copyOf(Objects.requireNonNull(candidatos, "candidatos são obrigatórios"));
			Objects.requireNonNull(resultado, "resultado é obrigatório");
			Objects.requireNonNull(metodo, "método é obrigatório");
		}

		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("finalidade", finalidade)
					.putStrings("candidatos", candidatos)
					.put("resultado", resultado)
					.put("metodo", metodo)
					.build();
		}
	}

	private final Catalogo catalogo;
	private final List<String> jogadores;
	private final List<String> zonas;
	private final List<String> portos;
	private final Map<String, String> zonaPorPorto = new LinkedHashMap<>();
	private final Aleatoriedade aleatoriedade;
	private final ModoCapitaes modo;
	private final boolean draftAtivoConfigurado;

	private final Map<TipoCarta, List<Carta>> baralhosCartas = new LinkedHashMap<>();
	private final Map<TipoFicha, List<Ficha>> baralhosFichas = new LinkedHashMap<>();
	private final List<Carta> descarteCarga = new ArrayList<>();
	private final List<Ficha> descarteDemanda = new ArrayList<>();
	private final List<Carta> descarteRumor = new ArrayList<>();
	private final List<Carta> descarteGloria = new ArrayList<>();
	private final List<Carta> descarteEvento = new ArrayList<>();
	private final Set<String> eventosUtilizados = new LinkedHashSet<>();
	private final Map<String, Ficha> demandaPorPorto = new LinkedHashMap<>();
	private final Map<String, Carta> modificacaoPorPorto = new LinkedHashMap<>();
	private final Map<String, Ficha> mercadorPorZona = new LinkedHashMap<>();
	private final List<Carta> missoesReveladas = new ArrayList<>();

	private final Map<String, Capitao> capitaes = new LinkedHashMap<>();
	private final List<Capitao> capitaesReserva = new ArrayList<>();
	private final Map<String, List<Capitao>> lotes = new LinkedHashMap<>();
	private final Map<String, List<Capitao>> disponiveisSucessao = new LinkedHashMap<>();
	private final Map<String, TipoNavio> escolhas = new LinkedHashMap<>();
	private final Map<String, Navio> navios = new LinkedHashMap<>();
	private final Map<String, List<Carta>> cartasGloria = new LinkedHashMap<>();
	private final Map<String, Integer> ouro = new LinkedHashMap<>();
	private final Map<String, PosicaoInicial> posicoes = new LinkedHashMap<>();
	private final Map<String, Integer> gloriaPublica = new LinkedHashMap<>();
	private final List<Sorteio> sorteios = new ArrayList<>();
	private final Map<String, List<Capitao>> maosDraft = new LinkedHashMap<>();
	private final Map<String, List<Capitao>> reservasDraft = new LinkedHashMap<>();
	private final List<Capitao> baralhoDraft = new ArrayList<>();
	private final Set<String> escolhasDraft = new LinkedHashSet<>();

	private Fase fase = Fase.ESCOLHA_NAVIO;
	private String primeiroJogador;
	private boolean draftAtivo;
	private int rodadaDraft;
	private int totalRodadasDraft;
	private String sentidoDraft = "ESQUERDA";
	private int capitaesPorJogadorDraft;

	public Preparacao(Catalogo catalogo, List<String> jogadores, Aleatoriedade aleatoriedade) {
		this(catalogo, jogadores, aleatoriedade, ModoCapitaes.SORTEIO_DIRETO);
	}

	public Preparacao(Catalogo catalogo, List<String> jogadores, Aleatoriedade aleatoriedade,
			ModoCapitaes modo) {
		this(catalogo, jogadores, aleatoriedade, zonasDoMapa(catalogo), portosDoMapa(catalogo), modo, false);
	}

	public Preparacao(Catalogo catalogo, List<String> jogadores, Aleatoriedade aleatoriedade,
			ModoCapitaes modo, boolean cardDrafting) {
		this(catalogo, jogadores, aleatoriedade, zonasDoMapa(catalogo), portosDoMapa(catalogo),
				modo, cardDrafting);
	}

	private static List<String> zonasDoMapa(Catalogo catalogo) {
		Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		MapaCatalogo mapa = catalogo.mapa();
		if (mapa != null && mapa.conferido() && mapa.zonas().size() == QUANTIDADE_ZONAS) {
			return mapa.zonas().stream().map(ZonaMapa::id).toList();
		}
		return ZONAS_PADRAO;
	}

	private static List<String> portosDoMapa(Catalogo catalogo) {
		MapaCatalogo mapa = catalogo.mapa();
		if (mapa != null && mapa.conferido() && mapa.zonas().size() == QUANTIDADE_ZONAS) {
			return List.copyOf(mapa.portosPorId().keySet());
		}
		return PORTOS_PADRAO;
	}

	public Preparacao(Catalogo catalogo, List<String> jogadores, Aleatoriedade aleatoriedade,
			List<String> zonas, List<String> portos) {
		this(catalogo, jogadores, aleatoriedade, zonas, portos, ModoCapitaes.SORTEIO_DIRETO);
	}

	public Preparacao(Catalogo catalogo, List<String> jogadores, Aleatoriedade aleatoriedade,
			List<String> zonas, List<String> portos, ModoCapitaes modo) {
		this(catalogo, jogadores, aleatoriedade, zonas, portos, modo, false);
	}

	public Preparacao(Catalogo catalogo, List<String> jogadores, Aleatoriedade aleatoriedade,
			List<String> zonas, List<String> portos, ModoCapitaes modo, boolean cardDrafting) {
		this.catalogo = Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		this.aleatoriedade = Objects.requireNonNull(aleatoriedade, "aleatoriedade é obrigatória");
		this.modo = modo == null ? ModoCapitaes.SORTEIO_DIRETO : modo;
		this.draftAtivoConfigurado = cardDrafting && this.modo == ModoCapitaes.LOTE_ESCOLHA
				&& jogadores != null && jogadores.size() > 1;
		this.jogadores = validarJogadores(jogadores);
		this.zonas = validarNomes(zonas, "zona");
		if (this.zonas.size() != QUANTIDADE_ZONAS) {
			throw new IllegalArgumentException(
					"Preparação exige " + QUANTIDADE_ZONAS + " zonas marítimas, recebido " + this.zonas.size());
		}
		this.portos = validarNomes(portos, "porto");
		if (this.portos.isEmpty() || this.portos.size() > this.zonas.size()) {
			throw new IllegalArgumentException("Quantidade de portos inválida: " + this.portos.size());
		}
		MapaCatalogo mapa = catalogo.mapa();
		boolean zonasDoMapaOficial = mapa != null && mapa.conferido()
				&& mapa.porId().keySet().equals(new LinkedHashSet<>(this.zonas));
		if (zonasDoMapaOficial) {
			List<ZonaMapa> zonasComPorto = mapa.zonasComPorto();
			if (this.portos.size() > zonasComPorto.size()) {
				throw new IllegalArgumentException("Quantidade de portos acima das zonas com porto do mapa: "
						+ this.portos.size());
			}
			for (int i = 0; i < this.portos.size(); i++) {
				zonaPorPorto.put(this.portos.get(i), zonasComPorto.get(i).id());
			}
		} else {
			for (int i = 0; i < this.portos.size(); i++) {
				zonaPorPorto.put(this.portos.get(i), this.zonas.get(i));
			}
		}
		for (String jogador : this.jogadores) {
			gloriaPublica.put(jogador, GLORIA_PUBLICA_INICIAL);
		}
		prepararBaralhos();
		distribuirMesa();
		sortearCapitaes();
	}

	private static List<String> validarJogadores(List<String> jogadores) {
		if (jogadores == null || jogadores.isEmpty()) {
			throw new IllegalArgumentException("Preparação exige ao menos um jogador");
		}
		LinkedHashSet<String> unicos = new LinkedHashSet<>();
		for (String jogador : jogadores) {
			if (jogador == null || jogador.isBlank()) {
				throw new IllegalArgumentException("Identificação de jogador inválida");
			}
			if (!unicos.add(jogador)) {
				throw new IllegalArgumentException("Jogador duplicado na preparação: " + jogador);
			}
		}
		return List.copyOf(unicos);
	}

	private static List<String> validarNomes(List<String> nomes, String tipo) {
		if (nomes == null || nomes.isEmpty()) {
			throw new IllegalArgumentException("Lista de " + tipo + "s é obrigatória");
		}
		LinkedHashSet<String> unicos = new LinkedHashSet<>();
		for (String nome : nomes) {
			if (nome == null || nome.isBlank()) {
				throw new IllegalArgumentException("Identificação de " + tipo + " inválida");
			}
			if (!unicos.add(nome)) {
				throw new IllegalArgumentException(tipo + " duplicado na preparação: " + nome);
			}
		}
		return List.copyOf(unicos);
	}

	private void prepararBaralhos() {
		for (TipoCarta tipo : TipoCarta.values()) {
			List<Carta> deck = new ArrayList<>(catalogo.cartas(tipo));
			aleatoriedade.embaralhar(deck);
			baralhosCartas.put(tipo, deck);
		}
		for (TipoFicha tipo : TipoFicha.values()) {
			List<Ficha> deck = new ArrayList<>(catalogo.fichas(tipo));
			aleatoriedade.embaralhar(deck);
			baralhosFichas.put(tipo, deck);
		}
	}

	private void distribuirMesa() {
		List<Ficha> demandas = baralhosFichas.get(TipoFicha.DEMANDA);
		List<Carta> modificacoes = baralhosCartas.get(TipoCarta.MODIFICACAO);
		List<Ficha> mercadores = baralhosFichas.get(TipoFicha.MERCADOR);
		List<Carta> missoes = baralhosCartas.get(TipoCarta.MISSAO);
		List<Carta> gloria = baralhosCartas.get(TipoCarta.GLORIA);

		exigirConteudo("fichas de demanda", demandas.size(), portos.size());
		exigirConteudo("modificações", modificacoes.size(), portos.size());
		exigirConteudo("fichas de mercador", mercadores.size(), zonas.size());
		exigirConteudo("cartas de missão", missoes.size(), MISSOES_REVELADAS);
		exigirConteudo("cartas de glória", gloria.size(), jogadores.size());

		for (String porto : portos) {
			demandaPorPorto.put(porto, demandas.remove(0));
			modificacaoPorPorto.put(porto, modificacoes.remove(0));
		}
		for (String zona : zonas) {
			mercadorPorZona.put(zona, mercadores.remove(0));
		}
		for (int i = 0; i < MISSOES_REVELADAS; i++) {
			missoesReveladas.add(missoes.remove(0));
		}
	}

	private void sortearCapitaes() {
		List<Capitao> disponiveis = new ArrayList<>(catalogo.capitaes());
		exigirConteudo("capitães", disponiveis.size(), jogadores.size());
		aleatoriedade.embaralhar(disponiveis);
		if (draftAtivoConfigurado) {
			distribuirCapitaesPorDraft(disponiveis);
			return;
		}
		if (modo == ModoCapitaes.LOTE_ESCOLHA) {
			distribuirCapitaesEmLotes(disponiveis);
			return;
		}
		for (int i = 0; i < jogadores.size(); i++) {
			String jogador = jogadores.get(i);
			Capitao capitao = disponiveis.get(i);
			validarCapitaoNoMapaConfirmado(capitao);
			capitaes.put(jogador, capitao);
			posicoes.put(jogador, new PosicaoInicial(capitao.portoOrigem(), zonaDoPorto(capitao.portoOrigem())));
		}
		for (Capitao reserva : disponiveis.subList(jogadores.size(), disponiveis.size())) {
			validarCapitaoNoMapaConfirmado(reserva);
		}
		capitaesReserva.addAll(disponiveis.subList(jogadores.size(), disponiveis.size()));
	}

	private void distribuirCapitaesPorDraft(List<Capitao> disponiveis) {
		capitaesPorJogadorDraft = disponiveis.size() / jogadores.size();
		int indiceUsado = capitaesPorJogadorDraft * jogadores.size();
		for (Capitao reserva : disponiveis.subList(indiceUsado, disponiveis.size())) {
			validarCapitaoNoMapaConfirmado(reserva);
		}
		capitaesReserva.addAll(disponiveis.subList(indiceUsado, disponiveis.size()));

		for (String jogador : jogadores) {
			maosDraft.put(jogador, new ArrayList<>());
			reservasDraft.put(jogador, new ArrayList<>());
		}

		totalRodadasDraft = (capitaesPorJogadorDraft + TAMANHO_MAO_DRAFT - 1) / TAMANHO_MAO_DRAFT;
		rodadaDraft = 1;
		draftAtivo = totalRodadasDraft > 0;
		sentidoDraft = "ESQUERDA";
		baralhoDraft.clear();
		baralhoDraft.addAll(disponiveis.subList(0, indiceUsado));
		distribuirProximaRodadaDraft();
	}

	private void distribuirProximaRodadaDraft() {
		int quantidade = Math.min(TAMANHO_MAO_DRAFT,
				capitaesPorJogadorDraft - ((rodadaDraft - 1) * TAMANHO_MAO_DRAFT));
		if (quantidade <= 0 || baralhoDraft.size() < quantidade * jogadores.size()) {
			return;
		}
		for (String jogador : jogadores) {
			List<Capitao> mao = maosDraft.get(jogador);
			mao.clear();
			for (int i = 0; i < quantidade; i++) {
				Capitao carta = baralhoDraft.remove(0);
				validarCapitaoNoMapaConfirmado(carta);
				mao.add(carta);
			}
		}
		escolhasDraft.clear();
		sentidoDraft = rodadaDraft % 2 == 1 ? "ESQUERDA" : "DIREITA";
		if (quantidade == 1) {
			for (String jogador : jogadores) {
				List<Capitao> mao = maosDraft.get(jogador);
				reservasDraft.get(jogador).addAll(mao);
				mao.clear();
			}
			concluirRodadaDraft();
		}
	}

	private void distribuirCapitaesEmLotes(List<Capitao> disponiveis) {
		int porJogador = disponiveis.size() / jogadores.size();
		int indice = 0;
		for (String jogador : jogadores) {
			List<Capitao> bloco = new ArrayList<>(porJogador);
			for (int i = 0; i < porJogador; i++) {
				Capitao capitao = disponiveis.get(indice++);
				validarCapitaoNoMapaConfirmado(capitao);
				bloco.add(capitao);
			}
			lotes.put(jogador, List.copyOf(bloco));
			disponiveisSucessao.put(jogador, new ArrayList<>(bloco));
		}
		for (Capitao reserva : disponiveis.subList(indice, disponiveis.size())) {
			validarCapitaoNoMapaConfirmado(reserva);
		}
		capitaesReserva.addAll(disponiveis.subList(indice, disponiveis.size()));
	}

	public synchronized ModoCapitaes modo() {
		return modo;
	}

	public synchronized boolean draftAtivo() {
		return draftAtivo;
	}

	public synchronized int rodadaDraft() {
		return rodadaDraft;
	}

	public synchronized int totalRodadasDraft() {
		return totalRodadasDraft;
	}

	public synchronized String sentidoDraft() {
		return sentidoDraft;
	}

	public synchronized boolean draftPendentePara(String jogadorId) {
		validarJogador(jogadorId);
		return draftAtivo && !escolhasDraft.contains(jogadorId);
	}

	public synchronized boolean draftConfirmadoPor(String jogadorId) {
		validarJogador(jogadorId);
		return escolhasDraft.contains(jogadorId);
	}

	public synchronized List<Capitao> maoDraft(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(maosDraft.getOrDefault(jogadorId, List.of()));
	}

	public synchronized List<Capitao> reservaDraft(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(reservasDraft.getOrDefault(jogadorId, List.of()));
	}

	public synchronized ListaJson maoDraftJson(String jogadorId) {
		validarJogador(jogadorId);
		return Projecoes.atual().maoDraft(acessoVisao(), jogadorId);
	}

	public synchronized ListaJson reservaDraftJson(String jogadorId) {
		validarJogador(jogadorId);
		return Projecoes.atual().reservaDraft(acessoVisao(), jogadorId);
	}

	public synchronized Optional<Capitao> primeiraCartaDraft(String jogadorId) {
		validarJogador(jogadorId);
		List<Capitao> mao = maosDraft.getOrDefault(jogadorId, List.of());
		return mao.isEmpty() ? Optional.empty() : Optional.of(mao.get(0));
	}

	/** Confirma a carta escolhida pelo jogador e executa passagem ou finalização automáticas. */
	public synchronized boolean escolherCapitaoDraft(String jogadorId, String capitaoId) {
		validarJogador(jogadorId);
		if (!draftAtivo) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"O draft de capitães não está ativo");
		}
		if (escolhasDraft.contains(jogadorId)) {
			return false;
		}
		List<Capitao> mao = maosDraft.get(jogadorId);
		if (mao == null || capitaoId == null || capitaoId.isBlank()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Escolha uma carta válida da mão atual");
		}
		Capitao escolhido = null;
		for (Capitao carta : mao) {
			if (carta.id().equals(capitaoId.trim())) {
				escolhido = carta;
				break;
			}
		}
		if (escolhido == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Capitão " + capitaoId + " não está na mão atual de " + jogadorId);
		}
		mao.remove(escolhido);
		reservasDraft.get(jogadorId).add(escolhido);
		escolhasDraft.add(jogadorId);

		if (mao.size() == 1) {
			reservasDraft.get(jogadorId).add(mao.remove(0));
		}
		if (escolhasDraft.size() == jogadores.size()) {
			concluirPassoDraft();
		}
		return true;
	}

	private void concluirPassoDraft() {
		boolean todasAsMaosVazias = true;
		for (String jogador : jogadores) {
			List<Capitao> mao = maosDraft.get(jogador);
			if (mao.size() == 1) {
				reservasDraft.get(jogador).add(mao.remove(0));
			}
			if (!mao.isEmpty()) {
				todasAsMaosVazias = false;
			}
		}
		if (todasAsMaosVazias) {
			concluirRodadaDraft();
			return;
		}
		passarMaosDraft();
		escolhasDraft.clear();
	}

	private void passarMaosDraft() {
		Map<String, List<Capitao>> recebidas = new LinkedHashMap<>();
		for (String jogador : jogadores) {
			recebidas.put(jogador, new ArrayList<>());
		}
		for (int i = 0; i < jogadores.size(); i++) {
			String origem = jogadores.get(i);
			int destinoIndice = "ESQUERDA".equals(sentidoDraft)
					? (i + 1) % jogadores.size()
					: (i - 1 + jogadores.size()) % jogadores.size();
			recebidas.get(jogadores.get(destinoIndice)).addAll(maosDraft.get(origem));
		}
		for (String jogador : jogadores) {
			maosDraft.put(jogador, recebidas.get(jogador));
		}
	}

	private void concluirRodadaDraft() {
		escolhasDraft.clear();
		rodadaDraft++;
		if (rodadaDraft <= totalRodadasDraft) {
			distribuirProximaRodadaDraft();
		} else {
			finalizarDraft();
		}
	}

	private void finalizarDraft() {
		draftAtivo = false;
		lotes.clear();
		disponiveisSucessao.clear();
		for (String jogador : jogadores) {
			List<Capitao> reserva = reservasDraft.getOrDefault(jogador, List.of());
			List<Capitao> lote = new ArrayList<>(reserva);
			lotes.put(jogador, List.copyOf(lote));
			disponiveisSucessao.put(jogador, new ArrayList<>(lote));
		}
	}

	public synchronized List<Capitao> loteDe(String jogadorId) {
		validarJogador(jogadorId);
		return lotes.getOrDefault(jogadorId, List.of());
	}

	public synchronized int capitaesRestantesNoLote(String jogadorId) {
		validarJogador(jogadorId);
		if (modo != ModoCapitaes.LOTE_ESCOLHA) {
			return capitaesReserva.size();
		}
		return disponiveisSucessao.getOrDefault(jogadorId, List.of()).size();
	}

	public synchronized boolean temCapitaoNoLote(String jogadorId) {
		validarJogador(jogadorId);
		if (modo != ModoCapitaes.LOTE_ESCOLHA) {
			return !capitaesReserva.isEmpty();
		}
		return !disponiveisSucessao.getOrDefault(jogadorId, List.of()).isEmpty();
	}

	public synchronized List<Capitao> capitaesDisponiveisSucessao(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(disponiveisSucessao.getOrDefault(jogadorId, List.of()));
	}

	/** Retira do lote do jogador o capitão escolhido para sucessão. */
	public synchronized Optional<Capitao> escolherCapitaoSucessor(String jogadorId, String capitaoId) {
		validarJogador(jogadorId);
		if (modo != ModoCapitaes.LOTE_ESCOLHA) {
			throw new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
					"Escolha manual de sucessor exige o modo de capitães em lote");
		}
		List<Capitao> lista = disponiveisSucessao.get(jogadorId);
		if (lista == null || capitaoId == null || capitaoId.isBlank()) {
			throw new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
					"Capitão de sucessão inválido para " + jogadorId);
		}
		for (int i = 0; i < lista.size(); i++) {
			if (lista.get(i).id().equals(capitaoId.trim())) {
				return Optional.of(lista.remove(i));
			}
		}
		throw new RegraJogoException(RegraJogoException.SUCESSAO_INVALIDA,
				"Capitão " + capitaoId + " não está disponível no lote de " + jogadorId);
	}

	public synchronized ListaJson loteCapitaesJson(String jogadorId) {
		validarJogador(jogadorId);
		return Projecoes.atual().loteCapitaes(acessoVisao(), jogadorId);
	}

	public synchronized ListaJson capitaesDisponiveisSucessaoJson(String jogadorId) {
		validarJogador(jogadorId);
		return Projecoes.atual().capitaesDisponiveisSucessao(acessoVisao(), jogadorId);
	}

	/** Capitães ainda disponíveis para sucessão por morte ou aposentadoria. */
	public synchronized int capitaesReservaRestantes() {
		return capitaesReserva.size();
	}

	public synchronized boolean temCapitaoReserva() {
		return !capitaesReserva.isEmpty();
	}

	public synchronized Optional<Capitao> retirarCapitaoReserva() {
		return capitaesReserva.isEmpty() ? Optional.empty() : Optional.of(capitaesReserva.remove(0));
	}

	public synchronized void devolverCapitaoReserva(Capitao capitao) {
		if (capitao != null) {
			capitaesReserva.add(capitao);
		}
	}

	/** Substitui o capitão do jogador e sua posição de origem na sucessão. */
	public synchronized void definirCapitao(String jogadorId, Capitao capitao) {
		validarJogador(jogadorId);
		Objects.requireNonNull(capitao, "capitão é obrigatório");
		validarCapitaoNoMapaConfirmado(capitao);
		capitaes.put(jogadorId, capitao);
		posicoes.put(jogadorId, new PosicaoInicial(capitao.portoOrigem(),
				zonaDoPorto(capitao.portoOrigem())));
	}

	private void validarCapitaoNoMapaConfirmado(Capitao capitao) {
		if (capitao == null || capitao.placeholder() || catalogo.mapa() == null
				|| !catalogo.mapa().conferido()) {
			return;
		}
		if (!zonaPorPorto.containsKey(capitao.portoOrigem())) {
			throw new RegraJogoException(RegraJogoException.CONTEUDO_INSUFICIENTE,
					"Capitão " + capitao.id() + " aponta porto ausente do mapa confirmado: "
							+ capitao.portoOrigem());
		}
	}

	private static void exigirConteudo(String componente, int disponivel, int necessario) {
		if (disponivel < necessario) {
			throw new RegraJogoException(RegraJogoException.CONTEUDO_INSUFICIENTE,
					"Conteúdo insuficiente para preparar a partida: " + componente + " disponíveis " + disponivel
							+ ", necessários " + necessario);
		}
	}

	private String zonaDoPortoConhecido(String porto) {
		return zonaPorPorto.getOrDefault(porto, "");
	}

	/** Zona associada ao porto (mapa oficial ou placeholder); vazia quando o porto não existe. */
	public synchronized String zonaDoPorto(String porto) {
		return porto == null ? "" : zonaDoPortoConhecido(porto);
	}

	public synchronized ResultadoEscolha escolherNavio(String jogadorId, TipoNavio tipo) {
		validarJogador(jogadorId);
		if (modo == ModoCapitaes.LOTE_ESCOLHA) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"No modo lote, escolha o capitão do seu lote junto com a embarcação");
		}
		if (tipo == null || !tipo.escolhaInicial()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"A escolha inicial deve ser escuna ou caravela");
		}
		TipoNavio existente = escolhas.get(jogadorId);
		if (existente != null) {
			if (existente == tipo) {
				return new ResultadoEscolha(false, true, false);
			}
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Escolha secreta de embarcação já registrada para " + jogadorId);
		}
		if (fase == Fase.REVELADA) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"A preparação já foi revelada; escolha não é mais aceita");
		}
		escolhas.put(jogadorId, tipo);
		boolean todosEscolheram = escolhas.size() == jogadores.size();
		if (todosEscolheram) {
			revelar();
		}
		return new ResultadoEscolha(true, false, todosEscolheram);
	}

	/**
	 * Escolha inicial completa: no modo lote exige o capitão do próprio lote; no
	 * sorteio direto delega para {@link #escolherNavio(String, TipoNavio)}.
	 */
	public synchronized ResultadoEscolha escolherInicial(String jogadorId, String capitaoId, TipoNavio tipo) {
		validarJogador(jogadorId);
		if (modo == ModoCapitaes.SORTEIO_DIRETO) {
			if (capitaoId != null && !capitaoId.isBlank()) {
				Capitao sorteado = capitaes.get(jogadorId);
				if (sorteado == null || !sorteado.id().equals(capitaoId.trim())) {
					throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
							"Capitão informado não é o sorteado para " + jogadorId);
				}
			}
			return escolherNavio(jogadorId, tipo);
		}
		if (tipo == null || !tipo.escolhaInicial()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"A escolha inicial deve ser escuna ou caravela");
		}
		if (capitaoId == null || capitaoId.isBlank()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Informe um capitão do seu lote");
		}
		Capitao escolhido = null;
		for (Capitao candidato : lotes.getOrDefault(jogadorId, List.of())) {
			if (candidato.id().equals(capitaoId.trim())) {
				escolhido = candidato;
				break;
			}
		}
		if (escolhido == null) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Capitão " + capitaoId + " não pertence ao lote de " + jogadorId);
		}
		TipoNavio existente = escolhas.get(jogadorId);
		if (existente != null) {
			Capitao atual = capitaes.get(jogadorId);
			if (existente == tipo && atual != null && atual.id().equals(escolhido.id())) {
				return new ResultadoEscolha(false, true, false);
			}
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Escolha inicial já registrada para " + jogadorId);
		}
		if (fase == Fase.REVELADA) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"A preparação já foi revelada; escolha não é mais aceita");
		}
		capitaes.put(jogadorId, escolhido);
		posicoes.put(jogadorId, new PosicaoInicial(escolhido.portoOrigem(),
				zonaDoPorto(escolhido.portoOrigem())));
		escolhas.put(jogadorId, tipo);
		List<Capitao> disponiveis = disponiveisSucessao.get(jogadorId);
		if (disponiveis != null) {
			String idEscolhido = escolhido.id();
			disponiveis.removeIf(capitao -> capitao.id().equals(idEscolhido));
		}
		boolean todosEscolheram = escolhas.size() == jogadores.size();
		if (todosEscolheram) {
			revelar();
		}
		return new ResultadoEscolha(true, false, todosEscolheram);
	}

	private void revelar() {
		for (String jogador : jogadores) {
			TipoNavio tipo = escolhas.get(jogador);
			navios.put(jogador, NaviosIniciais.criar("NAVIO-" + jogador, tipo, catalogo));
			ouro.put(jogador, OURO_INICIAL);
		}
		int indicePrimeiro = aleatoriedade.proximoInt(jogadores.size());
		if (indicePrimeiro < 0 || indicePrimeiro >= jogadores.size()) {
			throw new IllegalStateException("Índice sorteado fora do intervalo: " + indicePrimeiro);
		}
		primeiroJogador = jogadores.get(indicePrimeiro);
		sorteios.add(new Sorteio("PRIMEIRO_JOGADOR", jogadores, primeiroJogador,
				METODO_SORTEIO_PRIMEIRO_JOGADOR));
		fase = Fase.REVELADA;
	}

	public synchronized boolean revelada() {
		return fase == Fase.REVELADA;
	}

	public synchronized Fase fase() {
		return fase;
	}

	public synchronized List<String> jogadores() {
		return jogadores;
	}

	public synchronized List<String> zonas() {
		return zonas;
	}

	public synchronized List<String> portos() {
		return portos;
	}

	public synchronized List<String> jogadoresAguardando() {
		List<String> pendentes = new ArrayList<>();
		for (String jogador : jogadores) {
			if (!escolhas.containsKey(jogador)) {
				pendentes.add(jogador);
			}
		}
		return List.copyOf(pendentes);
	}

	public synchronized boolean aguardandoEscolha(String jogadorId) {
		validarJogador(jogadorId);
		return !revelada() && !escolhas.containsKey(jogadorId);
	}

	/** Decisão pendente apenas do próprio jogador que ainda não escolheu. */
	public synchronized Optional<ObjetoJson> decisaoPendenteJson(String jogadorId) {
		validarJogador(jogadorId);
		return Projecoes.atual().decisaoPendentePreparacao(acessoVisao(), jogadorId);
	}

	public synchronized VisaoPreparacao visaoPara(String jogadorId) {
		validarJogador(jogadorId);
		return Projecoes.atual().visaoPreparacao(acessoVisao(), jogadorId);
	}

	/**
	 * Visão somente-leitura do estado da preparação consumida pelas projeções da
	 * aplicação; não expõe operações mutáveis nem a instância da preparação.
	 */
	public synchronized AcessoVisao acessoVisao() {
		return new AcessoVisao(this);
	}

	private void validarJogador(String jogadorId) {
		if (jogadorId == null || !jogadores.contains(jogadorId)) {
			throw new RegraJogoException(RegraJogoException.JOGADOR_DESCONHECIDO,
					"Jogador não pertence à preparação: " + jogadorId);
		}
	}

	public synchronized Map<String, Ficha> demandaPorPorto() {
		return copiaOrdenada(demandaPorPorto);
	}

	public synchronized Map<String, Carta> modificacaoPorPorto() {
		return copiaOrdenada(modificacaoPorPorto);
	}

	public synchronized Map<String, Ficha> mercadorPorZona() {
		return copiaOrdenada(mercadorPorZona);
	}

	private static <K, V> Map<K, V> copiaOrdenada(Map<K, V> origem) {
		return Collections.unmodifiableMap(new LinkedHashMap<>(origem));
	}

	public synchronized List<Carta> missoesReveladas() {
		return List.copyOf(missoesReveladas);
	}

	/**
	 * Revela a próxima missão do baralho, mantendo-a na lista de missões
	 * expostas. Vazio quando o baralho não possui carta disponível.
	 */
	public synchronized Optional<Carta> revelarMissaoDoBaralho() {
		Optional<Carta> carta = comprarCarta(TipoCarta.MISSAO);
		carta.ifPresent(missoesReveladas::add);
		return carta;
	}

	public synchronized List<Ficha> demandasReserva() {
		return List.copyOf(baralhosFichas.get(TipoFicha.DEMANDA));
	}

	public synchronized List<Carta> modificacoesReserva() {
		return List.copyOf(baralhosCartas.get(TipoCarta.MODIFICACAO));
	}

	public synchronized int cartasRestantes(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		return baralhosCartas.getOrDefault(tipo, List.of()).size();
	}

	/**
	 * Compra (remove do topo) a próxima carta do baralho do tipo informado.
	 * Usado no início da rodada para o evento; vazio encerra a partida.
	 */
	public synchronized Optional<Carta> comprarCarta(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		List<Carta> deck = baralhosCartas.get(tipo);
		if (deck == null || deck.isEmpty()) {
			return Optional.empty();
		}
		Carta carta = deck.remove(0);
		if (tipo == TipoCarta.EVENTO) {
			eventosUtilizados.add(carta.id());
		}
		return Optional.of(carta);
	}

	/**
	 * Cartas de evento ainda não utilizadas (fora do descarte), usadas pela
	 * seleção manual do modo teste.
	 */
	public synchronized List<Carta> cartasEventoDisponiveis() {
		List<Carta> deck = baralhosCartas.getOrDefault(TipoCarta.EVENTO, List.of());
		List<Carta> disponiveis = new ArrayList<>(deck.size());
		for (Carta carta : deck) {
			if (!eventosUtilizados.contains(carta.id())) {
				disponiveis.add(carta);
			}
		}
		return List.copyOf(disponiveis);
	}

	/** Identificadores das cartas de evento já compradas/retiradas na partida. */
	public synchronized Set<String> eventosUtilizados() {
		return Set.copyOf(eventosUtilizados);
	}

	/**
	 * Retira do baralho uma carta específica do tipo informado (compra de arma
	 * especial). Vazio quando a carta não está disponível.
	 */
	public synchronized Optional<Carta> retirarCarta(TipoCarta tipo, String id) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		if (id == null || id.isBlank()) {
			return Optional.empty();
		}
		List<Carta> deck = baralhosCartas.get(tipo);
		if (deck == null) {
			return Optional.empty();
		}
		for (int i = 0; i < deck.size(); i++) {
			if (deck.get(i).id().equals(id)) {
				Carta carta = deck.remove(i);
				if (tipo == TipoCarta.EVENTO) {
					eventosUtilizados.add(carta.id());
				}
				return Optional.of(carta);
			}
		}
		return Optional.empty();
	}

	/** Retira uma carta de carga disponível no baralho ou no descarte. */
	public synchronized Optional<Carta> retirarCartaCargaDisponivel(String id) {
		Optional<Carta> carta = retirarCarta(TipoCarta.CARGA, id);
		if (carta.isPresent()) {
			return carta;
		}
		for (int i = 0; i < descarteCarga.size(); i++) {
			if (descarteCarga.get(i).id().equals(id)) {
				return Optional.of(descarteCarga.remove(i));
			}
		}
		return Optional.empty();
	}

	/** Devolve uma carta ao baralho do tipo informado (venda de arma especial). */
	public synchronized void devolverCarta(TipoCarta tipo, Carta carta) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Objects.requireNonNull(carta, "carta é obrigatória");
		baralhosCartas.computeIfAbsent(tipo, chave -> new ArrayList<>()).add(carta);
	}

	/** Espia as próximas cartas de carga sem removê-las do baralho. */
	public synchronized List<Carta> espiarCartasCarga(int quantidade) {
		if (quantidade <= 0) {
			return List.of();
		}
		List<Carta> deck = baralhosCartas.getOrDefault(TipoCarta.CARGA, List.of());
		if (deck.size() >= quantidade) {
			return List.copyOf(deck.subList(0, quantidade));
		}
		List<Carta> combinado = new ArrayList<>(deck);
		combinado.addAll(descarteCarga);
		int limite = Math.min(quantidade, combinado.size());
		return List.copyOf(combinado.subList(0, limite));
	}

	/**
	 * Compra a próxima carta de carga; quando o baralho acaba, embaralha o
	 * descarte disponível para formar um novo baralho (regras, seção 8.2).
	 */
	public synchronized Optional<Carta> comprarCartaCarga() {
		List<Carta> deck = baralhosCartas.get(TipoCarta.CARGA);
		if (deck == null) {
			return Optional.empty();
		}
		if (deck.isEmpty()) {
			if (descarteCarga.isEmpty()) {
				return Optional.empty();
			}
			deck.addAll(descarteCarga);
			descarteCarga.clear();
			aleatoriedade.embaralhar(deck);
		}
		return deck.isEmpty() ? Optional.empty() : Optional.of(deck.remove(0));
	}

	public synchronized void descartarCartaCarga(Carta carta) {
		if (carta != null) {
			descarteCarga.add(carta);
		}
	}

	public synchronized void descartarCartaRumor(Carta carta) {
		if (carta != null) {
			descarteRumor.add(carta);
		}
	}

	public synchronized int rumoresNoDescarte() {
		return descarteRumor.size();
	}

	public synchronized void descartarCartaGloria(Carta carta) {
		if (carta != null) {
			descarteGloria.add(carta);
		}
	}

	public synchronized int cartasGloriaNoDescarte() {
		return descarteGloria.size();
	}

	/** Retira uma carta de glória do descarte (ex.: recolha do capitão CAP-16). */
	public synchronized Optional<Carta> removerCartaGloriaDoDescarte(String cartaId) {
		if (cartaId == null || cartaId.isBlank()) {
			return Optional.empty();
		}
		for (int i = 0; i < descarteGloria.size(); i++) {
			if (descarteGloria.get(i).id().equals(cartaId.trim())) {
				return Optional.of(descarteGloria.remove(i));
			}
		}
		return Optional.empty();
	}

	public synchronized void descartarCartaEvento(Carta carta) {
		if (carta != null) {
			descarteEvento.add(carta);
		}
	}

	public synchronized int cartasEventoNoDescarte() {
		return descarteEvento.size();
	}

	/** Embaralha o descarte de glória de volta no baralho (efeito Novos truques). */
	public synchronized int embaralharDescarteGloria() {
		List<Carta> deck = baralhosCartas.computeIfAbsent(TipoCarta.GLORIA, chave -> new ArrayList<>());
		int quantidade = descarteGloria.size();
		if (quantidade == 0) {
			return 0;
		}
		deck.addAll(descarteGloria);
		descarteGloria.clear();
		aleatoriedade.embaralhar(deck);
		return quantidade;
	}

	/** Retira fichas de demanda ainda não usadas da reserva (usado pelo evento Praga). */
	public synchronized List<Ficha> retirarFichasDemandaReserva(int quantidade) {
		if (quantidade <= 0) {
			return List.of();
		}
		List<Ficha> reserva = baralhosFichas.get(TipoFicha.DEMANDA);
		if (reserva == null || reserva.size() < quantidade) {
			return List.of();
		}
		List<Ficha> retiradas = new ArrayList<>(quantidade);
		for (int i = 0; i < quantidade; i++) {
			retiradas.add(reserva.remove(0));
		}
		return List.copyOf(retiradas);
	}

	/** Devolve fichas de demanda sorteadas por evento à reserva, embaralhando-a. */
	public synchronized void devolverFichasDemandaReserva(List<Ficha> fichas) {
		if (fichas == null || fichas.isEmpty()) {
			return;
		}
		List<Ficha> reserva = baralhosFichas.computeIfAbsent(TipoFicha.DEMANDA, chave -> new ArrayList<>());
		reserva.addAll(fichas);
		aleatoriedade.embaralhar(reserva);
	}

	/** Devolve uma carta ao baralho do tipo informado e embaralha o baralho. */
	public synchronized void devolverCartaEmbaralhada(TipoCarta tipo, Carta carta) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Objects.requireNonNull(carta, "carta é obrigatória");
		List<Carta> deck = baralhosCartas.computeIfAbsent(tipo, chave -> new ArrayList<>());
		deck.add(carta);
		aleatoriedade.embaralhar(deck);
	}

	public synchronized int cartasCargaRestantes() {
		return baralhosCartas.getOrDefault(TipoCarta.CARGA, List.of()).size();
	}

	Aleatoriedade aleatoriedade() {
		return aleatoriedade;
	}

	public synchronized int cargaNoDescarte() {
		return descarteCarga.size();
	}

	/**
	 * Troca a ficha de demanda do porto por uma da reserva, devolvendo a antiga
	 * ao descarte de demandas. Vazio quando a reserva acabou; nesse caso o
	 * porto fica sem demanda (regra de esgotamento pendente, seção 19).
	 */
	public synchronized Optional<Ficha> trocarDemandaDoPorto(String portoId) {
		if (portoId == null || !portos.contains(portoId)) {
			throw new RegraJogoException(RegraJogoException.COMANDO_INVALIDO,
					"Porto desconhecido na preparação: " + portoId);
		}
		Ficha antiga = demandaPorPorto.get(portoId);
		List<Ficha> reserva = baralhosFichas.get(TipoFicha.DEMANDA);
		if (reserva == null || reserva.isEmpty()) {
			if (antiga != null) {
				demandaPorPorto.remove(portoId);
				descarteDemanda.add(antiga);
			}
			return Optional.empty();
		}
		Ficha nova = reserva.remove(0);
		demandaPorPorto.put(portoId, nova);
		if (antiga != null) {
			descarteDemanda.add(antiga);
		}
		return Optional.of(nova);
	}

	public synchronized void removerModificacaoDoPorto(String portoId) {
		if (portoId != null) {
			modificacaoPorPorto.remove(portoId);
		}
	}

	public synchronized int demandasNoDescarte() {
		return descarteDemanda.size();
	}

	/** Atualiza a embarcação atual do jogador (estaleiro, modificações). */
	public synchronized void substituirNavio(String jogadorId, Navio navio) {
		validarJogador(jogadorId);
		Objects.requireNonNull(navio, "navio é obrigatório");
		navios.put(jogadorId, navio);
	}

	/** Adiciona uma carta de glória à mão do jogador (conquistas das fases 07+). */
	public synchronized void adicionarCartaGloria(String jogadorId, Carta carta) {
		validarJogador(jogadorId);
		Objects.requireNonNull(carta, "carta de glória é obrigatória");
		List<Carta> mao = cartasGloria.computeIfAbsent(jogadorId, chave -> new ArrayList<>());
		mao.add(carta);
	}

	/**
	 * Distribui as cartas de glória iniciais do novo capitão (duas quando a
	 * habilidade {@code DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO} se aplica). Usado na
	 * sucessão.
	 */
	public synchronized List<Carta> adicionarCartasGloriaIniciais(String jogadorId) {
		validarJogador(jogadorId);
		int quantidade = quantidadeCartasGloriaIniciais(capitaes.get(jogadorId));
		List<Carta> adicionadas = new ArrayList<>(quantidade);
		for (int i = 0; i < quantidade; i++) {
			Optional<Carta> carta = comprarCarta(TipoCarta.GLORIA);
			if (carta.isEmpty()) {
				break;
			}
			adicionadas.add(carta.get());
		}
		if (!adicionadas.isEmpty()) {
			cartasGloria.computeIfAbsent(jogadorId, chave -> new ArrayList<>()).addAll(adicionadas);
		}
		return List.copyOf(adicionadas);
	}

	public static int quantidadeCartasGloriaIniciais(Capitao capitao) {
		if (capitao == null || capitao.habilidade() == null) {
			return 1;
		}
		HabilidadeCapitao habilidade = capitao.habilidade();
		if (!habilidade.efeitoProvisorioAplicavel()
				|| !HabilidadeCapitao.DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO.equals(habilidade.codigo())) {
			return 1;
		}
		return Math.max(1, habilidade.parametroInteiro("cartasGloriaIniciais", 2));
	}

	/** Remove todas as cartas de glória da mão, devolvendo-as para descarte ou saque. */
	public synchronized List<Carta> removerTodasCartasGloria(String jogadorId) {
		validarJogador(jogadorId);
		List<Carta> mao = cartasGloria.get(jogadorId);
		if (mao == null || mao.isEmpty()) {
			return List.of();
		}
		List<Carta> removidas = new ArrayList<>(mao);
		mao.clear();
		return List.copyOf(removidas);
	}

	/** Define o ouro inicial do novo capitão na sucessão. */
	public synchronized void definirOuroInicial(String jogadorId, int valor) {
		validarJogador(jogadorId);
		ouro.put(jogadorId, Math.max(0, valor));
	}

	public synchronized int fichasRestantes(TipoFicha tipo) {
		Objects.requireNonNull(tipo, "tipo de ficha é obrigatório");
		return baralhosFichas.getOrDefault(tipo, List.of()).size();
	}

	public synchronized Map<String, Capitao> capitaesPorJogador() {
		return copiaOrdenada(capitaes);
	}

	public synchronized Capitao capitao(String jogadorId) {
		validarJogador(jogadorId);
		return capitaes.get(jogadorId);
	}

	public synchronized Map<String, TipoNavio> escolhas() {
		return copiaOrdenada(escolhas);
	}

	public synchronized TipoNavio escolhaNavio(String jogadorId) {
		validarJogador(jogadorId);
		return escolhas.get(jogadorId);
	}

	public synchronized Map<String, Navio> naviosPorJogador() {
		return copiaOrdenada(navios);
	}

	public synchronized Navio navio(String jogadorId) {
		validarJogador(jogadorId);
		return navios.get(jogadorId);
	}

	public synchronized int ouro(String jogadorId) {
		validarJogador(jogadorId);
		return ouro.getOrDefault(jogadorId, 0);
	}

	public synchronized List<Carta> cartasGloria(String jogadorId) {
		validarJogador(jogadorId);
		return List.copyOf(cartasGloria.getOrDefault(jogadorId, List.of()));
	}

	public synchronized Optional<Carta> removerCartaGloria(String jogadorId, String cartaId) {
		validarJogador(jogadorId);
		if (cartaId == null || cartaId.isBlank()) {
			return Optional.empty();
		}
		List<Carta> mao = cartasGloria.get(jogadorId);
		if (mao == null) {
			return Optional.empty();
		}
		for (int i = 0; i < mao.size(); i++) {
			if (mao.get(i).id().equals(cartaId.trim())) {
				return Optional.of(mao.remove(i));
			}
		}
		return Optional.empty();
	}

	public synchronized PosicaoInicial posicao(String jogadorId) {
		validarJogador(jogadorId);
		return posicoes.get(jogadorId);
	}

	public synchronized int gloriaPublica(String jogadorId) {
		validarJogador(jogadorId);
		return gloriaPublica.getOrDefault(jogadorId, GLORIA_PUBLICA_INICIAL);
	}

	public synchronized String primeiroJogador() {
		return primeiroJogador;
	}

	public synchronized List<Sorteio> sorteios() {
		return List.copyOf(sorteios);
	}

	public Catalogo catalogo() {
		return catalogo;
	}

	/** Visão somente-leitura do estado da preparação consumida pelas projeções. */
	public static final class AcessoVisao {

		private final Preparacao preparacao;

		private AcessoVisao(Preparacao preparacao) {
			this.preparacao = preparacao;
		}

		public List<String> jogadores() {
			return preparacao.jogadores();
		}

		public List<String> zonas() {
			return preparacao.zonas();
		}

		public List<String> portos() {
			return preparacao.portos();
		}

		public String zonaDoPorto(String porto) {
			return preparacao.zonaDoPorto(porto);
		}

		public Fase fase() {
			return preparacao.fase();
		}

		public boolean revelada() {
			return preparacao.revelada();
		}

		public ModoCapitaes modo() {
			return preparacao.modo();
		}

		public boolean draftAtivo() {
			return preparacao.draftAtivo();
		}

		public int rodadaDraft() {
			return preparacao.rodadaDraft();
		}

		public int totalRodadasDraft() {
			return preparacao.totalRodadasDraft();
		}

		public String sentidoDraft() {
			return preparacao.sentidoDraft();
		}

		public boolean confirmouDraft(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.escolhasDraft.contains(jogadorId);
			}
		}

		public List<Capitao> maoDraft(String jogadorId) {
			synchronized (preparacao) {
				return List.copyOf(preparacao.maosDraft.getOrDefault(jogadorId, List.of()));
			}
		}

		public List<Capitao> reservaDraft(String jogadorId) {
			synchronized (preparacao) {
				return List.copyOf(preparacao.reservasDraft.getOrDefault(jogadorId, List.of()));
			}
		}

		public int totalCartasDraft() {
			synchronized (preparacao) {
				return preparacao.maosDraft.values().stream().mapToInt(List::size).sum();
			}
		}

		public Map<String, List<Capitao>> lotes() {
			synchronized (preparacao) {
				return copiaDeListas(preparacao.lotes);
			}
		}

		public List<Capitao> loteDe(String jogadorId) {
			synchronized (preparacao) {
				return List.copyOf(preparacao.lotes.getOrDefault(jogadorId, List.of()));
			}
		}

		public List<Capitao> disponiveisSucessao(String jogadorId) {
			synchronized (preparacao) {
				return List.copyOf(preparacao.disponiveisSucessao.getOrDefault(jogadorId, List.of()));
			}
		}

		public int capitaesReservaRestantes() {
			return preparacao.capitaesReservaRestantes();
		}

		public Capitao capitaoDe(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.capitaes.get(jogadorId);
			}
		}

		public PosicaoInicial posicaoDe(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.posicoes.get(jogadorId);
			}
		}

		public Navio navioDe(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.navios.get(jogadorId);
			}
		}

		public TipoNavio escolhaDe(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.escolhas.get(jogadorId);
			}
		}

		public int ouroDe(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.ouro.getOrDefault(jogadorId, 0);
			}
		}

		public List<Carta> cartasGloriaDe(String jogadorId) {
			synchronized (preparacao) {
				return List.copyOf(preparacao.cartasGloria.getOrDefault(jogadorId, List.of()));
			}
		}

		public int gloriaPublicaDe(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.gloriaPublica.getOrDefault(jogadorId, GLORIA_PUBLICA_INICIAL);
			}
		}

		public List<Sorteio> sorteios() {
			return preparacao.sorteios();
		}

		public String primeiroJogador() {
			return preparacao.primeiroJogador();
		}

		public List<Carta> missoesReveladas() {
			return preparacao.missoesReveladas();
		}

		public int fichasRestantes(TipoFicha tipo) {
			return preparacao.fichasRestantes(tipo);
		}

		public int cartasRestantes(TipoCarta tipo) {
			return preparacao.cartasRestantes(tipo);
		}

		public List<String> jogadoresAguardando() {
			return preparacao.jogadoresAguardando();
		}

		public boolean aguardandoEscolha(String jogadorId) {
			return preparacao.aguardandoEscolha(jogadorId);
		}

		public int capitaesRestantesNoLote(String jogadorId) {
			return preparacao.capitaesRestantesNoLote(jogadorId);
		}

		public Catalogo catalogo() {
			return preparacao.catalogo();
		}

		private static Map<String, List<Capitao>> copiaDeListas(Map<String, List<Capitao>> origem) {
			Map<String, List<Capitao>> copia = new LinkedHashMap<>();
			for (Map.Entry<String, List<Capitao>> entrada : origem.entrySet()) {
				copia.put(entrada.getKey(), List.copyOf(entrada.getValue()));
			}
			return Collections.unmodifiableMap(copia);
		}
	}
}
