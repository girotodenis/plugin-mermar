package com.dsg.nexusmod.mermar.dominio.efeito.especialista;

import com.dsg.nexusmod.mermar.dominio.Especialista;
import com.dsg.nexusmod.mermar.dominio.TipoEspecialista;

/**
 * Especialista "Comissário de bordo" ({@code COMISSARIO_DE_BORDO},
 * CARTA-GLORIA-55 e 56): recebe {@code +2} ouros extras ao vender mercadorias
 * no porto (uma vez por operação de venda, não por carga) e é imune a todas as
 * cartas de glória que afetam negativamente sua carga ou seu ouro (ex.:
 * {@code Malandragem}; D-46).
 *
 * <p>O bônus é declarado por {@link EfeitoVendaEspecialista} e consultado uma
 * vez por venda em {@code Partida.executarVendaPorto}, sem acumular entre
 * cópias do mesmo tipo. A imunidade genérica é declarada por
 * {@link ImunidadeGloriaCargaOuroEspecialista}, reconhecendo qualquer carta de
 * glória classificada com {@code EfeitoGloriaNegativoCargaOuro}; implementa
 * também {@link ImunidadeMalandragemEspecialista} por compatibilidade com o
 * fluxo histórico. Estratégia sem estado e sem parâmetros.</p>
 */
public enum ComissarioDeBordo implements EfeitoVendaEspecialista, ImunidadeMalandragemEspecialista,
		ImunidadeGloriaCargaOuroEspecialista {
	INSTANCIA;

	/** Bônus em ouros concedido por operação de venda no porto. */
	public static final int BONUS_POR_VENDA = 2;

	/** Rótulo legível do especialista exibido em mensagens e imunidades. */
	public static final String ROTULO = "Comissário de bordo";

	@Override
	public int bonusVenda(ContextoEspecialista contexto, String jogadorId, Especialista especialista) {
		return especialista != null && especialista.efeitoProvisorioAplicavel() ? BONUS_POR_VENDA : 0;
	}

	@Override
	public String rotuloVenda() {
		return ROTULO;
	}

	@Override
	public String rotuloImunidade() {
		return ROTULO;
	}

	/**
	 * Indica o tipo de especialista desta estratégia.
	 *
	 * @return tipo de especialista registrado
	 */
	public static TipoEspecialista tipo() {
		return TipoEspecialista.COMISSARIO_DE_BORDO;
	}
}
