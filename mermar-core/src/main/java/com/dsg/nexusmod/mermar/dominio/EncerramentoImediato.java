package com.dsg.nexusmod.mermar.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Condições de encerramento imediato (seção 17.2): ausência de carta de evento
 * no início da rodada ou morte de capitão sem substituto. Vence quem tiver
 * mais pontos totais (glória pública + pontos secretos); em empate, compara-se
 * glória pública e depois ouro enterrado; persistindo, vencedores conjuntos.
 */
public final class EncerramentoImediato {

	public static final String SEM_CARTA_EVENTO = "SEM_CARTA_EVENTO";
	public static final String SEM_CAPITAO_SUBSTITUTO = "SEM_CAPITAO_SUBSTITUTO";
	public static final String MOTIVO_SEM_EVENTO = SEM_CARTA_EVENTO;
	public static final String MOTIVO_SEM_CAPITAO_SUBSTITUTO = SEM_CAPITAO_SUBSTITUTO;

	/** Causa do encerramento imediato da partida. */
	public enum Condicao {
		/** Não há carta de evento no início da rodada. */
		SEM_CARTA_EVENTO,
		/** Um capitão morreu sem substituto disponível. */
		SEM_CAPITAO_SUBSTITUTO
	}

	/**
	 * Resultado do encerramento imediato: condição que o provocou, desempate
	 * aplicado, vencedores e pontuações avaliadas.
	 */
	public record Resultado(Condicao condicao, DeclaracaoVitoria.Desempate desempate,
			List<String> vencedores, List<DeclaracaoVitoria.Pontuacao> pontuacoes) {

		public Resultado {
			Objects.requireNonNull(condicao, "condição de encerramento é obrigatória");
			Objects.requireNonNull(desempate, "desempate é obrigatório");
			vencedores = List.copyOf(vencedores == null ? List.of() : vencedores);
			pontuacoes = List.copyOf(pontuacoes == null ? List.of() : pontuacoes);
		}

		/** Indica se houve pelo menos um vencedor. */
		public boolean houveVencedor() {
			return !vencedores.isEmpty();
		}
	}

	private EncerramentoImediato() {
	}

	/** Encerra a partida por ausência da carta de evento quando ela não existe. */
	public static boolean semCartaDeEvento(boolean existeCartaEvento) {
		return !existeCartaEvento;
	}

	/** Encerra a partida quando um capitão morto não tem substituto. */
	public static boolean semCapitaoSubstituto(boolean existeSubstituto) {
		return !existeSubstituto;
	}

	/**
	 * Converte o motivo textual em {@link Condicao}.
	 *
	 * @param motivo motivo textual
	 * @return a condição correspondente
	 * @throws IllegalArgumentException quando o motivo é desconhecido
	 */
	public static Condicao condicaoPorMotivo(String motivo) {
		if (SEM_CAPITAO_SUBSTITUTO.equals(motivo)) {
			return Condicao.SEM_CAPITAO_SUBSTITUTO;
		}
		if (SEM_CARTA_EVENTO.equals(motivo)) {
			return Condicao.SEM_CARTA_EVENTO;
		}
		throw new IllegalArgumentException("Motivo de encerramento imediato desconhecido: " + motivo);
	}

	/**
	 * Resolve o encerramento imediato pela pontuação total: maior total vence;
	 * empates são desempatados por glória pública, depois ouro enterrado e, por
	 * fim, vencedores conjuntos.
	 *
	 * @param condicao condição que provocou o encerramento
	 * @param pontuacoes pontuações dos jogadores
	 * @return o resultado com vencedores e critério de desempate
	 */
	public static Resultado resolver(Condicao condicao, List<DeclaracaoVitoria.Pontuacao> pontuacoes) {
		Objects.requireNonNull(condicao, "condição de encerramento é obrigatória");
		List<DeclaracaoVitoria.Pontuacao> copia = List.copyOf(
				pontuacoes == null ? List.of() : pontuacoes);
		if (copia.isEmpty()) {
			return new Resultado(condicao, DeclaracaoVitoria.Desempate.NENHUM, List.of(), copia);
		}
		int maiorTotal = copia.stream().mapToInt(DeclaracaoVitoria.Pontuacao::pontosTotais).max().orElse(0);
		List<DeclaracaoVitoria.Pontuacao> porTotal = copia.stream()
				.filter(p -> p.pontosTotais() == maiorTotal).toList();
		if (porTotal.size() == 1) {
			return new Resultado(condicao, DeclaracaoVitoria.Desempate.NENHUM,
					List.of(porTotal.get(0).jogadorId()), copia);
		}
		int maiorPublica = porTotal.stream().mapToInt(DeclaracaoVitoria.Pontuacao::gloriaPublica)
				.max().orElse(0);
		List<DeclaracaoVitoria.Pontuacao> porPublica = porTotal.stream()
				.filter(p -> p.gloriaPublica() == maiorPublica).toList();
		if (porPublica.size() == 1) {
			return new Resultado(condicao, DeclaracaoVitoria.Desempate.GLORIA_PUBLICA,
					List.of(porPublica.get(0).jogadorId()), copia);
		}
		int maiorEnterrado = porPublica.stream().mapToInt(DeclaracaoVitoria.Pontuacao::ouroEnterrado)
				.max().orElse(0);
		List<DeclaracaoVitoria.Pontuacao> porEnterrado = porPublica.stream()
				.filter(p -> p.ouroEnterrado() == maiorEnterrado).toList();
		if (porEnterrado.size() == 1) {
			return new Resultado(condicao, DeclaracaoVitoria.Desempate.OURO_ENTERRADO,
					List.of(porEnterrado.get(0).jogadorId()), copia);
		}
		List<String> vencedores = new ArrayList<>();
		for (DeclaracaoVitoria.Pontuacao pontuacao : porEnterrado) {
			vencedores.add(pontuacao.jogadorId());
		}
		return new Resultado(condicao, DeclaracaoVitoria.Desempate.VENCEDORES_CONJUNTOS, vencedores,
				copia);
	}

	/** Resolve o encerramento imediato a partir do motivo textual. */
	public static Resultado resolver(String motivo, List<DeclaracaoVitoria.Pontuacao> pontuacoes) {
		return resolver(condicaoPorMotivo(motivo), pontuacoes);
	}
}
