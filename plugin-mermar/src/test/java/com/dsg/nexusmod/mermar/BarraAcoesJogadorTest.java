package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.FornecedorArtesPlaceholder;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.Ponto2D;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.TabuleiroIsometricoPanel;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class BarraAcoesJogadorTest {

	private static final Catalogo CATALOGO = CatalogoXml.carregar();
	private static final int LARGURA = 900;

	private static final class OuvinteFake implements MenuAcoesFlutuante.Ouvinte {

		final List<String> eventos = new ArrayList<>();

		@Override
		public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			eventos.add("MOVER:" + destino.zona());
		}

		@Override
		public void aoRastrear() {
			eventos.add("RASTREAR");
		}

		@Override
		public void aoRastrear(String alvo) {
			eventos.add("RASTREAR:" + alvo);
		}

		@Override
		public void aoPorto(String atividade) {
			eventos.add("PORTO:" + atividade);
		}

		@Override
		public void aoResolverRumor() {
			eventos.add("RESOLVER_RUMOR");
		}

		@Override
		public void aoResolverMissao() {
			eventos.add("RESOLVER_MISSAO");
		}

		@Override
		public void aoPassar() {
			eventos.add("PASSAR");
		}
	}

	private static BarraAcoesJogador novaBarra() {
		BarraAcoesJogador barra = new BarraAcoesJogador();
		barra.definirCatalogo(CATALOGO);
		return barra;
	}

	private static BarraAcoesJogador.ItemBarra item(BarraAcoesJogador barra, MenuAcoesFlutuante.Contexto contexto,
			MenuAcoesFlutuante.AcaoPrincipal acao) {
		return barra.calcularLayoutPrincipal(LARGURA, contexto).itens().stream()
				.filter(candidato -> candidato.acao() == acao).findFirst().orElseThrow(
						() -> new AssertionError("Ação ausente na barra: " + acao));
	}

	private static void clicarItem(BarraAcoesJogador barra, MenuAcoesFlutuante.Contexto contexto,
			MenuAcoesFlutuante.AcaoPrincipal acao, OuvinteFake ouvinte) {
		BarraAcoesJogador.ItemBarra alvo = item(barra, contexto, acao);
		assertTrue(barra.clicarBarra((int) Math.round(alvo.area().centroX()),
				(int) Math.round(alvo.area().centroY()), LARGURA, contexto, ouvinte));
	}

	private static MenuAcoesFlutuante.Contexto contextoPortoRumorMissao() {
		MenuAcoesFlutuante.RumorMenu rumor = new MenuAcoesFlutuante.RumorMenu("R1", "Mapa do tesouro", "P01",
				"PORTO", "INFLUENCIA", "", true);
		MenuAcoesFlutuante.MissaoMenu missao = new MenuAcoesFlutuante.MissaoMenu("M1", "Resgate",
				"ACAO_PORTO", "P01", "INFLUENCIA", false, 0, 0, "");
		return new MenuAcoesFlutuante.Contexto(true, true, "", List.of(), "Z01", "", "", List.of(),
				List.of(new MenuAcoesFlutuante.OpcaoMissao("M1", "Resgate", "Teste de Influência")),
				"", "", rumor, missao, true, null, "", false, true, "", false);
	}

	private static MenuAcoesFlutuante.Contexto contextoComDestinos() {
		MenuAcoesFlutuante.OpcaoMover z01 = new MenuAcoesFlutuante.OpcaoMover("Z01", "", "Nassau", "Mar");
		MenuAcoesFlutuante.OpcaoMover z04 = new MenuAcoesFlutuante.OpcaoMover("Z04", "", "Tortuga", "Mar");
		return new MenuAcoesFlutuante.Contexto(true, false, "", List.of(z01, z04), "Z02", "", "", List.of());
	}

	@Test
	void submenusDaBarraSoAbremNoCliqueEDisparamAsAcoes() {
		BarraAcoesJogador barra = novaBarra();
		MenuAcoesFlutuante.Contexto contexto = contextoPortoRumorMissao();
		OuvinteFake ouvinte = new OuvinteFake();
		BarraAcoesJogador.ItemBarra porto = item(barra, contexto, MenuAcoesFlutuante.AcaoPrincipal.PORTO);

		barra.moverMouseBarra((int) Math.round(porto.area().centroX()),
				(int) Math.round(porto.area().centroY()), LARGURA, contexto);
		assertNull(barra.submenuAtivo(), "passar o mouse não pode abrir o submenu de porto");

		clicarItem(barra, contexto, MenuAcoesFlutuante.AcaoPrincipal.PORTO, ouvinte);
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.PORTO, barra.submenuAtivo(),
				"clicar em PORTO abre o submenu somente então");
		BarraAcoesJogador.LayoutSubmenu layout = barra.calcularLayoutSubmenu(LARGURA, LARGURA, 600, contexto);
		BarraAcoesJogador.ItemSubmenuBarra vender = layout.itens().stream()
				.filter(item -> AcaoPorto.ATIVIDADE_VENDER.equals(item.item().atividade())).findFirst()
				.orElseThrow();
		assertTrue(barra.clicarSubmenu((int) Math.round(vender.area().centroX()),
				(int) Math.round(vender.area().centroY()), LARGURA, LARGURA, 600, contexto, ouvinte));
		assertEquals(List.of("PORTO:" + AcaoPorto.ATIVIDADE_VENDER), ouvinte.eventos);
		assertNull(barra.submenuAtivo(), "concluir a ação fecha o submenu");

		clicarItem(barra, contexto, MenuAcoesFlutuante.AcaoPrincipal.MISSAO, ouvinte);
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.MISSAO, barra.submenuAtivo());
		barra.fecharSubmenu();

		clicarItem(barra, contexto, MenuAcoesFlutuante.AcaoPrincipal.RUMOR, ouvinte);
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.RUMOR, barra.submenuAtivo());
		BarraAcoesJogador.LayoutSubmenu layoutRumor = barra.calcularLayoutSubmenu(LARGURA, LARGURA, 600,
				contexto);
		BarraAcoesJogador.ItemSubmenuBarra resolver = layoutRumor.itens().get(0);
		barra.clicarSubmenu((int) Math.round(resolver.area().centroX()),
				(int) Math.round(resolver.area().centroY()), LARGURA, LARGURA, 600, contexto, ouvinte);
		assertEquals(List.of("PORTO:" + AcaoPorto.ATIVIDADE_VENDER, "RESOLVER_RUMOR"), ouvinte.eventos);
	}

	@Test
	void moverDestacaAdjacentesConcluiNoCliqueDaZonaECancelaEmQualquerAcaoDaBarra() {
		BarraAcoesJogador barra = novaBarra();
		MenuAcoesFlutuante.Contexto contexto = contextoComDestinos();
		OuvinteFake ouvinte = new OuvinteFake();

		clicarItem(barra, contexto, MenuAcoesFlutuante.AcaoPrincipal.MOVER, ouvinte);
		assertTrue(barra.isModoMover());
		assertEquals(Set.of("Z01", "Z04"), barra.zonasDestacadas());
		assertTrue(ouvinte.eventos.isEmpty(), "clicar em MOVER apenas destaca as zonas");

		assertFalse(barra.clicarZona("Z99", contexto, ouvinte));
		assertTrue(barra.isModoMover(), "zona não destacada não conclui nem cancela");

		assertTrue(barra.clicarZona("Z01", contexto, ouvinte));
		assertEquals(List.of("MOVER:Z01"), ouvinte.eventos);
		assertFalse(barra.isModoMover());
		assertTrue(barra.zonasDestacadas().isEmpty());

		ouvinte.eventos.clear();
		clicarItem(barra, contexto, MenuAcoesFlutuante.AcaoPrincipal.MOVER, ouvinte);
		assertTrue(barra.isModoMover());
		// Qualquer ação da barra cancela o modo MOVER sem executar a ação clicada.
		clicarItem(barra, contexto, MenuAcoesFlutuante.AcaoPrincipal.PORTO, ouvinte);
		assertFalse(barra.isModoMover());
		assertNull(barra.submenuAtivo());
		assertTrue(barra.zonasDestacadas().isEmpty());
		assertTrue(ouvinte.eventos.isEmpty());
	}

	@Test
	void desenhoDaBarraESubmenuFuncionaEmSuperficieSemArtes() {
		BarraAcoesJogador barra = novaBarra();
		MenuAcoesFlutuante.Contexto contexto = contextoPortoRumorMissao();
		barra.clicarBarra((int) Math.round(item(barra, contexto, MenuAcoesFlutuante.AcaoPrincipal.PORTO)
				.area().centroX()), (int) Math.round(item(barra, contexto,
						MenuAcoesFlutuante.AcaoPrincipal.PORTO).area().centroY()), LARGURA, contexto, null);
		BufferedImage imagem = new BufferedImage(LARGURA, 600, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			barra.desenharBarra(g, LARGURA, contexto);
			barra.desenharSubmenu(g, LARGURA, LARGURA, 600, contexto);
		} finally {
			g.dispose();
		}
		assertTrue(imagem.getRGB(20, 40) != 0, "barra e submenu devem ser pintados sem artes");
	}

	@Test
	void superficieIsometricaDestacaZonasEConcluiMovimentoPeloMapa() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			LayoutIsometrico layout = LayoutIsometrico.carregar();
			TabuleiroIsometricoPanel painel = new TabuleiroIsometricoPanel(layout, CATALOGO.mapa(),
					new FornecedorArtesPlaceholder());
			SuperficieTabuleiroIsometrica superficie = new SuperficieTabuleiroIsometrica(painel, CATALOGO);
			superficie.definirBarraAcoesAtiva(true);
			superficie.setSize(900, 600);
			superficie.doLayout();
			JsonObject publico = JsonObject.builder()
					.put("estado", "EM_ANDAMENTO")
					.put("jogadorAtivo", "J1")
					.put("acoesRestantes", BigDecimal.valueOf(2))
					.put("navios", JsonArray.of(JsonObject.builder()
							.put("jogador", "J1")
							.put("posicao", JsonObject.builder()
									.put("zona", "Z02").put("local", "MAR").build())
							.put("navio", JsonObject.builder()
									.put("tipo", "CARAVELA").put("tipoRotulo", "Caravela").build())
							.build()))
					.build();
			superficie.atualizarVisao(ModelosTeste.objeto(publico), "J1", Map.of(), Set.of(),
					ModelosTeste.objeto(JsonObject.builder()
							.put("jogador", "J1")
							.put("recursos", JsonObject.builder().build()).build()));
			superficie.fecharMenuAcoes();

			List<String> movimentos = new ArrayList<>();
			superficie.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
				@Override
				public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
					movimentos.add(destino.zona());
				}

				@Override
				public void aoRastrear() {
				}

				@Override
				public void aoPorto(String atividade) {
				}
			});

			MenuAcoesFlutuante.Contexto contexto = superficie.contextoMenuAtual();
			int larguraBarra = 900 - 58;
			BarraAcoesJogador referencia = new BarraAcoesJogador();
			referencia.definirCatalogo(CATALOGO);
			BarraAcoesJogador.ItemBarra mover = referencia
					.calcularLayoutPrincipal(larguraBarra, contexto).itens().stream()
					.filter(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.MOVER).findFirst()
					.orElseThrow();
			int xBarra = (int) Math.round(mover.area().centroX());
			int yBarra = 600 - BarraAcoesJogador.ALTURA_BARRA
					+ (int) Math.round(mover.area().centroY());
			superficie.receberClique(xBarra, yBarra, true);

			Set<String> destacadas = painel.zonasDestacadas();
			assertFalse(destacadas.isEmpty(), "clicar em MOVER deve destacar zonas adjacentes");
			String vizinha = destacadas.iterator().next();
			Ponto2D ancora = painel.ancoraZona(vizinha);
			// Clicar na zona destacada conclui o movimento e limpa o destaque.
			superficie.receberClique((int) Math.round(ancora.x()), (int) Math.round(ancora.y()), true);
			assertEquals(List.of(vizinha), movimentos);
			assertTrue(painel.zonasDestacadas().isEmpty());

			// Clicar novamente em MOVER e depois em qualquer ação da barra cancela.
			superficie.receberClique(xBarra, yBarra, true);
			assertFalse(painel.zonasDestacadas().isEmpty());
			BarraAcoesJogador.ItemBarra porto = referencia
					.calcularLayoutPrincipal(larguraBarra, contexto).itens().stream()
					.filter(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.PORTO).findFirst()
					.orElseThrow();
			superficie.receberClique((int) Math.round(porto.area().centroX()),
					600 - BarraAcoesJogador.ALTURA_BARRA + (int) Math.round(porto.area().centroY()), true);
			assertTrue(painel.zonasDestacadas().isEmpty());
			assertEquals(List.of(vizinha), movimentos, "cancelar não pode mover");
			superficie.liberarRecursos();
		});
	}

	@Test
	void barraAtivaSuprimeMenuFlutuanteDoNavioNoIsometrico() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			LayoutIsometrico layout = LayoutIsometrico.carregar();
			TabuleiroIsometricoPanel painel = new TabuleiroIsometricoPanel(layout, CATALOGO.mapa(),
					new FornecedorArtesPlaceholder());
			SuperficieTabuleiroIsometrica superficie = new SuperficieTabuleiroIsometrica(painel, CATALOGO);
			superficie.definirBarraAcoesAtiva(true);
			superficie.setSize(900, 600);
			superficie.doLayout();
			JsonObject publico = JsonObject.builder()
					.put("estado", "EM_ANDAMENTO")
					.put("jogadorAtivo", "J1")
					.put("acoesRestantes", BigDecimal.valueOf(2))
					.put("navios", JsonArray.of(JsonObject.builder()
							.put("jogador", "J1")
							.put("posicao", JsonObject.builder()
									.put("zona", "Z02").put("porto", "P02").put("local", "PORTO").build())
							.put("navio", JsonObject.builder()
									.put("tipo", "CARAVELA").put("tipoRotulo", "Caravela").build())
							.build()))
					.build();
			superficie.atualizarVisao(ModelosTeste.objeto(publico), "J1", Map.of("J2", "Ana"), Set.of(),
					ModelosTeste.objeto(JsonObject.builder().put("jogador", "J1")
							.put("recursos", JsonObject.builder().build()).build()));

			assertTrue(superficie.barraAcoesAtiva());
			assertFalse(superficie.overlay().isVisible(),
					"barra ativa não abre o menu flutuante automaticamente");
			assertFalse(superficie.abrirMenuAcoes(), "barra ativa bloqueia a abertura do menu flutuante");
			Ponto2D navio = painel.ancoraNavioProprio();
			superficie.receberClique((int) Math.round(navio.x()), (int) Math.round(navio.y()), true);
			assertFalse(superficie.overlay().isVisible(), "clique no navio não abre o menu com a barra ativa");

			superficie.definirBarraAcoesAtiva(false);
			assertTrue(superficie.abrirMenuAcoes(), "com a barra desativada o menu flutuante volta a abrir");
			assertTrue(superficie.overlay().isVisible());
			superficie.liberarRecursos();
		});
	}
}
