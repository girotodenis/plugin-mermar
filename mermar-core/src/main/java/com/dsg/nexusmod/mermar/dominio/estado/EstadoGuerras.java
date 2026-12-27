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

	public void declarar(Nacao primeira, Nacao segunda) {
		guerras.computeIfAbsent(primeira, chave -> new LinkedHashSet<>()).add(segunda);
		guerras.computeIfAbsent(segunda, chave -> new LinkedHashSet<>()).add(primeira);
	}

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

	public boolean emGuerra(Nacao primeira, Nacao segunda) {
		Set<Nacao> contra = guerras.get(primeira);
		return contra != null && contra.contains(segunda);
	}

	public boolean nacaoEmGuerra(Nacao nacao) {
		Set<Nacao> contra = guerras.get(nacao);
		return contra != null && !contra.isEmpty();
	}

	public boolean possuiGuerraAtiva() {
		return guerras.values().stream().anyMatch(contra -> !contra.isEmpty());
	}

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

	public Map<Nacao, List<Nacao>> copiaPorNacao() {
		Map<Nacao, List<Nacao>> copia = new LinkedHashMap<>();
		for (Map.Entry<Nacao, Set<Nacao>> entrada : guerras.entrySet()) {
			copia.put(entrada.getKey(), List.copyOf(entrada.getValue()));
		}
		return Collections.unmodifiableMap(copia);
	}

	public record ParGuerra(Nacao primeira, Nacao segunda) {
	}
}
