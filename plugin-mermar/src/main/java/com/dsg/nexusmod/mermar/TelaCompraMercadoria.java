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
import java.awt.geom.RoundRectangle2D;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.aplicacao.previsao.Disponibilidade;
import com.dsg.nexusmod.mermar.aplicacao.previsao.PrevisaoPorto;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.InterpretacaoPrecoCompra;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

/**
 * Tela dedicada de compra de mercadorias no porto. Ao abrir, consulta a oferta
 * secreta uma vez (quando o jogador pode operar), mostra as cargas agrupadas
 * por mercadoria com quantidade e preço e envia a compra ao confirmar; a
 * confirmação aplicada ou o cancelamento devolvem o jogador ao tabuleiro.
 */
final class TelaCompraMercadoria extends TelaComercioPorto {

	private static final long serialVersionUID = 1L;
	private static final int LARGURA_CARTAO = 310;
	private static final int ALTURA_CARTAO = 178;
	private static final int COLUNAS = 3;

	record GrupoCompra(String chave, String mercadoria, String nome, List<String> ids) {
	}

	private final List<GrupoCompra> grupos = new ArrayList<>();
	private final Map<String, Integer> selecao = new LinkedHashMap<>();
	private final Map<String, CartaoCompra> cartoes = new LinkedHashMap<>();
	private final JPanel areaCartoes = new JPanel(new BorderLayout());
	private final JPanel painelCartoes = new JPanel();
	private final JPanel painelMensagem = new JPanel();
	private final JScrollPane rolagemCartoes;
	private final EstiloComercioPorto.BotaoPorto botaoConsultar = new EstiloComercioPorto.BotaoPorto(
			"CONSULTAR OFERTA", true);
	private final PainelPorao painelPorao = new PainelPorao();
	private final PainelResumoCompra painelResumo = new PainelResumoCompra();
	private String assinatura = "";
	private boolean consultando;
	private boolean consultaSolicitada;
	private boolean ofertaAnunciada;

	TelaCompraMercadoria(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoVoltar) {
		super(catalogo, enviador, fonte, aoVoltar, "CONFIRMAR COMPRA");
		painelCartoes.setOpaque(false);
		rolagemCartoes = new JScrollPane(painelCartoes);
		rolagemCartoes.setBorder(null);
		rolagemCartoes.setOpaque(false);
		rolagemCartoes.getViewport().setOpaque(false);
		rolagemCartoes.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagemCartoes.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagemCartoes.getVerticalScrollBar().setUnitIncrement(16);

		areaCartoes.setOpaque(false);
		areaCartoes.add(rolagemCartoes, BorderLayout.CENTER);

		painelMensagem.setLayout(new BoxLayout(painelMensagem, BoxLayout.Y_AXIS));
		painelMensagem.setOpaque(false);
		botaoConsultar.setName("consultarOferta");
		botaoConsultar.addActionListener(evento -> consultarOferta());

		JLabel legenda = new JLabel(textoLegenda(), SwingConstants.CENTER);
		legenda.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 12f));
		legenda.setForeground(new Color(0xE2D3B2));

		JPanel centro = new JPanel(new BorderLayout(0, 4));
		centro.setOpaque(false);
		centro.add(areaCartoes, BorderLayout.CENTER);
		centro.add(legenda, BorderLayout.SOUTH);
		definirCentro(centro);

		JPanel rodape = new JPanel(new BorderLayout(16, 0));
		rodape.setOpaque(false);
		rodape.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
		painelPorao.setPreferredSize(new Dimension(380, 142));
		painelResumo.setPreferredSize(new Dimension(600, 142));
		rodape.add(painelPorao, BorderLayout.WEST);
		rodape.add(painelResumo, BorderLayout.CENTER);
		definirRodape(rodape);
		atualizarSelecaoUI();
	}

	@Override
	protected boolean ehTelaCompra() {
		return true;
	}

	@Override
	protected String textoLegenda() {
		return "Preço conforme a oferta consultada  •  Comprar carga custa 1 Ação  •  Confirmar retorna ao tabuleiro";
	}

	@Override
	protected void aoAtualizar() {
		List<GrupoCompra> novos = montarGrupos();
		String novaAssinatura = assinatura(novos);
		boolean mudou = !novaAssinatura.equals(assinatura);
		grupos.clear();
		grupos.addAll(novos);
		assinatura = novaAssinatura;
		ajustarSelecao();
		if (mudou) {
			reconstruirCartoes();
		}
		if (compraEmAndamento && !oferta.isEmpty()) {
			consultando = false;
			if (!ofertaAnunciada) {
				ofertaAnunciada = true;
				mostrarFeedback("Oferta consultada. Ajuste as quantidades e confirme a compra.",
						EstiloComercioPorto.CREME);
			}
		}
		if (!compraEmAndamento && oferta.isEmpty() && !consultando) {
			ofertaAnunciada = false;
		}
		tentarConsultaAutomatica();
		atualizarSelecaoUI();
		atualizarAreaCartoes();
	}

	private List<GrupoCompra> montarGrupos() {
		Map<String, List<OfertaUi>> porChave = new LinkedHashMap<>();
		for (OfertaUi item : oferta) {
			String mercadoria = item.mercadoria() == null ? "" : item.mercadoria();
			porChave.computeIfAbsent(normalizar(mercadoria), chave -> new ArrayList<>()).add(item);
		}
		List<GrupoCompra> lista = new ArrayList<>();
		for (Map.Entry<String, List<OfertaUi>> entrada : porChave.entrySet()) {
			List<OfertaUi> itens = entrada.getValue();
			String mercadoria = itens.get(0).mercadoria();
			String nome = TokensCarga.nome(mercadoria);
			if (nome == null || nome.isBlank()) {
				nome = "Carga ?";
			}
			List<String> ids = itens.stream().map(OfertaUi::id).toList();
			lista.add(new GrupoCompra(entrada.getKey(), mercadoria, nome, ids));
		}
		return lista;
	}

	private static String assinatura(List<GrupoCompra> lista) {
		StringBuilder builder = new StringBuilder();
		for (GrupoCompra grupo : lista) {
			builder.append(grupo.chave()).append('=').append(String.join(",", grupo.ids())).append(';');
		}
		return builder.toString();
	}

	private static String normalizar(String valor) {
		if (valor == null) {
			return "";
		}
		String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return semAcento.trim().toLowerCase(Locale.ROOT);
	}

	private void ajustarSelecao() {
		List<String> chaves = grupos.stream().map(GrupoCompra::chave).toList();
		selecao.keySet().retainAll(chaves);
		int livre = espacoLivreNoPorao();
		for (GrupoCompra grupo : grupos) {
			int desejado = Math.min(selecao.getOrDefault(grupo.chave(), 0), grupo.ids().size());
			int efetivo = Math.min(desejado, Math.max(0, livre));
			selecao.put(grupo.chave(), efetivo);
			livre -= efetivo;
		}
	}

	private void reconstruirCartoes() {
		painelCartoes.removeAll();
		cartoes.clear();
		if (grupos.isEmpty()) {
			painelCartoes.setPreferredSize(new Dimension(0, 0));
			painelCartoes.revalidate();
			return;
		}
		int linhas = (int) Math.ceil(grupos.size() / (double) COLUNAS);
		painelCartoes.setLayout(new GridLayout(linhas, COLUNAS, 16, 14));
		painelCartoes.setBorder(BorderFactory.createEmptyBorder(6, 28, 6, 28));
		for (GrupoCompra grupo : grupos) {
			CartaoCompra cartao = new CartaoCompra(grupo);
			cartoes.put(grupo.chave(), cartao);
			painelCartoes.add(cartao);
		}
		int largura = COLUNAS * LARGURA_CARTAO + (COLUNAS - 1) * 16 + 56;
		int altura = linhas * ALTURA_CARTAO + (linhas - 1) * 14 + 12;
		painelCartoes.setPreferredSize(new Dimension(largura, altura));
		painelCartoes.revalidate();
		painelCartoes.repaint();
	}

	private void tentarConsultaAutomatica() {
		if (!iniciado() || consultaSolicitada || consultando || poraoOcupadoPorCargaEspecialMissao()) {
			return;
		}
		if (PrevisaoPorto.consultaCompra(contextoOperacaoPorto()).disponivel()) {
			consultarOferta();
		}
	}

	private void consultarOferta() {
		if (consultando) {
			return;
		}
		if (!podeOperar()) {
			mostrarErro(motivoIndisponivel());
			return;
		}
		if (poraoOcupadoPorCargaEspecialMissao()) {
			mostrarErro(mensagemPoraoOcupadoPorMissao());
			return;
		}
		if (compraEmAndamento) {
			mostrarFeedback("A oferta já está consultada.", EstiloComercioPorto.CREME);
			return;
		}
		if (atividadeUsada(AcaoPorto.ATIVIDADE_COMPRAR)) {
			mostrarErro("A compra já foi realizada nesta ação de porto.");
			return;
		}
		consultaSolicitada = true;
		consultando = true;
		enviar(new EventoJogo.ConsultarCompra(), "Consultar oferta");
		atualizarAreaCartoes();
	}

	@Override
	protected boolean aoResultadoAplicado(ObjetoApresentacao resultado) {
		boolean consulta = resultado.getBoolean("consulta").orElse(false);
		if (consulta) {
			consultando = false;
			consultaSolicitada = true;
			return false;
		}
		return true;
	}

	@Override
	protected void aoErroRecebido(String codigo, String mensagem) {
		consultando = false;
		atualizarAreaCartoes();
	}

	@Override
	protected void confirmar() {
		if (!podeOperar()) {
			mostrarErro(motivoIndisponivel());
			return;
		}
		if (poraoOcupadoPorCargaEspecialMissao()) {
			mostrarErro(mensagemPoraoOcupadoPorMissao());
			return;
		}
		if (!compraEmAndamento) {
			if (!consultando) {
				consultarOferta();
			}
			return;
		}
		List<String> ids = idsSelecionados();
		enviar(new EventoJogo.Comprar(ids), ids.isEmpty() ? "Concluir consulta sem comprar" : "Comprar cargas");
	}

	private void atualizarAreaCartoes() {
		areaCartoes.removeAll();
		if (podeOperar() && compraEmAndamento && !grupos.isEmpty()) {
			areaCartoes.add(rolagemCartoes, BorderLayout.CENTER);
		} else {
			montarMensagem();
			areaCartoes.add(painelMensagem, BorderLayout.CENTER);
		}
		areaCartoes.revalidate();
		areaCartoes.repaint();
	}

	private void montarMensagem() {
		painelMensagem.removeAll();
		String texto;
		boolean permitirConsulta = false;
		String motivo = motivoIndisponivel();
		if (!motivo.isBlank()) {
			texto = motivo;
		} else if (poraoOcupadoPorCargaEspecialMissao()) {
			texto = mensagemPoraoOcupadoPorMissao();
		} else if (atividadeUsada(AcaoPorto.ATIVIDADE_COMPRAR)) {
			texto = "A compra já foi realizada nesta ação de porto.";
		} else if (compraEmAndamento && grupos.isEmpty()) {
			texto = "A oferta consultada não contém cargas.";
		} else if (compraEmAndamento) {
			texto = "A oferta está pronta para escolha.";
		} else if (consultando) {
			texto = "Consultando a oferta secreta do porto...";
		} else {
			texto = "Consulte a oferta secreta do porto para revelar as cargas disponíveis.";
			permitirConsulta = podeOperar();
		}
		JLabel mensagem = new JLabel(texto, SwingConstants.CENTER);
		mensagem.setFont(EstiloComercioPorto.fonte(Font.BOLD, 17f));
		mensagem.setForeground(EstiloComercioPorto.CREME);
		mensagem.setAlignmentX(Component.CENTER_ALIGNMENT);
		painelMensagem.add(Box.createVerticalGlue());
		painelMensagem.add(mensagem);
		if (permitirConsulta) {
			painelMensagem.add(Box.createVerticalStrut(14));
			botaoConsultar.setAlignmentX(Component.CENTER_ALIGNMENT);
			botaoConsultar.setEnabled(true);
			painelMensagem.add(botaoConsultar);
		}
		painelMensagem.add(Box.createVerticalGlue());
		painelMensagem.revalidate();
	}

	private void atualizarSelecaoUI() {
		for (CartaoCompra cartao : cartoes.values()) {
			cartao.atualizarEstado();
		}
		painelPorao.repaint();
		painelResumo.atualizar();
		botaoConfirmar.setEnabled(podeOperar() && compraEmAndamento);
		botaoConfirmar.setToolTipText(!botaoConfirmar.isEnabled()
				? "Consulte a oferta antes de confirmar"
				: totalSelecionado() > 0
						? "Confirma a compra das cargas selecionadas"
						: "Sem cargas selecionadas: conclui a consulta descartando a oferta");
	}

	void alterarQuantidade(GrupoCompra grupo, int delta) {
		if (grupo == null) {
			return;
		}
		int atual = selecao.getOrDefault(grupo.chave(), 0);
		Disponibilidade disponibilidade = PrevisaoPorto.adicionarCargaCompra(contextoOperacaoPorto(),
				compraEmAndamento, grupo.ids().size(), atual, totalSelecionado(), delta);
		if (!disponibilidade.disponivel()) {
			if ("LIMITE_OFERTA".equals(disponibilidade.codigo())) {
				mostrarErro("Só há " + grupo.ids().size() + " unidade(s) de " + grupo.nome() + " na oferta.");
			} else {
				mostrarErro(disponibilidade.motivo());
			}
			return;
		}
		int novo = Math.max(0, atual + delta);
		selecao.put(grupo.chave(), novo);
		atualizarSelecaoUI();
	}

	private int totalSelecionado() {
		int total = 0;
		for (GrupoCompra grupo : grupos) {
			total += selecao.getOrDefault(grupo.chave(), 0);
		}
		return total;
	}

	int precoUnitario(GrupoCompra grupo) {
		if (grupo == null) {
			return 0;
		}
		int quantidade = selecao.getOrDefault(grupo.chave(), 0);
		return PrevisaoPorto.precoCompraUnitario(interpretacaoPreco, grupo.ids().size(),
				Math.max(1, quantidade));
	}

	private int custoGrupo(GrupoCompra grupo) {
		return PrevisaoPorto.custoCompra(selecao.getOrDefault(grupo.chave(), 0), precoUnitario(grupo));
	}

	int totalCompra() {
		int total = 0;
		for (GrupoCompra grupo : grupos) {
			total += custoGrupo(grupo);
		}
		return total;
	}

	private List<String> idsSelecionados() {
		List<String> ids = new ArrayList<>();
		for (GrupoCompra grupo : grupos) {
			int quantidade = selecao.getOrDefault(grupo.chave(), 0);
			for (int i = 0; i < quantidade && i < grupo.ids().size(); i++) {
				ids.add(grupo.ids().get(i));
			}
		}
		return ids;
	}

	String resumoItens() {
		List<String> partes = new ArrayList<>();
		for (GrupoCompra grupo : grupos) {
			int quantidade = selecao.getOrDefault(grupo.chave(), 0);
			if (quantidade > 0) {
				partes.add(quantidade + "x " + grupo.nome() + " (-" + custoGrupo(grupo) + " Ouro)");
			}
		}
		return partes.isEmpty() ? "Nenhuma carga selecionada." : String.join("  •  ", partes);
	}

	String resumoValores() {
		int total = totalCompra();
		int restante = ouro - total;
		String ouroTexto = restante < 0 ? "insuficiente" : EstiloComercioPorto.numero(restante);
		int espacoFinal = Math.min(capacidade, carga.size() + totalSelecionado());
		return "Ouro Restante: " + ouroTexto + "  •  Espaço Final: " + espacoFinal + " / " + capacidade;
	}

	List<GrupoCompra> grupos() {
		return List.copyOf(grupos);
	}

	int quantidadeSelecionada(GrupoCompra grupo) {
		return grupo == null ? 0 : selecao.getOrDefault(grupo.chave(), 0);
	}

	boolean consultando() {
		return consultando;
	}

	private final class CartaoCompra extends JPanel {

		private static final long serialVersionUID = 1L;
		private final transient GrupoCompra grupo;
		private final EstiloComercioPorto.BotaoPorto botaoMenos = new EstiloComercioPorto.BotaoPorto("-",
				false, true);
		private final EstiloComercioPorto.BotaoPorto botaoMais = new EstiloComercioPorto.BotaoPorto("+",
				false, true);
		private final EstiloComercioPorto.BotaoPorto botaoComprar = new EstiloComercioPorto.BotaoPorto(
				"COMPRAR", true);
		private final JLabel quantidadeLabel = new JLabel("0", SwingConstants.CENTER);

		CartaoCompra(GrupoCompra grupo) {
			this.grupo = grupo;
			setLayout(null);
			setOpaque(false);
			setPreferredSize(new Dimension(LARGURA_CARTAO, ALTURA_CARTAO));
			setMinimumSize(new Dimension(240, 150));
			botaoMenos.setName("comprarMenos");
			botaoMais.setName("comprarMais");
			botaoComprar.setName("comprarCarta");
			quantidadeLabel.setName("comprarQuantidade");
			quantidadeLabel.setOpaque(false);
			quantidadeLabel.setForeground(EstiloComercioPorto.CREME);
			quantidadeLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
			botaoMenos.addActionListener(evento -> alterarQuantidade(grupo, -1));
			botaoMais.addActionListener(evento -> alterarQuantidade(grupo, 1));
			botaoComprar.addActionListener(evento -> alterarQuantidade(grupo, 1));
			add(botaoMenos);
			add(quantidadeLabel);
			add(botaoMais);
			add(botaoComprar);
		}

		@Override
		public void doLayout() {
			int largura = getWidth();
			int altura = getHeight();
			int yQuantidade = altura - 78;
			botaoMenos.setBounds(largura - 124, yQuantidade, 28, 26);
			quantidadeLabel.setBounds(largura - 92, yQuantidade, 44, 26);
			botaoMais.setBounds(largura - 46, yQuantidade, 28, 26);
			botaoComprar.setBounds(largura - 178, altura - 44, 160, 30);
		}

		void atualizarEstado() {
			int quantidade = selecao.getOrDefault(grupo.chave(), 0);
			quantidadeLabel.setText(String.valueOf(quantidade));
			boolean pode = podeOperar() && compraEmAndamento;
			boolean podeAdicionar = pode && quantidade < grupo.ids().size()
					&& totalSelecionado() < espacoLivreNoPorao();
			botaoMenos.setEnabled(pode && quantidade > 0);
			botaoMais.setEnabled(podeAdicionar);
			botaoComprar.setEnabled(podeAdicionar);
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoPergaminho(g2, largura, altura);
			int token = Math.max(52, Math.min(94, altura - 76));
			EstiloComercioPorto.desenharToken(g2, grupo.mercadoria(), 14, (altura - token) / 2 - 4, token);
			int textoX = 118;
			int larguraTexto = Math.max(60, largura - textoX - 14);
			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 17f);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			String nome = grupo.nome().toUpperCase(Locale.ROOT);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, nome, fonteNome, larguraTexto), textoX, 33);
			Font fontePreco = EstiloComercioPorto.fonte(Font.BOLD, 13f);
			g2.setFont(fontePreco);
			g2.setColor(EstiloComercioPorto.TINTA);
			String preco = "Preço: " + precoUnitario(grupo) + " Ouro";
			g2.drawString(preco, textoX, 57);
			int xMoeda = textoX + g2.getFontMetrics().stringWidth(preco) + 10;
			EstiloComercioPorto.desenharMoeda(g2, xMoeda, 52, 6);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			g2.drawString("Disponível: " + grupo.ids().size(), textoX, 78);
			RoundRectangle2D caixa = new RoundRectangle2D.Double(largura - 92, altura - 78, 44, 26, 6, 6);
			g2.setColor(new Color(0x3A2412));
			g2.fill(caixa);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new java.awt.BasicStroke(1f));
			g2.draw(caixa);
			g2.dispose();
		}
	}

	private final class PainelPorao extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelPorao() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			g2.setColor(EstiloComercioPorto.CREME);
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
			g2.drawString("SEU PORÃO DE CARGA (" + carga.size() + " / " + capacidade + "):", 6, 20);
			int totalSlots = Math.max(1, Math.min(6, Math.max(capacidade, carga.size())));
			int espacamento = 8;
			int larguraSlot = Math.max(40, (largura - 12 - espacamento * (totalSlots - 1)) / totalSlots);
			int ySlot = 30;
			int alturaSlot = Math.max(64, altura - ySlot - 6);
			for (int i = 0; i < totalSlots; i++) {
				int x = 6 + i * (larguraSlot + espacamento);
				RoundRectangle2D slot = new RoundRectangle2D.Double(x, ySlot, larguraSlot, alturaSlot, 10, 10);
				g2.setColor(EstiloComercioPorto.cor(0x120A05, 160));
				g2.fill(slot);
				g2.setColor(EstiloComercioPorto.OURO_ESCURO);
				g2.setStroke(new java.awt.BasicStroke(1.2f));
				g2.draw(slot);
				if (i < carga.size()) {
					CargaUi item = carga.get(i);
					int tamanho = Math.min(46, Math.max(20, larguraSlot - 14));
					EstiloComercioPorto.desenharToken(g2, item.mercadoria(),
							x + (larguraSlot - tamanho) / 2, ySlot + 6, tamanho);
					g2.setColor(EstiloComercioPorto.CREME);
					Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f);
					g2.setFont(fonte);
					String nome = item.nome().isBlank() ? "Carga ?" : item.nome();
					g2.drawString(EstiloComercioPorto.textoQueCabe(g2, nome, fonte, larguraSlot - 6), x + 3,
							ySlot + alturaSlot - 8);
				} else {
					g2.setColor(new Color(0xD8C9A8));
					g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 24f));
					EstiloComercioPorto.textoCentralizado(g2, "+", x + larguraSlot / 2,
							ySlot + alturaSlot / 2 + 4);
					g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f));
					EstiloComercioPorto.textoCentralizado(g2, "NOVO", x + larguraSlot / 2,
							ySlot + alturaSlot - 10);
				}
			}
			g2.dispose();
		}
	}

	private final class PainelResumoCompra extends JPanel {

		private static final long serialVersionUID = 1L;
		private final JLabel itensLabel = new JLabel("Nenhuma carga selecionada.", SwingConstants.CENTER);
		private final JLabel valoresLabel = new JLabel(" ", SwingConstants.CENTER);

		PainelResumoCompra() {
			setOpaque(false);
			setLayout(new BorderLayout(0, 2));
			setBorder(BorderFactory.createEmptyBorder(11, 22, 9, 22));
			JLabel titulo = new JLabel("RESUMO DA COMPRA:", SwingConstants.CENTER);
			titulo.setFont(EstiloComercioPorto.fonte(Font.BOLD, 16f));
			titulo.setForeground(EstiloComercioPorto.TINTA);
			titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
			itensLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12.5f));
			itensLabel.setForeground(EstiloComercioPorto.TINTA);
			itensLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			valoresLabel.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
			valoresLabel.setForeground(EstiloComercioPorto.TINTA_SUAVE);
			valoresLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
			JPanel textos = new JPanel();
			textos.setOpaque(false);
			textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
			textos.add(titulo);
			textos.add(Box.createVerticalStrut(2));
			textos.add(itensLabel);
			textos.add(Box.createVerticalStrut(2));
			textos.add(valoresLabel);
			add(textos, BorderLayout.CENTER);
			JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
			botoes.setOpaque(false);
			botoes.add(botaoConfirmar);
			botoes.add(botaoVoltar);
			add(botoes, BorderLayout.SOUTH);
		}

		void atualizar() {
			itensLabel.setText(resumoItens());
			valoresLabel.setText(resumoValores());
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			EstiloComercioPorto.pintarPergaminho(g2, getWidth(), getHeight());
			g2.dispose();
		}
	}
}
