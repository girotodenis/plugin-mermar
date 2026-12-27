package com.dsg.nexusmod.mermar.aplicacao.porta;

import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;

/**
 * Contrato de atualização da porta de partida. Toda visão entregue é
 * autorizada exclusivamente para o destinatário autenticado da porta; nenhuma
 * assinatura recebe dados privados de outro jogador.
 *
 * <p>Os callbacks são entregues na thread do {@code Executor} injetado no
 * distribuidor, em ordem por assinatura. Implementações devem ser rápidas e
 * não lançar exceções; falhas são isoladas pelo distribuidor.</p>
 */
public interface OuvintePartida {

	/** Nova visão autorizada do destinatário, com snapshot de sala opcional. */
	default void aoReceberVisao(VisaoJogador visao, SalaSnapshot sala) {
	}

	/** Resultado do comando enviado pelo destinatário. */
	default void aoReceberResultado(ResultadoJogo resultado) {
	}

	/** Erro tipado de protocolo/regra. */
	default void aoReceberErro(ErroJogo erro) {
	}

	/** Mudança do estado de conexão lógico da porta. */
	default void aoMudarConexao(EstadoConexao estado, String detalhe) {
	}
}
