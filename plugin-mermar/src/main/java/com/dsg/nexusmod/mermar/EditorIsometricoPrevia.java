package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Objects;

import javax.swing.JPanel;

import com.dsg.nexusmod.mermar.apresentacao.isometrica.CameraIsometrica;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.FornecedorArtes;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.LayoutIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.Ponto2D;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PoligonoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.PortoIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.ZonaIsometrica;
import com.dsg.nexusmod.mermar.dominio.Nacao;

/**
 * Prévia Swing/Java2D do editor de layout isométrico. Usa a câmera do
 * tabuleiro em modo **fit contain para o editor**
 * ({@code new CameraIsometrica(largura, altura, true)}), mantendo o mapa inteiro
 * visível no fit inicial/"Ver tudo", com zoom/pan; o jogo continua usando o
 * fit cover padrão. Desenha o mapa-base real
 * ({@code mermar/isometrico/mapa_base_iso_2560x1440.png} via
 * {@link ArtesMermarFornecedor}) com overlays Java2D das 17 zonas, 16 portos
 * (sprite 180×135 mundo com pivô base, polígono e âncora) e handles de
 * navios/NPCs. Toda pintura/teste funciona em modo headless, sem JFrame.
 */
final class EditorIsometricoPrevia extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final double DISTANCIA_HANDLE_PX = 14.0;
	private static final double DISTANCIA_ANCORA_PX = 14.0;
	private static final double PORTO_RAIO_PADRAO_PX = 18.0;

	enum TipoSelecao {
		ZONA, PORTO, NAVIO, NPC, MERCADOR
	}

	/** Identificador imutável de um item selecionável no editor. */
	record Selecao(TipoSelecao tipo, String id, int indice) {

		Selecao {
			Objects.requireNonNull(tipo, "tipo de seleção é obrigatório");
			Objects.requireNonNull(id, "id da seleção é obrigatório");
			id = id.trim();
			if (id.isEmpty()) {
				throw new IllegalArgumentException("id da seleção não pode ser vazio");
			}
			if (tipo == TipoSelecao.NAVIO || tipo == TipoSelecao.NPC) {
				if (indice < 0) {
					throw new IllegalArgumentException("índice de seleção não pode ser negativo");
				}
			} else {
				indice = -1;
			}
		}

		static Selecao zona(String zonaId) {
			return new Selecao(TipoSelecao.ZONA, zonaId, -1);
		}

		static Selecao porto(String portoId) {
			return new Selecao(TipoSelecao.PORTO, portoId, -1);
		}

		static Selecao navio(String zonaId, int indice) {
			return new Selecao(TipoSelecao.NAVIO, zonaId, indice);
		}

		static Selecao npc(String zonaId, int indice) {
			return new Selecao(TipoSelecao.NPC, zonaId, indice);
		}

		static Selecao mercador(String zonaId) {
			return new Selecao(TipoSelecao.MERCADOR, zonaId, -1);
		}
	}

	private final transient MapaIsometricoEditor editor;
	private final transient ArtesMermarFornecedor artes = new ArtesMermarFornecedor();
	private final transient Image fundo;
	private final transient CameraIsometrica camera;
	private Selecao selecionada;
	private Selecao hover;
	private int ultimaLargura = -1;
	private int ultimaAltura = -1;

	EditorIsometricoPrevia(MapaIsometricoEditor editor) {
		this.editor = editor;
		this.fundo = artes.imagem(FornecedorArtes.CHAVE_MAPA_BASE).orElse(null);
		this.camera = new CameraIsometrica(editor.layout().mundoLargura(), editor.layout().mundoAltura(), true);
		setPreferredSize(new Dimension(960, 540));
		setMinimumSize(new Dimension(480, 270));
		setBackground(new Color(0x07131E));
	}

	CameraIsometrica camera() {
		sincronizarCamera();
		return camera;
	}

	void definirSelecao(Selecao selecao) {
		if (Objects.equals(this.selecionada, selecao)) {
			return;
		}
		this.selecionada = selecao;
		repaint();
	}

	Selecao selecao() {
		return selecionada;
	}

	void definirHover(Selecao hover) {
		if (Objects.equals(this.hover, hover)) {
			return;
		}
		this.hover = hover;
		repaint();
	}

	Selecao hover() {
		return hover;
	}

	private void sincronizarCamera() {
		int largura = Math.max(0, getWidth());
		int altura = Math.max(0, getHeight());
		if (largura != ultimaLargura || altura != ultimaAltura) {
			ultimaLargura = largura;
			ultimaAltura = altura;
			camera.redimensionar(largura, altura);
		}
	}

	double[] converterParaMundo(int x, int y) {
		sincronizarCamera();
		Ponto2D mundo = camera.telaParaMundo(x, y);
		return new double[] { mundo.x(), mundo.y() };
	}

	double[] mundoParaTela(double mundoX, double mundoY) {
		sincronizarCamera();
		Ponto2D tela = camera.mundoParaTela(mundoX, mundoY);
		return new double[] { tela.x(), tela.y() };
	}

	void zoomEmCursor(int x, int y, double fator) {
		sincronizarCamera();
		camera.zoomNoCursor(x, y, fator);
		repaint();
	}

	void zoomNoCentro(double fator) {
		sincronizarCamera();
		camera.zoomNoCentro(fator);
		repaint();
	}

	void pan(int dx, int dy) {
		sincronizarCamera();
		camera.pan(dx, dy);
		repaint();
	}

	void resetCamera() {
		sincronizarCamera();
		camera.fit();
		repaint();
	}

	/**
	 * Garante que o ponto de mundo esteja visível no viewport quando possível:
	 * se estiver fora da área útil (após zoom/pan), recentraliza a câmera nele.
	 */
	void garantirVisivel(double mundoX, double mundoY) {
		sincronizarCamera();
		if (getWidth() <= 0 || getHeight() <= 0) {
			return;
		}
		Ponto2D tela = camera.mundoParaTela(mundoX, mundoY);
		double margem = Math.min(48.0, Math.min(getWidth(), getHeight()) * 0.12);
		if (tela.x() < margem || tela.x() > getWidth() - margem || tela.y() < margem
				|| tela.y() > getHeight() - margem) {
			camera.pan(getWidth() / 2.0 - tela.x(), getHeight() / 2.0 - tela.y());
			repaint();
		}
	}

	/**
	 * Localiza o item sob o ponto de tela: handles de navio/NPC têm prioridade,
	 * depois porto (sprite 180×135/polígono/âncora), âncora de zona e, por fim,
	 * o polígono da zona.
	 */
	Selecao selecionarEm(int x, int y) {
		sincronizarCamera();
		if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight()) {
			return null;
		}
		Ponto2D tela = new Ponto2D(x, y);
		Selecao melhorHandle = null;
		double melhorDistancia = DISTANCIA_HANDLE_PX;
		for (ZonaIsometrica zona : editor.layout().zonas()) {
			List<Ponto2D> navios = zona.ancorasNavio();
			for (int i = 0; i < navios.size(); i++) {
				double distancia = camera.mundoParaTela(navios.get(i)).distancia(tela);
				if (distancia < melhorDistancia) {
					melhorDistancia = distancia;
					melhorHandle = Selecao.navio(zona.id(), i);
				}
			}
			List<Ponto2D> npcs = zona.ancorasNpc();
			for (int i = 0; i < npcs.size(); i++) {
				double distancia = camera.mundoParaTela(npcs.get(i)).distancia(tela);
				if (distancia < melhorDistancia) {
					melhorDistancia = distancia;
					melhorHandle = Selecao.npc(zona.id(), i);
				}
			}
			Ponto2D mercador = editor.layout().ancoraMercador(zona.id()).orElse(zona.ancora());
			double distanciaMercador = camera.mundoParaTela(mercador).distancia(tela);
			if (distanciaMercador < melhorDistancia) {
				melhorDistancia = distanciaMercador;
				melhorHandle = Selecao.mercador(zona.id());
			}
			double distanciaAncora = camera.mundoParaTela(zona.ancora()).distancia(tela);
			if (distanciaAncora < melhorDistancia) {
				melhorDistancia = distanciaAncora;
				melhorHandle = Selecao.zona(zona.id());
			}
		}
		if (melhorHandle != null) {
			return melhorHandle;
		}

		Ponto2D mundo = camera.telaParaMundo(x, y);
		for (PortoIsometrico porto : editor.layout().portos()) {
			boolean dentroSprite = retanguloPorto(porto.ancora()).contem(mundo);
			if (dentroSprite || porto.poligono().contem(mundo)
					|| camera.mundoParaTela(porto.ancora()).distancia(tela) <= PORTO_RAIO_PADRAO_PX) {
				return Selecao.porto(porto.id());
			}
		}

		for (ZonaIsometrica zona : editor.layout().zonas()) {
			if (zona.poligono().contem(mundo)) {
				return Selecao.zona(zona.id());
			}
		}
		return null;
	}

	private record RetanguloPorto(double minX, double minY, double maxX, double maxY) {
		boolean contem(Ponto2D ponto) {
			return ponto.x() >= minX && ponto.x() <= maxX && ponto.y() >= minY && ponto.y() <= maxY;
		}
	}

	private static RetanguloPorto retanguloPorto(Ponto2D ancora) {
		double pivoX = LayoutIsometrico.PORTO_LARGURA_MUNDO / 2.0;
		double pivoY = Math.max(0.0,
				LayoutIsometrico.PORTO_ALTURA_MUNDO - LayoutIsometrico.PORTO_MARGEM_BASE_MUNDO);
		return new RetanguloPorto(ancora.x() - pivoX, ancora.y() - pivoY,
				ancora.x() - pivoX + LayoutIsometrico.PORTO_LARGURA_MUNDO,
				ancora.y() - pivoY + LayoutIsometrico.PORTO_ALTURA_MUNDO);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (getWidth() <= 0 || getHeight() <= 0) {
			return;
		}
		sincronizarCamera();
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			desenharFundo(g2);
			desenharZonas(g2);
			desenharPortos(g2);
			desenharSlots(g2);
			desenharMercadores(g2);
		} finally {
			g2.dispose();
		}
	}

	private void desenharFundo(Graphics2D g2) {
		Ponto2D supEsq = camera.mundoParaTela(0, 0);
		Ponto2D infDir = camera.mundoParaTela(editor.layout().mundoLargura(), editor.layout().mundoAltura());
		int x = (int) Math.floor(supEsq.x());
		int y = (int) Math.floor(supEsq.y());
		int largura = Math.max(1, (int) Math.ceil(infDir.x() - supEsq.x()));
		int altura = Math.max(1, (int) Math.ceil(infDir.y() - supEsq.y()));
		if (fundo != null) {
			g2.drawImage(fundo, x, y, largura, altura, null);
		} else {
			g2.setColor(new Color(0x0E2A3D));
			g2.fillRect(x, y, largura, altura);
		}
	}

	private void desenharZonas(Graphics2D g2) {
		Font fonte = new Font(Font.SANS_SERIF, Font.BOLD, 11);
		for (ZonaIsometrica zona : editor.layout().zonas()) {
			boolean selecionadaZona = selecionada != null && selecionada.tipo() == TipoSelecao.ZONA
					&& selecionada.id().equals(zona.id());
			boolean hoverZona = hover != null && hover.tipo() == TipoSelecao.ZONA
					&& hover.id().equals(zona.id());
			Path2D.Double caminho = caminhoPoligono(zona.poligono());
			g2.setColor(selecionadaZona ? new Color(255, 221, 102, 62)
					: hoverZona ? new Color(255, 244, 190, 42) : new Color(127, 211, 239, 22));
			g2.fill(caminho);
			g2.setColor(selecionadaZona ? new Color(255, 221, 102, 240)
					: hoverZona ? new Color(255, 244, 190, 210) : new Color(127, 211, 239, 150));
			g2.setStroke(new BasicStroke(selecionadaZona || hoverZona ? 2.2f : 1.0f));
			g2.draw(caminho);

			Ponto2D ancora = camera.mundoParaTela(zona.ancora());
			int raio = 5;
			g2.setColor(selecionadaZona ? new Color(255, 221, 102) : new Color(0x7FD3EF));
			g2.fill(new Ellipse2D.Double(ancora.x() - raio, ancora.y() - raio, raio * 2.0, raio * 2.0));
			g2.setColor(new Color(7, 19, 30, 230));
			g2.setStroke(new BasicStroke(1.4f));
			g2.draw(new Ellipse2D.Double(ancora.x() - raio, ancora.y() - raio, raio * 2.0, raio * 2.0));
			if (selecionadaZona) {
				desenharDestaque(g2, ancora.x(), ancora.y(), 11);
			}
			MapaIsometricoEditor.ZonaEditor meta = editor.zona(zona.id());
			String rotulo = RotulosMapa.nomeZona(null, zona.id(), meta == null ? zona.id() : meta.nome());
			if (rotulo.isBlank()) {
				rotulo = zona.id();
			}
			rotulo = zona.id() + " · " + rotulo;
			g2.setFont(fonte);
			FontMetrics fm = g2.getFontMetrics();
			desenharTextoComSombra(g2, rotulo, (float) (ancora.x() - fm.stringWidth(rotulo) / 2.0),
					(float) (ancora.y() - raio - 4), selecionadaZona ? Color.YELLOW : Color.WHITE);
		}
	}

	private void desenharPortos(Graphics2D g2) {
		Font fonte = new Font(Font.SANS_SERIF, Font.BOLD, 10);
		for (PortoIsometrico porto : editor.layout().portos()) {
			boolean selecionado = selecionada != null && selecionada.tipo() == TipoSelecao.PORTO
					&& selecionada.id().equals(porto.id());
			boolean hoverPorto = hover != null && hover.tipo() == TipoSelecao.PORTO
					&& hover.id().equals(porto.id());
			RetanguloPorto retangulo = retanguloPorto(porto.ancora());
			Ponto2D supEsq = camera.mundoParaTela(retangulo.minX(), retangulo.minY());
			Ponto2D infDir = camera.mundoParaTela(retangulo.maxX(), retangulo.maxY());
			int x = (int) Math.round(supEsq.x());
			int y = (int) Math.round(supEsq.y());
			int largura = Math.max(1, (int) Math.round(infDir.x() - supEsq.x()));
			int altura = Math.max(1, (int) Math.round(infDir.y() - supEsq.y()));
			Nacao nacao = editor.mapa().portosPorId().containsKey(porto.id())
					? editor.mapa().portosPorId().get(porto.id()).nacao()
					: Nacao.DESCONHECIDA;
			Image sprite = artes.porto(porto.id(), nacao).orElse(null);
			boolean desenhou = false;
			if (sprite != null) {
				int iw = sprite.getWidth(null);
				int ih = sprite.getHeight(null);
				if (iw > 0 && ih > 0) {
					g2.drawImage(sprite, x, y, largura, altura, null);
					desenhou = true;
				}
			}
			if (!desenhou) {
				g2.setColor(new Color(214, 190, 132, 190));
				g2.fillRect(x, y, largura, altura);
			}
			Path2D.Double caminho = caminhoPoligono(porto.poligono());
			g2.setColor(selecionado ? new Color(255, 221, 102, 90) : new Color(242, 208, 138, 45));
			g2.fill(caminho);
			g2.setColor(selecionado ? new Color(0xFFDD66)
					: hoverPorto ? new Color(255, 244, 190) : new Color(0xF2D08A));
			g2.setStroke(new BasicStroke(selecionado || hoverPorto ? 2.2f : 1.2f));
			g2.draw(caminho);
			Ponto2D ancora = camera.mundoParaTela(porto.ancora());
			g2.setColor(new Color(0xF2D08A));
			g2.fill(new Ellipse2D.Double(ancora.x() - 4, ancora.y() - 4, 8, 8));
			if (selecionado) {
				desenharDestaque(g2, ancora.x(), ancora.y(), Math.max(12, Math.max(largura, altura) * 0.25));
				g2.setColor(new Color(255, 221, 102));
				g2.setStroke(new BasicStroke(2.0f));
				g2.drawRect(x - 2, y - 2, largura + 4, altura + 4);
			}
			g2.setFont(fonte);
			FontMetrics fm = g2.getFontMetrics();
			desenharTextoComSombra(g2, porto.id(), (float) (ancora.x() - fm.stringWidth(porto.id()) / 2.0),
					(float) (infDir.y() + fm.getAscent() + 2),
					selecionado ? Color.YELLOW : Color.WHITE);
		}
	}

	private void desenharSlots(Graphics2D g2) {
		for (ZonaIsometrica zona : editor.layout().zonas()) {
			List<Ponto2D> navios = zona.ancorasNavio();
			for (int i = 0; i < navios.size(); i++) {
				desenharHandle(g2, navios.get(i), TipoSelecao.NAVIO, zona.id(), i, true);
			}
			List<Ponto2D> npcs = zona.ancorasNpc();
			for (int i = 0; i < npcs.size(); i++) {
				desenharHandle(g2, npcs.get(i), TipoSelecao.NPC, zona.id(), i, false);
			}
		}
	}

	private void desenharHandle(Graphics2D g2, Ponto2D mundo, TipoSelecao tipo, String zonaId, int indice,
			boolean navio) {
		Ponto2D tela = camera.mundoParaTela(mundo);
		boolean selecionado = selecionada != null && selecionada.tipo() == tipo
				&& selecionada.id().equals(zonaId) && selecionada.indice() == indice;
		boolean hoverHandle = hover != null && hover.tipo() == tipo && hover.id().equals(zonaId)
				&& hover.indice() == indice;
		boolean fora = !dentroDaZona(zonaId, mundo);
		g2.setColor(fora ? new Color(0xFF5A5A)
				: selecionado ? new Color(255, 221, 102)
						: hoverHandle ? new Color(255, 248, 210)
								: navio ? new Color(0x7FD3EF) : new Color(0xF4A261));
		if (navio) {
			g2.fill(new Ellipse2D.Double(tela.x() - 4.5, tela.y() - 4.5, 9, 9));
			g2.setColor(new Color(7, 19, 30, 235));
			g2.setStroke(new BasicStroke(1.3f));
			g2.draw(new Ellipse2D.Double(tela.x() - 4.5, tela.y() - 4.5, 9, 9));
		} else {
			Path2D.Double losango = new Path2D.Double();
			losango.moveTo(tela.x(), tela.y() - 5.5);
			losango.lineTo(tela.x() + 5.5, tela.y());
			losango.lineTo(tela.x(), tela.y() + 5.5);
			losango.lineTo(tela.x() - 5.5, tela.y());
			losango.closePath();
			g2.fill(losango);
			g2.setColor(new Color(7, 19, 30, 235));
			g2.setStroke(new BasicStroke(1.3f));
			g2.draw(losango);
		}
		if (fora) {
			g2.setColor(new Color(0xFF5A5A));
			g2.setStroke(new BasicStroke(2.0f));
			g2.drawLine((int) Math.round(tela.x() - 8), (int) Math.round(tela.y() - 8),
					(int) Math.round(tela.x() + 8), (int) Math.round(tela.y() + 8));
			g2.drawLine((int) Math.round(tela.x() + 8), (int) Math.round(tela.y() - 8),
					(int) Math.round(tela.x() - 8), (int) Math.round(tela.y() + 8));
		}
		if (selecionado) {
			desenharDestaque(g2, tela.x(), tela.y(), 10);
		}
	}

	private void desenharMercadores(Graphics2D g2) {
		Font fonte = new Font(Font.SANS_SERIF, Font.BOLD, 10);
		for (ZonaIsometrica zona : editor.layout().zonas()) {
			Ponto2D ancora = editor.layout().ancoraMercador(zona.id()).orElse(zona.ancora());
			Ponto2D tela = camera.mundoParaTela(ancora);
			boolean selecionado = selecionada != null && selecionada.tipo() == TipoSelecao.MERCADOR
					&& selecionada.id().equals(zona.id());
			boolean hoverMercador = hover != null && hover.tipo() == TipoSelecao.MERCADOR
					&& hover.id().equals(zona.id());
			boolean fora = !dentroDaZona(zona.id(), ancora);
			double x = tela.x();
			double y = tela.y();
			Path2D.Double bandeira = new Path2D.Double();
			bandeira.moveTo(x - 5, y + 6);
			bandeira.lineTo(x - 5, y - 7);
			bandeira.lineTo(x + 7, y - 4);
			bandeira.lineTo(x + 2, y + 1);
			bandeira.closePath();
			g2.setColor(fora ? new Color(0xFF5A5A)
					: selecionado ? new Color(255, 221, 102)
							: hoverMercador ? new Color(255, 248, 210) : new Color(0xE9C46A));
			g2.fill(bandeira);
			g2.setColor(new Color(7, 19, 30, 235));
			g2.setStroke(new BasicStroke(1.4f));
			g2.draw(bandeira);
			g2.drawLine((int) Math.round(x - 5), (int) Math.round(y + 6),
					(int) Math.round(x - 5), (int) Math.round(y + 9));
			if (fora) {
				g2.setColor(new Color(0xFF5A5A));
				g2.setStroke(new BasicStroke(2.0f));
				g2.drawLine((int) Math.round(x - 9), (int) Math.round(y - 9),
						(int) Math.round(x + 9), (int) Math.round(y + 9));
				g2.drawLine((int) Math.round(x + 9), (int) Math.round(y - 9),
						(int) Math.round(x - 9), (int) Math.round(y + 9));
			}
			if (selecionado) {
				desenharDestaque(g2, x, y, 12);
			}
			if (selecionado || hoverMercador) {
				String rotulo = "Mercador " + zona.id();
				g2.setFont(fonte);
				FontMetrics fm = g2.getFontMetrics();
				desenharTextoComSombra(g2, rotulo,
						(float) (x - fm.stringWidth(rotulo) / 2.0), (float) (y - 9),
						selecionado ? Color.YELLOW : Color.WHITE);
			}
		}
	}

	private boolean dentroDaZona(String zonaId, Ponto2D mundo) {
		return editor.layout().zona(zonaId)
				.map(zona -> mundo.x() >= 0 && mundo.y() >= 0
						&& mundo.x() <= editor.layout().mundoLargura()
						&& mundo.y() <= editor.layout().mundoAltura()
						&& zona.poligono().contem(mundo))
				.orElse(false);
	}

	private Path2D.Double caminhoPoligono(PoligonoIsometrico poligono) {
		Path2D.Double caminho = new Path2D.Double();
		boolean primeiro = true;
		for (Ponto2D vertice : poligono.vertices()) {
			Ponto2D tela = camera.mundoParaTela(vertice);
			if (primeiro) {
				caminho.moveTo(tela.x(), tela.y());
				primeiro = false;
			} else {
				caminho.lineTo(tela.x(), tela.y());
			}
		}
		caminho.closePath();
		return caminho;
	}

	private static void desenharDestaque(Graphics2D g2, double px, double py, double raio) {
		g2.setColor(new Color(255, 221, 102));
		g2.setStroke(new BasicStroke(2.2f));
		g2.draw(new Ellipse2D.Double(px - raio, py - raio, raio * 2.0, raio * 2.0));
	}

	private static void desenharTextoComSombra(Graphics2D g2, String texto, float x, float y, Color cor) {
		g2.setColor(new Color(0, 0, 0, 200));
		g2.drawString(texto, x + 1f, y + 1f);
		g2.setColor(cor);
		g2.drawString(texto, x, y);
	}
}
