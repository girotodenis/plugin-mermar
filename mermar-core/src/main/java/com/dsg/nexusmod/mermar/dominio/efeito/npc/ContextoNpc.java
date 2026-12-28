package com.dsg.nexusmod.mermar.dominio.efeito.npc;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Operações mínimas das regras de NPC e encontro sobre o estado da partida.
 *
 * <p>Implementado pelo adaptador do agregado; as estratégias de NPC consultam
 * recompensas, zonas, guerra, rumores visíveis e baralho de carga, e realizam
 * premiações/descarte via estas operações. Nenhuma operação expõe
 * {@code Partida}.</p>
 */
public interface ContextoNpc {

	/**
	 * Indica se a partida possui tabuleiro configurado.
	 *
	 * @return {@code true} quando há tabuleiro com zonas/portos
	 */
	boolean temTabuleiro();

	/**
	 * Nível atual de recompensa do jogador contra uma nação.
	 *
	 * @param jogadorId id do jogador
	 * @param nacao nação da trilha
	 * @return nível entre 0 e 5 (0 quando ausente)
	 */
	int recompensa(String jogadorId, Nacao nacao);

	/**
	 * Soma das recompensas do jogador contra todas as nações conhecidas, exceto
	 * a nação ignorada.
	 *
	 * @param jogadorId id do jogador
	 * @param nacaoIgnorada nação a excluir da soma
	 * @return total de pontos de recompensa das demais nações (0 sem tabuleiro)
	 */
	int recompensasDeOutrasNacoes(String jogadorId, Nacao nacaoIgnorada);

	/**
	 * Indica se a nação do capitão do jogador está em guerra com a nação do NPC.
	 *
	 * @param jogadorId id do jogador
	 * @param nacaoNpc nação do NPC
	 * @return {@code true} quando há guerra entre as nações
	 */
	boolean capitaoEmGuerraCom(String jogadorId, Nacao nacaoNpc);

	/**
	 * Indica se o jogador é pirata.
	 *
	 * @param jogadorId id do jogador
	 * @return {@code true} quando o capitão é pirata
	 */
	boolean jogadorEhPirata(String jogadorId);

	/**
	 * Prioridade de caça pirata concedida por uma missão ativa do jogador (0
	 * quando não há missão com esse efeito). Enquanto positiva, o jogador é alvo
	 * legível de NPCs piratas mesmo sendo pirata.
	 *
	 * @param jogadorId id do jogador
	 * @return prioridade de caça pirata da missão ativa
	 */
	int prioridadeEncontroPirata(String jogadorId);

	/**
	 * Indica se NPCs navais da nação informada ignoram o jogador (não o rastreiam
	 * nem geram encontro/combate com ele) por efeito de uma missão ativa do
	 * jogador (ex.: carta de corso).
	 *
	 * @param jogadorId id do jogador
	 * @param nacaoNpc nação do NPC naval
	 * @return {@code true} quando o NPC deve ignorar o jogador
	 */
	boolean npcNavalIgnoraJogador(String jogadorId, Nacao nacaoNpc);

	/**
	 * Indica se NPCs navais da nação informada tratam o jogador como pirata
	 * (alvo elegível mesmo sem recompensa) por efeito de uma missão ativa do
	 * jogador (ex.: carta de corso).
	 *
	 * @param jogadorId id do jogador
	 * @param nacaoNpc nação do NPC naval
	 * @return {@code true} quando o NPC deve tratar o jogador como pirata
	 */
	boolean jogadorTratadoComoPirataPelaMissao(String jogadorId, Nacao nacaoNpc);

	/**
	 * Indica se o jogador está na zona informada (considerando zona oficial).
	 *
	 * @param jogadorId id do jogador
	 * @param zonaId zona a comparar
	 * @return {@code true} quando a posição atual coincide com a zona
	 */
	boolean jogadorNaZona(String jogadorId, String zonaId);

	/**
	 * Indica se o mapa atual usa a fonte oficial de zonas/vizinhos. Regras que
	 * dependem de zonas oficiais (Nassau, Basse-Terre etc.) degradam para
	 * {@code false} quando o mapa não é oficial.
	 *
	 * @param zonaId zona consultada (nula retorna {@code false})
	 * @return {@code true} quando o mapa oficial de zonas está disponível
	 */
	boolean zonaOficial(String zonaId);

	/**
	 * Zona atual do jogador.
	 *
	 * @param jogadorId id do jogador
	 * @return id da zona ou string vazia quando não há posição
	 */
	String zonaDoJogador(String jogadorId);

	/**
	 * Nacionalidade do capitão do jogador.
	 *
	 * @param jogadorId id do jogador
	 * @return nação do capitão ou {@code null} quando indisponível
	 */
	Nacao nacionalidadeDoCapitao(String jogadorId);

	/**
	 * Ouro atual do jogador.
	 *
	 * @param jogadorId id do jogador
	 * @return quantidade de ouros
	 */
	int ouroDe(String jogadorId);

	/**
	 * Quantidade de cartas de carga na posse do jogador.
	 *
	 * @param jogadorId id do jogador
	 * @return tamanho da carga
	 */
	int tamanhoCarga(String jogadorId);

	/**
	 * NPCs ativos no tabuleiro (sem as pilhas de substituição).
	 *
	 * @return lista dos NPCs ativos
	 */
	List<Npc> npcsAtivos();

	/**
	 * Indica se o jogador possui o efeito de um rumor visível com o código
	 * informado, sem consumi-lo.
	 *
	 * @param jogadorId id do jogador
	 * @param codigo código de {@code EfeitoCarta} do rumor
	 * @return {@code true} quando o efeito está ativo
	 */
	boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo);

	/**
	 * Consome o rumor visível com o código informado: remove o efeito, descarta
	 * a carta e incrementa a versão quando existir.
	 *
	 * @param jogadorId id do jogador
	 * @param codigo código de {@code EfeitoCarta} do rumor
	 * @return {@code true} quando um rumor foi efetivamente consumido
	 */
	boolean consumirRumorVisivel(String jogadorId, String codigo);

	/**
	 * Define o nível de recompensa do jogador contra uma nação, limitado ao
	 * intervalo de 0 a {@code LIMITE_RECOMPENSA_POR_NACAO} (5).
	 *
	 * @param jogadorId id do jogador
	 * @param nacao nação da trilha
	 * @param nivel nível desejado
	 * @return nível efetivamente aplicado
	 */
	int definirRecompensaRumor(String jogadorId, Nacao nacao, int nivel);

	/**
	 * Registra um evento público no histórico da partida.
	 *
	 * @param jogadorId jogador relacionado
	 * @param tipo tipo/categoria do evento
	 * @param detalhe descrição pública
	 */
	void registrarEventoPublico(String jogadorId, String tipo, String detalhe);

	/**
	 * Indica se a nação está em guerra com alguma outra nação.
	 *
	 * @param nacao nação consultada
	 * @return {@code true} quando está em guerra (false para nula/desconhecida)
	 */
	boolean nacaoEmGuerra(Nacao nacao);

	/**
	 * Concede {@code +1} de recompensa ao vencedor pela nação da embarcação
	 * naval derrotada (motivo {@code DERROTA_NAVAL}).
	 *
	 * @param vencedorId id do jogador vencedor
	 * @param nacao nação da embarcação derrotada
	 */
	void registrarRecompensaPorDerrotaNaval(String vencedorId, Nacao nacao);

	/**
	 * Credita o prêmio em ouros por derrotar NPC pirata e dispara os efeitos
	 * associados (missões de derrota de pirata/embarcação, eventos e
	 * mensagens).
	 *
	 * @param vencedorId id do jogador vencedor
	 * @param tipo embarcação do NPC pirata derrotado
	 */
	void concederPremioDerrotaNpcPirata(String vencedorId, TipoNavio tipo);

	/**
	 * Indica se o local de impacto do NPC foi destruído.
	 *
	 * @param npcId id do NPC
	 * @param local local de impacto
	 * @return {@code true} quando o dano atingiu o valor inicial do local
	 */
	boolean localDestruido(String npcId, LocalImpacto local);

	/**
	 * Indica se há preparação/baralho disponível para comprar cartas de carga.
	 *
	 * @return {@code true} quando há baralho acessível
	 */
	boolean temPreparacao();

	/**
	 * Compra (retira do topo) a próxima carta de carga do baralho.
	 *
	 * @return carta comprada ou vazio quando não há preparação ou o baralho
	 *         está esgotado
	 */
	Optional<Carta> comprarCartaCarga();

	/**
	 * Descarta uma carta de carga no baralho/descarte.
	 *
	 * @param carta carta a descartar
	 */
	void descartarCartaCarga(Carta carta);

	/**
	 * Sorteia um inteiro no intervalo {@code [0, limite)} usando a
	 * aleatoriedade injetada na partida.
	 *
	 * @param limite limite superior exclusivo
	 * @return inteiro sorteado
	 */
	int proximoInt(int limite);

	/**
	 * Resolve a mercadoria de uma carta de carga pelo id.
	 *
	 * @param cartaId id da carta de carga
	 * @return mercadoria correspondente (string vazia quando desconhecida)
	 */
	String mercadoriaDaCargaId(String cartaId);
}
