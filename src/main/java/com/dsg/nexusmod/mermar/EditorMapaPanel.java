package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

/**
 * Painel do editor de desenvolvimento do {@code mapa.xml}: lista as zonas,
 * permite alternar entre posicionar a zona e o porto e converte o clique na
 * prévia do tabuleiro em coordenadas da arte.
 */
final class EditorMapaPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	enum Alvo {
		ZONA, PORTO
	}

	private final transient MapaXmlEditor editor;
	private final EditorMapaPrevia previa;
	private final DefaultListModel<MapaXmlEditor.ZonaEditor> modeloZonas = new DefaultListModel<>();
	private final JList<MapaXmlEditor.ZonaEditor> listaZonas = new JList<>();
	private final JRadioButton radioZona = new JRadioButton("Posicionar zona", true);
	private final JRadioButton radioPorto = new JRadioButton("Posicionar porto");
	private final JLabel caminhoLabel = new JLabel();
	private final JLabel labelZona = new JLabel("Zona: —");
	private final JLabel labelPorto = new JLabel("Porto: —");
	private final JLabel statusLabel = new JLabel("Selecione uma zona na lista e clique no tabuleiro.");
	private final JButton salvarButton = new JButton("Salvar mapa.xml");
	private final JButton recarregarButton = new JButton("Recarregar");

	EditorMapaPanel(MapaXmlEditor editor) {
		this.editor = editor;
		this.previa = new EditorMapaPrevia(editor);
		setLayout(new BorderLayout(8, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		previa.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e)) {
					clicarNoMapa(e.getX(), e.getY());
				}
			}
		});
		add(previa, BorderLayout.CENTER);
		add(criarLateral(), BorderLayout.WEST);
		atualizarLista();
	}

	private JComponent criarLateral() {
		JPanel lateral = new JPanel();
		lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
		lateral.setPreferredSize(new Dimension(300, 640));
		lateral.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

		JLabel titulo = new JLabel("Editor de mapa (mapa.xml)");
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

		JLabel instrucao = new JLabel(
				"<html>Selecione a zona, escolha <b>zona</b> ou <b>porto</b> e clique no tabuleiro.</html>");
		instrucao.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(instrucao);
		lateral.add(Box.createVerticalStrut(6));

		listaZonas.setModel(modeloZonas);
		listaZonas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listaZonas.setCellRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
					boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof MapaXmlEditor.ZonaEditor zona) {
					String porto = zona.porto().replace("\\n", " ").replace('\n', ' ').trim();
					setText(zona.id() + " — " + zona.nome()
							+ (zona.possuiPorto() ? " · " + porto : " · sem porto"));
				}
				return this;
			}
		});
		listaZonas.addListSelectionListener(evento -> {
			if (!evento.getValueIsAdjusting()) {
				atualizarSelecao();
			}
		});
		JScrollPane rolagem = new JScrollPane(listaZonas);
		rolagem.setPreferredSize(new Dimension(280, 360));
		rolagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));
		rolagem.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(rolagem);
		lateral.add(Box.createVerticalStrut(6));

		ButtonGroup grupo = new ButtonGroup();
		grupo.add(radioZona);
		grupo.add(radioPorto);
		radioZona.addActionListener(evento -> atualizarSelecao());
		radioPorto.addActionListener(evento -> atualizarSelecao());
		radioZona.setAlignmentX(Component.LEFT_ALIGNMENT);
		radioPorto.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(radioZona);
		lateral.add(radioPorto);
		lateral.add(Box.createVerticalStrut(6));

		labelZona.setAlignmentX(Component.LEFT_ALIGNMENT);
		labelPorto.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(labelZona);
		lateral.add(labelPorto);
		lateral.add(Box.createVerticalStrut(8));

		salvarButton.addActionListener(evento -> salvar());
		recarregarButton.addActionListener(evento -> recarregar());
		JPanel botoes = new JPanel(new GridLayout(1, 2, 6, 0));
		botoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		botoes.setAlignmentX(Component.LEFT_ALIGNMENT);
		botoes.add(salvarButton);
		botoes.add(recarregarButton);
		lateral.add(botoes);
		lateral.add(Box.createVerticalStrut(8));

		statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		lateral.add(statusLabel);
		lateral.add(Box.createVerticalGlue());
		return lateral;
	}

	private void atualizarLista() {
		modeloZonas.clear();
		for (MapaXmlEditor.ZonaEditor zona : editor.zonas()) {
			modeloZonas.addElement(zona);
		}
		if (!modeloZonas.isEmpty()) {
			listaZonas.setSelectedIndex(0);
		}
		atualizarSelecao();
	}

	void selecionarZona(String id) {
		if (id == null) {
			return;
		}
		for (int i = 0; i < modeloZonas.size(); i++) {
			if (modeloZonas.get(i).id().equalsIgnoreCase(id.trim())) {
				listaZonas.setSelectedIndex(i);
				return;
			}
		}
	}

	MapaXmlEditor.ZonaEditor zonaSelecionada() {
		return listaZonas.getSelectedValue();
	}

	void definirAlvo(Alvo alvo) {
		if (alvo == Alvo.PORTO) {
			MapaXmlEditor.ZonaEditor zona = zonaSelecionada();
			if (zona == null || !zona.possuiPorto()) {
				radioZona.setSelected(true);
				definirStatus("Selecione uma zona com porto para posicionar o porto.");
				atualizarSelecao();
				return;
			}
			radioPorto.setSelected(true);
		} else {
			radioZona.setSelected(true);
		}
		atualizarSelecao();
	}

	Alvo alvo() {
		return radioPorto.isSelected() ? Alvo.PORTO : Alvo.ZONA;
	}

	void clicarNoMapa(int x, int y) {
		MapaXmlEditor.ZonaEditor zona = zonaSelecionada();
		if (zona == null) {
			definirStatus("Selecione uma zona na lista antes de clicar no tabuleiro.");
			return;
		}
		double[] arte = previa.converterParaArte(x, y);
		if (arte == null) {
			definirStatus("Clique dentro da área do mapa.");
			return;
		}
		int arteX = (int) Math.round(arte[0]);
		int arteY = (int) Math.round(arte[1]);
		if (alvo() == Alvo.PORTO) {
			if (!zona.possuiPorto()) {
				definirStatus("A zona " + zona.id() + " não possui porto.");
				return;
			}
			editor.moverPorto(zona.id(), arteX, arteY);
			definirStatus("Porto " + zona.portoId() + " (" + zona.id() + ") posicionado em x=" + arteX
					+ ", y=" + arteY + " — não salvo");
		} else {
			editor.moverZona(zona.id(), arteX, arteY);
			definirStatus("Zona " + zona.id() + " posicionada em x=" + arteX + ", y=" + arteY + " — não salvo");
		}
		atualizarSelecao();
		previa.repaint();
	}

	private void atualizarSelecao() {
		MapaXmlEditor.ZonaEditor zona = zonaSelecionada();
		if (zona == null) {
			labelZona.setText("Zona: —");
			labelPorto.setText("Porto: —");
			radioPorto.setEnabled(false);
			previa.definirSelecao("", radioPorto.isSelected());
			return;
		}
		labelZona.setText("Zona: x=" + formatar(zona.x()) + ", y=" + formatar(zona.y()));
		if (zona.possuiPorto()) {
			String portoX = zona.portoX() == null ? "—" : formatar(zona.portoX());
			String portoY = zona.portoY() == null ? "—" : formatar(zona.portoY());
			labelPorto.setText("Porto " + zona.portoId() + ": x=" + portoX + ", y=" + portoY);
			radioPorto.setEnabled(true);
		} else {
			labelPorto.setText("Porto: — (zona sem porto)");
			radioPorto.setEnabled(false);
			if (radioPorto.isSelected()) {
				radioZona.setSelected(true);
			}
		}
		previa.definirSelecao(zona.id(), radioPorto.isSelected());
	}

	void salvar() {
		try {
			editor.salvar();
			atualizarSelecao();
			definirStatus("Salvo em " + editor.arquivo());
		} catch (IOException e) {
			definirStatus("Erro ao salvar: " + e.getMessage());
		}
	}

	void recarregar() {
		String selecionada = zonaSelecionada() == null ? "" : zonaSelecionada().id();
		try {
			editor.carregar();
			modeloZonas.clear();
			for (MapaXmlEditor.ZonaEditor zona : editor.zonas()) {
				modeloZonas.addElement(zona);
			}
			if (!selecionada.isBlank() && zona(selecionada) == null) {
				listaZonas.clearSelection();
			}
			if (!selecionada.isBlank()) {
				selecionarZona(selecionada);
			} else if (!modeloZonas.isEmpty()) {
				listaZonas.setSelectedIndex(0);
			}
			atualizarSelecao();
			definirStatus("Recarregado de " + editor.arquivo());
		} catch (IOException e) {
			definirStatus("Erro ao recarregar: " + e.getMessage());
		}
	}

	private MapaXmlEditor.ZonaEditor zona(String id) {
		for (int i = 0; i < modeloZonas.size(); i++) {
			if (modeloZonas.get(i).id().equalsIgnoreCase(id)) {
				return modeloZonas.get(i);
			}
		}
		return null;
	}

	private void definirStatus(String texto) {
		statusLabel.setText(texto == null ? "" : texto);
		statusLabel.setToolTipText(texto);
	}

	String status() {
		return statusLabel.getText();
	}

	MapaXmlEditor editor() {
		return editor;
	}

	EditorMapaPrevia previa() {
		return previa;
	}

	private static String formatar(double valor) {
		if (valor == Math.rint(valor) && Math.abs(valor) < 1_000_000_000d) {
			return Long.toString(Math.round(valor));
		}
		return BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
	}
}
