package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;

/** Caso de uso de criação da partida e de sua preparação inicial. */
public final class CasoUsoCriacaoPartida {

	private CasoUsoCriacaoPartida() {
	}

	public static Partida criar(String partidaId, List<String> jogadores, Catalogo catalogo,
			Aleatoriedade aleatoriedade, ModoCapitaes modoCapitaes, boolean cardDrafting) {
		Preparacao preparacao = new Preparacao(catalogo, jogadores, aleatoriedade, modoCapitaes, cardDrafting);
		return new Partida(partidaId, jogadores, preparacao);
	}
}
