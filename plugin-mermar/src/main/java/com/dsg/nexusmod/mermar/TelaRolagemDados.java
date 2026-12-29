package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;

final class TelaRolagemDados extends JPanel {

	private static final long serialVersionUID = 1L;

	record DadoResultado(String face, boolean sucesso, int valorNumerico) {
	}

	private final JLabel tituloLabel = new JLabel("ROLAGEM DE DADOS", SwingConstants.CENTER);
	private final JLabel contextoLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel statusLabel = new JLabel("Clique em Rolar Dados", SwingConstants.CENTER);
	private final JButton botaoRolar = new JButton("Rolar Dados");
	private final JButton botaoContinuar = new JButton("Ver Resultado");
	private final PainelDados painelDados = new PainelDados();
	private final Random random = new Random();
	private final List<Timer> timersAutomaticos = new ArrayList<>();
	private List<DadoResultado> dadosReais = List.of();
	private boolean resultadoExibido;
	private boolean transicaoExecutada;
	private Runnable acaoContinuar;

	TelaRolagemDados(ObjetoApresentacao teste, String contexto) {
		setLayout(new BorderLayout());
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 640));
		setName("telaRolagemDados");

		JPanel cabecalho = new JPanel(new BorderLayout());
		cabecalho.setOpaque(false);
		cabecalho.setBorder(BorderFactory.createEmptyBorder(48, 24, 12, 24));
		tituloLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		tituloLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 26f));
		tituloLabel.setName("tituloRolagemDados");
		contextoLabel.setForeground(EstiloComercioPorto.CREME);
		contextoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 15f));
		contextoLabel.setName("contextoRolagemDados");
		cabecalho.add(tituloLabel, BorderLayout.NORTH);
		cabecalho.add(contextoLabel, BorderLayout.SOUTH);
		add(cabecalho, BorderLayout.NORTH);

		painelDados.setName("painelDadosRolagem");
		add(painelDados, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new BorderLayout());
		rodape.setOpaque(false);
		rodape.setBorder(BorderFactory.createEmptyBorder(8, 24, 24, 24));
		statusLabel.setForeground(EstiloComercioPorto.CREME);
		statusLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 14f));
		statusLabel.setName("statusRolagemDados");
		rodape.add(statusLabel, BorderLayout.NORTH);

		JPanel botoes = new JPanel();
		botoes.setOpaque(false);
		botaoRolar.setName("botaoRolarDados");
		botaoRolar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
		botaoRolar.addActionListener(e -> iniciarRolagem());
		botaoContinuar.setName("botaoContinuarResultadoDados");
		botaoContinuar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
		botaoContinuar.setEnabled(false);
		botoes.add(botaoRolar);
		botoes.add(botaoContinuar);
		rodape.add(botoes, BorderLayout.SOUTH);
		add(rodape, BorderLayout.SOUTH);

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ENTER"), "rolarDados");
		getActionMap().put("rolarDados", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent e) {
				if (botaoRolar.isEnabled()) {
					iniciarRolagem();
				}
			}
		});

		configurarResultado(teste, contexto);
	}

	void configurarResultado(ObjetoApresentacao teste, String contexto) {
		cancelarTimerAutomatico();
		dadosReais = lerDados(teste);
		String pericia = teste.getString("pericia").orElse("");
		int quantidade = teste.getNumber("quantidadeDados").map(n -> n.intValue()).orElse(dadosReais.size());
		if (quantidade < 1 && dadosReais.isEmpty()) {
			quantidade = 1;
		}
		painelDados.definirQuantidade(Math.max(1, Math.min(12, quantidade)));
		String rotuloContexto = contexto == null || contexto.isBlank() ? "Teste com dados" : contexto;
		contextoLabel.setText(pericia.isBlank() ? rotuloContexto
				: rotuloContexto + " — " + formatarPericia(pericia));
		statusLabel.setText("Clique em Rolar Dados");
		botaoRolar.setEnabled(!dadosReais.isEmpty());
		resultadoExibido = false;
		transicaoExecutada = false;
		repaint();
	}

	void aoContinuar(Runnable acao) {
		acaoContinuar = acao;
		botaoContinuar.setEnabled(resultadoExibido);
		for (var listener : botaoContinuar.getActionListeners()) {
			botaoContinuar.removeActionListener(listener);
		}
		botaoContinuar.addActionListener(e -> {
			if (resultadoExibido && acao != null) {
				executarTransicao();
			}
		});
	}

	JButton botaoRolar() {
		return botaoRolar;
	}

	JButton botaoContinuar() {
		return botaoContinuar;
	}

	String status() {
		return statusLabel.getText();
	}

	List<DadoResultado> dadosReais() {
		return dadosReais;
	}

	String contextoLabelText() {
		return contextoLabel.getText();
	}

	@Override
	public void removeNotify() {
		cancelarTimerAutomatico();
		if (painelDados.timer != null) {
			painelDados.timer.stop();
		}
		super.removeNotify();
	}

	private void iniciarRolagem() {
		if (painelDados.rolando()) {
			return;
		}
		cancelarTimerAutomatico();
		botaoRolar.setEnabled(false);
		botaoContinuar.setEnabled(false);
		resultadoExibido = false;
		transicaoExecutada = false;
		statusLabel.setText("Rolando dados...");
		painelDados.iniciarAnimacao(dadosReais, () -> {
			resultadoExibido = true;
			int sucessos = (int) dadosReais.stream().filter(DadoResultado::sucesso).count();
			statusLabel.setText("Resultado: " + sucessos + " sucesso(s) em " + dadosReais.size() + " dado(s)");
			botaoContinuar.setEnabled(true);
			statusLabel.setText(statusLabel.getText() + " — abrindo em 1 segundo...");
			Timer timerAutomatico = new Timer(1000, e -> executarTransicao());
			timerAutomatico.setRepeats(false);
			timersAutomaticos.add(timerAutomatico);
			timerAutomatico.start();
		});
	}

	private void executarTransicao() {
		if (!resultadoExibido || transicaoExecutada) {
			return;
		}
		transicaoExecutada = true;
		cancelarTimerAutomatico();
		if (acaoContinuar != null) {
			acaoContinuar.run();
		}
	}

	private void cancelarTimerAutomatico() {
		for (Timer timer : timersAutomaticos) {
			timer.stop();
		}
		timersAutomaticos.clear();
	}

	private static List<DadoResultado> lerDados(ObjetoApresentacao teste) {
		if (teste == null || teste.isEmpty()) {
			return List.of();
		}
		List<DadoResultado> dados = new ArrayList<>();
		for (ValorApresentacao valor : teste.getArray("dados").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao dado) {
				dados.add(new DadoResultado(
						dado.getString("face").orElse(""),
						dado.getBoolean("sucesso").orElse(false),
						dado.getNumber("valorNumerico").map(n -> n.intValue()).orElse(0)));
			}
		}
		return List.copyOf(dados);
	}

	private static String formatarPericia(String pericia) {
		return switch (pericia == null ? "" : pericia.trim().toUpperCase()) {
			case "NAVEGACAO" -> "Navegação";
			case "RASTREAR" -> "Rastrear";
			case "LIDERANCA" -> "Liderança";
			case "INFLUENCIA" -> "Influência";
			default -> pericia == null ? "" : pericia;
		};
	}

	private final class PainelDados extends JPanel {
		private static final long serialVersionUID = 1L;
		private final List<DadoVisual> dados = new ArrayList<>();
		private Timer timer;
		private int frames;

		PainelDados() {
			setOpaque(true);
			setBackground(new Color(0x0E2230));
		}

		void definirQuantidade(int quantidade) {
			dados.clear();
			int largura = 92;
			for (int i = 0; i < quantidade; i++) {
				dados.add(new DadoVisual(
						220 + (i % 6) * (largura + 18),
						100 + (i / 6) * (largura + 18),
						largura));
			}
		}

		boolean rolando() {
			return timer != null && timer.isRunning();
		}

		void iniciarAnimacao(List<DadoResultado> reais, Runnable aoConcluir) {
			if (dados.isEmpty()) {
				frames = 0;
			}
			int quantidadeLinhas = (dados.size() + 5) / 6;
			int larguraDisponivel = Math.max(300, getWidth() - 180);
			int deslocamentoX = Math.max(18, (larguraDisponivel - dados.size()) / Math.max(1, dados.size()));
			int centroX = getWidth() / 2;
			int centroY = getHeight() / 2;
			for (int i = 0; i < dados.size(); i++) {
				DadoVisual dado = dados.get(i);
				int coluna = i % 6;
				int linha = i / 6;
				int quantidadeLinha = Math.min(6, dados.size() - linha * 6);
				int larguraLinha = quantidadeLinha * dado.lado + Math.max(0, quantidadeLinha - 1) * 18;
				dado.x = centroX - larguraLinha / 2 + coluna * (dado.lado + 18);
				dado.y = centroY - (quantidadeLinhas * (dado.lado + 18) - 18) / 2
						+ linha * (dado.lado + 18);
				dado.vx = (random.nextDouble() * 34 + 18) * (random.nextBoolean() ? 1 : -1);
				dado.vy = (random.nextDouble() * 28 + 14) * (random.nextBoolean() ? 1 : -1);
				dado.angulo = random.nextDouble() * 1.2 - 0.6;
				dado.vAngulo = (random.nextDouble() * 0.18 + 0.12)
						* (random.nextBoolean() ? 1 : -1);
				dado.vx += dado.x < centroX ? -deslocamentoX : deslocamentoX;
				dado.vy += dado.y < centroY ? -14 : 14;
			}
			frames = 38;
			timer = new Timer(25, e -> {
				frames--;
				for (DadoVisual dado : dados) {
					dado.x += dado.vx;
					dado.y += dado.vy;
					dado.angulo += dado.vAngulo;
					dado.vx *= 0.88;
					dado.vy *= 0.88;
					dado.vAngulo *= 0.86;
					if (frames % 3 == 0) {
						dado.valorAnimado = random.nextInt(6) + 1;
					}
					int margemEsquerda = 42;
					int margemDireita = Math.max(margemEsquerda, getWidth() - dado.lado - 42);
					int margemSuperior = 42;
					int margemInferior = Math.max(margemSuperior, getHeight() - dado.lado - 42);
					if (dado.x < margemEsquerda) {
						dado.x = margemEsquerda;
						dado.vx = Math.abs(dado.vx) * 0.75;
					} else if (dado.x > margemDireita) {
						dado.x = margemDireita;
						dado.vx = -Math.abs(dado.vx) * 0.75;
					}
					if (dado.y < margemSuperior) {
						dado.y = margemSuperior;
						dado.vy = Math.abs(dado.vy) * 0.75;
					} else if (dado.y > margemInferior) {
						dado.y = margemInferior;
						dado.vy = -Math.abs(dado.vy) * 0.75;
					}
				}
				repaint();
				if (frames <= 0) {
					((Timer) e.getSource()).stop();
					for (int i = 0; i < dados.size(); i++) {
						if (i < reais.size()) {
							dados.get(i).valorReal = reais.get(i);
							dados.get(i).valorAnimado = reais.get(i).valorNumerico();
						}
					}
					repaint();
					if (aoConcluir != null) {
						aoConcluir.run();
					}
				}
			});
			timer.start();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(new Color(0x14303D));
			g2.fillRoundRect(30, 20, getWidth() - 60, getHeight() - 40, 24, 24);
			g2.setColor(new Color(0x7A5A32));
			g2.drawRoundRect(30, 20, getWidth() - 60, getHeight() - 40, 24, 24);
			for (DadoVisual dado : dados) {
				desenharDado(g2, dado);
			}
			g2.dispose();
		}

		private void desenharDado(Graphics2D g2, DadoVisual dado) {
			java.awt.geom.AffineTransform original = g2.getTransform();
			double cx = dado.x + dado.lado / 2.0;
			double cy = dado.y + dado.lado / 2.0;
			g2.rotate(dado.angulo, cx, cy);
			boolean sucesso = dado.valorReal != null && dado.valorReal.sucesso();
			g2.setColor(sucesso ? new Color(0xCFF2DA) : new Color(0xF3E7C8));
			g2.fillRoundRect(dado.x, dado.y, dado.lado, dado.lado, 18, 18);
			g2.setColor(sucesso ? new Color(0x4F9B6B) : new Color(0x8A6A34));
			g2.setStroke(new java.awt.BasicStroke(3f));
			g2.drawRoundRect(dado.x, dado.y, dado.lado, dado.lado, 18, 18);
			g2.setColor(new Color(0x30200F));
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 30f));
			String texto = dado.valorReal != null && dado.valorReal.sucesso()
					? "S"
					: dado.valorReal != null && dado.valorReal.valorNumerico() > 0
							? String.valueOf(dado.valorReal.valorNumerico())
							: String.valueOf(dado.valorAnimado);
			java.awt.FontMetrics fm = g2.getFontMetrics();
			g2.drawString(texto, dado.x + (dado.lado - fm.stringWidth(texto)) / 2,
					dado.y + (dado.lado + fm.getAscent() - fm.getDescent()) / 2);
			g2.setTransform(original);
		}
	}

	private static final class DadoVisual {
		int x;
		int y;
		final int lado;
		double vx;
		double vy;
		double angulo;
		double vAngulo = 0.08;
		int valorAnimado = 1;
		DadoResultado valorReal;

		DadoVisual(int x, int y, int lado) {
			this.x = x;
			this.y = y;
			this.lado = lado;
		}
	}
}
