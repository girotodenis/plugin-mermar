package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.previsao.ContextoOperacaoPorto;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.InterpretacaoPrecoCompra;
import com.dsg.nexusmod.mermar.dominio.Turno;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Base das telas dedicadas de comércio do porto (compra e venda). Cada tela
 * recebe a última visão autorizada da partida, escuta novos estados e
 * resultados de comando no barramento e devolve o controle ao tabuleiro ao
 * confirmar a operação ou ao cancelar.
 */
abstract class TelaComercioPorto extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaComercioPorto.class);
	protected static final int ALTURA_CABECALHO = 148;
	protected static final int ACOES_POR_TURNO = Turno.ACOES_PRINCIPAIS;
	private static final String RECURSO_MAPA = "mermar/arte/arte_tabuleiro.jpeg";
	private static volatile BufferedImage fundoMapa;
	private static volatile boolean fundoMapaCarregado;

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	record CargaUi(String id, String mercadoria, String nome) {
	}

	record OfertaUi(String id, String mercadoria, String nome) {
	}

	protected final transient Catalogo catalogo;
	protected final transient Enviador enviador;
	protected final transient FonteAtualizacoesPartida fonte;
	protected final transient Runnable aoVoltar;
	private final JPanel conteudoCentral = new JPanel(new BorderLayout(0, 4));
	protected final JLabel feedbackLabel = new JLabel("Confirme a operação ou use VOLTAR AO PORTO para retornar ao tabuleiro.");
	protected final EstiloComercioPorto.BotaoPorto botaoConfirmar;
	protected final EstiloComercioPorto.BotaoPorto botaoVoltar;

	protected transient ModeloPartida payload = ModeloPartida.vazia();
	protected transient ObjetoApresentacao publica = ObjetoApresentacao.empty();
	protected transient ObjetoApresentacao privada = ObjetoApresentacao.empty();
	protected transient ObjetoApresentacao recursos = ObjetoApresentacao.empty();
	protected transient ObjetoApresentacao portoPrivado = ObjetoApresentacao.empty();
	protected String meuId = "";
	protected String jogadorAtivo = "";
	protected boolean encerrada;
	protected boolean meuTurno;
	protected boolean decisaoPendente;
	protected String aguardandoJogador = "";
	protected boolean emPorto;
	protected boolean compraEmAndamento;
	protected boolean vendasBloqueadas;
	protected int acoesRestantes;
	protected int ouro;
	protected int capacidade;
	protected String portoId = "";
	protected String portoNome = "";
	protected String portoNacionalidade = "";
	protected String demandaMercadoria = "";
	protected String capitaoId = "";
	protected String capitaoNome = "";
	protected String capitaoNacionalidade = "";
	protected String navioRotulo = "";
	protected String missaoAtivaNome = "";
	protected String cargaEspecialMissaoNome = "";
	protected int cargaEspecialMissaoOcupacao;
	protected InterpretacaoPrecoCompra interpretacaoPreco = InterpretacaoPrecoCompra.COMPRA;
	protected List<CargaUi> carga = List.of();
	protected List<OfertaUi> oferta = List.of();
	protected Set<String> atividadesUtilizadas = Set.of();
	protected boolean operacaoConfirmada;

	private transient Assinatura assinatura;
	private boolean iniciado;
	private boolean voltando;
	private final Color corFeedbackNormal;
	protected transient Notificador notificador = new Notificador();

	TelaComercioPorto(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte,
			Runnable aoVoltar, String rotuloConfirmar) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoVoltar = aoVoltar == null ? () -> {
		} : aoVoltar;
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(ALTURA_CABECALHO, 24, 14, 24));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 620));

		conteudoCentral.setOpaque(false);
		feedbackLabel.setHorizontalAlignment(SwingConstants.CENTER);
		feedbackLabel.setForeground(EstiloComercioPorto.CREME);
		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		conteudoCentral.add(feedbackLabel, BorderLayout.SOUTH);
		add(conteudoCentral, BorderLayout.CENTER);

		botaoConfirmar = new EstiloComercioPorto.BotaoPorto(rotuloConfirmar, true);
		botaoVoltar = new EstiloComercioPorto.BotaoPorto("VOLTAR AO PORTO", false);
		botaoVoltar.setToolTipText("Cancela a operação e volta ao tabuleiro");
		botaoConfirmar.addActionListener(evento -> confirmar());
		botaoVoltar.addActionListener(evento -> cancelar());
		corFeedbackNormal = feedbackLabel.getForeground();

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
				"mermar-voltar-porto");
		getActionMap().put("mermar-voltar-porto", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent evento) {
				cancelar();
			}
		});
	}

	protected abstract boolean ehTelaCompra();

	protected abstract void aoAtualizar();

	protected abstract void confirmar();

	protected abstract String textoLegenda();

	String statusRodape() {
		return "Comércio no porto — confirme a operação ou volte ao tabuleiro.";
	}

	void iniciar(ModeloPartida estadoInicial) {
		iniciado = true;
		registrarOuvinte();
		atualizar(estadoInicial);
		aoIniciar();
	}

	protected void aoIniciar() {
	}

	void desativar() {
		if (assinatura != null) {
			assinatura.cancelar();
		}
		assinatura = null;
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
				TelaComercioPorto.this.aoReceberResultado(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				TelaComercioPorto.this.aoReceberErro(erro);
			}
		});
	}

	protected void definirCentro(java.awt.Component componente) {
		conteudoCentral.add(componente, BorderLayout.CENTER);
	}

	protected void definirRodape(java.awt.Component componente) {
		add(componente, BorderLayout.SOUTH);
	}

	void atualizar(ModeloPartida payloadRecebido) {
		payload = payloadRecebido == null ? ModeloPartida.vazia() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		portoPrivado = privada.getObject("porto").orElse(ObjetoApresentacao.empty());
		meuId = privada.getString("jogador").orElse("");
		jogadorAtivo = publica.getString("jogadorAtivo").orElse("");
		encerrada = "ENCERRADA".equalsIgnoreCase(publica.getString("estado").orElse(""));
		acoesRestantes = inteiro(publica, "acoesRestantes");
		String aguardando = publica.getString("aguardandoJogador")
				.or(() -> payload.getString("aguardandoJogador")).orElse("");
		aguardandoJogador = aguardando == null ? "" : aguardando;
		decisaoPendente = payload.getObject("decisaoPendente").isPresent()
				|| privada.getObject("decisaoPendente").isPresent();
		meuTurno = !encerrada && !meuId.isBlank() && meuId.equals(jogadorAtivo)
				&& (acoesRestantes > 0 || acaoPortoAberta())
				&& aguardandoJogador.isBlank() && !decisaoPendente;

		ouro = inteiro(recursos, "ouro");
		ObjetoApresentacao capitao = recursos.getObject("capitao").orElse(ObjetoApresentacao.empty());
		capitaoId = capitao.getString("id").orElse("");
		capitaoNome = capitao.getString("nome").orElse("");
		capitaoNacionalidade = capitao.getString("nacionalidade").orElse("");
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		navioRotulo = navio.getString("tipoRotulo").or(() -> navio.getString("tipo")).orElse("");
		ObjetoApresentacao danos = recursos.getObject("danos").orElse(ObjetoApresentacao.empty());
		int navioCarga = inteiro(navio, "carga");
		int danoCarga = Math.max(inteiro(danos, "carga"), inteiro(danos, "CARGA"));
		int bonusCarga = 0;
		ObjetoApresentacao habilidade = capitao.getObject("habilidade").orElse(ObjetoApresentacao.empty());
		if ("CARGA_ADICIONAL_E_MUNICOES_INICIAIS"
				.equalsIgnoreCase(habilidade.getString("codigo").orElse(""))) {
			ObjetoApresentacao parametros = habilidade.getObject("parametros").orElse(ObjetoApresentacao.empty());
			bonusCarga = Math.max(0, inteiro(parametros, "cargaAdicional", 1));
		}

		carga = lerCarga(recursos);
		capacidade = navioCarga > 0 ? Math.max(0, navioCarga - danoCarga) + bonusCarga
				: Math.max(carga.size(), 0);
		ObjetoApresentacao missaoAtiva = recursos.getObject("missao").orElse(ObjetoApresentacao.empty());
		missaoAtivaNome = missaoAtiva.getString("nome").orElse("").trim();
		cargaEspecialMissaoNome = missaoAtiva.getString("cargaEspecialNome").orElse("").trim();
		cargaEspecialMissaoOcupacao = 0;
		boolean ocupaTodaCapacidade = missaoAtiva.getBoolean("cargaEspecialOcupaTodaCapacidade")
				.orElse(false);
		int ocupadaMissao = Math.max(0, inteiro(missaoAtiva, "capacidadeCargaOcupada"));
		if (ocupaTodaCapacidade && capacidade > 0) {
			cargaEspecialMissaoOcupacao = capacidade;
			capacidade = 0;
		} else if (ocupadaMissao > 0) {
			cargaEspecialMissaoOcupacao = Math.min(capacidade, ocupadaMissao);
			capacidade = Math.max(0, capacidade - ocupadaMissao);
		}

		ObjetoApresentacao posicao = publica.getObject("posicoes").flatMap(posicoes -> posicoes.getObject(meuId))
				.orElse(ObjetoApresentacao.empty());
		emPorto = "PORTO".equalsIgnoreCase(posicao.getString("local").orElse(""));
		String portoPosicao = posicao.getString("porto").orElse("");
		String portoDaPrivada = portoPrivado.getString("porto").orElse("");
		portoId = portoDaPrivada.isBlank() ? portoPosicao : portoDaPrivada;

		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		ObjetoApresentacao porto = null;
		for (ValorApresentacao valor : mesa.getArray("portos").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao objeto && portoId.equals(objeto.getString("id").orElse(""))) {
				porto = objeto;
				break;
			}
		}
		ObjetoApresentacao portoEncontrado = porto;
		portoNome = portoEncontrado == null ? portoId : portoEncontrado.getString("nome").orElse(portoId);
		portoNacionalidade = portoEncontrado == null ? ""
				: portoEncontrado.getString("nacionalidade")
						.orElse(portoEncontrado.getString("nacao").orElse(""));
		ObjetoApresentacao demanda = portoEncontrado == null ? ObjetoApresentacao.empty()
				: portoEncontrado.getObject("demanda").orElse(ObjetoApresentacao.empty());
		boolean demandaRevelada = demanda.getBoolean("revelada").orElse(true);
		String mercadoriaDemanda = demanda.getString("mercadoria").orElse("");
		demandaMercadoria = demandaRevelada ? mercadoriaDemanda : "";

		compraEmAndamento = portoPrivado.getBoolean("compraEmAndamento").orElse(false);
		vendasBloqueadas = portoPrivado.getBoolean("vendasBloqueadas").orElse(false);
		interpretacaoPreco = "COMPRA".equalsIgnoreCase(
				portoPrivado.getString("interpretacaoPreco").orElse("COMPRA"))
						? InterpretacaoPrecoCompra.COMPRA
						: InterpretacaoPrecoCompra.OFERTA;
		atividadesUtilizadas = lerAtividades(portoPrivado);
		oferta = lerOferta(portoPrivado);

		aoAtualizar();
		revalidate();
		repaint();
	}

	private List<CargaUi> lerCarga(ObjetoApresentacao recursosJson) {
		List<CargaUi> lidas = new ArrayList<>();
		for (ValorApresentacao valor : recursosJson.getArray("carga").orElse(ListaApresentacao.empty()).values()) {
			String id = "";
			String mercadoria = "";
			if (valor instanceof ObjetoApresentacao objeto) {
				id = objeto.getString("id").orElse("");
				mercadoria = objeto.getString("mercadoria").orElse("");
			} else if (valor instanceof TextoApresentacao texto) {
				id = texto.value();
			}
			if (!id.isBlank()) {
				lidas.add(new CargaUi(id, mercadoria, TokensCarga.nome(mercadoria)));
			}
		}
		return List.copyOf(lidas);
	}

	private List<OfertaUi> lerOferta(ObjetoApresentacao portoJson) {
		List<OfertaUi> lidas = new ArrayList<>();
		for (ValorApresentacao valor : portoJson.getArray("oferta").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				String id = objeto.getString("id").orElse("");
				String mercadoria = objeto.getString("mercadoria").orElse("");
				if (!id.isBlank()) {
					lidas.add(new OfertaUi(id, mercadoria, TokensCarga.nome(mercadoria)));
				}
			}
		}
		return List.copyOf(lidas);
	}

	private static Set<String> lerAtividades(ObjetoApresentacao portoJson) {
		Set<String> lidas = new LinkedHashSet<>();
		for (ValorApresentacao valor : portoJson.getArray("atividadesUtilizadas").orElse(ListaApresentacao.empty())
				.values()) {
			if (valor instanceof TextoApresentacao texto && !texto.value().isBlank()) {
				lidas.add(texto.value());
			} else if (valor != null) {
				String texto = String.valueOf(valor.toJavaObject());
				if (!texto.isBlank() && !"null".equals(texto)) {
					lidas.add(texto);
				}
			}
		}
		return Collections.unmodifiableSet(lidas);
	}

	protected boolean atividadeUsada(String atividade) {
		return atividadesUtilizadas.stream().anyMatch(chave -> chave.equalsIgnoreCase(atividade));
	}

	protected ContextoOperacaoPorto contextoOperacaoPorto() {
		return new ContextoOperacaoPorto(enviador != null, encerrada, meuId, jogadorAtivo, acoesRestantes,
				acaoPortoAberta(), aguardandoJogador, decisaoPendente, emPorto, portoId,
				atividadesUtilizadas, compraEmAndamento, vendasBloqueadas, ouro, capacidade, carga.size());
	}

	protected String motivoIndisponivel() {
		return PrevisaoPorto.operacao(contextoOperacaoPorto()).motivoOuVazio();
	}

	protected boolean podeOperar() {
		return motivoIndisponivel().isBlank();
	}

	protected boolean acaoPortoAberta() {
		return !portoPrivado.getString("porto").orElse("").isBlank();
	}

	protected int espacoLivreNoPorao() {
		return contextoOperacaoPorto().espacoLivreNoPorao();
	}

	protected boolean poraoOcupadoPorCargaEspecialMissao() {
		return cargaEspecialMissaoOcupacao > 0 && capacidade <= 0;
	}

	protected String mensagemPoraoOcupadoPorMissao() {
		String carga = cargaEspecialMissaoNome.isBlank() ? "carga especial da missão"
				: cargaEspecialMissaoNome;
		String missao = missaoAtivaNome.isBlank() ? "" : " (" + missaoAtivaNome + ")";
		return "O porão está ocupado por " + carga + missao
				+ ": toda a capacidade está reservada à missão e não é possível carregar outras cargas.";
	}

	void aoReceberResultado(ModeloResultado resposta) {
		if (resposta == null) {
			return;
		}
		ObjetoApresentacao resultado = resposta.dados();
		String detalhe = resposta.detalhe();
		if (resposta.duplicado()) {
			mostrarFeedback("Comando já aplicado anteriormente (duplicado ignorado).", corFeedbackNormal);
		} else if (resposta.aplicado()) {
			boolean voltar = aoResultadoAplicado(resultado);
			mostrarFeedback(detalhe.isBlank() ? "Comando aplicado." : detalhe, corFeedbackNormal);
			if (voltar) {
				operacaoConfirmada = true;
				concluirEVoltar();
			}
		} else {
			mostrarErro("Comando não aplicado.");
		}
	}

	/** Retorna {@code true} quando o resultado aplicado deve fechar a tela e voltar ao tabuleiro. */
	protected boolean aoResultadoAplicado(ObjetoApresentacao resultado) {
		return true;
	}

	protected void aoErroRecebido(String codigo, String mensagem) {
	}

	protected void aoReceberErro(ErroJogo erro) {
		String codigo = erro == null ? "ERRO" : erro.codigo();
		String mensagem = erro == null || erro.mensagem().isBlank() ? "Falha no comando" : erro.mensagem();
		aoErroRecebido(codigo, mensagem);
		mostrarErro(codigo + ": " + mensagem);
	}

	protected void aoFalhaEnvio(String mensagem) {
	}

	protected void enviar(EventoJogo comando, String descricao) {
		if (enviador == null) {
			mostrarErro("Sem conexão ativa para enviar comandos.");
			return;
		}
		mostrarFeedback("Enviando: " + descricao + "...", corFeedbackNormal);
		Thread.ofVirtual().name("mermar-comercio-porto").start(() -> {
			try {
				enviador.enviar(comando);
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage();
				LOG.debug("Falha ao enviar comando da tela de comércio do porto", e);
				SwingUtilities.invokeLater(() -> {
					aoFalhaEnvio(mensagem);
					mostrarErro("Falha ao enviar: " + mensagem);
				});
			}
		});
	}

	protected void cancelar() {
		if (voltando) {
			return;
		}
		voltando = true;
		desativar();
		aoVoltar.run();
	}

	protected void concluirEVoltar() {
		if (voltando) {
			return;
		}
		voltando = true;
		desativar();
		aoVoltar.run();
	}

	protected void mostrarFeedback(String texto, Color cor) {
		feedbackLabel.setText(texto == null ? "" : texto);
		feedbackLabel.setForeground(cor);
		feedbackLabel.setToolTipText(texto);
		if (cor != null && cor.equals(EstiloComercioPorto.VERMELHO_ERRO)) {
			notificador.erro(texto);
		}
		repaint();
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	protected void mostrarErro(String texto) {
		mostrarFeedback(texto, EstiloComercioPorto.VERMELHO_ERRO);
	}

	protected void mostrarAviso(String texto) {
		mostrarFeedback(texto, EstiloComercioPorto.VERDE_OK);
	}

	protected boolean iniciado() {
		return iniciado;
	}

	static int inteiro(ObjetoApresentacao objeto, String chave) {
		return inteiro(objeto, chave, 0);
	}

	static int inteiro(ObjetoApresentacao objeto, String chave, int padrao) {
		if (objeto == null) {
			return padrao;
		}
		return objeto.getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		try {
			pintarFundoMapa(g2);
			pintarCabecalho(g2, getWidth());
		} finally {
			g2.dispose();
		}
	}

	protected void pintarFundoMapa(Graphics2D g2) {
		BufferedImage arte = fundoMapa();
		if (arte != null) {
			double escala = Math.max(getWidth() / (double) arte.getWidth(),
					getHeight() / (double) arte.getHeight());
			int largura = (int) Math.ceil(arte.getWidth() * escala);
			int altura = (int) Math.ceil(arte.getHeight() * escala);
			g2.drawImage(arte, (getWidth() - largura) / 2, (getHeight() - altura) / 2, largura,
					altura, null);
			g2.setColor(EstiloComercioPorto.cor(0x060F18, 150));
			g2.fillRect(0, 0, getWidth(), getHeight());
		} else {
			EstiloComercioPorto.pintarFundoMadeira(g2, getWidth(), getHeight());
		}
	}

	private static BufferedImage fundoMapa() {
		if (!fundoMapaCarregado) {
			fundoMapaCarregado = true;
			try (InputStream entrada = TelaComercioPorto.class.getClassLoader()
					.getResourceAsStream(RECURSO_MAPA)) {
				if (entrada != null) {
					fundoMapa = ImageIO.read(entrada);
				}
			} catch (IOException e) {
				LOG.debug("Arte do mapa indisponível como fundo do porto", e);
			}
		}
		return fundoMapa;
	}

	private String tituloTela() {
		String base = ehTelaCompra() ? "COMPRAR MERCADORIAS" : "VENDER MERCADORIAS";
		return portoNome == null || portoNome.isBlank() ? base
				: base + " - PORTO DE " + portoNome.toUpperCase(Locale.ROOT);
	}

	protected void pintarCabecalho(Graphics2D g2, int largura) {
		EstiloComercioPorto.pintarPlacaTitulo(g2, largura / 2, 8, tituloTela(), 23f);
		g2.setColor(EstiloComercioPorto.cor(0x120A05, 130));
		g2.fillRect(0, 55, largura, ALTURA_CABECALHO - 58);
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.6f));
		g2.drawLine(0, 56, largura, 56);
		g2.drawLine(0, ALTURA_CABECALHO - 3, largura, ALTURA_CABECALHO - 3);

		int margem = 18;
		int larguraEsq = (int) (largura * 0.30);
		int larguraDir = (int) (largura * 0.40);
		int inicioCentro = margem + larguraEsq;
		int inicioDir = Math.max(largura - margem - larguraDir, inicioCentro + 200);
		int centroX = (inicioCentro + inicioDir) / 2;

		pintarJogador(g2, margem, larguraEsq);
		pintarDemanda(g2, centroX, inicioDir - inicioCentro);
		pintarEstatisticas(g2, inicioDir, Math.max(180, largura - margem - inicioDir));
	}

	private void pintarJogador(Graphics2D g2, int x, int larguraBloco) {
		int tamanho = 62;
		int y = 66;
		EstiloComercioPorto.desenharRetrato(g2, catalogo, capitaoId, capitaoNome, capitaoNacionalidade, x, y,
				tamanho);
		int textoX = x + tamanho + 12;
		int limite = Math.max(80, larguraBloco - tamanho - 18);
		Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 15f);
		String nome = "CAPITÃO " + (capitaoNome == null || capitaoNome.isBlank()
				? "?" : capitaoNome.toUpperCase(Locale.ROOT));
		g2.setFont(fonteNome);
		String nomeVisivel = EstiloComercioPorto.textoQueCabe(g2, nome, fonteNome, limite - 32);
		g2.setColor(EstiloComercioPorto.CREME);
		g2.drawString(nomeVisivel, textoX, y + 20);
		int larguraNome = g2.getFontMetrics().stringWidth(nomeVisivel);
		EstiloComercioPorto.desenharBandeira(g2, capitaoNacionalidade,
				Math.min(textoX + larguraNome + 8, x + larguraBloco - 26), y + 7);
		Font fonteNavio = EstiloComercioPorto.fonte(Font.PLAIN, 13f);
		g2.setFont(fonteNavio);
		g2.setColor(new Color(0xD9C9A4));
		String navio = navioRotulo == null || navioRotulo.isBlank() ? "Sem embarcação" : navioRotulo;
		g2.drawString(EstiloComercioPorto.textoQueCabe(g2, navio, fonteNavio, limite), textoX, y + 42);
	}

	private void pintarDemanda(Graphics2D g2, int centroX, int larguraDisponivel) {
		String rotulo = ehTelaCompra() ? "DEMANDA LOCAL:"
				: "DEMANDA ATUAL EM " + portoNome.toUpperCase(Locale.ROOT) + ":";
		Font fonteRotulo = EstiloComercioPorto.fonte(Font.BOLD, 12f);
		g2.setFont(fonteRotulo);
		g2.setColor(new Color(0xE8D9B5));
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, rotulo, fonteRotulo, larguraDisponivel - 12), centroX, 78);

		String nomeDemanda = demandaMercadoria == null || demandaMercadoria.isBlank() ? "—"
				: TokensCarga.nome(demandaMercadoria).toUpperCase(Locale.ROOT);
		Font fonteDemanda = EstiloComercioPorto.fonte(Font.BOLD, 20f);
		g2.setFont(fonteDemanda);
		int larguraNome = g2.getFontMetrics().stringWidth(nomeDemanda);
		int tamanhoToken = 40;
		int conjunto = larguraNome + tamanhoToken + 10;
		int inicio = centroX - conjunto / 2;
		EstiloComercioPorto.desenharToken(g2, demandaMercadoria, inicio, 86, tamanhoToken);
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		g2.drawString(nomeDemanda, inicio + tamanhoToken + 10, 113);

		String bonus = demandaMercadoria == null || demandaMercadoria.isBlank()
				? "Sem demanda revelada"
				: "+3 Ouro para " + TokensCarga.nome(demandaMercadoria)
						+ (ehTelaCompra() ? " vendidos aqui" : " de bônus");
		Font fonteBonus = EstiloComercioPorto.fonte(Font.BOLD, 11f);
		g2.setFont(fonteBonus);
		java.awt.FontMetrics fm = g2.getFontMetrics();
		String bonusVisivel = EstiloComercioPorto.textoQueCabe(g2, bonus, fonteBonus,
				larguraDisponivel - 24);
		int wFita = fm.stringWidth(bonusVisivel) + 22;
		int hFita = 19;
		int yFita = 118;
		int xFita = centroX - wFita / 2;
		RoundRectangle2D fita = new RoundRectangle2D.Double(xFita, yFita, wFita, hFita, 10, 10);
		g2.setPaint(new GradientPaint(xFita, yFita, new Color(0xEFCB6E), xFita, yFita + hFita,
				new Color(0xB08A34)));
		g2.fill(fita);
		g2.setColor(new Color(0x5A3D12));
		g2.setStroke(new BasicStroke(1f));
		g2.draw(fita);
		g2.setColor(new Color(0x2A1808));
		EstiloComercioPorto.textoCentralizado(g2, bonusVisivel, centroX, yFita + 14);
	}

	private void pintarEstatisticas(Graphics2D g2, int x, int largura) {
		int bloco = Math.max(60, largura / 3);
		desenharEstatistica(g2, x, bloco, "OURO DISPONÍVEL", EstiloComercioPorto.numero(ouro), 0);
		desenharEstatistica(g2, x + bloco, bloco,
				ehTelaCompra() ? "ESPAÇO NO PORÃO" : "CARGA NO PORÃO",
				carga.size() + " / " + capacidade, 1);
		desenharEstatistica(g2, x + 2 * bloco, bloco, "AÇÕES RESTANTES",
				acoesRestantes + " / " + ACOES_POR_TURNO, 2);
	}

	private void desenharEstatistica(Graphics2D g2, int x, int largura, String rotulo, String valor,
			int tipoIcone) {
		int centroX = x + largura / 2;
		Font fonteRotulo = EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f);
		g2.setFont(fonteRotulo);
		g2.setColor(new Color(0xD8C9A8));
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, rotulo, fonteRotulo, largura - 6), centroX, 78);
		Font fonteValor = EstiloComercioPorto.fonte(Font.BOLD, 18f);
		g2.setFont(fonteValor);
		String valorVisivel = EstiloComercioPorto.textoQueCabe(g2, valor, fonteValor, largura - 26);
		int larguraValor = g2.getFontMetrics().stringWidth(valorVisivel);
		int inicio = centroX - (larguraValor + 20) / 2;
		int iconeY = 92;
		switch (tipoIcone) {
		case 0 -> EstiloComercioPorto.desenharMoeda(g2, inicio + 7, iconeY, 7);
		case 1 -> EstiloComercioPorto.desenharCaixa(g2, inicio, iconeY - 7, 15, 14);
		default -> EstiloComercioPorto.desenharAncora(g2, inicio + 7, iconeY, 15);
		}
		g2.setFont(fonteValor);
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		g2.drawString(valorVisivel, inicio + 20, iconeY + 6);
	}

	protected JLabel feedbackLabel() {
		return feedbackLabel;
	}

	JButton botaoConfirmar() {
		return botaoConfirmar;
	}

	JButton botaoVoltar() {
		return botaoVoltar;
	}

	String textoFeedback() {
		return feedbackLabel.getText();
	}

	boolean operacaoConfirmada() {
		return operacaoConfirmada;
	}

	String portoNome() {
		return portoNome;
	}

	String portoId() {
		return portoId;
	}

	String demandaMercadoria() {
		return demandaMercadoria;
	}

	int ouro() {
		return ouro;
	}

	int capacidade() {
		return capacidade;
	}

	List<CargaUi> carga() {
		return carga;
	}

	List<OfertaUi> oferta() {
		return oferta;
	}

	InterpretacaoPrecoCompra interpretacaoPreco() {
		return interpretacaoPreco;
	}
}
