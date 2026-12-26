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

	public ObjetoJson paraJson() {
		return conteudo;
	}

	public ObjetoJson paraDocumento() {
		return conteudo;
	}

	public String partida() {
		return conteudo.getString("partida").orElse("");
	}

	public long versao() {
		return conteudo.getNumber("versao").map(BigDecimal::longValue).orElse(0L);
	}

	public String estado() {
		return conteudo.getString("estado").orElse("");
	}

	public boolean encerrada() {
		return "ENCERRADA".equalsIgnoreCase(estado());
	}

	public int rodada() {
		return conteudo.getNumber("rodada").map(BigDecimal::intValue).orElse(0);
	}

	public String jogadorAtivo() {
		return conteudo.getString("jogadorAtivo").orElse("");
	}

	public int acoesRestantes() {
		return conteudo.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
	}

	public String aguardandoJogador() {
		return conteudo.getString("aguardandoJogador").orElse("");
	}

	public Optional<ObjetoJson> decisaoPendente() {
		return conteudo.getObject("decisaoPendente");
	}
}
