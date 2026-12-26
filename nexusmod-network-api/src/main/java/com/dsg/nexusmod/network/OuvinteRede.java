package com.dsg.nexusmod.network;

/**
 * Ouvinte de eventos de uma sessão de rede. As chamadas ocorrem no executor
 * do provedor/consumidor, nunca sob locks internos da sessão.
 */
public interface OuvinteRede {

	default void aoCriarSala(EstadoSalaRede sala) {
	}

	default void aoAtualizarSala(EstadoSalaRede sala) {
	}

	default void aoJogadorEntrou(JogadorRede jogador) {
	}

	default void aoJogadorSaiu(JogadorRede jogador) {
	}

	default void aoReceberMensagem(MensagemRecebida mensagem) {
	}

	default void aoMudarConexao(EstadoConexaoRede estado, String detalhe) {
	}

	default void aoFalhar(ErroRede erro) {
	}
}
