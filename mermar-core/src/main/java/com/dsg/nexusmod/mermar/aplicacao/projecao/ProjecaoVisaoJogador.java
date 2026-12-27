package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.math.BigDecimal;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Partida.DecisaoPendente;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.VisaoPrivada;
import com.dsg.nexusmod.mermar.dominio.VisaoPublica;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/** Projeta o documento autorizado de um jogador a partir das visões pública e privada. */
public final class ProjecaoVisaoJogador {

	private final ProjecaoVisaoPublica projecaoVisaoPublica;
	private final ProjecaoVisaoPrivada projecaoVisaoPrivada;

	public ProjecaoVisaoJogador() {
		this(new ProjecaoVisaoPublica(), new ProjecaoVisaoPrivada());
	}

	ProjecaoVisaoJogador(ProjecaoVisaoPublica projecaoVisaoPublica,
			ProjecaoVisaoPrivada projecaoVisaoPrivada) {
		this.projecaoVisaoPublica = Objects.requireNonNull(projecaoVisaoPublica,
				"projeção da visão pública é obrigatória");
		this.projecaoVisaoPrivada = Objects.requireNonNull(projecaoVisaoPrivada,
				"projeção da visão privada é obrigatória");
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public VisaoJogador visaoJogador(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoJogador(acesso, jogadorId.value());
	}

	public VisaoJogador visaoJogador(Partida.AcessoVisao acesso, String jogadorId) {
		Objects.requireNonNull(acesso, "acesso à visão da partida é obrigatório");
		VisaoPublica publica = projecaoVisaoPublica.visaoPublica(acesso, jogadorId);
		VisaoPrivada privada = projecaoVisaoPrivada.visaoPrivada(acesso, jogadorId);
		VisaoPreparacao preparacaoVisao = acesso.visaoPreparacao(jogadorId).orElse(null);
		ObjetoJson privado = acesso.estadoPrivado(jogadorId);
		ObjetoJson.Builder builder = ObjetoJson.builder()
				.put("partida", acesso.id())
				.put("versao", BigDecimal.valueOf(acesso.versao()))
				.put("estado", acesso.encerrada() ? "ENCERRADA" : "EM_ANDAMENTO")
				.putStrings("jogadores", acesso.jogadores())
				.put("eventos", ProjecaoVisoesComuns.eventosJsonArray(acesso.eventos()))
				.put("privado", privado)
				.put("visaoPublica", publica.paraJson())
				.put("visaoPrivada", privada.paraJson());
		if (preparacaoVisao != null) {
			builder.put("preparacao", preparacaoVisao.paraJson());
		}
		DecisaoPendente decisaoPropria = null;
		String aguardando = "";
		DecisaoPendente decisaoAtual = acesso.decisaoPendente();
		if (decisaoAtual != null) {
			if (decisaoAtual.jogadorId().equals(jogadorId)) {
				decisaoPropria = decisaoAtual;
				builder.put("decisaoPendente", decisaoAtual.paraJson());
			} else {
				aguardando = decisaoAtual.jogadorId();
				builder.put("aguardandoJogador", aguardando);
			}
		}
		return new VisaoJogador(jogadorId, publica, privada, preparacaoVisao, decisaoPropria, aguardando,
				builder.build());
	}
}
