package com.dsg.nexusmod.mermar.apresentacao;

import java.util.ArrayList;
import java.util.List;

/** Preparação secreta autorizada do próprio jogador, em modelo neutro. */
public record PreparacaoApresentacao(boolean presente, ObjetoApresentacao publica, ObjetoApresentacao privada) {

	/**
	 * Normaliza objetos nulos para vazio mantendo o status de presença.
	 */
	public PreparacaoApresentacao {
		publica = publica == null ? ObjetoApresentacao.empty() : publica;
		privada = privada == null ? ObjetoApresentacao.empty() : privada;
	}

	/**
	 * @return preparação ausente (não presente e objetos vazios)
	 */
	public static PreparacaoApresentacao ausente() {
		return new PreparacaoApresentacao(false, ObjetoApresentacao.empty(), ObjetoApresentacao.empty());
	}

	/**
	 * Converte a preparação do documento neutro, lendo os objetos filhos
	 * {@code publica} e {@code privada}; ausente quando o objeto é nulo vazio.
	 *
	 * @param preparacao objeto neutro da preparação (pode ser {@code null})
	 * @return preparação convertida
	 */
	public static PreparacaoApresentacao de(ObjetoApresentacao preparacao) {
		if (preparacao == null || preparacao.isEmpty()) {
			return ausente();
		}
		return new PreparacaoApresentacao(true,
				preparacao.getObject("publica").orElse(ObjetoApresentacao.empty()),
				preparacao.getObject("privada").orElse(ObjetoApresentacao.empty()));
	}

	/**
	 * @return {@code true} se a preparação pública indica {@code revelada}
	 */
	public boolean revelada() {
		return publica.getBoolean("revelada").orElse(false);
	}

	/**
	 * @return modo de capitães da preparação pública ou string vazia
	 */
	public String modoCapitaes() {
		return publica.getString("modoCapitaes").orElse("");
	}

	/**
	 * @return {@code true} se a preparação pública declara o draft com
	 *         {@code ativo = true}
	 */
	public boolean draftAtivo() {
		return publica.getObject("draft").flatMap(draft -> draft.getBoolean("ativo")).orElse(false);
	}

	/**
	 * @return id da decisão pendente privada ou string vazia
	 */
	public String decisaoPendenteId() {
		return privada.getObject("decisaoPendente").flatMap(d -> d.getString("id")).orElse("");
	}

	/**
	 * Lista os ids selecionáveis do próprio jogador: durante o draft usa a mão
	 * privada ({@code privada.draft.mao}); nos demais fluxos usa o lote de
	 * capitães ({@code privada.loteCapitaes}). Apenas objetos com {@code id} não
	 * em branco são incluídos, na ordem original.
	 *
	 * @return lista imutável de ids selecionáveis
	 */
	public List<String> opcoesSelecao() {
		List<String> opcoes = new ArrayList<>();
		// Draft usa a mão privada; demais fluxos usam o lote de capitães.
		if (draftAtivo()) {
			privada.getObject("draft").flatMap(d -> d.getArray("mao"))
					.ifPresent(lista -> adicionarIds(lista, opcoes));
		} else {
			privada.getArray("loteCapitaes").ifPresent(lista -> adicionarIds(lista, opcoes));
		}
		return List.copyOf(opcoes);
	}

	private static void adicionarIds(ListaApresentacao lista, List<String> destino) {
		for (ValorApresentacao valor : lista.values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				String id = objeto.getString("id").orElse("");
				if (!id.isBlank()) {
					destino.add(id);
				}
			}
		}
	}
}
