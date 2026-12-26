package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum MercadoresFrancesesDevemMorrer implements EfeitoMissao {
	INSTANCIA;

	@Override
	public int bonusAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return nacionalidade == Nacao.FRANCA ? missao.parametroInteiro("bonus-por-evento", 5) : 0;
	}

	@Override
	public boolean contaEventoAtaqueMercante(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			Nacao nacionalidade) {
		return nacionalidade == Nacao.FRANCA;
	}

	@Override
	public Optional<ResultadoBonusEvento> bonusPorDerrotaMercadorFrances(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String motivo) {
		int bonus = missao.parametroInteiro("bonus-por-evento", 5);
		int eventos = contexto.incrementarContadorMissao(jogadorId, missao.id());
		if (bonus > 0) {
			contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) + bonus);
		}
		contexto.registrarMensagemPrivada(jogadorId,
				"Missão " + missao.id() + ": bônus de " + bonus + " ouros por " + motivo + " ("
						+ eventos + " evento(s)); glória de saque não é afetada");
		int necessarios = missao.parametroInteiro("eventos-necessarios", 3);
		return Optional.of(new ResultadoBonusEvento(bonus, eventos, eventos >= necessarios));
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		builder.put("eventosConcluidos", BigDecimal.valueOf(contexto.contadorMissao(jogadorId, missao.id())))
				.put("eventosNecessarios",
						BigDecimal.valueOf(missao.parametroInteiro("eventos-necessarios", 3)));
	}
}
