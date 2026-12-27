package com.dsg.nexusmod.mermar.apresentacao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Decisão pendente do próprio jogador já validada/autorizada pelo snapshot.
 * Modelo neutro consumido por telas e controllers.
 */
public record DecisaoApresentacao(String id, String jogador, String descricao, List<String> opcoes,
		List<Integer> dadosSelecionaveis) {

	/**
	 * Normaliza campos nulos para vazio e copia defensivamente as listas.
	 */
	public DecisaoApresentacao {
		id = id == null ? "" : id;
		jogador = jogador == null ? "" : jogador;
		descricao = descricao == null ? "" : descricao;
		opcoes = opcoes == null ? List.of() : List.copyOf(opcoes);
		dadosSelecionaveis = dadosSelecionaveis == null ? List.of() : List.copyOf(dadosSelecionaveis);
	}

	/**
	 * Extrai uma decisão do documento neutro. Lê {@code id}, {@code jogador} e
	 * {@code descricao} como textos, {@code opcoes} como lista de textos não em
	 * branco e {@code dadosSelecionaveis} apenas com itens numéricos convertidos
	 * para inteiro; campos ausentes ou de tipo divergente resultam em vazio.
	 *
	 * @param decisao objeto neutro da decisão (pode ser {@code null})
	 * @return decisão convertida ou {@code null} quando o objeto é nulo/vazio
	 */
	public static DecisaoApresentacao de(ObjetoApresentacao decisao) {
		if (decisao == null || decisao.isEmpty()) {
			return null;
		}
		List<String> opcoes = new ArrayList<>();
		decisao.getArray("opcoes").ifPresent(lista -> opcoes.addAll(lista.textos()));
		List<Integer> dados = new ArrayList<>();
		decisao.getArray("dadosSelecionaveis").ifPresent(lista -> {
			for (ValorApresentacao valor : lista.values()) {
				if (valor instanceof NumeroApresentacao numero) {
					dados.add(numero.value().intValue());
				}
			}
		});
		return new DecisaoApresentacao(
				decisao.getString("id").orElse(""),
				decisao.getString("jogador").orElse(""),
				decisao.getString("descricao").orElse(""),
				opcoes, dados);
	}

	/**
	 * Converte os dados selecionáveis inteiros para {@link BigDecimal},
	 * ignorando nulos e preservando a ordem original.
	 *
	 * @return lista imutável de dados selecionáveis
	 */
	public List<BigDecimal> dadosComoDecimal() {
		List<BigDecimal> valores = new ArrayList<>(dadosSelecionaveis.size());
		for (Integer indice : dadosSelecionaveis) {
			if (indice != null) {
				valores.add(BigDecimal.valueOf(indice));
			}
		}
		return List.copyOf(valores);
	}
}
