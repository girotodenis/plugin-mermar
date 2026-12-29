package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloSala;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.PreparacaoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;

/**
 * Painel de sala em rede: criar/entrar, lista de participantes, prontidão,
 * início validado pelo servidor, reconexão, senha opcional, publicação na
 * internet via zrok público (URL WebSocket) e exibição clara de falhas. Ações
 * de rede rodam fora da EDT; atualizações chegam pelo controller de
 * apresentação.
 */
final class SalaPanel extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	static final int LARGURA_CARTAO = 360;

	@FunctionalInterface
	private interface AcaoRede {
		String executar() throws Exception;
	}

	private final transient ControladorSala controlador;
	private final ControladorSala.Configuracao configuracao;
	private final Supplier<ModoCapitaes> modoCapitaes;
	private final Supplier<Integer> quantidadeJogadoresTeste;
	private final Supplier<Boolean> cardDrafting;
	private final Supplier<Integer> metaGloria;
	private final Supplier<Boolean> rebaralharEventos;

	private final JTextField nomeSalaField = new JTextField("Sala Mermar");
	private final JTextField nomeAnfitriaoField = new JTextField();
	private final JTextField portaField = new JTextField();
	private final JTextField hostField = new JTextField();
	private final JTextField portaEntrarField = new JTextField();
	private final JTextField nomeConvidadoField = new JTextField();
	private final JPasswordField senhaCriarField = new JPasswordField();
	private final JPasswordField senhaEntrarField = new JPasswordField();

	private final JButton criarButton = new EstiloComercioPorto.BotaoPorto("Criar sala e aguardar", true);
	private final JButton entrarButton = new EstiloComercioPorto.BotaoPorto("Entrar na sala", true);
	private final JButton publicarButton = new EstiloComercioPorto.BotaoPorto("Publicar para internet", false);
	private final JButton copiarConviteButton = new EstiloComercioPorto.BotaoPorto("Copiar convite", false);
	private final JButton colarConviteButton = new EstiloComercioPorto.BotaoPorto("Colar convite", false);
	private final JTextField enderecoPublicoField = new JTextField();
	private final JPanel publicacaoPanel = new JPanel();
	private final JLabel avisoPublicacao = new JLabel(
			"<html><small>Aviso: o endereço público fica acessível na internet (tráfego cifrado HTTPS/WSS "
					+ "pelo zrok). Mantenha o app e a publicação ativos; qualquer pessoa com o endereço "
					+ "(e a senha) pode tentar entrar.</small></html>");
	private final JButton prontoButton = new EstiloComercioPorto.BotaoPorto("Estou pronto", true);
	private final JButton iniciarButton = new EstiloComercioPorto.BotaoPorto("Iniciar partida", true);
	private final JButton reconectarButton = new EstiloComercioPorto.BotaoPorto("Reconectar", false);
	private final JButton sairButton = new EstiloComercioPorto.BotaoPorto("Sair da sala", false);

	private final DefaultListModel<SalaSnapshot.Participante> modeloParticipantes = new DefaultListModel<>();
	private final JList<SalaSnapshot.Participante> listaParticipantes = new JList<>(modeloParticipantes);
	private final JPanel lobbyPanel = new CartaoSala("Sala");
	private final JLabel tituloLobbyLabel = new JLabel("Sala");
	private final JLabel limiteLabel = new JLabel();
	private final JLabel enderecoLabel = new JLabel();
	private final JLabel decisaoLabel = new JLabel();
	private final JTextArea statusArea = new JTextArea(3, 26);
	private final JPanel preparacaoPanel = new JPanel();
	private final JTextArea preparacaoPrivadaArea = new JTextArea(4, 26);
	private final JTextArea preparacaoPublicaArea = new JTextArea(3, 26);

	private final Color corNormal;
	private final Color corErro = EstiloComercioPorto.VERMELHO_ERRO;
	private final Color corOk = EstiloComercioPorto.VERDE_OK;
	private transient Notificador notificador = new Notificador();

	private transient Assinatura assinatura;
	private boolean registrado;
	private boolean operacaoEmAndamento;
	private SalaSnapshot ultimaSala;
	private boolean partidaIniciada;
	private boolean preparacaoRevelada;
	private String senhaSalaAtual;
	private Runnable aoIrParaTelaJogo = () -> {
	};

	SalaPanel(ControladorSala controlador) {
		this(controlador, () -> ModoCapitaes.SORTEIO_DIRETO, () -> 0, () -> false, () -> 10, () -> false);
	}

	SalaPanel(ControladorSala controlador, Supplier<ModoCapitaes> modoCapitaes,
			Supplier<Integer> quantidadeJogadoresTeste, Supplier<Boolean> cardDrafting) {
		this(controlador, modoCapitaes, quantidadeJogadoresTeste, cardDrafting, () -> 10, () -> false);
	}

	SalaPanel(ControladorSala controlador, Supplier<ModoCapitaes> modoCapitaes,
			Supplier<Integer> quantidadeJogadoresTeste, Supplier<Boolean> cardDrafting,
			Supplier<Integer> metaGloria, Supplier<Boolean> rebaralharEventos) {
		this.controlador = Objects.requireNonNull(controlador, "controller de sala é obrigatório");
		this.controlador.definirAoMudarPublicacao(
				() -> SwingUtilities.invokeLater(this::atualizarPublicacaoUi));
		this.configuracao = controlador.configuracao();
		this.modoCapitaes = modoCapitaes == null ? () -> ModoCapitaes.SORTEIO_DIRETO : modoCapitaes;
		this.quantidadeJogadoresTeste = quantidadeJogadoresTeste == null ? () -> 0 : quantidadeJogadoresTeste;
		this.cardDrafting = cardDrafting == null ? () -> false : cardDrafting;
		this.metaGloria = metaGloria == null ? () -> 10 : metaGloria;
		this.rebaralharEventos = rebaralharEventos == null ? () -> false : rebaralharEventos;
		portaField.setText(String.valueOf(configuracao.portaPadrao()));
		portaEntrarField.setText(String.valueOf(configuracao.portaPadrao()));

		setOpaque(true);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

		JLabel titulo = new JLabel("Sala em rede", SwingConstants.CENTER);
		titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 23f));
		titulo.setForeground(EstiloComercioPorto.OURO_CLARO);
		titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
		add(titulo);
		add(Box.createVerticalStrut(4));
		JLabel avisoIntervalo = new JLabel("Intervalo de jogadores provisório (seção 19 das regras)",
				SwingConstants.CENTER);
		avisoIntervalo.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		avisoIntervalo.setForeground(EstiloComercioPorto.CREME);
		avisoIntervalo.setAlignmentX(Component.CENTER_ALIGNMENT);
		add(avisoIntervalo);
		add(Box.createVerticalStrut(12));

		add(criarLinhaCartoes());
		add(Box.createVerticalStrut(10));

		statusArea.setEditable(false);
		statusArea.setLineWrap(true);
		statusArea.setWrapStyleWord(true);
		statusArea.setOpaque(false);
		statusArea.setBorder(null);
		statusArea.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
		statusArea.setForeground(EstiloComercioPorto.CREME);
		statusArea.setAlignmentX(Component.CENTER_ALIGNMENT);
		statusArea.setMaximumSize(new Dimension(LARGURA_CARTAO * 3 + 20, 84));
		corNormal = statusArea.getForeground();
		add(statusArea);
		add(Box.createVerticalGlue());

		listaParticipantes.setCellRenderer(criarRenderer());
		listaParticipantes.setVisibleRowCount(5);

		criarButton.addActionListener(evento -> acaoCriarSala());
		entrarButton.addActionListener(evento -> acaoEntrar());
		publicarButton.addActionListener(evento -> acaoPublicar());
		copiarConviteButton.addActionListener(evento -> acaoCopiarConvite());
		colarConviteButton.addActionListener(evento -> acaoColarConvite());
		prontoButton.addActionListener(evento -> acaoPronto());
		iniciarButton.addActionListener(evento -> acaoIniciar());
		reconectarButton.addActionListener(evento -> acaoReconectar());
		sairButton.addActionListener(evento -> acaoSair());
		lobbyPanel.setVisible(false);
		reconectarButton.setVisible(false);
		prontoButton.setEnabled(false);
		iniciarButton.setEnabled(false);
		atualizarStatus("Sem conexão — crie uma sala como anfitrião ou entre em uma sala existente.", corNormal);
	}

	private JPanel criarLinhaCartoes() {
		LinhaCartoes linha = new LinhaCartoes();
		linha.add(criarSecaoCriar());
		linha.add(criarSecaoEntrar());
		linha.add(criarSecaoLobby());
		return linha;
	}

	private JPanel criarSecaoCriar() {
		CartaoSala secao = new CartaoSala("Criar sala (anfitrião)");
		adicionarCampo(secao, "Nome da sala", nomeSalaField);
		adicionarCampo(secao, "Seu nome de capitão", nomeAnfitriaoField);
		adicionarCampo(secao, "Porta", portaField);
		adicionarCampo(secao, "Senha da sala (opcional)", senhaCriarField);
		criarButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		secao.add(criarButton);
		secao.add(Box.createVerticalStrut(6));

		publicacaoPanel.setOpaque(false);
		publicacaoPanel.setLayout(new BoxLayout(publicacaoPanel, BoxLayout.Y_AXIS));
		publicacaoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		publicarButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		publicacaoPanel.add(publicarButton);
		publicacaoPanel.add(Box.createVerticalStrut(4));
		enderecoPublicoField.setEditable(false);
		adicionarCampo(publicacaoPanel, "Endereço público (zrok)", enderecoPublicoField);
		copiarConviteButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		publicacaoPanel.add(copiarConviteButton);
		publicacaoPanel.add(Box.createVerticalStrut(4));
		avisoPublicacao.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
		avisoPublicacao.setForeground(EstiloComercioPorto.CREME);
		avisoPublicacao.setAlignmentX(Component.LEFT_ALIGNMENT);
		publicacaoPanel.add(avisoPublicacao);
		publicacaoPanel.setVisible(false);
		secao.add(publicacaoPanel);
		return secao;
	}

	private JPanel criarSecaoEntrar() {
		CartaoSala secao = new CartaoSala("Entrar em sala (convidado)");
		adicionarCampo(secao, "IP/endereço do anfitrião", hostField);
		adicionarCampo(secao, "Porta", portaEntrarField);
		adicionarCampo(secao, "Seu nome de capitão", nomeConvidadoField);
		adicionarCampo(secao, "Senha da sala (opcional)", senhaEntrarField);
		colarConviteButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		secao.add(colarConviteButton);
		secao.add(Box.createVerticalStrut(6));
		entrarButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		secao.add(entrarButton);
		return secao;
	}

	private JPanel criarSecaoLobby() {
		tituloLobbyLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
		tituloLobbyLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		for (JLabel label : List.of(tituloLobbyLabel, limiteLabel, enderecoLabel, decisaoLabel)) {
			label.setAlignmentX(Component.LEFT_ALIGNMENT);
			if (label != tituloLobbyLabel) {
				label.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
				label.setForeground(EstiloComercioPorto.CREME);
			}
		}
		lobbyPanel.add(tituloLobbyLabel);
		lobbyPanel.add(limiteLabel);
		lobbyPanel.add(enderecoLabel);

		listaParticipantes.setBackground(EstiloComercioPorto.CARTAO_ESCURO);
		listaParticipantes.setForeground(EstiloComercioPorto.CREME);
		listaParticipantes.setSelectionBackground(EstiloComercioPorto.OURO_ESCURO);
		listaParticipantes.setSelectionForeground(EstiloComercioPorto.OURO_CLARO);
		JScrollPane rolagem = new JScrollPane(listaParticipantes);
		rolagem.setPreferredSize(new Dimension(300, 130));
		rolagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
		rolagem.setAlignmentX(Component.LEFT_ALIGNMENT);
		rolagem.setOpaque(false);
		rolagem.getViewport().setOpaque(false);
		rolagem.setBorder(BorderFactory.createLineBorder(EstiloComercioPorto.OURO_ESCURO, 1));
		lobbyPanel.add(rolagem);
		lobbyPanel.add(Box.createVerticalStrut(4));
		lobbyPanel.add(decisaoLabel);
		lobbyPanel.add(Box.createVerticalStrut(4));
		lobbyPanel.add(criarSecaoPreparacao());
		lobbyPanel.add(Box.createVerticalStrut(4));

		JPanel botoes = new JPanel(new GridLayout(0, 2, 4, 4));
		botoes.setOpaque(false);
		botoes.setAlignmentX(Component.LEFT_ALIGNMENT);
		botoes.add(prontoButton);
		botoes.add(iniciarButton);
		botoes.add(reconectarButton);
		botoes.add(sairButton);
		lobbyPanel.add(botoes);
		return lobbyPanel;
	}

	private JPanel criarSecaoPreparacao() {
		preparacaoPanel.setOpaque(false);
		preparacaoPanel.setLayout(new BoxLayout(preparacaoPanel, BoxLayout.Y_AXIS));
		TitledBorder borda = BorderFactory.createTitledBorder(null, "Preparação", TitledBorder.LEFT,
				TitledBorder.TOP, EstiloComercioPorto.fonte(Font.BOLD, 12f), EstiloComercioPorto.OURO_CLARO);
		borda.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
		preparacaoPanel.setBorder(borda);
		preparacaoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		for (JTextArea area : List.of(preparacaoPrivadaArea, preparacaoPublicaArea)) {
			area.setEditable(false);
			area.setLineWrap(true);
			area.setWrapStyleWord(true);
			area.setOpaque(false);
			area.setBorder(null);
			area.setForeground(EstiloComercioPorto.CREME);
			area.setAlignmentX(Component.LEFT_ALIGNMENT);
			area.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
			preparacaoPanel.add(area);
		}
		preparacaoPanel.setVisible(false);
		return preparacaoPanel;
	}

	private void adicionarCampo(JPanel pai, String rotulo, JTextField campo) {
		JLabel label = new JLabel(rotulo);
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		label.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		label.setForeground(EstiloComercioPorto.CREME);
		campo.setAlignmentX(Component.LEFT_ALIGNMENT);
		campo.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
		campo.setForeground(EstiloComercioPorto.CREME);
		campo.setCaretColor(EstiloComercioPorto.OURO_CLARO);
		campo.setBackground(new Color(0x0E171C));
		campo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(EstiloComercioPorto.OURO_ESCURO, 1, true),
				BorderFactory.createEmptyBorder(4, 8, 4, 8)));
		campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		pai.add(label);
		pai.add(campo);
		pai.add(Box.createVerticalStrut(4));
	}

	private ListCellRenderer<? super SalaSnapshot.Participante> criarRenderer() {
		return (lista, valor, indice, selecionado, foco) -> {
			JLabel label = new JLabel();
			if (valor != null) {
				StringBuilder texto = new StringBuilder(valor.nome());
				if (valor.anfitriao()) {
					texto.append(" [anfitrião]");
				}
				texto.append(" — ").append(valor.pronto() ? "pronto" : "aguardando");
				if (!valor.conectado()) {
					texto.append(" (desconectado)");
				}
				label.setText(texto.toString());
			}
			label.setOpaque(true);
			if (selecionado) {
				label.setBackground(lista.getSelectionBackground());
				label.setForeground(lista.getSelectionForeground());
			} else {
				label.setBackground(lista.getBackground());
				label.setForeground(lista.getForeground());
			}
			label.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
			return label;
		};
	}

	void aplicarEstadoAtual() {
		ModeloSala sala = controlador.salaAtual();
		if (sala != null) {
			aoMudarConexao(sala.conexao(), sala.detalhe());
			if (sala.snapshot() != null) {
				atualizarSala(sala.snapshot());
			}
			if (sala.partida() != null) {
				atualizarPartida(sala.partida());
			}
		} else {
			atualizarPublicacaoUi();
		}
	}

	boolean ouvindo() {
		return registrado;
	}

	boolean publicacaoVisivel() {
		return publicacaoPanel.isVisible();
	}

	String enderecoPublicoExibido() {
		return enderecoPublicoField.getText();
	}

	String campoHostEntrar() {
		return hostField.getText();
	}

	String campoPortaEntrar() {
		return portaEntrarField.getText();
	}

	String campoSenhaEntrar() {
		return new String(senhaEntrarField.getPassword());
	}

	boolean lobbyVisivel() {
		return lobbyPanel.isVisible();
	}

	String tituloLobby() {
		return tituloLobbyLabel.getText();
	}

	private OuvinteTelaPartida criarOuvinte() {
		return new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				SwingUtilities.invokeLater(() -> atualizarPartida(modelo));
			}

			@Override
			public void aoAtualizarSala(ModeloSala sala) {
				SwingUtilities.invokeLater(() -> {
					if (sala == null) {
						return;
					}
					if (sala.snapshot() != null) {
						atualizarSala(sala.snapshot());
					}
					if (sala.partida() != null) {
						atualizarPartida(sala.partida());
					}
					atualizarPublicacaoUi();
				});
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				SwingUtilities.invokeLater(() -> mostrarErroServidor(erro));
			}

			@Override
			public void aoMudarConexao(EstadoConexao estado, String detalhe) {
				SwingUtilities.invokeLater(() -> SalaPanel.this.aoMudarConexao(estado, detalhe));
			}
		};
	}

	void iniciar() {
		if (registrado) {
			return;
		}
		assinatura = controlador.assinar(criarOuvinte());
		registrado = true;
		controlador.verificarPublicacaoZrok();
		atualizarBotoesAcesso();
		aplicarEstadoAtual();
	}

	void parar() {
		if (registrado) {
			if (assinatura != null) {
				assinatura.cancelar();
				assinatura = null;
			}
			registrado = false;
		}
	}

	void aoMudarConexao(EstadoConexao estado, String detalhe) {
		if (estado == null) {
			estado = EstadoConexao.DESCONECTADO;
		}
		switch (estado) {
		case CONECTANDO, RECONECTANDO -> {
			atualizarStatus(detalhe, corNormal);
			if (reconectarButton.isVisible()) {
				reconectarButton.setEnabled(false);
			}
		}
		case CONECTADO -> {
			atualizarStatus(detalhe, corOk);
			reconectarButton.setEnabled(false);
			atualizarBotoesAcesso();
		}
		case DESCONECTADO -> {
			atualizarStatus(detalhe, corErro);
			boolean podeReconectar = controlador.meuId() != null && !controlador.meuId().isBlank()
					&& !controlador.clienteFechado();
			reconectarButton.setVisible(podeReconectar);
			reconectarButton.setEnabled(podeReconectar);
			prontoButton.setEnabled(false);
			iniciarButton.setEnabled(false);
			atualizarBotoesAcesso();
		}
		case ERRO -> {
			atualizarStatus("Falha: " + detalhe, corErro);
			atualizarBotoesAcesso();
		}
		default -> {
		}
		}
	}

	private void atualizarSala(SalaSnapshot snapshot) {
		ultimaSala = snapshot;
		modeloParticipantes.clear();
		for (SalaSnapshot.Participante participante : snapshot.participantes()) {
			modeloParticipantes.addElement(participante);
		}
		lobbyPanel.setVisible(true);
		boolean iniciada = snapshot.estado() != Sala.Estado.AGUARDANDO;
		tituloLobbyLabel.setText("Sala '" + snapshot.nome() + "' — " + snapshot.estado());
		limiteLabel.setText("Participantes: " + snapshot.participantes().size() + " | intervalo "
				+ (snapshot.intervaloConfirmado() ? "confirmado: " : "provisório (a confirmar): ")
				+ snapshot.limiteMinimo() + "–" + snapshot.limiteMaximo());

		String meuId = controlador.meuId();
		SalaSnapshot.Participante eu = meuId == null ? null : snapshot.participante(meuId);
		boolean souAnfitriao = meuId != null && meuId.equals(snapshot.anfitriaoId());
		enderecoLabel.setText(textoEndereco(meuId, souAnfitriao));

		prontoButton.setVisible(!iniciada);
		prontoButton.setEnabled(!iniciada && eu != null && eu.conectado());
		prontoButton.setText(eu != null && eu.pronto() ? "Cancelar pronto" : "Estou pronto");
		iniciarButton.setVisible(souAnfitriao && !iniciada);
		iniciarButton.setEnabled(souAnfitriao && !iniciada && podeIniciar(snapshot));
		iniciarButton.setToolTipText(
				"Requer todos os participantes conectados e prontos, dentro do intervalo configurado (provisório a confirmar)");
		boolean podeReconectar = controlador.meuId() != null && !controlador.meuId().isBlank()
				&& !controlador.clienteConectado();
		reconectarButton.setVisible(podeReconectar);
		reconectarButton.setEnabled(podeReconectar);
		if (!iniciada) {
			partidaIniciada = false;
			decisaoLabel.setText("");
		} else if (!partidaIniciada) {
			decisaoLabel.setText("Partida iniciada; aguardando estado da partida...");
		}
		atualizarBotoesAcesso();
	}

	private String textoEndereco(String meuId, boolean souAnfitriao) {
		ControladorSala.ConexaoApresentacao conexao = controlador.conexao();
		if (souAnfitriao && conexao.servidorAtivo()) {
			StringBuilder sb = new StringBuilder("Anfitrião ouvindo em ");
			for (int i = 0; i < conexao.enderecosLocais().size(); i++) {
				if (i > 0) {
					sb.append(", ");
				}
				sb.append(conexao.enderecosLocais().get(i)).append(':').append(conexao.portaLocal());
			}
			if (conexao.enderecoPublico() != null) {
				sb.append(" | Endereço público: ").append(conexao.enderecoPublico());
			}
			return sb.toString();
		}
		if (conexao.hostCliente() != null) {
			String endereco = conexao.hostCliente().startsWith("http") || conexao.hostCliente().startsWith("ws")
					? conexao.hostCliente()
					: conexao.hostCliente() + ":" + conexao.portaCliente();
			return "Conectado ao anfitrião em " + endereco + (meuId == null ? "" : " (" + meuId + ")");
		}
		return "";
	}

	private boolean podeIniciar(SalaSnapshot snapshot) {
		if (snapshot.estado() != Sala.Estado.AGUARDANDO) {
			return false;
		}
		int quantidade = snapshot.participantes().size();
		if (quantidade < snapshot.limiteMinimo() || quantidade > snapshot.limiteMaximo()) {
			return false;
		}
		return snapshot.participantes().stream().allMatch(p -> p.conectado() && p.pronto());
	}

	private void atualizarPartida(ModeloPartida payload) {
		if (payload == null) {
			return;
		}
		partidaIniciada = true;
		SalaSnapshot sala = controlador.salaAtual() == null ? null : controlador.salaAtual().snapshot();
		if (sala != null) {
			atualizarSala(sala);
		}
		prontoButton.setEnabled(false);
		iniciarButton.setEnabled(false);
		reconectarButton.setVisible(controlador.meuId() != null && !controlador.clienteConectado());
		if (payload.decisaoPendente() != null) {
			var decisao = payload.decisaoPendente();
			String complemento = decisao.opcoes().isEmpty() ? ""
					: " Opções: " + String.join(", ", decisao.opcoes());
			decisaoLabel.setText("Sua decisão pendente: "
					+ (decisao.descricao().isBlank() ? "decisão pendente" : decisao.descricao())
					+ "." + complemento);
		} else if (payload.aguardandoJogador() != null && !payload.aguardandoJogador().isBlank()) {
			decisaoLabel.setText("Partida aguardando decisão de " + payload.aguardandoJogador()
					+ " (sem avançar automaticamente).");
		} else {
			decisaoLabel.setText("Partida iniciada — estado autorizado recebido.");
		}
		atualizarPreparacao(payload.preparacao());
		atualizarStatus("Partida em andamento.", corOk);
	}

	private void atualizarPreparacao(PreparacaoApresentacao preparacao) {
		if (preparacao == null || !preparacao.presente()) {
			return;
		}
		preparacaoRevelada = preparacao.revelada();
		preparacaoPanel.setVisible(true);
		preparacaoPrivadaArea.setText(textoPreparacaoPrivada(preparacao.privada(), preparacaoRevelada));
		preparacaoPublicaArea.setText(textoPreparacaoPublica(preparacao.publica()));
		if (!preparacaoRevelada && preparacao.privada().getObject("decisaoPendente").isPresent()) {
			decisaoLabel.setText("Escolha secreta pendente: use a aba Barco na tela Jogo.");
		}
	}

	private String textoPreparacaoPrivada(ObjetoApresentacao privada, boolean revelada) {
		StringBuilder texto = new StringBuilder("Privado — ");
		ObjetoApresentacao capitao = privada.getObject("capitao").orElse(null);
		if (capitao != null) {
			texto.append("capitão ").append(capitao.getString("nome").orElse("?"))
					.append(" (").append(capitao.getString("portoOrigem").orElse("?")).append(")");
			ObjetoApresentacao pericias = capitao.getObject("pericias").orElse(null);
			if (pericias != null) {
				texto.append(" | N").append(numero(pericias, "navegacao"))
						.append(" R").append(numero(pericias, "rastrear"))
						.append(" L").append(numero(pericias, "lideranca"))
						.append(" I").append(numero(pericias, "influencia"));
			}
		}
		ObjetoApresentacao navio = privada.getObject("navio").orElse(null);
		if (navio != null) {
			texto.append("\nEmbarcação: ").append(navio.getString("tipoRotulo")
					.orElse(navio.getString("tipo").orElse("?")));
			if (revelada) {
				texto.append(" | tripulação ").append(numero(navio, "tripulacao"))
						.append(" | casco ").append(numero(navio, "rigidez"))
						.append(" | carga ").append(numero(navio, "carga"))
						.append(" | canhões ").append(numero(navio, "canhoes"));
			} else {
				texto.append(" (escolha secreta registrada)");
			}
		} else if (!revelada) {
			texto.append("\nEscolha sua embarcação em segredo na aba Barco da tela Jogo.");
		}
		if (revelada) {
			texto.append("\nOuro: ").append(numero(privada, "ouro"))
					.append(" | Cartas de glória: ")
					.append(privada.getArray("cartasGloria").map(ListaApresentacao::size).orElse(0));
		}
		return texto.toString();
	}

	private String textoPreparacaoPublica(ObjetoApresentacao publica) {
		StringBuilder texto = new StringBuilder();
		texto.append("Mesa: ").append(publica.getArray("zonas").map(ListaApresentacao::size).orElse(0))
				.append(" zonas, ").append(publica.getArray("portos").map(ListaApresentacao::size).orElse(0))
				.append(" portos | missões reveladas: ")
				.append(publica.getArray("missoesReveladas").map(ListaApresentacao::size).orElse(0));
		boolean revelada = publica.getBoolean("revelada").orElse(false);
		if (!revelada) {
			List<String> aguardando = new ArrayList<>();
			publica.getArray("aguardandoEscolha").ifPresent(array -> array.values()
					.forEach(valor -> aguardando.add(String.valueOf(valor.toJavaObject()))));
			texto.append("\nEscolha secreta em andamento; aguardando: ")
					.append(aguardando.isEmpty() ? "todos confirmaram" : String.join(", ", aguardando));
		} else {
			texto.append("\nRevelação simultânea concluída. Primeiro jogador: ")
					.append(publica.getString("primeiroJogador").orElse("?"));
			ObjetoApresentacao capitaes = publica.getObject("capitaes").orElse(ObjetoApresentacao.empty());
			ObjetoApresentacao navios = publica.getObject("navios").orElse(ObjetoApresentacao.empty());
			for (String jogador : capitaes.keys()) {
				ObjetoApresentacao capitao = capitaes.getObject(jogador).orElse(ObjetoApresentacao.empty());
				ObjetoApresentacao navio = navios.getObject(jogador).orElse(ObjetoApresentacao.empty());
				texto.append("\n").append(jogador).append(": ")
						.append(capitao.getString("nome").orElse("?"))
						.append(" — ").append(navio.getString("tipoRotulo").orElse("?"));
			}
		}
		ObjetoApresentacao gloria = publica.getObject("gloriaPublica").orElse(ObjetoApresentacao.empty());
		texto.append("\nGlória pública: ");
		if (gloria.isEmpty()) {
			texto.append("0");
		} else {
			List<String> partes = new ArrayList<>();
			for (String jogador : gloria.keys()) {
				partes.add(jogador + "=" + numero(gloria, jogador));
			}
			texto.append(String.join(", ", partes));
		}
		return texto.toString();
	}

	private static String numero(ObjetoApresentacao objeto, String chave) {
		return objeto.getNumber(chave)
				.map(valor -> valor.stripTrailingZeros().toPlainString())
				.orElse("?");
	}

	private void mostrarErroServidor(ErroJogo erro) {
		String mensagem = erro == null || erro.mensagem().isBlank() ? "Erro do servidor" : erro.mensagem();
		String codigo = erro == null ? "" : erro.codigo();
		mostrarErro("Erro do servidor: " + mensagem + (codigo.isBlank() ? "" : " [" + codigo + "]"));
	}

	private void atualizarBotoesAcesso() {
		boolean bloqueado = operacaoEmAndamento || lobbyPanel.isVisible() || controlador.ativa();
		criarButton.setEnabled(!bloqueado);
		entrarButton.setEnabled(!bloqueado);
		atualizarPublicacaoUi();
	}

	private void atualizarPublicacaoUi() {
		ControladorSala.ConexaoApresentacao conexao = controlador.conexao();
		boolean anfitriaoAtivo = controlador.anfitriao() && conexao.servidorAtivo();
		publicacaoPanel.setVisible(anfitriaoAtivo);
		if (!anfitriaoAtivo) {
			enderecoPublicoField.setText("");
			publicarButton.setText("Publicar para internet");
			copiarConviteButton.setEnabled(false);
			return;
		}
		if (!conexao.publicacaoHabilitada()) {
			enderecoPublicoField.setText("");
			publicarButton.setText("Instalar plugin-zrok");
			publicarButton.setEnabled(false);
			copiarConviteButton.setEnabled(false);
			avisoPublicacao.setText("Para publicar para internet, instale o plugin-zrok.");
			return;
		}
		avisoPublicacao.setText(
				"<html><small>Aviso: o endereço público fica acessível na internet (tráfego cifrado HTTPS/WSS "
						+ "pelo zrok). Mantenha o app e a publicação ativos; qualquer pessoa com o endereço "
						+ "(e a senha) pode tentar entrar.</small></html>");
		String endereco = conexao.enderecoPublico();
		enderecoPublicoField.setText(endereco == null ? "" : endereco);
		copiarConviteButton.setEnabled(endereco != null && !operacaoEmAndamento);
		String estado = conexao.estadoPublicacao();
		if ("PUBLICANDO".equals(estado)) {
			publicarButton.setText("Publicando...");
			publicarButton.setEnabled(false);
		} else if ("PUBLICADO".equals(estado)) {
			publicarButton.setText("Parar publicação");
			publicarButton.setEnabled(!operacaoEmAndamento);
		} else {
			publicarButton.setText("Publicar para internet");
			publicarButton.setEnabled(!operacaoEmAndamento && controlador.ativa());
		}
	}

	private void acaoCriarSala() {
		String nomeSala = nomeSalaField.getText() == null ? "" : nomeSalaField.getText().trim();
		String nomeAnfitriao = nomeAnfitriaoField.getText() == null ? "" : nomeAnfitriaoField.getText().trim();
		if (nomeSala.isEmpty() || nomeAnfitriao.isEmpty()) {
			mostrarErro("Informe o nome da sala e o nome do capitão anfitrião.");
			return;
		}
		Integer porta = lerPorta(portaField.getText());
		if (porta == null) {
			mostrarErro("Porta inválida: informe um número entre 1 e 65535.");
			return;
		}
		int jogadoresTeste;
		try {
			jogadoresTeste = quantidadeJogadoresTeste.get();
		} catch (IllegalArgumentException e) {
			mostrarErro(e.getMessage());
			return;
		}
		if (jogadoresTeste < 0 || jogadoresTeste > 4
				|| jogadoresTeste + 1 > configuracao.limiteMaximo()) {
			mostrarErro("Quantidade de jogadores de teste inválida para o limite da sala (0 a 4).");
			return;
		}
		String senha = lerSenha(senhaCriarField);
		executarAssincrono("Criando sala e conectando cliente local...", () -> {
			ControladorSala.Hospedagem hospedada = controlador.hospedar(nomeSala, nomeAnfitriao, porta,
					jogadoresTeste, modoCapitaes.get(), Boolean.TRUE.equals(cardDrafting.get()),
					metaGloria.get(), Boolean.TRUE.equals(rebaralharEventos.get()), senha);
			return "Sala '" + hospedada.nomeSala() + "' criada em " + hospedada.textoEnderecos()
					+ " — aguardando jogadores (intervalo "
					+ (hospedada.intervaloConfirmado() ? "confirmado" : "provisório a confirmar") + ": "
					+ hospedada.limiteMinimo() + "–" + hospedada.limiteMaximo() + ")."
					+ (jogadoresTeste > 0 ? " Modo teste ativo: " + jogadoresTeste
							+ " jogador(es) automático(s)." : "");
		}, () -> {
			senhaSalaAtual = senha;
			atualizarPublicacaoUi();
		});
	}

	private void acaoEntrar() {
		String host = hostField.getText() == null ? "" : hostField.getText().trim();
		String nome = nomeConvidadoField.getText() == null ? "" : nomeConvidadoField.getText().trim();
		if (host.isEmpty() || nome.isEmpty()) {
			mostrarErro("Informe o IP/endereço do anfitrião e seu nome de capitão.");
			return;
		}
		Integer porta = lerPorta(portaEntrarField.getText());
		if (host.contains("://")) {
			ControladorSala.ConviteApresentacao convite = controlador.converterConvite(host);
			if (convite != null) {
				porta = convite.porta();
				if (convite.url() != null) {
					host = convite.url();
				}
			}
		}
		if (porta == null) {
			mostrarErro("Porta inválida: informe um número entre 1 e 65535.");
			return;
		}
		String senha = lerSenha(senhaEntrarField);
		String endereco = host.contains("://") ? host : host + ":" + porta;
		final String hostFinal = host;
		final int portaFinal = porta;
		executarAssincrono("Conectando ao anfitrião " + endereco + "...", () -> {
			controlador.entrar(hostFinal, portaFinal, nome, senha);
			return null;
		});
	}

	private void acaoPublicar() {
		if ("PUBLICADO".equals(controlador.estadoPublicacao())) {
			executarAssincrono("Parando publicação...", () -> {
				controlador.pararPublicacao();
				return "Publicação para internet parada.";
			}, this::atualizarPublicacaoUi);
			return;
		}
		publicarComToken(null);
	}

	private void publicarComToken(String tokenZrok) {
		if (tokenZrok != null) {
			executarAssincrono("Habilitando zrok e publicando sala para internet...", () -> {
				ControladorSala.EnderecoPublicoApresentacao endereco = controlador.publicarSala(tokenZrok);
				return "Sala publicada em " + endereco.texto()
						+ " — use 'Copiar convite' e envie aos convidados.";
			}, this::atualizarPublicacaoUi);
			return;
		}
		executarAssincrono("Publicando sala para internet...", () -> {
			try {
				ControladorSala.EnderecoPublicoApresentacao endereco = controlador.publicarSala();
				return "Sala publicada em " + endereco.texto()
						+ " — use 'Copiar convite' e envie aos convidados.";
			} catch (Exception e) {
				if (controlador.requerTokenZrok(e)) {
					String mensagem = detalheErro(e);
					SwingUtilities.invokeLater(() -> solicitarTokenZrok(mensagem));
					return null;
				}
				throw e;
			}
		}, this::atualizarPublicacaoUi);
	}

	private void solicitarTokenZrok(String motivo) {
		String informado = (String) JOptionPane.showInputDialog(this,
				"O zrok precisa ser habilitado uma única vez nesta máquina.\n"
						+ "Crie uma conta gratuita em https://zrok.io, gere o token e cole-o abaixo.\n\n"
						+ motivo,
				"Habilitar zrok", JOptionPane.QUESTION_MESSAGE, null, null, "");
		if (informado != null && !informado.isBlank()) {
			publicarComToken(informado.trim());
		} else {
			mostrarErro(motivo);
		}
	}

	private void acaoCopiarConvite() {
		String texto = textoConviteAtual();
		if (texto == null) {
			mostrarErro("Publique a sala antes de copiar o convite.");
			return;
		}
		try {
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(texto), null);
			atualizarStatus("Convite copiado para a área de transferência.", corOk);
		} catch (RuntimeException e) {
			mostrarErro("Não foi possível copiar o convite: " + e.getMessage());
		}
	}

	private void acaoColarConvite() {
		String texto;
		try {
			Object dados = Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
			texto = dados instanceof String s ? s : null;
		} catch (Exception e) {
			mostrarErro("Não foi possível ler a área de transferência: " + e.getMessage());
			return;
		}
		if (!aplicarConvite(texto)) {
			mostrarErro("A área de transferência não contém um convite de sala válido (host:porta).");
		}
	}

	boolean aplicarConvite(String texto) {
		ControladorSala.ConviteApresentacao valor = controlador.converterConvite(texto);
		if (valor == null) {
			return false;
		}
		String endereco = valor.url() != null ? valor.url() : valor.host();
		hostField.setText(endereco);
		portaEntrarField.setText(String.valueOf(valor.porta()));
		senhaEntrarField.setText(valor.senha() == null ? "" : valor.senha());
		atualizarStatus("Convite preenchido: " + (valor.url() != null ? valor.url()
				: valor.host() + ":" + valor.porta()), corNormal);
		return true;
	}

	String textoConviteAtual() {
		return controlador.formatarConviteAtual(senhaSalaAtual);
	}

	private static String lerSenha(JPasswordField campo) {
		char[] valor = campo.getPassword();
		try {
			String texto = new String(valor).trim();
			return texto.isEmpty() ? null : texto;
		} finally {
			Arrays.fill(valor, '\0');
		}
	}

	private static String detalheErro(Throwable e) {
		return e.getMessage() == null || e.getMessage().isBlank()
				? e.getClass().getSimpleName()
				: e.getMessage();
	}

	private void acaoPronto() {
		boolean alvo = true;
		if (ultimaSala != null && controlador.meuId() != null) {
			SalaSnapshot.Participante eu = ultimaSala.participante(controlador.meuId());
			if (eu != null) {
				alvo = !eu.pronto();
			}
		}
		final boolean novoPronto = alvo;
		final boolean convidado = souConvidado();
		executarAssincrono("Enviando prontidão...", () -> {
			controlador.marcarPronto(novoPronto);
			return null;
		}, () -> {
			if (convidado && novoPronto) {
				irParaTelaJogo();
			}
		});
	}

	private void acaoIniciar() {
		executarAssincrono("Solicitando início da partida ao servidor...", () -> {
			controlador.iniciarPartida();
			return null;
		}, this::irParaTelaJogo);
	}

	private void acaoReconectar() {
		executarAssincrono("Reconectando com a mesma identidade...", () -> {
			controlador.reconectar();
			return null;
		});
	}

	private void acaoSair() {
		executarAssincrono("Saindo da sala...", () -> {
			controlador.sair();
			SwingUtilities.invokeLater(this::limparSala);
			return "Fora da sala.";
		});
	}

	private void limparSala() {
		try {
			controlador.pararPublicacao();
		} catch (Exception e) {
			mostrarErro("Falha ao parar publicação: " + detalheErro(e));
		}
		senhaSalaAtual = null;
		ultimaSala = null;
		partidaIniciada = false;
		preparacaoRevelada = false;
		modeloParticipantes.clear();
		lobbyPanel.setVisible(false);
		preparacaoPanel.setVisible(false);
		preparacaoPrivadaArea.setText("");
		preparacaoPublicaArea.setText("");
		reconectarButton.setVisible(false);
		prontoButton.setEnabled(false);
		iniciarButton.setEnabled(false);
		enderecoLabel.setText("");
		enderecoPublicoField.setText("");
		decisaoLabel.setText("");
		atualizarBotoesAcesso();
		controlador.limparAtualizacaoSala();
	}

	private void executarAssincrono(String descricao, AcaoRede acao) {
		executarAssincrono(descricao, acao, null);
	}

	private void executarAssincrono(String descricao, AcaoRede acao, Runnable aoConcluir) {
		operacaoEmAndamento = true;
		atualizarBotoesAcesso();
		atualizarStatus(descricao, corNormal);
		Thread.ofVirtual().name("mermar-sala-ui").start(() -> {
			try {
				String mensagem = acao.executar();
				SwingUtilities.invokeLater(() -> {
					operacaoEmAndamento = false;
					if (mensagem != null) {
						atualizarStatus(mensagem, corOk);
					}
					atualizarBotoesAcesso();
					if (aoConcluir != null) {
						aoConcluir.run();
					}
				});
			} catch (Throwable e) {
				String mensagem = detalheErro(e);
				SwingUtilities.invokeLater(() -> {
					operacaoEmAndamento = false;
					mostrarErro(mensagem);
					atualizarBotoesAcesso();
				});
			}
		});
	}

	private boolean souConvidado() {
		String meuId = controlador.meuId();
		if (meuId == null || meuId.isBlank() || ultimaSala == null) {
			return false;
		}
		return !meuId.equals(ultimaSala.anfitriaoId());
	}

	void definirAoIrParaTelaJogo(Runnable aoIrParaTelaJogo) {
		this.aoIrParaTelaJogo = aoIrParaTelaJogo == null ? () -> {
		} : aoIrParaTelaJogo;
	}

	private void irParaTelaJogo() {
		aoIrParaTelaJogo.run();
	}

	private Integer lerPorta(String texto) {
		if (texto == null || texto.isBlank()) {
			return null;
		}
		try {
			int porta = Integer.parseInt(texto.trim());
			return porta >= 1 && porta <= 65535 ? porta : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private void atualizarStatus(String texto, Color cor) {
		String mensagem = texto == null ? "" : texto;
		statusArea.setText(mensagem);
		statusArea.setForeground(cor);
		statusArea.setToolTipText(mensagem);
		if (cor != null && cor.equals(corErro)) {
			notificador.erro(mensagem);
		}
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	private void mostrarErro(String texto) {
		atualizarStatus(texto, corErro);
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

	private static final class LinhaCartoes extends JPanel {

		private static final long serialVersionUID = 1L;

		LinhaCartoes() {
			super(new FlowLayout(FlowLayout.CENTER, 10, 0));
			setOpaque(false);
			setAlignmentX(Component.CENTER_ALIGNMENT);
		}

		@Override
		public Dimension getMaximumSize() {
			Dimension dimensao = getPreferredSize();
			return new Dimension(Integer.MAX_VALUE, dimensao.height);
		}
	}

	static final class CartaoSala extends JPanel {

		private static final long serialVersionUID = 1L;

		CartaoSala(String titulo) {
			setOpaque(false);
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setAlignmentX(Component.CENTER_ALIGNMENT);
			setAlignmentY(Component.TOP_ALIGNMENT);
			setBorder(new BordaSecao(titulo));
		}

		@Override
		public Dimension getPreferredSize() {
			Dimension dimensao = super.getPreferredSize();
			dimensao.width = LARGURA_CARTAO;
			return dimensao;
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(LARGURA_CARTAO, getPreferredSize().height);
		}

		@Override
		public Dimension getMinimumSize() {
			return new Dimension(LARGURA_CARTAO, 0);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				if (getWidth() > 0 && getHeight() > 0) {
					EstiloComercioPorto.pintarCartaoEscuro(g2, getWidth(), getHeight(), false);
				}
			} finally {
				g2.dispose();
			}
		}
	}

	private static final class BordaSecao extends TitledBorder {

		private static final long serialVersionUID = 1L;

		BordaSecao(String titulo) {
			super(null, titulo, TitledBorder.LEFT, TitledBorder.TOP,
					EstiloComercioPorto.fonte(Font.BOLD, 14f), EstiloComercioPorto.OURO_CLARO);
		}

		@Override
		public Insets getBorderInsets(Component c) {
			return new Insets(32, 16, 14, 16);
		}

		@Override
		public Insets getBorderInsets(Component c, Insets insets) {
			insets.set(32, 16, 14, 16);
			return insets;
		}

		@Override
		public void paintBorder(Component c, Graphics g, int x, int y, int largura, int altura) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				g2.setFont(getTitleFont());
				g2.setColor(getTitleColor());
				g2.drawString(getTitle(), x + 16, y + 23);
			} finally {
				g2.dispose();
			}
		}
	}
}
