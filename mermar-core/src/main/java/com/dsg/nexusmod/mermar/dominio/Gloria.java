package com.dsg.nexusmod.mermar.dominio;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/** Carta de glória recebida pelo jogador, com janela e efeito classificados. */
public final class Gloria {

	private final Carta carta;
	private final DetalhesCarta detalhes;

	public Gloria(Carta carta) {
		this.carta = Objects.requireNonNull(carta, "carta de glória é obrigatória");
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

	/** Indica se a carta ou seus detalhes ainda estão marcados como placeholder. */
	public boolean placeholder() {
		return carta.placeholder() || detalhes.placeholder();
	}

	/** Indica se o efeito individual foi confirmado pelo catálogo. */
	public boolean efeitoConfirmado() {
		return detalhes.possuiEfeitoConfirmado();
	}

	public EfeitoCarta efeito() {
		return detalhes.efeito();
	}

	public String efeitoCodigo() {
		return detalhes.efeito().codigo();
	}

	/** Valor do metadado com trim, ou string vazia quando ausente. */
	public String metadado(String nome) {
		String valor = detalhes.metadado(nome);
		return valor == null ? "" : valor.trim();
	}

	/** Interpreta um metadado como inteiro, devolvendo o padrão se ausente ou não numérico. */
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
	 * Indica se a carta pode ser declarada no contexto informado; sem janelas
	 * declaradas a carta não é utilizável.
	 */
	public boolean podeSerUsadaEm(ContextoUso contexto) {
		if (!detalhes.possuiJanela()) {
			return false;
		}
		return detalhes.janelaPermitida(contexto);
	}

	/**
	 * Indica se a carta de efeito possui dados estruturados suficientes para uso
	 * provisório, mesmo com o selo placeholder do catálogo. O código de efeito
	 * ainda precisa estar implementado no resolvedor da partida. Cartas de
	 * especialista são contratadas pela ação de porto, não usadas como efeito.
	 */
	public boolean efeitoProvisorioAplicavel() {
		return motivoPlaceholder().isEmpty();
	}

	/** Motivo pelo qual a carta ainda não possui dados mínimos para uso provisório. */
	public String motivoPlaceholder() {
		if (detalhes.especialista() != null) {
			return "carta de especialista deve ser contratada em ação de porto";
		}
		if (efeitoCodigo().isBlank()) {
			return "efeito não transcrito";
		}
		if (!detalhes.possuiJanela()) {
			return "janelas de uso não transcritas";
		}
		return "";
	}

	/** Serializa a carta de glória com estado de confirmação, janelas e motivo de pendência. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("id", id())
				.put("tipo", carta.tipo().name())
				.put("texto", carta.texto())
				.put("placeholder", placeholder())
				.put("efeitoResolvido", carta.efeitoResolvido() && efeitoConfirmado())
				.put("efeitoConfirmado", efeitoConfirmado())
				.put("dadosProvisorios", efeitoProvisorioAplicavel())
				.put("efeitoCodigo", efeito().codigo());
		if (!detalhes.nome().isEmpty()) {
			builder.put("nome", detalhes.nome());
		}
		if (detalhes.especialista() != null) {
			builder.put("especialista", detalhes.especialista().name());
		}
		if (!detalhes.janelas().isEmpty()) {
			builder.put("janelas", com.dsg.nexusmod.mermar.dominio.json.ListaJson.ofStrings(
					detalhes.janelas().stream().map(Enum::name).toList()));
		}
		String motivo = motivoPlaceholder();
		if (!motivo.isEmpty()) {
			builder.put("motivoPlaceholder", motivo);
		}
		return builder.build();
	}
}
