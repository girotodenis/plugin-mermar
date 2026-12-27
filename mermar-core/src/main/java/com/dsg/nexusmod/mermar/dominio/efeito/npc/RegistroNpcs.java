package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;

/**
 * Registro das estratégias de NPC por categoria. Cada categoria expõe somente
 * as capacidades com comportamento concreto na partida.
 */
public final class RegistroNpcs {

	public static final RegistroNpcs PADRAO = new RegistroNpcs();

	private final Map<CategoriaNpc, EstrategiaNpc> estrategias = Map.of(
			CategoriaNpc.NAVAL, NavalNpc.INSTANCIA,
			CategoriaNpc.PIRATA, PirataNpc.INSTANCIA);

	private RegistroNpcs() {
	}

	public boolean contem(CategoriaNpc categoria) {
		return categoria != null && estrategias.containsKey(categoria);
	}

	public Optional<EstrategiaNpc> obter(CategoriaNpc categoria) {
		return categoria == null ? Optional.empty() : Optional.ofNullable(estrategias.get(categoria));
	}

	public <T> Optional<T> capacidade(CategoriaNpc categoria, Class<T> capacidade) {
		return obter(categoria).filter(capacidade::isInstance).map(capacidade::cast);
	}

	public Set<CategoriaNpc> categorias() {
		return estrategias.keySet();
	}
}
