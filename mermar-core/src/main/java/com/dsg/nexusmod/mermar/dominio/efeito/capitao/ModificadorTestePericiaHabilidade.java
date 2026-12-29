package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import java.util.List;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.TestePericia;

/**
 * Capacidade de habilidade de capitão fornecer modificadores a testes de
 * perícia, inclusive durante ataques mercantes.
 */
public interface ModificadorTestePericiaHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Indica se a habilidade deve ser considerada em testes de Navegação do
	 * ataque mercante.
	 *
	 * @param habilidade habilidade com o parâmetro opcional
	 *        {@code ataqueMercante}
	 * @return {@code true} quando aplicável ao ataque mercante
	 */
	boolean ativaEmAtaqueMercante(HabilidadeCapitao habilidade);

	/**
	 * Modificadores a aplicar ao teste de perícia.
	 *
	 * @param habilidade habilidade com os parâmetros de perícia, alvo e dados
	 * @return lista imutável de modificadores; vazia quando a habilidade não
	 *         se aplica ao parâmetro configurado
	 */
	List<TestePericia.Modificador> modificadores(HabilidadeCapitao habilidade);
}
