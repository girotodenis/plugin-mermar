package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.ZonaMaritima;
import com.dsg.nexusmod.mermar.dominio.decisao.DadosEscolhaGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeitoGloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Carta GLÓRIA {@code ATIVIDADE_NAVAL}.
 *
 * <p>Move um NPC para uma zona marítima adjacente, ao custo de 5 ouros do saldo
 * em porto e 1 ação do turno. Pré-condições: ser o próprio turno, possuir ação
 * disponível, saldo disponível no porto &gt;= 5 e existir ao menos um NPC em
 * zona com vizinha adjacente (o helper percorre todos os NPCs, sem filtrar a
 * categoria naval). Havendo uma única opção {@code npcId->zona}, aplica o
 * movimento direto; havendo várias, abre escolha pendente. Estratégia sem
 * estado.</p>
 */
public enum AtividadeNaval implements EfeitoGloria {
	INSTANCIA;

	private static final int CUSTO_ATIVIDADE_NAVAL = 5;

	/**
	 * Valida pré-condições e aplica o movimento ou solicita a escolha do movimento.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que ativou a carta
	 * @param sequencia sequência da resolução
	 * @param gloria    carta de glória avaliada
	 * @return resultado com {@code escolhaPendente=true} quando há mais de uma
	 *         opção; caso contrário, o resultado do movimento
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com códigos
	 *         {@code FORA_DO_TURNO}, {@code SEM_ACOES}, {@code OURO_INSUFICIENTE} ou
	 *         {@code COMANDO_INVALIDO}
	 */
	@Override
	public ResultadoEfeitoGloria aplicar(ContextoEfeitoGloria contexto, String jogadorId, long sequencia,
			Gloria gloria) {
		if (!contexto.turnoDe(jogadorId)) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.FORA_DO_TURNO,
					"Atividade naval exige o próprio turno");
		}
		if (!contexto.possuiAcoesNoTurno(jogadorId)) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.SEM_ACOES,
					"Atividade naval exige uma ação disponível");
		}
		if (contexto.saldoDisponivelNoPorto(jogadorId) < CUSTO_ATIVIDADE_NAVAL) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					"Atividade naval exige " + CUSTO_ATIVIDADE_NAVAL + " ouros");
		}
		List<String> opcoes = movimentosNavalDisponiveis(contexto);
		if (opcoes.isEmpty()) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.COMANDO_INVALIDO,
					"Atividade naval sem navio NPC em zona com vizinha adjacente");
		}
		if (opcoes.size() == 1) {
			return aplicarMovimento(contexto, jogadorId, opcoes.get(0));
		}
		String descricao = "Atividade naval: escolher navio NPC e zona adjacente ("
				+ CUSTO_ATIVIDADE_NAVAL + " ouros e 1 ação)";
		contexto.solicitarEscolhaGloria(jogadorId, gloria, descricao, opcoes,
				DadosEscolhaGloria.vazios());
		return new ResultadoEfeitoGloria(true, "Escolha pendente: " + descricao, ObjetoJson.empty());
	}

	/**
	 * Executa o movimento escolhido no formato {@code npcId->zonaId}.
	 *
	 * @param contexto  contrato de estado da partida
	 * @param jogadorId jogador que resolve a escolha
	 * @param gloria    carta de glória em resolução
	 * @param opcao     movimento no formato {@code npcId->zonaId}
	 * @param dados     dados auxiliares da escolha
	 * @return detalhe textual do movimento aplicado ou da falha de validação
	 */
	@Override
	public String aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			DadosEscolhaGloria dados) {
		return aplicarMovimento(contexto, jogadorId, opcao).detalhe();
	}

	private static List<String> movimentosNavalDisponiveis(ContextoEfeitoGloria contexto) {
		List<String> opcoes = new ArrayList<>();
		if (!contexto.possuiTabuleiro()) {
			return opcoes;
		}
		for (Npc npc : contexto.npcs()) {
			ZonaMaritima zona = contexto.zona(npc.zonaId()).orElse(null);
			if (zona == null) {
				continue;
			}
			for (String destino : zona.adjacentes()) {
				opcoes.add(npc.id() + "->" + destino);
			}
		}
		return opcoes;
	}

	private static ResultadoEfeitoGloria aplicarMovimento(ContextoEfeitoGloria contexto, String jogadorId,
			String opcao) {
		int seta = opcao == null ? -1 : opcao.indexOf("->");
		if (seta <= 0 || seta >= opcao.length() - 2) {
			return new ResultadoEfeitoGloria(false, "Atividade naval: opção inválida " + opcao,
					ObjetoJson.empty());
		}
		String npcId = opcao.substring(0, seta).trim();
		String destino = opcao.substring(seta + 2).trim();
		Npc npc = contexto.npcs().stream()
				.filter(candidato -> candidato.id().equals(npcId))
				.findFirst().orElse(null);
		if (npc == null || !contexto.possuiTabuleiro()) {
			return new ResultadoEfeitoGloria(false, "Atividade naval: NPC não encontrado " + npcId,
					ObjetoJson.empty());
		}
		ZonaMaritima zona = contexto.zona(npc.zonaId()).orElse(null);
		if (zona == null || !zona.adjacenteA(destino)) {
			return new ResultadoEfeitoGloria(false,
					"Atividade naval: destino não adjacente a " + npc.zonaId() + ": " + destino,
					ObjetoJson.empty());
		}
		if (contexto.saldoDisponivelNoPorto(jogadorId) < CUSTO_ATIVIDADE_NAVAL) {
			return new ResultadoEfeitoGloria(false,
					"Atividade naval: ouro insuficiente para pagar " + CUSTO_ATIVIDADE_NAVAL, ObjetoJson.empty());
		}
		if (!contexto.turnoDe(jogadorId) || !contexto.possuiAcoesNoTurno(jogadorId)) {
			return new ResultadoEfeitoGloria(false,
					"Atividade naval: ação indisponível no turno de " + jogadorId, ObjetoJson.empty());
		}
		// Débito e consumo de ação ocorrem antes do movimento; o registro público/privado
		// e o incremento de versão fecham a transação.
		contexto.debitarOuroNoPorto(jogadorId, CUSTO_ATIVIDADE_NAVAL);
		contexto.consumirAcaoNoTurno(jogadorId);
		contexto.moverNpc(npc, destino);
		contexto.registrarEventoPublico(jogadorId, "ATIVIDADE_NAVAL",
				"Atividade naval: NPC " + npc.id() + " movido para " + destino);
		contexto.registrarMensagemPrivada(jogadorId,
				"Atividade naval: NPC " + npc.id() + " movido para " + destino + " por "
						+ CUSTO_ATIVIDADE_NAVAL + " ouros");
		contexto.incrementarVersao();
		ObjetoJson extra = ObjetoJson.builder()
				.put("npc", npc.id())
				.put("zona", destino)
				.put("custo", BigDecimal.valueOf(CUSTO_ATIVIDADE_NAVAL))
				.build();
		return new ResultadoEfeitoGloria(false,
				"Atividade naval: NPC " + npc.id() + " movido para " + destino, extra);
	}
}
