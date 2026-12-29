package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Especialista "Mestre das armas" ({@code MESTRE_DAS_ARMAS}, CARTA-GLORIA-61 e
 * 64): em combate de tripulação, não pode ser forçado a repetir Liderança e
 * pode repetir 1 dado próprio por rodada.
 *
 * <p>A imunidade a {@code RERROLAR_COMBATE_DE_TRIPULACAO} é declarada por
 * {@link ImunidadeEfeitoEspecialista} e consultada pelo agregado antes de
 * oferecer/aplicar a repetição forçada do teste. A repetição de 1 dado próprio
 * é exposta por {@link EfeitoCombateTripulacaoEspecialista}; o uso por rodada
 * fica em {@code EstadoCombateTripulacao} e é reiniciado a cada rodada/combate.
 * Estratégia sem estado.</p>
 */
public enum MestreDasArmas implements EfeitoCombateTripulacaoEspecialista, ImunidadeEfeitoEspecialista {
	INSTANCIA;

	private static final Set<String> EFEITOS_IMUNIZADOS = Collections.unmodifiableSet(
			new LinkedHashSet<>(List.of(EfeitoCarta.RERROLAR_COMBATE_DE_TRIPULACAO)));

	@Override
	public Set<String> efeitosImunizados() {
		return EFEITOS_IMUNIZADOS;
	}

	@Override
	public String rotuloImunidade() {
		return rotuloRerrolagem();
	}

	@Override
	public boolean podeRerrolarEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_TRIPULACAO;
	}

	@Override
	public String rotuloRerrolagem() {
		return "Mestre das armas";
	}

	/**
	 * Indica se a capacidade está registrada para o tipo de especialista.
	 *
	 * @return tipo de especialista desta estratégia
	 */
	public static TipoEspecialista tipo() {
		return TipoEspecialista.MESTRE_DAS_ARMAS;
	}
}
