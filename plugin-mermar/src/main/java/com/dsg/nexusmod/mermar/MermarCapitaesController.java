package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloSala;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Controller da tela de menu "Capitães": hospeda o {@link CapitaesPanel} e o
 * mantém sincronizado com o estado da partida e da sala em cache.
 */
final class MermarCapitaesController implements ControllerContent<JPanel> {

	private final MermarEstadoJogo estado;
	private final CapitaesPanel capitaesPanel;
	private final JPanel panel = new JPanel(new BorderLayout());
	private transient Assinatura assinatura;

	MermarCapitaesController() {
		this(new MermarEstadoJogo(CatalogoXml.carregar()));
	}

	MermarCapitaesController(MermarEstadoJogo estado) {
		this(estado, new CapitaesPanel(estado.catalogo()));
	}

	MermarCapitaesController(MermarEstadoJogo estado, CapitaesPanel capitaesPanel) {
		this.estado = estado;
		this.capitaesPanel = capitaesPanel;
		JScrollPane rolagem = new JScrollPane(capitaesPanel);
		rolagem.setBorder(null);
		rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagem.getVerticalScrollBar().setUnitIncrement(16);
		panel.add(rolagem, BorderLayout.CENTER);
	}

	@Override
	public JPanel getPanel() {
		return panel;
	}

	CapitaesPanel capitaesPanel() {
		return capitaesPanel;
	}

	@OnInit
	public void onInit() {
		iniciarOuvinte();
		aplicarCache();
	}

	@OnChange
	public void onChange() {
		iniciarOuvinte();
		aplicarCache();
	}

	@OnHide
	public void onHide() {
		pararOuvinte();
	}

	@OnDispose
	public void onDispose() {
		pararOuvinte();
	}

	private void iniciarOuvinte() {
		if (assinatura != null) {
			return;
		}
		assinatura = estado.controlador().assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				aplicarPartida(modelo);
			}

			@Override
			public void aoAtualizarSala(ModeloSala sala) {
				aplicarSala(sala);
			}
		});
	}

	private void pararOuvinte() {
		if (assinatura != null) {
			assinatura.cancelar();
			assinatura = null;
		}
	}

	private void aplicarCache() {
		aplicarPartida(estado.ultimoEstadoPartida());
	}

	private void aplicarPartida(ModeloPartida payload) {
		capitaesPanel.atualizar(payload == null ? null : payload.documento(), estadoSala(), meuId(), meuNome());
	}

	private void aplicarSala(ModeloSala sala) {
		ObjetoApresentacao salaPayload = sala == null || sala.snapshot() == null ? null
				: ObjetoApresentacao.de(sala.snapshot().paraJson());
		ModeloPartida partida = estado.ultimoEstadoPartida();
		capitaesPanel.atualizar(partida == null ? null : partida.documento(), salaPayload, meuId(), meuNome());
	}

	private ObjetoApresentacao estadoSala() {
		return estado.ultimoEstadoSala() == null ? null
				: ObjetoApresentacao.de(estado.ultimoEstadoSala().paraJson());
	}

	private String meuId() {
		String id = estado.controladorSala().meuId();
		return id == null ? "" : id;
	}

	private String meuNome() {
		ModeloPartida partida = estado.ultimoEstadoPartida();
		String id = meuId();
		if (partida != null && partida.nomesJogadores().containsKey(id)) {
			return partida.nomesJogadores().get(id);
		}
		return "";
	}
}
