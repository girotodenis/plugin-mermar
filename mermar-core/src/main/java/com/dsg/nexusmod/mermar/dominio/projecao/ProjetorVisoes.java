package com.dsg.nexusmod.mermar.dominio.projecao;

import java.util.Optional;

import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.Tabuleiro;
import com.dsg.nexusmod.mermar.dominio.VisaoJogador;
import com.dsg.nexusmod.mermar.dominio.VisaoPreparacao;
import com.dsg.nexusmod.mermar.dominio.VisaoPrivada;
import com.dsg.nexusmod.mermar.dominio.VisaoPublica;
import com.dsg.nexusmod.mermar.dominio.json.ListaJson;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.valor.JogadorId;

/**
 * SPI de projeção das visões e snapshots consumidos pela borda da aplicação.
 * O domínio expõe apenas leituras ({@link Tabuleiro.AcessoVisao} e
 * {@link Partida.AcessoVisao}) e delega a montagem do JSON à implementação
 * descoberta via {@link Projecoes}.
 */
public interface ProjetorVisoes {

	/**
	 * Projeta o tabuleiro público (mapa, portos, zonas, posições visíveis e
	 * estado público) em um documento JSON.
	 *
	 * @param acesso leitura autorizada do tabuleiro
	 * @return objeto JSON imutável do tabuleiro público
	 */
	ObjetoJson tabuleiroPublico(Tabuleiro.AcessoVisao acesso);

	/**
	 * Projeta a visão pública da partida para a borda.
	 *
	 * @param acesso leitura autorizada da partida
	 * @param jogadorId identificador do jogador solicitante
	 * @return visão pública da partida
	 */
	VisaoPublica visaoPublica(Partida.AcessoVisao acesso, String jogadorId);

	/**
	 * Projeta a visão privada (inventário, rumores secretos, danos e tripulação)
	 * da partida; a autorização do jogador é responsabilidade do agregado.
	 *
	 * @param acesso leitura autorizada da partida
	 * @param jogadorId identificador do jogador dono da visão
	 * @return visão privada do jogador
	 */
	VisaoPrivada visaoPrivada(Partida.AcessoVisao acesso, String jogadorId);

	/**
	 * Projeta a visão individual do jogador (pública + privada + ações
	 * disponíveis).
	 *
	 * @param acesso leitura autorizada da partida
	 * @param jogadorId identificador do jogador
	 * @return visão individual do jogador
	 */
	VisaoJogador visaoJogador(Partida.AcessoVisao acesso, String jogadorId);

	/**
	 * Projeta o estado da preparação para um jogador.
	 *
	 * @param acesso leitura autorizada da preparação
	 * @param jogadorId identificador do jogador
	 * @return visão da preparação
	 */
	VisaoPreparacao visaoPreparacao(Preparacao.AcessoVisao acesso, String jogadorId);

	/**
	 * Consulta a decisão pendente da preparação para o jogador, quando existir.
	 *
	 * @param acesso leitura autorizada da preparação
	 * @param jogadorId identificador do jogador
	 * @return documento JSON da decisão pendente, ou vazio
	 */
	Optional<ObjetoJson> decisaoPendentePreparacao(Preparacao.AcessoVisao acesso, String jogadorId);

	/**
	 * Lista a mão atual de capitães do draft do jogador.
	 *
	 * @param acesso leitura autorizada da preparação
	 * @param jogadorId identificador do jogador
	 * @return lista JSON imutável com os capitães da mão
	 */
	ListaJson maoDraft(Preparacao.AcessoVisao acesso, String jogadorId);

	/**
	 * Lista os capitães já reservados pelo jogador no draft.
	 *
	 * @param acesso leitura autorizada da preparação
	 * @param jogadorId identificador do jogador
	 * @return lista JSON imutável com a reserva do draft
	 */
	ListaJson reservaDraft(Preparacao.AcessoVisao acesso, String jogadorId);

	/**
	 * Lista o lote de capitães atribuído ao jogador no modo de lotes.
	 *
	 * @param acesso leitura autorizada da preparação
	 * @param jogadorId identificador do jogador
	 * @return lista JSON imutável com o lote do jogador
	 */
	ListaJson loteCapitaes(Preparacao.AcessoVisao acesso, String jogadorId);

	/**
	 * Lista os capitães ainda disponíveis para sucessão do jogador.
	 *
	 * @param acesso leitura autorizada da preparação
	 * @param jogadorId identificador do jogador
	 * @return lista JSON imutável com os capitães disponíveis para sucessão
	 */
	ListaJson capitaesDisponiveisSucessao(Preparacao.AcessoVisao acesso, String jogadorId);

	// Sobrecargas tipadas (D-022): delegam às assinaturas String presas às
	// fachadas existentes, mantendo o SPI compatível.
	/** Sobrecarga tipada de {@link #visaoPublica(Partida.AcessoVisao, String)}. */
	default VisaoPublica visaoPublica(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		return visaoPublica(acesso, jogadorId.value());
	}

	/** Sobrecarga tipada de {@link #visaoPrivada(Partida.AcessoVisao, String)}. */
	default VisaoPrivada visaoPrivada(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		return visaoPrivada(acesso, jogadorId.value());
	}

	/** Sobrecarga tipada de {@link #visaoJogador(Partida.AcessoVisao, String)}. */
	default VisaoJogador visaoJogador(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		return visaoJogador(acesso, jogadorId.value());
	}

	/** Sobrecarga tipada de {@link #visaoPreparacao(Preparacao.AcessoVisao, String)}. */
	default VisaoPreparacao visaoPreparacao(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return visaoPreparacao(acesso, jogadorId.value());
	}

	/** Sobrecarga tipada de {@link #decisaoPendentePreparacao(Preparacao.AcessoVisao, String)}. */
	default Optional<ObjetoJson> decisaoPendentePreparacao(Preparacao.AcessoVisao acesso,
			JogadorId jogadorId) {
		return decisaoPendentePreparacao(acesso, jogadorId.value());
	}

	/** Sobrecarga tipada de {@link #maoDraft(Preparacao.AcessoVisao, String)}. */
	default ListaJson maoDraft(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return maoDraft(acesso, jogadorId.value());
	}

	/** Sobrecarga tipada de {@link #reservaDraft(Preparacao.AcessoVisao, String)}. */
	default ListaJson reservaDraft(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return reservaDraft(acesso, jogadorId.value());
	}

	/** Sobrecarga tipada de {@link #loteCapitaes(Preparacao.AcessoVisao, String)}. */
	default ListaJson loteCapitaes(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return loteCapitaes(acesso, jogadorId.value());
	}

	/** Sobrecarga tipada de {@link #capitaesDisponiveisSucessao(Preparacao.AcessoVisao, String)}. */
	default ListaJson capitaesDisponiveisSucessao(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return capitaesDisponiveisSucessao(acesso, jogadorId.value());
	}
}
