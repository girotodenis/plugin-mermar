package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.Gloria;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que permitem fugir
 * antes do combate ao serem encontradas por um teste de Rastrear.
 *
 * <p>O fluxo de Rastrear consulta o registro de GLORIA por esta interface
 * quando um jogador é encontrado (por outro jogador ou por NPC hostil) e
 * oferece a decisão tipada ao dono da carta. A capacidade apenas fornece os
 * textos legíveis; a oferta, o consumo da carta e a interrupção do combate
 * permanecem no orquestrador.</p>
 */
public interface EfeitoFugaEncontro {

	/**
	 * Descrição legível da oferta de fuga.
	 *
	 * @param gloria        carta de glória avaliada
	 * @param rastreador    identificador de quem encontrou (jogador ou NPC)
	 * @param rastreadorNpc {@code true} quando quem encontrou é um NPC hostil
	 * @return descrição para a decisão pendente
	 */
	String descricaoOferta(Gloria gloria, String rastreador, boolean rastreadorNpc);

	/**
	 * Detalhe legível registrado quando a fuga é aceita.
	 *
	 * @param gloria        carta de glória consumida
	 * @param fugitivo      jogador que fugiu
	 * @param rastreador    identificador de quem encontrou (jogador ou NPC)
	 * @param rastreadorNpc {@code true} quando quem encontrou é um NPC hostil
	 * @return detalhe para evento público, resolução e mensagem privada
	 */
	String detalheFuga(Gloria gloria, String fugitivo, String rastreador, boolean rastreadorNpc);

	/** Nome legível da carta, com fallback para o nome padrão da carta. */
	default String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? "Carta de glória" : nome.trim();
	}
}
