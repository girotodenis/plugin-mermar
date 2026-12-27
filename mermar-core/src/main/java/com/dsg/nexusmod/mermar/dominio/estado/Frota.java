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

	public PosicaoNavio posicao(String jogadorId) {
		return posicoes.get(jogadorId);
	}

	public PosicaoNavio posicaoOuInicial(String jogadorId, Supplier<PosicaoNavio> inicial) {
		return posicoes.computeIfAbsent(jogadorId, chave -> Objects.requireNonNull(inicial.get(),
				"posição inicial é obrigatória"));
	}

	public void moverPara(String jogadorId, PosicaoNavio destino) {
		posicoes.put(jogadorId, Objects.requireNonNull(destino, "posição de destino é obrigatória"));
	}

	public void moverParaMar(String jogadorId, String zonaId) {
		moverPara(jogadorId, PosicaoNavio.noMar(zonaId));
	}

	public void moverParaPorto(String jogadorId, String zonaId, String portoId) {
		moverPara(jogadorId, PosicaoNavio.emPorto(zonaId, portoId));
	}

	public boolean remover(String jogadorId) {
		return posicoes.remove(jogadorId) != null;
	}

	public Map<String, PosicaoNavio> posicoes() {
		return Collections.unmodifiableMap(new LinkedHashMap<>(posicoes));
	}
}
