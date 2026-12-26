package com.dsg.nexusmod.network.provedor;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import com.dsg.nexusmod.network.CapacidadeRede;
import com.dsg.nexusmod.network.FalhaRedeException;
import com.dsg.nexusmod.network.OpcoesEntrada;
import com.dsg.nexusmod.network.OpcoesSala;
import com.dsg.nexusmod.network.ProvedorRede;
import com.dsg.nexusmod.network.SessaoRede;

/**
 * Provedor genérico de rede baseado em TCP/WebSocket e heartbeat. Atende a
 * {@code nexusmod-network-api} sem conhecer nenhum jogo.
 */
public final class ProvedorRedeTcp implements ProvedorRede {

	private final ConfiguracaoProvedorRede config;
	private final Executor eventos;
	private final ExecutorService executorProprio;
	private final TunelPublico tunelPublico;
	private final Set<SessaoRede> sessoes = ConcurrentHashMap.newKeySet();
	private final AtomicBoolean fechado = new AtomicBoolean();

	public ProvedorRedeTcp() {
		this(ConfiguracaoProvedorRede.carregar());
	}

	public ProvedorRedeTcp(ConfiguracaoProvedorRede config) {
		this(config, null);
	}

	public ProvedorRedeTcp(ConfiguracaoProvedorRede config, Executor eventos) {
		this.config = config == null ? ConfiguracaoProvedorRede.padrao() : config;
		if (eventos == null) {
			ExecutorService executor = Executors.newSingleThreadExecutor(roda -> {
				Thread thread = new Thread(roda, "nexusmod-network-eventos");
				thread.setDaemon(true);
				return thread;
			});
			this.executorProprio = executor;
			this.eventos = executor;
		} else {
			this.executorProprio = null;
			this.eventos = eventos;
		}
		this.tunelPublico = new TunelPublico();
	}

	@Override
	public String idProvedor() {
		return "nexusmod-network-tcp";
	}

	@Override
	public Set<CapacidadeRede> capacidades() {
		EnumSet<CapacidadeRede> capacidades = EnumSet.of(CapacidadeRede.SALA_LOCAL);
		if (config.publicacao().habilitada()) {
			capacidades.add(CapacidadeRede.PUBLICACAO_INTERNET);
		}
		return Set.copyOf(capacidades);
	}

	boolean capacidadesContem(CapacidadeRede capacidade) {
		return capacidades().contains(capacidade);
	}

	public ConfiguracaoProvedorRede configuracao() {
		return config;
	}

	@Override
	public SessaoRede criarSala(OpcoesSala opcoes) throws FalhaRedeException {
		if (fechado.get()) {
			throw new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL, "Provedor encerrado");
		}
		String salaId = "S" + UUID.randomUUID().toString().substring(0, 8);
		String sessaoId = "sessao-" + UUID.randomUUID();
		SessaoAnfitriaRede anfitriao = new SessaoAnfitriaRede(sessaoId, salaId, opcoes, eventos, this,
				tunelPublico);
		try {
			SalaServidorRede servidor = new SalaServidorRede(salaId, opcoes, config, anfitriao);
			anfitriao.anexarServidor(servidor);
			servidor.iniciar();
			sessoes.add(anfitriao);
			return anfitriao;
		} catch (IOException e) {
			throw new FalhaRedeException(FalhaRedeException.CONEXAO_RECUSADA,
					"Falha ao abrir a sala na porta " + opcoes.porta() + ": " + e.getMessage(), e);
		}
	}

	@Override
	public SessaoRede entrar(OpcoesEntrada opcoes) throws FalhaRedeException {
		if (fechado.get()) {
			throw new FalhaRedeException(FalhaRedeException.PROVEDOR_INDISPONIVEL, "Provedor encerrado");
		}
		String sessaoId = "sessao-" + UUID.randomUUID();
		SessaoConvidadaRede sessao = new SessaoConvidadaRede(sessaoId, opcoes, config, eventos);
		try {
			sessao.conectarInicial();
			sessoes.add(sessao);
			return sessao;
		} catch (FalhaRedeException e) {
			sessao.fechar();
			throw e;
		}
	}

	@Override
	public void fechar() {
		if (!fechado.compareAndSet(false, true)) {
			return;
		}
		for (SessaoRede sessao : Set.copyOf(sessoes)) {
			try {
				sessao.fechar();
			} catch (RuntimeException ignored) {
			}
		}
		sessoes.clear();
		tunelPublico.close();
		if (executorProprio != null) {
			executorProprio.shutdownNow();
		}
	}
}
