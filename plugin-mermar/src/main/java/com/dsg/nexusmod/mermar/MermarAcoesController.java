package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;

import javax.swing.JPanel;

import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.ModeloSala;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;
import com.dsg.nexusmod.mermar.aplicacao.porta.EstadoConexao;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;
import com.dsg.nexusmod.mermar.recursos.CatalogoXml;

/**
 * Controller do painel de ações integrado à tela da partida, expondo o
 * {@link AcoesPanel} e reaplicando o último estado autorizado em cache.
 */
final class MermarAcoesController implements ControllerContent<JPanel> {

	private final MermarEstadoJogo estado;
	private final AcoesPanel acoesPanel;
	private final JPanel panel = new JPanel(new BorderLayout());
	private transient Assinatura assinatura;

	MermarAcoesController() {
		this(new MermarEstadoJogo(CatalogoXml.carregar()));
	}

	MermarAcoesController(MermarEstadoJogo estado) {
		this(estado, new AcoesPanel(evento -> estado.controlador().despachar(evento), estado.catalogo()));
	}

	MermarAcoesController(MermarEstadoJogo estado, AcoesPanel acoesPanel) {
		this.estado = estado;
		this.acoesPanel = acoesPanel;
		acoesPanel.definirNotificador(estado.notificador());
		panel.add(acoesPanel, BorderLayout.CENTER);
	}

	@Override
	public JPanel getPanel() {
		return panel;
	}

	AcoesPanel acoesPanel() {
		return acoesPanel;
	}

	@OnInit
	public void onInit() {
		estado.definirPainelAcoesVisivel(true);
		estado.registrarAcoesPanel(acoesPanel);
		acoesPanel.definirAoResolverRumor(estado::solicitarResolucaoRumor);
		acoesPanel.definirAoResolverGloria(estado::solicitarResolucaoGloria);
		acoesPanel.definirAoResolverMissao(estado::solicitarResolucaoMissao);
		acoesPanel.definirAoObterRumor(estado::solicitarObterRumor);
		acoesPanel.definirAoEnterrarOuro(estado::solicitarEnterrarOuro);
		acoesPanel.definirAbrirMenuAcoes(estado::solicitarAbrirMenuAcoes);
		acoesPanel.definirAbrirMenuZona(estado::solicitarAbrirMenuZona);
		iniciarOuvinte();
		aplicarCache();
	}

	@OnChange
	public void onChange() {
		estado.definirPainelAcoesVisivel(true);
		estado.registrarAcoesPanel(acoesPanel);
		acoesPanel.definirAoResolverRumor(estado::solicitarResolucaoRumor);
		acoesPanel.definirAoResolverGloria(estado::solicitarResolucaoGloria);
		acoesPanel.definirAoResolverMissao(estado::solicitarResolucaoMissao);
		acoesPanel.definirAoObterRumor(estado::solicitarObterRumor);
		acoesPanel.definirAoEnterrarOuro(estado::solicitarEnterrarOuro);
		acoesPanel.definirAbrirMenuAcoes(estado::solicitarAbrirMenuAcoes);
		acoesPanel.definirAbrirMenuZona(estado::solicitarAbrirMenuZona);
		iniciarOuvinte();
		aplicarCache();
	}

	@OnHide
	public void onHide() {
		estado.definirPainelAcoesVisivel(false);
		estado.removerAcoesPanel(acoesPanel);
		pararOuvinte();
	}

	@OnDispose
	public void onDispose() {
		estado.definirPainelAcoesVisivel(false);
		estado.removerAcoesPanel(acoesPanel);
		pararOuvinte();
	}

	private void iniciarOuvinte() {
		if (assinatura != null) {
			return;
		}
		assinatura = estado.controlador().assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				acoesPanel.atualizar(modelo);
			}

			@Override
			public void aoReceberResultado(ModeloResultado resultado) {
				acoesPanel.aoReceberResultado(resultado);
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				acoesPanel.aoReceberErro(erro);
			}

			@Override
			public void aoMudarConexao(EstadoConexao conexao, String detalhe) {
				acoesPanel.atualizarEstadoConexao(conexao, detalhe);
			}

			@Override
			public void aoAtualizarSala(ModeloSala sala) {
				if (sala != null) {
					acoesPanel.atualizarEstadoConexao(sala.conexao(), sala.detalhe());
				}
			}
		});
	}

	private void pararOuvinte() {
		if (assinatura != null) {
			assinatura.cancelar();
			assinatura = null;
		}
	}

	private void aplicarCache() {
		ModeloPartida payload = estado.ultimoEstadoPartida();
		if (payload != null) {
			acoesPanel.atualizar(payload);
		}
		acoesPanel.atualizarEstadoConexao(estado.ultimoEstadoConexao(), estado.ultimoDetalheConexao());
	}
}
