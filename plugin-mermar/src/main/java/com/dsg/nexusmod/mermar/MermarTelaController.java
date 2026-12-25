package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.json.JsonArray;
import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.json.JsonString;
import com.dsg.nexusmod.json.JsonValue;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.dominio.Partida;
import com.dsg.nexusmod.mermar.dominio.Preparacao;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.ClientePartida;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

public class MermarTelaController implements ControllerContent<JPanel> {

	private static final Logger log = LoggerFactory.getLogger(MermarTelaController.class);
	private static final String STATUS_PADRAO = "Mermar — tabuleiro e catálogos consolidados";
	private static final String STATUS_SEM_PARTIDA = "Sem partida iniciada — abra 'Sala em rede' no menu Mermar para criar ou entrar em uma sala.";
	private static final int ACRESCIMO_LARGURA_TABULEIRO = 180;

	private final JPanel panel = new JPanel(new BorderLayout());
	private final JPanel telaCompleta = new JPanel(new BorderLayout());
	private final TabuleiroPanel tabuleiro = new TabuleiroPanel();
	private final MermarAcoesController acoesController;
	private final JSplitPane painelJogo;
	private final JLabel statusLabel = new JLabel(STATUS_SEM_PARTIDA);
	private final MermarEstadoJogo estado;
	private TelaComercioPorto telaComercio;
	private TelaAtaqueMercante telaAtaque;
	private TelaCombate telaCombate;
	private TelaRelatorioMissao telaRelatorio;
	private TelaRecrutamentoTripulacao telaRecrutamento;
	private TelaResolucaoRumor telaResolucaoRumor;
	private TelaResolucaoGloria telaResolucaoGloria;
	private TelaResolucaoMissao telaResolucaoMissao;
	private TelaResumoInicioTurno telaResumoInicioTurno;
	private TelaSelecaoCapitaes telaSelecaoCapitaes;
	private TelaDraft telaDraft;
	private TelaSelecaoEvento telaSelecaoEvento;
	private String decisaoMercanteIgnorada = "";
	private String decisaoCombateIgnorada = "";
	private int combateOcultoNumero;
	private int ultimoNumeroCombateVisto;
	private String combateResultadoIgnorado = "";
	private String ultimoResumoMostradoId = "";
	private BarramentoRede.Ouvinte ouvintePartida;
	private boolean ouvindo;
	private RotaPendente rotaPendente;
	private final Timer prazoMovimento = new Timer(20000, evento ->
			interromperRota("Tempo esgotado aguardando o movimento. Confira a posição antes de tentar novamente."));

	private static final class RotaPendente {
		final List<String> zonas;
		final String jogador;
		int indice;
		long sequencia;
		JsonObject resposta;
		JsonObject estado;

		RotaPendente(List<String> zonas, String jogador) {
			this.zonas = List.copyOf(zonas);
			this.jogador = jogador;
		}
	}

	public MermarTelaController() {
		this(new MermarEstadoJogo(CatalogoXml.carregar()));
	}

	MermarTelaController(MermarEstadoJogo estado) {
		this.estado = estado;
		AcoesPanel acoesExistentes = estado.acoesPanel();
		acoesController = acoesExistentes == null
				? new MermarAcoesController(estado)
				: new MermarAcoesController(estado, acoesExistentes);
		panel.add(tabuleiro, BorderLayout.CENTER);
		JPanel painelAcoes = acoesController.getPanel();
		Dimension tamanhoTabuleiro = tabuleiro.getPreferredSize();
		painelAcoes.setPreferredSize(new Dimension(420, tamanhoTabuleiro.height));
		painelAcoes.setMinimumSize(new Dimension(320, 0));
		painelJogo = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panel, painelAcoes);
		painelJogo.setResizeWeight(0.0);
		painelJogo.setContinuousLayout(true);
		painelJogo.setOneTouchExpandable(false);
		painelJogo.setDividerSize(0);
		painelJogo.setBorder(null);
		painelJogo.setDividerLocation(tamanhoTabuleiro.width + ACRESCIMO_LARGURA_TABULEIRO);
		telaCompleta.add(painelJogo, BorderLayout.CENTER);
		statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
		JPanel rodape = new JPanel(new BorderLayout());
		rodape.add(statusLabel, BorderLayout.CENTER);
		telaCompleta.add(rodape, BorderLayout.SOUTH);
		tabuleiro.definirOuvinteFocoAjuda(foco -> acoesController.acoesPanel().definirFocoAjudaMenu(foco));
		tabuleiro.definirOuvinteMenuAcoes(new MenuAcoesFlutuante.Ouvinte() {
			@Override
			public void aoMover(MenuAcoesFlutuante.OpcaoMover destino) {
				executarMoverMenu(destino);
			}

			@Override
			public void aoRastrear() {
				executarRastrearMenu(null);
			}

			@Override
			public void aoRastrear(String alvo) {
				executarRastrearMenu(alvo);
			}

			@Override
			public void aoPorto(String atividade) {
				executarPortoMenu(atividade);
			}

			@Override
			public void aoPortoMissao(String missaoId) {
				executarReivindicarMissaoMenu(missaoId);
			}

			@Override
			public void aoAtracar(String zona, String porto) {
				executarAtracarMenu(zona, porto);
			}

			@Override
			public void aoDesatracar(String zona) {
				executarDesatracarMenu(zona);
			}

			@Override
			public void aoPassar() {
				executarPassarMenu();
			}

			@Override
			public void aoResolverRumor() {
				abrirTelaResolucaoRumor();
			}

			@Override
			public void aoResolverMissao() {
				abrirTelaResolucaoMissao();
			}

			@Override
			public void aoResolverDecisao(String decisaoId, String opcao) {
				executarResolverDecisaoMenu(decisaoId, opcao);
			}
		});
	}

	@Override
	public JPanel getPanel() {
		return telaCompleta;
	}

	TabuleiroPanel tabuleiro() {
		return tabuleiro;
	}

	JSplitPane painelJogo() {
		return painelJogo;
	}

	JLabel statusLabel() {
		return statusLabel;
	}

	private <T extends Notificavel> T comNotificador(T tela) {
		tela.definirNotificador(estado.notificador());
		return tela;
	}

	private void mostrarAvisoStatus(String texto) {
		statusLabel.setText(texto);
		estado.notificador().erro(texto);
	}

	@OnInit
	public void onInit(UiHost host) {
		estado.notificador().conectar(host);
		if (telaComercio != null || telaAtaque != null || telaCombate != null
				|| telaRelatorio != null || telaRecrutamento != null || telaResolucaoRumor != null
				|| telaResolucaoMissao != null || telaResolucaoGloria != null || telaResumoInicioTurno != null
				|| telaSelecaoCapitaes != null || telaSelecaoEvento != null) {
			voltarAoTabuleiro();
		}
		estado.definirAbridorResolucaoRumor(acao -> abrirTelaResolucaoRumor());
		estado.definirAbridorResolucaoGloria(this::abrirTelaResolucaoGloria);
		estado.definirAbridorResolucaoMissao(this::resolverMissaoPelaCarta);
		estado.definirAbridorObterRumor(this::abrirTelaObterRumor);
		estado.definirAbridorEnterrarOuro(this::abrirTelaEnterrarOuro);
		estado.definirAbridorMenuAcoes(tabuleiro::abrirMenuAcoes);
		estado.definirAbridorMenuZona(tabuleiro::abrirMenuZona);
		estado.definirTelaJogoVisivel(true);
		tabuleiro.iniciarAnimacao();
		iniciarOuvinte();
		aplicarEstadoCache();
		acoesController.onInit();
		definirTelaAjuda(telaAjudaAtual());
		log.debug("Tela Mermar iniciada; tabuleiro e painel de ações integrados");
	}

	@OnChange
	public void onChange(UiHost host) {
		estado.notificador().conectar(host);
		if (telaComercio != null || telaAtaque != null || telaCombate != null
				|| telaRelatorio != null || telaRecrutamento != null || telaResolucaoRumor != null
				|| telaResolucaoMissao != null || telaResolucaoGloria != null || telaResumoInicioTurno != null
				|| telaSelecaoCapitaes != null || telaSelecaoEvento != null) {
			voltarAoTabuleiro();
		}
		estado.definirAbridorResolucaoRumor(acao -> abrirTelaResolucaoRumor());
		estado.definirAbridorResolucaoGloria(this::abrirTelaResolucaoGloria);
		estado.definirAbridorResolucaoMissao(this::resolverMissaoPelaCarta);
		estado.definirAbridorObterRumor(this::abrirTelaObterRumor);
		estado.definirAbridorEnterrarOuro(this::abrirTelaEnterrarOuro);
		estado.definirAbridorMenuAcoes(tabuleiro::abrirMenuAcoes);
		estado.definirAbridorMenuZona(tabuleiro::abrirMenuZona);
		estado.definirTelaJogoVisivel(true);
		tabuleiro.iniciarAnimacao();
		iniciarOuvinte();
		aplicarEstadoCache();
		acoesController.onChange();
		definirTelaAjuda(telaAjudaAtual());
	}

	void atualizarVisaoPartida(JsonObject payload) {
		JsonObject visaoPublica = payload.getObject("visaoPublica").orElse(JsonObject.empty());
		ClientePartida cliente = estado.rede().cliente();
		String meuId = cliente == null || cliente.idJogador() == null ? "" : cliente.idJogador();
		if (meuId.isBlank()) {
			meuId = payload.getObject("visaoPrivada")
					.flatMap(privada -> privada.getString("jogador"))
					.orElse("");
		}
		tabuleiro.atualizarVisaoPublica(visaoPublica, meuId, extrairNomesJogadores(payload),
				extrairAtividadesPorto(payload),
				payload.getObject("visaoPrivada").orElse(JsonObject.empty()));
		if (rotaPendente != null && rotaPendente.resposta != null) {
			rotaPendente.estado = payload;
		}
		String jogador = meuId;
		if (rotaPendente != null && tabuleiro.animandoMovimento()) {
			tabuleiro.aoTerminarMovimento(() -> {
				verificarProximoTrecho();
				apresentarVisaoPartida(payload, jogador);
			});
			return;
		}
		verificarProximoTrecho();
		apresentarVisaoPartida(payload, meuId);
	}

	private void apresentarVisaoPartida(JsonObject payload, String meuId) {
		if (atualizarTelaSelecaoEvento(payload, meuId)) {
			return;
		}
		if (telaResolucaoGloria != null) {
			telaResolucaoGloria.atualizar(payload);
			return;
		}
		statusLabel.setText(STATUS_PADRAO);
		talvezAbrirTelaDraft(payload);
		if (telaDraft == null) {
			talvezAbrirTelaSelecaoCapitaes(payload);
		}
		if (telaSelecaoCapitaes == null && telaDraft == null) {
			atualizarTelaCombate(payload);
			atualizarTelaAtaque(payload);
			talvezAbrirResumoInicioTurno(payload);
		}
		definirTelaAjuda(telaAjudaAtual());
	}

	private boolean atualizarTelaSelecaoEvento(JsonObject payload, String meuId) {
		JsonObject selecao = payload == null ? null
				: payload.getObject("visaoPublica")
						.flatMap(publica -> publica.getObject("selecaoEvento"))
						.orElse(null);
		boolean pendente = selecao != null && selecao.getBoolean("pendente").orElse(false);
		String responsavel = selecao == null ? "" : selecao.getString("responsavel").orElse("");
		boolean paraMim = pendente && (responsavel.isBlank() || meuId == null || meuId.isBlank()
				|| responsavel.equals(meuId));
		if (paraMim) {
			if (telaSelecaoEvento == null) {
				abrirTelaSelecaoEvento(payload);
			} else {
				telaSelecaoEvento.atualizar(payload);
			}
			return true;
		}
		if (telaSelecaoEvento != null) {
			fecharTelaSelecaoEvento();
		}
		return false;
	}

	void abrirTelaSelecaoEvento(JsonObject payload) {
		fecharTelasDedicadas();
		telaSelecaoEvento = comNotificador(new TelaSelecaoEvento(estado.rede()::enviarComando,
				this::fecharTelaSelecaoEvento));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaSelecaoEvento, BorderLayout.CENTER);
		telaSelecaoEvento.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaSelecaoEvento.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.SELECAO_EVENTO);
	}

	void fecharTelaSelecaoEvento() {
		TelaSelecaoEvento tela = telaSelecaoEvento;
		telaSelecaoEvento = null;
		if (tela == null) {
			return;
		}
		panel.remove(tela);
		if (tabuleiro.getParent() != panel) {
			panel.add(tabuleiro, BorderLayout.CENTER);
			tabuleiro.iniciarAnimacao();
		}
		statusLabel.setText(estado.ultimoEstadoPartida() == null ? STATUS_SEM_PARTIDA : STATUS_PADRAO);
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(telaAjudaAtual());
	}

	private void talvezAbrirTelaDraft(JsonObject payload) {
		if (payload == null) {
			return;
		}
		boolean ativo = payload.getObject("preparacao")
				.flatMap(preparacao -> preparacao.getObject("publica"))
				.flatMap(publica -> publica.getObject("draft"))
				.flatMap(draft -> draft.getBoolean("ativo"))
				.orElse(false);
		if (telaDraft != null) {
			if (ativo) {
				telaDraft.atualizar(payload);
			} else {
				fecharTelaDraft();
			}
			return;
		}
		if (ativo) {
			abrirTelaDraft(payload);
		}
	}

	private void talvezAbrirTelaSelecaoCapitaes(JsonObject payload) {
		if (payload == null) {
			return;
		}
		boolean encerrada = "ENCERRADA".equalsIgnoreCase(payload.getObject("visaoPublica")
				.flatMap(publica -> publica.getString("estado")).orElse(""));
		boolean inicial = !encerrada && pendenciaSelecaoInicial(payload);
		boolean sucessao = !encerrada && pendenciaSucessao(payload);
		if (telaSelecaoCapitaes != null) {
			if (inicial || sucessao) {
				telaSelecaoCapitaes.atualizar(payload);
			} else {
				fecharTelaSelecaoCapitaes();
			}
			return;
		}
		if (!inicial && !sucessao) {
			return;
		}
		abrirTelaSelecaoCapitaes(payload);
	}

	private static boolean pendenciaSelecaoInicial(JsonObject payload) {
		JsonObject preparacao = payload.getObject("preparacao").orElse(JsonObject.empty());
		JsonObject prepPublica = preparacao.getObject("publica").orElse(JsonObject.empty());
		if (!"LOTE_ESCOLHA".equals(prepPublica.getString("modoCapitaes").orElse(""))
				|| prepPublica.getBoolean("revelada").orElse(false)) {
			return false;
		}
		JsonObject prepPrivada = preparacao.getObject("privada").orElse(JsonObject.empty());
		JsonObject decisao = prepPrivada.getObject("decisaoPendente").orElse(null);
		return decisao != null
				&& Preparacao.ID_DECISAO_ESCOLHER_CAPITAO_NAVIO.equals(decisao.getString("id").orElse(""));
	}

	private static boolean pendenciaSucessao(JsonObject payload) {
		return payload.getObject("visaoPrivada")
				.flatMap(privada -> privada.getObject("sucessaoPendente"))
				.flatMap(sucessao -> sucessao.getBoolean("escolhaPendente"))
				.orElse(false);
	}

	void abrirTelaDraft(JsonObject payload) {
		fecharTelaResumoInicioTurno();
		descartarTelaCombate();
		if (telaSelecaoCapitaes != null) {
			telaSelecaoCapitaes.desativar();
			panel.remove(telaSelecaoCapitaes);
			telaSelecaoCapitaes = null;
		}
		if (telaDraft != null) {
			telaDraft.desativar();
			panel.remove(telaDraft);
		}
		telaDraft = comNotificador(new TelaDraft(estado.catalogo(), estado.rede()::enviarComando,
				estado.rede().barramento(), this::fecharTelaDraft));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaDraft, BorderLayout.CENTER);
		telaDraft.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaDraft.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.DRAFT);
	}

	void fecharTelaDraft() {
		TelaDraft tela = telaDraft;
		telaDraft = null;
		if (tela == null) {
			return;
		}
		tela.desativar();
		panel.remove(tela);
		if (tabuleiro.getParent() != panel) {
			panel.add(tabuleiro, BorderLayout.CENTER);
			tabuleiro.iniciarAnimacao();
		}
		statusLabel.setText(estado.ultimoEstadoPartida() == null ? STATUS_SEM_PARTIDA : STATUS_PADRAO);
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.TABULEIRO);
	}

	void abrirTelaSelecaoCapitaes(JsonObject payload) {
		fecharTelaResumoInicioTurno();
		descartarTelaCombate();
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		if (telaSelecaoCapitaes != null) {
			telaSelecaoCapitaes.desativar();
			panel.remove(telaSelecaoCapitaes);
		}
		telaSelecaoCapitaes = comNotificador(new TelaSelecaoCapitaes(estado.catalogo(),
				estado.rede()::enviarComando, estado.rede().barramento(), this::fecharTelaSelecaoCapitaes));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaSelecaoCapitaes, BorderLayout.CENTER);
		telaSelecaoCapitaes.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaSelecaoCapitaes.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.SELECAO_CAPITAES);
	}

	void fecharTelaSelecaoCapitaes() {
		TelaSelecaoCapitaes tela = telaSelecaoCapitaes;
		telaSelecaoCapitaes = null;
		if (tela == null) {
			return;
		}
		tela.desativar();
		panel.remove(tela);
		if (tabuleiro.getParent() != panel) {
			panel.add(tabuleiro, BorderLayout.CENTER);
			tabuleiro.iniciarAnimacao();
		}
		statusLabel.setText(estado.ultimoEstadoPartida() == null ? STATUS_SEM_PARTIDA : STATUS_PADRAO);
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.TABULEIRO);
	}

	private void talvezAbrirResumoInicioTurno(JsonObject payload) {
		if (payload == null || telaResumoInicioTurno != null) {
			return;
		}
		if (telaComercio != null || telaAtaque != null || telaCombate != null
				|| telaRelatorio != null || telaRecrutamento != null
				|| telaResolucaoRumor != null || telaResolucaoMissao != null
				|| telaSelecaoCapitaes != null) {
			return;
		}
		JsonObject privada = payload.getObject("visaoPrivada").orElse(JsonObject.empty());
		JsonObject resumo = privada.getObject("resumoTurno").orElse(null);
		if (resumo == null || resumo.isEmpty() || resumo.getBoolean("lido").orElse(false)) {
			return;
		}
		JsonObject publica = payload.getObject("visaoPublica").orElse(JsonObject.empty());
		if ("ENCERRADA".equalsIgnoreCase(publica.getString("estado").orElse(""))) {
			return;
		}
		String meuId = privada.getString("jogador").orElse("");
		if (meuId.isBlank()) {
			ClientePartida cliente = estado.rede().cliente();
			meuId = cliente == null || cliente.idJogador() == null ? "" : cliente.idJogador();
		}
		String jogadorAtivo = publica.getString("jogadorAtivo").orElse("");
		if (meuId.isBlank() || !meuId.equals(jogadorAtivo)) {
			return;
		}
		if (decisaoPendenteDoJogador(payload, meuId)) {
			return;
		}
		String resumoId = resumo.getString("id").orElse("");
		if (resumoId.isBlank() || resumoId.equals(ultimoResumoMostradoId)) {
			return;
		}
		abrirTelaResumoInicioTurno(payload);
	}

	private static boolean decisaoPendenteDoJogador(JsonObject payload, String meuId) {
		JsonObject decisao = payload.getObject("decisaoPendente").orElse(null);
		if (decisao == null || decisao.isEmpty()) {
			decisao = payload.getObject("visaoPrivada")
					.flatMap(privada -> privada.getObject("decisaoPendente")).orElse(null);
		}
		if (decisao != null && !decisao.isEmpty()) {
			String jogador = decisao.getString("jogador").orElse("");
			return jogador.isBlank() || jogador.equals(meuId);
		}
		String aguardando = payload.getObject("visaoPublica")
				.flatMap(publica -> publica.getString("aguardandoDecisaoDe")).orElse("");
		return !aguardando.isBlank() && aguardando.equals(meuId);
	}

	void abrirTelaResumoInicioTurno(JsonObject payload) {
		if (telaResumoInicioTurno != null) {
			telaResumoInicioTurno.desativar();
			panel.remove(telaResumoInicioTurno);
		}
		fecharTelasDedicadasExcetoResumo();
		telaResumoInicioTurno = new TelaResumoInicioTurno(estado.catalogo(),
				this::confirmarResumoInicioTurno, estado.rede().barramento());
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaResumoInicioTurno, BorderLayout.CENTER);
		telaResumoInicioTurno.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaResumoInicioTurno.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RESUMO_TURNO);
	}

	private void fecharTelasDedicadasExcetoResumo() {
		if (telaResolucaoGloria != null) {
			telaResolucaoGloria.desativar();
			panel.remove(telaResolucaoGloria);
			telaResolucaoGloria = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		if (telaSelecaoCapitaes != null) {
			telaSelecaoCapitaes.desativar();
			panel.remove(telaSelecaoCapitaes);
			telaSelecaoCapitaes = null;
		}
		if (telaSelecaoEvento != null) {
			panel.remove(telaSelecaoEvento);
			telaSelecaoEvento = null;
		}
	}

	void confirmarResumoInicioTurno() {
		TelaResumoInicioTurno tela = telaResumoInicioTurno;
		if (tela == null) {
			return;
		}
		String resumoId = tela.resumoId();
		if (!resumoId.isBlank()) {
			ultimoResumoMostradoId = resumoId;
		}
		enviarConfirmacaoResumo(resumoId);
		voltarAoTabuleiro();
	}

	private void enviarConfirmacaoResumo(String resumoId) {
		JsonObject.Builder comando = JsonObject.builder().put("acao", Partida.ACAO_CONFIRMAR_RESUMO);
		if (resumoId != null && !resumoId.isBlank()) {
			comando.put("resumoId", resumoId);
		}
		JsonObject payload = comando.build();
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			try {
				acoes.enviarComandoDireto(payload);
			} catch (Exception e) {
				log.debug("Falha ao enviar confirmação do resumo", e);
			}
			return;
		}
		enviarComandoMenu(payload);
	}

	private void fecharTelaResumoInicioTurno() {
		if (telaResumoInicioTurno == null) {
			return;
		}
		telaResumoInicioTurno.desativar();
		panel.remove(telaResumoInicioTurno);
		telaResumoInicioTurno = null;
	}

	private static Set<String> extrairAtividadesPorto(JsonObject payload) {
		if (payload == null) {
			return Set.of();
		}
		JsonObject porto = payload.getObject("visaoPrivada")
				.flatMap(privada -> privada.getObject("porto")).orElse(null);
		if (porto == null) {
			return Set.of();
		}
		Set<String> atividades = new LinkedHashSet<>();
		for (JsonValue valor : porto.getArray("atividadesUtilizadas").orElse(JsonArray.empty()).values()) {
			if (valor instanceof JsonString texto && !texto.value().isBlank()) {
				atividades.add(texto.value());
			} else if (valor != null) {
				String texto = String.valueOf(valor.toJavaObject());
				if (!texto.isBlank() && !"null".equals(texto)) {
					atividades.add(texto);
				}
			}
		}
		return Set.copyOf(atividades);
	}

	private static JsonObject decisaoMercantePendente(JsonObject payload) {
		if (payload == null) {
			return null;
		}
		JsonObject decisao = payload.getObject("decisaoPendente").orElse(null);
		if (decisao == null) {
			decisao = payload.getObject("visaoPrivada")
					.flatMap(privada -> privada.getObject("decisaoPendente")).orElse(null);
		}
		if (decisao == null) {
			return null;
		}
		String id = decisao.getString("id").orElse("");
		return id.startsWith("MERCANTE_") ? decisao : null;
	}

	private void atualizarTelaCombate(JsonObject payload) {
		if (payload == null) {
			return;
		}
		JsonObject publica = payload.getObject("visaoPublica").orElse(JsonObject.empty());
		JsonObject combate = publica.getObject("combate").orElse(JsonObject.empty());
		boolean emCombate = publica.getBoolean("emCombate").orElse(false);
		if (combate.isEmpty()) {
			return;
		}
		String meuId = payload.getObject("visaoPrivada")
				.flatMap(privada -> privada.getString("jogador")).orElse("");
		if (meuId.isBlank()) {
			ClientePartida cliente = estado.rede().cliente();
			meuId = cliente == null || cliente.idJogador() == null ? "" : cliente.idJogador();
		}
		String papel = combate.getString("papel").orElse("");
		if (papel.isBlank() && !meuId.isBlank()) {
			if (meuId.equals(combate.getString("agressor").orElse(""))) {
				papel = "AGRESSOR";
			} else if (meuId.equals(combate.getString("defensor").orElse(""))) {
				papel = "DEFENSOR";
			}
		}
		boolean participante = "AGRESSOR".equals(papel) || "DEFENSOR".equals(papel)
				|| "CONTROLADOR_NPC".equals(papel);
		if (telaCombate != null) {
			telaCombate.atualizar(payload);
			statusLabel.setText(telaCombate.statusRodape());
			return;
		}
		if (!participante) {
			return;
		}
		int numero = combate.getNumber("numero").map(BigDecimal::intValue).orElse(0);
		if (numero != ultimoNumeroCombateVisto) {
			ultimoNumeroCombateVisto = numero;
			combateOcultoNumero = 0;
			decisaoCombateIgnorada = "";
			combateResultadoIgnorado = "";
		}
		boolean encerrado = !emCombate || combate.getBoolean("encerrado").orElse(true);
		if (encerrado) {
			String assinatura = "encerrado:" + numero + ":" + combate.getString("agressor").orElse("")
					+ ":" + combate.getString("defensor").orElse("") + ":"
					+ combate.getString("desfecho").orElse("");
			if (assinatura.equals(combateResultadoIgnorado)) {
				return;
			}
			abrirTelaCombate(payload);
			return;
		}
		String decisaoCombate = decisaoCombateId(payload);
		if (!decisaoCombate.isBlank() && decisaoCombate.equals(decisaoCombateIgnorada)) {
			return;
		}
		if (decisaoCombate.isBlank() && combateOcultoNumero == numero) {
			return;
		}
		abrirTelaCombate(payload);
	}

	private static String decisaoCombateId(JsonObject payload) {
		if (payload == null) {
			return "";
		}
		JsonObject decisao = payload.getObject("decisaoPendente").orElse(null);
		if (decisao == null || decisao.isEmpty()) {
			decisao = payload.getObject("visaoPrivada")
					.flatMap(privada -> privada.getObject("decisaoPendente")).orElse(null);
		}
		if (decisao == null) {
			return "";
		}
		String id = decisao.getString("id").orElse("");
		return id.startsWith("COMBATE_") ? id : "";
	}

	void abrirTelaCombate(JsonObject payload) {
		fecharTelaResumoInicioTurno();
		descartarTelaCombate();
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaCombate = comNotificador(new TelaCombate(estado.catalogo(), estado.rede()::enviarComando,
				estado.rede().barramento(), this::fecharTelaCombate));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaCombate, BorderLayout.CENTER);
		telaCombate.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		statusLabel.setText(telaCombate.statusRodape());
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.COMBATE);
	}

	private void fecharTelaCombate() {
		TelaCombate tela = telaCombate;
		if (tela != null) {
			if (tela.emResultado()) {
				JsonObject publica = estado.ultimoEstadoPartida() == null ? JsonObject.empty()
						: estado.ultimoEstadoPartida().getObject("visaoPublica")
								.orElse(JsonObject.empty());
				JsonObject combate = publica.getObject("combate").orElse(JsonObject.empty());
				combateResultadoIgnorado = "encerrado:" + tela.numeroCombate() + ":"
						+ combate.getString("agressor").orElse("") + ":"
						+ combate.getString("defensor").orElse("") + ":"
						+ combate.getString("desfecho").orElse("");
			} else {
				combateOcultoNumero = tela.numeroCombate();
				decisaoCombateIgnorada = tela.decisaoIdAtual();
			}
		}
		voltarAoTabuleiro();
		JsonObject ultimo = estado.ultimoEstadoPartida();
		if (ultimo != null) {
			talvezAbrirResumoInicioTurno(ultimo);
		}
	}

	private void descartarTelaCombate() {
		if (telaCombate != null) {
			telaCombate.desativar();
			panel.remove(telaCombate);
			telaCombate = null;
		}
	}

	private void atualizarTelaAtaque(JsonObject payload) {
		if (telaAtaque != null) {
			return;
		}
		JsonObject decisao = decisaoMercantePendente(payload);
		if (decisao == null) {
			decisaoMercanteIgnorada = "";
			return;
		}
		if (telaComercio != null || telaCombate != null || telaRelatorio != null
				|| telaRecrutamento != null || telaResolucaoRumor != null
				|| telaResolucaoMissao != null || telaResumoInicioTurno != null) {
			return;
		}
		String id = decisao.getString("id").orElse("");
		if (id.isBlank() || id.equals(decisaoMercanteIgnorada)) {
			return;
		}
		abrirTelaAtaqueMercante(payload);
	}

	void abrirTelaAtaqueMercante(JsonObject payload) {
		fecharTelaResumoInicioTurno();
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaAtaque = comNotificador(new TelaAtaqueMercante(estado.catalogo(),
				estado.rede()::enviarComando, estado.rede().barramento(), this::voltarAoTabuleiro));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaAtaque, BorderLayout.CENTER);
		statusLabel.setText("Ataque mercante em andamento — resolva a decisão ou desista para voltar ao tabuleiro.");
		telaAtaque.iniciar(payload != null ? payload : estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.ATAQUE_MERCANTE);
	}

	private Map<String, String> extrairNomesJogadores(JsonObject payload) {
		LinkedHashMap<String, String> nomes = new LinkedHashMap<>();
		lerParticipantes(estado.ultimoEstadoSala(), nomes);
		JsonObject sala = payload == null ? null : payload.getObject("sala").orElse(null);
		lerParticipantes(sala, nomes);
		ClientePartida cliente = estado.rede().cliente();
		if (cliente != null && cliente.idJogador() != null && !cliente.idJogador().isBlank()
				&& cliente.nome() != null && !cliente.nome().isBlank()) {
			nomes.putIfAbsent(cliente.idJogador(), cliente.nome());
		}
		return nomes;
	}

	private static void lerParticipantes(JsonObject sala, Map<String, String> nomes) {
		if (sala == null) {
			return;
		}
		for (JsonValue valor : sala.getArray("participantes").orElse(JsonArray.empty()).values()) {
			if (!(valor instanceof JsonObject participante)) {
				continue;
			}
			String id = participante.getString("id").orElse("");
			String nome = participante.getString("nome").orElse("");
			if (!id.isBlank() && !nome.isBlank()) {
				nomes.put(id, nome);
			}
		}
	}

	private void aplicarEstadoCache() {
		JsonObject partida = estado.ultimoEstadoPartida();
		if (partida != null) {
			atualizarVisaoPartida(partida);
		} else {
			tabuleiro.limparVisao();
			statusLabel.setText(STATUS_SEM_PARTIDA);
		}
	}

	private void definirTelaAjuda(AjudaContextual.Tela tela) {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.definirTelaAtiva(tela);
		}
	}

	private AjudaContextual.Tela telaAjudaAtual() {
		if (telaSelecaoEvento != null) {
			return AjudaContextual.Tela.SELECAO_EVENTO;
		}
		if (telaDraft != null) {
			return AjudaContextual.Tela.DRAFT;
		}
		if (telaSelecaoCapitaes != null) {
			return AjudaContextual.Tela.SELECAO_CAPITAES;
		}
		if (telaResumoInicioTurno != null) {
			return AjudaContextual.Tela.RESUMO_TURNO;
		}
		if (telaCombate != null) {
			return AjudaContextual.Tela.COMBATE;
		}
		if (telaAtaque != null) {
			return AjudaContextual.Tela.ATAQUE_MERCANTE;
		}
		if (telaRelatorio != null) {
			return AjudaContextual.Tela.RELATORIO_MISSAO;
		}
		if (telaRecrutamento != null) {
			return AjudaContextual.Tela.RECRUTAMENTO;
		}
		if (telaResolucaoRumor != null) {
			return AjudaContextual.Tela.RESOLUCAO_RUMOR;
		}
		if (telaResolucaoMissao != null) {
			return AjudaContextual.Tela.RESOLUCAO_MISSAO;
		}
		if (telaComercio instanceof TelaCompraMercadoria) {
			return AjudaContextual.Tela.COMPRA;
		}
		if (telaComercio instanceof TelaVendaMercadoria) {
			return AjudaContextual.Tela.VENDA;
		}
		if (telaComercio instanceof TelaEstaleiro) {
			return AjudaContextual.Tela.ESTALEIRO;
		}
		if (telaComercio instanceof TelaObterRumor) {
			return AjudaContextual.Tela.OBTER_RUMOR;
		}
		if (telaComercio instanceof TelaEnterrarOuro) {
			return AjudaContextual.Tela.ENTERRAR_OURO;
		}
		return AjudaContextual.Tela.TABULEIRO;
	}

	private void iniciarOuvinte() {
		if (ouvindo) {
			return;
		}
		if (ouvintePartida == null) {
			ouvintePartida = new BarramentoRede.Ouvinte() {
				@Override
				public void aoReceber(Envelope envelope) {
					if (envelope.tipo() == TipoMensagem.ESTADO_PARTIDA) {
						atualizarVisaoPartida(envelope.payload());
					} else if (rotaPendente != null && envelope.tipo() == TipoMensagem.RESULTADO_COMANDO) {
						JsonObject resultado = envelope.payload().getObject("resultado").orElse(JsonObject.empty());
						String zona = resultado.getObject("destino")
								.flatMap(destino -> destino.getString("zona")).orElse("");
						if (Partida.ACAO_MOVER.equals(resultado.getString("acao").orElse(""))
								&& rotaPendente.zonas.get(rotaPendente.indice).equals(zona)) {
							rotaPendente.resposta = envelope.payload();
							verificarProximoTrecho();
						}
					} else if (rotaPendente != null && envelope.tipo() == TipoMensagem.ERRO) {
						interromperRota(envelope.payload().getString("mensagem").orElse("Movimento recusado."));
					}
				}

				@Override
				public void aoMudarEstado(BarramentoRede.EstadoConexao conexao, String detalhe) {
					if (rotaPendente != null && conexao != BarramentoRede.EstadoConexao.CONECTADO) {
						interromperRota("Movimento interrompido: conexão indisponível. " + detalhe);
					}
				}
			};
		}
		estado.rede().barramento().adicionarOuvinte(ouvintePartida);
		ouvindo = true;
	}

	private void pararOuvinte() {
		if (!ouvindo || ouvintePartida == null) {
			return;
		}
		estado.rede().barramento().removerOuvinte(ouvintePartida);
		ouvindo = false;
	}

	private void executarMoverMenu(MenuAcoesFlutuante.OpcaoMover destino) {
		if (destino == null || rotaPendente != null) {
			return;
		}
		String origem = tabuleiro.contextoMenuAtual().zona();
		if (!tabuleiro.modoTeste()) {
			if (GraphicsEnvironment.isHeadless()) {
				mostrarAvisoStatus("Não é possível confirmar o movimento sem interface gráfica.");
				return;
			}
			int confirmacao = JOptionPane.showConfirmDialog(panel,
					"Mover para " + destino.rotulo() + "?\nCusto: até " + destino.rota().size()
							+ (destino.rota().size() == 1 ? " ação." : " ações."),
					"Confirmar movimento", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
			if (confirmacao != JOptionPane.YES_OPTION) {
				return;
			}
		}
		MenuAcoesFlutuante.Contexto contexto = tabuleiro.contextoMenuAtual();
		if (!contexto.podeConsumirAcao() || contexto.emPorto() || !origem.equals(contexto.zona())
				|| !rotaDisponivel(contexto.destinos(), destino.rota(), 0)) {
			mostrarAvisoStatus("A rota não está mais disponível. Escolha o destino novamente.");
			return;
		}
		ClientePartida cliente = estado.rede().cliente();
		if (!estado.rede().ativa() || cliente == null || cliente.idJogador() == null) {
			mostrarAvisoStatus("Sem conexão ativa para mover o navio.");
			return;
		}
		rotaPendente = new RotaPendente(destino.rota(), cliente.idJogador());
		tabuleiro.definirMovimentoEmAndamento(true);
		enviarProximoTrecho();
	}

	private static boolean rotaDisponivel(List<MenuAcoesFlutuante.OpcaoMover> opcoes, List<String> rota,
			int indice) {
		if (indice >= rota.size()) {
			return false;
		}
		for (MenuAcoesFlutuante.OpcaoMover opcao : opcoes) {
			if (opcao.zona().equals(rota.get(indice))) {
				return indice == rota.size() - 1 || rotaDisponivel(opcao.proximas(), rota, indice + 1);
			}
		}
		return false;
	}

	private void enviarProximoTrecho() {
		RotaPendente rota = rotaPendente;
		if (rota == null) {
			return;
		}
		rota.sequencia = 0;
		rota.resposta = null;
		rota.estado = null;
		String zona = rota.zonas.get(rota.indice);
		JsonObject comando = JsonObject.builder().put("acao", Partida.ACAO_MOVER).put("zona", zona).build();
		prazoMovimento.setRepeats(false);
		prazoMovimento.restart();
		Thread.ofVirtual().name("mermar-rota").start(() -> {
			try {
				Envelope enviado = estado.rede().enviarComando(comando);
				SwingUtilities.invokeLater(() -> {
					if (rotaPendente == rota) {
						rota.sequencia = enviado.sequencia();
						verificarProximoTrecho();
					}
				});
			} catch (java.io.IOException e) {
				SwingUtilities.invokeLater(() -> {
					if (rotaPendente == rota) {
						interromperRota("Falha ao enviar movimento: " + e.getMessage());
					}
				});
			}
		});
	}

	private void verificarProximoTrecho() {
		RotaPendente rota = rotaPendente;
		if (rota == null || rota.sequencia == 0 || rota.resposta == null || rota.estado == null
				|| tabuleiro.animandoMovimento()) {
			return;
		}
		long sequencia = rota.resposta.getNumber("sequencia").map(Number::longValue).orElse(0L);
		if (sequencia != rota.sequencia) {
			rota.resposta = null;
			rota.estado = null;
			return;
		}
		JsonObject resultado = rota.resposta.getObject("resultado").orElse(JsonObject.empty());
		JsonObject publica = rota.estado.getObject("visaoPublica").orElse(JsonObject.empty());
		String zonaAtual = publica.getObject("posicoes").flatMap(posicoes -> posicoes.getObject(rota.jogador))
				.flatMap(posicao -> posicao.getString("zona")).orElse("");
		String zonaEsperada = rota.zonas.get(rota.indice);
		if (!rota.resposta.getBoolean("aplicado").orElse(false)
				|| !resultado.getBoolean("sucesso").orElse(true) || !zonaEsperada.equals(zonaAtual)) {
			interromperRota("Movimento interrompido: o navio não alcançou " + zonaEsperada + ".");
			return;
		}
		rota.indice++;
		if (rota.indice == rota.zonas.size()) {
			finalizarRota();
			return;
		}
		boolean interrompido = resultado.getBoolean("movimentoInterrompido").orElse(false)
				|| publica.getBoolean("emCombate").orElse(false)
				|| !publica.getString("aguardandoJogador").orElse("").isBlank()
				|| !publica.getString("aguardandoDecisaoDe").orElse("").isBlank()
				|| !rota.jogador.equals(publica.getString("jogadorAtivo").orElse(""))
				|| publica.getNumber("acoesRestantes").map(Number::intValue).orElse(0) <= 0
				|| "ENCERRADA".equals(publica.getString("estado").orElse(""));
		if (interrompido) {
			finalizarRota();
			String mensagem = "Rota interrompida em " + zonaAtual + " após " + rota.indice + " ação(ões).";
			statusLabel.setText(mensagem);
			estado.notificador().aviso(mensagem);
			return;
		}
		enviarProximoTrecho();
	}

	private void interromperRota(String mensagem) {
		finalizarRota();
		mostrarAvisoStatus(mensagem);
	}

	private void finalizarRota() {
		prazoMovimento.stop();
		rotaPendente = null;
		tabuleiro.definirMovimentoEmAndamento(false);
	}

	private void executarRastrearMenu(String alvo) {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarRastrearMenu(alvo);
			return;
		}
		JsonObject.Builder comando = JsonObject.builder().put("acao", Partida.ACAO_RASTREAR);
		if (alvo != null && !alvo.isBlank()) {
			comando.put("alvo", alvo.trim());
		}
		enviarComandoMenu(comando.build());
	}

	private void executarAtracarMenu(String zona, String porto) {
		if (zona == null || zona.isBlank() || porto == null || porto.isBlank()) {
			return;
		}
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarAtracarMenu(zona, porto);
			return;
		}
		enviarComandoMenu(JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona)
				.put("porto", porto)
				.build());
	}

	private void executarDesatracarMenu(String zona) {
		if (zona == null || zona.isBlank()) {
			return;
		}
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarDesatracarMenu(zona);
			return;
		}
		enviarComandoMenu(JsonObject.builder()
				.put("acao", Partida.ACAO_MOVER)
				.put("zona", zona)
				.build());
	}

	private void executarResolverDecisaoMenu(String decisaoId, String opcao) {
		if (decisaoId == null || decisaoId.isBlank() || opcao == null || opcao.isBlank()) {
			return;
		}
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarResolverDecisaoMenu(decisaoId, opcao);
			return;
		}
		enviarComandoMenu(JsonObject.builder()
				.put("acao", Partida.ACAO_RESOLVER_DECISAO)
				.put("decisaoId", decisaoId)
				.put("opcao", opcao)
				.build());
	}

	private void executarPassarMenu() {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarPassarMenu();
			return;
		}
		enviarComandoMenu(JsonObject.builder().put("acao", Partida.ACAO_PASSAR).build());
	}

	private void executarPortoMenu(String atividade) {
		String normalizada = atividade == null ? "" : atividade.trim().toUpperCase(Locale.ROOT);
		if (AcaoPorto.ATIVIDADE_COMPRAR.equals(normalizada)) {
			abrirTelaCompra();
			return;
		}
		if (AcaoPorto.ATIVIDADE_VENDER.equals(normalizada)) {
			abrirTelaVenda();
			return;
		}
		if (AcaoPorto.ATIVIDADE_ESTALEIRO.equals(normalizada)) {
			abrirTelaEstaleiro();
			return;
		}
		if (AcaoPorto.ATIVIDADE_RECRUTAR.equals(normalizada)) {
			abrirTelaRecrutamento();
			return;
		}
		if (AcaoPorto.ATIVIDADE_RUMOR.equals(normalizada)) {
			abrirTelaObterRumor();
			return;
		}
		if (AcaoPorto.ATIVIDADE_MISSAO.equals(normalizada)) {
			executarReivindicarMissaoMenu(null);
			return;
		}
		if (AcaoPorto.ATIVIDADE_ENTERRAR_OURO.equals(normalizada)) {
			abrirTelaEnterrarOuro();
			return;
		}
		abrirModalAcaoPorto(atividade);
	}

	void executarReivindicarMissaoMenu(String missaoId) {
		String id = missaoId == null ? "" : missaoId.trim();
		if (id.isBlank()) {
			List<MenuAcoesFlutuante.OpcaoMissao> missoes = tabuleiro.contextoMenuAtual().missoesPorto();
			if (missoes.size() != 1) {
				return;
			}
			id = missoes.get(0).id();
		}
		abrirTelaRelatorioMissao(id);
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarReivindicarMissaoMenu(id);
			return;
		}
		enviarComandoMenu(JsonObject.builder()
				.put("acao", Partida.ACAO_PORTO)
				.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
				.put("operacao", "REIVINDICAR")
				.put("missao", id)
				.build());
	}

	void abrirTelaRelatorioMissao(String missaoId) {
		if (missaoId == null || missaoId.isBlank()) {
			return;
		}
		fecharTelaResumoInicioTurno();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaRelatorio = comNotificador(new TelaRelatorioMissao(estado.catalogo(),
				estado.rede()::enviarComando, estado.rede().barramento(), this::voltarAoTabuleiro,
				missaoId));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaRelatorio, BorderLayout.CENTER);
		telaRelatorio.iniciar(estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaRelatorio.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RELATORIO_MISSAO);
	}

	void abrirTelaResolucaoRumor() {
		JsonObject payload = estado.ultimoEstadoPartida();
		JsonObject rumor = payload == null ? null
				: payload.getObject("visaoPrivada")
						.flatMap(privada -> privada.getObject("recursos"))
						.flatMap(recursos -> recursos.getObject("rumor")).orElse(null);
		abrirTelaResolucaoRumor(rumor);
	}

	void abrirTelaResolucaoGloria(String cartaId) {
		if (cartaId == null || cartaId.isBlank()) {
			return;
		}
		voltarAoTabuleiro();
		telaResolucaoGloria = comNotificador(new TelaResolucaoGloria(estado.catalogo(), cartaId,
				estado.rede()::enviarComando, estado.rede().barramento(), this::voltarAoTabuleiro));
		tabuleiro.pararAnimacao();
		panel.remove(tabuleiro);
		panel.add(telaResolucaoGloria, BorderLayout.CENTER);
		telaResolucaoGloria.iniciar(estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
	}

	void abrirTelaResolucaoRumor(JsonObject rumor) {
		if (rumor == null || rumor.isEmpty()) {
			return;
		}
		fecharTelaResumoInicioTurno();
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		telaResolucaoRumor = comNotificador(new TelaResolucaoRumor(estado.catalogo(),
				estado.rede()::enviarComando, estado.rede().barramento(), this::voltarAoTabuleiro));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaResolucaoRumor, BorderLayout.CENTER);
		telaResolucaoRumor.iniciar(estado.ultimoEstadoPartida(), rumor);
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaResolucaoRumor.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RESOLUCAO_RUMOR);
		enviarComandoResolverRumor(rumor);
	}

	private void enviarComandoResolverRumor(JsonObject rumor) {
		String acao = rumor.getString("acao").orElse("").trim().toUpperCase(Locale.ROOT);
		String rumorId = rumor.getString("id").orElse("");
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarResolverRumorMenu(acao, rumorId);
			return;
		}
		JsonObject.Builder comando;
		if ("RASTREAR".equals(acao)) {
			comando = JsonObject.builder().put("acao", Partida.ACAO_RASTREAR).put("investigarRumor", true);
			if (!rumorId.isBlank()) {
				comando.put("rumor", rumorId);
			}
		} else {
			comando = JsonObject.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_RUMOR).put("operacao", "INVESTIGAR");
		}
		enviarComandoMenu(comando.build());
	}

	private void resolverMissaoPelaCarta() {
		if (tabuleiro.getParent() != panel) {
			mostrarAvisoStatus("Volte ao mapa antes de executar a ação da missão.");
			return;
		}
		MenuAcoesFlutuante.Contexto contexto = tabuleiro.contextoMenuAtual();
		if (!contexto.podeResolverMissaoNoPorto()) {
			String motivo = contexto.motivoResolverMissao();
			mostrarAvisoStatus(motivo.isBlank() ? "A ação da missão exige estar em um porto válido." : motivo);
			return;
		}
		abrirTelaResolucaoMissao();
	}

	void abrirTelaResolucaoMissao() {
		JsonObject payload = estado.ultimoEstadoPartida();
		JsonObject missao = payload == null ? null
				: payload.getObject("visaoPrivada")
						.flatMap(privada -> privada.getObject("recursos"))
						.flatMap(recursos -> recursos.getObject("missao")).orElse(null);
		abrirTelaResolucaoMissao(missao);
	}

	void abrirTelaResolucaoMissao(JsonObject missao) {
		if (missao == null || missao.isEmpty()) {
			return;
		}
		fecharTelaResumoInicioTurno();
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		telaResolucaoMissao = comNotificador(new TelaResolucaoMissao(estado.catalogo(),
				estado.rede()::enviarComando, estado.rede().barramento(), this::voltarAoTabuleiro));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaResolucaoMissao, BorderLayout.CENTER);
		telaResolucaoMissao.iniciar(estado.ultimoEstadoPartida(), missao);
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaResolucaoMissao.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RESOLUCAO_MISSAO);
		enviarComandoResolverMissao(missao);
	}

	private void enviarComandoResolverMissao(JsonObject missao) {
		String conclusao = missao.getString("conclusao").orElse("").trim().toUpperCase(Locale.ROOT);
		String missaoId = missao.getString("id").orElse("");
		int postos = missao.getNumber("postosEstabelecidos").map(BigDecimal::intValue).orElse(0);
		int necessarios = missao.getNumber("postosNecessarios").map(BigDecimal::intValue).orElse(0);
		String operacao = "PROGRESSO_EM_PORTOS".equals(conclusao) && necessarios > 0 && postos < necessarios
				? "PROGRESSO" : "CONCLUIR";
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			acoes.acionarResolverMissaoMenu(conclusao, missaoId, operacao);
			return;
		}
		JsonObject comando;
		if ("RASTREAR_NO_MAR".equals(conclusao)) {
			comando = JsonObject.builder().put("acao", Partida.ACAO_RASTREAR).build();
		} else {
			comando = JsonObject.builder().put("acao", Partida.ACAO_PORTO)
					.put("atividade", AcaoPorto.ATIVIDADE_MISSAO)
					.put("operacao", operacao)
					.put("missao", missaoId)
					.build();
		}
		enviarComandoMenu(comando);
	}

	void abrirTelaRecrutamento() {
		fecharTelaResumoInicioTurno();
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
		}
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaRecrutamento = comNotificador(new TelaRecrutamentoTripulacao(estado.catalogo(),
				enviadorTela(), estado.rede().barramento(), this::voltarAoTabuleiro));
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaRecrutamento, BorderLayout.CENTER);
		telaRecrutamento.iniciar(estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaRecrutamento.statusRodape());
		definirTelaAjuda(AjudaContextual.Tela.RECRUTAMENTO);
	}

	private TelaRecrutamentoTripulacao.Enviador enviadorTela() {
		AcoesPanel acoes = estado.acoesPanel();
		if (acoes != null) {
			return acoes::enviarComandoDireto;
		}
		return estado.rede()::enviarComando;
	}

	void abrirTelaCompra() {
		mostrarTelaComercio(comNotificador(new TelaCompraMercadoria(estado.catalogo(),
				estado.rede()::enviarComando, estado.rede().barramento(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.COMPRA);
	}

	void abrirTelaVenda() {
		if (!TelaVendaMercadoria.temMercadoriaParaVender(estado.ultimoEstadoPartida())) {
			mostrarAvisoStatus("Porão vazio — não há mercadorias para vender neste porto.");
			return;
		}
		mostrarTelaComercio(comNotificador(new TelaVendaMercadoria(estado.catalogo(),
				estado.rede()::enviarComando, estado.rede().barramento(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.VENDA);
	}

	void abrirTelaEstaleiro() {
		mostrarTelaComercio(comNotificador(new TelaEstaleiro(estado.catalogo(),
				estado.rede()::enviarComando, estado.rede().barramento(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.ESTALEIRO);
	}

	void abrirTelaObterRumor() {
		mostrarTelaComercio(comNotificador(new TelaObterRumor(estado.catalogo(), enviadorTela(),
				estado.rede().barramento(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.OBTER_RUMOR);
	}

	void abrirTelaEnterrarOuro() {
		mostrarTelaComercio(comNotificador(new TelaEnterrarOuro(estado.catalogo(), enviadorTela(),
				estado.rede().barramento(), this::voltarAoTabuleiro)));
		definirTelaAjuda(AjudaContextual.Tela.ENTERRAR_OURO);
	}

	private void mostrarTelaComercio(TelaComercioPorto tela) {
		if (tela == null) {
			return;
		}
		fecharTelaResumoInicioTurno();
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		telaComercio = tela;
		tabuleiro.pararAnimacao();
		if (tabuleiro.getParent() == panel) {
			panel.remove(tabuleiro);
		}
		panel.add(telaComercio, BorderLayout.CENTER);
		telaComercio.iniciar(estado.ultimoEstadoPartida());
		panel.revalidate();
		panel.repaint();
		statusLabel.setText(telaComercio.statusRodape());
	}

	void voltarAoTabuleiro() {
		if (telaResolucaoGloria != null) {
			telaResolucaoGloria.desativar();
			panel.remove(telaResolucaoGloria);
			telaResolucaoGloria = null;
		}
		TelaComercioPorto comercio = telaComercio;
		telaComercio = null;
		TelaAtaqueMercante ataque = telaAtaque;
		telaAtaque = null;
		TelaCombate combate = telaCombate;
		telaCombate = null;
		TelaRelatorioMissao relatorio = telaRelatorio;
		telaRelatorio = null;
		TelaRecrutamentoTripulacao recrutamento = telaRecrutamento;
		telaRecrutamento = null;
		TelaResolucaoRumor resolucaoRumor = telaResolucaoRumor;
		telaResolucaoRumor = null;
		TelaResolucaoMissao resolucaoMissao = telaResolucaoMissao;
		telaResolucaoMissao = null;
		TelaResumoInicioTurno resumo = telaResumoInicioTurno;
		telaResumoInicioTurno = null;
		if (resumo != null) {
			resumo.desativar();
			panel.remove(resumo);
		}
		TelaSelecaoCapitaes selecaoCapitaes = telaSelecaoCapitaes;
		telaSelecaoCapitaes = null;
		if (selecaoCapitaes != null) {
			selecaoCapitaes.desativar();
			panel.remove(selecaoCapitaes);
		}
		TelaDraft draft = telaDraft;
		telaDraft = null;
		if (draft != null) {
			draft.desativar();
			panel.remove(draft);
		}
		TelaSelecaoEvento selecaoEvento = telaSelecaoEvento;
		telaSelecaoEvento = null;
		if (selecaoEvento != null) {
			panel.remove(selecaoEvento);
		}
		if (resolucaoMissao != null) {
			resolucaoMissao.desativar();
			panel.remove(resolucaoMissao);
		}
		if (resolucaoRumor != null) {
			resolucaoRumor.desativar();
			panel.remove(resolucaoRumor);
		}
		if (recrutamento != null) {
			recrutamento.desativar();
			panel.remove(recrutamento);
		}
		if (relatorio != null) {
			relatorio.desativar();
			panel.remove(relatorio);
		}
		if (ataque != null) {
			String id = ataque.decisaoIdAtual();
			if (!id.isBlank()) {
				decisaoMercanteIgnorada = id;
			}
			ataque.desativar();
			panel.remove(ataque);
		}
		if (combate != null) {
			combate.desativar();
			panel.remove(combate);
		}
		if (comercio != null) {
			comercio.desativar();
			panel.remove(comercio);
		}
		if (tabuleiro.getParent() != panel) {
			panel.add(tabuleiro, BorderLayout.CENTER);
		}
		tabuleiro.iniciarAnimacao();
		statusLabel.setText(estado.ultimoEstadoPartida() == null ? STATUS_SEM_PARTIDA : STATUS_PADRAO);
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.TABULEIRO);
	}

	private void fecharTelasDedicadas() {
		if (telaResolucaoGloria != null) {
			telaResolucaoGloria.desativar();
			panel.remove(telaResolucaoGloria);
			telaResolucaoGloria = null;
		}
		if (telaComercio != null) {
			telaComercio.desativar();
			panel.remove(telaComercio);
			telaComercio = null;
		}
		if (telaAtaque != null) {
			telaAtaque.desativar();
			panel.remove(telaAtaque);
			telaAtaque = null;
		}
		descartarTelaCombate();
		if (telaRelatorio != null) {
			telaRelatorio.desativar();
			panel.remove(telaRelatorio);
			telaRelatorio = null;
		}
		if (telaRecrutamento != null) {
			telaRecrutamento.desativar();
			panel.remove(telaRecrutamento);
			telaRecrutamento = null;
		}
		if (telaResolucaoRumor != null) {
			telaResolucaoRumor.desativar();
			panel.remove(telaResolucaoRumor);
			telaResolucaoRumor = null;
		}
		if (telaResolucaoMissao != null) {
			telaResolucaoMissao.desativar();
			panel.remove(telaResolucaoMissao);
			telaResolucaoMissao = null;
		}
		if (telaResumoInicioTurno != null) {
			telaResumoInicioTurno.desativar();
			panel.remove(telaResumoInicioTurno);
			telaResumoInicioTurno = null;
		}
		if (telaSelecaoCapitaes != null) {
			telaSelecaoCapitaes.desativar();
			panel.remove(telaSelecaoCapitaes);
			telaSelecaoCapitaes = null;
		}
		if (telaSelecaoEvento != null) {
			panel.remove(telaSelecaoEvento);
			telaSelecaoEvento = null;
		}
		if (telaComercio == null && telaAtaque == null && telaCombate == null
				&& telaRelatorio == null && telaRecrutamento == null
				&& telaResolucaoRumor == null && telaResolucaoMissao == null
				&& telaResumoInicioTurno == null && telaSelecaoCapitaes == null
				&& tabuleiro.getParent() != panel) {
			panel.add(tabuleiro, BorderLayout.CENTER);
		}
		panel.revalidate();
		panel.repaint();
		definirTelaAjuda(AjudaContextual.Tela.TABULEIRO);
	}

	TelaComercioPorto telaComercio() {
		return telaComercio;
	}

	TelaAtaqueMercante telaAtaque() {
		return telaAtaque;
	}

	TelaCombate telaCombate() {
		return telaCombate;
	}

	TelaRelatorioMissao telaRelatorio() {
		return telaRelatorio;
	}

	TelaRecrutamentoTripulacao telaRecrutamento() {
		return telaRecrutamento;
	}

	TelaResolucaoRumor telaRumor() {
		return telaResolucaoRumor;
	}

	TelaResolucaoMissao telaMissao() {
		return telaResolucaoMissao;
	}

	TelaResumoInicioTurno telaResumo() {
		return telaResumoInicioTurno;
	}

	TelaSelecaoCapitaes telaSelecaoCapitaes() {
		return telaSelecaoCapitaes;
	}

	TelaDraft telaDraft() {
		return telaDraft;
	}

	TelaSelecaoEvento telaSelecaoEvento() {
		return telaSelecaoEvento;
	}

	void abrirModalAcaoPorto(String atividade) {
		if (GraphicsEnvironment.isHeadless()) {
			log.debug("Modal de ação de porto não aberta em ambiente headless: {}", atividade);
			return;
		}
		Window owner = SwingUtilities.getWindowAncestor(panel);
		DialogoAcaoPorto dialogo = new DialogoAcaoPorto(owner, estado.catalogo(), estado, atividade);
		dialogo.painel().definirNotificador(estado.notificador());
		dialogo.setVisible(true);
	}

	private void enviarComandoMenu(JsonObject comando) {
		if (comando == null || !estado.rede().ativa()) {
			return;
		}
		Thread.ofVirtual().name("mermar-menu-acao").start(() -> {
			try {
				estado.rede().enviarComando(comando);
			} catch (Exception e) {
				log.debug("Falha ao enviar comando do menu flutuante", e);
			}
		});
	}

	@OnHide
	public void onHide() {
		finalizarRota();
		estado.definirTelaJogoVisivel(false);
		estado.definirAbridorResolucaoRumor(null);
		estado.definirAbridorResolucaoGloria(null);
		estado.definirAbridorResolucaoMissao(null);
		estado.definirAbridorObterRumor(null);
		fecharTelasDedicadas();
		tabuleiro.fecharMenuAcoes();
		tabuleiro.fecharMenuZona();
		tabuleiro.pararAnimacao();
		pararOuvinte();
		acoesController.onHide();
		log.debug("Tela Mermar oculta; animação do tabuleiro parada");
	}

	@OnDispose
	public void onDispose() {
		finalizarRota();
		estado.definirTelaJogoVisivel(false);
		estado.definirAbridorResolucaoRumor(null);
		estado.definirAbridorResolucaoGloria(null);
		estado.definirAbridorResolucaoMissao(null);
		estado.definirAbridorObterRumor(null);
		fecharTelasDedicadas();
		tabuleiro.fecharMenuAcoes();
		tabuleiro.fecharMenuZona();
		pararOuvinte();
		tabuleiro.pararAnimacao();
		tabuleiro.liberarRecursos();
		acoesController.onDispose();
		log.debug("Tela Mermar descartada; recursos do tabuleiro liberados");
	}
}
