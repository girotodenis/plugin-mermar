package com.dsg.nexusmod.mermar.dominio.testes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class FronteiraModoTesteTest {

	private static final Path RAIZ_MODULO = Path.of("src", "main", "java", "com", "dsg", "nexusmod", "mermar",
			"dominio", "testes");
	private static final Path RAIZ_FONTE = Path.of("mermar-core").resolve(RAIZ_MODULO);

	private static final String PACOTE_DOMINIO = "com.dsg.nexusmod.mermar.dominio";
	private static final String IMPORT_PARTIDA = PACOTE_DOMINIO + ".Partida";
	private static final List<String> PREFIXOS_PROIBIDOS = List.of(
			"com.dsg.nexusmod.mermar.aplicacao",
			"com.dsg.nexusmod.mermar.apresentacao",
			"com.dsg.nexusmod.mermar.ui",
			"com.dsg.nexusmod.mermar.tela",
			"com.dsg.nexusmod.mermar.recursos",
			"javax.swing",
			"java.awt",
			"com.formdev");

	private static final Pattern IMPORT = Pattern.compile("^\\s*import\\s+(?:static\\s+)?([\\w$.]+\\*?)\\s*;",
			Pattern.MULTILINE);

	@Test
	void pacoteDoModoTesteNaoImportaPartidaNemCamadasExternas() throws IOException {
		Path raiz = localizarRaiz();
		List<Path> arquivos = fontesJava(raiz);
		assertFalse(arquivos.isEmpty(), "nenhuma fonte Java encontrada em " + raiz.toAbsolutePath());
		List<String> violacoes = new ArrayList<>();
		for (Path arquivo : arquivos) {
			String relativo = raiz.relativize(arquivo).toString().replace('\\', '/');
			violacoes.addAll(violacoesDeFonte(relativo, Files.readString(arquivo)));
		}
		assertEquals(List.of(), violacoes,
				"fronteira de dominio.testes violada:\n" + String.join("\n", violacoes));
	}

	@Test
	void violacoesDeFonteDetectaPartidaECamadasExternas() {
		String fonte = """
				package com.dsg.nexusmod.mermar.dominio.testes;

				import com.dsg.nexusmod.mermar.dominio.Partida;
				import com.dsg.nexusmod.mermar.aplicacao.ServicoPartida;
				import javax.swing.JButton;

				class Exemplo {
					Partida partida;
					ServicoPartida servico;
					JButton botao;
				}
				""";
		assertEquals(List.of(
				"Exemplo.java: import proibido de Partida (" + IMPORT_PARTIDA + ")",
				"Exemplo.java: import proibido de camada externa (com.dsg.nexusmod.mermar.aplicacao.ServicoPartida)",
				"Exemplo.java: import proibido de camada externa (javax.swing.JButton)"),
				violacoesDeFonte("Exemplo.java", fonte));
	}

	@Test
	void importsPermitidosNaoGeramViolacoes() {
		String fonte = """
				package com.dsg.nexusmod.mermar.dominio.testes;

				import java.util.List;
				import java.util.Optional;

				import com.dsg.nexusmod.mermar.dominio.Carta;
				import com.dsg.nexusmod.mermar.dominio.TipoCarta;
				import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

				class Exemplo {
					List<Carta> cartas;
					Optional<Carta> carta;
					ObjetoJson json;
					TipoCarta tipo;
				}
				""";
		assertEquals(List.of(), violacoesDeFonte("Exemplo.java", fonte));
	}

	private static Path localizarRaiz() {
		if (Files.isDirectory(RAIZ_MODULO)) {
			return RAIZ_MODULO;
		}
		assertTrue(Files.isDirectory(RAIZ_FONTE), "raiz de fontes não encontrada: " + RAIZ_FONTE.toAbsolutePath());
		return RAIZ_FONTE;
	}

	private static List<String> violacoesDeFonte(String relativo, String conteudo) {
		List<String> violacoes = new ArrayList<>();
		Matcher importacao = IMPORT.matcher(conteudo);
		while (importacao.find()) {
			String nomeImport = importacao.group(1);
			if (importaPartida(nomeImport)) {
				violacoes.add(relativo + ": import proibido de Partida (" + nomeImport + ")");
			}
			if (importaExterno(nomeImport)) {
				violacoes.add(relativo + ": import proibido de camada externa (" + nomeImport + ")");
			}
		}
		return violacoes;
	}

	private static boolean importaPartida(String nomeImport) {
		String base = baseDoImport(nomeImport);
		if (nomeImport.equals(IMPORT_PARTIDA) || nomeImport.startsWith(IMPORT_PARTIDA + ".")) {
			return true;
		}
		return base.equals(PACOTE_DOMINIO)
				|| (nomeImport.endsWith(".*") && IMPORT_PARTIDA.startsWith(base + "."));
	}

	private static boolean importaExterno(String nomeImport) {
		String base = baseDoImport(nomeImport);
		for (String prefixo : PREFIXOS_PROIBIDOS) {
			if (base.equals(prefixo) || base.startsWith(prefixo + ".")) {
				return true;
			}
			if (nomeImport.endsWith(".*") && prefixo.startsWith(base + ".")) {
				return true;
			}
		}
		return false;
	}

	private static String baseDoImport(String nomeImport) {
		return nomeImport.endsWith(".*") ? nomeImport.substring(0, nomeImport.length() - 2) : nomeImport;
	}

	private static List<Path> fontesJava(Path raiz) throws IOException {
		try (Stream<Path> caminhos = Files.walk(raiz)) {
			return caminhos
					.filter(Files::isRegularFile)
					.filter(caminho -> caminho.getFileName().toString().endsWith(".java"))
					.sorted()
					.toList();
		}
	}
}
