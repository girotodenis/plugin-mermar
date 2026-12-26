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

	public enum Status {
		DISPONIVEL, REIVINDICADA, CONCLUIDA, DESCARTADA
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

	public boolean disponivel() {
		return status == Status.DISPONIVEL;
	}

	public boolean reivindicadaPor(String jogador) {
		return status == Status.REIVINDICADA && jogadorId.equals(jogador);
	}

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

	public String metadado(String nome) {
		String valor = detalhes.metadado(nome);
		return valor == null ? "" : valor.trim();
	}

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

	public String portoReivindicacao() {
		return detalhes.local();
	}

	public Pericia requisito() {
		return detalhes.pericia();
	}

	public boolean podeTentar(String jogador, int turnoAtual) {
		Integer falha = falhaNoTurno.get(jogador);
		return falha == null || falha != turnoAtual;
	}

	public void registrarFalha(String jogador, int turnoAtual) {
		if (jogador == null || jogador.isBlank()) {
			throw new IllegalArgumentException("jogador da tentativa é obrigatório");
		}
		falhaNoTurno.put(jogador, turnoAtual);
	}

	public void reivindicar(String jogador) {
		if (!disponivel()) {
			throw new IllegalStateException("Missão não está disponível: " + id());
		}
		status = Status.REIVINDICADA;
		jogadorId = jogador == null ? "" : jogador;
	}

	public void liberar() {
		status = Status.DISPONIVEL;
		jogadorId = "";
	}

	public void concluir() {
		status = Status.CONCLUIDA;
		jogadorId = "";
	}

	public void descartar() {
		status = Status.DESCARTADA;
		jogadorId = "";
	}

	public Optional<String> localConclusao() {
		if (!detalhes.localConclusao().isEmpty()) {
			return Optional.of(detalhes.localConclusao());
		}
		return detalhes.local().isEmpty() ? Optional.empty() : Optional.of(detalhes.local());
	}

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
