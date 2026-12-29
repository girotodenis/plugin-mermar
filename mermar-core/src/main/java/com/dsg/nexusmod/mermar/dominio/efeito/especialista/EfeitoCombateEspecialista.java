package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade de especialista participar das janelas de rerrolagem de Navegação
 * em combate naval e ataque mercante (ex.: Mestre em velejar).
 *
 * <p>O agregado consulta esta capacidade em {@code RegistroEspecialistas} para
 * listar o especialista nas opções da janela de repetição. A capacidade é sem
 * estado; o uso único por batalha é controlado pelo estado do combate/ataque e
 * limpo ao final da batalha.</p>
 */
public interface EfeitoCombateEspecialista extends EstrategiaEspecialista {

	/** Valor da opção de rerrolagem do especialista nas janelas de Navegação. */
	String OPCAO_RERROLAR_NAVEGACAO = "ESPECIALISTA";

	/**
	 * Indica se o especialista pode rerrolar dados de Navegação no contexto.
	 *
	 * @param contexto contexto de uso (combate naval, ataque mercante etc.)
	 * @return {@code true} quando a rerrolagem é permitida nesse contexto
	 */
	boolean podeRerrolarEm(ContextoUso contexto);

	/**
	 * Rótulo curto do especialista exibido nas opções da janela de rerrolagem.
	 *
	 * @return rótulo legível do especialista
	 */
	default String rotuloRerrolagem() {
		return "Especialista";
	}
}
