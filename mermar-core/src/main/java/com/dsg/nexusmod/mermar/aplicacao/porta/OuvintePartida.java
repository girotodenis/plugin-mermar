package com.dsg.nexusmod.mermar.aplicacao.porta;

import com.dsg.nexusmod.mermar.aplicacao.ResultadoJogo;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;

/**
 * Contrato de atualização da porta de partida. Toda visão entregue é
 * autorizada exclusivamente para o destinatário autenticado da porta; nenhuma
 * assinatura recebe dados privados de outro jogador.
 */
public interface OuvintePartida {

	default void aoReceberVisao(VisaoJogador visao, SalaSnapshot sala) {
	}

	default void aoReceberResultado(ResultadoJogo resultado) {
	}

	default void aoReceberErro(ErroJogo erro) {
	}

	default void aoMudarConexao(EstadoConexao estado, String detalhe) {
	}
}
