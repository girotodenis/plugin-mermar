package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import com.dsg.nexusmod.mermar.dominio.Npc;

/**
 * Capacidades de encontro por rastreio de um NPC na mesma zona do jogador.
 *
 * <p>O agregado testa o Rastrear do NPC contra o jogador; estes hooks
 * definem se o NPC pode rastrear, se exige dois sucessos, se permite uma
 * rerrolagem e se rumores visíveis (Cores Falsas/Nobres Espanhóis) alteram ou
 * cancelam o encontro.</p>
 */
public interface EncontroRastreioNpc extends EstrategiaNpc {

	/**
	 * Indica se o NPC pode rastrear o jogador no contexto atual.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC candidato a rastrear
	 * @param jogadorId jogador na mesma zona
	 * @return {@code true} quando o rastreio é permitido
	 */
	boolean podeRastrear(ContextoNpc contexto, Npc npc, String jogadorId);

	/**
	 * Indica se o rumor visível {@code CORES_FALSAS} se aplica ao encontro
	 * (força dois sucessos e, ao encontrar, consome a carta e aumenta a
	 * recompensa da nação do NPC).
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC avaliado
	 * @param jogadorId jogador rastreado
	 * @return {@code true} quando o jogador possui o efeito visível
	 */
	boolean coresFalsasAplicavel(ContextoNpc contexto, Npc npc, String jogadorId);

	/**
	 * Indica se o encontro exige ao menos dois sucessos no teste de Rastrear.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC avaliado
	 * @param jogadorId jogador rastreado
	 * @return {@code true} quando são necessários dois sucessos
	 */
	boolean exigeDoisSucessos(ContextoNpc contexto, Npc npc, String jogadorId);

	/**
	 * Indica se uma falha no rastreio permite uma rerrolagem em Basse-Terre.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC avaliado
	 * @param jogadorId jogador rastreado
	 * @return {@code true} quando a rerrolagem é permitida
	 */
	boolean permiteRerrolagemBasseTerre(ContextoNpc contexto, Npc npc, String jogadorId);

	/**
	 * Tenta consumir o rumor visível {@code NOBRES_ESPANHOIS} para evitar o
	 * encontro. Tem efeito colateral (descarta a carta de rumor) quando
	 * retorna {@code true}.
	 *
	 * @param contexto operações de NPC no agregado
	 * @param npc NPC avaliado
	 * @param jogadorId jogador rastreado
	 * @return {@code true} quando o rumor foi consumido e o encontro deve ser
	 *         ignorado
	 */
	boolean consumirNobresEspanhois(ContextoNpc contexto, Npc npc, String jogadorId);
}
