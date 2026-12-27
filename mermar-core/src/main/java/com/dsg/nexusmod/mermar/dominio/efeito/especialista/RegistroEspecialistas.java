package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Registro das estratégias de especialista com comportamento concreto na
 * partida. Tipos sem regra própria no domínio (apenas dados de catálogo) não
 * são registrados.
 */
public final class RegistroEspecialistas {

	public static final RegistroEspecialistas PADRAO = new RegistroEspecialistas();

	private final Map<TipoEspecialista, EstrategiaEspecialista> estrategias = Map.of(
			TipoEspecialista.MESTRE_CARPINTEIRO, MestreCarpinteiro.INSTANCIA,
			TipoEspecialista.COMISSARIO_DE_BORDO, ComissarioDeBordo.INSTANCIA);

	private RegistroEspecialistas() {
	}

	public boolean contem(TipoEspecialista tipo) {
		return tipo != null && estrategias.containsKey(tipo);
	}

	public Optional<EstrategiaEspecialista> obter(TipoEspecialista tipo) {
		return tipo == null ? Optional.empty() : Optional.ofNullable(estrategias.get(tipo));
	}

	public <T> Optional<T> capacidade(TipoEspecialista tipo, Class<T> capacidade) {
		return obter(tipo).filter(capacidade::isInstance).map(capacidade::cast);
	}

	public Set<TipoEspecialista> tipos() {
		return estrategias.keySet();
	}
}
