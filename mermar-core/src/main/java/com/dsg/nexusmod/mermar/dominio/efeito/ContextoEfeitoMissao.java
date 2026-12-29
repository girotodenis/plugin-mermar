package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.MotivoGloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoConclusaoMissao;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;

/**
 * Contrato de operações disponíveis às estratégias de MISSAO.
 *
 * <p>Expõe recursos do jogador (ouro, recompensa de nação, glória pública,
 * carga, rumores), estado próprio de missão (postos, contadores, prazos,
 * benefícios, origem de carga), consulta de missões ativas, testes de perícia,
 * portos/tabuleiro, NPCs e registros, além de criar exceções de rejeição
 * padronizadas. As estratégias são sem estado e não acessam {@code Partida}.</p>
 */
public interface ContextoEfeitoMissao {

	/** Ouro atual do jogador. */
	int ouroDe(String jogadorId);

	/** Define o ouro do jogador. */
	void definirOuro(String jogadorId, int ouro);

	/** Ouro disponível no porto atual (saldo da transação de porto). */
	int saldoDisponivelNoPorto(String jogadorId);

	/** Debita ouro do porto atual dentro do limite do saldo disponível. */
	int debitarOuroNoPorto(String jogadorId, int custo);

	/** Nível atual de recompensa do jogador com a nação. */
	int recompensaDe(String jogadorId, Nacao nacao);

	/** Adiciona pontos de recompensa do jogador com a nação, registrando o motivo. */
	int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo);

	/** Remove pontos de recompensa do jogador com a nação. */
	int removerRecompensa(String jogadorId, Nacao nacao, int pontos);

	/** Concede glória pública ao jogador pelo motivo informado, se aplicável. */
	boolean concederGloriaPublica(String jogadorId, MotivoGloria motivo);

	/** Capacidade de carga atual do navio do jogador. */
	int capacidadeDeCarga(String jogadorId);

	/** Cargas atuais do jogador. */
	List<Carga> cargaDe(String jogadorId);

	/** Substitui a lista de cargas do jogador. */
	void definirCarga(String jogadorId, List<Carga> cargas);

	/**
	 * Concede cargas de missão ao jogador a partir do baralho de carga.
	 *
	 * @return identificadores das cargas efetivamente concedidas
	 */
	List<String> concederCargaMissao(String jogadorId, int quantidade);

	/** Descarta a carta de carga do jogador pelo id. */
	void descartarCartaCarga(String cargaId);

	/** Indica se a partida tem preparação/catálogos carregados. */
	boolean possuiPreparacao();

	/** Quantidade de cartas restantes no baralho do tipo informado. */
	int cartasRestantes(TipoCarta tipo);

	/** Compra (retira do baralho) a próxima carta do tipo informado. */
	Optional<Carta> comprarCarta(TipoCarta tipo);

	/** Rumores secretos em mão do jogador. */
	List<Rumor> rumoresSecretos(String jogadorId);

	/** Limite de rumores secretos do jogador. */
	int limiteRumores(String jogadorId);

	/** Adiciona um rumor secreto ao jogador. */
	void adicionarRumorSecreto(String jogadorId, Rumor rumor);

	/** Descarta a carta de rumor para o descarte correspondente. */
	void descartarCartaRumor(Carta carta);

	/** Indica se o jogador possui rumor visível com o código de efeito informado. */
	boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo);

	/** Portos onde a missão já possui postos estabelecidos. */
	Set<String> portosMissao(String jogadorId, String missaoId);

	/** Registra um posto da missão no porto. */
	void adicionarPostoMissao(String jogadorId, String missaoId, String portoId);

	/** Valida que a ação de atividade de missão do jogador ainda não foi usada nesta sequência. */
	void exigirAtividadeMissaoNaoUsada(String jogadorId, long sequencia);

	/** Marca a atividade de missão do jogador como usada. */
	void registrarAtividadeMissao(String jogadorId);

	/** Valor do contador numerico da missão para o jogador. */
	int contadorMissao(String jogadorId, String missaoId);

	/** Incrementa e retorna o contador da missão para o jogador. */
	int incrementarContadorMissao(String jogadorId, String missaoId);

	/** Prazo (rodada limite) atual da missão para o jogador. */
	int prazoMissao(String jogadorId, String missaoId);

	/** Define o prazo (rodada limite) da missão para o jogador. */
	void definirPrazoMissao(String jogadorId, String missaoId, int prazo);

	/** Indica se o jogador possui o benefício de missão ativado com o código. */
	boolean possuiBeneficioMissao(String jogadorId, String codigo);

	/** Ativa o benefício de missão do jogador com o código. */
	void ativarBeneficioMissao(String jogadorId, String codigo);

	/** Porto de origem registrado para uma carga do jogador (usado em conclusão de entrega). */
	String origemCarga(String jogadorId, String cargaId);

	/** Registra o porto de origem de uma carga do jogador. */
	void registrarOrigemCarga(String jogadorId, String cargaId, String portoId);

	/** Remove a origem registrada de uma carga do jogador. */
	void removerOrigemCarga(String jogadorId, String cargaId);

	/** Missão ativa do jogador (apenas uma por jogador). */
	Optional<Missao> missaoAtivaDoJogador(String jogadorId);

	/** Missão ativa do jogador do tipo de conclusão informado. */
	Optional<Missao> missaoAtivaDoTipo(String jogadorId, TipoConclusaoMissao tipo);

	/** Marca a missão como falha para o jogador, registrando o motivo. */
	boolean falharMissao(Missao missao, String jogadorId, String motivo);

	/** Executa e registra um teste de perícia do jogador para o contexto informado. */
	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	/** Indica se o porto pertence à França. */
	boolean portoEhFrances(String portoId);

	/** Indica se o alvo informado é pirata. */
	boolean alvoEhPirata(String alvoId);

	/** Converte um nome/valor de nação em {@link Nacao}. */
	Nacao nacaoDe(String valor);

	/** Indica se a partida tem tabuleiro/mapa carregado. */
	boolean possuiTabuleiro();

	/** Busca o porto pelo id. */
	Optional<Porto> porto(String portoId);

	/** Posição atual do navio do jogador. */
	Optional<PosicaoNavio> posicaoDe(String jogadorId);

	/**
	 * Indica se as duas zonas marítimas informadas são diretamente adjacentes
	 * (em qualquer direção). Retorna {@code false} quando alguma zona não está
	 * confirmada no tabuleiro.
	 *
	 * @param zonaId      primeira zona marítima
	 * @param outraZonaId segunda zona marítima
	 * @return {@code true} quando há adjacência entre as zonas
	 */
	default boolean zonaAdjacente(String zonaId, String outraZonaId) {
		return false;
	}

	/**
	 * Estado do NPC dedicado de missão do jogador, quando houver um agendado ou
	 * colocado.
	 *
	 * @param jogadorId jogador dono da missão
	 * @return estado do NPC de missão, ou vazio
	 */
	Optional<NpcMissao> npcMissaoDe(String jogadorId);

	/**
	 * Agenda um NPC dedicado de missão para ser colocado no início do próximo
	 * turno do jogador.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @param npcId     identificador do NPC a criar
	 */
	void agendarNpcMissao(String jogadorId, String missaoId, String npcId);

	/**
	 * Marca o NPC da missão como colocado na zona informada; {@code npcId} vazio
	 * indica que a colocação foi ignorada porque já havia NPC pirata na zona.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @param zonaId    zona de colocação
	 * @param npcId     NPC criado, ou vazio quando ignorado
	 */
	void marcarNpcMissaoColocada(String jogadorId, String missaoId, String zonaId, String npcId);

	/**
	 * Remove o registro do NPC de missão do jogador, devolvendo o estado anterior
	 * para que a estratégia limpe o NPC ativo.
	 *
	 * @param jogadorId jogador dono da missão
	 * @return registro removido, ou vazio
	 */
	Optional<NpcMissao> removerNpcMissao(String jogadorId);

	/**
	 * Zonas marítimas em que a missão já executou o teste por zona.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @return zonas testadas na ordem em que foram alcançadas
	 */
	Set<String> zonasTestadasMissao(String jogadorId, String missaoId);

	/**
	 * Registra a zona marítima como já testada pela missão ativa.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @param zonaId    zona marítima alcançada
	 * @return {@code true} quando a zona ainda não havia sido testada
	 */
	boolean registrarZonaTestadaMissao(String jogadorId, String missaoId, String zonaId);

	/**
	 * Limpa as zonas testadas da missão ativa.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 */
	void limparZonasTestadasMissao(String jogadorId, String missaoId);

	/** NPCs ativos no tabuleiro. */
	List<Npc> npcsAtivos();

	/** Busca um NPC ativo pelo identificador. */
	Optional<Npc> npcPorId(String npcId);

	/** Move um NPC ativo para a zona de destino (ex.: navio espanhol de missão). */
	void moverNpc(Npc npc, String zonaId);

	/**
	 * Insere um NPC dedicado de missão no tabuleiro. O evento público de entrada
	 * usa o nome do capitão (sem expor identificadores técnicos).
	 */
	void inserirNpcMissao(Npc npc);

	/**
	 * Remove um NPC ativo pelo identificador (restaurando o empilhado, se
	 * houver), registrando evento público de retorno quando aplicável.
	 *
	 * @return {@code true} quando um NPC foi removido
	 */
	boolean removerNpc(String npcId);

	/** Nome exibível da zona marítima, ou o próprio id quando ausente. */
	String nomeZona(String zonaId);

	/** Registra evento público da partida. */
	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	/** Envia mensagem privada apenas ao jogador. */
	void registrarMensagemPrivada(String jogadorId, String texto);

	/**
	 * Cria a exceção de rejeição padronizada para validações de missão (regras de
	 * domínio com código de erro e sequência do comando).
	 */
	RegraJogoException rejeitar(String jogadorId, long sequencia, String codigo, String mensagem);

	// Sobrecargas tipadas (D-022): delegam às assinaturas String já usadas
	// pelas estratégias, preservando o contrato existente.
	default int ouroDe(JogadorId jogadorId) {
		return ouroDe(jogadorId.value());
	}

	default void definirOuro(JogadorId jogadorId, Ouro ouro) {
		definirOuro(jogadorId.value(), ouro.value());
	}

	default int saldoDisponivelNoPorto(JogadorId jogadorId) {
		return saldoDisponivelNoPorto(jogadorId.value());
	}

	default int debitarOuroNoPorto(JogadorId jogadorId, Ouro custo) {
		return debitarOuroNoPorto(jogadorId.value(), custo.value());
	}

	default int recompensaDe(JogadorId jogadorId, Nacao nacao) {
		return recompensaDe(jogadorId.value(), nacao);
	}

	default int adicionarRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa pontos, String motivo) {
		return adicionarRecompensa(jogadorId.value(), nacao, pontos.value(), motivo);
	}

	default int removerRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa pontos) {
		return removerRecompensa(jogadorId.value(), nacao, pontos.value());
	}

	default boolean concederGloriaPublica(JogadorId jogadorId, MotivoGloria motivo) {
		return concederGloriaPublica(jogadorId.value(), motivo);
	}

	default int capacidadeDeCarga(JogadorId jogadorId) {
		return capacidadeDeCarga(jogadorId.value());
	}

	default List<Carga> cargaDe(JogadorId jogadorId) {
		return cargaDe(jogadorId.value());
	}

	default void definirCarga(JogadorId jogadorId, List<Carga> cargas) {
		definirCarga(jogadorId.value(), cargas);
	}

	default List<String> concederCargaMissao(JogadorId jogadorId, int quantidade) {
		return concederCargaMissao(jogadorId.value(), quantidade);
	}

	default List<Rumor> rumoresSecretos(JogadorId jogadorId) {
		return rumoresSecretos(jogadorId.value());
	}

	default int limiteRumores(JogadorId jogadorId) {
		return limiteRumores(jogadorId.value());
	}

	default void adicionarRumorSecreto(JogadorId jogadorId, Rumor rumor) {
		adicionarRumorSecreto(jogadorId.value(), rumor);
	}

	default boolean possuiEfeitoRumorVisivel(JogadorId jogadorId, String codigo) {
		return possuiEfeitoRumorVisivel(jogadorId.value(), codigo);
	}

	default Set<String> portosMissao(JogadorId jogadorId, String missaoId) {
		return portosMissao(jogadorId.value(), missaoId);
	}

	default void adicionarPostoMissao(JogadorId jogadorId, String missaoId, PortoId portoId) {
		adicionarPostoMissao(jogadorId.value(), missaoId, portoId.value());
	}

	default void exigirAtividadeMissaoNaoUsada(JogadorId jogadorId, long sequencia) {
		exigirAtividadeMissaoNaoUsada(jogadorId.value(), sequencia);
	}

	default void registrarAtividadeMissao(JogadorId jogadorId) {
		registrarAtividadeMissao(jogadorId.value());
	}

	default int contadorMissao(JogadorId jogadorId, String missaoId) {
		return contadorMissao(jogadorId.value(), missaoId);
	}

	default int incrementarContadorMissao(JogadorId jogadorId, String missaoId) {
		return incrementarContadorMissao(jogadorId.value(), missaoId);
	}

	default int prazoMissao(JogadorId jogadorId, String missaoId) {
		return prazoMissao(jogadorId.value(), missaoId);
	}

	default void definirPrazoMissao(JogadorId jogadorId, String missaoId, int prazo) {
		definirPrazoMissao(jogadorId.value(), missaoId, prazo);
	}

	default boolean possuiBeneficioMissao(JogadorId jogadorId, String codigo) {
		return possuiBeneficioMissao(jogadorId.value(), codigo);
	}

	default void ativarBeneficioMissao(JogadorId jogadorId, String codigo) {
		ativarBeneficioMissao(jogadorId.value(), codigo);
	}

	default String origemCarga(JogadorId jogadorId, String cargaId) {
		return origemCarga(jogadorId.value(), cargaId);
	}

	default void registrarOrigemCarga(JogadorId jogadorId, String cargaId, PortoId portoId) {
		registrarOrigemCarga(jogadorId.value(), cargaId, portoId.value());
	}

	default void removerOrigemCarga(JogadorId jogadorId, String cargaId) {
		removerOrigemCarga(jogadorId.value(), cargaId);
	}

	default Optional<Missao> missaoAtivaDoJogador(JogadorId jogadorId) {
		return missaoAtivaDoJogador(jogadorId.value());
	}

	default Optional<Missao> missaoAtivaDoTipo(JogadorId jogadorId, TipoConclusaoMissao tipo) {
		return missaoAtivaDoTipo(jogadorId.value(), tipo);
	}

	default boolean falharMissao(Missao missao, JogadorId jogadorId, String motivo) {
		return falharMissao(missao, jogadorId.value(), motivo);
	}

	default TestePericia executarTestePericia(JogadorId jogadorId, Pericia pericia, String contexto) {
		return executarTestePericia(jogadorId.value(), pericia, contexto);
	}

	default boolean portoEhFrances(PortoId portoId) {
		return portoEhFrances(portoId.value());
	}

	default Optional<Porto> porto(PortoId portoId) {
		return porto(portoId.value());
	}

	default Optional<PosicaoNavio> posicaoDe(JogadorId jogadorId) {
		return posicaoDe(jogadorId.value());
	}

	default void registrarEventoPublico(JogadorId jogadorId, String acao, String detalhePublico) {
		registrarEventoPublico(jogadorId.value(), acao, detalhePublico);
	}

	default void registrarMensagemPrivada(JogadorId jogadorId, String texto) {
		registrarMensagemPrivada(jogadorId.value(), texto);
	}

	default RegraJogoException rejeitar(JogadorId jogadorId, long sequencia, String codigo, String mensagem) {
		return rejeitar(jogadorId.value(), sequencia, codigo, mensagem);
	}

	/**
	 * Estado do NPC dedicado de missão do jogador.
	 *
	 * @param jogadorId jogador dono da missão
	 * @param missaoId  missão responsável
	 * @param npcId     identificador do NPC (vazio quando ignorado)
	 * @param zonaId    zona de colocação (vazia enquanto agendado)
	 * @param colocado  {@code true} após processado no início do turno
	 */
	record NpcMissao(String jogadorId, String missaoId, String npcId, String zonaId, boolean colocado) {

		/** Indica que a missão efetivamente criou um NPC (não apenas prioridade). */
		public boolean criado() {
			return colocado && npcId != null && !npcId.isBlank();
		}
	}

}
