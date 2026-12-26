package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum Interrogar implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (!contexto.possuiPreparacao()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Interrogar exige preparação com baralho de rumor");
		}
		Optional<Carta> comprada = contexto.comprarCarta(TipoCarta.RUMOR);
		if (comprada.isEmpty()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.CONTEUDO_INSUFICIENTE,
					"Sem cartas de rumor para Interrogar");
		}
		Rumor novo = new Rumor(comprada.get());
		Rumor atual = contexto.rumorSecretoPrincipal(jogadorId);
		if (atual == null) {
			contexto.adicionarRumorSecreto(jogadorId, novo);
			return new ResultadoEfeitoGloria(false, "Interrogar: rumor " + novo.id() + " obtido",
					ObjetoJson.builder().put("rumor", novo.id()).build());
		}
		List<String> opcoes = List.of(atual.id(), novo.id());
		String descricao = "Interrogar: escolher rumor para conservar";
		contexto.solicitarEscolhaGloria(jogadorId, gloria, descricao, opcoes,
				new DadosEscolhaGloria(atual, novo));
		return new ResultadoEfeitoGloria(true, "Escolha pendente: " + descricao, ObjetoJson.empty());
	}

	@Override
	public String aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		Rumor atual = dados.rumorAtual();
		Rumor novo = dados.rumorNovo();
		contexto.removerRumorSecreto(jogadorId, atual.id());
		if (novo.id().equals(opcao)) {
			contexto.adicionarRumorSecreto(jogadorId, novo);
			return "Interrogar: rumor " + novo.id() + " conservado";
		}
		contexto.adicionarRumorSecreto(jogadorId, atual);
		contexto.descartarCartaRumor(novo.carta());
		return "Interrogar: rumor " + atual.id() + " conservado";
	}
}
