package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ClientePartida;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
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
	private BarramentoRede.Ouvinte ouvinte;
	private boolean ouvindo;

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
		if (ouvindo) {
			return;
		}
		if (ouvinte == null) {
			ouvinte = new BarramentoRede.Ouvinte() {
				@Override
				public void aoReceber(Envelope envelope) {
					if (envelope.tipo() == TipoMensagem.ESTADO_PARTIDA) {
						aplicarPartida(envelope.payload());
					} else if (envelope.tipo() == TipoMensagem.ESTADO_SALA) {
						aplicarSala(envelope.payload());
					}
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
		aplicarPartida(estado.ultimoEstadoPartida());
	}

	private void aplicarPartida(JsonObject payload) {
		capitaesPanel.atualizar(payload, estado.ultimoEstadoSala(), meuId(), meuNome());
	}

	private void aplicarSala(JsonObject salaPayload) {
		capitaesPanel.atualizar(estado.ultimoEstadoPartida(), salaPayload, meuId(), meuNome());
	}

	private String meuId() {
		ClientePartida cliente = estado.rede().cliente();
		if (cliente == null || cliente.idJogador() == null) {
			return "";
		}
		return cliente.idJogador();
	}

	private String meuNome() {
		ClientePartida cliente = estado.rede().cliente();
		String nome = cliente == null ? null : cliente.nome();
		return nome == null ? "" : nome;
	}
}
