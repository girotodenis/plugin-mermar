package com.dsg.nexusmod.mermar.dominio;

import java.util.List;
import java.util.Optional;

/**
 * Pontos de extensão da partida usados pelas fases 09–11 (trilha de
 * mercadores, eventos/NPCs, rastreio, recompensas). Na fase 06 são apenas
 * esqueletos: a ordem de chamada e os pontos de suspensão são respeitados e
 * testáveis com implementações injetadas.
 * <p>
 * Os métodos que devolvem {@link JanelaSuspensao} são o único contrato
 * remanescente baseado em callbacks de decisão; os fluxos internos usam
 * decisões tipadas ({@code SolicitacaoDecisao}/{@code ContinuacaoDecisao}/
 * {@code ValidadorDecisao}). Pendência residual: tipar estes pontos em fase
 * futura que defina as continuações dos ganchos de combate/evento.
 */
public interface GanchosPartida {

	/** Implementação neutra: todos os ganchos retornam valores padrão/sem efeito. */
	GanchosPartida NENHUM = new GanchosPartida() {
	};

	/** Verificação de trilha de mercadores no início da rodada (fase 09). */
	default boolean verificarTrilhaMercadores(Partida partida, int rodada) {
		return false;
	}

	/** Ativação e movimento dos NPCs indicados pelo evento (fase 10). */
	default void ativarNpcs(Partida partida, int rodada, Carta evento) {
	}

	/** Resolução do efeito do evento; retorna janela quando exige escolha (fase 10). */
	default Optional<JanelaSuspensao> resolverEvento(Partida partida, int rodada, Carta evento) {
		return Optional.empty();
	}

	/** Exceções adicionais de acesso a porto proibido por recompensa (fase 09). */
	default boolean excecaoPortoProibido(Partida partida, String jogadorId, Porto porto) {
		return false;
	}

	/** Validação opcional de alvo NPC na zona do rastreio (fases 09–10). */
	default boolean alvoNpcNaZona(Partida partida, String zonaId, String alvo) {
		return false;
	}

	/** Modificadores válidos para um teste de perícia (fases 08–11). */
	default List<TestePericia.Modificador> modificadoresTeste(Partida partida, String jogadorId, Pericia pericia,
			String contexto) {
		return List.of();
	}

	/** Gancho após entrar no mar; pode suspender a jogada para rastreio/combate (fases 10–11). */
	default Optional<JanelaSuspensao> aoEntrarNoMar(Partida partida, String jogadorId, PosicaoNavio origem,
			PosicaoNavio destino) {
		return Optional.empty();
	}

	/** Gancho após um teste de rastrear; pode suspender para ataque/combate (fase 09). */
	default Optional<JanelaSuspensao> aoRastrear(Partida partida, String jogadorId, TestePericia teste) {
		return Optional.empty();
	}

	/** Gancho após rastreio bem-sucedido com alvo validado (jogador no mar ou NPC; fase 11). */
	default Optional<JanelaSuspensao> aoRastrearAlvo(Partida partida, String jogadorId, TestePericia teste,
			String alvo, boolean npc) {
		return aoRastrear(partida, jogadorId, teste);
	}

	/**
	 * Gancho quando um NPC hostil encontra um jogador; a fase 11 abre o
	 * combate correspondente na ordem informada.
	 */
	default Optional<JanelaSuspensao> aoEncontrarNpc(Partida partida, String jogadorId, String npcId, int ordem) {
		return Optional.empty();
	}
}
