package com.dsg.nexusmod.mermar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.dsg.nexusmod.mermar.apresentacao.ListaApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloSala;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ValorApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.Carta;
import com.dsg.nexusmod.mermar.dominio.TipoCarta;
import com.dsg.nexusmod.mermar.dominio.Turno;

/**
 * Cabeçalho do Mermar com indicador de vez, evento e rodada, missões e portos.
 * Permanece oculto quando não há partida ativa.
 */
final class MermarCabecalhoPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	static final Color COR_SUA_VEZ = EstiloComercioPorto.VERDE_OK;
	static final Color COR_AGUARDE = EstiloComercioPorto.OURO;
	static final Color COR_SUCESSO = EstiloComercioPorto.VERDE_OK;
	static final Color COR_FRACASSO = EstiloComercioPorto.VERMELHO_ERRO;
	static final Color COR_FUNDO_GUERRA = new Color(0x8B2525);
	static final Color COR_FUNDO_PAZ = new Color(0x123B74);
	static final Color COR_TEXTO_PAZ = new Color(0xF0D48A);

	private static final int TAMANHO_ICONE_PORTO = 36;

	/** Ação de reconexão injetada no painel; permite testar sem sessão de rede real. */
	interface Reconexao {

		boolean disponivel();

		void reconectar() throws IOException;
	}

	private final MermarEstadoJogo estado;
	private final Reconexao reconexao;
	private final JLabel statusLabel = new JLabel();
	private final JLabel acoesLabel = new JLabel();
	private final JLabel resultadoLabel = new JLabel();
	private final JPanel acoesPainel = new JPanel();
	private final CartasCatalogoPanel.RotuloCarta eventoLabel = new CartasCatalogoPanel.RotuloCarta();
	private final JLabel rodadaLabel = new JLabel();
	private final JPanel missoesPainel = new JPanel();
	private final JPanel portosPainel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
	private final JLabel conexaoLabel = new JLabel();
	private final JButton reconectarButton = new EstiloComercioPorto.BotaoPorto("Reconectar", true, false, 10f);
	private final JPanel conexaoSecao;
	private final java.util.concurrent.atomic.AtomicBoolean tentativaEmAndamento =
			new java.util.concurrent.atomic.AtomicBoolean();
	private transient Assinatura assinatura;
	private boolean desconectado;
	private boolean falhaAtiva;
	private boolean autoTentativaJaFeita;

	MermarCabecalhoPanel(MermarEstadoJogo estado) {
		this(estado, reconexaoPadrao(estado));
	}

	MermarCabecalhoPanel(MermarEstadoJogo estado, Reconexao reconexao) {
		super();
		this.estado = estado;
		this.reconexao = reconexao == null ? reconexaoPadrao(estado) : reconexao;
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(1, 12, 1, 14));
		statusLabel.setFont(EstiloComercioPorto.fonte(Font.BOLD, 12.5f));
		statusLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		acoesLabel.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10f));
		acoesLabel.setForeground(EstiloComercioPorto.CREME);
		resultadoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
		resultadoLabel.setForeground(EstiloComercioPorto.CREME);
		resultadoLabel.setVisible(false);
		eventoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
		eventoLabel.setForeground(EstiloComercioPorto.CREME);
		rodadaLabel.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 9.5f));
		rodadaLabel.setForeground(EstiloComercioPorto.OURO_CLARO);
		acoesPainel.setLayout(new BoxLayout(acoesPainel, BoxLayout.X_AXIS));
		acoesPainel.setOpaque(false);
		acoesPainel.add(acoesLabel);
		acoesPainel.add(Box.createHorizontalStrut(10));
		acoesPainel.add(resultadoLabel);
		missoesPainel.setLayout(new BoxLayout(missoesPainel, BoxLayout.X_AXIS));
		missoesPainel.setOpaque(false);
		portosPainel.setOpaque(false);
		portosPainel.setBorder(BorderFactory.createEmptyBorder(3, 4, 3, 4));
		conexaoLabel.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 10.5f));
		conexaoLabel.setForeground(COR_FRACASSO);
		reconectarButton.addActionListener(evento -> reconectarManualmente());
		JPanel conexaoLinha = new JPanel();
		conexaoLinha.setLayout(new BoxLayout(conexaoLinha, BoxLayout.X_AXIS));
		conexaoLinha.setOpaque(false);
		conexaoLinha.add(conexaoLabel);
		conexaoLinha.add(Box.createHorizontalStrut(8));
		conexaoLinha.add(reconectarButton);
		conexaoSecao = criarSecao("REDE", true, conexaoLinha, null);
		conexaoSecao.setVisible(false);
		add(criarSecao("VEZ", false, statusLabel, acoesPainel));
		add(criarSecao("EVENTO", true, eventoLabel, rodadaLabel));
		add(criarSecao("MISSÕES", true, missoesPainel, null));
		add(criarSecao("PORTOS", true, portosPainel, null));
		add(conexaoSecao);
		iniciarOuvinte();
		atualizar();
	}

	private static Reconexao reconexaoPadrao(MermarEstadoJogo estado) {
		return new Reconexao() {
			@Override
			public boolean disponivel() {
				ControladorSala sala = estado.controladorSala();
				String id = sala.meuId();
				return id != null && !id.isBlank() && !sala.clienteFechado();
			}

			@Override
			public void reconectar() throws IOException {
				estado.controladorSala().reconectar();
			}
		};
	}

	private OuvinteTelaPartida criarOuvinte() {
		return new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				atualizar();
			}

			@Override
			public void aoAtualizarSala(ModeloSala sala) {
				atualizar();
			}

			@Override
			public void aoMudarConexao(EstadoConexao conexao, String detalhe) {
				tratarConexao(conexao, detalhe);
			}
		};
	}

	private void tratarConexao(EstadoConexao conexao, String detalhe) {
		EstadoConexao atual = conexao == null ? EstadoConexao.DESCONECTADO : conexao;
		switch (atual) {
		case CONECTANDO -> {
			falhaAtiva = false;
			autoTentativaJaFeita = false;
			tentativaEmAndamento.set(false);
			desconectado = false;
			conexaoSecao.setVisible(false);
			atualizar();
		}
		case RECONECTANDO -> {
			desconectado = true;
			conexaoSecao.setVisible(true);
			atualizarSecaoConexao("Reconectando...", false);
		}
		case CONECTADO -> {
			tentativaEmAndamento.set(false);
			boolean restabelecida = falhaAtiva;
			falhaAtiva = false;
			autoTentativaJaFeita = false;
			desconectado = false;
			conexaoSecao.setVisible(false);
			if (restabelecida) {
				estado.notificador().sucesso("Conexão de rede restabelecida.");
			}
			atualizar();
		}
		case DESCONECTADO, ERRO -> tratarFalhaConexao(detalhe);
		}
	}

	private void tratarFalhaConexao(String detalhe) {
		desconectado = true;
		if (!reconexao.disponivel()) {
			falhaAtiva = false;
			autoTentativaJaFeita = false;
			tentativaEmAndamento.set(false);
			conexaoSecao.setVisible(false);
			setVisible(false);
			return;
		}
		boolean novaFalha = !falhaAtiva;
		falhaAtiva = true;
		conexaoSecao.setVisible(true);
		if (novaFalha) {
			estado.notificador().erro(mensagemFalha(detalhe));
			if (!autoTentativaJaFeita) {
				autoTentativaJaFeita = true;
				iniciarReconexao();
				return;
			}
		}
		if (!tentativaEmAndamento.get()) {
			atualizarSecaoConexao("Sem conexão: " + textoDetalhe(detalhe), true);
		} else {
			atualizar();
		}
	}

	private void reconectarManualmente() {
		if (tentativaEmAndamento.get()) {
			return;
		}
		autoTentativaJaFeita = true;
		iniciarReconexao();
	}

	private void iniciarReconexao() {
		if (!tentativaEmAndamento.compareAndSet(false, true)) {
			return;
		}
		atualizarSecaoConexao("Reconectando...", false);
		Thread.ofVirtual().name("mermar-cabecalho-reconexao").start(() -> {
			try {
				reconexao.reconectar();
			} catch (Exception e) {
				String mensagem = textoDetalhe(e.getMessage() == null || e.getMessage().isBlank()
						? e.getClass().getSimpleName() : e.getMessage());
				SwingUtilities.invokeLater(() -> {
					tentativaEmAndamento.set(false);
					atualizarSecaoConexao("Sem conexão: " + mensagem, true);
					estado.notificador().erro("Falha ao reconectar: " + mensagem);
				});
				return;
			}
			SwingUtilities.invokeLater(() -> tentativaEmAndamento.set(false));
		});
	}

	private void atualizarSecaoConexao(String texto, boolean botaoHabilitado) {
		conexaoLabel.setText(texto == null ? "" : texto);
		conexaoSecao.setVisible(true);
		reconectarButton.setEnabled(botaoHabilitado && !tentativaEmAndamento.get());
		atualizar();
	}

	private static String mensagemFalha(String detalhe) {
		String motivo = textoDetalhe(detalhe);
		return motivo.isEmpty() ? "Falha na conexão de rede." : "Falha na conexão de rede: " + motivo;
	}

	private static String textoDetalhe(String detalhe) {
		return detalhe == null ? "" : detalhe.trim();
	}

	void iniciarOuvinte() {
		if (assinatura != null) {
			return;
		}
		assinatura = estado.controlador().assinar(criarOuvinte());
	}

	void dispor() {
		if (assinatura != null) {
			assinatura.cancelar();
			assinatura = null;
		}
	}

	void atualizar() {
		if (desconectado) {
			boolean exibeAlerta = falhaAtiva && estado.partidaAtiva() && estado.ultimoEstadoPartida() != null;
			setVisible(exibeAlerta);
			return;
		}
		ModeloPartida payload = estado.ultimoEstadoPartida();
		ObjetoApresentacao visaoPublica = payload == null ? null : payload.publica();
		if (payload == null || visaoPublica == null || !estado.partidaAtiva()
				|| "ENCERRADA".equalsIgnoreCase(visaoPublica.getString("estado").orElse(""))) {
			setVisible(false);
			return;
		}
		String jogadorAtivo = visaoPublica.getString("jogadorAtivo").orElse("");
		if (jogadorAtivo.isBlank()) {
			setVisible(false);
			return;
		}
		atualizarResumo(visaoPublica);
		String meuId = meuId(payload);
		int acoesRestantes = visaoPublica.getNumber("acoesRestantes").map(BigDecimal::intValue).orElse(0);
		if (jogadorAtivo.equals(meuId)) {
			int acoesUsadas = Math.max(0, Turno.ACOES_PRINCIPAIS - acoesRestantes);
			statusLabel.setText("Sua vez");
			acoesLabel.setText("Ações usadas: " + acoesUsadas);
			aplicarCor(COR_SUA_VEZ);
		} else {
			String nome = nomeJogador(jogadorAtivo, payload);
			statusLabel.setText("Aguarde a vez do jogador " + (nome.isBlank() ? jogadorAtivo : nome));
			acoesLabel.setText("Ações usadas: 0");
			aplicarCor(COR_AGUARDE);
		}
		atualizarResultado(visaoPublica, meuId);
		setVisible(true);
	}

	private JPanel criarSecao(String titulo, boolean divisoria, JComponent esquerda, JComponent direita) {
		JPanel secao = new JPanel();
		secao.setLayout(new BoxLayout(secao, BoxLayout.Y_AXIS));
		secao.setOpaque(false);
		secao.setAlignmentY(Component.CENTER_ALIGNMENT);
		secao.setBorder(BorderFactory.createCompoundBorder(
				divisoria ? BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(0x73562E))
						: BorderFactory.createEmptyBorder(),
				BorderFactory.createEmptyBorder(0, divisoria ? 8 : 0, 0, 8)));
		JLabel rotulo = new JLabel(titulo);
		rotulo.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 8.5f));
		rotulo.setForeground(EstiloComercioPorto.OURO);
		rotulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		secao.add(rotulo);
		JPanel linha = new JPanel();
		linha.setLayout(new BoxLayout(linha, BoxLayout.X_AXIS));
		linha.setOpaque(false);
		linha.setAlignmentX(Component.LEFT_ALIGNMENT);
		esquerda.setAlignmentX(Component.LEFT_ALIGNMENT);
		esquerda.setAlignmentY(Component.CENTER_ALIGNMENT);
		linha.add(esquerda);
		if (direita != null) {
			linha.add(Box.createHorizontalStrut(12));
			direita.setAlignmentX(Component.LEFT_ALIGNMENT);
			direita.setAlignmentY(Component.CENTER_ALIGNMENT);
			linha.add(direita);
		}
		secao.add(linha);
		return secao;
	}

	private void atualizarResumo(ObjetoApresentacao visaoPublica) {
		ObjetoApresentacao mesa = visaoPublica.getObject("tabuleiro").orElse(visaoPublica);
		ObjetoApresentacao evento = visaoPublica.getObject("eventoAtual")
				.or(() -> mesa.getObject("eventoAtual"))
				.or(() -> visaoPublica.getObject("evento"))
				.orElse(null);
		String nomeEvento = nomeCarta(evento, TipoCarta.EVENTO);
		Carta cartaEvento = carta(evento, TipoCarta.EVENTO).orElse(null);
		eventoLabel.definirCarta(encurtar(nomeEvento, 36), dadosCarta(cartaEvento), nomeEvento);
		int rodada = visaoPublica.getNumber("rodada").map(BigDecimal::intValue).orElse(0);
		rodadaLabel.setText(rodada > 0 ? rodada + "º rodada" : "");

		atualizarMissoes(visaoPublica, mesa);
		atualizarPortos(visaoPublica, mesa);
	}

	private void atualizarMissoes(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa) {
		missoesPainel.removeAll();
		int missoesAdicionadas = 0;
		for (ValorApresentacao valor : array(visaoPublica, mesa, "missoesReveladas").values()) {
			if (!(valor instanceof ObjetoApresentacao missao)) {
				continue;
			}
			String nome = nomeCarta(missao, TipoCarta.MISSAO);
			Carta cartaMissao = carta(missao, TipoCarta.MISSAO).orElse(null);
			String local = missao.getObject("detalhes")
					.flatMap(detalhes -> detalhes.getString("local"))
					.orElse(cartaMissao == null ? "" : cartaMissao.detalhes().local());
			String zona = nomeZonaDoLocal(local, visaoPublica, mesa);
			String linha = nome + (zona.isBlank() ? "" : " · " + zona);
			if (missoesAdicionadas > 0) {
				adicionarSeparadorMissoes();
			}
			CartasCatalogoPanel.RotuloCarta rotulo = new CartasCatalogoPanel.RotuloCarta();
			rotulo.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10f));
			rotulo.setForeground(EstiloComercioPorto.CREME);
			rotulo.setAlignmentY(Component.CENTER_ALIGNMENT);
			rotulo.definirCarta(encurtar(linha, 38), dadosCarta(cartaMissao), linha);
			missoesPainel.add(rotulo);
			missoesAdicionadas++;
		}
		if (missoesPainel.getComponentCount() == 0) {
			JLabel vazio = new JLabel("Nenhuma missão");
			vazio.setFont(EstiloComercioPorto.fonteSans(Font.PLAIN, 10f));
			vazio.setForeground(EstiloComercioPorto.CREME);
			vazio.setAlignmentY(Component.CENTER_ALIGNMENT);
			missoesPainel.add(vazio);
		}
		missoesPainel.revalidate();
		missoesPainel.repaint();
	}

	private void atualizarPortos(ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa) {
		portosPainel.removeAll();
		int guerrasExibidas = 0;
		for (ValorApresentacao valor : array(visaoPublica, mesa, "guerras").values()) {
			if (!(valor instanceof ObjetoApresentacao guerra)) {
				continue;
			}
			String primeira = guerra.getString("primeira").orElse("");
			String segunda = guerra.getString("segunda").orElse("");
			if (primeira.isBlank() || segunda.isBlank()) {
				continue;
			}
			if (guerrasExibidas > 0) {
				adicionarSeparador("·", EstiloComercioPorto.OURO_CLARO, 16f);
			}
			portosPainel.add(iconeNacao(primeira));
			adicionarSeparador("×", EstiloComercioPorto.CREME, 20f);
			portosPainel.add(iconeNacao(segunda));
			guerrasExibidas++;
		}
		boolean emGuerra = guerrasExibidas > 0;
		portosPainel.setBackground(emGuerra ? COR_FUNDO_GUERRA : COR_FUNDO_PAZ);
		portosPainel.setOpaque(true);
		if (!emGuerra) {
			JLabel paz = new JLabel("PAZ");
			paz.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 14f));
			paz.setForeground(COR_TEXTO_PAZ);
			portosPainel.add(paz);
		}
		portosPainel.revalidate();
		portosPainel.repaint();
	}

	private JLabel iconeNacao(String nacao) {
		JLabel imagem = new JLabel();
		ImageIcon icone = iconePorto(nacao);
		if (icone != null) {
			imagem.setIcon(icone);
		} else {
			imagem.setText("?");
			imagem.setForeground(EstiloComercioPorto.CREME);
		}
		imagem.setToolTipText(nomeNacao(nacao));
		return imagem;
	}

	private ImageIcon iconePorto(String nacionalidade) {
		java.awt.image.BufferedImage imagem = ArtesMermar.porto(nacionalidade);
		if (imagem == null) {
			return null;
		}
		int altura = Math.max(1, (int) Math.round(
				TAMANHO_ICONE_PORTO * imagem.getHeight() / (double) imagem.getWidth()));
		return new ImageIcon(imagem.getScaledInstance(TAMANHO_ICONE_PORTO, altura, Image.SCALE_SMOOTH));
	}

	private void adicionarSeparadorMissoes() {
		JLabel separador = new JLabel("|");
		separador.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, 11f));
		separador.setForeground(EstiloComercioPorto.OURO_CLARO);
		separador.setAlignmentY(Component.CENTER_ALIGNMENT);
		separador.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
		missoesPainel.add(separador);
	}

	private void adicionarSeparador(String texto, Color cor, float tamanho) {
		JLabel separador = new JLabel(texto);
		separador.setFont(EstiloComercioPorto.fonteSans(Font.BOLD, tamanho));
		separador.setForeground(cor);
		portosPainel.add(separador);
	}

	private static String nomeNacao(String nacao) {
		return switch (nacao == null ? "" : nacao.trim().toUpperCase(java.util.Locale.ROOT)) {
			case "ESPANHA" -> "Espanha";
			case "INGLATERRA" -> "Inglaterra";
			case "FRANCA" -> "França";
			case "HOLANDA" -> "Holanda";
			default -> nacao == null ? "" : nacao;
		};
	}

	private String nomeCarta(ObjetoApresentacao dadosCarta, TipoCarta tipo) {
		if (dadosCarta == null) {
			return tipo == TipoCarta.EVENTO ? "Nenhum evento" : "Nenhuma missão";
		}
		return carta(dadosCarta, tipo)
				.map(carta -> dadosCarta(carta).titulo())
				.orElseGet(() -> dadosCarta.getString("nome")
						.orElse(dadosCarta.getString("id").orElse(tipo == TipoCarta.EVENTO
								? "Nenhum evento" : "Carta de missão")));
	}

	private Optional<Carta> carta(ObjetoApresentacao dadosCarta, TipoCarta tipo) {
		String id = dadosCarta == null ? "" : dadosCarta.getString("id").orElse("");
		if (id.isBlank()) {
			return Optional.empty();
		}
		return estado.catalogo().cartas(tipo).stream()
				.filter(carta -> carta.id().equalsIgnoreCase(id))
				.findFirst();
	}

	private CartasCatalogo.Dados dadosCarta(Carta carta) {
		return carta == null ? null : CartasCatalogo.dadoDeCarta(estado.catalogo(), carta);
	}

	private String nomeZonaDoLocal(String local, ObjetoApresentacao visaoPublica, ObjetoApresentacao mesa) {
		if (local == null || local.isBlank()) {
			return "";
		}
		String zonaId = local;
		String nomeZona = "";
		for (ValorApresentacao valor : array(visaoPublica, mesa, "portos").values()) {
			if (valor instanceof ObjetoApresentacao porto && local.equalsIgnoreCase(porto.getString("id").orElse(""))) {
				zonaId = porto.getString("zona").orElse(local);
				break;
			}
		}
		for (ValorApresentacao valor : array(visaoPublica, mesa, "zonas").values()) {
			if (valor instanceof ObjetoApresentacao zona && zonaId.equalsIgnoreCase(zona.getString("id").orElse(""))) {
				nomeZona = zona.getString("nome").orElse("");
				break;
			}
		}
		if (nomeZona.isBlank()) {
			var portoMapa = estado.catalogo().mapa().portosPorId().get(local);
			if (portoMapa != null) {
				zonaId = portoMapa.id();
				nomeZona = portoMapa.nome();
			}
		}
		if (nomeZona.isBlank()) {
			nomeZona = estado.catalogo().mapa().zona(zonaId).map(zona -> zona.nome()).orElse("");
		}
		return RotulosMapa.nomeZona(estado.catalogo(), zonaId, nomeZona);
	}

	private static ListaApresentacao array(ObjetoApresentacao principal, ObjetoApresentacao mesa, String chave) {
		return principal.getArray(chave).or(() -> mesa.getArray(chave)).orElse(ListaApresentacao.empty());
	}

	private static String encurtar(String texto, int limite) {
		if (texto == null || texto.length() <= limite) {
			return texto == null ? "" : texto;
		}
		return texto.substring(0, Math.max(0, limite - 1)) + "…";
	}

	private void atualizarResultado(ObjetoApresentacao visaoPublica, String meuId) {
		ObjetoApresentacao teste = ultimoTeste(visaoPublica, meuId);
		if (teste == null) {
			resultadoLabel.setText("");
			resultadoLabel.setVisible(false);
			return;
		}
		boolean sucesso = teste.getBoolean("sucesso").orElse(false);
		String pericia = teste.getString("pericia").orElse("?");
		int quantidadeDados = teste.getNumber("quantidadeDados").map(BigDecimal::intValue).orElse(0);
		int sucessos = teste.getNumber("sucessos").map(BigDecimal::intValue).orElse(0);
		resultadoLabel.setText("Perícia " + pericia + ": " + quantidadeDados + " dado(s), "
				+ sucessos + " sucesso(s), resultado " + (sucesso ? "Sucesso" : "Fracasso"));
		resultadoLabel.setForeground(sucesso ? COR_SUCESSO : COR_FRACASSO);
		resultadoLabel.setVisible(true);
	}

	private static ObjetoApresentacao ultimoTeste(ObjetoApresentacao visaoPublica, String meuId) {
		ListaApresentacao testes = visaoPublica.getArray("testesPericia").orElse(ListaApresentacao.empty());
		ObjetoApresentacao ultimo = null;
		ObjetoApresentacao ultimoGeral = null;
		for (ValorApresentacao valor : testes.values()) {
			if (!(valor instanceof ObjetoApresentacao teste)) {
				continue;
			}
			ultimoGeral = teste;
			if (!meuId.isBlank() && meuId.equals(teste.getString("jogador").orElse(""))) {
				ultimo = teste;
			}
		}
		return meuId.isBlank() ? ultimoGeral : ultimo;
	}

	private void aplicarCor(Color cor) {
		statusLabel.setForeground(cor);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = EstiloComercioPorto.preparar(g);
		int largura = getWidth();
		int altura = getHeight();
		if (largura > 0 && altura > 0) {
			RoundRectangle2D forma = new RoundRectangle2D.Double(0, 0, largura - 1, altura - 1, 12, 12);
			g2.setColor(new Color(0, 0, 0, 90));
			g2.fill(new RoundRectangle2D.Double(2, 3, largura - 1, altura - 1, 12, 12));
			g2.setPaint(new GradientPaint(0, 0, new Color(0x3E2615), 0, altura, new Color(0x1C1008)));
			g2.fill(forma);
			g2.setColor(EstiloComercioPorto.OURO_ESCURO);
			g2.setStroke(new BasicStroke(1.6f));
			g2.draw(forma);
			g2.setColor(EstiloComercioPorto.OURO);
			g2.setStroke(new BasicStroke(1f));
			g2.draw(new RoundRectangle2D.Double(3, 3, largura - 7, altura - 7, 9, 9));
			g2.setColor(EstiloComercioPorto.OURO);
			g2.fillOval(2, altura / 2 - 3, 5, 5);
		}
		g2.dispose();
	}

	private String meuId(ModeloPartida payload) {
		String meuId = estado.controladorSala().meuId();
		if ((meuId == null || meuId.isBlank()) && payload != null) {
			meuId = payload.jogadorId();
		}
		return meuId == null ? "" : meuId;
	}

	private String nomeJogador(String jogadorId, ModeloPartida payload) {
		if (payload != null && payload.nomesJogadores().containsKey(jogadorId)) {
			return payload.nomesJogadores().getOrDefault(jogadorId, "");
		}
		Map<String, String> nomes = new LinkedHashMap<>();
		if (payload != null) {
			nomes.putAll(payload.nomesJogadores());
		}
		lerParticipantes(estado.ultimoEstadoSala() == null ? null
				: ObjetoApresentacao.de(estado.ultimoEstadoSala().paraJson()), nomes);
		return nomes.getOrDefault(jogadorId, "");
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

	JLabel statusLabel() {
		return statusLabel;
	}

	JLabel acoesLabel() {
		return acoesLabel;
	}

	JLabel resultadoLabel() {
		return resultadoLabel;
	}

	CartasCatalogoPanel.RotuloCarta eventoLabel() {
		return eventoLabel;
	}

	JPanel missoesPainel() {
		return missoesPainel;
	}

	JLabel rodadaLabel() {
		return rodadaLabel;
	}

	JPanel portosPainel() {
		return portosPainel;
	}

	JButton reconectarButton() {
		return reconectarButton;
	}

	JLabel conexaoLabel() {
		return conexaoLabel;
	}

	boolean alertaConexaoVisivel() {
		return conexaoSecao.isVisible();
	}
}
