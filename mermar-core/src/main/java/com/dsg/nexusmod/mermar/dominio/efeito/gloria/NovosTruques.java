package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum NovosTruques implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (!contexto.possuiPreparacao()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Novos truques exige preparação com baralho de glória");
		}
		int embaralhadas = contexto.embaralharDescarteGloria();
		int compradas = 0;
		for (int i = 0; i < 2; i++) {
			Optional<Carta> carta = contexto.comprarCarta(TipoCarta.GLORIA);
			if (carta.isEmpty()) {
				break;
			}
			contexto.adicionarCartaGloria(jogadorId, carta.get());
			compradas++;
		}
		return new ResultadoEfeitoGloria(false,
				"Novos truques: embaralhou " + embaralhadas + " carta(s) e comprou " + compradas,
				ObjetoJson.builder().put("cartasEmbaralhadas", BigDecimal.valueOf(embaralhadas))
						.put("cartasCompradas", BigDecimal.valueOf(compradas))
						.put("devolverCartaAoBaralho", true).build());
	}
}
