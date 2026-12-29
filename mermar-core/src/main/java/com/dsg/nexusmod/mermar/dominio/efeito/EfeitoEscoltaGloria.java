package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;

/**
 * Capacidade opcional das cartas de GLÓRIA que usam um navio naval presente na
 * zona do jogador (ex.: Escolta): lutar no lugar do jogador contra outro
 * capitão ou evitar a batalha contra um NPC pirata.
 *
 * <p>A capacidade valida custo em ouros, ausência de recompensa e presença de
 * pelo menos um navio naval na mesma zona, devolve o motivo quando indisponível
 * e aplica o pagamento sem mover o NPC. O orquestrador abre a decisão tipada,
 * registra o aliado/evitação no combate e consome a carta ao confirmar.
 * Estratégias são sem estado.</p>
 */
public interface EfeitoEscoltaGloria {

	/** Custo em ouros para ativar a escolta. */
	int CUSTO = 5;

	/** Opção para recusar a oferta e manter a carta na mão. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Nome padrão exibido quando a carta avaliada não traz nome. */
	String NOME_CARTA_PADRAO = "Escolta";

	/** Separador dos componentes da opção ({@code carta@acao@npc}). */
	String SEPARADOR_OPCAO = "@";

	/** Sufixo da opção desabilitada quando a carta está indisponível. */
	String SUFIXO_INDISPONIVEL = "INDISPONIVEL";

	/** Resultado pretendido com o navio naval escolhido. */
	enum Acao {
		/** O navio naval luta no lugar do jogador contra outro capitão. */
		LUTAR,
		/** O navio naval evita a batalha contra um NPC pirata. */
		EVITAR
	}

	/**
	 * Instantâneo legível do navio naval presente na zona.
	 *
	 * @param npcId            identificador do NPC naval
	 * @param capitao          nome do capitão do NPC
	 * @param embarcacaoRotulo rótulo legível da embarcação
	 * @param zonaId           zona atual do NPC
	 * @param casco            casco atual do NPC
	 * @param canhoes          canhões atuais do NPC
	 * @param tripulacao       tripulação atual do NPC
	 * @param manobrabilidade  manobrabilidade da embarcação do NPC
	 */
	record Navio(String npcId, String capitao, String embarcacaoRotulo, String zonaId, int casco, int canhoes,
			int tripulacao, int manobrabilidade) {

		public Navio {
			Objects.requireNonNull(npcId, "npc é obrigatório");
			capitao = Objects.requireNonNullElse(capitao, "");
			embarcacaoRotulo = Objects.requireNonNullElse(embarcacaoRotulo, "");
			zonaId = Objects.requireNonNullElse(zonaId, "");
		}
	}

	/**
	 * Motivo de indisponibilidade da carta, com o código de erro de domínio
	 * associado.
	 *
	 * @param codigo código de {@code RegraJogoException}
	 * @param motivo texto legível do impedimento
	 */
	record Impedimento(String codigo, String motivo) {

		public Impedimento {
			Objects.requireNonNull(codigo, "código é obrigatório");
			motivo = Objects.requireNonNullElse(motivo, "");
		}
	}

	/**
	 * Ativação aplicada: navio escolhido e custo efetivamente pago.
	 *
	 * @param navio navio naval escolhido na zona do jogador
	 * @param custo ouros debitados
	 */
	record Aplicacao(Navio navio, int custo) {

		public Aplicacao {
			Objects.requireNonNull(navio, "navio é obrigatório");
		}
	}

	/**
	 * Avalia as pré-condições da carta e devolve o primeiro impedimento, se
	 * houver.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @return impedimento encontrado, ou vazio quando a carta pode ser usada
	 */
	Optional<Impedimento> impedimento(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria);

	/**
	 * Texto legível do impedimento atual, ou vazio quando a carta está
	 * disponível.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @return motivo da indisponibilidade, ou string vazia
	 */
	default String motivoIndisponivel(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria) {
		return impedimento(contexto, jogadorId, gloria).map(Impedimento::motivo).orElse("");
	}

	/**
	 * Lista os navios navais presentes na mesma zona do jogador que ainda podem
	 * ser usados como escolta (excluindo navios já em escolta ativa).
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @return navios disponíveis, em ordem determinística por identificador
	 */
	List<Navio> naviosPresentes(ContextoEfeitoGloria contexto, String jogadorId);

	/**
	 * Revalida as pré-condições, debita o custo e devolve o navio naval
	 * escolhido. Não move nem altera o NPC.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória em resolução
	 * @param npcId     identificador do navio naval escolhido
	 * @return ativação aplicada com o navio e o custo
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException sem debitar
	 *         ouro quando a carta está indisponível ou o navio não está na zona
	 */
	Aplicacao ativar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String npcId);

	/**
	 * Monta a descrição legível da oferta com a ação, o oponente, os navios
	 * elegíveis e o motivo de indisponibilidade (quando houver).
	 *
	 * @param gloria             carta de glória avaliada
	 * @param acao               ação pretendida
	 * @param jogadorId          jogador dono da carta
	 * @param oponente           identificador do oponente no combate
	 * @param navios             navios elegíveis
	 * @param motivoIndisponivel motivo de indisponibilidade (vazio se disponível)
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(Gloria gloria, Acao acao, String jogadorId, String oponente,
			List<Navio> navios, String motivoIndisponivel) {
		String nome = nomeCarta(gloria);
		if (motivoIndisponivel != null && !motivoIndisponivel.isBlank()) {
			return nome + " indisponível: " + motivoIndisponivel
					+ ". Recusar mantém a carta na mão e o combate segue normalmente.";
		}
		StringBuilder texto = new StringBuilder(nome).append(": escolha o navio naval presente na sua zona para ");
		if (acao == Acao.LUTAR) {
			texto.append("lutar no lugar de ").append(jogadorId).append(" contra ").append(oponente);
		} else {
			texto.append("evitar a batalha contra ").append(oponente);
		}
		texto.append(". Custo ").append(CUSTO).append(" ouros");
		List<String> detalhes = new ArrayList<>();
		for (Navio navio : navios == null ? List.<Navio>of() : navios) {
			detalhes.add(navio.capitao() + " (" + navio.embarcacaoRotulo() + ": casco " + navio.casco()
					+ ", canhões " + navio.canhoes() + ", tripulação " + navio.tripulacao()
					+ ", manobrabilidade " + navio.manobrabilidade() + ")");
		}
		if (!detalhes.isEmpty()) {
			texto.append("; navios: ").append(String.join("; ", detalhes));
		}
		texto.append(". A carta é consumida ao confirmar; recuse para manter a carta.");
		return texto.toString();
	}

	/**
	 * Nome legível da carta avaliada (ou o nome padrão do efeito).
	 *
	 * @param gloria carta de glória avaliada
	 * @return nome legível
	 */
	default String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	/**
	 * Monta a opção executável no formato {@code carta@acao@npc}.
	 *
	 * @param acao    ação pretendida
	 * @param cartaId identificador da carta
	 * @param npcId   identificador do navio naval escolhido
	 * @return opção serializável
	 */
	static String opcao(Acao acao, String cartaId, String npcId) {
		return String.valueOf(cartaId) + SEPARADOR_OPCAO + acao.name() + SEPARADOR_OPCAO + npcId;
	}

	/**
	 * Monta a opção desabilitada exibida quando a carta está indisponível.
	 *
	 * @param cartaId identificador da carta
	 * @return opção serializável
	 */
	static String opcaoIndisponivel(String cartaId) {
		return String.valueOf(cartaId) + SEPARADOR_OPCAO + SUFIXO_INDISPONIVEL;
	}
}
