package com.dsg.nexusmod.mermar.dominio.efeito.missao;

import com.dsg.nexusmod.mermar.dominio.efeito.EfeitoMissao;

/**
 * Missão "Caçado" ({@code CACADO}): transporte de passageiro de Tortuga (P04)
 * a Trinidad (P16).
 *
 * <p>Estratégia sem estado e sem hooks próprios: o agregado aplica a conclusão
 * genérica de {@code TRANSPORTE_ENTRE_PORTOS} (reivindicação em P04 com
 * Influência; conclusão em P16 pagando os 15 ouros do catálogo). A prioridade
 * de caça pirata e o novo NPC pirata descritos no texto permanecem pendências
 * de catálogo ({@code npc-criado,se-ja-em-jogo,momento-colocacao}).</p>
 */
public enum Cacado implements EfeitoMissao {
	INSTANCIA;
}
