package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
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
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;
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
import com.dsg.nexusmod.mermar.dominio.EfeitoCarta;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.Turno;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Tela de resolução de missão (cumprir contrato ativo): mostra a carta ativa,
 * o teste de perícia exigido, o veredito e o desfecho aplicado pelo servidor.
 * O botão confirmar apenas fecha o relatório e devolve o jogador ao mapa.
 */
final class TelaResolucaoMissao extends JPanel implements Notificavel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaResolucaoMissao.class);
	private static final String RECURSO_MAPA = "mermar/arte/arte_tabuleiro.jpeg";
	private static final String TEXTO_BOTAO = "REIVINDICAR RECOMPENSAS & VOLTAR AO MAPA";
	private static volatile BufferedImage fundoMapa;
	private static volatile boolean fundoMapaCarregado;

	@FunctionalInterface
	interface Enviador {
		void enviar(EventoJogo comando) throws IOException;
	}

	private final transient Catalogo catalogo;
	private final transient Enviador enviador;
	private final transient FonteAtualizacoesPartida fonte;
	private final transient Runnable aoVoltar;
	private transient Notificador notificador = new Notificador();
	private final JLabel feedbackLabel = new JLabel("Rolando os dados...", SwingConstants.CENTER);
	private final EstiloComercioPorto.BotaoPorto botaoConfirmar = new EstiloComercioPorto.BotaoPorto(
			TEXTO_BOTAO, true);
	private final PainelResolucao painelResolucao = new PainelResolucao();

	private transient ModeloPartida payload = ModeloPartida.vazia();
	private transient ObjetoApresentacao publica = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao privada = ObjetoApresentacao.empty();
	private ObjetoApresentacao missao = ObjetoApresentacao.empty();
	private String meuId = "";
	private String capitaoNome = "";
	private String navioTipo = "";
	private String navioNome = "";
	private String ouro = "0";
	private String acoesRestantes = "0/" + Turno.ACOES_PRINCIPAIS;
	private String missaoId = "";
	private String missaoNome = "";
	private String missaoTexto = "";
	private boolean missaoPlaceholder;
	private String conclusao = "";
	private String missaoPorto = "";
	private String missaoLocalConclusao = "";
	private String missaoPericia = "";
	private String conclusaoZona = "";
	private int recompensaOuro;
	private int postosNecessarios;
	private int recompensaPorSucesso;
	private int espacosCargaMissao;
	private int ouroPorEspacoCarga;
	private String calculoRecompensa = "";
	private String destinoArmas = "";
	private String destinoJoias = "";
	private String cargaEspecialTexto = "";
	private String localId = "";
	private String localRotulo = "";
	private String requisito = "";
	private String objetivo = "";
	private List<String> recompensas = List.of();
	private String periciaTeste = "";
	private List<TelaRelatorioMissao.DadoUi> dados = List.of();
	private List<TelaRelatorioMissao.DadoUi> dadosRastrear = List.of();
	private List<TelaRelatorioMissao.DadoUi> dadosInfluencia = List.of();
	private int sucessosDados;
	private int totalDados;
	private int sucessosRastrear;
	private int totalRastrear;
	private int sucessosInfluencia;
	private int totalInfluencia;
	private List<String> modificadores = List.of();
	private boolean sequenciaTestes;
	private boolean sequenciaInterrompida;
	private String testeSequenciaFalho = "";
	private String testeSequenciaNaoRealizado = "";
	private String posicaoFinalTexto = "";
	private Boolean sucesso;
	private int ouroRecebido;
	private boolean gloriaGanha;
	private boolean cartaGloriaConcedida;
	private boolean missaoRemovidaDoTabuleiro;
	private boolean missaoMantida;
	private boolean decisaoContinuarVenda;
	private String recompensaNacao = "";
	private List<String> cargasRecebidas = List.of();
	private List<String> avisosRecompensa = List.of();
	private boolean rumorRecebido;
	private String beneficio = "";
	private int postos;
	private boolean progressoPostos;
	private boolean aguardandoCombateMissao;
	private boolean combateEmAndamento;
	private boolean descarteGloriaPendente;
	private String efeitoEncerradoTexto = "";
	private String desfechoCombateTexto = "";
	private boolean capitaoMorto;
	private List<String> efeitos = List.of("Aguardando o resultado do teste...");
	private String mensagemErro = "";
	private boolean resultadoProcessado;
	private boolean operacaoConfirmada;
	private boolean voltando;
	private boolean iniciado;
	private transient Assinatura assinatura;

	TelaResolucaoMissao(Catalogo catalogo, Enviador enviador, FonteAtualizacoesPartida fonte, Runnable aoVoltar) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.enviador = enviador;
		this.fonte = fonte;
		this.aoVoltar = aoVoltar == null ? () -> {
		} : aoVoltar;
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(72, 24, 14, 24));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 640));

		feedbackLabel.setForeground(EstiloComercioPorto.CREME);
		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		add(painelResolucao, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new BorderLayout(0, 4));
		rodape.setOpaque(false);
		rodape.add(feedbackLabel, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
		botoes.setOpaque(false);
		botaoConfirmar.setName("confirmarResolucaoMissao");
		botaoConfirmar.setToolTipText("Fecha a resolução da missão e retorna ao mapa");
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
	}

	void iniciar(ModeloPartida estadoInicial) {
		iniciar(estadoInicial, extrairMissao(estadoInicial));
	}

	void iniciar(ModeloPartida estadoInicial, ObjetoApresentacao missaoInicial) {
		if (iniciado) {
			return;
		}
		iniciado = true;
		if (missaoInicial != null && !missaoInicial.isEmpty()) {
			aplicarMissao(missaoInicial);
		}
		registrarOuvinte();
		atualizarEstado(estadoInicial);
	}

	void desativar() {
		if (assinatura != null) {
			assinatura.cancelar();
		}
		assinatura = null;
	}

	private static ObjetoApresentacao extrairMissao(ModeloPartida estado) {
		if (estado == null) {
			return ObjetoApresentacao.empty();
		}
		return estado.getObject("visaoPrivada")
				.flatMap(privada -> privada.getObject("recursos"))
				.flatMap(recursos -> recursos.getObject("missao"))
				.orElse(ObjetoApresentacao.empty());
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
				TelaResolucaoMissao.this.aoReceberResultado(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				String codigo = erro == null ? "ERRO" : erro.codigo();
				String mensagem = erro == null || erro.mensagem().isBlank() ? "Falha no comando" : erro.mensagem();
				mostrarErro(codigo + ": " + mensagem);
			}
		});
	}

	private void aplicarMissao(ObjetoApresentacao missaoJson) {
		if (missaoJson == null || missaoJson.isEmpty()) {
			return;
		}
		missao = missaoJson;
		missaoId = missaoJson.getString("id").orElse(missaoId);
		missaoNome = missaoJson.getString("nome").orElse("");
		missaoTexto = TelaRelatorioMissao.limparPlaceholder(missaoJson.getString("texto").orElse(""));
		missaoPlaceholder = missaoJson.getBoolean("placeholder").orElse(false);
		conclusao = missaoJson.getString("conclusao").orElse("");
		missaoPorto = missaoJson.getString("porto").orElse("");
		missaoLocalConclusao = missaoJson.getString("localConclusao").orElse("");
		missaoPericia = missaoJson.getString("requisitoPericia").orElse("");
		recompensaOuro = missaoJson.getNumber("recompensaOuro").map(BigDecimal::intValue).orElse(0);
		espacosCargaMissao = missaoJson.getNumber("espacosCargaMissao")
				.map(BigDecimal::intValue).orElse(espacosCargaMissao);
		ouroPorEspacoCarga = missaoJson.getNumber("ouroPorEspacoCarga")
				.map(BigDecimal::intValue).orElse(ouroPorEspacoCarga);
		cargaEspecialTexto = missaoJson.getString("cargaEspecialTexto").orElse(cargaEspecialTexto);
		calculoRecompensa = missaoJson.getString("calculoRecompensa").orElse(calculoRecompensa);
		destinoJoias = missaoJson.getString("destinoJoias").orElse(destinoJoias);
		missaoJson.getNumber("postosNecessarios")
				.ifPresent(numero -> postosNecessarios = numero.intValue());
		conclusaoZona = missaoJson.getString("conclusaoZona").orElse(conclusaoZona);
		Carta carta = localizarCarta(missaoId);
		DetalhesCarta detalhes = carta == null ? null : carta.detalhes();
		if (carta != null && (missaoTexto == null || missaoTexto.isBlank())) {
			missaoTexto = TelaRelatorioMissao.limparPlaceholder(carta.texto());
		}
		if (detalhes != null) {
			if (missaoNome.isBlank()) {
				missaoNome = detalhes.nome();
			}
			if (conclusao.isBlank() && detalhes.conclusaoMissao() != null) {
				conclusao = detalhes.conclusaoMissao().name();
			}
			if (missaoPorto.isBlank()) {
				missaoPorto = detalhes.local();
			}
			if (missaoLocalConclusao.isBlank()) {
				missaoLocalConclusao = detalhes.localConclusao();
			}
			if (missaoPericia.isBlank() && detalhes.pericia() != null) {
				missaoPericia = detalhes.pericia().name();
			}
			if (recompensaOuro <= 0) {
				recompensaOuro = detalhes.recompensaOuro();
			}
			if (postosNecessarios <= 0) {
				postosNecessarios = inteiroMeta(detalhes, "postos");
			}
			recompensaPorSucesso = inteiroMeta(detalhes, "recompensa-por-sucesso");
			if (conclusaoZona.isBlank()) {
				conclusaoZona = metadado(detalhes, "conclusao-zona");
			}
		}
		conclusao = conclusao == null ? "" : conclusao.trim().toUpperCase(Locale.ROOT);
		if (missaoNome.isBlank()) {
			missaoNome = missaoId;
		}
		if (periciaTeste.isBlank() && !missaoPericia.isBlank()) {
			periciaTeste = TelaRelatorioMissao.rotuloPericia(missaoPericia);
		}
		recalcularCamposMissao();
	}

	private void atualizarEstado(ModeloPartida payloadRecebido) {
		payload = payloadRecebido == null ? ModeloPartida.vazia() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		meuId = privada.getString("jogador").orElse(meuId);
		if (!resultadoProcessado && missao.isEmpty()) {
			aplicarMissao(extrairMissao(payload));
		}
		ObjetoApresentacao recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao capitao = recursos.getObject("capitao").orElse(ObjetoApresentacao.empty());
		capitaoNome = capitao.getString("nome").orElse(capitaoNome);
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		navioTipo = navio.getString("tipoRotulo").or(() -> navio.getString("tipo")).orElse(navioTipo);
		navioNome = navio.getString("nome").orElse(navioNome);
		ouro = recursos.getNumber("ouro")
				.map(numero -> EstiloComercioPorto.numero(numero.intValue())).orElse(ouro);
		acoesRestantes = publica.getNumber("acoesRestantes")
				.map(numero -> numero.intValue() + "/" + Turno.ACOES_PRINCIPAIS).orElse(acoesRestantes);
		atualizarLocal();
		if (resultadoProcessado && descarteGloriaPendente(privada)) {
			descarteGloriaPendente = true;
			atualizarEfeitos();
		}
		revalidar();
	}

	private void atualizarLocal() {
		ObjetoApresentacao posicao = publica.getObject("posicoes").flatMap(posicoes -> posicoes.getObject(meuId))
				.orElse(null);
		String posZona = posicao == null ? "" : posicao.getString("zona").orElse("");
		String posPorto = posicao == null ? "" : posicao.getString("porto").orElse("");
		if (posPorto.isBlank()) {
			posPorto = privada.getObject("porto").flatMap(dados -> dados.getString("porto")).orElse("");
		}
		if ("RASTREAR_NO_MAR".equals(conclusao)) {
			if (!posZona.isBlank()) {
				localId = posZona;
			} else if (!conclusaoZona.isBlank()) {
				localId = conclusaoZona;
			}
			localRotulo = rotuloZona(localId);
		} else {
			if (!posPorto.isBlank()) {
				localId = posPorto;
			} else if (!missaoLocalConclusao.isBlank()) {
				localId = missaoLocalConclusao;
			} else {
				localId = missaoPorto;
			}
			localRotulo = rotuloPorto(localId);
		}
		recalcularCamposMissao();
	}

	private void recalcularCamposMissao() {
		requisito = montarRequisito();
		String efeitoAtivo = missao.getString("efeitoAtivoTexto").orElse("").trim();
		objetivo = efeitoAtivo.isBlank() ? missaoTexto : missaoTexto + "\n\n" + efeitoAtivo;
		if (!cargaEspecialTexto.isBlank() && !objetivo.contains(cargaEspecialTexto)) {
			objetivo = objetivo + "\n\n" + cargaEspecialTexto;
		}
		recompensas = montarRecompensas();
	}

	private String montarRequisito() {
		String pericia = TelaRelatorioMissao.rotuloPericia(missaoPericia);
		String porto = rotuloPorto(missaoLocalConclusao.isBlank() ? missaoPorto : missaoLocalConclusao);
		if (porto.isBlank()) {
			porto = "?";
		}
		return switch (conclusao) {
			case "SEQUENCIA_DE_TESTES" -> "Testar Rastrear e depois Influência em " + porto
					+ " (se Rastrear falhar, Influência não ocorre)";
			case "PROGRESSO_EM_PORTOS" -> "Estabelecer " + (postosNecessarios <= 0 ? 4 : postosNecessarios)
					+ " postos e concluir em " + porto;
			case "RASTREAR_NO_MAR" -> "Rastrear no mar de "
					+ rotuloZona(conclusaoZona.isBlank() ? localId : conclusaoZona);
			case "COMBATE_TRIPULACAO" -> {
				String base = pericia.isBlank() ? "Ir a " + porto : "Ir a " + porto + " & Testar " + pericia;
				String adversario = textoAdversario();
				yield adversario.isBlank() ? base : base + " & " + adversario;
			}
			default -> {
				Carta carta = localizarCarta(missaoId);
				DetalhesCarta detalhes = carta == null ? null : carta.detalhes();
				int seguro = inteiroMeta(detalhes, "seguro-ouro");
				String base = pericia.isBlank() ? "Aportar em " + porto
						: "Ir a " + porto + " & Testar " + pericia;
				yield seguro > 0 ? base + " · Pagar seguro de " + seguro
						+ " Ouro na reivindicação (não reembolsável)" : base;
			}
		};
	}

	private String textoAdversario() {
		int tripulacao = missao.getNumber("adversarioTripulacao").map(BigDecimal::intValue).orElse(0);
		int lideranca = missao.getNumber("adversarioLideranca").map(BigDecimal::intValue).orElse(0);
		Carta carta = localizarCarta(missaoId);
		DetalhesCarta detalhes = carta == null ? null : carta.detalhes();
		if (tripulacao <= 0) {
			tripulacao = inteiroMeta(detalhes, "adversario-tripulacao");
		}
		if (lideranca <= 0) {
			lideranca = inteiroMeta(detalhes, "adversario-lideranca");
		}
		String escolhaAdversario = detalhes == null ? "" : metadado(detalhes, "adversario-escolha");
		if ("npc-naval".equalsIgnoreCase(escolhaAdversario)) {
			int rodadas = inteiroMeta(detalhes, "rodadas-interrupcao");
			String texto = "Escolher almirante adversário (NPC naval ativo)";
			if (rodadas > 0) {
				texto += "; interromper após sobreviver a " + rodadas
						+ (rodadas == 1 ? " rodada" : " rodadas");
			}
			return texto;
		}
		if (tripulacao <= 0 && lideranca <= 0) {
			return "";
		}
		List<String> atributos = new ArrayList<>();
		if (tripulacao > 0) {
			atributos.add("tripulação " + tripulacao);
		}
		if (lideranca > 0) {
			atributos.add("Liderança " + lideranca);
		}
		return "Enfrentar adversário (" + String.join(", ", atributos) + ")";
	}

	private List<String> montarRecompensas() {
		List<String> partes = new ArrayList<>();
		Carta carta = localizarCarta(missaoId);
		DetalhesCarta detalhes = carta == null ? null : carta.detalhes();
		int ouroBase = recompensaOuro > 0 ? recompensaOuro
				: (detalhes == null ? 0 : detalhes.recompensaOuro());
		if (ouroBase > 0) {
			partes.add("+" + ouroBase + (ouroBase == 1 ? " Ouro" : " Ouros")
					+ ("PROGRESSO_EM_PORTOS".equals(conclusao) ? " na conclusão" : ""));
		}
		adicionarRecompensa(partes, detalhes, "valor-por-posto", " Ouro por posto");
		adicionarRecompensa(partes, detalhes, "recompensa-por-sucesso", " Ouro por sucesso");
		adicionarRecompensa(partes, detalhes, "recompensa-por-espaco-carga", " Ouro por espaço de carga");
		if (espacosCargaMissao > 0 && ouroPorEspacoCarga > 0) {
			partes.add("Cálculo da entrega: " + espacosCargaMissao + " espaço(s) × "
					+ ouroPorEspacoCarga + " Ouro = " + (espacosCargaMissao * ouroPorEspacoCarga)
					+ " Ouro");
		}
		int cargas = inteiroMeta(detalhes, "recompensa-carga");
		if (cargas > 0) {
			partes.add(cargas + (cargas == 1 ? " Carta de Carga" : " Cartas de Carga"));
		}
		int rumores = inteiroMeta(detalhes, "recompensa-rumor");
		if (rumores > 0) {
			partes.add(rumores + (rumores == 1 ? " Rumor" : " Rumores"));
		}
		adicionarRecompensa(partes, detalhes, "recompensa-opcao-a", " Ouro (opção A)");
		adicionarRecompensa(partes, detalhes, "recompensa-opcao-b", " Ouro (opção B)");
		String nacaoOpcaoB = metadado(detalhes, "recompensa-opcao-b-nacao");
		if (!nacaoOpcaoB.isBlank()) {
			partes.add("Recompensa " + RecompensasPublicas.rotuloNacao(nacaoOpcaoB) + " (opção B)");
		}
		adicionarRecompensa(partes, detalhes, "bonus-ouro", " Ouro de bônus");
		adicionarRecompensa(partes, detalhes, "bonus-por-evento", " Ouro por evento");
		adicionarRecompensa(partes, detalhes, "bonus-por-carta",
				" Ouro por carta de madeira elegível em Old Providence");
		adicionarRecompensa(partes, detalhes, "valor-por-carta",
				" Ouro por carta elegível em Basse-Terre");
		partes.add("+1 Ponto de Glória");
		partes.add("Carta de Glória");
		return List.copyOf(partes);
	}

	private static void adicionarRecompensa(List<String> partes, DetalhesCarta detalhes, String chave,
			String sufixo) {
		int valor = inteiroMeta(detalhes, chave);
		if (valor > 0) {
			partes.add("+" + valor + sufixo);
		}
	}

	private static String metadado(DetalhesCarta detalhes, String chave) {
		String valor = detalhes == null ? null : detalhes.metadado(chave);
		return valor == null ? "" : valor.trim();
	}

	private static int inteiroMeta(DetalhesCarta detalhes, String chave) {
		String valor = metadado(detalhes, chave);
		if (valor.isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			return 0;
		}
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

	private String rotuloZona(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().porId().get(id);
			if (zona != null) {
				return zona.nome().replaceAll("\\s+", " ").trim();
			}
		}
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		for (ValorApresentacao valor : mesa.getArray("zonas").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao zona && id.equals(zona.getString("id").orElse(""))) {
				String nome = zona.getString("nome").orElse("");
				if (!nome.isBlank()) {
					return nome.replaceAll("\\s+", " ").trim();
				}
			}
		}
		return id;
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
		if (resultadoProcessado) {
			return;
		}
		if (!resultadoDaMissao(resultado)) {
			return;
		}
		String idResultado = resultado.getString("missao").orElse("");
		if (missaoId.isBlank() || idResultado.isBlank() || idResultado.equals(missaoId)) {
			processarResultado(resultado);
		}
	}

	private boolean resultadoDaMissao(ObjetoApresentacao resultado) {
		String operacao = resultado.getString("operacao").orElse("");
		boolean conclusaoPorto = AcaoPorto.ATIVIDADE_MISSAO
				.equalsIgnoreCase(resultado.getString("atividade").orElse(""))
				&& ("CONCLUIR".equalsIgnoreCase(operacao) || "PROGRESSO".equalsIgnoreCase(operacao));
		if (conclusaoPorto || "LIBERTAR_PRISIONEIRO".equalsIgnoreCase(operacao)) {
			return true;
		}
		boolean vendaMissao = Partida.ACAO_RESOLVER_DECISAO
				.equalsIgnoreCase(resultado.getString("acao").orElse(""))
				&& ("CONCLUIR_VENDA".equalsIgnoreCase(operacao)
						|| "CONTINUAR_VENDA".equalsIgnoreCase(operacao));
		if (vendaMissao) {
			return true;
		}
		boolean vendaAutomaticaMissao = AcaoPorto.ATIVIDADE_VENDER
				.equalsIgnoreCase(resultado.getString("atividade").orElse(""))
				&& resultado.getBoolean("missaoConcluida").orElse(false);
		if (vendaAutomaticaMissao) {
			return true;
		}
		boolean rastreio = Partida.ACAO_RASTREAR.equalsIgnoreCase(resultado.getString("acao").orElse(""))
				&& (resultado.getBoolean("missaoConcluida").orElse(false)
						|| resultado.getBoolean("missaoFalhada").orElse(false));
		return rastreio;
	}

	private void processarResultado(ObjetoApresentacao resultado) {
		resultadoProcessado = true;
		String operacaoResultado = resultado.getString("operacao").orElse("");
		progressoPostos = "PROGRESSO".equalsIgnoreCase(operacaoResultado);
		decisaoContinuarVenda = "CONTINUAR_VENDA".equalsIgnoreCase(operacaoResultado);
		mensagemErro = "";
		sucesso = resultado.getBoolean("sucesso").orElse(false);
		boolean escolhaAdversario = resultado.getBoolean("escolhaAdversario").orElse(false);
		if (escolhaAdversario) {
			sucesso = null;
			aguardandoCombateMissao = true;
			resultadoProcessado = false;
		} else if (resultado.getBoolean("escolhaPendente").orElse(false)
				|| resultado.getBoolean("combateEmAndamento").orElse(false)) {
			aguardandoCombateMissao = true;
			resultadoProcessado = false;
			if (resultado.getBoolean("combateEmAndamento").orElse(false)
					&& !resultado.getBoolean("missaoConcluida").orElse(false)) {
				sucesso = null;
			}
		} else {
			aguardandoCombateMissao = false;
		}
		ObjetoApresentacao missaoCarta = resultado.getObject("missaoCarta").orElse(null);
		if (missaoCarta != null && !missaoCarta.isEmpty()) {
			aplicarMissao(missaoCarta);
		}
		ObjetoApresentacao testeRastrearJson = resultado.getObject("testeRastrear").orElse(null);
		ObjetoApresentacao testeInfluenciaJson = resultado.getObject("testeInfluencia").orElse(null);
		sequenciaInterrompida = resultado.getBoolean("sequenciaInterrompida").orElse(false);
		testeSequenciaFalho = resultado.getString("testeSequenciaFalho").orElse("");
		testeSequenciaNaoRealizado = resultado.getString("testeSequenciaNaoRealizado").orElse("");
		lerPosicaoFinal(resultado);
		if (testeRastrearJson != null || testeInfluenciaJson != null) {
			sequenciaTestes = true;
			sequenciaTestes(testeRastrearJson, testeInfluenciaJson);
		} else {
			sequenciaTestes = false;
			ObjetoApresentacao teste = resultado.getObject("teste").orElse(null);
			lerTesteUnico(teste);
		}
		ouroRecebido = resultado.getNumber("ouroRecebido").map(BigDecimal::intValue).orElse(0);
		gloriaGanha = resultado.getBoolean("gloriaGanha").orElse(false);
		cartaGloriaConcedida = resultado.getBoolean("cartaGloriaConcedida").orElse(false);
		missaoRemovidaDoTabuleiro = resultado.getBoolean("missaoRemovidaDoTabuleiro").orElse(false);
		missaoMantida = resultado.getBoolean("missaoMantida").orElse(false);
		combateEmAndamento = resultado.getBoolean("combateEmAndamento").orElse(false);
		recompensaNacao = resultado.getString("recompensaNacao").orElse("");
		espacosCargaMissao = resultado.getNumber("espacosCarga")
				.map(BigDecimal::intValue).orElse(espacosCargaMissao);
		ouroPorEspacoCarga = resultado.getNumber("ouroPorEspacoCarga")
				.map(BigDecimal::intValue).orElse(ouroPorEspacoCarga);
		calculoRecompensa = resultado.getString("calculoRecompensa").orElse(calculoRecompensa);
		destinoArmas = resultado.getString("destinoArmas").orElse("");
		destinoJoias = resultado.getString("destinoJoias").orElse(destinoJoias);
		cargaEspecialTexto = resultado.getString("cargaEspecialTexto").orElse(cargaEspecialTexto);
		beneficio = resultado.getString("beneficio").orElse("");
		efeitoEncerradoTexto = resultado.getString("efeitoEncerradoTexto").orElse("");
		desfechoCombateTexto = resultado.getString("desfechoCombateTexto").orElse("");
		capitaoMorto = resultado.getBoolean("capitaoMorto").orElse(false);
		postos = resultado.getNumber("postos").map(BigDecimal::intValue).orElse(0);
		if (progressoPostos) {
			postosNecessarios = resultado.getNumber("postosNecessarios")
					.map(BigDecimal::intValue).orElse(postosNecessarios);
		}
		rumorRecebido = resultado.getObject("rumor").isPresent();
		List<String> cargas = new ArrayList<>();
		for (ValorApresentacao valor : resultado.getArray("cargasRecebidas").orElse(ListaApresentacao.empty()).values()) {
			if (valor != null) {
				String texto = String.valueOf(valor.toJavaObject());
				if (!texto.isBlank()) {
					cargas.add(texto);
				}
			}
		}
		cargasRecebidas = List.copyOf(cargas);
		List<String> avisos = new ArrayList<>();
		for (ValorApresentacao valor : resultado.getArray("avisosRecompensa")
				.orElse(ListaApresentacao.empty()).values()) {
			if (valor != null) {
				String texto = String.valueOf(valor.toJavaObject());
				if (!texto.isBlank()) {
					avisos.add(texto);
				}
			}
		}
		avisosRecompensa = List.copyOf(avisos);
		if (descarteGloriaPendente(privada)) {
			descarteGloriaPendente = true;
		}
		atualizarEfeitos();
		revalidar();
		notificador.resultadoTeste(efeitos.isEmpty()
				? (Boolean.TRUE.equals(sucesso) ? "Missão resolvida com sucesso!" : "A missão não foi concluída.")
				: efeitos.get(0), Boolean.TRUE.equals(sucesso));
	}

	private void lerTesteUnico(ObjetoApresentacao teste) {
		if (teste == null) {
			dados = List.of();
			dadosRastrear = List.of();
			dadosInfluencia = List.of();
			sucessosDados = 0;
			totalDados = 0;
			modificadores = List.of();
			return;
		}
		periciaTeste = TelaRelatorioMissao.rotuloPericia(
				teste.getString("pericia").orElse(missaoPericia));
		dados = lerDados(teste);
		sucessosDados = teste.getNumber("sucessos").map(BigDecimal::intValue).orElse(0);
		totalDados = teste.getNumber("quantidadeDados").map(BigDecimal::intValue).orElse(dados.size());
		modificadores = lerModificadores(teste);
	}

	private void lerPosicaoFinal(ObjetoApresentacao resultado) {
		String portoFinal = resultado.getString("portoFinal").orElse("");
		String zonaFinal = resultado.getString("zonaFinal").orElse("");
		String posicaoFinal = resultado.getString("posicaoFinal").orElse("");
		if ("MAR".equalsIgnoreCase(posicaoFinal)) {
			posicaoFinalTexto = "Você voltou ao mar"
					+ (zonaFinal.isBlank() ? "" : " na zona " + rotuloZona(zonaFinal));
		} else if (!portoFinal.isBlank() && "PORTO".equalsIgnoreCase(posicaoFinal)) {
			posicaoFinalTexto = "Você permanece no porto de " + rotuloPorto(portoFinal);
		} else {
			posicaoFinalTexto = "";
		}
	}

	private void sequenciaTestes(ObjetoApresentacao rastrear, ObjetoApresentacao influencia) {
		dadosRastrear = rastrear == null ? List.of() : lerDados(rastrear);
		dadosInfluencia = influencia == null ? List.of() : lerDados(influencia);
		sucessosRastrear = rastrear == null ? 0
				: rastrear.getNumber("sucessos").map(BigDecimal::intValue).orElse(0);
		totalRastrear = rastrear == null ? 0
				: rastrear.getNumber("quantidadeDados").map(BigDecimal::intValue).orElse(dadosRastrear.size());
		sucessosInfluencia = influencia == null ? 0
				: influencia.getNumber("sucessos").map(BigDecimal::intValue).orElse(0);
		totalInfluencia = influencia == null ? 0
				: influencia.getNumber("quantidadeDados").map(BigDecimal::intValue)
						.orElse(dadosInfluencia.size());
		List<TelaRelatorioMissao.DadoUi> todos = new ArrayList<>(dadosRastrear);
		todos.addAll(dadosInfluencia);
		dados = List.copyOf(todos);
		sucessosDados = sucessosRastrear + sucessosInfluencia;
		totalDados = totalRastrear + totalInfluencia;
		modificadores = List.of();
		if (rastrear != null && influencia != null) {
			periciaTeste = "Rastrear e Influência";
		} else if (rastrear != null) {
			periciaTeste = "Rastrear";
		} else if (influencia != null) {
			periciaTeste = "Influência";
		} else {
			periciaTeste = "Sequência de testes";
		}
	}

	private static List<TelaRelatorioMissao.DadoUi> lerDados(ObjetoApresentacao teste) {
		List<TelaRelatorioMissao.DadoUi> lidos = new ArrayList<>();
		for (ValorApresentacao valor : teste.getArray("dados").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao dado) {
				lidos.add(new TelaRelatorioMissao.DadoUi(dado.getString("face").orElse(""),
						dado.getBoolean("sucesso").orElse(false),
						dado.getNumber("valorNumerico").map(BigDecimal::intValue).orElse(0)));
			}
		}
		return List.copyOf(lidos);
	}

	private static List<String> lerModificadores(ObjetoApresentacao teste) {
		List<String> mods = new ArrayList<>();
		for (ValorApresentacao valor : teste.getArray("modificadores").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao mod) {
				String descricao = mod.getString("descricao").orElse("");
				int valorMod = mod.getNumber("valor").map(BigDecimal::intValue).orElse(0);
				if (!descricao.isBlank()) {
					mods.add(descricao + (valorMod == 0 ? ""
							: valorMod > 0 ? " (+" + valorMod + ")" : " (" + valorMod + ")"));
				}
			}
		}
		return List.copyOf(mods);
	}

	private static boolean descarteGloriaPendente(ObjetoApresentacao privada) {
		return privada.getObject("decisaoPendente").flatMap(decisao -> decisao.getString("id"))
				.map(id -> id.startsWith("DESCARTE_GLORIA_")).orElse(false);
	}

	private void atualizarEfeitos() {
		if (!mensagemErro.isBlank()) {
			efeitos = List.of(mensagemErro);
			return;
		}
		if (sucesso == null) {
			efeitos = List.of(aguardandoCombateMissao && !desfechoCombateTexto.isBlank()
					? desfechoCombateTexto
					: "Aguardando o resultado do teste...");
			return;
		}
		List<String> linhas = new ArrayList<>();
		if (Boolean.TRUE.equals(sucesso)) {
			linhas.add(progressoPostos ? "Posto comercial estabelecido; missão continua ativa."
					: "Missão cumprida com sucesso!");
			if (!desfechoCombateTexto.isBlank()) {
				linhas.add(desfechoCombateTexto);
			}
			if (!efeitoEncerradoTexto.isBlank()) {
				linhas.add(efeitoEncerradoTexto);
			}
			if (!posicaoFinalTexto.isBlank()) {
				linhas.add(posicaoFinalTexto);
			}
			if (ouroRecebido > 0) {
				linhas.add("+" + ouroRecebido + " Ouro adicionados ao baú!");
			}
			if (!calculoRecompensa.isBlank()) {
				linhas.add(calculoRecompensa);
			} else if (espacosCargaMissao > 0 && ouroPorEspacoCarga > 0) {
				linhas.add(espacosCargaMissao + " espaço(s) × " + ouroPorEspacoCarga + " Ouro = "
						+ (espacosCargaMissao * ouroPorEspacoCarga) + " Ouro");
			}
			if (!destinoArmas.isBlank()) {
				linhas.add(destinoArmas);
			}
			if (!destinoJoias.isBlank()) {
				linhas.add(destinoJoias);
			}
			if (recompensaPorSucesso > 0 && sucessosDados > 0) {
				linhas.add(sucessosDados + " sucesso(s) × " + recompensaPorSucesso + " Ouro = "
						+ (sucessosDados * recompensaPorSucesso) + " Ouro");
			}
			if (gloriaGanha) {
				linhas.add("+1 Ponto de Glória conquistado!");
			}
			if (gloriaGanha && cartaGloriaConcedida) {
				linhas.add("Ganhou 1 Carta de Glória (Sacada do Deck)");
			} else if (gloriaGanha) {
				linhas.add("Sem cartas de glória disponíveis no baralho.");
			}
			if (!recompensaNacao.isBlank()) {
				linhas.add("+1 Recompensa com a " + RecompensasPublicas.rotuloNacao(recompensaNacao));
			}
			if (!cargasRecebidas.isEmpty()) {
				linhas.add("Recebeu " + cargasRecebidas.size() + " carga(s): "
						+ String.join(", ", cargasRecebidas));
			}
			if (rumorRecebido) {
				linhas.add("Recebeu 1 Rumor");
			}
			for (String aviso : avisosRecompensa) {
				linhas.add(aviso);
			}
			if (EfeitoCarta.INTIMIDAR_ESTALEIRO.equals(beneficio)) {
				linhas.add("Benefício ativo: modificações por 1 ouro");
			}
			if (postos > 0) {
				int necessarios = postosNecessarios > 0 ? postosNecessarios : postos;
				linhas.add("Postos comerciais: " + postos + "/" + necessarios);
			}
			if (missaoRemovidaDoTabuleiro) {
				linhas.add("Carta de Missão removida do Tabuleiro do Jogador");
			}
			if (descarteGloriaPendente) {
				linhas.add("Descarte obrigatório de carta de glória pendente.");
			}
		} else if (combateEmAndamento) {
			linhas.add("Combate de tripulação em andamento.");
			if (!desfechoCombateTexto.isBlank()) {
				linhas.add(desfechoCombateTexto);
			}
		} else {
			linhas.add(decisaoContinuarVenda
					? "Contratador de navio: missão mantida ativa; continue vendendo."
					: (progressoPostos ? "Posto não estabelecido; missão continua ativa."
							: "Missão não concluída."));
			if (!desfechoCombateTexto.isBlank()) {
				linhas.add(desfechoCombateTexto);
			}
			if (sequenciaInterrompida) {
				linhas.add(textoSequenciaInterrompida());
			}
			if (!recompensaNacao.isBlank()) {
				linhas.add("+1 Recompensa com a " + RecompensasPublicas.rotuloNacao(recompensaNacao));
			}
			if (!destinoArmas.isBlank()) {
				linhas.add(destinoArmas);
			}
			if (!destinoJoias.isBlank()) {
				linhas.add(destinoJoias);
			}
			if (ouroRecebido <= 0 && recompensaNacao.isBlank()) {
				linhas.add("Nenhuma recompensa atribuída.");
			}
			if (missaoRemovidaDoTabuleiro) {
				linhas.add("A carta de missão foi descartada.");
			} else if (missaoMantida && !decisaoContinuarVenda) {
				linhas.add("A missão permanece no Tabuleiro do Jogador para nova tentativa.");
			}
			if (!posicaoFinalTexto.isBlank()) {
				linhas.add(posicaoFinalTexto);
			}
			if (capitaoMorto) {
				linhas.add("O capitão morreu.");
			}
		}
		efeitos = List.copyOf(linhas);
	}

	private String textoSequenciaInterrompida() {
		String falho = rotuloTeste(testeSequenciaFalho);
		String naoRealizado = rotuloTeste(testeSequenciaNaoRealizado);
		StringBuilder texto = new StringBuilder("Sequência interrompida");
		if (!falho.isBlank()) {
			texto.append(" na falha do teste de ").append(falho);
		}
		if (!naoRealizado.isBlank()) {
			texto.append("; o teste de ").append(naoRealizado).append(" não ocorreu");
		}
		return texto.append('.').toString();
	}

	private static String rotuloTeste(String pericia) {
		String rotulo = TelaRelatorioMissao.rotuloPericia(pericia);
		return rotulo == null ? "" : rotulo.trim();
	}

	private void mostrarErro(String texto) {
		mensagemErro = texto == null ? "" : texto;
		atualizarEfeitos();
		feedbackLabel.setForeground(EstiloComercioPorto.VERMELHO_ERRO);
		feedbackLabel.setText(mensagemErro);
		notificador.erro(mensagemErro);
		revalidar();
	}

	@Override
	public void definirNotificador(Notificador notificador) {
		this.notificador = notificador == null ? new Notificador() : notificador;
	}

	private void revalidar() {
		if (mensagemErro.isBlank()) {
			feedbackLabel.setForeground(EstiloComercioPorto.CREME);
			if (sucesso == null) {
				feedbackLabel.setText(aguardandoCombateMissao
						? "Aguardando a escolha do combate de tripulação..."
						: "Rolando os dados...");
			} else {
				feedbackLabel.setText("Relatório pronto — confirme para voltar ao mapa.");
			}
		}
		botaoConfirmar.setText(progressoPostos ? "VOLTAR AO MAPA" : TEXTO_BOTAO);
		painelResolucao.revalidate();
		painelResolucao.repaint();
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
		return "Resolver missão — confirme para voltar ao mapa.";
	}

	String tituloTela() {
		String local = localRotulo.isBlank() ? "?" : localRotulo.toUpperCase(Locale.ROOT);
		if ("RASTREAR_NO_MAR".equals(conclusao)) {
			return "RESOLVER MISSÃO - MAR DE " + local;
		}
		return "RESOLVER MISSÃO - PORTO DE " + local;
	}

	String tituloMissao() {
		return missaoNome;
	}

	String textoRequisito() {
		return requisito;
	}

	String textoObjetivo() {
		return objetivo;
	}

	String textoRecompensa() {
		return recompensas.isEmpty() ? "" : "• " + String.join(" • ", recompensas);
	}

	String textoLocal() {
		return localRotulo;
	}

	String textoCapitao() {
		return capitaoNome.isBlank() ? "" : "CAPITÃO " + capitaoNome.toUpperCase(Locale.ROOT);
	}

	String textoNavio() {
		if (navioTipo.isBlank() && navioNome.isBlank()) {
			return "";
		}
		StringBuilder sb = new StringBuilder("NAVIO ");
		if (!navioTipo.isBlank()) {
			sb.append(navioTipo.toUpperCase(Locale.ROOT));
		}
		if (!navioNome.isBlank()) {
			if (!navioTipo.isBlank()) {
				sb.append(' ');
			}
			sb.append('"').append(navioNome).append('"');
		}
		return sb.toString();
	}

	String textoOuro() {
		return "OURO DISPONÍVEL: " + ouro;
	}

	String textoAcoesRestantes() {
		return "AÇÕES RESTANTES: " + acoesRestantes;
	}

	String periciaTeste() {
		return periciaTeste;
	}

	List<TelaRelatorioMissao.DadoUi> dados() {
		return dados;
	}

	List<TelaRelatorioMissao.DadoUi> dadosRastrear() {
		return dadosRastrear;
	}

	List<TelaRelatorioMissao.DadoUi> dadosInfluencia() {
		return dadosInfluencia;
	}

	int sucessosDados() {
		return sucessosDados;
	}

	int totalDados() {
		return totalDados;
	}

	boolean sequenciaTestes() {
		return sequenciaTestes;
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

	boolean missaoPlaceholder() {
		return missaoPlaceholder;
	}

	private static BufferedImage fundoMapa() {
		if (!fundoMapaCarregado) {
			fundoMapaCarregado = true;
			try (InputStream entrada = TelaResolucaoMissao.class.getClassLoader()
					.getResourceAsStream(RECURSO_MAPA)) {
				if (entrada != null) {
					fundoMapa = ImageIO.read(entrada);
				}
			} catch (IOException e) {
				LOG.debug("Arte do mapa indisponível para a resolução de missão", e);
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
			String capitao = textoCapitao();
			if (!capitao.isBlank()) {
				g2.drawString(capitao, 24, 58);
			}
			String navio = textoNavio();
			if (!navio.isBlank()) {
				g2.drawString(navio, 24, 76);
			}
			String ouroTexto = textoOuro();
			String acoesTexto = textoAcoesRestantes();
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(ouroTexto, getWidth() - 24 - fm.stringWidth(ouroTexto), 58);
			g2.drawString(acoesTexto, getWidth() - 24 - fm.stringWidth(acoesTexto), 76);
		} finally {
			g2.dispose();
		}
	}

	private final class PainelResolucao extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelResolucao() {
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
				EstiloComercioPorto.pintarPlacaTitulo(g2, w / 2, 6, "RESOLUÇÃO DE MISSÃO: CUMPRINDO O CONTRATO", 17f);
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
				EstiloComercioPorto.textoCentralizado(g2, "CARTA DE MISSÃO ATIVA:", w / 2, y);
				y += 26;
				g2.setColor(EstiloComercioPorto.TINTA);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 19f));
				y = desenharCentralizadoQuebrado(g2, missaoNome, w / 2, y, larguraTexto, 23, 2);
				y += 8;
				int alturaArte = Math.min(118, Math.max(70, h / 5));
				y = desenharArteCarta(g2, margem, y, larguraTexto, alturaArte);
				y += 10;
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.2f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 22;
				y = desenharCampo(g2, "REQUISITO: ", requisito, margem, y, larguraTexto, 17);
				y += 4;
				FontMetrics fm = g2.getFontMetrics();
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12.5f));
				g2.setColor(EstiloComercioPorto.TINTA);
				String rotuloRecompensa = "RECOMPENSA: ";
				g2.drawString(rotuloRecompensa, margem, y);
				g2.setFont(EstiloComercioPorto.fonte(Font.PLAIN, 12.5f));
				y += 17;
				for (String linha : recompensas) {
					if (y > h - 20) {
						break;
					}
					g2.drawString("• " + linha, margem + 8, y);
					y += 16;
				}
				y += 4;
				g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
				g2.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 10.5f));
				if (missaoPlaceholder) {
					g2.drawString("conteúdo provisório (placeholder)", margem, y + 4);
					y += 18;
				}
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 18;
				g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11.5f));
				g2.drawString("OBJETIVO:", margem, y);
				y += 15;
				g2.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 11.5f));
				for (String linha : DesenhoRelatorio.quebrarTexto(g2, objetivo, larguraTexto)) {
					if (y > h - 16) {
						break;
					}
					g2.drawString(linha, margem, y);
					y += 15;
				}
			} finally {
				g2.dispose();
			}
		}

		private int desenharArteCarta(Graphics2D g2, int x, int y, int largura, int altura) {
			RoundRectangle2D moldura = new RoundRectangle2D.Double(x, y, largura, altura, 10, 10);
			BufferedImage arte = ArtesMermar.arteCarta("missao");
			Graphics2D ga = (Graphics2D) g2.create();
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
					desenharArteMissaoVetorial(ga, x, y, largura, altura);
				}
			} finally {
				ga.dispose();
			}
			g2.setColor(new Color(0x8A6A34));
			g2.setStroke(new BasicStroke(1.4f));
			g2.draw(moldura);
			if (resultadoProcessado && mensagemErro.isBlank()) {
				desenharSelo(g2, x + largura - 104, y + 12,
						progressoPostos ? "MISSÃO ATIVA" : Boolean.TRUE.equals(sucesso) ? "CONCLUÍDA" : "NÃO CONCLUÍDA",
						Boolean.TRUE.equals(sucesso) ? new Color(0x2E8B57) : new Color(0xA83232));
			} else if (mensagemErro.isBlank()) {
				desenharSelo(g2, x + largura - 92, y + 12, "MISSÃO ATIVA", new Color(0x8A6A34));
			}
			return y + altura;
		}

		private void desenharArteMissaoVetorial(Graphics2D ga, int x, int y, int largura, int altura) {
			RoundRectangle2D moldura = new RoundRectangle2D.Double(x, y, largura, altura, 10, 10);
			ga.setPaint(new GradientPaint(x, y, new Color(0xF6EAC9), x, y + altura, new Color(0xC9A76B)));
			ga.fill(moldura);
			double cx = x + largura / 2.0;
			double cy = y + altura / 2.0;
			ga.setColor(EstiloComercioPorto.OURO);
			ga.setStroke(new BasicStroke(3f));
			ga.draw(new RoundRectangle2D.Double(cx - 28, cy - 34, 56, 68, 6, 6));
			ga.setColor(EstiloComercioPorto.PERGAMINHO_ESCURO);
			ga.setStroke(new BasicStroke(1.4f));
			for (int i = -1; i <= 1; i++) {
				ga.draw(new java.awt.geom.Line2D.Double(cx - 16, cy + i * 12, cx + 16, cy + i * 12));
			}
			ga.setColor(new Color(0xA83232));
			ga.fill(new Ellipse2D.Double(cx + 6, cy + 16, 16, 16));
		}

		private void desenharSelo(Graphics2D g2, int x, int y, String texto, Color cor) {
			Graphics2D g = (Graphics2D) g2.create();
			try {
				int largura = Math.max(68, g.getFontMetrics(EstiloComercioPorto.fonte(Font.BOLD, 11f))
						.stringWidth(texto) + 18);
				g.rotate(Math.toRadians(-10), x + largura / 2.0, y + 11);
				RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, largura, 22, 8, 8);
				g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 205));
				g.fill(forma);
				g.setColor(EstiloComercioPorto.OURO_CLARO);
				g.setStroke(new BasicStroke(1.4f));
				g.draw(forma);
				g.setFont(EstiloComercioPorto.fonte(Font.BOLD, 11f));
				g.setColor(new Color(0xF4EAD2));
				EstiloComercioPorto.textoCentralizado(g, texto, (int) Math.round(x + largura / 2.0), y + 15);
			} finally {
				g.dispose();
			}
		}

		private int desenharCampo(Graphics2D g2, String rotulo, String valor, int x, int y, int largura,
				int alturaLinha) {
			g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12.5f));
			int larguraRotulo = g2.getFontMetrics().stringWidth(rotulo);
			g2.setColor(EstiloComercioPorto.TINTA);
			g2.drawString(rotulo, x, y);
			g2.setFont(EstiloComercioPorto.fonte(Font.PLAIN, 12.5f));
			List<String> linhas = DesenhoRelatorio.quebrarTexto(g2, valor == null ? "" : valor,
					Math.max(40, largura - larguraRotulo));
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
			List<String> linhas = DesenhoRelatorio.quebrarTexto(g2, texto, largura);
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
				String titulo = periciaTeste == null || periciaTeste.isBlank() ? "TESTE DE PERÍCIA"
						: "TESTE DE PERÍCIA: " + periciaTeste.toUpperCase(Locale.ROOT);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 15f));
				g2.setColor(EstiloComercioPorto.CREME);
				EstiloComercioPorto.textoCentralizado(g2, titulo, w / 2, 34);
				g2.setColor(EstiloComercioPorto.cor(0xE7C15B, 90));
				g2.setStroke(new BasicStroke(1f));
				g2.drawLine(22, 46, w - 22, 46);

				if (!mensagemErro.isBlank()) {
					desenharTextoCentral(g2, "Sem resultado de dados para exibir.", w, h, 12f);
					return;
				}
				if (sucesso == null) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.ITALIC, 13f));
					g2.setColor(new Color(0xD8C9A8));
					EstiloComercioPorto.textoCentralizado(g2, "Rolando os dados...", w / 2, h / 2);
					return;
				}
				if (sequenciaTestes) {
					desenharSequencia(g2, w, h);
					return;
				}
				if (dados.isEmpty()) {
					desenharTextoCentral(g2,
							"Nenhum teste era exigido por esta carta. A missão foi concluída diretamente.",
							w, h, 13f);
					return;
				}
				int n = dados.size();
				int espaco = n > 5 ? 5 : 10;
				int disponivel = Math.max(40, w - 44 - (n - 1) * espaco);
				int lado = Math.max(26, Math.min(74, disponivel / n));
				int larguraTotal = n * lado + (n - 1) * espaco;
				int x = (w - larguraTotal) / 2;
				int yDado = Math.max(70, h / 2 - lado / 2 - 60);
				for (TelaRelatorioMissao.DadoUi dado : dados) {
					DesenhoRelatorio.desenharDado(g2, x, yDado, lado, dado);
					x += lado + espaco;
				}
				int y = Math.min(h - 110, yDado + lado + 52);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12.5f));
				g2.setColor(EstiloComercioPorto.CREME);
				String plural = sucessosDados == 1 ? "Sucesso" : "Sucessos";
				EstiloComercioPorto.textoCentralizado(g2,
						"Resultado: " + sucessosDados + " " + plural + " de " + totalDados
								+ " dados rolados.",
						w / 2, y);
				g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
				g2.setColor(new Color(0xD8C9A8));
				y += 18;
				EstiloComercioPorto.textoCentralizado(g2,
						"Dificuldade: necessitava de pelo menos 1 Sucesso.", w / 2, y);
				for (String modificador : modificadores) {
					y += 17;
					if (y > h - 40) {
						break;
					}
					EstiloComercioPorto.textoCentralizado(g2, modificador, w / 2, y);
				}
				if (Boolean.TRUE.equals(sucesso)) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12.5f));
					g2.setColor(EstiloComercioPorto.VERDE_OK);
					EstiloComercioPorto.textoCentralizado(g2, "Teste superado com êxito!", w / 2,
							Math.min(h - 22, y + 24));
				} else {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12.5f));
					g2.setColor(EstiloComercioPorto.VERMELHO_ERRO);
					EstiloComercioPorto.textoCentralizado(g2, "Teste falhou.", w / 2, Math.min(h - 22, y + 24));
				}
			} finally {
				g2.dispose();
			}
		}

		private void desenharSequencia(Graphics2D g2, int w, int h) {
			int y = 74;
			if (totalRastrear > 0 || !dadosRastrear.isEmpty()) {
				y = desenharFileira(g2, w, y, "Rastrear", dadosRastrear, sucessosRastrear, totalRastrear);
				y += 18;
			}
			if (totalInfluencia > 0 || !dadosInfluencia.isEmpty()) {
				y = desenharFileira(g2, w, y, "Influência", dadosInfluencia, sucessosInfluencia,
						totalInfluencia);
				y += 8;
			}
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12.5f));
			int yTexto = Math.min(h - 22, y + 14);
			if (sequenciaInterrompida) {
				g2.setColor(EstiloComercioPorto.VERMELHO_ERRO);
				EstiloComercioPorto.textoCentralizado(g2, textoSequenciaInterrompida(), w / 2, yTexto);
			} else if (Boolean.TRUE.equals(sucesso)) {
				g2.setColor(EstiloComercioPorto.VERDE_OK);
				EstiloComercioPorto.textoCentralizado(g2, "Ambos os testes superados com êxito!", w / 2,
						yTexto);
			} else {
				g2.setColor(EstiloComercioPorto.VERMELHO_ERRO);
				EstiloComercioPorto.textoCentralizado(g2, "Sequência de testes não concluída.", w / 2,
						yTexto);
			}
		}

		private int desenharFileira(Graphics2D g2, int w, int y, String rotulo,
				List<TelaRelatorioMissao.DadoUi> fileira, int sucessos, int total) {
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
			g2.setColor(EstiloComercioPorto.OURO_CLARO);
			EstiloComercioPorto.textoCentralizado(g2, rotulo.toUpperCase(Locale.ROOT), w / 2, y);
			y += 14;
			int n = Math.max(1, fileira.size());
			int espaco = n > 5 ? 5 : 10;
			int disponivel = Math.max(40, w - 44 - (n - 1) * espaco);
			int lado = Math.max(22, Math.min(54, disponivel / n));
			int larguraTotal = fileira.size() * lado + Math.max(0, fileira.size() - 1) * espaco;
			int x = (w - larguraTotal) / 2;
			for (TelaRelatorioMissao.DadoUi dado : fileira) {
				DesenhoRelatorio.desenharDado(g2, x, y, lado, dado);
				x += lado + espaco;
			}
			y += lado + 38;
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 11.5f));
			g2.setColor(new Color(0xD8C9A8));
			String plural = sucessos == 1 ? "Sucesso" : "Sucessos";
			EstiloComercioPorto.textoCentralizado(g2,
					"Resultado: " + sucessos + " " + plural + " de " + total + " dados rolados.", w / 2, y);
			return y + 8;
		}

		private void desenharTextoCentral(Graphics2D g2, String texto, int w, int h, float tamanho) {
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, tamanho));
			g2.setColor(new Color(0xE2D3B2));
			List<String> linhas = DesenhoRelatorio.quebrarTexto(g2, texto, w - 48);
			int y = h / 2 - (linhas.size() * 18) / 2;
			for (String linha : linhas) {
				EstiloComercioPorto.textoCentralizado(g2, linha, w / 2, y);
				y += 20;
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
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 16f));
				g2.setColor(new Color(0xF4EAD2));
				String banner = switch (veredito) {
					case "SUCESSO" -> progressoPostos ? ">>> POSTO ESTABELECIDO! <<<" : ">>> MISSÃO CONCLUÍDA! <<<";
					case "FALHA" -> progressoPostos ? ">>> POSTO NÃO ESTABELECIDO <<<" : ">>> MISSÃO NÃO CONCLUÍDA! <<<";
					case "ERRO" -> ">>> NÃO FOI POSSÍVEL RESOLVER <<<";
					default -> ">>> AGUARDANDO RESULTADO <<<";
				};
				EstiloComercioPorto.textoCentralizado(g2, banner, w / 2, 56);

				int y = 112;
				if (Boolean.TRUE.equals(sucesso)) {
					int xIcone = 36;
					if (gloriaGanha) {
						EstiloComercioPorto.desenharMedalhaoGloria(g2, xIcone, y - 2, 11);
						g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
						g2.setColor(EstiloComercioPorto.OURO_CLARO);
						g2.drawString("+1 Glória", xIcone + 16, y + 2);
						xIcone += 86;
					}
					if (ouroRecebido > 0) {
						desenharMoeda(g2, xIcone, y - 2, 10);
						g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
						g2.setColor(EstiloComercioPorto.OURO_CLARO);
						g2.drawString("+" + ouroRecebido + " Ouro", xIcone + 16, y + 2);
						xIcone += 86;
					}
					if (cartaGloriaConcedida) {
						EstiloComercioPorto.desenharPergaminhoGloria(g2, xIcone, y - 2, 22);
						g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
						g2.setColor(EstiloComercioPorto.OURO_CLARO);
						g2.drawString("Carta de Glória", xIcone + 16, y + 2);
					}
					y += 32;
				}
				int margem = 22;
				int largura = Math.max(40, w - margem * 2);
				for (String efeito : efeitos) {
					g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12.5f));
					g2.setColor(EstiloComercioPorto.CREME);
					List<String> linhas = DesenhoRelatorio.quebrarTexto(g2, efeito, largura - 14);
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

		private void desenharMoeda(Graphics2D g2, int cx, int cy, int raio) {
			g2.setColor(EstiloComercioPorto.OURO);
			g2.fill(new Ellipse2D.Double(cx - raio, cy - raio, raio * 2, raio * 2));
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1.4f));
			g2.draw(new Ellipse2D.Double(cx - raio, cy - raio, raio * 2, raio * 2));
			g2.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10f));
			g2.setColor(EstiloComercioPorto.TINTA);
			EstiloComercioPorto.textoCentralizado(g2, "O", cx, cy + 4);
		}
	}
}
