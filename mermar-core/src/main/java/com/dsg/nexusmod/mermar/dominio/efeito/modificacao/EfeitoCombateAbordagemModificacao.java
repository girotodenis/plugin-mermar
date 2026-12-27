package com.dsg.nexusmod.mermar.dominio.efeito.modificacao;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;

/**
 * Capacidade de modificação atuar no combate de abordagem/tripulação
 * (ex.: Canhões giratórios, que causam impacto em tripulação conforme o teste).
 *
 * <p>O combate de tripulação consulta esta capacidade antes de iniciar a
 * resolução para aplicar o efeito da modificação instalada.</p>
 */
public interface EfeitoCombateAbordagemModificacao extends EstrategiaModificacao {

	/** Momento do combate de abordagem em que a modificação atua. */
	enum Momento {
		/** Antes de iniciar a resolução do combate de tripulação. */
		ANTES_COMBATE_TRIPULACAO
	}

	/**
	 * Indica se a modificação atua no momento/contexto informados.
	 *
	 * @param momento  momento do combate de abordagem
	 * @param contexto contexto de uso (combate naval/tripulação etc.)
	 * @return {@code true} quando a modificação deve ser aplicada
	 */
	boolean atuaEm(Momento momento, ContextoUso contexto);

	/**
	 * Quantidade de dados rolados pela modificação no gatilho.
	 *
	 * @return quantidade de dados a rolar
	 */
	int dadosRolados();

	/**
	 * Local de impacto gerado pela modificação no alvo (independentemente do
	 * resultado da rolagem, quando a regra assim definir).
	 *
	 * @return local de impacto do efeito
	 */
	LocalImpacto localImpacto();
}
