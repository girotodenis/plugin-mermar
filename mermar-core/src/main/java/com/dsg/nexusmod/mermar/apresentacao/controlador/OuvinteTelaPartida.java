package com.dsg.nexusmod.mermar.apresentacao.controlador;

import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ModeloSala;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;

/**
 * Callbacks de atualização entregues às telas por um controller. Todo modelo
 * entregue é autorizado apenas para o jogador daquela tela.
 */
public interface OuvinteTelaPartida {

	default void aoAtualizarPartida(ModeloPartida modelo) {
	}

	default void aoAtualizarSala(ModeloSala sala) {
	}

	default void aoReceberResultado(ModeloResultado resultado) {
	}

	default void aoReceberErro(ErroJogo erro) {
	}

	default void aoMudarConexao(EstadoConexao estado, String detalhe) {
	}
}
