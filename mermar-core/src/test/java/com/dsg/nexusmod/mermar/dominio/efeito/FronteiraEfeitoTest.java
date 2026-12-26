package com.dsg.nexusmod.mermar.dominio.efeito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class FronteiraEfeitoTest {

	private static final Path RAIZ_MODULO = Path.of("src", "main", "java", "com", "dsg", "nexusmod", "mermar",
			"dominio", "efeito");
	private static final Path RAIZ_REATOR = Path.of("mermar-core").resolve(RAIZ_MODULO);
	private static final String ADAPTER_CONHECIDO = "contexto/ContextoEfeitoPartida.java";

	private static final String PACOTE_DOMINIO = "com.dsg.nexusmod.mermar.dominio";
	private static final String IMPORT_PARTIDA = PACOTE_DOMINIO + ".Partida";
	private static final List<String> PREFIXOS_UI_PROIBIDOS = List.of(
			"com.dsg.nexusmod.mermar.apresentacao",
			"com.dsg.nexusmod.mermar.ui",
			"com.dsg.nexusmod.mermar.tela",
			"javax.swing",
			"java.awt",
			"com.formdev");

	private static final Pattern IMPORT = Pattern.compile("^\\s*import\\s+(?:static\\s+)?([\\w$.]+\\*?)\\s*;",
			Pattern.MULTILINE);

	@Test
	void camadaDeEfeitosNaoImportaPartidaForaDoAdapterNemUi() throws IOException {
		Path raiz = localizarRaizFontes();
		List<String> relativos = fontesJava(raiz).stream()
				.map(arquivo -> caminhoRelativo(raiz, arquivo))
				.toList();
		assertFalse(relativos.isEmpty(), "nenhuma fonte Java encontrada em " + raiz.toAbsolutePath());
		assertTrue(relativos.contains(ADAPTER_CONHECIDO),
				"adapter esperado não foi verificado: " + ADAPTER_CONHECIDO + " em " + relativos);

		List<String> violacoes = violacoes(raiz);
		assertEquals(List.of(), violacoes, "fronteira de dominio.efeito violada:\n" + String.join("\n", violacoes));
	}

	@Test
	void violacoesDetectaImportDePartidaForaDoAdapter() {
		String fonte = """
				package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

				import com.dsg.nexusmod.mermar.dominio.Partida;

				class Exemplo {
					Partida partida;
				}
				""";
		assertEquals(
				List.of("rumor/Exemplo.java: import proibido de Partida (com.dsg.nexusmod.mermar.dominio.Partida)"),
				violacoesDeFonte("rumor/Exemplo.java", fonte));
		assertEquals(List.of("Exemplo.java: import proibido de Partida (com.dsg.nexusmod.mermar.dominio.Partida)"),
				violacoesDeFonte("Exemplo.java", fonte));
	}

	@Test
	void violacoesDetectaStaticImportECuringaQueAlcancamPartida() {
		for (String[] caso : List.of(
				new String[] { "static com.dsg.nexusmod.mermar.dominio.Partida.efeitoGloriaImplementado",
						"com.dsg.nexusmod.mermar.dominio.Partida.efeitoGloriaImplementado" },
				new String[] { "com.dsg.nexusmod.mermar.dominio.*", "com.dsg.nexusmod.mermar.dominio.*" })) {
			String fonte = """
					package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

					import %s;

					class Exemplo {}
					""".formatted(caso[0]);
			assertEquals(
					List.of("gloria/Exemplo.java: import proibido de Partida (" + caso[1] + ")"),
					violacoesDeFonte("gloria/Exemplo.java", fonte),
					caso[0]);
		}
	}

	@Test
	void adapterContextoPodeImportarPartidaMasNaoUi() {
		String somentePartida = """
				package com.dsg.nexusmod.mermar.dominio.efeito.contexto;

				import com.dsg.nexusmod.mermar.dominio.Partida;

				class Adapter {
					Partida partida;
				}
				""";
		assertEquals(List.of(), violacoesDeFonte(ADAPTER_CONHECIDO, somentePartida));

		String comUi = """
				package com.dsg.nexusmod.mermar.dominio.efeito.contexto;

				import com.dsg.nexusmod.mermar.apresentacao.Visao;
				import com.dsg.nexusmod.mermar.dominio.Partida;

				class Adapter {
					Partida partida;
				}
				""";
		assertEquals(
				List.of(ADAPTER_CONHECIDO
						+ ": import proibido de apresentação/UI (com.dsg.nexusmod.mermar.apresentacao.Visao)"),
				violacoesDeFonte(ADAPTER_CONHECIDO, comUi));
	}

	@Test
	void outroArquivoEmContextoTambemNaoPodeImportarPartida() {
		String fonte = """
				package com.dsg.nexusmod.mermar.dominio.efeito.contexto;

				import com.dsg.nexusmod.mermar.dominio.Partida;

				class OutroAdapter {
					Partida partida;
				}
				""";
		assertEquals(
				List.of("contexto/OutroAdapter.java: import proibido de Partida (com.dsg.nexusmod.mermar.dominio.Partida)"),
				violacoesDeFonte("contexto/OutroAdapter.java", fonte));
	}

	@Test
	void violacoesDetectaImportDeUiEmQualquerClasseDaCamada() {
		List<String> importsProibidos = List.of(
				"com.dsg.nexusmod.mermar.apresentacao.Visao",
				"com.dsg.nexusmod.mermar.apresentacao.*",
				"com.dsg.nexusmod.mermar.ui.Tela",
				"com.dsg.nexusmod.mermar.tela.Janela",
				"javax.swing.JButton",
				"java.awt.Color",
				"com.formdev.flatlaf.FlatLightLaf");
		for (String importProibido : importsProibidos) {
			String fonte = """
					package com.dsg.nexusmod.mermar.dominio.efeito.gloria;

					import %s;

					class Exemplo {}
					""".formatted(importProibido);
			assertEquals(
					List.of("gloria/Exemplo.java: import proibido de apresentação/UI (" + importProibido + ")"),
					violacoesDeFonte("gloria/Exemplo.java", fonte),
					importProibido);
		}
	}

	@Test
	void importsPermitidosNaoGeramViolacoes() {
		String fonte = """
				package com.dsg.nexusmod.mermar.dominio.efeito.rumor;

				import java.util.List;
				import java.util.Optional;

				import com.dsg.nexusmod.mermar.dominio.Carta;
				import com.dsg.nexusmod.mermar.dominio.PartidaFalsa;
				import com.dsg.nexusmod.mermar.dominio.efeito.ContextoEfeitoRumor;
				import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;

				class Exemplo {
					List<Carta> cartas;
					Optional<ContextoEfeitoRumor> contexto;
					ObjetoJson json;
					PartidaFalsa partida;
				}
				""";
		assertEquals(List.of(), violacoesDeFonte("rumor/Exemplo.java", fonte));
	}

	static List<String> violacoes(Path raiz) throws IOException {
		List<String> violacoes = new ArrayList<>();
		for (Path arquivo : fontesJava(raiz)) {
			violacoes.addAll(violacoesDeFonte(caminhoRelativo(raiz, arquivo), Files.readString(arquivo)));
		}
		return violacoes;
	}

	static List<String> violacoesDeFonte(String caminhoRelativo, String conteudo) {
		boolean adapter = caminhoRelativo.equals(ADAPTER_CONHECIDO);
		List<String> violacoes = new ArrayList<>();
		Matcher importacao = IMPORT.matcher(conteudo);
		while (importacao.find()) {
			String nomeImport = importacao.group(1);
			if (!adapter && importaPartida(nomeImport)) {
				violacoes.add(caminhoRelativo + ": import proibido de Partida (" + nomeImport + ")");
			}
			if (importaUi(nomeImport)) {
				violacoes.add(caminhoRelativo + ": import proibido de apresentação/UI (" + nomeImport + ")");
			}
		}
		return violacoes;
	}

	private static boolean importaPartida(String nomeImport) {
		boolean curinga = nomeImport.endsWith(".*");
		String base = baseDoImport(nomeImport);
		if (nomeImport.equals(IMPORT_PARTIDA) || nomeImport.startsWith(IMPORT_PARTIDA + ".")) {
			return true;
		}
		return base.equals(PACOTE_DOMINIO) || (curinga && IMPORT_PARTIDA.startsWith(base + "."));
	}

	private static boolean importaUi(String nomeImport) {
		boolean curinga = nomeImport.endsWith(".*");
		String base = baseDoImport(nomeImport);
		for (String prefixo : PREFIXOS_UI_PROIBIDOS) {
			if (base.equals(prefixo) || base.startsWith(prefixo + ".")) {
				return true;
			}
			if (curinga && prefixo.startsWith(base + ".")) {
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

	private static String caminhoRelativo(Path raiz, Path arquivo) {
		return raiz.relativize(arquivo).toString().replace('\\', '/');
	}

	private static Path localizarRaizFontes() {
		for (Path candidato : List.of(RAIZ_MODULO, RAIZ_REATOR)) {
			if (Files.isDirectory(candidato)) {
				return candidato;
			}
		}
		return fail("raiz de fontes de dominio.efeito não encontrada a partir de " + Path.of("").toAbsolutePath());
	}
}
