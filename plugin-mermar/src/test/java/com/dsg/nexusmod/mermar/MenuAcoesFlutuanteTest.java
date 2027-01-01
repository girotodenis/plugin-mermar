package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Aleatoriedade;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Dado;
import com.dsg.nexusmod.mermar.dominio.FaceDado;
import com.dsg.nexusmod.mermar.dominio.GanchosPartida;
import com.dsg.nexusmod.mermar.dominio.JanelaSuspensao;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PosicaoNavio;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;
import com.dsg.nexusmod.mermar.rede.AdaptadorProtocoloJson;

class MenuAcoesFlutuanteTest {

	private static final int LARGURA = 900;
	private static final int ALTURA = 600;

	private static final class AleatoriedadeFixa implements Aleatoriedade {

		@Override
		public <T> void embaralhar(List<T> lista) {
			Collections.reverse(lista);
		}

		@Override
		public int proximoInt(int limite) {
			return 0;
		}
	}

	private static Partida partida() {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-MENU", List.of("J1", "J2"), preparacao);
	}

	private static Partida partidaComDado(Dado dado) {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				new AleatoriedadeFixa());
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		return new Partida("M-MENU-DECISAO", List.of("J1", "J2"), preparacao, dado);
	}

	private static Aleatoriedade aleatoriedadeMissoesPrimeiro(String... ids) {
		return new Aleatoriedade() {
			@Override
			public <T> void embaralhar(List<T> lista) {
				if (lista.isEmpty() || !(lista.get(0) instanceof Carta primeira)
						|| primeira.tipo() != TipoCarta.MISSAO) {
					return;
				}
				List<Carta> originais = new ArrayList<>();
				for (T item : lista) {
					originais.add((Carta) item);
				}
				List<Carta> reordenadas = new ArrayList<>();
				for (String id : ids) {
					originais.stream().filter(carta -> carta.id().equals(id)).findFirst()
							.ifPresent(reordenadas::add);
				}
				for (Carta carta : originais) {
					if (!reordenadas.contains(carta)) {
						reordenadas.add(carta);
					}
				}
				@SuppressWarnings("unchecked")
				List<Carta> destino = (List<Carta>) lista;
				destino.clear();
				destino.addAll(reordenadas);
			}

			@Override
			public int proximoInt(int limite) {
				return 0;
			}
		};
	}

	private static Partida partidaComMissoesEmPortoRoyal(String... missoes) {
		Preparacao preparacao = new Preparacao(CatalogoXml.carregar(), List.of("J1", "J2"),
				aleatoriedadeMissoesPrimeiro(missoes));
		preparacao.escolherNavio("J1", TipoNavio.ESCUNA);
		preparacao.escolherNavio("J2", TipoNavio.CARAVELA);
		Partida partida = new Partida("M-MENU-MISSAO", List.of("J1", "J2"), preparacao);
		partida.registrarMovimento("J1", "Z09", "P09");
		return partida;
	}

	private static JsonObject cargaDeTeste() {
		return JsonObject.builder()
				.put("recursos", JsonObject.builder()
						.put("carga", JsonArray.of(JsonObject.builder()
								.put("id", "CARGA-1").put("mercadoria", "RUM").build()))
						.build())
				.build();
	}

	private static TabuleiroPanel painelCom(Partida partida) {
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(), Set.of(),
				ModelosTeste.objeto(cargaDeTeste()));
		return panel;
	}

	private static TabuleiroPanel painelComModoTeste(Partida partida) {
		JsonObject publica = AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"));
		JsonObject.Builder builder = JsonObject.builder();
		for (String chave : publica.keys()) {
			builder.put(chave, publica.get(chave));
		}
		builder.put("modoTeste", true);
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(builder.build()), "J1", Map.of(), Set.of(), ModelosTeste.objeto(cargaDeTeste()));
		return panel;
	}

	private static TabuleiroPanel painelSemCarga(Partida partida) {
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(), Set.of(),
				ModelosTeste.objeto(JsonObject.builder().put("recursos", JsonObject.builder()
						.put("carga", JsonArray.empty()).build()).build()));
		return panel;
	}

	private static void clicarEm(TabuleiroPanel panel, double x, double y) {
		panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0,
				(int) Math.round(x), (int) Math.round(y), 1, false, MouseEvent.BUTTON1));
	}

	private static void moverMouse(TabuleiroPanel panel, double x, double y) {
		panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_MOVED, System.currentTimeMillis(), 0,
				(int) Math.round(x), (int) Math.round(y), 0, false));
	}

	private static void abrirMenuPeloNavio(TabuleiroPanel panel) {
		if (panel.barraAcoesAtiva()) {
			panel.definirBarraAcoesAtiva(false);
		}
		if (!panel.menuAcoes().isAberto()) {
			TabuleiroPanel.PosicaoNavioProprio posicao = panel.posicaoNavioProprio();
			assertNotNull(posicao, "navio do jogador deve estar renderizado");
			clicarEm(panel, posicao.x(), posicao.y());
		}
		assertTrue(panel.menuAcoes().isAberto(), "clique no próprio barco abre o menu flutuante");
	}

	private static void passarTurno(Partida partida, String jogador) {
		partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1,
				AdaptadorProtocoloJson.paraComando(JsonObject.builder().put("acao", Partida.ACAO_PASSAR).build()));
	}

	private static void aplicar(Partida partida, String jogador, JsonObject comando) {
		assertTrue(partida.aplicarComando(jogador, partida.ultimaSequencia(jogador) + 1, AdaptadorProtocoloJson.paraComando(comando)).aplicado());
	}

	private static MenuAcoesFlutuante.Layout layoutAtual(TabuleiroPanel panel) {
		TabuleiroPanel.PosicaoNavioProprio posicao = panel.posicaoNavioProprio();
		return panel.menuAcoes().calcularLayout(LARGURA, ALTURA, (int) Math.round(posicao.x()),
				(int) Math.round(posicao.y()), panel.contextoMenuAtual());
	}

	private static MenuZonaFlutuante.Layout layoutZonaAtual(TabuleiroPanel panel) {
		int largura = panel.getWidth();
		int altura = panel.getHeight();
		double[] ancora = panel.posicaoAncoraZona(panel.menuZona().zonaId(), largura, altura);
		assertNotNull(ancora);
		return panel.menuZona().calcularLayout(largura, altura, (int) Math.round(ancora[0]),
				(int) Math.round(ancora[1]));
	}

	private static void escolherRotaPelaZona(TabuleiroPanel panel, String zona, List<String> rota) {
		assertTrue(panel.abrirMenuZona(zona));
		MenuZonaFlutuante.Retangulo acao = layoutZonaAtual(panel).acaoMover();
		assertNotNull(acao);
		moverMouse(panel, acao.centroX(), acao.centroY());
		MenuZonaFlutuante.Layout layout = layoutZonaAtual(panel);
		if (layout.rotas().isEmpty()) {
			clicarEm(panel, acao.centroX(), acao.centroY());
			return;
		}
		for (int tentativa = 0; tentativa < 100; tentativa++) {
			layout = layoutZonaAtual(panel);
			Optional<MenuZonaFlutuante.ItemRota> item = layout.rotas().stream()
					.filter(opcao -> opcao.rota().destino().rota().equals(rota)).findFirst();
			if (item.isPresent()) {
				clicarEm(panel, item.get().area().centroX(), item.get().area().centroY());
				return;
			}
			clicarEm(panel, layout.proxima().centroX(), layout.proxima().centroY());
		}
		throw new AssertionError("Rota não encontrada: " + rota);
	}

	private static JsonObject visaoCom(JsonObject original, String chave, String valor) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String campo : original.keys()) {
			builder.put(campo, original.get(campo));
		}
		return builder.put(chave, valor).build();
	}

	private static JsonObject visaoComAcoes(JsonObject original, int acoes) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String campo : original.keys()) {
			builder.put(campo, original.get(campo));
		}
		return builder.put("acoesRestantes", BigDecimal.valueOf(acoes)).build();
	}

	private static MenuAcoesFlutuante.ItemPrincipal itemPrincipal(TabuleiroPanel panel,
			MenuAcoesFlutuante.AcaoPrincipal acao) {
		return layoutAtual(panel).itens().stream().filter(item -> item.acao() == acao).findFirst().orElseThrow();
	}

	private static void pairarSobrePrincipal(TabuleiroPanel panel, MenuAcoesFlutuante.AcaoPrincipal acao) {
		MenuAcoesFlutuante.ItemPrincipal item = itemPrincipal(panel, acao);
		moverMouse(panel, item.area().centroX(), item.area().centroY());
	}

	private static MenuAcoesFlutuante.ItemSubmenu itemSubmenu(TabuleiroPanel panel, String chave) {
		return layoutAtual(panel).submenus().stream()
				.filter(item -> item.destino() != null && item.destino().zona().equals(chave)
						|| chave.equals(item.atividade()))
				.findFirst().orElseThrow();
	}

	private static String[] zonaComMercadorEPorto(Partida partida) {
		for (String zona : partida.tabuleiro().mercadorPorZona().keySet()) {
			var porto = partida.tabuleiro().portoDaZona(zona);
			if (porto != null) {
				return new String[] { zona, porto.id() };
			}
		}
		throw new IllegalStateException("esperava zona com mercador e porto");
	}

	private static MenuAcoesFlutuante.ItemSubmenu itemRastrear(TabuleiroPanel panel, String alvo) {
		return layoutAtual(panel).submenus().stream()
				.filter(item -> item.alvo() != null && alvo.equals(item.alvo().alvo()))
				.findFirst().orElseThrow();
	}

	private static MenuAcoesFlutuante.Ouvinte ouvinteRastreio(List<String> alvos) {
		return new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
				alvos.add("");
			}

			@Override
			public void aoRastrear(String alvo) {
				alvos.add(alvo);
			}

			@Override
			public void aoPorto(String atividade) {
			}
		};
	}

	private static JsonObject comNpcNaZona(JsonObject publica, String zona, String id, String capitao) {
		JsonObject npc = JsonObject.builder()
				.put("id", id)
				.put("capitao", capitao)
				.put("categoria", "MARINHA")
				.put("nacao", "ESPANHA")
				.put("embarcacao", "FRAGATA")
				.put("embarcacaoRotulo", "Fragata")
				.put("zona", zona)
				.build();
		JsonObject.Builder builder = JsonObject.builder();
		for (String chave : publica.keys()) {
			builder.put(chave, publica.get(chave));
		}
		builder.put("npcs", JsonArray.of(npc));
		return builder.build();
	}

	private static JsonObject comAlvosRastreados(JsonObject publica, List<String> alvos) {
		JsonObject turno = publica.getObject("turno").orElse(JsonObject.empty());
		JsonObject.Builder turnoBuilder = JsonObject.builder();
		for (String chave : turno.keys()) {
			turnoBuilder.put(chave, turno.get(chave));
		}
		turnoBuilder.putStrings("alvosRastreados", alvos);
		JsonObject.Builder builder = JsonObject.builder();
		for (String chave : publica.keys()) {
			builder.put(chave, publica.get(chave));
		}
		builder.put("turno", turnoBuilder.build());
		return builder.build();
	}

	private static boolean aguardarCondicao(java.util.function.BooleanSupplier condicao, long limiteMs) {
		long fim = System.currentTimeMillis() + limiteMs;
		while (System.currentTimeMillis() < fim) {
			if (condicao.getAsBoolean()) {
				return true;
			}
			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return false;
			}
		}
		return condicao.getAsBoolean();
	}

	@Test
	void cliqueNoBarcoAbreMenuECliqueForaFecha() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z02", "");
		TabuleiroPanel panel = painelCom(partida);

		assertTrue(panel.menuAcoes().isAberto(),
				"na vez do jogador o menu abre automaticamente como se o barco fosse clicado");
		panel.menuAcoes().fechar();
		assertFalse(panel.menuAcoes().isAberto());
		abrirMenuPeloNavio(panel);

		clicarEm(panel, 4, 4);
		assertFalse(panel.menuAcoes().isAberto(), "clique fora do menu deve fechá-lo");
		panel.liberarRecursos();
	}

	@Test
	void passarMouseEmMoverListaApenasZonasAdjacentes() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z02", "");
		TabuleiroPanel panel = painelCom(partida);
		abrirMenuPeloNavio(panel);

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER);
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.MOVER, panel.menuAcoes().submenuAtivo(),
				"pairar em Mover abre a lista de destinos");

		List<MenuAcoesFlutuante.ItemSubmenu> destinos = layoutAtual(panel).submenus();
		assertTrue(destinos.stream().noneMatch(item -> item.destino() != null
				&& !item.destino().porto().isBlank()),
				"Mover não oferece mais entrada ou saída de porto");
		assertTrue(destinos.stream().noneMatch(item -> item.destino() != null
				&& "Z02".equals(item.destino().zona())),
				"Mover não oferece o mar ou o porto da própria zona");
		assertTrue(destinos.stream().anyMatch(item -> item.destino() != null
				&& "Z01".equals(item.destino().zona()) && item.destino().porto().isBlank()),
				"Nassau é adjacente a Havana pelo mar");
		assertTrue(destinos.stream().anyMatch(item -> item.destino() != null
				&& "Z04".equals(item.destino().zona())), "Tortuga é adjacente a Havana pelo mar");
		panel.liberarRecursos();
	}

	@Test
	void moverNoPortoFicaDesabilitadoSemDestinos() {
		Partida partida = partida();
		TabuleiroPanel panel = painelCom(partida);
		abrirMenuPeloNavio(panel);

		MenuAcoesFlutuante.ItemPrincipal mover = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.MOVER);
		assertFalse(mover.habilitado(), "atracado não é possível mover pelo submenu Mover");
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER);
		assertTrue(layoutAtual(panel).submenus().stream().allMatch(item -> item.destino() == null),
				"Mover a partir do porto não lista destinos");
		panel.liberarRecursos();
	}

	@Test
	void acaoAtracarDesatracarMudaConformeContextoEDisparaOuvinte() {
		Partida partidaPorto = partida();
		TabuleiroPanel panelPorto = painelCom(partidaPorto);
		List<String> eventosPorto = new ArrayList<>();
		panelPorto.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoDesatracar(String zona) {
				eventosPorto.add("desatracar:" + zona);
			}
		});
		abrirMenuPeloNavio(panelPorto);
		MenuAcoesFlutuante.ItemPrincipal desatracar = itemPrincipal(panelPorto,
				MenuAcoesFlutuante.AcaoPrincipal.ATRACAR);
		assertEquals("DESATRACAR", desatracar.titulo());
		assertTrue(desatracar.habilitado(), "atracado pode desatracar na própria vez");
		clicarEm(panelPorto, desatracar.area().centroX(), desatracar.area().centroY());
		assertEquals(1, eventosPorto.size());
		assertTrue(eventosPorto.get(0).matches("desatracar:\\S+"),
				"desatracar deve informar a zona atual: " + eventosPorto);
		panelPorto.liberarRecursos();

		Partida partidaMar = partida();
		partidaMar.registrarMovimento("J1", "Z02", "");
		TabuleiroPanel panelMar = painelCom(partidaMar);
		List<String> eventosMar = new ArrayList<>();
		panelMar.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoAtracar(String zona, String porto) {
				eventosMar.add("atracar:" + zona + ":" + porto);
			}
		});
		abrirMenuPeloNavio(panelMar);
		MenuAcoesFlutuante.ItemPrincipal atracar = itemPrincipal(panelMar,
				MenuAcoesFlutuante.AcaoPrincipal.ATRACAR);
		assertEquals("ATRACAR", atracar.titulo());
		assertTrue(atracar.habilitado(), "no mar com porto na zona pode atracar");
		clicarEm(panelMar, atracar.area().centroX(), atracar.area().centroY());
		assertEquals(1, eventosMar.size());
		assertTrue(eventosMar.get(0).matches("atracar:Z02:\\S+"),
				"atracar deve informar zona e porto da zona: " + eventosMar);
		panelMar.liberarRecursos();
	}

	@Test
	void passarFicaDesabilitadoEnquantoHouverAcoesRestantes() {
		Partida partida = partida();
		TabuleiroPanel panel = painelCom(partida);
		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoPassar() {
				eventos.add("passar");
			}
		});
		abrirMenuPeloNavio(panel);
		MenuAcoesFlutuante.ItemPrincipal passar = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.PASSAR);
		assertEquals("PASSAR A VEZ", passar.titulo());
		assertFalse(passar.habilitado(), "passar só fica disponível após usar todas as ações");
		assertEquals("Disponível após usar todas as ações", passar.dica());
		clicarEm(panel, passar.area().centroX(), passar.area().centroY());
		assertTrue(eventos.isEmpty(), "clicar em passar desabilitado não dispara o ouvinte");
		panel.liberarRecursos();
	}

	@Test
	void semAcoesRestantesMantemPassarHabilitadoNoContextoDoMeuTurno() {
		MenuAcoesFlutuante menu = new MenuAcoesFlutuante();
		MenuAcoesFlutuante.Contexto contexto = new MenuAcoesFlutuante.Contexto(
				true, false, "Sem ações restantes", List.of(), "", "", "", List.of(),
				List.of(), "", "", null, null, false, null, "", false, true, "", false);
		MenuAcoesFlutuante.Layout layout = menu.calcularLayout(LARGURA, ALTURA, 450, 300, contexto);
		MenuAcoesFlutuante.ItemPrincipal passar = layout.itens().stream()
				.filter(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.PASSAR)
				.findFirst().orElseThrow();
		assertTrue(passar.habilitado());
	}

	@Test
	void modoTesteHabilitaPassarComAcoesRestantes() {
		Partida partida = partida();
		TabuleiroPanel panel = painelComModoTeste(partida);
		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoPassar() {
				eventos.add("passar");
			}
		});
		abrirMenuPeloNavio(panel);
		MenuAcoesFlutuante.ItemPrincipal passar = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.PASSAR);
		assertEquals("PASSAR A VEZ", passar.titulo());
		assertTrue(passar.habilitado(), "no modo teste passar fica disponível com ações restantes");
		clicarEm(panel, passar.area().centroX(), passar.area().centroY());
		assertEquals(List.of("passar"), eventos);
		assertFalse(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void clicarEmDestinoDoSubmenuMoverDisparaAcao() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z02", "");
		TabuleiroPanel panel = painelCom(partida);
		List<MenuAcoesFlutuante.OpcaoMover> movidos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
				movidos.add(destino);
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER);

		MenuAcoesFlutuante.ItemSubmenu destino = itemSubmenu(panel, "Z01");
		clicarEm(panel, destino.area().centroX(), destino.area().centroY());

		assertEquals(1, movidos.size());
		assertEquals("Z01", movidos.get(0).zona());
		assertTrue(movidos.get(0).porto().isBlank());
		assertFalse(panel.menuAcoes().isAberto(), "menu fecha após o destino ser selecionado");
		panel.liberarRecursos();
	}

	@Test
	void submenuMoverExpandeRotaECliqueNoTerceiroNivelPreservaOsTresTrechos() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z02", "");
		TabuleiroPanel panel = painelCom(partida);
		List<MenuAcoesFlutuante.OpcaoMover> movidos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
				movidos.add(destino);
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER);
		MenuAcoesFlutuante.ItemSubmenu primeiro = layoutAtual(panel).submenus().stream()
				.filter(item -> item.destino() != null && item.destino().proximas().stream()
						.anyMatch(proxima -> !proxima.proximas().isEmpty()))
				.findFirst().orElseThrow();
		moverMouse(panel, primeiro.area().centroX(), primeiro.area().centroY());
		MenuAcoesFlutuante.ItemSubmenu segundo = layoutAtual(panel).niveisMover().get(0).itens().stream()
				.filter(item -> !item.destino().proximas().isEmpty()).findFirst().orElseThrow();
		moverMouse(panel, segundo.area().centroX(), segundo.area().centroY());
		MenuAcoesFlutuante.ItemSubmenu terceiro = layoutAtual(panel).niveisMover().get(1).itens().get(0);
		assertEquals(List.of(primeiro.destino().zona(), segundo.destino().zona(), terceiro.destino().zona()),
				terceiro.destino().rota());
		assertFalse(terceiro.destino().rota().contains("Z02"));
		clicarEm(panel, terceiro.area().centroX(), terceiro.area().centroY());
		assertEquals(List.of(terceiro.destino()), movidos);
		panel.liberarRecursos();
	}

	@Test
	void profundidadeDoMenuRespeitaAcoesRestantes() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z02", "");
		JsonObject publica = AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"));
		for (int restantes = 1; restantes <= 3; restantes++) {
			JsonObject.Builder visao = JsonObject.builder();
			for (String chave : publica.keys()) {
				visao.put(chave, publica.get(chave));
			}
			visao.put("acoesRestantes", BigDecimal.valueOf(restantes));
			TabuleiroPanel panel = new TabuleiroPanel();
			panel.setSize(LARGURA, ALTURA);
			panel.atualizarVisaoPublica(ModelosTeste.objeto(visao.build()), "J1", Map.of(), Set.of(), ModelosTeste.objeto(cargaDeTeste()));
			List<MenuAcoesFlutuante.OpcaoMover> nivel = panel.contextoMenuAtual().destinos();
			for (int profundidade = 1; profundidade <= restantes; profundidade++) {
				assertFalse(nivel.isEmpty());
				assertEquals(profundidade, nivel.get(0).rota().size());
				nivel = nivel.get(0).proximas();
			}
			assertTrue(nivel.isEmpty());
			panel.liberarRecursos();
		}
	}

	@Test
	void menuDaZonaListaTodasAsRotasEPermiteEscolherInclusiveAposRolar() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z04", "");
		TabuleiroPanel panel = painelCom(partida);
		List<MenuAcoesFlutuante.OpcaoMover> movidos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
				movidos.add(destino);
			}
			@Override
			public void aoRastrear() {
			}
			@Override
			public void aoPorto(String atividade) {
			}
		});
		assertTrue(panel.abrirMenuZona("Z10"));
		var acao = layoutZonaAtual(panel).acaoMover();
		assertNotNull(acao);
		moverMouse(panel, acao.centroX(), acao.centroY());
		var inicio = layoutZonaAtual(panel);
		assertTrue(inicio.rotas().stream().anyMatch(item -> item.rota().destino().rota().size() == 2));
		assertTrue(inicio.rotas().size() < 9);
		Set<List<String>> caminhos = new HashSet<>();
		inicio.rotas().forEach(item -> caminhos.add(item.rota().destino().rota()));
		int x = (int) inicio.caixaSubmenu().centroX();
		int y = (int) inicio.caixaSubmenu().centroY();
		panel.dispatchEvent(new MouseWheelEvent(panel, MouseEvent.MOUSE_WHEEL, System.currentTimeMillis(), 0,
				x, y, 0, false, MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, 10));
		var fim = layoutZonaAtual(panel);
		fim.rotas().forEach(item -> caminhos.add(item.rota().destino().rota()));
		assertEquals(9, caminhos.size(), "todas as rotas distintas devem ficar acessíveis");
		assertTrue(fim.rotas().stream().anyMatch(item -> item.rota().destino().rota().size() == 3));
		var ultima = fim.rotas().get(fim.rotas().size() - 1);
		List<String> escolhida = ultima.rota().destino().rota();
		clicarEm(panel, ultima.area().centroX(), ultima.area().centroY());
		assertEquals(List.of(escolhida), movidos.stream().map(MenuAcoesFlutuante.OpcaoMover::rota).toList());
		assertFalse(panel.menuZona().isAberto());

		panel.setSize(360, 300);
		assertTrue(panel.abrirMenuZona("Z10"));
		acao = layoutZonaAtual(panel).acaoMover();
		moverMouse(panel, acao.centroX(), acao.centroY());
		var compacto = layoutZonaAtual(panel);
		assertTrue(compacto.caixaSubmenu().x() >= 0);
		assertTrue(compacto.caixaSubmenu().x() + compacto.caixaSubmenu().largura() <= 360);
		assertTrue(compacto.rotas().get(0).area().largura() > 0);
		clicarEm(panel, compacto.proxima().centroX(), compacto.proxima().centroY());
		assertEquals(1, layoutZonaAtual(panel).primeiraRota());
		clicarEm(panel, layoutZonaAtual(panel).anterior().centroX(), layoutZonaAtual(panel).anterior().centroY());
		assertEquals(0, layoutZonaAtual(panel).primeiraRota());
		var outra = layoutZonaAtual(panel).rotas().get(0);
		clicarEm(panel, outra.area().centroX(), outra.area().centroY());
		assertEquals(outra.rota().destino().rota(), movidos.get(1).rota());
		panel.liberarRecursos();
	}

	@Test
	void menuDaZonaAtualizaDisponibilidadeSemOcultarItensPublicos() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z04", "");
		TabuleiroPanel panel = painelCom(partida);
		JsonObject publica = AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"));
		assertTrue(panel.abrirMenuZona("Z10"));
		assertNotNull(layoutZonaAtual(panel).acaoMover());
		int itens = panel.menuZona().itens().size();

		panel.atualizarVisaoPublica(ModelosTeste.objeto(visaoComAcoes(publica, 1)), "J1", Map.of(), Set.of(), ModelosTeste.objeto(cargaDeTeste()));
		assertTrue(panel.menuZona().isAberto());
		assertNull(layoutZonaAtual(panel).acaoMover(), "destino de dois trechos não cabe em uma ação");
		assertEquals(itens, panel.menuZona().itens().size());

		assertTrue(panel.abrirMenuZona("Z05"));
		assertNotNull(layoutZonaAtual(panel).acaoMover(), "zona adjacente cabe em uma ação");
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visaoComAcoes(publica, 0)), "J1", Map.of(), Set.of(), ModelosTeste.objeto(cargaDeTeste()));
		assertNull(layoutZonaAtual(panel).acaoMover());
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visaoCom(publica, "aguardandoJogador", "J2")),
				"J1", Map.of(), Set.of(), ModelosTeste.objeto(cargaDeTeste()));
		assertNull(layoutZonaAtual(panel).acaoMover());
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visaoCom(publica, "jogadorAtivo", "J2")),
				"J1", Map.of(), Set.of(), ModelosTeste.objeto(cargaDeTeste()));
		assertTrue(panel.menuZona().isAberto());
		assertNull(layoutZonaAtual(panel).acaoMover(), "fora da vez a ação não aparece");
		partida.registrarMovimento("J1", "Z04", "P04");
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(), Set.of(),
				ModelosTeste.objeto(cargaDeTeste()));
		assertTrue(panel.abrirMenuZona("Z05"));
		assertNull(layoutZonaAtual(panel).acaoMover(), "embarcação atracada não pode navegar");
		panel.liberarRecursos();
	}

	@Test
	void menuDaZonaComUmaUnicaRotaSelecionaDiretamente() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z04", "");
		TabuleiroPanel panel = painelCom(partida);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(visaoComAcoes(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1")), 1)),
				"J1", Map.of(), Set.of(), ModelosTeste.objeto(cargaDeTeste()));
		List<MenuAcoesFlutuante.OpcaoMover> movidos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
				movidos.add(destino);
			}
			@Override
			public void aoRastrear() {
			}
			@Override
			public void aoPorto(String atividade) {
			}
		});
		escolherRotaPelaZona(panel, "Z05", List.of("Z05"));
		assertEquals(List.of(List.of("Z05")), movidos.stream().map(MenuAcoesFlutuante.OpcaoMover::rota).toList());
		panel.liberarRecursos();
	}

	@Test
	void rotaEmRedeExecutaCadaTrechoComUmaAcao() throws Exception {
		verificarRotaEmRede(false, 2, false);
	}

	@Test
	void rotaEmRedeDeTresTrechosConsomeTresAcoes() throws Exception {
		verificarRotaEmRede(false, 3, false);
	}

	@Test
	void rotaEmRedeParaNaZonaDeInterrupcaoSemConsumirTrechosRestantes() throws Exception {
		verificarRotaEmRede(true, 2, false);
	}

	@Test
	void rotaPelaZonaEmRedeConsomeTresAcoes() throws Exception {
		verificarRotaEmRede(false, 3, true);
	}

	@Test
	void rotaPelaZonaEmRedeInterrompeNoEncontro() throws Exception {
		verificarRotaEmRede(true, 2, true);
	}

	private void verificarRotaEmRede(boolean interromper, int trechos, boolean pelaZona) throws Exception {
		int porta;
		try (ServerSocket socket = new ServerSocket(0)) {
			porta = socket.getLocalPort();
		}
		ConfiguracaoRede config = new ConfiguracaoRede(porta, 2, 2, false, 2000, 10000, 30000);
		MermarEstadoJogo host = new MermarEstadoJogo(CatalogoXml.carregar(), config);
		MermarEstadoJogo convidado = new MermarEstadoJogo(CatalogoXml.carregar(), config);
		MermarTelaController[] controller = new MermarTelaController[1];
		try {
			host.rede().hospedar("Sala", "Host", porta);
			convidado.rede().entrar("127.0.0.1", porta, "Convidado");
			convidado.rede().cliente().marcarPronto(true);
			var servidor = host.rede().servidor();
			assertTrue(aguardarCondicao(() -> servidor.salaSnapshot().participantes().size() == 2
					&& servidor.salaSnapshot().participante(convidado.rede().cliente().idJogador()).pronto(), 5000));
			host.rede().cliente().iniciarPartida();
			assertTrue(aguardarCondicao(() -> servidor.partida() != null, 5000));
			host.rede().cliente().escolherNavio(TipoNavio.ESCUNA);
			convidado.rede().cliente().escolherNavio(TipoNavio.CARAVELA);
			assertTrue(aguardarCondicao(() -> servidor.partida().preparacao().revelada()
					&& !servidor.partida().jogadorAtivo().isBlank(), 5000));
			Partida partida = servidor.partida();
			String jogador = partida.jogadorAtivo();
			MermarEstadoJogo ativo = jogador.equals(host.rede().cliente().idJogador()) ? host : convidado;
			assertTrue(aguardarCondicao(() -> ativo.ultimoEstadoPartida() != null
					&& ativo.ultimoEstadoPartida().privada().getObject("resumoTurno").isPresent(), 5000),
					"o jogador ativo deve receber o resumo de início de turno antes de confirmar");
			long sequenciaResumo = ativo.rede().cliente().enviarComando(
					JsonObject.builder().put("acao", Partida.ACAO_CONFIRMAR_RESUMO).build()).sequencia();
			assertTrue(aguardarCondicao(() -> partida.ultimaSequencia(jogador) >= sequenciaResumo
					&& ativo.ultimoEstadoPartida() != null
					&& ativo.ultimoEstadoPartida().privada().getObject("resumoTurno").isEmpty(), 5000),
					"a confirmação do resumo deve ser publicada antes de reconfigurar a partida");
			partida.definirModoTeste(true);
			while (!partida.npcs().isEmpty()) {
				partida.removerNpcDerrotado(partida.npcs().get(0).id());
			}
			partida.registrarMovimento(jogador, "Z02", "");
			if (interromper) {
				partida.definirGanchos(new GanchosPartida() {
					@Override
					public Optional<JanelaSuspensao> aoEntrarNoMar(Partida p, String id, PosicaoNavio origem,
							PosicaoNavio destino) {
						return Optional.of(JanelaSuspensao.de("NPC-TESTE", id, "Encontro no mar",
								List.of("CONTINUAR")));
					}
				});
			}
			servidor.publicarEstadoPartida();
			assertTrue(aguardarCondicao(() -> ativo.ultimoEstadoPartida() != null
					&& ativo.ultimoEstadoPartida().getObject("visaoPublica")
							.flatMap(publica -> publica.getBoolean("modoTeste")).orElse(false), 5000));
			String[] destinos = new String[trechos];
			double[] posicoes = new double[6];
			SwingUtilities.invokeAndWait(() -> {
				controller[0] = new MermarTelaController(ativo, TabuleiroClassicoTeste.dependencias());
				TabuleiroPanel panel = controller[0].tabuleiro();
				panel.setSize(LARGURA, ALTURA);
				controller[0].onInit(new UiHostFake());
				TabuleiroPanel.PosicaoNavioProprio origem = panel.posicaoNavioProprio();
				posicoes[0] = origem.x();
				posicoes[1] = origem.y();
				abrirMenuPeloNavio(panel);
				pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER);
				MenuAcoesFlutuante.ItemSubmenu primeiro = layoutAtual(panel).submenus().stream()
						.filter(item -> item.destino() != null && item.destino().proximas().stream()
								.anyMatch(proxima -> trechos == 2 || !proxima.proximas().isEmpty()))
						.findFirst().orElseThrow();
				moverMouse(panel, primeiro.area().centroX(), primeiro.area().centroY());
				MenuAcoesFlutuante.ItemSubmenu segundo = layoutAtual(panel).niveisMover().get(0).itens().stream()
						.filter(item -> trechos == 2 || !item.destino().proximas().isEmpty())
						.findFirst().orElseThrow();
				destinos[0] = primeiro.destino().zona();
				destinos[1] = segundo.destino().zona();
				MenuAcoesFlutuante.ItemSubmenu escolhido = segundo;
				if (trechos == 3) {
					moverMouse(panel, segundo.area().centroX(), segundo.area().centroY());
					escolhido = layoutAtual(panel).niveisMover().get(1).itens().get(0);
					destinos[2] = escolhido.destino().zona();
				}
				if (pelaZona) {
					escolherRotaPelaZona(panel, escolhido.destino().zona(), escolhido.destino().rota());
				} else {
					clicarEm(panel, escolhido.area().centroX(), escolhido.area().centroY());
				}
			});
			if (interromper) {
				List<double[]> amostras = new ArrayList<>();
				boolean animou = false;
				boolean posicaoConfirmada = false;
				boolean decisaoConfirmada = false;
				long prazo = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
				while (System.nanoTime() < prazo) {
					posicaoConfirmada = partida.posicaoNavio(jogador).zonaId().equals(destinos[0]);
					decisaoConfirmada = partida.decisaoPendente() != null;
					boolean[] animando = new boolean[1];
					double[] atual = new double[] { Double.NaN, Double.NaN };
					SwingUtilities.invokeAndWait(() -> {
						TabuleiroPanel panel = controller[0].tabuleiro();
						animando[0] = panel.animandoMovimento();
						if (animando[0]) {
							TabuleiroPanel.PosicaoNavioProprio durante = panel.posicaoNavioProprio();
							if (durante != null) {
								atual[0] = durante.x();
								atual[1] = durante.y();
							}
						}
					});
					if (animando[0]) {
						animou = true;
						if (Double.isFinite(atual[0]) && Double.isFinite(atual[1])) {
							amostras.add(atual);
						}
						Thread.sleep(5);
						continue;
					}
					if (animou && posicaoConfirmada && decisaoConfirmada) {
						break;
					}
					Thread.sleep(5);
				}
				assertTrue(posicaoConfirmada, "posição confirmada não foi observada");
				assertTrue(decisaoConfirmada, "decisão pendente não foi observada");
				assertTrue(animou, "o trecho confirmado deve ser animado");
				SwingUtilities.invokeAndWait(() -> {
					TabuleiroPanel.PosicaoNavioProprio fim = controller[0].tabuleiro().posicaoNavioProprio();
					posicoes[4] = fim.x();
					posicoes[5] = fim.y();
				});
				double percurso = Math.hypot(posicoes[4] - posicoes[0], posicoes[5] - posicoes[1]);
				assertTrue(percurso > 0, "percurso da animação deve ser positivo");
				boolean intermediaria = false;
				for (double[] amostra : amostras) {
					double percorrido = Math.hypot(amostra[0] - posicoes[0], amostra[1] - posicoes[1]);
					if (percorrido > 0 && percorrido < percurso) {
						intermediaria = true;
						break;
					}
				}
				assertTrue(intermediaria, "barco deve estar entre origem e destino durante a animação");
				assertEquals(destinos[0], partida.posicaoNavio(jogador).zonaId());
				assertEquals(2, partida.acoesRestantes());
				assertEquals(sequenciaResumo + 1, partida.ultimaSequencia(jogador));
			} else {
				assertTrue(aguardarCondicao(() -> partida.posicaoNavio(jogador).zonaId()
						.equals(destinos[trechos - 1]), 6000));
				if (trechos == 2) {
					assertEquals(1, partida.acoesRestantes());
				}
				assertEquals(sequenciaResumo + trechos, partida.ultimaSequencia(jogador));
			}
		} finally {
			if (controller[0] != null) {
				SwingUtilities.invokeAndWait(controller[0]::onDispose);
			}
			convidado.encerrar();
			host.encerrar();
		}
	}

	@Test
	void passarMouseEmPortoListaAsSeteAtividadesEClicarDisparaOuvinte() {
		Partida partida = partida();
		TabuleiroPanel panel = painelCom(partida);
		List<String> atividades = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
				atividades.add(atividade);
			}
		});
		abrirMenuPeloNavio(panel);

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.PORTO, panel.menuAcoes().submenuAtivo());
		List<MenuAcoesFlutuante.ItemSubmenu> acoes = layoutAtual(panel).submenus();
		assertEquals(List.of(AcaoPorto.ATIVIDADE_VENDER, AcaoPorto.ATIVIDADE_COMPRAR,
				AcaoPorto.ATIVIDADE_ESTALEIRO, AcaoPorto.ATIVIDADE_RECRUTAR, AcaoPorto.ATIVIDADE_RUMOR,
				AcaoPorto.ATIVIDADE_ENTERRAR_OURO),
				acoes.stream().map(MenuAcoesFlutuante.ItemSubmenu::atividade).toList());
		assertTrue(acoes.stream().allMatch(MenuAcoesFlutuante.ItemSubmenu::habilitado),
				"navio no porto em sua vez habilita as ações de porto");
		assertTrue(acoes.stream().noneMatch(item -> AcaoPorto.ATIVIDADE_MISSAO.equals(item.atividade())),
				"missão não é mais subitem do menu PORTO");
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu missao = itemSubmenu(panel, AcaoPorto.ATIVIDADE_MISSAO);
		assertFalse(missao.habilitado(), "sem missão no porto atual a reivindicação fica desabilitada");
		assertEquals("Nenhuma missão disponível neste porto", missao.detalhe());

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu rumor = itemSubmenu(panel, AcaoPorto.ATIVIDADE_RUMOR);
		clicarEm(panel, rumor.area().centroX(), rumor.area().centroY());

		assertEquals(List.of(AcaoPorto.ATIVIDADE_RUMOR), atividades);
		assertFalse(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void passarMouseNosItensDoMenuAtualizaOFocoDaAjuda() {
		Partida partida = partida();
		TabuleiroPanel panel = painelCom(partida);
		List<AjudaContextual.FocoMenu> focos = new ArrayList<>();
		panel.definirOuvinteFocoAjuda(focos::add);
		abrirMenuPeloNavio(panel);

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER);
		assertEquals(AjudaContextual.TopicoMenu.MOVER, ultimoFoco(focos).topico());

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.ATRACAR);
		assertEquals(AjudaContextual.TopicoMenu.DESATRACAR, ultimoFoco(focos).topico());

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		assertEquals(AjudaContextual.TopicoMenu.PORTO, ultimoFoco(focos).topico());

		MenuAcoesFlutuante.ItemSubmenu vender = itemSubmenu(panel, AcaoPorto.ATIVIDADE_VENDER);
		moverMouse(panel, vender.area().centroX(), vender.area().centroY());
		assertEquals(AjudaContextual.TopicoMenu.PORTO_VENDER, ultimoFoco(focos).topico());

		moverMouse(panel, 2, 2);
		assertTrue(ultimoFoco(focos).vazio(), "sair do menu volta a ajuda ao contexto normal");
		panel.liberarRecursos();
	}

	private static AjudaContextual.FocoMenu ultimoFoco(List<AjudaContextual.FocoMenu> focos) {
		assertFalse(focos.isEmpty(), "mudança de foco deve notificar a ajuda");
		return focos.get(focos.size() - 1);
	}

	@Test
	void venderFicaDesabilitadoSemMercadoriaNoPorao() {
		Partida partida = partida();
		TabuleiroPanel panel = painelSemCarga(partida);
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu vender = itemSubmenu(panel, AcaoPorto.ATIVIDADE_VENDER);
		assertFalse(vender.habilitado());
		assertEquals("Sem mercadorias no porão para vender", vender.detalhe());
		panel.liberarRecursos();
	}

	@Test
	void foraDaVezAcoesDoMenuFicamDesabilitadas() {
		Partida partida = partida();
		partida.aplicarComando("J1", partida.ultimaSequencia("J1") + 1,
				AdaptadorProtocoloJson.paraComando(JsonObject.builder().put("acao", Partida.ACAO_PASSAR).build()));
		TabuleiroPanel panel = painelCom(partida);
		List<String> atividades = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
				atividades.add(atividade);
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		List<MenuAcoesFlutuante.ItemSubmenu> acoes = layoutAtual(panel).submenus();
		assertTrue(acoes.stream().noneMatch(MenuAcoesFlutuante.ItemSubmenu::habilitado));

		MenuAcoesFlutuante.ItemSubmenu rumor = itemSubmenu(panel, AcaoPorto.ATIVIDADE_RUMOR);
		clicarEm(panel, rumor.area().centroX(), rumor.area().centroY());
		assertTrue(atividades.isEmpty(), "ação desabilitada não deve disparar o ouvinte");
		panel.liberarRecursos();
	}

	@Test
	void pinturaComMenuAbertoEmSubmenusFunciona() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z02", "");
		TabuleiroPanel panel = painelCom(partida);
		abrirMenuPeloNavio(panel);

		BufferedImage imagem = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
			pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER);
			panel.paint(g);
			pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
			panel.paint(g);
		} finally {
			g.dispose();
		}
		assertTrue(panel.menuAcoes().isAberto());
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.PORTO, panel.menuAcoes().submenuAtivo());
		panel.liberarRecursos();
	}

	@Test
	void layoutMantemMenuDentroDoPainelPertoDasBordas() {
		TabuleiroPanel panel = new TabuleiroPanel();
		MenuAcoesFlutuante menu = panel.menuAcoes();
		menu.abrir();
		MenuAcoesFlutuante.Contexto contexto = new MenuAcoesFlutuante.Contexto(true, true, null,
				List.of(new MenuAcoesFlutuante.OpcaoMover("Z01", "", "Nassau", "Mar")));
		for (int[] ancora : new int[][] { { 3, 3 }, { LARGURA - 3, 3 }, { 3, ALTURA - 3 }
				, { LARGURA - 3, ALTURA - 3 } }) {
			MenuAcoesFlutuante.Layout layout = menu.calcularLayout(LARGURA, ALTURA, ancora[0], ancora[1],
					contexto);
			MenuAcoesFlutuante.Retangulo caixa = layout.caixaPrincipal();
			assertTrue(caixa.x() >= 0 && caixa.y() >= 0 && caixa.x() + caixa.largura() <= LARGURA
					&& caixa.y() + caixa.altura() <= ALTURA, "menu principal deve caber no painel");
		}
		menu.fechar();
	}

	@Test
	void menuDoPortoListaDuasMissoesComoSubitensEPassaAMissaoEscolhida() {
		Partida partida = partidaComMissoesEmPortoRoyal("CARTA-MISSAO-17", "CARTA-MISSAO-22");
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1");
		List<String> missoes = new ArrayList<>();
		List<String> atividades = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
				atividades.add(atividade);
			}

			@Override
			public void aoPortoMissao(String missaoId) {
				missoes.add(missaoId);
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		List<MenuAcoesFlutuante.ItemSubmenu> submenus = layoutAtual(panel).submenus();
		MenuAcoesFlutuante.ItemSubmenu principal = itemSubmenu(panel, AcaoPorto.ATIVIDADE_MISSAO);
		assertFalse(principal.habilitado(), "com duas missões no porto, o item principal pede a escolha");
		assertEquals("Escolha a missão abaixo", principal.detalhe());
		List<MenuAcoesFlutuante.ItemSubmenu> opcoes = submenus.stream()
				.filter(item -> item.missaoId() != null).toList();
		assertEquals(List.of("CARTA-MISSAO-17", "CARTA-MISSAO-22"),
				opcoes.stream().map(MenuAcoesFlutuante.ItemSubmenu::missaoId).toList());
		assertTrue(opcoes.stream().allMatch(MenuAcoesFlutuante.ItemSubmenu::habilitado));
		for (MenuAcoesFlutuante.ItemSubmenu opcao : opcoes) {
			assertTrue(opcao.rotulo().contains("Influência"));
		}
		MenuAcoesFlutuante.ItemSubmenu escolhida = opcoes.get(1);
		clicarEm(panel, escolhida.area().centroX(), escolhida.area().centroY());
		assertEquals(List.of("CARTA-MISSAO-22"), missoes);
		assertTrue(atividades.isEmpty());
		assertFalse(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void menuDoPortoReivindicaDiretoQuandoHáUmaMissaoNoPorto() {
		Partida partida = partidaComMissoesEmPortoRoyal("CARTA-MISSAO-17", "CARTA-MISSAO-01");
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1");
		List<String> atividades = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
				atividades.add(atividade);
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu missao = itemSubmenu(panel, AcaoPorto.ATIVIDADE_MISSAO);
		assertTrue(missao.habilitado());
		assertEquals("", missao.detalhe());
		clicarEm(panel, missao.area().centroX(), missao.area().centroY());
		assertEquals(List.of(AcaoPorto.ATIVIDADE_MISSAO), atividades);
		panel.liberarRecursos();
	}

	@Test
	void missaoFicaDesabilitadaDepoisDeTentativaNoTurno() {
		Partida partida = partidaComMissoesEmPortoRoyal("CARTA-MISSAO-17", "CARTA-MISSAO-01");
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(),
				Set.of("MISSAO"));
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu missao = itemSubmenu(panel, AcaoPorto.ATIVIDADE_MISSAO);
		assertFalse(missao.habilitado());
		assertEquals("Já tentou reivindicar missão neste turno", missao.detalhe());
		panel.liberarRecursos();
	}

	@Test
	void cliqueEmReivindicarMissaoUnicaAbreRelatorioEEnviaMissaoDoPorto() {
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		Partida partida = partidaComMissoesEmPortoRoyal("CARTA-MISSAO-17", "CARTA-MISSAO-01");
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		acoes.atualizar(ModelosTeste.visao(payload));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		TabuleiroPanel tabuleiro = controller.tabuleiro();
		tabuleiro.setSize(LARGURA, ALTURA);

		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu missao = itemSubmenu(tabuleiro, AcaoPorto.ATIVIDADE_MISSAO);
		assertTrue(missao.habilitado());
		clicarEm(tabuleiro, missao.area().centroX(), missao.area().centroY());

		assertTrue(controller.telaRelatorio() instanceof TelaRelatorioMissao);
		EventoJogo comando = aguardarComando(enviados,
				c -> AcaoPorto.ATIVIDADE_MISSAO.equals(c.getString("atividade").orElse("")));
		assertEquals("CARTA-MISSAO-17", comando.getString("missao").orElse(""));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void cliqueEmReivindicarMissaoAbreRelatorioEEnviaComandoDeReivindicacao() {
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		Partida partida = partidaComMissoesEmPortoRoyal("CARTA-MISSAO-17", "CARTA-MISSAO-22");
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		acoes.atualizar(ModelosTeste.visao(payload));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		TabuleiroPanel tabuleiro = controller.tabuleiro();
		tabuleiro.setSize(LARGURA, ALTURA);

		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu escolhida = layoutAtual(tabuleiro).submenus().stream()
				.filter(item -> "CARTA-MISSAO-22".equals(item.missaoId())).findFirst().orElseThrow();
		clicarEm(tabuleiro, escolhida.area().centroX(), escolhida.area().centroY());

		assertTrue(controller.telaRelatorio() instanceof TelaRelatorioMissao);
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_PORTO.equals(c.getString("acao").orElse(""))
						&& AcaoPorto.ATIVIDADE_MISSAO.equals(c.getString("atividade").orElse("")));
		assertEquals("REIVINDICAR", comando.getString("operacao").orElse(""));
		assertEquals("CARTA-MISSAO-22", comando.getString("missao").orElse(""));

		controller.telaRelatorio().botaoConfirmar().doClick();
		assertNull(controller.telaRelatorio());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}


	@Test
	void recrutarFicaDesabilitadoComTripulacaoCheiaOuAtividadeUsada() {
		Partida partida = partidaComMissoesEmPortoRoyal("CARTA-MISSAO-17", "CARTA-MISSAO-01");
		JsonObject privadaCheia = JsonObject.builder()
				.put("recursos", JsonObject.builder()
						.put("navio", JsonObject.builder().put("tripulacao", BigDecimal.valueOf(2)).build())
						.put("tripulacaoAtual", BigDecimal.valueOf(2))
						.build())
				.build();
		TabuleiroPanel cheio = new TabuleiroPanel();
		cheio.setSize(LARGURA, ALTURA);
		cheio.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(), Set.of(),
				ModelosTeste.objeto(privadaCheia));
		abrirMenuPeloNavio(cheio);
		pairarSobrePrincipal(cheio, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu recrutarCheio = itemSubmenu(cheio, AcaoPorto.ATIVIDADE_RECRUTAR);
		assertFalse(recrutarCheio.habilitado());
		assertEquals("Tripulação já está completa", recrutarCheio.detalhe());
		cheio.liberarRecursos();

		JsonObject privadaVazia = JsonObject.builder()
				.put("recursos", JsonObject.builder()
						.put("navio", JsonObject.builder().put("tripulacao", BigDecimal.valueOf(2)).build())
						.put("tripulacaoAtual", BigDecimal.valueOf(0))
						.build())
				.build();
		TabuleiroPanel usado = new TabuleiroPanel();
		usado.setSize(LARGURA, ALTURA);
		usado.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(), Set.of("RECRUTAR"),
				ModelosTeste.objeto(privadaVazia));
		abrirMenuPeloNavio(usado);
		pairarSobrePrincipal(usado, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu recrutarUsado = itemSubmenu(usado, AcaoPorto.ATIVIDADE_RECRUTAR);
		assertFalse(recrutarUsado.habilitado());
		assertEquals("Já recrutou tripulação neste turno", recrutarUsado.detalhe());
		usado.liberarRecursos();

		TabuleiroPanel disponivel = new TabuleiroPanel();
		disponivel.setSize(LARGURA, ALTURA);
		disponivel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(), Set.of(),
				ModelosTeste.objeto(privadaVazia));
		abrirMenuPeloNavio(disponivel);
		pairarSobrePrincipal(disponivel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu recrutarDisponivel = itemSubmenu(disponivel,
				AcaoPorto.ATIVIDADE_RECRUTAR);
		assertTrue(recrutarDisponivel.habilitado());
		assertEquals("", recrutarDisponivel.detalhe());
		disponivel.liberarRecursos();
	}

	@Test
	void cliqueEmRecrutarAbreTelaENviaTesteDeLideranca() {
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		Partida partida = partidaComMissoesEmPortoRoyal("CARTA-MISSAO-17", "CARTA-MISSAO-01");
		partida.definirEstadoPrivado("J1", AdaptadorProtocoloJson.paraNucleo(JsonObject.builder()
				.put("tripulacaoAtual", BigDecimal.valueOf(0))
				.build()));
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		acoes.atualizar(ModelosTeste.visao(payload));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		TabuleiroPanel tabuleiro = controller.tabuleiro();
		tabuleiro.setSize(LARGURA, ALTURA);

		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu recrutar = itemSubmenu(tabuleiro, AcaoPorto.ATIVIDADE_RECRUTAR);
		assertTrue(recrutar.habilitado());
		clicarEm(tabuleiro, recrutar.area().centroX(), recrutar.area().centroY());

		assertTrue(controller.telaRecrutamento() instanceof TelaRecrutamentoTripulacao);
		assertFalse(contem(controller.getPanel(), TabuleiroPanel.class));
		assertTrue(enviados.isEmpty(), "abrir a tela não rola o teste sozinho");
		assertEquals("ROLAR TESTE DE LIDERANÇA",
				controller.telaRecrutamento().botaoConfirmarTela().getText());
		controller.telaRecrutamento().botaoConfirmarTela().doClick();
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_PORTO.equals(c.getString("acao").orElse(""))
						&& AcaoPorto.ATIVIDADE_RECRUTAR.equals(c.getString("atividade").orElse("")));
		assertEquals(AcaoPorto.RECRUTAMENTO_TESTAR, comando.getString("operacao").orElse(""));

		controller.telaRecrutamento().botaoFecharTela().doClick();
		aguardarComando(enviados,
				c -> AcaoPorto.RECRUTAMENTO_CANCELAR.equals(c.getString("operacao").orElse("")));
		assertNull(controller.telaRecrutamento());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	private static boolean contem(java.awt.Container raiz, Class<?> tipo) {
		for (java.awt.Component componente : raiz.getComponents()) {
			if (tipo.isInstance(componente)) {
				return true;
			}
			if (componente instanceof java.awt.Container container && contem(container, tipo)) {
				return true;
			}
		}
		return false;
	}

	private static EventoJogo aguardarComando(List<EventoJogo> enviados, Predicate<EventoJogo> condicao) {
		long prazo = System.nanoTime() + 2_000_000_000L;
		while (System.nanoTime() < prazo) {
			for (EventoJogo comando : enviados) {
				if (condicao.test(comando)) {
					return comando;
				}
			}
			try {
				Thread.sleep(5);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new AssertionError(e);
			}
		}
		throw new AssertionError("Comando não enviado; enviados=" + enviados);
	}

	@Test
	void painelDeAcoesExecutaOsComandosDoMenu() {
		Partida partida = partida();
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		acoes.atualizar(ModelosTeste.visao(AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"))));

		acoes.acionarMoverMenu("Z01", "");
		EventoJogo mover = aguardarComando(enviados,
				comando -> Partida.ACAO_MOVER.equals(comando.getString("acao").orElse("")));
		assertEquals("Z01", mover.getString("zona").orElse(""));
		assertTrue(mover.getString("porto").isEmpty());

		enviados.clear();
		acoes.acionarRastrearMenu();
		EventoJogo rastrearSemAlvo = aguardarComando(enviados,
				comando -> Partida.ACAO_RASTREAR.equals(comando.getString("acao").orElse("")));
		assertTrue(rastrearSemAlvo.getString("alvo").isEmpty());

		enviados.clear();
		acoes.acionarRastrearMenu("MERCADOR-Z01");
		EventoJogo rastrearComAlvo = aguardarComando(enviados,
				comando -> Partida.ACAO_RASTREAR.equals(comando.getString("acao").orElse("")));
		assertEquals("MERCADOR-Z01", rastrearComAlvo.getString("alvo").orElse(""));

		enviados.clear();
		acoes.acionarAtracarMenu("Z02", "P02");
		EventoJogo atracar = aguardarComando(enviados,
				comando -> Partida.ACAO_MOVER.equals(comando.getString("acao").orElse("")));
		assertEquals("Z02", atracar.getString("zona").orElse(""));
		assertEquals("P02", atracar.getString("porto").orElse(""));

		enviados.clear();
		acoes.acionarDesatracarMenu("Z02");
		EventoJogo desatracar = aguardarComando(enviados,
				comando -> Partida.ACAO_MOVER.equals(comando.getString("acao").orElse("")));
		assertEquals("Z02", desatracar.getString("zona").orElse(""));
		assertTrue(desatracar.getString("porto").isEmpty());

		enviados.clear();
		acoes.acionarPassarMenu();
		aguardarComando(enviados,
				comando -> Partida.ACAO_PASSAR.equals(comando.getString("acao").orElse("")));
	}

	@Test
	void submenuFicaEncostadoNoMenuEReabreSemFecharNoVao() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z02", "");
		TabuleiroPanel panel = painelCom(partida);
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER);
		MenuAcoesFlutuante.Layout layout = layoutAtual(panel);
		assertNotNull(layout.caixaSubmenu());
		assertEquals(layout.caixaPrincipal().x() + layout.caixaPrincipal().largura(),
				layout.caixaSubmenu().x(), 1e-9, "submenu deve ficar encostado à direita do menu");
		assertEquals(layout.caixaPrincipal().y(), layout.caixaSubmenu().y(), 1e-9,
				"submenu de Mover começa alinhado ao item Mover");

		double xVao = layout.caixaPrincipal().x() + layout.caixaPrincipal().largura() - 2;
		MenuAcoesFlutuante.ItemPrincipal mover = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.MOVER);
		moverMouse(panel, xVao, mover.area().centroY());
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.MOVER, panel.menuAcoes().submenuAtivo(),
				"atravessar a emenda encostada não pode fechar o submenu");
		panel.liberarRecursos();
	}

	@Test
	void cliqueEmEnterrarOuroAbreTelaDedicadaSemEnviarComando() {
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		Partida partida = partida();
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		acoes.atualizar(ModelosTeste.visao(payload));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		TabuleiroPanel tabuleiro = controller.tabuleiro();
		tabuleiro.setSize(LARGURA, ALTURA);

		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu enterro = itemSubmenu(tabuleiro, AcaoPorto.ATIVIDADE_ENTERRAR_OURO);
		clicarEm(tabuleiro, enterro.area().centroX(), enterro.area().centroY());

		assertTrue(controller.telaComercio() instanceof TelaEnterrarOuro);
		assertTrue(enviados.isEmpty(), "abrir a tela de enterrar não pode enviar comando de ação de porto");
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void enterrarOuroSoFicaHabilitadoOndeOJogadorPodeEnterrar() {
		Partida partida = partida();
		String origem = partida.preparacao().capitao("J1").portoOrigem();
		String outroPorto = "P02".equals(origem) ? "P03" : "P02";
		partida.registrarMovimento("J1", partida.preparacao().zonaDoPorto(outroPorto), outroPorto);
		TabuleiroPanel outro = painelComPrivadaReal(partida);
		abrirMenuPeloNavio(outro);
		pairarSobrePrincipal(outro, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu bloqueado = itemSubmenu(outro, AcaoPorto.ATIVIDADE_ENTERRAR_OURO);
		assertFalse(bloqueado.habilitado(), "fora do porto de origem e sem habilidade não pode enterrar");
		assertTrue(bloqueado.detalhe().contains("porto de origem"), bloqueado.detalhe());
		outro.liberarRecursos();

		partida.registrarMovimento("J1", partida.preparacao().zonaDoPorto(origem), origem);
		TabuleiroPanel permitido = painelComPrivadaReal(partida);
		abrirMenuPeloNavio(permitido);
		pairarSobrePrincipal(permitido, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu liberado = itemSubmenu(permitido, AcaoPorto.ATIVIDADE_ENTERRAR_OURO);
		assertTrue(liberado.habilitado(), "no porto de origem o enterro fica habilitado");
		assertEquals("", liberado.detalhe());
		permitido.liberarRecursos();
	}

	private static TabuleiroPanel painelComPrivadaReal(Partida partida) {
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(payload.getObject("visaoPublica").orElseThrow()), "J1",
				Map.of(), Set.of(), ModelosTeste.objeto(payload.getObject("visaoPrivada").orElseThrow()));
		return panel;
	}

	@Test
	void menuMissaoIndisponivelExibeMotivoNaAjudaEResolveDesabilitado() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel panel = painelComMissao(partida,
				missaoJson("M1", "Missão de teste", "ACAO_PORTO", "P02", "INFLUENCIA", true, null, null, null),
				Set.of());
		List<AjudaContextual.FocoMenu> focos = new ArrayList<>();
		panel.definirOuvinteFocoAjuda(focos::add);
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu resolver = itemResolverMissao(panel);
		assertNotNull(resolver);
		assertFalse(resolver.habilitado());
		assertEquals("Concluir em Havana", resolver.detalhe());
		moverMouse(panel, resolver.area().centroX(), resolver.area().centroY());
		AjudaContextual.FocoMenu foco = ultimoFoco(focos);
		assertEquals(AjudaContextual.TopicoMenu.RESOLVER_MISSAO, foco.topico());
		assertFalse(foco.habilitado());
		assertEquals("Concluir em Havana", foco.detalhe());
		AjudaContextual.Conteudo ajuda = AjudaContextual.paraFocoMenu(foco, null);
		assertTrue(ajuda.oQueFazer().contains("Situação agora: Concluir em Havana"));
		panel.liberarRecursos();
	}

	@Test
	void menuMissaoNaoApareceNoMarSemMissaoAtiva() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z14", "");
		TabuleiroPanel panel = painelCom(partida);
		abrirMenuPeloNavio(panel);
		assertTrue(layoutAtual(panel).itens().stream()
				.noneMatch(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.MISSAO),
				"no mar sem missão ativa o menu MISSÃO não aparece");
		panel.liberarRecursos();
	}

	@Test
	void cliqueEmComprarOuVenderAbreTelaDedicadaDeComercio() {
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		Partida partida = partida();
		partida.definirEstadoPrivado("J1", AdaptadorProtocoloJson.paraNucleo(JsonObject.builder()
				.put("carga", JsonArray.of(JsonObject.builder()
						.put("id", "CARGA-1").put("mercadoria", "RUM").build()))
				.build()));
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		acoes.atualizar(ModelosTeste.visao(payload));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		TabuleiroPanel tabuleiro = controller.tabuleiro();
		tabuleiro.setSize(LARGURA, ALTURA);

		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu comprar = itemSubmenu(tabuleiro, AcaoPorto.ATIVIDADE_COMPRAR);
		clicarEm(tabuleiro, comprar.area().centroX(), comprar.area().centroY());

		assertTrue(controller.telaComercio() instanceof TelaCompraMercadoria);
		assertNotNull(controller.telaComercio());
		controller.telaComercio().botaoVoltar().doClick();
		assertNull(controller.telaComercio());

		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu vender = itemSubmenu(tabuleiro, AcaoPorto.ATIVIDADE_VENDER);
		clicarEm(tabuleiro, vender.area().centroX(), vender.area().centroY());

		assertTrue(controller.telaComercio() instanceof TelaVendaMercadoria);
		controller.telaComercio().botaoVoltar().doClick();
		assertNull(controller.telaComercio());
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void cliqueEmEstaleiroAbreTelaDedicadaDoEstaleiro() {
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		Partida partida = partida();
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		acoes.atualizar(ModelosTeste.visao(payload));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		TabuleiroPanel tabuleiro = controller.tabuleiro();
		tabuleiro.setSize(LARGURA, ALTURA);

		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu estaleiro = itemSubmenu(tabuleiro, AcaoPorto.ATIVIDADE_ESTALEIRO);
		clicarEm(tabuleiro, estaleiro.area().centroX(), estaleiro.area().centroY());

		assertTrue(controller.telaComercio() instanceof TelaEstaleiro);
		assertTrue(enviados.isEmpty(), "abrir a tela do estaleiro não pode enviar comando");
		controller.telaComercio().botaoVoltar().doClick();
		assertNull(controller.telaComercio());
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void rastrearFicaDesabilitadoQuandoNavioAtracadoNoPorto() {
		Partida partida = partida();
		TabuleiroPanel panel = painelCom(partida);
		List<String> rastreios = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(ouvinteRastreio(rastreios));
		abrirMenuPeloNavio(panel);

		MenuAcoesFlutuante.ItemPrincipal rastrear = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		assertFalse(rastrear.habilitado(), "atracado no porto não pode rastrear");
		assertEquals("Indisponível enquanto atracado no porto", rastrear.subtitulo());
		assertEquals("Indisponível enquanto atracado no porto", rastrear.dica());
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		assertNull(panel.menuAcoes().submenuAtivo(), "Rastrear desabilitado no porto não expande submenu");
		clicarEm(panel, rastrear.area().centroX(), rastrear.area().centroY());
		assertTrue(rastreios.isEmpty(), "clique no Rastrear desabilitado não envia comando");
		panel.liberarRecursos();
	}

	@Test
	void submenuRastrearAgrupaAlvosDaZonaEFiltraJogadorNoPorto() {
		Partida partida = partida();
		String[] zonaPorto = zonaComMercadorEPorto(partida);
		String zona = zonaPorto[0];
		String porto = zonaPorto[1];
		partida.registrarMovimento("J1", zona, "");
		partida.registrarMovimento("J2", zona, porto);
		TabuleiroPanel panel = painelCom(partida);
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);

		MenuAcoesFlutuante.Layout layout = layoutAtual(panel);
		assertNotNull(layout.caixaSubmenu(), "pairar em Rastrear abre o submenu de alvos");
		assertTrue(layout.submenus().stream()
				.anyMatch(item -> item.cabecalho() && "Mercador".equals(item.rotulo())),
				"mercador da zona aparece no grupo Mercador");
		assertTrue(layout.submenus().stream().noneMatch(item -> item.cabecalho()
				&& "Outro Jogador".equals(item.rotulo())),
				"jogador atracado no porto não entra no submenu de Rastrear");
		MenuAcoesFlutuante.ItemSubmenu mercador = itemRastrear(panel, "MERCADOR-" + zona);
		assertTrue(mercador.habilitado());
		assertTrue(mercador.area().largura() > 0);

		partida.registrarMovimento("J2", zona, "");
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1");
		panel.menuAcoes().fechar();
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		List<MenuAcoesFlutuante.ItemSubmenu> submenus = layoutAtual(panel).submenus();
		int indiceJogador = -1;
		int indiceMercador = -1;
		for (int i = 0; i < submenus.size(); i++) {
			MenuAcoesFlutuante.ItemSubmenu item = submenus.get(i);
			if (item.cabecalho() && "Outro Jogador".equals(item.rotulo())) {
				indiceJogador = i;
			}
			if (item.cabecalho() && "Mercador".equals(item.rotulo())) {
				indiceMercador = i;
			}
		}
		assertTrue(indiceJogador >= 0, "jogador no mar da mesma zona aparece no grupo Outro Jogador");
		assertTrue(indiceMercador > indiceJogador, "grupos seguem a ordem Jogador, NPC, Mercador");
		MenuAcoesFlutuante.ItemSubmenu jogador = itemRastrear(panel, "J2");
		assertTrue(jogador.habilitado());
		assertEquals("Em mar", jogador.detalhe());
		panel.liberarRecursos();
	}

	@Test
	void submenuRastrearIncluiNpcDaMesmaZona() {
		Partida partida = partida();
		String[] zonaPorto = zonaComMercadorEPorto(partida);
		String zona = zonaPorto[0];
		partida.registrarMovimento("J1", zona, "");
		partida.registrarMovimento("J2", zona, zonaPorto[1]);
		JsonObject publica = comNpcNaZona(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1")), zona, "NPC-TESTE",
				"Capitao Teste");
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(publica), "J1");
		List<String> rastreios = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(ouvinteRastreio(rastreios));
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);

		assertTrue(layoutAtual(panel).submenus().stream()
				.anyMatch(item -> item.cabecalho() && "NPC".equals(item.rotulo())),
				"NPC da mesma zona aparece no grupo NPC");
		MenuAcoesFlutuante.ItemSubmenu npc = itemRastrear(panel, "NPC-TESTE");
		assertTrue(npc.habilitado());
		assertEquals("Capitao Teste", npc.rotulo());
		clicarEm(panel, npc.area().centroX(), npc.area().centroY());
		assertEquals(List.of("NPC-TESTE"), rastreios);
		assertFalse(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void cliqueEmAlvoDoSubmenuRastrearEnviaComandoComAlvo() {
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		Partida partida = partida();
		String[] zonaPorto = zonaComMercadorEPorto(partida);
		String zona = zonaPorto[0];
		partida.registrarMovimento("J1", zona, "");
		partida.registrarMovimento("J2", zona, zonaPorto[1]);
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		acoes.atualizar(ModelosTeste.visao(payload));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		TabuleiroPanel tabuleiro = controller.tabuleiro();
		tabuleiro.setSize(LARGURA, ALTURA);
		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		MenuAcoesFlutuante.ItemSubmenu mercador = itemRastrear(tabuleiro, "MERCADOR-" + zona);
		clicarEm(tabuleiro, mercador.area().centroX(), mercador.area().centroY());

		EventoJogo comando = aguardarComando(enviados,
				comandoEnviado -> Partida.ACAO_RASTREAR.equals(comandoEnviado.getString("acao").orElse("")));
		assertEquals("MERCADOR-" + zona, comando.getString("alvo").orElse(""));
		assertFalse(tabuleiro.menuAcoes().isAberto(), "clique no alvo fecha o menu");
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void alvoRastreadoNoTurnoFicaDesabilitadoComMotivo() {
		Partida partida = partida();
		String[] zonaPorto = zonaComMercadorEPorto(partida);
		String zona = zonaPorto[0];
		partida.registrarMovimento("J1", zona, "");
		partida.registrarMovimento("J2", zona, "");
		JsonObject publica = comAlvosRastreados(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1")),
				List.of("MERCADOR-" + zona, "MERCADOR:" + zona));
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(publica), "J1");
		List<String> rastreios = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(ouvinteRastreio(rastreios));
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);

		MenuAcoesFlutuante.ItemSubmenu mercador = itemRastrear(panel, "MERCADOR-" + zona);
		assertFalse(mercador.habilitado(), "alvo já rastreado no turno fica desabilitado");
		assertEquals("Já rastreado neste turno", mercador.detalhe());
		assertTrue(itemRastrear(panel, "J2").habilitado(), "outro alvo da zona continua disponível");
		clicarEm(panel, mercador.area().centroX(), mercador.area().centroY());
		assertTrue(rastreios.isEmpty(), "clique em alvo bloqueado não envia Rastrear");
		assertTrue(panel.menuAcoes().isAberto(), "clique em alvo bloqueado não fecha o menu");

		MenuAcoesFlutuante.ItemSubmenu jogador = itemRastrear(panel, "J2");
		clicarEm(panel, jogador.area().centroX(), jogador.area().centroY());
		assertEquals(List.of("J2"), rastreios);
		assertFalse(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void rastrearSemAlvosOuComTodosBloqueadosExplicaMotivo() {
		Partida partida = partida();
		String[] zonaPorto = zonaComMercadorEPorto(partida);
		String zona = zonaPorto[0];
		partida.registrarMovimento("J1", zona, "");
		partida.registrarMovimento("J2", zona, zonaPorto[1]);
		partida.tabuleiro().removerMercador(zona);
		TabuleiroPanel panel = painelCom(partida);
		abrirMenuPeloNavio(panel);

		MenuAcoesFlutuante.ItemPrincipal rastrear = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		assertFalse(rastrear.habilitado());
		assertEquals("Nenhum alvo disponível nesta zona", rastrear.subtitulo());
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		assertNull(panel.menuAcoes().submenuAtivo(), "Rastrear desabilitado não expande submenu");
		panel.liberarRecursos();

		Partida partidaBloqueada = partida();
		partidaBloqueada.registrarMovimento("J1", zona, "");
		partidaBloqueada.registrarMovimento("J2", zona, zonaPorto[1]);
		JsonObject publica = comAlvosRastreados(AdaptadorProtocoloJson.paraHost(partidaBloqueada.visaoPublicaPara("J1")),
				List.of("MERCADOR-" + zona));
		TabuleiroPanel panelBloqueado = new TabuleiroPanel();
		panelBloqueado.setSize(LARGURA, ALTURA);
		panelBloqueado.atualizarVisaoPublica(ModelosTeste.objeto(publica), "J1");
		abrirMenuPeloNavio(panelBloqueado);
		MenuAcoesFlutuante.ItemPrincipal rastrearBloqueado = itemPrincipal(panelBloqueado,
				MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		assertFalse(rastrearBloqueado.habilitado());
		assertEquals("Todos os alvos já foram rastreados neste turno", rastrearBloqueado.subtitulo());
		panelBloqueado.liberarRecursos();
	}

	@Test
	void submenuRastrearRecolheComAtrasoAoLevarMouseParaFora() {
		Partida partida = partida();
		String[] zonaPorto = zonaComMercadorEPorto(partida);
		partida.registrarMovimento("J1", zonaPorto[0], "");
		partida.registrarMovimento("J2", zonaPorto[0], zonaPorto[1]);
		TabuleiroPanel panel = painelCom(partida);
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.RASTREAR, panel.menuAcoes().submenuAtivo());

		moverMouse(panel, 2, 2);
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.RASTREAR, panel.menuAcoes().submenuAtivo(),
				"saída rápida do cursor mantém o submenu durante o atraso");
		assertTrue(aguardarCondicao(() -> panel.menuAcoes().submenuAtivo() == null, 1000),
				"submenu deve recolher depois do atraso");

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		moverMouse(panel, 2, 2);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		try {
			Thread.sleep(260);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		assertEquals(MenuAcoesFlutuante.AcaoPrincipal.RASTREAR, panel.menuAcoes().submenuAtivo(),
				"voltar ao menu cancela o recolhimento agendado");
		panel.liberarRecursos();
	}

	@Test
	void menuAbreAutomaticamenteQuandoOJogoPassaParaAVezDoJogador() {
		Partida partida = partida();
		passarTurno(partida, "J1");
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1");
		assertFalse(panel.menuAcoes().isAberto(), "fora da vez o menu não abre sozinho");

		passarTurno(partida, "J2");
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1");
		assertTrue(panel.menuAcoes().isAberto(),
				"quando o turno passa para o jogador o barco é selecionado e o menu aparece");
		panel.liberarRecursos();
	}

	@Test
	void menuFechadoNaoReabreComAtualizacoesDoMesmoTurno() {
		Partida partida = partida();
		TabuleiroPanel panel = painelCom(partida);
		assertTrue(panel.menuAcoes().isAberto());
		panel.menuAcoes().fechar();

		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1");
		assertFalse(panel.menuAcoes().isAberto(),
				"atualizações da mesma vez não reabrem o menu que o jogador fechou");
		panel.liberarRecursos();
	}

	private static JsonObject rumorJson(String id, String nome, String local, String acao, String pericia,
			boolean dadosProvisorios, String motivo) {
		JsonObject.Builder builder = JsonObject.builder()
				.put("id", id)
				.put("nome", nome)
				.put("local", local)
				.put("acao", acao)
				.put("pericia", pericia)
				.put("placeholder", !dadosProvisorios)
				.put("dadosProvisorios", dadosProvisorios)
				.put("manterVisivel", false);
		if (motivo != null && !motivo.isBlank()) {
			builder.put("motivoPlaceholder", motivo);
		}
		return builder.build();
	}

	private static TabuleiroPanel painelComRumor(Partida partida, JsonObject rumor, Set<String> atividades) {
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder().put("rumor", rumor).build())
				.build();
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(),
				atividades == null ? Set.of() : atividades, ModelosTeste.objeto(privada));
		return panel;
	}

	private static MenuAcoesFlutuante.ItemSubmenu itemResolverRumor(TabuleiroPanel panel) {
		return layoutAtual(panel).submenus().stream()
				.filter(item -> MenuAcoesFlutuante.ATIVIDADE_RESOLVER_RUMOR.equals(item.atividade()))
				.findFirst().orElse(null);
	}

	@Test
	void menuRumorApareceNoPrimeiroNivelEInvestigarFicaNoSeuSubmenu() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel panel = painelComRumor(partida,
				rumorJson("R1", "Rumor de teste", "P01", "PORTO", "INFLUENCIA", true, null), Set.of());
		abrirMenuPeloNavio(panel);
		MenuAcoesFlutuante.ItemPrincipal principal = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		assertTrue(principal.habilitado(), "rumor de porto no local correto habilita o menu RUMOR");
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		MenuAcoesFlutuante.ItemSubmenu resolver = itemResolverRumor(panel);
		assertNotNull(resolver, "resolver rumor aparece no submenu RUMOR");
		assertEquals("RESOLVER RUMOR", resolver.rotulo());
		assertTrue(resolver.habilitado());
		assertEquals("Rumor de teste", resolver.detalhe());
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		assertNull(itemResolverRumor(panel), "resolver rumor não fica mais no submenu PORTO");
		assertTrue(layoutAtual(panel).submenus().stream()
				.anyMatch(item -> AcaoPorto.ATIVIDADE_RUMOR.equals(item.atividade())
						&& item.habilitado()), "OBTER UM RUMOR continua no submenu PORTO");
		panel.liberarRecursos();
	}

	@Test
	void menuRumorApareceDesabilitadoComMotivoQuandoPrecondicaoNaoAtende() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel outroPorto = painelComRumor(partida,
				rumorJson("R1", "Rumor", "P02", "PORTO", "INFLUENCIA", true, null), Set.of());
		abrirMenuPeloNavio(outroPorto);
		MenuAcoesFlutuante.ItemPrincipal principalOutroPorto = itemPrincipal(outroPorto,
				MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		assertFalse(principalOutroPorto.habilitado(), "rumor de outro porto aparece desabilitado");
		assertTrue(principalOutroPorto.dica().contains("porto"), "dica informa o porto do rumor");
		pairarSobrePrincipal(outroPorto, MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		MenuAcoesFlutuante.ItemSubmenu resolverOutroPorto = itemResolverRumor(outroPorto);
		assertNotNull(resolverOutroPorto);
		assertFalse(resolverOutroPorto.habilitado());
		assertTrue(resolverOutroPorto.detalhe().contains("porto"));
		outroPorto.liberarRecursos();

		TabuleiroPanel acaoRastrear = painelComRumor(partida,
				rumorJson("R2", "Rumor", "Z01", "RASTREAR", "RASTREAR", true, null), Set.of());
		abrirMenuPeloNavio(acaoRastrear);
		MenuAcoesFlutuante.ItemPrincipal principalRastrear = itemPrincipal(acaoRastrear,
				MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		assertFalse(principalRastrear.habilitado(), "rumor de rastrear exige estar no mar");
		assertTrue(principalRastrear.dica().contains("mar"));
		pairarSobrePrincipal(acaoRastrear, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		assertNull(itemResolverRumor(acaoRastrear), "resolver rumor não fica mais no submenu RASTREAR");
		acaoRastrear.liberarRecursos();

		MenuAcoesFlutuante.Contexto contextoMar = new MenuAcoesFlutuante.Contexto(true, false, null,
				List.of(), "Z01", "", "", List.of(), List.of(), "", "",
				new MenuAcoesFlutuante.RumorMenu("R1", "Rumor", "P01", "PORTO", "INFLUENCIA",
						"Investigar exige atracar em Porto Teste 01", true));
		assertTrue(contextoMar.mostrarRumor(), "menu RUMOR aparece mesmo fora do local");
		assertFalse(contextoMar.podeResolverRumor(), "rumor de porto não é resolvível fora do porto");
		assertTrue(contextoMar.motivoResolverRumor().contains("atracar"));
	}

	@Test
	void resolverRumorFicaDesabilitadoComMotivoQuandoPlaceholderOuAtividadeUsada() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel usado = painelComRumor(partida,
				rumorJson("R1", "Rumor", "P01", "PORTO", "INFLUENCIA", true, null),
				Set.of(AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR));
		abrirMenuPeloNavio(usado);
		pairarSobrePrincipal(usado, MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		MenuAcoesFlutuante.ItemSubmenu itemUsado = itemResolverRumor(usado);
		assertNotNull(itemUsado);
		assertFalse(itemUsado.habilitado());
		assertEquals("Já investigou um rumor neste turno", itemUsado.detalhe());
		usado.liberarRecursos();

		TabuleiroPanel placeholder = painelComRumor(partida,
				rumorJson("R2", "Rumor", "P01", "PORTO", "INFLUENCIA", false, "efeito não transcrito"),
				Set.of());
		abrirMenuPeloNavio(placeholder);
		pairarSobrePrincipal(placeholder, MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		MenuAcoesFlutuante.ItemSubmenu itemPlaceholder = itemResolverRumor(placeholder);
		assertNotNull(itemPlaceholder);
		assertFalse(itemPlaceholder.habilitado());
		assertTrue(itemPlaceholder.detalhe().contains("placeholder"));
		placeholder.liberarRecursos();
	}

	@Test
	void cliqueEmResolverRumorNoMenuRumorDisparaOuvinte() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel panel = painelComRumor(partida,
				rumorJson("R1", "Rumor", "P01", "PORTO", "INFLUENCIA", true, null), Set.of());
		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
				eventos.add("porto:" + atividade);
			}

			@Override
			public void aoResolverRumor() {
				eventos.add("resolver");
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		MenuAcoesFlutuante.ItemSubmenu item = itemResolverRumor(panel);
		assertNotNull(item);
		clicarEm(panel, item.area().centroX(), item.area().centroY());
		assertEquals(List.of("resolver"), eventos);
		assertFalse(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void menuRumorDeMarFicaHabilitadoSomenteNaZonaIndicada() {
		Partida partida = partida();
		String[] zonaPorto = zonaComMercadorEPorto(partida);
		String zona = zonaPorto[0];
		partida.registrarMovimento("J1", zona, "");
		TabuleiroPanel panel = painelComRumor(partida,
				rumorJson("R1", "Rumor de mar", zona, "RASTREAR", "RASTREAR", true, null), Set.of());
		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
				eventos.add("rastrear");
			}

			@Override
			public void aoRastrear(String alvo) {
				eventos.add("rastrear:" + alvo);
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoResolverRumor() {
				eventos.add("resolver");
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		MenuAcoesFlutuante.ItemSubmenu resolver = itemResolverRumor(panel);
		assertNotNull(resolver, "rumor de rastrear na mesma zona aparece no submenu RUMOR");
		assertTrue(resolver.habilitado());
		clicarEm(panel, resolver.area().centroX(), resolver.area().centroY());
		assertEquals(List.of("resolver"), eventos);
		panel.liberarRecursos();

		Partida outraZonaPartida = partida();
		outraZonaPartida.registrarMovimento("J1", zona, "");
		TabuleiroPanel outraZona = painelComRumor(outraZonaPartida,
				rumorJson("R2", "Rumor de mar", "Z99", "RASTREAR", "RASTREAR", true, null), Set.of());
		abrirMenuPeloNavio(outraZona);
		pairarSobrePrincipal(outraZona, MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		MenuAcoesFlutuante.ItemSubmenu resolverOutraZona = itemResolverRumor(outraZona);
		assertNotNull(resolverOutraZona, "rumor de outra zona aparece desabilitado no menu RUMOR");
		assertFalse(resolverOutraZona.habilitado());
		assertTrue(resolverOutraZona.detalhe().contains("mar"));
		outraZona.liberarRecursos();

		TabuleiroPanel acaoPorto = painelComRumor(outraZonaPartida,
				rumorJson("R3", "Rumor", "P01", "PORTO", "INFLUENCIA", true, null), Set.of());
		abrirMenuPeloNavio(acaoPorto);
		MenuAcoesFlutuante.ItemPrincipal principalPorto = itemPrincipal(acaoPorto,
				MenuAcoesFlutuante.AcaoPrincipal.RUMOR);
		assertFalse(principalPorto.habilitado(), "rumor de porto fica desabilitado no mar");
		pairarSobrePrincipal(acaoPorto, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR);
		assertNull(itemResolverRumor(acaoPorto), "rumor de porto não entra no submenu RASTREAR");
		acaoPorto.liberarRecursos();
	}

	private static JsonObject missaoJson(String id, String nome, String conclusao, String localConclusao,
			String pericia, boolean dadosProvisorios, String motivo, Integer postos, Integer necessarios) {
		JsonObject.Builder builder = JsonObject.builder()
				.put("id", id)
				.put("nome", nome)
				.put("conclusao", conclusao)
				.put("localConclusao", localConclusao)
				.put("requisitoPericia", pericia)
				.put("placeholder", !dadosProvisorios)
				.put("dadosProvisorios", dadosProvisorios);
		if (motivo != null && !motivo.isBlank()) {
			builder.put("motivoPlaceholder", motivo);
		}
		if (postos != null) {
			builder.put("postosEstabelecidos", BigDecimal.valueOf(postos));
		}
		if (necessarios != null) {
			builder.put("postosNecessarios", BigDecimal.valueOf(necessarios));
		}
		return builder.build();
	}

	private static TabuleiroPanel painelComMissao(Partida partida, JsonObject missao,
			Set<String> atividades) {
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		JsonObject privada = JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder().put("missao", missao).build())
				.build();
		panel.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1", Map.of(),
				atividades == null ? Set.of() : atividades, ModelosTeste.objeto(privada));
		return panel;
	}

	private static MenuAcoesFlutuante.ItemSubmenu itemResolverMissao(TabuleiroPanel panel) {
		return layoutAtual(panel).submenus().stream()
				.filter(item -> MenuAcoesFlutuante.ATIVIDADE_RESOLVER_MISSAO.equals(item.atividade()))
				.findFirst().orElse(null);
	}

	@Test
	void submenuPortoIncluiResolverMissaoQuandoMissaoCasaLocalEConclusao() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel panel = painelComMissao(partida,
				missaoJson("M1", "Missão de teste", "ACAO_PORTO", "P01", "INFLUENCIA", true, null, null, null),
				Set.of());
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu resolver = itemResolverMissao(panel);
		assertNotNull(resolver, "missão ativa de porto aparece no submenu MISSÃO");
		assertTrue(resolver.habilitado());
		assertEquals("RESOLVER MISSÃO", resolver.rotulo());
		assertEquals("Missão de teste", resolver.detalhe());
		panel.liberarRecursos();
	}

	@Test
	void submenuPortoDesabilitaResolverMissaoComMotivoEmPortoErradoAtividadeUsadaPostosOuPlaceholder() {
		Partida emOutroPorto = partida();
		emOutroPorto.registrarMovimento("J1", "Z02", "P02");
		TabuleiroPanel erroLocal = painelComMissao(emOutroPorto,
				missaoJson("M1", "Missão", "ACAO_PORTO", "P01", "INFLUENCIA", true, null, null, null),
				Set.of());
		abrirMenuPeloNavio(erroLocal);
		pairarSobrePrincipal(erroLocal, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu local = itemResolverMissao(erroLocal);
		assertNotNull(local, "item aparece desabilitado fora do porto de conclusão");
		assertFalse(local.habilitado());
		assertEquals("Concluir em Nassau", local.detalhe());
		erroLocal.liberarRecursos();

		Partida usada = partida();
		usada.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel usado = painelComMissao(usada,
				missaoJson("M1", "Missão", "ACAO_PORTO", "P01", "INFLUENCIA", true, null, null, null),
				Set.of("MISSAO"));
		abrirMenuPeloNavio(usado);
		pairarSobrePrincipal(usado, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu atividade = itemResolverMissao(usado);
		assertNotNull(atividade);
		assertFalse(atividade.habilitado());
		assertEquals("Atividade de porto já usada", atividade.detalhe());
		usado.liberarRecursos();

		TabuleiroPanel placeholder = painelComMissao(emOutroPorto,
				missaoJson("M2", "Missão", "ACAO_PORTO", "P02", "INFLUENCIA", false,
						"efeito não transcrito", null, null),
				Set.of());
		abrirMenuPeloNavio(placeholder);
		pairarSobrePrincipal(placeholder, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu provisoria = itemResolverMissao(placeholder);
		assertNotNull(provisoria);
		assertFalse(provisoria.habilitado());
		assertTrue(provisoria.detalhe().contains("placeholder"));
		placeholder.liberarRecursos();

		Partida postos = partida();
		postos.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel comPostos = painelComMissao(postos,
				missaoJson("M3", "Postos comerciais holandeses", "PROGRESSO_EM_PORTOS", "P01",
						"INFLUENCIA", true, null, 2, 4),
				Set.of());
		abrirMenuPeloNavio(comPostos);
		pairarSobrePrincipal(comPostos, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu faltamPostos = itemResolverMissao(comPostos);
		assertNotNull(faltamPostos);
		assertTrue(faltamPostos.habilitado());
		assertEquals("ESTABELECER POSTO", faltamPostos.rotulo());
		comPostos.liberarRecursos();
	}

	@Test
	void progressoDePostosBloqueiaPortoHolandesEPortoJaRegistrado() {
		JsonObject missao = JsonObject.builder().put("id", "CARTA-MISSAO-16")
				.put("nome", "Postos comerciais holandeses").put("conclusao", "PROGRESSO_EM_PORTOS")
				.put("localConclusao", "P12").put("dadosProvisorios", true)
				.put("postosEstabelecidos", BigDecimal.ONE).put("postosNecessarios", BigDecimal.valueOf(4))
				.put("portosComPostos", JsonArray.ofStrings(List.of("P01"))).build();
		Partida holanda = partida();
		holanda.registrarMovimento("J1", "Z12", "P12");
		TabuleiroPanel painelHolanda = painelComMissao(holanda, missao, Set.of());
		abrirMenuPeloNavio(painelHolanda);
		pairarSobrePrincipal(painelHolanda, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		assertFalse(itemResolverMissao(painelHolanda).habilitado());
		assertTrue(itemResolverMissao(painelHolanda).detalhe().contains("não holandeses"));
		painelHolanda.liberarRecursos();

		Partida repetido = partida();
		repetido.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel painelRepetido = painelComMissao(repetido, missao, Set.of());
		abrirMenuPeloNavio(painelRepetido);
		pairarSobrePrincipal(painelRepetido, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		assertFalse(itemResolverMissao(painelRepetido).habilitado());
		assertTrue(itemResolverMissao(painelRepetido).detalhe().contains("Já existe"));
		painelRepetido.liberarRecursos();
	}

	@Test
	void submenuPortoOmiteResolverMissaoSemMissaoOuComConclusaoDeRastrear() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel semMissao = new TabuleiroPanel();
		semMissao.setSize(LARGURA, ALTURA);
		semMissao.atualizarVisaoPublica(ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1");
		abrirMenuPeloNavio(semMissao);
		pairarSobrePrincipal(semMissao, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		assertNull(itemResolverMissao(semMissao));
		semMissao.liberarRecursos();

		TabuleiroPanel rastrear = painelComMissao(partida,
				missaoJson("M4", "Missão de mar", "RASTREAR_NO_MAR", "", "INFLUENCIA", true, null, null,
						null),
				Set.of());
		abrirMenuPeloNavio(rastrear);
		pairarSobrePrincipal(rastrear, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu rastrearMissao = itemResolverMissao(rastrear);
		if (rastrearMissao != null) {
			assertFalse(rastrearMissao.habilitado(), "missão de rastrear fica desabilitada no porto");
		}
		rastrear.liberarRecursos();
	}

	@Test
	void cliqueEmResolverMissaoDisparaOuvinte() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z01", "P01");
		TabuleiroPanel panel = painelComMissao(partida,
				missaoJson("M1", "Missão de teste", "ACAO_PORTO", "P01", "INFLUENCIA", true, null, null, null),
				Set.of());
		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoResolverMissao() {
				eventos.add("resolver");
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu resolver = itemResolverMissao(panel);
		assertNotNull(resolver);
		clicarEm(panel, resolver.area().centroX(), resolver.area().centroY());
		assertEquals(List.of("resolver"), eventos);
		assertFalse(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void submenuRastrearIncluiResolverMissaoSoParaMissaoDeRastrearNaZonaCorreta() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z14", "");
		JsonObject missao = JsonObject.builder()
				.put("id", "M4")
				.put("nome", "Flora de fauna")
				.put("conclusao", "RASTREAR_NO_MAR")
				.put("conclusaoZona", "Z14")
				.put("requisitoPericia", "INFLUENCIA")
				.put("placeholder", true)
				.put("dadosProvisorios", true)
				.build();
		TabuleiroPanel panel = painelComMissao(partida, missao, Set.of());
		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoResolverMissao() {
				eventos.add("resolver");
			}
		});
		abrirMenuPeloNavio(panel);
		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu resolver = itemResolverMissao(panel);
		assertNotNull(resolver, "missão de rastrear na zona aparece no submenu MISSÃO");
		assertTrue(resolver.habilitado());
		assertEquals("RESOLVER MISSÃO — RASTREAR", resolver.rotulo());
		assertEquals("Flora de fauna", resolver.detalhe());
		clicarEm(panel, resolver.area().centroX(), resolver.area().centroY());
		assertEquals(List.of("resolver"), eventos);
		panel.liberarRecursos();

		Partida outraZona = partida();
		outraZona.registrarMovimento("J1", "Z01", "");
		TabuleiroPanel errada = painelComMissao(outraZona, missao, Set.of());
		abrirMenuPeloNavio(errada);
		pairarSobrePrincipal(errada, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu bloqueada = itemResolverMissao(errada);
		assertNotNull(bloqueada, "missão aparece desabilitada fora da zona de conclusão");
		assertFalse(bloqueada.habilitado());
		assertTrue(bloqueada.detalhe().contains("Rastrear exige estar no mar da zona Bridgetown"));
		errada.liberarRecursos();

		Partida portoPartida = partida();
		String zonaMercador = zonaComMercadorEPorto(portoPartida)[0];
		portoPartida.registrarMovimento("J1", zonaMercador, "");
		TabuleiroPanel acaoPorto = painelComMissao(portoPartida,
				missaoJson("M5", "Missão de porto", "ACAO_PORTO", "P01", "INFLUENCIA", true, null, null, null),
				Set.of());
		abrirMenuPeloNavio(acaoPorto);
		pairarSobrePrincipal(acaoPorto, MenuAcoesFlutuante.AcaoPrincipal.MISSAO);
		MenuAcoesFlutuante.ItemSubmenu missaoPortoNoMar = itemResolverMissao(acaoPorto);
		if (missaoPortoNoMar != null) {
			assertFalse(missaoPortoNoMar.habilitado(), "missão de porto fica desabilitada no mar");
		}
		acaoPorto.liberarRecursos();
	}

	@Test
	void cliqueEmObterRumorAbreTelaDedicadaEEnviaObter() {
		MermarEstadoJogo estado = new MermarEstadoJogo(CatalogoXml.carregar(), ConfiguracaoRede.carregar(),
				new BarramentoRede(Runnable::run));
		List<EventoJogo> enviados = new CopyOnWriteArrayList<>();
		AcoesPanel acoes = new AcoesPanel(enviados::add);
		estado.registrarAcoesPanel(acoes);
		Partida partida = partidaComMissoesEmPortoRoyal("CARTA-MISSAO-17", "CARTA-MISSAO-01");
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		acoes.atualizar(ModelosTeste.visao(payload));
		estado.rede().barramento().publicar(new Envelope(TipoMensagem.ESTADO_PARTIDA, "P1", "J1", 1, payload));

		MermarTelaController controller = new MermarTelaController(estado, TabuleiroClassicoTeste.dependencias());
		controller.onInit(new UiHostFake());
		TabuleiroPanel tabuleiro = controller.tabuleiro();
		tabuleiro.setSize(LARGURA, ALTURA);

		abrirMenuPeloNavio(tabuleiro);
		pairarSobrePrincipal(tabuleiro, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		MenuAcoesFlutuante.ItemSubmenu obter = itemSubmenu(tabuleiro, AcaoPorto.ATIVIDADE_RUMOR);
		assertNotNull(obter, "OBTER UM RUMOR permanece no submenu PORTO");
		assertTrue(obter.habilitado());
		clicarEm(tabuleiro, obter.area().centroX(), obter.area().centroY());

		assertTrue(controller.telaComercio() instanceof TelaObterRumor,
				"clicar em OBTER UM RUMOR deve abrir a tela dedicada de obter rumor");
		EventoJogo comando = aguardarComando(enviados,
				c -> Partida.ACAO_PORTO.equals(c.getString("acao").orElse(""))
						&& AcaoPorto.ATIVIDADE_RUMOR.equals(c.getString("atividade").orElse(""))
						&& "OBTER".equals(c.getString("operacao").orElse("")));
		assertEquals("OBTER", comando.getString("operacao").orElse(""));

		controller.onHide();
		assertNull(controller.telaComercio());
		assertTrue(contem(controller.getPanel(), TabuleiroPanel.class));
		controller.onDispose();
		estado.encerrar();
	}

	@Test
	void sessaoDePortoAbertaMantemPortoEPassarHabilitadosSemAcoes() {
		Partida partida = partida();
		PosicaoNavio inicial = partida.posicaoNavio("J1");
		assertTrue(inicial.emPorto());
		aplicar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER).put("zona", inicial.zonaId()).build());
		aplicar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", inicial.zonaId()).put("porto", inicial.portoId()).build());
		aplicar(partida, "J1", JsonObject.builder().put("acao", Partida.ACAO_PORTO).build());
		assertEquals(0, partida.acoesRestantes());
		assertNotNull(partida.acaoPortoAtual());

		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(payload.getObject("visaoPublica").orElseThrow()), "J1", Map.of(),
				Set.of(), ModelosTeste.objeto(payload.getObject("visaoPrivada").orElse(JsonObject.empty())));
		abrirMenuPeloNavio(panel);

		MenuAcoesFlutuante.ItemPrincipal passar = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.PASSAR);
		assertTrue(passar.habilitado(), "com a sessão de porto aberta o jogador ainda pode passar a vez");
		assertTrue(itemPrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO).habilitado());
		assertFalse(itemPrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER).habilitado());
		assertFalse(itemPrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.ATRACAR).habilitado());
		assertFalse(itemPrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.RASTREAR).habilitado());

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PORTO);
		assertTrue(itemSubmenu(panel, AcaoPorto.ATIVIDADE_RUMOR).habilitado(),
				"atividades de porto continuam gratuitas na sessão mesmo sem ações");

		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoPassar() {
				eventos.add("passar");
			}
		});
		abrirMenuPeloNavio(panel);
		clicarEm(panel, passar.area().centroX(), passar.area().centroY());
		assertEquals(List.of("passar"), eventos);
		panel.liberarRecursos();
	}

	@Test
	void atalhoDoPainelAbreMenuDeAcoesComOpcoesDesabilitadasForaDaVez() {
		Partida partida = partida();
		passarTurno(partida, "J1");
		TabuleiroPanel panel = painelCom(partida);
		assertFalse(panel.menuAcoes().isAberto());

		assertTrue(panel.abrirMenuAcoes(), "atalho da imagem do capitão abre o menu flutuante");
		assertTrue(panel.menuAcoes().isAberto());
		MenuAcoesFlutuante.Layout layout = layoutAtual(panel);
		assertFalse(layout.itens().isEmpty());
		assertTrue(layout.itens().stream().noneMatch(MenuAcoesFlutuante.ItemPrincipal::habilitado),
				"fora da vez do jogador todas as opções ficam desabilitadas");
		panel.liberarRecursos();
	}

	@Test
	void atalhoDoCardDeZonaAbreMenuDaZonaAtual() {
		Partida partida = partida();
		TabuleiroPanel panel = painelCom(partida);
		String zona = partida.posicaoNavio("J1").zonaId();

		assertTrue(panel.abrirMenuZona(zona));
		assertTrue(panel.menuZona().isAberto());
		assertEquals(zona, panel.menuZona().zonaId());
		assertFalse(panel.abrirMenuZona("Z99"), "zona desconhecida não abre o menu");
		assertFalse(panel.abrirMenuZona(" "), "zona em branco não abre o menu");
		panel.liberarRecursos();
	}

	@Test
	void decisaoPendenteExibeNomeDaZonaNoLugarDoCodigo() {
		Partida partida = partida();
		partida.registrarMovimento("J1", "Z02", "");
		partida.definirDecisaoPendente("NPC_ESPANHOL_1", "J1", "Escolher direção",
				List.of("Z09", "Z03", Partida.OPCAO_CANCELAR_MOVIMENTO));
		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(payload.getObject("visaoPublica").orElseThrow()),
				"J1", Map.of(), Set.of(),
				ModelosTeste.objeto(payload.getObject("visaoPrivada").orElse(JsonObject.empty())));
		abrirMenuPeloNavio(panel);

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.DECISAO);
		List<MenuAcoesFlutuante.ItemSubmenu> itens = layoutAtual(panel).submenus();
		assertEquals(List.of("Port Royal", "Old Providence", "CANCELAR MOVIMENTO"),
				itens.stream().map(MenuAcoesFlutuante.ItemSubmenu::rotulo).toList());
		assertEquals(List.of("Z09", "Z03", Partida.OPCAO_CANCELAR_MOVIMENTO),
				itens.stream().map(MenuAcoesFlutuante.ItemSubmenu::opcaoDecisao).toList());

		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoResolverDecisao(String decisaoId, String opcao) {
				eventos.add(decisaoId + ":" + opcao);
			}
		});
		clicarEm(panel, itens.get(0).area().centroX(), itens.get(0).area().centroY());
		assertEquals(List.of("NPC_ESPANHOL_1:Z09"), eventos);
		panel.liberarRecursos();
	}

	@Test
	void rastreioBemSucedidoContraJogadorAbreDecisaoResolvivelNoMenu() {
		Partida partida = partidaComDado(Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_2));
		partida.registrarMovimento("J1", "Z01", "");
		partida.registrarMovimento("J2", "Z01", "");
		partida.rodada();
		aplicar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "J2").build());
		assertTrue(partida.emCombate(), "rastreio bem-sucedido inicia o combate naval");
		Partida.DecisaoPendente decisao = partida.decisaoPendente();
		assertNotNull(decisao);
		assertEquals("J1", decisao.jogadorId());

		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(payload.getObject("visaoPublica").orElseThrow()), "J1", Map.of(),
				Set.of(), ModelosTeste.objeto(payload.getObject("visaoPrivada").orElse(JsonObject.empty())));

		assertTrue(panel.menuAcoes().isAberto(), "decisão pendente abre o menu flutuante");
		MenuAcoesFlutuante.ItemPrincipal itemDecisao = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.DECISAO);
		assertEquals("DECISÃO PENDENTE", itemDecisao.titulo());
		assertTrue(itemDecisao.habilitado());
		assertFalse(itemPrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.MOVER).habilitado());
		assertFalse(itemPrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.PASSAR).habilitado());

		pairarSobrePrincipal(panel, MenuAcoesFlutuante.AcaoPrincipal.DECISAO);
		MenuAcoesFlutuante.Layout layout = layoutAtual(panel);
		List<String> opcoes = layout.submenus().stream()
				.map(MenuAcoesFlutuante.ItemSubmenu::opcaoDecisao)
				.filter(opcao -> opcao != null && !opcao.isBlank())
				.toList();
		assertEquals(decisao.opcoes(), opcoes);
		MenuAcoesFlutuante.ItemSubmenu itemOpcao = layout.submenus().stream()
				.filter(sub -> "ATIRAR".equals(sub.opcaoDecisao())).findFirst().orElseThrow();

		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoResolverDecisao(String decisaoId, String opcao) {
				eventos.add(decisaoId + ":" + opcao);
			}
		});
		clicarEm(panel, itemOpcao.area().centroX(), itemOpcao.area().centroY());
		assertEquals(List.of(decisao.id() + ":ATIRAR"), eventos);
		assertFalse(panel.menuAcoes().isAberto());
		panel.liberarRecursos();
	}

	@Test
	void decisaoPendenteDeOutroJogadorNaoOfereceResolucaoNoMenu() {
		Partida partida = partidaComDado(Dado.comResultadosFixos(FaceDado.SUCESSO_1, FaceDado.SUCESSO_2));
		partida.registrarMovimento("J1", "Z01", "");
		partida.registrarMovimento("J2", "Z01", "");
		partida.rodada();
		aplicar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_RASTREAR).put("alvo", "J2").build());
		aplicar(partida, "J1", JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", partida.decisaoPendente().id())
				.put("opcao", "ATIRAR").build());
		assertEquals("J2", partida.decisaoPendente().jogadorId(),
				"após a declaração do agressor a decisão passa para o defensor");

		JsonObject payload = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(ModelosTeste.objeto(payload.getObject("visaoPublica").orElseThrow()), "J1", Map.of(),
				Set.of(), ModelosTeste.objeto(payload.getObject("visaoPrivada").orElse(JsonObject.empty())));

		MenuAcoesFlutuante.Layout layout = layoutAtual(panel);
		assertTrue(layout.itens().stream()
				.noneMatch(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECISAO),
				"menu não oferece decisão de outro jogador");
		assertTrue(layout.itens().stream().noneMatch(MenuAcoesFlutuante.ItemPrincipal::habilitado),
				"todas as ações ficam desabilitadas aguardando a decisão do outro jogador");
		panel.liberarRecursos();
	}
	private static JsonObject privadaComFlag(boolean flag) {
		return JsonObject.builder()
				.put("recursos", JsonObject.builder()
						.put("carga", JsonArray.of(JsonObject.builder()
								.put("id", "CARGA-1").put("mercadoria", "RUM").build()))
						.put("podeDeclararVitoria", flag)
						.build())
				.build();
	}

	private static TabuleiroPanel painelComFlag(Partida partida, boolean flag) {
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1",
				Map.of(), Set.of(), ModelosTeste.objeto(privadaComFlag(flag)));
		return panel;
	}

	private static JsonObject comCampoBooleano(JsonObject original, String chave, boolean valor) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String campo : original.keys()) {
			builder.put(campo, original.get(campo));
		}
		return builder.put(chave, valor).build();
	}

	private static JsonObject comCampoObjeto(JsonObject original, String chave, JsonObject valor) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String campo : original.keys()) {
			builder.put(campo, original.get(campo));
		}
		return builder.put(chave, valor).build();
	}

	@Test
	void declararVitoriaApareceNoMenuComFlagVerdadeiraEDisparaOuvinteUmaVez() {
		Partida partida = partida();
		TabuleiroPanel panel = painelComFlag(partida, true);
		assertTrue(panel.contextoMenuAtual().podeDeclararVitoria(),
				"flag recursos.podeDeclararVitoria da visão privada deve chegar ao contexto do menu");
		List<String> eventos = new ArrayList<>();
		panel.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
			}

			@Override
			public void aoRastrear() {
			}

			@Override
			public void aoPorto(String atividade) {
			}

			@Override
			public void aoDeclararVitoria() {
				eventos.add("declarar");
			}
		});
		abrirMenuPeloNavio(panel);
		BufferedImage imagem = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		MenuAcoesFlutuante.ItemPrincipal item = itemPrincipal(panel,
				MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA);
		assertEquals("DECLARAR VITÓRIA", item.titulo());
		assertTrue(item.subtitulo().contains("Declarar vitória (ação livre)"));
		assertTrue(item.habilitado(), "item só é listado quando elegível e fica habilitado");
		MenuAcoesFlutuante.Layout layout = layoutAtual(panel);
		assertEquals(1, layout.itens().stream()
				.filter(opcao -> opcao.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA)
				.count());
		assertTrue(item.area().y() + item.area().altura()
						<= layout.caixaPrincipal().y() + layout.caixaPrincipal().altura() + 0.01,
				"a altura do layout acomoda o item extra de vitória");

		clicarEm(panel, item.area().centroX(), item.area().centroY());
		assertEquals(List.of("declarar"), eventos, "clique dispara o ouvinte uma única vez");
		assertFalse(panel.menuAcoes().isAberto(), "clicar em Declarar vitória fecha o menu");
		panel.liberarRecursos();
	}

	@Test
	void flagFalsaAusenteOuAtualizadaControlaAExibicaoDoItemDeVitoria() {
		Partida partida = partida();
		TabuleiroPanel panel = painelComFlag(partida, false);
		assertFalse(panel.contextoMenuAtual().podeDeclararVitoria());
		abrirMenuPeloNavio(panel);
		assertTrue(layoutAtual(panel).itens().stream()
				.noneMatch(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA),
				"com a flag falsa (abaixo da meta, fora da vez, já declarou etc.) o menu não lista o item");

		// Simula o payload do domínio passando a flag para true no meio do turno.
		panel.atualizarVisaoPublica(
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1",
				Map.of(), Set.of(), ModelosTeste.objeto(privadaComFlag(true)));
		assertTrue(panel.contextoMenuAtual().podeDeclararVitoria());
		abrirMenuPeloNavio(panel);
		assertTrue(layoutAtual(panel).itens().stream()
				.anyMatch(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA),
				"atualização de payload com a flag true faz o item aparecer");

		// Simula o payload após declarar: a flag volta a false e o item some.
		panel.atualizarVisaoPublica(
				ModelosTeste.objeto(AdaptadorProtocoloJson.paraHost(partida.visaoPublicaPara("J1"))), "J1",
				Map.of(), Set.of(), ModelosTeste.objeto(privadaComFlag(false)));
		assertFalse(panel.contextoMenuAtual().podeDeclararVitoria());
		assertTrue(layoutAtual(panel).itens().stream()
				.noneMatch(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA),
				"depois de declarar (flag false) o item some na próxima atualização");
		panel.liberarRecursos();

		TabuleiroPanel legado = painelSemCarga(partida);
		assertFalse(legado.contextoMenuAtual().podeDeclararVitoria(),
				"payload antigo sem recursos.podeDeclararVitoria equivale a não elegível");
		assertTrue(layoutAtual(legado).itens().stream()
				.noneMatch(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA));
		legado.liberarRecursos();
	}

	@Test
	void contextoComFlagDeVitoriaMantemItemMesmoSemAcoesERespeitaFlagFalsa() {
		MenuAcoesFlutuante menu = new MenuAcoesFlutuante();
		MenuAcoesFlutuante.Contexto semAcoes = new MenuAcoesFlutuante.Contexto(
				true, false, "Sem ações restantes", List.of(), "", "", "", List.of(),
				List.of(), "", "", null, null, false, null, "", false, true, "", true);
		MenuAcoesFlutuante.Layout layout = menu.calcularLayout(LARGURA, ALTURA, 450, 300, semAcoes);
		MenuAcoesFlutuante.ItemPrincipal item = layout.itens().stream()
				.filter(opcao -> opcao.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA)
				.findFirst().orElseThrow();
		assertTrue(item.habilitado(), "declaração é ação livre: aparece habilitada mesmo com 0 ações");
		assertTrue(item.subtitulo().contains("Declarar vitória (ação livre)"));
		assertEquals(6, layout.itens().size());

		MenuAcoesFlutuante.DecisaoMenu decisao = new MenuAcoesFlutuante.DecisaoMenu(
				"D1", "Escolha uma opção", List.of("A"), List.of());
		List<MenuAcoesFlutuante.Contexto> bloqueados = List.of(
				new MenuAcoesFlutuante.Contexto(false, false, "Aguardando sua vez", List.of(),
						"Z01", "", "", List.of(), List.of(), "", "", null, null, true, null, "", false, true, "", false),
				new MenuAcoesFlutuante.Contexto(true, false, "Decisão pendente", List.of(),
						"Z01", "", "", List.of(), List.of(), "", "", null, null, true, decisao, "", false, true, "", false),
				new MenuAcoesFlutuante.Contexto(false, false, "Partida encerrada", List.of(),
						"Z01", "", "", List.of(), List.of(), "", "", null, null, false, null, "", false, true, "", false),
				new MenuAcoesFlutuante.Contexto(true, false, "Sem ações restantes", List.of(),
						"Z01", "", "", List.of(), List.of(), "", "", null, null, false, null, "", false, true, "", false));
		for (MenuAcoesFlutuante.Contexto ctx : bloqueados) {
			assertTrue(menu.calcularLayout(LARGURA, ALTURA, 450, 300, ctx).itens().stream()
					.noneMatch(opcao -> opcao.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA),
					"sem a flag do domínio o menu não inventa a opção: aviso=" + ctx.aviso());
		}
	}

	@Test
	void flagDeVitoriaELidaDoPayloadAutorizadoRealComCampoSinteticoInjetado() {
		Partida partida = partida();
		JsonObject documento = AdaptadorProtocoloJson.paraHost(partida.visaoPara("J1"));
		// O contrato do core ainda pode não expor a flag nesta frente; injetamos o
		// campo no payload autorizado real para validar a leitura do TabuleiroPanel.
		JsonObject privada = documento.getObject("visaoPrivada").orElseThrow();
		JsonObject recursos = privada.getObject("recursos").orElse(JsonObject.empty());
		JsonObject novaPrivada = comCampoObjeto(privada, "recursos",
				comCampoBooleano(recursos, "podeDeclararVitoria", true));
		JsonObject novoDocumento = comCampoObjeto(documento, "visaoPrivada", novaPrivada);
		var modelo = ModelosTeste.visao(novoDocumento);

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(modelo.publica(), "J1", modelo.nomesJogadores(),
				modelo.atividadesPortoUtilizadas(), modelo.privada());
		assertTrue(panel.contextoMenuAtual().podeDeclararVitoria());
		abrirMenuPeloNavio(panel);
		assertTrue(layoutAtual(panel).itens().stream()
				.anyMatch(item -> item.acao() == MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA));
		panel.liberarRecursos();
	}

}
