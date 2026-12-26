package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

public enum CargaPreciosa implements EfeitoMissao {
	INSTANCIA;

	@Override
	public void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
		int seguro = missao.parametroInteiro("seguro-ouro", 0);
		if (contexto.ouroDe(jogadorId) < seguro) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Missão " + missaoId + " exige pagar seguro de " + seguro
							+ " ouros antes da reivindicação");
		}
	}

	@Override
	public int pagarSeguroReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		int seguro = missao.parametroInteiro("seguro-ouro", 0);
		if (seguro > 0) {
			contexto.definirOuro(jogadorId, Math.max(0, contexto.ouroDe(jogadorId) - seguro));
		}
		return seguro;
	}

	@Override
	public boolean validarPortoConclusaoProprio(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, String missaoId, Missao missao, String portoId) {
		Optional<String> localConclusao = missao.localConclusao();
		boolean opcaoA = localConclusao.isPresent() && portoId.equals(localConclusao.get());
		boolean portoFrances = contexto.portoEhFrances(portoId);
		if (!opcaoA && !portoFrances) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					"Missão " + missaoId + " deve ser concluída em "
							+ localConclusao.orElse("porto francês") + " ou em porto francês");
		}
		return true;
	}

	@Override
	public RecompensaConclusao recompensaConclusao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, String portoId, int ouroBase) {
		Optional<String> localConclusao = missao.localConclusao();
		boolean opcaoA = localConclusao.isPresent() && portoId.equals(localConclusao.get());
		if (opcaoA) {
			return new RecompensaConclusao(missao.parametroInteiro("recompensa-opcao-a", ouroBase), null);
		}
		return new RecompensaConclusao(missao.parametroInteiro("recompensa-opcao-b", ouroBase),
				contexto.nacaoDe(missao.metadado("recompensa-opcao-b-nacao")));
	}
}
