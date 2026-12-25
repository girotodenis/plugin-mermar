package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;

/**
 * Controller das telas de catálogo do menu Mermar (Eventos, Glória, Carga,
 * Missões, Rumores e Barcos). A tela exibe o catálogo estático em cartões e
 * não depende do estado de rede da partida.
 */
final class MermarCartasCatalogoController implements ControllerContent<JPanel> {

	private final CartasCatalogoPanel cartasPanel;
	private final JPanel panel = new JPanel(new BorderLayout());

	MermarCartasCatalogoController(Catalogo catalogo, TipoCarta tipo) {
		this(new CartasCatalogoPanel(catalogo, tipo));
	}

	MermarCartasCatalogoController(Catalogo catalogo) {
		this(new CartasCatalogoPanel(catalogo));
	}

	MermarCartasCatalogoController(CartasCatalogoPanel cartasPanel) {
		this.cartasPanel = cartasPanel;
		JScrollPane rolagem = new JScrollPane(cartasPanel);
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

	CartasCatalogoPanel cartasPanel() {
		return cartasPanel;
	}
}
