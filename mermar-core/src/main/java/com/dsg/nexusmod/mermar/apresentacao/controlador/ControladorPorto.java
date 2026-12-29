package com.dsg.nexusmod.mermar.apresentacao.controlador;

import java.math.BigDecimal;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.json.NumeroJson;

/**
 * Traduz eventos das telas de porto (comércio, estaleiro, recrutamento, rumor,
 * missão, especialista e enterro) em intenções tipadas.
 */
public final class ControladorPorto {

	/**
	 * Traduz eventos das telas de porto em intenções tipadas, normalizando
	 * serviços/operações para maiúsculas e validando campos obrigatórios.
	 * Devolve {@code null} para eventos de outra área (preparação/turno).
	 *
	 * @param evento evento tipado da tela
	 * @return intenção correspondente ou {@code null} se o evento não pertencer
	 *         ao porto
	 * @throws IllegalArgumentException se {@code evento} for {@code null}, um
	 *                                  campo obrigatório estiver ausente ou um
	 *                                  enum de domínio for inválido
	 */
	public IntencaoJogo traduzir(EventoJogo evento) {
		if (evento == null) {
			throw new IllegalArgumentException("evento é obrigatório");
		}
		if (evento instanceof EventoJogo.Vender e) {
			return IntencaoJogo.vender(e.cargas());
		}
		if (evento instanceof EventoJogo.Comprar e) {
			return IntencaoJogo.comprar(e.cargas());
		}
		if (evento instanceof EventoJogo.Estaleiro e) {
			return traduzirEstaleiro(e);
		}
		if (evento instanceof EventoJogo.Recrutar e) {
			return traduzirRecrutamento(e);
		}
		if (evento instanceof EventoJogo.Missao e) {
			return traduzirMissao(e);
		}
		if (evento instanceof EventoJogo.Rumor e) {
			return traduzirRumor(e);
		}
		if (evento instanceof EventoJogo.ContratarEspecialista e) {
			return IntencaoJogo.contratarEspecialista(exigirTexto(e.cartaId(), "carta"));
		}
		if (evento instanceof EventoJogo.EnterrarOuro e) {
			return IntencaoJogo.enterrarOuro(e.quantidade());
		}
		return null;
	}

	private static IntencaoJogo traduzirEstaleiro(EventoJogo.Estaleiro e) {
		String servico = exigirTexto(e.servico(), "serviço").toUpperCase();
		// Compra de navio e arma especial têm intenções dedicadas; os demais
		// serviços seguem como atividade genérica do estaleiro.
		if (AcaoPorto.SERVICO_COMPRAR_NAVIO.equals(servico) && e.navio() != null && !e.navio().isBlank()) {
			return IntencaoJogo.comprarNavio(TipoNavio.valueOf(e.navio().trim().toUpperCase()));
		}
		if (AcaoPorto.SERVICO_ARMA_ESPECIAL.equals(servico)) {
			return IntencaoJogo.armaEspecial(e.operacao(), exigirTexto(e.arma(), "arma"));
		}
		IntencaoJogo intencao = IntencaoJogo.acaoPorto(AcaoPorto.ATIVIDADE_ESTALEIRO)
				.comTexto("servico", servico);
		if (e.navio() != null && !e.navio().isBlank()) {
			intencao = intencao.comTexto("navio", e.navio().trim());
		}
		if (e.local() != null && !e.local().isBlank()) {
			LocalImpacto local = LocalImpacto.valueOf(e.local().trim().toUpperCase());
			intencao = intencao.comTexto("local", local.name());
		}
		if (e.pontos() != null) {
			intencao = intencao.com("pontos", new NumeroJson(BigDecimal.valueOf(e.pontos())));
		}
		if (e.operacao() != null && !e.operacao().isBlank()) {
			intencao = intencao.comTexto("operacao", e.operacao().trim());
		}
		return intencao;
	}

	private static IntencaoJogo traduzirRecrutamento(EventoJogo.Recrutar e) {
		String operacao = e.operacao() == null ? "" : e.operacao().trim().toUpperCase();
		// Testar, confirmar e cancelar usam intenções dedicadas; confirmar exige
		// a quantidade de tripulantes selecionada.
		if (AcaoPorto.RECRUTAMENTO_TESTAR.equals(operacao)) {
			return IntencaoJogo.recrutarTestar();
		}
		if (AcaoPorto.RECRUTAMENTO_CONFIRMAR.equals(operacao)) {
			if (e.tripulantes() == null) {
				throw new IllegalArgumentException("tripulantes é obrigatório para confirmar recrutamento");
			}
			return IntencaoJogo.recrutarConfirmar(e.tripulantes());
		}
		if (AcaoPorto.RECRUTAMENTO_CANCELAR.equals(operacao)) {
			return IntencaoJogo.recrutarCancelar();
		}
		IntencaoJogo intencao = IntencaoJogo.acaoPorto(AcaoPorto.ATIVIDADE_RECRUTAR);
		if (!operacao.isBlank()) {
			intencao = intencao.comTexto("operacao", operacao);
		}
		// Quantidades negativas são descartadas; a validação final fica no domínio.
		if (e.tripulantes() != null && e.tripulantes() >= 0) {
			intencao = intencao.com("tripulantes", new NumeroJson(BigDecimal.valueOf(e.tripulantes())));
		}
		return intencao;
	}

	private static IntencaoJogo traduzirMissao(EventoJogo.Missao e) {
		String operacao = e.operacao() == null ? "" : e.operacao().trim().toUpperCase();
		String missaoId = e.missaoId() == null ? "" : e.missaoId().trim();
		// Operações estruturadas exigem o id da missão; sem id, cai na atividade
		// genérica para o domínio decidir/rejeitar.
		if ("REIVINDICAR".equals(operacao) && !missaoId.isBlank()) {
			return IntencaoJogo.reivindicarMissao(missaoId);
		}
		if ("PROGRESSO".equals(operacao) && !missaoId.isBlank()) {
			return IntencaoJogo.progressoMissao(missaoId);
		}
		if ("CONCLUIR".equals(operacao) && !missaoId.isBlank()) {
			return IntencaoJogo.concluirMissao(missaoId);
		}
		IntencaoJogo intencao = IntencaoJogo.acaoPorto(AcaoPorto.ATIVIDADE_MISSAO);
		if (!operacao.isBlank()) {
			intencao = intencao.comTexto("operacao", operacao);
		}
		if (!missaoId.isBlank()) {
			intencao = intencao.comTexto("missao", missaoId);
		}
		return intencao;
	}

	private static IntencaoJogo traduzirRumor(EventoJogo.Rumor e) {
		String operacao = e.operacao() == null ? "" : e.operacao().trim().toUpperCase();
		// Obter e investigar têm intenções dedicadas; demais operações vão como
		// atividade de rumor genérica.
		if ("OBTER".equals(operacao)) {
			return IntencaoJogo.obterRumor();
		}
		if ("INVESTIGAR".equals(operacao)) {
			return IntencaoJogo.investigarRumorNoPorto();
		}
		IntencaoJogo intencao = IntencaoJogo.acaoPorto(AcaoPorto.ATIVIDADE_RUMOR);
		if (!operacao.isBlank()) {
			intencao = intencao.comTexto("operacao", operacao);
		}
		return intencao;
	}

	private static String exigirTexto(String valor, String campo) {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException(campo + " é obrigatório");
		}
		return valor.trim();
	}
}
