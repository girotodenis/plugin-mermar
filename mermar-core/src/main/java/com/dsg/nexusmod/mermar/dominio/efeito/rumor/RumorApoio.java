package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;

/**
 * Utilitários compartilhados pelas estratégias de RUMOR (pacote-privado).
 *
 * <p>Concentra concessão de ouro e a regra de entrega de um novo rumor: cartas
 * com {@code permiteOutroRumor} tornam-se rumores visíveis (sem ocupar o limite
 * de rumores secretos); as demais são guardadas em segredo até o limite do
 * jogador, e o excedente é descartado.</p>
 */
final class RumorApoio {

	private RumorApoio() {
	}

	static void concederOuro(ContextoEfeitoRumor contexto, String jogadorId, int valor) {
		if (valor > 0) {
			contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) + valor);
		}
	}

	/**
	 * Retira um rumor do baralho e o entrega ao jogador: rumor especial
	 * ({@code permiteOutroRumor}) fica visível; os demais vão para os secretos.
	 *
	 * @return rumor obtido, ou {@code null} sem preparação, sem carta ou com
	 * limite de rumores secretos atingido
	 */
	static Rumor obterRumorDoBaralho(ContextoEfeitoRumor contexto, String jogadorId) {
		if (!contexto.possuiPreparacao()) {
			return null;
		}
		if (contexto.rumoresSecretos(jogadorId).size() >= contexto.limiteRumores(jogadorId)) {
			return null;
		}
		Optional<Carta> carta = contexto.comprarCarta(TipoCarta.RUMOR);
		if (carta.isEmpty()) {
			return null;
		}
		Rumor novo = new Rumor(carta.get());
		if (novo.permiteOutroRumor()) {
			contexto.adicionarRumorVisivel(jogadorId, novo);
			contexto.registrarMensagemPrivada(jogadorId, "Rumor especial visível: " + novo.id());
		} else {
			contexto.adicionarRumorSecreto(jogadorId, novo);
			contexto.registrarMensagemPrivada(jogadorId, "Rumor obtido em segredo: " + novo.id());
		}
		return novo;
	}

	/**
	 * Entrega ao jogador uma carta de rumor já escolhida em um efeito: se for
	 * rumor especial, mantém visível (sem verificar limite); caso contrário,
	 * guarda em segredo ou descarta quando o limite foi atingido.
	 */
	static String entregarRumorDeEfeito(ContextoEfeitoRumor contexto, String jogadorId, Carta carta) {
		Rumor novo = new Rumor(carta);
		if (novo.permiteOutroRumor()) {
			contexto.adicionarRumorVisivel(jogadorId, novo);
			contexto.registrarMensagemPrivada(jogadorId, "Rumor especial visível: " + novo.id());
			return "rumor especial mantido visível: " + novo.id();
		}
		if (contexto.rumoresSecretos(jogadorId).size() >= contexto.limiteRumores(jogadorId)) {
			contexto.descartarCartaRumor(carta);
			return "limite de rumores atingido; " + novo.id() + " descartado";
		}
		contexto.adicionarRumorSecreto(jogadorId, novo);
		contexto.registrarMensagemPrivada(jogadorId, "Rumor obtido em segredo: " + novo.id());
		return "rumor obtido em segredo: " + novo.id();
	}
}
