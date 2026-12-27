package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "Muitas bruxas": escolha entre manter a carta visível (efeito passivo
 * que dispensa teste/custo em recrutamento, especialista e rumor em qualquer
 * porto) e descartá-la por 10 ouros.
 *
 * <p>O fluxo de resolução trata este código como caso especial e adia a
 * decisão de manter/descartar a carta para a continuação; por isso a estratégia
 * informa o destino via {@code atualizarDestinoCartaRumor} e descarta a carta
 * apenas na opção 1. Na opção 2, além de manter a carta visível (uma vez), tenta
 * obter outro rumor do baralho.</p>
 */
public enum MuitasBruxas implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		String opcao1 = rumor.metadado("opcao-1");
		String opcao2 = rumor.metadado("opcao-2");
		String descricao = "Rumor " + rumor.id() + " (Muitas bruxas): escolher efeito";
		contexto.solicitarEscolhaRumor(jogadorId, rumor, descricao, List.of(opcao1, opcao2),
				DadosEscolhaRumor.vazios());
		return new ResultadoEfeitoRumor(true, "Escolha pendente: " + descricao);
	}

	@Override
	public String aplicarEscolha(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		String opcao1 = rumor.metadado("opcao-1");
		if (opcao.equals(opcao1)) {
			RumorApoio.concederOuro(contexto, jogadorId, 10);
			contexto.descartarCartaRumor(rumor.carta());
			contexto.atualizarDestinoCartaRumor(jogadorId, false, true);
			return "Muitas bruxas: opção 1 (10 ouros)";
		}
		// Opção 2: mantém a carta visível (apenas uma vez por jogador) e obtém outro rumor do baralho.
		if (!contexto.possuiEfeitoRumorVisivel(jogadorId, EfeitoCarta.MUITAS_BRUXAS)) {
			contexto.adicionarRumorVisivel(jogadorId, rumor);
			contexto.registrarMensagemPrivada(jogadorId,
					"Rumor " + rumor.id() + " (Muitas bruxas) mantido visível");
		}
		contexto.atualizarDestinoCartaRumor(jogadorId, true, false);
		Rumor novo = RumorApoio.obterRumorDoBaralho(contexto, jogadorId);
		return "Muitas bruxas: opção 2 (carta visível; recrutamento, especialista e rumor "
				+ "dispensam teste e custo em qualquer porto"
				+ (novo == null ? "" : "; rumor obtido: " + novo.id()) + ")";
	}
}
