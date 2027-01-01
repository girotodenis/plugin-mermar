package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.mermar.apresentacao.isometrica.Ponto2D;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PortoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.ZonaIsometrica;
import com.dsg.nexusmod.mermar.EditorIsometricoPrevia.Selecao;
import com.dsg.nexusmod.mermar.EditorIsometricoPrevia.TipoSelecao;

/**
 * Painel Swing/EDT do editor de desenvolvimento do layout isométrico: lista
 * lateral com zonas, portos, handles de navios/NPCs e âncora do mercador, prévia com câmera
 * em fit contain para o editor ("Ver tudo", zoom na roda, pan com botão
 * direito/meio ou arrastando o fundo), arraste dos itens selecionados com snap
 * opcional (grade 10, padrão desligado), salvar/recarregar/descartar com
 * confirmação de alterações não salvas. Toda validação/persistência fica em
 * {@link MapaIsometricoEditor}.
 */
final class EditorIsometricoPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private record ItemLista(Selecao selecao, String rotulo) {
		@Override
		public String toString() {
			return rotulo;
		}
	}

	private final transient MapaIsometricoEditor editor;
	private final EditorIsometricoPrevia previa;
	private final DefaultListModel<ItemLista> modeloItens = new DefaultListModel<>();
	private final JList<ItemLista> listaItens = new JList<>(modeloItens);
	private final JCheckBox snapCheck = new JCheckBox("Snap grade 10", false);
	private final JLabel caminhoLabel = new JLabel();
	private final JLabel infoSelecionada = new JLabel("Seleção: —");
	private final JLabel statusLabel = new JLabel("Selecione uma zona, porto ou slot na lista ou no mapa.");
	private final JLabel coordenadasLabel = new JLabel("Cursor: —");
	private final JButton salvarButton = new JButton("Salvar JSON");
	private final JButton recarregarButton = new JButton("Recarregar");
	private final JButton descartarButton = new JButton("Descartar");

	private Selecao selecaoAtual;
	private Selecao arrastandoSelecao;
	private double arrasteOffsetX;
	private double arrasteOffsetY;
	private boolean arrastandoMapa;
	private int ultimoMouseX;
	private int ultimoMouseY;
	private double[] cursorMundo;
	private boolean atualizandoLista;

	EditorIsometricoPanel(MapaIsometricoEditor editor) {
		this.editor = editor;
		this.previa = new EditorIsometricoPrevia(editor);
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		instalarOuvintesPrevia();
		add(previa, BorderLayout.CENTER);
		add(criarLateral(), BorderLayout.WEST);
		add(criarRodape(), BorderLayout.SOUTH);
		instalarAtalhos();
		setFocusable(true);
		reconstruirItens(null);
	}

	private JComponent criarLateral() {
		JPanel lateral = new JPanel();
		lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
		lateral.setPreferredSize(new Dimension(330, 640));
		lateral.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

		JLabel titulo = new JLabel("Editor do layout isométrico");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(titulo);
		lateral.add(Box.createVerticalStrut(4));

		caminhoLabel.setText(editor.arquivo().toString());
		caminhoLabel.setToolTipText(editor.arquivo().toString());
		caminhoLabel.setFont(caminhoLabel.getFont().deriveFont(10f));
		caminhoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(caminhoLabel);
		lateral.add(Box.createVerticalStrut(6));

		JLabel instrucao = new JLabel("<html>Selecione na lista ou clique no mapa. Arraste o item "
				+ "selecionado; arraste o fundo ou use botão direito/meio para pan; roda do mouse dá zoom. "
				+ "Cada movimento é validado antes de aplicar.</html>");
		instrucao.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(instrucao);
		lateral.add(Box.createVerticalStrut(6));

		listaItens.setModel(modeloItens);
		listaItens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listaItens.setCellRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
					boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof ItemLista item) {
					setText(item.rotulo());
				}
				return this;
			}
		});
		listaItens.addListSelectionListener(evento -> {
			if (!evento.getValueIsAdjusting() && !atualizandoLista) {
				ItemLista item = listaItens.getSelectedValue();
				if (item != null) {
					selecaoAtual = item.selecao();
					previa.definirSelecao(selecaoAtual);
					atualizarInfoSelecao();
					atualizarCoordenadas();
				}
			}
		});
		JScrollPane rolagem = new JScrollPane(listaItens);
		rolagem.setPreferredSize(new Dimension(310, 360));
		rolagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 440));
		rolagem.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(rolagem);
		lateral.add(Box.createVerticalStrut(6));

		snapCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
		snapCheck.setToolTipText("Arredonda coordenadas de mundo para múltiplos de 10 (padrão desligado)");
		snapCheck.addActionListener(evento -> {
			editor.definirSnapAtivo(snapCheck.isSelected());
			definirStatus("Snap em grade de 10 " + (snapCheck.isSelected() ? "ativado" : "desativado"));
		});
		lateral.add(snapCheck);
		lateral.add(Box.createVerticalStrut(6));

		JPanel zoom = new JPanel(new GridLayout(1, 3, 4, 0));
		zoom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		zoom.setAlignmentX(Component.LEFT_ALIGNMENT);
		JButton mais = new JButton("+");
		JButton menos = new JButton("-");
		JButton fit = new JButton("Ver tudo");
		mais.setToolTipText("Zoom (+): tecla +");
		menos.setToolTipText("Zoom (-): tecla -");
		fit.setToolTipText("Ver tudo (fit contain do mapa inteiro): tecla 0/Home");
		mais.addActionListener(evento -> {
			previa.zoomNoCentro(1.2);
			atualizarCoordenadas();
		});
		menos.addActionListener(evento -> {
			previa.zoomNoCentro(1.0 / 1.2);
			atualizarCoordenadas();
		});
		fit.addActionListener(evento -> verTudo());
		zoom.add(mais);
		zoom.add(menos);
		zoom.add(fit);
		lateral.add(zoom);
		lateral.add(Box.createVerticalStrut(8));

		salvarButton.addActionListener(evento -> salvar());
		recarregarButton.addActionListener(evento -> recarregar());
		descartarButton.addActionListener(evento -> descartar());
		JPanel botoes = new JPanel(new GridLayout(1, 3, 4, 0));
		botoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		botoes.setAlignmentX(Component.LEFT_ALIGNMENT);
		botoes.add(salvarButton);
		botoes.add(recarregarButton);
		botoes.add(descartarButton);
		lateral.add(botoes);
		lateral.add(Box.createVerticalStrut(8));

		infoSelecionada.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(infoSelecionada);
		lateral.add(Box.createVerticalGlue());
		return lateral;
	}

	private JComponent criarRodape() {
		JPanel rodape = new JPanel(new BorderLayout(12, 0));
		rodape.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
		rodape.add(statusLabel, BorderLayout.CENTER);
		rodape.add(coordenadasLabel, BorderLayout.EAST);
		return rodape;
	}

	private void instalarOuvintesPrevia() {
		previa.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				ultimoMouseX = e.getX();
				ultimoMouseY = e.getY();
				atualizarCursor(e.getX(), e.getY());
				if (SwingUtilities.isRightMouseButton(e) || SwingUtilities.isMiddleMouseButton(e)) {
					arrastandoMapa = true;
					return;
				}
				if (!SwingUtilities.isLeftMouseButton(e)) {
					return;
				}
				Selecao hit = previa.selecionarEm(e.getX(), e.getY());
				if (hit != null) {
					selecionarSelecao(hit, true);
					double[] mundo = previa.converterParaMundo(e.getX(), e.getY());
					double[] item = coordenadasSelecao(hit);
					if (mundo != null && item != null) {
						arrastandoSelecao = hit;
						arrasteOffsetX = item[0] - mundo[0];
						arrasteOffsetY = item[1] - mundo[1];
						return;
					}
				}
				arrastandoMapa = true;
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				arrastandoMapa = false;
				arrastandoSelecao = null;
				atualizarCursor(e.getX(), e.getY());
			}

			@Override
			public void mouseExited(MouseEvent e) {
				previa.definirHover(null);
				cursorMundo = null;
				atualizarCoordenadas();
			}
		});
		previa.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseMoved(MouseEvent e) {
				atualizarCursor(e.getX(), e.getY());
				previa.definirHover(previa.selecionarEm(e.getX(), e.getY()));
			}

			@Override
			public void mouseDragged(MouseEvent e) {
				atualizarCursor(e.getX(), e.getY());
				if (arrastandoMapa) {
					int dx = e.getX() - ultimoMouseX;
					int dy = e.getY() - ultimoMouseY;
					previa.pan(dx, dy);
					ultimoMouseX = e.getX();
					ultimoMouseY = e.getY();
					atualizarCursor(e.getX(), e.getY());
					return;
				}
				if (arrastandoSelecao != null) {
					double[] mundo = previa.converterParaMundo(e.getX(), e.getY());
					if (mundo == null) {
						return;
					}
					boolean movido = moverSelecaoPara(mundo[0] + arrasteOffsetX, mundo[1] + arrasteOffsetY);
					if (!movido) {
						arrastandoSelecao = null;
					}
				}
			}
		});
		previa.addMouseWheelListener((MouseWheelEvent e) -> {
			double fator = e.getWheelRotation() < 0 ? 1.1 : 1.0 / 1.1;
			previa.zoomEmCursor(e.getX(), e.getY(), fator);
			atualizarCursor(e.getX(), e.getY());
		});
	}

	private void instalarAtalhos() {
		var inputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
		var actionMap = getActionMap();
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK), "salvar");
		actionMap.put("salvar", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				salvar();
			}
		});
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, 0), "zoomMais");
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0), "zoomMais");
		actionMap.put("zoomMais", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				previa.zoomNoCentro(1.2);
				atualizarCoordenadas();
			}
		});
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, 0), "zoomMenos");
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0), "zoomMenos");
		actionMap.put("zoomMenos", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				previa.zoomNoCentro(1.0 / 1.2);
				atualizarCoordenadas();
			}
		});
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_0, 0), "fit");
		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_HOME, 0), "fit");
		actionMap.put("fit", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				verTudo();
			}
		});
	}

	void verTudo() {
		previa.resetCamera();
		atualizarCoordenadas();
		definirStatus("Ver tudo: mapa inteiro no fit contain");
	}

	private void reconstruirItens(Selecao manter) {
		atualizandoLista = true;
		try {
			modeloItens.clear();
			for (MapaIsometricoEditor.ZonaEditor zona : editor.zonas()) {
				modeloItens.addElement(new ItemLista(Selecao.zona(zona.id()),
						"Zona " + zona.id() + " — " + zona.nome()));
			}
			for (PortoIsometrico porto : editor.layout().portos()) {
				MapaIsometricoEditor.ZonaEditor zona = editor.zona(porto.zonaId());
				String nome = zona == null ? porto.zonaId() : zona.nome();
				modeloItens.addElement(new ItemLista(Selecao.porto(porto.id()),
						"Porto " + porto.id() + " — " + nome));
			}
			for (ZonaIsometrica zona : editor.layout().zonas()) {
				for (int i = 0; i < zona.ancorasNavio().size(); i++) {
					modeloItens.addElement(new ItemLista(Selecao.navio(zona.id(), i),
							"Zona " + zona.id() + " · navio " + (i + 1)));
				}
				for (int i = 0; i < zona.ancorasNpc().size(); i++) {
					modeloItens.addElement(new ItemLista(Selecao.npc(zona.id(), i),
							"Zona " + zona.id() + " · NPC " + (i + 1)));
				}
				modeloItens.addElement(new ItemLista(Selecao.mercador(zona.id()),
						"Zona " + zona.id() + " · mercador (slot fixo)"));
			}
		} finally {
			atualizandoLista = false;
		}
		Selecao alvo = manter != null && indiceDe(manter) >= 0 ? manter : primeiraSelecao();
		selecionarSelecao(alvo, false);
	}

	private Selecao primeiraSelecao() {
		for (int i = 0; i < modeloItens.size(); i++) {
			return modeloItens.get(i).selecao();
		}
		return null;
	}

	private int indiceDe(Selecao selecao) {
		if (selecao == null) {
			return -1;
		}
		for (int i = 0; i < modeloItens.size(); i++) {
			if (modeloItens.get(i).selecao().equals(selecao)) {
				return i;
			}
		}
		return -1;
	}

	void selecionarSelecao(Selecao selecao, boolean rolar) {
		if (selecao == null) {
			return;
		}
		int indice = indiceDe(selecao);
		if (indice < 0) {
			return;
		}
		selecaoAtual = selecao;
		atualizandoLista = true;
		try {
			if (listaItens.getSelectedIndex() != indice) {
				listaItens.setSelectedIndex(indice);
			}
			if (rolar) {
				listaItens.ensureIndexIsVisible(indice);
			}
		} finally {
			atualizandoLista = false;
		}
		previa.definirSelecao(selecao);
		double[] foco = coordenadasSelecao(selecao);
		if (foco != null) {
			previa.garantirVisivel(foco[0], foco[1]);
		}
		atualizarInfoSelecao();
		atualizarCoordenadas();
	}

	void selecionarZona(String id) {
		selecionarSelecao(Selecao.zona(id), true);
	}

	void selecionarPorto(String portoId) {
		selecionarSelecao(Selecao.porto(portoId), true);
	}

	void selecionarNavio(String zonaId, int indice) {
		selecionarSelecao(Selecao.navio(zonaId, indice), true);
	}

	void selecionarNpc(String zonaId, int indice) {
		selecionarSelecao(Selecao.npc(zonaId, indice), true);
	}

	void selecionarMercador(String zonaId) {
		selecionarSelecao(Selecao.mercador(zonaId), true);
	}

	Selecao selecaoAtual() {
		return selecaoAtual;
	}

	boolean snapAtivo() {
		return editor.snapAtivo();
	}

	void definirSnap(boolean ativo) {
		snapCheck.setSelected(ativo);
		editor.definirSnapAtivo(ativo);
	}

	/**
	 * Move o item selecionado para a coordenada de mundo informada (usado pelo
	 * arraste e pelos testes; snap do editor é aplicado internamente).
	 */
	boolean moverSelecaoPara(double mundoX, double mundoY) {
		Selecao sel = selecaoAtual;
		if (sel == null) {
			definirStatus("Selecione um item antes de mover.");
			return false;
		}
		boolean ok = switch (sel.tipo()) {
			case ZONA -> editor.moverAncoraZona(sel.id(), mundoX, mundoY);
			case PORTO -> editor.moverPorto(sel.id(), mundoX, mundoY);
			case NAVIO -> editor.moverAncoraNavio(sel.id(), sel.indice(), mundoX, mundoY);
			case NPC -> editor.moverAncoraNpc(sel.id(), sel.indice(), mundoX, mundoY);
			case MERCADOR -> editor.moverAncoraMercador(sel.id(), mundoX, mundoY);
		};
		if (!ok) {
			definirStatus("Movimento inválido: " + editor.ultimoErro());
			atualizarInfoSelecao();
			atualizarCoordenadas();
			return false;
		}
		double[] atual = coordenadasSelecao(sel);
		if (atual != null) {
			definirStatus(descricaoItem(sel) + " posicionado em x=" + formatar(atual[0]) + ", y="
					+ formatar(atual[1]) + " — não salvo");
		}
		atualizarInfoSelecao();
		atualizarCoordenadas();
		previa.repaint();
		return true;
	}

	void clicarNoMapa(int x, int y) {
		if (x < 0 || y < 0 || x >= previa.getWidth() || y >= previa.getHeight()) {
			definirStatus("Clique dentro da área do mapa.");
			return;
		}
		Selecao hit = previa.selecionarEm(x, y);
		if (hit == null) {
			definirStatus("Nenhum item do layout sob o cursor.");
			return;
		}
		selecionarSelecao(hit, true);
		definirStatus("Selecionado: " + descricaoItem(hit));
	}

	private void atualizarCursor(int x, int y) {
		cursorMundo = previa.converterParaMundo(x, y);
		atualizarCoordenadas();
	}

	private void atualizarInfoSelecao() {
		if (selecaoAtual == null) {
			infoSelecionada.setText("Seleção: —");
			return;
		}
		double[] coords = coordenadasSelecao(selecaoAtual);
		if (coords == null) {
			infoSelecionada.setText(descricaoItem(selecaoAtual) + ": —");
			return;
		}
		infoSelecionada.setText(descricaoItem(selecaoAtual) + ": x=" + formatar(coords[0]) + ", y="
				+ formatar(coords[1]));
	}

	private void atualizarCoordenadas() {
		String cursor = cursorMundo == null ? "—"
				: "x=" + formatar(cursorMundo[0]) + ", y=" + formatar(cursorMundo[1]);
		String sel = selecaoAtual == null ? "—" : infoSelecionada.getText();
		coordenadasLabel.setText("Cursor (mundo): " + cursor + "  |  " + sel);
	}

	private String descricaoItem(Selecao sel) {
		return switch (sel.tipo()) {
			case ZONA -> "Zona " + sel.id();
			case PORTO -> "Porto " + sel.id();
			case NAVIO -> "Zona " + sel.id() + " · navio " + (sel.indice() + 1);
			case NPC -> "Zona " + sel.id() + " · NPC " + (sel.indice() + 1);
			case MERCADOR -> "Zona " + sel.id() + " · mercador (slot fixo)";
		};
	}

	private double[] coordenadasSelecao(Selecao sel) {
		if (sel == null) {
			return null;
		}
		return switch (sel.tipo()) {
			case ZONA -> editor.layout().zona(sel.id()).map(z -> new double[] { z.ancora().x(), z.ancora().y() })
					.orElse(null);
			case PORTO -> editor.layout().porto(sel.id())
					.map(p -> new double[] { p.ancora().x(), p.ancora().y() }).orElse(null);
			case NAVIO -> {
				ZonaIsometrica zona = editor.layout().zona(sel.id()).orElse(null);
				if (zona == null || sel.indice() >= zona.ancorasNavio().size()) {
					yield null;
				}
				Ponto2D ponto = zona.ancorasNavio().get(sel.indice());
				yield new double[] { ponto.x(), ponto.y() };
			}
			case NPC -> {
				ZonaIsometrica zona = editor.layout().zona(sel.id()).orElse(null);
				if (zona == null || sel.indice() >= zona.ancorasNpc().size()) {
					yield null;
				}
				Ponto2D ponto = zona.ancorasNpc().get(sel.indice());
				yield new double[] { ponto.x(), ponto.y() };
			}
			case MERCADOR -> editor.layout().ancoraMercador(sel.id())
					.map(p -> new double[] { p.x(), p.y() }).orElse(null);
		};
	}

	void salvar() {
		try {
			editor.salvar();
			atualizarInfoSelecao();
			atualizarCoordenadas();
			previa.repaint();
			definirStatus("Salvo em " + editor.arquivo());
		} catch (IOException | RuntimeException e) {
			definirStatus("Erro ao salvar: " + e.getMessage());
		}
	}

	void recarregar() {
		if (!confirmarDescarte("Recarregar do disco")) {
			return;
		}
		Selecao manter = selecaoAtual;
		try {
			editor.recarregar();
			reconstruirItens(manter);
			previa.repaint();
			definirStatus("Recarregado de " + editor.arquivo());
		} catch (IOException | RuntimeException e) {
			definirStatus("Erro ao recarregar: " + e.getMessage());
		}
	}

	void descartar() {
		if (!confirmarDescarte("Descartar alterações")) {
			return;
		}
		Selecao manter = selecaoAtual;
		try {
			editor.descartar();
			reconstruirItens(manter);
			previa.repaint();
			definirStatus("Alterações descartadas; recarregado de " + editor.arquivo());
		} catch (IOException | RuntimeException e) {
			definirStatus("Erro ao descartar: " + e.getMessage());
		}
	}

	private boolean confirmarDescarte(String acao) {
		if (!editor.alterado() || GraphicsEnvironment.isHeadless()) {
			return true;
		}
		int resposta = JOptionPane.showConfirmDialog(this,
				"Há alterações não salvas. Deseja continuar e " + acao.toLowerCase() + "?",
				acao, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		return resposta == JOptionPane.YES_OPTION;
	}

	private void definirStatus(String texto) {
		statusLabel.setText(texto == null ? "" : texto);
		statusLabel.setToolTipText(texto);
	}

	String status() {
		return statusLabel.getText();
	}

	String coordenadas() {
		return coordenadasLabel.getText();
	}

	MapaIsometricoEditor editor() {
		return editor;
	}

	EditorIsometricoPrevia previa() {
		return previa;
	}

	private static String formatar(double valor) {
		if (valor == Math.rint(valor) && Math.abs(valor) < 1_000_000_000d) {
			return Long.toString(Math.round(valor));
		}
		return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
	}
}
