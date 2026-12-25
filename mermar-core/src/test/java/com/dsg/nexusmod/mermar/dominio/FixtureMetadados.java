package com.dsg.nexusmod.mermar.dominio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/** Fixtures de teste (`fixture-teste-*`) da Sessão 01 para metadados opcionais. */
final class FixtureMetadados {

	private static final String DIRETORIO = "mermar/catalogos/";

	private FixtureMetadados() {
	}

	static Catalogo catalogo() {
		ClassLoader base = FixtureMetadados.class.getClassLoader();
		ClassLoader comFixtures = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if (name != null && name.startsWith(DIRETORIO)) {
					InputStream fixture = base.getResourceAsStream(
							DIRETORIO + "fixture-teste-" + name.substring(DIRETORIO.length()));
					if (fixture != null) {
						return fixture;
					}
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(comFixtures);
	}

	static Catalogo catalogoComMapa(String mapaXml) {
		return carregarArquivo("mapa.xml", mapaXml);
	}

	/** Catálogo oficial do mapa rebaixado a placeholder, para testar o fallback em anel. */
	static Catalogo catalogoComMapaPlaceholder() {
		try (InputStream entrada = FixtureMetadados.class.getClassLoader()
				.getResourceAsStream(DIRETORIO + "mapa.xml")) {
			if (entrada == null) {
				throw new IllegalStateException("mapa.xml de produção ausente no classpath");
			}
			String xml = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
			xml = xml.replace("quantidade-oficial=\"17\" data-placeholder=\"false\"",
					"quantidade-oficial=\"17\" data-placeholder=\"true\"");
			return carregarArquivo("mapa.xml", xml);
		} catch (java.io.IOException e) {
			throw new IllegalStateException("não foi possível ler mapa.xml de produção", e);
		}
	}

	static Catalogo catalogoComCartas(String cartasXml) {
		return carregarArquivo("cartas.xml", cartasXml);
	}

	private static Catalogo carregarArquivo(String arquivo, String conteudo) {
		ClassLoader base = FixtureMetadados.class.getClassLoader();
		ClassLoader comArquivo = new ClassLoader(base) {
			@Override
			public InputStream getResourceAsStream(String name) {
				if (name != null && (DIRETORIO + arquivo).equals(name)) {
					return new ByteArrayInputStream(conteudo.getBytes(StandardCharsets.UTF_8));
				}
				return super.getResourceAsStream(name);
			}
		};
		return CatalogoXml.carregar(comArquivo);
	}
}
