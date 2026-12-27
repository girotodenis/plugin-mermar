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
}
