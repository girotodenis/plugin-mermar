package com.dsg.nexusmod.mermar.dominio;

import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Controle humano das decisões de um NPC em combate. O sistema valida as
 * escolhas legais e resolve; se o controlador desconectar, a decisão aguarda
 * sem bot ou reatribuição automática.
 */
public final class ControleNpc {

	public static final String ACAO_ATIRAR = "ATIRAR";
	public static final String ACAO_ABORDAR = "ABORDAR";
	public static final String ACAO_FUGIR = "FUGIR";

	private final String npcId;
	private final String oponenteId;
	private String controladorId;
	private boolean controladorDesconectado;

	/**
	 * Associa um controlador humano ao NPC em combate.
	 *
	 * @param npcId NPC controlado (obrigatório)
	 * @param oponenteId oponente do NPC (obrigatório; não pode ser o controlador)
	 * @param controladorId jogador humano que decide pelo NPC (obrigatório)
	 * @throws RegraJogoException quando o oponente tenta controlar o NPC
	 */
	public ControleNpc(String npcId, String oponenteId, String controladorId) {
		if (npcId == null || npcId.isBlank()) {
			throw new IllegalArgumentException("NPC do controle é obrigatório");
		}
		if (oponenteId == null || oponenteId.isBlank()) {
			throw new IllegalArgumentException("Oponente do NPC é obrigatório");
		}
		if (controladorId == null || controladorId.isBlank()) {
			throw new IllegalArgumentException("Controlador do NPC é obrigatório");
		}
		if (controladorId.equals(oponenteId)) {
			throw new RegraJogoException(RegraJogoException.CONTROLADOR_INVALIDO,
					"O oponente não pode controlar o NPC em combate");
		}
		this.npcId = npcId.trim();
		this.oponenteId = oponenteId.trim();
		this.controladorId = controladorId.trim();
	}

	public String npcId() {
		return npcId;
	}

	public String oponenteId() {
		return oponenteId;
	}

	public String controladorId() {
		return controladorId;
	}

	public boolean controladorDesconectado() {
		return controladorDesconectado;
	}

	/** Marca o controlador como desconectado; decisões ficam suspensas até a reconexão. */
	public void marcarDesconectado() {
		controladorDesconectado = true;
	}

	/** Registra a reconexão do controlador, liberando as decisões pendentes. */
	public void reconectar() {
		controladorDesconectado = false;
	}

	/**
	 * O NPC só pode escolher fuga se tiver menos canhões ou menos tripulação
	 * que o oponente.
	 */
	public static boolean podeFugir(int canhoesNpc, int tripulacaoNpc, int canhoesOponente, int tripulacaoOponente) {
		return canhoesNpc < canhoesOponente || tripulacaoNpc < tripulacaoOponente;
	}

	/** Versão do teste de fuga usando os atributos atuais do NPC. */
	public boolean podeFugir(Npc npc, int canhoesOponente, int tripulacaoOponente) {
		return podeFugir(npc.canhoesAtuais(), npc.tripulacaoAtual(), canhoesOponente, tripulacaoOponente);
	}

	/**
	 * Valida a escolha de combate do NPC; com o controlador desconectado a decisão
	 * fica aguardando reconexão.
	 *
	 * @param acao ação escolhida ({@code ATIRAR}, {@code ABORDAR} ou {@code FUGIR})
	 * @param canhoesNpc canhões atuais do NPC
	 * @param tripulacaoNpc tripulação atual do NPC
	 * @param canhoesOponente canhões atuais do oponente
	 * @param tripulacaoOponente tripulação atual do oponente
	 * @throws RegraJogoException com os códigos de controlador desconectado, decisão inválida ou fuga proibida
	 */
	public void validarEscolha(String acao, int canhoesNpc, int tripulacaoNpc, int canhoesOponente,
			int tripulacaoOponente) {
		if (controladorDesconectado) {
			throw new RegraJogoException(RegraJogoException.AGUARDANDO_CONTROLADOR,
					"Controlador do NPC desconectado: decisão aguarda reconexão");
		}
		if (acao == null || acao.isBlank()) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Ação do NPC é obrigatória");
		}
		String normalizada = acao.trim().toUpperCase(java.util.Locale.ROOT);
		if (!ACAO_ATIRAR.equals(normalizada) && !ACAO_ABORDAR.equals(normalizada) && !ACAO_FUGIR.equals(normalizada)) {
			throw new RegraJogoException(RegraJogoException.DECISAO_INVALIDA,
					"Ação de combate inválida para o NPC: " + acao);
		}
		if (ACAO_FUGIR.equals(normalizada)
				&& !podeFugir(canhoesNpc, tripulacaoNpc, canhoesOponente, tripulacaoOponente)) {
			throw new RegraJogoException(RegraJogoException.FUGA_NPC_PROIBIDA,
					"NPC só pode fugir com menos canhões ou menos tripulação que o oponente");
		}
	}

	/** Serializa o estado do controle do NPC (ids e flag de desconexão). */
	public ObjetoJson paraJson() {
		return ObjetoJson.builder()
				.put("npc", npcId)
				.put("oponente", oponenteId)
				.put("controlador", controladorId)
				.put("controladorDesconectado", controladorDesconectado)
				.build();
	}
}
