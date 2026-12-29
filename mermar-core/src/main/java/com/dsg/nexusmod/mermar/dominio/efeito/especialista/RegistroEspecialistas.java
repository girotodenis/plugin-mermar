package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Registro das estratégias de especialista com comportamento concreto na
 * partida. Tipos sem regra própria no domínio (apenas dados de catálogo) não
 * são registrados.
 *
 * <p>O mapa imutável contém apenas os tipos com estratégia registrada;
 * consultas com tipo nulo retornam ausência sem exceção.</p>
 */
public final class RegistroEspecialistas {

	public static final RegistroEspecialistas PADRAO = new RegistroEspecialistas();

	private final Map<TipoEspecialista, EstrategiaEspecialista> estrategias = Map.of(
			TipoEspecialista.MESTRE_CARPINTEIRO, MestreCarpinteiro.INSTANCIA,
			TipoEspecialista.COMISSARIO_DE_BORDO, ComissarioDeBordo.INSTANCIA,
			TipoEspecialista.DONALDO_DOZE_BOLSOS, DonaldoDozeBolsosEspecialista.INSTANCIA,
			TipoEspecialista.MESTRE_EM_VELEJAR, MestreEmVelejar.INSTANCIA,
			TipoEspecialista.MESTRE_DAS_ARMAS, MestreDasArmas.INSTANCIA,
			TipoEspecialista.MESTRE_ATIRADOR, MestreAtirador.INSTANCIA,
			TipoEspecialista.CAPITAO_ATIRADOR, CapitaoAtirador.INSTANCIA,
			TipoEspecialista.MEDICO_DO_NAVIO, MedicoDoNavio.INSTANCIA,
			TipoEspecialista.OBSERVADOR, Observador.INSTANCIA,
			TipoEspecialista.PRISIONEIRO_LIBERTADO, PrisioneiroLibertado.INSTANCIA);

	private RegistroEspecialistas() {
	}

	/**
	 * Indica se o tipo de especialista possui estratégia registrada.
	 *
	 * @param tipo tipo do especialista
	 * @return {@code true} quando o tipo tem comportamento concreto
	 */
	public boolean contem(TipoEspecialista tipo) {
		return tipo != null && estrategias.containsKey(tipo);
	}

	/**
	 * Obtém a estratégia registrada para o tipo.
	 *
	 * @param tipo tipo do especialista
	 * @return estratégia registrada ou vazio
	 */
	public Optional<EstrategiaEspecialista> obter(TipoEspecialista tipo) {
		return tipo == null ? Optional.empty() : Optional.ofNullable(estrategias.get(tipo));
	}

	/**
	 * Obtém a estratégia do tipo já convertida para a interface de capacidade
	 * desejada.
	 *
	 * @param tipo tipo do especialista
	 * @param capacidade interface de capacidade
	 * @param <T> tipo da capacidade
	 * @return capacidade presente quando o tipo a implementa
	 */
	public <T> Optional<T> capacidade(TipoEspecialista tipo, Class<T> capacidade) {
		return obter(tipo).filter(capacidade::isInstance).map(capacidade::cast);
	}

	/**
	 * Tipos de especialista registrados.
	 *
	 * @return conjunto de tipos com comportamento concreto
	 */
	public Set<TipoEspecialista> tipos() {
		return estrategias.keySet();
	}
}
