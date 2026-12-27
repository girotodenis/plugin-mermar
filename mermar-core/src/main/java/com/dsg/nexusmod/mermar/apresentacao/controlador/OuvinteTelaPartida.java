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

	/**
	 * Notifica um novo snapshot autorizado de partida.
	 *
	 * @param modelo snapshot atualizado do jogador
	 */
	default void aoAtualizarPartida(ModeloPartida modelo) {
	}

	/**
	 * Notifica um novo estado de sala/conexão/partida.
	 *
	 * @param sala modelo de sala atualizado
	 */
	default void aoAtualizarSala(ModeloSala sala) {
	}

	/**
	 * Notifica o resultado tipado de um comando/evento.
	 *
	 * @param resultado resultado recebido
	 */
	default void aoReceberResultado(ModeloResultado resultado) {
	}

	/**
	 * Notifica um erro de comando/transporte.
	 *
	 * @param erro erro recebido
	 */
	default void aoReceberErro(ErroJogo erro) {
	}

	/**
	 * Notifica mudança no estado da conexão.
	 *
	 * @param estado  novo estado de conexão
	 * @param detalhe texto explicativo (pode ser vazio)
	 */
	default void aoMudarConexao(EstadoConexao estado, String detalhe) {
	}
}
