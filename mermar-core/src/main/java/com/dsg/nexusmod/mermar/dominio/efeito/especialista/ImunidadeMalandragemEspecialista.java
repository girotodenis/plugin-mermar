package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

/**
 * Capacidade de especialista proteger o jogador de ser alvo da carta de glória
 * {@code Malandragem}.
 *
 * <p>Interface de marca mantida por compatibilidade: a execução de
 * {@code Malandragem} exclui alvos cujo especialista contratado exponha esta
 * capacidade ou a imunidade genérica
 * {@link ImunidadeGloriaCargaOuroEspecialista}, que também cobre futuras
 * cartas de glória negativas para carga ou ouro.</p>
 */
public interface ImunidadeMalandragemEspecialista extends EstrategiaEspecialista {
}
