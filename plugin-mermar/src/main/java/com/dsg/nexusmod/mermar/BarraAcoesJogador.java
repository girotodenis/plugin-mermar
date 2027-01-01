package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;

/**
 * Barra horizontal de ações do jogador desenhada no rodapé do mapa.
 *
 * <p>Diferente do {@link MenuAcoesFlutuante} (aberto pelo clique no navio e com
 * submenus no hover), a barra fica fixa no rodapé e só abre submenus por
 * clique: PORTO, MISSÃO, RUMOR, RASTREAR e a decisão pendente exibem suas
 * opções em um painel acima da barra somente depois do clique na ação
 * correspondente. A ação MOVER entra em modo de seleção: as zonas adjacentes
 * alcançáveis ficam destacadas no mapa, clicar em uma delas conclui o
 * movimento e clicar em qualquer ação da barra cancela o modo sem executar
 * nada.
 */
final class BarraAcoesJogador {

	/** Altura total da barra em pixels (desenhada no rodapé do mapa). */
	static final int ALTURA_BARRA = 104;

	private static final double PADDING = 10;
	private static final double TOPO_BOTOES = 24;
	private static final double ESPACO_BOTAO = 6;
	private static final double LARGURA_SUBMENU = 286;
	private static final double ALTURA_ITEM_SUBMENU = 38;
	private static final double ESPACO_SUBMENU = 4;
	private static final double PADDING_SUBMENU = 9;
	private static final double MARGEM = 8;
	private static final double DISTANCIA_SUBMENU = 8;

	private static final Color COR_PAINEL = new Color(8, 20, 32, 235);
	private static final Color COR_BORDA = new Color(0xF2D08A);
	private static final Color COR_TEXTO = new Color(0xF4EAD2);
	private static final Color COR_TEXTO_SECUNDARIO = new Color(0xB9C9D6);
	private static final Color COR_DESABILITADO = new Color(0x7D8B98);
	private static final Color COR_DESTAQUE = new Color(242, 208, 138, 55);
	private static final Color COR_ITEM_FUNDO = new Color(255, 255, 255, 14);
	private static final Color COR_ICONE_FUNDO = new Color(0x0F3A4F);
	private static final Color COR_ICONE_FUNDO_HOVER = new Color(0x1D5A72);
	private static final Color COR_PASSAR = new Color(104, 82, 38, 235);

	record ItemBarra(MenuAcoesFlutuante.AcaoPrincipal acao, String titulo, String subtitulo,
			MenuAcoesFlutuante.Retangulo area, boolean habilitado, String dica) {
	}

	record ItemSubmenuBarra(MenuAcoesFlutuante.ItemSubmenu item, MenuAcoesFlutuante.Retangulo area) {
	}

	record LayoutBarra(MenuAcoesFlutuante.Retangulo caixa, List<ItemBarra> itens) {

		int indice(double x, double y) {
			for (int i = 0; i < itens.size(); i++) {
				if (itens.get(i).area().contem(x, y)) {
					return i;
				}
			}
			return -1;
		}
	}

	record LayoutSubmenu(MenuAcoesFlutuante.Retangulo caixa, List<ItemSubmenuBarra> itens) {

		int indice(double x, double y) {
			for (int i = 0; i < itens.size(); i++) {
				if (itens.get(i).area().contem(x, y)) {
					return i;
				}
			}
			return -1;
		}
	}

	private final MenuAcoesFlutuante menuAuxiliar = new MenuAcoesFlutuante();
	private MenuAcoesFlutuante.AcaoPrincipal submenuAtivo;
	private boolean modoMover;
	private List<MenuAcoesFlutuante.OpcaoMover> destinosMover = List.of();
	private int hoverPrincipal = -1;
	private int hoverSubmenu = -1;

	void definirCatalogo(Catalogo catalogo) {
		menuAuxiliar.definirCatalogo(catalogo);
	}

	boolean isModoMover() {
		return modoMover;
	}

	MenuAcoesFlutuante.AcaoPrincipal submenuAtivo() {
		return submenuAtivo;
	}

	boolean temSubmenu() {
		return submenuAtivo != null;
	}

	int hoverPrincipal() {
		return hoverPrincipal;
	}

	int hoverSubmenu() {
		return hoverSubmenu;
	}

	/** Zonas vizinhas destacadas enquanto o modo MOVER estiver ativo. */
	Set<String> zonasDestacadas() {
		if (!modoMover) {
			return Set.of();
		}
		Set<String> zonas = new LinkedHashSet<>();
		for (MenuAcoesFlutuante.OpcaoMover destino : destinosMover) {
			if (destino.zona() != null && !destino.zona().isBlank()) {
				zonas.add(destino.zona());
			}
		}
		return Set.copyOf(zonas);
	}

	void atualizarContexto(MenuAcoesFlutuante.Contexto contexto) {
		if (contexto == null) {
			limpar();
			return;
		}
		if (modoMover) {
			if (!contexto.podeConsumirAcao() || contexto.emPorto() || contexto.destinos().isEmpty()) {
				cancelarModoMover();
			} else {
				destinosMover = contexto.destinos();
			}
		}
		if (submenuAtivo != null) {
			ItemBarra acao = null;
			for (ItemBarra candidato : montarItens(contexto)) {
				if (candidato.acao() == submenuAtivo) {
					acao = candidato;
					break;
				}
			}
			if (acao == null || !acao.habilitado() || menuAuxiliar.itensSubmenu(submenuAtivo, contexto).isEmpty()) {
				submenuAtivo = null;
				hoverSubmenu = -1;
			}
		}
	}

	void limpar() {
		submenuAtivo = null;
		modoMover = false;
		destinosMover = List.of();
		hoverPrincipal = -1;
		hoverSubmenu = -1;
	}

	void cancelarModoMover() {
		modoMover = false;
		destinosMover = List.of();
	}

	void fecharSubmenu() {
		submenuAtivo = null;
		hoverSubmenu = -1;
	}

	void limparHover() {
		hoverPrincipal = -1;
		hoverSubmenu = -1;
	}

	LayoutBarra calcularLayoutPrincipal(int largura, MenuAcoesFlutuante.Contexto contexto) {
		MenuAcoesFlutuante.Contexto ctx = contexto == null ? MenuAcoesFlutuante.Contexto.vazio() : contexto;
		List<ItemBarra> itens = montarItens(ctx);
		double larguraUtil = Math.max(1, largura);
		double larguraBotao = Math.max(1, (larguraUtil - 2 * PADDING
				- Math.max(0, itens.size() - 1) * ESPACO_BOTAO) / Math.max(1, itens.size()));
		double alturaBotao = Math.max(1, ALTURA_BARRA - TOPO_BOTOES - PADDING);
		List<ItemBarra> posicionados = new ArrayList<>(itens.size());
		for (int i = 0; i < itens.size(); i++) {
			ItemBarra item = itens.get(i);
			double x = PADDING + i * (larguraBotao + ESPACO_BOTAO);
			MenuAcoesFlutuante.Retangulo area = new MenuAcoesFlutuante.Retangulo(x, TOPO_BOTOES, larguraBotao,
					alturaBotao);
			posicionados.add(new ItemBarra(item.acao(), item.titulo(), item.subtitulo(), area,
					item.habilitado(), item.dica()));
		}
		return new LayoutBarra(new MenuAcoesFlutuante.Retangulo(0, 0, larguraUtil, ALTURA_BARRA),
				List.copyOf(posicionados));
	}

	private List<ItemBarra> montarItens(MenuAcoesFlutuante.Contexto ctx) {
		List<ItemBarra> itens = new ArrayList<>();
		if (ctx.mostrarDecisao()) {
			String descricao = ctx.decisaoMenu().descricao().isBlank() ? "Escolha uma opção"
					: ctx.decisaoMenu().descricao();
			itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.DECISAO, "DECISÃO PENDENTE", descricao,
					null, ctx.podeResolverDecisao(), ctx.motivoDecisao()));
		}
		boolean podeMover = ctx.podeConsumirAcao() && !ctx.emPorto() && !ctx.destinos().isEmpty();
		itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.MOVER, "MOVER", "Zonas adjacentes", null,
				podeMover, podeMover ? "" : motivoMover(ctx)));
		String rotuloAncoragem = ctx.emPorto() ? "DESATRACAR" : "ATRACAR";
		String subtituloAncoragem;
		boolean ancoragemHabilitada;
		if (ctx.emPorto()) {
			subtituloAncoragem = "Voltar ao mar";
			ancoragemHabilitada = ctx.podeConsumirAcao() && ctx.podeDesatracar();
		} else if (ctx.temPortoNaZona()) {
			String nomePorto = ctx.nomePortoZona().isBlank() ? ctx.portoZona() : ctx.nomePortoZona();
			subtituloAncoragem = "Entrar em " + nomePorto;
			ancoragemHabilitada = ctx.podeConsumirAcao() && ctx.podeAtracar();
		} else {
			subtituloAncoragem = "Sem porto na zona";
			ancoragemHabilitada = false;
		}
		itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.ATRACAR, rotuloAncoragem, subtituloAncoragem,
				null, ancoragemHabilitada, ancoragemHabilitada ? "" : subtituloAncoragem));

		boolean portoHabilitado = ctx.podeAgir();
		itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.PORTO, "PORTO", "Ações do porto", null,
				portoHabilitado, portoHabilitado ? "" : motivoSemAcao(ctx)));

		String dicaRastrear = ctx.motivoRastrear();
		boolean rastrearHabilitado = ctx.podeConsumirAcao() && !ctx.emPorto()
				&& ctx.temAlvoRastrearHabilitado();
		itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.RASTREAR, "RASTREAR", "Buscar alvo", null,
				rastrearHabilitado, rastrearHabilitado ? "" : dicaRastrear));

		boolean missaoHabilitada = ctx.podeAcaoDeMissao();
		String dicaMissao = missaoHabilitada ? "" : (ctx.mostrarMissao() ? ctx.motivoMissaoPrincipal()
				: "Sem missão disponível");
		itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.MISSAO, "MISSÃO", "Oferecer ou resolver",
				null, missaoHabilitada, dicaMissao));

		boolean rumorHabilitado = ctx.podeResolverRumor();
		String dicaRumor = rumorHabilitado ? "" : (ctx.mostrarRumor() ? ctx.motivoRumorPrincipal()
				: "Nenhum rumor ativo");
		itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.RUMOR, "RUMOR", "Investigar rumor", null,
				rumorHabilitado, dicaRumor));

		if (ctx.podeDeclararVitoria()) {
			itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.DECLARAR_VITORIA, "DECLARAR VITÓRIA",
					"Ação livre", null, true, ""));
		}
		boolean passarHabilitado = ctx.podePassar();
		itens.add(new ItemBarra(MenuAcoesFlutuante.AcaoPrincipal.PASSAR, "PASSAR A VEZ", "Encerrar o turno",
				null, passarHabilitado, ctx.motivoPassarIndisponivel()));
		return itens;
	}

	private static String motivoMover(MenuAcoesFlutuante.Contexto ctx) {
		if (!ctx.podeAgir()) {
			return ctx.aviso().isBlank() ? "Sem ações disponíveis" : ctx.aviso();
		}
		if (ctx.emPorto()) {
			return "Atracado no porto";
		}
		if (!ctx.podeConsumirAcao()) {
			return "Sem ações disponíveis";
		}
		return "Sem zona adjacente alcançável";
	}

	private static String motivoSemAcao(MenuAcoesFlutuante.Contexto ctx) {
		if (!ctx.podeAgir()) {
			return ctx.aviso().isBlank() ? "Sem ações disponíveis" : ctx.aviso();
		}
		return ctx.emPorto() ? "" : "Atracar para ações do porto";
	}

	LayoutSubmenu calcularLayoutSubmenu(int larguraBarra, int larguraTotal, int altura,
			MenuAcoesFlutuante.Contexto contexto) {
		if (submenuAtivo == null) {
			return new LayoutSubmenu(null, List.of());
		}
		MenuAcoesFlutuante.Contexto ctx = contexto == null ? MenuAcoesFlutuante.Contexto.vazio() : contexto;
		List<MenuAcoesFlutuante.ItemSubmenu> itens = menuAuxiliar.itensSubmenu(submenuAtivo, ctx);
		double larguraBarraUtil = Math.max(1, larguraBarra);
		double larguraTotalUtil = Math.max(larguraBarraUtil, larguraTotal);
		double limiteDireito = Math.min(larguraTotalUtil, larguraBarraUtil);
		double larguraSub = Math.max(120, Math.min(LARGURA_SUBMENU,
				Math.max(120, larguraTotalUtil - 2 * MARGEM)));
		double alturaSub = PADDING_SUBMENU * 2 + itens.size() * ALTURA_ITEM_SUBMENU
				+ Math.max(0, itens.size() - 1) * ESPACO_SUBMENU;
		double centroAncora = larguraBarraUtil / 2.0;
		LayoutBarra layoutPrincipal = calcularLayoutPrincipal((int) Math.round(larguraBarraUtil), ctx);
		for (ItemBarra item : layoutPrincipal.itens()) {
			if (item.acao() == submenuAtivo) {
				centroAncora = item.area().centroX();
				break;
			}
		}
		double x = centroAncora - larguraSub / 2.0;
		double xMax = Math.max(MARGEM, limiteDireito - MARGEM - larguraSub);
		x = Math.max(MARGEM, Math.min(x, xMax));
		double y = altura - ALTURA_BARRA - DISTANCIA_SUBMENU - alturaSub;
		double yMax = Math.max(MARGEM, altura - alturaSub - MARGEM);
		y = Math.max(MARGEM, Math.min(y, yMax));
		MenuAcoesFlutuante.Retangulo caixa = new MenuAcoesFlutuante.Retangulo(x, y, larguraSub, alturaSub);
		List<ItemSubmenuBarra> posicionados = new ArrayList<>(itens.size());
		for (int i = 0; i < itens.size(); i++) {
			MenuAcoesFlutuante.ItemSubmenu item = itens.get(i);
			MenuAcoesFlutuante.Retangulo area = new MenuAcoesFlutuante.Retangulo(x + PADDING_SUBMENU,
					y + PADDING_SUBMENU + i * (ALTURA_ITEM_SUBMENU + ESPACO_SUBMENU),
					larguraSub - PADDING_SUBMENU * 2, ALTURA_ITEM_SUBMENU);
			posicionados.add(new ItemSubmenuBarra(item, area));
		}
		return new LayoutSubmenu(caixa, List.copyOf(posicionados));
	}

	/**
	 * Processa um clique na área local da barra (origem no canto superior
	 * esquerdo da barra). Retorna {@code true} quando o clique foi consumido.
	 * Durante o modo MOVER qualquer clique em ação da barra cancela o modo sem
	 * executar a ação clicada.
	 */
	boolean clicarBarra(int x, int y, int largura, MenuAcoesFlutuante.Contexto contexto,
			MenuAcoesFlutuante.Ouvinte ouvinte) {
		MenuAcoesFlutuante.Contexto ctx = contexto == null ? MenuAcoesFlutuante.Contexto.vazio() : contexto;
		LayoutBarra layout = calcularLayoutPrincipal(largura, ctx);
		int indice = layout.indice(x, y);
		if (indice < 0) {
			return false;
		}
		ItemBarra item = layout.itens().get(indice);
		if (modoMover) {
			cancelarModoMover();
			return true;
		}
		if (!item.habilitado()) {
			return true;
		}
		if (submenuAtivo == item.acao()) {
			fecharSubmenu();
			return true;
		}
		switch (item.acao()) {
		case MOVER -> {
			fecharSubmenu();
			modoMover = true;
			destinosMover = ctx.destinos();
		}
		case ATRACAR -> {
			fecharSubmenu();
			if (ouvinte != null) {
				if (ctx.emPorto()) {
					ouvinte.aoDesatracar(ctx.zona());
				} else {
					ouvinte.aoAtracar(ctx.zona(), ctx.portoZona());
				}
			}
		}
		case PASSAR -> {
			fecharSubmenu();
			if (ouvinte != null) {
				ouvinte.aoPassar();
			}
		}
		case DECLARAR_VITORIA -> {
			fecharSubmenu();
			if (ouvinte != null) {
				ouvinte.aoDeclararVitoria();
			}
		}
		case PORTO, MISSAO, RUMOR, RASTREAR, DECISAO -> {
			submenuAtivo = item.acao();
			hoverSubmenu = -1;
		}
		default -> {
			return true;
		}
		}
		return true;
	}

	/**
	 * Processa clique no submenu aberto (coordenadas da superfície completa).
	 * Retorna {@code true} se o clique foi consumido pelo submenu.
	 */
	boolean clicarSubmenu(int x, int y, int larguraBarra, int larguraTotal, int altura,
			MenuAcoesFlutuante.Contexto contexto, MenuAcoesFlutuante.Ouvinte ouvinte) {
		if (submenuAtivo == null) {
			return false;
		}
		MenuAcoesFlutuante.Contexto ctx = contexto == null ? MenuAcoesFlutuante.Contexto.vazio() : contexto;
		LayoutSubmenu layout = calcularLayoutSubmenu(larguraBarra, larguraTotal, altura, ctx);
		int indice = layout.indice(x, y);
		if (indice >= 0) {
			MenuAcoesFlutuante.ItemSubmenu item = layout.itens().get(indice).item();
			if (!item.cabecalho() && item.habilitado() && ouvinte != null) {
				acionarSubmenu(item, ctx, ouvinte);
			}
			fecharSubmenu();
			return true;
		}
		return layout.caixa() != null && layout.caixa().contem(x, y);
	}

	private static void acionarSubmenu(MenuAcoesFlutuante.ItemSubmenu item,
			MenuAcoesFlutuante.Contexto ctx, MenuAcoesFlutuante.Ouvinte ouvinte) {
		if (item.opcaoDecisao() != null && !item.opcaoDecisao().isBlank()) {
			ouvinte.aoResolverDecisao(ctx.decisaoMenu() == null ? "" : ctx.decisaoMenu().id(),
					item.opcaoDecisao());
		} else if (MenuAcoesFlutuante.ATIVIDADE_RESOLVER_RUMOR.equals(item.atividade())) {
			ouvinte.aoResolverRumor();
		} else if (MenuAcoesFlutuante.ATIVIDADE_RESOLVER_MISSAO.equals(item.atividade())) {
			ouvinte.aoResolverMissao();
		} else if (item.missaoId() != null && !item.missaoId().isBlank()) {
			ouvinte.aoPortoMissao(item.missaoId());
		} else if (item.destino() != null) {
			ouvinte.aoMover(item.destino());
		} else if (item.atividade() != null) {
			ouvinte.aoPorto(item.atividade());
		} else if (item.alvo() != null) {
			ouvinte.aoRastrear(item.alvo().alvo());
		}
	}

	/**
	 * Conclui o movimento quando a zona clicada no mapa é uma das adjacentes
	 * destacadas. Retorna {@code true} se o clique foi consumido.
	 */
	boolean clicarZona(String zonaId, MenuAcoesFlutuante.Contexto contexto, MenuAcoesFlutuante.Ouvinte ouvinte) {
		if (!modoMover) {
			return false;
		}
		if (zonaId == null || zonaId.isBlank()) {
			return false;
		}
		MenuAcoesFlutuante.OpcaoMover escolhido = null;
		for (MenuAcoesFlutuante.OpcaoMover destino : destinosMover) {
			if (zonaId.equals(destino.zona())) {
				escolhido = destino;
				break;
			}
		}
		if (escolhido == null) {
			return false;
		}
		cancelarModoMover();
		if (ouvinte != null) {
			ouvinte.aoMover(escolhido);
		}
		return true;
	}

	boolean moverMouseBarra(int x, int y, int largura, MenuAcoesFlutuante.Contexto contexto) {
		LayoutBarra layout = calcularLayoutPrincipal(largura, contexto);
		int indice = layout.indice(x, y);
		boolean mudou = indice != hoverPrincipal;
		hoverPrincipal = indice;
		return mudou;
	}

	boolean moverMouseSubmenu(int x, int y, int larguraBarra, int larguraTotal, int altura,
			MenuAcoesFlutuante.Contexto contexto) {
		if (submenuAtivo == null) {
			boolean mudou = hoverSubmenu != -1;
			hoverSubmenu = -1;
			return mudou;
		}
		LayoutSubmenu layout = calcularLayoutSubmenu(larguraBarra, larguraTotal, altura, contexto);
		int indice = layout.indice(x, y);
		boolean mudou = indice != hoverSubmenu;
		hoverSubmenu = indice;
		return mudou;
	}

	boolean sobreItemBarra(int x, int y, int largura, MenuAcoesFlutuante.Contexto contexto) {
		return calcularLayoutPrincipal(largura, contexto).indice(x, y) >= 0;
	}

	String dicaEm(int x, int y, int largura, MenuAcoesFlutuante.Contexto contexto) {
		LayoutBarra layout = calcularLayoutPrincipal(largura, contexto);
		int indice = layout.indice(x, y);
		if (indice < 0) {
			return null;
		}
		ItemBarra item = layout.itens().get(indice);
		return item.habilitado() || item.dica().isBlank() ? null : item.dica();
	}

	/** Desenha a barra no rodapé do componente, com origem no topo da barra. */
	void desenharBarra(Graphics2D g2, int largura, MenuAcoesFlutuante.Contexto contexto) {
		if (largura <= 0) {
			return;
		}
		MenuAcoesFlutuante.Contexto ctx = contexto == null ? MenuAcoesFlutuante.Contexto.vazio() : contexto;
		LayoutBarra layout = calcularLayoutPrincipal(largura, ctx);
		Graphics2D g = (Graphics2D) g2.create();
		try {
			MenuAcoesFlutuante.aplicarHints(g);
			MenuAcoesFlutuante.desenharFundoPainel(g, new MenuAcoesFlutuante.Retangulo(0, 1,
					Math.max(1, largura - 1), ALTURA_BARRA - 2));
			desenharTitulo(g, largura);
			for (int i = 0; i < layout.itens().size(); i++) {
				ItemBarra item = layout.itens().get(i);
				boolean destacado = i == hoverPrincipal || item.acao() == submenuAtivo
						|| (modoMover && item.acao() == MenuAcoesFlutuante.AcaoPrincipal.MOVER);
				desenharItem(g, item, destacado);
			}
		} finally {
			g.dispose();
		}
	}

	private void desenharTitulo(Graphics2D g, int largura) {
		String titulo = "AÇÕES DO JOGADOR";
		Font fonte = new Font(Font.SANS_SERIF, Font.BOLD, 9);
		g.setFont(fonte);
		FontMetrics fm = g.getFontMetrics();
		double larguraPlaca = Math.min(Math.max(90, fm.stringWidth(titulo) + 28), Math.max(1, largura - 20));
		double x = (largura - larguraPlaca) / 2.0;
		RoundRectangle2D.Double placa = new RoundRectangle2D.Double(x, 0, larguraPlaca, 17, 9, 9);
		g.setColor(COR_PAINEL);
		g.fill(placa);
		g.setColor(COR_BORDA);
		g.setStroke(new BasicStroke(1.2f));
		g.draw(placa);
		g.setColor(COR_BORDA);
		double textoX = x + (larguraPlaca - fm.stringWidth(titulo)) / 2.0;
		g.drawString(titulo, (float) textoX, 12f);
	}

	private void desenharItem(Graphics2D g, ItemBarra item, boolean destacado) {
		MenuAcoesFlutuante.Retangulo area = item.area();
		boolean passar = item.acao() == MenuAcoesFlutuante.AcaoPrincipal.PASSAR && item.habilitado();
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(area.x(), area.y(), area.largura(),
				area.altura(), 12, 12);
		if (passar) {
			g.setColor(COR_PASSAR);
			g.fill(forma);
			g.setColor(COR_BORDA);
			g.setStroke(new BasicStroke(1.4f));
			g.draw(forma);
		} else if (destacado) {
			g.setColor(COR_DESTAQUE);
			g.fill(forma);
			g.setColor(new Color(242, 208, 138, 175));
			g.setStroke(new BasicStroke(1.3f));
			g.draw(forma);
		} else {
			g.setColor(COR_ITEM_FUNDO);
			g.fill(forma);
		}
		if (modoMover && item.acao() == MenuAcoesFlutuante.AcaoPrincipal.MOVER) {
			g.setColor(COR_BORDA);
			g.setStroke(new BasicStroke(1.8f));
			g.draw(forma);
		}

		double cx = area.centroX();
		double raio = Math.max(11.0, Math.min(19.0, area.largura() * 0.27));
		double cy = area.y() + raio + 9;
		Color corIcone = item.habilitado() ? COR_BORDA : COR_DESABILITADO;
		g.setColor(destacado ? COR_ICONE_FUNDO_HOVER : COR_ICONE_FUNDO);
		g.fill(new Ellipse2D.Double(cx - raio, cy - raio, raio * 2, raio * 2));
		g.setColor(corIcone);
		g.setStroke(new BasicStroke(2f));
		g.draw(new Ellipse2D.Double(cx - raio, cy - raio, raio * 2, raio * 2));
		MenuAcoesFlutuante.desenharIconePrincipal(g, item.acao(), cx, cy, raio * 0.60, corIcone);

		int larguraTexto = (int) Math.max(10, area.largura() - 6);
		float tamanhoTitulo = item.titulo().length() > 14 ? 9f : 10.5f;
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.round(tamanhoTitulo)));
		g.setColor(item.habilitado() ? (passar ? Color.WHITE : COR_TEXTO) : COR_DESABILITADO);
		String titulo = MenuAcoesFlutuante.limitar(g, item.titulo(), larguraTexto);
		FontMetrics fmTitulo = g.getFontMetrics();
		g.drawString(titulo, (float) (cx - fmTitulo.stringWidth(titulo) / 2.0),
				(float) (area.y() + raio * 2 + 24));

		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 8));
		FontMetrics fmSub = g.getFontMetrics();
		g.setColor(item.habilitado() ? COR_TEXTO_SECUNDARIO : COR_DESABILITADO);
		String subtitulo = MenuAcoesFlutuante.limitar(g, item.subtitulo(), larguraTexto);
		g.drawString(subtitulo, (float) (cx - fmSub.stringWidth(subtitulo) / 2.0),
				(float) (area.y() + raio * 2 + 35));
	}

	/** Desenha o submenu aberto acima da barra (coordenadas da superfície completa). */
	void desenharSubmenu(Graphics2D g2, int larguraBarra, int larguraTotal, int altura,
			MenuAcoesFlutuante.Contexto contexto) {
		if (submenuAtivo == null) {
			return;
		}
		LayoutSubmenu layout = calcularLayoutSubmenu(larguraBarra, larguraTotal, altura, contexto);
		if (layout.caixa() == null) {
			return;
		}
		Graphics2D g = (Graphics2D) g2.create();
		try {
			MenuAcoesFlutuante.aplicarHints(g);
			MenuAcoesFlutuante.desenharFundoPainel(g, layout.caixa());
			for (int i = 0; i < layout.itens().size(); i++) {
				desenharItemSubmenu(g, layout.itens().get(i).item(), layout.itens().get(i).area(),
						i == hoverSubmenu, submenuAtivo);
			}
		} finally {
			g.dispose();
		}
	}

	private static void desenharItemSubmenu(Graphics2D g, MenuAcoesFlutuante.ItemSubmenu item,
			MenuAcoesFlutuante.Retangulo area, boolean sobMouse, MenuAcoesFlutuante.AcaoPrincipal submenu) {
		if (item.cabecalho()) {
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
			g.setColor(new Color(242, 208, 138, 190));
			g.drawString(item.rotulo().toUpperCase(), (float) (area.x() + 4),
					(float) (area.centroY() + 4));
			return;
		}
		if (sobMouse && item.habilitado()) {
			RoundRectangle2D.Double forma = new RoundRectangle2D.Double(area.x(), area.y(), area.largura(),
					area.altura(), 10, 10);
			g.setColor(COR_DESTAQUE);
			g.fill(forma);
			g.setColor(new Color(242, 208, 138, 180));
			g.setStroke(new BasicStroke(1.2f));
			g.draw(forma);
		} else {
			g.setColor(new Color(255, 255, 255, 10));
			g.fill(new RoundRectangle2D.Double(area.x(), area.y(), area.largura(), area.altura(), 10, 10));
		}
		Color corTexto = item.habilitado() ? (sobMouse ? Color.WHITE : COR_TEXTO) : COR_DESABILITADO;
		Color corIcone = item.habilitado() ? COR_BORDA : COR_DESABILITADO;
		boolean temDetalhe = item.detalhe() != null && !item.detalhe().isBlank();
		double textoY = temDetalhe ? area.centroY() - 2 : area.centroY() + 4;
		if (submenu == MenuAcoesFlutuante.AcaoPrincipal.RASTREAR || submenu == MenuAcoesFlutuante.AcaoPrincipal.MISSAO
				|| submenu == MenuAcoesFlutuante.AcaoPrincipal.RUMOR
				|| submenu == MenuAcoesFlutuante.AcaoPrincipal.PORTO) {
			int indiceIcone;
			if (item.alvo() != null) {
				MenuAcoesFlutuante.desenharIconeAlvo(g, item.alvo().tipo(), area.x() + 18, textoY, corIcone);
			} else {
				indiceIcone = MenuAcoesFlutuante.ATIVIDADE_RESOLVER_RUMOR.equals(item.atividade()) ? 7
						: (MenuAcoesFlutuante.ATIVIDADE_RESOLVER_MISSAO.equals(item.atividade())
								|| AcaoPorto.ATIVIDADE_MISSAO.equals(item.atividade())) ? 5
										: MenuAcoesFlutuante.localizarIconePorto(item.atividade());
				MenuAcoesFlutuante.desenharIconePorto(g, indiceIcone, area.x() + 19, textoY, 9, corIcone);
			}
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
			g.setColor(corTexto);
			g.drawString(MenuAcoesFlutuante.limitar(g, item.rotulo(), (int) (area.largura() - 42)),
					(float) (area.x() + 38), (float) textoY);
		} else {
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
			g.setColor(item.habilitado() ? COR_BORDA : COR_DESABILITADO);
			g.drawString("→", (float) (area.x() + 9), (float) textoY);
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
			g.setColor(corTexto);
			g.drawString(MenuAcoesFlutuante.limitar(g, item.rotulo(), (int) (area.largura() - 34)),
					(float) (area.x() + 30), (float) textoY);
		}
		if (temDetalhe) {
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
			g.setColor(item.habilitado() ? COR_TEXTO_SECUNDARIO : COR_DESABILITADO);
			g.drawString(MenuAcoesFlutuante.limitar(g, item.detalhe(), (int) (area.largura() - 42)),
					(float) (area.x() + 38), (float) (area.centroY() + 11));
		}
	}
}
