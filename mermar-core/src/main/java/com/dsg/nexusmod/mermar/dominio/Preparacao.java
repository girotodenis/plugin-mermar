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

import com.dsg.nexusmod.mermar.dominio.efeito.capitao.CartasGloriaIniciaisHabilidade;
import com.dsg.nexusmod.mermar.dominio.efeito.capitao.RegistroHabilidadesCapitao;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.preparacao.Baralhos;
import com.dsg.nexusmod.mermar.dominio.preparacao.DraftCapitaes;
import com.dsg.nexusmod.mermar.dominio.preparacao.MesaInicial;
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
	public static final int TAMANHO_MAO_DRAFT = DraftCapitaes.TAMANHO_MAO_DRAFT;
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

	private final Baralhos baralhos;
	private final MesaInicial mesaInicial;
	private final DraftCapitaes draftCapitaes;

	private final Map<String, TipoNavio> escolhas = new LinkedHashMap<>();
	private final Map<String, Navio> navios = new LinkedHashMap<>();
	private final Map<String, List<Carta>> cartasGloria = new LinkedHashMap<>();
	private final Map<String, Integer> ouro = new LinkedHashMap<>();
	private final Map<String, PosicaoInicial> posicoes = new LinkedHashMap<>();
	private final Map<String, Integer> gloriaPublica = new LinkedHashMap<>();
	private final List<Sorteio> sorteios = new ArrayList<>();

	private Fase fase = Fase.ESCOLHA_NAVIO;
	private String primeiroJogador;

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
		boolean draftAtivoConfigurado = cardDrafting && this.modo == ModoCapitaes.LOTE_ESCOLHA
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
		this.baralhos = new Baralhos(catalogo, aleatoriedade);
		this.mesaInicial = distribuirMesa();
		this.draftCapitaes = sortearCapitaes(draftAtivoConfigurado);
		registrarPosicoesIniciais();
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

	private MesaInicial distribuirMesa() {
		exigirConteudo("fichas de demanda", baralhos.fichasRestantes(TipoFicha.DEMANDA), portos.size());
		exigirConteudo("modificações", baralhos.cartasRestantes(TipoCarta.MODIFICACAO), portos.size());
		exigirConteudo("fichas de mercador", baralhos.fichasRestantes(TipoFicha.MERCADOR), zonas.size());
		exigirConteudo("cartas de missão", baralhos.cartasRestantes(TipoCarta.MISSAO), MISSOES_REVELADAS);
		exigirConteudo("cartas de glória", baralhos.cartasRestantes(TipoCarta.GLORIA), jogadores.size());

		return new MesaInicial(baralhos, portos, zonas, MISSOES_REVELADAS);
	}

	private DraftCapitaes sortearCapitaes(boolean draftAtivoConfigurado) {
		List<Capitao> disponiveis = new ArrayList<>(catalogo.capitaes());
		exigirConteudo("capitães", disponiveis.size(), jogadores.size());
		aleatoriedade.embaralhar(disponiveis);
		return DraftCapitaes.distribuir(jogadores, disponiveis, modo, draftAtivoConfigurado,
				this::validarCapitaoNoMapaConfirmado);
	}

	private void registrarPosicoesIniciais() {
		for (Map.Entry<String, Capitao> entrada : draftCapitaes.capitaesPorJogador().entrySet()) {
			Capitao capitao = entrada.getValue();
			posicoes.put(entrada.getKey(),
					new PosicaoInicial(capitao.portoOrigem(), zonaDoPorto(capitao.portoOrigem())));
		}
	}

	public synchronized ModoCapitaes modo() {
		return modo;
	}

	public synchronized boolean draftAtivo() {
		return draftCapitaes.draftAtivo();
	}

	public synchronized int rodadaDraft() {
		return draftCapitaes.rodadaDraft();
	}

	public synchronized int totalRodadasDraft() {
		return draftCapitaes.totalRodadasDraft();
	}

	public synchronized String sentidoDraft() {
		return draftCapitaes.sentidoDraft();
	}

	public synchronized boolean draftPendentePara(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.draftPendentePara(jogadorId);
	}

	public synchronized boolean draftConfirmadoPor(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.draftConfirmadoPor(jogadorId);
	}

	public synchronized List<Capitao> maoDraft(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.maoDraft(jogadorId);
	}

	public synchronized List<Capitao> reservaDraft(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.reservaDraft(jogadorId);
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
		return draftCapitaes.primeiraCartaDraft(jogadorId);
	}

	/** Confirma a carta escolhida pelo jogador e executa passagem ou finalização automáticas. */
	public synchronized boolean escolherCapitaoDraft(String jogadorId, String capitaoId) {
		validarJogador(jogadorId);
		return draftCapitaes.escolherCapitaoDraft(jogadorId, capitaoId);
	}

	public synchronized List<Capitao> loteDe(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.loteDe(jogadorId);
	}

	public synchronized int capitaesRestantesNoLote(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.capitaesRestantesNoLote(jogadorId);
	}

	public synchronized boolean temCapitaoNoLote(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.temCapitaoNoLote(jogadorId);
	}

	public synchronized List<Capitao> capitaesDisponiveisSucessao(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.capitaesDisponiveisSucessao(jogadorId);
	}

	/** Retira do lote do jogador o capitão escolhido para sucessão. */
	public synchronized Optional<Capitao> escolherCapitaoSucessor(String jogadorId, String capitaoId) {
		validarJogador(jogadorId);
		return draftCapitaes.escolherCapitaoSucessor(jogadorId, capitaoId);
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
		return draftCapitaes.capitaesReservaRestantes();
	}

	public synchronized boolean temCapitaoReserva() {
		return draftCapitaes.temCapitaoReserva();
	}

	public synchronized Optional<Capitao> retirarCapitaoReserva() {
		return draftCapitaes.retirarCapitaoReserva();
	}

	public synchronized void devolverCapitaoReserva(Capitao capitao) {
		draftCapitaes.devolverCapitaoReserva(capitao);
	}

	/** Substitui o capitão do jogador e sua posição de origem na sucessão. */
	public synchronized void definirCapitao(String jogadorId, Capitao capitao) {
		validarJogador(jogadorId);
		Objects.requireNonNull(capitao, "capitão é obrigatório");
		validarCapitaoNoMapaConfirmado(capitao);
		draftCapitaes.definirCapitao(jogadorId, capitao);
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
				Capitao sorteado = draftCapitaes.capitao(jogadorId);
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
		for (Capitao candidato : draftCapitaes.loteDe(jogadorId)) {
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
			Capitao atual = draftCapitaes.capitao(jogadorId);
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
		draftCapitaes.definirCapitao(jogadorId, escolhido);
		posicoes.put(jogadorId, new PosicaoInicial(escolhido.portoOrigem(),
				zonaDoPorto(escolhido.portoOrigem())));
		escolhas.put(jogadorId, tipo);
		draftCapitaes.removerDisponivelSucessao(jogadorId, escolhido.id());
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
		return mesaInicial.demandaPorPorto();
	}

	public synchronized Map<String, Carta> modificacaoPorPorto() {
		return mesaInicial.modificacaoPorPorto();
	}

	public synchronized Map<String, Ficha> mercadorPorZona() {
		return mesaInicial.mercadorPorZona();
	}

	private static <K, V> Map<K, V> copiaOrdenada(Map<K, V> origem) {
		return Collections.unmodifiableMap(new LinkedHashMap<>(origem));
	}

	public synchronized List<Carta> missoesReveladas() {
		return mesaInicial.missoesReveladas();
	}

	/**
	 * Revela a próxima missão do baralho, mantendo-a na lista de missões
	 * expostas. Vazio quando o baralho não possui carta disponível.
	 */
	public synchronized Optional<Carta> revelarMissaoDoBaralho() {
		return mesaInicial.revelarMissao(baralhos);
	}

	public synchronized List<Ficha> demandasReserva() {
		return baralhos.demandasReserva();
	}

	public synchronized List<Carta> modificacoesReserva() {
		return baralhos.modificacoesReserva();
	}

	public synchronized int cartasRestantes(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		return baralhos.cartasRestantes(tipo);
	}

	public synchronized boolean cartaDisponivel(TipoCarta tipo, String id) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		return baralhos.cartaDisponivel(tipo, id);
	}

	/**
	 * Compra (remove do topo) a próxima carta do baralho do tipo informado.
	 * Usado no início da rodada para o evento; vazio encerra a partida.
	 */
	public synchronized Optional<Carta> comprarCarta(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		return baralhos.comprarCarta(tipo);
	}

	/** Compra recompondo o monte a partir do descarte quando informado. */
	public synchronized Optional<Carta> comprarCartaRecompondoDescarte(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		return baralhos.comprarCartaRecompondoDescarte(tipo);
	}

	/**
	 * Cartas de evento ainda não utilizadas (fora do descarte), usadas pela
	 * seleção manual do modo teste.
	 */
	public synchronized List<Carta> cartasEventoDisponiveis() {
		return baralhos.cartasEventoDisponiveis();
	}

	/** Identificadores das cartas de evento já compradas/retiradas na partida. */
	public synchronized Set<String> eventosUtilizados() {
		return baralhos.eventosUtilizados();
	}

	/**
	 * Retira do baralho uma carta específica do tipo informado (compra de arma
	 * especial). Vazio quando a carta não está disponível.
	 */
	public synchronized Optional<Carta> retirarCarta(TipoCarta tipo, String id) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		return baralhos.retirarCarta(tipo, id);
	}

	/** Retira uma carta de carga disponível no baralho ou no descarte. */
	public synchronized Optional<Carta> retirarCartaCargaDisponivel(String id) {
		return baralhos.retirarCartaCargaDisponivel(id);
	}

	/** Devolve uma carta ao baralho do tipo informado (venda de arma especial). */
	public synchronized void devolverCarta(TipoCarta tipo, Carta carta) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Objects.requireNonNull(carta, "carta é obrigatória");
		baralhos.devolverCarta(tipo, carta);
	}

	/** Espia as próximas cartas de carga sem removê-las do baralho. */
	public synchronized List<Carta> espiarCartasCarga(int quantidade) {
		return baralhos.espiarCartasCarga(quantidade);
	}

	/**
	 * Compra a próxima carta de carga; quando o baralho acaba, embaralha o
	 * descarte disponível para formar um novo baralho (regras, seção 8.2).
	 */
	public synchronized Optional<Carta> comprarCartaCarga() {
		return baralhos.comprarCartaCarga();
	}

	public synchronized void descartarCartaCarga(Carta carta) {
		baralhos.descartarCarta(TipoCarta.CARGA, carta);
	}

	public synchronized void descartarCartaRumor(Carta carta) {
		baralhos.descartarCarta(TipoCarta.RUMOR, carta);
	}

	public synchronized int rumoresNoDescarte() {
		return baralhos.cartasNoDescarte(TipoCarta.RUMOR);
	}

	public synchronized void descartarCartaGloria(Carta carta) {
		baralhos.descartarCarta(TipoCarta.GLORIA, carta);
	}

	public synchronized int cartasGloriaNoDescarte() {
		return baralhos.cartasNoDescarte(TipoCarta.GLORIA);
	}

	/** Retira uma carta de glória do descarte (ex.: recolha do capitão CAP-16). */
	public synchronized Optional<Carta> removerCartaGloriaDoDescarte(String cartaId) {
		return baralhos.removerCartaGloriaDoDescarte(cartaId);
	}

	public synchronized void descartarCartaEvento(Carta carta) {
		baralhos.descartarCarta(TipoCarta.EVENTO, carta);
	}

	public synchronized int cartasEventoNoDescarte() {
		return baralhos.cartasNoDescarte(TipoCarta.EVENTO);
	}

	/** Embaralha o descarte de glória de volta no baralho (efeito Novos truques). */
	public synchronized int embaralharDescarteGloria() {
		return baralhos.embaralharDescarteGloria();
	}

	/** Move o descarte de eventos de volta ao monte e embaralha. */
	public synchronized int embaralharDescarteEvento() {
		return baralhos.embaralharDescarteEvento();
	}

	/** Retira fichas de demanda ainda não usadas da reserva (usado pelo evento Praga). */
	public synchronized List<Ficha> retirarFichasDemandaReserva(int quantidade) {
		return baralhos.retirarFichasDemandaReserva(quantidade);
	}

	/** Devolve fichas de demanda sorteadas por evento à reserva, embaralhando-a. */
	public synchronized void devolverFichasDemandaReserva(List<Ficha> fichas) {
		baralhos.devolverFichasDemandaReserva(fichas);
	}

	/** Devolve uma carta ao baralho do tipo informado e embaralha o baralho. */
	public synchronized void devolverCartaEmbaralhada(TipoCarta tipo, Carta carta) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Objects.requireNonNull(carta, "carta é obrigatória");
		baralhos.devolverCartaEmbaralhada(tipo, carta);
	}

	public synchronized int cartasCargaRestantes() {
		return baralhos.cartasRestantes(TipoCarta.CARGA);
	}

	Aleatoriedade aleatoriedade() {
		return aleatoriedade;
	}

	public synchronized int cargaNoDescarte() {
		return baralhos.cartasNoDescarte(TipoCarta.CARGA);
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
		return mesaInicial.trocarDemandaDoPorto(portoId, baralhos);
	}

	public synchronized void removerModificacaoDoPorto(String portoId) {
		mesaInicial.removerModificacaoDoPorto(portoId);
	}

	public synchronized int demandasNoDescarte() {
		return baralhos.fichasNoDescarte(TipoFicha.DEMANDA);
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
		int quantidade = quantidadeCartasGloriaIniciais(draftCapitaes.capitao(jogadorId));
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
		if (!habilidade.efeitoProvisorioAplicavel()) {
			return 1;
		}
		return RegistroHabilidadesCapitao.PADRAO
				.capacidade(habilidade.codigo(), CartasGloriaIniciaisHabilidade.class)
				.map(estrategia -> estrategia.cartasGloriaIniciais(habilidade))
				.orElse(1);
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
		return baralhos.fichasRestantes(tipo);
	}

	public synchronized Map<String, Capitao> capitaesPorJogador() {
		return draftCapitaes.capitaesPorJogador();
	}

	public synchronized Capitao capitao(String jogadorId) {
		validarJogador(jogadorId);
		return draftCapitaes.capitao(jogadorId);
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
				return preparacao.draftCapitaes.draftConfirmadoPor(jogadorId);
			}
		}

		public List<Capitao> maoDraft(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.draftCapitaes.maoDraft(jogadorId);
			}
		}

		public List<Capitao> reservaDraft(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.draftCapitaes.reservaDraft(jogadorId);
			}
		}

		public int totalCartasDraft() {
			synchronized (preparacao) {
				return preparacao.draftCapitaes.totalCartasDraft();
			}
		}

		public Map<String, List<Capitao>> lotes() {
			synchronized (preparacao) {
				return preparacao.draftCapitaes.lotes();
			}
		}

		public List<Capitao> loteDe(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.draftCapitaes.loteDe(jogadorId);
			}
		}

		public List<Capitao> disponiveisSucessao(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.draftCapitaes.capitaesDisponiveisSucessao(jogadorId);
			}
		}

		public int capitaesReservaRestantes() {
			return preparacao.capitaesReservaRestantes();
		}

		public Capitao capitaoDe(String jogadorId) {
			synchronized (preparacao) {
				return preparacao.draftCapitaes.capitao(jogadorId);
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
	}
}
