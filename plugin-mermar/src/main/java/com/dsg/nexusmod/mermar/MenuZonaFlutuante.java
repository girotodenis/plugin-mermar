package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;

/**
 * Menu flutuante aberto ao clicar em uma zona do tabuleiro. Lista os itens
 * públicos presentes na zona com nome e token (inclusive virados/ocultos).
 * Ao pairar sobre um item com detalhes, um submenu encostado exibe o conteúdo
 * público do item; ao descer para o próximo item, o submenu é atualizado. Itens
 * sem detalhes públicos, como o token de demanda, não abrem submenu.
 */
final class MenuZonaFlutuante {

	record Retangulo(double x, double y, double largura, double altura) {

		boolean contem(double px, double py) {
			return px >= x && px <= x + largura && py >= y && py <= y + altura;
		}

		double centroX() {
			return x + largura / 2.0;
		}

		double centroY() {
			return y + altura / 2.0;
		}
	}

	record ItemMenu(ModeloItemZona item, Retangulo area) {
	}

	record Rota(MenuAcoesFlutuante.OpcaoMover destino, List<String> etapas) {
		Rota {
			etapas = List.copyOf(etapas);
		}
	}

	record ItemRota(Rota rota, Retangulo area) {
	}

	record Layout(Retangulo caixa, List<ItemMenu> itens, Retangulo caixaSubmenu, int indiceSubmenu,
			Retangulo acaoMover, List<ItemRota> rotas, int primeiraRota, Retangulo anterior, Retangulo proxima) {

		boolean dentroDePainel(double x, double y) {
			return caixa.contem(x, y) || (caixaSubmenu != null && caixaSubmenu.contem(x, y));
		}

		int indice(double x, double y) {
			for (int i = 0; i < itens.size(); i++) {
				if (itens.get(i).area().contem(x, y)) {
					return i;
				}
			}
			return -1;
		}
	}

	private static final double LARGURA_PAINEL = 302;
	private static final double LARGURA_SUBMENU = 390;
	private static final double ALTURA_ITEM = 52;
	private static final double ALTURA_ITEM_MINIMA = 32;
	private static final double ESPACO_ITEM = 5;
	private static final double PADDING = 9;
	private static final double PADDING_SUBMENU = 12;
	private static final double MARGEM_TELA = 8;
	private static final double DISTANCIA_ANCORA = 64;
	private static final double ALTURA_ROTA = 70;
	private static final double ALTURA_CONTROLE = 22;
	private static final int HOVER_MOVER = -2;

	private static final Color COR_PAINEL = new Color(8, 20, 32, 238);
	private static final Color COR_BORDA = new Color(0xF2D08A);
	private static final Color COR_TEXTO = new Color(0xF4EAD2);
	private static final Color COR_TEXTO_SECUNDARIO = new Color(0xB9C9D6);
	private static final Color COR_DESTAQUE = new Color(242, 208, 138, 55);
	private static final Color COR_ITEM_FUNDO = new Color(255, 255, 255, 14);
	private static final Color COR_ICONE_FUNDO = new Color(0x0F3A4F);
	private static final Color COR_ICONE_FUNDO_HOVER = new Color(0x1D5A72);

	private boolean aberto;
	private String zonaId = "";
	private String zonaNome = "";
	private List<ModeloItemZona> itens = List.of();
	private int itemSobMouse = -1;
	private List<Rota> rotas = List.of();
	private int primeiraRota;
	private int rotaSobMouse = -1;
	private Catalogo catalogo;

	void definirCatalogo(Catalogo catalogo) {
		this.catalogo = catalogo;
	}

	boolean isAberto() {
		return aberto;
	}

	String zonaId() {
		return zonaId;
	}

	String zonaNome() {
		return zonaNome;
	}

	List<ModeloItemZona> itens() {
		return itens;
	}

	int itemSobMouse() {
		return itemSobMouse;
	}

	void abrir(String zonaId, String zonaNome, List<ModeloItemZona> itens) {
		this.zonaId = zonaId == null ? "" : zonaId;
		this.zonaNome = zonaNome == null ? "" : zonaNome;
		this.itens = itens == null ? List.of() : List.copyOf(itens);
		this.itemSobMouse = -1;
		this.rotas = List.of();
		this.primeiraRota = 0;
		this.rotaSobMouse = -1;
		this.aberto = true;
	}

	void atualizarRotas(List<Rota> novasRotas) {
		List<Rota> atualizadas = List.copyOf(novasRotas);
		if (!rotas.equals(atualizadas)) {
			rotas = atualizadas;
			primeiraRota = 0;
			rotaSobMouse = -1;
			if (itemSobMouse == HOVER_MOVER) {
				itemSobMouse = -1;
			}
		}
	}

	void atualizarItens(List<ModeloItemZona> novosItens) {
		this.itens = novosItens == null ? List.of() : List.copyOf(novosItens);
		if (itemSobMouse >= itens.size()) {
			itemSobMouse = -1;
		}
	}

	void fechar() {
		aberto = false;
		itemSobMouse = -1;
		itens = List.of();
		rotas = List.of();
		primeiraRota = 0;
		rotaSobMouse = -1;
	}

	void limparHover() {
		itemSobMouse = -1;
		rotaSobMouse = -1;
	}

	boolean clicar(int x, int y, int largura, int altura, int anchorX, int anchorY,
			Consumer<MenuAcoesFlutuante.OpcaoMover> aoMover) {
		if (!aberto) {
			return false;
		}
		Layout layout = calcularLayout(largura, altura, anchorX, anchorY);
		if (layout.anterior() != null && layout.anterior().contem(x, y)) {
			rolar(-1, layout);
			return true;
		}
		if (layout.proxima() != null && layout.proxima().contem(x, y)) {
			rolar(1, layout);
			return true;
		}
		for (ItemRota item : layout.rotas()) {
			if (item.area().contem(x, y)) {
				MenuAcoesFlutuante.OpcaoMover destino = item.rota().destino();
				fechar();
				aoMover.accept(destino);
				return true;
			}
		}
		if (layout.acaoMover() != null && layout.acaoMover().contem(x, y)) {
			if (rotas.size() == 1) {
				MenuAcoesFlutuante.OpcaoMover destino = rotas.get(0).destino();
				fechar();
				aoMover.accept(destino);
			} else {
				itemSobMouse = HOVER_MOVER;
			}
			return true;
		}
		if (layout.dentroDePainel(x, y)) {
			return true;
		}
		fechar();
		return true;
	}

	boolean moverMouse(int x, int y, int largura, int altura, int anchorX, int anchorY) {
		if (!aberto) {
			return false;
		}
		Layout layout = calcularLayout(largura, altura, anchorX, anchorY);
		int anterior = itemSobMouse;
		int rotaAnterior = rotaSobMouse;
		rotaSobMouse = -1;
		int indice = layout.indice(x, y);
		if (indice >= 0) {
			itemSobMouse = indice;
		} else if (layout.acaoMover() != null && layout.acaoMover().contem(x, y)) {
			itemSobMouse = HOVER_MOVER;
		} else if (itemSobMouse == HOVER_MOVER && layout.caixaSubmenu() != null
				&& layout.caixaSubmenu().contem(x, y)) {
			for (int i = 0; i < layout.rotas().size(); i++) {
				if (layout.rotas().get(i).area().contem(x, y)) {
					rotaSobMouse = i;
					break;
				}
			}
		} else if (!layout.dentroDePainel(x, y)) {
			itemSobMouse = -1;
		}
		return anterior != itemSobMouse || rotaAnterior != rotaSobMouse;
	}

	boolean rolar(int x, int y, int quantidade, int largura, int altura, int anchorX, int anchorY) {
		Layout layout = calcularLayout(largura, altura, anchorX, anchorY);
		if (itemSobMouse != HOVER_MOVER || layout.caixaSubmenu() == null
				|| !layout.caixaSubmenu().contem(x, y)) {
			return false;
		}
		rolar(quantidade, layout);
		return true;
	}

	private void rolar(int quantidade, Layout layout) {
		int maximo = Math.max(0, rotas.size() - layout.rotas().size());
		primeiraRota = Math.max(0, Math.min(maximo, layout.primeiraRota() + quantidade));
		rotaSobMouse = -1;
	}

	Layout calcularLayout(int largura, int altura, int anchorX, int anchorY) {
		double larguraPainel = Math.max(1, largura);
		double alturaPainel = Math.max(1, altura);
		double larguraMenu = rotas.size() > 1
				? Math.min(LARGURA_PAINEL, Math.max(1, (larguraPainel - MARGEM_TELA * 2) / 2))
				: LARGURA_PAINEL;
		int quantidade = itens.size() + (rotas.isEmpty() ? 0 : 1);
		double espacos = Math.max(0, quantidade - 1) * ESPACO_ITEM;
		double alturaDisponivel = Math.max(60, alturaPainel - MARGEM_TELA * 2);
		double alturaItem = ALTURA_ITEM;
		if (quantidade > 0) {
			double util = alturaDisponivel - PADDING * 2 - espacos;
			alturaItem = Math.min(ALTURA_ITEM, Math.max(ALTURA_ITEM_MINIMA, util / quantidade));
		}
		double alturaCaixa = PADDING * 2 + Math.max(1, quantidade) * alturaItem + espacos;
		if (quantidade == 0) {
			alturaCaixa = PADDING * 2 + 34;
		}
		double x = anchorX + DISTANCIA_ANCORA;
		if (x + larguraMenu > larguraPainel - MARGEM_TELA) {
			x = anchorX - DISTANCIA_ANCORA - larguraMenu;
		}
		x = Math.max(MARGEM_TELA,
				Math.min(x, Math.max(MARGEM_TELA, larguraPainel - larguraMenu - MARGEM_TELA)));
		double larguraRotas = Math.min(LARGURA_SUBMENU,
				Math.max(1, larguraPainel - larguraMenu - MARGEM_TELA * 2));
		if (rotas.size() > 1 && larguraPainel > larguraMenu + 2 * MARGEM_TELA) {
			if (x + larguraMenu + larguraRotas > larguraPainel - MARGEM_TELA
					&& x - larguraRotas < MARGEM_TELA) {
				x = larguraPainel - MARGEM_TELA - larguraMenu - larguraRotas;
			}
		}
		double y = anchorY - alturaCaixa / 2.0;
		y = Math.max(MARGEM_TELA, Math.min(y, Math.max(MARGEM_TELA, alturaPainel - alturaCaixa - MARGEM_TELA)));
		Retangulo caixa = new Retangulo(x, y, larguraMenu, alturaCaixa);
		Retangulo acaoMover = rotas.isEmpty() ? null
				: new Retangulo(x + PADDING, y + PADDING, larguraMenu - PADDING * 2, alturaItem);
		List<ItemMenu> itensComArea = new ArrayList<>(itens.size());
		for (int i = 0; i < itens.size(); i++) {
			int linha = i + (acaoMover == null ? 0 : 1);
			Retangulo area = new Retangulo(x + PADDING, y + PADDING + linha * (alturaItem + ESPACO_ITEM),
					larguraMenu - PADDING * 2, alturaItem);
			itensComArea.add(new ItemMenu(itens.get(i), area));
		}

		Retangulo caixaSubmenu = null;
		int indiceSubmenu = -1;
		List<ItemRota> rotasVisiveis = new ArrayList<>();
		Retangulo anterior = null;
		Retangulo proxima = null;
		int inicio = 0;
		if (itemSobMouse == HOVER_MOVER && rotas.size() > 1) {
			double larguraSub = larguraRotas;
			int visiveis = Math.max(1, Math.min(rotas.size(),
					(int) ((alturaDisponivel - PADDING_SUBMENU * 2 - ALTURA_CONTROLE * 2) / ALTURA_ROTA)));
			inicio = Math.min(primeiraRota, rotas.size() - visiveis);
			double alturaSub = PADDING_SUBMENU * 2 + visiveis * ALTURA_ROTA + ALTURA_CONTROLE * 2;
			double xSub = x + larguraMenu;
			if (xSub + larguraSub > larguraPainel - MARGEM_TELA) {
				xSub = x - larguraSub;
			}
			xSub = Math.max(MARGEM_TELA, xSub);
			double ySub = Math.max(MARGEM_TELA, Math.min(acaoMover.y(),
					alturaPainel - alturaSub - MARGEM_TELA));
			caixaSubmenu = new Retangulo(xSub, ySub, larguraSub, alturaSub);
			anterior = new Retangulo(xSub + PADDING_SUBMENU, ySub + PADDING_SUBMENU,
					larguraSub - PADDING_SUBMENU * 2, ALTURA_CONTROLE);
			for (int i = 0; i < visiveis; i++) {
				Retangulo area = new Retangulo(anterior.x(), anterior.y() + ALTURA_CONTROLE + i * ALTURA_ROTA,
						anterior.largura(), ALTURA_ROTA);
				rotasVisiveis.add(new ItemRota(rotas.get(inicio + i), area));
			}
			proxima = new Retangulo(anterior.x(), anterior.y() + ALTURA_CONTROLE + visiveis * ALTURA_ROTA,
					anterior.largura(), ALTURA_CONTROLE);
		} else if (itemSobMouse >= 0 && itemSobMouse < itens.size() && itens.get(itemSobMouse).clicavel()) {
			indiceSubmenu = itemSobMouse;
			DetalheItemZona.Detalhe detalhe = DetalheItemZona.construir(itens.get(indiceSubmenu), catalogo);
			int larguraConteudo = (int) LARGURA_SUBMENU - (int) (PADDING_SUBMENU * 2);
			double alturaDesejada = detalhe.alturaEstimada(larguraConteudo) + PADDING_SUBMENU * 2;
			double alturaSub = Math.max(120, Math.min(alturaDisponivel, alturaDesejada));
			double xSub = x + larguraMenu;
			if (xSub + LARGURA_SUBMENU > larguraPainel - MARGEM_TELA) {
				xSub = x - LARGURA_SUBMENU;
			}
			xSub = Math.max(MARGEM_TELA,
					Math.min(xSub, Math.max(MARGEM_TELA, larguraPainel - LARGURA_SUBMENU - MARGEM_TELA)));
			double yReferencia = itensComArea.get(indiceSubmenu).area().y() - PADDING_SUBMENU;
			double ySub = Math.max(MARGEM_TELA,
					Math.min(yReferencia, Math.max(MARGEM_TELA, alturaPainel - alturaSub - MARGEM_TELA)));
			caixaSubmenu = new Retangulo(xSub, ySub, LARGURA_SUBMENU, alturaSub);
		}
		return new Layout(caixa, List.copyOf(itensComArea), caixaSubmenu, indiceSubmenu, acaoMover,
				List.copyOf(rotasVisiveis), inicio, anterior, proxima);
	}

	void desenhar(Graphics2D g2, int largura, int altura, int anchorX, int anchorY) {
		if (!aberto) {
			return;
		}
		Layout layout = calcularLayout(largura, altura, anchorX, anchorY);
		Graphics2D g = (Graphics2D) g2.create();
		try {
			aplicarHints(g);
			desenharConexao(g, anchorX, anchorY, layout.caixa());
			desenharFundoPainel(g, layout.caixa());
			if (layout.acaoMover() != null) {
				desenharAcaoMover(g, layout.acaoMover(), itemSobMouse == HOVER_MOVER);
			}
			if (itens.isEmpty() && layout.acaoMover() == null) {
				g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
				g.setColor(COR_TEXTO_SECUNDARIO);
				String texto = "Nenhum item público nesta zona.";
				FontMetrics fm = g.getFontMetrics();
				g.drawString(texto, (float) (layout.caixa().x()
						+ (layout.caixa().largura() - fm.stringWidth(texto)) / 2.0),
						(float) (layout.caixa().centroY() + fm.getAscent() * 0.35));
				return;
			}
			for (int i = 0; i < layout.itens().size(); i++) {
				desenharItem(g, layout.itens().get(i), i == itemSobMouse);
			}
			if (layout.indiceSubmenu() >= 0 && layout.caixaSubmenu() != null) {
				DetalheItemZona.Detalhe detalhe = DetalheItemZona.construir(
						itens.get(layout.indiceSubmenu()), catalogo);
				desenharSubmenu(g, layout.caixaSubmenu(), detalhe);
			} else if (!layout.rotas().isEmpty()) {
				desenharRotas(g, layout);
			}
		} finally {
			g.dispose();
		}
	}

	private void desenharAcaoMover(Graphics2D g, Retangulo area, boolean destacado) {
		g.setColor(destacado ? COR_DESTAQUE : COR_ITEM_FUNDO);
		g.fill(new RoundRectangle2D.Double(area.x(), area.y(), area.largura(), area.altura(), 10, 10));
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		g.setColor(COR_TEXTO);
		g.drawString("Mover para aqui", (float) (area.x() + 14), (float) (area.centroY() + 5));
		if (rotas.size() > 1) {
			g.setColor(COR_BORDA);
			g.drawString("›", (float) (area.x() + area.largura() - 15), (float) (area.centroY() + 5));
		}
	}

	private void desenharRotas(Graphics2D g, Layout layout) {
		desenharFundoPainel(g, layout.caixaSubmenu());
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
		g.setColor(COR_TEXTO_SECUNDARIO);
		g.drawString(layout.primeiraRota() > 0 ? "▲ Rotas anteriores" : "Escolha uma rota",
				(float) layout.anterior().x(), (float) (layout.anterior().y() + 15));
		for (int i = 0; i < layout.rotas().size(); i++) {
			ItemRota item = layout.rotas().get(i);
			Retangulo area = item.area();
			g.setColor(i == rotaSobMouse ? COR_DESTAQUE : COR_ITEM_FUNDO);
			g.fill(new RoundRectangle2D.Double(area.x(), area.y(), area.largura(), area.altura() - 3, 8, 8));
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
			g.setColor(COR_BORDA);
			int custo = item.rota().destino().rota().size();
			g.drawString(custo + (custo == 1 ? " ação" : " ações"),
					(float) (area.x() + 8), (float) (area.y() + 14));
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
			g.setColor(COR_TEXTO);
			for (int etapa = 0; etapa < item.rota().etapas().size(); etapa++) {
				g.drawString(limitar(g, item.rota().etapas().get(etapa), (int) area.largura() - 16),
						(float) (area.x() + 8), (float) (area.y() + 28 + etapa * 12));
			}
		}
		if (layout.primeiraRota() + layout.rotas().size() < rotas.size()) {
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
			g.setColor(COR_TEXTO_SECUNDARIO);
			g.drawString("▼ Mais rotas", (float) layout.proxima().x(), (float) (layout.proxima().y() + 15));
		}
	}

	private void desenharConexao(Graphics2D g, int anchorX, int anchorY, Retangulo caixa) {
		g.setColor(new Color(242, 208, 138, 45));
		g.fill(new Ellipse2D.Double(anchorX - 30, anchorY - 30, 60, 60));
		g.setColor(new Color(242, 208, 138, 185));
		g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Ellipse2D.Double(anchorX - 24, anchorY - 24, 48, 48));
		boolean paraDireita = caixa.x() >= anchorX;
		double alvoX = paraDireita ? caixa.x() : caixa.x() + caixa.largura();
		double alvoY = Math.max(caixa.y() + 16, Math.min(anchorY, caixa.y() + caixa.altura() - 16));
		Path2D.Double curva = new Path2D.Double();
		curva.moveTo(anchorX, anchorY);
		double controleX = (anchorX + alvoX) / 2.0;
		curva.quadTo(controleX, anchorY + (alvoY - anchorY) * 0.15, alvoX, alvoY);
		g.setColor(new Color(242, 208, 138, 130));
		g.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(curva);
	}

	private static void desenharFundoPainel(Graphics2D g, Retangulo caixa) {
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(caixa.x(), caixa.y(), caixa.largura(),
				caixa.altura(), 16, 16);
		g.setColor(new Color(0, 0, 0, 110));
		g.fill(new RoundRectangle2D.Double(caixa.x() + 3, caixa.y() + 4, caixa.largura(), caixa.altura(), 16, 16));
		g.setColor(COR_PAINEL);
		g.fill(forma);
		g.setColor(COR_BORDA);
		g.setStroke(new BasicStroke(2f));
		g.draw(forma);
		g.setColor(new Color(74, 50, 26, 210));
		g.setStroke(new BasicStroke(1f));
		g.draw(new RoundRectangle2D.Double(caixa.x() + 3, caixa.y() + 3, caixa.largura() - 6,
				caixa.altura() - 6, 12, 12));
	}

	private void desenharSubmenu(Graphics2D g2, Retangulo caixa, DetalheItemZona.Detalhe detalhe) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			aplicarHints(g);
			desenharFundoPainel(g, caixa);
			double x = caixa.x() + PADDING_SUBMENU;
			double y = caixa.y() + PADDING_SUBMENU;
			double largura = caixa.largura() - PADDING_SUBMENU * 2;
			Shape clipAnterior = g.getClip();
			g.clip(new RoundRectangle2D.Double(x - 2, y - 2, largura + 4,
					Math.max(10, caixa.altura() - PADDING_SUBMENU * 2 + 4), 10, 10));

			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 9));
			g.setColor(COR_BORDA);
			g.drawString(detalhe.tipoRotulo().toUpperCase(Locale.ROOT), (float) x, (float) (y + 8));
			y += 16;

			g.setFont(new Font(Font.SERIF, Font.BOLD, 17));
			g.setColor(COR_TEXTO);
			y = desenharTextoQuebrado(g, detalhe.titulo(), x, y, largura, 20);
			if (!detalhe.subtitulo().isBlank()) {
				g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
				g.setColor(COR_TEXTO_SECUNDARIO);
				y = desenharTextoQuebrado(g, detalhe.subtitulo(), x, y, largura, 14);
			}
			y += 6;

			y = desenharImagemDetalhe(g, detalhe, x, y, largura);
			y += 4;

			for (DetalheItemZona.Secao secao : detalhe.secoes()) {
				y += 6;
				g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 9));
				g.setColor(COR_BORDA);
				g.drawString(secao.titulo().toUpperCase(Locale.ROOT), (float) x, (float) (y + 8));
				y += 14;
				g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
				g.setColor(COR_TEXTO);
				for (String linha : secao.linhas()) {
					y = desenharTextoQuebrado(g, linha, x, y, largura, 14.5);
				}
			}
			g.setClip(clipAnterior);
		} finally {
			g.dispose();
		}
	}

	private static double desenharTextoQuebrado(Graphics2D g, String texto, double x, double y,
			double larguraMax, double alturaLinha) {
		String valor = texto == null ? "" : texto.trim();
		if (valor.isEmpty()) {
			return y;
		}
		FontMetrics fm = g.getFontMetrics();
		StringBuilder linha = new StringBuilder();
		double baseY = y;
		for (String palavra : valor.split("\\s+")) {
			String candidata = linha.length() == 0 ? palavra : linha + " " + palavra;
			if (linha.length() > 0 && fm.stringWidth(candidata) > larguraMax) {
				g.drawString(linha.toString(), (float) x, (float) (baseY + fm.getAscent()));
				baseY += alturaLinha;
				linha.setLength(0);
				linha.append(palavra);
			} else {
				linha.setLength(0);
				linha.append(candidata);
			}
		}
		if (linha.length() > 0) {
			g.drawString(linha.toString(), (float) x, (float) (baseY + fm.getAscent()));
			baseY += alturaLinha;
		}
		return baseY;
	}

	private static double desenharImagemDetalhe(Graphics2D g, DetalheItemZona.Detalhe detalhe, double x,
			double y, double larguraMax) {
		BufferedImage imagem = detalhe.imagem();
		switch (detalhe.imagemTipo()) {
		case NENHUMA -> {
			return y;
		}
		case RETRATO -> {
			int d = 84;
			if (imagem != null) {
				Shape clip = g.getClip();
				g.clip(new Ellipse2D.Double(x, y, d, d));
				double escala = Math.max(d / (double) imagem.getWidth(), d / (double) imagem.getHeight());
				int l = (int) Math.ceil(imagem.getWidth() * escala);
				int a = (int) Math.ceil(imagem.getHeight() * escala);
				g.drawImage(imagem, (int) (x + (d - l) / 2.0), (int) (y + (d - a) / 2.0), l, a, null);
				g.setClip(clip);
			} else {
				g.setColor(COR_ICONE_FUNDO);
				g.fill(new Ellipse2D.Double(x, y, d, d));
			}
			g.setColor(COR_BORDA);
			g.setStroke(new BasicStroke(2f));
			g.draw(new Ellipse2D.Double(x, y, d, d));
			return y + d + 6;
		}
		case ARTE -> {
			double larguraImg = Math.min(larguraMax, 320);
			double alturaImg = 104;
			RoundRectangle2D.Double moldura = new RoundRectangle2D.Double(x, y, larguraImg, alturaImg, 10, 10);
			if (imagem != null) {
				Shape clip = g.getClip();
				g.clip(moldura);
				double escala = Math.max(larguraImg / (double) imagem.getWidth(),
						alturaImg / (double) imagem.getHeight());
				int l = (int) Math.ceil(imagem.getWidth() * escala);
				int a = (int) Math.ceil(imagem.getHeight() * escala);
				g.drawImage(imagem, (int) (x + (larguraImg - l) / 2.0),
						(int) (y + (alturaImg - a) / 2.0), l, a, null);
				g.setClip(clip);
			} else {
				g.setPaint(new GradientPaint(0f, (float) y, new Color(0x182E48), 0f,
						(float) (y + alturaImg), new Color(0x0E2238)));
				g.fill(moldura);
			}
			g.setColor(COR_BORDA);
			g.setStroke(new BasicStroke(1.5f));
			g.draw(moldura);
			return y + alturaImg + 6;
		}
		case CARTA_VIRADA -> {
			double larguraCarta = 160;
			double alturaCarta = 94;
			RoundRectangle2D.Double verso = new RoundRectangle2D.Double(x, y, larguraCarta, alturaCarta, 10, 10);
			g.setPaint(new GradientPaint(0f, (float) y, new Color(0x122E44), 0f,
					(float) (y + alturaCarta), new Color(0x0A1C2B)));
			g.fill(verso);
			g.setColor(COR_BORDA);
			g.setStroke(new BasicStroke(1.5f));
			g.draw(verso);
			g.draw(new RoundRectangle2D.Double(x + 6, y + 6, larguraCarta - 12, alturaCarta - 12, 8, 8));
			g.setFont(new Font(Font.SERIF, Font.BOLD, 26));
			FontMetrics fm = g.getFontMetrics();
			g.setColor(COR_BORDA);
			g.drawString("?", (float) (x + (larguraCarta - fm.stringWidth("?")) / 2.0),
					(float) (y + alturaCarta / 2.0 + fm.getAscent() * 0.3));
			return y + alturaCarta + 6;
		}
		case TOKEN_VIRADO -> {
			int d = 84;
			g.setColor(COR_ICONE_FUNDO);
			g.fill(new Ellipse2D.Double(x, y, d, d));
			g.setColor(COR_BORDA);
			g.setStroke(new BasicStroke(2f));
			g.draw(new Ellipse2D.Double(x, y, d, d));
			double r = d * 0.32;
			g.setColor(new Color(0x4A321A));
			g.fill(new Ellipse2D.Double(x + d / 2.0 - r, y + d / 2.0 - r, r * 2, r * 2));
			g.setColor(COR_BORDA);
			g.draw(new Ellipse2D.Double(x + d / 2.0 - r, y + d / 2.0 - r, r * 2, r * 2));
			g.setFont(new Font(Font.SERIF, Font.BOLD, 18));
			FontMetrics fm = g.getFontMetrics();
			g.drawString("?", (float) (x + d / 2.0 - fm.stringWidth("?") / 2.0),
					(float) (y + d / 2.0 + fm.getAscent() * 0.32));
			return y + d + 6;
		}
		case TOKEN -> {
			int d = 104;
			if (imagem != null) {
				g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
						RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				g.drawImage(imagem, (int) x, (int) y, d, d, null);
			}
			return y + d + 6;
		}
		}
		return y;
	}

	private void desenharItem(Graphics2D g, ItemMenu itemMenu, boolean sobMouse) {
		ModeloItemZona item = itemMenu.item();
		Retangulo area = itemMenu.area();
		if (sobMouse && item.clicavel()) {
			RoundRectangle2D.Double forma = new RoundRectangle2D.Double(area.x(), area.y(), area.largura(),
					area.altura(), 10, 10);
			g.setColor(COR_DESTAQUE);
			g.fill(forma);
			g.setColor(new Color(242, 208, 138, 175));
			g.setStroke(new BasicStroke(1.3f));
			g.draw(forma);
		} else {
			g.setColor(COR_ITEM_FUNDO);
			g.fill(new RoundRectangle2D.Double(area.x(), area.y(), area.largura(), area.altura(), 10, 10));
		}

		double iconeX = area.x() + 27;
		double iconeY = area.centroY();
		double raio = Math.min(20, Math.max(12, area.altura() * 0.42));
		desenharToken(g, item, iconeX, iconeY, raio, sobMouse && item.clicavel());

		double textoX = area.x() + 56;
		double textoDireita = area.largura() - 76;
		double centroY = area.centroY();
		Font fonteTitulo = new Font(Font.SANS_SERIF, Font.BOLD, 13);
		g.setFont(fonteTitulo);
		FontMetrics fmTitulo = g.getFontMetrics();
		g.setColor(COR_TEXTO);
		double tituloY = area.altura() >= 44 ? centroY - 3 : centroY + fmTitulo.getAscent() * 0.35;
		g.drawString(limitar(g, item.titulo(), (int) Math.max(24, textoDireita)),
				(float) textoX, (float) tituloY);
		if (area.altura() >= 40) {
			Font fonteSub = new Font(Font.SANS_SERIF, Font.PLAIN, 10);
			g.setFont(fonteSub);
			g.setColor(item.oculto() ? new Color(0xD8B27A) : COR_TEXTO_SECUNDARIO);
			g.drawString(limitar(g, item.subtitulo(), (int) Math.max(24, textoDireita)), (float) textoX,
					(float) (centroY + fmTitulo.getAscent() * 0.2 + 12));
		}
		if (item.oculto()) {
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 9));
			g.setColor(new Color(0xD8B27A));
			g.drawString("OCULTO", (float) (area.x() + area.largura() - 55), (float) (centroY - 2));
		}
		if (item.clicavel()) {
			g.setColor(new Color(242, 208, 138, 205));
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
			g.drawString("›", (float) (area.x() + area.largura() - 15), (float) (centroY + 5));
		}
	}

	private void desenharToken(Graphics2D g2, ModeloItemZona item, double cx, double cy, double raio,
			boolean destacado) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			aplicarHints(g);
			g.setColor(destacado ? COR_ICONE_FUNDO_HOVER : COR_ICONE_FUNDO);
			g.fill(new Ellipse2D.Double(cx - raio, cy - raio, raio * 2, raio * 2));
			g.setColor(COR_BORDA);
			g.setStroke(new BasicStroke(1.6f));
			g.draw(new Ellipse2D.Double(cx - raio, cy - raio, raio * 2, raio * 2));
			switch (item.tipo()) {
			case ZONA -> desenharZona(g, item, cx, cy, raio);
			case NAVIO, NPC -> desenharEmbarcacao(g, item, cx, cy, raio);
			case DEMANDA -> desenharDemanda(g, item, cx, cy, raio);
			case MERCADOR -> desenharTokenVirado(g, cx, cy, raio);
			case MODIFICACAO -> desenharModificacao(g, item, cx, cy, raio);
			case MISSAO, EVENTO -> desenharCarta(g, item, cx, cy, raio);
			}
		} finally {
			g.dispose();
		}
	}

	private static void desenharZona(Graphics2D g, ModeloItemZona item, double cx, double cy, double raio) {
		g.setColor(new Color(0xD8B27A));
		g.setFont(new Font(Font.SERIF, Font.BOLD, (int) Math.max(10, raio * 1.25)));
		String texto = item.zona().length() > 1 ? item.zona().substring(1) : "Z";
		FontMetrics fm = g.getFontMetrics();
		g.drawString(texto, (float) (cx - fm.stringWidth(texto) / 2.0),
				(float) (cy + fm.getAscent() * 0.35));
	}

	private static void desenharEmbarcacao(Graphics2D g, ModeloItemZona item, double cx, double cy, double raio) {
		BufferedImage sprite = spriteEmbarcacao(item);
		if (sprite != null) {
			double maxLado = raio * 1.65;
			double escala = Math.min(maxLado / sprite.getWidth(), maxLado / sprite.getHeight());
			int largura = (int) Math.round(sprite.getWidth() * escala);
			int altura = (int) Math.round(sprite.getHeight() * escala);
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.drawImage(sprite, (int) Math.round(cx - largura / 2.0), (int) Math.round(cy - altura / 2.0),
					largura, altura, null);
			return;
		}
		double s = raio * 0.55;
		Color cor = ArtesMermar.corNavio(item.corIndice());
		Path2D.Double casco = new Path2D.Double();
		casco.moveTo(cx - s, cy + s * 0.15);
		casco.lineTo(cx + s, cy + s * 0.15);
		casco.lineTo(cx + s * 0.62, cy + s * 0.7);
		casco.lineTo(cx - s * 0.62, cy + s * 0.7);
		casco.closePath();
		g.setColor(cor);
		g.fill(casco);
		g.setColor(new Color(0x2B2017));
		g.draw(casco);
		g.drawLine((int) cx, (int) (cy - s), (int) cx, (int) (cy + s * 0.15));
		Path2D.Double vela = new Path2D.Double();
		vela.moveTo(cx + 1, cy - s);
		vela.lineTo(cx + s * 0.8, cy - s * 0.05);
		vela.lineTo(cx + 1, cy - s * 0.05);
		vela.closePath();
		g.setColor(new Color(0xF3EAD4));
		g.fill(vela);
		g.setColor(new Color(0x4A321A));
		g.draw(vela);
	}

	private static void desenharDemanda(Graphics2D g, ModeloItemZona item, double cx, double cy, double raio) {
		if (item.oculto()) {
			desenharTokenVirado(g, cx, cy, raio);
			return;
		}
		String mercadoria = item.dados().getString("mercadoria").orElse("");
		BufferedImage token = mercadoria.isBlank() ? null : ArtesMermar.tokenCarga(mercadoria);
		if (token != null) {
			int lado = (int) Math.round(raio * 1.7);
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.drawImage(token, (int) Math.round(cx - lado / 2.0), (int) Math.round(cy - lado / 2.0), lado, lado,
					null);
			return;
		}
		double s = raio * 0.55;
		g.setColor(new Color(0xE7D6B4));
		g.fill(new Ellipse2D.Double(cx - s, cy - s, s * 2, s * 2));
		g.setColor(new Color(0x7A4B2A));
		g.draw(new Ellipse2D.Double(cx - s, cy - s, s * 2, s * 2));
	}

	private void desenharModificacao(Graphics2D g, ModeloItemZona item, double cx, double cy, double raio) {
		if (item.oculto()) {
			desenharCarta(g, item, cx, cy, raio);
			return;
		}
		BufferedImage token = tokenModificacao(item, catalogo);
		if (token == null) {
			desenharCarta(g, item, cx, cy, raio);
			return;
		}
		int lado = (int) Math.round(raio * 1.7);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.drawImage(token, (int) Math.round(cx - lado / 2.0), (int) Math.round(cy - lado / 2.0), lado, lado,
				null);
	}

	static BufferedImage tokenModificacao(ModeloItemZona item, Catalogo catalogo) {
		var tipo = ModeloItemZona.tipoModificacao(item.dados(), catalogo);
		return tipo == null ? null : ArtesMermar.tokenModificacao(tipo);
	}

	private static void desenharTokenVirado(Graphics2D g, double cx, double cy, double raio) {
		double r = raio * 0.72;
		g.setColor(new Color(0x4A321A));
		g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
		g.setColor(new Color(0xC9975B));
		g.setStroke(new BasicStroke(1.4f));
		g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
		g.draw(new Ellipse2D.Double(cx - r * 0.72, cy - r * 0.72, r * 1.44, r * 1.44));
		g.setFont(new Font(Font.SERIF, Font.BOLD, (int) Math.max(9, r * 1.1)));
		FontMetrics fm = g.getFontMetrics();
		g.setColor(new Color(0xF2D08A));
		g.drawString("?", (float) (cx - fm.stringWidth("?") / 2.0), (float) (cy + fm.getAscent() * 0.35));
	}

	private void desenharCarta(Graphics2D g2, ModeloItemZona item, double cx, double cy, double raio) {
		double largura = raio * 1.15;
		double altura = raio * 1.55;
		RoundRectangle2D.Double carta = new RoundRectangle2D.Double(cx - largura / 2, cy - altura / 2, largura,
				altura, 4, 4);
		if (item.oculto()) {
			g2.setColor(new Color(0x122E44));
			g2.fill(carta);
			g2.setColor(COR_BORDA);
			g2.setStroke(new BasicStroke(1.2f));
			g2.draw(carta);
			g2.setFont(new Font(Font.SERIF, Font.BOLD, (int) Math.max(9, raio * 0.8)));
			FontMetrics fm = g2.getFontMetrics();
			g2.setColor(COR_BORDA);
			g2.drawString("?", (float) (cx - fm.stringWidth("?") / 2.0), (float) (cy + fm.getAscent() * 0.35));
			return;
		}
		Shape anterior = g2.getClip();
		g2.clip(carta);
		g2.setPaint(new GradientPaint(0f, (float) (cy - altura / 2), new Color(0x182E48), 0f,
				(float) (cy + altura / 2), new Color(0x0E2238)));
		g2.fill(carta);
		BufferedImage arte = ArtesMermar.arteCarta(chaveArteCarta(item));
		if (arte != null) {
			double escala = Math.max(largura / arte.getWidth(), altura / arte.getHeight());
			int l = (int) Math.ceil(arte.getWidth() * escala);
			int a = (int) Math.ceil(arte.getHeight() * escala);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2.drawImage(arte, (int) Math.round(cx - l / 2.0), (int) Math.round(cy - a / 2.0), l, a, null);
		}
		g2.setClip(anterior);
		g2.setColor(COR_BORDA);
		g2.setStroke(new BasicStroke(1.2f));
		g2.draw(carta);
	}

	private static String chaveArteCarta(ModeloItemZona item) {
		return item.tipo() == ModeloItemZona.Tipo.MISSAO ? "missao" : "evento";
	}

	static BufferedImage spriteEmbarcacao(ModeloItemZona item) {
		if (item.tipo() == ModeloItemZona.Tipo.NPC) {
			ObjetoApresentacao dados = item.dados();
			BufferedImage spriteNpc = ArtesMermar.spriteNpc(
					dados.getString("categoria").orElse(""),
					dados.getString("nacao").orElse(""),
					dados.getString("embarcacao").or(() -> dados.getString("embarcacaoRotulo")).orElse(""));
			if (spriteNpc != null) {
				return spriteNpc;
			}
		}
		return ArtesMermar.navio(item.corIndice(), tipoEmbarcacao(item));
	}

	private static String tipoEmbarcacao(ModeloItemZona item) {
		if (item.tipo() == ModeloItemZona.Tipo.NAVIO) {
			ObjetoApresentacao navio = item.dados().getObject("navio").orElse(ObjetoApresentacao.empty());
			return navio.getString("tipo").or(() -> navio.getString("tipoRotulo")).orElse("");
		}
		if (item.tipo() == ModeloItemZona.Tipo.NPC) {
			return item.dados().getString("embarcacao")
					.or(() -> item.dados().getString("embarcacaoRotulo")).orElse("");
		}
		return "";
	}

	private static String limitar(Graphics2D g, String texto, int larguraMax) {
		String valor = texto == null ? "" : texto;
		FontMetrics fm = g.getFontMetrics();
		if (fm.stringWidth(valor) <= larguraMax) {
			return valor;
		}
		String sufixo = "...";
		while (valor.length() > 3 && fm.stringWidth(valor + sufixo) > larguraMax) {
			valor = valor.substring(0, valor.length() - 1);
		}
		return valor.trim() + sufixo;
	}

	private static void aplicarHints(Graphics2D g) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
	}
}
