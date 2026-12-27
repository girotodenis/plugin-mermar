package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.RegistroEfeitos;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Estratégia de resolução de uma carta EVENTO.
 *
 * <p>Implementada por enums sem estado (instância única {@code INSTANCIA})
 * registrados em {@code RegistroEfeitos.PADRAO.evento()} pelos códigos de
 * {@code EfeitoCarta} da família EVENTO/NPC_ENTRADA. A estratégia valida os
 * dados da carta ({@link Evento}) e delega ao {@link ContextoEfeitoEvento} toda
 * a leitura e mutação do agregado (guerras, portos, recompensas, baralhos,
 * NPCs).</p>
 *
 * <p>O resultado {@code ResultadoEfeito} distingue três situações: aplicado,
 * placeholder bloqueado (dados insuficientes para aplicar) e não aplicado por
 * pré-condição/estoque. Cartas não confirmadas no catálogo permanecem
 * bloqueadas; os dados provisórios da carta são tratados pelo fluxo externo.</p>
 */
public interface EfeitoEvento extends RegistroEfeitos.EstrategiaEfeito {

	/**
	 * Aplica o efeito da carta de evento no contexto informado.
	 *
	 * @param contexto contrato de leitura e mutação do estado da partida
	 * @param evento   carta de evento resolvida (parâmetros, local e entrada de NPC)
	 * @return resultado indicando se foi aplicado, se ficou bloqueado por
	 *         placeholder e o detalhe textual da resolução
	 */
	ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento);
}
