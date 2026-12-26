package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria.UsoGloriaAnterior;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

public enum AprendizAdepto implements EfeitoGloria {
	INSTANCIA;

	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		UsoGloriaAnterior ultimo = contexto.ultimoUsoGloriaDeOutroJogador(jogadorId).orElse(null);
		if (ultimo == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Aprendiz adepto exige uma carta de glória usada por outro jogador");
		}
		if (EfeitoCarta.APRENDIZ_ADEPTO.equals(ultimo.efeito())
				|| ultimo.carta().detalhes().especialista() != null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.EVENTO_INVALIDO,
					"Aprendiz adepto não pode repetir esta carta: " + ultimo.carta().id());
		}
		ResultadoEfeitoGloria repetido = contexto.aplicarEfeitoGloria(jogadorId, sequencia,
				new Gloria(ultimo.carta()));
		ObjetoJson extra = ObjetoJson.builder()
				.put("cartaRepetida", ultimo.carta().id())
				.put("efeitoRepetido", ultimo.efeito())
				.put("detalheRepetido", repetido.detalhe())
				.build();
		return new ResultadoEfeitoGloria(repetido.escolhaPendente(),
				"Aprendiz adepto repetiu " + ultimo.carta().id() + ": " + repetido.detalhe(), extra);
	}
}
