package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Capacidade opcional exposta por estratégias de GLÓRIA que atuam no momento da
 * venda de mercadorias no porto (ex.: Contrabando, CARTA-GLORIA-04).
 *
 * <p>Depois de concluir a venda, o fluxo de porto consulta o registro de GLÓRIA
 * por esta interface, oferece a decisão tipada ao dono da carta e, ao confirmar,
 * consome a carta e aplica o efeito. A estratégia recebe o instantâneo da venda
 * (cargas e valores por carga) para calcular bônus por sucesso e, em falha,
 * escolher deterministicamente uma das cargas vendidas cujo ouro é perdido. A
 * oferta, o consumo da carta e o registro de eventos/resolução permanecem no
 * orquestrador; estratégias são sem estado.</p>
 */
public interface EfeitoVenda {

	/** Opção para recusar a oferta e manter a carta na mão. */
	String OPCAO_NAO_USAR = "NAO_USAR";

	/** Opção para confirmar o uso da carta e aplicar o efeito da venda. */
	String OPCAO_USAR = "USAR";

	/** Nome padrão exibido quando a carta avaliada não traz nome. */
	String NOME_CARTA_PADRAO = "Efeito de venda";

	/**
	 * Carga efetivamente vendida e seu valor em ouros na venda.
	 *
	 * @param cargaId    identificador da carta de carga vendida
	 * @param valorOuros ouro recebido pela venda da carga
	 */
	record ItemVenda(String cargaId, int valorOuros) {

		public ItemVenda {
			cargaId = Objects.requireNonNullElse(cargaId, "");
			if (valorOuros < 0) {
				throw new IllegalArgumentException("Valor de venda negativo: " + valorOuros);
			}
		}
	}

	/**
	 * Instantâneo imutável da venda concluída no porto.
	 *
	 * @param portoId porto onde a venda foi realizada
	 * @param itens   cargas vendidas com seus valores em ouros
	 */
	record Venda(String portoId, List<ItemVenda> itens) {

		public Venda {
			portoId = Objects.requireNonNullElse(portoId, "");
			itens = List.copyOf(Objects.requireNonNullElse(itens, List.of()));
		}

		/** Quantidade de cargas vendidas. */
		public int cargasVendidas() {
			return itens.size();
		}

		/** Total de ouros recebido pela venda (sem bônus da carta). */
		public int totalOuros() {
			return itens.stream().mapToInt(ItemVenda::valorOuros).sum();
		}
	}

	/**
	 * Resultado do uso confirmado da carta na venda.
	 *
	 * @param detalhe texto legível do resultado (teste e consequência)
	 * @param extra   dados extras JSON do registro de uso/resolução
	 */
	record Resultado(String detalhe, ObjetoJson extra) {

		public Resultado {
			detalhe = Objects.requireNonNullElse(detalhe, "");
			extra = extra == null ? ObjetoJson.empty() : extra;
		}
	}

	/**
	 * Nome legível da carta avaliada, com fallback para o nome padrão do efeito.
	 *
	 * @param gloria carta de glória avaliada
	 * @return nome legível
	 */
	default String nomeCarta(Gloria gloria) {
		String nome = gloria == null || gloria.detalhes() == null ? "" : gloria.detalhes().nome();
		return nome == null || nome.isBlank() ? NOME_CARTA_PADRAO : nome.trim();
	}

	/**
	 * Opções oferecidas ao dono da carta na decisão de uso na venda.
	 *
	 * @param contexto  contrato de leitura do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param venda     instantâneo da venda concluída
	 * @return lista ordenada de opções
	 */
	default List<String> opcoesOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			Venda venda) {
		return List.of(OPCAO_NAO_USAR, OPCAO_USAR);
	}

	/**
	 * Descrição legível da oferta ao dono da carta.
	 *
	 * @param contexto  contrato de leitura do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória avaliada
	 * @param venda     instantâneo da venda concluída
	 * @return descrição para a decisão pendente
	 */
	default String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			Venda venda) {
		return nomeCarta(gloria) + ": você vendeu " + venda.cargasVendidas()
				+ " carga(s) no porto. Usar a carta descarta-a e aplica o efeito à venda; "
				+ "recusar mantém a carta na mão e a venda como está.";
	}

	/**
	 * Aplica o efeito da carta sobre a venda concluída.
	 *
	 * @param contexto  contrato de leitura e mutação do estado
	 * @param jogadorId jogador dono da carta
	 * @param gloria    carta de glória em resolução
	 * @param venda     instantâneo da venda concluída
	 * @return resultado com o detalhe legível e os dados extras do uso
	 */
	Resultado aplicar(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, Venda venda);
}
