package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.font.TextAttribute;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.UIManager;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Aba "Demanda" do painel lateral de ações da partida: lista as zonas do mapa
 * e mostra a demanda vigente em cada porto, com o token em tamanho grande e o
 * nome da mercadoria. A lista é atualizada a partir da visão pública da
 * partida; sem partida ativa, exibe as zonas do catálogo com o estado "Sem
 * partida ativa".
 */
final class DemandasPanel extends JPanel implements Scrollable {

	private static final long serialVersionUID = 1L;

	private static final Color OURO = new Color(0x8A6418);
	private static final Color OURO_CLARO = new Color(0x7A5414);
	private static final Color TEXTO_CLARO = EstiloComercioPorto.TINTA;
	private static final Color TEXTO_SUAVE = EstiloComercioPorto.TINTA_SUAVE;
	private static final Color SELO = new Color(0x8A6418);

	static final int TOKEN_LADO = 108;
	static final int ALTURA_LINHA = 132;

	record DemandaZona(String zonaId, String zonaNome, String portoId, String portoNome, String nacionalidade,
			boolean possuiPorto, boolean partidaAtiva, boolean temDemanda, boolean revelada, boolean placeholder,
			String mercadoria, String demandaNome, String descricao) {

		DemandaZona {
			zonaId = zonaId == null ? "" : zonaId;
			zonaNome = zonaNome == null ? "" : zonaNome;
			portoId = portoId == null ? "" : portoId;
			portoNome = portoNome == null ? "" : portoNome;
			nacionalidade = nacionalidade == null ? "" : nacionalidade;
			mercadoria = mercadoria == null ? "" : mercadoria;
			demandaNome = demandaNome == null ? "" : demandaNome;
			descricao = descricao == null ? "" : descricao;
		}

		boolean oculta() {
			return temDemanda && !revelada;
		}

		boolean demandaVisivel() {
			return temDemanda && revelada && !demandaNome.isBlank();
		}
	}

	private final Catalogo catalogo;
	private final JLabel resumoLabel = new JLabel();
	private final JPanel lista = new JPanel();
	private List<DemandaZona> linhas = List.of();

	DemandasPanel(Catalogo catalogo) {
		this.catalogo = Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		setLayout(new BorderLayout(0, 10));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

		PaletaTela paleta = PaletaTela.atual();
		JPanel topo = new JPanel();
		topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
		topo.setOpaque(false);
		JLabel tituloLabel = new JLabel("Demanda");
		tituloLabel.setFont(fonteSerif(Font.BOLD, 20f));
		tituloLabel.setForeground(paleta.texto());
		tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		resumoLabel.setFont(fonteBase(Font.PLAIN, 11.5f));
		resumoLabel.setForeground(paleta.suave());
		resumoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		topo.add(tituloLabel);
		topo.add(Box.createVerticalStrut(2));
		topo.add(resumoLabel);
		add(topo, BorderLayout.NORTH);

		lista.setOpaque(false);
		lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
		add(lista, BorderLayout.CENTER);
		atualizar(null);
	}

	/** Atualiza a lista com o último payload de partida (pode ser {@code null}). */
	void atualizar(ObjetoApresentacao payloadPartida) {
		linhas = montarLinhas(payloadPartida);
		lista.removeAll();
		for (int i = 0; i < linhas.size(); i++) {
			LinhaDemanda linha = new LinhaDemanda(linhas.get(i));
			linha.setAlignmentX(Component.LEFT_ALIGNMENT);
			lista.add(linha);
			if (i + 1 < linhas.size()) {
				lista.add(Box.createVerticalStrut(10));
			}
		}
		atualizarResumo();
		revalidate();
		repaint();
	}

	private void atualizarResumo() {
		int total = linhas.size();
		boolean ativa = linhas.stream().anyMatch(DemandaZona::partidaAtiva);
		if (!ativa) {
			resumoLabel.setText(total + " zonas · nenhuma partida ativa");
			return;
		}
		int portos = (int) linhas.stream().filter(DemandaZona::possuiPorto).count();
		int visiveis = (int) linhas.stream().filter(DemandaZona::demandaVisivel).count();
		int ocultas = (int) linhas.stream().filter(DemandaZona::oculta).count();
		StringBuilder texto = new StringBuilder();
		texto.append(total).append(" zonas · ").append(portos).append(" portos · ")
				.append(visiveis).append(visiveis == 1 ? " demanda vigente" : " demandas vigentes");
		if (ocultas > 0) {
			texto.append(" · ").append(ocultas).append(ocultas == 1 ? " oculta" : " ocultas");
		}
		resumoLabel.setText(texto.toString());
	}

	int totalLinhas() {
		return linhas.size();
	}

	List<String> idsZonas() {
		return linhas.stream().map(DemandaZona::zonaId).toList();
	}

	String textoResumo() {
		return resumoLabel.getText();
	}

	DemandaZona linha(String zonaId) {
		if (zonaId == null) {
			return null;
		}
		return linhas.stream().filter(l -> l.zonaId().equals(zonaId)).findFirst().orElse(null);
	}

	private List<DemandaZona> montarLinhas(ObjetoApresentacao payloadPartida) {
		ObjetoApresentacao payload = payloadPartida == null ? ObjetoApresentacao.empty() : payloadPartida;
		ObjetoApresentacao publica = payload.getObject("visaoPublica").orElse(payload);
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		String estado = payload.getString("estado").or(() -> publica.getString("estado")).orElse("");
		boolean partidaAtiva = !payload.isEmpty() && !"ENCERRADA".equalsIgnoreCase(estado);
		ListaApresentacao zonasArray = mesa.getArray("zonas").orElse(publica.getArray("zonas").orElse(ListaApresentacao.empty()));
		ListaApresentacao portosArray = mesa.getArray("portos").orElse(publica.getArray("portos").orElse(ListaApresentacao.empty()));
		if (!partidaAtiva || zonasArray.isEmpty()) {
			return linhasDoCatalogo();
		}
		Map<String, ObjetoApresentacao> portoPorZona = new LinkedHashMap<>();
		for (ValorApresentacao valor : portosArray.values()) {
			if (valor instanceof ObjetoApresentacao porto) {
				String zonaId = porto.getString("zona").orElse("");
				if (!zonaId.isBlank()) {
					portoPorZona.put(zonaId, porto);
				}
			}
		}
		List<DemandaZona> resultado = new ArrayList<>();
		for (ValorApresentacao valorZona : zonasArray.values()) {
			if (!(valorZona instanceof ObjetoApresentacao zona)) {
				continue;
			}
			resultado.add(linhaDaZonaPublica(zona, portoPorZona.get(zona.getString("id").orElse(""))));
		}
		return List.copyOf(resultado);
	}

	private DemandaZona linhaDaZonaPublica(ObjetoApresentacao zona, ObjetoApresentacao porto) {
		String zonaId = zona.getString("id").orElse("");
		ZonaMapa zonaCatalogo = zonaDoCatalogo(zonaId);
		String zonaNome = limparNome(zona.getString("nome").orElse(zonaCatalogo == null ? zonaId : zonaCatalogo.nome()));
		String portoId = porto == null ? portoIdDoCatalogo(zonaId)
				: porto.getString("id").orElse(portoIdDoCatalogo(zonaId));
		String portoNome = limparNome(porto == null ? nomePortoCatalogo(zonaCatalogo)
				: porto.getString("nome").orElse(porto.getString("id").orElse(portoId)));
		String nacionalidade = zona.getString("nacionalidade").orElse("");
		if (nacionalidade.isBlank() && porto != null) {
			nacionalidade = porto.getString("nacionalidade").orElse("");
		}
		if (nacionalidade.isBlank() && zonaCatalogo != null) {
			nacionalidade = zonaCatalogo.nacao().name();
		}
		boolean possuiPorto = zona.getBoolean("possuiPorto").orElse(porto != null || !portoId.isBlank());
		if (!possuiPorto || porto == null) {
			return new DemandaZona(zonaId, zonaNome, portoId, portoNome, nacionalidade, possuiPorto, true, false,
					false, false, "", "", "");
		}
		ObjetoApresentacao demanda = porto.getObject("demanda").orElse(ObjetoApresentacao.empty());
		String mercadoria = demanda.getString("mercadoria").orElse("");
		String descricao = demanda.getString("descricao").orElse("");
		String idDemanda = demanda.getString("id").orElse("");
		boolean temDados = !mercadoria.isBlank() || !descricao.isBlank() || !idDemanda.isBlank();
		boolean revelada = demanda.getBoolean("revelada").orElse(false)
				&& !demanda.getBoolean("viradaParaBaixo").orElse(false);
		boolean oculta = !revelada && demanda.getBoolean("viradaParaBaixo").orElse(false);
		boolean temDemanda = (revelada && temDados) || oculta;
		boolean placeholder = demanda.getBoolean("placeholder").orElse(false);
		String nome = "";
		if (revelada && temDados) {
			if (!mercadoria.isBlank()) {
				nome = TokensCarga.nome(mercadoria);
			} else if (!descricao.isBlank()) {
				nome = descricao;
			} else {
				nome = idDemanda;
			}
		}
		String detalhe = descricao;
		if (detalhe.isBlank() && !nome.isBlank()) {
			detalhe = "Demanda de " + nome.toLowerCase(Locale.ROOT);
		}
		return new DemandaZona(zonaId, zonaNome, portoId, portoNome, nacionalidade, true, true, temDemanda, revelada,
				placeholder, mercadoria, nome, detalhe);
	}

	private List<DemandaZona> linhasDoCatalogo() {
		MapaCatalogo mapa = catalogo.mapa();
		List<DemandaZona> resultado = new ArrayList<>();
		if (mapa == null) {
			return List.of();
		}
		Map<String, String> portoIdPorZona = new LinkedHashMap<>();
		for (Map.Entry<String, ZonaMapa> entrada : mapa.portosPorId().entrySet()) {
			portoIdPorZona.put(entrada.getValue().id(), entrada.getKey());
		}
		for (ZonaMapa zona : mapa.zonas()) {
			String portoId = portoIdPorZona.getOrDefault(zona.id(), "");
			String portoNome = zona.possuiPorto() ? nomePortoCatalogo(zona) : "";
			resultado.add(new DemandaZona(zona.id(), zona.nome(), portoId, portoNome,
					zona.nacao().name(), zona.possuiPorto(), false, false, false, false, "", "", ""));
		}
		return List.copyOf(resultado);
	}

	private ZonaMapa zonaDoCatalogo(String zonaId) {
		if (catalogo.mapa() == null || zonaId == null || zonaId.isBlank()) {
			return null;
		}
		return catalogo.mapa().zona(zonaId).orElse(null);
	}

	private String portoIdDoCatalogo(String zonaId) {
		MapaCatalogo mapa = catalogo.mapa();
		if (mapa == null) {
			return "";
		}
		for (Map.Entry<String, ZonaMapa> entrada : mapa.portosPorId().entrySet()) {
			if (entrada.getValue().id().equals(zonaId)) {
				return entrada.getKey();
			}
		}
		return "";
	}

	private static String nomePortoCatalogo(ZonaMapa zona) {
		if (zona == null || !zona.possuiPorto()) {
			return "";
		}
		return limparNome(zona.porto().isBlank() ? zona.nome() : zona.porto());
	}

	private static String limparNome(String valor) {
		if (valor == null) {
			return "";
		}
		return valor.replace("\\n", " ").replaceAll("\\s+", " ").trim();
	}

	@Override
	public Dimension getPreferredScrollableViewportSize() {
		return getPreferredSize();
	}

	@Override
	public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
		return 16;
	}

	@Override
	public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
		return 96;
	}

	@Override
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight() {
		return false;
	}

	private final class LinhaDemanda extends JPanel {

		private static final long serialVersionUID = 1L;

		private final DemandaZona dado;

		LinhaDemanda(DemandaZona dado) {
			this.dado = dado;
			setOpaque(false);
			setLayout(new BorderLayout(20, 0));
			setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
			setPreferredSize(new Dimension(420, ALTURA_LINHA));
			setMinimumSize(new Dimension(360, ALTURA_LINHA));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTURA_LINHA));

			JPanel identidade = new JPanel();
			identidade.setLayout(new BoxLayout(identidade, BoxLayout.Y_AXIS));
			identidade.setOpaque(false);
			identidade.setPreferredSize(new Dimension(230, 90));
			identidade.add(Box.createVerticalGlue());

			String rotuloZona = dado.zonaId().toUpperCase(Locale.ROOT)
					+ (dado.possuiPorto() ? " · PORTO " + dado.portoId().toUpperCase(Locale.ROOT) : " · SEM PORTO");
			JLabel idLabel = new JLabel(rotuloZona);
			idLabel.setFont(fonteComEspacamento(Font.BOLD, 9f, 0.08f));
			idLabel.setForeground(OURO);
			idLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			JLabel nomeZona = new JLabel(dado.zonaNome());
			nomeZona.setFont(fonteSerif(Font.BOLD, 18f));
			nomeZona.setForeground(TEXTO_CLARO);
			nomeZona.setAlignmentX(Component.LEFT_ALIGNMENT);
			JLabel detalheZona = new JLabel(textoZonaSecundario());
			detalheZona.setFont(fonteBase(Font.PLAIN, 10.5f));
			detalheZona.setForeground(TEXTO_SUAVE);
			detalheZona.setAlignmentX(Component.LEFT_ALIGNMENT);
			identidade.add(idLabel);
			identidade.add(Box.createVerticalStrut(3));
			identidade.add(nomeZona);
			identidade.add(Box.createVerticalStrut(2));
			identidade.add(detalheZona);
			identidade.add(Box.createVerticalGlue());
			add(identidade, BorderLayout.WEST);

			JPanel demandaArea = new JPanel(new BorderLayout(14, 0));
			demandaArea.setOpaque(false);
			TokenDemandaView token = new TokenDemandaView(dado);
			token.setAlignmentY(Component.CENTER_ALIGNMENT);
			demandaArea.add(token, BorderLayout.WEST);

			JPanel textos = new JPanel();
			textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
			textos.setOpaque(false);
			textos.add(Box.createVerticalGlue());
			boolean visivel = dado.demandaVisivel();
			JLabel principal = new JLabel(visivel ? dado.demandaNome() : textoPrincipalSemDemanda());
			if (visivel) {
				principal.setFont(fonteSerif(Font.BOLD, 22f));
				principal.setForeground(OURO_CLARO);
			} else {
				principal.setFont(fonteBase(Font.BOLD, 13f));
				principal.setForeground(TEXTO_SUAVE);
			}
			principal.setAlignmentX(Component.LEFT_ALIGNMENT);
			textos.add(principal);
			String subtitulo = textoSubTituloDemanda();
			if (!subtitulo.isBlank()) {
				textos.add(Box.createVerticalStrut(2));
				JLabel sub = new JLabel(subtitulo);
				sub.setFont(fonteBase(Font.PLAIN, 11f));
				sub.setForeground(TEXTO_SUAVE);
				sub.setAlignmentX(Component.LEFT_ALIGNMENT);
				textos.add(sub);
			}
			if (visivel && dado.placeholder()) {
				textos.add(Box.createVerticalStrut(4));
				JLabel selo = new JLabel("PROVISÓRIO — mercadoria em conferência");
				selo.setFont(fonteComEspacamento(Font.BOLD, 8f, 0.06f));
				selo.setForeground(SELO);
				selo.setAlignmentX(Component.LEFT_ALIGNMENT);
				textos.add(selo);
			}
			textos.add(Box.createVerticalGlue());
			demandaArea.add(textos, BorderLayout.CENTER);
			add(demandaArea, BorderLayout.CENTER);
		}

		private String textoZonaSecundario() {
			if (!dado.possuiPorto()) {
				return "Zona sem porto";
			}
			String nacao = rotuloNacionalidade(dado.nacionalidade());
			StringBuilder texto = new StringBuilder("Porto: ").append(dado.portoNome());
			if (!nacao.isBlank()) {
				texto.append(" · ").append(nacao);
			}
			return texto.toString();
		}

		private String textoPrincipalSemDemanda() {
			if (!dado.partidaAtiva()) {
				return "Sem partida ativa";
			}
			if (!dado.possuiPorto()) {
				return "Zona sem porto";
			}
			if (dado.oculta()) {
				return "Demanda oculta";
			}
			return "Sem demanda disponível";
		}

		private String textoSubTituloDemanda() {
			if (!dado.partidaAtiva()) {
				return "Inicie uma partida para consultar a demanda vigente de cada zona.";
			}
			if (!dado.possuiPorto()) {
				return "Esta zona não possui porto nem token de demanda.";
			}
			if (dado.oculta()) {
				return "Token de demanda virado para baixo.";
			}
			if (!dado.temDemanda()) {
				return "Ficha de demanda ausente, já usada ou reserva vazia.";
			}
			return dado.descricao();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			if (w > 0 && h > 0) {
				EstiloComercioPorto.pintarCartaoPergaminho(g2, w, h);
			}
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static final class TokenDemandaView extends JComponent {

		private static final long serialVersionUID = 1L;

		private final DemandaZona dado;

		TokenDemandaView(DemandaZona dado) {
			this.dado = dado;
			Dimension lado = new Dimension(TOKEN_LADO, TOKEN_LADO);
			setPreferredSize(lado);
			setMinimumSize(lado);
			setMaximumSize(lado);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int lado = Math.min(getWidth(), getHeight());
			if (lado <= 0) {
				g2.dispose();
				return;
			}
			int cx = getWidth() / 2;
			int cy = getHeight() / 2;
			int raio = lado / 2 - 3;
			g2.setColor(new Color(0, 0, 0, 70));
			g2.fill(new Ellipse2D.Float(cx - raio + 2, cy - raio + 3, raio * 2, raio * 2));
			if (dado.demandaVisivel()) {
				BufferedImage token = dado.mercadoria().isBlank() ? null : ArtesMermar.tokenCarga(dado.mercadoria());
				if (token != null) {
					g2.setColor(new Color(0x0B2431));
					g2.fill(new Ellipse2D.Float(cx - raio, cy - raio, raio * 2, raio * 2));
					g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
							RenderingHints.VALUE_INTERPOLATION_BILINEAR);
					g2.drawImage(token, cx - raio, cy - raio, raio * 2, raio * 2, null);
					g2.setColor(new Color(OURO.getRed(), OURO.getGreen(), OURO.getBlue(), 170));
					g2.setStroke(new BasicStroke(1.4f));
					g2.draw(new Ellipse2D.Float(cx - raio, cy - raio, raio * 2, raio * 2));
				} else {
					desenharTokenReserva(g2, cx, cy, raio, dado.demandaNome());
				}
			} else if (dado.partidaAtiva() && dado.possuiPorto() && dado.oculta()) {
				desenharTokenVirado(g2, cx, cy, raio);
			} else {
				desenharTokenVazio(g2, cx, cy, raio);
			}
			g2.dispose();
		}

		private static void desenharTokenReserva(Graphics2D g2, int cx, int cy, int raio, String nome) {
			g2.setColor(new Color(0x5A3B1E));
			g2.fill(new Ellipse2D.Float(cx - raio, cy - raio, raio * 2, raio * 2));
			int interno = raio - 5;
			g2.setColor(new Color(0xE7D6B4));
			g2.fill(new Ellipse2D.Float(cx - interno, cy - interno, interno * 2, interno * 2));
			g2.setColor(new Color(0xB7914E));
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(new Ellipse2D.Float(cx - interno, cy - interno, interno * 2, interno * 2));
			g2.draw(new Ellipse2D.Float(cx - raio + 2, cy - raio + 2, (raio - 2) * 2, (raio - 2) * 2));
			String iniciais = iniciais(nome);
			g2.setFont(fonteSerif(Font.BOLD, Math.max(16f, raio * 0.62f)));
			g2.setColor(new Color(0x4A2C18));
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(iniciais, cx - fm.stringWidth(iniciais) / 2f,
					cy + (fm.getAscent() - fm.getDescent()) / 2f);
		}

		private static void desenharTokenVirado(Graphics2D g2, int cx, int cy, int raio) {
			g2.setColor(new Color(0x4A321A));
			g2.fill(new Ellipse2D.Float(cx - raio, cy - raio, raio * 2, raio * 2));
			g2.setColor(new Color(0xC9975B));
			g2.setStroke(new BasicStroke(2f));
			g2.draw(new Ellipse2D.Float(cx - raio, cy - raio, raio * 2, raio * 2));
			int interno = raio * 7 / 10;
			g2.draw(new Ellipse2D.Float(cx - interno, cy - interno, interno * 2, interno * 2));
			g2.setFont(fonteSerif(Font.BOLD, raio * 0.95f));
			g2.setColor(new Color(0xF2D08A));
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString("?", cx - fm.stringWidth("?") / 2f, cy + (fm.getAscent() - fm.getDescent()) / 2f);
		}

		private static void desenharTokenVazio(Graphics2D g2, int cx, int cy, int raio) {
			g2.setColor(new Color(7, 24, 34, 190));
			g2.fill(new Ellipse2D.Float(cx - raio, cy - raio, raio * 2, raio * 2));
			g2.setColor(new Color(OURO.getRed(), OURO.getGreen(), OURO.getBlue(), 120));
			g2.setStroke(new BasicStroke(1.5f));
			g2.draw(new Ellipse2D.Float(cx - raio, cy - raio, raio * 2, raio * 2));
			int interno = raio * 3 / 4;
			g2.draw(new Ellipse2D.Float(cx - interno, cy - interno, interno * 2, interno * 2));
			g2.setFont(fonteSerif(Font.BOLD, raio * 0.85f));
			g2.setColor(new Color(0x6F8B94));
			FontMetrics fm = g2.getFontMetrics();
			String traco = "—";
			g2.drawString(traco, cx - fm.stringWidth(traco) / 2f,
					cy + (fm.getAscent() - fm.getDescent()) / 2f);
		}

		private static String iniciais(String nome) {
			String limpo = nome == null ? "" : nome.trim();
			if (limpo.isEmpty()) {
				return "?";
			}
			String[] partes = limpo.split("\\s+");
			if (partes.length >= 2) {
				return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase(Locale.ROOT);
			}
			return limpo.substring(0, Math.min(2, limpo.length())).toUpperCase(Locale.ROOT);
		}
	}

	private static String rotuloNacionalidade(String nacionalidade) {
		if (nacionalidade == null || nacionalidade.isBlank()) {
			return "";
		}
		String chave = normalizar(nacionalidade).toUpperCase(Locale.ROOT);
		return switch (chave) {
			case "ESPANHA" -> "Espanha";
			case "INGLATERRA" -> "Inglaterra";
			case "FRANCA" -> "França";
			case "HOLANDA" -> "Holanda";
			case "DESCONHECIDA" -> "";
			default -> nacionalidade;
		};
	}

	private static String normalizar(String valor) {
		if (valor == null) {
			return "";
		}
		String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return semAcento.trim().toLowerCase(Locale.ROOT);
	}

	private record PaletaTela(Color base, Color texto, Color suave) {

		static PaletaTela atual() {
			return new PaletaTela(EstiloComercioPorto.PERGAMINHO, EstiloComercioPorto.OURO_CLARO,
					new Color(0xD8C9A8));
		}
	}

	private static Font fonteSerif(int estilo, float tamanho) {
		return new Font(Font.SERIF, estilo, 12).deriveFont(estilo, tamanho);
	}

	private static Font fonteBase(int estilo, float tamanho) {
		Font base = UIManager.getFont("Label.font");
		if (base == null) {
			base = new Font(Font.SANS_SERIF, estilo, Math.round(tamanho));
		}
		return base.deriveFont(estilo, tamanho);
	}

	private static Font fonteComEspacamento(int estilo, float tamanho, float tracking) {
		Map<TextAttribute, Object> atributos = new java.util.HashMap<>();
		atributos.put(TextAttribute.TRACKING, tracking);
		return fonteBase(estilo, tamanho).deriveFont(atributos);
	}
}
