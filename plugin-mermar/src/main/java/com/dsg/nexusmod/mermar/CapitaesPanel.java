package com.dsg.nexusmod.mermar;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.image.BufferedImage;
import java.text.AttributedString;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.UIManager;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.TextoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.Capitao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.Nacao;
import com.dsg.nexusmod.mermar.dominio.Pericias;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;

/**
 * Tela de catálogo dos capitães: um cartão por capitão do catálogo. Quando há
 * partida ativa, os cartões dos capitães em jogo aparecem primeiro, com o nome
 * do jogador correspondente, e os demais ficam esmaecidos.
 */
final class CapitaesPanel extends JPanel implements Scrollable {

	private static final long serialVersionUID = 1L;

	private static final String[] PERICIAS_ROTULOS = { "Navegação", "Rastrear", "Liderança", "Influência" };
	private static final double OPACIDADE_ESMAECIDO = 0.35;

	private final Catalogo catalogo;
	private final JLabel resumoLabel = new JLabel();
	private final JPanel grade = new JPanel(new GridLayout(0, 2, 12, 12));
	private final List<CardCapitao> ordemPadrao = new ArrayList<>();
	private final Map<String, CardCapitao> cartoes = new LinkedHashMap<>();

	CapitaesPanel(Catalogo catalogo) {
		this.catalogo = Objects.requireNonNull(catalogo, "catálogo é obrigatório");
		setLayout(new BorderLayout(0, 10));
		setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

		Paleta p = Paleta.atual();
		JPanel topo = new JPanel();
		topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
		topo.setOpaque(false);
		JLabel titulo = new JLabel("Capitães");
		titulo.setFont(new Font(Font.SERIF, Font.BOLD, 20));
		titulo.setForeground(p.texto());
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		resumoLabel.setFont(fonteBase(Font.PLAIN, 11.5f));
		resumoLabel.setForeground(p.suave());
		resumoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		topo.add(titulo);
		topo.add(Box.createVerticalStrut(2));
		topo.add(resumoLabel);
		add(topo, BorderLayout.NORTH);

		grade.setOpaque(false);
		for (Capitao capitao : catalogo.capitaes()) {
			CardCapitao cartao = new CardCapitao(catalogo, capitao);
			ordemPadrao.add(cartao);
			cartoes.put(capitao.id(), cartao);
			grade.add(cartao);
		}
		add(grade, BorderLayout.CENTER);
		atualizar(null, null, "", "");
	}

	/**
	 * Reaplica o estado recebido do servidor. {@code payloadPartida} pode ser
	 * {@code null} quando não há partida ativa; {@code estadoSala} é o último
	 * retrato da sala, usado para resolver o nome dos jogadores.
	 */
	void atualizar(ObjetoApresentacao payloadPartida, ObjetoApresentacao estadoSala, String meuId, String meuNome) {
		ObjetoApresentacao payload = payloadPartida == null ? ObjetoApresentacao.empty() : payloadPartida;
		ObjetoApresentacao publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		String estado = payload.getString("estado").or(() -> publica.getString("estado")).orElse("");
		boolean jogoAtivo = !payload.isEmpty() && !"ENCERRADA".equalsIgnoreCase(estado);

		Map<String, String> nomesJogadores = extrairNomesJogadores(payload, estadoSala, meuId, meuNome);
		Map<String, String> capitaesPorJogador = jogoAtivo
				? extrairCapitaesPorJogador(payload, meuId)
				: Map.of();
		List<String> ordemJogadores = extrairOrdemJogadores(payload, estadoSala, capitaesPorJogador);
		Map<String, Map<String, Integer>> recompensasPorJogador = jogoAtivo
				? extrairRecompensasPorJogador(payload, ordemJogadores)
				: Map.of();
		Map<String, InfoJogador> infoPorCapitao = mapearJogadoresPorCapitao(ordemJogadores, capitaesPorJogador,
				nomesJogadores, recompensasPorJogador);
		infoPorCapitao.keySet().removeIf(capitaoId -> !cartoes.containsKey(capitaoId));
		boolean temAtribuicoes = jogoAtivo && !infoPorCapitao.isEmpty();

		List<CardCapitao> novaOrdem = new ArrayList<>(ordemPadrao.size());
		for (Map.Entry<String, InfoJogador> entrada : infoPorCapitao.entrySet()) {
			CardCapitao cartao = cartoes.get(entrada.getKey());
			if (cartao != null) {
				novaOrdem.add(cartao);
			}
		}
		for (CardCapitao cartao : ordemPadrao) {
			if (!novaOrdem.contains(cartao)) {
				novaOrdem.add(cartao);
			}
		}

		for (CardCapitao cartao : ordemPadrao) {
			InfoJogador info = temAtribuicoes ? infoPorCapitao.get(cartao.capitaoId) : null;
			cartao.definirJogador(info == null ? null : info.nome(),
					info == null ? "" : info.situacaoPirata(), info == null ? "" : info.cacadoPor());
			cartao.definirEsmaecido(temAtribuicoes && info == null);
		}

		grade.removeAll();
		for (CardCapitao cartao : novaOrdem) {
			grade.add(cartao);
		}
		atualizarResumo(jogoAtivo, infoPorCapitao.size());
		revalidate();
		repaint();
	}

	private void atualizarResumo(boolean jogoAtivo, int emJogo) {
		int total = ordemPadrao.size();
		if (!jogoAtivo) {
			resumoLabel.setText(total + " capitães no catálogo · nenhuma partida ativa");
		} else if (emJogo == 0) {
			resumoLabel.setText("Partida ativa · capitães ainda não revelados");
		} else {
			resumoLabel.setText("Partida ativa · " + emJogo + " capitães em jogo aparecem primeiro; os demais estão esmaecidos");
		}
	}

	private static Map<String, InfoJogador> mapearJogadoresPorCapitao(List<String> ordemJogadores,
			Map<String, String> capitaesPorJogador, Map<String, String> nomesJogadores,
			Map<String, Map<String, Integer>> recompensasPorJogador) {
		Map<String, InfoJogador> resultado = new LinkedHashMap<>();
		for (String jogador : ordemJogadores) {
			adicionarJogadorCapitao(resultado, jogador, capitaesPorJogador, nomesJogadores, recompensasPorJogador);
		}
		for (String jogador : capitaesPorJogador.keySet()) {
			adicionarJogadorCapitao(resultado, jogador, capitaesPorJogador, nomesJogadores, recompensasPorJogador);
		}
		return resultado;
	}

	private static void adicionarJogadorCapitao(Map<String, InfoJogador> resultado, String jogador,
			Map<String, String> capitaesPorJogador, Map<String, String> nomesJogadores,
			Map<String, Map<String, Integer>> recompensasPorJogador) {
		String capitaoId = capitaesPorJogador.get(jogador);
		if (capitaoId == null || capitaoId.isBlank() || resultado.containsKey(capitaoId)) {
			return;
		}
		String nome = nomesJogadores.getOrDefault(jogador, "");
		if (nome.isBlank()) {
			nome = jogador;
		}
		Map<String, Integer> recompensas = recompensasPorJogador.getOrDefault(jogador, Map.of());
		resultado.put(capitaoId, new InfoJogador(jogador, nome, RecompensasPublicas.situacao(recompensas),
				RecompensasPublicas.descrever(recompensas)));
	}

	private static Map<String, Map<String, Integer>> extrairRecompensasPorJogador(ObjetoApresentacao payload,
			List<String> ordemJogadores) {
		Map<String, Map<String, Integer>> resultado = new LinkedHashMap<>();
		ObjetoApresentacao publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		for (String jogador : ordemJogadores) {
			resultado.put(jogador, RecompensasPublicas.doJogador(publica, jogador));
		}
		return resultado;
	}

	private static List<String> extrairOrdemJogadores(ObjetoApresentacao payload, ObjetoApresentacao estadoSala,
			Map<String, String> capitaesPorJogador) {
		LinkedHashSet<String> ordem = new LinkedHashSet<>();
		adicionarIds(payload.getArray("jogadores").orElse(ListaApresentacao.empty()), ordem);
		payload.getObject("visaoPublica")
				.flatMap(publica -> publica.getArray("jogadores"))
				.ifPresent(array -> adicionarIds(array, ordem));
		ObjetoApresentacao salaNoPayload = payload.getObject("sala").orElse(null);
		adicionarParticipantes(salaNoPayload, ordem);
		adicionarParticipantes(estadoSala, ordem);
		ordem.addAll(capitaesPorJogador.keySet());
		return new ArrayList<>(ordem);
	}

	private static void adicionarParticipantes(ObjetoApresentacao sala, LinkedHashSet<String> ordem) {
		if (sala == null) {
			return;
		}
		for (ValorApresentacao valor : sala.getArray("participantes").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao participante) {
				String id = participante.getString("id").orElse("");
				if (!id.isBlank()) {
					ordem.add(id);
				}
			}
		}
	}

	private static void adicionarIds(ListaApresentacao array, LinkedHashSet<String> ordem) {
		for (ValorApresentacao valor : array.values()) {
			String id = valor instanceof TextoApresentacao texto ? texto.value() : valor == null ? ""
					: String.valueOf(valor.toJavaObject());
			if (id != null && !id.isBlank()) {
				ordem.add(id);
			}
		}
	}

	private static Map<String, String> extrairCapitaesPorJogador(ObjetoApresentacao payload, String meuId) {
		LinkedHashMap<String, String> capitaes = new LinkedHashMap<>();
		ObjetoApresentacao preparacao = payload.getObject("preparacao").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao prepPublica = preparacao.getObject("publica").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao capitaesPublicos = prepPublica.getObject("capitaes").orElse(ObjetoApresentacao.empty());
		for (String jogador : capitaesPublicos.keys()) {
			String capitaoId = idCapitao(capitaesPublicos.get(jogador));
			if (!capitaoId.isBlank()) {
				capitaes.put(jogador, capitaoId);
			}
		}

		ObjetoApresentacao publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		for (ValorApresentacao valor : publica.getArray("navios").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao navio)) {
				continue;
			}
			String jogador = navio.getString("jogador").orElse("");
			String capitaoId = idCapitao(navio.get("capitao"));
			if (!jogador.isBlank() && !capitaoId.isBlank()) {
				capitaes.put(jogador, capitaoId);
			}
		}

		ObjetoApresentacao privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		String jogadorPrivado = privada.getString("jogador")
				.filter(texto -> !texto.isBlank())
				.orElse(meuId == null ? "" : meuId);
		String capitaoPrivado = idCapitao(privada.getObject("recursos").orElse(ObjetoApresentacao.empty()).get("capitao"));
		if (capitaoPrivado.isBlank()) {
			capitaoPrivado = idCapitao(privada.getObject("preparacao").orElse(ObjetoApresentacao.empty()).get("capitao"));
		}
		if (capitaoPrivado.isBlank()) {
			capitaoPrivado = idCapitao(preparacao.getObject("privada").orElse(ObjetoApresentacao.empty()).get("capitao"));
		}
		if (!jogadorPrivado.isBlank() && !capitaoPrivado.isBlank()) {
			capitaes.put(jogadorPrivado, capitaoPrivado);
		}
		return capitaes;
	}

	private static String idCapitao(ValorApresentacao valor) {
		if (valor instanceof ObjetoApresentacao objeto) {
			return objeto.getString("id").orElse("");
		}
		if (valor instanceof TextoApresentacao texto) {
			return texto.value().trim();
		}
		return "";
	}

	private static Map<String, String> extrairNomesJogadores(ObjetoApresentacao payload, ObjetoApresentacao estadoSala, String meuId,
			String meuNome) {
		LinkedHashMap<String, String> nomes = new LinkedHashMap<>();
		lerParticipantes(estadoSala, nomes);
		lerParticipantes(payload.getObject("sala").orElse(null), nomes);
		if (meuId != null && !meuId.isBlank() && meuNome != null && !meuNome.isBlank()) {
			nomes.putIfAbsent(meuId, meuNome);
		}
		return nomes;
	}

	private static void lerParticipantes(ObjetoApresentacao sala, Map<String, String> nomes) {
		if (sala == null) {
			return;
		}
		for (ValorApresentacao valor : sala.getArray("participantes").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao participante)) {
				continue;
			}
			String id = participante.getString("id").orElse("");
			String nome = participante.getString("nome").orElse("");
			if (!id.isBlank() && !nome.isBlank()) {
				nomes.put(id, nome);
			}
		}
	}

	private static String rotuloNacionalidade(Nacao nacao) {
		if (nacao == null) {
			return "Desconhecida";
		}
		return switch (nacao) {
			case ESPANHA -> "Espanha";
			case INGLATERRA -> "Inglaterra";
			case FRANCA -> "França";
			case HOLANDA -> "Holanda";
			case DESCONHECIDA -> "Desconhecida";
		};
	}

	private static String nomePorto(Catalogo catalogo, String portoId) {
		if (portoId == null || portoId.isBlank()) {
			return "—";
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().portosPorId().get(portoId);
			if (zona != null) {
				String porto = zona.porto() == null || zona.porto().isBlank() ? zona.nome() : zona.porto();
				return porto.replaceAll("\\s+", " ").trim();
			}
		}
		return portoId;
	}

	int totalCartoes() {
		return cartoes.size();
	}

	List<String> ordemCartoes() {
		List<String> ordem = new ArrayList<>(grade.getComponentCount());
		for (Component componente : grade.getComponents()) {
			if (componente instanceof CardCapitao cartao) {
				ordem.add(cartao.capitaoId);
			}
		}
		return ordem;
	}

	boolean estaEmJogo(String capitaoId) {
		CardCapitao cartao = cartoes.get(capitaoId);
		return cartao != null && cartao.emJogo;
	}

	boolean estaEsmaecido(String capitaoId) {
		CardCapitao cartao = cartoes.get(capitaoId);
		return cartao != null && cartao.esmaecido;
	}

	String jogadorDoCapitao(String capitaoId) {
		CardCapitao cartao = cartoes.get(capitaoId);
		return cartao == null || cartao.nomeJogador == null ? "" : cartao.nomeJogador;
	}

	String situacaoPirataDoCapitao(String capitaoId) {
		CardCapitao cartao = cartoes.get(capitaoId);
		return cartao == null ? "" : cartao.situacaoPirata;
	}

	String cacadoPorDoCapitao(String capitaoId) {
		CardCapitao cartao = cartoes.get(capitaoId);
		return cartao == null ? "" : cartao.cacadoPor;
	}

	String statusHabilidadeDoCapitao(String capitaoId) {
		CardCapitao cartao = cartoes.get(capitaoId);
		return cartao == null ? "" : cartao.statusHabilidade;
	}

	String textoResumo() {
		return resumoLabel.getText();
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
		return 96;
	}

	@Override
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight() {
		return false;
	}

	private record InfoJogador(String jogadorId, String nome, String situacaoPirata, String cacadoPor) {
	}

	private final class CardCapitao extends JPanel {

		private static final long serialVersionUID = 1L;

		private final String capitaoId;
		private final JLabel jogadorLabel = new JLabel();
		private final TextoQuebrado situacaoTexto = new TextoQuebrado("", fonteBase(Font.BOLD, 10f),
				Paleta.atual().suave());
		private final Catalogo catalogoDoCartao;
		private final Capitao capitaoDoCartao;
		private final RetratoView retrato;
		private final BufferedImage retratoNormal;
		private boolean emJogo;
		private boolean esmaecido;
		private String nomeJogador;
		private String situacaoPirata = "";
		private String cacadoPor = "";
		private String statusHabilidade = "";

		CardCapitao(Catalogo catalogo, Capitao capitao) {
			this.capitaoId = capitao.id();
			this.catalogoDoCartao = catalogo;
			this.capitaoDoCartao = capitao;
			setOpaque(false);
			setLayout(new BorderLayout());
			setBorder(BorderFactory.createEmptyBorder(10, 11, 10, 11));

			Paleta p = Paleta.atual();
			JPanel corpo = new JPanel();
			corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
			corpo.setOpaque(false);

			JPanel identidade = new JPanel(new BorderLayout(10, 0));
			identidade.setOpaque(false);
			identidade.setAlignmentX(Component.LEFT_ALIGNMENT);
			retrato = new RetratoView();
			BufferedImage imagem = ArtesMermar.retratoCapitao(catalogo, capitao.id(), capitao.nome(),
					capitao.nacionalidade().name());
			retratoNormal = imagem;
			retrato.definirRetrato(capitao.nome(), imagem);
			retrato.setAlignmentY(Component.CENTER_ALIGNMENT);
			identidade.add(retrato, BorderLayout.WEST);

			JPanel textos = new JPanel();
			textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
			textos.setOpaque(false);
			TextoQuebrado nomeLabel = new TextoQuebrado(capitao.nome(),
					new Font(Font.SERIF, Font.BOLD, 18), p.texto());
			nomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			nomeLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
			JLabel origemLabel = new JLabel(
					rotuloNacionalidade(capitao.nacionalidade()) + " · Porto de origem: "
							+ nomePorto(catalogo, capitao.portoOrigem()));
			origemLabel.setFont(fonteBase(Font.PLAIN, 10.5f));
			origemLabel.setForeground(p.suave());
			origemLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			jogadorLabel.setFont(fonteBase(Font.PLAIN, 9.5f));
			jogadorLabel.setForeground(p.ouro());
			jogadorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
			jogadorLabel.setVisible(false);
			textos.add(nomeLabel);
			textos.add(Box.createVerticalStrut(2));
			textos.add(jogadorLabel);
			textos.add(Box.createVerticalStrut(2));
			textos.add(origemLabel);
			situacaoTexto.setAlignmentX(Component.LEFT_ALIGNMENT);
			textos.add(situacaoTexto);
			identidade.add(textos, BorderLayout.CENTER);
			corpo.add(identidade);
			corpo.add(Box.createVerticalStrut(9));

			PericiasView pericias = new PericiasView(capitao.pericias());
			pericias.setAlignmentX(Component.LEFT_ALIGNMENT);
			corpo.add(pericias);
			corpo.add(Box.createVerticalStrut(8));

			CaixaHabilidade caixa = new CaixaHabilidade();
			JLabel titulo = new JLabel("HABILIDADE ESPECIAL");
			titulo.setFont(fonteComEspacamento(Font.BOLD, 9.5f, 0.07f));
			titulo.setForeground(p.ouro());
			titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(titulo);
			caixa.add(Box.createVerticalStrut(2));
			TextoQuebrado habilidade = new TextoQuebrado(capitao.habilidadeEspecial(), fonteBase(Font.PLAIN, 10.5f),
					p.texto());
			habilidade.setAlignmentX(Component.LEFT_ALIGNMENT);
			caixa.add(habilidade);
			HabilidadeCapitao habilidadeCapitao = capitao.habilidade();
			if (habilidadeCapitao != null) {
				boolean aplicavel = habilidadeCapitao.efeitoProvisorioAplicavel();
				statusHabilidade = aplicavel ? "Provisória aplicada" : "Pendente";
				JLabel statusLabel = new JLabel(statusHabilidade);
				statusLabel.setFont(fonteBase(Font.BOLD, 9.5f));
				statusLabel.setForeground(aplicavel ? p.ouro() : p.suave());
				statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
				String motivo = habilidadeCapitao.motivoPlaceholder();
				if (!motivo.isEmpty()) {
					statusLabel.setToolTipText(motivo);
				}
				caixa.add(Box.createVerticalStrut(2));
				caixa.add(statusLabel);
			}
			corpo.add(caixa);
			add(corpo, BorderLayout.CENTER);
		}

		void definirJogador(String nome, String situacao, String cacadoPorTexto) {
			nomeJogador = nome;
			emJogo = nome != null && !nome.isBlank();
			Paleta p = Paleta.atual();
			if (emJogo) {
				jogadorLabel.setText(nome);
				jogadorLabel.setVisible(true);
				situacaoPirata = situacao == null || situacao.isBlank() ? "—" : situacao;
				cacadoPor = cacadoPorTexto == null || cacadoPorTexto.isBlank() ? "nenhuma nação" : cacadoPorTexto;
				String texto = situacaoPirata + " · Caçado por: " + cacadoPor;
				boolean pirata = "Pirata".equals(situacaoPirata);
				situacaoTexto.definir(texto, fonteBase(Font.BOLD, 10f), pirata ? p.vermelho() : p.suave());
				BufferedImage imagem = pirata
						? ArtesMermar.retratoCapitaoPirata(catalogoDoCartao, capitaoDoCartao.id(),
								capitaoDoCartao.nome(), capitaoDoCartao.nacionalidade().name())
						: retratoNormal;
				retrato.definirRetrato(capitaoDoCartao.nome(), imagem);
				setToolTipText("Capitão em jogo — " + nome + " · " + texto);
			} else {
				jogadorLabel.setText("");
				jogadorLabel.setVisible(false);
				situacaoPirata = "";
				cacadoPor = "";
				situacaoTexto.definir("", fonteBase(Font.BOLD, 10f), p.suave());
				retrato.definirRetrato(capitaoDoCartao.nome(), retratoNormal);
				setToolTipText(null);
			}
			revalidate();
			repaint();
		}

		void definirEsmaecido(boolean novoEstado) {
			esmaecido = novoEstado;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Paleta p = Paleta.atual();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(p.cartao());
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.setColor(emJogo ? p.ouro() : p.borda());
			g2.setStroke(new BasicStroke(emJogo ? 1.8f : 1f));
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
			g2.dispose();
			super.paintComponent(g);
		}

		@Override
		public void paint(Graphics g) {
			if (!esmaecido) {
				super.paint(g);
				return;
			}
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setComposite(AlphaComposite.SrcOver.derive((float) OPACIDADE_ESMAECIDO));
			super.paint(g2);
			g2.dispose();
		}
	}

	private static final class CaixaHabilidade extends JPanel {

		private static final long serialVersionUID = 1L;

		CaixaHabilidade() {
			setOpaque(false);
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setBorder(BorderFactory.createEmptyBorder(6, 9, 6, 8));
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

	private static final class RetratoView extends JComponent {

		private static final long serialVersionUID = 1L;

		private String inicial = "?";
		private BufferedImage retrato;

		RetratoView() {
			setPreferredSize(new Dimension(72, 72));
			setMinimumSize(new Dimension(72, 72));
			setMaximumSize(new Dimension(72, 72));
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
				g2.setFont(new Font(Font.SERIF, Font.PLAIN, 20));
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

	private static final class PericiasView extends JComponent {

		private static final long serialVersionUID = 1L;

		private final int[] valores = new int[4];

		PericiasView(Pericias pericias) {
			setOpaque(false);
			if (pericias != null) {
				valores[0] = pericias.navegacao();
				valores[1] = pericias.rastrear();
				valores[2] = pericias.lideranca();
				valores[3] = pericias.influencia();
			}
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(220, 38);
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, 38);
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
				g2.setFont(fonteBase(Font.BOLD, 14f));
				g2.setColor(p.ouro());
				desenharCentrado(g2, String.valueOf(valores[i]), centro, 16);
				g2.setFont(fonteBase(Font.PLAIN, 9f));
				g2.setColor(p.suave());
				desenharCentrado(g2, PERICIAS_ROTULOS[i], centro, 32);
			}
			g2.dispose();
		}
	}

	private static final class TextoQuebrado extends JComponent {

		private static final long serialVersionUID = 1L;
		private static final int LARGURA_PADRAO = 220;

		private String texto = "";
		private Font fonte = fonteBase(Font.PLAIN, 10.5f);
		private Color cor = Paleta.atual().texto();

		TextoQuebrado(String texto, Font fonte, Color cor) {
			setOpaque(false);
			definir(texto, fonte, cor);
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
			Color vermelho) {

		static Paleta atual() {
			Color base = corOu("Panel.background", new Color(0x2B2B2B));
			Color texto = corOu("Label.foreground", new Color(0xDDE3EA));
			boolean escuro = luminancia(base) < 0.5;
			Color cartao = escuro ? misturar(base, new Color(0x18302C), 0.30)
					: misturar(base, Color.WHITE, 0.65);
			Color cartaoInterno = misturar(cartao, escuro ? Color.WHITE : Color.BLACK, 0.07);
			Color borda = misturar(cartao, texto, escuro ? 0.16 : 0.18);
			Color suave = misturar(texto, cartao, 0.42);
			Color ouro = escuro ? new Color(0xD9B45F) : new Color(0x946F17);
			Color vermelho = new Color(0xC6544D);
			return new Paleta(cartao, cartaoInterno, borda, texto, suave, ouro, vermelho);
		}

		private static Color corOu(String chave, Color padrao) {
			Color cor = UIManager.getColor(chave);
			return cor == null ? padrao : cor;
		}

		private static double luminancia(Color cor) {
			return (0.299 * cor.getRed() + 0.587 * cor.getGreen() + 0.114 * cor.getBlue()) / 255.0;
		}

		private static Color misturar(Color a, Color b, double pesoB) {
			double p = Math.max(0, Math.min(1, pesoB));
			int r = (int) Math.round(a.getRed() * (1 - p) + b.getRed() * p);
			int g = (int) Math.round(a.getGreen() * (1 - p) + b.getGreen() * p);
			int bl = (int) Math.round(a.getBlue() * (1 - p) + b.getBlue() * p);
			return new Color(r, g, bl);
		}
	}

	private static Font fonteBase(int estilo, float tamanho) {
		Font base = UIManager.getFont("Label.font");
		if (base == null) {
			base = new Font(Font.SANS_SERIF, estilo, Math.round(tamanho));
		}
		return base.deriveFont(estilo, tamanho);
	}

	private static Font fonteComEspacamento(int estilo, float tamanho, float tracking) {
		java.util.Map<TextAttribute, Object> atributos = new java.util.HashMap<>();
		atributos.put(TextAttribute.TRACKING, tracking);
		return fonteBase(estilo, tamanho).deriveFont(atributos);
	}

	private static void desenharCentrado(Graphics2D g2, String texto, int centroX, int baseY) {
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(texto, centroX - fm.stringWidth(texto) / 2, baseY);
	}
}
