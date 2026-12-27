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

/** Casos de uso de consultas autorizadas (visões e estado público derivado). */
public final class CasoUsoVisaoPartida {

	private final Partida partida;

	public CasoUsoVisaoPartida(Partida partida) {
		this.partida = Objects.requireNonNull(partida, "partida é obrigatória");
	}

	public VisaoJogador visaoPara(String jogadorId) {
		return partida.visaoPara(jogadorId);
	}

	public VisaoJogador visaoPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPara(jogadorId.value());
	}

	public VisaoPublica visaoPublicaPara(String jogadorId) {
		return partida.visaoPublicaPara(jogadorId);
	}

	public VisaoPublica visaoPublicaPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPublicaPara(jogadorId.value());
	}

	public VisaoPrivada visaoPrivadaPara(String jogadorId) {
		return partida.visaoPrivadaPara(jogadorId);
	}

	public VisaoPrivada visaoPrivadaPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return visaoPrivadaPara(jogadorId.value());
	}

	public Optional<VisaoPreparacao> preparacaoPara(String jogadorId) {
		return partida.preparacao() == null ? Optional.empty()
				: Optional.of(partida.preparacao().visaoPara(jogadorId));
	}

	public Optional<VisaoPreparacao> preparacaoPara(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return preparacaoPara(jogadorId.value());
	}

	public Optional<Partida.DecisaoPendente> decisaoPendente() {
		return Optional.ofNullable(partida.decisaoPendente());
	}

	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(String jogadorId) {
		return partida.resumoInicioTurno(jogadorId);
	}

	public Optional<Partida.ResumoInicioTurno> resumoInicioTurno(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return resumoInicioTurno(jogadorId.value());
	}

	public List<PosicaoNavio> destinosMovimento(String jogadorId) {
		return partida.destinosMovimento(jogadorId);
	}

	public List<PosicaoNavio> destinosMovimento(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return destinosMovimento(jogadorId.value());
	}

	public int acoesRestantes() {
		return partida.acoesRestantes();
	}

	public String jogadorAtivo() {
		return partida.jogadorAtivo();
	}

	public long ultimaSequencia(String jogadorId) {
		return partida.ultimaSequencia(jogadorId);
	}

	public long ultimaSequencia(JogadorId jogadorId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		return ultimaSequencia(jogadorId.value());
	}
}
