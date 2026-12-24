package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.ModoCapitaes;
import com.dsg.nexusmod.mermar.dominio.Sala;
import com.dsg.nexusmod.mermar.dominio.SalaSnapshot;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ClientePartida;
import com.dsg.nexusmod.mermar.rede.ConfiguracaoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.SalaHospedada;
import com.dsg.nexusmod.mermar.rede.ServidorPartida;
import com.dsg.nexusmod.mermar.rede.SessaoRede;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

/**
 * Painel de sala em rede local: criar/entrar, lista de participantes,
 * prontidão, início validado pelo servidor, reconexão e exibição clara de
 * falhas. Ações de rede rodam fora da EDT; atualizações chegam pelo
 * {@link BarramentoRede}.
 */
final class SalaPanel extends JPanel implements BarramentoRede.Ouvinte {

	private static final long serialVersionUID = 1L;

	@FunctionalInterface
	private interface AcaoRede {
		String executar() throws Exception;
	}

	private final SessaoRede sessao;
	private final ConfiguracaoRede configuracao;
	private final Runnable aoLimparCache;
	private final Supplier<ModoCapitaes> modoCapitaes;
	private final Supplier<Integer> quantidadeJogadoresTeste;
	private final Supplier<Boolean> cardDrafting;

	private final JTextField nomeSalaField = new JTextField("Sala Mermar");
	private final JTextField nomeAnfitriaoField = new JTextField();
	private final JTextField portaField = new JTextField();
	private final JTextField hostField = new JTextField();
	private final JTextField portaEntrarField = new JTextField();
	private final JTextField nomeConvidadoField = new JTextField();

	private final JButton criarButton = new JButton("Criar sala e aguardar");
	private final JButton entrarButton = new JButton("Entrar na sala");
	private final JButton prontoButton = new JButton("Estou pronto");
	private final JButton iniciarButton = new JButton("Iniciar partida");
	private final JButton reconectarButton = new JButton("Reconectar");
	private final JButton sairButton = new JButton("Sair da sala");

	private final DefaultListModel<SalaSnapshot.Participante> modeloParticipantes = new DefaultListModel<>();
	private final JList<SalaSnapshot.Participante> listaParticipantes = new JList<>(modeloParticipantes);
	private final JPanel lobbyPanel = new JPanel();
	private final JLabel tituloLobbyLabel = new JLabel("Sala");
	private final JLabel limiteLabel = new JLabel();
	private final JLabel enderecoLabel = new JLabel();
	private final JLabel decisaoLabel = new JLabel();
	private final JTextArea statusArea = new JTextArea(3, 26);
	private final JPanel preparacaoPanel = new JPanel();
	private final JTextArea preparacaoPrivadaArea = new JTextArea(4, 26);
	private final JTextArea preparacaoPublicaArea = new JTextArea(3, 26);

	private final Color corNormal;
	private final Color corErro = new Color(0xD9534F);
	private final Color corOk = new Color(0x4DA36A);

	private boolean registrado;
	private boolean operacaoEmAndamento;
	private SalaSnapshot ultimaSala;
	private boolean partidaIniciada;
	private boolean preparacaoRevelada;
	private Runnable aoIrParaTelaJogo = () -> {
	};

	SalaPanel(SessaoRede sessao) {
		this(sessao, () -> {
		});
	}

	SalaPanel(SessaoRede sessao, Runnable aoLimparCache) {
		this(sessao, aoLimparCache, () -> ModoCapitaes.SORTEIO_DIRETO);
	}

	SalaPanel(SessaoRede sessao, Runnable aoLimparCache, Supplier<ModoCapitaes> modoCapitaes) {
		this(sessao, aoLimparCache, modoCapitaes, () -> 0);
	}

	SalaPanel(SessaoRede sessao, Runnable aoLimparCache, Supplier<ModoCapitaes> modoCapitaes,
			Supplier<Integer> quantidadeJogadoresTeste) {
		this(sessao, aoLimparCache, modoCapitaes, quantidadeJogadoresTeste, () -> false);
	}

	SalaPanel(SessaoRede sessao, Runnable aoLimparCache, Supplier<ModoCapitaes> modoCapitaes,
			Supplier<Integer> quantidadeJogadoresTeste, Supplier<Boolean> cardDrafting) {
		this.sessao = Objects.requireNonNull(sessao, "sessão de rede é obrigatória");
		this.configuracao = sessao.configuracao();
		this.aoLimparCache = aoLimparCache == null ? () -> {
		} : aoLimparCache;
		this.modoCapitaes = modoCapitaes == null ? () -> ModoCapitaes.SORTEIO_DIRETO : modoCapitaes;
		this.quantidadeJogadoresTeste = quantidadeJogadoresTeste == null ? () -> 0 : quantidadeJogadoresTeste;
		this.cardDrafting = cardDrafting == null ? () -> false : cardDrafting;
		portaField.setText(String.valueOf(configuracao.portaPadrao()));
		portaEntrarField.setText(String.valueOf(configuracao.portaPadrao()));

		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JLabel titulo = new JLabel("Sala em rede local");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, titulo.getFont().getSize2D() + 2f));
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(titulo);
		add(Box.createVerticalStrut(4));
		JLabel avisoIntervalo = new JLabel("Intervalo de jogadores provisório (seção 19 das regras)");
		avisoIntervalo.setFont(avisoIntervalo.getFont().deriveFont(avisoIntervalo.getFont().getSize2D() - 2f));
		avisoIntervalo.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(avisoIntervalo);
		add(Box.createVerticalStrut(8));

		add(criarSecaoCriar());
		add(Box.createVerticalStrut(6));
		add(criarSecaoEntrar());
		add(Box.createVerticalStrut(6));
		add(criarSecaoLobby());
		add(Box.createVerticalStrut(6));

		statusArea.setEditable(false);
		statusArea.setLineWrap(true);
		statusArea.setWrapStyleWord(true);
		statusArea.setOpaque(false);
		statusArea.setBorder(null);
		statusArea.setAlignmentX(Component.LEFT_ALIGNMENT);
		corNormal = statusArea.getForeground();
		add(statusArea);
		add(Box.createVerticalGlue());

		listaParticipantes.setCellRenderer(criarRenderer());
		listaParticipantes.setVisibleRowCount(5);

		criarButton.addActionListener(evento -> acaoCriarSala());
		entrarButton.addActionListener(evento -> acaoEntrar());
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

	private JPanel criarSecaoCriar() {
		JPanel secao = new JPanel();
		secao.setLayout(new BoxLayout(secao, BoxLayout.Y_AXIS));
		secao.setBorder(BorderFactory.createTitledBorder("Criar sala (anfitrião)"));
		secao.setAlignmentX(Component.LEFT_ALIGNMENT);
		adicionarCampo(secao, "Nome da sala", nomeSalaField);
		adicionarCampo(secao, "Seu nome de capitão", nomeAnfitriaoField);
		adicionarCampo(secao, "Porta", portaField);
		criarButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		secao.add(criarButton);
		return secao;
	}

	private JPanel criarSecaoEntrar() {
		JPanel secao = new JPanel();
		secao.setLayout(new BoxLayout(secao, BoxLayout.Y_AXIS));
		secao.setBorder(BorderFactory.createTitledBorder("Entrar em sala (convidado)"));
		secao.setAlignmentX(Component.LEFT_ALIGNMENT);
		adicionarCampo(secao, "IP/endereço do anfitrião", hostField);
		adicionarCampo(secao, "Porta", portaEntrarField);
		adicionarCampo(secao, "Seu nome de capitão", nomeConvidadoField);
		entrarButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		secao.add(entrarButton);
		return secao;
	}

	private JPanel criarSecaoLobby() {
		lobbyPanel.setLayout(new BoxLayout(lobbyPanel, BoxLayout.Y_AXIS));
		lobbyPanel.setBorder(BorderFactory.createTitledBorder("Sala"));
		lobbyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

		tituloLobbyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		limiteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		enderecoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		decisaoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		lobbyPanel.add(tituloLobbyLabel);
		lobbyPanel.add(limiteLabel);
		lobbyPanel.add(enderecoLabel);

		JScrollPane rolagem = new JScrollPane(listaParticipantes);
		rolagem.setPreferredSize(new Dimension(300, 130));
		rolagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
		rolagem.setAlignmentX(Component.LEFT_ALIGNMENT);
		lobbyPanel.add(rolagem);
		lobbyPanel.add(Box.createVerticalStrut(4));
		lobbyPanel.add(decisaoLabel);
		lobbyPanel.add(Box.createVerticalStrut(4));
		lobbyPanel.add(criarSecaoPreparacao());
		lobbyPanel.add(Box.createVerticalStrut(4));

		JPanel botoes = new JPanel(new GridLayout(0, 2, 4, 4));
		botoes.setAlignmentX(Component.LEFT_ALIGNMENT);
		botoes.add(prontoButton);
		botoes.add(iniciarButton);
		botoes.add(reconectarButton);
		botoes.add(sairButton);
		lobbyPanel.add(botoes);
		return lobbyPanel;
	}

	private JPanel criarSecaoPreparacao() {
		preparacaoPanel.setLayout(new BoxLayout(preparacaoPanel, BoxLayout.Y_AXIS));
		preparacaoPanel.setBorder(BorderFactory.createTitledBorder("Preparação"));
		preparacaoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		for (JTextArea area : List.of(preparacaoPrivadaArea, preparacaoPublicaArea)) {
			area.setEditable(false);
			area.setLineWrap(true);
			area.setWrapStyleWord(true);
			area.setOpaque(false);
			area.setBorder(null);
			area.setAlignmentX(Component.LEFT_ALIGNMENT);
			area.setFont(area.getFont().deriveFont(area.getFont().getSize2D() - 1f));
			preparacaoPanel.add(area);
		}
		preparacaoPanel.setVisible(false);
		return preparacaoPanel;
	}

	private void adicionarCampo(JPanel pai, String rotulo, JTextField campo) {
		JLabel label = new JLabel(rotulo);
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		campo.setAlignmentX(Component.LEFT_ALIGNMENT);
		campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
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

	void aplicarEstadoCache(MermarEstadoJogo estado) {
		if (estado == null) {
			return;
		}
		BarramentoRede.EstadoConexao conexao = estado.ultimoEstadoConexao();
		String detalhe = estado.ultimoDetalheConexao();
		if (conexao != null) {
			aoMudarEstado(conexao, detalhe);
		}
		JsonObject sala = estado.ultimoEstadoSala();
		if (sala != null) {
			aoReceber(new Envelope(TipoMensagem.ESTADO_SALA, "", "", 0, sala));
		}
		JsonObject partida = estado.ultimoEstadoPartida();
		if (partida != null) {
			aoReceber(new Envelope(TipoMensagem.ESTADO_PARTIDA, "", "", 0, partida));
		}
		if (conexao != null && conexao != BarramentoRede.EstadoConexao.CONECTADO) {
			aoMudarEstado(conexao, detalhe);
		}
	}

	boolean ouvindo() {
		return registrado;
	}

	boolean lobbyVisivel() {
		return lobbyPanel.isVisible();
	}

	String tituloLobby() {
		return tituloLobbyLabel.getText();
	}

	void iniciar() {
		if (registrado) {
			return;
		}
		sessao.barramento().adicionarOuvinte(this);
		registrado = true;
		atualizarBotoesAcesso();
	}

	void parar() {
		if (registrado) {
			sessao.barramento().removerOuvinte(this);
			registrado = false;
		}
	}

	@Override
	public void aoReceber(Envelope envelope) {
		try {
			switch (envelope.tipo()) {
			case ESTADO_SALA -> atualizarSala(SalaSnapshot.deJson(envelope.payload()));
			case ESTADO_PARTIDA -> atualizarPartida(envelope.payload());
			case ERRO -> mostrarErroServidor(envelope.payload());
			default -> {
			}
			}
		} catch (RuntimeException e) {
			mostrarErro("Resposta do servidor inválida: " + e.getMessage());
		}
	}

	@Override
	public void aoMudarEstado(BarramentoRede.EstadoConexao estado, String detalhe) {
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
			ClientePartida cliente = sessao.cliente();
			boolean podeReconectar = cliente != null && cliente.idJogador() != null && !cliente.estaFechado();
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

		ClientePartida cliente = sessao.cliente();
		String meuId = cliente == null ? null : cliente.idJogador();
		SalaSnapshot.Participante eu = meuId == null ? null : snapshot.participante(meuId);
		boolean souAnfitriao = meuId != null && meuId.equals(snapshot.anfitriaoId());
		enderecoLabel.setText(textoEndereco(meuId, souAnfitriao, cliente));

		prontoButton.setVisible(!iniciada);
		prontoButton.setEnabled(!iniciada && eu != null && eu.conectado());
		prontoButton.setText(eu != null && eu.pronto() ? "Cancelar pronto" : "Estou pronto");
		iniciarButton.setVisible(souAnfitriao && !iniciada);
		iniciarButton.setEnabled(souAnfitriao && !iniciada && podeIniciar(snapshot));
		iniciarButton.setToolTipText(
				"Requer todos os participantes conectados e prontos, dentro do intervalo configurado (provisório a confirmar)");
		reconectarButton.setVisible(cliente != null && cliente.idJogador() != null && !cliente.conectado());
		reconectarButton.setEnabled(cliente != null && !cliente.conectado());
		if (!iniciada) {
			partidaIniciada = false;
			decisaoLabel.setText("");
		} else if (!partidaIniciada) {
			decisaoLabel.setText("Partida iniciada; aguardando estado da partida...");
		}
		atualizarBotoesAcesso();
	}

	private String textoEndereco(String meuId, boolean souAnfitriao, ClientePartida cliente) {
		if (souAnfitriao && sessao.servidor() != null) {
			ServidorPartida servidor = sessao.servidor();
			List<String> enderecos = new ArrayList<>(servidor.enderecosLocais());
			if (!enderecos.contains("127.0.0.1")) {
				enderecos.add("127.0.0.1");
			}
			StringBuilder sb = new StringBuilder("Anfitrião ouvindo em ");
			for (int i = 0; i < enderecos.size(); i++) {
				if (i > 0) {
					sb.append(", ");
				}
				sb.append(enderecos.get(i)).append(':').append(servidor.portaLocal());
			}
			return sb.toString();
		}
		if (cliente != null) {
			return "Conectado ao anfitrião em " + cliente.host() + ":" + cliente.porta()
					+ (meuId == null ? "" : " (" + meuId + ")");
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

	private void atualizarPartida(JsonObject payload) {
		partidaIniciada = true;
		payload.getObject("sala").ifPresent(json -> atualizarSala(SalaSnapshot.deJson(json)));
		prontoButton.setEnabled(false);
		iniciarButton.setEnabled(false);
		reconectarButton.setVisible(sessao.cliente() != null && !sessao.cliente().conectado());
		if (payload.getObject("decisaoPendente").isPresent()) {
			JsonObject decisao = payload.getObject("decisaoPendente").get();
			String descricao = decisao.getString("descricao").orElse("decisão pendente");
			List<String> opcoes = new ArrayList<>();
			decisao.getArray("opcoes").ifPresent(array -> array.values()
					.forEach(valor -> opcoes.add(String.valueOf(valor.toJavaObject()))));
			String complemento = opcoes.isEmpty() ? "" : " Opções: " + String.join(", ", opcoes);
			decisaoLabel.setText("Sua decisão pendente: " + descricao + "." + complemento);
		} else if (payload.getString("aguardandoJogador").isPresent()) {
			String jogador = payload.getString("aguardandoJogador").orElse("?");
			decisaoLabel.setText("Partida aguardando decisão de " + jogador + " (sem avançar automaticamente).");
		} else {
			decisaoLabel.setText("Partida iniciada — estado autorizado recebido.");
		}
		payload.getObject("preparacao").ifPresent(this::atualizarPreparacao);
		atualizarStatus("Partida em andamento.", corOk);
	}

	private void atualizarPreparacao(JsonObject preparacao) {
		JsonObject publica = preparacao.getObject("publica").orElse(JsonObject.empty());
		JsonObject privada = preparacao.getObject("privada").orElse(JsonObject.empty());
		preparacaoRevelada = publica.getBoolean("revelada").orElse(false);
		preparacaoPanel.setVisible(true);
		preparacaoPrivadaArea.setText(textoPreparacaoPrivada(privada, preparacaoRevelada));
		preparacaoPublicaArea.setText(textoPreparacaoPublica(publica));
		if (!preparacaoRevelada && privada.getObject("decisaoPendente").isPresent()) {
			decisaoLabel.setText("Escolha secreta pendente: use a aba Barco na tela Jogo.");
		}
	}

	private String textoPreparacaoPrivada(JsonObject privada, boolean revelada) {
		StringBuilder texto = new StringBuilder("Privado — ");
		JsonObject capitao = privada.getObject("capitao").orElse(null);
		if (capitao != null) {
			texto.append("capitão ").append(capitao.getString("nome").orElse("?"))
					.append(" (").append(capitao.getString("portoOrigem").orElse("?")).append(")");
			JsonObject pericias = capitao.getObject("pericias").orElse(null);
			if (pericias != null) {
				texto.append(" | N").append(numero(pericias, "navegacao"))
						.append(" R").append(numero(pericias, "rastrear"))
						.append(" L").append(numero(pericias, "lideranca"))
						.append(" I").append(numero(pericias, "influencia"));
			}
		}
		JsonObject navio = privada.getObject("navio").orElse(null);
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
					.append(privada.getArray("cartasGloria").map(JsonArray::size).orElse(0));
		}
		return texto.toString();
	}

	private String textoPreparacaoPublica(JsonObject publica) {
		StringBuilder texto = new StringBuilder();
		texto.append("Mesa: ").append(publica.getArray("zonas").map(JsonArray::size).orElse(0))
				.append(" zonas, ").append(publica.getArray("portos").map(JsonArray::size).orElse(0))
				.append(" portos | missões reveladas: ")
				.append(publica.getArray("missoesReveladas").map(JsonArray::size).orElse(0));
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
			JsonObject capitaes = publica.getObject("capitaes").orElse(JsonObject.empty());
			JsonObject navios = publica.getObject("navios").orElse(JsonObject.empty());
			for (String jogador : capitaes.keys()) {
				JsonObject capitao = capitaes.getObject(jogador).orElse(JsonObject.empty());
				JsonObject navio = navios.getObject(jogador).orElse(JsonObject.empty());
				texto.append("\n").append(jogador).append(": ")
						.append(capitao.getString("nome").orElse("?"))
						.append(" — ").append(navio.getString("tipoRotulo").orElse("?"));
			}
		}
		JsonObject gloria = publica.getObject("gloriaPublica").orElse(JsonObject.empty());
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

	private static String numero(JsonObject objeto, String chave) {
		return objeto.getNumber(chave)
				.map(valor -> valor.stripTrailingZeros().toPlainString())
				.orElse("?");
	}

	private void mostrarErroServidor(JsonObject payload) {
		String mensagem = payload.getString("mensagem").orElse("Erro do servidor");
		String codigo = payload.getString("codigo").orElse("");
		mostrarErro("Erro do servidor: " + mensagem + (codigo.isBlank() ? "" : " [" + codigo + "]"));
	}

	private void atualizarBotoesAcesso() {
		boolean bloqueado = operacaoEmAndamento || lobbyPanel.isVisible() || sessao.ativa();
		criarButton.setEnabled(!bloqueado);
		entrarButton.setEnabled(!bloqueado);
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
				|| jogadoresTeste + 1 > configuracao.limiteMaximoJogadores()) {
			mostrarErro("Quantidade de jogadores de teste inválida para o limite da sala (0 a 4).");
			return;
		}
		aoLimparCache.run();
		executarAssincrono("Criando sala e conectando cliente local...", () -> {
			SalaHospedada hospedada = sessao.hospedar(nomeSala, nomeAnfitriao, porta, jogadoresTeste,
					modoCapitaes.get(), Boolean.TRUE.equals(cardDrafting.get()));
			return "Sala '" + hospedada.nomeSala() + "' criada em " + hospedada.textoEnderecos()
					+ " — aguardando jogadores (intervalo "
					+ (hospedada.intervaloConfirmado() ? "confirmado" : "provisório a confirmar") + ": "
					+ hospedada.limiteMinimo() + "–" + hospedada.limiteMaximo() + ")."
					+ (jogadoresTeste > 0 ? " Modo teste ativo: " + jogadoresTeste
							+ " jogador(es) automático(s)." : "");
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
		if (porta == null) {
			mostrarErro("Porta inválida: informe um número entre 1 e 65535.");
			return;
		}
		aoLimparCache.run();
		executarAssincrono("Conectando ao anfitrião " + host + ":" + porta + "...", () -> {
			sessao.entrar(host, porta, nome);
			return null;
		});
	}

	private void acaoPronto() {
		boolean alvo = true;
		if (ultimaSala != null && sessao.cliente() != null) {
			SalaSnapshot.Participante eu = ultimaSala.participante(sessao.cliente().idJogador());
			if (eu != null) {
				alvo = !eu.pronto();
			}
		}
		final boolean novoPronto = alvo;
		final boolean convidado = souConvidado();
		executarAssincrono("Enviando prontidão...", () -> {
			sessao.marcarPronto(novoPronto);
			return null;
		}, () -> {
			if (convidado && novoPronto) {
				irParaTelaJogo();
			}
		});
	}

	private void acaoIniciar() {
		executarAssincrono("Solicitando início da partida ao servidor...", () -> {
			sessao.iniciarPartida();
			return null;
		}, this::irParaTelaJogo);
	}

	private void acaoReconectar() {
		executarAssincrono("Reconectando com a mesma identidade...", () -> {
			sessao.reconectar();
			return null;
		});
	}

	private void acaoSair() {
		executarAssincrono("Saindo da sala...", () -> {
			sessao.sair();
			SwingUtilities.invokeLater(this::limparSala);
			return "Fora da sala.";
		});
	}

	private void limparSala() {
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
		decisaoLabel.setText("");
		atualizarBotoesAcesso();
		aoLimparCache.run();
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
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName()
						: e.getMessage();
				SwingUtilities.invokeLater(() -> {
					operacaoEmAndamento = false;
					mostrarErro(mensagem);
					atualizarBotoesAcesso();
				});
			}
		});
	}

	private boolean souConvidado() {
		ClientePartida cliente = sessao.cliente();
		if (cliente == null || cliente.idJogador() == null || ultimaSala == null) {
			return false;
		}
		return !cliente.idJogador().equals(ultimaSala.anfitriaoId());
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
	}

	private void mostrarErro(String texto) {
		atualizarStatus(texto, corErro);
	}
}
