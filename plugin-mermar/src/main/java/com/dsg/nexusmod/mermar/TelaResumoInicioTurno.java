package com.dsg.nexusmod.mermar;

import static com.dsg.nexusmod.mermar.DesenhoRelatorio.quebrarTexto;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Map;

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
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ResumoEventosPublicos;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.TipoNavio;
import com.dsg.nexusmod.mermar.dominio.Turno;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Resumo do início do turno (UC-10): mostra eventos da mesa, ações públicas
 * dos outros jogadores e o status do próprio navio. Apenas leitura; confirmar
 * não consome ações.
 */
final class TelaResumoInicioTurno extends JPanel {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(TelaResumoInicioTurno.class);
	private static final String RECURSO_MAPA = "mermar/arte/arte_tabuleiro.jpeg";
	private static final String TEXTO_BOTAO = "OK / VOLTAR AO TABULEIRO";
	private static final String TEXTO_SEM_MESA = "Sem alterações na mesa desde o seu último turno";
	private static final String TEXTO_SEM_ACOES = "Nenhuma ação registrada ainda";
	private static volatile BufferedImage fundoMapa;
	private static volatile boolean fundoMapaCarregado;

	private record GrupoOutro(String jogador, String capitao, String nacao, List<String> acoes) {
	}

	private final transient Catalogo catalogo;
	private final transient Runnable aoConfirmar;
	private final transient FonteAtualizacoesPartida fonte;
	private final JLabel feedbackLabel = new JLabel("Leia o resumo do turno.", SwingConstants.CENTER);
	private final EstiloComercioPorto.BotaoPorto botaoConfirmar = new EstiloComercioPorto.BotaoPorto(
			TEXTO_BOTAO, true);
	private final PainelResumo painelResumo = new PainelResumo();

	private transient ModeloPartida payload = ModeloPartida.vazia();
	private transient ObjetoApresentacao publica = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao privada = ObjetoApresentacao.empty();
	private transient ObjetoApresentacao recursos = ObjetoApresentacao.empty();
	private String meuId = "";
	private String resumoId = "";
	private String capitaoNome = "";
	private String navioTipo = "";
	private String navioNome = "";
	private String posicaoRotulo = "";
	private String ouro = "0";
	private String acoesRestantes = "0/" + Turno.ACOES_PRINCIPAIS;
	private String rodada = "0";
	private List<String> linhasMesa = List.of(TEXTO_SEM_MESA);
	private boolean mesaAtualizada;
	private List<GrupoOutro> gruposOutros = List.of();
	private List<String> linhasStatus = List.of();
	private String retornoPorto = "";
	private String retornoNavio = "";
	private boolean retornoEscolhaPendente;
	private String navioPreservadoTipo = "";
	private String navioPreservadoZona = "";
	private int navioPreservadoDano;
	private boolean navioPreservadoEscolhaPendente;
	private boolean confirmado;
	private boolean iniciado;
	private transient Assinatura assinatura;

	TelaResumoInicioTurno(Catalogo catalogo, Runnable aoConfirmar, FonteAtualizacoesPartida fonte) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		this.aoConfirmar = aoConfirmar == null ? () -> {
		} : aoConfirmar;
		this.fonte = fonte;
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(72, 24, 14, 24));
		setOpaque(true);
		setPreferredSize(new Dimension(1180, 760));
		setMinimumSize(new Dimension(980, 640));

		feedbackLabel.setForeground(EstiloComercioPorto.CREME);
		feedbackLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 12f));
		add(painelResumo, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new BorderLayout(0, 4));
		rodape.setOpaque(false);
		rodape.add(feedbackLabel, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
		botoes.setOpaque(false);
		botaoConfirmar.setName("confirmarResumoInicioTurno");
		botaoConfirmar.setToolTipText("Marca o resumo como lido e devolve o jogador ao tabuleiro");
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
		if (!iniciado) {
			iniciado = true;
			registrarOuvinte();
		}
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
		});
	}

	private void atualizarEstado(ModeloPartida payloadRecebido) {
		payload = payloadRecebido == null ? ModeloPartida.vazia() : payloadRecebido;
		publica = payload.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		privada = payload.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		recursos = privada.getObject("recursos").orElse(ObjetoApresentacao.empty());
		String jogador = privada.getString("jogador").orElse("");
		if (!jogador.isBlank()) {
			meuId = jogador;
		}
		ObjetoApresentacao resumo = privada.getObject("resumoTurno").orElse(ObjetoApresentacao.empty());
		if (!resumo.isEmpty()) {
			String id = resumo.getString("id").orElse("");
			if (!id.isBlank()) {
				resumoId = id;
			}
			lerMesa(resumo.getArray("mesa").orElse(ListaApresentacao.empty()));
			lerOutrosJogadores(resumo.getArray("outrosJogadores").orElse(ListaApresentacao.empty()));
		}
		lerRetornoSobrevivente(resumo);
		lerNavioPreservado(resumo);
		atualizarCabecalho();
		atualizarStatus();
		revalidar();
	}

	private void lerRetornoSobrevivente(ObjetoApresentacao resumo) {
		retornoPorto = "";
		retornoNavio = "";
		retornoEscolhaPendente = false;
		ObjetoApresentacao retorno = resumo.getObject("retornoPortoOrigem")
				.or(() -> privada.getObject("retornoPortoOrigem")).orElse(null);
		if (retorno == null || retorno.isEmpty()) {
			return;
		}
		String porto = retorno.getString("portoOrigem").orElse("");
		String portoNome = retorno.getString("portoOrigemNome").orElse("");
		if (!portoNome.isBlank()) {
			portoNome = portoNome.replaceAll("\\s+", " ").trim();
		} else if (!porto.isBlank()) {
			portoNome = rotuloPorto(porto);
		}
		retornoPorto = portoNome;
		String navioRotulo = retorno.getString("navioRotulo").orElse("");
		if (navioRotulo.isBlank()) {
			String navio = retorno.getString("navio").orElse("");
			if ("ESCUNA".equalsIgnoreCase(navio)) {
				navioRotulo = "Escuna";
			} else if ("CARAVELA".equalsIgnoreCase(navio)) {
				navioRotulo = "Caravela";
			} else {
				navioRotulo = navio;
			}
		}
		retornoNavio = navioRotulo;
		retornoEscolhaPendente = retorno.getBoolean("escolhaPendente").orElse(false);
	}

	private void lerNavioPreservado(ObjetoApresentacao resumo) {
		navioPreservadoTipo = "";
		navioPreservadoZona = "";
		navioPreservadoDano = 0;
		navioPreservadoEscolhaPendente = false;
		ObjetoApresentacao navio = resumo.getObject("navioPreservado")
				.or(() -> privada.getObject("navioPreservado")).orElse(null);
		if (navio == null || navio.isEmpty()) {
			return;
		}
		String rotulo = navio.getString("navioRotulo").orElse("");
		if (rotulo.isBlank()) {
			String codigo = navio.getString("navio").orElse("");
			if (!codigo.isBlank()) {
				try {
					rotulo = TipoNavio.valueOf(codigo.trim().toUpperCase(Locale.ROOT)).rotulo();
				} catch (IllegalArgumentException e) {
					rotulo = codigo;
				}
			}
		}
		navioPreservadoTipo = rotulo;
		String zona = navio.getString("zonaNome").orElse("");
		if (zona.isBlank()) {
			String zonaId = navio.getString("zona").orElse("");
			zona = zonaId.isBlank() ? "" : rotuloZona(zonaId);
		}
		navioPreservadoZona = zona;
		navioPreservadoDano = navio.getNumber("danoTotal").map(BigDecimal::intValue)
				.orElseGet(() -> somarDanos(navio.getObject("danos").orElse(ObjetoApresentacao.empty())));
		navioPreservadoEscolhaPendente = navio.getBoolean("escolhaPendente").orElse(false);
	}

	private void lerMesa(ListaApresentacao mesa) {
		List<String> linhas = new ArrayList<>();
		ResumoEventosPublicos.Nomes nomes = resolvedorNomes();
		for (ValorApresentacao valor : mesa.values()) {
			if (!(valor instanceof ObjetoApresentacao item)) {
				continue;
			}
			String tipo = item.getString("tipo").orElse("");
			String texto = ResumoEventosPublicos.humanizar(item.getString("texto").orElse(""), nomes);
			if (texto.isBlank()) {
				continue;
			}
			linhas.add(prefixoTipo(tipo) + texto);
		}
		mesaAtualizada = !linhas.isEmpty();
		linhasMesa = linhas.isEmpty() ? List.of(TEXTO_SEM_MESA) : List.copyOf(linhas);
	}

	private ResumoEventosPublicos.Nomes resolvedorNomes() {
		return new ResumoEventosPublicos.Nomes() {
			@Override
			public String porto(String id) {
				return rotuloPorto(id);
			}

			@Override
			public String zona(String id) {
				return rotuloZona(id);
			}

			@Override
			public String npc(String id) {
				return rotuloNpc(id);
			}

			@Override
			public String jogador(String id) {
				return rotuloJogador(id);
			}

			@Override
			public String carta(String id) {
				return rotuloCarta(id);
			}

			@Override
			public Map<String, String> nomesJogadores() {
				Map<String, String> nomes = new LinkedHashMap<>();
				if (!meuId.isBlank() && !capitaoNome.isBlank()) {
					nomes.put(meuId, capitaoNome);
				}
				for (GrupoOutro grupo : gruposOutros) {
					if (grupo.jogador() != null && !grupo.jogador().isBlank()
							&& grupo.capitao() != null && !grupo.capitao().isBlank()) {
						nomes.put(grupo.jogador(), grupo.capitao());
					}
				}
				return nomes;
			}
		};
	}

	private String rotuloJogador(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		if (id.equals(meuId)) {
			return capitaoNome.isBlank() ? "Capitão" : capitaoNome;
		}
		for (GrupoOutro grupo : gruposOutros) {
			if (id.equals(grupo.jogador())) {
				return grupo.capitao() == null || grupo.capitao().isBlank() ? "Capitão" : grupo.capitao();
			}
		}
		ObjetoApresentacao preparacao = payload.getObject("preparacao").orElse(ObjetoApresentacao.empty());
		String nome = preparacao.getObject("publica").flatMap(publicaPrep -> publicaPrep.getObject("capitaes"))
				.flatMap(capitaes -> capitaes.getObject(id))
				.flatMap(capitao -> capitao.getString("nome")).orElse("");
		return nome.isBlank() ? "Capitão" : nome;
	}

	private String rotuloNpc(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		for (ValorApresentacao valor : publica.getArray("npcs").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao npc && id.equalsIgnoreCase(npc.getString("id").orElse(""))) {
				String capitao = npc.getString("capitao").orElse("");
				if (!capitao.isBlank()) {
					return capitao;
				}
			}
		}
		if (catalogo != null) {
			for (Carta carta : catalogo.cartas()) {
				var entrada = carta.detalhes().evento().entradaNpc();
				if (entrada != null && id.equalsIgnoreCase(entrada.id())) {
					return entrada.capitao();
				}
			}
		}
		return id;
	}

	private String rotuloCarta(String id) {
		if (id == null || id.isBlank() || catalogo == null) {
			return "";
		}
		for (Carta carta : catalogo.cartas()) {
			if (carta.id().equalsIgnoreCase(id.trim())) {
				if (carta.tipo() != TipoCarta.EVENTO && carta.tipo() != TipoCarta.MISSAO) {
					return "";
				}
				String nome = carta.detalhes().nome();
				if (nome != null && !nome.isBlank()) {
					return nome;
				}
				return limparPlaceholder(carta.texto());
			}
		}
		return "";
	}

	private static String prefixoTipo(String tipo) {
		return switch (tipo == null ? "" : tipo) {
			case "EVENTO_ATIVO" -> "EVENTO ATIVO: ";
			case "DEMANDA" -> "TROCA DE DEMANDA: ";
			case "NPC" -> "NAVIO NPC: ";
			case "MISSAO" -> "MISSÃO: ";
			default -> "";
		};
	}

	private void lerOutrosJogadores(ListaApresentacao outros) {
		List<GrupoOutro> grupos = new ArrayList<>();
		for (ValorApresentacao valor : outros.values()) {
			if (!(valor instanceof ObjetoApresentacao grupo)) {
				continue;
			}
			String jogador = grupo.getString("jogador").orElse("");
			String capitao = grupo.getString("capitao").orElse(jogador);
			String nacao = grupo.getString("nacao").orElse("");
			List<String> acoes = new ArrayList<>();
			ResumoEventosPublicos.Nomes nomes = resolvedorNomes();
			for (ValorApresentacao acaoValor : grupo.getArray("acoes").orElse(ListaApresentacao.empty()).values()) {
				if (acaoValor instanceof ObjetoApresentacao acao) {
					String texto = ResumoEventosPublicos.humanizar(acao.getString("texto").orElse(""), nomes);
					if (!texto.isBlank()) {
						acoes.add(texto);
					}
				}
			}
			if (!acoes.isEmpty()) {
				grupos.add(new GrupoOutro(jogador, capitao, nacao, List.copyOf(acoes)));
			}
		}
		gruposOutros = List.copyOf(grupos);
	}

	private void atualizarCabecalho() {
		capitaoNome = recursos.getObject("capitao").flatMap(capitao -> capitao.getString("nome")).orElse("");
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		navioTipo = rotuloTipoNavio(navio);
		navioNome = nomeExibicaoNavio(navio);
		posicaoRotulo = posicaoAtualRotulo();
		int ouroValor = recursos.getNumber("ouro").map(BigDecimal::intValue).orElse(0);
		ouro = EstiloComercioPorto.numero(ouroValor);
		int acoes = publica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
		acoesRestantes = acoes + "/" + Turno.ACOES_PRINCIPAIS;
		int numeroRodada = publica.getNumber("rodada").map(BigDecimal::intValue).orElse(0);
		rodada = String.valueOf(numeroRodada);
	}

	private String posicaoAtualRotulo() {
		ObjetoApresentacao posicao = recursos.getObject("posicao").orElse(null);
		if (posicao == null || posicao.isEmpty()) {
			posicao = publica.getObject("posicoes")
					.flatMap(posicoes -> posicoes.getObject(meuId))
					.orElse(null);
		}
		if (posicao == null || posicao.isEmpty()) {
			return "";
		}
		String porto = posicao.getString("porto").orElse("");
		if (!porto.isBlank()) {
			return rotuloPorto(porto);
		}
		String zona = posicao.getString("zona").orElse("");
		return zona.isBlank() ? "" : rotuloZona(zona);
	}

	private static String rotuloTipoNavio(ObjetoApresentacao navio) {
		String rotulo = navio.getString("tipoRotulo").orElse("");
		if (!rotulo.isBlank()) {
			return rotulo;
		}
		String tipo = navio.getString("tipo").orElse("");
		if (tipo.isBlank()) {
			return "";
		}
		try {
			return TipoNavio.valueOf(tipo.trim().toUpperCase(Locale.ROOT)).rotulo();
		} catch (IllegalArgumentException e) {
			return "";
		}
	}

	/** Nome de exibição do navio; ids técnicos como NAVIO-J1 nunca vão para a tela. */
	private static String nomeExibicaoNavio(ObjetoApresentacao navio) {
		String id = navio.getString("id").orElse("");
		String nome = navio.getString("nome").orElse("");
		if (nome.isBlank()) {
			return "";
		}
		String limpo = nome.trim();
		if (limpo.equalsIgnoreCase(id) || limpo.toUpperCase(Locale.ROOT).startsWith("NAVIO-")) {
			return "";
		}
		return limpo;
	}

	private static String limparPlaceholder(String texto) {
		String limpo = texto == null ? "" : texto.trim();
		if (limpo.startsWith("[placeholder]")) {
			limpo = limpo.substring("[placeholder]".length()).trim();
		}
		return limpo;
	}

	private void atualizarStatus() {
		List<String> linhas = new ArrayList<>();
		ObjetoApresentacao navio = recursos.getObject("navio").orElse(ObjetoApresentacao.empty());
		String tipo = rotuloTipoNavio(navio);
		String nome = nomeExibicaoNavio(navio);
		int danos = somarDanos(recursos.getObject("danos").orElse(ObjetoApresentacao.empty()));
		String estadoCasco = danos <= 0 ? "Intacto" : "Com danos (" + danos + ")";
		StringBuilder embarcacao = new StringBuilder("Embarcação: ");
		if (!tipo.isBlank()) {
			embarcacao.append(tipo);
		}
		if (!nome.isBlank()) {
			if (!tipo.isBlank()) {
				embarcacao.append(' ');
			}
			embarcacao.append('"').append(nome).append('"');
		}
		if (tipo.isBlank() && nome.isBlank()) {
			embarcacao.append("Sem dados");
		}
		embarcacao.append(" (").append(estadoCasco);
		if (!posicaoRotulo.isBlank()) {
			embarcacao.append(" • ").append(posicaoRotulo);
		}
		embarcacao.append(')');
		linhas.add(embarcacao.toString());

		int tripulacaoAtual = recursos.getNumber("tripulacaoAtual").map(BigDecimal::intValue).orElse(0);
		int tripulacaoMax = navio.getNumber("tripulacao").map(BigDecimal::intValue).orElse(0);
		String estadoTripulacao = tripulacaoMax > 0 && tripulacaoAtual >= tripulacaoMax ? "Completa" : "Reduzida";
		linhas.add("Tripulação: " + tripulacaoAtual + " / " + tripulacaoMax + " (" + estadoTripulacao + ")");

		String carga = descreverCarga();
		linhas.add("Carga: " + (carga.isBlank() ? "Sem carga" : carga));

		linhas.add("Ouro no Baú: " + ouro);

		ObjetoApresentacao tabuleiro = publica.getObject("tabuleiro").orElse(publica);
		int gloria = tabuleiro.getObject("gloriaPublica")
				.flatMap(valores -> valores.getNumber(meuId))
				.map(BigDecimal::intValue).orElse(0);
		int meta = tabuleiro.getObject("trilhaGloria").flatMap(trilha -> trilha.getNumber("meta"))
				.map(BigDecimal::intValue).orElse(10);
		linhas.add("Pontos de Glória: " + gloria + " / " + meta);

		String retorno = linhaRetornoSobrevivente();
		if (!retorno.isBlank()) {
			linhas.add(retorno);
		}
		String navioPreservado = linhaNavioPreservado();
		if (!navioPreservado.isBlank()) {
			linhas.add(navioPreservado);
		}

		ObjetoApresentacao missao = recursos.getObject("missao").orElse(null);
		if (missao != null && !missao.isEmpty()) {
			String nomeMissao = missao.getString("nome").orElse("");
			String portoMissao = missao.getString("porto").orElse("");
			String portoNome = portoMissao.isBlank() ? "" : rotuloPorto(portoMissao);
			StringBuilder linhaMissao = new StringBuilder("Notificação: Você tem 1 Missão Ativa");
			if (!nomeMissao.isBlank()) {
				linhaMissao.append(" (").append(nomeMissao).append(')');
			}
			if (!portoNome.isBlank()) {
				linhaMissao.append(" em ").append(portoNome);
			}
			linhas.add(linhaMissao.toString());
		}
		ObjetoApresentacao rumor = recursos.getObject("rumor").orElse(null);
		if (rumor != null && !rumor.isEmpty()) {
			linhas.add("Notificação: Você tem 1 Rumor ativo");
		}
		int cartasGloria = recursos.getArray("cartasGloria").map(ListaApresentacao::size).orElse(0);
		if (cartasGloria > 0) {
			linhas.add("Notificação: " + cartasGloria + " Carta(s) de Glória na mão");
		}
		if (decisaoPendentePresente()) {
			linhas.add("Notificação: Há uma decisão pendente");
		}
		String recompensas = recompensasAtivas(tabuleiro);
		if (!recompensas.isBlank()) {
			linhas.add("Recompensas ativas: " + recompensas);
		}
		linhasStatus = List.copyOf(linhas);
	}

	private String linhaRetornoSobrevivente() {
		if (!retornoEscolhaPendente && retornoPorto.isBlank() && retornoNavio.isBlank()) {
			return "";
		}
		StringBuilder linha = new StringBuilder("Sobrevivente: ");
		if (retornoEscolhaPendente) {
			linha.append("retorno pendente");
			if (!retornoPorto.isBlank()) {
				linha.append(" no porto de origem (").append(retornoPorto).append(')');
			}
			linha.append(" — escolha escuna ou caravela");
			return linha.toString();
		}
		linha.append("retorno");
		if (!retornoPorto.isBlank()) {
			linha.append(" no porto de origem (").append(retornoPorto).append(')');
		}
		if (!retornoNavio.isBlank()) {
			linha.append(" com ").append(retornoNavio);
		}
		return linha.toString();
	}

	private String linhaNavioPreservado() {
		if (!navioPreservadoEscolhaPendente && navioPreservadoTipo.isBlank()
				&& navioPreservadoZona.isBlank()) {
			return "";
		}
		StringBuilder linha = new StringBuilder("Navio com uma história: ");
		linha.append(navioPreservadoTipo.isBlank() ? "navio" : navioPreservadoTipo).append(" preservada");
		linha.append(navioPreservadoDano <= 0 ? " (sem danos)" : " (danos: " + navioPreservadoDano + ")");
		if (!navioPreservadoZona.isBlank()) {
			linha.append(" em ").append(navioPreservadoZona);
		}
		linha.append(navioPreservadoEscolhaPendente
				? " — responda à decisão para o novo capitão iniciar com ele"
				: " — o novo capitão inicia com ele e a tripulação recuperada");
		return linha.toString();
	}

	private boolean decisaoPendentePresente() {
		ObjetoApresentacao decisao = payload.getObject("decisaoPendente").orElse(null);
		if (decisao == null || decisao.isEmpty()) {
			decisao = privada.getObject("decisaoPendente").orElse(null);
		}
		return decisao != null && !decisao.isEmpty();
	}

	private String recompensasAtivas(ObjetoApresentacao tabuleiro) {
		if (meuId.isBlank()) {
			return "";
		}
		ListaApresentacao lista = tabuleiro.getObject("trilhaRecompensas")
				.flatMap(trilha -> trilha.getObject("porJogador"))
				.flatMap(porJogador -> porJogador.getArray(meuId))
				.orElse(null);
		if (lista == null) {
			return "";
		}
		List<String> partes = new ArrayList<>();
		for (ValorApresentacao valor : lista.values()) {
			Object java = valor == null ? null : valor.toJavaObject();
			if (java != null && !String.valueOf(java).isBlank()) {
				partes.add(String.valueOf(java));
			}
		}
		return String.join(", ", partes);
	}

	private String descreverCarga() {
		ListaApresentacao carga = recursos.getArray("carga").orElse(ListaApresentacao.empty());
		Map<String, Integer> contagem = new LinkedHashMap<>();
		for (ValorApresentacao valor : carga.values()) {
			if (!(valor instanceof ObjetoApresentacao item)) {
				continue;
			}
			String mercadoria = item.getString("mercadoria").orElse("");
			if (mercadoria.isBlank()) {
				continue;
			}
			contagem.merge(mercadoria.toUpperCase(Locale.ROOT), 1, Integer::sum);
		}
		if (contagem.isEmpty()) {
			return "";
		}
		int total = 0;
		List<String> partes = new ArrayList<>();
		for (Map.Entry<String, Integer> entrada : contagem.entrySet()) {
			total += entrada.getValue();
			partes.add(entrada.getValue() + " " + plural(TokensCarga.nome(entrada.getKey()), entrada.getValue()));
		}
		return total + (total == 1 ? " Mercadoria" : " Mercadorias") + " (" + String.join(", ", partes) + ")";
	}

	private static String plural(String nome, int quantidade) {
		if (quantidade <= 1 || nome == null || nome.isBlank() || nome.endsWith("s")) {
			return nome;
		}
		if (nome.endsWith("r") || nome.endsWith("z")) {
			return nome + "es";
		}
		return nome + "s";
	}

	private static int somarDanos(ObjetoApresentacao danos) {
		int total = 0;
		for (String chave : danos.keys()) {
			total += danos.getNumber(chave).map(BigDecimal::intValue).orElse(0);
		}
		return total;
	}

	private String rotuloPorto(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().portosPorId().get(id);
			if (zona != null) {
				String nome = zona.porto().isBlank() ? zona.nome() : zona.porto();
				if (!nome.isBlank()) {
					return nome.replaceAll("\\s+", " ").trim();
				}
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
			if (zona != null && !zona.nome().isBlank()) {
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

	private void revalidar() {
		if (!confirmado) {
			feedbackLabel.setText("Resumo do turno — confirme para liberar o tabuleiro.");
		}
		painelResumo.revalidate();
		painelResumo.repaint();
		revalidate();
		repaint();
	}

	void confirmar() {
		if (confirmado) {
			return;
		}
		confirmado = true;
		desativar();
		feedbackLabel.setText("Resumo lido — bom turno!");
		aoConfirmar.run();
	}

	String statusRodape() {
		return "Resumo do turno — confirme para liberar o tabuleiro.";
	}

	String tituloTela() {
		return "RESUMO DO TURNO - INÍCIO DA SUA VEZ";
	}

	String textoCapitao() {
		return capitaoNome.isBlank() ? "" : "CAPITÃO " + capitaoNome.toUpperCase(Locale.ROOT);
	}

	String textoNavio() {
		if (navioTipo.isBlank() && navioNome.isBlank()) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		if (!navioTipo.isBlank()) {
			sb.append(navioTipo);
		}
		if (!navioNome.isBlank()) {
			if (sb.length() > 0) {
				sb.append(' ');
			}
			sb.append('"').append(navioNome).append('"');
		}
		return sb.toString();
	}

	String textoSubcabecalho() {
		StringBuilder sb = new StringBuilder();
		String capitao = textoCapitao();
		if (!capitao.isBlank()) {
			sb.append(capitao);
		}
		String navio = textoNavio();
		if (!navio.isBlank()) {
			if (sb.length() > 0) {
				sb.append(" • ");
			}
			sb.append(navio);
		}
		if (!posicaoRotulo.isBlank()) {
			sb.append(sb.length() > 0 ? " (" : "(").append(posicaoRotulo).append(')');
		}
		return sb.toString();
	}

	String textoOuro() {
		return "OURO: " + ouro;
	}

	String textoAcoesRestantes() {
		return "AÇÕES RESTANTES: " + acoesRestantes;
	}

	String textoRodada() {
		return "RODADA: " + rodada;
	}

	String textoEventosMesa() {
		return String.join("\n", linhasMesa);
	}

	String textoOutrosJogadores() {
		if (gruposOutros.isEmpty()) {
			return TEXTO_SEM_ACOES;
		}
		List<String> linhas = new ArrayList<>();
		for (GrupoOutro grupo : gruposOutros) {
			String cabecalho = grupo.capitao() == null || grupo.capitao().isBlank()
					? grupo.jogador() : grupo.capitao();
			if (grupo.nacao() != null && !grupo.nacao().isBlank()) {
				cabecalho += " (" + grupo.nacao() + ")";
			}
			linhas.add(cabecalho);
			for (String acao : grupo.acoes()) {
				linhas.add("• " + acao);
			}
		}
		return String.join("\n", linhas);
	}

	String textoStatus() {
		return String.join("\n", linhasStatus);
	}

	String textoFeedback() {
		return feedbackLabel.getText();
	}

	String resumoId() {
		return resumoId;
	}

	boolean confirmado() {
		return confirmado;
	}

	boolean mesaAtualizada() {
		return mesaAtualizada;
	}

	JButton botaoConfirmar() {
		return botaoConfirmar;
	}

	private static BufferedImage fundoMapa() {
		if (!fundoMapaCarregado) {
			fundoMapaCarregado = true;
			try (InputStream entrada = TelaResumoInicioTurno.class.getClassLoader()
					.getResourceAsStream(RECURSO_MAPA)) {
				if (entrada != null) {
					fundoMapa = ImageIO.read(entrada);
				}
			} catch (IOException e) {
				LOG.debug("Arte do mapa indisponível para o resumo do turno", e);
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
			g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 12f));
			g2.setColor(EstiloComercioPorto.CREME);
			String subcabecalho = textoSubcabecalho();
			if (!subcabecalho.isBlank()) {
				g2.drawString(subcabecalho, 24, 62);
			}
			FontMetrics fm = g2.getFontMetrics();
			String direita = textoOuro() + "    " + textoAcoesRestantes() + "    " + textoRodada();
			g2.drawString(direita, getWidth() - 24 - fm.stringWidth(direita), 62);
		} finally {
			g2.dispose();
		}
	}

	private final class PainelResumo extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelResumo() {
			setOpaque(false);
			setLayout(new GridLayout(1, 3, 14, 0));
			setBorder(BorderFactory.createEmptyBorder(52, 20, 20, 20));
			add(new PainelMesa());
			add(new PainelOutros());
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
				EstiloComercioPorto.pintarPlacaTitulo(g2, w / 2, 6,
						"O QUE ACONTECEU DESDE O SEU ÚLTIMO TURNO", 17f);
			} finally {
				g2.dispose();
			}
		}
	}

	private final class PainelMesa extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelMesa() {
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
				int largura = Math.max(40, w - margem * 2);
				int y = 34;
				g2.setColor(EstiloComercioPorto.TINTA);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
				EstiloComercioPorto.textoCentralizado(g2, "EVENTOS DA MESA & TABULEIRO", w / 2, y);
				y += 14;
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.2f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 24;
				desenharLista(g2, linhasMesa, margem, y, largura, h - 70, mesaAtualizada);
				String selo = mesaAtualizada ? "MESA ATUALIZADA" : "SEM ALTERAÇÕES";
				desenharSelo(g2, w - margem - larguraSelo(g2, selo) / 2, h - 30, selo,
						mesaAtualizada ? new Color(0x9B2C20) : new Color(0x6E5233));
			} finally {
				g2.dispose();
			}
		}
	}

	private final class PainelOutros extends JPanel {

		private static final long serialVersionUID = 1L;

		PainelOutros() {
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
				int largura = Math.max(40, w - margem * 2);
				int y = 34;
				g2.setColor(EstiloComercioPorto.TINTA);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
				EstiloComercioPorto.textoCentralizado(g2, "AÇÕES DOS OUTROS JOGADORES", w / 2, y);
				y += 14;
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.2f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 24;
				if (gruposOutros.isEmpty()) {
					g2.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 12.5f));
					g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
					for (String linha : quebrarTexto(g2, TEXTO_SEM_ACOES, largura)) {
						g2.drawString(linha, margem, y);
						y += 17;
					}
					return;
				}
				int restantes = 0;
				for (int i = 0; i < gruposOutros.size(); i++) {
					GrupoOutro grupo = gruposOutros.get(i);
					if (y > h - 70) {
						for (int j = i; j < gruposOutros.size(); j++) {
							restantes += gruposOutros.get(j).acoes().size();
						}
						break;
					}
					int tamanhoRetrato = 34;
					EstiloComercioPorto.desenharRetrato(g2, catalogo, grupo.jogador(), grupo.capitao(),
							grupo.nacao(), margem, y - 8, tamanhoRetrato);
					g2.setColor(EstiloComercioPorto.TINTA);
					g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12.5f));
					String cabecalho = grupo.capitao() == null || grupo.capitao().isBlank()
							? grupo.jogador() : grupo.capitao();
					g2.drawString(EstiloComercioPorto.textoQueCabe(g2, cabecalho, g2.getFont(),
							largura - tamanhoRetrato - 10), margem + tamanhoRetrato + 8, y + 4);
					if (grupo.nacao() != null && !grupo.nacao().isBlank()) {
						g2.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10.5f));
						g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
						g2.drawString(grupo.nacao(), margem + tamanhoRetrato + 8, y + 20);
					}
					y += 30;
					g2.setFont(EstiloComercioPorto.fonte(Font.PLAIN, 12f));
					g2.setColor(EstiloComercioPorto.TINTA);
					for (String acao : grupo.acoes()) {
						if (y > h - 48) {
							restantes++;
							continue;
						}
						List<String> linhas = quebrarTexto(g2, acao, largura - 14);
						for (int j = 0; j < linhas.size(); j++) {
							if (y > h - 48) {
								restantes++;
								break;
							}
							if (j == 0) {
								g2.drawString("•", margem + 4, y);
							}
							g2.drawString(linhas.get(j), margem + 16, y);
							y += 16;
						}
					}
					y += 8;
				}
				if (restantes > 0) {
					g2.setFont(EstiloComercioPorto.fonte(Font.ITALIC, 11.5f));
					g2.setColor(EstiloComercioPorto.TINTA_SUAVE);
					g2.drawString("… e mais " + restantes + " ação(ões)", margem, Math.min(y, h - 24));
				}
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
				EstiloComercioPorto.pintarCartaoPergaminho(g2, w, h);
				int margem = 18;
				int largura = Math.max(40, w - margem * 2);
				int y = 34;
				g2.setColor(EstiloComercioPorto.TINTA);
				g2.setFont(EstiloComercioPorto.fonte(Font.BOLD, 14f));
				EstiloComercioPorto.textoCentralizado(g2, "STATUS DA SUA EMBARCAÇÃO", w / 2, y);
				y += 14;
				g2.setColor(new Color(0x8A6A34));
				g2.setStroke(new BasicStroke(1.2f));
				g2.drawLine(margem + 8, y, w - margem - 8, y);
				y += 24;
				int yFinal = desenharLista(g2, linhasStatus, margem, y, largura, h - 90, true);
				int centroX = w - margem - 34;
				int centroY = Math.max(yFinal + 26, h - 54);
				if (centroY + 30 < h) {
					g2.setColor(EstiloComercioPorto.cor(0xEAD9B0, 255));
					g2.fill(new Ellipse2D.Double(centroX - 26, centroY - 26, 52, 52));
					g2.setColor(EstiloComercioPorto.OURO_ESCURO);
					g2.setStroke(new BasicStroke(2f));
					g2.draw(new Ellipse2D.Double(centroX - 26, centroY - 26, 52, 52));
					EstiloComercioPorto.desenharAncora(g2, centroX, centroY, 22);
				}
			} finally {
				g2.dispose();
			}
		}
	}

	private static int desenharLista(Graphics2D g2, List<String> linhas, int x, int y, int largura,
			int limiteY, boolean comMarcadores) {
		int atual = y;
		for (String linha : linhas) {
			if (linha == null || linha.isBlank()) {
				continue;
			}
			boolean vazia = linha.startsWith("Sem alterações") || linha.startsWith("Nenhuma ação");
			g2.setFont(EstiloComercioPorto.fonte(vazia ? Font.ITALIC : Font.PLAIN, 12f));
			g2.setColor(vazia ? EstiloComercioPorto.TINTA_SUAVE : EstiloComercioPorto.TINTA);
			List<String> quebradas = quebrarTexto(g2, linha, largura - 16);
			for (int i = 0; i < quebradas.size(); i++) {
				if (atual > limiteY) {
					return atual;
				}
				if (i == 0 && comMarcadores && !vazia) {
					g2.drawString("•", x, atual);
				}
				g2.drawString(quebradas.get(i), x + (vazia ? 0 : 14), atual);
				atual += 16;
			}
			atual += 8;
		}
		return atual;
	}

	private static int larguraSelo(Graphics2D g2, String texto) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			g.setFont(EstiloComercioPorto.fonte(Font.BOLD, 10.5f));
			return Math.max(70, g.getFontMetrics().stringWidth(texto) + 22);
		} finally {
			g.dispose();
		}
	}

	private static void desenharSelo(Graphics2D g2, int centroX, int centroY, String texto, Color cor) {
		Graphics2D g = (Graphics2D) g2.create();
		try {
			g.setFont(EstiloComercioPorto.fonte(Font.BOLD, 10.5f));
			FontMetrics fm = g.getFontMetrics();
			int largura = larguraSelo(g2, texto);
			int altura = 28;
			int x = centroX - largura / 2;
			int y = centroY - altura / 2;
			RoundRectangle2D forma = new RoundRectangle2D.Double(x, y, largura, altura, 18, 18);
			g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 40));
			g.fill(forma);
			g.setColor(cor);
			g.setStroke(new BasicStroke(2f));
			g.draw(forma);
			g.setColor(cor);
			int tx = centroX - fm.stringWidth(texto) / 2;
			int ty = y + (altura - fm.getHeight()) / 2 + fm.getAscent();
			g.drawString(texto, tx, ty);
		} finally {
			g.dispose();
		}
	}
}
