package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

class EditorIsoScriptTest {

	private static Path localizarScript() {
		Path atual = Path.of("").toAbsolutePath().normalize();
		for (int nivel = 0; nivel < 6 && atual != null; nivel++, atual = atual.getParent()) {
			Path candidato = atual.resolve("editoriso.sh");
			if (Files.isRegularFile(candidato)) {
				return candidato;
			}
		}
		return null;
	}

	@Test
	void scriptExisteExecutavelUsaClasseEditorEClasspathDoModulo() throws Exception {
		Path script = localizarScript();
		assertNotNull(script, "editoriso.sh deve existir na raiz do projeto");
		assertTrue(Files.isExecutable(script), "editoriso.sh deve ter permissão de execução");
		String conteudo = Files.readString(script, StandardCharsets.UTF_8);
		assertTrue(conteudo.contains("#!/usr/bin/env bash"));
		assertTrue(conteudo.contains("set -euo pipefail"));
		assertTrue(conteudo.contains("com.dsg.nexusmod.mermar.EditorIsometricoMermar"));
		assertTrue(conteudo.contains("dependency:build-classpath"));
		assertTrue(conteudo.contains("mermar-apresentacao-isometrica/target/classes"));
		assertTrue(conteudo.contains("--enable-native-access=ALL-UNNAMED"));

		Process processo = new ProcessBuilder("bash", "-n", script.toString())
				.redirectErrorStream(true).start();
		assertTrue(processo.waitFor(5, TimeUnit.SECONDS), "bash -n deve terminar");
		assertEquals(0, processo.exitValue(), "sintaxe do editoriso.sh deve ser válida");
	}
}
