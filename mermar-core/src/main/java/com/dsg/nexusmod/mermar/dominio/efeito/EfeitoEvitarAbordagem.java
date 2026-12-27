package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que cancelam uma
 * abordagem bem-sucedida do oponente ao fim da rodada naval (ex.: Evitar
 * abordagem).
 *
 * <p>No passo de abordagem do combate naval, quando o vencedor da disputa
 * escolheu abordar e o combate de tripulação vai começar, o orquestrador
 * consulta o registro de GLORIA por esta interface para descobrir se o alvo
 * pode reagir. A capacidade é sem estado; a execução (cancelar a abordagem,
 * consumir a carta, registrar resolução/evento) permanece no orquestrador.</p>
 */
public interface EfeitoEvitarAbordagem {

	/**
	 * Indica se a carta pode cancelar a abordagem bem-sucedida no contexto
	 * informado.
	 *
	 * @param contexto contexto de uso da carta
	 * @return {@code true} quando a carta oferece o cancelamento nesse contexto
	 */
	boolean podeEvitarAbordagemEm(ContextoUso contexto);

	/**
	 * Indica se o uso de Ganchos pelo abordador impede o cancelamento (texto
	 * "salvo com ganchos"). Verdadeiro por padrão; o orquestrador não oferece a
	 * opção quando o abordador usou Ganchos na tentativa de abordagem.
	 *
	 * @return {@code true} quando Ganchos do abordador bloqueiam a carta
	 */
	default boolean impedidoPorGanchosDoAbordador() {
		return true;
	}
}
