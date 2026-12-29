package com.dsg.nexusmod.mermar.dominio.efeito.evento;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.EntradaNpc;
import com.dsg.nexusmod.mermar.dominio.Evento;
import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoEvento;
import com.dsg.nexusmod.mermar.dominio.efeito.ResultadoEfeito;

/**
 * Carta EVENTO {@code NPC_ENTRADA}: entrada programada de um capitão NPC.
 *
 * <p>Valida os dados de entrada ({@code EntradaNpc} da carta) e agenda a
 * colocação do NPC para o fim da rodada indicada em {@code rodada}; quando
 * {@code rodada <= 0} (valor provisório das cartas oficiais), agenda para o fim
 * da rodada atual. A entrada efetiva ocorre no fluxo externo de finalização de
 * rodada, substituindo o NPC ativo da mesma chave e empilhando o anterior. Se a
 * carta não tiver dados de entrada confirmados, retorna
 * {@code placeholderBloqueado=true}; se a zona estiver em branco ou não
 * confirmada no tabuleiro, retorna não aplicado. Estratégia sem estado.</p>
 */
public enum NpcEntrada implements EfeitoEvento {
	INSTANCIA;

	/**
	 * Agenda a entrada do NPC da carta.
	 *
	 * @param contexto contrato de estado da partida
	 * @param evento   carta de NPC com a entrada estruturada
	 * @return resultado não aplicado (ou placeholder bloqueado) em caso de dados
	 *         ausentes/inconsistentes; caso contrário, aplicado com a rodada de
	 *         entrada e a zona no detalhe
	 */
	@Override
	public ResultadoEfeito aplicar(ContextoEfeitoEvento contexto, Evento evento) {
		Optional<EntradaNpc> entradaOpt = evento.entradaNpc();
		if (entradaOpt.isEmpty()) {
			return new ResultadoEfeito(false, true,
					"Carta de NPC " + evento.id() + " sem dados de entrada confirmados");
		}
		EntradaNpc entrada = entradaOpt.get();
		if (entrada.zonaId().isBlank()) {
			return new ResultadoEfeito(false, false,
					"Carta de NPC " + evento.id() + " sem zona de entrada");
		}
		if (contexto.zonaNaoConfirmadaNoTabuleiro(entrada.zonaId())) {
			return new ResultadoEfeito(false, false,
					"Zona de entrada do NPC não confirmada no tabuleiro: " + entrada.zonaId());
		}
		int rodadaEntrada = entrada.rodada() <= 0 ? contexto.rodadaAtual() : entrada.rodada();
		contexto.agendarEntradaNpc(rodadaEntrada, entrada);
		return new ResultadoEfeito(true, false,
				"NPC " + entrada.id() + " agendado para o final da rodada " + rodadaEntrada
						+ " em " + entrada.zonaId());
	}
}
