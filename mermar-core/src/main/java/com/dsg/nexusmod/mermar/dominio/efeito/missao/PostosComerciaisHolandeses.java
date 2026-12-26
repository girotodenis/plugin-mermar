package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum PostosComerciaisHolandeses implements EfeitoMissao {
	INSTANCIA;

	@Override
	public Optional<ResultadoProgresso> progresso(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, Missao missao, String portoId) {
		Porto porto = contexto.porto(portoId).orElse(null);
		if (porto == null || porto.nacao() == Nacao.HOLANDA) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					"Postos comerciais só podem ser estabelecidos em portos não holandeses");
		}
		Set<String> portos = contexto.portosMissao(jogadorId, missao.id());
		int necessarios = missao.parametroInteiro("postos", 4);
		if (portos.size() >= necessarios) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Todos os postos já foram estabelecidos; conclua a missão em "
							+ missao.localConclusao().orElse(""));
		}
		if (portos.contains(portoId)) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Já existe um posto comercial neste porto");
		}
		contexto.exigirAtividadeMissaoNaoUsada(jogadorId, sequencia);
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA,
				"MISSAO:" + missao.id() + ":POSTO");
		contexto.registrarAtividadeMissao(jogadorId);
		int ouroRecebido = 0;
		if (teste.sucesso()) {
			contexto.adicionarPostoMissao(jogadorId, missao.id(), portoId);
			ouroRecebido = Math.max(0, missao.parametroInteiro("valor-por-posto", 0));
			contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) + ouroRecebido);
		}
		return Optional.of(new ResultadoProgresso(teste, ouroRecebido,
				contexto.portosMissao(jogadorId, missao.id()).size(), necessarios));
	}

	@Override
	public void validarConclusaoPorto(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao, String portoId) {
		int necessarios = missao.parametroInteiro("postos", 4);
		Set<String> portos = contexto.portosMissao(jogadorId, missao.id());
		if (portos.size() < necessarios) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_INDISPONIVEL,
					"Missão " + missaoId + ": estabeleça " + necessarios + " postos antes de concluir ("
							+ portos.size() + " estabelecidos)");
		}
	}

	@Override
	public void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
		builder.put("postos", BigDecimal.valueOf(missao.parametroInteiro("postos", 4)));
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		Set<String> portos = contexto.portosMissao(jogadorId, missao.id());
		builder.put("postosEstabelecidos", BigDecimal.valueOf(portos.size()))
				.put("postosNecessarios", BigDecimal.valueOf(missao.parametroInteiro("postos", 4)))
				.putStrings("portosComPostos", List.copyOf(portos));
	}
}
