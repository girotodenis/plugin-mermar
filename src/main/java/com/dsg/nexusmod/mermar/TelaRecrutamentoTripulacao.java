package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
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
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;

/**
 * Tela dedicada do recrutamento na taverna do porto. Ao abrir, executa o teste
 * de Liderança no servidor e mostra os dados; em caso de sucesso a tripulação
 * é completada sem custo, e em caso de falha o jogador escolhe quantos
 * marinheiros contratar por 2 Ouro cada, respeitando as vagas e o saldo.
 */
final class TelaRecrutamentoTripulacao extends TelaComercioPorto {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaRecrutamentoTripulacao.class);
	private static final int CUSTO_POR_TRIPULANTE = 2;

	record DadoUi(String face, boolean sucesso, int valorNumerico) {

		String rotulo() {
			return sucesso ? "SUCESSO" : "FALHA";
		}

		int pips() {
			if (valorNumerico > 0) {
				return Math.min(4, valorNumerico);
			}
			return switch (face == null ? "" : face) {
				case "UM" -> 1;
				case "DOIS" -> 2;
				case "TRES" -> 3;
				case "QUATRO" -> 4;
				default -> 0;
			};
		}
	}

	private final JPanel painelAtividade = new JPanel();
	private final PainelTeste painelTeste = new PainelTeste();
	private final PainelRecrutamento painelRecrutamento = new PainelRecrutamento();
	private final JLabel feedbackExtra = new JLabel("", SwingConstants.CENTER);

	private String periciaTeste = "Liderança";
	private List<DadoUi> dados = List.of();
	private int sucessosDados;
	private int totalDados;
	private int liderancaDados;
	private Boolean sucesso;
	private boolean testeRecebido;
	private boolean resultadoAplicado;
	private boolean confirmacaoEnviada;
	private boolean confirmacaoAutomatica;
	private boolean selecaoAjustada;
	private int selecionados;
	private int contratados;
	private int custoAplicado;
	private int custoPorTripulante = CUSTO_POR_TRIPULANTE;
	private int tripulacaoAtual;
	private int capacidadeTripulacao;
	private int faltantes;
	private String efeitoRelatado = "";
	private String mensagemErro = "";
	private boolean iniciadoTeste;

	TelaRecrutamentoTripulacao(Catalogo catalogo, Enviador enviador, BarramentoRede barramento,
			Runnable aoVoltar) {
		super(catalogo, enviador, barramento, aoVoltar, "ROLAR TESTE DE LIDERANÇA");
		botaoConfirmar.setName("confirmarRecrutamento");
		botaoConfirmar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		botaoConfirmar.setToolTipText("Rola o teste de Liderança e depois aplica o recrutamento");
		botaoVoltar.setText("CANCELAR / VOLTAR");
		botaoVoltar.setName("fecharRecrutamento");
		botaoVoltar.setToolTipText("Fecha o recrutamento sem confirmar");
		feedbackExtra.setForeground(EstiloComercioPorto.CREME);
		feedbackExtra.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		feedbackLabel().setVisible(false);

		painelAtividade.setLayout(new GridLayout(2, 1, 0, 8));
		painelAtividade.setOpaque(false);
		painelAtividade.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
		painelAtividade.add(painelTeste);
		painelAtividade.add(painelRecrutamento);
		definirCentro(painelAtividade);

		JPanel rodape = new JPanel(new BorderLayout(0, 4));
		rodape.setOpaque(false);
		rodape.add(feedbackExtra, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6));
		botoes.setOpaque(false);
		botoes.add(botaoVoltar);
		botoes.add(botaoConfirmar);
		rodape.add(botoes, BorderLayout.CENTER);
		definirRodape(rodape);

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
				"mermar-fechar-recrutamento");
		getActionMap().put("mermar-fechar-recrutamento", new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public void actionPerformed(ActionEvent evento) {
				cancelar();
			}
		});
	}

	@Override
	protected boolean ehTelaCompra() {
		return false;
	}

	@Override
	protected String textoLegenda() {
		return "Recrutamento na taverna — teste de Liderança e contratação de tripulantes";
	}

	@Override
	String statusRodape() {
		return "Recrutamento na taverna — role o teste de Liderança para continuar.";
	}

	@Override
	protected void aoIniciar() {
		if (enviador == null) {
			mensagemErro = "Sem conexão ativa para enviar comandos.";
		} else if (atividadeUsada(AcaoPorto.ATIVIDADE_RECRUTAR)) {
			mensagemErro = "O recrutamento já foi realizado nesta ação de porto.";
		} else if (tripulacaoAtual >= capacidadeTripulacao && capacidadeTripulacao > 0) {
			mensagemErro = "A tripulação já está completa.";
		}
		if (!mensagemErro.isBlank()) {
			notificador.erro(mensagemErro);
		}
		atualizarLegenda();
		atualizarControles();
	}

	private void iniciarTeste() {
		if (iniciadoTeste) {
			return;
		}
		iniciadoTeste = true;
		enviar(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.put("operacao", AcaoPorto.RECRUTAMENTO_TESTAR)
				.build(), "Teste de Liderança para recrutar");
		atualizarLegenda();
		atualizarControles();
	}

	@Override
	protected void aoAtualizar() {
		JsonObject capitao = recursos.getObject("capitao").orElse(JsonObject.empty());
		JsonObject pericias = capitao.getObject("pericias").orElse(JsonObject.empty());
		liderancaDados = inteiro(pericias, "lideranca", liderancaDados);
		JsonObject navio = recursos.getObject("navio").orElse(JsonObject.empty());
		int capacidade = inteiro(navio, "tripulacao", capacidadeTripulacao);
		if (capacidade > 0) {
			capacidadeTripulacao = capacidade;
		}
		if (recursos.getNumber("tripulacaoAtual").isPresent()) {
			tripulacaoAtual = inteiro(recursos, "tripulacaoAtual", tripulacaoAtual);
		} else if (tripulacaoAtual <= 0 && capacidadeTripulacao > 0) {
			tripulacaoAtual = capacidadeTripulacao;
		}
		faltantes = Math.max(0, capacidadeTripulacao - tripulacaoAtual);
		if (!resultadoAplicado && sucesso == null && !selecaoAjustada) {
			selecionados = 0;
		} else if (!resultadoAplicado && Boolean.FALSE.equals(sucesso) && !selecaoAjustada) {
			selecionados = maximoSelecionavel();
		}
		atualizarLegenda();
		atualizarControles();
	}

	private void atualizarLegenda() {
		if (!mensagemErro.isBlank()) {
			feedbackExtra.setText(mensagemErro);
			return;
		}
		if (!testeRecebido) {
			feedbackExtra.setText(iniciadoTeste ? "Rolando o teste de Liderança..."
					: "Clique em ROLAR TESTE DE LIDERANÇA para rolar " + dadosDeLideranca() + " dado(s).");
		} else if (Boolean.TRUE.equals(sucesso) && !resultadoAplicado) {
			feedbackExtra.setText("Aprovado — Recrutamento Gratuito.");
		} else if (Boolean.TRUE.equals(sucesso)) {
			feedbackExtra.setText(efeitoRelatado);
		} else if (resultadoAplicado) {
			feedbackExtra.setText(efeitoRelatado);
		} else {
			feedbackExtra.setText("Falhou — Custo: " + custoPorTripulante + " em Ouro por tripulante.");
		}
	}

	@Override
	protected void confirmar() {
		if (resultadoAplicado) {
			operacaoConfirmada = true;
			concluirEVoltar();
			return;
		}
		if (!mensagemErro.isBlank() || confirmacaoEnviada) {
			return;
		}
		if (!testeRecebido) {
			iniciarTeste();
			return;
		}
		if (sucesso == null) {
			return;
		}
		if (Boolean.TRUE.equals(sucesso)) {
			enviarConfirmacao(faltantes);
		} else {
			enviarConfirmacao(selecionados);
		}
	}

	@Override
	protected void cancelar() {
		if (iniciadoTeste && !resultadoAplicado) {
			enviarCancelamento();
		}
		super.cancelar();
	}

	private void enviarConfirmacao(int quantidade) {
		if (confirmacaoEnviada || enviador == null) {
			return;
		}
		confirmacaoEnviada = true;
		confirmacaoAutomatica = Boolean.TRUE.equals(sucesso);
		JsonObject comando = JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
				.put("operacao", AcaoPorto.RECRUTAMENTO_CONFIRMAR)
				.put("tripulantes", BigDecimal.valueOf(Math.max(0, quantidade)))
				.build();
		atualizarControles();
		enviar(comando, "Confirmar recrutamento");
	}

	private void enviarCancelamento() {
		if (enviador == null) {
			return;
		}
		Thread.ofVirtual().name("mermar-recrutamento-cancelar").start(() -> {
			try {
				enviador.enviar(JsonObject.builder()
						.put("acao", Partida.ACAO_PORTO)
						.put("atividade", AcaoPorto.ATIVIDADE_RECRUTAR)
						.put("operacao", AcaoPorto.RECRUTAMENTO_CANCELAR)
						.build());
			} catch (Exception e) {
				LOG.debug("Falha ao cancelar recrutamento pendente", e);
			}
		});
	}

	@Override
	protected boolean aoResultadoAplicado(JsonObject resultado) {
		String operacao = resultado.getString("operacao").orElse("").trim().toUpperCase(Locale.ROOT);
		if (AcaoPorto.RECRUTAMENTO_TESTAR.equals(operacao)) {
			processarTeste(resultado);
			return false;
		}
		if (AcaoPorto.RECRUTAMENTO_CONFIRMAR.equals(operacao)) {
			processarConfirmacao(resultado);
			if (confirmacaoAutomatica) {
				confirmacaoAutomatica = false;
				return false;
			}
			return true;
		}
		return false;
	}

	@Override
	protected void aoErroRecebido(String codigo, String mensagem) {
		mensagemErro = codigo + ": " + mensagem;
		confirmacaoEnviada = false;
		notificador.erro(mensagemErro);
		atualizarLegenda();
		atualizarControles();
	}

	@Override
	protected void aoFalhaEnvio(String mensagem) {
		mensagemErro = "Falha ao enviar: " + mensagem;
		confirmacaoEnviada = false;
		notificador.erro(mensagemErro);
		atualizarLegenda();
		atualizarControles();
	}

	private void processarTeste(JsonObject resultado) {
		testeRecebido = true;
		mensagemErro = "";
		sucesso = resultado.getBoolean("sucesso").orElse(false);
		custoPorTripulante = inteiro(resultado, "custoPorTripulante", custoPorTripulante);
		capacidadeTripulacao = inteiro(resultado, "capacidade", capacidadeTripulacao);
		tripulacaoAtual = inteiro(resultado, "tripulacaoAtual", tripulacaoAtual);
		faltantes = inteiro(resultado, "faltantes",
				Math.max(0, capacidadeTripulacao - tripulacaoAtual));
		ouro = inteiro(resultado, "ouro", ouro);
		lerTeste(resultado.getObject("teste").orElse(null));
		if (Boolean.TRUE.equals(sucesso)) {
			selecionados = faltantes;
			selecaoAjustada = false;
			enviarConfirmacao(faltantes);
		} else {
			selecionados = maximoSelecionavel();
			selecaoAjustada = false;
			confirmacaoEnviada = false;
		}
		atualizarLegenda();
		atualizarControles();
		if (Boolean.TRUE.equals(sucesso)) {
			notificador.sucesso(feedbackExtra.getText());
		} else {
			notificador.aviso(feedbackExtra.getText());
		}
	}

	private void processarConfirmacao(JsonObject resultado) {
		resultadoAplicado = true;
		confirmacaoEnviada = false;
		mensagemErro = "";
		sucesso = resultado.getBoolean("sucesso").orElse(sucesso);
		contratados = inteiro(resultado, "contratados", 0);
		custoAplicado = inteiro(resultado, "custo", 0);
		capacidadeTripulacao = inteiro(resultado, "capacidade", capacidadeTripulacao);
		tripulacaoAtual = inteiro(resultado, "tripulacaoAtual", tripulacaoAtual);
		ouro = inteiro(resultado, "ouro", ouro);
		faltantes = Math.max(0, capacidadeTripulacao - tripulacaoAtual);
		if (dados.isEmpty()) {
			lerTeste(resultado.getObject("teste").orElse(null));
		}
		selecionados = contratados;
		selecaoAjustada = true;
		if (Boolean.TRUE.equals(sucesso)) {
			efeitoRelatado = contratados > 0
					? "Tripulação completada até o limite da embarcação (+" + contratados
							+ (contratados == 1 ? " Marinheiro" : " Marinheiros") + ") — custo 0 Ouro."
					: "A tripulação já estava completa — custo 0 Ouro.";
		} else if (contratados > 0) {
			efeitoRelatado = "Contratados " + contratados
					+ (contratados == 1 ? " marinheiro" : " marinheiros") + " por " + custoAplicado
					+ " Ouro (" + custoPorTripulante + " Ouro por tripulante).";
		} else if (faltantes <= 0) {
			efeitoRelatado = "A tripulação já estava completa.";
		} else if (custoPorTripulante > 0 && ouro < custoPorTripulante) {
			efeitoRelatado = "Ouro insuficiente para contratar marinheiros.";
		} else {
			efeitoRelatado = "Nenhum marinheiro contratado.";
		}
		atualizarLegenda();
		atualizarControles();
		if (Boolean.TRUE.equals(sucesso)) {
			notificador.sucesso(feedbackExtra.getText());
		} else {
			notificador.info(feedbackExtra.getText());
		}
	}

	private void lerTeste(JsonObject teste) {
		if (teste == null) {
			dados = List.of();
			sucessosDados = 0;
			totalDados = 0;
			return;
		}
		periciaTeste = rotuloPericia(teste.getString("pericia").orElse("LIDERANCA"));
		List<DadoUi> lidos = new ArrayList<>();
		for (JsonValue valor : teste.getArray("dados").orElse(JsonArray.empty()).values()) {
			if (valor instanceof JsonObject dado) {
				lidos.add(new DadoUi(dado.getString("face").orElse(""),
						dado.getBoolean("sucesso").orElse(false),
						dado.getNumber("valorNumerico").map(BigDecimal::intValue).orElse(0)));
			}
		}
		dados = List.copyOf(lidos);
		sucessosDados = inteiro(teste, "sucessos", 0);
		totalDados = inteiro(teste, "quantidadeDados", dados.size());
	}

	void alterarSelecao(int delta) {
		if (!podeAlterarSelecao()) {
			return;
		}
		int maximo = maximoSelecionavel();
		int novo = Math.max(0, Math.min(maximo, selecionados + delta));
		if (novo != selecionados) {
			selecionados = novo;
			selecaoAjustada = true;
			atualizarControles();
		}
	}

	private int maximoSelecionavel() {
		if (faltantes <= 0) {
			return 0;
		}
		if (custoPorTripulante <= 0) {
			return faltantes;
		}
		return Math.min(faltantes, ouro / custoPorTripulante);
	}

	private int dadosDeLideranca() {
		return totalDados > 0 ? totalDados : liderancaDados;
	}

	private boolean podeAlterarSelecao() {
		return testeRecebido && !resultadoAplicado && Boolean.FALSE.equals(sucesso)
				&& !confirmacaoEnviada && mensagemErro.isBlank();
	}

	private void atualizarControles() {
		painelRecrutamento.atualizar();
		if (!mensagemErro.isBlank()) {
			botaoConfirmar.setText("RECRUTAMENTO INDISPONÍVEL");
			botaoConfirmar.setEnabled(false);
		} else if (!testeRecebido) {
			botaoConfirmar.setText(iniciadoTeste ? "ROLANDO LIDERANÇA..." : "ROLAR TESTE DE LIDERANÇA");
			botaoConfirmar.setEnabled(!iniciadoTeste);
		} else if (resultadoAplicado) {
			botaoConfirmar.setText("CONFIRMAR RECRUTAMENTO (" + custoAplicado + " OURO)");
			botaoConfirmar.setEnabled(true);
		} else if (Boolean.TRUE.equals(sucesso)) {
			botaoConfirmar.setText(confirmacaoEnviada ? "APLICANDO RECRUTAMENTO..."
					: "CONFIRMAR RECRUTAMENTO (0 OURO)");
			botaoConfirmar.setEnabled(!confirmacaoEnviada);
		} else if (Boolean.FALSE.equals(sucesso)) {
			int custo = selecionados * custoPorTripulante;
			botaoConfirmar.setText(selecionados > 0
					? "CONFIRMAR RECRUTAMENTO (" + custo + " OURO)"
					: "ENCERRAR SEM CONTRATAR");
			botaoConfirmar.setEnabled(!confirmacaoEnviada);
		}
		revalidate();
		repaint();
	}

	String tituloTela() {
		return "TAVERNA DO PORTO - RECRUTAR TRIPULAÇÃO";
	}

	String subtituloTela() {
		String porto = portoNome == null || portoNome.isBlank() ? "?" : portoNome.toUpperCase(Locale.ROOT);
		return "PORTO: " + porto + " • AÇÃO DE PORTO";
	}

	int dadosLideranca() {
		return dadosDeLideranca();
	}

	String periciaTeste() {
		return periciaTeste;
	}

	List<DadoUi> dados() {
		return dados;
	}

	int sucessosDados() {
		return sucessosDados;
	}

	int totalDados() {
		return totalDados;
	}

	Boolean sucesso() {
		return sucesso;
	}

	String textoVeredito() {
		if (!mensagemErro.isBlank()) {
			return "ERRO";
		}
		if (!testeRecebido || sucesso == null) {
			return "AGUARDANDO";
		}
		return sucesso ? "SUCESSO" : "FALHA";
	}

	int tripulacaoAtual() {
		return tripulacaoAtual;
	}

	int capacidadeTripulacao() {
		return capacidadeTripulacao;
	}

	int faltantes() {
		return faltantes;
	}

	int selecionados() {
		return selecionados;
	}

	int custoSelecionado() {
		return Boolean.TRUE.equals(sucesso) && !resultadoAplicado ? 0
				: selecionados * custoPorTripulante;
	}

	int contratados() {
		return contratados;
	}

	int custoAplicado() {
		return custoAplicado;
	}

	boolean resultadoAplicado() {
		return resultadoAplicado;
	}

	String efeitoRelatado() {
		return efeitoRelatado;
	}

	boolean podeAlterarSelecaoParaTeste() {
		return podeAlterarSelecao();
	}

	JButton botaoConfirmarTela() {
		return botaoConfirmar;
	}

	JButton botaoFecharTela() {
		return botaoVoltar;
	}

	private static String rotuloPericia(String pericia) {
		return switch (pericia == null ? "" : pericia.trim().toUpperCase(Locale.ROOT)) {
			case "NAVEGACAO" -> "Navegação";
			case "RASTREAR" -> "Rastrear";
			case "LIDERANCA" -> "Liderança";
			case "INFLUENCIA" -> "Influência";
			default -> pericia == null ? "" : pericia;
		};
	}

	@Override
	protected void pintarCabecalho(Graphics2D g2, int largura) {
		EstiloComercioPorto.pintarPlacaTitulo(g2, largura / 2, 8,
				EstiloComercioPorto.textoQueCabe(g2, tituloTela(),
						EstiloComercioPorto.fonte(Font.BOLD, 21f), largura - 100), 21f);
		Font fonteSubtitulo = EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f);
		g2.setFont(fonteSubtitulo);
		g2.setColor(new Color(0xE8D6AC));
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, subtituloTela(), fonteSubtitulo, largura - 120),
				largura / 2, 68);
		g2.setColor(EstiloComercioPorto.cor(0x120A05, 150));
		g2.fillRect(0, 78, largura, ALTURA_CABECALHO - 82);
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.6f));
		g2.drawLine(0, 78, largura, 78);
		g2.drawLine(0, ALTURA_CABECALHO - 4, largura, ALTURA_CABECALHO - 4);

		Font fonteInfo = EstiloComercioPorto.fonteSans(Font.BOLD, 12f);
		int dados = dadosDeLideranca();
		String linha1 = "CAPITÃO " + textoCapitalizado(capitaoNome)
				+ "  •  LIDERANÇA: " + dados + (dados == 1 ? " DADO" : " DADOS")
				+ "  •  OURO A BORDO: " + EstiloComercioPorto.numero(ouro)
				+ "  •  EMBARCAÇÃO: " + textoCapitalizado(navioRotulo);
		g2.setFont(fonteInfo);
		g2.setColor(EstiloComercioPorto.CREME);
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, linha1, fonteInfo, largura - 80),
				largura / 2, 102);
		desenharLinhaTripulacao(g2, largura / 2, 128, largura - 80);
	}

	private static String textoCapitalizado(String valor) {
		return valor == null || valor.isBlank() ? "?" : valor.toUpperCase(Locale.ROOT);
	}

	private void desenharLinhaTripulacao(Graphics2D g2, int centroX, int linhaBase, int larguraMax) {
		String prefixo = "TRIPULAÇÃO ATUAL:  ";
		String sufixo = "  " + tripulacaoAtual + " / " + capacidadeTripulacao + "  ("
				+ faltantes + (faltantes == 1 ? " VAGA FALTANDO)" : " VAGAS FALTANDO)");
		Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 12f);
		g2.setFont(fonte);
		FontMetrics fm = g2.getFontMetrics();
		int totalCubos = Math.min(12, Math.max(capacidadeTripulacao, tripulacaoAtual));
		int ladoCubo = 13;
		int espacoCubo = 4;
		int larguraCubos = totalCubos <= 0 ? 0 : totalCubos * ladoCubo + (totalCubos - 1) * espacoCubo;
		int larguraTotal = fm.stringWidth(prefixo) + fm.stringWidth(sufixo)
				+ (totalCubos > 0 ? larguraCubos + 10 : 0);
		if (totalCubos <= 0 || larguraTotal > larguraMax) {
			g2.setColor(EstiloComercioPorto.CREME);
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, (prefixo + sufixo).trim(), fonte, larguraMax),
					centroX, linhaBase);
			return;
		}
		int x = centroX - larguraTotal / 2;
		int yTexto = linhaBase + fm.getAscent() - 3;
		int yCubo = linhaBase - 12;
		g2.setColor(EstiloComercioPorto.CREME);
		g2.drawString(prefixo, x, yTexto);
		x += fm.stringWidth(prefixo) + 5;
		for (int i = 0; i < totalCubos; i++) {
			boolean ocupado = i < tripulacaoAtual;
			RoundRectangle2D cubo = new RoundRectangle2D.Double(x, yCubo, ladoCubo, ladoCubo, 4, 4);
			g2.setColor(ocupado ? new Color(0xC79A52) : new Color(0x5B3F20));
			g2.fill(cubo);
			g2.setColor(ocupado ? new Color(0x3A2412) : new Color(0x8A6A34));
			g2.setStroke(new BasicStroke(1.1f));
			g2.draw(cubo);
			if (ocupado) {
				g2.setColor(new Color(0xF4E6C4));
				g2.fillRect(x + 3, yCubo + 5, ladoCubo - 6, 3);
			}
			x += ladoCubo + espacoCubo;
		}
		x += 5;
		g2.setColor(EstiloComercioPorto.CREME);
		g2.setFont(fonte);
		g2.drawString(sufixo, x, yTexto);
	}

	private static void pintarPlacaSecao(Graphics2D g2, int centroX, int y, String texto, int largura) {
		int larguraPlaca = Math.min(largura, Math.max(160, texto.length() * 9 + 60));
		RoundRectangle2D placa = new RoundRectangle2D.Double(centroX - larguraPlaca / 2.0, y, larguraPlaca, 32,
				12, 12);
		g2.setColor(new Color(0, 0, 0, 100));
		g2.fill(new RoundRectangle2D.Double(centroX - larguraPlaca / 2.0 + 2, y + 3, larguraPlaca, 32, 12, 12));
		g2.setPaint(new GradientPaint(0, y, new Color(0x4B301B), 0, y + 32, new Color(0x24150C)));
		g2.fill(placa);
		g2.setColor(EstiloComercioPorto.OURO);
		g2.setStroke(new BasicStroke(1.8f));
		g2.draw(placa);
		Font fonte = EstiloComercioPorto.fonte(Font.BOLD, 14f);
		g2.setFont(fonte);
		g2.setColor(EstiloComercioPorto.CREME);
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, texto, fonte, larguraPlaca - 20), centroX, y + 21);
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
				EstiloComercioPorto.pintarCartaoPergaminho(g2, w, h);
				pintarPlacaSecao(g2, w / 2, 8, "PASSO 1: TESTE DE LIDERANÇA", Math.min(w - 44, 420));
				int margem = 24;
				int larguraTexto = Math.max(140, w - margem * 2);
				int yDado = 50;
				int alturaDado = Math.max(24, Math.min(56, h / 5));

				if (!mensagemErro.isBlank()) {
					Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 12f);
					g2.setFont(fonte);
					g2.setColor(new Color(0x9B2C1F));
					EstiloComercioPorto.textoCentralizado(g2,
							EstiloComercioPorto.textoQueCabe(g2, "Sem resultado de dados para exibir.",
									fonte, larguraTexto), w / 2, yDado + alturaDado / 2);
					return;
				}
				if (!testeRecebido) {
					drawEstadoPendente(g2, w, yDado, larguraTexto);
					drawNotaFalha(g2, w, h, larguraTexto);
					return;
				}
				if (dados.isEmpty()) {
					Font fonte = EstiloComercioPorto.fonteSans(Font.PLAIN, 12.5f);
					g2.setFont(fonte);
					g2.setColor(new Color(0x5A3A1A));
					EstiloComercioPorto.textoCentralizado(g2,
							EstiloComercioPorto.textoQueCabe(g2,
									"Nenhum teste era exigido neste porto (efeito local).",
									fonte, larguraTexto), w / 2, yDado + alturaDado / 2);
					return;
				}
				int n = dados.size();
				int espaco = n > 5 ? 5 : 10;
				int disponivel = Math.max(40, w - margem * 2 - 36 - (n - 1) * espaco);
				int lado = Math.max(24, Math.min(alturaDado, disponivel / n));
				int larguraTotal = n * lado + (n - 1) * espaco;
				int x = (w - larguraTotal) / 2;
				for (DadoUi dado : dados) {
					desenharDado(g2, x, yDado, lado, dado);
					x += lado + espaco;
				}
				boolean aprovado = Boolean.TRUE.equals(sucesso);
				int yVeredito = Math.min(yDado + lado + 40, Math.max(yDado + 24, h - 62));
				String plural = sucessosDados == 1 ? "SUCESSO" : "SUCESSOS";
				Font fonteVeredito = EstiloComercioPorto.fonte(Font.BOLD, 14f);
				g2.setFont(fonteVeredito);
				g2.setColor(aprovado ? new Color(0x2E7D4F) : new Color(0x9B2C1F));
				String veredito = aprovado
						? "TESTE BEM-SUCEDIDO! (" + sucessosDados + " " + plural + ")"
						: "TESTE FALHOU";
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, veredito, fonteVeredito, larguraTexto),
						w / 2, yVeredito);
				Font fonteResultado = EstiloComercioPorto.fonteSans(Font.BOLD, 12f);
				g2.setFont(fonteResultado);
				g2.setColor(aprovado ? new Color(0x2E6B4A) : new Color(0x9B2C1F));
				String resultado = aprovado
						? "Aprovado — Recrutamento Gratuito"
						: "Falhou — Custo: " + custoPorTripulante + " em Ouro por tripulante";
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, resultado, fonteResultado, larguraTexto),
						w / 2, yVeredito + 21);
				Font fonteContagem = EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f);
				g2.setFont(fonteContagem);
				g2.setColor(EstiloComercioPorto.TINTA);
				String contagem = sucessosDados + " " + plural.toLowerCase(Locale.ROOT) + " de "
						+ totalDados + " dados rolados.";
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, contagem, fonteContagem, larguraTexto),
						w / 2, yVeredito + 40);
				drawNotaFalha(g2, w, h, larguraTexto);
			} finally {
				g2.dispose();
			}
		}

		private void drawEstadoPendente(Graphics2D g2, int w, int yDado, int larguraTexto) {
			Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 14f);
			g2.setFont(fonteTitulo);
			g2.setColor(new Color(0x5A3A1A));
			String titulo = iniciadoTeste ? "ROLANDO OS DADOS..."
					: "Clique em ROLAR TESTE DE LIDERANÇA";
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, titulo, fonteTitulo, larguraTexto),
					w / 2, yDado + 18);
			Font fonteDetalhe = EstiloComercioPorto.fonteSans(Font.PLAIN, 12f);
			g2.setFont(fonteDetalhe);
			g2.setColor(EstiloComercioPorto.TINTA);
			int dados = dadosDeLideranca();
			String detalhe = "Liderança do capitão: " + dados + (dados == 1 ? " dado" : " dados")
					+ " — cada sucesso automaticamente aprova o recrutamento.";
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, detalhe, fonteDetalhe, larguraTexto),
					w / 2, yDado + 40);
		}

		private void drawNotaFalha(Graphics2D g2, int w, int h, int larguraTexto) {
			Font fonte = EstiloComercioPorto.fonteSans(Font.PLAIN, 11f);
			g2.setFont(fonte);
			g2.setColor(EstiloComercioPorto.TINTA);
			List<String> notas = quebrarTexto(g2,
					"Se o teste falhar, a Tripulação poderá ser recrutada por " + custoPorTripulante
							+ " em Ouro cada.",
					larguraTexto);
			int y = h - 14 - Math.max(0, notas.size() - 1) * 15;
			for (String linha : notas) {
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, linha, fonte, larguraTexto), w / 2, y);
				y += 15;
			}
		}
	}

	private final class PainelRecrutamento extends JPanel {

		private static final long serialVersionUID = 1L;
		private final EstiloComercioPorto.BotaoPorto botaoMenos = new EstiloComercioPorto.BotaoPorto("−",
				false, true);
		private final EstiloComercioPorto.BotaoPorto botaoMais = new EstiloComercioPorto.BotaoPorto("+",
				false, true);
		private final JLabel valorLabel = new JLabel("0", SwingConstants.CENTER);

		PainelRecrutamento() {
			setOpaque(false);
			setLayout(null);
			botaoMenos.setName("diminuirTripulantes");
			botaoMais.setName("aumentarTripulantes");
			valorLabel.setName("tripulantesSelecionados");
			valorLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 16f));
			valorLabel.setForeground(EstiloComercioPorto.TINTA);
			botaoMenos.addActionListener(evento -> alterarSelecao(-1));
			botaoMais.addActionListener(evento -> alterarSelecao(1));
			add(botaoMenos);
			add(valorLabel);
			add(botaoMais);
		}

		void atualizar() {
			valorLabel.setText(String.valueOf(selecionados));
			boolean pode = podeAlterarSelecao();
			int maximo = maximoSelecionavel();
			botaoMenos.setEnabled(pode && selecionados > 0);
			botaoMais.setEnabled(pode && selecionados < maximo);
			revalidate();
			repaint();
		}

		@Override
		public void doLayout() {
			int stepperY = 68;
			int botaoLargura = 30;
			int botaoAltura = 30;
			int esquerda = 36;
			botaoMenos.setBounds(esquerda, stepperY, botaoLargura, botaoAltura);
			valorLabel.setBounds(esquerda + botaoLargura + 2, stepperY, 48, botaoAltura);
			botaoMais.setBounds(valorLabel.getX() + valorLabel.getWidth() + 2, stepperY, botaoLargura,
					botaoAltura);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				EstiloComercioPorto.pintarCartaoPergaminho(g2, w, h);
				pintarPlacaSecao(g2, w / 2, 8, "PASSO 2: COMPLETAR TRIPULAÇÃO", Math.min(w - 44, 440));

				int xEsq = 36;
				Font fonteSecao = EstiloComercioPorto.fonteSans(Font.BOLD, 12f);
				g2.setFont(fonteSecao);
				g2.setColor(EstiloComercioPorto.TINTA);
				g2.drawString("CONTRATAR MARINHEIROS", xEsq, 60);

				RoundRectangle2D caixaValor = new RoundRectangle2D.Double(valorLabel.getX() - 2,
						valorLabel.getY() - 2, valorLabel.getWidth() + 4, valorLabel.getHeight() + 4,
						8, 8);
				g2.setColor(new Color(0xF7EBD0));
				g2.fill(caixaValor);
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.4f));
				g2.draw(caixaValor);

				int maximo = Math.max(maximoSelecionavel(), selecionados);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
				g2.setColor(EstiloComercioPorto.TINTA);
				g2.drawString("Máximo: " + maximo
						+ (maximo == 1 ? " vaga disponível" : " vagas disponíveis"),
						xEsq, valorLabel.getY() + valorLabel.getHeight() + 17);

				int xDivisor = Math.max(w / 2 - 40, 420);
				int xDir = xDivisor + 24;
				int larguraDir = Math.max(120, w - xDir - 28);
				g2.setColor(EstiloComercioPorto.cor(0x8A6A34, 110));
				g2.setStroke(new BasicStroke(1.2f));
				g2.drawLine(xDivisor, 52, xDivisor, h - 50);

				int custoExibido;
				String custoDetalhe;
				if (!testeRecebido) {
					custoExibido = 0;
					custoDetalhe = "Se falhar no teste: " + custoPorTripulante + " Ouro por tripulante";
				} else if (resultadoAplicado) {
					custoExibido = custoAplicado;
					custoDetalhe = Boolean.TRUE.equals(sucesso)
							? "(Teste de Liderança aprovado — recrutamento gratuito)"
							: "(" + custoPorTripulante + " Ouro por tripulante)";
				} else if (Boolean.TRUE.equals(sucesso)) {
					custoExibido = 0;
					custoDetalhe = "(Teste de Liderança aprovado — recrutamento gratuito)";
				} else {
					custoExibido = selecionados * custoPorTripulante;
					custoDetalhe = "(Teste de Liderança falhou: " + custoPorTripulante
							+ " Ouro por tripulante)";
				}
				Font fonteCusto = EstiloComercioPorto.fonte(Font.BOLD, 13f);
				g2.setFont(fonteCusto);
				g2.setColor(new Color(0x3A2412));
				String custoTexto = "CUSTO DO RECRUTAMENTO: " + custoExibido + " OURO";
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, custoTexto, fonteCusto, larguraDir),
						xDir, 64);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
				g2.setColor(EstiloComercioPorto.TINTA);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, custoDetalhe, g2.getFont(), larguraDir),
						xDir, 82);

				int finalTripulacao = Math.min(capacidadeTripulacao,
						tripulacaoAtual + (resultadoAplicado ? 0 : selecionados));
				String rotuloFinal = "TRIPULAÇÃO FINAL:";
				Font fonteFinal = EstiloComercioPorto.fonteSans(Font.BOLD, 12f);
				g2.setFont(fonteFinal);
				g2.setColor(EstiloComercioPorto.TINTA);
				int yFinal = 110;
				g2.drawString(rotuloFinal, xDir, yFinal);
				int xCubos = xDir + g2.getFontMetrics().stringWidth(rotuloFinal) + 10;
				int cubosMax = Math.min(12, Math.max(capacidadeTripulacao, finalTripulacao));
				int ladoCubo = 14;
				int espacoCubo = 4;
				int larguraCubos = cubosMax <= 0 ? 0
						: cubosMax * ladoCubo + (cubosMax - 1) * espacoCubo;
				for (int i = 0; i < cubosMax; i++) {
					boolean ocupado = i < finalTripulacao;
					RoundRectangle2D cubo = new RoundRectangle2D.Double(xCubos + i * (ladoCubo + espacoCubo),
							yFinal - 12, ladoCubo, ladoCubo, 4, 4);
					g2.setColor(ocupado ? new Color(0xC79A52) : new Color(0xD9C7A0));
					g2.fill(cubo);
					g2.setColor(ocupado ? new Color(0x3A2412) : new Color(0x9C8558));
					g2.setStroke(new BasicStroke(1.1f));
					g2.draw(cubo);
				}
				int xFinalTexto = xCubos + larguraCubos + 10;
				boolean completa = capacidadeTripulacao > 0 && finalTripulacao >= capacidadeTripulacao;
				int restantes = Math.max(0, capacidadeTripulacao - finalTripulacao);
				String finalTexto = finalTripulacao + " / " + capacidadeTripulacao
						+ (completa ? " (Completa)"
								: " (" + restantes + (restantes == 1 ? " vaga faltando)" : " vagas faltando)"));
				Font fonteFinalValor = EstiloComercioPorto.fonte(Font.BOLD, 12.5f);
				g2.setFont(fonteFinalValor);
				g2.setColor(new Color(0x3A2412));
				int sobra = Math.max(40, w - xFinalTexto - 20);
				g2.drawString(EstiloComercioPorto.textoQueCabe(g2, finalTexto, fonteFinalValor, sobra),
						xFinalTexto, yFinal);

				Font fonteNota = EstiloComercioPorto.fonteSans(Font.PLAIN, 11f);
				g2.setFont(fonteNota);
				g2.setColor(new Color(0x5A3A1A));
				int vagasNota = Boolean.TRUE.equals(sucesso) && resultadoAplicado
						? Math.max(faltantes, contratados) : faltantes;
				String nota1 = Boolean.TRUE.equals(sucesso)
						? "Se o teste tivesse falhado: " + custoPorTripulante + " Ouro por tripulante (Total: "
								+ (vagasNota * custoPorTripulante) + " Ouro)."
						: "Custo em caso de falha: " + custoPorTripulante + " Ouro por tripulante (Total: "
								+ (vagasNota * custoPorTripulante) + " Ouro).";
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, nota1, fonteNota, w - 48), w / 2, h - 32);
				String nota2 = "A Tripulação nunca poderá ultrapassar o valor máximo de "
						+ capacidadeTripulacao + " da embarcação.";
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, nota2, fonteNota, w - 48), w / 2, h - 14);
			} finally {
				g2.dispose();
			}
		}
	}

	private static void desenharDado(Graphics2D g2, int x, int y, int lado, DadoUi dado) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			boolean ok = dado.sucesso();
			if (ok) {
				g.setColor(EstiloComercioPorto.cor(0x5FE39A, 90));
				g.fill(new RoundRectangle2D.Double(x - 5, y - 5, lado + 10, lado + 10, 16, 16));
			}
			RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, lado, lado, lado * 0.18, lado * 0.18);
			g.setPaint(new GradientPaint(x, y, ok ? new Color(0xEAFFEF) : new Color(0xF6ECD2), x + lado,
					y + lado, ok ? new Color(0xB9E8C8) : new Color(0xD8C49A)));
			g.fill(forma);
			g.setColor(ok ? new Color(0x2E7D4F) : new Color(0x8A6A34));
			g.setStroke(new BasicStroke(2f));
			g.draw(forma);
			if (ok) {
				desenharCaveira(g, x + lado / 2.0, y + lado / 2.0, lado * 0.29);
			} else {
				desenharPips(g, x, y, lado, dado.pips());
			}
			g.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
			FontMetrics fm = g.getFontMetrics();
			String rotulo = dado.rotulo();
			g.setColor(ok ? new Color(0x8FE3C0) : new Color(0xE0B45C));
			g.drawString(rotulo, x + (lado - fm.stringWidth(rotulo)) / 2, y + lado + 17);
		} finally {
			g.dispose();
		}
	}

	private static void desenharPips(Graphics2D g, int x, int y, int lado, int pips) {
		double cx = x + lado / 2.0;
		double cy = y + lado / 2.0;
		double r = Math.max(2.2, lado * 0.075);
		double d = lado * 0.24;
		double[][] pontos = switch (pips) {
			case 1 -> new double[][] { { cx, cy } };
			case 2 -> new double[][] { { cx - d, cy - d }, { cx + d, cy + d } };
			case 3 -> new double[][] { { cx - d, cy - d }, { cx, cy }, { cx + d, cy + d } };
			default -> new double[][] { { cx - d, cy - d }, { cx + d, cy - d },
					{ cx - d, cy + d }, { cx + d, cy + d } };
		};
		g.setColor(new Color(0x3A2412));
		for (double[] ponto : pontos) {
			g.fill(new Ellipse2D.Double(ponto[0] - r, ponto[1] - r, r * 2, r * 2));
		}
	}

	private static void desenharCaveira(Graphics2D g, double cx, double cy, double r) {
		g.setColor(new Color(0x2A1808));
		g.fill(new Ellipse2D.Double(cx - r, cy - r * 1.05, r * 2, r * 1.8));
		g.fill(new RoundRectangle2D.Double(cx - r * 0.58, cy + r * 0.35, r * 1.16, r * 0.8,
				r * 0.3, r * 0.3));
		g.setColor(new Color(0xEAFFEF));
		g.fill(new Ellipse2D.Double(cx - r * 0.58, cy - r * 0.35, r * 0.42, r * 0.52));
		g.fill(new Ellipse2D.Double(cx + r * 0.16, cy - r * 0.35, r * 0.42, r * 0.52));
		Path2D nariz = new Path2D.Double();
		nariz.moveTo(cx, cy + r * 0.02);
		nariz.lineTo(cx - r * 0.14, cy + r * 0.28);
		nariz.lineTo(cx + r * 0.14, cy + r * 0.28);
		nariz.closePath();
		g.fill(nariz);
		g.setColor(new Color(0x2A1808));
		g.setStroke(new BasicStroke(1.2f));
		for (int i = -1; i <= 1; i++) {
			double tx = cx + i * r * 0.28;
			g.drawLine((int) Math.round(tx), (int) Math.round(cy + r * 0.55),
					(int) Math.round(tx), (int) Math.round(cy + r * 1.05));
		}
	}

	private static List<String> quebrarTexto(Graphics2D g2, String texto, int larguraMax) {
		List<String> linhas = new ArrayList<>();
		String valor = texto == null ? "" : texto.replace('\n', ' ').trim();
		if (valor.isEmpty()) {
			return linhas;
		}
		FontMetrics fm = g2.getFontMetrics();
		for (String palavra : valor.split("\\s+")) {
			if (linhas.isEmpty()) {
				linhas.add(palavra);
				continue;
			}
			String ultima = linhas.get(linhas.size() - 1);
			if (fm.stringWidth(ultima + " " + palavra) <= larguraMax) {
				linhas.set(linhas.size() - 1, ultima + " " + palavra);
			} else {
				linhas.add(palavra);
			}
		}
		return linhas;
	}
}
