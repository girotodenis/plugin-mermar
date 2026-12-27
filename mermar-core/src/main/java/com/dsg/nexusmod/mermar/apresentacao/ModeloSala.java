package com.dsg.nexusmod.mermar.apresentacao;

import java.util.Objects;

import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;

/**
 * Modelo neutro da sala/conexão para a tela de sala e o cabeçalho. Contém
 * apenas o snapshot público da sala e dados de conexão; tokens e estado
 * privado dos participantes ficam fora do modelo.
 */
public record ModeloSala(SalaSnapshot snapshot, EstadoConexao conexao, String detalhe,
		boolean partidaIniciada, ModeloPartida partida) {

	/**
	 * Normaliza conexão e detalhe nulos para {@link EstadoConexao#DESCONECTADO}
	 * e string vazia.
	 */
	public ModeloSala {
		conexao = conexao == null ? EstadoConexao.DESCONECTADO : conexao;
		detalhe = detalhe == null ? "" : detalhe;
	}

	/**
	 * @return modelo vazio: sem snapshot, desconectado, sem partida e sem
	 *         detalhe
	 */
	public static ModeloSala vazia() {
		return new ModeloSala(null, EstadoConexao.DESCONECTADO, "", false, null);
	}

	/**
	 * Retorna uma cópia com o snapshot público atualizado, preservando conexão,
	 * detalhe e estado da partida.
	 *
	 * @param novo snapshot público da sala
	 * @return novo modelo com o snapshot informado
	 * @throws NullPointerException se {@code novo} for {@code null}
	 */
	public ModeloSala comSnapshot(SalaSnapshot novo) {
		return new ModeloSala(Objects.requireNonNull(novo, "snapshot é obrigatório"), conexao, detalhe,
				partidaIniciada, partida);
	}

	/**
	 * Retorna uma cópia com o estado de conexão e o detalhe atualizados,
	 * preservando snapshot e partida. Estado nulo vira desconectado e detalhe
	 * nulo vira vazio.
	 *
	 * @param nova        novo estado de conexão
	 * @param novoDetalhe detalhe textual da conexão
	 * @return novo modelo com a conexão atualizada
	 */
	public ModeloSala comConexao(EstadoConexao nova, String novoDetalhe) {
		return new ModeloSala(snapshot, nova, novoDetalhe, partidaIniciada, partida);
	}

	/**
	 * Retorna uma cópia com o modelo de partida e o indicador de início
	 * atualizados, preservando snapshot, conexão e detalhe.
	 *
	 * @param modelo   snapshot de partida autorizado
	 * @param iniciada {@code true} quando a partida já foi iniciada
	 * @return novo modelo com a partida atualizada
	 */
	public ModeloSala comPartida(ModeloPartida modelo, boolean iniciada) {
		return new ModeloSala(snapshot, conexao, detalhe, iniciada, modelo);
	}

	/**
	 * @return {@code true} quando há snapshot de sala carregado
	 */
	public boolean temSala() {
		return snapshot != null;
	}

	/**
	 * @param jogadorId id do jogador consultado
	 * @return participante correspondente ou {@code null} quando não há sala ou
	 *         o jogador não pertence à sala
	 */
	public SalaSnapshot.Participante participante(String jogadorId) {
		return snapshot == null ? null : snapshot.participante(jogadorId);
	}
}
