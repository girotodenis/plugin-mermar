package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Editor de desenvolvimento do layout isométrico
 * ({@code mapa-isometrico.json}). Execute {@link #main(String[])} pela IDE ou
 * pelo script {@code ./editoriso.sh}; aceita opcionalmente o caminho do JSON
 * como primeiro argumento (por padrão procura o arquivo do módulo
 * {@code mermar-apresentacao-isometrica} a partir do diretório atual).
 */
public final class EditorIsometricoMermar {

	private EditorIsometricoMermar() {
	}

	public static void main(String[] args) {
		Path arquivo = args != null && args.length > 0 && args[0] != null && !args[0].isBlank()
				? Path.of(args[0]).toAbsolutePath().normalize()
				: MapaIsometricoEditor.resolverArquivoPadrao();
		SwingUtilities.invokeLater(() -> abrir(arquivo));
	}

	private static void abrir(Path arquivo) {
		if (!Files.isRegularFile(arquivo)) {
			JOptionPane.showMessageDialog(null,
					"Arquivo de layout isométrico não encontrado:\n" + arquivo
							+ "\n\nExecute a partir da raiz do projeto ou informe o caminho como argumento.",
					"Editor do layout isométrico", JOptionPane.ERROR_MESSAGE);
			return;
		}
		try {
			MapaIsometricoEditor editor = new MapaIsometricoEditor(arquivo);
			EditorIsometricoPanel painel = new EditorIsometricoPanel(editor);
			JFrame janela = new JFrame("Editor do layout isométrico — " + arquivo.getFileName());
			janela.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			janela.setLayout(new BorderLayout());
			janela.add(painel, BorderLayout.CENTER);
			janela.setPreferredSize(new Dimension(1280, 800));
			janela.pack();
			janela.setMinimumSize(new Dimension(860, 560));
			janela.setLocationRelativeTo(null);
			janela.setVisible(true);
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null,
					"Não foi possível abrir o editor de layout isométrico: " + e.getMessage(),
					"Editor do layout isométrico", JOptionPane.ERROR_MESSAGE);
		}
	}
}
