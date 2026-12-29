package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.LinkedHashSet;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Habilidade do capitão Cinco de Irapuato
 * ({@code OURO_ENTERRADO_PORTO_ADICIONAL}): libera ouro enterrado em portos
 * adicionais listados em {@code portos}, separados por vírgula.
 *
 * <p>Os nomes são resolvidos para ids pelo catálogo
 * ({@code contexto.portoIdPorNome}); nomes desconhecidos são ignorados e a
 * ordem de entrada é preservada. Parâmetro ausente/em branco retorna conjunto
 * vazio. Estratégia sem estado.</p>
 */
public enum OuroEnterradoPortoAdicional implements PortosOuroEnterradoHabilidade {
	INSTANCIA;

	/**
	 * Resolve os portos adicionais informados no parâmetro {@code portos}.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param habilidade habilidade com o parâmetro {@code portos}
	 * @return ids de porto reconhecidos, sem repetição, ou conjunto vazio
	 */
	@Override
	public Set<String> portosAdicionais(ContextoHabilidadeCapitao contexto, HabilidadeCapitao habilidade) {
		String portos = habilidade.parametro("portos");
		if (portos == null || portos.isBlank()) {
			return Set.of();
		}
		Set<String> ids = new LinkedHashSet<>();
		for (String nome : portos.split(",")) {
			contexto.portoIdPorNome(nome).ifPresent(ids::add);
		}
		return ids;
	}
}
