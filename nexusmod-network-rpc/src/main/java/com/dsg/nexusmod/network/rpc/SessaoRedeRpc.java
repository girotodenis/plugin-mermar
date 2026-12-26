package com.dsg.nexusmod.network.rpc;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.ErroRede;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.EstadoPublicacao;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.JogadorRede;
import com.dsg.nexusmod.network.MensagemRecebida;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.SessaoRede;

/** Proxy de sessão do consumidor sobre a capability RPC do provedor de rede. */
final class SessaoRedeRpc implements SessaoRede {

	private final ProvedorRedeRpc provedor;
	private final String id;
	private final String idJogador;
	private final String idSala;
	private final boolean anfitriao;
	private final List<String> enderecos;
	private final int porta;
	private final List<Inscricao> ouvintes = new CopyOnWriteArrayList<>();
	private final List<JsonObject> pendentes = new ArrayList<>();
	private final Object lock = new Object();
	private volatile EstadoConexaoRede estadoConexao = EstadoConexaoRede.CONECTADO;
	private volatile EstadoSalaRede sala;
	private volatile EnderecoPublico enderecoPublico;
	private volatile EstadoPublicacao estadoPublicacao = EstadoPublicacao.PARADO;
	private volatile boolean fechada;

	SessaoRedeRpc(ProvedorRedeRpc provedor, String id, String idJogador, String idSala, boolean anfitriao,
			EstadoSalaRede sala, List<String> enderecos, int porta, EstadoPublicacao estadoPublicacao) {
		this.provedor = Objects.requireNonNull(provedor, "provedor é obrigatório");
		this.id = Objects.requireNonNull(id, "id da sessão é obrigatório");
		this.idJogador = idJogador == null ? "" : idJogador;
		this.idSala = idSala == null ? "" : idSala;
		this.anfitriao = anfitriao;
		this.sala = sala;
		this.enderecos = List.copyOf(enderecos == null ? List.of() : enderecos);
		this.porta = porta;
		if (estadoPublicacao != null) {
			this.estadoPublicacao = estadoPublicacao;
		}
	}

	@Override
	public String id() {
		return id;
	}

	@Override
	public String idJogador() {
		return idJogador;
	}

	@Override
	public String idSala() {
		return idSala;
	}

	@Override
	public boolean anfitriao() {
		return anfitriao;
	}

	@Override
	public boolean conectada() {
		return !fechada && estadoConexao == EstadoConexaoRede.CONECTADO;
	}

	@Override
	public EstadoConexaoRede estadoConexao() {
		return estadoConexao;
	}

	@Override
	public Optional<EstadoSalaRede> sala() {
		return Optional.ofNullable(sala);
	}

	@Override
	public List<String> enderecosLocais() {
		return enderecos;
	}

	@Override
	public int portaLocal() {
		return porta;
	}

	@Override
	public AssinaturaRede assinar(OuvinteRede ouvinte) {
		Objects.requireNonNull(ouvinte, "ouvinte é obrigatório");
		Inscricao inscricao = new Inscricao(ouvinte);
		List<JsonObject> aEntregar;
		synchronized (lock) {
			ouvintes.add(inscricao);
			aEntregar = new ArrayList<>(pendentes);
			pendentes.clear();
		}
		if (!aEntregar.isEmpty()) {
			Executor executor = provedor.executor();
			executor.execute(() -> {
				for (JsonObject evento : aEntregar) {
					if (inscricao.ativa()) {
						entregar(ouvinte, evento);
					}
				}
			});
		}
		return inscricao;
	}

	void receberEvento(JsonObject evento) {
		if (evento == null) {
			return;
		}
		List<Inscricao> ativos;
		synchronized (lock) {
			atualizarEstado(evento);
			ativos = new ArrayList<>(ouvintes);
			if (ativos.isEmpty()) {
				pendentes.add(evento);
				return;
			}
		}
		Executor executor = provedor.executor();
		for (Inscricao inscricao : ativos) {
			executor.execute(() -> {
				if (inscricao.ativa()) {
					entregar(inscricao.ouvinte, evento);
				}
			});
		}
	}

	private void atualizarEstado(JsonObject evento) {
		String tipo = evento.getString(ProtocoloRpcRede.FIELD_TIPO).orElse("");
		switch (tipo) {
		case ProtocoloRpcRede.EVENTO_CRIAR_SALA, ProtocoloRpcRede.EVENTO_ATUALIZAR_SALA -> evento
				.getObject(ProtocoloRpcRede.FIELD_SALA)
				.ifPresent(salaJson -> sala = JsonRede.estadoDe(salaJson));
		case ProtocoloRpcRede.EVENTO_CONEXAO -> {
			String estado = evento.getString(ProtocoloRpcRede.FIELD_ESTADO).orElse("DESCONECTADO");
			try {
				estadoConexao = EstadoConexaoRede.valueOf(estado);
			} catch (IllegalArgumentException e) {
				estadoConexao = EstadoConexaoRede.ERRO;
			}
		}
		default -> {
		}
		}
	}

	private void entregar(OuvinteRede ouvinte, JsonObject evento) {
		try {
			String tipo = evento.getString(ProtocoloRpcRede.FIELD_TIPO).orElse("");
			switch (tipo) {
			case ProtocoloRpcRede.EVENTO_CRIAR_SALA -> ouvinte.aoCriarSala(
					JsonRede.estadoDe(evento.getObject(ProtocoloRpcRede.FIELD_SALA)
							.orElseThrow(() -> new IllegalArgumentException("evento sem sala"))));
			case ProtocoloRpcRede.EVENTO_ATUALIZAR_SALA -> ouvinte.aoAtualizarSala(
					JsonRede.estadoDe(evento.getObject(ProtocoloRpcRede.FIELD_SALA)
							.orElseThrow(() -> new IllegalArgumentException("evento sem sala"))));
			case ProtocoloRpcRede.EVENTO_JOGADOR_ENTROU -> ouvinte.aoJogadorEntrou(
					JsonRede.jogadorDe(evento.getObject(ProtocoloRpcRede.FIELD_JOGADOR)
							.orElseThrow(() -> new IllegalArgumentException("evento sem jogador"))));
			case ProtocoloRpcRede.EVENTO_JOGADOR_SAIU -> ouvinte.aoJogadorSaiu(
					JsonRede.jogadorDe(evento.getObject(ProtocoloRpcRede.FIELD_JOGADOR)
							.orElseThrow(() -> new IllegalArgumentException("evento sem jogador"))));
			case ProtocoloRpcRede.EVENTO_MENSAGEM -> ouvinte.aoReceberMensagem(new MensagemRecebida(
					evento.getString(ProtocoloRpcRede.FIELD_REMETENTE).orElse(""),
					JsonRede.mensagemDe(evento.getObject(ProtocoloRpcRede.FIELD_MENSAGEM)
							.orElseThrow(() -> new IllegalArgumentException("evento sem mensagem")))));
			case ProtocoloRpcRede.EVENTO_CONEXAO -> ouvinte.aoMudarConexao(
					EstadoConexaoRede.valueOf(evento.getString(ProtocoloRpcRede.FIELD_ESTADO)
							.orElse("DESCONECTADO")),
					evento.getString(ProtocoloRpcRede.FIELD_DETALHE).orElse(""));
			case ProtocoloRpcRede.EVENTO_FALHA -> ouvinte.aoFalhar(JsonRede.erroDe(
					evento.getObject(ProtocoloRpcRede.FIELD_ERRO)
							.orElseThrow(() -> new IllegalArgumentException("evento sem erro"))));
			default -> {
			}
			}
		} catch (RuntimeException e) {
			try {
				ouvinte.aoFalhar(new ErroRede(FalhaRedeException.PAYLOAD_INVALIDO,
						"Evento de rede inválido: " + e.getMessage()));
			} catch (RuntimeException ignored) {
			}
		}
	}

	@Override
	public void marcarPronto(boolean pronto) throws FalhaRedeException {
		exigirAberta();
		provedor.chamar(ProtocoloRpcRede.ACTION_MARCAR_PRONTO,
				JsonObject.builder().put(ProtocoloRpcRede.FIELD_SESSAO_ID, id).put("pronto", pronto).build());
	}

	@Override
	public void iniciar() throws FalhaRedeException {
		exigirAberta();
		provedor.chamar(ProtocoloRpcRede.ACTION_INICIAR,
				JsonObject.builder().put(ProtocoloRpcRede.FIELD_SESSAO_ID, id).build());
	}

	@Override
	public void enviar(MensagemRede mensagem) throws FalhaRedeException {
		Objects.requireNonNull(mensagem, "mensagem é obrigatória");
		exigirAberta();
		provedor.chamar(ProtocoloRpcRede.ACTION_ENVIAR, JsonObject.builder()
				.put(ProtocoloRpcRede.FIELD_SESSAO_ID, id)
				.put(ProtocoloRpcRede.FIELD_MENSAGEM, JsonRede.mensagemParaJson(mensagem))
				.build());
	}

	@Override
	public void enviarPara(String idJogadorDestino, MensagemRede mensagem) throws FalhaRedeException {
		Objects.requireNonNull(mensagem, "mensagem é obrigatória");
		exigirAberta();
		provedor.chamar(ProtocoloRpcRede.ACTION_ENVIAR_PARA, JsonObject.builder()
				.put(ProtocoloRpcRede.FIELD_SESSAO_ID, id)
				.put("destino", idJogadorDestino == null ? "" : idJogadorDestino)
				.put(ProtocoloRpcRede.FIELD_MENSAGEM, JsonRede.mensagemParaJson(mensagem))
				.build());
	}

	@Override
	public void desconectar() throws FalhaRedeException {
		exigirAberta();
		provedor.chamar(ProtocoloRpcRede.ACTION_DESCONECTAR,
				JsonObject.builder().put(ProtocoloRpcRede.FIELD_SESSAO_ID, id).build());
		estadoConexao = EstadoConexaoRede.DESCONECTADO;
	}

	@Override
	public void reconectar() throws FalhaRedeException {
		exigirAberta();
		provedor.chamar(ProtocoloRpcRede.ACTION_RECONECTAR,
				JsonObject.builder().put(ProtocoloRpcRede.FIELD_SESSAO_ID, id).build());
	}

	@Override
	public void sair() throws FalhaRedeException {
		if (fechada) {
			return;
		}
		provedor.chamar(ProtocoloRpcRede.ACTION_SAIR,
				JsonObject.builder().put(ProtocoloRpcRede.FIELD_SESSAO_ID, id).build());
		estadoConexao = EstadoConexaoRede.DESCONECTADO;
	}

	@Override
	public void fechar() {
		if (fechada) {
			return;
		}
		fechada = true;
		estadoConexao = EstadoConexaoRede.DESCONECTADO;
		try {
			provedor.chamarIgnorandoFalha(ProtocoloRpcRede.ACTION_FECHAR,
					JsonObject.builder().put(ProtocoloRpcRede.FIELD_SESSAO_ID, id).build());
		} finally {
			provedor.removerSessao(id);
			for (Inscricao inscricao : ouvintes) {
				inscricao.cancelar();
			}
		}
	}

	@Override
	public CompletableFuture<EnderecoPublico> publicar(String token) {
		if (fechada) {
			return CompletableFuture.failedFuture(
					new FalhaRedeException(FalhaRedeException.SESSAO_DESCONHECIDA, "Sessão encerrada"));
		}
		if (!anfitriao) {
			return CompletableFuture.failedFuture(
					new FalhaRedeException(FalhaRedeException.NAO_ANFITRIAO,
							"Apenas o anfitrião com sala ativa pode publicar"));
		}
		estadoPublicacao = EstadoPublicacao.PUBLICANDO;
		JsonObject payload = JsonObject.builder()
				.put(ProtocoloRpcRede.FIELD_SESSAO_ID, id)
				.put("token", token == null ? "" : token)
				.build();
		return provedor.chamarAsync(ProtocoloRpcRede.ACTION_PUBLICAR, payload)
				.thenApply(resposta -> {
					EnderecoPublico endereco = JsonRede.enderecoPublicoDe(
							resposta.getObject(ProtocoloRpcRede.FIELD_ENDERECO).orElse(JsonObject.empty()));
					enderecoPublico = endereco;
					estadoPublicacao = JsonRede.estadoPublicacaoDe(
							resposta.getString(ProtocoloRpcRede.FIELD_ESTADO_PUBLICACAO).orElse("PUBLICADO"));
					return endereco;
				})
				.whenComplete((endereco, erro) -> {
					if (erro != null) {
						estadoPublicacao = EstadoPublicacao.ERRO;
					}
				});
	}

	@Override
	public void pararPublicacao() {
		try {
			provedor.chamar(ProtocoloRpcRede.ACTION_PARAR_PUBLICACAO,
					JsonObject.builder().put(ProtocoloRpcRede.FIELD_SESSAO_ID, id).build());
			enderecoPublico = null;
			estadoPublicacao = EstadoPublicacao.PARADO;
		} catch (FalhaRedeException e) {
			estadoPublicacao = EstadoPublicacao.ERRO;
		}
	}

	@Override
	public EnderecoPublico enderecoPublico() {
		return enderecoPublico;
	}

	@Override
	public EstadoPublicacao estadoPublicacao() {
		return estadoPublicacao;
	}

	private void exigirAberta() throws FalhaRedeException {
		if (fechada) {
			throw new FalhaRedeException(FalhaRedeException.NAO_CONECTADO, "Sessão encerrada");
		}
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
