package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Casos de uso de uso de cartas de glória. A posse da carta, o limite de mão
 * e o efeito/causa de glória são validados pelo agregado.
 */
public final class CasoUsoCartaPartida {

	private final CasoUsoComandosPartida comandos;

	public CasoUsoCartaPartida(CasoUsoComandosPartida comandos) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
	}

	/** Usa a carta de glória identificada pela mão do jogador. */
	public ResultadoJogo usarCartaGloria(String jogadorId, long sequencia, String cartaId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.usarCartaGloria(cartaId));
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public ResultadoJogo usarCartaGloria(JogadorId jogadorId, long sequencia, CartaId cartaId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return usarCartaGloria(jogadorId.value(), sequencia, cartaId.value());
	}
}
