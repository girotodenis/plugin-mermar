package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Rumor;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoRumor;

/**
 * Rumor "Las Tres Torres": escolha entre duas opções configuradas em
 * {@code opcao-1}/{@code opcao-2}:
 * <ul>
 *   <li>opção 1: 15 ouros e recompensa ESPANHA +1 nível;</li>
 *   <li>opção 2: 5 ouros e tentativa de obter um rumor em segredo (somente sem
 *   rumores secretos em mão e com preparação carregada; o rumor entra direto
 *   como secreto, sem checagem de {@code permiteOutroRumor}).</li>
 * </ul>
 * Se o jogador já tem recompensa ESPANHA positiva, a opção 1 é aplicada
 * automaticamente, sem abrir escolha.
 */
public enum LasTresTorres implements EfeitoRumor {
	INSTANCIA;

	@Override
	public ResultadoEfeitoRumor aplicar(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor) {
		String opcao1 = rumor.metadado("opcao-1");
		String opcao2 = rumor.metadado("opcao-2");
		if (contexto.recompensaDe(jogadorId, Nacao.ESPANHA) > 0) {
			// Já aliado da Espanha: opção 1 aplicada automaticamente.
			String detalhe = aplicarOpcao1(contexto, jogadorId);
			return new ResultadoEfeitoRumor(false, detalhe);
		}
		String descricao = "Rumor " + rumor.id() + " (Las Tres Torres): escolher efeito";
		contexto.solicitarEscolhaRumor(jogadorId, rumor, descricao, List.of(opcao1, opcao2),
				DadosEscolhaRumor.vazios());
		return new ResultadoEfeitoRumor(true, "Escolha pendente: " + descricao);
	}

	@Override
	public String aplicarEscolha(ContextoEfeitoRumor contexto, String jogadorId, Rumor rumor, String opcao,
			DadosEscolhaRumor dados) {
		String opcao1 = rumor.metadado("opcao-1");
		return opcao.equals(opcao1) ? aplicarOpcao1(contexto, jogadorId)
				: aplicarOpcao2(contexto, jogadorId);
	}

	private static String aplicarOpcao1(ContextoEfeitoRumor contexto, String jogadorId) {
		RumorApoio.concederOuro(contexto, jogadorId, 15);
		int antes = contexto.recompensaDe(jogadorId, Nacao.ESPANHA);
		int depois = contexto.definirRecompensa(jogadorId, Nacao.ESPANHA, antes + 1);
		return "Las Tres Torres: opção 1 (15 ouros e recompensa ESPANHA nível " + depois + ")";
	}

	private static String aplicarOpcao2(ContextoEfeitoRumor contexto, String jogadorId) {
		RumorApoio.concederOuro(contexto, jogadorId, 5);
		Rumor novo = null;
		// Só tenta novo rumor secreto quando o jogador não tem nenhum rumor secreto na mão.
		if (contexto.possuiPreparacao() && contexto.rumoresSecretos(jogadorId).isEmpty()) {
			Optional<Carta> carta = contexto.comprarCarta(TipoCarta.RUMOR);
			if (carta.isPresent()) {
				novo = new Rumor(carta.get());
				contexto.adicionarRumorSecreto(jogadorId, novo);
				contexto.registrarMensagemPrivada(jogadorId, "Rumor obtido em segredo: " + novo.id());
			}
		}
		return "Las Tres Torres: opção 2 (5 ouros"
				+ (novo == null ? "; sem rumor disponível no baralho" : " e rumor obtido em segredo") + ")";
	}
}
