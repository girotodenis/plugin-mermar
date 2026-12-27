package com.dsg.nexusmod.mermar.dominio.decisao;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Validação aplicada à opção escolhida antes de limpar a decisão pendente.
 * {@link ExigirOpcao} corresponde ao validador no-op que só exige a presença
 * de uma opção; os validadores tipados cobrem os fluxos internos e
 * {@link Legado} é a exceção documentada restrita às janelas de
 * {@code GanchosPartida} (contrato externo baseado em {@code JanelaSuspensao}).
 */
public sealed interface ValidadorDecisao
		permits ValidadorDecisao.Nenhum, ValidadorDecisao.ExigirOpcao, ValidadorDecisao.Legado,
		ValidadorDecisao.ValidadorMercanteAtaquePossivel, ValidadorDecisao.ValidadorMercanteGloriaNavegacao,
		ValidadorDecisao.ValidadorMercanteGloriaIcones, ValidadorDecisao.ValidadorMercanteCarga,
		ValidadorDecisao.ValidadorCombateParticipante, ValidadorDecisao.ValidadorCombateGloriaNavegacao,
		ValidadorDecisao.ValidadorCombateGloriaDados {

	/** Nenhuma validação adicional é aplicada à opção escolhida. */
	record Nenhum() implements ValidadorDecisao {
	}

	/** Exige apenas que uma opção tenha sido informada (validador no-op). */
	record ExigirOpcao() implements ValidadorDecisao {
	}

	/**
	 * Validador legado delegado a um consumidor, existente apenas para compatibilidade
	 * com o contrato externo {@code GanchosPartida}/{@code JanelaSuspensao}.
	 */
	record Legado(Consumer<String> validador) implements ValidadorDecisao {

		public Legado {
			Objects.requireNonNull(validador, "validador é obrigatório");
		}
	}

	/** Valida que o jogador pode atacar o mercante no contexto de nacionalidade. */
	record ValidadorMercanteAtaquePossivel(String jogadorId) implements ValidadorDecisao {

		public ValidadorMercanteAtaquePossivel {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		}
	}

	/** Valida opções de glória de navegação contra ataque a mercante. */
	record ValidadorMercanteGloriaNavegacao(String jogadorId, List<String> opcoes) implements ValidadorDecisao {

		public ValidadorMercanteGloriaNavegacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			opcoes = List.copyOf(Objects.requireNonNullElse(opcoes, List.of()));
		}
	}

	/** Valida opções de glória de ícones contra ataque a mercante. */
	record ValidadorMercanteGloriaIcones(String jogadorId, List<String> opcoes) implements ValidadorDecisao {

		public ValidadorMercanteGloriaIcones {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			opcoes = List.copyOf(Objects.requireNonNullElse(opcoes, List.of()));
		}
	}

	/** Valida os ids de cartas de carga escolhidos no ataque a mercante. */
	record ValidadorMercanteCarga(List<String> idsCartas) implements ValidadorDecisao {

		public ValidadorMercanteCarga {
			idsCartas = List.copyOf(Objects.requireNonNullElse(idsCartas, List.of()));
		}
	}

	/** Valida a participação e a ação de combate escolhida por um participante. */
	record ValidadorCombateParticipante(String participanteId, boolean acaoDeCombate) implements ValidadorDecisao {

		public ValidadorCombateParticipante {
			Objects.requireNonNull(participanteId, "participante é obrigatório");
		}
	}

	/** Valida as opções de glória de navegação no combate naval. */
	record ValidadorCombateGloriaNavegacao(List<String> opcoes) implements ValidadorDecisao {

		public ValidadorCombateGloriaNavegacao {
			opcoes = List.copyOf(Objects.requireNonNullElse(opcoes, List.of()));
		}
	}

	/** Valida os dados de rolagem escolhidos com a carta de glória no combate. */
	record ValidadorCombateGloriaDados(String jogadorId, String cartaId) implements ValidadorDecisao {

		public ValidadorCombateGloriaDados {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
		}
	}

	/** Instância compartilhada de {@link Nenhum}. */
	ValidadorDecisao NENHUM = new Nenhum();
	/** Instância compartilhada de {@link ExigirOpcao}. */
	ValidadorDecisao EXIGIR_OPCAO = new ExigirOpcao();

	/**
	 * Fábrica de validador legado; consumidor nulo vira {@link #NENHUM}.
	 *
	 * @param validador consumidor legado de opção
	 * @return validador legado, ou {@link #NENHUM} se nulo
	 */
	static ValidadorDecisao legado(Consumer<String> validador) {
		return validador == null ? NENHUM : new Legado(validador);
	}
}
