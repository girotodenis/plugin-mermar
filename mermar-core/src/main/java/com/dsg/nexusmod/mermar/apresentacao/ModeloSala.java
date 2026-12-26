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

	public ModeloSala {
		conexao = conexao == null ? EstadoConexao.DESCONECTADO : conexao;
		detalhe = detalhe == null ? "" : detalhe;
	}

	public static ModeloSala vazia() {
		return new ModeloSala(null, EstadoConexao.DESCONECTADO, "", false, null);
	}

	public ModeloSala comSnapshot(SalaSnapshot novo) {
		return new ModeloSala(Objects.requireNonNull(novo, "snapshot é obrigatório"), conexao, detalhe,
				partidaIniciada, partida);
	}

	public ModeloSala comConexao(EstadoConexao nova, String novoDetalhe) {
		return new ModeloSala(snapshot, nova, novoDetalhe, partidaIniciada, partida);
	}

	public ModeloSala comPartida(ModeloPartida modelo, boolean iniciada) {
		return new ModeloSala(snapshot, conexao, detalhe, iniciada, modelo);
	}

	public boolean temSala() {
		return snapshot != null;
	}

	public SalaSnapshot.Participante participante(String jogadorId) {
		return snapshot == null ? null : snapshot.participante(jogadorId);
	}
}
