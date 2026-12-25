package com.dsg.nexusmod.mermar;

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
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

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
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.Turno;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Tela de resolução de rumor: revela a carta do rumor, mostra o teste de
 * perícia, o veredito e o desfecho aplicado no jogo. O botão confirmar fecha a
 * tela e devolve o jogador ao mapa.
 */
final class TelaResolucaoRumor extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaResolucaoRumor.class);
	private static final String RECURSO_MAPA = "mermar/arte/arte_tabuleiro.jpeg";
	private static volatile BufferedImage fundoMapa;
	private static volatile boolean fundoMapaCarregado;

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	private final transient Catalogo catalogo;
	private final transient Enviador enviador;
	private final transient FonteAtualizacoesPartida fonte;
	private final transient Runnable aoVoltar;
	private transient Notificador notificador = new Notificador();
	private final JLabel feedbackLabel = new JLabel("Rolando os dados...", SwingConstants.CENTER);
	private final EstiloComercioPorto.BotaoPorto botaoConfirmar = new EstiloComercioPorto.BotaoPorto(
			"CONFIRMAR E RETORNAR AO MAPA", true);
	private final PainelResolucao painelResolucao = new PainelResolucao();

	private transient ModeloPartida payload = ModeloPartida.vazia();
	private transient ObjetoApresentacao publica = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao privada = ObjetoApresentacao.empty();
	private ObjetoApresentacao rumor = ObjetoApresentacao.empty();
	private String meuId = "";
	private String capitaoNome = "";
	private String navioTipo = "";
	private String navioNome = "";
	private String ouro = "0";
	private String acoesRestantes = "0/" + Turno.ACOES_PRINCIPAIS;
	private String localId = "";
	private String localRotulo = "";
	private String rumorId = "";
	private String rumorNome = "";
	private String rumorTexto = "";
	private String rumorAcao = "";
	private String rumorPericia = "";
	private boolean rumorPlaceholder;
	private boolean rumorMantemVisivel;
	private String requisito = "";
	private String recompensa = "";
	private String nota = "Descartar após resolver";
	private String periciaTeste = "";
	private List<TelaRelatorioMissao.DadoUi> dados = List.of();
	private int sucessosDados;
	private int totalDados;
	private List<String> modificadores = List.of();
	private Boolean verdadeiro;
	private boolean cartaMantida;
	private boolean cartaDescartada;
	private boolean gloriaGanha;
	private boolean cartaGloriaConcedida;
	private boolean descarteGloriaPendente;
	private int ouroRecebido;
	private String efeitoDetalhe = "";
	private boolean escolhaPendente;
	private List<String> efeitos = List.of("Aguardando o resultado do teste...");
	private String mensagemErro = "";
	private boolean resultadoProcessado;
	private boolean operacaoConfirmada;
	private boolean voltando;
	private boolean iniciado;
	private transient Assinatura assinatura;

	TelaResolucaoRumor(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoVoltar) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoVoltar = aoVoltar == null ? () -> {
		} : aoVoltar;
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(72, 24, 14, 24));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 640));

		feedbackLabel.setForeground(EstiloComercioPorto.CREME);
		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		add(painelResolucao, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new BorderLayout(0, 4));
		rodape.setOpaque(false);
		rodape.add(feedbackLabel, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
		botoes.setOpaque(false);
		botaoConfirmar.setName("confirmarResolucaoRumor");
		botaoConfirmar.setToolTipText("Fecha a resolução do rumor e retorna ao mapa");
		botaoConfirmar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
		botaoConfirmar.addActionListener(evento -> confirmar());
		botoes.add(botaoConfirmar);
		rodape.add(botoes, BorderLayout.CENTER);
		add(rodape, BorderLayout.SOUTH);

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
				"mermar-voltar-mapa");
		getActionMap().put("mermar-voltar-mapa", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent evento) {
				confirmar();
			}
		});
	}

	void iniciar(ModeloPartida estadoInicial) {
		iniciar(estadoInicial, extrairRumor(estadoInicial));
	}

	void iniciar(ModeloPartida estadoInicial, ObjetoApresentacao rumorInicial) {
		if (iniciado) {
			return;
		}
		iniciado = true;
		if (rumorInicial != null && !rumorInicial.isEmpty()) {
			aplicarRumor(rumorInicial);
		}
		registrarOuvinte();
		atualizarEstado(estadoInicial);
	}

	void desativar() {
		if (assinatura != null) {
			assinatura.cancelar();
		}
		assinatura = null;
	}

	private static ObjetoApresentacao extrairRumor(ModeloPartida estado) {
		if (estado == null) {
			return ObjetoApresentacao.empty();
		}
		return estado.getObject("visaoPrivada")
				.flatMap(privada -> privada.getObject("recursos"))
				.flatMap(recursos -> recursos.getObject("rumor"))
				.orElse(ObjetoApresentacao.empty());
	}

	private void registrarOuvinte() {
		if (fonte == null || assinatura != null) {
			return;
		}
		assinatura = fonte.assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				atualizarEstado(modelo);
			}

			@Override
			public void aoReceberResultado(ModeloResultado resultado) {
				TelaResolucaoRumor.this.aoReceberResultado(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				String codigo = erro == null ? "ERRO" : erro.codigo();
				String mensagem = erro == null || erro.mensagem().isBlank() ? "Falha no comando" : erro.mensagem();
				mostrarErro(codigo + ": " + mensagem);
			}
		});
	}

	private void aplicarRumor(ObjetoApresentacao rumorJson) {
		if (rumorJson == null || rumorJson.isEmpty()) {
			return;
		}
		rumor = rumorJson;
		rumorId = rumor.getString("id").orElse(rumorId);
		rumorNome = rumor.getString("nome").orElse("");
		rumorTexto = TelaRelatorioMissao.limparPlaceholder(rumor.getString("texto").orElse(""));
		rumorPlaceholder = rumor.getBoolean("placeholder").orElse(false);
		rumorAcao = rumor.getString("acao").orElse("").trim().toUpperCase(Locale.ROOT);
		rumorPericia = rumor.getString("pericia").orElse("");
		rumorMantemVisivel = rumor.getBoolean("manterVisivel").orElse(false);
		String local = rumor.getString("local").orElse("");
		if (!local.isBlank()) {
			localId = local;
		}
		Carta carta = localizarCarta(rumorId);
		DetalhesCarta detalhes = carta == null ? null : carta.detalhes();
		if (rumorNome.isBlank()) {
			String nome = detalhes == null ? "" : detalhes.nome();
			rumorNome = nome.isBlank() ? rumorId : nome;
		}
		if (rumorPericia.isBlank() && detalhes != null && detalhes.pericia() != null) {
			rumorPericia = detalhes.pericia().name();
		}
		if (periciaTeste.isBlank() && !rumorPericia.isBlank()) {
			periciaTeste = TelaRelatorioMissao.rotuloPericia(rumorPericia);
		}
		recalcularCamposRumor();
	}

	private void recalcularCamposRumor() {
		requisito = montarRequisito();
		recompensa = montarRecompensa();
		nota = rumorMantemVisivel ? "NÃO descartar se bem-sucedido" : "Descartar após resolver";
	}

	private String montarRequisito() {
		List<String> partes = new ArrayList<>();
		String local = localRotulo.isBlank() ? localId : localRotulo;
		if ("RASTREAR".equals(rumorAcao)) {
			partes.add("Rastrear no mar de " + (local.isBlank() ? "?" : local));
		} else if ("PORTO".equals(rumorAcao)) {
			partes.add("Aportar em " + (local.isBlank() ? "?" : local));
		}
		String pericia = TelaRelatorioMissao.rotuloPericia(rumorPericia);
		if (!pericia.isBlank()) {
			partes.add("Teste de " + pericia);
		}
		return partes.isEmpty() ? "Sem requisito de teste" : String.join(" & ", partes);
	}

	private String montarRecompensa() {
		List<String> partes = new ArrayList<>();
		int ouroRecompensa = rumor.getNumber("recompensaOuro").map(BigDecimal::intValue).orElse(0);
		if (ouroRecompensa > 0) {
			partes.add(ouroRecompensa == 1 ? "1 Ouro" : ouroRecompensa + " Ouros");
		}
		Carta carta = localizarCarta(rumorId);
		DetalhesCarta detalhes = carta == null ? null : carta.detalhes();
		int cargas = inteiroMeta(detalhes, "recompensa-carga");
		if (cargas > 0) {
			partes.add(cargas == 1 ? "1 Carta de Carga" : cargas + " Cartas de Carga");
		}
		ObjetoApresentacao opcoes = rumor.getObject("opcoes").orElse(ObjetoApresentacao.empty());
		String opcao1 = opcoes.getString("opcao1").orElse("");
		String opcao2 = opcoes.getString("opcao2").orElse("");
		if (opcao1.isBlank()) {
			opcao1 = metadado(detalhes, "opcao-1");
		}
		if (opcao2.isBlank()) {
			opcao2 = metadado(detalhes, "opcao-2");
		}
		if (!opcao1.isBlank() || !opcao2.isBlank()) {
			partes.add("Escolha: " + opcao1 + " ou " + opcao2);
		}
		String efeito = rumor.getString("efeitoCodigo").orElse("");
		if (efeito.isBlank() && detalhes != null) {
			efeito = detalhes.efeito().codigo();
		}
		if (!efeito.isBlank()) {
			partes.add("Efeito: " + efeito);
		} else if (rumorPlaceholder) {
			partes.add("Efeito provisório (ver texto da carta)");
		}
		partes.add("+1 Ponto de Glória");
		partes.add("Carta de Glória");
		return String.join(" & ", partes);
	}

	private static String metadado(DetalhesCarta detalhes, String chave) {
		String valor = detalhes == null ? null : detalhes.metadado(chave);
		return valor == null ? "" : valor.trim();
	}

	private static int inteiroMeta(DetalhesCarta detalhes, String chave) {
		String valor = metadado(detalhes, chave);
		if (valor.isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private Carta localizarCarta(String id) {
		if (id == null || id.isBlank() || catalogo == null) {
			return null;
		}
		for (Carta carta : catalogo.cartas(TipoCarta.RUMOR)) {
			if (carta.id().equals(id)) {
				return carta;
			}
		}
		return null;
	}

	private void atualizarEstado(ModeloPartida payloadRecebido) {
		payload = payloadRecebido == null ? ModeloPartida.vazia() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		meuId = privada.getString("jogador").orElse(meuId);
		if (!resultadoProcessado && rumor.isEmpty()) {
			aplicarRumor(extrairRumor(payload));
		}
		ObjetoApresentacao recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao capitao = recursos.getObject("capitao").orElse(ObjetoApresentacao.empty());
		capitaoNome = capitao.getString("nome").orElse(capitaoNome);
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		navioTipo = navio.getString("tipoRotulo").or(() -> navio.getString("tipo")).orElse(navioTipo);
		navioNome = navio.getString("nome").orElse(navioNome);
		ouro = recursos.getNumber("ouro")
				.map(numero -> EstiloComercioPorto.numero(numero.intValue())).orElse(ouro);
		acoesRestantes = publica.getNumber("acoesRestantes")
				.map(numero -> numero.intValue() + "/" + Turno.ACOES_PRINCIPAIS).orElse(acoesRestantes);
		atualizarLocal();
		if (resultadoProcessado && descarteGloriaPendente(privada)) {
			descarteGloriaPendente = true;
			atualizarEfeitos();
		}
		revalidar();
	}

	private void atualizarLocal() {
		ObjetoApresentacao posicao = publica.getObject("posicoes").flatMap(posicoes -> posicoes.getObject(meuId))
				.orElse(null);
		String posZona = posicao == null ? "" : posicao.getString("zona").orElse("");
		String posPorto = posicao == null ? "" : posicao.getString("porto").orElse("");
		if (posPorto.isBlank()) {
			posPorto = privada.getObject("porto").flatMap(dados -> dados.getString("porto")).orElse("");
		}
		if ("RASTREAR".equals(rumorAcao)) {
			if (!posZona.isBlank()) {
				localId = posZona;
			}
			localRotulo = rotuloZona(localId);
		} else if ("PORTO".equals(rumorAcao)) {
			if (!posPorto.isBlank()) {
				localId = posPorto;
			}
			localRotulo = rotuloPorto(localId);
		}
		recalcularCamposRumor();
	}

	private static boolean descarteGloriaPendente(ObjetoApresentacao privada) {
		return privada.getObject("decisaoPendente").flatMap(decisao -> decisao.getString("id"))
				.map(id -> id.startsWith("DESCARTE_GLORIA_")).orElse(false);
	}

	private String rotuloPorto(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().portosPorId().get(id);
			if (zona != null) {
				String nome = zona.porto().isBlank() ? zona.nome() : zona.porto();
				return nome.replaceAll("\\s+", " ").trim();
			}
		}
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		for (ValorApresentacao valor : mesa.getArray("portos").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao porto && id.equals(porto.getString("id").orElse(""))) {
				String nome = porto.getString("nome").orElse("");
				if (!nome.isBlank()) {
					return nome.replaceAll("\\s+", " ").trim();
				}
			}
		}
		return id;
	}

	private String rotuloZona(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().porId().get(id);
			if (zona != null) {
				return zona.nome().replaceAll("\\s+", " ").trim();
			}
		}
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		for (ValorApresentacao valor : mesa.getArray("zonas").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao zona && id.equals(zona.getString("id").orElse(""))) {
				String nome = zona.getString("nome").orElse("");
				if (!nome.isBlank()) {
					return nome.replaceAll("\\s+", " ").trim();
				}
			}
		}
		return id;
	}

	void aoReceberResultado(ModeloResultado resposta) {
		if (resposta == null || resposta.duplicado()) {
			return;
		}
		ObjetoApresentacao resultado = resposta.dados();
		if (!resposta.aplicado()) {
			if (!resultadoProcessado) {
				mostrarErro("Comando não aplicado.");
			}
			return;
		}
		if (resultadoProcessado) {
			return;
		}
		boolean investigacao = AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR
				.equalsIgnoreCase(resultado.getString("atividade").orElse(""))
				&& "INVESTIGAR".equalsIgnoreCase(resultado.getString("operacao").orElse(""));
		if (!investigacao) {
			return;
		}
		String idResultado = resultado.getObject("rumor").flatMap(rumorJson -> rumorJson.getString("id"))
				.orElse("");
		if (rumorId.isBlank() || idResultado.isBlank() || idResultado.equals(rumorId)) {
			processarResultado(resultado);
		}
	}

	private void processarResultado(ObjetoApresentacao resultado) {
		resultadoProcessado = true;
		mensagemErro = "";
		verdadeiro = resultado.getBoolean("sucesso").orElse(false);
		ObjetoApresentacao teste = resultado.getObject("teste").orElse(null);
		if (teste != null) {
			periciaTeste = TelaRelatorioMissao.rotuloPericia(
					teste.getString("pericia").orElse(rumorPericia));
			List<TelaRelatorioMissao.DadoUi> lidos = new ArrayList<>();
			for (ValorApresentacao valor : teste.getArray("dados").orElse(ListaApresentacao.empty()).values()) {
				if (valor instanceof ObjetoApresentacao dado) {
					lidos.add(new TelaRelatorioMissao.DadoUi(dado.getString("face").orElse(""),
							dado.getBoolean("sucesso").orElse(false),
							dado.getNumber("valorNumerico").map(BigDecimal::intValue).orElse(0)));
				}
			}
			dados = List.copyOf(lidos);
			sucessosDados = teste.getNumber("sucessos").map(BigDecimal::intValue).orElse(0);
			totalDados = teste.getNumber("quantidadeDados").map(BigDecimal::intValue).orElse(dados.size());
			List<String> mods = new ArrayList<>();
			for (ValorApresentacao valor : teste.getArray("modificadores").orElse(ListaApresentacao.empty()).values()) {
				if (valor instanceof ObjetoApresentacao mod) {
					String descricao = mod.getString("descricao").orElse("");
					int valorMod = mod.getNumber("valor").map(BigDecimal::intValue).orElse(0);
					if (!descricao.isBlank()) {
						mods.add(descricao + (valorMod == 0 ? ""
								: valorMod > 0 ? " (+" + valorMod + ")" : " (" + valorMod + ")"));
					}
				}
			}
			modificadores = List.copyOf(mods);
		} else {
			dados = List.of();
			sucessosDados = 0;
			totalDados = 0;
			modificadores = List.of();
		}
		cartaMantida = resultado.getBoolean("cartaMantida").orElse(false);
		cartaDescartada = resultado.getBoolean("cartaDescartada").orElse(false);
		gloriaGanha = resultado.getBoolean("gloriaGanha").orElse(false);
		cartaGloriaConcedida = resultado.getBoolean("cartaGloriaConcedida").orElse(false);
		ouroRecebido = resultado.getNumber("ouroRecebido").map(BigDecimal::intValue).orElse(0);
		efeitoDetalhe = resultado.getString("efeitoDetalhe").orElse("");
		escolhaPendente = resultado.getBoolean("escolhaPendente").orElse(false);
		ObjetoApresentacao rumorResultado = resultado.getObject("rumor").orElse(null);
		if (rumorResultado != null && !rumorResultado.isEmpty()) {
			aplicarRumor(rumorResultado);
		}
		if (descarteGloriaPendente(privada)) {
			descarteGloriaPendente = true;
		}
		atualizarEfeitos();
		revalidar();
		notificador.resultadoTeste(efeitos.isEmpty()
				? (Boolean.TRUE.equals(verdadeiro) ? "Rumor resolvido com sucesso!" : "O rumor era falso.")
				: efeitos.get(0), Boolean.TRUE.equals(verdadeiro));
	}

	private void atualizarEfeitos() {
		if (!mensagemErro.isBlank()) {
			efeitos = List.of(mensagemErro);
			return;
		}
		if (verdadeiro == null) {
			efeitos = List.of("Aguardando o resultado do teste...");
			return;
		}
		List<String> linhas = new ArrayList<>();
		if (Boolean.TRUE.equals(verdadeiro)) {
			linhas.add("Teste bem-sucedido! O rumor era verdadeiro.");
			if (gloriaGanha) {
				linhas.add("+1 Ponto de Glória conquistado.");
			}
			if (cartaGloriaConcedida) {
				linhas.add("1 Carta de Glória adicionada à sua mão.");
			}
			if (descarteGloriaPendente) {
				linhas.add("Descarte obrigatório de carta de glória pendente.");
			}
			List<String> recebidos = new ArrayList<>();
			if (ouroRecebido > 0) {
				recebidos.add(ouroRecebido == 1 ? "1 Ouro" : ouroRecebido + " Ouros");
			}
			if (efeitoDetalhe != null && !efeitoDetalhe.isBlank()) {
				recebidos.add(efeitoDetalhe);
			}
			if (!recebidos.isEmpty()) {
				linhas.add("Recebeu: " + String.join("; ", recebidos) + ".");
			}
			if (rumorMantemVisivel || cartaMantida) {
				linhas.add("(Efeito Especial: Esta carta permanece visível no seu Tabuleiro.)");
			} else if (cartaDescartada) {
				linhas.add("A carta foi descartada após a resolução.");
			}
			if (escolhaPendente) {
				linhas.add("Escolha do efeito pendente — retorne ao mapa para resolvê-la no painel de decisão.");
			}
		} else {
			linhas.add("O rumor era falso. A carta foi descartada e nenhum ponto de Glória foi concedido.");
			linhas.add("Nenhum benefício.");
			linhas.add("Carta descartada.");
			linhas.add("Nenhum ponto de Glória concedido.");
		}
		efeitos = List.copyOf(linhas);
	}

	private void mostrarErro(String texto) {
		mensagemErro = texto == null ? "" : texto;
		atualizarEfeitos();
		feedbackLabel.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
		feedbackLabel.setText(mensagemErro);
		notificador.erro(mensagemErro);
		revalidar();
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	private void revalidar() {
		if (mensagemErro.isBlank()) {
			feedbackLabel.setForeground(EstiloComercioPorto.CREME);
			if (verdadeiro == null) {
				feedbackLabel.setText("Rolando os dados...");
			} else {
				feedbackLabel.setText("Relatório pronto — confirme para voltar ao mapa.");
			}
		}
		botaoConfirmar.setText(escolhaPendente && Boolean.TRUE.equals(verdadeiro)
				? "RESOLVER ESCOLHA PENDENTE" : "CONFIRMAR E RETORNAR AO MAPA");
		painelResolucao.revalidate();
		painelResolucao.repaint();
		revalidate();
		repaint();
	}

	void confirmar() {
		if (voltando) {
			return;
		}
		voltando = true;
		operacaoConfirmada = true;
		desativar();
		aoVoltar.run();
	}

	String statusRodape() {
		return "Resolver rumor — confirme para voltar ao mapa.";
	}

	String tituloTela() {
		if ("RASTREAR".equals(rumorAcao)) {
			String zona = localRotulo.isBlank() ? "?" : localRotulo.toUpperCase(Locale.ROOT);
			return "MAR DE " + zona + " - RESOLVER RUMOR";
		}
		String porto = localRotulo.isBlank() ? "?" : localRotulo.toUpperCase(Locale.ROOT);
		return "PORTO DE " + porto + " - RESOLVER RUMOR";
	}

	String tituloRumor() {
		return rumorNome;
	}

	String textoRequisito() {
		return requisito;
	}

	String textoRecompensa() {
		return recompensa;
	}

	String textoNota() {
		return nota;
	}

	String textoLocal() {
		return localRotulo;
	}

	String textoCapitao() {
		return capitaoNome.isBlank() ? "" : "CAPITÃO " + capitaoNome.toUpperCase(Locale.ROOT);
	}

	String textoNavio() {
		if (navioTipo.isBlank() && navioNome.isBlank()) {
			return "";
		}
		StringBuilder sb = new StringBuilder("NAVIO ");
		if (!navioTipo.isBlank()) {
			sb.append(navioTipo.toUpperCase(Locale.ROOT));
		}
		if (!navioNome.isBlank()) {
			if (!navioTipo.isBlank()) {
				sb.append(' ');
			}
			sb.append('"').append(navioNome).append('"');
		}
		return sb.toString();
	}

	String textoOuro() {
		return "OURO DISPONÍVEL: " + ouro;
	}

	String textoAcoesRestantes() {
		return "AÇÕES RESTANTES: " + acoesRestantes;
	}

	String periciaTeste() {
		return periciaTeste;
	}

	List<TelaRelatorioMissao.DadoUi> dados() {
		return dados;
	}

	int sucessosDados() {
		return sucessosDados;
	}

	int totalDados() {
		return totalDados;
	}

	Boolean verdadeiro() {
		return verdadeiro;
	}

	String textoVeredito() {
		if (!mensagemErro.isBlank()) {
			return "ERRO";
		}
		if (verdadeiro == null) {
			return "AGUARDANDO";
		}
		return verdadeiro ? "SUCESSO" : "FALHA";
	}

	List<String> efeitosRelatados() {
		return efeitos;
	}

	String textoFeedback() {
		return feedbackLabel.getText();
	}

	boolean operacaoConfirmada() {
		return operacaoConfirmada;
	}

	JButton botaoConfirmar() {
		return botaoConfirmar;
	}

	boolean rumorPlaceholder() {
		return rumorPlaceholder;
	}

	private static BufferedImage fundoMapa() {
		if (!fundoMapaCarregado) {
			fundoMapaCarregado = true;
			try (InputStream entrada = TelaResolucaoRumor.class.getClassLoader()
					.getResourceAsStream(RECURSO_MAPA)) {
				if (entrada != null) {
					fundoMapa = ImageIO.read(entrada);
				}
			} catch (IOException e) {
				LOG.debug("Arte do mapa indisponível para a resolução de rumor", e);
			}
		}
		return fundoMapa;
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		try {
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
			EstiloComercioPorto.pintarPlacaTitulo(g2, getWidth() / 2, 10, tituloTela(), 21f);
			Font fonte = EstiloComercioPorto.fonteSans(Font.PLAIN, 12f);
			g2.setFont(fonte);
			g2.setColor(EstiloComercioPorto.CREME);
			String capitao = textoCapitao();
			if (!capitao.isBlank()) {
				g2.drawString(capitao, 24, 58);
			}
			String navio = textoNavio();
			if (!navio.isBlank()) {
				g2.drawString(navio, 24, 76);
			}
			String ouroTexto = textoOuro();
			String acoesTexto = textoAcoesRestantes();
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(ouroTexto, getWidth() - 24 - fm.stringWidth(ouroTexto), 58);
			g2.drawString(acoesTexto, getWidth() - 24 - fm.stringWidth(acoesTexto), 76);
		} finally {
			g2.dispose();
		}
	}

	private final class PainelResolucao extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelResolucao() {
			setOpaque(false);
			setLayout(new GridLayout(1, 3, 14, 0));
			setBorder(BorderFactory.createEmptyBorder(52, 20, 20, 20));
			add(new PainelCarta());
			add(new PainelTeste());
			add(new PainelStatus());
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				RoundRectangle2D forma = new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 22, 22);
				g2.setColor(new Color(0, 0, 0, 110));
				g2.fill(new RoundRectangle2D.Double(6, 8, w - 4, h - 4, 22, 22));
				g2.setPaint(new GradientPaint(0, 0, new Color(0x3A2617), 0, h, new Color(0x1B1008)));
				g2.fill(forma);
				g2.setColor(EstiloComercioPorto.OURO_ESCURO);
				g2.setStroke(new BasicStroke(2.4f));
				g2.draw(forma);
				g2.setColor(EstiloComercioPorto.cor(0xF7E3A1, 130));
				g2.setStroke(new BasicStroke(1f));
				g2.draw(new RoundRectangle2D.Double(8, 8, w - 16, h - 16, 16, 16));
				EstiloComercioPorto.pintarPlacaTitulo(g2, w / 2, 6, "RESOLUÇÃO: RUMOR", 17f);
			} finally {
				g2.dispose();
			}
		}
	}

	private final class PainelCarta extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelCarta() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				EstiloComercioPorto.pintarCartaoPergaminho(g2, w, h);
				int margem = 18;
				int larguraTexto = Math.max(40, w - margem * 2);
				int y = 34;
				g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12f));
				EstiloComercioPorto.textoCentralizado(g2, "CARTA DE RUMOR:", w / 2, y);
				y += 26;
				g2.setColor(EstiloComercioPorto.TINTA);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 19f));
				y = desenharCentralizadoQuebrado(g2, rumorNome, w / 2, y, larguraTexto, 23, 2);
				y += 8;
				int alturaArte = Math.min(132, Math.max(80, h / 4));
				y = desenharArteCarta(g2, margem, y, larguraTexto, alturaArte);
				y += 10;
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.2f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 22;
				y = desenharCampo(g2, "REQUISITO: ", requisito, margem, y, larguraTexto, 17);
				y += 6;
				y = desenharCampo(g2, "RECOMPENSA SE VERDADEIRO: ", recompensa, margem, y, larguraTexto, 17);
				y += 6;
				y = desenharCampo(g2, "NOTA: ", nota, margem, y, larguraTexto, 17);
				if (rumorPlaceholder) {
					g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
					g2.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 10.5f));
					g2.drawString("conteúdo provisório (placeholder)", margem, y + 4);
					y += 18;
				}
				y += 8;
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 18;
				g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
				g2.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 11.5f));
				for (String linha : DesenhoRelatorio.quebrarTexto(g2, rumorTexto, larguraTexto)) {
					if (y > h - 16) {
						break;
					}
					g2.drawString(linha, margem, y);
					y += 15;
				}
			} finally {
				g2.dispose();
			}
		}

		private int desenharArteCarta(Graphics2D g2, int x, int y, int largura, int altura) {
			RoundRectangle2D moldura = new RoundRectangle2D.Double(x, y, largura, altura, 10, 10);
			BufferedImage arte = ArtesMermar.arteCarta("rumor");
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
					desenharArteRumorVetorial(ga, x, y, largura, altura);
				}
			} finally {
				ga.dispose();
			}
			g2.setColor(new Color(0x8A6A34));
			g2.setStroke(new BasicStroke(1.4f));
			g2.draw(moldura);
			if (resultadoProcessado && mensagemErro.isBlank()) {
				desenharSeloRevelado(g2, x + largura - 76, y + 12);
			} else if (mensagemErro.isBlank()) {
				RoundRectangle2D faixa = new RoundRectangle2D.Double(x + largura / 2.0 - 78,
						y + altura / 2.0 - 12, 156, 24, 8, 8);
				g2.setColor(EstiloComercioPorto.cor(0x142127, 195));
				g2.fill(faixa);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11.5f));
				g2.setColor(EstiloComercioPorto.CREME);
				EstiloComercioPorto.textoCentralizado(g2, "REVELANDO RUMOR...", x + largura / 2,
						(int) Math.round(y + altura / 2.0 + 4));
			}
			return y + altura;
		}

		private void desenharArteRumorVetorial(Graphics2D ga, int x, int y, int largura, int altura) {
			RoundRectangle2D moldura = new RoundRectangle2D.Double(x, y, largura, altura, 10, 10);
			ga.setPaint(new GradientPaint(x, y, new Color(0xF6EAC9), x, y + altura, new Color(0xC9A76B)));
			ga.fill(moldura);
			double cx = x + largura / 2.0;
			double cy = y + altura / 2.0;
			ga.setColor(EstiloComercioPorto.OURO);
			ga.setStroke(new BasicStroke(3f));
			ga.draw(new Ellipse2D.Double(cx - 28, cy - 28, 56, 56));
			ga.setColor(EstiloComercioPorto.PERGAMINHO_ESCURO);
			ga.fill(new RoundRectangle2D.Double(cx - 14, cy - 19, 28, 38, 4, 4));
			ga.setColor(EstiloComercioPorto.TINTA_SUAVE);
			ga.setStroke(new BasicStroke(1.2f));
			ga.draw(new RoundRectangle2D.Double(cx - 14, cy - 19, 28, 38, 4, 4));
			ga.setColor(new Color(0xA83232));
			ga.fill(new Ellipse2D.Double(cx + 4, cy + 4, 15, 15));
			ga.setColor(new Color(0x7A2020));
			ga.draw(new Ellipse2D.Double(cx + 4, cy + 4, 15, 15));
		}

		private void desenharSeloRevelado(Graphics2D g2, int x, int y) {
			Graphics2D g = (Graphics2D) g2.create();
			try {
				g.rotate(Math.toRadians(-12), x + 34, y + 11);
				RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, 68, 22, 8, 8);
				g.setColor(EstiloComercioPorto.cor(0x2E8B57, 205));
				g.fill(forma);
				g.setColor(EstiloComercioPorto.OURO_CLARO);
				g.setStroke(new BasicStroke(1.4f));
				g.draw(forma);
				g.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11f));
				g.setColor(new Color(0xF4EAD2));
				EstiloComercioPorto.textoCentralizado(g, "REVELADO", x + 34, y + 15);
			} finally {
				g.dispose();
			}
		}

		private int desenharCampo(Graphics2D g2, String rotulo, String valor, int x, int y, int largura,
				int alturaLinha) {
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12.5f));
			int larguraRotulo = g2.getFontMetrics().stringWidth(rotulo);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(rotulo, x, y);
			g2.setFont(EstiloComercioPorto.fonte(Font.PLAIN, 12.5f));
			List<String> linhas = DesenhoRelatorio.quebrarTexto(g2, valor == null ? "" : valor,
					Math.max(40, largura - larguraRotulo));
			for (int i = 0; i < linhas.size(); i++) {
				g2.drawString(linhas.get(i), x + (i == 0 ? larguraRotulo : 0), y);
				if (i < linhas.size() - 1) {
					y += alturaLinha;
				}
			}
			return y + alturaLinha;
		}

		private int desenharCentralizadoQuebrado(Graphics2D g2, String texto, int centroX, int y,
				int largura, int alturaLinha, int maxLinhas) {
			List<String> linhas = DesenhoRelatorio.quebrarTexto(g2, texto, largura);
			FontMetrics fm = g2.getFontMetrics();
			for (int i = 0; i < linhas.size() && i < maxLinhas; i++) {
				String linha = linhas.get(i);
				g2.drawString(linha, centroX - fm.stringWidth(linha) / 2, y);
				y += alturaLinha;
			}
			return y;
		}
	}

	private final class PainelTeste extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelTeste() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				EstiloComercioPorto.pintarCartaoEscuro(g2, w, h, false);
				String titulo = periciaTeste == null || periciaTeste.isBlank() ? "TESTE DE PERÍCIA"
						: "TESTE DE PERÍCIA: " + periciaTeste.toUpperCase(Locale.ROOT);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
				g2.setColor(EstiloComercioPorto.CREME);
				EstiloComercioPorto.textoCentralizado(g2, titulo, w / 2, 34);
				g2.setColor(EstiloComercioPorto.cor(0xE7C15B, 90));
				g2.setStroke(new BasicStroke(1f));
				g2.drawLine(22, 46, w - 22, 46);

				if (!mensagemErro.isBlank()) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
					g2.setColor(new Color(0xE2D3B2));
					int y = h / 2 - 8;
					for (String linha : DesenhoRelatorio.quebrarTexto(g2,
							"Sem resultado de dados para exibir.", w - 44)) {
						EstiloComercioPorto.textoCentralizado(g2, linha, w / 2, y);
						y += 18;
					}
					return;
				}
				if (verdadeiro == null) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.ITALIC, 13f));
					g2.setColor(new Color(0xD8C9A8));
					EstiloComercioPorto.textoCentralizado(g2, "Rolando os dados...", w / 2, h / 2);
					return;
				}
				if (dados.isEmpty()) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 13f));
					g2.setColor(new Color(0xE2D3B2));
					List<String> linhas = DesenhoRelatorio.quebrarTexto(g2,
							"Nenhum teste era exigido por esta carta.", w - 48);
					int y = h / 2 - (linhas.size() * 18) / 2;
					for (String linha : linhas) {
						EstiloComercioPorto.textoCentralizado(g2, linha, w / 2, y);
						y += 20;
					}
					return;
				}
				int n = dados.size();
				int espaco = n > 5 ? 5 : 10;
				int disponivel = Math.max(40, w - 44 - (n - 1) * espaco);
				int lado = Math.max(26, Math.min(74, disponivel / n));
				int larguraTotal = n * lado + (n - 1) * espaco;
				int x = (w - larguraTotal) / 2;
				int yDado = Math.max(70, h / 2 - lado / 2 - 40);
				for (TelaRelatorioMissao.DadoUi dado : dados) {
					DesenhoRelatorio.desenharDado(g2, x, yDado, lado, dado);
					x += lado + espaco;
				}
				int yResumo = Math.min(h - 76, yDado + lado + 52);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12.5f));
				g2.setColor(EstiloComercioPorto.CREME);
				String plural = sucessosDados == 1 ? "Sucesso" : "Sucessos";
				EstiloComercioPorto.textoCentralizado(g2,
						"Resultado: " + sucessosDados + " " + plural + " de " + totalDados
								+ " dados rolados.",
						w / 2, yResumo);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
				g2.setColor(new Color(0xD8C9A8));
				int y = yResumo + 18;
				EstiloComercioPorto.textoCentralizado(g2,
						"Dificuldade: necessitava de pelo menos 1 Sucesso.", w / 2, y);
				for (String modificador : modificadores) {
					y += 17;
					if (y > h - 16) {
						break;
					}
					EstiloComercioPorto.textoCentralizado(g2, modificador, w / 2, y);
				}
			} finally {
				g2.dispose();
			}
		}
	}

	private final class PainelStatus extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelStatus() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				EstiloComercioPorto.pintarCartaoEscuro(g2, w, h, false);
				String veredito = textoVeredito();
				Color corStatus = switch (veredito) {
					case "SUCESSO" -> new Color(0x2E8B57);
					case "FALHA" -> new Color(0xA94436);
					case "ERRO" -> new Color(0x8B3A3A);
					default -> new Color(0x5D5A48);
				};
				RoundRectangle2D faixa = new RoundRectangle2D.Double(16, 24, w - 32, 50, 12, 12);
				g2.setColor(new Color(corStatus.getRed(), corStatus.getGreen(), corStatus.getBlue(), 150));
				g2.fill(faixa);
				g2.setColor(EstiloComercioPorto.cor(0xF7E3A1, 150));
				g2.setStroke(new BasicStroke(1.4f));
				g2.draw(faixa);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 17f));
				g2.setColor(new Color(0xF4EAD2));
				String banner = switch (veredito) {
					case "SUCESSO" -> ">>> RUMOR VERDADEIRO! <<<";
					case "FALHA" -> ">>> RUMOR FALSO! <<<";
					case "ERRO" -> ">>> NÃO FOI POSSÍVEL RESOLVER <<<";
					default -> ">>> AGUARDANDO RESULTADO <<<";
				};
				EstiloComercioPorto.textoCentralizado(g2, banner, w / 2, 56);

				int y = 112;
				if (Boolean.TRUE.equals(verdadeiro) && (gloriaGanha || cartaGloriaConcedida)) {
					int xIcone = 36;
					if (gloriaGanha) {
						EstiloComercioPorto.desenharMedalhaoGloria(g2, xIcone, y - 2, 11);
						g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
						g2.setColor(EstiloComercioPorto.OURO_CLARO);
						g2.drawString("+1 Glória", xIcone + 16, y + 2);
						xIcone += 86;
					}
					if (cartaGloriaConcedida) {
						EstiloComercioPorto.desenharPergaminhoGloria(g2, xIcone, y - 2, 22);
						g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
						g2.setColor(EstiloComercioPorto.OURO_CLARO);
						g2.drawString("Carta de Glória", xIcone + 16, y + 2);
					}
					y += 32;
				}
				int margem = 22;
				int largura = Math.max(40, w - margem * 2);
				for (String efeito : efeitos) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12.5f));
					g2.setColor(EstiloComercioPorto.CREME);
					List<String> linhas = DesenhoRelatorio.quebrarTexto(g2, efeito, largura - 14);
					for (int i = 0; i < linhas.size(); i++) {
						if (y > h - 20) {
							return;
						}
						if (i == 0) {
							g2.drawString("•", margem, y);
						}
						g2.drawString(linhas.get(i), margem + 12, y);
						y += 17;
					}
					y += 10;
				}
			} finally {
				g2.dispose();
			}
		}
	}
}
