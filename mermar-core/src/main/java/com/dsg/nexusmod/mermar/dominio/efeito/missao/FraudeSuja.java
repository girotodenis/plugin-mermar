package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Fraude suja" ({@code FRAUDE_SUJA}): combate de tripulação em Port
 * Royal (P09).
 *
 * <p>Estratégia sem estado. Na reivindicação exige ao menos 12 ouros (valor
 * fixo da carta, não debitado) antes do teste de Influência. Na conclusão em
 * P09 o combate de tripulação avulso começa direto contra o adversário fixo
 * lido do catálogo ({@code adversario-tripulacao} e
 * {@code adversario-lideranca}). Vencer remove 1 nível de recompensa da
 * {@code INGLATERRA} e conclui a missão pagando 10 ouros do catálogo; empate
 * sem vencedor mantém a missão ativa sem recompensa/remoção/morte; derrota
 * mata o capitão.</p>
 */
public enum FraudeSuja implements EfeitoMissao {
	INSTANCIA;

	/** Ouro exigido (apenas verificado/exibido) para reivindicar a missão. */
	public static final int OUROS_EXIGIDOS = 12;

	/** Tripulação padrão do adversário quando o catálogo não a informa. */
	public static final int TRIPULACAO_ADVERSARIO_PADRAO = 1;

	/** Liderança padrão do adversário quando o catálogo não a informa. */
	public static final int LIDERANCA_ADVERSARIO_PADRAO = 2;

	/** Identificador exibível do adversário fixo do combate de tripulação. */
	public static final String ADVERSARIO_ID = "Adversário";

	/** Nome exibível do adversário fixo do combate de tripulação. */
	public static final String ADVERSARIO_NOME = "Adversário";

	/**
	 * Exige ao menos 12 ouros para reivindicar a missão; o valor não é
	 * debitado.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que reivindica
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missaoId id da missão
	 * @param missao missão reivindicada
	 * @throws RegraJogoException com {@code OURO_INSUFICIENTE} quando o jogador
	 *         tem menos de 12 ouros
	 */
	@Override
	public void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
		if (contexto.ouroDe(jogadorId) < OUROS_EXIGIDOS) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					nomeMissao(missao) + " exige ao menos " + OUROS_EXIGIDOS
							+ " ouros para reivindicar a missão " + missaoId);
		}
	}

	@Override
	public Optional<AdversarioCombateTripulacao> adversarioCombateTripulacao(ContextoEfeitoMissao contexto,
			String jogadorId, Missao missao, String portoId) {
		return Optional.of(new AdversarioCombateTripulacao(ADVERSARIO_ID, ADVERSARIO_NOME,
				tripulacaoAdversario(missao), liderancaAdversario(missao)));
	}

	/**
	 * Ao vencer o combate de tripulação, remove 1 nível de recompensa da
	 * {@code INGLATERRA} do jogador e registra o desfecho com o nome da carta.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId vencedor do combate
	 * @param missao missão do jogador
	 */
	@Override
	public void aoVencerCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		contexto.removerRecompensa(jogadorId, Nacao.INGLATERRA, 1);
		String detalhe = nomeMissao(missao) + ": vitória no combate de tripulação contra "
				+ adversarioTexto(missao) + "; 1 recompensa inglesa removida";
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
	}

	@Override
	public boolean aoEmpatarCombateTripulacao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao) {
		String detalhe = nomeMissao(missao) + ": combate de tripulação contra " + adversarioTexto(missao)
				+ " empatou sem vencedor; a missão permanece ativa para nova tentativa";
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
		contexto.registrarEventoPublico(jogadorId, "MISSAO", detalhe);
		return false;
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
		String texto = nomeMissao(missao) + " ativo: exige ao menos " + OUROS_EXIGIDOS
				+ " ouros na reivindicação (não debitados); a conclusão em porto inicia combate de "
				+ "tripulação direto contra " + adversarioTexto(missao)
				+ "; vitória paga " + ouro + " ouros e remove 1 recompensa inglesa; "
				+ "empate mantém a missão ativa; derrota mata o capitão";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", texto)
				.put("adversarioNome", ADVERSARIO_NOME)
				.put("adversarioTripulacao", BigDecimal.valueOf(tripulacaoAdversario(missao)))
				.put("adversarioLideranca", BigDecimal.valueOf(liderancaAdversario(missao)))
				.put("requisitoOuros", BigDecimal.valueOf(OUROS_EXIGIDOS));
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
				nomeMissao(missao) + " encerrado: +" + ouro
						+ " ouros recebidos e 1 recompensa inglesa removida");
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

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return "Fraude suja";
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? "Fraude suja" : nome.trim();
	}
}
