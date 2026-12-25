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
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.NaviosIniciais;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Tela dedicada de seleção de capitão e embarcação no modo de distribuição em
 * lote: usada na escolha inicial (lote inteiro do jogador) e na sucessão por
 * morte ou aposentadoria (apenas os capitães restantes do lote).
 */
final class TelaSelecaoCapitaes extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaSelecaoCapitaes.class);
	private static final String TITULO_INICIAL = "SELEÇÃO INICIAL: CAPITÃO & EMBARCAÇÃO";
	private static final String TITULO_SUCESSAO = "SUCESSÃO DE CAPITÃO & EMBARCAÇÃO";
	private static final String SUBTITULO_INICIAL =
			"PARTIDA INICIADA • SEU LOTE EXCLUSIVO • ESCOLHA 1 CAPITÃO E 1 NAVIO";
	private static final String SUBTITULO_SUCESSAO =
			"CAPITÃO MORTO/APOSENTADO • ESCOLHA 1 CAPITÃO DO SEU LOTE E 1 NAVIO";
	private static final String TEXTO_CONFIRMAR_INICIAL =
			"CONFIRMAR CAPITÃO & EMBARCAÇÃO · INICIAR AVENTURA";
	private static final String TEXTO_CONFIRMAR_SUCESSAO = "CONFIRMAR SUCESSOR & EMBARCAÇÃO";
	private static final String TEXTO_SEM_CAPITAO = "Nenhum capitão disponível no seu lote.";
	private static final int ALTURA_CARTAO_CAPITAO = 112;

	enum ModoSelecao {
		INICIAL, SUCESSAO
	}

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	private record CapitaoItem(String id, String nome, String nacionalidade, String portoOrigem,
			int navegacao, int rastrear, int lideranca, int influencia, String habilidade) {
	}

	private record NavioItem(TipoNavio tipo, String nome, String subtitulo, int casco, int carga,
			int tripulacao, int canhoes, int manobrabilidade, int ouroInicial) {
	}

	private final transient Catalogo catalogo;
	private final transient Enviador enviador;
	private final transient FonteAtualizacoesPartida fonte;
	private final transient Runnable aoConcluir;
	private transient Notificador notificador = new Notificador();

	private final JLabel tituloLabel = new JLabel(TITULO_INICIAL, SwingConstants.LEFT);
	private final JLabel subtituloLabel = new JLabel(SUBTITULO_INICIAL, SwingConstants.LEFT);
	private final JLabel contadoresLabel = new JLabel("", SwingConstants.RIGHT);
	private final JLabel secaoCapitaesLabel = new JLabel("SEU LOTE DE CAPITÃES (ESCOLHA 1)");
	private final JLabel secaoNaviosLabel = new JLabel("ESCOLHA SUA EMBARCAÇÃO INICIAL");
	private final JLabel restantesLabel = new JLabel(" ");
	private final JLabel feedbackLabel = new JLabel("Selecione um capitão e a embarcação.",
			SwingConstants.CENTER);
	private final JPanel painelCapitaes = new PainelCartoes();
	private final JPanel painelNavios = new JPanel(new GridLayout(2, 1, 0, 10));
	private final Map<String, CartaoCapitao> cartoesCapitaes = new LinkedHashMap<>();
	private final EstiloComercioPorto.BotaoPorto botaoConfirmar;
	private final CartaoNavio cartaoEscuna;
	private final CartaoNavio cartaoCaravela;

	private transient ModeloPartida payload;
	private transient ObjetoApresentacao publica = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao privada = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao prepPublica = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao prepPrivada = ObjetoApresentacao.empty();
	private transient Assinatura assinatura;
	private List<CapitaoItem> capitaes = List.of();
	private ModoSelecao modo = ModoSelecao.INICIAL;
	private String meuId = "";
	private String capitaoSelecionado = "";
	private TipoNavio navioSelecionado;
	private int capitaesPorJogador;
	private int capitaesNaReserva;
	private int jogadores;
	private int restantesSucessao;
	private String motivoSucessao = "";
	private boolean iniciado;
	private boolean jaPendente;
	private boolean enviando;
	private boolean concluindo;

	TelaSelecaoCapitaes(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte,
			Runnable aoConcluir) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoConcluir = aoConcluir == null ? () -> {
		} : aoConcluir;

		setLayout(new BorderLayout(0, 10));
		setBorder(BorderFactory.createEmptyBorder(20, 26, 14, 26));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 620));

		add(criarCabecalho(), BorderLayout.NORTH);
		add(criarConteudo(), BorderLayout.CENTER);

		botaoConfirmar = new EstiloComercioPorto.BotaoPorto(TEXTO_CONFIRMAR_INICIAL, true);
		botaoConfirmar.setName("confirmarSelecaoCapitaes");
		botaoConfirmar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
		botaoConfirmar.setPreferredSize(new Dimension(480, 48));
		botaoConfirmar.setToolTipText("Confirma o capitão e a embarcação escolhidos");
		botaoConfirmar.addActionListener(evento -> confirmar());
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
		botoes.setOpaque(false);
		botoes.add(botaoConfirmar);
		JPanel sul = new JPanel(new BorderLayout(0, 2));
		sul.setOpaque(false);
		sul.add(criarRodape(), BorderLayout.NORTH);
		sul.add(botoes, BorderLayout.CENTER);
		add(sul, BorderLayout.SOUTH);

		cartaoEscuna = new CartaoNavio(criarNavioItem(TipoNavio.ESCUNA));
		cartaoCaravela = new CartaoNavio(criarNavioItem(TipoNavio.CARAVELA));
		cartaoEscuna.setName("selecionarNavioESCUNA");
		cartaoCaravela.setName("selecionarNavioCARAVELA");
		painelNavios.add(cartaoEscuna);
		painelNavios.add(cartaoCaravela);
		atualizarBotoes();
	}

	private JPanel criarCabecalho() {
		tituloLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 23f));
		tituloLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		subtituloLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		subtituloLabel.setForeground(EstiloComercioPorto.CREME);
		contadoresLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11.5f));
		contadoresLabel.setForeground(EstiloComercioPorto.OURO_CLARO);

		JPanel linhaSuperior = new JPanel(new BorderLayout(12, 0));
		linhaSuperior.setOpaque(false);
		linhaSuperior.add(tituloLabel, BorderLayout.WEST);
		linhaSuperior.add(contadoresLabel, BorderLayout.EAST);

		JPanel cabecalho = new JPanel(new BorderLayout(0, 4));
		cabecalho.setOpaque(false);
		cabecalho.add(linhaSuperior, BorderLayout.NORTH);
		cabecalho.add(subtituloLabel, BorderLayout.SOUTH);
		return cabecalho;
	}

	private JPanel criarConteudo() {
		secaoCapitaesLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		secaoCapitaesLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		secaoNaviosLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		secaoNaviosLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		painelCapitaes.setOpaque(false);
		painelNavios.setOpaque(false);

		JPanel painelEsquerdo = new JPanel(new BorderLayout(0, 6));
		painelEsquerdo.setOpaque(false);
		JScrollPane rolagem = new JScrollPane(painelCapitaes);
		rolagem.setBorder(null);
		rolagem.setOpaque(false);
		rolagem.getViewport().setOpaque(false);
		rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagem.getVerticalScrollBar().setUnitIncrement(16);
		painelEsquerdo.add(secaoCapitaesLabel, BorderLayout.NORTH);
		painelEsquerdo.add(rolagem, BorderLayout.CENTER);

		JPanel painelDireito = new JPanel(new BorderLayout(0, 6));
		painelDireito.setOpaque(false);
		painelDireito.setPreferredSize(new Dimension(360, 0));
		painelDireito.add(secaoNaviosLabel, BorderLayout.NORTH);
		painelDireito.add(painelNavios, BorderLayout.CENTER);

		JPanel conteudo = new JPanel(new BorderLayout(18, 0));
		conteudo.setOpaque(false);
		conteudo.add(painelEsquerdo, BorderLayout.CENTER);
		conteudo.add(painelDireito, BorderLayout.EAST);
		return conteudo;
	}

	private JPanel criarRodape() {
		restantesLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		restantesLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11.5f));
		feedbackLabel.setForeground(EstiloComercioPorto.CREME);

		JPanel rodape = new JPanel(new BorderLayout(12, 2));
		rodape.setOpaque(false);
		rodape.add(restantesLabel, BorderLayout.NORTH);
		rodape.add(feedbackLabel, BorderLayout.SOUTH);
		return rodape;
	}

	private void registrarOuvinte() {
		if (fonte == null || assinatura != null) {
			return;
		}
		assinatura = fonte.assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				atualizar(modelo);
			}

			@Override
			public void aoReceberResultado(ModeloResultado resultado) {
				TelaSelecaoCapitaes.this.aoReceberResultado(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				String codigo = erro == null ? "ERRO" : erro.codigo();
				String mensagem = erro == null || erro.mensagem().isBlank() ? "Falha no comando" : erro.mensagem();
				enviando = false;
				atualizarBotoes();
				mostrarErro(codigo + ": " + mensagem);
			}
		});
	}

	void iniciar(ModeloPartida estadoInicial) {
		iniciado = true;
		concluindo = false;
		enviando = false;
		jaPendente = false;
		registrarOuvinte();
		atualizar(estadoInicial);
	}

	void desativar() {
		if (assinatura != null) {
			assinatura.cancelar();
		}
		assinatura = null;
	}

	void atualizar(ModeloPartida payloadRecebido) {
		if (concluindo) {
			return;
		}
		payload = payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		String jogador = privada.getString("jogador").orElse("");
		if (!jogador.isBlank()) {
			meuId = jogador;
		}
		ObjetoApresentacao preparacaoPayload = payload.getObject("preparacao").orElse(ObjetoApresentacao.empty());
		prepPublica = preparacaoPayload.getObject("publica").orElse(ObjetoApresentacao.empty());
		prepPrivada = preparacaoPayload.getObject("privada").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao sucessao = privada.getObject("sucessaoPendente").orElse(ObjetoApresentacao.empty());

		boolean sucessaoPendente = sucessao.getBoolean("escolhaPendente").orElse(false);
		boolean inicialLote = "LOTE_ESCOLHA".equals(prepPublica.getString("modoCapitaes").orElse(""))
				&& !prepPublica.getBoolean("revelada").orElse(false)
				&& Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO.equals(prepPrivada
						.getObject("decisaoPendente")
						.flatMap(decisao -> decisao.getString("id"))
						.orElse(""));
		boolean pendente = sucessaoPendente || inicialLote;
		if (sucessaoPendente) {
			modo = ModoSelecao.SUCESSAO;
			lerLoteSucessao(sucessao);
		} else if (inicialLote) {
			modo = ModoSelecao.INICIAL;
			lerLoteInicial();
		}
		if (pendente) {
			jaPendente = true;
		} else if (jaPendente && !concluindo) {
			concluindo = true;
			aoConcluir.run();
			return;
		}
		reconstruirCartoes();
		atualizarTextos();
		atualizarBotoes();
		revalidate();
		repaint();
	}

	private void lerLoteInicial() {
		capitaes = lerCapitaes(prepPrivada.getArray("loteCapitaes").orElse(ListaApresentacao.empty()));
		capitaesPorJogador = inteiro(prepPublica, "capitaesPorJogador", capitaes.size());
		capitaesNaReserva = inteiro(prepPublica, "capitaesNaReserva", 0);
		jogadores = inteiro(prepPublica, "jogadores", 0);
		restantesSucessao = inteiro(prepPrivada, "capitaesRestantesNoLote", capitaes.size());
		motivoSucessao = "";
		ajustarSelecaoAoLote();
	}

	private void lerLoteSucessao(ObjetoApresentacao sucessao) {
		capitaes = lerCapitaes(sucessao.getArray("lote").orElse(ListaApresentacao.empty()));
		motivoSucessao = sucessao.getString("motivo").orElse("");
		restantesSucessao = inteiro(sucessao, "capitaesRestantesNoLote", capitaes.size());
		ajustarSelecaoAoLote();
	}

	private void ajustarSelecaoAoLote() {
		if (!capitaoSelecionado.isBlank() && capitaes.stream()
				.noneMatch(capitao -> capitao.id().equals(capitaoSelecionado))) {
			capitaoSelecionado = "";
		}
	}

	private void reconstruirCartoes() {
		painelCapitaes.removeAll();
		cartoesCapitaes.clear();
		for (CapitaoItem item : capitaes) {
			CartaoCapitao cartao = new CartaoCapitao(item);
			cartao.setAlignmentX(Component.LEFT_ALIGNMENT);
			cartao.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTURA_CARTAO_CAPITAO));
			cartao.setPreferredSize(new Dimension(620, ALTURA_CARTAO_CAPITAO));
			cartao.setSelecionado(item.id().equals(capitaoSelecionado));
			cartoesCapitaes.put(item.id(), cartao);
			painelCapitaes.add(cartao);
			painelCapitaes.add(Box.createVerticalStrut(10));
		}
		if (capitaes.isEmpty()) {
			JLabel vazio = new JLabel(TEXTO_SEM_CAPITAO);
			vazio.setForeground(EstiloComercioPorto.CREME);
			vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
			painelCapitaes.add(vazio);
		}
		painelCapitaes.revalidate();
		painelCapitaes.repaint();
		if (cartaoEscuna != null) {
			cartaoEscuna.setSelecionado(navioSelecionado == TipoNavio.ESCUNA);
			cartaoCaravela.setSelecionado(navioSelecionado == TipoNavio.CARAVELA);
		}
	}

	private void atualizarTextos() {
		boolean inicial = modo == ModoSelecao.INICIAL;
		tituloLabel.setText(inicial ? TITULO_INICIAL : TITULO_SUCESSAO);
		subtituloLabel.setText(inicial ? SUBTITULO_INICIAL : SUBTITULO_SUCESSAO);
		if (inicial) {
			contadoresLabel.setText("Jogadores: " + jogadores + " • Capitães divididos: "
					+ capitaesPorJogador + " por jogador (" + capitaesNaReserva
					+ " sobraram na reserva)");
			secaoCapitaesLabel.setText("SEU LOTE DE CAPITÃES (ESCOLHA 1)");
			secaoNaviosLabel.setText("ESCOLHA SUA EMBARCAÇÃO INICIAL");
		} else {
			contadoresLabel.setText("Capitães restantes no lote: " + restantesSucessao);
			secaoCapitaesLabel.setText("CAPITÃES RESTANTES DO SEU LOTE (ESCOLHA 1)");
			secaoNaviosLabel.setText("ESCOLHA SUA EMBARCAÇÃO");
		}
		int restantes = Math.max(0, capitaes.size() - (capitaoSelecionado.isBlank() ? 0 : 1));
		if (inicial) {
			restantesLabel.setText("Capitães Restantes no Lote: " + restantes
					+ " — Disponíveis para substituição futura após morte/aposentadoria");
		} else {
			String origem = "MORTE".equalsIgnoreCase(motivoSucessao) ? "capitão morto"
					: "APOSENTADORIA".equalsIgnoreCase(motivoSucessao) ? "capitão aposentado"
							: "sucessão";
			restantesLabel.setText("Capitães Restantes no Lote: " + restantes + " — " + origem
					+ "; escolha 1 para assumir o comando");
		}
		botaoConfirmar.setText(inicial ? TEXTO_CONFIRMAR_INICIAL : TEXTO_CONFIRMAR_SUCESSAO);
	}

	private void atualizarBotoes() {
		if (botaoConfirmar == null) {
			return;
		}
		boolean podeConfirmar = !enviando && !capitaoSelecionado.isBlank() && navioSelecionado != null;
		botaoConfirmar.setEnabled(podeConfirmar);
		for (CartaoCapitao cartao : cartoesCapitaes.values()) {
			cartao.setSelecionado(cartao.item().id().equals(capitaoSelecionado));
		}
		if (cartaoEscuna != null && cartaoCaravela != null) {
			cartaoEscuna.setSelecionado(navioSelecionado == TipoNavio.ESCUNA);
			cartaoCaravela.setSelecionado(navioSelecionado == TipoNavio.CARAVELA);
		}
	}

	void selecionarCapitao(String capitaoId) {
		if (enviando || capitaoId == null) {
			return;
		}
		boolean existe = capitaes.stream().anyMatch(capitao -> capitao.id().equals(capitaoId));
		if (!existe) {
			return;
		}
		capitaoSelecionado = capitaoId;
		atualizarTextos();
		atualizarBotoes();
		repaint();
	}

	void selecionarNavio(TipoNavio tipo) {
		if (enviando || tipo == null || !tipo.escolhaInicial()) {
			return;
		}
		navioSelecionado = tipo;
		atualizarTextos();
		atualizarBotoes();
		repaint();
	}

	void confirmar() {
		if (enviando) {
			return;
		}
		if (capitaoSelecionado.isBlank()) {
			mostrarErro("Selecione um capitão do seu lote.");
			return;
		}
		if (navioSelecionado == null) {
			mostrarErro("Selecione a embarcação (Escuna ou Caravela).");
			return;
		}
		EventoJogo comando = modo == ModoSelecao.INICIAL
				? new EventoJogo.EscolherNavio(capitaoSelecionado, navioSelecionado.name())
				: new EventoJogo.EscolherSucessor(capitaoSelecionado, navioSelecionado.name());
		enviando = true;
		atualizarBotoes();
		mostrarFeedback("Enviando escolha...", EstiloComercioPorto.CREME);
		Thread.ofVirtual().name("mermar-selecao-capitaes").start(() -> {
			try {
				if (enviador == null) {
					throw new IOException("Sem conexão para enviar a escolha");
				}
				enviador.enviar(comando);
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage();
				LOG.debug("Falha ao enviar escolha de capitão/embarcação", e);
				SwingUtilities.invokeLater(() -> {
					enviando = false;
					atualizarBotoes();
					mostrarErro("Falha ao enviar: " + mensagem);
				});
			}
		});
	}

	void aoReceberResultado(ModeloResultado resultado) {
		if (resultado == null) {
			return;
		}
		if (resultado.duplicado()) {
			enviando = false;
			atualizarBotoes();
			mostrarFeedback("Comando já aplicado anteriormente (duplicado ignorado).",
					EstiloComercioPorto.CREME);
		} else if (resultado.aplicado()) {
			mostrarFeedback("Escolha registrada; aguardando atualização da partida.",
					EstiloComercioPorto.VERDE_OK);
		} else {
			enviando = false;
			atualizarBotoes();
			mostrarErro("Comando não aplicado.");
		}
	}

	private void mostrarErro(String texto) {
		mostrarFeedback(texto, EstiloComercioPorto.VERMELHO_ERRO);
	}

	private void mostrarFeedback(String texto, Color cor) {
		feedbackLabel.setText(texto == null ? "" : texto);
		feedbackLabel.setForeground(cor);
		feedbackLabel.setToolTipText(texto);
		if (cor != null && cor.equals(EstiloComercioPorto.VERMELHO_ERRO)) {
			notificador.erro(texto);
		}
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	String statusRodape() {
		return modo == ModoSelecao.INICIAL
				? "Seleção inicial de capitão e embarcação — escolha 1 capitão do seu lote e Escuna ou Caravela."
				: "Sucessão de capitão — escolha 1 capitão restante do seu lote e a embarcação.";
	}

	// ---- Acesso para testes ----

	ModoSelecao modo() {
		return modo;
	}

	List<String> capitaesDisponiveis() {
		return capitaes.stream().map(CapitaoItem::id).toList();
	}

	String capitaoSelecionado() {
		return capitaoSelecionado;
	}

	TipoNavio navioSelecionado() {
		return navioSelecionado;
	}

	JButton botaoConfirmar() {
		return botaoConfirmar;
	}

	String textoRestantes() {
		return restantesLabel.getText();
	}

	String titulo() {
		return tituloLabel.getText();
	}

	// ---- Pintura e componentes ----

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

	private NavioItem criarNavioItem(TipoNavio tipo) {
		Navio navio;
		try {
			navio = NaviosIniciais.criarDoTipo("MODELO-" + tipo.name(), tipo, catalogo);
		} catch (RuntimeException e) {
			navio = NaviosIniciais.criarDoTipo("MODELO-" + tipo.name(), tipo);
		}
		String subtitulo = tipo == TipoNavio.ESCUNA ? "SLOOP • ágil e leve" : "FLUYT • robusta e espaçosa";
		return new NavioItem(tipo, tipo.rotulo().toUpperCase(Locale.ROOT), subtitulo, navio.rigidez(),
				navio.carga(), navio.tripulacao(), navio.canhoes(), navio.manobrabilidade(),
				Preparacao.OURO_INICIAL);
	}

	private List<CapitaoItem> lerCapitaes(ListaApresentacao array) {
		List<CapitaoItem> lista = new ArrayList<>();
		if (array == null) {
			return List.of();
		}
		for (ValorApresentacao valor : array.values()) {
			if (!(valor instanceof ObjetoApresentacao capitao)) {
				continue;
			}
			String id = capitao.getString("id").orElse("");
			if (id.isBlank()) {
				continue;
			}
			ObjetoApresentacao pericias = capitao.getObject("pericias").orElse(ObjetoApresentacao.empty());
			lista.add(new CapitaoItem(id,
					capitao.getString("nome").orElse(id),
					capitao.getString("nacionalidade").orElse(""),
					capitao.getString("portoOrigem").orElse(""),
					inteiro(pericias, "navegacao", 0),
					inteiro(pericias, "rastrear", 0),
					inteiro(pericias, "lideranca", 0),
					inteiro(pericias, "influencia", 0),
					capitao.getString("habilidadeEspecial").orElse("")));
		}
		return List.copyOf(lista);
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave, int padrao) {
		if (objeto == null) {
			return padrao;
		}
		return objeto.getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	private String rotuloPorto(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().portosPorId().get(id);
			if (zona != null) {
				String nome = zona.porto().isBlank() ? zona.nome() : zona.porto();
				if (!nome.isBlank()) {
					return nome.replaceAll("\\s+", " ").trim();
				}
			}
		}
		return id;
	}

	private static String rotuloNacionalidade(String nacionalidade) {
		if (nacionalidade == null || nacionalidade.isBlank()) {
			return "";
		}
		String texto = nacionalidade.replace('_', ' ').toLowerCase(Locale.ROOT);
		return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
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
			return ALTURA_CARTAO_CAPITAO;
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

	private final class CartaoCapitao extends JPanel {

		private static final long serialVersionUID = 1L;
		private final CapitaoItem item;
		private boolean selecionado;

		CartaoCapitao(CapitaoItem item) {
			this.item = item;
			setOpaque(false);
			setName("capitao-" + item.id());
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText("Selecionar " + item.nome());
			addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent evento) {
					selecionarCapitao(item.id());
				}
			});
		}

		CapitaoItem item() {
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
				int retrato = Math.min(76, Math.max(40, h - 24));
				EstiloComercioPorto.desenharRetrato(g2, catalogo, item.id(), item.nome(),
						item.nacionalidade(), margem, (h - retrato) / 2, retrato);
				int textoX = margem + retrato + 14;
				int badgeLargura = selecionado ? 112 : 0;
				int larguraTexto = Math.max(80, w - textoX - margem - badgeLargura);

				Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 15f);
				g2.setFont(fonteNome);
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, item.nome(), fonteNome, larguraTexto),
						textoX, 26);

				int bandeiraY = 36;
				int bandeiraLargura = EstiloComercioPorto.desenharBandeira(g2, item.nacionalidade(),
						textoX, bandeiraY);
				Font fonteInfo = EstiloComercioPorto.fonteSans(Font.PLAIN, 11f);
				String local = rotuloNacionalidade(item.nacionalidade()) + " • "
						+ rotuloPorto(item.portoOrigem());
				g2.setFont(fonteInfo);
				g2.setColor(EstiloComercioPorto.CREME);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, local, fonteInfo,
						larguraTexto - bandeiraLargura - 8), textoX + bandeiraLargura + 8,
						bandeiraY + 13);

				String pericias = "Navegação " + item.navegacao() + "  •  Rastrear " + item.rastrear()
						+ "  •  Liderança " + item.lideranca() + "  •  Influência " + item.influencia();
				Font fontePericias = EstiloComercioPorto.fonteSans(Font.BOLD, 11f);
				g2.setFont(fontePericias);
				g2.setColor(EstiloComercioPorto.OURO);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, pericias, fontePericias, larguraTexto),
						textoX, 68);

				if (!item.habilidade().isBlank()) {
					Font fonteHabilidade = EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f);
					g2.setFont(fonteHabilidade);
					g2.setColor(EstiloComercioPorto.CREME);
					g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
							"Habilidade: " + item.habilidade(), fonteHabilidade, larguraTexto),
							textoX, 88);
				}
				if (selecionado) {
					desenharSelo(g2, w - 112 - 14, 14, 112, 22, "SELECIONADO");
				}
			} finally {
				g2.dispose();
			}
		}
	}

	private final class CartaoNavio extends JPanel {

		private static final long serialVersionUID = 1L;
		private final NavioItem item;
		private boolean selecionado;

		CartaoNavio(NavioItem item) {
			this.item = item;
			setOpaque(false);
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText("Escolher " + item.nome());
			setPreferredSize(new Dimension(340, 150));
			addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent evento) {
					selecionarNavio(item.tipo());
				}
			});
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
				Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 16f);
				g2.setFont(fonteNome);
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				g2.drawString(item.nome(), margem, 26);

				Font fonteSub = EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f);
				g2.setFont(fonteSub);
				g2.setColor(EstiloComercioPorto.CREME);
				g2.drawString(item.subtitulo(), margem, 43);

				java.awt.image.BufferedImage sprite = ArtesMermar.navio(0, item.nome());
				int spriteAltura = Math.max(40, Math.min(84, h - 66));
				if (sprite != null) {
					int spriteLargura = (int) (spriteAltura * (sprite.getWidth()
							/ (double) Math.max(1, sprite.getHeight())));
					g2.drawImage(sprite, w - spriteLargura - margem, h - spriteAltura - 8,
							spriteLargura, spriteAltura, null);
				}

				Font fonteAtributo = EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f);
				g2.setFont(fonteAtributo);
				int y = 62;
				int larguraTexto = Math.max(120, w - margem * 2);
				g2.setColor(EstiloComercioPorto.OURO);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
						"Casco " + item.casco() + "  •  Carga " + item.carga() + "  •  Canhões "
								+ item.canhoes(),
						fonteAtributo, larguraTexto), margem, y);
				y += 16;
				g2.setColor(EstiloComercioPorto.CREME);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
						"Tripulação " + item.tripulacao() + "  •  Manobrabilidade "
								+ item.manobrabilidade(),
						fonteAtributo, larguraTexto), margem, y);
				y += 16;
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				g2.drawString("Ouro inicial: " + item.ouroInicial(), margem, y);
				if (selecionado) {
					desenharSelo(g2, w - 112 - 14, 10, 112, 22, "SELECIONADO");
				}
			} finally {
				g2.dispose();
			}
		}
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
