package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoGloriaNegativoCargaOuro;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeGloriaCargaOuroEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.ImunidadeMalandragemEspecialista;
import com.dsg.nexusmod.mermar.dominio.efeito.especialista.RegistroEspecialistas;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code MALANDRAGEM}.
 *
 * <p>Exige que o jogador esteja em um porto. Rouba 5 ouros de outro jogador com
 * ao menos 5 ouros que não esteja protegido por especialista imune a cartas de
 * glória que afetam negativamente carga ou ouro ({@code Malandragem} declara
 * {@link EfeitoGloriaNegativoCargaOuro}; ex.: comissário de bordo com
 * {@link ImunidadeGloriaCargaOuroEspecialista} e a compatibilidade histórica
 * {@link ImunidadeMalandragemEspecialista}). Sem alvos elegíveis, rejeita; um
 * alvo aplica direto; vários alvos abrem escolha pendente. A transferência
 * registra evento público {@code MALANDRAGEM}, mensagem privada ao alvo e
 * incrementa a versão do estado. Estratégia sem estado.</p>
 */
public enum Malandragem implements EfeitoGloria, EfeitoGloriaNegativoCargaOuro {
	INSTANCIA;

	private static final int OURO_MALANDRAGEM = 5;

	/**
	 * Valida o porto e a lista de alvos elegíveis, aplicando ou solicitando escolha.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado com {@code escolhaPendente=true} quando há mais de um alvo;
	 *         caso contrário, o resultado do roubo
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com
	 *         {@code COMANDO_INVALIDO} fora de porto ou {@code ALVO_INVALIDO} sem
	 *         alvo elegível
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		PosicaoNavio posicao = contexto.posicaoDe(jogadorId).orElse(null);
		if (posicao == null || !posicao.emPorto()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Malandragem exige que o jogador esteja em um porto");
		}
		List<String> alvos = new ArrayList<>();
		for (String outro : contexto.jogadores()) {
			if (outro.equals(jogadorId)) {
				continue;
			}
			if (contexto.ouroDe(outro) >= OURO_MALANDRAGEM
					&& !protegidoContraMalandragem(contexto, outro)) {
				alvos.add(outro);
			}
		}
		if (alvos.isEmpty()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.ALVO_INVALIDO,
					"Malandragem sem alvo elegível (5 ouros e sem comissário de bordo ou outro "
							+ "especialista imune a cartas de glória que afetam carga ou ouro)");
		}
		if (alvos.size() == 1) {
			return aplicarAlvo(contexto, jogadorId, alvos.get(0));
		}
		String descricao = "Malandragem: escolher jogador para roubar 5 ouros";
		contexto.solicitarEscolhaGloria(jogadorId, gloria, descricao, alvos,
				DadosEscolhaGloria.vazios());
		return new ResultadoEfeitoGloria(true, "Escolha pendente: " + descricao, ObjetoJson.empty());
	}

	/**
	 * Aplica o roubo ao alvo escolhido.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que resolve a escolha
	 * @param gloria    carta de glória em resolução
	 * @param opcao     id do jogador escolhido como alvo
	 * @param dados     dados auxiliares da escolha
	 * @return detalhe textual do roubo ou da falha de validação
	 */
	@Override
	public String aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		return aplicarAlvo(contexto, jogadorId, opcao).detalhe();
	}

	private static boolean protegidoContraMalandragem(ContextoEfeitoGloria contexto, String jogadorId) {
		List<Especialista> especialistas = contexto.especialistasDe(jogadorId);
		if (ImunidadeGloriaCargaOuroEspecialista.jogadorImuneA(especialistas, EfeitoCarta.MALANDRAGEM)) {
			return true;
		}
		for (Especialista especialista : especialistas) {
			if (RegistroEspecialistas.PADRAO
					.capacidade(especialista.tipo(), ImunidadeMalandragemEspecialista.class).isPresent()) {
				return true;
			}
		}
		return false;
	}

	private static ResultadoEfeitoGloria aplicarAlvo(ContextoEfeitoGloria contexto, String jogadorId,
			String alvoId) {
		int ouroAlvo = contexto.ouroDe(alvoId);
		if (ouroAlvo < OURO_MALANDRAGEM) {
			return new ResultadoEfeitoGloria(false,
					"Malandragem: " + alvoId + " não possui 5 ouros", ObjetoJson.empty());
		}
		contexto.definirOuro(alvoId, ouroAlvo - OURO_MALANDRAGEM);
		contexto.definirOuro(jogadorId, contexto.ouroDe(jogadorId) + OURO_MALANDRAGEM);
		contexto.registrarEventoPublico(jogadorId, "MALANDRAGEM",
				"Malandragem: " + jogadorId + " roubou 5 ouros de " + alvoId);
		contexto.registrarMensagemPrivada(alvoId, "Malandragem: perdeu 5 ouros para " + jogadorId);
		contexto.incrementarVersao();
		ObjetoJson extra = ObjetoJson.builder()
				.put("alvo", alvoId)
				.put("ouroRoubado", BigDecimal.valueOf(OURO_MALANDRAGEM))
				.build();
		return new ResultadoEfeitoGloria(false,
				"Malandragem: roubou 5 ouros de " + alvoId, extra);
	}
}
