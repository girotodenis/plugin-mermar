package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Especialista "Mestre atirador" ({@code MESTRE_ATIRADOR}, CARTA-GLORIA-65 e
 * 66): uma vez por batalha, inclusive ataque mercante, cancela um impacto nos
 * próprios canhões; é imune a {@code RERROLAR_CANHAO} e {@code TIRO_FROUXO}.
 *
 * <p>A imunidade é declarada por {@link ImunidadeEfeitoEspecialista} e
 * consultada pelo agregado antes de aplicar/oferecer os efeitos. O uso único
 * do cancelamento fica no estado do combate naval
 * ({@code EstadoCombateNaval}) e do ataque mercante ({@code AtaqueMercante}),
 * limpos ao final. Estratégia sem estado.</p>
 */
public enum MestreAtirador implements EfeitoMitigacaoImpactoEspecialista, ImunidadeEfeitoEspecialista {
	INSTANCIA;

	private static final Set<String> EFEITOS_IMUNIZADOS = Collections.unmodifiableSet(
			new LinkedHashSet<>(List.of(EfeitoCarta.RERROLAR_CANHAO, EfeitoCarta.TIRO_FROUXO)));

	@Override
	public Set<String> efeitosImunizados() {
		return EFEITOS_IMUNIZADOS;
	}

	@Override
	public String rotuloImunidade() {
		return rotuloMitigacaoImpacto();
	}

	@Override
	public boolean podeMitigarImpactoEm(LocalImpacto local, ContextoUso contexto) {
		return local == LocalImpacto.CANHOES
				&& (contexto == ContextoUso.COMBATE_NAVAL || contexto == ContextoUso.ATAQUE_MERCANTE);
	}

	@Override
	public String rotuloMitigacaoImpacto() {
		return "Mestre atirador";
	}

	/**
	 * Indica se a capacidade está registrada para o tipo de especialista.
	 *
	 * @return tipo de especialista desta estratégia
	 */
	public static TipoEspecialista tipo() {
		return TipoEspecialista.MESTRE_ATIRADOR;
	}
}
