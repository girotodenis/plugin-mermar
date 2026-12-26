package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.Catalogo;

/** Tela dedicada ao draft Pick and Pass de capitães. */
final class TelaDraft extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	private record CartaDraft(String id, String nome, String nacionalidade, String porto,
			int navegacao, int rastrear, int lideranca, int influencia, String habilidade) {
	}

	private final transient Catalogo catalogo;
	private final transient Enviador enviador;
	private final transient FonteAtualizacoesPartida fonte;
	private final transient Runnable aoConcluir;
	private transient Notificador notificador = new Notificador();
	private final JLabel titulo = new JLabel("CARD DRAFTING / PICK AND PASS", SwingConstants.LEFT);
	private final JLabel rodadas = new JLabel("", SwingConstants.LEFT);
	private final JLabel statusJogadores = new JLabel("", SwingConstants.RIGHT);
	private final JLabel feedback = new JLabel("Selecione uma carta.", SwingConstants.CENTER);
	private final JPanel maoPanel = new ListaCartas();
	private final JPanel reservaPanel = new ListaCartas();
	private final JButton confirmar = new EstiloComercioPorto.BotaoPorto(
			"CONFIRMAR E PASSAR RESTANTES", true);
	private final Map<String, CartaDraft> cartas = new LinkedHashMap<>();
	private transient Assinatura assinatura;
	private String selecionada = "";
	private boolean confirmado;
	private boolean enviando;
	private boolean jaAtiva;
	private boolean concluindo;
	private String sentido = "ESQUERDA";

	TelaDraft(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoConcluir) {
		this.catalogo = catalogo;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoConcluir = aoConcluir == null ? () -> {
		} : aoConcluir;
		setLayout(new BorderLayout(12, 12));
		setBorder(BorderFactory.createEmptyBorder(20, 26, 16, 26));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));

		JPanel cabecalho = new JPanel(new BorderLayout(10, 4));
		cabecalho.setOpaque(false);
		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 23f));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		rodadas.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		rodadas.setForeground(EstiloComercioPorto.CREME);
		statusJogadores.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		statusJogadores.setForeground(EstiloComercioPorto.OURO_CLARO);
		cabecalho.add(titulo, BorderLayout.NORTH);
		cabecalho.add(rodadas, BorderLayout.WEST);
		cabecalho.add(statusJogadores, BorderLayout.EAST);

		maoPanel.setOpaque(false);
		reservaPanel.setOpaque(false);
		JPanel esquerda = new JPanel(new BorderLayout(0, 8));
		esquerda.setOpaque(false);
		JLabel maoTitulo = titulo("SUA MÃO ATUAL");
		JScrollPane maoScroll = new JScrollPane(maoPanel);
		maoScroll.setBorder(null);
		maoScroll.setOpaque(false);
		maoScroll.getViewport().setOpaque(false);
		esquerda.add(maoTitulo, BorderLayout.NORTH);
		esquerda.add(maoScroll, BorderLayout.CENTER);

		JPanel direita = new JPanel(new BorderLayout(0, 8));
		direita.setOpaque(false);
		direita.setPreferredSize(new Dimension(300, 0));
		JLabel reservaTitulo = titulo("SUA RESERVA PESSOAL");
		JScrollPane reservaScroll = new JScrollPane(reservaPanel);
		reservaScroll.setBorder(null);
		reservaScroll.setOpaque(false);
		reservaScroll.getViewport().setOpaque(false);
		maoScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		reservaScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		maoScroll.getVerticalScrollBar().setUnitIncrement(16);
		reservaScroll.getVerticalScrollBar().setUnitIncrement(16);
		direita.add(reservaTitulo, BorderLayout.NORTH);
		direita.add(reservaScroll, BorderLayout.CENTER);

		JPanel conteudo = new JPanel(new BorderLayout(18, 0));
		conteudo.setOpaque(false);
		conteudo.add(esquerda, BorderLayout.CENTER);
		conteudo.add(direita, BorderLayout.EAST);

		confirmar.setName("confirmarDraftCapitao");
		confirmar.setPreferredSize(new Dimension(520, 48));
		confirmar.addActionListener(evento -> confirmar());
		JPanel inferior = new JPanel(new BorderLayout(8, 4));
		inferior.setOpaque(false);
		feedback.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		feedback.setForeground(EstiloComercioPorto.CREME);
		inferior.add(feedback, BorderLayout.NORTH);
		inferior.add(confirmar, BorderLayout.CENTER);

		add(cabecalho, BorderLayout.NORTH);
		add(conteudo, BorderLayout.CENTER);
		add(inferior, BorderLayout.SOUTH);
		atualizarBotoes();
	}

	private JLabel titulo(String texto) {
		JLabel label = new JLabel(texto);
		label.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		label.setForeground(EstiloComercioPorto.OURO_CLARO);
		return label;
	}

	void iniciar(ModeloPartida payload) {
		jaAtiva = false;
		concluindo = false;
		registrarOuvinte();
		atualizar(payload);
	}

	void desativar() {
		if (assinatura != null) {
			assinatura.cancelar();
		}
		assinatura = null;
	}

	void atualizar(ModeloPartida payload) {
		if (concluindo || payload == null) {
			return;
		}
		ObjetoApresentacao preparacao = payload.getObject("preparacao").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao publica = preparacao.getObject("publica").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao privada = preparacao.getObject("privada").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao draftPublico = publica.getObject("draft").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao draftPrivado = privada.getObject("draft").orElse(ObjetoApresentacao.empty());
		boolean ativo = draftPublico.getBoolean("ativo").orElse(false)
				&& draftPrivado.getBoolean("ativo").orElse(false);
		if (ativo) {
			jaAtiva = true;
			confirmado = draftPrivado.getBoolean("jaConfirmou").orElse(false);
		} else if (jaAtiva && !concluindo) {
			concluindo = true;
			aoConcluir.run();
			return;
		}
		if (!ativo) {
			return;
		}

		int rodada = inteiro(draftPublico, "rodada", 1);
		int total = inteiro(draftPublico, "totalRodadas", 1);
		sentido = draftPublico.getString("sentido").orElse("ESQUERDA");
		rodadas.setText("Rodada " + rodada + "/" + total + "  •  Sentido: "
				+ ("ESQUERDA".equalsIgnoreCase(sentido) ? "-> Esquerda" : "<- Direita"));
		ObjetoApresentacao status = draftPublico.getObject("status").orElse(ObjetoApresentacao.empty());
		StringBuilder statusTexto = new StringBuilder();
		for (String chave : status.keys()) {
			if (!statusTexto.isEmpty()) {
				statusTexto.append("  ");
			}
			statusTexto.append(chave).append(": ")
					.append(status.getString(chave).orElse("...").equals("CONFIRMADO") ? "✓" : "...");
		}
		statusJogadores.setText(statusTexto.toString());

		cartas.clear();
		List<CartaDraft> mao = lerCartas(draftPrivado.getArray("mao").orElse(ListaApresentacao.empty()));
		List<CartaDraft> reserva = lerCartas(draftPrivado.getArray("reserva").orElse(ListaApresentacao.empty()));
		for (CartaDraft carta : mao) {
			cartas.put(carta.id(), carta);
		}
		if (!selecionada.isBlank() && !cartas.containsKey(selecionada)) {
			selecionada = "";
			enviando = false;
		}
		if (confirmado) {
			enviando = false;
			selecionada = "";
		}
		reconstruirMao(mao);
		reconstruirReserva(reserva);
		if (confirmado) {
			feedback("Aguardando demais jogadores...", EstiloComercioPorto.CREME);
		} else if (enviando) {
			feedback("Enviando escolha...", EstiloComercioPorto.CREME);
		} else if (selecionada.isBlank()) {
			feedback("Selecione uma carta da mão.", EstiloComercioPorto.CREME);
		} else {
			feedback("Carta escolhida: " + cartas.get(selecionada).nome(), EstiloComercioPorto.VERDE_OK);
		}
		atualizarBotoes();
		revalidate();
		repaint();
	}

	private void reconstruirMao(List<CartaDraft> mao) {
		maoPanel.removeAll();
		if (mao.isEmpty()) {
			maoPanel.add(mensagemVazia(confirmado ? "Escolha confirmada." : "Nenhum capitão disponível."));
		}
		for (CartaDraft carta : mao) {
			CartaoCapitao card = new CartaoCapitao(carta, false);
			card.setName("draftCarta-" + carta.id());
			card.setEnabled(!confirmado && !enviando);
			card.addActionListener(evento -> {
				selecionada = carta.id();
				atualizarBotoes();
				maoPanel.repaint();
				feedback("Carta escolhida: " + carta.nome(), EstiloComercioPorto.VERDE_OK);
			});
			maoPanel.add(card);
			maoPanel.add(Box.createVerticalStrut(8));
		}
		maoPanel.revalidate();
		maoPanel.repaint();
	}

	private void reconstruirReserva(List<CartaDraft> reserva) {
		reservaPanel.removeAll();
		if (reserva.isEmpty()) {
			reservaPanel.add(mensagemVazia("Suas escolhas aparecerão aqui."));
		}
		for (CartaDraft carta : reserva) {
			reservaPanel.add(new CartaoCapitao(carta, true));
			reservaPanel.add(Box.createVerticalStrut(8));
		}
		reservaPanel.revalidate();
		reservaPanel.repaint();
	}

	private JLabel mensagemVazia(String texto) {
		JLabel label = new JLabel(texto);
		label.setForeground(EstiloComercioPorto.CREME);
		label.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
		label.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	private void confirmar() {
		if (confirmado || enviando || selecionada.isBlank()) {
			return;
		}
		enviando = true;
		atualizarBotoes();
		reconstruirMao(new ArrayList<>(cartas.values()));
		feedback("Enviando escolha...", EstiloComercioPorto.CREME);
		EventoJogo comando = new EventoJogo.EscolherCapitaoDraft(selecionada);
		Thread.ofVirtual().name("mermar-draft").start(() -> {
			try {
				if (enviador == null) {
					throw new IOException("Sem conexão para enviar a escolha");
				}
				enviador.enviar(comando);
			} catch (IOException e) {
				SwingUtilities.invokeLater(() -> {
					enviando = false;
					atualizarBotoes();
					reconstruirMao(new ArrayList<>(cartas.values()));
					feedback("Falha ao confirmar: " + e.getMessage(), EstiloComercioPorto.VERMELHO_ERRO);
				});
			}
		});
	}

	private void registrarOuvinte() {
		if (fonte == null || assinatura != null) {
			return;
		}
		assinatura = fonte.assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				SwingUtilities.invokeLater(() -> atualizar(modelo));
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				String mensagem = erro == null || erro.mensagem().isBlank() ? "Falha no draft" : erro.mensagem();
				SwingUtilities.invokeLater(() -> {
					enviando = false;
					atualizarBotoes();
					reconstruirMao(new ArrayList<>(cartas.values()));
					feedback(mensagem, EstiloComercioPorto.VERMELHO_ERRO);
				});
			}
		});
	}

	private void atualizarBotoes() {
		confirmar.setEnabled(!confirmado && !enviando && !selecionada.isBlank());
		int restantes = Math.max(0, cartas.size() - 1);
		confirmar.setText(cartas.size() <= 2 ? "CONFIRMAR ESCOLHA"
				: "CONFIRMAR E PASSAR " + restantes + " RESTANTES "
						+ ("ESQUERDA".equalsIgnoreCase(sentido) ? "→" : "←"));
	}

	private void feedback(String texto, Color cor) {
		feedback.setText(texto);
		feedback.setForeground(cor);
		if (cor != null && cor.equals(EstiloComercioPorto.VERMELHO_ERRO)) {
			notificador.erro(texto);
		}
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave, int padrao) {
		return objeto == null ? padrao : objeto.getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	private static List<CartaDraft> lerCartas(ListaApresentacao array) {
		List<CartaDraft> cartas = new ArrayList<>();
		if (array == null) {
			return cartas;
		}
		for (ValorApresentacao valor : array.values()) {
			if (valor instanceof ObjetoApresentacao carta) {
				String id = carta.getString("id").orElse("");
				if (!id.isBlank()) {
					ObjetoApresentacao pericias = carta.getObject("pericias").orElse(ObjetoApresentacao.empty());
					cartas.add(new CartaDraft(id,
							carta.getString("nome").orElse(id),
							carta.getString("nacionalidade").orElse(""),
							carta.getString("portoOrigem").orElse(""),
							inteiro(pericias, "navegacao", 0), inteiro(pericias, "rastrear", 0),
							inteiro(pericias, "lideranca", 0), inteiro(pericias, "influencia", 0),
							carta.getString("habilidadeEspecial").orElse("")));
				}
			}
		}
		return cartas;
	}

	private static final class ListaCartas extends JPanel implements Scrollable {
		private static final long serialVersionUID = 1L;

		ListaCartas() {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visivel, int orientacao, int direcao) {
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visivel, int orientacao, int direcao) {
			return Math.max(16, visivel.height - 16);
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

	private final class CartaoCapitao extends JButton {
		private static final long serialVersionUID = 1L;
		private final CartaDraft carta;
		private final boolean reserva;

		CartaoCapitao(CartaDraft carta, boolean reserva) {
			this.carta = carta;
			this.reserva = reserva;
			int altura = reserva ? 76 : 124;
			setPreferredSize(new Dimension(reserva ? 270 : 420, altura));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, altura));
			setMinimumSize(new Dimension(0, altura));
			setAlignmentX(Component.LEFT_ALIGNMENT);
			setOpaque(false);
			setContentAreaFilled(false);
			setBorderPainted(false);
			setFocusPainted(false);
			setFocusable(!reserva);
			setCursor(Cursor.getPredefinedCursor(reserva ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
			setToolTipText(carta.nome() + (carta.habilidade().isBlank() ? "" : " — " + carta.habilidade()));
			getAccessibleContext().setAccessibleName(carta.nome());
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int largura = getWidth();
				int altura = getHeight();
				boolean escolhido = !reserva && carta.id().equals(selecionada);
				EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, escolhido || hasFocus());
				int retrato = reserva ? 50 : 72;
				EstiloComercioPorto.desenharRetrato(g2, catalogo, carta.id(), carta.nome(), carta.nacionalidade(),
						12, (altura - retrato) / 2, retrato);
				int x = retrato + 24;
				int espaco = Math.max(0, largura - x - 14);
				desenharLinha(g2, carta.nome(), Font.BOLD, reserva ? 13 : 16, EstiloComercioPorto.OURO_CLARO,
						x, reserva ? 27 : 26, espaco);
				String origem = carta.nacionalidade().replace('_', ' ') + " • " + carta.porto();
				desenharLinha(g2, origem, Font.PLAIN, 11, EstiloComercioPorto.CREME,
						x, reserva ? 48 : 46, espaco);
				if (!reserva) {
					String pericias = "Navegação " + carta.navegacao() + "  •  Rastrear " + carta.rastrear()
							+ "  •  Liderança " + carta.lideranca() + "  •  Influência " + carta.influencia();
					desenharLinha(g2, pericias, Font.BOLD, 11, EstiloComercioPorto.OURO,
							x, 68, espaco);
					desenharLinha(g2, "Habilidade: " + carta.habilidade(), Font.PLAIN, 11,
							EstiloComercioPorto.CREME, x, 88, espaco);
					if (escolhido) {
						desenharLinha(g2, "✓ SELECIONADO", Font.BOLD, 11, EstiloComercioPorto.VERDE_OK,
								x, 109, espaco);
					}
				}
			} finally {
				g2.dispose();
			}
		}
	}

	private static void desenharLinha(Graphics2D g2, String texto, int estilo, int tamanho, Color cor,
			int x, int y, int largura) {
		Font fonte = EstiloComercioPorto.fonteSans(estilo, tamanho);
		g2.setFont(fonte);
		g2.setColor(cor);
		g2.drawString(EstiloComercioPorto.textoQueCabe(g2, texto, fonte, largura), x, y);
	}

	String statusRodape() {
		return "Card Drafting — escolha 1 capitão da mão e confirme a passagem.";
	}

	@Override
	protected void paintComponent(java.awt.Graphics graphics) {
		super.paintComponent(graphics);
		if (getWidth() > 0 && getHeight() > 0) {
			java.awt.Graphics2D g2 = (java.awt.Graphics2D) graphics.create();
			try {
				EstiloComercioPorto.pintarFundoMadeira(g2, getWidth(), getHeight());
			} finally {
				g2.dispose();
			}
		}
	}
}
