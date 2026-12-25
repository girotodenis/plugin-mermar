package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.ui.ScreenDefinition;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Tela dedicada da Sala em rede: hospeda o {@link SalaPanel} e reaplica o
 * estado de sala/conexão em cache ao alternar de menu.
 */
final class MermarSalaController implements ControllerContent<JPanel> {

	private final MermarEstadoJogo estado;
	private final SalaPanel salaPanel;
	private final JPanel panel = new JPanel(new BorderLayout());
	private UiHost host;

	MermarSalaController() {
		this(new MermarEstadoJogo(CatalogoXml.carregar()));
	}

	MermarSalaController(MermarEstadoJogo estado) {
		this(estado, new SalaPanel(estado.rede(), estado::limparCache, estado::modoCapitaes,
				estado::quantidadeJogadoresTeste, estado::draftCapitaesAtivo));
	}

	MermarSalaController(MermarEstadoJogo estado, SalaPanel salaPanel) {
		this.estado = estado;
		this.salaPanel = salaPanel;
		salaPanel.definirNotificador(estado.notificador());
		salaPanel.definirAoIrParaTelaJogo(this::abrirTelaJogo);
		JScrollPane rolagem = new JScrollPane(salaPanel);
		rolagem.setBorder(null);
		rolagem.getVerticalScrollBar().setUnitIncrement(16);
		panel.add(rolagem, BorderLayout.CENTER);
	}

	@Override
	public JPanel getPanel() {
		return panel;
	}

	SalaPanel salaPanel() {
		return salaPanel;
	}

	@OnInit
	public void onInit(UiHost host) {
		this.host = host;
		salaPanel.iniciar();
		salaPanel.aplicarEstadoCache(estado);
	}

	@OnChange
	public void onChange(UiHost host) {
		this.host = host;
		salaPanel.iniciar();
		salaPanel.aplicarEstadoCache(estado);
	}

	@OnHide
	public void onHide() {
		// A sessão de rede permanece ativa ao alternar de menu.
		this.host = null;
	}

	@OnDispose
	public void onDispose() {
		salaPanel.parar();
		this.host = null;
	}

	private void abrirTelaJogo() {
		UiHost atual = host;
		if (atual == null) {
			return;
		}
		ScreenDefinition jogo = MermarTelaProvider.telaJogo(() -> estado);
		atual.openScreen(jogo);
	}
}
