package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Tripulacao;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.NpcId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

/**
 * Contrato de operações disponíveis às estratégias de RUMOR.
 *
 * <p>Expõe apenas o mínimo necessário para aplicar rumores verdadeiros:
 * dinheiro e recompensa de nação, testes de perícia, baralhos de rumor e carga,
 * rumores secretos e visíveis, efeitos de rumores "de turno", janelas de
 * escolha, danos/navio, portos e zonas, NPCs, registros e aleatoriedade. As
 * estratégias não acessam {@code Partida} nem mantêm estado próprio; toda
 * mutação é delegada ao agregado pelo adaptador.</p>
 */
public interface ContextoEfeitoRumor {

	/** Ouro atual do jogador. */
	int ouroDe(String jogadorId);

	/** Define o ouro do jogador (sem validação de mínimo; chamadas que debitam já fazem o clamp). */
	void definirOuro(String jogadorId, int ouro);

	/** Nível atual de recompensa do jogador com a nação. */
	int recompensaDe(String jogadorId, Nacao nacao);

	/**
	 * Define o nível de recompensa do jogador com a nação.
	 *
	 * @return nível efetivamente gravado
	 */
	int definirRecompensa(String jogadorId, Nacao nacao, int nivel);

	/** Executa e registra um teste de perícia do jogador, identificado pelo contexto informado. */
	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	/**
	 * Compra (retira do baralho) a próxima carta do tipo informado.
	 *
	 * @return carta retirada, ou vazio sem preparação/baralho vazio
	 */
	Optional<Carta> comprarCarta(TipoCarta tipo);

	/** Descarta a carta de rumor para o descarte correspondente (no-op sem preparação). */
	void descartarCartaRumor(Carta carta);

	/**
	 * Retira do baralho de carga até a quantidade pedida e a concede ao jogador.
	 *
	 * @return quantidade efetivamente concedida
	 */
	int concederCargasDoBaralho(String jogadorId, int quantidade);

	/** Cargas atuais do jogador. */
	List<Carga> cargaDe(String jogadorId);

	/** Substitui a lista de cargas do jogador. */
	void definirCarga(String jogadorId, List<Carga> cargas);

	/** Descarta a carta de carga do jogador pelo identificador. */
	void descartarCartaCarga(String cargaId);

	/** Rumores secretos em mão do jogador (cópia imutável). */
	List<Rumor> rumoresSecretos(String jogadorId);

	/** Adiciona um rumor secreto ao jogador (ignora duplicados pelo id). */
	void adicionarRumorSecreto(String jogadorId, Rumor rumor);

	/** Remove o rumor secreto pelo id; retorna {@code true} se removido. */
	boolean removerRumorSecreto(String jogadorId, String rumorId);

	/** Limite de rumores secretos do jogador. */
	int limiteRumores(String jogadorId);

	/** Adiciona um rumor visível (efeito passivo de carta mantida). */
	void adicionarRumorVisivel(String jogadorId, Rumor rumor);

	/** Indica se o jogador possui rumor visível com o código de efeito informado. */
	boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo);

	/** Retorna o rumor visível do jogador com o código de efeito, ou {@code null}. */
	Rumor rumorVisivelPorEfeito(String jogadorId, String codigo);

	/** Remove (consome) o rumor visível do jogador com o código; retorna {@code true} se removido. */
	boolean consumirRumorVisivel(String jogadorId, String codigo);

	/** Indica se o porto informado pertence ao efeito visível indicado (ex.: porto de origem de um rumor). */
	boolean portoEhDoEfeitoVisivel(String jogadorId, String codigo, String portoId);

	/** Registra um rumor como efeito de turno do jogador (válido nas regras de porto do turno). */
	void registrarEfeitoRumorTurno(String jogadorId, Rumor rumor);

	/** Retorna o efeito de turno ativo do jogador para o código, ou {@code null}. */
	Rumor efeitoRumorAtivo(String jogadorId, String codigo);

	/** Retorna o efeito de turno do jogador com o código, se aplicável ao porto informado; ou {@code null}. */
	Rumor efeitoRumorTurnoNoPorto(String jogadorId, String codigo, String portoId);

	/**
	 * Abre uma decisão pendente para o efeito de rumor. A estratégia deve retornar
	 * {@code escolhaPendente = true} e a continuação chegará em
	 * {@code EfeitoRumor.aplicarEscolha}.
	 */
	void solicitarEscolhaRumor(String jogadorId, Rumor rumor, String descricao, List<String> opcoes,
			DadosEscolhaRumor dados);

	/** Informa o destino da carta do rumor após uma escolha (mantida em jogo x descartada). */
	void atualizarDestinoCartaRumor(String jogadorId, boolean cartaMantida, boolean cartaDescartada);

	/** Gera um identificador sequencial de decisão com o prefixo informado. */
	String proximoIdDecisao(String prefixo);

	/** Pontos de dano atuais do jogador no local de impacto. */
	int danoDe(String jogadorId, LocalImpacto local);

	/** Define os pontos de dano do jogador no local de impacto. */
	void definirDano(String jogadorId, LocalImpacto local, int pontos);

	/** Valor de dano inicial de um tipo de navio no local de impacto (ex.: destruição total). */
	int valorInicialNavio(TipoNavio tipo, LocalImpacto local);

	/**
	 * Substitui o navio do jogador por um novo do tipo e distribui os danos e a
	 * tripulação atual.
	 *
	 * @return nome do tipo do navio reivindicado
	 */
	String reivindicarNavio(String jogadorId, TipoNavio tipo, Map<LocalImpacto, Integer> danos);

	/** Indica se o capitão do jogador está morto. */
	boolean capitaoMorto(String jogadorId);

	/** Inicia um combate de tripulação entre o jogador e um adversário abstrato, retornando o resultado. */
	Tripulacao iniciarCombateTripulacao(String jogadorId, String adversarioId, int tripulacaoAdversario,
			int liderancaAdversario);

	/** Converte o local (metadado de cartas) no porto correspondente. */
	String portoDoLocal(String local);

	/** Retorna a zona marítima associada ao porto. */
	String zonaDoPorto(String portoId);

	/** Busca NPC pelo id. */
	Optional<Npc> npcPorId(String npcId);

	/** Insere um novo NPC no estado da partida. */
	void inserirNpc(Npc npc);

	/** Move o NPC para a zona marítima indicada. */
	void moverNpc(Npc npc, String zonaId);

	/** Registra evento público da partida associado à ação/detalhe informados. */
	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	/** Envia mensagem privada apenas ao jogador. */
	void registrarMensagemPrivada(String jogadorId, String texto);

	/** Indica se a partida tem preparação/catálogos carregados. */
	boolean possuiPreparacao();

	/** Incrementa a versão da partida para sinalizar estado alterado. */
	void incrementarVersao();

	// Sobrecargas tipadas (D-022): delegam às assinaturas String já usadas
	// pelas estratégias, preservando o contrato existente.
	default int ouroDe(JogadorId jogadorId) {
		return ouroDe(jogadorId.value());
	}

	default void definirOuro(JogadorId jogadorId, Ouro ouro) {
		definirOuro(jogadorId.value(), ouro.value());
	}

	default int recompensaDe(JogadorId jogadorId, Nacao nacao) {
		return recompensaDe(jogadorId.value(), nacao);
	}

	default int definirRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa nivel) {
		return definirRecompensa(jogadorId.value(), nacao, nivel.value());
	}

	default TestePericia executarTestePericia(JogadorId jogadorId, Pericia pericia, String contexto) {
		return executarTestePericia(jogadorId.value(), pericia, contexto);
	}

	default List<Carga> cargaDe(JogadorId jogadorId) {
		return cargaDe(jogadorId.value());
	}

	default void definirCarga(JogadorId jogadorId, List<Carga> cargas) {
		definirCarga(jogadorId.value(), cargas);
	}

	default List<Rumor> rumoresSecretos(JogadorId jogadorId) {
		return rumoresSecretos(jogadorId.value());
	}

	default void adicionarRumorSecreto(JogadorId jogadorId, Rumor rumor) {
		adicionarRumorSecreto(jogadorId.value(), rumor);
	}

	default boolean removerRumorSecreto(JogadorId jogadorId, String rumorId) {
		return removerRumorSecreto(jogadorId.value(), rumorId);
	}

	default int limiteRumores(JogadorId jogadorId) {
		return limiteRumores(jogadorId.value());
	}

	default void adicionarRumorVisivel(JogadorId jogadorId, Rumor rumor) {
		adicionarRumorVisivel(jogadorId.value(), rumor);
	}

	default boolean possuiEfeitoRumorVisivel(JogadorId jogadorId, String codigo) {
		return possuiEfeitoRumorVisivel(jogadorId.value(), codigo);
	}

	default boolean consumirRumorVisivel(JogadorId jogadorId, String codigo) {
		return consumirRumorVisivel(jogadorId.value(), codigo);
	}

	default boolean portoEhDoEfeitoVisivel(JogadorId jogadorId, String codigo, PortoId portoId) {
		return portoEhDoEfeitoVisivel(jogadorId.value(), codigo, portoId.value());
	}

	default void registrarEfeitoRumorTurno(JogadorId jogadorId, Rumor rumor) {
		registrarEfeitoRumorTurno(jogadorId.value(), rumor);
	}

	default Rumor efeitoRumorAtivo(JogadorId jogadorId, String codigo) {
		return efeitoRumorAtivo(jogadorId.value(), codigo);
	}

	default Rumor efeitoRumorTurnoNoPorto(JogadorId jogadorId, String codigo, PortoId portoId) {
		return efeitoRumorTurnoNoPorto(jogadorId.value(), codigo, portoId.value());
	}

	default void solicitarEscolhaRumor(JogadorId jogadorId, Rumor rumor, String descricao, List<String> opcoes,
			DadosEscolhaRumor dados) {
		solicitarEscolhaRumor(jogadorId.value(), rumor, descricao, opcoes, dados);
	}

	default DecisaoId proximoDecisaoId(String prefixo) {
		return DecisaoId.de(proximoIdDecisao(prefixo));
	}

	default int danoDe(JogadorId jogadorId, LocalImpacto local) {
		return danoDe(jogadorId.value(), local);
	}

	default void definirDano(JogadorId jogadorId, LocalImpacto local, int pontos) {
		definirDano(jogadorId.value(), local, pontos);
	}

	default String reivindicarNavio(JogadorId jogadorId, TipoNavio tipo, Map<LocalImpacto, Integer> danos) {
		return reivindicarNavio(jogadorId.value(), tipo, danos);
	}

	default boolean capitaoMorto(JogadorId jogadorId) {
		return capitaoMorto(jogadorId.value());
	}

	default Tripulacao iniciarCombateTripulacao(JogadorId jogadorId, String adversarioId,
			int tripulacaoAdversario, int liderancaAdversario) {
		return iniciarCombateTripulacao(jogadorId.value(), adversarioId, tripulacaoAdversario,
				liderancaAdversario);
	}

	default Optional<Npc> npcPorId(NpcId npcId) {
		return npcPorId(npcId.value());
	}

	default void moverNpc(Npc npc, ZonaId zonaId) {
		moverNpc(npc, zonaId.value());
	}

	default void registrarEventoPublico(JogadorId jogadorId, String acao, String detalhePublico) {
		registrarEventoPublico(jogadorId.value(), acao, detalhePublico);
	}

	default void registrarMensagemPrivada(JogadorId jogadorId, String texto) {
		registrarMensagemPrivada(jogadorId.value(), texto);
	}
}
