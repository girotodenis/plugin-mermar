package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.text.AttributedString;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.MapaCatalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Turno;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Cartões do painel lateral: "Seu capitão", "Sua embarcação" (com o cartão
 * "A bordo") e "Zona atual", este último exibido onde ficavam as abas de ações.
 * Dados privados do jogador vêm da visão privada; dados da zona, demanda e
 * modificações à venda vêm da visão pública autorizada.
 */
final class CartasJogadorPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final String[] PERICIAS_ROTULOS = { "Navegação", "Rastrear", "Liderança", "Influência" };
	private static final String[] PERICIAS_CHAVES = { "navegacao", "rastrear", "lideranca", "influencia" };
	private static final LocalImpacto[] LOCAIS = { LocalImpacto.CASCO, LocalImpacto.MASTROS,
			LocalImpacto.CARGA, LocalImpacto.TRIPULACAO, LocalImpacto.CANHOES };
	private static final String[] LOCAIS_ROTULOS = { "Casco", "Mastros", "Carga", "Tripulação", "Canhões" };

	private final Catalogo catalogo;
	private final CartaoCapitao cartaoCapitao;
	private final CartaoEmbarcacao cartaoEmbarcacao;
	private final CartaoZona cartaoZona;
	private Runnable aoAbrirMenuAcoes;
	private Consumer<String> aoAbrirMenuZona;

	CartasJogadorPanel(Catalogo catalogo) {
		this(catalogo, null);
	}

	CartasJogadorPanel(Catalogo catalogo, Consumer<TipoNavio> ouvinteEscolhaNavio) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.cartaoCapitao = new CartaoCapitao(this.catalogo, this::solicitarMenuAcoes);
		this.cartaoEmbarcacao = new CartaoEmbarcacao(this.catalogo, ouvinteEscolhaNavio);
		this.cartaoZona = new CartaoZona(this.catalogo, this::solicitarMenuZona);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
		cartaoCapitao.setAlignmentX(Component.LEFT_ALIGNMENT);
		cartaoEmbarcacao.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(cartaoCapitao);
		add(Box.createVerticalStrut(7));
		add(cartaoEmbarcacao);
	}

	void definirAoEnviarTeste(Consumer<EventoJogo> callback) {
		cartaoEmbarcacao.conteudoABordo.aoEnviarTeste = callback;
	}

	void definirAoAbrirMenuAcoes(Runnable callback) {
		this.aoAbrirMenuAcoes = callback;
	}

	void definirAoAbrirMenuZona(Consumer<String> callback) {
		this.aoAbrirMenuZona = callback;
	}

	void definirAoResolverMissao(Runnable callback) {
		cartaoEmbarcacao.conteudoABordo.aoResolverMissao = callback;
	}

	void definirAoPagarPerdao(Consumer<String> callback) {
		cartaoCapitao.aoPagarPerdao = callback;
	}

	void definirPerdaoEmEnvio(boolean enviando) {
		cartaoCapitao.perdaoEmEnvio = enviando;
		cartaoCapitao.atualizarBotoesPerdao();
	}

	private void solicitarMenuAcoes() {
		if (aoAbrirMenuAcoes != null) {
			aoAbrirMenuAcoes.run();
		}
	}

	private void solicitarMenuZona(String zonaId) {
		if (aoAbrirMenuZona != null && zonaId != null && !zonaId.isBlank()) {
			aoAbrirMenuZona.accept(zonaId);
		}
	}

	String zonaIdAtual() {
		return cartaoZona.zonaId();
	}

	void atualizar(ObjetoApresentacao visaoPublica, ObjetoApresentacao visaoPrivada, ObjetoApresentacao payloadCompleto, String jogadorId) {
		ObjetoApresentacao publica = visaoPublica == null ? ObjetoApresentacao.empty() : visaoPublica;
		ObjetoApresentacao privada = visaoPrivada == null ? ObjetoApresentacao.empty() : visaoPrivada;
		ObjetoApresentacao payload = payloadCompleto == null ? ObjetoApresentacao.empty() : payloadCompleto;
		ObjetoApresentacao preparacao = payload.getObject("preparacao").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao prepPublica = preparacao.getObject("publica").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao prepPrivada = preparacao.getObject("privada").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		if (recursos.isEmpty()) {
			recursos = prepPrivada;
		}
		String id = jogadorId == null || jogadorId.isBlank()
				? privada.getString("jogador").orElse("")
				: jogadorId;
		String nomeJogador = nomeJogador(payload, privada, id);
		cartaoCapitao.atualizar(publica, privada, recursos, prepPrivada, prepPublica, id, nomeJogador);
		cartaoEmbarcacao.atualizar(publica, recursos, prepPrivada, prepPublica, id);
		cartaoZona.atualizar(publica, privada, recursos, id);
		revalidate();
		repaint();
	}

	@Override
	public Dimension getMaximumSize() {
		Dimension preferido = getPreferredSize();
		return new Dimension(Integer.MAX_VALUE, preferido.height);
	}

	String textoCapitao() {
		return cartaoCapitao.resumo();
	}

	String textoEmbarcacao() {
		return cartaoEmbarcacao.resumo();
	}

	String textoZona() {
		return cartaoZona.resumo();
	}

	JComponent cartaoZona() {
		return cartaoZona;
	}

	boolean escolhaNavioVisivel() {
		return cartaoEmbarcacao.escolhaNavioVisivel();
	}

	JTabbedPane abasABordo() {
		return cartaoEmbarcacao.abasABordo();
	}

	String textoAbaABordo(int indice) {
		return cartaoEmbarcacao.textoAba(indice);
	}

	private static class Cartao extends JPanel {

		private static final long serialVersionUID = 1L;

		Cartao() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			EstiloComercioPorto.pintarCartaoPergaminho(g2, getWidth(), getHeight());
			g2.dispose();
			super.paintComponent(g);
		}

		@Override
		public Dimension getMaximumSize() {
			Dimension preferido = getPreferredSize();
			return new Dimension(Integer.MAX_VALUE, preferido.height);
		}
	}

	private static final class CartaoCapitao extends Cartao {

		private static final long serialVersionUID = 1L;

		private final Catalogo catalogo;
		private final Cabecalho cabecalho = new Cabecalho("SEU CAPITÃO", "Visão do jogador", true);
		private final Avatar avatar = new Avatar();
		private final EstatisticasTurno estatisticas = new EstatisticasTurno();
		private final JLabel nomeLabel = new JLabel("Aguardando capitão");
		private final JLabel jogadorLabel = new JLabel();
		private final JLabel origemLabel = new JLabel("Porto de origem · —");
		private final TextoQuebrado habilidadeTexto = new TextoQuebrado();
		private final Habilidades habilidades = new Habilidades();
		private final JLabel pirataLabel = new JLabel("—");
		private final TextoQuebrado cacadoTexto = new TextoQuebrado();
		private final JPanel painelPerdao = new JPanel();
		private Consumer<String> aoPagarPerdao;
		private boolean perdaoEmEnvio;
		private boolean perdaoDisponivel;
		private final JLabel gloriaValor = new JLabel("0/10");
		private final JLabel ouroEnterradoValor = new JLabel("0");

		private String nome = "—";
		private String origem = "—";
		private String habilidade = "";
		private String situacaoPirata = "—";
		private String cacadoPor = "—";
		private int[] pericias = { 0, 0, 0, 0 };

		CartaoCapitao(Catalogo catalogo, Runnable aoAbrirMenuAcoes) {
			this.catalogo = catalogo;
			avatar.definirAoClique(aoAbrirMenuAcoes);
			setLayout(new BorderLayout());
			add(cabecalho, BorderLayout.NORTH);

			Paleta p = Paleta.atual();
			JPanel corpo = new JPanel();
			corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
			corpo.setOpaque(false);
			corpo.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));

			JPanel identidade = painelEsticavelX();
			avatar.setAlignmentY(Component.CENTER_ALIGNMENT);
			identidade.add(avatar);
			identidade.add(Box.createHorizontalStrut(8));

			JPanel textos = new JPanel();
			textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
			textos.setOpaque(false);
			nomeLabel.setFont(new Font(Font.SERIF, Font.BOLD, 18));
			nomeLabel.setForeground(p.texto());
			nomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			nomeLabel.setName("nomeCapitao");
			jogadorLabel.setFont(fonteBase(Font.PLAIN, 9.5f));
			jogadorLabel.setForeground(p.ouro());
			jogadorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			jogadorLabel.setName("nomeJogador");
			jogadorLabel.setVisible(false);
			origemLabel.setFont(fonteBase(Font.PLAIN, 10f));
			origemLabel.setForeground(p.suave());
			origemLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			origemLabel.setName("origemCapitao");
			textos.add(nomeLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(jogadorLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(origemLabel);
			textos.setAlignmentY(Component.CENTER_ALIGNMENT);
			textos.setMaximumSize(new Dimension(220, Integer.MAX_VALUE));
			identidade.add(textos);
			identidade.add(Box.createHorizontalGlue());
			estatisticas.setAlignmentY(Component.CENTER_ALIGNMENT);
			identidade.add(estatisticas);
			corpo.add(identidade);
			corpo.add(Box.createVerticalStrut(7));

			CaixaHabilidade caixa = new CaixaHabilidade();
			JLabel tituloHabilidade = new JLabel("Habilidade especial");
			tituloHabilidade.setFont(fonteBase(Font.BOLD, 10f));
			tituloHabilidade.setForeground(p.ouro());
			tituloHabilidade.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(tituloHabilidade);
			caixa.add(Box.createVerticalStrut(1));
			habilidadeTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(habilidadeTexto);
			corpo.add(caixa);
			corpo.add(Box.createVerticalStrut(7));

			habilidades.setAlignmentX(Component.LEFT_ALIGNMENT);
			corpo.add(habilidades);
			corpo.add(Box.createVerticalStrut(7));

			CaixaHabilidade caixaPirataria = new CaixaHabilidade();
			JLabel tituloPirataria = new JLabel("Pirataria e recompensas");
			tituloPirataria.setFont(fonteBase(Font.BOLD, 10f));
			tituloPirataria.setForeground(p.ouro());
			tituloPirataria.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixaPirataria.add(tituloPirataria);
			caixaPirataria.add(Box.createVerticalStrut(1));
			pirataLabel.setFont(fonteBase(Font.BOLD, 10f));
			pirataLabel.setForeground(p.suave());
			pirataLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixaPirataria.add(pirataLabel);
			caixaPirataria.add(Box.createVerticalStrut(1));
			cacadoTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixaPirataria.add(cacadoTexto);
			painelPerdao.setOpaque(false);
			painelPerdao.setLayout(new BoxLayout(painelPerdao, BoxLayout.Y_AXIS));
			painelPerdao.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixaPirataria.add(painelPerdao);
			corpo.add(caixaPirataria);
			add(corpo, BorderLayout.CENTER);

			JPanel sul = new JPanel(new BorderLayout());
			sul.setOpaque(false);
			JPanel rodape = new JPanel(new BorderLayout());
			rodape.setOpaque(false);
			rodape.setBorder(BorderFactory.createEmptyBorder(6, 10, 7, 10));
			rodape.add(linhaValor("Glória pública", gloriaValor, null), BorderLayout.WEST);
			rodape.add(linhaValor("Ouro enterrado", ouroEnterradoValor, " · privado"), BorderLayout.EAST);
			sul.add(criarSeparador(), BorderLayout.NORTH);
			sul.add(rodape, BorderLayout.CENTER);
			add(sul, BorderLayout.SOUTH);
		}

		void atualizar(ObjetoApresentacao publica, ObjetoApresentacao privada, ObjetoApresentacao recursos, ObjetoApresentacao prepPrivada, ObjetoApresentacao prepPublica,
				String jogadorId, String nomeJogador) {
			ObjetoApresentacao capitao = objeto(recursos, "capitao");
			if (capitao == null) {
				capitao = objeto(prepPrivada, "capitao");
			}
			if (capitao == null && prepPublica != null) {
				capitao = prepPublica.getObject("capitaes")
						.flatMap(capitaes -> capitaes.getObject(jogadorId))
						.orElse(null);
			}
			Paleta p = Paleta.atual();
			estatisticas.definir(inteiro(recursos, "ouro"), acoesRestantes(publica));
			if (capitao == null || capitao.isEmpty()) {
				painelPerdao.removeAll();
				nome = "—";
				origem = "—";
				habilidade = "Dados do capitão aparecerão quando a preparação for revelada.";
				habilidadeTexto.definir(habilidade, fonteBase(Font.PLAIN, 10f), p.suave());
				nomeLabel.setText("Aguardando capitão");
				jogadorLabel.setText("");
				jogadorLabel.setVisible(false);
				origemLabel.setText("Porto de origem · —");
				avatar.definirRetrato("", null);
				pericias = new int[] { 0, 0, 0, 0 };
				habilidades.definir(pericias);
				situacaoPirata = "—";
				cacadoPor = "—";
				pirataLabel.setText(situacaoPirata);
				pirataLabel.setForeground(p.suave());
				cacadoTexto.definir("Caçado por: —", fonteBase(Font.PLAIN, 10f), p.suave());
				gloriaValor.setText("0/" + metaGloria(publica, prepPublica));
				ouroEnterradoValor.setText("0");
				return;
			}
			nome = capitao.getString("nome").orElse("?");
			origem = nomePorto(publica, catalogo, capitao.getString("portoOrigem").orElse(""));
			habilidade = capitao.getString("habilidadeEspecial").orElse("");
			String statusHabilidade = statusHabilidadeCapitao(capitao);
			if (!statusHabilidade.isBlank()) {
				habilidade = habilidade + " [" + statusHabilidade + "]";
			}
			habilidadeTexto.definir(habilidade, fonteBase(Font.PLAIN, 10f), p.texto());
			nomeLabel.setText(nome);
			jogadorLabel.setText(nomeJogador == null || nomeJogador.isBlank() ? "" : nomeJogador);
			jogadorLabel.setVisible(!jogadorLabel.getText().isBlank());
			origemLabel.setText("Porto de origem · " + origem);
			String capitaoId = capitao.getString("id").orElse("");
			String nacionalidade = capitao.getString("nacionalidade").orElse("");
			BufferedImage retratoNormal = ArtesMermar.retratoCapitao(catalogo, capitaoId, nome, nacionalidade);
			situacaoPirata = RecompensasPublicas.situacao(RecompensasPublicas.doJogador(publica, jogadorId));
			BufferedImage retrato = "Pirata".equalsIgnoreCase(situacaoPirata)
					? ArtesMermar.retratoCapitaoPirata(catalogo, capitaoId, nome, nacionalidade)
					: retratoNormal;
			avatar.definirRetrato(nome, retrato);
			ObjetoApresentacao periciasJson = capitao.getObject("pericias").orElse(ObjetoApresentacao.empty());
			pericias = new int[4];
			for (int i = 0; i < PERICIAS_CHAVES.length; i++) {
				pericias[i] = inteiro(periciasJson, PERICIAS_CHAVES[i]);
			}
			habilidades.definir(pericias);
			Map<String, Integer> recompensas = RecompensasPublicas.doJogador(publica, jogadorId);
			situacaoPirata = RecompensasPublicas.situacao(recompensas);
			cacadoPor = RecompensasPublicas.descrever(recompensas);
			pirataLabel.setText(situacaoPirata);
			pirataLabel.setForeground(recompensas.isEmpty() ? p.texto() : p.vermelho());
			cacadoTexto.definir("Caçado por: " + cacadoPor, fonteBase(Font.PLAIN, 10f), p.texto());
			montarBotoesPerdao(privada, recompensas);
			gloriaValor.setText(gloriaPublica(publica, prepPublica, jogadorId) + "/" + metaGloria(publica, prepPublica));
			ouroEnterradoValor.setText(String.valueOf(inteiro(recursos, "ouroEnterrado")));
		}

		private void montarBotoesPerdao(ObjetoApresentacao privada, Map<String, Integer> recompensas) {
			painelPerdao.removeAll();
			ObjetoApresentacao clemencia = privada.getObject("clemencia").orElse(null);
			if (clemencia == null || clemencia.getBoolean("usado").orElse(false)) {
				return;
			}
			int custo = clemencia.getNumber("custo").map(BigDecimal::intValue).orElse(0);
			boolean saldo = clemencia.getBoolean("saldoSuficiente").orElse(false);
			boolean turno = clemencia.getBoolean("disponivel").orElse(false);
			perdaoDisponivel = turno && saldo;
			for (Map.Entry<String, Integer> recompensa : recompensas.entrySet()) {
				if (recompensa.getValue() != 1) {
					continue;
				}
				String nacao = recompensa.getKey();
				JPanel linha = painelEsticavelX();
				JLabel rotulo = new JLabel("Perdão: " + RecompensasPublicas.rotuloNacao(nacao));
				rotulo.setFont(fonteBase(Font.PLAIN, 10f));
				rotulo.setForeground(Paleta.atual().texto());
				linha.add(rotulo);
				linha.add(Box.createHorizontalGlue());
				JButton botao = new JButton(new IconePerdao());
				botao.setName("perdao:" + nacao);
				botao.setToolTipText(!turno ? "Disponível durante seu turno, fora de decisões e combate"
						: !saldo ? "Ouro insuficiente para pagar " + custo + " ouros"
						: "Pagar " + custo + " ouros para remover a recompensa");
				botao.addActionListener(evento -> {
					if (aoPagarPerdao != null) {
						aoPagarPerdao.accept(nacao);
					}
				});
				linha.add(botao);
				painelPerdao.add(linha);
			}
			atualizarBotoesPerdao();
			painelPerdao.revalidate();
			painelPerdao.repaint();
		}

		private void atualizarBotoesPerdao() {
			for (Component linha : painelPerdao.getComponents()) {
				if (linha instanceof JPanel painel) {
					for (Component componente : painel.getComponents()) {
						if (componente instanceof JButton botao) {
							botao.setEnabled(perdaoDisponivel && !perdaoEmEnvio);
						}
					}
				}
			}
		}

		String resumo() {
			return nome + " | Porto de origem · " + origem + " | Habilidade especial: " + habilidade
					+ " | Navegação " + pericias[0] + ", Rastrear " + pericias[1]
					+ ", Liderança " + pericias[2] + ", Influência " + pericias[3]
					+ " | Glória pública " + gloriaValor.getText()
					+ " | Ouro enterrado " + ouroEnterradoValor.getText() + " · privado"
					+ " | Ouro disponível " + estatisticas.ouro()
					+ " | Ações restantes " + estatisticas.acoesRestantes() + "/"
					+ EstatisticasTurno.ACOES_POR_TURNO
					+ " | Pirataria: " + situacaoPirata
					+ " | Caçado por: " + cacadoPor;
		}
	}

	private static final class IconePerdao implements Icon {
		@Override
		public int getIconWidth() {
			return 16;
		}

		@Override
		public int getIconHeight() {
			return 16;
		}

		@Override
		public void paintIcon(Component componente, Graphics g, int x, int y) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setColor(componente.isEnabled() ? new Color(0xC89735) : Color.GRAY);
			g2.fillOval(x, y, 15, 15);
			g2.setColor(new Color(0x3A2C13));
			g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
			g2.drawString("$", x + 4, y + 12);
			g2.dispose();
		}
	}

	private static final class CartaoEmbarcacao extends Cartao {

		private static final long serialVersionUID = 1L;

		private final Catalogo catalogo;
		private final transient Consumer<TipoNavio> ouvinteEscolhaNavio;
		private final Cabecalho cabecalho = new Cabecalho("SUA EMBARCAÇÃO", "Sem danos", false);
		private final CardLayout corpoLayout = new CardLayout();
		private final JPanel corpoHost = new JPanel(corpoLayout);
		private final JLabel tipoLabel = new JLabel("Aguardando embarcação");
		private final JLabel subtituloLabel = new JLabel("Seu navio atual");
		private final IconeNavio iconeNavio = new IconeNavio();
		private final BarrasNavio barras = new BarrasNavio();
		private final TextoQuebrado melhoriasTexto = new TextoQuebrado();
		private final TextoQuebrado armasTexto = new TextoQuebrado();
		private final FaixaTokens melhoriasTokens = new FaixaTokens("tokensMelhorias");
		private final FaixaTokens armasTokens = new FaixaTokens("tokensArmasEspeciais");
		private final AbasMermar abas = new AbasMermar();
		private final ConteudoABordo conteudoABordo;
		private final JLabel manobrabilidadeValor = new JLabel("—");
		private final JLabel ouroValor = new JLabel("0");
		private final BotaoTokenNavio botaoEscuna = new BotaoTokenNavio(TipoNavio.ESCUNA);
		private final BotaoTokenNavio botaoCaravela = new BotaoTokenNavio(TipoNavio.CARAVELA);
		private JPanel sul;
		private boolean mostrarEscolha;

		private String tipo = "—";
		private String status = "Sem dados";
		private String melhoriasResumo = "Nenhuma";
		private String armasResumo = "Nenhuma";

		CartaoEmbarcacao(Catalogo catalogo, Consumer<TipoNavio> ouvinteEscolhaNavio) {
			this.catalogo = catalogo;
			this.ouvinteEscolhaNavio = ouvinteEscolhaNavio;
			setLayout(new BorderLayout());
			add(cabecalho, BorderLayout.NORTH);

			Paleta p = Paleta.atual();
			JPanel corpo = new JPanel();
			corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
			corpo.setOpaque(false);
			corpo.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

			JPanel identidade = painelEsticavelX();
			iconeNavio.setAlignmentY(Component.CENTER_ALIGNMENT);
			identidade.add(iconeNavio);
			identidade.add(Box.createHorizontalStrut(10));

			JPanel textos = new JPanel();
			textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
			textos.setOpaque(false);
			tipoLabel.setFont(new Font(Font.SERIF, Font.PLAIN, 13));
			tipoLabel.setForeground(p.texto());
			tipoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			subtituloLabel.setFont(fonteBase(Font.PLAIN, 9.5f));
			subtituloLabel.setForeground(p.suave());
			subtituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			textos.add(tipoLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(subtituloLabel);
			textos.setAlignmentY(Component.CENTER_ALIGNMENT);
			identidade.add(textos);
			corpo.add(Box.createVerticalStrut(1));
			corpo.add(identidade);
			corpo.add(Box.createVerticalStrut(6));

			CaixaHabilidade caixaArmas = criarCaixaEquipamento("Armas especiais", armasTokens, armasTexto);
			caixaArmas.setAlignmentX(Component.LEFT_ALIGNMENT);
			corpo.add(caixaArmas);
			corpo.add(Box.createVerticalStrut(4));

			barras.setAlignmentX(Component.LEFT_ALIGNMENT);
			corpo.add(barras);
			corpo.add(Box.createVerticalStrut(4));

			CaixaHabilidade caixaEquipamento = criarCaixaEquipamento("Melhorias", melhoriasTokens,
					melhoriasTexto);
			caixaEquipamento.setAlignmentX(Component.LEFT_ALIGNMENT);
			corpo.add(caixaEquipamento);
			corpo.add(Box.createVerticalStrut(5));

			abas.setName("abasEmbarcacao");
			abas.setBorder(BorderFactory.createEmptyBorder(2, 4, 4, 4));
			abas.addTab("Sua embarcação", corpo);
			conteudoABordo = new ConteudoABordo(catalogo, abas);

			corpoHost.setOpaque(false);
			corpoHost.add(abas, "normal");
			corpoHost.add(criarChooser(), "escolha");
			add(corpoHost, BorderLayout.CENTER);

			sul = new JPanel(new BorderLayout());
			sul.setOpaque(false);
			JPanel rodape = new JPanel(new BorderLayout());
			rodape.setOpaque(false);
			rodape.setBorder(BorderFactory.createEmptyBorder(6, 10, 7, 10));
			rodape.add(linhaValor("Manobrabilidade", manobrabilidadeValor, null), BorderLayout.WEST);
			rodape.add(linhaValor("Ouro a bordo", ouroValor, null), BorderLayout.EAST);
			sul.add(criarSeparador(), BorderLayout.NORTH);
			sul.add(rodape, BorderLayout.CENTER);
			add(sul, BorderLayout.SOUTH);
		}

		private JPanel criarChooser() {
			Paleta p = Paleta.atual();
			JPanel chooser = new JPanel(new BorderLayout(0, 6));
			chooser.setOpaque(false);
			chooser.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));

			JPanel textos = new JPanel();
			textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
			textos.setOpaque(false);
			JLabel titulo = new JLabel("Escolha sua embarcação");
			titulo.setFont(fonteBase(Font.BOLD, 10f));
			titulo.setForeground(p.ouro());
			titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
			JLabel dica = new JLabel("Escolha secreta; os demais só verão após a revelação.");
			dica.setFont(fonteBase(Font.PLAIN, 9.5f));
			dica.setForeground(p.suave());
			dica.setAlignmentX(Component.LEFT_ALIGNMENT);
			textos.add(titulo);
			textos.add(Box.createVerticalStrut(1));
			textos.add(dica);
			chooser.add(textos, BorderLayout.NORTH);

			JPanel botoes = new JPanel(new GridLayout(1, 2, 10, 0));
			botoes.setOpaque(false);
			botaoEscuna.addActionListener(evento -> notificarEscolha(TipoNavio.ESCUNA));
			botaoCaravela.addActionListener(evento -> notificarEscolha(TipoNavio.CARAVELA));
			botoes.add(botaoEscuna);
			botoes.add(botaoCaravela);
			chooser.add(botoes, BorderLayout.CENTER);
			return chooser;
		}

		private void notificarEscolha(TipoNavio escolhido) {
			if (ouvinteEscolhaNavio != null) {
				ouvinteEscolhaNavio.accept(escolhido);
			}
		}

		boolean escolhaNavioVisivel() {
			return mostrarEscolha;
		}

		void atualizar(ObjetoApresentacao publica, ObjetoApresentacao recursos, ObjetoApresentacao prepPrivada, ObjetoApresentacao prepPublica,
				String jogadorId) {
			ObjetoApresentacao prepPriv = prepPrivada == null ? ObjetoApresentacao.empty() : prepPrivada;
			ObjetoApresentacao prepPub = prepPublica == null ? ObjetoApresentacao.empty() : prepPublica;
			boolean preparacaoRevelada = prepPub.getBoolean("revelada").orElse(false);
			boolean modoLote = "LOTE_ESCOLHA".equals(prepPub.getString("modoCapitaes").orElse(""));
			boolean escolhaPendente = !preparacaoRevelada && !modoLote
					&& prepPriv.getObject("decisaoPendente").isPresent();
			boolean escolhaRegistrada = !preparacaoRevelada && !escolhaPendente
					&& prepPriv.getObject("navio").isPresent();
			mostrarEscolha = escolhaPendente;
			corpoLayout.show(corpoHost, mostrarEscolha ? "escolha" : "normal");
			if (sul != null) {
				sul.setVisible(!mostrarEscolha);
			}
			botaoEscuna.setEnabled(mostrarEscolha);
			botaoCaravela.setEnabled(mostrarEscolha);

			ObjetoApresentacao navio = objeto(recursos, "navio");
			if (navio == null) {
				navio = objeto(prepPriv, "navio");
			}
			if (navio == null) {
				navio = prepPub.getObject("navios")
						.flatMap(navios -> navios.getObject(jogadorId))
						.orElse(null);
			}
			ObjetoApresentacao locais = objeto(recursos, "locaisImpacto");
			if (locais == null && navio != null) {
				locais = objeto(navio, "locaisImpacto");
			}
			ObjetoApresentacao danos = objeto(recursos, "danos");
			int tripulacaoAtual = recursos.getNumber("tripulacaoAtual").map(BigDecimal::intValue).orElse(-1);
			List<BarrasNavio.Linha> linhas = new ArrayList<>();
			int totalDanos = 0;
			for (int i = 0; i < LOCAIS.length; i++) {
				LocalImpacto local = LOCAIS[i];
				int maximo = maximoLocal(local, locais, navio);
				int dano = danoLocal(danos, local);
				int atual = local == LocalImpacto.TRIPULACAO && tripulacaoAtual >= 0
						? Math.min(maximo, Math.max(0, tripulacaoAtual))
						: Math.max(0, maximo - dano);
				dano = Math.max(0, maximo - atual);
				totalDanos += dano;
				linhas.add(new BarrasNavio.Linha(LOCAIS_ROTULOS[i], atual, maximo,
						Math.min(dano, Math.max(0, BarrasNavio.TOTAL_SLOTS - atual))));
			}
			barras.definir(linhas);
			int corJogador = ArtesMermar.corJogador(publica, jogadorId);
			botaoEscuna.definirSprite(ArtesMermar.navio(corJogador, TipoNavio.ESCUNA.rotulo()));
			botaoCaravela.definirSprite(ArtesMermar.navio(corJogador, TipoNavio.CARAVELA.rotulo()));
			if (navio == null || navio.isEmpty()) {
				tipo = "—";
				tipoLabel.setText("Aguardando embarcação");
				manobrabilidadeValor.setText("—");
				iconeNavio.definirSprite(null);
			} else {
				tipo = navio.getString("tipoRotulo").orElse("");
				if (tipo.isBlank()) {
					tipo = navio.getString("tipo").orElse("—");
				}
				tipoLabel.setText(tipo);
				manobrabilidadeValor.setText(String.valueOf(inteiro(navio, "manobrabilidade")));
				iconeNavio.definirSprite(ArtesMermar.navio(corJogador, tipo));
			}
			if (mostrarEscolha) {
				status = "Escolha pendente";
			} else if (escolhaRegistrada) {
				status = "Escolha registrada";
			} else if (navio == null || navio.isEmpty()) {
				status = "Sem dados";
			} else {
				status = totalDanos == 0 ? "Sem danos" : "Com danos (" + totalDanos + ")";
			}
			cabecalho.definirDireita(status);
			subtituloLabel.setText(mostrarEscolha ? "Escolha secreta"
					: escolhaRegistrada ? "Escolha registrada — aguardando revelação" : "Seu navio atual");
			ouroValor.setText(String.valueOf(inteiro(recursos, "ouro")));
			definirEquipamento(recursos);
			conteudoABordo.atualizar(recursos, publica, prepPriv);
			revalidate();
			repaint();
		}

		private static CaixaHabilidade criarCaixaEquipamento(String titulo, FaixaTokens tokens,
				TextoQuebrado mensagemVazia) {
			Paleta p = Paleta.atual();
			CaixaHabilidade caixa = new CaixaHabilidade();
			JLabel tituloLabel = new JLabel(titulo);
			tituloLabel.setFont(fonteBase(Font.BOLD, 10f));
			tituloLabel.setForeground(p.ouro());
			tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(tituloLabel);
			caixa.add(Box.createVerticalStrut(2));
			tokens.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(tokens);
			mensagemVazia.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(mensagemVazia);
			return caixa;
		}

		private void definirEquipamento(ObjetoApresentacao recursos) {
			Paleta p = Paleta.atual();
			ListaApresentacao mods = recursos == null ? ListaApresentacao.empty()
					: recursos.getArray("modificacoes").orElse(ListaApresentacao.empty());
			ListaApresentacao armas = recursos == null ? ListaApresentacao.empty()
					: recursos.getArray("armasEspeciais").orElse(ListaApresentacao.empty());
			List<String> rotulosMods = new ArrayList<>();
			List<TokenEquipamento> tokensMods = new ArrayList<>();
			for (ValorApresentacao valor : mods.values()) {
				String rotulo = rotuloModificacao(valor);
				if (rotulo.isBlank()) {
					continue;
				}
				rotulosMods.add(rotulo);
				TipoModificacao tipo = tipoModificacao(valor);
				String chave = tipo != null ? tipo.name() : chaveValor(valor, rotulo);
				BufferedImage imagem = tipo == null ? null : ArtesMermar.tokenModificacao(tipo);
				String dica = tipo == null ? rotulo : tipo.rotulo() + " — " + tipo.efeito();
				tokensMods.add(new TokenEquipamento("tokenMelhoria:" + chave, rotulo, dica, imagem));
			}
			List<String> rotulosArmas = new ArrayList<>();
			List<TokenEquipamento> tokensArmas = new ArrayList<>();
			for (ValorApresentacao valor : armas.values()) {
				String rotulo = rotuloArmaEspecial(catalogo, valor);
				if (rotulo.isBlank()) {
					continue;
				}
				rotulosArmas.add(rotulo);
				ArmasEspeciais.Tipo tipo = tipoArmaEspecial(catalogo, valor);
				String chave = tipo != null ? tipo.name() : chaveValor(valor, rotulo);
				BufferedImage imagem = tipo == null ? null : ArtesMermar.tokenArmaEspecial(tipo);
				String dica = tipo == null ? rotulo : tipo.rotulo() + " — " + tipo.descricao();
				tokensArmas.add(new TokenEquipamento("tokenArmaEspecial:" + chave, rotulo, dica, imagem));
			}
			melhoriasResumo = rotulosMods.isEmpty() ? "Nenhuma" : String.join(", ", rotulosMods);
			armasResumo = rotulosArmas.isEmpty() ? "Nenhuma" : String.join(", ", rotulosArmas);
			melhoriasTokens.definir(tokensMods);
			melhoriasTokens.setVisible(!tokensMods.isEmpty());
			melhoriasTexto.definir("Nenhuma melhoria instalada.", fonteBase(Font.PLAIN, 10f), p.suave());
			melhoriasTexto.setVisible(tokensMods.isEmpty());
			armasTokens.definir(tokensArmas);
			armasTokens.setVisible(!tokensArmas.isEmpty());
			armasTexto.definir("Nenhuma arma especial a bordo.", fonteBase(Font.PLAIN, 10f), p.suave());
			armasTexto.setVisible(tokensArmas.isEmpty());
		}

		JTabbedPane abasABordo() {
			return abas;
		}

		String textoAba(int indice) {
			if (indice == 0) {
				return resumo();
			}
			return conteudoABordo.textoAba(indice);
		}

		String resumo() {
			return tipo + " | " + status + " | " + barras.resumo() + " | Manobrabilidade "
					+ manobrabilidadeValor.getText() + " | Ouro a bordo " + ouroValor.getText()
					+ " | Melhorias: " + melhoriasResumo + " | Armas especiais: " + armasResumo;
		}

		private static final class BotaoTokenNavio extends JButton {

			private static final long serialVersionUID = 1L;
			private final TipoNavio navio;
			private transient BufferedImage sprite;

			BotaoTokenNavio(TipoNavio navio) {
				super(navio.rotulo());
				this.navio = navio;
				setName("escolherNavio" + navio.name());
				setContentAreaFilled(false);
				setBorderPainted(false);
				setFocusPainted(false);
				setOpaque(false);
				setRolloverEnabled(true);
				setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				setPreferredSize(new Dimension(150, 122));
				setMinimumSize(new Dimension(130, 110));
				setToolTipText("Escolher " + navio.rotulo());
			}

			void definirSprite(BufferedImage novo) {
				sprite = novo;
				repaint();
			}

			@Override
			protected void paintComponent(Graphics g) {
				Paleta p = Paleta.atual();
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				int w = getWidth();
				int h = getHeight();
				boolean hover = getModel().isRollover() || getModel().isPressed();
				g2.setColor(Paleta.misturar(p.cartaoInterno(), p.ouro(), hover ? 0.18 : 0.0));
				g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
				g2.setColor(hover ? p.ouro() : p.borda());
				g2.setStroke(new BasicStroke(hover ? 2f : 1f));
				g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
				int areaAltura = h - 28;
				if (sprite != null) {
					g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
							RenderingHints.VALUE_INTERPOLATION_BILINEAR);
					double escala = Math.min((w - 20.0) / sprite.getWidth(), (areaAltura - 12.0) / sprite.getHeight());
					int largura = (int) Math.round(sprite.getWidth() * escala);
					int altura = (int) Math.round(sprite.getHeight() * escala);
					g2.drawImage(sprite, (w - largura) / 2,
							6 + (areaAltura - 12 - altura) / 2, largura, altura, null);
				} else {
					desenharNavioFallback(g2, w / 2.0, 6 + areaAltura / 2.0, p.ouro());
				}
				g2.setFont(fonteBase(Font.BOLD, 11f));
				g2.setColor(isEnabled() ? (hover ? p.ouro() : p.texto()) : p.suave());
				FontMetrics fm = g2.getFontMetrics();
				String rotulo = getText() == null ? navio.rotulo() : getText();
				g2.drawString(rotulo, (w - fm.stringWidth(rotulo)) / 2, h - 9);
				g2.dispose();
			}

			private static void desenharNavioFallback(Graphics2D g2, double cx, double cy, Color cor) {
				double s = 18;
				g2.setColor(cor);
				g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				Path2D.Double casco = new Path2D.Double();
				casco.moveTo(cx - s, cy + s * 0.15);
				casco.lineTo(cx + s, cy + s * 0.15);
				casco.lineTo(cx + s * 0.62, cy + s * 0.65);
				casco.lineTo(cx - s * 0.62, cy + s * 0.65);
				casco.closePath();
				g2.draw(casco);
				g2.drawLine((int) cx, (int) (cy - s * 0.95), (int) cx, (int) (cy + s * 0.15));
				Path2D.Double vela = new Path2D.Double();
				vela.moveTo(cx + 2, cy - s * 0.9);
				vela.lineTo(cx + s * 0.75, cy - s * 0.05);
				vela.lineTo(cx + 2, cy - s * 0.05);
				vela.closePath();
				g2.fill(vela);
			}
		}
	}

	private static final class FaixaTokens extends JPanel {

		private static final long serialVersionUID = 1L;
		private static final int ESPACO = 4;
		private static final int LARGURA_PADRAO = 320;

		FaixaTokens(String nome) {
			setName(nome);
			setOpaque(false);
			setLayout(null);
		}

		void definir(List<TokenEquipamento> tokens) {
			removeAll();
			if (tokens != null) {
				for (TokenEquipamento token : tokens) {
					add(token);
				}
			}
			revalidate();
			repaint();
		}

		private int larguraDisponivel() {
			return getWidth() > 0 ? getWidth() : LARGURA_PADRAO;
		}

		@Override
		public void setBounds(int x, int y, int w, int h) {
			boolean larguraMudou = w != getWidth();
			super.setBounds(x, y, w, h);
			if (larguraMudou && getParent() != null) {
				getParent().revalidate();
			}
		}

		@Override
		public Dimension getPreferredSize() {
			int largura = larguraDisponivel();
			return new Dimension(largura, alturaPara(largura));
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		@Override
		public void doLayout() {
			posicionar(larguraDisponivel(), true);
		}

		private int alturaPara(int largura) {
			return posicionar(largura, false);
		}

		private int posicionar(int largura, boolean aplicarBounds) {
			int x = 0;
			int y = 0;
			int alturaLinha = 0;
			for (Component componente : getComponents()) {
				Dimension tamanho = componente.getPreferredSize();
				if (x > 0 && x + tamanho.width > largura) {
					x = 0;
					y += alturaLinha + ESPACO;
					alturaLinha = 0;
				}
				if (aplicarBounds) {
					componente.setBounds(x, y, tamanho.width, tamanho.height);
				}
				x += tamanho.width + ESPACO;
				alturaLinha = Math.max(alturaLinha, tamanho.height);
			}
			return y + alturaLinha;
		}
	}

	private static final class TokenEquipamento extends JComponent {

		private static final long serialVersionUID = 1L;
		private static final int LADO_IMAGEM = 72;
		private static final int LARGURA = 84;
		private static final int ALTURA_LEGENDA = 24;
		private static final int ALTURA = LADO_IMAGEM + 4 + ALTURA_LEGENDA;

		private final transient BufferedImage imagem;
		private final String legenda;
		private boolean hover;

		TokenEquipamento(String nome, String legenda, String dica, BufferedImage imagem) {
			setName(nome);
			this.imagem = imagem;
			this.legenda = legenda == null ? "" : legenda;
			setToolTipText(dica);
			setOpaque(false);
			setPreferredSize(new Dimension(LARGURA, ALTURA));
			setMinimumSize(new Dimension(LARGURA, ALTURA));
			setMaximumSize(new Dimension(LARGURA, ALTURA));
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e) {
					hover = true;
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent e) {
					hover = false;
					repaint();
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
					RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			int x = (getWidth() - LADO_IMAGEM) / 2;
			if (imagem != null) {
				g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
						RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				g2.drawImage(imagem, x, 0, LADO_IMAGEM, LADO_IMAGEM, null);
			} else {
				desenharFallback(g2, x, p);
			}
			if (hover) {
				g2.setColor(p.ouro());
				g2.setStroke(new BasicStroke(1.6f));
				g2.drawOval(x - 1, -1, LADO_IMAGEM + 1, LADO_IMAGEM + 1);
			}
			desenharLegenda(g2, p);
			g2.dispose();
		}

		private void desenharFallback(Graphics2D g2, int x, Paleta p) {
			g2.setColor(p.cartaoInterno());
			g2.fillOval(x, 0, LADO_IMAGEM - 1, LADO_IMAGEM - 1);
			g2.setColor(p.ouro());
			g2.setStroke(new BasicStroke(1.2f));
			g2.drawOval(x, 0, LADO_IMAGEM - 1, LADO_IMAGEM - 1);
			String inicial = legenda.isBlank() ? "?"
					: new String(Character.toChars(Character.toUpperCase(legenda.codePointAt(0))));
			g2.setFont(new Font(Font.SERIF, Font.BOLD, 26));
			g2.setColor(p.texto());
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(inicial, x + (LADO_IMAGEM - fm.stringWidth(inicial)) / 2,
					(LADO_IMAGEM - fm.getHeight()) / 2 + fm.getAscent());
		}

		private void desenharLegenda(Graphics2D g2, Paleta p) {
			if (legenda.isBlank()) {
				return;
			}
			Font fonte = fonteBase(Font.PLAIN, 8.5f);
			FontRenderContext frc = new FontRenderContext(null, true, true);
			AttributedString atribuida = new AttributedString(legenda);
			atribuida.addAttribute(TextAttribute.FONT, fonte);
			atribuida.addAttribute(TextAttribute.FOREGROUND, p.texto());
			LineBreakMeasurer medidor = new LineBreakMeasurer(atribuida.getIterator(), frc);
			int largura = getWidth();
			int linhas = 0;
			float y = LADO_IMAGEM + 4 + fonte.getSize();
			while (medidor.getPosition() < legenda.length() && linhas < 2) {
				TextLayout layout = medidor.nextLayout(Math.max(16, largura));
				layout.draw(g2, (largura - layout.getAdvance()) / 2f, y);
				y += layout.getAscent() + layout.getDescent();
				linhas++;
			}
		}
	}

	static final class CartaoZona extends Cartao {

		private static final long serialVersionUID = 1L;

		private final Catalogo catalogo;
		private final Cabecalho cabecalho = new Cabecalho("ZONA ATUAL", "Sem posição", false);
		private final IconeZona icone = new IconeZona();
		private final JLabel nomeLabel = new JLabel("Aguardando zona");
		private final JLabel localLabel = new JLabel("Posição do navio · —");
		private final TextoQuebrado habTexto = new TextoQuebrado();
		private final JLabel demandaIcone = new JLabel();
		private final TextoQuebrado demandaTexto = new TextoQuebrado();
		private final TextoQuebrado modificacaoTexto = new TextoQuebrado();

		private final Consumer<String> aoAbrirMenuZona;
		private String nome = "—";
		private String local = "—";
		private String habilidade = "";
		private String demanda = "";
		private String modificacao = "";
		private String zonaIdAtual = "";

		CartaoZona(Catalogo catalogo, Consumer<String> aoAbrirMenuZona) {
			this.catalogo = catalogo;
			this.aoAbrirMenuZona = aoAbrirMenuZona;
			setLayout(new BorderLayout());
			add(cabecalho, BorderLayout.NORTH);

			Paleta p = Paleta.atual();
			JPanel corpo = new JPanel();
			corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
			corpo.setOpaque(false);
			corpo.setBorder(BorderFactory.createEmptyBorder(7, 10, 9, 10));

			JPanel identidade = painelEsticavelX();
			icone.setAlignmentY(Component.CENTER_ALIGNMENT);
			identidade.add(icone);
			identidade.add(Box.createHorizontalStrut(8));

			JPanel textos = new JPanel();
			textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
			textos.setOpaque(false);
			nomeLabel.setFont(new Font(Font.SERIF, Font.PLAIN, 15));
			nomeLabel.setForeground(p.texto());
			nomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			localLabel.setFont(fonteBase(Font.PLAIN, 10f));
			localLabel.setForeground(p.suave());
			localLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			textos.add(nomeLabel);
			textos.add(Box.createVerticalStrut(1));
			textos.add(localLabel);
			textos.setAlignmentY(Component.CENTER_ALIGNMENT);
			identidade.add(textos);
			icone.setName("iconeZona");
			nomeLabel.setName("nomeZona");
			tornarClicavel(icone);
			tornarClicavel(nomeLabel);
			corpo.add(identidade);
			corpo.add(Box.createVerticalStrut(7));

			corpo.add(caixa("Habilidade da zona", habTexto, true));
			corpo.add(Box.createVerticalStrut(5));
			corpo.add(caixaPorto());
			add(corpo, BorderLayout.CENTER);
			atualizarVazio(p);
		}

		private JPanel caixa(String titulo, TextoQuebrado texto, boolean destaque) {
			CaixaHabilidade caixa = new CaixaHabilidade();
			JLabel tituloLabel = new JLabel(titulo);
			tituloLabel.setFont(fonteBase(Font.BOLD, 10f));
			tituloLabel.setForeground(destaque ? Paleta.atual().ouro() : Paleta.atual().texto());
			tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(tituloLabel);
			caixa.add(Box.createVerticalStrut(1));
			texto.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(texto);
			return caixa;
		}

		private JPanel caixaPorto() {
			CaixaHabilidade caixa = new CaixaHabilidade();
			Paleta p = Paleta.atual();
			JLabel tituloDemanda = new JLabel("Demanda");
			tituloDemanda.setFont(fonteBase(Font.BOLD, 10f));
			tituloDemanda.setForeground(p.ouro());
			tituloDemanda.setAlignmentX(Component.LEFT_ALIGNMENT);
			JPanel cabecalhoDemanda = painelEsticavelX();
			cabecalhoDemanda.add(tituloDemanda);
			cabecalhoDemanda.add(Box.createHorizontalStrut(6));
			demandaIcone.setVisible(false);
			cabecalhoDemanda.add(demandaIcone);
			caixa.add(cabecalhoDemanda);
			caixa.add(Box.createVerticalStrut(1));
			demandaTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(demandaTexto);
			caixa.add(Box.createVerticalStrut(5));
			JLabel tituloModificacao = new JLabel("Modificação à venda");
			tituloModificacao.setFont(fonteBase(Font.BOLD, 10f));
			tituloModificacao.setForeground(p.ouro());
			tituloModificacao.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(tituloModificacao);
			caixa.add(Box.createVerticalStrut(1));
			modificacaoTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(modificacaoTexto);
			return caixa;
		}

		private void tornarClicavel(JComponent componente) {
			componente.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			componente.setToolTipText("Abrir menu flutuante da zona atual");
			componente.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e) {
					if (SwingUtilities.isLeftMouseButton(e) && !zonaIdAtual.isBlank()
							&& aoAbrirMenuZona != null) {
						aoAbrirMenuZona.accept(zonaIdAtual);
					}
				}
			});
		}

		String zonaId() {
			return zonaIdAtual;
		}

		private void atualizarVazio(Paleta p) {
			nome = "—";
			local = "—";
			zonaIdAtual = "";
			habilidade = "A posição do navio aparecerá quando a partida começar.";
			demanda = "—";
			modificacao = "—";
			nomeLabel.setText("Aguardando zona");
			localLabel.setText("Posição do navio · —");
			cabecalho.definirDireita("Sem posição");
			icone.definir("");
			habTexto.definir(habilidade, fonteBase(Font.PLAIN, 10f), p.suave());
			demandaIcone.setIcon(null);
			demandaIcone.setVisible(false);
			demandaTexto.definir(demanda, fonteBase(Font.PLAIN, 10f), p.suave());
			modificacaoTexto.definir(modificacao, fonteBase(Font.PLAIN, 10f), p.suave());
		}

		void atualizar(ObjetoApresentacao publica, ObjetoApresentacao privada, ObjetoApresentacao recursos, String jogadorId) {
			Paleta p = Paleta.atual();
			ObjetoApresentacao posicao = publica.getObject("posicoes")
					.flatMap(posicoes -> posicoes.getObject(jogadorId)).orElse(null);
			if (posicao == null && recursos != null) {
				posicao = objeto(recursos, "posicao");
			}
			String zonaId = posicao == null ? "" : posicao.getString("zona").orElse("");
			String portoId = posicao == null ? "" : posicao.getString("porto").orElse("");
			boolean emPorto = posicao != null && "PORTO".equalsIgnoreCase(posicao.getString("local").orElse(""));
			if (zonaId.isBlank()) {
				atualizarVazio(p);
				return;
			}
			zonaIdAtual = zonaId;
			ObjetoApresentacao zonaJson = localizarZona(publica, zonaId);
			ZonaMapa zonaCatalogo = zonaDoCatalogo(zonaId);
			nome = zonaJson != null ? zonaJson.getString("nome").orElse(zonaId)
					: (zonaCatalogo != null ? zonaCatalogo.nome() : zonaId);
			String efeito = zonaJson != null ? zonaJson.getString("efeitoLocal").orElse("")
					: (zonaCatalogo != null ? zonaCatalogo.efeitoLocal() : "");
			boolean efeitoConfirmado = zonaJson != null ? zonaJson.getBoolean("efeitoConfirmado").orElse(false)
					: (zonaCatalogo != null && zonaCatalogo.efeitoConfirmado());
			String nacionalidade = zonaJson != null ? zonaJson.getString("nacionalidade").orElse("")
					: (zonaCatalogo != null ? zonaCatalogo.nacao().name() : "");
			boolean possuiPorto = zonaJson != null ? zonaJson.getBoolean("possuiPorto").orElse(!portoId.isBlank())
					: (zonaCatalogo != null && zonaCatalogo.possuiPorto());
			ObjetoApresentacao portoJson = localizarPorto(publica, zonaId, portoId);

			habilidade = efeito.isBlank() ? "Efeito local não confirmado no catálogo." : efeito;
			if (!efeito.isBlank() && !efeitoConfirmado
					&& !habilidade.toLowerCase(Locale.ROOT).contains("não confirmado")) {
				habilidade += " (não confirmado)";
			}
			String nomePorto = portoJson != null
					? portoJson.getString("nome").orElse(portoJson.getString("id").orElse(""))
					: "";
			String localPorto = emPorto
					? "no porto " + (!portoId.isBlank() ? portoId : nomePorto)
					: "no mar";
			local = nome + " (" + zonaId + ") · " + localPorto
					+ (!nacionalidade.isBlank() && !"DESCONHECIDA".equalsIgnoreCase(nacionalidade)
							? " · " + nacionalidade : "");
			nomeLabel.setText(nome);
			localLabel.setText(local);
			cabecalho.definirDireita(emPorto ? "No porto" : "No mar");
			icone.definir(nome);
			habTexto.definir(habilidade, fonteBase(Font.PLAIN, 10f), p.texto());
			demanda = textoDemanda(privada, portoJson, portoId, possuiPorto);
			modificacao = textoModificacao(portoJson, possuiPorto);
			Icon iconeDemanda = iconeDemanda(portoJson);
			demandaIcone.setIcon(iconeDemanda);
			demandaIcone.setVisible(iconeDemanda != null);
			demandaTexto.definir(demanda, fonteBase(Font.PLAIN, 10f), p.texto());
			modificacaoTexto.definir(modificacao, fonteBase(Font.PLAIN, 10f), p.texto());
			revalidate();
			repaint();
		}

		private String textoDemanda(ObjetoApresentacao privada, ObjetoApresentacao portoJson, String portoId, boolean possuiPorto) {
			if (portoJson == null) {
				return possuiPorto ? "Aguardando dados do porto." : "Zona sem porto.";
			}
			String idPorto = portoJson.getString("id").orElse(portoId);
			ObjetoApresentacao demandaJson = portoJson.getObject("demanda").orElse(ObjetoApresentacao.empty());
			boolean revelada = demandaJson.getBoolean("revelada").orElse(false);
			String mercadoria = demandaJson.getString("mercadoria").orElse("");
			String nomeDemanda = mercadoria.isBlank() ? "" : TokensCarga.nome(mercadoria);
			if (demandaUsadaNesteTurno(privada, idPorto)) {
				if (revelada && !nomeDemanda.isBlank()) {
					return "Já usada neste turno; a próxima demanda é " + nomeDemanda + ".";
				}
				return "Já usada neste turno; a próxima demanda está "
						+ (revelada ? "revelada." : "virada para baixo.");
			}
			if (revelada) {
				if (!nomeDemanda.isBlank()) {
					return "Disponível: " + nomeDemanda;
				}
				String descricao = demandaJson.getString("descricao").orElse("");
				String id = demandaJson.getString("id").orElse("");
				if (descricao.isBlank() && id.isBlank()) {
					return "Sem demanda disponível (já usada ou reserva vazia).";
				}
				String texto = descricao.isBlank() ? id : descricao;
				return "Disponível: " + texto;
			}
			return "Presente, virada para baixo (oculta).";
		}

		private Icon iconeDemanda(ObjetoApresentacao portoJson) {
			if (portoJson == null) {
				return null;
			}
			ObjetoApresentacao demandaJson = portoJson.getObject("demanda").orElse(ObjetoApresentacao.empty());
			if (!demandaJson.getBoolean("revelada").orElse(false)) {
				return null;
			}
			String mercadoria = demandaJson.getString("mercadoria").orElse("");
			return mercadoria.isBlank() ? null : TokensCarga.icone(mercadoria, 18);
		}

		private String textoModificacao(ObjetoApresentacao portoJson, boolean possuiPorto) {
			if (portoJson == null) {
				return possuiPorto ? "Aguardando dados do porto." : "Zona sem porto.";
			}
			ObjetoApresentacao modJson = portoJson.getObject("modificacao").orElse(ObjetoApresentacao.empty());
			boolean revelada = modJson.getBoolean("revelada").orElse(false);
			if (!revelada) {
				return "Oculta, virada para baixo.";
			}
			String rotulo = modJson.getString("rotulo").orElse("");
			String efeito = modJson.getString("efeito").orElse("");
			boolean provisoria = modJson.getBoolean("provisorio").orElse(false)
					|| modJson.getBoolean("placeholder").orElse(false);
			String selo = provisoria ? " (PROVISÓRIO)" : "";
			if (!rotulo.isBlank()) {
				return "Pública: " + rotulo + (efeito.isBlank() ? "" : " — " + efeito) + selo;
			}
			String id = modJson.getString("id").orElse("");
			String texto = modJson.getString("texto").orElse("");
			if (!id.isBlank() || !texto.isBlank()) {
				return "Pública: " + (id.isBlank() ? texto : id + (texto.isBlank() ? "" : " — " + texto))
						+ selo;
			}
			return "Nenhuma modificação disponível para venda.";
		}

		private static boolean demandaUsadaNesteTurno(ObjetoApresentacao privada, String portoId) {
			if (privada == null) {
				return false;
			}
			ObjetoApresentacao porto = privada.getObject("porto").orElse(null);
			if (porto == null) {
				return false;
			}
			String id = porto.getString("porto").orElse("");
			if (!portoId.isBlank() && !id.isBlank() && !portoId.equals(id)) {
				return false;
			}
			if (porto.getBoolean("vendasBloqueadas").orElse(false)) {
				return true;
			}
			ListaApresentacao usadas = porto.getArray("atividadesUtilizadas").orElse(ListaApresentacao.empty());
			for (ValorApresentacao valor : usadas.values()) {
				if ("VENDER".equalsIgnoreCase(String.valueOf(valor.toJavaObject()))) {
					return true;
				}
			}
			return false;
		}

		private static ObjetoApresentacao localizarZona(ObjetoApresentacao publica, String zonaId) {
			for (ValorApresentacao valor : publica.getArray("zonas").orElse(ListaApresentacao.empty()).values()) {
				if (valor instanceof ObjetoApresentacao zona && zonaId.equals(zona.getString("id").orElse(""))) {
					return zona;
				}
			}
			return null;
		}

		private static ObjetoApresentacao localizarPorto(ObjetoApresentacao publica, String zonaId, String portoId) {
			ObjetoApresentacao porZona = null;
			for (ValorApresentacao valor : publica.getArray("portos").orElse(ListaApresentacao.empty()).values()) {
				if (!(valor instanceof ObjetoApresentacao porto)) {
					continue;
				}
				String id = porto.getString("id").orElse("");
				if (!portoId.isBlank() && portoId.equals(id)) {
					return porto;
				}
				if (porZona == null && zonaId.equals(porto.getString("zona").orElse(""))) {
					porZona = porto;
				}
			}
			return porZona;
		}

		private ZonaMapa zonaDoCatalogo(String zonaId) {
			if (catalogo == null) {
				return null;
			}
			MapaCatalogo mapa = catalogo.mapa();
			return mapa == null ? null : mapa.zona(zonaId).orElse(null);
		}

		String resumo() {
			return nome + " | " + local + " | Habilidade da zona: " + habilidade
					+ " | Demanda: " + demanda + " | Modificação à venda: " + modificacao;
		}
	}

	private static final class IconeZona extends JComponent {

		private static final long serialVersionUID = 1L;
		private String iniciais = "?";

		IconeZona() {
			setPreferredSize(new Dimension(46, 46));
			setMinimumSize(new Dimension(46, 46));
			setMaximumSize(new Dimension(46, 46));
		}

		void definir(String nome) {
			String limpo = nome == null ? "" : nome.trim();
			if (limpo.isEmpty()) {
				iniciais = "?";
			} else {
				String[] partes = limpo.split("\\s+");
				iniciais = partes.length >= 2
						? (inicial(partes[0]) + inicial(partes[1])).toUpperCase(Locale.ROOT)
						: limpo.substring(0, Math.min(2, limpo.length())).toUpperCase(Locale.ROOT);
			}
			repaint();
		}

		private static String inicial(String parte) {
			return parte.isEmpty() ? "" : parte.substring(0, 1);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int d = Math.min(getWidth(), getHeight());
			g2.setColor(p.cartaoInterno());
			g2.fillOval(0, 0, d - 1, d - 1);
			g2.setColor(p.ouro());
			g2.setStroke(new BasicStroke(1.4f));
			g2.drawOval(0, 0, d - 1, d - 1);
			g2.setFont(new Font(Font.SERIF, Font.PLAIN, 16));
			g2.setColor(p.texto());
			FontMetrics fm = g2.getFontMetrics();
			int x = (d - fm.stringWidth(iniciais)) / 2;
			int y = (d - fm.getHeight()) / 2 + fm.getAscent();
			g2.drawString(iniciais, x, y);
			g2.dispose();
		}
	}

	private static final class ConteudoABordo {

		private final JTabbedPane abas;
		private final PainelLista painelCarga = new PainelLista();
		private final PainelLista painelCartas = new PainelLista();
		private final PainelLista painelMissao = new PainelLista();
		private final PainelLista painelRumor = new PainelLista();
		private final JPanel linhaTesteCarga;
		private final JPanel linhaTesteOuro;
		private final JPanel linhaTesteGloria;
		private final JPanel linhaTesteMissao;
		private final JPanel linhaTesteRumor;
		private Runnable aoResolverMissao;
		private Consumer<EventoJogo> aoEnviarTeste;

		private record CartaTeste(String id, String rotulo) {
			@Override
			public String toString() {
				return rotulo;
			}
		}

		ConteudoABordo(Catalogo catalogo, JTabbedPane abas) {
			this.abas = abas;
			linhaTesteCarga = criarLinhaTeste(catalogo, TipoCarta.CARGA, "adicionarCargaTeste",
					"Adicionar carga (modo teste)");
			linhaTesteOuro = criarLinhaOuroTeste();
			linhaTesteGloria = criarLinhaTeste(catalogo, TipoCarta.GLORIA, "adicionarGloriaTeste",
					"Adicionar glória (modo teste)");
			linhaTesteMissao = criarLinhaTeste(catalogo, TipoCarta.MISSAO, "adicionarMissaoTeste",
					"Adicionar missão (modo teste)");
			linhaTesteRumor = criarLinhaTeste(catalogo, TipoCarta.RUMOR, "adicionarRumorTeste",
					"Adicionar rumor (modo teste)");
			JPanel linhasRecursos = new JPanel(new GridLayout(0, 1));
			linhasRecursos.setOpaque(false);
			linhasRecursos.add(linhaTesteCarga);
			linhasRecursos.add(linhaTesteOuro);
			abas.addTab("Carga 0", comLinhaTeste(painelCarga, linhasRecursos));
			abas.addTab("Cartas de glória 0", comLinhaTeste(painelCartas, linhaTesteGloria));
			abas.addTab("Missão 0", comLinhaTeste(painelMissao, linhaTesteMissao));
			abas.addTab("Rumor 0", comLinhaTeste(painelRumor, linhaTesteRumor));
		}

		private static JPanel comLinhaTeste(JPanel painel, JPanel linhaTeste) {
			JPanel wrapper = new JPanel(new BorderLayout());
			wrapper.setOpaque(false);
			wrapper.add(painel, BorderLayout.CENTER);
			wrapper.add(linhaTeste, BorderLayout.SOUTH);
			return wrapper;
		}

		private JPanel criarLinhaTeste(Catalogo catalogo, TipoCarta tipo, String nomeBotao, String dica) {
			JComboBox<CartaTeste> combo = new JComboBox<>();
			combo.setName("cartaTeste" + tipo.name());
			for (Carta carta : catalogo.cartas(tipo)) {
				String nome = tipo == TipoCarta.CARGA
						? catalogo.mercadoriaDaCarta(carta.id()).map(TokensCarga::nome).orElse("")
						: carta.detalhes().nome();
				String rotulo = nome == null || nome.isBlank() ? carta.id() : carta.id() + " — " + nome;
				combo.addItem(new CartaTeste(carta.id(), rotulo));
			}
			JButton botao = new JButton("Adicionar");
			botao.setName(nomeBotao);
			botao.setToolTipText(dica);
			botao.addActionListener(evento -> {
				CartaTeste escolhida = (CartaTeste) combo.getSelectedItem();
				if (escolhida == null || aoEnviarTeste == null) {
					return;
				}
				aoEnviarTeste.accept(tipo == TipoCarta.CARGA
						? new EventoJogo.AdicionarRecursoTeste("CARGA", escolhida.id(), 1)
						: new EventoJogo.AdicionarCartaTeste(tipo.name(), escolhida.id()));
			});
			JPanel linha = new JPanel(new BorderLayout(6, 0));
			linha.setOpaque(false);
			linha.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));
			linha.add(combo, BorderLayout.CENTER);
			linha.add(botao, BorderLayout.EAST);
			linha.setVisible(false);
			return linha;
		}

		private JPanel criarLinhaOuroTeste() {
			JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
			quantidade.setName("quantidadeOuroTeste");
			JButton botao = new JButton("Adicionar ouro");
			botao.setName("adicionarOuroTeste");
			botao.addActionListener(evento -> {
				try {
					quantidade.commitEdit();
				} catch (java.text.ParseException e) {
					javax.swing.JOptionPane.showMessageDialog(abas, "Informe uma quantidade válida de ouro.",
							"Quantidade inválida", javax.swing.JOptionPane.ERROR_MESSAGE);
					return;
				}
				if (aoEnviarTeste != null) {
					aoEnviarTeste.accept(new EventoJogo.AdicionarRecursoTeste("OURO", "",
							(Integer) quantidade.getValue()));
				}
			});
			JPanel linha = new JPanel(new BorderLayout(6, 0));
			linha.setOpaque(false);
			linha.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));
			linha.add(quantidade, BorderLayout.CENTER);
			linha.add(botao, BorderLayout.EAST);
			linha.setVisible(false);
			return linha;
		}

		void atualizar(ObjetoApresentacao recursos, ObjetoApresentacao publica, ObjetoApresentacao prepPrivada) {
			ObjetoApresentacao fonte = recursos == null || recursos.isEmpty()
					? (prepPrivada == null ? ObjetoApresentacao.empty() : prepPrivada)
					: recursos;
			ListaApresentacao cargas = fonte.getArray("carga").orElse(ListaApresentacao.empty());
			ListaApresentacao cartas = fonte.getArray("cartas").filter(array -> !array.isEmpty())
					.orElseGet(() -> fonte.getArray("cartasGloria").orElse(ListaApresentacao.empty()));
			ObjetoApresentacao missao = objeto(fonte, "missao");
			String cargaEspecialTexto = cargaEspecialMissao(missao);
			String cargaEspecialId = missao == null ? ""
					: missao.getString("cargaEspecialId").orElse("").trim();
			ObjetoApresentacao rumor = objeto(fonte, "rumor");
			ObjetoApresentacao resolucaoRumor = objeto(fonte, "resolucaoRumor");
			ObjetoApresentacao resolucaoGloria = objeto(fonte, "resolucaoGloria");
			int limite = publica.getNumber("limiteMaoGloria").map(BigDecimal::intValue).orElse(4);
			boolean modoTeste = publica.getBoolean("modoTeste").orElse(false);
			linhaTesteCarga.setVisible(modoTeste);
			linhaTesteOuro.setVisible(modoTeste);
			linhaTesteGloria.setVisible(modoTeste);
			linhaTesteMissao.setVisible(modoTeste);
			linhaTesteRumor.setVisible(modoTeste);

			boolean especialNaLista = !cargaEspecialTexto.isBlank() && !cargaEspecialId.isBlank()
					&& cargas.values().stream().anyMatch(valor -> valor instanceof ObjetoApresentacao objeto
							&& cargaEspecialId.equals(objeto.getString("id").orElse("")));
			int totalCarga = cargas.size() + (cargaEspecialTexto.isBlank() ? 0 : 1)
					- (especialNaLista ? 1 : 0);
			abas.setTitleAt(1, "Carga " + totalCarga);
			abas.setTitleAt(2, "Cartas de glória " + cartas.size());
			abas.setTitleAt(3, "Missão " + (missao == null ? 0 : 1));
			abas.setTitleAt(4, "Rumor " + (rumor == null && resolucaoRumor == null ? 0 : 1));

			List<PainelLista.ItemLista> itensCarga = new ArrayList<>();
			if (!cargaEspecialTexto.isBlank()) {
				itensCarga.add(new PainelLista.ItemLista(cargaEspecialTexto, null));
			}
			for (ValorApresentacao valor : cargas.values()) {
				if (especialNaLista && valor instanceof ObjetoApresentacao objeto
						&& cargaEspecialId.equals(objeto.getString("id").orElse(""))) {
					continue;
				}
				itensCarga.add(itemCarga(valor));
			}
			if (itensCarga.isEmpty()) {
				painelCarga.vazio("Nenhuma carga a bordo",
						"Cargas compradas no porto aparecerão aqui, em sua área privada.");
			} else {
				painelCarga.listaCargas(itensCarga, null);
			}

			List<PainelLista.ItemCarta> itensCartas = new ArrayList<>();
			for (ValorApresentacao valor : cartas.values()) {
				itensCartas.add(itemCartaGloria(valor));
			}
			ListaApresentacao especialistas = fonte.getArray("especialistas").orElse(ListaApresentacao.empty());
			for (ValorApresentacao valor : especialistas.values()) {
				if (valor instanceof ObjetoApresentacao objeto) {
					String titulo = tituloCarta(objeto);
					String texto = objeto.getString("texto").orElse("");
					String efeito = rotuloEfeitoEspecialista(
							objeto.getString("tipo").orElse(objeto.getString("efeitoCodigo").orElse("")));
					String selo = efeito.isBlank() ? "Especialista" : "Especialista · " + efeito;
					String regra = regraEspecialista(objeto);
					String descricao = titulo + (texto.isBlank() ? "" : " — " + resumir(texto, 90));
					if (!regra.isBlank()) {
						descricao += "\n" + regra;
					}
					itensCartas.add(new PainelLista.ItemCarta(titulo, resumir(texto, 140), selo,
							descricao + " (" + selo + ")"));
				}
			}
			String rodapeCartas = "Limite normal de cartas de glória na mão: " + limite + ".";
			if (resolucaoGloria != null) {
				rodapeCartas += "\nÚltima carta de glória: " + descreverResolucaoGloria(resolucaoGloria);
			}
			if (itensCartas.isEmpty()) {
				if (resolucaoGloria != null) {
					painelCartas.detalhe("Última carta de glória usada",
							descreverResolucaoGloria(resolucaoGloria));
				} else {
					painelCartas.vazio("Nenhuma carta de glória em mãos",
							"Cartas de glória recebidas aparecerão aqui, em sua área privada.");
				}
			} else {
				painelCartas.cartas(itensCartas, rodapeCartas);
			}

			if (missao == null) {
				painelMissao.vazio("Nenhuma missão em andamento",
						"Missões aceitas no porto aparecerão aqui.");
			} else {
				String tituloMissao = tituloCarta(missao);
				String textoMissao = missao.getString("texto").orElse("");
				String efeitoMissaoAtivo = missao.getString("efeitoAtivoTexto").orElse("").trim();
				if (!efeitoMissaoAtivo.isBlank()) {
					textoMissao += "\n" + efeitoMissaoAtivo;
				}
				int necessarios = missao.getNumber("postosNecessarios").map(BigDecimal::intValue).orElse(0);
				int postos = missao.getNumber("postosEstabelecidos").map(BigDecimal::intValue).orElse(0);
				if (necessarios > 0) {
					textoMissao += "\nPostos estabelecidos: " + postos + "/" + necessarios;
				}
				int eventosNecessarios = missao.getNumber("eventosNecessarios").map(BigDecimal::intValue).orElse(0);
				if (eventosNecessarios > 0) {
					int eventos = missao.getNumber("eventosConcluidos").map(BigDecimal::intValue).orElse(0);
					textoMissao += "\nAlvos derrotados: " + eventos + "/" + eventosNecessarios;
				}
				painelMissao.cartas(List.of(new PainelLista.ItemCarta(tituloMissao, textoMissao, "",
						tituloMissao + (textoMissao.isBlank() ? "" : "\n" + textoMissao))), null);
				if ("PROGRESSO_EM_PORTOS".equals(missao.getString("conclusao").orElse(""))) {
					JButton botao = new JButton(postos < necessarios ? "Estabelecer posto" : "Concluir missão");
					botao.setName("acaoMissao");
					botao.addActionListener(evento -> {
						if (aoResolverMissao != null) {
							aoResolverMissao.run();
						}
					});
					painelMissao.add(botao);
				}
			}

			if (rumor != null) {
				String descricao = rumor.getString("texto").orElse("");
				if (rumor.getBoolean("dadosProvisorios").orElse(false)) {
					descricao += "\nEfeito provisório aplicável";
				}
				String tituloRumor = tituloCarta(rumor);
				painelRumor.cartas(List.of(new PainelLista.ItemCarta(tituloRumor, descricao, "",
						tituloRumor + (descricao.isBlank() ? "" : "\n" + descricao))), null);
			} else if (resolucaoRumor != null) {
				String rumorId = resolucaoRumor.getString("rumorId").orElse("");
				String titulo = "Rumor resolvido" + (rumorId.isBlank() ? "" : " — " + rumorId);
				String detalhe = resolucaoRumor.getString("detalhe").orElse("");
				painelRumor.cartas(List.of(new PainelLista.ItemCarta(titulo, detalhe, "",
						titulo + (detalhe.isBlank() ? "" : "\n" + detalhe))), null);
			} else {
				painelRumor.vazio("Nenhum rumor em mãos",
						"Rumores descobertos aparecerão aqui, em sua área privada.");
			}
			abas.revalidate();
		}

		String textoAba(int indice) {
			return switch (indice) {
				case 1 -> painelCarga.resumo();
				case 2 -> painelCartas.resumo();
				case 3 -> painelMissao.resumo();
				case 4 -> painelRumor.resumo();
				default -> "";
			};
		}
	}

	private static final class CartaoCartaPequena extends JPanel {

		private static final long serialVersionUID = 1L;

		CartaoCartaPequena(PainelLista.ItemCarta item) {
			setName("cartaPequena");
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(7, 26, 8, 10));
			Paleta p = Paleta.atual();
			JPanel topo = painelEsticavelX();
			JLabel tituloLabel = new JLabel(item.titulo());
			tituloLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12f));
			tituloLabel.setForeground(p.texto());
			tituloLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
			topo.add(tituloLabel);
			if (!item.selo().isBlank()) {
				topo.add(Box.createHorizontalGlue());
				JLabel seloLabel = new JLabel(item.selo());
				seloLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 8.5f));
				seloLabel.setForeground(p.ouro());
				seloLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
				topo.add(seloLabel);
			}
			topo.setAlignmentX(Component.LEFT_ALIGNMENT);
			add(topo);
			if (!item.texto().isBlank()) {
				add(Box.createVerticalStrut(2));
				TextoQuebrado texto = new TextoQuebrado();
				texto.setAlignmentX(Component.LEFT_ALIGNMENT);
				texto.definir(item.texto(), EstiloComercioPorto.fonteSans(Font.PLAIN, 10f), p.suave());
				add(texto);
			}
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			g2.setColor(new Color(0, 0, 0, 36));
			g2.fill(new RoundRectangle2D.Double(3, 4, largura - 6, altura - 5, 10, 10));
			RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1, largura - 4, altura - 4, 10, 10);
			g2.setPaint(new GradientPaint(0, 1, new Color(0xF8EED4), 0, Math.max(2, altura - 2),
					new Color(0xE4CFA0)));
			g2.fill(forma);
			g2.setColor(new Color(0x8B6A32));
			g2.setStroke(new BasicStroke(1.4f));
			g2.draw(forma);
			Ellipse2D selo = new Ellipse2D.Double(7, 9, 14, 14);
			g2.setPaint(new GradientPaint(7, 9, new Color(0xD8C094), 21, 23, new Color(0xA8834C)));
			g2.fill(selo);
			g2.setColor(new Color(0x6E5233));
			g2.setStroke(new BasicStroke(1.2f));
			g2.draw(selo);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static final class PainelLista extends JPanel {

		private static final long serialVersionUID = 1L;
		private static final int TOKEN_CARGA_TAMANHO = 20;

		record ItemLista(String texto, Icon icone) {
		}

		record ItemCarta(String titulo, String texto, String selo, String resumo) {
			ItemCarta {
				titulo = titulo == null ? "" : titulo;
				texto = texto == null ? "" : texto;
				selo = selo == null ? "" : selo;
				resumo = resumo == null ? "" : resumo;
			}
		}

		private String resumo = "";

		PainelLista() {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
			setAlignmentX(Component.LEFT_ALIGNMENT);
		}

		String resumo() {
			return resumo;
		}

		void vazio(String titulo, String descricao) {
			limpar();
			Paleta p = Paleta.atual();
			JLabel tituloLabel = new JLabel(titulo);
			tituloLabel.setFont(fonteBase(Font.BOLD, 11f));
			tituloLabel.setForeground(p.texto());
			tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			add(tituloLabel);
			add(Box.createVerticalStrut(1));
			TextoQuebrado texto = new TextoQuebrado();
			texto.setAlignmentX(Component.LEFT_ALIGNMENT);
			texto.definir(descricao, fonteBase(Font.PLAIN, 10.5f), p.suave());
			add(texto);
			resumo = titulo + "\n" + descricao;
			revalidate();
		}

		void cartas(List<ItemCarta> itens, String rodape) {
			limpar();
			Paleta p = Paleta.atual();
			StringBuilder textoCompleto = new StringBuilder();
			for (int i = 0; i < itens.size(); i++) {
				if (i > 0) {
					add(Box.createVerticalStrut(6));
				}
				CartaoCartaPequena cartao = new CartaoCartaPequena(itens.get(i));
				cartao.setAlignmentX(Component.LEFT_ALIGNMENT);
				add(cartao);
				textoCompleto.append(itens.get(i).resumo()).append('\n');
			}
			adicionarRodape(rodape, p, textoCompleto);
			resumo = textoCompleto.toString().trim();
			revalidate();
		}

		void listaCargas(List<ItemLista> itens, String rodape) {
			limpar();
			Paleta p = Paleta.atual();
			StringBuilder textoCompleto = new StringBuilder();
			for (int i = 0; i < itens.size(); i++) {
				if (i > 0) {
					add(Box.createVerticalStrut(3));
				}
				ItemLista item = itens.get(i);
				JLabel linha = new JLabel(item.texto(), item.icone(), SwingConstants.LEFT);
				linha.setFont(fonteBase(Font.PLAIN, 10.5f));
				linha.setForeground(p.texto());
				linha.setIconTextGap(6);
				linha.setAlignmentX(Component.LEFT_ALIGNMENT);
				add(linha);
				textoCompleto.append(item.texto()).append('\n');
			}
			adicionarRodape(rodape, p, textoCompleto);
			resumo = textoCompleto.toString().trim();
			revalidate();
		}

		private void adicionarRodape(String rodape, Paleta p, StringBuilder textoCompleto) {
			if (rodape != null && !rodape.isBlank()) {
				add(Box.createVerticalStrut(4));
				TextoQuebrado rodapeTexto = new TextoQuebrado();
				rodapeTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
				rodapeTexto.definir(rodape, fonteBase(Font.PLAIN, 9.5f), p.suave());
				add(rodapeTexto);
				textoCompleto.append(rodape);
			}
		}

		void detalhe(String titulo, String descricao) {
			limpar();
			Paleta p = Paleta.atual();
			JLabel tituloLabel = new JLabel(titulo);
			tituloLabel.setFont(fonteBase(Font.BOLD, 11f));
			tituloLabel.setForeground(p.texto());
			tituloLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			add(tituloLabel);
			if (descricao != null && !descricao.isBlank()) {
				add(Box.createVerticalStrut(1));
				TextoQuebrado texto = new TextoQuebrado();
				texto.setAlignmentX(Component.LEFT_ALIGNMENT);
				texto.definir(descricao, fonteBase(Font.PLAIN, 10.5f), p.suave());
				add(texto);
			}
			resumo = titulo + (descricao == null || descricao.isBlank() ? "" : "\n" + descricao);
			revalidate();
		}

		private void limpar() {
			removeAll();
			resumo = "";
		}
	}

	private static final class Cabecalho extends JPanel {

		private static final long serialVersionUID = 1L;

		private final JLabel direitaLabel;

		Cabecalho(String titulo, String direita, boolean cadeado) {
			super(new BorderLayout(8, 0));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(7, 10, 6, 10));
			Paleta p = Paleta.atual();
			JLabel tituloLabel = new JLabel(titulo);
			tituloLabel.setFont(fonteComEspacamento(Font.BOLD, 10f, 0.08f));
			tituloLabel.setForeground(p.ouro());
			add(tituloLabel, BorderLayout.WEST);
			Icon icone = cadeado ? new IconeCadeado(p.suave()) : null;
			direitaLabel = new JLabel(direita, icone, SwingConstants.RIGHT);
			direitaLabel.setFont(fonteBase(Font.PLAIN, 9.5f));
			direitaLabel.setForeground(p.suave());
			direitaLabel.setIconTextGap(4);
			add(direitaLabel, BorderLayout.EAST);
		}

		void definirDireita(String texto) {
			direitaLabel.setText(texto);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Paleta p = Paleta.atual();
			g.setColor(p.borda());
			g.drawLine(10, getHeight() - 1, getWidth() - 10, getHeight() - 1);
		}
	}

	private static final class CaixaHabilidade extends JPanel {

		private static final long serialVersionUID = 1L;

		CaixaHabilidade() {
			setOpaque(false);
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setBorder(BorderFactory.createEmptyBorder(5, 9, 5, 8));
			setAlignmentX(Component.LEFT_ALIGNMENT);
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(p.cartaoInterno());
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
			g2.setColor(p.ouro());
			g2.fillRoundRect(0, 0, 3, getHeight(), 3, 3);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static final class Avatar extends JComponent {

		private static final long serialVersionUID = 1L;

		private String inicial = "?";
		private BufferedImage retrato;

		Avatar() {
			setName("avatarCapitao");
			setPreferredSize(new Dimension(72, 72));
			setMinimumSize(new Dimension(72, 72));
			setMaximumSize(new Dimension(72, 72));
		}

		void definirAoClique(Runnable aoClicar) {
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText("Abrir menu flutuante de ações");
			if (aoClicar == null) {
				return;
			}
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e) {
					if (SwingUtilities.isLeftMouseButton(e)) {
						aoClicar.run();
					}
				}
			});
		}

		void definirRetrato(String nome, BufferedImage novoRetrato) {
			String limpo = nome == null ? "" : nome.trim();
			inicial = limpo.isEmpty() ? "?"
					: new String(Character.toChars(Character.toUpperCase(limpo.codePointAt(0))));
			retrato = novoRetrato;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int d = Math.min(getWidth(), getHeight());
			if (retrato != null) {
				g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				g2.drawImage(retrato, 0, 0, d, d, null);
			} else {
				g2.setColor(p.cartaoInterno());
				g2.fillOval(0, 0, d - 1, d - 1);
				g2.setFont(new Font(Font.SERIF, Font.PLAIN, 18));
				g2.setColor(p.texto());
				FontMetrics fm = g2.getFontMetrics();
				int x = (d - fm.stringWidth(inicial)) / 2;
				int y = (d - fm.getHeight()) / 2 + fm.getAscent();
				g2.drawString(inicial, x, y);
			}
			g2.setColor(p.ouro());
			g2.setStroke(new BasicStroke(1.4f));
			g2.drawOval(0, 0, d - 1, d - 1);
			g2.dispose();
		}
	}

	private static final class Habilidades extends JComponent {

		private static final long serialVersionUID = 1L;

		private int[] valores = { 0, 0, 0, 0 };

		Habilidades() {
			setOpaque(false);
		}

		void definir(int... novos) {
			valores = novos == null || novos.length < 4 ? new int[] { 0, 0, 0, 0 } : novos.clone();
			repaint();
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(240, 36);
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, 36);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int largura = getWidth();
			int coluna = Math.max(1, largura / 4);
			for (int i = 0; i < 4; i++) {
				if (i > 0) {
					g2.setColor(p.borda());
					g2.drawLine(i * coluna, 4, i * coluna, Math.max(5, getHeight() - 4));
				}
				int centro = i * coluna + coluna / 2;
				g2.setFont(fonteBase(Font.BOLD, 13.5f));
				g2.setColor(p.ouro());
				desenharCentrado(g2, String.valueOf(valores[i]), centro, 15);
				g2.setFont(fonteBase(Font.PLAIN, 9f));
				g2.setColor(p.suave());
				desenharCentrado(g2, PERICIAS_ROTULOS[i], centro, 30);
			}
			g2.dispose();
		}
	}

	private static final class BarrasNavio extends JComponent {

		private static final long serialVersionUID = 1L;
		private static final int TOTAL_SLOTS = 5;
		private static final int ALTURA_LINHA = 18;

		private List<Linha> linhas = List.of();

		record Linha(String rotulo, int atual, int maximo, int dano) {
		}

		BarrasNavio() {
			setOpaque(false);
		}

		void definir(List<Linha> novas) {
			linhas = novas == null ? List.of() : List.copyOf(novas);
			revalidate();
			repaint();
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(240, Math.max(ALTURA_LINHA, linhas.size() * ALTURA_LINHA));
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int largura = getWidth();
			int larguraRotulo = 72;
			int larguraValor = 32;
			int inicioPips = larguraRotulo;
			int fimPips = Math.max(inicioPips + 20, largura - larguraValor - 8);
			int gap = 4;
			int larguraPip = Math.max(8, (fimPips - inicioPips - gap * (TOTAL_SLOTS - 1)) / TOTAL_SLOTS);
			for (int i = 0; i < linhas.size(); i++) {
				Linha linha = linhas.get(i);
				int base = i * ALTURA_LINHA + 12;
				g2.setFont(fonteBase(Font.PLAIN, 10.5f));
				g2.setColor(p.texto());
				g2.drawString(linha.rotulo(), 0, base);
				int yPip = i * ALTURA_LINHA + 5;
				int alturaPip = 7;
				int danoPips = Math.max(0, Math.min(linha.dano(), Math.max(0, TOTAL_SLOTS - linha.atual())));
				for (int k = 0; k < TOTAL_SLOTS; k++) {
					int x = inicioPips + k * (larguraPip + gap);
					if (k < linha.atual()) {
						g2.setColor(p.ouro());
					} else if (k < linha.atual() + danoPips) {
						g2.setColor(p.vermelho());
					} else {
						g2.setColor(p.trilho());
					}
					g2.fillRoundRect(x, yPip, larguraPip, alturaPip, 4, 4);
				}
				String valor = linha.atual() + "/" + linha.maximo();
				g2.setFont(fonteBase(Font.BOLD, 10.5f));
				g2.setColor(p.texto());
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(valor, largura - fm.stringWidth(valor), base);
			}
			g2.dispose();
		}

		String resumo() {
			List<String> partes = new ArrayList<>();
			for (Linha linha : linhas) {
				partes.add(linha.rotulo() + " " + linha.atual() + "/" + linha.maximo());
			}
			return String.join(", ", partes);
		}
	}

	private static final class IconeNavio extends JComponent {

		private static final long serialVersionUID = 1L;

		private BufferedImage sprite;

		IconeNavio() {
			setPreferredSize(new Dimension(58, 48));
			setMinimumSize(new Dimension(58, 48));
			setMaximumSize(new Dimension(58, 48));
		}

		void definirSprite(BufferedImage novoSprite) {
			sprite = novoSprite;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			g2.setColor(p.cartaoInterno());
			g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
			g2.setColor(p.borda());
			g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
			if (sprite != null) {
				g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				int margem = 4;
				double larguraDisponivel = w - margem * 2.0;
				double alturaDisponivel = h - margem * 2.0;
				double escala = Math.min(larguraDisponivel / sprite.getWidth(), alturaDisponivel / sprite.getHeight());
				int largura = (int) Math.round(sprite.getWidth() * escala);
				int altura = (int) Math.round(sprite.getHeight() * escala);
				g2.drawImage(sprite, (w - largura) / 2, (h - altura) / 2, largura, altura, null);
			} else {
				g2.setColor(p.ouro());
				g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				Path2D casco = new Path2D.Double();
				casco.moveTo(w * 0.24, h * 0.62);
				casco.lineTo(w * 0.78, h * 0.62);
				casco.lineTo(w * 0.68, h * 0.74);
				casco.lineTo(w * 0.34, h * 0.74);
				casco.closePath();
				g2.draw(casco);
				g2.drawLine((int) (w * 0.51), (int) (h * 0.20), (int) (w * 0.51), (int) (h * 0.62));
				Path2D velaEsquerda = new Path2D.Double();
				velaEsquerda.moveTo(w * 0.51, h * 0.24);
				velaEsquerda.lineTo(w * 0.51, h * 0.55);
				velaEsquerda.lineTo(w * 0.32, h * 0.55);
				velaEsquerda.closePath();
				g2.fill(velaEsquerda);
				Path2D velaDireita = new Path2D.Double();
				velaDireita.moveTo(w * 0.53, h * 0.30);
				velaDireita.lineTo(w * 0.53, h * 0.55);
				velaDireita.lineTo(w * 0.70, h * 0.55);
				velaDireita.closePath();
				g2.fill(velaDireita);
			}
			g2.dispose();
		}
	}

	/** Indicadores de ouro disponível e ações restantes, no estilo do cabeçalho do estaleiro. */
	private static final class EstatisticasTurno extends JComponent {

		private static final long serialVersionUID = 1L;
		static final int ACOES_POR_TURNO = Turno.ACOES_PRINCIPAIS;
		private static final int LARGURA = 178;
		private static final int ALTURA = 42;

		private int ouro;
		private int acoesRestantes;

		EstatisticasTurno() {
			setOpaque(false);
			setPreferredSize(new Dimension(LARGURA, ALTURA));
			setMinimumSize(new Dimension(LARGURA, ALTURA));
			setMaximumSize(new Dimension(LARGURA, ALTURA));
		}

		void definir(int novoOuro, int novasAcoesRestantes) {
			ouro = Math.max(0, novoOuro);
			acoesRestantes = Math.max(0, novasAcoesRestantes);
			repaint();
		}

		int ouro() {
			return ouro;
		}

		int acoesRestantes() {
			return acoesRestantes;
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
					RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			int larguraBloco = getWidth() / 2;
			desenharBloco(g2, p, 0, larguraBloco, "OURO DISPONÍVEL",
					EstiloComercioPorto.numero(ouro), 0);
			desenharBloco(g2, p, larguraBloco, getWidth() - larguraBloco, "AÇÕES RESTANTES",
					acoesRestantes + " / " + ACOES_POR_TURNO, 1);
			g2.dispose();
		}

		private void desenharBloco(Graphics2D g2, Paleta p, int x, int largura, String rotulo, String valor,
				int tipoIcone) {
			int centroX = x + largura / 2;
			Font fonteRotulo = EstiloComercioPorto.fonteSans(Font.BOLD, 8f);
			g2.setFont(fonteRotulo);
			g2.setColor(p.ouro());
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, rotulo, fonteRotulo, largura - 2), centroX, 10);
			Font fonteValor = EstiloComercioPorto.fonte(Font.BOLD, 15f);
			g2.setFont(fonteValor);
			String valorVisivel = EstiloComercioPorto.textoQueCabe(g2, valor, fonteValor, largura - 24);
			int larguraValor = g2.getFontMetrics().stringWidth(valorVisivel);
			int inicio = centroX - (larguraValor + 18) / 2;
			int iconeY = 24;
			if (tipoIcone == 0) {
				EstiloComercioPorto.desenharMoeda(g2, inicio + 6, iconeY, 6);
			} else {
				EstiloComercioPorto.desenharAncora(g2, inicio + 6, iconeY, 13);
			}
			g2.setFont(fonteValor);
			g2.setColor(p.texto());
			g2.drawString(valorVisivel, inicio + 16, iconeY + 5);
		}
	}

	private static final class IconeCadeado implements Icon {

		private final Color cor;

		IconeCadeado(Color cor) {
			this.cor = cor;
		}

		@Override
		public int getIconWidth() {
			return 10;
		}

		@Override
		public int getIconHeight() {
			return 12;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(cor);
			g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawArc(x + 2, y, 6, 8, 0, 180);
			g2.fillRoundRect(x + 1, y + 5, 8, 6, 3, 3);
			g2.dispose();
		}
	}

	private static final class TextoQuebrado extends JComponent {

		private static final long serialVersionUID = 1L;
		private static final int LARGURA_PADRAO = 280;

		private String texto = "";
		private Font fonte = fonteBase(Font.PLAIN, 10.5f);
		private Color cor = Paleta.atual().texto();

		TextoQuebrado() {
			setOpaque(false);
		}

		void definir(String novoTexto, Font novaFonte, Color novaCor) {
			texto = novoTexto == null ? "" : novoTexto;
			fonte = novaFonte == null ? fonteBase(Font.PLAIN, 10.5f) : novaFonte;
			cor = novaCor == null ? Paleta.atual().texto() : novaCor;
			revalidate();
			repaint();
		}

		@Override
		public Dimension getPreferredSize() {
			int largura = getWidth() > 0 ? getWidth() : LARGURA_PADRAO;
			return new Dimension(largura, alturaPara(largura));
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
		}

		private int alturaPara(int largura) {
			if (texto.isBlank()) {
				return 0;
			}
			int altura = 0;
			FontRenderContext frc = new FontRenderContext(null, true, true);
			for (TextLayout layout : layouts(frc, largura)) {
				if (layout == null) {
					altura += (int) Math.ceil(fonte.getSize() * 0.6);
				} else {
					altura += (int) Math.ceil(layout.getAscent() + layout.getDescent() + layout.getLeading());
				}
			}
			return Math.max(0, altura);
		}

		private List<TextLayout> layouts(FontRenderContext frc, int largura) {
			List<TextLayout> resultado = new ArrayList<>();
			String[] paragrafos = texto.split("\n", -1);
			int larguraUtil = Math.max(24, largura);
			for (String paragrafo : paragrafos) {
				if (paragrafo.isEmpty()) {
					resultado.add(null);
					continue;
				}
				AttributedString atribuida = new AttributedString(paragrafo);
				atribuida.addAttribute(TextAttribute.FONT, fonte);
				atribuida.addAttribute(TextAttribute.FOREGROUND, cor);
				LineBreakMeasurer medidor = new LineBreakMeasurer(atribuida.getIterator(), frc);
				while (medidor.getPosition() < paragrafo.length()) {
					resultado.add(medidor.nextLayout(larguraUtil));
				}
			}
			return resultado;
		}

		@Override
		protected void paintComponent(Graphics g) {
			if (texto.isBlank()) {
				return;
			}
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			FontRenderContext frc = new FontRenderContext(null, true, true);
			int largura = getWidth() > 0 ? getWidth() : LARGURA_PADRAO;
			float y = 0;
			for (TextLayout layout : layouts(frc, largura)) {
				if (layout == null) {
					y += (float) (fonte.getSize() * 0.6);
					continue;
				}
				y += layout.getAscent();
				layout.draw(g2, 0, y);
				y += layout.getDescent() + layout.getLeading();
			}
			g2.dispose();
		}
	}

	private record Paleta(Color cartao, Color cartaoInterno, Color borda, Color texto, Color suave, Color ouro,
			Color vermelho, Color trilho) {

		static Paleta atual() {
			return new Paleta(EstiloComercioPorto.PERGAMINHO, new Color(0xF4E8CA),
					new Color(0x8B6A32), EstiloComercioPorto.TINTA, EstiloComercioPorto.TINTA_SUAVE,
					new Color(0x8A6418), new Color(0xA63B32), EstiloComercioPorto.PERGAMINHO_ESCURO);
		}

		private static Color misturar(Color a, Color b, double pesoB) {
			double p = Math.max(0, Math.min(1, pesoB));
			int r = (int) Math.round(a.getRed() * (1 - p) + b.getRed() * p);
			int g = (int) Math.round(a.getGreen() * (1 - p) + b.getGreen() * p);
			int bl = (int) Math.round(a.getBlue() * (1 - p) + b.getBlue() * p);
			return new Color(r, g, bl);
		}
	}

	private static JPanel painelEsticavelX() {
		JPanel painel = new JPanel() {
			private static final long serialVersionUID = 1L;

			@Override
			public Dimension getMaximumSize() {
				Dimension preferido = getPreferredSize();
				return new Dimension(Integer.MAX_VALUE, preferido.height);
			}
		};
		painel.setLayout(new BoxLayout(painel, BoxLayout.X_AXIS));
		painel.setOpaque(false);
		painel.setAlignmentX(Component.LEFT_ALIGNMENT);
		return painel;
	}

	private static JPanel linhaValor(String rotulo, JLabel valorLabel, String sufixo) {
		Paleta p = Paleta.atual();
		JPanel painel = new JPanel();
		painel.setLayout(new BoxLayout(painel, BoxLayout.X_AXIS));
		painel.setOpaque(false);
		JLabel rotuloLabel = new JLabel(rotulo);
		rotuloLabel.setFont(fonteBase(Font.PLAIN, 10.5f));
		rotuloLabel.setForeground(p.suave());
		valorLabel.setFont(fonteBase(Font.BOLD, 10.5f));
		valorLabel.setForeground(p.texto());
		painel.add(rotuloLabel);
		painel.add(Box.createHorizontalStrut(4));
		painel.add(valorLabel);
		if (sufixo != null && !sufixo.isBlank()) {
			JLabel sufixoLabel = new JLabel(sufixo);
			sufixoLabel.setFont(fonteBase(Font.PLAIN, 10.5f));
			sufixoLabel.setForeground(p.suave());
			painel.add(sufixoLabel);
		}
		return painel;
	}

	private static JComponent criarSeparador() {
		JComponent linha = new JComponent() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				g.setColor(Paleta.atual().borda());
				g.drawLine(0, 0, getWidth(), 0);
			}

			@Override
			public Dimension getPreferredSize() {
				return new Dimension(1, 1);
			}

			@Override
			public Dimension getMaximumSize() {
				return new Dimension(Integer.MAX_VALUE, 1);
			}
		};
		linha.setAlignmentX(Component.LEFT_ALIGNMENT);
		return linha;
	}

	private static Font fonteBase(int estilo, float tamanho) {
		Font base = UIManager.getFont("Label.font");
		if (base == null) {
			base = new Font(Font.SANS_SERIF, estilo, Math.round(tamanho));
		}
		return base.deriveFont(estilo, tamanho);
	}

	private static Font fonteComEspacamento(int estilo, float tamanho, float tracking) {
		Map<TextAttribute, Object> atributos = new HashMap<>();
		atributos.put(TextAttribute.TRACKING, tracking);
		return fonteBase(estilo, tamanho).deriveFont(atributos);
	}

	private static String nomeJogador(ObjetoApresentacao payload, ObjetoApresentacao privada, String jogadorId) {
		if (jogadorId != null && !jogadorId.isBlank()) {
			ObjetoApresentacao sala = payload.getObject("sala").orElse(null);
			String nome = nomeParticipante(sala, jogadorId);
			if (!nome.isBlank()) {
				return nome;
			}
		}
		if (privada != null) {
			String nome = privada.getString("nome")
					.or(() -> privada.getString("jogadorNome"))
					.orElse("");
			if (!nome.isBlank()) {
				return nome;
			}
		}
		return "";
	}

	private static String nomeParticipante(ObjetoApresentacao sala, String jogadorId) {
		if (sala == null) {
			return "";
		}
		for (ValorApresentacao valor : sala.getArray("participantes").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao participante
					&& jogadorId.equals(participante.getString("id").orElse(""))) {
				return participante.getString("nome").orElse("");
			}
		}
		return "";
	}

	private static String elidir(String texto, Font fonte, int larguraMaxima) {
		String limpo = texto == null ? "" : texto;
		if (limpo.isEmpty()) {
			return "";
		}
		BufferedImage scratch = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = scratch.createGraphics();
		FontMetrics fm = g2.getFontMetrics(fonte);
		g2.dispose();
		if (fm.stringWidth(limpo) <= larguraMaxima) {
			return limpo;
		}
		String cortado = limpo;
		while (cortado.length() > 1 && fm.stringWidth(cortado + "...") > larguraMaxima) {
			cortado = cortado.substring(0, cortado.length() - 1);
		}
		return cortado + "...";
	}

	private static void desenharCentrado(Graphics2D g2, String texto, int centroX, int baseY) {
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(texto, centroX - fm.stringWidth(texto) / 2, baseY);
	}

	private static String statusHabilidadeCapitao(ObjetoApresentacao capitao) {
		ObjetoApresentacao habilidade = capitao == null ? null : capitao.getObject("habilidade").orElse(null);
		if (habilidade == null) {
			return "";
		}
		boolean aplicavel = habilidade.getBoolean("provisoriaAplicavel").orElse(false);
		return aplicavel ? "provisória aplicada" : "pendente";
	}

	private static ObjetoApresentacao objeto(ObjetoApresentacao pai, String chave) {
		if (pai == null) {
			return null;
		}
		return pai.getObject(chave).orElse(null);
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave) {
		if (objeto == null) {
			return 0;
		}
		return objeto.getNumber(chave).map(BigDecimal::intValue).orElse(0);
	}

	private static int maximoLocal(LocalImpacto local, ObjetoApresentacao locais, ObjetoApresentacao navio) {
		String chave = local.name().toLowerCase(Locale.ROOT);
		if (locais != null && locais.contains(chave)) {
			return inteiro(locais, chave);
		}
		if (navio == null || navio.isEmpty()) {
			return 0;
		}
		return switch (local) {
			case CASCO, MASTROS -> inteiro(navio, "rigidez");
			case CARGA -> inteiro(navio, "carga");
			case TRIPULACAO -> inteiro(navio, "tripulacao");
			case CANHOES -> inteiro(navio, "canhoes");
		};
	}

	private static int danoLocal(ObjetoApresentacao danos, LocalImpacto local) {
		if (danos == null) {
			return 0;
		}
		String chave = local.name().toLowerCase(Locale.ROOT);
		var valor = danos.getNumber(chave);
		if (valor.isEmpty()) {
			valor = danos.getNumber(local.name());
		}
		return valor.map(BigDecimal::intValue).orElse(0);
	}

	private static int gloriaPublica(ObjetoApresentacao publica, ObjetoApresentacao prepPublica, String jogadorId) {
		if (jogadorId == null || jogadorId.isBlank()) {
			return 0;
		}
		ObjetoApresentacao publicaEfetiva = publica == null ? ObjetoApresentacao.empty() : publica;
		ObjetoApresentacao tabuleiro = publicaEfetiva.getObject("tabuleiro").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao prepEfetiva = prepPublica == null ? ObjetoApresentacao.empty() : prepPublica;
		for (ObjetoApresentacao fonte : List.of(publicaEfetiva, tabuleiro, prepEfetiva)) {
			ObjetoApresentacao gloria = fonte.getObject("gloriaPublica").orElse(null);
			if (gloria == null) {
				gloria = fonte.getObject("trilhaGloria").flatMap(t -> t.getObject("valores")).orElse(null);
			}
			if (gloria != null) {
				var valor = gloria.getNumber(jogadorId);
				if (valor.isPresent()) {
					return valor.get().intValue();
				}
			}
		}
		return 0;
	}

	private static int metaGloria(ObjetoApresentacao publica, ObjetoApresentacao prepPublica) {
		ObjetoApresentacao publicaEfetiva = publica == null ? ObjetoApresentacao.empty() : publica;
		ObjetoApresentacao tabuleiro = publicaEfetiva.getObject("tabuleiro").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao prepEfetiva = prepPublica == null ? ObjetoApresentacao.empty() : prepPublica;
		for (ObjetoApresentacao fonte : List.of(publicaEfetiva, tabuleiro, prepEfetiva)) {
			var meta = fonte.getObject("trilhaGloria").flatMap(t -> t.getNumber("meta"));
			if (meta.isPresent()) {
				return meta.get().intValue();
			}
		}
		return 10;
	}

	private static String nomePorto(ObjetoApresentacao publica, Catalogo catalogo, String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return "—";
		}
		if (publica != null) {
			ListaApresentacao portos = publica.getArray("portos")
					.orElseGet(() -> publica.getObject("tabuleiro")
							.flatMap(tabuleiro -> tabuleiro.getArray("portos"))
							.orElse(ListaApresentacao.empty()));
			for (ValorApresentacao valor : portos.values()) {
				if (valor instanceof ObjetoApresentacao porto && portoId.equals(porto.getString("id").orElse(""))) {
					String nome = porto.getString("nome").orElse("");
					if (!nome.isBlank()) {
						return nome;
					}
				}
			}
		}
		if (catalogo != null && catalogo.mapa() != null) {
			var zona = catalogo.mapa().portosPorId().get(portoId);
			if (zona != null && !zona.porto().isBlank()) {
				return zona.porto();
			}
		}
		return portoId;
	}

	private static String cargaEspecialMissao(ObjetoApresentacao missao) {
		if (missao == null || missao.isEmpty()) {
			return "";
		}
		String texto = missao.getString("cargaEspecialTexto").orElse("").trim();
		if (!texto.isBlank()) {
			return texto;
		}
		String nome = missao.getString("cargaEspecialNome").orElse("").trim();
		if (nome.isBlank()) {
			return "";
		}
		int ocupada = missao.getNumber("capacidadeCargaOcupada").map(BigDecimal::intValue).orElse(0);
		if (ocupada <= 0) {
			return nome;
		}
		return nome + " — ocupa " + ocupada + (ocupada == 1 ? " espaço" : " espaços")
				+ " da capacidade";
	}

	private static PainelLista.ItemLista itemCarga(ValorApresentacao valor) {
		String mercadoria = valor instanceof ObjetoApresentacao objeto
				? objeto.getString("mercadoria").orElse("")
				: "";
		String texto = descreverCarga(valor);
		if (texto.isBlank() && valor instanceof ObjetoApresentacao objeto) {
			texto = objeto.getString("id").orElse("");
		}
		Icon icone = TokensCarga.icone(mercadoria, PainelLista.TOKEN_CARGA_TAMANHO);
		return new PainelLista.ItemLista(texto, icone);
	}

	private static PainelLista.ItemCarta itemCartaGloria(ValorApresentacao valor) {
		if (valor instanceof ObjetoApresentacao objeto) {
			String titulo = tituloCarta(objeto);
			String texto = objeto.getString("texto").orElse("");
			String selo = situacaoCartaGloria(objeto).replaceFirst("^\\s*—\\s*", "");
			String descricao = descreverCarta(valor);
			String regra = regraSobrevivente(objeto);
			String regraNavio = regraNavioComUmaHistoria(objeto);
			if (!regraNavio.isBlank()) {
				regra = regra.isBlank() ? regraNavio : regra + "\n" + regraNavio;
			}
			String regraTraido = regraTraido(objeto);
			if (!regraTraido.isBlank()) {
				regra = regra.isBlank() ? regraTraido : regra + "\n" + regraTraido;
			}
			String regraBrindem = regraBrindemRapazes(objeto);
			if (!regraBrindem.isBlank()) {
				regra = regra.isBlank() ? regraBrindem : regra + "\n" + regraBrindem;
			}
			String regraContrabando = regraContrabando(objeto);
			if (!regraContrabando.isBlank()) {
				regra = regra.isBlank() ? regraContrabando : regra + "\n" + regraContrabando;
			}
			String regraMotim = regraMotim(objeto);
			if (!regraMotim.isBlank()) {
				regra = regra.isBlank() ? regraMotim : regra + "\n" + regraMotim;
			}
			if (!regra.isBlank()) {
				descricao = descricao.isBlank() ? regra : descricao + "\n" + regra;
			}
			return new PainelLista.ItemCarta(titulo, resumir(texto, 140), selo, descricao);
		}
		if (valor instanceof TextoApresentacao texto) {
			return new PainelLista.ItemCarta(texto.value(), "", "", texto.value());
		}
		String texto = String.valueOf(valor.toJavaObject());
		return new PainelLista.ItemCarta(texto, "", "", texto);
	}

	private static String regraSobrevivente(ObjetoApresentacao objeto) {
		String efeito = objeto.getObject("detalhes")
				.flatMap(detalhes -> detalhes.getString("efeitoCodigo"))
				.orElse(objeto.getString("efeitoCodigo").orElse(""));
		if (!EfeitoCarta.SOBREVIVENTE.equals(efeito)) {
			return "";
		}
		return "Ao usar: capitão conservado; perde ouro, cargas, modificações/armas especiais e especialistas; "
				+ "mantém cartas de glória, rumores, missão e recompensas. Retorno no início do próximo turno "
				+ "no porto de origem, escolhendo escuna ou caravela.";
	}

	private static String regraNavioComUmaHistoria(ObjetoApresentacao objeto) {
		String efeito = objeto.getObject("detalhes")
				.flatMap(detalhes -> detalhes.getString("efeitoCodigo"))
				.orElse(objeto.getString("efeitoCodigo").orElse(""));
		if (!EfeitoCarta.NAVIO_COM_UMA_HISTORIA.equals(efeito)) {
			return "";
		}
		return "Ao perder combate de tripulação sem que o adversário reivindique o navio, a carta é oferecida em "
				+ "decisão: confirmar inicia o novo capitão com a mesma embarcação (mesmo tipo e dano, tripulação "
				+ "recuperada) na mesma zona do combate e descarta a carta; recusar mantém o fluxo normal.";
	}

	private static String regraTraido(ObjetoApresentacao objeto) {
		String efeito = objeto.getObject("detalhes")
				.flatMap(detalhes -> detalhes.getString("efeitoCodigo"))
				.orElse(objeto.getString("efeitoCodigo").orElse(""));
		if (!EfeitoCarta.TRAIDO.equals(efeito)) {
			return "";
		}
		return "Reação: quando um jogador pirata escolhe uma ação de porto, usar a carta o obriga a testar "
				+ "Liderança; em sucesso a ação continua, em falha ele escolhe pagar 5 ouros e continuar ou "
				+ "escapar pelo restante do turno (sem 5 ouros, escapar é obrigatório e encerra o turno "
				+ "consumindo as ações restantes); recusar mantém a carta na mão.";
	}

	private static String regraContrabando(ObjetoApresentacao objeto) {
		String efeito = objeto.getObject("detalhes")
				.flatMap(detalhes -> detalhes.getString("efeitoCodigo"))
				.orElse(objeto.getString("efeitoCodigo").orElse(""));
		if (!EfeitoCarta.CONTRABANDO.equals(efeito)) {
			return "";
		}
		return "Ao vender mercadorias no porto: usar a carta descarta-a e testa Influência; cada sucesso "
				+ "soma 2 ouros por carga vendida. Em falha, a venda prossegue sem bônus e você perde o ouro "
				+ "ganho na venda de uma das cartas vendidas (sorteada entre elas); recusar mantém a carta "
				+ "na mão.";
	}

	private static String regraMotim(ObjetoApresentacao objeto) {
		String efeito = objeto.getObject("detalhes")
				.flatMap(detalhes -> detalhes.getString("efeitoCodigo"))
				.orElse(objeto.getString("efeitoCodigo").orElse(""));
		if (!EfeitoCarta.MOTIM.equals(efeito)) {
			return "";
		}
		return "Após receber ao menos 12 ouros de ouro base por venda ou ataque mercante, a carta é oferecida em "
				+ "decisão: pagar 5 ouros encerra; testar Liderança em sucesso não paga e em falha exige pagar "
				+ "10 ouros ou, sem saldo, o capitão morre. Sem 5 ouros para pagar a escolha, o capitão também "
				+ "morre; a carta é descartada ao confirmar, e o ouro base não conta bônus de cartas ou missão.";
	}

	private static String regraBrindemRapazes(ObjetoApresentacao objeto) {
		String efeito = objeto.getObject("detalhes")
				.flatMap(detalhes -> detalhes.getString("efeitoCodigo"))
				.orElse(objeto.getString("efeitoCodigo").orElse(""));
		if (!EfeitoCarta.BRINDEM_RAPAZES.equals(efeito)) {
			return "";
		}
		return "Reação: quando outro jogador acabou de escolher uma ação de porto, usar a carta escolhe esse "
				+ "jogador como alvo e o obriga a testar Liderança; em sucesso nada acontece, em falha a "
				+ "tripulação do alvo vai a zero e ele perde uma carta de glória aleatória; recusar mantém a "
				+ "carta na mão.";
	}

	private static String rotuloModificacao(ValorApresentacao valor) {
		if (valor instanceof ObjetoApresentacao objeto) {
			String rotulo = objeto.getString("rotulo").orElse("");
			if (!rotulo.isBlank()) {
				return rotulo;
			}
			return rotuloModificacao(objeto.getString("id").orElse(objeto.getString("tipo").orElse("")));
		}
		String bruto = valor instanceof TextoApresentacao texto ? texto.value()
				: valor == null ? "" : String.valueOf(valor.toJavaObject());
		return rotuloModificacao(bruto);
	}

	private static TipoModificacao tipoModificacao(ValorApresentacao valor) {
		String bruto = valor instanceof ObjetoApresentacao objeto
				? objeto.getString("id").or(() -> objeto.getString("tipo")).orElse("")
				: valor instanceof TextoApresentacao texto ? texto.value()
						: valor == null ? "" : String.valueOf(valor.toJavaObject());
		if (bruto.isBlank() && valor instanceof ObjetoApresentacao objeto) {
			bruto = objeto.getString("rotulo").orElse("");
		}
		if (bruto.isBlank()) {
			return null;
		}
		String limpo = bruto.trim();
		try {
			return TipoModificacao.valueOf(limpo.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			for (TipoModificacao tipo : TipoModificacao.values()) {
				if (tipo.rotulo().equalsIgnoreCase(limpo)) {
					return tipo;
				}
			}
			return null;
		}
	}

	private static String chaveValor(ValorApresentacao valor, String fallback) {
		String bruto = valor instanceof ObjetoApresentacao objeto
				? objeto.getString("id").or(() -> objeto.getString("tipo")).orElse("")
				: valor instanceof TextoApresentacao texto ? texto.value()
						: valor == null ? "" : String.valueOf(valor.toJavaObject());
		String limpo = bruto == null ? "" : bruto.trim();
		return limpo.isBlank() ? fallback : limpo;
	}

	private static String rotuloModificacao(String bruto) {
		if (bruto == null || bruto.isBlank()) {
			return "";
		}
		String limpo = bruto.trim();
		try {
			return TipoModificacao.valueOf(limpo.toUpperCase(Locale.ROOT)).rotulo();
		} catch (IllegalArgumentException e) {
			String humanizado = limpo.replace('_', ' ').toLowerCase(Locale.ROOT).trim();
			if (humanizado.isBlank()) {
				return limpo;
			}
			return Character.toUpperCase(humanizado.charAt(0)) + humanizado.substring(1);
		}
	}

	private static ArmasEspeciais.Tipo tipoArmaEspecial(Catalogo catalogo, ValorApresentacao valor) {
		String id = valor instanceof ObjetoApresentacao objeto
				? objeto.getString("id").or(() -> objeto.getString("tipo")).orElse("")
				: valor instanceof TextoApresentacao texto ? texto.value()
						: valor == null ? "" : String.valueOf(valor.toJavaObject());
		if (id.isBlank() && valor instanceof ObjetoApresentacao objeto) {
			id = objeto.getString("nome").or(() -> objeto.getString("rotulo")).orElse("");
		}
		if (id.isBlank()) {
			return null;
		}
		String limpo = id.trim();
		if (catalogo != null) {
			for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
				if (!carta.id().equalsIgnoreCase(limpo)) {
					continue;
				}
				Optional<ArmasEspeciais.Tipo> tipo = ArmasEspeciais.classificar(carta);
				if (tipo.isPresent()) {
					return tipo.get();
				}
				break;
			}
		}
		return ArmasEspeciais.classificarId(limpo).orElse(null);
	}

	private static String rotuloArmaEspecial(Catalogo catalogo, ValorApresentacao valor) {
		if (valor instanceof ObjetoApresentacao objeto) {
			String rotulo = objeto.getString("rotulo").orElse(objeto.getString("nome").orElse(""));
			if (!rotulo.isBlank()) {
				return rotulo;
			}
			return rotuloArmaEspecial(catalogo, objeto.getString("id").orElse(""));
		}
		String id = valor instanceof TextoApresentacao texto ? texto.value()
				: valor == null ? "" : String.valueOf(valor.toJavaObject());
		return rotuloArmaEspecial(catalogo, id);
	}

	private static String rotuloArmaEspecial(Catalogo catalogo, String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		String limpo = id.trim();
		if (catalogo != null) {
			for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
				if (!carta.id().equals(limpo)) {
					continue;
				}
				Optional<ArmasEspeciais.Tipo> tipo = ArmasEspeciais.classificar(carta);
				if (tipo.isPresent()) {
					return tipo.get().rotulo();
				}
				String nome = carta.detalhes().nome();
				if (nome != null && !nome.isBlank()) {
					return nome;
				}
				break;
			}
		}
		return ArmasEspeciais.classificarId(limpo).map(ArmasEspeciais.Tipo::rotulo).orElse(limpo);
	}

	private static int acoesRestantes(ObjetoApresentacao publica) {
		if (publica == null) {
			return 0;
		}
		return publica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
	}

	private static String descreverCarga(ValorApresentacao valor) {
		if (valor instanceof ObjetoApresentacao objeto) {
			String mercadoria = objeto.getString("mercadoria").orElse("");
			if (!mercadoria.isBlank()) {
				return TokensCarga.nome(mercadoria);
			}
			return objeto.getString("id").orElse("");
		}
		if (valor instanceof TextoApresentacao texto) {
			return texto.value();
		}
		return String.valueOf(valor.toJavaObject());
	}

	private static String descreverCarta(ValorApresentacao valor) {
		if (valor instanceof ObjetoApresentacao objeto) {
			String titulo = tituloCarta(objeto);
			String texto = objeto.getString("texto").orElse("");
			String base = texto.isBlank() ? titulo : titulo + " — " + resumir(texto, 90);
			return base + situacaoCartaGloria(objeto);
		}
		if (valor instanceof TextoApresentacao texto) {
			return texto.value();
		}
		return String.valueOf(valor.toJavaObject());
	}

	private static String situacaoCartaGloria(ObjetoApresentacao objeto) {
		if (objeto.getBoolean("dadosProvisorios").isEmpty()) {
			return "";
		}
		boolean provisorio = objeto.getBoolean("dadosProvisorios").orElse(false);
		String motivo = objeto.getString("motivoPlaceholder").orElse("");
		if (objeto.getBoolean("especialista").orElse(false)) {
			return provisorio ? " — especialista provisório (contratável no porto)"
					: " — bloqueado: " + motivo;
		}
		if (!provisorio) {
			return motivo.isBlank() ? " — bloqueado" : " — bloqueado: " + motivo;
		}
		boolean implementado = objeto.getBoolean("efeitoImplementado").orElse(false);
		return implementado ? " — efeito provisório aplicável"
				: " — efeito provisório bloqueado (não implementado)";
	}

	private static String descreverResolucaoGloria(ObjetoApresentacao resolucao) {
		String cartaId = resolucao.getString("cartaId").orElse("");
		String nome = resolucao.getString("nome").orElse("");
		String detalhe = resolucao.getString("detalhe").orElse("");
		String titulo = nome.isBlank() ? cartaId : nome;
		return (titulo.isBlank() ? detalhe : titulo + " — " + detalhe).trim();
	}

	private static String tituloCarta(ObjetoApresentacao objeto) {
		String nome = objeto.getString("nome").orElse("");
		if (!nome.isBlank()) {
			return nome;
		}
		String id = objeto.getString("id").orElse("");
		return id.isBlank() ? "Carta" : id;
	}

	private static String resumir(String texto, int limite) {
		String limpo = texto == null ? "" : texto.replace('\n', ' ').trim();
		return limpo.length() <= limite ? limpo : limpo.substring(0, limite) + "...";
	}

	private static String regraEspecialista(ObjetoApresentacao objeto) {
		String tipo = objeto.getString("tipo").orElse(objeto.getString("efeitoCodigo").orElse(""));
		return CartasCatalogo.passivoEspecialista(tipo);
	}

	private static String rotuloEfeitoEspecialista(String codigo) {
		String chave = codigo == null ? "" : codigo.trim();
		if ("CAPITAO_ATIRADOR".equals(chave)) {
			return "Capitão atirador";
		}
		if ("MEDICO_DO_NAVIO".equals(chave)) {
			return "Médico do navio";
		}
		if ("OBSERVADOR".equals(chave)) {
			return "Observador";
		}
		if ("COMISSARIO_DE_BORDO".equals(chave)) {
			return "Comissário de bordo";
		}
		if ("PRISIONEIRO_LIBERTADO".equals(chave)) {
			return "Prisioneiro libertado";
		}
		return CartasCatalogo.humanizarCodigo(chave);
	}
}
