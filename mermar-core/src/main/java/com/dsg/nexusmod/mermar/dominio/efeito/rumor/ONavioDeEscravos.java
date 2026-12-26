package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import java.util.List;
import java.util.Map;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

public enum ONavioDeEscravos implements EfeitoRumor {
	INSTANCIA;

	private static final String OPCAO_REIVINDICAR_NAVIO = "reivindicar-navio";

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		Tripulacao combate = contexto.iniciarCombateTripulacao(jogadorId, "RUMOR:" + rumor.id(),
				rumor.parametroInteiro("adversario-tripulacao", 0),
				rumor.parametroInteiro("adversario-lideranca", 0));
		if (contexto.capitaoMorto(jogadorId)) {
			return new ResultadoEfeitoRumor(false,
					"O navio de escravos: derrota no combate de tripulação; capitão morreu", 0);
		}
		if (contexto.recompensaDe(jogadorId, Nacao.ESPANHA) > 0) {
			String opcao1 = OPCAO_REIVINDICAR_NAVIO;
			String opcao2 = rumor.metadado("opcao-2").isBlank() ? "15-ouros" : rumor.metadado("opcao-2");
			String descricao = "Rumor " + rumor.id() + " (O navio de escravos): escolher efeito";
			contexto.solicitarEscolhaRumor(jogadorId, rumor, descricao, List.of(opcao1, opcao2),
					DadosEscolhaRumor.vazios());
			return new ResultadoEfeitoRumor(true, "Escolha pendente: " + descricao);
		}
		RumorApoio.concederOuro(contexto, jogadorId, 15);
		return new ResultadoEfeitoRumor(false,
				"O navio de escravos: sobreviveu ao combate; sem recompensa ESPANHA, recebeu 15 ouros", 15);
	}

	@Override
	public String aplicarEscolha(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		return opcao.equals(OPCAO_REIVINDICAR_NAVIO)
				? "O navio de escravos: navio reivindicado (" + contexto.reivindicarNavio(jogadorId,
						TipoNavio.GALEAO, Map.of()) + ")"
				: receberQuinzeOuros(contexto, jogadorId);
	}

	private static String receberQuinzeOuros(ContextoEfeitoRumor contexto, String jogadorId) {
		RumorApoio.concederOuro(contexto, jogadorId, 15);
		return "O navio de escravos: 15 ouros recebidos";
	}
}
