package com.dsg.nexusmod.mermar.dominio;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Modelo imutável dos catálogos do jogo base. Não lê XML nem recursos e não
 * registra log: um consumidor independente fornece os dados por
 * {@link #de(Dados)}; o adaptador de recursos ({@code CatalogoXml}) carrega e
 * valida os arquivos XML e entrega um {@link Dados}. Nesta fase os recursos
 * oficiais contêm apenas exemplos marcados com {@code data-placeholder="true"}
 * e as quantidades oficiais do manual; cada item faltante é gerado como
 * placeholder identificado, sem inventar conteúdo.
 */
public final class Catalogo {

	private final int quantidadeOficialCapitaes;
	private final int quantidadeOficialNavios;
	private final List<Capitao> capitaes;
	private final List<Navio> navios;
	private final List<Carta> cartas;
	private final List<Ficha> fichas;
	private final Map<TipoCarta, Integer> quantidadesOficiaisCartas;
	private final Map<TipoFicha, Integer> quantidadesOficiaisFichas;
	private final Map<String, String> mercadoriaPorCarta;
	private final Map<String, TipoModificacao> modificacaoPorCarta;
	private final Map<String, String> mercadoriaPorFicha;
	private final MapaCatalogo mapa;

	/**
	 * Dados já validados para construir o catálogo. O consumidor independente
	 * pode fornecê-los programaticamente sem XML nem ClassLoader.
	 */
	public record Dados(int quantidadeOficialCapitaes, int quantidadeOficialNavios, List<Capitao> capitaes,
			List<Navio> navios, List<Carta> cartas, List<Ficha> fichas,
			Map<TipoCarta, Integer> quantidadesOficiaisCartas, Map<TipoFicha, Integer> quantidadesOficiaisFichas,
			Map<String, String> mercadoriaPorCarta, Map<String, TipoModificacao> modificacaoPorCarta,
			Map<String, String> mercadoriaPorFicha, MapaCatalogo mapa) {

		public Dados {
			if (quantidadeOficialCapitaes < 0 || quantidadeOficialNavios < 0) {
				throw new IllegalArgumentException("quantidades oficiais não podem ser negativas");
			}
			capitaes = List.copyOf(Objects.requireNonNull(capitaes, "capitães são obrigatórios"));
			navios = List.copyOf(Objects.requireNonNull(navios, "navios são obrigatórios"));
			cartas = List.copyOf(Objects.requireNonNull(cartas, "cartas são obrigatórias"));
			fichas = List.copyOf(Objects.requireNonNull(fichas, "fichas são obrigatórias"));
			quantidadesOficiaisCartas = Map.copyOf(Objects.requireNonNull(quantidadesOficiaisCartas,
					"quantidades oficiais de cartas são obrigatórias"));
			quantidadesOficiaisFichas = Map.copyOf(Objects.requireNonNull(quantidadesOficiaisFichas,
					"quantidades oficiais de fichas são obrigatórias"));
			mercadoriaPorCarta = Map.copyOf(Objects.requireNonNull(mercadoriaPorCarta,
					"mercadorias por carta são obrigatórias"));
			modificacaoPorCarta = Map.copyOf(Objects.requireNonNull(modificacaoPorCarta,
					"modificações por carta são obrigatórias"));
			mercadoriaPorFicha = Map.copyOf(Objects.requireNonNull(mercadoriaPorFicha,
					"mercadorias por ficha são obrigatórias"));
			mapa = Objects.requireNonNull(mapa, "mapa é obrigatório");
		}
	}

	private Catalogo(Dados dados) {
		this.quantidadeOficialCapitaes = dados.quantidadeOficialCapitaes();
		this.quantidadeOficialNavios = dados.quantidadeOficialNavios();
		this.capitaes = dados.capitaes();
		this.navios = dados.navios();
		this.cartas = dados.cartas();
		this.fichas = dados.fichas();
		this.quantidadesOficiaisCartas = dados.quantidadesOficiaisCartas();
		this.quantidadesOficiaisFichas = dados.quantidadesOficiaisFichas();
		this.mercadoriaPorCarta = dados.mercadoriaPorCarta();
		this.modificacaoPorCarta = dados.modificacaoPorCarta();
		this.mercadoriaPorFicha = dados.mercadoriaPorFicha();
		this.mapa = dados.mapa();
	}

	/** Cria o modelo a partir de dados já carregados/validados pelo adaptador. */
	public static Catalogo de(Dados dados) {
		return new Catalogo(Objects.requireNonNull(dados, "dados do catálogo são obrigatórios"));
	}

	/** Dados completos já validados; permite a um adaptador/cliente reconstruir o modelo. */
	public Dados dados() {
		return new Dados(quantidadeOficialCapitaes, quantidadeOficialNavios, capitaes, navios, cartas, fichas,
				quantidadesOficiaisCartas, quantidadesOficiaisFichas, mercadoriaPorCarta, modificacaoPorCarta,
				mercadoriaPorFicha, mapa);
	}

	/** Quantidade oficial de capitães no jogo base (superset de {@link #capitaes()}). */
	public int quantidadeOficialCapitaes() {
		return quantidadeOficialCapitaes;
	}

	/** Quantidade oficial de navios no jogo base (superset de {@link #navios()}). */
	public int quantidadeOficialNavios() {
		return quantidadeOficialNavios;
	}

	/** Capitães catalogados (imutável), incluindo placeholders. */
	public List<Capitao> capitaes() {
		return capitaes;
	}

	/** Navios catalogados (imutável), incluindo placeholders. */
	public List<Navio> navios() {
		return navios;
	}

	/** Primeiro item catalogado de um tipo de embarcação (atributos provisórios mapeados de navios.md). */
	public Optional<Navio> navioPorTipo(TipoNavio tipo) {
		Objects.requireNonNull(tipo, "tipo de embarcação é obrigatório");
		return navios.stream().filter(navio -> navio.tipo() == tipo).findFirst();
	}

	/** Cartas catalogadas (imutável), incluindo placeholders. */
	public List<Carta> cartas() {
		return cartas;
	}

	/** Cartas de um tipo específico, preservando a ordem do catálogo. */
	public List<Carta> cartas(TipoCarta tipo) {
		Objects.requireNonNull(tipo, "tipo de carta é obrigatório");
		return cartas.stream().filter(carta -> carta.tipo() == tipo).toList();
	}

	/** Fichas catalogadas (imutável), incluindo placeholders. */
	public List<Ficha> fichas() {
		return fichas;
	}

	/** Catálogo estruturado do mapa; ainda placeholder até a conferência visual (CM-01). */
	public MapaCatalogo mapa() {
		return mapa;
	}

	/** Fichas de um tipo específico, preservando a ordem do catálogo. */
	public List<Ficha> fichas(TipoFicha tipo) {
		Objects.requireNonNull(tipo, "tipo de ficha é obrigatório");
		return fichas.stream().filter(ficha -> ficha.tipo() == tipo).toList();
	}

	/** Quantidades oficiais esperadas por tipo de carta (mapa imutável). */
	public Map<TipoCarta, Integer> quantidadesOficiaisCartas() {
		return quantidadesOficiaisCartas;
	}

	/** Quantidades oficiais esperadas por tipo de ficha (mapa imutável). */
	public Map<TipoFicha, Integer> quantidadesOficiaisFichas() {
		return quantidadesOficiaisFichas;
	}

	/** Mercadoria classificada para uma carta de carga (opcional até o catálogo oficial). */
	public Optional<String> mercadoriaDaCarta(String id) {
		return id == null ? Optional.empty() : Optional.ofNullable(mercadoriaPorCarta.get(id));
	}

	/** Tipo de modificação classificado para uma carta de modificação (opcional até o catálogo oficial). */
	public Optional<TipoModificacao> tipoModificacaoDaCarta(String id) {
		return id == null ? Optional.empty() : Optional.ofNullable(modificacaoPorCarta.get(id));
	}

	/** Primeira carta estruturada de uma modificação classificada pelo campo {@code <modificacao>}. */
	public Optional<Carta> cartaModificacao(TipoModificacao tipo) {
		Objects.requireNonNull(tipo, "tipo de modificação é obrigatório");
		return cartas.stream()
				.filter(carta -> carta.tipo() == TipoCarta.MODIFICACAO
						&& tipo.equals(modificacaoPorCarta.get(carta.id())))
				.findFirst();
	}

	/** Parâmetros provisórios da primeira carta estruturada do tipo de modificação. */
	public Map<String, String> parametrosModificacao(TipoModificacao tipo) {
		return cartaModificacao(tipo).map(carta -> carta.detalhes().metadados()).orElse(Map.of());
	}

	/** Mercadoria exigida por uma ficha de demanda (opcional até o catálogo oficial). */
	public Optional<String> mercadoriaDaFicha(String id) {
		return id == null ? Optional.empty() : Optional.ofNullable(mercadoriaPorFicha.get(id));
	}

	/** Total de itens catalogados (capitães, navios, cartas e fichas). */
	public int totalItens() {
		return capitaes.size() + navios.size() + cartas.size() + fichas.size();
	}

	/** Total de itens marcados como placeholder em todas as coleções. */
	public int totalPlaceholders() {
		int total = 0;
		for (Capitao capitao : capitaes) {
			if (capitao.placeholder()) {
				total++;
			}
		}
		for (Navio navio : navios) {
			if (navio.placeholder()) {
				total++;
			}
		}
		for (Carta carta : cartas) {
			if (carta.placeholder()) {
				total++;
			}
		}
		for (Ficha ficha : fichas) {
			if (ficha.placeholder()) {
				total++;
			}
		}
		return total;
	}

	/** Indica se catalogo ainda contém itens placeholder. */
	public boolean contemPlaceholders() {
		return totalPlaceholders() > 0;
	}
}
