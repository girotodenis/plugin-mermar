package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

/**
 * Tela do modo teste para escolher manualmente a carta de evento da rodada.
 * Lista apenas os eventos ainda não utilizados, enviados pelo servidor.
 */
final class TelaSelecaoEvento extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	private static final int ALTURA_CARTAO_EVENTO = 142;

	private record EventoItem(String id, String nome, String texto, String efeitoCodigo,
			boolean efeitoConfirmado, boolean placeholder, String momento) {

		String titulo() {
			return nome == null || nome.isBlank() || nome.equals(id) ? id : id + " — " + nome;
		}
	}

	private final transient Enviador enviador;
	private final transient Runnable aoConcluir;
	private transient Notificador notificador = new Notificador();
	private final JLabel titulo = new JLabel("SELEÇÃO DE EVENTO — MODO TESTE", SwingConstants.LEFT);
	private final JLabel subtitulo = new JLabel("Escolha a carta de evento da rodada", SwingConstants.LEFT);
	private final JLabel instante = new JLabel("", SwingConstants.RIGHT);
	private final JLabel secaoLabel = new JLabel("EVENTOS DISPONÍVEIS (ESCOLHA 1)", SwingConstants.LEFT);
	private final JLabel feedback = new JLabel("Selecione uma carta de evento não utilizada.",
			SwingConstants.LEFT);
	private final PainelCartoes lista = new PainelCartoes();
	private final EstiloComercioPorto.BotaoPorto confirmar = new EstiloComercioPorto.BotaoPorto(
			"CONFIRMAR EVENTO", true);
	private final Map<String, EventoItem> opcoes = new LinkedHashMap<>();
	private final Map<String, CartaoEvento> cartoes = new LinkedHashMap<>();
	private String selecionado = "";
	private String responsavel = "";
	private String meuId = "";
	private int rodada;
	private boolean jaPendente;
	private boolean enviando;
	private boolean concluindo;

	TelaSelecaoEvento(Enviador enviador, Runnable aoConcluir) {
		this.enviador = enviador;
		this.aoConcluir = aoConcluir == null ? () -> {
		} : aoConcluir;
		setLayout(new BorderLayout(0, 10));
		setBorder(BorderFactory.createEmptyBorder(20, 26, 14, 26));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 620));

		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 23f));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		subtitulo.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		subtitulo.setForeground(EstiloComercioPorto.CREME);
		instante.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11.5f));
		instante.setForeground(EstiloComercioPorto.OURO_CLARO);

		JPanel linhaSuperior = new JPanel(new BorderLayout(12, 0));
		linhaSuperior.setOpaque(false);
		linhaSuperior.add(titulo, BorderLayout.WEST);
		linhaSuperior.add(instante, BorderLayout.EAST);
		JPanel cabecalho = new JPanel(new BorderLayout(0, 4));
		cabecalho.setOpaque(false);
		cabecalho.add(linhaSuperior, BorderLayout.NORTH);
		cabecalho.add(subtitulo, BorderLayout.SOUTH);

		secaoLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		secaoLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		lista.setOpaque(false);
		JScrollPane scroll = new JScrollPane(lista);
		scroll.setBorder(null);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		JPanel painelLista = new JPanel(new BorderLayout(0, 6));
		painelLista.setOpaque(false);
		painelLista.add(secaoLabel, BorderLayout.NORTH);
		painelLista.add(scroll, BorderLayout.CENTER);

		feedback.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11.5f));
		feedback.setForeground(EstiloComercioPorto.CREME);
		confirmar.setName("confirmarEvento");
		confirmar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
		confirmar.setPreferredSize(new Dimension(480, 48));
		confirmar.setToolTipText("Confirma a carta de evento escolhida para a rodada");
		confirmar.addActionListener(evento -> confirmarEscolha());
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
		botoes.setOpaque(false);
		botoes.add(confirmar);
		JPanel rodape = new JPanel(new BorderLayout(0, 2));
		rodape.setOpaque(false);
		rodape.add(feedback, BorderLayout.NORTH);
		rodape.add(botoes, BorderLayout.CENTER);

		add(cabecalho, BorderLayout.NORTH);
		add(painelLista, BorderLayout.CENTER);
		add(rodape, BorderLayout.SOUTH);
		atualizarBotoes();
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		try {
			if (getWidth() > 0 && getHeight() > 0) {
				EstiloComercioPorto.pintarFundoMadeira(g2, getWidth(), getHeight());
			}
		} finally {
			g2.dispose();
		}
	}

	void iniciar(ModeloPartida payload) {
		jaPendente = false;
		concluindo = false;
		selecionado = "";
		atualizar(payload);
	}

	void atualizar(ModeloPartida payload) {
		if (concluindo) {
			return;
		}
		ObjetoApresentacao publica = payload == null ? ObjetoApresentacao.empty()
				: payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao selecao = publica.getObject("selecaoEvento").orElse(null);
		boolean pendente = selecao != null && selecao.getBoolean("pendente").orElse(false);
		if (!pendente) {
			if (jaPendente) {
				concluindo = true;
				aoConcluir.run();
			}
			return;
		}
		jaPendente = true;
		responsavel = selecao.getString("responsavel").orElse("");
		rodada = selecao.getNumber("rodada").map(numero -> numero.intValue()).orElse(0);
		meuId = payload == null ? "" : payload.getObject("visaoPrivada")
				.flatMap(privada -> privada.getString("jogador")).orElse("");
		instante.setText("Rodada " + rodada + (responsavel.isBlank() ? "" : " · responsável: " + responsavel));
		Map<String, EventoItem> novas = new LinkedHashMap<>();
		for (ValorApresentacao valor : selecao.getArray("opcoes").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao opcao) {
				String id = opcao.getString("id").orElse("");
				if (!id.isBlank()) {
					novas.put(id, new EventoItem(id,
							opcao.getString("nome").orElse(""),
							opcao.getString("texto").orElse(""),
							opcao.getString("efeitoCodigo").orElse(""),
							opcao.getBoolean("efeitoConfirmado").orElse(false),
							opcao.getBoolean("placeholder").orElse(false),
							opcao.getString("momento").orElse("")));
				}
			}
		}
		if (!novas.containsKey(selecionado)) {
			selecionado = "";
		}
		boolean mudou = !novas.equals(opcoes);
		opcoes.clear();
		opcoes.putAll(novas);
		if (mudou) {
			reconstruirCartoes();
		}
		boolean podeEscolher = podeEscolher();
		if (!podeEscolher) {
			feedback.setText("Aguardando o anfitrião escolher o evento da rodada.");
		} else if (selecionado.isBlank()) {
			feedback.setText(opcoes.isEmpty() ? "Nenhum evento disponível."
					: "Selecione uma carta de evento não utilizada.");
		} else {
			feedback.setText("Evento selecionado: " + selecionado);
		}
		atualizarBotoes();
		revalidate();
		repaint();
	}

	private boolean podeEscolher() {
		return responsavel.isBlank() || meuId.isBlank() || meuId.equals(responsavel);
	}

	private void reconstruirCartoes() {
		lista.removeAll();
		cartoes.clear();
		for (EventoItem item : opcoes.values()) {
			CartaoEvento cartao = new CartaoEvento(item);
			cartao.setAlignmentX(Component.LEFT_ALIGNMENT);
			cartao.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTURA_CARTAO_EVENTO));
			cartao.setPreferredSize(new Dimension(620, ALTURA_CARTAO_EVENTO));
			cartao.setSelecionado(item.id().equals(selecionado));
			cartoes.put(item.id(), cartao);
			lista.add(cartao);
			lista.add(Box.createVerticalStrut(10));
		}
		if (opcoes.isEmpty()) {
			JLabel vazio = new JLabel("Nenhuma carta de evento disponível para seleção.");
			vazio.setForeground(EstiloComercioPorto.CREME);
			vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
			lista.add(vazio);
		}
		lista.revalidate();
		lista.repaint();
	}

	void selecionarEvento(String id) {
		if (enviando || !podeEscolher() || id == null || !opcoes.containsKey(id)) {
			return;
		}
		selecionado = id;
		feedback.setText("Evento selecionado: " + id);
		atualizarBotoes();
	}

	private void atualizarBotoes() {
		boolean podeEscolher = podeEscolher();
		for (Map.Entry<String, CartaoEvento> entrada : cartoes.entrySet()) {
			entrada.getValue().setSelecionado(entrada.getKey().equals(selecionado));
		}
		confirmar.setEnabled(!enviando && podeEscolher && !selecionado.isBlank());
	}

	private void confirmarEscolha() {
		if (enviando || selecionado.isBlank() || enviador == null) {
			return;
		}
		String escolhido = selecionado;
		enviando = true;
		feedback.setText("Enviando escolha do evento " + escolhido + "...");
		atualizarBotoes();
		try {
			enviador.enviar(new EventoJogo.EscolherEvento(escolhido));
		} catch (IOException | RuntimeException e) {
			enviando = false;
			String mensagem = e.getMessage() == null || e.getMessage().isBlank()
					? e.getClass().getSimpleName() : e.getMessage();
			feedback.setText("Falha ao enviar: " + mensagem);
			notificador.erro("Falha ao enviar: " + mensagem);
			atualizarBotoes();
		}
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	String statusRodape() {
		return rodada > 0 ? "Seleção de evento (modo teste) — rodada " + rodada
				: "Seleção de evento (modo teste)";
	}

	List<String> idsCartoes() {
		return new ArrayList<>(opcoes.keySet());
	}

	String selecionado() {
		return selecionado;
	}

	private static final class PainelCartoes extends JPanel implements Scrollable {

		private static final long serialVersionUID = 1L;

		PainelCartoes() {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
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
			return ALTURA_CARTAO_EVENTO;
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}
	}

	private final class CartaoEvento extends JPanel {

		private static final long serialVersionUID = 1L;
		private final EventoItem item;
		private boolean selecionado;

		CartaoEvento(EventoItem item) {
			this.item = item;
			setOpaque(false);
			setName("evento-" + item.id());
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText(item.titulo() + (item.texto().isBlank() ? "" : "\n" + item.texto()));
			addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent evento) {
					selecionarEvento(item.id());
				}
			});
		}

		EventoItem item() {
			return item;
		}

		void setSelecionado(boolean novo) {
			if (selecionado != novo) {
				selecionado = novo;
				repaint();
			}
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				if (w <= 0 || h <= 0) {
					return;
				}
				EstiloComercioPorto.pintarCartaoEscuro(g2, w, h, selecionado);
				int margem = 14;
				int arteLargura = 104;
				int arteAltura = Math.max(40, h - 20);
				desenharArteEvento(g2, margem, (h - arteAltura) / 2, arteLargura, arteAltura);
				int textoX = margem + arteLargura + 14;
				int badgeLargura = selecionado ? 112 : 0;
				int larguraTexto = Math.max(80, w - textoX - margem - badgeLargura);

				Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 15f);
				g2.setFont(fonteTitulo);
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, item.titulo(), fonteTitulo,
						larguraTexto), textoX, 26);

				StringBuilder meta = new StringBuilder("Evento");
				if (!item.efeitoCodigo().isBlank()) {
					meta.append(" • Efeito: ").append(item.efeitoCodigo());
				}
				if (!item.momento().isBlank()) {
					meta.append(" • Momento: ").append(item.momento());
				}
				if (item.placeholder()) {
					meta.append(" • PLACEHOLDER");
				} else if (item.efeitoConfirmado()) {
					meta.append(" • confirmado");
				}
				Font fonteMeta = EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f);
				g2.setFont(fonteMeta);
				g2.setColor(EstiloComercioPorto.OURO);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, meta.toString(), fonteMeta,
						larguraTexto), textoX, 46);

				if (!item.texto().isBlank()) {
					Font fonteTexto = EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f);
					g2.setFont(fonteTexto);
					g2.setColor(EstiloComercioPorto.CREME);
					int y = 66;
					for (String linha : DesenhoRelatorio.quebrarTexto(g2, item.texto(), larguraTexto)) {
						if (y > h - 12) {
							break;
						}
						g2.drawString(linha, textoX, y);
						y += 15;
					}
				}
				if (selecionado) {
					desenharSelo(g2, w - 112 - 14, 12, 112, 22, "SELECIONADO");
				}
			} finally {
				g2.dispose();
			}
		}
	}

	private void desenharArteEvento(Graphics2D g2, int x, int y, int largura, int altura) {
		RoundRectangle2D moldura = new RoundRectangle2D.Double(x, y, largura, altura, 10, 10);
		BufferedImage arte = ArtesMermar.arteCarta("evento");
		Graphics2D ga = (Graphics2D) g2.create();
		try {
			if (arte != null) {
				ga.setClip(moldura);
				double escala = Math.max(largura / (double) arte.getWidth(),
						altura / (double) arte.getHeight());
				int lw = (int) Math.ceil(arte.getWidth() * escala);
				int lh = (int) Math.ceil(arte.getHeight() * escala);
				ga.drawImage(arte, x + (largura - lw) / 2, y + (altura - lh) / 2, lw, lh, null);
				ga.setClip(null);
			} else {
				ga.setColor(EstiloComercioPorto.CARTAO_ESCURO_CLARO);
				ga.fill(moldura);
			}
		} finally {
			ga.dispose();
		}
		g2.setColor(new Color(0x8A6A34));
		g2.setStroke(new BasicStroke(1.4f));
		g2.draw(moldura);
	}

	private static void desenharSelo(Graphics2D g2, int x, int y, int largura, int altura, String texto) {
		RoundRectangle2D selo = new RoundRectangle2D.Double(x, y, largura, altura, 10, 10);
		g2.setPaint(new GradientPaint(x, y, new Color(0xF7DC8E), x, y + altura,
				new Color(0xB9862B)));
		g2.fill(selo);
		g2.setColor(new Color(0xFFEDB8));
		g2.setStroke(new BasicStroke(1.2f));
		g2.draw(selo);
		Font fonte = EstiloComercioPorto.fonte(Font.BOLD, 10f);
		g2.setFont(fonte);
		g2.setColor(new Color(0x2A1808));
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(texto, x + (largura - fm.stringWidth(texto)) / 2,
				y + (altura - fm.getHeight()) / 2 + fm.getAscent());
	}
}
