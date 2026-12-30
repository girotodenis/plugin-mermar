package com.dsg.nexusmod.mermar.dominio.preparacao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoFicha;

/**
 * Montes, descartes e reservas de fichas usados na preparação da partida.
 * Uso interno de {@code Preparacao}, sempre sob o lock da preparação; as
 * consultas retornam cópias imutáveis e as operações preservam a ordem de
 * consumo de {@link Aleatoriedade}.
 */
public final class Baralhos {

	private final Aleatoriedade aleatoriedade;
	private final Map<TipoCarta, Baralho<Carta>> cartas = new LinkedHashMap<>();
	private final Map<TipoFicha, Baralho<Ficha>> fichas = new LinkedHashMap<>();
	private final Set<String> eventosUtilizados = new LinkedHashSet<>();

	/**
	 * Cria os baralhos de todos os tipos de carta e ficha do catálogo, cada um
	 * carregado e embaralhado pela aleatoriedade informada.
	 *
	 * @param catalogo catálogo de cartas e fichas, obrigatório
	 * @param aleatoriedade fonte de embaralhamento determinística, obrigatória
	 * @throws NullPointerException se algum argumento for nulo
	 */
	public Baralhos(Catalogo catalogo, Aleatoriedade aleatoriedade) {
		this.aleatoriedade = Objects.requireNonNull(aleatoriedade, "aleatoriedade é obrigatória");
		Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		for (TipoCarta tipo : TipoCarta.values()) {
			Baralho<Carta> baralho = new Baralho<>();
			baralho.carregar(catalogo.cartas(tipo), aleatoriedade);
			cartas.put(tipo, baralho);
		}
		for (TipoFicha tipo : TipoFicha.values()) {
			Baralho<Ficha> baralho = new Baralho<>();
			baralho.carregar(catalogo.fichas(tipo), aleatoriedade);
			fichas.put(tipo, baralho);
		}
	}

	/**
	 * Quantidade de cartas restantes no monte do tipo informado.
	 *
	 * @param tipo tipo de carta, obrigatório
	 * @return tamanho do monte (zero se o baralho não existir)
	 */
	public int cartasRestantes(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Baralho<Carta> baralho = cartas.get(tipo);
		return baralho == null ? 0 : baralho.tamanhoMonte();
	}

	/** Informa se uma cópia específica da carta ainda está no monte. */
	public boolean cartaDisponivel(TipoCarta tipo, String id) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		if (id == null || id.isBlank()) {
			return false;
		}
		Baralho<Carta> baralho = cartas.get(tipo);
		return baralho != null && baralho.copiaMonte().stream()
				.anyMatch(carta -> id.equals(carta.id()));
	}

	/**
	 * Quantidade de fichas restantes no monte do tipo informado.
	 *
	 * @param tipo tipo de ficha, obrigatório
	 * @return tamanho do monte (zero se a reserva não existir)
	 */
	public int fichasRestantes(TipoFicha tipo) {
		Objects.requireNonNull(tipo, "tipo de ficha é obrigatório");
		Baralho<Ficha> baralho = fichas.get(tipo);
		return baralho == null ? 0 : baralho.tamanhoMonte();
	}

	/**
	 * Quantidade de cartas no descarte do tipo informado.
	 *
	 * @param tipo tipo de carta, obrigatório
	 * @return tamanho do descarte
	 */
	public int cartasNoDescarte(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Baralho<Carta> baralho = cartas.get(tipo);
		return baralho == null ? 0 : baralho.tamanhoDescarte();
	}

	/**
	 * Quantidade de fichas no descarte do tipo informado.
	 *
	 * @param tipo tipo de ficha, obrigatório
	 * @return tamanho do descarte
	 */
	public int fichasNoDescarte(TipoFicha tipo) {
		Objects.requireNonNull(tipo, "tipo de ficha é obrigatório");
		Baralho<Ficha> baralho = fichas.get(tipo);
		return baralho == null ? 0 : baralho.tamanhoDescarte();
	}

	/**
	 * Cópia imutável do monte de reserva de fichas de demanda.
	 *
	 * @return cartas da reserva de demanda na ordem atual
	 */
	public List<Ficha> demandasReserva() {
		Baralho<Ficha> baralho = fichas.get(TipoFicha.DEMANDA);
		return baralho == null ? List.of() : baralho.copiaMonte();
	}

	/**
	 * Cópia imutável do monte de reserva de cartas de modificação.
	 *
	 * @return cartas da reserva de modificações na ordem atual
	 */
	public List<Carta> modificacoesReserva() {
		Baralho<Carta> baralho = cartas.get(TipoCarta.MODIFICACAO);
		return baralho == null ? List.of() : baralho.copiaMonte();
	}

	/** Compra (remove do topo) a próxima carta do baralho do tipo informado. */
	public Optional<Carta> comprarCarta(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Baralho<Carta> baralho = cartas.get(tipo);
		if (baralho == null) {
			return Optional.empty();
		}
		Optional<Carta> carta = baralho.comprar();
		if (carta.isPresent() && tipo == TipoCarta.EVENTO) {
			eventosUtilizados.add(carta.get().id());
		}
		return carta;
	}

	/** Compra uma carta recompondo o monte a partir do descarte quando informado. */
	public Optional<Carta> comprarCartaRecompondoDescarte(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Baralho<Carta> baralho = cartas.get(tipo);
		if (baralho == null) {
			return Optional.empty();
		}
		Optional<Carta> carta = baralho.comprarRecompondoDescarte(aleatoriedade);
		if (carta.isPresent() && tipo == TipoCarta.EVENTO) {
			eventosUtilizados.add(carta.get().id());
		}
		return carta;
	}

	/** Retira do topo do monte de cartas (usado pela distribuição da mesa). */
	public Carta retirarCartaDoTopo(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		return cartas.get(tipo).retirarDoTopo();
	}

	/** Retira do topo do monte de fichas (usado pela distribuição da mesa). */
	public Ficha retirarFichaDoTopo(TipoFicha tipo) {
		Objects.requireNonNull(tipo, "tipo de ficha é obrigatório");
		return fichas.get(tipo).retirarDoTopo();
	}

	/** Retira do baralho uma carta específica do tipo informado. */
	public Optional<Carta> retirarCarta(TipoCarta tipo, String id) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		if (id == null || id.isBlank()) {
			return Optional.empty();
		}
		Baralho<Carta> baralho = cartas.get(tipo);
		if (baralho == null) {
			return Optional.empty();
		}
		Optional<Carta> carta = baralho.retirar(candidata -> candidata.id().equals(id));
		if (carta.isPresent() && tipo == TipoCarta.EVENTO) {
			eventosUtilizados.add(carta.get().id());
		}
		return carta;
	}

	/** Retira uma carta de carga disponível no baralho ou no descarte. */
	public Optional<Carta> retirarCartaCargaDisponivel(String id) {
		Optional<Carta> carta = retirarCarta(TipoCarta.CARGA, id);
		if (carta.isPresent()) {
			return carta;
		}
		Baralho<Carta> baralho = cartas.get(TipoCarta.CARGA);
		if (baralho == null) {
			return Optional.empty();
		}
		return baralho.retirarDoDescarte(candidata -> candidata.id().equals(id));
	}

	/** Devolve uma carta ao baralho do tipo informado sem embaralhar. */
	public void devolverCarta(TipoCarta tipo, Carta carta) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Objects.requireNonNull(carta, "carta é obrigatória");
		cartas.computeIfAbsent(tipo, chave -> new Baralho<>()).devolver(carta);
	}

	/** Devolve uma carta ao baralho do tipo informado e embaralha o baralho. */
	public void devolverCartaEmbaralhada(TipoCarta tipo, Carta carta) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		Objects.requireNonNull(carta, "carta é obrigatória");
		cartas.computeIfAbsent(tipo, chave -> new Baralho<>())
				.devolverEmbaralhando(carta, aleatoriedade);
	}

	public void descartarCarta(TipoCarta tipo, Carta carta) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		if (carta == null) {
			return;
		}
		cartas.computeIfAbsent(tipo, chave -> new Baralho<>()).descartar(carta);
	}

	/** Espia as próximas cartas de carga sem removê-las do baralho. */
	public List<Carta> espiarCartasCarga(int quantidade) {
		if (quantidade <= 0) {
			return List.of();
		}
		Baralho<Carta> baralho = cartas.get(TipoCarta.CARGA);
		if (baralho == null) {
			return List.of();
		}
		return baralho.espiarCombinado(quantidade);
	}

	/**
	 * Compra a próxima carta de carga; quando o baralho acaba, embaralha o
	 * descarte disponível para formar um novo baralho (regras, seção 8.2).
	 */
	public Optional<Carta> comprarCartaCarga() {
		Baralho<Carta> baralho = cartas.get(TipoCarta.CARGA);
		if (baralho == null) {
			return Optional.empty();
		}
		return baralho.comprarRecompondoDescarte(aleatoriedade);
	}

	/** Retira uma carta de glória do descarte (ex.: recolha do capitão CAP-16). */
	public Optional<Carta> removerCartaGloriaDoDescarte(String cartaId) {
		if (cartaId == null || cartaId.isBlank()) {
			return Optional.empty();
		}
		Baralho<Carta> baralho = cartas.get(TipoCarta.GLORIA);
		if (baralho == null) {
			return Optional.empty();
		}
		return baralho.retirarDoDescarte(carta -> carta.id().equals(cartaId.trim()));
	}

	/** Embaralha o descarte de glória de volta no baralho (efeito Novos truques). */
	public int embaralharDescarteGloria() {
		Baralho<Carta> baralho = cartas.computeIfAbsent(TipoCarta.GLORIA, chave -> new Baralho<>());
		int quantidade = baralho.tamanhoDescarte();
		if (quantidade == 0) {
			return 0;
		}
		baralho.moverDescarteParaMonte();
		baralho.embaralhar(aleatoriedade);
		return quantidade;
	}

	/** Move o descarte de eventos de volta ao monte e embaralha. */
	public int embaralharDescarteEvento() {
		Baralho<Carta> baralho = cartas.computeIfAbsent(TipoCarta.EVENTO, chave -> new Baralho<>());
		int quantidade = baralho.tamanhoDescarte();
		if (quantidade == 0) {
			return 0;
		}
		baralho.moverDescarteParaMonte();
		baralho.embaralhar(aleatoriedade);
		eventosUtilizados.clear();
		return quantidade;
	}

	/** Cartas de evento ainda não utilizadas no baralho. */
	public List<Carta> cartasEventoDisponiveis() {
		Baralho<Carta> baralho = cartas.get(TipoCarta.EVENTO);
		if (baralho == null) {
			return List.of();
		}
		List<Carta> disponiveis = new ArrayList<>();
		for (Carta carta : baralho.copiaMonte()) {
			if (!eventosUtilizados.contains(carta.id())) {
				disponiveis.add(carta);
			}
		}
		return List.copyOf(disponiveis);
	}

	/** Identificadores das cartas de evento já compradas/retiradas na partida. */
	public Set<String> eventosUtilizados() {
		return Set.copyOf(eventosUtilizados);
	}

	/** Retira fichas de demanda ainda não usadas da reserva (evento Praga). */
	public List<Ficha> retirarFichasDemandaReserva(int quantidade) {
		if (quantidade <= 0) {
			return List.of();
		}
		Baralho<Ficha> reserva = fichas.get(TipoFicha.DEMANDA);
		if (reserva == null || reserva.tamanhoMonte() < quantidade) {
			return List.of();
		}
		List<Ficha> retiradas = new ArrayList<>(quantidade);
		for (int i = 0; i < quantidade; i++) {
			retiradas.add(reserva.retirarDoTopo());
		}
		return List.copyOf(retiradas);
	}

	/** Devolve fichas de demanda sorteadas por evento à reserva, embaralhando-a. */
	public void devolverFichasDemandaReserva(List<Ficha> fichas) {
		if (fichas == null || fichas.isEmpty()) {
			return;
		}
		Baralho<Ficha> reserva = this.fichas.computeIfAbsent(TipoFicha.DEMANDA, chave -> new Baralho<>());
		reserva.devolverTodos(fichas);
		reserva.embaralhar(aleatoriedade);
	}

	/**
	 * Troca a ficha de demanda antiga por uma da reserva, enviando a antiga ao
	 * descarte de demandas; vazio quando a reserva acabou.
	 */
	public Optional<Ficha> trocarDemanda(Ficha antiga) {
		Baralho<Ficha> demanda = fichas.computeIfAbsent(TipoFicha.DEMANDA, chave -> new Baralho<>());
		if (demanda.monteVazio()) {
			if (antiga != null) {
				demanda.descartar(antiga);
			}
			return Optional.empty();
		}
		Ficha nova = demanda.retirarDoTopo();
		if (antiga != null) {
			demanda.descartar(antiga);
		}
		return Optional.of(nova);
	}

	private static final class Baralho<T> {

		private final List<T> monte = new ArrayList<>();
		private final List<T> descarte = new ArrayList<>();

		private void carregar(List<T> origem, Aleatoriedade aleatoriedade) {
			monte.clear();
			monte.addAll(origem);
			aleatoriedade.embaralhar(monte);
		}

		private int tamanhoMonte() {
			return monte.size();
		}

		private int tamanhoDescarte() {
			return descarte.size();
		}

		private boolean monteVazio() {
			return monte.isEmpty();
		}

		private List<T> copiaMonte() {
			return List.copyOf(monte);
		}

		private T retirarDoTopo() {
			return monte.remove(0);
		}

		private Optional<T> comprar() {
			return monte.isEmpty() ? Optional.empty() : Optional.of(monte.remove(0));
		}

		private Optional<T> comprarRecompondoDescarte(Aleatoriedade aleatoriedade) {
			if (monte.isEmpty()) {
				if (descarte.isEmpty()) {
					return Optional.empty();
				}
				monte.addAll(descarte);
				descarte.clear();
				aleatoriedade.embaralhar(monte);
			}
			return Optional.of(monte.remove(0));
		}

		private Optional<T> retirar(Predicate<T> condicao) {
			for (int i = 0; i < monte.size(); i++) {
				if (condicao.test(monte.get(i))) {
					return Optional.of(monte.remove(i));
				}
			}
			return Optional.empty();
		}

		private Optional<T> retirarDoDescarte(Predicate<T> condicao) {
			for (int i = 0; i < descarte.size(); i++) {
				if (condicao.test(descarte.get(i))) {
					return Optional.of(descarte.remove(i));
				}
			}
			return Optional.empty();
		}

		private void devolver(T item) {
			monte.add(item);
		}

		private void devolverEmbaralhando(T item, Aleatoriedade aleatoriedade) {
			monte.add(item);
			aleatoriedade.embaralhar(monte);
		}

		private void devolverTodos(List<T> itens) {
			monte.addAll(itens);
		}

		private void descartar(T item) {
			descarte.add(item);
		}

		private void moverDescarteParaMonte() {
			monte.addAll(descarte);
			descarte.clear();
		}

		private void embaralhar(Aleatoriedade aleatoriedade) {
			aleatoriedade.embaralhar(monte);
		}

		private List<T> espiarCombinado(int quantidade) {
			if (monte.size() >= quantidade) {
				return List.copyOf(monte.subList(0, quantidade));
			}
			List<T> combinado = new ArrayList<>(monte);
			combinado.addAll(descarte);
			int limite = Math.min(quantidade, combinado.size());
			return List.copyOf(combinado.subList(0, limite));
		}
	}
}
