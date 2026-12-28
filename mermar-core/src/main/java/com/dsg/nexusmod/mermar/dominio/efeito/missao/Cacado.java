package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Caçado" ({@code CACADO}): transporte de passageiro de Tortuga (P04)
 * a Trinidad (P16).
 *
 * <p>Além da conclusão genérica de {@code TRANSPORTE_ENTRE_PORTOS}
 * (reivindicação em P04 com Influência; conclusão em P16 pagando os 15 ouros
 * do catálogo), enquanto a missão estiver ativa o dono vai ao topo da
 * prioridade de caça de qualquer NPC pirata ativo e um NPC pirata dedicado
 * ({@code CACADO-PIRATA}, "Caçador Pirata", escuna 2/2/2/2) é colocado na zona
 * marítima atual do jogador no início do próximo turno após a reivindicação.
 * Se já houver NPC pirata na zona do jogador, nenhum NPC novo é criado e
 * apenas a prioridade de caça é aplicada. Ao concluir, falhar ou abandonar a
 * missão, o NPC criado é removido e o estado temporário é limpo.</p>
 */
public enum Cacado implements EfeitoMissao {
	INSTANCIA;

	/** Identificador do NPC pirata dedicado da missão. */
	public static final String NPC_ID = "CACADO-PIRATA";

	/** Nome exibível do NPC pirata dedicado da missão. */
	public static final String NPC_NOME = "Caçador Pirata";

	/** Prioridade de caça pirata concedida ao dono da missão enquanto ativa. */
	public static final int PRIORIDADE_ENCONTRO_PIRATA = 1;

	private static final Pericias PERICIAS_NPC = new Pericias(2, 2, 2, 2);

	@Override
	public void aoReivindicar(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		contexto.agendarNpcMissao(jogadorId, missao.id(), NPC_ID);
		contexto.registrarMensagemPrivada(jogadorId,
				nomeMissao(missao)
						+ ": prioridade de caça pirata ativa; o navio pirata " + NPC_NOME
						+ " será colocado na sua zona marítima no início do próximo turno");
	}

	@Override
	public void aoIniciarTurno(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		Optional<ContextoEfeitoMissao.NpcMissao> estado = contexto.npcMissaoDe(jogadorId);
		if (estado.isEmpty() || !missao.id().equals(estado.get().missaoId())
				|| estado.get().colocado()) {
			return;
		}
		PosicaoNavio posicao = contexto.posicaoDe(jogadorId).orElse(null);
		if (posicao == null || posicao.zonaId().isBlank()) {
			return;
		}
		String zona = posicao.zonaId();
		String zonaNome = contexto.nomeZona(zona);
		String nomeCarta = nomeMissao(missao);
		boolean jaExistePirata = contexto.npcsAtivos().stream()
				.anyMatch(npc -> npc.categoria() == CategoriaNpc.PIRATA && zona.equals(npc.zonaId()));
		if (jaExistePirata) {
			contexto.marcarNpcMissaoColocada(jogadorId, missao.id(), zona, "");
			String detalhe = nomeCarta
					+ ": prioridade de caça pirata ativa; já há um NPC pirata na zona " + zonaNome;
			contexto.registrarMensagemPrivada(jogadorId, detalhe);
			contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
			return;
		}
		Npc npc = new Npc(NPC_ID, NPC_NOME, CategoriaNpc.PIRATA, Nacao.DESCONHECIDA, TipoNavio.ESCUNA,
				PERICIAS_NPC, zona, false);
		contexto.inserirNpcMissao(npc);
		contexto.marcarNpcMissaoColocada(jogadorId, missao.id(), zona, NPC_ID);
		String detalhe = nomeCarta + ": prioridade de caça pirata ativa e " + NPC_NOME
				+ " em " + zonaNome;
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
	}

	@Override
	public void aoEncerrarMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean concluida) {
		Optional<ContextoEfeitoMissao.NpcMissao> estado = contexto.removerNpcMissao(jogadorId);
		if (estado.isEmpty() || !estado.get().criado()) {
			return;
		}
		String zona = estado.get().zonaId();
		if (!contexto.removerNpc(estado.get().npcId())) {
			return;
		}
		String detalhe = nomeMissao(missao) + " encerrado: " + NPC_NOME
				+ (zona.isBlank() ? "" : " removido da zona " + contexto.nomeZona(zona))
				+ (concluida ? " (missão cumprida)" : " (missão encerrada)");
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
	}

	@Override
	public int prioridadeEncontroPirata(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		return PRIORIDADE_ENCONTRO_PIRATA;
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		Optional<ContextoEfeitoMissao.NpcMissao> estado = contexto.npcMissaoDe(jogadorId);
		String zona = estado.map(ContextoEfeitoMissao.NpcMissao::zonaId).orElse("");
		boolean criado = estado.map(ContextoEfeitoMissao.NpcMissao::criado).orElse(false);
		boolean presente = criado && contexto.npcPorId(estado.get().npcId()).isPresent();
		String zonaNome = zona.isBlank() ? "" : contexto.nomeZona(zona);
		String nomeCarta = nomeMissao(missao);
		String texto;
		if (estado.isEmpty() || !estado.get().colocado()) {
			texto = nomeCarta
					+ " ativo: prioridade de caça pirata; navio pirata será colocado na sua zona no início do próximo turno";
		} else if (criado) {
			texto = presente
					? nomeCarta + " ativo: prioridade de caça pirata e navio pirata em " + zonaNome
					: nomeCarta + " ativo: prioridade de caça pirata (o " + NPC_NOME + " foi derrotado)";
		} else {
			texto = nomeCarta + " ativo: prioridade de caça pirata; navio pirata já presente em " + zonaNome;
		}
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("prioridadeCacaPirata", BigDecimal.valueOf(PRIORIDADE_ENCONTRO_PIRATA))
				.put("npcMissaoNome", NPC_NOME)
				.put("npcMissaoPresente", presente);
		if (!zona.isBlank()) {
			builder.put("npcMissaoZona", zona).put("npcMissaoZonaNome", zonaNome);
		}
		if (criado) {
			builder.put("npcMissao", estado.get().npcId());
		}
	}

	@Override
	public void camposReivindicacaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		ObjetoJson.Builder detalhes = ObjetoJson.builder();
		detalhesPrivadosMissao(contexto, jogadorId, missao, detalhes);
		ObjetoJson objeto = detalhes.build();
		for (String chave : objeto.keys()) {
			builder.put(chave, objeto.get(chave));
		}
	}

	@Override
	public void camposConclusaoMissao(ObjetoJson.Builder builder, Missao missao) {
		builder.put("efeitoEncerradoTexto",
				nomeMissao(missao) + " encerrado: prioridade de caça pirata removida");
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return "Caçado";
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Caçado" : nome.trim();
	}
}
