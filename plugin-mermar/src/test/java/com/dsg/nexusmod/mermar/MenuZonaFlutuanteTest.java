package com.dsg.nexusmod.mermar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

class MenuZonaFlutuanteTest {

	private static final int LARGURA = 900;
	private static final int ALTURA = 600;
	private static final int ZONA_X = 512;
	private static final int ZONA_Y = 512;
	private static final int CLIQUE_X = 450;
	private static final int CLIQUE_Y = 300;

	private static JsonObject zonaJson() {
		return JsonObject.builder()
				.put("id", "Z01")
				.put("nome", "Nassau")
				.put("x", BigDecimal.valueOf(ZONA_X))
				.put("y", BigDecimal.valueOf(ZONA_Y))
				.put("portoX", BigDecimal.valueOf(ZONA_X))
				.put("portoY", BigDecimal.valueOf(ZONA_Y))
				.put("transparencia", BigDecimal.valueOf(0.75))
				.put("possuiPorto", true)
				.put("placeholder", false)
				.putStrings("adjacentes", List.of())
				.build();
	}

	private static JsonObject portoJson() {
		return JsonObject.builder()
				.put("id", "P01")
				.put("nome", "Porto Teste")
				.put("zona", "Z01")
				.put("nacionalidade", "INGLATERRA")
				.put("placeholder", false)
				.put("demanda", JsonObject.builder()
						.put("revelada", true)
						.put("viradaParaBaixo", false)
						.put("id", "DEM-01")
						.put("tipo", "DEMANDA")
						.put("descricao", "Açúcar")
						.put("mercadoria", "acucar")
						.put("placeholder", false)
						.build())
				.put("modificacao", JsonObject.builder()
						.put("revelada", true)
						.put("viradaParaBaixo", false)
						.put("id", "CARTA-MOD-01")
						.put("tipo", "MODIFICACAO")
						.put("texto", "Modificação de teste")
						.put("modificacao", "CASCO_REFORCADO")
						.put("rotulo", "Casco reforçado")
						.put("efeito", "+1 no valor do navio")
						.put("placeholder", false)
						.build())
				.build();
	}

	private static JsonObject navioJson() {
		return JsonObject.builder()
				.put("jogador", "J2")
				.put("posicao", JsonObject.builder()
						.put("zona", "Z01")
						.put("porto", "P01")
						.put("local", "PORTO")
						.build())
				.put("capitao", JsonObject.builder()
						.put("id", "CAP-01")
						.put("nome", "Yu Quan")
						.put("nacionalidade", "INGLATERRA")
						.put("portoOrigem", "P01")
						.put("pericias", JsonObject.builder()
								.put("navegacao", BigDecimal.valueOf(3))
								.put("rastrear", BigDecimal.valueOf(2))
								.put("lideranca", BigDecimal.valueOf(1))
								.put("influencia", BigDecimal.valueOf(2))
								.build())
						.put("habilidadeEspecial", "Habilidade pública de teste")
						.put("placeholder", false)
						.build())
				.put("navio", JsonObject.builder()
						.put("id", "N-01")
						.put("tipo", "CARAVELA")
						.put("tipoRotulo", "Caravela")
						.put("rigidez", BigDecimal.valueOf(5))
						.put("carga", BigDecimal.valueOf(4))
						.put("tripulacao", BigDecimal.valueOf(3))
						.put("canhoes", BigDecimal.valueOf(2))
						.put("manobrabilidade", BigDecimal.valueOf(3))
						.put("placeholder", false)
						.build())
				.put("danos", JsonObject.builder()
						.put("danos", JsonObject.builder()
								.put("casco", BigDecimal.valueOf(1))
								.put("mastros", BigDecimal.ZERO)
								.put("carga", BigDecimal.valueOf(1))
								.put("tripulacao", BigDecimal.ONE)
								.put("canhoes", BigDecimal.ZERO)
								.build())
						.put("tripulacaoAtual", BigDecimal.valueOf(2))
						.put("canhoesAtuais", BigDecimal.valueOf(2))
						.put("cargaAtual", BigDecimal.valueOf(2))
						.put("cargaCapacidade", BigDecimal.valueOf(3))
						.put("cargas", JsonArray.of(JsonObject.builder()
								.put("id", "CARGA-01")
								.put("mercadoria", "acucar")
								.build()))
						.put("modificacoes", JsonArray.ofStrings(List.of("CASCO_REFORCADO")))
						.build())
				.put("gloriaPublica", BigDecimal.valueOf(4))
				.put("recompensas", JsonArray.empty())
				.build();
	}

	private static JsonObject npcJson() {
		return JsonObject.builder()
				.put("id", "N01")
				.put("capitao", "Philip van Almonde")
				.put("categoria", "NAVAL")
				.put("nacao", "HOLANDA")
				.put("embarcacao", "FRAGATA")
				.put("embarcacaoRotulo", "Fragata")
				.put("zona", "Z01")
				.put("navegacao", BigDecimal.valueOf(3))
				.put("rastrear", BigDecimal.valueOf(3))
				.put("lideranca", BigDecimal.valueOf(2))
				.put("placeholder", true)
				.put("danos", JsonObject.builder().build())
				.put("navio", JsonObject.builder()
						.put("tipo", "FRAGATA")
						.put("tipoRotulo", "Fragata")
						.put("rigidez", BigDecimal.valueOf(5))
						.put("carga", BigDecimal.valueOf(4))
						.put("tripulacao", BigDecimal.valueOf(4))
						.put("canhoes", BigDecimal.valueOf(3))
						.put("manobrabilidade", BigDecimal.valueOf(2))
						.build())
				.put("estado", JsonObject.builder()
						.put("tripulacaoAtual", BigDecimal.valueOf(4))
						.put("canhoesAtuais", BigDecimal.valueOf(3))
						.put("cargaAtual", BigDecimal.ZERO)
						.put("cargaCapacidade", BigDecimal.valueOf(4))
						.put("cargas", JsonArray.empty())
						.put("modificacoes", JsonArray.empty())
						.put("armasEspeciais", JsonArray.empty())
						.build())
				.build();
	}

	private static ObjetoApresentacao visaoPublica() {
		return ModelosTeste.objeto(visaoPublicaJson());
	}

	private static JsonObject visaoPublicaJson() {
		return JsonObject.builder()
				.put("estado", "EM_ANDAMENTO")
				.put("jogadores", JsonArray.ofStrings(List.of("J1", "J2")))
				.put("mapaPlaceholder", false)
				.put("avisoMapa", "")
				.put("zonas", JsonArray.of(zonaJson()))
				.put("portos", JsonArray.of(portoJson()))
				.put("navios", JsonArray.of(navioJson()))
				.put("npcs", JsonArray.of(npcJson()))
				.put("mercadoresPorZona", JsonArray.of(JsonObject.builder()
						.put("zona", "Z01")
						.put("presente", true)
						.put("viradaParaBaixo", true)
						.put("placeholder", true)
						.build()))
				.put("eventoAtual", JsonObject.builder()
						.put("id", "CARTA-EVENTO-01")
						.put("tipo", "EVENTO")
						.put("texto", "[placeholder] Guerra e paz — texto de teste.")
						.put("efeitoCodigo", "GUERRA_E_PAZ")
						.put("efeitoConfirmado", false)
						.put("manterEvento", false)
						.put("momento", "IMEDIATO")
						.put("placeholder", true)
						.build())
				.put("missoesReveladas", JsonArray.of(
						JsonObject.builder()
								.put("id", "CARTA-MISSAO-01")
								.put("tipo", "MISSAO")
								.put("texto", "[placeholder] Caçado — texto de teste.")
								.put("detalhes", JsonObject.builder()
										.put("nome", "Caçado")
										.put("local", "P01")
										.build())
								.build(),
						JsonObject.builder()
								.put("id", "CARTA-MISSAO-05")
								.put("tipo", "MISSAO")
								.put("texto", "[placeholder] Contrabando de armas — texto de teste.")
								.put("detalhes", JsonObject.builder()
										.put("nome", "Contrabando de armas")
										.put("local", "P02")
										.build())
								.build()))
				.build();
	}

	private static TabuleiroPanel painelComVisao() {
		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(visaoPublica(), "J1", Map.of("J2", "Ana"));
		return panel;
	}

	private static void clicarEm(TabuleiroPanel panel, double x, double y) {
		panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0,
				(int) Math.round(x), (int) Math.round(y), 1, false, MouseEvent.BUTTON1));
	}

	private static void moverEm(TabuleiroPanel panel, double x, double y) {
		panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_MOVED, System.currentTimeMillis(), 0,
				(int) Math.round(x), (int) Math.round(y), 0, false));
	}

	private static MenuZonaFlutuante.ItemMenu itemPorTitulo(MenuZonaFlutuante.Layout layout,
			String parteTitulo) {
		return layout.itens().stream()
				.filter(menu -> menu.item().titulo().contains(parteTitulo))
				.findFirst().orElseThrow(() -> new AssertionError("Item não encontrado: " + parteTitulo));
	}

	private static int indicePorTitulo(MenuZonaFlutuante.Layout layout, String parteTitulo) {
		for (int i = 0; i < layout.itens().size(); i++) {
			if (layout.itens().get(i).item().titulo().contains(parteTitulo)) {
				return i;
			}
		}
		throw new AssertionError("Item não encontrado: " + parteTitulo);
	}

	@Test
	void cliqueNaZonaListaTodosOsItensPublicosComTokenENome() {
		TabuleiroPanel panel = painelComVisao();

		clicarEm(panel, CLIQUE_X, CLIQUE_Y);

		MenuZonaFlutuante menu = panel.menuZona();
		assertTrue(menu.isAberto(), "clique na zona deve abrir o menu flutuante");
		assertEquals("Z01", menu.zonaId());
		assertEquals(List.of(ModeloItemZona.Tipo.ZONA, ModeloItemZona.Tipo.NAVIO, ModeloItemZona.Tipo.NPC, ModeloItemZona.Tipo.MERCADOR,
				ModeloItemZona.Tipo.DEMANDA, ModeloItemZona.Tipo.MODIFICACAO, ModeloItemZona.Tipo.MISSAO,
				ModeloItemZona.Tipo.EVENTO),
				menu.itens().stream().map(ModeloItemZona::tipo).toList());
		ModeloItemZona habilidadeZona = menu.itens().get(0);
		assertEquals(ModeloItemZona.Tipo.ZONA, habilidadeZona.tipo());
		assertEquals("Zona 1 - Nassau", habilidadeZona.titulo());
		assertEquals("Habilidade da zona", habilidadeZona.subtitulo());
		assertTrue(habilidadeZona.clicavel());

		DetalheItemZona.Detalhe detalheZona = DetalheItemZona.construir(habilidadeZona, CatalogoXml.carregar());
		assertEquals(DetalheItemZona.Imagem.ARTE, detalheZona.imagemTipo());
		assertNotNull(detalheZona.imagem());
		assertTrue(detalheZona.textoConteudo().contains("preço inicial"));

		ModeloItemZona navio = menu.itens().stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.NAVIO).findFirst().orElseThrow();
		assertEquals("Caravela", navio.titulo());
		assertTrue(navio.subtitulo().contains("Jogador Ana"), "nome do jogador deve vir da sala");
		assertTrue(navio.clicavel());

		ModeloItemZona mercador = menu.itens().stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.MERCADOR).findFirst().orElseThrow();
		assertTrue(mercador.oculto(), "ficha de mercador é virada para baixo/oculta");

		ModeloItemZona demanda = menu.itens().stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.DEMANDA).findFirst().orElseThrow();
		assertEquals("Token de demanda — Açúcar", demanda.titulo());
		assertFalse(demanda.clicavel(), "token de demanda não abre submenu");
		assertFalse(demanda.oculto());

		ModeloItemZona modificacao = menu.itens().stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.MODIFICACAO).findFirst().orElseThrow();
		assertEquals("Casco reforçado", modificacao.titulo());
		assertFalse(modificacao.oculto(), "modificação revelada não aparece virada para baixo");

		ModeloItemZona evento = menu.itens().stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.EVENTO).findFirst().orElseThrow();
		assertEquals("Guerra e paz", evento.titulo());
		assertTrue(evento.clicavel());

		panel.liberarRecursos();
	}

	@Test
	void habilidadeDaZonaUsaTituloDaZonaECardComImagemDoPorto() {
		Catalogo catalogo = CatalogoXml.carregar();
		JsonObject visao = JsonObject.builder()
				.put("tabuleiro", JsonObject.builder()
						.put("zonas", JsonArray.of(JsonObject.builder()
								.put("id", "Z16")
								.put("nome", "Trinidad")
								.put("nacionalidade", "ESPANHA")
								.put("efeitoLocal", "Todos os capitães nesta Zona de Mar são invisíveis para todos os Navios das Marinhas.")
								.put("efeitoConfirmado", true)
								.build()))
						.build())
				.build();

		ModeloItemZona habilidade = ItensZona.coletar(ModelosTeste.objeto(visao), "Z16", Map.of(), catalogo)
				.stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.ZONA)
				.findFirst()
				.orElseThrow();

		assertEquals("Zona 16 - Trinidad", habilidade.titulo());
		assertEquals("Habilidade da zona", habilidade.subtitulo());
		assertTrue(habilidade.clicavel());

		DetalheItemZona.Detalhe detalhe = DetalheItemZona.construir(habilidade, catalogo);
		assertEquals(DetalheItemZona.Imagem.ARTE, detalhe.imagemTipo());
		assertNotNull(detalhe.imagem(), "zona portuária deve usar a imagem do porto");
		assertTrue(detalhe.textoConteudo().contains("invisíveis"));
	}

	@Test
	void missaoVinculadaAoPortoDaZonaApareceNoMenuComNomeEDetalhes() {
		TabuleiroPanel panel = painelComVisao();
		clicarEm(panel, CLIQUE_X, CLIQUE_Y);
		MenuZonaFlutuante menu = panel.menuZona();
		List<ModeloItemZona> missoes = menu.itens().stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.MISSAO).toList();
		assertEquals(1, missoes.size(), "somente a missão vinculada a um porto da zona deve aparecer");
		ModeloItemZona missao = missoes.get(0);
		assertEquals("Caçado", missao.titulo());
		assertTrue(missao.subtitulo().contains("Carta de missão"));
		assertTrue(missao.subtitulo().contains("Porto Teste"));
		assertFalse(missao.oculto());
		assertTrue(missao.clicavel());

		DetalheItemZona.Detalhe detalhe = DetalheItemZona.construir(missao, CatalogoXml.carregar());
		assertTrue(detalhe.tipoRotulo().contains("missão"));
		String texto = detalhe.textoConteudo();
		assertTrue(texto.contains("Caçado"));
		assertTrue(texto.contains("CARTA-MISSAO-01"));
		assertFalse(texto.contains("CARTA-MISSAO-05"));

		panel.liberarRecursos();
	}

	@Test
	void passarMouseNoItemMostraSubmenuETrocaAoCairParaOProximo() {
		TabuleiroPanel panel = painelComVisao();
		clicarEm(panel, CLIQUE_X, CLIQUE_Y);
		MenuZonaFlutuante menu = panel.menuZona();
		MenuZonaFlutuante.Layout base = menu.calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y);
		assertNull(base.caixaSubmenu(), "sem hover não há submenu");
		assertEquals(-1, base.indiceSubmenu());

		MenuZonaFlutuante.ItemMenu navio = itemPorTitulo(base, "Caravela");
		moverEm(panel, navio.area().centroX(), navio.area().centroY());
		assertEquals(indicePorTitulo(base, "Caravela"), menu.itemSobMouse());
		MenuZonaFlutuante.Layout comSubmenuNavio = menu.calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y);
		assertNotNull(comSubmenuNavio.caixaSubmenu(), "pairar em item com detalhes abre o submenu");
		assertEquals(indicePorTitulo(base, "Caravela"), comSubmenuNavio.indiceSubmenu());
		DetalheItemZona.Detalhe detalheNavio = DetalheItemZona.construir(
				menu.itens().get(comSubmenuNavio.indiceSubmenu()), CatalogoXml.carregar());
		assertTrue(detalheNavio.textoConteudo().contains("Yu Quan"));

		double xSubmenu = comSubmenuNavio.caixaSubmenu().centroX();
		double ySubmenu = comSubmenuNavio.caixaSubmenu().centroY();
		moverEm(panel, xSubmenu, ySubmenu);
		assertEquals(indicePorTitulo(base, "Caravela"), menu.itemSobMouse(),
				"entrar no submenu mantém o item ativo");
		assertNotNull(menu.calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y).caixaSubmenu());

		MenuZonaFlutuante.ItemMenu npc = itemPorTitulo(base, "NPC Fragata");
		moverEm(panel, npc.area().centroX(), npc.area().centroY());
		MenuZonaFlutuante.Layout comSubmenuNpc = menu.calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y);
		assertEquals(indicePorTitulo(base, "NPC Fragata"), comSubmenuNpc.indiceSubmenu(),
				"descer para o próximo item troca o submenu");
		DetalheItemZona.Detalhe detalheNpc = DetalheItemZona.construir(
				menu.itens().get(comSubmenuNpc.indiceSubmenu()), CatalogoXml.carregar());
		assertTrue(detalheNpc.textoConteudo().contains("Philip van Almonde"));

		MenuZonaFlutuante.ItemMenu demanda = itemPorTitulo(base, "Token de demanda");
		moverEm(panel, demanda.area().centroX(), demanda.area().centroY());
		MenuZonaFlutuante.Layout semSubmenu = menu.calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y);
		assertNull(semSubmenu.caixaSubmenu(), "item sem detalhes fecha o submenu");
		assertEquals(-1, semSubmenu.indiceSubmenu());

		MenuZonaFlutuante.ItemMenu evento = itemPorTitulo(base, "Guerra e paz");
		moverEm(panel, evento.area().centroX(), evento.area().centroY());
		MenuZonaFlutuante.Layout comSubmenuEvento = menu.calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y);
		assertEquals(indicePorTitulo(base, "Guerra e paz"), comSubmenuEvento.indiceSubmenu());
		DetalheItemZona.Detalhe detalheEvento = DetalheItemZona.construir(
				menu.itens().get(comSubmenuEvento.indiceSubmenu()), CatalogoXml.carregar());
		assertTrue(detalheEvento.textoConteudo().contains("Guerra e paz"));

		panel.liberarRecursos();
	}

	@Test
	void clicarEmTokenDeDemandaNaoFechaOMenuNemAbreSubmenu() {
		TabuleiroPanel panel = painelComVisao();
		clicarEm(panel, CLIQUE_X, CLIQUE_Y);
		MenuZonaFlutuante menu = panel.menuZona();
		MenuZonaFlutuante.Layout layout = menu.calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y);
		MenuZonaFlutuante.ItemMenu demanda = itemPorTitulo(layout, "Token de demanda");
		clicarEm(panel, demanda.area().centroX(), demanda.area().centroY());
		assertTrue(menu.isAberto(), "menu permanece aberto após clique sem ação");
		assertNull(menu.calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y).caixaSubmenu());
		panel.liberarRecursos();
	}

	@Test
	void detalheDaFichaDeMercadorDistingueProvisoriaAplicavelDeBloqueada() {
		Catalogo catalogo = CatalogoXml.carregar();
		ModeloItemZona aplicavel = new ModeloItemZona(ModeloItemZona.Tipo.MERCADOR, "mercador:Z01",
				"Ficha de mercador", "Virada para baixo · oculta", "Z01", true, true, 2,
				ModelosTeste.objeto(JsonObject.builder().put("zona", "Z01").put("placeholder", true)
						.put("provisoriaAplicavel", true).build()));
		String textoAplicavel = DetalheItemZona.construir(aplicavel, catalogo).textoConteudo();
		assertTrue(textoAplicavel.contains("nacionalidade revelada pela zona no encontro"));
		assertFalse(textoAplicavel.contains("sem dados mínimos"));

		ModeloItemZona bloqueada = new ModeloItemZona(ModeloItemZona.Tipo.MERCADOR, "mercador:Z17",
				"Ficha de mercador", "Virada para baixo · oculta", "Z17", true, true, 2,
				ModelosTeste.objeto(JsonObject.builder().put("zona", "Z17").put("placeholder", true)
						.put("provisoriaAplicavel", false).build()));
		String textoBloqueado = DetalheItemZona.construir(bloqueada, catalogo).textoConteudo();
		assertTrue(textoBloqueado.contains("sem dados mínimos para o encontro"));
	}

	@Test
	void detalheDoNavioExibeCardDoCapitaoETodasInformacoesPublicas() {
		ModeloItemZona navio = ItensZona.coletar(visaoPublica(), "Z01", Map.of("J2", "Ana"),
				CatalogoXml.carregar()).stream().filter(item -> item.tipo() == ModeloItemZona.Tipo.NAVIO)
				.findFirst().orElseThrow();

		String texto = DetalheItemZona.construir(navio, CatalogoXml.carregar()).textoConteudo();
		assertTrue(texto.contains("Yu Quan"));
		assertTrue(texto.contains("Jogador: Ana"));
		assertTrue(texto.contains("Inglaterra"));
		assertTrue(texto.contains("Porto de origem: Nassau"));
		assertFalse(texto.contains("(P01)"));
		assertFalse(texto.contains("(Z01)"));
		assertTrue(texto.contains("Navegação 3 · Rastrear 2 · Liderança 1 · Influência 2"));
		assertTrue(texto.contains("Habilidade pública de teste"));
		assertTrue(texto.contains("Tipo: Caravela"));
		assertTrue(texto.contains("Progresso: Casco 4/5"));
		assertTrue(texto.contains("Carga 2/3"));
		assertTrue(texto.contains("Tripulação 2/3"));
		assertTrue(texto.contains("Canhões 2/2"));
		assertTrue(texto.contains("Carga: Tem carga"));
		assertFalse(texto.contains("Açúcar"));
		assertTrue(texto.contains("Melhorias: Casco reforçado"));
		assertTrue(texto.contains("Armas especiais: Nenhuma"),
				"armas são privadas: sem visão privada (ou para terceiros) não há armas no detalhe");
		assertTrue(texto.contains("Glória pública: 4"));
		assertTrue(texto.contains("Pirataria: Não pirata"));
	}

	@Test
	void detalheDaCartaDeEventoExibeTextoEAtributos() {
		ModeloItemZona evento = ItensZona.coletar(visaoPublica(), "Z01", Map.of(), CatalogoXml.carregar()).stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.EVENTO).findFirst().orElseThrow();
		String texto = DetalheItemZona.construir(evento, CatalogoXml.carregar()).textoConteudo();
		assertTrue(texto.contains("Guerra e paz"));
		assertTrue(texto.contains("Momento"));
		assertTrue(texto.contains("Imediato"));
		assertTrue(texto.contains("Efeito"));
		assertTrue(texto.contains("GUERRA_E_PAZ") || texto.contains("Guerra e paz"));
	}

	@Test
	void mercadorReveladoNaZonaMostraNacionalidadeNoDetalhe() {
		JsonObject visao = JsonObject.builder()
				.put("zonas", JsonArray.of(zonaJson()))
				.put("mercadoresPorZona", JsonArray.of(JsonObject.builder()
						.put("zona", "Z01")
						.put("presente", true)
						.put("viradaParaBaixo", false)
						.put("revelada", true)
						.put("id", "FICHA-MERCADOR-01")
						.put("nacionalidade", "FRANCA")
						.put("placeholder", true)
						.put("provisoriaAplicavel", true)
						.build()))
				.build();
		ModeloItemZona mercador = ItensZona.coletar(ModelosTeste.objeto(visao), "Z01", Map.of(), CatalogoXml.carregar()).stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.MERCADOR).findFirst().orElseThrow();
		assertFalse(mercador.oculto());
		assertEquals("Presente na zona · França", mercador.subtitulo());
		String texto = DetalheItemZona.construir(mercador, CatalogoXml.carregar()).textoConteudo();
		assertTrue(texto.contains("Revelada na zona"));
		assertTrue(texto.contains("Nacionalidade: França"));
	}

	@Test
	void cartasOcultasMostramApenasEstadoVirado() {
		JsonObject visao = JsonObject.builder()
				.put("zonas", JsonArray.of(zonaJson()))
				.put("portos", JsonArray.of(JsonObject.builder()
						.put("id", "P01")
						.put("nome", "Porto Teste")
						.put("zona", "Z01")
						.put("modificacao", JsonObject.builder()
								.put("revelada", false)
								.put("viradaParaBaixo", true)
								.build())
						.build()))
				.build();
		ModeloItemZona modificacao = ItensZona.coletar(ModelosTeste.objeto(visao), "Z01", Map.of(), CatalogoXml.carregar()).stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.MODIFICACAO).findFirst().orElseThrow();
		assertTrue(modificacao.oculto());
		assertNull(MenuZonaFlutuante.tokenModificacao(modificacao, CatalogoXml.carregar()));
		DetalheItemZona.Detalhe detalhe = DetalheItemZona.construir(modificacao, CatalogoXml.carregar());
		assertEquals(DetalheItemZona.Imagem.CARTA_VIRADA, detalhe.imagemTipo());
		String texto = detalhe.textoConteudo();
		assertTrue(texto.contains("conteúdo oculto"));
	}

	@Test
	void modificacaoReveladaUsaTokenDeCargaNoMenuEDetalhe() {
		Catalogo catalogo = CatalogoXml.carregar();
		List<ModeloItemZona> itens = ItensZona.coletar(visaoPublica(), "Z01", Map.of(), catalogo);
		ModeloItemZona modificacao = itens.stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.MODIFICACAO).findFirst().orElseThrow();
		assertEquals(TipoModificacao.CASCO_REFORCADO,
				ItensZona.tipoModificacao(modificacao.dados(), catalogo));

		BufferedImage esperado = ArtesMermar.tokenModificacao(TipoModificacao.CASCO_REFORCADO);
		assertNotNull(esperado, "carga.jpeg deve fornecer o token da modificação");
		assertSame(esperado, MenuZonaFlutuante.tokenModificacao(modificacao, catalogo));

		DetalheItemZona.Detalhe detalhe = DetalheItemZona.construir(modificacao, catalogo);
		assertEquals(DetalheItemZona.Imagem.TOKEN, detalhe.imagemTipo());
		assertSame(esperado, detalhe.imagem());
	}

	@Test
	void pinturaComMenuESubmenuAbertosFunciona() {
		TabuleiroPanel panel = painelComVisao();
		clicarEm(panel, CLIQUE_X, CLIQUE_Y);
		MenuZonaFlutuante.Layout layout = panel.menuZona().calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y);
		MenuZonaFlutuante.ItemMenu navio = itemPorTitulo(layout, "Caravela");
		moverEm(panel, navio.area().centroX(), navio.area().centroY());
		assertNotNull(panel.menuZona().calcularLayout(LARGURA, ALTURA, CLIQUE_X, CLIQUE_Y).caixaSubmenu());

		java.awt.image.BufferedImage imagem = new java.awt.image.BufferedImage(LARGURA, ALTURA,
				java.awt.image.BufferedImage.TYPE_INT_ARGB);
		java.awt.Graphics2D g = imagem.createGraphics();
		try {
			panel.paint(g);
		} finally {
			g.dispose();
		}
		assertNotNull(imagem);
		panel.liberarRecursos();
	}

	@Test
	void menuEDetalheDoNpcUsamSpriteDaArteNpc() {
		List<ModeloItemZona> itens = ItensZona.coletar(visaoPublica(), "Z01", Map.of(), CatalogoXml.carregar());
		ModeloItemZona npc = itens.stream().filter(item -> item.tipo() == ModeloItemZona.Tipo.NPC)
				.findFirst().orElseThrow();
		assertTrue(npc.clicavel());
		assertFalse(npc.oculto());

		java.awt.image.BufferedImage esperado = ArtesMermar.spriteNpc("NAVAL", "HOLANDA", "FRAGATA");
		assertNotNull(esperado);
		java.awt.image.BufferedImage spriteMenu = MenuZonaFlutuante.spriteEmbarcacao(npc);
		assertNotNull(spriteMenu);
		assertEquals(esperado.getWidth(), spriteMenu.getWidth());
		assertEquals(esperado.getHeight(), spriteMenu.getHeight());

		DetalheItemZona.Detalhe detalhe = DetalheItemZona.construir(npc, CatalogoXml.carregar());
		assertEquals(DetalheItemZona.Imagem.ARTE, detalhe.imagemTipo());
		assertNotNull(detalhe.imagem());
		assertEquals(esperado.getWidth(), detalhe.imagem().getWidth());
		assertEquals(esperado.getHeight(), detalhe.imagem().getHeight());
		String texto = detalhe.textoConteudo();
		assertTrue(texto.contains("Philip van Almonde"));
		assertTrue(texto.contains("Holanda"));
		assertTrue(texto.contains("Progresso: Casco 5/5"));
		assertTrue(texto.contains("Carga 0/4"));
		assertTrue(texto.contains("Carga: Sem carga"));
		assertTrue(texto.contains("Melhorias: Nenhuma"));
		assertTrue(texto.contains("Armas especiais: Nenhuma"));
		assertTrue(texto.contains("NPC em placeholder"));

		ModeloItemZona desconhecido = new ModeloItemZona(ModeloItemZona.Tipo.NPC, "npc:N99", "NPC Fragata",
				"Capitão X", "Z01", false, true, 0,
				ModelosTeste.objeto(JsonObject.builder().put("categoria", "NAVAL").put("nacao", "DESCONHECIDA")
						.put("embarcacao", "FRAGATA").put("embarcacaoRotulo", "Fragata")
						.put("zona", "Z01").put("placeholder", true).build()));
		assertNotNull(MenuZonaFlutuante.spriteEmbarcacao(desconhecido),
				"NPC sem sprite específico mantém o fallback de navio");
		DetalheItemZona.Detalhe detalheFallback = DetalheItemZona.construir(desconhecido, CatalogoXml.carregar());
		assertNotNull(detalheFallback.imagem());
	}

	@Test
	void menuDaZonaFechaAoClicarFora() {
		TabuleiroPanel panel = painelComVisao();
		clicarEm(panel, CLIQUE_X, CLIQUE_Y);
		assertTrue(panel.menuZona().isAberto());
		clicarEm(panel, 850, 560);
		assertFalse(panel.menuZona().isAberto());
		panel.liberarRecursos();
	}
	private static JsonObject navioComJogador(JsonObject original, String jogador) {
		JsonObject.Builder builder = JsonObject.builder();
		for (String chave : original.keys()) {
			builder.put(chave, original.get(chave));
		}
		return builder.put("jogador", jogador).build();
	}

	private static JsonObject visaoPublicaComNavioProprio() {
		JsonObject base = visaoPublicaJson();
		JsonObject.Builder builder = JsonObject.builder();
		for (String chave : base.keys()) {
			builder.put(chave, base.get(chave));
		}
		return builder.put("navios", JsonArray.of(
				navioComJogador(navioJson(), "J1"),
				navioJson())).build();
	}

	private static JsonObject visaoPrivadaComArmas(String... armas) {
		return JsonObject.builder()
				.put("jogador", "J1")
				.put("recursos", JsonObject.builder()
						.put("armasEspeciais", JsonArray.ofStrings(List.of(armas)))
						.build())
				.build();
	}

	private static ModeloItemZona navioDoJogador(List<ModeloItemZona> itens, String jogador) {
		return itens.stream()
				.filter(item -> item.tipo() == ModeloItemZona.Tipo.NAVIO
						&& jogador.equals(item.dados().getString("jogador").orElse("")))
				.findFirst().orElseThrow();
	}

	@Test
	void navioProprioUsaArmasDaVisaoPrivadaSemVazarParaTerceiros() {
		Catalogo catalogo = CatalogoXml.carregar();
		ObjetoApresentacao publica = ModelosTeste.objeto(visaoPublicaComNavioProprio());
		ObjetoApresentacao privada = ModelosTeste.objeto(visaoPrivadaComArmas("ARMA-GANCHOS"));
		Map<String, String> nomes = Map.of("J1", "Eu", "J2", "Ana");

		List<ModeloItemZona> comPrivada = ItensZona.coletar(publica, "Z01", nomes, catalogo, privada, "J1");
		ModeloItemZona proprio = navioDoJogador(comPrivada, "J1");
		String textoProprio = DetalheItemZona.construir(proprio, catalogo).textoConteudo();
		assertTrue(textoProprio.contains("Armas especiais: Ganchos"),
				"navio do próprio jogador lê recursos.armasEspeciais da visão privada");
		assertTrue(textoProprio.contains("Melhorias: Casco reforçado"),
				"modificações continuam vindo da visão pública");

		ModeloItemZona terceiro = navioDoJogador(comPrivada, "J2");
		String textoTerceiro = DetalheItemZona.construir(terceiro, catalogo).textoConteudo();
		assertTrue(textoTerceiro.contains("Armas especiais: Nenhuma"),
				"armas da visão privada não vazam para o navio de outro jogador");
		assertFalse(textoTerceiro.contains("Ganchos"));

		List<ModeloItemZona> semPrivada = ItensZona.coletar(publica, "Z01", nomes, catalogo);
		String textoProprioSemPrivada = DetalheItemZona.construir(
				navioDoJogador(semPrivada, "J1"), catalogo).textoConteudo();
		assertTrue(textoProprioSemPrivada.contains("Armas especiais: Nenhuma"),
				"chamada sem visão privada não expõe armas do próprio nem de terceiros");
		assertFalse(textoProprioSemPrivada.contains("Ganchos"));

		TabuleiroPanel panel = new TabuleiroPanel();
		panel.setSize(LARGURA, ALTURA);
		panel.atualizarVisaoPublica(publica, "J1", nomes, java.util.Set.of(), privada);
		assertTrue(panel.abrirMenuZona("Z01"));
		assertTrue(DetalheItemZona.construir(navioDoJogador(panel.menuZona().itens(), "J1"), catalogo)
				.textoConteudo().contains("Armas especiais: Ganchos"));
		assertTrue(DetalheItemZona.construir(navioDoJogador(panel.menuZona().itens(), "J2"), catalogo)
				.textoConteudo().contains("Armas especiais: Nenhuma"));

		// Atualização de payload com o menu de zona aberto também reflete a visão privada.
		panel.atualizarVisaoPublica(publica, "J1", nomes, java.util.Set.of(), ObjetoApresentacao.empty());
		assertTrue(DetalheItemZona.construir(navioDoJogador(panel.menuZona().itens(), "J1"), catalogo)
				.textoConteudo().contains("Armas especiais: Nenhuma"));
		panel.liberarRecursos();
	}

}
