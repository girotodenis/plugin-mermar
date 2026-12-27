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

	ObjetoJson tabuleiroPublico(Tabuleiro.AcessoVisao acesso);

	VisaoPublica visaoPublica(Partida.AcessoVisao acesso, String jogadorId);

	VisaoPrivada visaoPrivada(Partida.AcessoVisao acesso, String jogadorId);

	VisaoJogador visaoJogador(Partida.AcessoVisao acesso, String jogadorId);

	VisaoPreparacao visaoPreparacao(Preparacao.AcessoVisao acesso, String jogadorId);

	Optional<ObjetoJson> decisaoPendentePreparacao(Preparacao.AcessoVisao acesso, String jogadorId);

	ListaJson maoDraft(Preparacao.AcessoVisao acesso, String jogadorId);

	ListaJson reservaDraft(Preparacao.AcessoVisao acesso, String jogadorId);

	ListaJson loteCapitaes(Preparacao.AcessoVisao acesso, String jogadorId);

	ListaJson capitaesDisponiveisSucessao(Preparacao.AcessoVisao acesso, String jogadorId);

	// Sobrecargas tipadas (D-022): delegam às assinaturas String presas às
	// fachadas existentes, mantendo o SPI compatível.
	default VisaoPublica visaoPublica(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		return visaoPublica(acesso, jogadorId.value());
	}

	default VisaoPrivada visaoPrivada(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		return visaoPrivada(acesso, jogadorId.value());
	}

	default VisaoJogador visaoJogador(Partida.AcessoVisao acesso, JogadorId jogadorId) {
		return visaoJogador(acesso, jogadorId.value());
	}

	default VisaoPreparacao visaoPreparacao(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return visaoPreparacao(acesso, jogadorId.value());
	}

	default Optional<ObjetoJson> decisaoPendentePreparacao(Preparacao.AcessoVisao acesso,
			JogadorId jogadorId) {
		return decisaoPendentePreparacao(acesso, jogadorId.value());
	}

	default ListaJson maoDraft(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return maoDraft(acesso, jogadorId.value());
	}

	default ListaJson reservaDraft(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return reservaDraft(acesso, jogadorId.value());
	}

	default ListaJson loteCapitaes(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return loteCapitaes(acesso, jogadorId.value());
	}

	default ListaJson capitaesDisponiveisSucessao(Preparacao.AcessoVisao acesso, JogadorId jogadorId) {
		return capitaesDisponiveisSucessao(acesso, jogadorId.value());
	}
}
