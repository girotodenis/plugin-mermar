package com.dsg.nexusmod.mermar.apresentacao;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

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

	/**
	 * @return modelo vazio (sem jogador, visões vazias, preparação ausente, sem
	 *         decisão pendente, aguardando vazio e sem nomes de jogadores)
	 */
	public static ModeloPartida vazia() {
		return new ModeloPartida("", ObjetoApresentacao.empty(), ObjetoApresentacao.empty(),
				ObjetoApresentacao.empty(), PreparacaoApresentacao.ausente(), null, "", Map.of());
	}

	/**
	 * Constrói o snapshot sem mapa de nomes de jogadores.
	 *
	 * @param visao visão autorizada do jogador
	 * @return snapshot de apresentação
	 */
	public static ModeloPartida de(VisaoJogador visao) {
		return de(visao, Map.of());
	}

	/**
	 * Constrói o snapshot autorizado a partir da visão do jogador: converte as
	 * visões pública, privada e o documento para modelos neutros, extrai a
	 * preparação quando presente, prioriza a decisão tipada do domínio e recorre
	 * à decisão do documento/visão privada quando ausente, e associa os nomes de
	 * jogadores conhecidos.
	 *
	 * @param visao          visão autorizada para o próprio jogador
	 * @param nomesJogadores nomes por id de jogador (pode ser {@code null})
	 * @return snapshot de apresentação
	 * @throws NullPointerException se {@code visao} for {@code null}
	 */
	public static ModeloPartida de(VisaoJogador visao, Map<String, String> nomesJogadores) {
		Objects.requireNonNull(visao, "visão autorizada é obrigatória");
		ObjetoApresentacao publica = ObjetoApresentacao.de(visao.visaoPublica().paraJson());
		ObjetoApresentacao privada = ObjetoApresentacao.de(visao.visaoPrivada().paraJson());
		ObjetoApresentacao documento = ObjetoApresentacao.de(visao.paraDocumento());
		PreparacaoApresentacao preparacao = visao.preparacao()
				.map(prep -> new PreparacaoApresentacao(true,
						ObjetoApresentacao.de(prep.publica()), ObjetoApresentacao.de(prep.privada())))
				.orElse(PreparacaoApresentacao.ausente());
		// Prefere a decisão tipada do domínio; sem ela, procura no documento/privada.
		DecisaoApresentacao decisao = visao.decisaoPendente()
				.map(ModeloPartida::deDecisaoDominio)
				.orElseGet(() -> DecisaoApresentacao.de(primeiroObjeto(documento, privada, "decisaoPendente")));
		return new ModeloPartida(visao.jogadorId(), publica, privada, documento, preparacao, decisao,
				visao.aguardandoJogador(), nomesJogadores);
	}

	/**
	 * Constrói o snapshot a partir do documento neutro, deduzindo o jogador de
	 * {@code visaoPrivada.jogador} ou, na falta, do campo raiz {@code jogador}.
	 *
	 * @param documento documento neutro da visão
	 * @return snapshot de apresentação
	 * @throws NullPointerException se {@code documento} for {@code null}
	 */
	public static ModeloPartida deDocumento(ObjetoJson documento) {
		Objects.requireNonNull(documento, "documento é obrigatório");
		String jogadorId = documento.getObject("visaoPrivada")
				.flatMap(privada -> privada.getString("jogador"))
				.orElse(documento.getString("jogador").orElse(""));
		return deDocumento(jogadorId, documento);
	}

	/**
	 * Constrói o snapshot a partir do documento neutro e de um jogador explícito.
	 * Lê {@code visaoPublica} e {@code visaoPrivada}, extrai a preparação e a
	 * decisão pendente (documento com fallback na visão privada) e o campo
	 * {@code aguardandoJogador} (documento com fallback na visão pública). O id
	 * explícito prevalece quando não em branco; caso contrário usa
	 * {@code visaoPrivada.jogador}.
	 *
	 * @param jogadorId id do dono do snapshot (pode ser {@code null}/em branco)
	 * @param documento documento neutro da visão
	 * @return snapshot de apresentação sem nomes de jogadores
	 * @throws NullPointerException se {@code documento} for {@code null}
	 */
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
		// O documento tem precedência sobre a visão pública para o jogador aguardado.
		String aguardando = completo.getString("aguardandoJogador")
				.or(() -> publica.getString("aguardandoJogador")).orElse("");
		return new ModeloPartida(id, publica, privada, completo, preparacao, decisao, aguardando, Map.of());
	}

	/**
	 * Monta um documento sintético com {@code visaoPublica} e
	 * {@code visaoPrivada} (partes nulas são omitidas) e o converte via
	 * {@link #deDocumento(ObjetoJson)}.
	 *
	 * @param publica visão pública JSON neutra (pode ser {@code null})
	 * @param privada visão privada JSON neutra (pode ser {@code null})
	 * @return snapshot de apresentação
	 */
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

	/**
	 * Monta um documento sintético a partir de visões de apresentação e o
	 * converte via {@link #deDocumento(ObjetoJson)}. Partes nulas são omitidas.
	 *
	 * @param publica visão pública (pode ser {@code null})
	 * @param privada visão privada (pode ser {@code null})
	 * @return snapshot de apresentação
	 */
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

	/**
	 * Retorna uma nova instância combinando os nomes atuais com os informados
	 * (nomes novos sobrescrevem os existentes), sem alterar a instância atual.
	 *
	 * @param nomes nomes por id de jogador (pode ser {@code null}/vazio)
	 * @return nova instância com os nomes combinados ou {@code this}
	 */
	public ModeloPartida comNomesJogadores(Map<String, String> nomes) {
		if (nomes == null || nomes.isEmpty()) {
			return this;
		}
		LinkedHashMap<String, String> combinados = new LinkedHashMap<>(nomesJogadores);
		combinados.putAll(nomes);
		return new ModeloPartida(jogadorId, publica, privada, documento, preparacao, decisaoPendente,
				aguardandoJogador, combinados);
	}

	/**
	 * @return id do jogador dono do snapshot (string vazia quando desconhecido)
	 */
	public String jogadorId() {
		return jogadorId;
	}

	/**
	 * @return visão pública autorizada em modelo neutro
	 */
	public ObjetoApresentacao publica() {
		return publica;
	}

	/**
	 * @return visão privada do próprio jogador em modelo neutro
	 */
	public ObjetoApresentacao privada() {
		return privada;
	}

	/**
	 * @return documento completo autorizado em modelo neutro
	 */
	public ObjetoApresentacao documento() {
		return documento;
	}

	/**
	 * @return preparação autorizada ou {@link PreparacaoApresentacao#ausente()}
	 */
	public PreparacaoApresentacao preparacao() {
		return preparacao;
	}

	/**
	 * @return decisão pendente autorizada ou {@code null} quando não há decisão
	 */
	public DecisaoApresentacao decisaoPendente() {
		return decisaoPendente;
	}

	/**
	 * @return id do jogador aguardado pela partida ou string vazia
	 */
	public String aguardandoJogador() {
		return aguardandoJogador;
	}

	/**
	 * @return mapa imutável de nomes de jogadores por id
	 */
	public Map<String, String> nomesJogadores() {
		return nomesJogadores;
	}

	/**
	 * @return estado público da partida ou string vazia
	 */
	public String estado() {
		return publica.getString("estado").orElse("");
	}

	/**
	 * @return id do jogador ativo na visão pública ou string vazia
	 */
	public String jogadorAtivo() {
		return publica.getString("jogadorAtivo").orElse("");
	}

	/**
	 * @return ações restantes do jogador ativo (default {@code 0})
	 */
	public int acoesRestantes() {
		return publica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
	}

	/**
	 * @return {@code true} quando a visão pública indica {@code emCombate}
	 */
	public boolean emCombate() {
		return publica.getBoolean("emCombate").orElse(false);
	}

	/**
	 * @return {@code true} quando o estado público é {@code ENCERRADA}
	 *         (comparação sem diferenciar caixa)
	 */
	public boolean encerrada() {
		return "ENCERRADA".equalsIgnoreCase(estado());
	}

	/**
	 * Lê os textos não em branco de
	 * {@code visaoPrivada.porto.atividadesUtilizadas}.
	 *
	 * @return conjunto imutável de atividades já utilizadas no porto; vazio se
	 *         não houver porto na visão privada
	 */
	public Set<String> atividadesPortoUtilizadas() {
		ObjetoApresentacao porto = privada.getObject("porto").orElse(null);
		if (porto == null) {
			return Set.of();
		}
		Set<String> atividades = new LinkedHashSet<>();
		porto.getArray("atividadesUtilizadas").ifPresent(lista -> atividades.addAll(lista.textos()));
		return Set.copyOf(atividades);
	}

	/**
	 * @return documento completo convertido para JSON neutro, preservando a
	 *         ordem das chaves
	 */
	public ObjetoJson paraObjetoJson() {
		return documento.paraObjetoJson();
	}

	/**
	 * @return objeto {@code decisaoPendente} do documento (com fallback na visão
	 *         privada) ou objeto vazio quando não há decisão
	 */
	public ObjetoApresentacao dadosDecisao() {
		ObjetoApresentacao decisao = primeiroObjeto(documento, privada, "decisaoPendente");
		return decisao == null ? ObjetoApresentacao.empty() : decisao;
	}

	// Delegações de leitura estrutural para modelos ainda com acesso dinâmico.

	/**
	 * @param chave chave consultada no documento
	 * @return valor bruto da chave ou {@code null} se ausente
	 */
	public ValorApresentacao get(String chave) {
		return documento.get(chave);
	}

	/**
	 * @param chave chave consultada no documento
	 * @return texto da chave, se presente e do tipo texto
	 */
	public Optional<String> getString(String chave) {
		return documento.getString(chave);
	}

	/**
	 * @param chave chave consultada no documento
	 * @return objeto filho da chave, se presente
	 */
	public Optional<ObjetoApresentacao> getObject(String chave) {
		return documento.getObject(chave);
	}

	/**
	 * @param chave chave consultada no documento
	 * @return lista filha da chave, se presente
	 */
	public Optional<ListaApresentacao> getArray(String chave) {
		return documento.getArray(chave);
	}

	/**
	 * @param chave chave consultada no documento
	 * @return booleano da chave, se presente
	 */
	public Optional<Boolean> getBoolean(String chave) {
		return documento.getBoolean(chave);
	}

	/**
	 * @param chave chave consultada no documento
	 * @return número da chave, se presente
	 */
	public Optional<BigDecimal> getNumber(String chave) {
		return documento.getNumber(chave);
	}

	/**
	 * @return chaves do documento na ordem de inserção
	 */
	public Set<String> keys() {
		return documento.keys();
	}

	/**
	 * @param chave chave consultada no documento
	 * @return {@code true} se a chave existir no documento
	 */
	public boolean contains(String chave) {
		return documento.contains(chave);
	}

	/**
	 * @return {@code true} se o documento não possuir chaves
	 */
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
}
