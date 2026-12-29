package com.dsg.nexusmod.mermar.dominio;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/** Especialista contratado, exposto publicamente enquanto válido. */
public record Especialista(String jogadorId, Carta carta, DetalhesCarta detalhes) {

	/** Especialistas obtidos de cartas de rumor que passam a valer como especialista. */
	private static final Map<String, TipoEspecialista> TIPO_POR_EFEITO = Map.of(
			EfeitoCarta.DONALDO_DOZE_BOLSOS, TipoEspecialista.DONALDO_DOZE_BOLSOS);

	public Especialista {
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador do especialista é obrigatório");
		}
		Objects.requireNonNull(carta, "carta do especialista é obrigatória");
		detalhes = detalhes == null ? carta.detalhes() : detalhes;
		if (tipoDe(detalhes) == null) {
			throw new IllegalArgumentException("Especialista sem tipo classificado: " + carta.id());
		}
	}

	public String id() {
		return carta.id();
	}

	public TipoEspecialista tipo() {
		return tipoDe(detalhes);
	}

	private static TipoEspecialista tipoDe(DetalhesCarta detalhes) {
		if (detalhes == null) {
			return null;
		}
		if (detalhes.especialista() != null) {
			return detalhes.especialista();
		}
		return TIPO_POR_EFEITO.get(detalhes.efeito().codigo());
	}

	public String portoContratacao() {
		return detalhes.local();
	}

	public boolean placeholder() {
		return carta.placeholder() || detalhes.placeholder();
	}

	public boolean efeitoConfirmado() {
		return detalhes.possuiEfeitoConfirmado();
	}

	public String efeitoCodigo() {
		return detalhes.efeito().codigo();
	}

	/** Valor do metadado com trim, ou string vazia quando ausente. */
	public String metadado(String nome) {
		String valor = detalhes.metadado(nome);
		return valor == null ? "" : valor.trim();
	}

	/** Lista de códigos de pendência de confirmação (metadado {@code confirmacao-pendente}, separado por vírgula). */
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

	/** Indica se o especialista declara a pendência de confirmação informada. */
	public boolean possuiPendencia(String codigo) {
		return codigo != null && pendencias().contains(codigo);
	}

	/**
	 * Indica se o especialista possui dados estruturados mínimos (tipo, local e
	 * código de efeito) para ser contratado mesmo com o selo placeholder.
	 */
	public boolean efeitoProvisorioAplicavel() {
		return efeitoProvisorioAplicavel(detalhes);
	}

	/** Motivo textual pelo qual os dados ainda são provisórios, ou vazio quando aplicáveis. */
	public String motivoPlaceholder() {
		return motivoPlaceholder(detalhes);
	}

	/** Indica se os detalhes permitem aplicar o efeito provisório (sem motivo de pendência). */
	public static boolean efeitoProvisorioAplicavel(DetalhesCarta detalhes) {
		return motivoPlaceholder(detalhes).isEmpty();
	}

	/** Primeiro requisito ausente (tipo, porto ou código de efeito), ou vazio quando completos. */
	public static String motivoPlaceholder(DetalhesCarta detalhes) {
		if (detalhes == null || tipoDe(detalhes) == null) {
			return "tipo de especialista ausente";
		}
		if (detalhes.especialista() == null && TIPO_POR_EFEITO.containsKey(detalhes.efeito().codigo())) {
			if (detalhes.efeito().codigo().isBlank()) {
				return "efeito não transcrito";
			}
			return "";
		}
		if (detalhes.local().isBlank()) {
			return "porto de contratação ausente";
		}
		if (detalhes.efeito().codigo().isBlank()) {
			return "efeito não transcrito";
		}
		return "";
	}

	/**
	 * Bloqueia a resolução do efeito individual enquanto o catálogo não o
	 * declarar confirmado, identificando a carta em vez de presumir regras.
	 */
	public void exigirEfeitoConfirmado() {
		if (placeholder() || !efeitoConfirmado()) {
			throw new RegraJogoException(RegraJogoException.EFEITO_PLACEHOLDER,
					"Efeito do especialista " + id() + " está em placeholder ou não confirmado");
		}
	}

	/** Serializa o especialista com dados de exposição pública e estado de confirmação. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("jogador", jogadorId)
				.put("id", id())
				.put("tipo", tipo().name())
				.put("porto", portoContratacao())
				.put("texto", carta.texto())
				.put("placeholder", placeholder())
				.put("efeitoConfirmado", efeitoConfirmado())
				.put("dadosProvisorios", efeitoProvisorioAplicavel())
				.put("efeitoCodigo", detalhes.efeito().codigo());
		if (!detalhes.nome().isEmpty()) {
			builder.put("nome", detalhes.nome());
		}
		String motivo = motivoPlaceholder();
		if (!motivo.isEmpty()) {
			builder.put("motivoPlaceholder", motivo);
		}
		return builder.build();
	}
}
