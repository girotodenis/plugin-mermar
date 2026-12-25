package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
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
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.HabilidadeCapitao;
import com.dsg.nexusmod.mermar.dominio.OuroEnterrado;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

/**
 * Tela dedicada "Enterrar tesouro" no porto de origem do capitão. Mostra o
 * ouro a bordo, o total enterrado, o progresso secreto de Pontos de Glória
 * (1 ponto por cada 10 de Ouro, até 5) e envia o comando de enterro ao
 * confirmar. Fechar a tela não envia nada e não consome a ação de porto.
 */
final class TelaEnterrarOuro extends TelaComercioPorto {

	private static final long serialVersionUID = 1L;
	private static final String ZONA_ST_MAARTEN = "Z13";
	private static final int TAXA_ST_MAARTEN = 5;

	private final EstiloComercioPorto.BotaoPorto botaoMenos = new EstiloComercioPorto.BotaoPorto("−",
			false, true);
	private final EstiloComercioPorto.BotaoPorto botaoMais = new EstiloComercioPorto.BotaoPorto("+",
			false, true);
	private final JTextField campoQuantidade = new JTextField("0", 6);
	private final EstiloComercioPorto.BotaoPorto botaoProximo = new EstiloComercioPorto.BotaoPorto(
			"COMPLETAR +1 GLÓRIA", false, 12f);
	private final EstiloComercioPorto.BotaoPorto botaoTudo = new EstiloComercioPorto.BotaoPorto(
			"DEPOSITAR TODO O OURO", false, 12f);
	private final JLabel sugestaoLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel localLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel avisoLabel = new JLabel("");
	private final JLabel motivoLabel = new JLabel("");
	private final JLabel statusLabel = new JLabel("");
	private final PainelCofre painelCofre = new PainelCofre();
	private final PainelMapa painelMapa = new PainelMapa();
	private final PainelProgresso painelProgresso = new PainelProgresso();
	private final PainelResumoPontos painelResumo = new PainelResumoPontos();

	private int ouroEnterrado;
	private int pontosSecretos;
	private int quantidadeSelecionada;
	private int taxaZona;
	private String zonaAtual = "";
	private String portoOrigem = "";
	private String portoOrigemNome = "";
	private boolean selecaoInicializada;
	private boolean atualizandoCampo;
	private boolean enviando;

	TelaEnterrarOuro(Catalogo catalogo, Enviador enviador, BarramentoRede barramento,
			Runnable aoVoltar) {
		super(catalogo, enviador, barramento, aoVoltar, "ENTERRAR TESOURO (1 AÇÃO)");
		botaoConfirmar.setName("confirmarEnterro");
		botaoConfirmar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		botaoConfirmar.setToolTipText("Enterra a quantia selecionada (custa 1 ação de porto)");
		botaoVoltar.setName("sairEnseada");
		botaoVoltar.setText("SAIR DA ENSEADA");
		botaoVoltar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		botaoVoltar.setToolTipText("Volta ao tabuleiro sem enterrar ouro");
		feedbackLabel.setText("A operação só é enviada ao confirmar; SAIR DA ENSEADA cancela sem gastar a ação.");

		botaoMenos.setName("menosOuro");
		botaoMais.setName("maisOuro");
		botaoProximo.setName("completarPonto");
		botaoTudo.setName("depositarTudo");
		campoQuantidade.setName("quantidadeEnterrar");
		campoQuantidade.setHorizontalAlignment(SwingConstants.CENTER);
		campoQuantidade.setFont(EstiloComercioPorto.fonte(Font.BOLD, 17f));
		campoQuantidade.setForeground(EstiloComercioPorto.TINTA);
		campoQuantidade.setBackground(new Color(0xF7EBD0));
		campoQuantidade.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(0x8A6A34), 1),
				BorderFactory.createEmptyBorder(3, 6, 3, 6)));
		campoQuantidade.setPreferredSize(new Dimension(96, 32));
		campoQuantidade.setToolTipText("Quantia de Ouro a enterrar");

		botaoMenos.addActionListener(evento -> alterarQuantidade(-1));
		botaoMais.addActionListener(evento -> alterarQuantidade(1));
		botaoProximo.addActionListener(evento -> definirQuantidade(restanteParaProximoPonto()));
		botaoTudo.addActionListener(evento -> definirQuantidade(maximoSelecionavel()));
		campoQuantidade.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent evento) {
				quantidadeDigitada();
			}

			@Override
			public void removeUpdate(DocumentEvent evento) {
				quantidadeDigitada();
			}

			@Override
			public void changedUpdate(DocumentEvent evento) {
				quantidadeDigitada();
			}
		});

		painelCofre.setAlignmentX(Component.CENTER_ALIGNMENT);
		painelCofre.setPreferredSize(new Dimension(480, 182));
		painelCofre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

		localLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12f));
		localLabel.setForeground(EstiloComercioPorto.TINTA);
		localLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		avisoLabel.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
		avisoLabel.setForeground(EstiloComercioPorto.TINTA);
		avisoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		avisoLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 0, 10));

		motivoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		motivoLabel.setForeground(new Color(0x9B2C1F));
		motivoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		motivoLabel.setBorder(BorderFactory.createEmptyBorder(2, 10, 4, 10));

		sugestaoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11.5f));
		sugestaoLabel.setForeground(EstiloComercioPorto.TINTA);
		sugestaoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		sugestaoLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 0, 8));

		JLabel tituloOuro = new JLabel("OURO PARA ENTERRAR", SwingConstants.CENTER);
		tituloOuro.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		tituloOuro.setForeground(EstiloComercioPorto.TINTA);
		tituloOuro.setAlignmentX(Component.CENTER_ALIGNMENT);

		JPanel seletor = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
		seletor.setOpaque(false);
		seletor.setAlignmentX(Component.CENTER_ALIGNMENT);
		seletor.add(botaoMenos);
		seletor.add(campoQuantidade);
		seletor.add(botaoMais);

		JPanel rapidos = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
		rapidos.setOpaque(false);
		rapidos.setAlignmentX(Component.CENTER_ALIGNMENT);
		rapidos.add(botaoProximo);
		rapidos.add(botaoTudo);

		JLabel nota = new JLabel(
				"<html><div style='text-align:center;'>Cada "
						+ OuroEnterrado.OURO_POR_PONTO
						+ " de Ouro enterrados valem 1 Ponto de Glória"
						+ " (máximo " + OuroEnterrado.LIMITE_PONTOS_SECRETOS + ").<br>"
						+ "Os pontos contam secretamente para a vitória.</div></html>",
				SwingConstants.CENTER);
		nota.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
		nota.setForeground(EstiloComercioPorto.TINTA_SUAVE);
		nota.setAlignmentX(Component.CENTER_ALIGNMENT);

		JPanel conteudoEsquerdo = new JPanel();
		conteudoEsquerdo.setOpaque(false);
		conteudoEsquerdo.setLayout(new BoxLayout(conteudoEsquerdo, BoxLayout.Y_AXIS));
		conteudoEsquerdo.setBorder(BorderFactory.createEmptyBorder(50, 12, 8, 12));
		adicionarCentro(conteudoEsquerdo, painelCofre);
		adicionarCentro(conteudoEsquerdo, tituloOuro);
		adicionarCentro(conteudoEsquerdo, seletor);
		adicionarCentro(conteudoEsquerdo, rapidos);
		adicionarCentro(conteudoEsquerdo, sugestaoLabel);
		adicionarCentro(conteudoEsquerdo, nota);
		conteudoEsquerdo.add(Box.createVerticalGlue());

		PainelSecao secaoDeposito = new PainelSecao("BAÚ DO TESOURO / DEPÓSITO");
		secaoDeposito.add(conteudoEsquerdo, BorderLayout.CENTER);

		painelMapa.setAlignmentX(Component.CENTER_ALIGNMENT);
		painelMapa.setPreferredSize(new Dimension(480, 124));
		painelMapa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
		painelProgresso.setAlignmentX(Component.CENTER_ALIGNMENT);
		painelProgresso.setPreferredSize(new Dimension(480, 158));
		painelProgresso.setMaximumSize(new Dimension(Integer.MAX_VALUE, 166));

		JPanel conteudoDireito = new JPanel();
		conteudoDireito.setOpaque(false);
		conteudoDireito.setLayout(new BoxLayout(conteudoDireito, BoxLayout.Y_AXIS));
		conteudoDireito.setBorder(BorderFactory.createEmptyBorder(50, 12, 8, 12));
		adicionarCentro(conteudoDireito, painelMapa);
		adicionarCentro(conteudoDireito, localLabel);
		adicionarCentro(conteudoDireito, painelProgresso);
		adicionarCentro(conteudoDireito, avisoLabel);
		adicionarCentro(conteudoDireito, motivoLabel);
		conteudoDireito.add(Box.createVerticalGlue());

		PainelSecao secaoProgresso = new PainelSecao("MAPA DO ESCONDERIJO & PROGRESSO");
		secaoProgresso.add(conteudoDireito, BorderLayout.CENTER);

		JPanel colunas = new JPanel(new GridLayout(1, 2, 18, 0));
		colunas.setOpaque(false);
		colunas.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
		colunas.add(secaoDeposito);
		colunas.add(secaoProgresso);
		definirCentro(colunas);

		statusLabel.setForeground(EstiloComercioPorto.CREME);
		statusLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		statusLabel.setPreferredSize(new Dimension(350, 62));
		painelResumo.setPreferredSize(new Dimension(360, 62));

		JPanel rodape = new JPanel(new BorderLayout(12, 0));
		rodape.setOpaque(false);
		rodape.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
		rodape.add(statusLabel, BorderLayout.WEST);
		rodape.add(painelResumo, BorderLayout.CENTER);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
		botoes.setOpaque(false);
		botoes.add(botaoConfirmar);
		botoes.add(botaoVoltar);
		rodape.add(botoes, BorderLayout.EAST);
		definirRodape(rodape);

		atualizarUI();
	}

	private static void adicionarCentro(JPanel painel, Component componente) {
		if (componente instanceof javax.swing.JComponent jc) {
			jc.setAlignmentX(Component.CENTER_ALIGNMENT);
		}
		painel.add(componente);
		painel.add(Box.createVerticalStrut(5));
	}

	@Override
	protected boolean ehTelaCompra() {
		return false;
	}

	@Override
	protected String textoLegenda() {
		return "Enterrar tesouro — o ouro enterrado vale glória secreta";
	}

	@Override
	String statusRodape() {
		return "Enterrar tesouro — escolha a quantia e confirme (1 ação de porto).";
	}

	@Override
	protected void aoIniciar() {
		atualizarUI();
	}

	@Override
	protected void aoAtualizar() {
		JsonObject capitao = recursos.getObject("capitao").orElse(JsonObject.empty());
		portoOrigem = capitao.getString("portoOrigem").orElse("");
		portoOrigemNome = nomePorto(portoOrigem);
		JsonObject posicao = publica.getObject("posicoes")
				.flatMap(posicoes -> posicoes.getObject(meuId)).orElse(JsonObject.empty());
		zonaAtual = posicao.getString("zona").orElse("");
		taxaZona = ZONA_ST_MAARTEN.equalsIgnoreCase(zonaAtual) ? TAXA_ST_MAARTEN : 0;

		ouroEnterrado = Math.max(0, inteiro(recursos, "ouroEnterrado", ouroEnterrado));
		pontosSecretos = recursos.getNumber("pontosSecretos").isPresent()
				? Math.max(0, Math.min(OuroEnterrado.LIMITE_PONTOS_SECRETOS,
						inteiro(recursos, "pontosSecretos", 0)))
				: OuroEnterrado.pontosSecretos(ouroEnterrado);

		int maximo = maximoSelecionavel();
		if (!selecaoInicializada) {
			selecaoInicializada = true;
			quantidadeSelecionada = Math.min(maximo, restanteParaProximoPonto());
		} else {
			quantidadeSelecionada = Math.max(0, Math.min(quantidadeSelecionada, maximo));
		}
		atualizarCampo();
		atualizarUI();
	}

	private String nomePorto(String id) {
		String procurado = id == null ? "" : id.trim();
		if (procurado.isEmpty()) {
			return "";
		}
		JsonObject mesa = publica.getObject("tabuleiro").orElse(publica);
		for (JsonValue valor : mesa.getArray("portos").orElse(JsonArray.empty()).values()) {
			if (valor instanceof JsonObject objeto
					&& procurado.equals(objeto.getString("id").orElse(""))) {
				String nome = objeto.getString("nome").orElse("");
				return nome.isBlank() ? procurado : nome;
			}
		}
		return procurado;
	}

	private void atualizarCampo() {
		atualizandoCampo = true;
		try {
			campoQuantidade.setText(String.valueOf(Math.max(0, quantidadeSelecionada)));
		} finally {
			atualizandoCampo = false;
		}
	}

	private void quantidadeDigitada() {
		if (atualizandoCampo) {
			return;
		}
		String texto = campoQuantidade.getText() == null ? "" : campoQuantidade.getText().replaceAll("\\D", "");
		if (texto.isEmpty()) {
			quantidadeSelecionada = 0;
		} else {
			try {
				quantidadeSelecionada = Math.max(0, Integer.parseInt(texto));
			} catch (NumberFormatException e) {
				quantidadeSelecionada = maximoSelecionavel();
			}
		}
		atualizarUI();
	}

	private void alterarQuantidade(int delta) {
		definirQuantidade(quantidadeSelecionada + delta);
	}

	private void definirQuantidade(int valor) {
		int maximo = maximoSelecionavel();
		quantidadeSelecionada = Math.max(0, Math.min(valor, maximo));
		atualizarCampo();
		atualizarUI();
	}

	private int maximoSelecionavel() {
		return Math.max(0, ouro - taxaZona);
	}

	private int restanteParaProximoPonto() {
		if (pontosSecretos >= OuroEnterrado.LIMITE_PONTOS_SECRETOS) {
			return 0;
		}
		int resto = Math.max(0, ouroEnterrado) % OuroEnterrado.OURO_POR_PONTO;
		return OuroEnterrado.OURO_POR_PONTO - resto;
	}

	private int pontosPrevistos() {
		return OuroEnterrado.pontosSecretos(Math.max(0, ouroEnterrado) + Math.max(0, quantidadeSelecionada));
	}

	private int pontosPendentes() {
		return Math.max(0, pontosPrevistos() - pontosSecretos);
	}

	private boolean quantidadeValida() {
		return quantidadeSelecionada > 0 && quantidadeSelecionada <= maximoSelecionavel();
	}

	private boolean podeEditar() {
		return !enviando && podeOperar() && !atividadeUsada(AcaoPorto.ATIVIDADE_ENTERRAR_OURO);
	}

	private boolean portoPermitido() {
		if (podeNoPortoOrigem()) {
			return true;
		}
		if (ZONA_ST_MAARTEN.equalsIgnoreCase(zonaAtual)) {
			return true;
		}
		return portosAdicionais().stream().anyMatch(nome ->
				normalizar(nome).equals(normalizar(portoNome))
						|| normalizar(nome).equals(normalizar(portoId)));
	}

	private boolean podeNoPortoOrigem() {
		return !portoOrigem.isBlank() && portoOrigem.equalsIgnoreCase(portoId);
	}

	private java.util.Set<String> portosAdicionais() {
		JsonObject capitao = recursos.getObject("capitao").orElse(JsonObject.empty());
		JsonObject habilidade = capitao.getObject("habilidade").orElse(JsonObject.empty());
		if (!HabilidadeCapitao.OURO_ENTERRADO_PORTO_ADICIONAL
				.equalsIgnoreCase(habilidade.getString("codigo").orElse(""))) {
			return java.util.Set.of();
		}
		String portos = habilidade.getObject("parametros")
				.flatMap(parametros -> parametros.getString("portos")).orElse("");
		if (portos.isBlank()) {
			return java.util.Set.of();
		}
		java.util.Set<String> lidos = new java.util.LinkedHashSet<>();
		for (String nome : portos.split(",")) {
			if (!nome.isBlank()) {
				lidos.add(nome.trim());
			}
		}
		return lidos;
	}

	private static String normalizar(String valor) {
		if (valor == null) {
			return "";
		}
		String semAcento = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return semAcento.trim().toLowerCase(Locale.ROOT);
	}

	private void atualizarUI() {
		int maximo = maximoSelecionavel();
		boolean podeEditar = podeEditar();
		botaoMenos.setEnabled(podeEditar && quantidadeSelecionada > 0);
		botaoMais.setEnabled(podeEditar && quantidadeSelecionada < maximo);
		campoQuantidade.setEnabled(podeEditar);

		int restantePonto = restanteParaProximoPonto();
		boolean podeCompletar = restantePonto > 0 && restantePonto <= maximo;
		if (pontosSecretos >= OuroEnterrado.LIMITE_PONTOS_SECRETOS) {
			botaoProximo.setText("PONTO DE GLÓRIA MÁXIMO");
		} else if (podeCompletar) {
			botaoProximo.setText("COMPLETAR +1 GLÓRIA (" + restantePonto + " OURO)");
		} else {
			botaoProximo.setText("SEM OURO PARA O PRÓXIMO PONTO");
		}
		botaoProximo.setEnabled(podeEditar && podeCompletar);
		botaoTudo.setEnabled(podeEditar && maximo > 0);
		botaoConfirmar.setEnabled(podeEditar && quantidadeValida());

		String motivo = motivoIndisponivel();
		if (motivo.isBlank() && atividadeUsada(AcaoPorto.ATIVIDADE_ENTERRAR_OURO)) {
			motivo = "O enterro já foi realizado nesta ação de porto.";
		}
		if (motivo.isBlank() && enviando) {
			motivo = "Enviando o enterro ao servidor...";
		}
		motivoLabel.setText(motivo.isBlank() ? " " : motivo);

		if (quantidadeSelecionada <= 0) {
			sugestaoLabel.setText("Informe uma quantia positiva de Ouro para enterrar.");
			sugestaoLabel.setForeground(new Color(0x9B2C1F));
		} else if (quantidadeSelecionada > maximo) {
			sugestaoLabel.setText("Quantia acima do Ouro disponível a bordo (máximo " + numero(maximo) + ").");
			sugestaoLabel.setForeground(new Color(0x9B2C1F));
		} else if (pontosPendentes() > 0) {
			int pendentes = pontosPendentes();
			sugestaoLabel.setText("Enterrar " + numero(quantidadeSelecionada) + " de Ouro libera +" + pendentes
					+ (pendentes == 1 ? " Ponto de Glória!" : " Pontos de Glória!"));
			sugestaoLabel.setForeground(new Color(0x2E6B4A));
		} else if (pontosSecretos >= OuroEnterrado.LIMITE_PONTOS_SECRETOS) {
			sugestaoLabel.setText("Limite de " + OuroEnterrado.LIMITE_PONTOS_SECRETOS
					+ " Pontos de Glória por Ouro enterrado atingido.");
			sugestaoLabel.setForeground(EstiloComercioPorto.TINTA);
		} else {
			int falta = Math.max(0, restantePonto - quantidadeSelecionada);
			sugestaoLabel.setText("Enterrar " + numero(quantidadeSelecionada)
					+ " de Ouro não libera novo ponto; faltam " + numero(falta) + " para o próximo.");
			sugestaoLabel.setForeground(EstiloComercioPorto.TINTA);
		}

		String local = portoNome == null || portoNome.isBlank() ? portoId : portoNome;
		String origem = portoOrigemNome == null || portoOrigemNome.isBlank() ? "—" : portoOrigemNome;
		localLabel.setText("Local: " + local + "  •  Porto de origem: " + origem);

		StringBuilder aviso = new StringBuilder("<html><div style='text-align:center;'>");
		if (!portoPermitido()) {
			aviso.append("<font color='#9B2C1F'><b>Atenção:</b> este não é o seu porto de origem (")
					.append(origem).append(").<br>O enterro só é aceito no porto de origem ou em portos"
							+ "<br>liberados pela habilidade do capitão.</font><br>");
		}
		if (taxaZona > 0) {
			aviso.append("<font color='#9B2C1F'><b>St. Maarten:</b> taxa de ").append(taxaZona)
					.append(" Ouro por enterro descontada do Ouro a bordo.</font><br>");
		}
		aviso.append("O Ouro enterrado fica secreto no porto de origem:<br>os outros jogadores veem quantas vezes "
				+ "você enterrou,<br>mas não a quantia. Os pontos contam para a vitória.</div></html>");
		avisoLabel.setText(aviso.toString());

		int restanteABordo = Math.max(0,
				ouro - quantidadeSelecionada - (quantidadeSelecionada > 0 ? taxaZona : 0));
		StringBuilder status = new StringBuilder("<html><b>Status:</b> ")
				.append(numero(Math.max(0, quantidadeSelecionada)))
				.append(" Ouro selecionado(s) para enterrar<br><b>Ouro restante a bordo:</b> ")
				.append(numero(restanteABordo));
		if (taxaZona > 0) {
			status.append(" <font color='#F08C7F'>(taxa ").append(taxaZona).append(")</font>");
		}
		status.append("</html>");
		statusLabel.setText(status.toString());

		revalidate();
		repaint();
	}

	@Override
	protected void confirmar() {
		if (enviando) {
			return;
		}
		String motivo = motivoIndisponivel();
		if (!motivo.isBlank()) {
			mostrarErro(motivo);
			return;
		}
		if (atividadeUsada(AcaoPorto.ATIVIDADE_ENTERRAR_OURO)) {
			mostrarErro("O enterro já foi realizado nesta ação de porto.");
			return;
		}
		if (quantidadeSelecionada <= 0) {
			mostrarErro("Informe uma quantidade positiva de ouro a enterrar.");
			return;
		}
		int maximo = maximoSelecionavel();
		if (quantidadeSelecionada > maximo) {
			mostrarErro("Ouro a bordo insuficiente para enterrar: pedido " + quantidadeSelecionada
					+ (taxaZona > 0 ? " + taxa " + taxaZona : "") + ", disponível " + ouro);
			return;
		}
		enviando = true;
		atualizarUI();
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_ENTERRAR_OURO)
				.put("quantidade", BigDecimal.valueOf(quantidadeSelecionada))
				.build(), "Enterrar ouro no porto");
	}

	@Override
	protected boolean aoResultadoAplicado(JsonObject resultado) {
		if (!AcaoPorto.ATIVIDADE_ENTERRAR_OURO
				.equalsIgnoreCase(resultado.getString("atividade").orElse(""))) {
			return false;
		}
		enviando = false;
		ouro = inteiro(resultado, "ouro", ouro);
		ouroEnterrado = inteiro(resultado, "ouroEnterrado", ouroEnterrado);
		pontosSecretos = Math.max(0, Math.min(OuroEnterrado.LIMITE_PONTOS_SECRETOS,
				inteiro(resultado, "pontosSecretos", OuroEnterrado.pontosSecretos(ouroEnterrado))));
		quantidadeSelecionada = 0;
		atualizarCampo();
		atualizarUI();
		return true;
	}

	@Override
	void aoReceber(Envelope envelope) {
		super.aoReceber(envelope);
		if (envelope != null && envelope.tipo() == TipoMensagem.RESULTADO_COMANDO) {
			JsonObject resposta = envelope.payload();
			if (!resposta.getBoolean("aplicado").orElse(false)) {
				enviando = false;
				atualizarUI();
			}
		}
	}

	@Override
	protected void aoErroRecebido(String codigo, String mensagem) {
		enviando = false;
		atualizarUI();
	}

	@Override
	protected void aoFalhaEnvio(String mensagem) {
		enviando = false;
		atualizarUI();
	}

	@Override
	protected void pintarCabecalho(Graphics2D g2, int largura) {
		EstiloComercioPorto.pintarPlacaTitulo(g2, largura / 2, 8, "ENTERRAR TESOURO - COVA SECRETA", 22f);
		g2.setColor(EstiloComercioPorto.cor(0x120A05, 130));
		g2.fillRect(0, 55, largura, ALTURA_CABECALHO - 58);
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.6f));
		g2.drawLine(0, 56, largura, 56);
		g2.drawLine(0, ALTURA_CABECALHO - 3, largura, ALTURA_CABECALHO - 3);
		pintarJogador(g2, 18, Math.max(240, largura / 3));
		pintarEstatisticas(g2, Math.max(320, largura - 18), 64);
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

	private void pintarEstatisticas(Graphics2D g2, int xDireita, int y) {
		linhaEstatistica(g2, xDireita, y, "OURO NO NAVIO", EstiloComercioPorto.numero(ouro), 0);
		linhaEstatistica(g2, xDireita, y + 24, "OURO ENTERRADO TOTAL",
				EstiloComercioPorto.numero(ouroEnterrado), 1);
		linhaEstatistica(g2, xDireita, y + 48, "AÇÕES RESTANTES",
				acoesRestantes + " / " + ACOES_POR_TURNO, 2);
	}

	private static void linhaEstatistica(Graphics2D g2, int xDireita, int y, String rotulo, String valor,
			int icone) {
		Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f);
		g2.setFont(fonte);
		String texto = rotulo + ": " + valor;
		String visivel = EstiloComercioPorto.textoQueCabe(g2, texto, fonte, 290);
		int larguraTexto = g2.getFontMetrics().stringWidth(visivel);
		g2.setColor(new Color(0xE8D9B5));
		g2.drawString(visivel, xDireita - larguraTexto - 22, y);
		int ix = xDireita - 10;
		switch (icone) {
		case 0 -> EstiloComercioPorto.desenharMoeda(g2, ix, y - 4, 7);
		case 1 -> EstiloComercioPorto.desenharCaixa(g2, ix - 7, y - 12, 15, 12);
		default -> EstiloComercioPorto.desenharAncora(g2, ix, y - 4, 13);
		}
	}

	private String numero(int valor) {
		return EstiloComercioPorto.numero(valor);
	}

	int ouroEnterradoTotal() {
		return ouroEnterrado;
	}

	int pontosSecretosAtuais() {
		return pontosSecretos;
	}

	int quantidadeSelecionada() {
		return quantidadeSelecionada;
	}

	int maximoSelecionavelTela() {
		return maximoSelecionavel();
	}

	int taxaZona() {
		return taxaZona;
	}

	String textoStatus() {
		return statusLabel.getText();
	}

	String textoSugestao() {
		return sugestaoLabel.getText();
	}

	String textoLocal() {
		return localLabel.getText();
	}

	String textoAviso() {
		return avisoLabel.getText();
	}

	String textoMotivo() {
		return motivoLabel.getText();
	}

	EstiloComercioPorto.BotaoPorto botaoMenosTela() {
		return botaoMenos;
	}

	EstiloComercioPorto.BotaoPorto botaoMaisTela() {
		return botaoMais;
	}

	EstiloComercioPorto.BotaoPorto botaoProximoTela() {
		return botaoProximo;
	}

	EstiloComercioPorto.BotaoPorto botaoTudoTela() {
		return botaoTudo;
	}

	JTextField campoQuantidadeTela() {
		return campoQuantidade;
	}

	/** Seção em pergaminho com placa escura de título, no padrão das telas dedicadas. */
	private static final class PainelSecao extends JPanel {

		private static final long serialVersionUID = 1L;
		private final String titulo;

		PainelSecao(String titulo) {
			this.titulo = titulo == null ? "" : titulo;
			setOpaque(false);
			setLayout(new BorderLayout());
			setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				EstiloComercioPorto.pintarCartaoPergaminho(g2, w, h);
				pintarPlacaSecao(g2, w / 2, 8, titulo, Math.min(w - 44, 460));
			} finally {
				g2.dispose();
			}
		}

		private static void pintarPlacaSecao(Graphics2D g2, int centroX, int y, String texto,
				int larguraMaxima) {
			Font fonte = EstiloComercioPorto.fonte(Font.BOLD, 13f);
			g2.setFont(fonte);
			FontMetrics fm = g2.getFontMetrics();
			int largura = Math.min(fm.stringWidth(texto) + 64, larguraMaxima);
			int altura = 34;
			int x = centroX - largura / 2;
			RoundRectangle2D placa = new RoundRectangle2D.Double(x, y, largura, altura, 10, 10);
			g2.setColor(new Color(0, 0, 0, 90));
			g2.fill(new RoundRectangle2D.Double(x + 2, y + 3, largura, altura, 10, 10));
			g2.setPaint(new GradientPaint(x, y, new Color(0x3E2615), x, y + altura, new Color(0x1C1008)));
			g2.fill(placa);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(2f));
			g2.draw(placa);
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			g2.setFont(fonte);
			String visivel = EstiloComercioPorto.textoQueCabe(g2, texto, fonte, largura - 18);
			EstiloComercioPorto.textoCentralizado(g2, visivel, centroX,
					y + (altura - fm.getHeight()) / 2 + fm.getAscent());
		}
	}

	/** Painel pintado do cabeçalho: apenas aparência, sem interação. */
	private static final class PainelCofre extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelCofre() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				if (w <= 20 || h <= 20) {
					return;
				}
				int cx = w / 2;
				int chaoY = (int) (h * 0.86);
				g2.setPaint(new GradientPaint(0, 0, new Color(0xE9D6A7), 0, h, new Color(0xC9AD74)));
				g2.fill(new RoundRectangle2D.Double(6, 4, w - 12, h - 8, 18, 18));
				g2.setColor(EstiloComercioPorto.cor(0x8A6A34, 150));
				g2.setStroke(new BasicStroke(1.4f));
				g2.draw(new RoundRectangle2D.Double(6, 4, w - 12, h - 8, 18, 18));

				g2.setPaint(new GradientPaint(0, chaoY - 10, new Color(0xD8BE8A), 0, h - 6,
						new Color(0xA98A54)));
				g2.fill(new Ellipse2D.Double(cx - w * 0.34, chaoY - 20, w * 0.68, Math.max(18, h * 0.20)));
				g2.setColor(new Color(0x7A5A2A, true));
				g2.fill(new Ellipse2D.Double(cx - w * 0.26, chaoY - 2, w * 0.52, Math.max(12, h * 0.12)));

				int larguraBau = (int) Math.min(w * 0.52, 250);
				int alturaBau = (int) Math.min(h * 0.42, 82);
				int xBau = cx - larguraBau / 2;
				int yBau = chaoY - alturaBau - 8;

				g2.setPaint(new GradientPaint(xBau, (int) (yBau - alturaBau * 0.9), new Color(0x9A6633),
						xBau, yBau, new Color(0x4E2E14)));
				g2.fill(new RoundRectangle2D.Double(xBau - 4, yBau - alturaBau * 0.82, larguraBau + 8,
						alturaBau * 0.78, 22, 22));
				g2.setColor(new Color(0x2C1A0C));
				g2.setStroke(new BasicStroke(2f));
				g2.draw(new RoundRectangle2D.Double(xBau - 4, yBau - alturaBau * 0.82, larguraBau + 8,
						alturaBau * 0.78, 22, 22));
				g2.setColor(new Color(0x555B61));
				g2.fillRect(xBau + larguraBau / 5, yBau - (int) (alturaBau * 0.82),
						Math.max(8, larguraBau / 12), (int) (alturaBau * 0.78));
				g2.fillRect(xBau + larguraBau - larguraBau / 5 - Math.max(8, larguraBau / 12),
						yBau - (int) (alturaBau * 0.82), Math.max(8, larguraBau / 12),
						(int) (alturaBau * 0.78));

				for (int i = 0; i < 26; i++) {
					double angulo = i * 2.39996;
					double raio = Math.sqrt(i / 26.0);
					int moedaX = (int) (cx + Math.cos(angulo) * raio * larguraBau * 0.36);
					int moedaY = (int) (yBau - alturaBau * 0.18 - Math.sin(angulo) * raio * alturaBau * 0.24);
					EstiloComercioPorto.desenharMoeda(g2, moedaX, moedaY, 7);
				}

				g2.setPaint(new GradientPaint(xBau, yBau, new Color(0x8A5A2B), xBau, yBau + alturaBau,
						new Color(0x4A2810)));
				g2.fill(new RoundRectangle2D.Double(xBau, yBau, larguraBau, alturaBau, 10, 10));
				g2.setColor(new Color(0x2C1A0C));
				g2.setStroke(new BasicStroke(2.2f));
				g2.draw(new RoundRectangle2D.Double(xBau, yBau, larguraBau, alturaBau, 10, 10));
				g2.setColor(EstiloComercioPorto.cor(0xC8963E, 180));
				g2.setStroke(new BasicStroke(2f));
				g2.drawLine(xBau + 6, (int) (yBau + alturaBau * 0.28), xBau + larguraBau - 6,
						(int) (yBau + alturaBau * 0.28));
				g2.drawLine(xBau + 6, (int) (yBau + alturaBau * 0.74), xBau + larguraBau - 6,
						(int) (yBau + alturaBau * 0.74));
				g2.setColor(new Color(0x555B61));
				int banda = Math.max(10, larguraBau / 12);
				g2.fillRect(xBau + larguraBau / 5, yBau, banda, alturaBau);
				g2.fillRect(xBau + larguraBau - larguraBau / 5 - banda, yBau, banda, alturaBau);

				int trave = Math.max(18, larguraBau / 7);
				RoundRectangle2D fechadura = new RoundRectangle2D.Double(cx - trave / 2, yBau + alturaBau * 0.36,
						trave, trave * 1.1, 6, 6);
				g2.setPaint(new GradientPaint(cx, (int) fechadura.getY(), EstiloComercioPorto.OURO_CLARO,
						cx, (int) (fechadura.getY() + fechadura.getHeight()), EstiloComercioPorto.OURO_ESCURO));
				g2.fill(fechadura);
				g2.setColor(new Color(0x5A3D12));
				g2.setStroke(new BasicStroke(1.4f));
				g2.draw(fechadura);
				g2.fill(new Ellipse2D.Double(cx - 3, fechadura.getY() + trave * 0.25, 6, 6));
				g2.setColor(new Color(0x5A3D12));
				g2.fillRect(cx - 1, (int) (fechadura.getY() + trave * 0.50), 2, (int) (trave * 0.35));
			} finally {
				g2.dispose();
			}
		}
	}

	private static final class PainelMapa extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelMapa() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				if (w <= 20 || h <= 20) {
					return;
				}
				RoundRectangle2D mapa = new RoundRectangle2D.Double(6, 4, w - 12, h - 8, 12, 12);
				g2.setPaint(new GradientPaint(0, 0, new Color(0xF3E6C4), w, h, new Color(0xD6BC88)));
				g2.fill(mapa);
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(2f));
				g2.draw(mapa);

				java.awt.Shape anterior = g2.getClip();
				g2.clip(mapa);
				g2.setColor(EstiloComercioPorto.cor(0x8A6A34, 55));
				g2.setStroke(new BasicStroke(1f));
				for (int x = 26; x < w; x += 46) {
					g2.drawLine(x, 5, x, h - 5);
				}
				for (int y = 22; y < h; y += 40) {
					g2.drawLine(8, y, w - 8, y);
				}
				Path2D ilha = new Path2D.Double();
				ilha.moveTo(w * 0.12, h * 0.64);
				ilha.curveTo(w * 0.22, h * 0.42, w * 0.34, h * 0.56, w * 0.44, h * 0.38);
				ilha.curveTo(w * 0.54, h * 0.20, w * 0.68, h * 0.30, w * 0.76, h * 0.22);
				ilha.curveTo(w * 0.84, h * 0.28, w * 0.72, h * 0.46, w * 0.66, h * 0.56);
				ilha.curveTo(w * 0.58, h * 0.72, w * 0.44, h * 0.64, w * 0.34, h * 0.78);
				ilha.curveTo(w * 0.24, h * 0.80, w * 0.16, h * 0.74, w * 0.12, h * 0.64);
				ilha.closePath();
				g2.setColor(new Color(0xCBB07A));
				g2.fill(ilha);
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.8f));
				g2.draw(ilha);

				g2.setColor(new Color(0x6E4E22));
				g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
						1f, new float[] { 6f, 6f }, 0f));
				Path2D rota = new Path2D.Double();
				rota.moveTo(w * 0.18, h * 0.72);
				rota.curveTo(w * 0.32, h * 0.62, w * 0.42, h * 0.46, w * 0.58, h * 0.46);
				rota.curveTo(w * 0.66, h * 0.46, w * 0.72, h * 0.38, w * 0.80, h * 0.30);
				g2.draw(rota);
				int xX = (int) (w * 0.80);
				int yX = (int) (h * 0.30);
				g2.setColor(new Color(0x9B2C1F));
				g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.drawLine(xX - 6, yX - 6, xX + 6, yX + 6);
				g2.drawLine(xX - 6, yX + 6, xX + 6, yX - 6);

				int cx = (int) (w * 0.88);
				int cy = (int) (h * 0.24);
				int r = Math.max(12, Math.min(22, h / 6));
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.4f));
				g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
				g2.drawLine(cx - r, cy, cx + r, cy);
				g2.drawLine(cx, cy - r, cx, cy + r);
				Path2D estrela = new Path2D.Double();
				for (int i = 0; i < 8; i++) {
					double angulo = i * Math.PI / 4;
					double raio = i % 2 == 0 ? r * 0.72 : r * 0.28;
					double px = cx + Math.cos(angulo) * raio;
					double py = cy + Math.sin(angulo) * raio;
					if (i == 0) {
						estrela.moveTo(px, py);
					} else {
						estrela.lineTo(px, py);
					}
				}
				estrela.closePath();
				g2.setColor(new Color(0x6E4E22));
				g2.fill(estrela);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 9f));
				g2.drawString("N", cx - 3, cy - r - 3);
				g2.setClip(anterior);
			} finally {
				g2.dispose();
			}
		}
	}

	private final class PainelProgresso extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelProgresso() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				if (w <= 20 || h <= 20) {
					return;
				}
				int limite = OuroEnterrado.LIMITE_PONTOS_SECRETOS;
				float alturaLinha = h / (float) limite;
				int pendentes = pontosPendentes();
				for (int i = 1; i <= limite; i++) {
					int y = Math.round((i - 1) * alturaLinha);
					int altura = Math.round(alturaLinha) - 4;
					boolean alcancado = pontosSecretos >= i;
					boolean atual = alcancado && i == pontosSecretos;
					boolean pendente = !alcancado && pontosSecretos + pendentes >= i;
					RoundRectangle2D linha = new RoundRectangle2D.Double(4, y + 2, w - 8, altura, 8, 8);
					if (atual) {
						g2.setColor(EstiloComercioPorto.cor(0xE7C15B, 70));
						g2.fill(linha);
					} else if (pendente) {
						g2.setColor(new Color(0x5F, 0xE3, 0x9A, 48));
						g2.fill(linha);
					} else if (alcancado) {
						g2.setColor(new Color(0x8F, 0xE3, 0xC0, 34));
						g2.fill(linha);
					} else {
						g2.setColor(new Color(0x8A, 0x6A, 0x34, 26));
						g2.fill(linha);
					}
					int cxIcone = 28;
					int cyIcone = y + 2 + altura / 2;
					if (alcancado) {
						g2.setColor(new Color(0x2E6B4A));
						g2.fill(new Ellipse2D.Double(cxIcone - 10, cyIcone - 10, 20, 20));
						desenharCheck(g2, cxIcone, cyIcone, 10, Color.WHITE);
					} else if (pendente) {
						EstiloComercioPorto.desenharMedalhaoGloria(g2, cxIcone, cyIcone, 10);
					} else {
						desenharCadeado(g2, cxIcone, cyIcone);
					}
					Font fonte = EstiloComercioPorto.fonte(Font.BOLD, 12f);
					g2.setFont(fonte);
					String texto = numero(i * OuroEnterrado.OURO_POR_PONTO) + " Ouro  •  +1 Glória";
					if (atual) {
						texto += "  (Atual)";
					} else if (pendente) {
						texto += "  (Pendente)";
					}
					g2.setColor(alcancado ? new Color(0x2E6B4A)
							: pendente ? new Color(0x7A5A16) : new Color(0x8A7A5C));
					g2.drawString(EstiloComercioPorto.textoQueCabe(g2, texto, fonte, w - 58),
							cxIcone + 18, cyIcone + 4);
				}
			} finally {
				g2.dispose();
			}
		}
	}

	private static void desenharCheck(Graphics2D g2, int cx, int cy, int r, Color cor) {
		g2.setColor(cor);
		g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.drawLine(cx - Math.round(r * 0.45f), cy, cx - Math.round(r * 0.10f),
				cy + Math.round(r * 0.40f));
		g2.drawLine(cx - Math.round(r * 0.10f), cy + Math.round(r * 0.40f),
				cx + Math.round(r * 0.50f), cy - Math.round(r * 0.40f));
	}

	private static void desenharCadeado(Graphics2D g2, int cx, int cy) {
		g2.setColor(new Color(0x8A7A5C));
		g2.setStroke(new BasicStroke(2f));
		g2.drawArc(cx - 6, cy - 10, 12, 12, 0, 180);
		g2.fillRoundRect(cx - 8, cy - 3, 16, 12, 4, 4);
	}

	private final class PainelResumoPontos extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelResumoPontos() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				if (w <= 20 || h <= 20) {
					return;
				}
				EstiloComercioPorto.pintarCartaoEscuro(g2, w, h, false);
				Font fonteRotulo = EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f);
				g2.setFont(fonteRotulo);
				g2.setColor(EstiloComercioPorto.CREME);
				String rotulo = "PONTOS DE GLÓRIA GARANTIDOS";
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, rotulo, fonteRotulo, w - 36), w / 2, 22);

				int pendentes = pontosPendentes();
				Font fonteValor = EstiloComercioPorto.fonte(Font.BOLD, 21f);
				g2.setFont(fonteValor);
				String valor = String.valueOf(pontosSecretos);
				String pendente = pendentes > 0 ? " (+" + pendentes + " Pendente" + (pendentes > 1 ? "s" : "") + ")" : "";
				Font fontePendente = EstiloComercioPorto.fonteSans(Font.BOLD, 11f);
				int larguraValor = g2.getFontMetrics().stringWidth(valor);
				int larguraPendente = pendentes > 0
						? g2.getFontMetrics(fontePendente).stringWidth(pendente) : 0;
				int conjunto = larguraValor + 22 + larguraPendente;
				int inicio = w / 2 - conjunto / 2;
				g2.setFont(fonteValor);
				g2.setColor(EstiloComercioPorto.OURO_CLARO);
				g2.drawString(valor, inicio, 49);
				EstiloComercioPorto.desenharMedalhaoGloria(g2, inicio + larguraValor + 10, 41, 9);
				if (pendentes > 0) {
					g2.setFont(fontePendente);
					g2.setColor(EstiloComercioPorto.VERDE_OK);
					g2.drawString(pendente, inicio + larguraValor + 22, 48);
				}
			} finally {
				g2.dispose();
			}
		}
	}
}
