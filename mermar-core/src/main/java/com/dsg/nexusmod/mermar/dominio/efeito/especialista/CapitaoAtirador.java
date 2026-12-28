package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Especialista "Capitão atirador" ({@code CAPITAO_ATIRADOR}, CARTA-GLORIA-69
 * e 70): ao acertar com canhões (ATIRAR e Armas de longo alcance) ou com Puas,
 * pode repetir 1 dado de localização de impacto por acerto (D-17: 1 repetição
 * por disparo que causa impacto(s), não por impacto nem por batalha).
 *
 * <p>A estratégia apenas declara a capacidade; o uso por acerto fica no estado
 * do combate naval ({@code EstadoCombateNaval}/{@code ImpactoPendente}) e é
 * limpo ao final da rodada/combate. Estratégia sem estado. Não se aplica ao
 * ataque mercante, que não possui dado de localização de impacto. Canhões
 * giratórios não são disparo de canhão nem Puas e não disparam a repetição.</p>
 */
public enum CapitaoAtirador implements EfeitoLocalImpactoEspecialista {
	INSTANCIA;

	@Override
	public boolean podeRepetirLocalImpactoEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_NAVAL;
	}

	@Override
	public boolean aceitaPuas() {
		return true;
	}

	@Override
	public String rotuloRepeticaoLocal() {
		return "Capitão atirador";
	}

	/**
	 * Indica o tipo de especialista desta estratégia.
	 *
	 * @return tipo de especialista registrado
	 */
	public static TipoEspecialista tipo() {
		return TipoEspecialista.CAPITAO_ATIRADOR;
	}
}
