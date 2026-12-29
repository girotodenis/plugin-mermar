package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;

/**
 * Capacidade opcional das cartas de GLÓRIA que permitem pagar ouro para evitar
 * a batalha contra um NPC hostil antes de o combate começar (ex.: Suborno no
 * mar).
 *
 * <p>Os fluxos de encontro com NPC (movimento, início de turno e Rastrear)
 * consultam o registro de GLÓRIA por esta interface antes de abrir o combate e
 * oferecem a decisão tipada ao dono da carta. A capacidade valida o custo,
 * devolve o motivo quando indisponível e aplica o pagamento sem mover nem
 * remover o NPC. A oferta, o consumo da carta e o cancelamento do combate
 * permanecem no orquestrador. Estratégias são sem estado.</p>
 */
public interface EfeitoSubornoNpc {

	/** Custo em ouros para evitar a batalha. */
	int CUSTO = 5;

	/** Nome padrão exibido quando a carta avaliada não traz nome. */
	String NOME_CARTA_PADRAO = "Suborno no mar";

	/** Separador entre o id da carta e o sufixo da opção. */
	String SEPARADOR_OPCAO = "@";

	/** Sufixo da opção desabilitada quando a carta está indisponível. */
	String SUFIXO_INDISPONIVEL = "INDISPONIVEL";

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
	 * Ativação aplicada: custo efetivamente pago.
	 *
	 * @param custo ouros debitados
	 */
	record Aplicacao(int custo) {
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
	 * Revalida as pré-condições e debita o custo do suborno. Não move nem
	 * remove o NPC.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória em resolução
	 * @return ativação aplicada com o custo debitado
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException sem debitar
	 *         ouro quando a carta está indisponível
	 */
	Aplicacao ativar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria);

	/**
	 * Monta a descrição legível da oferta com o custo, a consequência e o motivo
	 * de indisponibilidade (quando houver).
	 *
	 * @param gloria             carta de glória avaliada
	 * @param npcId              identificador do NPC hostil que iniciaria o combate
	 * @param motivoIndisponivel motivo de indisponibilidade (vazio se disponível)
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(Gloria gloria, String npcId, String motivoIndisponivel) {
		String nome = nomeCarta(gloria);
		if (motivoIndisponivel != null && !motivoIndisponivel.isBlank()) {
			return nome + " indisponível: " + motivoIndisponivel
					+ ". Recusar mantém a carta na mão e o combate contra o NPC " + npcId + " ocorre normalmente.";
		}
		return nome + ": pagar " + CUSTO + " ouros para evitar a batalha contra o NPC hostil " + npcId
				+ "? Confirmar debita " + CUSTO + " ouros, descarta a carta e cancela o combate sem recompensa"
				+ " nem glória extra; o NPC permanece na zona. Recusar mantém a carta e o combate ocorre"
				+ " normalmente.";
	}

	/**
	 * Detalhe legível registrado quando o suborno evita a batalha.
	 *
	 * @param gloria    carta de glória consumida
	 * @param jogadorId jogador que pagou o suborno
	 * @param npcId     identificador do NPC hostil evitado
	 * @return detalhe para evento público, resolução e mensagem privada
	 */
	default String detalheSuborno(Gloria gloria, String jogadorId, String npcId) {
		return nomeCarta(gloria) + ": " + jogadorId + " pagou " + CUSTO
				+ " ouros e evitou a batalha contra o NPC hostil " + npcId
				+ "; o NPC permanece na zona, a carta foi descartada e não há recompensa nem glória extra";
	}

	/** Nome legível da carta, com fallback para o nome padrão da carta. */
	default String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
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
