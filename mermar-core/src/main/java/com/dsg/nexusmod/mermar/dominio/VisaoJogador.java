package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Snapshot autorizado de uma partida para um único destinatário. Reúne a
 * visão pública (idêntica para todos), a visão privada do próprio jogador, a
 * preparação secreta e a decisão pendente apenas quando pertencem a ele,
 * mantendo cópias defensivas e validação de identidade.
 */
public final class VisaoJogador {

	private final String jogadorId;
	private final VisaoPublica publica;
	private final VisaoPrivada privada;
	private final VisaoPreparacao preparacao;
	private final Partida.DecisaoPendente decisaoPendente;
	private final String aguardandoJogador;
	private final ObjetoJson documento;

	/**
	 * Monta o snapshot autorizado validando que as visões privada, de preparação
	 * e de decisão pendente pertencem ao destinatário e que o documento contém
	 * exatamente a visão pública e a privada informadas.
	 *
	 * @throws IllegalArgumentException quando há vazamento de dados de outro jogador ou documento inconsistente
	 */
	public VisaoJogador(String jogadorId, VisaoPublica publica, VisaoPrivada privada,
			VisaoPreparacao preparacao, Partida.DecisaoPendente decisaoPendente, String aguardandoJogador,
			ObjetoJson documento) {
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador da visão autorizada é obrigatório");
		}
		this.jogadorId = jogadorId;
		this.publica = Objects.requireNonNull(publica, "visão pública é obrigatória");
		this.privada = Objects.requireNonNull(privada, "visão privada é obrigatória");
		if (!privada.jogadorId().equals(jogadorId)) {
			throw new IllegalArgumentException("visão privada pertence a outro jogador");
		}
		if (preparacao != null && !preparacao.autorizadaPara(jogadorId)) {
			throw new IllegalArgumentException("visão de preparação pertence a outro jogador");
		}
		if (decisaoPendente != null && !decisaoPendente.jogadorId().equals(jogadorId)) {
			throw new IllegalArgumentException("decisão pendente pertence a outro jogador");
		}
		this.preparacao = preparacao;
		this.decisaoPendente = decisaoPendente;
		this.aguardandoJogador = aguardandoJogador == null ? "" : aguardandoJogador;
		this.documento = Objects.requireNonNull(documento, "documento da visão é obrigatório").copia();
		if (!documento.getObject("visaoPublica").map(publica.paraJson()::equals).orElse(false)) {
			throw new IllegalArgumentException("documento não contém a visão pública autorizada");
		}
		if (!documento.getObject("visaoPrivada").map(privada.paraJson()::equals).orElse(false)) {
			throw new IllegalArgumentException("documento não contém a visão privada autorizada");
		}
	}

	/**
	 * Reconstrói um snapshot autorizado a partir de um documento neutro vindo
	 * de adaptador de transporte. Ignora chaves de borda (como {@code sala}) e
	 * valida que a visão privada pertence ao destinatário informado.
	 */
	public static VisaoJogador deDocumento(String jogadorId, ObjetoJson documento) {
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador da visão autorizada é obrigatório");
		}
		Objects.requireNonNull(documento, "documento da visão é obrigatório");
		ObjetoJson publicaJson = documento.getObject("visaoPublica")
				.orElseThrow(() -> new IllegalArgumentException("documento sem visaoPublica"));
		ObjetoJson privadaJson = documento.getObject("visaoPrivada")
				.orElseThrow(() -> new IllegalArgumentException("documento sem visaoPrivada"));
		String donoPrivada = privadaJson.getString("jogador").orElse("");
		if (!jogadorId.equals(donoPrivada)) {
			throw new IllegalArgumentException("visão privada pertence a outro jogador");
		}
		VisaoPublica publica = new VisaoPublica(publicaJson);
		VisaoPrivada privada = new VisaoPrivada(jogadorId, privadaJson);
		VisaoPreparacao preparacaoVisao = documento.getObject("preparacao")
				.map(prep -> new VisaoPreparacao(jogadorId,
						prep.getObject("publica").orElse(ObjetoJson.empty()),
						prep.getObject("privada").orElse(ObjetoJson.empty())))
				.orElse(null);
		ObjetoJson decisaoJson = documento.getObject("decisaoPendente")
				.or(() -> privadaJson.getObject("decisaoPendente"))
				.orElse(null);
		Partida.DecisaoPendente decisao = null;
		if (decisaoJson != null && !decisaoJson.isEmpty()) {
			String id = decisaoJson.getString("id").orElse("");
			String jogadorDecisao = decisaoJson.getString("jogador").orElse("");
			if (id.isBlank() || jogadorDecisao.isBlank()) {
				throw new IllegalArgumentException("decisão pendente sem identificação ou jogador");
			}
			if (!jogadorId.equals(jogadorDecisao)) {
				throw new IllegalArgumentException("decisão pendente pertence a outro jogador");
			}
			List<String> opcoes = decisaoJson.getArray("opcoes")
					.map(VisaoJogador::textosDaLista)
					.orElse(List.of());
			List<Integer> dados = decisaoJson.getArray("dadosSelecionaveis")
					.map(VisaoJogador::inteirosDaLista)
					.orElse(List.of());
			decisao = new Partida.DecisaoPendente(id, jogadorDecisao,
					decisaoJson.getString("descricao").orElse(""), opcoes, dados);
		}
		String aguardando = documento.getString("aguardandoJogador").orElse("");
		ObjetoJson.Builder conteudo = ObjetoJson.builder();
		for (String chave : documento.keys()) {
			if (!"sala".equals(chave)) {
				conteudo.put(chave, documento.get(chave));
			}
		}
		if (decisao != null && !documento.contains("decisaoPendente")) {
			conteudo.put("decisaoPendente", decisao.paraJson());
		}
		if (!documento.contains("visaoPrivada")) {
			conteudo.put("visaoPrivada", privadaJson);
		}
		if (!documento.contains("visaoPublica")) {
			conteudo.put("visaoPublica", publicaJson);
		}
		return new VisaoJogador(jogadorId, publica, privada, preparacaoVisao, decisao, aguardando,
				conteudo.build());
	}

	private static List<String> textosDaLista(ListaJson lista) {
		List<String> valores = new java.util.ArrayList<>();
		for (ValorJson valor : lista.values()) {
			if (valor instanceof com.dsg.nexusmod.mermar.dominio.json.TextoJson texto) {
				valores.add(texto.value());
			}
		}
		return List.copyOf(valores);
	}

	private static List<Integer> inteirosDaLista(ListaJson lista) {
		List<Integer> valores = new java.util.ArrayList<>();
		for (ValorJson valor : lista.values()) {
			if (valor instanceof com.dsg.nexusmod.mermar.dominio.json.NumeroJson numero) {
				valores.add(numero.value().intValue());
			}
		}
		return List.copyOf(valores);
	}

	/** Id do destinatário do snapshot. */
	public String jogadorId() {
		return jogadorId;
	}

	/** Visão pública (idêntica para todos os participantes). */
	public VisaoPublica visaoPublica() {
		return publica;
	}

	/** Visão privada exclusiva do destinatário. */
	public VisaoPrivada visaoPrivada() {
		return privada;
	}

	/** Visão de preparação autorizada para o destinatário, quando existir. */
	public Optional<VisaoPreparacao> preparacao() {
		return Optional.ofNullable(preparacao);
	}

	/** Decisão pendente destinada ao jogador, quando houver. */
	public Optional<Partida.DecisaoPendente> decisaoPendente() {
		return Optional.ofNullable(decisaoPendente);
	}

	/** Id do jogador aguardado para prosseguir (vazio quando nenhum). */
	public String aguardandoJogador() {
		return aguardandoJogador;
	}

	/** Documento autorizado; só pode ser entregue ao próprio destinatário. */
	public ObjetoJson paraJogador(String solicitanteId) {
		if (!jogadorId.equals(solicitanteId)) {
			throw new IllegalArgumentException("visão autorizada pertence a outro jogador");
		}
		return documento;
	}

	/** Documento completo já autorizado na origem (para adaptadores e testes). */
	public ObjetoJson paraDocumento() {
		return documento;
	}

	/** Acesso ao documento autorizado: valor textual da chave, se presente. */
	public Optional<String> getString(String chave) {
		return documento.getString(chave);
	}

	/** Acesso ao documento autorizado: valor bruto da chave. */
	public ValorJson get(String chave) {
		return documento.get(chave);
	}

	@Override
	public String toString() {
		return documento.toString();
	}

	public boolean contains(String chave) {
		return documento.contains(chave);
	}

	public Set<String> keys() {
		return documento.keys();
	}

	public Optional<ObjetoJson> getObject(String chave) {
		return documento.getObject(chave);
	}

	public Optional<ListaJson> getArray(String chave) {
		return documento.getArray(chave);
	}

	public Optional<Boolean> getBoolean(String chave) {
		return documento.getBoolean(chave);
	}

	public Optional<BigDecimal> getNumber(String chave) {
		return documento.getNumber(chave);
	}
}
