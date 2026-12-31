package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.NumeroApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Tela dedicada do ataque mercante. Abre quando uma decisão do encontro com
 * mercador está pendente, mostra a mesa de combate (capitão, fase, navio
 * mercante, opções de ataque e carga/recompensa) e envia a resolução escolhida.
 * Quando o ataque termina em derrota, mantém o relatório inline até o jogador
 * confirmar; em vitória ou desistência, volta ao tabuleiro.
 */
final class TelaAtaqueMercante extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaAtaqueMercante.class);
	private static final int ALTURA_CABECALHO = 148;
	private static final int MAX_DADOS_DESENHADOS = 8;
	private static final Pattern NACIONALIDADE_DESCRICAO = Pattern.compile(
			"\\(([A-ZÇÃÁÉÍÓÚ]+)\\)");

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	record CartaAtaque(String id, String mercadoria, String nome, int saque, int fuga, String impactos) {
	}

	private record DadoFace(boolean sucesso, int valor) {
	}

	private record DanoRelatorio(String rotulo, int dano, int valorInicial, int impactoAtaque,
			boolean destruido, boolean critico) {
	}

	private final transient Catalogo catalogo;
	private final transient Enviador enviador;
	private final transient FonteAtualizacoesPartida fonte;
	private final transient Runnable aoVoltar;
	private transient Notificador notificador = new Notificador();

	private transient ModeloPartida payload = ModeloPartida.vazia();
	private transient ObjetoApresentacao publica = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao privada = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao recursos = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao decision = null;
	private transient ObjetoApresentacao ataque = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao mitigacaoMercante = null;
	private final List<DadoFace> facesMitigacao = new ArrayList<>();
	private int dadosMitigacao;
	private int sucessosMitigacao;
	private String nomeMitigacao = "Presa fácil";
	private transient ObjetoApresentacao testeAtaque = null;
	private transient ObjetoApresentacao testeRastreio = null;
	private String meuId = "";
	private String decisaoId = "";
	private String decisaoDescricao = "";
	private List<String> opcoes = List.of();
	private List<Integer> dadosSelecionaveis = List.of();
	private final Set<Integer> dadosSelecionados = new LinkedHashSet<>();
	private String opcaoSelecionada = "";
	private String zonaId = "";
	private String zonaNome = "Mar das Antilhas";
	private String nacionalidadeMercador = "";
	private String fichaMercador = "";
	private List<CartaAtaque> cartas = List.of();
	private List<String> iconesIgnorados = List.of();
	private int sucessosRestantes;
	private int falhasRestantes;
	private String capitaoId = "";
	private String capitaoNome = "";
	private String capitaoNacionalidade = "";
	private String navioTipo = "";
	private int canhoes;
	private int tripulacao;
	private int corJogador;
	private int dadosCombate;
	private boolean operacaoConfirmada;
	private boolean motimDisponivel;
	private boolean voltando;
	private boolean iniciado;
	private boolean resultadoDerrota;
	private boolean resultadoSucesso;
	private boolean resultadoConfirmado;
	private transient ObjetoApresentacao relatorioDerrota = ObjetoApresentacao.empty();
	private String motivoDerrota = "";
	private List<DanoRelatorio> danosDerrota = List.of();
	private List<String> perdasDerrota = List.of();
	private String estadoFichaDerrota = "";
	private List<String> posBatalha = List.of();
	private int ouroSaqueSucesso;
	private int ouroRecebidoSucesso;
	private int bonusMissaoSucesso;
	private int bonusZonaSucesso;
	private List<String> cargasMantidasSucesso = List.of();
	private List<String> cargasPerdidasSucesso = List.of();
	private boolean gloriaGanhaSucesso;
	private String cartaGloriaSucesso = "";

	private final JLabel feedbackLabel = new JLabel(" ", SwingConstants.LEFT);
	private final EstiloComercioPorto.BotaoPorto botaoPrincipal = new EstiloComercioPorto.BotaoPorto(
			"LANÇAR ATAQUE / DISPARAR", true);
	private final EstiloComercioPorto.BotaoPorto botaoDesistir = new EstiloComercioPorto.BotaoPorto(
			"DESISTIR / RECUAR", false);
	private final JPanel painelListaOpcoes = new JPanel();
	private final Map<String, ItemOpcao> linhasOpcao = new LinkedHashMap<>();
	private final JScrollPane rolagemOpcoes;
	private final PainelOpcoes painelOpcoes = new PainelOpcoes();
	private final PainelCena painelCena = new PainelCena();
	private final PainelRecompensa painelRecompensa = new PainelRecompensa();
	private final PainelRodape painelRodape = new PainelRodape();
	private final CardLayout layoutCentro = new CardLayout();
	private final JPanel painelCentro = new JPanel(layoutCentro);
	private final PainelResultadoDerrota painelResultado = new PainelResultadoDerrota();
	private String assinaturaDecisao = "";
	private transient Assinatura assinatura;

	TelaAtaqueMercante(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoVoltar) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoVoltar = aoVoltar == null ? () -> {
		} : aoVoltar;
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(ALTURA_CABECALHO, 18, 10, 18));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 620));

		painelListaOpcoes.setLayout(new BoxLayout(painelListaOpcoes, BoxLayout.Y_AXIS));
		painelListaOpcoes.setOpaque(false);
		rolagemOpcoes = new JScrollPane(painelListaOpcoes);
		rolagemOpcoes.setBorder(null);
		rolagemOpcoes.setOpaque(false);
		rolagemOpcoes.getViewport().setOpaque(false);
		rolagemOpcoes.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagemOpcoes.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagemOpcoes.getVerticalScrollBar().setUnitIncrement(16);
		painelOpcoes.definirConteudo(rolagemOpcoes);

		JPanel conteudo = new JPanel(new BorderLayout(12, 0));
		conteudo.setOpaque(false);
		painelOpcoes.setPreferredSize(new Dimension(348, 0));
		painelCena.setPreferredSize(new Dimension(360, 0));
		painelRecompensa.setPreferredSize(new Dimension(360, 0));
		conteudo.add(painelOpcoes, BorderLayout.WEST);
		conteudo.add(painelCena, BorderLayout.CENTER);
		conteudo.add(painelRecompensa, BorderLayout.EAST);
		painelCentro.setOpaque(false);
		painelCentro.add(conteudo, "combate");
		painelCentro.add(painelResultado, "derrota");
		add(painelCentro, BorderLayout.CENTER);

		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11.5f));
		feedbackLabel.setForeground(EstiloComercioPorto.VERDE_OK);
		feedbackLabel.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 12));
		feedbackLabel.setPreferredSize(new Dimension(460, 54));
		painelRodape.add(feedbackLabel, BorderLayout.WEST);

		botaoPrincipal.setPreferredSize(new Dimension(420, 54));
		botaoPrincipal.setFont(EstiloComercioPorto.fonte(Font.BOLD, 17f));
		botaoPrincipal.setName("acaoAtaqueMercante");
		botaoPrincipal.addActionListener(evento -> confirmar());
		JPanel centroBotao = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
		centroBotao.setOpaque(false);
		centroBotao.add(botaoPrincipal);
		painelRodape.add(centroBotao, BorderLayout.CENTER);

		botaoDesistir.setPreferredSize(new Dimension(210, 40));
		botaoDesistir.setName("desistirAtaqueMercante");
		botaoDesistir.setToolTipText("Desiste do ataque e volta ao tabuleiro");
		botaoDesistir.addActionListener(evento -> cancelar());
		JPanel leste = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		leste.setOpaque(false);
		leste.add(botaoDesistir);
		painelRodape.add(leste, BorderLayout.EAST);
		add(painelRodape, BorderLayout.SOUTH);

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
				"mermar-desistir-ataque");
		getActionMap().put("mermar-desistir-ataque", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent evento) {
				cancelar();
			}
		});
		atualizarBotoes();
	}

	void iniciar(ModeloPartida estadoInicial) {
		iniciado = true;
		resultadoDerrota = false;
		resultadoSucesso = false;
		resultadoConfirmado = false;
		relatorioDerrota = ObjetoApresentacao.empty();
		motivoDerrota = "";
		danosDerrota = List.of();
		perdasDerrota = List.of();
		estadoFichaDerrota = "";
		layoutCentro.show(painelCentro, "combate");
		botaoDesistir.setVisible(true);
		registrarOuvinte();
		atualizar(estadoInicial);
		if (!decisaoId.isBlank()) {
			mostrarFeedback(mensagemInicial(), corFeedback());
		}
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
				TelaAtaqueMercante.this.aoReceberResultado(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				TelaAtaqueMercante.this.aoReceberErro(erro);
			}
		});
	}

	void atualizar(ModeloPartida payloadRecebido) {
		payload = payloadRecebido == null ? ModeloPartida.vazia() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		meuId = privada.getString("jogador").orElse("");
		lerMotim();
		lerPosBatalha();
		decision = payload.getObject("decisaoPendente")
				.or(() -> privada.getObject("decisaoPendente")).orElse(null);
		lerMitigacaoMercante();
		String id = decision == null ? "" : decision.getString("id").orElse("");
		boolean mercante = id.startsWith("MERCANTE_");
		decisaoId = mercante ? id : "";
		decisaoDescricao = mercante ? decision.getString("descricao").orElse("") : "";
		opcoes = mercante ? lerTextos(decision.getArray("opcoes").orElse(ListaApresentacao.empty())) : List.of();
		dadosSelecionaveis = mercante
				? lerInteiros(decision.getArray("dadosSelecionaveis").orElse(ListaApresentacao.empty()))
				: List.of();

		if (decisaoId.isBlank()) {
			if (voltando || resultadoConfirmado) {
				return;
			}
			ObjetoApresentacao relatorio = lerRelatorioAtaque();
			if (relatorio != null) {
				boolean venceu = relatorio.getBoolean("venceu").orElse(false);
				boolean sucesso = relatorio.getBoolean("sucesso").orElse(false);
				if (venceu || sucesso) {
					aplicarResultadoSucesso(relatorio);
				} else {
					aplicarResultadoDerrota(relatorio);
				}
				return;
			}
			if (resultadoDerrota || resultadoSucesso) {
				return;
			}
			if (iniciado) {
				concluirEVoltar();
			}
			return;
		}

		if (resultadoDerrota || resultadoSucesso) {
			sairDoResultadoDerrota();
		}
		ataque = publica.getObject("ataqueMercante")
				.or(() -> privada.getObject("ataqueMercante")).orElse(ObjetoApresentacao.empty());
		lerJogadorENavio();
		lerCenario();
		lerCartas();
		lerTestes();
		atualizarOpcoes();
		atualizarBotoes();
		painelOpcoes.repaint();
		painelCena.repaint();
		painelRecompensa.repaint();
		revalidate();
		repaint();
	}

	private void lerPosBatalha() {
		List<String> lidos = new ArrayList<>();
		boolean aposAtaque = false;
		for (ValorApresentacao valor : publica.getArray("eventos").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao evento)) {
				continue;
			}
			String acao = evento.getString("acao").orElse("");
			if ("ATAQUE_MERCANTE".equals(acao)) {
				lidos.clear();
				aposAtaque = true;
			} else if (aposAtaque && ("ESPECIALISTA".equals(acao)
					|| Partida.ACAO_USAR_CARTA_GLORIA.equals(acao)
					|| "SUCESSAO".equals(acao))) {
				String detalhe = evento.getString("detalhe").orElse("");
				if (!detalhe.isBlank()) {
					lidos.add(detalhe);
				}
			}
		}
		posBatalha = List.copyOf(lidos);
	}

	private String linhaRetornoSobrevivente(ObjetoApresentacao retorno) {
		String porto = retorno.getString("portoOrigem").orElse("");
		String portoNome = retorno.getString("portoOrigemNome").orElse("");
		if (portoNome.isBlank() && !porto.isBlank()) {
			portoNome = RotulosMapa.nomeZona(catalogo, porto, porto);
		}
		StringBuilder linha = new StringBuilder(
				"Sobrevivente: capitão conservado; retorno no próximo turno");
		if (!portoNome.isBlank()) {
			linha.append(" no porto de origem (").append(portoNome).append(')');
		}
		linha.append(" — escolha escuna ou caravela");
		return linha.toString();
	}

	private ObjetoApresentacao lerRelatorioAtaque() {
		ObjetoApresentacao relatorio = privada.getObject("relatorioAtaqueMercante").orElse(null);
		if (relatorio == null) {
			relatorio = publica.getObject("relatorioAtaqueMercante").orElse(null);
		}
		if (relatorio == null) {
			relatorio = payload.getObject("relatorioAtaqueMercante").orElse(null);
		}
		if (relatorio == null || relatorio.isEmpty()) {
			return null;
		}
		String jogador = relatorio.getString("jogador").orElse("");
		if (!jogador.isBlank() && !meuId.isBlank() && !jogador.equals(meuId)) {
			return null;
		}
		return relatorio;
	}

	private void aplicarResultadoDerrota(ObjetoApresentacao relatorio) {
		resultadoDerrota = true;
		resultadoSucesso = false;
		relatorioDerrota = relatorio;
		motivoDerrota = lerMotivoDerrota(relatorio);
		danosDerrota = lerDanosDerrota(relatorio);
		perdasDerrota = lerPerdasDerrota(relatorio);
		ObjetoApresentacao retorno = privada.getObject("retornoPortoOrigem").orElse(null);
		if (retorno != null && !retorno.isEmpty()
				&& perdasDerrota.stream().noneMatch(linha -> linha.contains("Sobrevivente"))) {
			List<String> comRetorno = new ArrayList<>(perdasDerrota);
			comRetorno.add(linhaRetornoSobrevivente(retorno));
			perdasDerrota = List.copyOf(comRetorno);
		}
		estadoFichaDerrota = lerEstadoFichaDerrota(relatorio);
		opcoes = List.of();
		opcaoSelecionada = "";
		assinaturaDecisao = "";
		painelListaOpcoes.removeAll();
		linhasOpcao.clear();
		painelListaOpcoes.revalidate();
		painelListaOpcoes.repaint();
		botaoDesistir.setVisible(false);
		botaoDesistir.setEnabled(false);
		botaoPrincipal.setToolTipText("Aceitar perda e voltar ao tabuleiro");
		atualizarBotoes();
		mostrarFeedback(motivoDerrota, EstiloComercioPorto.VERMELHO_ERRO);
		layoutCentro.show(painelCentro, "derrota");
		painelResultado.repaint();
		painelCentro.revalidate();
		painelCentro.repaint();
		revalidate();
		repaint();
	}

	private void aplicarResultadoSucesso(ObjetoApresentacao relatorio) {
		resultadoSucesso = true;
		resultadoDerrota = false;
		resultadoConfirmado = false;
		motivoDerrota = "Ataque mercante bem-sucedido";
		ouroSaqueSucesso = inteiro(relatorio, "ouroSaque");
		ouroRecebidoSucesso = inteiro(relatorio, "ouroRecebido");
		bonusMissaoSucesso = inteiro(relatorio, "bonusMissao");
		bonusZonaSucesso = inteiro(relatorio, "bonusZona");
		danosDerrota = lerDanosDerrota(relatorio);
		cargasMantidasSucesso = lerCargaRelatorio(relatorio, "cargasMantidas");
		cargasPerdidasSucesso = lerCargaRelatorio(relatorio, "cargasPerdidas");
		gloriaGanhaSucesso = relatorio.getBoolean("gloriaGanha").orElse(false);
		ObjetoApresentacao cartaGloria = relatorio.getObject("cartaGloria")
				.orElse(ObjetoApresentacao.empty());
		String nomeCarta = cartaGloria.getString("nome").orElse("");
		String idCarta = cartaGloria.getString("id").orElse("");
		cartaGloriaSucesso = nomeCarta.isBlank() ? idCarta : nomeCarta;
		opcoes = List.of();
		opcaoSelecionada = "";
		painelListaOpcoes.removeAll();
		linhasOpcao.clear();
		botaoDesistir.setVisible(false);
		botaoDesistir.setEnabled(false);
		botaoPrincipal.setText("CONFIRMAR");
		botaoPrincipal.setEnabled(!resultadoConfirmado && !voltando);
		botaoPrincipal.setToolTipText("Aceitar o resultado e voltar ao tabuleiro");
		mostrarFeedback("Ataque mercante concluído com sucesso", EstiloComercioPorto.VERDE_OK);
		layoutCentro.show(painelCentro, "derrota");
		painelResultado.repaint();
		painelCentro.revalidate();
		painelCentro.repaint();
		revalidate();
		repaint();
	}

	private List<String> lerCargaRelatorio(ObjetoApresentacao relatorio, String chave) {
		List<String> linhas = new ArrayList<>();
		for (ValorApresentacao valor : relatorio.getArray(chave).orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao carga)) {
				continue;
			}
			String mercadoria = carga.getString("mercadoria").orElse("");
			String id = carga.getString("id").orElse("");
			String rotulo = mercadoria.isBlank() ? id : mercadoria;
			if (!rotulo.isBlank()) {
				linhas.add(rotulo);
			}
		}
		return List.copyOf(linhas);
	}

	private void sairDoResultadoDerrota() {
		resultadoDerrota = false;
		resultadoSucesso = false;
		resultadoConfirmado = false;
		relatorioDerrota = ObjetoApresentacao.empty();
		motivoDerrota = "";
		danosDerrota = List.of();
		perdasDerrota = List.of();
		estadoFichaDerrota = "";
		ouroSaqueSucesso = 0;
		ouroRecebidoSucesso = 0;
		bonusMissaoSucesso = 0;
		bonusZonaSucesso = 0;
		cargasMantidasSucesso = List.of();
		cargasPerdidasSucesso = List.of();
		gloriaGanhaSucesso = false;
		cartaGloriaSucesso = "";
		botaoDesistir.setVisible(true);
		botaoPrincipal.setToolTipText(null);
		layoutCentro.show(painelCentro, "combate");
		painelResultado.repaint();
	}

	private String lerMotivoDerrota(ObjetoApresentacao relatorio) {
		String motivo = relatorio.getString("motivo").orElse("");
		if (!motivo.isBlank()) {
			return motivo;
		}
		String codigo = relatorio.getString("motivoCodigo").orElse("");
		return switch (codigo) {
		case "EMBARCACAO_AFUNDADA" -> "Embarcação afundada";
		case "LOCAL_DESTRUIDO" -> "Ataque falhou: local destruído";
		case "MERCADOR_ESCAPOU" -> "Mercador escapou";
		default -> "Ataque mercante sem sucesso";
		};
	}

	private List<DanoRelatorio> lerDanosDerrota(ObjetoApresentacao relatorio) {
		List<DanoRelatorio> lidos = new ArrayList<>();
		for (ValorApresentacao valor : relatorio.getArray("danos").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao objeto)) {
				continue;
			}
			String local = objeto.getString("local").orElse("");
			String rotulo = objeto.getString("rotulo").orElse("");
			if (rotulo.isBlank()) {
				rotulo = rotuloLocal(local);
			}
			int dano = inteiro(objeto, "dano");
			int valorInicial = inteiro(objeto, "valorInicial");
			int impacto = inteiro(objeto, "impactoAtaque");
			boolean destruido = objeto.getBoolean("destruido")
					.orElse(valorInicial > 0 && dano >= valorInicial);
			boolean critico = objeto.getBoolean("critico")
					.orElse(!destruido && valorInicial > 0 && dano > 0 && dano >= valorInicial - 1);
			lidos.add(new DanoRelatorio(rotulo, dano, valorInicial, impacto, destruido, critico));
		}
		if (!lidos.isEmpty()) {
			return List.copyOf(lidos);
		}
		return danosDosRecursos();
	}

	private List<DanoRelatorio> danosDosRecursos() {
		ObjetoApresentacao danos = recursos.getObject("danos").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao locais = recursos.getObject("locaisImpacto")
				.or(() -> navio.getObject("locaisImpacto")).orElse(ObjetoApresentacao.empty());
		int rigidez = inteiro(navio, "rigidez");
		int carga = inteiro(navio, "carga");
		int tripulacao = inteiro(navio, "tripulacao");
		int canhoes = inteiro(navio, "canhoes");
		List<DanoRelatorio> lidos = new ArrayList<>();
		for (String chave : List.of("casco", "mastros", "canhoes", "carga", "tripulacao")) {
			int dano = Math.max(inteiro(danos, chave), inteiro(danos, chave.toUpperCase(Locale.ROOT)));
			int valorInicial = inteiro(locais, chave);
			if (valorInicial <= 0) {
				valorInicial = switch (chave) {
				case "casco", "mastros" -> rigidez;
				case "canhoes" -> canhoes;
				case "carga" -> carga;
				default -> tripulacao;
				};
			}
			boolean destruido = valorInicial > 0 && dano >= valorInicial;
			boolean critico = !destruido && valorInicial > 0 && dano > 0 && dano >= valorInicial - 1;
			lidos.add(new DanoRelatorio(rotuloLocal(chave.toUpperCase(Locale.ROOT)), dano, valorInicial, 0,
					destruido, critico));
		}
		return List.copyOf(lidos);
	}

	private List<String> lerPerdasDerrota(ObjetoApresentacao relatorio) {
		List<String> linhas = new ArrayList<>();
		ObjetoApresentacao perdas = relatorio.getObject("perdas").orElse(ObjetoApresentacao.empty());
		int cargas = inteiro(perdas, "cargasPerdidas", inteiro(relatorio, "cargasDescartadas"));
		if (cargas > 0) {
			StringBuilder linha = new StringBuilder("Cargas perdidas: ").append(cargas);
			List<String> nomes = new ArrayList<>();
			for (ValorApresentacao valor : perdas.getArray("cartasCargaPerdidas").orElse(ListaApresentacao.empty()).values()) {
				if (!(valor instanceof ObjetoApresentacao carta)) {
					continue;
				}
				String mercadoria = carta.getString("mercadoria").orElse("");
				String id = carta.getString("id").orElse("");
				String nome = mercadoria.isBlank() ? id : TokensCarga.nome(mercadoria);
				if (nome == null || nome.isBlank()) {
					nome = id;
				}
				if (!nome.isBlank()) {
					nomes.add(nome);
				}
			}
			if (!nomes.isEmpty()) {
				linha.append(" (").append(String.join(", ", nomes)).append(")");
			}
			linhas.add(linha.toString());
		}
		int ouroNaoObtido = inteiro(perdas, "ouroNaoObtido", inteiro(relatorio, "ouroSaque"));
		if (ouroNaoObtido > 0) {
			linhas.add("Ouro não obtido: " + ouroNaoObtido);
		}
		String nacao = perdas.getString("recompensaNacao")
				.or(() -> relatorio.getString("nacionalidade")).orElse("");
		int recompensa = inteiro(perdas, "recompensaNivel");
		boolean hostilidade = perdas.getBoolean("hostilidade").orElse(recompensa > 0);
		if (hostilidade) {
			StringBuilder linha = new StringBuilder("Recompensa/hostilidade");
			if (!nacao.isBlank()) {
				linha.append(": ").append(nacao.toUpperCase(Locale.ROOT));
			}
			if (recompensa > 0) {
				linha.append(" (nível ").append(recompensa).append(")");
			}
			linhas.add(linha.toString());
		}
		boolean afundada = perdas.getBoolean("embarcacaoAfundada")
				.orElse(relatorio.getBoolean("embarcacaoAfundada").orElse(false));
		if (afundada) {
			linhas.add("Embarcação afundada");
		}
		boolean capitaoMorto = perdas.getBoolean("capitaoMorto")
				.orElse(relatorio.getBoolean("capitaoMorto").orElse(false));
		boolean capitaoConservado = perdas.getBoolean("capitaoConservado")
				.orElse(relatorio.getBoolean("capitaoConservado").orElse(false));
		if (capitaoConservado) {
			String porto = perdas.getString("retornoPortoOrigem")
					.or(() -> relatorio.getString("retornoPortoOrigem")).orElse("");
			String portoNome = porto.isBlank() ? "" : RotulosMapa.nomeZona(catalogo, porto, porto);
			StringBuilder linha = new StringBuilder(
					"Sobrevivente: capitão conservado; retorno no próximo turno");
			if (!portoNome.isBlank()) {
				linha.append(" no porto de origem (").append(portoNome).append(')');
			}
			linha.append(" — escolha escuna ou caravela");
			linhas.add(linha.toString());
		} else if (capitaoMorto) {
			linhas.add("Capitão morto — sucessão será tratada no novo turno");
		}
		if (linhas.isEmpty()) {
			linhas.add("Nenhuma perda adicional registrada.");
		}
		return List.copyOf(linhas);
	}

	private String lerEstadoFichaDerrota(ObjetoApresentacao relatorio) {
		String estado = relatorio.getString("estadoFicha").orElse("");
		if (estado.isBlank()) {
			estado = relatorio.getObject("ficha").flatMap(ficha -> ficha.getString("estado")).orElse("");
		}
		if (estado.isBlank()) {
			estado = "Ficha de Mercador devolvida virada para baixo à trilha";
		}
		return estado;
	}

	private void lerJogadorENavio() {
		ObjetoApresentacao capitao = recursos.getObject("capitao").orElse(ObjetoApresentacao.empty());
		capitaoId = capitao.getString("id").orElse("");
		capitaoNome = capitao.getString("nome").orElse("");
		capitaoNacionalidade = capitao.getString("nacionalidade").orElse("");
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		navioTipo = navio.getString("tipoRotulo").or(() -> navio.getString("tipo")).orElse("");
		ObjetoApresentacao danos = recursos.getObject("danos").orElse(ObjetoApresentacao.empty());
		canhoes = Math.max(0, inteiro(navio, "canhoes") - Math.max(inteiro(danos, "canhoes"),
				inteiro(danos, "CANHOES")));
		int tripulacaoNavio = inteiro(navio, "tripulacao");
		int danoTripulacao = Math.max(inteiro(danos, "tripulacao"), inteiro(danos, "TRIPULACAO"));
		tripulacao = Math.max(0, recursos.getNumber("tripulacaoAtual").map(BigDecimal::intValue)
				.orElse(tripulacaoNavio - danoTripulacao));
		corJogador = ArtesMermar.corJogador(publica, meuId);
		ObjetoApresentacao pericias = capitao.getObject("pericias").orElse(ObjetoApresentacao.empty());
		dadosCombate = Math.max(0, inteiro(pericias, "navegacao"));
	}

	private void lerCenario() {
		zonaId = ataque.getString("zona").orElse("");
		if (zonaId.isBlank()) {
			zonaId = publica.getObject("posicoes").flatMap(posicoes -> posicoes.getObject(meuId))
					.flatMap(posicao -> posicao.getString("zona")).orElse("");
		}
		zonaNome = nomeZona(zonaId);
		nacionalidadeMercador = ataque.getString("nacionalidade").orElse("");
		fichaMercador = ataque.getString("ficha").orElse("");
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		ListaApresentacao trilha = mesa.getArray("mercadoresNaTrilha").orElse(ListaApresentacao.empty());
		if (nacionalidadeMercador.isBlank() && !trilha.values().isEmpty()) {
			ValorApresentacao ultimo = trilha.values().get(trilha.values().size() - 1);
			if (ultimo instanceof ObjetoApresentacao mercador) {
				nacionalidadeMercador = mercador.getString("nacionalidade").orElse("");
				if (fichaMercador.isBlank()) {
					fichaMercador = mercador.getString("id").orElse("");
				}
			}
		}
		if (nacionalidadeMercador.isBlank() && decisaoDescricao != null) {
			Matcher matcher = NACIONALIDADE_DESCRICAO.matcher(decisaoDescricao);
			if (matcher.find()) {
				nacionalidadeMercador = matcher.group(1);
			}
		}
		if (fichaMercador.isBlank() && decisaoDescricao != null) {
			Matcher matcher = Pattern.compile("Mercador\\s+(\\S+)").matcher(decisaoDescricao);
			if (matcher.find()) {
				fichaMercador = matcher.group(1);
			}
		}
		sucessosRestantes = inteiro(ataque, "sucessosRestantes");
		falhasRestantes = inteiro(ataque, "falhasRestantes");
		lerIconesIgnorados();
	}

	private void lerIconesIgnorados() {
		List<String> lidos = new ArrayList<>();
		ObjetoApresentacao cancelados = ataque.getObject("impactosCancelados")
				.orElse(ObjetoApresentacao.empty());
		for (String chave : cancelados.keys()) {
			int quantidade = inteiro(cancelados, chave);
			if (quantidade <= 0) {
				continue;
			}
			String rotulo = rotuloLocal(chave);
			lidos.add(quantidade > 1 ? rotulo + " x" + quantidade : rotulo);
		}
		int fugas = inteiro(ataque, "fugasCanceladas");
		if (fugas > 0) {
			lidos.add(fugas > 1 ? "Fuga x" + fugas : "Fuga");
		}
		iconesIgnorados = List.copyOf(lidos);
	}

	private void lerMitigacaoMercante() {
		mitigacaoMercante = privada.getObject("mitigacaoAtaqueMercante").orElse(null);
		facesMitigacao.clear();
		dadosMitigacao = 0;
		sucessosMitigacao = 0;
		nomeMitigacao = "Presa fácil";
		if (mitigacaoMercante == null) {
			return;
		}
		nomeMitigacao = mitigacaoMercante.getString("nome").orElse("Presa fácil");
		dadosMitigacao = inteiro(mitigacaoMercante, "dadosRolados");
		sucessosMitigacao = inteiro(mitigacaoMercante, "sucessos");
		for (ValorApresentacao valor : mitigacaoMercante.getArray("faces")
				.orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				facesMitigacao.add(new DadoFace(objeto.getBoolean("sucesso").orElse(false),
						inteiro(objeto, "valorNumerico")));
			}
		}
	}

	String textoMitigacao() {
		if (mitigacaoMercante == null) {
			return decisaoId.startsWith(Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA)
					|| decisaoId.startsWith(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO)
							? decisaoDescricao : "";
		}
		String faces = facesMitigacao.stream()
				.map(face -> face.sucesso() ? "CAVEIRA" : String.valueOf(face.valor()))
				.collect(java.util.stream.Collectors.joining(", "));
		return nomeMitigacao + ": " + dadosMitigacao + " dado(s) rolado(s) [" + faces + "] • "
				+ sucessosMitigacao + " sucesso(s)";
	}

	String textoIconesIgnorados() {
		if (iconesIgnorados.isEmpty()) {
			return "";
		}
		return "Ícones ignorados: " + String.join(", ", iconesIgnorados);
	}

	private String nomeZona(String id) {
		if (id == null || id.isBlank()) {
			return "Mar das Antilhas";
		}
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		for (ValorApresentacao valor : mesa.getArray("zonas").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao zona && id.equals(zona.getString("id").orElse(""))) {
				String nome = zona.getString("nome").orElse("");
				if (!nome.isBlank()) {
					return RotulosMapa.nomeZona(catalogo, id, nome);
				}
			}
		}
		String nome = RotulosMapa.nomeZona(catalogo, id, id);
		return nome == null || nome.isBlank() || nome.equalsIgnoreCase(id) ? id : nome;
	}

	private void lerCartas() {
		List<CartaAtaque> lidas = new ArrayList<>();
		for (ValorApresentacao valor : ataque.getArray("cartas").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao objeto)) {
				continue;
			}
			String id = objeto.getString("id").orElse("");
			if (id.isBlank()) {
				continue;
			}
			String mercadoria = objeto.getString("mercadoria").orElse("");
			int saque = inteiro(objeto, "saqueOuro");
			int fuga = inteiro(objeto, "fuga");
			List<String> impactos = new ArrayList<>();
			ObjetoApresentacao mapa = objeto.getObject("impactos").orElse(ObjetoApresentacao.empty());
			for (String local : mapa.keys()) {
				int quantidade = inteiro(mapa, local);
				if (quantidade > 0) {
					impactos.add(rotuloLocal(local) + " " + quantidade);
				}
			}
			String nome = TokensCarga.nome(mercadoria);
			lidas.add(new CartaAtaque(id, mercadoria, nome.isBlank() ? "Carga ?" : nome, saque, fuga,
					String.join(", ", impactos)));
		}
		cartas = List.copyOf(lidas);
	}

	private void lerTestes() {
		testeAtaque = null;
		testeRastreio = null;
		for (ValorApresentacao valor : publica.getArray("testesPericia").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao teste)) {
				continue;
			}
			String jogador = teste.getString("jogador").orElse("");
			if (!meuId.isBlank() && !meuId.equals(jogador)) {
				continue;
			}
			String contexto = teste.getString("contexto").orElse("");
			if (Partida.CONTEXTO_ATAQUE_MERCANTE.equalsIgnoreCase(contexto)) {
				testeAtaque = teste;
			} else if (Partida.ACAO_RASTREAR.equalsIgnoreCase(contexto)) {
				testeRastreio = teste;
			}
		}
		if (testeAtaque != null) {
			dadosCombate = inteiro(testeAtaque, "quantidadeDados", dadosCombate);
		}
	}

	private void atualizarOpcoes() {
		String assinatura = decisaoId + "|" + String.join(",", opcoes);
		boolean rebuild = !assinatura.equals(assinaturaDecisao);
		assinaturaDecisao = assinatura;
		if (rebuild) {
			dadosSelecionados.clear();
			painelListaOpcoes.removeAll();
			linhasOpcao.clear();
			for (String opcao : opcoes) {
				ItemOpcao linha = new ItemOpcao(opcao);
				linhasOpcao.put(opcao, linha);
				painelListaOpcoes.add(linha);
				painelListaOpcoes.add(Box.createVerticalStrut(6));
			}
			if (decisaoId.startsWith("MERCANTE_GLORIA_NAVEGACAO_")) {
				JLabel instrucao = new JLabel("Dados a repetir (nenhum = todos):");
				instrucao.setForeground(EstiloComercioPorto.CREME);
				painelListaOpcoes.add(instrucao);
				JPanel dados = new JPanel(new FlowLayout(FlowLayout.LEFT));
				dados.setOpaque(false);
				for (Integer indice : dadosSelecionaveis) {
					JToggleButton botao = new JToggleButton(rotuloDadoAtaque(indice));
					botao.setName("dadoGloriaMercante:" + indice);
					botao.setEnabled(podeResolver());
					botao.addActionListener(evento -> {
						if (botao.isSelected()) {
							dadosSelecionados.add(indice);
						} else {
							dadosSelecionados.remove(indice);
						}
					});
					dados.add(botao);
				}
				painelListaOpcoes.add(dados);
			}
			if (decisaoId.startsWith(Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA)
					|| decisaoId.startsWith(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO)) {
				JLabel instrucao = new JLabel(textoMitigacao());
				instrucao.setName("instrucaoMitigacaoMercante");
				instrucao.setForeground(EstiloComercioPorto.CREME);
				painelListaOpcoes.add(instrucao);
			}
			painelListaOpcoes.revalidate();
			painelListaOpcoes.repaint();
		}
		if (!opcoes.contains(opcaoSelecionada)) {
			opcaoSelecionada = opcaoPadrao();
		}
		for (ItemOpcao linha : linhasOpcao.values()) {
			linha.atualizarSelecao();
		}
		atualizarBotoes();
	}

	private String opcaoPadrao() {
		if (opcoes.contains(Partida.OPCAO_NAO_USAR)) {
			return Partida.OPCAO_NAO_USAR;
		}
		if (decisaoId.startsWith("MERCANTE_ATAQUE_") && opcoes.contains(Partida.OPCAO_ATACAR_MERCANTE)) {
			return Partida.OPCAO_ATACAR_MERCANTE;
		}
		if (opcoes.contains(Partida.OPCAO_PARAR)) {
			return Partida.OPCAO_PARAR;
		}
		if (opcoes.contains(Partida.OPCAO_DEIXAR_PARTIR_MERCANTE)) {
			return Partida.OPCAO_DEIXAR_PARTIR_MERCANTE;
		}
		return opcoes.isEmpty() ? "" : opcoes.get(0);
	}

	private String opcaoEfetiva() {
		if (!opcaoSelecionada.isBlank() && opcoes.contains(opcaoSelecionada)) {
			return opcaoSelecionada;
		}
		return opcaoPadrao();
	}

	private void atualizarBotoes() {
		if (resultadoDerrota || resultadoSucesso) {
			botaoPrincipal.setText("CONFIRMAR");
			botaoPrincipal.setEnabled(!resultadoConfirmado && !voltando);
			botaoDesistir.setEnabled(false);
			botaoDesistir.setVisible(false);
			return;
		}
		String opcao = opcaoEfetiva();
		botaoPrincipal.setText(rotuloBotaoPrincipal(opcao));
		botaoPrincipal.setEnabled(!decisaoId.isBlank() && !opcao.isBlank() && podeResolver());
		botaoDesistir.setEnabled(!voltando);
		botaoDesistir.setVisible(true);
	}

	private boolean podeResolver() {
		if (enviador == null || decisaoId.isBlank() || decision == null) {
			return false;
		}
		String jogador = decision.getString("jogador").orElse("");
		return jogador.isBlank() || meuId.isBlank() || jogador.equals(meuId);
	}

	private String rotuloBotaoPrincipal(String opcao) {
		if (opcao == null || opcao.isBlank()) {
			return "SELECIONE UMA OPÇÃO";
		}
		if (Partida.OPCAO_ATACAR_MERCANTE.equals(opcao)) {
			return "LANÇAR ATAQUE / DISPARAR";
		}
		if (Partida.OPCAO_DEIXAR_PARTIR_MERCANTE.equals(opcao)) {
			return "DESISTIR / RECUAR";
		}
		if (Partida.OPCAO_PARAR.equals(opcao)) {
			return "PARAR E RESOLVER ATAQUE";
		}
		if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "CONTINUAR SEM USAR CARTA";
		}
		if (Partida.OPCAO_ESPECIALISTA_NAVEGACAO.equals(opcao)) {
			return "USAR MESTRE EM VELEJAR";
		}
		if (Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO.equals(opcao)) {
			return "USAR MESTRE ATIRADOR";
		}
		if (opcao.startsWith("CARTA-GLORIA-")) {
			return "USAR CARTA DE GLÓRIA";
		}
		if (Partida.OPCAO_ADICIONAR_CARGA.equals(opcao)) {
			return "ADICIONAR CARTA DE CARGA";
		}
		if (opcao.startsWith(Partida.OPCAO_DESCARTAR_CARGA)) {
			return "CONFIRMAR DESCARTE";
		}
		if (opcao.startsWith(Partida.OPCAO_TROCAR_CARGA)) {
			return "CONFIRMAR TROCA";
		}
		if (opcao.startsWith(Partida.OPCAO_MANTER_CARGAS)) {
			return "CONFIRMAR CARGA";
		}
		if (ehNacionalidade(opcao)) {
			return "CONFIRMAR NACIONALIDADE";
		}
		return "USAR ARMA ESPECIAL";
	}

	void selecionarOpcao(String opcao) {
		if (opcao == null || !opcoes.contains(opcao)) {
			return;
		}
		opcaoSelecionada = opcao;
		for (ItemOpcao linha : linhasOpcao.values()) {
			linha.atualizarSelecao();
		}
		atualizarBotoes();
		repaint();
	}

	private void confirmar() {
		if (resultadoDerrota || resultadoSucesso) {
			confirmarResultadoDerrota();
			return;
		}
		if (!podeResolver()) {
			mostrarErro("Nenhuma decisão de ataque pendente para resolver.");
			return;
		}
		String opcao = opcaoEfetiva();
		if (opcao.isBlank()) {
			mostrarErro("Selecione uma opção de ataque.");
			return;
		}
		enviarDecisao(opcao, "Resolver ataque: " + tituloOpcao(opcao));
	}

	private void confirmarResultadoDerrota() {
		if (resultadoConfirmado || voltando) {
			return;
		}
		resultadoConfirmado = true;
		atualizarBotoes();
		if (enviador != null) {
			Thread.ofVirtual().name("mermar-confirmar-relatorio-mercante").start(() -> {
				try {
					enviador.enviar(new EventoJogo.ConfirmarRelatorioBatalha());
				} catch (Exception e) {
					LOG.debug("Falha ao confirmar relatório do ataque mercante", e);
				}
			});
		}
		concluirEVoltar();
	}

	private void cancelar() {
		if (resultadoDerrota || resultadoSucesso || voltando) {
			return;
		}
		if (opcoes.contains(Partida.OPCAO_DEIXAR_PARTIR_MERCANTE)) {
			enviarDecisao(Partida.OPCAO_DEIXAR_PARTIR_MERCANTE, "Desistir do ataque");
			return;
		}
		if (opcoes.contains(Partida.OPCAO_PARAR)) {
			enviarDecisao(Partida.OPCAO_PARAR, "Parar e resolver ataque");
			return;
		}
		if (opcoes.contains(Partida.OPCAO_NAO_USAR)) {
			enviarDecisao(Partida.OPCAO_NAO_USAR, "Continuar sem usar carta");
			return;
		}
		sairSemComando();
	}

	private void enviarDecisao(String opcao, String descricao) {
		if (enviador == null) {
			mostrarErro("Sem conexão ativa para enviar comandos.");
			return;
		}
		List<Integer> dados = decisaoId.startsWith("MERCANTE_GLORIA_NAVEGACAO_")
				&& !Partida.OPCAO_NAO_USAR.equals(opcao)
				? new ArrayList<>(dadosSelecionados) : List.of();
		EventoJogo comando = new EventoJogo.ResolverDecisao(decisaoId, opcao, dados);
		mostrarFeedback("Enviando: " + descricao + "...", EstiloComercioPorto.CREME);
		Thread.ofVirtual().name("mermar-ataque-mercante").start(() -> {
			try {
				enviador.enviar(comando);
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage();
				LOG.debug("Falha ao enviar decisão do ataque mercante", e);
				SwingUtilities.invokeLater(() -> mostrarErro("Falha ao enviar: " + mensagem));
			}
		});
	}

	void aoReceberResultado(ModeloResultado resultadoResposta) {
		if (resultaoIgnorado(resultadoResposta)) {
			return;
		}
		if (resultadoResposta.duplicado()) {
			mostrarFeedback("Comando já aplicado anteriormente (duplicado ignorado).",
					EstiloComercioPorto.CREME);
		} else if (resultadoResposta.aplicado()) {
			operacaoConfirmada = true;
			String detalhe = resultadoResposta.detalhe();
			mostrarFeedback(detalhe.isBlank() ? "Ação aplicada." : detalhe, corFeedback());
		} else {
			mostrarErro("Comando não aplicado.");
		}
	}

	private boolean resultaoIgnorado(ModeloResultado resultado) {
		return resultado == null || resultadoDerrota || resultadoSucesso;
	}

	private void concluirEVoltar() {
		if (voltando) {
			return;
		}
		voltando = true;
		desativar();
		aoVoltar.run();
	}

	private void sairSemComando() {
		concluirEVoltar();
	}

	private Color corFeedback() {
		return EstiloComercioPorto.VERDE_OK;
	}

	private void lerMotim() {
		motimDisponivel = false;
		if (recursos == null) {
			return;
		}
		for (String chave : List.of("cartasGloria", "cartas")) {
			for (ValorApresentacao valor : recursos.getArray(chave)
					.orElse(ListaApresentacao.empty()).values()) {
				if (!(valor instanceof ObjetoApresentacao objeto)) {
					continue;
				}
				String efeito = objeto.getString("efeitoCodigo").orElse("");
				if (efeito.isBlank()) {
					efeito = objeto.getObject("detalhes")
							.flatMap(detalhes -> detalhes.getString("efeitoCodigo")).orElse("");
				}
				if (EfeitoCarta.MOTIM.equals(efeito)) {
					motimDisponivel = true;
					return;
				}
			}
		}
	}

	String resumoMotim() {
		return motimDisponivel
				? "Motim disponível: ao receber 12+ Ouros de ouro base no saque, escolha pagar 5 Ouros ou testar Liderança."
				: " ";
	}

	boolean motimDisponivel() {
		return motimDisponivel;
	}

	private String mensagemInicial() {
		String base;
		if (!textoMitigacao().isBlank()) {
			base = textoMitigacao() + " — escolha os ícones de impacto a ignorar.";
		} else if (testeRastreio != null) {
			boolean sucesso = testeRastreio.getBoolean("sucesso").orElse(false);
			int sucessos = inteiro(testeRastreio, "sucessos");
			base = "Rolagem de Rastreamento: " + (sucesso ? "SUCESSO" : "FALHA")
					+ " (" + sucessos + ") — mercador interceptado!";
		} else {
			base = "Mercador interceptado! Escolha uma opção do plano de ataque.";
		}
		return motimDisponivel ? base + " " + resumoMotim().trim() : base;
	}

	void aoReceberErro(ErroJogo erro) {
		String codigo = erro == null ? "ERRO" : erro.codigo();
		String mensagem = erro == null || erro.mensagem().isBlank() ? "Falha no comando" : erro.mensagem();
		mostrarErro(codigo + ": " + mensagem);
	}

	private void mostrarErro(String texto) {
		mostrarFeedback(texto, EstiloComercioPorto.VERMELHO_ERRO);
	}

	private void mostrarFeedback(String texto, Color cor) {
		feedbackLabel.setText(texto == null ? "" : texto);
		feedbackLabel.setForeground(cor);
		feedbackLabel.setToolTipText(texto);
		String mensagem = texto == null ? "" : texto;
		if (cor != null && cor.equals(EstiloComercioPorto.VERMELHO_ERRO)) {
			notificador.erro(mensagem);
		} else if (mensagem.startsWith("Rolagem de Rastreamento:")) {
			notificador.resultadoTeste(mensagem, mensagem.contains(": SUCESSO"));
		}
		painelRodape.repaint();
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	private String faseCombate() {
		if (decisaoId.startsWith("MERCANTE_GLORIA_")
				|| decisaoId.startsWith(Partida.DECISAO_MERCANTE_FUGA_GLORIA)) {
			return "CARTA DE GLÓRIA";
		}
		if (decisaoId.startsWith(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO)) {
			return "MESTRE ATIRADOR";
		}
		if (decisaoId.startsWith("MERCANTE_ATAQUE_")) {
			return "RASTREAMENTO & ATAQUE";
		}
		if (decisaoId.startsWith("MERCANTE_ARMA_")) {
			return "CONVERSÃO DE FALHA";
		}
		if (decisaoId.startsWith("MERCANTE_CARGA_")) {
			return "SAQUE DA CARGA";
		}
		if (decisaoId.startsWith("MERCANTE_NACIONALIDADE_")) {
			return "IDENTIFICAÇÃO DO MERCANTE";
		}
		return "RASTREAMENTO & ATAQUE";
	}

	private String tituloOpcao(String opcao) {
		if (opcao == null) {
			return "";
		}
		if (Partida.OPCAO_ATACAR_MERCANTE.equals(opcao)) {
			return "ATACAR E SAQUEAR";
		}
		if (Partida.OPCAO_DEIXAR_PARTIR_MERCANTE.equals(opcao)) {
			return "DEIXAR PARTIR";
		}
		if (Partida.OPCAO_PARAR.equals(opcao)) {
			return "PARAR E RESOLVER";
		}
		if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "CONTINUAR SEM USAR";
		}
		if (Partida.OPCAO_ESPECIALISTA_NAVEGACAO.equals(opcao)) {
			return "MESTRE EM VELEJAR";
		}
		if (Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO.equals(opcao)) {
			return "MESTRE ATIRADOR";
		}
		if (opcao.startsWith("CARTA-GLORIA-")) {
			int separador = opcao.indexOf('@');
			String id = separador < 0 ? opcao : opcao.substring(0, separador);
			return catalogo.cartas(TipoCarta.GLORIA).stream()
					.filter(carta -> carta.id().equals(id))
					.map(carta -> carta.detalhes().nome().toUpperCase(Locale.ROOT))
					.findFirst().orElse(id);
		}
		if (Partida.OPCAO_ADICIONAR_CARGA.equals(opcao)) {
			return "ADICIONAR CARGA";
		}
		if (opcao.startsWith(Partida.OPCAO_DESCARTAR_CARGA)) {
			return "DESCARTAR " + nomeCarta(opcao.substring(Partida.OPCAO_DESCARTAR_CARGA.length()));
		}
		if (opcao.startsWith(Partida.OPCAO_TROCAR_CARGA)) {
			return "TROCAR " + nomeCarta(opcao.substring(Partida.OPCAO_TROCAR_CARGA.length()));
		}
		if (opcao.startsWith(Partida.OPCAO_MANTER_CARGAS)) {
			return "MANTER " + nomesCartas(opcao.substring(Partida.OPCAO_MANTER_CARGAS.length()));
		}
		if (ehNacionalidade(opcao)) {
			return "NACIONALIDADE: " + opcao;
		}
		return "USAR ARMA ESPECIAL";
	}

	private String subtituloOpcao(String opcao) {
		if (opcao == null) {
			return "";
		}
		if (Partida.OPCAO_ATACAR_MERCANTE.equals(opcao)) {
			return "Revela 3 cartas de carga e resolve saque, fuga e impactos";
		}
		if (Partida.OPCAO_DEIXAR_PARTIR_MERCANTE.equals(opcao)) {
			return "Recua sem atacar e volta ao tabuleiro";
		}
		if (Partida.OPCAO_PARAR.equals(opcao)) {
			return "Encerra o ataque com as cartas atuais";
		}
		if (Partida.OPCAO_NAO_USAR.equals(opcao)) {
			return "Continua o ataque sem usar carta";
		}
		if (Partida.OPCAO_ESPECIALISTA_NAVEGACAO.equals(opcao)) {
			return "Repete os dados de Navegação selecionados (1 uso por batalha)";
		}
		if (Partida.OPCAO_USAR_ESPECIALISTA_IMPACTO.equals(opcao)) {
			return "Cancela 1 impacto nos canhões (1 uso por ataque mercante)";
		}
		if (opcao.startsWith("CARTA-GLORIA-")) {
			if (decisaoId.startsWith(Partida.DECISAO_MERCANTE_FUGA_GLORIA)) {
				return "Descarta as cartas compradas e encerra o ataque mercante";
			}
			int separador = opcao.indexOf('@');
			String nome = tituloOpcao(opcao);
			if (separador >= 0) {
				String alvo = opcao.substring(separador + 1);
				if (alvo.contains(",")) {
					String locais = java.util.Arrays.stream(alvo.split(","))
							.map(TelaAtaqueMercante::rotuloLocal)
							.collect(java.util.stream.Collectors.joining(", "));
					return nome + " — ignorar impactos em " + locais;
				}
				return nome + " — ignorar "
						+ ("FUGA".equals(alvo) ? "fuga" : "impacto em " + rotuloLocal(alvo));
			}
			return nome + " — repete os dados de Navegação selecionados";
		}
		if (Partida.OPCAO_ADICIONAR_CARGA.equals(opcao)) {
			return "Usa 1 sucesso para comprar nova carta de carga";
		}
		if (opcao.startsWith(Partida.OPCAO_DESCARTAR_CARGA)) {
			String id = opcao.substring(Partida.OPCAO_DESCARTAR_CARGA.length());
			return id + resumoCarta(id);
		}
		if (opcao.startsWith(Partida.OPCAO_TROCAR_CARGA)) {
			String id = opcao.substring(Partida.OPCAO_TROCAR_CARGA.length());
			return id + resumoCarta(id);
		}
		if (opcao.startsWith(Partida.OPCAO_MANTER_CARGAS)) {
			return "Escolhe quais cartas de carga guardar após os impactos";
		}
		if (ehNacionalidade(opcao)) {
			return "Define a nacionalidade do navio mercante";
		}
		return opcao + " — arma especial disponível";
	}

	private String rotuloDadoAtaque(int indice) {
		ListaApresentacao faces = testeAtaque == null ? ListaApresentacao.empty()
				: testeAtaque.getArray("dados").orElse(ListaApresentacao.empty());
		if (indice >= 0 && indice < faces.size() && faces.get(indice) instanceof ObjetoApresentacao face) {
			return (indice + 1) + ": " + face.getString("face").orElse("?");
		}
		return "Dado " + (indice + 1);
	}

	private String resumoCarta(String id) {
		for (CartaAtaque carta : cartas) {
			if (carta.id().equals(id)) {
				StringBuilder texto = new StringBuilder(" · saque ").append(carta.saque());
				if (carta.fuga() > 0) {
					texto.append(", fuga ").append(carta.fuga());
				}
				if (!carta.impactos().isBlank()) {
					texto.append(", ").append(carta.impactos());
				}
				return texto.toString();
			}
		}
		return "";
	}

	private String nomeCarta(String id) {
		for (CartaAtaque carta : cartas) {
			if (carta.id().equals(id)) {
				return carta.nome();
			}
		}
		return id;
	}

	private String nomesCartas(String ids) {
		return java.util.Arrays.stream(ids.split(","))
				.map(this::nomeCarta)
				.collect(java.util.stream.Collectors.joining(" + "));
	}

	private boolean ehNacionalidade(String opcao) {
		if (opcao == null || opcao.isBlank()) {
			return false;
		}
		for (Nacao nacao : Nacao.values()) {
			if (nacao.name().equalsIgnoreCase(opcao)) {
				return true;
			}
		}
		return false;
	}

	private int iconeOpcao(String opcao) {
		if (opcao == null) {
			return 0;
		}
		if (Partida.OPCAO_ATACAR_MERCANTE.equals(opcao)) {
			return 0;
		}
		if (Partida.OPCAO_DEIXAR_PARTIR_MERCANTE.equals(opcao)) {
			return 1;
		}
		if (Partida.OPCAO_PARAR.equals(opcao)) {
			return 2;
		}
		if (Partida.OPCAO_ADICIONAR_CARGA.equals(opcao)) {
			return 3;
		}
		if (opcao.startsWith(Partida.OPCAO_DESCARTAR_CARGA)) {
			return 4;
		}
		if (opcao.startsWith(Partida.OPCAO_TROCAR_CARGA)) {
			return 5;
		}
		if (opcao.startsWith(Partida.OPCAO_MANTER_CARGAS)) {
			return 6;
		}
		if (ehNacionalidade(opcao)) {
			return 7;
		}
		return 6;
	}

	private String nomeArma(String id) {
		if (catalogo != null) {
			for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
				if (carta.id().equalsIgnoreCase(id)) {
					String rotulo = CartasCatalogo.rotuloArmaEspecial(carta);
					return rotulo == null || rotulo.isBlank() ? id : rotulo;
				}
			}
		}
		return id;
	}

	private String textoMercador() {
		String nacao = nacionalidadeMercador == null || nacionalidadeMercador.isBlank()
				? "?" : nacionalidadeMercador.toUpperCase(Locale.ROOT);
		return nacao;
	}

	private int totalSaque() {
		int total = 0;
		for (CartaAtaque carta : cartas) {
			total += carta.saque();
		}
		return total;
	}

	private int totalFuga() {
		int total = 0;
		for (CartaAtaque carta : cartas) {
			total += carta.fuga();
		}
		return total;
	}

	private String textoOuroEsperado() {
		if (cartas.isEmpty()) {
			return "3 a 15 Ouro";
		}
		int total = totalSaque();
		return total + " Ouro";
	}

	private String textoRisco() {
		String nacao = nacionalidadeMercador == null || nacionalidadeMercador.isBlank()
				? "nação do mercador" : nacionalidadeMercador;
		if (nacao.equalsIgnoreCase("DESCONHECIDA")) {
			nacao = "nação do mercador";
		} else {
			nacao = nacao.toLowerCase(Locale.ROOT);
			nacao = nacao.substring(0, 1).toUpperCase(Locale.ROOT) + nacao.substring(1);
		}
		StringBuilder texto = new StringBuilder("Aviso: Atacar este navio gera +1 Recompensa da ")
				.append(nacao).append(".");
		if (!cartas.isEmpty()) {
			texto.append(" Fuga total ").append(totalFuga()).append("; saque ").append(totalSaque())
					.append(" Ouro.");
			if (sucessosRestantes > 0 || falhasRestantes > 0) {
				texto.append(" Sucessos restantes: ").append(sucessosRestantes)
						.append("; falhas restantes: ").append(falhasRestantes).append('.');
			}
		}
		return texto.toString();
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		pintarFundoMar(g2, getWidth(), getHeight());
		pintarCabecalho(g2, getWidth());
		g2.dispose();
	}

	private void pintarCabecalho(Graphics2D g2, int largura) {
		EstiloComercioPorto.pintarPlacaTitulo(g2, largura / 2, 8,
				"ATAQUE MERCANTE - " + zonaNome.toUpperCase(Locale.ROOT), 23f);
		g2.setColor(EstiloComercioPorto.cor(0x0B1318, 150));
		g2.fillRect(0, 56, largura, ALTURA_CABECALHO - 60);
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.6f));
		g2.drawLine(0, 57, largura, 57);
		g2.drawLine(0, ALTURA_CABECALHO - 3, largura, ALTURA_CABECALHO - 3);

		int margem = 18;
		int larguraEsq = (int) (largura * 0.30);
		int larguraDir = (int) (largura * 0.30);
		int inicioEsqFim = margem + larguraEsq;
		int inicioDir = Math.max(largura - margem - larguraDir, inicioEsqFim + 260);
		int centroX = (inicioEsqFim + inicioDir) / 2;

		pintarJogadorCabecalho(g2, margem, larguraEsq);
		pintarFaseCabecalho(g2, centroX, Math.max(240, inicioDir - inicioEsqFim));
		pintarMercadorCabecalho(g2, inicioDir, Math.max(180, largura - margem - inicioDir));
	}

	private void pintarJogadorCabecalho(Graphics2D g2, int x, int larguraBloco) {
		int tamanho = 60;
		int y = 68;
		EstiloComercioPorto.desenharRetrato(g2, catalogo, capitaoId, capitaoNome, capitaoNacionalidade,
				x, y, tamanho);
		int textoX = x + tamanho + 12;
		int limite = Math.max(100, larguraBloco - tamanho - 18);
		Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 14f);
		String nome = "CAPITÃO " + (capitaoNome == null || capitaoNome.isBlank()
				? "?" : capitaoNome.toUpperCase(Locale.ROOT));
		g2.setFont(fonteNome);
		String nomeVisivel = EstiloComercioPorto.textoQueCabe(g2, nome, fonteNome, limite - 34);
		g2.setColor(EstiloComercioPorto.CREME);
		g2.drawString(nomeVisivel, textoX, y + 19);
		int larguraNome = g2.getFontMetrics().stringWidth(nomeVisivel);
		EstiloComercioPorto.desenharBandeira(g2, capitaoNacionalidade,
				Math.min(textoX + larguraNome + 8, x + larguraBloco - 26), y + 6);
		Font fonteNavio = EstiloComercioPorto.fonte(Font.PLAIN, 12.5f);
		g2.setFont(fonteNavio);
		g2.setColor(new Color(0xD9C9A4));
		g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
				navioTipo.isBlank() ? "Sem embarcação" : navioTipo, fonteNavio, limite), textoX, y + 38);
		Font fonteForca = EstiloComercioPorto.fonteSans(Font.BOLD, 10f);
		g2.setFont(fonteForca);
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
				"FORÇA DE COMBATE: " + canhoes + " CANHÕES • " + tripulacao + " TRIPULAÇÃO",
				fonteForca, limite + 16), textoX, y + 56);
	}

	private void pintarFaseCabecalho(Graphics2D g2, int centroX, int larguraDisponivel) {
		int largura = Math.min(larguraDisponivel, 300);
		int altura = 60;
		int x = centroX - largura / 2;
		int y = 68;
		RoundRectangle2D placa = new RoundRectangle2D.Double(x, y, largura, altura, 12, 12);
		g2.setPaint(new GradientPaint(x, y, new Color(0x1B2B34), x, y + altura,
				new Color(0x0D171C)));
		g2.fill(placa);
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.8f));
		g2.draw(placa);
		desenharEspadasCruzadas(g2, x + 26, y + altura / 2, 26);
		g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
		g2.setColor(new Color(0xD8C9A8));
		EstiloComercioPorto.textoCentralizado(g2, "FASE DE COMBATE:", centroX + 14, y + 23);
		Font fonteFase = EstiloComercioPorto.fonte(Font.BOLD, 15f);
		g2.setFont(fonteFase);
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, faseCombate(), fonteFase, largura - 62), centroX + 14,
				y + 44);
		desenharExplosao(g2, x + largura - 20, y + 18, 13);
	}

	private void pintarMercadorCabecalho(Graphics2D g2, int x, int larguraBloco) {
		int centroX = x + larguraBloco / 2;
		String titulo = "NAVIO MERCANTE " + textoMercador();
		Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 15f);
		g2.setFont(fonteTitulo);
		String tituloVisivel = EstiloComercioPorto.textoQueCabe(g2, titulo, fonteTitulo, larguraBloco - 40);
		FontMetrics fm = g2.getFontMetrics();
		int larguraTitulo = fm.stringWidth(tituloVisivel);
		int inicio = centroX - (larguraTitulo + 34) / 2;
		g2.setColor(EstiloComercioPorto.CREME);
		g2.drawString(tituloVisivel, inicio, 92);
		EstiloComercioPorto.desenharBandeira(g2, nacionalidadeMercador, inicio + larguraTitulo + 8, 79);
		Font fonteLinha = EstiloComercioPorto.fonteSans(Font.BOLD, 10f);
		g2.setFont(fonteLinha);
		g2.setColor(new Color(0xE2D3B2));
		int cartasQtd = cartas.isEmpty() ? 3 : cartas.size();
		String linha = "CARGA: " + cartasQtd + " CARTAS DE CARGA  •  OURO ESPERADO: " + textoOuroEsperado();
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, linha, fonteLinha, larguraBloco - 16), centroX, 114);
		String linha2 = "FUGA: " + (cartas.isEmpty() ? "?" : String.valueOf(totalFuga()))
				+ "  •  RISCO: +1 RECOMPENSA";
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, linha2, fonteLinha, larguraBloco - 16), centroX, 132);
	}

	private static void pintarFundoMar(Graphics2D g2, int largura, int altura) {
		int horizonte = (int) (altura * 0.52);
		g2.setPaint(new GradientPaint(0, 0, new Color(0x1D2C3A), 0, horizonte,
				new Color(0x5F7481)));
		g2.fillRect(0, 0, largura, horizonte);
		for (int i = 0; i < 14; i++) {
			int cx = (int) ((i * 137.0 + 60) % Math.max(1, largura));
			int cy = 40 + (i * 37) % Math.max(1, horizonte - 60);
			int rw = 150 + (i % 4) * 80;
			int rh = 45 + (i % 3) * 22;
			g2.setColor(EstiloComercioPorto.cor(0x223342, 70 + (i % 3) * 18));
			g2.fillOval(cx - rw / 2, cy - rh / 2, rw, rh);
		}
		g2.setPaint(new GradientPaint(0, horizonte, new Color(0x1D4C60), 0, altura,
				new Color(0x0A202B)));
		g2.fillRect(0, horizonte, largura, altura - horizonte);
		g2.setColor(EstiloComercioPorto.cor(0xCBD9E0, 35));
		g2.setStroke(new BasicStroke(1.2f));
		for (int y = horizonte + 18; y < altura; y += 26) {
			int amplitude = 4 + (y - horizonte) / 40;
			Path2D onda = new Path2D.Double();
			onda.moveTo(0, y);
			for (int x = 0; x <= largura; x += 36) {
				double delta = Math.sin((x + y) / 58.0) * amplitude;
				onda.lineTo(x, y + delta);
			}
			g2.draw(onda);
		}
		g2.setPaint(new GradientPaint(0, 0, EstiloComercioPorto.cor(0x000000, 120), 120, 0,
				EstiloComercioPorto.cor(0x000000, 0)));
		g2.fillRect(0, 0, Math.min(180, largura), altura);
		g2.setPaint(new GradientPaint(Math.max(0, largura - 180), 0,
				EstiloComercioPorto.cor(0x000000, 0), largura, 0, EstiloComercioPorto.cor(0x000000, 140)));
		g2.fillRect(Math.max(0, largura - 180), 0, Math.min(180, largura), altura);
	}

	private static void desenharEspadasCruzadas(Graphics2D g2, int centroX, int centroY, int tamanho) {
		g2.setColor(new Color(0xD9DEE2));
		g2.setStroke(new BasicStroke(Math.max(2f, tamanho * 0.13f), BasicStroke.CAP_ROUND,
				BasicStroke.JOIN_ROUND));
		int meia = tamanho / 2;
		g2.drawLine(centroX - meia, centroY + meia, centroX + meia, centroY - meia);
		g2.drawLine(centroX + meia, centroY + meia, centroX - meia, centroY - meia);
		g2.setColor(EstiloComercioPorto.OURO);
		g2.setStroke(new BasicStroke(Math.max(1.6f, tamanho * 0.10f)));
		g2.drawLine(centroX - meia - 3, centroY + meia - 6, centroX - meia + 5, centroY + meia + 1);
		g2.drawLine(centroX + meia + 3, centroY + meia - 6, centroX + meia - 5, centroY + meia + 1);
	}

	private static void desenharExplosao(Graphics2D g2, int centroX, int centroY, int raio) {
		g2.setColor(new Color(0xF4B04A));
		for (int i = 0; i < 8; i++) {
			double angulo = i * Math.PI / 4.0;
			int x = centroX + (int) Math.round(Math.cos(angulo) * raio * 0.65);
			int y = centroY + (int) Math.round(Math.sin(angulo) * raio * 0.65);
			g2.fillOval(x - 2, y - 2, 5, 5);
		}
		g2.fillOval(centroX - 3, centroY - 3, 7, 7);
	}

	private void pintarTextoQuebrado(Graphics2D g2, String texto, int x, int y, int larguraMax,
			int alturaLinha) {
		if (texto == null || texto.isBlank()) {
			return;
		}
		FontMetrics fm = g2.getFontMetrics();
		String[] palavras = texto.split("\\s+");
		StringBuilder linha = new StringBuilder();
		int linhaAtual = y;
		for (String palavra : palavras) {
			String tentativa = linha.length() == 0 ? palavra : linha + " " + palavra;
			if (fm.stringWidth(tentativa) > larguraMax && linha.length() > 0) {
				g2.drawString(linha.toString(), x, linhaAtual);
				linhaAtual += alturaLinha;
				linha.setLength(0);
				linha.append(palavra);
			} else {
				linha.setLength(0);
				linha.append(tentativa);
			}
		}
		if (linha.length() > 0) {
			g2.drawString(linha.toString(), x, linhaAtual);
		}
	}

	private static List<String> lerTextos(ListaApresentacao array) {
		if (array == null) {
			return List.of();
		}
		List<String> textos = new ArrayList<>();
		for (ValorApresentacao valor : array.values()) {
			String texto = valorTexto(valor);
			if (!texto.isBlank()) {
				textos.add(texto);
			}
		}
		return List.copyOf(textos);
	}

	private static List<Integer> lerInteiros(ListaApresentacao array) {
		if (array == null) {
			return List.of();
		}
		List<Integer> inteiros = new ArrayList<>();
		for (ValorApresentacao valor : array.values()) {
			try {
				inteiros.add(Integer.parseInt(valorTexto(valor).trim()));
			} catch (NumberFormatException ignored) {
				// índice inválido não é considerado
			}
		}
		return List.copyOf(inteiros);
	}

	private static String valorTexto(ValorApresentacao valor) {
		if (valor == null) {
			return "";
		}
		if (valor instanceof TextoApresentacao texto) {
			return texto.value() == null ? "" : texto.value();
		}
		Object objeto = valor.toJavaObject();
		return objeto == null ? "" : String.valueOf(objeto);
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave) {
		return inteiro(objeto, chave, 0);
	}

	private static int inteiro(ObjetoApresentacao objeto, String chave, int padrao) {
		if (objeto == null) {
			return padrao;
		}
		return objeto.getNumber(chave).map(BigDecimal::intValue).orElse(padrao);
	}

	private static String rotuloLocal(String chave) {
		if (chave == null) {
			return "?";
		}
		return switch (chave.trim().toUpperCase(Locale.ROOT)) {
		case "CASCO" -> "Casco";
		case "MASTROS" -> "Mastros";
		case "TRIPULACAO" -> "Tripulação";
		case "CANHOES" -> "Canhões";
		case "CARGA" -> "Carga";
		default -> chave;
		};
	}

	String decisaoIdAtual() {
		return decisaoId;
	}

	List<String> opcoes() {
		return opcoes;
	}

	String opcaoSelecionada() {
		return opcaoSelecionada;
	}

	String textoFeedback() {
		return feedbackLabel.getText();
	}

	boolean operacaoConfirmada() {
		return operacaoConfirmada;
	}

	boolean emResultadoDerrota() {
		return resultadoDerrota;
	}

	boolean emResultadoSucesso() {
		return resultadoSucesso;
	}

	boolean resultadoConfirmado() {
		return resultadoConfirmado;
	}

	String textoRelatorioDerrota() {
		if (!resultadoDerrota) {
			return "";
		}
		StringBuilder texto = new StringBuilder("Motivo: ").append(motivoDerrota);
		if (testeAtaque != null) {
			texto.append("\nTeste de ataque: ")
					.append(inteiro(testeAtaque, "sucessos")).append(" sucesso(s) em ")
					.append(inteiro(testeAtaque, "quantidadeDados")).append(" dado(s)");
		}
		for (DanoRelatorio dano : danosDerrota) {
			texto.append("\n").append(dano.rotulo()).append(": ").append(dano.dano()).append("/")
					.append(dano.valorInicial());
			if (dano.destruido()) {
				texto.append(" DESTRUÍDO");
			} else if (dano.critico()) {
				texto.append(" CRÍTICO");
			}
		}
		for (String linha : perdasDerrota) {
			texto.append("\n").append(linha);
		}
		texto.append("\nFicha: ").append(estadoFichaDerrota);
		for (String linha : posBatalha) {
			texto.append("\nPós-batalha: ").append(linha);
		}
		return texto.toString();
	}

	String textoRelatorioSucesso() {
		if (!resultadoSucesso) {
			return "";
		}
		StringBuilder texto = new StringBuilder("Ataque mercante bem-sucedido")
				.append("\nSaque recebido: ").append(ouroRecebidoSucesso).append(" ouros");
		if (testeAtaque != null) {
			texto.append("\nTeste de ataque: ")
					.append(inteiro(testeAtaque, "sucessos")).append(" sucesso(s) em ")
					.append(inteiro(testeAtaque, "quantidadeDados")).append(" dado(s)");
		}
		if (ouroSaqueSucesso != ouroRecebidoSucesso) {
			texto.append(" (saque disponível: ").append(ouroSaqueSucesso).append(")");
		}
		if (bonusMissaoSucesso > 0) {
			texto.append("\nBônus de missão: +").append(bonusMissaoSucesso).append(" ouros");
		}
		if (bonusZonaSucesso > 0) {
			texto.append("\nBônus da zona: +").append(bonusZonaSucesso).append(" ouros");
		}
		texto.append("\nCargas levadas: ");
		texto.append(cargasMantidasSucesso.isEmpty() ? "nenhuma"
				: String.join(", ", cargasMantidasSucesso));
		texto.append("\nCargas perdidas: ");
		texto.append(cargasPerdidasSucesso.isEmpty() ? "nenhuma"
				: String.join(", ", cargasPerdidasSucesso));
		for (DanoRelatorio dano : danosDerrota) {
			texto.append("\n").append(dano.rotulo()).append(": ").append(dano.dano()).append("/")
					.append(dano.valorInicial()).append(dano.destruido() ? " DESTRUÍDO"
							: (dano.critico() ? " CRÍTICO" : ""));
		}
		if (gloriaGanhaSucesso) {
			texto.append("\nGlória: ganhou +1");
			if (!cartaGloriaSucesso.isBlank()) {
				texto.append("; carta de glória: ").append(cartaGloriaSucesso);
			} else {
				texto.append("; carta de glória não disponível");
			}
		} else {
			texto.append("\nGlória: não ganhou nesta ação");
		}
		return texto.toString();
	}

	List<String> posBatalhaRegistro() {
		return posBatalha;
	}

	JButton botaoPrincipal() {
		return botaoPrincipal;
	}

	JButton botaoDesistir() {
		return botaoDesistir;
	}

	private final class PainelResultadoDerrota extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelResultadoDerrota() {
			setOpaque(false);
			setPreferredSize(new Dimension(760, 380));
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (!resultadoDerrota && !resultadoSucesso) {
				return;
			}
			int largura = getWidth();
			int altura = getHeight();
			if (largura <= 0 || altura <= 0) {
				return;
			}
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int margem = 10;
				g2.translate(margem, margem);
				int cardL = largura - margem * 2;
				int cardA = altura - margem * 2;
				EstiloComercioPorto.pintarCartaoEscuro(g2, cardL, cardA, true);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 21f));
				g2.setColor(resultadoSucesso ? EstiloComercioPorto.VERDE_OK
						: EstiloComercioPorto.VERMELHO_ERRO);
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2,
								resultadoSucesso ? "RESULTADO DO ATAQUE — SUCESSO"
										: "RESULTADO DO ATAQUE — DERROTA",
								g2.getFont(), cardL - 60),
						cardL / 2, 44);
				Font fonteMotivo = EstiloComercioPorto.fonte(Font.BOLD, 15f);
				g2.setFont(fonteMotivo);
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, motivoDerrota, fonteMotivo, cardL - 60),
						cardL / 2, 74);
				g2.setColor(EstiloComercioPorto.OURO_ESCURO);
				g2.setStroke(new BasicStroke(1.2f));
				g2.drawLine(28, 90, cardL - 28, 90);

				int y = 116;
				int x = 32;
				y = desenharTituloSecao(g2, "DANOS SOFRIDOS", x, y);
				if (danosDerrota.isEmpty()) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
					g2.setColor(EstiloComercioPorto.CREME);
					g2.drawString("Sem danos registrados.", x + 12, y);
					y += 20;
				} else {
					for (DanoRelatorio dano : danosDerrota) {
						y = desenharLinhaDano(g2, dano, x + 12, y, cardL - 76);
					}
				}
				y += 8;
				if (resultadoSucesso) {
					y = desenharTituloSecao(g2, "SAQUE E CARGAS", x, y);
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
					g2.setColor(EstiloComercioPorto.CREME);
					y = desenharTextoQuebrado(g2, "Saque recebido: " + ouroRecebidoSucesso + " ouros",
							x + 12, y, cardL - 58, 17) + 3;
					if (bonusMissaoSucesso > 0) {
						y = desenharTextoQuebrado(g2, "Bônus de missão: +" + bonusMissaoSucesso + " ouros",
								x + 12, y, cardL - 58, 17) + 3;
					}
					if (bonusZonaSucesso > 0) {
						y = desenharTextoQuebrado(g2, "Bônus da zona: +" + bonusZonaSucesso + " ouros",
								x + 12, y, cardL - 58, 17) + 3;
					}
					y = desenharTextoQuebrado(g2, "Cargas levadas: "
							+ (cargasMantidasSucesso.isEmpty() ? "nenhuma" : String.join(", ", cargasMantidasSucesso)),
							x + 12, y, cardL - 58, 17) + 3;
					y = desenharTextoQuebrado(g2, "Cargas perdidas: "
							+ (cargasPerdidasSucesso.isEmpty() ? "nenhuma" : String.join(", ", cargasPerdidasSucesso)),
							x + 12, y, cardL - 58, 17) + 3;
					y += 8;
					y = desenharTituloSecao(g2, "GLÓRIA", x, y);
					String gloria = gloriaGanhaSucesso
							? ("Ganhou +1" + (cartaGloriaSucesso.isBlank() ? "" : " — carta: " + cartaGloriaSucesso))
							: "Não ganhou glória nesta ação";
					y = desenharTextoQuebrado(g2, gloria, x + 12, y, cardL - 58, 17);
				} else {
					y = desenharTituloSecao(g2, "PERDAS", x, y);
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
					g2.setColor(EstiloComercioPorto.CREME);
					for (String linha : perdasDerrota) {
						y = desenharTextoQuebrado(g2, linha, x + 12, y, cardL - 58, 17) + 3;
					}
					y += 8;
					y = desenharTituloSecao(g2, "ESTADO DA FICHA", x, y);
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
					g2.setColor(EstiloComercioPorto.OURO_CLARO);
					y = desenharTextoQuebrado(g2, estadoFichaDerrota, x + 12, y, cardL - 58, 17);
				}
				if (!posBatalha.isEmpty()) {
					y += 8;
					y = desenharTituloSecao(g2, "PÓS-BATALHA", x, y);
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
					g2.setColor(EstiloComercioPorto.CREME);
					for (String linha : posBatalha) {
						y = desenharTextoQuebrado(g2, linha, x + 12, y, cardL - 58, 17) + 3;
					}
				}
			} finally {
				g2.dispose();
			}
		}

		private int desenharTituloSecao(Graphics2D g2, String titulo, int x, int y) {
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
			g2.setColor(EstiloComercioPorto.OURO);
			g2.drawString(titulo, x, y);
			return y + 21;
		}

		private int desenharLinhaDano(Graphics2D g2, DanoRelatorio dano, int x, int y, int larguraMax) {
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
			String texto = dano.rotulo() + ": " + dano.dano() + " / " + dano.valorInicial();
			if (dano.impactoAtaque() > 0) {
				texto += "  (impacto +" + dano.impactoAtaque() + ")";
			}
			String status = dano.destruido() ? "DESTRUÍDO" : (dano.critico() ? "CRÍTICO" : "");
			Color cor = dano.destruido() ? EstiloComercioPorto.VERMELHO_ERRO
					: (dano.critico() ? new Color(0xF4B04A) : EstiloComercioPorto.CREME);
			FontMetrics fm = g2.getFontMetrics();
			int larguraStatus = status.isBlank() ? 0 : fm.stringWidth(status) + 14;
			g2.setColor(cor);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, texto, g2.getFont(),
					Math.max(80, larguraMax - larguraStatus)), x, y);
			if (!status.isBlank()) {
				g2.drawString(status, x + larguraMax - fm.stringWidth(status), y);
			}
			return y + 21;
		}

		private int desenharTextoQuebrado(Graphics2D g2, String texto, int x, int y, int larguraMax,
				int alturaLinha) {
			if (texto == null || texto.isBlank()) {
				return y;
			}
			FontMetrics fm = g2.getFontMetrics();
			String[] palavras = texto.split("\\s+");
			StringBuilder linha = new StringBuilder();
			int linhaAtual = y;
			for (String palavra : palavras) {
				String tentativa = linha.length() == 0 ? palavra : linha + " " + palavra;
				if (fm.stringWidth(tentativa) > larguraMax && linha.length() > 0) {
					g2.drawString(linha.toString(), x, linhaAtual);
					linhaAtual += alturaLinha;
					linha.setLength(0);
					linha.append(palavra);
				} else {
					linha.setLength(0);
					linha.append(tentativa);
				}
			}
			if (linha.length() > 0) {
				g2.drawString(linha.toString(), x, linhaAtual);
				linhaAtual += alturaLinha;
			}
			return linhaAtual;
		}
	}

	private final class ItemOpcao extends JPanel {

		private static final long serialVersionUID = 1L;
		private final transient String opcao;
		private final EstiloComercioPorto.BotaoPorto selecionar = new EstiloComercioPorto.BotaoPorto(
				"SELECIONAR", false);

		ItemOpcao(String opcao) {
			this.opcao = opcao;
			setOpaque(false);
			setLayout(new BorderLayout());
			setPreferredSize(new Dimension(310, 56));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
			selecionar.setName("selecionarOpcao:" + opcao);
			selecionar.setPreferredSize(new Dimension(98, 28));
			selecionar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11f));
			selecionar.setMargin(new Insets(0, 0, 0, 0));
			selecionar.addActionListener(evento -> selecionarOpcao(opcao));
			JPanel leste = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
			leste.setOpaque(false);
			leste.add(selecionar);
			add(leste, BorderLayout.EAST);
		}

		void atualizarSelecao() {
			boolean selecionado = opcao.equals(opcaoEfetiva());
			selecionar.setText(selecionado ? "SELECIONADO" : "SELECIONAR");
			selecionar.setEnabled(podeResolver());
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			boolean selecionado = opcao.equals(opcaoEfetiva());
			RoundRectangle2D forma = new RoundRectangle2D.Double(2, 2, largura - 4, altura - 4, 8, 8);
			g2.setColor(selecionado ? EstiloComercioPorto.cor(0x2A3D45, 240)
					: EstiloComercioPorto.cor(0x111E24, 230));
			g2.fill(forma);
			g2.setColor(selecionado ? EstiloComercioPorto.OURO_CLARO : new Color(0x6C5A3C));
			g2.setStroke(new BasicStroke(selecionado ? 2f : 1.2f));
			g2.draw(forma);
			desenharIconeOpcao(g2, iconeOpcao(opcao), 20, altura / 2, 22);
			int textoX = 44;
			int larguraTexto = Math.max(80, largura - 44 - 112);
			Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 12.5f);
			g2.setFont(fonteTitulo);
			g2.setColor(selecionado ? EstiloComercioPorto.OURO_CLARO : EstiloComercioPorto.CREME);
			String titulo = tituloOpcao(opcao);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, titulo, fonteTitulo, larguraTexto),
					textoX, 23);
			Font fonteSub = EstiloComercioPorto.fonteSans(Font.PLAIN, 9.5f);
			g2.setFont(fonteSub);
			g2.setColor(new Color(0xC8D3D8));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, subtituloOpcao(opcao), fonteSub,
					larguraTexto), textoX, 40);
			g2.dispose();
		}
	}

	private static void desenharIconeOpcao(Graphics2D g2, int tipo, int centroX, int centroY, int tamanho) {
		g2 = (Graphics2D) g2.create();
		g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
				java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
		switch (tipo) {
		case 0 -> {
			g2.setColor(new Color(0xE0E6EA));
			g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawLine(centroX - 8, centroY + 8, centroX + 8, centroY - 8);
			g2.drawLine(centroX + 8, centroY + 8, centroX - 8, centroY - 8);
			g2.setColor(EstiloComercioPorto.OURO);
			g2.drawLine(centroX - 10, centroY + 4, centroX - 4, centroY + 10);
			g2.drawLine(centroX + 10, centroY + 4, centroX + 4, centroY + 10);
		}
		case 1 -> {
			g2.setColor(new Color(0xC9D4DA));
			g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawLine(centroX, centroY - 10, centroX, centroY + 10);
			g2.drawLine(centroX - 7, centroY - 5, centroX + 7, centroY - 5);
			Path2D vela = new Path2D.Double();
			vela.moveTo(centroX + 1, centroY - 10);
			vela.lineTo(centroX + 10, centroY);
			vela.lineTo(centroX + 1, centroY);
			vela.closePath();
			g2.fill(vela);
		}
		case 2 -> {
			g2.setColor(EstiloComercioPorto.OURO);
			g2.setStroke(new BasicStroke(2f));
			g2.drawRect(centroX - 4, centroY - 9, 8, 18);
			g2.setColor(new Color(0xD9534F));
			g2.fillRect(centroX - 2, centroY - 7, 4, 14);
		}
		case 3 -> EstiloComercioPorto.desenharCaixa(g2, centroX - 9, centroY - 8, 18, 16);
		case 4 -> {
			g2.setColor(new Color(0xE07C73));
			g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawLine(centroX - 7, centroY - 7, centroX + 7, centroY + 7);
			g2.drawLine(centroX + 7, centroY - 7, centroX - 7, centroY + 7);
		}
		case 5 -> {
			g2.setColor(new Color(0x9FD5E8));
			g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawLine(centroX - 8, centroY - 4, centroX + 8, centroY - 4);
			g2.drawLine(centroX + 8, centroY - 4, centroX + 3, centroY - 9);
			g2.drawLine(centroX + 8, centroY + 4, centroX - 8, centroY + 4);
			g2.drawLine(centroX - 8, centroY + 4, centroX - 3, centroY + 9);
		}
		case 6 -> {
			g2.setColor(new Color(0xE0E6EA));
			g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.drawLine(centroX - 6, centroY + 8, centroX + 7, centroY - 8);
			g2.setColor(EstiloComercioPorto.OURO);
			g2.drawLine(centroX - 9, centroY + 5, centroX - 3, centroY + 11);
		}
		default -> EstiloComercioPorto.desenharBandeira(g2, "ESPANHA", centroX - 13, centroY - 9);
		}
		g2.dispose();
	}

	private final class PainelOpcoes extends JPanel {

		private static final long serialVersionUID = 1L;
		private final JLabel dica = new JLabel(
				"Selecione uma opção e confirme • DESISTIR volta ao tabuleiro", SwingConstants.CENTER);

		PainelOpcoes() {
			setOpaque(false);
			setLayout(new BorderLayout());
			dica.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 9.5f));
			dica.setForeground(new Color(0xC8D3D8));
		}

		void definirConteudo(JScrollPane rolagem) {
			JPanel corpo = new JPanel(new BorderLayout());
			corpo.setOpaque(false);
			corpo.setBorder(BorderFactory.createEmptyBorder(128, 8, 6, 8));
			corpo.add(rolagem, BorderLayout.CENTER);
			corpo.add(dica, BorderLayout.SOUTH);
			add(corpo, BorderLayout.CENTER);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, false);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			EstiloComercioPorto.textoCentralizado(g2, "SEU PLANO DE ATAQUE", largura / 2, 24);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1f));
			g2.drawLine(18, 32, largura - 18, 32);
			boolean mitigacao = mitigacaoMercante != null
					|| decisaoId.startsWith(Partida.DECISAO_MERCANTE_MITIGACAO_GLORIA)
					|| decisaoId.startsWith(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
			g2.setColor(new Color(0xE2D3B2));
			String nomeSecao = decisaoId.startsWith(Partida.DECISAO_MERCANTE_ESPECIALISTA_IMPACTO)
					? "Mestre atirador" : nomeMitigacao;
			String secao = mitigacao ? "MITIGAÇÃO — " + nomeSecao.toUpperCase(Locale.ROOT)
					: "DADOS DE COMBATE";
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, secao,
							EstiloComercioPorto.fonteSans(Font.BOLD, 10f), largura - 28),
					largura / 2, 49);
			int dados = mitigacao ? Math.min(MAX_DADOS_DESENHADOS, Math.max(0, dadosMitigacao))
					: Math.max(1, Math.min(MAX_DADOS_DESENHADOS, dadosCombate));
			String dadosTexto;
			if (mitigacao) {
				dadosTexto = mitigacaoMercante == null ? textoMitigacao()
						: nomeMitigacao + ": " + dadosMitigacao + " dado(s) rolado(s) • "
								+ sucessosMitigacao + " sucesso(s)";
			} else {
				dadosTexto = dadosCombate + " dado(s) de Navegação"
						+ (testeAtaque != null ? " • " + inteiro(testeAtaque, "sucessos") + " sucesso(s)" : "");
			}
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
			g2.setColor(EstiloComercioPorto.CREME);
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, dadosTexto,
							EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f), largura - 28), largura / 2, 67);
			List<DadoFace> faces = mitigacao ? facesMitigacao : facesDosDados();
			int x = largura / 2 - (dados * 22) / 2;
			for (int i = 0; i < dados; i++) {
				DadoFace face = faces != null && i < faces.size() ? faces.get(i) : null;
				desenharDado(g2, x + i * 22, 76, 17, face);
			}
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
			g2.setColor(new Color(0xE2D3B2));
			EstiloComercioPorto.textoCentralizado(g2, "OPÇÕES DE ATAQUE", largura / 2, 116);
			g2.dispose();
		}
	}

	private List<DadoFace> facesDosDados() {
		if (testeAtaque == null) {
			return null;
		}
		List<DadoFace> faces = new ArrayList<>();
		for (ValorApresentacao valor : testeAtaque.getArray("dados").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao objeto) {
				faces.add(new DadoFace(objeto.getBoolean("sucesso").orElse(false),
						inteiro(objeto, "valorNumerico")));
			}
		}
		return faces;
	}

	private static void desenharDado(Graphics2D g2, int x, int y, int tamanho, DadoFace face) {
		RoundRectangle2D dado = new RoundRectangle2D.Double(x, y, tamanho, tamanho, 4, 4);
		g2.setColor(face != null && face.sucesso() ? new Color(0xC9A253) : new Color(0xE8E2D2));
		g2.fill(dado);
		g2.setColor(new Color(0x3A2A16));
		g2.setStroke(new BasicStroke(1f));
		g2.draw(dado);
		g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12f));
		String texto = face == null ? "?" : face.sucesso() ? "☠" : String.valueOf(face.valor());
		g2.setColor(face != null && face.sucesso() ? new Color(0x3A2412) : new Color(0x2A1A0F));
		EstiloComercioPorto.textoCentralizado(g2, texto, x + tamanho / 2, y + tamanho - 4);
	}

	private final class PainelCena extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelCena() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			BufferedImage nau = ArtesMermar.navio(corJogador, navioTipo);
			int navioLargura = (int) (largura * 0.48);
			int navioAltura = (int) (altura * 0.52);
			desenharImagem(g2, nau, (int) (largura * 0.02), (int) (altura * 0.22), navioLargura,
					navioAltura);
			BufferedImage mercante = ArtesMermar.spriteNpc("Naval", nacionalidadeMercador, "Fragata");
			if (mercante == null) {
				mercante = ArtesMermar.navio(2, "Caravela");
			}
			desenharImagem(g2, mercante, (int) (largura * 0.50), (int) (altura * 0.18),
					(int) (largura * 0.46), (int) (altura * 0.54));
			int alturaPills = 26;
			int yPills = Math.min(altura - alturaPills * 3 - 10, (int) (altura * 0.75));
			int xPills = (int) (largura * 0.56);
			desenharStatusInimigo(g2, xPills, yPills, "CASCO: —");
			desenharStatusInimigo(g2, xPills, yPills + alturaPills + 4, "MASTROS: —");
			desenharStatusInimigo(g2, xPills, yPills + (alturaPills + 4) * 2, "TRIPULAÇÃO: —");
			g2.dispose();
		}

		private void desenharStatusInimigo(Graphics2D g2, int x, int y, String texto) {
			int largura = 132;
			RoundRectangle2D pill = new RoundRectangle2D.Double(x, y, largura, 22, 11, 11);
			g2.setColor(EstiloComercioPorto.cor(0x101A20, 220));
			g2.fill(pill);
			g2.setColor(EstiloComercioPorto.OURO);
			g2.setStroke(new BasicStroke(1.2f));
			g2.draw(pill);
			g2.setColor(EstiloComercioPorto.cor(0x000000, 210));
			g2.drawString(texto, x + 6, y + 16);
			g2.setColor(EstiloComercioPorto.CREME);
			g2.drawString(texto, x + 5, y + 15);
		}

		private void desenharImagem(Graphics2D g2, BufferedImage imagem, int x, int y, int largura,
				int altura) {
			if (imagem == null) {
				desenharNavioFallback(g2, x + largura / 2, y + altura / 2, Math.min(largura, altura) / 2);
				return;
			}
			double escala = Math.min(largura / (double) imagem.getWidth(),
					altura / (double) imagem.getHeight());
			int w = (int) Math.round(imagem.getWidth() * escala);
			int h = (int) Math.round(imagem.getHeight() * escala);
			g2.drawImage(imagem, x + (largura - w) / 2, y + (altura - h) / 2, w, h, null);
		}

		private void desenharNavioFallback(Graphics2D g2, int cx, int cy, int tamanho) {
			int s = Math.max(30, tamanho);
			g2.setColor(EstiloComercioPorto.cor(0x5B2A22, 220));
			Path2D casco = new Path2D.Double();
			casco.moveTo(cx - s, cy + s * 0.2);
			casco.lineTo(cx + s, cy + s * 0.2);
			casco.lineTo(cx + s * 0.6, cy + s * 0.6);
			casco.lineTo(cx - s * 0.6, cy + s * 0.6);
			casco.closePath();
			g2.fill(casco);
			g2.setColor(new Color(0xD8C9A8));
			g2.setStroke(new BasicStroke(3f));
			g2.drawLine(cx, cy - (int) (s * 0.9), cx, cy + (int) (s * 0.2));
			g2.setColor(new Color(0x9B3A30));
			Path2D vela = new Path2D.Double();
			vela.moveTo(cx + 3, cy - s * 0.85);
			vela.lineTo(cx + s * 0.7, cy);
			vela.lineTo(cx + 3, cy);
			vela.closePath();
			g2.fill(vela);
		}
	}

	private final class PainelRecompensa extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelRecompensa() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoEscuro(g2, largura, altura, false);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			EstiloComercioPorto.textoCentralizado(g2, "CARGA ESTIMADA & RECOMPENSA", largura / 2, 24);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1f));
			g2.drawLine(18, 32, largura - 18, 32);

			int totalCartas = cartas.isEmpty() ? 3 : cartas.size();
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
			g2.setColor(EstiloComercioPorto.CREME);
			String subtitulo = cartas.isEmpty()
					? "Carga Suspeita a Bordo (" + totalCartas + " cartas ocultas):"
					: "Cargas Reveladas (" + totalCartas + "):";
			EstiloComercioPorto.textoCentralizado(g2, subtitulo, largura / 2, 54);

			int exibir = Math.min(4, totalCartas);
			int larguraCard = 68;
			int espaco = 10;
			int totalLargura = exibir * larguraCard + Math.max(0, exibir - 1) * espaco;
			int xInicio = Math.max(14, (largura - totalLargura) / 2);
			for (int i = 0; i < exibir; i++) {
				int x = xInicio + i * (larguraCard + espaco);
				if (cartas.isEmpty() || i >= cartas.size()) {
					pintarCartaOculta(g2, x, 68, larguraCard, 86);
				} else {
					pintarCartaRevelada(g2, x, 68, larguraCard, 86, cartas.get(i));
				}
			}
			if (totalCartas > 4) {
				g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
				g2.setColor(EstiloComercioPorto.CREME);
				g2.drawString("+" + (totalCartas - 4), xInicio + totalLargura + 4, 110);
			}

			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			EstiloComercioPorto.textoCentralizado(g2,
					"Ouro Esperado: " + textoOuroEsperado(), largura / 2, 182);

			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1f));
			g2.drawLine(18, 198, largura - 18, 198);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
			g2.setColor(EstiloComercioPorto.CREME);
			g2.drawString("Riscos / Consequências:", 20, 222);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
			g2.setColor(new Color(0xE8DDC4));
			pintarTextoQuebrado(g2, textoRisco(), 20, 242, largura - 40, 16);
			pintarIconesIgnorados(g2, largura);

			if (!decisaoDescricao.isBlank()) {
				g2.setFont(EstiloComercioPorto.fonteSans(Font.ITALIC, 10f));
				g2.setColor(new Color(0xB9C9D6));
				pintarTextoQuebrado(g2, decisaoDescricao, 20, Math.max(290, altura - 66),
						largura - 40, 14);
			}
			g2.dispose();
		}

		private void pintarIconesIgnorados(Graphics2D g2, int largura) {
			String texto = textoIconesIgnorados();
			if (texto.isBlank()) {
				return;
			}
			Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 11f);
			g2.setFont(fonte);
			g2.setColor(new Color(0xE0A09A));
			String exibido = EstiloComercioPorto.textoQueCabe(g2, texto, fonte, largura - 40);
			int y = 278;
			g2.drawString(exibido, 20, y);
			int fim = 20 + g2.getFontMetrics().stringWidth(exibido);
			g2.setStroke(new BasicStroke(1.2f));
			g2.drawLine(20, y - 4, fim, y - 4);
		}

		private void pintarCartaOculta(Graphics2D g2, int x, int y, int largura, int altura) {
			RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, largura, altura, 8, 8);
			g2.setPaint(new GradientPaint(x, y, new Color(0x263A44), x, y + altura,
					new Color(0x142329)));
			g2.fill(forma);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(forma);
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 26f));
			EstiloComercioPorto.textoCentralizado(g2, "?", x + largura / 2, y + altura / 2 + 9);
		}

		private void pintarCartaRevelada(Graphics2D g2, int x, int y, int largura, int altura,
				CartaAtaque carta) {
			RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, largura, altura, 8, 8);
			g2.setPaint(new GradientPaint(x, y, new Color(0x2A3D45), x, y + altura,
					new Color(0x131F24)));
			g2.fill(forma);
			g2.setColor(EstiloComercioPorto.OURO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(forma);
			EstiloComercioPorto.desenharToken(g2, carta.mercadoria(), x + 16, y + 6, 36);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9f));
			g2.setColor(EstiloComercioPorto.CREME);
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, carta.nome(),
							EstiloComercioPorto.fonteSans(Font.BOLD, 9f), largura - 8),
					x + largura / 2, y + 54);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 8.5f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			String linha = "Ouro " + carta.saque();
			if (carta.fuga() > 0) {
				linha += " • Fuga " + carta.fuga();
			}
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, linha,
							EstiloComercioPorto.fonteSans(Font.PLAIN, 8.5f), largura - 6),
					x + largura / 2, y + 68);
			if (!carta.impactos().isBlank()) {
				g2.setColor(new Color(0xE0A09A));
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, carta.impactos(),
								EstiloComercioPorto.fonteSans(Font.PLAIN, 8f), largura - 6),
						x + largura / 2, y + 80);
			}
		}
	}

	private final class PainelRodape extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelRodape() {
			setOpaque(false);
			setLayout(new BorderLayout(10, 0));
			setPreferredSize(new Dimension(0, 76));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			g2.setPaint(new GradientPaint(0, 0, EstiloComercioPorto.cor(0x111B21, 220), 0, getHeight(),
					EstiloComercioPorto.cor(0x070D10, 235)));
			g2.fillRect(0, 0, getWidth(), getHeight());
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1.4f));
			g2.drawLine(0, 0, getWidth(), 0);
			g2.dispose();
		}
	}

	String textoBotaoPrincipal() {
		return botaoPrincipal.getText();
	}
}
