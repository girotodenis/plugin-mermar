package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Set;

/**
 * Capacidade opcional de estratégias de GLORIA/especialista tornarem o portador
 * imune a efeitos/cartas específicos (ex.: Mestre atirador imune a Rerrolar
 * canhão e Tiro frouxo; Observador imune a Neblina e Escolta).
 *
 * <p>As demais estratégias consultam esta capacidade antes de aplicar um efeito
 * ao alvo, impedindo a repetição/cancelamento forçado. A capacidade é sem
 * estado e apenas declara os códigos de efeito imunizados.</p>
 */
public interface EfeitoImunidade {

	/**
	 * Códigos de efeito ({@code EfeitoCarta}) contra os quais o portador é
	 * imune.
	 *
	 * @return conjunto imutável de códigos imunizados
	 */
	Set<String> efeitosImunizados();

	/**
	 * Indica se o portador é imune ao código de efeito informado.
	 *
	 * @param codigoEfeito código do efeito avaliado
	 * @return {@code true} quando o código está em {@link #efeitosImunizados()}
	 */
	default boolean imuneA(String codigoEfeito) {
		return codigoEfeito != null && efeitosImunizados().contains(codigoEfeito);
	}
}
