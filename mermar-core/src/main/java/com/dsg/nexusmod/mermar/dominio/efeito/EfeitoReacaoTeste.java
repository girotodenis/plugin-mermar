package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que reagem a um teste de
 * perícia fora de combate (ex.: Exploração hábil, Acabar com o rum, Observador).
 *
 * <p>O fluxo de testes (Rastrear, ações de porto, etc.) consulta o registro
 * correspondente por esta interface para oferecer a reação depois do teste. A
 * capacidade é sem estado; o orquestrador abre a decisão tipada, aplica a
 * reação sobre o teste existente sem nova rolagem e registra o resultado.</p>
 */
public interface EfeitoReacaoTeste {

	/** Opção para recusar a oferta e manter a carta na mão. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Opção para confirmar a reação, aplicar o ajuste e consumir a carta. */
	String OPCAO_USAR = "USAR";

	/**
	 * Resultado da reação sobre o teste original.
	 *
	 * @param teste           teste ajustado (mesmo identificador do original)
	 * @param detalhe         texto legível do ajuste, para histórico e mensagens
	 * @param manterCarta     quando {@code true}, a carta permanece na mão do jogador
	 * @param cargaDescartada id da carga descartada como custo, quando houver
	 */
	record Reacao(TestePericia teste, String detalhe, boolean manterCarta, String cargaDescartada) {

		public Reacao(TestePericia teste, String detalhe) {
			this(teste, detalhe, false, "");
		}

		public Reacao {
			Objects.requireNonNull(teste, "teste é obrigatório");
			detalhe = Objects.requireNonNullElse(detalhe, "");
			cargaDescartada = Objects.requireNonNullElse(cargaDescartada, "");
		}
	}

	/**
	 * Perícias cujos testes podem receber a reação.
	 *
	 * @return conjunto imutável de perícias reagidas
	 */
	Set<Pericia> periciasReagidas();

	/**
	 * Indica se a reação só se aplica quando o teste falha.
	 *
	 * @return {@code true} quando apenas falhas podem ser reagidas
	 */
	default boolean somenteEmFalha() {
		return true;
	}

	/**
	 * Nome legível da carta avaliada, com fallback para o nome padrão do efeito.
	 *
	 * @param gloria carta de glória avaliada
	 * @return nome legível
	 */
	default String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? "Reação a teste" : nome.trim();
	}

	/**
	 * Monta a descrição legível da oferta com o resultado atual do teste.
	 *
	 * @param gloria carta de glória avaliada
	 * @param teste  teste que disparou a reação
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(Gloria gloria, TestePericia teste) {
		return nomeCarta(gloria) + ": reação ao teste de " + teste.pericia().name()
				+ " (" + teste.sucessos() + " sucesso(s)). Confirme para consumir a carta e aplicar a reação; "
				+ "recuse para manter a carta e o resultado.";
	}

	/**
	 * Monta a descrição da oferta com acesso ao estado da partida (permite
	 * explicar custos alternativos, como descartar uma carga específica).
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param teste     teste que disparou a reação
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia teste) {
		return descricaoOferta(gloria, teste);
	}

	/**
	 * Opções oferecidas na decisão que disparou a reação.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param teste     teste que disparou a reação
	 * @return lista ordenada de opções
	 */
	default List<String> opcoesReacao(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia teste) {
		return List.of(OPCAO_NAO_USAR, OPCAO_USAR);
	}

	/**
	 * Aplica a reação sobre o teste existente, sem nova rolagem. A implementação
	 * padrão devolve o teste inalterado (reação neutra).
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param teste     teste original que disparou a reação
	 * @return reação com o teste ajustado e o detalhe legível
	 */
	default Reacao aplicarReacao(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia teste) {
		return new Reacao(teste, "");
	}

	/**
	 * Aplica a reação conforme a opção escolhida. A implementação padrão delega
	 * à reação sem custo adicional da opção.
	 *
	 * @param contexto  contrato de leitura/mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param teste     teste original que disparou a reação
	 * @param opcao     opção escolhida pelo jogador
	 * @return reação com o teste ajustado, detalhe legível e custo eventual
	 */
	default Reacao aplicarReacao(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			TestePericia teste, String opcao) {
		return aplicarReacao(contexto, jogadorId, gloria, teste);
	}
}
