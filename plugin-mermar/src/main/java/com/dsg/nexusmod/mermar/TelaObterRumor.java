package com.dsg.nexusmod.mermar;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Composite;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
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

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.DetalhesCarta;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.evento.EventoJogo;

/**
 * Tela dedicada da atividade "Obter um rumor" na taverna do porto. Ao abrir,
 * executa o teste de Influência no servidor e mostra os dados. Em sucesso, o
 * novo rumor é exibido; quando o jogador já tem o limite de rumores, a tela
 * mostra o rumor atual e o novo lado a lado para escolher qual manter.
 */
final class TelaObterRumor extends TelaComercioPorto {

	private static final long serialVersionUID = 1L;

	private final EstiloComercioPorto.BotaoPorto botaoManter = new EstiloComercioPorto.BotaoPorto(
			"MANTER RUMOR ATUAL", true);
	private final EstiloComercioPorto.BotaoPorto botaoTrocar = new EstiloComercioPorto.BotaoPorto(
			"TROCAR PELO NOVO RUMOR", true);
	private final PainelAtividade painelAtividade = new PainelAtividade();
	private final PainelCartas painelCartas = new PainelCartas();
	private final JLabel feedbackExtra = new JLabel("", SwingConstants.CENTER);

	private String periciaTeste = "Influência";
	private List<TelaRelatorioMissao.DadoUi> dados = List.of();
	private int sucessosDados;
	private int totalDados;
	private Boolean sucesso;
	private boolean testeRecebido;
	private int custoPago;
	private String efeitoRumor = "";
	private boolean rumorEspecial;
	private boolean resultadoProcessado;
	private boolean iniciadoObter;
	private ObjetoApresentacao rumorAtual = ObjetoApresentacao.empty();
	private ObjetoApresentacao novoRumor = ObjetoApresentacao.empty();
	private boolean aguardandoEscolha;
	private boolean aguardandoHabilidade;
	private boolean decisaoMultipla;
	private boolean escolhaEnviada;
	private boolean decisaoResolvida;
	private boolean escolhaMantemAtual;
	private String decisaoId = "";
	private List<String> decisaoOpcoes = List.of();
	private String mensagemErro = "";

	TelaObterRumor(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoVoltar) {
		super(catalogo, enviador, fonte, aoVoltar, "CONFIRMAR DECISÃO & VOLTAR AO MAPA");
		botaoConfirmar.setName("confirmarObterRumor");
		botaoConfirmar.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
		botaoConfirmar.setToolTipText("Fecha a atividade e retorna ao mapa");
		botaoVoltar.setName("fecharObterRumor");
		botaoVoltar.setText("FECHAR / RETORNAR AO MAPA");
		botaoManter.setName("manterRumorAtual");
		botaoTrocar.setName("trocarPeloNovoRumor");
		botaoManter.addActionListener(evento -> escolherRumorAtual());
		botaoTrocar.addActionListener(evento -> escolherNovoRumor());
		feedbackExtra.setForeground(EstiloComercioPorto.TINTA_SUAVE);
		feedbackExtra.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));

		painelAtividade.setLayout(new BorderLayout());
		painelAtividade.setOpaque(false);
		painelAtividade.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
		painelAtividade.add(new PainelCabecalho(), BorderLayout.NORTH);
		painelAtividade.add(painelCartas, BorderLayout.CENTER);
		definirCentro(painelAtividade);

		JPanel rodape = new JPanel(new BorderLayout(0, 4));
		rodape.setOpaque(false);
		rodape.add(feedbackExtra, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6));
		botoes.setOpaque(false);
		botoes.add(botaoConfirmar);
		rodape.add(botoes, BorderLayout.CENTER);
		definirRodape(rodape);

		getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
				"mermar-fechar-obter-rumor");
		getActionMap().put("mermar-fechar-obter-rumor", new AbstractAction() {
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
	protected void aoIniciar() {
		if (enviador == null) {
			mostrarErro("Sem conexão ativa para enviar comandos.");
			return;
		}
		if (atividadeUsada(AcaoPorto.ATIVIDADE_RUMOR)) {
			mostrarErro("A atividade de obter rumor já foi realizada nesta ação de porto.");
			return;
		}
		iniciarObterRumor();
	}

	private void iniciarObterRumor() {
		if (iniciadoObter) {
			return;
		}
		iniciadoObter = true;
		enviar(new EventoJogo.Rumor("OBTER"), "Obter rumor (teste de Influência)");
	}

	@Override
	protected void aoAtualizar() {
		ObjetoApresentacao atual = recursos.getObject("rumor").orElse(ObjetoApresentacao.empty());
		if (!atual.isEmpty()) {
			rumorAtual = atual;
		}
		lerDecisaoPendente();
		atualizarLegenda();
		atualizarControles();
	}

	private void lerDecisaoPendente() {
		ObjetoApresentacao decisao = payload.getObject("decisaoPendente")
				.orElseGet(() -> privada.getObject("decisaoPendente").orElse(null));
		if (decisao == null) {
			return;
		}
		String id = decisao.getString("id").orElse("");
		if (id.isBlank() || !id.startsWith("RUMOR_ESCOLHA_")) {
			return;
		}
		decisaoId = id;
		List<String> opcoes = new ArrayList<>();
		for (ValorApresentacao valor : decisao.getArray("opcoes").orElse(ListaApresentacao.empty()).values()) {
			if (valor != null) {
				String texto = String.valueOf(valor.toJavaObject());
				if (!texto.isBlank()) {
					opcoes.add(texto);
				}
			}
		}
		decisaoOpcoes = List.copyOf(opcoes);
		if (!decisaoResolvida && !escolhaEnviada && !novoRumor.isEmpty()) {
			aguardandoEscolha = true;
			decisaoMultipla = decisaoOpcoes.size() > 2;
		}
	}

	@Override
	protected boolean aoResultadoAplicado(ObjetoApresentacao resultado) {
		if (Partida.ACAO_RESOLVER_DECISAO
				.equalsIgnoreCase(resultado.getString("acao").orElse(""))) {
			processarDecisao(resultado);
		} else if (AcaoPorto.ATIVIDADE_RUMOR
				.equalsIgnoreCase(resultado.getString("atividade").orElse(""))
				&& "OBTER".equalsIgnoreCase(resultado.getString("operacao").orElse(""))) {
			processarObter(resultado);
		}
		return false;
	}

	private void processarObter(ObjetoApresentacao resultado) {
		if (resultadoProcessado) {
			return;
		}
		resultadoProcessado = true;
		mensagemErro = "";
		sucesso = resultado.getBoolean("sucesso").orElse(false);
		custoPago = inteiro(resultado, "custo", custoPago);
		ouro = inteiro(resultado, "ouro", ouro);
		efeitoRumor = resultado.getString("efeitoRumor").orElse("");
		rumorEspecial = resultado.getBoolean("rumorEspecial").orElse(false);
		lerTeste(resultado.getObject("teste").orElse(null));
		ObjetoApresentacao rumor = resultado.getObject("rumor").orElse(null);
		if (rumor != null && !rumor.isEmpty()) {
			novoRumor = rumor;
		}
		ObjetoApresentacao rumorNovo = resultado.getObject("rumorNovo").orElse(null);
		if (rumorNovo != null && !rumorNovo.isEmpty()) {
			novoRumor = rumorNovo;
		}
		if (resultado.getBoolean("escolhaPendente").orElse(false)) {
			if (!novoRumor.isEmpty()) {
				aguardandoEscolha = true;
				decisaoMultipla = decisaoOpcoes.size() > 2;
			} else {
				aguardandoHabilidade = true;
				sucesso = null;
			}
		}
		atualizarLegenda();
		atualizarControles();
		if (aguardandoEscolha) {
			notificador.resultadoTeste("Teste de Influência: sucesso — limite de rumores atingido.", true);
		} else if (Boolean.TRUE.equals(sucesso)) {
			notificador.resultadoTeste(feedbackExtra.getText(), true);
		} else if (Boolean.FALSE.equals(sucesso)) {
			notificador.resultadoTeste(feedbackExtra.getText(), false);
		}
	}

	private void processarDecisao(ObjetoApresentacao resultado) {
		if (!escolhaEnviada) {
			return;
		}
		decisaoResolvida = true;
		aguardandoEscolha = false;
		aguardandoHabilidade = false;
		escolhaEnviada = false;
		mensagemErro = "";
		String opcao = resultado.getString("opcao").orElse("");
		String novoId = novoRumor.getString("id").orElse("");
		escolhaMantemAtual = novoId.isBlank() || !novoId.equals(opcao);
		atualizarLegenda();
		atualizarControles();
	}

	private void lerTeste(ObjetoApresentacao teste) {
		testeRecebido = true;
		if (teste == null) {
			dados = List.of();
			sucessosDados = 0;
			totalDados = 0;
			return;
		}
		periciaTeste = TelaRelatorioMissao.rotuloPericia(
				teste.getString("pericia").orElse("INFLUENCIA"));
		List<TelaRelatorioMissao.DadoUi> lidos = new ArrayList<>();
		for (ValorApresentacao valor : teste.getArray("dados").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao dado) {
				lidos.add(new TelaRelatorioMissao.DadoUi(dado.getString("face").orElse(""),
						dado.getBoolean("sucesso").orElse(false),
						dado.getNumber("valorNumerico").map(BigDecimal::intValue).orElse(0)));
			}
		}
		dados = List.copyOf(lidos);
		sucessosDados = inteiro(teste, "sucessos", 0);
		totalDados = inteiro(teste, "quantidadeDados", dados.size());
	}

	private void atualizarLegenda() {
		if (!mensagemErro.isBlank()) {
			feedbackExtra.setText(" ");
			return;
		}
		if (!testeRecebido) {
			feedbackExtra.setText("Rolando o teste de Influência...");
		} else if (aguardandoHabilidade) {
			feedbackExtra.setText(
					"Escolha de habilidade pendente — retorne ao mapa para resolvê-la no painel de decisão.");
		} else if (aguardandoEscolha && !decisaoResolvida) {
			feedbackExtra.setText(decisaoMultipla
					? "Limite de rumores atingido — escolha no painel de decisão ao voltar ao mapa."
					: "Você só pode ter 1 rumor por vez. Decida qual deles manter.");
		} else if (decisaoResolvida) {
			feedbackExtra.setText(escolhaMantemAtual ? "Você manteve o rumor atual."
					: "Você trocou pelo novo rumor.");
		} else if (Boolean.TRUE.equals(sucesso) && rumorEspecial) {
			feedbackExtra.setText("Rumor especial obtido (não conta no limite de rumores).");
		} else if (Boolean.TRUE.equals(sucesso)) {
			feedbackExtra.setText("Sucesso! O rumor foi adicionado ao seu Tabuleiro do Jogador.");
		} else {
			feedbackExtra.setText(
					"Falha no teste de Influência. Nenhum rumor foi obtido.");
		}
	}

	private boolean modoDoisCartoes() {
		return !novoRumor.isEmpty() && !rumorAtual.isEmpty()
				&& (aguardandoEscolha || (decisaoResolvida && !decisaoMultipla));
	}

	private boolean modoCardUnico() {
		return !novoRumor.isEmpty() && !modoDoisCartoes();
	}

	private boolean podeDecidir() {
		return aguardandoEscolha && !decisaoResolvida && !decisaoMultipla && !escolhaEnviada
				&& !decisaoId.isBlank() && mensagemErro.isBlank();
	}

	private void atualizarControles() {
		boolean decidir = podeDecidir();
		botaoManter.setVisible(decidir);
		botaoTrocar.setVisible(decidir);
		botaoManter.setEnabled(decidir);
		botaoTrocar.setEnabled(decidir);
		if (!mensagemErro.isBlank()) {
			botaoConfirmar.setText("CONFIRMAR & VOLTAR AO MAPA");
			botaoConfirmar.setEnabled(true);
		} else if (!resultadoProcessado) {
			botaoConfirmar.setText("ROLANDO INFLUÊNCIA...");
			botaoConfirmar.setEnabled(false);
		} else if (aguardandoEscolha && !decisaoResolvida && !decisaoMultipla) {
			botaoConfirmar.setText("ESCOLHA UM RUMOR PARA CONTINUAR");
			botaoConfirmar.setEnabled(false);
		} else {
			botaoConfirmar.setText("CONFIRMAR & VOLTAR AO MAPA");
			botaoConfirmar.setEnabled(true);
		}
		painelCartas.revalidate();
		painelCartas.repaint();
		revalidate();
		repaint();
	}

	@Override
	protected void confirmar() {
		if (operacaoConfirmada || !botaoConfirmar.isEnabled()) {
			return;
		}
		operacaoConfirmada = true;
		concluirEVoltar();
	}

	@Override
	protected void cancelar() {
		concluirEVoltar();
	}

	private void escolherRumorAtual() {
		String id = rumorAtual.getString("id").orElse("");
		if (id.isBlank() && !decisaoOpcoes.isEmpty()) {
			id = decisaoOpcoes.get(0);
		}
		enviarDecisao(id);
	}

	private void escolherNovoRumor() {
		enviarDecisao(novoRumor.getString("id").orElse(""));
	}

	private void enviarDecisao(String opcao) {
		if (escolhaEnviada || decisaoId.isBlank() || opcao == null || opcao.isBlank()) {
			return;
		}
		escolhaEnviada = true;
		atualizarControles();
		enviar(new EventoJogo.ResolverDecisao(decisaoId, opcao), "Escolher rumor");
	}

	@Override
	protected void aoErroRecebido(String codigo, String mensagem) {
		escolhaEnviada = false;
	}

	@Override
	protected void aoFalhaEnvio(String mensagem) {
		escolhaEnviada = false;
	}

	@Override
	protected void mostrarErro(String texto) {
		mensagemErro = texto == null ? "" : texto;
		super.mostrarErro(texto);
		atualizarLegenda();
		atualizarControles();
	}

	@Override
	protected String textoLegenda() {
		return "Obter rumor na taverna — teste de Influência e decisão do rumor";
	}

	@Override
	String statusRodape() {
		return "Obter rumor na taverna — confirme para voltar ao mapa.";
	}

	String tituloTela() {
		String porto = portoNome == null || portoNome.isBlank() ? "?"
				: portoNome.toUpperCase(Locale.ROOT);
		return "TAVERNA DE " + porto + " - OBTER UM RUMOR";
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

	Boolean sucesso() {
		return sucesso;
	}

	int custoPago() {
		return custoPago;
	}

	String textoVeredito() {
		if (!mensagemErro.isBlank()) {
			return "ERRO";
		}
		if (!resultadoProcessado || sucesso == null) {
			return "AGUARDANDO";
		}
		return sucesso ? "SUCESSO" : "FALHA";
	}

	String textoLegendaRodape() {
		return feedbackExtra.getText();
	}

	String nomeRumorAtual() {
		return nomeRumor(rumorAtual);
	}

	String nomeNovoRumor() {
		return nomeRumor(novoRumor);
	}

	boolean modoDecisao() {
		return modoDoisCartoes();
	}

	boolean decisaoResolvida() {
		return decisaoResolvida;
	}

	boolean escolhaMantemAtual() {
		return escolhaMantemAtual;
	}

	boolean rumorEspecial() {
		return rumorEspecial;
	}

	JButton botaoConfirmarTela() {
		return botaoConfirmar;
	}

	JButton botaoManter() {
		return botaoManter;
	}

	JButton botaoTrocar() {
		return botaoTrocar;
	}

	private String nomeRumor(ObjetoApresentacao rumor) {
		if (rumor == null || rumor.isEmpty()) {
			return "";
		}
		String nome = rumor.getString("nome").orElse("");
		if (nome.isBlank()) {
			Carta carta = localizarCartaRumor(rumor.getString("id").orElse(""));
			nome = carta == null ? "" : carta.detalhes().nome();
		}
		return nome.isBlank() ? rumor.getString("id").orElse("") : nome;
	}

	private Carta localizarCartaRumor(String id) {
		if (catalogo == null || id == null || id.isBlank()) {
			return null;
		}
		for (Carta carta : catalogo.cartas(TipoCarta.RUMOR)) {
			if (carta.id().equals(id)) {
				return carta;
			}
		}
		return null;
	}

	private String rotuloPorto(String id) {
		if (catalogo != null && catalogo.mapa() != null && id != null && !id.isBlank()) {
			ZonaMapa zona = catalogo.mapa().portosPorId().get(id);
			if (zona != null) {
				String nome = zona.porto().isBlank() ? zona.nome() : zona.porto();
				return nome.replaceAll("\\s+", " ").trim();
			}
		}
		return id == null ? "" : id;
	}

	private String rotuloZona(String id) {
		if (catalogo != null && catalogo.mapa() != null && id != null && !id.isBlank()) {
			ZonaMapa zona = catalogo.mapa().porId().get(id);
			if (zona != null) {
				return zona.nome().replaceAll("\\s+", " ").trim();
			}
		}
		return id == null ? "" : id;
	}

	private String requisitoRumor(ObjetoApresentacao rumor) {
		if (rumor == null || rumor.isEmpty()) {
			return "";
		}
		String acao = rumor.getString("acao").orElse("").trim().toUpperCase(Locale.ROOT);
		String local = rumor.getString("local").orElse("");
		String pericia = TelaRelatorioMissao.rotuloPericia(rumor.getString("pericia").orElse(""));
		if ("RASTREAR".equals(acao)) {
			return "Rastrear na Zona de " + rotuloZona(local);
		}
		String porto = rotuloPorto(local);
		return pericia.isBlank() ? "Aportar em " + porto
				: "Aportar em " + porto + " & Testar " + pericia;
	}

	private String ganhoRumor(ObjetoApresentacao rumor) {
		if (rumor == null || rumor.isEmpty()) {
			return "";
		}
		List<String> partes = new ArrayList<>();
		int ouroRumor = rumor.getNumber("recompensaOuro").map(BigDecimal::intValue).orElse(0);
		if (ouroRumor > 0) {
			partes.add("+" + ouroRumor + (ouroRumor == 1 ? " Ouro" : " Ouros"));
		}
		Carta carta = localizarCartaRumor(rumor.getString("id").orElse(""));
		DetalhesCarta detalhes = carta == null ? null : carta.detalhes();
		int cargas = inteiroMeta(detalhes, "recompensa-carga");
		if (cargas > 0) {
			partes.add("+" + cargas + (cargas == 1 ? " Carga" : " Cargas"));
		}
		ObjetoApresentacao opcoes = rumor.getObject("opcoes").orElse(ObjetoApresentacao.empty());
		String opcao1 = opcoes.getString("opcao1").orElse("");
		String opcao2 = opcoes.getString("opcao2").orElse("");
		if (!opcao1.isBlank() || !opcao2.isBlank()) {
			partes.add("Escolha: " + opcao1 + " ou " + opcao2);
		}
		partes.add("+1 Ponto de Glória");
		partes.add("Carta de Glória");
		return String.join(" & ", partes);
	}

	private static int inteiroMeta(DetalhesCarta detalhes, String chave) {
		String valor = detalhes == null ? null : detalhes.metadado(chave);
		if (valor == null || valor.isBlank()) {
			return 0;
		}
		try {
			return Integer.parseInt(valor.trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	@Override
	protected void pintarCabecalho(Graphics2D g2, int largura) {
		EstiloComercioPorto.pintarPlacaTitulo(g2, largura / 2, 10,
				EstiloComercioPorto.textoQueCabe(g2, tituloTela(),
						EstiloComercioPorto.fonte(Font.BOLD, 21f), largura - 100),
				21f);
		g2.setColor(EstiloComercioPorto.cor(0x120A05, 150));
		g2.fillRect(0, 58, largura, ALTURA_CABECALHO - 62);
		g2.setColor(EstiloComercioPorto.OURO_ESCURO);
		g2.setStroke(new BasicStroke(1.6f));
		g2.drawLine(0, 58, largura, 58);
		g2.drawLine(0, ALTURA_CABECALHO - 4, largura, ALTURA_CABECALHO - 4);

		int x = 24;
		int y = 76;
		EstiloComercioPorto.desenharRetrato(g2, catalogo, capitaoId, capitaoNome, capitaoNacionalidade, x, y,
				52);
		int textoX = x + 64;
		Font fonteNome = EstiloComercioPorto.fonte(Font.BOLD, 14f);
		g2.setFont(fonteNome);
		g2.setColor(EstiloComercioPorto.CREME);
		String nome = "CAPITÃO " + (capitaoNome == null || capitaoNome.isBlank()
				? "?" : capitaoNome.toUpperCase(Locale.ROOT));
		g2.drawString(EstiloComercioPorto.textoQueCabe(g2, nome, fonteNome,
				Math.max(160, largura / 2 - textoX)), textoX, y + 18);
		Font fonteNavio = EstiloComercioPorto.fonte(Font.PLAIN, 12f);
		g2.setFont(fonteNavio);
		g2.setColor(new Color(0xD9C9A4));
		g2.drawString(EstiloComercioPorto.textoQueCabe(g2,
				navioRotulo == null || navioRotulo.isBlank() ? "Sem embarcação" : navioRotulo,
				fonteNavio, Math.max(160, largura / 2 - textoX)), textoX, y + 38);

		int bloco = Math.min(210, Math.max(150, largura / 5));
		desenharEstatistica(g2, largura - 24 - bloco * 2, bloco, "OURO DISPONÍVEL",
				EstiloComercioPorto.numero(ouro), 0);
		desenharEstatistica(g2, largura - 24 - bloco, bloco, "AÇÕES RESTANTES",
				acoesRestantes + " / " + ACOES_POR_TURNO, 1);
	}

	private void desenharEstatistica(Graphics2D g2, int x, int largura, String rotulo, String valor,
			int tipoIcone) {
		int centroX = x + largura / 2;
		Font fonteRotulo = EstiloComercioPorto.fonteSans(Font.BOLD, 9f);
		g2.setFont(fonteRotulo);
		g2.setColor(new Color(0xD8C9A8));
		EstiloComercioPorto.textoCentralizado(g2,
				EstiloComercioPorto.textoQueCabe(g2, rotulo, fonteRotulo, largura - 6), centroX, 82);
		Font fonteValor = EstiloComercioPorto.fonte(Font.BOLD, 17f);
		g2.setFont(fonteValor);
		String valorVisivel = EstiloComercioPorto.textoQueCabe(g2, valor, fonteValor, largura - 28);
		int larguraValor = g2.getFontMetrics().stringWidth(valorVisivel);
		int inicio = centroX - (larguraValor + 20) / 2;
		int iconeY = 102;
		if (tipoIcone == 0) {
			EstiloComercioPorto.desenharMoeda(g2, inicio + 7, iconeY, 7);
		} else {
			EstiloComercioPorto.desenharAncora(g2, inicio + 7, iconeY, 15);
		}
		g2.setFont(fonteValor);
		g2.setColor(EstiloComercioPorto.OURO_CLARO);
		g2.drawString(valorVisivel, inicio + 20, iconeY + 6);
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

	private final class PainelAtividade extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelAtividade() {
			setOpaque(false);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				RoundRectangle2D forma = new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 20, 20);
				g2.setColor(new Color(0, 0, 0, 120));
				g2.fill(new RoundRectangle2D.Double(6, 8, w - 4, h - 4, 20, 20));
				g2.setPaint(new GradientPaint(0, 0, new Color(0x3C2615), 0, h, new Color(0x1B1008)));
				g2.fill(forma);
				g2.setColor(EstiloComercioPorto.OURO_ESCURO);
				g2.setStroke(new BasicStroke(2.4f));
				g2.draw(forma);
				g2.setColor(EstiloComercioPorto.cor(0xF7E3A1, 130));
				g2.setStroke(new BasicStroke(1f));
				g2.draw(new RoundRectangle2D.Double(8, 8, w - 16, h - 16, 14, 14));
			} finally {
				g2.dispose();
			}
		}
	}

	private final class PainelCabecalho extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelCabecalho() {
			setOpaque(false);
			setPreferredSize(new java.awt.Dimension(100, 122));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				pintarPlacaSecao(g2, w / 2, 4, "ATIVIDADE PORTUÁRIA: OBTER UM RUMOR", Math.max(280, w - 90));
				int y = 62;
				String resumo = resumoTeste();
				Font fonte = EstiloComercioPorto.fonteSans(Font.BOLD, 12f);
				g2.setFont(fonte);
				g2.setColor(new Color(0xF4E6C4));
				EstiloComercioPorto.textoCentralizado(g2,
						EstiloComercioPorto.textoQueCabe(g2, resumo, fonte, w - 60), w / 2, y);
				desenharDadosCabecalho(g2, w, 84);
				if (!efeitoRumor.isBlank()) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
					g2.setColor(new Color(0xD8C9A8));
					EstiloComercioPorto.textoCentralizado(g2,
							"Efeito local dispensou o teste de Influência.", w / 2, y + 62);
				}
			} finally {
				g2.dispose();
			}
		}

		private String resumoTeste() {
			if (!mensagemErro.isBlank()) {
				return "ATIVIDADE NÃO REALIZADA";
			}
			if (!resultadoProcessado) {
				return "ROLANDO TESTE DE INFLUÊNCIA...";
			}
			if (aguardandoHabilidade) {
				return "TESTE DE " + periciaTeste.toUpperCase(Locale.ROOT)
						+ ": aguardando habilidade do capitão...";
			}
			StringBuilder sb = new StringBuilder();
			sb.append("CUSTO: ").append(custoPago)
					.append(custoPago == 1 ? " OURO PAGO" : " OUROS PAGOS");
			sb.append("  •  TESTE DE ").append(periciaTeste.toUpperCase(Locale.ROOT)).append(": ");
			if (dados.isEmpty()) {
				sb.append(Boolean.TRUE.equals(sucesso) ? "SEM TESTE (EFEITO LOCAL)" : "FALHA!");
			} else {
				sb.append(Boolean.TRUE.equals(sucesso) ? "SUCESSO!" : "FALHA!");
				sb.append("  (").append(sucessosDados)
						.append(sucessosDados == 1 ? " Sucesso" : " Sucessos")
						.append(" de ").append(totalDados).append(" dados)");
			}
			return sb.toString();
		}

		private void desenharDadosCabecalho(Graphics2D g2, int w, int centroY) {
			if (dados.isEmpty() || !mensagemErro.isBlank()) {
				return;
			}
			int n = Math.min(dados.size(), 5);
			int lado = 26;
			int espaco = 5;
			int largura = n * lado + (n - 1) * espaco;
			int x = (w - largura) / 2;
			int y = centroY - lado / 2;
			for (int i = 0; i < n; i++) {
				DesenhoRelatorio.desenharDado(g2, x, y, lado, dados.get(i));
				x += lado + espaco;
			}
		}
	}

	private final class PainelCartas extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelCartas() {
			setOpaque(false);
			setLayout(null);
			add(botaoManter);
			add(botaoTrocar);
			botaoManter.setVisible(false);
			botaoTrocar.setVisible(false);
		}

		@Override
		public void doLayout() {
			int w = getWidth();
			int h = getHeight();
			if (!modoDoisCartoes()) {
				botaoManter.setBounds(0, 0, 0, 0);
				botaoTrocar.setBounds(0, 0, 0, 0);
				return;
			}
			Geometria g = geometria(w, h);
			int bw = Math.min(230, g.cardW());
			int bh = 34;
			int by = Math.min(h - bh - 18, g.cardY() + g.cardH() + 14);
			botaoManter.setBounds(g.leftX() + (g.cardW() - bw) / 2, by, bw, bh);
			botaoTrocar.setBounds(g.rightX() + (g.cardW() - bw) / 2, by, bw, bh);
		}

		private Geometria geometria(int w, int h) {
			int margem = 28;
			int topo = 62;
			int reservar = 74;
			int cardW = Math.min(330, Math.max(180, (w - margem * 2 - 34) / 2));
			int cardH = Math.max(150, Math.min(262, h - topo - reservar));
			int gap = 34;
			int total = cardW * 2 + gap;
			int esquerda = (w - total) / 2;
			return new Geometria(esquerda, esquerda + cardW + gap, topo, cardW, cardH);
		}

		private record Geometria(int leftX, int rightX, int cardY, int cardW, int cardH) {
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			try {
				int w = getWidth();
				int h = getHeight();
				EstiloComercioPorto.pintarCartaoPergaminho(g2, w, h);
				if (mensagemErro != null && !mensagemErro.isBlank()) {
					desenharMensagemCentral(g2, "Nenhum rumor foi obtido.", mensagemErro, w, h);
					return;
				}
				if (!resultadoProcessado) {
					desenharMensagemCentral(g2, "Rolando o teste de Influência...", "", w, h);
					return;
				}
				if (modoDoisCartoes()) {
					desenharDecisao(g2, w, h);
					return;
				}
				if (modoCardUnico()) {
					desenharCardUnico(g2, w, h);
					return;
				}
				if (aguardandoHabilidade) {
					desenharMensagemCentral(g2, "Resultado do teste aguardando habilidade do capitão.",
							"Retorne ao mapa para resolver a decisão pendente no painel de decisão.", w, h);
					return;
				}
				if (Boolean.TRUE.equals(sucesso)) {
					desenharMensagemCentral(g2, "Rumor obtido!",
							"O rumor foi adicionado em segredo ao seu Tabuleiro do Jogador.", w, h);
				} else {
					desenharMensagemCentral(g2, "O teste falhou!",
							"Nenhum rumor foi obtido. O ouro pago pelo teste não é devolvido.", w, h);
				}
			} finally {
				g2.dispose();
			}
		}

		private void desenharDecisao(Graphics2D g2, int w, int h) {
			String titulo = decisaoResolvida
					? (escolhaMantemAtual ? "RUMOR MANTIDO NO SEU TABULEIRO:" : "RUMOR TROCADO NO SEU TABULEIRO:")
					: "VOCÊ SÓ PODE TER 1 RUMOR POR VEZ. DECIDA QUAL DELES MANTER:";
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
			g2.setColor(EstiloComercioPorto.TINTA);
			EstiloComercioPorto.textoCentralizado(g2,
					EstiloComercioPorto.textoQueCabe(g2, titulo,
							EstiloComercioPorto.fonte(Font.BOLD, 13f), w - 40),
					w / 2, 40);
			Geometria geo = geometria(w, h);
			boolean esquerdaRejeitada = decisaoResolvida && !escolhaMantemAtual;
			boolean direitaRejeitada = decisaoResolvida && escolhaMantemAtual;
			desenharRotuloCard(g2, "RUMOR ATUAL (TABULEIRO DO JOGADOR)", geo.leftX() + geo.cardW() / 2,
					58);
			desenharRotuloCard(g2, rumorEspecial ? "RUMOR NOVO (SACADO DO DECK)"
					: "NOVO RUMOR (SACADO DO DECK)", geo.rightX() + geo.cardW() / 2, 58);
			desenharCard(g2, rumorAtual, geo.leftX(), geo.cardY(), geo.cardW(), geo.cardH(), "EM JOGO",
					new Color(0x8A6A34), esquerdaRejeitada);
			desenharCard(g2, novoRumor, geo.rightX(), geo.cardY(), geo.cardW(), geo.cardH(), "NOVO SACADO",
					new Color(0x2E8B57), direitaRejeitada);
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11f));
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			String nota = decisaoResolvida
					? (escolhaMantemAtual ? "O novo rumor foi embaralhado de volta no Deck de Rumores."
							: "O rumor anterior foi embaralhado de volta no Deck de Rumores.")
					: "O rumor rejeitado será embaralhado de volta no Deck de Rumores.";
			EstiloComercioPorto.textoCentralizado(g2, nota, w / 2, Math.min(h - 16, geo.cardY() + geo.cardH() + 62));
		}

		private void desenharCardUnico(Graphics2D g2, int w, int h) {
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 13f));
			g2.setColor(EstiloComercioPorto.TINTA);
			String titulo = rumorEspecial ? "RUMOR ESPECIAL OBTIDO:" : "NOVO RUMOR (SACADO DO DECK):";
			EstiloComercioPorto.textoCentralizado(g2, titulo, w / 2, 34);
			int cardW = Math.min(360, Math.max(200, w - 120));
			int cardH = Math.max(160, Math.min(290, h - 90));
			int x = (w - cardW) / 2;
			int y = 48;
			desenharCard(g2, novoRumor, x, y, cardW, cardH, rumorEspecial ? "ESPECIAL" : "NOVO SACADO",
					new Color(0x2E8B57), false);
		}

		private void desenharRotuloCard(Graphics2D g2, String texto, int centroX, int y) {
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
			g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
			EstiloComercioPorto.textoCentralizado(g2, texto, centroX, y);
		}

		private void desenharCard(Graphics2D g2, ObjetoApresentacao rumor, int x, int y, int w, int h,
				String selo, Color corSelo, boolean rejeitado) {
			Graphics2D g = (Graphics2D) g2.create();
			try {
				if (rejeitado) {
					Composite composite = g.getComposite();
					g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
							Math.min(0.42f, ((AlphaComposite) composite).getAlpha())));
				}
				RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, w, h, 14, 14);
				g.setColor(new Color(0, 0, 0, 90));
				g.fill(new RoundRectangle2D.Double(x + 3, y + 4, w, h, 14, 14));
				g.setPaint(new GradientPaint(x, y, new Color(0xF8EED3), x, y + h, new Color(0xD9C08A)));
				g.fill(forma);
				g.setColor(new Color(0x8A6A34));
				g.setStroke(new BasicStroke(2f));
				g.draw(forma);
				int margem = 14;
				int larguraTexto = w - margem * 2;
				g.setColor(EstiloComercioPorto.TINTA);
				Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 15f);
				g.setFont(fonteTitulo);
				String titulo = nomeRumor(rumor);
				List<String> linhasTitulo = DesenhoRelatorio.quebrarTexto(g, titulo, larguraTexto);
				int ty = y + 26;
				for (int i = 0; i < Math.min(2, linhasTitulo.size()); i++) {
					EstiloComercioPorto.textoCentralizado(g, linhasTitulo.get(i), x + w / 2, ty);
					ty += 18;
				}
				int arteY = ty + 2;
				int arteH = Math.max(54, Math.min(110, h - 156));
				desenharArte(g, x + margem, arteY, larguraTexto, arteH);
				int infoY = arteY + arteH + 18;
				g.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
				g.setColor(EstiloComercioPorto.TINTA_SUAVE);
				g.drawString("REQ:", x + margem, infoY);
				g.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
				g.setColor(EstiloComercioPorto.TINTA);
				int ry = infoY;
				for (String linha : DesenhoRelatorio.quebrarTexto(g, requisitoRumor(rumor),
						larguraTexto - 34)) {
					if (ry > y + h - 46) {
						break;
					}
					g.drawString(linha, x + margem + 32, ry);
					ry += 14;
				}
				int gy = ry + 4;
				g.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
				g.setColor(EstiloComercioPorto.TINTA_SUAVE);
				g.drawString("GANHE:", x + margem, gy);
				g.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
				g.setColor(EstiloComercioPorto.TINTA);
				for (String linha : DesenhoRelatorio.quebrarTexto(g, ganhoRumor(rumor),
						larguraTexto - 44)) {
					if (gy > y + h - 20) {
						break;
					}
					g.drawString(linha, x + margem + 42, gy);
					gy += 14;
				}
				if (rumor.getBoolean("placeholder").orElse(false)) {
					g.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 9.5f));
					g.setColor(EstiloComercioPorto.TINTA_SUAVE);
					g.drawString("conteúdo provisório (placeholder)", x + margem, y + h - 8);
				}
				desenharSelo(g, x + w - 96, y + 10, selo, corSelo);
			} finally {
				g.dispose();
			}
		}

		private void desenharArte(Graphics2D g, int x, int y, int largura, int altura) {
			RoundRectangle2D moldura = new RoundRectangle2D.Double(x, y, largura, altura, 8, 8);
			BufferedImage arte = ArtesMermar.arteCarta("rumor");
			Graphics2D ga = (Graphics2D) g.create();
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
					ga.setPaint(new GradientPaint(x, y, new Color(0xF6EAC9), x, y + altura,
							new Color(0xC9A76B)));
					ga.fill(moldura);
					ga.setColor(EstiloComercioPorto.OURO);
					ga.setStroke(new BasicStroke(2.4f));
					double cx = x + largura / 2.0;
					double cy = y + altura / 2.0;
					ga.draw(new java.awt.geom.Ellipse2D.Double(cx - 18, cy - 18, 36, 36));
				}
			} finally {
				ga.dispose();
			}
			g.setColor(new Color(0x8A6A34));
			g.setStroke(new BasicStroke(1.2f));
			g.draw(moldura);
		}

		private void desenharSelo(Graphics2D g2, int x, int y, String texto, Color cor) {
			Graphics2D g = (Graphics2D) g2.create();
			try {
				Font fonte = EstiloComercioPorto.fonte(Font.BOLD, 9.5f);
				g.setFont(fonte);
				int largura = Math.max(64, g.getFontMetrics().stringWidth(texto) + 16);
				RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, largura, 20, 7, 7);
				g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 205));
				g.fill(forma);
				g.setColor(EstiloComercioPorto.OURO_CLARO);
				g.setStroke(new BasicStroke(1.1f));
				g.draw(forma);
				g.setFont(fonte);
				g.setColor(new Color(0xF4EAD2));
				EstiloComercioPorto.textoCentralizado(g, texto, x + largura / 2, y + 14);
			} finally {
				g.dispose();
			}
		}

		private void desenharMensagemCentral(Graphics2D g2, String titulo, String detalhe, int w, int h) {
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
			g2.setColor(EstiloComercioPorto.TINTA);
			EstiloComercioPorto.textoCentralizado(g2, titulo, w / 2, h / 2 - 12);
			if (detalhe != null && !detalhe.isBlank()) {
				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
				g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
				int y = h / 2 + 10;
				for (String linha : DesenhoRelatorio.quebrarTexto(g2, detalhe, w - 80)) {
					EstiloComercioPorto.textoCentralizado(g2, linha, w / 2, y);
					y += 17;
				}
			}
		}
	}
}
