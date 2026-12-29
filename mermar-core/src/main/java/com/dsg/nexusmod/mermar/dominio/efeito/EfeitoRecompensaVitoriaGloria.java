package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Nacao;

/**
 * Capacidade opcional de cartas de GLÓRIA que reagem à vitória de outro
 * jogador sobre um navio naval NPC ou em ataque mercante, atribuindo ao
 * vencedor uma recompensa adicional da nação da embarcação derrotada (ex.:
 * Vítima de influência, CARTA-GLORIA-39).
 *
 * <p>O agregado dispara a oferta após o vencedor receber o efeito normal do
 * gatilho; o orquestrador consulta esta capacidade para os donos de carta
 * elegíveis (diferentes do vencedor) e abre a decisão tipada. O alvo é sempre o
 * jogador vencedor e a nação é sempre a da embarcação derrotada, respeitando o
 * limite da trilha de recompensa. Estratégias são sem estado.</p>
 */
public interface EfeitoRecompensaVitoriaGloria {

	/** Opção para recusar a oferta e manter a carta na mão. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Opção para confirmar a atribuição ao vencedor e consumir a carta. */
	String OPCAO_ATRIBUIR = "ATRIBUIR";

	/** Nome padrão exibido quando a carta avaliada não traz nome. */
	String NOME_CARTA_PADRAO = "Vítima de influência";

	/** Motivo registrado na trilha de recompensas. */
	String MOTIVO_RECOMPENSA = "GLORIA_VITIMA_DE_INFLUENCIA";

	/** Origem do gatilho que concedeu a vitória a outro jogador. */
	enum Origem {
		/** Outro jogador derrotou um navio naval NPC. */
		NAVIO_NAVAL_NPC("navio naval NPC"),
		/** Outro jogador concluiu um ataque mercante com sucesso. */
		ATAQUE_MERCANTE("ataque mercante");

		private final String rotulo;

		Origem(String rotulo) {
			this.rotulo = rotulo;
		}

		/** Rótulo legível da origem para descrições e mensagens. */
		public String rotulo() {
			return rotulo;
		}
	}

	/**
	 * Alvo calculado do gatilho: o jogador vencedor e a nação da embarcação
	 * derrotada.
	 *
	 * @param vencedorId jogador que venceu (recebe a recompensa)
	 * @param nacao      nação da embarcação derrotada
	 * @param origem     origem do gatilho
	 */
	record Alvo(String vencedorId, Nacao nacao, Origem origem) {

		public Alvo {
			Objects.requireNonNull(vencedorId, "vencedor é obrigatório");
			Objects.requireNonNull(nacao, "nação é obrigatória");
			Objects.requireNonNull(origem, "origem é obrigatória");
		}
	}

	/**
	 * Resultado da atribuição da recompensa ao vencedor.
	 *
	 * @param vencedorId jogador que recebeu a recompensa
	 * @param nacao      nação da recompensa
	 * @param nivel      novo nível na trilha de recompensas
	 * @param detalhe    texto legível para histórico e mensagens
	 */
	record Aplicacao(String vencedorId, Nacao nacao, int nivel, String detalhe) {

		public Aplicacao {
			Objects.requireNonNull(vencedorId, "vencedor é obrigatório");
			Objects.requireNonNull(nacao, "nação é obrigatória");
			detalhe = Objects.requireNonNullElse(detalhe, "");
		}
	}

	/**
	 * Nome legível da carta avaliada, com fallback para o nome padrão.
	 *
	 * @param gloria carta de glória avaliada
	 * @return nome legível
	 */
	default String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	/**
	 * Avalia se o gatilho produz uma oferta válida para o dono da carta.
	 *
	 * <p>Não há oferta quando o dono é o próprio vencedor, a nação é
	 * desconhecida, o vencedor não é um jogador da partida ou a trilha daquela
	 * nação já está no máximo.</p>
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param donoId    jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param vencedorId jogador vencedor do gatilho
	 * @param nacao      nação da embarcação derrotada
	 * @param origem     origem do gatilho
	 * @return alvo calculado, ou vazio quando a oferta não se aplica
	 */
	Optional<Alvo> alvo(ContextoEfeitoGloria contexto, String donoId, Gloria gloria, String vencedorId,
			Nacao nacao, Origem origem);

	/**
	 * Atribui ao vencedor +1 nível de recompensa da nação da embarcação
	 * derrotada, registrando o motivo próprio da carta.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param donoId    jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param alvo      alvo validado do gatilho
	 * @return aplicação com o novo nível e o detalhe legível
	 */
	Aplicacao atribuir(ContextoEfeitoGloria contexto, String donoId, Gloria gloria, Alvo alvo);

	/**
	 * Monta a descrição legível da oferta com vencedor, origem, nação e
	 * resultado do nível de recompensa.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param donoId    jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param alvo      alvo calculado
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(ContextoEfeitoGloria contexto, String donoId, Gloria gloria, Alvo alvo) {
		String nome = nomeCarta(gloria);
		int atual = contexto.recompensaDe(alvo.vencedorId(), alvo.nacao());
		int novo = Math.min(contexto.limiteRecompensaPorNacao(), atual + 1);
		return nome + ": " + alvo.vencedorId() + " venceu um " + alvo.origem().rotulo()
				+ "; atribuir +1 nível de recompensa da nação " + alvo.nacao().name() + " a "
				+ alvo.vencedorId() + " (nível " + atual + " → " + novo + ")?"
				+ " Confirme a atribuição para consumir a carta; recuse para manter a carta.";
	}
}
