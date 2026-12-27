package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;

/**
 * Posições públicas das embarcações por jogador extraídas de {@code Partida}.
 * Uso interno do agregado, sempre sob o lock de {@code Partida}; as consultas
 * retornam valores imutáveis e nunca o mapa interno mutável.
 */
public final class Frota {

	private final Map<String, PosicaoNavio> posicoes = new LinkedHashMap<>();

	/**
	 * Consulta a posição atual do navio do jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return posição armazenada, ou {@code null} se inexistente
	 */
	public PosicaoNavio posicao(String jogadorId) {
		return posicoes.get(jogadorId);
	}

	/**
	 * Obtém a posição do jogador ou inicializa e armazena a posição fornecida
	 * quando ainda não existe.
	 *
	 * @param jogadorId identificador do jogador
	 * @param inicial fábrica da posição inicial (resultado não pode ser nulo)
	 * @return posição existente ou a recém-armazenada
	 * @throws NullPointerException se a fábrica devolver nulo
	 */
	public PosicaoNavio posicaoOuInicial(String jogadorId, Supplier<PosicaoNavio> inicial) {
		return posicoes.computeIfAbsent(jogadorId, chave -> Objects.requireNonNull(inicial.get(),
				"posição inicial é obrigatória"));
	}

	/**
	 * Move o navio do jogador para a posição informada, sobrescrevendo a anterior.
	 *
	 * @param jogadorId identificador do jogador
	 * @param destino nova posição, obrigatória
	 * @throws NullPointerException se {@code destino} for nulo
	 */
	public void moverPara(String jogadorId, PosicaoNavio destino) {
		posicoes.put(jogadorId, Objects.requireNonNull(destino, "posição de destino é obrigatória"));
	}

	/**
	 * Coloca o navio do jogador no mar da zona informada.
	 *
	 * @param jogadorId identificador do jogador
	 * @param zonaId zona marítima de destino
	 */
	public void moverParaMar(String jogadorId, String zonaId) {
		moverPara(jogadorId, PosicaoNavio.noMar(zonaId));
	}

	/**
	 * Coloca o navio do jogador em um porto da zona informada.
	 *
	 * @param jogadorId identificador do jogador
	 * @param zonaId zona do porto
	 * @param portoId porto de destino
	 */
	public void moverParaPorto(String jogadorId, String zonaId, String portoId) {
		moverPara(jogadorId, PosicaoNavio.emPorto(zonaId, portoId));
	}

	/**
	 * Remove a posição registrada de um jogador.
	 *
	 * @param jogadorId identificador do jogador
	 * @return {@code true} se havia posição registrada
	 */
	public boolean remover(String jogadorId) {
		return posicoes.remove(jogadorId) != null;
	}

	/**
	 * Cópia imutável de todas as posições, preservando a ordem de inserção.
	 *
	 * @return mapa não modificável jogador → posição
	 */
	public Map<String, PosicaoNavio> posicoes() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(posicoes));
	}
}
