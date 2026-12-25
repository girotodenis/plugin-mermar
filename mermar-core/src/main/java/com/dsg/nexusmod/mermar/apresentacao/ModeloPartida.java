package com.dsg.nexusmod.mermar.apresentacao;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Snapshot autorizado de partida em modelo neutro de apresentação, derivado de
 * {@link VisaoJogador}. Carrega apenas a visão pública, a visão privada do
 * próprio jogador e a decisão/preparação autorizadas a ele. Não inclui JSON do
 * host, Swing, rede ou imagens.
 */
public final class ModeloPartida {

	private final String jogadorId;
	private final ObjetoApresentacao publica;
	private final ObjetoApresentacao privada;
	private final ObjetoApresentacao documento;
	private final PreparacaoApresentacao preparacao;
	private final DecisaoApresentacao decisaoPendente;
	private final String aguardandoJogador;
	private final Map<String, String> nomesJogadores;

	private ModeloPartida(String jogadorId, ObjetoApresentacao publica, ObjetoApresentacao privada,
			ObjetoApresentacao documento, PreparacaoApresentacao preparacao, DecisaoApresentacao decisaoPendente,
			String aguardandoJogador, Map<String, String> nomesJogadores) {
		this.jogadorId = jogadorId == null ? "" : jogadorId;
		this.publica = publica == null ? ObjetoApresentacao.empty() : publica;
		this.privada = privada == null ? ObjetoApresentacao.empty() : privada;
		this.documento = documento == null ? ObjetoApresentacao.empty() : documento;
		this.preparacao = preparacao == null ? PreparacaoApresentacao.ausente() : preparacao;
		this.decisaoPendente = decisaoPendente;
		this.aguardandoJogador = aguardandoJogador == null ? "" : aguardandoJogador;
		this.nomesJogadores = nomesJogadores == null ? Map.of() : Map.copyOf(nomesJogadores);
	}

	public static ModeloPartida vazia() {
		return new ModeloPartida("", ObjetoApresentacao.empty(), ObjetoApresentacao.empty(),
				ObjetoApresentacao.empty(), PreparacaoApresentacao.ausente(), null, "", Map.of());
	}

	public static ModeloPartida de(VisaoJogador visao) {
		return de(visao, Map.of());
	}

	public static ModeloPartida de(VisaoJogador visao, Map<String, String> nomesJogadores) {
		Objects.requireNonNull(visao, "visão autorizada é obrigatória");
		ObjetoApresentacao publica = ObjetoApresentacao.de(visao.visaoPublica().paraJson());
		ObjetoApresentacao privada = ObjetoApresentacao.de(visao.visaoPrivada().paraJson());
		ObjetoApresentacao documento = ObjetoApresentacao.de(visao.paraDocumento());
		PreparacaoApresentacao preparacao = visao.preparacao()
				.map(prep -> new PreparacaoApresentacao(true,
						ObjetoApresentacao.de(prep.publica()), ObjetoApresentacao.de(prep.privada())))
				.orElse(PreparacaoApresentacao.ausente());
		DecisaoApresentacao decisao = visao.decisaoPendente()
				.map(ModeloPartida::deDecisaoDominio)
				.orElseGet(() -> DecisaoApresentacao.de(primeiroObjeto(documento, privada, "decisaoPendente")));
		return new ModeloPartida(visao.jogadorId(), publica, privada, documento, preparacao, decisao,
				visao.aguardandoJogador(), nomesJogadores);
	}

	public static ModeloPartida deDocumento(ObjetoJson documento) {
		Objects.requireNonNull(documento, "documento é obrigatório");
		String jogadorId = documento.getObject("visaoPrivada")
				.flatMap(privada -> privada.getString("jogador"))
				.orElse(documento.getString("jogador").orElse(""));
		return deDocumento(jogadorId, documento);
	}

	public static ModeloPartida deDocumento(String jogadorId, ObjetoJson documento) {
		Objects.requireNonNull(documento, "documento é obrigatório");
		ObjetoApresentacao completo = ObjetoApresentacao.de(documento);
		ObjetoApresentacao publica = completo.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao privada = completo.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		String id = jogadorId == null || jogadorId.isBlank()
				? privada.getString("jogador").orElse("")
				: jogadorId;
		PreparacaoApresentacao preparacao = PreparacaoApresentacao.de(completo.getObject("preparacao").orElse(null));
		DecisaoApresentacao decisao = DecisaoApresentacao.de(primeiroObjeto(completo, privada, "decisaoPendente"));
		String aguardando = completo.getString("aguardandoJogador")
				.or(() -> publica.getString("aguardandoJogador")).orElse("");
		return new ModeloPartida(id, publica, privada, completo, preparacao, decisao, aguardando, Map.of());
	}

	public static ModeloPartida dePartes(ObjetoJson publica, ObjetoJson privada) {
		ObjetoJson.Builder documento = ObjetoJson.builder();
		if (publica != null) {
			documento.put("visaoPublica", publica);
		}
		if (privada != null) {
			documento.put("visaoPrivada", privada);
		}
		return deDocumento(documento.build());
	}

	public static ModeloPartida dePartes(ObjetoApresentacao publica, ObjetoApresentacao privada) {
		ObjetoJson.Builder documento = ObjetoJson.builder();
		if (publica != null) {
			documento.put("visaoPublica", publica.paraObjetoJson());
		}
		if (privada != null) {
			documento.put("visaoPrivada", privada.paraObjetoJson());
		}
		return deDocumento(documento.build());
	}

	private static DecisaoApresentacao deDecisaoDominio(Partida.DecisaoPendente decisao) {
		return new DecisaoApresentacao(decisao.id(), decisao.jogadorId(), decisao.descricao(),
				decisao.opcoes(), decisao.dadosSelecionaveis());
	}

	private static ObjetoApresentacao primeiroObjeto(ObjetoApresentacao principal, ObjetoApresentacao privada,
			String chave) {
		return principal.getObject(chave)
				.or(() -> privada.getObject(chave))
				.orElse(null);
	}

	public ModeloPartida comNomesJogadores(Map<String, String> nomes) {
		if (nomes == null || nomes.isEmpty()) {
			return this;
		}
		LinkedHashMap<String, String> combinados = new LinkedHashMap<>(nomesJogadores);
		combinados.putAll(nomes);
		return new ModeloPartida(jogadorId, publica, privada, documento, preparacao, decisaoPendente,
				aguardandoJogador, combinados);
	}

	public String jogadorId() {
		return jogadorId;
	}

	public ObjetoApresentacao publica() {
		return publica;
	}

	public ObjetoApresentacao privada() {
		return privada;
	}

	public ObjetoApresentacao documento() {
		return documento;
	}

	public PreparacaoApresentacao preparacao() {
		return preparacao;
	}

	public DecisaoApresentacao decisaoPendente() {
		return decisaoPendente;
	}

	public String aguardandoJogador() {
		return aguardandoJogador;
	}

	public Map<String, String> nomesJogadores() {
		return nomesJogadores;
	}

	public String estado() {
		return publica.getString("estado").orElse("");
	}

	public String jogadorAtivo() {
		return publica.getString("jogadorAtivo").orElse("");
	}

	public int acoesRestantes() {
		return publica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
	}

	public boolean emCombate() {
		return publica.getBoolean("emCombate").orElse(false);
	}

	public boolean encerrada() {
		return "ENCERRADA".equalsIgnoreCase(estado());
	}

	public Set<String> atividadesPortoUtilizadas() {
		ObjetoApresentacao porto = privada.getObject("porto").orElse(null);
		if (porto == null) {
			return Set.of();
		}
		Set<String> atividades = new LinkedHashSet<>();
		porto.getArray("atividadesUtilizadas").ifPresent(lista -> atividades.addAll(lista.textos()));
		return Set.copyOf(atividades);
	}

	public ObjetoJson paraObjetoJson() {
		return documento.paraObjetoJson();
	}

	public ObjetoApresentacao dadosDecisao() {
		ObjetoApresentacao decisao = primeiroObjeto(documento, privada, "decisaoPendente");
		return decisao == null ? ObjetoApresentacao.empty() : decisao;
	}

	// Delegações de leitura estrutural para modelos ainda com acesso dinâmico.

	public ValorApresentacao get(String chave) {
		return documento.get(chave);
	}

	public Optional<String> getString(String chave) {
		return documento.getString(chave);
	}

	public Optional<ObjetoApresentacao> getObject(String chave) {
		return documento.getObject(chave);
	}

	public Optional<ListaApresentacao> getArray(String chave) {
		return documento.getArray(chave);
	}

	public Optional<Boolean> getBoolean(String chave) {
		return documento.getBoolean(chave);
	}

	public Optional<BigDecimal> getNumber(String chave) {
		return documento.getNumber(chave);
	}

	public Set<String> keys() {
		return documento.keys();
	}

	public boolean contains(String chave) {
		return documento.contains(chave);
	}

	public boolean isEmpty() {
		return documento.isEmpty();
	}

	@Override
	public boolean equals(Object outro) {
		return outro instanceof ModeloPartida modelo && jogadorId.equals(modelo.jogadorId)
				&& documento.equals(modelo.documento);
	}

	@Override
	public int hashCode() {
		return Objects.hash(jogadorId, documento);
	}

	@Override
	public String toString() {
		return "ModeloPartida[" + jogadorId + "]";
	}

	/** Utilitário interno para conversões de valores neutros já autorizados. */
	public static List<String> textos(ValorJson valor) {
		if (!(valor instanceof ListaJson lista)) {
			return List.of();
		}
		List<String> textos = new java.util.ArrayList<>();
		for (ValorJson item : lista.values()) {
			if (item instanceof com.dsg.nexusmod.mermar.dominio.json.TextoJson texto
					&& !texto.value().isBlank()) {
				textos.add(texto.value());
			}
		}
		return List.copyOf(textos);
	}
}
