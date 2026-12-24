package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

/** Tela dedicada ao draft Pick and Pass de capitães. */
final class TelaDraft extends JPanel {

	private static final long serialVersionUID = 1L;

	@FunctionalInterface
	interface Enviador {
		void enviar(JsonObject comando) throws IOException;
	}

	private record CartaDraft(String id, String nome, String nacionalidade, String porto) {
	}

	private final transient Enviador enviador;
	private final transient BarramentoRede barramento;
	private final transient Runnable aoConcluir;
	private final JLabel titulo = new JLabel("CARD DRAFTING / PICK AND PASS", SwingConstants.LEFT);
	private final JLabel rodadas = new JLabel("", SwingConstants.LEFT);
	private final JLabel statusJogadores = new JLabel("", SwingConstants.RIGHT);
	private final JLabel feedback = new JLabel("Selecione uma carta.", SwingConstants.CENTER);
	private final JPanel maoPanel = new JPanel(new GridLayout(0, 3, 10, 10));
	private final JPanel reservaPanel = new JPanel(new GridLayout(0, 4, 8, 8));
	private final JButton confirmar = new EstiloComercioPorto.BotaoPorto(
			"CONFIRMAR E PASSAR RESTANTES", true);
	private final Map<String, CartaDraft> cartas = new LinkedHashMap<>();
	private transient BarramentoRede.Ouvinte ouvinte;
	private String selecionada = "";
	private boolean confirmado;
	private boolean enviando;
	private boolean jaAtiva;
	private boolean concluindo;

	TelaDraft(Enviador enviador, BarramentoRede barramento, Runnable aoConcluir) {
		this.enviador = enviador;
		this.barramento = barramento;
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
		direita.setPreferredSize(new Dimension(390, 0));
		JLabel reservaTitulo = titulo("SUA RESERVA PESSOAL");
		JScrollPane reservaScroll = new JScrollPane(reservaPanel);
		reservaScroll.setBorder(null);
		reservaScroll.setOpaque(false);
		reservaScroll.getViewport().setOpaque(false);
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

	void iniciar(JsonObject payload) {
		jaAtiva = false;
		concluindo = false;
		registrarOuvinte();
		atualizar(payload);
	}

	void desativar() {
		if (barramento != null && ouvinte != null) {
			barramento.removerOuvinte(ouvinte);
		}
		ouvinte = null;
	}

	void atualizar(JsonObject payload) {
		if (concluindo || payload == null) {
			return;
		}
		JsonObject preparacao = payload.getObject("preparacao").orElse(JsonObject.empty());
		JsonObject publica = preparacao.getObject("publica").orElse(JsonObject.empty());
		JsonObject privada = preparacao.getObject("privada").orElse(JsonObject.empty());
		JsonObject draftPublico = publica.getObject("draft").orElse(JsonObject.empty());
		JsonObject draftPrivado = privada.getObject("draft").orElse(JsonObject.empty());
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
		String sentido = draftPublico.getString("sentido").orElse("ESQUERDA");
		rodadas.setText("Rodada " + rodada + "/" + total + "  •  Sentido: "
				+ ("ESQUERDA".equalsIgnoreCase(sentido) ? "-> Esquerda" : "<- Direita"));
		JsonObject status = draftPublico.getObject("status").orElse(JsonObject.empty());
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
		List<CartaDraft> mao = lerCartas(draftPrivado.getArray("mao").orElse(JsonArray.empty()));
		List<CartaDraft> reserva = lerCartas(draftPrivado.getArray("reserva").orElse(JsonArray.empty()));
		for (CartaDraft carta : mao) {
			cartas.put(carta.id(), carta);
		}
		reconstruirMao(mao);
		reconstruirReserva(reserva);
		if (confirmado) {
			enviando = false;
			selecionada = "";
			feedback("Aguardando demais jogadores...", EstiloComercioPorto.CREME);
		} else if (selecionada.isBlank()) {
			feedback("Selecione uma carta da mão.", EstiloComercioPorto.CREME);
		}
		atualizarBotoes();
		revalidate();
		repaint();
	}

	private void reconstruirMao(List<CartaDraft> mao) {
		maoPanel.removeAll();
		for (CartaDraft carta : mao) {
			JPanel card = criarCard(carta, selecionada.equals(carta.id()));
			card.setName("draftCarta-" + carta.id());
			card.addMouseListener(new java.awt.event.MouseAdapter() {
				@Override
				public void mousePressed(java.awt.event.MouseEvent evento) {
					if (!confirmado && !enviando) {
						selecionada = carta.id();
						atualizarBotoes();
						reconstruirMao(mao);
						feedback("Carta escolhida: " + carta.nome(), EstiloComercioPorto.VERDE_OK);
					}
				}
			});
			maoPanel.add(card);
		}
		maoPanel.revalidate();
		maoPanel.repaint();
	}

	private void reconstruirReserva(List<CartaDraft> reserva) {
		reservaPanel.removeAll();
		for (CartaDraft carta : reserva) {
			reservaPanel.add(criarCard(carta, false));
		}
		reservaPanel.revalidate();
		reservaPanel.repaint();
	}

	private JPanel criarCard(CartaDraft carta, boolean selecionado) {
		JPanel card = new JPanel(new BorderLayout(4, 4));
		card.setPreferredSize(new Dimension(180, 88));
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(selecionado ? EstiloComercioPorto.VERDE_OK
						: EstiloComercioPorto.OURO_ESCURO, selecionado ? 3 : 1, true),
				BorderFactory.createEmptyBorder(8, 10, 8, 10)));
		card.setBackground(selecionado ? new Color(0x31533A) : EstiloComercioPorto.PERGAMINHO);
		JLabel nome = new JLabel((selecionado ? "*SELEC.* " : "") + carta.nome());
		nome.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		nome.setForeground(selecionado ? EstiloComercioPorto.CREME : EstiloComercioPorto.TINTA);
		JLabel detalhe = new JLabel(carta.nacionalidade + " • " + carta.porto);
		detalhe.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10f));
		detalhe.setForeground(selecionado ? EstiloComercioPorto.CREME : EstiloComercioPorto.TINTA_SUAVE);
		card.add(nome, BorderLayout.NORTH);
		card.add(detalhe, BorderLayout.CENTER);
		return card;
	}

	private void confirmar() {
		if (confirmado || enviando || selecionada.isBlank()) {
			return;
		}
		enviando = true;
		atualizarBotoes();
		JsonObject comando = JsonObject.builder()
				.put("acao", Preparacao.ACAO_ESCOLHER_CAPITAO_DRAFT)
				.put("capitao", selecionada)
				.build();
		Thread.ofVirtual().name("mermar-draft").start(() -> {
			try {
				enviador.enviar(comando);
			} catch (Exception e) {
				SwingUtilities.invokeLater(() -> {
					enviando = false;
					atualizarBotoes();
					feedback("Falha ao confirmar: " + e.getMessage(), EstiloComercioPorto.VERMELHO_ERRO);
				});
			}
		});
	}

	private void registrarOuvinte() {
		if (barramento == null || ouvinte != null) {
			return;
		}
		ouvinte = new BarramentoRede.Ouvinte() {
			@Override
			public void aoReceber(Envelope envelope) {
				if (envelope.tipo() == TipoMensagem.ESTADO_PARTIDA) {
					SwingUtilities.invokeLater(() -> atualizar(envelope.payload()));
				} else if (envelope.tipo() == TipoMensagem.ERRO) {
					String mensagem = envelope.payload().getString("mensagem").orElse("Falha no draft");
					SwingUtilities.invokeLater(() -> {
						enviando = false;
						atualizarBotoes();
						feedback(mensagem, EstiloComercioPorto.VERMELHO_ERRO);
					});
				}
			}
		};
		barramento.adicionarOuvinte(ouvinte);
	}

	private void atualizarBotoes() {
		confirmar.setEnabled(!confirmado && !enviando && !selecionada.isBlank());
		maoPanel.setEnabled(!confirmado && !enviando);
	}

	private void feedback(String texto, Color cor) {
		feedback.setText(texto);
		feedback.setForeground(cor);
	}

	private static int inteiro(JsonObject objeto, String chave, int padrao) {
		return objeto == null ? padrao : objeto.getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	private static List<CartaDraft> lerCartas(JsonArray array) {
		List<CartaDraft> cartas = new ArrayList<>();
		if (array == null) {
			return cartas;
		}
		for (JsonValue valor : array.values()) {
			if (valor instanceof JsonObject carta) {
				String id = carta.getString("id").orElse("");
				if (!id.isBlank()) {
					cartas.add(new CartaDraft(id,
							carta.getString("nome").orElse(id),
							carta.getString("nacionalidade").orElse(""),
							carta.getString("portoOrigem").orElse("")));
				}
			}
		}
		return cartas;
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
