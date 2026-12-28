package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.CategoriaNpc;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Npc;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoCombateNavioMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Reunir poder" ({@code REUNIR_PODER}): derrotar uma embarcação naval
 * (P04).
 *
 * <p>Estratégia sem estado. A conclusão genérica de {@code DERROTAR_EMBARCACAO}
 * ocorre ao derrotar pirata/embarcação; não há ouro de missão no catálogo, mas
 * a conclusão concede a glória/carta de glória padrão. Na reivindicação exige
 * ao menos uma recompensa de qualquer nação, sem teste de perícia.</p>
 *
 * <p>No início do combate naval do dono da missão, o primeiro NPC pirata ativo
 * na mesma zona do jogador ou em zona adjacente é oferecido como "Alerta
 * Pirata": o NPC é movido para a zona do jogador e luta com os atributos dele;
 * se for derrotado, o combate continua com o navio próprio do jogador na mesma
 * batalha. A oferta só existe enquanto a missão está ativa e houver NPC pirata
 * elegível na mesma zona ou adjacente.</p>
 */
public enum ReunirPoder implements EfeitoMissao, EfeitoCombateNavioMissao {
	INSTANCIA;

	/**
	 * Exige ao menos uma recompensa de qualquer nação para reivindicar a missão;
	 * o valor não é debitado e não há teste de perícia.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que reivindica
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missaoId id da missão
	 * @param missao missão reivindicada
	 * @throws RegraJogoException com {@code RECOMPENSA_INVALIDA} quando o jogador
	 *         não possui nenhuma recompensa de nação
	 */
	@Override
	public void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
		for (Nacao nacao : Nacao.values()) {
			if (nacao != Nacao.DESCONHECIDA && contexto.recompensaDe(jogadorId, nacao) > 0) {
				return;
			}
		}
		throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.RECOMPENSA_INVALIDA,
				nomeMissao(missao)
						+ " exige ao menos uma recompensa de qualquer nação para reivindicar a missão "
						+ missaoId);
	}

	/**
	 * Devolve o primeiro NPC pirata ativo (na ordem dos NPCs) que esteja na
	 * mesma zona do jogador ou em zona adjacente, excluindo o próprio oponente
	 * do combate.
	 *
	 * @param contexto  operações da missão no agregado
	 * @param jogadorId jogador dono da missão
	 * @param missao    missão ativa do jogador
	 * @param oponenteId adversário do combate (nunca é escolhido)
	 * @return navio alternativo disponível, ou vazio
	 */
	@Override
	public Optional<Navio> navioDisponivel(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String oponenteId) {
		String zona = contexto.posicaoDe(jogadorId).map(PosicaoNavio::zonaId).map(String::trim).orElse("");
		if (zona.isBlank()) {
			return Optional.empty();
		}
		for (Npc npc : contexto.npcsAtivos()) {
			if (npc.categoria() != CategoriaNpc.PIRATA || npc.id().equals(oponenteId)) {
				continue;
			}
			String zonaNpc = npc.zonaId() == null ? "" : npc.zonaId().trim();
			if (!zona.equals(zonaNpc) && !contexto.zonaAdjacente(zona, zonaNpc)) {
				continue;
			}
			return Optional.of(new Navio(npc.id(), npc.capitao(), npc.embarcacao().rotulo(), zonaNpc));
		}
		return Optional.empty();
	}

	@Override
	public String descricaoOferta(ContextoEfeitoMissao contexto, String jogadorId, Missao missao, Navio navio,
			String oponenteId) {
		return nomeMissao(missao) + ": no início do combate naval você pode lutar com o navio "
				+ NOME_ALERTA_PIRATA + " (" + navio.capitao() + " — " + navio.embarcacaoRotulo()
				+ ") em vez do seu navio contra o oponente. O " + NOME_ALERTA_PIRATA
				+ " é movido para a sua zona e luta com os atributos dele; se for derrotado, o combate continua com o seu navio.";
	}

	@Override
	public String ativar(ContextoEfeitoMissao contexto, String jogadorId, Missao missao, Navio navio) {
		String zona = contexto.posicaoDe(jogadorId).map(PosicaoNavio::zonaId).map(String::trim).orElse("");
		Npc npc = contexto.npcPorId(navio.npcId()).orElse(null);
		if (npc != null && !zona.isBlank() && !zona.equals(npc.zonaId())) {
			contexto.moverNpc(npc, zona);
		}
		String zonaNome = zona.isBlank() ? "" : contexto.nomeZona(zona);
		return nomeMissao(missao) + ": o navio " + NOME_ALERTA_PIRATA + " de " + navio.capitao() + " ("
				+ navio.embarcacaoRotulo() + ")"
				+ (zonaNome.isBlank() ? "" : " foi movido para " + zonaNome + " e")
				+ " luta no lugar do seu navio; se for derrotado, o combate continua com o seu navio";
	}

	@Override
	public String descricaoDerrota(ContextoEfeitoMissao contexto, String jogadorId, Missao missao, String npcId) {
		String capitao = contexto.npcPorId(npcId).map(Npc::capitao).orElse(npcId);
		return nomeMissao(missao) + ": o navio " + NOME_ALERTA_PIRATA + " de " + capitao
				+ " foi derrotado; o combate continua com o seu navio";
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", nomeMissao(missao)
						+ " ativo: requisito ao menos uma recompensa de qualquer nação; no início do combate naval você pode lutar com o navio "
						+ NOME_ALERTA_PIRATA
						+ " (o primeiro NPC pirata ativo na mesma zona ou em zona adjacente); se ele for derrotado, o combate continua com o seu navio");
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
				nomeMissao(missao) + " encerrado: uso do navio " + NOME_ALERTA_PIRATA + " encerrado");
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return "Reunir poder";
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Reunir poder" : nome.trim();
	}
}
