package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;

/**
 * Capacidade opcional de cartas de GLÓRIA que permitem evitar a batalha contra
 * o NPC encontrado e, opcionalmente, mover esse NPC para uma zona marítima
 * adjacente escolhida (ex.: Ele foi por ali).
 *
 * <p>Os fluxos de encontro com NPC (movimento, início de turno e Rastrear)
 * consultam o registro de GLÓRIA por esta interface antes de abrir o combate e
 * oferecem a decisão tipada ao dono da carta. A capacidade calcula o alvo real
 * do encontro, expõe as zonas adjacentes elegíveis e aplica a evitação (com ou
 * sem movimento) via {@link ContextoEfeitoGloria#moverNpc}. A oferta, o consumo
 * da carta e o registro de resolução permanecem no orquestrador. Estratégias
 * são sem estado.</p>
 */
public interface EfeitoEvitarEncontroNpc {

	/** Opção para recusar a oferta e manter a carta na mão. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Separador entre o id da carta e o sufixo da opção. */
	String SEPARADOR_OPCAO = "@";

	/** Sufixo da opção que evita a batalha mantendo o NPC na zona atual. */
	String OPCAO_EVITAR = "EVITAR";

	/** Prefixo do sufixo que indica a zona adjacente de destino do NPC. */
	String PREFIXO_MOVER = "MOVER@";

	/** Nome padrão exibido quando a carta avaliada não traz nome. */
	String NOME_CARTA_PADRAO = "Ele foi por ali";

	/**
	 * Alvo real do encontro com o NPC e as zonas adjacentes válidas para
	 * movê-lo.
	 *
	 * @param npcId         identificador do NPC encontrado
	 * @param capitao       nome do capitão do NPC (rótulo legível)
	 * @param origem        identificador da zona atual do NPC
	 * @param origemNome    nome legível da zona atual
	 * @param destinos      identificadores das zonas marítimas adjacentes
	 *                      elegíveis (vazio quando não há zona adjacente válida)
	 * @param nomesDestinos nomes legíveis das zonas de destino
	 */
	record Alvo(String npcId, String capitao, String origem, String origemNome, List<String> destinos,
			Map<String, String> nomesDestinos) {

		public Alvo {
			Objects.requireNonNull(npcId, "npc é obrigatório");
			capitao = Objects.requireNonNullElse(capitao, "");
			Objects.requireNonNull(origem, "origem é obrigatória");
			origemNome = Objects.requireNonNullElse(origemNome, "");
			destinos = List.copyOf(Objects.requireNonNullElse(destinos, List.of()));
			nomesDestinos = Map.copyOf(Objects.requireNonNullElse(nomesDestinos, Map.of()));
		}
	}

	/**
	 * Evitação efetivamente aplicada pelo efeito.
	 *
	 * @param npcId       identificador do NPC encontrado
	 * @param capitao     nome do capitão do NPC
	 * @param origem      identificador da zona de origem
	 * @param origemNome  nome legível da zona de origem
	 * @param destino     identificador da zona de destino (vazio sem movimento)
	 * @param destinoNome nome legível da zona de destino (vazio sem movimento)
	 * @param movido      {@code true} quando o NPC foi movido
	 * @param detalhe     texto legível do resultado para histórico e mensagens
	 */
	record Evitacao(String npcId, String capitao, String origem, String origemNome, String destino,
			String destinoNome, boolean movido, String detalhe) {

		public Evitacao {
			Objects.requireNonNull(npcId, "npc é obrigatório");
			capitao = Objects.requireNonNullElse(capitao, "");
			Objects.requireNonNull(origem, "origem é obrigatória");
			origemNome = Objects.requireNonNullElse(origemNome, "");
			destino = Objects.requireNonNullElse(destino, "");
			destinoNome = Objects.requireNonNullElse(destinoNome, "");
			detalhe = Objects.requireNonNullElse(detalhe, "");
		}
	}

	/**
	 * Calcula o NPC encontrado e as zonas adjacentes disponíveis para movê-lo.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param npcId     identificador do NPC do encontro
	 * @return alvo calculado (com {@code destinos} vazio quando não há zona
	 *         adjacente válida), ou vazio quando o NPC não existe mais
	 */
	Optional<Alvo> alvo(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String npcId);

	/**
	 * Valida o NPC e o destino opcional e evita a batalha, movendo o NPC apenas
	 * quando um destino adjacente válido é informado.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória em resolução
	 * @param npcId     identificador do NPC do encontro
	 * @param destino   identificador da zona marítima adjacente de destino, ou
	 *                  vazio/nulo para manter o NPC na zona atual
	 * @return evitação aplicada com o detalhe legível
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code ALVO_INVALIDO} se o NPC não existir e
	 *         {@code MOVIMENTO_INVALIDO} se o destino não for uma zona
	 *         adjacente válida
	 */
	Evitacao evitar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String npcId,
			String destino);

	/**
	 * Monta a descrição legível da oferta com o NPC encontrado, a zona atual,
	 * as zonas adjacentes e a recusa.
	 *
	 * @param gloria carta de glória avaliada
	 * @param alvo   alvo calculado
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(Gloria gloria, Alvo alvo) {
		String nome = nomeCarta(gloria);
		StringBuilder texto = new StringBuilder(nome)
				.append(": ao encontrar o NPC ")
				.append(alvo.capitao())
				.append(" (")
				.append(alvo.npcId())
				.append(") na zona ")
				.append(alvo.origemNome())
				.append("; a batalha será evitada se você confirmar.");
		if (alvo.destinos().isEmpty()) {
			texto.append(" Não há zona marítima adjacente válida para mover o NPC: confirme \"")
					.append(OPCAO_EVITAR)
					.append("\" para apenas evitar a batalha e manter o NPC na zona.");
		} else {
			List<String> destinos = new ArrayList<>();
			for (String destino : alvo.destinos()) {
				destinos.add(alvo.nomesDestinos().getOrDefault(destino, destino));
			}
			texto.append(" Escolha \"")
					.append(OPCAO_EVITAR)
					.append("\" para evitar a batalha mantendo o NPC na zona, ou escolha uma zona marítima")
					.append(" adjacente para movê-lo: ")
					.append(String.join(", ", destinos))
					.append(".");
		}
		texto.append(" Confirmar descarta a carta; recusar mantém a carta e o combate contra o NPC ocorre")
				.append(" normalmente.");
		return texto.toString();
	}

	/**
	 * Opção para confirmar a evitação mantendo o NPC na zona atual.
	 *
	 * @param cartaId identificador da carta
	 * @return opção serializável
	 */
	static String opcaoEvitar(String cartaId) {
		return String.valueOf(cartaId).trim() + SEPARADOR_OPCAO + OPCAO_EVITAR;
	}

	/**
	 * Opção para confirmar a evitação movendo o NPC para a zona adjacente
	 * informada.
	 *
	 * @param cartaId identificador da carta
	 * @param destino identificador da zona marítima adjacente
	 * @return opção serializável
	 */
	static String opcaoMover(String cartaId, String destino) {
		return String.valueOf(cartaId).trim() + SEPARADOR_OPCAO + PREFIXO_MOVER
				+ String.valueOf(destino).trim();
	}

	/** Nome legível da carta, com fallback para o nome padrão da carta. */
	default String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}
}
