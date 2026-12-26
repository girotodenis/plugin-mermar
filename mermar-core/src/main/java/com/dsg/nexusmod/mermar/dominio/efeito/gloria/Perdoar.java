package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum Perdoar implements EfeitoGloria {
	INSTANCIA;

	private static final int CUSTO_PERDAO_POR_NIVEL = 3;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (!contexto.possuiTabuleiro()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"A partida não possui tabuleiro para perdão de recompensas");
		}
		List<Nacao> nacoes = new ArrayList<>();
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA && contexto.recompensaDe(jogadorId, nacao) > 0) {
				nacoes.add(nacao);
			}
		}
		if (nacoes.isEmpty()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
					"Perdão sem recompensas para remover");
		}
		if (contexto.saldoDisponivelNoPorto(jogadorId) < CUSTO_PERDAO_POR_NIVEL) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Perdão exige " + CUSTO_PERDAO_POR_NIVEL + " ouros por nível de recompensa");
		}
		if (nacoes.size() == 1) {
			return aplicarNacao(contexto, jogadorId, nacoes.get(0));
		}
		List<String> opcoes = nacoes.stream().map(Enum::name).toList();
		String descricao = "Perdão: escolher nação para remover recompensas";
		contexto.solicitarEscolhaGloria(jogadorId, gloria, descricao, opcoes,
				DadosEscolhaGloria.vazios());
		return new ResultadoEfeitoGloria(true, "Escolha pendente: " + descricao, ObjetoJson.empty());
	}

	@Override
	public String aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		try {
			return aplicarNacao(contexto, jogadorId, Nacao.valueOf(opcao)).detalhe();
		} catch (IllegalArgumentException e) {
			return "Perdão: nação inválida " + opcao;
		}
	}

	private static ResultadoEfeitoGloria aplicarNacao(ContextoEfeitoGloria contexto, String jogadorId, Nacao nacao) {
		int nivel = contexto.recompensaDe(jogadorId, nacao);
		if (nivel <= 0) {
			return new ResultadoEfeitoGloria(false,
					"Perdão: " + nacao.name() + " sem recompensa para remover", ObjetoJson.empty());
		}
		int disponivel = contexto.saldoDisponivelNoPorto(jogadorId);
		int remover = Math.min(nivel, disponivel / CUSTO_PERDAO_POR_NIVEL);
		if (remover <= 0) {
			return new ResultadoEfeitoGloria(false,
					"Perdão: ouro insuficiente para remover recompensa de " + nacao.name(), ObjetoJson.empty());
		}
		int pago = remover * CUSTO_PERDAO_POR_NIVEL;
		contexto.debitarOuroNoPorto(jogadorId, pago);
		int restante = contexto.removerRecompensa(jogadorId, nacao, remover);
		contexto.incrementarVersao();
		String detalhe = "Perdão: removeu " + remover + " nível(is) de recompensa " + nacao.name()
				+ " por " + pago + " ouros; nível restante " + restante;
		ObjetoJson extra = ObjetoJson.builder()
				.put("nacao", nacao.name())
				.put("niveisRemovidos", BigDecimal.valueOf(remover))
				.put("ouroPago", BigDecimal.valueOf(pago))
				.build();
		return new ResultadoEfeitoGloria(false, detalhe, extra);
	}
}
