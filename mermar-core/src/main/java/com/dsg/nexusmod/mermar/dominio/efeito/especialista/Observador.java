package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Especialista "Observador" ({@code OBSERVADOR}, CARTA-GLORIA-67 e 68):
 * repetir 1 dado ao Rastrear (1 dado por teste de Rastrear) e ter imunidade às
 * cartas {@code NEBLINA} e {@code ESCOLTA} (D-34: imunidade de qualquer origem,
 * bloqueando o efeito por inteiro).
 *
 * <p>A reação de teste é declarada por {@link EfeitoReacaoTesteEspecialista} e
 * oferecida pelo fluxo de Rastrear antes de {@code EXPLORACAO_HABIL}; a
 * repetição é aplicada sobre o teste existente sem novo teste e sem estado
 * temporário. A imunidade é declarada por {@link ImunidadeEfeitoEspecialista}
 * e consultada pelo agregado antes de oferecer/aplicar Neblina e Escolta.
 * Estratégia sem estado.</p>
 */
public enum Observador implements EfeitoReacaoTesteEspecialista, ImunidadeEfeitoEspecialista {
	INSTANCIA;

	private static final Set<String> EFEITOS_IMUNIZADOS = Collections.unmodifiableSet(
			new LinkedHashSet<>(List.of(EfeitoCarta.NEBLINA, EfeitoCarta.ESCOLTA)));

	@Override
	public Set<String> efeitosImunizados() {
		return EFEITOS_IMUNIZADOS;
	}

	@Override
	public String rotuloImunidade() {
		return rotuloReacao();
	}

	@Override
	public Set<Pericia> periciasReagidas() {
		return Set.of(Pericia.RASTREAR);
	}

	@Override
	public String rotuloReacao() {
		return "Observador";
	}

	@Override
	public int dadosRepetidos(ContextoEspecialista contexto, String jogadorId, Especialista especialista) {
		return especialista != null && especialista.efeitoProvisorioAplicavel() ? 1 : 0;
	}

	/**
	 * Indica o tipo de especialista desta estratégia.
	 *
	 * @return tipo de especialista registrado
	 */
	public static TipoEspecialista tipo() {
		return TipoEspecialista.OBSERVADOR;
	}
}
