package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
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

	public String jogadorId() {
		return jogadorId;
	}

	public VisaoPublica visaoPublica() {
		return publica;
	}

	public VisaoPrivada visaoPrivada() {
		return privada;
	}

	public Optional<VisaoPreparacao> preparacao() {
		return Optional.ofNullable(preparacao);
	}

	public Optional<Partida.DecisaoPendente> decisaoPendente() {
		return Optional.ofNullable(decisaoPendente);
	}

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

	/** Compatibilidade interna com testes existentes. */
	public ObjetoJson paraJson() {
		return documento;
	}

	public Optional<String> getString(String chave) {
		return documento.getString(chave);
	}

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
