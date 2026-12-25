package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Conteúdo da modal de operações de porto aberta pelo menu flutuante do
 * tabuleiro. Nada é enviado ao servidor ao abrir a janela: a ação só acontece
 * quando o jogador confirma uma operação; fechar a modal antes disso cancela a
 * ação.
 */
final class PainelAcaoPortoModal extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;

	static final int ABA_ESTALEIRO = 0;
	static final int ABA_TRIPULACAO = 1;
	static final int ABA_ESPECIALISTA = 2;

	@FunctionalInterface
	interface Enviador {
		void enviar(JsonObject comando) throws IOException;
	}

	private record Opcao(String id, String rotulo, String mercadoria) implements TokensCarga.ItemCarga {

		Opcao(String id, String rotulo) {
			this(id, rotulo, "");
		}

		@Override
		public String toString() {
			return rotulo;
		}
	}

	private final transient Enviador enviador;
	private final Catalogo catalogo;
	private final Color corNormal;
	private transient Notificador notificador = new Notificador();

	private final JLabel statusLabel = new JLabel("Escolha a operação no porto.");
	private final JLabel feedbackLabel = new JLabel("Nenhuma operação enviada; fechar a janela cancela a ação.");
	private final JTabbedPane abas = new JTabbedPane();

	private final JComboBox<String> servicoCombo = new JComboBox<>(new String[] {
			AcaoPorto.SERVICO_COMPRAR_NAVIO, AcaoPorto.SERVICO_REPARAR,
			AcaoPorto.SERVICO_MODIFICACAO, AcaoPorto.SERVICO_REATIVAR_CASCO,
			AcaoPorto.SERVICO_ARMA_ESPECIAL });
	private final JComboBox<Opcao> navioCombo = new JComboBox<>();
	private final JComboBox<Opcao> localCombo = new JComboBox<>();
	private final JTextField pontosField = new JTextField(4);
	private final JComboBox<Opcao> armaCombo = new JComboBox<>();
	private final JComboBox<String> operacaoArmaCombo = new JComboBox<>(new String[] { "COMPRAR", "VENDER" });
	private final JButton estaleiroButton = new JButton("Executar estaleiro");

	private final JTextField tripulantesField = new JTextField(4);
	private final JButton recrutarButton = new JButton("Recrutar");
	private final JComboBox<Opcao> missaoCombo = new JComboBox<>();
	private final JComboBox<String> operacaoMissaoCombo = new JComboBox<>(new String[] { "REIVINDICAR" });
	private final JButton missaoButton = new JButton("Executar missão");
	private final JButton rumorButton = new JButton("Obter rumor");
	private final JButton investigarRumorPortoButton = new JButton("Investigar rumor (porto)");

	private final JComboBox<Opcao> especialistaCombo = new JComboBox<>();
	private final JButton especialistaButton = new JButton("Contratar especialista");
	private final JTextField enterrarQtdField = new JTextField("10", 4);
	private final JButton enterrarPortoButton = new JButton("Enterrar no porto");

	private transient JsonObject payload = JsonObject.empty();
	private transient JsonObject publica = JsonObject.empty();
	private transient JsonObject privada = JsonObject.empty();
	private String meuId = "";
	private boolean encerrada;
	private boolean meuTurno;
	private boolean decisaoPendente;
	private boolean atualizando;
	private boolean operacaoConfirmada;
	private Runnable aoInvestigarRumor;
	private Runnable aoObterRumor;
	private Runnable aoEnterrarOuro;

	void definirAoInvestigarRumor(Runnable callback) {
		this.aoInvestigarRumor = callback;
	}

	void definirAoObterRumor(Runnable callback) {
		this.aoObterRumor = callback;
	}

	void definirAoEnterrarOuro(Runnable callback) {
		this.aoEnterrarOuro = callback;
	}

	PainelAcaoPortoModal(Catalogo catalogo, Enviador enviador, String atividadeInicial) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.enviador = enviador;
		setLayout(new BorderLayout(6, 6));
		setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
		corNormal = feedbackLabel.getForeground();

		JPanel topo = new JPanel();
		topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
		topo.setOpaque(false);
		JLabel titulo = new JLabel("Ações do porto");
		titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 16f));
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		topo.add(titulo);
		statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		topo.add(statusLabel);
		feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		topo.add(feedbackLabel);
		topo.add(Box.createVerticalStrut(4));
		add(topo, BorderLayout.NORTH);

		servicoCombo.setName("servicoComboModal");
		navioCombo.setName("navioComboModal");
		localCombo.setName("localComboModal");
		armaCombo.setName("armaComboModal");
		operacaoArmaCombo.setName("operacaoArmaComboModal");
		missaoCombo.setName("missaoComboModal");
		operacaoMissaoCombo.setName("operacaoMissaoComboModal");
		especialistaCombo.setName("especialistaComboModal");
		tripulantesField.setName("tripulantesFieldModal");
		pontosField.setName("pontosFieldModal");
		enterrarQtdField.setName("enterrarQtdFieldModal");

		abas.setTabLayoutPolicy(JTabbedPane.WRAP_TAB_LAYOUT);
		abas.addTab("Estaleiro", rolagem(criarAbaEstaleiro()));
		abas.addTab("Tripulação/Missão/Rumor", rolagem(criarAbaTripulacao()));
		abas.addTab("Especialista/Ouro", rolagem(criarAbaEspecialistaOuro()));
		add(abas, BorderLayout.CENTER);

		conectarEventos();
		atualizarArmas();
		selecionarAbaInicial(atividadeInicial);
		habilitarControles();
		setPreferredSize(new Dimension(660, 480));
	}

	private static final class PainelAba extends JPanel implements Scrollable {

		private static final long serialVersionUID = 1L;

		PainelAba() {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
			return 64;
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

	private static JPanel painelVertical() {
		return new PainelAba();
	}

	private static void adicionarCampo(JPanel pai, String rotulo, JComponent controle) {
		JLabel label = new JLabel(rotulo);
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		pai.add(label);
		controle.setAlignmentX(Component.LEFT_ALIGNMENT);
		if (controle instanceof JComboBox<?> || controle instanceof JTextField) {
			controle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		}
		pai.add(controle);
		pai.add(Box.createVerticalStrut(6));
	}

	private static void adicionarVertical(JPanel pai, Component... componentes) {
		for (Component componente : componentes) {
			if (componente instanceof JComponent jc) {
				jc.setAlignmentX(Component.LEFT_ALIGNMENT);
			}
			pai.add(componente);
			pai.add(Box.createVerticalStrut(6));
		}
	}

	private static JScrollPane rolagem(Component conteudo) {
		JScrollPane rolagem = new JScrollPane(conteudo);
		rolagem.setBorder(null);
		rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagem.getVerticalScrollBar().setUnitIncrement(16);
		return rolagem;
	}

	private JPanel criarAbaEstaleiro() {
		JPanel painel = painelVertical();
		servicoCombo.setPreferredSize(new Dimension(220, 26));
		adicionarCampo(painel, "Serviço:", servicoCombo);
		navioCombo.setPreferredSize(new Dimension(220, 26));
		adicionarCampo(painel, "Navio:", navioCombo);
		localCombo.setPreferredSize(new Dimension(220, 26));
		adicionarCampo(painel, "Local:", localCombo);
		pontosField.setPreferredSize(new Dimension(120, 26));
		adicionarCampo(painel, "Pontos:", pontosField);
		armaCombo.setPreferredSize(new Dimension(220, 26));
		adicionarCampo(painel, "Arma:", armaCombo);
		operacaoArmaCombo.setPreferredSize(new Dimension(220, 26));
		adicionarCampo(painel, "Operação da arma:", operacaoArmaCombo);
		adicionarVertical(painel, estaleiroButton);
		return painel;
	}

	private JPanel criarAbaTripulacao() {
		JPanel painel = painelVertical();
		tripulantesField.setPreferredSize(new Dimension(120, 26));
		adicionarCampo(painel, "Tripulantes a recrutar (vazio = todas as vagas):", tripulantesField);
		adicionarVertical(painel, recrutarButton);
		missaoCombo.setPreferredSize(new Dimension(220, 26));
		adicionarCampo(painel, "Missão:", missaoCombo);
		operacaoMissaoCombo.setPreferredSize(new Dimension(220, 26));
		adicionarCampo(painel, "Operação da missão:", operacaoMissaoCombo);
		adicionarVertical(painel, missaoButton, rumorButton, investigarRumorPortoButton);
		return painel;
	}

	private JPanel criarAbaEspecialistaOuro() {
		JPanel painel = painelVertical();
		especialistaCombo.setPreferredSize(new Dimension(220, 26));
		adicionarCampo(painel, "Especialista:", especialistaCombo);
		adicionarVertical(painel, especialistaButton);
		enterrarQtdField.setPreferredSize(new Dimension(120, 26));
		adicionarCampo(painel, "Ouro a enterrar no porto de origem:", enterrarQtdField);
		adicionarVertical(painel, enterrarPortoButton);
		return painel;
	}

	private void conectarEventos() {
		operacaoArmaCombo.addActionListener(evento -> {
			if (!atualizando) {
				atualizarArmas();
			}
		});
		estaleiroButton.addActionListener(evento -> enviarEstaleiro());
		recrutarButton.addActionListener(evento -> enviarRecrutamento());
		missaoButton.addActionListener(evento -> enviarMissao());
		rumorButton.addActionListener(evento -> obterRumor());
		investigarRumorPortoButton.addActionListener(evento -> resolverRumorPorto());
		especialistaButton.addActionListener(evento -> enviarEspecialista());
		enterrarPortoButton.addActionListener(evento -> enviarEnterro());
		for (TipoNavio tipo : TipoNavio.values()) {
			if (tipo.podeComprar()) {
				navioCombo.addItem(new Opcao(tipo.name(), tipo.rotulo()));
			}
		}
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local != LocalImpacto.TRIPULACAO) {
				localCombo.addItem(new Opcao(local.name(), local.name()));
			}
		}
	}

	private void selecionarAbaInicial(String atividade) {
		String normalizada = atividade == null ? "" : atividade.trim().toUpperCase(Locale.ROOT);
		int indice = switch (normalizada) {
		case AcaoPorto.ATIVIDADE_RECRUTAR, AcaoPorto.ATIVIDADE_RUMOR, AcaoPorto.ATIVIDADE_MISSAO -> ABA_TRIPULACAO;
		case AcaoPorto.ATIVIDADE_ENTERRAR_OURO -> ABA_ESPECIALISTA;
		default -> ABA_ESTALEIRO;
		};
		abas.setSelectedIndex(indice);
		if (AcaoPorto.ATIVIDADE_RECRUTAR.equals(normalizada)) {
			tripulantesField.requestFocusInWindow();
		} else if (AcaoPorto.ATIVIDADE_MISSAO.equals(normalizada)) {
			operacaoMissaoCombo.setSelectedItem("REIVINDICAR");
		} else if (AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(normalizada)) {
			enterrarQtdField.requestFocusInWindow();
		} else if (AcaoPorto.ATIVIDADE_ESTALEIRO.equals(normalizada)) {
			servicoCombo.requestFocusInWindow();
		}
	}

	void atualizar(JsonObject payloadRecebido) {
		payload = payloadRecebido == null ? JsonObject.empty() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(JsonObject.empty());
		privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		meuId = privada.getString("jogador").orElse("");
		encerrada = "ENCERRADA".equals(publica.getString("estado").orElse(""));
		String jogadorAtivo = publica.getString("jogadorAtivo").orElse("");
		int acoesRestantes = publica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
		String aguardando = publica.getString("aguardandoJogador")
				.or(() -> payload.getString("aguardandoJogador")).orElse("");
		decisaoPendente = payload.getObject("decisaoPendente").isPresent()
				|| privada.getObject("decisaoPendente").isPresent();
		boolean acaoPortoAberta = privada.getObject("porto")
				.flatMap(porto -> porto.getString("porto"))
				.filter(id -> !id.isBlank()).isPresent();
		meuTurno = !encerrada && !meuId.isBlank() && meuId.equals(jogadorAtivo)
				&& (acoesRestantes > 0 || acaoPortoAberta)
				&& aguardando.isBlank() && !decisaoPendente;
		atualizando = true;
		try {
			atualizarRecursos();
			atualizarArmas();
			atualizarEspecialistas();
		} finally {
			atualizando = false;
		}
		atualizarStatus();
		habilitarControles();
	}

	void aoReceber(Envelope envelope) {
		if (envelope == null) {
			return;
		}
		if (envelope.tipo() == TipoMensagem.RESULTADO_COMANDO) {
			JsonObject payloadEnvelope = envelope.payload();
			boolean aplicado = payloadEnvelope.getBoolean("aplicado").orElse(false);
			boolean duplicado = payloadEnvelope.getBoolean("duplicado").orElse(false);
			String detalhe = payloadEnvelope.getObject("resultado")
					.flatMap(resultado -> resultado.getString("detalhe")).orElse("");
			if (duplicado) {
				mostrarFeedback("Comando já aplicado anteriormente (duplicado ignorado).", corNormal);
			} else if (aplicado) {
				operacaoConfirmada = true;
				mostrarFeedback(detalhe.isBlank() ? "Comando aplicado." : detalhe, corNormal);
			} else {
				mostrarFeedback("Comando não aplicado.", new Color(0xD9534F));
			}
		} else if (envelope.tipo() == TipoMensagem.ERRO) {
			String codigo = envelope.payload().getString("codigo").orElse("ERRO");
			String mensagem = envelope.payload().getString("mensagem").orElse("Falha no comando");
			mostrarFeedback(codigo + ": " + mensagem, new Color(0xD9534F));
		}
	}

	private void atualizarRecursos() {
		String missaoSelecionada = missaoCombo.getSelectedItem() instanceof Opcao opcao ? opcao.id() : "";
		missaoCombo.removeAllItems();
		JsonArray missoes = publica.getArray("missoes").orElse(JsonArray.empty());
		for (JsonValue valor : missoes.values()) {
			if (valor instanceof JsonObject missao) {
				String id = missao.getString("id").orElse("");
				String status = missao.getString("status").orElse("");
				String texto = missao.getString("texto").orElse("");
				String situacao = missao.getBoolean("dadosProvisorios").orElse(false)
						? " · provisória"
						: " · sem dados";
				if (!id.isBlank()) {
					missaoCombo.addItem(new Opcao(id, id + " [" + status + situacao + "] "
							+ resumir(texto, 32)));
				}
			}
		}
		selecionarPorId(missaoCombo, missaoSelecionada);
	}

	private void atualizarStatus() {
		String portoId = portoAtualId();
		if (encerrada) {
			statusLabel.setText("Partida encerrada.");
			return;
		}
		if (!meuId.isBlank() && !meuTurno) {
			statusLabel.setText(decisaoPendente ? "Resolva a decisão pendente antes de agir no porto."
					: "Aguarde sua vez para realizar operações no porto.");
			return;
		}
		if (!emPorto()) {
			statusLabel.setText("O navio precisa estar em um porto para negociar.");
			return;
		}
		JsonObject porto = privada.getObject("porto").orElse(null);
		if (porto == null) {
			statusLabel.setText("Porto " + (portoId.isBlank() ? "?" : portoId)
					+ " — escolha a operação; ao confirmar, a ação de porto será aberta e executada.");
			return;
		}
		StringBuilder status = new StringBuilder("Porto ").append(portoId).append(" — ação de porto aberta");
		JsonArray usadas = porto.getArray("atividadesUtilizadas").orElse(JsonArray.empty());
		if (!usadas.values().isEmpty()) {
			List<String> nomes = new ArrayList<>();
			for (JsonValue valor : usadas.values()) {
				nomes.add(String.valueOf(valor.toJavaObject()));
			}
			status.append(" | usadas: ").append(String.join(", ", nomes));
		}
		if (porto.getBoolean("vendasBloqueadas").orElse(false)) {
			status.append(" | vendas bloqueadas");
		}
		if (porto.getBoolean("compraEmAndamento").orElse(false)) {
			status.append(" | consulta de compra aberta");
		}
		statusLabel.setText(status.toString());
	}

	private void atualizarArmas() {
		String selecionado = armaCombo.getSelectedItem() instanceof Opcao opcao ? opcao.id() : "";
		armaCombo.removeAllItems();
		String operacao = String.valueOf(operacaoArmaCombo.getSelectedItem());
		if ("VENDER".equals(operacao)) {
			JsonArray armas = privada.getObject("recursos")
					.flatMap(recursos -> recursos.getArray("armasEspeciais"))
					.orElse(JsonArray.empty());
			for (JsonValue valor : armas.values()) {
				String id = valor instanceof JsonObject objeto ? objeto.getString("id").orElse("")
						: valor instanceof JsonString texto ? texto.value() : "";
				if (!id.isBlank()) {
					armaCombo.addItem(new Opcao(id, id + " (possuída)"));
				}
			}
		} else {
			for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
				armaCombo.addItem(new Opcao(carta.id(), CartasCatalogo.rotuloArmaEspecial(carta)));
			}
		}
		selecionarPorId(armaCombo, selecionado);
	}

	private void atualizarEspecialistas() {
		String selecionado = especialistaCombo.getSelectedItem() instanceof Opcao opcao ? opcao.id() : "";
		especialistaCombo.removeAllItems();
		String portoAtual = portoAtualId();
		for (Carta carta : catalogo.cartas(TipoCarta.GLORIA)) {
			DetalhesCarta detalhes = carta.detalhes();
			if (detalhes.especialista() == null) {
				continue;
			}
			if (!portoAtual.isBlank() && !detalhes.local().isBlank() && !portoAtual.equals(detalhes.local())) {
				continue;
			}
			String nome = detalhes.nome().isBlank() ? detalhes.especialista().name() : detalhes.nome();
			String rotulo = nome + (detalhes.local().isBlank() ? "" : " (" + detalhes.local() + ")")
					+ (carta.placeholder() || detalhes.placeholder() ? " [placeholder]" : "");
			especialistaCombo.addItem(new Opcao(carta.id(), rotulo));
		}
		selecionarPorId(especialistaCombo, selecionado);
	}

	private void habilitarControles() {
		boolean pode = podeOperar();
		servicoCombo.setEnabled(pode);
		navioCombo.setEnabled(pode);
		localCombo.setEnabled(pode);
		pontosField.setEnabled(pode);
		armaCombo.setEnabled(pode);
		operacaoArmaCombo.setEnabled(pode);
		estaleiroButton.setEnabled(pode);
		tripulantesField.setEnabled(pode);
		recrutarButton.setEnabled(pode);
		missaoCombo.setEnabled(pode);
		operacaoMissaoCombo.setEnabled(pode);
		missaoButton.setEnabled(pode);
		rumorButton.setEnabled(pode);
		investigarRumorPortoButton.setEnabled(pode && motivoResolverRumorPorto().isBlank());
		especialistaCombo.setEnabled(pode);
		especialistaButton.setEnabled(pode && especialistaCombo.getSelectedItem() != null);
		enterrarQtdField.setEnabled(pode);
		enterrarPortoButton.setEnabled(pode);
	}

	private boolean podeOperar() {
		return enviador != null && !meuId.isBlank() && !encerrada && meuTurno && !decisaoPendente && emPorto();
	}

	private boolean emPorto() {
		JsonObject posicao = publica.getObject("posicoes")
				.flatMap(posicoes -> posicoes.getObject(meuId)).orElse(null);
		return posicao != null && "PORTO".equals(posicao.getString("local").orElse(""));
	}

	private String portoAtualId() {
		String porto = privada.getObject("porto").flatMap(dados -> dados.getString("porto")).orElse("");
		if (!porto.isBlank()) {
			return porto;
		}
		return publica.getObject("posicoes").flatMap(posicoes -> posicoes.getObject(meuId))
				.flatMap(posicao -> posicao.getString("porto")).orElse("");
	}

	private String motivoResolverRumorPorto() {
		JsonObject rumor = privada.getObject("recursos")
				.flatMap(recursos -> recursos.getObject("rumor")).orElse(null);
		if (rumor == null) {
			return "Sem rumor ativo";
		}
		if (!"PORTO".equalsIgnoreCase(rumor.getString("acao").orElse(""))) {
			return "Ação incompatível com o rumor";
		}
		if (!rumor.getBoolean("dadosProvisorios").orElse(true)) {
			String motivo = rumor.getString("motivoPlaceholder").orElse("");
			return motivo.isBlank() ? "Rumor sem dados estruturados (placeholder)"
					: "Rumor placeholder: " + motivo;
		}
		String local = rumor.getString("local").orElse("");
		String porto = portoAtualId();
		if (!local.isBlank() && !local.equals(porto)) {
			return "Rumor de outro porto";
		}
		JsonObject portoAberto = privada.getObject("porto").orElse(null);
		if (portoAberto != null) {
			for (JsonValue valor : portoAberto.getArray("atividadesUtilizadas")
					.orElse(JsonArray.empty()).values()) {
				if (AcaoPorto.ATIVIDADE_INVESTIGAR_RUMOR
						.equalsIgnoreCase(String.valueOf(valor.toJavaObject()))) {
					return "Já investigou um rumor neste turno";
				}
			}
		}
		return "";
	}

	private void obterRumor() {
		if (aoObterRumor != null) {
			aoObterRumor.run();
			return;
		}
		enviarAtividadeRumor("OBTER");
	}

	private void resolverRumorPorto() {
		if (aoInvestigarRumor != null) {
			aoInvestigarRumor.run();
			return;
		}
		enviarAtividadeRumor("INVESTIGAR");
	}

	private void enviarEstaleiro() {
		String servico = String.valueOf(servicoCombo.getSelectedItem());
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", servico);
		if (AcaoPorto.SERVICO_COMPRAR_NAVIO.equals(servico)) {
			if (navioCombo.getSelectedItem() instanceof Opcao navio) {
				comando.put("navio", navio.id());
			}
		} else if (AcaoPorto.SERVICO_REPARAR.equals(servico)) {
			if (localCombo.getSelectedItem() instanceof Opcao local) {
				comando.put("local", local.id());
			}
			Integer pontos = lerInteiro(pontosField);
			if (pontos != null) {
				comando.put("pontos", BigDecimal.valueOf(pontos));
			}
		} else if (AcaoPorto.SERVICO_ARMA_ESPECIAL.equals(servico)) {
			if (!(armaCombo.getSelectedItem() instanceof Opcao arma)) {
				mostrarFeedback("Selecione a arma especial.", new Color(0xD9534F));
				return;
			}
			comando.put("arma", arma.id())
					.put("operacao", String.valueOf(operacaoArmaCombo.getSelectedItem()));
		}
		enviar(comando.build(), "Estaleiro: " + AcoesPanel.rotuloServicoEstaleiro(servico));
	}

	private void enviarRecrutamento() {
		JsonObject.Builder comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR);
		Integer tripulantes = lerInteiro(tripulantesField);
		if (tripulantes != null && tripulantes >= 0) {
			comando.put("tripulantes", BigDecimal.valueOf(tripulantes));
		}
		enviar(comando.build(), "Recrutar tripulação");
	}

	private void enviarMissao() {
		if (!(missaoCombo.getSelectedItem() instanceof Opcao missao)) {
			mostrarFeedback("Selecione uma missão.", new Color(0xD9534F));
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", String.valueOf(operacaoMissaoCombo.getSelectedItem()))
				.put("missao", missao.id())
				.build(), "Missão: " + missao.rotulo());
	}

	private void enviarAtividadeRumor(String operacao) {
		String rotulo = "INVESTIGAR".equalsIgnoreCase(operacao) ? "Investigar rumor" : "Obter rumor";
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RUMOR)
				.put("operacao", operacao)
				.build(), "Rumor: " + rotulo);
	}

	private void enviarEspecialista() {
		if (!(especialistaCombo.getSelectedItem() instanceof Opcao especialista)) {
			mostrarFeedback("Selecione um especialista disponível no porto.", new Color(0xD9534F));
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESPECIALISTA)
				.put("carta", especialista.id())
				.build(), "Contratar especialista " + especialista.rotulo());
	}

	private void enviarEnterro() {
		if (aoEnterrarOuro != null) {
			aoEnterrarOuro.run();
			return;
		}
		Integer quantidade = lerInteiro(enterrarQtdField);
		if (quantidade == null || quantidade <= 0) {
			mostrarFeedback("Informe uma quantidade positiva de ouro.", new Color(0xD9534F));
			return;
		}
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidade", BigDecimal.valueOf(quantidade))
				.build(), "Enterrar ouro no porto");
	}

	private void enviar(JsonObject comando, String descricao) {
		if (enviador == null) {
			mostrarFeedback("Sem conexão ativa para enviar comandos.", new Color(0xD9534F));
			return;
		}
		mostrarFeedback("Enviando: " + descricao + "...", corNormal);
		Thread.ofVirtual().name("mermar-porto-modal").start(() -> {
			try {
				enviador.enviar(comando);
			} catch (Exception e) {
				String mensagem = e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage();
				SwingUtilities.invokeLater(() -> mostrarFeedback("Falha ao enviar: " + mensagem,
						new Color(0xD9534F)));
			}
		});
	}

	private static Integer lerInteiro(JTextField campo) {
		String texto = campo.getText() == null ? "" : campo.getText().trim();
		if (texto.isEmpty()) {
			return null;
		}
		try {
			return Integer.parseInt(texto);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static void selecionarPorId(JComboBox<Opcao> combo, String id) {
		if (id == null || id.isBlank()) {
			return;
		}
		for (int i = 0; i < combo.getItemCount(); i++) {
			if (combo.getItemAt(i).id().equals(id)) {
				combo.setSelectedIndex(i);
				return;
			}
		}
	}

	private static String resumir(String texto, int limite) {
		String limpo = texto == null ? "" : texto.replace('\n', ' ').trim();
		return limpo.length() <= limite ? limpo : limpo.substring(0, limite) + "...";
	}

	JTabbedPane abas() {
		return abas;
	}

	String textoFeedback() {
		return feedbackLabel.getText();
	}

	String textoStatus() {
		return statusLabel.getText();
	}

	boolean operacaoConfirmada() {
		return operacaoConfirmada;
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	private void mostrarFeedback(String texto, Color cor) {
		feedbackLabel.setText(texto == null ? "" : texto);
		feedbackLabel.setForeground(cor);
		feedbackLabel.setToolTipText(texto);
		if (cor != null && !cor.equals(corNormal)) {
			notificador.erro(texto);
		}
	}
}
