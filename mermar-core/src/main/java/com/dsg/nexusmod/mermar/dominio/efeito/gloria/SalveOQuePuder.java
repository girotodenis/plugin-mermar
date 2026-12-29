package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoPosBatalha;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoReparoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code SALVE_O_QUE_PUDER} (CARTA-GLORIA-46).
 *
 * <p>Imediatamente após vencer batalha naval ou ataque mercante, ou ao ser
 * adquirida, o jogador pode distribuir até 3 pontos de reparo entre os locais
 * danificados ({@code CASCO}, {@code CARGA}, {@code MASTROS}, {@code CANHOES},
 * {@code TRIPULACAO}). O ponto de tripulação recupera 1 tripulante até o
 * máximo do navio. A janela é aberta pelo orquestrador via
 * {@link EfeitoPosBatalha} e {@link EfeitoReparoGloria}; o uso direto fora
 * dessas janelas é rejeitado. Estratégia sem estado.</p>
 */
public enum SalveOQuePuder implements EfeitoGloria, EfeitoPosBatalha, EfeitoReparoGloria {
	INSTANCIA;

	/** Limite máximo de pontos reparados por uso. */
	public static final int LIMITE_REPAROS = 3;

	private static final List<LocalImpacto> LOCAIS = List.of(LocalImpacto.CASCO, LocalImpacto.CARGA,
			LocalImpacto.MASTROS, LocalImpacto.CANHOES, LocalImpacto.TRIPULACAO);

	@Override
	public Set<Momento> momentosDisponiveis() {
		return Set.of(Momento.APOS_COMBATE_NAVAL, Momento.APOS_ATAQUE_MERCANTE, Momento.AO_RECEBER_CARTA);
	}

	@Override
	public int limiteReparos(Gloria gloria) {
		return LIMITE_REPAROS;
	}

	@Override
	public List<LocalImpacto> locais() {
		return LOCAIS;
	}

	@Override
	public int danoReparavel(ContextoEfeitoGloria contexto, String jogadorId, LocalImpacto local) {
		if (local == LocalImpacto.TRIPULACAO) {
			Navio navio = contexto.navioDoJogador(jogadorId);
			if (navio != null) {
				return Math.max(0, navio.tripulacao() - contexto.tripulacaoAtualDe(jogadorId));
			}
		}
		return Math.max(0, contexto.danoDe(jogadorId, local));
	}

	@Override
	public boolean repararUmPonto(ContextoEfeitoGloria contexto, String jogadorId, LocalImpacto local) {
		if (local == null || danoReparavel(contexto, jogadorId, local) <= 0) {
			return false;
		}
		if (local == LocalImpacto.TRIPULACAO) {
			contexto.definirTripulacaoAtual(jogadorId, contexto.tripulacaoAtualDe(jogadorId) + 1);
			contexto.sincronizarDanoTripulacao(jogadorId);
		} else {
			contexto.definirDano(jogadorId, local, contexto.danoDe(jogadorId, local) - 1);
		}
		return true;
	}

	/**
	 * Rejeita o uso direto da carta: ela só é oferecida na janela após vencer
	 * batalha naval/ataque mercante ou ao ser adquirida.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return nunca retorna; sempre lança rejeição de janela
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				"Salve o que puder só pode ser usada imediatamente após vencer batalha naval ou ataque mercante, "
						+ "ou ao ser adquirida");
	}
}
