package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria.UsoGloriaAnterior;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code APRENDIZ_ADEPTO}.
 *
 * <p>Repete o efeito da última carta de glória usada por outro jogador,
 * aplicando-a recursivamente via {@code aplicarEfeitoGloria}. Não pode repetir a
 * própria {@code APRENDIZ_ADEPTO} nem uma carta de especialista; cartas de
 * especialista são contratadas em ação de porto e não se resolvem como efeito
 * de glória. Se o efeito repetido abrir escolha pendente, a pendência é
 * propagada ao chamador. O wrapper não copia do resultado repetido os sinais
 * {@code manterCarta}/{@code devolverCartaAoBaralho}. Estratégia sem estado.</p>
 */
public enum AprendizAdepto implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Localiza o último uso de glória por outro jogador e aplica o mesmo efeito.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado com detalhe do efeito repetido, {@code escolhaPendente}
	 *         herdada e extra com {@code cartaRepetida}, {@code efeitoRepetido} e
	 *         {@code detalheRepetido}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code EVENTO_INVALIDO} se não houver uso anterior de outro jogador
	 *         ou se a carta repetível for {@code APRENDIZ_ADEPTO} ou de especialista
	 */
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
