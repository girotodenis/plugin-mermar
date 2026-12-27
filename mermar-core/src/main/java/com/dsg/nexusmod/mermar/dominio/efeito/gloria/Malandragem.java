package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeMalandragemEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum Malandragem implements EfeitoGloria {
	INSTANCIA;

	private static final int OURO_MALANDRAGEM = 5;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		PosicaoNavio posicao = contexto.posicaoDe(jogadorId).orElse(null);
		if (posicao == null || !posicao.emPorto()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Malandragem exige que o jogador esteja em um porto");
		}
		List<String> alvos = new ArrayList<>();
		for (String outro : contexto.jogadores()) {
			if (outro.equals(jogadorId)) {
				continue;
			}
			if (contexto.ouroDe(outro) >= OURO_MALANDRAGEM
					&& !protegidoContraMalandragem(contexto, outro)) {
				alvos.add(outro);
			}
		}
		if (alvos.isEmpty()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Malandragem sem alvo elegível (5 ouros e sem comissário de bordo)");
		}
		if (alvos.size() == 1) {
			return aplicarAlvo(contexto, jogadorId, alvos.get(0));
		}
		String descricao = "Malandragem: escolher jogador para roubar 5 ouros";
		contexto.solicitarEscolhaGloria(jogadorId, gloria, descricao, alvos,
				DadosEscolhaGloria.vazios());
		return new ResultadoEfeitoGloria(true, "Escolha pendente: " + descricao, ObjetoJson.empty());
	}

	@Override
	public String aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		return aplicarAlvo(contexto, jogadorId, opcao).detalhe();
	}

	private static boolean protegidoContraMalandragem(ContextoEfeitoGloria contexto, String jogadorId) {
		for (Especialista especialista : contexto.especialistasDe(jogadorId)) {
			if (RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ImunidadeMalandragemEspecialista.class).isPresent()) {
				return true;
			}
		}
		return false;
	}

	private static ResultadoEfeitoGloria aplicarAlvo(ContextoEfeitoGloria contexto, String jogadorId,
			String alvoId) {
		int ouroAlvo = contexto.ouroDe(alvoId);
		if (ouroAlvo < OURO_MALANDRAGEM) {
			return new ResultadoEfeitoGloria(false,
					"Malandragem: " + alvoId + " não possui 5 ouros", ObjetoJson.empty());
		}
		contexto.definirOuro(alvoId, ouroAlvo - OURO_MALANDRAGEM);
		contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) + OURO_MALANDRAGEM);
		contexto.registrarEventoPublico(jogadorId, "MALANDRAGEM",
				"Malandragem: " + jogadorId + " roubou 5 ouros de " + alvoId);
		contexto.registrarMensagemPrivada(alvoId, "Malandragem: perdeu 5 ouros para " + jogadorId);
		contexto.incrementarVersao();
		ObjetoJson extra = ObjetoJson.builder()
				.put("alvo", alvoId)
				.put("ouroRoubado", BigDecimal.valueOf(OURO_MALANDRAGEM))
				.build();
		return new ResultadoEfeitoGloria(false,
				"Malandragem: roubou 5 ouros de " + alvoId, extra);
	}
}
