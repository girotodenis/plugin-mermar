package com.dsg.nexusmod.mermar;

import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.di.Inject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginSession;
import com.dsg.nexusmod.ui.lifecycle.OnInit;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

public class MermarPlugin extends Plugin {

	private static final Logger log = LoggerFactory.getLogger(MermarPlugin.class);

	@Inject
	private PluginServices services;

	private volatile MermarEstadoJogo estadoJogo;

	public MermarPlugin(PluginWrapper wrapper) {
		super(wrapper);
	}

	@Override
	public void start() {
		Catalogo catalogo = CatalogoXml.carregar();
		estadoJogo = new MermarEstadoJogo(catalogo);
		if (catalogo.contemPlaceholders()) {
			log.warn("Plugin Mermar iniciado com catálogo placeholder: {} de {} itens pendentes; conteúdo completo não confirmado",
					catalogo.totalPlaceholders(), catalogo.totalItens());
		} else {
			log.info("Plugin Mermar iniciado");
		}
	}

	/**
	 * Publica o estado criado em {@link #start()} na sessão do plugin após a
	 * injeção dos serviços pelo host, compartilhando-o com as telas.
	 */
	@OnInit
	void publicarEstadoNaSessao() {
		PluginServices atuais = services;
		MermarEstadoJogo estado = estadoJogo;
		if (atuais != null) {
			estadoJogo = MermarEstadoJogo.publicarNaSessao(atuais, estado);
		}
	}

	@Override
	public void stop() {
		MermarEstadoJogo estado = estadoJogo;
		estadoJogo = null;
		if (estado != null) {
			estado.encerrar();
		}
		MermarEstadoJogo estadoSessao = null;
		PluginServices atuais = services;
		if (atuais != null) {
			try {
				PluginSession session = atuais.scope().session();
				if (!session.isClosed()) {
					estadoSessao = session.get(MermarEstadoJogo.CHAVE_SESSAO, MermarEstadoJogo.class).orElse(null);
					session.put(MermarEstadoJogo.CHAVE_SESSAO, null);
				}
			} catch (RuntimeException e) {
				log.debug("Sessão do plugin já encerrada ao parar Mermar: {}", e.getMessage());
			}
		}
		if (estadoSessao != null && estadoSessao != estado) {
			estadoSessao.encerrar();
		}
		log.info("Plugin Mermar parado");
	}

	MermarEstadoJogo estadoJogo() {
		return estadoJogo;
	}
}
