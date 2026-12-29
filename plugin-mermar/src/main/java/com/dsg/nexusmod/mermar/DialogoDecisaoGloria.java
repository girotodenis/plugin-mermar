package com.dsg.nexusmod.mermar;

import java.awt.Dimension;
import java.awt.Window;

import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import com.dsg.nexusmod.mermar.apresentacao.DecisaoApresentacao;
import com.dsg.nexusmod.mermar.apresentacao.ModeloPartida;
import com.dsg.nexusmod.mermar.apresentacao.ModeloResultado;
import com.dsg.nexusmod.mermar.apresentacao.controlador.FonteAtualizacoesPartida;
import com.dsg.nexusmod.mermar.apresentacao.controlador.OuvinteTelaPartida;
import com.dsg.nexusmod.mermar.aplicacao.porta.Assinatura;
import com.dsg.nexusmod.mermar.aplicacao.porta.ErroJogo;

/**
 * Diálogo modal genérico para decisões reativas de cartas/especialistas fora
 * das telas dedicadas (ex.: pós-Rastrear, pós-venda, saída de porto). Fechar a
 * janela não resolve a decisão; o jogador pode retomá-la pela aba Decisão.
 */
final class DialogoDecisaoGloria extends javax.swing.JDialog {

	private static final long serialVersionUID = 1L;

	private final transient PainelDecisaoGloria painel;
	private final transient Assinatura assinatura;

	DialogoDecisaoGloria(Window owner, MermarEstadoJogo estado) {
		super(owner, "Decisão de carta", ModalityType.APPLICATION_MODAL);
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.painel = new PainelDecisaoGloria(estado == null ? null : estado.catalogo(),
				estado == null ? null : evento -> estado.controlador().despachar(evento), this::dispose);
		if (estado != null) {
			this.painel.definirNotificador(estado.notificador());
		}
		setContentPane(painel);
		FonteAtualizacoesPartida fonte = estado == null ? null : estado.controlador();
		this.assinatura = fonte == null ? null : fonte.assinar(new OuvinteTelaPartida() {
			@Override
			public void aoAtualizarPartida(ModeloPartida modelo) {
				SwingUtilities.invokeLater(() -> {
					if (!isDisplayable()) {
						return;
					}
					painel.atualizar(modelo);
					DecisaoApresentacao decisao = modelo == null ? null : modelo.decisaoPendente();
					if (decisao == null || !decisao.id().equals(painel.decisaoId())) {
						dispose();
					}
				});
			}

			@Override
			public void aoReceberResultado(ModeloResultado resultado) {
				SwingUtilities.invokeLater(() -> {
					if (isDisplayable()) {
						painel.aoReceberResultado(resultado);
					}
				});
			}

			@Override
			public void aoReceberErro(ErroJogo erro) {
				SwingUtilities.invokeLater(() -> {
					if (isDisplayable()) {
						painel.aoReceberErro(erro);
					}
				});
			}
		});
		ModeloPartida inicial = estado == null ? null : estado.ultimoEstadoPartida();
		if (inicial != null) {
			painel.atualizar(inicial);
		}
		pack();
		setMinimumSize(new Dimension(480, 280));
		setLocationRelativeTo(owner);
	}

	PainelDecisaoGloria painel() {
		return painel;
	}

	@Override
	public void dispose() {
		if (assinatura != null) {
			assinatura.cancelar();
		}
		super.dispose();
	}
}
