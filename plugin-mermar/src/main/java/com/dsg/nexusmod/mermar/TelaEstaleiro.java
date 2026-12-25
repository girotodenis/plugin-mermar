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
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.ArmasEspeciais;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.LocalImpacto;
import com.dsg.nexusmod.mermar.dominio.Navio;
import com.dsg.nexusmod.mermar.dominio.NaviosIniciais;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.PoliticaTrocaNavio;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoModificacao;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

/**
 * Tela dedicada do estaleiro no porto. Segue o visual das telas de comércio
 * (madeira, pergaminho e fichas recortadas das folhas de arte) e permite
 * reparar danos, contratar tripulação, comprar embarcação com comparativo de
 * troca, instalar modificações e negociar armas especiais. Os serviços
 * escolhidos ficam no carrinho, com total e saldo no rodapé, e são aplicados em
 * sequência ao confirmar; a tela permanece aberta para os demais serviços da
 * mesma ação de porto.
 */
final class TelaEstaleiro extends TelaComercioPorto {

	private static final long serialVersionUID = 1L;
	private static final int CUSTO_REPARO_POR_PONTO = 2;
	private static final int CUSTO_MODIFICACAO_PADRAO = 3;
	private static final int CUSTO_COMPRA_ARMA = 3;
	private static final int VALOR_VENDA_ARMA = 1;
	private static final int LIMITE_MODIFICACOES = TipoModificacao.LIMITE_POR_EMBARCACAO;
	private static final List<LocalImpacto> LOCAIS_REPARO = List.of(
			LocalImpacto.CASCO, LocalImpacto.MASTROS, LocalImpacto.CARGA, LocalImpacto.CANHOES);
	private static final List<TipoNavio> NAVIOS_COMPRAVEIS = List.of(
			TipoNavio.ESCUNA, TipoNavio.CARAVELA, TipoNavio.FRAGATA, TipoNavio.GALEAO);
	private static final String CHAVE_COMPRAR_NAVIO = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_COMPRAR_NAVIO);
	private static final String CHAVE_REPARAR = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_REPARAR);
	private static final String CHAVE_MODIFICACAO = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_MODIFICACAO);
	private static final String CHAVE_REATIVAR_CASCO = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_REATIVAR_CASCO);
	private static final String CHAVE_ARMA_ESPECIAL = AcaoPorto.chaveEstaleiro(AcaoPorto.SERVICO_ARMA_ESPECIAL);
	private static final String CHAVE_TRIPULACAO = AcaoPorto.ATIVIDADE_RECRUTAR;
	private static final int ORDEM_NAVIO = 0;
	private static final int ORDEM_REPARO = 1;
	private static final int ORDEM_TRIPULACAO = 2;
	private static final int ORDEM_MODIFICACAO = 3;
	private static final int ORDEM_REATIVACAO = 4;
	private static final int ORDEM_ARMA = 5;

	private static final class ItemCarrinho {

		final String chaveServico;
		final String chaveSelecao;
		final String rotulo;
		final int custo;
		final int ordem;
		final String referencia;
		final int quantidade;
		final JsonObject comando;

		ItemCarrinho(String chaveServico, String chaveSelecao, String rotulo, int custo, int ordem,
				String referencia, int quantidade, JsonObject comando) {
			this.chaveServico = chaveServico;
			this.chaveSelecao = chaveSelecao;
			this.rotulo = rotulo;
			this.custo = custo;
			this.ordem = ordem;
			this.referencia = referencia;
			this.quantidade = quantidade;
			this.comando = comando;
		}
	}

	private final Map<LocalImpacto, CartaoReparo> cartoesReparo = new EnumMap<>(LocalImpacto.class);
	private final Map<TipoModificacao, CartaoModificacao> cartoesModificacao = new EnumMap<>(TipoModificacao.class);
	private final Map<TipoNavio, CartaoNavio> cartoesNavio = new EnumMap<>(TipoNavio.class);
	private final Map<ArmasEspeciais.Tipo, CartaoArma> cartoesArma = new EnumMap<>(ArmasEspeciais.Tipo.class);
	private final Map<TipoNavio, Navio> modelosNavio = new EnumMap<>(TipoNavio.class);
	private final Map<String, Carta> cartasArmaPorId = new HashMap<>();
	private final Map<ArmasEspeciais.Tipo, String> idCompraArma = new EnumMap<>(ArmasEspeciais.Tipo.class);
	private final Map<String, ItemCarrinho> carrinho = new LinkedHashMap<>();
	private final List<ItemCarrinho> filaEnvio = new ArrayList<>();
	private final Set<String> servicosConcluidos = new java.util.HashSet<>();
	private final PainelResumoNavio painelResumoNavio = new PainelResumoNavio();
	private final PainelCarrinho painelCarrinho = new PainelCarrinho();
	private final CardLayout cartasNavio = new CardLayout();
	private final JPanel painelNavios = new JPanel(cartasNavio);
	private final PainelDetalhesNavio painelDetalhesNavio = new PainelDetalhesNavio();
	private CartaoTripulacao cartaoTripulacao;
	private ItemCarrinho itemEmEnvio;
	private boolean aplicando;
	private boolean avisoDescarte;
	private TipoNavio navioDetalhe;

	private String navioTipo = "";
	private int navioRigidez;
	private int navioCarga;
	private int navioTripulacao;
	private int navioCanhoes;
	private int navioManobrabilidade;
	private final Map<LocalImpacto, Integer> danos = new EnumMap<>(LocalImpacto.class);
	private final Map<LocalImpacto, Integer> maxDanos = new EnumMap<>(LocalImpacto.class);
	private final Set<TipoModificacao> modificacoes = EnumSet.noneOf(TipoModificacao.class);
	private List<String> armasEspeciais = List.of();
	private boolean cascoReforcadoUsado;
	private TipoModificacao modificacaoDoPorto;
	private boolean modificacaoDoPortoRevelada;
	private int corJogador;
	private int custoModificacao = CUSTO_MODIFICACAO_PADRAO;
	private int custoReativacaoCasco = TipoModificacao.CUSTO_REATIVACAO_CASCO;
	private int pontosGratuitosReparo;
	private int pontosReparoGratuitosUsadosServidor;
	private int valorVendaNavioAtual;

	TelaEstaleiro(Catalogo catalogo, Enviador enviador, BarramentoRede barramento, Runnable aoVoltar) {
		super(catalogo, enviador, barramento, aoVoltar, "CONFIRMAR MODIFICAÇÕES");
		botaoConfirmar.setName("confirmarEstaleiro");
		botaoConfirmar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		botaoConfirmar.setToolTipText("Aplica os serviços selecionados no carrinho");
		botaoVoltar.setText("SAIR DO ESTALEIRO");
		botaoVoltar.setName("sairEstaleiro");
		botaoVoltar.setToolTipText("Volta ao tabuleiro");
		feedbackLabel.setText("Escolha os serviços, confira o total no rodapé e confirme as modificações.");
		prepararCatalogos();

		JPanel colunas = new JPanel(new GridLayout(1, 3, 8, 0));
		colunas.setOpaque(false);
		colunas.add(criarSecaoReparos());
		colunas.add(criarSecaoModificacoes());
		colunas.add(criarSecaoNavios());

		JPanel centro = new JPanel(new BorderLayout(0, 8));
		centro.setOpaque(false);
		centro.add(colunas, BorderLayout.CENTER);
		centro.add(criarSecaoArmas(), BorderLayout.SOUTH);
		definirCentro(centro);

		JPanel rodape = new JPanel(new BorderLayout(12, 0));
		rodape.setOpaque(false);
		rodape.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
		painelResumoNavio.setPreferredSize(new Dimension(400, 64));
		painelCarrinho.setPreferredSize(new Dimension(340, 64));
		rodape.add(painelResumoNavio, BorderLayout.WEST);
		rodape.add(painelCarrinho, BorderLayout.CENTER);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 14));
		botoes.setOpaque(false);
		botoes.add(botaoConfirmar);
		botoes.add(botaoVoltar);
		rodape.add(botoes, BorderLayout.EAST);
		definirRodape(rodape);
	}

	private void prepararCatalogos() {
		for (TipoNavio tipo : NAVIOS_COMPRAVEIS) {
			Navio modelo = catalogo.navioPorTipo(tipo).orElse(null);
			if (modelo == null) {
				try {
					modelo = NaviosIniciais.criarDoTipo("MODELO-" + tipo.name(), tipo);
				} catch (RuntimeException e) {
					modelo = null;
				}
			}
			if (modelo != null) {
				modelosNavio.put(tipo, modelo);
			}
		}
		for (Carta carta : catalogo.cartas(TipoCarta.ARMA_ESPECIAL)) {
			cartasArmaPorId.put(carta.id(), carta);
			ArmasEspeciais.classificarEstruturado(carta).ifPresent(tipo ->
					idCompraArma.putIfAbsent(tipo, carta.id()));
		}
	}

	private JPanel criarSecaoReparos() {
		JPanel cartoes = new JPanel();
		cartoes.setOpaque(false);
		cartoes.setLayout(new BoxLayout(cartoes, BoxLayout.Y_AXIS));
		cartoes.setBorder(BorderFactory.createEmptyBorder(2, 2, 4, 2));
		boolean primeiro = true;
		for (LocalImpacto local : LOCAIS_REPARO) {
			if (!primeiro) {
				cartoes.add(Box.createVerticalStrut(5));
			}
			primeiro = false;
			CartaoReparo cartao = new CartaoReparo(local);
			cartoesReparo.put(local, cartao);
			cartoes.add(cartao);
			if (local == LocalImpacto.MASTROS) {
				cartoes.add(Box.createVerticalStrut(5));
				cartaoTripulacao = new CartaoTripulacao();
				cartoes.add(cartaoTripulacao);
			}
		}
		return new SecaoEstaleiro("REPAROS E MANUTENÇÃO", rolagem(cartoes));
	}

	private JPanel criarSecaoModificacoes() {
		JPanel cartoes = new JPanel();
		cartoes.setOpaque(false);
		cartoes.setLayout(new BoxLayout(cartoes, BoxLayout.Y_AXIS));
		cartoes.setBorder(BorderFactory.createEmptyBorder(2, 2, 4, 2));
		boolean primeiro = true;
		for (TipoModificacao tipo : TipoModificacao.values()) {
			if (!primeiro) {
				cartoes.add(Box.createVerticalStrut(4));
			}
			primeiro = false;
			CartaoModificacao cartao = new CartaoModificacao(tipo);
			cartoesModificacao.put(tipo, cartao);
			cartoes.add(cartao);
		}
		return new SecaoEstaleiro("MODIFICAÇÕES DO NAVIO", rolagem(cartoes));
	}

	private JPanel criarSecaoNavios() {
		JPanel cartoes = new JPanel();
		cartoes.setOpaque(false);
		cartoes.setLayout(new BoxLayout(cartoes, BoxLayout.Y_AXIS));
		cartoes.setBorder(BorderFactory.createEmptyBorder(2, 2, 4, 2));
		boolean primeiro = true;
		for (TipoNavio tipo : NAVIOS_COMPRAVEIS) {
			if (!primeiro) {
				cartoes.add(Box.createVerticalStrut(5));
			}
			primeiro = false;
			CartaoNavio cartao = new CartaoNavio(tipo);
			cartoesNavio.put(tipo, cartao);
			cartoes.add(cartao);
		}
		painelNavios.setOpaque(false);
		painelNavios.add(rolagem(cartoes), "lista");
		painelNavios.add(painelDetalhesNavio, "detalhes");
		return new SecaoEstaleiro("COMPRAR EMBARCAÇÃO", painelNavios);
	}

	private JPanel criarSecaoArmas() {
		JPanel cartoes = new JPanel(new GridLayout(1, 3, 8, 0));
		cartoes.setOpaque(false);
		for (ArmasEspeciais.Tipo tipo : ArmasEspeciais.Tipo.values()) {
			CartaoArma cartao = new CartaoArma(tipo);
			cartoesArma.put(tipo, cartao);
			cartoes.add(cartao);
		}
		SecaoEstaleiro secao = new SecaoEstaleiro("ARMAS ESPECIAIS", cartoes);
		secao.setPreferredSize(new Dimension(0, 118));
		return secao;
	}

	private static JScrollPane rolagem(Component conteudo) {
		JScrollPane rolagem = new JScrollPane(conteudo);
		rolagem.setBorder(null);
		rolagem.setOpaque(false);
		rolagem.getViewport().setOpaque(false);
		rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		rolagem.getVerticalScrollBar().setUnitIncrement(16);
		return rolagem;
	}

	@Override
	protected boolean ehTelaCompra() {
		return false;
	}

	@Override
	protected String textoLegenda() {
		return "Reparos: 2 Ouro por ponto  •  Repare quantos pontos e locais desejar";
	}

	@Override
	String statusRodape() {
		return "Estaleiro no porto — monte o carrinho e confirme as modificações.";
	}

	@Override
	protected void aoAtualizar() {
		JsonObject navio = recursos.getObject("navio").orElse(JsonObject.empty());
		navioTipo = navio.getString("tipo").orElse("");
		navioRigidez = inteiro(navio, "rigidez");
		navioCarga = inteiro(navio, "carga");
		navioTripulacao = inteiro(navio, "tripulacao");
		navioCanhoes = inteiro(navio, "canhoes");
		navioManobrabilidade = inteiro(navio, "manobrabilidade");

		danos.clear();
		danos.putAll(lerDanos(recursos.getObject("danos").orElse(JsonObject.empty())));
		maxDanos.clear();
		maxDanos.putAll(lerDanos(recursos.getObject("locaisImpacto").orElse(JsonObject.empty())));
		for (LocalImpacto local : LocalImpacto.values()) {
			maxDanos.computeIfAbsent(local, chave -> 0);
			danos.computeIfAbsent(local, chave -> 0);
			if (maxDanos.get(local) <= 0) {
				maxDanos.put(local, valorInicialEstimado(local));
			}
		}
		modificacoes.clear();
		modificacoes.addAll(lerModificacoes(recursos));
		armasEspeciais = lerArmas(recursos);
		cascoReforcadoUsado = recursos.getBoolean("cascoReforcadoUsado").orElse(false);
		lerModificacaoDoPorto();
		custoModificacao = calcularCustoModificacao();
		custoReativacaoCasco = parametroModificacaoInteiro(TipoModificacao.CASCO_REFORCADO,
				"custo-reativacao", TipoModificacao.CUSTO_REATIVACAO_CASCO);
		pontosGratuitosReparo = calcularPontosGratuitosReparo();
		pontosReparoGratuitosUsadosServidor = Math.max(0,
				inteiro(portoPrivado, "pontosReparoGratuitosUtilizados"));
		corJogador = ArtesMermar.corJogador(publica, meuId);
		valorVendaNavioAtual = calcularValorVendaNavioAtual();

		atualizarInterface();
		painelResumoNavio.repaint();
		revalidate();
		repaint();
	}

	@Override
	protected boolean aoResultadoAplicado(JsonObject resultado) {
		if (!aplicando || itemEmEnvio == null) {
			return false;
		}
		ItemCarrinho aplicado = itemEmEnvio;
		carrinho.remove(chaveCarrinho(aplicado), aplicado);
		if (!CHAVE_REPARAR.equals(aplicado.chaveServico)) {
			servicosConcluidos.add(aplicado.chaveServico);
		}
		if (!filaEnvio.isEmpty()) {
			filaEnvio.remove(0);
		}
		itemEmEnvio = null;
		if (filaEnvio.isEmpty()) {
			aplicando = false;
			filaEnvio.clear();
			atualizarInterface();
		} else {
			enviarProxima();
		}
		return false;
	}

	@Override
	void aoReceber(Envelope envelope) {
		super.aoReceber(envelope);
		if (envelope == null || !aplicando) {
			return;
		}
		if (envelope.tipo() == TipoMensagem.ERRO) {
			interromperEnvio();
			return;
		}
		if (envelope.tipo() == TipoMensagem.RESULTADO_COMANDO) {
			JsonObject resposta = envelope.payload();
			boolean aplicado = resposta.getBoolean("aplicado").orElse(false);
			boolean duplicado = resposta.getBoolean("duplicado").orElse(false);
			if (duplicado && itemEmEnvio != null) {
				ItemCarrinho item = itemEmEnvio;
				carrinho.remove(chaveCarrinho(item), item);
				if (!CHAVE_REPARAR.equals(item.chaveServico)) {
					servicosConcluidos.add(item.chaveServico);
				}
				if (!filaEnvio.isEmpty()) {
					filaEnvio.remove(0);
				}
				itemEmEnvio = null;
				if (filaEnvio.isEmpty()) {
					aplicando = false;
					filaEnvio.clear();
					atualizarInterface();
				} else {
					enviarProxima();
				}
			} else if (!aplicado) {
				interromperEnvio();
			}
		}
	}

	@Override
	protected void confirmar() {
		if (aplicando) {
			return;
		}
		if (!podeOperar()) {
			mostrarErro(motivoIndisponivel());
			return;
		}
		if (carrinho.isEmpty()) {
			mostrarErro("Selecione ao menos um serviço para confirmar.");
			return;
		}
		int total = somaCarrinho();
		if (total > ouro) {
			mostrarErro("Ouro insuficiente: total de " + total + " Ouro, disponível " + ouro + " Ouro.");
			return;
		}
		avisoDescarte = false;
		fecharDetalhesNavio();
		filaEnvio.clear();
		List<ItemCarrinho> selecionados = new ArrayList<>(carrinho.values());
		selecionados.sort(Comparator.comparingInt(item -> item.ordem));
		filaEnvio.addAll(selecionados);
		aplicando = true;
		atualizarInterface();
		enviarProxima();
	}

	@Override
	protected void aoFalhaEnvio(String mensagem) {
		if (aplicando) {
			interromperEnvio();
		}
	}

	@Override
	protected void cancelar() {
		if (aplicando) {
			mostrarErro("Aguarde as operações do carrinho terminarem antes de sair.");
			return;
		}
		if (!carrinho.isEmpty() && !avisoDescarte) {
			avisoDescarte = true;
			atualizarInterface();
			mostrarFeedback("Há alterações pendentes no carrinho. Clique novamente em DESCARTAR E SAIR "
					+ "para descartar ou em CONFIRMAR MODIFICAÇÕES para aplicar.",
					EstiloComercioPorto.CREME);
			return;
		}
		avisoDescarte = false;
		carrinho.clear();
		super.cancelar();
	}

	private void enviarProxima() {
		if (filaEnvio.isEmpty()) {
			aplicando = false;
			atualizarInterface();
			return;
		}
		itemEmEnvio = filaEnvio.get(0);
		atualizarInterface();
		enviar(itemEmEnvio.comando, itemEmEnvio.rotulo);
	}

	private void interromperEnvio() {
		aplicando = false;
		filaEnvio.clear();
		itemEmEnvio = null;
		atualizarInterface();
	}

	private void atualizarInterface() {
		if (!aplicando) {
			podarCarrinho();
		}
		for (CartaoReparo cartao : cartoesReparo.values()) {
			cartao.atualizarEstado();
		}
		if (cartaoTripulacao != null) {
			cartaoTripulacao.atualizarEstado();
		}
		for (CartaoModificacao cartao : cartoesModificacao.values()) {
			cartao.atualizarEstado();
		}
		for (CartaoNavio cartao : cartoesNavio.values()) {
			cartao.atualizarEstado();
		}
		painelDetalhesNavio.atualizar();
		for (CartaoArma cartao : cartoesArma.values()) {
			cartao.atualizarEstado();
		}
		boolean podeConfirmar = podeOperar() && !aplicando && !carrinho.isEmpty()
				&& somaCarrinho() <= ouro;
		botaoConfirmar.setEnabled(podeConfirmar);
		botaoConfirmar.setText(aplicando ? "APLICANDO..." : "CONFIRMAR MODIFICAÇÕES");
		if (aplicando) {
			botaoConfirmar.setToolTipText("Aplicando os serviços selecionados...");
		} else if (carrinho.isEmpty()) {
			botaoConfirmar.setToolTipText("Selecione serviços no estaleiro para confirmar");
		} else if (somaCarrinho() > ouro) {
			botaoConfirmar.setToolTipText("Ouro insuficiente para o total do carrinho");
		} else {
			botaoConfirmar.setToolTipText("Aplica os serviços selecionados no carrinho");
		}
		botaoVoltar.setText(avisoDescarte ? "DESCARTAR E SAIR" : "SAIR DO ESTALEIRO");
		botaoVoltar.setToolTipText(avisoDescarte ? "Clique novamente para descartar o carrinho e sair"
				: "Volta ao tabuleiro");
		if (carrinho.isEmpty()) {
			painelCarrinho.setToolTipText(null);
		} else {
			StringBuilder itens = new StringBuilder("<html>");
			for (ItemCarrinho item : carrinho.values()) {
				int custo = custoAtualItem(item);
				itens.append("• ").append(item.rotulo).append(" (")
						.append(custo < 0 ? "venda +" + (-custo) : custo + " Ouro")
						.append(")<br>");
			}
			itens.append("</html>");
			painelCarrinho.setToolTipText(itens.toString());
		}
		painelCarrinho.repaint();
		painelResumoNavio.repaint();
		revalidate();
		repaint();
	}

	private void podarCarrinho() {
		if (carrinho.isEmpty()) {
			return;
		}
		carrinho.entrySet().removeIf(entrada -> {
			ItemCarrinho item = entrada.getValue();
			if (!CHAVE_REPARAR.equals(item.chaveServico) && servicoUsado(item.chaveServico)) {
				return true;
			}
			if (CHAVE_REPARAR.equals(item.chaveServico)) {
				LocalImpacto local = localPorNome(item.referencia);
				return local == null || danoAtual(local) < item.quantidade;
			}
			if (CHAVE_COMPRAR_NAVIO.equals(item.chaveServico)) {
				TipoNavio tipo = tipoNavioPorNome(item.referencia);
				return tipo == null || tipo.name().equalsIgnoreCase(navioTipo);
			}
			if (CHAVE_MODIFICACAO.equals(item.chaveServico)) {
				TipoModificacao tipo = modificacaoPorNome(item.referencia);
				return tipo == null || modificacoes.contains(tipo) || !modificacaoDoPortoDisponivel(tipo);
			}
			if (CHAVE_REATIVAR_CASCO.equals(item.chaveServico)) {
				return !modificacoes.contains(TipoModificacao.CASCO_REFORCADO) || !cascoReforcadoUsado;
			}
			if (CHAVE_TRIPULACAO.equals(item.chaveServico)) {
				return faltantesTripulacao() <= 0;
			}
			if (CHAVE_ARMA_ESPECIAL.equals(item.chaveServico)) {
				return tipoArmaPorNome(item.referencia) == null;
			}
			return false;
		});
	}

	private boolean servicoUsado(String chaveServico) {
		if (CHAVE_REPARAR.equals(chaveServico)) {
			return false;
		}
		return servicosConcluidos.contains(chaveServico) || atividadeUsada(chaveServico);
	}

	private static String chaveCarrinho(ItemCarrinho item) {
		if (item != null && CHAVE_REPARAR.equals(item.chaveServico)) {
			return CHAVE_REPARAR + ":" + item.referencia;
		}
		return item == null ? "" : item.chaveServico;
	}

	private Map<String, ItemCarrinho> carrinhoCom(ItemCarrinho item) {
		Map<String, ItemCarrinho> copia = new LinkedHashMap<>(carrinho);
		copia.put(chaveCarrinho(item), item);
		return copia;
	}

	private int somaItens(Collection<ItemCarrinho> itens) {
		int gratuitosRestantes = Math.max(0,
				pontosGratuitosReparo - pontosReparoGratuitosUsadosServidor);
		int total = 0;
		for (ItemCarrinho item : itens) {
			if (CHAVE_REPARAR.equals(item.chaveServico)) {
				int gratuitos = Math.min(Math.max(0, item.quantidade), gratuitosRestantes);
				gratuitosRestantes -= gratuitos;
				total += (item.quantidade - gratuitos) * CUSTO_REPARO_POR_PONTO;
			} else {
				total += item.custo;
			}
		}
		return total;
	}

	private int custoReparoEm(ItemCarrinho alvo, Collection<ItemCarrinho> itens) {
		int gratuitosRestantes = Math.max(0,
				pontosGratuitosReparo - pontosReparoGratuitosUsadosServidor);
		for (ItemCarrinho item : itens) {
			if (!CHAVE_REPARAR.equals(item.chaveServico)) {
				continue;
			}
			int gratuitos = Math.min(Math.max(0, item.quantidade), gratuitosRestantes);
			gratuitosRestantes -= gratuitos;
			if (item == alvo) {
				return (item.quantidade - gratuitos) * CUSTO_REPARO_POR_PONTO;
			}
		}
		return alvo.custo;
	}

	private int custoAtualItem(ItemCarrinho item) {
		if (CHAVE_REPARAR.equals(item.chaveServico)) {
			return custoReparoEm(item, carrinho.values());
		}
		return item.custo;
	}

	private int custoReparoPrevisto(LocalImpacto local, int pontos) {
		ItemCarrinho novo = itemReparo(local, pontos);
		return custoReparoEm(novo, carrinhoCom(novo).values());
	}

	private int somaCarrinho() {
		return somaItens(carrinho.values());
	}

	private int totalAPagar() {
		return Math.max(0, somaCarrinho());
	}

	private int saldoAposCompra() {
		return ouro - somaCarrinho();
	}

	private int custoNoCarrinho(String chaveServico) {
		ItemCarrinho item = carrinho.get(chaveServico);
		return item == null ? 0 : custoAtualItem(item);
	}

	private boolean cabeNoOuro(String chaveServico, int custo) {
		if (custo <= 0) {
			return true;
		}
		int totalSemSlot = somaCarrinho() - custoNoCarrinho(chaveServico);
		return totalSemSlot + custo <= ouro;
	}

	private boolean cabeNoOuroReparo(LocalImpacto local, int pontos) {
		ItemCarrinho novo = itemReparo(local, pontos);
		return somaItens(carrinhoCom(novo).values()) <= ouro;
	}

	private boolean estaNoCarrinho(String chaveServico, String chaveSelecao) {
		for (ItemCarrinho item : carrinho.values()) {
			if (Objects.equals(item.chaveServico, chaveServico)
					&& Objects.equals(item.chaveSelecao, chaveSelecao)) {
				return true;
			}
		}
		return false;
	}

	private boolean temNoCarrinho(String chaveServico) {
		for (ItemCarrinho item : carrinho.values()) {
			if (Objects.equals(item.chaveServico, chaveServico)) {
				return true;
			}
		}
		return false;
	}

	private boolean removerServicoDoCarrinho(String chaveServico) {
		return carrinho.values().removeIf(item -> Objects.equals(item.chaveServico, chaveServico));
	}

	private void alternarItem(ItemCarrinho item) {
		if (!podeOperar()) {
			mostrarErro(motivoIndisponivel());
			return;
		}
		if (aplicando) {
			mostrarErro("Aguarde as operações do carrinho terminarem.");
			return;
		}
		avisoDescarte = false;
		String chave = chaveCarrinho(item);
		ItemCarrinho atual = carrinho.get(chave);
		if (atual != null && Objects.equals(atual.chaveSelecao, item.chaveSelecao)) {
			carrinho.remove(chave);
			atualizarInterface();
			mostrarFeedback("Serviço removido do carrinho.", EstiloComercioPorto.CREME);
			return;
		}
		if (servicoUsado(item.chaveServico)) {
			mostrarErro("Este serviço já foi utilizado nesta ação de porto.");
			return;
		}
		if (CHAVE_REPARAR.equals(item.chaveServico) && temNoCarrinho(CHAVE_COMPRAR_NAVIO)) {
			mostrarErro("A nova embarcação vem sem avarias; remova a compra de navio para reparar.");
			return;
		}
		int total = somaItens(carrinhoCom(item).values());
		if (total > ouro) {
			mostrarErro("Ouro insuficiente para adicionar " + item.rotulo + " (total "
					+ total + " Ouro, disponível " + ouro + " Ouro).");
			return;
		}
		boolean removeuReparo = false;
		if (CHAVE_COMPRAR_NAVIO.equals(item.chaveServico)) {
			removeuReparo = removerServicoDoCarrinho(CHAVE_REPARAR);
			carrinho.remove(CHAVE_REATIVAR_CASCO);
		}
		carrinho.put(chave, item);
		atualizarInterface();
		mostrarFeedback(item.rotulo + " adicionado ao carrinho"
				+ (removeuReparo ? " (reparo removido: a nova embarcação vem sem avarias)" : "")
				+ ". Confirme para aplicar.", EstiloComercioPorto.CREME);
	}

	private static LocalImpacto localPorNome(String nome) {
		try {
			return LocalImpacto.valueOf(nome);
		} catch (RuntimeException e) {
			return null;
		}
	}

	private static TipoNavio tipoNavioPorNome(String nome) {
		try {
			return TipoNavio.valueOf(nome);
		} catch (RuntimeException e) {
			return null;
		}
	}

	private static TipoModificacao modificacaoPorNome(String nome) {
		try {
			return TipoModificacao.valueOf(nome);
		} catch (RuntimeException e) {
			return null;
		}
	}

	private static ArmasEspeciais.Tipo tipoArmaPorNome(String nome) {
		try {
			return ArmasEspeciais.Tipo.valueOf(nome);
		} catch (RuntimeException e) {
			return null;
		}
	}

	private void lerModificacaoDoPorto() {
		modificacaoDoPorto = null;
		modificacaoDoPortoRevelada = false;
		JsonObject mesa = publica.getObject("tabuleiro").orElse(publica);
		for (JsonValue valor : mesa.getArray("portos").orElse(JsonArray.empty()).values()) {
			if (!(valor instanceof JsonObject porto) || !portoId.equals(porto.getString("id").orElse(""))) {
				continue;
			}
			JsonObject modificacao = porto.getObject("modificacao").orElse(JsonObject.empty());
			modificacaoDoPortoRevelada = modificacao.getBoolean("revelada").orElse(false);
			String tipoPorto = modificacao.getString("modificacao").orElse("");
			if (modificacaoDoPortoRevelada && !tipoPorto.isBlank()) {
				try {
					modificacaoDoPorto = TipoModificacao.valueOf(tipoPorto.toUpperCase(Locale.ROOT));
				} catch (IllegalArgumentException ignorado) {
					modificacaoDoPorto = null;
				}
			}
			break;
		}
	}

	private Map<LocalImpacto, Integer> lerDanos(JsonObject objeto) {
		Map<LocalImpacto, Integer> lidos = new EnumMap<>(LocalImpacto.class);
		for (LocalImpacto local : LocalImpacto.values()) {
			int valor = inteiro(objeto, local.name());
			if (valor == 0) {
				valor = inteiro(objeto, local.name().toLowerCase(Locale.ROOT));
			}
			lidos.put(local, Math.max(0, valor));
		}
		return lidos;
	}

	private int valorInicialEstimado(LocalImpacto local) {
		return switch (local) {
			case CASCO, MASTROS -> navioRigidez;
			case CARGA -> navioCarga;
			case TRIPULACAO -> navioTripulacao;
			case CANHOES -> navioCanhoes;
		};
	}

	private Set<TipoModificacao> lerModificacoes(JsonObject fonte) {
		Set<TipoModificacao> lidas = EnumSet.noneOf(TipoModificacao.class);
		for (JsonValue valor : fonte.getArray("modificacoes").orElse(JsonArray.empty()).values()) {
			String nome = valor instanceof JsonString texto ? texto.value()
					: valor instanceof JsonObject objeto ? objeto.getString("modificacao").orElse("")
							: "";
			if (nome.isBlank()) {
				continue;
			}
			try {
				lidas.add(TipoModificacao.valueOf(nome.trim().toUpperCase(Locale.ROOT)));
			} catch (IllegalArgumentException ignorado) {
				// modificação desconhecida no catálogo não afeta a tela
			}
		}
		return lidas;
	}

	private List<String> lerArmas(JsonObject fonte) {
		List<String> lidas = new ArrayList<>();
		for (JsonValue valor : fonte.getArray("armasEspeciais").orElse(JsonArray.empty()).values()) {
			String id = valor instanceof JsonString texto ? texto.value()
					: valor instanceof JsonObject objeto ? objeto.getString("id").orElse("") : "";
			if (!id.isBlank()) {
				lidas.add(id);
			}
		}
		return List.copyOf(lidas);
	}

	private int calcularCustoModificacao() {
		JsonObject habilidade = habilidadeDoCapitao();
		if (HabilidadeCapitao.MODIFICACOES_POR_UM_OURO.equalsIgnoreCase(
				habilidade.getString("codigo").orElse(""))) {
			JsonObject parametros = habilidade.getObject("parametros").orElse(JsonObject.empty());
			return Math.max(0, inteiroOuTexto(parametros, "custo", 1));
		}
		return CUSTO_MODIFICACAO_PADRAO;
	}

	private int calcularPontosGratuitosReparo() {
		JsonObject habilidade = habilidadeDoCapitao();
		if (!HabilidadeCapitao.REPARO_GRATUITO_PORTO_INGLES.equalsIgnoreCase(
				habilidade.getString("codigo").orElse(""))) {
			return 0;
		}
		JsonObject parametros = habilidade.getObject("parametros").orElse(JsonObject.empty());
		String nacao = parametros.getString("nacao").orElse("");
		if (!nacao.isBlank() && !nacao.equalsIgnoreCase(portoNacionalidade)) {
			return 0;
		}
		return Math.max(0, inteiroOuTexto(parametros, "pontos", 1));
	}

	private JsonObject habilidadeDoCapitao() {
		return recursos.getObject("capitao").orElse(JsonObject.empty())
				.getObject("habilidade").orElse(JsonObject.empty());
	}

	private int parametroModificacaoInteiro(TipoModificacao tipo, String chave, int padrao) {
		if (catalogo == null) {
			return padrao;
		}
		String valor = catalogo.parametrosModificacao(tipo).get(chave);
		if (valor == null || valor.isBlank()) {
			return padrao;
		}
		try {
			return Integer.parseInt(valor.trim());
		} catch (NumberFormatException e) {
			return padrao;
		}
	}

	private int calcularValorVendaNavioAtual() {
		TipoNavio atual = tipoNavioAtual();
		if (atual == null || !atual.podeVender()) {
			return 0;
		}
		return PoliticaTrocaNavio.PADRAO.valorVendaNavio(atual.precoVenda(), modificacoes.size(),
				danoTotalNaoTripulacao());
	}

	private TipoNavio tipoNavioAtual() {
		if (navioTipo == null || navioTipo.isBlank()) {
			return null;
		}
		try {
			return TipoNavio.valueOf(navioTipo.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private int danoAtual(LocalImpacto local) {
		return danos.getOrDefault(local, 0);
	}

	private int maxDano(LocalImpacto local) {
		return maxDanos.getOrDefault(local, 0);
	}

	private int custoReparo(int pontos) {
		int gratuitos = Math.min(Math.max(0, pontos), pontosGratuitosReparo);
		return (pontos - gratuitos) * CUSTO_REPARO_POR_PONTO;
	}

	private static int inteiroOuTexto(JsonObject objeto, String chave, int padrao) {
		if (objeto == null) {
			return padrao;
		}
		int numero = inteiro(objeto, chave, Integer.MIN_VALUE);
		if (numero != Integer.MIN_VALUE) {
			return numero;
		}
		String texto = objeto.getString(chave).orElse("");
		if (texto.isBlank()) {
			return padrao;
		}
		try {
			return Integer.parseInt(texto.trim());
		} catch (NumberFormatException e) {
			return padrao;
		}
	}

	private String idArmaPossuida(ArmasEspeciais.Tipo tipo) {
		for (String id : armasEspeciais) {
			Carta carta = cartasArmaPorId.get(id);
			if (carta == null) {
				continue;
			}
			if (ArmasEspeciais.classificarEstruturado(carta).orElse(null) == tipo) {
				return id;
			}
		}
		return null;
	}

	private boolean modificacaoDoPortoDisponivel(TipoModificacao tipo) {
		return modificacaoDoPortoRevelada && modificacaoDoPorto == tipo;
	}

	private int faltantesTripulacao() {
		int atual = Math.max(0, navioTripulacao - danoAtual(LocalImpacto.TRIPULACAO));
		return Math.max(0, navioTripulacao - atual);
	}

	private TipoNavio tipoNavioNoCarrinho() {
		ItemCarrinho item = carrinho.get(CHAVE_COMPRAR_NAVIO);
		return item == null ? null : tipoNavioPorNome(item.referencia);
	}

	private int atributoParaModificacao(TipoModificacao tipo) {
		Navio modelo = null;
		if (temNoCarrinho(CHAVE_COMPRAR_NAVIO)) {
			modelo = modelosNavio.get(tipoNavioNoCarrinho());
		}
		return switch (tipo) {
			case DORMITORIOS_EXTRAS -> modelo != null ? modelo.tripulacao() : navioTripulacao;
			case VELAS_E_AMARRACOES_AVANCADAS -> modelo != null ? modelo.manobrabilidade()
					: navioManobrabilidade;
			case PORAO_ESTENDIDO -> modelo != null ? modelo.carga() : navioCarga;
			case ABERTURA_PARA_CANHAO_EXTRA -> modelo != null ? modelo.canhoes() : navioCanhoes;
			default -> -1;
		};
	}

	private boolean modificacaoNoLimiteDeAtributo(TipoModificacao tipo) {
		int valor = atributoParaModificacao(tipo);
		return valor >= Navio.VALOR_MAXIMO;
	}

	private int custoNavio(TipoNavio tipo) {
		return Math.max(0, tipo.precoCompra() - valorVendaNavioAtual);
	}

	private ItemCarrinho itemReparo(LocalImpacto local, int pontos) {
		JsonObject comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REPARAR)
				.put("local", local.name())
				.put("pontos", BigDecimal.valueOf(pontos))
				.build();
		return new ItemCarrinho(CHAVE_REPARAR, "REPARAR:" + local.name() + ":" + pontos,
				"Reparar " + rotuloLocal(local) + " (+" + pontos + ")", custoReparo(pontos),
				ORDEM_REPARO, local.name(), pontos, comando);
	}

	private ItemCarrinho itemTripulacao() {
		JsonObject comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.build();
		return new ItemCarrinho(CHAVE_TRIPULACAO, "RECRUTAR", "Contratar tripulação", 0,
				ORDEM_TRIPULACAO, "", faltantesTripulacao(), comando);
	}

	private ItemCarrinho itemModificacao(TipoModificacao tipo) {
		JsonObject comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_MODIFICACAO)
				.build();
		return new ItemCarrinho(CHAVE_MODIFICACAO, "MOD:" + tipo.name(),
				"Instalar " + tipo.rotulo(), custoModificacao, ORDEM_MODIFICACAO, tipo.name(), 1, comando);
	}

	private ItemCarrinho itemReativarCasco() {
		JsonObject comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_REATIVAR_CASCO)
				.build();
		return new ItemCarrinho(CHAVE_REATIVAR_CASCO, "REATIVAR", "Reativar Casco reforçado",
				custoReativacaoCasco, ORDEM_REATIVACAO, TipoModificacao.CASCO_REFORCADO.name(), 1, comando);
	}

	private ItemCarrinho itemNavio(TipoNavio tipo) {
		JsonObject comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_COMPRAR_NAVIO)
				.put("navio", tipo.name())
				.build();
		return new ItemCarrinho(CHAVE_COMPRAR_NAVIO, "NAVIO:" + tipo.name(),
				"Comprar " + tipo.rotulo(), custoNavio(tipo), ORDEM_NAVIO, tipo.name(), 1, comando);
	}

	private ItemCarrinho itemArmaEspecial(ArmasEspeciais.Tipo tipo) {
		String possuida = idArmaPossuida(tipo);
		if (possuida != null) {
			JsonObject comando = JsonObject.builder()
					.put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
					.put("servico", AcaoPorto.SERVICO_ARMA_ESPECIAL)
					.put("operacao", "VENDER")
					.put("arma", possuida)
					.build();
			return new ItemCarrinho(CHAVE_ARMA_ESPECIAL,
					"ARMA:" + tipo.name() + ":VENDER:" + possuida,
					"Vender arma " + tipo.rotulo(), -VALOR_VENDA_ARMA, ORDEM_ARMA, tipo.name(), 1, comando);
		}
		String compra = idCompraArma.get(tipo);
		if (compra == null) {
			return null;
		}
		JsonObject comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ESTALEIRO)
				.put("servico", AcaoPorto.SERVICO_ARMA_ESPECIAL)
				.put("operacao", "COMPRAR")
				.put("arma", compra)
				.build();
		return new ItemCarrinho(CHAVE_ARMA_ESPECIAL,
				"ARMA:" + tipo.name() + ":COMPRAR:" + compra,
				"Comprar arma " + tipo.rotulo(), CUSTO_COMPRA_ARMA, ORDEM_ARMA, tipo.name(), 1, comando);
	}

	private void alternarReparo(LocalImpacto local, int pontos) {
		if (danoAtual(local) <= 0 || pontos <= 0) {
			mostrarErro("Não há dano suficiente em " + rotuloLocal(local) + ".");
			return;
		}
		alternarItem(itemReparo(local, pontos));
	}

	private void alternarTripulacao() {
		if (faltantesTripulacao() <= 0) {
			mostrarErro("A tripulação já está completa.");
			return;
		}
		alternarItem(itemTripulacao());
	}

	private void alternarModificacao(TipoModificacao tipo) {
		boolean possui = modificacoes.contains(tipo);
		if (possui && tipo == TipoModificacao.CASCO_REFORCADO && cascoReforcadoUsado) {
			alternarItem(itemReativarCasco());
			return;
		}
		if (possui) {
			mostrarErro("O navio já possui a modificação " + tipo.rotulo() + ".");
			return;
		}
		if (!modificacaoDoPortoDisponivel(tipo)) {
			mostrarErro("A modificação " + tipo.rotulo() + " não está disponível neste porto.");
			return;
		}
		if (modificacaoNoLimiteDeAtributo(tipo)) {
			mostrarErro("Limite máximo atingido para o atributo afetado por " + tipo.rotulo() + ".");
			return;
		}
		int modificacoesEfetivas = temNoCarrinho(CHAVE_COMPRAR_NAVIO) ? 0 : modificacoes.size();
		if (modificacoesEfetivas >= LIMITE_MODIFICACOES) {
			mostrarErro("Limite de " + LIMITE_MODIFICACOES + " modificações por embarcação.");
			return;
		}
		alternarItem(itemModificacao(tipo));
	}

	private void alternarNavio(TipoNavio tipo) {
		if (!tipo.podeComprar()) {
			mostrarErro("A embarcação " + tipo.rotulo() + " não pode ser comprada no estaleiro.");
			return;
		}
		if (tipo.name().equalsIgnoreCase(navioTipo)) {
			mostrarErro("Esta já é a sua embarcação atual.");
			return;
		}
		alternarItem(itemNavio(tipo));
	}

	private void alternarArmaEspecial(ArmasEspeciais.Tipo tipo) {
		ItemCarrinho item = itemArmaEspecial(tipo);
		if (item == null) {
			mostrarErro("Nenhuma carta de " + tipo.rotulo() + " disponível no catálogo.");
			return;
		}
		alternarItem(item);
	}

	private void abrirDetalhesNavio(TipoNavio tipo) {
		if (tipo == null) {
			return;
		}
		navioDetalhe = tipo;
		cartasNavio.show(painelNavios, "detalhes");
		painelDetalhesNavio.atualizar();
		painelNavios.revalidate();
		painelNavios.repaint();
	}

	private void fecharDetalhesNavio() {
		navioDetalhe = null;
		cartasNavio.show(painelNavios, "lista");
		painelNavios.revalidate();
		painelNavios.repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		int largura = getWidth();
		pintarFundoMapa(g2);
		pintarCabecalhoEstaleiro(g2, largura);
		g2.dispose();
	}

	private void pintarCabecalhoEstaleiro(Graphics2D g2, int largura) {
		String nomePorto = portoNome == null || portoNome.isBlank() ? "?"
				: portoNome.toUpperCase(Locale.ROOT);
		Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 23f);
		String titulo = EstiloComercioPorto.textoQueCabe(g2, "ESTALEIRO - PORTO DE " + nomePorto,
				fonteTitulo, largura - 140);
		EstiloComercioPorto.pintarPlacaTitulo(g2, largura / 2, 8, titulo, 23f);

		g2.setColor(EstiloComercioPorto.cor(0x120A05, 130));
		g2.fillRect(0, 55, largura, ALTURA_CABECALHO - 58);
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.6f));
		g2.drawLine(0, 56, largura, 56);
		g2.drawLine(0, ALTURA_CABECALHO - 3, largura, ALTURA_CABECALHO - 3);

		int margem = 18;
		int larguraEsq = (int) (largura * 0.28);
		int larguraDir = (int) (largura * 0.28);
		int inicioCentro = margem + larguraEsq;
		int inicioDir = Math.max(largura - margem - larguraDir, inicioCentro + 260);
		int centroX = (inicioCentro + inicioDir) / 2;

		pintarJogadorEstaleiro(g2, margem, larguraEsq);
		pintarNavioAtualCabecalho(g2, centroX, inicioDir - inicioCentro);
		pintarEstatisticasEstaleiro(g2, inicioDir, Math.max(180, largura - margem - inicioDir));
	}

	private void pintarJogadorEstaleiro(Graphics2D g2, int x, int larguraBloco) {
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

	private void pintarNavioAtualCabecalho(Graphics2D g2, int centroX, int larguraDisponivel) {
		Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 14f);
		g2.setFont(fonteTitulo);
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		String titulo = "NAVIO ATUAL: "
				+ (navioRotulo == null || navioRotulo.isBlank() ? "—" : navioRotulo.toUpperCase(Locale.ROOT));
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, titulo, fonteTitulo, larguraDisponivel - 12), centroX, 86);
		Font fonteStats = EstiloComercioPorto.fonteSans(Font.BOLD, 11f);
		g2.setFont(fonteStats);
		g2.setColor(new Color(0xE2D3B2));
		String stats = "Casco " + (navioRigidez - danoAtual(LocalImpacto.CASCO)) + "/" + navioRigidez
				+ "  •  Velame " + (navioRigidez - danoAtual(LocalImpacto.MASTROS)) + "/" + navioRigidez
				+ "  •  Carga " + (navioCarga - danoAtual(LocalImpacto.CARGA)) + "/" + navioCarga;
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, stats, fonteStats, larguraDisponivel - 12), centroX, 110);
		Font fonteDetalhe = EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f);
		g2.setFont(fonteDetalhe);
		g2.setColor(new Color(0xBFAE8C));
		String detalhe = "Canhões " + (navioCanhoes - danoAtual(LocalImpacto.CANHOES)) + "/" + navioCanhoes
				+ "  •  Tripulação " + (navioTripulacao - danoAtual(LocalImpacto.TRIPULACAO)) + "/"
				+ navioTripulacao + "  •  Manobra " + navioManobrabilidade;
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, detalhe, fonteDetalhe, larguraDisponivel - 12), centroX, 128);
	}

	private void pintarEstatisticasEstaleiro(Graphics2D g2, int x, int largura) {
		int bloco = Math.max(60, largura / 2);
		desenharEstatistica(g2, x, bloco, "OURO DISPONÍVEL", EstiloComercioPorto.numero(ouro), 0);
		desenharEstatistica(g2, x + bloco, bloco, "AÇÕES RESTANTES",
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
		if (tipoIcone == 0) {
			EstiloComercioPorto.desenharMoeda(g2, inicio + 7, iconeY, 7);
		} else {
			EstiloComercioPorto.desenharAncora(g2, inicio + 7, iconeY, 15);
		}
		g2.setFont(fonteValor);
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		g2.drawString(valorVisivel, inicio + 20, iconeY + 6);
	}

	private static String rotuloLocal(LocalImpacto local) {
		return switch (local) {
			case CASCO -> "Casco";
			case MASTROS -> "Velame";
			case CARGA -> "Carga";
			case CANHOES -> "Canhões";
			case TRIPULACAO -> "Tripulação";
		};
	}

	private static String siglaLocal(LocalImpacto local) {
		return switch (local) {
			case CASCO -> "CS";
			case MASTROS -> "VL";
			case CARGA -> "CG";
			case CANHOES -> "CN";
			case TRIPULACAO -> "TP";
		};
	}

	private static void desenharImagem(Graphics2D g2, BufferedImage imagem, int x, int y, int larguraMax,
			int alturaMax) {
		if (imagem == null) {
			return;
		}
		double escala = Math.min(larguraMax / (double) imagem.getWidth(), alturaMax / (double) imagem.getHeight());
		int largura = Math.max(1, (int) Math.round(imagem.getWidth() * escala));
		int altura = Math.max(1, (int) Math.round(imagem.getHeight() * escala));
		g2.drawImage(imagem, x + (larguraMax - largura) / 2, y + (alturaMax - altura) / 2, largura, altura,
				null);
	}

	private static void desenharBadge(Graphics2D g2, String sigla, int x, int y, int tamanho) {
		Ellipse2D circulo = new Ellipse2D.Double(x, y, tamanho, tamanho);
		g2.setPaint(new GradientPaint(x, y, new Color(0xD8C094), x + tamanho, y + tamanho, new Color(0xA8834C)));
		g2.fill(circulo);
		g2.setColor(new Color(0x6E5233));
		g2.setStroke(new BasicStroke(1.6f));
		g2.draw(circulo);
		Font fonte = EstiloComercioPorto.fonte(Font.BOLD, Math.max(10, tamanho * 0.34f));
		g2.setFont(fonte);
		g2.setColor(EstiloComercioPorto.TINTA);
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(sigla, x + (tamanho - fm.stringWidth(sigla)) / 2.0f,
				y + (tamanho - fm.getHeight()) / 2.0f + fm.getAscent());
	}

	private final class SecaoEstaleiro extends JPanel {

		private static final long serialVersionUID = 1L;
		private final String titulo;

		SecaoEstaleiro(String titulo, Component conteudo) {
			this.titulo = titulo;
			setOpaque(false);
			setLayout(new BorderLayout());
			setBorder(BorderFactory.createEmptyBorder(30, 6, 6, 6));
			add(conteudo, BorderLayout.CENTER);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			RoundRectangle2D fundo = new RoundRectangle2D.Double(1, 1, largura - 2, altura - 2, 14, 14);
			g2.setColor(EstiloComercioPorto.cor(0x1B1008, 215));
			g2.fill(fundo);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(2f));
			g2.draw(fundo);
			g2.setColor(EstiloComercioPorto.cor(0xE7C15B, 70));
			g2.setStroke(new BasicStroke(1f));
			g2.draw(new RoundRectangle2D.Double(6, 6, largura - 12, altura - 12, 10, 10));
			Font fonte = EstiloComercioPorto.fonte(Font.BOLD, 15f);
			g2.setFont(fonte);
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, titulo, fonte, largura - 24), largura / 2, 21);
			g2.dispose();
		}
	}

	private final class CartaoReparo extends JPanel {

		private static final long serialVersionUID = 1L;
		private final transient LocalImpacto local;
		private final EstiloComercioPorto.BotaoPorto botaoUm = new EstiloComercioPorto.BotaoPorto(
				"REPARAR +1", false, 12f);
		private final EstiloComercioPorto.BotaoPorto botaoTudo = new EstiloComercioPorto.BotaoPorto(
				"REPARAR TUDO", true, 12f);

		CartaoReparo(LocalImpacto local) {
			this.local = local;
			setLayout(null);
			setOpaque(false);
			setPreferredSize(new Dimension(300, 76));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
			setMinimumSize(new Dimension(220, 76));
			setAlignmentX(Component.LEFT_ALIGNMENT);
			botaoUm.setName("reparar-" + local.name());
			botaoTudo.setName("repararTudo-" + local.name());
			botaoUm.addActionListener(evento -> alternarReparo(local, 1));
			botaoTudo.addActionListener(evento -> alternarReparo(local, danoAtual(local)));
			add(botaoUm);
			add(botaoTudo);
		}

		@Override
		public void doLayout() {
			int largura = getWidth();
			int y = getHeight() - 31;
			int larguraUm = Math.min(140, Math.max(112, (largura - 24) / 3 + 20));
			botaoUm.setBounds(10, y, larguraUm, 26);
			botaoTudo.setBounds(10 + larguraUm + 8, y, Math.max(110, largura - (10 + larguraUm + 8) - 10), 26);
		}

		void atualizarEstado() {
			int dano = danoAtual(local);
			boolean usado = servicoUsado(CHAVE_REPARAR);
			boolean navioNoCarrinho = temNoCarrinho(CHAVE_COMPRAR_NAVIO);
			boolean selecionadoUm = estaNoCarrinho(CHAVE_REPARAR, "REPARAR:" + local.name() + ":1");
			boolean selecionadoTudo = dano > 0
					&& estaNoCarrinho(CHAVE_REPARAR, "REPARAR:" + local.name() + ":" + dano);
			boolean pode = podeOperar() && !aplicando && !usado && dano > 0 && !navioNoCarrinho;
			int custoUm = custoReparoPrevisto(local, 1);
			int custoTudo = custoReparoPrevisto(local, dano);
			botaoUm.setText(selecionadoUm ? "NO CARRINHO ✓" : "REPARAR +1");
			botaoTudo.setText(dano > 0
					? (selecionadoTudo ? "NO CARRINHO ✓" : "REPARAR TUDO: " + custoTudo + " Ouro")
					: "SEM DANO");
			botaoUm.setEnabled(pode && (selecionadoUm || cabeNoOuroReparo(local, 1)));
			botaoTudo.setEnabled(pode && (selecionadoTudo || cabeNoOuroReparo(local, dano)));
			String bloqueio = !podeOperar() ? motivoIndisponivel()
					: aplicando ? "Aguarde as operações do carrinho terminarem."
							: usado ? "O reparo já foi realizado nesta ação de porto."
									: navioNoCarrinho ? "A nova embarcação vem sem avarias."
											: dano <= 0 ? "Sem dano neste local" : "";
			botaoUm.setToolTipText(!bloqueio.isBlank() ? bloqueio
					: selecionadoUm ? "Clique para remover do carrinho"
							: !cabeNoOuroReparo(local, 1)
									? "Ouro insuficiente para este reparo"
									: "Repara 1 ponto de " + rotuloLocal(local) + " por "
											+ CUSTO_REPARO_POR_PONTO + " Ouro");
			botaoTudo.setToolTipText(!bloqueio.isBlank() ? bloqueio
					: selecionadoTudo ? "Clique para remover do carrinho"
							: !cabeNoOuroReparo(local, dano)
									? "Ouro insuficiente para este reparo"
									: "Repara todos os " + dano + " ponto(s) de " + rotuloLocal(local));
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoPergaminho(g2, largura, altura);
			desenharBadge(g2, siglaLocal(local), 10, 8, 38);
			int textoX = 56;
			int larguraTexto = Math.max(60, largura - textoX - 10);
			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 13f);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					rotuloLocal(local).toUpperCase(Locale.ROOT), fonteNome, larguraTexto), textoX, 21);
			Font fonteInfo = EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f);
			g2.setFont(fonteInfo);
			g2.setColor(danoAtual(local) > 0 ? new Color(0x8B2E1E) : EstiloComercioPorto.TINTA_SUAVE);
			String info = "Dano: " + danoAtual(local) + " / " + maxDano(local) + "  •  "
					+ CUSTO_REPARO_POR_PONTO + " Ouro por ponto";
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, info, fonteInfo, larguraTexto), textoX, 37);
			g2.dispose();
		}
	}

	private final class CartaoTripulacao extends JPanel {

		private static final long serialVersionUID = 1L;
		private final EstiloComercioPorto.BotaoPorto botao = new EstiloComercioPorto.BotaoPorto(
				"CONTRATAR", true, 12f);

		CartaoTripulacao() {
			setLayout(null);
			setOpaque(false);
			setPreferredSize(new Dimension(300, 76));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
			setMinimumSize(new Dimension(220, 76));
			setAlignmentX(Component.LEFT_ALIGNMENT);
			botao.setName("contratarTripulacao");
			botao.addActionListener(evento -> alternarTripulacao());
			add(botao);
		}

		@Override
		public void doLayout() {
			int largura = getWidth();
			int altura = getHeight();
			botao.setBounds(largura - 138, altura - 31, 128, 26);
		}

		void atualizarEstado() {
			int faltantes = faltantesTripulacao();
			boolean usado = servicoUsado(CHAVE_TRIPULACAO);
			boolean selecionado = temNoCarrinho(CHAVE_TRIPULACAO);
			boolean pode = podeOperar() && !aplicando && !usado && faltantes > 0;
			botao.setText(selecionado ? "NO CARRINHO ✓"
					: faltantes <= 0 ? "TRIPULAÇÃO CHEIA" : usado ? "JÁ CONTRATADO" : "CONTRATAR");
			botao.setEnabled(pode);
			String tooltip;
			if (!podeOperar()) {
				tooltip = motivoIndisponivel();
			} else if (aplicando) {
				tooltip = "Aguarde as operações do carrinho terminarem.";
			} else if (usado) {
				tooltip = "O recrutamento já foi realizado nesta ação de porto.";
			} else if (faltantes <= 0) {
				tooltip = "A tripulação já está completa.";
			} else if (selecionado) {
				tooltip = "Clique para remover do carrinho";
			} else {
				tooltip = "Contrata " + faltantes + " tripulante(s): grátis com sucesso em Liderança; "
						+ "2 Ouro por tripulante em caso de falha";
			}
			botao.setToolTipText(tooltip);
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoPergaminho(g2, largura, altura);
			desenharBadge(g2, "TP", 10, 8, 38);
			int textoX = 56;
			int larguraTexto = Math.max(60, largura - textoX - 136);
			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 13f);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "TRIPULAÇÃO", fonteNome,
					larguraTexto), textoX, 21);
			Font fonteInfo = EstiloComercioPorto.fonteSans(Font.BOLD, 10f);
			g2.setFont(fonteInfo);
			int atual = Math.max(0, navioTripulacao - danoAtual(LocalImpacto.TRIPULACAO));
			g2.setColor(faltantesTripulacao() > 0 ? new Color(0x8B2E1E)
					: EstiloComercioPorto.TINTA_SUAVE);
			String info = atual + "/" + navioTripulacao + "  •  Liderança";
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, info, fonteInfo, larguraTexto), textoX, 37);
			g2.dispose();
		}
	}

	private final class CartaoModificacao extends JPanel {

		private static final long serialVersionUID = 1L;
		private final transient TipoModificacao tipo;
		private final EstiloComercioPorto.BotaoPorto botao = new EstiloComercioPorto.BotaoPorto(
				"INSTALAR", true, 12f);

		CartaoModificacao(TipoModificacao tipo) {
			this.tipo = tipo;
			setLayout(null);
			setOpaque(false);
			setPreferredSize(new Dimension(300, 64));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
			setMinimumSize(new Dimension(220, 64));
			setAlignmentX(Component.LEFT_ALIGNMENT);
			setToolTipText(tipo.rotulo() + " — " + tipo.efeito());
			botao.setName("modificacao-" + tipo.name());
			botao.addActionListener(evento -> alternarModificacao(tipo));
			add(botao);
		}

		@Override
		public void doLayout() {
			int largura = getWidth();
			int altura = getHeight();
			botao.setBounds(largura - 138, (altura - 26) / 2, 128, 26);
		}

		void atualizarEstado() {
			boolean possui = modificacoes.contains(tipo);
			boolean reativar = tipo == TipoModificacao.CASCO_REFORCADO && possui && cascoReforcadoUsado;
			boolean selecionadoReativar = reativar && temNoCarrinho(CHAVE_REATIVAR_CASCO);
			int modificacoesEfetivas = temNoCarrinho(CHAVE_COMPRAR_NAVIO) ? 0 : modificacoes.size();
			boolean noLimite = modificacaoNoLimiteDeAtributo(tipo);
			boolean disponivel = !possui && modificacaoDoPortoDisponivel(tipo)
					&& !servicoUsado(CHAVE_MODIFICACAO)
					&& modificacoesEfetivas < LIMITE_MODIFICACOES && !noLimite;
			boolean selecionada = estaNoCarrinho(CHAVE_MODIFICACAO, "MOD:" + tipo.name());
			boolean podeBase = podeOperar() && !aplicando;
			if (reativar) {
				boolean usado = servicoUsado(CHAVE_REATIVAR_CASCO);
				botao.setText(selecionadoReativar ? "NO CARRINHO ✓" : "REATIVAR");
				botao.setEnabled(podeBase && !usado && (selecionadoReativar
						|| cabeNoOuro(CHAVE_REATIVAR_CASCO, custoReativacaoCasco)));
				String tooltip;
				if (!podeOperar()) {
					tooltip = motivoIndisponivel();
				} else if (aplicando) {
					tooltip = "Aguarde as operações do carrinho terminarem.";
				} else if (usado) {
					tooltip = "A reativação já foi realizada nesta ação de porto.";
				} else if (selecionadoReativar) {
					tooltip = "Clique para remover do carrinho";
				} else if (!cabeNoOuro(CHAVE_REATIVAR_CASCO, custoReativacaoCasco)) {
					tooltip = "Ouro insuficiente para reativar o Casco reforçado";
				} else {
					tooltip = "Reativa o Casco reforçado por " + custoReativacaoCasco + " Ouro";
				}
				botao.setToolTipText(tooltip);
			} else if (possui) {
				botao.setText("COMPRADO ✓");
				botao.setEnabled(false);
				botao.setToolTipText("Modificação já instalada");
			} else if (disponivel) {
				boolean cabe = cabeNoOuro(CHAVE_MODIFICACAO, custoModificacao);
				botao.setText(selecionada ? "NO CARRINHO ✓" : "INSTALAR");
				botao.setEnabled(podeBase && (selecionada || cabe));
				String tooltip;
				if (!podeOperar()) {
					tooltip = motivoIndisponivel();
				} else if (aplicando) {
					tooltip = "Aguarde as operações do carrinho terminarem.";
				} else if (selecionada) {
					tooltip = "Clique para remover do carrinho";
				} else if (!cabe) {
					tooltip = "Ouro insuficiente para instalar a modificação";
				} else {
					tooltip = "Instala a modificação por " + custoModificacao + " Ouro";
				}
				botao.setToolTipText(tooltip);
			} else {
				boolean limiteMods = modificacaoDoPortoDisponivel(tipo)
						&& modificacoesEfetivas >= LIMITE_MODIFICACOES;
				boolean limiteAtributo = modificacaoDoPortoDisponivel(tipo) && noLimite;
				boolean usado = servicoUsado(CHAVE_MODIFICACAO);
				botao.setText(limiteMods ? "LIMITE" : limiteAtributo ? "MÁXIMO" : "INDISPONÍVEL");
				botao.setEnabled(false);
				botao.setToolTipText(!podeOperar() ? motivoIndisponivel()
						: usado ? "A compra de modificação já foi realizada nesta ação de porto."
								: limiteAtributo ? "Limite máximo atingido"
										: limiteMods ? "Limite de " + LIMITE_MODIFICACOES
												+ " modificações por embarcação"
												: "Modificação não disponível neste porto");
			}
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoPergaminho(g2, largura, altura);
			desenharImagem(g2, ArtesMermar.tokenModificacao(tipo), 8, 8, 46, 46);
			int textoX = 58;
			int larguraTexto = Math.max(50, largura - textoX - 132);
			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 12f);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					tipo.rotulo().toUpperCase(Locale.ROOT), fonteNome, larguraTexto), textoX, 19);
			Font fonteEfeito = EstiloComercioPorto.fonteSans(Font.PLAIN, 9.5f);
			g2.setFont(fonteEfeito);
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, tipo.efeito(), fonteEfeito, larguraTexto),
					textoX, 33);
			String status = statusModificacao();
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, status, fonteEfeito, larguraTexto), textoX, 48);
			g2.dispose();
		}

		private String statusModificacao() {
			if (estaNoCarrinho(CHAVE_MODIFICACAO, "MOD:" + tipo.name())) {
				return "No carrinho · " + custoModificacao + " Ouro";
			}
			if (tipo == TipoModificacao.CASCO_REFORCADO && modificacoes.contains(tipo)
					&& cascoReforcadoUsado && temNoCarrinho(CHAVE_REATIVAR_CASCO)) {
				return "Reativação no carrinho · " + custoReativacaoCasco + " Ouro";
			}
			if (modificacoes.contains(tipo)) {
				return tipo == TipoModificacao.CASCO_REFORCADO && cascoReforcadoUsado
						? "Inativo · reative por " + custoReativacaoCasco + " Ouro"
						: "Instalada no navio";
			}
			if (modificacaoDoPortoDisponivel(tipo)) {
				if (modificacaoNoLimiteDeAtributo(tipo)) {
					return "Limite máximo atingido";
				}
				return "Disponível por " + custoModificacao + " Ouro";
			}
			return modificacaoDoPortoRevelada ? "Não disponível neste porto"
					: "Modificação do porto virada para baixo";
		}
	}

	private final class CartaoNavio extends JPanel {

		private static final long serialVersionUID = 1L;
		private final transient TipoNavio tipo;
		private final EstiloComercioPorto.BotaoPorto botao = new EstiloComercioPorto.BotaoPorto(
				"VER DETALHES", true, 12f);

		CartaoNavio(TipoNavio tipo) {
			this.tipo = tipo;
			setLayout(null);
			setOpaque(false);
			setPreferredSize(new Dimension(300, 78));
			setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
			setMinimumSize(new Dimension(220, 78));
			setAlignmentX(Component.LEFT_ALIGNMENT);
			botao.setName("detalhesNavio-" + tipo.name());
			botao.addActionListener(evento -> abrirDetalhesNavio(tipo));
			add(botao);
		}

		@Override
		public void doLayout() {
			int largura = getWidth();
			int altura = getHeight();
			botao.setBounds(largura - 138, altura - 30, 128, 25);
		}

		void atualizarEstado() {
			boolean atual = tipo.name().equalsIgnoreCase(navioTipo);
			boolean usado = servicoUsado(CHAVE_COMPRAR_NAVIO);
			boolean selecionado = temNoCarrinho(CHAVE_COMPRAR_NAVIO)
					&& estaNoCarrinho(CHAVE_COMPRAR_NAVIO, "NAVIO:" + tipo.name());
			boolean pode = podeOperar() && !aplicando && !usado && !atual && tipo.podeComprar();
			botao.setEnabled(pode);
			if (atual) {
				botao.setText("SEU NAVIO");
				botao.setToolTipText("Esta é a sua embarcação atual");
			} else if (usado) {
				botao.setText("JÁ COMPRADO");
				botao.setToolTipText("A compra de embarcação já foi realizada nesta ação de porto.");
			} else if (selecionado) {
				botao.setText("NO CARRINHO ✓");
				botao.setToolTipText("Clique para abrir os detalhes ou remover do carrinho");
			} else {
				botao.setText("VER DETALHES");
				botao.setToolTipText("Compara a embarcação atual com " + tipo.rotulo());
			}
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoPergaminho(g2, largura, altura);
			BufferedImage sprite = ArtesMermar.navio(corJogador, tipo.name());
			if (sprite != null) {
				desenharImagem(g2, sprite, 8, 12, 60, 46);
			} else {
				EstiloComercioPorto.desenharAncora(g2, 38, 35, 26);
			}
			int textoX = 74;
			int larguraTexto = Math.max(60, largura - textoX - 138);
			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 13f);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					tipo.rotulo().toUpperCase(Locale.ROOT), fonteNome, larguraTexto), textoX, 19);
			Navio modelo = modelosNavio.get(tipo);
			Font fonteStats = EstiloComercioPorto.fonteSans(Font.BOLD, 9f);
			g2.setFont(fonteStats);
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			if (modelo != null) {
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
						"Casco " + modelo.rigidez() + " · Carga " + modelo.carga(), fonteStats, larguraTexto),
						textoX, 33);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
						"Trip " + modelo.tripulacao() + " · Canh " + modelo.canhoes() + " · Man "
								+ modelo.manobrabilidade(), fonteStats, larguraTexto),
						textoX, 46);
			}
			Font fonteValor = EstiloComercioPorto.fonte(Font.BOLD, 12.5f);
			g2.setFont(fonteValor);
			g2.setColor(EstiloComercioPorto.TINTA);
			String preco = tipo.precoCompra() + " Ouro";
			FontMetrics fmValor = g2.getFontMetrics();
			g2.drawString(preco, largura - 10 - fmValor.stringWidth(preco), 19);
			Font fonteTroca = EstiloComercioPorto.fonteSans(Font.PLAIN, 9f);
			g2.setFont(fonteTroca);
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			String troca = textoTroca();
			g2.drawString(troca, largura - 10 - g2.getFontMetrics().stringWidth(troca), 33);
			g2.dispose();
		}

		private String textoTroca() {
			if (tipo.name().equalsIgnoreCase(navioTipo)) {
				return "Embarcação atual";
			}
			TipoNavio atual = tipoNavioAtual();
			if (atual != null && atual.podeVender()) {
				return "Troca: +" + valorVendaNavioAtual + " Ouro";
			}
			return atual == null ? "Sem troca" : "Abandona a atual";
		}
	}

	private final class CartaoArma extends JPanel {

		private static final long serialVersionUID = 1L;
		private final transient ArmasEspeciais.Tipo tipo;
		private final EstiloComercioPorto.BotaoPorto botao = new EstiloComercioPorto.BotaoPorto(
				"COMPRAR", true, 12f);

		CartaoArma(ArmasEspeciais.Tipo tipo) {
			this.tipo = tipo;
			setLayout(null);
			setOpaque(false);
			setPreferredSize(new Dimension(300, 82));
			botao.setName("arma-" + tipo.name());
			botao.addActionListener(evento -> alternarArmaEspecial(tipo));
			add(botao);
		}

		@Override
		public void doLayout() {
			int largura = getWidth();
			int altura = getHeight();
			botao.setBounds(largura - 142, altura - 29, 132, 25);
		}

		void atualizarEstado() {
			boolean possui = idArmaPossuida(tipo) != null;
			boolean usado = servicoUsado(CHAVE_ARMA_ESPECIAL);
			boolean podeBase = podeOperar() && !aplicando && !usado;
			String possuida = idArmaPossuida(tipo);
			String chaveSelecao = possui && possuida != null
					? "ARMA:" + tipo.name() + ":VENDER:" + possuida
					: "ARMA:" + tipo.name() + ":COMPRAR:" + idCompraArma.get(tipo);
			boolean selecionado = estaNoCarrinho(CHAVE_ARMA_ESPECIAL, chaveSelecao);
			if (possui) {
				botao.setText(selecionado ? "NO CARRINHO ✓" : usado ? "JÁ NEGOCIADO" : "VENDER");
				botao.setEnabled(podeBase);
				botao.setToolTipText(!podeOperar() ? motivoIndisponivel()
						: aplicando ? "Aguarde as operações do carrinho terminarem."
								: usado ? "A operação de arma especial já foi realizada nesta ação de porto."
										: selecionado ? "Clique para remover do carrinho"
												: "Vende a arma possuída por " + VALOR_VENDA_ARMA + " Ouro");
			} else {
				boolean existe = idCompraArma.get(tipo) != null;
				boolean cabe = cabeNoOuro(CHAVE_ARMA_ESPECIAL, CUSTO_COMPRA_ARMA);
				botao.setText(selecionado ? "NO CARRINHO ✓" : usado ? "JÁ NEGOCIADO" : "COMPRAR");
				botao.setEnabled(podeBase && existe && (selecionado || cabe));
				botao.setToolTipText(!podeOperar() ? motivoIndisponivel()
						: aplicando ? "Aguarde as operações do carrinho terminarem."
								: usado ? "A operação de arma especial já foi realizada nesta ação de porto."
										: !existe ? "Nenhuma carta desta arma disponível no catálogo."
												: selecionado ? "Clique para remover do carrinho"
														: !cabe ? "Ouro insuficiente para comprar a arma especial"
																: "Compra a arma especial por "
																		+ CUSTO_COMPRA_ARMA + " Ouro");
			}
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoPergaminho(g2, largura, altura);
			BufferedImage token = ArtesMermar.tokenArmaEspecial(tipo);
			if (token != null) {
				desenharImagem(g2, token, 8, (altura - 64) / 2, 64, 64);
			} else {
				EstiloComercioPorto.desenharAncora(g2, 40, altura / 2, 30);
			}
			int textoX = 80;
			int larguraTexto = Math.max(70, largura - textoX - 10);
			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 12.5f);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					tipo.rotulo().toUpperCase(Locale.ROOT), fonteNome, larguraTexto), textoX, 19);
			Font fonteDesc = EstiloComercioPorto.fonteSans(Font.PLAIN, 9.5f);
			g2.setFont(fonteDesc);
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, tipo.descricao(), fonteDesc, larguraTexto),
					textoX, 34);
			int larguraStatus = Math.max(60, largura - textoX - 140);
			String situacao = idArmaPossuida(tipo) != null
					? "Possuída · venda " + VALOR_VENDA_ARMA + " Ouro"
					: "Disponível · compra " + CUSTO_COMPRA_ARMA + " Ouro";
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, situacao, fonteDesc, larguraStatus),
					textoX, 49);
			g2.dispose();
		}
	}

	private final class PainelCarrinho extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelCarrinho() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			RoundRectangle2D fundo = new RoundRectangle2D.Double(1, 1, largura - 2, altura - 2, 12, 12);
			g2.setColor(EstiloComercioPorto.cor(0x1B1008, 205));
			g2.fill(fundo);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(fundo);

			Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 13f);
			g2.setFont(fonteTitulo);
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "CARRINHO DO ESTALEIRO", fonteTitulo,
					largura - 28), 14, 22);

			Font fonteValor = EstiloComercioPorto.fonteSans(Font.BOLD, 11f);
			g2.setFont(fonteValor);
			if (carrinho.isEmpty()) {
				g2.setColor(new Color(0xE2D3B2));
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "Nenhum serviço selecionado",
						fonteValor, largura - 28), 14, 42);
				g2.setColor(new Color(0xBFAE8C));
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
						"Escolha os serviços e confirme.", fonteValor, largura - 28), 14, 57);
			} else {
				int total = totalAPagar();
				int saldo = saldoAposCompra();
				g2.setColor(new Color(0xE2D3B2));
				String linhaTotal = "Total a pagar: " + total + " Ouro  •  " + carrinho.size()
						+ (carrinho.size() == 1 ? " item" : " itens");
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, linhaTotal, fonteValor,
						largura - 28), 14, 42);
				g2.setColor(saldo < 0 ? EstiloComercioPorto.VERMELHO_ERRO : EstiloComercioPorto.OURO_CLARO);
				String linhaSaldo = "Saldo após compra: " + saldo + " Ouro";
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, linhaSaldo, fonteValor,
						largura - 28), 14, 57);
			}
			g2.dispose();
		}
	}

	private final class PainelDetalhesNavio extends JPanel {

		private static final long serialVersionUID = 1L;
		private final EstiloComercioPorto.BotaoPorto botaoVoltarLista = new EstiloComercioPorto.BotaoPorto(
				"VOLTAR à LISTA", false, 11f);
		private final EstiloComercioPorto.BotaoPorto botaoComprar = new EstiloComercioPorto.BotaoPorto(
				"ADICIONAR AO CARRINHO", true, 11f);

		PainelDetalhesNavio() {
			setLayout(null);
			setOpaque(false);
			setPreferredSize(new Dimension(300, 300));
			botaoVoltarLista.setName("voltarDetalhesNavio");
			botaoVoltarLista.addActionListener(evento -> fecharDetalhesNavio());
			botaoComprar.addActionListener(evento -> {
				if (navioDetalhe != null) {
					alternarNavio(navioDetalhe);
				}
			});
			add(botaoVoltarLista);
			add(botaoComprar);
		}

		@Override
		public void doLayout() {
			int largura = getWidth();
			int altura = getHeight();
			int y = Math.max(0, altura - 32);
			int larguraVoltar = Math.min(126, Math.max(110, largura / 2 - 12));
			botaoVoltarLista.setBounds(10, y, larguraVoltar, 26);
			botaoComprar.setBounds(16 + larguraVoltar, y,
					Math.max(120, largura - (16 + larguraVoltar) - 10), 26);
		}

		void atualizar() {
			TipoNavio tipo = navioDetalhe;
			if (tipo == null) {
				setVisible(false);
				return;
			}
			setVisible(true);
			botaoComprar.setName("comprarNavio-" + tipo.name());
			boolean atual = tipo.name().equalsIgnoreCase(navioTipo);
			boolean usado = servicoUsado(CHAVE_COMPRAR_NAVIO);
			boolean selecionado = estaNoCarrinho(CHAVE_COMPRAR_NAVIO, "NAVIO:" + tipo.name());
			int custo = custoNavio(tipo);
			boolean cabe = cabeNoOuro(CHAVE_COMPRAR_NAVIO, custo);
			if (selecionado) {
				botaoComprar.setText("REMOVER DO CARRINHO");
			} else if (atual) {
				botaoComprar.setText("SEU NAVIO");
			} else if (usado) {
				botaoComprar.setText("JÁ COMPRADO");
			} else {
				botaoComprar.setText("ADICIONAR AO CARRINHO");
			}
			boolean pode = podeOperar() && !aplicando && !atual && !usado
					&& (selecionado || cabe) && tipo.podeComprar();
			botaoComprar.setEnabled(pode);
			String tooltip;
			if (!podeOperar()) {
				tooltip = motivoIndisponivel();
			} else if (aplicando) {
				tooltip = "Aguarde as operações do carrinho terminarem.";
			} else if (atual) {
				tooltip = "Esta é a sua embarcação atual";
			} else if (usado) {
				tooltip = "A compra de embarcação já foi realizada nesta ação de porto.";
			} else if (selecionado) {
				tooltip = "Clique para remover do carrinho";
			} else if (!cabe) {
				tooltip = "Ouro insuficiente: custo líquido " + custo + " Ouro";
			} else {
				tooltip = "Adiciona " + tipo.rotulo() + " ao carrinho por " + custo + " Ouro líquidos";
			}
			botaoComprar.setToolTipText(tooltip);
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			EstiloComercioPorto.pintarCartaoPergaminho(g2, largura, altura);
			TipoNavio tipo = navioDetalhe;
			if (tipo == null) {
				g2.dispose();
				return;
			}
			int x = 14;
			int limite = Math.max(120, largura - 28);

			Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 13f);
			g2.setFont(fonteTitulo);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "COMPARAR EMBARCAÇÕES", fonteTitulo,
					limite), x, 22);

			Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 11.5f);
			Font fonteInfo = EstiloComercioPorto.fonteSans(Font.BOLD, 9.5f);
			TipoNavio atualTipo = tipoNavioAtual();
			String atualRotulo = atualTipo == null ? "SEM EMBARCAÇÃO" : atualTipo.rotulo().toUpperCase(Locale.ROOT);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "NAVIO ATUAL: " + atualRotulo, fonteNome,
					limite), x, 44);
			g2.setFont(fonteInfo);
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"Casco " + (navioRigidez - danoAtual(LocalImpacto.CASCO)) + "/" + navioRigidez
							+ " · Velame " + (navioRigidez - danoAtual(LocalImpacto.MASTROS)) + "/"
							+ navioRigidez + " · Carga "
							+ (navioCarga - danoAtual(LocalImpacto.CARGA)) + "/" + navioCarga,
					fonteInfo, limite), x, 59);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"Canhões " + (navioCanhoes - danoAtual(LocalImpacto.CANHOES)) + "/" + navioCanhoes
							+ " · Tripulação "
							+ (navioTripulacao - danoAtual(LocalImpacto.TRIPULACAO)) + "/"
							+ navioTripulacao + " · Manobra " + navioManobrabilidade,
					fonteInfo, limite), x, 72);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"Modificações: " + modificacoes.size() + " · Dano total: " + danoTotalNaoTripulacao(),
					fonteInfo, limite), x, 85);

			g2.setColor(EstiloComercioPorto.cor(0x6E5233, 140));
			g2.setStroke(new BasicStroke(1f));
			g2.drawLine(x, 95, largura - 14, 95);

			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"NOVO NAVIO: " + tipo.rotulo().toUpperCase(Locale.ROOT), fonteNome, limite), x, 114);
			Navio modelo = modelosNavio.get(tipo);
			g2.setFont(fonteInfo);
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			if (modelo != null) {
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
						"Casco " + modelo.rigidez() + " · Velame " + modelo.rigidez() + " · Carga "
								+ modelo.carga(),
						fonteInfo, limite), x, 129);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
						"Canhões " + modelo.canhoes() + " · Tripulação " + modelo.tripulacao()
								+ " · Manobra " + modelo.manobrabilidade(),
						fonteInfo, limite), x, 142);
			}
			int valorCompra = tipo.precoCompra();
			int valorTroca = valorVendaNavioAtual;
			int custoLiquido = custoNavio(tipo);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, "Preço base: " + valorCompra + " Ouro",
					fonteInfo, limite), x, 160);
			String trocaTexto = atualTipo == null ? "Valor de troca: sem embarcação"
					: atualTipo.podeVender() ? "Valor de troca: +" + valorTroca + " Ouro"
							: "Abandona " + atualTipo.rotulo() + " (sem troca em Ouro)";
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, trocaTexto, fonteInfo, limite), x, 174);
			g2.setFont(fonteNome);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"Custo líquido: " + custoLiquido + " Ouro", fonteNome, limite), x, 192);

			g2.setFont(fonteInfo);
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"Modificações do navio atual voltam aos portos", fonteInfo, limite), x, 212);
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"e não são transferidas para a nova embarcação.", fonteInfo, limite), x, 225);
			int tripulacaoAtual = Math.max(0, navioTripulacao - danoAtual(LocalImpacto.TRIPULACAO));
			int transferida = modelo == null ? 0 : Math.min(tripulacaoAtual, modelo.tripulacao());
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
					"Tripulação transferida: " + transferida + " · Navio novo sem avarias",
					fonteInfo, limite), x, 240);
			g2.dispose();
		}
	}

	private int danoTotalNaoTripulacao() {
		int total = 0;
		for (LocalImpacto local : LocalImpacto.values()) {
			if (local != LocalImpacto.TRIPULACAO) {
				total += danoAtual(local);
			}
		}
		return total;
	}

	private final class PainelResumoNavio extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelResumoNavio() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			int largura = getWidth();
			int altura = getHeight();
			RoundRectangle2D fundo = new RoundRectangle2D.Double(1, 1, largura - 2, altura - 2, 12, 12);
			g2.setColor(EstiloComercioPorto.cor(0x1B1008, 205));
			g2.fill(fundo);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(fundo);

			Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 13.5f);
			g2.setFont(fonteTitulo);
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			String titulo = "NAVIO ATUAL: "
					+ (navioRotulo == null || navioRotulo.isBlank() ? "—" : navioRotulo.toUpperCase(Locale.ROOT));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, titulo, fonteTitulo, largura - 24), 14, 22);

			Font fonteDetalhe = EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f);
			g2.setFont(fonteDetalhe);
			g2.setColor(new Color(0xE2D3B2));
			String detalhe = "Casco " + (navioRigidez - danoAtual(LocalImpacto.CASCO)) + "/" + navioRigidez
					+ "  •  Velame " + (navioRigidez - danoAtual(LocalImpacto.MASTROS)) + "/" + navioRigidez
					+ "  •  Carga " + (navioCarga - danoAtual(LocalImpacto.CARGA)) + "/" + navioCarga
					+ "  •  Canhões " + (navioCanhoes - danoAtual(LocalImpacto.CANHOES)) + "/" + navioCanhoes;
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, detalhe, fonteDetalhe, largura - 28), 14, 42);

			Font fonteDica = EstiloComercioPorto.fonteSans(Font.PLAIN, 10f);
			g2.setFont(fonteDica);
			g2.setColor(new Color(0xBFAE8C));
			g2.drawString(EstiloComercioPorto.textoQueCabe(g2, textoLegenda(), fonteDica, largura - 28), 14, 57);
			g2.dispose();
		}
	}
}
