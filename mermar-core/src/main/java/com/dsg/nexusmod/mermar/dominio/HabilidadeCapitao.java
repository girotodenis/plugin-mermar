package com.dsg.nexusmod.mermar.dominio;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Habilidade especial de capitão classificada por código e parâmetros, sem
 * texto livre executável. O catálogo oficial segue com {@code confirmada=false};
 * a aplicação provisória exige código implementado e parâmetros obrigatórios.
 */
public record HabilidadeCapitao(String codigo, Map<String, String> parametros, boolean confirmada) {

	public static final String MODIFICACOES_POR_UM_OURO = "MODIFICACOES_POR_UM_OURO";
	public static final String CARGA_ADICIONAL_E_MUNICOES_INICIAIS = "CARGA_ADICIONAL_E_MUNICOES_INICIAIS";
	public static final String REPARO_GRATUITO_PORTO_INGLES = "REPARO_GRATUITO_PORTO_INGLES";
	public static final String OURO_ENTERRADO_PORTO_ADICIONAL = "OURO_ENTERRADO_PORTO_ADICIONAL";
	public static final String DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS = "DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS";
	public static final String MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA = "MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA";
	public static final String EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA = "EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA";
	public static final String DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO = "DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO";
	public static final String IGNORAR_TEMPESTADES = "IGNORAR_TEMPESTADES";
	public static final String REPETIR_SUCESSOS_RASTREAR_PIRATAS = "REPETIR_SUCESSOS_RASTREAR_PIRATAS";
	public static final String CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL = "CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL";
	public static final String DOIS_RUMORES_E_REPETIR_INFLUENCIA = "DOIS_RUMORES_E_REPETIR_INFLUENCIA";
	public static final String ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA = "ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA";
	public static final String CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR = "CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR";
	public static final String COMPRAR_CARGA_EXTRA_PORTO_INGLES = "COMPRAR_CARGA_EXTRA_PORTO_INGLES";
	public static final String PEGAR_CARTAS_GLORIA_DESCARTADAS = "PEGAR_CARTAS_GLORIA_DESCARTADAS";

	/** Conjunto de códigos com aplicação provisória implementada e seus parâmetros obrigatórios. */
	public enum EfeitoProvisorio {
		MODIFICACOES_POR_UM_OURO(List.of("custo")),
		CARGA_ADICIONAL_E_MUNICOES_INICIAIS(List.of("cargaAdicional", "municaoCorrente", "municaoEstilhacos")),
		REPARO_GRATUITO_PORTO_INGLES(List.of("nacao", "pontos")),
		OURO_ENTERRADO_PORTO_ADICIONAL(List.of("portos")),
		DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS(List.of("pericia", "dados", "alvo", "ataqueMercante")),
		MUDAR_LOCAL_IMPACTO_UMA_VEZ_POR_BATALHA(List.of("usos", "ataqueMercante")),
		EVITAR_IMPACTO_CANHAO_PIRATA_UMA_VEZ_POR_BATALHA(List.of("usos", "origem")),
		DUAS_CARTAS_GLORIA_SEM_LIMITE_MAO(List.of("cartasGloriaIniciais", "limiteMao")),
		IGNORAR_TEMPESTADES(List.of()),
		REPETIR_SUCESSOS_RASTREAR_PIRATAS(List.of("pericia")),
		CONTROLAR_MOVIMENTO_NAVIO_ESPANHOL(List.of("navio")),
		DOIS_RUMORES_E_REPETIR_INFLUENCIA(List.of("limiteRumores", "pericia")),
		ENTRAR_EM_QUALQUER_PORTO_COM_TESTE_INFLUENCIA(List.of("pericia")),
		CARGA_ADICIONAL_PORTO_FRANCES_E_OURO_EXTRA_ACUCAR(List.of("nacao", "ouroExtraPorAcucar")),
		COMPRAR_CARGA_EXTRA_PORTO_INGLES(List.of("nacao", "custo")),
		PEGAR_CARTAS_GLORIA_DESCARTADAS(List.of());

		private final List<String> parametrosObrigatorios;

		EfeitoProvisorio(List<String> parametrosObrigatorios) {
			this.parametrosObrigatorios = List.copyOf(parametrosObrigatorios);
		}

		/** Parâmetros obrigatórios para a aplicação provisória do efeito. */
		public List<String> parametrosObrigatorios() {
			return parametrosObrigatorios;
		}

		/** Procura o efeito provisório pelo código (case-insensitive); vazio quando desconhecido. */
		public static Optional<EfeitoProvisorio> de(String codigo) {
			if (codigo == null || codigo.isBlank()) {
				return Optional.empty();
			}
			String alvo = codigo.trim().toUpperCase(Locale.ROOT);
			return Arrays.stream(values())
					.filter(efeito -> efeito.name().equals(alvo))
					.findFirst();
		}
	}

	public HabilidadeCapitao {
		if (codigo == null || codigo.isBlank()) {
			throw new IllegalArgumentException("código da habilidade é obrigatório");
		}
		codigo = codigo.trim();
		Map<String, String> copia = new LinkedHashMap<>();
		if (parametros != null) {
			parametros.forEach((chave, valor) -> {
				if (chave != null && !chave.isBlank() && valor != null && !valor.isBlank()) {
					copia.put(chave.trim(), valor.trim());
				}
			});
		}
		parametros = java.util.Collections.unmodifiableMap(copia);
	}

	/** Construtor de conveniência para habilidade ainda não confirmada. */
	public HabilidadeCapitao(String codigo, Map<String, String> parametros) {
		this(codigo, parametros, false);
	}

	/** Valor do parâmetro (chave em trim), ou {@code null}. */
	public String parametro(String nome) {
		return nome == null ? null : parametros.get(nome.trim());
	}

	/** Interpreta o parâmetro como inteiro, devolvendo o padrão se ausente ou inválido. */
	public int parametroInteiro(String nome, int padrao) {
		String valor = parametro(nome);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		try {
			return Integer.parseInt(valor.trim());
		} catch (NumberFormatException e) {
			return padrao;
		}
	}

	/** Interpreta o parâmetro como booleano ({@code true}/{@code sim}, {@code false}/{@code nao}/{@code não}). */
	public boolean parametroBooleano(String nome, boolean padrao) {
		String valor = parametro(nome);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		if ("true".equalsIgnoreCase(valor) || "sim".equalsIgnoreCase(valor)) {
			return true;
		}
		if ("false".equalsIgnoreCase(valor) || "nao".equalsIgnoreCase(valor)
				|| "não".equalsIgnoreCase(valor)) {
			return false;
		}
		return padrao;
	}

	/** Indica se o catálogo registrou o metadado {@code confirmacao-pendente}. */
	public boolean pendenteConfirmacao() {
		return parametro("confirmacao-pendente") != null;
	}

	/** Habilidade não confirmada permanece bloqueada para resolução oficial. */
	public boolean bloqueada() {
		return !confirmada;
	}

	/**
	 * Indica se a habilidade possui dados estruturados suficientes para efeito
	 * provisório, mesmo com {@code confirmada=false} no catálogo oficial.
	 * Habilidades com {@code confirmacao-pendente} permanecem bloqueadas.
	 */
	public boolean efeitoProvisorioAplicavel() {
		return motivoPlaceholder().isEmpty();
	}

	/** Motivo pelo qual a habilidade ainda não pode ser aplicada provisoriamente. */
	public String motivoPlaceholder() {
		if (pendenteConfirmacao()) {
			return "confirmação pendente: " + parametro("confirmacao-pendente");
		}
		Optional<EfeitoProvisorio> efeito = EfeitoProvisorio.de(codigo);
		if (efeito.isEmpty()) {
			return "efeito não implementado provisoriamente";
		}
		for (String nome : efeito.get().parametrosObrigatorios()) {
			String valor = parametro(nome);
			if (valor == null || valor.isBlank()) {
				return "parâmetro obrigatório ausente: " + nome;
			}
		}
		return "";
	}

	/** Status textual da aplicação provisória: {@code PROVISORIA_APLICADA} ou {@code PENDENTE}. */
	public String statusProvisorio() {
		return efeitoProvisorioAplicavel() ? "PROVISORIA_APLICADA" : "PENDENTE";
	}

	/** Serializa a habilidade com parâmetros, status e motivo de pendência. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder parametrosJson = ObjetoJson.builder();
		for (Map.Entry<String, String> entrada : parametros.entrySet()) {
			parametrosJson.put(entrada.getKey(), entrada.getValue());
		}
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("codigo", codigo)
				.put("confirmada", confirmada)
				.put("bloqueada", bloqueada())
				.put("provisoriaAplicavel", efeitoProvisorioAplicavel())
				.put("status", statusProvisorio())
				.put("parametros", parametrosJson.build());
		String motivo = motivoPlaceholder();
		if (!motivo.isEmpty()) {
			builder.put("motivoPlaceholder", motivo);
		}
		return builder.build();
	}
}
