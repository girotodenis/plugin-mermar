package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/** Casos de uso de porto, comércio, estaleiro, rumores e missões. */
public final class CasoUsoPortoPartida {

	private final CasoUsoComandosPartida comandos;

	public CasoUsoPortoPartida(CasoUsoComandosPartida comandos) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
	}

	public ResultadoJogo abrirAcaoPorto(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.abrirAcaoPorto());
	}

	public ResultadoJogo vender(String jogadorId, long sequencia, List<String> cargas) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.vender(cargas));
	}

	public ResultadoJogo consultarOfertaCompra(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.consultarOfertaCompra());
	}

	public ResultadoJogo comprar(String jogadorId, long sequencia, List<String> cargas) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.comprar(cargas));
	}

	public ResultadoJogo comprarNavio(String jogadorId, long sequencia, TipoNavio tipo) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.comprarNavio(tipo));
	}

	public ResultadoJogo reparar(String jogadorId, long sequencia, LocalImpacto local, int pontos) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.reparar(local, pontos));
	}

	public ResultadoJogo comprarModificacao(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.comprarModificacao());
	}

	public ResultadoJogo reativarCasco(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.reativarCasco());
	}

	public ResultadoJogo armaEspecial(String jogadorId, long sequencia, String operacao, String armaId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.armaEspecial(operacao, armaId));
	}

	public ResultadoJogo recrutarTestar(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.recrutarTestar());
	}

	public ResultadoJogo recrutarConfirmar(String jogadorId, long sequencia, int tripulantes) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.recrutarConfirmar(tripulantes));
	}

	public ResultadoJogo recrutarCancelar(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.recrutarCancelar());
	}

	public ResultadoJogo obterRumor(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.obterRumor());
	}

	public ResultadoJogo investigarRumorNoPorto(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.investigarRumorNoPorto());
	}

	public ResultadoJogo reivindicarMissao(String jogadorId, long sequencia, String missaoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.reivindicarMissao(missaoId));
	}

	public ResultadoJogo progressoMissao(String jogadorId, long sequencia, String missaoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.progressoMissao(missaoId));
	}

	public ResultadoJogo concluirMissao(String jogadorId, long sequencia, String missaoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.concluirMissao(missaoId));
	}

	public ResultadoJogo contratarEspecialista(String jogadorId, long sequencia, String cartaId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.contratarEspecialista(cartaId));
	}

	public ResultadoJogo contratarEspecialista(JogadorId jogadorId, long sequencia, CartaId cartaId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return contratarEspecialista(jogadorId.value(), sequencia, cartaId.value());
	}
}
