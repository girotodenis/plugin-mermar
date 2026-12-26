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

	record Nenhum() implements ValidadorDecisao {
	}

	record ExigirOpcao() implements ValidadorDecisao {
	}

	record Legado(Consumer<String> validador) implements ValidadorDecisao {

		public Legado {
			Objects.requireNonNull(validador, "validador é obrigatório");
		}
	}

	record ValidadorMercanteAtaquePossivel(String jogadorId) implements ValidadorDecisao {

		public ValidadorMercanteAtaquePossivel {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
		}
	}

	record ValidadorMercanteGloriaNavegacao(String jogadorId, List<String> opcoes) implements ValidadorDecisao {

		public ValidadorMercanteGloriaNavegacao {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			opcoes = List.copyOf(Objects.requireNonNullElse(opcoes, List.of()));
		}
	}

	record ValidadorMercanteGloriaIcones(String jogadorId, List<String> opcoes) implements ValidadorDecisao {

		public ValidadorMercanteGloriaIcones {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			opcoes = List.copyOf(Objects.requireNonNullElse(opcoes, List.of()));
		}
	}

	record ValidadorMercanteCarga(List<String> idsCartas) implements ValidadorDecisao {

		public ValidadorMercanteCarga {
			idsCartas = List.copyOf(Objects.requireNonNullElse(idsCartas, List.of()));
		}
	}

	record ValidadorCombateParticipante(String participanteId, boolean acaoDeCombate) implements ValidadorDecisao {

		public ValidadorCombateParticipante {
			Objects.requireNonNull(participanteId, "participante é obrigatório");
		}
	}

	record ValidadorCombateGloriaNavegacao(List<String> opcoes) implements ValidadorDecisao {

		public ValidadorCombateGloriaNavegacao {
			opcoes = List.copyOf(Objects.requireNonNullElse(opcoes, List.of()));
		}
	}

	record ValidadorCombateGloriaDados(String jogadorId, String cartaId) implements ValidadorDecisao {

		public ValidadorCombateGloriaDados {
			Objects.requireNonNull(jogadorId, "jogador é obrigatório");
			Objects.requireNonNull(cartaId, "carta é obrigatória");
		}
	}

	ValidadorDecisao NENHUM = new Nenhum();
	ValidadorDecisao EXIGIR_OPCAO = new ExigirOpcao();

	static ValidadorDecisao legado(Consumer<String> validador) {
		return validador == null ? NENHUM : new Legado(validador);
	}
}
