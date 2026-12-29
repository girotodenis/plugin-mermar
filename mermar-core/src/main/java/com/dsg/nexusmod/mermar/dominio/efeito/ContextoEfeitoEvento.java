package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.Ficha;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.valor.EventoId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;
import com.dsg.nexusmod.mermar.dominio.valor.Ouro;
import com.dsg.nexusmod.mermar.dominio.valor.PontosRecompensa;
import com.dsg.nexusmod.mermar.dominio.valor.PortoId;
import com.dsg.nexusmod.mermar.dominio.valor.ZonaId;

/**
 * Contrato de operações disponíveis às estratégias de EVENTO.
 *
 * <p>Expõe estado global de guerras, recompensas e ouro no porto, tabuleiro/portos
 * e zonas, progresso de rodada, baralhos e demanda de fichas, eventos vigentes,
 * NPCs e agendamentos, tempestades, posição/turno dos jogadores, danos e
 * combate/tripulação, além de utilidades de decisão e registro. As estratégias
 * são sem estado e não acessam {@code Partida}.</p>
 */
public interface ContextoEfeitoEvento {

	/** Indica se há guerra ativa entre nações. */
	boolean possuiGuerraAtiva();

	/** Encerra todas as guerras ativas. */
	void encerrarGuerras();

	/** Declara guerra entre as duas nações. */
	void definirGuerra(Nacao primeira, Nacao segunda);

	/** Sorteia um inteiro em {@code [0, limite)} usando a aleatoriedade da partida. */
	int proximoInt(int limite);

	/** Nível atual de recompensa do jogador com a nação. */
	int recompensaDe(String jogadorId, Nacao nacao);

	/** Adiciona pontos de recompensa do jogador com a nação, registrando o motivo. */
	int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo);

	/** Remove pontos de recompensa do jogador com a nação. */
	int removerRecompensa(String jogadorId, Nacao nacao, int pontos);

	/** Ouro disponível no porto atual (saldo da transação de porto). */
	int saldoDisponivelNoPorto(String jogadorId);

	/** Debita ouro do porto atual dentro do limite do saldo disponível. */
	int debitarOuroNoPorto(String jogadorId, int custo);

	/** Indica se a partida tem tabuleiro/mapa carregado. */
	boolean possuiTabuleiro();

	/** Busca o porto pelo id. */
	Optional<Porto> porto(String portoId);

	/** Define a nação dona do porto. */
	void definirNacaoPorto(String portoId, Nacao nacao);

	/** Guarda a nação anterior do porto para eventual restauração pelo evento. */
	void guardarNacaoPortoAnterior(String eventoId, Nacao nacao);

	/** Indica se a zona não está confirmada/visível no tabuleiro. */
	boolean zonaNaoConfirmadaNoTabuleiro(String zonaId);

	/** Número da rodada atual. */
	int rodadaAtual();

	/** Identificadores de todos os jogadores da partida. */
	List<String> jogadores();

	/** Indica se a partida tem preparação/catálogos carregados. */
	boolean possuiPreparacao();

	/** Quantidade de cartas restantes no baralho do tipo informado. */
	int cartasRestantes(TipoCarta tipo);

	/** Compra (retira do baralho) a próxima carta do tipo informado. */
	Optional<Carta> comprarCarta(TipoCarta tipo);

	/** Retira fichas de demanda da reserva (ex.: para a Praga distribuir em portos). */
	List<Ficha> retirarFichasDemandaReserva(int quantidade);

	/** Registra as demandas afetadas pela Praga para o evento informado. */
	void registrarDemandasPraga(String eventoId, List<Ficha> fichas);

	/** Indica se a porta do porto está bloqueada pela Praga. */
	boolean portaBloqueadaPorPraga(String portoId);

	/** Eventos atualmente vigentes na partida. */
	List<Evento> eventosVigentes();

	/** Ativa os NPCs definidos pelo evento e retorna os identificadores ativados. */
	List<String> ativarNpcsDoEvento(Evento evento);

	/** Registra a resolução do evento da rodada com as ativações ocorridas. */
	void resolverEventoDaRodada(Evento evento, List<String> ativacoes);

	/** Registra que a resolução do evento foi ignorada, com detalhe/explicação. */
	void registrarResolucaoIgnorada(Evento evento, String detalhe);

	/** Agenda a entrada de um NPC em uma rodada futura. */
	void agendarEntradaNpc(int rodada, EntradaNpc entrada);

	/** Intensidade atual da tempestade no tabuleiro. */
	int intensidadeTempestadeAtual();

	/** Indica se o jogador ignora os efeitos de tempestade. */
	boolean ignoraTempestades(String jogadorId);

	/** Posição atual do navio do jogador. */
	Optional<PosicaoNavio> posicaoDe(String jogadorId);

	/** Indica se é o turno do jogador. */
	boolean turnoDe(String jogadorId);

	/** Reduz a quantidade de ações disponíveis do jogador no turno. */
	void reduzirAcoesNoTurno(String jogadorId, int quantidade);

	/** Executa e registra um teste de perícia do jogador para o contexto informado. */
	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	/** Pontos de dano atuais do jogador no local de impacto. */
	int danoDe(String jogadorId, LocalImpacto local);

	/** Define os pontos de dano do jogador no local de impacto. */
	void definirDano(String jogadorId, LocalImpacto local, int pontos);

	/** Indica se o local de impacto do jogador está destruído. */
	boolean localDestruido(String jogadorId, LocalImpacto local);

	/** Aplica um ponto de dano à tripulação do jogador. */
	void aplicarUmPontoDanoTripulacao(String jogadorId);

	/** Indica se a partida está em combate naval ou ataque mercante. */
	boolean emCombateOuAtaqueMercante();

	/** Retorna o evento de Clemência ativo, quando houver. */
	Optional<Evento> eventoClemenciaAtivo();

	/** Indica se o perdão da Clemência já foi usado por este jogador neste evento. */
	boolean perdaoUsado(String eventoId, String jogadorId);

	/** Marca o perdão da Clemência como usado pelo jogador neste evento. */
	void registrarPerdaoUsado(String eventoId, String jogadorId);

	/** Registra evento público da partida. */
	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	/** Envia mensagem privada apenas ao jogador. */
	void registrarMensagemPrivada(String jogadorId, String texto);

	// Sobrecargas tipadas (D-022): delegam às assinaturas String já usadas
	// pelas estratégias, preservando o contrato existente.
	default int recompensaDe(JogadorId jogadorId, Nacao nacao) {
		return recompensaDe(jogadorId.value(), nacao);
	}

	default int adicionarRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa pontos, String motivo) {
		return adicionarRecompensa(jogadorId.value(), nacao, pontos.value(), motivo);
	}

	default int removerRecompensa(JogadorId jogadorId, Nacao nacao, PontosRecompensa pontos) {
		return removerRecompensa(jogadorId.value(), nacao, pontos.value());
	}

	default int saldoDisponivelNoPorto(JogadorId jogadorId) {
		return saldoDisponivelNoPorto(jogadorId.value());
	}

	default int debitarOuroNoPorto(JogadorId jogadorId, Ouro custo) {
		return debitarOuroNoPorto(jogadorId.value(), custo.value());
	}

	default Optional<Porto> porto(PortoId portoId) {
		return porto(portoId.value());
	}

	default void definirNacaoPorto(PortoId portoId, Nacao nacao) {
		definirNacaoPorto(portoId.value(), nacao);
	}

	default void guardarNacaoPortoAnterior(EventoId eventoId, Nacao nacao) {
		guardarNacaoPortoAnterior(eventoId.value(), nacao);
	}

	default boolean zonaNaoConfirmadaNoTabuleiro(ZonaId zonaId) {
		return zonaNaoConfirmadaNoTabuleiro(zonaId.value());
	}

	default void registrarDemandasPraga(EventoId eventoId, List<Ficha> fichas) {
		registrarDemandasPraga(eventoId.value(), fichas);
	}

	default boolean portaBloqueadaPorPraga(PortoId portoId) {
		return portaBloqueadaPorPraga(portoId.value());
	}

	default boolean ignoraTempestades(JogadorId jogadorId) {
		return ignoraTempestades(jogadorId.value());
	}

	default Optional<PosicaoNavio> posicaoDe(JogadorId jogadorId) {
		return posicaoDe(jogadorId.value());
	}

	default boolean turnoDe(JogadorId jogadorId) {
		return turnoDe(jogadorId.value());
	}

	default void reduzirAcoesNoTurno(JogadorId jogadorId, int quantidade) {
		reduzirAcoesNoTurno(jogadorId.value(), quantidade);
	}

	default TestePericia executarTestePericia(JogadorId jogadorId, Pericia pericia, String contexto) {
		return executarTestePericia(jogadorId.value(), pericia, contexto);
	}

	default int danoDe(JogadorId jogadorId, LocalImpacto local) {
		return danoDe(jogadorId.value(), local);
	}

	default void definirDano(JogadorId jogadorId, LocalImpacto local, int pontos) {
		definirDano(jogadorId.value(), local, pontos);
	}

	default boolean localDestruido(JogadorId jogadorId, LocalImpacto local) {
		return localDestruido(jogadorId.value(), local);
	}

	default void aplicarUmPontoDanoTripulacao(JogadorId jogadorId) {
		aplicarUmPontoDanoTripulacao(jogadorId.value());
	}

	default boolean perdaoUsado(EventoId eventoId, JogadorId jogadorId) {
		return perdaoUsado(eventoId.value(), jogadorId.value());
	}

	default void registrarPerdaoUsado(EventoId eventoId, JogadorId jogadorId) {
		registrarPerdaoUsado(eventoId.value(), jogadorId.value());
	}

	default void registrarEventoPublico(JogadorId jogadorId, String acao, String detalhePublico) {
		registrarEventoPublico(jogadorId.value(), acao, detalhePublico);
	}

	default void registrarMensagemPrivada(JogadorId jogadorId, String texto) {
		registrarMensagemPrivada(jogadorId.value(), texto);
	}
}
