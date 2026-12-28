package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.Rolagem;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.DecisaoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

/**
 * Contrato de operações disponíveis às estratégias de GLORIA (efetivos,
 * passivos e capacidades de combate/ataque mercante).
 *
 * <p>Cobre recursos do jogador (ouro, recompensa, cartas de glória, carga,
 * danos, tripulação, especialistas, rumores), estado de turno e combate,
 * consultas de tabuleiro e NPCs, janelas de escolha, registros de resolução/uso
 * e os gatilhos de efeitos passivos de glória (proteção de sobrevivente,
 * bônus de contrabando, neblina etc.). As estratégias são sem estado e não
 * acessam {@code Partida}.</p>
 */
public interface ContextoEfeitoGloria {

	/**
	 * Registro do último uso de glória por outro jogador.
	 *
	 * @param carta carta de glória usada
	 * @param efeito código do efeito da carta
	 */
	record UsoGloriaAnterior(Carta carta, String efeito) {
	}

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

	/** Limite máximo de níveis de recompensa por nação na trilha. */
	int limiteRecompensaPorNacao();

	/** Adiciona pontos de recompensa do jogador com a nação, registrando o motivo. */
	int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo);

	/** Remove pontos de recompensa do jogador com a nação. */
	int removerRecompensa(String jogadorId, Nacao nacao, int pontos);

	/** Executa e registra um teste de perícia do jogador para o contexto informado. */
	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	/**
	 * Devolve uma versão do teste original com sucesso forçado (usada por efeitos
	 * que convertem falha em sucesso).
	 */
	TestePericia forcarSucessoUltimoTeste(TestePericia original);

	/** Sorteia um inteiro em {@code [0, limite)} usando a aleatoriedade da partida. */
	int proximoInt(int limite);

	/** Rola a quantidade informada de dados. */
	Rolagem rolarDados(int quantidade);

	/** Indica se a partida tem preparação/catálogos carregados. */
	boolean possuiPreparacao();

	/** Cartas de glória na mão do jogador. */
	List<Carta> cartasGloria(String jogadorId);

	/** Adiciona uma carta de glória à mão do jogador. */
	void adicionarCartaGloria(String jogadorId, Carta carta);

	/** Remove a carta de glória da mão do jogador pelo id. */
	Optional<Carta> removerCartaGloria(String jogadorId, String cartaId);

	/** Descarta a carta de glória do dono informado para o descarte comum. */
	void descartarCartaGloria(String donoId, Carta carta);

	/** Limite de cartas de glória na mão do jogador. */
	int limiteMaoGloria(String jogadorId);

	/** Compra (retira do baralho) a próxima carta do tipo informado. */
	Optional<Carta> comprarCarta(TipoCarta tipo);

	/**
	 * Recolhe o descarte de glória ao baralho e o embaralha.
	 *
	 * @return quantidade de cartas recolhidas
	 */
	int embaralharDescarteGloria();

	/** Descarta a carta de rumor para o descarte correspondente. */
	void descartarCartaRumor(Carta carta);

	/** Descarta a carta de carga para o descarte correspondente. */
	void descartarCartaCarga(Carta carta);

	/** Localiza a carta de carga pelo id. */
	Carta cartaCargaPorId(String cargaId);

	/** Cargas atuais do jogador. */
	List<Carga> cargaDe(String jogadorId);

	/** Substitui a lista de cargas do jogador. */
	void definirCarga(String jogadorId, List<Carga> cargas);

	/** Descarta aleatoriamente uma carga do jogador e a retorna (ou {@code null} sem cargas). */
	Carga descartarCargaAleatoria(String jogadorId);

	/** Pontos de dano atuais do jogador no local de impacto. */
	int danoDe(String jogadorId, LocalImpacto local);

	/** Define os pontos de dano do jogador no local de impacto. */
	void definirDano(String jogadorId, LocalImpacto local, int pontos);

	/**
	 * Repara danos do jogador até o limite de pontos informado.
	 *
	 * @return quantidade de pontos efetivamente reparados
	 */
	int repararDanosJogador(String jogadorId, int limite);

	/** Tripulação atual do jogador. */
	int tripulacaoAtualDe(String jogadorId);

	/** Define a tripulação atual do jogador. */
	void definirTripulacaoAtual(String jogadorId, int tripulacao);

	/** Sincroniza o dano de tripulação com a tripulação atual do navio. */
	void sincronizarDanoTripulacao(String jogadorId);

	/** Rumores secretos atuais do jogador. */
	List<Rumor> rumoresSecretos(String jogadorId);

	/** Limite de rumores secretos do jogador. */
	int limiteRumores(String jogadorId);

	/** Adiciona um rumor visível (efeito ativo, sem ocupar o limite) ao jogador. */
	void adicionarRumorVisivel(String jogadorId, Rumor rumor);

	/** Quantidade de cartas restantes no baralho do tipo informado. */
	int cartasRestantes(TipoCarta tipo);

	/** Adiciona um rumor secreto ao jogador. */
	void adicionarRumorSecreto(String jogadorId, Rumor rumor);

	/** Remove o rumor secreto pelo id; retorna {@code true} se removido. */
	boolean removerRumorSecreto(String jogadorId, String rumorId);

	/** Retorna o primeiro rumor secreto do jogador, ou {@code null} se não houver. */
	Rumor rumorSecretoPrincipal(String jogadorId);

	/** Especialistas do jogador. */
	List<Especialista> especialistasDe(String jogadorId);

	/** Substitui a lista de especialistas do jogador. */
	void definirEspecialistas(String jogadorId, List<Especialista> especialistas);

	/** Indica se o jogador possui especialista do tipo informado. */
	boolean possuiEspecialista(String jogadorId, TipoEspecialista tipo);

	/** Identificadores de todos os jogadores da partida. */
	List<String> jogadores();

	/** Indica se o jogador está marcado como pirata. */
	boolean ehPirata(String jogadorId);

	/** Posição atual do navio do jogador (porto ou zona). */
	Optional<PosicaoNavio> posicaoDe(String jogadorId);

	/** Indica se é o turno do jogador. */
	boolean turnoDe(String jogadorId);

	/** Indica se o jogador ainda possui ações disponíveis no turno. */
	boolean possuiAcoesNoTurno(String jogadorId);

	/** Consome uma ação do jogador no turno. */
	void consumirAcaoNoTurno(String jogadorId);

	/** Adiciona ações ao turno do jogador. */
	void adicionarAcoesNoTurno(String jogadorId, int quantidade);

	/** Encerra o turno do jogador, avançando o fluxo de turnos. */
	void encerrarTurnoDoJogador(String jogadorId);

	/** Quantidade de impactos pendentes no combate atual. */
	int impactosCombateAtual();

	/** Identificador do oponente do jogador no combate atual. */
	String oponenteCombate(String jogadorId);

	/** Aplica um ponto de dano ao participante (jogador ou NPC) no local de impacto. */
	void aplicarUmPontoDanoParticipante(String participanteId, LocalImpacto local);

	/**
	 * Cancela um impacto pendente do jogador no combate.
	 *
	 * @return quantidade de impactos efetivamente cancelados
	 */
	int cancelarImpactoPendente(String jogadorId);

	/** Cancela um impacto pendente do jogador fora da tripulação (sem consumir tripulação). */
	int cancelarImpactoPendenteForaTripulacao(String jogadorId);

	/**
	 * Encerra o ataque mercante em andamento do jogador, descartando todas as
	 * cartas compradas na fase de ataque.
	 *
	 * @param jogadorId jogador dono do ataque mercante ativo
	 * @return quantidade de cartas descartadas, ou vazio quando o jogador não
	 *         possui ataque mercante ativo
	 */
	OptionalInt encerrarAtaqueMercante(String jogadorId);

	/** Indica se a partida tem tabuleiro/mapa carregado. */
	boolean possuiTabuleiro();

	/** Lista de NPCs ativos na partida. */
	List<Npc> npcs();

	/** Move o NPC para a zona indicada. */
	void moverNpc(Npc npc, String zonaId);

	/**
	 * Indica se o NPC já está sendo usado como navio de escolta no combate
	 * corrente, evitando que o mesmo navio seja duplicado em outra escolta.
	 */
	default boolean npcEmEscoltaAtiva(String npcId) {
		return false;
	}

	/** Busca a zona marítima pelo id. */
	Optional<ZonaMaritima> zona(String zonaId);

	/** Busca o porto pelo id. */
	Optional<Porto> porto(String portoId);

	/** Estado atual do navio do jogador. */
	Navio navioDoJogador(String jogadorId);

	/**
	 * Registra a proteção de início de combate escolhida pelo jogador.
	 *
	 * @param jogadorId                  jogador protegido
	 * @param nomeCarta                  nome da carta que concede a proteção
	 * @param acao                       ação de combate protegida na primeira rodada
	 * @param bloqueiaArmasLongoAlcance  se a proteção bloqueia armas de longo alcance
	 */
	default void registrarProtecaoInicioCombate(String jogadorId, String nomeCarta, String acao,
			boolean bloqueiaArmasLongoAlcance) {
	}

	/**
	 * Abre uma decisão pendente de glória sem dados selecionáveis; a continuação
	 * chega em {@code EfeitoGloria.aplicarEscolha}.
	 */
	default void solicitarEscolhaGloria(String jogadorId, Gloria gloria, String descricao, List<String> opcoes,
			DadosEscolhaGloria dados) {
		solicitarEscolhaGloria(jogadorId, gloria, descricao, opcoes, dados, List.of());
	}

	/**
	 * Abre uma decisão pendente de glória com opções e índices de dados
	 * selecionáveis; a continuação chega em {@code EfeitoGloria.aplicarEscolha}.
	 */
	void solicitarEscolhaGloria(String jogadorId, Gloria gloria, String descricao, List<String> opcoes,
			DadosEscolhaGloria dados, List<Integer> dadosSelecionaveis);

	/** Gera um identificador sequencial de decisão com o prefixo informado. */
	String proximoIdDecisao(String prefixo);

	/** Registra a resolução do efeito de glória para histórico/observabilidade. */
	void registrarResolucaoGloria(String jogadorId, Gloria gloria, ResultadoEfeitoGloria resultado);

	/** Registra o uso da carta de glória com detalhe e dados extras. */
	void registrarUsoGloria(String jogadorId, Carta carta, String efeito, String detalhe, ObjetoJson extra);

	/** Última carta de glória usada por outro jogador, se houver. */
	Optional<Carta> ultimaCartaGloriaDeOutroJogador(String jogadorId);

	/** Último uso de glória por outro jogador (carta e efeito), se houver. */
	Optional<UsoGloriaAnterior> ultimoUsoGloriaDeOutroJogador(String jogadorId);

	/** Aplica o efeito de glória de forma reentrante (usado por efeitos que executam outra carta). */
	ResultadoEfeitoGloria aplicarEfeitoGloria(String jogadorId, long sequencia, Gloria gloria);

	/** Incrementa a versão da partida para sinalizar estado alterado. */
	void incrementarVersao();

	/** Contexto de uso da carta de glória (combate naval, ataque mercante, etc.). */
	ContextoUso contextoUso();

	/** Ativa o efeito passivo de proteção do capitão sobrevivente para o jogador. */
	void protegerSobrevivente(String jogadorId);

	/** Permite ao jogador acumular cargas em qualquer porto (não só no de origem). */
	void permitirAcumularQualquerPorto(String jogadorId);

	/** Define o bônus de contrabando do jogador com base em sucessos obtidos. */
	void definirBonusContrabando(String jogadorId, int sucessos);

	/** Marca o capitão do jogador como derrotado. */
	void derrotarCapitao(String jogadorId);

	/** Registra evento público da partida. */
	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	/** Envia mensagem privada apenas ao jogador. */
	void registrarMensagemPrivada(String jogadorId, String texto);

	/**
	 * Cria a exceção de rejeição padronizada para validações de glória (regras de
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

	default TestePericia executarTestePericia(JogadorId jogadorId, Pericia pericia, String contexto) {
		return executarTestePericia(jogadorId.value(), pericia, contexto);
	}

	default List<Carta> cartasGloria(JogadorId jogadorId) {
		return cartasGloria(jogadorId.value());
	}

	default void adicionarCartaGloria(JogadorId jogadorId, Carta carta) {
		adicionarCartaGloria(jogadorId.value(), carta);
	}

	default Optional<Carta> removerCartaGloria(JogadorId jogadorId, CartaId cartaId) {
		return removerCartaGloria(jogadorId.value(), cartaId.value());
	}

	default List<Carga> cargaDe(JogadorId jogadorId) {
		return cargaDe(jogadorId.value());
	}

	default void definirCarga(JogadorId jogadorId, List<Carga> cargas) {
		definirCarga(jogadorId.value(), cargas);
	}

	default int danoDe(JogadorId jogadorId, LocalImpacto local) {
		return danoDe(jogadorId.value(), local);
	}

	default void definirDano(JogadorId jogadorId, LocalImpacto local, int pontos) {
		definirDano(jogadorId.value(), local, pontos);
	}

	default int tripulacaoAtualDe(JogadorId jogadorId) {
		return tripulacaoAtualDe(jogadorId.value());
	}

	default void definirTripulacaoAtual(JogadorId jogadorId, int tripulacao) {
		definirTripulacaoAtual(jogadorId.value(), tripulacao);
	}

	default void sincronizarDanoTripulacao(JogadorId jogadorId) {
		sincronizarDanoTripulacao(jogadorId.value());
	}

	default void adicionarRumorSecreto(JogadorId jogadorId, Rumor rumor) {
		adicionarRumorSecreto(jogadorId.value(), rumor);
	}

	default boolean removerRumorSecreto(JogadorId jogadorId, String rumorId) {
		return removerRumorSecreto(jogadorId.value(), rumorId);
	}

	default List<Especialista> especialistasDe(JogadorId jogadorId) {
		return especialistasDe(jogadorId.value());
	}

	default void definirEspecialistas(JogadorId jogadorId, List<Especialista> especialistas) {
		definirEspecialistas(jogadorId.value(), especialistas);
	}

	default boolean possuiEspecialista(JogadorId jogadorId, TipoEspecialista tipo) {
		return possuiEspecialista(jogadorId.value(), tipo);
	}

	default boolean ehPirata(JogadorId jogadorId) {
		return ehPirata(jogadorId.value());
	}

	default Optional<PosicaoNavio> posicaoDe(JogadorId jogadorId) {
		return posicaoDe(jogadorId.value());
	}

	default boolean turnoDe(JogadorId jogadorId) {
		return turnoDe(jogadorId.value());
	}

	default void moverNpc(Npc npc, ZonaId zonaId) {
		moverNpc(npc, zonaId.value());
	}

	default Optional<ZonaMaritima> zona(ZonaId zonaId) {
		return zona(zonaId.value());
	}

	default Optional<Porto> porto(PortoId portoId) {
		return porto(portoId.value());
	}

	default Navio navioDoJogador(JogadorId jogadorId) {
		return navioDoJogador(jogadorId.value());
	}

	default void solicitarEscolhaGloria(JogadorId jogadorId, Gloria gloria, String descricao,
			List<String> opcoes, DadosEscolhaGloria dados) {
		solicitarEscolhaGloria(jogadorId.value(), gloria, descricao, opcoes, dados);
	}

	default DecisaoId proximoDecisaoId(String prefixo) {
		return DecisaoId.de(proximoIdDecisao(prefixo));
	}

	default void registrarResolucaoGloria(JogadorId jogadorId, Gloria gloria, ResultadoEfeitoGloria resultado) {
		registrarResolucaoGloria(jogadorId.value(), gloria, resultado);
	}

	default void registrarUsoGloria(JogadorId jogadorId, Carta carta, String efeito, String detalhe,
			ObjetoJson extra) {
		registrarUsoGloria(jogadorId.value(), carta, efeito, detalhe, extra);
	}

	default ResultadoEfeitoGloria aplicarEfeitoGloria(JogadorId jogadorId, long sequencia, Gloria gloria) {
		return aplicarEfeitoGloria(jogadorId.value(), sequencia, gloria);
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
}
