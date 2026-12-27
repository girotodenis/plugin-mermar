package com.dsg.nexusmod.mermar.aplicacao.projecao;

import java.util.Objects;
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
import com.dsg.nexusmod.mermar.dominio.projecao.ProjetorVisoes;

/**
 * Implementação de {@link ProjetorVisoes} registrada para descoberta via
 * ServiceLoader ({@code META-INF/services/...ProjetorVisoes}), sendo o ponto
 * que conecta o domínio às projeções da camada de aplicação. É sem estado
 * mutável e thread-safe; cada método apenas delega à projeção especializada
 * preservando chaves JSON, ordem e sigilo. O construtor público sem argumentos
 * é exigido pelo SPI.
 */
public final class ProjetorVisoesAplicacao implements ProjetorVisoes {

	private final ProjecaoTabuleiro projecaoTabuleiro;
	private final ProjecaoVisaoPublica projecaoVisaoPublica;
	private final ProjecaoVisaoPrivada projecaoVisaoPrivada;
	private final ProjecaoVisaoJogador projecaoVisaoJogador;
	private final ProjecaoVisaoPreparacao projecaoVisaoPreparacao;

	/** Construtor exigido pelo ServiceLoader; instancia as projeções padrão. */
	public ProjetorVisoesAplicacao() {
		this(new ProjecaoTabuleiro(), new ProjecaoVisaoPublica(), new ProjecaoVisaoPrivada(),
				new ProjecaoVisaoPreparacao());
	}

	private ProjetorVisoesAplicacao(ProjecaoTabuleiro projecaoTabuleiro,
			ProjecaoVisaoPublica projecaoVisaoPublica, ProjecaoVisaoPrivada projecaoVisaoPrivada,
			ProjecaoVisaoPreparacao projecaoVisaoPreparacao) {
		this.projecaoTabuleiro = Objects.requireNonNull(projecaoTabuleiro,
				"projeção do tabuleiro é obrigatória");
		this.projecaoVisaoPublica = Objects.requireNonNull(projecaoVisaoPublica,
				"projeção da visão pública é obrigatória");
		this.projecaoVisaoPrivada = Objects.requireNonNull(projecaoVisaoPrivada,
				"projeção da visão privada é obrigatória");
		this.projecaoVisaoJogador = new ProjecaoVisaoJogador(projecaoVisaoPublica,
				projecaoVisaoPrivada);
		this.projecaoVisaoPreparacao = Objects.requireNonNull(projecaoVisaoPreparacao,
				"projeção da visão de preparação é obrigatória");
	}

	@Override
	public ObjetoJson tabuleiroPublico(Tabuleiro.AcessoVisao acesso) {
		return projecaoTabuleiro.tabuleiroPublico(acesso);
	}

	@Override
	public VisaoPublica visaoPublica(Partida.AcessoVisao acesso, String jogadorId) {
		return projecaoVisaoPublica.visaoPublica(acesso, jogadorId);
	}

	@Override
	public VisaoPrivada visaoPrivada(Partida.AcessoVisao acesso, String jogadorId) {
		return projecaoVisaoPrivada.visaoPrivada(acesso, jogadorId);
	}

	@Override
	public VisaoJogador visaoJogador(Partida.AcessoVisao acesso, String jogadorId) {
		return projecaoVisaoJogador.visaoJogador(acesso, jogadorId);
	}

	@Override
	public VisaoPreparacao visaoPreparacao(Preparacao.AcessoVisao acesso, String jogadorId) {
		return projecaoVisaoPreparacao.visaoPreparacao(acesso, jogadorId);
	}

	@Override
	public Optional<ObjetoJson> decisaoPendentePreparacao(Preparacao.AcessoVisao acesso,
			String jogadorId) {
		return projecaoVisaoPreparacao.decisaoPendentePreparacao(acesso, jogadorId);
	}

	@Override
	public ListaJson maoDraft(Preparacao.AcessoVisao acesso, String jogadorId) {
		return projecaoVisaoPreparacao.maoDraft(acesso, jogadorId);
	}

	@Override
	public ListaJson reservaDraft(Preparacao.AcessoVisao acesso, String jogadorId) {
		return projecaoVisaoPreparacao.reservaDraft(acesso, jogadorId);
	}

	@Override
	public ListaJson loteCapitaes(Preparacao.AcessoVisao acesso, String jogadorId) {
		return projecaoVisaoPreparacao.loteCapitaes(acesso, jogadorId);
	}

	@Override
	public ListaJson capitaesDisponiveisSucessao(Preparacao.AcessoVisao acesso, String jogadorId) {
		return projecaoVisaoPreparacao.capitaesDisponiveisSucessao(acesso, jogadorId);
	}
}
