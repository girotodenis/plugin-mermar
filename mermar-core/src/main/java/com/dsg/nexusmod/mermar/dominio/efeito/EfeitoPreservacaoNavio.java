package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;

/**
 * Capacidade opcional de cartas de GLÓRIA oferecidas após perder um combate de
 * tripulação sem que o adversário reivindique o navio (ex.: Navio com uma
 * história, CARTA-GLORIA-37/40).
 *
 * <p>O agregado consulta esta capacidade no fluxo de morte/sucessão, preserva o
 * instantâneo do navio perdido (tipo, danos fora da tripulação e zona do
 * combate) e abre a decisão tipada ao dono da carta. Confirmar o uso agenda o
 * navio preservado para o novo capitão, que inicia na mesma zona com a
 * tripulação recuperada; a carta é descartada. Estratégias são sem estado.</p>
 */
public interface EfeitoPreservacaoNavio {

	/** Opção para recusar a oferta e seguir o fluxo normal de sucessão/morte. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Opção para confirmar o uso, preservar o navio e descartar a carta. */
	String OPCAO_USAR = "USAR";

	/** Nome padrão exibido quando a carta avaliada não traz nome. */
	String NOME_CARTA_PADRAO = "Navio com uma história";

	/**
	 * Instantâneo do navio perdido elegível à preservação.
	 *
	 * @param tipo    tipo da embarcação perdida
	 * @param danos   danos por local de impacto, exceto tripulação
	 * @param posicao posição (zona do combate) em que o novo capitão inicia
	 */
	record Alvo(TipoNavio tipo, Map<LocalImpacto, Integer> danos, PosicaoNavio posicao) {

		public Alvo {
			Objects.requireNonNull(tipo, "tipo do navio é obrigatório");
			EnumMap<LocalImpacto, Integer> copia = new EnumMap<>(LocalImpacto.class);
			if (danos != null) {
				for (Map.Entry<LocalImpacto, Integer> entrada : danos.entrySet()) {
					if (entrada.getKey() != null && entrada.getKey() != LocalImpacto.TRIPULACAO
							&& entrada.getValue() != null && entrada.getValue() > 0) {
						copia.put(entrada.getKey(), entrada.getValue());
					}
				}
			}
			danos = Collections.unmodifiableMap(copia);
			Objects.requireNonNull(posicao, "posição do navio é obrigatória");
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
	 * Avalia se o navio atual do jogador pode ser preservado na derrota em
	 * combate de tripulação. Sem navio, sem posição conhecida ou com casco
	 * destruído não há preservação.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador derrotado
	 * @param gloria    carta de glória avaliada
	 * @param posicao   posição do combate (zona do combate)
	 * @return instantâneo do navio, ou vazio quando o gatilho não se aplica
	 */
	Optional<Alvo> alvo(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, PosicaoNavio posicao);

	/**
	 * Opções oferecidas na decisão de preservação.
	 *
	 * @return lista ordenada de opções
	 */
	default List<String> opcoes() {
		return List.of(OPCAO_NAO_USAR, OPCAO_USAR);
	}

	/**
	 * Monta a descrição legível da oferta com o navio preservado, os danos e a
	 * zona do combate.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador derrotado
	 * @param gloria    carta de glória avaliada
	 * @param alvo      navio elegível calculado
	 * @return descrição para a decisão pendente
	 */
	String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, Alvo alvo);

	/**
	 * Gera o detalhe legível do uso confirmado da carta.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador derrotado
	 * @param gloria    carta de glória avaliada
	 * @param alvo      navio preservado confirmado
	 * @return detalhe para evento público, mensagem privada e resolução
	 */
	String detalheUso(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, Alvo alvo);
}
