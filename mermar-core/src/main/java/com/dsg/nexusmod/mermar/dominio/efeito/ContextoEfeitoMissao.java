package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.MotivoGloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;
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

public interface ContextoEfeitoMissao {

	int ouroDe(String jogadorId);

	void definirOuro(String jogadorId, int ouro);

	int saldoDisponivelNoPorto(String jogadorId);

	int debitarOuroNoPorto(String jogadorId, int custo);

	int recompensaDe(String jogadorId, Nacao nacao);

	int adicionarRecompensa(String jogadorId, Nacao nacao, int pontos, String motivo);

	int removerRecompensa(String jogadorId, Nacao nacao, int pontos);

	boolean concederGloriaPublica(String jogadorId, MotivoGloria motivo);

	int capacidadeDeCarga(String jogadorId);

	List<Carga> cargaDe(String jogadorId);

	void definirCarga(String jogadorId, List<Carga> cargas);

	List<String> concederCargaMissao(String jogadorId, int quantidade);

	void descartarCartaCarga(String cargaId);

	boolean possuiPreparacao();

	int cartasRestantes(TipoCarta tipo);

	Optional<Carta> comprarCarta(TipoCarta tipo);

	List<Rumor> rumoresSecretos(String jogadorId);

	int limiteRumores(String jogadorId);

	void adicionarRumorSecreto(String jogadorId, Rumor rumor);

	void descartarCartaRumor(Carta carta);

	boolean possuiEfeitoRumorVisivel(String jogadorId, String codigo);

	Set<String> portosMissao(String jogadorId, String missaoId);

	void adicionarPostoMissao(String jogadorId, String missaoId, String portoId);

	void exigirAtividadeMissaoNaoUsada(String jogadorId, long sequencia);

	void registrarAtividadeMissao(String jogadorId);

	int contadorMissao(String jogadorId, String missaoId);

	int incrementarContadorMissao(String jogadorId, String missaoId);

	int prazoMissao(String jogadorId, String missaoId);

	void definirPrazoMissao(String jogadorId, String missaoId, int prazo);

	boolean possuiBeneficioMissao(String jogadorId, String codigo);

	void ativarBeneficioMissao(String jogadorId, String codigo);

	String origemCarga(String jogadorId, String cargaId);

	void registrarOrigemCarga(String jogadorId, String cargaId, String portoId);

	void removerOrigemCarga(String jogadorId, String cargaId);

	Optional<Missao> missaoAtivaDoJogador(String jogadorId);

	Optional<Missao> missaoAtivaDoTipo(String jogadorId, TipoConclusaoMissao tipo);

	boolean falharMissao(Missao missao, String jogadorId, String motivo);

	TestePericia executarTestePericia(String jogadorId, Pericia pericia, String contexto);

	boolean portoEhFrances(String portoId);

	boolean alvoEhPirata(String alvoId);

	Nacao nacaoDe(String valor);

	boolean possuiTabuleiro();

	Optional<Porto> porto(String portoId);

	Optional<PosicaoNavio> posicaoDe(String jogadorId);

	void registrarEventoPublico(String jogadorId, String acao, String detalhePublico);

	void registrarMensagemPrivada(String jogadorId, String texto);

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
}
