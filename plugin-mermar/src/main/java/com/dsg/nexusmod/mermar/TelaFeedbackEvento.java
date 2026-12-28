package com.dsg.nexusmod.mermar;

import static com.dsg.nexusmod.mermar.DesenhoRelatorio.desenharDado;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;

/**
 * Tela de feedback de eventos com rolagem de dados (ex.: tempestade no fim do
 * turno). Mostra os dados rolados, se o jogador escapou ou sofreu dano e em
 * quais locais o dano foi aplicado. Fica bloqueando a continuação até que todos
 * os jogadores que veem a tela pressionem OK.
 */
final class TelaFeedbackEvento extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final String TEXTO_BOTAO = "OK";

	private final transient Runnable aoConfirmar;
	private final JLabel feedbackLabel = new JLabel("Confirme para continuar.", SwingConstants.CENTER);
	private final EstiloComercioPorto.BotaoPorto botaoConfirmar = new EstiloComercioPorto.BotaoPorto(
			TEXTO_BOTAO, true);
	private final PainelFeedback painelFeedback = new PainelFeedback();

	private String feedbackId = "";
	private String tipo = "";
	private String titulo = "Evento";
	private String descricao = "";
	private String jogadorAfetado = "";
	private String pericia = "";
	private String resultado = "";
	private boolean escapou;
	private boolean confirmado;
	private List<String> locaisDano = List.of();
	private List<TelaRelatorioMissao.DadoUi> dados = List.of();
	private int intensidade;

	TelaFeedbackEvento(Runnable aoConfirmar) {
		this.aoConfirmar = aoConfirmar == null ? () -> {
		} : aoConfirmar;
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(70, 24, 18, 24));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 640));

		add(painelFeedback, BorderLayout.CENTER);
		feedbackLabel.setForeground(EstiloComercioPorto.CREME);
		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		JPanel rodape = new JPanel(new BorderLayout(0, 4));
		rodape.setOpaque(false);
		rodape.add(feedbackLabel, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
		botoes.setOpaque(false);
		botaoConfirmar.setName("confirmarFeedbackEvento");
		botaoConfirmar.setToolTipText("Confirma o feedback do evento e libera a continuação da partida");
		botaoConfirmar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
		botaoConfirmar.addActionListener(evento -> confirmar());
		botoes.add(botaoConfirmar);
		rodape.add(botoes, BorderLayout.CENTER);
		add(rodape, BorderLayout.SOUTH);

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
				"mermar-confirmar-feedback");
		getActionMap().put("mermar-confirmar-feedback", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent evento) {
				confirmar();
			}
		});
	}

	void iniciar(ModeloPartida payload) {
		atualizar(payload);
	}

	void atualizar(ModeloPartida payload) {
		ObjetoApresentacao privada = payload == null ? ObjetoApresentacao.empty()
				: payload.privada();
		ObjetoApresentacao feedback = privada.getObject("feedbackEvento").orElse(ObjetoApresentacao.empty());
		if (feedback.isEmpty()) {
			return;
		}
		feedbackId = feedback.getString("id").orElse(feedbackId);
		tipo = feedback.getString("tipo").orElse("");
		titulo = feedback.getString("titulo").orElse("Evento");
		descricao = feedback.getString("descricao").orElse("");
		jogadorAfetado = feedback.getString("jogadorAfetado").orElse("");
		pericia = feedback.getString("pericia").orElse("");
		resultado = feedback.getString("resultado").orElse("");
		intensidade = feedback.getNumber("intensidade").map(n -> n.intValue()).orElse(0);
		escapou = feedback.getBoolean("escapou").orElse(false);
		confirmado = feedback.getBoolean("confirmado").orElse(false);
		List<String> locais = new ArrayList<>();
		for (ValorApresentacao valor : feedback.getArray("locaisDano").orElse(ListaApresentacao.empty())
				.values()) {
			if (valor != null) {
				String texto = String.valueOf(valor.toJavaObject());
				if (!texto.isBlank() && !"null".equals(texto)) {
					locais.add(texto);
				}
			}
		}
		locaisDano = List.copyOf(locais);
		List<TelaRelatorioMissao.DadoUi> lidos = new ArrayList<>();
		ObjetoApresentacao teste = feedback.getObject("teste").orElse(ObjetoApresentacao.empty());
		for (ValorApresentacao valor : teste.getArray("dados").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao dado) {
				lidos.add(new TelaRelatorioMissao.DadoUi(dado.getString("face").orElse(""),
						dado.getBoolean("sucesso").orElse(false),
						dado.getNumber("valorNumerico").map(n -> n.intValue()).orElse(0)));
			}
		}
		dados = List.copyOf(lidos);
		botaoConfirmar.setText(rotuloBotao());
		feedbackLabel.setText(confirmado ? "Feedback confirmado."
				: "Confirme para continuar.");
		botaoConfirmar.setEnabled(!confirmado);
		painelFeedback.repaint();
		revalidate();
		repaint();
	}

	private String rotuloBotao() {
		return "RASTREIO_MERCADOR".equalsIgnoreCase(tipo) ? "PROSSEGUIR" : TEXTO_BOTAO;
	}

	void desativar() {
	}

	private void confirmar() {
		if (confirmado) {
			return;
		}
		confirmado = true;
		botaoConfirmar.setEnabled(false);
		aoConfirmar.run();
	}

	String feedbackId() {
		return feedbackId;
	}

	String statusRodape() {
		return "RASTREIO_MERCADOR".equalsIgnoreCase(tipo)
				? "Feedback de rastreio — clique em Prosseguir para continuar."
				: "Feedback de evento — confirme para continuar.";
	}

	JButton botaoConfirmar() {
		return botaoConfirmar;
	}

	String resumoTexto() {
		StringBuilder texto = new StringBuilder(titulo);
		if (!descricao.isBlank()) {
			texto.append(" — ").append(descricao);
		}
		if (!resultado.isBlank()) {
			texto.append(" — Resultado: ").append(resultado);
		}
		return texto.toString();
	}

	private static String rotuloPericia(String pericia) {
		return switch (pericia == null ? "" : pericia.trim().toUpperCase(Locale.ROOT)) {
			case "NAVEGACAO" -> "Navegação";
			case "RASTREAR" -> "Rastrear";
			case "LIDERANCA" -> "Liderança";
			case "INFLUENCIA" -> "Influência";
			default -> pericia == null ? "" : pericia.trim();
		};
	}

	private static String rotuloLocal(String local) {
		if (local == null || local.isBlank()) {
			return "?";
		}
		return switch (local.trim().toUpperCase(Locale.ROOT)) {
			case "CASCO" -> "Casco";
			case "MASTROS" -> "Velame";
			case "TRIPULACAO" -> "Tripulação";
			case "CANHOES" -> "Canhões";
			case "CARGA" -> "Carga";
			default -> local;
		};
	}

	private final class PainelFeedback extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelFeedback() {
			setOpaque(true);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int largura = getWidth();
				int altura = getHeight();
				g2.setPaint(new GradientPaint(0, 0, new Color(0x0E2230), 0, altura, new Color(0x08131C)));
				g2.fillRect(0, 0, largura, altura);
				int caixaX = Math.max(20, (largura - 900) / 2);
				int caixaY = 20;
				int caixaLargura = Math.min(largura - 40, 900);
				int caixaAltura = Math.max(320, altura - 40);
				RoundRectangle2D caixa = new RoundRectangle2D.Double(caixaX, caixaY, caixaLargura, caixaAltura,
						18, 18);
				g2.setColor(new Color(0x14303D));
				g2.fill(caixa);
				g2.setColor(EstiloComercioPorto.OURO_ESCURO);
				g2.setStroke(new BasicStroke(2f));
				g2.draw(caixa);

				int textoX = caixaX + 36;
				int textoY = caixaY + 52;
				Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 26f);
				g2.setFont(fonteTitulo);
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				g2.drawString(titulo.isBlank() ? "Evento" : titulo.toUpperCase(Locale.ROOT), textoX, textoY);
				textoY += 28;
				Font fonteInfo = EstiloComercioPorto.fonteSans(Font.BOLD, 13f);
				g2.setFont(fonteInfo);
				g2.setColor(new Color(0xD8C9A8));
				String cabecalho = "Jogador: " + (jogadorAfetado.isBlank() ? "?" : jogadorAfetado)
						+ (intensidade > 0 ? "  •  Intensidade: " + intensidade : "")
						+ (pericia.isBlank() ? "" : "  •  Teste: " + rotuloPericia(pericia));
				g2.drawString(cabecalho, textoX, textoY);
				textoY += 30;

				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 15f));
				g2.setColor(EstiloComercioPorto.CREME);
				for (String linha : DesenhoRelatorio.quebrarTexto(g2, descricao, caixaLargura - 72)) {
					g2.drawString(linha, textoX, textoY);
					textoY += 22;
				}
				textoY += 12;

				if (!dados.isEmpty()) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 13f));
					g2.setColor(new Color(0xD8C9A8));
					int sucessos = 0;
					for (TelaRelatorioMissao.DadoUi dado : dados) {
						if (dado.sucesso()) {
							sucessos++;
						}
					}
					g2.drawString("Rolagem de " + rotuloPericia(pericia) + ": " + sucessos + " sucesso(s) em "
							+ dados.size() + " dado(s)", textoX, textoY);
					textoY += 18;
					int lado = 52;
					int x = textoX;
					for (TelaRelatorioMissao.DadoUi dado : dados) {
						desenharDado(g2, x, textoY, lado, dado);
						x += lado + 20;
					}
					textoY += lado + 42;
				}

				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 19f));
				if (!resultado.isBlank()) {
					boolean falha = resultado.toUpperCase(Locale.ROOT).contains("FALHA")
							|| !escapou;
					g2.setColor(falha ? new Color(0xE36F5A) : new Color(0x6FE3A1));
					for (String linha : DesenhoRelatorio.quebrarTexto(g2,
							"Resultado: " + resultado, caixaLargura - 72)) {
						g2.drawString(linha, textoX, textoY);
						textoY += 28;
					}
					textoY += 4;
				} else if (escapou) {
					g2.setColor(new Color(0x6FE3A1));
					g2.drawString("Resultado: escapou sem dano!", textoX, textoY);
					textoY += 30;
				} else {
					g2.setColor(new Color(0xE36F5A));
					g2.drawString("Resultado: sofreu dano!", textoX, textoY);
					textoY += 30;
				}
				if (!escapou && !locaisDano.isEmpty()) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 16f));
					g2.setColor(EstiloComercioPorto.CREME);
					StringBuilder locais = new StringBuilder("Locais atingidos: ");
					for (int i = 0; i < locaisDano.size(); i++) {
						if (i > 0) {
							locais.append(", ");
						}
						locais.append(rotuloLocal(locaisDano.get(i)));
					}
					g2.drawString(locais.toString(), textoX, textoY);
				}
			} finally {
				g2.dispose();
			}
		}
	}
}
