package com.dsg.nexusmod.mermar;

import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.mermar.apresentacao.ModeloItemZona;
import com.dsg.nexusmod.mermar.apresentacao.ObjetoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.AlvoTabuleiro;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.OuvinteTabuleiroIsometrico;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.Ponto2D;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.TabuleiroIsometricoPanel;
import com.dsg.nexusmod.mermar.apresentacao.isometrica.TipoAlvo;
import com.dsg.nexusmod.mermar.dominio.Catalogo;

/**
 * Superfície do tabuleiro isométrico: encapsula o
 * {@link TabuleiroIsometricoPanel} e o overlay de menus flutuantes Swing/Java2D,
 * reutilizando {@link ContextoMenuTabuleiro}, {@link MenuAcoesFlutuante},
 * {@link MenuZonaFlutuante} e {@link ItensZona}. Quando um menu está aberto, o
 * overlay transparente intercepta clique/hover/roda; fora disso os eventos vão
 * diretamente para o painel isométrico (câmera/hit-test).
 */
final class SuperficieTabuleiroIsometrica extends JPanel implements SuperficieTabuleiro {

	private static final long serialVersionUID = 1L;
	private static final Logger LOG = LoggerFactory.getLogger(SuperficieTabuleiroIsometrica.class);
	private static final int RESERVA_DIREITA_CAMERA = 58;

	private final TabuleiroIsometricoPanel painel;
	private final Catalogo catalogo;
	private final ContextoMenuTabuleiro helper;
	private final MenuAcoesFlutuante menuAcoes = new MenuAcoesFlutuante();
	private final MenuZonaFlutuante menuZona = new MenuZonaFlutuante();
	private final BarraAcoesJogador barra = new BarraAcoesJogador();
	private final JPanel overlay;
	private final JPanel barraComponente;

	private MenuAcoesFlutuante.Ouvinte ouvinteMenuAcoes;
	private Consumer<AjudaContextual.FocoMenu> ouvinteFocoAjuda;
	private Consumer<RuntimeException> aoFalharPaint;

	private String meuJogadorId = "";
	private ContextoMenuTabuleiro.Estado estadoMenu = ContextoMenuTabuleiro.Estado.vazio();
	private String decisaoAnteriorId = "";
	private String jogadorAtivoAnterior = "";
	private String meuJogadorAnterior = "";
	private boolean movimentoEmAndamento;
	private boolean falhaPaintNotificada;
	private boolean barraAcoesAtiva;
	private boolean barraVisivel;
	private MenuAcoesFlutuante.Contexto contextoBarra = MenuAcoesFlutuante.Contexto.vazio();

	SuperficieTabuleiroIsometrica(TabuleiroIsometricoPanel painel, Catalogo catalogo) {
		this.painel = Objects.requireNonNull(painel, "painel isométrico é obrigatório");
		this.catalogo = catalogo;
		this.helper = SnapshotMenuIsometrico.helper(catalogo);
		setLayout(null);
		setOpaque(true);
		setDoubleBuffered(true);
		barra.definirCatalogo(catalogo);
		barraComponente = new JPanel() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				if (!barraVisivel) {
					return;
				}
				Graphics2D g2 = (Graphics2D) g.create();
				try {
					barra.desenharBarra(g2, getWidth(), contextoBarra);
				} finally {
					g2.dispose();
				}
			}
		};
		barraComponente.setOpaque(false);
		barraComponente.setFocusable(false);
		barraComponente.setVisible(false);
		add(painel);
		add(barraComponente);
		overlay = new JPanel() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				pintarMenus((Graphics2D) g);
			}
		};
		overlay.setOpaque(false);
		overlay.setVisible(false);
		overlay.setFocusable(false);
		add(overlay);
		// No Swing/AWT o índice 0 é o topo do z-order: o overlay precisa ficar
		// acima do painel para ser pintado e receber os eventos de mouse. A barra
		// de ações fica logo abaixo do overlay e acima do mapa.
		setComponentZOrder(overlay, 0);
		setComponentZOrder(barraComponente, 1);
		instalarMouseBarra();
		menuAcoes.definirCatalogo(catalogo);
		menuZona.definirCatalogo(catalogo);
		menuAcoes.definirAoMudar(this::repaintOverlay);
		menuAcoes.definirAoMudarFocoAjuda(foco -> {
			repaintOverlay();
			if (ouvinteFocoAjuda != null) {
				ouvinteFocoAjuda.accept(foco);
			}
		});
		instalarMouseOverlay();
		painel.definirOuvinte(new OuvinteTabuleiroIsometrico() {
			@Override
			public void aoClicarNavio(String jogadorId, int telaX, int telaY) {
				if (tratarCliqueMoverPeloMapa(telaX, telaY)) {
					return;
				}
				aoClicarNavioIsometrico(jogadorId);
			}

			@Override
			public void aoClicarNpc(String npcId, int telaX, int telaY) {
				if (tratarCliqueMoverPeloMapa(telaX, telaY)) {
					return;
				}
				String zonaId = zonaDoNpc(npcId);
				if (!zonaId.isBlank()) {
					abrirMenuZona(zonaId);
				}
			}

			@Override
			public void aoClicarPorto(String portoId, int telaX, int telaY) {
				if (tratarCliqueMoverPeloMapa(telaX, telaY)) {
					return;
				}
				String zonaId = zonaDoPorto(portoId);
				if (!zonaId.isBlank()) {
					abrirMenuZona(zonaId);
				}
			}

			@Override
			public void aoClicarZona(String zonaId, int telaX, int telaY) {
				if (tratarCliqueMoverPeloMapa(telaX, telaY)) {
					return;
				}
				abrirMenuZona(zonaId);
			}

			@Override
			public void aoClicarFora(int telaX, int telaY) {
				if (barra.isModoMover()) {
					return;
				}
				if (menuAcoes.isAberto() || menuZona.isAberto()) {
					fecharMenuAcoes();
					fecharMenuZona();
				}
			}
		});
	}

	@Override
	public JComponent componente() {
		return this;
	}

	@Override
	public void atualizarVisao(ObjetoApresentacao visaoPublica, String jogadorId,
			Map<String, String> nomesJogadores, Set<String> atividadesPortoUtilizadas,
			ObjetoApresentacao visaoPrivada) {
		this.meuJogadorId = jogadorId == null ? "" : jogadorId;
		painel.atualizarVisao(visaoPublica, jogadorId, nomesJogadores, atividadesPortoUtilizadas, visaoPrivada);
		atualizarEstadoMenu(visaoPublica, visaoPrivada, jogadorId, nomesJogadores, atividadesPortoUtilizadas);
	}

	private void atualizarEstadoMenu(ObjetoApresentacao publica, ObjetoApresentacao privada, String jogadorId,
			Map<String, String> nomes, Set<String> atividades) {
		estadoMenu = SnapshotMenuIsometrico.criar(publica, privada, jogadorId, nomes, atividades, catalogo);
		ContextoMenuTabuleiro.Turno turno = estadoMenu.turno();
		ContextoMenuTabuleiro.Visao visao = estadoMenu.visao();
		String decisaoId = estadoMenu.privado().decisaoPendente().getString("id").orElse("");
		boolean novaDecisao = !decisaoId.isBlank() && !decisaoId.equals(decisaoAnteriorId);
		decisaoAnteriorId = decisaoId;
		boolean temNavioProprio = visao.navios().stream().anyMatch(ContextoMenuTabuleiro.NavioMenu::proprio);
		if (menuAcoes.isAberto() && (!temNavioProprio || barraAcoesAtiva)) {
			menuAcoes.fechar();
		} else if (!barraAcoesAtiva && temNavioProprio && (novaDecisao
				|| entrouNaMinhaVez(jogadorAtivoAnterior, meuJogadorAnterior, turno, visao))) {
			menuZona.fechar();
			menuAcoes.abrir();
		}
		jogadorAtivoAnterior = turno.jogadorAtivo();
		meuJogadorAnterior = visao.meuJogadorId();
		if (menuZona.isAberto()) {
			boolean existe = visao.zonas().stream().anyMatch(zona -> zona.id().equals(menuZona.zonaId()));
			if (!existe) {
				menuZona.fechar();
			} else {
				menuZona.atualizarItens(helper.itensZona(estadoMenu, menuZona.zonaId()));
				menuZona.atualizarRotas(rotasParaZona(menuZona.zonaId()));
			}
		}
		atualizarBarra();
		atualizarOverlay();
	}

	private static boolean entrouNaMinhaVez(String jogadorAtivoAnterior, String meuJogadorAnterior,
			ContextoMenuTabuleiro.Turno turno, ContextoMenuTabuleiro.Visao visao) {
		if (turno.partidaEncerrada() || visao.meuJogadorId().isBlank()
				|| !visao.meuJogadorId().equals(turno.jogadorAtivo())) {
			return false;
		}
		return !visao.meuJogadorId().equals(jogadorAtivoAnterior)
				|| !visao.meuJogadorId().equals(meuJogadorAnterior);
	}

	@Override
	public void limparVisao() {
		meuJogadorId = "";
		estadoMenu = ContextoMenuTabuleiro.Estado.vazio();
		decisaoAnteriorId = "";
		jogadorAtivoAnterior = "";
		meuJogadorAnterior = "";
		menuAcoes.fechar();
		menuZona.fechar();
		barra.limpar();
		barraVisivel = false;
		contextoBarra = MenuAcoesFlutuante.Contexto.vazio();
		painel.definirZonasDestacadas(Set.of());
		barraComponente.setVisible(false);
		barraComponente.repaint();
		painel.limparVisao();
		atualizarOverlay();
	}

	@Override
	public void definirOuvinteMenuAcoes(MenuAcoesFlutuante.Ouvinte ouvinte) {
		this.ouvinteMenuAcoes = ouvinte;
	}

	@Override
	public void definirOuvinteFocoAjuda(Consumer<AjudaContextual.FocoMenu> ouvinte) {
		this.ouvinteFocoAjuda = ouvinte;
	}

	void definirAoFalharPaint(Consumer<RuntimeException> aoFalharPaint) {
		this.aoFalharPaint = aoFalharPaint;
	}

	@Override
	public void definirBarraAcoesAtiva(boolean ativa) {
		barraAcoesAtiva = ativa;
		if (ativa) {
			menuAcoes.fechar();
		} else {
			barra.limpar();
			painel.definirZonasDestacadas(Set.of());
		}
		atualizarBarra();
		atualizarOverlay();
	}

	@Override
	public boolean barraAcoesAtiva() {
		return barraAcoesAtiva;
	}

	@Override
	public boolean abrirMenuAcoes() {
		if (barraAcoesAtiva || painel.ancoraNavioProprio() == null) {
			return false;
		}
		limparInteracaoBarra();
		menuZona.fechar();
		menuAcoes.abrir();
		atualizarOverlay();
		return true;
	}

	@Override
	public boolean abrirMenuZona(String zonaId) {
		if (zonaId == null || zonaId.isBlank()) {
			return false;
		}
		ContextoMenuTabuleiro.ZonaMenu zona = null;
		for (ContextoMenuTabuleiro.ZonaMenu candidata : estadoMenu.visao().zonas()) {
			if (candidata.id().equals(zonaId)) {
				zona = candidata;
				break;
			}
		}
		if (zona == null) {
			return false;
		}
		String nome = SnapshotMenuIsometrico.rotuloZona(catalogo, zona.id(), zona.nome());
		limparInteracaoBarra();
		menuAcoes.fechar();
		menuZona.abrir(zona.id(), nome, helper.itensZona(estadoMenu, zona.id()));
		menuZona.atualizarRotas(rotasParaZona(zona.id()));
		atualizarOverlay();
		return true;
	}

	@Override
	public void fecharMenuAcoes() {
		if (menuAcoes.isAberto()) {
			menuAcoes.fechar();
			atualizarOverlay();
		}
	}

	@Override
	public void fecharMenuZona() {
		if (menuZona.isAberto()) {
			menuZona.fechar();
			atualizarOverlay();
		}
	}

	@Override
	public MenuAcoesFlutuante.Contexto contextoMenuAtual() {
		ContextoMenuTabuleiro.NavioMenu proprio = null;
		for (ContextoMenuTabuleiro.NavioMenu navio : estadoMenu.visao().navios()) {
			if (navio.proprio()) {
				proprio = navio;
				break;
			}
		}
		return proprio == null ? MenuAcoesFlutuante.Contexto.vazio() : helper.contexto(estadoMenu, proprio);
	}

	@Override
	public List<ModeloItemZona> itensZona(String zonaId) {
		return helper.itensZona(estadoMenu, zonaId);
	}

	@Override
	public List<MenuZonaFlutuante.Rota> rotasParaZona(String zonaId) {
		return helper.rotasParaZona(estadoMenu, contextoMenuAtual(), zonaId, movimentoEmAndamento);
	}

	@Override
	public AncoraTela ancoraNavioProprio() {
		return converter(painel.ancoraNavioProprio());
	}

	@Override
	public AncoraTela ancoraZona(String zonaId) {
		return converter(painel.ancoraZona(zonaId));
	}

	@Override
	public AncoraTela ancoraPorto(String portoId) {
		return converter(painel.ancoraPorto(portoId));
	}

	private static AncoraTela converter(Ponto2D ponto) {
		return ponto == null ? null : new AncoraTela(ponto.x(), ponto.y());
	}

	@Override
	public void receberClique(int x, int y, boolean botaoEsquerdo) {
		if (!botaoEsquerdo) {
			fecharMenuAcoes();
			fecharMenuZona();
			limparInteracaoBarra();
			atualizarOverlay();
			return;
		}
		if (menuAcoes.isAberto() || menuZona.isAberto() || barra.temSubmenu()) {
			clicarOverlay(x, y);
			return;
		}
		if (pontoNaBarra(x, y)) {
			clicarNaBarra(x, y - topoBarra());
			return;
		}
		if (barra.isModoMover()) {
			tratarCliqueMoverPeloMapa(x, y);
			return;
		}
		Optional<AlvoTabuleiro> alvo = painel.alvoEm(x, y);
		if (alvo.isEmpty()) {
			return;
		}
		AlvoTabuleiro encontrado = alvo.get();
		if (encontrado.tipo() == TipoAlvo.NAVIO) {
			aoClicarNavioIsometrico(encontrado.id());
		} else if (encontrado.tipo() == TipoAlvo.NPC) {
			String zonaId = zonaDoNpc(encontrado.id());
			if (!zonaId.isBlank()) {
				abrirMenuZona(zonaId);
			}
		} else if (encontrado.tipo() == TipoAlvo.PORTO) {
			String zonaId = zonaDoPorto(encontrado.id());
			if (!zonaId.isBlank()) {
				abrirMenuZona(zonaId);
			}
		} else if (encontrado.tipo() == TipoAlvo.ZONA) {
			abrirMenuZona(encontrado.id());
		}
	}

	@Override
	public void receberHover(int x, int y) {
		moverOverlay(x, y);
	}

	@Override
	public void receberSaidaMouse() {
		if (menuAcoes.isAberto()) {
			menuAcoes.limparHover();
		}
		if (menuZona.isAberto()) {
			menuZona.limparHover();
		}
		barra.limparHover();
		barraComponente.setToolTipText(null);
		barraComponente.repaint();
		repaintOverlay();
	}

	@Override
	public boolean receberRoda(int x, int y, int rotacao) {
		if (!menuZona.isAberto()) {
			return false;
		}
		Ponto2D ancora = painel.ancoraZona(menuZona.zonaId());
		if (ancora == null) {
			return false;
		}
		boolean rolou = menuZona.rolar(x, y, rotacao, getWidth(), getHeight(),
				(int) Math.round(ancora.x()), (int) Math.round(ancora.y()));
		if (rolou) {
			repaintOverlay();
		}
		return rolou;
	}

	@Override
	public void definirMovimentoEmAndamento(boolean ativo) {
		this.movimentoEmAndamento = ativo;
		if (ativo) {
			menuAcoes.fechar();
			menuZona.fechar();
			limparInteracaoBarra();
			atualizarOverlay();
		}
	}

	@Override
	public boolean modoTeste() {
		return estadoMenu.turno().modoTeste();
	}

	@Override
	public void liberarRecursos() {
		fecharMenuAcoes();
		fecharMenuZona();
		barra.limpar();
		painel.definirZonasDestacadas(Set.of());
		barraComponente.setVisible(false);
	}

	TabuleiroIsometricoPanel painelIsometrico() {
		return painel;
	}

	JPanel overlay() {
		return overlay;
	}

	@Override
	public java.awt.Dimension getPreferredSize() {
		return painel.getPreferredSize();
	}

	@Override
	public void doLayout() {
		int largura = getWidth();
		int altura = getHeight();
		painel.setBounds(0, 0, largura, altura);
		overlay.setBounds(0, 0, largura, altura);
		int alturaBarra = Math.min(Math.max(0, altura), BarraAcoesJogador.ALTURA_BARRA);
		barraComponente.setBounds(0, Math.max(0, altura - alturaBarra),
				larguraBarra(largura), alturaBarra);
	}

	@Override
	protected void paintChildren(Graphics g) {
		try {
			super.paintChildren(g);
		} catch (RuntimeException e) {
			notificarFalhaPaint(e);
		}
	}

	private void notificarFalhaPaint(RuntimeException erro) {
		if (falhaPaintNotificada) {
			return;
		}
		falhaPaintNotificada = true;
		LOG.warn("Falha ao pintar o tabuleiro isométrico; usando o tabuleiro clássico", erro);
		SwingUtilities.invokeLater(() -> {
			if (aoFalharPaint != null) {
				aoFalharPaint.accept(erro);
			}
		});
	}

	private void instalarMouseOverlay() {
		MouseAdapter interacao = new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				receberClique(e.getX(), e.getY(), SwingUtilities.isLeftMouseButton(e));
			}

			@Override
			public void mouseMoved(MouseEvent e) {
				receberHover(e.getX(), e.getY());
			}

			@Override
			public void mouseWheelMoved(MouseWheelEvent e) {
				if (menuZona.isAberto()) {
					receberRoda(e.getX(), e.getY(), e.getWheelRotation());
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				receberSaidaMouse();
			}
		};
		overlay.addMouseListener(interacao);
		overlay.addMouseMotionListener(interacao);
		overlay.addMouseWheelListener(interacao);
	}

	private void instalarMouseBarra() {
		MouseAdapter interacao = new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e)) {
					clicarNaBarra(e.getX(), e.getY());
				}
			}

			@Override
			public void mouseMoved(MouseEvent e) {
				if (!barraVisivel) {
					return;
				}
				int larguraBarra = Math.max(1, barraComponente.getWidth());
				boolean mudou = barra.moverMouseBarra(e.getX(), e.getY(), larguraBarra, contextoBarra);
				barraComponente.setToolTipText(barra.dicaEm(e.getX(), e.getY(), larguraBarra,
						contextoBarra));
				if (mudou) {
					barraComponente.repaint();
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				barra.limparHover();
				barraComponente.setToolTipText(null);
				barraComponente.repaint();
			}
		};
		barraComponente.addMouseListener(interacao);
		barraComponente.addMouseMotionListener(interacao);
	}

	private int larguraBarra(int larguraSuperficie) {
		return Math.max(0, larguraSuperficie - RESERVA_DIREITA_CAMERA);
	}

	private int larguraBarra() {
		return larguraBarra(getWidth());
	}

	private int topoBarra() {
		return Math.max(0, getHeight() - BarraAcoesJogador.ALTURA_BARRA);
	}

	private boolean pontoNaBarra(int x, int y) {
		if (!barraVisivel) {
			return false;
		}
		int larguraBarra = larguraBarra(getWidth());
		return x >= 0 && x < larguraBarra && y >= topoBarra() && y < getHeight();
	}

	private void clicarNaBarra(int xLocal, int yLocal) {
		if (!barraVisivel) {
			return;
		}
		MenuAcoesFlutuante.Contexto contexto = contextoMenuAtual();
		contextoBarra = contexto;
		int larguraBarra = Math.max(1, larguraBarra(getWidth()));
		if (!barra.clicarBarra(xLocal, yLocal, larguraBarra, contexto, ouvinteMenuAcoes)) {
			return;
		}
		if (menuAcoes.isAberto() || menuZona.isAberto()) {
			menuAcoes.fechar();
			menuZona.fechar();
		}
		sincronizarBarra();
	}

	private void atualizarBarra() {
		MenuAcoesFlutuante.Contexto contexto = contextoMenuAtual();
		boolean temNavioProprio = estadoMenu.visao().navios().stream()
				.anyMatch(ContextoMenuTabuleiro.NavioMenu::proprio);
		contextoBarra = contexto;
		if (!barraAcoesAtiva || !temNavioProprio) {
			barra.limpar();
			barraVisivel = false;
		} else {
			barraVisivel = true;
			barra.atualizarContexto(contexto);
		}
		painel.definirZonasDestacadas(barra.zonasDestacadas());
		barraComponente.setVisible(barraVisivel);
		barraComponente.repaint();
	}

	private void sincronizarBarra() {
		contextoBarra = contextoMenuAtual();
		barra.atualizarContexto(contextoBarra);
		painel.definirZonasDestacadas(barra.zonasDestacadas());
		barraComponente.repaint();
		atualizarOverlay();
	}

	private void limparInteracaoBarra() {
		barra.fecharSubmenu();
		barra.cancelarModoMover();
		barra.limparHover();
		painel.definirZonasDestacadas(Set.of());
		barraComponente.repaint();
	}

	private boolean tratarCliqueMoverPeloMapa(int telaX, int telaY) {
		if (!barra.isModoMover()) {
			return false;
		}
		Optional<AlvoTabuleiro> alvo = painel.alvoEm(telaX, telaY);
		String zona = alvo.map(encontrado -> encontrado.tipo() == TipoAlvo.ZONA ? encontrado.id()
				: encontrado.zonaId()).orElse("");
		if (barra.clicarZona(zona, contextoMenuAtual(), ouvinteMenuAcoes)) {
			sincronizarBarra();
		}
		return true;
	}

	private void pintarMenus(Graphics2D g) {
		int largura = getWidth();
		int altura = getHeight();
		if (largura <= 0 || altura <= 0) {
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			if (barra.temSubmenu()) {
				barra.desenharSubmenu(g2, larguraBarra(), largura, altura, contextoMenuAtual());
			}
			if (menuAcoes.isAberto()) {
				Ponto2D ancora = painel.ancoraNavioProprio();
				if (ancora != null) {
					menuAcoes.desenhar(g2, largura, altura, (int) Math.round(ancora.x()),
							(int) Math.round(ancora.y()), contextoMenuAtual());
				}
			}
			if (menuZona.isAberto()) {
				Ponto2D ancora = painel.ancoraZona(menuZona.zonaId());
				if (ancora != null) {
					menuZona.desenhar(g2, largura, altura, (int) Math.round(ancora.x()),
							(int) Math.round(ancora.y()));
				}
			}
		} finally {
			g2.dispose();
		}
	}

	private void clicarOverlay(int x, int y) {
		int largura = getWidth();
		int altura = getHeight();
		if (largura <= 0 || altura <= 0) {
			return;
		}
		if (pontoNaBarra(x, y)) {
			clicarNaBarra(x, y - topoBarra());
			return;
		}
		if (barra.temSubmenu()) {
			MenuAcoesFlutuante.Contexto contexto = contextoMenuAtual();
			contextoBarra = contexto;
			boolean consumido = barra.clicarSubmenu(x, y, larguraBarra(), largura, altura, contexto, ouvinteMenuAcoes);
			if (!consumido) {
				barra.fecharSubmenu();
			}
			sincronizarBarra();
			return;
		}
		if (menuAcoes.isAberto()) {
			Ponto2D ancora = painel.ancoraNavioProprio();
			if (ancora == null) {
				menuAcoes.fechar();
				atualizarOverlay();
				return;
			}
			MenuAcoesFlutuante.Contexto contexto = contextoMenuAtual();
			menuAcoes.clicar(x, y, largura, altura, (int) Math.round(ancora.x()),
					(int) Math.round(ancora.y()), contexto, ouvinteMenuAcoes);
			atualizarOverlay();
			return;
		}
		if (menuZona.isAberto()) {
			String zonaDestino = menuZona.zonaId();
			Ponto2D ancora = painel.ancoraZona(zonaDestino);
			int ax = ancora == null ? 0 : (int) Math.round(ancora.x());
			int ay = ancora == null ? 0 : (int) Math.round(ancora.y());
			menuZona.clicar(x, y, largura, altura, ax, ay, destino -> {
				boolean disponivel = rotasParaZona(zonaDestino).stream()
						.anyMatch(rota -> rota.destino().rota().equals(destino.rota()));
				if (disponivel && ouvinteMenuAcoes != null) {
					ouvinteMenuAcoes.aoMover(destino);
				} else if (!disponivel) {
					LOG.warn("Rota para {} não está mais disponível: {}", zonaDestino, destino.rota());
				}
			});
			atualizarOverlay();
		}
	}

	private void moverOverlay(int x, int y) {
		int largura = getWidth();
		int altura = getHeight();
		if (largura <= 0 || altura <= 0) {
			return;
		}
		if (pontoNaBarra(x, y)) {
			int larguraBarra = Math.max(1, larguraBarra(largura));
			if (barra.moverMouseBarra(x, y - topoBarra(), larguraBarra, contextoMenuAtual())) {
				barraComponente.repaint();
			}
			if (overlay.isVisible()) {
				repaintOverlay();
			}
			return;
		}
		if (barra.temSubmenu()) {
			if (barra.moverMouseSubmenu(x, y, larguraBarra(), largura, altura, contextoMenuAtual())) {
				repaintOverlay();
			}
			return;
		}
		if (menuAcoes.isAberto()) {
			Ponto2D ancora = painel.ancoraNavioProprio();
			if (ancora == null) {
				menuAcoes.fechar();
				atualizarOverlay();
				return;
			}
			if (menuAcoes.moverMouse(x, y, largura, altura, (int) Math.round(ancora.x()),
					(int) Math.round(ancora.y()), contextoMenuAtual())) {
				repaintOverlay();
			}
			return;
		}
		if (menuZona.isAberto()) {
			Ponto2D ancora = painel.ancoraZona(menuZona.zonaId());
			int ax = ancora == null ? 0 : (int) Math.round(ancora.x());
			int ay = ancora == null ? 0 : (int) Math.round(ancora.y());
			if (menuZona.moverMouse(x, y, largura, altura, ax, ay)) {
				repaintOverlay();
			}
			int indice = menuZona.itemSobMouse();
			boolean sobreItemClicavel = indice >= 0 && indice < menuZona.itens().size()
					&& menuZona.itens().get(indice).clicavel();
			MenuZonaFlutuante.Layout layout = menuZona.calcularLayout(largura, altura, ax, ay);
			sobreItemClicavel |= layout.acaoMover() != null && layout.acaoMover().contem(x, y);
			sobreItemClicavel |= layout.rotas().stream().anyMatch(item -> item.area().contem(x, y));
			overlay.setToolTipText(layout.rotas().stream()
					.filter(item -> item.area().contem(x, y))
					.map(item -> String.join(" → ", item.rota().etapas())).findFirst().orElse(null));
			overlay.setCursor(sobreItemClicavel ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
					: Cursor.getDefaultCursor());
		}
	}

	private void atualizarOverlay() {
		boolean aberto = menuAcoes.isAberto() || menuZona.isAberto() || barra.temSubmenu();
		if (aberto) {
			if (!overlay.isVisible()) {
				overlay.setVisible(true);
			}
			painel.definirMenuAberto(true);
			overlay.repaint();
		} else {
			if (overlay.isVisible()) {
				overlay.setVisible(false);
			}
			painel.definirMenuAberto(false);
			overlay.repaint();
		}
		repaint();
	}

	private void repaintOverlay() {
		if (overlay.isVisible()) {
			overlay.repaint();
		}
	}

	private void aoClicarNavioIsometrico(String jogadorId) {
		if (jogadorId != null && jogadorId.equals(meuJogadorId)) {
			if (!barraAcoesAtiva) {
				abrirMenuAcoes();
			}
			return;
		}
		for (ContextoMenuTabuleiro.NavioMenu navio : estadoMenu.visao().navios()) {
			if (navio.jogador().equals(jogadorId) && !navio.zona().isBlank()) {
				abrirMenuZona(navio.zona());
				return;
			}
		}
	}

	private String zonaDoNpc(String npcId) {
		if (npcId == null) {
			return "";
		}
		for (ContextoMenuTabuleiro.NpcMenu npc : estadoMenu.visao().npcs()) {
			if (npc.id().equals(npcId)) {
				return npc.zona();
			}
		}
		return "";
	}

	private String zonaDoPorto(String portoId) {
		if (portoId == null) {
			return "";
		}
		for (ContextoMenuTabuleiro.PortoMenu porto : estadoMenu.visao().portos()) {
			if (porto.id().equals(portoId)) {
				return porto.zona();
			}
		}
		return "";
	}
}
