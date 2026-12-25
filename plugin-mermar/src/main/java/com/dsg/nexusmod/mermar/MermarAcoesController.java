package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;

import javax.swing.JPanel;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Controller do painel de ações integrado à tela da partida, expondo o
 * {@link AcoesPanel} e reaplicando o último estado autorizado em cache.
 */
final class MermarAcoesController implements ControllerContent<JPanel> {

	private final MermarEstadoJogo estado;
	private final AcoesPanel acoesPanel;
	private final JPanel panel = new JPanel(new BorderLayout());
	private BarramentoRede.Ouvinte ouvinte;
	private boolean ouvindo;

	MermarAcoesController() {
		this(new MermarEstadoJogo(CatalogoXml.carregar()));
	}

	MermarAcoesController(MermarEstadoJogo estado) {
		this(estado, new AcoesPanel(estado.rede(), estado.catalogo()));
	}

	MermarAcoesController(MermarEstadoJogo estado, AcoesPanel acoesPanel) {
		this.estado = estado;
		this.acoesPanel = acoesPanel;
		acoesPanel.definirNotificador(estado.notificador());
		panel.add(acoesPanel, BorderLayout.CENTER);
	}

	@Override
	public JPanel getPanel() {
		return panel;
	}

	AcoesPanel acoesPanel() {
		return acoesPanel;
	}

	@OnInit
	public void onInit() {
		estado.definirPainelAcoesVisivel(true);
		estado.registrarAcoesPanel(acoesPanel);
		acoesPanel.definirAoResolverRumor(estado::solicitarResolucaoRumor);
		acoesPanel.definirAoResolverGloria(estado::solicitarResolucaoGloria);
		acoesPanel.definirAoResolverMissao(estado::solicitarResolucaoMissao);
		acoesPanel.definirAoObterRumor(estado::solicitarObterRumor);
		acoesPanel.definirAoEnterrarOuro(estado::solicitarEnterrarOuro);
		acoesPanel.definirAbrirMenuAcoes(estado::solicitarAbrirMenuAcoes);
		acoesPanel.definirAbrirMenuZona(estado::solicitarAbrirMenuZona);
		iniciarOuvinte();
		aplicarCache();
	}

	@OnChange
	public void onChange() {
		estado.definirPainelAcoesVisivel(true);
		estado.registrarAcoesPanel(acoesPanel);
		acoesPanel.definirAoResolverRumor(estado::solicitarResolucaoRumor);
		acoesPanel.definirAoResolverGloria(estado::solicitarResolucaoGloria);
		acoesPanel.definirAoResolverMissao(estado::solicitarResolucaoMissao);
		acoesPanel.definirAoObterRumor(estado::solicitarObterRumor);
		acoesPanel.definirAoEnterrarOuro(estado::solicitarEnterrarOuro);
		acoesPanel.definirAbrirMenuAcoes(estado::solicitarAbrirMenuAcoes);
		acoesPanel.definirAbrirMenuZona(estado::solicitarAbrirMenuZona);
		iniciarOuvinte();
		aplicarCache();
	}

	@OnHide
	public void onHide() {
		estado.definirPainelAcoesVisivel(false);
		estado.removerAcoesPanel(acoesPanel);
		pararOuvinte();
	}

	@OnDispose
	public void onDispose() {
		estado.definirPainelAcoesVisivel(false);
		estado.removerAcoesPanel(acoesPanel);
		pararOuvinte();
	}

	private void iniciarOuvinte() {
		if (ouvindo) {
			return;
		}
		if (ouvinte == null) {
			ouvinte = new BarramentoRede.Ouvinte() {
				@Override
				public void aoReceber(Envelope envelope) {
					acoesPanel.aoReceber(envelope);
					if (envelope.tipo() == TipoMensagem.ESTADO_PARTIDA) {
						acoesPanel.atualizar(envelope.payload());
					}
				}

				@Override
				public void aoMudarEstado(BarramentoRede.EstadoConexao estadoConexao, String detalhe) {
					acoesPanel.atualizarEstadoConexao(estadoConexao, detalhe);
				}
			};
		}
		estado.rede().barramento().adicionarOuvinte(ouvinte);
		ouvindo = true;
	}

	private void pararOuvinte() {
		if (!ouvindo || ouvinte == null) {
			return;
		}
		estado.rede().barramento().removerOuvinte(ouvinte);
		ouvindo = false;
	}

	private void aplicarCache() {
		JsonObject payload = estado.ultimoEstadoPartida();
		if (payload != null) {
			acoesPanel.atualizar(payload);
		}
		acoesPanel.atualizarEstadoConexao(estado.ultimoEstadoConexao(), estado.ultimoDetalheConexao());
	}
}
