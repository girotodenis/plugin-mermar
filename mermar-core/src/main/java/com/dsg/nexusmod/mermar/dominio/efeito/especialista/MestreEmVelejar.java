package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.TestePericia;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Especialista "Mestre em velejar" ({@code MESTRE_EM_VELEJAR}, CARTA-GLORIA-58
 * e 59): uma vez por batalha, inclusive ataque mercante, permite repetir
 * qualquer quantidade de dados de um teste de Navegação.
 *
 * <p>A estratégia apenas declara a capacidade; o uso único por batalha fica no
 * estado do combate naval ({@code EstadoCombateNaval}) e do ataque mercante
 * ({@code AtaqueMercante}), limpos ao final. Estratégia sem estado.</p>
 */
public enum MestreEmVelejar implements EfeitoCombateEspecialista {
	INSTANCIA;

	@Override
	public boolean podeRerrolarEm(ContextoUso contexto) {
		return contexto == ContextoUso.COMBATE_NAVAL || contexto == ContextoUso.ATAQUE_MERCANTE;
	}

	@Override
	public String rotuloRerrolagem() {
		return "Mestre em velejar";
	}

	/**
	 * Indica se a capacidade está registrada para o tipo de especialista.
	 *
	 * @return tipo de especialista desta estratégia
	 */
	public static TipoEspecialista tipo() {
		return TipoEspecialista.MESTRE_EM_VELEJAR;
	}

	/**
	 * Repete os dados escolhidos de um teste de Navegação existente.
	 *
	 * @param original teste de Navegação original
	 * @param indices  índices dos dados a repetir (vazio = todos)
	 * @param dado     fonte de aleatoriedade
	 * @return novo teste com os dados repetidos
	 */
	public TestePericia repetir(TestePericia original, java.util.List<Integer> indices,
			com.dsg.nexusmod.mermar.dominio.Dado dado) {
		return com.dsg.nexusmod.mermar.dominio.ArmasEspeciais.repetirDados(original, indices, dado);
	}
}
