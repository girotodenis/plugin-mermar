package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "O covarde": escolha entre duas opções:
 * <ul>
 *   <li>opção {@code opcao-1}: 5 ouros e até 4 cargas sacadas do baralho;</li>
 *   <li>opção {@code opcao-2}: 10 ouros adicionais e recompensa INGLATERRA +2
 *   níveis.</li>
 * </ul>
 */
public enum OoCovarde implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		String opcao1 = rumor.metadado("opcao-1");
		String opcao2 = rumor.metadado("opcao-2");
		String descricao = "Rumor " + rumor.id() + " (O covarde): escolher efeito";
		contexto.solicitarEscolhaRumor(jogadorId, rumor, descricao, List.of(opcao1, opcao2),
				DadosEscolhaRumor.vazios());
		return new ResultadoEfeitoRumor(true, "Escolha pendente: " + descricao);
	}

	@Override
	public String aplicarEscolha(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		return aplicarOpcao(contexto, jogadorId, rumor, opcao);
	}

	private static String aplicarOpcao(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor, String opcao) {
		String opcao1 = rumor.metadado("opcao-1");
		if (opcao.equals(opcao1)) {
			RumorApoio.concederOuro(contexto, jogadorId, 5);
			int cargas = contexto.concederCargasDoBaralho(jogadorId, 4);
			return "O covarde: opção 1 (5 ouros e " + cargas + " carga(s))";
		}
		RumorApoio.concederOuro(contexto, jogadorId, 10);
		int antes = contexto.recompensaDe(jogadorId, Nacao.INGLATERRA);
		int depois = contexto.definirRecompensa(jogadorId, Nacao.INGLATERRA, antes + 2);
		return "O covarde: opção 2 (10 ouros adicionais e recompensa INGLATERRA nível " + depois + ")";
	}
}
