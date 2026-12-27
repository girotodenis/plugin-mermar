package com.dsg.nexusmod.mermar.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.json.ValorJson;

/**
 * Teste de perícia auditável: quantidade de dados = valor da perícia +
 * modificadores válidos, rolados com o dado de seis faces (quatro números e
 * duas caveiras). Distingue sucesso simples, quantidade de sucessos e
 * desempate pela soma das faces numéricas.
 */
public record TestePericia(String id, String jogadorId, Pericia pericia, int valorPericia,
		List<Modificador> modificadores, Criterio criterio, String contexto, int quantidadeDados, Rolagem rolagem) {

	/** Critério de leitura do resultado do teste. */
	public enum Criterio {
		/** Basta pelo menos um sucesso. */
		SUCESSO,
		/** Conta a quantidade de sucessos. */
		QUANTIDADE_SUCESSOS,
		/** Compara sucessos e, em empate, a soma das faces numéricas. */
		DESEMPATE
	}

	/**
	 * Modificador aplicado ao teste (positivo ou negativo), com descrição
	 * opcional normalizada (padrão {@code "modificador"}).
	 */
	public record Modificador(String descricao, int valor) {

		public Modificador {
			descricao = descricao == null || descricao.isBlank() ? "modificador" : descricao.trim();
		}

		/** Serializa o modificador em JSON. */
		public ObjetoJson paraJson() {
			return ObjetoJson.builder()
					.put("descricao", descricao)
					.put("valor", BigDecimal.valueOf(valor))
					.build();
		}
	}

	public TestePericia {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("id do teste é obrigatório");
		}
		if (jogadorId == null || jogadorId.isBlank()) {
			throw new IllegalArgumentException("jogador do teste é obrigatório");
		}
		Objects.requireNonNull(pericia, "perícia do teste é obrigatória");
		if (valorPericia < 0 || valorPericia > Pericias.VALOR_MAXIMO) {
			throw new IllegalArgumentException("Valor de perícia inválido para o teste: " + valorPericia);
		}
		modificadores = modificadores == null ? List.of() : List.copyOf(modificadores);
		Objects.requireNonNull(criterio, "critério do teste é obrigatório");
		contexto = contexto == null ? "" : contexto.trim();
		if (quantidadeDados < 0) {
			throw new IllegalArgumentException("Quantidade de dados do teste não pode ser negativa");
		}
		Objects.requireNonNull(rolagem, "rolagem do teste é obrigatória");
		if (rolagem.quantidade() != quantidadeDados) {
			throw new IllegalArgumentException("Rolagem com " + rolagem.quantidade()
					+ " dados não corresponde à quantidade calculada " + quantidadeDados);
		}
	}

	/** Quantidade de dados = valor da perícia + soma dos modificadores, nunca negativa. */
	public static int calcularQuantidadeDados(int valorPericia, List<Modificador> modificadores) {
		int total = valorPericia;
		if (modificadores != null) {
			for (Modificador modificador : modificadores) {
				if (modificador != null) {
					total += modificador.valor();
				}
			}
		}
		return Math.max(0, total);
	}

	/** Calcula a quantidade de dados, rola-os e monta o teste auditável. */
	public static TestePericia executar(String id, String jogadorId, Pericia pericia, int valorPericia,
			List<Modificador> modificadores, Criterio criterio, String contexto, Dado dado) {
		Objects.requireNonNull(dado, "dado é obrigatório");
		int quantidade = calcularQuantidadeDados(valorPericia, modificadores);
		Rolagem rolagem = dado.rolar(quantidade);
		return new TestePericia(id, jogadorId, pericia, valorPericia, modificadores, criterio, contexto, quantidade,
				rolagem);
	}

	/** Soma dos valores de todos os modificadores. */
	public int totalModificadores() {
		int total = 0;
		for (Modificador modificador : modificadores) {
			if (modificador != null) {
				total += modificador.valor();
			}
		}
		return total;
	}

	/** Indica se a rolagem obteve ao menos um sucesso. */
	public boolean sucesso() {
		return rolagem.sucesso();
	}

	/** Quantidade de sucessos obtidos. */
	public int sucessos() {
		return rolagem.sucessos();
	}

	/** Soma das faces numéricas, usada no desempate. */
	public int somaNumerica() {
		return rolagem.somaNumerica();
	}

	/** Valor do teste conforme o critério declarado (sucesso simples ou quantidade de sucessos). */
	public int valorConformeCriterio() {
		return criterio == Criterio.SUCESSO ? (sucesso() ? 1 : 0) : sucessos();
	}

	/**
	 * Comparação para desempate: primeiro quantidade de sucessos, depois soma
	 * das faces numéricas. Retorna positivo quando {@code primeiro} vence.
	 */
	public static int compararParaDesempate(TestePericia primeiro, TestePericia segundo) {
		Objects.requireNonNull(primeiro, "primeiro teste é obrigatório");
		Objects.requireNonNull(segundo, "segundo teste é obrigatório");
		int porSucessos = Integer.compare(primeiro.sucessos(), segundo.sucessos());
		if (porSucessos != 0) {
			return porSucessos;
		}
		return Integer.compare(primeiro.somaNumerica(), segundo.somaNumerica());
	}

	/** Serializa o teste completo (resultados, faces, modificadores e méritos). */
	public ObjetoJson paraJson() {
		List<ValorJson> modsJson = new ArrayList<>(modificadores.size());
		for (Modificador modificador : modificadores) {
			if (modificador != null) {
				modsJson.add(modificador.paraJson());
			}
		}
		List<ValorJson> facesJson = new ArrayList<>(rolagem.quantidade());
		for (FaceDado face : rolagem.dados()) {
			facesJson.add(ObjetoJson.builder()
					.put("face", face.name())
					.put("sucesso", face.sucesso())
					.put("valorNumerico", BigDecimal.valueOf(face.valorNumerico()))
					.build());
		}
		return ObjetoJson.builder()
				.put("id", id)
				.put("jogador", jogadorId)
				.put("pericia", pericia.name())
				.put("valorPericia", BigDecimal.valueOf(valorPericia))
				.put("contexto", contexto)
				.put("criterio", criterio.name())
				.put("quantidadeDados", BigDecimal.valueOf(quantidadeDados))
				.put("dados", ListaJson.of(facesJson.toArray(ValorJson[]::new)))
				.put("modificadores", ListaJson.of(modsJson.toArray(ValorJson[]::new)))
				.put("totalModificadores", BigDecimal.valueOf(totalModificadores()))
				.put("sucesso", sucesso())
				.put("sucessos", BigDecimal.valueOf(sucessos()))
				.put("somaNumerica", BigDecimal.valueOf(somaNumerica()))
				.build();
	}
}
