package com.dsg.nexusmod.mermar.aplicacao.projecao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.FixtureMapaOficial;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.Tabuleiro;
import com.dsg.nexusmod.mermar.dominio.json.ObjetoJson;
import com.dsg.nexusmod.mermar.dominio.projecao.Projecoes;
import com.dsg.nexusmod.mermar.dominio.projecao.ProjetorVisoes;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class ProjecaoTabuleiroTest {

	private static final String DIRETORIO = "mermar/catalogos/";

	@Test
	void serviceLoaderResolveImplementacaoDaAplicacao() {
		ProjetorVisoes atual = Projecoes.atual();
		assertInstanceOf(ProjetorVisoesAplicacao.class, atual);
	}

	@Test
	void projecaoDiretaEFachadaProduzemJsonIdenticoComOcultacaoEMapaOficial() {
		Preparacao preparacao = new Preparacao(FixtureMapaOficial.catalogo(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		Tabuleiro tabuleiro = new Tabuleiro(preparacao);
		assertFalse(tabuleiro.placeholder());

		ObjetoJson oculto = assertProjecaoIgualFachada(tabuleiro);
		assertFalse(oculto.toString().contains(preparacao.modificacaoPorPorto().get("P01").id()));

		Carta modificacao = tabuleiro.revelarModificacao("P01");
		ObjetoJson revelado = assertProjecaoIgualFachada(tabuleiro);
		assertTrue(revelado.toString().contains(modificacao.id()));
	}

	@Test
	void projecaoDiretaEFachadaProduzemJsonIdenticoComMapaPlaceholder() {
		Preparacao preparacao = new Preparacao(catalogoComMapaPlaceholder(), List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		Tabuleiro tabuleiro = new Tabuleiro(preparacao);
		assertTrue(tabuleiro.placeholder());

		ObjetoJson mesa = assertProjecaoIgualFachada(tabuleiro);
		assertTrue(mesa.getBoolean("mapaPlaceholder").orElse(false));
		assertEquals(Tabuleiro.AVISO_MAPA_PLACEHOLDER, mesa.getString("avisoMapa").orElse(""));
	}

	private static ObjetoJson assertProjecaoIgualFachada(Tabuleiro tabuleiro) {
		ObjetoJson fachada = tabuleiro.visaoPublicaJson();
		ObjetoJson direta = new ProjecaoTabuleiro().tabuleiroPublico(tabuleiro.acessoVisao());
		ObjetoJson viaSpi = Projecoes.atual().tabuleiroPublico(tabuleiro.acessoVisao());
		assertEquals(fachada, direta);
		assertEquals(fachada.toString(), direta.toString(), "ordem das chaves deve ser preservada");
		assertEquals(fachada, viaSpi);
		return fachada;
	}

	private static Catalogo catalogoComMapaPlaceholder() {
		try (InputStream entrada = ProjecaoTabuleiroTest.class.getClassLoader()
				.getResourceAsStream(DIRETORIO + "mapa.xml")) {
			if (entrada == null) {
				throw new IllegalStateException("mapa.xml de produção ausente no classpath");
			}
			String xml = new String(entrada.readAllBytes(), StandardCharsets.UTF_8)
					.replace("quantidade-oficial=\"17\" data-placeholder=\"false\"",
							"quantidade-oficial=\"17\" data-placeholder=\"true\"");
			ClassLoader base = ProjecaoTabuleiroTest.class.getClassLoader();
			ClassLoader comMapaPlaceholder = new ClassLoader(base) {
				@Override
				public InputStream getResourceAsStream(String name) {
					if ((DIRETORIO + "mapa.xml").equals(name)) {
						return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
					}
					return super.getResourceAsStream(name);
				}
			};
			return CatalogoXml.carregar(comMapaPlaceholder);
		} catch (IOException e) {
			throw new IllegalStateException("não foi possível ler mapa.xml de produção", e);
		}
	}
}
