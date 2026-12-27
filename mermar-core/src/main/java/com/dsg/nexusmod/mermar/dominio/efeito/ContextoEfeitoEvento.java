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

public interface ContextoEfeitoEvento {

	boolean possuiGuerraAtiva();

	void encerrarGuerras();

	void definirGuerra(Nacao primeira, Nacao segunda);

	int proximoInt(int limite);

	int recompensaDe(String jogadorId, Nacao nacao);

	int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo);

	int removerRecompensa(String jogadorId, Nacao nacao, int pontos);

	int saldoDisponivelNoPorto(String jogadorId);

	int debitarOuroNoPorto(String jogadorId, int custo);

	boolean possuiTabuleiro();

	Optional<Porto> porto(String portoId);

	void definirNacaoPorto(String portoId, Nacao nacao);

	void guardarNacaoPortoAnterior(String eventoId, Nacao nacao);

	boolean zonaNaoConfirmadaNoTabuleiro(String zonaId);

	int rodadaAtual();

	List<String> jogadores();

	boolean possuiPreparacao();

	int cartasRestantes(TipoCarta tipo);

	Optional<Carta> comprarCarta(TipoCarta tipo);

	List<Ficha> retirarFichasDemandaReserva(int quantidade);

	void registrarDemandasPraga(String eventoId, List<Ficha> fichas);

	boolean portaBloqueadaPorPraga(String portoId);

	List<Evento> eventosVigentes();

	List<String> ativarNpcsDoEvento(Evento evento);

	void resolverEventoDaRodada(Evento evento, List<String> ativacoes);

	void registrarResolucaoIgnorada(Evento evento, String detalhe);

	void agendarEntradaNpc(int rodada, EntradaNpc entrada);

	int intensidadeTempestadeAtual();

	boolean ignoraTempestades(String jogadorId);

	Optional<PosicaoNavio> posicaoDe(String jogadorId);

	boolean turnoDe(String jogadorId);

	void reduzirAcoesNoTurno(String jogadorId, int quantidade);

	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	int danoDe(String jogadorId, LocalImpacto local);

	void definirDano(String jogadorId, LocalImpacto local, int pontos);

	boolean localDestruido(String jogadorId, LocalImpacto local);

	void aplicarUmPontoDanoTripulacao(String jogadorId);

	boolean emCombateOuAtaqueMercante();

	Optional<Evento> eventoClemenciaAtivo();

	boolean perdaoUsado(String eventoId, String jogadorId);

	void registrarPerdaoUsado(String eventoId, String jogadorId);

	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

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
