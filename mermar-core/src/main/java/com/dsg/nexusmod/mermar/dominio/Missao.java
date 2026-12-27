package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão exposta no tabuleiro: carta, porto/requisitos confirmados e estado de
 * reivindicação. O conteúdo sem classificação no catálogo permanece placeholder
 * e bloqueia a resolução em jogo.
 */
public final class Missao {

	/** Ciclo de vida da missão no tabuleiro. */
	public enum Status {
		/** Pode ser reivindicada por qualquer jogador. */
		DISPONIVEL,
		/** Reivindicada por um jogador específico. */
		REIVINDICADA,
		/** Missão concluída com sucesso. */
		CONCLUIDA,
		/** Missão descartada/removida. */
		DESCARTADA
	}

	private final Carta carta;
	private final DetalhesCarta detalhes;
	private final Map<String, Integer> falhaNoTurno = new LinkedHashMap<>();
	private Status status = Status.DISPONIVEL;
	private String jogadorId = "";

	public Missao(Carta carta) {
		this.carta = Objects.requireNonNull(carta, "carta da missão é obrigatória");
		this.detalhes = carta.detalhes();
	}

	public Carta carta() {
		return carta;
	}

	public String id() {
		return carta.id();
	}

	public DetalhesCarta detalhes() {
		return detalhes;
	}

	public Status status() {
		return status;
	}

	public String jogadorId() {
		return jogadorId;
	}

	/** Indica se a missão está disponível para reivindicação. */
	public boolean disponivel() {
		return status == Status.DISPONIVEL;
	}

	/** Indica se a missão está reivindicada pelo jogador informado. */
	public boolean reivindicadaPor(String jogador) {
		return status == Status.REIVINDICADA && jogadorId.equals(jogador);
	}

	/** Indica se a carta ou seus detalhes ainda estão marcados como placeholder. */
	public boolean placeholder() {
		return carta.placeholder() || detalhes.placeholder();
	}

	/**
	 * Indica se a missão possui dados estruturados suficientes para ser jogada
	 * provisoriamente, mesmo com o selo placeholder do catálogo. Cartas apenas
	 * com descrição genérica continuam bloqueadas.
	 */
	public boolean efeitoProvisorioAplicavel() {
		return motivoPlaceholder().isEmpty();
	}

	/** Motivo pelo qual a missão ainda não possui dados estruturados para jogar. */
	public String motivoPlaceholder() {
		if (detalhes.local().isBlank()) {
			return "porto de reivindicação ausente";
		}
		if (detalhes.conclusaoMissao() == null) {
			return "forma de conclusão ausente";
		}
		if (detalhes.efeito().codigo().isBlank()) {
			return "efeito não transcrito";
		}
		if (detalhes.conclusaoMissao() == TipoConclusaoMissao.RASTREAR_NO_MAR
				&& metadado("conclusao-zona").isBlank()
				&& !RegistroEfeitos.PADRAO.missao().obter(detalhes.efeito().codigo())
						.map(EfeitoMissao::permiteRastreioSemZonaConclusao).orElse(false)) {
			return "zona de conclusão (conclusao-zona) ausente";
		}
		if (detalhes.conclusaoMissao() == TipoConclusaoMissao.TRANSPORTE_ENTRE_PORTOS
				&& detalhes.localConclusao().isBlank()) {
			return "porto de conclusão (local-conclusao) ausente";
		}
		return "";
	}

	/** Valor do metadado com trim, ou string vazia quando ausente. */
	public String metadado(String nome) {
		String valor = detalhes.metadado(nome);
		return valor == null ? "" : valor.trim();
	}

	/** Interpreta um metadado como inteiro, devolvendo o padrão se ausente ou inválido. */
	public int parametroInteiro(String nome, int padrao) {
		String valor = metadado(nome);
		if (valor.isEmpty()) {
			return padrao;
		}
		try {
			return Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			return padrao;
		}
	}

	public List<String> pendencias() {
		String valor = metadado("confirmacao-pendente");
		if (valor.isEmpty()) {
			return List.of();
		}
		return Arrays.stream(valor.split(","))
				.map(String::trim)
				.filter(texto -> !texto.isEmpty())
				.toList();
	}

	public boolean possuiPendencia(String codigo) {
		return codigo != null && pendencias().contains(codigo);
	}

	/** Porto onde a missão pode ser reivindicada. */
	public String portoReivindicacao() {
		return detalhes.local();
	}

	/** Perícia exigida para tentar a missão (pode ser {@code null}). */
	public Pericia requisito() {
		return detalhes.pericia();
	}

	/**
	 * Um jogador pode tentar a missão no máximo uma vez por turno; a falha é
	 * registrada por jogador e turno.
	 *
	 * @param jogador jogador que deseja tentar
	 * @param turnoAtual número do turno corrente
	 * @return {@code true} se ainda não houve falha do jogador neste turno
	 */
	public boolean podeTentar(String jogador, int turnoAtual) {
		Integer falha = falhaNoTurno.get(jogador);
		return falha == null || falha != turnoAtual;
	}

	/** Registra a falha do jogador no turno informado. */
	public void registrarFalha(String jogador, int turnoAtual) {
		if (jogador == null || jogador.isBlank()) {
			throw new IllegalArgumentException("jogador da tentativa é obrigatório");
		}
		falhaNoTurno.put(jogador, turnoAtual);
	}

	/**
	 * Reivindica a missão para o jogador informado.
	 *
	 * @throws IllegalStateException quando a missão não está disponível
	 */
	public void reivindicar(String jogador) {
		if (!disponivel()) {
			throw new IllegalStateException("Missão não está disponível: " + id());
		}
		status = Status.REIVINDICADA;
		jogadorId = jogador == null ? "" : jogador;
	}

	/** Devolve a missão ao estado disponível, limpando o jogador. */
	public void liberar() {
		status = Status.DISPONIVEL;
		jogadorId = "";
	}

	/** Marca a missão como concluída. */
	public void concluir() {
		status = Status.CONCLUIDA;
		jogadorId = "";
	}

	/** Marca a missão como descartada. */
	public void descartar() {
		status = Status.DESCARTADA;
		jogadorId = "";
	}

	/** Local de conclusão declarado; na falta dele, usa o local de reivindicação. */
	public Optional<String> localConclusao() {
		if (!detalhes.localConclusao().isEmpty()) {
			return Optional.of(detalhes.localConclusao());
		}
		return detalhes.local().isEmpty() ? Optional.empty() : Optional.of(detalhes.local());
	}

	/** Serializa a missão com status, jogador, requisitos e estado de placeholder. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", id())
				.put("tipo", carta.tipo().name())
				.put("texto", carta.texto())
				.put("status", status.name())
				.put("jogador", jogadorId)
				.put("placeholder", placeholder())
				.put("efeitoResolvido", carta.efeitoResolvido() && detalhes.possuiEfeitoConfirmado())
				.put("efeitoConfirmado", detalhes.possuiEfeitoConfirmado())
				.put("dadosProvisorios", efeitoProvisorioAplicavel())
				.put("recompensaOuro", BigDecimal.valueOf(detalhes.recompensaOuro()));
		String motivoPlaceholder = motivoPlaceholder();
		if (!motivoPlaceholder.isEmpty()) {
			builder.put("motivoPlaceholder", motivoPlaceholder);
		}
		if (!detalhes.nome().isEmpty()) {
			builder.put("nome", detalhes.nome());
		}
		if (!detalhes.local().isEmpty()) {
			builder.put("porto", detalhes.local());
		}
		if (detalhes.pericia() != null) {
			builder.put("requisitoPericia", detalhes.pericia().name());
		}
		if (detalhes.conclusaoMissao() != null) {
			builder.put("conclusao", detalhes.conclusaoMissao().name());
		}
		Optional<String> conclusaoLocal = localConclusao();
		conclusaoLocal.ifPresent(local -> builder.put("localConclusao", local));
		return builder.build();
	}
}
