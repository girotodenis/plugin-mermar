package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que cancelam ícones no
 * ataque mercante.
 *
 * <p>O fluxo de ataque mercante consulta o registro de GLORIA
 * ({@link RegistroEfeitos#gloria()}) por
 * {@link RegistroEfeitos.Registro#obter(String, Class)} com esta interface para
 * descobrir quais cartas em mão podem ser usadas e qual tipo de ícone cancelam.
 * A capacidade apenas declara o tipo e a restrição de local; a escolha do ícone
 * e a aplicação do cancelamento permanecem no orquestrador do ataque mercante.</p>
 */
public interface EfeitoAtaqueMercante {

	/**
	 * Tipo de ícone do ataque mercante que a estratégia pode cancelar.
	 */
	enum TipoCancelamento {
		/** Cancela ícones de impacto (dano por local do navio). */
		IMPACTO,
		/** Cancela ícones de fuga da carga durante o ataque mercante. */
		FUGA,
		/** Permite ignorar qualquer ícone disponível (impacto por local ou fuga). */
		ICONE_LIVRE
	}

	/**
	 * Informa qual tipo de ícone a estratégia cancela.
	 *
	 * @return tipo de cancelamento oferecido pela carta
	 */
	TipoCancelamento tipoCancelamento();

	/**
	 * Indica se a carta pode cancelar um ícone de impacto no local informado.
	 * Por padrão aceita qualquer local de impacto; cartas que restringem o
	 * cancelamento (ex.: apenas a própria tripulação) sobrescrevem este método.
	 *
	 * @param local local de impacto candidato
	 * @return {@code true} quando a carta pode cancelar um impacto nesse local
	 */
	default boolean podeCancelarImpactoEm(LocalImpacto local) {
		return local != null;
	}
}
