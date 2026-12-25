package com.dsg.nexusmod.mermar;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import com.dsg.nexusmod.json.JsonObject;
import com.dsg.nexusmod.mermar.dominio.AcaoPorto;
import com.dsg.nexusmod.mermar.dominio.Catalogo;
import com.dsg.nexusmod.mermar.rede.BarramentoRede;
import com.dsg.nexusmod.mermar.rede.Envelope;
import com.dsg.nexusmod.mermar.rede.TipoMensagem;

/**
 * Popup modal preso à janela do NexusMod com a tela de operações de porto.
 * Fechar a janela (X, Esc ou Cancelar) cancela a ação: nenhum comando é
 * enviado ao servidor até o jogador confirmar uma operação dentro da modal.
 */
final class DialogoAcaoPorto extends JDialog {

	private static final long serialVersionUID = 1L;

	private final transient PainelAcaoPortoModal painel;
	private final transient BarramentoRede barramento;
	private final transient BarramentoRede.Ouvinte ouvinte;

	DialogoAcaoPorto(Window owner, Catalogo catalogo, MermarEstadoJogo estado, String atividadeInicial) {
		super(owner, titulo(atividadeInicial), ModalityType.APPLICATION_MODAL);
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.barramento = estado == null || estado.rede() == null ? null : estado.rede().barramento();
		this.painel = new PainelAcaoPortoModal(catalogo,
				estado == null || estado.rede() == null ? null
						: comando -> estado.rede().enviarComando(comando),
				atividadeInicial);
		if (estado != null) {
			this.painel.definirAoInvestigarRumor(() -> {
				dispose();
				estado.solicitarResolucaoRumor("PORTO");
			});
			this.painel.definirAoObterRumor(() -> {
				dispose();
				estado.solicitarObterRumor();
			});
			this.painel.definirAoEnterrarOuro(() -> {
				dispose();
				estado.solicitarEnterrarOuro();
			});
		}

		JButton cancelarButton = new JButton("Cancelar");
		cancelarButton.setToolTipText("Fecha a janela; se nenhuma operação foi confirmada, a ação é cancelada");
		cancelarButton.addActionListener(evento -> dispose());
		JLabel dicaLabel = new JLabel("Fechar esta janela cancela a operação não confirmada.");
		JPanel rodape = new JPanel(new BorderLayout(8, 0));
		rodape.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));
		rodape.add(dicaLabel, BorderLayout.CENTER);
		rodape.add(cancelarButton, BorderLayout.EAST);

		JPanel conteudo = new JPanel(new BorderLayout());
		conteudo.add(painel, BorderLayout.CENTER);
		conteudo.add(rodape, BorderLayout.SOUTH);
		setContentPane(conteudo);

		this.ouvinte = barramento == null ? null : new BarramentoRede.Ouvinte() {
			@Override
			public void aoReceber(Envelope envelope) {
				SwingUtilities.invokeLater(() -> {
					if (!isDisplayable()) {
						return;
					}
					painel.aoReceber(envelope);
					if (envelope.tipo() == TipoMensagem.ESTADO_PARTIDA) {
						painel.atualizar(envelope.payload());
					}
				});
			}
		};
		if (barramento != null && ouvinte != null) {
			barramento.adicionarOuvinte(ouvinte);
		}
		JsonObject estadoInicial = estado == null ? null : estado.ultimoEstadoPartida();
		if (estadoInicial != null) {
			painel.atualizar(estadoInicial);
		}
		pack();
		setMinimumSize(new Dimension(560, 440));
		setLocationRelativeTo(owner);
	}

	private static String titulo(String atividade) {
		String normalizada = atividade == null ? "" : atividade.trim().toUpperCase(Locale.ROOT);
		String descricao = switch (normalizada) {
		case AcaoPorto.ATIVIDADE_ESTALEIRO -> "Estaleiro";
		case AcaoPorto.ATIVIDADE_RECRUTAR -> "Recrutar tripulação";
		case AcaoPorto.ATIVIDADE_RUMOR -> "Rumor";
		case AcaoPorto.ATIVIDADE_MISSAO -> "Missão";
		case AcaoPorto.ATIVIDADE_ENTERRAR_OURO -> "Enterrar ouro";
		default -> "Operações do porto";
		};
		return "Ações do porto — " + descricao;
	}

	PainelAcaoPortoModal painel() {
		return painel;
	}

	@Override
	public void dispose() {
		if (barramento != null && ouvinte != null) {
			barramento.removerOuvinte(ouvinte);
		}
		super.dispose();
	}
}
