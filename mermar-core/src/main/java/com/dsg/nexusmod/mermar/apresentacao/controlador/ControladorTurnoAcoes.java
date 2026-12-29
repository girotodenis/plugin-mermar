package com.dsg.nexusmod.mermar.apresentacao.controlador;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.dominio.Nacao;

/**
 * Traduz eventos de tabuleiro/menu/ações/decisões/glória/saque/fim em
 * intenções tipadas. Valida somente a presença/seleção dos dados de
 * apresentação; as regras continuam no agregado autoritativo.
 */
public final class ControladorTurnoAcoes {

	/**
	 * Traduz eventos de tabuleiro, menu, ações de turno, decisões, cartas de
	 * glória, perdão e saque em intenções tipadas. Normaliza textos e enums e
	 * devolve {@code null} para eventos de preparação ou porto, que são
	 * tratados pelos controllers específicos.
	 *
	 * @param evento evento tipado da tela
	 * @return intenção correspondente ou {@code null} se o evento pertencer a
	 *         outra área
	 * @throws IllegalArgumentException se {@code evento} for {@code null} ou um
	 *                                  campo obrigatório estiver ausente/inválido
	 */
	public IntencaoJogo traduzir(EventoJogo evento) {
		if (evento == null) {
			throw new IllegalArgumentException("evento é obrigatório");
		}
		if (evento instanceof EventoJogo.Passar) {
			return IntencaoJogo.passar();
		}
		if (evento instanceof EventoJogo.DeclararVitoria) {
			return IntencaoJogo.declararVitoria();
		}
		if (evento instanceof EventoJogo.Aposentar) {
			return IntencaoJogo.aposentar();
		}
		if (evento instanceof EventoJogo.AbrirAcaoPorto) {
			return IntencaoJogo.abrirAcaoPorto();
		}
		if (evento instanceof EventoJogo.ConsultarCompra) {
			return IntencaoJogo.consultarOfertaCompra();
		}
		if (evento instanceof EventoJogo.Mover e) {
			String zona = exigirTexto(e.zona(), "zona");
			// Porto em branco equivale a deslocamento sem porto de destino.
			String porto = e.porto() == null ? null : e.porto().trim();
			return IntencaoJogo.mover(zona, porto == null || porto.isBlank() ? null : porto);
		}
		if (evento instanceof EventoJogo.Rastrear e) {
			return IntencaoJogo.rastrear(e.alvo());
		}
		if (evento instanceof EventoJogo.InvestigarRumor e) {
			return IntencaoJogo.investigarRumor(e.rumorId());
		}
		if (evento instanceof EventoJogo.ConfirmarResumo e) {
			return IntencaoJogo.confirmarResumo(e.resumoId());
		}
		if (evento instanceof EventoJogo.ConfirmarFeedback e) {
			return IntencaoJogo.confirmarFeedback(e.feedbackId());
		}
		if (evento instanceof EventoJogo.UsarCartaGloria e) {
			return IntencaoJogo.usarCartaGloria(exigirTexto(e.cartaId(), "carta"));
		}
		if (evento instanceof EventoJogo.ResolverDecisao e) {
			String decisaoId = exigirTexto(e.decisaoId(), "decisão");
			String opcao = e.opcao() == null ? "" : e.opcao().trim();
			if (opcao.isBlank()) {
				throw new IllegalArgumentException("opção da decisão é obrigatória");
			}
			return IntencaoJogo.resolverDecisao(decisaoId, opcao, e.dadosSelecionados());
		}
		if (evento instanceof EventoJogo.PagarPerdao e) {
			return IntencaoJogo.pagarPerdao(exigirTexto(e.eventoId(), "evento"),
					Nacao.valueOf(exigirTexto(e.nacao(), "nação").toUpperCase()));
		}
		if (evento instanceof EventoJogo.AplicarSaque e) {
			return IntencaoJogo.aplicarSaque(e.modo());
		}
		if (evento instanceof EventoJogo.AplicarSaqueSelecao e) {
			// A seleção detalhada do saque viaja como saque no modo SELECAO.
			return IntencaoJogo.aplicarSaque("SELECAO", e.ouro(), e.cargas(), e.cartas(), e.rumor(),
					e.armas(), e.especialistas(), e.capturarNavio());
		}
		// Eventos de porto são traduzidos por ControladorPorto.
		if (evento instanceof EventoJogo.Estaleiro || evento instanceof EventoJogo.Recrutar
				|| evento instanceof EventoJogo.Missao || evento instanceof EventoJogo.Rumor
				|| evento instanceof EventoJogo.Vender || evento instanceof EventoJogo.Comprar
				|| evento instanceof EventoJogo.ContratarEspecialista
				|| evento instanceof EventoJogo.EnterrarOuro) {
			return null;
		}
		// Eventos de preparação/draft são traduzidos por ControladorPreparacao.
		if (evento instanceof EventoJogo.EscolherEvento || evento instanceof EventoJogo.EscolherNavio
				|| evento instanceof EventoJogo.EscolherCapitaoDraft
				|| evento instanceof EventoJogo.EscolherSucessor
				|| evento instanceof EventoJogo.AdicionarCartaTeste) {
			return null;
		}
		return null;
	}

	private static String exigirTexto(String valor, String campo) {
		if (valor == null || valor.isBlank()) {
			throw new IllegalArgumentException(campo + " é obrigatório");
		}
		return valor.trim();
	}
}
