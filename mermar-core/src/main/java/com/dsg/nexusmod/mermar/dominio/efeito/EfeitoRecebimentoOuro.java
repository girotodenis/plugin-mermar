package com.dsg.nexusmod.mermar.dominio.efeito;

import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.Gloria;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

/**
 * Capacidade opcional de cartas de GLÓRIA que reagem ao recebimento de ouro
 * base por venda no porto ou ataque mercante (ex.: Motim,
 * CARTA-GLORIA-05/09).
 *
 * <p>Depois de concluir a operação que credita o ouro, o orquestrador consulta
 * esta capacidade para o dono da carta, oferece uma decisão tipada com as
 * opções informadas pela estratégia e, ao confirmar, consome a carta e aplica
 * o resultado. O limiar e as consequências pertencem à estratégia; o
 * orquestrador apenas passa o ouro base recebido e o tipo de origem, sem
 * contar bônus de cartas ou missão.</p>
 */
public interface EfeitoRecebimentoOuro {

	/** Origem do recebimento de ouro base que pode disparar a carta. */
	enum Origem {
		/** Venda de mercadorias no porto. */
		VENDA("venda"),
		/** Saque de um ataque mercante bem-sucedido. */
		ATAQUE_MERCANTE("ataque mercante");

		private final String rotulo;

		Origem(String rotulo) {
			this.rotulo = rotulo;
		}

		/** Rótulo legível usado em descrições e mensagens. */
		public String rotulo() {
			return rotulo;
		}
	}

	/** Nome padrão exibido quando a carta avaliada não traz nome. */
	String NOME_CARTA_PADRAO = "Motim";

	/** Opção para pagar o valor fixo de encerramento e evitar o teste. */
	String OPCAO_PAGAR = "PAGAR_5";

	/** Opção para testar Liderança. */
	String OPCAO_TESTAR_LIDERANCA = "TESTAR_LIDERANCA";

	/**
	 * Recebimento de ouro base que pode disparar a oferta.
	 *
	 * @param origem   origem da operação (venda ou ataque mercante)
	 * @param ouroBase ouro base recebido na operação, sem bônus de cartas ou missão
	 */
	record Recebimento(Origem origem, int ouroBase) {

		public Recebimento {
			Objects.requireNonNull(origem, "origem é obrigatória");
			if (ouroBase < 0) {
				throw new IllegalArgumentException("Ouro base negativo: " + ouroBase);
			}
		}
	}

	/**
	 * Resultado da escolha confirmada na janela de recebimento.
	 *
	 * @param detalhe texto legível com escolha, teste e consequência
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
	 * Avalia se o recebimento dispara a oferta de decisão ao dono da carta.
	 *
	 * @param contexto    contrato de leitura do estado
	 * @param jogadorId   jogador dono da carta
	 * @param gloria      carta de glória avaliada
	 * @param recebimento recebimento de ouro base da operação
	 * @return {@code true} quando a decisão deve ser oferecida
	 */
	boolean seAplica(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			Recebimento recebimento);

	/**
	 * Opções oferecidas ao dono da carta na decisão.
	 *
	 * @param contexto    contrato de leitura do estado
	 * @param jogadorId   jogador dono da carta
	 * @param gloria      carta de glória avaliada
	 * @param recebimento recebimento de ouro base da operação
	 * @return lista ordenada de opções
	 */
	default List<String> opcoesOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			Recebimento recebimento) {
		return List.of(OPCAO_PAGAR, OPCAO_TESTAR_LIDERANCA);
	}

	/**
	 * Descrição legível da oferta ao dono da carta.
	 *
	 * @param contexto    contrato de leitura do estado
	 * @param jogadorId   jogador dono da carta
	 * @param gloria      carta de glória avaliada
	 * @param recebimento recebimento de ouro base da operação
	 * @return descrição para a decisão pendente
	 */
	String descricaoOferta(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria,
			Recebimento recebimento);

	/**
	 * Aplica a escolha confirmada pelo jogador e devolve o resultado auditável.
	 *
	 * @param contexto    contrato de leitura e mutação do estado
	 * @param jogadorId   jogador dono da carta
	 * @param gloria      carta de glória em resolução
	 * @param opcao       opção escolhida pelo jogador
	 * @param recebimento recebimento de ouro base da operação
	 * @return resultado com o detalhe legível e os dados extras do uso
	 */
	Resultado aplicarEscolha(ContextoEfeitoGloria contexto, String jogadorId, Gloria gloria, String opcao,
			Recebimento recebimento);
}
