package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/** Visão pública da partida: idêntica para todos os participantes. */
public record VisaoPublica(ObjetoJson conteudo) {

	public VisaoPublica {
		conteudo = Objects.requireNonNull(conteudo, "conteúdo da visão pública é obrigatório").copia();
	}

	/** Conteúdo público serializável (cópia defensiva). */
	public ObjetoJson paraJson() {
		return conteudo;
	}

	/** Alias de {@link #paraJson()} para adaptadores de transporte. */
	public ObjetoJson paraDocumento() {
		return conteudo;
	}

	/** Id da partida (vazio quando ausente). */
	public String partida() {
		return conteudo.getString("partida").orElse("");
	}

	/** Versão monotônica do estado público (0 quando ausente). */
	public long versao() {
		return conteudo.getNumber("versao").map(BigDecimal::longValue).orElse(0L);
	}

	/** Estado textual da partida (vazio quando ausente). */
	public String estado() {
		return conteudo.getString("estado").orElse("");
	}

	/** Indica se a partida está encerrada. */
	public boolean encerrada() {
		return "ENCERRADA".equalsIgnoreCase(estado());
	}

	/** Número da rodada atual (0 quando ausente). */
	public int rodada() {
		return conteudo.getNumber("rodada").map(BigDecimal::intValue).orElse(0);
	}

	/** Jogador com o turno ativo (vazio quando nenhum). */
	public String jogadorAtivo() {
		return conteudo.getString("jogadorAtivo").orElse("");
	}

	/** Ações restantes do jogador ativo (0 quando ausente). */
	public int acoesRestantes() {
		return conteudo.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
	}

	/** Jogador aguardado para prosseguir (vazio quando nenhum). */
	public String aguardandoJogador() {
		return conteudo.getString("aguardandoJogador").orElse("");
	}

	/** Decisão pendente pública, se houver. */
	public Optional<ObjetoJson> decisaoPendente() {
		return conteudo.getObject("decisaoPendente");
	}
}
