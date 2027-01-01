package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.AdaptadorProtocoloJson;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class SuperficieTabuleiroTest {

	private static final int LARGURA = 900;
	private static final int ALTURA = 600;

	private static final class AleatoriedadeFixa implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	@Test
	void tabuleiroClassicoImplementaSuperficiePorDelegacao() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("P-SUPERFICIE", List.of("J1", "J2"), preparacao);
		ObjetoApresentacao publica = ModelosTeste.objeto(
				AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1")));

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		SuperficieTabuleiro superficie = panel;
		superficie.atualizarVisao(publica, "J1", Map.of("J2", "Ana"), Set.of(), ObjetoApresentacao.empty());

		MenuAcoesFlutuante.Contexto contexto = superficie.contextoMenuAtual();
		assertEquals(panel.contextoMenuAtual(), contexto);
		assertFalse(contexto.zona().isBlank());

		SuperficieTabuleiro.AncoraTela navio = superficie.ancoraNavioProprio();
		assertNotNull(navio);
		assertEquals(panel.posicaoNavioProprio().x(), navio.x(), 0.001);
		assertNotNull(superficie.ancoraZona(contexto.zona()));
		assertNotNull(superficie.ancoraPorto("P01"));

		List<ModeloItemZona> itens = superficie.itensZona(contexto.zona());
		assertNotNull(itens);
		assertEquals(panel.menuZona().isAberto(), false);
		assertTrue(superficie.abrirMenuZona(contexto.zona()));
		assertTrue(panel.menuZona().isAberto());
		superficie.fecharMenuZona();
		assertFalse(panel.menuZona().isAberto());

		superficie.receberClique((int) Math.round(navio.x()), (int) Math.round(navio.y()), true);
		assertTrue(panel.menuAcoes().isAberto(), "clique no navio abre o menu de ações");
		superficie.receberHover((int) Math.round(navio.x()), (int) Math.round(navio.y()));
		superficie.receberRoda((int) Math.round(navio.x()), (int) Math.round(navio.y()), 1);
		superficie.receberSaidaMouse();
		superficie.fecharMenuAcoes();
		assertFalse(panel.menuAcoes().isAberto());

		panel.liberarRecursos();
	}

	@Test
	void barraAtivaSuprimeMenuFlutuanteDoJogadorNoClassico() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("P-SEM-MENU", List.of("J1", "J2"), preparacao);
		ObjetoApresentacao publica = ModelosTeste.objeto(
				AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1")));

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.definirBarraAcoesAtiva(true);
		panel.atualizarVisao(publica, "J1", Map.of("J2", "Ana"), Set.of(), ObjetoApresentacao.empty());

		assertTrue(panel.barraAcoesAtiva());
		assertFalse(panel.menuAcoes().isAberto(), "barra ativa não abre o menu flutuante automaticamente");
		assertFalse(panel.abrirMenuAcoes(), "barra ativa bloqueia a abertura do menu flutuante");

		TabuleiroPanel.PosicaoNavioProprio posicao = panel.posicaoNavioProprio();
		assertNotNull(posicao);
		panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0,
				(int) Math.round(posicao.x()), (int) Math.round(posicao.y()), 1, false,
				MouseEvent.BUTTON1));
		assertFalse(panel.menuAcoes().isAberto(), "clique no navio não abre o menu com a barra ativa");

		panel.definirBarraAcoesAtiva(false);
		assertTrue(panel.abrirMenuAcoes(), "com a barra desativada o menu flutuante volta a abrir");
		assertTrue(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void contextoHelperMontaContextoSemDependerDoPainelClassico() {
		ContextoMenuTabuleiro helper = new ContextoMenuTabuleiro(CatalogoXml.carregar(), null, null);
		ContextoMenuTabuleiro.Estado estado = new ContextoMenuTabuleiro.Estado(
				new ContextoMenuTabuleiro.Visao(
						ModelosTeste.objeto(JsonObject.builder()
								.put("missoes", com.dsg.nexusmod.json.JsonArray.empty())
								.build()),
						ObjetoApresentacao.empty(), "J1", Map.of("J2", "Ana"),
						List.of(new ContextoMenuTabuleiro.ZonaMenu("Z01", "Nassau", List.of("Z02")),
								new ContextoMenuTabuleiro.ZonaMenu("Z02", "Havana", List.of("Z01"))),
						List.of(new ContextoMenuTabuleiro.PortoMenu("P01", "Porto de Nassau", "Z01",
								"INGLATERRA")),
						List.of(new ContextoMenuTabuleiro.NavioMenu("J1", "Z01", "P01", "PORTO", true)),
						List.of()),
				new ContextoMenuTabuleiro.Turno(false, "J1", "", 2, false, false, Set.of(), Set.of()),
				new ContextoMenuTabuleiro.Privado(true, 2, 2, false, ObjetoApresentacao.empty(),
						ObjetoApresentacao.empty(), ObjetoApresentacao.empty(), true, "", false));

		MenuAcoesFlutuante.Contexto contexto = helper.contexto(estado,
				new ContextoMenuTabuleiro.NavioMenu("J1", "Z01", "P01", "PORTO", true));
		assertTrue(contexto.podeAgir());
		assertTrue(contexto.emPorto());
		assertEquals("Z01", contexto.zona());
		assertTrue(contexto.portoZona().isBlank());
		assertTrue(contexto.destinos().isEmpty());

		MenuAcoesFlutuante.Contexto noMar = helper.contexto(estado,
				new ContextoMenuTabuleiro.NavioMenu("J1", "Z01", "", "MAR", true));
		assertFalse(noMar.emPorto());
		assertEquals("P01", noMar.portoZona());
		assertEquals(1, noMar.destinos().size());
		assertEquals("Z02", noMar.destinos().get(0).zona());
		List<ModeloItemZona> itensZona = helper.itensZona(estado, "Z01");
		assertFalse(itensZona.isEmpty());
		assertEquals(ModeloItemZona.Tipo.ZONA, itensZona.get(0).tipo());
		assertEquals(1, helper.rotasParaZona(estado, noMar, "Z02", false).size());
	}
}
