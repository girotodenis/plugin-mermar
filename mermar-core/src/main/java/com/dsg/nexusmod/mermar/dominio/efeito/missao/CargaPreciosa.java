package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Carga;
import com.dsg.nexusmod.mermar.dominio.Missao;
import com.dsg.nexusmod.mermar.dominio.RegraJogoException;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Missão "Carga preciosa" ({@code CARGA_PRECIOSA}): transporte de joias de
 * Havana (P01) a Bridgetown (P14) ou devolução em porto francês.
 *
 * <p>Estratégia sem estado. Na reivindicação o seguro ({@code seguro-ouro},
 * padrão 0) é verificado por {@link #validarReivindicacao} e debitado por
 * {@link #pagarSeguroReivindicacao} antes do teste de Influência (D-65); em
 * falha no teste o seguro não é reembolsado. Com a reivindicação aceita, as
 * joias são adicionadas ao porão como carga especial
 * ({@link #CARGA_JOIAS_ID}, mercadoria {@link #CARGA_JOIAS_MERCADORIA})
 * ocupando 1 espaço da capacidade; se as joias forem perdidas como carga
 * comum (descarte/dano), {@link #aoPerderCarga} fracassa a missão. A conclusão
 * é aceita somente no {@code localConclusao} da missão ou em porto francês,
 * exige as joias a bordo e as remove. Opção A (local de conclusão) paga
 * {@code recompensa-opcao-a}; opção B (porto francês) paga
 * {@code recompensa-opcao-b} e concede recompensa à nação indicada em
 * {@code recompensa-opcao-b-nacao}.</p>
 */
public enum CargaPreciosa implements EfeitoMissao {
	INSTANCIA;

	/** Identificador da carga especial de joias da missão no porão do jogador. */
	public static final String CARGA_JOIAS_ID = "CARGA_PRECIOSA_JOIAS";

	/** Nome exibível da mercadoria especial de joias. */
	public static final String CARGA_JOIAS_MERCADORIA = "Joias";

	/** Nome exibível da carga especial de joias. */
	public static final String CARGA_ESPECIAL_NOME = "Joias da missão";

	private static final String NOME_PADRAO = "Carga preciosa";

	/**
	 * Exige o pagamento do seguro antes de reivindicar: o ouro do jogador deve
	 * ser ao menos {@code seguro-ouro} (padrão 0). Não altera o estado.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que reivindica
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missaoId id da missão
	 * @param missao missão com o parâmetro {@code seguro-ouro}
	 * @throws RegraJogoException com {@code OURO_INSUFICIENTE} quando o saldo
	 *         não cobre o seguro
	 */
	@Override
	public void validarReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao) {
		int seguro = seguro(missao);
		if (contexto.ouroDe(jogadorId) < seguro) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.OURO_INSUFICIENTE,
					nomeMissao(missao) + ": exige pagar seguro de " + seguro
							+ " ouros antes da reivindicação");
		}
	}

	/**
	 * Debita o seguro de reivindicação ({@code seguro-ouro}, padrão 0) do ouro
	 * do jogador, sem permitir saldo negativo. O seguro é cobrado antes do
	 * teste de Influência e não é reembolsado em caso de falha (D-65).
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que reivindica
	 * @param missao missão com o parâmetro {@code seguro-ouro}
	 * @return valor do seguro considerado (0 quando não há cobrança)
	 */
	@Override
	public int pagarSeguroReivindicacao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		int seguro = seguro(missao);
		if (seguro > 0) {
			contexto.definirOuro(jogadorId, Math.max(0, contexto.ouroDe(jogadorId) - seguro));
		}
		return seguro;
	}

	/**
	 * Coloca as joias da missão no porão do jogador (1 espaço da capacidade) e
	 * registra a mensagem privada com o nome da carta.
	 */
	@Override
	public void aoReivindicar(ContextoEfeitoMissao contexto, String jogadorId, Missao missao) {
		List<Carga> cargas = new ArrayList<>(contexto.cargaDe(jogadorId));
		boolean jaPossui = cargas.stream().anyMatch(carga -> CARGA_JOIAS_ID.equals(carga.id()));
		if (!jaPossui) {
			cargas.add(new Carga(CARGA_JOIAS_ID, CARGA_JOIAS_MERCADORIA));
			contexto.definirCarga(jogadorId, cargas);
		}
		contexto.registrarMensagemPrivada(jogadorId, nomeMissao(missao) + ": joias da missão a bordo; "
				+ CARGA_ESPECIAL_NOME + " ocupa 1 espaço da capacidade do porão");
	}

	/**
	 * Remove as joias da missão do porão ao encerrar a missão (conclusão, falha
	 * ou descarte), liberando a capacidade.
	 */
	@Override
	public void aoEncerrarMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean concluida) {
		List<Carga> cargas = new ArrayList<>(contexto.cargaDe(jogadorId));
		boolean removida = cargas.removeIf(carga -> CARGA_JOIAS_ID.equals(carga.id()));
		if (removida) {
			contexto.definirCarga(jogadorId, cargas);
		}
		String detalhe = nomeMissao(missao) + (concluida
				? ": joias entregues; o porão foi liberado"
				: ": as joias saíram do porão; a capacidade foi liberada");
		contexto.registrarMensagemPrivada(jogadorId, detalhe);
	}

	/**
	 * Valida a conclusão no porto de conclusão da missão ou em qualquer porto
	 * francês.
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que conclui
	 * @param sequencia sequência do comando para registrar rejeição
	 * @param missaoId id da missão
	 * @param missao missão com o local de conclusão
	 * @param portoId porto onde a conclusão é tentada
	 * @return {@code true} quando o porto é válido
	 * @throws RegraJogoException com {@code MISSAO_PORTO_INVALIDO} quando o
	 *         porto não é o local de conclusão nem um porto francês
	 */
	@Override
	public boolean validarPortoConclusaoProprio(ContextoEfeitoMissao contexto, String jogadorId,
			long sequencia, String missaoId, Missao missao, String portoId) {
		Optional<String> localConclusao = missao.localConclusao();
		boolean opcaoA = localConclusao.isPresent() && portoId.equals(localConclusao.get());
		boolean portoFrances = contexto.portoEhFrances(portoId);
		if (!opcaoA && !portoFrances) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_PORTO_INVALIDO,
					nomeMissao(missao) + ": deve ser concluída em "
							+ localConclusao.orElse("porto francês") + " ou em porto francês");
		}
		return true;
	}

	/**
	 * Exige as joias da missão no porão: sem elas a missão não pode ser
	 * concluída.
	 */
	@Override
	public void validarConclusaoPorto(ContextoEfeitoMissao contexto, String jogadorId, long sequencia,
			String missaoId, Missao missao, String portoId) {
		if (!possuiJoias(contexto, jogadorId)) {
			throw contexto.rejeitar(jogadorId, sequencia, RegraJogoException.MISSAO_INVALIDA,
					nomeMissao(missao) + ": as joias da missão não estão a bordo; não é possível concluir");
		}
	}

	/**
	 * Define a recompensa pela opção de conclusão: opção A no porto de
	 * conclusão (sem recompensa de nação) ou opção B em porto francês (com
	 * recompensa da nação indicada em {@code recompensa-opcao-b-nacao}).
	 *
	 * @param contexto operações da missão no agregado
	 * @param jogadorId jogador que conclui
	 * @param missao missão com os parâmetros das opções
	 * @param portoId porto de conclusão já validado
	 * @param ouroBase ouro padrão de conclusão
	 * @return recompensa de ouro e nação (nação nula na opção A); valores
	 *         ausentes no catálogo caem para {@code ouroBase}
	 */
	@Override
	public RecompensaConclusao recompensaConclusao(ContextoEfeitoMissao contexto, String jogadorId,
			Missao missao, String portoId, int ouroBase) {
		Optional<String> localConclusao = missao.localConclusao();
		boolean opcaoA = localConclusao.isPresent() && portoId.equals(localConclusao.get());
		if (opcaoA) {
			return new RecompensaConclusao(opcaoA(missao, ouroBase), null);
		}
		return new RecompensaConclusao(opcaoB(missao, ouroBase),
				contexto.nacaoDe(missao.metadado("recompensa-opcao-b-nacao")));
	}

	/**
	 * Se as joias da missão forem perdidas como carga comum, a missão fracassa.
	 */
	@Override
	public void aoPerderCarga(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String cargaId) {
		if (!CARGA_JOIAS_ID.equals(cargaId) || missao == null || !missao.reivindicadaPor(jogadorId)) {
			return;
		}
		contexto.falharMissao(missao, jogadorId, "as joias foram perdidas como carga");
	}

	/**
	 * As joias da missão não podem ser vendidas enquanto a missão estiver ativa.
	 */
	@Override
	public String motivoCargaNaoVendavel(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			String cargaId) {
		if (!CARGA_JOIAS_ID.equals(cargaId)) {
			return "";
		}
		return nomeMissao(missao) + ": as joias da missão não podem ser vendidas; "
				+ "conclua ou devolva a missão";
	}

	@Override
	public boolean possuiDetalhesPrivadosMissao() {
		return true;
	}

	@Override
	public void detalhesPrivadosMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			ObjetoJson.Builder builder) {
		int seguro = seguro(missao);
		int opcaoA = opcaoA(missao, 0);
		int opcaoB = opcaoB(missao, 0);
		String nacaoB = nacaoOpcaoB(missao);
		String nome = nomeMissao(missao);
		String cargaTexto = CARGA_ESPECIAL_NOME + " (" + nome
				+ "): ocupa 1 espaço da capacidade do porão; não podem ser vendidas e "
				+ "perdem-se como carga comum";
		String efeito = nome + " ativa: as joias da missão ocupam 1 espaço do porão e perdem-se como "
				+ "carga comum (se perdidas, a missão fracassa). Seguro de " + seguro
				+ " ouros pago na reivindicação (não reembolsado se o teste de Influência falhar). "
				+ "Conclua em Bridgetown (P14) para receber " + opcaoA
				+ " ouros, ou devolva as joias em porto francês para receber " + opcaoB
				+ " ouros + recompensa " + nacaoB + ".";
		String opcoes = "Opção A — Bridgetown (P14): " + opcaoA + " ouros; Opção B — porto francês: "
				+ opcaoB + " ouros + recompensa " + nacaoB;
		String calculo = "Opção A: " + opcaoA + " ouros (líquido de " + (opcaoA - seguro)
				+ " após o seguro de " + seguro + " ouros); Opção B: " + opcaoB
				+ " ouros + recompensa " + nacaoB + " (líquido de " + (opcaoB - seguro) + ")";
		builder.put("efeitoAtivo", true)
				.put("efeitoAtivoTexto", efeito)
				.put("cargaEspecialId", CARGA_JOIAS_ID)
				.put("cargaEspecialNome", CARGA_ESPECIAL_NOME)
				.put("cargaEspecialTexto", cargaTexto)
				.put("opcoesConclusao", opcoes)
				.put("calculoRecompensa", calculo)
				.put("seguroOuro", BigDecimal.valueOf(seguro));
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
				nomeMissao(missao) + " encerrada: joias entregues ou devolvidas; o porão foi liberado")
				.put("destinoJoias",
						"Joias da missão entregues/devolvidas e removidas do porão; a capacidade foi liberada.");
	}

	@Override
	public void camposConclusaoMissao(ContextoEfeitoMissao contexto, String jogadorId, Missao missao,
			boolean sucesso, ObjetoJson.Builder builder) {
		camposConclusaoMissao(builder, missao);
	}

	private static boolean possuiJoias(ContextoEfeitoMissao contexto, String jogadorId) {
		return contexto.cargaDe(jogadorId).stream()
				.anyMatch(carga -> CARGA_JOIAS_ID.equals(carga.id()));
	}

	private static int seguro(Missao missao) {
		return missao == null ? 0 : missao.parametroInteiro("seguro-ouro", 0);
	}

	private static int opcaoA(Missao missao, int ouroBase) {
		return missao == null ? ouroBase : missao.parametroInteiro("recompensa-opcao-a", ouroBase);
	}

	private static int opcaoB(Missao missao, int ouroBase) {
		return missao == null ? ouroBase : missao.parametroInteiro("recompensa-opcao-b", ouroBase);
	}

	private static String nacaoOpcaoB(Missao missao) {
		String nacao = missao == null ? "" : missao.metadado("recompensa-opcao-b-nacao");
		return nacao.isBlank() ? "?" : nacao;
	}

	private static String nomeMissao(Missao missao) {
		if (missao == null || missao.detalhes() == null) {
			return NOME_PADRAO;
		}
		String nome = missao.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_PADRAO : nome.trim();
	}
}
