package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

/**
 * Especialista "Comissário de bordo" ({@code COMISSARIO_DE_BORDO}): imunidade
 * passiva a ser alvo da carta de glória {@code Malandragem}.
 *
 * <p>Estratégia sem estado e sem parâmetros. O agregado consulta
 * {@link ImunidadeMalandragemEspecialista} pelo tipo do especialista no
 * registro; a presença do tipo já basta, sem verificação de pendência.</p>
 */
public enum ComissarioDeBordo implements ImunidadeMalandragemEspecialista {
	INSTANCIA;
}
