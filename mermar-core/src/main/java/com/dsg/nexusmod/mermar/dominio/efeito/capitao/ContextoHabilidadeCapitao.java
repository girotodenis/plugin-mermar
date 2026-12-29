package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;

/**
 * Operações mínimas das habilidades de capitão sobre o estado da partida.
 *
 * <p>Implementado pelo adaptador do agregado; as estratégias leem parâmetros
 * e aqui consultam portos, alvos, recompensas e armas, ou registram mensagens
 * privadas. Nenhuma operação recebe {@code Partida}, preservando a fronteira
 * do pacote.</p>
 */
public interface ContextoHabilidadeCapitao {

	/**
	 * Consulta um porto do tabuleiro pelo id.
	 *
	 * @param portoId id do porto
	 * @return porto encontrado ou vazio quando o tabuleiro está ausente ou o
	 *         id é desconhecido
	 */
	Optional<Porto> porto(String portoId);

	/**
	 * Resolve o id de um porto pelo nome cadastrado no catálogo.
	 *
	 * @param nome nome do porto (ex.: {@code Curaçao})
	 * @return id do porto ou vazio quando o catálogo/mapa está indisponível ou
	 *         o nome não foi encontrado
	 */
	Optional<String> portoIdPorNome(String nome);

	/**
	 * Indica se o alvo rastreado (jogador ou NPC) é pirata.
	 *
	 * @param alvoId id do jogador ou NPC
	 * @return {@code true} quando o alvo é pirata; {@code false} para nulo ou
	 *         desconhecido
	 */
	boolean alvoEhPirata(String alvoId);

	/**
	 * Nível atual de recompensa do jogador contra uma nação.
	 *
	 * @param jogadorId id do jogador
	 * @param nacao nação da trilha de recompensa
	 * @return nível entre 0 e 5 (0 quando ausente)
	 */
	int recompensaDe(String jogadorId, Nacao nacao);

	/**
	 * Lista as armas especiais que o jogador possui.
	 *
	 * @param jogadorId id do jogador
	 * @return cópia ou visão das armas (nomes de {@code ArmasEspeciais.Tipo})
	 */
	List<String> armasDe(String jogadorId);

	/**
	 * Substitui a coleção de armas especiais do jogador.
	 *
	 * @param jogadorId id do jogador
	 * @param armas lista completa de armas a persistir
	 */
	void definirArmas(String jogadorId, List<String> armas);

	/**
	 * Registra uma mensagem privada para o jogador.
	 *
	 * @param jogadorId destinatário
	 * @param detalhe texto da mensagem
	 */
	void registrarMensagemPrivada(String jogadorId, String detalhe);
}
