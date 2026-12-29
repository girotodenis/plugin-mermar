package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code TRAMAR}.
 *
 * <p>Transfere 1 nível de recompensa do jogador para outro jogador no mar. O
 * jogador escolhe a primeira nação em que possui recompensa e faz teste de
 * Influência ({@code CARTA_GLORIA}); em falha nada é transferido. Se o alvo não
 * for pirata, ele resiste com Influência no contexto
 * {@code CARTA_GLORIA_RESISTENCIA}; em sucesso da resistência, nada é
 * transferido. A recompensa transferida é adicionada com motivo
 * {@code GLORIA_TRAMAR}. Estratégia sem estado.</p>
 */
public enum Tramar implements EfeitoGloria {
	INSTANCIA;

	/**
	 * Executa os testes e transfere a recompensa quando vence as resistências.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado sem escolha pendente com {@code teste}, {@code transferida}
	 *         e, quando transferida, {@code alvo}, {@code nacao} e
	 *         {@code recompensaNivel}
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com
	 *         {@code ALVO_INVALIDO} sem outro jogador no mar ou
	 *         {@code RECOMPENSA_INVALIDA} sem recompensa para transferir
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		String alvo = GloriaApoio.outroJogadorNoMar(contexto, jogadorId);
		if (alvo == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Tramar exige outro jogador no mar");
		}
		Nacao nacao = GloriaApoio.primeiraNacaoComRecompensa(contexto, jogadorId);
		if (nacao == null) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
					"Tramar exige uma recompensa para transferir");
		}
		TestePericia teste = contexto.executarTestePericia(jogadorId, Pericia.INFLUENCIA, "CARTA_GLORIA");
		ObjetoJson.Builder extra = ObjetoJson.builder().put("teste", teste.paraJson());
		if (!teste.sucesso()) {
			return new ResultadoEfeitoGloria(false, "Tramar falhou no teste de Influência",
					extra.put("transferida", false).build());
		}
		if (!contexto.ehPirata(alvo)) {
			TestePericia resistencia = contexto.executarTestePericia(alvo, Pericia.INFLUENCIA,
					"CARTA_GLORIA_RESISTENCIA");
			extra.put("testeResistencia", resistencia.paraJson());
			if (resistencia.sucesso()) {
				return new ResultadoEfeitoGloria(false,
						"Tramar: " + alvo + " resistiu à transferência de recompensa",
						extra.put("transferida", false).put("resistiu", true).build());
			}
		}
		contexto.removerRecompensa(jogadorId, nacao, 1);
		int nivel = contexto.adicionarRecompensa(alvo, nacao, 1, "GLORIA_TRAMAR");
		return new ResultadoEfeitoGloria(false,
				"Tramar: recompensa de " + nacao.name() + " transferida para " + alvo,
				extra.put("transferida", true).put("alvo", alvo).put("nacao", nacao.name())
						.put("recompensaNivel", BigDecimal.valueOf(nivel)).build());
	}
}
