package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que participam da
 * rerrolagem em combate ou no ataque mercante.
 *
 * <p>O fluxo de combate consulta o registro de GLORIA
 * ({@link RegistroEfeitos#gloria()}) por esta interface para listar cartas em
 * mão elegíveis e decidir como conduzir a janela de repetição de dados (subconjunto
 * de dados ou teste inteiro). A capacidade é sem estado; a execução da rerrolagem
 * permanece no orquestrador.</p>
 */
public interface EfeitoCombate {

	/**
	 * Indica se a estratégia pode ser usada para rerrolar no contexto informado.
	 *
	 * @param contexto contexto de uso da carta de glória
	 * @return {@code true} se a estratégia pode rerrolar nesse contexto
	 */
	boolean podeRerrolarEm(ContextoUso contexto);

	/**
	 * Indica se o uso da carta exige que o jogador já tenha declarado a ação de
	 * atirar no combate.
	 *
	 * @return {@code true} quando a carta só pode ser usada após o disparo
	 */
	default boolean exigeAcaoAtirar() {
		return false;
	}

	/**
	 * Indica se a carta repete o teste inteiro em vez de permitir escolher dados
	 * individuais para rerrolar.
	 *
	 * @return {@code true} quando todos os dados do teste são repetidos
	 */
	default boolean repeteTodoOTeste() {
		return false;
	}

	/**
	 * Indica se a carta, ao atirar, também pode obrigar o oponente a repetir o
	 * teste de Navegação dele. O orquestrador consulta a imunidade do alvo antes
	 * de oferecer essa opção (ex.: Mestre atirador é imune a Rerrolar canhão).
	 *
	 * @return {@code true} quando a carta permite forçar a repetição do oponente
	 */
	default boolean permiteForcarOponente() {
		return false;
	}
}
