package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Set;

/**
 * Capacidade opcional exposta por estratégias de GLORIA oferecidas depois de
 * uma batalha/ataque mercante ou no momento em que a carta é recebida
 * (ex.: Salve o que puder, Interrogar, Diário do capitão).
 *
 * <p>O agregado consulta o registro de GLORIA por esta interface para montar as
 * ofertas de pós-batalha e de recebimento de carta. A capacidade é sem estado e
 * apenas declara em quais momentos a carta está disponível.</p>
 */
public interface EfeitoPosBatalha {

	/** Momento em que o efeito pós-batalha pode ser oferecido. */
	enum Momento {
		/** Depois de um combate naval encerrado. */
		APOS_COMBATE_NAVAL,
		/** Depois de um combate de tripulação/abordagem. */
		APOS_COMBATE_TRIPULACAO,
		/** Depois de um ataque mercante resolvido. */
		APOS_ATAQUE_MERCANTE,
		/** No instante em que a carta entra na mão do jogador. */
		AO_RECEBER_CARTA
	}

	/**
	 * Momentos em que a carta pode ser oferecida.
	 *
	 * @return conjunto imutável de momentos disponíveis
	 */
	Set<Momento> momentosDisponiveis();
}
