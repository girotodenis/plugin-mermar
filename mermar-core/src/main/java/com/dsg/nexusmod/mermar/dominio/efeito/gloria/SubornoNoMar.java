package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoSubornoNpc;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;

/**
 * Carta GLÓRIA {@code SUBORNO_NO_MAR} (CARTA-GLORIA-42).
 *
 * <p>Antes de combater um NPC hostil (encontro por movimento, início de turno
 * ou Rastrear), o dono da carta pode pagar 5 ouros para evitar a batalha: o
 * NPC permanece na zona, a carta é descartada e não há recompensa nem glória
 * extra. Exige saldo de 5 ouros; sem saldo a opção é oferecida desabilitada
 * com o motivo. Uso direto da carta é rejeitado: a oferta acontece pela
 * decisão tipada do encontro com NPC. Estratégia sem estado.</p>
 */
public enum SubornoNoMar implements EfeitoGloria, EfeitoSubornoNpc {
	INSTANCIA;

	/**
	 * Rejeita o uso direto da carta fora da janela de oferecimento antes do
	 * combate contra NPC.
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.JANELA_INVALIDA,
				nomeCarta(gloria) + " é oferecida antes do combate contra um NPC hostil;"
						+ " responda à decisão pendente");
	}

	/**
	 * Exige 5 ouros do dono da carta para pagar o suborno.
	 */
	@Override
	public Optional<Impedimento> impedimento(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria) {
		if (contexto.ouroDe(jogadorId) < CUSTO) {
			return Optional.of(new Impedimento(RegraJogoException.OURO_INSUFICIENTE,
					nomeCarta(gloria) + " exige " + CUSTO + " ouros para evitar a batalha"));
		}
		return Optional.empty();
	}

	/**
	 * Debita os 5 ouros depois de revalidar o saldo; o NPC não é movido nem
	 * removido.
	 */
	@Override
	public Aplicacao ativar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria) {
		Optional<Impedimento> bloqueio = impedimento(contexto, jogadorId, gloria);
		if (bloqueio.isPresent()) {
			throw new RegraJogoException(bloqueio.get().codigo(), bloqueio.get().motivo());
		}
		contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) - CUSTO);
		return new Aplicacao(CUSTO);
	}
}
