package com.dsg.nexusmod.mermar.dominio.efeito;

import com.dsg.nexusmod.mermar.dominio.ContextoUso;

/**
 * Capacidade opcional exposta por estratégias de GLORIA que atuam no momento da
 * venda de cargas no porto (ex.: Contrabando).
 *
 * <p>{@code Partida.executarVendaPorto} consulta o registro de GLORIA por esta
 * interface para oferecer o uso da carta antes de calcular o total da venda. A
 * capacidade é sem estado: o teste de perícia e o bônus aplicado permanecem no
 * orquestrador.</p>
 */
public interface EfeitoVenda {

	/**
	 * Indica se a carta pode ser usada na venda de cargas no contexto informado.
	 *
	 * @param contexto contexto de uso da carta
	 * @return {@code true} quando a carta é elegível para a janela de venda
	 */
	boolean podeUsarNaVenda(ContextoUso contexto);

	/**
	 * Bônus em ouros por carga vendida quando a carta é usada.
	 *
	 * @return bônus por carga (0 quando a carta não concede bônus direto)
	 */
	default int bonusOurosPorCarga() {
		return 0;
	}
}
