package com.dsg.nexusmod.network.rpc;

import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.events.Subscription;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.EnderecoPublico;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.ProvedorRede;
import com.dsg.nexusmod.network.SessaoRede;
import com.dsg.nexusmod.rpc.PluginRpcClient;
import com.dsg.nexusmod.rpc.PluginRpcResponse;

/**
 * Cliente consumidor da API genérica de rede sobre a capability RPC do
 * NexusMod. Operações usam {@link PluginRpcClient} com correlação e timeout;
 * eventos chegam por {@code PluginNotification} no tópico de eventos da rede.
 */
public final class ProvedorRedeRpc implements ProvedorRede {

	public static final Duration TIMEOUT_PADRAO = Duration.ofSeconds(10);

	private final PluginRpcClient client;
	private final boolean clienteProprio;
	private final Duration timeout;
	private final Executor executor;
	private final Subscription assinaturaEventos;
	private final Map<String, SessaoRedeRpc> sessoes = new HashMap<>();
	private final Map<String, List<JsonObject>> eventosPendentes = new HashMap<>();
	private final Object lockEventos = new Object();
	private final AtomicBoolean fechado = new AtomicBoolean();
	private volatile Set<CapacidadeRede> capacidadesCache;

	public ProvedorRedeRpc(EventBus events) {
		this(events, TIMEOUT_PADRAO, Runnable::run);
	}

	public ProvedorRedeRpc(EventBus events, Duration timeout, Executor executor) {
		this(new PluginRpcClient(events), timeout, executor, true);
	}

	public ProvedorRedeRpc(PluginRpcClient client, Duration timeout, Executor executor) {
		this(client, timeout, executor, false);
	}

	private ProvedorRedeRpc(PluginRpcClient client, Duration timeout, Executor executor, boolean clienteProprio) {
		this.client = Objects.requireNonNull(client, "cliente RPC é obrigatório");
		this.clienteProprio = clienteProprio;
		this.timeout = Objects.requireNonNull(timeout, "timeout é obrigatório");
		if (timeout.isZero() || timeout.isNegative()) {
			throw new IllegalArgumentException("Timeout do provedor deve ser positivo");
		}
		this.executor = Objects.requireNonNull(executor, "executor é obrigatório");
		this.assinaturaEventos = client.onNotification(ProtocoloRpcRede.TOPICO_EVENTOS, this::aoNotificacao);
	}

	@Override
	public String idProvedor() {
		return ProtocoloRpcRede.PROVIDER_ID;
	}

	@Override
	public Set<CapacidadeRede> capacidades() throws FalhaRedeException {
		Set<CapacidadeRede> cache = capacidadesCache;
		if (cache != null) {
			return cache;
		}
		JsonObject payload = chamar(ProtocoloRpcRede.ACTION_CAPACIDADES, JsonObject.empty());
		Set<CapacidadeRede> capacidades = EnumSet.noneOf(CapacidadeRede.class);
		for (String nome : JsonRede.stringsDe(payload, ProtocoloRpcRede.FIELD_CAPACIDADES)) {
			try {
				capacidades.add(CapacidadeRede.valueOf(nome));
			} catch (IllegalArgumentException ignored) {
				// capability desconhecida de versão mais nova do provedor
			}
		}
		Set<CapacidadeRede> resultado = Set.copyOf(capacidades);
		capacidadesCache = resultado;
		return resultado;
	}

	@Override
	public SessaoRede criarSala(OpcoesSala opcoes) throws FalhaRedeException {
		Objects.requireNonNull(opcoes, "opções são obrigatórias");
		JsonObject payload = chamar(ProtocoloRpcRede.ACTION_CRIAR_SALA, JsonRede.opcoesSalaParaJson(opcoes));
		return criarSessao(payload);
	}

	@Override
	public SessaoRede entrar(OpcoesEntrada opcoes) throws FalhaRedeException {
		Objects.requireNonNull(opcoes, "opções são obrigatórias");
		JsonObject payload = chamar(ProtocoloRpcRede.ACTION_ENTRAR, JsonRede.opcoesEntradaParaJson(opcoes));
		return criarSessao(payload);
	}

	private SessaoRede criarSessao(JsonObject payload) {
		String sessaoId = payload.getString(ProtocoloRpcRede.FIELD_SESSAO_ID).orElseThrow(
				() -> new IllegalArgumentException("Resposta sem sessaoId"));
		String jogadorId = payload.getString(ProtocoloRpcRede.FIELD_JOGADOR_ID).orElse("");
		String salaId = payload.getString(ProtocoloRpcRede.FIELD_SALA_ID).orElse("");
		boolean anfitriao = payload.getBoolean(ProtocoloRpcRede.FIELD_ANFITRIAO).orElse(false);
		EstadoSalaRede sala = payload.getObject(ProtocoloRpcRede.FIELD_SALA)
				.filter(json -> !json.isEmpty())
				.map(JsonRede::estadoDe)
				.orElse(null);
		List<String> enderecos = JsonRede.stringsDe(payload, ProtocoloRpcRede.FIELD_ENDERECOS);
		int porta = payload.getNumber(ProtocoloRpcRede.FIELD_PORTA).map(java.math.BigDecimal::intValue).orElse(0);
		com.dsg.nexusmod.network.EstadoPublicacao estadoPublicacao = JsonRede.estadoPublicacaoDe(
				payload.getString(ProtocoloRpcRede.FIELD_ESTADO_PUBLICACAO).orElse("PARADO"));
		SessaoRedeRpc sessao = new SessaoRedeRpc(this, sessaoId, jogadorId, salaId, anfitriao, sala, enderecos,
				porta, estadoPublicacao);
		List<JsonObject> pendentes;
		synchronized (lockEventos) {
			sessoes.put(sessaoId, sessao);
			pendentes = eventosPendentes.remove(sessaoId);
		}
		if (pendentes != null) {
			for (JsonObject evento : pendentes) {
				sessao.receberEvento(evento);
			}
		}
		return sessao;
	}

	private void aoNotificacao(JsonObject payload) {
		if (payload == null) {
			return;
		}
		String sessaoId;
		JsonObject evento;
		try {
			sessaoId = payload.getString(ProtocoloRpcRede.FIELD_SESSAO_ID).orElse("");
			evento = payload.getObject(ProtocoloRpcRede.FIELD_EVENTO).orElse(null);
		} catch (RuntimeException e) {
			return;
		}
		if (sessaoId.isBlank() || evento == null) {
			return;
		}
		SessaoRedeRpc sessao;
		synchronized (lockEventos) {
			sessao = sessoes.get(sessaoId);
			if (sessao == null) {
				eventosPendentes.computeIfAbsent(sessaoId, chave -> new CopyOnWriteArrayList<>()).add(evento);
				return;
			}
		}
		sessao.receberEvento(evento);
	}

	JsonObject chamar(String action, JsonObject payload) throws FalhaRedeException {
		try {
			return chamarAsync(action, payload).get();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL,
					"Chamada ao provedor de rede interrompida", e);
		} catch (ExecutionException e) {
			Throwable causa = e.getCause();
			if (causa instanceof FalhaRedeException falha) {
				throw falha;
			}
			throw new FalhaRedeException(FalhaRedeException.ERRO_INTERNO,
					causa == null ? "Falha na chamada de rede" : causa.getMessage(), causa);
		}
	}

	void chamarIgnorandoFalha(String action, JsonObject payload) {
		try {
			chamar(action, payload);
		} catch (FalhaRedeException ignored) {
		}
	}

	CompletableFuture<JsonObject> chamarAsync(String action, JsonObject payload) {
		return chamarRespostaAsync(action, payload).thenApply(resposta -> {
			if (!resposta.success()) {
				String codigo = resposta.errorCode() == null || resposta.errorCode().isBlank()
						? FalhaRedeException.ERRO_INTERNO
						: resposta.errorCode();
				throw new CompletionException(new FalhaRedeException(codigo, resposta.errorMessage()));
			}
			return resposta.payload();
		});
	}

	private CompletableFuture<PluginRpcResponse> chamarRespostaAsync(String action, JsonObject payload) {
		if (fechado.get()) {
			return CompletableFuture.failedFuture(new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL,
					"Cliente RPC de rede encerrado"));
		}
		try {
			return client.call(ProtocoloRpcRede.CAPABILITY, action, payload == null ? JsonObject.empty() : payload,
					timeout).handle((resposta, erro) -> {
						if (erro == null) {
							return resposta;
						}
						throw new CompletionException(traduzirFalha(erro));
					});
		} catch (RuntimeException e) {
			return CompletableFuture.failedFuture(traduzirFalha(e));
		}
	}

	private static FalhaRedeException traduzirFalha(Throwable erro) {
		Throwable causa = erro;
		while ((causa instanceof CompletionException || causa instanceof ExecutionException)
				&& causa.getCause() != null) {
			causa = causa.getCause();
		}
		if (causa instanceof FalhaRedeException falha) {
			return falha;
		}
		if (causa instanceof TimeoutException) {
			return new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL,
					"Provedor de rede indisponível: tempo esgotado aguardando resposta", causa);
		}
		if (causa instanceof CancellationException || causa instanceof IllegalStateException) {
			return new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL,
					"Provedor de rede indisponível: " + mensagem(causa), causa);
		}
		return new FalhaRedeException(FalhaRedeException.ERRO_INTERNO, mensagem(causa), causa);
	}

	private static String mensagem(Throwable erro) {
		String texto = erro.getMessage();
		return texto == null || texto.isBlank() ? erro.getClass().getSimpleName() : texto;
	}

	Executor executor() {
		return executor;
	}

	void removerSessao(String sessaoId) {
		synchronized (lockEventos) {
			sessoes.remove(sessaoId);
			eventosPendentes.remove(sessaoId);
		}
	}

	@Override
	public void fechar() {
		if (!fechado.compareAndSet(false, true)) {
			return;
		}
		List<SessaoRedeRpc> copias;
		synchronized (lockEventos) {
			copias = new ArrayList<>(sessoes.values());
			sessoes.clear();
			eventosPendentes.clear();
		}
		for (SessaoRedeRpc sessao : copias) {
			sessao.fechar();
		}
		try {
			assinaturaEventos.unsubscribe();
		} catch (RuntimeException ignored) {
		}
		if (clienteProprio) {
			client.close();
		}
	}

	/** Atalho para publicações que expõem o endereço público resultante. */
	public EnderecoPublico publicar(SessaoRede sessao, String token) throws FalhaRedeException {
		try {
			return sessao.publicar(token).get();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new FalhaRedeException(FalhaRedeException.TEMPO_ESGOTADO, "Publicação interrompida", e);
		} catch (ExecutionException e) {
			Throwable causa = e.getCause();
			if (causa instanceof FalhaRedeException falha) {
				throw falha;
			}
			throw new FalhaRedeException(FalhaRedeException.ERRO_INTERNO, mensagem(causa == null ? e : causa),
					causa);
		}
	}
}
