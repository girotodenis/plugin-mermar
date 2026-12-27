package com.dsg.nexusmod.mermar.dominio;

import java.util.List;
import java.util.Optional;

/**
 * Carta de evento resolvida: expõe somente efeitos confirmados. Cartas em
 * placeholder permanecem bloqueadas e não produzem ativações nem efeitos.
 */
public final class Evento {

	private final Carta carta;
	private final EventoDetalhes detalhes;

	public Evento(Carta carta) {
		if (carta == null) {
			throw new IllegalArgumentException("Carta de evento é obrigatória");
		}
		this.carta = carta;
		EventoDetalhes encontrados = carta.detalhes().evento();
		this.detalhes = encontrados == null ? EventoDetalhes.vazio() : encontrados;
	}

	public Carta carta() {
		return carta;
	}

	public String id() {
		return carta.id();
	}

	public String texto() {
		return carta.texto();
	}

	public String efeitoCodigo() {
		return carta.detalhes().efeito().codigo();
	}

	public boolean placeholder() {
		return carta.placeholder() || carta.detalhes().placeholder()
				|| !carta.detalhes().possuiEfeitoConfirmado();
	}

	public boolean confirmado() {
		return !placeholder();
	}

	/**
	 * Momento de aplicação do evento: o declarado nos detalhes; na ausência,
	 * entradas de NPC são aplicadas no fim da rodada e os demais eventos são
	 * imediatos.
	 */
	public MomentoEvento momento() {
		if (detalhes.momento() != null) {
			return detalhes.momento();
		}
		return detalhes.entradaNpc() != null ? MomentoEvento.FIM_DA_RODADA : MomentoEvento.IMEDIATO;
	}

	/** Indica se o evento permanece ativo após o momento de aplicação. */
	public boolean manter() {
		return detalhes.manter();
	}

	/** Ativações de NPC impressas na carta (imutável). */
	public List<AtivacaoNpc> ativacoes() {
		return detalhes.ativacoes();
	}

	/** Entrada/os de NPC declaradas pela carta, se houver. */
	public Optional<EntradaNpc> entradaNpc() {
		return Optional.ofNullable(detalhes.entradaNpc());
	}

	/**
	 * Indica se a carta possui dados estruturados suficientes para aplicar o
	 * efeito provisoriamente, mesmo quando o catálogo ainda a marca como
	 * placeholder (efeito não confirmado).
	 */
	public boolean efeitoProvisorioAplicavel() {
		return !efeitoCodigo().isBlank() || entradaNpc().isPresent();
	}

	/** Valor do parâmetro estruturado do evento, ou {@code null}. */
	public String parametro(String nome) {
		return detalhes.parametro(nome);
	}

	/** Local impresso nos detalhes da carta de evento. */
	public String local() {
		return carta.detalhes().local();
	}

	/** Interpreta um parâmetro do evento como inteiro, com valor padrão quando ausente. */
	public int parametroInteiro(String nome, int padrao) {
		return detalhes.parametroInteiro(nome, padrao);
	}

	/** Detalhes estruturados do evento (nunca {@code null}). */
	public EventoDetalhes detalhes() {
		return detalhes;
	}
}
