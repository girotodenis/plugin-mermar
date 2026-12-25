package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.Tabuleiro;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.mermar.rede.AdaptadorProtocoloJson;

class DemandasPanelTest {

	static ObjetoApresentacao demandaRevelada(String mercadoria, String descricao, boolean placeholder) {
		return ObjetoApresentacao.builder()
				.put("revelada", true)
				.put("viradaParaBaixo", false)
				.put("id", "FICHA-DEMANDA-01")
				.put("tipo", "DEMANDA")
				.put("mercadoria", mercadoria)
				.put("descricao", descricao)
				.put("placeholder", placeholder)
				.build();
	}

	static ObjetoApresentacao demandaOculta() {
		return ObjetoApresentacao.builder()
				.put("revelada", false)
				.put("viradaParaBaixo", true)
				.build();
	}

	static ObjetoApresentacao porto(String id, String nome, String zona, String nacao, ObjetoApresentacao demanda) {
		ObjetoApresentacao.Builder builder = ObjetoApresentacao.builder()
				.put("id", id)
				.put("nome", nome)
				.put("zona", zona)
				.put("nacionalidade", nacao);
		if (demanda != null) {
			builder.put("demanda", demanda);
		}
		return builder.build();
	}

	static ObjetoApresentacao zona(String id, String nome, boolean possuiPorto, String nacao) {
		return ObjetoApresentacao.builder()
				.put("id", id)
				.put("nome", nome)
				.put("possuiPorto", possuiPorto)
				.put("nacionalidade", nacao)
				.build();
	}

	static ObjetoApresentacao payloadPartida(String estado, List<ObjetoApresentacao> zonas, List<ObjetoApresentacao> portos) {
		ObjetoApresentacao publica = ObjetoApresentacao.builder()
				.put("estado", estado)
				.put("zonas", ListaApresentacao.of(zonas.toArray(ValorApresentacao[]::new)))
				.put("portos", ListaApresentacao.of(portos.toArray(ValorApresentacao[]::new)))
				.build();
		return ObjetoApresentacao.builder()
				.put("estado", estado)
				.put("visaoPublica", publica)
				.build();
	}

	@Test
	void semPartidaListaAsZonasDoCatalogoComEstadoSemPartida() {
		DemandasPanel painel = new DemandasPanel(CatalogoXml.carregar());

		assertEquals(17, painel.totalLinhas());
		assertEquals("Z01", painel.idsZonas().get(0));
		assertEquals("Z17", painel.idsZonas().get(16));
		assertTrue(painel.textoResumo().contains("17 zonas"));
		assertTrue(painel.textoResumo().contains("nenhuma partida ativa"));

		DemandasPanel.DemandaZona nassau = painel.linha("Z01");
		assertNotNull(nassau);
		assertEquals("Nassau", nassau.zonaNome());
		assertEquals("P01", nassau.portoId());
		assertEquals("Nassau", nassau.portoNome());
		assertTrue(nassau.possuiPorto());
		assertFalse(nassau.partidaAtiva());
		assertFalse(nassau.temDemanda());
		assertFalse(nassau.demandaVisivel());

		DemandasPanel.DemandaZona caribe = painel.linha("Z17");
		assertEquals("Mar do Caribe", caribe.zonaNome());
		assertFalse(caribe.possuiPorto());
		assertEquals("", caribe.portoId());
	}

	@Test
	void partidaAtivaExibeDemandaVigenteComNomeETokenEMarcaOcultas() {
		DemandasPanel painel = new DemandasPanel(CatalogoXml.carregar());
		ObjetoApresentacao payload = payloadPartida("EM_ANDAMENTO",
				List.of(zona("Z01", "Nassau", true, "INGLATERRA"),
						zona("Z02", "Havana", true, "ESPANHA"),
						zona("Z17", "Mar do Caribe", false, "DESCONHECIDA")),
				List.of(porto("P01", "Nassau", "Z01", "INGLATERRA",
						demandaRevelada("ACUCAR", "Demanda de açúcar", true)),
						porto("P02", "Havana", "Z02", "ESPANHA", demandaOculta())));

		painel.atualizar(payload);

		assertEquals(3, painel.totalLinhas());
		assertTrue(painel.textoResumo().contains("3 zonas"));
		assertTrue(painel.textoResumo().contains("2 portos"));
		assertTrue(painel.textoResumo().contains("1 demanda vigente"));
		assertTrue(painel.textoResumo().contains("1 oculta"));

		DemandasPanel.DemandaZona nassau = painel.linha("Z01");
		assertTrue(nassau.partidaAtiva());
		assertTrue(nassau.temDemanda());
		assertTrue(nassau.revelada());
		assertTrue(nassau.demandaVisivel());
		assertTrue(nassau.placeholder());
		assertEquals("ACUCAR", nassau.mercadoria());
		assertEquals("Açúcar", nassau.demandaNome());
		assertEquals("Demanda de açúcar", nassau.descricao());

		DemandasPanel.DemandaZona havana = painel.linha("Z02");
		assertTrue(havana.partidaAtiva());
		assertTrue(havana.temDemanda());
		assertFalse(havana.revelada());
		assertTrue(havana.oculta());
		assertFalse(havana.demandaVisivel());
		assertEquals("", havana.demandaNome());

		DemandasPanel.DemandaZona caribe = painel.linha("Z17");
		assertTrue(caribe.partidaAtiva());
		assertFalse(caribe.possuiPorto());
		assertFalse(caribe.temDemanda());
	}

	@Test
	void demandasPublicasDaPartidaRealSaoTodasVigentesESemMarcaOculta() {
		Catalogo catalogo = CatalogoXml.carregar();
		Preparacao preparacao = new Preparacao(catalogo, List.of("J1", "J2"),
				new FixtureMapaOficial.AleatoriedadeNeutra());
		Tabuleiro tabuleiro = new Tabuleiro(preparacao);
		ObjetoApresentacao publica = ObjetoApresentacao.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("tabuleiro", ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(tabuleiro.visaoPublicaJson())))
				.build();
		ObjetoApresentacao payload = ObjetoApresentacao.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("visaoPublica", publica)
				.build();
		DemandasPanel painel = new DemandasPanel(catalogo);

		painel.atualizar(payload);

		assertTrue(painel.textoResumo().contains("16 demandas vigentes"));
		assertFalse(painel.textoResumo().contains("oculta"), "tokens públicos não exibem demanda oculta");
		long visiveis = painel.idsZonas().stream().map(painel::linha)
				.filter(DemandasPanel.DemandaZona::demandaVisivel).count();
		assertEquals(16, visiveis);
		for (String zonaId : painel.idsZonas()) {
			DemandasPanel.DemandaZona linha = painel.linha(zonaId);
			if (!linha.possuiPorto()) {
				continue;
			}
			assertTrue(linha.temDemanda(), "porto com demanda vigente: " + zonaId);
			assertTrue(linha.revelada(), "demanda pública: " + zonaId);
			assertFalse(linha.oculta(), "demanda pública não é ocultada: " + zonaId);
			assertFalse(linha.placeholder(), "ficha consolidada não sinalizada como provisória: " + zonaId);
			assertFalse(linha.mercadoria().isBlank(), "mercadoria estruturada exposta: " + zonaId);
			assertFalse(linha.demandaNome().isBlank(), "nome da mercadoria exibido: " + zonaId);
		}
	}

	@Test
	void demandaReveladaSemMercadoriaUsaDescricaoOuIdComoNome() {
		DemandasPanel painel = new DemandasPanel(CatalogoXml.carregar());
		ObjetoApresentacao demanda = ObjetoApresentacao.builder()
				.put("revelada", true)
				.put("viradaParaBaixo", false)
				.put("id", "FICHA-DEMANDA-X")
				.put("descricao", "Demanda de comida")
				.put("mercadoria", "")
				.put("placeholder", true)
				.build();
		ObjetoApresentacao payload = payloadPartida("EM_ANDAMENTO",
				List.of(zona("Z01", "Nassau", true, "INGLATERRA")),
				List.of(porto("P01", "Nassau", "Z01", "INGLATERRA", demanda)));

		painel.atualizar(payload);

		DemandasPanel.DemandaZona linha = painel.linha("Z01");
		assertEquals("Demanda de comida", linha.demandaNome());
		assertEquals("", linha.mercadoria());
		assertTrue(linha.demandaVisivel());

		ObjetoApresentacao semDados = ObjetoApresentacao.builder()
				.put("revelada", true)
				.put("viradaParaBaixo", false)
				.build();
		painel.atualizar(payloadPartida("EM_ANDAMENTO",
				List.of(zona("Z01", "Nassau", true, "INGLATERRA")),
				List.of(porto("P01", "Nassau", "Z01", "INGLATERRA", semDados))));
		DemandasPanel.DemandaZona semDemanda = painel.linha("Z01");
		assertFalse(semDemanda.temDemanda());
		assertFalse(semDemanda.demandaVisivel());
		assertEquals("", semDemanda.demandaNome());
	}

	@Test
	void partidaEncerradaVoltaAsZonasDoCatalogoSemDemanda() {
		DemandasPanel painel = new DemandasPanel(CatalogoXml.carregar());
		painel.atualizar(payloadPartida("EM_ANDAMENTO",
				List.of(zona("Z01", "Nassau", true, "INGLATERRA")),
				List.of(porto("P01", "Nassau", "Z01", "INGLATERRA",
						demandaRevelada("ACUCAR", "Demanda de açúcar", true)))));
		assertEquals(1, painel.totalLinhas());

		painel.atualizar(payloadPartida("ENCERRADA",
				List.of(zona("Z01", "Nassau", true, "INGLATERRA")),
				List.of(porto("P01", "Nassau", "Z01", "INGLATERRA",
						demandaRevelada("ACUCAR", "Demanda de açúcar", true)))));

		assertEquals(17, painel.totalLinhas());
		assertFalse(painel.linha("Z01").partidaAtiva());
		assertTrue(painel.textoResumo().contains("nenhuma partida ativa"));
		assertNull(painel.linha("Z99"));
	}

	@Test
	void pintaAsLinhasComTokensGrandesSemErro() {
		DemandasPanel painel = new DemandasPanel(CatalogoXml.carregar());
		ObjetoApresentacao payload = payloadPartida("EM_ANDAMENTO",
				List.of(zona("Z01", "Nassau", true, "INGLATERRA"),
						zona("Z02", "Havana", true, "ESPANHA"),
						zona("Z17", "Mar do Caribe", false, "DESCONHECIDA")),
				List.of(porto("P01", "Nassau", "Z01", "INGLATERRA",
						demandaRevelada("ACUCAR", "Demanda de açúcar", true)),
						porto("P02", "Havana", "Z02", "ESPANHA", demandaOculta())));
		painel.atualizar(payload);
		painel.setSize(1200, 900);
		layoutRecursivo(painel);

		BufferedImage imagem = new BufferedImage(1200, 900, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = imagem.createGraphics();
		try {
			painel.paint(g2);
		} finally {
			g2.dispose();
		}
		assertTrue(contarPixelsNaoTransparentes(imagem) > 1000);
	}

	private static void layoutRecursivo(java.awt.Component componente) {
		componente.doLayout();
		if (componente instanceof java.awt.Container container) {
			for (java.awt.Component filho : container.getComponents()) {
				layoutRecursivo(filho);
			}
		}
	}

	private static int contarPixelsNaoTransparentes(BufferedImage imagem) {
		int total = 0;
		for (int y = 0; y < imagem.getHeight(); y += 4) {
			for (int x = 0; x < imagem.getWidth(); x += 4) {
				if ((imagem.getRGB(x, y) >>> 24) != 0) {
					total++;
				}
			}
		}
		return total;
	}
}
