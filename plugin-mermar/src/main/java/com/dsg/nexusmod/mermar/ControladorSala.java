package com.dsg.nexusmod.mermar;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloSala;
import com.dsg.nexusmod.mermar.apresentacao.controlador.ControladorPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.rede.AdaptadorPartidaRemota;
import com.dsg.nexusmod.mermar.rede.ClientePartida;
import com.dsg.nexusmod.mermar.rede.ConviteSala;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.mermar.rede.SalaHospedada;
import com.dsg.nexusmod.mermar.rede.SessaoRede;

/**
 * Controller da fatia sala/conexão/preparação. Concentra as operações de rede
 * (hospedar/entrar/pronto/iniciar/reconectar/publicar/sair) e adapta os
 * resultados para modelos de apresentação, mantendo o protocolo e as
 * assinaturas de rede fora da view Swing.
 */
final class ControladorSala implements FonteAtualizacoesPartida {

	record Configuracao(int portaPadrao, int limiteMinimo, int limiteMaximo) {
	}

	record Hospedagem(String nomeSala, List<String> enderecos, int porta, int limiteMinimo, int limiteMaximo,
			boolean intervaloConfirmado) {

		String textoEnderecos() {
			if (enderecos.isEmpty()) {
				return "127.0.0.1:" + porta;
			}
			StringBuilder sb = new StringBuilder();
			for (String endereco : enderecos) {
				if (sb.length() > 0) {
					sb.append(", ");
				}
				sb.append(endereco).append(':').append(porta);
			}
			return sb.toString();
		}
	}

	record EnderecoPublicoApresentacao(String host, int porta, String url) {
		String texto() {
			return url != null && !url.isBlank() ? url : host + ":" + porta;
		}
	}

	record ConviteApresentacao(String host, int porta, String senha, String url) {
	}

	record ConexaoApresentacao(String meuId, boolean ativa, boolean anfitriao, boolean clienteConectado,
			boolean clienteFechado, boolean servidorAtivo, List<String> enderecosLocais, int portaLocal,
			String hostCliente, int portaCliente, String enderecoPublico, boolean publicacaoHabilitada,
			String estadoPublicacao) {
	}

	private final SessaoRede sessao;
	private final ControladorPartida controlador;
	private final Runnable aoLimparCache;
	private final AdaptadorEventosRede adaptador;
	private volatile PublicadorZrokRpc publicadorZrok;
	private volatile Runnable aoMudarPublicacao = () -> {
	};
	private volatile String enderecoZrok;
	private volatile String estadoZrok = "PARADO";

	ControladorSala(SessaoRede sessao, ControladorPartida controlador, Runnable aoLimparCache) {
		this.sessao = Objects.requireNonNull(sessao, "sessão de rede é obrigatória");
		this.controlador = Objects.requireNonNull(controlador, "controller é obrigatório");
		this.aoLimparCache = aoLimparCache == null ? () -> {
		} : aoLimparCache;
		this.adaptador = new AdaptadorEventosRede(sessao.barramento(), sessao::cliente, controlador);
		controlador.atualizarConexao(AdaptadorPartidaRemota.traduzirEstado(sessao.barramento().estadoConexao()), "");
	}

	void definirPublicadorZrok(PublicadorZrokRpc publicador) {
		PublicadorZrokRpc anterior = publicadorZrok;
		if (anterior != null && anterior != publicador) {
			anterior.close();
		}
		publicadorZrok = publicador;
		if (publicador != null) {
			publicador.definirAoMudarDisponibilidade(this::notificarPublicacao);
			if (publicador.disponivel()) {
				notificarPublicacao();
			}
		}
	}

	void definirAoMudarPublicacao(Runnable callback) {
		aoMudarPublicacao = callback == null ? () -> {
		} : callback;
	}

	void verificarPublicacaoZrok() {
		PublicadorZrokRpc publicador = publicadorZrok;
		if (publicador != null) {
			publicador.verificarDisponibilidade();
		}
	}

	private void notificarPublicacao() {
		aoMudarPublicacao.run();
	}

	Configuracao configuracao() {
		return new Configuracao(sessao.configuracao().portaPadrao(),
				sessao.configuracao().limiteMinimoJogadores(), sessao.configuracao().limiteMaximoJogadores());
	}

	Hospedagem hospedar(String nomeSala, String nomeAnfitriao, int porta, int jogadoresTeste,
			ModoCapitaes modoCapitaes, boolean cardDrafting, String senha) throws IOException {
		return hospedar(nomeSala, nomeAnfitriao, porta, jogadoresTeste, modoCapitaes, cardDrafting,
				10, false, senha);
	}

	Hospedagem hospedar(String nomeSala, String nomeAnfitriao, int porta, int jogadoresTeste,
			ModoCapitaes modoCapitaes, boolean cardDrafting, int metaGloria,
			boolean rebaralharEventos, String senha) throws IOException {
		aoLimparCache.run();
		SalaHospedada hospedada = sessao.hospedar(nomeSala, nomeAnfitriao, porta, jogadoresTeste,
				modoCapitaes, cardDrafting, metaGloria, rebaralharEventos, senha);
		registrarIdentidade(nomeAnfitriao);
		return new Hospedagem(hospedada.nomeSala(), hospedada.enderecos(), hospedada.porta(),
				hospedada.limiteMinimo(), hospedada.limiteMaximo(), hospedada.intervaloConfirmado());
	}

	void entrar(String host, int porta, String nome, String senha) throws IOException {
		aoLimparCache.run();
		sessao.entrar(host, porta, nome, senha);
		registrarIdentidade(nome);
	}

	private void registrarIdentidade(String nome) {
		ClientePartida cliente = sessao.cliente();
		if (cliente != null && cliente.idJogador() != null && !cliente.idJogador().isBlank()) {
			controlador.registrarNomeJogador(cliente.idJogador(), nome);
		}
	}

	void marcarPronto(boolean pronto) throws IOException {
		sessao.marcarPronto(pronto);
	}

	void iniciarPartida() throws IOException {
		sessao.iniciarPartida();
	}

	void reconectar() throws IOException {
		sessao.reconectar();
	}

	void sair() throws IOException {
		sessao.sair();
	}

	EnderecoPublicoApresentacao publicarSala() throws Exception {
		return publicarSala(null);
	}

	EnderecoPublicoApresentacao publicarSala(String tokenZrok) throws Exception {
		PublicadorZrokRpc publicador = publicadorZrok;
		if (publicador == null || !publicador.disponivel()) {
			throw new IllegalStateException(
					"Para publicar para internet, instale o plugin-zrok.");
		}
		Integer porta = sessao.portaServidorLocal();
		if (porta == null || porta < 1) {
			throw new IllegalStateException("A sala precisa estar ativa no anfitrião.");
		}
		estadoZrok = "PUBLICANDO";
		try {
			String url = publicador.publicar(porta, tokenZrok);
			enderecoZrok = url;
			estadoZrok = "PUBLICADO";
			return new EnderecoPublicoApresentacao(url, 443, url);
		} catch (Exception e) {
			estadoZrok = "ERRO";
			throw e;
		}
	}

	boolean requerTokenZrok(Throwable erro) {
		Throwable atual = erro;
		while (atual != null) {
			String mensagem = atual.getMessage();
			if (mensagem != null && mensagem.contains(SessaoRede.MENSAGEM_NAO_HABILITADO)) {
				return true;
			}
			atual = atual.getCause();
		}
		return false;
	}

	private static EnderecoPublico aguardar(java.util.concurrent.CompletableFuture<EnderecoPublico> futuro)
			throws Exception {
		try {
			return futuro.get();
		} catch (ExecutionException e) {
			Throwable causa = e.getCause();
			if (causa instanceof Exception excecao) {
				throw excecao;
			}
			if (causa instanceof Error erro) {
				throw erro;
			}
			throw new IOException(causa == null ? "Falha ao publicar a sala" : causa.getMessage(), causa);
		}
	}

	void pararPublicacao() throws Exception {
		PublicadorZrokRpc publicador = publicadorZrok;
		try {
			if (publicador != null) {
				publicador.parar();
			}
		} finally {
			enderecoZrok = null;
			estadoZrok = "PARADO";
			sessao.pararPublicacao();
		}
	}

	String formatarConviteAtual(String senha) {
		EnderecoPublico endereco = sessao.enderecoPublico();
		if (endereco == null) {
			return null;
		}
		return ConviteSala.formatar(endereco, senha);
	}

	ConviteApresentacao converterConvite(String texto) {
		return ConviteSala.parse(texto)
				.map(convite -> new ConviteApresentacao(convite.host(), convite.porta(), convite.senha(),
						convite.url()))
				.orElse(null);
	}

	ConexaoApresentacao conexao() {
		ClientePartida cliente = sessao.cliente();
		boolean servidorAtivo = sessao.anfitriao() && sessao.servidor() != null;
		List<String> enderecos = new ArrayList<>();
		int portaLocal = 0;
		if (servidorAtivo) {
			enderecos.addAll(sessao.servidor().enderecosLocais());
			if (!enderecos.contains("127.0.0.1")) {
				enderecos.add("127.0.0.1");
			}
			portaLocal = sessao.servidor().portaLocal();
		}
		PublicadorZrokRpc publicador = publicadorZrok;
		String enderecoPublico = enderecoZrok;
		String estadoPublicacao = estadoZrok;
		return new ConexaoApresentacao(
				cliente == null ? null : cliente.idJogador(),
				sessao.ativa(),
				sessao.anfitriao(),
				cliente != null && cliente.conectado(),
				cliente != null && cliente.estaFechado(),
				servidorAtivo,
				List.copyOf(enderecos),
				portaLocal,
				cliente == null ? null : cliente.host(),
				cliente == null ? 0 : cliente.porta(),
				enderecoPublico,
				publicador != null && publicador.disponivel(),
				estadoPublicacao);
	}

	boolean ativa() {
		return sessao.ativa();
	}

	boolean anfitriao() {
		return sessao.anfitriao();
	}

	String meuId() {
		ClientePartida cliente = sessao.cliente();
		return cliente == null ? null : cliente.idJogador();
	}

	boolean clienteConectado() {
		ClientePartida cliente = sessao.cliente();
		return cliente != null && cliente.conectado();
	}

	boolean clienteFechado() {
		ClientePartida cliente = sessao.cliente();
		return cliente != null && cliente.estaFechado();
	}

	boolean temPublicacaoHabilitada() {
		return sessao.publicacaoHabilitada();
	}

	String estadoPublicacao() {
		return sessao.estadoPublicacao() == null ? "PARADO" : sessao.estadoPublicacao().name();
	}

	String enderecoPublicoTexto() {
		EnderecoPublico publico = sessao.enderecoPublico();
		return publico == null ? null : publico.texto();
	}

	void limparAtualizacaoSala() {
		controlador.limparCache();
	}

	ModeloSala salaAtual() {
		return controlador.salaAtual();
	}

	ModeloPartida partidaAtual() {
		return controlador.modeloAtual();
	}

	@Override
	public Assinatura assinar(OuvinteTelaPartida ouvinte) {
		return controlador.assinar(ouvinte);
	}

	void encerrar() {
		adaptador.cancelar();
		PublicadorZrokRpc publicador = publicadorZrok;
		publicadorZrok = null;
		if (publicador != null) {
			publicador.close();
		}
	}
}
