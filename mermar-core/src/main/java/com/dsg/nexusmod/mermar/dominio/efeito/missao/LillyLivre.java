package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Lilly livre" ({@code LILLY_LIVRE}): resgate em combate de
 * tripulação em P15.
 *
 * <p>Estratégia sem estado e sem hooks próprios. Venceu o combate de
 * tripulação, a missão é concluída pela máquina genérica de
 * {@code COMBATE_TRIPULACAO} e paga 15 ouros do catálogo. Rodadas de combate
 * e detalhes de fuga permanecem pendências de catálogo.</p>
 */
public enum LillyLivre implements EfeitoMissao {
	INSTANCIA;
}
