package com.dsg.nexusmod.network.rpc;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.events.EventBus;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.network.AssinaturaRede;
import com.dsg.nexusmod.network.ErroRede;
import com.dsg.nexusmod.network.EstadoConexaoRede;
import com.dsg.nexusmod.network.EstadoSalaRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.JogadorRede;
import com.dsg.nexusmod.network.MensagemRecebida;
import com.dsg.nexusmod.network.MensagemRede;
import com.dsg.nexusmod.network.OuvinteRede;
import com.dsg.nexusmod.network.ProvedorRede;
import com.dsg.nexusmod.network.SessaoRede;
import com.dsg.nexusmod.rpc.PluginNotification;
import com.dsg.nexusmod.rpc.PluginRpcRequest;
import com.dsg.nexusmod.rpc.PluginRpcResponse;

/**
 * Lado do provedor na ponte RPC: traduz {@link PluginRpcRequest} da capability
 * {@code nexusmod.network} para o {@link ProvedorRede} local e publica eventos
 * das sessões como {@link PluginNotification} no tópico
 * {@code nexusmod.network.eventos}.
 */
public final class ServidorRpcRede implements AutoCloseable {

	private static final Logger LOG = LoggerFactory.getLogger(ServidorRpcRede.class);

	private final EventBus events;
	private final ProvedorRede provedor;
	private final Map<String, SessaoRede> sessoes = new ConcurrentHashMap<>();
	private final Map<String, AssinaturaRede> assinaturas = new ConcurrentHashMap<>();
	private final AtomicBoolean fechado = new AtomicBoolean();

	public ServidorRpcRede(EventBus events, ProvedorRede provedor) {
		this.events = events;
		this.provedor = provedor;
	}

	public void handle(PluginRpcRequest request) {
		if (request == null || !ProtocoloRpcRede.CAPABILITY.equals(request.capability())) {
			return;
		}
		if (fechado.get()) {
			falhar(request, FalhaRedeException.PROVEDOR_INDISPONIVEL, "Provedor de rede encerrado");
			return;
		}
		try {
			despachar(request);
		} catch (FalhaRedeException e) {
			falhar(request, e.codigo(), e.getMessage());
		} catch (IllegalArgumentException e) {
			falhar(request, FalhaRedeException.PAYLOAD_INVALIDO, e.getMessage());
		} catch (RuntimeException e) {
			LOG.warn("Falha inesperada no RPC de rede ({}): {}", request.action(), e.getMessage());
			falhar(request, FalhaRedeException.ERRO_INTERNO, mensagem(e));
		}
	}

	private void despachar(PluginRpcRequest request) throws FalhaRedeException {
		JsonObject payload = request.payload();
		String action = request.action();
		switch (action) {
		case ProtocoloRpcRede.ACTION_CAPACIDADES -> {
			List<String> nomes = provedor.capacidades().stream().map(Enum::name).toList();
			responderSucesso(request, JsonObject.builder()
					.put(ProtocoloRpcRede.FIELD_CAPACIDADES, JsonRede.stringsParaJson(nomes))
					.build());
		}
		case ProtocoloRpcRede.ACTION_CRIAR_SALA -> {
			SessaoRede sessao = provedor.criarSala(JsonRede.opcoesSalaDe(payload));
			registrar(sessao);
			responderSucesso(request, dadosSessao(sessao));
		}
		case ProtocoloRpcRede.ACTION_ENTRAR -> {
			SessaoRede sessao = provedor.entrar(JsonRede.opcoesEntradaDe(payload));
			registrar(sessao);
			responderSucesso(request, dadosSessao(sessao));
		}
		case ProtocoloRpcRede.ACTION_MARCAR_PRONTO -> {
			SessaoRede sessao = sessao(payload);
			boolean pronto = payload.getBoolean("pronto")
					.orElseThrow(() -> new IllegalArgumentException("campo 'pronto' booleano é obrigatório"));
			sessao.marcarPronto(pronto);
			responderSucesso(request, JsonObject.empty());
		}
		case ProtocoloRpcRede.ACTION_INICIAR -> {
			sessao(payload).iniciar();
			responderSucesso(request, JsonObject.empty());
		}
		case ProtocoloRpcRede.ACTION_ENVIAR -> {
			sessao(payload).enviar(mensagem(payload));
			responderSucesso(request, JsonObject.empty());
		}
		case ProtocoloRpcRede.ACTION_ENVIAR_PARA -> {
			SessaoRede sessao = sessao(payload);
			String destino = payload.getString("destino").map(String::trim).filter(texto -> !texto.isEmpty())
					.orElseThrow(() -> new IllegalArgumentException("campo 'destino' é obrigatório"));
			sessao.enviarPara(destino, mensagem(payload));
			responderSucesso(request, JsonObject.empty());
		}
		case ProtocoloRpcRede.ACTION_DESCONECTAR -> {
			sessao(payload).desconectar();
			responderSucesso(request, JsonObject.empty());
		}
		case ProtocoloRpcRede.ACTION_RECONECTAR -> {
			sessao(payload).reconectar();
			responderSucesso(request, JsonObject.empty());
		}
		case ProtocoloRpcRede.ACTION_SAIR -> {
			sessao(payload).sair();
			responderSucesso(request, JsonObject.empty());
		}
		case ProtocoloRpcRede.ACTION_FECHAR -> {
			SessaoRede sessao = sessao(payload);
			try {
				sessao.fechar();
			} finally {
				remover(sessao.id());
			}
			responderSucesso(request, JsonObject.empty());
		}
		case ProtocoloRpcRede.ACTION_PUBLICAR -> publicar(request, payload);
		case ProtocoloRpcRede.ACTION_PARAR_PUBLICACAO -> {
			sessao(payload).pararPublicacao();
			responderSucesso(request, JsonObject.empty());
		}
		default -> throw new FalhaRedeException(FalhaRedeException.OPERACAO_NAO_SUPORTADA,
				"Ação não suportada: " + action);
		}
	}

	private void publicar(PluginRpcRequest request, JsonObject payload) throws FalhaRedeException {
		SessaoRede sessao = sessao(payload);
		String token = payload.getString("token").orElse("");
		sessao.publicar(token).whenComplete((endereco, erro) -> {
			if (erro != null) {
				falhar(request, codigoErro(erro), mensagem(erro));
			} else {
				responderSucesso(request, JsonObject.builder()
						.put(ProtocoloRpcRede.FIELD_ENDERECO, JsonRede.enderecoPublicoParaJson(endereco))
						.put(ProtocoloRpcRede.FIELD_ESTADO_PUBLICACAO,
								JsonRede.estadoPublicacaoNome(sessao.estadoPublicacao()))
						.build());
			}
		});
	}

	private JsonObject dadosSessao(SessaoRede sessao) {
		JsonObject salaJson = sessao.sala().map(JsonRede::estadoParaJson).orElse(JsonObject.empty());
		return JsonObject.builder()
				.put(ProtocoloRpcRede.FIELD_SESSAO_ID, sessao.id())
				.put(ProtocoloRpcRede.FIELD_JOGADOR_ID, sessao.idJogador())
				.put(ProtocoloRpcRede.FIELD_SALA_ID, sessao.idSala())
				.put(ProtocoloRpcRede.FIELD_ANFITRIAO, sessao.anfitriao())
				.put(ProtocoloRpcRede.FIELD_SALA, salaJson)
				.put(ProtocoloRpcRede.FIELD_ENDERECOS, JsonRede.stringsParaJson(sessao.enderecosLocais()))
				.put(ProtocoloRpcRede.FIELD_PORTA, java.math.BigDecimal.valueOf(sessao.portaLocal()))
				.put(ProtocoloRpcRede.FIELD_ESTADO_PUBLICACAO,
						JsonRede.estadoPublicacaoNome(sessao.estadoPublicacao()))
				.build();
	}

	private SessaoRede sessao(JsonObject payload) throws FalhaRedeException {
		String sessaoId = payload.getString(ProtocoloRpcRede.FIELD_SESSAO_ID).map(String::trim)
				.filter(texto -> !texto.isEmpty())
				.orElseThrow(() -> new FalhaRedeException(FalhaRedeException.SESSAO_DESCONHECIDA,
						"campo 'sessaoId' é obrigatório"));
		SessaoRede sessao = sessoes.get(sessaoId);
		if (sessao == null) {
			throw new FalhaRedeException(FalhaRedeException.SESSAO_DESCONHECIDA,
					"Sessão desconhecida: " + sessaoId);
		}
		return sessao;
	}

	private MensagemRede mensagem(JsonObject payload) {
		JsonObject mensagemJson = payload.getObject("mensagem")
				.orElseThrow(() -> new IllegalArgumentException("campo 'mensagem' é obrigatório"));
		return JsonRede.mensagemDe(mensagemJson);
	}

	private void registrar(SessaoRede sessao) {
		sessoes.put(sessao.id(), sessao);
		OuvinteRede ouvinte = new OuvinteRede() {
			@Override
			public void aoCriarSala(EstadoSalaRede sala) {
				publicarEvento(sessao.id(), eventoComSala(ProtocoloRpcRede.EVENTO_CRIAR_SALA, sala));
			}

			@Override
			public void aoAtualizarSala(EstadoSalaRede sala) {
				publicarEvento(sessao.id(), eventoComSala(ProtocoloRpcRede.EVENTO_ATUALIZAR_SALA, sala));
			}

			@Override
			public void aoJogadorEntrou(JogadorRede jogador) {
				publicarEvento(sessao.id(), eventoJogador(ProtocoloRpcRede.EVENTO_JOGADOR_ENTROU, jogador));
			}

			@Override
			public void aoJogadorSaiu(JogadorRede jogador) {
				publicarEvento(sessao.id(), eventoJogador(ProtocoloRpcRede.EVENTO_JOGADOR_SAIU, jogador));
			}

			@Override
			public void aoReceberMensagem(MensagemRecebida mensagem) {
				publicarEvento(sessao.id(), JsonObject.builder()
						.put(ProtocoloRpcRede.FIELD_TIPO, ProtocoloRpcRede.EVENTO_MENSAGEM)
						.put(ProtocoloRpcRede.FIELD_REMETENTE, mensagem.remetenteId())
						.put(ProtocoloRpcRede.FIELD_MENSAGEM, JsonRede.mensagemParaJson(mensagem.mensagem()))
						.build());
			}

			@Override
			public void aoMudarConexao(EstadoConexaoRede estado, String detalhe) {
				publicarEvento(sessao.id(), JsonObject.builder()
						.put(ProtocoloRpcRede.FIELD_TIPO, ProtocoloRpcRede.EVENTO_CONEXAO)
						.put(ProtocoloRpcRede.FIELD_ESTADO, estado == null ? "DESCONECTADO" : estado.name())
						.put(ProtocoloRpcRede.FIELD_DETALHE, detalhe == null ? "" : detalhe)
						.build());
			}

			@Override
			public void aoFalhar(ErroRede erro) {
				publicarEvento(sessao.id(), JsonObject.builder()
						.put(ProtocoloRpcRede.FIELD_TIPO, ProtocoloRpcRede.EVENTO_FALHA)
						.put(ProtocoloRpcRede.FIELD_ERRO, JsonRede.erroParaJson(erro))
						.build());
			}
		};
		assinaturas.put(sessao.id(), sessao.assinar(ouvinte));
	}

	private JsonObject eventoComSala(String tipo, EstadoSalaRede sala) {
		return JsonObject.builder()
				.put(ProtocoloRpcRede.FIELD_TIPO, tipo)
				.put(ProtocoloRpcRede.FIELD_SALA, JsonRede.estadoParaJson(sala))
				.build();
	}

	private JsonObject eventoJogador(String tipo, JogadorRede jogador) {
		return JsonObject.builder()
				.put(ProtocoloRpcRede.FIELD_TIPO, tipo)
				.put(ProtocoloRpcRede.FIELD_JOGADOR, JsonRede.jogadorParaJson(jogador))
				.build();
	}

	private void publicarEvento(String sessaoId, JsonObject evento) {
		try {
			events.publish(new PluginNotification(ProtocoloRpcRede.TOPICO_EVENTOS,
					JsonObject.builder()
							.put(ProtocoloRpcRede.FIELD_SESSAO_ID, sessaoId)
							.put(ProtocoloRpcRede.FIELD_EVENTO, evento)
							.build()));
		} catch (RuntimeException e) {
			LOG.warn("Falha ao publicar evento de rede no barramento: {}", e.getMessage());
		}
	}

	private void remover(String sessaoId) {
		AssinaturaRede assinatura = assinaturas.remove(sessaoId);
		if (assinatura != null) {
			assinatura.cancelar();
		}
		sessoes.remove(sessaoId);
	}

	private void responderSucesso(PluginRpcRequest request, JsonObject payload) {
		publicar(PluginRpcResponse.success(request, payload));
	}

	private void falhar(PluginRpcRequest request, String codigo, String mensagem) {
		String codigoEfetivo = codigo == null || codigo.isBlank() ? FalhaRedeException.ERRO_INTERNO : codigo;
		publicar(PluginRpcResponse.failure(request, codigoEfetivo, mensagem));
	}

	private void publicar(PluginRpcResponse response) {
		try {
			events.publish(response);
		} catch (RuntimeException e) {
			LOG.warn("Falha ao publicar resposta RPC de rede: {}", e.getMessage());
		}
	}

	private static String codigoErro(Throwable erro) {
		Throwable causa = desembrulhar(erro);
		if (causa instanceof FalhaRedeException falha) {
			return falha.codigo();
		}
		if (causa instanceof TimeoutException) {
			return FalhaRedeException.TEMPO_ESGOTADO;
		}
		if (causa instanceof IOException) {
			return FalhaRedeException.CONEXAO_RECUSADA;
		}
		return FalhaRedeException.ERRO_INTERNO;
	}

	private static String mensagem(Throwable erro) {
		Throwable causa = desembrulhar(erro);
		String texto = causa.getMessage();
		return texto == null || texto.isBlank() ? causa.getClass().getSimpleName() : texto;
	}

	private static Throwable desembrulhar(Throwable erro) {
		Throwable atual = erro;
		while ((atual instanceof CompletionException || atual instanceof ExecutionException)
				&& atual.getCause() != null) {
			atual = atual.getCause();
		}
		return atual;
	}

	@Override
	public void close() {
		if (!fechado.compareAndSet(false, true)) {
			return;
		}
		for (SessaoRede sessao : sessoes.values()) {
			try {
				sessao.fechar();
			} catch (RuntimeException e) {
				LOG.debug("Falha ao fechar sessão de rede {}: {}", sessao.id(), e.getMessage());
			}
		}
		for (AssinaturaRede assinatura : assinaturas.values()) {
			assinatura.cancelar();
		}
		sessoes.clear();
		assinaturas.clear();
		provedor.fechar();
	}
}
