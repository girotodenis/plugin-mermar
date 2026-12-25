package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JTextArea;
import javax.swing.JToolTip;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.AusenteApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.ResumoEventosPublicos;
import com.dsg.nexusmod.mermar.dominio.ZonaMapa;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Painel de informações da partida: indicadores públicos (jogador ativo,
 * rodada, ações restantes, decisão pendente), resumo público da mesa, testes de
 * perícia, histórico público e mensagens privadas. Exibe somente os dados
 * presentes nas visões pública/privada enviadas pelo servidor.
 */
final class InformacoesPanel extends JPanel implements Scrollable {

	private static final long serialVersionUID = 1L;

	private static final int ALTURA_LINHA_MESA = 24;

	private final Catalogo catalogo;
	private final JLabel titulo = new JLabel("Informações da partida");
	private final JTextArea indicadoresArea = criarArea(4);
	private final JTextArea mesaTopoArea = criarArea(1);
	private final JPanel missoesPainel = new JPanel();
	private final JTextArea mesaArea = criarArea(6);
	private final JTextArea testesArea = criarArea(4);
	private final JTextArea historicoArea = criarArea(5);
	private final JTextArea mensagensArea = criarArea(3);
	private CardSecao secaoMesa;
	private List<String> nomesMissoes = List.of();
	private Map<String, String> nomesJogadores = Map.of();
	private String meuId = "";

	InformacoesPanel() {
		this(CatalogoXml.carregar());
	}

	InformacoesPanel(Catalogo catalogo) {
		this.catalogo = catalogo == null ? CatalogoXml.carregar() : catalogo;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		PaletaInfo p = PaletaInfo.atual();
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, titulo.getFont().getSize2D() + 4f));
		titulo.setForeground(p.acento());
		titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(titulo);
		add(Box.createVerticalStrut(10));
		adicionarSecao("Indicadores", indicadoresArea);
		adicionarSecaoMesa();
		adicionarSecao("Testes de perícia", testesArea);
		adicionarSecao("Histórico público", historicoArea);
		adicionarSecao("Mensagens privadas", mensagensArea);

		limpar();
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

	private void adicionarSecao(String tituloSecao, JTextArea area) {
		JScrollPane rolagem = criarRolagem(area, Math.max(72, area.getRows() * ALTURA_LINHA_MESA + 8));
		CardSecao secao = novaSecao(tituloSecao);
		secao.add(rolagem);
		secao.setMaximumSize(new Dimension(Integer.MAX_VALUE,
				58 + Math.max(72, area.getRows() * ALTURA_LINHA_MESA + 8)));
		add(secao);
		add(Box.createVerticalStrut(8));
	}

	private void adicionarSecaoMesa() {
		missoesPainel.setLayout(new BoxLayout(missoesPainel, BoxLayout.Y_AXIS));
		missoesPainel.setOpaque(false);
		missoesPainel.setAlignmentX(Component.LEFT_ALIGNMENT);
		missoesPainel.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 2));

		JPanel conteudo = new JPanel();
		conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
		conteudo.setOpaque(false);
		conteudo.setAlignmentX(Component.LEFT_ALIGNMENT);
		conteudo.add(criarRolagem(mesaTopoArea, ALTURA_LINHA_MESA + 8));
		conteudo.add(missoesPainel);
		conteudo.add(criarRolagem(mesaArea, mesaArea.getRows() * ALTURA_LINHA_MESA + 8));

		secaoMesa = novaSecao("Mesa (pública)");
		secaoMesa.add(conteudo);
		ajustarAlturaSecaoMesa();
		add(secaoMesa);
		add(Box.createVerticalStrut(8));
	}

	private CardSecao novaSecao(String tituloSecao) {
		CardSecao secao = new CardSecao();
		secao.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel tituloSessao = new JLabel(tituloSecao.toUpperCase(Locale.ROOT));
		tituloSessao.setFont(tituloSessao.getFont().deriveFont(Font.BOLD, 11f));
		tituloSessao.setForeground(PaletaInfo.atual().acento());
		tituloSessao.setAlignmentX(Component.LEFT_ALIGNMENT);
		secao.add(tituloSessao);
		secao.add(Box.createVerticalStrut(6));
		return secao;
	}

	private static JScrollPane criarRolagem(JTextArea area, int alturaConteudo) {
		JScrollPane rolagem = new JScrollPane(area);
		rolagem.setBorder(null);
		rolagem.setOpaque(false);
		rolagem.getViewport().setOpaque(false);
		rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		rolagem.setAlignmentX(Component.LEFT_ALIGNMENT);
		rolagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, alturaConteudo));
		return rolagem;
	}

	private void ajustarAlturaSecaoMesa() {
		if (secaoMesa == null) {
			return;
		}
		int alturaTopo = ALTURA_LINHA_MESA + 8;
		int alturaMissoes = Math.max(24, missoesPainel.getPreferredSize().height);
		int alturaResto = mesaArea.getRows() * ALTURA_LINHA_MESA + 8;
		secaoMesa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58 + alturaTopo + alturaMissoes + alturaResto));
	}

	private static JTextArea criarArea(int linhas) {
		JTextArea area = new JTextArea(linhas, 26);
		area.setEditable(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setOpaque(false);
		area.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
		area.setFont(area.getFont().deriveFont(area.getFont().getSize2D()));
		area.setForeground(PaletaInfo.atual().texto());
		return area;
	}

	private static final class CardSecao extends JPanel {

		private static final long serialVersionUID = 1L;

		CardSecao() {
			super();
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = EstiloComercioPorto.preparar(g);
			EstiloComercioPorto.pintarCartaoPergaminho(g2, getWidth(), getHeight());
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private record PaletaInfo(Color cartao, Color borda, Color texto, Color acento) {

		static PaletaInfo atual() {
			return new PaletaInfo(EstiloComercioPorto.PERGAMINHO, new Color(0x8B6A32),
					EstiloComercioPorto.TINTA, new Color(0x8A6418));
		}
	}

	void atualizar(ObjetoApresentacao visaoPublica, ObjetoApresentacao visaoPrivada, ObjetoApresentacao payloadCompleto) {
		ObjetoApresentacao publica = visaoPublica == null ? ObjetoApresentacao.empty() : visaoPublica;
		ObjetoApresentacao privada = visaoPrivada == null ? ObjetoApresentacao.empty() : visaoPrivada;
		if (publica.isEmpty() && payloadCompleto != null) {
			publica = payloadCompleto.getObject("visaoPublica").orElse(ObjetoApresentacao.empty());
		}
		if (privada.isEmpty() && payloadCompleto != null) {
			privada = payloadCompleto.getObject("visaoPrivada").orElse(ObjetoApresentacao.empty());
		}
		meuId = privada.getString("jogador").orElse("");
		nomesJogadores = extrairNomesJogadores(privada, payloadCompleto);
		ResumoEventosPublicos.Nomes nomes = criarNomes(publica);
		atualizarIndicadores(publica, privada, nomes);
		atualizarMesa(publica, payloadCompleto);
		atualizarTestes(publica);
		atualizarHistorico(publica, payloadCompleto, nomes);
		atualizarMensagensPrivadas(privada);
	}

	private Map<String, String> extrairNomesJogadores(ObjetoApresentacao privada, ObjetoApresentacao payloadCompleto) {
		Map<String, String> nomes = new LinkedHashMap<>();
		ObjetoApresentacao payload = payloadCompleto == null ? ObjetoApresentacao.empty() : payloadCompleto;
		payload.getObject("preparacao").flatMap(prep -> prep.getObject("publica"))
				.flatMap(pub -> pub.getObject("capitaes")).ifPresent(capitaes -> {
					for (String id : capitaes.keys()) {
						String nome = capitaes.getObject(id).flatMap(capitao -> capitao.getString("nome"))
								.map(String::trim).orElse("");
						if (!nome.isBlank()) {
							nomes.put(id, nome);
						}
					}
				});
		payload.getObject("sala").ifPresent(sala -> {
			for (ValorApresentacao valor : sala.getArray("participantes").orElse(ListaApresentacao.empty()).values()) {
				if (valor instanceof ObjetoApresentacao participante) {
					String id = participante.getString("id").orElse("");
					String nome = participante.getString("nome").orElse("");
					if (!id.isBlank() && !nome.isBlank()) {
						nomes.put(id, nome);
					}
				}
			}
		});
		String dono = privada.getString("jogador").orElse("");
		String nomeDono = privada.getObject("recursos").flatMap(recursos -> recursos.getObject("capitao"))
				.flatMap(capitao -> capitao.getString("nome")).map(String::trim).orElse("");
		if (!dono.isBlank() && !nomeDono.isBlank()) {
			nomes.put(dono, nomeDono);
		}
		return Map.copyOf(nomes);
	}

	private ResumoEventosPublicos.Nomes criarNomes(ObjetoApresentacao publica) {
		return new ResumoEventosPublicos.Nomes() {
			@Override
			public String porto(String id) {
				return rotuloPorto(id, publica);
			}

			@Override
			public String zona(String id) {
				return rotuloZona(id, publica);
			}

			@Override
			public String npc(String id) {
				return nomeNpc(id, publica);
			}

			@Override
			public String jogador(String id) {
				return nomeJogador(id);
			}

			@Override
			public String carta(String id) {
				return nomeCarta(id);
			}

			@Override
			public Map<String, String> nomesJogadores() {
				return nomesJogadores;
			}
		};
	}

	private String nomeJogador(String id) {
		if (id == null || id.isBlank()) {
			return "";
		}
		String nome = nomesJogadores.get(id);
		return nome == null || nome.isBlank() ? "" : nome;
	}

	private String rotuloPorto(String id, ObjetoApresentacao publica) {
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

	private String rotuloZona(String id, ObjetoApresentacao publica) {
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

	private String nomeNpc(String id, ObjetoApresentacao publica) {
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

	private String nomeCarta(String id) {
		Carta carta = buscarCarta(id);
		if (carta == null) {
			return "";
		}
		if (carta.tipo() != com.dsg.nexusmod.mermar.dominio.TipoCarta.EVENTO
				&& carta.tipo() != com.dsg.nexusmod.mermar.dominio.TipoCarta.MISSAO) {
			return "";
		}
		String nome = carta.detalhes().nome();
		if (nome != null && !nome.isBlank()) {
			return nome;
		}
		String texto = carta.texto() == null ? "" : carta.texto().trim();
		if (texto.startsWith("[placeholder]")) {
			texto = texto.substring("[placeholder]".length()).trim();
		}
		return texto;
	}

	void limpar() {
		indicadoresArea.setText("Sem partida iniciada.");
		mesaTopoArea.setText("Aguardando estado público da mesa.");
		mesaArea.setText("");
		renderizarMissoes(List.of());
		testesArea.setText("Sem testes de perícia registrados.");
		historicoArea.setText("Sem ações públicas registradas.");
		mensagensArea.setText("Sem mensagens privadas.");
	}

	String textoIndicadores() {
		return indicadoresArea.getText();
	}

	String textoMesa() {
		StringBuilder texto = new StringBuilder(mesaTopoArea.getText());
		texto.append("\nMissões expostas: ")
				.append(nomesMissoes.isEmpty() ? "nenhuma" : String.join(", ", nomesMissoes));
		String resto = mesaArea.getText();
		if (resto != null && !resto.isBlank()) {
			texto.append("\n").append(resto);
		}
		return texto.toString();
	}

	List<String> nomesMissoesExpostas() {
		return nomesMissoes;
	}

	String textoHistorico() {
		return historicoArea.getText();
	}

	String textoMensagensPrivadas() {
		return mensagensArea.getText();
	}

	String textoTestesPericia() {
		return testesArea.getText();
	}

	private void atualizarIndicadores(ObjetoApresentacao publica, ObjetoApresentacao privada,
			ResumoEventosPublicos.Nomes nomes) {
		int rodada = numeroInteiro(publica, "rodada");
		String jogadorAtivo = publica.getString("jogadorAtivo").orElse("");
		String nomeAtivo = nomeJogador(jogadorAtivo);
		int acoes = numeroInteiro(publica, "acoesRestantes");
		String aguardando = publica.getString("aguardandoDecisaoDe")
				.filter(texto -> !texto.isBlank())
				.or(() -> publica.getString("aguardandoJogador"))
				.orElse("");

		StringBuilder texto = new StringBuilder();
		texto.append("Rodada: ").append(rodada)
				.append(" | Jogador ativo: ").append(nomeAtivo.isBlank() ? "—" : nomeAtivo)
				.append("\nAções restantes: ").append(acoes);
		boolean acaoPortoUtilizada = publica.getBoolean("acaoPortoUtilizada").orElse(false);
		texto.append(" | Ação de porto: ").append(acaoPortoUtilizada ? "utilizada neste turno" : "disponível");
		ObjetoApresentacao evento = publica.getObject("eventoAtual").orElse(null);
		if (evento != null && !evento.isEmpty()) {
			String eventoId = evento.getString("id").orElse("");
			String nomeEvento = nomeCarta(eventoId);
			if (nomeEvento.isBlank()) {
				nomeEvento = ResumoEventosPublicos.humanizar(evento.getString("texto").orElse(""), nomes);
			}
			texto.append("\nEvento: ").append(nomeEvento.isBlank() ? "Evento da rodada" : nomeEvento);
			if (!evento.getBoolean("efeitoConfirmado").orElse(false)) {
				texto.append(evento.getBoolean("placeholder").orElse(false)
						? " (efeito provisório aplicado)"
						: " (efeito não confirmado)");
			}
			String detalheEvento = ResumoEventosPublicos.humanizar(
					detalheResolucaoEvento(publica, eventoId), nomes);
			if (!detalheEvento.isBlank()) {
				texto.append("\n  → ").append(detalheEvento);
			}
		}
		ObjetoApresentacao capitaoPrivado = privada.getObject("recursos")
				.flatMap(recursos -> recursos.getObject("capitao"))
				.orElse(null);
		if (capitaoPrivado != null) {
			ObjetoApresentacao habilidade = capitaoPrivado.getObject("habilidade").orElse(null);
			if (habilidade != null) {
				String nomeHabilidade = capitaoPrivado.getString("habilidadeEspecial").map(String::trim)
						.orElse("");
				if (nomeHabilidade.isBlank()) {
					nomeHabilidade = habilidade.getString("codigo").orElse("");
				}
				String codigo = habilidade.getString("codigo").orElse("");
				boolean aplicavel = habilidade.getBoolean("provisoriaAplicavel").orElse(false);
				texto.append("\nHabilidade do capitão: ").append(nomeHabilidade.isBlank() ? "—" : nomeHabilidade)
						.append(aplicavel ? " (provisória aplicada)" : " (pendente)");
				String motivo = habilidade.getString("motivoPlaceholder").orElse("");
				if (!aplicavel && !motivo.isBlank()) {
					texto.append(" — ").append(motivo);
				}
			}
		}
		String motivoEncerramento = publica.getString("motivoEncerramento").orElse("");
		if (!motivoEncerramento.isBlank()) {
			texto.append("\nEncerrada: ").append(motivoEncerramento);
		}
		ObjetoApresentacao resultado = publica.getObject("resultado").orElse(null);
		if (resultado != null && !resultado.isEmpty()) {
			String condicao = resultado.getString("condicaoEncerramento")
					.filter(textoCondicao -> !textoCondicao.isBlank())
					.orElse(motivoEncerramento);
			String desempate = resultado.getString("desempate").orElse("");
			List<String> vencedores = textos(resultado.getArray("vencedores").orElse(ListaApresentacao.empty()));
			List<String> nomesVencedores = new ArrayList<>();
			for (String vencedor : vencedores) {
				String nomeVencedor = nomeJogador(vencedor);
				nomesVencedores.add(nomeVencedor.isBlank() ? "Capitão" : nomeVencedor);
			}
			texto.append("\nCondição de encerramento: ").append(condicao.isBlank() ? "—" : condicao);
			if (!desempate.isBlank()) {
				texto.append("\nDesempate utilizado: ").append(desempate);
			}
			if (!nomesVencedores.isEmpty()) {
				texto.append("\nVencedores: ").append(String.join(", ", nomesVencedores));
			}
			ListaApresentacao pontuacoes = resultado.getArray("pontuacoes").orElse(ListaApresentacao.empty());
			for (ValorApresentacao valor : pontuacoes.values()) {
				if (valor instanceof ObjetoApresentacao pontuacao) {
					String nomePontuador = nomeJogador(pontuacao.getString("jogador").orElse(""));
					texto.append("\n  ").append(nomePontuador.isBlank() ? "Capitão" : nomePontuador)
							.append(": pública ").append(numeroInteiro(pontuacao, "gloriaPublica"))
							.append(" + secretos ").append(numeroInteiro(pontuacao, "pontosSecretos"))
							.append(" = ").append(numeroInteiro(pontuacao, "pontosTotais"))
							.append(" (ouro enterrado ").append(numeroInteiro(pontuacao, "ouroEnterrado"))
							.append(")");
				}
			}
		}
		ObjetoApresentacao declaracao = publica.getObject("declaracaoVitoria").orElse(null);
		if (declaracao != null && !declaracao.isEmpty() && resultado == null) {
			String declarante = nomeJogador(declaracao.getString("jogador").orElse(""));
			texto.append("\nDeclaração de vitória: ")
					.append(declarante.isBlank() ? "Capitão" : declarante)
					.append(" — glória pública ").append(numeroInteiro(declaracao, "gloriaPublica"))
					.append(" + secretos ").append(numeroInteiro(declaracao, "pontosSecretos"))
					.append(" = ").append(numeroInteiro(declaracao, "pontosTotais"))
					.append(" (ouro enterrado revelado ").append(numeroInteiro(declaracao, "ouroEnterrado"))
					.append(", meta ").append(numeroInteiro(declaracao, "meta")).append(")");
		}
		ObjetoApresentacao combate = publica.getObject("combate").orElse(null);
		if (combate != null && !combate.isEmpty()) {
			boolean encerrado = combate.getBoolean("encerrado").orElse(false);
			String agressor = nomeJogador(combate.getString("agressor").orElse(""));
			String defensor = nomeJogador(combate.getString("defensor").orElse(""));
			texto.append("\nCombate: ").append(agressor.isBlank() ? "Capitão" : agressor)
					.append(" x ").append(defensor.isBlank() ? "Capitão" : defensor)
					.append(" | rodada ").append(numeroInteiro(combate, "rodada"))
					.append(" | ").append(combate.getString("desfecho").orElse(""))
					.append(encerrado ? " (encerrado)" : " (em andamento)");
		}
		ObjetoApresentacao decisao = privada.getObject("decisaoPendente").orElse(null);
		if (decisao != null) {
			texto.append("\nDecisão pendente: SUA — ")
					.append(decisao.getString("descricao").orElse("escolha pendente"));
			List<String> opcoes = textos(decisao.getArray("opcoes").orElse(ListaApresentacao.empty()))
					.stream().map(opcao -> {
						String nomeZona = RotulosMapa.nomeZonaDaOpcao(catalogo, opcao);
						return nomeZona.isBlank() ? opcao : nomeZona;
					}).toList();
			if (!opcoes.isEmpty()) {
				texto.append(" (opções legais: ").append(String.join(", ", opcoes)).append(")");
			}
		} else if (!aguardando.isBlank()) {
			String nomeAguardando = nomeJogador(aguardando);
			texto.append("\nDecisão pendente: aguardando ")
					.append(nomeAguardando.isBlank() ? "Capitão" : nomeAguardando);
		} else {
			texto.append("\nDecisão pendente: nenhuma");
		}
		indicadoresArea.setText(texto.toString());
	}

	private void atualizarMesa(ObjetoApresentacao publica, ObjetoApresentacao payloadCompleto) {
		ObjetoApresentacao mesa = publica.getObject("tabuleiro").orElse(publica);
		if (mesa.isEmpty() && payloadCompleto != null) {
			mesa = payloadCompleto.getObject("tabuleiro").orElse(mesa);
		}
		StringBuilder topo = new StringBuilder();
		boolean mapaPlaceholder = mesa.getBoolean("mapaPlaceholder").orElse(false);
		if (mapaPlaceholder) {
			topo.append(mesa.getString("avisoMapa").orElse("MAPA PLACEHOLDER — mapa oficial pendente"))
					.append("\n");
		}
		int zonas = mesa.getArray("zonas").map(ListaApresentacao::size).orElse(0);
		int portos = mesa.getArray("portos").map(ListaApresentacao::size).orElse(0);
		topo.append("Zonas: ").append(zonas).append(" | Portos: ").append(portos);
		mesaTopoArea.setText(topo.toString());

		atualizarMissoesExpostas(mesa);

		StringBuilder texto = new StringBuilder();
		ObjetoApresentacao gloria = mesa.getObject("trilhaGloria")
				.flatMap(trilha -> trilha.getObject("valores"))
				.orElse(null);
		if (gloria == null) {
			gloria = mesa.getObject("gloriaPublica").orElse(ObjetoApresentacao.empty());
		}
		texto.append("Glória pública: ").append(mapaValoresNomes(gloria));

		ObjetoApresentacao trilhaRecompensas = mesa.getObject("trilhaRecompensas").orElse(ObjetoApresentacao.empty());
		ObjetoApresentacao recompensas = trilhaRecompensas.getObject("porJogador").orElse(ObjetoApresentacao.empty());
		texto.append("\nRecompensas: ").append(mapaValoresNomes(recompensas));
		if (!trilhaRecompensas.isEmpty()) {
			if (trilhaRecompensas.getBoolean("placeholder").orElse(false)) {
				String motivo = trilhaRecompensas.getString("motivoPlaceholder")
						.or(() -> trilhaRecompensas.getString("aviso"))
						.orElse("fichas provisórias sem dados mínimos");
				texto.append(" | trilha pendente: ").append(motivo);
			} else {
				int fichasRecompensa = trilhaRecompensas.getArray("fichas").map(ListaApresentacao::size).orElse(0);
				texto.append(" | trilha: ").append(fichasRecompensa).append(" fichas estruturadas");
			}
		}

		int mercadores = mesa.getArray("trilhaMercadores").map(ListaApresentacao::size).orElse(0);
		int fichasNaTrilha = numeroInteiro(mesa, "fichasNaTrilhaMercadores");
		texto.append("\nMercadores: ").append(mercadores).append(" zonas (virados para baixo)")
				.append(" | na trilha: ").append(fichasNaTrilha);

		ObjetoApresentacao reservas = mesa.getObject("reservas").orElse(ObjetoApresentacao.empty());
		if (!reservas.isEmpty()) {
			texto.append("\nReservas: ").append(mapaValores(reservas));
		}

		List<String> navios = new ArrayList<>();
		publica.getArray("navios").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (valor instanceof ObjetoApresentacao navio) {
					String jogador = nomeJogador(navio.getString("jogador").orElse(""));
					if (jogador.isBlank()) {
						jogador = "Capitão";
					}
					ObjetoApresentacao posicao = navio.getObject("posicao").orElse(ObjetoApresentacao.empty());
					String local = posicao.getString("local").orElse("MAR");
					String zona = posicao.getString("zona").orElse("");
					String porto = posicao.getString("porto").orElse("");
					String lugar = porto.isBlank() ? rotuloZona(zona, publica)
							: rotuloPorto(porto, publica);
					navios.add(jogador + (lugar.isBlank() ? ""
							: ("PORTO".equalsIgnoreCase(local) ? " atracado em " : " no mar de ") + lugar));
				}
			}
		});
		if (!navios.isEmpty()) {
			texto.append("\nNavios públicos: ").append(String.join(", ", navios));
		}
		List<String> npcs = new ArrayList<>();
		publica.getArray("npcs").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (valor instanceof ObjetoApresentacao npc) {
					String id = npc.getString("id").orElse("");
					String capitao = npc.getString("capitao").orElse("");
					if (capitao.isBlank()) {
						capitao = nomeNpc(id, publica);
					}
					String embarcacao = npc.getString("embarcacaoRotulo")
							.orElse(npc.getString("embarcacao").orElse(""));
					String zona = rotuloZona(npc.getString("zona").orElse(""), publica);
					npcs.add((capitao.isBlank() ? "NPC" : capitao)
							+ (embarcacao.isBlank() ? "" : " (" + embarcacao + ")")
							+ (zona.isBlank() ? "" : " em " + zona));
				}
			}
		});
		if (!npcs.isEmpty()) {
			texto.append("\nNPCs públicos: ").append(String.join(", ", npcs));
		}
		mesaArea.setText(texto.toString());
	}

	private String mapaValoresNomes(ObjetoApresentacao objeto) {
		if (objeto.isEmpty()) {
			return "—";
		}
		List<String> partes = new ArrayList<>();
		for (String chave : objeto.keys()) {
			String nome = nomeJogador(chave);
			partes.add((nome.isBlank() ? "Capitão" : nome) + "=" + formatarValor(objeto.get(chave)));
		}
		return String.join(", ", partes);
	}

	private void atualizarMissoesExpostas(ObjetoApresentacao mesa) {
		List<MissaoExposta> missoes = new ArrayList<>();
		mesa.getArray("missoesReveladas").ifPresent(array -> {
			for (ValorApresentacao valor : array.values()) {
				if (valor instanceof ObjetoApresentacao missao) {
					String id = missao.getString("id").orElse("");
					ObjetoApresentacao detalhes = missao.getObject("detalhes").orElse(ObjetoApresentacao.empty());
					Carta carta = buscarCarta(id);
					CartasCatalogo.Dados dados = carta == null ? null : CartasCatalogo.dadoDeCarta(catalogo, carta);
					String nome = dados != null && !dados.titulo().isBlank() ? dados.titulo()
							: detalhes.getString("nome").filter(texto -> !texto.isBlank())
									.orElse(id.isBlank() ? "?" : id);
					String local = detalhes.getString("local").orElse("");
					if (local.isBlank() && carta != null) {
						local = carta.detalhes().local();
					}
					missoes.add(new MissaoExposta(id, nome, nomeZonaDoLocal(local, mesa), dados));
				}
			}
		});
		renderizarMissoes(missoes);
	}

	private void renderizarMissoes(List<MissaoExposta> missoes) {
		nomesMissoes = missoes.stream().map(MissaoExposta::rotulo).toList();
		missoesPainel.removeAll();
		JLabel rotulo = new JLabel("Missões expostas:");
		rotulo.setFont(rotulo.getFont().deriveFont(Font.BOLD, rotulo.getFont().getSize2D() - 1f));
		rotulo.setForeground(PaletaInfo.atual().texto());
		rotulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		missoesPainel.add(rotulo);
		if (missoes.isEmpty()) {
			JLabel nenhuma = new JLabel("nenhuma");
			nenhuma.setForeground(PaletaInfo.atual().texto());
			nenhuma.setAlignmentX(Component.LEFT_ALIGNMENT);
			nenhuma.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
			missoesPainel.add(nenhuma);
		} else {
			for (MissaoExposta missao : missoes) {
				JLabel item = criarRotuloMissao(missao);
				item.setAlignmentX(Component.LEFT_ALIGNMENT);
				item.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
				missoesPainel.add(item);
			}
		}
		missoesPainel.setMaximumSize(new Dimension(Integer.MAX_VALUE,
				Math.max(24, missoesPainel.getPreferredSize().height)));
		missoesPainel.revalidate();
		missoesPainel.repaint();
		ajustarAlturaSecaoMesa();
	}

	private JLabel criarRotuloMissao(MissaoExposta missao) {
		RotuloMissao rotulo = new RotuloMissao(missao.dados());
		rotulo.setText("<html><u>" + escaparHtml(missao.rotulo()) + "</u></html>");
		rotulo.setFont(rotulo.getFont().deriveFont(Font.BOLD));
		rotulo.setForeground(PaletaInfo.atual().acento());
		rotulo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		rotulo.setToolTipText(missao.rotulo());
		return rotulo;
	}

	private Carta buscarCarta(String id) {
		if (catalogo == null || id == null || id.isBlank()) {
			return null;
		}
		for (Carta carta : catalogo.cartas()) {
			if (carta.id().equalsIgnoreCase(id.trim())) {
				return carta;
			}
		}
		return null;
	}

	private String nomeZonaDoLocal(String local, ObjetoApresentacao mesa) {
		if (local == null || local.isBlank()) {
			return "";
		}
		String zonaId = "";
		for (ValorApresentacao valor : mesa.getArray("portos").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao porto && local.equalsIgnoreCase(porto.getString("id").orElse(""))) {
				zonaId = porto.getString("zona").orElse("");
				String nomeZona = nomeDaZona(mesa, zonaId);
				if (!nomeZona.isBlank()) {
					return nomeZona;
				}
				break;
			}
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().portosPorId().get(local);
			if (zona != null && !zona.nome().isBlank()) {
				return zona.nome();
			}
			ZonaMapa zonaDireta = catalogo.mapa().zona(local).orElse(null);
			if (zonaDireta != null && !zonaDireta.nome().isBlank()) {
				return zonaDireta.nome();
			}
		}
		return zonaId;
	}

	private String nomeDaZona(ObjetoApresentacao mesa, String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return "";
		}
		for (ValorApresentacao valor : mesa.getArray("zonas").orElse(ListaApresentacao.empty()).values()) {
			if (valor instanceof ObjetoApresentacao zona && zonaId.equalsIgnoreCase(zona.getString("id").orElse(""))) {
				return zona.getString("nome").orElse("");
			}
		}
		if (catalogo != null && catalogo.mapa() != null) {
			ZonaMapa zona = catalogo.mapa().zona(zonaId).orElse(null);
			if (zona != null) {
				return zona.nome();
			}
		}
		return "";
	}

	private static String escaparHtml(String texto) {
		return texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	private record MissaoExposta(String id, String nome, String zonaNome, CartasCatalogo.Dados dados) {

		String rotulo() {
			return zonaNome == null || zonaNome.isBlank() ? nome : nome + " (" + zonaNome + ")";
		}
	}

	private static final class RotuloMissao extends JLabel {

		private static final long serialVersionUID = 1L;

		private final transient CartasCatalogo.Dados dados;

		RotuloMissao(CartasCatalogo.Dados dados) {
			this.dados = dados;
		}

		@Override
		public JToolTip createToolTip() {
			if (dados == null) {
				return super.createToolTip();
			}
			return CartasCatalogoPanel.criarTooltipCarta(dados);
		}
	}

	private void atualizarTestes(ObjetoApresentacao publica) {
		ListaApresentacao testes = publica.getArray("testesPericia").orElse(ListaApresentacao.empty());
		List<String> linhas = new ArrayList<>();
		for (ValorApresentacao valor : testes.values()) {
			if (valor instanceof ObjetoApresentacao teste) {
				StringBuilder linha = new StringBuilder();
				String nomeJogadorTeste = nomeJogador(teste.getString("jogador").orElse(""));
				linha.append(nomeJogadorTeste.isBlank() ? "Capitão" : nomeJogadorTeste).append(" — ")
						.append(TelaRelatorioMissao.rotuloPericia(teste.getString("pericia").orElse("")))
						.append(": ")
						.append(numeroInteiro(teste, "quantidadeDados")).append(" dado(s)");
				ListaApresentacao modificadores = teste.getArray("modificadores").orElse(ListaApresentacao.empty());
				if (!modificadores.isEmpty()) {
					linha.append(" (mod. ").append(numeroInteiro(teste, "totalModificadores")).append(")");
				}
				linha.append(", sucessos: ").append(numeroInteiro(teste, "sucessos"))
						.append(", soma: ").append(numeroInteiro(teste, "somaNumerica"))
						.append(" → ").append(teste.getBoolean("sucesso").orElse(false) ? "SUCESSO" : "FALHA");
				linhas.add(linha.toString());
			}
		}
		testesArea.setText(linhas.isEmpty() ? "Sem testes de perícia registrados." : String.join("\n", linhas));
	}

	private static String detalheResolucaoEvento(ObjetoApresentacao publica, String eventoId) {
		if (eventoId == null || eventoId.isBlank()) {
			return "";
		}
		ListaApresentacao resolucoes = publica.getArray("eventosResolvidos").orElse(ListaApresentacao.empty());
		String detalhe = "";
		for (ValorApresentacao valor : resolucoes.values()) {
			if (valor instanceof ObjetoApresentacao resolucao
					&& eventoId.equals(resolucao.getString("evento").orElse(""))) {
				detalhe = resolucao.getString("detalhe").orElse("");
			}
		}
		return detalhe;
	}

	private void atualizarHistorico(ObjetoApresentacao publica, ObjetoApresentacao payloadCompleto,
			ResumoEventosPublicos.Nomes nomes) {
		ListaApresentacao eventos = publica.getArray("eventos").orElse(null);
		if (eventos == null && payloadCompleto != null) {
			eventos = payloadCompleto.getArray("eventos").orElse(null);
		}
		if (eventos == null) {
			eventos = ListaApresentacao.empty();
		}
		List<String> linhas = new ArrayList<>();
		for (ValorApresentacao valor : eventos.values()) {
			if (valor instanceof ObjetoApresentacao evento) {
				String jogador = nomeJogador(evento.getString("jogador").orElse(""));
				String acao = ResumoEventosPublicos.rotuloAcao(evento.getString("acao").orElse(""));
				String linha = (jogador.isBlank() ? "Capitão" : jogador) + ": " + acao;
				String detalhe = ResumoEventosPublicos.humanizar(
						evento.getString("detalhe").orElse(""), nomes);
				if (!detalhe.isBlank()) {
					linha += " — " + detalhe;
				}
				linhas.add(linha);
			}
		}
		historicoArea.setText(linhas.isEmpty() ? "Sem ações públicas registradas." : String.join("\n", linhas));
	}

	private void atualizarMensagensPrivadas(ObjetoApresentacao privada) {
		ListaApresentacao mensagens = privada.getArray("mensagensPrivadas").orElse(ListaApresentacao.empty());
		List<String> linhas = new ArrayList<>();
		for (ValorApresentacao valor : mensagens.values()) {
			if (valor instanceof ObjetoApresentacao mensagem) {
				linhas.add(mensagem.getString("texto").orElse(""));
			}
		}
		mensagensArea.setText(linhas.isEmpty() ? "Sem mensagens privadas." : String.join("\n", linhas));
	}

	private static List<String> textos(ListaApresentacao array) {
		List<String> resultado = new ArrayList<>();
		for (ValorApresentacao valor : array.values()) {
			if (valor != null && !(valor instanceof AusenteApresentacao)) {
				resultado.add(String.valueOf(valor.toJavaObject()));
			}
		}
		return resultado;
	}

	private static String mapaValores(ObjetoApresentacao objeto) {
		if (objeto.isEmpty()) {
			return "—";
		}
		List<String> partes = new ArrayList<>();
		for (String chave : objeto.keys()) {
			partes.add(chave + "=" + formatarValor(objeto.get(chave)));
		}
		return String.join(", ", partes);
	}

	private static String valorOuAusente(ObjetoApresentacao objeto, String chave) {
		ValorApresentacao valor = objeto.get(chave);
		if (valor == null || valor instanceof AusenteApresentacao) {
			return "—";
		}
		String formatado = formatarValor(valor);
		return formatado.isBlank() ? "—" : formatado;
	}

	private static String listaOuValor(ObjetoApresentacao objeto, String chave) {
		ValorApresentacao valor = objeto.get(chave);
		if (valor == null || valor instanceof AusenteApresentacao) {
			return "—";
		}
		if (valor instanceof ListaApresentacao array) {
			if (array.isEmpty()) {
				return "nenhuma";
			}
			List<String> itens = new ArrayList<>();
			for (ValorApresentacao item : array.values()) {
				if (item instanceof ObjetoApresentacao objetoItem) {
					itens.add(objetoItem.getString("id").or(() -> objetoItem.getString("texto"))
							.orElse(String.valueOf(item.toJavaObject())));
				} else {
					itens.add(formatarValor(item));
				}
			}
			return itens.size() + " (" + String.join(", ", itens) + ")";
		}
		return formatarValor(valor);
	}

	private static String formatarValor(ValorApresentacao valor) {
		if (valor == null || valor instanceof AusenteApresentacao) {
			return "—";
		}
		if (valor instanceof ObjetoApresentacao objeto) {
			return mapaValores(objeto);
		}
		if (valor instanceof ListaApresentacao array) {
			List<String> itens = new ArrayList<>();
			for (ValorApresentacao item : array.values()) {
				itens.add(formatarValor(item));
			}
			return "[" + String.join(", ", itens) + "]";
		}
		return String.valueOf(valor.toJavaObject());
	}

	private static int numeroInteiro(ObjetoApresentacao objeto, String chave) {
		return objeto.getNumber(chave).map(BigDecimal::intValue).orElse(0);
	}
}
