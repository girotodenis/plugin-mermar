package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Metadados estruturados e opcionais de uma carta. Sem classificação no
 * catálogo, tudo permanece pendente/placeholder e não pode ser resolvido por
 * suposição.
 */
public record DetalhesCarta(String local, String localConclusao, TipoAcaoRumor acaoRumor, Pericia pericia,
		TipoConclusaoMissao conclusaoMissao, int recompensaOuro, EfeitoCarta efeito, boolean placeholder,
		boolean revelarAoInvestigar, boolean manterVisivelAposInvestigar, boolean permiteOutroRumor,
		Set<ContextoUso> janelas, TipoEspecialista especialista, Map<LocalImpacto, Integer> impactos,
		int saqueOuro, int iconeFuga, EventoDetalhes evento, String localExcecao, String tipoArma,
		String destinoCarta, Map<String, String> metadados, String nome) {

	private static final DetalhesCarta PENDENTE = new DetalhesCarta("", "", null, null, null, 0,
			EfeitoCarta.pendente(), true, false, false, false, Set.of(), null, Map.of(), 0, 0,
			EventoDetalhes.vazio(), "", "", "", Map.of(), "");

	public DetalhesCarta {
		nome = nome == null ? "" : nome.trim();
		local = local == null ? "" : local.trim();
		localConclusao = localConclusao == null ? "" : localConclusao.trim();
		efeito = efeito == null ? EfeitoCarta.pendente() : efeito;
		if (recompensaOuro < 0) {
			throw new IllegalArgumentException("Recompensa em ouros não pode ser negativa: " + recompensaOuro);
		}
		if (saqueOuro < 0) {
			throw new IllegalArgumentException("Saque em ouros não pode ser negativo: " + saqueOuro);
		}
		if (iconeFuga < 0) {
			throw new IllegalArgumentException("Ícone de fuga não pode ser negativo: " + iconeFuga);
		}
		janelas = janelas == null ? Set.of() : Set.copyOf(new LinkedHashSet<>(janelas));
		EnumMap<LocalImpacto, Integer> copiaImpactos = new EnumMap<>(LocalImpacto.class);
		if (impactos != null) {
			for (Map.Entry<LocalImpacto, Integer> entrada : impactos.entrySet()) {
				if (entrada.getKey() == null || entrada.getValue() == null || entrada.getValue() < 0) {
					throw new IllegalArgumentException("Ícone de impacto inválido");
				}
				if (entrada.getValue() > 0) {
					copiaImpactos.put(entrada.getKey(), entrada.getValue());
				}
			}
		}
		impactos = Collections.unmodifiableMap(copiaImpactos);
		evento = evento == null ? EventoDetalhes.vazio() : evento;
		localExcecao = localExcecao == null ? "" : localExcecao.trim();
		tipoArma = tipoArma == null ? "" : tipoArma.trim();
		destinoCarta = destinoCarta == null ? "" : destinoCarta.trim();
		Map<String, String> copiaMetadados = new LinkedHashMap<>();
		if (metadados != null) {
			metadados.forEach((chave, valor) -> {
				if (chave != null && !chave.isBlank() && valor != null && !valor.isBlank()) {
					copiaMetadados.put(chave.trim(), valor.trim());
				}
			});
		}
		metadados = Map.copyOf(copiaMetadados);
		if (placeholder && efeito.confirmado()) {
			throw new IllegalArgumentException("Detalhes placeholder não podem declarar efeito confirmado");
		}
	}

	public DetalhesCarta(String local, String localConclusao, TipoAcaoRumor acaoRumor, Pericia pericia,
			TipoConclusaoMissao conclusaoMissao, int recompensaOuro, EfeitoCarta efeito, boolean placeholder,
			boolean revelarAoInvestigar, boolean manterVisivelAposInvestigar, boolean permiteOutroRumor,
			Set<ContextoUso> janelas, TipoEspecialista especialista, Map<LocalImpacto, Integer> impactos,
			int saqueOuro, int iconeFuga, EventoDetalhes evento, String localExcecao, String tipoArma,
			String destinoCarta, Map<String, String> metadados) {
		this(local, localConclusao, acaoRumor, pericia, conclusaoMissao, recompensaOuro, efeito, placeholder,
				revelarAoInvestigar, manterVisivelAposInvestigar, permiteOutroRumor, janelas, especialista, impactos,
				saqueOuro, iconeFuga, evento, localExcecao, tipoArma, destinoCarta, metadados, "");
	}

	public DetalhesCarta(String local, String localConclusao, TipoAcaoRumor acaoRumor, Pericia pericia,
			TipoConclusaoMissao conclusaoMissao, int recompensaOuro, EfeitoCarta efeito, boolean placeholder,
			boolean revelarAoInvestigar, boolean manterVisivelAposInvestigar, boolean permiteOutroRumor,
			Set<ContextoUso> janelas, TipoEspecialista especialista, Map<LocalImpacto, Integer> impactos,
			int saqueOuro, int iconeFuga, EventoDetalhes evento) {
		this(local, localConclusao, acaoRumor, pericia, conclusaoMissao, recompensaOuro, efeito, placeholder,
				revelarAoInvestigar, manterVisivelAposInvestigar, permiteOutroRumor, janelas, especialista, impactos,
				saqueOuro, iconeFuga, evento, "", "", "", Map.of());
	}

	public DetalhesCarta(String local, String localConclusao, TipoAcaoRumor acaoRumor, Pericia pericia,
			TipoConclusaoMissao conclusaoMissao, int recompensaOuro, EfeitoCarta efeito, boolean placeholder,
			boolean revelarAoInvestigar, boolean manterVisivelAposInvestigar, boolean permiteOutroRumor,
			Set<ContextoUso> janelas, TipoEspecialista especialista, Map<LocalImpacto, Integer> impactos,
			int saqueOuro, int iconeFuga) {
		this(local, localConclusao, acaoRumor, pericia, conclusaoMissao, recompensaOuro, efeito, placeholder,
				revelarAoInvestigar, manterVisivelAposInvestigar, permiteOutroRumor, janelas, especialista, impactos,
				saqueOuro, iconeFuga, EventoDetalhes.vazio());
	}

	public DetalhesCarta(String local, String localConclusao, TipoAcaoRumor acaoRumor, Pericia pericia,
			TipoConclusaoMissao conclusaoMissao, int recompensaOuro, EfeitoCarta efeito, boolean placeholder,
			boolean revelarAoInvestigar, boolean manterVisivelAposInvestigar, boolean permiteOutroRumor,
			Set<ContextoUso> janelas, TipoEspecialista especialista) {
		this(local, localConclusao, acaoRumor, pericia, conclusaoMissao, recompensaOuro, efeito, placeholder,
				revelarAoInvestigar, manterVisivelAposInvestigar, permiteOutroRumor, janelas, especialista, Map.of(),
				0, 0, EventoDetalhes.vazio());
	}

	/** Instância compartilhada de detalhes sem metadados (tudo pendente/placeholder). */
	public static DetalhesCarta pendente() {
		return PENDENTE;
	}

	/** Só há efeito confirmado quando os detalhes não são placeholder e o efeito foi confirmado. */
	public boolean possuiEfeitoConfirmado() {
		return !placeholder && efeito.confirmado();
	}

	/**
	 * Indica se a carta de carga possui metadados estruturados suficientes para
	 * aplicar os efeitos provisórios de ataque mercante (saque, fuga ou impactos),
	 * mesmo quando o catálogo ainda a marca como placeholder.
	 */
	public boolean possuiDadosCargaProvisorios() {
		if (saqueOuro < 0 || iconeFuga < 0) {
			return false;
		}
		boolean possuiDados = saqueOuro > 0 || iconeFuga > 0;
		if (impactos != null) {
			for (Integer valor : impactos.values()) {
				if (valor == null || valor < 0) {
					return false;
				}
				if (valor > 0) {
					possuiDados = true;
				}
			}
		}
		return possuiDados;
	}

	/** Indica se a janela de uso informada está entre as janelas permitidas. */
	public boolean janelaPermitida(ContextoUso contexto) {
		return contexto != null && janelas.contains(contexto);
	}

	/** Indica se alguma janela de uso foi declarada. */
	public boolean possuiJanela() {
		return !janelas.isEmpty();
	}

	/** Indica se os detalhes carregam algum metadado além do estado pendente padrão. */
	public boolean temDados() {
		return !nome.isEmpty() || !local.isEmpty() || !localConclusao.isEmpty() || acaoRumor != null || pericia != null
				|| conclusaoMissao != null || recompensaOuro > 0 || !efeito.estaPendente() || !placeholder
				|| revelarAoInvestigar || manterVisivelAposInvestigar || permiteOutroRumor || !janelas.isEmpty()
				|| especialista != null || !impactos.isEmpty() || saqueOuro > 0 || iconeFuga > 0
				|| (evento != null && evento.temDados()) || !localExcecao.isEmpty() || !tipoArma.isEmpty()
				|| !destinoCarta.isEmpty() || !metadados.isEmpty();
	}

	/** Valor do metadado com o nome informado (chave em trim), ou {@code null}. */
	public String metadado(String nome) {
		return nome == null ? null : metadados.get(nome.trim());
	}

	/** Quantidade de ícones de impacto no local informado; 0 quando ausente ou {@code null}. */
	public int impacto(LocalImpacto local) {
		return local == null ? 0 : impactos.getOrDefault(local, 0);
	}

	/** Serializa os detalhes em JSON, omitindo campos vazios ou neutros. */
	public ObjetoJson paraJson() {
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("placeholder", placeholder)
				.put("efeitoCodigo", efeito.codigo())
				.put("efeitoConfirmado", efeito.confirmado())
				.put("recompensaOuro", BigDecimal.valueOf(recompensaOuro))
				.put("revelarAoInvestigar", revelarAoInvestigar)
				.put("manterVisivelAposInvestigar", manterVisivelAposInvestigar)
				.put("permiteOutroRumor", permiteOutroRumor);
		if (!nome.isEmpty()) {
			builder.put("nome", nome);
		}
		if (!local.isEmpty()) {
			builder.put("local", local);
		}
		if (!localConclusao.isEmpty()) {
			builder.put("localConclusao", localConclusao);
		}
		if (acaoRumor != null) {
			builder.put("acaoRumor", acaoRumor.name());
		}
		if (pericia != null) {
			builder.put("pericia", pericia.name());
		}
		if (conclusaoMissao != null) {
			builder.put("conclusaoMissao", conclusaoMissao.name());
		}
		if (especialista != null) {
			builder.put("especialista", especialista.name());
		}
		if (!janelas.isEmpty()) {
			List<ValorJson> valores = janelas.stream()
					.map(janela -> (ValorJson) new com.dsg.nexusmod.mermar.dominio.json.TextoJson(janela.name())).toList();
			builder.put("janelas", ListaJson.of(valores.toArray(ValorJson[]::new)));
		}
		if (saqueOuro > 0) {
			builder.put("saqueOuro", BigDecimal.valueOf(saqueOuro));
		}
		if (iconeFuga > 0) {
			builder.put("iconeFuga", BigDecimal.valueOf(iconeFuga));
		}
		if (!impactos.isEmpty()) {
			ObjetoJson.Builder impactosJson = ObjetoJson.builder();
			for (Map.Entry<LocalImpacto, Integer> entrada : impactos.entrySet()) {
				impactosJson.put(entrada.getKey().name().toLowerCase(java.util.Locale.ROOT),
						BigDecimal.valueOf(entrada.getValue()));
			}
			builder.put("impactos", impactosJson.build());
		}
		if (evento != null && evento.temDados()) {
			builder.put("evento", evento.paraJson());
		}
		if (!localExcecao.isEmpty()) {
			builder.put("localExcecao", localExcecao);
		}
		if (!tipoArma.isEmpty()) {
			builder.put("tipoArma", tipoArma);
		}
		if (!destinoCarta.isEmpty()) {
			builder.put("destinoCarta", destinoCarta);
		}
		if (!metadados.isEmpty()) {
			ObjetoJson.Builder metadadosJson = ObjetoJson.builder();
			for (Map.Entry<String, String> entrada : metadados.entrySet()) {
				metadadosJson.put(entrada.getKey(), entrada.getValue());
			}
			builder.put("metadados", metadadosJson.build());
		}
		return builder.build();
	}

	/** Compara os detalhes com a instância pendente compartilhada. */
	public static boolean equalsPendente(DetalhesCarta detalhes) {
		return Objects.equals(PENDENTE, detalhes);
	}
}
