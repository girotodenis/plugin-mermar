package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Porto;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Colonos em perigo" ({@code COLONOS_EM_PERIGO}): combate de
 * tripulação em Santo Domingo (P07).
 *
 * <p>Estratégia sem estado. A reivindicação em P07 exige Influência e, no
 * sucesso, inicia direto o combate de tripulação contra o adversário fixo lido
 * do catálogo ({@code adversario-tripulacao}=2 e {@code adversario-lideranca}=1).
 * Sobreviver (vitória ou empate sem vencedor) conclui a missão pagando 10
 * ouros e mantém o jogador em Santo Domingo, com as demais atividades de porto
 * disponíveis no mesmo turno (a atividade {@code MISSAO} fica usada). A derrota
 * segue o fluxo de morte do capitão.</p>
 */
public enum ColonosEmPerigo implements EfeitoMissao {
	INSTANCIA;

	/** Tripulação padrão do adversário quando o catálogo não a informa. */
	public static final int TRIPULACAO_ADVERSARIO_PADRAO = 2;

	/** Liderança padrão do adversário quando o catálogo não a informa. */
	public static final int LIDERANCA_ADVERSARIO_PADRAO = 1;

	/** Identificador exibível do adversário fixo do combate de tripulação. */
	public static final String ADVERSARIO_ID = "Grupo";

	/** Nome exibível do adversário fixo do combate de tripulação. */
	public static final String ADVERSARIO_NOME = "Grupo";

	private static final String PORTO_NOME_PADRAO = "Santo Domingo";

	@Override
	public Optional<AdversarioCombateTripulacao> adversarioCombateTripulacaoNaReivindicacao(
			ContextoEfeitoMissao contexto, String jogadorId, Missao missao, String portoId) {
		return Optional.of(new AdversarioCombateTripulacao(ADVERSARIO_ID, ADVERSARIO_NOME,
				tripulacaoAdversario(missao), liderancaAdversario(missao)));
	}

	@Override
	public void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		int ouro = missao == null ? 0 : missao.detalhes().recompensaOuro();
		String detalhe = nomeMissao(missao) + ": vitória no combate de tripulação contra "
				+ adversarioTexto(missao) + "; sobreviveu e a missão foi concluída com +" + ouro
				+ " ouros; permanece em " + nomePorto(contexto, missao)
				+ " com as demais atividades de porto disponíveis neste turno";
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
	}

	@Override
	public boolean aoEmpatarCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		int ouro = missao == null ? 0 : missao.detalhes().recompensaOuro();
		String detalhe = nomeMissao(missao) + ": combate de tripulação contra " + adversarioTexto(missao)
				+ " empatou sem vencedor; sobreviveu e a missão foi concluída com +" + ouro
				+ " ouros; permanece em " + nomePorto(contexto, missao)
				+ " com as demais atividades de porto disponíveis neste turno";
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		return true;
	}

	@Override
	public void aoPerderCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		String detalhe = nomeMissao(missao) + ": derrota no combate de tripulação contra "
				+ adversarioTexto(missao) + "; o capitão morreu";
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		int ouro = missao == null ? 0 : missao.detalhes().recompensaOuro();
		String portoNome = nomePorto(contexto, missao);
		String texto = nomeMissao(missao) + " ativo: na reivindicação em " + portoNome
				+ " (teste de Influência, sem recompensa espanhola) o combate de tripulação começa "
				+ "direto contra " + adversarioTexto(missao) + "; sobreviver (vitória ou empate sem "
				+ "vencedor) conclui a missão com +" + ouro + " ouros e mantém você em " + portoNome
				+ " com as demais atividades de porto disponíveis no mesmo turno; derrota mata o capitão";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("adversarioNome", ADVERSARIO_NOME)
				.put("adversarioTripulacao", BigDecimal.valueOf(tripulacaoAdversario(missao)))
				.put("adversarioLideranca", BigDecimal.valueOf(liderancaAdversario(missao)))
				.put("permaneceNoPorto", true)
				.put("atividadesPortoLiberadas", true);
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
		int ouro = missao == null ? 0 : missao.detalhes().recompensaOuro();
		builder.put("efeitoEncerradoTexto",
				nomeMissao(missao) + " encerrado: +" + ouro + " ouros recebidos; você permanece em "
						+ PORTO_NOME_PADRAO
						+ " e as demais atividades de porto seguem disponíveis neste turno");
	}

	private static int tripulacaoAdversario(Missao missao) {
		return missao == null ? TRIPULACAO_ADVERSARIO_PADRAO
				: missao.parametroInteiro("adversario-tripulacao", TRIPULACAO_ADVERSARIO_PADRAO);
	}

	private static int liderancaAdversario(Missao missao) {
		return missao == null ? LIDERANCA_ADVERSARIO_PADRAO
				: missao.parametroInteiro("adversario-lideranca", LIDERANCA_ADVERSARIO_PADRAO);
	}

	private static String adversarioTexto(Missao missao) {
		return ADVERSARIO_NOME + " (tripulação " + tripulacaoAdversario(missao) + ", Liderança "
				+ liderancaAdversario(missao) + ")";
	}

	private static String nomePorto(ContextoEfeitoMissao contexto, Missao missao) {
		String portoId = missao == null || missao.detalhes() == null ? "" : missao.detalhes().local();
		if (contexto != null && !portoId.isBlank()) {
			String nome = contexto.porto(portoId).map(Porto::nome).orElse("");
			if (!nome.isBlank()) {
				return nome.trim();
			}
		}
		return PORTO_NOME_PADRAO;
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return "Colonos em perigo";
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Colonos em perigo" : nome.trim();
	}
}
