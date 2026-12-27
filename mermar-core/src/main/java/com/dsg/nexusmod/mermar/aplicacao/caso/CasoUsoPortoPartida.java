package com.dsg.nexusmod.mermar.aplicacao.caso;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.valor.CartaId;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * Casos de uso de porto, comércio, estaleiro, rumores e missões. Cada método
 * monta a intenção tipada; disponibilidade, custo, demanda, limites de
 * modificação e efeitos são sempre revalidados pelo agregado autoritativo.
 */
public final class CasoUsoPortoPartida {

	private final CasoUsoComandosPartida comandos;

	public CasoUsoPortoPartida(CasoUsoComandosPartida comandos) {
		this.comandos = Objects.requireNonNull(comandos, "comandos são obrigatórios");
	}

	/** Abre a ação de porto (consulta inicial do estado do porto). */
	public ResultadoJogo abrirAcaoPorto(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.abrirAcaoPorto());
	}

	/** Vende as cargas informadas conforme demanda vigente. */
	public ResultadoJogo vender(String jogadorId, long sequencia, List<String> cargas) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.vender(cargas));
	}

	/** Consulta a oferta de compra do porto (sem confirmar). */
	public ResultadoJogo consultarOfertaCompra(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.consultarOfertaCompra());
	}

	/** Confirma a compra das cargas ofertadas. */
	public ResultadoJogo comprar(String jogadorId, long sequencia, List<String> cargas) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.comprar(cargas));
	}

	/** Compra embarcação no estaleiro. */
	public ResultadoJogo comprarNavio(String jogadorId, long sequencia, TipoNavio tipo) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.comprarNavio(tipo));
	}

	/** Repara pontos de um local de impacto no estaleiro. */
	public ResultadoJogo reparar(String jogadorId, long sequencia, LocalImpacto local, int pontos) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.reparar(local, pontos));
	}

	/** Compra a modificação revelada do porto. */
	public ResultadoJogo comprarModificacao(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.comprarModificacao());
	}

	/** Reativa casco destruído no estaleiro. */
	public ResultadoJogo reativarCasco(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.reativarCasco());
	}

	/** Executa operação de arma especial (compra/venda/instalação) no estaleiro. */
	public ResultadoJogo armaEspecial(String jogadorId, long sequencia, String operacao, String armaId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.armaEspecial(operacao, armaId));
	}

	/** Pré-visualiza custo/disponibilidade do recrutamento. */
	public ResultadoJogo recrutarTestar(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.recrutarTestar());
	}

	/** Confirma o recrutamento de tripulantes. */
	public ResultadoJogo recrutarConfirmar(String jogadorId, long sequencia, int tripulantes) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.recrutarConfirmar(tripulantes));
	}

	/** Cancela recrutamento em andamento. */
	public ResultadoJogo recrutarCancelar(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.recrutarCancelar());
	}

	/** Obtém um rumor do porto pagando o custo vigente. */
	public ResultadoJogo obterRumor(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.obterRumor());
	}

	/** Investiga um rumor disponível no porto. */
	public ResultadoJogo investigarRumorNoPorto(String jogadorId, long sequencia) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.investigarRumorNoPorto());
	}

	/** Reivindica missão disponível no porto. */
	public ResultadoJogo reivindicarMissao(String jogadorId, long sequencia, String missaoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.reivindicarMissao(missaoId));
	}

	/** Registra progresso de missão em andamento. */
	public ResultadoJogo progressoMissao(String jogadorId, long sequencia, String missaoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.progressoMissao(missaoId));
	}

	/** Conclui missão em andamento. */
	public ResultadoJogo concluirMissao(String jogadorId, long sequencia, String missaoId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.concluirMissao(missaoId));
	}

	/** Contrata especialista a partir da carta disponível. */
	public ResultadoJogo contratarEspecialista(String jogadorId, long sequencia, String cartaId) {
		return comandos.executar(jogadorId, sequencia, IntencaoJogo.contratarEspecialista(cartaId));
	}

	/** Sobrecarga tipada (D-022); delega à fachada String. */
	public ResultadoJogo contratarEspecialista(JogadorId jogadorId, long sequencia, CartaId cartaId) {
		Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		Objects.requireNonNull(cartaId, "carta é obrigatória");
		return contratarEspecialista(jogadorId.value(), sequencia, cartaId.value());
	}
}
