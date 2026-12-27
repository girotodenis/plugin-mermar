package com.dsg.nexusmod.mermar.apresentacao.controlador;

import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.IntencaoJogo;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/** Traduz eventos da fatia de preparação/draft/seleção em intenções de caso de uso. */
public final class ControladorPreparacao {

	/**
	 * Traduz eventos da preparação, do draft de capitães e das seleções
	 * iniciais. Converte enums de navegação/carta e valida campos obrigatórios;
	 * devolve {@code null} quando o evento pertence a outra área.
	 *
	 * @param evento evento tipado da tela
	 * @return intenção correspondente ou {@code null} se não pertencer à
	 *         preparação
	 * @throws IllegalArgumentException se {@code evento} for {@code null}, um
	 *                                  campo obrigatório estiver ausente ou um
	 *                                  enum for inválido
	 */
	public IntencaoJogo traduzir(EventoJogo evento) {
		if (evento == null) {
			throw new IllegalArgumentException("evento é obrigatório");
		}
		if (evento instanceof EventoJogo.EscolherEvento e) {
			return IntencaoJogo.escolherEvento(exigirTexto(e.eventoId(), "evento"));
		}
		if (evento instanceof EventoJogo.EscolherNavio e) {
			TipoNavio navio = TipoNavio.valueOf(exigirTexto(e.navio(), "navio").toUpperCase());
			String capitao = e.capitaoId();
			return capitao == null || capitao.isBlank()
					? IntencaoJogo.escolherNavio(navio)
					: IntencaoJogo.escolherNavio(capitao, navio);
		}
		if (evento instanceof EventoJogo.EscolherCapitaoDraft e) {
			return IntencaoJogo.escolherCapitaoDraft(exigirTexto(e.capitaoId(), "capitão"));
		}
		if (evento instanceof EventoJogo.EscolherSucessor e) {
			TipoNavio navio = TipoNavio.valueOf(exigirTexto(e.navio(), "navio").toUpperCase());
			return IntencaoJogo.escolherSucessor(exigirTexto(e.capitaoId(), "capitão"), navio);
		}
		if (evento instanceof EventoJogo.AdicionarCartaTeste e) {
			return IntencaoJogo.adicionarCartaTeste(
					TipoCarta.valueOf(exigirTexto(e.tipo(), "tipo").toUpperCase()),
					exigirTexto(e.cartaId(), "carta"));
		}
		if (evento instanceof EventoJogo.AdicionarRecursoTeste e) {
			// Recurso de teste aceita tipo textual livre e carta opcional; as regras
			// continuam no agregado autoritativo.
			return IntencaoJogo.adicionarRecursoTeste(exigirTexto(e.tipo(), "tipo"),
					e.cartaId(), e.quantidade());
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
