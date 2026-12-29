package com.dsg.nexusmod.mermar.dominio.efeito.capitao;

import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;

/**
 * Capacidade de habilidade de capitão aplicar um efeito inicial uma única vez
 * por jogador/capitão/habilidade durante a preparação revelada.
 *
 * <p>O agregado garante a unicidade da aplicação por chave própria; a
 * implementação deve alterar o estado apenas via contexto e ser segura para
 * chamadas repetidas.</p>
 */
public interface EfeitoInicialHabilidade extends EstrategiaHabilidadeCapitao {

	/**
	 * Aplica o efeito inicial ao jogador.
	 *
	 * @param contexto operações de habilidade no agregado
	 * @param jogadorId jogador dono do capitão
	 * @param habilidade habilidade inicial do capitão
	 */
	void aplicarInicial(ContextoHabilidadeCapitao contexto, String jogadorId, HabilidadeCapitao habilidade);
}
