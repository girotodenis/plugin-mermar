package com.dsg.nexusmod.network.provedor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.EstadoPublicacao;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.JogadorRede;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.SessaoRede;

/** Sessão anfitriã: representa o jogador anfitrião local e a sala por ele criada. */
final class SessaoAnfitriaRede implements SessaoRede {

	private final String id;
	private final String salaId;
	private final OpcoesSala opcoes;
	private final Executor executor;
	private final ProvedorRedeTcp provedor;
	private final TunelPublico tunelPublico;
	private final Object ouvintesLock = new Object();
	private final List<Inscricao> ouvintes = new CopyOnWriteArrayList<>();
	private final List<java.util.function.Consumer<OuvinteRede>> pendentes = new ArrayList<>();
	private final AtomicBoolean fechada = new AtomicBoolean();
	private volatile SalaServidorRede servidor;
	private volatile EstadoConexaoRede estadoConexao = EstadoConexaoRede.CONECTADO;

	SessaoAnfitriaRede(String id, String salaId, OpcoesSala opcoes, Executor executor, ProvedorRedeTcp provedor,
			TunelPublico tunelPublico) {
		this.id = Objects.requireNonNull(id, "id da sessão é obrigatório");
		this.salaId = Objects.requireNonNull(salaId, "id da sala é obrigatório");
		this.opcoes = Objects.requireNonNull(opcoes, "opções são obrigatórias");
		this.executor = Objects.requireNonNull(executor, "executor é obrigatório");
		this.provedor = Objects.requireNonNull(provedor, "provedor é obrigatório");
		this.tunelPublico = Objects.requireNonNull(tunelPublico, "túnel público é obrigatório");
	}

	void anexarServidor(SalaServidorRede servidor) {
		this.servidor = Objects.requireNonNull(servidor, "servidor é obrigatório");
	}

	private SalaServidorRede servidor() throws FalhaRedeException {
		SalaServidorRede atual = servidor;
		if (atual == null) {
			throw new FalhaRedeException(FalhaRedeException.ERRO_INTERNO, "Sala não foi inicializada");
		}
		return atual;
	}

	@Override
	public String id() {
		return id;
	}

	@Override
	public String idJogador() {
		return servidor == null ? "J1" : servidor.anfitriaoId();
	}

	@Override
	public String idSala() {
		return salaId;
	}

	@Override
	public boolean anfitriao() {
		return true;
	}

	@Override
	public boolean conectada() {
		return !fechada.get() && estadoConexao == EstadoConexaoRede.CONECTADO;
	}

	@Override
	public EstadoConexaoRede estadoConexao() {
		return estadoConexao;
	}

	@Override
	public Optional<EstadoSalaRede> sala() {
		SalaServidorRede atual = servidor;
		return atual == null || fechada.get() ? Optional.empty() : Optional.of(atual.estado());
	}

	@Override
	public List<String> enderecosLocais() {
		SalaServidorRede atual = servidor;
		return atual == null ? List.of() : atual.enderecosLocais();
	}

	@Override
	public int portaLocal() {
		SalaServidorRede atual = servidor;
		return atual == null ? 0 : atual.portaLocal();
	}

	@Override
	public AssinaturaRede assinar(OuvinteRede ouvinte) {
		Objects.requireNonNull(ouvinte, "ouvinte é obrigatório");
		Inscricao inscricao = new Inscricao(ouvinte);
		List<java.util.function.Consumer<OuvinteRede>> aEntregar;
		synchronized (ouvintesLock) {
			ouvintes.add(inscricao);
			aEntregar = new ArrayList<>(pendentes);
			pendentes.clear();
		}
		SalaServidorRede atual = servidor;
		EstadoSalaRede estado = atual == null ? null : atual.estado();
		EstadoConexaoRede conexao = estadoConexao;
		executor.execute(() -> {
			if (!inscricao.ativa()) {
				return;
			}
			for (java.util.function.Consumer<OuvinteRede> acao : aEntregar) {
				try {
					acao.accept(ouvinte);
				} catch (RuntimeException ignored) {
				}
			}
			try {
				if (estado != null) {
					if (estado.iniciada()) {
						ouvinte.aoAtualizarSala(estado);
					} else {
						ouvinte.aoCriarSala(estado);
					}
				}
				ouvinte.aoMudarConexao(conexao, "");
			} catch (RuntimeException ignored) {
			}
		});
		return inscricao;
	}

	@Override
	public void marcarPronto(boolean pronto) throws FalhaRedeException {
		exigirAberta();
		servidor().marcarProntoAnfitriao(pronto);
	}

	@Override
	public void iniciar() throws FalhaRedeException {
		exigirAberta();
		servidor().iniciarPartidaAnfitriao();
	}

	@Override
	public void enviar(MensagemRede mensagem) throws FalhaRedeException {
		exigirAberta();
		servidor().enviarDoAnfitriao(mensagem);
	}

	@Override
	public void enviarPara(String idJogadorDestino, MensagemRede mensagem) throws FalhaRedeException {
		exigirAberta();
		if (idJogadorDestino == null || idJogadorDestino.isBlank()) {
			throw new FalhaRedeException(FalhaRedeException.IDENTIDADE_INVALIDA, "Destinatário é obrigatório");
		}
		servidor().enviarDoAnfitriaoPara(idJogadorDestino.trim(), mensagem);
	}

	@Override
	public void desconectar() throws FalhaRedeException {
		throw new FalhaRedeException(FalhaRedeException.OPERACAO_NAO_SUPORTADA,
				"A sessão anfitriã não pode desconectar sem encerrar a sala");
	}

	@Override
	public void reconectar() throws FalhaRedeException {
		exigirAberta();
		estadoConexao = EstadoConexaoRede.CONECTADO;
		disparar(ouvinte -> ouvinte.aoMudarConexao(EstadoConexaoRede.CONECTADO, "Sessão do anfitrião ativa"));
	}

	@Override
	public void sair() throws FalhaRedeException {
		if (!fechada.compareAndSet(false, true)) {
			return;
		}
		estadoConexao = EstadoConexaoRede.DESCONECTADO;
		tunelPublico.parar();
		servidor().close();
		disparar(ouvinte -> ouvinte.aoMudarConexao(EstadoConexaoRede.DESCONECTADO, "Sala encerrada"));
	}

	@Override
	public void fechar() {
		try {
			sair();
		} catch (FalhaRedeException ignored) {
			fechada.set(true);
			estadoConexao = EstadoConexaoRede.DESCONECTADO;
		}
		for (Inscricao inscricao : ouvintes) {
			inscricao.cancelar();
		}
	}

	@Override
	public CompletableFuture<EnderecoPublico> publicar(String token) {
		if (fechada.get()) {
			return CompletableFuture.failedFuture(
					new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "Sala encerrada"));
		}
		if (!provedor.capacidadesContem(CapacidadeRede.PUBLICACAO_INTERNET)) {
			return CompletableFuture.failedFuture(
					new FalhaRedeException(FalhaRedeException.OPERACAO_NAO_SUPORTADA,
							"Publicação para internet não está habilitada no provedor"));
		}
		SalaServidorRede atual = servidor;
		if (atual == null) {
			return CompletableFuture.failedFuture(
					new FalhaRedeException(FalhaRedeException.ERRO_INTERNO, "Sala não foi inicializada"));
		}
		ConfiguracaoPublicacao configuracao = provedor.configuracao().publicacao();
		ConfiguracaoPublicacao efetiva = token == null || token.isBlank() ? configuracao
				: configuracao.comToken(token);
		if (!efetiva.habilitada()) {
			return CompletableFuture.failedFuture(
					new FalhaRedeException(FalhaRedeException.OPERACAO_NAO_SUPORTADA,
							"Publicação para internet está desabilitada na configuração"));
		}
		return tunelPublico.publicar(atual.portaLocal(), efetiva);
	}

	@Override
	public void pararPublicacao() {
		tunelPublico.parar();
	}

	@Override
	public EnderecoPublico enderecoPublico() {
		return tunelPublico.endereco();
	}

	@Override
	public EstadoPublicacao estadoPublicacao() {
		TunelPublico.Estado estado = tunelPublico.estado();
		return estado == null ? EstadoPublicacao.PARADO : EstadoPublicacao.valueOf(estado.name());
	}

	void receberAtualizacao(EstadoSalaRede estado) {
		disparar(ouvinte -> ouvinte.aoAtualizarSala(estado));
	}

	void receberJogadorEntrou(JogadorRede jogador) {
		disparar(ouvinte -> ouvinte.aoJogadorEntrou(jogador));
	}

	void receberJogadorSaiu(JogadorRede jogador) {
		disparar(ouvinte -> ouvinte.aoJogadorSaiu(jogador));
	}

	void receberMensagem(String remetenteId, MensagemRede mensagem) {
		com.dsg.nexusmod.network.MensagemRecebida recebida = new com.dsg.nexusmod.network.MensagemRecebida(
				remetenteId, mensagem);
		disparar(ouvinte -> ouvinte.aoReceberMensagem(recebida));
	}

	private void exigirAberta() throws FalhaRedeException {
		if (fechada.get()) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "Sessão encerrada");
		}
	}

	private void disparar(java.util.function.Consumer<OuvinteRede> acao) {
		List<Inscricao> ativos;
		synchronized (ouvintesLock) {
			if (ouvintes.isEmpty()) {
				pendentes.add(acao);
				return;
			}
			ativos = new ArrayList<>(ouvintes);
		}
		executor.execute(() -> {
			for (Inscricao inscricao : ativos) {
				if (!inscricao.ativa()) {
					continue;
				}
				try {
					acao.accept(inscricao.ouvinte);
				} catch (RuntimeException ignored) {
				}
			}
		});
	}

	private static final class Inscricao implements AssinaturaRede {

		private final OuvinteRede ouvinte;
		private final AtomicBoolean ativa = new AtomicBoolean(true);

		private Inscricao(OuvinteRede ouvinte) {
			this.ouvinte = ouvinte;
		}

		@Override
		public void cancelar() {
			ativa.set(false);
		}

		@Override
		public boolean ativa() {
			return ativa.get();
		}
	}
}
