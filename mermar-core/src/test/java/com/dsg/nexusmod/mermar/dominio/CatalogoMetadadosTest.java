package com.dsg.nexusmod.mermar.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class CatalogoMetadadosTest {

	@Test
	void carregaMapaConferidoDaFonteEstruturadaCom17ZonasESimetriaValida() {
		MapaCatalogo mapa = CatalogoXml.carregar().mapa();

		assertFalse(mapa.placeholder());
		assertTrue(mapa.conferido());
		assertTrue(mapa.fonte().contains("zonas-e-vizinhos.md"));
		assertEquals(17, mapa.zonas().size());
		assertEquals(16, mapa.zonasComPorto().size());
		assertEquals(1, mapa.zonasSemPorto().size());
		assertEquals("Z17", mapa.zonasSemPorto().get(0).id());
		assertEquals("Mar do Caribe", mapa.zonasSemPorto().get(0).nome());
		assertEquals(Nacao.DESCONHECIDA, mapa.zonasSemPorto().get(0).nacao());
		assertFalse(mapa.zonasSemPorto().get(0).possuiPorto());

		ZonaMapa nassau = mapa.zona("Z01").orElseThrow();
		assertEquals("Nassau", nassau.nome());
		assertEquals("Nassau", nassau.porto());
		assertEquals(Nacao.INGLATERRA, nassau.nacao());
		assertTrue(nassau.adjacenteA("Z02"));
		assertTrue(nassau.adjacenteA("Z04"));
		assertEquals("SO", nassau.adjacenciaPara("Z02").orElseThrow().borda());
		assertEquals(DirecaoMapa.SUDOESTE, nassau.adjacenciaPara("Z02").orElseThrow().direcao());
		assertTrue(nassau.efeitoConfirmado());
		assertEquals(196.0, nassau.posicaoX().doubleValue(), 1e-9);
		assertEquals(235.0, nassau.posicaoY().doubleValue(), 1e-9);
		assertEquals(73.0, nassau.portoX().doubleValue(), 1e-9);
		assertEquals(195.0, nassau.portoY().doubleValue(), 1e-9);
		assertEquals(0.01, nassau.transparencia(), 1e-9);
		ZonaMapa marCaribe = mapa.zona("Z17").orElseThrow();
		assertTrue(marCaribe.possuiLayout());
		assertFalse(marCaribe.possuiLayoutPorto());

		assertEquals(17, mapa.zonas().stream().filter(ZonaMapa::efeitoConfirmado).count(),
				"todas as 17 zonas têm efeito local confirmado");
		assertTrue(mapa.zona("Z05").orElseThrow().efeitoConfirmado());

		assertTrue(mapa.simetriaValida(), "o mapa conferido deve ser simétrico nos dois sentidos");
		assertTrue(mapa.divergenciasSimetria().isEmpty());
		assertEquals(DirecaoMapa.NORDESTE,
				mapa.zona("Z09").orElseThrow().adjacenciaPara("Z04").orElseThrow().direcao(),
				"Port Royal recebe a recíproca NE -> Tortuga");
	}

	@Test
	void leLayoutETransparenciaConfiguradosPorZona() {
		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo tipo="MAPA" quantidade-oficial="1" data-placeholder="false" fonte="teste-layout"
					transparencia-padrao="0.30">
					<zona id="Z01" nome="Zona A" porto="Porto A" nacionalidade="ESPANHA"
						x="100" y="200" porto-x="90" porto-y="210" transparencia="0.10" />
				</catalogo>
				""";
		MapaCatalogo mapa = FixtureMetadados.catalogoComMapa(xml).mapa();
		ZonaMapa zona = mapa.zona("Z01").orElseThrow();

		assertEquals(100.0, zona.posicaoX().doubleValue(), 1e-9);
		assertEquals(200.0, zona.posicaoY().doubleValue(), 1e-9);
		assertEquals(90.0, zona.portoX().doubleValue(), 1e-9);
		assertEquals(210.0, zona.portoY().doubleValue(), 1e-9);
		assertEquals(0.10, zona.transparencia(), 1e-9);
	}

	@Test
	void recusaTransparenciaForaDeZeroUm() {
		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo tipo="MAPA" quantidade-oficial="1" data-placeholder="false" fonte="teste-layout">
					<zona id="Z01" nome="Zona A" porto="Porto A" nacionalidade="ESPANHA" transparencia="1.5" />
				</catalogo>
				""";
		IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
				() -> FixtureMetadados.catalogoComMapa(xml));
		assertTrue(erro.getMessage().contains("Transparência"));
	}

	@Test
	void carregaMapaConfirmadoDaFixtureEValidaSimetriaNosDoisSentidos() {
		Catalogo catalogo = FixtureMetadados.catalogo();
		MapaCatalogo mapa = catalogo.mapa();

		assertFalse(mapa.placeholder());
		assertEquals("fixture-teste-mapa", mapa.fonte());
		assertEquals(2, mapa.zonas().size());
		assertEquals(2, mapa.zonasComPorto().size());
		assertTrue(mapa.simetriaValida());
		assertTrue(mapa.divergenciasSimetria().isEmpty());
		assertEquals(Nacao.ESPANHA, mapa.zona("Z01").orElseThrow().nacao());
		assertEquals(DirecaoMapa.LESTE, mapa.zona("Z01").orElseThrow().adjacenciaPara("Z02").orElseThrow()
				.direcao());
		assertEquals(DirecaoMapa.OESTE, mapa.zona("Z02").orElseThrow().adjacenciaPara("Z01").orElseThrow()
				.direcao());
		assertFalse(mapa.zona("Z02").orElseThrow().efeitoConfirmado());
	}

	@Test
	void mapaNaoPlaceholderExigeFonteNoCatalogo() {
		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo tipo="MAPA" data-placeholder="false">
					<zona id="Z01" nome="Zona sem fonte" nacionalidade="DESCONHECIDA" />
				</catalogo>
				""";
		IllegalStateException erro = assertThrows(IllegalStateException.class,
				() -> FixtureMetadados.catalogoComMapa(xml));
		assertTrue(erro.getMessage().contains("fonte"));
	}

	@Test
	void mapaNaoPlaceholderComAdjacenciaAssimetricaERecusado() {
		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo tipo="MAPA" quantidade-oficial="2" data-placeholder="false" fonte="fixture-teste">
					<zona id="Z01" nome="Zona A" porto="Porto A" nacionalidade="ESPANHA">
						<vizinho borda="L" direcao="LESTE" zona="Z02" />
					</zona>
					<zona id="Z02" nome="Zona B" porto="Porto B" nacionalidade="INGLATERRA">
						<vizinho borda="L" direcao="LESTE" zona="Z01" />
					</zona>
				</catalogo>
				""";
		IllegalStateException erro = assertThrows(IllegalStateException.class,
				() -> FixtureMetadados.catalogoComMapa(xml));
		assertTrue(erro.getMessage().contains("assimétricas"));
	}

	@Test
	void mapaConfirmadoSoQuandoRaizEZonasNaoSaoPlaceholder() {
		MapaCatalogo confirmado = FixtureMetadados.catalogo().mapa();
		assertTrue(confirmado.conferido());

		MapaCatalogo producao = CatalogoXml.carregar().mapa();
		assertTrue(producao.conferido());

		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo tipo="MAPA" data-placeholder="true">
					<zona id="Z01" nome="Zona Placeholder" nacionalidade="DESCONHECIDA" data-placeholder="true" />
				</catalogo>
				""";
		MapaCatalogo placeholder = FixtureMetadados.catalogoComMapa(xml).mapa();
		assertFalse(placeholder.conferido());
	}

	@Test
	void leMetadadosOpcionaisDeCapitaesNaviosCartasEFichas() {
		Catalogo catalogo = FixtureMetadados.catalogo();

		Capitao capitao = catalogo.capitaes().get(0);
		assertNotNull(capitao.habilidade());
		assertEquals("HABILIDADE_TESTE", capitao.habilidade().codigo());
		assertEquals("2", capitao.habilidade().parametro("dados"));
		assertEquals("RASTREAR", capitao.habilidade().parametro("pericia"));
		assertEquals(Integer.valueOf(2), catalogo.navios().get(0).miniaturas());

		Carta evento = catalogo.cartas(TipoCarta.EVENTO).get(0);
		assertEquals(MomentoEvento.IMEDIATO, evento.detalhes().evento().momento());
		assertTrue(evento.detalhes().evento().manter());
		assertEquals("2", evento.detalhes().evento().parametro("intensidade"));

		Carta gloria = catalogo.cartas(TipoCarta.GLORIA).get(0);
		assertEquals("DESCARTA", gloria.detalhes().destinoCarta());
		assertEquals("1", gloria.detalhes().metadado("limiteUso"));
		assertTrue(gloria.detalhes().janelaPermitida(ContextoUso.ATAQUE_MERCANTE));

		Carta missao = catalogo.cartas(TipoCarta.MISSAO).get(0);
		assertEquals("P01", missao.detalhes().local());
		assertEquals("P02", missao.detalhes().localConclusao());
		assertEquals(Pericia.RASTREAR, missao.detalhes().pericia());
		assertEquals(TipoConclusaoMissao.ACAO_PORTO, missao.detalhes().conclusaoMissao());
		assertEquals(5, missao.detalhes().recompensaOuro());
		assertEquals("2", missao.detalhes().metadado("etapas"));

		Carta rumor = catalogo.cartas(TipoCarta.RUMOR).get(0);
		assertEquals("P01", rumor.detalhes().local());
		assertEquals(TipoAcaoRumor.PORTO, rumor.detalhes().acaoRumor());
		assertEquals(Pericia.INFLUENCIA, rumor.detalhes().pericia());
		assertTrue(rumor.detalhes().revelarAoInvestigar());
		assertTrue(rumor.detalhes().manterVisivelAposInvestigar());
		assertTrue(rumor.detalhes().permiteOutroRumor());

		Carta carga = catalogo.cartas(TipoCarta.CARGA).get(0);
		assertEquals("TESTE_MERCADORIA", catalogo.mercadoriaDaCarta(carga.id()).orElse(""));
		assertEquals(12, carga.detalhes().saqueOuro());
		assertEquals(1, carga.detalhes().iconeFuga());
		assertEquals(1, carga.detalhes().impacto(LocalImpacto.CASCO));
		assertEquals(1, carga.detalhes().impacto(LocalImpacto.CARGA));
		assertEquals("fixture", carga.detalhes().metadado("origem"));

		Carta modificacao = catalogo.cartas(TipoCarta.MODIFICACAO).get(0);
		assertEquals("P01", modificacao.detalhes().localExcecao());
		assertEquals(TipoModificacao.PORAO_ESTENDIDO,
				catalogo.tipoModificacaoDaCarta(modificacao.id()).orElseThrow());

		Carta arma = catalogo.cartas(TipoCarta.ARMA_ESPECIAL).get(0);
		assertEquals("TESTE_ARMA", arma.detalhes().tipoArma());

		Ficha demanda = catalogo.fichas(TipoFicha.DEMANDA).get(0);
		assertEquals("TESTE_MERCADORIA", catalogo.mercadoriaDaFicha(demanda.id()).orElse(""));
		assertEquals("P01", demanda.posicao());
		assertEquals(Integer.valueOf(7), demanda.valor());
		assertEquals("1", demanda.metadado("bonus"));

		Ficha mercador = catalogo.fichas(TipoFicha.MERCADOR).get(0);
		assertEquals(Nacao.ESPANHA, mercador.nacionalidade());
		assertEquals("TESTE", mercador.metadado("efeito"));

		Ficha recompensa = catalogo.fichas(TipoFicha.RECOMPENSA).get(0);
		assertEquals("TRILHA-1", recompensa.posicao());
		assertEquals(Integer.valueOf(5), recompensa.valor());
		assertEquals("ESPANHA", recompensa.metadado("nacao"));
	}

	@Test
	void cartaSemMetadadoConfirmadoContinuaEmPlaceholderBloqueado() {
		Catalogo fixture = FixtureMetadados.catalogo();
		Carta placeholder = fixture.cartas(TipoCarta.CARGA).get(1);
		assertTrue(placeholder.placeholder());
		assertTrue(placeholder.detalhes().placeholder());
		assertFalse(placeholder.detalhes().possuiEfeitoConfirmado());
		assertFalse(placeholder.detalhes().possuiDadosCargaProvisorios(),
				"carta sem metadados de saque, fuga ou impacto continua bloqueada");

		Catalogo real = CatalogoXml.carregar();
		Carta modificacaoPlaceholder = real.cartas(TipoCarta.MODIFICACAO).get(0);
		assertFalse(modificacaoPlaceholder.placeholder());
		assertTrue(real.tipoModificacaoDaCarta(modificacaoPlaceholder.id()).isPresent(),
				"modificações transcritas provisoriamente têm tipo classificado no catálogo");
		assertFalse(modificacaoPlaceholder.detalhes().placeholder());
		Carta cargaClassificada = real.cartas(TipoCarta.CARGA).get(63);
		assertEquals("CARTA-CARGA-64", cargaClassificada.id());
		assertTrue(real.mercadoriaDaCarta(cargaClassificada.id()).isPresent(),
				"inventário completo de carga.md classifica as 64 cartas");
		assertFalse(cargaClassificada.placeholder());
		assertFalse(cargaClassificada.detalhes().possuiEfeitoConfirmado());
		assertTrue(cargaClassificada.detalhes().possuiDadosCargaProvisorios(),
				"carga do inventário oficial tem dados provisórios aplicáveis");
	}

	@Test
	void modificacaoSemElementoDeClassificacaoContinuaPendente() {
		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo data-placeholder="true" fonte="fixture-teste-cartas">
					<familia tipo="MODIFICACAO" quantidade-oficial="1" data-placeholder="true">
						<item id="MOD-SEM-CLASSIFICACAO" data-placeholder="true">
							<texto>[placeholder] Modificação sem classificação</texto>
							<detalhes placeholder="true" efeito="MODIFICACAO_TESTE" efeito-confirmado="false" />
						</item>
					</familia>
				</catalogo>
				""";
		Catalogo catalogo = FixtureMetadados.catalogoComCartas(xml);
		Carta carta = catalogo.cartas(TipoCarta.MODIFICACAO).get(0);
		assertTrue(carta.placeholder());
		assertTrue(catalogo.tipoModificacaoDaCarta(carta.id()).isEmpty(),
				"tipo só é obtido do elemento estruturado <modificacao>, sem inferência por id/texto");
		assertTrue(catalogo.cartaModificacao(TipoModificacao.PORAO_ESTENDIDO).isEmpty());
	}

	@Test
	void itemNaoPlaceholderSemFonteEContinuaRecusadoNoCatalogo() {
		String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<catalogo data-placeholder="false" fonte="fixture-teste-cartas">
					<familia tipo="CARGA" quantidade-oficial="1" data-placeholder="false">
						<item id="CARTA-SEM-FONTE" data-placeholder="false">
							<texto>[fixture] sem fonte</texto>
							<efeito-resolvido>true</efeito-resolvido>
						</item>
					</familia>
				</catalogo>
				""";
		IllegalStateException erro = assertThrows(IllegalStateException.class,
				() -> FixtureMetadados.catalogoComCartas(xml));
		assertTrue(erro.getMessage().contains("fonte"));
	}
}
