package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.Locale;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Porto;

/**
 * Auxiliar de leitura de parâmetros estruturados de habilidades de capitão.
 *
 * <p>Concentra a conversão tolerante de nação ({@link #nacao(String)}) e a
 * checagem de porto por nação ({@link #portoDaNacao}); estratégias e
 * adaptadores usam o mesmo critério, sem duplicar regras.</p>
 */
final class ParametrosHabilidadeCapitao {

	private ParametrosHabilidadeCapitao() {
	}

	/**
	 * Converte um nome de nação do catálogo de forma tolerante a caixa e
	 * espaços.
	 *
	 * @param valor texto do parâmetro {@code nacao}
	 * @return nação correspondente ou {@code null} para nulo, em branco ou
	 *         valor inválido
	 */
	static Nacao nacao(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		try {
			return Nacao.valueOf(valor.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * Verifica se o porto informado pertence à nação esperada. A nação alvo é
	 * o parâmetro {@code nacao} da habilidade, quando válido, ou {@code padrao}.
	 * Porto nulo/em branco é aceito como ausência de restrição; porto informado
	 * precisa existir no tabuleiro e o porto da habilidade precisa coincidir com
	 * a nação.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro opcional {@code nacao}
	 * @param portoId porto a validar
	 * @param padrao nação assumida quando a habilidade não informa uma válida
	 * @return {@code true} quando porto está ausente ou pertence à nação alvo
	 */
	static boolean portoDaNacao(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade,
			String portoId, Nacao padrao) {
		if (portoId == null || portoId.isBlank()) {
			return true;
		}
		Nacao alvo = habilidade == null ? null : nacao(habilidade.parametro("nacao"));
		if (alvo == null) {
			alvo = padrao;
		}
		Porto porto = contexto.porto(portoId).orElse(null);
		return porto != null && porto.nacao() == alvo;
	}
}
