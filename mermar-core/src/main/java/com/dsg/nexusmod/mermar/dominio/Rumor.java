package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Rumor privado do jogador até ser investigado. A carta e seus metadados só
 * entram na visão do dono; nenhum outro jogador recebe seus dados.
 */
public final class Rumor {

	private final Carta carta;
	private final DetalhesCarta detalhes;

	public Rumor(Carta carta) {
		this.carta = Objects.requireNonNull(carta, "carta do rumor é obrigatória");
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

	public String local() {
		return detalhes.local();
	}

	public TipoAcaoRumor acao() {
		return detalhes.acaoRumor();
	}

	public Pericia pericia() {
		return detalhes.pericia();
	}

	public boolean placeholder() {
		return carta.placeholder() || detalhes.placeholder();
	}

	public boolean efeitoConfirmado() {
		return detalhes.possuiEfeitoConfirmado();
	}

	public boolean revelarAoInvestigar() {
		return detalhes.revelarAoInvestigar();
	}

	public boolean manterVisivelAposInvestigar() {
		return detalhes.manterVisivelAposInvestigar();
	}

	public boolean permiteOutroRumor() {
		return detalhes.permiteOutroRumor();
	}

	public int recompensaOuro() {
		return detalhes.recompensaOuro();
	}

	public String efeitoCodigo() {
		return detalhes.efeito().codigo();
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

	/**
	 * Indica se o rumor possui dados estruturados suficientes para investigação
	 * provisória, mesmo com o selo placeholder do catálogo. O código de efeito
	 * ainda precisa estar implementado no resolvedor da partida.
	 */
	public boolean efeitoProvisorioAplicavel() {
		return motivoPlaceholder().isEmpty();
	}

	/** Motivo pelo qual o rumor ainda não possui dados mínimos para ser investigado. */
	public String motivoPlaceholder() {
		if (efeitoCodigo().isBlank()) {
			return "efeito não transcrito";
		}
		if (acao() == null) {
			return "ação de investigação ausente";
		}
		if (local().isBlank()) {
			return "local da investigação ausente";
		}
		if (pericia() == null) {
			return "perícia de investigação ausente";
		}
		if (!dadosMinimosDoEfeitoPresentes()) {
			return "metadados mínimos do efeito " + efeitoCodigo() + " ausentes";
		}
		return "";
	}

	/** Metadados mínimos exigidos por efeito para investigação provisória (tabela por código). */
	private boolean dadosMinimosDoEfeitoPresentes() {
		return switch (efeitoCodigo()) {
			case EfeitoCarta.O_COVARDE, EfeitoCarta.LAS_TRES_TORRES, EfeitoCarta.MUITAS_BRUXAS ->
				!metadado("opcao-1").isEmpty() && !metadado("opcao-2").isEmpty();
			case EfeitoCarta.POSTO_COMERCIAL_HOLANDES ->
				recompensaOuro() > 0 && parametroInteiro("recompensa-carga", 0) > 0;
			case EfeitoCarta.PERDIDO_NO_MAR, EfeitoCarta.O_ESTOQUE_PIRATA -> recompensaOuro() > 0;
			case EfeitoCarta.CASAMENTO -> parametroInteiro("bonus-ouro", 0) > 0;
			case EfeitoCarta.GRANDE_SUPRIMENTO -> parametroInteiro("custo-por-carta", 0) > 0;
			case EfeitoCarta.ILHA_DO_TESOURO, EfeitoCarta.O_NAVIO_DE_ESCRAVOS, EfeitoCarta.TESOURO_INDIANO ->
				parametroInteiro("adversario-tripulacao", 0) > 0
						&& parametroInteiro("adversario-lideranca", 0) > 0;
			case EfeitoCarta.CORES_FALSAS -> parametroInteiro("custo-ouro", 0) > 0;
			case EfeitoCarta.NAVIOS_BARATOS_E_REPAROS -> parametroInteiro("custo-reparo", 0) > 0
					&& parametroInteiro("custo-navio", 0) > 0
					&& parametroInteiro("custo-modificacao", 0) > 0;
			case EfeitoCarta.MILHARES_DE_PRODUTOS, EfeitoCarta.FILHA_TAGARELA ->
				parametroInteiro("quantidade", 0) > 0;
			default -> true;
		};
	}

	/** Serializa o rumor privado com metadados de investigação e opções, quando houver. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", id())
				.put("tipo", carta.tipo().name())
				.put("texto", carta.texto())
				.put("placeholder", placeholder())
				.put("efeitoResolvido", carta.efeitoResolvido() && efeitoConfirmado())
				.put("efeitoConfirmado", efeitoConfirmado())
				.put("dadosProvisorios", efeitoProvisorioAplicavel())
				.put("recompensaOuro", BigDecimal.valueOf(recompensaOuro()))
				.put("revelarAoInvestigar", revelarAoInvestigar())
				.put("manterVisivel", manterVisivelAposInvestigar())
				.put("permiteOutroRumor", permiteOutroRumor());
		if (!detalhes.nome().isEmpty()) {
			builder.put("nome", detalhes.nome());
		}
		if (!local().isEmpty()) {
			builder.put("local", local());
		}
		if (acao() != null) {
			builder.put("acao", acao().name());
		}
		if (pericia() != null) {
			builder.put("pericia", pericia().name());
		}
		if (!detalhes.efeito().estaPendente()) {
			builder.put("efeitoCodigo", detalhes.efeito().codigo());
		}
		String motivo = motivoPlaceholder();
		if (!motivo.isEmpty()) {
			builder.put("motivoPlaceholder", motivo);
		}
		String opcao1 = metadado("opcao-1");
		String opcao2 = metadado("opcao-2");
		if (!opcao1.isEmpty() || !opcao2.isEmpty()) {
			ObjetoJson.Builder opcoes = ObjetoJson.builder();
			if (!opcao1.isEmpty()) {
				opcoes.put("opcao1", opcao1);
			}
			if (!opcao2.isEmpty()) {
				opcoes.put("opcao2", opcao2);
			}
			builder.put("opcoes", opcoes.build());
		}
		return builder.build();
	}
}
