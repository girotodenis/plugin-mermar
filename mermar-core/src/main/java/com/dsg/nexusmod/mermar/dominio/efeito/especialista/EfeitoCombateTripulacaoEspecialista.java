package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade de especialista participar da janela de Liderança do combate de
 * tripulação (ex.: Mestre das armas), permitindo repetir 1 dado próprio do
 * teste da rodada. A imunidade a ser forçado a repetir Liderança é declarada
 * separadamente por {@link ImunidadeEfeitoEspecialista}.
 *
 * <p>A capacidade é sem estado; o uso por rodada é controlado em
 * {@code EstadoCombateTripulacao} e reiniciado a cada rodada/combate. A opção
 * escolhida na janela identifica o dado próprio a repetir
 * ({@code ESPECIALISTA_LIDERANCA@<índice>}), garantindo a repetição de apenas
 * 1 dado por rodada.</p>
 */
public interface EfeitoCombateTripulacaoEspecialista extends EstrategiaEspecialista {

	/** Prefixo da opção de repetir 1 dado próprio na janela de Liderança. */
	String OPCAO_RERROLAR_LIDERANCA = "ESPECIALISTA_LIDERANCA";

	/**
	 * Indica se o especialista pode repetir dados de Liderança no contexto.
	 *
	 * @param contexto contexto de uso
	 * @return {@code true} quando a repetição é permitida nesse contexto
	 */
	boolean podeRerrolarEm(ContextoUso contexto);

	/**
	 * Rótulo curto do especialista exibido nas opções, descrições e mensagens.
	 *
	 * @return rótulo legível do especialista
	 */
	default String rotuloRerrolagem() {
		return "Especialista";
	}
}
