package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;

/**
 * Capacidade opcional de cartas de GLÓRIA que movem o navio naval mais
 * próximo uma zona na direção escolhida (ex.: Diário do capitão).
 *
 * <p>A capacidade calcula o navio naval mais próximo do jogador no mapa,
 * expõe as zonas adjacentes como direções e aplica o movimento de exatamente
 * uma zona via {@link ContextoEfeitoGloria#moverNpc}. O orquestrador abre a
 * decisão tipada, valida a opção na borda, consome a carta ao confirmar e
 * registra o resultado. Estratégias são sem estado.</p>
 */
public interface EfeitoMovimentoNavalGloria {

	/** Opção para recusar a oferta e manter a carta na mão. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Nome padrão exibido quando a carta avaliada não traz nome. */
	String NOME_CARTA_PADRAO = "Diário do capitão";

	/**
	 * Alvo calculado para a oferta de movimento.
	 *
	 * @param npcId         identificador do navio naval mais próximo
	 * @param capitao       nome do capitão do navio naval (rótulo legível)
	 * @param origem        identificador da zona atual do navio
	 * @param origemNome    nome legível da zona atual
	 * @param destinos      identificadores das zonas adjacentes elegíveis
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
	 * Movimento efetivamente aplicado pelo efeito.
	 *
	 * @param npcId       identificador do navio naval movido
	 * @param capitao     nome do capitão do navio
	 * @param origem      identificador da zona de origem
	 * @param origemNome  nome legível da zona de origem
	 * @param destino     identificador da zona de destino
	 * @param destinoNome nome legível da zona de destino
	 * @param detalhe     texto legível do resultado para histórico e mensagens
	 */
	record Movimento(String npcId, String capitao, String origem, String origemNome, String destino,
			String destinoNome, String detalhe) {

		public Movimento {
			Objects.requireNonNull(npcId, "npc é obrigatório");
			capitao = Objects.requireNonNullElse(capitao, "");
			Objects.requireNonNull(origem, "origem é obrigatória");
			origemNome = Objects.requireNonNullElse(origemNome, "");
			Objects.requireNonNull(destino, "destino é obrigatório");
			destinoNome = Objects.requireNonNullElse(destinoNome, "");
			detalhe = Objects.requireNonNullElse(detalhe, "");
		}
	}

	/**
	 * Calcula o navio naval mais próximo do jogador e as direções (zonas
	 * adjacentes) disponíveis para movê-lo exatamente uma zona.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @return alvo calculado, ou vazio quando não há navio naval com zona
	 *         adjacente no tabuleiro
	 */
	Optional<Alvo> alvo(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria);

	/**
	 * Monta a descrição legível da oferta (navio naval mais próximo, zona atual,
	 * zonas adjacentes e recusa).
	 *
	 * @param gloria carta de glória avaliada
	 * @param alvo   alvo calculado
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(Gloria gloria, Alvo alvo) {
		String nome = nomeCarta(gloria);
		List<String> direcoes = new ArrayList<>();
		for (String destino : alvo.destinos()) {
			direcoes.add(alvo.nomesDestinos().getOrDefault(destino, destino));
		}
		StringBuilder texto = new StringBuilder(nome)
				.append(": o navio naval mais próximo é ")
				.append(alvo.capitao())
				.append(" (na zona ")
				.append(alvo.origemNome())
				.append("). Escolha a zona adjacente para mover 1 zona");
		if (!direcoes.isEmpty()) {
			texto.append(": ").append(String.join(", ", direcoes));
		}
		texto.append(". A carta será consumida ao confirmar; recuse para manter a carta.");
		return texto.toString();
	}

	/**
	 * Valida o navio naval e a direção escolhida e move o navio exatamente uma
	 * zona para a zona adjacente informada.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória em resolução
	 * @param npcId     identificador do navio naval alvo
	 * @param destino   identificador da zona adjacente de destino
	 * @return movimento aplicado com o detalhe legível
	 * @throws com.dsg.nexusmod.mermar.dominio.RegraJogoException com código
	 *         {@code ALVO_INVALIDO} se o navio naval não existir e
	 *         {@code MOVIMENTO_INVALIDO} se o destino não for uma zona adjacente
	 *         válida
	 */
	Movimento mover(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String npcId,
			String destino);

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
}
