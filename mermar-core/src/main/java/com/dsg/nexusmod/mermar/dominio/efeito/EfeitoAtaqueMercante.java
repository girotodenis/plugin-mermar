package com.dsg.nexusmod.mermar.dominio.efeito;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que cancelam ícones no
 * ataque mercante.
 *
 * <p>O fluxo de ataque mercante consulta o registro de GLORIA
 * ({@link RegistroEfeitos#gloria()}) por
 * {@link RegistroEfeitos.Registro#obter(String, Class)} com esta interface para
 * descobrir quais cartas em mão podem ser usadas e qual tipo de ícone cancelam.
 * A capacidade apenas declara o tipo; a escolha do ícone e a aplicação do
 * cancelamento permanecem no orquestrador do ataque mercante.</p>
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
}
