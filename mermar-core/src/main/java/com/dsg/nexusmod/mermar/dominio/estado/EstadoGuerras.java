package com.dsg.nexusmod.mermar.dominio.estado;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Nacao;

/**
 * Estado das relações de guerra entre nações extraído de {@code Partida}. Uso
 * interno do agregado, sempre sob o lock de {@code Partida}; preserva a
 * simetria das declarações e nunca expõe as coleções internas mutáveis.
 */
public final class EstadoGuerras {

	private final Map<Nacao, Set<Nacao>> guerras = new EnumMap<>(Nacao.class);

	/**
	 * Declara guerra entre duas nações; a relação é registrada nos dois sentidos
	 * (simetria garantida).
	 *
	 * @param primeira primeira nação
	 * @param segunda segunda nação
	 */
	public void declarar(Nacao primeira, Nacao segunda) {
		guerras.computeIfAbsent(primeira, chave -> new LinkedHashSet<>()).add(segunda);
		guerras.computeIfAbsent(segunda, chave -> new LinkedHashSet<>()).add(primeira);
	}

	/**
	 * Encerra a guerra entre duas nações nos dois sentidos.
	 *
	 * @param primeira primeira nação
	 * @param segunda segunda nação
	 */
	public void encerrar(Nacao primeira, Nacao segunda) {
		Set<Nacao> contraPrimeira = guerras.get(primeira);
		if (contraPrimeira != null) {
			contraPrimeira.remove(segunda);
		}
		Set<Nacao> contraSegunda = guerras.get(segunda);
		if (contraSegunda != null) {
			contraSegunda.remove(primeira);
		}
	}

	/**
	 * Verifica se as duas nações estão em guerra.
	 *
	 * @param primeira primeira nação
	 * @param segunda segunda nação
	 * @return {@code true} quando há declaração ativa entre elas
	 */
	public boolean emGuerra(Nacao primeira, Nacao segunda) {
		Set<Nacao> contra = guerras.get(primeira);
		return contra != null && contra.contains(segunda);
	}

	/**
	 * Verifica se a nação está em guerra com ao menos outra.
	 *
	 * @param nacao nação consultada
	 * @return {@code true} se possui guerreiro ativo
	 */
	public boolean nacaoEmGuerra(Nacao nacao) {
		Set<Nacao> contra = guerras.get(nacao);
		return contra != null && !contra.isEmpty();
	}

	/**
	 * Indica se existe qualquer relação de guerra ativa no jogo.
	 *
	 * @return {@code true} se ao menos um par está em guerra
	 */
	public boolean possuiGuerraAtiva() {
		return guerras.values().stream().anyMatch(contra -> !contra.isEmpty());
	}

	/**
	 * Lista os pares de nações em guerra sem duplicação: cada par aparece uma vez,
	 * ordenado pela ordem ordinal das nações ({@code primeira.ordinal() < segunda.ordinal()}).
	 *
	 * @return lista imutável de pares ativos
	 */
	public List<ParGuerra> paresAtivos() {
		List<ParGuerra> pares = new ArrayList<>();
		for (Nacao primeira : Nacao.values()) {
			Set<Nacao> contra = guerras.get(primeira);
			if (contra == null) {
				continue;
			}
			for (Nacao segunda : contra) {
				if (primeira.ordinal() < segunda.ordinal()) {
					pares.add(new ParGuerra(primeira, segunda));
				}
			}
		}
		return List.copyOf(pares);
	}

	/**
	 * Cópia imutável do mapa nação → lista de nações inimigas.
	 *
	 * @return mapa não modificável com listas imutáveis
	 */
	public Map<Nacao, List<Nacao>> copiaPorNacao() {
		Map<Nacao, List<Nacao>> copia = new LinkedHashMap<>();
		for (Map.Entry<Nacao, Set<Nacao>> entrada : guerras.entrySet()) {
			copia.put(entrada.getKey(), List.copyOf(entrada.getValue()));
		}
		return Collections.unmodifiableMap(copia);
	}

	/**
	 * Par de nações em guerra, com a primeira na ordem ordinal menor.
	 *
	 * @param primeira nação de ordinal menor
	 * @param segunda nação de ordinal maior
	 */
	public record ParGuerra(Nacao primeira, Nacao segunda) {
	}
}
