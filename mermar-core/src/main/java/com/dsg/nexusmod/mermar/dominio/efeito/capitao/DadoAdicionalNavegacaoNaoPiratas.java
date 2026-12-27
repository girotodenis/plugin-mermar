package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Habilidade da capitã Meike Beerens
 * ({@code DADO_ADICIONAL_NAVEGACAO_NAO_PIRATAS}): concede dados adicionais em
 * testes de Navegação contra não piratas, inclusive em ataques mercantes.
 *
 * <p>Regras de parâmetro: {@code pericia}, quando presente, deve ser
 * {@code NAVEGACAO}; {@code alvo}, quando presente, deve ser
 * {@code nao-piratas} (normalizado sem acentos e sem diferenciar
 * maiúsculas); {@code dados} padrão 1 e precisa ser positivo. Qualquer
 * parâmetro fora disso resulta em lista vazia. {@code ataqueMercante} padrão
 * {@code true}. Estratégia sem estado.</p>
 */
public enum DadoAdicionalNavegacaoNaoPiratas implements ModificadorTestePericiaHabilidade {
	INSTANCIA;

	/**
	 * Indica se a habilidade vale em testes de Navegação do ataque mercante
	 * ({@code ataqueMercante}, padrão {@code true}).
	 *
	 * @param habilidade habilidade do capitão
	 * @return {@code true} quando aplicável ao ataque mercante
	 */
	@Override
	public boolean ativaEmAtaqueMercante(HabilidadeCapitao habilidade) {
		return habilidade.parametroBooleano("ataqueMercante", true);
	}

	/**
	 * Gera o modificador de dados adicionais quando {@code pericia} (se
	 * informada) é Navegação, {@code alvo} (se informado) é {@code nao-piratas}
	 * e {@code dados} (padrão 1) é positivo.
	 *
	 * @param habilidade habilidade com os parâmetros {@code pericia},
	 *        {@code alvo} e {@code dados}
	 * @return lista com um modificador de dados, ou lista vazia quando não se
	 *         aplica
	 */
	@Override
	public List<TestePericia.Modificador> modificadores(HabilidadeCapitao habilidade) {
		String pericia = habilidade.parametro("pericia");
		if (pericia != null && !Pericia.NAVEGACAO.name().equalsIgnoreCase(pericia)) {
			return List.of();
		}
		String alvo = habilidade.parametro("alvo");
		if (alvo != null) {
			// Aceita "nao-piratas" com acentos e caixa variada (NFD + remoção de diacríticos).
			String normalizado = Normalizer.normalize(alvo, Normalizer.Form.NFD)
					.replaceAll("\\p{M}", "").trim().toLowerCase(Locale.ROOT);
			if (!"nao-piratas".equals(normalizado)) {
				return List.of();
			}
		}
		int dados = habilidade.parametroInteiro("dados", 1);
		if (dados <= 0) {
			return List.of();
		}
		return List.of(new TestePericia.Modificador("Habilidade do capitão " + habilidade.codigo()
				+ ": +" + dados + " dado(s) de " + Pericia.NAVEGACAO + " contra não piratas", dados));
	}
}
