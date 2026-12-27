package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;

/**
 * Caso de uso de criação da partida e de sua preparação inicial. Compõe os
 * agregados de domínio na ordem preparação → partida; validações de id,
 * jogadores e coerência entre eles ficam a cargo de {@link Preparacao} e
 * {@link Partida}.
 */
public final class CasoUsoCriacaoPartida {

	private CasoUsoCriacaoPartida() {
	}

	/**
	 * Cria a partida já com preparação inicial (capitães, draft e escolha de
	 * embarcação) vinculada.
	 *
	 * @param partidaId id não vazio da partida
	 * @param jogadores lista não vazia e única de identificadores
	 * @param catalogo catálogo usado na montagem da preparação
	 * @param aleatoriedade fonte de sorteio
	 * @param modoCapitaes modo de escolha de capitães
	 * @param cardDrafting habilita draft de cartas
	 * @return partida inicializada, ainda não iniciada
	 */
	public static Partida criar(String partidaId, List<String> jogadores, Catalogo catalogo,
			Aleatoriedade aleatoriedade, ModoCapitaes modoCapitaes, boolean cardDrafting) {
		Preparacao preparacao = new Preparacao(catalogo, jogadores, aleatoriedade, modoCapitaes, cardDrafting);
		return new Partida(partidaId, jogadores, preparacao);
	}
}
