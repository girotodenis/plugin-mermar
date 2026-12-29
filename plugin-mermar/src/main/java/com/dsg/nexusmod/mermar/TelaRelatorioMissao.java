package com.dsg.nexusmod.mermar;

import static com.dsg.nexusmod.mermar.DesenhoRelatorio.desenharDado;
import static com.dsg.nexusmod.mermar.DesenhoRelatorio.quebrarTexto;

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
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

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
import com.dsg.nexusmod.mermar.dominio.Pericia;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoConclusaoMissao;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Tela de relatório da reivindicação de missão: mostra a carta, os dados
 * rolados no teste exigido, o veredito e o efeito aplicado no jogo. O botão
 * confirmar fecha o relatório e devolve o jogador ao mapa.
 */
final class TelaRelatorioMissao extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaRelatorioMissao.class);
	private static final String RECURSO_MAPA = "mermar/arte/arte_tabuleiro.jpeg";
	private static volatile BufferedImage fundoMapa;
	private static volatile boolean fundoMapaCarregado;

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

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

	private final transient Catalogo catalogo;
	private final transient Enviador enviador;
	private final transient FonteAtualizacoesPartida fonte;
	private final transient Runnable aoVoltar;
	private final String missaoId;
	private transient Notificador notificador = new Notificador();
	private final JLabel feedbackLabel = new JLabel("Aguardando o resultado do teste...", SwingConstants.CENTER);
	private final EstiloComercioPorto.BotaoPorto botaoConfirmar = new EstiloComercioPorto.BotaoPorto(
			"CONFIRMAR / VOLTAR AO MAPA", true);
	private final PainelRelatorio painelRelatorio = new PainelRelatorio();

	private transient ModeloPartida payload = ModeloPartida.vazia();
	private transient ObjetoApresentacao publica = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao privada = ObjetoApresentacao.empty();
	private final Set<String> idsMissoesIniciais = new LinkedHashSet<>();
	private String meuId = "";
	private String portoId = "";
	private String portoNome = "";
	private String capitaoNome = "";
	private String tituloMissao = "";
	private String textoMissao = "";
	private String ganhe = "";
	private String requisito = "";
	private String lugar = "";
	private String periciaTeste = "";
	private List<DadoUi> dados = List.of();
	private int sucessosDados;
	private int totalDados;
	private Boolean sucesso;
	private List<String> efeitos = List.of("Aguardando o resultado do teste...");
	private String mensagemErro = "";
	private String missaoAnteriorId = "";
	private String novaMissaoId = "";
	private String efeitoAtivoTexto = "";
	private String cargaEspecialTexto = "";
	private String calculoRecompensa = "";
	private String destinoArmas = "";
	private String destinoJoias = "";
	private String opcoesConclusao = "";
	private int seguroPago;
	private String desfechoCombateTexto = "";
	private String efeitoEncerradoTexto = "";
	private boolean missaoConcluida;
	private boolean missaoRemovidaDoTabuleiro;
	private boolean missaoMantida;
	private boolean capitaoMorto;
	private boolean combateEmAndamento;
	private int ouroRecebido;
	private boolean resultadoProcessado;
	private boolean aguardandoEscolha;
	private boolean escolhaEnviada;
	private boolean escolhaResolvida;
	private boolean operacaoConfirmada;
	private boolean voltando;
	private boolean iniciado;
	private transient Assinatura assinatura;

	TelaRelatorioMissao(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoVoltar,
			String missaoId) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoVoltar = aoVoltar == null ? () -> {
		} : aoVoltar;
		this.missaoId = missaoId == null ? "" : missaoId.trim();
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(72, 24, 14, 24));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 640));

		feedbackLabel.setForeground(EstiloComercioPorto.CREME);
		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		add(painelRelatorio, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new BorderLayout(0, 4));
		rodape.setOpaque(false);
		rodape.add(feedbackLabel, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
		botoes.setOpaque(false);
		botaoConfirmar.setName("confirmarRelatorioMissao");
		botaoConfirmar.setToolTipText("Fecha o relatório e retorna ao mapa");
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
		carregarCarta();
	}

	void iniciar(ModeloPartida estadoInicial) {
		if (iniciado) {
			return;
		}
		iniciado = true;
		registrarOuvinte();
		atualizarEstado(estadoInicial);
	}

	void desativar() {
		if (assinatura != null) {
			assinatura.cancelar();
		}
		assinatura = null;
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
				TelaRelatorioMissao.this.aoReceberResultado(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				String codigo = erro == null ? "ERRO" : erro.codigo();
				String mensagem = erro == null || erro.mensagem().isBlank() ? "Falha no comando" : erro.mensagem();
				mostrarErro(codigo + ": " + mensagem);
			}
		});
	}

	private void atualizarEstado(ModeloPartida payloadRecebido) {
		payload = payloadRecebido == null ? ModeloPartida.vazia() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		meuId = privada.getString("jogador").orElse("");
		if (!resultadoProcessado && idsMissoesIniciais.isEmpty()) {
			for (ValorApresentacao valor : publica.getArray("missoes").orElse(ListaApresentacao.empty()).values()) {
				if (valor instanceof ObjetoApresentacao missao) {
					String id = missao.getString("id").orElse("");
					if (!id.isBlank()) {
						idsMissoesIniciais.add(id);
					}
				}
			}
		}
		ObjetoApresentacao recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao capitao = recursos.getObject("capitao").orElse(ObjetoApresentacao.empty());
		capitaoNome = capitao.getString("nome").orElse(capitaoNome);
		portoId = portoAtualId();
		portoNome = rotuloPorto(portoId);
		carregarCarta();
		if (escolhaResolvida) {
			recomputarNovaMissaoDaVisao();
			atualizarEfeitos();
		}
		talvezEnviarResolucaoEscolha();
		revalidarRelatorio();
	}

	private String portoAtualId() {
		String porto = privada.getObject("porto").flatMap(dados -> dados.getString("porto")).orElse("");
		if (!porto.isBlank()) {
			return porto;
		}
		if (!meuId.isBlank()) {
			porto = publica.getObject("posicoes").flatMap(posicoes -> posicoes.getObject(meuId))
					.flatMap(posicao -> posicao.getString("porto")).orElse("");
			if (!porto.isBlank()) {
				return porto;
			}
		}
		ObjetoApresentacao missao = localizarMissaoJson(missaoId);
		porto = missao.getString("porto").orElse("");
		if (!porto.isBlank()) {
			return porto;
		}
		Carta carta = localizarCarta(missaoId);
		return carta == null ? "" : carta.detalhes().local();
	}

	private void carregarCarta() {
		ObjetoApresentacao missaoJson = localizarMissaoJson(missaoId);
		Carta carta = localizarCarta(missaoId);
		DetalhesCarta detalhes = carta == null ? DetalhesCarta.pendente() : carta.detalhes();
		String nome = detalhes.nome();
		if (nome == null || nome.isBlank()) {
			nome = missaoJson.getString("nome").orElse("");
		}
		tituloMissao = nome.isBlank() ? missaoId : nome;
		String texto = carta == null ? missaoJson.getString("texto").orElse("") : carta.texto();
		textoMissao = limparPlaceholder(texto);
		if (lugar.isBlank()) {
			String local = detalhes.local().isBlank() ? missaoJson.getString("porto").orElse(portoId)
					: detalhes.local();
			lugar = rotuloPorto(local);
		}
		requisito = montarRequisito(detalhes, missaoJson);
		ganhe = montarGanhe(detalhes);
		if (periciaTeste.isBlank()) {
			Pericia pericia = detalhes.pericia();
			if (pericia != null) {
				periciaTeste = rotuloPericia(pericia.name());
			} else if (!missaoJson.getString("requisitoPericia").orElse("").isBlank()) {
				periciaTeste = rotuloPericia(missaoJson.getString("requisitoPericia").orElse(""));
			}
		}
	}

	private ObjetoApresentacao localizarMissaoJson(String id) {
		if (id == null || id.isBlank()) {
			return ObjetoApresentacao.empty();
		}
		for (ValorApresentacao valor : publica.getArray("missoes").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao missao && id.equals(missao.getString("id").orElse(""))) {
				return missao;
			}
		}
		return ObjetoApresentacao.empty();
	}

	private Carta localizarCarta(String id) {
		if (id == null || id.isBlank() || catalogo == null) {
			return null;
		}
		for (Carta carta : catalogo.cartas(TipoCarta.MISSAO)) {
			if (carta.id().equals(id)) {
				return carta;
			}
		}
		return null;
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

	static String limparPlaceholder(String texto) {
		String limpo = texto == null ? "" : texto.trim();
		if (limpo.startsWith("[placeholder]")) {
			limpo = limpo.substring("[placeholder]".length()).trim();
		}
		return limpo;
	}

	private static String montarRequisito(DetalhesCarta detalhes, ObjetoApresentacao missaoJson) {
		List<String> partes = new ArrayList<>();
		boolean sequenciaTestes = detalhes != null
				&& detalhes.conclusaoMissao() == TipoConclusaoMissao.SEQUENCIA_DE_TESTES;
		if (sequenciaTestes) {
			partes.add("Testar Rastrear e depois Influência no porto de conclusão (se Rastrear falhar, "
					+ "Influência não ocorre)");
		} else if (detalhes != null && detalhes.pericia() != null) {
			partes.add("Teste de " + rotuloPericia(detalhes.pericia().name()));
		} else {
			String pericia = missaoJson.getString("requisitoPericia").orElse("");
			if (!pericia.isBlank()) {
				partes.add("Teste de " + rotuloPericia(pericia));
			}
		}
		String meta = detalhes == null ? "" : detalhes.metadado("requisito");
		if (meta != null && !meta.isBlank()) {
			for (String token : meta.split("\\+")) {
				String limpo = token.trim();
				if (limpo.isEmpty() || ehNomePericia(limpo)) {
					continue;
				}
				partes.add(limpo.replace('-', ' ').replace('_', ' '));
			}
		}
		int adversarioTripulacao = inteiroMeta(detalhes, "adversario-tripulacao");
		int adversarioLideranca = inteiroMeta(detalhes, "adversario-lideranca");
		if (adversarioTripulacao > 0 || adversarioLideranca > 0) {
			List<String> atributos = new ArrayList<>();
			if (adversarioTripulacao > 0) {
				atributos.add("tripulação " + adversarioTripulacao);
			}
			if (adversarioLideranca > 0) {
				atributos.add("Liderança " + adversarioLideranca);
			}
			partes.add("Adversário: " + String.join(", ", atributos));
		}
		String escolhaAdversario = detalhes == null ? "" : detalhes.metadado("adversario-escolha");
		if ("npc-naval".equalsIgnoreCase(escolhaAdversario == null ? "" : escolhaAdversario.trim())) {
			int rodadas = inteiroMeta(detalhes, "rodadas-interrupcao");
			String atributos = "Adversário: escolher almirante (NPC naval ativo)";
			if (rodadas > 0) {
				atributos += " · interromper após sobreviver a " + rodadas
						+ (rodadas == 1 ? " rodada" : " rodadas");
			}
			partes.add(atributos);
		}
		return partes.isEmpty() ? "Sem requisito de teste" : String.join(" · ", partes);
	}

	private static boolean ehNomePericia(String token) {
		return switch (token.toLowerCase(Locale.ROOT)) {
			case "influencia", "lideranca", "navegacao", "rastrear" -> true;
			default -> false;
		};
	}

	private static String montarGanhe(DetalhesCarta detalhes) {
		List<String> partes = new ArrayList<>();
		if (detalhes != null) {
			if (detalhes.recompensaOuro() > 0) {
				partes.add(detalhes.recompensaOuro() + " Ouro");
			}
			adicionarRecompensaMeta(partes, detalhes, "recompensa-por-sucesso", " Ouro por sucesso");
			adicionarRecompensaMeta(partes, detalhes, "recompensa-por-espaco-carga", " Ouro por espaço de carga");
			int cartasCarga = inteiroMeta(detalhes, "recompensa-carga");
			if (cartasCarga > 0) {
				partes.add(cartasCarga + (cartasCarga == 1 ? " Carta de Carga" : " Cartas de Carga"));
			}
			int rumores = inteiroMeta(detalhes, "recompensa-rumor");
			if (rumores > 0) {
				partes.add(rumores + (rumores == 1 ? " Rumor" : " Rumores"));
			}
			adicionarRecompensaMeta(partes, detalhes, "recompensa-opcao-a", " Ouro (opção A)");
			adicionarRecompensaMeta(partes, detalhes, "recompensa-opcao-b", " Ouro (opção B)");
			String nacaoOpcaoB = detalhes.metadado("recompensa-opcao-b-nacao");
			if (nacaoOpcaoB != null && !nacaoOpcaoB.isBlank()) {
				partes.add("Recompensa " + RecompensasPublicas.rotuloNacao(nacaoOpcaoB.trim())
						+ " (opção B)");
			}
			adicionarRecompensaMeta(partes, detalhes, "bonus-ouro", " Ouro de bônus");
			adicionarRecompensaMeta(partes, detalhes, "bonus-por-carta",
					" Ouro por carta de madeira elegível em Old Providence");
			adicionarRecompensaMeta(partes, detalhes, "valor-por-carta",
					" Ouro por carta elegível em Basse-Terre");
		}
		partes.add("+1 Ponto de Glória");
		return String.join(" & ", partes);
	}

	private static void adicionarRecompensaMeta(List<String> partes, DetalhesCarta detalhes, String chave,
			String sufixo) {
		int valor = inteiroMeta(detalhes, chave);
		if (valor > 0) {
			partes.add(valor + sufixo);
		}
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

	static String rotuloPericia(String pericia) {
		return switch (pericia == null ? "" : pericia.trim().toUpperCase(Locale.ROOT)) {
			case "NAVEGACAO" -> "Navegação";
			case "RASTREAR" -> "Rastrear";
			case "LIDERANCA" -> "Liderança";
			case "INFLUENCIA" -> "Influência";
			default -> pericia == null ? "" : pericia;
		};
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
		String acao = resultado.getString("acao").orElse("");
		String operacaoResultado = resultado.getString("operacao").orElse("");
		boolean resultadoReivindicacao = AcaoPorto.ATIVIDADE_MISSAO
				.equalsIgnoreCase(resultado.getString("atividade").orElse(""))
				&& "REIVINDICAR".equalsIgnoreCase(operacaoResultado);
		boolean decisaoConclusaoVenda = Partida.ACAO_RESOLVER_DECISAO.equals(acao)
				&& ("CONCLUIR_VENDA".equalsIgnoreCase(operacaoResultado)
						|| "CONTINUAR_VENDA".equalsIgnoreCase(operacaoResultado));
		boolean conclusaoVendaAutomatica = AcaoPorto.ATIVIDADE_VENDER
				.equalsIgnoreCase(resultado.getString("atividade").orElse(""))
				&& resultado.getBoolean("missaoConcluida").orElse(false);
		String idResultado = resultado.getString("missao").orElse("");
		if (!resultadoProcessado
				&& (resultadoReivindicacao || decisaoConclusaoVenda || conclusaoVendaAutomatica)
				&& (idResultado.isBlank() || idResultado.equals(missaoId))) {
			processarResultadoReivindicacao(resultado);
		} else if (aguardandoEscolha && Partida.ACAO_RESOLVER_DECISAO.equals(acao)) {
			escolhaResolvida = true;
			aguardandoEscolha = false;
			recomputarNovaMissaoDaVisao();
			atualizarEfeitos();
			revalidarRelatorio();
		}
	}

	private void processarResultadoReivindicacao(ObjetoApresentacao resultado) {
		resultadoProcessado = true;
		mensagemErro = "";
		sucesso = resultado.getBoolean("sucesso").orElse(false);
		efeitoAtivoTexto = resultado.getString("efeitoAtivoTexto").orElse("");
		cargaEspecialTexto = resultado.getString("cargaEspecialTexto").orElse("");
		calculoRecompensa = resultado.getString("calculoRecompensa").orElse("");
		destinoArmas = resultado.getString("destinoArmas").orElse("");
		destinoJoias = resultado.getString("destinoJoias").orElse("");
		opcoesConclusao = resultado.getString("opcoesConclusao").orElse("");
		seguroPago = resultado.getNumber("seguroPago").map(BigDecimal::intValue).orElse(0);
		desfechoCombateTexto = resultado.getString("desfechoCombateTexto").orElse("");
		efeitoEncerradoTexto = resultado.getString("efeitoEncerradoTexto").orElse("");
		missaoConcluida = resultado.getBoolean("missaoConcluida").orElse(false);
		missaoRemovidaDoTabuleiro = resultado.getBoolean("missaoRemovidaDoTabuleiro").orElse(false);
		missaoMantida = resultado.getBoolean("missaoMantida").orElse(false);
		capitaoMorto = resultado.getBoolean("capitaoMorto").orElse(false);
		combateEmAndamento = resultado.getBoolean("combateEmAndamento").orElse(false);
		ouroRecebido = resultado.getNumber("ouroRecebido").map(BigDecimal::intValue).orElse(0);
		ObjetoApresentacao teste = resultado.getObject("teste").orElse(null);
		if (teste != null) {
			periciaTeste = rotuloPericia(teste.getString("pericia").orElse(periciaTeste));
			List<DadoUi> lidos = new ArrayList<>();
			for (ValorApresentacao valor : teste.getArray("dados").orElse(ListaApresentacao.empty()).values()) {
				if (valor instanceof ObjetoApresentacao dado) {
					lidos.add(new DadoUi(dado.getString("face").orElse(""),
							dado.getBoolean("sucesso").orElse(false),
							dado.getNumber("valorNumerico").map(BigDecimal::intValue).orElse(0)));
				}
			}
			dados = List.copyOf(lidos);
			sucessosDados = teste.getNumber("sucessos").map(BigDecimal::intValue).orElse(0);
			totalDados = teste.getNumber("quantidadeDados").map(BigDecimal::intValue).orElse(dados.size());
		} else {
			dados = List.of();
			sucessosDados = 0;
			totalDados = 0;
		}
		if (Boolean.TRUE.equals(sucesso) && resultado.getBoolean("escolhaPendente").orElse(false)) {
			missaoAnteriorId = resultado.getString("missaoAtual").orElse("");
			aguardandoEscolha = true;
			escolhaResolvida = false;
			talvezEnviarResolucaoEscolha();
		} else {
			aguardandoEscolha = false;
			escolhaResolvida = true;
			if (Boolean.TRUE.equals(sucesso)) {
				novaMissaoId = resultado.getString("novaMissao").orElse("");
			}
		}
		atualizarEfeitos();
		revalidarRelatorio();
		if (Boolean.TRUE.equals(sucesso)) {
			if (missaoConcluida) {
				notificador.resultadoTeste("Missão concluída ao sobreviver ao combate de tripulação!", true);
			} else if (combateEmAndamento) {
				notificador.resultadoTeste("Combate de tripulação em andamento.", true);
			} else {
				notificador.resultadoTeste(aguardandoEscolha && !escolhaResolvida
						? "Missão reivindicada — verificando o limite de uma missão por jogador."
						: "Missão reivindicada com sucesso!", true);
			}
		} else if (!desfechoCombateTexto.isBlank() || capitaoMorto) {
			notificador.resultadoTeste(capitaoMorto ? "O capitão morreu."
					: "Derrota no combate de tripulação.", false);
		} else if (missaoMantida) {
			notificador.resultadoTeste("A missão permanece ativa.", false);
		} else {
			notificador.resultadoTeste("A missão continua disponível em jogo.", false);
		}
	}

	private void talvezEnviarResolucaoEscolha() {
		if (!aguardandoEscolha || escolhaEnviada || enviador == null) {
			return;
		}
		ObjetoApresentacao decisao = payload.getObject("decisaoPendente")
				.orElseGet(() -> privada.getObject("decisaoPendente").orElse(null));
		if (decisao == null) {
			return;
		}
		String decisaoId = decisao.getString("id").orElse("");
		if (decisaoId.isBlank()) {
			return;
		}
		if (!opcoesContemMissao(decisao)) {
			return;
		}
		escolhaEnviada = true;
		EventoJogo comando = new EventoJogo.ResolverDecisao(decisaoId, missaoId);
		Thread.ofVirtual().name("mermar-missao-decisao").start(() -> {
			try {
				enviador.enviar(comando);
			} catch (Exception e) {
				LOG.debug("Falha ao resolver limite de missão", e);
				SwingUtilities.invokeLater(() -> {
					escolhaEnviada = false;
					mostrarErro("Falha ao resolver limite de missão: " + mensagem(e));
				});
			}
		});
	}

	private boolean opcoesContemMissao(ObjetoApresentacao decisao) {
		ListaApresentacao opcoes = decisao.getArray("opcoes").orElse(ListaApresentacao.empty());
		if (opcoes.values().isEmpty()) {
			return true;
		}
		for (ValorApresentacao valor : opcoes.values()) {
			if (missaoId.equals(String.valueOf(valor.toJavaObject()))) {
				return true;
			}
		}
		return false;
	}

	private void recomputarNovaMissaoDaVisao() {
		if (!novaMissaoId.isBlank()) {
			return;
		}
		for (ValorApresentacao valor : publica.getArray("missoes").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao missao)) {
				continue;
			}
			String id = missao.getString("id").orElse("");
			if (id.isBlank() || idsMissoesIniciais.contains(id)) {
				continue;
			}
			if ("DISPONIVEL".equalsIgnoreCase(missao.getString("status").orElse(""))) {
				novaMissaoId = id;
				return;
			}
			if (novaMissaoId.isBlank()) {
				novaMissaoId = id;
			}
		}
	}

	private void atualizarEfeitos() {
		if (!mensagemErro.isBlank()) {
			efeitos = List.of(mensagemErro);
			return;
		}
		if (sucesso == null) {
			efeitos = List.of("Aguardando o resultado do teste...");
			return;
		}
		List<String> linhas = new ArrayList<>();
		if (Boolean.TRUE.equals(sucesso)) {
			if (missaoConcluida) {
				linhas.add(desfechoCombateTexto.isBlank()
						? "Missão reivindicada e concluída com sucesso!"
						: "Missão reivindicada e concluída ao sobreviver ao combate de tripulação!");
				if (!desfechoCombateTexto.isBlank()) {
					linhas.add(desfechoCombateTexto);
				}
				if (!efeitoEncerradoTexto.isBlank()) {
					linhas.add(efeitoEncerradoTexto);
				}
				if (ouroRecebido > 0) {
					linhas.add("+" + ouroRecebido + " Ouro adicionados ao baú!");
				}
				if (missaoRemovidaDoTabuleiro) {
					linhas.add("Carta de Missão removida do Tabuleiro do Jogador");
				}
				if (!novaMissaoId.isBlank()) {
					String nomeNova = nomeMissao(novaMissaoId);
					String portoNova = portoDaMissao(novaMissaoId);
					linhas.add("Nova missão revelada no tabuleiro: " + nomeNova
							+ (portoNova.isBlank() ? "" : " — " + portoNova));
				}
				efeitos = List.copyOf(linhas);
				return;
			}
			if (combateEmAndamento) {
				linhas.add("Missão reivindicada; combate de tripulação em andamento.");
				if (!desfechoCombateTexto.isBlank()) {
					linhas.add(desfechoCombateTexto);
				}
				efeitos = List.copyOf(linhas);
				return;
			}
			linhas.add("Missão reivindicada com sucesso!");
			if (aguardandoEscolha && !escolhaResolvida) {
				linhas.add("Verificando o limite de uma missão por jogador...");
				efeitos = List.copyOf(linhas);
				return;
			}
			linhas.add("Adicionada ao seu Tabuleiro do Jogador");
			String efeitoAtivo = efeitoAtivoTexto.isBlank() ? efeitoAtivoMissaoPrivada() : efeitoAtivoTexto;
			if (!efeitoAtivo.isBlank()) {
				linhas.add(efeitoAtivo);
			}
			if (seguroPago > 0) {
				linhas.add("Seguro pago na reivindicação: " + seguroPago + " Ouro.");
			}
			if (!opcoesConclusao.isBlank()) {
				linhas.add(opcoesConclusao);
			}
			if (!cargaEspecialTexto.isBlank() && !efeitoAtivo.contains(cargaEspecialTexto)) {
				linhas.add("Carga especial: " + cargaEspecialTexto);
			}
			if (!calculoRecompensa.isBlank()) {
				linhas.add("Cálculo da entrega: " + calculoRecompensa);
			}
			if (!destinoArmas.isBlank()) {
				linhas.add(destinoArmas);
			}
			if (!destinoJoias.isBlank()) {
				linhas.add(destinoJoias);
			}
			if (!missaoAnteriorId.isBlank()) {
				linhas.add("(Antiga missão '" + nomeMissao(missaoAnteriorId) + "' foi descartada)");
			}
			if (!novaMissaoId.isBlank()) {
				String nomeNova = nomeMissao(novaMissaoId);
				String portoNova = portoDaMissao(novaMissaoId);
				linhas.add("Nova missão revelada no tabuleiro: " + nomeNova
						+ (portoNova.isBlank() ? "" : " — " + portoNova));
			}
		} else {
			if (!desfechoCombateTexto.isBlank() || capitaoMorto) {
				if (!desfechoCombateTexto.isBlank()) {
					linhas.add(desfechoCombateTexto);
				}
				if (missaoRemovidaDoTabuleiro) {
					linhas.add("A carta de missão foi descartada.");
				}
				if (capitaoMorto) {
					linhas.add("O capitão morreu.");
				}
			} else if (missaoMantida) {
				linhas.add("A missão permanece ativa.");
			} else {
				linhas.add("A missão continua disponível em jogo. Você poderá tentar novamente apenas no "
						+ "próximo turno, durante uma nova ação de Aportar.");
				if (seguroPago > 0) {
					linhas.add("Seguro de " + seguroPago + " Ouro pago e não reembolsado.");
				}
				if (!destinoJoias.isBlank()) {
					linhas.add(destinoJoias);
				}
			}
		}
		efeitos = List.copyOf(linhas);
	}

	private String efeitoAtivoMissaoPrivada() {
		return privada.getObject("recursos")
				.flatMap(recursos -> recursos.getObject("missao"))
				.flatMap(missao -> missao.getString("efeitoAtivoTexto"))
				.map(String::trim)
				.orElse("");
	}

	private String nomeMissao(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		if (id.equals(missaoId) && !tituloMissao.isBlank()) {
			return tituloMissao;
		}
		for (ValorApresentacao valor : publica.getArray("missoes").orElse(ListaApresentacao.empty()).values()) {
			if (!(valor instanceof ObjetoApresentacao missao) || !id.equals(missao.getString("id").orElse(""))) {
				continue;
			}
			String nome = missao.getString("nome").orElse("");
			if (!nome.isBlank()) {
				return nome;
			}
		}
		Carta carta = localizarCarta(id);
		if (carta != null && !carta.detalhes().nome().isBlank()) {
			return carta.detalhes().nome();
		}
		return id;
	}

	private String portoDaMissao(String id) {
		for (ValorApresentacao valor : publica.getArray("missoes").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao missao && id.equals(missao.getString("id").orElse(""))) {
				return rotuloPorto(missao.getString("porto").orElse(""));
			}
		}
		Carta carta = localizarCarta(id);
		return carta == null ? "" : rotuloPorto(carta.detalhes().local());
	}

	private void mostrarErro(String texto) {
		mensagemErro = texto == null ? "" : texto;
		atualizarEfeitos();
		feedbackLabel.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
		feedbackLabel.setText(mensagemErro);
		notificador.erro(mensagemErro);
		revalidarRelatorio();
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	private void revalidarRelatorio() {
		if (mensagemErro.isBlank()) {
			feedbackLabel.setForeground(EstiloComercioPorto.CREME);
			if (sucesso == null) {
				feedbackLabel.setText("Rolando os dados...");
			} else if (aguardandoEscolha && !escolhaResolvida) {
				feedbackLabel.setText("Resolvendo o limite de missão por jogador...");
			} else {
				feedbackLabel.setText("Relatório pronto — confirme para voltar ao mapa.");
			}
		}
		painelRelatorio.revalidate();
		painelRelatorio.repaint();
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
		return "Relatório de missão — confirme para voltar ao mapa.";
	}

	String tituloTela() {
		String porto = portoNome == null || portoNome.isBlank() ? "?" : portoNome.toUpperCase(Locale.ROOT);
		return "PORTO DE " + porto + " - REIVINDICAR MISSÃO";
	}

	String tituloMissao() {
		return tituloMissao;
	}

	String textoGanhe() {
		return ganhe;
	}

	String textoRequisito() {
		return requisito;
	}

	String textoLugar() {
		return lugar;
	}

	String textoMissao() {
		return textoMissao;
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
		if (sucesso == null) {
			return "AGUARDANDO";
		}
		return sucesso ? "SUCESSO" : "FALHA";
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

	private static String mensagem(Exception e) {
		return e.getMessage() == null || e.getMessage().isBlank() ? e.getClass().getSimpleName()
				: e.getMessage();
	}

	private static BufferedImage fundoMapa() {
		if (!fundoMapaCarregado) {
			fundoMapaCarregado = true;
			try (InputStream entrada = TelaRelatorioMissao.class.getClassLoader()
					.getResourceAsStream(RECURSO_MAPA)) {
				if (entrada != null) {
					fundoMapa = ImageIO.read(entrada);
				}
			} catch (IOException e) {
				LOG.debug("Arte do mapa indisponível para o relatório de missão", e);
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
			String capitao = capitaoNome == null || capitaoNome.isBlank() ? ""
					: "CAPITÃO " + capitaoNome.toUpperCase(Locale.ROOT);
			if (!capitao.isBlank()) {
				g2.drawString(capitao, 24, 62);
			}
			String ladoDireito = portoNome == null || portoNome.isBlank() ? "" : "PORTO: " + portoNome;
			if (!ladoDireito.isBlank()) {
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(ladoDireito, getWidth() - 24 - fm.stringWidth(ladoDireito), 62);
			}
		} finally {
			g2.dispose();
		}
	}

	private final class PainelRelatorio extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelRelatorio() {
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
				EstiloComercioPorto.pintarPlacaTitulo(g2, w / 2, 6, "RELATÓRIO: REIVINDICAR MISSÃO", 17f);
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
				EstiloComercioPorto.textoCentralizado(g2, "CARTA DE MISSÃO:", w / 2, y);
				y += 26;
				g2.setColor(EstiloComercioPorto.TINTA);
				Font fonteTitulo = EstiloComercioPorto.fonte(Font.BOLD, 20f);
				g2.setFont(fonteTitulo);
				y = desenharCentralizadoQuebrado(g2, tituloMissao, w / 2, y, larguraTexto, 24, 2);
				y += 6;
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.2f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 22;
				y = desenharCampo(g2, "GANHE: ", ganhe, margem, y, larguraTexto, 18);
				y += 8;
				y = desenharCampo(g2, "REQ: ", requisito, margem, y, larguraTexto, 18);
				y += 8;
				y = desenharCampo(g2, "LUGAR: ", lugar, margem, y, larguraTexto, 18);
				y += 10;
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 22;
				g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
				g2.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 11.5f));
				for (String linha : quebrarTexto(g2, textoMissao, larguraTexto)) {
					if (y > h - 18) {
						break;
					}
					g2.drawString(linha, margem, y);
					y += 16;
				}
			} finally {
				g2.dispose();
			}
		}

		private int desenharCampo(Graphics2D g2, String rotulo, String valor, int x, int y, int largura,
				int alturaLinha) {
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12.5f));
			int larguraRotulo = g2.getFontMetrics().stringWidth(rotulo);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(rotulo, x, y);
			g2.setFont(EstiloComercioPorto.fonte(Font.PLAIN, 12.5f));
			List<String> linhas = quebrarTexto(g2, valor == null ? "" : valor, Math.max(40, largura - larguraRotulo));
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
			List<String> linhas = quebrarTexto(g2, texto, largura);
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
				String titulo = periciaTeste == null || periciaTeste.isBlank() ? "REIVINDICAÇÃO DIRETA"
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
					for (String linha : quebrarTexto(g2, "Sem resultado de dados para exibir.", w - 44)) {
						EstiloComercioPorto.textoCentralizado(g2, linha, w / 2, y);
						y += 18;
					}
					return;
				}
				if (sucesso == null) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.ITALIC, 13f));
					g2.setColor(new Color(0xD8C9A8));
					EstiloComercioPorto.textoCentralizado(g2, "Rolando os dados...", w / 2, h / 2);
					return;
				}
				if (dados.isEmpty()) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 13f));
					g2.setColor(new Color(0xE2D3B2));
					List<String> linhas = quebrarTexto(g2,
							"Nenhum teste era exigido por esta carta. A missão foi reivindicada diretamente.",
							w - 48);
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
				int lado = Math.min(74, disponivel / n);
				lado = Math.max(26, lado);
				int larguraTotal = n * lado + (n - 1) * espaco;
				int x = (w - larguraTotal) / 2;
				int yDado = Math.max(70, h / 2 - lado / 2 - 12);
				for (DadoUi dado : dados) {
					desenharDado(g2, x, yDado, lado, dado);
					x += lado + espaco;
				}
				int yResumo = Math.min(h - 30, yDado + lado + 56);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12.5f));
				g2.setColor(EstiloComercioPorto.CREME);
				String plural = sucessosDados == 1 ? "Sucesso" : "Sucessos";
				EstiloComercioPorto.textoCentralizado(g2,
						"Resultado: " + sucessosDados + " " + plural + " de " + totalDados
								+ " dados rolados.",
						w / 2, yResumo);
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
					case "SUCESSO" -> ">>> STATUS: SUCESSO! <<<";
					case "FALHA" -> ">>> STATUS: FALHA! <<<";
					case "ERRO" -> ">>> NÃO FOI POSSÍVEL REIVINDICAR <<<";
					default -> ">>> AGUARDANDO RESULTADO <<<";
				};
				EstiloComercioPorto.textoCentralizado(g2, banner, w / 2, 56);

				int y = 112;
				int margem = 22;
				int largura = Math.max(40, w - margem * 2);
				for (String efeito : efeitos) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12.5f));
					g2.setColor(EstiloComercioPorto.CREME);
					List<String> linhas = quebrarTexto(g2, efeito, largura - 14);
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
