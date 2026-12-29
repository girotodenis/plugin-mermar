package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.VisaoPrivada;
import com.dsg.nexusmod.mermar.dominio.VisaoPublica;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Casos de uso de consultas autorizadas (visões e estado público derivado).
 * A autorização e a ocultação de dados alheios são garantidas pelo agregado;
 * cada visão é montada para o jogador informado (pública + privada própria).
 */
public final class CasoUsoVisaoPartida {

	private final Partida partida;

	public CasoUsoVisaoPartida(Partida partida) {
		this.partida = Objects.requireNonNull(partida, "partida é obrigatória");
	}

	/** Visão completa autorizada do jogador (pública, privada e preparação). */
	public VisaoJogador visaoPara(String jogadorId) {
		return partida.visaoPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoJogador visaoPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPara(jogadorId.value());
	}

	/** Visão pública da partida do ponto de vista do jogador. */
	public VisaoPublica visaoPublicaPara(String jogadorId) {
		return partida.visaoPublicaPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoPublica visaoPublicaPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPublicaPara(jogadorId.value());
	}

	/** Visão privada exclusiva do jogador (porão, mão, objetivos etc.). */
	public VisaoPrivada visaoPrivadaPara(String jogadorId) {
		return partida.visaoPrivadaPara(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public VisaoPrivada visaoPrivadaPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPrivadaPara(jogadorId.value());
	}

	/** Visão de preparação do jogador; vazia se a partida não tem preparação. */
	public Optional<VisaoPreparacao> preparacaoPara(String jogadorId) {
		return partida.preparacao() == null ? Optional.empty()
				: Optional.of(partida.preparacao().visaoPara(jogadorId));
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public Optional<VisaoPreparacao> preparacaoPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return preparacaoPara(jogadorId.value());
	}

	/** Decisão pendente atual (global), se houver. */
	public Optional<Partida.DecisaoPendente> decisaoPendente() {
		return Optional.ofNullable(partida.decisaoPendente());
	}

	/** Resumo de início de turno ainda não lido pelo jogador, se houver. */
	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(String jogadorId) {
		return partida.resumoInicioTurno(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return resumoInicioTurno(jogadorId.value());
	}

	/** Destinos de movimento alcançáveis pelo jogador agora. */
	public List<PosicaoNavio> destinosMovimento(String jogadorId) {
		return partida.destinosMovimento(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public List<PosicaoNavio> destinosMovimento(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return destinosMovimento(jogadorId.value());
	}

	/** Quantidade de ações restantes no turno atual. */
	public int acoesRestantes() {
		return partida.acoesRestantes();
	}

	/** Identificador do jogador com o turno ativo (vazio se indisponível). */
	public String jogadorAtivo() {
		return partida.jogadorAtivo();
	}

	/** Última sequência aplicada pelo jogador. */
	public long ultimaSequencia(String jogadorId) {
		return partida.ultimaSequencia(jogadorId);
	}

	/** Sobrecarga tipada (D-022) de consulta autorizada. */
	public long ultimaSequencia(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return ultimaSequencia(jogadorId.value());
	}
}
