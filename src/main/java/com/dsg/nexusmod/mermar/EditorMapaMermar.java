package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Editor de desenvolvimento do {@code mapa.xml}. Execute {@link #main(String[])}
 * pela IDE para abrir uma janela separada; aceita opcionalmente o caminho do
 * {@code mapa.xml} como primeiro argumento (por padrão procura o arquivo do
 * módulo {@code plugin-mermar} a partir do diretório atual).
 */
public final class EditorMapaMermar {

	private EditorMapaMermar() {
	}

	public static void main(String[] args) {
		Path arquivo = args != null && args.length > 0 && args[0] != null && !args[0].isBlank()
				? Path.of(args[0]).toAbsolutePath().normalize()
				: MapaXmlEditor.resolverArquivoPadrao();
		SwingUtilities.invokeLater(() -> abrir(arquivo));
	}

	private static void abrir(Path arquivo) {
		if (!Files.isRegularFile(arquivo)) {
			JOptionPane.showMessageDialog(null,
					"Arquivo mapa.xml não encontrado:\n" + arquivo
							+ "\n\nExecute a partir da raiz do projeto ou informe o caminho como argumento.",
					"Editor de mapa", JOptionPane.ERROR_MESSAGE);
			return;
		}
		try {
			MapaXmlEditor editor = new MapaXmlEditor(arquivo);
			EditorMapaPanel painel = new EditorMapaPanel(editor);
			JFrame janela = new JFrame("Editor de mapa — " + arquivo.getFileName());
			janela.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			janela.setLayout(new BorderLayout());
			janela.add(painel, BorderLayout.CENTER);
			janela.setPreferredSize(new Dimension(1180, 760));
			janela.pack();
			janela.setMinimumSize(new Dimension(820, 560));
			janela.setLocationRelativeTo(null);
			janela.setVisible(true);
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Não foi possível abrir o editor: " + e.getMessage(),
					"Editor de mapa", JOptionPane.ERROR_MESSAGE);
		}
	}
}
