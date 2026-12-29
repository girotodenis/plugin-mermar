package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

/**
 * Estratégia do especialista obtido pelo rumor "Donaldo Doze Bolsos". O
 * efeito de venda é aplicado diretamente em {@code Partida.executarVendaPorto}
 * (teste de Influência, bônus por sucesso e perda de carga em falha); aqui a
 * estratégia apenas registra o tipo no {@link RegistroEspecialistas}.
 */
public enum DonaldoDozeBolsosEspecialista implements EstrategiaEspecialista {
	INSTANCIA
}
